[🏠 데이터베이스](../README.md) · [◀ 3주차](../week03-sql-basics-join/README.md) · [5주차 ▶](../week05-dml/README.md)

---

# 4주차: SQL 기초 — 다중 테이블 검색(서브쿼리)과 집합 연산

> **교재**: 『오라클로 배우는 데이터베이스 개론과 실습 2판』 Chapter 03-3 (다중 테이블 검색 — 서브쿼리)  
> **표시 범례**: ★ 핵심 / 시험 빈출 · ⚠ **주의** 실수·오류 빈발 · 💡 **참고** 심화·실무 팁 · ✅ 올바른 예 / ❌ 잘못된 예

---

## 1. 서브쿼리(Subquery)의 개념과 분류

### 1.1 왜 서브쿼리가 필요한가?

단일 `SELECT` 문만으로는 **"전체 도서 중 가장 비싼 도서의 이름"**이나 **"평균 구매액보다 많이 결제한 주문"**처럼 **먼저 계산(검색)된 결과를 다시 조건이나 출력값으로 써야 하는 질의**를 한 번에 표현하기 어렵다. 이때 SQL 문장 내부에 또 다른 `SELECT` 문을 중첩하여 작성하는 기법을 **서브쿼리(Subquery, 부속질의)**라 한다.

- **메인 쿼리(외부 질의, Outer Query)**: 바깥쪽에서 최종 결과를 반환하는 주 쿼리다.
- **서브쿼리(내부 질의, Inner Query)**: 괄호 `( ... )` 안에 작성되어 메인 쿼리에 값·집합·가상 테이블을 공급하는 보조 쿼리다.
- **작성 규칙**:
  1. 서브쿼리는 반드시 **괄호 `( )`**로 감싼다.
  2. 비교 연산자와 함께 쓸 때는 일반적으로 **연산자의 오른쪽**에 배치한다.
  3. 서브쿼리 내부에는 원칙적으로 `ORDER BY` 절을 사용하지 않는다(인라인 뷰의 Top-N 질의 등 특수한 경우 제외).

### 1.2 서브쿼리의 3가지 분류 축과 컬럼 참조 규칙 ★

서브쿼리는 **(1) 위치**, **(2) 반환 형태(행 × 열)**, **(3) 메인 쿼리와의 상관성** 세 축으로 분류한다.

![서브쿼리 위치별 분류와 SQL 실행 순서에 따른 컬럼 참조 규칙](images/subquery-classification.svg)

| 위치 | 명칭 | 반환 형태 | 메인 → 서브 컬럼 참조 | 서브 → 메인 컬럼 참조 | 핵심 용도 |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **`FROM` 절** | **인라인 뷰 (Inline View)** | 다중행 · 다중열 (가상 테이블) | ✅ 가능 (별칭 통해) | ❌ 불가 (일반 SQL) | 테이블 사전 필터링·집계 후 조인 |
| **`WHERE` / `HAVING` 절** | **중첩 질의 (Nested Subquery)** | 단일값 또는 값 집합 | ❌ 불가 | ✅ 가능 (상관 서브쿼리) | 동적 조건 비교, 존재 여부 판별 |
| **`SELECT` 절** | **스칼라 서브쿼리 (Scalar Subquery)** | **반드시 1행 × 1열** (단일값) | ❌ 불가 | ✅ 가능 (상관 서브쿼리) | 조인 없이 코드명/단일 집계값 치환 |

> 💡 **참고 — 왜 위치에 따라 컬럼 참조 가능 여부가 갈리는가? (SQL 실행 순서와 메모리 생명주기)**  
> SQL은 작성 순서(`SELECT → FROM → WHERE → GROUP BY → HAVING → ORDER BY`)가 아니라 **`FROM → WHERE → GROUP BY → HAVING → SELECT → ORDER BY`** 순서로 실행된다.
> 1. **인라인 뷰(`FROM`)**는 가장 먼저 실행되어 결과 테이블(별칭 `cs`)이 메모리에 올라가므로, 뒤따르는 `WHERE`·`GROUP BY`·`SELECT`에서 `cs.컬럼`을 자유롭게 참조할 수 있다. 반대로 인라인 뷰 실행 시점에는 바깥 메인 테이블이 아직 확정되지 않았으므로 메인 컬럼을 참조할 수 없다(Oracle 12c+ `LATERAL` 예외).
> 2. **중첩 질의(`WHERE`)**와 **스칼라 서브쿼리(`SELECT`)**는 앞 단계(`FROM` 등)에서 이미 메인 테이블이 메모리에 로드된 뒤에 실행되므로 **서브쿼리 내부에서 메인 컬럼을 참조(상관 서브쿼리)**할 수 있다. 반면 중첩 질의는 참/거짓 판별 후 즉시 폐기되므로 메인 `SELECT`에서 서브쿼리 내부 컬럼을 꺼내 쓸 수 없다.

---

## 2. 비상관 서브쿼리: 단일행과 다중 중첩

**비상관 서브쿼리(Uncorrelated Subquery)**는 서브쿼리가 메인 쿼리의 컬럼을 전혀 참조하지 않고 **독립적으로 딱 1회 먼저 실행**된 뒤, 그 결과가 상수 또는 값 집합으로 치환되어 메인 쿼리에 전달되는 구조다.

![비상관 서브쿼리의 내부에서 외부 단계별 치환 실행 원리](images/subquery-step-by-step.svg)

### 2.1 단일행 서브쿼리 (`=`, `<>`, `<`, `<=`, `>`, `>=`)

서브쿼리가 **단 1행 × 1열(스칼라 값)**을 반환할 때 일반 비교 연산자를 사용한다.

#### [질의 3-28] 가장 비싼 도서의 이름을 보이시오.
```sql
SELECT bookname
FROM   Book
WHERE  price = (SELECT MAX(price)
                FROM   Book);
```
1. 안쪽 `SELECT MAX(price) FROM Book`이 먼저 1회 실행되어 **`35000`**을 반환한다.
2. 바깥쪽 쿼리가 `WHERE price = 35000`으로 치환되어 실행된다.

| bookname |
| :--- |
| 골프 바이블 |

> ⚠ **주의 — `SELECT bookname, MAX(price) FROM Book;`이 안 되는 이유**  
> `MAX(price)`는 테이블 전체를 1행으로 요약하는 집계 함수인 반면 `bookname`은 행마다 다른 일반 컬럼이므로, `GROUP BY` 없이 함께 쓰면 Oracle에서 `ORA-00937: 단일 그룹의 그룹 함수가 아닙니다` 오류가 발생한다. 따라서 최고가 도서의 이름을 찾으려면 반드시 서브쿼리(또는 정렬 후 Top-1)를 써야 한다.

#### [질의 4-12] 평균 주문금액 이하의 주문에 대해서 주문번호와 금액을 보이시오.
```sql
SELECT orderid, saleprice
FROM   Orders
WHERE  saleprice <= (SELECT AVG(saleprice)
                     FROM   Orders);
```
- 전체 주문 10건의 평균 `AVG(saleprice)` = **`11800`**이다. `11800` 이하인 주문 4건이 출력된다.

| orderid | saleprice |
| :---: | :---: |
| 1 | 6000 |
| 3 | 8000 |
| 4 | 6000 |
| 9 | 7000 |

#### 💡 강의 보충 예제 — 조건이 결합된 단일행 서브쿼리
1. **도서명에 `'축구'`가 들어가는 도서들의 평균가격 이상인 도서를 검색하시오.**
   - `'축구'` 관련 도서: `축구의 역사(7000)`, `축구 아는 여자(13000)`, `축구의 이해(22000)` → 평균 = **`14000`원**.
   ```sql
   SELECT bookname, price
   FROM   Book
   WHERE  price >= (SELECT AVG(price)
                    FROM   Book
                    WHERE  bookname LIKE '%축구%');
   ```
   | bookname | price |
   | :--- | :---: |
   | 축구의 이해 | 22000 |
   | 골프 바이블 | 35000 |
   | 야구의 추억 | 20000 |

2. **`'야구'` 관련 도서 중 `'축구'` 관련 도서들의 평균가격 이상인 도서를 검색하시오.**
   ```sql
   SELECT bookname, price
   FROM   Book
   WHERE  bookname LIKE '%야구%'
     AND  price >= (SELECT AVG(price)
                    FROM   Book
                    WHERE  bookname LIKE '%축구%');
   ```
   - 실행 결과: `야구의 추억` (`20000`원) — 1행 출력.

### 2.2 다중 중첩 서브쿼리 (`IN` 체인)

서브쿼리 안에 또 다른 서브쿼리를 연쇄적으로 넣을 수 있다. **한국어 요구사항을 뒤에서 앞으로(가장 구체적인 조건 → 최종 출력 대상)** 쪼개면 쉽게 설계된다.

#### [질의 3-29] 도서를 구매한 적이 있는 고객의 이름을 검색하시오.
```sql
SELECT name
FROM   Customer
WHERE  custid IN (SELECT custid
                  FROM   Orders);
```
- `Orders`의 `custid` 집합 `{1, 2, 3, 4}`에 속하는 고객 4명(`박지성`, `김연아`, `장미란`, `추신수`)이 출력된다. (주문 이력이 없는 `박세리` 제외)

#### [질의 3-30] `'대한미디어'`에서 출판한 도서를 구매한 고객의 이름을 보이시오. (3단계 중첩)

![3단계 부속질의의 실행 순서 (그림 3-19)](images/nested-three-level-trace.svg)

```sql
SELECT name
FROM   Customer
WHERE  custid IN (SELECT custid
                  FROM   Orders
                  WHERE  bookid IN (SELECT bookid
                                    FROM   Book
                                    WHERE  publisher = '대한미디어'));
```
- **단계별 추적**: ① `Book`에서 대한미디어 도서 `bookid ∈ {3, 4}` → ② `Orders`에서 `bookid IN (3, 4)`인 주문의 `custid ∈ {1}` → ③ `Customer`에서 `custid = 1`인 **`박지성`** 출력.

#### 💡 강의 보충 예제 — 4단계 중첩 서브쿼리
> **문제**: `'축구'` 관련 도서를 한 번이라도 출판한 적이 있는 출판사에서 출판한 도서를 구매한 적이 있는 고객의 이름을 구하시오.

```sql
SELECT name
FROM   Customer
WHERE  custid IN (
           SELECT custid
           FROM   Orders
           WHERE  bookid IN (
                      SELECT bookid
                      FROM   Book
                      WHERE  publisher IN (
                                 SELECT publisher
                                 FROM   Book
                                 WHERE  bookname LIKE '%축구%'
                             )
                  )
       );
```
- **검산 결과**: `'축구'` 도서 출판사 `{굿스포츠, 나무수, 대한미디어}` → 해당 출판사 도서 `bookid ∈ {1, 2, 3, 4, 5, 6}` → 주문 고객 `custid ∈ {1, 2, 3}` → **`박지성`, `김연아`, `장미란`** (3행).

---

## 3. 상관 서브쿼리 (Correlated Subquery) ★

**상관 서브쿼리**는 내부 서브쿼리가 **외부(메인) 쿼리의 테이블 컬럼을 참조**하는 형태다. 비상관 서브쿼리가 단 1회만 실행되는 것과 달리, 상관 서브쿼리는 **외부 쿼리의 후보 행(튜플)을 하나 읽을 때마다 그 행의 값을 안쪽으로 넘겨 서브쿼리를 반복 실행**한다.

> ★ **핵심 직관**: 상관 서브쿼리는 자신이 실행되는 시점 기준 **바로 앞 단계(`FROM`, `WHERE`, `GROUP BY` 등)에 만들어진 테이블의 현재 행 정보**를 참조하여 반복 평가한다.

![비상관 서브쿼리 vs 상관 서브쿼리 실행 트레이스](images/correlated-vs-uncorrelated.svg)

### 3.1 [질의 3-31] 출판사별로 출판사의 평균 도서 가격보다 비싼 도서를 구하시오.

같은 `Book` 테이블을 바깥(`b1`)과 안쪽(`b2`)에서 구분하기 위해 반드시 **테이블 별칭(Alias)**을 부여한다.

```sql
SELECT b1.bookname
FROM   Book b1
WHERE  b1.price > (SELECT AVG(b2.price)
                   FROM   Book b2
                   WHERE  b2.publisher = b1.publisher);
```

- **출판사별 평균 가격 검산**: `굿스포츠(7000)`, `나무수(13000)`, `대한미디어(28500)`, `이상미디어(16500)`, `삼성당(7500)`, `Pearson(13000)`.
- `b1`의 10개 행 각각에 대해 소속 출판사 평균과 비교한 결과:

| bookname | publisher | price | 출판사 평균 | 판정 |
| :--- | :--- | :---: | :---: | :---: |
| **골프 바이블** | 대한미디어 | 35,000 | 28,500 | ✅ 선택 |
| **피겨 교본** | 굿스포츠 | 8,000 | 7,000 | ✅ 선택 |
| **야구의 추억** | 이상미디어 | 20,000 | 16,500 | ✅ 선택 |

### 3.2 [질의 4-13] 각 고객의 평균 주문금액보다 큰 금액의 주문 내역에 대해서 주문번호, 고객번호, 금액을 보이시오.

```sql
SELECT orderid, custid, saleprice
FROM   Orders od
WHERE  saleprice > (SELECT AVG(saleprice)
                    FROM   Orders so
                    WHERE  od.custid = so.custid);
```
- **고객별 평균 주문금액**: `custid=1 (13000)`, `custid=2 (7500)`, `custid=3 (10333.33)`, `custid=4 (16500)`.

| orderid | custid | saleprice | 해당 고객 평균 |
| :---: | :---: | :---: | :---: |
| 2 | 1 | 21000 | 13000.0 |
| 3 | 2 | 8000 | 7500.0 |
| 5 | 4 | 20000 | 16500.0 |
| 8 | 3 | 12000 | 10333.3 |
| 10 | 3 | 13000 | 10333.3 |

---

## 4. 다중행 연산자: `IN`, `ALL`, `ANY`(`SOME`), `EXISTS` ★

![IN, ANY, ALL의 참과 거짓](images/in-any-all-truth.svg)

서브쿼리가 **2개 이상의 행**을 반환할 때 `=`나 `>` 같은 단일행 연산자를 단독으로 쓰면 `ORA-01427: 단일 행 하위 질의에 2개 이상의 행이 리턴되었습니다` 오류가 발생한다. 반드시 **다중행 연산자**를 사용해야 한다.

![다중행 연산자 수직선 비교 및 NOT IN NULL 함정](images/multi-row-operators.svg)

### 4.1 `IN` / `NOT IN` (집합 포함 여부)

#### [질의 4-14] `'대한민국'`에 거주하는 고객에게 판매한 도서의 총판매액을 구하시오.
```sql
SELECT SUM(saleprice) AS total
FROM   Orders
WHERE  custid IN (SELECT custid
                  FROM   Customer
                  WHERE  address LIKE '%대한민국%');
```
- 대한민국 거주 고객: `custid ∈ {2(김연아), 3(장미란), 5(박세리)}` → 주문 합계 `15,000 + 31,000 + 0` = **`46000`**.

> ⚠ **주의 — `NOT IN`의 `NULL` 함정 (시험·실무 단골 오류!)**  
> `x IN (a, b, c)`는 `x = a OR x = b OR x = c`로 전개되지만, `x NOT IN (a, b, c)`는 드모르간 법칙에 따라 **`x <> a AND x <> b AND x <> c`**로 전개된다.  
> 만약 서브쿼리 결과에 **`NULL`이 단 하나라도 포함**되면 `x <> NULL`이 `UNKNOWN`이 되고, `TRUE AND UNKNOWN = UNKNOWN`이 되어 **결과가 단 1건도 출력되지 않는다!**
> - ✅ **해결책 1**: 서브쿼리에 `WHERE col IS NOT NULL`을 명시한다.
> - ✅ **해결책 2**: 행의 존재 여부만 판단하는 **`NOT EXISTS`**를 사용한다(`NULL`에 안전함).

### 4.2 `ALL` / `ANY` (`SOME`) (한정 비교 연산자)

`ANY`와 `SOME`은 SQL 표준상 **완전히 동일한 동의어**다. 집합 `S`의 최솟값을 `MIN(S)`, 최댓값을 `MAX(S)`라 할 때 다음 등가 관계가 성립한다(교안 슬라이드 49의 약식 표현을 수학적으로 정확히 정리함).

| 연산자 | 논리 의미 | 등가 단일행 표현 | 3번 고객 주문 `{6000, 12000, 13000}` 기준 |
| :--- | :--- | :--- | :--- |
| **`> ALL (S)`** | 집합의 **모든 값보다 큼** | `> MAX(S)` | `> 13000` (최댓값 초과) |
| **`< ALL (S)`** | 집합의 **모든 값보다 작음** | `< MIN(S)` | `< 6000` (최솟값 미만) |
| **`> ANY (S)`** | 집합 중 **하나라도 작은 값이 있음** | `> MIN(S)` | `> 6000` (최솟값 초과) |
| **`< ANY (S)`** | 집합 중 **하나라도 큰 값이 있음** | `< MAX(S)` | `< 13000` (최댓값 미만) |
| **`= ANY (S)`** | 집합 중 **하나라도 같음** | `IN (S)` | `IN (6000, 12000, 13000)` |
| **`<> ALL (S)`** | 집합의 **모든 값과 다름** | `NOT IN (S)` | `NOT IN (6000, 12000, 13000)` |

#### [질의 4-15] 3번 고객이 주문한 도서의 최고 금액보다 더 비싼 도서를 구입한 주문의 주문번호와 금액을 보이시오.
```sql
-- 방법 1: ALL 연산자 (Oracle / MySQL / PostgreSQL)
SELECT orderid, saleprice
FROM   Orders
WHERE  saleprice > ALL (SELECT saleprice
                        FROM   Orders
                        WHERE  custid = 3);

-- 방법 2: MAX() 단일행 서브쿼리 (SQLite 포함 모든 DBMS 호환)
SELECT orderid, saleprice
FROM   Orders
WHERE  saleprice > (SELECT MAX(saleprice)
                    FROM   Orders
                    WHERE  custid = 3);
```
- 3번 고객(장미란)의 주문 금액 `{6000, 12000, 13000}`의 최댓값 `13000`을 초과하는 주문:

| orderid | saleprice |
| :---: | :---: |
| 2 | 21000 |
| 5 | 20000 |

### 4.3 `EXISTS` / `NOT EXISTS` (존재 여부 검사) ★

- `EXISTS`는 좌변 컬럼 없이 **단독으로 사용**하며, 서브쿼리에서 조건을 만족하는 행이 **단 1건이라도 발견되면 즉시 `TRUE`를 반환하고 탐색을 종료(Short-Circuit)**한다.
- 서브쿼리의 `SELECT` 절에 무엇을 쓰든 실제 값을 꺼내지 않으므로 `SELECT *`, `SELECT 1`, `SELECT 'X'` 모두 동일하게 동작한다.

#### [질의 4-16] `EXISTS` 연산자로 `'대한민국'`에 거주하는 고객에게 판매한 도서의 총판매액을 구하시오.
```sql
SELECT SUM(saleprice) AS total
FROM   Orders od
WHERE  EXISTS (SELECT *
               FROM   Customer cs
               WHERE  address LIKE '%대한민국%'
                 AND  cs.custid = od.custid);
```
- 결과: **`46000`** (`질의 4-14`와 동일).

#### [질의 3-33] 주문이 있는 고객의 이름과 주소를 보이시오.

![EXISTS 상관 부속질의의 실행 (그림 3-21)](images/exists-row-trace.svg)

```sql
SELECT name, address
FROM   Customer cs
WHERE  EXISTS (SELECT *
               FROM   Orders od
               WHERE  cs.custid = od.custid);
```

| name | address |
| :--- | :--- |
| 박지성 | 영국 맨체스터 |
| 김연아 | 대한민국 서울 |
| 장미란 | 대한민국 강원도 |
| 추신수 | 미국 클리블랜드 |

- 반대로 **`NOT EXISTS`**로 바꾸면 주문이 한 번도 없는 고객 **`박세리 (대한민국 대전)`** 1건만 출력된다.

---

## 5. 스칼라 서브쿼리 (`SELECT` 절)와 인라인 뷰 (`FROM` 절)

![스칼라 서브쿼리와 인라인 뷰 동작 구조](images/scalar-and-inline-view.svg)

### 5.1 스칼라 서브쿼리 (Scalar Subquery)

`SELECT` 절의 출력 컬럼 위치에 들어가 **반드시 1행 × 1열(단일 스칼라 값)**을 반환하는 서브쿼리다. 결과가 없으면 `NULL`을 반환하고, **2행 이상이 반환되면 관계형 모델의 원자성(1셀 1값)을 위반하므로 오류가 발생**한다.

#### [질의 4-17] 마당서점의 고객별 판매액을 보이시오 (고객이름과 고객별 판매액 출력).
```sql
SELECT (SELECT name
        FROM   Customer cs
        WHERE  cs.custid = od.custid) AS name,
       SUM(saleprice) AS total
FROM   Orders od
GROUP BY od.custid;
```

| name | total |
| :--- | :---: |
| 박지성 | 39000 |
| 김연아 | 15000 |
| 장미란 | 31000 |
| 추신수 | 33000 |

> ⚠ **주의 — 스칼라 서브쿼리의 카디널리티(방향) 규칙 (강의 보충 `student` / `major`)**  
> - ✅ **`N : 1` 방향** (`FROM Student s`에서 소속 학과명 1개 조회): 학생 1명당 학과는 1개이므로 정상 실행된다.
> - ❌ **`1 : N` 방향** (`FROM Major m`에서 소속 학생명 조회): 1개 학과에 여러 학생이 속하므로 2행 이상이 반환되어 **`ORA-01427`** 오류가 발생한다.

> 💡 **참고 — `UPDATE` 문에서의 스칼라 서브쿼리 (`질의 4-18` 개념)**  
> `Orders` 테이블에 `bookname` 컬럼을 추가한 뒤 `Book` 테이블에서 도서명을 일괄 채울 때도 상관 스칼라 서브쿼리를 사용한다(`UPDATE Orders SET bookname = (SELECT bookname FROM Book WHERE Book.bookid = Orders.bookid);`). 상세 내용은 [5주차 DML](../week05-dml/README.md)에서 다룬다.

### 5.2 인라인 뷰 (Inline View)

`FROM` 절에 서브쿼리를 넣어 **쿼리 실행 동안만 메모리에 존재하는 가상 테이블(임시 뷰)**로 활용한다. 대규모 테이블 전체를 조인하기 전에 **필요한 행과 컬럼만 먼저 걸러내어 조인 대상 크기를 줄이는 성능 최적화 기법**으로 실무에서 매우 자주 쓰인다.

#### [질의 4-19] 고객번호가 2 이하인 고객의 판매액을 보이시오 (고객이름과 고객별 판매액 출력).
```sql
-- 방법 1: Oracle 전통 콤마 조인 (교안 기본)
SELECT cs.name, SUM(od.saleprice) AS total
FROM   (SELECT custid, name
        FROM   Customer
        WHERE  custid <= 2) cs,
       Orders od
WHERE  cs.custid = od.custid
GROUP BY cs.name;

-- 방법 2: ANSI 표준 JOIN (권장)
SELECT cs.name, SUM(od.saleprice) AS total
FROM   (SELECT custid, name
        FROM   Customer
        WHERE  custid <= 2) cs
       JOIN Orders od ON cs.custid = od.custid
GROUP BY cs.name;
```

| name | total |
| :--- | :---: |
| 박지성 | 39000 |
| 김연아 | 15000 |

> ⚠ **주의 — 콤마(`,`) 조인과 `JOIN ... ON` 혼용 금지 (교안 슬라이드 43 보충)**  
> `FROM (SELECT ...) cs, JOIN Orders od ON ...`처럼 콤마(`,`) 뒤에 바로 `JOIN`을 적으면 문법 오류가 발생한다. 반드시 **콤마 + `WHERE`** 방식과 **콤마 없이 `JOIN ... ON`** 방식 중 하나만 일관되게 작성해야 한다.

---

## 6. 집합 연산 (Set Operations) ★

두 개 이상의 `SELECT` 결과 집합을 **수직(행 방향)으로 결합·비교**하는 연산이다. (조인이 수평·열 방향 결합이라면, 집합 연산은 수직·행 방향 결합이다.)

![SQL 집합 연산 4종 비교](images/set-operations.svg)

### 6.1 집합 연산 4종 비교 및 DBMS별 문법 차이

| 연산자 | 수학 기호 | 의미 | 중복 행 | 논리 대응 | Oracle | ANSI / PostgreSQL / SQLite | MySQL 8.0.31+ |
| :--- | :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| **`UNION`** | $A \cup B$ | 합집합 | **제거** (정렬 비용 발생) | `OR` | `UNION` | `UNION` | `UNION` |
| **`UNION ALL`** | $A + B$ | 합집합 | **유지** (가장 빠름) | `OR` (중복 허용) | `UNION ALL` | `UNION ALL` | `UNION ALL` |
| **`INTERSECT`** | $A \cap B$ | 교집합 | 제거 | `AND` | `INTERSECT` | `INTERSECT` | `INTERSECT` |
| **`MINUS` / `EXCEPT`** | $A - B$ | 차집합 (순서 중요!) | 제거 | `AND NOT` | **`MINUS`** | **`EXCEPT`** | **`EXCEPT`** |

> 💡 **참고 — `OR` / `AND`와의 대응 (강의 필기 정리)**  
> 같은 테이블에 대한 조건 분리는 집합 연산과 논리 연산이 1:1 대응한다.
> - `WHERE sal >= 2500 OR job = 'MANAGER'` ↔ `(sal >= 2500) UNION (job = 'MANAGER')` (**합집합 = `OR`**)
> - `WHERE sal >= 2500 AND job = 'MANAGER'` ↔ `(sal >= 2500) INTERSECT (job = 'MANAGER')` (**교집합 = `AND`**)

### 6.2 집합 연산 3대 필수 조건 (합병 호환성, Union Compatibility)

1. 결합하는 두 `SELECT` 문의 **컬럼 개수가 동일**해야 한다.
2. 대응하는 위치의 **컬럼 데이터 타입이 호환**되어야 한다(문자 ↔ 숫자 불일치 시 오류).
3. 최종 결과의 **컬럼 이름은 첫 번째 `SELECT` 문 기준**으로 결정되며, **`ORDER BY` 절은 맨 마지막 쿼리 끝에 딱 한 번**만 작성한다.

#### [질의 3-32] 대한민국에서 거주하는 고객의 이름과 도서를 주문한 고객의 이름을 보이시오 (`UNION` / `UNION ALL`) & 도서를 주문하지 않은 고객 (`MINUS` / `EXCEPT`)
```sql
-- 1) 합집합 (대한민국 거주 고객 OR 주문한 고객)
SELECT name FROM Customer WHERE address LIKE '대한민국%'
UNION
SELECT name FROM Customer WHERE custid IN (SELECT custid FROM Orders);

-- 2) 차집합 (전체 고객 − 주문한 고객 = 주문 이력 없는 고객)
-- Oracle: MINUS / ANSI SQL·MySQL 8·SQLite: EXCEPT
SELECT name FROM Customer
MINUS  -- (ANSI/SQLite/MySQL: EXCEPT)
SELECT name FROM Customer WHERE custid IN (SELECT custid FROM Orders);
```
- 차집합 실행 결과: **`박세리`** (1행). (`NOT EXISTS` 또는 `LEFT OUTER JOIN ... WHERE od.orderid IS NULL`과 동일한 결과!)

---

## 7. 조인(JOIN) vs 서브쿼리(Subquery) 선택 기준

![조인 vs 서브쿼리 선택 가이드](images/join-vs-subquery.svg)

| 판단 기준 | **조인 (`JOIN`)** 권장 | **서브쿼리 (`Subquery`)** 권장 |
| :--- | :--- | :--- |
| **출력 컬럼 출처** | 여러 테이블의 컬럼을 동시에 `SELECT`에 출력할 때 | 메인 테이블 한 곳의 컬럼만 출력하고 다른 테이블은 조건 필터로만 쓸 때 |
| **집계값 비교** | `GROUP BY` / `HAVING` 또는 인라인 뷰와 병행 필요 | `WHERE price > (SELECT AVG(price) ...)` 형태로 직관적 작성 |
| **1:N 관계 중복** | 자식 행 수만큼 부모 행이 복제되어 `DISTINCT` 필요 | `IN` / `EXISTS`는 메인 행을 복제하지 않아 중복 원천 차단 |
| **대용량 성능 튜닝** | 인덱스 기반 Hash/Nested Loop Join 최적화 용이 | 인라인 뷰 선필터링, `EXISTS` 조기 종료로 탐색량 축소 |

---

## 8. 타 과목 연계

- **융합프로젝트 2주차 ([2-1-jdbc-programming.md](../../convergence-project/week02-jdbc-mvc/2-1-jdbc-programming.md))**: 서브쿼리·집합 연산이 포함된 모든 `SELECT` 조회 문은 JDBC에서 `PreparedStatement.executeQuery()`로 실행하여 `ResultSet`으로 받는다.
- **융합프로젝트 5주차 ([5-1-mybatis.md](../../convergence-project/week05-mybatis/5-1-mybatis.md))**: MyBatis XML 매퍼에서 `<select>` 태그 내부에 인라인 뷰 페이징 쿼리나 `<if>` 동적 조건이 결합된 `EXISTS` 서브쿼리를 작성할 때, `<`·`>` 기호는 `<![CDATA[ ... ]]>`로 감싸 XML 파싱 충돌을 방지한다.

---

## 9. 실전 SQL 작성 · 디버깅 연습문제

<details>
<summary><strong>문제 1.</strong> 다음 SQL에서 발생하는 오류의 원인을 찾고 올바르게 수정하시오. (단일행 vs 다중행 &amp; 1:N 스칼라)</summary>

```sql
-- (A)
SELECT name
FROM   Customer
WHERE  custid = (SELECT custid FROM Orders);

-- (B)
SELECT b.publisher,
       (SELECT bookname FROM Book b2 WHERE b2.publisher = b.publisher)
FROM   Book b;
```

**정답 및 해설**:
- **(A) 원인**: `SELECT custid FROM Orders`는 10개의 행을 반환하므로 단일행 연산자 `=`를 쓰면 `ORA-01427` 오류가 발생한다.
  - **수정**: `=`를 다중행 연산자 **`IN`**으로 변경한다.
    ```sql
    SELECT name FROM Customer WHERE custid IN (SELECT custid FROM Orders);
    ```
- **(B) 원인**: `SELECT` 절의 스칼라 서브쿼리는 반드시 1행 × 1열만 반환해야 하지만, `'굿스포츠'`·`'대한미디어'`·`'이상미디어'`는 도서가 2권 이상이므로 원자성을 위반해 `ORA-01427` 오류가 발생한다.
  - **수정**: 출판사별 도서 목록을 보려면 스칼라 서브쿼리가 아니라 단순 `SELECT publisher, bookname FROM Book ORDER BY publisher;`를 사용하거나, 집계 함수(`COUNT(*)`, `MAX(price)` 등)로 단일값을 반환해야 한다.

</details>

<details>
<summary><strong>문제 2.</strong> <code>NOT IN</code>을 썼는데 결과가 0건만 나오는 원인을 설명하고, 안전한 SQL로 고치시오.</summary>

```sql
-- Orders 테이블의 custid에 NULL이 1건 섞여 있다고 가정할 때
SELECT name
FROM   Customer
WHERE  custid NOT IN (SELECT custid FROM Orders);
```

**정답 및 해설**:
- **원인**: `custid NOT IN (1, 2, 3, 4, NULL)`은 `custid <> 1 AND ... AND custid <> NULL`로 전개된다. SQL 3치 논리에서 `<> NULL`은 항상 `UNKNOWN`이며 `TRUE AND UNKNOWN = UNKNOWN`이므로 모든 행이 탈락하여 **0건**이 반환된다.
- **안전한 수정 방법 2가지**:
  ```sql
  -- 방법 1: IS NOT NULL 추가
  SELECT name FROM Customer
  WHERE  custid NOT IN (SELECT custid FROM Orders WHERE custid IS NOT NULL);

  -- 방법 2: NOT EXISTS 사용 (권장 — NULL 안전 + 조기 종료)
  SELECT name FROM Customer cs
  WHERE  NOT EXISTS (SELECT 1 FROM Orders od WHERE od.custid = cs.custid);
  ```

</details>

<details>
<summary><strong>문제 3.</strong> [상관 서브쿼리] 마당서점에서 <code>박지성</code>이 구매한 도서의 출판사와 같은 출판사에서 도서를 구매한 고객의 이름(박지성 본인 제외)을 작성하고 결과를 검산하시오.</summary>

**정답 SQL**:
```sql
SELECT DISTINCT c.name
FROM   Customer c
       JOIN Orders o ON c.custid = o.custid
       JOIN Book   b ON o.bookid = b.bookid
WHERE  b.publisher IN (
           SELECT b2.publisher
           FROM   Book b2
                  JOIN Orders   o2 ON b2.bookid = o2.bookid
                  JOIN Customer c2 ON o2.custid = c2.custid
           WHERE  c2.name = '박지성'
       )
  AND  c.name <> '박지성';
```
**검산 결과**:
- 박지성이 구매한 도서: `bookid ∈ {1(굿스포츠), 2(나무수), 3(대한미디어)}`.
- 해당 출판사 도서를 구매한 다른 고객: `김연아`(bookid=5, 굿스포츠), `장미란`(bookid=6, 굿스포츠).
- **출력**: **`김연아`**, **`장미란`** (2행).

</details>

<details>
<summary><strong>문제 4.</strong> [인라인 뷰 디버깅] 아래 교안 스타일의 인라인 뷰 쿼리에서 문법 오류를 찾아 수정하시오.</summary>

```sql
SELECT cs.name, SUM(od.saleprice) AS total
FROM   (SELECT custid, name FROM Customer WHERE custid <= 2) cs,
       JOIN Orders od ON cs.custid = od.custid
GROUP BY cs.name;
```

**정답 및 해설**:
- **오류**: `cs,` 뒤의 콤마(`,`)와 ANSI `JOIN ... ON` 문법이 충돌하여 구문 오류가 발생한다.
- **수정**: 콤마를 제거하고 `FROM (...) cs JOIN Orders od ON cs.custid = od.custid`로 작성한다. (결과: `박지성 39000`, `김연아 15000`)

</details>

<details>
<summary><strong>문제 5.</strong> [집합 연산] 다음 쿼리가 오류를 일으키는 2가지 이유를 찾고 수정하시오.</summary>

```sql
SELECT custid, name FROM Customer ORDER BY name
UNION
SELECT bookid, price, bookname FROM Book;
```

**정답 및 해설**:
1. **합병 호환성 위반**: 첫 번째 `SELECT`는 2개 컬럼(`INT, VARCHAR`), 두 번째 `SELECT`는 3개 컬럼(`INT, INT, VARCHAR`)으로 컬럼 수와 2번째 컬럼의 자료형이 불일치한다.
2. **`ORDER BY` 위치 오류**: 집합 연산에서 `ORDER BY`는 중간 쿼리에 둘 수 없고 맨 마지막에 한 번만 작성해야 한다.
- **수정 예** (동일한 개수·자료형으로 맞추고 마지막에 정렬):
  ```sql
  SELECT custid AS id, name AS label FROM Customer
  UNION
  SELECT bookid, bookname FROM Book
  ORDER BY id;
  ```

</details>

---

[🏠 데이터베이스](../README.md) · [◀ 3주차](../week03-sql-basics-join/README.md) · [5주차 ▶](../week05-dml/README.md)
