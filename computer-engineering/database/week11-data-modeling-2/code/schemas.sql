/* 11주차 : ER 다이어그램을 사상한 관계형 스키마의 DDL (Oracle)
   참조되는 테이블을 먼저 만든다. 삭제는 역순으로 한다. */

-- ===== 1. 마당대학 =====
CREATE TABLE Professor (
    ssn       VARCHAR2(20) PRIMARY KEY,
    name      VARCHAR2(40) NOT NULL,
    age       NUMBER(3),
    rank      VARCHAR2(20),
    specialty VARCHAR2(40)
);

CREATE TABLE Dept (
    dno    NUMBER       PRIMARY KEY,
    dname  VARCHAR2(40) NOT NULL,
    office VARCHAR2(40),
    chair  VARCHAR2(20) NOT NULL UNIQUE,                   -- run : 1:1이므로 UNIQUE, 전체 참여이므로 NOT NULL
    CONSTRAINT fk_dept_chair FOREIGN KEY (chair) REFERENCES Professor(ssn)
);

CREATE TABLE Graduate (
    ssn      VARCHAR2(20) PRIMARY KEY,
    name     VARCHAR2(40) NOT NULL,
    age      NUMBER(3),
    deg_prog VARCHAR2(10) CHECK (deg_prog IN ('석사', '박사')),
    major    NUMBER NOT NULL,                              -- major : 전공학과가 하나씩 있다
    advisor  VARCHAR2(20),                                 -- advisor : 최상위 선임은 NULL
    CONSTRAINT fk_grad_major   FOREIGN KEY (major)   REFERENCES Dept(dno),
    CONSTRAINT fk_grad_advisor FOREIGN KEY (advisor) REFERENCES Graduate(ssn)
);

CREATE TABLE Project (
    pid        NUMBER PRIMARY KEY,
    sponsor    VARCHAR2(40),
    start_date DATE,
    end_date   DATE,
    budget     NUMBER,
    manager    VARCHAR2(20) NOT NULL,                      -- manage : 1:N, 전체 참여
    CONSTRAINT fk_proj_manager FOREIGN KEY (manager) REFERENCES Professor(ssn),
    CONSTRAINT ck_proj_period  CHECK (start_date <= end_date)
);

CREATE TABLE Work_Dept (
    ssn      VARCHAR2(20),
    dno      NUMBER,
    pct_time NUMBER(3) CHECK (pct_time BETWEEN 0 AND 100),
    CONSTRAINT pk_work_dept PRIMARY KEY (ssn, dno),
    CONSTRAINT fk_wd_prof FOREIGN KEY (ssn) REFERENCES Professor(ssn),
    CONSTRAINT fk_wd_dept FOREIGN KEY (dno) REFERENCES Dept(dno)
);

CREATE TABLE Work_In (
    ssn VARCHAR2(20),
    pid NUMBER,
    CONSTRAINT pk_work_in PRIMARY KEY (ssn, pid),
    CONSTRAINT fk_wi_prof FOREIGN KEY (ssn) REFERENCES Professor(ssn),
    CONSTRAINT fk_wi_proj FOREIGN KEY (pid) REFERENCES Project(pid)
);

CREATE TABLE Work_Prog (
    ssn VARCHAR2(20),
    pid NUMBER,
    CONSTRAINT pk_work_prog PRIMARY KEY (ssn, pid),
    CONSTRAINT fk_wp_grad FOREIGN KEY (ssn) REFERENCES Graduate(ssn),
    CONSTRAINT fk_wp_proj FOREIGN KEY (pid) REFERENCES Project(pid)
);

-- ===== 2. 일반기업 =====
CREATE TABLE DEPARTMENT (
    Deptno   NUMBER       PRIMARY KEY,
    Deptname VARCHAR2(40) NOT NULL,
    Floor    NUMBER
);

CREATE TABLE EMPLOYEE (
    Empno   NUMBER       PRIMARY KEY,
    Empname VARCHAR2(40) NOT NULL,
    Title   VARCHAR2(20),
    City    VARCHAR2(20),                                  -- 복합 속성 Address는 단순 속성만 저장
    Ku      VARCHAR2(20),
    Dong    VARCHAR2(20),
    Salary  NUMBER,
    Dno     NUMBER NOT NULL REFERENCES DEPARTMENT(Deptno)  -- BELONGS
);

CREATE TABLE PROJECT_C (                                   -- 마당대학의 Project와 이름이 겹쳐 _C를 붙임
    Projno    NUMBER PRIMARY KEY,
    Projname  VARCHAR2(40),
    Budget    NUMBER,
    Manager   NUMBER NOT NULL UNIQUE REFERENCES EMPLOYEE(Empno),  -- MANAGES : 1:1, 프로젝트가 전체 참여
    StartDate DATE
);

CREATE TABLE SUPPLIER (
    Suppno   NUMBER PRIMARY KEY,
    Suppname VARCHAR2(40),
    Credit   VARCHAR2(10)
);

CREATE TABLE PART (
    Partno   NUMBER PRIMARY KEY,
    Partname VARCHAR2(40),
    Price    NUMBER,
    UpPartno NUMBER REFERENCES PART(Partno)                -- CONTAINS : 최상위 부품은 NULL
);

CREATE TABLE DEPENDENT (                                   -- 약한 개체
    Empno   NUMBER REFERENCES EMPLOYEE(Empno) ON DELETE CASCADE,
    Depname VARCHAR2(40),
    Sex     CHAR(1) CHECK (Sex IN ('M', 'F')),
    PRIMARY KEY (Empno, Depname)
);

CREATE TABLE WORKS_FOR (
    Empno          NUMBER REFERENCES EMPLOYEE(Empno),
    Projno         NUMBER REFERENCES PROJECT_C(Projno),
    Duration       NUMBER,
    Responsibility VARCHAR2(40),
    PRIMARY KEY (Empno, Projno)
);

CREATE TABLE SUPPLY (                                      -- 3진 관계
    Suppno   NUMBER REFERENCES SUPPLIER(Suppno),
    Projno   NUMBER REFERENCES PROJECT_C(Projno),
    Partno   NUMBER REFERENCES PART(Partno),
    Quantity NUMBER CHECK (Quantity > 0),
    PRIMARY KEY (Suppno, Projno, Partno)
);

CREATE TABLE PROJ_LOC (                                    -- 다중값 속성
    Projno   NUMBER REFERENCES PROJECT_C(Projno),
    Location VARCHAR2(40),
    PRIMARY KEY (Projno, Location)
);

-- ===== 3. 고객주문 (연습문제 08) =====
-- '#'은 오라클 식별자에 쓸 수 있지만 이식성을 위해 _no로 바꾸었다
CREATE TABLE Cust (
    Cust_no NUMBER PRIMARY KEY,
    Cname   VARCHAR2(40) NOT NULL,
    Street  VARCHAR2(40),
    City    VARCHAR2(20),
    State   VARCHAR2(20),
    Zip     VARCHAR2(10),
    Phone   VARCHAR2(20)
);

CREATE TABLE Product (
    Prod_no       NUMBER PRIMARY KEY,
    Description   VARCHAR2(100),
    StandardPrice NUMBER
);

CREATE TABLE Invoice (
    Invoice_no    NUMBER PRIMARY KEY,
    InvoiceDate   DATE,                                    -- DATE는 예약어이므로 열 이름으로 쓸 수 없다
    TotalOrderAmt NUMBER,
    Terms         VARCHAR2(40),
    ShipVia       VARCHAR2(40),
    Cust_no       NUMBER NOT NULL REFERENCES Cust(Cust_no) -- Place : Invoice 쪽 (1,1)
);

CREATE TABLE LineItem (
    Invoice_no NUMBER REFERENCES Invoice(Invoice_no),
    Prod_no    NUMBER REFERENCES Product(Prod_no),
    SellPrice  NUMBER,
    Quantity   NUMBER CHECK (Quantity > 0),
    PRIMARY KEY (Invoice_no, Prod_no)
);
