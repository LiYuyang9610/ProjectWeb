package org.lyy.sharing

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@SpringBootApplication
@ConfigurationPropertiesScan
class SharingApplication

fun main(args: Array<String>) {
    runApplication<SharingApplication>(*args)
}

@RestController
class HealthController {
    @GetMapping("/api/room/ping")
    fun ping() = mapOf("status" to "ok", "service" to "sharing", "service_name" to "sharing")
}