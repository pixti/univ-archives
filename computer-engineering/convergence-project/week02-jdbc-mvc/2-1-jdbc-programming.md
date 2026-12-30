# 2-1. JDBC 프로그래밍 (절차 · 자원 해제 · PreparedStatement · ResultSet)

[🏠 2주차 학습 가이드](README.md) · 다음: [2-2. MVC 모델 (DAO · DTO · Service · View) ▶](2-2-mvc-dao-dto.md)

---

## 1. JDBC 프로그래밍 절차 ★

JDBC 프로그램은 항상 같은 순서로 진행한다. 쓰는 클래스 · 인터페이스는 모두 `java.sql` 패키지에 있다.

```mermaid
flowchart LR
    s1["① JDBC 드라이버 로드<br/>Class.forName()"] --> s2["② DB에 연결<br/>DriverManager.getConnection()<br/>→ Connection"]
    s2 --> s3["③ Statement 생성<br/>conn.createStatement()<br/>→ Statement"]
    s3 --> s4["④ SQL 문 전송<br/>executeQuery() / executeUpdate()"]
    s4 --> s5["⑤ 쿼리 결과 수신<br/>→ ResultSet"]
    s5 --> s6["⑥ DB 연결 끊기<br/>close() (역순)"]
```

| 단계 | 하는 일 | 코드 |
|---|---|---|
| ① 드라이버 로드 | MySQL용 드라이버를 프로그램(JVM)에 올린다. | `Class.forName("com.mysql.cj.jdbc.Driver")` |
| ② DB 연결 | DB 경로(URL), 아이디, 패스워드를 인자로 DB에 접속한다. | `Connection conn = DriverManager.getConnection(url, user, pw)` |
| ③ Statement 생성 | SQL 문을 DB에 전송하는 데 쓰는 객체를 만든다. | `Statement stmt = conn.createStatement()` |
| ④ SQL 전송 | `executeQuery`(SELECT) 또는 `executeUpdate`(INSERT · UPDATE · DELETE)에 SQL을 넣어 실행한다. | `stmt.executeQuery("SELECT * FROM BOARD")` |
| ⑤ 결과 수신 | SELECT 결과를 `ResultSet`으로 받아 한 행씩 읽는다. | `while (rs.next()) { rs.getString("title"); }` |
| ⑥ 연결 끊기 | 연 순서의 **역순**으로 닫는다. | `rs.close(); stmt.close(); conn.close();` |

### 드라이버 로드와 DB 연결

```java
Connection conn = null;
try {
    // Class.forName("com.mysql.jdbc.Driver");   // 예전 이름 (deprecated)
    Class.forName("com.mysql.cj.jdbc.Driver");
    String url = "jdbc:mysql://localhost/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false";
    conn = DriverManager.getConnection(url, "root", "your_password");
    // ... ③ ~ ⑤
} catch (ClassNotFoundException e) {   // 드라이버 클래스를 못 찾음
    e.printStackTrace();
} catch (SQLException e) {             // 접속 실패, SQL 오류
    System.out.println("error : " + e);
} finally {
    // ⑥ 연결 해제
}
```

📝 수업 중: 이렇게 매번 똑같이 반복해서 쓰는 코드를 **보일러플레이트(boilerplate) 코드**라고 한다. 자주 쓰이지만 가독성을 떨어뜨린다. 아래의 try-with-resources, [2-2의 DAO](2-2-mvc-dao-dto.md#2-dto와-dao-), [3주차의 커넥션 풀](../week03-dbcp-transaction/3-1-connection-pool.md#2-데이터베이스-커넥션-풀-dbcp-), [5주차의 MyBatis](../week05-mybatis/5-1-mybatis.md#2-jdbc와-mybatis-비교-)가 모두 이 반복을 줄이는 방법이다.

📝 수업 중: MySQL을 3307 포트로 설치했다면 `jdbc:mysql://localhost:3307/mydb`처럼 포트를 적는다(기본은 3306).

### 드라이버 로딩: `Class.forName()`

```java
Class.forName("com.mysql.cj.jdbc.Driver");
```

- `Class.forName("X")`는 이름이 `X`인 클래스의 `Class` 객체를 돌려주며, 그 과정에서 클래스 `X`를 **초기화**한다(static 블록 실행).
- MySQL 드라이버 클래스는 초기화될 때 자기 자신을 `DriverManager`에 등록한다. 그래서 이후 `DriverManager.getConnection()`이 이 드라이버를 쓸 수 있다.
- 드라이버 클래스 이름은 `com.mysql.jdbc.Driver`(예전, deprecated) → **`com.mysql.cj.jdbc.Driver`**(Connector/J 8 이후)로 바뀌었다.
- **JDBC 4.0**(Java 6) 이후로는 이 메서드를 호출하지 않아도 된다. `DriverManager`가 클래스패스에 있는 드라이버 jar(`META-INF/services/java.sql.Driver`에 적힌 클래스)를 찾아 **자동으로 등록**한다.

> ⚠ **주의:** `Class.forName()` 줄을 지우면 `catch (ClassNotFoundException e)`도 함께 지워야 한다. try 블록에서 던질 일이 없는 checked 예외를 catch하면 컴파일 오류(`exception ClassNotFoundException is never thrown in body of corresponding try statement`)가 난다. 슬라이드 9의 코드가 `catch (SQLException e)`만 남긴 이유이다.

### DB 연결 옵션

| 문제 | URL에 붙이는 옵션 |
|---|---|
| 한글을 입력하거나, 한글로 입력한 데이터가 깨질 때 | `characterEncoding=utf8` |
| Connector/J 5.1 이후 버전에서 서버의 KST 타임존을 인식하지 못해 접속 오류가 날 때 | `serverTimezone=UTC` |
| SSL 관련 오류(경고)가 날 때 | `useSSL=false` |
| (3주차 슬라이드) `Public Key Retrieval is not allowed` 오류가 날 때 | `allowPublicKeyRetrieval=true` |

옵션은 `?`로 시작하고 `&`로 이어 붙인다: `jdbc:mysql://localhost/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false`

> ⚠ **주의: `&` 대신 `&amp;`는 XML 안에서만**
> 슬라이드는 "`The reference to entity "serverTimezone" must end with the ';' delimiter.` 오류가 나면 `&` 대신 `&amp;`를 쓴다"고 한다. 이 오류는 URL을 **XML 파일**(예: 톰캣 `context.xml`, 3주차 슬라이드 8)에 적을 때만 난다. XML에서 `&`는 특수 문자이기 때문이다. 자바 문자열이나 `.properties` 파일에서는 그냥 `&`를 쓴다. 자바 코드에 `&amp;`를 쓰면 옵션 이름이 `amp;serverTimezone`이 되어 적용되지 않는다.

> 💡 **참고:** `serverTimezone=UTC`는 "DB 서버의 시간대를 UTC로 보라"는 뜻이다. 한국 시간과 9시간 차이가 나는 것이 문제가 되면 `serverTimezone=Asia/Seoul`을 쓰기도 한다.

---

## 2. 쿼리 결과 수신: `ResultSet`

SELECT로 레코드를 가져왔을 때 결과가 `ResultSet`에 담긴다.

```java
while (rs.next()) {   // rs.next() → 읽어 올 레코드가 있으면 true, 없으면 false
    String id = rs.getString("id");
    String title = rs.getString("title");
    String writer = rs.getString("writer");
    String contents = rs.getString("contents");
    LocalDateTime regdate = rs.getTimestamp("regdate").toLocalDateTime();
    System.out.printf("%s | %s | %s | %s | %s \n", id, title, writer, contents, regdate.toString());
    System.out.println("-------------------------------------");
}
```

- `ResultSet`에는 다양한 getter(`get*()`)가 있다. 주로 `getString`, `getInt`, `getLong`, `getTimestamp`(날짜 · 시간)를 쓴다.
- `get*()`의 인자는 두 가지이다.

| 인자 | 뜻 | 예 |
|---|---|---|
| `int` | 열 번호(column index), **1부터** 시작 | `rs.getInt(6)` → 6번째 열 |
| `String` | 열 이름(column name / label) | `rs.getString("title")` |

📝 수업 중: 열 이름(`String`)으로 꺼내는 것이 객체지향 관점에서 좋다. 테이블의 열 순서가 바뀌어도 코드가 그대로 동작하므로 유지보수와 가독성이 좋고, 속도 차이도 없다.

> ⚠ **주의:** 자바 배열 · 리스트와 달리 JDBC의 번호(열 번호, `?` 자리 번호)는 **0이 아니라 1부터** 센다. `rs.getString(0)`은 `SQLException`이 난다.

---

## 3. JDBC 자원 해제

`ResultSet`, `Statement`, `Connection`은 DB 쪽 자원(커서, 연결)을 붙잡고 있으므로 다 쓰면 반드시 닫는다. 일반적으로 세 번의 `close`를 단계적으로 하는 정형화된 패턴을 쓴다.

| 사용 순서 | 객체 | 역할 | 닫는 순서 |
|---|---|---|---|
| 1 | `Connection conn` | DB에 연결하기 위해 쓰는 객체 | 3 |
| 2 | `Statement stmt` | 쿼리를 실행하는 객체 | 2 |
| 3 | `ResultSet rs` | 조회 결과를 담는 객체 | 1 |

나중에 만든 것이 먼저 만든 것에 기대고 있으므로 **만든 순서의 역순**으로 닫는다(`rs.close()` → `stmt.close()` → `conn.close()`).

### try-with-resources (Java 7) ★

`finally`에서 null 검사를 하며 일일이 닫는 코드는 길고 실수하기 쉽다(→ [1주차 예제의 `finally` 버그](../week01-db-overview/code/README.md#jdbc로-board-테이블-조회하기)). Java 7부터는 **try-with-resources**가 권장되며 실제 현업 코드도 이 방식을 쓴다.

- `finally`는 "예외가 나도 나지 않아도 항상 실행되는 블록"이었다(자바프로그래밍 [11-1 finally 블록](../../../computer-engineering/java-programming/week11-exceptions/1-lecture/11-1-exception-handling-basics-order.md#2-finally-블록)). try-with-resources는 그 자원 정리를 `close()`(`AutoCloseable`)로 자동화한 것이다(자바프로그래밍 [9-3 소멸자](../../../computer-engineering/java-programming/week09-constructors/1-lecture/9-3-constructors-and-destructors.md#7-소멸자)의 `finalize()` 대신 쓰는 방법).

```java
try (
    자원1 선언;
    자원2 선언;
    자원3 선언
) {
    // 자원을 사용하는 코드
} catch (예외타입 e) {
    // 예외 처리
}
```

- `try (...)` 괄호 안에 선언한 자원은 블록이 끝나면 **자동으로 `close()`** 된다. 예외가 나도 닫힌다.
- 닫히는 순서는 **선언한 순서의 역순**이다. `Connection` → `Statement` → `ResultSet` 순서로 선언하면 `ResultSet` → `Statement` → `Connection` 순서로 닫힌다. 정형화된 패턴과 순서가 같다.
- 괄호 안에는 `AutoCloseable` 인터페이스를 구현한 객체만 쓸 수 있다. `Connection`, `Statement`, `ResultSet`은 모두 `AutoCloseable`을 상속한다.
- 자원 사이는 `;`로 구분한다. 마지막 자원 뒤의 `;`는 있어도 되고 없어도 된다.

슬라이드 8은 먼저 `Class.forName()`을 그대로 둔 채 try-with-resources를 적용한다. 바깥 `try`에서 드라이버를 로드하고, 안쪽 `try (...)`에서 자원을 연다.

```java
try {
    // Class.forName("com.mysql.jdbc.Driver");   // java 7이후 생략 가능 (슬라이드 주석)
    Class.forName("com.mysql.cj.jdbc.Driver");
    String url = "jdbc:mysql://localhost/mydb";
    String query = "SELECT * FROM BOARD";
    try (
            Connection conn = DriverManager.getConnection(url, "root", "your_password");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query)
    ) {
        while (rs.next()) { /* 아래와 같음 */ }
    }
} catch (ClassNotFoundException e) {
    e.printStackTrace();
} catch (SQLException e) {
    System.out.println("error : " + e);
}
```

> ⚠ **주의:** 슬라이드 8 주석의 "java 7이후 생략 가능"은 정확하지 않다. `Class.forName()`을 생략할 수 있게 된 것은 **JDBC 4.0**(Java 6)의 드라이버 자동 등록 덕분이고, Java 7에서 들어온 것은 try-with-resources이다.

슬라이드 9\~10은 `Class.forName()`을 지워 바깥 `try`를 없앤 최종 형태이다.

```java
public class Main {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost/mydb";
        String query = "SELECT * FROM BOARD";
        try (
                Connection conn = DriverManager.getConnection(url, "root", "your_password");
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)
        ) {
            while (rs.next()) {
                String id = rs.getString("id");
                String title = rs.getString("title");
                String writer = rs.getString("writer");
                String contents = rs.getString("contents");
                LocalDateTime regdate = rs.getTimestamp("regdate").toLocalDateTime();
                System.out.printf("%s | %s | %s | %s | %s \n", id, title, writer, contents, regdate.toString());
                System.out.println("-------------------------------------");
            }
        } catch (SQLException e) {
            System.out.println("error : " + e);
        }
    }
}
```

최근 JDBC에서는 `Class.forName()`을 생략할 수 있으므로 위 코드처럼 `ClassNotFoundException` catch도 없앤다. `finally`가 통째로 사라져 코드가 훨씬 짧아졌다.

---

## 4. Statement의 약점과 PreparedStatement ★

### Statement의 약점: 동적 쿼리

실행할 때(런타임) 값이 정해지는 쿼리를 **동적 쿼리**라고 한다. 예를 들어 "글쓴이가 `kim`인 글"은 `kim` 자리에 사용자가 입력한 값이 들어간다. `Statement`로는 값을 문자열 덧셈으로 끼워 넣어야 한다.

```java
Statement stmt = conn.createStatement();
String query = "INSERT INTO MEMBER VALUES('" + name + "', '" + address + "', '" + major + "')";
stmt.executeUpdate(query);
```

- `INSERT INTO MEMBER VALUES('kim', 'DB108', 'NETWORK')`라는 문자열 하나를 만들기 위해 따옴표와 `+`가 뒤섞인 복잡한 코드가 필요하다. 가독성이 떨어지고 따옴표 하나만 빠져도 SQL 오류가 난다.
- 자바에서는 문자열 덧셈 연산을 지양해야 한다.

📝 수업 중: 문자열 더하기는 언어를 막론하고 메모리 관점에서 좋지 않다. 값을 문자열에 직접 붙이지 말고 **데이터 바인딩**(자리를 비워 두고 값을 따로 넘기는 것)을 한다.

> ⚠ **주의: SQL 문자열 값에는 따옴표가 필요하다**
> 슬라이드는 결과 문자열을 `"SELECT * FROM board WHERE writer=kim"`, `"INSERT INTO MEMBER VALUES(kim,DB108,NETWORK)"`처럼 적었지만, SQL에서 문자열 값은 작은따옴표로 감싸야 한다(`writer='kim'`). 따옴표가 없으면 `kim`을 열 이름으로 해석해 `Unknown column 'kim'` 오류가 난다. 위의 자바 코드도 그래서 `'`를 직접 붙이고 있다.

### SQL 인젝션 (SQL Injection)

문자열 덧셈의 더 큰 문제는 **보안**이다. 사용자가 입력한 값이 SQL 문의 일부가 되므로, 입력에 SQL 문법을 섞으면 쿼리의 뜻이 바뀐다.

```java
String writer = 사용자입력;   // 사용자가  ' OR '1'='1  을 입력했다면
String sql = "SELECT * FROM board WHERE writer = '" + writer + "'";
```

실제로 만들어지는 SQL(직접 실행해서 확인한 문자열)은 다음과 같다.

```text
SELECT * FROM board WHERE writer = '' OR '1'='1'
```

`'1'='1'`은 항상 참이므로 조건이 무력화되어 **모든 행**이 조회된다. 로그인 쿼리(`WHERE id='..' AND pw='..'`)라면 비밀번호 없이 로그인되고, `'; DROP TABLE ...` 같은 입력으로 데이터를 지울 수도 있다(드라이버 설정에 따라 다름). 이것을 **SQL 인젝션**이라고 한다.

`PreparedStatement`는 SQL의 구조(`... WHERE writer = ?`)를 먼저 정해 두고, `?`에는 **값만** 넣는다. 드라이버가 값 안의 따옴표 등을 이스케이프하거나 값을 SQL과 따로 보내므로, `' OR '1'='1` 전체가 "그런 이름의 글쓴이"로 취급될 뿐 SQL 문법으로 해석되지 않는다.

### PreparedStatement

| 구분 | 설명 |
|---|---|
| 관계 | `Statement`를 상속받아 보완한 인터페이스 |
| 용도 | 동적인 쿼리문(런타임에 값이 정해지는 쿼리)을 주로 처리 |
| 장점 | 코드 안정성과 가독성이 좋아서, 인수가 많은 복잡한 SQL을 실행할 때 좋다. SQL 인젝션을 막는다. 같은 SQL을 값만 바꿔 여러 번 실행할 때 효율적이다. |
| 사용법 | SQL의 값 자리에 `?`(**placeholder**, 자리표시자)를 두고, 값 타입에 맞는 setter(`setString`, `setInt`, `setTimestamp` …)로 채운다. `?`의 위치 번호는 **1부터** 시작한다. |

```java
String preQuery = "INSERT INTO board(title, writer, contents, regdate, hit) VALUES (?, ?, ?, ?, ?)";
PreparedStatement pstmt = conn.prepareStatement(preQuery);   // SQL을 미리 넘긴다
pstmt.setString(1, "preparedStatement");                      // 1번째 ?
pstmt.setString(2, "lee");
pstmt.setString(3, "preparedStatement test");
pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
pstmt.setInt(5, 0);
pstmt.executeUpdate();                                        // SQL 없이 실행
```

| `Statement` | `PreparedStatement` |
|---|---|
| `conn.createStatement()` — SQL 없이 만든다 | `conn.prepareStatement(sql)` — 만들 때 SQL을 넘긴다 |
| `stmt.executeUpdate(sql)` — 실행할 때 SQL을 넘긴다 | `pstmt.executeUpdate()` — 인자 없이 실행 |
| 값을 문자열 덧셈으로 끼워 넣는다 | 값을 `?`에 setter로 바인딩한다 |
| 고정된 SQL(예: `SELECT * FROM BOARD`)에 적합 | 값이 바뀌는 SQL에 적합 |

📝 수업 중: `?`의 번호는 0번부터가 아니라 **1번부터** 시작한다.

> ⚠ **주의:** `pstmt.executeUpdate(sql)`처럼 `PreparedStatement`에 SQL을 다시 넘기면 안 된다. `Statement`에서 물려받은 메서드라 컴파일은 되지만, `PreparedStatement`에서 호출하면 `SQLException`이 난다(JDBC 명세).

### 예: UPDATE

```java
String preQuery = "UPDATE BOARD SET contents = ? WHERE id = ?";
try (
        Connection conn = DriverManager.getConnection(url, "root", "your_password");
        PreparedStatement preparedStatement = conn.prepareStatement(preQuery)
) {
    preparedStatement.setString(1, "changed contents");
    preparedStatement.setInt(2, 1);
    preparedStatement.executeUpdate();   // id가 1인 글의 내용을 바꾼다
} catch (SQLException e) {
    System.out.println("error : " + e);
}
```

슬라이드 코드는 try 괄호 안에서 `Statement stmt = conn.createStatement();`도 만들지만 쓰지 않으므로 빼도 된다.

### (실습) PreparedStatement로 새 레코드 INSERT

```java
public class Main {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost/mydb";
        String query = "INSERT INTO BOARD(title, writer, contents, regdate) VALUES (?, ?, ?, NOW())";
        try (
                Connection conn = DriverManager.getConnection(url, "root", "your_password");
                PreparedStatement pstmt = conn.prepareStatement(query)
        ) {
            pstmt.setString(1, "새 글");
            pstmt.setString(2, "kim");
            pstmt.setString(3, "새로운 게시글 내용입니다.");
            int result = pstmt.executeUpdate();   // 적용된 행의 개수 → 1
            System.out.println(result + "개 행 추가");   // 💡 확인용
        } catch (SQLException e) {
            System.out.println("error : " + e);
        }
    }
}
```

- `regdate`는 `?` 대신 MySQL 함수 `NOW()`(현재 시각)를 SQL에 직접 넣었다. 값이 아니라 SQL의 일부이므로 바인딩할 필요가 없다.
- `id`는 AUTO_INCREMENT이므로 열 목록에서 뺀다. `hit`도 빠졌으므로 기본값(`DEFAULT 0`이 없으면 NULL)이 들어간다.

---

## 5. SQL을 실행하는 세 가지 메서드 ★

SQL 구문의 종류는 SELECT, INSERT, UPDATE, DELETE이다. `Statement` 객체로 SQL을 실행하는 방법은 세 가지이다.

| 메서드 | 쓰는 곳 | 반환값 |
|---|---|---|
| `execute` | **모든 구문** 실행 가능 | `boolean`. `true`: 결과가 `ResultSet`(→ `getResultSet()`으로 꺼냄), `false`: 결과가 `ResultSet`이 아님(→ 변경된 행 수이거나 결과 없음, `getUpdateCount()`) |
| `executeQuery` | **SELECT** | `ResultSet` |
| `executeUpdate` | **INSERT, UPDATE, DELETE** (CREATE 같은 DDL도) | `int`: SQL이 적용된 **행의 개수** (DDL은 0) |

📝 수업 중: `execute`는 SELECT, INSERT, UPDATE, DELETE를 모두 수행할 수 있다. 결과를 `true`/`false`로 돌려주는데, **`false`가 실행 실패라는 뜻은 아니다.** 결과가 `ResultSet`이 아니라는 뜻일 뿐이다. 실패하면 `false`가 아니라 `SQLException`이 난다.

> ⚠ **주의:** `executeQuery`로 INSERT를 실행하거나 `executeUpdate`로 SELECT를 실행하면 `SQLException`이 난다. 종류에 맞는 메서드를 쓴다.

### 상속 관계

```mermaid
classDiagram
    direction TB
    class AutoCloseable {
        <<interface>>
        close()
    }
    class Statement {
        <<interface>>
        executeQuery(sql)
        executeUpdate(sql)
        execute(sql)
    }
    class PreparedStatement {
        <<interface>>
        setString(index, value)
        setInt(index, value)
        executeQuery()
        executeUpdate()
    }
    class CallableStatement {
        <<interface>>
        registerOutParameter(index, type)
    }
    AutoCloseable <|-- Statement
    Statement <|-- PreparedStatement
    PreparedStatement <|-- CallableStatement
```

- 셋 다 **인터페이스**이다. 실제 객체는 드라이버가 만든 구현 클래스이다.
- `Statement`: 쿼리를 실행하는 메서드를 제공한다.
- `PreparedStatement`: `Statement`를 상속한다. 동적 쿼리를 빠르고 안전하게 실행하고, 바이너리 데이터(`setBytes`, `setBlob`)도 넣을 수 있다.
- `CallableStatement`: `PreparedStatement`를 상속한다. DB에 저장된 **저장 프로시저**(stored procedure)를 호출할 때 쓴다(`conn.prepareCall("{call 프로시저(?)}")`).

JDK 25의 `getInterfaces()`로 확인하면 다음과 같다.

```text
PreparedStatement extends [interface java.sql.Statement]
CallableStatement extends [interface java.sql.PreparedStatement]
Statement extends [interface java.sql.Wrapper, interface java.lang.AutoCloseable]
```

### 참고: StringBuilder

`String`은 불변 객체이므로 `+` 연산을 할 때마다 새 `String` 객체를 만든다(메모리 낭비). `StringBuilder`는 하나의 버퍼에 이어 붙이므로 복잡한 SQL을 가독성 높은 코드로 만들 수 있다.

```java
String tableName = "board";
String userName = "kim";
int age = 20;

String sql = "SELECT * FROM " + tableName + " WHERE " + "username = '" + userName + "' AND userId = " + id;

StringBuilder sb = new StringBuilder();
sb.append("SELECT * FROM ");
sb.append(tableName);
sb.append(" WHERE");
sb.append("username = '");
sb.append(userName);
sb.append("' AND userId = ");
sb.append(age);
System.out.println(sb.toString());
```

📝 수업 중: 스트링의 `+` 연산은 비효율적이다.

> ⚠ **주의: 슬라이드 코드의 두 가지 실수** (`id = 20`을 추가해 실행한 결과)
> ```text
> SELECT * FROM board WHERE username = 'kim' AND userId = 20
> SELECT * FROM board WHEREusername = 'kim' AND userId = 20
> ```
> - `" WHERE"` 뒤에 공백이 없어서 `WHEREusername`이 된다(SQL 문법 오류). `" WHERE "`로 써야 한다.
> - `+` 버전은 `id`를, `StringBuilder` 버전은 `age`를 붙인다. 선언된 변수는 `age`뿐이라 `+` 버전은 그대로는 컴파일되지 않는다.
>
> 이런 실수가 쉽게 나는 것 자체가 SQL을 문자열로 조립하면 안 되는 이유이다. 값은 `PreparedStatement`의 `?`로 넘긴다(테이블 이름처럼 `?`로 넘길 수 없는 부분만 조립한다).

> 💡 **참고:** Java 9부터는 한 식 안의 `+` 연결(`"a" + b + "c"`)을 컴파일러가 최적화하므로 성능 차이가 크지 않다. `StringBuilder`가 확실히 유리한 것은 **반복문 안에서** 문자열을 계속 이어 붙일 때이다.

---

## 6. ResultSet 자세히 알기

### 커서 (Cursor)

**커서**는 `ResultSet`의 현재 행을 가리키는 포인터와 같은 역할을 한다.

```text
          ┌──────────── ResultSet ────────────┐
커서 →  [BOF]  (처음 위치: 첫 행 앞)
          1 | 첫 글     | kim | ...
          2 | 두 번째 글 | lee | ...
        [EOF]  (마지막 행 뒤)
```

슬라이드 20의 그림은 `id` · `age` 두 열짜리 결과로 같은 내용을 보여 준다.

```text
             id        | age
          ─────────────┼─────      BOF
          codedragon   |  88   ←── cursor ─┐
          prettybird   |  70   ←── cursor ◄┘ next()
          penguin      |  60
                                   EOF
             ↑             ↑
      getString("id")   getInt("id")   ← 그림의 표기
```

- `next()`를 부를 때마다 커서가 한 행씩 내려가고, 커서가 있는 행에서 `get*()`으로 열 값을 꺼낸다.

> ⚠ **주의:** 그림은 `age` 열 아래에 `getInt("id")`라고 적었다. `age` 열을 읽으려면 `getInt("age")`이다. `id`는 `codedragon` 같은 문자열이라 `getInt("id")`로 읽으면 숫자로 바꿀 수 없어 `SQLException`이 난다.

- 처음에 커서는 첫 행이 아니라 **첫 행 앞(BOF, Begin Of File)** 에 있다.
- `next()`는 커서를 한 행씩 다음으로 옮기고, 그 위치에 행이 있으면 `true`, EOF(End Of File)에 도달하면 `false`를 돌려준다.
- 그래서 값을 조회하기 전에 **무조건 `next()`를 한 번 실행**해야 한다. "첫 번째 레코드만 볼 거고, 결과가 반드시 있다"고 해도 `next()`로 커서를 먼저 옮겨야 한다. 옮기지 않고 `getString()`을 부르면 `SQLException`이 난다.

```java
ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM board");
rs.next();                    // 반드시 먼저
int count = rs.getInt(1);
```

커서를 움직이는 다른 메서드는 다음과 같다.

| 메서드 | 동작 |
|---|---|
| `rs.first()` | 첫 번째 행으로 이동 |
| `rs.last()` | 마지막 행으로 이동 |
| `rs.absolute(int row)` | 지정한 행 번호(1부터)로 이동 |
| `rs.previous()` | 이전 행으로 이동 |
| `rs.beforeFirst()` | BOF(첫 행 앞)로 이동 |
| `rs.insertRow()` | 삽입용 행(`moveToInsertRow()`로 이동해서 값을 채운 행)을 `ResultSet`과 DB에 삽입 |

> ⚠ **주의:** 슬라이드의 `Result.first()`, `ResultSet.InsertRow()`는 오타이다. `ResultSet` 객체(`rs`)의 메서드 `rs.first()`, `rs.insertRow()`(소문자 i)이다. 또한 `next()`를 뺀 이 메서드들은 기본 `ResultSet`(`TYPE_FORWARD_ONLY`)에서는 쓸 수 없고 `SQLException`이 난다. 아래의 옵션으로 스크롤 가능한(·수정 가능한) `ResultSet`을 만들어야 한다.

### ResultSet 옵션

기본 `ResultSet`은 `next()`로 앞으로만 갈 수 있어서, 커서가 지나간 레코드를 다시 읽을 수 없다. 뒤로도 움직이는 커서처럼 `ResultSet`을 세밀하게 제어하려면 `Statement`를 만들 때 속성을 지정한다.

```java
Statement stmt = conn.createStatement(
        ResultSet.TYPE_SCROLL_INSENSITIVE,   // Type
        ResultSet.CONCUR_READ_ONLY);         // Concurrency
// (Holdability까지 3개를 넘기는 버전도 있다. prepareStatement(sql, type, concurrency)도 같다)
```

| 범주 | 질문 | 값 |
|---|---|---|
| **Type** | 커서가 앞으로만 움직이는가, 뒤로도 조회할 수 있는가 | `TYPE_FORWARD_ONLY`(기본값, 앞으로만), `TYPE_SCROLL_INSENSITIVE`, `TYPE_SCROLL_SENSITIVE`(앞뒤 모두) |
| **Concurrency** | 결과를 읽기만 하는가, 수정도 하는가 | `CONCUR_READ_ONLY`(기본값, 읽기 전용), `CONCUR_UPDATABLE`(수정 가능) |
| **Holdability** | 커밋한 뒤에도 `ResultSet`을 열어 둘 것인가, 닫을 것인가 | `HOLD_CURSORS_OVER_COMMIT`(열어 둠), `CLOSE_CURSORS_AT_COMMIT`(닫음) |

**SENSITIVE와 INSENSITIVE**: 다른 트랜잭션이 수정한 레코드의 변화가 지금 내 `ResultSet`에 반영되는가?

- `SENSITIVE` → 반영된다. `INSENSITIVE` → 반영되지 않는다(처음 읽은 값 그대로).

슬라이드 23의 그림은 다음 상황이다.

```text
                 Name   | Age      | Gender
 TS1 ──Read──▶  John    | 27 → 28  | Male     ◀──Update── TS2
                Jane    | 21       | Female
                Jeanie  | 31       | Female
```

📝 수업 중: 트랜잭션 1(TS1)이 어떤 값을 27로 읽었더라도, 트랜잭션 2(TS2)가 그 값을 28로 바꾸면 `SENSITIVE`인 `ResultSet`에서는 다시 읽을 때 28로 반영된다.

**Concurrency**: 모든 DB 또는 JDBC 드라이버가 제공하는 기능은 아니다.

```java
Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
ResultSet rs = stmt.executeQuery("SELECT id, title FROM board");
rs.absolute(1);
rs.updateString("title", "고친 제목");   // ResultSet 안의 값만 바뀐다
rs.updateRow();                          // 이때 DB에 UPDATE가 실행된다
```

> ⚠ **주의: `CONCUR_UPDATABLE`도 DB를 바꿀 수 있다**
> 슬라이드는 "업데이트 가능(DB에 내용을 update하는 것은 아님)"이라고 적었다. `updateString()` 같은 `update*()` 메서드는 `ResultSet` 안의 값만 바꾸는 것이 맞지만, 이어서 **`updateRow()`** 를 부르면 그 행이 **DB에도 반영**된다(`insertRow()`, `deleteRow()`도 같다). 업데이트 가능한 `ResultSet`의 목적이 바로 SQL을 따로 쓰지 않고 DB의 행을 고치는 것이다.

**Holdability**: `connection.commit()`이 호출되었을 때 현재 `ResultSet`을 유지할지 정한다.

- `HOLD_CURSORS_OVER_COMMIT`: `commit()`을 해도 `ResultSet`이 열린 채로 유지된다.
- `CLOSE_CURSORS_AT_COMMIT`: `commit()`을 하면 모든 `ResultSet`이 닫힌다.

> ⚠ **주의:** 슬라이드의 `CLOSE_CURSORS_OVER_COMMIT`은 없는 상수이다. 정확한 이름은 **`CLOSE_CURSORS_AT_COMMIT`** 이다. JDK에서 확인한 상수값은 다음과 같다.
> ```text
> ResultSet.TYPE_FORWARD_ONLY = 1003
> ResultSet.TYPE_SCROLL_INSENSITIVE = 1004
> ResultSet.TYPE_SCROLL_SENSITIVE = 1005
> ResultSet.CONCUR_READ_ONLY = 1007
> ResultSet.CONCUR_UPDATABLE = 1008
> ResultSet.HOLD_CURSORS_OVER_COMMIT = 1
> ResultSet.CLOSE_CURSORS_AT_COMMIT = 2
> ```

> 💡 **참고:** 어떤 타입을 지원하는지는 드라이버마다 다르다. `conn.getMetaData().supportsResultSetType(ResultSet.TYPE_SCROLL_SENSITIVE)`로 확인할 수 있고, 지원하지 않는 타입을 요청하면 드라이버가 다른 타입으로 바꾸고 `SQLWarning`을 남기기도 한다. 수업에서 쓰는 MySQL Connector/J는 `TYPE_FORWARD_ONLY`(1003)와 `TYPE_SCROLL_INSENSITIVE`(1004)만 지원한다(드라이버 jar의 `supportsResultSetType`을 `javap`로 확인). 그래서 MySQL에서는 `TYPE_SCROLL_SENSITIVE`를 요청해도 위 그림처럼 다른 트랜잭션의 변경이 보이지 않는다.

---

## 종합 연습문제

### 문제 1. JDBC 절차와 try-with-resources 자원 해제

> ① JDBC 프로그램의 6단계를 순서대로 쓰고, 자원을 닫는 순서를 쓰라.
> ② 다음 코드의 출력 순서를 쓰라. (`R`은 생성될 때 `open 이름`, 닫힐 때 `close 이름`을 출력하는 `AutoCloseable` 클래스이다.)
>
> ```java
> try (R r1 = new R("conn"); R r2 = new R("pstmt"); R r3 = new R("rs")) {
>     System.out.println("body");
> }
> ```

<details><summary><b>정답 보기</b></summary>

① 드라이버 로드 → `Connection` 연결 → `Statement`(`PreparedStatement`) 생성 → SQL 실행 → `ResultSet`으로 결과 수신 → 닫기. 닫는 순서는 **`ResultSet` → `Statement` → `Connection`** (연 순서의 역순)

②
```text
open conn
open pstmt
open rs
body
close rs
close pstmt
close conn
```

</details>

<details><summary><b>풀이 보기</b></summary>

**① JDBC 6단계와 각 단계의 코드**

| 단계 | 하는 일 | 코드 | 결과 객체 |
|:-:|---|---|---|
| 1 | 드라이버 로드 | `Class.forName("com.mysql.cj.jdbc.Driver")` (JDBC 4.0부터 생략 가능) | |
| 2 | DB 연결 | `DriverManager.getConnection(url, user, pw)` 또는 `dataSource.getConnection()` | `Connection` |
| 3 | SQL 문 객체 생성 | `conn.prepareStatement(sql)` | `PreparedStatement` |
| 4 | SQL 실행 | `pstmt.executeQuery()` / `executeUpdate()` | |
| 5 | 결과 받기 | `while (rs.next()) { rs.getString(1); … }` | `ResultSet` |
| 6 | 닫기 | `rs.close()` → `pstmt.close()` → `conn.close()` | |

- 나중에 만든 자원은 먼저 만든 자원에 **의존**한다(`rs`는 `pstmt`로, `pstmt`는 `conn`으로 만든다). 바깥 자원(`conn`)을 먼저 닫으면 안쪽 자원이 쓸 수 없게 되므로 **역순**으로 닫는다.

**② 출력 순서 추적**

| 순서 | 일어나는 일 | 출력 |
|:-:|---|---|
| 1 | `r1` 생성 (선언 1번째) | `open conn` |
| 2 | `r2` 생성 (선언 2번째) | `open pstmt` |
| 3 | `r3` 생성 (선언 3번째) | `open rs` |
| 4 | 블록 본문 실행 | `body` |
| 5 | 블록 종료 → 마지막 선언부터 `close()` | `close rs` |
| 6 | | `close pstmt` |
| 7 | | `close conn` |

- try-with-resources는 괄호 안 **선언 순서대로** 만들고, 블록이 끝나면 **선언의 역순**으로 `close()`를 자동 호출한다. 괄호 안 객체는 `AutoCloseable`을 구현해야 한다.
- 블록에서 **예외가 나도** 먼저 자원을 역순으로 닫은 뒤 catch로 간다. `finally`가 있으면 그다음이다.
- 커넥션 풀을 쓰면 `conn.close()`는 연결을 끊는 것이 아니라 풀에 **반납**하는 것이다([3-1 커넥션 풀](../week03-dbcp-transaction/3-1-connection-pool.md)).

</details>

### 문제 2. Statement와 SQL 인젝션

> 로그인 코드가 다음과 같다. 사용자가 아이디에 `admin`, 비밀번호에 `' OR '1'='1`을 입력했다.
>
> ```java
> String sql = "SELECT * FROM member WHERE id='" + id + "' AND pw='" + pw + "'";
> ResultSet rs = stmt.executeQuery(sql);
> ```
> ① 실제로 실행되는 SQL은? ② 어떤 문제가 생기는가? ③ `PreparedStatement`로 고친 코드를 쓰라.

<details><summary><b>정답 보기</b></summary>

① `SELECT * FROM member WHERE id='admin' AND pw='' OR '1'='1'`

② WHERE 조건이 `(id='admin' AND pw='') OR '1'='1'`이 되어 **항상 참**이므로, 비밀번호를 몰라도 로그인된다(**SQL 인젝션**).

③
```java
String sql = "SELECT * FROM member WHERE id = ? AND pw = ?";
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, id);
    pstmt.setString(2, pw);
    try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) { /* 로그인 성공 */ }
    }
}
```

</details>

<details><summary><b>풀이 보기</b></summary>

**① SQL 문자열 만들기**: 문자열 덧셈을 한 조각씩 이어 붙인다.

| 조각 | 내용 |
|---|---|
| `"SELECT * FROM member WHERE id='"` | `SELECT * FROM member WHERE id='` |
| `+ id` | `admin` |
| `+ "' AND pw='"` | `' AND pw='` |
| `+ pw` | `' OR '1'='1` ← 입력값의 첫 `'`가 pw 값을 **닫아 버림** |
| `+ "'"` | `'` ← 입력값 끝의 `'1`과 짝이 됨 |
| 결과 | `SELECT * FROM member WHERE id='admin' AND pw='' OR '1'='1'` |

**② 조건 해석**: SQL에서 AND가 OR보다 먼저 계산된다.

```text
WHERE ( id='admin' AND pw='' )  OR  ( '1'='1' )
        ───── 거짓(비밀번호 틀림) ─────     ── 항상 참 ──
      → 거짓 OR 참 = 참  → 모든 행이 조회됨 → rs.next()가 true → 로그인 성공
```

**③ PreparedStatement가 막는 원리**

- `prepareStatement(sql)` 시점에 SQL의 **구조**(`WHERE id = ? AND pw = ?`)가 먼저 확정된다.
- `setString(2, pw)`로 넣은 `' OR '1'='1`은 "그런 비밀번호"라는 **문자열 값 하나**로 취급된다. 드라이버가 따옴표를 이스케이프하거나 값을 SQL과 따로 보내므로 SQL 문법으로 해석되지 않는다.
- ⚠ `?` 번호는 **1부터**이다. `pstmt.executeQuery(sql)`처럼 SQL을 다시 넘기면 안 된다(`Statement`에서 물려받은 메소드라 컴파일은 되지만 `SQLException`이 난다). 인자 없는 `executeQuery()`를 쓴다.

</details>

### 문제 3. PreparedStatement 조회 빈칸

> JDBC `PreparedStatement`로 회원을 조회하는 코드의 빈칸 ①\~④를 채우라.
>
> ```java
> String sql = "SELECT id, name FROM member WHERE id = ①";
> try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
>     pstmt.②(1, "user1");
>     try (ResultSet rs = pstmt.③()) {
>         if (rs.④()) {
>             System.out.println(rs.getString("name"));
>         }
>     }
> }
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

① **`?`**  ② **`setString`**  ③ **`executeQuery`**  ④ **`next`**

| 빈칸 | 답 | 판단 근거 |
|:-:|---|---|
| ① | `?` | 값이 들어갈 자리는 **자리 표시자**로 둔다. 따옴표로 감싸지 않는다(`'?'`는 문자 그대로가 됨). |
| ② | `setString` | 넣는 값 `"user1"`이 문자열이다. 첫 인자 `1`은 첫 번째 `?`(번호는 **1부터**). |
| ③ | `executeQuery` | `SELECT`는 결과 표를 돌려받으므로 `ResultSet`을 반환하는 메소드. |
| ④ | `next` | 커서는 처음에 첫 행 **앞(BOF)** 에 있다. `next()`가 다음 행으로 옮기고 행이 있으면 `true`. |

- 결과가 한 행이면 `if (rs.next())`, 여러 행이면 `while (rs.next())`로 읽는다.

</details>

### 문제 4. SQL 실행 메소드

> 빈칸에 알맞은 메소드와 반환형을 쓰라.
>
> | SQL | 메소드 | 반환형 | 반환값의 의미 |
> |---|---|---|---|
> | `SELECT * FROM board` | (가) | (나) | 조회 결과 |
> | `UPDATE board SET title = ? WHERE id = ?` | (다) | (라) | (마) |
> | 종류를 모르는 SQL | (바) | (사) | (아) |

<details><summary><b>정답 보기</b></summary>

| (가) | (나) | (다) | (라) | (마) | (바) | (사) | (아) |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| `executeQuery` | `ResultSet` | `executeUpdate` | `int` | 적용된 행 수 | `execute` | `boolean` | true면 ResultSet이 있음 |

</details>

<details><summary><b>풀이 보기</b></summary>

| 메소드 | 쓰는 SQL | 반환 | 반환값 사용 예 |
|---|---|---|---|
| `executeQuery()` | **SELECT** (결과 행이 있는 SQL) | `ResultSet` | `while (rs.next()) { … }` |
| `executeUpdate()` | **INSERT · UPDATE · DELETE** (+ CREATE 등 DDL은 0) | `int` (적용된 행 수) | `if (n == 1) 성공` |
| `execute()` | 아무 SQL (종류를 모를 때) | `boolean` | true → `getResultSet()`, false → `getUpdateCount()` |

- ⚡ 외우는 법: 결과를 **조회(Query)** 하면 `ResultSet`, 데이터를 **바꾸면(Update)** 바뀐 행 수(`int`).
- `execute()`가 `false`를 반환하는 것은 **실패가 아니라** "결과가 `ResultSet`이 아니다"(UPDATE 등)라는 뜻이다. 실패는 `SQLException`으로 알린다.
- ⚠ `executeQuery`로 INSERT를, `executeUpdate`로 SELECT를 실행하면 `SQLException`이 난다. `UPDATE`가 `0`을 반환하면 조건에 맞는 행이 없었다는 뜻이며 예외는 나지 않는다.

</details>

### 문제 5. O / X 함정 확인

> 1. JDBC 4.0 이상에서는 `Class.forName()`으로 드라이버를 명시적으로 로드하지 않아도 자동으로 등록된다.
> 2. `rs.getString(0)`은 첫 번째 열을 읽는다.
> 3. `PreparedStatement`의 `?` 자리 번호는 0부터 시작한다.
> 4. `ResultSet`의 커서는 처음에 첫 번째 행에 있다.
> 5. `executeUpdate()`는 `ResultSet`을 돌려준다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 | 3 | 4 | 5 |
|:-:|:-:|:-:|:-:|:-:|
| **O** | **X** | **X** | **X** | **X** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | O | JDBC 4.0(Java 6)부터 드라이버 jar 안의 서비스 등록 정보를 `ServiceLoader`가 읽어 자동 등록한다. | |
| 2 | X | JDBC의 열 번호 · `?` 번호는 SQL 관례를 따라 **1부터** 센다. 0을 넣으면 `SQLException`이 난다. | `rs.getString(1)`이 첫 번째 열을 읽는다. |
| 3 | X | `?` 번호도 1부터이다(`pstmt.setString(1, …)`). | `?` 번호는 **1부터** 시작한다. |
| 4 | X | 커서는 처음에 첫 행 **앞(BOF)** 에 있다. | 읽기 전에 반드시 **`next()`** 를 먼저 부른다. |
| 5 | X | `executeUpdate()`는 INSERT · UPDATE · DELETE용이다. | `executeUpdate()`는 적용된 **행 수(`int`)** 를 돌려준다. |

</details>

---

[🏠 2주차 학습 가이드](README.md) · 다음: [2-2. MVC 모델 (DAO · DTO · Service · View) ▶](2-2-mvc-dao-dto.md)
