# 데이터베이스 (GA1006)

[🏠 컴퓨터공학](../README.md)

2026학년도 1학기 데이터베이스(GA1006, 김선명 교수) 정리본이다. 0\~12주차 교안과 강의 필기, 과제 2\~4를 통합하였다. 교안의 그림과 보충 도식을 SVG 244장으로 그려 본문의 해당 설명 옆에 두었다.

> **교재**: 『오라클로 배우는 데이터베이스 개론과 실습 2판』 (박우창 · 남송휘 · 이현룡, 한빛아카데미)

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 문법과 개념, 감점 요소 |
| ★ | 시험 출제 예상, 핵심 개념 |
| ⚡ | 문제를 빠르게 푸는 방법 |
| 💡 **참고** | 보충 설명, 다른 과목과의 연계 |
| ❌ / ✅ | 잘못된 예 / 올바른 예 |

## 주차별 정리

| 주차 | 주제 | 주요 내용 | 교재 | 시험 범위 |
|---|---|---|:-:|:-:|
| 0 | [강의 소개](week00-overview/README.md) | 강의 운영, 평가 기준, 한 학기 일정, 과목 전체 지도 | — | — |
| 1 | [데이터베이스 시스템](week01-database-systems/README.md) | [1-1 데이터베이스와 파일 시스템](week01-database-systems/1-1-database-and-file-system.md), [1-2 DBMS 구조와 데이터 독립성](week01-database-systems/1-2-dbms-architecture-and-independence.md)(3단계 구조, 데이터 모델) | 1장 | 중간 |
| 2 | [관계 데이터 모델](week02-relational-model/README.md) | [2-1 릴레이션 · 키 · 무결성](week02-relational-model/2-1-relational-model-and-integrity.md), [2-2 관계대수와 질의 처리](week02-relational-model/2-2-relational-algebra.md)(셀렉션, 프로젝션, 조인, 디비전, 질의 트리) | 2장 | 중간 |
| 3 | [SQL 기초와 조인](week03-sql-basics-join/README.md) | [3-0 오라클 환경과 마당서점](week03-sql-basics-join/3-0-oracle-setup-and-madang-schema.md), [3-1 단일 테이블 검색](week03-sql-basics-join/3-1-sql-single-table-select.md)(`WHERE`, `NULL`, `GROUP BY`, `HAVING`), [3-2 조인](week03-sql-basics-join/3-2-sql-multi-table-join.md)(동등, 자체, 외부, 3테이블) | 3장 | 중간 |
| 4 | [서브쿼리와 집합 연산](week04-sql-subquery/README.md) | 비상관 · 상관 서브쿼리, `IN` · `ANY` · `ALL` · `EXISTS`, 스칼라 서브쿼리, 인라인 뷰, `UNION` · `MINUS` · `INTERSECT` | 3장 | 중간 |
| 5 | [데이터 조작어 (DML)](week05-dml/README.md) | `INSERT` · `UPDATE` · `DELETE`, 서브쿼리를 이용한 변경, `COMMIT` · `ROLLBACK` | 3장 | 중간 |
| 6 | [데이터 정의어 (DDL)](week06-ddl/README.md) | PDB와 테이블스페이스, `CREATE` · `ALTER` · `DROP` · `TRUNCATE`, 자료형, 제약조건, `ON DELETE` | 3장 | 중간 |
| 9-1 | [SQL 고급](week09-1-sql-functions/README.md) | [내장 함수와 `ROWNUM`](week09-1-sql-functions/9-1-1-builtin-functions-and-rownum.md), [뷰와 인덱스](week09-1-sql-functions/9-1-2-views-and-indexes.md)(`WITH CHECK OPTION`, B-tree, 선택도) | 4장 | 기말 |
| 9-2 | [데이터베이스 프로그래밍](week09-2-db-programming/README.md) | [PL/SQL과 프로시저](week09-2-db-programming/9-2-1-plsql-basics-and-procedure.md), [제어문 · 커서 · 예외](week09-2-db-programming/9-2-2-control-cursor-exception.md), [함수와 트리거](week09-2-db-programming/9-2-3-function-and-trigger.md) | 5장 | 기말 |
| 10 | [데이터 모델링 1](week10-data-modeling-1/README.md) | [모델링 과정](week10-data-modeling-1/10-1-data-modeling-process.md), [ER 모델과 표기법](week10-data-modeling-1/10-2-er-model.md)(카디널리티, 약한 개체, IE 표기), [모델링 사례](week10-data-modeling-1/10-3-er-modeling-cases.md) | 6장 | 기말 |
| 11 | [데이터 모델링 2](week11-data-modeling-2/README.md) | ER 모델을 릴레이션으로 옮기는 7단계, 외래키의 위치, `CREATE TABLE` 구현 | 6장 | 기말 |
| 12 | [정규화](week12-normalization/README.md) | [이상 현상과 함수 종속성](week12-normalization/12-1-anomaly-and-functional-dependency.md), [1NF \~ 5NF](week12-normalization/12-2-normal-forms.md), [정규화 연습](week12-normalization/12-3-normalization-practice.md) | 7장 | 기말 |

> 💡 **주차 구성**: 번호는 강의 파일의 번호를 따른다. 7\~8주차는 중간고사 기간이어서 교안이 없다. 시험 범위는 [강의 일정](week00-overview/README.md)을 기준으로 나누었다.

## 과제

| 과제 | 내용 | 코드 |
|---|---|---|
| [과제 2: SQL 작성](assignments/hw2-sql/README.md) | 마당서점 연습문제(집계, 서브쿼리, 외부 조인, 데이터 변경) | [hw2.sql](assignments/hw2-sql/hw2.sql) |
| [과제 3: 테이블 생성](assignments/hw3-table/README.md) | PDB와 테이블스페이스, 학과 · 교수 · 학생 · 상담 테이블 | [hw3.sql](assignments/hw3-table/hw3.sql) |
| [과제 4: 프로시저와 트리거](assignments/hw4-procedure-trigger/README.md) | PL/SQL 프로시저, 트리거 | [hw4.sql](assignments/hw4-procedure-trigger/hw4.sql) |

---

## SQL을 작성할 때 찾아볼 곳

| 하려는 일 | 사용할 구문 | 정리 |
|---|---|---|
| 조건에 맞는 행 찾기 | `WHERE`, `BETWEEN`, `IN`, `LIKE`, `IS NULL` | [3-1](week03-sql-basics-join/3-1-sql-single-table-select.md) |
| "\~별" 합계 · 평균 · 개수 | `GROUP BY`, 집계 함수, `HAVING` | [3-1](week03-sql-basics-join/3-1-sql-single-table-select.md) |
| 여러 테이블의 열을 함께 출력 | `JOIN … ON` (테이블 n개 → 조인 조건 n − 1개) | [3-2](week03-sql-basics-join/3-2-sql-multi-table-join.md) |
| 짝이 없는 행도 출력 | `LEFT OUTER JOIN` | [3-2](week03-sql-basics-join/3-2-sql-multi-table-join.md) |
| "가장 \~한", "평균보다 \~한" | 단일행 서브쿼리 | [4주차](week04-sql-subquery/README.md) |
| "자기 그룹의 평균보다 \~한" | 상관 서브쿼리 | [4주차](week04-sql-subquery/README.md) |
| "\~하지 않은" | `NOT EXISTS`, `NOT IN`(⚠ `NULL`), `MINUS` | [4주차](week04-sql-subquery/README.md) |
| 상위 n개 | 인라인 뷰에서 정렬한 뒤 `ROWNUM` | [9-1-1](week09-1-sql-functions/9-1-1-builtin-functions-and-rownum.md) |
| 행 추가 · 수정 · 삭제 | `INSERT`, `UPDATE`, `DELETE` | [5주차](week05-dml/README.md) |
| 테이블과 제약조건 만들기 | `CREATE TABLE`, `CONSTRAINT`, `ALTER TABLE` | [6주차](week06-ddl/README.md) |
| 여러 문장을 묶어 저장 | `CREATE PROCEDURE`, `CREATE FUNCTION` | [9-2](week09-2-db-programming/README.md) |
| 데이터 변경 시 자동 실행 | `CREATE TRIGGER` | [9-2-3](week09-2-db-programming/9-2-3-function-and-trigger.md) |

## 한눈에 보기

```mermaid
flowchart TD
    A["기본 개념<br/>1주차: DBMS, 3단계 구조"] --> B["관계 모델<br/>2주차: 키, 무결성, 관계대수"]
    B --> C["SQL 검색<br/>3 ~ 4주차: SELECT, 조인, 서브쿼리"]
    C --> D["SQL 변경과 정의<br/>5 ~ 6주차: DML, DDL"]
    D --> E["SQL 고급과 프로그래밍<br/>9주차: 뷰, 인덱스, PL/SQL"]
    B --> F["설계<br/>10 ~ 11주차: ER 모델, 릴레이션 사상"]
    F --> G["설계 검증<br/>12주차: 정규화"]
    G -.-> D
```

## 다른 과목과의 연계

| 이 과목 | 연계 과목 |
|---|---|
| 인덱스와 B-tree ([9-1-2](week09-1-sql-functions/9-1-2-views-and-indexes.md)) | [자료구조](../data-structures/README.md): 균형 탐색 트리, B/B+ 트리 |
| SQL과 트랜잭션 ([3](week03-sql-basics-join/README.md) \~ [5주차](week05-dml/README.md)) | [융합프로젝트](../convergence-project/README.md): JDBC, DBCP, MyBatis |
| 저장 구조와 버퍼 ([1-2](week01-database-systems/1-2-dbms-architecture-and-independence.md)) | [운영체제](../operating-systems/README.md): 메모리, 디스크, 파일 시스템 |

---

## 실습 안내

1. [3-0](week03-sql-basics-join/3-0-oracle-setup-and-madang-schema.md)을 따라 Oracle 21c XE와 계정을 준비한다.
2. [demo_madang.sql](<week03-sql-basics-join/setup/(환경) demo_madang.sql>)을 실행하여 `Book`, `Customer`, `Orders` 테이블을 만든다. 이 파일의 인코딩은 CP949이다. 한글이 깨지면 SQL Developer의 인코딩을 `MS949`로 바꾼 뒤 연다.
3. 주차별 코드를 `F5`(스크립트 실행)로 실행한다.

| 코드 | 내용 |
|---|---|
| [plsql-examples.sql](week09-2-db-programming/code/plsql-examples.sql) | 프로시저, 커서, 예외, 함수, 트리거 예제 |
| [schemas.sql](week11-data-modeling-2/code/schemas.sql) | ER 모델을 옮긴 테이블 |
| [normalization.sql](week12-normalization/code/normalization.sql) | 이상 현상, 함수 종속 검사, 무손실 분해 확인 |

> ⚠ **검증 범위**: 과제 2 · 3과 정규화의 표준 SQL은 SQLite에서 실행하여 결과를 확인하였다. Oracle 전용 구문과 PL/SQL(9-2주차, 과제 4)은 실행하지 않고 문법만 검토하였다.

---

[🏠 컴퓨터공학](../README.md)
