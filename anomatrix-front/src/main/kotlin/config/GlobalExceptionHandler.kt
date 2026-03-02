package dev.anomatrix.front.config

import dev.anomatrix.front.transaction.service.DuplicateEventException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<Map<String, Any>> {
        val errors = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "유효하지 않은 값") }
        return ResponseEntity.badRequest().body(
            mapOf("status" to 400, "error" to "유효성 검증 실패", "details" to errors)
        )
    }

    @ExceptionHandler(DuplicateEventException::class)
    fun handleDuplicate(ex: DuplicateEventException): ResponseEntity<Map<String, Any>> {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            mapOf("status" to 409, "error" to (ex.message ?: "중복 이벤트"))
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneral(ex: Exception): ResponseEntity<Map<String, Any>> {
        log.error("처리되지 않은 예외 발생", ex)
        return ResponseEntity.internalServerError().body(
            mapOf("status" to 500, "error" to "서버 내부 오류가 발생했습니다")
        )
    }
}
