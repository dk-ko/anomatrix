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
class EventLog(
    @Id
    @Column(name = "event_id", nullable = false, unique = true)
    @field:Size(max = 23)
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

    @Column(name = "card_id", nullable = false)
    @field:Size(max = 50)
    val cardId: String,

    @Column(name = "merchant_id", nullable = false)
    @field:Size(max = 50)
    val merchantId: String,

    @Column(name = "merchant_category", nullable = false)
    @field:Size(max = 10)
    val merchantCategory: String,

    @Column(name = "amount", nullable = false, precision = 20, scale = 2)
    val amount: BigDecimal,

    @Column(name = "currency", nullable = false)
    @field:Size(max = 3)
    val currency: String,

    @Column(name = "device_id")
    @field:Size(max = 100)
    val deviceId: String? = null,

    @Column(name = "ip_address")
    @field:Size(max = 45)
    val ipAddress: String? = null,

    @Column(name = "location")
    @field:Size(max = 30)
    val location: String? = null,

    @Column(name = "country")
    @field:Size(max = 2)
    val country: String? = null,

    @Column(name = "is_success", nullable = false)
    val isSuccess: Boolean,

    @Column(name = "channel", nullable = false)
    @field:Size(max = 50)
    val channel: String,

    @CreatedDate
    @Column(updatable = false)
    var createdAt: LocalDateTime? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EventLog) return false
        return eventId == other.eventId
    }

    override fun hashCode(): Int = eventId.hashCode()

    override fun toString(): String = "EventLog(eventId='$eventId', eventType='$eventType', userId='$userId')"
}
