package dev.anomatrix.front.transaction.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.Instant

data class TransactionEventDto(
    @field:NotBlank(message = "eventId는 필수입니다")
    @field:Size(max = 23, message = "eventId는 최대 23자입니다")
    @field:Pattern(regexp = "^evt-\\d{8}-[a-zA-Z0-9]{10}$", message = "eventId 형식이 올바르지 않습니다 (evt-yyyyMMdd-xxxxxxxxxx)")
    val eventId: String,

    @field:NotBlank(message = "eventType은 필수입니다")
    @field:Pattern(regexp = "^(CARD_PAYMENT|CARD_ONLINE|CARD_OVERSEAS)$", message = "eventType은 CARD_PAYMENT, CARD_ONLINE, CARD_OVERSEAS 중 하나여야 합니다")
    val eventType: String,

    @field:NotNull(message = "timestamp는 필수입니다")
    val timestamp: Instant,

    @field:NotBlank(message = "serviceId는 필수입니다")
    @field:Size(max = 50, message = "serviceId는 최대 50자입니다")
    val serviceId: String,

    @field:NotBlank(message = "userId는 필수입니다")
    @field:Size(max = 50, message = "userId는 최대 50자입니다")
    val userId: String,

    @field:NotBlank(message = "cardId는 필수입니다")
    @field:Size(max = 50, message = "cardId는 최대 50자입니다")
    val cardId: String,

    @field:NotBlank(message = "merchantId는 필수입니다")
    @field:Size(max = 50, message = "merchantId는 최대 50자입니다")
    val merchantId: String,

    @field:NotBlank(message = "merchantCategory는 필수입니다")
    @field:Size(max = 10, message = "merchantCategory는 최대 10자입니다")
    val merchantCategory: String,

    @field:NotNull(message = "amount는 필수입니다")
    @field:Positive(message = "amount는 양수여야 합니다")
    val amount: BigDecimal,

    @field:NotBlank(message = "currency는 필수입니다")
    @field:Size(min = 3, max = 3, message = "currency는 3자리 통화 코드여야 합니다")
    val currency: String,

    @field:Size(max = 100, message = "deviceId는 최대 100자입니다")
    val deviceId: String? = null,

    @field:Size(max = 45, message = "ipAddress는 최대 45자입니다")
    val ipAddress: String? = null,

    @field:Size(max = 30, message = "location은 최대 30자입니다")
    val location: String? = null,

    @field:Size(max = 2, message = "country는 최대 2자입니다")
    val country: String? = null,

    @field:NotNull(message = "isSuccess는 필수입니다")
    val isSuccess: Boolean,

    @field:NotBlank(message = "channel은 필수입니다")
    @field:Pattern(regexp = "^(POS|ONLINE|MOBILE|ATM)$", message = "channel은 POS, ONLINE, MOBILE, ATM 중 하나여야 합니다")
    val channel: String
)
