# 1주차 예제 코드

[🏠 1주차 학습 가이드](../README.md)

강의 노트([1-1](../1-1-db-programming-basics.md))의 MySQL 연동 테스트 코드를 실행할 수 있는 파일로 정리하였다. 수업에서 공유한 `Main.java`(IntelliJ Gradle 프로젝트의 `org.example` 패키지)를 내용에 맞게 `JdbcSelectExample`로 이름을 바꾸고, 단독 실행이 되도록 `package` 선언을 지웠다.

| 파일 | 내용 |
|---|---|
| [JdbcSelectExample.java](#jdbc로-board-테이블-조회하기) | `DriverManager`로 `mydb`에 접속해 `SELECT * FROM BOARD` 결과를 출력. `finally`에서 `ResultSet` → `Statement` → `Connection` 순서로 닫기 |

---

## JDBC로 BOARD 테이블 조회하기

`1-1 DB 프로그래밍 기초` · 📄 [`JdbcSelectExample.java`](JdbcSelectExample.java)

<!-- code: JdbcSelectExample.java -->
```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

public class JdbcSelectExample {
    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            // Class.forName("com.mysql.jdbc.Driver");   // 예전 드라이버 이름 (지금은 deprecated)
            Class.forName("com.mysql.cj.jdbc.Driver");   // JDBC 4.0 이후로는 생략해도 된다

            // 연결이 안 되면 아래 주석의 url(옵션을 붙인 것)로 바꿔서 실행해 본다
            // String url = "jdbc:mysql://localhost/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false";
            String url = "jdbc:mysql://localhost/mydb";
            conn = DriverManager.getConnection(url, "root", "your_password");   // ⚠ 자기 계정 · 비밀번호로 바꾼다

            String query = "SELECT * FROM BOARD";

            stmt = conn.createStatement();
            rs = stmt.executeQuery(query);
            while (rs.next()) {
                String id = rs.getString("id");
                String title = rs.getString("title");
                String writer = rs.getString("writer");
                String contents = rs.getString("contents");
                LocalDateTime regdate = rs.getTimestamp("regdate").toLocalDateTime();
                System.out.printf("%s | %s | %s | %s | %s \n", id, title, writer, contents, regdate.toString());
                System.out.println("-------------------------------------");
            }
        } catch (ClassNotFoundException e) {   // 드라이버(mysql-connector-j)가 클래스패스에 없을 때
            e.printStackTrace();
        } catch (SQLException e) {             // 접속 실패, SQL 오류 등
            System.out.println("error : " + e);
        } finally {
            // 연 순서의 역순(ResultSet → Statement → Connection)으로 닫는다
            try {
                if (rs != null && !rs.isClosed()) {       // 원본: conn != null && !rs.isClosed()
                    rs.close();
                }
                if (stmt != null && !stmt.isClosed()) {   // 원본: conn != null && !stmt.isClosed()
                    stmt.close();
                }
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (슬라이드의 실행 화면. IntelliJ에서 Gradle로 원본 `Main`을 실행했고, `board`에 더미 데이터 한 행이 있는 경우)

```text
> Task :org.example.Main.main()
1 | test 2 | kim | test contents2 | 2026-09-07T10:39:49
-------------------------------------
```

**실행 결과** (MySQL에 `mydb.board` 테이블과 더미 데이터가 있고, 계정 · 비밀번호를 자기 것으로 바꾼 경우의 출력 형식 예)

```text
1 | 첫 글 | kim | 안녕하세요 | 2026-09-07T10:30 
-------------------------------------
2 | 두 번째 글 | lee | JDBC 테스트 | 2026-09-07T10:31:15 
-------------------------------------
```

이 문서를 정리한 컴퓨터에서 실제로 실행한 결과는 다음과 같다. 비밀번호를 자리표시자(`your_password`) 그대로 두었으므로 MySQL 서버가 접속을 거부한다.

**실행 결과** (드라이버 jar를 클래스패스에 넣고, 비밀번호는 자리표시자 그대로)

```text
error : java.sql.SQLException: Access denied for user 'root'@'localhost' (using password: YES)
```

**실행 결과** (드라이버 jar 없이 `java JdbcSelectExample.java`로 실행)

```text
java.lang.ClassNotFoundException: com.mysql.cj.jdbc.Driver
	at java.base/jdk.internal.loader.BuiltinClassLoader.loadClass(BuiltinClassLoader.java:580)
	at java.base/java.lang.ClassLoader.loadClass(ClassLoader.java:490)
	at jdk.compiler/com.sun.tools.javac.launcher.MemoryClassLoader.loadClass(MemoryClassLoader.java:129)
	at java.base/java.lang.ClassLoader.loadClass(ClassLoader.java:490)
	at java.base/java.lang.Class.forName0(Native Method)
	at java.base/java.lang.Class.forName(Class.java:467)
	at java.base/java.lang.Class.forName(Class.java:458)
	at JdbcSelectExample.main(JdbcSelectExample.java:20)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at jdk.compiler/com.sun.tools.javac.launcher.SourceLauncher.execute(SourceLauncher.java:258)
	at jdk.compiler/com.sun.tools.javac.launcher.SourceLauncher.run(SourceLauncher.java:138)
	at jdk.compiler/com.sun.tools.javac.launcher.SourceLauncher.main(SourceLauncher.java:76)
```

스택 트레이스는 `e.printStackTrace()`가 `System.err`로 출력한 것이다. 맨 아래의 `SourceLauncher` 줄은 `java 파일이름.java`로 실행했기 때문에 붙는다.

- JDBC 프로그래밍은 **드라이버 로드 → DB 연결(`Connection`) → `Statement` 생성 → SQL 전송(`executeQuery`) → 결과 수신(`ResultSet`) → 연결 끊기(`close`)** 순서로 진행한다. 자세한 내용은 [2-1 JDBC 프로그래밍](../../week02-jdbc-mvc/2-1-jdbc-programming.md)에서 다룬다.
- `Class.forName("com.mysql.cj.jdbc.Driver")`는 MySQL 드라이버 클래스를 JVM에 올린다. 드라이버 jar(`mysql-connector-j`)가 클래스패스에 없으면 `ClassNotFoundException`이 난다. JDBC 4.0부터는 드라이버 jar만 클래스패스에 있으면 자동으로 등록되므로 이 줄을 생략해도 된다.
- URL `jdbc:mysql://localhost/mydb`는 "MySQL 드라이버로, `localhost`의 기본 포트(3306)에 있는 `mydb` 데이터베이스에 접속한다"는 뜻이다. 포트를 바꿔 설치했다면 `localhost:3307`처럼 적는다.
- `rs.next()`는 커서를 다음 행으로 옮기고, 행이 있으면 `true`, 없으면 `false`를 돌려준다. 그래서 `while (rs.next())`로 모든 행을 읽는다.
- `getString("열 이름")`으로 열 값을 꺼낸다. `regdate`(DATETIME)는 `getTimestamp()`로 받아 `toLocalDateTime()`으로 바꾼다. `LocalDateTime.toString()`은 초가 0이면 초를 생략한다(`10:30`, `10:31:15`).
- 접속에 실패하면 `SQLException`이 나서 `catch`로 넘어가고 `error : ...`를 출력한다. 위의 `Access denied`는 서버까지는 닿았지만 계정 · 비밀번호가 틀렸다는 뜻이다. 서버가 꺼져 있으면 `Communications link failure`가 나온다.

> ⚠ **주의: 원본 `finally`의 null 검사**
> 수업 코드는 세 객체를 닫을 때 모두 `conn != null`만 검사한다.
> ```java
> if (conn != null && !rs.isClosed()) { rs.close(); }      // ❌ rs가 null일 수 있다
> if (conn != null && !stmt.isClosed()) { stmt.close(); }  // ❌ stmt가 null일 수 있다
> ```
> 연결은 되었는데 `executeQuery`에서 실패하면(예: `BOARD` 테이블이 없음) `rs`는 `null`인 채로 `finally`에 오므로 `rs.isClosed()`에서 `NullPointerException`이 난다. 여기서는 각자 자기 변수를 검사하도록(`rs != null`, `stmt != null`) 고쳤다. 이런 번거로움을 없애는 것이 2주차의 **try-with-resources**이다.

> ⚠ **비밀번호:** 수업 코드에는 실제 DB 비밀번호가 문자열로 들어 있었다. 저장소에는 `"your_password"`로 바꾸어 올렸다. 실행할 때 자기 비밀번호로 바꾸되, 그 상태로 커밋하지 않는다. 3주차부터는 접속 정보를 `db.properties` 파일로 빼낸다.

> 💡 **참고: 실행 방법**
> 드라이버 jar를 `-cp`로 넘기면 컴파일 없이 바로 실행할 수 있다(Windows는 경로 구분자가 `;`, macOS · Linux는 `:`).
> ```bash
> java -cp mysql-connector-j-8.4.0.jar JdbcSelectExample.java
> ```
> jar는 [Maven Central](https://central.sonatype.com/artifact/com.mysql/mysql-connector-j)에서 받거나, IntelliJ Gradle 프로젝트의 `build.gradle`에 `implementation("com.mysql:mysql-connector-j:8.4.0")`를 넣어 받는다.

---

[🏠 1주차 학습 가이드](../README.md)
