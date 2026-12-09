# Week 05: SQL 매퍼 MyBatis

[🏠 융합프로젝트](../README.md) · **5주차 학습 가이드** · 📑 [5-1](5-1-mybatis.md)

[◀ 4-1. 트랜잭션 관리와 DB 설계 기초](../week04-db-design/4-1-transaction-and-db-design.md) · 다음: [5-1. SQL 매퍼 MyBatis ▶](5-1-mybatis.md)

융합프로젝트(GA1011) 5주차 정리이다. 2\~3주차에 순수 JDBC로 하던 DB 작업을 SQL 매퍼 프레임워크 **MyBatis**로 바꾼다. XML 설정과 매퍼, `SqlSessionFactory` · `SqlSession`, 트랜잭션 제어, Mapper 인터페이스와 어노테이션, 동적 SQL(`@SelectProvider`)을 다룬다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드 오류 |
| ★ | 시험 · 프로젝트에 꼭 필요한 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 5-1 | [SQL 매퍼 MyBatis](5-1-mybatis.md) | 영속성 프레임워크(자바 프레임워크 6종), SQL 매퍼의 아이디어, JDBC와 MyBatis 비교 표, 의존성, `mybatis-config.xml`(typeAliases · environments · mappers, 요소 순서), resultType vs resultMap, select 속성, SqlSessionFactory · SqlSession, insert와 commit, `commit(force)`, Mapper 인터페이스, `@Results` vs `@ConstructorArgs`, `@SelectKey` · `@ResultMap` · `@Param`, `@SelectProvider`와 SQL 빌더(Provider 메소드의 `@Param`) |

## 핵심 정리

- **MyBatis란**
  - MyBatis는 **SQL은 직접 쓰고 매핑은 프레임워크가** 하는 SQL 매퍼이다.
  - 쿼리를 식별자(`namespace.id`)와 함께 한 곳에 모아 여러 코드에서 가져다 쓴다.
  - 내부적으로는 JDBC를 쓴다.
- **세션 객체 흐름**
  - `SqlSessionFactoryBuilder` → `SqlSessionFactory`(애플리케이션에 하나, static 블록으로 생성) → `SqlSession`(작업마다 열고 반드시 닫는다)
- **설정 XML**
  - 설정 XML은 **요소 순서**(typeAliases → environments → mappers)가 정해져 있다.
  - URL의 `&`는 `&amp;`로 써야 한다.
- **resultType과 resultMap**
  - 컬럼 이름 = 프로퍼티 이름이면 `resultType`(자동 매핑), 다르면 `resultMap`(직접 매핑)
  - 둘 중 하나만 쓴다.
- **커밋**
  - `openSession()`은 autoCommit이 false이므로 insert · update · delete 뒤에 **`session.commit()`** 해야 반영된다.
  - `commit()`은 변경이 감지됐을 때만 실행되고, `commit(true)`는 강제로 실행한다.
- **Mapper 인터페이스**
  - Mapper 인터페이스(`@Select`, `@Results` …)는 XML 문자열 ID보다 타입 안전하다.
  - `@Results`는 세터 기반, `@ConstructorArgs`는 생성자 기반 매핑이다.
- **동적 쿼리**
  - 조건에 따라 WHERE가 바뀌는 검색은 `@SelectProvider` + SQL 빌더로 만든다.
  - 파라미터가 여러 개이면 Provider 메소드에도 `@Param`을 붙여야 한다(없으면 `Parameter 'arg0' not found` 오류).
  - 팀 프로젝트의 프로젝트 검색 동적 쿼리는 **반드시 MyBatis**로 작성해야 한다.

## 예제 코드

이번 주는 별도의 예제 코드 폴더가 없다. 슬라이드의 코드는 노트 안의 코드 블록으로 정리했다. 실행하려면 MySQL의 `board` 테이블과 MyBatis 3.5.19, MySQL Connector/J가 필요하다. 노트의 SQL 빌더 출력과 설정 XML 오류 확인은 MyBatis 3.5.19 jar로 DB 없이 실행한 결과이다.

---

[🏠 융합프로젝트](../README.md) · **5주차 학습 가이드** · 📑 [5-1](5-1-mybatis.md)

[◀ 4-1. 트랜잭션 관리와 DB 설계 기초](../week04-db-design/4-1-transaction-and-db-design.md) · 다음: [5-1. SQL 매퍼 MyBatis ▶](5-1-mybatis.md)
