package org.lyy.sharing

import org.springframework.context.annotation.Configuration
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry
import org.springframework.web.socket.handler.TextWebSocketHandler

@Configuration
@EnableWebSocket
class WebSocketConfig : WebSocketConfigurer {
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        registry.addHandler(RoomTestHandler(), "/ws/room")
            .setAllowedOrigins("https://igallery.cc.cd")
    }
}

class RoomTestHandler : TextWebSocketHandler() {
    override fun afterConnectionEstablished(session: WebSocketSession) {
        println("WS connected: ${session.id}")
        session.sendMessage(TextMessage("""{"type":"connected","sessionId":"${session.id}"}"""))
    }

    override fun handleTextMessage(session: WebSocketSession, message: TextMessage) {
        println("WS received [${session.id}]: ${message.payload}")
        session.sendMessage(TextMessage("""{"type":"echo","received":${message.payload}}"""))
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        println("WS closed [${session.id}]: $status")
    }
}