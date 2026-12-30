# 3-2. 트랜잭션과 SQL 예외 처리 (ACID · 격리 수준 · auto-commit · SQLException)

[🏠 3주차 학습 가이드](README.md) · [◀ 3-1. 커넥션 풀](3-1-connection-pool.md) · 다음 주차: [4주차 트랜잭션 관리와 DB 설계 기초 ▶](../week04-db-design/README.md)

---

## 1. 트랜잭션 (Transaction)

**트랜잭션**은 하나 이상의 SQL 문으로 이루어진, 논리적이고 **원자적인 작업 단위**이다(A logical, atomic unit of work that contains one or more SQL statements). atom은 "더 이상 쪼갤 수 없는 것"이라는 뜻의 그리스어에서 왔다.

```mermaid
flowchart LR
    subgraph T["Transaction"]
        direction LR
        s1["SQL 1"] --> s2["SQL 2"] --> s3["SQL n"]
    end
    T -->|"모두 성공"| c["commit<br/>DB에 영구 반영"]
    T -->|"중간에 error"| r["rollback (undo)<br/>트랜잭션 시작 전으로 되돌림"]
```

- **commit**: 트랜잭션의 모든 변경을 DB에 확정한다.
- **rollback**: 트랜잭션 안에서 한 변경을 모두 취소하고 시작 전 상태로 되돌린다.
- 예: 계좌 이체 = "A 계좌에서 출금" + "B 계좌에 입금". 출금만 되고 입금이 실패하면 돈이 사라지므로 둘은 하나의 트랜잭션이어야 한다.

---

## 2. ACID ★

트랜잭션이 지켜야 할 네 가지 성질이다.

| 성질 | 뜻 | 설명 |
|---|---|---|
| **A**tomicity (원자성) | All or nothing | 트랜잭션의 모든 작업이 수행되거나, 하나도 수행되지 않는다. 모든 태스크가 성공하거나 모든 태스크가 실패한다. |
| **C**onsistency (일관성) | 올바른 상태 유지 | 트랜잭션 전후에 DB가 **올바른 상태**(도메인의 제약과 규칙)를 지킨다. 예: 잔액(돈)은 0 이상, 고등학교 학년은 1\~3, 기본 키는 NOT NULL이고 UNIQUE |
| **I**solation (격리성, 고립성) | 트랜잭션 간 간섭 없음 | 여러 트랜잭션을 동시에 실행한 결과가, 그 트랜잭션들을 **순서대로 하나씩** 실행한 결과와 같아야 한다. |
| **D**urability (지속성) | 커밋은 영구적 | 한번 커밋된 트랜잭션은 시스템 장애(정전, 충돌)가 나도 커밋된 상태로 남는다. |

슬라이드의 그림을 옮기면 다음과 같다.

```text
일관성:  correct status ──[ Transaction ]──▶ correct status
         (트랜잭션 전후 모두 올바른 상태)

격리성:  순차 실행  [ TS1 ][   TS2   ][   TS3   ]          ──▶ DB state
                                                                 =
         동시 실행  [  TS1  ]
                        [  TS2  ]
                            [  TS3  ]                ──▶ DB state
         (겹쳐 실행해도 순서대로 하나씩 실행한 것과 같은 DB 상태가 되어야 한다)

지속성:  Transaction [ 1 | 2 | 3 ] ─ commit ─ outage(정전 · 충돌)
         commit 직후에도 변경 내용(changes)은 디스크 버퍼에서 디스크에 쓰이기를
         기다리는 중일 수 있다.
```

📝 수업 중:
- 일관성: 그 도메인이 가질 수 있는 값을 트랜잭션이 끝난 뒤에도 가지고 있는가이다.
- 격리성: 동시에 수행해도 (순서대로 수행한 것과) 동일하게 보장되어야 한다.
- 지속성: 커밋되면 영구적으로 DB에 반영되어야 하는데, 하드웨어 결함으로 디스크에 기록되지 못하는 경우가 문제가 된다.

**지속성을 지키는 방법**: 커밋해도 변경 내용은 잠시 메모리(디스크 버퍼)에서 디스크에 쓰이기를 기다린다. 이때 정전이 나면 변경이 사라질 수 있다. 그래서 DBMS는 트랜잭션 조작을 **하드 디스크(비휘발성)에 로그로 먼저 기록**하고, 시스템에 이상이 생기면 그 로그를 써서 이상 발생 전까지 복원한다.

> 💡 **참고:** 원자성은 rollback(실패 시 되돌리기), 일관성은 제약 조건(PK, NOT NULL, CHECK 등)과 애플리케이션 로직, 격리성은 락(lock)과 격리 수준, 지속성은 로그(MySQL InnoDB의 redo log)로 지킨다.

---

## 3. 격리 수준 (Isolation level) ★

여러 트랜잭션이 같은 데이터에 접근해 수정(추가)할 때 생길 수 있는 문제와, 그것을 어디까지 막을지 정하는 설정이다. 격리 수준을 높일수록 무결성(integrity)은 좋아지지만 성능(performance)은 떨어진다. **격리 수준과 성능은 반비례**한다.

| 격리 수준 | Dirty Read | Non-Repeatable Read | Phantom Read |
|---|:---:|:---:|:---:|
| Read Uncommitted (level 0) | O | O | O |
| Read Committed (level 1) | X | O | O |
| Repeatable Read (level 2) | X | X | O |
| Serializable (level 3) | X | X | X |

(O = 문제가 생길 수 있음, X = 막음)

📝 수업 중: 고립성을 강화할수록 데이터 무결성은 보장되지만 속도가 느려진다. 방법은 크게 4가지이다.

### Read Uncommitted: Dirty Read

커밋되지 않은 레코드도 읽을 수 있도록 허용한다. 가장 낮은 단계이다.

```mermaid
sequenceDiagram
    participant A as Alice
    participant DB as Database
    participant B as Bob
    Note over DB: post id=1, title='Transactions'
    A->>DB: BEGIN TRANSACTION
    B->>DB: BEGIN TRANSACTION
    A->>DB: UPDATE post SET title='ACID' WHERE id=1
    Note over DB: title='ACID' (아직 커밋 안 됨)
    B->>DB: SELECT * FROM post WHERE id=1
    DB-->>B: title='ACID' ← 커밋 안 된 값
    A->>DB: ROLLBACK
    Note over DB: title='Transactions'로 되돌아감
    Note over B: Bob은 존재한 적 없는 값 'ACID'를 읽었다
```

- 문제: 믿을 수 없는 데이터를 읽는다(**Dirty Read**).

📝 수업 중: 앨리스와 밥의 트랜잭션이 동시에 실행된다. 앨리스가 ACID로 업데이트했지만 아직 커밋하지 않았는데 밥은 ACID로 읽었다. 그 뒤 앨리스가 롤백해서 Transactions로 다시 바뀐다.

### Read Committed: Non-Repeatable Read

커밋된 데이터만 보여 준다. Dirty Read는 없다.

```mermaid
sequenceDiagram
    participant A as Alice
    participant DB as Database
    participant B as Bob
    Note over DB: post id=1, title='Transactions'
    A->>DB: BEGIN TRANSACTION
    B->>DB: BEGIN TRANSACTION
    B->>DB: SELECT * FROM post WHERE id=1
    DB-->>B: title='Transactions'
    A->>DB: UPDATE post SET title='ACID' WHERE id=1
    A->>DB: COMMIT
    B->>DB: SELECT * FROM post WHERE id=1 (같은 쿼리)
    DB-->>B: title='ACID' ← 결과가 달라졌다
```

- 문제: **하나의 트랜잭션 안에서** 같은 SELECT 쿼리의 결과가 다르다(**Non-Repeatable Read**). Bob이 이미 읽은 행을 다른 트랜잭션이 UPDATE · DELETE할 수 있기 때문이다.

📝 수업 중: non-repeatable 문제는 동일한 값을 보장하지 못하는 것이다. 하나의 트랜잭션 안에서 밥은 처음에 Transactions를, 나중에 ACID를 읽는다.

### Repeatable Read: Phantom Read

트랜잭션 안에서 처음 읽은 레코드(snapshot)를 다음에도 쓴다. 다른 트랜잭션이 커밋해서 생긴 변경은 보이지 않는다. 이미 읽은 행은 다른 트랜잭션이 **UPDATE할 수 없지만**, 새 행을 **INSERT하는 것은 가능**하다.

```mermaid
sequenceDiagram
    participant A as Alice
    participant DB as Database
    participant B as Bob
    Note over DB: post_comment id=1,2,3 (post_id=1)
    B->>DB: BEGIN TRANSACTION
    B->>DB: SELECT * FROM post_comment WHERE post_id=1
    DB-->>B: 3행 (id 1, 2, 3)
    A->>DB: BEGIN TRANSACTION
    A->>DB: INSERT INTO post_comment (id, post_id) VALUES (4, 1)
    A->>DB: COMMIT
    B->>DB: SELECT * FROM post_comment WHERE post_id=1 (같은 쿼리)
    DB-->>B: 4행 (id 1, 2, 3, 4) ← 유령 행이 나타남
```

- 문제: 다른 트랜잭션이 행을 추가하거나 지우면, 같은 조건의 조회에서 **없던 행이 나타나거나 있던 행이 사라진다**(**Phantom Read**, 유령 읽기).

📝 수업 중: 밥이 1, 2, 3을 읽었다. 앨리스가 4번을 INSERT하고 커밋해서 최종적으로 4개가 되었다. 밥이 다시 읽었더니 4번이 나타났다. 이를 팬텀 리드(phantom read)라고 한다.

### Serializable

가장 엄격한 단계이다. 테이블에 락을 걸고 다른 트랜잭션이 INSERT하지 못하게 막는다. 세 가지 문제가 모두 생기지 않지만, 트랜잭션들이 사실상 하나씩 차례로 실행되므로 가장 느리다.

📝 수업 중: INSERT도 못 하게 하는 것이 serializable이다. 테이블에 락을 걸어 다른 트랜잭션이 INSERT하지 못하게 한다.

> ⚠ **주의: 이름과 상수값**
> - 슬라이드 표의 "Serializable Read", "SERIABLIZABLE"은 오타이다. 정식 이름은 **SERIALIZABLE**이다.
> - level 0\~3은 단계를 나타낸 번호이다. JDBC의 상수값은 다르다(JDK에서 확인).
> ```text
> Connection.TRANSACTION_NONE = 0
> Connection.TRANSACTION_READ_UNCOMMITTED = 1
> Connection.TRANSACTION_READ_COMMITTED = 2
> Connection.TRANSACTION_REPEATABLE_READ = 4
> Connection.TRANSACTION_SERIALIZABLE = 8
> ```
> JDBC에서는 `conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);`처럼 바꾼다.

> 💡 **참고: MySQL과 Repeatable Read**
> MySQL(InnoDB)의 기본 격리 수준은 **REPEATABLE READ**이다(Oracle은 READ COMMITTED). InnoDB는 락 대신 **스냅샷(MVCC)** 으로 일반 SELECT를 처리한다. 다른 트랜잭션이 행을 UPDATE하는 것 자체는 막지 않지만 내 트랜잭션은 처음 읽은 스냅샷을 계속 본다. 그래서 일반 SELECT에서는 표준 표와 달리 팬텀 행도 대부분 보이지 않는다. 표는 SQL 표준의 정의이고, 실제 동작은 DBMS마다 조금씩 다르다.

---

## 4. JDBC로 트랜잭션 관리: auto-commit ★

### setAutoCommit

`java.sql.Connection` 인터페이스의 `setAutoCommit(boolean)` 메서드로 정한다.

- 연결이 **자동 커밋 모드**(`true`)이면 그 연결의 **모든 SQL 문이 각각 개별 트랜잭션으로 실행되고 바로 커밋**된다.
- **새 연결은 기본적으로 자동 커밋 모드**이다.
- 따라서 여러 SQL 실행을 하나의 트랜잭션으로 묶으려면 **자동 커밋 모드를 해제**(`false`)하고, 직접 `commit()` · `rollback()`을 불러야 한다.

📝 수업 중: 아무런 설정을 하지 않더라도 JDBC는 자동으로 오토커밋을 한다. 지금까지의 JDBC 코드에 커밋 코드가 없었던 것도 오토커밋이 기본값이기 때문이다. 트랜잭션을 제어하려면 때로는 롤백도 해야 하므로 오토커밋을 `false`로 바꾼다. (다음 시간에 이어서 다룬다.)

| 메서드 | 동작 |
|---|---|
| `conn.setAutoCommit(false)` | 자동 커밋 해제. 이후 SQL은 `commit()`/`rollback()` 전까지 하나의 트랜잭션 |
| `conn.commit()` | 지금까지의 변경을 확정 |
| `conn.rollback()` | 지금까지의 변경을 취소 |
| `conn.setAutoCommit(true)` | 자동 커밋으로 되돌림 (진행 중인 트랜잭션이 있으면 커밋된다) |

### 관례적인 코드

JDBC는 기본적으로 `setAutoCommit(true)`이므로, commit과 rollback을 직접 하려면 다음과 같은 코딩 스타일을 관례적으로 쓴다.

```java
Connection conn = null;
PreparedStatement pstmt = null;
try {
    conn = dataSource.getConnection();
    conn.setAutoCommit(false);          // ① 자동 커밋 해제 → 트랜잭션 시작

    // (Insert, Update, Delete) ...
    // (Insert, Update, Delete) ...

    conn.commit();                      // ② 모두 성공하면 커밋
} catch (SQLException e) {
    e.printStackTrace();
    if (conn != null) {
        try {
            conn.rollback();            // ③ 오류가 나면 롤백
        } catch (SQLException sqle) { }
    }
} finally {
    try {
        if (conn != null) conn.setAutoCommit(true);   // ④ 원래대로
        if (pstmt != null) pstmt.close();
        if (conn != null) conn.close();
    } catch (SQLException sqe) { }
}
```

- ④에서 `setAutoCommit(true)`로 되돌리는 이유: 커넥션 풀을 쓰면 `close()`한 커넥션이 **풀에 반납되어 다른 DAO가 다시 쓴다.** `false`인 채로 반납되면 다음 사용자가 커밋을 하지 않아 변경이 반영되지 않는 문제가 생길 수 있다.

> 💡 **참고:** Commons DBCP2는 기본 설정으로 커넥션을 반납받을 때 커밋 · 롤백되지 않은 작업을 롤백하고 auto-commit을 `true`로 되돌린다(`rollbackOnReturn`, `autoCommitOnReturn`). 그래도 풀의 설정에 기대지 않고 직접 되돌리는 것이 안전하다.

---

## 5. 지금 코드 구조에서 트랜잭션이 제대로 될까?

게시판에 "글을 쓰면 작성자의 활동 점수를 10점 올린다"는 기능을 넣어 보자. 글 저장과 점수 증가는 **하나의 트랜잭션**이어야 한다(글은 저장됐는데 점수는 안 오르면 안 된다).

```java
public class BoardDAO {
    private final DataSource dataSource;
    // 생성자 생략

    public void insert(BoardDTO board) throws SQLException {
        String sql = "INSERT INTO board(title, content, writer) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, board.getTitle());
            pstmt.setString(2, board.getContent());
            pstmt.setString(3, board.getWriter());
            pstmt.executeUpdate();
        }
    }
}

public class MemberDAO {
    private final DataSource dataSource;
    // 생성자 생략

    public void increasePoint(String memberId) throws SQLException {
        String sql = "UPDATE member SET point = point + 10 WHERE member_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            pstmt.executeUpdate();
        }
    }
}

// 서비스 계층
public void write(BoardDTO board) throws SQLException {
    boardDAO.insert(board);                       // Connection A: 게시글 저장
    memberDAO.increasePoint(board.getWriter());   // Connection B: 작성자 활동 점수 가산
}
```

**제대로 되지 않는다.** 각 DAO가 `dataSource.getConnection()`으로 **서로 다른 커넥션**(A, B)을 빌리고, auto-commit이므로 각 SQL이 따로 커밋된다. `increasePoint`에서 오류가 나도 `insert`는 이미 커밋되었으므로 되돌릴 수 없다. 트랜잭션은 **커넥션 단위**이기 때문이다.

> ⚠ **주의:** 슬라이드의 `BoardDAO.insert`는 열 이름을 `content`, getter를 `getContent()`로 썼다. 1\~2주차의 `board` 테이블과 `BoardDTO`는 **`contents`** 이므로 실제로는 `contents`, `getContents()`이다.

### 트랜잭션을 관리하려면 (복잡해짐)

서비스 계층이 `DataSource`를 직접 받아 **커넥션 하나를 열고**, 그 커넥션을 DAO들에 넘겨준다.

```java
public class BoardService {
    private final DataSource dataSource;
    private final BoardDAO boardDAO;
    private final MemberDAO memberDAO;

    public BoardService(DataSource dataSource, BoardDAO boardDAO, MemberDAO memberDAO) {
        this.dataSource = dataSource;
        this.boardDAO = boardDAO;
        this.memberDAO = memberDAO;
    }

    public void write(BoardDTO board) {
        try (Connection conn = dataSource.getConnection()) {
            try {
                conn.setAutoCommit(false);                          // 트랜잭션 시작
                boardDAO.insert(conn, board);                       // 같은 커넥션
                memberDAO.increasePoint(conn, board.getWriter());   // 같은 커넥션
                conn.commit();                                      // 둘 다 성공하면 커밋
            } catch (Exception e) {
                conn.rollback();                                    // 하나라도 실패하면 둘 다 취소
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
```

DAO는 더 이상 커넥션을 직접 얻지 않고 **인자로 받은 커넥션**을 쓴다.

```java
public void insert(Connection conn, BoardDTO board) throws SQLException {
    String sql = "INSERT INTO board(title, contents, writer) VALUES (?, ?, ?)";
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {   // conn은 닫지 않는다
        pstmt.setString(1, board.getTitle());
        pstmt.setString(2, board.getContents());
        pstmt.setString(3, board.getWriter());
        pstmt.executeUpdate();                                     // commit · rollback도 하지 않는다
    }
}
```

```mermaid
sequenceDiagram
    participant S as BoardService
    participant P as DataSource (풀)
    participant BD as BoardDAO
    participant MD as MemberDAO
    S->>P: getConnection() → conn
    S->>S: conn.setAutoCommit(false)
    S->>BD: insert(conn, board)
    S->>MD: increasePoint(conn, writer)
    alt 둘 다 성공
        S->>S: conn.commit()
    else 예외 발생
        S->>S: conn.rollback()
    end
    S->>P: conn.close() → 풀에 반납
```

📝 수업 중:
- `BoardService`에 `MemberDAO`와 `BoardDAO`가 함께 필요하면, 서비스 계층에서 데이터소스를 직접 받아서 쓴다. 트랜잭션 관리를 위해 오토커밋을 `false`로 한다.
- DAO 메서드 내부(예: insert)에서는 커밋이나 롤백이 일어나면 안 된다. 트랜잭션의 시작과 끝은 서비스가 정한다.
- `selectAll`이나 단건 insert처럼 SQL 하나로 끝나는 작업은 지금처럼 DAO가 직접 커넥션을 가져와서 자기가 DB 작업을 해도 된다. 커넥션이 오토커밋이므로 여기서는 커밋하지 않는다.
- 여러 DAO로 DB에 접근할 때는 try에서 `MemberDAO`, `BoardDAO`를 실행하고 커밋, catch에서 롤백한다.

**문제점**

- DAO는 더 이상 커넥션을 직접 얻지 않는다. 메서드마다 `Connection` 인자가 붙는다.
- 서비스에 트랜잭션 코드(`setAutoCommit`, `commit`, `rollback`)가 섞여 **코드 구조가 복잡해진다.**
- 그래서 **트랜잭션 관리를 담당하는 객체**가 필요하다(→ 4주차 트랜잭션 관리, 스프링의 `@Transactional`).

> 💡 **참고:** 바깥 `try (Connection conn = ...)`는 커넥션을 반드시 닫기(반납) 위한 것이고, 안쪽 `try`는 롤백을 위한 것이다. `conn.rollback()`도 `SQLException`을 던질 수 있는데, 그 예외는 바깥 `catch (SQLException e)`가 받는다.

---

## 6. SQL 오류와 경고 관리

### SQLException

DB마다 SQL뿐 아니라 **에러의 종류와 원인도 제각각**이다. JDBC는 데이터 처리 중에 발생하는 다양한 예외를 그냥 **`SQLException` 하나에 모두 담는다.** `SQLException`은 자바 `Exception`의 하위 클래스이다(즉 **checked 예외**).

```mermaid
classDiagram
    Exception <|-- SQLException
    SQLException <|-- SQLWarning
    SQLException <|-- BatchUpdateException
    SQLWarning <|-- DataTruncation
    class SQLException {
        getMessage()
        getSQLState()
        getErrorCode()
        getNextException()
    }
    class SQLWarning {
        getNextWarning()
    }
    class BatchUpdateException {
        getUpdateCounts()
    }
    class DataTruncation {
        getTransferSize()
    }
```

JDK에서 확인한 상속 관계는 다음과 같다.

```text
SQLException super = java.lang.Exception
SQLWarning super = java.sql.SQLException
BatchUpdateException super = java.sql.SQLException
DataTruncation super = java.sql.SQLWarning
```

| `SQLException` 메서드 | 반환 | 뜻 |
|---|---|---|
| `getMessage()` | `String` | 예외 메시지 |
| `getSQLState()` | `String` | SQLState (표준화된 5글자 상태 코드) |
| `getErrorCode()` | `int` | **제조사별**(vendor-specific) 에러 코드. DB마다 다 제각각이다. |
| `getNextException()` | `SQLException` | 다음 예외 (예외가 사슬처럼 여러 개 이어질 수 있다) |

| `SQLWarning` 메서드 | 반환 | 뜻 |
|---|---|---|
| `getMessage()` | `String` | 경고 메시지 |
| `getSQLState()` | `String` | SQLState |
| `getErrorCode()` | `int` | 제조사별 경고 코드 |
| `getNextWarning()` | `SQLWarning` | 다음 경고 |

- `SQLWarning`은 예외로 던져지지 않는다. 실행은 계속되고, `conn.getWarnings()`, `stmt.getWarnings()`, `rs.getWarnings()`로 꺼내 본다.
- `DataTruncation`: 데이터가 잘렸을 때(예: 열 크기보다 긴 문자열), `BatchUpdateException`: 여러 SQL을 묶어 실행(`executeBatch`)하다 실패했을 때의 예외이다. 슬라이드 계층도의 `getUpdateCount()`는 정확히는 `getUpdateCounts()`(배열 반환)이고, `getMessages()`는 `getMessage()`이다.

예외 정보를 모두 출력하는 예시는 다음과 같다.

```java
} catch (SQLException se) {
    do {
        System.out.println("SQL STATE: " + se.getSQLState());
        System.out.println("ERROR CODE: " + se.getErrorCode());
        System.out.println("MESSAGE: " + se.getMessage());
        System.out.println();
        se = se.getNextException();
    } while (se != null);
}
```

이 코드로 실제 MySQL에 접속해 본 결과는 다음과 같다(💡 직접 실행).

**실행 결과** (비밀번호가 틀린 경우)

```text
SQL STATE: 28000
ERROR CODE: 1045
MESSAGE: Access denied for user 'root'@'localhost' (using password: YES)
```

**실행 결과** (MySQL이 없는 포트로 접속한 경우)

```text
SQL STATE: 08S01
ERROR CODE: 0
MESSAGE: Communications link failure

The last packet sent successfully to the server was 0 milliseconds ago. The driver has not received any packets from the server.
```

- SQLState의 앞 2글자는 종류(클래스)이다. `28`은 인증 실패, `08`은 연결 오류, `42`는 문법 오류 · 접근 위반, `23`은 제약 조건 위반(예: PK 중복)이다.
- `1045`는 MySQL 고유의 에러 코드(`ER_ACCESS_DENIED_ERROR`)이다. 같은 오류라도 Oracle에서는 다른 번호가 나온다.

📝 수업 중: `catch (SQLException e)`에서는 `e.get~()`으로 정보를 다 찍어 놓아야 한다.

### SQLException의 특징: 대부분 복구할 수 없다

`SQLException`은 매우 모호한 예외이다. 대부분 **복구가 불가능**해서 예외를 잡아도 해 줄 수 있는 것이 없다.

- 예: SQL 문법 오류, 제약 조건 위반, DB 서버 다운, 네트워크 불안정, 계정 오류
- 복구할 방법이 없으므로 **개발자에게 빠르게 알리는 것**(로그, 메일 등)이 최선이다.

```java
try {
    // 비즈니스 로직
} catch (SQLException e) {
    if (e.getErrorCode() 등으로 처리할 수 있는 경우) {
        // 처리 코드
    } else {
        // 로깅, 에러 내용 메일 전송 등
        throw new RuntimeException(e);   // unchecked 예외로 바꿔 던진다
    }
}
```

`RuntimeException`은 `try ~ catch`나 `throws`를 강제하지 않는다(unchecked 예외). 그래서 **상위 계층은 예외 처리를 강제받지 않는다.**

📝 수업 중:
- SQL을 잘못 짰거나, 네트워크가 불안정해서 DB에 접속할 수 없거나, 계정이 잘못된 경우 → 프로그램 안에서는 해결할 수 없다. SQL 예외가 발생하면 개발자에게 빨리 알리는 것이 목적이다.
- `RuntimeException`이 왜 `try ~ catch`나 `throws`를 강제하지 않는 것이 좋은가? A → B → C → D 순서로 호출할 때 D에서 난 SQL 예외는 A, B, C 어디서도 어차피 처리할 수 없다. 그런데 checked 예외이면 A, B, C 모두에 `throws SQLException`을 붙여야 한다. 처리하지 못할 것을 강요하지 않기 위해 상위 계층에 예외 처리를 강제하지 않는다.
- 앞으로는 (catch에서 처리하는 방식이 아니라) 2번 방식, 즉 **unchecked 예외로 바꿔 던지는 방식**으로 코드를 구성하겠다.

### Checked 예외와 Unchecked 예외

→ 자바프로그래밍 [11-2 checked · unchecked · 사용자 정의 예외](../../../computer-engineering/java-programming/week11-exceptions/1-lecture/11-2-checked-unchecked-custom-exceptions.md)

| 구분 | Checked Exception | Unchecked Exception |
|---|---|---|
| 정의 | `Exception`의 하위 클래스 중 `RuntimeException`의 하위가 **아닌** 것 | `RuntimeException`의 하위 클래스 |
| 처리 여부 | **반드시** 처리해야 한다(`try/catch` 또는 `throws`) | 명시적인 처리를 강제하지 않는다 |
| 확인 시점 | 컴파일 단계 | 실행 단계 |
| 예외 발생 시 트랜잭션 처리 (스프링 기본값) | roll-back 하지 않음 | roll-back 함 |
| 대표 예외 | `IOException`, `FileNotFoundException`(없는 파일 이름), `ClassNotFoundException`(클래스 이름 오타), **`SQLException`** | `NullPointerException`(null 참조), `ArrayIndexOutOfBoundsException`(배열 범위 초과), `IllegalArgumentException`, `IndexOutOfBoundsException` |

- 언체크 예외(`RuntimeException`)는 대부분 개발자의 실수로 생기는 것들이다.

슬라이드는 API 문서의 상속 계층으로 checked와 unchecked를 구분해 보인다. 중간에 `RuntimeException`이 있으면 unchecked이다.

```text
[unchecked]                       [checked]                    [checked]
java.lang.Object                  java.lang.Object             java.lang.Object
 └ java.lang.Throwable             └ java.lang.Throwable        └ java.lang.Throwable
    └ java.lang.Exception             └ java.lang.Exception        └ java.lang.Exception
       └ java.lang.RuntimeException      └ java.io.IOException        └ java.sql.SQLException
          └ java.lang.ArithmeticException
```

📝 수업 중: 체크 예외는 반드시 에러 처리를 해야 한다(`IOException` 등). 언체크 예외는 0으로 나누려고 할 때 등이다. SQL 예외는 딱히 처리할 방법이 없기 때문에 상위 계층에 강제할 이유가 없어서, 간단하게 끝내기 위해 언체크 예외로 바꾼다.

> ⚠ **주의: "트랜잭션 처리" 행은 스프링의 기본 동작이다**
> 표의 "checked → 롤백하지 않음, unchecked → 롤백함"은 자바나 JDBC의 규칙이 아니라 **스프링 `@Transactional`의 기본 설정**이다. 순수 JDBC에서는 예외의 종류와 관계없이 우리가 `rollback()`을 부를 때만 롤백된다(5절 코드). 스프링에서도 `@Transactional(rollbackFor = Exception.class)`처럼 바꿀 수 있다.
>
> 📝 수업 중: 스프링의 기본 기능이 저렇게 정의되어 있다는 것이다. 롤백할지는 (개발자) 마음이다.

> ⚠ **주의: 슬라이드 표의 오타**
> - "Exeption" → `Exception`, "IndexOutOfBoundException" → **`IndexOutOfBoundsException`**(Bounds).
> - 표의 "SystemException"은 표준 자바(`java.lang`)의 예외가 아니다. 대신 `ArithmeticException`(0으로 나누기), `NumberFormatException` 같은 예가 맞다.

---

## 종합 연습문제

### 문제 1. ACID와 격리 수준

> ① 다음 설명에 해당하는 ACID 성질은?
> (가) 계좌 이체 중 출금만 되고 입금은 실패하면 출금도 취소한다.
> (나) 커밋된 결과는 정전이 나도 로그로 복구된다.
> (다) 여러 트랜잭션을 동시에 실행한 결과가 순서대로 실행한 결과와 같다.
> (라) 잔액은 음수가 될 수 없다는 규칙이 트랜잭션 전후에 유지된다.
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

**② 격리 수준 표**: 위로 갈수록 O가 많은 **계단 모양**이다. 수준이 하나 올라갈 때마다 왼쪽부터 문제를 하나씩 막는다.

| 현상 | 뜻 | 막는 가장 낮은 격리 수준 |
|---|---|---|
| Dirty Read | **커밋되지 않은** 값을 읽음 (롤백되면 존재한 적 없는 값) | Read Committed |
| Non-Repeatable Read | 같은 행을 두 번 읽었는데 그 사이 다른 트랜잭션이 **수정 · 커밋**해 값이 다름 | Repeatable Read |
| Phantom Read | 같은 조건으로 두 번 조회했는데 그 사이 **추가된 행**이 나타남 | Serializable |

- 격리 수준을 높일수록 무결성은 좋아지지만 성능은 떨어진다(반비례).

**③** 밥이 읽은 'ACID'는 앨리스가 롤백해 존재한 적 없는 값이 되었다. 커밋되지 않은 값을 읽은 **Dirty Read**이며, 커밋된 값만 읽게 하는 **Read Committed**부터 막을 수 있다.

</details>

### 문제 2. JDBC 트랜잭션 코드 빈칸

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
| ① | `setAutoCommit(false)` | SQL 실행 **전** | 새 연결은 auto-commit 모드(`true`)라 SQL마다 바로 커밋된다. 꺼야 두 SQL이 하나의 트랜잭션이 된다. |
| ② | `commit()` | try의 **마지막** | 두 SQL이 모두 성공했을 때만 여기까지 온다 → 확정 |
| ③ | `rollback()` | catch | 하나라도 실패하면 이미 실행한 것까지 취소한다(원자성) |
| ④ | `setAutoCommit(true)` | finally | 풀의 커넥션은 반납 후 다른 코드가 다시 쓴다. `false`인 채로 반납되면 다음 사용자의 변경이 커밋되지 않을 수 있으므로 원래대로 돌린다. |
| ⑤ | `close()` | finally 마지막 | 풀에 반납한다. 성공 · 실패와 상관없이 반드시 실행되도록 `finally`에 둔다. |

- ★ 트랜잭션은 **커넥션 단위**이므로 `withdraw`와 `deposit`에 **같은 `conn`** 을 넘겨야 한다. 커넥션을 받은 DAO는 커넥션을 닫지 않고 `PreparedStatement`만 닫는다.

</details>

### 문제 3. O / X 함정 확인

> 1. JDBC에서 새로 얻은 `Connection`의 기본 `autoCommit` 설정은 `false`이다.
> 2. 트랜잭션은 DAO 단위로 관리된다.
> 3. `SQLException`은 대부분 복구할 수 없으므로 정보를 남기고 `RuntimeException`으로 감싸 던진다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 | 3 |
|:-:|:-:|:-:|
| **X** | **X** | **O** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | JDBC 새 연결은 기본적으로 **`autoCommit = true`** 이다(MyBatis `openSession()`의 기본값 `false`와 헷갈리지 말 것). | JDBC `Connection`의 기본값은 **`autoCommit = true`** 이다. |
| 2 | X | `commit()` · `rollback()`이 `Connection`의 메소드이므로 같은 커넥션에서 실행한 SQL끼리 묶인다. | 트랜잭션은 **커넥션 단위**로 관리된다. 여러 DAO를 묶으려면 Service가 같은 커넥션을 넘긴다. |
| 3 | O | `SQLException`은 checked 예외라 그대로 두면 Service · View까지 `throws`가 퍼진다. 로그를 남기고 언체크 예외(`RuntimeException`)로 감싸 던진다. | |

</details>

---

[🏠 3주차 학습 가이드](README.md) · [◀ 3-1. 커넥션 풀](3-1-connection-pool.md) · 다음 주차: [4주차 트랜잭션 관리와 DB 설계 기초 ▶](../week04-db-design/README.md)
