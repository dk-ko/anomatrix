package dev.anomatrix.front.transaction.controller

import dev.anomatrix.front.transaction.dto.TransactionEventDto
import dev.anomatrix.front.transaction.service.TransactionEventService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class TransactionEventController(
    private val transactionEventService: TransactionEventService,
) {
    @PostMapping("/transaction-event")
    fun createTransactionEvent(
        @Valid @RequestBody event: TransactionEventDto,
    ): ResponseEntity<Map<String, String>> {
        transactionEventService.publishTransactionEvent(event)
        return ResponseEntity.ok(mapOf("status" to "accepted", "eventId" to event.eventId))
    }
}
