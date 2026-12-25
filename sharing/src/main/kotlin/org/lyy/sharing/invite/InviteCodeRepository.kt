package org.lyy.sharing.invite

import org.springframework.data.mongodb.repository.MongoRepository
import java.time.Instant

interface InviteCodeRepository : MongoRepository<InviteCode, String> {
    fun findByCode(code: String): InviteCode?
    fun findByRedeemedByUserIdAndExpiresAtAfter(userId: String, now: Instant): List<InviteCode>
}