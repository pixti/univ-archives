[🏠 데이터베이스](../README.md) · [◀ 5주차](../week05-dml/README.md) · [9-1주차 ▶](../week09-1-sql-functions/README.md)

---

# 6주차: SQL 기초 — 데이터 정의어(DDL: Oracle PDB · CREATE · 제약조건 · ALTER · DROP)

> **교재**: 『오라클로 배우는 데이터베이스 개론과 실습 2판』 Chapter 03-5 (데이터 정의어)  
> **표시 범례**: ★ 핵심 / 시험 빈출 · ⚠ **주의** 실수·오류 빈발 · 💡 **참고** 심화·실무 팁 · ✅ 올바른 예 / ❌ 잘못된 예

---

## 1. 데이터 정의어(DDL)와 오라클 데이터베이스 아키텍처

데이터를 입력·검색하기 전에 먼저 데이터베이스와 테이블의 **구조(스키마)**를 정의해야 한다.

```text
( 데이터베이스 생성 ) → ( 테이블 생성 ) → ( 데이터 입력/수정/삭제: DML ) → ( 데이터 검색: SELECT )
```

- **데이터 정의어(DDL, Data Definition Language)** 3대 명령:
  - **`CREATE`**: 데이터베이스 및 내부 객체(테이블, 뷰, 인덱스 등)의 **구조 정의**
  - **`ALTER`**: 이미 생성된 객체의 **구조 변경** (데이터가 들어 있는 테이블에도 사용 가능)
  - **`DROP`**: 생성된 객체 **완전 삭제** (구조 + 데이터 모두 소멸)
- 💡 **참고**: DDL은 DML에 비해 **DBMS 제품별 문법 차이가 크다**. 특히 Oracle은 멀티테넌트(`CDB`/`PDB`) 아키텍처와 고유 자료형(`VARCHAR2`, `NUMBER`)을 사용하므로 내부 구조를 먼저 이해해야 한다.

### 1.1 오라클 멀티테넌트(CDB/PDB)와 시스템 구조

물리적인 서버 1대에 여러 개의 독립된 데이터베이스를 운영하기 위해, Oracle 12c 이후부터는 **CDB(Container Database)** 안에 여러 개의 **PDB(Pluggable Database)**를 논리적으로 탑재하는 멀티테넌트 구조를 사용한다.

![Oracle 멀티테넌트 구조와 시스템 구성](images/oracle-cdb-pdb-architecture.svg)

#### Oracle Database System의 2대 축
| 구분 | 구성 요소 | 역할 |
| :--- | :--- | :--- |
| **Instance (인스턴스)** | **메모리(SGA/PGA) + 프로세스** | 데이터베이스를 운영하는 실행 환경 (일반 서버당 1개 실행) |
| **Database (데이터베이스)** | **물리적 파일 집합** | 데이터를 영구 저장하는 디스크 파일 |

#### 표 4-10 오라클 주요 물리 파일 3종 ★
| 파일 종류 | 역할 및 특징 |
| :--- | :--- |
| **데이터 파일 (Data Files, `*.dbf`)** | OS 상에 물리적으로 존재하며 사용자 데이터와 객체(테이블·인덱스)를 저장 |
| **온라인 리두 로그 (Online Redo Log)** | 데이터의 **모든 변경 사항을 기록**하여 장애 복구에 사용 (최소 2개 그룹 유지) |
| **컨트롤 파일 (Control File, `*.ctl`)** | 데이터 파일·로그 파일의 위치 정보 및 DB 구조 변경 사항을 자동 기록. **마운트·오픈의 필수 파일** |

### 1.2 오라클 시작·종료 4단계 (`OPEN MODE`) ★

![오라클 시작/종료 4단계와 PDB 생성·삭제 라이프사이클](images/oracle-open-mode-lifecycle.svg)

- **시작 단계**: `Shutdown (종료)` → `Nomount (노마운트)` → `Mount (마운트)` → `Open (시작)`
- **종료 단계**: `Open` → `Mount` → `Nomount` → `Shutdown`

| 단계 | 연결된 리소스 | 상태 및 가능 작업 |
| :--- | :--- | :--- |
| **1. Shutdown** | 없음 (사용 불가) | 인스턴스 미존재, 파일 접근 불가. 기동하려면 `SYSDBA`/`SYSOPER` 권한 필요 |
| **2. Nomount** | **인스턴스**만 시작 | 메모리 + 프로세스 실행 환경만 준비 (`Instance Open`) |
| **3. Mount** | **인스턴스 + 컨트롤 파일** | 컨트롤 파일을 읽어 CDB·PDB 구조 인지. DB 구조 관리·삭제 단계 (신규 PDB의 초기 상태!) |
| **4. Open** | **인스턴스 + 컨트롤 파일 + 데이터/리두 파일** | 실제 서비스 실행 단계. 일반 사용자 접속 및 SQL 실행 가능 |

---

## 2. Oracle PDB 생성과 삭제

### 2.1 신규 PDB 생성 4단계 (`SYS` 또는 `SYSTEM` 계정 접속)

단순히 `CREATE PLUGGABLE DATABASE`만 실행하면 `MOUNTED` 상태에 머물러 사용할 수 없으므로, 반드시 아래 **4단계**를 순서대로 수행한다.

```sql
-- ① PDB 생성: 기본 템플릿 PDB$SEED를 복제하여 testpdb + 관리자 testmgr 생성
CREATE PLUGGABLE DATABASE testpdb
ADMIN USER testmgr IDENTIFIED BY 4321
-- [ROLES=(DBA | PDB_DBA)]
FILE_NAME_CONVERT=('pdbseed', 'TESTPDB');

-- 상태 확인: 생성 직후 TESTPDB의 OPEN_MODE는 MOUNTED
SHOW PDBS;

-- ② 생성된 PDB 활성화 (OPEN) 및 재시작 시 상태 유지(SAVE STATE)
ALTER PLUGGABLE DATABASE testpdb OPEN READ WRITE;  -- 기본값 READ WRITE / READ ONLY / RESTRICTED / FORCE
ALTER PLUGGABLE DATABASE testpdb SAVE STATE;       -- ★ 미설정 시 CDB 재시작 때 MOUNTED로 멈춤!
-- (상태 저장 취소: ALTER PLUGGABLE DATABASE testpdb DISCARD STATE;)

-- ③ PDB 관리자 계정에 권한 부여 (★ 반드시 해당 PDB 컨테이너로 이동 후 실행!)
ALTER SESSION SET CONTAINER = testpdb;
GRANT RESOURCE, DBA TO testmgr;

-- ④ 데이터가 저장될 논리 공간(Tablespace)과 물리 파일(Datafile) 생성
CREATE TABLESPACE testtbls
DATAFILE 'testtbls.dbf' SIZE 64M AUTOEXTEND ON;    -- 초기 64MB, 초과 시 자동 확장
```

> 💡 **참고 — PDB와 테이블스페이스의 연결 및 조회**  
> - `ALTER SESSION SET CONTAINER = testpdb;`로 해당 PDB 안에 접속한 상태에서 테이블스페이스를 만들면 자동으로 그 PDB에 소속된다(별도 연결 명령 없음).
> - 테이블스페이스는 **PDB 간 공유되지 않으며**, 이름이 같아도 완전히 별개의 공간이다.
> - 생성 확인 딕셔너리 조회 (`CON_ID = 1`은 `CDB$ROOT`, `2`는 `PDB$SEED`이므로 `CON_ID > 2` 필터):
>   ```sql
>   -- 테이블스페이스 조회 (해당 PDB가 OPEN 상태여야 함)
>   SELECT df.con_id, p.name AS pdb_name, p.open_mode, tablespace_name
>   FROM   cdb_tablespaces df, v$pdbs p
>   WHERE  df.con_id = p.con_id AND p.con_id > 2;
>
>   -- 물리 데이터 파일 조회
>   SELECT df.con_id, p.name AS pdb_name, tablespace_name, file_name
>   FROM   cdb_data_files df, v$pdbs p
>   WHERE  df.con_id = p.con_id AND p.con_id > 2;
>   ```

### 2.2 PDB 종료 · 삭제 (`DROP`) · 다른 CDB로 재장착 (`PLUG`)

PDB를 삭제하려면 반드시 **`CDB$ROOT`로 이동**하고 해당 PDB를 **`CLOSE`(MOUNTED 상태)**해야 한다.

```sql
-- 1. CDB 루트로 세션 이동
ALTER SESSION SET CONTAINER = CDB$ROOT;

-- 2. 대상 PDB 종료 (오라클 전체 종료가 아니라 해당 PDB만 MOUNTED 상태로 전환)
ALTER PLUGGABLE DATABASE testpdb CLOSE IMMEDIATE;

-- 3. (백업·이관이 필요할 때만) UNPLUG — XML 메타데이터 또는 .pdb 파일로 추출
ALTER PLUGGABLE DATABASE testpdb UNPLUG INTO '/oracle/data/testpdb.pdb';

-- 4. PDB 제거 (2가지 옵션 중 택 1)
DROP PLUGGABLE DATABASE testpdb KEEP DATAFILES;       -- 기본 옵션: 물리 파일 보존 (선 UNPLUG 필수!)
DROP PLUGGABLE DATABASE testpdb INCLUDING DATAFILES;  -- 물리 데이터 파일까지 완전 삭제 (3번 생략 가능)
```

- **추출한 PDB를 다른 CDB에 장착(Plug)**:
  - **`COPY`**: 데이터 파일을 복사해 새 PDB 생성 (**다른 물리 서버**로 이동할 때)
  - **`NOCOPY`**: 기존 데이터 파일을 그대로 사용 (**같은 서버 내** 이동할 때)
  ```sql
  CREATE PLUGGABLE DATABASE testpdb USING '/oracle/data/testpdb.pdb' COPY;
  ```

---

## 3. 테이블 생성 (`CREATE TABLE`)

![실습 테이블 관계 스키마 NewCustomer - NewOrders - NewBook](images/madang-new-schema-erd.svg)

### 3.1 `CREATE TABLE` 4가지 작성 형식과 `TABLESPACE`

1. **기본형식 (1)** — 컬럼명과 데이터 타입만 지정
2. **기본형식 (2)** — 컬럼 레벨 제약조건 (제약이름 생략)
3. **기본형식 (3)** — 컬럼 레벨 제약조건 + `CONSTRAINT 제약이름` 명시
4. **기본형식 (4)** — **테이블 레벨** 제약조건 일괄 선언 (복합키 필수, 가독성 최고 권장)

```sql
CREATE TABLE 테이블이름 (
    컬럼이름1  데이터유형 [DEFAULT 기본값] [CONSTRAINT 제약이름 NOT NULL],  -- 컬럼 레벨
    컬럼이름2  데이터유형,
    ...
    CONSTRAINT PK_테이블 PRIMARY KEY (컬럼이름1),                           -- 테이블 레벨
    CONSTRAINT FK_참조   FOREIGN KEY (컬럼이름2) REFERENCES 부모(컬럼) [옵션],
    CONSTRAINT UK_유일   UNIQUE (컬럼이름2),
    CONSTRAINT CK_검사   CHECK (조건식)
) TABLESPACE "TESTTBLS";  -- ★ 생략 시 사용자 기본(시스템) 테이블스페이스에 저장되므로 지정 권장!
```

### 3.2 기존 테이블 복사 (`CTAS`: Create Table As Select)

```sql
-- 1) 구조 + 데이터 모두 복사
CREATE TABLE NewBook AS SELECT * FROM Book;

-- 2) 데이터 없이 '테이블 구조(스키마)'만 복사 (WHERE 절에 항상 거짓인 조건 부여)
CREATE TABLE NewBook AS SELECT * FROM Book WHERE 1 = 2;
```
> ⚠ **주의 — CTAS 복사 시 상속되지 않는 항목**  
> CTAS로 테이블을 복제하면 컬럼명·자료형·`NOT NULL` 일부만 복사되며, **`PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK`, `DEFAULT`, `IDENTITY` 속성은 상속되지 않는다.** (`IDENTITY` 컬럼은 단순 `NUMBER`로 변환됨)

### 3.3 테이블명 · 컬럼명 명명 규칙
- 길이: 최대 `30 byte` (Oracle 12c R2 이후 **`128 byte`**).
- 허용 문자: 영문·한글·숫자·특수문자(`_`, `$`, `#`)만 가능하며 **반드시 문자로 시작**해야 한다.
- `SELECT`, `FROM` 같은 SQL 예약어나 특수문자 남용은 지양한다.

---

## 4. Oracle 자료형 (Data Type) 완전 정리 ★

![Oracle 주요 자료형 해부](images/oracle-data-types.svg)

### 4.1 문자 자료형 (`CHAR` vs `VARCHAR2` & 바이트 단위)

| 자료형 | 길이 방식 | 최대 크기 | 특징 및 용도 |
| :--- | :---: | :---: | :--- |
| **`CHAR(n)`** | **고정 길이** | 2,000 byte (기본 1B) | 짧은 값 입력 시 남는 공간을 공백으로 채움. 주민번호·국가코드 등 일정 길이 |
| **`VARCHAR2(n)`** | **가변 길이** | 4,000 byte (기본 1B) | 실제 입력된 데이터 크기만큼만 할당. 이름·주소 등 가변 길이 (가장 널리 사용) |
| **`NCHAR(n)` / `NVARCHAR2(n)`** | 고정/가변 유니코드 | 2,000 / 4,000 byte | 다국어 지원, **글자 수(`CHAR`) 단위** 기준 (`BYTE` 단위 사용 불가) |
| `LONG` | 가변 문자 | 2 GB | 구형 타입 — 현대에는 **`CLOB`** 사용 권장 |

- **길이 단위 (`BYTE` vs `CHAR`)**:
  - `VARCHAR2(60)` = `VARCHAR2(60 BYTE)`(기본): UTF-8(한글 1자 = **3 byte**, 영어 1자 = **1 byte**) 환경에서 영어 60자 또는 **한글 20자** 저장.
  - `VARCHAR2(60 CHAR)` = `NVARCHAR2(60)`: 영어·한글 구분 없이 **60글자** 저장.
- **크기 확인 함수**: `LENGTH(col)`(글자 수), `LENGTHB(col)`(문자열 바이트 수), `VSIZE(col)`(문자·숫자·날짜 모든 타입의 내부 저장 바이트 수).
  ```sql
  SELECT publisher, LENGTH(publisher) AS "길이", VSIZE(publisher) AS "바이트"
  FROM   Book;
  -- 예: '굿스포츠' → 길이 4, 바이트 12 (UTF-8 3바이트 × 4)
  ```

### 4.2 숫자 자료형 (`NUMBER(P, S)`) ★

Oracle은 `INTEGER`, `DECIMAL`로 선언해도 내부적으로 모두 **`NUMBER`** 타입으로 변환해 저장한다(`FLOAT`, `BINARY_FLOAT`, `BINARY_DOUBLE` 제공).

- **`P` (Precision, 전체 유효 자릿수)**: `1 ~ 38` (기본 `38`).
- **`S` (Scale, 소수점 자릿수)**: `-84 ~ 127` (기본 `0`).
- **핵심 규칙 4가지**:
  1. **정수부 최대 자릿수** = `P - S` (`S >= 0`일 때).
  2. **`S > 0` (양수)**: 소수점 `(S + 1)`째 자리에서 **반올림**한다.
  3. **`S < 0` (음수)**: 정수부 오른쪽 끝에서 `|S|`째 자리에서 **반올림**한다.
  4. **`S > P` (스케일이 더 큰 경우)**: 정수부는 **반드시 `0`만 허용**되며, 소수 `S`자리 중 **0이 아닌 유효숫자는 최대 `P`개**까지만 허용된다.

#### 교안 슬라이드 46 — `NUMBER` 6가지 케이스 완전 분석
| 정의 | 입력 값 (`VALUES`) | 저장 결과 / 오류 | 해설 |
| :--- | :--- | :--- | :--- |
| `NUMBER` | `10`, `10.9999`, `-2000` | 그대로 저장 | `P, S` 생략 시 범위 내 모든 숫자 가변 저장 |
| `NUMBER(10)` | `10.11` / `10.71` | `10` / `11` | `S = 0` 기본 → 소수 첫째 자리에서 반올림 |
| `NUMBER(*, 3)` | `12345678.22` | `12345678.22` | `*`는 38자리 내 자동 할당, 소수 3자리까지 |
| `NUMBER(5, 3)` | `12.1234` / `123.123` | `12.123` / **❌ 오류** | 정수부 최대 `5-3 = 2`자리(`123`은 자릿수 초과!) |
| `NUMBER(5, -2)` | `123.12` / `12.123` | `100` / `0` | `S = -2` → 정수 두 번째 자리(십의 자리)에서 반올림 |
| `NUMBER(3, 5)` | `0.00123`, `0.10203` / `1.12345` | 정상 / **❌ 오류** | 소수 5자리·0 외 유효숫자 3개 이하. `1.12345`는 정수부≠0 오류 |

### 4.3 날짜 자료형 & 대용량 LOB 자료형
- **날짜형**: `DATE`(연·월·일·시·분·초 `YYYY-MM-DD HH24:MI:SS`), `TIMESTAMP`(DATE + **밀리초 `.FF`**).
- **LOB (Large Object)**:
  - `CLOB` / `NCLOB`: 대용량 문자(텍스트·유니코드) 객체.
  - `BLOB`: 이미지·동영상·음성 등 **이진(Binary) 비정형 데이터** 저장.
  - `BFILE`: DB 외부 OS 파일의 **위치 포인터**만 저장 (**읽기 전용**, 수정 불가).

---

## 5. 제약조건 (`CONSTRAINT`)과 참조 무결성 ★

제약조건은 입력·수정·삭제 시 **데이터 무결성(정확성·일관성·유효성)**을 DBMS가 자동 검사하도록 강제하는 규칙이다.

![6대 제약요소 비교와 컬럼/테이블 레벨 정의](images/constraints-levels-matrix.svg)

### 5.1 6대 제약요소 핵심 포인트

1. **`DEFAULT` (초기값)**: 엄밀히는 제약조건이 아니며, `INSERT` 시 해당 컬럼을 생략했을 때 자동으로 채워질 기본값을 지정한다(`DEPARTMENT NUMBER DEFAULT 1`).
2. **`UNIQUE` (유일성)**: 중복 값을 금지하지만 **`NULL`은 허용**한다. 테이블 레벨에서 `UNIQUE(ID, NO)`처럼 복합 지정하면 `(1,1)`, `(1,2)`, `(2,1)`처럼 **쌍(조합) 단위**로 중복을 검사한다.
3. **`NOT NULL` ★**: 중복은 허용하되 **`NULL`을 금지**한다. **반드시 컬럼 레벨에서만 선언 가능**하며 테이블 레벨에서는 선언할 수 없다!
4. **`CHECK` (도메인 검사) ★**:
   - 조건식이 **`FALSE`일 때만 오류**를 발생시킨다.
   - `NULL`을 넣으면 `TRUE`도 `FALSE`도 아닌 **`UNKNOWN`**으로 평가되어 **허용된다!** (`NULL`까지 막으려면 `NOT NULL`을 함께 선언해야 함)
   - 비교값은 고정 리터럴 또는 결정적 함수(`UPPER(gender) IN ('M','F')`)만 가능하며, 호출마다 값이 바뀌는 **`SYSDATE`, `RAND` 함수 등은 사용 불가**다.
   - **검사 시점**: `INSERT` / `UPDATE` 때만 검사하며, **`DELETE` 때는 검사하지 않는다.** (기존 데이터도 자동 재검사 안 함)
5. **`PRIMARY KEY` (기본키, PK)**: **`NOT NULL + UNIQUE`**, 한 테이블에 **단 1개만** 설정 가능하다. 두 개 이상의 컬럼을 묶는 **복합 기본키(`PRIMARY KEY (ID, NO)`)는 테이블 레벨에서만** 설정할 수 있다. (컬럼 레벨에 `PRIMARY KEY`를 두 번 쓰면 오류!)
6. **`FOREIGN KEY` (외래키, FK)**:
   - 부모 테이블의 **`PRIMARY KEY` 또는 `UNIQUE` 제약이 걸린 컬럼만** 참조할 수 있다(`NULL` 허용).
   - 부모의 기본키가 **복합키**라면 **해당 복합키 컬럼 전체를 함께 참조**해야 한다(일부만 참조 시 오류).

### 5.2 제약조건 이름(`CONSTRAINT 명`)을 직접 부여해야 하는 이유

이름을 생략하면 DBMS가 `SYS_C008332` 같은 무작위 시스템 이름을 붙여 오류 추적이 어렵다. **`PK_컬럼`, `FK_컬럼`, `UK_컬럼`, `NN_컬럼`, `CK_컬럼`**처럼 명명하면 `ORA-02291: 무결성 제약조건(C##MADANG.FK_CUSTID)이 위배되었습니다- 부모 키가 없습니다`처럼 어떤 컬럼이 문제인지 즉시 알 수 있고, 추후 `ALTER TABLE ... DROP CONSTRAINT`도 편리하다.

### 5.3 외래키 참조 무결성 옵션: `ON DELETE`, `ON UPDATE`, `MATCH` ★

![ON DELETE CASCADE: 부서를 삭제하면 사원도 삭제된다](images/fk-cascade-employee.svg)

![외래키 참조 무결성 옵션: ON DELETE 4종과 복합키 MATCH 규칙](images/fk-on-delete-match-rules.svg)

```sql
FOREIGN KEY (컬럼1, ..., 컬럼n) REFERENCES 부모테이블 (컬럼1, ..., 컬럼n)
  [ON DELETE  CASCADE | SET NULL | SET DEFAULT | RESTRICT]
  [ON UPDATE  CASCADE | SET NULL | SET DEFAULT | RESTRICT]  -- ※ Oracle 미지원!
  [MATCH      SIMPLE  | FULL     | PARTIAL]                 -- ※ Oracle은 SIMPLE 고정(옵션 미지원)
```

- **`ON DELETE` 4가지 동작** (`Movies`에서 `ID = 2 'Winter'` 삭제 시 `Actors`의 `Mary(MovieID = 2)` 변화, `sqlite3` 검산 완료):
  1. **`RESTRICT` (생략 시 기본값)**: 자식 행(`Mary`)이 참조 중이므로 **삭제 거부(오류 발생)**, 양쪽 원본 유지.
  2. **`CASCADE`**: 부모 행(`Winter`)과 참조 자식 행(`Mary`)을 **함께 연쇄 삭제**.
  3. **`SET NULL`**: 부모 행 삭제 후 자식(`Mary`)의 `MovieID`를 **`NULL`**로 변경 (행 보존).
  4. **`SET DEFAULT`**: 부모 행 삭제 후 자식(`Mary`)의 `MovieID`를 미리 선언된 **`DEFAULT 1`** 값(부모에 존재하는 값이어야 함)으로 변경. (※ Oracle 미지원, SQL 표준·PostgreSQL·SQLite 지원)
- **왜 `ON INSERT`는 없는가?** 부모 테이블에 새 행을 추가해도 기존 자식 테이블의 참조 무결성에는 전혀 영향을 주지 않기 때문이다.
- **왜 Oracle은 `ON UPDATE`를 지원하지 않는가?** Oracle은 **"기본키(PK)는 불변 값"**이라는 설계 철학을 전제하므로 부모 PK 갱신 시 연쇄 변경을 지원하지 않는다. (MySQL·PostgreSQL·SQLite는 `ON UPDATE CASCADE` 지원)
- **복합 외래키 `(A, B)`의 `MATCH` 규칙** (자식 테이블에 `INSERT`/`UPDATE`할 때만 적용, 삭제 시 미사용):
  - **`MATCH SIMPLE`** (표준 기본 · Oracle): `(1, NULL)`, `(NULL, 2)`처럼 하나라도 `NULL`이면 참조 검사를 생략하고 **허용**. (삭제 시에도 `NULL`이 섞인 행은 매칭되지 않아 연쇄 삭제되지 않음)
  - **`MATCH FULL`**: `(NULL, NULL)` 또는 `(1, 2)` 모두 값이 있을 때만 허용, **부분 `NULL`은 오류**!
  - **`MATCH PARTIAL`**: `NULL`이 아닌 컬럼만 부모와 대조 검사(대부분 DBMS 미구현).

---

## 6. 시퀀스 자동 증가 (`IDENTITY`) · 주석 (`COMMENT`) · 종합 생성 예제

### 6.1 `IDENTITY` 컬럼 (Oracle 12c+)

테이블당 1개, `NUMBER` 자료형에만 지정 가능하며 일련번호를 자동 채번한다. (MySQL의 `AUTO_INCREMENT`에 대응)

```sql
CREATE TABLE DEPT (
    ID   NUMBER GENERATED ALWAYS AS IDENTITY (START WITH 1 INCREMENT BY 1),
    NAME VARCHAR2(20)
);
-- 자동 증가 컬럼(ID)을 제외하고 INSERT하면 1, 2, ... 자동 삽입
INSERT INTO DEPT (NAME) VALUES ('테스트학과 1');
INSERT INTO DEPT (NAME) VALUES ('테스트학과 2');
```
- **3가지 생성 모드**:
  - **`ALWAYS`**: 사용자 직접 입력 **불가**, 항상 자동 생성 (일반 PK 표준).
  - **`BY DEFAULT`**: 직접 입력 가능 / 미입력 시 자동 생성 / 명시적 **`NULL` 입력 시 오류**.
  - **`BY DEFAULT ON NULL`**: 직접 입력 가능 / 미입력 **또는 `NULL` 입력 시에도** 자동 생성.
- **주요 옵션**: `START WITH`(시작값), `INCREMENT BY`(증감값, 음수 가능), `MINVALUE`/`MAXVALUE`, `NOCYCLE | CYCLE`, `NOCACHE | CACHE`(동시성 속도 향상), `NOORDER | ORDER`(요청 순서 보장).

### 6.2 테이블 · 컬럼 주석 추가 (`COMMENT`)
```sql
COMMENT ON TABLE  NewBook          IS '새로운 도서';
COMMENT ON COLUMN NewBook.bookid   IS '도서번호';
COMMENT ON COLUMN NewBook.bookname IS '도서이름';
```

### 6.3 교안 테이블 생성 종합 예제 1~3

#### [예제 1] 복합키 + `DEFAULT` + `CHECK` (`NewBook`)
> 조건: `bookname`은 NULL 불가, `publisher`는 중복 불가, `price` 미입력 시 기본값 `10000` 및 최소 `1000`원 이상, 복합 기본키 `(bookname, publisher)`.

```sql
CREATE TABLE NewBook (
    bookname  VARCHAR2(20) CONSTRAINT NN_NB_NAME NOT NULL,
    publisher VARCHAR2(20),
    price     NUMBER       DEFAULT 10000,
    CONSTRAINT PK_NEWBOOK    PRIMARY KEY (bookname, publisher),
    CONSTRAINT UK_NB_PUB     UNIQUE (publisher),
    CONSTRAINT CK_NB_PRICE   CHECK (price >= 1000)  -- ★ 교안 슬라이드 73의 '> 1000'은 '이상(>=)'으로 보완!
);
```

#### [예제 2] 회원 테이블 (`USER_TEST`) — 컬럼 레벨 vs 테이블 레벨 구분
```sql
CREATE TABLE USER_TEST (
    USER_NO  NUMBER,
    USER_ID  VARCHAR2(20),
    USER_PWD VARCHAR2(20) CONSTRAINT NN_USER_PWD NOT NULL,  -- NOT NULL은 컬럼 레벨만!
    PNO      CHAR(14)     CONSTRAINT NN_PNO      NOT NULL,  -- 주민번호는 고정길이 CHAR(14) 권장
    GENDER   VARCHAR2(6),                                   -- UTF-8 한글 1자 = 3B
    PHONE    VARCHAR2(20),
    ADDRESS  VARCHAR2(30 CHAR),
    STATUS   CHAR(1)      CONSTRAINT NN_STATUS   NOT NULL,  -- 'Y'/'N' 1글자
    CONSTRAINT PK_USER_NO PRIMARY KEY (USER_NO),
    CONSTRAINT UK_USER_ID UNIQUE (USER_ID),
    CONSTRAINT UK_PNO     UNIQUE (PNO),
    CONSTRAINT CK_GENDER  CHECK (GENDER IN ('남', '여')),
    CONSTRAINT CK_STATUS  CHECK (STATUS IN ('Y', 'N'))
);
```
> 💡 **참고 — 강의 피드백 포인트**: 교안 슬라이드 75의 초안에서는 `GENDER`의 `CK_GENDER`가 누락되어 있었고, `PNO`(주민번호 14자 고정)와 `STATUS`(1자 고정)에 `VARCHAR2(20)`이 과다 할당되어 있었다. 위 SQL은 강의 중 교수님이 짚어준 개선 사항(`CK_GENDER` 추가, 적정 길이 설계, `NN_PNO` vs `UK_PNO` 이름 정정)까지 모두 반영한 완성본이다.

#### [예제 3] 마당서점 실습 3테이블 (`질의 3-34 ~ 3-36`)
```sql
-- 질의 3-34: NewBook
CREATE TABLE NewBook (
    bookid    NUMBER,
    bookname  VARCHAR2(20),
    publisher VARCHAR2(20),
    price     NUMBER,
    CONSTRAINT PK_NEWBOOK PRIMARY KEY (bookid)
) TABLESPACE TESTTBLS;

-- 질의 3-35: NewCustomer
CREATE TABLE NewCustomer (
    custid  NUMBER CONSTRAINT PK_NEWCUST PRIMARY KEY,
    name    VARCHAR2(40),
    address VARCHAR2(40),
    phone   VARCHAR2(30)
) TABLESPACE TESTTBLS;

-- 질의 3-36: NewOrders (부모 테이블 생성 후 생성!)
CREATE TABLE NewOrders (
    orderid   NUMBER,
    custid    NUMBER NOT NULL,
    bookid    NUMBER NOT NULL,
    saleprice NUMBER,
    orderdate DATE,
    CONSTRAINT PK_NEWORDERS    PRIMARY KEY (orderid),
    CONSTRAINT FK_NO_CUSTID    FOREIGN KEY (custid) REFERENCES NewCustomer(custid) ON DELETE CASCADE,
    CONSTRAINT FK_NO_BOOKID    FOREIGN KEY (bookid) REFERENCES NewBook(bookid)     ON DELETE CASCADE
) TABLESPACE TESTTBLS;
```

---

## 7. 테이블 정의 변경 (`ALTER TABLE`)과 삭제 (`DROP` · `TRUNCATE`) ★

![ALTER TABLE 스키마 변경 4대 연산과 IDENTITY 자동 증가 옵션](images/alter-table-evolution.svg)

### 7.1 `ALTER TABLE` 4대 변경 연산과 주의사항

| 연산 | Oracle 문법 | 핵심 주의사항 |
| :--- | :--- | :--- |
| **컬럼 추가** | `ALTER TABLE T ADD col 타입 [DEFAULT v];` | 기존 행은 새 컬럼에 `NULL`을 가정하므로 **데이터가 있는 테이블에 `NOT NULL` 단독 추가 불가** (`DEFAULT` 함께 지정 필요) |
| **컬럼 삭제** | `ALTER TABLE T DROP COLUMN col [CASCADE \| RESTRICT];` | PK·FK 참조·뷰 정의에 쓰이는 컬럼 삭제 시 무결성 주의 |
| **컬럼 변경** | `ALTER TABLE T MODIFY col 타입 [제약];` | ① **자료형 변경**: **값이 없는 빈 컬럼만** 가능 ② **크기 확대**: 항상 가능 ③ **크기 축소**: 기존 저장 값보다 작아지면 오류 ④ 컬럼명 변경은 `RENAME COLUMN 구 TO 신` 사용 |
| **제약 변경** | `ADD / DROP / RENAME CONSTRAINT 명 ...` | `NOT NULL` 추가/해제는 `MODIFY`로 수행 |

#### [질의 3-37 ~ 3-41] `NewBook` 테이블 단계별 스키마 변경 실습
```sql
-- 질의 3-37: VARCHAR2(13) 자료형의 isbn 속성 추가
ALTER TABLE NewBook ADD isbn VARCHAR2(13);

-- 질의 3-38: isbn 속성의 데이터 타입을 NUMBER로 변경 (isbn 컬럼이 비어 있으므로 가능)
ALTER TABLE NewBook MODIFY isbn NUMBER;

-- 질의 3-39: isbn 속성 삭제
ALTER TABLE NewBook DROP COLUMN isbn;

-- 질의 3-40: bookid 속성에 NOT NULL 제약조건 적용
ALTER TABLE NewBook MODIFY bookid NUMBER NOT NULL;

-- 질의 3-41: bookid 속성을 기본키로 변경
ALTER TABLE NewBook ADD PRIMARY KEY (bookid);
```

### 7.2 삭제 명령 비교: `DELETE` vs `TRUNCATE` vs `DROP TABLE` ★

![DELETE vs TRUNCATE vs DROP TABLE 비교](images/drop-truncate-delete-compare.svg)

```sql
-- 테이블 구조와 데이터 완전 삭제 (의존 뷰/제약 함께 삭제: Oracle CASCADE CONSTRAINTS / 표준 CASCADE)
DROP TABLE NewBook [CASCADE | RESTRICT];
```

| 비교 항목 | `DELETE` (DML) | `TRUNCATE` (DDL) | `DROP TABLE` (DDL) |
| :--- | :--- | :--- | :--- |
| **삭제 대상** | `WHERE` 조건 행 (생략 시 전체 행) | 테이블의 **전체 행** (`WHERE` 불가) | **테이블 구조 + 데이터 + 인덱스 전체** |
| **테이블 구조** | 유지 ✅ | 유지 ✅ | **완전 삭제 ❌** |
| **`ROLLBACK` 가능 여부** | **가능 ✅** (Undo 로그 기록) | **불가 ❌** (자동 커밋) | **불가 ❌** (자동 커밋) |
| **저장 공간(HWM)** | 그대로 유지 | 초기화하여 공간 반환 | OS/Tablespace에 완전 반환 |
| **처리 속도** | 상대적으로 느림 | 매우 빠름 | 매우 빠름 |

---

## 8. Oracle vs ANSI SQL / MySQL DDL 문법 비교

| 기능 | Oracle | MySQL / MariaDB | ANSI SQL / PostgreSQL |
| :--- | :--- | :--- | :--- |
| **가변 문자열** | `VARCHAR2(n)` | `VARCHAR(n)` | `VARCHAR(n)` |
| **정수 / 실수** | `NUMBER(p, s)` | `INT`, `DECIMAL(p, s)` | `INTEGER`, `NUMERIC(p, s)` |
| **자동 증가** | `GENERATED ALWAYS AS IDENTITY` | `AUTO_INCREMENT` | `GENERATED ALWAYS AS IDENTITY` |
| **컬럼 수정** | `ALTER TABLE T MODIFY col 타입;` | `ALTER TABLE T MODIFY COLUMN col 타입;` | `ALTER TABLE T ALTER COLUMN col TYPE 타입;` |
| **FK 갱신 연쇄** | `ON UPDATE` **미지원** | `ON UPDATE CASCADE` 지원 | `ON UPDATE CASCADE` 지원 |
| **제약 포함 테이블 삭제** | `DROP TABLE T CASCADE CONSTRAINTS;` | `SET FOREIGN_KEY_CHECKS=0; DROP TABLE T;` | `DROP TABLE T CASCADE;` |

---

## 9. 타 과목 연계

- **융합프로젝트 4주차 ([4-1-transaction-and-db-design.md](../../convergence-project/week04-db-design/4-1-transaction-and-db-design.md))**: 실전 웹 애플리케이션 DB 스키마를 설계할 때 ERD의 엔티티·관계를 `CREATE TABLE`의 PK·FK(`ON DELETE CASCADE`/`SET NULL`), `NOT NULL`, `UNIQUE`, `CHECK` 제약조건으로 정확히 구현하는 과정과 직결된다.
- **융합프로젝트 3주차 ([3-2-transaction-and-sql-exception.md](../../convergence-project/week03-dbcp-transaction/3-2-transaction-and-sql-exception.md))**: DDL에서 정의한 제약조건(`PK`, `FK`, `CHECK`, `NOT NULL`)을 위반하는 DML을 Java에서 실행하면 `SQLException`이 발생하며, 이때 `CONSTRAINT` 이름을 명확히 지정해 두어야 원인 로깅과 예외 처리가 수월하다.

---

## 10. 실전 DDL 설계 · 디버깅 연습문제

<details>
<summary><strong>문제 1.</strong> 다음 <code>NUMBER(P, S)</code> 컬럼에 값을 넣었을 때 저장 결과 또는 오류 여부를 판단하시오.</summary>

1. `col1 NUMBER(4, 2)`에 `12.346` 입력
2. `col2 NUMBER(4, 2)`에 `123.4` 입력
3. `col3 NUMBER(5, -2)`에 `456.78` 입력
4. `col4 NUMBER(2, 4)`에 `0.0056` 입력
5. `col5 NUMBER(2, 4)`에 `0.1234` 입력

**정답 및 해설**:
1. **`12.35`** — 정수부 최대 2자리(`4-2`), 소수 3째 자리(`6`)에서 반올림.
2. **❌ 오류 (자릿수 초과)** — 정수부가 3자리(`123`)로 허용 한도(2자리) 초과.
3. **`500`** — `S = -2`이므로 정수 둘째 자리(십의 자리 `5`)에서 반올림.
4. **`0.0056`** — 정수부 `0`, 소수 4자리 중 0이 아닌 유효숫자 2개(`5, 6`) ≤ `P(2)`이므로 성공.
5. **❌ 오류** — 소수부 0이 아닌 유효숫자가 4개(`1, 2, 3, 4`)로 `P(2)` 초과.

</details>

<details>
<summary><strong>문제 2.</strong> 아래 <code>CREATE TABLE</code> 문에서 발생하는 오류 3가지를 모두 찾고 수정하시오.</summary>

```sql
CREATE TABLE Student (
    sid    NUMBER PRIMARY KEY,
    email  VARCHAR2(40) PRIMARY KEY,
    score  NUMBER CHECK (score >= 0 AND reg_date <= SYSDATE),
    reg_date DATE,
    CONSTRAINT NN_EMAIL NOT NULL (email)
);
```

**정답 및 해설**:
1. **기본키 중복 선언**: 한 테이블에 `PRIMARY KEY`는 **1개만** 설정할 수 있다. `email`은 `UNIQUE`로 바꾸거나 복합키 `PRIMARY KEY (sid, email)`을 테이블 레벨에 선언해야 한다.
2. **`CHECK` 절에 비결정적 함수 `SYSDATE` 사용 불가**: `SYSDATE`는 시간에 따라 계속 변하므로 `CHECK` 조건에 넣을 수 없다.
3. **`NOT NULL` 테이블 레벨 선언 불가**: `NOT NULL`은 **컬럼 레벨에서만** 선언할 수 있다.

**수정 SQL**:
```sql
CREATE TABLE Student (
    sid      NUMBER,
    email    VARCHAR2(40) CONSTRAINT NN_EMAIL NOT NULL,
    score    NUMBER,
    reg_date DATE DEFAULT SYSDATE,
    CONSTRAINT PK_STUDENT PRIMARY KEY (sid),
    CONSTRAINT UK_EMAIL   UNIQUE (email),
    CONSTRAINT CK_SCORE   CHECK (score >= 0)
);
```

</details>

<details>
<summary><strong>문제 3.</strong> <code>CHECK (score >= 60)</code> 제약이 걸린 테이블에 <code>70</code>, <code>50</code>, <code>NULL</code>을 차례로 삽입할 때 각 결과를 예측하고 이유를 설명하시오.</summary>

**정답 및 해설** (`sqlite3` 검산 완료):
- `INSERT INTO student VALUES (70);` → ✅ **성공** (`70 >= 60` → `TRUE`)
- `INSERT INTO student VALUES (50);` → ❌ **오류** (`50 >= 60` → `FALSE`, `CHECK constraint failed`)
- `INSERT INTO student VALUES (NULL);` → ✅ **성공** (`NULL >= 60` → **`UNKNOWN`**). `CHECK` 제약은 결과가 **`FALSE`일 때만 거부**하므로 `NULL`이 통과된다. `NULL`도 막으려면 `score NUMBER NOT NULL CHECK (score >= 60)`으로 작성해야 한다.

</details>

<details>
<summary><strong>문제 4.</strong> 기존 데이터가 1,000건 들어 있는 <code>Product</code> 테이블에 <code>NOT NULL</code> 컬럼 <code>min_qty</code>를 추가하려다 실패했다. 원인과 안전한 2가지 해결 방법을 제시하시오.</summary>

**정답 및 해설**:
- **원인**: 새 컬럼 추가 시 기존 1,000개 행은 새 컬럼에 `NULL` 값을 갖는다고 가정하므로, 기존 데이터가 존재하는 상태에서 `ALTER TABLE Product ADD min_qty NUMBER NOT NULL;`을 실행하면 즉시 `NOT NULL` 무결성 위반 오류가 발생한다.
- **해결 방법 1 (`DEFAULT` 병용)**:
  ```sql
  ALTER TABLE Product ADD min_qty NUMBER DEFAULT 0 NOT NULL;
  ```
- **해결 방법 2 (3단계 마이그레이션)**:
  ```sql
  ALTER TABLE Product ADD min_qty NUMBER;           -- 1) NULL 허용으로 추가
  UPDATE Product SET min_qty = 0;                   -- 2) 기존 행 값 채우기
  ALTER TABLE Product MODIFY min_qty NUMBER NOT NULL; -- 3) NOT NULL 적용
  ```

</details>

<details>
<summary><strong>문제 5.</strong> <code>DROP TABLE</code>, <code>TRUNCATE TABLE</code>, <code>DELETE FROM</code> 중 아래 각 상황에 가장 적합한 명령을 고르시오.</summary>

1. 실수로 조건을 잘못 썼을 때 `ROLLBACK`으로 복구할 수 있도록 특정 연도 주문만 삭제해야 한다.
2. 테스트용 대용량 로그 테이블(500만 행)의 뼈대(컬럼·인덱스)는 그대로 두고 데이터만 초고속으로 비워 디스크 공간을 반환하고 싶다.
3. 더 이상 사용하지 않는 임시 테이블 자체와 구조를 DB에서 완전히 없애고 싶다.

**정답**:
1. **`DELETE FROM Orders WHERE ...;`** (DML — `WHERE` 지정 및 `ROLLBACK` 가능)
2. **`TRUNCATE TABLE LogTable;`** (DDL — 구조 유지, HWM 리셋으로 공간 즉시 반환, 매우 빠름, `ROLLBACK` 불가)
3. **`DROP TABLE TempTable;`** (DDL — 구조 + 데이터 + 인덱스 완전 제거, `ROLLBACK` 불가)

</details>

---

[🏠 데이터베이스](../README.md) · [◀ 5주차](../week05-dml/README.md) · [9-1주차 ▶](../week09-1-sql-functions/README.md)
