# 3-2. SQL 기초 — 다중 테이블 검색과 조인 (`JOIN`)

[🏠 데이터베이스](../README.md) · [◀ 3-1. 단일 테이블 검색](3-1-sql-single-table-select.md) · [4주차: SQL 고급과 서브쿼리 ▶](../week04-sql-subquery/README.md)

---

> **학습 범위**: `3장-2 SQL 기초 (다중테이블검색 - 조인).pptx` (34 slides), `[2026-1] 데이터베이스 GA1006 _ 3강` 강의 노트 (43~65p)

---

## 1. 조인(Join)의 기본 원리와 4단계 실행 과정

정규화된 관계형 데이터베이스에서는 데이터가 여러 테이블에 분산 저장되어 있다. 예를 들어 *"고객의 이름과 고객이 주문한 도서의 판매가격을 검색하시오"* 라는 질의는 `Customer.name`과 `Orders.saleprice`가 서로 다른 테이블에 있으므로 **조인(Join)** 으로 두 테이블을 결합해야 한다.

![다중 테이블 조인의 4단계 동작 원리: 곱집합 → 조인 → 셀렉션 → 프로젝션](images/3-2-cartesian-to-equi-join.svg)

### 1.1 카티션 프로덕트(Cartesian Product · 곱집합)
`FROM` 절에 두 테이블을 조건 없이 나열하면 두 테이블의 **모든 가능한 행 조합(곱집합, $R \times S$)** 이 생성된다.

```sql
-- 구문(Old) 방식 곱집합 (ANSI 표준: SELECT * FROM Customer CROSS JOIN Orders;)
SELECT *
FROM   Customer, Orders;
```
- **크기 계산**: `Customer`(4열, 5행) $\times$ `Orders`(5열, 10행) $\Rightarrow$ **차수 $4 + 5 = 9$열, 카디널리티 $5 \times 10 = 50$행**.
- **문제점**: `박지성(custid=1)` 행에 `김연아(custid=2)`의 주문까지 무차별 결합되어 50행 중 40행이 서로 연관성 없는 허위 조합이 된다.

### 1.2 테이블 간 연관성 · 조인 칼럼 · 조인 조건
- **조인 칼럼(Join Column)**: 두 테이블 사이의 연관성을 나타내는 공통 속성 쌍.
  - **주로**: **(부모 테이블의 기본키 PK, 자식 테이블의 외래키 FK)** 쌍 (예: `Customer.custid = Orders.custid`).
  - **그 외**: PK/FK가 아니더라도 업무적으로 의미가 연결된 공통 속성 쌍 (예: *"가입한 날에 주문한 고객?"* → `Customer.regdate = Orders.orderdate`).
  - ⚠ **주의**: 단순히 데이터 타입(도메인)이 같다고 연관성이 있는 것은 아니다! (예: `Customer.name`과 `Book.publisher`는 둘 다 문자열이지만 조인해도 무의미하다.)
- **조인 조건(Join Condition)**: 두 행이 결합되기 위해 조인 칼럼 쌍이 만족해야 할 조건식.

### 1.3 조인 + 셀렉션 + 프로젝션 4단계 흐름
```sql
SELECT name, saleprice                   -- ④ Projection (Π): 2열만 추출
FROM   Customer, Orders                  -- ① Cartesian Product (×): 5 × 10 = 50행
WHERE  Customer.custid = Orders.custid   -- ② Join Condition (⋈): 일치 10행 추출 (박세리 제외)
  AND  saleprice >= 10000;               -- ③ Selection (σ): 10,000원 미만 4행 제거 → 6행!
```
- **검산 결과 (6행)**: `('박지성', 21000)`, `('박지성', 12000)`, `('장미란', 12000)`, `('장미란', 13000)`, `('추신수', 20000)`, `('추신수', 13000)`.

---

## 2. 내부 조인(Inner Join) 구문: Old 구문 vs ANSI SQL2 ★

내부 조인은 **두 테이블에서 조인 조건을 만족하는 튜플들만** 반환하는 기본 조인(`INNER` 키워드 생략 가능)이다.

### 2.1 구문(Old) vs ANSI SQL2(SQL-92) 비교
| 구분 | 구문 (Old / Implicit Join) | ANSI SQL2 (SQL-92 / Explicit Join) ★ 실무 권장 |
|---|---|---|
| **형식** | `SELECT 컬럼`<br>`FROM T1, T2`<br>`WHERE 조인_조건 AND 검색_조건;` | `SELECT 컬럼`<br>`FROM T1 [INNER] JOIN T2 ON 조인_조건`<br>`WHERE 검색_조건;` |
| **구조적 특징** | 조인 조건과 일반 필터 조건이 `WHERE`에 혼재 | **`ON`(조인 조건)** 과 **`WHERE`(행 선택 조건)** 가 명확히 분리 |
| **실행 단계** | ① `FROM`($T_1 \times T_2$) → ② `WHERE`(조인+필터) → ③ `SELECT` | ① `FROM`(`T1 ⋈ T2`) → ② `WHERE`($\sigma$) → ③ `SELECT`($\Pi$) |
| **관계대수 동치** | $\Pi_{\text{컬럼}}\big(\sigma_{\text{검색}}(\sigma_{\text{조인}}(T_1 \times T_2))\big)$ | $\Pi_{\text{컬럼}}\big(\sigma_{\text{검색}}(T_1 \bowtie_{\text{조인}} T_2)\big)$ |

### 2.2 컬럼 수식(`테이블명.컬럼명`)과 테이블 별칭(Alias)
- **중복 컬럼명 필수 수식**: `Customer`와 `Orders` 모두에 존재하는 `custid`를 그냥 쓰면 `ORA-00918: 열의 정의가 애매합니다` 오류가 발생한다. 반드시 `Customer.custid`, `Orders.custid`처럼 소속 테이블을 밝혀야 한다.
- **비중복 컬럼명**: 한쪽 테이블에만 있는 `name`, `saleprice`는 테이블명을 생략할 수 있으나, 가독성을 위해 별칭을 붙이는 습관이 좋다.
- ⚠ **주의 (Oracle 테이블 별칭 규칙)**: Oracle에서는 컬럼 별칭에는 `AS`를 쓸 수 있지만, **테이블 별칭에는 `AS`를 붙이면 문법 오류(`ORA-00933`)가 발생한다!**
  ```sql
  -- ❌ Oracle 오류: FROM Customer AS Cu, Orders AS Or
  -- ✅ 올바른 작성 (Oracle · MySQL · PostgreSQL · SQLite 모두 호환!)
  SELECT Cu.name, Or1.saleprice
  FROM   Customer Cu INNER JOIN Orders Or1
         ON Cu.custid = Or1.custid;
  ```
  *(※ 교안 슬라이드 15에서는 `Orders Or`로 표기했으나 `OR`은 SQL 예약어이므로 실무/일부 DBMS에서는 `O`, `Ord` 같은 별칭을 쓰는 것이 안전하다!)*

---

## 3. 다양한 조인 5종 완벽 정리

### 3.1 동등 조인 (Equi-Join)
조인 조건식에 **동등 연산자(`=`)** 를 사용하는 가장 일반적인 내부 조인이다.

#### 질의 3-22: 고객과 고객의 주문에 관한 데이터를 고객번호 순으로 정렬하여 보이시오.
```sql
-- Old 구문
SELECT   *
FROM     Customer, Orders
WHERE    Customer.custid = Orders.custid
ORDER BY Customer.custid;

-- ANSI SQL2 구문
SELECT   *
FROM     Customer C INNER JOIN Orders O
         ON C.custid = O.custid
ORDER BY C.custid;
```
- **검산 결과 (10행)**: 박지성(3건), 김연아(2건), 장미란(3건), 추신수(2건). *(주문 이력이 없는 5번 박세리는 내부 조인이므로 결과에서 제외된다.)*

#### 질의 3-23: 고객의 이름과 고객이 주문한 도서의 판매가격을 검색하시오.
```sql
SELECT C.name, O.saleprice
FROM   Customer C INNER JOIN Orders O
       ON C.custid = O.custid;
```
- **검산 결과 (10행)**: 박지성(6000, 21000, 12000), 김연아(8000, 7000), 장미란(6000, 12000, 13000), 추신수(20000, 13000).

#### 질의 3-24: 고객별로 주문한 모든 도서의 총 판매액을 구하고, 고객별로 정렬하시오.
```sql
SELECT   C.name, SUM(O.saleprice) AS 총판매액
FROM     Customer C INNER JOIN Orders O
         ON C.custid = O.custid
GROUP BY C.custid, C.name   -- 💡 동명이인 고객이 합쳐지지 않도록 PK(C.custid)를 함께 그룹핑!
ORDER BY C.name;
```
| `name` | `SUM(saleprice)` |
|---|---:|
| 김연아 | 15,000 |
| 박지성 | 39,000 |
| 장미란 | 31,000 |
| 추신수 | 33,000 |

---

### 3.2 자연 조인 (`NATURAL JOIN`)과 `USING` 절
- **자연 조인(`NATURAL JOIN`)**: 조인 조건식 없이 두 테이블에서 **이름과 데이터 타입이 동일한 모든 컬럼**을 자동으로 동등 조인하며, 중복된 조인 컬럼을 결과에서 하나로 통합한다.
  ```sql
  -- 질의 3-23의 자연 조인 버전
  SELECT name, saleprice
  FROM   Customer NATURAL JOIN Orders;
  ```
- ⚠ **자연 조인의 치명적 단점 (실무 비권장!)**:
  1. 이름만 같은 모든 컬럼이 의도치 않게 자동 조인된다(예: 나중에 두 테이블에 `created_at` 컬럼을 추가하면 기존 쿼리가 깨지거나 0건이 됨).
  2. 이름이 같은데 데이터 타입이 다르면 에러 발생.
  3. **조인 기준 컬럼에 테이블명/별칭을 붙이면 오류(`ORA-25155`)** 가 발생한다.
- **대안 — `USING` 절**: 동일 이름 컬럼 중 **조인에 쓸 컬럼만 명시적으로 지정**한다. 역시 `USING` 안의 컬럼에는 별칭을 붙일 수 없다.
  ```sql
  -- 질의 3-23의 USING 버전
  SELECT name, saleprice
  FROM   Customer JOIN Orders USING (custid);
  ```

---

### 3.3 비동등 조인 (Non-Equi Join) & 3.4 자체 조인 (Self Join) ★

![비동등 조인 & 자체 조인 동작 원리](images/3-2-non-equi-and-self-join.svg)

#### (1) 비동등 조인 (Non-Equi Join)
`=` 외의 비교 연산자(`>`, `<`, `>=`, `<=`, `BETWEEN`)를 조인 조건으로 사용하는 조인이다.

- **교안 질의 (슬라이드 20)**: *"사무소의 `target`보다 큰 `quota`를 가진 영업사원의 이름과 도시를 검색하시오 (근무 사무소와 무관)."*
  ```sql
  SELECT s.name, o.city
  FROM   Salesreps s JOIN Offices o
         ON s.quota > o.target;   -- 💡 교안 슬라이드 20의 'targert'는 'target'의 오타
  ```
  - **검산 결과 (4행)**: `('박순이', '구미')`, `('박순이', '김천')`, `('박순이', '대구')`, `('김석태', '대구')`. (`홍길동` 10,000은 모든 사무소 target보다 작아 탈락.)
- **실무 대표 활용**: 사원의 급여(`emp.sal`)가 어느 등급 구간(`salgrade.losal ~ hisal`)에 속하는지 매칭할 때 `ON e.sal BETWEEN s.losal AND s.hisal`.

#### (2) 자체 조인 (Self Join)
한 테이블 내부에 **자기 자신의 기본키를 참조하는 외래키(재귀적·계층적 관계)** 가 있을 때, **자기 자신에게 서로 다른 별칭 2개를 부여해 마치 복제된 두 테이블처럼 조인**하는 기법이다.

- **교안 질의 (슬라이드 21~22)**: *"영업사원의 이름과 자신의 관리자(`manager`) 이름을 구하시오."*
  - `Salesreps`: `(100, 홍길동, mgr=350)`, `(170, 박순이, mgr=200)`, `(320, 김석태, mgr=350)`, `(350, 김연아, mgr=350)`.
  ```sql
  -- ★ 테이블 별칭(Emps, Mgrs) 지정 필수!
  SELECT Emps.name AS 사원명, Mgrs.name AS 관리자명
  FROM   Salesreps Emps INNER JOIN Salesreps Mgrs
         ON Emps.manager = Mgrs.emp_no;
  ```
  - **검산 결과 (3행)**: `('홍길동', '김연아')`, `('김석태', '김연아')`, `('김연아', '김연아')`.
  - ⚠ **박순이(`manager=200`) 누락 포인트**: 사원번호 `200`이 테이블에 없으므로 `INNER JOIN`에서는 박순이가 빠진다. 관리자가 없는 사원(예: CEO 또는 미등록 관리자)까지 모두 출력하려면 아래처럼 **`LEFT OUTER JOIN`** 을 써야 한다(4행: `('박순이', NULL)` 포함).
  ```sql
  SELECT Emps.name AS 사원명, Mgrs.name AS 관리자명
  FROM   Salesreps Emps LEFT OUTER JOIN Salesreps Mgrs
         ON Emps.manager = Mgrs.emp_no;
  ```

---

### 3.5 외부 조인 (Outer Join) — ANSI 표준 vs Oracle `(+)` ★

내부 조인은 조인 조건에 일치하지 않는 튜플(예: 주문이 없는 고객 `박세리`, 외래키가 `NULL`인 행)을 결과에서 완전히 누락시킨다. **외부 조인(Outer Join)** 은 이 **정보 유실을 방지**하여, 매칭되는 상대 튜플이 없더라도 빈 속성을 **`NULL`** 로 채워 결과를 보존한다.

![SQL 조인 7종 벤다이어그램 치트시트 & 외부 조인(ANSI vs Oracle (+))](images/3-2-join-types-venn-cheatsheet.svg)

#### (1) 외부 조인 3종 + 차집합(Excluding) 패턴 비교
| 조인 유형 | 보존 대상 | ANSI SQL2 표준 구문 (`OUTER` 생략 가능) | Oracle 전용 `(+)` 구문 |
|---|---|---|---|
| **LEFT OUTER JOIN** | 왼쪽(`A`) 전체 + 일치하는 `B` | `FROM A LEFT OUTER JOIN B ON A.k = B.k` | `FROM A, B WHERE A.k = B.k(+)` |
| **RIGHT OUTER JOIN** | 오른쪽(`B`) 전체 + 일치하는 `A` | `FROM A RIGHT OUTER JOIN B ON A.k = B.k` | `FROM A, B WHERE A.k(+) = B.k` |
| **FULL OUTER JOIN** | 양쪽(`A`, `B`) 전체 | `FROM A FULL OUTER JOIN B ON A.k = B.k` | ❌ **`(+)` 양쪽 동시 불가!** (`LEFT` `UNION` `RIGHT` 또는 ANSI 사용) |
| **LEFT EXCLUDING ($A - B$)** ★ | `A`에만 있고 `B`에 없는 행 | `FROM A LEFT JOIN B ON A.k = B.k WHERE B.k IS NULL` | `FROM A, B WHERE A.k = B.k(+) AND B.k IS NULL` |
| **RIGHT EXCLUDING ($B - A$)** | `B`에만 있고 `A`에 없는 행 | `FROM A RIGHT JOIN B ON A.k = B.k WHERE A.k IS NULL` | `FROM A, B WHERE A.k(+) = B.k AND A.k IS NULL` |
| **FULL EXCLUDING** | 양쪽 중 한쪽에만 있는 행 | `FROM A FULL JOIN B ON A.k = B.k WHERE A.k IS NULL OR B.k IS NULL` | ANSI 사용 권장 |

> 💡 **Oracle `(+)` 기호 암기 공식**: **"`NULL`을 억지로 채워줘야 하는 부족한 쪽에 `(+)`를 붙인다!"**
> - `Customer LEFT OUTER JOIN Orders`에서는 `Orders` 쪽에 박세리 주문이 부족하므로 **`Customer.custid = Orders.custid(+)`** 로 작성한다.

#### 질의 3-27: 도서를 구매하지 않은 고객을 포함하여 고객의 이름과 고객이 주문한 도서의 판매가격을 구하시오.
```sql
-- ANSI SQL2 표준 (권장)
SELECT Customer.name, Orders.saleprice
FROM   Customer LEFT OUTER JOIN Orders
       ON Customer.custid = Orders.custid;

-- Oracle 전용 (+) 구문 (동일 결과)
SELECT Customer.name, Orders.saleprice
FROM   Customer, Orders
WHERE  Customer.custid = Orders.custid(+);
```
- **검산 결과 (11행)**: 기존 내부 조인 10행 + **`('박세리', NULL)` 1행 추가!**

#### ★ 외부 조인 2대 치명적 함정 (실무 · 시험 최빈 출제!)

**함정 ①: `LEFT OUTER JOIN`에서 추가 필터 조건을 `ON`에 두느냐 `WHERE`에 두느냐의 극적인 차이!**
*"모든 고객을 표시하되, 10,000원 이상 주문 내역만 함께 보이시오(없으면 `NULL`)."*

```sql
-- ❌ 잘못된 작성 (WHERE 절에 오른쪽 테이블 조건 → NULL >= 10000은 UNKNOWN → 김연아·박세리 탈락!)
-- 검산 결과: 6행 (사실상 INNER JOIN으로 변질됨!)
SELECT C.name, O.saleprice
FROM   Customer C LEFT OUTER JOIN Orders O
       ON C.custid = O.custid
WHERE  O.saleprice >= 10000;

-- ✅ 올바른 작성 (조인 전 필터링 조건을 ON 절에 포함 → 모든 고객 5명 보존!)
-- 검산 결과: 8행 (박지성 2건, 김연아 NULL, 장미란 2건, 추신수 2건, 박세리 NULL!)
SELECT C.name, O.saleprice
FROM   Customer C LEFT OUTER JOIN Orders O
       ON C.custid = O.custid AND O.saleprice >= 10000;
```

**함정 ②: `LEFT OUTER JOIN` 후 `COUNT(*)` vs `COUNT(O.orderid)` 차이!**
- `박세리`는 `('박세리', NULL)`이라는 **1개의 행**으로 남아 있으므로, `GROUP BY C.custid, C.name` 뒤 `COUNT(*)`를 쓰면 미주문 고객 박세리의 주문 건수가 **`1`건**으로 잘못 집계된다!
- 반드시 오른쪽 테이블의 기본키나 `NOT NULL` 컬럼을 지정해 **`COUNT(O.orderid)`** 를 써야 박세리가 **`0`건**으로 정확히 집계된다.

---

## 4. 세 개 이상의 테이블 조인과 옵티마이저 실행 순서 ★

![3개 이상 테이블 조인 및 DBMS 옵티마이저 실행 순서 재정렬](images/3-2-three-table-join-and-optimizer.svg)

### 4.1 `N-1` 조인 조건 법칙

![세 테이블의 행이 이어지는 모습](images/3-2-three-table-row-links.svg)

- 2개 테이블 조인 → 최소 **1개** 조인 조건 필요.
- 3개 테이블 조인 → 최소 **2개** 조인 조건 필요.
- **`N`개 테이블 조인 → 최소 `(N - 1)`개의 조인 조건을 `AND` (또는 연속 `JOIN ... ON`)로 연결**해야 카티션 프로덕트 폭증을 막을 수 있다.

### 4.2 패턴 ① 허브(교차) 테이블 경유: `Customer` — `Orders` — `Book`
`Customer`와 `Book` 사이에는 직접적인 FK가 없으므로, *"고객 이름과 주문 도서 이름"* 을 조회하려면 반드시 중간 연결 테이블 **`Orders`** 를 포함해 3개 테이블을 조인해야 한다.

#### 질의 3-25: 고객의 이름과 고객이 주문한 도서의 이름을 구하시오.
```sql
-- Old 구문
SELECT Customer.name, Book.bookname
FROM   Customer, Orders, Book
WHERE  Customer.custid = Orders.custid    -- 주문-고객 간 연관
  AND  Orders.bookid   = Book.bookid;     -- 주문-도서 간 연관

-- ANSI SQL2 구문 (권장)
SELECT C.name, B.bookname
FROM   Orders O
       INNER JOIN Customer C ON O.custid = C.custid
       INNER JOIN Book     B ON O.bookid = B.bookid;
```
- **검산 결과 (10행)**: `('박지성', '축구의 역사')`, `('박지성', '축구의 이해')`, `('김연아', '피겨 교본')`, `('장미란', '역도 단계별 기술')`, `('추신수', '야구의 추억')`, `('박지성', '축구 아는 여자')`, `('추신수', '야구를 부탁해')`, `('장미란', 'Olympic Champions')`, `('김연아', 'Olympic Champions')`, `('장미란', '야구를 부탁해')`.

#### 질의 3-26: 가격이 20,000원인 도서를 주문한 고객의 이름과 도서의 이름을 구하시오.
```sql
-- Old 구문
SELECT Customer.name, Book.bookname
FROM   Customer, Orders, Book
WHERE  Customer.custid = Orders.custid
  AND  Orders.bookid   = Book.bookid
  AND  Book.price      = 20000;

-- ANSI SQL2 구문 (권장)
SELECT C.name, B.bookname
FROM   Orders O
       INNER JOIN Customer C ON O.custid = C.custid
       INNER JOIN Book     B ON O.bookid = B.bookid
WHERE  B.price = 20000;
```
- **검산 결과 (1행)**: `('추신수', '야구의 추억')`.

### 4.3 패턴 ② 체인(계층) 구조: `Orders` → `Customers` → `Salesreps` (슬라이드 32~33)
- **질의**: *"각 주문의 고객사 이름(`company`), 금액(`sale`), 수주한 영업사원 이름(`name`)을 구하시오."*
```sql
-- ANSI SQL2 표기법
SELECT order_num, company, sale, name
FROM   Orders
       JOIN Customers ON Orders.cust = Customers.cust_no         -- 주문-고객 간 연관
       JOIN Salesreps ON Customers.cust_rep = Salesreps.emp_no;  -- 고객-사원 간 연관
```
- **검산 결과 (3행)**: `(11, '삼성', 3000, '홍길동')`, `(22, '현대', 2000, '박순이')`, `(33, '현대', 3000, '박순이')`.

### 4.4 ★ 강의 핵심 심화: 내가 작성한 SQL 순서 ≠ 실제 조인 실행 순서
- 논리적 개념만 보면 `FROM Customer, Orders, Book`은 $5 \times 10 \times 10 = 500$행의 거대한 곱집합을 만든 뒤 `WHERE`로 걸러내는 것처럼 보인다.
- 그러나 실제 **DBMS 쿼리 옵티마이저(Query Optimizer)** 는 **중간 결과 테이블의 크기가 작을수록 메모리·디스크 I/O 비용이 줄어든다**는 원리에 따라, 조인의 교환법칙·결합법칙을 이용해 실행 계획을 스스로 재정렬한다!
- 예컨대 질의 3-26에서는:
  1. 먼저 `Book`에서 `price = 20000` 조건을 푸시다운해 **1행(`bookid=7`)** 으로 줄이고,
  2. 이 1행을 `Orders`와 조인해 **1행(`orderid=5, custid=4`)** 만 추출한 뒤,
  3. 마지막으로 `Customer`와 조인해 **1행(`추신수`)** 을 완성한다. (중간 최대 크기 **500행 → 1행**!)
- SQL Developer에서 쿼리를 선택한 뒤 **`F10`(설명 계획)** 을 누르면 오라클 옵티마이저가 결정한 실제 조인 순서를 직접 확인할 수 있다.

---

## 5. 실전 SQL 작성 연습문제 (자가 점검)

모든 문제는 `setup/(환경) demo_madang.sql` 데이터로 실행 결과가 검산되었다.

<details>
<summary><strong>문제 1.</strong> 한 번도 판매되지 않은 도서의 도서번호와 도서이름을 <code>LEFT OUTER JOIN</code>(Excluding 패턴)으로 검색하시오.</summary>

```sql
SELECT   B.bookid, B.bookname
FROM     Book B LEFT OUTER JOIN Orders O
         ON B.bookid = O.bookid
WHERE    O.bookid IS NULL
ORDER BY B.bookid;
```
- **검산 결과 (2행)**: `(4, '골프 바이블')`, `(9, '올림픽 이야기')`.
</details>

<details>
<summary><strong>문제 2.</strong> 도서를 한 번도 구매하지 않은 고객까지 포함하여, 모든 고객의 이름, 주문 건수, 총 구매액(구매 이력이 없으면 <code>0</code>)을 총 구매액 내림차순으로 구하시오. (<code>COUNT(*)</code> 함정에 주의!)</summary>

```sql
-- ANSI 표준 (Oracle에서는 COALESCE 대신 NVL 사용 가능)
SELECT   C.name,
         COUNT(O.orderid)              AS 주문건수,
         COALESCE(SUM(O.saleprice), 0) AS 총구매액
FROM     Customer C LEFT OUTER JOIN Orders O
         ON C.custid = O.custid
GROUP BY C.custid, C.name
ORDER BY 총구매액 DESC;
```
- **검산 결과 (5행)**:
  1. `('박지성', 3, 39000)`
  2. `('추신수', 2, 33000)`
  3. `('장미란', 3, 31000)`
  4. `('김연아', 2, 15000)`
  5. `('박세리', 0, 0)` ← `COUNT(*)`를 썼다면 `1`건으로 오답 처리됨!
</details>

<details>
<summary><strong>문제 3.</strong> 정가(<code>Book.price</code>)보다 할인된 가격(<code>Orders.saleprice</code>)으로 판매된 주문에 대해 주문번호, 고객이름, 도서이름, 정가, 판매가, 할인액(<code>정가 - 판매가</code>)을 할인액 내림차순·주문번호 오름차순으로 검색하시오.</summary>

```sql
SELECT   O.orderid, C.name, B.bookname,
         B.price, O.saleprice, (B.price - O.saleprice) AS 할인액
FROM     Orders O
         INNER JOIN Customer C ON O.custid = C.custid
         INNER JOIN Book     B ON O.bookid = B.bookid
WHERE    B.price > O.saleprice
ORDER BY 할인액 DESC, O.orderid ASC;
```
- **검산 결과 (5행)**:
  1. `(9, '김연아', 'Olympic Champions', 13000, 7000, 6000)`
  2. `(1, '박지성', '축구의 역사', 7000, 6000, 1000)`
  3. `(2, '박지성', '축구의 이해', 22000, 21000, 1000)`
  4. `(6, '박지성', '축구 아는 여자', 13000, 12000, 1000)`
  5. `(8, '장미란', 'Olympic Champions', 13000, 12000, 1000)`
</details>

<details>
<summary><strong>문제 4.</strong> 다음 Oracle 전용 <code>(+)</code> 구문을 ANSI SQL2 표준 구문으로 변환하시오.<br><code>SELECT B.bookname, O.orderdate FROM Book B, Orders O WHERE B.bookid = O.bookid(+);</code></summary>

```sql
-- 오른쪽(Orders)에 (+)가 붙어 있으므로 왼쪽(Book) 전체를 보존하는 LEFT OUTER JOIN!
SELECT B.bookname, O.orderdate
FROM   Book B LEFT OUTER JOIN Orders O
       ON B.bookid = O.bookid;
```
- **해설**: `Orders` 쪽에 `(+)`가 있으므로 미판매 도서(`골프 바이블`, `올림픽 이야기`)도 `orderdate = NULL`로 보존되어 총 12행(주문 10행 + 미판매 도서 2행)이 반환된다.
</details>

<details>
<summary><strong>문제 5.</strong> 다음 두 쿼리의 결과 행 수 차이를 설명하시오.<br>
(A) <code>SELECT C.name, O.saleprice FROM Customer C LEFT JOIN Orders O ON C.custid = O.custid WHERE O.saleprice &gt;= 10000;</code><br>
(B) <code>SELECT C.name, O.saleprice FROM Customer C LEFT JOIN Orders O ON C.custid = O.custid AND O.saleprice &gt;= 10000;</code></summary>

- **(A) 6행**: `LEFT JOIN` 이후 `WHERE` 절에서 `O.saleprice >= 10000`을 검사하므로, `O.saleprice`가 `NULL`인 박세리와 10,000원 미만만 주문한 김연아가 모두 탈락하여 사실상 `INNER JOIN`과 동일해진다.
- **(B) 8행**: 조인 조건(`ON`) 안에서 `O.saleprice >= 10000`인 주문만 결합하고, 조건에 맞는 주문이 없는 고객(김연아, 박세리)도 왼쪽 테이블 보존 원칙에 따라 `saleprice = NULL`로 결과에 남는다.
</details>

<details>
<summary><strong>문제 6.</strong> <code>Salesreps</code> 테이블에서 <code>NATURAL JOIN</code> 대신 <code>INNER JOIN ... ON</code>을 실무에서 권장하는 이유와, <code>SELF JOIN</code>에서 별칭을 생략하면 안 되는 이유를 설명하시오.</summary>

1. **`NATURAL JOIN` 비권장 이유**: 조인 컬럼을 명시하지 않고 이름이 같은 모든 컬럼을 암묵적으로 조인하므로, 추후 테이블에 동일 이름의 컬럼(예: `updated_at`, `memo`)이 추가되면 기존 쿼리의 의미가 예고 없이 변하거나 결과가 0건이 되는 심각한 버그를 유발한다.
2. **`SELF JOIN` 별칭 필수 이유**: 동일한 테이블이 `FROM` 절에 두 번 등장하므로, 별칭(`Emps`, `Mgrs`)을 부여하지 않으면 어느 쪽의 `manager`와 어느 쪽의 `emp_no`를 비교하는지 DBMS가 구별할 수 없어 구문 오류(`ORA-00918`)가 발생한다.
</details>

---

[🏠 데이터베이스](../README.md) · [◀ 3-1. 단일 테이블 검색](3-1-sql-single-table-select.md) · [다음: 4주차 SQL 고급과 서브쿼리 ▶](../week04-sql-subquery/README.md)
