# FinGuard — 공공 금융 데이터 기반 기업 리스크 분석 플랫폼

> 공시 데이터, 주가 변동성, 거래량 이상 징후를 분석하여 기업의 위험 신호를 탐지하고,
> 예금자보호 금융상품 정보를 제공하는 백엔드 REST API 플랫폼입니다.

---

## 프로젝트 소개

FinGuard는 일반 투자자와 금융 정보 소비자를 위한 **공공 금융 데이터 기반 리스크 분석 서비스**입니다.

단순 주가 등락 예측이 아닌, **공시 내용의 위험 키워드 탐지**, **비정상적 거래량 급증 감지**, **주가 변동성 측정** 등
다각도의 정량적 지표를 결합하여 기업의 위험 수준을 0~100점으로 정량화합니다.

금융 데이터 리터러시가 부족한 일반 사용자도 직관적으로 위험 여부를 판단할 수 있도록,
분석 근거를 한국어 자연어 형태로 제공합니다.

---

## 개발 목적

| 문제 | 해결 방향 |
|------|-----------|
| 공시 정보는 방대하고 전문적이어서 일반인이 위험 신호를 파악하기 어렵다 | 위험 키워드 자동 탐지 및 점수화 |
| 거래량·변동성 이상 징후를 실시간으로 모니터링하기 어렵다 | 룰 기반 분석 엔진 (향후 AI 모델로 확장) |
| 예금자보호 여부를 상품별로 확인하기 번거롭다 | 통합 예금상품 조회 API 제공 |
| 외부 API 연동 전에도 개발·테스트가 가능해야 한다 | Interface 기반 Mock 클라이언트 패턴 적용 |

---

## 주요 기능

### 기업 리스크 분석
- 최근 30일 주가 데이터 기반 **변동성 측정** (일평균 절대 수익률)
- 최근 5일 vs 이전 25일 **거래량 급증 감지** (2배 이상 급증 시 위험 신호)
- 최근 90일 공시 제목 내 **위험 키워드 탐지** (소송, 횡령, 감사의견, 상장폐지, 영업손실, 불성실공시 등)
- 0~100점 종합 위험 점수 산출 및 3단계 등급 분류

| 등급 | 점수 범위 | 의미 |
|------|-----------|------|
| STABLE (안정) | 0 ~ 39점 | 특이 위험 신호 없음 |
| CAUTION (주의) | 40 ~ 69점 | 일부 위험 지표 감지, 모니터링 필요 |
| DANGER (위험) | 70 ~ 100점 | 복합적 위험 신호 감지, 주의 요망 |

### 예금자보호 정보 조회
- 금융회사명/상품명 키워드 검색
- 예금자보호 적용 여부 확인 (보호 한도: 1인당 최대 5,000만원)

---

## 기술 스택

| 분류 | 기술 |
|------|------|
| Language | Java 25 |
| Framework | Spring Boot 3.4.5 |
| Build | Gradle 9.4.1 |
| ORM | Spring Data JPA (Hibernate 6.6) |
| Validation | Spring Validation (Jakarta Bean Validation) |
| API Docs | SpringDoc OpenAPI 3 (Swagger UI 2.8.0) |
| Database | H2 (기본), PostgreSQL 18.3 (local/운영 프로파일) |
| Container | Docker, Docker Compose |
| Utilities | Lombok |

---

## 사전 준비

- **Java 17 이상** (프로젝트는 Java 25에서 검증됨)
- **Docker Desktop** 설치 및 실행 상태
- **IntelliJ IDEA** (권장) 또는 터미널

---

## 실행 방법 (권장: IntelliJ + Docker)

### Step 1 — 프로젝트 열기

> **주의:** 반드시 `finguard` 폴더를 직접 열어야 합니다.
> 상위 폴더(`lucas_stock`)를 열면 다른 프로젝트가 실행됩니다.

1. IntelliJ IDEA 실행
2. `File` → `Open`
3. `/Users/uje/lucas_stock/finguard` 선택 후 `New Window` 클릭
4. 우측 하단 **"Load Gradle Project"** 팝업 클릭 → Gradle 로딩 완료 대기 (1~2분)

### Step 2 — Docker Desktop 실행

Dock 또는 Applications에서 **Docker Desktop**을 실행하고,
상단 메뉴바에 고래 아이콘(🐳)이 안정적으로 표시될 때까지 대기합니다.

### Step 3 — PostgreSQL 컨테이너 실행

IntelliJ 하단 **Terminal** 탭에서 실행합니다.

```bash
docker-compose up postgres -d
```

아래 로그가 출력되면 정상입니다.

```
Container finguard-postgres Started
```

컨테이너 기동 완료 여부 확인:

```bash
docker-compose logs postgres | tail -3
# → database system is ready to accept connections
```

### Step 4 — Run Configuration 설정 (최초 1회)

1. IntelliJ 우측 상단 실행 버튼 옆 드롭다운 → **"Edit Configurations..."**
2. 좌측 `+` → **"Spring Boot"** 선택
3. 아래 항목 입력:

| 항목 | 값 |
|------|-----|
| Name | `FinGuard (local)` |
| Main class | `com.finguard.FinGuardApplication` |
| Active profiles | `local` |

4. **OK** 저장

### Step 5 — 앱 실행

초록색 ▶ 버튼 클릭

콘솔에 아래 두 줄이 출력되면 정상 기동입니다.

```
Started FinGuardApplication in X.XXX seconds
[DataInitializer] 테스트 데이터 초기화 완료.
```

> 재실행 시에는 `[DataInitializer] 데이터가 이미 존재합니다. 초기화를 건너뜁니다.` 가 출력됩니다. 정상입니다.

### Step 6 — Swagger UI 접속

브라우저에서 열기:

```
http://localhost:8080/swagger-ui.html
```

---

## 프로세스 종료 방법

### Spring Boot 종료

- **IntelliJ:** 콘솔 좌측 빨간 ■ 버튼 클릭
- **터미널에서 실행한 경우:** `Ctrl + C`
- **포트가 이미 사용 중 오류 발생 시** (비정상 종료 후 재실행할 때):

```bash
# 8080 포트를 점유한 프로세스 강제 종료
lsof -ti :8080 | xargs kill -9
```

### PostgreSQL 컨테이너 종료

```bash
# 컨테이너 중지 (데이터 보존)
docker-compose stop postgres

# 컨테이너 + 볼륨 전체 삭제 (데이터 초기화)
docker-compose down -v
```

---

## 터미널로만 실행하는 방법

```bash
cd /Users/uje/lucas_stock/finguard

# 1. PostgreSQL 실행
docker-compose up postgres -d

# 2. Spring Boot 실행 (local 프로파일)
./gradlew bootRun --args='--spring.profiles.active=local'

# 종료: Ctrl + C → docker-compose stop postgres
```

### H2 인메모리 DB로 실행 (Docker 없이 빠른 테스트)

```bash
./gradlew bootRun
```

```
Swagger UI:  http://localhost:8080/swagger-ui.html
H2 Console: http://localhost:8080/h2-console
  JDBC URL: jdbc:h2:mem:finguarddb
  User: sa  /  Password: (공백)
```

---

## DB 접속 정보

| 항목 | 값 |
|------|-----|
| Host | `localhost` |
| Port | `5432` |
| Database | `finguard` |
| User | `finguard` |
| Password | `finguard1234` |

DBeaver, DataGrip, TablePlus 등 GUI 툴에서 위 정보로 접속 가능합니다.

---

## API 명세

> 전체 API 문서: `http://localhost:8080/swagger-ui.html`
> Swagger에서 **"Try it out"** → **"Execute"** 버튼으로 직접 테스트 가능합니다.

### 기업 API

| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/companies` | 전체 기업 목록 조회 |
| GET | `/api/companies?keyword=삼성` | 기업명 키워드 검색 |
| GET | `/api/companies/{id}` | 기업 상세 조회 |
| GET | `/api/companies/{id}/risk` | 기업 리스크 분석 결과 조회 |

**리스크 분석 응답 예시 (`/api/companies/3/risk`):**

```json
{
  "success": true,
  "message": "요청이 성공적으로 처리되었습니다.",
  "data": {
    "companyId": 3,
    "companyName": "네이버",
    "stockCode": "035420",
    "riskScore": 80,
    "riskLevel": "DANGER",
    "riskLevelDescription": "위험",
    "reasons": [
      "거래량 이상 급증 감지 (최근 5일 평균 거래량이 이전 대비 3.1배)",
      "주가 변동성 매우 높음 (일평균 변동률 8.2% — 기준: 6% 초과)",
      "위험 공시 감지 [소송]: \"네이버 공정거래 관련 대규모 소송 제기 공시\"",
      "위험 공시 감지 [불성실공시]: \"네이버 자회사 불성실공시법인 지정 예고\"",
      "위험 공시 감지 [감사의견]: \"네이버파이낸셜 감사의견 한정 공시\""
    ],
    "analyzedAt": "2026-05-11T15:49:00"
  }
}
```

### 예금자보호 API

| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/deposit-products` | 전체 금융상품 목록 |
| GET | `/api/deposit-products?keyword=은행` | 키워드 검색 |

### 관리자 API

| Method | URL | 설명 |
|--------|-----|------|
| GET | `/api/admin/batch-status` | 배치 데이터 수집 상태 조회 |

---

## 초기 더미 데이터

앱 최초 실행 시 아래 데이터가 자동으로 PostgreSQL에 저장됩니다.

| 기업 | 종목코드 | 리스크 점수 | 등급 |
|------|----------|------------|------|
| 삼성전자 | 005930 | 0점 | **STABLE** — 안정적 주가, 일반 공시 |
| 카카오 | 035720 | 45점 | **CAUTION** — 거래량 2.6배 급증 + 영업손실 공시 |
| 네이버 | 035420 | 80점 | **DANGER** — 거래량 3.1배 급증 + 고변동성 + 소송·불성실공시·감사의견 |

---

## 패키지 구조

```
com.finguard/
├── FinGuardApplication.java
│
├── company/                        # 기업 도메인
│   ├── controller/CompanyController.java
│   ├── domain/Company.java
│   ├── dto/CompanyResponse.java
│   ├── repository/CompanyRepository.java
│   └── service/CompanyService(Impl).java
│
├── stock/                          # 주가 도메인
│   ├── domain/StockPrice.java
│   └── repository/StockPriceRepository.java
│
├── disclosure/                     # 공시 도메인
│   ├── domain/Disclosure.java
│   └── repository/DisclosureRepository.java
│
├── deposit/                        # 예금자보호 도메인
│   ├── controller/DepositProductController.java
│   ├── domain/DepositProduct.java
│   ├── dto/DepositProductResponse.java
│   ├── repository/DepositProductRepository.java
│   └── service/DepositProductService(Impl).java
│
├── risk/                           # 리스크 분석 도메인 (핵심)
│   ├── domain/RiskAnalysis.java
│   ├── domain/RiskLevel.java       # STABLE / CAUTION / DANGER
│   ├── dto/RiskAnalysisResponse.java
│   ├── repository/RiskAnalysisRepository.java
│   └── service/RiskAnalysisService(Impl).java
│
├── batch/                          # 배치 상태 관리
│   ├── controller/BatchStatusController.java
│   ├── dto/BatchStatusResponse.java
│   └── service/BatchStatusService.java
│
├── common/                         # 공통 모듈
│   ├── dto/ApiResponse.java        # 공통 응답 래퍼
│   └── client/                     # 외부 API 클라이언트
│       ├── StockApiClient.java         # Interface
│       ├── DisclosureApiClient.java    # Interface
│       ├── DepositProductApiClient.java # Interface
│       ├── dto/                    # 외부 API 응답 DTO
│       └── mock/                   # Mock 구현체 (실제 연동 전)
│
└── global/                         # 전역 설정
    ├── config/JpaAuditingConfig.java
    ├── config/SwaggerConfig.java
    ├── exception/BusinessException.java
    ├── exception/ErrorCode.java
    ├── exception/GlobalExceptionHandler.java
    └── init/DataInitializer.java   # 초기 더미 데이터 적재
```

---

## 향후 개선 계획

### Phase 1: 외부 데이터 연동
- [ ] **OpenDART API** 연동 — 금융감독원 공시 데이터 실시간 수집
- [ ] **KRX / 금융데이터거래소** 연동 — 실시간 주가·거래량 수집
- [ ] **금융감독원 금융상품통합비교공시** API 연동 — 예금상품 자동 갱신
- [ ] **Spring Batch** 도입 — 정기 데이터 수집 및 리스크 재분석 스케줄링

### Phase 2: AI 모델 확장
- [ ] **Python FastAPI** AI 서버 분리 (MSA 구조)
- [ ] 룰 기반 분석 → **머신러닝/딥러닝 모델** 교체 (이상 탐지, NLP 기반 공시 분석)
- [ ] 시계열 예측 모델 도입 (LSTM, Prophet 등)

### Phase 3: 사용자 기능 확장
- [ ] **Spring Security + JWT** 기반 회원/인증 시스템
- [ ] 관심 기업 즐겨찾기 및 위험 알림 서비스
- [ ] **관리자 대시보드** (Thymeleaf 또는 React 프론트엔드)
- [ ] 리스크 히스토리 조회 및 추이 분석

### Phase 4: 운영 인프라
- [ ] **Docker** 기반 CI/CD 파이프라인 (GitHub Actions)
- [ ] 모니터링 (Spring Actuator + Prometheus + Grafana)
