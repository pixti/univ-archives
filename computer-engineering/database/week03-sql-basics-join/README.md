# 3주차: SQL 기초와 조인 (SQL Basics & Multi-Table Join)

[🏠 데이터베이스](../README.md) · [◀ 2주차: 관계 데이터 모델](../week02-relational-model/README.md) · [4주차: SQL 고급과 서브쿼리 ▶](../week04-sql-subquery/README.md)

---

> **핵심 요약**: 3주차는 관계 데이터 모델(2주차)의 이론을 실제 **Oracle 21c XE** 환경에서 **SQL(Structured Query Language)** 로 구현하는 실전 진입 단계다. 오라클 DB 아키텍처와 **마당서점(`Book` · `Customer` · `Orders`)** 실습 환경을 구축한 뒤, 단일 테이블 검색(`SELECT · WHERE · ORDER BY · 집계함수 · GROUP BY · HAVING`)과 다중 테이블 검색(`INNER · NATURAL · NON-EQUI · SELF · OUTER · 3테이블 JOIN`)을 논리적 실행 순서와 3치 논리 관점에서 완전히 정복한다.

### 학습 목표
1. Oracle DB의 **멀티테넌트(CDB/PDB)** 와 **테이블스페이스–데이터파일** 저장 구조를 이해하고, SQL\*Plus · SQL Developer로 `c##madang` 계정을 생성해 `demo_madang.sql` 실습 환경을 구축할 수 있다.
2. `SELECT` 문의 **작성 순서**와 DBMS 내부 **논리적 실행 순서(`FROM → WHERE → GROUP BY → HAVING → SELECT → ORDER BY`)** 를 구분하고, 이를 관계대수($\Pi, \sigma, \bowtie$)와 1:1로 연결할 수 있다.
3. `WHERE` 조건 술어(`BETWEEN`, `IN`, `LIKE` 와일드카드 및 `ESCAPE`, `IS NULL`)와 **SQL 3치 논리(`TRUE`/`FALSE`/`UNKNOWN`)** 를 이해하여 `NOT IN (..., NULL)` · `NVL`/`COALESCE` · 인덱스 성능 함정을 피할 수 있다.
4. 집계함수(`SUM · AVG · MIN · MAX · COUNT(*) vs COUNT(col)`)의 `NULL` 처리 규칙과 `GROUP BY` / `HAVING` 파이프라인을 정확히 작성할 수 있다.
5. 카티션 프로덕트에서 출발하여 **동등 · 자연 · 비동등 · 자체(Self) · 외부(Left/Right/Full/Excluding) 조인** 및 **3개 이상 테이블 조인**을 ANSI SQL2 표준과 Oracle 전용 `(+)` 구문으로 자유롭게 작성할 수 있다.

---

## 목차 (문서 구성)

| 파일 | 주제 | 주요 내용 | 원본 교안 |
|---|---|---|---|
| **[3-0. 오라클 DB 개요 및 마당서점 실습 환경](3-0-oracle-setup-and-madang-schema.md)** | 환경 · 스키마 | Oracle 12c+ CDB/PDB 아키텍처, 테이블스페이스/데이터파일, 사용자·권한·롤(`GRANT`/`REVOKE`), 21c XE·SQL Developer 설치, 마당서점 스키마 & `demo_madang.sql` 전체 데이터 | `(환경) SQL-1~3`, `demo_madang.sql` |
| **[3-1. SQL 기초 — 단일 테이블 검색](3-1-sql-single-table-select.md)** | `SELECT` · 집계 · 그룹 | SQL 분류(DDL/DML/DCL/TCL), 작성 vs 실행 순서 ★, `DISTINCT`, `WHERE` 6대 술어, `LIKE`/`ESCAPE` 및 인덱스 성능, `NULL` 3치 논리·`NVL`, `ORDER BY`, 집계함수 5종, `GROUP BY`·`HAVING`, 실전 연습문제 | `3장-1` (74p), 3강 노트 (1~42p) |
| **[3-2. SQL 기초 — 다중 테이블 검색과 조인](3-2-sql-multi-table-join.md)** | 조인 6종 · 3테이블 · 최적화 | 카티션 프로덕트→동등조인→셀렉션→프로젝션 4단계, Old vs ANSI SQL2, 동등·자연(`USING`)·비동등·자체(Self)·외부(Outer/Excluding) 조인, ANSI vs Oracle `(+)`, `ON` vs `WHERE` 함정, 3테이블 조인 & 옵티마이저 재정렬, 실전 연습문제 | `3장-2` (34p), 3강 노트 (43~65p) |

---

## 시각 자료 인덱스 (로컬 SVG 도식 18종)

교안의 핵심 그림자료와 SQL 동작 원리를 빠짐없이 로컬 SVG로 재구성했다.

| 번호 | 도식 파일 | 수록 문서 | 핵심 시각화 내용 |
|---:|---|---|---|
| 1 | [3-0-oracle-architecture.svg](images/3-0-oracle-architecture.svg) | 3-0 | Oracle 멀티테넌트(CDB/PDB), 논리·물리 저장 구조(Tablespace–Datafile), 사용자/스키마/롤 요약 |
| 2 | [3-0-madang-schema-and-data.svg](images/3-0-madang-schema-and-data.svg) | 3-0 | 마당서점 `Book`·`Customer`·`Orders` PK/FK 관계도, 전체 샘플 데이터, 미주문 고객/미판매 도서 포인트 |
| 3 | [3-0-oracle-setup-flow.svg](images/3-0-oracle-setup-flow.svg) | 3-0 | Oracle 21c XE 설치 → `c##madang` 생성 → `demo_madang.sql` 적재 → SQL Developer 접속 4단계 & CLI/GUI/JDBC 비교 |
| 4 | [3-1-sql-sublanguages.svg](images/3-1-sql-sublanguages.svg) | 3-1 | SQL 기능별 분류(DDL · DML · DCL · TCL), SQL 4대 특징(폐쇄성 · 대소문자), 릴레이션↔SQL 용어 대응 |
| 5 | [3-1-select-execution-order.svg](images/3-1-select-execution-order.svg) | 3-1 | ★ `SELECT` 작성 순서 vs 논리적 실행 순서 6단계, 관계대수 대응, `Customer` 3단계 추적, 자연어→SQL 변환 |
| 6 | [3-1-where-operators-like.svg](images/3-1-where-operators-like.svg) | 3-1 | `WHERE` 6대 술어 및 드모르간 변환, `LIKE`(`%`/`_`/`ESCAPE`) 매칭표, 패턴별 인덱스 검색 성능 비교 |
| 7 | [3-1-null-3valued-logic.svg](images/3-1-null-3valued-logic.svg) | 3-1 | SQL 3치 논리(`T`/`F`/`U`) 진리표, `NOT IN (..., NULL)` 함정, 오라클 `NULL` 오용 vs `NVL`/`COALESCE` 치환 |
| 8 | [3-1-groupby-having-pipeline.svg](images/3-1-groupby-having-pipeline.svg) | 3-1 | 질의 3-20(`WHERE → GROUP BY → HAVING → SELECT`) 단계별 버킷 추적, `GROUP BY` 원자성 규칙, `COUNT(*)` vs `COUNT(col)` |
| 9 | [3-2-cartesian-to-equi-join.svg](images/3-2-cartesian-to-equi-join.svg) | 3-2 | `Customer × Orders`(50행) → 동등 조인(10행) → 셀렉션(6행) → 프로젝션 4단계 & Old vs ANSI SQL2 구문 비교 |
| 10 | [3-2-join-types-venn-cheatsheet.svg](images/3-2-join-types-venn-cheatsheet.svg) | 3-2 | SQL 조인 7종 벤다이어그램(INNER · OUTER · EXCLUDING), `NULL` 채움 구조, Oracle `(+)` 및 `ON` vs `WHERE` 함정 |
| 11 | [3-2-non-equi-and-self-join.svg](images/3-2-non-equi-and-self-join.svg) | 3-2 | 비동등 조인(`Salesreps JOIN Offices ON quota > target`) & 자체 조인(`Emps`/`Mgrs` 가상 복제 및 누락 비교) |
| 12 | [3-2-three-table-join-and-optimizer.svg](images/3-2-three-table-join-and-optimizer.svg) | 3-2 | 3테이블 조인 2대 패턴(허브형 `Customer-Orders-Book` · 체인형 `Orders-Customers-Salesreps`) & 옵티마이저 조인 순서 재정렬 |
| 13 | [3-1-ddl-dml-on-table.svg](images/3-1-ddl-dml-on-table.svg) | 3-1 | DDL과 DML이 다루는 대상 (그림 3-9) |
| 14 | [3-1-sql-search-process-and-history.svg](images/3-1-sql-search-process-and-history.svg) | 3-1 | SQL로 자료를 찾는 과정과 SQL 표준의 발전 |
| 15 | [3-1-select-salesman.svg](images/3-1-select-salesman.svg) | 3-1 | SELECT 문과 관계대수: 담당업무가 'SALESMAN'인 사원의 이름과 연봉 |
| 16 | [3-1-group-by-execution.svg](images/3-1-group-by-execution.svg) | 3-1 | GROUP BY 절의 수행 (그림 3-12) |
| 17 | [3-1-select-six-steps.svg](images/3-1-select-six-steps.svg) | 3-1 | SELECT 문의 6단계 실행 추적 |
| 18 | [3-2-three-table-row-links.svg](images/3-2-three-table-row-links.svg) | 3-2 | 세 테이블의 행이 이어지는 모습 |

---

## 마당서점(`Madang`) 스키마 한눈에 보기

3주차~6주차의 모든 SQL 실습은 마당서점 3개 핵심 테이블(+ 보조 `Imported_Book`)을 기반으로 진행된다.

| 테이블 | 스키마 (밑줄 = PK, 기울임 = FK) | 행 수 | SQL 실습 핵심 체크포인트 |
|---|---|---:|---|
| **`Book`** | `Book(`<u>`bookid`</u>`, bookname, publisher, price)` | 10 | 출판사 6곳(`DISTINCT`), 미판매 도서 2권(`4` 골프 바이블, `9` 올림픽 이야기) |
| **`Customer`** | `Customer(`<u>`custid`</u>`, name, address, phone)` | 5 | `5`번 **박세리**: `phone = NULL`, 주문 0건 (`IS NULL` · `COUNT(phone)` · `LEFT JOIN` 단골) |
| **`Orders`** | `Orders(`<u>`orderid`</u>`, ` *`custid`* `, ` *`bookid`* `, saleprice, orderdate)` | 10 | `Customer`와 `Book`을 잇는 교차 테이블, 할인 판매(`saleprice < price` 5건), 총매출 `118,000`원 |
| **`Imported_Book`** | `Imported_Book(bookid, bookname, publisher, price)` | 2 | 집합 연산(`UNION`) 및 `INSERT ... SELECT` 실습용 수입 도서 (`21` Zen Golf, `22` Soccer Skills) |

---

## 3주차 핵심 치트시트 (시험 · 실전 직결) ★

### 1. `SELECT` 논리적 실행 순서 (반드시 암기)
$$\text{① FROM (+JOIN)} \;\longrightarrow\; \text{② WHERE} \;\longrightarrow\; \text{③ GROUP BY} \;\longrightarrow\; \text{④ HAVING} \;\longrightarrow\; \text{⑤ SELECT} \;\longrightarrow\; \text{⑥ ORDER BY}$$
- **`SELECT` 별칭(`AS`)**: ⑤번에서 정의되므로 **`ORDER BY`(⑥)에서만 사용 가능**하며 `WHERE` · `GROUP BY` · `HAVING`에서는 사용 불가하다.
- **집계함수 금지 구역**: `WHERE`(②)는 그룹 생성 전 행 필터링 단계이므로 집계함수(`COUNT`, `SUM` 등)를 절대 쓸 수 없고 `HAVING`(④)에 써야 한다.

### 2. SQL 초보자 최빈 함정 TOP 6
| 함정 | 잘못된 작성 (❌) | 올바른 작성 (✅) |
|---|---|---|
| `NULL` 비교 | `WHERE phone = NULL` / `!= NULL` | `WHERE phone IS NULL` / `IS NOT NULL` |
| `NOT IN` + `NULL` | `WHERE col NOT IN ('A', NULL)` (항상 0건!) | `NULL` 제거 또는 `NVL(col, 'NONE') NOT IN (...)` |
| `OR` 컬럼 생략 | `WHERE publisher = '굿스포츠' OR '대한미디어'` | `WHERE publisher = '굿스포츠' OR publisher = '대한미디어'` |
| `GROUP BY` 비집계 열 | `SELECT custid, bookid, SUM(saleprice) ... GROUP BY custid` | `SELECT custid, COUNT(*), SUM(saleprice) ... GROUP BY custid` |
| `OUTER JOIN` 조건 위치 | `LEFT JOIN Orders O ON ... WHERE O.saleprice >= 10000` (INNER 변질) | `LEFT JOIN Orders O ON C.custid=O.custid AND O.saleprice >= 10000` |
| `LEFT JOIN` 건수 집계 | `COUNT(*)` (미주문 박세리도 `1`로 카운트!) | `COUNT(O.orderid)` (박세리는 `0`으로 정확히 집계!) |

---

## 타 과목 및 이후 주차 연계
- **이전 주차 복습**: `WHERE`(셀렉션 $\sigma$), `SELECT DISTINCT`(프로젝션 $\Pi$), `INNER/OUTER JOIN`($\bowtie, \text{⟕}$)의 수학적 정의는 [2-2. 관계대수와 DBMS 질의 처리](../week02-relational-model/2-2-relational-algebra.md)에서 확인할 수 있다.
- **이후 주차 직결**: 3주차의 단일/다중 테이블 `SELECT`는 [4주차: SQL 고급과 서브쿼리](../week04-sql-subquery/README.md)의 부속질의(`IN`, `EXISTS`, 스칼라/인라인 뷰) 및 집합 연산(`UNION`, `MINUS`, `INTERSECT`)으로 확장된다.
- **타 과목 실무 연계**: 작성한 SQL을 Java 애플리케이션에서 Oracle/MySQL 드라이버로 전송하고 `ResultSet`으로 매핑하는 구조는 [융합프로젝트 1-1. DB 프로그래밍 기초](../../convergence-project/week01-db-overview/1-1-db-programming-basics.md) 및 [융합프로젝트 2-1. JDBC 프로그래밍](../../convergence-project/week02-jdbc-mvc/2-1-jdbc-programming.md)을 참고한다.

## 원본 자료
- `setup/(환경) SQL-1 오라클 DB 개요.ppt` (23 slides)
- `setup/(환경) SQL-2 실습 환경 구축.pptx` (14 slides)
- `setup/(환경) SQL-3 실습 소프트웨어 설치.pdf` (29 pages)
- `setup/(환경) demo_madang.sql` (65 lines)
- `3장-1 SQL 기초 (단일테이블검색).pptx` (74 slides)
- `3장-2 SQL 기초 (다중테이블검색 - 조인).pptx` (34 slides)
- `[2026-1] 데이터베이스 GA1006 _ 3강 - SQL기초 _ 단일테이블&다중테이블검색과 조인.pdf` (65 pages, 수업 필기 포함)

---

[🏠 데이터베이스](../README.md) · [◀ 2주차: 관계 데이터 모델](../week02-relational-model/README.md) · [다음 문서: 3-0. 오라클 DB 개요 및 마당서점 실습 환경 ▶](3-0-oracle-setup-and-madang-schema.md)
