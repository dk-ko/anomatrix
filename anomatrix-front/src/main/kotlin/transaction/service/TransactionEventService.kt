package transaction.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import transaction.dto.TransactionEventDto
import transaction.eventlog.service.EventLogService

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