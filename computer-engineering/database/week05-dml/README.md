[🏠 데이터베이스](../README.md) · [◀ 4주차](../week04-sql-subquery/README.md) · [6주차 ▶](../week06-ddl/README.md)

---

# 5주차: SQL 기초 — 데이터 조작어(DML: INSERT · UPDATE · DELETE)

> **교재**: 『오라클로 배우는 데이터베이스 개론과 실습 2판』 Chapter 03-4 (데이터 조작어)  
> **표시 범례**: ★ 핵심 / 시험 빈출 · ⚠ **주의** 실수·오류 빈발 · 💡 **참고** 심화·실무 팁 · ✅ 올바른 예 / ❌ 잘못된 예

---

## 1. 데이터 조작어(DML)의 개념과 위치

SQL은 기능에 따라 **DDL(정의어)**, **DML(조작어)**, **DCL(제어어)**로 나뉜다. DDL이 테이블 자체의 뼈대(스키마)를 생성·변경·삭제한다면, **DML(Data Manipulation Language)**은 이미 만들어진 테이블 안의 **튜플(행) 단위 데이터를 검색(`SELECT`)·삽입(`INSERT`)·수정(`UPDATE`)·삭제(`DELETE`)**한다.

![SQL 기능별 분류와 데이터 조작어 DML의 역할](images/sql-sublanguages-dml.svg)

> ★ **왜 `SELECT`를 먼저 배운 뒤에 `UPDATE`/`DELETE`를 배우는가?**  
> `UPDATE`와 `DELETE`는 먼저 **`WHERE` 절로 대상 튜플을 정확히 검색(선택)**한 뒤에 값을 바꾸거나 지운다. 따라서 3~4주차의 `SELECT`와 서브쿼리를 정확히 이해해야 원하는 행만 안전하게 수정·삭제할 수 있다.

---

## 2. `INSERT` 문 — 튜플 삽입

테이블에 새로운 튜플(행)을 추가하는 명령이다.

![INSERT 문 3가지 삽입 패턴](images/insert-modes.svg)

### 2.1 기본 문법과 3가지 삽입 패턴

```sql
-- 기본 형식
INSERT INTO 테이블이름 [(속성리스트)]
VALUES (값리스트);
```

1. **전체 컬럼 삽입 (컬럼 목록 명시 또는 생략)**
   - 컬럼 목록을 생략하면 테이블 정의(`CREATE TABLE`) 순서대로 **모든 컬럼의 값을 빠짐없이** 입력해야 한다.
   - 실무에서는 향후 테이블에 컬럼이 추가될 때의 오류를 막기 위해 **속성 리스트를 명시하는 습관**이 안전하다.

   #### [질의 3-44] `Book` 테이블에 새로운 도서 `'스포츠 의학'`을 삽입하시오. (출판사: `'한솔의학서적'`, 가격: `90000`, `bookid`: `11`)
   ```sql
   INSERT INTO Book(bookid, bookname, publisher, price)
   VALUES (11, '스포츠 의학', '한솔의학서적', 90000);
   ```
   - 삽입 결과 확인 (`SELECT * FROM Book WHERE bookid = 11;`):
     | bookid | bookname | publisher | price |
     | :---: | :--- | :--- | :---: |
     | 11 | 스포츠 의학 | 한솔의학서적 | 90000 |

2. **일부 컬럼 지정 삽입 (생략 컬럼 → `DEFAULT` 또는 `NULL`)**
   - 입력할 컬럼 순서는 테이블 원래 순서와 달라도 되며, `VALUES`의 값 순서와 **1:1로 개수와 데이터 타입만 일치**하면 된다.
   - 생략된 컬럼에는 `DEFAULT`가 설정되어 있으면 기본값이, 그렇지 않으면 **`NULL`**이 저장된다.
   - ⚠ **주의**: **`PRIMARY KEY` 또는 `NOT NULL` 제약이 걸린 컬럼을 생략하면 무결성 위반 오류**가 발생한다.

   #### [질의 3-45] `Book` 테이블에 `'스포츠 의학'`(`bookid = 14`, `'한솔의학서적'`)을 가격 미정(`NULL`)으로 삽입하시오.
   ```sql
   INSERT INTO Book(bookid, bookname, publisher)
   VALUES (14, '스포츠 의학', '한솔의학서적');
   ```
   | bookid | bookname | publisher | price |
   | :---: | :--- | :--- | :---: |
   | 14 | 스포츠 의학 | 한솔의학서적 | *(NULL)* |

3. **대량 삽입 (Bulk Insert — `INSERT INTO ... SELECT`) ★**
   - 한 테이블의 조회 결과를 다른 테이블로 **한꺼번에 여러 행 복사**할 때 사용한다.
   - **`VALUES` 키워드를 절대 쓰지 않는다!**

   #### [질의 3-46] 수입 도서 목록(`Imported_Book`)을 `Book` 테이블에 모두 삽입하시오.
   ```sql
   INSERT INTO Book(bookid, bookname, price, publisher)
   SELECT bookid, bookname, price, publisher
   FROM   Imported_Book;
   ```
   - **핵심 체크**: `INSERT INTO Book(bookid, bookname, price, publisher)`의 컬럼 순서와 `SELECT`의 컬럼 순서·데이터 타입이 정확히 일치해야 한다.
   - 검산 결과 추가된 2행:
     | bookid | bookname | publisher | price |
     | :---: | :--- | :--- | :---: |
     | 21 | Zen Golf | Pearson | 12000 |
     | 22 | Soccer Skills | Human Kinetics | 15000 |

---

## 3. DML과 트랜잭션: `COMMIT` 과 `ROLLBACK` ★

`INSERT`, `UPDATE`, `DELETE` 같은 DML 명령을 실행하더라도 Oracle에서는 **즉시 물리 디스크에 확정 저장되지 않고, 현재 세션의 메모리 버퍼에만 임시 반영**된다.

![DML 트랜잭션 흐름: 세션 버퍼, COMMIT, ROLLBACK](images/dml-transaction-commit-rollback.svg)

| 명령 / 아이콘 | 단축키 (SQL Developer) | 동작 내용 | 주의사항 |
| :--- | :---: | :--- | :--- |
| **`COMMIT;`** | `F11` (초록 체크 아이콘) | 임시 변경 사항을 **디스크에 영구 저장**하고 트랜잭션 종료 | **한 번 `COMMIT`하면 `ROLLBACK`으로 되돌릴 수 없다!** |
| **`ROLLBACK;`** | `F12` (빨간 되돌리기 아이콘) | 마지막 `COMMIT` 직후 상태로 **모든 미확정 변경 취소** | `WHERE` 절을 빼먹고 전체 데이터를 날렸을 때 구출하는 생명줄 |

> ⚠ **주의 — DDL 실행 시 암묵적 자동 커밋(Implicit Auto-Commit) & DBMS별 기본 설정 차이**  
> - **Oracle / SQL Developer**: 기본값이 `Auto-Commit OFF`이므로 DML 후 반드시 `COMMIT;`을 해야 다른 세션(예: Java 웹 앱)에서 변경된 데이터를 볼 수 있다. 단, **`CREATE`, `ALTER`, `DROP` 같은 DDL을 실행하면 직전까지 미커밋된 DML까지 자동으로 `COMMIT`**되므로 주의한다.
> - **MySQL / JDBC 기본 Connection**: 기본값이 `Auto-Commit ON`이므로 한 문장마다 즉시 커밋된다. 트랜잭션으로 묶으려면 `SET autocommit = 0;` 또는 `START TRANSACTION;` / `conn.setAutoCommit(false)`를 명시해야 한다.

---

## 4. `UPDATE` 문 — 튜플 값 수정

조건을 만족하는 튜플을 찾아 지정한 컬럼의 값을 새 값(또는 연산식·서브쿼리 결과)으로 변경하는 명령이다.

![UPDATE 문 실행 순서와 서브쿼리 기반 수정](images/update-execution-flow.svg)

### 4.1 기본 형식과 실행 순서

```sql
UPDATE 테이블이름
SET    속성이름1 = 값1 [, 속성이름2 = 값2, ...]
[WHERE <검색조건>];
```

- **논리적 실행 순서 (4단계)**:
  1. `UPDATE` 대상 테이블 읽기
  2. `WHERE` 조건 검사 (서브쿼리가 있으면 실행)
  3. 조건을 만족하는 수정 대상 튜플 선택
  4. 선택된 튜플에 대해 `SET` 절 수행 (값 변경)

#### [질의 3-47] `Customer` 테이블에서 고객번호가 5인 고객의 주소를 `'대한민국 부산'`으로 변경하시오.
```sql
UPDATE Customer
SET    address = '대한민국 부산'
WHERE  custid = 5;
```
- 결과 확인 (`SELECT * FROM Customer WHERE custid = 5;`): `(5, '박세리', '대한민국 부산', NULL)`.

#### 연산식을 이용한 일괄 수정 (`WHERE` 생략 주의!)
```sql
-- 모든 도서의 가격을 5% 인하
UPDATE Book
SET    price = price * 0.95;
```
> ⚠ **주의 — `WHERE` 절 누락 사고 방지 원칙**  
> `UPDATE`나 `DELETE`에서 `WHERE` 절을 생략하면 **테이블의 모든 행이 일괄 수정·삭제**된다. 실무에서는 반드시 **동일한 `WHERE` 조건으로 `SELECT`를 먼저 실행**해 대상 행 수를 눈으로 확인한 뒤 `UPDATE`/`DELETE`를 수행한다.

### 4.2 서브쿼리를 이용한 `UPDATE` (비상관 vs 상관) ★

#### 1) 비상관 서브쿼리 기반 `UPDATE` (서브쿼리 1회 실행)
- **[질의 3-48] `Customer` 테이블에서 박세리 고객의 주소를 김연아 고객의 주소로 변경하시오.**
  ```sql
  UPDATE Customer
  SET    address = (SELECT address
                    FROM   Customer
                    WHERE  name = '김연아')
  WHERE  name = '박세리';
  ```
  - 결과: `박세리`의 주소가 `'대한민국 서울'`로 변경된다.

- **[교안 슬라이드 15] 가격이 가장 낮은 도서의 가격을 가장 높은 도서의 가격으로 변경하시오.**
  ```sql
  UPDATE Book
  SET    price = (SELECT MAX(price) FROM Book)
  WHERE  price = (SELECT MIN(price) FROM Book);
  ```
  - 검산 결과: 최저가 도서 `bookid = 6 ('역도 단계별 기술', 6000원)` → 최고가 **`35000`원**으로 갱신된다.

> 💡 **참고 — Oracle vs MySQL 동일 테이블 서브쿼리 `UPDATE` 차이**  
> Oracle과 SQLite에서는 위처럼 `UPDATE Book` 안에서 `FROM Book` 서브쿼리를 바로 쓸 수 있다. 반면 **MySQL**에서는 수정 대상 테이블을 `WHERE`/`SET` 서브쿼리에서 직접 조회하면 `Error 1093: You can't specify target table 'Book' for update in FROM clause` 오류가 발생하므로, **`(SELECT mx FROM (SELECT MAX(price) AS mx FROM Book) t)`**처럼 인라인 뷰로 한 번 감싸야 한다.

#### 2) 상관 서브쿼리 기반 `UPDATE` (대상 튜플마다 반복 실행)
- **[교안 슬라이드 16] 다음 SQL의 의미를 해석하고 실행 순서를 추적하시오.**
  ```sql
  UPDATE orders od
  SET    price = (SELECT AVG(price)
                  FROM   orders
                  WHERE  custid = od.custid)
  WHERE  custid IN (SELECT custid
                    FROM   customer
                    WHERE  grade = 'VIP');
  ```
  - **의미**: 등급이 `'VIP'`인 고객들의 모든 주문 가격(`price`)을 **해당 고객 본인의 평균 주문 가격**으로 일괄 변경한다.
  - **5단계 실행 순서**: ① `orders` 테이블 읽기 → ② `WHERE`의 비상관 서브쿼리(VIP 고객 목록) 1회 실행 → ③ `WHERE` 조건 평가로 VIP 고객의 주문 튜플만 확정 → ④ **확정된 대상 튜플마다** `od.custid`를 넘겨 `SET` 상관 서브쿼리 반복 실행 → ⑤ `UPDATE` 반영.

---

## 5. `DELETE` 문 — 튜플 삭제

테이블에 저장된 기존 튜플을 삭제하는 명령이다. (`DELETE`는 테이블 안의 **데이터만** 지우며, 테이블 구조 자체는 유지된다.)

![DELETE 문 실행 순서와 외래키 참조 무결성 위반 시나리오](images/delete-fk-integrity.svg)

### 5.1 기본 형식과 실행 순서

```sql
DELETE FROM 테이블이름
[WHERE <검색조건>];
```
- **논리적 실행 순서 (3단계)**: ① `FROM`(삭제 대상 테이블 읽기) → ② `WHERE`(삭제할 튜플 선택) → ③ 선택된 튜플 삭제.
- `WHERE` 절을 생략하면 **테이블의 모든 튜플이 삭제**된다. (단, DDL인 `DROP TABLE`과 달리 빈 테이블 구조는 남고 `ROLLBACK` 가능)

### 5.2 참조 무결성(FK)과 삭제 가능 여부 ★

#### [질의 3-49] `Customer` 테이블에서 고객번호가 5인 고객을 삭제하시오.
```sql
DELETE FROM Customer
WHERE  custid = 5;
```
- **결과**: ✅ **성공** (남은 고객 4명). `custid = 5 (박세리)`는 자식 테이블 `Orders`에서 한 번도 참조되지 않았기 때문이다.

#### [질의 3-50] 모든 고객을 삭제하시오.
```sql
DELETE FROM Customer;
```
- **결과**: ❌ **오류 발생!**
  ```text
  ORA-02292: 무결성 제약조건(C##MADANG.SYS_C007371)이 위배되었습니다- 자식 레코드가 발견되었습니다
  ```
- **원인**: `Orders.custid`가 `Customer.custid`를 외래키(FK)로 참조하고 있으며(`custid ∈ {1, 2, 3, 4}`), 기본 삭제 규칙이 `RESTRICT`(자식 존재 시 삭제 거부)이기 때문이다.
- **해결 방법**: 자식 테이블(`Orders`)의 관련 행을 먼저 삭제한 뒤 부모 테이블(`Customer`)을 삭제하거나, 테이블 설계 시 `ON DELETE CASCADE` / `ON DELETE SET NULL` 옵션을 설정한다([6주차 DDL](../week06-ddl/README.md) 참조).

### 5.3 서브쿼리를 이용한 `DELETE` (비상관 vs 상관)

![비상관 부속질의를 이용한 삭제 (예제 5-33)](images/delete-with-subquery.svg)

#### 1) 비상관 서브쿼리 `DELETE` ([예제 5-33] 수강자가 2명 미만인 과목 정보 삭제)
```sql
DELETE FROM 과목
WHERE  과목번호 IN (SELECT 과목번호
                    FROM   수강
                    GROUP BY 과목번호
                    HAVING COUNT(*) < 2);
```
- **실행 검산**:
  - `수강` 테이블의 과목별 수강자 수: `c001(2명)`, `c002(3명)`, **`c003(1명)`**, **`c004(1명)`**, `c005(2명)`.
  - `HAVING COUNT(*) < 2` 결과: `{ 'c003', 'c004' }` → `과목` 테이블에서 `모바일웹(c003)`, `철학개론(c004)` 삭제, `c001, c002, c005` 3과목 유지.

> 💡 **참고 — 수강자가 '0명'인 과목은 왜 위 쿼리에 잡히지 않을까?**  
> `수강` 테이블에 아예 행이 없는 과목(0명)은 `GROUP BY 과목번호` 결과에 등장하지 않는다! 수강자 0명 과목까지 모두 폐강 처리하려면 `WHERE 과목번호 NOT IN (SELECT 과목번호 FROM 수강 GROUP BY 과목번호 HAVING COUNT(*) >= 2)` 또는 상관 서브쿼리 `WHERE (SELECT COUNT(*) FROM 수강 WHERE 수강.과목번호 = 과목.과목번호) < 2`로 작성해야 정확하다.

#### 2) 상관 서브쿼리 `DELETE` ([교안 슬라이드 20] 고객별 평균보다 비싼 주문 삭제)
```sql
DELETE FROM orders od
WHERE  price > (SELECT AVG(price)
                FROM   orders
                WHERE  custid = od.custid);
```
- **실행 순서 (4단계)**: ① `FROM` (`orders` 읽기) → ② 각 튜플마다 `od.custid`를 넘겨 해당 고객의 평균 `price` 계산 및 조건 검사 → ③ `TRUE`인 튜플 선택 → ④ 선택된 튜플 삭제.
- **강의 필기 데이터 트레이스 검산**:
  - 고객 1 주문: `(1, 1000)`, `(1, 2000)`, `(1, 3000)` → 평균 `2000` → 초과 행 **`(1, 3000)` 삭제**, 2건 유지.
  - 고객 2 주문: `(2, 1000)`, `(2, 2000)` → 평균 `1500` → 초과 행 **`(2, 2000)` 삭제**, 1건 유지.
  - 최종 잔여 행: `(1, 1000)`, `(1, 2000)`, `(2, 1000)` (3건).

---

## 6. Oracle vs ANSI SQL / MySQL DML 차이 요약

| 항목 | Oracle | MySQL / MariaDB | SQLite |
| :--- | :--- | :--- | :--- |
| **`DELETE`의 `FROM` 키워드** | 생략 가능 (`DELETE Customer;`) | 필수 (`DELETE FROM`) | 필수 (`DELETE FROM`) |
| **다중 행 `INSERT`** | `INSERT ALL INTO ... SELECT 1 FROM DUAL` (23ai부터 `VALUES (...), (...)` 지원) | `INSERT INTO T VALUES (...), (...);` | `INSERT INTO T VALUES (...), (...);` |
| **동일 테이블 서브쿼리 `UPDATE`/`DELETE`** | 직접 허용 | 에러 1093 → 인라인 뷰 래핑 필요 | 직접 허용 |
| **기본 `Auto-Commit`** | `OFF` (명시적 `COMMIT` 필요) | `ON` (세션별 즉시 커밋) | `ON` (트랜잭션 블록 외) |

---

## 7. 타 과목 연계

- **융합프로젝트 2주차 ([2-1-jdbc-programming.md](../../convergence-project/week02-jdbc-mvc/2-1-jdbc-programming.md))**: `SELECT`는 `executeQuery()`로 `ResultSet`을 반환하지만, `INSERT`·`UPDATE`·`DELETE`는 **`executeUpdate()`**로 실행하며 **영향받은 행의 개수(`int`)**를 반환한다.
- **융합프로젝트 3주차 ([3-2-transaction-and-sql-exception.md](../../convergence-project/week03-dbcp-transaction/3-2-transaction-and-sql-exception.md))**: 계좌 이체처럼 여러 `UPDATE`를 하나의 논리적 작업 단위로 묶을 때 `conn.setAutoCommit(false)` → 정상 시 `conn.commit()` → `SQLException` 발생 시 `conn.rollback()` 패턴으로 원자성(Atomicity)을 보장한다.
- **융합프로젝트 5주차 ([5-1-mybatis.md](../../convergence-project/week05-mybatis/5-1-mybatis.md))**: MyBatis에서는 `<insert>`, `<update>`, `<delete>` 태그로 DML을 매핑하고 `#{변수}` 바인딩으로 SQL Injection을 차단한다.

---

## 8. 교안 연습문제 풀이 (슬라이드 21 전 문항 `sqlite3` 검산)

<details>
<summary><strong>연습문제 1.</strong> 마당서점 심화 SELECT 질의 (1)~(3) 정답 및 검산 결과</summary>

**(1) 박지성이 구매한 도서의 출판사와 같은 출판사에서 도서를 구매한 고객의 이름**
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
- **검산 결과**: **`김연아`**, **`장미란`** (박지성 본인 포함 시 `박지성, 김연아, 장미란`).

**(2) 두 개 이상의 서로 다른 출판사에서 도서를 구매한 고객의 이름**
```sql
-- 상관 서브쿼리 풀이
SELECT c.name
FROM   Customer c
WHERE  (SELECT COUNT(DISTINCT b.publisher)
        FROM   Orders o
               JOIN Book b ON o.bookid = b.bookid
        WHERE  o.custid = c.custid) >= 2;

-- GROUP BY + HAVING 풀이
SELECT c.name
FROM   Customer c
       JOIN Orders o ON c.custid = o.custid
       JOIN Book   b ON o.bookid = b.bookid
GROUP BY c.custid, c.name
HAVING COUNT(DISTINCT b.publisher) >= 2;
```
- **검산 결과**: `박지성`(3개사), `김연아`(2개사), `장미란`(3개사) → **`박지성`, `김연아`, `장미란`** (추신수는 `이상미디어` 1개사만 2권 구매하여 제외!).

**(3) 전체 고객의 30% 이상이 구매한 도서**
```sql
SELECT b.bookname
FROM   Book b
WHERE  (SELECT COUNT(DISTINCT o.custid)
        FROM   Orders o
        WHERE  o.bookid = b.bookid) >= 0.3 * (SELECT COUNT(*) FROM Customer);
```
- **검산 결과**: 전체 고객 5명의 30% = `1.5`명 이상 → 서로 다른 고객 2명 이상이 구매한 도서 **`야구를 부탁해`**(2명: 추신수·장미란), **`Olympic Champions`**(2명: 장미란·김연아).

</details>

<details>
<summary><strong>연습문제 2.</strong> 마당서점 DML 질의 (1)~(4) 정답 및 무결성 분석</summary>

**(1) 새로운 도서 (`'스포츠 세계'`, `'대한미디어'`, `10000`원)가 마당서점에 입고되었다. 삽입이 안 될 경우 필요한 데이터가 더 있는지 찾아보자.**
- **원인 분석**: `Book` 테이블의 기본키(PK)인 **`bookid` 값이 주어지지 않았다!** PK는 `NOT NULL + UNIQUE`이므로 `bookid` 없이 삽입하면 `ORA-01400: NULL을 ("BOOK"."BOOKID") 안에 삽입할 수 없습니다` 오류가 발생한다.
- **해결 SQL** (기존 최대 `bookid` 다음 번호인 `11` 부여):
  ```sql
  INSERT INTO Book(bookid, bookname, publisher, price)
  VALUES (11, '스포츠 세계', '대한미디어', 10000);
  ```

**(2) `'삼성당'`에서 출판한 도서를 삭제해야 한다.**
```sql
DELETE FROM Book
WHERE  publisher = '삼성당';
```
- **검산 결과**: ✅ **1행 정상 삭제** (`bookid = 9`, `'올림픽 이야기'`). `Orders` 테이블에서 `bookid = 9`를 참조하는 주문 레코드가 없기 때문이다.

**(3) `'이상미디어'`에서 출판한 도서를 삭제해야 한다. 삭제가 안 될 경우 원인을 생각해보자.**
```sql
DELETE FROM Book
WHERE  publisher = '이상미디어';
```
- **검산 결과**: ❌ **삭제 실패 (`ORA-02292` / `FOREIGN KEY constraint failed`)**.
- **원인**: `'이상미디어'` 출판 도서인 `bookid = 7 ('야구의 추억')`과 `bookid = 8 ('야구를 부탁해')`가 자식 테이블 `Orders`의 주문번호 `5, 7, 10`에서 외래키로 참조되고 있다.
- **해결 순서**: 주문 내역을 먼저 삭제(`DELETE FROM Orders WHERE bookid IN (SELECT bookid FROM Book WHERE publisher = '이상미디어');`)한 뒤 `Book`에서 삭제한다.

**(4) 출판사 `'대한미디어'`가 `'대한출판사'`로 이름을 바꾸었다.**
```sql
UPDATE Book
SET    publisher = '대한출판사'
WHERE  publisher = '대한미디어';
```
- **검산 결과**: ✅ **2행 갱신** (`bookid = 3 축구의 이해`, `bookid = 4 골프 바이블`). `publisher`는 PK나 FK 참조 대상 컬럼이 아니므로 제약 충돌 없이 바로 변경된다.

</details>

<details>
<summary><strong>연습문제 3.</strong> [디버깅] 아래 2개 DML 문장의 잠재적 위험 또는 오류를 진단하시오.</summary>

```sql
-- (A)
UPDATE Customer
SET    phone = '010-1234-5678';

-- (B)
INSERT INTO Book(bookid, bookname, publisher, price)
VALUES (SELECT bookid, bookname, publisher, price FROM Imported_Book);
```

**정답 및 해설**:
- **(A) 위험**: `WHERE` 절이 누락되어 **전체 고객의 전화번호가 동일 번호로 덮어써지는 대참사**가 발생한다. 실수 직후라면 `COMMIT` 전에 즉시 **`ROLLBACK;`**을 실행해 복구하고, `WHERE custid = ...` 조건을 추가한다.
- **(B) 문법 오류**: `INSERT INTO ... SELECT` 대량 삽입 구문에서는 **`VALUES` 키워드와 바깥 괄호를 쓰지 않는다**.
  ```sql
  INSERT INTO Book(bookid, bookname, publisher, price)
  SELECT bookid, bookname, publisher, price FROM Imported_Book;
  ```

</details>

---

[🏠 데이터베이스](../README.md) · [◀ 4주차](../week04-sql-subquery/README.md) · [6주차 ▶](../week06-ddl/README.md)
