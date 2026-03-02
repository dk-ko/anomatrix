package dev.anomatrix.front.transaction.controller

import dev.anomatrix.front.config.ApiResponse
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
    ): ResponseEntity<ApiResponse> {
        transactionEventService.publishTransactionEvent(event)
        return ResponseEntity.ok(
            ApiResponse(
                status = 200,
                message = "이벤트 수신 완료",
                data = mapOf("eventId" to event.eventId),
            )
        )
    }
}
