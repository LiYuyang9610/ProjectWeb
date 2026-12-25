package org.lyy.sharing.ice

import org.lyy.sharing.auth.AuthHelper
import org.lyy.sharing.config.TurnProperties
import org.lyy.sharing.invite.InviteCodeService
import org.springframework.http.HttpHeaders
import org.springframework.web.bind.annotation.CookieValue
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class IceServersResponse(
    val iceServers: List<Map<String, String>>,
val ttl: Long
)

@RestController
@RequestMapping("/api/sharing")
class IceController(
    private val turnProperties: TurnProperties,
    private val inviteCodeService: InviteCodeService,
    private val authHelper: AuthHelper
) {
    companion object {
        private const val TURN_TTL_SECONDS = 3600L
        private const val HMAC_SHA1_ALGORITHM = "HmacSHA1"
    }

    @GetMapping("/ice-servers")
    fun getIceServers(
        @CookieValue(name = AuthHelper.AUTH_COOKIE_NAME, required = false) authCookie: String?,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?
    ): IceServersResponse {
        val userId = authHelper.requireUserId(authCookie, authorization)
        val permissions = inviteCodeService.getEffectivePermissions(userId)

        val iceServers = buildList {
            add(mapOf("urls" to turnProperties.stunUrl))

            if (permissions.supportTurn) {
                val (username, credential) = generateTurnCredentials(userId)
                add(
                    mapOf(
                        "urls" to turnProperties.turnUrl,
                        "username" to username,
                        "credential" to credential
                    )
                )
            }
        }

        return IceServersResponse(
            iceServers = iceServers,
            ttl = TURN_TTL_SECONDS
        )
    }

    private fun generateTurnCredentials(userId: String): Pair<String, String> {
        val expiry = Instant.now().epochSecond + TURN_TTL_SECONDS
        val username = "$expiry:$userId"

        val mac = Mac.getInstance(HMAC_SHA1_ALGORITHM).apply {
            init(SecretKeySpec(turnProperties.secret.toByteArray(Charsets.UTF_8), HMAC_SHA1_ALGORITHM))
        }
        val credential = Base64.getEncoder()
            .encodeToString(mac.doFinal(username.toByteArray(Charsets.UTF_8)))

        return username to credential
    }
}