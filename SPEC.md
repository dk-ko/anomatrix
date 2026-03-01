# SPEC.md — Anomatrix 실시간 카드 결제 이상거래 탐지 시스템

## 1. 프로젝트 목적

- 포트폴리오 겸 사내 PoC 목적의 실시간 카드 결제 이상거래 탐지 시스템
- 대규모 트래픽(1,000~10,000 TPS)을 처리할 수 있는 수평 확장 가능한 아키텍처 설계

---

## 2. 시스템 아키텍처

### 2.1 전체 흐름

```
카드 결제 요청
    │
    ▼
┌─────────────────┐
│  anomatrix-     │   REST API (POST /transaction-event)
│  gateway        │   인증(JWT), RBAC, 멀티테넌시 필터링, 요청 로깅
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  anomatrix-     │   요청 검증, Redis 중복 체크(idempotency key)
│  front          │   Kafka 토픽으로 이벤트 발행
└────────┬────────┘
         │  Kafka (transaction-events 토픽)
         ▼
┌─────────────────┐
│  anomatrix-     │   Kafka 컨슈머, 룰 엔진 평가
│  core           │   통계 모델 평가, ML 모델 추론
│                 │   위험도 스코어링, 대응 액션 결정
│                 │   탐지 결과 MariaDB 저장
└────────┬────────┘
         │  Kafka (alert-events 토픽)
         ▼
┌─────────────────┐
│  anomatrix-     │   Slack/Email 알림 발송
│  alert          │
└─────────────────┘

┌─────────────────┐
│  anomatrix-     │   룰 JSON CRUD API
│  config         │   Redis Pub/Sub으로 Core에 룰 변경 전파
└─────────────────┘

┌─────────────────┐
│  Grafana        │   Prometheus 메트릭 + MariaDB 데이터 시각화
└─────────────────┘
```

### 2.2 Kafka 토픽 설계

| 토픽 | Producer | Consumer | 용도 |
|---|---|---|---|
| `transaction-events` | front | core | 결제 이벤트 전달 |
| `alert-events` | core | alert | 이상 탐지 알림 전달 |
| `transaction-events.DLT` | core | - | 처리 실패 이벤트 격리 |

- 파티션 수: 최소 12개 (TPS 대비 컨슈머 병렬 처리)
- 파티셔닝 키: `userId` (동일 사용자 이벤트 순서 보장)

---

## 3. 데이터 모델

### 3.1 카드 결제 이벤트 (TransactionEvent)

| 필드 | 타입 | 설명 |
|---|---|---|
| `eventId` | String | 고유 이벤트 ID (`evt-yyyyMMdd-{random}`, 최대 23자) |
| `eventType` | String | 이벤트 유형: `CARD_PAYMENT`, `CARD_ONLINE`, `CARD_OVERSEAS` |
| `timestamp` | Instant | 거래 발생 시각 (ISO 8601) |
| `serviceId` | String | 가맹점(테넌트) 식별자 |
| `userId` | String | 카드 소유자 식별자 |
| `cardId` | String | 카드 식별자 (마스킹 처리) |
| `merchantId` | String | 가맹점 ID |
| `merchantCategory` | String | 가맹점 업종 코드 (MCC) |
| `amount` | BigDecimal | 결제 금액 |
| `currency` | String | 통화 코드 (`KRW`, `USD` 등) |
| `deviceId` | String? | 결제 디바이스 식별자 |
| `ipAddress` | String? | 결제 요청 IP |
| `location` | String? | 결제 위치 (위도,경도 또는 지역명) |
| `country` | String? | 결제 국가 코드 |
| `isSuccess` | Boolean | 결제 성공 여부 |
| `channel` | String | 결제 채널: `POS`, `ONLINE`, `MOBILE`, `ATM` |

### 3.2 탐지 결과 (DetectionResult)

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | Long | PK (AUTO_INCREMENT) |
| `eventId` | String | 원본 거래 이벤트 ID (FK) |
| `riskScore` | Double | 종합 위험도 점수 (0.0 ~ 1.0) |
| `riskLevel` | Enum | `LOW`, `MEDIUM`, `HIGH`, `CRITICAL` |
| `action` | Enum | `ALLOW`, `ALERT`, `HOLD`, `BLOCK` |
| `triggeredRules` | JSON | 트리거된 룰 ID 목록 |
| `ruleDetails` | JSON | 각 룰별 상세 결과 |
| `mlScore` | Double? | ML 모델 이상 점수 |
| `processedAt` | Instant | 탐지 처리 시각 |
| `latencyMs` | Long | 처리 소요 시간 (ms) |

### 3.3 탐지 룰 (DetectionRule)

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | String | 룰 고유 ID |
| `name` | String | 룰 이름 |
| `category` | Enum | `FREQUENCY`, `AMOUNT`, `GEO`, `DEVICE`, `PATTERN`, `STATISTICAL` |
| `tenantId` | String? | 특정 테넌트 전용 (null이면 전체 적용) |
| `enabled` | Boolean | 활성화 여부 |
| `priority` | Int | 우선순위 (높을수록 먼저 평가) |
| `condition` | JSON | 룰 조건 JSON |
| `riskWeight` | Double | 위험도 가중치 (0.0 ~ 1.0) |
| `action` | Enum | 트리거 시 액션: `ALERT`, `HOLD`, `BLOCK` |

---

## 4. 이상거래 탐지 룰

### 4.1 빈도/금액 기반 룰

| 룰 ID | 설명 | 조건 예시 |
|---|---|---|
| `FREQ_001` | 단시간 다건 결제 | 3분 이내 5건 이상 결제 |
| `FREQ_002` | 단시간 다건 실패 후 성공 | 10분 이내 실패 3회 후 성공 |
| `AMT_001` | 고액 단건 결제 | 단건 100만원 이상 |
| `AMT_002` | 누적 금액 초과 | 1시간 내 누적 300만원 이상 |
| `AMT_003` | 소액 다건 결제 (카드 테스팅) | 5분 이내 1만원 이하 결제 5건 이상 |

### 4.2 지리/위치 기반 룰

| 룰 ID | 설명 | 조건 예시 |
|---|---|---|
| `GEO_001` | 불가능한 이동거리 | 30분 이내 500km 이상 떨어진 위치에서 결제 |
| `GEO_002` | 해외 결제 감지 | 국내 결제 패턴 사용자의 첫 해외 결제 |
| `GEO_003` | 고위험 국가 결제 | 사기 빈발 국가에서의 결제 |

### 4.3 디바이스/패턴 기반 룰

| 룰 ID | 설명 | 조건 예시 |
|---|---|---|
| `DEV_001` | 신규 디바이스 결제 | 최근 등록되지 않은 디바이스에서 결제 |
| `DEV_002` | 비정상 시간대 결제 | 새벽 2~5시 결제 (사용자 평소 패턴 대비) |
| `PTN_001` | 평소와 다른 업종 결제 | 사용자의 과거 MCC 패턴과 불일치 |
| `PTN_002` | 동일 가맹점 반복 결제 | 동일 가맹점에서 짧은 간격 반복 결제 |

### 4.4 통계 기반 탐지

- **이동 평균 이탈**: 사용자별 최근 30일 결제 금액 이동평균 대비 3σ 초과 시 탐지
- **빈도 이상**: 사용자별 일평균 결제 횟수 대비 유의미한 이탈 감지
- Redis Sorted Set으로 슬라이딩 윈도우 기반 통계 유지

### 4.5 ML 모델 기반 탐지

- **알고리즘**: Isolation Forest (비지도 학습 기반 이상치 탐지)
- **학습 데이터**: Kaggle Credit Card Fraud Detection 데이터셋
- **서빙 방식**: 경량 모델은 ONNX Runtime으로 JVM 내장 추론, 복잡한 모델은 별도 Python FastAPI 서비스로 분리
- **피처**: 결제 금액, 시간대, 빈도, 위치 변화, 디바이스 변경 여부 등
- **업데이트**: 모델 재학습 후 ONNX 파일 교체, 무중단 배포

### 4.6 위험도 스코어링

```
최종 riskScore = Σ(각 룰의 riskWeight × 트리거 여부) + mlScore × mlWeight
```

| riskScore 범위 | riskLevel | action |
|---|---|---|
| 0.0 ~ 0.3 | LOW | ALLOW |
| 0.3 ~ 0.6 | MEDIUM | ALERT |
| 0.6 ~ 0.8 | HIGH | HOLD |
| 0.8 ~ 1.0 | CRITICAL | BLOCK |

---

## 5. 인증/인가 및 멀티테넌시

### 5.1 인증

- JWT 기반 인증 (`anomatrix-gateway`에서 처리)
- Access Token / Refresh Token 발급
- API Key 방식도 병행 지원 (외부 시스템 연동용)

### 5.2 RBAC (역할 기반 접근 제어)

| 역할 | 권한 |
|---|---|
| `SUPER_ADMIN` | 전체 테넌트 관리, 시스템 설정, 글로벌 룰 관리 |
| `TENANT_ADMIN` | 소속 테넌트 룰 관리, 탐지 결과 조회, 사용자 관리 |
| `ANALYST` | 탐지 결과 조회, 보류 거래 검토/승인 |
| `VIEWER` | 대시보드 조회만 가능 |

### 5.3 멀티테넌시

- 테넌트(가맹점) 식별: `serviceId` 필드로 구분
- 데이터 격리: 논리적 격리 (동일 DB, `tenant_id` 컬럼 기반 필터링)
- 룰 격리: 글로벌 룰 + 테넌트별 커스텀 룰 지원
- Kafka 토픽은 공유, 컨슈머에서 테넌트별 분기 처리

---

## 6. 인프라 및 배포

### 6.1 기술 스택

| 구성 요소 | 기술 | 버전 |
|---|---|---|
| 언어 | Kotlin | 1.9.22 |
| JVM | Java | 21 |
| 프레임워크 | Spring Boot | 3.4.5 |
| 메시지 브로커 | Apache Kafka (Confluent) | 7.4.1 |
| 캐시/상태 저장 | Redis | 7.2 |
| RDBMS | MariaDB | 11 |
| ML 추론 (JVM) | ONNX Runtime | - |
| ML 서빙 (Python) | FastAPI | - |
| 모니터링 | Prometheus + Grafana | - |
| 빌드 | Gradle (Kotlin DSL) | 8.14 |

### 6.2 배포 환경

- **로컬 개발**: Docker Compose (`docker-compose.yml`)
- **프로덕션**: Kubernetes (Helm Chart)
- 각 모듈은 독립적인 컨테이너 이미지로 빌드
- Kafka, Redis, MariaDB는 별도 StatefulSet 또는 managed 서비스 사용

### 6.3 모니터링 (Grafana)

Prometheus 메트릭 수집 + Grafana 대시보드 구성:

| 대시보드 | 주요 지표 |
|---|---|
| 시스템 현황 | TPS, 처리 지연시간(p50/p95/p99), Kafka lag, 에러율 |
| 이상거래 탐지 | 시간별 탐지 건수, 위험도 분포, 룰별 트리거 빈도 |
| 테넌트별 현황 | 테넌트별 거래량, 탐지율, 평균 위험도 |

---

## 7. 성능 요구사항

| 항목 | 목표 |
|---|---|
| 처리량 | 1,000~10,000 TPS |
| 탐지 지연시간 | 1초 이내 (준실시간) |
| Kafka 컨슈머 lag | 1,000건 미만 유지 |
| 가용성 | 99.9% (PoC 목표) |

### 수평 확장 전략

- `anomatrix-core`: Kafka 컨슈머 그룹 내 인스턴스 수 증가로 처리량 확장
- `anomatrix-front`: Stateless, 로드밸런서 뒤에 복수 인스턴스 배치
- Redis: 슬라이딩 윈도우 데이터는 TTL 설정으로 메모리 관리
- MariaDB: 탐지 결과 테이블 시간 기반 파티셔닝

---

## 8. 테스트 전략

### 8.1 단위 테스트

- 각 탐지 룰 엔진의 개별 룰 평가 로직
- 위험도 스코어링 계산 로직
- 서비스 레이어 비즈니스 로직
- 프레임워크: JUnit 5 + MockK

### 8.2 통합 테스트

- Kafka Producer/Consumer 연동 (Testcontainers)
- Redis 슬라이딩 윈도우 통계 (Testcontainers)
- MariaDB JPA Repository (Testcontainers)
- 프레임워크: Spring Boot Test + Testcontainers

### 8.3 E2E 테스트

- 시나리오 기반 테스트: 정상 결제 → 이상 결제 주입 → 탐지 확인 → 알림 발송 확인
- 전체 파이프라인 (Front → Kafka → Core → Alert) 통합 검증
- 부하 테스트: k6 또는 Gatling으로 목표 TPS 달성 여부 확인

---

## 9. 데이터 소스

- **학습/테스트 데이터**: [Kaggle Credit Card Fraud Detection](https://www.kaggle.com/datasets/mlg-ulb/creditcardfraud) 데이터셋
- 284,807건의 거래 데이터 (492건 사기 거래 포함)
- 데이터 파이프라인: CSV → 전처리 → Kafka 토픽 주입 스크립트 제공
- 시나리오별 테스트 데이터 생성 유틸리티 구현

---

## 10. 구현 우선순위 (마일스톤)

### Phase 1: 핵심 파이프라인
1. `anomatrix-front`: 거래 이벤트 수신 API + Kafka 발행
2. `anomatrix-core`: Kafka 소비 + 룰 기반 탐지 (빈도/금액 룰)
3. `anomatrix-alert`: Slack 알림 발송
4. 단위 테스트 + Testcontainers 통합 테스트

### Phase 2: 탐지 고도화
5. 지리/위치 기반 룰 구현
6. 디바이스/패턴 기반 룰 구현
7. 통계 기반 탐지 (Redis 슬라이딩 윈도우)
8. 위험도 스코어링 + 보류/차단 액션

### Phase 3: ML + 인프라
9. ML 모델 학습 (Isolation Forest) + ONNX 변환
10. ONNX Runtime JVM 내장 추론
11. Prometheus 메트릭 수집 + Grafana 대시보드
12. `anomatrix-config`: 룰 관리 API + Redis Pub/Sub

### Phase 4: 인증/멀티테넌시 + 배포
13. `anomatrix-gateway`: JWT 인증 + RBAC
14. 멀티테넌시 데이터 격리
15. Kubernetes Helm Chart 구성
16. E2E 테스트 + 부하 테스트
