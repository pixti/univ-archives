# 2주차 예제 코드: JDBC 게시판 (Gradle 프로젝트)

[🏠 2주차 학습 가이드](../README.md)

강의 노트([2-1](../2-1-jdbc-programming.md) · [2-2](../2-2-mvc-dao-dto.md))의 게시판 예제를 IntelliJ **Gradle 프로젝트** 그대로 정리하였다. 수업에서 받은 `JDBMProgramming` 프로젝트(이름은 JDBC의 오타)를 `code/`로 옮기고 Gradle 프로젝트 이름을 `jdbc-board`로 바꾸었다.

이 프로젝트는 **3주차 강의까지 반영한 최종 결과**이다(3주차 슬라이드: "JDBMProgramming 압축파일은 3주차 강의 최종 결과 프로젝트"). 2주차 슬라이드의 DAO는 `DriverManager.getConnection()`으로 직접 접속하지만, 여기서는 3주차의 커넥션 풀([3-1](../../week03-dbcp-transaction/3-1-connection-pool.md))에서 커넥션을 빌린다.

| 파일 | 계층 | 내용 |
|---|---|---|
| [Main.java](#main-객체-조립) | (Controller 대신) | DataSource → DAO → Service → View를 한 번씩 만들어 조립하고 전체 글 출력 |
| [BoardView.java](#boardview-view-계층) | View | DTO 목록을 콘솔에 출력만 한다 |
| [BoardService.java](#boardservice-service-계층) | Service | 생성자로 DAO를 주입받아 사용 |
| [BoardDAO.java](#boarddao-persistence-계층) | Persistence | `SELECT * FROM BOARD` → `List<BoardDTO>`, try-with-resources |
| [BoardDTO.java](#boarddto-계층-사이의-데이터) | (계층 사이) | 게시글 한 건. Lombok `@Getter` `@Setter` `@ToString` |
| [PooledDataSource.java](#pooleddatasource-커넥션-풀) | Persistence | Commons DBCP2 `BasicDataSource`를 하나만 만들어 제공, `db.properties`를 클래스패스에서 읽음 |
| [db.properties.example](#설정-파일-dbproperties와-buildgradle) | 설정 | DB 접속 정보의 키 (값은 자리표시자) |

---

## 구조: View → Service → DAO → DB

```mermaid
flowchart LR
    main["Main<br/>(조립)"] -->|"findAll()"| svc["BoardService<br/>service"]
    svc -->|"findAll()"| dao["BoardDAO<br/>persistence.dao"]
    dao -->|"ds.getConnection()"| pool["PooledDataSource<br/>(DBCP2 커넥션 풀)"]
    pool --> db[("MySQL<br/>mydb.board")]
    dao -.->|"BoardDTO 목록"| svc
    svc -.->|"BoardDTO 목록"| main
    main -->|"printAll(list)"| view["BoardView<br/>view"]
```

- 요청은 **View(사용자 쪽) → Service → DAO → DB** 방향으로 내려가고, 결과는 DTO에 담겨 거꾸로 올라온다. 이 예제에는 Controller가 없어서 `Main`이 서비스를 부르고 결과를 View에 넘긴다.
- 각 계층은 바로 아래 계층만 안다. View는 DAO를 모르고(`import` 없음), Service는 SQL을 모르고, DAO는 화면을 모른다.
- 객체는 `Main`에서 **한 번씩만** 만들고 생성자로 넘긴다(의존성 주입). 싱글톤 패턴을 쓰지 않고도 DAO 하나를 공유한다.

```text
code/
├── build.gradle                 의존성 (MySQL 드라이버, Lombok, DBCP2), application · shadow 플러그인
├── settings.gradle              rootProject.name = 'jdbc-board'
├── gradlew, gradlew.bat         Gradle Wrapper (Gradle 8.10을 자동으로 받아 실행)
├── gradle/wrapper/
└── src/main/
    ├── java/org/example/
    │   ├── Main.java
    │   ├── persistence/
    │   │   ├── PooledDataSource.java
    │   │   ├── dao/BoardDAO.java
    │   │   └── dto/BoardDTO.java
    │   ├── service/BoardService.java
    │   └── view/BoardView.java
    └── resources/config/
        ├── db.properties.example    ← 복사해서 db.properties를 만든다
        └── db.properties            (git에 올리지 않음)
```

---

## Main: 객체 조립

`2-2 MVC 모델` · `3-1 커넥션 풀` · 📄 [`Main.java`](src/main/java/org/example/Main.java)

<!-- code: src/main/java/org/example/Main.java -->
```java
package org.example;

import org.example.persistence.PooledDataSource;
import org.example.persistence.dao.BoardDAO;
import org.example.persistence.dto.BoardDTO;
import org.example.service.BoardService;
import org.example.view.BoardView;

import javax.sql.DataSource;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        DataSource dataSource = PooledDataSource.getDataSource();   // 커넥션 풀 (3주차)
        BoardDAO boardDAO = new BoardDAO(dataSource);               // Persistence 계층
        BoardService boardService = new BoardService(boardDAO);     // Service 계층 (DAO를 주입)
        BoardView boardView = new BoardView();                      // View 계층

        List<BoardDTO> all = boardService.findAll();
        boardView.printAll(all);
    }
}
```
<!-- /code -->

- 2주차 슬라이드의 `main`은 `new BoardDAO()`였고, 3주차에 `new BoardDAO(dataSource)`로 바뀌었다.
- `PooledDataSource.getDataSource()`를 처음 부르는 순간 `PooledDataSource` 클래스가 초기화되면서 static 블록이 실행되어 풀이 만들어진다.

## BoardView: View 계층

`2-2 MVC 모델` · 📄 [`BoardView.java`](src/main/java/org/example/view/BoardView.java)

<!-- code: src/main/java/org/example/view/BoardView.java -->
```java
package org.example.view;

import org.example.persistence.dto.BoardDTO;

import java.util.List;

public class BoardView {
    public void printAll(List<BoardDTO> dtos) {
        System.out.println("모든 게시글");
        for (BoardDTO dto : dtos) {
            System.out.println("dto.toString() = " + dto.toString());
        }
    }
}
```
<!-- /code -->

**실행 결과** (DB 없이 DTO 하나를 직접 만들어 `printAll`에 넘긴 확인용 실행)

```text
모든 게시글
dto.toString() = BoardDTO(id=1, title=첫 글, writer=kim, contents=안녕하세요, regdate=2026-09-14T10:30, hit=0)
```

- `dto.toString()`의 형식은 Lombok `@ToString`이 만든다: `클래스이름(필드=값, ...)`.
- 슬라이드의 `BoardView`에는 쓰지 않는 `import persistence.dao.BoardDAO;`가 있었다. View는 DAO를 몰라야 하므로 뺐다(📝 수업 중에도 "필요 없음").

## BoardService: Service 계층

`2-2 MVC 모델` · 📄 [`BoardService.java`](src/main/java/org/example/service/BoardService.java)

<!-- code: src/main/java/org/example/service/BoardService.java -->
```java
package org.example.service;

import org.example.persistence.dao.BoardDAO;
import org.example.persistence.dto.BoardDTO;

import java.util.List;

public class BoardService {
    private final BoardDAO boardDAO;

    public BoardService(BoardDAO boardDAO) {   // 의존성 주입: DAO를 안에서 new 하지 않고 밖에서 받는다
        this.boardDAO = boardDAO;
    }

    public List<BoardDTO> findAll() {
        List<BoardDTO> all = boardDAO.findAll();
        return all;
    }
}
```
<!-- /code -->

- 서비스는 관련 DAO를 필드로 가진다. `final`이므로 생성자에서 한 번 정하면 바뀌지 않는다.
- 여러 DAO를 하나의 트랜잭션으로 묶는 일(예: 글 저장 + 작성자 포인트 증가)은 서비스 계층이 맡는다 → [3-2 트랜잭션](../../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md)

## BoardDAO: Persistence 계층

`2-2 MVC 모델` · `3-1 커넥션 풀` · 📄 [`BoardDAO.java`](src/main/java/org/example/persistence/dao/BoardDAO.java)

<!-- code: src/main/java/org/example/persistence/dao/BoardDAO.java -->
```java
package org.example.persistence.dao;

import org.example.persistence.dto.BoardDTO;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BoardDAO {
    private final DataSource ds;

    // 롬복 @RequiredArgsConstructor를 붙이면 이 생성자를 자동으로 만들어 준다
    public BoardDAO(DataSource ds) {
        this.ds = ds;
    }

    public List<BoardDTO> findAll() {
        String sql = "SELECT * FROM BOARD";
        List<BoardDTO> boardDTOs = new ArrayList<>();

        try (
                Connection conn = ds.getConnection();   // 풀에서 빌린다. close()하면 풀에 반납된다
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                BoardDTO boardDTO = new BoardDTO();

                Long id = rs.getLong("id");
                String title = rs.getString("title");
                String writer = rs.getString("writer");
                String contents = rs.getString("contents");
                LocalDateTime regdate = rs.getTimestamp("regdate").toLocalDateTime();
                int hit = rs.getInt(6);   // 열 번호는 1부터 센다 (6번째 열 = hit)

                // 쿼리 결과를 DTO에 넣는 것은 자동이 아니다. setter로 직접 넣는다
                boardDTO.setId(id);
                boardDTO.setTitle(title);
                boardDTO.setWriter(writer);
                boardDTO.setContents(contents);
                boardDTO.setRegdate(regdate);
                boardDTO.setHit(hit);

                boardDTOs.add(boardDTO);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return boardDTOs;
    }
}
```
<!-- /code -->

- try-with-resources로 `Connection` → `Statement` → `ResultSet`을 열고, 블록이 끝나면 역순으로 자동으로 닫는다.
- `ds.getConnection()`은 풀에서 커넥션을 **빌리는** 것이고, `conn.close()`는 커넥션을 끊지 않고 풀에 **반납**한다. 그래서 DAO 코드는 `DriverManager`를 쓸 때와 똑같은 모양이다.
- `rs.getInt(6)`의 6은 열 번호(1부터)이다. `board` 테이블의 6번째 열이 `hit`이다. 열 이름(`rs.getInt("hit")`)으로 쓰는 편이 열 순서가 바뀌어도 안전하다.
- 원본에 있던 쓰지 않는 `import`(`lombok.RequiredArgsConstructor`, `PooledDataSource`)는 정리했다. `@RequiredArgsConstructor`를 클래스에 붙이면 지금의 생성자를 직접 쓰지 않아도 된다(3주차 슬라이드 12).

## BoardDTO: 계층 사이의 데이터

`2-2 MVC 모델` · 📄 [`BoardDTO.java`](src/main/java/org/example/persistence/dto/BoardDTO.java)

<!-- code: src/main/java/org/example/persistence/dto/BoardDTO.java -->
```java
package org.example.persistence.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class BoardDTO {
    private Long id;
    private String title;
    private String writer;
    private String contents;
    private LocalDateTime regdate;
    private int hit;
}
```
<!-- /code -->

- 필드 6개는 `board` 테이블의 열과 같다. 롬복이 `getId()` · `setId()` … `toString()`을 컴파일할 때 만들어 준다.
- `id`는 `Long`(래퍼 클래스)이라 아직 저장하지 않은 글은 `null`로 둘 수 있다. `hit`는 `int`이므로 [1-1 §6](../../week01-db-overview/1-1-db-programming-basics.md#6-테이블-생성)처럼 테이블의 `hit`도 `INT`로 만든다.

## PooledDataSource: 커넥션 풀

`3-1 커넥션 풀` · 📄 [`PooledDataSource.java`](src/main/java/org/example/persistence/PooledDataSource.java)

<!-- code: src/main/java/org/example/persistence/PooledDataSource.java -->
```java
package org.example.persistence;

import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PooledDataSource {
    private static BasicDataSource basicDS;

    // static 블록: 이 클래스가 처음 사용되어 초기화될 때 한 번만 실행된다
    static {
        basicDS = new BasicDataSource();
        Properties properties = new Properties();

        // FileInputStream("src/main/resources/...")은 jar로 배포하면 경로가 없어지므로 클래스패스 기준으로 읽는다
        try (InputStream inputStream = PooledDataSource.class.getClassLoader()
                .getResourceAsStream("config/db.properties")) {
            if (inputStream == null) {   // 💡 추가: 파일이 없으면 원인을 바로 알 수 있게
                throw new IllegalStateException(
                        "config/db.properties가 없다. db.properties.example을 복사해서 만든다.");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }

        basicDS.setDriverClassName(properties.getProperty("DRIVER_CLASS"));   // JDBC 드라이버 로드
        basicDS.setUrl(properties.getProperty("DB_CONNECTION_URL"));
        basicDS.setUsername(properties.getProperty("DB_USER"));
        basicDS.setPassword(properties.getProperty("DB_PWD"));

        // 커넥션 풀 설정
        basicDS.setInitialSize(10);   // 처음 getConnection() 때 만들어 둘 커넥션 수
        basicDS.setMaxTotal(10);      // 동시에 빌려줄 수 있는 최대 커넥션 수
        basicDS.setMaxIdle(10);       // 💡 추가: 반납 후 풀에 남길 최대 수 (기본값 8). maxTotal과 같게
    }

    public static DataSource getDataSource() {
        return basicDS;
    }
}
```
<!-- /code -->

**실행 결과** (`db.properties` 없이 실행)

```text
Exception in thread "main" java.lang.ExceptionInInitializerError
	at org.example.Main.main(Main.java:19)
Caused by: java.lang.IllegalStateException: config/db.properties가 없다. db.properties.example을 복사해서 만든다.
	at org.example.persistence.PooledDataSource.<clinit>(PooledDataSource.java:27)
	... 1 more
```

- `static` 블록은 클래스가 처음 사용되어 초기화될 때 **한 번만** 실행된다. 그래서 `basicDS`는 프로그램 안에 하나뿐이다(싱글톤처럼 풀을 제공).
- 설정 파일은 `getClassLoader().getResourceAsStream("config/db.properties")`로 **클래스패스**에서 읽는다. Gradle은 `src/main/resources` 아래 파일을 빌드할 때 클래스패스(jar 안)에 넣는다. 3주차 슬라이드 11의 `new FileInputStream("src/main/resources/...")`는 프로젝트 폴더에서 실행할 때만 동작하고, jar로 배포하면 그 경로가 없어서 실패한다.
- `setInitialSize(10)`: 처음 `getConnection()`을 부를 때 커넥션 10개를 만들어 둔다. `setMaxTotal(10)`: 동시에 빌려줄 수 있는 최대 개수이다.

수업 코드에서 바꾼 점은 다음과 같다.

| 바꾼 곳 | 원본 | 이유 |
|---|---|---|
| 파일이 없을 때 | `properties.load(null)`에서 원인을 알기 어려운 `NullPointerException` | `getResourceAsStream()`은 파일이 없으면 `null`을 돌려준다. 바로 알 수 있도록 메시지를 붙인 `IllegalStateException`을 던진다. |
| `InputStream` | 닫지 않음 | try-with-resources로 닫는다. |
| `setMaxIdle(10)` | 없음 (기본값 8) | 3주차 슬라이드 6의 권장(`maxTotal = maxIdle`)대로 맞췄다. 기본값 8이면 10개를 모두 썼다가 반납할 때 2개는 풀에 남지 못하고 닫힌다. |
| 쓰지 않는 `import java.io.FileInputStream` | 있음 | 정리했다. |

## 설정 파일: db.properties와 build.gradle

`3-1 커넥션 풀` · 📄 [`db.properties.example`](src/main/resources/config/db.properties.example) · 📄 [`build.gradle`](build.gradle)

```properties
DRIVER_CLASS=com.mysql.cj.jdbc.Driver
DB_USER=root
DB_CONNECTION_URL=jdbc:mysql://localhost:3306/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
DB_PWD=your_password
```

- `db.properties.example`을 같은 폴더에 **`db.properties`로 복사**한 뒤 계정 · 비밀번호 · 포트를 자기 환경에 맞게 고친다.
- `db.properties`는 저장소의 `.gitignore`에 들어 있어 커밋되지 않는다. 비밀번호를 코드나 저장소에 남기지 않기 위해서이다.
- 접속 정보를 바꿀 때 코드 수정 → 컴파일 → 배포를 다시 하지 않고 이 파일만 고치면 된다.

`build.gradle`의 핵심은 다음과 같다.

| 설정 | 뜻 |
|---|---|
| `id 'application'` + `mainClass = 'org.example.Main'` | `gradlew run`으로 `Main`을 실행한다. |
| `id 'com.gradleup.shadow' version '8.3.6'` | `shadowJar` 태스크로 의존 라이브러리까지 포함한 **Fat JAR**를 만든다. |
| `implementation("com.mysql:mysql-connector-j:8.4.0")` | MySQL JDBC 드라이버 |
| `compileOnly` / `annotationProcessor 'org.projectlombok:lombok:1.18.36'` | Lombok (컴파일할 때만 필요) |
| `implementation("org.apache.commons:commons-dbcp2:2.13.0")` | 커넥션 풀 (commons-pool2, commons-logging이 함께 받아진다) |
| `jar { manifest { 'Main-Class': 'org.example.Main' } }` | jar의 시작 클래스 |

---

## ▶ 실행 방법

MySQL에 `mydb.board` 테이블([1-1 §6](../../week01-db-overview/1-1-db-programming-basics.md#6-테이블-생성))이 있어야 한다. 먼저 `db.properties`를 만든다.

```bash
cd code
cp src/main/resources/config/db.properties.example src/main/resources/config/db.properties
# db.properties의 DB_PWD 등을 자기 값으로 고친다
```

**방법 1: Gradle로 바로 실행**

```bash
./gradlew run            # Windows: .\gradlew.bat run
```

**방법 2: Fat JAR를 만들어 실행** (3주차 슬라이드 15\~16)

```bash
./gradlew clean shadowJar                         # Windows: .\gradlew.bat clean shadowJar
java -jar build/libs/jdbc-board-1.0-SNAPSHOT-all.jar
```

- `shadowJar`는 내 클래스와 MySQL 드라이버 · DBCP2 등 외부 라이브러리, `config/db.properties`까지 jar 하나에 넣는다. 그래서 `java -jar` 하나로 실행된다. 프로젝트 이름을 바꾸었으므로 jar 이름은 `JDBMProgramming-...`이 아니라 `jdbc-board-1.0-SNAPSHOT-all.jar`이다.
- ⚠ Fat JAR 안에는 `db.properties`(비밀번호 포함)가 들어간다. jar 파일을 다른 사람에게 주거나 저장소에 올리지 않는다(`build/`는 git 무시 대상).
- IntelliJ에서는 `code/` 폴더를 Gradle 프로젝트로 열고 `Main`의 ▶ 버튼으로 실행한다.

**실행 결과** (이 문서를 정리한 컴퓨터에서 `db.properties.example`의 자리표시자 비밀번호 그대로 실행)

```text
java.sql.SQLException: Cannot create PoolableConnectionFactory (Access denied for user 'root'@'localhost' (using password: YES))
	at org.apache.commons.dbcp2.BasicDataSource.createPoolableConnectionFactory(BasicDataSource.java:649)
	at org.apache.commons.dbcp2.BasicDataSource.createDataSource(BasicDataSource.java:552)
	at org.apache.commons.dbcp2.BasicDataSource.getConnection(BasicDataSource.java:727)
	at org.example.persistence.dao.BoardDAO.findAll(BoardDAO.java:32)
	at org.example.service.BoardService.findAll(BoardService.java:20)
	at org.example.Main.main(Main.java:24)
Caused by: java.sql.SQLException: Access denied for user 'root'@'localhost' (using password: YES)
	...
모든 게시글
```

- 비밀번호가 틀려 풀이 커넥션을 만들지 못했다. `BoardDAO`가 `SQLException`을 잡아 스택 트레이스만 찍고 빈 리스트를 돌려주므로, 프로그램은 멈추지 않고 `모든 게시글`만 출력된다.
- 올바른 비밀번호로 실행하면 `모든 게시글` 아래에 위 [BoardView](#boardview-view-계층)의 형식으로 글마다 한 줄씩 출력된다(값은 각자 넣은 더미 데이터에 따라 다르다).
- 💡 이렇게 실패를 조용히 삼키면 "글이 0개"인지 "DB 오류"인지 화면에서 구분할 수 없다. 3주차([3-2 §6](../../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md#6-sql-오류와-경고-관리))에서는 `SQLException`을 `RuntimeException`으로 감싸 위로 던지는 방식을 쓴다.

> 💡 **확인 방법과 JDK 버전**
> - 이 정리에서는 Gradle 대신 `javac`로 컴파일을 확인하였다(Gradle 캐시의 lombok 1.18.48, commons-dbcp2 2.14.0, commons-pool2 2.13.0을 클래스패스에 넣음). 6개 파일 모두 오류 없이 컴파일된다. `build.gradle`의 버전(lombok 1.18.36, dbcp2 2.13.0)과 조금 다르지만 쓰는 API는 같다.
> - **Lombok 1.18.36은 JDK 25에서 어노테이션 처리 중 `ExceptionInInitializerError`로 실패**하는 것을 확인했다. 또 Gradle 공식 호환 표 기준으로 JDK 25 위에서 Gradle을 실행하려면 9.1 이상이 필요해서, Wrapper의 Gradle 8.10은 JDK 25로 실행할 수 없다. 수업 기준인 **JDK 17**(또는 21)을 IntelliJ의 Gradle JVM으로 지정해서 빌드한다. JDK 25로 빌드하려면 Lombok과 Gradle(Wrapper)의 버전을 함께 올려야 한다.
