# 1-1. DB 프로그래밍 기초 (DBMS · MySQL · 개발 환경 · JDBC)

[🏠 1주차 학습 가이드](README.md) · 다음 주차: [2주차 JDBC 프로그래밍과 MVC 모델 ▶](../week02-jdbc-mvc/README.md)

---

## 1. DBMS

**DBMS**(Database Management System, 데이터베이스 관리 시스템)는 사용자가 데이터베이스 안의 데이터를 쉽게 조작할 수 있도록 도와주는 소프트웨어이다. 대표적인 제품으로 오라클(Oracle)과 MySQL이 있다.

| 구분 | 내용 |
|---|---|
| 많이 쓰는 DB | DB 엔진 순위(DB-Engines Ranking)에서 Oracle, MySQL, Microsoft SQL Server, PostgreSQL 등이 상위권이다. |
| 앞으로의 흐름 | 클라우드 시장에서는 오픈소스 기반 DB가 더 선호될 것으로 본다. |
| 이 수업 | **MySQL**을 사용한다. |
| 학과의 다른 수업 | 웹 프로그래밍 과목에서는 데이터베이스 파트가 빠질 예정이고(웹 관련 내용으로 대체), 빅데이터 수업에서 NoSQL의 대표인 MongoDB를 다룬다. |

---

## 2. MySQL 개요

### 역사

| 연도 | 사건 |
|---|---|
| 1995년 5월 | MySQL AB사가 첫 번째 버전을 발표 |
| 1998년 | 윈도우 버전(Windows 95와 NT) 발표 |
| 2008년 | 썬 마이크로시스템즈가 MySQL을 인수하면서 5.1 버전 발표 |
| 2009년 | 썬 마이크로시스템즈가 오라클에 인수 합병되면서 MySQL의 권리가 **오라클**로 넘어감 |

### 장점

- **오픈 소스 라이선스**이다. 단, 상업적으로 사용하면 비용이 발생할 수 있다.
- 다양한 운영체제에서 사용할 수 있다.
- C, C++, Java, PHP 등 여러 프로그래밍 언어를 위한 다양한 API를 제공한다. 자바에서는 **JDBC 드라이버**(MySQL Connector/J)로 연결한다.

---

## 3. MySQL 설치

[MySQL Installer](https://dev.mysql.com/downloads/installer/)로 설치한다. 잘 정리된 인터넷 블로그를 참고해서 설치해도 된다.

| 단계 | 할 일 |
|---|---|
| 기본 진행 | 대부분 기본 설정 그대로 두고 Next. 동의를 요구하면 동의한다. |
| Execute | 중간에 Execute 버튼이 있으면 먼저 실행한다(필요한 것들을 자동으로 설치). Failed가 난 제품만 다시 시도한다. |
| 설치할 제품 | **MySQL Server**와 **Connector/J**가 핵심이다. Python 관련 프로그램 같은 부가 제품은 없어도 된다. MySQL Workbench(GUI 도구)도 함께 설치하면 편하다. |
| 계정 | **root 비밀번호**를 설정한다(수업용이므로 보안 수준이 약해도 상관없다). 사용자를 추가할 수도 있다. |

> ⚠ **주의:** root 비밀번호는 자바 코드에서 DB에 접속할 때 그대로 쓰므로 꼭 기억해 둔다. 단, 비밀번호를 소스 코드에 적은 채로 GitHub 등에 올리지 않는다. 3주차에는 접속 정보를 설정 파일(`db.properties`)로 빼낸다.

> 💡 **참고:** MySQL 서버의 기본 포트는 **3306**이다. 다른 MySQL이 이미 설치되어 있어 3307 등으로 바꿔 설치했다면 접속 URL에도 그 포트를 적어야 한다(`jdbc:mysql://localhost:3307/mydb`). 포트 번호가 무엇인지는 → 컴퓨터네트워크 [5-1 상위 계층 식별 정보와 주소](../../computer-network/week05-data-flow/5-1-layer-identifiers-and-addresses.md#전송-계층-포트-번호)

---

## 4. 데이터베이스 생성

DDL(`CREATE DATABASE`)을 직접 쓰는 대신 **MySQL Workbench**로 만든다.

1. 툴바의 데이터베이스(스키마) 추가 버튼을 누른다.
2. 이름을 **`mydb`** 로 정한다. 자바 코드의 접속 URL에 이 이름이 들어가므로 기억해 둔다.
3. Apply를 누르고, 확인 창에서 한 번 더 Apply를 누른다.
4. 확인: 왼쪽 Navigator에 `mydb`가 보이면 된다. 또는 쿼리 탭에서 다음을 입력하고 `Ctrl + Enter`(현재 쿼리 실행)로 실행한다.

```sql
SHOW DATABASES;
```

Workbench가 실제로 실행하는 SQL은 다음과 같다.

```sql
CREATE SCHEMA `mydb`;      -- MySQL에서 SCHEMA와 DATABASE는 같은 뜻이다
```

---

## 5. 개발 환경

### IDE

자바 진영의 대표적인 IDE는 Eclipse(이클립스 재단), **IntelliJ IDEA**(JetBrains, 줄여서 IJ), NetBeans(썬 마이크로시스템즈 → 오라클)이고, VS Code도 쓴다. 이 수업은 **IntelliJ IDEA Community Edition**(무료)으로 진행한다.

| 구분 | 내용 |
|---|---|
| IntelliJ의 장점 | 최근 많은 개발자가 사용한다. 플러그인을 간편하게 설치할 수 있고, 자동 완성 기능과 단축키가 강력하다. |
| Ultimate | 모든 기능을 제공하는 유료 버전. 대학 이메일 인증으로 **교육 라이선스**(재학생 · 졸업생, 신청일부터 1년)를 받을 수 있다. |
| Community | 일부 기능만 제공하는 무료 버전. 수업은 이 버전으로 진행한다. |
| 자바 버전 | Java 17(반드시 따라야 하는 것은 아니다). Java 17로 바꾸려면 기존 JDK 제거 → 재부팅 → JDK 17 설치 → IntelliJ 설치 순서로 한다. |

### 빌드 도구 Gradle

**빌드 도구**(build tool)는 컴파일, 패키징, 테스트, 배포(deployment), 공개(publishing) 같은 개발 과정을 태스크(task) 단위로 관리한다. 개발할 때 가장 큰 장점은 **의존성(라이브러리) 관리**와 **버전 관리**이다. 대표적인 빌드 도구는 Maven과 **Gradle**이며, Gradle은 나중에 나온 만큼 장점이 더 많아서 최근에 많이 쓴다.

| 빌드 도구를 쓰지 않으면 | Gradle을 쓰면 |
|---|---|
| 필요한 라이브러리(jar)를 일일이 내려받는다. 예: 오라클 JDBC 라이브러리는 `C:\oraclexe\app\oracle\product\11.2.0\server\jdbc\lib`에 있다. | `build.gradle`의 `dependencies`에 한 줄 적으면 Gradle이 알아서 내려받는다. |
| jar를 프로젝트로 옮기고, 프로젝트 우클릭 → Build Path → Configure Build Path → Modulepath → Add External JARs로 클래스패스를 설정한다. | 클래스패스도 Gradle이 설정한다. |
| 회사에서 만든 프로젝트를 집 컴퓨터로 옮기면 클래스패스 경로가 달라져 실행이 안 될 수 있고, 다시 설정해야 한다. | `build.gradle`만 있으면 어느 컴퓨터에서나 같은 라이브러리를 받는다. |

### 프로젝트 생성과 문제 해결

IntelliJ에서 New Project → 빌드 시스템 **Gradle**, 언어 Java를 선택해 프로젝트를 만든다.

| 문제 | 해결 |
|---|---|
| 한글이 깨지며 `error: unmappable character (0xEB) for encoding x-windows-949` | Windows 기본 인코딩(MS949)으로 컴파일해서 생긴다. IntelliJ의 파일 인코딩을 **UTF-8**로 맞춘다(Settings → Editor → File Encodings). |
| 빌드가 안 될 때 | File → Settings → Build, Execution, Deployment → Build Tools → Gradle에서 **Build and run using**과 **Run tests using**을 IntelliJ IDEA로 바꾸고, **Gradle JVM**을 설치한 자바 17로 지정한다. |
| 의존성을 못 받을 때 | 방화벽(백신 등)이 Gradle의 다운로드를 막는 경우가 있다. |

---

## 6. 테이블 생성

Workbench에서 `mydb` 아래 Tables 우클릭 → Create Table로 **`board`** 테이블을 만든다. 열마다 PK(Primary Key), NN(Not Null), **AI(Auto Increment)** 등을 체크할 수 있다.

- **AI(Auto Increment)**: INSERT할 때 값을 채우지 않아도 자동으로 1씩 증가한 값이 들어간다. 게시글 번호 `id`에 쓴다.

슬라이드의 Workbench 화면에 나온 SQL은 다음과 같다.

```sql
CREATE TABLE `mydb`.`board` (
  `id` INT NOT NULL,
  `title` VARCHAR(45) NULL,
  `writer` VARCHAR(45) NULL,
  `contents` VARCHAR(255) NULL,
  `regdate` DATETIME NULL,
  `hit` VARCHAR(45) NULL,
  PRIMARY KEY (`id`));
```

> ⚠ **주의: 슬라이드 SQL의 두 가지**
> - 슬라이드는 "AI를 체크하라"고 하지만 화면의 SQL에는 `AUTO_INCREMENT`가 없다. AI를 체크하면 `` `id` INT NOT NULL AUTO_INCREMENT``가 된다. 이것이 없으면 `id`를 빼고 INSERT할 때 오류가 난다.
> - 조회수 `hit`가 `VARCHAR(45)`(문자열)로 되어 있다. 2주차 DAO는 `rs.getInt(6)`, DTO는 `int hit`로 다루므로 **`INT`** 로 만드는 것이 맞다(MySQL은 `'0'` 같은 숫자 문자열을 `getInt`로 읽어 주기는 한다).
>
> 고친 SQL은 다음과 같다.
> ```sql
> CREATE TABLE `mydb`.`board` (
>   `id` INT NOT NULL AUTO_INCREMENT,
>   `title` VARCHAR(45) NULL,
>   `writer` VARCHAR(45) NULL,
>   `contents` VARCHAR(255) NULL,
>   `regdate` DATETIME NULL,
>   `hit` INT NULL DEFAULT 0,
>   PRIMARY KEY (`id`));
> ```

### 더미 데이터 채우기

테이블 우클릭 → Send to SQL Editor → **Insert Statement**를 고르면 INSERT 문의 틀을 만들어 준다. 값을 채워 실행(번개 아이콘)한다. `id`는 AI이므로 빼도 된다.

```sql
INSERT INTO `mydb`.`board` (`title`, `writer`, `contents`, `regdate`, `hit`)
VALUES ('첫 글', 'kim', '안녕하세요', NOW(), 0);

SELECT * FROM board;      -- 들어갔는지 확인
```

> 💡 **참고:** Workbench는 기본적으로 auto-commit 모드이므로 INSERT가 바로 반영된다. auto-commit을 끈 상태라면 툴바의 커밋 버튼을 눌러야 다른 연결(자바 프로그램)에서 보인다. 트랜잭션과 커밋은 [3-2 트랜잭션](../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md)에서 다룬다.

---

## 7. JDBC

**JDBC**(Java Database Connectivity)는 자바에서 데이터베이스에 접속할 수 있도록 하는 **자바 표준 API**(`java.sql` 패키지)이다.

- DB 제조사마다 쓰는 통신 프로토콜이 다르므로, 원래는 클라이언트 프로그램을 DB에 맞게 따로 작성해야 한다.
- JDBC API 계층이 그 차이를 가려 주므로, 프로그래머는 **DB 종류와 관계없이 같은 API**(`Connection`, `Statement`, `ResultSet` …)를 쓴다. DB가 바뀌어도 코드는 거의 그대로이고, 드라이버와 접속 URL만 바꾸면 된다.

```mermaid
flowchart TB
    app["자바 애플리케이션<br/>(우리가 짜는 코드)"] --> api["JDBC API<br/>java.sql.Connection · Statement · ResultSet"]
    api --> dm["DriverManager<br/>URL을 보고 알맞은 드라이버를 고른다"]
    dm --> d1["JDBC 드라이버<br/>(Oracle)"] --> db1[("Oracle")]
    dm --> d2["JDBC 드라이버<br/>MySQL Connector/J"] --> db2[("MySQL")]
    dm --> d3["JDBC 드라이버<br/>(Sybase)"] --> db3[("Sybase")]
```

| 구성 요소 | 누가 만드나 | 역할 |
|---|---|---|
| JDBC API(인터페이스) | 자바(JDK) | `Connection`, `Statement`, `ResultSet` 같은 **인터페이스**를 정해 둔다. |
| JDBC 드라이버(구현체) | DB 제조사 | 그 인터페이스를 자기 DB에 맞게 구현한다. MySQL은 **Connector/J**(`com.mysql.cj.jdbc.Driver`)이다. |
| DriverManager | 자바(JDK) | 접속 URL(`jdbc:mysql://...`)을 보고 등록된 드라이버 중 알맞은 것으로 연결을 만든다. |

### MySQL JDBC 드라이버 추가 (Gradle)

Maven Repository에서 MySQL Connector/J를 검색해 의존성을 `build.gradle`에 추가한다. 추가한 뒤에는 IntelliJ에서 **Gradle 새로고침(Load Gradle Changes)** 을 해야 실제로 내려받는다.

```groovy
dependencies {
    testImplementation platform('org.junit:junit-bom:5.10.0')
    testImplementation 'org.junit.jupiter:junit-jupiter'
    implementation("com.mysql:mysql-connector-j:8.4.0")
}
```

> 💡 **참고:** 예전 이름은 `mysql:mysql-connector-java`(8.0.x까지)이고, 8.0.31부터 `com.mysql:mysql-connector-j`로 바뀌었다. 슬라이드의 Maven Repository 화면(8.0.26 등)은 예전 이름이다.

---

## 8. 연동 테스트

수업에서 공유한 예제(BOARD 테이블을 읽어 출력)를 실행해 DB 연동을 확인한다. 코드와 해설은 → [예제 코드 `JdbcSelectExample`](code/README.md#jdbc로-board-테이블-조회하기)

```java
Class.forName("com.mysql.cj.jdbc.Driver");                       // ① 드라이버 로드
String url = "jdbc:mysql://localhost/mydb";
Connection conn = DriverManager.getConnection(url, "root", "your_password");   // ② DB 연결
Statement stmt = conn.createStatement();                         // ③ Statement 생성
ResultSet rs = stmt.executeQuery("SELECT * FROM BOARD");         // ④ SQL 전송
while (rs.next()) { ... rs.getString("title") ... }              // ⑤ 결과 수신
rs.close(); stmt.close(); conn.close();                          // ⑥ 연결 끊기 (역순)
```

접속 URL은 다음과 같이 읽는다.

`jdbc:mysql://localhost:3306/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false`

| 부분 | 뜻 |
|---|---|
| `jdbc:` | JDBC URL임을 표시 |
| `mysql:` | 드라이버 종류(DriverManager가 이것을 보고 MySQL 드라이버를 고른다) |
| `//localhost` | DB 서버 주소(내 컴퓨터) |
| `:3306` | 포트(생략하면 3306) |
| `/mydb` | 데이터베이스 이름 |
| `?이름=값&이름=값` | 연결 옵션 |

연결에 문제가 있으면 옵션을 붙인 URL로 바꿔서 실행한다.

```java
String url = "jdbc:mysql://localhost/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false";
// String url = "jdbc:mysql://localhost/mydb";
```

각 옵션의 뜻과 JDBC 프로그래밍 6단계, 자원 해제, `PreparedStatement`는 2주차 [2-1 JDBC 프로그래밍](../week02-jdbc-mvc/2-1-jdbc-programming.md)에서 자세히 다룬다.

| 자주 나는 오류 | 원인 |
|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | 드라이버 jar가 클래스패스에 없다(Gradle 의존성 누락, Gradle 새로고침 안 함). |
| `Access denied for user 'root'@'localhost'` | 계정 · 비밀번호가 틀렸다. |
| `Communications link failure` | MySQL 서버가 꺼져 있거나 포트가 다르다. |
| `Unknown database 'mydb'` | 데이터베이스 이름이 다르거나 만들지 않았다. |
| `Table 'mydb.board' doesn't exist` | 테이블을 만들지 않았다. |
