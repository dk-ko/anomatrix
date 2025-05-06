package dev.anomatrix.front.transaction.dto

import java.math.BigDecimal
import java.time.Instant

data class TransactionEventDto(
    val eventId: String,                    // 고유 이벤트 ID (PK 역할)
    val eventType: String,                  // "TRANSFER", "LOGIN", "PAYMENT" 등
    val timestamp: Instant,                 // 이벤트 발생 시각 (ISO 8601)
    val serviceId: String,                  // 이벤트 발생 시스템 ID
    val userId: String,                     // 사용자 ID
    val accountIdFrom: String?,             // 출금 계좌 ID (nullable: LOGIN 등에는 없음)
    val accountIdTo: String?,               // 입금 계좌 ID
    val accountCreatedAt: Instant?,         // 출금 계좌 생성일
    val amount: BigDecimal?,                // 거래 금액 (nullable: LOGIN 등에서는 없음)
    val currency: String?,                  // 통화 코드 (ex: "KRW")
    val deviceId: String?,                  // 기기 ID (선택 필드)
    val ipAddress: String?,                 // 요청 IP
    val location: String?,                  // 지역 또는 국가코드 (ex: "KR", "Seoul")
    val isSuccess: Boolean?,                // 성공 여부
    val channel: String?                    // 거래 채널 ("mobile-app", "atm" 등)
)