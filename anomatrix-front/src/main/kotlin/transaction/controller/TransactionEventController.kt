package dev.anomatrix.front.transaction.controller

import dev.anomatrix.front.eventlog.service.EventLogService
import dev.anomatrix.front.transaction.dto.TransactionEventDto
import dev.anomatrix.front.transaction.service.TransactionEventService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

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