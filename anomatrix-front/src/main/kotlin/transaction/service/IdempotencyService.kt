package dev.anomatrix.front.transaction.service

import dev.anomatrix.front.config.RedisConfig
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class IdempotencyService(
    private val redisTemplate: StringRedisTemplate,
) {
    /**
     * 멱등성 키를 Redis에 등록한다.
     * 이미 존재하면 false를 반환(중복), 신규면 true를 반환한다.
     * TTL 24시간 동안 동일 eventId 재처리를 방지한다.
     */
    fun checkAndMark(eventId: String): Boolean {
        val key = "${RedisConfig.IDEMPOTENCY_KEY_PREFIX}$eventId"
        return redisTemplate.opsForValue()
            .setIfAbsent(key, "1", Duration.ofHours(RedisConfig.IDEMPOTENCY_TTL_HOURS)) ?: false
    }

    /**
     * 멱등성 키를 Redis에서 삭제한다.
     * Kafka 발행 실패 시 보상 삭제에 사용한다.
     */
    fun remove(eventId: String) {
        val key = "${RedisConfig.IDEMPOTENCY_KEY_PREFIX}$eventId"
        redisTemplate.delete(key)
    }
}
