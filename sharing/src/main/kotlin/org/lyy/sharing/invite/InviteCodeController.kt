package org.lyy.sharing.invite

import org.lyy.sharing.auth.AuthHelper
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.CookieValue
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class CreateInviteCodeRequest(
    val supportSharing: Boolean = true,
    val supportTurn: Boolean = false,
    val supportVideo: Boolean = false,
    val customCode: String? = null
)

data class RedeemInviteCodeRequest(
    val code: String
)

data class InviteCodeResponse(
    val code: String,
    val supportSharing: Boolean,
    val supportTurn: Boolean,
    val supportVideo: Boolean,
    val redeemedAt: Instant?,
    val expiresAt: Instant?
)

data class RedeemInviteCodeResponse(
    val redeemedCode: InviteCodeResponse,
    val permissions: UserSharingPermissions
)

data class MyInviteCodesResponse(
    val userId: String,
    val permissions: UserSharingPermissions,
    val activeCodes: List<InviteCodeResponse>
)

@RestController
@RequestMapping("/api/sharing/invites")
class InviteCodeController(
    private val inviteCodeService: InviteCodeService,
    private val authHelper: AuthHelper
) {
    @PostMapping("/redeem")
    fun redeemInviteCode(
        @CookieValue(name = AuthHelper.AUTH_COOKIE_NAME, required = false) authCookie: String?,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
        @RequestBody request: RedeemInviteCodeRequest
    ): RedeemInviteCodeResponse {
        val userId = authHelper.requireUserId(authCookie, authorization)
        val redeemed = inviteCodeService.redeemInviteCode(request.code, userId, )
        val permissions = inviteCodeService.getEffectivePermissions(userId)

        return RedeemInviteCodeResponse(
            redeemedCode = redeemed.toResponse(),
            permissions = permissions
        )
    }

    @GetMapping("/me")
    fun getMyInviteCodes(
        @CookieValue(name = AuthHelper.AUTH_COOKIE_NAME, required = false) authCookie: String?,
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?
    ): MyInviteCodesResponse {
        val userId = authHelper.requireUserId(authCookie, authorization)
        val activeCodes = inviteCodeService.getActiveCodes(userId)
        val permissions = inviteCodeService.getEffectivePermissions(userId)

        return MyInviteCodesResponse(
            userId = userId,
            permissions = permissions,
            activeCodes = activeCodes.map { it.toResponse() }
        )
    }

    private fun InviteCode.toResponse() = InviteCodeResponse(
        code = code,
        supportSharing = supportSharing,
        supportTurn = supportTurn,
        supportVideo = supportVideo,
        redeemedAt = redeemedAt,
        expiresAt = expiresAt
    )
}