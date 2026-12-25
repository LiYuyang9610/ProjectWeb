package org.lyy.sharing.signaling

import org.lyy.sharing.auth.AuthHelper
import org.springframework.http.HttpHeaders
import org.springframework.web.bind.annotation.CookieValue
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class RoomSummaryResponse(
    val roomId: String,
    val hostUserId: String,
    val supportVideo: Boolean,
    val peerCount: Int
)

@RestController
@RequestMapping("/api/sharing")
class RoomController(
    private val roomManager: RoomManager,
    private val authHelper: AuthHelper
) {

    @GetMapping("/rooms")
    fun listRooms(
        @CookieValue(name = AuthHelper.AUTH_COOKIE_NAME, required = false) authCookie: String?,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?
    ): List<RoomSummaryResponse> {
        authHelper.requireUserId(authCookie, authorization)

        return roomManager.listRooms().map { room ->
            RoomSummaryResponse(
                roomId = room.roomId,
                hostUserId = room.hostUserId,
                supportVideo = room.supportVideo,
                peerCount = room.peers.size
            )
        }
    }
}