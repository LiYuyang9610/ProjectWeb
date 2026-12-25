package org.lyy.sharing.signaling

import org.springframework.stereotype.Component
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

@Component
class RoomManager {

    companion object {
        private const val ROOM_ID_ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
        private const val ROOM_ID_LENGTH = 6
        private val RANDOM = SecureRandom()
    }

    private val rooms = ConcurrentHashMap<String, Room>()
    private val sessionToRoom = ConcurrentHashMap<String, String>()

    fun createRoom(host: PeerSession, supportVideo: Boolean): Room {
        var roomId: String
        do {
            roomId = generateRoomId()
        } while (rooms.containsKey(roomId))

        val room = Room(
            roomId = roomId,
            hostUserId = host.userId,
            supportVideo = supportVideo
        )
        room.peers[host.userId] = host
        rooms[roomId] = room
        sessionToRoom[host.session.id] = roomId
        return room
    }

    fun joinRoom(roomId: String, listener: PeerSession): Room? {
        val normalizedId = roomId.trim().uppercase()
        val room = rooms[normalizedId] ?: return null
        room.peers[listener.userId] = listener
        sessionToRoom[listener.session.id] = normalizedId
        return room
    }

    fun getRoomBySession(sessionId: String): Room? {
        val roomId = sessionToRoom[sessionId] ?: return null
        return rooms[roomId]
    }

    fun leaveRoom(sessionId: String, userId: String): LeaveResult? {
        val roomId = sessionToRoom.remove(sessionId) ?: return null
        val room = rooms[roomId] ?: return null

        if (room.hostUserId == userId) {
            rooms.remove(roomId)
            val listeners = room.peers.values.filter { it.userId != userId }
            listeners.forEach { sessionToRoom.remove(it.session.id) }
            return LeaveResult(room = room, isHost = true, remainingListeners = listeners)
        }

        room.peers.computeIfPresent(userId) { _, existing ->
            if (existing.session.id == sessionId) null else existing
        }
        return LeaveResult(room = room, isHost = false, remainingListeners = emptyList())
    }

    private fun generateRoomId(): String = buildString(ROOM_ID_LENGTH) {
        repeat(ROOM_ID_LENGTH) {
            append(ROOM_ID_ALPHABET[RANDOM.nextInt(ROOM_ID_ALPHABET.length)])
        }
    }

    fun listRooms(): List<Room> {
        return rooms.values.toList()
    }
}

data class LeaveResult(
    val room: Room,
    val isHost: Boolean,
    val remainingListeners: List<PeerSession>
)