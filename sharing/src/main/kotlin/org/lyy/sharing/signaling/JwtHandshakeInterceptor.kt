package org.lyy.sharing.signaling

import org.lyy.common.jwt.JwtVerifier
import org.lyy.sharing.auth.AuthHelper
import org.springframework.http.HttpStatus
import org.springframework.http.server.ServerHttpRequest
import org.springframework.http.server.ServerHttpResponse
import org.springframework.http.server.ServletServerHttpRequest
import org.springframework.stereotype.Component
import org.springframework.web.socket.WebSocketHandler
import org.springframework.web.socket.server.HandshakeInterceptor
import org.springframework.web.util.UriComponentsBuilder

@Component
class JwtHandshakeInterceptor(
    private val jwtVerifier: JwtVerifier
) : HandshakeInterceptor {

    companion object {
        const val ATTR_USER_ID = "userId"
    }

    override fun beforeHandshake(
        request: ServerHttpRequest,
        response: ServerHttpResponse,
        wsHandler: WebSocketHandler,
        attributes: MutableMap<String, Any>
    ): Boolean {
        val cookieToken = (request as? ServletServerHttpRequest)
            ?.servletRequest
            ?.cookies
            ?.firstOrNull { it.name == AuthHelper.AUTH_COOKIE_NAME }
            ?.value
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val queryToken = UriComponentsBuilder.fromUri(request.uri)
            .build()
            .queryParams
            .getFirst("token")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        val token = cookieToken ?: queryToken

        val userId = token?.let {
            try {
                jwtVerifier.parseToken(it)?.userId?.toString()
            } catch (ex: Exception) {
                null
            }
        }?.takeIf { it.isNotBlank() }

        if (userId == null) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED)
            return false
        }

        attributes[ATTR_USER_ID] = userId
        return true
    }

    override fun afterHandshake(
        request: ServerHttpRequest,
        response: ServerHttpResponse,
        wsHandler: WebSocketHandler,
        exception: Exception?
    ) = Unit
}