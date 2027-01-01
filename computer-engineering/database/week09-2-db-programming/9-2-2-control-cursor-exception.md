[🏠 데이터베이스](../README.md) · [◀ 9-2-1. PL/SQL 기초와 프로시저](9-2-1-plsql-basics-and-procedure.md) · [9-2-3. 함수와 트리거 ▶](9-2-3-function-and-trigger.md)

---

# 9-2-2. 제어문 · 커서 · 예외 처리

## 1. 제어문

![PL/SQL 제어문의 실행 흐름](images/12-control-statements.svg)

| 구문 | 의미 | 문법 |
| :--- | :--- | :--- |
| `BEGIN-END` | 문장을 블록으로 묶는다. 중첩 가능 | `BEGIN … END;` |
| `IF-ELSE` | 조건에 따라 선택 실행 | `IF 조건 THEN … ELSE … END IF;` |
| `FOR` | 카운터가 범위 안에 있는 동안 실행 | `FOR i IN 1..5 LOOP … END LOOP;` |
| `WHILE` | 조건이 참인 동안 실행 | `WHILE 조건 LOOP … END LOOP;` |
| `RETURN` | 서브프로그램을 종료한다 | `RETURN;` |

### 1.1 `IF` 문

```sql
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
```

결과는 `B`이다. 조건을 **위에서부터** 검사해 처음으로 참인 절 하나만 실행한다.

#### [예제 5-2] 있으면 수정, 없으면 삽입: `BookInsertOrUpdate`

```sql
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
```

![BookInsertOrUpdate 실행 과정](images/13-book-insert-or-update.svg)

💡 **참고**: `COUNT(*)`는 해당하는 행이 없어도 0을 반환하므로 `NO_DATA_FOUND`가 발생하지 않는다. 존재 여부를 검사할 때 `COUNT(*) INTO`를 쓰는 이유이다.

### 1.2 `CASE` 문

| 단순 `CASE` | 검색 `CASE` |
| :--- | :--- |
| `CASE` 뒤에 비교 대상을 적고 `WHEN`에는 **값**만 적는다 | `CASE` 뒤를 비우고 `WHEN`에 **조건식**을 적는다 |
| `WHEN`에 `AND`, `OR`를 쓸 수 없다 | `AND`, `OR`로 조건을 묶을 수 있다 |

```sql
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
```

둘 다 `C`를 출력한다.

⚠ **주의**: 단순 `CASE` 예제는 점수가 100이면 `TRUNC(100/10) = 10`이 되어 `F`가 나온다. `WHEN 10`을 추가하거나 검색 `CASE`를 쓴다. 또한 일치하는 `WHEN`이 없고 `ELSE`도 없으면 `CASE_NOT_FOUND` 예외가 발생한다.

### 1.3 반복문

| 반복문 | 특징 |
| :--- | :--- |
| 기본 `LOOP` | 무한 반복. `EXIT`로 빠져나온다 |
| `WHILE LOOP` | 조건식이 참인 동안 반복 |
| `FOR LOOP` | 횟수를 정해 반복 |
| 커서 `FOR LOOP` | 결과 집합의 행 수만큼 반복 |
| `EXIT` · `EXIT WHEN 조건` | 반복 종료 (`break`) |
| `CONTINUE` · `CONTINUE WHEN 조건` | 이번 반복을 건너뜀 (`continue`) |

```sql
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
```

💡 **참고**: 거꾸로 세려면 `FOR i IN REVERSE 1..5 LOOP`이다. `5..1`로 적으면 한 번도 실행되지 않는다.

---

## 2. 커서(Cursor)

**커서**는 SQL 문을 처리한 결과를 저장한 메모리 공간(Private SQL Area)을 가리키는 일종의 **포인터**이다. 결과가 여러 행이거나 개수를 알 수 없을 때, 결과 집합을 **행 단위로** 처리하기 위해 쓴다. 자바의 `Iterator`와 같은 역할이다.

| | `SELECT INTO` | 커서 |
| :--- | :--- | :--- |
| 결과 행 수 | 정확히 1행 | 0행 이상 |
| 0행일 때 | `NO_DATA_FOUND` 예외 | 오류 없음 (`%NOTFOUND`가 `TRUE`) |
| 2행 이상일 때 | `TOO_MANY_ROWS` 예외 | 한 행씩 처리 |

### 2.1 명시적 커서

사용자가 직접 선언하고 사용하는 커서이다.

![명시적 커서의 동작](images/14-cursor-operation.svg)

| 단계 | 문법 | 설명 |
| :--- | :--- | :--- |
| 선언 | `CURSOR 커서명 IS SELECT문;` | 이름을 정하고 SQL을 연결한다. 아직 실행되지 않는다. |
| 열기 | `OPEN 커서명;` | SQL을 실행한다. 결과가 없어도 오류가 아니다. |
| 인출 | `FETCH 커서명 INTO 변수;` | 한 행을 변수로 옮긴다. 보통 반복문과 함께 쓴다. |
| 닫기 | `CLOSE 커서명;` | 반드시 닫는다. 닫은 뒤에는 `FETCH`할 수 없다. |

| 커서 속성 | 값 |
| :--- | :--- |
| `커서명%NOTFOUND` | 직전 `FETCH`에서 가져온 행이 없으면 `TRUE` |
| `커서명%FOUND` | 직전 `FETCH`에서 가져온 행이 있으면 `TRUE` |
| `커서명%ROWCOUNT` | 지금까지 `FETCH`한 행 수 |
| `커서명%ISOPEN` | 커서가 열려 있으면 `TRUE` |

```sql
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
```

⚠ **주의**: `EXIT WHEN …%NOTFOUND`는 **`FETCH` 바로 다음**에 둔다. 출력문 뒤에 두면 마지막 행이 두 번 출력된다.

### 2.2 커서 `FOR LOOP`

`OPEN`, `FETCH`, `CLOSE`와 변수 선언을 오라클이 대신 처리한다.

```sql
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
```

### 2.3 묵시적 커서

별도로 선언하지 않아도 SQL 문을 실행할 때 오라클이 자동으로 만드는 커서이다. 이름은 `SQL`이고, 실행되는 순간 자동으로 열렸다가 닫힌다.

| 속성 | 묵시적 커서에서의 의미 |
| :--- | :--- |
| `SQL%ROWCOUNT` | 가장 최근 SQL 문이 영향을 준 행의 개수 |
| `SQL%FOUND` | 영향받은 행이 있으면 `TRUE` |
| `SQL%NOTFOUND` | 영향받은 행이 없으면 `TRUE` |
| `SQL%ISOPEN` | 이미 닫혀 있으므로 **항상 `FALSE`** |

```sql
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
```

`대한미디어` 도서는 3번과 4번이므로 결과는 `2`, `FOUND = TRUE`, `NOTFOUND = FALSE`, `ISOPEN = FALSE`이다.

💡 **참고**: `UPDATE`나 `DELETE`의 대상이 0행인 것은 오류가 아니다. 예외가 발생하지 않으므로 `SQL%ROWCOUNT`로 직접 확인해야 한다.

### 2.4 [예제 5-4] 판매 도서의 이익을 계산하는 프로시저 `Interest`

30,000원 이상이면 10%, 그보다 싸면 5%를 이익으로 계산한다.

```sql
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
```

![Interest 프로시저의 행별 추적](images/15-interest-trace.svg)

💡 **참고**: 같은 결과를 SQL 한 문장으로도 얻을 수 있다. 계산이 단순하면 커서보다 집합 단위 SQL이 빠르다.

```sql
SELECT SUM(CASE WHEN saleprice >= 30000 THEN saleprice * 0.1
                ELSE saleprice * 0.05 END) AS interest
FROM   Orders;       -- 5900
```

---

## 3. 예외 처리

- **컴파일 오류**: 문법이 잘못되었거나 오타가 있는 경우
- **런타임 오류**: 실행 중 발생하는 오류. 이것이 **예외(Exception)**이다.

예외 처리는 프로그램이 비정상 종료되지 않도록 대응 코드를 적는 것이다. 기능 구현 코드와 예외 처리 코드를 분리해 적을 수 있고, 여러 단계로 이루어진 프로그램이 계속 진행되도록 보장한다.

![예외가 발생했을 때의 실행 흐름](images/16-exception-flow.svg)

```sql
EXCEPTION
    WHEN 예외이름1 [OR 예외이름2 ...] THEN
        처리할 명령;
    WHEN 예외이름3 THEN
        처리할 명령;
    WHEN OTHERS THEN            -- 위의 어느 것과도 일치하지 않을 때. 반드시 마지막
        처리할 명령;
```

일치하는 핸들러 **하나만** 실행하고, 예외가 발생한 지점 다음으로는 돌아가지 않는다. 프로시저는 종료되고 호출한 쪽으로 제어가 넘어간다.

⚠ **교안 보충**: 교안 78쪽에는 예외 처리부가 실행되면 해당 프로시저의 모든 DML이 자동으로 `ROLLBACK`된다고 되어 있다. 실제로는 구분이 필요하다.

- 예외가 **처리되지 않고** 가장 바깥까지 전파되면 그 호출에서 수행한 DML이 취소된다.
- 예외를 `EXCEPTION`부에서 **처리했다면** 앞서 수행한 DML은 그대로 남는다. 취소하려면 핸들러에 `ROLLBACK;`을 직접 적는다. 교안 76쪽 예제의 `WHEN OTHERS THEN ROLLBACK;`이 그런 경우이다.

### 3.1 사전 정의된 예외

이름과 번호가 모두 정해져 있어 자동으로 발생하며 이름으로 처리한다.

| 예외명 | 코드 | 설명 |
| :--- | :---: | :--- |
| **`NO_DATA_FOUND`** | ORA-01403 | `SELECT INTO`의 결과가 한 건도 없음 |
| **`TOO_MANY_ROWS`** | ORA-01422 | `SELECT INTO`의 결과가 두 행 이상 |
| **`ZERO_DIVIDE`** | ORA-01476 | 0으로 나눔 |
| **`VALUE_ERROR`** | ORA-06502 | 수치 또는 값 오류 (자료형 · 길이 불일치) |
| **`DUP_VAL_ON_INDEX`** | ORA-00001 | 유일 인덱스가 있는 컬럼에 중복 값 입력 |
| **`INVALID_NUMBER`** | ORA-01722 | 문자를 숫자로 변환하지 못함 |
| `CURSOR_ALREADY_OPEN` | ORA-06511 | 이미 열린 커서를 다시 `OPEN` |
| `INVALID_CURSOR` | ORA-01001 | 존재하지 않는(열지 않은) 커서를 참조 |
| `CASE_NOT_FOUND` | ORA-06592 | 일치하는 `WHEN`이 없고 `ELSE`도 없음 |
| `ACCESS_INTO_NULL` | ORA-06530 | 초기화되지 않은 객체를 사용 |
| `LOGIN_DENIED` | ORA-01017 | 잘못된 사용자 이름이나 비밀번호 |
| `NOT_LOGGED_ON` | ORA-01012 | 로그온하지 않고 DB를 참조 |
| `PROGRAM_ERROR` | ORA-06501 | PL/SQL 내부 오류 |
| `STORAGE_ERROR` | ORA-06500 | 메모리 부족 |
| `TIMEOUT_ON_RESOURCE` | ORA-00051 | 자원을 기다리다 시간 초과 |

예외 정보는 내장 함수로 확인한다.

| 함수 | 반환값 |
| :--- | :--- |
| `SQLCODE` | 오류 번호. 정상이면 0, `NO_DATA_FOUND`는 `+100`, 사용자 정의 예외는 `1` |
| `SQLERRM` | 오류 메시지 |

```sql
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
```

### 3.2 이름이 없는 예외

번호만 있고 이름이 없는 내부 예외이다. 예외 처리부는 이름으로만 구분하므로 **이름을 붙여야** 한다.

```sql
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
```

주의사항은 다음과 같다.

- `NO_DATA_FOUND`의 번호 `-1403`에는 다른 이름을 연결할 수 없다. 오라클은 `-1403`, ANSI 표준은 `100`으로 관리하므로 `100`을 사용한다.
- `0`(정상)과 `100`을 제외한 양수, 그리고 `-10000000` 이하의 값은 사용할 수 없다.
- 같은 이름에 번호를 두 번 연결하면 마지막 것이 적용된다.

💡 **참고**: 문자열을 `DATE`로 바꾸다 실패할 때의 오류 번호는 `NLS_DATE_FORMAT` 설정과 문자열 내용에 따라 `-1841`이 아닌 `-1858`, `-1861` 등이 될 수 있다. 직접 실행해 나온 번호를 사용한다.

### 3.3 사용자 정의 예외

오라클에는 오류가 아니지만 업무 규칙상 오류로 취급할 상황이다. **`RAISE`로 직접** 발생시킨다.

```sql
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
```

| | 선언 | 번호 연결 | 발생 |
| :--- | :---: | :---: | :---: |
| 사전 정의된 예외 | 불필요 | 불필요 | 자동 |
| 이름이 없는 예외 | 필요 | **`PRAGMA EXCEPTION_INIT`** | 자동 |
| 사용자 정의 예외 | 필요 | 불필요 | **`RAISE`** |

---

## 4. 프로시저 삭제와 재컴파일

```sql
DROP PROCEDURE InsertOrUpdateCourse;          -- 삭제
ALTER PROCEDURE 프로시저이름 COMPILE;            -- 재컴파일. 코드 내용은 바뀌지 않는다
```

참조하던 테이블의 구조가 바뀌면 프로시저가 무효(`INVALID`) 상태가 될 수 있으며, 이때 재컴파일한다.

---

[🏠 데이터베이스](../README.md) · [◀ 9-2-1. PL/SQL 기초와 프로시저](9-2-1-plsql-basics-and-procedure.md) · [9-2-3. 함수와 트리거 ▶](9-2-3-function-and-trigger.md)
