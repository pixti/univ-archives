# 융합프로젝트 (GA1011)

[🏠 컴퓨터 시스템](../README.md)

2026학년도 2학기 융합프로젝트 정리본이다. 강의 슬라이드와 수업 필기, 강의 예제 코드를 합쳐 주차별로 정리하였다. 수업은 두 부분으로 이루어진다.

| 파트 | 주차 | 내용 |
|---|---|---|
| 🗄 **DB 프로그래밍** | 1 \~ 5 | MySQL, JDBC, MVC 계층(DAO · DTO · Service · View), 커넥션 풀(DBCP), 트랜잭션, DB 설계, MyBatis |
| 🔌 **네트워크 프로그래밍** | 6 \~ 12 | 프로토콜 설계, 자바 IO 스트림, 소켓, TCP 클라이언트 · 서버, UDP, 데이터 경계 · 직렬화 · 소켓 옵션, 멀티쓰레드 |

> 💡 네트워크 프로그래밍 파트는 같은 폴더의 [컴퓨터네트워크](../computer-network/README.md) 과목과 이어진다. 컴퓨터네트워크에서 배운 TCP · UDP · 포트 · 연결 관리를 자바 소켓으로 직접 구현하는 수업이라, 노트마다 관련된 컴퓨터네트워크 노트로 링크를 걸어 두었다.

## 📌 기말고사 대비: [여기서 시작](final-exam/README.md)

> ⏱ **시험 직전이면 [컴퓨터네트워크 · 융합프로젝트 한 파일 요약](../final-exam-cram.md)부터 본다.** 두 과목의 핵심 규칙, 계산 예시, RIP + BGP 예제, OX 함정을 한 파일에 모았다.

DB 프로그래밍(1\~5주차)과 네트워크 프로그래밍(6\~12주차) 전 범위의 핵심 규칙, 유형별 문제, 실전 모의고사를 모았다.

| # | 문서 | 핵심 범위 |
|:-:|---|---|
| 1 | [DB 프로그래밍](final-exam/1-db-programming.md) | JDBC, `PreparedStatement`, DBCP, 트랜잭션 · 격리 수준, DB 설계, MyBatis |
| 2 | [소켓 기초](final-exam/2-socket-basics.md) | 프로토콜 · TLV, IO 스트림, 포트 · 엔디안, `ServerSocket` · 큐, UDP |
| 3 | [데이터 경계 · 옵션 · 멀티쓰레드](final-exam/3-boundary-options-thread.md) | 바이트 스트림과 길이 헤더, Half-Close, 직렬화, 소켓 옵션, `synchronized` |
| 4 | [**실전 모의고사**](final-exam/4-mock-exam.md) | O/X · 코드/빈칸 · 서술/설계 24문항 |

- 🔗 [컴퓨터네트워크 ↔ 융합프로젝트 연결 학습 지도](../final-exam-bridge.md)

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 헷갈리기 쉬운 부분, 강의 자료의 오류 |
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명, 수업 기준과 최신 JDK의 차이 |
| 📝 | 수업 중 설명과 질문(수업 필기) |

## 주차별 정리

| 주차 | 파트 | 주제 | 노트 |
|---|---|---|---|
| 1 | 🗄 | [DB 프로그래밍 기초](week01-db-overview/README.md) | DBMS, MySQL 설치와 Workbench, Gradle 프로젝트, JDBC 구조와 접속 URL |
| 2 | 🗄 | [JDBC 프로그래밍과 MVC 모델](week02-jdbc-mvc/README.md) | JDBC 6단계, `Statement` vs `PreparedStatement`(SQL 인젝션), try-with-resources, MVC 계층, DAO · DTO, 싱글톤과 의존성 주입 |
| 3 | 🗄 | [커넥션 풀과 트랜잭션](week03-dbcp-transaction/README.md) | DBCP 설정(`maxTotal` · `maxIdle`), `db.properties`, 트랜잭션 · ACID · 격리 수준, auto-commit, `SQLException` 처리 |
| 4 | 🗄 | [트랜잭션 관리와 DB 설계 기초](week04-db-design/README.md) | Service 계층에서 트랜잭션 묶기, 정규화, 인조키, 식별 · 비식별 관계, 1:1 · 1:N · N:M |
| 5 | 🗄 | [SQL 매퍼 MyBatis](week05-mybatis/README.md) | `mybatis-config.xml`, Mapper XML(`resultType` · `resultMap`), `SqlSession`, Mapper 어노테이션, JDBC와 비교 |
| 6 | 🔌 | [네트워크 프로그래밍 개요와 소켓 기초](week06-socket-overview/README.md) | 클라이언트-서버 모델, 프로토콜 설계(구문 · 의미 · 타이밍, TLV), 자바 IO 스트림(기반 · 보조, 버퍼), 소켓 · 포트 · `InetAddress` · 엔디안 |
| 7 | 🔌 | [TCP 클라이언트](week07-tcp-client/README.md) | `java.net` 클래스, 소켓 프로그래밍 절차, `Socket` 생성과 연결, 스트림 입출력과 `flush()`, 에코 클라이언트 |
| 9 | 🔌 | [TCP 서버와 UDP](week09-tcp-server-udp/README.md) | `ServerSocket` · `accept()`, 대기 소켓과 통신 소켓, 반복 서버, 채팅 · 계산기, `DatagramSocket` · `DatagramPacket`, Connected UDP |
| 10 | 🔌 | [프로그램 구현 개선과 소켓 옵션](week10-socket-options/README.md) | 데이터 경계(길이 헤더 · TLV), `close()`와 Half-Close, 자바 직렬화와 패킷 직렬화, 소켓 옵션(TCP_NODELAY, SO_LINGER, SO_TIMEOUT 등) |
| 12 | 🔌 | [멀티쓰레드](week12-multithreading/README.md) | Thread · Runnable, join · interrupt, `synchronized`와 임계 영역, 멀티쓰레드 에코 · 채팅 서버 |

- 주차 번호는 강의 일정표를 따랐다. 8 · 11 · 13 · 14주차는 팀 프로젝트 발표 · 구현 주차라서 주차 노트 대신 아래 팀 프로젝트로 정리했다.

## 🧩 팀 프로젝트: [크라우드펀딩 시스템](project/README.md)

1\~12주차에서 배운 내용을 모두 합친 최종 제출본이다. 메이커가 프로젝트를 등록하면 관리자가 승인하고, 서포터가 검색해 후원한다.

| 쓰인 내용 | 프로젝트에서 | 배운 주차 |
|---|---|---|
| JDBC · MVC 계층 | DAO · DTO · Service · 콘솔 View | [2주차](week02-jdbc-mvc/README.md) |
| 커넥션 풀 · 트랜잭션 | 후원 · 취소 · 등록을 트랜잭션으로 묶고 실패하면 rollback | [3주차](week03-dbcp-transaction/README.md) · [4주차](week04-db-design/README.md) |
| DB 설계 | 테이블 7개, UNIQUE · CHECK · 복합 외래키로 규칙 보장 | [4주차](week04-db-design/README.md) |
| MyBatis 동적 SQL | 프로젝트 검색 · 필터 · 정렬 | [5주차](week05-mybatis/README.md) |
| TCP 서버 · 클라이언트 | 포트 9000, 로그인한 역할별 메뉴 | [7주차](week07-tcp-client/README.md) · [9주차](week09-tcp-server-udp/README.md) |
| 데이터 경계 · 패킷 | `TYPE · CODE · LENGTH · DATA` 패킷, 이미지 32 KB 분할 전송 | [10주차](week10-socket-options/README.md) |
| 멀티쓰레드 서버 | 접속마다 ClientHandler 스레드, 동시 후원은 DB 행 잠금으로 제어 | [12주차](week12-multithreading/README.md) |

## 한눈에 보기

```mermaid
flowchart LR
    subgraph DB["🗄 DB 프로그래밍 (1 ~ 5주차)"]
        D1["JDBC · MVC<br/>(1 ~ 2주차)"] --> D2["DBCP · 트랜잭션 · 설계<br/>(3 ~ 4주차)"] --> D3["MyBatis<br/>(5주차)"]
    end
    subgraph NET["🔌 네트워크 프로그래밍 (6 ~ 12주차)"]
        N1["프로토콜 · IO 스트림<br/>(6주차)"] --> N2["TCP 클라/서버 · UDP<br/>(7 · 9주차)"] --> N3["경계 · 옵션 · 멀티쓰레드<br/>(10 · 12주차)"]
    end
    D3 --> P["🧩 팀 프로젝트<br/>크라우드펀딩 시스템"]
    N3 --> P
```

## 📁 구조

```
convergence-project/
├── README.md                     과목 가이드 (이 문서)
├── final-exam/                   기말고사 대비 (단원별 문제 · 풀이 · 모의고사)
├── week06-socket-overview/
│   ├── README.md                 주차 가이드 (노트 목록, 핵심 정리, 예제 코드)
│   ├── 6-1-....md                노트 (주제 단위)
│   ├── images/                   핵심 구조 그림 (SVG)
│   └── code/                     강의 예제 코드 (README + .java)
├── ...
└── project/                      팀 프로젝트 최종 제출본 (README + 소스 코드)
```

## ▶ 코드 실행

- 모든 코드는 **JDK 25**로 컴파일과 실행을 확인하였다. 대부분 `package` 선언이 없어 `java 파일이름.java`로 바로 실행할 수 있다.
- **네트워크 예제**는 서버와 클라이언트를 **터미널 두 개**에서 실행한다. 서버를 먼저 띄운 뒤 클라이언트를 실행한다. 포트 번호와 실행 순서는 각 `code/README.md`에 적었다.
- **DB 예제**(1 · 2주차)는 MySQL 서버와 `mydb` 데이터베이스가 필요하다. 2주차 게시판은 Gradle 프로젝트이며, DB 접속 정보는 `db.properties.example`을 `db.properties`로 복사해 채운다(`db.properties`에는 비밀번호가 들어 있으므로 공유하지 않는다).
- README의 코드 블록은 자바프로그래밍과 같은 `SyncCode` 도구로 `.java` 파일에서 채운다. 이 폴더에서 다음과 같이 실행한다.

```text
java -Dstdout.encoding=UTF-8 ../../programming-and-algorithms/java-programming/tools/SyncCode.java          # README 갱신
java -Dstdout.encoding=UTF-8 ../../programming-and-algorithms/java-programming/tools/SyncCode.java --check  # 확인만
```

---

[🏠 컴퓨터 시스템](../README.md)
