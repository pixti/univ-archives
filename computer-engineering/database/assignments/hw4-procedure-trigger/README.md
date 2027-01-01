[🏠 데이터베이스](../../README.md) · [◀ 과제 3](../hw3-table/README.md)

---

# 과제 4: 프로시저 · 함수 · 트리거

> **요구사항**: 재고와 주문량 속성을 추가하고, 주문을 처리하는 프로시저, 총 구매 금액을 구하는 함수, 재고를 자동으로 줄이는 트리거를 작성한다.  
> **관련 주차**: [9-2주차 데이터베이스 프로그래밍](../../week09-2-db-programming/README.md)  
> **코드**: [hw4.sql](hw4.sql)

---

## 1. 테이블 수정

`Book`에 재고(`stock`), `Orders`에 주문량(`quantity`)을 추가한다. 두 값은 0 이상의 정수이다.

```sql
ALTER TABLE Book
  ADD stock NUMBER DEFAULT 0 NOT NULL
      CONSTRAINT ck_book_stock CHECK (stock >= 0 AND stock = TRUNC(stock));

ALTER TABLE Orders
  ADD quantity NUMBER DEFAULT 1 NOT NULL
      CONSTRAINT ck_orders_quantity CHECK (quantity >= 0 AND quantity = TRUNC(quantity));
```

> ⚠ **주의**: `NUMBER`는 소수도 저장하므로 `CHECK (stock >= 0)`만으로는 "정수" 조건을 만족하지 못한다. `NUMBER(10)`으로 선언하면 1.5가 오류 없이 2로 **반올림**되어 저장된다. 잘못된 입력을 거부하려면 `stock = TRUNC(stock)`을 함께 검사한다.

---

## 2. 프로시저: InsertOrder

![InsertOrder 프로시저의 흐름](images/01-insert-order-flow.svg)

```sql
CREATE OR REPLACE PROCEDURE InsertOrder (
    p_orderid   IN Orders.orderid%TYPE,
    p_custid    IN Orders.custid%TYPE,
    p_bookid    IN Orders.bookid%TYPE,
    p_saleprice IN Orders.saleprice%TYPE,
    p_orderdate IN Orders.orderdate%TYPE,
    p_quantity  IN Orders.quantity%TYPE
)
IS
    v_stock Book.stock%TYPE;
BEGIN
    -- 재고를 조회하고 다른 세션이 바꾸지 못하도록 행을 잠근다
    SELECT stock INTO v_stock
    FROM   Book
    WHERE  bookid = p_bookid
    FOR UPDATE;

    IF v_stock >= p_quantity THEN
        INSERT INTO Orders (orderid, custid, bookid, saleprice, orderdate, quantity)
        VALUES (p_orderid, p_custid, p_bookid, p_saleprice, p_orderdate, p_quantity);

        UPDATE Book
        SET    stock = stock - p_quantity
        WHERE  bookid = p_bookid;

        DBMS_OUTPUT.PUT_LINE('주문 완료: 도서 ' || p_bookid || '번 ' || p_quantity || '권');
    ELSE
        DBMS_OUTPUT.PUT_LINE('재고가 부족하여 주문이 취소되었습니다. (현재 재고: '
                             || v_stock || ', 요청 수량: ' || p_quantity || ')');
    END IF;
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        DBMS_OUTPUT.PUT_LINE('오류: 도서 번호 ' || p_bookid || '이(가) Book 테이블에 없습니다.');
END;
/
```

- `%TYPE`을 쓰면 열의 자료형이 바뀌어도 프로시저를 고치지 않아도 된다.
- `SELECT … INTO`의 결과가 없으면 `NO_DATA_FOUND` 예외가 발생한다. 존재하지 않는 도서 번호를 이 예외로 처리한다.
- `FOR UPDATE`는 행을 잠근다. 잠그지 않으면 두 세션이 동시에 재고 1을 읽고 둘 다 주문에 성공하려는 문제가 생긴다.

---

## 3. 함수: GetTotalPurchase

총 구매 금액 = Σ (saleprice × quantity)

```sql
CREATE OR REPLACE FUNCTION GetTotalPurchase (
    p_custid IN Orders.custid%TYPE
)
RETURN NUMBER
IS
    v_total NUMBER;
BEGIN
    SELECT NVL(SUM(saleprice * quantity), 0) INTO v_total
    FROM   Orders
    WHERE  custid = p_custid;

    RETURN v_total;
END;
/
```

주문이 없는 고객은 `SUM`이 NULL을 반환하므로 `NVL`로 0을 돌려준다. 집계 함수만 있는 질의는 항상 한 행을 반환하므로 `NO_DATA_FOUND`는 발생하지 않는다.

---

## 4. 트리거: trg_DecreaseStock

![trg_DecreaseStock 트리거의 흐름](images/02-trigger-flow.svg)

```sql
CREATE OR REPLACE TRIGGER trg_DecreaseStock
BEFORE INSERT ON Orders
FOR EACH ROW
DECLARE
    v_stock Book.stock%TYPE;
BEGIN
    SELECT stock INTO v_stock
    FROM   Book
    WHERE  bookid = :NEW.bookid
    FOR UPDATE;

    IF v_stock >= :NEW.quantity THEN
        UPDATE Book
        SET    stock = stock - :NEW.quantity
        WHERE  bookid = :NEW.bookid;
    ELSE
        RAISE_APPLICATION_ERROR(-20001, '재고가 부족하여 주문이 취소되었습니다.');
    END IF;
END;
/
```

- `:NEW`는 삽입되는 행을 가리킨다.
- 트리거는 `Orders`에 걸려 있고 `Book`을 조회·수정하므로 변경 중인 테이블 오류(ORA-04091)가 생기지 않는다.
- 트리거 안에서는 `COMMIT`과 `ROLLBACK`을 쓸 수 없다. 예외를 발생시키면 `INSERT` 문 전체가 취소된다.

---

## 5. 실행과 결과

```sql
SET SERVEROUTPUT ON;

-- 프로시저만 시험한다: 트리거를 꺼서 이중 차감을 막는다
ALTER TRIGGER trg_DecreaseStock DISABLE;
EXEC InsertOrder(11, 1, 1, 7000, SYSDATE, 2);   -- 성공: 1번 재고 5 -> 3
EXEC InsertOrder(12, 1, 1, 7000, SYSDATE, 5);   -- 실패: 재고 3 < 5

-- 트리거만 시험한다: 일반 INSERT로 재고가 줄어든다
ALTER TRIGGER trg_DecreaseStock ENABLE;
INSERT INTO Orders (orderid, custid, bookid, saleprice, orderdate, quantity)
VALUES (13, 2, 2, 13000, SYSDATE, 1);           -- 2번 재고 5 -> 4
COMMIT;

SELECT custid, name, GetTotalPurchase(custid) AS total
FROM   Customer
WHERE  custid <= 2;                             -- 53000, 28000

SELECT bookid, bookname, stock
FROM   Book
WHERE  bookid <= 2;                             -- 3, 4
```

![실행 결과](images/04-test-scenario.svg)

제출 당시 Oracle에서 실행한 결과도 총 구매 금액 53000, 28000과 재고 3, 4로 위 계산과 같다.

---

## 6. ★ 프로시저와 트리거의 이중 차감

![이중 차감](images/03-double-deduction.svg)

두 객체는 각각 요구사항을 만족하지만, 트리거를 켠 상태로 `InsertOrder`를 호출하면 `INSERT`에서 트리거가 한 번, `UPDATE`에서 프로시저가 한 번 재고를 줄인다. 과제에서는 각 기능을 따로 시험하려고 트리거를 `DISABLE`하였다. 실제 시스템에서는 다음 중 하나를 선택한다.

| 방법 | 장점 | 단점 |
| :--- | :--- | :--- |
| 트리거만 차감 | 어떤 경로의 `INSERT`든 재고가 맞는다. | 동작이 숨어 있어 추적하기 어렵다. |
| 프로시저만 차감 | 흐름이 코드에 드러난다. | 프로시저를 거치지 않은 `INSERT`는 재고를 줄이지 않는다. |

---

## 7. 제출한 코드에서 고친 점

| 항목 | 제출 | 수정 | 이유 |
| :--- | :--- | :--- | :--- |
| 재고 부족 시 | `ROLLBACK` | 제거 | 아직 변경한 것이 없고, 호출한 쪽이 먼저 수행한 작업까지 취소된다. 트랜잭션은 호출자가 끝낸다. |
| 재고 조회 | 일반 `SELECT` | `FOR UPDATE` | 동시에 주문할 때 재고가 부족한데도 통과하는 것을 막는다. |
| 정수 조건 | `CHECK (stock >= 0)` | `TRUNC` 검사 추가 | 요구사항은 0 이상의 **정수**이다. |
| NULL | 허용 | `NOT NULL` | 재고가 NULL이면 비교 결과가 UNKNOWN이 되어 항상 주문이 취소된다. |

> 💡 **참고**: 표의 수정 사항을 반영한 `hw4.sql`은 Oracle에서 다시 실행하지 않았다. 처음 실행할 때 `SHOW ERRORS`로 컴파일 결과를 확인한다.

---

[🏠 데이터베이스](../../README.md) · [◀ 과제 3](../hw3-table/README.md)
