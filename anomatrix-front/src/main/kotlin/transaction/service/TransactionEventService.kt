package dev.anomatrix.front.transaction.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import dev.anomatrix.front.eventlog.service.EventLogService
import dev.anomatrix.front.transaction.dto.TransactionEventDto

@Service
class TransactionEventService(
    private val eventLogService: EventLogService,
) {
    @Transactional
    fun publishTransactionEvent(event: TransactionEventDto) {
        TODO("Not yet implemented")
        // TODO Kafka Producer
        // TODO event log service
    }
}