[🏠 데이터베이스](../README.md) · [◀ 9-2-2. 제어문 · 커서 · 예외](9-2-2-control-cursor-exception.md) · [10주차 ▶](../week10-data-modeling-1/README.md)

---

# 9-2-3. 사용자 정의 함수와 트리거

## 1. 사용자 정의 함수

사용자가 직접 정의해 DBMS에 저장한 함수이다. `SELECT` 문이나 프로시저 안에서 호출되어 결과를 반환한다.

```sql
CREATE [OR REPLACE] FUNCTION 함수이름 [(파라미터1, ...)]
    RETURN 자료형              -- 반환 자료형. 길이를 지정하지 않는다. 세미콜론 없음
IS
    -- 변수 선언
BEGIN
    -- 쿼리 작성
    RETURN 값;                 -- 실행되면 함수는 즉시 종료된다
END [함수이름];
/
```

### 1.1 ★ 프로시저와 함수의 차이

| 특징 | 프로시저 | 함수 |
| :--- | :--- | :--- |
| **실행** | `EXECUTE` 또는 PL/SQL 안에서 호출. **SQL 문에서 직접 실행할 수 없다** | PL/SQL 안에서 호출. **SQL 문에서 직접 실행할 수 있다** |
| **파라미터** | `IN`, `OUT`, `IN OUT` | `IN`만 사용 |
| **값 반환** | 없을 수도 있고, `OUT`으로 여러 개도 가능 | `RETURN`으로 **반드시 1개** |
| **결과를 받을 변수** | `OUT`이면 반드시 필요 | `SELECT` 문에서는 필요 없음 |

💡 **참고**: 오라클 문법상 함수에도 `OUT`을 선언할 수는 있지만, 그런 함수는 SQL 문에서 호출할 수 없고 함수의 의미에도 어긋난다. 시험과 실무 모두 "함수는 `IN`만"으로 기억한다.

![스칼라 함수와 테이블 함수](images/18-scalar-vs-table-function.svg)

| | 반환 | `SELECT` 절 | `FROM` 절 | `WHERE` 절 |
| :--- | :--- | :---: | :---: | :---: |
| 스칼라 함수 | 값 하나 | ✅ | ❌ | ✅ |
| 테이블 함수 | 테이블 하나 | ❌ | ✅ | 서브쿼리의 `FROM` 안에서만 |

### 1.2 [예제 5-6] 스칼라 함수 `find_Interest`

```sql
CREATE OR REPLACE FUNCTION find_Interest(price NUMBER)
    RETURN NUMBER
IS
    interest NUMBER;
BEGIN
    IF price >= 30000 THEN
        interest := price * 0.1;
    ELSE
        interest := price * 0.05;
    END IF;
    RETURN interest;
END;
/

SELECT custid, orderid, saleprice, find_Interest(saleprice) AS interest
FROM   NewOrders;
```

행마다 함수가 한 번씩 호출되어 값 하나를 반환한다. 결과 테이블이 한꺼번에 반환되는 것이 아니다. `SELECT SUM(find_Interest(saleprice)) FROM Orders;`는 앞의 `Interest` 프로시저와 같은 5,900이다.

### 1.3 테이블 함수

여러 행과 열로 이루어진 테이블을 반환하는 함수이다. 연관 배열은 반환할 수 없고 **중첩 테이블이나 VARRAY**만 반환할 수 있다. 오라클은 행을 하나씩 흘려보내는 **파이프라인 테이블 함수**를 지원한다.

| 단계 | 하는 일 | 대응하는 개념 |
| :---: | :--- | :--- |
| ① | `CREATE TYPE … AS OBJECT` | 레코드 (행의 형태) |
| ② | `CREATE TYPE … AS TABLE OF …` | 컬렉션 (테이블의 형태) |
| ③ | `CREATE FUNCTION … RETURN 테이블타입 PIPELINED` | 함수 본문 |
| ④ | `SELECT * FROM TABLE(함수(…))` | 실행 |

#### [예제] 주어진 가격 이상인 도서를 반환하는 `fn_get_book`

```sql
-- ① 행의 형태
CREATE OR REPLACE TYPE type_book AS OBJECT (
    BOOKID   NUMBER,
    BOOKNAME VARCHAR2(30),
    PRICE    NUMBER
);
/
-- ② 테이블의 형태
CREATE OR REPLACE TYPE table_book AS TABLE OF type_book;
/
-- ③ 함수
CREATE OR REPLACE FUNCTION fn_get_book(pri NUMBER)
    RETURN table_book PIPELINED
IS
    v_book type_book;
BEGIN
    FOR rec IN (SELECT bookid, bookname, price
                FROM   NewBook
                WHERE  price >= pri) LOOP
        v_book := type_book(rec.bookid, rec.bookname, rec.price);
        PIPE ROW(v_book);        -- 한 행을 즉시 내보낸다
    END LOOP;
    RETURN;                      -- 값 없이 종료만 한다
END;
/
-- ④ 실행
SELECT * FROM TABLE(fn_get_book(5000));
```

⚠ **주의**: 타입을 다시 만들 때 `type_book`을 참조하는 `table_book`이 있으면 `CREATE OR REPLACE TYPE`이 실패한다(ORA-02303). `DROP TYPE table_book;`을 먼저 실행한다.

### 1.4 함수 삭제

```sql
DROP FUNCTION Fn_Grade;
```

---

## 2. 트리거(Trigger)

데이터베이스에서 **특정 이벤트가 발생하면 자동으로 실행**되는 사용자 정의 프로시저이다. 무결성 제약조건을 유지하거나 업무 규칙을 적용하기 위해 쓴다.

![트리거의 동작](images/19-trigger-operation.svg)

### 2.1 왜 필요한가

`NOT NULL`, `CHECK`, `PRIMARY KEY`, `FOREIGN KEY` 같은 제약조건은 DDL로 정의한다. 그러나 다음과 같은 업무 규칙은 제약조건으로 표현할 수 없으므로 응용 프로그램이나 DBMS(트리거)가 책임져야 한다.

- 신용거래는 한도액을 초과할 수 없다.
- 신용한도액을 5천만 원 이상으로 설정하면 재무책임자에게 통지한다.
- 6개월 이상 처리되지 않은 주문은 취소한다.
- 수주할 때 담당 사원과 부서의 실적을 갱신하고 재고량을 갱신한다.
- 사원의 급여는 직무에 따른 최소 · 최대 급여 범위 안에서 결정한다.

### 2.2 종류

| 종류 | 동작 시점 |
| :--- | :--- |
| **DDL 트리거** | `CREATE`, `ALTER`, `DROP` |
| **DML 트리거** | `INSERT`, `UPDATE`, `DELETE` |
| **`INSTEAD OF` 트리거** | DML 명령 **대신** 동작한다. 주로 뷰에 사용 |
| **시스템 트리거** | `LOGON`, `LOGOFF`, `STARTUP`, `SHUTDOWN`, `SERVERERROR` |
| **단순 트리거** | 문장 실행 전 / 문장 실행 후 / 행 변경 전 / 행 변경 후 중 한 시점 |
| **복합 트리거** | 위 여러 시점을 한 트리거에 작성 |

⚠ **주의**: `SELECT`에는 DML 트리거를 걸 수 없다.

### 2.3 DML 트리거

![DML 트리거의 유형](images/20-trigger-timing-level.svg)

```sql
CREATE [OR REPLACE] TRIGGER 트리거명
{BEFORE | AFTER | INSTEAD OF}                       -- 시점
{INSERT | UPDATE | DELETE} ON 테이블명                 -- 이벤트 (여러 개는 OR로 연결)
[REFERENCING OLD AS old NEW AS new]                 -- 별칭 변경
[FOR EACH ROW]                                      -- 레벨 (생략하면 문장 트리거)
[FOLLOWS 트리거명2, ...]                              -- 실행 순서
[ENABLE | DISABLE]                                  -- 활성화 여부
[WHEN (조건식)]                                      -- 참일 때만 실행
DECLARE
    -- 선언부
BEGIN
    -- 실행부
EXCEPTION
    -- 예외 처리부
END [트리거명];
/
```

| 요소 | 설명 |
| :--- | :--- |
| 시점 | `BEFORE`는 SQL 실행 전, `AFTER`는 실행 후 |
| 이벤트 | `INSERT OR UPDATE`처럼 여러 개를 묶을 수 있다 |
| 레벨 | 생략하면 **문장당 1번**, `FOR EACH ROW`를 쓰면 **영향받은 행마다 1번** |
| `:old` · `:new` | 변경 전 · 후 값. **`FOR EACH ROW`가 있어야** 쓸 수 있다 |
| `WHEN` | 조건식 안에서는 콜론 없이 `old.`, `new.`로 적는다 |

### 2.4 [예제] 5,000원 미만 도서의 삽입을 막는 트리거

```sql
CREATE OR REPLACE TRIGGER Insert_Book
    BEFORE INSERT ON NewBook
    FOR EACH ROW
DECLARE
    LOW_PRICE EXCEPTION;
BEGIN
    IF :new.price < 5000 THEN
        RAISE LOW_PRICE;
    END IF;
EXCEPTION
    WHEN LOW_PRICE THEN
        RAISE_APPLICATION_ERROR(-20000, 'LOW PRICE (5000원 이상 입력)');
END;
/

INSERT INTO NewBook VALUES (31, '데이터베이스', '금오출판사', 2000);    -- ❌ ORA-20000
INSERT INTO NewBook VALUES (31, '데이터베이스', '금오출판사', 10000);   -- ✅ 1행 삽입
```

![Insert_Book 트리거의 실행 경로](images/21-before-insert-check.svg)

### 2.5 `RAISE_APPLICATION_ERROR`

```sql
RAISE_APPLICATION_ERROR(에러코드, '에러 메시지');   -- 에러코드 : -20000 ~ -20999
```

![RAISE와 RAISE_APPLICATION_ERROR의 차이](images/17-raise-vs-application-error.svg)

위 트리거에서 `RAISE LOW_PRICE`만 하고 핸들러가 메시지만 출력했다면 오류가 밖으로 전달되지 않아 2,000원짜리 도서가 **그대로 삽입된다**. 문장을 취소하려면 `RAISE_APPLICATION_ERROR`가 필요하다.

### 2.6 [예제 5-5] 삽입 내용을 기록하는 트리거

```sql
CREATE TABLE Book_log (
    bookid_l    NUMBER,
    bookname_l  VARCHAR2(40),
    publisher_l VARCHAR2(40),
    price_l     NUMBER
);

CREATE OR REPLACE TRIGGER AfterInsertBook
    AFTER INSERT ON NewBook
    FOR EACH ROW
BEGIN
    INSERT INTO Book_log
    VALUES (:new.bookid, :new.bookname, :new.publisher, :new.price);
    DBMS_OUTPUT.PUT_LINE('삽입 투플을 Book_log 테이블에 백업...');
END;
/

INSERT INTO NewBook VALUES (14, '스포츠 과학 1', '이상미디어', 25000);
SELECT * FROM NewBook  WHERE bookid   = 14;
SELECT * FROM Book_log WHERE bookid_l = 14;
```

![AfterInsertBook 트리거의 동작](images/22-after-insert-log.svg)

`INSERT`이므로 `:old`는 없고 `:new`만 있다.

⚠ **주의**: 행 트리거 안에서 트리거가 걸린 테이블(여기서는 `NewBook`)을 다시 조회하거나 수정하면 변경 중인 테이블 오류(ORA-04091, mutating table)가 발생할 수 있다. 값이 필요하면 `:new`, `:old`를 사용한다.

### 2.7 트리거 조건 함수

여러 이벤트를 `OR`로 묶었을 때 어떤 명령인지 구분한다.

| 함수 | `TRUE`가 되는 명령 |
| :--- | :--- |
| `INSERTING` | `INSERT` |
| `UPDATING` | `UPDATE` |
| `DELETING` | `DELETE` |

```sql
CREATE OR REPLACE TRIGGER ModifyBook
    BEFORE INSERT OR UPDATE OR DELETE ON NewBook
    FOR EACH ROW
BEGIN
    IF INSERTING THEN
        DBMS_OUTPUT.PUT_LINE('INSERT 명령어');
    ELSIF UPDATING THEN
        DBMS_OUTPUT.PUT_LINE('UPDATE 명령어');
    ELSIF DELETING THEN
        DBMS_OUTPUT.PUT_LINE('DELETE 명령어');
    END IF;
END;
/
```

### 2.8 삭제 · 변경 · 주의사항

```sql
DROP  TRIGGER AfterInsertStu;              -- 삭제
ALTER TRIGGER 트리거이름 DISABLE;            -- 비활성화 (ENABLE : 활성화)
ALTER TRIGGER 트리거이름 COMPILE;            -- 재컴파일
```

- 트리거는 유발한 트랜잭션의 일부이다. 내부에서 `COMMIT`, `ROLLBACK`을 하면 안 된다.
- 트리거에서 오류가 나면 **유발한 문장도 실패**한다.
- 소스코드에 드러나지 않는 로직이어서 동작을 파악하기 어렵고 유지보수가 힘들다.

---

## 3. ★ 프로시저 · 함수 · 트리거와 트랜잭션

`COMMIT`은 변경 내용을 디스크에 확정하고(트랜잭션 성공), `ROLLBACK`은 취소하고 되돌린다(트랜잭션 실패).

![서브프로그램 안에서 COMMIT과 ROLLBACK](images/23-transaction-in-subprograms.svg)

| 객체 | `COMMIT` · `ROLLBACK` | 이유 |
| :--- | :---: | :--- |
| 프로시저 | 가능 | 독립적인 기능을 수행하는 단위이다 |
| 함수 | 제한적 | SQL 문 안에서 호출되면 절대 불가, PL/SQL 블록에서 호출되면 가능 |
| 트리거 | 불가 | 특정 DML에 연결되어 실행되므로 트랜잭션의 원자성을 해친다 |

---

## 4. PL/SQL 문법 요약 (표 5-5)

| 구분 | 명령어 |
| :--- | :--- |
| 데이터 정의어 | `CREATE TABLE`, `CREATE PROCEDURE`, `CREATE FUNCTION`, `CREATE TRIGGER`, `ALTER`, `DROP` |
| 데이터 조작어 | `SELECT`, `INSERT`, `DELETE`, `UPDATE` |
| 데이터 타입 | `NUMBER(n)`, `VARCHAR2(n)`, `DATE` |
| 변수 | `DECLARE` 문으로 선언, 치환은 `:=` |
| 연산자 | 산술(`+ - * /`), 비교(`= < > >= <= <>`), 문자열(`\|\|`), 논리(`NOT AND OR`) |
| 주석 | `--`, `/* */` |
| 내장 함수 | 숫자(`ABS CEIL FLOOR POWER`), 집계(`AVG COUNT MAX MIN SUM`), 날짜(`SYSDATE NEXT_DAY TO_CHAR`), 문자(`CHR LENGTH LOWER SUBSTR`) |
| 제어문 | `BEGIN-END`, `IF-THEN-ELSE`, `FOR LOOP-END LOOP`, `WHILE LOOP-END LOOP`, `EXIT` |
| 데이터 제어어 | `GRANT`, `REVOKE` |

---

## 5. 확인 문제

**1.** 다음 블록의 출력은?

```sql
DECLARE
    a NUMBER;
BEGIN
    IF a = 0 THEN DBMS_OUTPUT.PUT_LINE('영');
    ELSIF a != 0 THEN DBMS_OUTPUT.PUT_LINE('영이 아님');
    ELSE DBMS_OUTPUT.PUT_LINE('알 수 없음');
    END IF;
END;
/
```

<details>
<summary>정답</summary>

**알 수 없음**. 초기화하지 않은 `a`는 `NULL`이고, `NULL`과의 비교는 참도 거짓도 아니므로 `ELSE`로 간다.

</details>

**2.** `DELETE FROM NewBook WHERE price < 8000;`이 세 행을 지울 때, 문장 트리거와 행 트리거는 각각 몇 번 실행되는가? 행 트리거에서 쓸 수 있는 값은?

<details>
<summary>정답</summary>

문장 트리거 **1번**, 행 트리거 **3번**. `DELETE`이므로 `:old`만 값이 있고 `:new`는 `NULL`이다.

</details>

**3.** 고객번호를 받아 그 고객의 총 구매액을 반환하는 함수 `CustTotal`을 작성하고, 모든 고객의 이름과 총 구매액을 출력하시오. 주문이 없으면 0으로 표시한다.

<details>
<summary>정답</summary>

```sql
CREATE OR REPLACE FUNCTION CustTotal(p_custid NUMBER)
    RETURN NUMBER
IS
    v_total NUMBER;
BEGIN
    SELECT NVL(SUM(saleprice), 0) INTO v_total
    FROM   Orders
    WHERE  custid = p_custid;
    RETURN v_total;
END;
/

SELECT name, CustTotal(custid) AS total FROM Customer;
```

| name | total |
| :--- | ---: |
| 박지성 | 39000 |
| 김연아 | 15000 |
| 장미란 | 31000 |
| 추신수 | 33000 |
| 박세리 | 0 |

집계 함수는 대상이 없어도 한 행(`NULL`)을 반환하므로 `NO_DATA_FOUND`가 발생하지 않는다. `NVL`로 0을 만든다.

</details>

**4.** 다음 트리거가 컴파일되지 않는 이유는?

```sql
CREATE OR REPLACE TRIGGER t1
    BEFORE UPDATE ON Book
BEGIN
    IF :new.price < :old.price THEN
        RAISE_APPLICATION_ERROR(-20001, '가격 인하 불가');
    END IF;
END;
/
```

<details>
<summary>정답</summary>

`FOR EACH ROW`가 없어 문장 트리거이다. 문장 트리거에서는 `:new`, `:old`를 쓸 수 없다. `BEFORE UPDATE ON Book` 다음 줄에 `FOR EACH ROW`를 추가한다.

</details>

---

[🏠 데이터베이스](../README.md) · [◀ 9-2-2. 제어문 · 커서 · 예외](9-2-2-control-cursor-exception.md) · [10주차 ▶](../week10-data-modeling-1/README.md)
