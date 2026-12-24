package org.lyy.user.entity

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    @Column(nullable = false, unique = true, length = 32)
    var username: String,

    @Column(name = "password_hash", length = 100)
    var passwordHash: String? = null,

    @Column(unique = true, length = 120)
    var email: String? = null,

    @Column(nullable = false, length = 50)
    var nickname: String,

    @Column(nullable = false, length = 20)
    var role: String = "USER",

    @Column(name = "vip_expires_at")
    var vipExpiresAt: Instant? = null,

    @Column(nullable = false, length = 20)
    var status: String = "ACTIVE",

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now()
) {
    fun isVip(): Boolean = vipExpiresAt?.isAfter(Instant.now()) == true
}