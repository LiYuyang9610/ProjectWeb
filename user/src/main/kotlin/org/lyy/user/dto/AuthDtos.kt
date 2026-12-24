package org.lyy.user.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.lyy.user.entity.UserEntity
import java.time.Instant
import java.util.UUID

data class RegisterRequest(
    @field:NotBlank @field:Size(min = 3, max = 32)
    val username: String,
    @field:NotBlank @field:Size(min = 6, max = 64)
    val password: String,
    @field:Size(max = 50)
    val nickname: String? = null
)

data class LoginRequest(
    @field:NotBlank val username: String,
    @field:NotBlank val password: String
)

data class UserProfileResponse(
    val id: UUID,
    val username: String,
    val nickname: String,
    val role: String,
    val isVip: Boolean,
    val vipExpiresAt: Instant?
) {
    companion object {
        fun from(user: UserEntity) = UserProfileResponse(
            id = requireNotNull(user.id),
            username = user.username,
            nickname = user.nickname,
            role = user.role,
            isVip = user.isVip(),
            vipExpiresAt = user.vipExpiresAt
        )
    }
}