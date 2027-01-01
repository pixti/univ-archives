[🏠 데이터베이스](../README.md) · [↑ 9-2주차](README.md) · [9-2-2. 제어문 · 커서 · 예외 ▶](9-2-2-control-cursor-exception.md)

---

# 9-2-1. PL/SQL 기초와 프로시저

## 1. 데이터베이스 프로그래밍 방법

프로그래밍은 프로그램을 설계하고 소스코드를 작성해 디버깅하는 과정이다. **데이터베이스 프로그래밍**은 DBMS에 데이터를 정의하고, 저장된 데이터를 읽고 변경하는 프로그램을 작성하는 과정이며 일반 프로그래밍과 달리 **SQL을 포함**한다.

![데이터베이스 프로그래밍의 두 가지 형태](images/01-db-programming-two-ways.svg)

| 방법 | 설명 | 예 |
| :--- | :--- | :--- |
| ① **SQL 전용 언어**<br>(Stored Procedural Language) | SQL에 변수 · 제어 · 입출력 기능을 더한 새로운 언어. DB를 다루는 능력이 뛰어나고 쉽지만 GUI 기능이 없어 **프로시저나 함수로 만들어 다른 곳에서 호출**해 쓴다. | 오라클 **PL/SQL**, SQL Server T-SQL |
| ② **호스트 언어에 SQL 삽입**<br>(Embedded SQL) | 호스트 언어(SQL이 삽입되는 언어) 안에 SQL을 적고, 삽입된 SQL은 DBMS의 컴파일러가 처리한다. SQL만 쓸 때보다 복잡한 로직을 구현하기 쉽다. | 자바, C, C++ / JSP, ASP, PHP |
| ③ **연결 API 사용**<br>(Call-Level Interface) | 데이터베이스 접속, 질의와 갱신 전송, 결과 수신 기능을 제공하는 API를 쓴다. | ODBC, **JDBC** |
| ④ **4GL** | DB 관리 기능과 비주얼 프로그래밍 기능을 갖춘 GUI 기반 개발 도구를 쓴다. | Delphi, Power Builder, Visual Basic |

| ODBC | JDBC |
| :--- | :--- |
| C, C++, 자바 등 여러 언어 | 자바 언어만 사용 |
| 윈도우 플랫폼 중심 | 어떤 플랫폼에서도 사용 가능 |
| 절차적 | 객체 지향 |
| 자바 응용 프로그램에는 비추천 | 자바 응용 프로그램에 추천 |

ODBC가 먼저 만들어진 표준이고 JDBC가 뒤에 나왔다.

![DBMS 플랫폼과 데이터베이스 프로그래밍의 유형](images/02-dbms-platform-layers.svg)

| 특징 | Access | SQL Server | Oracle | MySQL | DB2 | SQLite |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **제조사** | 마이크로소프트 | 마이크로소프트 | 오라클 | 오라클 | IBM | 리처드 힙(오픈소스) |
| **운영체제 기반** | 윈도우 | 윈도우, 리눅스 | 윈도우, 유닉스, 리눅스 | 윈도우, 유닉스, 리눅스 | 유닉스 | 모바일 OS |
| **특징** | 개인용 DBMS | 윈도우 기반 기업용 | 대용량 DB 응용 | 소용량 DB 응용 | 대용량 DB 응용 | 모바일 전용 |

DBMS는 서버이므로 사용자는 원격으로 접속한다. 유닉스는 비싸지만 안정성이 높아 대기업 서버에 쓰이고, 리눅스는 무료로 쓸 수 있는 유닉스 계열 운영체제이다.

---

## 2. PL/SQL

**PL/SQL**(Procedural Language/Structured Query Language)은 데이터베이스 응용 프로그램을 작성하는 데 사용하는 **오라클의 SQL 전용 언어**이다. 객체 지향 언어가 아니라 **절차적 언어**이다.

![PL/SQL 개발 환경과 프로시저를 정의하는 과정](images/03-plsql-dev-environment.svg)

> ★ **PL/SQL = 데이터베이스 조작 명령 + 절차적 처리를 위한 확장**
>
> - 데이터베이스 조작 명령: DML + TCL(`COMMIT`, `ROLLBACK`). **DDL은 지원하지 않는다.**
> - 절차적 확장: 변수와 타입 선언, 제어문, 커서, 블록, 프로시저 · 함수 · 트리거

💡 **참고**: 블록 안에 `CREATE TABLE`을 직접 적으면 컴파일 오류가 난다. 꼭 필요하면 동적 SQL인 `EXECUTE IMMEDIATE 'CREATE TABLE …'`을 쓴다. 시험 답안은 교안대로 "DDL은 지원하지 않음"으로 적는다.

### 2.1 장점

| 장점 | 설명 |
| :--- | :--- |
| **성능** | 저장할 때 미리 컴파일되어 있다. |
| **네트워크 트래픽 감소** | 긴 SQL 여러 문장 대신 호출문 하나만 보낸다. 클라이언트/서버 모델에 적합하다. |
| **보안** | 저장 프로시저가 테이블 **접근** 권한을 갖고, 사용자에게는 프로시저 **실행** 권한만 준다. |
| **업무 로직의 캡슐화** | 모든 응용 프로그램이 같은 프로시저를 호출하므로 일관된 규칙이 적용된다. 캡슐화 = 데이터 은닉 + 잘 정의된 인터페이스 |
| **SQL의 단점 해결** | 변수 없음, 한 번에 한 문장만 실행, 제어문(`IF`, `LOOP`) 없음, 예외 처리 없음이라는 한계를 보완한다. |

### 2.2 블록: PL/SQL의 실행 단위

| | 익명 블록(Anonymous Block) | 저장 프로시저(Stored Procedure) |
| :--- | :---: | :---: |
| 이름 | 없음 | 지정 |
| 저장 | 저장하지 않음 | **DB 객체로 저장** |
| 컴파일 | 실행할 때마다 | 저장할 때 한 번 |
| 공유 | 불가 | 가능 |
| 다른 응용 프로그램에서 호출 | 불가 | 가능 |

이름이 있는 블록(넓은 의미의 저장 프로시저)에는 세 가지가 있다.

- **프로시저**: 기능 단위로 저장해 놓고 호출한다. 리턴 값이 **없다**.
- **함수**: 프로시저와 기능은 같고 리턴 값이 **있다**.
- **트리거**: 특정 이벤트가 발생하면 **자동으로** 실행된다.

SQL Developer의 접속 창을 펼치면 테이블, 뷰, 인덱스와 나란히 프로시저 · 함수 · 트리거 폴더가 있다. 독립된 데이터베이스 객체로 저장된다는 뜻이다.

![저장 프로시저의 호출과 실행](images/05-stored-procedure-call.svg)

---

## 3. 익명 블록

![PL/SQL 블록 구조 비교](images/04-block-structure.svg)

| 구성 | 키워드 | 역할 | 필수 |
| :--- | :--- | :--- | :---: |
| 선언부 | `DECLARE` | 실행부에서 쓸 변수 · 상수 선언 | 선택 |
| 실행부 | `BEGIN` | SQL 문과 절차적 문장 | **필수** |
| 예외처리부 | `EXCEPTION` | 실행부에서 발생한 오류 처리 | 선택 |
| 블록 끝 | `END;` | 블록 종료 | **필수** |

변수가 필요 없어 `DECLARE`를 생략하면 `BEGIN`이 블록의 시작이 된다. 블록 안에 다른 블록을 중첩할 수 있다. 익명 블록은 주로 **다른 함수나 프로시저를 테스트**할 때 쓴다.

#### [예제] 입력받은 수의 짝수 · 홀수 판별

```sql
SET SERVEROUTPUT ON;                      -- 화면 출력 켜기 (기본값 OFF)
ACCEPT num PROMPT '숫자를 입력하세요'        -- 키보드 입력을 num에 저장

DECLARE
    num1 NUMBER := &num;                  -- & : 입력받은 값을 대입할 때 사용
BEGIN
    IF MOD(num1, 2) = 0 THEN
        DBMS_OUTPUT.PUT_LINE('짝수');
    ELSE
        DBMS_OUTPUT.PUT_LINE('홀수');
    END IF;
END;
/
```

| 기호 · 명령 | 의미 |
| :---: | :--- |
| `SET SERVEROUTPUT ON` | `DBMS_OUTPUT`의 출력을 화면에 표시한다. 빠뜨리면 실행은 되지만 아무것도 보이지 않는다. |
| `:=` | **대입** 연산자 (다른 언어의 `=`) |
| `=` | **비교** 연산자 (다른 언어의 `==`) |
| `&num` | 입력받은 값으로 치환 |
| `\|\|` | 문자열 연결 |

---

## 4. 프로시저

### 4.1 왜 필요한가

새 고객을 등록할 때 고객 삽입, 담당 사원의 할당량(`quota`) 갱신, 사무소의 목표액(`target`) 갱신, 저장의 네 단계가 필요하다고 하자. 하나의 SQL 문으로는 할 수 없다.

![새 고객 삽입: 저장 프로시저가 없을 때와 있을 때](images/06-add-customer-without-vs-with.svg)

### 4.2 생성과 실행

```sql
CREATE [OR REPLACE] PROCEDURE 프로시저이름 [(파라미터1, 파라미터2, ...)]
IS                       -- 또는 AS. 선언할 변수가 없어도 반드시 적는다
    -- 변수 선언
BEGIN
    -- 쿼리 작성
EXCEPTION
    -- 예외 처리
END [프로시저이름];
/
```

- **`OR REPLACE`**: 없으면 새로 만들고, 있으면 덮어쓴다.
- 문장마다 `;`을 붙이고 `END` 뒤에도 `;`을 붙인다.
- 주석은 `--`(한 행)와 `/* ~ */`(여러 행)이다.
- **`/`**: SQL*Plus는 코드를 버퍼에 모아 두었다가 `/`를 만나야 실행한다. SQL Developer에서는 실행 버튼이 그 역할을 하지만, 여러 객체를 한 스크립트에 적을 때는 `/`가 필요하다.

```sql
-- 방법 1. EXECUTE 명령
EXECUTE 프로시저이름(인수);     -- 또는 EXEC 프로시저이름(인수);

-- 방법 2. 다른 프로시저 · 트리거 · 블록 안에서 호출 (EXECUTE 생략)
BEGIN
    프로시저이름(인수);
END;
/
```

#### [예제 5-1] 데이터 삽입 프로시저 `InsertBook`

```sql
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
```

### 4.3 파라미터

![파라미터 모드: IN · OUT · IN OUT](images/07-parameter-modes.svg)

```sql
CREATE [OR REPLACE] PROCEDURE 프로시저이름
( 파라미터1 [모드] 자료형 [:= 기본값 | DEFAULT 기본값], ... )
```

⚠ **주의**: 파라미터의 자료형에는 **자릿수와 `NOT NULL`을 지정할 수 없다.** `NUMBER`, `VARCHAR2`라고만 적는다.

#### `IN`: 호출하는 곳 → 프로시저

```sql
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
```

| 호출 | 출력 | 설명 |
| :--- | :---: | :--- |
| `EXECUTE EX_PARA_IN(10, 20, 30, 40);` | 10, 20, 30, 40 | 모두 전달 |
| `EXECUTE EX_PARA_IN(10, 20);` | 10, 20, **3, 4** | 뒤쪽은 기본값 사용 |
| `EXECUTE EX_PARA_IN(, , 30, 40);` | ❌ 오류 | 앞쪽만 비울 수 없다 |

💡 **참고**: 일부만 골라 넘기려면 `EX_PARA_IN(para1 => 10, para2 => 20, para4 => 40)`처럼 이름을 지정한다.

#### `OUT`: 프로시저 → 호출한 곳

```sql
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
```

#### `IN OUT`: 양방향

```sql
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
```

### 4.4 `SELECT … INTO`: 조회 결과를 변수에 저장

![SELECT INTO의 대응 관계](images/08-select-into.svg)

`INTO` 절은 **한 행**의 값만 저장한다. 컬럼과 변수는 개수와 자료형이 같아야 한다.

#### [예제 5-3] 평균 가격을 반환하는 프로시저 `AveragePrice`

```sql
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
```

- 결과: `책값 평균: 15791.666…`
- **검산**: 기본 10권의 합 144,500에 앞 예제로 추가한 13번(25,000)과 15번(20,000)을 더하면 189,500이고, 189,500 ÷ 12 = 15,791.67이다. 초기 상태 10권만 있으면 14,450이 나온다.

---

## 5. 변수

```sql
변수명 [CONSTANT] 자료형 [NOT NULL] [:= 값 | DEFAULT 값];
```

- 초기화하지 않으면 **`NULL`**이 들어간다.
- `NOT NULL`로 선언한 변수는 **선언과 동시에 초기화**해야 한다.
- 이름은 문자로 시작하고 중복할 수 없으며 대소문자를 구별하지 않는다. 영문, 한글, 숫자와 특수문자 `_`, `$`, `#`을 쓸 수 있다.

```sql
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
```

> ★ **파라미터와 일반 변수의 차이**
>
> | | 파라미터 | 일반 변수 |
> | :--- | :---: | :---: |
> | 모드(`IN`, `OUT`, `IN OUT`) | 있음 | **없음** |
> | 길이 지정 (`VARCHAR2(20)`) | ❌ | ✅ |
> | `NOT NULL` | ❌ | ✅ (초기화 필수) |
> | 선언 위치 | 이름 뒤 괄호 안 | `IS`와 `BEGIN` 사이 |

---

## 6. 자료형

| 종류 | 설명 | 예 |
| :--- | :--- | :--- |
| **스칼라형** | 값 하나 | `NUMBER`, `CHAR`, `VARCHAR2`, `DATE`, `BOOLEAN` |
| **참조형** | 테이블 컬럼이나 행의 자료형을 가져온다 | `%TYPE`, `%ROWTYPE` |
| **복합형** | 여러 값을 묶어 사용자가 정의한다 | 레코드, 컬렉션 |
| **LOB형** | 대용량 데이터 | `BLOB`, `CLOB` |

### 6.1 참조형

![참조형: %TYPE과 %ROWTYPE](images/09-reference-types.svg)

```sql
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
```

장점은 두 가지이다. 컬럼 정의가 변경되어도 **소스코드를 수정할 필요가 없고**, 컬럼 정의를 정확히 몰라도 변수를 선언할 수 있다.

### 6.2 복합형

![복합형: 레코드와 컬렉션](images/10-record-and-collection.svg)

#### 레코드(Record)

```sql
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
```

자바 클래스로 쓰면 다음과 같다. `TYPE … IS RECORD`는 클래스 정의, `book1 BOOK;`은 객체 선언에 해당한다.

```java
public class BOOK { int bookid; String bookname; String publisher; int price; }

BOOK book1 = new BOOK();
book1.bookid = 21;
book1.bookname = "데이터베이스";
```

⚠ **주의**: 자바의 `book2 = book1`은 **참조**를 복사하지만 PL/SQL의 `book2 := book1`은 **값**을 복사한다.

#### 컬렉션(Collection)

![컬렉션 세 가지](images/11-collection-types.svg)

```sql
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
```

- 연관 배열은 `(키, 값)` 쌍이다. 인덱스형은 정수(`BINARY_INTEGER`, `PLS_INTEGER`) 또는 문자(`VARCHAR2(길이)`)이며 음수도 쓸 수 있다. 문자 인덱스는 **자동 정렬**되므로 `'대구'`, `'구미'` 순으로 넣어도 `FIRST`는 `'구미'`이다.
- VARRAY와 중첩 테이블의 인덱스는 **1부터** 시작한다.
- 생성자로 초기화하기 전에는 요소를 읽거나 쓸 수 없다. 크기 5인 VARRAY를 4개로 초기화하면 다섯 번째는 참조할 수 없지만, `NULL`로라도 초기화했다면 참조할 수 있다.

**레코드 + 연관 배열 = 테이블 전체**

```sql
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
```

#### 컬렉션 메소드 (`컬렉션명.메소드명`)

| 메소드 | 설명 | 연관 배열 | VARRAY | 중첩 테이블 |
| :--- | :--- | :---: | :---: | :---: |
| `DELETE` | 모든 요소 삭제 | ○ | ○ | ○ |
| `DELETE(3)` · `DELETE(3, 5)` | 인덱스 3 · 인덱스 3~5 삭제 | ○ | **✕** | ○ |
| `TRIM` · `TRIM(n)` | 맨 끝에서 1개 · n개 삭제 | ✕ | ○ | ○ |
| `EXTEND` · `EXTEND(n)` | 맨 끝에 `NULL` 요소 1개 · n개 추가 | ✕ | ○ | ○ |
| `EXTEND(n, i)` | i번째 요소를 맨 끝에 n개 복사 | ✕ | ○ | ○ |
| `EXISTS(n)` | n번 요소가 있으면 `TRUE` | ○ | ○ | ○ |
| `FIRST` · `LAST` | 첫 · 마지막 인덱스. 비어 있으면 `NULL` | ○ | ○ | ○ |
| `COUNT` | 현재 요소 개수 | ○ | ○ | ○ |
| `LIMIT` | 가질 수 있는 최대 개수 | `NULL` | 선언한 크기 | `NULL` |
| `PRIOR(n)` · `NEXT(n)` | 앞 · 뒤 인덱스. 없으면 `NULL` | ○ | ○ | ○ |

⚠ **교안 보충**: 교안 51쪽에는 VARRAY의 `COUNT`와 `LIMIT`가 항상 같다고 되어 있으나, 이는 배열을 가득 채웠을 때만 성립한다. `VARRAY(5)`를 3개로 초기화하면 `COUNT = 3`, `LIMIT = 5`이다.

---

[🏠 데이터베이스](../README.md) · [↑ 9-2주차](README.md) · [9-2-2. 제어문 · 커서 · 예외 ▶](9-2-2-control-cursor-exception.md)
