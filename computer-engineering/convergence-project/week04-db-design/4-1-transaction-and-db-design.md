# 4-1. 트랜잭션 관리와 DB 설계 기초

[🏠 4주차 학습 가이드](README.md) · 다음 주차: [5주차 SQL 매퍼 MyBatis ▶](../week05-mybatis/README.md)

---

## 1. 복습: JDBC 트랜잭션과 ACID

트랜잭션은 **하나의 비즈니스 로직을 이루는 SQL 묶음**이다. 묶음 안의 SQL은 모두 성공하거나 모두 취소되어야 한다. 개념(ACID, 격리 수준)은 [3주차](../week03-dbcp-transaction/README.md)에서 배웠다. 여기서는 프로젝트에 필요한 만큼만 다시 정리한다.

| 성질 | 뜻 | 한 줄 설명 |
|---|---|---|
| **A**tomicity | 원자성 | 전부 성공하거나 전부 실패한다(all or nothing). |
| **C**onsistency | 일관성 | 트랜잭션 전후로 제약 조건(잔액 ≥ 0, PK는 NOT NULL·UNIQUE 등)을 지킨다. |
| **I**solation | 격리성 | 동시에 실행해도 차례로 실행한 것과 같은 결과가 나온다. |
| **D**urability | 지속성 | 커밋한 결과는 장애가 나도 남는다(디스크 로그로 복구). |

| 격리 수준 | Dirty Read | Non-Repeatable Read | Phantom Read |
|---|---|---|---|
| Read Uncommitted | O | O | O |
| Read Committed | X | O | O |
| Repeatable Read (MySQL InnoDB 기본값) | X | X | O |
| Serializable | X | X | X |

- 격리 수준이 높을수록 정합성은 좋아지고 성능은 떨어진다.

### JDBC에서 트랜잭션을 묶는 관례

JDBC는 기본적으로 `autoCommit`이 `true`이다. 이 상태에서는 SQL 문 하나하나가 각각의 트랜잭션으로 실행되고 바로 커밋된다. 여러 SQL을 하나로 묶으려면 자동 커밋을 끄고 직접 `commit` / `rollback` 한다.

```java
try {
    conn.setAutoCommit(false);   // 자동 커밋 해제 → 여기부터 트랜잭션
    // INSERT, UPDATE, DELETE ...
    // INSERT, UPDATE, DELETE ...
    conn.commit();               // 모두 성공하면 커밋
} catch (SQLException e) {
    e.printStackTrace();
    if (conn != null) {
        try { conn.rollback(); } // 하나라도 실패하면 롤백
        catch (SQLException sqle) { }
    }
} finally {
    try {
        conn.setAutoCommit(true); // 원래 상태로 되돌림
        if (pstmt != null) pstmt.close();
        if (conn != null) conn.close();
    } catch (SQLException sqe) { }
}
```

★ 트랜잭션은 **커넥션 단위**로 관리된다. `commit()`과 `rollback()`은 `Connection`의 메소드이므로, 같은 트랜잭션에 넣을 SQL은 반드시 **같은 커넥션**으로 실행해야 한다.

---

## 2. 문제: DAO마다 커넥션을 따로 얻으면

게시글을 쓰면 작성자의 활동 점수를 10점 올리는 기능을 생각해 보자. 3주차 구조([3-1 DAO에서 DataSource 사용](../week03-dbcp-transaction/3-1-connection-pool.md#7-dao에서-datasource-사용))에서는 DAO가 `DataSource`에서 커넥션을 직접 얻는다.

```java
public class BoardDAO {
    private final DataSource dataSource;

    public BoardDAO(DataSource dataSource) { this.dataSource = dataSource; }

    public void insert(BoardDTO board) throws SQLException {
        String sql = "INSERT INTO board(title, content, writer) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getConnection();        // ← 커넥션 A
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

    public MemberDAO(DataSource dataSource) { this.dataSource = dataSource; }

    public void increasePoint(String memberId) throws SQLException {
        String sql = "UPDATE member SET point = point + 10 WHERE member_id = ?";
        try (Connection conn = dataSource.getConnection();        // ← 커넥션 B
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, memberId);
            pstmt.executeUpdate();
        }
    }
}

// 서비스 계층
public void write(BoardDTO board) throws SQLException {
    boardDAO.insert(board);                       // 커넥션 A: 게시글 저장
    memberDAO.increasePoint(board.getWriter());   // 커넥션 B: 활동 점수 가산
}
```

```mermaid
sequenceDiagram
    participant S as BoardService.write()
    participant B as BoardDAO
    participant M as MemberDAO
    participant DB as MySQL
    S->>B: insert(board)
    B->>DB: 커넥션 A로 INSERT (autoCommit → 즉시 커밋)
    S->>M: increasePoint(writer)
    M->>DB: 커넥션 B로 UPDATE
    DB--xM: 실패!
    Note over DB: 게시글은 이미 커밋됨<br/>점수만 안 올라감 → 원자성 깨짐
```

- 두 DAO가 **서로 다른 커넥션**을 쓰므로 두 작업이 하나의 트랜잭션이 될 수 없다. 두 번째 작업이 실패해도 첫 번째 작업은 이미 커밋되어 되돌릴 수 없다.
- 📝 수업에서는 "서비스 계층에 데이터소스를 두고, 여기서 커넥션을 공유하는 방법을 써라"라고 했다.

---

## 3. 해결: 서비스 계층이 커넥션을 얻어 DAO에 넘긴다

### 본 수업의 트랜잭션 관리 규칙 ★

| 상황 | 커넥션을 얻는 곳 | commit / rollback |
|---|---|---|
| 단순 CRUD (SQL 하나) | **DAO**가 `DataSource`에서 직접 얻는다. | autoCommit에 맡긴다. |
| 여러 DAO 작업을 하나의 트랜잭션으로 묶어야 할 때 | **Service**가 직접 얻어 **같은 커넥션을 DAO들에 전달**한다. | **Service**에서 한다. |

```mermaid
flowchart LR
    DS[(DataSource<br/>커넥션 풀)] -->|getConnection| SV["BoardService.write()<br/>setAutoCommit(false)"]
    SV -->|conn 전달| BD["BoardDAO.insert(conn, board)"]
    SV -->|같은 conn 전달| MD["MemberDAO.increasePoint(conn, writer)"]
    BD --> SV
    MD --> SV
    SV -->|모두 성공| C[commit]
    SV -->|예외| R[rollback]
```

### 1단계: DAO에 커넥션을 받는 메소드 추가

```java
public int insert(Connection conn, BoardDTO board) {
    String sql = """
        INSERT INTO board(title, writer, contents)
        VALUES (?, ?, ?)
        """;
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {   // conn은 닫지 않는다
        pstmt.setString(1, board.getTitle());
        pstmt.setString(2, board.getWriter());
        pstmt.setString(3, board.getContents());
        return pstmt.executeUpdate();
    } catch (SQLException e) {
        throw new RuntimeException(e);
    }
}
```

- try-with-resources에는 `PreparedStatement`만 넣는다. 커넥션은 **빌려 받은 것**이므로 DAO가 닫으면 안 된다. 닫는 것은 커넥션을 얻은 Service가 한다.
- 📝 질문: "`findAll()`에는 커넥션 매개변수가 없는데 `insert(Connection conn, BoardDTO board)`에는 왜 있는가?" → 트랜잭션에 참여하려면 Service가 얻은 커넥션을 **받아 와야** 하기 때문이다. 조회만 하는 `findAll()`은 단순 CRUD이므로 DAO가 직접 커넥션을 얻는다.

### 2단계: Service가 DataSource를 갖도록 수정

```java
// 변경 전
public class BoardService {
    private final BoardDAO boardDAO;
    public BoardService(BoardDAO boardDAO) { this.boardDAO = boardDAO; }
}

// 변경 후
public class BoardService {
    private final BoardDAO boardDAO;
    private final DataSource dataSource;

    public BoardService(BoardDAO boardDAO, DataSource dataSource) {
        this.boardDAO = boardDAO;
        this.dataSource = dataSource;
    }
}
```

- 📝 서비스 계층에서 여러 DAO에 접근하려면 커넥션을 만들 수 있어야 하므로 `DataSource`까지 같이 전달한다.

### 3단계: write 메소드 (MemberDAO가 있다고 가정한 완성형)

슬라이드 4("현재 코드 구조에서 트랜잭션을 관리하려면?")와 슬라이드 10이 보여 주는 완성형이다. Service는 `DataSource`와 두 DAO를 모두 필드로 갖는다.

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
    // write()는 아래와 같다.
}
```

```java
public void write(BoardDTO board) {
    try (Connection conn = dataSource.getConnection()) {
        try {
            conn.setAutoCommit(false);
            boardDAO.insert(conn, board);                         // 게시글 등록
            memberDAO.increasePoint(conn, board.getWriter());     // 작성자 포인트 증가
            conn.commit();
        } catch (Exception e) {
            conn.rollback();                                      // 둘 중 하나라도 실패하면 둘 다 취소
            throw new RuntimeException(e);
        }
    } catch (SQLException e) {
        throw new RuntimeException(e);
    }
}
```

- 바깥 `try`는 커넥션을 얻고 닫는 일(그리고 `rollback()` 자체의 `SQLException`)을, 안쪽 `try`는 트랜잭션의 성공·실패를 처리한다.
- 안쪽은 `catch (Exception e)`이다. DAO가 `SQLException`을 `RuntimeException`으로 바꿔 던지므로 `SQLException`만 잡으면 놓친다.

⚠ **주의:** 슬라이드 9·11의 `write()`(MemberDAO가 없는 버전)에는 `rollback()`이 없고 `catch (SQLException e)`만 있다. `boardDAO.insert()`가 던지는 것은 `RuntimeException`이므로 이 catch에 걸리지도 않는다. 수업에서 쓰는 Commons DBCP2는 기본 설정(`rollbackOnReturn=true`, `autoCommitOnReturn=true`)으로 커넥션을 반납할 때 롤백하고 autoCommit을 되돌리므로 실제로 반쯤 저장된 데이터가 남지는 않는다. 그래도 풀 설정에 기대지 말고 슬라이드 10처럼 **명시적으로 rollback** 하는 형태를 쓴다.

### 4단계: Main 수정과 테스트

```java
public static void main(String[] args) {
    DataSource dataSource = PooledDataSource.getDataSource();
    BoardDAO boardDAO = new BoardDAO(dataSource);
    BoardService boardService = new BoardService(boardDAO, dataSource);   // dataSource 추가

    //List<BoardDTO> all = boardService.findAll();   // 조회 테스트는 주석 처리
    //boardView.printAll(all);

    BoardDTO board = new BoardDTO();
    board.setTitle("트랜잭션 테스트");
    board.setWriter("kim");
    board.setContents("게시글 등록 테스트입니다.");
    boardService.write(board);
    System.out.println("게시글 등록 완료");
}
```

- 변경 전 Main은 `new BoardService(boardDAO)`였다(슬라이드 12). 슬라이드 13("Insert 테스트")은 위처럼 조회 테스트를 주석 처리하고 `write()`를 호출해 "게시글 등록 완료"가 출력되는지 본다.
- ⚠ **주의:** 슬라이드 12("Main 수정")의 부제가 "BoardService에 write 메소드 추가"로 되어 있는데, 앞 슬라이드에서 복사된 오타이다(수업 중에도 오타라고 했다). 슬라이드 13의 부제는 "Insert 테스트"이다.
- ⚠ **주의:** 슬라이드 3의 SQL은 `content` 컬럼, 슬라이드 6부터는 `contents` 컬럼을 쓴다. 실습 테이블의 컬럼 이름은 `contents`이다. 5주차 MyBatis 예제에서도 이 차이 때문에 매핑 오류가 난다([5-1](../week05-mybatis/5-1-mybatis.md#4-resulttype과-resultmap)).

### 왜 RuntimeException으로 바꿔 던지는가

- `SQLException`은 **코드 수준에서 해결할 수 없는** 예외(DB 서버 장애, 제약 조건 위반 등)이다. DAO에서 잡아도 할 수 있는 일이 없다.
- 체크 예외(checked exception)로 두면 Service, Controller, Main까지 모든 메소드에 `throws SQLException`을 붙여야 한다. 언체크 예외(`RuntimeException`)로 감싸 던지면 상위 계층이 DB 기술에 묶이지 않는다.
- Service는 이 예외를 잡아 `rollback()` 한 뒤 다시 던진다.

---

## 4. 계층 구조 다시 보기 (MVC와 컨트롤러) 📝

여기까지가 프로젝트를 하는 데 필요한 기본 지식이다. 수업에서 정리한 각 계층의 역할은 다음과 같다.

| 계층 | 역할 |
|---|---|
| DTO | 테이블 컬럼을 담는 객체 |
| DAO | 실제 DB에 접근한다. 예전 실습에서는 여기서 커넥션과 트랜잭션을 관리했다. |
| Service | `DataSource`를 들고 있고, 하나의 비즈니스 로직을 위해 여러 DAO 작업을 묶어 트랜잭션을 관리한다(`setAutoCommit(false)`). |
| Model (MVC의 M) | 데이터와 관련된 것. DAO, DTO |
| View (V) | 화면 출력. 실습에서 `BoardView boardView = new BoardView();`로 만들어 봤다. |
| Controller (C) | 요청을 받아 알맞은 Service로 보낸다. 아직 자세히 설명하지 않았다. |

### 컨트롤러 미리 보기: 소켓 프로그래밍의 명령 분기

후반부 소켓 프로그래밍에서는 클라이언트가 보낸 패킷을 열어 **명령(command)** 을 꺼낸다. 명령은 "어떤 요청인지"와 "그 요청에 필요한 데이터"로 이루어지며, 팀이 직접 설계해야 하는 패킷이다.

```java
// 패킷에서 꺼낸 명령 예: "board/write", "member/new", "member/remove"
if (command.startsWith("board/")) {
    boardController.handle(command, data);    // board 관련 요청을 처리하는 컨트롤러
} else if (command.startsWith("member/")) {
    memberController.handle(command, data);
}
```

- 비즈니스 로직의 명령은 매우 많다. 모든 명령을 `main`에서 처리하면 매우 복잡해진다.
- 그래서 `main`에서는 접두사(prefix)로 **1차 분기**만 하고, 각 컨트롤러가 `board/...`를 다시 세부 분기해 처리한다.

```mermaid
flowchart LR
    P[수신 패킷] --> MAIN{"main: 접두사 분기"}
    MAIN -->|board/*| BC[BoardController] --> BS[BoardService] --> BDAO[BoardDAO]
    MAIN -->|member/*| MC[MemberController] --> MS[MemberService] --> MDAO[MemberDAO]
```

💡 **참고:** 수업 중 자바의 `record`도 언급되었다. 생성 후 값이 바뀌지 않는 객체(예: 요청·응답 DTO)는 `record`로 선언하면 게터·세터·생성자를 일일이 쓰는 번거로움이 줄어든다. 단, `record`는 세터가 없으므로 세터로 값을 채우는 MyBatis resultMap 방식과는 맞지 않는다([5-1의 @ConstructorArgs](../week05-mybatis/5-1-mybatis.md#7-mapper-인터페이스와-어노테이션) 참고).

---

## 5. DB 설계 기본 요소

### 5.1 설계 순서

슬라이드 21은 "테이블은 데이터 자체를 저장하는 것이고 관계는 시스템 요구사항에 의해 결정된다. 처음에는 하나의 테이블에 하나의 주제만 담는 것에 집중하고 관계 설정은 그 다음이다"라고 한다. 이를 순서로 정리하면 다음과 같다.

```mermaid
flowchart LR
    A["① 요구사항 분석<br/>명사 → 주제(엔티티)"] --> B["② 테이블 정의<br/>테이블 하나 = 주제 하나<br/>인조키 PK"]
    B --> C["③ 관계 설정 (ERD)<br/>1:1 / 1:N / N:M<br/>FK, 중간 테이블"]
    C --> D["④ 점검(정규화)<br/>이상적인 테이블 조건"]
    D -.->|요구사항 변경| A
```

### 5.2 이상적인 테이블의 요소 ★

| 조건 | 설명 | 어기면 |
|---|---|---|
| **단일 주제**를 나타낸다 | 개체(회원, 상품)나 사건(주문, 후원) 하나만 담는다. | 한 테이블에 회원 정보와 주문 정보가 섞인다. |
| **기본 키**를 가진다 | 모든 행을 식별할 수 있어야 한다. | 같은 행을 구분할 수 없다. |
| 다중 부분 · 다중값 필드가 없다 | 주소를 한 칸에 "시 구 동" 통째로, 전화번호를 "010-…, 010-…"처럼 여러 값으로 넣지 않는다. | 검색 · 수정이 어렵다. |
| **계산된 필드**가 없다 | 총액 = 단가 × 수량처럼 다른 컬럼으로 계산할 수 있는 값은 저장하지 않는다. | 원본만 바뀌고 계산값은 안 바뀌는 불일치가 생긴다. |
| 불필요한 이중 필드가 없다 | 같은 의미의 컬럼을 두 번 두지 않는다. | |
| 외래 키 외에는 중복 데이터가 없다 | 다른 테이블의 정보는 FK로만 참조한다. | 갱신 이상(한쪽만 수정됨)이 생긴다. |

- 📝 이 조건을 지키는 것이 **정규화**이다. 단, 대용량 데이터에서는 조회 성능을 위해 일부러 계산된 값이나 중복 값을 두는 **역정규화**를 하기도 한다.

### 5.3 키

| 구분 | 설명 | 예 |
|---|---|---|
| **자연키**(natural key) | 원래 비즈니스에서 키로 쓰일 법한 값. 중복되지 않고 식별 가능한, 키의 요건을 가진 값이다. | 주민등록번호, 학번 |
| **인조키**(surrogate key) | 비즈니스와 무관하게 1부터 자동 증가하는 숫자. MySQL은 `AUTO_INCREMENT`, Oracle은 시퀀스(sequence) | `board_id` 1, 2, 3, … |

- ★ **인조키를 사용하고 크기는 크게 잡는다**(예: `BIGINT`). 인조키는 비즈니스 변경에 유연하다. 주민등록번호가 유일한 식별자라 해도, 보안 때문에 나중에 DB에 저장하지 못하게 될 수 있다. 그러면 PK와 그것을 참조하는 모든 FK를 바꿔야 한다.
- ★ **PK와 FK의 이름은 같게** 한다. FK는 PK를 복사하는 개념이기 때문이다. 📝 PK를 `board_id`로 했으면 FK도 `board_id`로 쓴다. 그래서 `board` 테이블의 PK도 `id`보다 `board_id`로 짓는 것이 좋다.

### 5.4 식별 관계와 비식별 관계

식별 · 비식별은 **관계**에서 나오는 개념이다. 📝 모든 테이블에는 식별자가 필요한데, 관계로 생긴 테이블의 식별자를 정하는 방법이 두 가지이다.

| 구분 | ERD 표기 | 자식의 PK | 
|---|---|---|
| **식별 관계** | 실선 | 부모 테이블의 PK를 받아 **자신의 PK로** 쓴다(복합키). 부모 키를 받아서 자식이 식별된다. |
| **비식별 관계** | 점선 | 부모의 PK는 **일반 속성(FK)** 으로만 두고, 자신의 인조키 PK를 새로 만든다. |

상품과 주문은 다대다 관계이므로 중간 테이블(join table)이 필요하다. 이 중간 테이블을 식별 관계로 만들면 다음과 같다.

```mermaid
erDiagram
    PRODUCT ||--o{ PRODUCT_ORDER : "식별(실선)"
    ORDERS ||--o{ PRODUCT_ORDER : "식별(실선)"
    PRODUCT {
        bigint product_no PK "상품 번호"
        varchar product_name "상품 이름"
        int price "상품 가격"
    }
    PRODUCT_ORDER {
        bigint product_no PK, FK "상품 번호"
        bigint order_no PK, FK "주문 번호"
    }
    ORDERS {
        bigint order_no PK "주문 번호"
        varchar member_id "회원 ID"
        int total_amount "총 주문 금액"
    }
```

주문 100번에서 상품 101, 101, 102를 산다면(같은 상품을 두 번)?

| 주문 번호 (PK) | 상품 번호 (PK) |
|---|---|
| 100 | 101 |
| 100 | 101 ← **PK (100, 101) 중복! 저장 불가** |
| 100 | 102 |

처음 설계할 때는 "한 주문에 같은 상품은 한 번"이라고 가정했더라도, 비즈니스가 바뀌면 PK 구조를 통째로 바꿔야 한다. 그래서 **인조키를 이용한 비식별 관계**를 권장한다.

```mermaid
erDiagram
    PRODUCT ||..o{ ORDER_PRODUCT : "비식별(점선)"
    ORDERS ||..o{ ORDER_PRODUCT : "비식별(점선)"
    ORDER_PRODUCT {
        bigint order_product_no PK "주문_상품 번호 (인조키)"
        bigint order_no FK "주문 번호"
        bigint product_no FK "상품 번호"
    }
```

- 📝 비식별 관계가 더 좋다. 상품 번호 · 주문 번호 FK는 일반 속성으로 두고, 1, 2, 3, 4 같은 새 기본키를 둔다.
- 💡 **참고:** 비식별 관계에서도 "같은 조합은 한 번만"이 필요하면 `UNIQUE(order_no, product_no)` 제약을 따로 걸면 된다. 규칙이 바뀌면 PK는 그대로 두고 UNIQUE 제약만 지우면 된다.

### 5.5 테이블 관계 ★

| 관계 | 예 | FK 위치 |
|---|---|---|
| **일대일** (1:1) | 회원과 라커(한 회원은 라커 하나만) | 둘 중 어느 쪽이나 가능 → 선택해야 한다(5.6). |
| **일대다** (1:N) | 팀과 회원, 게시글과 첨부 파일 | 항상 **"다" 쪽**에 둔다. 팀이 아니라 회원, 게시글이 아니라 첨부 파일에 FK가 있다. |
| **다대다** (N:M) | 상품과 주문, 선수와 팀(여러 팀 소속 가능) | **중간 테이블**을 만들어 1:N 두 개로 푼다. |

- 📝 관계는 FK로 맺어진다.
- 중간 테이블을 굳이 해석할 필요는 없다. 예: "하나의 상품은 주문_상품 테이블에 여러 번 포함될 수 있다."

슬라이드 18의 다대다 그림은 5.4의 식별 관계 예(주문_상품의 PK가 주문 번호 + 상품 번호)에 다중성을 붙인 것이다. 상품 1 : 주문_상품 \*, 주문_상품 \* : 주문 1로, 중간 테이블이 양쪽의 "다" 쪽이 된다.

```text
상품 (1) ──────── (*) 주문_상품 (*) ──────── (1) 주문

상품: 상품 번호(PK), 상품 이름, 상품 가격
주문_상품: 주문 번호(PK, FK), 상품 번호(PK, FK)
주문: 주문 번호(PK), 회원 ID, 총 주문 금액
```

같은 데이터라도 **요구사항이 관계를 결정**한다. 슬라이드 21은 "테이블은 데이터 자체를 저장하는 것이고, 관계는 시스템 요구사항에 의해 결정된다"며 선수와 팀을 화살표로 이은 그림으로 두 경우를 비교한다.

```text
예1) 선수는 하나의 팀에만 소속될 수 있다
  팀A ──▶ 선수A                 선수A ──▶ 팀A
  팀A ──▶ 선수B                 선수A ──✗──▶ 팀C   (두 팀 소속 불가)
  → 한 팀에 여러 선수(가능)        → 한 선수가 여러 팀(불가)
  ⇒ 팀 : 선수 = 1 : N

예2) 선수는 하나 이상의 팀에 소속될 수 있다
  팀A ──▶ 선수A                 선수A ──▶ 팀A
  팀A ──▶ 선수B                 선수A ──▶ 팀C      (두 팀 소속 가능)
  → 한 팀에 여러 선수(가능)        → 한 선수가 여러 팀(가능)
  ⇒ 팀 : 선수 = N : M
```

| 요구사항 | 관계 | 설계 |
|---|---|---|
| 예1) 선수는 하나의 팀에만 소속될 수 있다 | 팀 : 선수 = 1 : N | 팀 테이블의 PK를 선수 테이블의 FK로 둔다. |
| 예2) 선수는 하나 이상의 팀에 소속될 수 있다 | 팀 : 선수 = N : M | "선수_팀" 중간 테이블을 둔다. |

```mermaid
erDiagram
    TEAM ||..o{ PLAYER : "예1) 1:N"
    TEAM {
        bigint team_id PK
    }
    PLAYER {
        bigint player_id PK
        bigint team_id FK
    }
```

```mermaid
erDiagram
    PLAYER2 ||..o{ PLAYER_TEAM : "예2) 소속"
    TEAM2 ||..o{ PLAYER_TEAM : "예2) 소속"
    PLAYER_TEAM {
        bigint player_team_id PK
        bigint player_id FK
        bigint team_id FK
    }
```

(두 번째 그림의 `PLAYER2`, `TEAM2`는 예2의 선수 · 팀 테이블이다. 선수 테이블에는 더 이상 `team_id`가 없다.)

### 5.6 일대일 관계에서 FK의 위치

- 일대일 관계는 반대로 봐도 일대일이다.
- 주 테이블과 대상 테이블 중 **누가 FK를 가질지 선택**해야 한다. **주 테이블**은 비즈니스 로직에서 상대적으로 더 많이 조회되는 테이블이다(회원 – 라커라면 회원).

| FK 위치 | 선호하는 쪽 | 장점 |
|---|---|---|
| **주 테이블**(MEMBER.locker_id) | 객체지향 개발자 | 객체 탐색(`member.getLocker()`)과 잘 맞는다. 주 테이블만 조회해도 연관 여부를 알 수 있다. 📝 FK가 NULL이면 "라커를 갖고 있지 않구나"를 바로 안다. |
| **대상 테이블**(LOCKER.member_id) | 데이터베이스 개발자 | 1:1을 1:N으로 바꿀 때 테이블 구조를 그대로 유지한다. |

- 예: "한 회원이 라커를 여러 개 가질 수 있다"로 바뀌면 LOCKER가 "다" 쪽이 된다. 처음부터 LOCKER에 FK가 있었다면 구조를 바꿀 필요가 없다.
- 📝 비즈니스 확장성을 고려한다면, 나중에 "다"가 될 가능성이 있는(덜 중요해 보이는) 쪽을 "다"라고 보고 FK를 둔다.

### 5.7 실습: 게시글과 첨부 파일 (1:N)

요구사항: "하나의 게시글에는 여러 개의 파일을 첨부할 수 있다." → `attached_file`이 "다" 쪽이므로 여기에 FK를 둔다.

| 컬럼 | 타입 | 제약 |
|---|---|---|
| `file_id` | INT | PK, NOT NULL, AUTO_INCREMENT |
| `board_id` | INT | FK → `board` |
| `original_name` | VARCHAR(45) | |
| `stored_name` | VARCHAR(45) | |
| `path` | VARCHAR(45) | |
| `size` | INT | |
| `extension` | VARCHAR(45) | |

- FK로 쓸 `board_id`의 타입은 `board` 테이블에서 정의한 PK 타입과 **일치**시켜야 한다.
- 슬라이드는 MySQL Workbench의 Foreign Keys 탭에서 FK(`fk_attached_file_board`, 참조 테이블 `board`, 컬럼 `board_id` → `id`)를 만든다. 위 DDL로 쓰면 다음과 같다.

```sql
CREATE TABLE attached_file (
    file_id       INT AUTO_INCREMENT PRIMARY KEY,
    board_id      INT,
    original_name VARCHAR(45),
    stored_name   VARCHAR(45),
    path          VARCHAR(45),
    size          INT,
    extension     VARCHAR(45),
    CONSTRAINT fk_attached_file_board FOREIGN KEY (board_id) REFERENCES board (id)
);
```

⚠ **주의:** 슬라이드 22에 `borad_id`라고 적힌 곳은 `board_id`의 오타이다. 또 실습 `board` 테이블의 PK가 `id`이므로 FK(`board_id`)와 이름이 다르다. 슬라이드도 "board 테이블의 id를 board_id로 짓는 것이 더 좋다"고 덧붙인다(5.3).

#### FK 설정 확인

```sql
-- ① 제약 조건 목록에서 확인
SELECT CONSTRAINT_NAME, CONSTRAINT_TYPE
FROM information_schema.TABLE_CONSTRAINTS
WHERE TABLE_SCHEMA = 'mydb'
  AND TABLE_NAME = 'attached_file'
  AND CONSTRAINT_TYPE = 'FOREIGN KEY';

-- ② 실제 동작 테스트
INSERT INTO attached_file (board_id, original_name) VALUES (999999, 'test.txt');  -- 실패 예: 없는 게시글
INSERT INTO attached_file (board_id, original_name) VALUES (1, 'test.txt');       -- 성공 예: 1번 게시글이 있을 때
```

- 실패 예는 MySQL 오류 1452(`Cannot add or update a child row: a foreign key constraint fails ...`)가 난다. FK가 없는 부모를 참조하지 못하게 막아 **참조 무결성**을 지켜 준다.

---

## 6. 파일 저장 방법

프로젝트의 추가 요구사항: **메이커가 만든 프로젝트의 리워드 이미지 등록.** 이미지는 한 장만 등록하며, 다운로드해서 특정 로컬 디렉터리에서 확인할 수 있어야 한다. (📝 크라우드펀딩은 메이커가 프로젝트를 만들고, 펀딩이 차면 리워드를 제공하는 구조이다.)

| 방법 | 설명 | 쓰임 |
|---|---|---|
| **DB 테이블에 직접** | 파일을 바이너리로 바꿔 BLOB 컬럼에 저장한다. | ★ **팀 프로젝트에서 적용** |
| 서버(파일 시스템)에 저장, DB에는 경로만 | 파일은 디스크에, DB에는 저장 경로 · 이름만 둔다. | 실무적 접근 |

- MySQL에서는 보통 **BLOB**(Binary Large Object) 타입을 쓴다.

```sql
CREATE TABLE image_file (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    file_name    VARCHAR(255),
    content_type VARCHAR(100),   -- 예: image/png
    image_data   LONGBLOB        -- 파일 내용(바이트)
);
```

| MySQL 타입 | 최대 크기 |
|---|---|
| TINYBLOB | 255 B |
| BLOB | 64 KB |
| MEDIUMBLOB | 16 MB |
| LONGBLOB | 4 GB |

- 📝 첨부 파일을 따로 테이블로 둔다면, 첨부 파일 쪽(다)에 FK가 있어야 한다.
- 💡 **참고:** JDBC에서는 `pstmt.setBytes(i, bytes)` 또는 `setBinaryStream(i, in)`으로 저장하고, `rs.getBytes("image_data")`로 꺼내 `Files.write(경로, bytes)`로 로컬 디렉터리에 저장하면 "다운로드"가 된다.
- 이 요구사항은 9강에서 "리워드 등록 시 대표 이미지 1개도 함께 등록, 원본과 다른 로컬 디렉터리에 다운로드되는지 검사"로 확정되었다.

---

## 종합 연습문제

### 문제 1. 트랜잭션 경계 설계 (서포터 후원 시나리오)

> 서포터가 리워드를 후원할 때 ① `funding` 테이블에 `INSERT`하고, ② `reward` 테이블의 잔여 수량을 `UPDATE`해야 한다. 두 작업을 각각 `FundingDAO`와 `RewardDAO`가 담당할 때, 각 DAO가 내부에서 `ds.getConnection()`을 따로 호출하면 어떤 문제가 생기며 어떻게 고쳐야 하는지 설명하고, 고친 Service 코드를 쓰라.

<details><summary><b>정답 · 풀이 보기</b></summary>

- **문제점**: 트랜잭션은 **커넥션 단위**로 묶인다. 두 DAO가 각자 `Connection`을 얻으면 서로 다른 트랜잭션이 되므로, ① `INSERT`가 이미 커밋된 뒤 ② `UPDATE`가 실패해도 ①을 롤백할 수 없어 데이터가 어긋난다(원자성 위반).
- **해결책**: **Service 계층**에서 커넥션을 하나만 빌려 `setAutoCommit(false)`로 두고, **같은 `conn`을 두 DAO 메소드에 넘긴다**. 모두 성공하면 `commit()`, 예외면 `rollback()`, 끝나면 `setAutoCommit(true)` 복구 후 `close()`로 풀에 반납한다.

**실패 흐름 비교** (잔여 수량 0인 리워드에 후원)

| 단계 | 각 DAO가 따로 연결 | Service가 연결 하나를 넘김 |
|:-:|---|---|
| 1 | FundingDAO: conn A로 `INSERT` → autoCommit이라 **즉시 커밋** | `INSERT` (아직 커밋 안 됨) |
| 2 | RewardDAO: conn B로 `UPDATE` → 수량 부족으로 실패 | `UPDATE` 실패 → 예외 |
| 3 | conn B만 롤백 가능, conn A의 `INSERT`는 **이미 반영** | `rollback()` → `INSERT`까지 **함께 취소** |
| 결과 | 수량은 그대로인데 후원 기록만 남음 (원자성 위반) | 아무 일도 없었던 상태 |

```java
public void fund(Funding f, long rewardId) throws SQLException {
    try (Connection conn = ds.getConnection()) {
        conn.setAutoCommit(false);                    // 트랜잭션 시작
        try {
            fundingDAO.insert(conn, f);               // 같은 conn
            rewardDAO.decreaseStock(conn, rewardId);  // 같은 conn
            conn.commit();                            // 둘 다 성공
        } catch (SQLException e) {
            conn.rollback();                          // 하나라도 실패하면 모두 취소
            throw e;
        } finally {
            conn.setAutoCommit(true);                 // 풀에 돌려줄 때 기본값으로 복구
        }
    }                                                 // close() = 풀에 반납
}
```

- 두 서포터가 동시에 마지막 1개를 신청하는 동시성 문제는 이 트랜잭션 안에서 `SELECT … FOR UPDATE`로 리워드 행을 잠가 막는다([12-3 멀티쓰레드 서버](../week12-multithreading/12-3-multithreaded-servers.md#종합-연습문제)).

</details>

### 문제 2. DB 설계 (FK 위치 · N:M · 인조키)

> ① 회원(`member`)과 게시글(`board`)은 1:N이다. FK는 어느 테이블에 두고 이름은 무엇으로 하는가? (회원의 PK는 `member_id`)
> ② 학생과 강의는 N:M이다. 어떻게 테이블을 만드는가?
> ③ 주민등록번호가 유일하더라도 PK로 쓰지 않고 인조키를 쓰는 이유는?

<details><summary><b>정답 보기</b></summary>

① **`board`(N 쪽)** 에 `member_id`라는 이름으로 둔다.
② 학생과 강의 사이에 **중간 테이블**(예: 수강 `enrollment(enrollment_id, student_id, lecture_id, …)`)을 두어 1:N 두 개로 푼다.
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

- 1:N의 FK는 항상 **"다(N)" 쪽**에 둔다. 반대로 `member`에 `board_id`를 두면 한 칸에 여러 값이 들어가 다중값(정규화 위반)이 된다.
- ★ PK와 FK의 이름을 **같게** 한다.

**② N:M**: 어느 쪽에 FK를 두어도 다중값이 생기므로 중간 테이블을 만들어 `student 1:N enrollment N:1 lecture`로 푼다. 이때 복합 PK(식별 관계)보다 **인조키 PK를 이용한 비식별 관계**를 권장한다.

**③ 인조키**: 주민등록번호 같은 자연키는 정책이 바뀌면 저장 금지나 형식 변경이 생길 수 있고, PK가 바뀌면 참조하는 모든 FK를 고쳐야 한다. 의미 없는 일련번호(`BIGINT AUTO_INCREMENT`)는 비즈니스 변경의 영향을 받지 않는다.

</details>

### 문제 3. O / X 함정 확인

> 1. 1:N 관계의 FK는 1 쪽 테이블에 둔다.
> 2. Service에서 커넥션을 넘겨받은 DAO 메소드는 작업이 끝나면 `conn.close()`를 호출해야 한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 |
|:-:|:-:|
| **X** | **X** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | 1 쪽에 두면 한 칸에 여러 값이 들어가야 한다(정규화 위반). | 1:N 관계의 FK는 **N 쪽**에 둔다. |
| 2 | X | DAO가 커넥션을 닫으면 같은 트랜잭션의 다음 DAO 작업과 `commit()`/`rollback()`을 실행할 수 없다. | 커넥션을 받은 DAO는 `PreparedStatement`만 닫고, `conn.close()`는 커넥션을 얻은 **Service**가 한다. |

</details>

---

[🏠 4주차 학습 가이드](README.md) · 다음 주차: [5주차 SQL 매퍼 MyBatis ▶](../week05-mybatis/README.md)
