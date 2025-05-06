package dev.anomatrix.front.eventlog.service

import org.springframework.stereotype.Service
import dev.anomatrix.front.eventlog.repository.EventLogRepository

@Service
class EventLogService(
    private val eventLogRepository: EventLogRepository,
) {
    // TODO DB 설정 필요
}