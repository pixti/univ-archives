# 융합프로젝트 (GA1011)

[🏠 컴퓨터 시스템](../README.md)

2026학년도 2학기 융합프로젝트 정리본이다. 강의 슬라이드와 수업 필기(블로그 글), 강의 예제 코드를 합쳐 주차별로 정리하였다. 수업은 세 부분으로 이루어진다.

| 파트 | 주차 | 내용 |
|---|---|---|
| 🗄 **DB 프로그래밍** | 1 ~ 5 | MySQL, JDBC, MVC 계층(DAO · DTO · Service · View), 커넥션 풀(DBCP), 트랜잭션, DB 설계, MyBatis |
| 🔌 **네트워크 프로그래밍** | 6 ~ 12 | 프로토콜 설계, 자바 IO 스트림, 소켓, TCP 클라이언트 · 서버, UDP, 데이터 경계 · 직렬화 · 소켓 옵션, 멀티쓰레드 |
| 🧩 **팀 프로젝트** | 4 ~ 14 | 주제 선정 → 팀 구성 → DB 설계 · 검사 · 발표 → 네트워크 설계 발표 → 구현 · 데모 |

> 💡 네트워크 프로그래밍 파트는 같은 폴더의 [컴퓨터네트워크](../computer-network/README.md) 과목과 이어진다. 컴퓨터네트워크에서 배운 TCP · UDP · 포트 · 연결 관리를 자바 소켓으로 직접 구현하는 수업이라, 노트마다 관련된 컴퓨터네트워크 노트로 링크를 걸어 두었다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 헷갈리기 쉬운 부분, 강의 자료의 오류 |
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명, 수업 기준과 최신 JDK의 차이 |
| 📝 | 수업 중 설명과 질문(블로그 필기) |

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
| - | 🧩 | [팀 프로젝트](project/README.md) | 주제(크라우드 펀딩), 팀 구성, DB 검사 · 설계 발표, 네트워크 설계 발표, 텀 프로젝트 검사 |

- 주차 번호는 강의 일정표를 따랐다. 8 · 11 · 13 · 14주차는 프로젝트 발표 · 구현 주차라서 [팀 프로젝트](project/README.md)에 모았다.
- 블로그 글 번호(예: "10-1강")는 실제 수업 날짜 순서로 매긴 번호라서 일정표의 주차와 다를 수 있다. 각 주차 가이드의 노트 표에 블로그 글 번호를 함께 적었다.
- 같은 블로그 글이 길면 주제별로 노트를 나누었다(예: 블로그 13강 → 12-1 · 12-2 · 12-3).

## 📁 구조

```
convergence-project/
├── README.md                     과목 가이드 (이 문서)
├── week06-socket-overview/
│   ├── README.md                 주차 가이드 (노트 목록, 핵심 정리, 예제 코드)
│   ├── 6-1-....md                노트 (블로그 글 · 주제 단위)
│   └── code/                     강의 예제 코드 (README + .java)
├── ...
└── project/                      팀 프로젝트 안내 · 발표 (01 ~ 07, 시간순)
```

## ▶ 코드 실행

- 모든 코드는 **JDK 25**로 컴파일과 실행을 확인하였다. 대부분 `package` 선언이 없어 `java 파일이름.java`로 바로 실행할 수 있다.
- **네트워크 예제**는 서버와 클라이언트를 **터미널 두 개**에서 실행한다. 서버를 먼저 띄운 뒤 클라이언트를 실행한다. 포트 번호와 실행 순서는 각 `code/README.md`에 적었다.
- **DB 예제**(1 · 2주차)는 MySQL 서버와 `mydb` 데이터베이스가 필요하다. 2주차 게시판은 Gradle 프로젝트이며, DB 접속 정보는 `db.properties.example`을 `db.properties`로 복사해 채운다(`db.properties`는 `.gitignore` 대상이라 저장소에 올라가지 않는다).
- README의 코드 블록은 자바프로그래밍과 같은 `SyncCode` 도구로 `.java` 파일에서 채운다. 이 폴더에서 다음과 같이 실행한다.

```text
java -Dstdout.encoding=UTF-8 ../../programming-and-algorithms/java-programming/tools/SyncCode.java          # README 갱신
java -Dstdout.encoding=UTF-8 ../../programming-and-algorithms/java-programming/tools/SyncCode.java --check  # 확인만
```

- 원본 강의 자료(PDF · pptx)는 `.gitignore`로 제외했다.
