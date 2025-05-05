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
    /**
     * 트랜잭션 이벤트를 생성하는 HTTP POST 요청을 처리합니다.
     *
     * 요청 본문으로 전달된 트랜잭션 이벤트 데이터를 받아 서비스에 전달한 후, 성공적으로 처리되면 HTTP 200 OK 응답을 반환합니다.
     *
     * @param event 생성할 트랜잭션 이벤트 데이터
     * @return 처리 성공 시 HTTP 200 OK 응답
     */
    @PostMapping("/transaction-event")
    fun createTransactionEvent(@RequestBody event: TransactionEventDto): ResponseEntity<Unit> {
        transactionEventService.publishTransactionEvent(event)
        return ResponseEntity.ok().build()
    }
}