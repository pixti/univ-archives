# Week 01: DB 프로그래밍 기초 (DBMS · MySQL · 개발 환경 · JDBC)

[🏠 융합프로젝트](../README.md) · **1주차 학습 가이드** · 📑 [1-1](1-1-db-programming-basics.md) · [💻 예제 코드](code/README.md)

다음: [1-1. DB 프로그래밍 기초 (DBMS · MySQL · 개발 환경 · JDBC) ▶](1-1-db-programming-basics.md)

융합프로젝트(GA1011) 1주차 정리이다. MySQL과 IntelliJ · Gradle 개발 환경을 준비하고, JDBC로 자바 프로그램과 MySQL을 연동해 본다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드 오류 |
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명과 질문 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 1-1 | [DB 프로그래밍 기초](1-1-db-programming-basics.md) | DBMS의 위치(그림), MySQL 역사 · 장점 · 설치 화면별 설정(Server · Connector/J, 포트 3306, root 비밀번호, 서비스 MySQL80), Workbench로 `mydb` · `board` 테이블 만들기(열 옵션 PK · NN · AI 등, ⚠ AI 누락, `hit` 자료형), IntelliJ · Java 17, Gradle 프로젝트 생성과 구조, 빌드 도구 Gradle과 의존성 관리, JDBC API · DriverManager · 드라이버 구조, 접속 URL, 연동 테스트 실행 결과와 자주 나는 오류 |

## 핵심 정리

- **DBMS와 MySQL**
  - DBMS는 데이터베이스의 데이터를 쉽게 조작하게 해 주는 소프트웨어이다.
  - 수업은 **MySQL**(오픈 소스, 2009년부터 오라클 소유)을 쓴다.
- **MySQL 설치**
  - 설치의 핵심은 **Server**와 **Connector/J**(자바용 JDBC 드라이버)이다.
  - 기본 포트는 **3306**이다.
- **빌드 도구 Gradle**
  - **Gradle** 같은 빌드 도구는 의존성(라이브러리)과 버전을 관리해 준다.
  - `build.gradle`에 `implementation("com.mysql:mysql-connector-j:8.4.0")`를 넣고 Gradle을 새로고침하면 드라이버를 받는다.
- ★ **JDBC**
  - **JDBC**는 자바 표준 DB 접속 API이다.
  - 프로그래머는 DB 종류와 관계없이 같은 인터페이스(`Connection` · `Statement` · `ResultSet`)를 쓴다.
  - 실제 동작은 DB 제조사가 만든 **드라이버**가 한다.
  - `DriverManager`가 접속 URL(`jdbc:mysql://localhost/mydb`)을 보고 드라이버를 고른다.
- **JDBC 프로그램 흐름**
  - 드라이버 로드 → 연결 → Statement 생성 → SQL 실행 → 결과 수신 → 닫기(역순)이다(자세히는 2주차).
- **비밀번호 관리**
  - 비밀번호는 코드에 적은 채로 저장소에 올리지 않는다.

## 예제 코드 ([`code/`](code/README.md))

| 파일 | 차시 | 내용 |
|---|---|---|
| [JdbcSelectExample.java](code/README.md#jdbc로-board-테이블-조회하기) | 1-1 | `DriverManager`로 `mydb`에 접속해 `BOARD` 전체 조회. `finally`에서 역순으로 닫기(⚠ 원본의 null 검사 수정) |

## ▶ 실행 방법

MySQL에 `mydb` 데이터베이스와 `board` 테이블(→ [1-1 §6](1-1-db-programming-basics.md#6-테이블-생성))을 만들고, `JdbcSelectExample.java`의 `"your_password"`를 자기 root 비밀번호로 바꾼 뒤 실행한다. MySQL 드라이버 jar를 클래스패스에 넣어야 한다(Windows는 경로 구분자 `;`).

```bash
java -Dstdout.encoding=UTF-8 -cp mysql-connector-j-8.4.0.jar code/JdbcSelectExample.java
```

IntelliJ에서는 Gradle 프로젝트의 `src/main/java`에 파일을 넣고(`build.gradle`에 Connector/J 의존성 추가) 실행하면 된다.

> ⚠ **비밀번호를 바꾼 파일은 커밋하지 않는다.** 실행이 끝나면 `"your_password"`로 되돌린다.

---

[🏠 융합프로젝트](../README.md) · **1주차 학습 가이드** · 📑 [1-1](1-1-db-programming-basics.md) · [💻 예제 코드](code/README.md)

다음: [1-1. DB 프로그래밍 기초 (DBMS · MySQL · 개발 환경 · JDBC) ▶](1-1-db-programming-basics.md)
