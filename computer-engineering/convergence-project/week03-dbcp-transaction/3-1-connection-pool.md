# 3-1. 커넥션 풀 (DBCP · 설정 파일 · Fat JAR)

[🏠 3주차 학습 가이드](README.md) · 다음: [3-2. 트랜잭션과 SQL 예외 처리 ▶](3-2-transaction-and-sql-exception.md)

---

## 1. 기존 JDBC 프로그래밍의 문제점

2주차의 DAO는 메서드를 부를 때마다 `DriverManager.getConnection()`으로 **새 연결을 만들고**, 끝나면 `close()`로 **끊었다**.

- 클라이언트 요청을 처리할 때 가장 많은 시간이 드는 일은 `Connection` 객체를 만들고 DB에 접속하는 것이다.
- DB에 접근할 때마다 `Connection`을 만드는 것은 서버에 큰 부담이다.
- 모든 요청을 서버가 다 받아 줄 수 있을까? 요청이 몰리면 DB 연결이 끝없이 늘어나므로 **동시에 쓸 수 있는 연결 개수의 제한**이 필요하다.

📝 수업 중: 커넥션을 만들고 반환하기를 계속 반복하는 것은 큰 부담이다. 그래서 Commons DBCP를 쓸 것이다. 커넥션을 몇 개까지 유지하는 것이 적절할지는 파라미터로 정의한다.

> 💡 **참고: 연결 하나를 만드는 데 드는 일**
> MySQL 연결은 TCP 연결이다. `getConnection()` 한 번에 TCP 3-way 핸드셰이크(→ 컴퓨터네트워크 [9-3 TCP 3-way 핸드셰이크](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#tcp-3-way-핸드셰이크)), 서버 인사 메시지, 계정 · 비밀번호 인증, 세션 설정이 차례로 일어나고, `close()` 때는 연결 종료 과정이 또 일어난다. 정작 SQL 한 줄 실행보다 이 준비 과정이 더 오래 걸릴 수 있다.

---

## 2. 데이터베이스 커넥션 풀 (DBCP) ★

**데이터베이스 커넥션 풀**(DataBase Connection Pool, DBCP)은 DB 연결을 미리 만들어 두고 빌려 쓰는 방식이다.

- 미리 여러 개의 데이터베이스 `Connection`을 만들어 **풀(pool)** 에 보관한다.
- 요청마다 하나씩 `Connection`을 꺼내 쓰고, 다 쓰면 다시 풀에 **반환**한다(끊지 않는다).
- 오픈소스 라이브러리: Apache **Commons DBCP**, Tomcat-JDBC, BoneCP, HikariCP 등

📝 수업 중: 커넥션 풀의 구현체는 다양하다. Commons DBCP는 그중 하나이다.

> 💡 **참고:** 스프링 부트는 기본 커넥션 풀로 HikariCP를 쓴다. 어느 구현체든 `javax.sql.DataSource` 인터페이스를 구현하므로, DAO 코드는 `DataSource`의 `getConnection()`만 쓰면 구현체가 바뀌어도 그대로이다.

### 커넥션의 상태: Active와 Idle

```mermaid
stateDiagram-v2
    direction LR
    Idle: Idle (휴면, 풀에서 대기 중)
    Active: Active (활성, DAO가 사용 중)
    [*] --> Idle: 풀 생성 시 initialSize개 만들기
    Idle --> Active: ① 커넥션 요청 getConnection() → ② 할당
    Active --> Idle: ③ 사용 완료 close() → 풀에 반납
```

| 동작 | 일반 `Connection` | 풀에서 빌린 `Connection` |
|---|---|---|
| `getConnection()` | 새 TCP 연결을 만든다 | 풀의 Idle 커넥션 하나를 Active로 바꿔 빌려준다(없으면 새로 만들거나 기다린다) |
| `close()` | 연결을 끊는다 | 연결을 끊지 않고 풀에 **반납**한다(Active → Idle) |

★ 풀에서 빌린 커넥션도 **반드시 `close()`해야 한다.** `close()`를 하지 않으면 반납되지 않아 풀의 커넥션이 바닥나고(`maxTotal`개를 모두 빌려 간 상태), 다음 요청은 계속 기다리게 된다. try-with-resources를 그대로 쓰면 된다.

![커넥션 풀 대여·반납과 Service 계층 트랜잭션 묶기](images/dbcp-transaction-flow.svg)

> 💡 **참고:** 풀이 돌려주는 객체는 진짜 MySQL 연결을 감싼 **대리 객체**(wrapper)이다. 이 객체의 `close()`가 "연결 끊기" 대신 "풀에 돌려놓기"를 하도록 만들어져 있어서, DAO는 커넥션 풀이 있는지 없는지 모르고도 똑같이 `close()`를 부르면 된다.

### 동작 예

```mermaid
sequenceDiagram
    participant M as MemberDAO
    participant B as BookDAO
    participant O as BoardDAO
    participant P as DB ConnectionPool
    Note over P: ① 처음에는 풀에 커넥션이 없다
    M->>P: getConnection()
    Note over P: ② 커넥션이 없으니 C1을 만든다<br/>(1개, 또는 initialSize만큼)
    P-->>M: C1
    M->>P: ③ C1 반납 (close)
    B->>P: getConnection()
    P-->>B: ④ 새로 만들지 않고 C1을 빌려준다
    O->>P: getConnection() (C1은 BookDAO가 사용 중)
    P-->>O: C2를 만들어 빌려준다
```

---

## 3. DBCP 주요 속성

| 속성 | 뜻 | DBCP2 기본값 |
|---|---|---|
| `initialSize` | `BasicDataSource`를 만든 뒤 **처음 `getConnection()`을 호출할 때** 풀에 채워 넣을 커넥션 개수 | 0 |
| `maxTotal` (1.x에서는 `maxActive`) | **동시에** 사용할 수 있는 최대 커넥션 개수 | 8 |
| `maxIdle` | 커넥션을 풀에 반납할 때 풀에 남아 있을 수 있는 최대 개수 | 8 |
| `minIdle` | 최소한으로 유지할 커넥션 개수(요청량이 적을 때 쓰지 않는 자원을 반납하기 위한 옵션) | 0 |
| `maxWait` | 커넥션이 모두 사용 중일 때 빌리기를 기다리는 최대 시간 (💡 슬라이드에는 없음) | 무한(-1) |

**설정할 때 중요한 점**

- `initialSize`, `maxTotal`, `maxIdle`, `minIdle`은 같은 값으로 통일해도 무방하다.
- "실제로 성능에 영향을 주는 요소는 **커넥션을 몇 개까지 쓸 것인가**"이다.
- 적정 커넥션 수를 **모니터링한 뒤 값을 고정(fix)** 하는 것이 권장된다.

### 논리적 오류를 피하는 설정 ★

| 규칙 | 이유 |
|---|---|
| `maxTotal >= initialSize` | 처음에 만드는 커넥션 개수가 최대로 쓸 수 있는 개수보다 크면 안 된다. |
| `maxIdle >= minIdle` | 반대(`maxIdle < minIdle`)로 설정할 수는 있지만, 최대가 최소보다 작은 것은 논리적 오류이다. |
| `maxTotal = maxIdle` | 두 값이 같은 것이 바람직하다. 아래 예를 보자. |

`maxIdle`이 10이고 `maxTotal`이 그보다 크다고 하자.

1. 풀에 있는 10개가 모두 사용 중일 때 새 요청이 온다 → 새로 1개를 만든다(총 11개).
2. 10개가 반납된다(Idle 10개 = `maxIdle`).
3. 마지막 11번째가 반납될 때는 이미 허용 가능한 Idle 커넥션이 꽉 찼으므로 11번째 커넥션은 **닫혀서 삭제**된다.
4. 다시 10개가 모두 사용 중일 때 새 요청이 오면 11번째를 **또 다시 만든다**.

이렇게 생성 · 삭제가 반복되면 풀을 쓰는 의미가 줄어든다. `maxTotal = maxIdle`이면 만든 커넥션을 버리지 않는다.

📝 수업 중: 이미 10개인데 11개째가 반납되면 삭제가 일어나고, 또 필요해지면 다시 생성해야 한다. 생성과 삭제가 반복된다.

> 💡 **참고:** 수업 코드는 `setInitialSize(10)`, `setMaxTotal(10)`만 정하고 `maxIdle`은 정하지 않았다. 그러면 `maxIdle`이 기본값 **8**이라 10개를 모두 썼다가 반납할 때 2개는 풀에 남지 못하고 닫힌다. 저장소의 예제 코드는 `setMaxIdle(10)`을 추가했다(→ [2주차 예제 `PooledDataSource`](../week02-jdbc-mvc/code/README.md#pooleddatasource-커넥션-풀)).

---

## 4. 커넥션 풀 준비

### 빌드 도구가 없다면 (톰캣 서버 방식)

1. 바이너리 파일을 내려받는다: Commons Collections, **Commons DBCP**, **Commons Pool**(DBCP가 풀 기능을 Pool 라이브러리에 맡긴다).
   - `http://commons.apache.org/collections/`, `http://commons.apache.org/dbcp/`, `http://commons.apache.org/pool/`
2. 압축을 풀고 jar 파일을 Apache Tomcat 설치 경로의 `lib` 폴더에 복사한다. 이 방식에서 커넥션 풀은 이클립스 안이 아니라 **서버(톰캣)가 관리**한다.
3. Servers 폴더의 `context.xml` 끝에 `<Resource>`를 추가한다. 사용자 이름, 비밀번호, URL 등을 자기 환경에 맞게 고치고, 리소스 이름(`jdbc/MySQL`)을 기억해 둔다.

슬라이드 그림의 폴더 모습은 다음과 같다.

```text
apache-tomcat-9.0.19\lib\                  (톰캣 설치 경로의 lib 폴더)
├── annotations-api.jar, catalina.jar ...  (톰캣 기본 jar)
├── commons-collections4-4.3.jar           ← 복사한 jar
├── commons-dbcp2-2.6.0.jar                ← 복사한 jar
└── commons-pool2-2.6.2.jar                ← 복사한 jar

Servers\                                   (이클립스의 Servers 프로젝트)
└── Tomcat v9.0 Server at localhost-config\
    ├── catalina.policy
    ├── catalina.properties
    ├── context.xml                        ← 여기 끝에 <Resource> 추가
    ├── server.xml
    ├── tomcat-users.xml
    └── web.xml
```

```xml
<Resource
    name="jdbc/MySQL"
    type="javax.sql.DataSource"
    auth="Container"
    maxActive="30"
    maxIdle="3"
    maxWait="3000"
    username="root"
    password="your_password"
    testOnBorrow="true"
    driverClassName="com.mysql.jdbc.Driver"
    url="jdbc:mysql://localhost/mydb?characterEncoding=utf8&amp;serverTimezone=UTC&amp;useSSL=false"/>
</Context>
```

- 웹 서버 애플리케이션을 만들 때의 예이다. XML 안이라서 URL의 `&`를 `&amp;`로 쓴다(→ [2-1 DB 연결 옵션](../week02-jdbc-mvc/2-1-jdbc-programming.md#db-연결-옵션)).
- `maxActive`는 DBCP 1.x의 이름(2.x의 `maxTotal`), `com.mysql.jdbc.Driver`도 예전 드라이버 이름이다. `maxIdle="3"`, `maxActive="30"`은 위의 권장(`maxTotal = maxIdle`)과 다르다.

### Gradle을 이용 (수업 방식)

Maven Repository에서 DBCP를 검색해 원하는 버전의 의존성을 `build.gradle`에 넣는다. 검색 결과의 **Apache Commons DBCP**(`org.apache.commons » commons-dbcp2`, "Apache Commons DBCP software implements Database Connection Pooling")를 고른다. Commons Pool 등 필요한 라이브러리는 Gradle이 함께 받는다.

```groovy
implementation("org.apache.commons:commons-dbcp2:2.13.0")
```

---

## 5. 설정 파일로 접속 정보 분리

설정 정보는 소스 코드에 직접 넣는 것(**하드코딩**)보다 **외부에 따로 두는 것**이 운영 측면에서 효율적이다.

- 예: DB 접속 정보가 바뀌었다 → 하드코딩이면 코드 수정 → 컴파일 → 배포를 다시 해야 한다. 설정 파일이면 파일만 고친다.
- 다양한 변경 사항에도 소스 코드 수정을 최소화해야 한다. 이것이 스프링 프레임워크를 쓰는 이유이기도 하다.
- 비밀번호를 코드에서 빼내면 코드를 공유(GitHub 등)해도 비밀번호가 새지 않는다.

`src/main/resources` 아래에 `config` 폴더를 만들고 설정 파일 `db.properties`를 만든다. `src/main/resources` 아래 파일은 빌드할 때 **클래스패스**에 포함되기 때문이다. 파일 이름은 `application.properties`, `database.properties`처럼 다른 이름으로 정해도 된다.

```text
src
└── main
    ├── generated
    ├── java
    └── resources
        └── config
            └── db.properties
```

```properties
DRIVER_CLASS=com.mysql.cj.jdbc.Driver
DB_USER=root
DB_CONNECTION_URL=jdbc:mysql://localhost:3306/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
DB_PWD=your_password
```

- `.properties` 파일은 한 줄에 `키=값`을 적는 형식이다. 자바의 `java.util.Properties`가 읽는다.
- `allowPublicKeyRetrieval=true`는 MySQL 8의 기본 인증 방식에서 SSL 없이(`useSSL=false`) 접속할 때 나는 `Public Key Retrieval is not allowed` 오류를 피하는 옵션이다.

> ⚠ **주의: 슬라이드의 `db.yml`**
> 슬라이드는 "`config` 폴더에 `db.yml` 파일을 만든다"고 적고는 `db.properties`의 내용을 보여 준다. 수업 코드도 `db.properties`를 읽는다. `Properties.load()`는 `키=값`(또는 `키: 값`) 줄만 읽는 단순한 형식이라 YAML의 계층 구조를 해석하지 못한다. **`db.properties`로 만든다.**
>
> 💡 YAML(`.yml`)은 속성을 계층적으로 표현할 때 읽기 쉬워서 최근에 많이 쓴다(예: 스프링 부트의 `application.yml`). 단, 읽으려면 SnakeYAML 같은 별도 라이브러리가 필요하다.

> ⚠ **주의:** `db.properties`에는 비밀번호가 들어 있으므로 GitHub 등에 공유하지 않는다. 값을 비운 `db.properties.example`만 공유하고, 각자 복사해서 쓴다(→ [2주차 예제의 설정 파일](../week02-jdbc-mvc/code/README.md#설정-파일-dbproperties와-buildgradle)).

---

## 6. PooledDataSource: 커넥션 풀을 하나만 만들어 제공

`persistence` 패키지 바로 아래에 `PooledDataSource` 클래스를 만든다. 커넥션 풀을 싱글톤처럼 하나만 만들어 제공하고 관리한다.

```text
java
└── persistence
    ├── dao
    │   └── BoardDAO
    ├── dto
    │   └── BoardDTO
    └── PooledDataSource      ← dao · dto와 같은 높이
```

슬라이드 코드의 import는 다음과 같다.

```java
import org.apache.commons.dbcp2.BasicDataSource;
import javax.sql.DataSource;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
```

```java
public class PooledDataSource {
    private static BasicDataSource basicDS;

    static {
        try {
            basicDS = new BasicDataSource();
            Properties properties = new Properties();
            InputStream inputStream = new FileInputStream("src/main/resources/config/db.properties");
            properties.load(inputStream);
            basicDS.setDriverClassName(properties.getProperty("DRIVER_CLASS"));   // loads the jdbc driver
            basicDS.setUrl(properties.getProperty("DB_CONNECTION_URL"));
            basicDS.setUsername(properties.getProperty("DB_USER"));
            basicDS.setPassword(properties.getProperty("DB_PWD"));
            // Parameters for connection pooling
            basicDS.setInitialSize(10);
            basicDS.setMaxTotal(10);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static DataSource getDataSource() {
        return basicDS;
    }
}
```

- **`static` 블록** 안의 코드는 그 클래스가 처음 사용되어 **초기화될 때 자동으로 한 번** 실행된다. 그래서 풀(`basicDS`)은 프로그램에 하나뿐이다.
- `BasicDataSource`가 Commons DBCP2의 커넥션 풀 구현체이고, `DataSource` 인터페이스를 구현한다. `getDataSource()`는 구현체가 아니라 인터페이스 타입(`DataSource`)으로 돌려준다.
- `FileInputStream` 부분은 아래 §8처럼 `getResourceAsStream()`으로 바꾼다.

📝 수업 중: 현대 서버는 단일 서버가 아니라 **멀티 서버**로 이루어진다.

> 💡 **참고:** static 필드로 만든 풀은 **JVM(서버 프로그램) 하나 안에서만** 하나이다. 같은 프로그램을 서버 여러 대에 띄우면 서버마다 자기 풀을 가지므로, DB가 받는 연결 수는 "서버 수 × `maxTotal`"이 된다. DB의 최대 연결 수(MySQL `max_connections`)를 넘지 않도록 정해야 한다.

### 초기화 순서

```mermaid
flowchart TB
    a["Main: PooledDataSource.getDataSource() 호출"] --> b["PooledDataSource 클래스 초기화<br/>(처음 사용될 때 한 번)"]
    b --> c["static 블록 실행<br/>db.properties 읽기 → BasicDataSource 설정"]
    c --> d["basicDS 초기화 완료"]
    d --> e["getDataSource() 실행 → basicDS 반환"]
```

```java
public class Main {
    public static void main(String[] args) {
        DataSource dataSource = PooledDataSource.getDataSource();
        BoardDAO boardDAO = new BoardDAO(dataSource);
        BoardService boardService = new BoardService(boardDAO);
        BoardView boardView = new BoardView();

        List<BoardDTO> all = boardService.findAll();
        boardView.printAll(all);
    }
}
```

---

## 7. DAO에서 DataSource 사용

DAO는 더 이상 URL · 계정 · 비밀번호를 알 필요가 없다. 생성자로 받은 `DataSource`에서 커넥션을 빌린다.

| 기존 (2주차) | 변경 (3주차) |
|---|---|
| `Connection conn = DriverManager.getConnection(url, "root", "...");` | `Connection conn = ds.getConnection();` |
| DAO 안에 `url` 문자열이 있다 | `url`이 필요 없다. DB 접속 정보는 `db.properties` → `PooledDataSource`가 관리한다 |

```java
@RequiredArgsConstructor
public class BoardDAO {
    private final DataSource ds;

    public List<BoardDTO> findAll() {
        String sql = "SELECT * FROM BOARD";
        List<BoardDTO> boardDTOs = new ArrayList<>();
        try (
                Connection conn = ds.getConnection();      // 풀에서 빌린다
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
        ) {
            // ... 2주차와 같다
        }
        // ...
    }
}
```

Lombok의 `@RequiredArgsConstructor`는 **`final` 필드를 인자로 받는 생성자**를 만들어 준다. 이 어노테이션이 없다면 직접 쓴다.

```java
public class BoardDAO {
    private final DataSource ds;

    public BoardDAO(DataSource ds) {
        this.ds = ds;
    }
}
```

📝 수업 중: `final` 필드는 선언할 때 초기화하거나, `final` 필드를 받는 생성자를 정의하면 된다(초기화 블록에서 초기화해도 되지만 필요 없다).

> ⚠ **주의:** `private final DataSource ds;`만 쓰고 생성자도 `@RequiredArgsConstructor`도 없으면 `variable ds not initialized in the default constructor` 컴파일 오류가 난다. `final` 필드는 객체가 만들어질 때까지 반드시 한 번 값이 정해져야 한다.

---

## 8. 리소스 읽기: FileInputStream을 쓰면 안 되는 이유

프로젝트 안에 포함해서 함께 배포할 리소스(`db.properties`)를 읽을 때 `FileInputStream`을 쓰면 안 된다.

| 방법 | 기준 | 문제 |
|---|---|---|
| `new FileInputStream("src/main/resources/config/db.properties")` | **운영체제의 파일 시스템 경로**(현재 작업 폴더 기준) | IntelliJ에서 프로젝트 폴더를 기준으로 실행할 때만 동작한다. **Runnable JAR**로 배포하면 그 경로에 파일이 없어서 `FileNotFoundException`이 난다. |
| `getClassLoader().getResourceAsStream("config/db.properties")` | **클래스패스** | 클래스패스(빌드 결과 폴더나 jar 안)에서 찾으므로 어디서 실행해도 동작한다. ✅ |

```java
// InputStream inputStream = new FileInputStream("src/main/resources/config/db.yml");
Class<PooledDataSource> pooledDataSourceClass = PooledDataSource.class;
InputStream inputStream = pooledDataSourceClass.getClassLoader().getResourceAsStream("config/db.properties");
```

> ⚠ **주의:** `getResourceAsStream()`은 파일을 못 찾으면 예외 대신 **`null`을 돌려준다.** 그대로 `properties.load(null)`을 하면 `NullPointerException`이 나서 원인을 알기 어렵다. 저장소의 예제 코드는 `null`이면 "db.properties가 없다"는 메시지로 예외를 던지도록 고쳤다.

### Runnable JAR와 Fat JAR

- **jar**: 클래스 파일의 묶음(zip 형식)이다.
- **Runnable JAR**(실행 가능한 jar): `main` 메서드를 가진 클래스를 담고 있고, 매니페스트에 `Main-Class`가 적혀 있어서 `java -jar RUNNABLE-JAR.jar`로 JVM에서 바로 실행할 수 있다.
- **Fat JAR**: 내가 만든 클래스뿐 아니라 실행에 필요한 **외부 라이브러리까지 하나의 jar에 모두 포함**한 jar이다. 일반 jar에는 MySQL 드라이버나 DBCP가 없어서 `java -jar`로 실행하면 `ClassNotFoundException`이 난다.

Gradle에서 Fat JAR를 만들려면 **shadow 플러그인**을 추가한다.

```groovy
plugins {
    id 'java'
    id 'application'
    id 'com.gradleup.shadow' version '8.3.6'
}

group = 'org.example'
version = '1.0-SNAPSHOT'

repositories {
    mavenCentral()
}

application {
    mainClass = 'org.example.Main'
}

dependencies {
    testImplementation platform('org.junit:junit-bom:5.10.0')
    testImplementation 'org.junit.jupiter:junit-jupiter'
    implementation("com.mysql:mysql-connector-j:8.4.0")
    compileOnly 'org.projectlombok:lombok:1.18.36'
    annotationProcessor 'org.projectlombok:lombok:1.18.36'
    implementation("org.apache.commons:commons-dbcp2:2.13.0")
}

test {
    useJUnitPlatform()
}

jar {
    manifest {
        attributes('Main-Class': 'org.example.Main')
    }
}
```

```bash
.\gradlew.bat clean shadowJar                        # Fat JAR 만들기 → build/libs/...-all.jar
java -jar .\JDBMProgramming-1.0-SNAPSHOT-all.jar     # build/libs 폴더에서 실행
```

- `id 'application'`과 `mainClass`는 실행할 메인 클래스를 정하고, `jar { manifest { ... } }`는 매니페스트에 `Main-Class`를 적는다. `shadowJar` 작업은 shadow 플러그인이 추가한다.
- 만들어진 jar는 다음 위치에 생긴다(슬라이드 그림).

```text
JDBMProgramming
├── .gradle
├── .idea
└── build
    ├── classes
    ├── generated
    └── libs
        └── JDBMProgramming-1.0-SNAPSHOT-all.jar
```

- jar 이름은 `프로젝트이름-버전-all.jar`이다. 저장소의 예제는 프로젝트 이름을 `jdbc-board`로 바꾸었으므로 `jdbc-board-1.0-SNAPSHOT-all.jar`이다(→ [2주차 예제 실행 방법](../week02-jdbc-mvc/code/README.md#-실행-방법)).
- `src/main/resources/config/db.properties`도 jar 안의 `config/db.properties`로 들어간다. 그래서 `getResourceAsStream("config/db.properties")`로 읽힌다. FileInputStream 방식이면 jar를 다른 폴더에서 실행했을 때 실패한다.

> ⚠ **주의:** Fat JAR 안에 `db.properties`(비밀번호)가 그대로 들어간다. jar를 공유하지 않는다.

---

## 9. DTO vs VO

슬라이드에는 제목만 있고 "JDBMProgramming 압축 파일은 3주차 강의의 최종 결과 프로젝트"라는 안내만 있다. 두 개념의 일반적인 차이는 다음과 같다.

| 구분 | DTO (Data Transfer Object) | VO (Value Object) |
|---|---|---|
| 목적 | 계층 사이에 데이터를 **옮기는** 그릇 | **값 그 자체**를 표현 (예: 금액, 좌표, 기간) |
| 변경 | setter가 있어 값을 바꿀 수 있다(가변) | 만든 뒤 바꿀 수 없다(**불변**). 필드가 `final`, setter 없음 |
| 같음 비교 | 보통 따지지 않는다 | 필드 값이 같으면 같은 객체로 본다(`equals` · `hashCode` 재정의) |
| 로직 | 없다(getter · setter뿐) | 값과 관련된 로직을 가질 수 있다(예: `Money.add()`) |
| 예 | `BoardDTO` | `new Money(1000, "KRW")` |

💡 자바 16 이상의 `record`는 VO를 만들기 좋다(`record Money(long amount, String currency) {}` → 불변, `equals` · `hashCode` · `toString` 자동). 일부 책과 회사에서는 DTO를 VO라고 부르기도 해서 용어가 섞여 쓰인다.

---

## 종합 연습문제

### 문제 1. 커넥션 풀 설정과 커넥션 누수

> ① 커넥션 풀(DBCP)의 4가지 핵심 크기 속성(`initialSize`, `maxTotal`, `maxIdle`, `minIdle`)이 지켜야 할 대소 관계 2가지와 권장 설정 1가지를 쓰라.
> ② `maxIdle = 10`, `maxTotal = 15`일 때, 15개를 모두 빌려 쓴 뒤 차례로 반납하면 어떤 일이 생기는가? 바람직한 설정은?
> ③ 다음 설정 중 논리적으로 잘못된 것을 모두 고르라.
> (a) `initialSize = 10, maxTotal = 5`  (b) `maxIdle = 3, minIdle = 5`  (c) `initialSize = 10, maxTotal = 10, maxIdle = 10, minIdle = 5`
> ④ 풀에서 빌린 커넥션을 `close()`하지 않으면 어떻게 되는가?

<details><summary><b>정답 보기</b></summary>

① 대소 관계: **`maxTotal ≥ initialSize`**, **`maxIdle ≥ minIdle`** (또한 `maxTotal ≥ maxIdle`) / 권장 설정: **`maxTotal = maxIdle`**
② 10개까지는 풀에 남지만 11\~15번째는 반납될 때 Idle이 꽉 차 **닫혀 삭제**된다. 다시 많이 필요해지면 또 만들어야 해서 **생성 · 삭제가 반복**된다. **`maxTotal = maxIdle`** 로 맞춘다.
③ **(a), (b)**
④ 반납되지 않아 풀의 커넥션이 바닥난다(`maxTotal`개를 모두 빌려 간 상태). 다음 요청은 커넥션을 얻지 못하고 기다리거나 시간 초과로 실패한다(**커넥션 누수**).

</details>

<details><summary><b>풀이 보기</b></summary>

**① 네 설정값의 뜻**

| 설정 | 뜻 | 관계가 깨지면 |
|---|---|---|
| `initialSize` | 풀을 만들 때 **처음 만들어 두는** 커넥션 수 | `maxTotal`보다 크면 최대보다 많이 만들라는 모순 |
| `maxTotal` | 동시에 존재할 수 있는(Active + Idle) **최대** 커넥션 수 | |
| `maxIdle` | 반납되어 **쉬고 있을 수 있는**(Idle) 최대 수. 넘으면 반납 시 닫음 | `minIdle`보다 작으면 최소 유지 수를 지킬 수 없음 |
| `minIdle` | 최소한 쉬고 있게 유지하는 수 | |

**② 상황 추적** (`maxIdle = 10`, `maxTotal = 15`)

| 순서 | 일 | Active (빌려줌) | Idle (쉼) | 비고 |
|:-:|---|:-:|:-:|---|
| 1 | 15개 모두 대여 | 15 | 0 | 10개로 모자라 5개를 새로 만듦 |
| 2 | 10개 반납 | 5 | 10 | Idle이 `maxIdle`에 도달 |
| 3 | 나머지 5개 반납 | 0 | 10 | Idle 자리가 없어 5개는 **닫혀 삭제** |
| 4 | 다시 15개 필요 | 15 | 0 | 5개를 **또 새로 만듦** → 반복 |

- 커넥션 생성은 네트워크 연결과 인증이 필요해 비싸다. `maxTotal = maxIdle`(= 15)이면 만든 커넥션을 버리지 않는다.

**③ 설정 판단**

| 설정 | 판단 |
|---|---|
| (a) | 처음 만드는 개수(10)가 최대(5)보다 크다 → `maxTotal ≥ initialSize` 위반 |
| (b) | 최대 Idle(3)이 최소 Idle(5)보다 작다 → `maxIdle ≥ minIdle` 위반 |
| (c) | 10 ≥ 10, 10 ≥ 5를 모두 만족하고 `maxTotal = maxIdle`이므로 바람직하다 |

**④** `getConnection()`은 대여(Idle → Active), `close()`는 TCP 연결을 끊는 것이 아니라 풀에 **반납**(Active → Idle)이다. `close()`를 호출하지 않으면 계속 Active로 남아 커넥션 풀이 고갈된다. try-with-resources로 닫는 이유이다.

</details>

### 문제 2. O / X 함정 확인

> 1. 커넥션 풀(DBCP)에서 빌린 `Connection`은 연결을 재사용해야 하므로 사용이 끝나도 `close()`를 호출하면 안 된다.
> 2. Runnable JAR(Fat JAR) 안에 포함된 `db.properties`를 읽을 때는 `new FileInputStream("src/main/resources/config/db.properties")`를 써야 한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 |
|:-:|:-:|
| **X** | **X** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | 풀에서 빌린 `Connection`의 `close()`는 연결을 끊지 않고 **풀에 반납**한다. 부르지 않으면 커넥션이 누수되어 풀이 고갈된다. | 커넥션 풀을 써도 다 쓰면 **반드시 `close()`** 를 호출해 반납한다. |
| 2 | X | `FileInputStream`은 현재 작업 폴더 기준 파일 시스템 경로이므로 JAR로 배포하면 `FileNotFoundException`이 난다. | `getClassLoader().getResourceAsStream("config/db.properties")`처럼 **클래스패스**에서 읽는다. |

</details>

---

[🏠 3주차 학습 가이드](README.md) · 다음: [3-2. 트랜잭션과 SQL 예외 처리 ▶](3-2-transaction-and-sql-exception.md)
