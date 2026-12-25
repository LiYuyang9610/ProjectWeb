package org.lyy.sharing.signaling

import org.springframework.web.socket.WebSocketSession
import java.util.concurrent.ConcurrentHashMap

data class IncomingSignal(
    val type: String,
    val roomId: String? = null,
    val targetUserId: String? = null,
    val enableVideo: Boolean = false,
    val payload: Any? = null // SDP (offer/answer) 或 ICE candidate 对象
)

data class OutgoingSignal(
    val type: String,
    val roomId: String? = null,
    val fromUserId: String? = null,
    val supportVideo: Boolean? = null,
    val payload: Any? = null,
    val error: String? = null
)

data class PeerSession(
    val userId: String,
    val session: WebSocketSession,
    val supportTurn: Boolean
)

class Room(
    val roomId: String,
    val hostUserId: String,
    val supportVideo: Boolean,
    val peers: ConcurrentHashMap<String, PeerSession> = ConcurrentHashMap()
)