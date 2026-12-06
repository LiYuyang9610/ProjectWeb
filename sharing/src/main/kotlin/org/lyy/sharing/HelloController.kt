package org.lyy.sharing

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController {
    @GetMapping("/api/room/ping")
    fun ping() = mapOf("status" to "ok", "service_name" to "sharing")
}