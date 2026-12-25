package org.lyy.sharing.auth

import org.lyy.common.jwt.JwtVerifier
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.server.ResponseStatusException

@Component
class AuthHelper(
    private val jwtVerifier: JwtVerifier
) {
    companion object {
        const val AUTH_COOKIE_NAME = "auth_token"
    }

    fun requireUserId(cookieToken: String?, authorization: String?): String {
        val token = extractToken(cookieToken, authorization)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing authentication token")

        val userId = try {
            jwtVerifier.parseToken(token)?.userId?.toString()
        } catch (ex: Exception) {
            null
        }

        return userId
            ?.takeIf { it.isNotBlank() }
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token")
    }

    fun extractToken(cookieToken: String?, authorization: String?): String? {
        cookieToken?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }

        return authorization
            ?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }
            ?.substring(7)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }
}