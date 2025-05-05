package dev.anomatrix.front.transaction.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import dev.anomatrix.front.eventlog.service.EventLogService
import dev.anomatrix.front.transaction.dto.TransactionEventDto

@Service
class TransactionEventService(
    private val eventLogService: EventLogService,
) {
    /**
     * 트랜잭션 이벤트를 발행하기 위한 메서드입니다.
     *
     * @param event 발행할 트랜잭션 이벤트 데이터
     */
    @Transactional
    fun publishTransactionEvent(event: TransactionEventDto) {
        TODO("Not yet implemented")
        // TODO Kafka Producer
        // TODO event log service
    }
}