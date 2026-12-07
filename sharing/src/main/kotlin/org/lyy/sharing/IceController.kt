package org.lyy.sharing

import org.lyy.sharing.config.TurnProperties
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@RestController
@RequestMapping("/api/room")
class IceController(
    private val turnProperties: TurnProperties
) {
    @GetMapping("/ice-servers")
    fun getIceServers(@RequestParam uuid: UUID): Map<String, Any> {
        val ttl = 3600L
        val expiry = (System.currentTimeMillis() / 1000L) + ttl
        val username = "$expiry:$uuid"

        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(turnProperties.secret.toByteArray(Charsets.UTF_8), "HmacSHA1"))
        val credential = Base64.getEncoder()
            .encodeToString(mac.doFinal(username.toByteArray(Charsets.UTF_8)))

        val stunUrl = turnProperties.url.replaceFirst("turn:", "stun:")

        return mapOf(
            "iceServers" to listOf(
                mapOf("urls" to stunUrl),
                mapOf(
                    "urls" to turnProperties.url,
                    "username" to username,
                    "credential" to credential
                )
            ),
            "ttl" to ttl
        )
    }
}