package dev.anomatrix.front.config

object RedisConfig {
    const val IDEMPOTENCY_KEY_PREFIX = "idempotency:"
    const val IDEMPOTENCY_TTL_HOURS = 24L
}
