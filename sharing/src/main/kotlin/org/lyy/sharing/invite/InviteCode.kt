package org.lyy.sharing.invite

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "invite_codes")
data class InviteCode(
    @Id
    val id: String? = null,

    @Indexed(unique = true)
    val code: String,

    val supportSharing: Boolean = false,
    val supportTurn: Boolean = false,
    val supportVideo: Boolean = false,

    @Indexed
    val redeemedByUserId: String? = null,
    val redeemedAt: Instant? = null,

    @Indexed(expireAfter = "0s")
    val expiresAt: Instant? = null
)