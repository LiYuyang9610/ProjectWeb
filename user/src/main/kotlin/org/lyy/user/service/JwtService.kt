package org.lyy.user.service

import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.lyy.user.config.AuthProperties
import org.springframework.http.ResponseCookie
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

data class JwtPayload(
    val userId: UUID,
    val role: String
)

@Service
class JwtService(
    private val props: AuthProperties
) {
    private val secretKey: SecretKey =
        Keys.hmacShaKeyFor(props.jwtSecret.toByteArray(Charsets.UTF_8))

    fun generateToken(userId: UUID, role: String): String {
        val now = Instant.now()
        val exp = now.plus(Duration.ofDays(props.ttlDays))
        return Jwts.builder()
            .subject(userId.toString())
            .claim("role", role)
            .issuedAt(Date.from(now))
            .expiration(Date.from(exp))
            .signWith(secretKey)
            .compact()
    }

    fun parseToken(token: String): JwtPayload? = try {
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

    fun buildAuthCookie(token: String): ResponseCookie =
        ResponseCookie.from(props.cookieName, token)
            .httpOnly(true)
            .secure(props.cookieSecure)
            .sameSite("Lax")
            .path("/")
            .maxAge(Duration.ofDays(props.ttlDays))
            .build()

    fun buildClearCookie(): ResponseCookie =
        ResponseCookie.from(props.cookieName, "")
            .httpOnly(true)
            .secure(props.cookieSecure)
            .sameSite("Lax")
            .path("/")
            .maxAge(Duration.ZERO)
            .build()
}