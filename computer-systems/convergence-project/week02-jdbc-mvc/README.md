# Week 02: JDBC 프로그래밍과 MVC 모델

[🏠 융합프로젝트](../README.md) · **2주차 학습 가이드** · 📑 [2-1](2-1-jdbc-programming.md) · [2-2](2-2-mvc-dao-dto.md) · [💻 예제 코드](code/README.md)

[◀ 1-1. DB 프로그래밍 기초 (DBMS · MySQL · 개발 환경 · JDBC)](../week01-db-overview/1-1-db-programming-basics.md) · 다음: [2-1. JDBC 프로그래밍 (절차 · 자원 해제 · PreparedStatement · ResultSet) ▶](2-1-jdbc-programming.md)

융합프로젝트(GA1011) 2주차 정리이다. JDBC 프로그래밍의 절차와 자원 해제, `Statement`와 `PreparedStatement`, `ResultSet`을 익히고, 게시판 예제를 MVC 계층(View · Service · DAO · DTO)으로 나눈다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드 오류 |
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명과 질문 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 2-1 | [JDBC 프로그래밍](2-1-jdbc-programming.md) | JDBC 6단계, `Class.forName`과 JDBC 4.0 자동 등록, URL 옵션(⚠ `&amp;`는 XML에서만), `ResultSet` getter(열 번호는 1부터), 자원 해제 순서와 try-with-resources, Statement의 약점 · SQL 인젝션 · `PreparedStatement`, `execute` · `executeQuery` · `executeUpdate`, 상속 관계, StringBuilder(⚠ 슬라이드 코드 실수), 커서와 ResultSet 옵션(⚠ 커서 그림의 `getInt("id")`, `CLOSE_CURSORS_AT_COMMIT`, `updateRow`, MySQL은 `TYPE_SCROLL_SENSITIVE` 미지원) |
| 2-2 | [MVC 모델 (DAO · DTO · Service · View)](2-2-mvc-dao-dto.md) | MVC와 Presentation · Service · Persistence 계층(①\~⑥ 흐름), DTO · DAO · VO, Lombok, 싱글톤 패턴과 안티패턴, 의존성 주입, View와 `main`, 호출 흐름, 패키지 구조 |

## 핵심 정리

- ★ **JDBC 절차**
  - **드라이버 로드 → `Connection` → `Statement` → SQL 실행 → `ResultSet` → `close`**
  - 닫는 순서는 연 순서의 역순(`ResultSet` → `Statement` → `Connection`)이다.
- **드라이버 자동 등록**
  - JDBC 4.0부터 `Class.forName()`은 생략할 수 있다(드라이버 자동 등록).
  - 생략하면 `catch (ClassNotFoundException e)`도 지운다.
- ★ **try-with-resources**
  - **try-with-resources**(Java 7)는 괄호 안에 선언한 `AutoCloseable` 자원을 **선언의 역순**으로 자동으로 닫는다.
  - 예외가 나도 닫힌다.
- **번호는 1부터**
  - JDBC의 열 번호와 `?` 번호는 **1부터** 센다.
- ★ **Statement와 PreparedStatement**
  - `Statement`는 값을 문자열 덧셈으로 끼워 넣어야 해서 읽기 어렵고 **SQL 인젝션**(`' OR '1'='1`)에 취약하다.
  - `PreparedStatement`는 `?` 자리에 setter로 값만 바인딩하므로 안전하고 읽기 쉽다.
- ★ **SQL 실행 메소드**
  - `execute`(모든 SQL, `boolean`: `true`면 ResultSet)
  - `executeQuery`(SELECT, `ResultSet`)
  - `executeUpdate`(INSERT · UPDATE · DELETE, 적용된 행 수 `int`)
  - `execute`의 `false`는 실패가 아니다.
- **Statement 상속 구조**
  - `Statement` ← `PreparedStatement` ← `CallableStatement`(저장 프로시저) 순으로 상속하는 인터페이스이다.
- **커서 이동**
  - 커서는 처음에 첫 행 앞(BOF)에 있으므로 값을 읽기 전에 반드시 `next()`를 부른다.
  - 뒤로 가는 커서는 `TYPE_SCROLL_*`로 만든다.
- **MVC 구조**
  - **View → (Controller) → Service → DAO → DB**
  - DAO는 DB 작업을 맡고 결과를 **DTO**에 담아 돌려준다.
  - Service는 DAO를 생성자로 주입받는다.
- **싱글톤 대신 공유**
  - 싱글톤(생성자 `private` + `static` 필드 + `getInstance()`)은 안티패턴으로 보아 쓰지 않는다.
  - 대신 `main`에서 객체를 한 번만 만들어 공유한다.

## 예제 코드 ([`code/`](code/README.md))

IntelliJ Gradle 프로젝트이다. 3주차 커넥션 풀까지 반영한 최종 버전이다.

| 파일 | 차시 | 내용 |
|---|---|---|
| [Main.java](code/README.md#main-객체-조립) | 2-2 · 3-1 | DataSource → DAO → Service → View 조립 |
| [BoardView.java](code/README.md#boardview-view-계층) | 2-2 | View 계층: DTO 목록 출력 |
| [BoardService.java](code/README.md#boardservice-service-계층) | 2-2 | Service 계층: DAO 주입 |
| [BoardDAO.java](code/README.md#boarddao-persistence-계층) | 2-2 · 3-1 | Persistence 계층: `SELECT * FROM BOARD` → `List<BoardDTO>` |
| [BoardDTO.java](code/README.md#boarddto-계층-사이의-데이터) | 2-2 | DTO, Lombok `@Getter` `@Setter` `@ToString` |
| [PooledDataSource.java](code/README.md#pooleddatasource-커넥션-풀) | 3-1 | DBCP2 커넥션 풀, `db.properties`를 클래스패스에서 읽기 |
| [db.properties.example](code/README.md#설정-파일-dbproperties와-buildgradle) | 3-1 | DB 접속 정보의 키 (복사해서 `db.properties`로) |

## ▶ 실행 방법

MySQL에 `mydb.board` 테이블이 있어야 한다. `code/src/main/resources/config/db.properties.example`을 `db.properties`로 복사해 접속 정보를 채운 뒤 실행한다.

```bash
cd code
./gradlew run                                       # Windows: .\gradlew.bat run
./gradlew clean shadowJar                           # Fat JAR 만들기
java -jar build/libs/jdbc-board-1.0-SNAPSHOT-all.jar
```

> ⚠ **주의:** `db.properties`와 Fat JAR(`build/libs/`) 안에는 DB 비밀번호가 들어 있으므로 다른 사람에게 공유하지 않는다.

> 💡 **참고:** Lombok 1.18.36은 JDK 25에서 동작하지 않고(직접 확인), Gradle Wrapper(8.10)도 공식 호환 표 기준으로 JDK 25에서 실행할 수 없다(9.1 이상 필요). IntelliJ의 Gradle JVM을 JDK 17(수업 기준)이나 21로 지정한다. 자세한 내용은 [code/README.md](code/README.md#-실행-방법)에 있다.

2-1의 단일 파일 예제(`DriverManager` 버전)는 1주차 [`JdbcSelectExample.java`](../week01-db-overview/code/README.md)를 참고한다.

---

[🏠 융합프로젝트](../README.md) · **2주차 학습 가이드** · 📑 [2-1](2-1-jdbc-programming.md) · [2-2](2-2-mvc-dao-dto.md) · [💻 예제 코드](code/README.md)

[◀ 1-1. DB 프로그래밍 기초 (DBMS · MySQL · 개발 환경 · JDBC)](../week01-db-overview/1-1-db-programming-basics.md) · 다음: [2-1. JDBC 프로그래밍 (절차 · 자원 해제 · PreparedStatement · ResultSet) ▶](2-1-jdbc-programming.md)
