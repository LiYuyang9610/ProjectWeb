// controller/AuthController.kt
package org.lyy.user.controller

import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.lyy.user.dto.LoginRequest
import org.lyy.user.dto.RegisterRequest
import org.lyy.user.dto.UserProfileResponse
import org.lyy.user.service.AuthService
import org.lyy.user.service.JwtService
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/user")
class AuthController(
    private val authService: AuthService,
    private val jwtService: JwtService
) {
    @PostMapping("/register")
    fun register(
        @Valid @RequestBody req: RegisterRequest,
        response: HttpServletResponse
    ): UserProfileResponse {
        val user = authService.register(req)
        val token = jwtService.generateToken(requireNotNull(user.id), user.role)
        response.addHeader(HttpHeaders.SET_COOKIE, jwtService.buildAuthCookie(token).toString())
        return UserProfileResponse.from(user)
    }

    @PostMapping("/login")
    fun login(
        @Valid @RequestBody req: LoginRequest,
        response: HttpServletResponse
    ): UserProfileResponse {
        val user = authService.login(req)
        val token = jwtService.generateToken(requireNotNull(user.id), user.role)
        response.addHeader(HttpHeaders.SET_COOKIE, jwtService.buildAuthCookie(token).toString())
        return UserProfileResponse.from(user)
    }

    @GetMapping("/me")
    fun me(
        @CookieValue(name = "auth_token", required = false) token: String?
    ): UserProfileResponse {
        val payload = token?.let { jwtService.parseToken(it) }
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in")
        return UserProfileResponse.from(authService.getActiveUser(payload.userId))
    }

    @PostMapping("/logout")
    fun logout(response: HttpServletResponse): Map<String, Boolean> {
        response.addHeader(HttpHeaders.SET_COOKIE, jwtService.buildClearCookie().toString())
        return mapOf("ok" to true)
    }
}