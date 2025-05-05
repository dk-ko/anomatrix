package transaction.eventlog.service

import org.springframework.stereotype.Service
import transaction.eventlog.repository.EventLogRepository

@Service
class EventLogService(
    private val eventLogRepository: EventLogRepository,
) {
    // TODO DB 설정 필요
}