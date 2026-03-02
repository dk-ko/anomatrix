package dev.anomatrix.front.config

/**
 * 로그 출력 시 민감 정보를 마스킹하는 유틸리티
 */
object LogMaskingUtil {

    /**
     * userId를 마스킹한다. 앞 3자리만 노출하고 나머지는 ***로 대체한다.
     * 예: "user12345" → "use***"
     */
    fun maskUserId(userId: String): String {
        if (userId.length <= 3) return "***"
        return userId.substring(0, 3) + "***"
    }
}
