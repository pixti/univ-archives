# 2-2. MVC 모델 (DAO · DTO · Service · View)

[🏠 2주차 학습 가이드](README.md) · [◀ 2-1. JDBC 프로그래밍](2-1-jdbc-programming.md) · 다음 주차: [3주차 커넥션 풀과 트랜잭션 ▶](../week03-dbcp-transaction/README.md)

---

## 1. MVC 모델과 계층 구조

2-1처럼 `main` 하나에 접속 · SQL · 출력을 모두 넣으면, 기능이 늘어날수록 코드가 뒤엉킨다. 그래서 역할별로 **계층**(layer)을 나눈다.

📝 수업 중: 대부분의 웹 프레임워크는 **MVC 모델** 아키텍처로 설계되어 있다. 서비스 계층에서 데이터베이스에 접근하려면 **DAO**로 쿼리를 실행하고, 결과를 특정 객체에 담아서 전달하는데 이 객체를 **DTO**라고 한다. 프로젝트에 `persistence` 패키지를 만들어 DAO와 DTO를 넣는다.

```mermaid
flowchart LR
    client(["Client<br/>(사용자)"])
    subgraph P["Presentation layer"]
        direction TB
        view["Viewer<br/>(JavaFX, Swing, HTML, console)"]
        ctrl["Controller"]
    end
    subgraph S["Service layer"]
        svc["Service<br/>(business logic)"]
    end
    subgraph D["Persistence layer"]
        dao["DAO<br/>(Java code)"]
    end
    db[("DB")]
    upd["view data update<br/>(Attribute)"]
    client -- "① request" --> ctrl
    ctrl -- "②" --> svc
    svc <-->|"③ DTO / Entity"| dao
    dao <-->|"③ DTO / Entity"| db
    svc -.->|"④"| upd
    svc -- "⑤" --> ctrl
    ctrl -- "⑥ DTO / Entity" --> view
```

슬라이드 28 그림의 번호 순서는 다음과 같다.

| 번호 | 흐름 |
|---|---|
| ① | Client가 Controller에 요청(request)을 보낸다. |
| ② | Controller가 알맞은 Service를 호출한다. |
| ③ | Service ↔ DAO ↔ DB 사이에서 DTO(Entity)로 데이터를 주고받는다(양방향 화살표). |
| ④ | Service가 처리 결과로 화면에 보여 줄 데이터를 갱신한다(view data update, Attribute). |
| ⑤ | Service가 Controller로 돌아온다. |
| ⑥ | Controller가 DTO(Entity)를 Viewer에 넘겨 화면에 보여 준다. |

- Service 상자가 여러 장 겹쳐 그려져 있다. 서비스는 기능별로 여러 개일 수 있다는 뜻이다.

슬라이드 29의 그림은 같은 흐름을 DAO 중심으로 다시 보여 준다.

```text
클라이언트 ──▶ controller ──1──▶ ┌ DAO ─────┐ ──2──▶ DB
                                │    │4     │ ◀──3──
                                │    ▼      │
                                │   DTO     │
                                └───────────┘
```

- ① controller가 DAO를 호출하고, ② DAO가 DB에 쿼리를 보내고, ③ 결과를 받아, ④ DTO에 담는다.

| 계층 | 구성 요소 | 하는 일 |
|---|---|---|
| Presentation layer | **View**(Viewer), **Controller** | View는 화면(콘솔, Swing, JavaFX, HTML)에 보여 주기만 한다. Controller는 사용자 요청의 종류를 구분해 알맞은 서비스 로직을 실행 · 제어한다. |
| Service layer | **Service** | 비즈니스 로직(업무 규칙)을 처리한다. 필요한 데이터는 DAO에게 요청한다. |
| Persistence layer | **DAO** | DB에 연결해 SQL을 실행하고 결과를 DTO에 담아 돌려준다. |
| (계층 사이) | **DTO**, Entity | 계층 사이에 데이터를 옮기는 객체 |

> 💡 **참고:** 단원 제목 "MVC모델(DAO, DTO, VO)"의 **VO**(Value Object)는 값 자체를 나타내는 **읽기 전용** 객체이다(setter 없이 생성자로만 값을 정하고, 값이 같으면 같은 객체로 본다). DTO는 데이터를 옮기는 그릇이라 setter로 값을 바꿀 수 있다. 슬라이드 본문에는 VO 설명이 따로 없고, 예제도 DTO만 쓴다.

- 이름의 M · V · C는 Model(데이터와 로직: Service · DAO · DTO) · View · Controller이다.
- 이번 예제에서는 단순화를 위해 Controller가 없고 `Main`이 그 역할(객체 조립과 호출)을 대신한다.

---

## 2. DTO와 DAO ★

| 구분 | 이름 | 역할 |
|---|---|---|
| **DTO** | Data Transfer Object | 여러 데이터를 하나로 묶고 getter · setter로 다루는 클래스(= **JavaBean**). 계층 사이에서 데이터를 옮긴다. |
| **DAO** | Data Access Object | DB 연결 → 작업 → 연결 해제를 담당한다. DB에 연결해서 수행한 결과를 받아 오는 객체이다. |

- 쿼리 결과는 DTO에 넣는다. 단, **자동으로 들어가는 것이 아니라** 우리가 setter나 생성자로 직접 넣는다(→ 5주차 MyBatis는 이것을 자동으로 해 준다, [5-1 resultType과 resultMap](../week05-mybatis/5-1-mybatis.md#4-resulttype과-resultmap)).
- DTO가 테이블의 모든 열을 포함할 필요는 없다. 화면에 필요한 열만 담는 DTO를 따로 만들어도 된다.

### DTO와 Lombok

DTO는 필드마다 getter · setter를 만들어야 해서 코드가 길어진다. **Lombok**(롬복)은 생성자, getter, setter, `toString` 등 객체를 정의할 때 흔히 쓰는 코드를 **어노테이션 하나로 자동 생성**해 주는 라이브러리이다.

```java
@Getter
@Setter
@ToString
public class BoardDTO {
    private Long id;
    private String title;
    private String writer;
    private String contents;
    private LocalDateTime regdate;
    private int hit;
}
```

| 어노테이션 | 만들어 주는 것 |
|---|---|
| `@Getter` / `@Setter` | 모든 필드의 `getId()` · `setId(Long)` … |
| `@ToString` | `BoardDTO(id=1, title=첫 글, ...)` 형태의 `toString()` |
| `@RequiredArgsConstructor` | `final` 필드를 인자로 받는 생성자 (3주차 DAO에서 사용) |

`build.gradle`에 의존성을 추가한다. Lombok은 컴파일할 때만 필요하므로 `compileOnly`와 `annotationProcessor`로 넣는다.

```groovy
dependencies {
    implementation("com.mysql:mysql-connector-j:8.4.0")
    compileOnly 'org.projectlombok:lombok:1.18.36'
    annotationProcessor 'org.projectlombok:lombok:1.18.36'
}
```

IntelliJ에서는 다음을 추가로 설정한다.

1. Settings → Plugins에서 **Lombok 플러그인**이 설치되어 있는지 확인한다.
2. Settings → Build, Execution, Deployment → Compiler → Annotation Processors에서 **Enable annotation processing**을 체크한다.
3. 적용이 안 되면 IntelliJ를 재시작한다.

📝 수업 중: 롬복이 잘 안 되면 `Alt + Insert`(IntelliJ의 Generate 메뉴)로 getter · setter · `toString`을 직접 만들어도 된다. 롬복을 쓰면 그럴 필요가 없어서 편하기 때문에 쓰는 것이다.

> ⚠ **주의:** 슬라이드 30의 의존성 `implementation group: 'mysql', name: 'mysql-connector-java', version: '8.0.26’`은 끝 따옴표가 `’`(굽은 따옴표)라 복사하면 오류가 나고, 예전 이름의 드라이버이다. 1주차처럼 `implementation("com.mysql:mysql-connector-j:8.4.0")`를 쓴다.

> 💡 **참고:** Lombok 1.18.36은 JDK 25의 `javac`에서 동작하지 않는다(어노테이션 처리 중 `ExceptionInInitializerError`, 직접 확인). JDK 25를 쓴다면 Lombok을 최신 버전(1.18.48에서 동작 확인)으로 올린다. 수업 기준인 Java 17에서는 1.18.36으로 문제없다.

### DAO

DAO에는 보통 DB 연동 동작인 **SELECT, INSERT, UPDATE, DELETE** 메서드를 만든다(CRUD).

- 파라미터가 여러 가지로 들어올 수 있으면 **오버로딩**으로 코드를 간결하게 만든다. 예: 게시판은 전체 글을 조회할 수도, 검색 조건에 맞는 글만 조회할 수도 있다.
- 서비스의 종류마다 대응하는 메서드를 만들 수도 있다: `selectAll`, `selectById` …
- 구현 방식도 다양하다.
  - 자주 쓰는 코드를 따로 메서드로 만든다: 연결(connection), 닫기(close) …
  - 자주 쓰는 객체를 여러 메서드가 공유한다: `Connection`, `Statement`, `PreparedStatement`, `ResultSet` …

```java
package persistence.dao;

public class BoardDAO {
    public List<BoardDTO> findAll() {
        String sql = "SELECT * FROM BOARD";
        String url = "jdbc:mysql://localhost/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false";
        List<BoardDTO> boardDTOs = new ArrayList<>();
        try (
                Connection conn = DriverManager.getConnection(url, "root", "your_password");
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                BoardDTO boardDTO = new BoardDTO();     // 행 하나 = DTO 하나
                boardDTO.setId(rs.getLong("id"));
                boardDTO.setTitle(rs.getString("title"));
                boardDTO.setWriter(rs.getString("writer"));
                boardDTO.setContents(rs.getString("contents"));
                boardDTO.setRegdate(rs.getTimestamp("regdate").toLocalDateTime());
                boardDTO.setHit(rs.getInt(6));          // 6번째 열(hit)
                boardDTOs.add(boardDTO);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return boardDTOs;
    }
}
```

📝 수업 중: `BoardDAO`는 여러 메서드를 가질 수 있고, 조회 결과는 `List`에 담아 준다.

- `findAll()`이 돌려주는 `List<BoardDTO>`는 `BoardDTO` 객체만 담는 **지네릭 리스트**이고, 실제 객체는 `ArrayList`이다(자바프로그래밍 [12-1 지네릭](../../../computer-engineering/java-programming/week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md#1-지네릭-클래스), [12-3 ArrayList](../../../computer-engineering/java-programming/week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md#2-arraylist)). 변수 타입을 인터페이스 `List`로 쓰는 것은 [10-2 인터페이스](../../../computer-engineering/java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#2-인터페이스) 타입 변수에 구현 객체를 담는 것이다.

---

## 3. DAO와 싱글톤 패턴

### 왜 싱글톤을 생각하나

여러 사용자에게서 초당 수백 건의 요청이 들어올 때, 요청마다 (DB 연결을 관리하는) DAO를 `new`로 새로 만드는 것은 비효율적이다. 그래서 DAO에 **싱글톤 패턴**을 적용할 수 있다(선택 사항).

```text
요청 ──▶ ┌ server ─────────────────────┐
요청 ──▶ │  new? ─▶ BoardDAO            │   요청마다 DAO를 새로 만들어야 할까?
요청 ──▶ │  new? ─▶ BoardDAO            │   (슬라이드 33)
         │  new? ─▶ BoardDAO            │
         └──────────────────────────────┘
```

**싱글톤 패턴**(Singleton pattern)은 애플리케이션 안에 인스턴스가 **하나만** 존재하도록 강제하고, 그 인스턴스에 전역적으로 접근(공유)할 수 있게 하는 패턴이다. 슬라이드 34의 그림은 여러 객체가 가운데의 객체 하나를 함께 바라보는(공유하는) 모습이다.

### 만드는 방법

핵심은 객체가 2개 이상 생기지 않도록 **여러 곳에서 `new`를 쓰지 못하게** 하는 것이다.

1. 클래스 밖에서 객체를 만들지 못하도록 생성자를 `private`으로 한다.
2. 싱글톤 객체를 저장할, 자기와 같은 타입의 `static` 필드를 둔다.
3. `getInstance()` 메서드로 그 `static` 필드에 저장해 둔 객체를 돌려준다.

- 클래스당 하나만 만들어지고 객체 없이 `클래스명.`으로 부를 수 있다는 **static 필드 · 메소드**의 성질(자바프로그래밍 [7-2 정적 필드](../../../computer-engineering/java-programming/week07-classes/1-lecture/7-2-this-static-fields-static-methods.md#3-정적-필드-static-field))을 그대로 이용한 것이다. 생성자를 `private`으로 막는 것은 [7-3 접근자](../../../computer-engineering/java-programming/week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md#1-필드-접근자)에서 배운 접근 제어이다.

```java
public class BoardDAO {
    private static final BoardDAO instance = new BoardDAO();   // ② 하나만 만들어 둔다

    private BoardDAO() { }                                      // ① 밖에서 new 금지

    public static BoardDAO getInstance() {                      // ③ 항상 같은 객체
        return instance;
    }
}

BoardDAO a = BoardDAO.getInstance();
BoardDAO b = BoardDAO.getInstance();   // a == b → true
// new BoardDAO();                     // ❌ 컴파일 오류: BoardDAO() has private access
```

### 수업에서는 적용하지 않는다

싱글톤은 **안티패턴**으로 여겨지므로 수업에서는 적용하지 않는다. 차선책으로 **`main` 클래스에서 한 번만 만들고 이를 공유**한다.

📝 수업 중: 싱글톤은 여러 군데서 `new` 하지 못하게 하는 것이다. 이렇게 쓰다 보면 불상사가 발생할 수 있는 패턴을 **안티패턴**이라고 한다. 스프링 부트에서는 객체(빈)를 싱글톤으로 자동 관리해 준다.

📝 수업 중: `Main`에서 `new BoardDAO()`를 한 번만 하고 그 객체를 넘겨 쓰는 지금 구조가 "싱글턴 비슷하게 구현된 상태"이다. (`new BoardDAO()`를 쓰고 `Ctrl + Alt + V`를 누르면 IntelliJ가 `BoardDAO boardDAO = new BoardDAO();`처럼 변수를 만들어 준다.)

> 💡 **참고: 싱글톤이 안티패턴인 이유**
> - 어디서나 `getInstance()`로 꺼내 쓸 수 있는 **전역 상태**가 되어, 어떤 클래스가 무엇에 의존하는지 코드에 드러나지 않는다.
> - 테스트할 때 가짜 객체로 바꿔 끼우기 어렵다.
> - 여러 스레드가 동시에 쓰면 필드 상태가 꼬일 수 있다.
>
> 대신 객체를 밖에서 만들어 생성자로 넘겨주면(**의존성 주입**, 아래 Service) 하나만 만들어 공유하는 효과는 그대로 얻으면서 의존 관계가 드러난다. 스프링은 이 방식을 자동으로 해 준다.

---

## 4. Service 계층

일반적으로 서비스 객체가 관련 DAO를 가진다.

```java
package service;

public class BoardService {
    private final BoardDAO boardDAO;

    public BoardService(BoardDAO boardDAO) {   // 의존성 주입
        this.boardDAO = boardDAO;
    }

    public List<BoardDTO> findAll() {
        List<BoardDTO> all = boardDAO.findAll();
        return all;
    }
}
```

- **의존성 주입**(DI, Dependency Injection): `BoardService`가 쓰는 `BoardDAO`를 안에서 `new`로 만들지 않고 **생성자로 받는다**. 그래서 `Main`에서 만든 DAO 하나를 여러 서비스가 함께 쓸 수 있다.
- 지금은 DAO를 그대로 부르기만 하지만, 실제로는 "글을 쓰면 작성자 포인트를 올린다"처럼 여러 DAO를 묶는 업무 규칙이 여기에 들어간다(→ 3주차 [트랜잭션](../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md)).

---

## 5. View 계층과 main

```java
package view;

import persistence.dto.BoardDTO;
import java.util.List;

public class BoardView {
    public void printAll(List<BoardDTO> dtos) {
        System.out.println("모든 게시글");
        for (BoardDTO dto : dtos) {
            System.out.println("dto.toString() = " + dto.toString());
        }
    }
}
```

📝 수업 중: 슬라이드의 `BoardView`에 있는 `import persistence.dao.BoardDAO;`는 필요 없다. View는 DTO만 받아 출력할 뿐 DAO를 모른다(계층을 건너뛰지 않는다).

```java
public static void main(String[] args) {
    BoardDAO boardDAO = new BoardDAO();                      // 한 번만 만든다
    BoardView boardView = new BoardView();
    BoardService boardService = new BoardService(boardDAO);  // DAO를 주입

    List<BoardDTO> all = boardService.findAll();
    boardView.printAll(all);
}
```

예제에서는 단순화를 위해 컨트롤러가 없지만, 실제로는 사용자 요청의 종류를 구분해서 알맞은 서비스 로직을 실행 · 제어하는 **컨트롤러**가 필요하다.

### 호출 흐름

```mermaid
sequenceDiagram
    participant M as Main
    participant S as BoardService
    participant D as BoardDAO
    participant DB as MySQL
    participant V as BoardView
    M->>S: findAll()
    S->>D: findAll()
    D->>DB: SELECT * FROM BOARD
    DB-->>D: ResultSet
    Note over D: 행마다 BoardDTO를 만들어<br/>setter로 채우고 List에 추가
    D-->>S: BoardDTO 목록 (List)
    S-->>M: BoardDTO 목록 (List)
    M->>V: printAll(list)
    V-->>M: 콘솔 출력
```

출력 형식은 Lombok `@ToString`이 정한다(DB 없이 DTO 하나를 만들어 `printAll`에 넘겨 확인한 결과).

```text
모든 게시글
dto.toString() = BoardDTO(id=1, title=첫 글, writer=kim, contents=안녕하세요, regdate=2026-09-14T10:30, hit=0)
```

### 패키지 구조

```text
src/main/java/org/example/
├── Main.java                  객체 조립 (Controller 역할 대신)
├── persistence/
│   ├── dao/BoardDAO.java      Persistence 계층
│   └── dto/BoardDTO.java      계층 사이 데이터
├── service/BoardService.java  Service 계층
└── view/BoardView.java        View 계층
```

슬라이드는 `persistence.dao`처럼 `org.example` 없이 패키지를 적었고, 실제 프로젝트는 `org.example.persistence.dao`이다. 슬라이드 29의 프로젝트 트리에는 `java/` 바로 아래에 `DSConnection` 클래스도 보이고, 슬라이드 31 · 36의 트리에는 그 자리에 `persistence/PooledDataSource`가 있다. 둘 다 DB 연결을 맡는 클래스이다. 2주차 슬라이드의 DAO는 이것을 쓰지 않고 `DriverManager`로 직접 연결하며, `PooledDataSource`는 3주차 커넥션 풀에서 만든다. 3주차에 커넥션 풀(`persistence/PooledDataSource.java`)이 추가된 최종 프로젝트는 → [예제 코드 `code/`](code/README.md)

---

## 종합 연습문제

### 문제 1. MVC 계층과 싱글톤 · 의존성 주입 (O / X)

> 1. 싱글톤 패턴 대신 `main`에서 DAO · Service 객체를 한 번만 만들어 생성자로 주입해 공유하는 방식을 사용한다.
> 2. View 계층은 DAO를 직접 호출해 데이터를 조회한 뒤 화면에 출력한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 |
|:-:|:-:|
| **O** | **X** |

| # | 답 | 근거 |
|:-:|:-:|---|
| 1 | O | 싱글톤은 전역 상태라 의존 관계가 숨고 테스트 · 교체가 어려워 안티패턴으로 여긴다. `main`에서 DAO · Service를 한 번만 만들어 생성자로 넘기는(의존성 주입) 방식으로 공유한다. |
| 2 | X | View는 DTO만 받아 출력할 뿐 DAO를 모른다(계층을 건너뛰지 않는다). 요청은 `Main`(Controller) → `Service` → `DAO` → `DB` 순으로 흐른다. |

</details>

---

[🏠 2주차 학습 가이드](README.md) · [◀ 2-1. JDBC 프로그래밍](2-1-jdbc-programming.md) · 다음 주차: [3주차 커넥션 풀과 트랜잭션 ▶](../week03-dbcp-transaction/README.md)
