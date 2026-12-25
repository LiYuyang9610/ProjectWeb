package org.lyy.common.jwt

import java.util.UUID

data class JwtPayload(
    val userId: UUID,
    val role: String
)