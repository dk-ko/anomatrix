# CLAUDE.md

# 언어
- 모든 응답은 한국어로 할 것
- 코드 주석도 한국어로 작성
- 커밋 메시지는 한국어로 작성
- 기술 용어(API, React, TypeScript 등)는 영어 그대로 사용

이 파일은 Claude Code(claude.ai/code)가 이 저장소에서 작업할 때 참고하는 가이드입니다.

## 프로젝트 개요

Anomatrix는 Kafka, Redis, MariaDB 기반의 실시간 카드 결제 이상거래 탐지 엔진입니다. 대량의 금융 거래 이벤트를 처리하고, 비정상적인 행동 패턴을 감지하여 알림을 트리거합니다. Kotlin + Spring Boot로 작성되었습니다.

## 빌드 및 실행 명령어

```bash
# 인프라 실행 (Kafka, Redis, MariaDB, Zookeeper)
docker-compose up -d

# 전체 모듈 빌드
./gradlew build

# 단일 모듈 빌드
./gradlew :anomatrix-front:build

# 테스트 실행
./gradlew test
./gradlew :anomatrix-front:test          # 단일 모듈

# 예제 앱 실행
./gradlew :anomatrix-example:bootRun
```

## 기술 스택

- **Kotlin 1.9.22** / **Java 21** (jvmToolchain)
- **Spring Boot 3.4.5** (Gradle Kotlin DSL)
- **Spring Kafka** (Spring Boot BOM 관리 버전), **Spring Data JPA**, **Spring Data Redis**
- **MariaDB 11**, **Redis 7.2**, **Confluent Kafka 7.4.1**
- **JUnit 5** 테스트 프레임워크

## 멀티 모듈 아키텍처

| 모듈 | 역할 |
|---|---|
| `anomatrix-front` | 이벤트 수신 REST API, 유효성 검증, Kafka 프로듀서 (가장 개발 진행됨) |
| `anomatrix-core` | Kafka 컨슈머, 룰 평가, 이상 탐지, MariaDB 저장 |
| `anomatrix-config` | 룰 JSON 관리, Redis Pub/Sub으로 Core에 전달 |
| `anomatrix-alert` | 알림 발송 (Slack, Email) |
| `anomatrix-gateway` | API Gateway (인증, 필터링, 로깅) |
| `anomatrix-common` | 모듈 간 공유 코드 |
| `anomatrix-example` | 데모/예제 Spring Boot 앱 |

**이벤트 흐름**: 클라이언트 → Gateway → Front(검증, Redis 중복체크, Kafka 발행) → Core(소비, Redis 룰 캐시 평가, 이상 탐지, MariaDB 저장) → Alert(알림 발송)

## 패키지 구조 컨벤션

`dev.anomatrix` 하위에 도메인 중심 패키지 구조를 사용합니다:

```
src/main/kotlin/
├── [도메인]/              # 예: transaction, eventlog
│   ├── controller/       # @RestController
│   ├── dto/              # Data Transfer Objects
│   ├── entity/           # JPA @Entity
│   ├── repository/       # JpaRepository 인터페이스
│   └── service/          # @Service 비즈니스 로직
└── config/               # @Configuration 설정 클래스
```

## Git 컨벤션

- **브랜치 네이밍**: `feature/#[이슈번호]-[설명]`
- **커밋 형식**: `#[이슈번호] | [타입]: [설명]` (예: `#16 | feat: EventLog JPA 설정 추가`)
- **커밋 타입**: `feat`, `fix`, `chore`, `docs`, `refactor`, `test`
- **PR/이슈 설명**: 한국어로 작성

## 인프라 (docker-compose.yml)

MariaDB: `localhost:3306` (user/pass/db: `anomatrix`)
Redis: `localhost:6379`
Kafka: `localhost:9092` (컨슈머 그룹: `anomatrix-group`)
Zookeeper: `localhost:2181`

## 아키텍처 결정 사항

### spring-kafka 버전 — BOM에 위임 (명시적 버전 지정 금지)

`spring-kafka:4.0.0-M2`는 Spring Framework 7.0-M4를 전이 의존으로 가져오며, Kotlin 2.1을 요구한다. 현재 프로젝트는 Kotlin 1.9.22이므로 **호환되지 않는다**. `spring-kafka`는 반드시 버전 없이 선언하고, Spring Boot BOM이 해석하도록 한다.

### 서브모듈 의존성 관리 — Spring Boot BOM import 필수

루트의 `org.springframework.boot` 플러그인이 `apply false`이므로, 서브모듈에서 버전 없는 의존성을 쓰려면 BOM을 명시적으로 import해야 한다:

```kotlin
the<io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension>().apply {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:$springBootVersion")
    }
}
```

### anomatrix-front 이벤트 처리 파이프라인

`TransactionEventService.publishTransactionEvent()` 처리 순서:
1. **Redis 멱등성 체크** — `setIfAbsent(key, "1", 24h)` 원자적 중복 방지
2. **EventLog DB 저장** — JPA를 통해 MariaDB에 이벤트 기록
3. **Kafka 발행** — `transaction-events` 토픽, 파티션 키는 `userId`

### 알려진 제약 — Kafka 발행 실패 시 멱등성 키 불일치

`@Transactional` 내에서 DB 저장 후 Kafka 발행이 실패하면, DB는 롤백되지만 Redis 멱등성 키는 남아있어 재시도 시 409 중복 응답이 발생할 수 있다. 추후 Transactional Outbox 패턴 도입을 검토해야 한다.

# Git 규칙
- 브랜치 이름: feature/기능명 또는 fix/버그명
- 커밋 메시지: 한국어로 작성, Conventional Commits 형식
  - feat: 새 기능
  - fix: 버그 수정
  - refactor: 리팩토링
  - docs: 문서 수정
- PR 설명: 변경 내용, 테스트 방법, 주의사항 포함
- 커밋은 작은 단위로 나눠서 할 것

# PR 규칙
- PR 제목 형식: #이슈번호 | 타입: 설명
  - 예시: #13 | feat: 이상거래 탐지 룰 엔진 구현
  - 예시: #7 | fix: WebSocket 연결 끊김 오류 수정
  - 예시: #21 | refactor: 탐지 엔진 모듈 분리
- 타입: feat, fix, refactor, docs, test, chore
- PR 생성 전에 반드시 관련 이슈 번호를 확인할 것
- PR 본문에 "Closes #이슈번호" 포함하여 머지 시 이슈 자동 종료

# 커밋 규칙
- 커밋 메시지 형식: #이슈번호 | 타입: 설명
  - 예시: #13 | feat: 규칙 기반 탐지 엔진 구현
  - 예시: #7 | fix: Redis 연결 타임아웃 처리
- 하나의 커밋에 하나의 작업만 포함
