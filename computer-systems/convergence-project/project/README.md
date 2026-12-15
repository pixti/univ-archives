# 팀 프로젝트: 크라우드펀딩 시스템

[🏠 융합프로젝트](../README.md)

---

융합프로젝트 팀 프로젝트의 **최종 제출본**이다. 메이커가 프로젝트와 리워드를 등록하면 관리자가 승인하고, 서포터가 검색해 후원한다. 앞 주차에서 배운 **DB 프로그래밍**(JDBC · 트랜잭션 · MyBatis)과 **네트워크 프로그래밍**(TCP 소켓 · 패킷 설계 · 멀티쓰레드)을 하나로 합친 콘솔 프로그램이다.

| 항목 | 내용 |
|---|---|
| 언어 · DB | Java (JDK 25에서 컴파일 확인), MySQL 8 |
| 라이브러리 | MySQL Connector/J 8.4.0, MyBatis 3.5.19 (그 밖의 프레임워크 없음) |
| 구성 | 서버 1대(DB 포함) + 클라이언트 여러 대(메이커 · 관리자 · 서포터), TCP 포트 9000 |
| 화면 | 텍스트 콘솔 메뉴 |
| 코드 | 자바 42개 파일, 약 7,000줄 (`src/main/java/crowdfunding`) |
| 검사 | DB 파트 검사(10개 항목), 최종 구현 데모(20개 항목, 15분) |

## 목차

1. [시스템 구성](#1-시스템-구성)
2. [요구사항과 메뉴](#2-요구사항과-메뉴)
3. [패키지 구조](#3-패키지-구조)
4. [통신 프로토콜](#4-통신-프로토콜)
5. [DB 설계](#5-db-설계)
6. [동시성 제어](#6-동시성-제어)
7. [실행 방법](#7-실행-방법)
8. [DB 파트 검사](#8-db-파트-검사)
9. [최종 데모 시나리오](#9-최종-데모-시나리오)

## 1. 시스템 구성

![메이커 · 관리자 · 서포터 클라이언트가 TCP 9000으로 서버에 접속하고, 서버는 접속마다 ClientHandler 스레드를 만들어 서비스 · DAO · 커넥션 풀을 거쳐 MySQL에 접근한다](images/architecture.svg)

- 클라이언트는 DB에 **직접 접근하지 않는다**. 요청을 패킷으로 보내면 서버가 DB를 조회 · 갱신하고 결과만 돌려준다.
- 서버는 `accept()`로 접속을 받을 때마다 **ClientHandler 스레드**를 하나 만든다. 여러 사용자가 동시에 접속해도 서로 기다리지 않는다. → [12-3. 멀티쓰레드 서버](../week12-multithreading/12-3-multithreaded-servers.md)
- 모든 스레드가 서비스 객체 하나와 **커넥션 풀** 하나를 함께 쓴다. 풀은 MyBatis의 POOLED DataSource이고, JDBC DAO도 같은 풀에서 연결을 빌린다. → [3-1. 커넥션 풀](../week03-dbcp-transaction/3-1-connection-pool.md)
- 계층은 수업의 MVC 구조를 따른다: **View(콘솔) → Service(트랜잭션 · 검증) → DAO / Mapper → DB**. → [2-2. MVC · DAO · DTO](../week02-jdbc-mvc/2-2-mvc-dao-dto.md)

## 2. 요구사항과 메뉴

최종 데모 점검표의 20개 항목을 모두 구현했다. 각 항목이 어느 메뉴에 있는지 정리하면 다음과 같다.

| # | 사용자 | 기능 | 메뉴 |
|:-:|---|---|---|
| 1 | 메이커 | 프로젝트 기본 정보 등록 | 1 (등록 → 리워드 → 이미지 → 승인 신청을 이어서 진행) |
| 2 | 메이커 | 리워드 등록 후 프로젝트 신청 | 1 · 3 · 2 |
| 3 | 메이커 | 거절 시 수정 및 재신청 | 2 → 수정 후 재신청 |
| 4 | 메이커 | 프로젝트별 펀딩 현황 (총액, 리워드별 신청 · 잔여 수량, 서포터 배송지) | 5 |
| 5 | 메이커 | 리뷰 조회 (최신순) | 6 |
| 6 · 7 | 관리자 | 승인 / 거절과 사유 작성 | 1 |
| 8 | 관리자 | 프로젝트별 펀딩 현황 (최신순) | 2 |
| 9 | 관리자 | 펀딩 현황 정렬 (총액 · 달성률 · 서포터 수, 오름 · 내림) | 3 |
| 10 | 서포터 | 개인정보 수정 | 5 (마이페이지) |
| 11 | 서포터 | 프로젝트 보기 | 1 |
| 12 · 13 | 서포터 | 필터링(이름 · 카테고리 · 진행/마감)과 정렬(모집금액 · 마감임박 · 좋아요) | 2 |
| 14 | 서포터 | 상세 보기, 리워드 신청 (프로젝트당 하나) | 1 → 상세, 3 |
| 15 | 서포터 | 리워드 취소 | 4 |
| 16 | 서포터 | 좋아요 / 좋아요 취소 (한 번 누르면 등록, 다시 누르면 취소) | 1 → 좋아요 |
| 17 | 서포터 | 후원 내역 (프로젝트명, 리워드, 금액, 신청일, 상태, 리뷰 여부) | 4 |
| 18 | 서포터 | 리뷰와 별점 1\~5 (펀딩 성공 프로젝트만) | 4 → 리뷰 작성 |
| 19 | 공통 | 제공 가능 수량 동시성 제어 | [6절](#6-동시성-제어) |
| 20 | 공통 | 로그인 (사용자 유형별 메뉴) | 시작 화면 |

- 그 밖에 서포터 회원가입, 비밀번호 변경, 리워드 수정 · 삭제, 관리자의 개설자 · 후원자 조회와 등록 · 승인 현황, **리워드 이미지 업로드 · 다운로드**를 더 만들었다.
- 한 번 실행한 클라이언트를 재시작하지 않고 모든 기능을 시연할 수 있도록, 기능이 끝나면 알맞은 메뉴로 돌아간다(검사 요구사항).

### 프로젝트 상태

| 승인 상태 (저장) | 의미 | 메이커가 수정 가능? |
|---|---|:-:|
| DRAFT | 작성 중 (기본 정보만 등록) | O |
| PENDING | 승인 대기 | X |
| APPROVED | 승인됨 | X |
| REJECTED | 거절됨 (사유 저장) | O → 재신청 |

- 승인 신청은 **리워드 2개 이상**과 **대표 이미지**가 있어야 된다.
- 진행 상태(시작 전 · 진행 중 · 마감)와 펀딩 결과(성공 · 실패)는 **저장하지 않는다**. 조회할 때마다 오늘 날짜와 모금액으로 계산하므로, 마감일이 지나면 별도 작업 없이 결과가 바뀐다.
- 승인되어도 시작일이 미래이면 서포터 목록에 나오지 않는다.

## 3. 패키지 구조

```text
project/
├── README.md                  이 문서
├── db.properties.example      DB 접속 정보 예시 (db.properties로 복사해 채운다)
├── lib/README.md              필요한 JAR 2개와 내려받을 주소
├── images/                    이 문서의 그림
├── sql/                       검사 · 시연에 쓴 SQL (테이블 확인, 마감 처리, 동시성 확인)
├── *.jpg                      시연용 리워드 이미지 3개
└── src/main/
    ├── resources/
    │   ├── mybatis-config.xml  연결 풀 설정
    │   └── sql/schema.sql · seed.sql   테이블 생성 · 사전 데이터
    └── java/crowdfunding/
        ├── Main.java           DB 파트 검사용 (initDB, resetDB, test01~test10)
        ├── config/             Database: db.properties를 읽어 연결 풀 생성
        ├── dto/                MemberDTO, ProjectDTO, RewardDTO, FundingDTO, ProjectFilter …
        ├── dao/                JDBC DAO 7개 + ProjectMapper · ProjectSqlProvider (MyBatis 동적 SQL)
        ├── service/            CrowdfundingService: 모든 트랜잭션과 입력 검증
        ├── network/            ServerMain, ClientHandler, ClientMain, Protocol, 메뉴 · 액션 클래스
        ├── support/            DatabaseInitializer (스키마 · 사전 데이터), ImageFiles
        └── view/               ConsoleView
```

- **프로젝트 검색은 MyBatis 동적 SQL**로 만들었다(검사 요구사항). `ProjectSqlProvider`가 검색 조건 중 값이 있는 항목만 `WHERE`에 붙이고, 입력값은 `#{}`로 바인딩한다. `ORDER BY`처럼 바인딩할 수 없는 부분은 미리 정한 식 중에서만 고른다. → [5-1. MyBatis](../week05-mybatis/5-1-mybatis.md)
- 나머지 DB 작업은 순수 JDBC `PreparedStatement`로 했다. → [2-1. JDBC 프로그래밍](../week02-jdbc-mvc/2-1-jdbc-programming.md)

## 4. 통신 프로토콜

모든 메시지는 **고정 4바이트 헤더 + 데이터** 형식의 패킷 하나로 주고받는다. 정수는 빅 엔디언(네트워크 바이트 순서)이다. → [10-1. 데이터 경계](../week10-socket-options/10-1-data-boundary.md), [10-3. 직렬화와 패킷](../week10-socket-options/10-3-serialization-and-packet.md)

```text
+----------+----------+--------------------+-------------------------+
| TYPE (1) | CODE (1) | LENGTH (2, 부호 X) | DATA (LENGTH 바이트)     |
+----------+----------+--------------------+-------------------------+
```

| TYPE | 값 | 의미 |
|---|:-:|---|
| REQUEST | 1 | 클라이언트 요청. CODE = 요청 종류 |
| RESPONSE | 2 | 데이터가 있는 응답. CODE = 요청 종류 |
| RESULT | 3 | 처리 결과만 알림. CODE = 결과 코드 |

- **LENGTH 헤더로 데이터 경계를 정한다.** TCP는 메시지 경계가 없으므로, 받는 쪽은 헤더 4바이트를 읽은 뒤 `readFully()`로 LENGTH만큼 끝까지 읽는다.
- 문자열은 `[UTF-8 바이트 길이 2바이트][UTF-8 바이트]`로 담는다. 받은 데이터는 길이 · 개수 · UTF-8 형식을 모두 검사해서, 잘못된 패킷이 와도 서버가 죽지 않는다.
- 응답 텍스트가 65,535바이트를 넘으면 여러 패킷으로 나눈다. 중간 패킷은 CODE = MORE(0x7E), 마지막 패킷은 원래 요청 코드이다.

| 요청 CODE | 담당 | 내용 |
|---|---|---|
| 0x01 · 0x02 | 공통 | 리워드 목록, 리워드 신청(프로젝트 번호 8 + 리워드 번호 8 + 수량 4) |
| 0x10 \~ 0x12 | 공통 | 로그인, 공개 프로젝트 목록, 로그아웃 |
| 0x20 \~ 0x23 | 공통 | 이미지 업로드 시작, 다운로드 요청, 이미지 조각, 전송 끝 |
| 0x30 \~ 0x3A | 메이커 | 프로젝트 등록 · 수정 · 재신청, 리워드 등록 · 수정 · 삭제, 승인 신청, 펀딩 현황, 리뷰 |
| 0x40 \~ 0x45 | 관리자 | 승인 대기, 승인, 거절, 펀딩 현황, 개설자 · 후원자, 등록 · 승인 현황 |
| 0x50 \~ 0x5A | 서포터 | 회원가입, 목록 · 상세 · 카테고리, 내 정보 · 수정 · 비밀번호, 취소, 좋아요, 후원 내역, 리뷰 |

| 결과 CODE | 의미 |
|---|---|
| 1 SUCCESS | 성공 |
| 2 DUPLICATE | 이미 후원한 프로젝트 |
| 3 STOCK | 리워드 재고 부족 |
| 4 CLOSED | 후원할 수 없는 프로젝트 (승인 전 · 시작 전 · 마감) |
| 5 INVALID_REWARD | 그 프로젝트의 리워드가 아님 |
| 6 BAD_REQUEST | 로그인 상태 · 입력 형식 오류 |
| 0x10 LOGIN_FAILED | 아이디 또는 비밀번호 불일치 |
| 0x20 \~ 0x22 | 이미지 없음 · 권한 없음 · 형식 오류 |
| 255 SERVER_ERROR | 서버 내부 오류 (DB 오류 등) |

- 서버는 로그인한 회원 번호와 역할을 **ClientHandler에 저장**해 두고, 메이커 요청은 메이커만, 관리자 요청은 관리자만 처리한다. 클라이언트가 보낸 회원 번호를 믿지 않는다.

### 이미지 전송

- 한 패킷의 데이터는 최대 65,535바이트이므로, 이미지(최대 5 MB)는 **32 KB 조각**으로 나눠 보낸다.
- 순서: 메타데이터(파일 이름 · 형식 · 크기) → `IMAGE_CHUNK` N개(순번 4바이트 + 조각) → `IMAGE_END`
- 받는 쪽은 순번과 전체 크기를 확인한다. 전송 중에는 `setSoTimeout(30초)`로 상대가 멈춰도 무한히 기다리지 않게 한다. → [10-4. 소켓 옵션](../week10-socket-options/10-4-socket-options.md)
- 이미지는 `reward.image_data`(LONGBLOB)에 바이트 그대로 저장한다. JPG · PNG · GIF · BMP · WebP만 받는다.

## 5. DB 설계

![member · category · project · reward · funding · review · project_like 7개 테이블과 외래키 관계](images/erd.svg)

| 설계 | 이유 |
|---|---|
| `funding`에 UNIQUE(supporter_id, project_id) | **프로젝트당 리워드 하나만** 신청할 수 있다는 요구사항을 DB가 보장 |
| 취소는 행을 지우지 않고 `status = CANCELLED` | 후원 내역이 남고, 다시 후원하면 같은 행을 ACTIVE로 되살림 |
| `funding`에 신청 당시 금액 · 배송지 복사 | 나중에 리워드 금액이나 회원 주소가 바뀌어도 후원 기록은 그대로 |
| 외래키 (reward_id, project_id) → reward | **그 프로젝트에 속한 리워드만** 신청 가능 |
| `reward`에 CHECK(0 ≤ remaining_quantity ≤ total_quantity) | 재고가 음수가 되는 것을 DB에서도 막음 |
| `review`에 UNIQUE(funding_id) | 후원 한 건당 리뷰 하나 |
| `project_like`에 UNIQUE(member_id, project_id) | 프로젝트당 좋아요 하나 |
| 진행 상태 · 펀딩 결과는 열로 두지 않음 | 날짜가 지나면 자동으로 바뀌어야 하므로 조회할 때 계산 |

- 정규화와 식별 · 비식별 관계, 인조키 선택은 → [4-1. 트랜잭션 관리와 DB 설계](../week04-db-design/4-1-transaction-and-db-design.md)

## 6. 동시성 제어

![남은 수량 1개인 리워드에 두 서포터가 동시에 신청하면, 먼저 행 잠금을 얻은 쪽만 성공하고 다른 쪽은 재고 부족으로 롤백된다](images/concurrency.svg)

리워드 신청은 하나의 **트랜잭션**으로 처리한다. → [3-2. 트랜잭션](../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md)

1. `setAutoCommit(false)`로 트랜잭션을 시작한다.
2. 서포터 행과 리워드 행을 `SELECT … FOR UPDATE`로 **잠근다**. 같은 리워드를 신청한 다른 트랜잭션은 여기서 기다린다.
3. 이미 후원했는지(DUPLICATE), 펀딩 기간인지(CLOSED), 그 프로젝트의 리워드인지(INVALID_REWARD)를 검사한다.
4. `UPDATE reward … SET remaining_quantity = remaining_quantity − ? WHERE … AND remaining_quantity >= ?`로 **조건과 차감을 한 문장에** 처리한다. 바뀐 행이 0이면 재고 부족이다.
5. 후원 행을 넣고 `commit()`한다. 중간에 하나라도 실패하면 `rollback()`해서 재고와 후원 기록이 함께 되돌아간다.
6. `finally`에서 auto-commit을 원래 값으로 돌려놓고 연결을 풀에 반납한다.

- 자바의 `synchronized`는 쓰지 않았다. 서버 스레드끼리만 막는 `synchronized`와 달리, **DB 행 잠금은 서버가 여러 대여도 정합성을 지킨다**. → [12-2. 쓰레드 동기화](../week12-multithreading/12-2-thread-synchronization.md)
- `ConcurrentFundingMain`은 두 계정(supporter6 · supporter7)으로 각각 접속한 뒤 **같은 순간에** 신청을 보낸다. 클라이언트 두 대를 동시에 실행한 것과 같다. 결과는 항상 한 명 성공, 한 명 STOCK이다.

## 7. 실행 방법

### 준비

1. [lib/README.md](lib/README.md)의 주소에서 JAR 2개를 받아 `lib/`에 넣는다.
2. MySQL 8 서버를 켜고 Workbench에서 DB를 만든다.

```sql
CREATE DATABASE IF NOT EXISTS crowdfunding_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

3. `db.properties.example`을 `db.properties`로 복사하고 계정과 비밀번호를 채운다. 프로그램은 **실행 위치**(이 폴더)의 `db.properties`를 읽는다.
4. IntelliJ에서 이 폴더를 열고 `lib/`의 JAR을 라이브러리로 추가한다. `Main`을 한 번 실행해 `resetDB()`로 테이블과 사전 데이터를 만든다.

### 실행

| 프로그램 | 클래스 | 인자 |
|---|---|---|
| 서버 | `crowdfunding.network.ServerMain` | `[포트]` (기본 9000) |
| 클라이언트 | `crowdfunding.network.ClientMain` | `[서버 IP] [포트]` (기본 127.0.0.1 9000) |
| 동시성 시연 | `crowdfunding.network.ConcurrentFundingMain` | `[서버 IP] [포트]` |

- 다른 노트북에서 접속하려면 같은 네트워크에 연결하고, 서버 PC 방화벽에서 Java의 네트워크 접근을 허용한다.
- 명령줄에서 실행하려면:

```text
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")
java -cp "out;lib/*;src/main/resources" crowdfunding.network.ServerMain
```

(macOS · Linux는 `;` 대신 `:`)

### 사전 데이터 (`resetDB()` 직후)

- 회원 10명: 메이커 `maker1` · `maker2`, 관리자 `admin`, 서포터 `supporter1` \~ `supporter7`, 비밀번호는 모두 `demo1234`
- 카테고리 2개(1 테크, 2 리빙), 프로젝트 6개, 리워드 12개, 후원 5건, 리뷰 0건
- 날짜는 **초기화한 날 기준**으로 들어간다. 검사 당일에 `resetDB()`를 다시 실행한다.

| 번호 | 이름 | 메이커 | 상태 (초기화한 날 기준) |
|:-:|---|---|---|
| 1 | 휴대용 스마트 조명 | maker1 | 진행 중 |
| 2 | 친환경 데스크 정리함 | maker1 | 마감, 120,000 / 100,000원 **성공** → 리뷰 작성용 (supporter1 · supporter5가 후원) |
| 3 | 손안의 미니 키보드 | maker2 | 마감, 목표 **미달** → 리뷰 거절 확인용 |
| 4 | 접이식 텀블러 | maker2 | 진행 중 |
| 5 | 한정판 충전 케이블 | maker1 | 7일 뒤 마감, 리워드 52번 **재고 1개** → 동시성 시연용 |
| 6 | 분리형 수납 바구니 | maker2 | 5일 뒤 시작 → 서포터 목록에 안 나옴 |

- 새로 등록한 프로젝트는 보통 7번, 리워드는 63번부터 나온다(등록 · 삭제 기록에 따라 달라짐).
- 시연용 이미지는 `smart_tumbler.jpg`, `tumbler_set.jpg`, `backup_keyboard.jpg`이다. `tumbler_set.jpg`는 64 KB가 넘어서 **분할 전송** 확인에 쓴다. 업로드할 때는 파일의 전체 경로를 입력한다(따옴표가 있어도 된다).
- 날짜는 `2026-12-07`, 금액은 쉼표 없이 `50000`처럼 입력한다.

## 8. DB 파트 검사

네트워크 없이 DB 기능만 확인하는 중간 검사(10개 항목)용 코드가 `Main.java`에 있다. 한 함수만 주석을 풀어 실행하고, 결과는 Workbench에서 테이블을 조회해 확인한다.

| 함수 | 사용자 | 검사 내용 |
|---|---|---|
| `initDB()` / `resetDB()` | - | 사전 데이터 입력 / 전부 지우고 다시 입력 |
| `test01ViewFundingStatus` | 메이커 | 프로젝트별 펀딩 현황 |
| `test02RegisterProject` | 메이커 | 프로젝트 기본 정보 등록 (나온 번호를 `TEST_PROJECT_ID`에 적음) |
| `test03RegisterReward` | 메이커 | 리워드 등록 후 승인 신청 |
| `test04ApproveProject` | 관리자 | 승인 |
| `test05UpdateProfile` | 서포터 | 개인정보 수정 |
| `test06ViewProjects` · `test07FilterProjects` | 서포터 | 프로젝트 보기 · 필터링 |
| `test08ApplyReward` | 서포터 | 리워드 신청 (중복 신청 거절 확인) |
| `test09RegisterReview` | 서포터 | 리뷰와 별점 |
| `test10ConcurrencyControl` | 서포터 | 재고가 있으면 후원 기록 + 재고 감소, 없으면 둘 다 그대로 |

- `sql/execute.sql`은 검사 중 Workbench에서 실행한 확인용 쿼리, `sql/concurrency.sql`은 프로젝트를 마감시키고 동시성 결과를 확인하는 쿼리이다.

## 9. 최종 데모 시나리오

팀원 4명이 역할을 나눠 15분 동안 시연했다. 평가자가 동시에 보는 화면은 최대 2대로 정했다.

| 역할 | 컴퓨터 | 계정 |
|:-:|---|---|
| A | 서버 + MySQL + Workbench (DB 반영 확인 담당) | - |
| B | 관리자 클라이언트 | admin |
| C | 메이커 클라이언트 → 후반에 서포터 | maker1 → supporter6 |
| D | 서포터 클라이언트 | supporter1 |

| 단계 | 시간 | 내용 |
|:-:|---|---|
| 1 | 0\~1분 | 서버 실행, 클라이언트 3대 접속, 역할별 로그인 |
| 2 | 1\~3분 | C: 프로젝트 등록 → 리워드 2개 → 이미지 업로드 → 승인 신청 |
| 3 | 3\~4분 | B: 거절(사유) → C: 사유 확인 · 수정 · 재신청 → B: 승인 |
| 4 | 4\~5분 | B: 펀딩 현황, 총액 · 달성률 · 서포터 수 오름 · 내림 정렬, 개설자 · 후원자, 성공(2번) · 실패(3번) 확인 |
| 5 | 5\~7분 | D: 개인정보 수정, 검색 · 카테고리 · 진행/마감 필터, 세 가지 정렬과 필터 동시 적용, 상세 · 잔여 수량, 이미지 다운로드 |
| 6 | 7\~9분 | D: 좋아요 · 취소, 후원, 같은 프로젝트 중복 후원 실패, 취소 후 다른 리워드로 재후원 |
| 7 | 9\~10분 | C: 펀딩 현황(총액 · 달성률 · 리워드별 수량 · 배송지), A: DB와 일치 확인 |
| 8 | 10\~11분 | D: 성공 프로젝트 리뷰 작성, 실패 프로젝트 리뷰 거절 확인 / C: 리뷰 최신순 조회 |
| 9 | 11\~13분 | C(supporter6)와 D가 리워드 52번(재고 1)에 **동시에** 신청 → 한 명 성공, 한 명 재고 부족 / A: 재고 0 · 후원 1건 확인 |
| 10 | 13\~15분 | 추가 검사와 질의응답 |

---

[🏠 융합프로젝트](../README.md)
