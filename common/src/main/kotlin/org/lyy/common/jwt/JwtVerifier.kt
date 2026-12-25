package org.lyy.common.jwt

import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.util.UUID
import javax.crypto.SecretKey

class JwtVerifier(jwtSecret: String) {

    val secretKey: SecretKey =
        Keys.hmacShaKeyFor(jwtSecret.toByteArray(Charsets.UTF_8))

    fun parseToken(token: String?): JwtPayload? {
        if (token.isNullOrBlank()) return null
        return try {
            val claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .payload
            JwtPayload(
                userId = UUID.fromString(claims.subject),
                role = claims["role"] as? String ?: "USER"
            )
        } catch (_: JwtException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    fun parseUserId(token: String?): String? = parseToken(token)?.userId?.toString()
}