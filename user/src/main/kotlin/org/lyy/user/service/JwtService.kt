package org.lyy.user.service

import io.jsonwebtoken.Jwts
import org.lyy.common.jwt.JwtPayload
import org.lyy.common.jwt.JwtVerifier
import org.lyy.user.config.AuthProperties
import org.springframework.http.ResponseCookie
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
import java.util.Date
import java.util.UUID

@Service
class JwtService(
    private val props: AuthProperties
) {
    private val verifier = JwtVerifier(props.jwtSecret)

    fun generateToken(userId: UUID, role: String): String {
        val now = Instant.now()
        val exp = now.plus(Duration.ofDays(props.ttlDays))

        return Jwts.builder()
            .subject(userId.toString())
            .claim("role", role)
            .issuedAt(Date.from(now))
            .expiration(Date.from(exp))
            .signWith(verifier.secretKey)
            .compact()
    }

    fun parseToken(token: String): JwtPayload? = verifier.parseToken(token)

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