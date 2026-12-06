package org.lyy.sharing

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class SharingApplication

fun main(args: Array<String>) {
    runApplication<SharingApplication>(*args)
}
