/* 9-2주차 PL/SQL 예제 모음
   실행 환경 : Oracle + SQL Developer, 마당서점 데이터(Book, Customer, Orders)
   실행 방법 : 접속 후 F5(스크립트 실행)
   ACCEPT 예제는 입력 창이 뜨므로 제외하였다. */

SET SERVEROUTPUT ON;

-- ===== 준비 : 실습용 테이블 =====
-- 처음 실행할 때 DROP 세 줄에서 나는 '테이블 없음' 오류는 무시해도 된다
DROP TABLE Book_log;
DROP TABLE NewOrders;
DROP TABLE NewBook;
CREATE TABLE NewBook   AS SELECT * FROM Book;
CREATE TABLE NewOrders AS SELECT * FROM Orders;

-- ##### 9-2-1-plsql-basics-and-procedure #####

-- ----- [예제 5-1] 데이터 삽입 프로시저 InsertBook -----
CREATE OR REPLACE PROCEDURE InsertBook(
    myBookID    IN NUMBER,
    myBookName  IN VARCHAR2,
    myPublisher IN VARCHAR2,
    myPrice     IN NUMBER)
AS
BEGIN
    INSERT INTO Book(bookid, bookname, publisher, price)
    VALUES (myBookID, myBookName, myPublisher, myPrice);
END;
/

EXEC InsertBook(13, '스포츠과학', '마당과학서적', 25000);
SELECT * FROM Book;

-- ----- IN: 호출하는 곳 → 프로시저 -----
CREATE OR REPLACE PROCEDURE EX_PARA_IN (
    para1 IN NUMBER,
    para2    NUMBER,            -- 모드를 생략하면 IN
    para3    NUMBER := 3,       -- 기본값
    para4    NUMBER DEFAULT 4)  -- 기본값 (표기만 다름)
IS
BEGIN
    DBMS_OUTPUT.PUT_LINE('Para1: ' || para1);
    DBMS_OUTPUT.PUT_LINE('Para2: ' || para2);
    DBMS_OUTPUT.PUT_LINE('Para3: ' || para3);
    DBMS_OUTPUT.PUT_LINE('Para4: ' || para4);
END;
/

-- ----- OUT: 프로시저 → 호출한 곳 -----
CREATE OR REPLACE PROCEDURE EX_PARA_OUT (para OUT NUMBER)
IS
BEGIN
    SELECT COUNT(*) INTO para FROM NewBook;
END;
/

DECLARE
    cnt NUMBER;                 -- 돌려받을 변수가 반드시 필요하다
BEGIN
    EX_PARA_OUT(cnt);
    DBMS_OUTPUT.PUT_LINE(cnt);
END;
/

-- ----- IN OUT: 양방향 -----
CREATE OR REPLACE PROCEDURE EX_PARA_INOUT (para IN OUT NUMBER)
IS
BEGIN
    para := para * 2;
END;
/

DECLARE
    cnt NUMBER;
BEGIN
    cnt := 5;
    EX_PARA_INOUT(cnt);
    DBMS_OUTPUT.PUT_LINE(cnt);  -- 10
END;
/

-- ----- [예제 5-3] 평균 가격을 반환하는 프로시저 AveragePrice -----
CREATE OR REPLACE PROCEDURE AveragePrice(AverageVal OUT NUMBER)
AS
BEGIN
    SELECT AVG(price) INTO AverageVal
    FROM   Book
    WHERE  price IS NOT NULL;
END;
/

SET SERVEROUTPUT ON;
DECLARE
    AverageVal NUMBER;
BEGIN
    AveragePrice(AverageVal);
    DBMS_OUTPUT.PUT_LINE('책값 평균: ' || AverageVal);
END;
/

-- ----- 5. 변수 -----
DECLARE
    VAR1 NUMBER;                       -- 선언만 (값은 NULL)
    VAR2 NUMBER := 2;                  -- 선언 및 초기화
    VAR3 CONSTANT NUMBER(1) := 3;      -- 상수 (변경 불가)
    VAR4 NUMBER DEFAULT 4;             -- DEFAULT로 초기화
    VAR5 NUMBER NOT NULL DEFAULT 5;    -- NOT NULL은 초기값 필수
    VAR6 NUMBER NOT NULL := 6;
BEGIN
    VAR1 := 1;
    DBMS_OUTPUT.PUT_LINE(VAR1 || VAR2 || VAR3 || VAR4 || VAR5 || VAR6);  -- 123456
END;
/

-- ----- 6.1 참조형 -----
-- %TYPE : 열 하나의 자료형                     -- %ROWTYPE : 행 전체의 구조
DECLARE
    B_NAME  NewBook.bookname%TYPE;
    B_PRICE NewBook.price%TYPE := 0;
    BOOK    NewBook%ROWTYPE;
BEGIN
    SELECT bookname, price INTO B_NAME, B_PRICE
    FROM   NewBook WHERE bookid = 5;
    DBMS_OUTPUT.PUT_LINE(B_NAME || ',' || B_PRICE);        -- 피겨 교본,8000

    SELECT * INTO BOOK
    FROM   NewBook WHERE bookid = 5;
    DBMS_OUTPUT.PUT_LINE(BOOK.bookid || ',' || BOOK.bookname || ',' ||
                         BOOK.publisher || ',' || BOOK.price);  -- 5,피겨 교본,굿스포츠,8000
END;
/

-- ----- 레코드(Record) -----
DECLARE
    TYPE BOOK IS RECORD (
        bookid    NUMBER,
        bookname  VARCHAR2(20),
        publisher NewBook.publisher%TYPE,
        price     NewBook.price%TYPE);
    book1 BOOK;
    book2 BOOK;
BEGIN
    book1.bookid    := 21;
    book1.bookname  := '데이터베이스';
    book1.publisher := '금오출판사';
    book1.price     := 20000;
    INSERT INTO NewBook VALUES book1;      -- 레코드째로 삽입 (괄호 없음)

    book2 := book1;                        -- 같은 레코드 타입끼리 대입
    SELECT * INTO book2 FROM NewBook WHERE bookid = 21;
    DBMS_OUTPUT.PUT_LINE(book2.bookid || ',' || book2.bookname || ',' ||
                         book2.publisher || ',' || book2.price);
END;
/

-- ----- 컬렉션(Collection) -----
DECLARE
    -- ① 연관 배열 : INDEX BY가 있다. 생성자 불필요
    TYPE T_ASSOC IS TABLE OF VARCHAR2(20) INDEX BY PLS_INTEGER;
    a T_ASSOC;
    -- ② VARRAY : 최대 크기를 정한다
    TYPE T_VARR IS VARRAY(3) OF VARCHAR2(20);
    v T_VARR;
    -- ③ 중첩 테이블 : INDEX BY도 크기도 없다
    TYPE T_NEST IS TABLE OF VARCHAR2(20);
    n T_NEST;
BEGIN
    a(1) := 'Data 1';  a(2) := 'Data 2';  a(3) := 'Data 3';
    v := T_VARR('First', 'Second', 'Third');     -- 생성자로 초기화
    n := T_NEST('First', 'Second', 'Third');     -- 생성자로 초기화
    DBMS_OUTPUT.PUT_LINE(a(1) || ',' || v(1) || ',' || n(1));
    -- v(4)를 참조하면 오류
END;
/

-- ----- 컬렉션(Collection) -----
DECLARE
    TYPE BOOK IS RECORD (
        bookid NUMBER, bookname VARCHAR2(20),
        publisher NewBook.publisher%TYPE, price NewBook.price%TYPE);
    TYPE TABLE_EX IS TABLE OF BOOK INDEX BY PLS_INTEGER;
    table_arr TABLE_EX;
BEGIN
    table_arr(1).bookid   := 21;
    table_arr(1).bookname := '데이터베이스';
END;
/

-- ##### 9-2-2-control-cursor-exception #####

-- ----- 1.1 IF 문 -----
DECLARE
    T_NUMBER NUMBER := 85;
BEGIN
    IF T_NUMBER >= 90 THEN
        DBMS_OUTPUT.PUT_LINE('A');
    ELSIF T_NUMBER >= 80 THEN        -- ELSIF : E가 하나 없다
        DBMS_OUTPUT.PUT_LINE('B');
    ELSE
        DBMS_OUTPUT.PUT_LINE('C');
    END IF;
END;
/

-- ----- [예제 5-2] 있으면 수정, 없으면 삽입: BookInsertOrUpdate -----
CREATE OR REPLACE PROCEDURE BookInsertOrUpdate(
    myBookID    NUMBER,
    myBookName  VARCHAR2,
    myPublisher VARCHAR2,
    myPrice     INT)
AS
    mycount NUMBER;
BEGIN
    SELECT COUNT(*) INTO mycount
    FROM   Book
    WHERE  bookname LIKE myBookName;

    IF mycount != 0 THEN
        UPDATE Book SET price = myPrice
        WHERE  bookname LIKE myBookName;
    ELSE
        INSERT INTO Book(bookid, bookname, publisher, price)
        VALUES (myBookID, myBookName, myPublisher, myPrice);
    END IF;
END;
/

EXEC BookInsertOrUpdate(15, '스포츠 즐거움', '마당과학서적', 25000);  -- 삽입
EXEC BookInsertOrUpdate(15, '스포츠 즐거움', '마당과학서적', 20000);  -- 가격 변경

-- ----- 1.2 CASE 문 -----
DECLARE
    T_NUMBER NUMBER := 75;
BEGIN
    CASE TRUNC(T_NUMBER / 10)          -- 단순 CASE : 값 비교
        WHEN 9 THEN DBMS_OUTPUT.PUT_LINE('A');
        WHEN 8 THEN DBMS_OUTPUT.PUT_LINE('B');
        WHEN 7 THEN DBMS_OUTPUT.PUT_LINE('C');
        ELSE        DBMS_OUTPUT.PUT_LINE('F');
    END CASE;

    CASE                               -- 검색 CASE : 조건식
        WHEN T_NUMBER >= 90 THEN DBMS_OUTPUT.PUT_LINE('A');
        WHEN T_NUMBER >= 80 THEN DBMS_OUTPUT.PUT_LINE('B');
        WHEN T_NUMBER >= 70 THEN DBMS_OUTPUT.PUT_LINE('C');
        ELSE                     DBMS_OUTPUT.PUT_LINE('F');
    END CASE;
END;
/

-- ----- 1.3 반복문 -----
DECLARE
    Q_NUM NUMBER := 1;
BEGIN
    LOOP                                        -- 1, 2, 3, 4 출력
        DBMS_OUTPUT.PUT_LINE('LOOP 반복 횟수: ' || Q_NUM);
        Q_NUM := Q_NUM + 1;
        EXIT WHEN Q_NUM > 4;
    END LOOP;

    WHILE Q_NUM <= 10 LOOP                      -- 5부터 10까지 출력
        DBMS_OUTPUT.PUT_LINE('WHILE 반복 횟수: ' || Q_NUM);
        Q_NUM := Q_NUM + 1;
    END LOOP;

    FOR i IN 1..5 LOOP                          -- 1, 2, 4, 5 출력
        CONTINUE WHEN i = 3;
        DBMS_OUTPUT.PUT_LINE('i: ' || i);
    END LOOP;
END;
/

-- ----- 2.1 명시적 커서 -----
DECLARE
    CURSOR book_cur IS                       -- ① 선언
        SELECT * FROM NewBook WHERE price >= 8000;
    book_rec NewBook%ROWTYPE;
BEGIN
    OPEN book_cur;                           -- ② 열기
    LOOP
        FETCH book_cur INTO book_rec;        -- ③ 인출
        EXIT WHEN book_cur%NOTFOUND;         -- ④ 검사
        DBMS_OUTPUT.PUT_LINE(book_rec.bookid || ',' || book_rec.bookname || ',' ||
                             book_rec.publisher || ',' || book_rec.price);
    END LOOP;
    CLOSE book_cur;                          -- ⑤ 닫기
END;
/

-- ----- 2.2 커서 FOR LOOP -----
-- (가) 선언한 커서를 사용
DECLARE
    CURSOR book_cur IS SELECT * FROM NewBook WHERE price >= 8000;
BEGIN
    FOR book_rec IN book_cur LOOP            -- book_rec은 선언하지 않는다
        DBMS_OUTPUT.PUT_LINE(book_rec.bookid || ',' || book_rec.bookname);
    END LOOP;
END;
/

-- (나) SQL 문을 직접 사용
BEGIN
    FOR book_rec IN (SELECT * FROM NewBook WHERE price >= 8000) LOOP  -- 괄호 안에 ; 없음
        DBMS_OUTPUT.PUT_LINE(book_rec.bookid || ',' || book_rec.bookname);
    END LOOP;
END;
/

-- ----- 2.3 묵시적 커서 -----
BEGIN
    UPDATE NewBook SET publisher = '대한출판사' WHERE publisher = '대한미디어';
    DBMS_OUTPUT.PUT_LINE('갱신된 행의 수: ' || SQL%ROWCOUNT);
    IF SQL%FOUND THEN
        DBMS_OUTPUT.PUT_LINE('갱신 대상 있음');
    END IF;
    IF NOT SQL%ISOPEN THEN
        DBMS_OUTPUT.PUT_LINE('커서는 이미 닫혀 있음');
    END IF;
END;
/

-- ----- 2.4 [예제 5-4] 판매 도서의 이익을 계산하는 프로시저 Interest -----
CREATE OR REPLACE PROCEDURE Interest
AS
    myInterest NUMERIC;
    Price      NUMERIC;
    CURSOR InterestCursor IS SELECT saleprice FROM Orders;
BEGIN
    myInterest := 0.0;
    OPEN InterestCursor;
    LOOP
        FETCH InterestCursor INTO Price;
        EXIT WHEN InterestCursor%NOTFOUND;
        IF Price >= 30000 THEN
            myInterest := myInterest + Price * 0.1;
        ELSE
            myInterest := myInterest + Price * 0.05;
        END IF;
    END LOOP;
    CLOSE InterestCursor;
    DBMS_OUTPUT.PUT_LINE('전체 이익 금액 = ' || myInterest);
END;
/

SET SERVEROUTPUT ON;
EXEC Interest;       -- 전체 이익 금액 = 5900

-- ----- 2.4 [예제 5-4] 판매 도서의 이익을 계산하는 프로시저 Interest -----
SELECT SUM(CASE WHEN saleprice >= 30000 THEN saleprice * 0.1
                ELSE saleprice * 0.05 END) AS interest
FROM   Orders;       -- 5900

-- ----- 3.1 사전 정의된 예외 -----
DECLARE
    name NUMBER;                                  -- 잘못된 자료형
BEGIN
    SELECT bookname INTO name FROM NewBook WHERE bookid = 5;
    DBMS_OUTPUT.PUT_LINE('이 문장은 출력되지 않음');
EXCEPTION
    WHEN VALUE_ERROR THEN
        DBMS_OUTPUT.PUT_LINE('예외 처리: 값 오류');
        DBMS_OUTPUT.PUT_LINE('SQLCODE: ' || SQLCODE);   -- -6502
        DBMS_OUTPUT.PUT_LINE('SQLERRM: ' || SQLERRM);
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('예외 처리: 미리 정의된 오류');
END;
/

-- ----- 3.2 이름이 없는 예외 -----
DECLARE
    date_wrong     DATE;
    DATE_EXCEPTION EXCEPTION;                          -- ① 이름 선언
    PRAGMA EXCEPTION_INIT(DATE_EXCEPTION, -1841);      -- ② 번호와 연결
BEGIN
    SELECT bookname INTO date_wrong FROM NewBook WHERE bookid = 5;
EXCEPTION
    WHEN DATE_EXCEPTION THEN                           -- ③ 이름으로 처리
        DBMS_OUTPUT.PUT_LINE('SQLCODE: ' || SQLCODE);  -- -1841
        DBMS_OUTPUT.PUT_LINE('SQLERRM: ' || SQLERRM);
END;
/

-- ----- 3.3 사용자 정의 예외 -----
DECLARE
    cnt      NUMBER;
    ID_EXIST EXCEPTION;                 -- ① 선언
BEGIN
    SELECT COUNT(bookid) INTO cnt FROM NewBook WHERE bookid = 5;
    IF cnt > 0 THEN
        RAISE ID_EXIST;                 -- ② 발생
    END IF;
EXCEPTION
    WHEN ID_EXIST THEN                  -- ③ 처리
        DBMS_OUTPUT.PUT_LINE('The BOOK ID (5) already exists');
END;
/

-- ##### 9-2-3-function-and-trigger #####

-- ----- 1.2 [예제 5-6] 스칼라 함수 find_Interest -----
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

-- ----- [예제] 주어진 가격 이상인 도서를 반환하는 fn_get_book -----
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

-- ----- 2.4 [예제] 5,000원 미만 도서의 삽입을 막는 트리거 -----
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

-- ----- 2.6 [예제 5-5] 삽입 내용을 기록하는 트리거 -----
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

-- ----- 2.7 트리거 조건 함수 -----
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

-- ===== 정리 =====
DROP TRIGGER Insert_Book;
DROP TRIGGER AfterInsertBook;
DROP TRIGGER ModifyBook;
