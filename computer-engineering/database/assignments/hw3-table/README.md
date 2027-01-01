[🏠 데이터베이스](../../README.md) · [◀ 과제 2](../hw2-sql/README.md) · [과제 4 ▶](../hw4-procedure-trigger/README.md)

---

# 과제 3: 테이블 생성과 데이터 입력

> **요구사항**: 학생, 교수, 학과, 상담 테이블을 설계하고, 관련 표(컬럼, 이름, 자료형, 제약조건)와 생성 SQL을 작성한 뒤 각 테이블에 데이터를 10개 이상 입력한다.  
> **관련 주차**: [6주차 데이터 정의어](../../week06-ddl/README.md), [11주차 ER 사상](../../week11-data-modeling-2/README.md)  
> **코드**: [hw3.sql](hw3.sql)

---

## 1. 설계

![학과, 교수, 학생, 상담 ER 다이어그램](images/01-consult-erd.svg)

- 학과와 교수, 학과와 학생은 1:N이므로 N쪽인 `Professor`, `Student`에 `DeptID`를 외래키로 둔다.
- 학생과 교수는 상담을 통한 M:N이므로 교차 테이블 `Consult`를 만든다. 같은 학생이 같은 교수와 여러 번 상담할 수 있으므로 `(StuID, ProfID)`가 아니라 별도의 `ConID`를 기본키로 한다.

### 관련 표

**학과 (Department)**

| 속성 | 컬럼 이름 | 자료형 | 제약조건 |
| :--- | :--- | :--- | :--- |
| 학과번호 | DeptID | NUMBER | 기본키 |
| 학과명 | DeptName | VARCHAR2(30) | NOT NULL, UNIQUE |
| 학과사무실 | Office | VARCHAR2(30) | |

**교수 (Professor)**

| 속성 | 컬럼 이름 | 자료형 | 제약조건 |
| :--- | :--- | :--- | :--- |
| 교수번호 | ProfID | NUMBER | 기본키 |
| 교수명 | ProfName | VARCHAR2(20) | NOT NULL |
| 학과번호 | DeptID | NUMBER | NOT NULL, 외래키 → Department |
| 연구실 | Lab | VARCHAR2(30) | |

**학생 (Student)**

| 속성 | 컬럼 이름 | 자료형 | 제약조건 |
| :--- | :--- | :--- | :--- |
| 학번 | StuID | NUMBER | 기본키 |
| 이름 | StuName | VARCHAR2(20) | NOT NULL |
| 학과번호 | DeptID | NUMBER | NOT NULL, 외래키 → Department |
| 학년 | Grade | NUMBER(1) | NOT NULL, 1~4 |

**상담 (Consult)**

| 속성 | 컬럼 이름 | 자료형 | 제약조건 |
| :--- | :--- | :--- | :--- |
| 상담번호 | ConID | NUMBER | 기본키 |
| 학번 | StuID | NUMBER | NOT NULL, 외래키 → Student |
| 교수번호 | ProfID | NUMBER | NOT NULL, 외래키 → Professor |
| 상담일 | ConDate | DATE | NOT NULL, 기본값 SYSDATE |

---

## 2. 데이터베이스 환경 준비

과제의 주의사항에 따라 새 PDB를 만들고, 열고, 저장소와 권한을 설정한다.

![PDB 생성부터 테이블 생성까지](images/02-pdb-and-tablespace.svg)

```sql
-- SYS 계정 (SYSDBA)으로 실행한다
CREATE PLUGGABLE DATABASE MY_PDB
  ADMIN USER pdbadmin IDENTIFIED BY 비밀번호
  FILE_NAME_CONVERT = ('원본경로/pdbseed/', '대상경로/my_pdb/');

ALTER PLUGGABLE DATABASE MY_PDB OPEN;
ALTER SESSION SET CONTAINER = MY_PDB;

CREATE TABLESPACE MY_DATA
  DATAFILE '대상경로/my_pdb/my_data01.dbf' SIZE 100M AUTOEXTEND ON NEXT 10M;

CREATE USER hw_user IDENTIFIED BY 비밀번호 DEFAULT TABLESPACE MY_DATA;
GRANT CONNECT, RESOURCE TO hw_user;
ALTER USER hw_user QUOTA UNLIMITED ON MY_DATA;
```

| 용어 | 의미 |
| :--- | :--- |
| PDB (Pluggable Database) | 컨테이너 데이터베이스(CDB) 안의 독립된 데이터베이스. PDB 안의 사용자 이름에는 `C##`을 붙이지 않는다. |
| 테이블스페이스 | 테이블이 저장되는 **논리적** 저장 단위 |
| 데이터 파일 | 테이블스페이스의 내용을 담는 **물리적** 파일(.dbf) |
| AUTOEXTEND | 공간이 부족할 때 데이터 파일을 자동으로 늘리는 옵션 |

> ⚠ **주의**: 처음 작성한 스크립트는 테이블스페이스 `MY_DATA`를 만들고도 사용자에게 `USERS`의 할당량만 주었다. 새로 만든 PDB에는 `USERS` 테이블스페이스가 없을 수 있고, 있더라도 테이블이 `MY_DATA`에 저장되지 않는다. `DEFAULT TABLESPACE`와 `QUOTA`를 모두 `MY_DATA`로 맞춘다.

SQL Developer로 일반 계정에 접속할 때는 SID가 아니라 **서비스 이름** `MY_PDB`를 입력한다.

---

## 3. 테이블 생성

```sql
CREATE TABLE Department (
    DeptID    NUMBER        CONSTRAINT pk_department PRIMARY KEY,
    DeptName  VARCHAR2(30)  NOT NULL CONSTRAINT uq_department_name UNIQUE,
    Office    VARCHAR2(30)
);

CREATE TABLE Professor (
    ProfID    NUMBER        CONSTRAINT pk_professor PRIMARY KEY,
    ProfName  VARCHAR2(20)  NOT NULL,
    DeptID    NUMBER        NOT NULL CONSTRAINT fk_professor_dept REFERENCES Department(DeptID),
    Lab       VARCHAR2(30)
);

CREATE TABLE Student (
    StuID     NUMBER        CONSTRAINT pk_student PRIMARY KEY,
    StuName   VARCHAR2(20)  NOT NULL,
    DeptID    NUMBER        NOT NULL CONSTRAINT fk_student_dept REFERENCES Department(DeptID),
    Grade     NUMBER(1)     NOT NULL CONSTRAINT ck_student_grade CHECK (Grade BETWEEN 1 AND 4)
);

CREATE TABLE Consult (
    ConID     NUMBER        CONSTRAINT pk_consult PRIMARY KEY,
    StuID     NUMBER        NOT NULL CONSTRAINT fk_consult_student REFERENCES Student(StuID),
    ProfID    NUMBER        NOT NULL CONSTRAINT fk_consult_prof REFERENCES Professor(ProfID),
    ConDate   DATE          DEFAULT SYSDATE NOT NULL
);
```

외래키가 참조하는 **부모 테이블을 먼저** 만든다. 삭제는 반대로 `Consult` → `Student`, `Professor` → `Department` 순서이다.

## 4. 데이터 입력과 확인

입력 전체는 [hw3.sql](hw3.sql)에 있다. 각 테이블에 10행씩 입력한다.

```sql
INSERT INTO Department (DeptID, DeptName, Office) VALUES (10, '컴퓨터공학과', '공학관 101호');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (101, '김교수', 10, 'A-1');
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202401, '학생1', 10, 1);
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (1, 202401, 101, DATE '2026-04-01');
```

네 테이블을 조인하여 외래키가 올바르게 이어졌는지 확인한다.

```sql
SELECT s.StuName, d.DeptName, p.ProfName, c.ConDate
FROM   Consult c
       JOIN Student    s ON c.StuID  = s.StuID
       JOIN Professor  p ON c.ProfID = p.ProfID
       JOIN Department d ON s.DeptID = d.DeptID
ORDER  BY c.ConDate;
```

---

## 5. 처음 작성한 코드에서 고친 점

| 항목 | 처음 | 수정 | 이유 |
| :--- | :--- | :--- | :--- |
| 날짜 입력 | `'2026-04-01'` | `DATE '2026-04-01'` | 문자열은 세션의 `NLS_DATE_FORMAT`에 따라 ORA-01861 오류가 난다. |
| 외래키 | NULL 허용 | `NOT NULL` | 학과 없는 학생, 학생 없는 상담이 저장되는 것을 막는다. |
| 제약조건 | 이름 없음 | `pk_`, `fk_`, `ck_` 이름 지정 | `SYS_C00…` 대신 이름이 오류 메시지에 나온다. |
| INSERT | 열 목록 생략 | 열 목록 명시 | 열이 추가되어도 기존 INSERT가 동작한다. |
| DROP | 첫 실행부터 실행 | 주석 처리 | 테이블이 없는 첫 실행에서 ORA-00942 오류가 난다. |

> 💡 **참고**: 생성, 입력, 조인 SQL은 SQLite에서 외래키 검사를 켜고 확인하였다(`DATE` 리터럴과 `SYSDATE`는 SQLite 문법으로 바꾸어 실행). PDB와 테이블스페이스 명령은 Oracle 전용이므로 경로와 비밀번호를 환경에 맞게 바꾸어 실행한다.

---

[🏠 데이터베이스](../../README.md) · [◀ 과제 2](../hw2-sql/README.md) · [과제 4 ▶](../hw4-procedure-trigger/README.md)
