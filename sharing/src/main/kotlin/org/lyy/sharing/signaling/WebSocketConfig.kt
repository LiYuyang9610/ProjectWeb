package org.lyy.sharing.signaling

import org.springframework.context.annotation.Configuration
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry

@Configuration
@EnableWebSocket
class WebSocketConfig(
    private val signalingWebSocketHandler: SignalingWebSocketHandler,
    private val jwtHandshakeInterceptor: JwtHandshakeInterceptor
) : WebSocketConfigurer {

    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        registry
            .addHandler(signalingWebSocketHandler, "/ws/sharing")
            .addInterceptors(jwtHandshakeInterceptor)
            .setAllowedOriginPatterns("https://igallery.cc.cd", "http://localhost:*")
    }
}