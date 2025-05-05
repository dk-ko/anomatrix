package dev.anomatrix.front.eventlog.entity

import java.math.BigDecimal
import java.time.Instant
import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import java.time.LocalDateTime

@Entity
@Table(name = "event_log")
data class EventLog(
    @Id
    @Column(name = "event_id", nullable = false, unique = true)
    val eventId: String,

    @Column(name = "event_type", nullable = false)
    val eventType: String,

    @Column(name = "timestamp", nullable = false)
    val timestamp: Instant,

    @Column(name = "service_id", nullable = false)
    val serviceId: String,

    @Column(name = "user_id", nullable = false)
    val userId: String,

    @Column(name = "account_id_from")
    val accountIdFrom: String? = null,

    @Column(name = "account_id_to")
    val accountIdTo: String? = null,

    @Column(name = "account_created_at")
    val accountCreatedAt: Instant? = null,

    @Column(name = "amount", precision = 20, scale = 2)
    val amount: BigDecimal? = null,

    @Column(name = "currency")
    val currency: String? = null,

    @Column(name = "device_id")
    val deviceId: String? = null,

    @Column(name = "ip_address")
    val ipAddress: String? = null,

    @Column(name = "location")
    val location: String? = null,

    @Column(name = "is_success")
    val isSuccess: Boolean? = null,

    @Column(name = "channel")
    val channel: String? = null,

    @CreatedDate
    @Column(updatable = false)
    val createdAt: LocalDateTime
)