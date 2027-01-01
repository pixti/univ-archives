[🏠 데이터베이스](../README.md) · [📂 9-1주차 목차](./README.md) · [9-1-2. 뷰와 인덱스 ▶](./9-1-2-views-and-indexes.md)

---

# 9-1-1. SQL 내장 함수, NULL 처리, ROWNUM 및 부속질의 심화

## 1. SQL 내장 함수 개요

SQL 함수는 DBMS가 기본으로 제공하는 **내장 함수(Built-in Function)**와 개발자가 PL/SQL 등으로 직접 작성하는 **사용자 정의 함수(User-Defined Function, UDF)**로 구분된다.

- **동작 원리**: 컬럼 이름이나 상수 값($x$)을 입력받아 연산·가공을 거친 뒤 **단일 값($f(x)$)**을 결과로 반환한다.
- **사용 위치**: `SELECT` 절뿐만 아니라 `WHERE` 절, `ORDER BY` 절, `UPDATE ... SET` 절 등 식(expression)이 올 수 있는 대부분의 절에서 사용할 수 있다.
- **지원 기능**: 기본 산술/수학 연산, 문자열 가공, 날짜/시간 계산, 형 변환, NULL 대체, 시스템 정보 조회 등.

![SQL 내장 함수 호출 구조 및 4대 분류](./images/builtin-function-architecture.svg)

### 1.1 오라클 가상 테이블 `DUAL`

오라클 SQL은 문법상 `SELECT` 절 뒤에 반드시 `FROM` 절이 와야 한다. 특정 테이블의 데이터가 아니라 단순 상수 계산(`ABS(-78)`)이나 시스템 값(`SYSDATE`)을 조회·테스트할 때는 오라클이 기본 제공하는 1행 1열 특수 가상 테이블 **`DUAL`**을 사용한다.

```sql
SELECT ABS(-78), ROUND(4.875, 1), SYSDATE
FROM DUAL;
```

### 1.2 오라클 주요 내장 함수 분류 (표 4-1)

| 대분류 | 세부 구분 | 주요 내장 함수 |
| :--- | :--- | :--- |
| **단일행 함수** | 숫자 함수 | `ABS`, `CEIL`, `COS`, `EXP`, `FLOOR`, `LN`, `LOG`, `MOD`, `POWER`, `ROUND(number)`, `SIGN`, `TRUNC(number)` |
| | 문자 함수 (문자 반환) | `CHR`, `CONCAT`, `INITCAP`, `LOWER`, `LPAD`, `LTRIM`, `REPLACE`, `RPAD`, `RTRIM`, `SUBSTR`, `TRIM`, `UPPER` |
| | 문자 함수 (숫자 반환) | `ASCII`, `INSTR`, `LENGTH`, `LENGTHB` |
| | 날짜·시간 함수 | `ADD_MONTHS`, `LAST_DAY`, `NEXT_DAY`, `ROUND(date)`, `SYSDATE`, `SYSTIMESTAMP`, `TO_CHAR(datetime)` |
| | 변환 함수 | `ASCIISTR`, `CONVERT`, `TO_BINARY_DOUBLE`, `TO_BINARY_FLOAT`, `TO_CHAR(char/datetime/number)`, `TO_DATE`, `TO_NUMBER` |
| | 인코딩과 디코딩 | `DECODE`, `DUMP`, `VSIZE` |
| | NULL 관련 함수 | `COALESCE`, `NULLIF`, `NVL`, `NVL2` |
| **집계 함수** | 다중행 요약 | `AVG`, `COUNT`, `CUME_DIST`, `FIRST`, `LAST`, `MAX`, `MEDIAN`, `MIN`, `PERCENT_RANK`, `PERCENTILE_CONT`, `SUM` |
| **분석 함수** | 윈도우 분석 | `AVG`, `CORR`, `COUNT`, `CUME_DIST`, `DENSE_RANK`, `FIRST`, `FIRST_VALUE`, `LAST_VALUE`, `LEAD`, `MAX`, `MIN`, `RANK`, `SUM` |

---

## 2. 숫자 함수 (Numeric Functions)

### 2.1 주요 숫자 함수 요약 (표 4-2)

| 함수 | 설명 | 예시 | 결과 |
| :--- | :--- | :--- | :--- |
| `ABS(숫자)` | 숫자의 절댓값 계산 | `ABS(-4.5)` | `4.5` |
| `CEIL(숫자)` | 숫자보다 크거나 같은 최소의 정수 (**올림**) | `CEIL(4.1)` | `5` |
| `FLOOR(숫자)` | 숫자보다 작거나 같은 최대의 정수 (**내림**) | `FLOOR(4.1)` | `4` |
| `ROUND(숫자, m)` | 소수점 아래 `m`자리까지 반올림 (`m+1`자리에서 반올림, `m` 생략 시 `0`) | `ROUND(5.36, 1)` | `5.4` |
| `TRUNC(숫자, m)` | 소수점 아래 `m`자리까지 남기고 **절사(버림)** (`m` 생략 시 `0`) | `TRUNC(15.7)` | `15` |
| `MOD(a, b)` | `a`를 `b`로 나눈 **나머지** 반환 | `MOD(11, 4)` | `3` |
| `POWER(숫자, n)` | 숫자의 `n`제곱 계산 | `POWER(2, 3)` | `8` |
| `SQRT(숫자)` | 숫자의 제곱근 계산 (숫자는 0 이상) | `SQRT(9.0)` | `3` |
| `SIGN(숫자)` | 음수이면 `-1`, `0`이면 `0`, 양수이면 `1` 반환 | `SIGN(3.45)` | `1` |
| `LN(숫자)` / `LOG(n, 숫자)` | 자연로그(`LN`) / 밑이 `n`인 로그(`LOG(n, x)`) 반환 | `LN(10)` / `LOG(10, 100)` | `2.30259...` / `2` |

> ⚠ **주의 (`LOG` vs `LN` 및 `ROUND`의 음수 자릿수)**:
> - 오라클에서 `LOG(n, x)`는 **인자 2개(밑 `n`, 진수 `x`)**가 필수다(교안 표 4-2의 `LOG(10)=2.30259`는 자연로그 `LN(10)`의 표기).
> - `ROUND(숫자, m)`에서 **`m`이 음수**이면 정수부를 반올림한다.
>   - `m = -1`: 일의 자리에서 반올림하여 **십의 자리**까지 표현 (`12345 → 12350`)
>   - `m = -2`: 십의 자리에서 반올림하여 **백의 자리**까지 표현 (`12345 → 12300`)

### 2.2 숫자 함수 실습 예제 (질의 4-1 ~ 4-3)

```sql
-- [질의 4-1] -78과 +78의 절댓값을 구하시오.
SELECT ABS(-78), ABS(+78)
FROM DUAL;
-- 결과: 78 | 78

-- [질의 4-2] 4.875를 소수 첫째 자리까지 반올림한 값을 구하시오.
SELECT ROUND(4.875, 1)
FROM DUAL;
-- 결과: 4.9

-- [질의 4-3] 고객별 평균 주문 금액을 백 원 단위로 반올림한 값을 구하시오.
SELECT custid "고객번호",
       ROUND(SUM(saleprice) / COUNT(*), -2) "평균금액"
FROM Orders
GROUP BY custid;
```

**질의 4-3 실행 결과** (마당서점 `Orders` 테이블 기준):

| 고객번호 | 평균금액 | 계산 과정 |
| :---: | :---: | :--- |
| 1 | `13000` | `(6000+21000+12000)/3 = 13000` → 백 원 단위 반올림 `13000` |
| 2 | `7500` | `(8000+7000)/2 = 7500` → 백 원 단위 반올림 `7500` |
| 3 | `10300` | `(6000+12000+13000)/3 = 10333.33...` → 십의 자리(3) 버림 `10300` |
| 4 | `16500` | `(20000+13000)/2 = 16500` → 백 원 단위 반올림 `16500` |

---

## 3. 문자 함수 (Character Functions)

### 3.1 주요 문자 함수 요약 (표 4-3)

(`s`, `s1`, `s2`, `s3`는 문자열, `c`는 문자, `n`과 `k`는 정수)

| 반환형 | 함수 | 설명 | 예시 및 결과 |
| :---: | :--- | :--- | :--- |
| 문자 | `CHR(k)` | 정수 아스키코드를 문자로 변환 | `CHR(68)` → `'D'` |
| 문자 | `CONCAT(s1, s2)` | 두 문자열을 연결 (`s1 \|\| s2`와 동일) | `CONCAT('마당', '서점')` → `'마당서점'` |
| 문자 | `INITCAP(s)` | 각 단어의 첫 알파벳만 대문자로 변환 | `INITCAP('the soap')` → `'The Soap'` |
| 문자 | `LOWER(s)` | 문자열을 모두 소문자로 변환 | `LOWER('MR. SCOTT')` → `'mr. scott'` |
| 문자 | `UPPER(s)` | 문자열을 모두 대문자로 변환 | `UPPER('mr. scott')` → `'MR. SCOTT'` |
| 문자 | `LPAD(s, n, c)` | 왼쪽을 문자(열) `c`로 채워 총 길이 `n`으로 맞춤 | `LPAD('Page 1', 10, '*')` → `'****Page 1'` |
| 문자 | `RPAD(s, n, c)` | 오른쪽을 문자(열) `c`로 채워 총 길이 `n`으로 맞춤 | `RPAD('AbC', 5, '*')` → `'AbC**'` |
| 문자 | `LTRIM(s1, s2)` | 왼쪽 끝에서부터 `s2`에 포함된 문자들을 연속 제거 | `LTRIM('<==>BROWNING<==>', '<>=')` → `'BROWNING<==>'` |
| 문자 | `RTRIM(s1, s2)` | 오른쪽 끝에서부터 `s2`에 포함된 문자들을 연속 제거 | `RTRIM('<==>BROWNING<==>', '<>=')` → `'<==>BROWNING'` |
| 문자 | `TRIM([LEADING\|TRAILING\|BOTH] c FROM s)` | 양쪽(또는 지정 방향)에서 단일 문자 `c` 제거 (`c` 생략 시 공백 제거) | `TRIM('=' FROM '==>BROWNING<==')` → `'>BROWNING<'` |
| 문자 | `REPLACE(s1, s2, s3)` | `s1`에서 `s2`를 찾아 `s3`로 치환 | `REPLACE('JACK and JUE', 'J', 'BL')` → `'BLACK and BLUE'` |
| 문자 | `SUBSTR(s, n, k)` | `s`의 `n`번째 문자부터 `k`글자를 잘라 반환 (1-based) | `SUBSTR('ABCDEFG', 3, 4)` → `'CDEF'` |
| 숫자 | `ASCII(c)` | 문자의 아스키코드 정수값 반환 | `ASCII('D')` → `68` |
| 숫자 | `INSTR(s1, s2, n, k)` | `s1`의 `n`번째부터 `s2`가 `k`번째로 나타나는 위치 반환 | `INSTR('CORPORATE FLOOR', 'OR', 3, 2)` → `14` |
| 숫자 | `LENGTH(s)` | 문자열의 **글자 수**(문자 단위) 반환 | `LENGTH('CANDIDE')` → `7` |
| 숫자 | `LENGTHB(s)` | 문자열의 **바이트 수** 반환 | UTF-8 한글 1자 = 3바이트, 영문/공백 = 1바이트 |

> 💡 **참고 (`LTRIM` / `RTRIM` 동작 주의)**:  
> `LTRIM(s1, s2)`는 `s2`를 하나의 단어로 매칭하는 것이 아니라, **`s2`에 속한 개별 문자 집합**이 문자열의 맨 앞(또는 맨 뒤)에 나오면 계속 지우는 함수다. 맨 첫 글자가 `s2`에 포함되지 않으면 즉시 멈추고 원본 문자열을 그대로 반환한다(예: `LTRIM('Page 1', 'ae')` → `'P'`가 `'a'`, `'e'`에 없으므로 `'Page 1'` 그대로 반환).

### 3.2 문자 함수 실습 예제 (질의 4-4 ~ 4-6)

```sql
-- [질의 4-4] 도서 제목에 '야구'가 포함된 도서를 '농구'로 변경한 후 도서 목록을 보이시오.
-- 주의: SELECT 절의 REPLACE는 출력 결과만 치환하며 원본 테이블 데이터는 변경하지 않는다!
SELECT bookid,
       REPLACE(bookname, '야구', '농구') bookname,
       publisher,
       price
FROM Book;
-- 결과: 7번 '농구의 추억', 8번 '농구를 부탁해'로 조회됨

-- [질의 4-5] 굿스포츠에서 출판한 도서의 제목과 제목의 글자 수·바이트 수를 확인하시오.
-- (한글은 EUC-KR 2바이트, UTF-8/AL32UTF8 유니코드 환경에서는 3바이트 차지)
SELECT bookname "제목",
       LENGTH(bookname) "글자수",
       LENGTHB(bookname) "바이트수"
FROM Book
WHERE publisher = '굿스포츠';

-- [질의 4-6] 마당서점 고객 중 같은 성(姓)을 가진 사람이 몇 명인지 성별 인원수를 구하시오.
SELECT SUBSTR(name, 1, 1) "성",
       COUNT(*) "인원"
FROM Customer
GROUP BY SUBSTR(name, 1, 1);
```

**질의 4-5 실행 결과 (UTF-8 기준)** 및 **질의 4-6 실행 결과**:

| 제목 | 글자수 | 바이트수 (한글×3 + 공백×1) | | 성 | 인원 |
| :--- | :---: | :---: | :---: | :---: | :---: |
| 축구의 역사 | 6 | 16 (`5×3 + 1`) | | 박 | 2 (박지성, 박세리) |
| 피겨 교본 | 5 | 13 (`4×3 + 1`) | | 김 | 1 (김연아) |
| 역도 단계별 기술 | 8 | 22 (`7×3 + 1`) | | 장 | 1 (장미란) |
| | | | | 추 | 1 (추신수) |

---

## 4. 날짜·시간 함수 및 형 변환 함수

### 4.1 주요 날짜·시간 함수 (표 4-5)

| 함수 | 설명 | 예시 및 결과 |
| :--- | :--- | :--- |
| `TO_DATE(char, format)` | 문자형(`CHAR`/`VARCHAR2`) 데이터를 `DATE`형으로 변환 | `TO_DATE('2020-09-14', 'yyyy-mm-dd')` → `2020-09-14` |
| `TO_CHAR(date, format)` | `DATE`형 데이터를 지정 포맷의 문자열(`VARCHAR2`)로 변환 | `TO_CHAR(TO_DATE('2020-09-14','yyyy-mm-dd'), 'yyyymmdd')` → `'20200914'` |
| `ADD_MONTHS(date, n)` | 날짜에 `n`개월을 더한 `DATE` 반환 (`1`: 다음 달, `-1`: 이전 달) | `ADD_MONTHS(TO_DATE('2020-09-14','yyyy-mm-dd'), 12)` → `2021-09-14` |
| `LAST_DAY(date)` | 해당 달의 마지막 날짜를 `DATE`형으로 반환 | `LAST_DAY(TO_DATE('2020-09-14','yyyy-mm-dd'))` → `2020-09-30` |
| `NEXT_DAY(date, 요일)` | `date` 이후 가장 먼저 돌아오는 지정 요일의 날짜 반환 | `NEXT_DAY(SYSDATE, '화')` |
| `SYSDATE` | DBMS 서버의 현재 날짜·시간을 `DATE`형으로 반환 (인자 없음) | `SYSDATE` → `20/09/20` (기본 NLS 포맷) |
| `SYSTIMESTAMP` | 현재 날짜·시간 + 소수점 이하 초(초 이하 정밀도) + 서버 `TIMEZONE` 반환 | `26/04/28 14:30:12.123456 +09:00` |

> 💡 **참고**: 교안 17p 제목에 `SYSDATETIME`으로 표기된 함수는 오라클 표준 함수명 **`SYSDATE`**를 가리킨다(질의 4-9 코드와 표 4-5에서도 `SYSDATE`를 사용한다).

### 4.2 `datetime` 포맷 주요 인자 (표 4-6)

| 인자 | 설명 | 인자 | 설명 |
| :---: | :--- | :---: | :--- |
| `yyyy` | 4자리 연도 (`2026`) | `hh`, `hh12` | 12시간제 시 (`01~12`) |
| `yyy`, `yy`, `y` | 4자리 연도의 끝 3, 2, 1자리 | `hh24` | 24시간제 시 (`00~23`) |
| `mm` | 월 숫자 (`01~12`, 1월=`01`) | `mi` | 분 (`00~59`, 월 `mm`과 혼동 금지!) |
| `mon` / `month` | 월 약어(`Jan~Dec`) / 전체 이름(`January~December`) | `ss` | 초 (`00~59`) |
| `dd` / `ddd` | 1달 중 날짜(`01~31`) / 1년 중 날짜(`001~366`) | `d` | 요일 순서 (`1~7`, NLS 설정 기준 일=1 또는 월=1) |
| `dy` / `day` | 요일 약자(`월~일`) / 요일 전체(`월요일~일요일`) | | |

### 4.3 형 변환 순환 구조 (그림 4-1) 및 NULL 처리 함수

![형 변환 함수 순환 구조 및 NULL 처리 함수](./images/type-conversion-cycle.svg)

오라클에서는 **숫자형 ↔ 날짜형 직접 변환이 불가능**하며, 반드시 **문자형(`TO_CHAR` / `TO_NUMBER` / `TO_DATE`)을 경유**해야 한다.

- **NULL 전파 규칙**:
  - 산술 연산에 `NULL`이 포함되면 결과는 항상 `NULL`이다 (`1000 + NULL = NULL`).
  - 비교 연산자(`=`, `<>`)로 `NULL`을 비교하면 결과가 `UNKNOWN`(거짓 취급)이 되므로 반드시 **`IS NULL` / `IS NOT NULL`**을 사용한다.
  - 집계 함수(`SUM`, `AVG`, `COUNT(col)`)는 `NULL` 행을 제외하고 계산한다 (`COUNT(*)`만 `NULL` 행 포함).
- **NULL 처리 및 조건 분기 내장 함수**:
  - `NVL(expr1, expr2)`: `expr1`이 `NULL`이면 `expr2`, 아니면 `expr1` 반환 (예: `NVL(phone, '연락처없음')`).
  - `NVL2(expr1, expr2, expr3)`: `expr1`이 `NULL`이 아니면 `expr2`, `NULL`이면 `expr3` 반환.
  - `COALESCE(e1, e2, ..., en)`: ANSI SQL 표준. 나열된 인자 중 **최초로 `NULL`이 아닌 값**을 반환.
  - `NULLIF(expr1, expr2)`: 두 값이 같으면 `NULL`, 다르면 `expr1` 반환 (0으로 나누기 방지 `val / NULLIF(cnt, 0)` 등에 유용).
  - `DECODE(expr, v1, r1, v2, r2, ..., default)`: 오라클 전용 `switch-case`형 분기 함수 (`expr = v1`이면 `r1`, 일치 없으면 `default`).

### 4.4 날짜·형 변환 실습 예제 (질의 4-7 ~ 4-9)

```sql
-- [질의 4-7] 마당서점은 주문일로부터 10일 후 매출을 확정한다. 각 주문의 확정일자를 구하시오.
-- 오라클에서 DATE + 정수 N 은 N일(day)을 더한 날짜를 반환한다.
SELECT orderid "주문번호",
       orderdate "주문일",
       orderdate + 10 "확정"
FROM Orders;

-- [질의 4-8] 2020년 7월 7일에 주문받은 도서의 주문번호, 주문일, 고객번호, 도서번호를 보이시오.
-- 단, 주문일은 'yyyy-mm-dd 요일' 형태로 표시 (demo_madang.sql 연도에 맞춰 20210707로도 테스트 가능)
SELECT orderid "주문번호",
       TO_CHAR(orderdate, 'yyyy-mm-dd dy') "주문일",
       custid "고객번호",
       bookid "도서번호"
FROM Orders
WHERE orderdate = TO_DATE('20200707', 'yyyymmdd');

-- [질의 4-9] DBMS 서버에 설정된 현재 날짜와 시간을 확인하시오.
SELECT SYSDATE,
       TO_CHAR(SYSDATE, 'yyyy/mm/dd dy hh24:mi:ss') "SYSDATE_1"
FROM DUAL;
```

> ⚠ **자주 하는 실수**:
> 1. `TO_CHAR(SYSDATE, 'yyyy-mm-dd hh24:mm:ss')`처럼 **분(minute)** 자리에 `mm`을 쓰면 **월(month)**이 출력된다. 분은 반드시 **`mi`**를 써야 한다.
> 2. `WHERE TO_CHAR(orderdate, 'yyyymmdd') = '20200707'`처럼 좌변 컬럼을 함수로 감싸면 인덱스를 타지 못한다. 질의 4-8처럼 **우변 상수를 `TO_DATE(...)`로 변환**하는 것이 올바른 SQL 작성 습관이다.

---

## 5. `ROWNUM` 가상 컬럼과 부속질의 심화

### 5.1 `ROWNUM` 개념 (질의 4-11)

`ROWNUM`은 내장 함수는 아니지만, 오라클이 조회 결과의 각 행에 **내부적으로 1부터 순차 부여하는 가상 컬럼(Pseudo-column)**이다. 대용량 테이블에서 상위 일부 행만 확인하거나 페이징(Paging) 처리할 때 필수적으로 사용된다.

```sql
-- [질의 4-11] 고객 목록에서 고객번호, 이름, 전화번호를 앞의 두 명만 보이시오.
SELECT ROWNUM "순번", custid, name, phone
FROM Customer
WHERE ROWNUM <= 2;
```

| 순번 | CUSTID | NAME | PHONE |
| :---: | :---: | :--- | :--- |
| 1 | 1 | 박지성 | 000-5000-0001 |
| 2 | 2 | 김연아 | 000-6000-0001 |

### 5.2 ★ `ROWNUM` 생성 시점 함정과 인라인 뷰 해결책

오라클 SQL 실행 순서에서 **`WHERE` 절의 `ROWNUM` 부여가 `ORDER BY` 정렬보다 먼저** 실행된다. 이 때문에 아래 두 가지 함정에 매우 자주 빠진다.

1. **`ORDER BY`와 함께 쓸 때의 함정**: `WHERE ROWNUM <= 5 ORDER BY price`라고 쓰면, 전체를 가격순으로 정렬한 뒤 5건을 뽑는 것이 아니라 **저장 순서대로 5건을 먼저 잘라낸 다음 그 5건만 정렬**해 버린다.
   - **해결책**: `FROM` 절의 **인라인 뷰(Inline View)**에서 먼저 `ORDER BY`로 정렬한 뒤, 바깥 쿼리의 `WHERE ROWNUM <= 5`로 추출한다.
2. **`ROWNUM > 1` / `ROWNUM = 2` 함정**: `ROWNUM`은 `WHERE` 조건을 통과하여 결과 집합에 채택될 때 비로소 번호가 `1` 증가한다. 따라서 첫 번째 행에 임시로 `ROWNUM = 1`을 부여해 `WHERE ROWNUM >= 2`를 검사하면 거짓(False)이 되어 버려지고, 다음 행에도 다시 `ROWNUM = 1`이 부여되어 결국 **0건**이 반환된다.
   - **해결책**: 인라인 뷰 안에서 `ROWNUM AS rnum`으로 별칭을 확정해 둔 뒤 바깥 쿼리에서 `WHERE rnum BETWEEN 6 AND 10`으로 범위를 자른다.

![ROWNUM 생성 시점 함정과 인라인 뷰 해결](./images/rownum-execution-trap.svg)

### 5.3 부속질의(Subquery) 위치별 3대 심화 유형

`ROWNUM` 해결에 쓰인 인라인 뷰를 포함하여, 부속질의는 SQL 문 내 위치에 따라 세 가지로 분류된다.

![부속질의 3대 유형: 스칼라, 인라인 뷰, 중첩 질의](./images/subquery-advanced-types.svg)

| 유형 | 작성 위치 | 반환 형태 | 대표 활용 |
| :--- | :---: | :--- | :--- |
| **스칼라 부속질의** (Scalar Subquery) | `SELECT` 절 | **1행 × 1열 (단일 값)** | 조인 대신 연관 테이블의 단일 속성 조회 (2행 이상 시 에러) |
| **인라인 뷰** (Inline View) | `FROM` 절 | **다중 행 × 다중 열 (가상 테이블)** | `ROWNUM` Top-N 정렬, 조인 전 데이터 사전 필터링 (1회성) |
| **중첩 질의** (Nested Subquery) | `WHERE` 절 | 단일 값 또는 다중 행 집합 | `=`, `IN`, `ALL`, `ANY(SOME)`, `EXISTS` 조건 술어 |

---

## 6. 교안 연습문제 풀이

### 연습문제 1 (교안 19p): 다음 36개 내장 함수의 결과를 적으시오.

<details>
<summary>정답 및 해설 전체 보기 (숫자 · 문자 · 날짜 · 변환 · 분기/NULL 36문항)</summary>

#### ① 숫자 함수 (10문항)
| 번호 | SQL 표현식 | 결과 | 해설 |
| :---: | :--- | :--- | :--- |
| 1 | `ABS(-15)` | `15` | 절댓값 |
| 2 | `CEIL(15.7)` | `16` | 15.7보다 크거나 같은 최소 정수 (올림) |
| 3 | `COS(3.14159)` | `-0.999999999996479...` (`≈ -1`) | $\cos(\pi) = -1$ (라디안 입력) |
| 4 | `FLOOR(15.7)` | `15` | 15.7보다 작거나 같은 최대 정수 (내림) |
| 5 | `LOG(10, 100)` | `2` | $\log_{10} 100 = 2$ |
| 6 | `MOD(11, 4)` | `3` | $11 \div 4$의 나머지 |
| 7 | `POWER(3, 2)` | `9` | $3^2 = 9$ |
| 8 | `ROUND(15.7)` | `16` | 자릿수 생략 시 `0` (소수 첫째 자리 반올림) |
| 9 | `SIGN(-15)` | `-1` | 음수이므로 `-1` |
| 10 | `TRUNC(15.7)` | `15` | 소수부 절사(버림) |

#### ② 문자 함수 (14문항)
| 번호 | SQL 표현식 | 결과 | 해설 |
| :---: | :--- | :--- | :--- |
| 11 | `CHR(67)` | `'C'` | ASCII 65=`'A'`, 66=`'B'`, 67=`'C'` |
| 12 | `CONCAT('HAPPY ', 'Birthday')` | `'HAPPY Birthday'` | 두 문자열 연결 |
| 13 | `LOWER('Birthday')` | `'birthday'` | 모두 소문자 변환 |
| 14 | `LPAD('Page 1', 15, '*.')` | `'*.*.*.*.*Page 1'` | 총 15자 중 부족한 9자를 왼쪽에 `'*. '` 패턴 반복 채움 |
| 15 | `LTRIM('Page 1', 'ae')` | `'Page 1'` | 맨 앞 `'P'`가 `'a'`, `'e'`에 없으므로 변화 없음 |
| 16 | `REPLACE('JACK', 'J', 'BL')` | `'BLACK'` | `'J'`를 `'BL'`로 치환 |
| 17 | `RPAD('Page 1', 15, '*.')` | `'Page 1*.*.*.*.*'` | 오른쪽에 부족한 9자를 `'*.'` 패턴 반복 채움 |
| 18 | `RTRIM('Page 1', 'ae')` | `'Page 1'` | 맨 뒤 `'1'`이 `'a'`, `'e'`에 없으므로 변화 없음 |
| 19 | `SUBSTR('ABCDEFG', 3, 4)` | `'CDEF'` | 3번째 문자 `'C'`부터 4글자 추출 |
| 20 | `TRIM(LEADING 0 FROM '00AA00')` | `'AA00'` | 앞쪽의 연속된 `'0'` 제거 (오라클은 문자 리터럴 `'0'` 권장) |
| 21 | `UPPER('Birthday')` | `'BIRTHDAY'` | 모두 대문자 변환 |
| 22 | `ASCII('A')` | `65` | `'A'`의 아스키코드 값 |
| 23 | `INSTR('CORPORATE FLOOR', 'OR', 3, 2)` | `14` | 3번째 문자(`R`)부터 찾아 2번째로 등장하는 `'OR'`의 시작 위치 (`FLOOR`의 `OR`) |
| 24 | `LENGTH('Birthday')` | `8` | 8글자 |

#### ③ 날짜·변환·분기·NULL 함수 (12문항)
| 번호 | SQL 표현식 | 결과 | 해설 |
| :---: | :--- | :--- | :--- |
| 25 | `ADD_MONTHS('14/05/21', 1)` | `'14/06/21'` (`DATE`) | 1개월 더함 (실무에서는 `TO_DATE`로 명시 변환 권장) |
| 26 | `LAST_DAY(SYSDATE)` | 현재 월의 마지막 날짜 | 예: 4월이면 `26/04/30` |
| 27 | `NEXT_DAY(SYSDATE, '화')` | 오늘 이후 가장 가까운 화요일 | NLS 한국어 세션 기준 (영문 세션은 `'TUE'`) |
| 28 | `ROUND(SYSDATE)` | 오늘 00:00 또는 내일 00:00 | 정오(12:00) 이전이면 당일 자정, 이후면 익일 자정으로 반올림 |
| 29 | `SYSDATE` | 현재 DB 서버 날짜·시간 | 예: `26/04/28` |
| 30 | `TO_CHAR(SYSDATE)` | 현재 날짜 문자열 | 기본 `NLS_DATE_FORMAT` 형식 문자열 (예: `'26/04/28'`) |
| 31 | `TO_CHAR(123)` | `'123'` | 숫자 `123`을 문자 `'123'`으로 변환 |
| 32 | `TO_DATE('12 05 2014', 'DD MM YYYY')` | `14/05/12` (`DATE`) | 일(12)·월(05)·연(2014) 순서로 해석해 날짜형 반환 |
| 33 | `TO_NUMBER('12.3')` | `12.3` | 문자 `'12.3'`을 숫자형 `12.3`으로 변환 |
| 34 | `DECODE(1, 1, 'aa', 'bb')` | `'aa'` | 첫 인자 `1`이 두 번째 인자 `1`과 같으므로 `'aa'` 반환 |
| 35 | `NULLIF(123, 345)` | `123` | 두 값이 다르므로 첫 번째 인자 `123` 반환 (같으면 `NULL`) |
| 36 | `NVL(NULL, 123)` | `123` | 첫 인자가 `NULL`이므로 대체값 `123` 반환 |

</details>

---

### 연습문제 3 (교안 20p): `ROWNUM`에 관한 다음 6개 SQL 문의 결과를 비교하시오. (마당서점 `Book` 테이블)

```sql
-- (1)
SELECT * FROM Book;

-- (2)
SELECT * FROM Book WHERE ROWNUM <= 5;

-- (3)
SELECT * FROM Book WHERE ROWNUM <= 5 ORDER BY price;

-- (4)
SELECT * FROM (SELECT * FROM Book ORDER BY price) b WHERE ROWNUM <= 5;

-- (5)
SELECT * FROM (SELECT * FROM Book WHERE ROWNUM <= 5) b ORDER BY price;

-- (6)
SELECT * FROM (SELECT * FROM Book WHERE ROWNUM <= 5 ORDER BY price) b;
```

<details>
<summary>정답 및 실행 순서 비교 해설 보기</summary>

| 문항 | 반환 행 수 | 반환되는 도서 (`bookid`: `price`) | 핵심 원인 분석 |
| :---: | :---: | :--- | :--- |
| **(1)** | 10건 | `bookid` 1~10 전체 | 조건 없이 `Book` 테이블 전체 조회 |
| **(2)** | 5건 | `1(7000)`, `2(13000)`, `3(22000)`, `4(35000)`, `5(8000)` | 테이블 저장 순서대로 앞 5건 추출 |
| **(3)** | 5건 | `1(7000)`, `5(8000)`, `2(13000)`, `3(22000)`, `4(35000)` | **`WHERE ROWNUM <= 5`가 `ORDER BY`보다 먼저 실행!** 앞 5건(`bookid` 1~5)을 자른 뒤 그 5건만 가격순 정렬 |
| **(4)** | 5건 | `6(6000)`, `1(7000)`, `9(7500)`, `5(8000)`, `2/8/10 중 1권(13000)` | **유일하게 정확한 전체 최저가 Top-5!** 인라인 뷰에서 전체 10권을 `price`순으로 먼저 정렬한 뒤 바깥에서 `ROWNUM <= 5` 적용 |
| **(5)** | 5건 | `1(7000)`, `5(8000)`, `2(13000)`, `3(22000)`, `4(35000)` | 인라인 뷰에서 이미 `bookid` 1~5로 잘랐고 바깥에서 정렬하므로 **(3)과 동일** |
| **(6)** | 5건 | `1(7000)`, `5(8000)`, `2(13000)`, `3(22000)`, `4(35000)` | 인라인 뷰 내부에서도 `WHERE ROWNUM <= 5`가 `ORDER BY`보다 먼저 실행되므로 **(3), (5)와 동일** |

> ★ **결론**: `(3) = (5) = (6)`은 모두 잘못된 Top-5이며, **오직 `(4)`만이 전체 도서 중 최저가 5권을 정확히 추출**한다.

</details>

---

[🏠 데이터베이스](../README.md) · [📂 9-1주차 목차](./README.md) · [9-1-2. 뷰와 인덱스 ▶](./9-1-2-views-and-indexes.md)
