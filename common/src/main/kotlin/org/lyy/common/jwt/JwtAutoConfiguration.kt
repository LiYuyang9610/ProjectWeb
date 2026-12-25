package org.lyy.common.jwt

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean

@AutoConfiguration
@ConditionalOnProperty(prefix = "auth", name = ["jwt-secret"])
class JwtAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    fun jwtVerifier(@Value($$"${auth.jwt-secret}") jwtSecret: String): JwtVerifier = JwtVerifier(jwtSecret)
}