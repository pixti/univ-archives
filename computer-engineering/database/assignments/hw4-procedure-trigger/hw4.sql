-- 과제 4: 프로시저, 함수, 트리거 (Oracle, 마당서점 데이터베이스)

-- 1. 테이블 수정
ALTER TABLE Book
  ADD stock NUMBER DEFAULT 0 NOT NULL
      CONSTRAINT ck_book_stock CHECK (stock >= 0 AND stock = TRUNC(stock));

ALTER TABLE Orders
  ADD quantity NUMBER DEFAULT 1 NOT NULL
      CONSTRAINT ck_orders_quantity CHECK (quantity >= 0 AND quantity = TRUNC(quantity));

UPDATE Book SET stock = 5;      -- 시험용 초기 재고
COMMIT;

-- 2. 프로시저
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

-- 3. 함수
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

-- 4. 트리거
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

-- 5. 시험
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
