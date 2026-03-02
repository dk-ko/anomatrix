package dev.anomatrix.front.eventlog.service

import dev.anomatrix.front.eventlog.entity.EventLog
import dev.anomatrix.front.eventlog.repository.EventLogRepository
import dev.anomatrix.front.transaction.dto.TransactionEventDto
import org.springframework.stereotype.Service

@Service
class EventLogService(
    private val eventLogRepository: EventLogRepository,
) {
    fun save(dto: TransactionEventDto): EventLog {
        val entity = EventLog(
            eventId = dto.eventId,
            eventType = dto.eventType,
            timestamp = dto.timestamp,
            serviceId = dto.serviceId,
            userId = dto.userId,
            cardId = dto.cardId,
            merchantId = dto.merchantId,
            merchantCategory = dto.merchantCategory,
            amount = dto.amount,
            currency = dto.currency,
            deviceId = dto.deviceId,
            ipAddress = dto.ipAddress,
            location = dto.location,
            country = dto.country,
            isSuccess = dto.isSuccess,
            channel = dto.channel,
        )
        return eventLogRepository.save(entity)
    }
}
