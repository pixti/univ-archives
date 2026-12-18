# 1. DB 프로그래밍: JDBC · 커넥션 풀 · 트랜잭션 · DB 설계 · MyBatis

[🏠 기말 대비 목록](README.md) · 다음: [2. 소켓 기초 ▶](2-socket-basics.md)

---

**범위**: [1주차](../week01-db-overview/README.md) \~ [5주차](../week05-mybatis/README.md). ★ 표시는 노트에서 "시험에 나올 내용"으로 표시한 항목이다.

## 먼저 외울 것

| 항목 | 규칙 |
|---|---|
| ★ JDBC 절차 | 드라이버 로드 → `Connection` → `Statement`/`PreparedStatement` → SQL 실행 → `ResultSet` → **역순으로 close** |
| 드라이버 로드 | JDBC 4.0부터 `Class.forName()` 생략 가능(자동 등록). 생략하면 `ClassNotFoundException` catch도 지운다 |
| ★ try-with-resources | 괄호 안 `AutoCloseable` 자원을 **선언의 역순**으로 자동 close. 예외가 나도 닫힌다 |
| 번호 | 열 번호 · `?` 번호는 **1부터** |
| 커서 | 처음엔 첫 행 **앞**(BOF) → 읽기 전에 반드시 `next()` |
| ★ PreparedStatement | `?`에 setter로 **값만** 바인딩 → SQL 인젝션 방지, 가독성 |
| ★ 실행 메소드 | `executeQuery` = SELECT → `ResultSet` / `executeUpdate` = INSERT · UPDATE · DELETE → 적용 행 수 `int` / `execute` = 모든 SQL → `boolean`(true면 ResultSet) |
| ★ 커넥션 풀 | `getConnection()` = 빌림, `close()` = **반납**(끊지 않음). 그래도 반드시 close |
| ★ 풀 설정 | `maxTotal ≥ initialSize`, `maxIdle ≥ minIdle`, **`maxTotal = maxIdle`** 권장 |
| ★ ACID | 원자성(all or nothing), 일관성(규칙 유지), 격리성(동시 = 순차 결과), 지속성(커밋은 장애에도 유지) |
| ★ 격리 수준 | Read Uncommitted < Read Committed < Repeatable Read < Serializable. 높을수록 무결성 ↑ 성능 ↓ |
| ★ auto-commit | 새 연결은 **auto-commit = true**. 묶으려면 `setAutoCommit(false)` → `commit()` / 실패 시 `rollback()` |
| ★ 트랜잭션 단위 | **커넥션 단위**. 여러 DAO를 묶으려면 **Service**가 커넥션을 얻어 같은 커넥션을 DAO들에 넘긴다 |
| DB 설계 | 인조키(BIGINT, AUTO_INCREMENT), **PK와 FK 이름 같게**, 1:N의 FK는 **N 쪽**, N:M은 **중간 테이블** |
| MyBatis | `openSession()`은 autoCommit **false** → 변경 뒤 `session.commit()`. 컬럼 = 프로퍼티면 `resultType`, 다르면 `resultMap` |

![커넥션 풀 대여·반납과 Service 계층 트랜잭션 묶기](../week03-dbcp-transaction/images/dbcp-transaction-flow.svg)

---

## 문제 1. JDBC 절차와 자원 해제

> ① JDBC 프로그램의 단계를 순서대로 쓰고, 닫는 순서를 쓰라.
> ② 다음 코드의 출력 순서를 쓰라. (`R`은 생성될 때 `open 이름`, 닫힐 때 `close 이름`을 출력하는 `AutoCloseable` 클래스이다.)
>
> ```java
> try (R r1 = new R("conn"); R r2 = new R("pstmt"); R r3 = new R("rs")) {
>     System.out.println("body");
> }
> ```

<details><summary><b>정답 보기</b></summary>

① 드라이버 로드 → `Connection` 연결 → `Statement`(`PreparedStatement`) 생성 → SQL 실행 → `ResultSet`으로 결과 수신 → 닫기. 닫는 순서는 **`ResultSet` → `Statement` → `Connection`** (연 순서의 역순)

②
```text
open conn
open pstmt
open rs
body
close rs
close pstmt
close conn
```

</details>

<details><summary><b>풀이 보기</b></summary>

**① JDBC 6단계와 각 단계의 코드**

| 단계 | 하는 일 | 코드 | 결과 객체 |
|:-:|---|---|---|
| 1 | 드라이버 로드 | `Class.forName("com.mysql.cj.jdbc.Driver")` (JDBC 4.0부터 생략 가능) | |
| 2 | DB 연결 | `DriverManager.getConnection(url, user, pw)` 또는 `dataSource.getConnection()` | `Connection` |
| 3 | SQL 문 객체 생성 | `conn.prepareStatement(sql)` | `PreparedStatement` |
| 4 | SQL 실행 | `pstmt.executeQuery()` / `executeUpdate()` | |
| 5 | 결과 받기 | `while (rs.next()) { rs.getString(1); … }` | `ResultSet` |
| 6 | 닫기 | `rs.close()` → `pstmt.close()` → `conn.close()` | |

- 나중에 만든 자원은 먼저 만든 자원에 **의존**한다(`rs`는 `pstmt`로, `pstmt`는 `conn`으로 만든다). 바깥 자원(`conn`)을 먼저 닫으면 안쪽 자원이 쓸 수 없게 되므로 **역순**으로 닫는다.

**② 출력 순서 추적**

| 순서 | 일어나는 일 | 출력 |
|:-:|---|---|
| 1 | `r1` 생성 (선언 1번째) | `open conn` |
| 2 | `r2` 생성 (선언 2번째) | `open pstmt` |
| 3 | `r3` 생성 (선언 3번째) | `open rs` |
| 4 | 블록 본문 실행 | `body` |
| 5 | 블록 종료 → 마지막 선언부터 `close()` | `close rs` |
| 6 | | `close pstmt` |
| 7 | | `close conn` |

- try-with-resources는 괄호 안 **선언 순서대로** 만들고, 블록이 끝나면 **선언의 역순**으로 `close()`를 자동 호출한다. 괄호 안 객체는 `AutoCloseable`을 구현해야 한다.
- 블록에서 **예외가 나도** 먼저 자원을 역순으로 닫은 뒤 catch로 간다. finally가 있으면 그다음이다. 그래서 `finally`에서 일일이 null 검사하며 닫던 코드가 필요 없어진다.
- 위 출력은 JDK 25에서 실제로 실행해 확인한 결과이다.
- 커넥션 풀을 쓰면 `conn.close()`는 연결을 끊는 것이 아니라 풀에 **반납**하는 것이다.

</details>

## 문제 2. Statement와 SQL 인젝션

> 로그인 코드가 다음과 같다. 사용자가 아이디에 `admin`, 비밀번호에 `' OR '1'='1`을 입력했다.
>
> ```java
> String sql = "SELECT * FROM member WHERE id='" + id + "' AND pw='" + pw + "'";
> ResultSet rs = stmt.executeQuery(sql);
> ```
> ① 실제로 실행되는 SQL은? ② 어떤 문제가 생기는가? ③ `PreparedStatement`로 고친 코드를 쓰라.

<details><summary><b>정답 보기</b></summary>

① `SELECT * FROM member WHERE id='admin' AND pw='' OR '1'='1'`

② WHERE 조건이 `(id='admin' AND pw='') OR '1'='1'`이 되어 **항상 참**이므로, 비밀번호를 몰라도 로그인된다(**SQL 인젝션**).

③
```java
String sql = "SELECT * FROM member WHERE id = ? AND pw = ?";
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, id);
    pstmt.setString(2, pw);
    try (ResultSet rs = pstmt.executeQuery()) {
        if (rs.next()) { /* 로그인 성공 */ }
    }
}
```

</details>

<details><summary><b>풀이 보기</b></summary>

**① SQL 문자열 만들기**: 문자열 덧셈을 한 조각씩 이어 붙인다.

| 조각 | 내용 |
|---|---|
| `"SELECT * FROM member WHERE id='"` | `SELECT * FROM member WHERE id='` |
| `+ id` | `admin` |
| `+ "' AND pw='"` | `' AND pw='` |
| `+ pw` | `' OR '1'='1` ← 입력값의 첫 `'`가 pw 값을 **닫아 버림** |
| `+ "'"` | `'` ← 입력값 끝의 `'1`과 짝이 됨 |
| 결과 | `SELECT * FROM member WHERE id='admin' AND pw='' OR '1'='1'` |

**② 조건 해석**: SQL에서 AND가 OR보다 먼저 계산된다.

```text
WHERE ( id='admin' AND pw='' )  OR  ( '1'='1' )
        ───── 거짓(비밀번호 틀림) ─────     ── 항상 참 ──
      → 거짓 OR 참 = 참  → 모든 행이 조회됨 → rs.next()가 true → 로그인 성공
```

- `Statement`는 값을 문자열 덧셈으로 SQL에 끼워 넣으므로, 입력값에 든 따옴표가 **SQL 문법의 일부**가 된다. 공격자는 따옴표로 값을 닫고 자기 조건을 덧붙인다.
**③ PreparedStatement가 막는 원리**

- `prepareStatement(sql)` 시점에 SQL의 **구조**(`WHERE id = ? AND pw = ?`)가 먼저 확정된다.
- `setString(2, pw)`로 넣은 `' OR '1'='1`은 "그런 비밀번호"라는 **문자열 값 하나**로 취급된다. 드라이버가 따옴표를 이스케이프하거나 값을 SQL과 따로 보내므로 SQL 문법으로 해석되지 않는다.
- 결과: `pw`가 정확히 `' OR '1'='1`인 회원을 찾게 되어 아무 행도 나오지 않는다 → 로그인 실패.
- 덤으로 따옴표 · `+`가 사라져 **가독성**이 좋아지고, 같은 SQL을 값만 바꿔 여러 번 실행할 때 **효율**적이다.
- ⚠ `?` 번호는 **1부터**이다. `pstmt.executeQuery(sql)`처럼 SQL을 다시 넘기면 안 된다(`Statement`에서 물려받은 메소드라 컴파일은 되지만 오류가 난다). 인자 없는 `executeQuery()`를 쓴다.

</details>

## 문제 3. 실행 메소드

> 빈칸에 알맞은 메소드와 반환형을 쓰라.
>
> | SQL | 메소드 | 반환형 | 반환값의 의미 |
> |---|---|---|---|
> | `SELECT * FROM board` | (가) | (나) | 조회 결과 |
> | `UPDATE board SET title = ? WHERE id = ?` | (다) | (라) | (마) |
> | 종류를 모르는 SQL | (바) | (사) | (아) |

<details><summary><b>정답 보기</b></summary>

| (가) | (나) | (다) | (라) | (마) | (바) | (사) | (아) |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| `executeQuery` | `ResultSet` | `executeUpdate` | `int` | 적용된 행 수 | `execute` | `boolean` | true면 ResultSet이 있음 |

</details>

<details><summary><b>풀이 보기</b></summary>

**SQL 종류로 고르기**

| 메소드 | 쓰는 SQL | 반환 | 반환값 사용 예 |
|---|---|---|---|
| `executeQuery()` | **SELECT** (결과 행이 있는 SQL) | `ResultSet` | `while (rs.next()) { … }` |
| `executeUpdate()` | **INSERT · UPDATE · DELETE** (+ CREATE 등 DDL은 0) | `int` (적용된 행 수) | `if (n == 1) 성공` |
| `execute()` | 아무 SQL (종류를 모를 때) | `boolean` | true → `getResultSet()`, false → `getUpdateCount()` |

- ⚡ 외우는 법: 결과를 **조회(Query)** 하면 ResultSet, 데이터를 **바꾸면(Update)** 바뀐 행 수
- `execute()`가 `false`를 반환하는 것은 **실패가 아니라** "결과가 ResultSet이 아니다"(UPDATE 등)라는 뜻이다. 실패는 `SQLException`으로 알린다. 적용 행 수는 `getUpdateCount()`로 얻는다.
- ⚠ `executeQuery`로 INSERT를, `executeUpdate`로 SELECT를 실행하면 `SQLException`이 난다.
- `UPDATE`가 `0`을 반환하면 조건에 맞는 행이 없었다는 뜻이다. 예외는 나지 않는다.

</details>

## 문제 4. 커넥션 풀 설정

> ① `maxIdle = 10`, `maxTotal = 15`일 때, 15개를 모두 빌려 쓴 뒤 차례로 반납하면 어떤 일이 생기는가? 바람직한 설정은?
> ② 다음 설정 중 논리적으로 잘못된 것을 모두 고르라.
> (a) `initialSize = 10, maxTotal = 5` (b) `maxIdle = 3, minIdle = 5` (c) `initialSize = 10, maxTotal = 10, maxIdle = 10, minIdle = 5`
> ③ 풀에서 빌린 커넥션을 `close()`하지 않으면 어떻게 되는가?

<details><summary><b>정답 보기</b></summary>

① 10개까지는 풀에 남지만 11\~15번째는 반납될 때 Idle이 꽉 차 **닫혀 삭제**된다. 다시 많이 필요해지면 또 만들어야 해서 **생성 · 삭제가 반복**된다. **`maxTotal = maxIdle`** 로 맞춘다.
② **(a), (b)**
③ 반납되지 않아 풀의 커넥션이 바닥난다(`maxTotal`개를 모두 빌려 간 상태). 다음 요청은 커넥션을 얻지 못하고 기다리거나 실패한다.

</details>

<details><summary><b>풀이 보기</b></summary>

**네 설정값의 뜻**

| 설정 | 뜻 |
|---|---|
| `initialSize` | 풀을 만들 때 **처음 만들어 두는** 커넥션 수 |
| `maxTotal` | 동시에 존재할 수 있는(빌려준 것 + 쉬는 것) **최대** 커넥션 수 |
| `maxIdle` | 반납되어 **쉬고 있을 수 있는**(Idle) 최대 수. 넘으면 반납 시 닫음 |
| `minIdle` | 최소한 쉬고 있게 유지하는 수 |

**① 상황 추적** (`maxIdle = 10`, `maxTotal = 15`)

| 순서 | 일 | Active (빌려줌) | Idle (쉼) | 비고 |
|:-:|---|:-:|:-:|---|
| 1 | 15개 모두 대여 | 15 | 0 | 10개로 모자라 5개를 새로 만듦 |
| 2 | 10개 반납 | 5 | 10 | Idle이 `maxIdle`에 도달 |
| 3 | 나머지 5개 반납 | 0 | 10 | Idle 자리가 없어 5개는 **닫혀 삭제** |
| 4 | 다시 15개 필요 | 15 | 0 | 5개를 **또 새로 만듦** → 반복 |

- 커넥션 생성은 네트워크 연결과 인증이 필요해 비싸다. 만들고 버리기를 반복하면 풀을 쓰는 의미가 줄어든다. `maxTotal = maxIdle`(= 15)이면 만든 커넥션을 버리지 않는다.

**② 설정 판단**

| 설정 | 판단 |
|---|---|
| (a) | 처음 만드는 개수(10)가 최대(5)보다 크다 → `maxTotal ≥ initialSize` 위반 |
| (b) | 최대 Idle(3)이 최소 Idle(5)보다 작다 → `maxIdle ≥ minIdle` 위반 |
| (c) | 10 ≥ 10, 10 ≥ 5를 모두 만족하고 `maxTotal = maxIdle`이므로 바람직하다 |

**③** `close()`를 하지 않으면 그 커넥션은 계속 Active로 남는다. 요청마다 하나씩 새는 셈이라 곧 Active = `maxTotal`이 되고, 다음 `getConnection()`은 반납을 기다리다 시간 초과로 실패한다(**커넥션 누수**). try-with-resources로 닫는 이유이다.

- `getConnection()`은 새로 연결하는 것이 아니라 미리 만든 연결을 **빌리는** 것이고, `close()`는 끊는 것이 아니라 **반납**이다. 연결을 만드는 비용(네트워크 연결, 인증)이 크기 때문에 풀을 쓴다.
- 💡 수업 코드는 `maxIdle`을 정하지 않아 기본값 8이 되었다. 그러면 10개를 쓰고 반납할 때 2개는 닫힌다.

</details>

## 문제 5. ACID와 격리 수준

> ① 다음 설명에 해당하는 ACID 성질은? (가) 계좌 이체 중 출금만 되고 입금은 실패하면 출금도 취소한다. (나) 커밋된 결과는 정전이 나도 로그로 복구된다. (다) 여러 트랜잭션을 동시에 실행한 결과가 순서대로 실행한 결과와 같다. (라) 잔액은 음수가 될 수 없다는 규칙이 트랜잭션 전후에 유지된다.
> ② 다음 표를 O(발생 가능) / X(막음)로 채워라.
>
> | 격리 수준 | Dirty Read | Non-Repeatable Read | Phantom Read |
> |---|:-:|:-:|:-:|
> | Read Uncommitted | | | |
> | Read Committed | | | |
> | Repeatable Read | | | |
> | Serializable | | | |
>
> ③ 앨리스가 제목을 'ACID'로 UPDATE했지만 커밋하기 전에 밥이 'ACID'를 읽었고, 그 뒤 앨리스가 롤백했다. 이 현상의 이름과, 이것을 막는 가장 낮은 격리 수준은?

<details><summary><b>정답 보기</b></summary>

① (가) **원자성** (나) **지속성** (다) **격리성** (라) **일관성**

②

| 격리 수준 | Dirty Read | Non-Repeatable Read | Phantom Read |
|---|:-:|:-:|:-:|
| Read Uncommitted | O | O | O |
| Read Committed | X | O | O |
| Repeatable Read | X | X | O |
| Serializable | X | X | X |

③ **Dirty Read**, **Read Committed**

</details>

<details><summary><b>풀이 보기</b></summary>

**① ACID 판단 기준**

| 성질 | 핵심 질문 | 문항 |
|---|---|:-:|
| 원자성 (Atomicity) | 전부 되거나 **전부 안 되는가**? (all or nothing) | (가) 출금만 되면 출금도 취소 |
| 일관성 (Consistency) | 트랜잭션 전후로 **규칙(제약 조건)** 이 지켜지는가? | (라) 잔액 ≥ 0 |
| 격리성 (Isolation) | 동시에 실행해도 **차례로 실행한 것과 같은가**? | (다) |
| 지속성 (Durability) | **커밋한 결과는** 장애가 나도 남는가? | (나) 정전 후 로그로 복구 |

**② 격리 수준 표**

- 표는 위로 갈수록 O가 많은 **계단 모양**이다. 수준이 하나 올라갈 때마다 왼쪽부터 문제를 하나씩 막는다고 외운다.

| 격리 수준 | 다른 트랜잭션의 무엇을 볼 수 있나 | 막는 현상 |
|---|---|---|
| Read Uncommitted | 커밋 안 된 변경까지 | 없음 |
| Read Committed | **커밋된** 변경만 | Dirty Read |
| Repeatable Read | 내가 읽은 행은 트랜잭션 끝까지 같은 값 | + Non-Repeatable Read |
| Serializable | 완전히 차례로 실행한 것처럼 | + Phantom Read |

**③** 밥이 읽은 'ACID'는 앨리스가 롤백해 **존재한 적 없는 값**이 되었다. 커밋되지 않은 값을 읽은 것이므로 **Dirty Read**이다. 커밋된 값만 읽게 하는 **Read Committed**부터 막을 수 있다.

| 현상 | 뜻 |
|---|---|
| Dirty Read | **커밋되지 않은** 값을 읽음 (롤백되면 존재한 적 없는 값) |
| Non-Repeatable Read | 같은 행을 두 번 읽었는데 그 사이 다른 트랜잭션이 **수정 · 커밋**해 값이 다름 |
| Phantom Read | 같은 조건으로 두 번 조회했는데 그 사이 **추가된 행**이 나타남 |

- 격리 수준을 높일수록 무결성은 좋아지지만 성능은 떨어진다(반비례).

</details>

## 문제 6. JDBC 트랜잭션 코드

> 빈칸 ①\~⑤를 채워 두 개의 UPDATE를 하나의 트랜잭션으로 만들어라.
>
> ```java
> Connection conn = null;
> try {
>     conn = dataSource.getConnection();
>     conn.①;
>     accountDAO.withdraw(conn, from, money);
>     accountDAO.deposit(conn, to, money);
>     conn.②;
> } catch (SQLException e) {
>     if (conn != null) try { conn.③; } catch (SQLException ex) { }
> } finally {
>     try {
>         if (conn != null) conn.④;
>         if (conn != null) conn.⑤;
>     } catch (SQLException ex) { }
> }
> ```

<details><summary><b>정답 보기</b></summary>

| ① | ② | ③ | ④ | ⑤ |
|:-:|:-:|:-:|:-:|:-:|
| `setAutoCommit(false)` | `commit()` | `rollback()` | `setAutoCommit(true)` | `close()` |

</details>

<details><summary><b>풀이 보기</b></summary>

| 칸 | 코드 | 위치 | 이유 |
|:-:|---|---|---|
| ① | `setAutoCommit(false)` | SQL 실행 **전** | 새 연결은 auto-commit 모드라 SQL마다 바로 커밋된다. 꺼야 두 SQL이 하나의 트랜잭션이 된다. |
| ② | `commit()` | try의 **마지막** | 두 SQL이 모두 성공했을 때만 여기까지 온다 → 확정 |
| ③ | `rollback()` | catch | 하나라도 실패하면 이미 실행한 것까지 취소한다(원자성) |
| ④ | `setAutoCommit(true)` | finally | 풀의 커넥션은 반납 후 다른 코드가 다시 쓴다. `false`인 채로 반납되면 다음 사용자의 변경이 커밋되지 않을 수 있으므로 원래대로 돌린다. |
| ⑤ | `close()` | finally 마지막 | 풀에 반납한다. 성공 · 실패와 상관없이 반드시 실행되도록 finally에 둔다. |

**실패할 때의 흐름**: `withdraw` 성공 → `deposit`에서 `SQLException` → ② `commit()`을 건너뛰고 catch로 → ③ `rollback()`으로 출금도 취소 → finally에서 ④ · ⑤

- `conn != null` 검사는 `getConnection()` 자체가 실패해 `conn`이 null인 경우를 대비한 것이다.
- `rollback()`도 `SQLException`을 던질 수 있어 안쪽에 try-catch가 한 번 더 있다.

- ★ 트랜잭션은 **커넥션 단위**이므로 `withdraw`와 `deposit`에 **같은 `conn`** 을 넘겨야 한다. 각 DAO가 커넥션을 따로 얻으면 서로 다른 트랜잭션이 되어 한쪽만 롤백되지 않는다.
- 커넥션을 받은 DAO는 **커넥션을 닫지 않는다**(`PreparedStatement`만 닫는다). 닫는 것은 커넥션을 얻은 Service의 일이다.

</details>

## 문제 7. DB 설계

> ① 회원(member)과 게시글(board)은 1:N이다. FK는 어느 테이블에 두고 이름은 무엇으로 하는가? (회원의 PK는 `member_id`)
> ② 학생과 강의는 N:M이다. 어떻게 테이블을 만드는가?
> ③ 주민등록번호가 유일하더라도 PK로 쓰지 않고 인조키를 쓰는 이유는?

<details><summary><b>정답 보기</b></summary>

① **board(N 쪽)** 에 `member_id`라는 이름으로 둔다.
② 학생과 강의 사이에 **중간 테이블**(예: 수강 `enrollment(student_id, lecture_id, …)`)을 두어 1:N 두 개로 푼다.
③ 비즈니스 값은 바뀔 수 있다(보안 정책으로 저장 금지 등). 인조키는 의미가 없어 **비즈니스 변경에 유연**하다.

</details>

<details><summary><b>풀이 보기</b></summary>

**① 1:N에서 FK 위치**

```text
member (1)                       board (N)
┌───────────┬──────┐            ┌──────────┬────────┬───────────┐
│ member_id │ name │            │ board_id │ title  │ member_id │ ← FK (PK와 같은 이름)
├───────────┼──────┤            ├──────────┼────────┼───────────┤
│ 1         │ kim  │ ◀───────── │ 10       │ 안녕   │ 1         │
│           │      │ ◀───────── │ 11       │ 질문   │ 1         │
└───────────┴──────┘            └──────────┴────────┴───────────┘
```

- 1:N의 FK는 항상 **"다" 쪽**에 둔다. 게시글 하나의 작성자는 한 명이므로 board 행마다 member_id 값이 하나씩 들어간다. 반대로 member에 board_id를 두면 kim의 칸 하나에 10, 11을 함께 넣어야 한다(다중값, 정규화 위반).

**② N:M** 학생 한 명이 여러 강의를, 강의 하나를 여러 학생이 듣는다. 어느 쪽에 FK를 두어도 다중값이 생기므로 중간 테이블 `enrollment(enrollment_id, student_id, lecture_id, …)`를 만들어 **student 1:N enrollment N:1 lecture**로 푼다.

**③ 인조키**: 주민등록번호처럼 의미 있는 값(자연키)은 법 · 정책이 바뀌면 저장 자체가 금지되거나 형식이 바뀔 수 있다. PK가 바뀌면 그것을 FK로 쓰는 모든 테이블을 고쳐야 한다. 의미 없는 일련번호(인조키)는 이런 변경의 영향을 받지 않는다.
- ★ PK와 FK의 이름을 **같게** 한다. FK는 PK를 복사하는 개념이기 때문이다.
- ★ 인조키는 `BIGINT AUTO_INCREMENT`처럼 **크게** 잡는다.
- 식별 관계(부모 PK를 자식 PK에 포함)보다 **인조키를 이용한 비식별 관계**를 권장한다. 복합 PK는 같은 조합을 두 번 넣을 수 없어 요구 사항이 바뀌면 고치기 어렵다.
- 1:1은 주 테이블(객체지향 선호)이나 대상 테이블(1:N 전환에 유리) 중 하나에 FK를 둔다.

</details>

## 문제 8. MyBatis

> ① 다음 코드를 실행했는데 DB에 행이 추가되지 않았다. 이유와 해결 방법은?
>
> ```java
> try (SqlSession session = sqlSessionFactory.openSession()) {
>     session.insert("board.insert", dto);
> }
> ```
> ② 테이블 컬럼은 `reg_date`, DTO 프로퍼티는 `regDate`이다. `resultType`과 `resultMap` 중 무엇을 써야 하는가?
> ③ JDBC와 비교해 MyBatis가 대신해 주는 일 세 가지를 쓰라.

<details><summary><b>정답 보기</b></summary>

① `openSession()`은 autoCommit이 **false**인 세션을 연다. 커밋 없이 `close()`하면 롤백된다. `insert` 뒤에 **`session.commit()`** 을 호출한다.
② 이름이 다르므로 **`resultMap`** 으로 `column="reg_date"`와 `property="regDate"`를 직접 매핑한다. (둘 중 **하나만** 쓴다.)
③ 결과를 DTO로 **자동 매핑**, `#{이름}`으로 **파라미터 바인딩**, 자원 해제를 `session.close()` 하나로, `SQLException`을 언체크 예외(`PersistenceException`)로 바꿔 줌, SQL을 XML · 어노테이션에 **모아 관리** 중 세 가지

</details>

<details><summary><b>풀이 보기</b></summary>

**① 왜 반영되지 않았나**

| 순서 | 일 |
|:-:|---|
| 1 | `openSession()` → autoCommit **false**인 세션(= `setAutoCommit(false)`인 커넥션) |
| 2 | `session.insert(...)` → INSERT 실행, 아직 커밋 전 |
| 3 | try-with-resources가 `session.close()` → 커밋되지 않은 변경은 **롤백** |

- 해결: `session.insert(...);` 다음 줄에 `session.commit();`을 넣는다. 또는 `openSession(true)`로 auto-commit 세션을 연다(트랜잭션으로 묶을 필요가 없을 때).

**② resultType과 resultMap**

```xml
<!-- 이름이 같을 때: resultType 하나로 자동 매핑 -->
<select id="list" resultType="BoardDTO">SELECT * FROM board</select>

<!-- 이름이 다를 때: resultMap으로 직접 연결 -->
<resultMap id="boardMap" type="BoardDTO">
  <result column="reg_date" property="regDate"/>
</resultMap>
<select id="list" resultMap="boardMap">SELECT * FROM board</select>
```

- SQL에서 `SELECT reg_date AS regDate`처럼 별칭을 주면 `resultType`으로도 매핑된다(대안).

**③** JDBC에서 직접 하던 일 — `pstmt.setString(1, …)`, `rs.getString(…)`으로 DTO 채우기, `rs · pstmt · conn` 닫기, `SQLException` 처리 — 을 MyBatis가 대신한다.

- MyBatis도 내부적으로 JDBC를 쓴다. `session.commit()`이 결국 `conn.commit()`을 부른다. 여러 DAO 작업을 묶으려면 **같은 `SqlSession`** 을 공유하고 마지막에 한 번 커밋한다(JDBC에서 같은 커넥션을 공유한 것과 같다).
- 설정 XML은 요소 **순서**가 정해져 있다(typeAliases → environments → mappers). URL의 `&`는 XML 안에서 `&amp;`로 쓴다.
- 팀 프로젝트의 프로젝트 검색(카테고리 · 진행/마감 필터 + 정렬)은 **MyBatis 동적 SQL**로 작성해야 했다(`@SelectProvider` + SQL 빌더). 파라미터가 여러 개이면 Provider 메소드에도 `@Param`이 필요하다.

</details>

## 문제 9. O / X

> 1. JDBC 4.0 이후에는 `Class.forName()`을 생략해도 드라이버가 자동으로 등록된다.
> 2. `rs.getString(0)`은 첫 번째 열을 읽는다.
> 3. `ResultSet`의 커서는 처음에 첫 번째 행에 있다.
> 4. 커넥션 풀을 쓰면 `close()`를 호출하지 않아도 된다.
> 5. JDBC의 새 연결은 기본적으로 auto-commit 모드이다.
> 6. 트랜잭션은 DAO 단위로 관리된다.
> 7. `SQLException`은 대부분 복구할 수 없으므로 정보를 남기고 `RuntimeException`으로 감싸 던진다.
> 8. 1:N 관계의 FK는 1 쪽 테이블에 둔다.
> 9. MyBatis의 `openSession()`은 autoCommit이 true인 세션을 연다.
> 10. 싱글톤 대신 `main`에서 객체를 한 번만 만들어 생성자로 주입해 공유한다.

<details><summary><b>정답 보기</b></summary>

| 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| O | X | X | X | O | X | O | X | X | O |

</details>

<details><summary><b>풀이 보기</b></summary>

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | O | JDBC 4.0(Java 6)부터 드라이버 jar 안의 서비스 설정 파일을 읽어 자동 등록한다. 슬라이드의 "Java 7 이후"는 부정확하다. 생략하면 `ClassNotFoundException` catch도 지운다. | |
| 2 | X | JDBC의 열 번호 · `?` 번호는 SQL 관례를 따라 1부터 센다. 0을 넣으면 `SQLException`이 난다. | `rs.getString(1)`이 첫 번째 열을 읽는다. |
| 3 | X | 커서는 처음에 첫 행 **앞**(BOF)에 있다. `next()`가 다음 행으로 옮기며 행이 있으면 true를 돌려준다. | 커서는 처음에 첫 행 앞에 있으므로 읽기 전에 **`next()`** 를 먼저 부른다. |
| 4 | X | 풀의 커넥션은 `close()`가 곧 **반납**이다. 부르지 않으면 커넥션이 새어 풀이 바닥난다(문제 4 ③). | 커넥션 풀을 써도 **반드시 `close()`** 를 호출한다. |
| 5 | O | 그래서 1 · 2주차 코드에는 `commit()`이 없어도 변경이 바로 반영되었다. | |
| 6 | X | `commit()` · `rollback()`이 `Connection`의 메소드이므로 같은 커넥션에서 실행한 SQL끼리 묶인다. | 트랜잭션은 **커넥션** 단위로 관리된다. 여러 DAO를 묶으려면 Service가 같은 커넥션을 넘긴다. |
| 7 | O | `SQLException`은 checked 예외라 그대로 두면 Service · View까지 `throws`가 퍼진다. 대부분 코드로 복구할 수 없으므로 로그를 남기고 언체크 예외로 감싼다. MyBatis는 처음부터 언체크 예외(`PersistenceException`)를 던진다. | |
| 8 | X | 1 쪽에 두면 한 칸에 여러 값이 들어가야 한다(문제 7). | 1:N 관계의 FK는 **N 쪽**에 둔다. |
| 9 | X | `openSession()`은 트랜잭션 관리를 위해 auto-commit을 끈 세션을 연다. | `openSession()`은 autoCommit이 **false**인 세션을 연다. 그래서 `commit()`이 필요하다. |
| 10 | O | 싱글톤은 전역 상태라 테스트 · 교체가 어렵다. 수업은 `main`에서 DAO · Service를 한 번만 만들어 생성자로 넘기는(의존성 주입) 방식을 쓴다. | |

</details>

---

[🏠 기말 대비 목록](README.md) · 다음: [2. 소켓 기초 ▶](2-socket-basics.md)
