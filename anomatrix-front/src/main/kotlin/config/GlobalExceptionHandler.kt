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
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ApiResponse> {
        val errors = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "유효하지 않은 값") }
        return ResponseEntity.badRequest().body(
            ApiResponse(status = 400, message = "유효성 검증 실패", data = errors)
        )
    }

    @ExceptionHandler(DuplicateEventException::class)
    fun handleDuplicate(ex: DuplicateEventException): ResponseEntity<ApiResponse> {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            ApiResponse(status = 409, message = ex.message ?: "중복 이벤트")
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneral(ex: Exception): ResponseEntity<ApiResponse> {
        log.error("처리되지 않은 예외 발생", ex)
        return ResponseEntity.internalServerError().body(
            ApiResponse(status = 500, message = "서버 내부 오류가 발생했습니다")
        )
    }
}
