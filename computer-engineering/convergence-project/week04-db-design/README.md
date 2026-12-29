# Week 04: 트랜잭션 관리와 DB 설계 기초

[🏠 융합프로젝트](../README.md) · **4주차 학습 가이드** · 📑 [4-1](4-1-transaction-and-db-design.md)

[◀ 3-2. 트랜잭션과 SQL 예외 처리 (ACID · 격리 수준 · auto-commit · SQLException)](../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md) · 다음: [4-1. 트랜잭션 관리와 DB 설계 기초 ▶](4-1-transaction-and-db-design.md)

융합프로젝트(GA1011) 4주차 정리이다. 3주차에서 배운 트랜잭션을 **여러 DAO에 걸쳐** 관리하는 방법(서비스 계층에서 커넥션 공유)과, 팀 프로젝트 DB를 설계하기 위한 기본 규칙(키, 식별/비식별 관계, 테이블 관계, 파일 저장)을 다룬다.

같은 주의 4-2강(팀 구성)과 4-3강(DB 검사 방법 안내)은 팀 프로젝트 안내라서 정리하지 않았다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드 오류 |
| ★ | 시험 · 프로젝트에 꼭 필요한 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 4-1 | [트랜잭션 관리와 DB 설계 기초](4-1-transaction-and-db-design.md) | ACID · 격리 수준 복습, DAO마다 커넥션을 얻을 때의 문제, Service가 커넥션을 얻어 DAO에 전달, RuntimeException 전환, MVC와 컨트롤러 미리 보기, 이상적인 테이블 · 정규화, 인조키, 식별/비식별 관계, 1:1 · 1:N · N:M, 일대일 FK 위치, 첨부 파일 FK 실습, BLOB 파일 저장 |

## 핵심 정리

- **서비스 계층 트랜잭션**
  - 트랜잭션은 **커넥션 단위**이다.
  - 여러 DAO 작업을 하나로 묶으려면 **Service가 커넥션을 얻어** `setAutoCommit(false)` → 같은 커넥션을 DAO들에 전달 → Service에서 `commit` / `rollback` 한다.
  - 단순 CRUD는 DAO가 직접 커넥션을 얻는다.
- **DAO의 커넥션과 예외**
  - 커넥션을 받은 DAO는 커넥션을 닫지 않는다(`PreparedStatement`만 닫는다).
  - `SQLException`은 `RuntimeException`으로 감싸 던져 상위 계층이 DB 예외에 묶이지 않게 한다.
- **이상적인 테이블**
  - 단일 주제
  - 기본 키
  - 다중값 · 계산된 필드 · 중복 데이터 없음(정규화)
  - 대용량에서는 역정규화하기도 한다.
- **키 설계**
  - 키는 **인조키**(AUTO_INCREMENT, 크게)를 쓴다.
  - **PK와 FK의 이름을 같게** 한다.
- **비식별 관계**
  - 비즈니스 변경에 대비해 **인조키를 이용한 비식별 관계**를 권장한다(식별 관계의 복합 PK는 같은 조합을 두 번 넣을 수 없다).
- **관계별 FK 위치**
  - 1:N의 FK는 항상 **"다" 쪽**에 둔다.
  - N:M은 **중간 테이블**로 푼다.
  - 1:1은 주 테이블(객체지향 선호) 또는 대상 테이블(DB 개발자 선호, 1:N 전환에 유리) 중 선택한다.
- **리워드 이미지 저장**
  - 팀 프로젝트의 리워드 이미지는 **DB 테이블에 BLOB(LONGBLOB)로 직접 저장**한다.
  - 실무에서는 파일은 서버에, DB에는 경로만 저장한다.

## 예제 코드

이번 주는 별도의 예제 코드 폴더가 없다. 슬라이드의 코드는 노트 안의 코드 블록으로 정리했다. 실행하려면 3주차의 `PooledDataSource`(DBCP)와 MySQL의 `board` · `member` 테이블이 필요하다.

---

[🏠 융합프로젝트](../README.md) · **4주차 학습 가이드** · 📑 [4-1](4-1-transaction-and-db-design.md)

[◀ 3-2. 트랜잭션과 SQL 예외 처리 (ACID · 격리 수준 · auto-commit · SQLException)](../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md) · 다음: [4-1. 트랜잭션 관리와 DB 설계 기초 ▶](4-1-transaction-and-db-design.md)
