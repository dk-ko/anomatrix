# anomatrix
Anomatrix는 Kafka와 Redis 기반의 실시간 이상 거래 탐지 엔진 입니다.
금융 서비스에서 발생하는 수많은 거래 이벤트를 처리하고, 사용자 행동 패턴을 파악해 비정상적인 거래를 빠르게 감지하고 알림 또는 자동 조치를 수행합니다.

## 주요 기능
- Kafka 기반의 분산 이벤트 수집 및 처리
- Redis를 활용한 실시간 상태 추적 및 조건 평가
- JSON 기반의 룰 정의 및 동적 적용
- Slack, Email 등의 실시간 이상 알림 발송
- PostgreSQL을 통한 이벤트 저장 및 분석

## 아키텍처 구성
### 이벤트 플로우
![Flow Chart.png](image%2FFlow%20Chart.png)

### 아키텍처
![시스템 아키텍처v0.3.png](image%2F%EC%8B%9C%EC%8A%A4%ED%85%9C%20%EC%95%84%ED%82%A4%ED%85%8D%EC%B2%98v0.3.png)

- API Gateway : 인증, 필터, 로깅
- Anomatrix-front:
    - 이벤트 유효성 검사
    - Redis: 이벤트 ID 중복 체크
    - Kafka: 중복이 아닌 이벤트만 전송
- Kafka: 비동기 전송 및 장애 메세지 격리
- anomatrix-core:
    - kafka-consumer
    - Redis: 룰 캐시 조회 (config-server에서 push 된 룰)
    - 이상 여부 판단 및 저장 (추후 데이터 활용)
    - Redis: 알림 중복 방지 키 저장
- anomatrix-config:
    - 룰 JSON 관리
    - Redis Pub/Sub으로 Push
- anomatrix-alert: Slack, Email 등으로 알림 발송

## 적용 사례
- 3분 이내 5회 이상 송금 시 자동 차단
- 1백만원 이상 고액 송금 시 경고 알림
- 동일 계좌에 다수 사용자가 반복 입금 시 이상 탐지
- TODO 기타 사례 더 추가 