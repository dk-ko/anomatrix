package transaction.eventlog.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import transaction.eventlog.entity.EventLog

@Repository
interface EventLogRepository: JpaRepository<EventLog, String> {
}