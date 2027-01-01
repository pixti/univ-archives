# 3-1. SQL 기초 — 단일 테이블 검색 (`SELECT`)

[🏠 데이터베이스](../README.md) · [◀ 3-0. 오라클 환경 & 마당 스키마](3-0-oracle-setup-and-madang-schema.md) · [다음: 3-2. 다중 테이블 검색과 조인 ▶](3-2-sql-multi-table-join.md)

---

> **학습 범위**: `3장-1 SQL 기초 (단일테이블검색).pptx` (74 slides), `[2026-1] 데이터베이스 GA1006 _ 3강` 강의 노트 (1~42p)

---

## 1. SQL 개요 및 기능별 분류

### 1.1 SQL의 정의와 4대 특징

![SQL로 자료를 찾는 과정과 SQL 표준의 발전](images/3-1-sql-search-process-and-history.svg)

**SQL(Structured Query Language)** 은 1970년대 IBM의 System R 프로젝트(`SEQUEL`)에서 출발해 ANSI/ISO 국제 표준(SQL-86 → **SQL-92(SQL2)** → SQL:1999~)으로 자리 잡은 관계형 데이터베이스 표준 언어다.

1. **비절차적(선언적) 언어**: C나 Java처럼 "어떻게(How) 반복문을 돌며 찾을지"를 기술하지 않고, **"무엇을(What) 원하는지"** 만 선언하면 DBMS 쿼리 옵티마이저가 최적의 실행 절차를 결정한다.
2. **입출력 폐쇄성(Closure)**: SQL의 **입력값도 테이블, 결과값도 테이블**이다. 따라서 한 질의의 결과를 다른 질의의 입력(서브쿼리, 뷰)으로 중첩할 수 있다.
3. **대소문자 규칙 ★**:
   - SQL 키워드(`SELECT`, `FROM`), 테이블명, 컬럼명(스키마 메타데이터)은 **대소문자를 구별하지 않는다**.
   - 반면 테이블 내부에 저장된 **데이터 값(문자열 리터럴, 예: `'SALESMAN'` vs `'salesman'`)은 오라클에서 대소문자를 엄격히 구별한다!**
4. **자유 형식과 종결자**: 여러 줄에 걸쳐 가독성 좋게 작성할 수 있으며, 문장 끝은 세미콜론(`;`)으로 종료한다.

### 1.2 SQL 기능별 분류 (DDL · DML · DCL · TCL)

![DDL과 DML이 다루는 대상 (그림 3-9)](images/3-1-ddl-dml-on-table.svg)

![SQL의 기능별 분류 및 입출력 폐쇄성](images/3-1-sql-sublanguages.svg)

| 분류 | 영문 명칭 | 역할 | 대표 명령어 |
|---|---|---|---|
| **DDL** | Data Definition Language (데이터 정의어) | DB 스키마 및 객체(테이블 · 뷰 · 인덱스) 구조 정의 | `CREATE`, `ALTER`, `DROP`, `TRUNCATE` |
| **DML ★** | Data Manipulation Language (데이터 조작어) | 테이블 내 실제 데이터(행) 검색 · 삽입 · 수정 · 삭제 | **`SELECT` (3주차 핵심)**, `INSERT`, `UPDATE`, `DELETE` |
| **DCL** | Data Control Language (데이터 제어어) | 사용자 접근 권한 부여 및 회수, 보안 통제 | `GRANT`, `REVOKE` |
| **TCL** | Transaction Control Language (트랜잭션 제어어) | DML 변경 사항의 영구 반영 및 취소 | `COMMIT`, `ROLLBACK`, `SAVEPOINT` |

---

## 2. `SELECT` 문 기본 구조와 논리적 실행 순서 ★

SQL 문법에서 가장 중요한 개념은 **사람이 코드를 작성하는 순서(Syntax Order)** 와 **DBMS가 내부적으로 처리하는 논리적 실행 순서(Logical Execution Order)** 가 다르다는 점이다.

![SELECT 문 작성 순서 vs 논리적 실행 순서 & 관계대수 매핑](images/3-1-select-execution-order.svg)

### 2.1 작성 순서 vs 논리적 실행 순서 대조표
```sql
SELECT   [ALL | DISTINCT] 컬럼리스트          -- ⑤ 출력 열 선택 (Π 프로젝션) · 별칭 정의
FROM     테이블명                              -- ① 대상 테이블 로드 (+ JOIN 가상 테이블 결합)
WHERE    행_선택_조건                          -- ② 튜플 단위 필터링 (σ 셀렉션)
GROUP BY 그룹_기준_컬럼리스트                  -- ③ 지정 속성 기준 그룹핑
HAVING   그룹_선택_조건                        -- ④ 그룹 단위 필터링 (집계함수 사용 가능)
ORDER BY 정렬_기준_컬럼 [ASC | DESC];          -- ⑥ 최종 결과 정렬 (SELECT 별칭 사용 가능!)
```

> ⚠ **주의 — 실행 순서가 만들어내는 3대 필수 규칙**:
> 1. `SELECT`는 **⑤번**에 실행되므로, `SELECT` 절에서 붙인 컬럼 별칭(`AS`)은 ② `WHERE` · ③ `GROUP BY` · ④ `HAVING`에서 **참조할 수 없고**, 오직 ⑥ **`ORDER BY`에서만 사용 가능**하다.
> 2. `WHERE`는 **②번(그룹핑 이전)** 에 실행되므로 **집계함수(`SUM`, `COUNT`, `AVG` 등)를 절대 쓸 수 없다**. 집계 조건은 반드시 ④ `HAVING`에 작성해야 한다.
> 3. `WHERE` 절은 생략 가능하며, 생략 시 테이블의 **모든 행(튜플)** 이 선택된다.

### 2.2 자연어 질의 → SQL 3단계 작성 절차

![SELECT 문과 관계대수: 담당업무가 'SALESMAN'인 사원의 이름과 연봉](images/3-1-select-salesman.svg)

질의를 SQL로 바꿀 때는 실행 흐름에 맞춰 아래 3단계로 접근하면 실수가 사라진다.
- **예시**: *"담당업무가 `'SALESMAN'`인 사원의 이름과 연봉을 보이시오."*
  - **관계대수 동치식**: $\Pi_{\text{ename, sal}}\big(\sigma_{\text{job='SALESMAN'}}(\text{emp})\big)$
  - **STEP 1 (`FROM`)**: 어떤 테이블을 검색해야 하는가? → `FROM emp`
  - **STEP 2 (`SELECT`)**: 요구되는 정보는 어떤 컬럼인가? → `SELECT ename, sal`
  - **STEP 3 (`WHERE`)**: 어떤 조건의 행만 추출할 것인가? → `WHERE job = 'SALESMAN';`

```sql
SELECT ename, sal
FROM   emp
WHERE  job = 'SALESMAN';
```
- **검산 결과 (4행)**: `('MARTIN', 1250)`, `('ALLEN', 1600)`, `('TURNER', 1500)`, `('WARD', 1250)`.

- **그림 3-10 (`Customer` 추적 예시)**: *"김연아 고객의 전화번호를 찾으시오."*
  ```sql
  SELECT phone
  FROM   Customer
  WHERE  name = '김연아';
  ```
  - ① `FROM Customer`(5행 로드) → ② `WHERE name='김연아'`(2번 김연아 1행 추출) → ③ `SELECT phone`(`000-6000-0001` 1행 1열 테이블 반환).

---

## 3. 기본 검색: 컬럼 선택, `*`, `DISTINCT`, 별칭(`AS`)

### 질의 3-1: 모든 도서의 이름과 가격을 검색하시오.
```sql
SELECT bookname, price
FROM   Book;

-- 변형: 모든 도서의 가격과 이름을 검색하시오 (SELECT 절에 적은 순서대로 열이 출력됨)
SELECT price, bookname
FROM   Book;
```
- **결과 (10행)**: `('축구의 역사', 7000)`, `('축구 아는 여자', 13000)`, ..., `('Olympic Champions', 13000)`.
- `SELECT` 절에 열을 나열한 순서 그대로 결과 테이블의 열 순서가 결정된다.

### 질의 3-2: 모든 도서의 도서번호, 도서이름, 출판사, 가격을 검색하시오.
```sql
-- 명시적 나열 (실무 권장: 스키마 변경 시 안전하고 불필요한 컬럼 전송 방지)
SELECT bookid, bookname, publisher, price
FROM   Book;

-- 와일드카드 * (모든 컬럼 선택 — 집합 관점에서 위 쿼리와 동일한 결과 테이블)
SELECT *
FROM   Book;
```

### 질의 3-3: 도서 테이블에 있는 모든 출판사를 검색하시오 (`ALL` vs `DISTINCT`) ★
출력 컬럼 리스트에 **기본키(PK)가 포함되지 않으면 중복된 행이 나타날 수 있다.** SQL은 기본값이 `ALL`(중복 허용)이며, 관계대수 프로젝션($\Pi$)처럼 중복을 제거하려면 반드시 **`DISTINCT`** 키워드를 명시해야 한다.

```sql
-- 기본값 ALL (중복 포함 10행 반환)
SELECT publisher
FROM   Book;

-- DISTINCT (중복 제거 6행 반환)
SELECT DISTINCT publisher
FROM   Book;
```

| 구분 | 반환 행 수 | 결과 (`Book.publisher`) |
|---|---:|---|
| `SELECT publisher` (`ALL`) | **10행** | 굿스포츠(3회), 나무수(1회), 대한미디어(2회), 이상미디어(2회), 삼성당(1회), Pearson(1회) |
| `SELECT DISTINCT publisher` | **6행** | `Pearson`, `굿스포츠`, `나무수`, `대한미디어`, `삼성당`, `이상미디어` |

> 💡 **참고 (컬럼 별칭 `AS`)**: 결과 열의 제목을 바꾸고 싶을 때 `컬럼명 AS 별칭`을 사용한다. `AS` 키워드는 생략 가능하며(공백으로 구분), 별칭에 공백이나 특수문자·대소문자 보존이 필요하면 큰따옴표(`"총 매출액"`)로 감싼다.

---

## 4. 조건 검색 (`WHERE` 절) ★

`WHERE` 절은 테이블에서 조건이 **`TRUE`** 로 평가되는 행만 수평 추출(셀렉션 $\sigma$)한다.

![WHERE 절 조건 연산자 · LIKE 와일드카드 · 인덱스 성능 비교](images/3-1-where-operators-like.svg)

### 4.1 비교 연산자 (`=`, `<>`, `!=`, `<`, `<=`, `>`, `>=`)
- **리터럴 표기 규칙**: 숫자는 따옴표 없이(`20000`), 문자와 날짜는 **작은따옴표**(`'SALESMAN'`, `'2021-07-01'`)로 감싼다.
- **부등호 표기**: ANSI 표준은 `<>`이며, Oracle에서는 `!=`, `^=`도 동일하게 동작한다.

#### 질의 3-4: 가격이 20,000원 미만인 도서를 검색하시오.
```sql
SELECT *
FROM   Book
WHERE  price < 20000;
```
- **검산 결과 (7행)**: `1` 축구의 역사(7000), `2` 축구 아는 여자(13000), `5` 피겨 교본(8000), `6` 역도 단계별 기술(6000), `8` 야구를 부탁해(13000), `9` 올림픽 이야기(7500), `10` Olympic Champions(13000). *(20,000원인 7번 '야구의 추억'은 미만이므로 제외!)*

### 4.2 범위 연산자 (`BETWEEN A AND B`, `NOT BETWEEN`)
`BETWEEN A AND B`는 **양 끝 경계값(`A`, `B`)을 모두 포함**하는 폐구간(`[A, B]`)이다. 반드시 작은 값을 앞에(`A <= B`) 써야 한다.

#### 질의 3-5: 가격이 10,000원 이상 20,000원 이하인 도서 / 아닌 도서를 검색하시오.
```sql
-- [이상 · 이하] 아래 두 쿼리는 100% 동치 (검산 결과: 4행 — bookid 2, 7, 8, 10)
SELECT * FROM Book WHERE price BETWEEN 10000 AND 20000;
SELECT * FROM Book WHERE price >= 10000 AND price <= 20000;

-- [부정: 드모르간 법칙으로 AND가 OR로 변환!] (검산 결과: 6행 — bookid 1, 3, 4, 5, 6, 9)
SELECT * FROM Book WHERE price NOT BETWEEN 10000 AND 20000;
SELECT * FROM Book WHERE price < 10000 OR price > 20000;
```

### 4.3 집합 연산자 (`IN`, `NOT IN`) 및 드모르간 법칙
#### 질의 3-6 & 3-11: 출판사가 `'굿스포츠'` 혹은 `'대한미디어'`인 도서 / 아닌 도서를 검색하시오.
```sql
-- [IN] ⇔ OR 조건의 축약 (검산 결과: 5행 — bookid 1, 3, 4, 5, 6)
SELECT * FROM Book WHERE publisher IN ('굿스포츠', '대한미디어');
SELECT * FROM Book WHERE publisher = '굿스포츠' OR publisher = '대한미디어';

-- [NOT IN] ⇔ 드모르간 법칙으로 OR가 AND로 변환! (검산 결과: 5행 — bookid 2, 7, 8, 9, 10)
SELECT * FROM Book WHERE publisher NOT IN ('굿스포츠', '대한미디어');
SELECT * FROM Book WHERE publisher <> '굿스포츠' AND publisher <> '대한미디어';
```

> ❌ **최빈 구문 실수**: `WHERE publisher = '굿스포츠' OR '대한미디어';` (불가! `OR` 뒤에도 반드시 컬럼명과 비교 연산자를 완전히 적어야 한다.)
> ✅ **올바른 작성**: `WHERE publisher = '굿스포츠' OR publisher = '대한미디어';`

### 4.4 패턴 매칭 (`LIKE`, `NOT LIKE`, `ESCAPE`) 및 인덱스 성능 ★
문자열 컬럼의 **부분 일치**를 검색할 때 `LIKE`와 와일드카드(`%`, `_`)를 사용한다.
- **`%`**: **0개 이상**의 임의 문자열(빈 문자열 포함, 길이 제한 없음).
- **`_`**: **반드시 정확히 1개**의 임의 문자(자릿수 고정).
- 와일드카드 문자가 전혀 없으면(`bookname LIKE '축구의 역사'`) `=` 비교와 동일하게 완전 일치만 찾는다.

| 패턴 예시 | 일치하는 문자열 (✅) | 불일치하는 문자열 (❌) | 이유 |
|---|---|---|---|
| `LIKE '_ook'` | `book`, `look` | `good`, `books`, `ook` | 정확히 4글자 + 뒤 3글자가 `ook` |
| `LIKE '9_7_5'` | `98765`, `91715`, `9a7b5` | `975`, `98754` | 정확히 5글자, 1·3·5번째 고정 |
| `LIKE '%k'` | `book`, `milk`, `ok`, `k` | `books` | `k` 앞 0글자(`k`) 포함, 끝이 `k` |
| `LIKE 'b%k'` | `book`, `bblack`, `bk` | `kbkbk`, `bbooks` | `b`로 시작하고 `k`로 끝남 |
| `LIKE '_구%'` | `축구의 역사`, `야구의 추억` | `구기 종목` | 왼쪽 **두 번째** 위치가 `'구'` |

#### 질의 3-7 ~ 3-10 및 부정 패턴 예제
```sql
-- 질의 3-7: '축구의 역사'를 출간한 출판사 (1행: '축구의 역사', '굿스포츠')
SELECT bookname, publisher FROM Book WHERE bookname LIKE '축구의 역사';

-- 질의 3-8: 도서이름에 '축구'가 포함된 도서와 출판사 (3행: 축구의 역사, 축구 아는 여자, 축구의 이해)
SELECT bookname, publisher FROM Book WHERE bookname LIKE '%축구%';

-- 질의 3-9: 도서이름의 왼쪽 두 번째 위치에 '구'가 있는 도서 (5행: bookid 1, 2, 3, 7, 8)
SELECT * FROM Book WHERE bookname LIKE '_구%';

-- 질의 3-10: 축구에 관한 도서 중 가격이 20,000원 이상인 도서 (1행: 3, '축구의 이해', '대한미디어', 22000)
SELECT * FROM Book WHERE bookname LIKE '%축구%' AND price >= 20000;

-- 부정 패턴: '김', '이', '박'으로 시작하지 않는 고객 (2행: 장미란, 추신수)
SELECT * FROM Customer
WHERE  name NOT LIKE '김%'
  AND  name NOT LIKE '이%'
  AND  name NOT LIKE '박%';
```

#### `ESCAPE` 문자: 리터럴 `'%'` 또는 `'_'` 자체를 검색하기
SQL에서는 와일드카드 기호인 `_`나 `%`가 실제로 포함된 문자열(예: 할인율 `'30%'`, 코드 `'DB_01'`)을 찾을 때 사용자가 임의의 한 문자를 `ESCAPE` 문자로 지정한다(오라클은 대소문자 구분).
```sql
-- 문자 '_'가 포함된 도서의 출판사 검색 (ESCAPE 문자 'N' 바로 뒤의 '_'는 일반 문자로 해석)
SELECT publisher FROM Book WHERE bookname LIKE '%N_%' ESCAPE 'N';

-- 문자 '%'가 포함된 도서의 출판사 검색
SELECT publisher FROM Book WHERE bookname LIKE '%N%%' ESCAPE 'N';

-- ★ ESCAPE 문자로 지정한 'N' 자체를 검색하려면 두 번 연속('NN') 작성한다!
SELECT publisher FROM Book WHERE bookname LIKE '%NN%' ESCAPE 'N';
```

#### ★ 와일드카드 사용 시 주의점 & 인덱스(Index) 성능 비교
**인덱스(Index)** 는 책의 목차·색인처럼 정렬된 검색 자료구조(B-Tree 등)다.
1. **와일드카드 남용 금지**: 완전 일치는 `LIKE` 대신 `=`를 쓴다(`=`는 인덱스로 즉시 점프하여 가장 빠름).
2. **앞부분 와일드카드(`%`) 지양**:
   - `WHERE name LIKE 'Kim%'`: 앞부분이 고정되어 **인덱스 범위 스캔(Range Scan) 가능** → 상대적으로 빠름.
   - `WHERE name LIKE '%Kim'` 또는 `'%Kim%'`: 앞부분을 알 수 없어 **인덱스 사용 불가 → 전체 테이블 스캔(Full Table Scan)** → 대용량 테이블에서 매우 느림!
3. **와일드카드 위치 주의**: `WHERE name LIKE '%lee%'`는 의도한 `'lee'`, `'lee minho'`뿐 아니라 `'kylee'`, `'sleeper'`까지 모두 매칭된다.

### 4.5 복합 조건 (`AND`, `OR`, `NOT`)과 연산자 우선순위
- 우선순위: **`( )` (괄호) > `NOT` > `AND` > `OR`**
- 복잡한 조건에서는 우선순위 혼동을 막고 가독성을 높이기 위해 **괄호 `( )`를 적극 사용**하는 것이 좋다.
  ```sql
  SELECT ename, hiredate, sal
  FROM   emp
  WHERE  (hiredate >= '1981-09-01') AND (sal > 1500);
  ```

---

## 5. `NULL`의 이해, SQL 3치 논리 및 `NVL` / `COALESCE` ★

![NULL의 이해 · SQL 3치 논리 · NVL / COALESCE 치환](images/3-1-null-3valued-logic.svg)

### 5.1 `NULL`의 개념과 오라클 특수 규칙
- **`NULL`** 은 숫자 `0`도 아니고 공백 문자 `' '`(스페이스바)도 아닌 **"아직 지정되지 않은(알 수 없는) 값"** 이다. (예: 상담교수 미배정, 전화번호 미입력 `박세리`.)
- ⚠ **오라클 특수 규칙**: 오라클은 길이가 0인 빈 문자열 `''`을 **`NULL`과 동일하게 취급**한다. 따라서 오라클에서 `WHERE job = ''`은 항상 0건을 반환한다.

### 5.2 SQL 3치 논리(Three-Valued Logic)와 `NOT IN (..., NULL)` 함정 ★
`NULL`은 크기를 갖지 않으므로 일반 비교 연산자(`=`, `<>`, `!=`, `<`, `>`)로 비교하면 참(`TRUE`)도 거짓(`FALSE`)도 아닌 **`UNKNOWN`** 을 반환한다. `WHERE` 절은 오직 **`TRUE`** 인 행만 출력하고 `FALSE`와 `UNKNOWN`은 모두 탈락시킨다.

- **핵심 진리표 요약**:
  - `TRUE AND UNKNOWN` = **`UNKNOWN`** / `FALSE AND UNKNOWN` = `FALSE`
  - `TRUE OR UNKNOWN` = **`TRUE`** / `FALSE OR UNKNOWN` = `UNKNOWN`
  - `NOT UNKNOWN` = **`UNKNOWN`** (부정해도 `TRUE`가 되지 않는다!)
- ★ **최빈 출제 함정 — `NOT IN` 목록에 `NULL`이 섞이면 무조건 0건!**
  - `x NOT IN ('A', NULL)`은 드모르간 법칙으로 `(x <> 'A') AND (x <> NULL)`로 풀린다.
  - 이때 `x <> NULL`이 항상 `UNKNOWN`이므로, `x`가 `'B'`라 하더라도 `TRUE AND UNKNOWN = UNKNOWN`이 되어 **모든 행이 탈락(0건)** 한다!
  - 반면 `x IN ('A', NULL)`은 `(x = 'A') OR (x = NULL)`이므로 `x='A'`일 때 `TRUE OR UNKNOWN = TRUE`가 되어 정상 조회된다.

### 5.3 `NULL` 잘못된 사용 vs 올바른 사용 & `NVL` / `COALESCE`
| 구분 | ❌ 잘못된 사용 (함정) | ✅ 올바른 사용 (Oracle / ANSI 표준) |
|---|---|---|
| `NULL` 검사 | `WHERE job = NULL` / `job != NULL` | `WHERE job IS NULL` / `job IS NOT NULL` |
| 빈 문자열 (Oracle) | `WHERE job = ''` | `WHERE job IS NULL` |
| `NULL` 포함 컬럼 부정 비교 | `WHERE job != 'MANAGER'` (`job=NULL`인 `SCOTT` 누락!) | `WHERE NVL(job, 'NONE') != 'MANAGER'` (ANSI: `COALESCE`) |
| `NULL` 포함 컬럼 `NOT IN` | `WHERE job NOT IN ('MANAGER', 'ANALYST')` (`SCOTT` 누락!) | `WHERE NVL(job, 'NONE') NOT IN ('MANAGER', 'ANALYST')` |
| `NULL` 포함 산술 연산 | `sal + comm` (`comm=NULL`이면 결과도 `NULL`!) | `sal + NVL(comm, 0)` (ANSI: `sal + COALESCE(comm, 0)`) |

#### `NVL` · `NVL2` · `COALESCE` 비교 및 실전 예제 (`emp_null_demo` 검산)
- **`NVL(컬럼, expr)`** *(Oracle 전용)*: 컬럼이 `NULL`이면 `expr`로 대체.
- **`NVL2(컬럼, expr1, expr2)`** *(Oracle 전용)*: `NULL`이 아니면 `expr1`, `NULL`이면 `expr2`로 대체.
- **`COALESCE(e1, e2, ...)`** *(ANSI 표준 — Oracle · MySQL · PostgreSQL · SQLite 모두 지원)*: 인자 중 `NULL`이 아닌 첫 번째 값을 반환.

```sql
-- [실습 데이터: JONES(MANAGER, comm=NULL), SCOTT(NULL, NULL), FORD(ANALYST, NULL), WARD(SALESMAN, 500)]

-- 1. job이 NULL인 사원 검색 (1행: 7788 SCOTT)
SELECT * FROM emp WHERE job IS NULL;

-- 2. MANAGER가 아닌 사원 (SCOTT까지 포함하려면 반드시 NVL/COALESCE 치환!)
-- ❌ WHERE job != 'MANAGER' → FORD, WARD (2행, SCOTT 누락!)
-- ✅ 아래 쿼리 → SCOTT, FORD, WARD (3행!)
SELECT * FROM emp WHERE NVL(job, 'NONE') != 'MANAGER';

-- 3. 산술 연산에서 NULL 전파 방지 (WARD 외 3명의 TOTAL_SAL은 NULL, TOTAL_SAL2는 정상 급여!)
SELECT empno, ename, sal, comm,
       sal + comm           AS TOTAL_SAL,
       sal + NVL(comm, 0)   AS TOTAL_SAL2
FROM   emp;
```

> 💡 **참고 (`comm IS NOT NULL` vs `comm > 0` 차이 — 슬라이드 50)**:
> `emp` 테이블에서 `TURNER`는 `comm = 0`이고 `KING`/`JAMES`는 `comm = NULL`이다.
> - `WHERE comm IS NOT NULL`: `TURNER(0)` 포함 (`NULL`만 제외).
> - `WHERE comm > 0`: `NULL`은 비교 대상에서 자동 제외되고 `0`도 제외되어 실제로 보너스를 받는 `WARD(500)` 등만 조회된다.

---

## 6. 결과 정렬 (`ORDER BY`)

관계 모델에서 테이블의 행 순서는 원래 무순서(집합)이지만, 최종 출력 결과를 특정 기준으로 정렬하고 싶을 때 `SELECT` 문의 **맨 마지막(⑥번 실행)** 에 `ORDER BY` 절을 둔다.

- **`ASC`** (기본값, 생략 가능): 오름차순(작은 값 → 큰 값, 사전순).
- **`DESC`**: 내림차순(큰 값 → 작은 값).
- **다중 정렬**: 쉼표(`,`)로 나열하면 1차 기준이 같은 행들에 대해 2차 기준으로 세부 정렬한다.
- 💡 **DBMS별 `NULL` 정렬 위치 차이**:
  - **Oracle**: `NULL`을 **가장 큰 값**으로 취급 → `ASC`에서는 **맨 뒤**, `DESC`에서는 **맨 앞**에 나온다. (명시적 제어: `ORDER BY phone ASC NULLS FIRST` / `NULLS LAST`)
  - **MySQL / SQLite**: `NULL`을 가장 작은 값으로 취급 → `ASC`에서 맨 앞.

```sql
-- 질의 3-12: 도서를 이름순으로 검색하시오 (오름차순: 영문/한글 정렬 순서는 DB 로케일에 따름)
SELECT * FROM Book ORDER BY bookname;

-- 질의 3-13: 도서를 가격순으로 검색하고, 가격이 같으면 이름순으로 검색하시오
SELECT * FROM Book ORDER BY price, bookname;

-- 질의 3-14: 도서를 가격의 내림차순으로 검색하고, 가격이 같다면 출판사의 오름차순으로 검색하시오
SELECT * FROM Book ORDER BY price DESC, publisher ASC;
```

---

## 7. 집계 함수(Aggregate Function)와 산술 연산

집계 함수는 여러 행의 값을 하나로 요약(축약)하여 **단일 스칼라 값**을 반환한다.

| 집계 함수 | 의미 | `NULL` 처리 규칙 ★ |
|---|---|---|
| `SUM([ALL\|DISTINCT] col)` | 합계 (수치형) | `NULL` 제외 후 합산 |
| `AVG([ALL\|DISTINCT] col)` | 평균 (수치형) | **`NULL` 행을 분모에서도 제외!** ⚠ |
| `MIN(col)` / `MAX(col)` | 최솟값 / 최댓값 (수치·문자·날짜) | `NULL` 제외 후 비교 |
| **`COUNT(*)`** | **전체 행의 개수** | **`NULL` 포함 모든 행 카운트** ✅ |
| **`COUNT(col)`** | **`col` 값이 존재하는 행의 개수** | **`col`이 `NULL`인 행 제외!** ⚠ |
| `COUNT(DISTINCT col)` | 중복 제거 후 `NULL` 아닌 값의 개수 | `NULL` 제외 + 중복 제거 |

### 질의 3-15 ~ 3-18 (마당서점 검산 결과)
```sql
-- 질의 3-15: 고객이 주문한 도서의 총 판매액을 구하시오 (결과: 118000)
SELECT SUM(saleprice) AS 총매출 FROM Orders;

-- 질의 3-16: 2번 김연아 고객이 주문한 도서의 총 판매액을 구하시오 (결과: 15000)
SELECT SUM(saleprice) AS 총매출 FROM Orders WHERE custid = 2;

-- 질의 3-17: 도서의 총 판매액, 평균값, 최저가, 최고가를 구하시오
-- 검산 결과: Total=118000, Average=11800, Minimum=6000, Maximum=21000
SELECT SUM(saleprice) AS Total,
       AVG(saleprice) AS Average,
       MIN(saleprice) AS Minimum,
       MAX(saleprice) AS Maximum
FROM   Orders;

-- 질의 3-18: 마당서점의 도서 판매 건수를 구하시오 (결과: 10)
SELECT COUNT(*) FROM Orders;
```

### ⚠ 집계함수 `NULL` 제외 함정 2가지 (시험 단골!)
1. **`COUNT(*)` vs `COUNT(phone)` (`Customer` 5명 중 박세리 `phone = NULL`)**:
   ```sql
   SELECT COUNT(*), COUNT(phone) FROM Customer;
   -- 검산 결과: COUNT(*) = 5, COUNT(phone) = 4
   ```
2. **`AVG(comm)` vs `AVG(NVL(comm, 0))` (`emp` 14명 중 4명만 `comm` 존재: `1400, 300, 0, 500`)**:
   - `SELECT AVG(comm) FROM emp;` → `2200 / 4 =` **`550`** (보너스가 `NULL`이 아닌 4명의 평균!)
   - `SELECT AVG(NVL(comm, 0)) FROM emp;` → `2200 / 14 ≈` **`157.14`** (전 사원 14명의 평균!)
   - 따라서 "전 사원의 평균 보너스"를 구할 때는 반드시 `NVL(comm, 0)` 또는 `COALESCE(comm, 0)`로 치환해야 한다.

### 숫자 컬럼 산술 연산
```sql
-- 담당업무가 'ANALYST'인 사원들의 이름, 급여, 10% 인상된 급여 조회
SELECT ename, sal, sal * 1.1 AS raised_sal
FROM   emp
WHERE  job = 'ANALYST';
```

---

## 8. 그룹화 (`GROUP BY`)와 그룹 조건 (`HAVING`) ★

![GROUP BY 그룹핑 · HAVING 필터링 단계별 파이프라인](images/3-1-groupby-having-pipeline.svg)

### 8.1 `GROUP BY`와 `HAVING`의 실행 흐름

![SELECT 문의 6단계 실행 추적](images/3-1-select-six-steps.svg)

`GROUP BY`는 같은 속성 값을 가진 행들을 하나의 버킷(그룹)으로 묶어 그룹별 집계 결과를 산출한다.

#### 질의 3-19: 고객별로 주문한 도서의 총 수량과 총 판매액을 구하시오.

![GROUP BY 절의 수행 (그림 3-12)](images/3-1-group-by-execution.svg)

```sql
SELECT   custid,
         COUNT(*)       AS 도서수량,
         SUM(saleprice) AS 총액
FROM     Orders
GROUP BY custid
ORDER BY custid;
```
| `custid` | `도서수량` | `총액` |
|---:|---:|---:|
| 1 | 3 | 39,000 |
| 2 | 2 | 15,000 |
| 3 | 3 | 31,000 |
| 4 | 2 | 33,000 |

#### 질의 3-20: 가격이 8,000원 이상인 도서를 구매한 고객에 대하여 고객별 주문 도서의 총 수량을 구하시오. (단, 두 권 이상 구매한 고객만)
```sql
SELECT   custid, COUNT(*) AS 도서수량
FROM     Orders
WHERE    saleprice >= 8000       -- ② 먼저 8,000원 미만 3건(orderid 1, 4, 9) 제거 → 7행
GROUP BY custid                  -- ③ 남은 7행을 custid별 4개 그룹으로 묶음 (1:2건, 2:1건, 3:2건, 4:2건)
HAVING   COUNT(*) >= 2           -- ④ 2권 미만인 custid=2 그룹 탈락 → 3개 그룹 유지
ORDER BY custid;                 -- ⑥ 고객번호 오름차순 정렬
```
- **검산 결과 (3행)**: `(1, 2)`, `(3, 2)`, `(4, 2)`.

### 8.2 `GROUP BY` 핵심 제약과 `WHERE` vs `HAVING` 완벽 비교 ★
1. **`SELECT` 절 컬럼 제약 (릴레이션 원자성 원칙)**:
   - `GROUP BY`를 사용하면 각 그룹이 최종 결과의 **1행**으로 축약된다.
   - 따라서 `SELECT` 절에는 오직 **(a) `GROUP BY`에 명시된 기준 컬럼** 또는 **(b) 집계함수**만 올 수 있다.
   - ❌ `SELECT custid, bookid, SUM(saleprice) FROM Orders GROUP BY custid;` → `custid=1` 그룹에 `bookid`가 `{1, 2, 3}` 3개나 있어 한 셀에 표현 불가 → **`ORA-00979: GROUP BY 표현식이 아닙니다` 오류 발생!**
2. **`WHERE` vs `HAVING` 비교**:

| 비교 항목 | `WHERE` 절 | `HAVING` 절 |
|---|---|---|
| **실행 시점** | ② `GROUP BY` **이전** | ④ `GROUP BY` **이후** |
| **필터링 단위** | 개별 **행(튜플)** | 집계된 **그룹(Group)** |
| **집계함수 사용** | **불가 ❌** (`WHERE COUNT(*) >= 2` 오류) | **가능 ✅** (`HAVING COUNT(*) >= 2`) |
| **성능 원칙** | 일반 행 조건(`saleprice >= 8000`)은 반드시 `WHERE`에 작성하여 그룹핑 전 데이터 크기를 줄이는 것이 압도적으로 유리하다! | 그룹 집계 결과에 대한 조건만 작성 |

---

## 9. 실전 SQL 작성 연습문제 (자가 점검)

모든 문제는 `setup/(환경) demo_madang.sql` 데이터로 실행 결과가 검산되었다. 먼저 직접 SQL을 작성한 뒤 정답을 펼쳐 확인하라.

<details>
<summary><strong>문제 1.</strong> 출판사가 '굿스포츠'가 아니면서 가격이 10,000원 이상 20,000원 이하인 도서의 이름, 출판사, 가격을 가격 내림차순·도서이름 오름차순으로 검색하시오.</summary>

```sql
SELECT   bookname, publisher, price
FROM     Book
WHERE    publisher <> '굿스포츠'
  AND    price BETWEEN 10000 AND 20000
ORDER BY price DESC, bookname ASC;
```
- **검산 결과 (4행)**:
  1. `('야구의 추억', '이상미디어', 20000)`
  2. `('Olympic Champions', 'Pearson', 13000)`
  3. `('야구를 부탁해', '이상미디어', 13000)`
  4. `('축구 아는 여자', '나무수', 13000)`
</details>

<details>
<summary><strong>문제 2.</strong> 전화번호가 등록되지 않은 고객의 이름과 주소를 검색하시오. (왜 <code>phone = NULL</code>을 쓰면 안 되는지도 설명하시오.)</summary>

```sql
SELECT name, address
FROM   Customer
WHERE  phone IS NULL;
```
- **검산 결과 (1행)**: `('박세리', '대한민국 대전')`.
- **이유**: `NULL`은 미정의 값이므로 `=` 비교 시 `UNKNOWN`이 반환되어 0건이 나온다. 반드시 `IS NULL` 연산자를 써야 한다.
</details>

<details>
<summary><strong>문제 3.</strong> <code>Book</code> 테이블에서 2권 이상 출간한 출판사별로 출판사명, 출간 도서 수, 평균 정가(소수 첫째 자리 반올림)를 구하고, 평균 정가가 높은 순으로 정렬하시오.</summary>

```sql
SELECT   publisher,
         COUNT(*)            AS 도서수,
         ROUND(AVG(price),1) AS 평균정가
FROM     Book
GROUP BY publisher
HAVING   COUNT(*) >= 2
ORDER BY 평균정가 DESC;  -- SELECT 별칭은 ORDER BY에서만 사용 가능!
```
- **검산 결과 (3행)**:
  1. `('대한미디어', 2, 28500.0)`
  2. `('이상미디어', 2, 16500.0)`
  3. `('굿스포츠', 3, 7000.0)`
</details>

<details>
<summary><strong>문제 4.</strong> 다음 SQL 문에서 발생하는 오류 2가지를 찾아 올바르게 고치시오.<br><code>SELECT custid, bookid, SUM(saleprice) AS total FROM Orders WHERE SUM(saleprice) &gt;= 20000 GROUP BY custid;</code></summary>

- **오류 ① (`SELECT` 절 `bookid`)**: `GROUP BY custid`로 그룹핑했는데 비집계 컬럼 `bookid`를 출력하려 해 원자성 위반(`ORA-00979`)이 발생한다.
- **오류 ② (`WHERE SUM(saleprice) >= 20000`)**: 집계함수는 행 필터링 단계인 `WHERE`에 쓸 수 없고, 그룹 필터링 단계인 `HAVING`에 써야 한다. (참고로 `HAVING total >= 20000`도 `SELECT`가 `HAVING`보다 뒤에 실행되므로 불가!)
- **올바른 수정 (4행 중 1, 3, 4번 고객 3행 반환)**:
```sql
SELECT   custid, SUM(saleprice) AS total
FROM     Orders
GROUP BY custid
HAVING   SUM(saleprice) >= 20000
ORDER BY total DESC;
```
</details>

<details>
<summary><strong>문제 5.</strong> <code>WHERE job NOT IN ('MANAGER', NULL)</code>을 실행했을 때 <code>job = 'CLERK'</code>인 사원이 결과에 나오지 않는 이유를 3치 논리로 설명하시오.</summary>

- `job NOT IN ('MANAGER', NULL)`은 드모르간 법칙에 의해 `(job <> 'MANAGER') AND (job <> NULL)`로 변환된다.
- `job = 'CLERK'`일 때 앞 조건은 `TRUE`지만, 뒤 조건 `'CLERK' <> NULL`은 **`UNKNOWN`** 이다.
- 3치 논리에서 `TRUE AND UNKNOWN = UNKNOWN`이며, `WHERE` 절은 `TRUE`인 행만 통과시키므로 결과는 **항상 0건**이 된다.
</details>

<details>
<summary><strong>문제 6.</strong> 도서명에 리터럴 문자 <code>'_'</code>가 포함된 도서를 검색하는 SQL을 작성하고, <code>LIKE '%_%'</code>와 무엇이 다른지 설명하시오.</summary>

```sql
-- 리터럴 '_' 자체를 포함하는 도서 검색
SELECT *
FROM   Book
WHERE  bookname LIKE '%\_%' ESCAPE '\';
-- (교안 예시처럼 ESCAPE 'N'을 지정해 '%N_%'로 작성해도 동일)
```
- `LIKE '%_%'`에서 `_`는 와일드카드(임의의 1글자)로 해석되므로 **길이가 1글자 이상인 모든 도서명**이 검색된다. 문자 `_` 자체를 찾으려면 반드시 `ESCAPE` 절을 지정해야 한다.
</details>

---

[🏠 데이터베이스](../README.md) · [◀ 3-0. 오라클 환경 & 마당 스키마](3-0-oracle-setup-and-madang-schema.md) · [다음: 3-2. 다중 테이블 검색과 조인 ▶](3-2-sql-multi-table-join.md)
