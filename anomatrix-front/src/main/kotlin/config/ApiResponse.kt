package dev.anomatrix.front.config

/**
 * API 응답 형식 통일을 위한 공통 DTO
 */
data class ApiResponse(
    val status: Int,
    val message: String,
    val data: Any? = null,
)
