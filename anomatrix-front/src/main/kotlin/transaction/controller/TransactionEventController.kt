package transaction.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import transaction.dto.TransactionEventDto
import transaction.eventlog.service.EventLogService
import transaction.service.TransactionEventService

@RestController
class TransactionEventController(
    private val transactionEventService: TransactionEventService,
    private val eventLogService: EventLogService,
) {
    @PostMapping("/transaction-event")
    fun createTransactionEvent(@RequestBody event: TransactionEventDto): ResponseEntity<Unit> {
        transactionEventService.publishTransactionEvent(event)
        return ResponseEntity.ok().build()
    }
}