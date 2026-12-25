package org.lyy.sharing.invite

import org.springframework.dao.DuplicateKeyException
import org.springframework.data.mongodb.core.FindAndModifyOptions
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.security.SecureRandom
import java.time.Duration
import java.time.Instant

data class UserSharingPermissions(
    val supportSharing: Boolean = false,
    val supportTurn: Boolean = false,
    val supportVideo: Boolean = false
)

@Service
class InviteCodeService(
    private val inviteCodeRepository: InviteCodeRepository,
    private val mongoTemplate: MongoTemplate
) {
    companion object {
        private val VALIDITY_DURATION: Duration = Duration.ofHours(24)
        private const val CODE_ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
        private val SECURE_RANDOM = SecureRandom()
    }

    fun redeemInviteCode(rawCode: String, userId: String): InviteCode {
        val normalizedCode = rawCode.trim().uppercase()
        if (normalizedCode.isEmpty()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invite code cannot be blank")
        }

        val now = Instant.now()
        val expiresAt = now.plus(VALIDITY_DURATION)

        val query = Query(
            Criteria.where("code").`is`(normalizedCode)
                .and("redeemedByUserId").`is`(null)
                .orOperator(
                    Criteria.where("expiresAt").`is`(null),
                    Criteria.where("expiresAt").gt(now)
                )
        )

        val update = Update()
            .set("redeemedByUserId", userId)
            .set("redeemedAt", now)
            .set("expiresAt", expiresAt)

        val redeemed = mongoTemplate.findAndModify(
            query,
            update,
            FindAndModifyOptions.options().returnNew(true),
            InviteCode::class.java
        )

        if (redeemed != null) {
            return redeemed
        }

        // 未命中更新条件时，区分“不存在”、“已过期”与“已被兑换”
        val existing = inviteCodeRepository.findByCode(normalizedCode)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Invite code not found")

        if (existing.expiresAt != null && !existing.expiresAt.isAfter(now)) {
            throw ResponseStatusException(HttpStatus.GONE, "Invite code has expired")
        }

        throw ResponseStatusException(HttpStatus.CONFLICT, "Invite code has already been redeemed")
    }

    fun getEffectivePermissions(userId: String): UserSharingPermissions {
        val activeCodes = inviteCodeRepository.findByRedeemedByUserIdAndExpiresAtAfter(
            userId = userId,
            now = Instant.now()
        )

        return UserSharingPermissions(
            supportSharing = activeCodes.any { it.supportSharing },
            supportTurn = activeCodes.any { it.supportTurn },
            supportVideo = activeCodes.any { it.supportVideo }
        )
    }

    /**
     * 查询用户当前有效邀请码列表（可用于前端展示各权限的剩余过期时间）
     */
    fun getActiveCodes(userId: String): List<InviteCode> {
        return inviteCodeRepository.findByRedeemedByUserIdAndExpiresAtAfter(
            userId = userId,
            now = Instant.now()
        )
    }

    private fun generateRandomCode(length: Int = 8): String {
        return buildString(length) {
            repeat(length) {
                append(CODE_ALPHABET[SECURE_RANDOM.nextInt(CODE_ALPHABET.length)])
            }
        }
    }
}