package org.lyy.sharing.signaling

import org.lyy.sharing.invite.InviteCodeService
import org.springframework.stereotype.Component
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.TextWebSocketHandler
import tools.jackson.databind.ObjectMapper

@Component
class SignalingWebSocketHandler(
    private val roomManager: RoomManager,
    private val inviteCodeService: InviteCodeService,
    private val objectMapper: ObjectMapper
) : TextWebSocketHandler() {

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        val userId = session.attributes[JwtHandshakeInterceptor.ATTR_USER_ID] as? String
            ?: return

        val signal = try {
            objectMapper.readValue(message.payload, IncomingSignal::class.java)
        } catch (ex: Exception) {
            send(session, OutgoingSignal(type = "ERROR", error = "Invalid JSON message"))
            return
        }

        when (signal.type.uppercase()) {
            "CREATE_ROOM" -> handleCreateRoom(session, userId, signal.enableVideo)
            "JOIN_ROOM" -> handleJoinRoom(session, userId, signal.roomId)
            "LEAVE_ROOM" -> handleLeave(session, userId)
            "OFFER", "ANSWER" -> handleForwardSignal(session, userId, signal)
            "ICE_CANDIDATE" -> handleIceCandidate(session, userId, signal)
            "PING" -> send(session, OutgoingSignal(type = "PONG"))
            else -> send(session, OutgoingSignal(type = "ERROR", error = "Unknown signal type: ${signal.type}"))
        }
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        val userId = session.attributes[JwtHandshakeInterceptor.ATTR_USER_ID] as? String ?: return
        handleLeave(session, userId)
    }

    private fun handleCreateRoom(session: WebSocketSession, userId: String, enableVideo: Boolean) {
        val permissions = inviteCodeService.getEffectivePermissions(userId)
        if (!permissions.supportSharing) {
            send(session, OutgoingSignal(type = "ERROR", error = "Sharing permission required to create a room"))
            return
        }
        if (enableVideo && !permissions.supportVideo) {
            send(session, OutgoingSignal(type = "ERROR", error = "Video permission required to enable video"))
            return
        }

        handleLeave(session, userId)

        val host = PeerSession(
            userId = userId,
            session = session,
            supportTurn = permissions.supportTurn
        )
        val room = roomManager.createRoom(host, supportVideo = enableVideo)

        send(
            session,
            OutgoingSignal(
                type = "ROOM_CREATED",
                roomId = room.roomId,
                supportVideo = room.supportVideo
            )
        )
    }

    private fun handleJoinRoom(session: WebSocketSession, userId: String, roomId: String?) {
        if (roomId.isNullOrBlank()) {
            send(session, OutgoingSignal(type = "ERROR", error = "roomId is required"))
            return
        }

        handleLeave(session, userId)

        val permissions = inviteCodeService.getEffectivePermissions(userId)
        val listener = PeerSession(
            userId = userId,
            session = session,
            supportTurn = permissions.supportTurn
        )

        val room = roomManager.joinRoom(roomId, listener)
        if (room == null) {
            send(session, OutgoingSignal(type = "ERROR", error = "Room not found: $roomId"))
            return
        }

        send(
            session,
            OutgoingSignal(
                type = "ROOM_JOINED",
                roomId = room.roomId,
                fromUserId = room.hostUserId,
                supportVideo = room.supportVideo
            )
        )

        room.peers[room.hostUserId]?.let { host ->
            if (host.userId != userId) {
                send(
                    host.session,
                    OutgoingSignal(
                        type = "PEER_JOINED",
                        roomId = room.roomId,
                        fromUserId = userId
                    )
                )
            }
        }
    }

    private fun handleForwardSignal(session: WebSocketSession, userId: String, signal: IncomingSignal) {
        val room = roomManager.getRoomBySession(session.id)
        if (room == null) {
            send(session, OutgoingSignal(type = "ERROR", error = "Not in any room"))
            return
        }
        val targetId = signal.targetUserId
        val target = targetId?.let { room.peers[it] }
        if (target == null) {
            send(session, OutgoingSignal(type = "ERROR", error = "Target peer not found"))
            return
        }

        send(
            target.session,
            OutgoingSignal(
                type = signal.type.uppercase(),
                roomId = room.roomId,
                fromUserId = userId,
                payload = signal.payload
            )
        )
    }

    private fun handleIceCandidate(session: WebSocketSession, userId: String, signal: IncomingSignal) {
        val room = roomManager.getRoomBySession(session.id) ?: return
        val sender = room.peers[userId] ?: return
        val target = signal.targetUserId?.let { room.peers[it] } ?: return

        if (!(sender.supportTurn && target.supportTurn) && isRelayCandidate(signal.payload)) {
            return
        }

        send(
            target.session,
            OutgoingSignal(
                type = "ICE_CANDIDATE",
                roomId = room.roomId,
                fromUserId = userId,
                payload = signal.payload
            )
        )
    }

    private fun handleLeave(session: WebSocketSession, userId: String) {
        val result = roomManager.leaveRoom(session.id, userId) ?: return
        if (result.isHost) {
            val closeMsg = OutgoingSignal(type = "ROOM_CLOSED", roomId = result.room.roomId)
            result.remainingListeners.forEach { send(it.session, closeMsg) }
        } else {
            result.room.peers[result.room.hostUserId]?.let { host ->
                send(
                    host.session,
                    OutgoingSignal(
                        type = "PEER_LEFT",
                        roomId = result.room.roomId,
                        fromUserId = userId
                    )
                )
            }
        }
    }

    private fun isRelayCandidate(payload: Any?): Boolean {
        val candidateLine = when (payload) {
            is Map<*, *> -> payload["candidate"]?.toString()
            is String -> payload
            else -> null
        } ?: return false
        return candidateLine.contains(" typ relay", ignoreCase = true)
    }

    private fun send(session: WebSocketSession, signal: OutgoingSignal) {
        val json = objectMapper.writeValueAsString(signal)
        synchronized(session) {
            if (session.isOpen) {
                session.sendMessage(TextMessage(json))
            }
        }
    }
}