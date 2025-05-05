package dev.anomatrix.front.eventlog.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import dev.anomatrix.front.eventlog.entity.EventLog

@Repository
interface EventLogRepository: JpaRepository<EventLog, String> {
}