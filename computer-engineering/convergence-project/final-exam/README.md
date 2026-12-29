# 융합프로젝트 기말고사 대비

[🏠 융합프로젝트](../README.md) · 다음: [1. DB 프로그래밍 ▶](1-db-programming.md)

---

> ⏱ **시험 직전이면 [컴퓨터네트워크 · 융합프로젝트 한 파일 요약](../../final-exam-cram.md)부터 본다.** 두 과목의 핵심 규칙, 계산 예시, RIP + BGP 예제, OX 함정을 한 파일에 모았다.

**1\~12주차 전 범위**(DB 프로그래밍 + 네트워크 프로그래밍)와 [팀 프로젝트(크라우드펀딩 시스템)](../project/README.md)에서 시험에 자주 나오는 핵심 규칙(★)과 함정(⚠)을 유형별 문제로 모았다.

- 문제를 먼저 풀어 본 뒤 **"정답 보기"**, **"풀이 보기"** 를 눌러 맞춰 본다.
- 마지막에 [4. 실전 모의고사](4-mock-exam.md)를 시간을 재고 풀어 본다.
- 컴퓨터네트워크(GA1010)의 TCP · UDP · 포트 · 연결 관리와 겹치는 내용은 [두 과목 연결 학습 지도](../../final-exam-bridge.md)에 정리했다. 한 번 공부로 두 과목을 함께 대비할 수 있다.

## 풀 순서

| # | 문서 | 범위 | 핵심 키워드 | 문제 수 |
|:-:|---|:-:|---|:-:|
| 1 | [DB 프로그래밍](1-db-programming.md) | 1 \~ 5주차 | JDBC 6단계, `PreparedStatement`, DBCP, ACID · 격리 수준, Service 트랜잭션, DB 설계, MyBatis | 9 |
| 2 | [소켓 기초](2-socket-basics.md) | 6 · 7 · 9주차 | 프로토콜 3요소 · TLV, IO 스트림(기반 · 보조), 포트 3구간, 빅 엔디안, `ServerSocket` · `accept()`, SYN/accept 큐, UDP | 9 |
| 3 | [데이터 경계 · 소켓 종료 · 직렬화 · 옵션 · 멀티쓰레드](3-boundary-options-thread.md) | 10 · 12주차 + 프로젝트 | 바이트 스트림과 길이 헤더, `close()` vs Half-Close, 직렬화, 소켓 옵션 5종, `Thread` · `Runnable`, `synchronized` | 10 |
| 4 | [**실전 모의고사**](4-mock-exam.md) | 전체 | O/X 10문항 · 단답/빈칸/코드 추적 10문항 · 서술/설계 4문항 | 24 |

## 한 장 요약

| 영역 | 꼭 외울 것 |
|---|---|
| JDBC 절차 | 드라이버 로드 → `Connection` → `Statement`/`PreparedStatement` → SQL 실행 → `ResultSet` → **역순 close**(`rs → pstmt → conn`). 열 · `?` 번호는 **1부터**, 커서는 처음에 첫 행 앞(BOF) → `next()` 필수 |
| SQL 실행 | `executeQuery` = SELECT → `ResultSet` / `executeUpdate` = INSERT · UPDATE · DELETE → 적용 행 수 `int` / `execute` = 모든 SQL → `boolean` |
| SQL 인젝션 | 문자열 연결(`Statement`)은 입력이 SQL 문법으로 해석됨 → `PreparedStatement`의 `?` 바인딩으로 방지 |
| 커넥션 풀(DBCP) | `getConnection()` = 대여(Idle→Active), `close()` = **반납**(Active→Idle, 연결 끊지 않음). `maxTotal ≥ initialSize`, `maxIdle ≥ minIdle`, **`maxTotal = maxIdle`** 권장 |
| 트랜잭션 · 격리 | ACID(원자성 · 일관성 · 격리성 · 지속성). 새 연결은 `autoCommit = true` → `setAutoCommit(false)` 후 `commit()`/`rollback()`. **트랜잭션은 커넥션 단위** → 여러 DAO는 **Service**가 같은 `Connection`을 넘겨 묶는다 |
| DB 설계 · MyBatis | 1:N의 FK는 **N 쪽**, N:M은 중간 테이블, PK와 FK 이름 통일. MyBatis `openSession()`은 **autoCommit false** → 변경 뒤 `session.commit()`. 컬럼 = 프로퍼티면 `resultType`, 다르면 `resultMap` |
| 프로토콜 · TLV | 3요소 = **구문**(무엇을: 포맷) · **의미**(어떻게: 해석 · 동작) · **타이밍**(언제: 이벤트). TLV = 고정 길이 Type · Length + 가변 Value. LENGTH는 글자 수가 아니라 **UTF-8 바이트 수** |
| IO 스트림 | 방향(입력 · 출력), 데이터(바이트 · 문자), 기능(**기반**: 대상에 직접 / **보조**: 기반에 연결해서만). `read()` 끝 = `-1`, `readLine()` 끝 = `null`(줄바꿈 제거됨). 버퍼 출력 후 반드시 **`flush()`** |
| 포트 · 바이트 순서 | 잘 알려진 **0\~1023**, 등록된 **1024\~49151**, 동적 **49152\~65535**. 네트워크 바이트 순서 = **빅 엔디안**(자바 `DataOutputStream`은 기본 빅 엔디안) |
| TCP 서버 · 큐 | `ServerSocket` = 대기 소켓(스트림 없음), `accept()` 반환 `Socket` = 통신 소켓. **클라이언트 N명 → 서버 소켓 N + 1개**. 자바에는 **`listen()` 메소드가 없다**(`bind()` 안에서 수행). OS 커널: 진행 중 = SYN 큐, 완료 · `accept()` 전 = accept 큐(`queueLimit`) |
| UDP · Connected | `DatagramSocket` 하나로 1:N 통신, `DatagramPacket`에 매번 상대 IP · 포트 포함. Connected UDP의 `connect()`는 핸드셰이크가 없어 잘못된 주소라도 연결 시점 오류가 안 남 |
| 데이터 경계 | TCP = 바이트 스트림(경계 없음: `write()` 1회 ≠ `read()` 1회) → `readFully()`/`readNBytes()` + 길이 헤더(TLV)로 해결. UDP = 데이터그램(경계 유지, 버퍼보다 크면 잘림) |
| 소켓 종료 | `close()` = 양방향 종료(미수신 데이터 유실 위험). **Half-Close**: `shutdownOutput()` = 출력만 닫고 **FIN 전송**, 수신은 계속 가능(`shutdownInput()`은 FIN 안 보냄). 정상 종료 = `-1`/`null`/`EOFException`, 비정상(RST) = `SocketException` |
| 직렬화 · 소켓 옵션 | `ObjectOutputStream`을 **먼저** 생성(교착 방지). 옵션 설정 시점: 클라이언트 `connect()` 전, 서버 대기 `bind()` 전, 통신 `accept()` 직후. `TCP_NODELAY`(Nagle 끔), `SO_LINGER(true,0)`(RST 강제 종료), `SO_TIMEOUT`(`SocketTimeoutException`), `SO_REUSEADDR`(TIME_WAIT 재사용) |
| 멀티쓰레드 | **Stack만 쓰레드마다 따로**, Heap · Method 영역은 **공유**(동기화 대상). `run()` 직접 호출 ❌ → **`start()`** 로 시작. 다중 상속 불가 → `Runnable` 권장. `synchronized`는 **객체당 lock 1개**, 필요한 임계 영역만 잠금 |

## 시험 직전 확인

- [ ] `try-with-resources`에서 자원 생성 순서와 `close()` 역순을 바로 쓸 수 있다.
- [ ] Service가 `Connection` 하나를 얻어 `setAutoCommit(false)` 후 두 DAO에 넘기고 `commit()` / `rollback()` / `close()` 하는 구조를 그릴 수 있다.
- [ ] `ServerSocket`과 `Socket`의 차이, 클라이언트 N명일 때 서버 소켓 수(`N + 1`), SYN 큐와 accept 큐의 차이를 설명할 수 있다.
- [ ] `"안녕".length()`(2)와 UTF-8 바이트 길이(6) 차이를 구분하고, `read()` vs `readFully()` 차이를 설명할 수 있다.
- [ ] `close()`, `shutdownOutput()`, `shutdownInput()`의 FIN 전송 여부와 수신 가능 여부를 구별할 수 있다.
- [ ] 소켓 옵션 5가지(`TCP_NODELAY`, `SO_LINGER`, `SO_TIMEOUT`, `SO_KEEPALIVE`, `SO_REUSEADDR`)의 용도와 설정 시점을 구분할 수 있다.
- [ ] `synchronized`가 같은 객체 락을 공유할 때만 상호 배제된다는 점과, `Runnable` 1개를 여러 `Thread`에 넘길 때 필드가 공유된다는 점을 설명할 수 있다.

---

[🏠 융합프로젝트](../README.md) · 다음: [1. DB 프로그래밍 ▶](1-db-programming.md)
