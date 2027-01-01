[🏠 데이터베이스](../README.md) · [◀ 9-1주차](../week09-1-sql-functions/README.md) · [10주차 ▶](../week10-data-modeling-1/README.md)

---

# 9-2주차: 데이터베이스 프로그래밍 — PL/SQL 프로시저 · 함수 · 트리거

> **교재**: 『오라클로 배우는 데이터베이스 개론과 실습 2판』 Chapter 05 (데이터베이스 프로그래밍)  
> **표시 범례**: ★ 핵심 / 시험 빈출 · ⚠ **주의** 실수·오류 빈발 · 💡 **참고** 심화·실무 팁

---

## 학습 목표

1. 데이터베이스 프로그래밍의 네 가지 방법과 PL/SQL의 위치를 설명한다.
2. 프로시저의 블록 구조, 파라미터 모드, 변수와 자료형을 사용해 프로시저를 작성한다.
3. 제어문 · 커서 · 예외 처리로 여러 행을 처리하는 프로그램을 작성한다.
4. 사용자 정의 함수와 트리거를 작성하고, 세 서브프로그램의 차이를 구분한다.

## 문서 구성

| 문서 | 내용 | 교안 |
| :--- | :--- | :---: |
| [9-2-1. PL/SQL 기초와 프로시저](9-2-1-plsql-basics-and-procedure.md) | 프로그래밍 방법, 블록, 프로시저, `IN`/`OUT`/`IN OUT`, 변수, `%TYPE`/`%ROWTYPE`, 레코드, 컬렉션 | 4~51쪽 |
| [9-2-2. 제어문 · 커서 · 예외 처리](9-2-2-control-cursor-exception.md) | `IF`, `CASE`, 반복문, 명시적/묵시적 커서, 예외 세 종류 | 52~84쪽 |
| [9-2-3. 사용자 정의 함수와 트리거](9-2-3-function-and-trigger.md) | 스칼라/테이블 함수, DML 트리거, `:old`/`:new`, 세 객체 비교 | 85~109쪽 |

실습 코드: [`code/plsql-examples.sql`](code/plsql-examples.sql) — 본문 예제를 순서대로 모은 스크립트이다. SQL Developer에서 `F5`(스크립트 실행)로 실행한다.

## 한눈에 보는 비교

![PL/SQL 블록 구조 비교](images/04-block-structure.svg)

| | 프로시저 | 함수 | 트리거 |
| :--- | :--- | :--- | :--- |
| **공통점** | 데이터베이스 객체로 DBMS에 저장되고 PL/SQL로 작성한다 | ← | ← |
| **생성** | `CREATE PROCEDURE` | `CREATE FUNCTION` | `CREATE TRIGGER` |
| **실행** | `EXECUTE` 문 | `SELECT` 문 안에서 호출 | DML이 실행될 때 자동 |
| **반환** | 선택 (`OUT`으로 여러 개 가능) | **필수** (`RETURN`으로 1개) | 없음 |
| **트랜잭션 명령** | 사용 가능 | 제한적 | **사용 불가** |
| **용도** | SQL 한 문장으로 불가능한 복잡한 로직 | SQL 기능 확장 · 계산식 재사용 | 제약조건 · 업무 규칙 · 로그 |

## ★ 시험 대비 체크리스트

- [ ] `:=`는 대입, `=`는 비교이다. (C · 자바의 `=`, `==`에 해당)
- [ ] 파라미터 자료형에는 **길이와 `NOT NULL`을 쓸 수 없고**, 변수에는 쓸 수 있다.
- [ ] 초기화하지 않은 변수의 값은 **`NULL`**이다.
- [ ] `SELECT INTO`는 **정확히 한 행**일 때만 정상이다. 여러 행이면 커서를 쓴다.
- [ ] `ELSIF`이다. `ELSEIF`도 `ELSE IF`도 아니다.
- [ ] 커서 순서는 `DECLARE → OPEN → FETCH → (검사) → CLOSE`이다.
- [ ] 묵시적 커서의 `SQL%ISOPEN`은 항상 `FALSE`이다.
- [ ] 사용자 정의 예외는 `RAISE`로 직접 발생시킨다.
- [ ] `:old`, `:new`는 `FOR EACH ROW`가 있을 때만 쓸 수 있다.
- [ ] 트리거 안에서는 `COMMIT`, `ROLLBACK`을 쓸 수 없다.

## 다른 과목과의 연계

- [융합프로젝트 1-1. DB 프로그래밍 기초](../../convergence-project/week01-db-overview/1-1-db-programming-basics.md) — 같은 내용을 자바(JDBC) 쪽에서 다룬다.
- [융합프로젝트 2-1. JDBC 프로그래밍](../../convergence-project/week02-jdbc-mvc/2-1-jdbc-programming.md) — 커서의 `FETCH`는 `ResultSet.next()`에 대응한다.
- [자바프로그래밍 11주차. 예외 처리](../../java-programming/week11-exceptions/README.md) — `EXCEPTION WHEN`은 `catch`, `RAISE`는 `throw`에 대응한다.
- [과제 4. 프로시저 · 함수 · 트리거](../assignments/hw4-procedure-trigger/README.md)

---

[🏠 데이터베이스](../README.md) · [◀ 9-1주차](../week09-1-sql-functions/README.md) · [10주차 ▶](../week10-data-modeling-1/README.md)
