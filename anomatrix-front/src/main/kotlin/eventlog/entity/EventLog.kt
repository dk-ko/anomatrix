package dev.anomatrix.front.eventlog.entity

import jakarta.persistence.*
import jakarta.validation.constraints.Size
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime

@Entity
@Table(name = "event_log")
@EntityListeners(AuditingEntityListener::class)
data class EventLog(
    @Id
    @Column(name = "event_id", nullable = false, unique = true)
    @field:Size(max = 23) // 데이터 포맷 : evt-20250506-abcdefghij
    val eventId: String,

    @Column(name = "event_type", nullable = false)
    @field:Size(max = 20)
    val eventType: String,

    @Column(name = "timestamp", nullable = false)
    val timestamp: Instant,

    @Column(name = "service_id", nullable = false)
    @field:Size(max = 50)
    val serviceId: String,

    @Column(name = "user_id", nullable = false)
    @field:Size(max = 50)
    val userId: String,

    @Column(name = "account_id_from")
    @field:Size(max = 50)
    val accountIdFrom: String? = null,

    @Column(name = "account_id_to")
    @field:Size(max = 50)
    val accountIdTo: String? = null,

    @Column(name = "account_created_at")
    val accountCreatedAt: Instant? = null,

    @Column(name = "amount", precision = 20, scale = 2)
    val amount: BigDecimal? = null,

    @Column(name = "currency")
    @field:Size(max = 3)
    val currency: String? = null,

    @Column(name = "device_id")
    @field:Size(max = 100)
    val deviceId: String? = null,

    @Column(name = "ip_address")
    @field:Size(max = 45)
    val ipAddress: String? = null,

    @Column(name = "location")
    @field:Size(max = 30)
    val location: String? = null,

    @Column(name = "is_success")
    val isSuccess: Boolean? = null,

    @Column(name = "channel")
    @field:Size(max = 50)
    val channel: String? = null,

    @CreatedDate
    @Column(updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)