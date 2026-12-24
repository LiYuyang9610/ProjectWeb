package org.lyy.user.service

import org.lyy.user.dto.LoginRequest
import org.lyy.user.dto.RegisterRequest
import org.lyy.user.entity.UserEntity
import org.lyy.user.repository.UserRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {
    fun register(req: RegisterRequest): UserEntity {
        val cleanUsername = req.username.trim()
        if (userRepository.existsByUsername(cleanUsername)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Username already exists")
        }
        val user = UserEntity(
            username = cleanUsername,
            passwordHash = passwordEncoder.encode(req.password),
            nickname = req.nickname?.trim()?.ifBlank { null } ?: cleanUsername
        )
        return userRepository.save(user)
    }

    fun login(req: LoginRequest): UserEntity {
        val user = userRepository.findByUsername(req.username.trim())
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password")

        if (user.status != "ACTIVE") {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Account is disabled")
        }
        val hash = user.passwordHash
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Password login not available")
        if (!passwordEncoder.matches(req.password, hash)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password")
        }
        return user
    }

    fun getActiveUser(userId: UUID): UserEntity {
        val user = userRepository.findById(userId).orElseThrow {
            ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found")
        }
        if (user.status != "ACTIVE") {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Account is disabled")
        }
        return user
    }
}