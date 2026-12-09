# Week 03: 커넥션 풀과 트랜잭션

[🏠 융합프로젝트](../README.md) · **3주차 학습 가이드** · 📑 [3-1](3-1-connection-pool.md) · [3-2](3-2-transaction-and-sql-exception.md)

[◀ 2-2. MVC 모델 (DAO · DTO · Service · View)](../week02-jdbc-mvc/2-2-mvc-dao-dto.md) · 다음: [3-1. 커넥션 풀 (DBCP · 설정 파일 · Fat JAR) ▶](3-1-connection-pool.md)

융합프로젝트(GA1011) 3주차 정리이다. Commons DBCP2로 커넥션 풀을 만들고 DB 접속 정보를 설정 파일로 분리한 뒤, 트랜잭션(ACID · 격리 수준 · auto-commit)과 SQL 예외 처리 방법을 다룬다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드 오류 |
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명과 질문 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 3-1 | [커넥션 풀](3-1-connection-pool.md) | 연결 생성 비용과 DBCP, Active · Idle, `initialSize` · `maxTotal` · `maxIdle` · `minIdle`과 논리 오류를 피하는 설정(`maxTotal = maxIdle`), 톰캣 `context.xml` · Gradle 의존성, `db.properties`로 접속 정보 분리(⚠ `db.yml`), `PooledDataSource`와 static 블록, DAO의 `DataSource` · `@RequiredArgsConstructor`, `FileInputStream` vs `getResourceAsStream`, Runnable · Fat JAR(shadow), DTO vs VO |
| 3-2 | [트랜잭션과 SQL 예외 처리](3-2-transaction-and-sql-exception.md) | 트랜잭션 · commit · rollback, ACID, 격리 수준 4단계와 Dirty · Non-Repeatable · Phantom Read(⚠ JDBC 상수값), `setAutoCommit`과 관례 코드, DAO마다 다른 커넥션 문제와 서비스 계층 트랜잭션, `SQLException` 계층 · 메서드 · SQLState, unchecked 예외로 바꿔 던지기, checked vs unchecked(⚠ 롤백 행은 스프링 기본값) |

## 핵심 정리

- ★ **커넥션 풀**
  - **커넥션 풀**은 연결을 미리 만들어 두고 빌려준다.
  - `getConnection()`은 풀에서 빌리기, `close()`는 끊지 않고 **반납**이다.
  - 그래서 풀을 써도 반드시 `close()`(try-with-resources)한다.
- ★ **풀 설정값**
  - `initialSize`(처음 만들 개수)
  - `maxTotal`(동시 최대)
  - `maxIdle`(반납 후 유지할 최대)
  - `minIdle`(최소 유지)
  - `maxTotal >= initialSize`, `maxIdle >= minIdle`, `maxTotal = maxIdle`이 바람직하다(아니면 생성 · 삭제가 반복된다).
- **DB 접속 정보 관리**
  - DB 접속 정보는 `src/main/resources/config/db.properties`에 두고 **클래스패스**(`getClassLoader().getResourceAsStream()`)로 읽는다.
  - `FileInputStream`은 jar로 배포하면 경로가 없어 실패한다.
  - `db.properties`에는 비밀번호가 있으므로 GitHub 등에 공유하지 않는다.
- **풀 생성과 주입**
  - `PooledDataSource`의 **static 블록**은 클래스가 처음 사용될 때 한 번 실행되어 풀을 하나만 만든다.
  - DAO는 `DataSource`를 생성자로 받는다.
- **Fat JAR**
  - **Fat JAR**는 외부 라이브러리까지 포함한 실행 가능한 jar이다(`gradlew clean shadowJar` → `java -jar ...-all.jar`).
- ★ **ACID**
  - 원자성(all or nothing)
  - 일관성(제약 · 규칙 유지)
  - 격리성(동시 실행 = 순차 실행 결과)
  - 지속성(커밋은 장애에도 유지, 로그로 복구)
- ★ **격리 수준**
  - Read Uncommitted(Dirty Read) < Read Committed(Non-Repeatable Read) < Repeatable Read(Phantom Read) < Serializable(모두 막음)
  - 높을수록 무결성 ↑, 성능 ↓.
- ★ **JDBC 트랜잭션**
  - JDBC의 새 연결은 **auto-commit**(SQL마다 바로 커밋)이다.
  - 여러 SQL을 묶으려면 `setAutoCommit(false)` → `commit()` / 실패 시 `rollback()`.
  - 트랜잭션은 **커넥션 단위**이므로 여러 DAO를 묶으려면 서비스가 커넥션 하나를 열어 DAO들에 넘긴다.
- **SQLException 처리**
  - `SQLException`은 checked 예외이고 대부분 복구할 수 없다.
  - 정보(`getSQLState`, `getErrorCode`, `getMessage`)를 남기고 `RuntimeException`으로 감싸 던져 상위 계층에 처리를 강제하지 않는다.

## 예제 코드

3주차의 최종 프로젝트(`PooledDataSource`, DataSource를 받는 `BoardDAO`, `db.properties`, shadow 플러그인)는 2주차 예제와 같은 프로젝트이다 → [2주차 예제 코드 `code/`](../week02-jdbc-mvc/code/README.md#pooleddatasource-커넥션-풀)

트랜잭션 예제(`BoardService.write`, `MemberDAO`)는 슬라이드의 코드 조각이며 노트의 코드 블록으로 정리하였다.

---

[🏠 융합프로젝트](../README.md) · **3주차 학습 가이드** · 📑 [3-1](3-1-connection-pool.md) · [3-2](3-2-transaction-and-sql-exception.md)

[◀ 2-2. MVC 모델 (DAO · DTO · Service · View)](../week02-jdbc-mvc/2-2-mvc-dao-dto.md) · 다음: [3-1. 커넥션 풀 (DBCP · 설정 파일 · Fat JAR) ▶](3-1-connection-pool.md)
