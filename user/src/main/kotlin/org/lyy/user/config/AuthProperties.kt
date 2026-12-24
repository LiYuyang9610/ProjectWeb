package org.lyy.user.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "auth")
data class AuthProperties(
    val jwtSecret: String,
    val cookieName: String = "auth_token",
    val ttlDays: Long = 30,
    val cookieSecure: Boolean = true
)