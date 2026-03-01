# PROGRESS.md — Anomatrix 구현 진행 현황

## 현재 위치

**Phase 1: 핵심 파이프라인** 중 `anomatrix-front` 모듈 완성 단계

---

## 완료된 작업

### 인프라 전환 (PostgreSQL → MariaDB)

- [x] `docker-compose.yml` — `postgres:15` → `mariadb:11` 교체 (포트 3306, volume `mariadb_data`)
- [x] `anomatrix-core/build.gradle.kts` — `postgresql:42.7.5` → `mariadb-java-client:3.3.3`
- [x] `anomatrix-core/application.properties` — JDBC URL, 드라이버를 MariaDB로 변경

### anomatrix-front 의존성 및 설정

- [x] `anomatrix-front/build.gradle.kts` — Redis, Kafka, MariaDB, Jackson 의존성 추가
- [x] `anomatrix-front/application.properties` 신규 생성 — MariaDB, Redis, Kafka Producer, JPA 설정

### 데이터 모델 (계좌 이체 → 카드 결제)

- [x] `TransactionEventDto.kt` — 계좌 필드(`accountIdFrom/To`, `accountCreatedAt`) 제거, 카드 필드(`cardId`, `merchantId`, `merchantCategory`, `country`) 추가, Jakarta Validation 적용
- [x] `EventLog.kt` — DTO와 동기화, `createdAt`을 `var` + nullable로 변경 (JPA Auditing 호환)

### 핵심 비즈니스 로직

- [x] `KafkaProducerConfig.kt` — 토픽 이름 상수 (`transaction-events`)
- [x] `RedisConfig.kt` — 멱등성 키 prefix, TTL 상수
- [x] `IdempotencyService.kt` — Redis `setIfAbsent()`로 원자적 중복 체크 (TTL 24시간)
- [x] `DuplicateEventException.kt` — 중복 이벤트 예외 클래스
- [x] `EventLogService.kt` — DTO → Entity 변환 후 JPA 저장
- [x] `TransactionEventService.kt` — Redis 중복 체크 → DB 저장 → Kafka 발행 (파티션 키: `userId`)
- [x] `GlobalExceptionHandler.kt` — 400(유효성) / 409(중복) / 500(서버 오류) 응답 처리
- [x] `TransactionEventController.kt` — `@Valid` 추가, 불필요한 `EventLogService` 직접 의존 제거, 응답 body 개선

### 빌드 이슈 해결

- [x] `spring-kafka:4.0.0-M2`가 Spring Framework 7.0 (Kotlin 2.1 필요)을 끌어오는 문제 → Spring Boot BOM import로 호환 버전 자동 해결 (front, core 모듈 모두 적용)

---

## 남은 작업

### Phase 1 잔여 (anomatrix-front)

- [ ] 단위 테스트 작성 — `TransactionEventService`, `IdempotencyService`, `EventLogService`
- [ ] 통합 테스트 — Testcontainers (MariaDB, Redis, Kafka) 기반 E2E 흐름 검증
- [ ] 실제 인프라 기동 후 curl 수동 테스트 (정상 200, 중복 409, 유효성 실패 400)

### Phase 1 잔여 (다른 모듈)

- [ ] `anomatrix-core` — Kafka 컨슈머, 룰 엔진 평가, 탐지 결과 MariaDB 저장
- [ ] `anomatrix-alert` — Slack 알림 발송

### Phase 2~4

SPEC.md 10절 참조. 지리/디바이스 룰, 통계 탐지, ML 모델, Gateway 인증 등.

---

## 주의할 점

### spring-kafka 버전

`spring-kafka:4.0.0-M2`는 Spring Framework 7.0-M4를 전이 의존으로 가져오며, 이는 Kotlin 2.1을 요구한다. 현재 프로젝트가 Kotlin 1.9.22를 사용하므로, **명시적 버전 지정 대신 Spring Boot BOM(`spring-boot-dependencies`)에 버전 관리를 위임**해야 한다. `CLAUDE.md`에 기재된 `Spring Kafka 4.0.0-M2`는 실제로 사용할 수 없다.

### Spring Boot BOM import 패턴

`io.spring.dependency-management` 플러그인만 적용하고 `org.springframework.boot` 플러그인은 `apply false`인 구조이므로, 각 서브모듈에서 BOM을 명시적으로 import해야 버전 없는 의존성이 해석된다:

```kotlin
the<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension>().apply {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:$springBootVersion")
    }
}
```

### docker-compose 전환 시

기존 `pgdata` volume에 PostgreSQL 데이터가 남아있을 수 있다. `docker-compose down -v`로 기존 volume을 정리한 후 `docker-compose up -d`로 새로 시작해야 한다.

### EventLog createdAt 필드

`@CreatedDate`를 사용하므로 `JpaConfig`에 `@EnableJpaAuditing`이 반드시 필요하다 (현재 적용됨). `var createdAt: LocalDateTime? = null`로 선언해야 JPA Auditing이 값을 주입할 수 있다.

### Kafka 발행 실패 시 데이터 정합성

현재 `TransactionEventService.publishTransactionEvent()`는 `@Transactional` 안에서 DB 저장 후 Kafka를 발행한다. Kafka 발행이 실패하면 DB 트랜잭션은 롤백되지만, Redis 멱등성 키는 이미 설정된 상태로 남는다. 재시도 시 중복으로 판정될 수 있으므로, 추후 보상 로직이나 Transactional Outbox 패턴 도입을 검토해야 한다.
