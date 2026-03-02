package dev.anomatrix.front.transaction.service

import dev.anomatrix.front.config.KafkaProducerConfig
import dev.anomatrix.front.eventlog.service.EventLogService
import dev.anomatrix.front.transaction.dto.TransactionEventDto
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TransactionEventService(
    private val idempotencyService: IdempotencyService,
    private val eventLogService: EventLogService,
    private val kafkaTemplate: KafkaTemplate<String, TransactionEventDto>,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun publishTransactionEvent(event: TransactionEventDto) {
        // 1. Redis 멱등성 체크
        if (!idempotencyService.checkAndMark(event.eventId)) {
            throw DuplicateEventException(event.eventId)
        }

        // 2. EventLog DB 저장
        eventLogService.save(event)

        // 3. Kafka 발행 (파티션 키: userId)
        kafkaTemplate.send(
            KafkaProducerConfig.TOPIC_TRANSACTION_EVENTS,
            event.userId,
            event,
        )
        log.info("이벤트 발행 완료: eventId={}, userId={}", event.eventId, event.userId)
    }
}
