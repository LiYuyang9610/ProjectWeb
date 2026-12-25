package org.lyy.sharing.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "turn")
data class TurnProperties(
    val secret: String,
    val realm: String,
    val stunUrl: String,
    val turnUrl: String
)