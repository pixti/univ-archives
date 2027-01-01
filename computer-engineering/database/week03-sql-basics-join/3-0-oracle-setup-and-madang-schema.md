# 3-0. 오라클 DB 개요 및 마당서점 실습 환경 구축

[🏠 데이터베이스](../README.md) · [📑 3주차 목차](README.md) · [다음: 3-1. 단일 테이블 검색 ▶](3-1-sql-single-table-select.md)

---

> **학습 범위**: `(환경) SQL-1 오라클 DB 개요.ppt` (23p), `(환경) SQL-2 실습 환경 구축.pptx` (14p), `(환경) SQL-3 실습 소프트웨어 설치.pdf` (29p), `(환경) demo_madang.sql`

---

## 1. 오라클 데이터베이스(Oracle DB) 개요

### 1.1 오라클의 역사와 버전·에디션
**Oracle Database**는 미국 오라클(Oracle Corporation)이 개발한 대표적인 상용 관계형 데이터베이스 관리 시스템(RDBMS)으로, 대규모 트랜잭션 처리와 안정성이 요구되는 금융·공공·대기업 환경에서 널리 쓰인다.

- **버전 명명 규칙의 변천**
  - **8i / 9i** (`i` = Internet): 인터넷 환경 및 웹 애플리케이션 지원 강화.
  - **10g / 11g** (`g` = Grid): 여러 서버를 묶어 분산 처리하는 그리드 컴퓨팅 도입.
  - **12c / 18c / 19c / 21c** (`c` = Cloud): 클라우드 환경에 최적화된 **멀티테넌트(Multitenant)** 아키텍처(CDB/PDB) 도입.
- **주요 에디션 비교**

| 에디션 | 정식 명칭 | 특징 및 용도 | 비용 |
|---|---|---|---|
| **EE** | Enterprise Edition | 대용량 데이터, 고가용성(RAC), 파티셔닝 등 모든 고급 기능 포함 | 유료 (고가) |
| **SE / SE2** | Standard Edition 2 | 중소 규모 기업용 표준 기능 제공 (소켓 수 제한) | 유료 |
| **XE ★** | **Express Edition** | **교육·개발·소규모 실습용 경량 버전** (본 강의: **Oracle 21c XE**) | **무료** |

---

### 1.2 멀티테넌트(Multitenant) 아키텍처와 저장 구조 ★

![오라클 DB 핵심 아키텍처: 멀티테넌트(CDB/PDB) 및 저장 구조](images/3-0-oracle-architecture.svg)

#### (1) 멀티테넌트(CDB & PDB)
Oracle 12c부터 도입된 멀티테넌트 구조는 하나의 컨테이너 데이터베이스 안에 여러 개의 독립된 데이터베이스를 USB 장치처럼 꽂고(Plug In) 뺄 수(Unplug) 있도록 설계된 구조다.

- **CDB (Container Database)**: 여러 PDB를 담는 상위 컨테이너. 시스템(OS) 관점에서는 CDB라는 **DB 1개**만 실행되는 것처럼 보인다.
  - **`CDB$ROOT`**: 전체 CDB의 공통 메타데이터, 공통 사용자(`c##` 접두어), 공유 메모리(SGA: Buffer Cache · Redo Log Buffer · Shared Pool)를 관리한다.
  - **`PDB$SEED`**: 새 PDB를 만들 때 복사해 쓰는 읽기 전용(Read-Only) 템플릿이다. 직접 데이터를 수정할 수 없다.
- **PDB (Pluggable Database)**: 사용자 입장에서 독립적으로 보이는 개별 데이터베이스(예: `XEPDB1`, `ERP`, `CRM`). 각자 독립된 테이블스페이스와 로컬 사용자를 가진다.
- **멀티테넌트의 3대 장점**:
  1. **리소스 효율성**: CPU · 메모리(SGA) · Disk I/O 및 백그라운드 프로세스를 CDB가 공유한다.
  2. **이식성(Portability)**: PDB 단위로 `Unplug` → 다른 CDB에 `Plug In`하여 손쉽게 이전할 수 있다.
  3. **관리 용이성**: 시스템상 DB가 1개이므로 패치 · 업그레이드 · 백업을 한 번에 수행할 수 있다.
- **PDB 생성 3가지 방법**:
  1. **시드(`PDB$SEED`) 사용**: 템플릿을 복사해 새 PDB 생성.
  2. **클론(Clone) 사용**: 기존 운영 중인 PDB를 복제해 새 PDB 생성.
  3. **언플러그(Unplug)된 PDB 연결**: 다른 CDB에서 분리한 PDB를 현재 CDB에 `Plug In`.

#### (2) 논리적 저장 구조와 물리적 저장 구조 (Tablespace & Datafile)
오라클은 데이터를 물리적인 OS 파일과 논리적인 저장 공간으로 분리하여 관리한다.

- **논리적 저장 계층 (`1:N` 포함 관계)**:
  $$\text{데이터베이스(DB)} \;\xrightarrow{1:N}\; \text{테이블스페이스(Tablespace)} \;\xrightarrow{1:N}\; \text{세그먼트(Segment)} \;\xrightarrow{1:N}\; \text{익스텐트(Extent)} \;\xrightarrow{1:N}\; \text{데이터블록(Data Block)}$$
- **물리적 저장 구조**: 실제 OS 디스크 위에 저장되는 **데이터파일(`.DBF`)**. 하나 이상의 데이터파일이 모여 하나의 **테이블스페이스(Tablespace)** 를 구성한다.
- 테이블 데이터를 저장하려면 **테이블스페이스가 먼저 생성**되어 있어야 한다.

```sql
-- 테이블스페이스 생성 예 (10MB 크기의 물리 파일 md_tbs_data01.dbf 할당)
CREATE TABLESPACE md_tbs
  DATAFILE 'C:\madang\oradata\md_tbs_data01.dbf'
  SIZE 10M;

-- 임시 테이블스페이스 생성 예 (정렬·해시 조인 등 임시 작업 공간)
CREATE TEMPORARY TABLESPACE md_test
  TEMPFILE 'C:\madang\oradata\md_test_data01.dbf'
  SIZE 10M;

-- 테이블스페이스 삭제 (내부 객체와 물리 OS 파일까지 함께 삭제)
DROP TABLESPACE md_tbs INCLUDING CONTENTS AND DATAFILES;
```

---

### 1.3 사용자(User) · 스키마(Schema) · 권한(Privilege) · 롤(Role) ★

#### (1) 사용자와 스키마의 관계
- **사용자(User)**: 오라클 DB에 접속하여 작업을 수행하는 계정.
- **스키마(Schema)**: 특정 사용자가 소유한 데이터베이스 객체(테이블, 뷰, 인덱스, 시퀀스 등)의 논리적 집합이다.
- **오라클의 특징**: **사용자 1명 = 스키마 1개**가 1:1로 대응하며, 스키마 이름은 사용자 이름과 동일하다.
- ⚠ **주의 (Oracle 12c+ 공통 사용자 규칙)**: `CDB$ROOT`(기본 SID `xe`)에서 사용자를 생성할 때는 반드시 **`c##` 접두어**를 붙여야 한다(예: `c##madang`). 접두어 없이 생성하려면 `XEPDB1` 같은 PDB에 접속하거나 `ALTER SESSION SET "_ORACLE_SCRIPT"=true;`를 설정해야 한다.

```sql
-- 1. 사용자 생성 (기본/임시 테이블스페이스 지정 가능)
CREATE USER c##mdguest IDENTIFIED BY mdguest
  DEFAULT TABLESPACE md_tbs
  TEMPORARY TABLESPACE temp;

-- 2. 비밀번호 및 테이블스페이스 할당량(Quota) 변경
ALTER USER c##mdguest IDENTIFIED BY newpass;
ALTER USER c##mdguest QUOTA UNLIMITED ON users;

-- 3. 사용자 삭제 (소유 테이블 등 모든 객체까지 함께 삭제하려면 CASCADE 필수!)
DROP USER c##mdguest CASCADE;
```

#### (2) 권한(Privilege)과 롤(Role)
오라클의 권한은 크게 두 가지로 나뉜다.
1. **시스템 권한(System Privilege)**: DB 접속(`CREATE SESSION`), 테이블 생성(`CREATE TABLE`), 테이블스페이스 무제한 사용(`UNLIMITED TABLESPACE`) 등 DB 수준의 작업 권한.
2. **객체 권한(Object Privilege)**: 특정 사용자의 테이블/뷰에 대한 `SELECT`, `INSERT`, `UPDATE`, `DELETE`, `REFERENCES` 권한.

권한을 매번 개별 부여하기 번거로우므로 자주 쓰는 권한 묶음을 **롤(Role)** 로 제공한다.

| 주요 롤 / 기본 계정 | 포함 권한 및 역할 |
|---|---|
| **`SYS` / `SYSTEM`** | 오라클 최고 관리자(DBA) 기본 계정 (`SYS`는 데이터 딕셔너리 소유자) |
| **`CONNECT`** | DB 접속 권한(`CREATE SESSION`) |
| **`RESOURCE`** | 테이블 · 시퀀스 · 프로시저 · 트리거 등 객체 생성 권한 |
| **`DBA`** | 데이터베이스 전체 관리 권한 (실습 계정 외 운영 환경에서는 최소 권한 원칙 적용) |

```sql
-- [시스템 권한 / 롤 부여] c##madang 계정에 접속·객체생성·저장공간 권한 부여
GRANT CONNECT, RESOURCE, UNLIMITED TABLESPACE TO c##madang;

-- [객체 권한 부여] c##madang이 소유한 Book 테이블의 조회 권한을 c##mdguest에게 부여
GRANT SELECT ON c##madang.Book TO c##mdguest;

-- [WITH GRANT OPTION] 권한을 받은 사용자(c##mdguest)가 제3자(c##mdguest2)에게 재부여 가능!
GRANT SELECT, UPDATE ON c##madang.Customer TO c##mdguest WITH GRANT OPTION;

-- [권한 회수] REVOKE (WITH GRANT OPTION으로 연쇄 부여된 권한도 함께 회수됨!)
REVOKE SELECT ON c##madang.Book FROM c##mdguest;
```

> 💡 **참고 (`WITH ADMIN OPTION` vs `WITH GRANT OPTION`)**: 시스템 권한 재부여 옵션인 `WITH ADMIN OPTION`은 중간 사용자의 권한을 `REVOKE`해도 제3자의 권한이 **남아 있지만**, 객체 권한 재부여 옵션인 `WITH GRANT OPTION`은 `REVOKE` 시 제3자에게 전달된 권한까지 **연쇄 회수(Cascade Revoke)** 된다.

---

## 2. 실습 데이터베이스: 마당서점(Madang) 스키마

3주차부터 6주차까지 모든 SQL 문법은 온라인 서점 **마당서점(Madang)** 시나리오로 학습한다.

![마당서점 데이터베이스 스키마 · PK/FK 관계도 및 샘플 데이터 요약](images/3-0-madang-schema-and-data.svg)

### 2.1 마당서점 운영 환경과 사용자별 요구 정보
- **운영 시스템 환경 (그림 3-2)**: 중앙 오라클 DB 서버를 중심으로 **프로그래머**가 SQL과 애플리케이션을 개발하고, **운영자**는 데이터베이스 전용 관리 프로그램(SQL Developer)이나 관리자 화면을 통해 매출·재고를 관리하며, **고객**은 마당서점 웹 홈페이지를 통해 도서를 검색·주문한다.
- **사용자 그룹별 요구 정보 (그림 3-4)**:
  - **고객**: 축구 관련 도서 검색(`LIKE`), 대한미디어 출간 도서(`WHERE`), 10,000~20,000원대 도서(`BETWEEN`).
  - **운영자**: 도서 판매액 합계(`SUM`), 고객별 주문 수량(`GROUP BY`), 도서를 주문하지 않은 고객(`LEFT OUTER JOIN`).
  - **경영자**: 월별 매출 동향, 도서별 판매 동향(집계 · 조인 · 분석 쿼리).

### 2.2 테이블 스키마 정의 (`setup/(환경) demo_madang.sql`)
```sql
CREATE TABLE Book (
  bookid      INT PRIMARY KEY,          -- 도서번호 (기본키)
  bookname    VARCHAR(40),              -- 도서이름
  publisher   VARCHAR(40),              -- 출판사
  price       INT                       -- 정가
);

CREATE TABLE Customer (
  custid      INT PRIMARY KEY,          -- 고객번호 (기본키)
  name        VARCHAR(40),              -- 고객이름
  address     VARCHAR(40),              -- 주소
  phone       VARCHAR(30)               -- 전화번호 (박세리는 NULL)
);

CREATE TABLE Orders (
  orderid     INT PRIMARY KEY,          -- 주문번호 (기본키)
  custid      INT REFERENCES Customer(custid), -- 고객번호 (외래키 → Customer)
  bookid      INT REFERENCES Book(bookid),     -- 도서번호 (외래키 → Book)
  saleprice   INT,                      -- 실제 판매가격 (정가 이하 할인 판매 가정)
  orderdate   DATE                      -- 주문일자
);

-- 3장 집합 연산 · 데이터 삽입 실습용 보조 테이블
CREATE TABLE Imported_Book (
  bookid      INT,
  bookname    VARCHAR(40),
  publisher   VARCHAR(40),
  price       INT
);
```

### 2.3 실습 스크립트 vs 교재 원본의 미세한 차이 정리
⚠ **주의**: 강의 폴더의 `setup/(환경) demo_madang.sql`과 교재 부록(`SQL-3` p.10~11) 스크립트 사이에 몇 가지 사소한 표기 차이가 존재하므로, 실습 결과 확인 시 아래 표를 참고한다.

| 항목 | `setup/(환경) demo_madang.sql` (강의 배포본) | 교재 부록 `demo_madang.sql` (PPT 캡처 기준) |
|---|---|---|
| **계정 생성 구문** | 미포함 (직접 `c##madang` 접속 후 실행) | 상단에 `DROP/CREATE USER c##madang` 및 `CONN` 포함 |
| **컬럼 자료형** | `INT`, `VARCHAR(40)` (ANSI 호환) | `NUMBER(2)`, `NUMBER(8)`, `VARCHAR2(40)` (Oracle 전용) |
| **도서명 띄어쓰기** | `'축구 아는 여자'`, `'역도 단계별 기술'` | `'축구아는 여자'`, `'역도 단계별기술'` |
| **고객 주소** | `'영국 맨체스터'` | `'영국 맨체스타'` |
| **주문 연도** | `'2021-07-01'` ~ `'2021-07-10'` | `TO_DATE('2020-07-01','yyyy-mm-dd')` ~ `'2020-07-10'` |
| **파일 인코딩** | **CP949 (EUC-KR)** — SQL Developer/SQL\*Plus에서 한글 깨짐 시 인코딩 확인 필수! | Windows ANSI(CP949) 또는 UTF-8 |

> 💡 **참고**: 본 3주차 강의 정리의 모든 SQL 쿼리와 실행 결과 표는 `setup/(환경) demo_madang.sql` 데이터를 Python `sqlite3`로 직접 적재하여 **전수 검산**한 결과이며, 숫자·집계·행 수는 두 버전 모두 100% 동일하다.

---

## 3. Oracle 21c XE 및 SQL Developer 설치·접속 가이드

![오라클 21c XE + SQL Developer 실습 환경 구축 4단계 파이프라인](images/3-0-oracle-setup-flow.svg)

### 3.1 STEP 1: Oracle Database 21c XE 설치 핵심 포인트
1. **다운로드**: Oracle 공식 사이트에서 **Oracle Database 21c Express Edition(Windows x64)** 압축 파일을 내려받아 `setup.exe` 실행.
2. **관리자 비밀번호 설정**: 설치 도중 입력하는 비밀번호는 `SYS`, `SYSTEM`, `PDBADMIN` 계정에 공통 적용된다(교안 예시: `Manager1`). **반드시 메모**해 둔다.
3. **설치 완료 정보 확인**:
   - **Pluggable Database**: `localhost:1521/XEPDB1`
   - **Container Database (SID)**: `localhost:1521/XE` (포트 기본값 **`1521`**)
4. ⚠ **설치 오류 최빈 원인**: Windows **컴퓨터 이름** 또는 **사용자 계정 이름에 한글·공백**이 포함되어 있으면 오라클 리스너/설치 단계에서 오류가 발생한다. 영문 계정 환경에서 설치하고, 실패 시 `services.msc`에서 `OracleServiceXE`와 `OracleOraDB21Home1TNSListener` 서비스가 실행 중인지 확인한다.

### 3.2 STEP 2 & 3: SQL\*Plus로 `c##madang` 계정 생성 및 마당 DB 구축
Windows 명령 프롬프트(`cmd`)를 열고 다음 순서대로 실행한다.

```bash
# 1. 관리자(system) 계정으로 SQL*Plus 접속
sqlplus system/Manager1
```

```sql
-- 2. 기존 실습 계정이 있다면 초기화 (최초 생성 시 생략)
DROP USER c##madang CASCADE;

-- 3. 공통 사용자 c##madang 생성 (비밀번호: madang)
CREATE USER c##madang IDENTIFIED BY madang
  DEFAULT TABLESPACE users
  TEMPORARY TABLESPACE temp
  PROFILE DEFAULT;

-- 4. 접속 · 객체 생성 · 테이블스페이스 사용 권한 부여
GRANT CONNECT, RESOURCE TO c##madang;
GRANT CREATE VIEW, CREATE SYNONYM TO c##madang;
GRANT UNLIMITED TABLESPACE TO c##madang;
-- (또는 실습 편의상 GRANT CONNECT, RESOURCE, DBA TO c##madang;)

-- 5. 생성한 마당 계정으로 세션 전환
CONN c##madang/madang;

-- 6. demo_madang.sql 스크립트 실행 (@ 뒤에는 실제 파일의 전체 경로 입력)
@C:\madang\demo_madang.sql

-- 7. 적재 검증 (Book 10건, Customer 5건, Orders 10건, Imported_Book 2건)
SELECT * FROM Book;
SELECT table_name FROM user_tables;
DESC Book;
```

#### SQL\*Plus 자주 쓰는 기본 명령어
| 명령어 | 기능 |
|---|---|
| `CONN 사용자/비밀번호` | 다른 사용자로 세션 전환 |
| `SHOW USER` | 현재 접속 중인 사용자 이름 확인 |
| `DESC 테이블명` | 테이블의 컬럼명 · `NOT NULL` 여부 · 자료형 구조 출력 |
| `@파일경로.sql` | 외부 SQL 스크립트 파일 일괄 실행 |
| `SET LINESIZE 120` / `SET PAGESIZE 50` | 터미널 출력 가로 폭 및 페이지 행 수 조정 (줄바꿈 깨짐 방지) |
| `EXIT` | SQL\*Plus 종료 (정상 종료 시 미커밋 트랜잭션 자동 `COMMIT`) |

### 3.3 STEP 4: Oracle SQL Developer 설치 및 접속 등록
1. **설치**: Oracle 공식 사이트에서 **Windows 64-bit with JDK included** 버전을 다운로드해 압축을 푼 뒤 `sqldeveloper.exe`를 실행한다(별도 설치 마법사 불필요).
2. **새 데이터베이스 접속(`+` 아이콘) 입력 항목**:
   - **Name**: `madang` (식별용 별칭)
   - **사용자 이름 / 비밀번호**: `c##madang` / `madang` (비밀번호 저장 체크)
   - **호스트 이름**: `localhost` · **포트**: `1521`
   - **SID**: `xe` *(만약 `XEPDB1` 내부에 로컬 계정 `madang`을 만들었다면 **서비스 이름** 라디오 버튼을 선택하고 `xepdb1` 입력)*
3. **테스트(Test)** 버튼 클릭 → 왼쪽 하단 `상태: 성공` 확인 → **저장** → **접속**.
4. **SQL 워크시트 핵심 단축키**:
   - **`Ctrl + Enter`**: 커서가 위치한 단일 SQL 문 실행.
   - **`F5`**: 워크시트의 모든 SQL 문을 스크립트 형태로 일괄 실행.
   - **`F10`**: 옵티마이저가 생성한 **실행 계획(Explain Plan)** 확인 (3-2 조인 최적화 확인에 유용).
   - **인코딩 설정**: `도구 → 환경설정 → 환경 → 인코딩`에서 UTF-8/MS949를 스크립트 인코딩과 맞춘다.

---

## 4. 타 과목 실무 연계: Oracle vs MySQL & JDBC 연결

본 데이터베이스 과목에서는 **Oracle 21c XE**를 표준 실습 DBMS로 사용하지만, [융합프로젝트 1-1. DB 프로그래밍 기초](../../convergence-project/week01-db-overview/1-1-db-programming-basics.md)와 [융합프로젝트 2-1. JDBC 프로그래밍](../../convergence-project/week02-jdbc-mvc/2-1-jdbc-programming.md)에서는 **MySQL** 및 **Java JDBC**로 웹 애플리케이션을 구축한다. 두 DBMS의 핵심 차이를 미리 파악해 두면 과목 간 문법 혼동을 막을 수 있다.

| 비교 항목 | Oracle 21c XE (본 과목) | MySQL 8.x (융합프로젝트) | ANSI SQL 표준 대안 |
|---|---|---|---|
| **기본 포트** | `1521` | `3306` | — |
| **JDBC URL** | `jdbc:oracle:thin:@localhost:1521:xe` | `jdbc:mysql://localhost:3306/madang` | — |
| **빈 문자열 `''`** | **`NULL`과 동일하게 취급** ⚠ | 길이 0인 빈 문자열(`'' != NULL`) | `IS NULL` 명시 |
| **NULL 치환 함수** | `NVL(col, 0)`, `NVL2(col, a, b)` | `IFNULL(col, 0)` | **`COALESCE(col, 0)`** ✅ |
| **외부 조인 전용 구문** | `WHERE A.id = B.id(+)` 지원 | 미지원 | **`LEFT OUTER JOIN ... ON`** ✅ |
| **문자열 대소문자** | **구분함** (`'Kim' != 'kim'`) | 기본 Collation에서 대소문자 미구분 | — |
| **테이블 별칭 `AS`** | **`FROM Book AS b` 오류 ❌** (`FROM Book b`) | `FROM Book AS b` 허용 | **`FROM Book b`** ✅ |

---

[🏠 데이터베이스](../README.md) · [📑 3주차 목차](README.md) · [다음: 3-1. SQL 기초 — 단일 테이블 검색 ▶](3-1-sql-single-table-select.md)
