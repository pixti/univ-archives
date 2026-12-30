# 1-1. DB 프로그래밍 기초 (DBMS · MySQL · 개발 환경 · JDBC)

[🏠 1주차 학습 가이드](README.md) · 다음 주차: [2주차 JDBC 프로그래밍과 MVC 모델 ▶](../week02-jdbc-mvc/README.md)

---

## 1. DBMS

**DBMS**(Database Management System, 데이터베이스 관리 시스템)는 사용자가 데이터베이스 안의 데이터를 쉽게 조작할 수 있도록 도와주는 소프트웨어이다. 대표적인 제품으로 오라클(Oracle)과 MySQL이 있다.

슬라이드의 그림은 DBMS가 응용 프로그램 · 사용자와 실제 저장 공간 사이에 놓인다는 것을 보여 준다.

```mermaid
flowchart LR
    apps["Applications<br/>(응용 프로그램)"] <--> dbms
    other["Other DBMS<br/>(다른 DBMS)"] <--> dbms
    users["Users<br/>(사용자)"] <--> dbms
    dbms["DBMS<br/>데이터 정의 · 기록 · 질의 · 갱신 · 관리<br/>(define, record, query, update, manage data)"] <--> storage["Storage Area<br/>(저장 공간)"]
    storage --- r[("Relational Database<br/>관계형")]
    storage --- h[("Hierarchical Database<br/>계층형")]
    storage --- f[("Flat Files Database<br/>플랫 파일")]
    storage --- o[("Objects Database<br/>객체")]
```

- 응용 프로그램, 다른 DBMS, 사용자는 저장 공간에 직접 접근하지 않고 **DBMS를 통해** 데이터를 다룬다.
- DBMS가 데이터를 정의하고, 기록하고, 질의하고, 갱신하고, 관리하는 일을 맡는다.
- 저장 방식에 따라 관계형, 계층형, 플랫 파일, 객체 데이터베이스 등이 있다. MySQL은 **관계형** DBMS이다.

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

슬라이드의 설치 화면(MySQL Installer 8.0.16)을 순서대로 정리하면 다음과 같다.

| 화면 | 슬라이드에서 고른 값 · 내용 |
|---|---|
| 다운로드 | Windows용 MSI Installer가 두 가지이다. `mysql-installer-web-community`(약 20MB, 설치하면서 필요한 것을 내려받음)와 `mysql-installer-community`(약 373MB, 전체 포함). |
| License Agreement | GNU GPL 버전 2 라이선스에 동의(I accept the license terms)하고 Next |
| Choosing a Setup Type | **Developer Default**(개발에 필요한 제품 전체: MySQL Server, Workbench, MySQL for Excel · Visual Studio, Connector 등). 그 밖에 Server only, Client only, Full, Custom이 있다. |
| Check Requirements | 필요한 구성 요소(예: Microsoft Visual C++ 2015 Redistributable)를 설치한다. 요구 사항이 안 맞는 제품이 남으면 "One or more product requirements have not been satisfied" 창이 뜨고, Yes를 누르면 그 제품만 빼고 진행한다. |
| Installation | 제품 목록이 Ready to download 상태일 때 **Execute**를 누른다. 슬라이드 예에서는 Connector/ODBC만 Failed이고 나머지는 Complete이다. Failed 제품만 다시 시도하면 된다. |
| High Availability | **Standalone MySQL Server / Classic MySQL Replication**(서버 한 대). InnoDB Cluster는 서버가 최소 3대 필요한 고가용성 구성이다. |
| Type and Networking | Config Type **Development Computer**, **TCP/IP** 체크, **Port 3306**, X Protocol Port 33060, Open Windows Firewall ports for network access 체크 |
| Authentication Method | **Use Strong Password Encryption**(권장, MySQL 8의 SHA256 기반 `caching_sha2_password`). Legacy(MySQL 5.x 호환)는 새 방식을 지원하지 않는 오래된 드라이버 · 클라이언트를 써야 할 때만 고른다. |
| Accounts and Roles | root 비밀번호를 정하고, Add User로 사용자를 추가할 수 있다(슬라이드 예: User Name `kim`, Host `<All Hosts (%)>`, Role DB Admin). |
| Windows Service | MySQL Server를 Windows 서비스로 등록(서비스 이름 **MySQL80**), Start the MySQL Server at System Startup 체크, Standard System Account |
| Apply Configuration | Execute를 누르면 설정 파일 작성 → 방화벽 규칙 → 서비스 등록 → DB 초기화 → 서버 시작 → 보안 설정 → 사용자 계정 생성 → 시작 메뉴 등록을 차례로 한다. |
| MySQL Router Configuration | InnoDB Cluster용이므로 체크하지 않고 Finish |
| Samples and Examples | Connect To Server에서 root와 비밀번호를 넣고 Check → "All connections succeeded"(MySQL Server 8.0.16, 포트 3306, Stand-alone Server)를 확인한 뒤 Execute |
| Installation Complete | Start MySQL Workbench after Setup, Start MySQL Shell after Setup을 체크하고 Finish |

설치가 끝나면 Workbench의 `Local instance MySQL80`에 접속해 서버가 **running** 상태인지 볼 수 있다. Navigator의 SCHEMAS에는 예제 스키마 `sakila`, `sys`, `world`가 보인다.

> ⚠ **주의:** root 비밀번호는 자바 코드에서 DB에 접속할 때 그대로 쓰므로 꼭 기억해 둔다. 단, 비밀번호를 소스 코드에 적은 채로 GitHub 등에 올리지 않는다. 3주차에는 접속 정보를 설정 파일(`db.properties`)로 빼낸다.

> 💡 **참고:** MySQL 서버의 기본 포트는 **3306**이다. 다른 MySQL이 이미 설치되어 있어 3307 등으로 바꿔 설치했다면 접속 URL에도 그 포트를 적어야 한다(`jdbc:mysql://localhost:3307/mydb`). 포트 번호가 무엇인지는 → 컴퓨터네트워크 [5-1 상위 계층 식별 정보와 주소](../../computer-network/week05-data-flow/5-1-layer-identifiers-and-addresses.md#전송-계층-포트-번호)

---

## 4. 데이터베이스 생성

DDL(`CREATE DATABASE`)을 직접 쓰는 대신 **MySQL Workbench**로 만든다.

1. 툴바의 데이터베이스(스키마) 추가 버튼을 누른다.
2. 이름(Name)을 **`mydb`** 로 정한다. 자바 코드의 접속 URL에 이 이름이 들어가므로 기억해 둔다. Charset/Collation은 Default 그대로 둔다.
3. 오른쪽 아래의 Apply를 누르고, 확인 창(Review the SQL Script to be Applied on the Database)에서 한 번 더 Apply를 누른다.
4. 확인: 왼쪽 Navigator에 `mydb`가 보이면 된다. 또는 쿼리 탭에서 다음을 입력하고 `Ctrl + Enter`(현재 쿼리 실행)로 실행한다.

```sql
SHOW DATABASES;
```

슬라이드의 실행 결과(Result Grid)는 다음과 같다. `mydb` 외에는 MySQL이 기본으로 만드는 시스템 DB와 예제 DB이다.

```text
Database
information_schema
mydb
mysql
performance_schema
sakila
sys
world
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
| Ultimate | 모든 기능을 제공하는 유료 버전. 슬라이드 기준 가격은 단체 · 기업용 연간 $499.00(매달 $49.90), 개인용 연간 $149.00(매달 $14.90)이다. 대학 이메일 인증으로 **교육 라이선스**(재학생 · 졸업생, 신청일부터 1년)를 받을 수 있다. |
| Community | 일부 기능만 제공하는 무료 버전. 수업은 이 버전으로 진행한다. |
| 자바 버전 | Java 17(반드시 따라야 하는 것은 아니다). Java 17로 바꾸려면 기존 JDK 제거 → 재부팅 → JDK 17 설치 → IntelliJ 설치 순서로 한다. |

### 빌드 도구 Gradle

**빌드 도구**(build tool)는 컴파일, 패키징, 테스트, 배포(deployment), 공개(publishing) 같은 개발 과정을 태스크(task) 단위로 관리한다. 개발할 때 가장 큰 장점은 **의존성(라이브러리) 관리**와 **버전 관리**이다. 대표적인 빌드 도구는 Maven과 **Gradle**이며, Gradle은 나중에 나온 만큼 장점이 더 많아서 최근에 많이 쓴다.

- 💡 C 프로그램에서 같은 역할을 하는 도구가 `make`이다(오픈소스소프트웨어 [12-2 make 시스템](../../../computer-engineering/open-source-software/week12-package-build-debug/12-2-gcc-make.md#4-make-시스템)). 필요한 라이브러리를 저장소에서 의존성까지 자동으로 받아 주는 것은 리눅스 `apt`가 패키지를 설치하며 의존성을 해결하는 것과 비슷하다([12-1 패키지 관리](../../../computer-engineering/open-source-software/week12-package-build-debug/12-1-package-archive.md#1-패키지-관리-package-management)).

| 빌드 도구를 쓰지 않으면 | Gradle을 쓰면 |
|---|---|
| 필요한 라이브러리(jar)를 일일이 내려받는다. 예: 오라클 JDBC 라이브러리(`ojdbc5`, `ojdbc6`, `ojdbc6_g`)는 `C:\oraclexe\app\oracle\product\11.2.0\server\jdbc\lib`에 있다. 슬라이드는 `ojdbc6`과 `mysql-connector-java-5.1.47` jar를 JDK 폴더(`C:\Program Files\Java\jdk-12.0.1\lib`)에 복사해 둔 화면도 보여 준다. | `build.gradle`의 `dependencies`에 한 줄 적으면 Gradle이 알아서 내려받는다. |
| jar를 프로젝트로 옮기고, 프로젝트 우클릭 → Build Path → Configure Build Path → Modulepath → Add External JARs로 클래스패스를 설정한다. | 클래스패스도 Gradle이 설정한다. |
| 회사에서 만든 프로젝트를 집 컴퓨터로 옮기면 클래스패스 경로가 달라져 실행이 안 될 수 있고, 다시 설정해야 한다. | `build.gradle`만 있으면 어느 컴퓨터에서나 같은 라이브러리를 받는다. |

### 프로젝트 생성과 문제 해결

IntelliJ에서 New Project → 빌드 시스템 **Gradle**, 언어 Java를 선택해 프로젝트를 만든다. 슬라이드의 New Project 화면에서 고른 값은 다음과 같다.

| 항목 | 값 |
|---|---|
| 왼쪽 목록 | Java |
| Name | `JDBCProgramming` |
| Location | `E:\DBStudy` |
| Build system | **Gradle**(IntelliJ · Maven · Gradle 중) |
| JDK | 17(Oracle OpenJDK 17.0.10) |
| Gradle DSL | **Groovy**(Kotlin · Groovy 중). 그래서 설정 파일이 `build.gradle`이다(Kotlin을 고르면 `build.gradle.kts`). |
| Add sample code | 체크(`src/main/java`에 `org.example.Main`이 만들어진다) |

만들어진 프로젝트의 구조는 다음과 같다.

```text
JDBCProgramming/
├── .gradle/
├── .idea/              IntelliJ 설정
├── gradle/             Gradle Wrapper
├── src/
│   ├── main/           소스 코드 (src/main/java)
│   └── test/           테스트 코드
├── build.gradle        의존성을 적는 파일
├── gradlew             Gradle Wrapper 실행 스크립트 (macOS · Linux)
├── gradlew.bat         Gradle Wrapper 실행 스크립트 (Windows)
└── settings.gradle     프로젝트 이름 등
```

| 문제 | 해결 |
|---|---|
| 한글이 깨지며 `error: unmappable character (0xEB) for encoding x-windows-949` | Windows 기본 인코딩(MS949)으로 컴파일해서 생긴다. IntelliJ의 파일 인코딩을 **UTF-8**로 맞춘다(Settings → Editor → File Encodings). |
| 빌드가 안 될 때 | File → Settings → Build, Execution, Deployment → Build Tools → Gradle에서 **Build and run using**과 **Run tests using**을 IntelliJ IDEA로 바꾸고, **Gradle JVM**을 설치한 자바 17로 지정한다(슬라이드 화면은 `JAVA_HOME` 11.0.10으로 되어 있는 예이다). Use Gradle from은 `'gradle-wrapper.properties' file` 그대로 둔다. |
| 의존성을 못 받을 때 | 방화벽(백신 등)이 Gradle의 다운로드를 막는 경우가 있다. |

---

## 6. 테이블 생성

Workbench에서 `mydb` 아래 Tables 우클릭 → Create Table로 **`board`** 테이블을 만든다. 열마다 PK(Primary Key), NN(Not Null), **AI(Auto Increment)** 등을 체크할 수 있다.

- **AI(Auto Increment)**: INSERT할 때 값을 채우지 않아도 자동으로 1씩 증가한 값이 들어간다. 게시글 번호 `id`에 쓴다.

열 목록의 체크 상자는 다음 뜻이다(아래 열 상세 편집 영역에서는 Primary Key, Not Null, Unique, Binary, Unsigned, Zero Fill, Auto Increment, Generated로 풀어 쓴다).

| 약자 | 뜻 |
|---|---|
| PK | Primary Key(기본 키) |
| NN | Not Null(빈 값 금지) |
| UQ | Unique(중복 금지) |
| B | Binary(바이너리 데이터) |
| UN | Unsigned(음수 없는 정수) |
| ZF | Zero Fill(자릿수만큼 앞을 0으로 채움) |
| AI | Auto Increment(자동 증가) |
| G | Generated(다른 열로 계산되는 열) |

슬라이드의 열 설계 화면은 다음과 같다.

| Column Name | Datatype | 체크 |
|---|---|---|
| `id` | INT | PK, NN, AI |
| `title` | VARCHAR(45) | |
| `writer` | VARCHAR(45) | |
| `contents` | VARCHAR(255) | |
| `regdate` | DATETIME | |
| `hit` | INT | |

Apply를 누르면 나오는 확인 창(슬라이드의 Workbench 화면)에 나온 SQL은 다음과 같다.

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
> 열 설계 화면(`id`에 AI 체크, `hit`는 INT)과 확인 창의 SQL이 서로 맞지 않는다. 설계 화면대로 만드는 것이 맞다.
> - 슬라이드는 "AI를 체크하라"고 하지만 확인 창의 SQL에는 `AUTO_INCREMENT`가 없다. AI를 체크하면 `` `id` INT NOT NULL AUTO_INCREMENT``가 된다. 이것이 없으면 `id`를 빼고 INSERT할 때 오류가 난다.
> - 확인 창의 SQL은 조회수 `hit`가 `VARCHAR(45)`(문자열)로 되어 있다. 2주차 DAO는 `rs.getInt(6)`, DTO는 `int hit`로 다루므로 **`INT`** 로 만드는 것이 맞다(MySQL은 `'0'` 같은 숫자 문자열을 `getInt`로 읽어 주기는 한다).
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

테이블 우클릭 → Send to SQL Editor → **Insert Statement**를 고르면 INSERT 문의 틀을 만들어 준다. 값을 채워 실행(쿼리 탭 툴바의 번개 아이콘)한다. `id`는 AI이므로 빼도 된다. 슬라이드에서 채운 값은 다음과 같다.

```sql
INSERT INTO `mydb`.`board` (`title`, `writer`, `contents`, `regdate`, `hit`)
VALUES ('test 2', 'kim', 'test contents2', NOW(), 0);

SELECT * FROM board;      -- 들어갔는지 확인
```

> 💡 **참고:** 슬라이드 화면은 문자열을 `"test 2"`처럼 큰따옴표로 감쌌다. MySQL은 기본 설정에서 큰따옴표 문자열도 받아 주지만, 표준 SQL의 문자열은 작은따옴표(`'test 2'`)이고 큰따옴표는 식별자용이다(MySQL도 `ANSI_QUOTES` 모드에서는 큰따옴표를 식별자로 본다). 작은따옴표로 쓰는 습관을 들인다.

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

Maven Repository에서 MySQL Connector/J를 검색해 의존성을 `build.gradle`에 추가한다. 검색 결과 화면에는 "**JDBC Type 4 driver for MySQL**"(순수 자바로 DB 프로토콜을 직접 구현한 드라이버), 라이선스 GPL 2.0, 버전 목록(8.0.26 · 2021년 7월, 8.0.25 · 2021년 5월 …)이 나온다. 버전을 고르면 빌드 도구별로 복사할 줄을 보여 주는데, Gradle 탭의 내용은 다음과 같다.

```groovy
// https://mvnrepository.com/artifact/mysql/mysql-connector-java
implementation group: 'mysql', name: 'mysql-connector-java', version: '8.0.26'
```

추가한 뒤에는 IntelliJ에서 **Gradle 새로고침(Load Gradle Changes)** 을 해야 실제로 내려받는다. `build.gradle`을 고치면 편집기 오른쪽 위에 코끼리 모양 새로고침 아이콘이 뜬다. 수업 프로젝트의 `dependencies`는 다음과 같다.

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

슬라이드의 실행 화면(IntelliJ에서 Gradle로 `Main`을 실행)은 다음과 같다. §6에서 넣은 더미 데이터 한 행이 `id | title | writer | contents | regdate` 순서로 출력된다.

```text
> Task :org.example.Main.main()
1 | test 2 | kim | test contents2 | 2026-09-07T10:39:49
-------------------------------------
```

첫 줄 `> Task :org.example.Main.main()`은 프로그램이 아니라 Gradle이 출력한 것이다(Build and run using이 Gradle일 때).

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

---

## 종합 연습문제

### 문제 1. JDBC 기본 흐름과 드라이버 로드

> ① JDBC 프로그램이 DB에 접속해 조회하고 종료하기까지의 6단계를 순서대로 쓰고, 자원을 닫는 순서를 쓰라.
> ② 다음 O / X 문항을 판단하라.
> 1. JDBC 4.0 이후에는 `Class.forName()`을 생략해도 드라이버가 자동으로 등록된다.
> 2. `Class.forName()`을 생략한 경우에도 `catch (ClassNotFoundException e)` 블록은 그대로 두어야 한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

① **JDBC 6단계**: 드라이버 로드 → `Connection` 연결 → `Statement`(`PreparedStatement`) 생성 → SQL 실행 → `ResultSet`으로 결과 수신 → 닫기. 닫는 순서는 연 순서의 **역순**(`ResultSet` → `Statement` → `Connection`)이다. (상세 코드와 `try-with-resources` 실행 추적은 [2-1 JDBC 프로그래밍](../week02-jdbc-mvc/2-1-jdbc-programming.md#종합-연습문제) 참고)

② **1: O / 2: X**

| # | 답 | 근거 |
|:-:|:-:|---|
| 1 | O | JDBC 4.0(Java 6)부터 드라이버 jar 안의 서비스 설정 파일(`META-INF/services/java.sql.Driver`)을 `ServiceLoader`가 읽어 자동 등록한다. |
| 2 | X | `try` 블록에서 던질 일이 없는 checked 예외(`ClassNotFoundException`)를 `catch`하면 컴파일 오류가 난다. `Class.forName()`을 지우면 해당 `catch`도 함께 지운다. |

</details>

---

[🏠 1주차 학습 가이드](README.md) · 다음 주차: [2주차 JDBC 프로그래밍과 MVC 모델 ▶](../week02-jdbc-mvc/README.md)
