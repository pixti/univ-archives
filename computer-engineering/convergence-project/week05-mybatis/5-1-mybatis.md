# 5-1. SQL 매퍼 MyBatis

[🏠 5주차 학습 가이드](README.md) · 다음 주차: [6주차 네트워크 프로그래밍 개요와 소켓 기초 ▶](../week06-socket-overview/README.md)

---

## 1. 왜 프레임워크가 필요한가

순수한 자바 프로그래밍(JDBC)만으로는 DB를 다루기 번거롭다. 그래서 DB 작업을 도와주는 **영속성 프레임워크**(persistence framework)가 여러 가지 있다.

| 종류 | 대표 | 특징 |
|---|---|---|
| **SQL 매퍼** | **MyBatis** | SQL은 개발자가 직접 쓰고, SQL ↔ 자바 객체 연결(매핑)을 프레임워크가 해 준다. |
| ORM (Object-Relational Mapping) | Hibernate(JPA) | 객체를 저장하면 SQL을 프레임워크가 만든다. |

슬라이드 3은 잘 알려진 자바 영속성 프레임워크 · 라이브러리 6가지를 소개한다.

| 프레임워크 | 설명 |
|---|---|
| Hibernate | 자바용 ORM(객체-관계 매핑) 프레임워크 |
| Spring Data JPA | JPA 기반 리포지토리를 구현하는 데 쓴다. Spring 생태계의 일부로, JPA 기반 데이터 접근 계층을 더 편하게 만들어 준다. |
| **MyBatis** | 객체를 저장 프로시저나 SQL 문과 연결한다. 연결은 XML 기술자(descriptor) 또는 어노테이션으로 한다. |
| EclipseLink | 관계형 DB, XML, DB 웹 서비스를 다루는 종합 오픈 소스 자바 영속성 솔루션 |
| Apache OpenJPA | 단독 POJO 영속성 계층으로 쓰거나 Java EE 호환 컨테이너에 통합해 쓸 수 있다. |
| Apache Torque | 객체-관계 매퍼를 써서 관계형 DB의 데이터에 접근하고 조작한다. |

- 📝 수업에서는 MyBatis를 다루지만, 현업에서는 Hibernate(JPA)가 대세라고 했다.
- MyBatis의 역사: 원래 Apache의 오픈 소스 프로젝트 **iBATIS**였고, 2010년에 Google Code로 옮기면서 이름이 MyBatis가 되었다. 자바 기반 영속성 계층 프레임워크이다. 공식 문서: <https://mybatis.org/mybatis-3/>

### SQL 매퍼의 아이디어

```mermaid
flowchart LR
    subgraph Q["쿼리 정의 (한 곳)"]
        I["식별자 insert<br/>INSERT ..."]
        S["식별자 select<br/>SELECT ..."]
        U["식별자 update<br/>UPDATE ..."]
    end
    A[코드 A] -->|insert| I
    B[코드 B] -->|insert| I
    C[코드 C] -->|select| S
```

- 📝 JDBC에서는 코드 A, B, C 여러 조각에 같은 쿼리를 각자 문자열로 쓰게 된다. 쿼리를 **식별자와 함께 한 곳에 정의**해 두고 필요한 곳에서 가져다 쓰면, 쿼리를 고칠 때 중앙의 쿼리만 수정하면 되고 사용하는 쪽은 손대지 않아도 된다.
- 📝 SELECT 결과도 마찬가지이다. JDBC에서는 `ResultSet.next()`를 돌며 컬럼을 하나씩 꺼내 객체에 넣었다. MyBatis는 이 일을 매핑 규칙으로 대신한다.

```java
// 순수 JDBC: 개발자가 일일이 수동으로 매핑
while (rs.next()) {
    BoardDTO dto = new BoardDTO();
    dto.setId(rs.getLong("id"));
    dto.setTitle(rs.getString("title"));
    dto.setContents(rs.getString("contents"));   // 불편하고 반복적인 작업
}
```

```xml
<!-- MyBatis: "DB 컬럼 ↔ 자바 필드" 규칙만 정의하면 객체 생성과 값 채우기는 자동 -->
<resultMap id="result" type="persistence.dto.BoardDTO">
    <result property="contents" column="contents"/>
</resultMap>
```

📝 백엔드 개발에서 "매퍼"는 두 가지 뜻으로 쓰인다.

| 뜻 | 설명 |
|---|---|
| 데이터 매퍼 (ResultMap) | DB 조회 결과(`ResultSet`)를 자바 객체(`BoardDTO`) 필드에 자동으로 넣어 주는 기능 |
| SQL 매퍼 (Mapper XML / Mapper 인터페이스) | "여러 코드(A, B, C)에서 하나의 쿼리를 가져다 쓸 수 있도록" SQL만 모아 관리하고, 자바 메소드와 SQL을 짝지어 주는 파일 · 인터페이스 |

---

## 2. JDBC와 MyBatis 비교 ★

[2주차 JDBC](../week02-jdbc-mvc/README.md)와 [3주차 DBCP · 트랜잭션](../week03-dbcp-transaction/README.md)에서 직접 하던 일을 MyBatis가 어떻게 바꾸는지 정리하면 다음과 같다. MyBatis도 내부적으로는 JDBC를 쓴다.

| 항목 | 순수 JDBC (2\~3주차) | MyBatis (5주차) |
|---|---|---|
| SQL 위치 | 자바 코드 안의 문자열 | **XML 매퍼** 또는 **어노테이션**에 모은다. |
| 커넥션 얻기 | `DriverManager.getConnection()` / `DataSource`(DBCP)`.getConnection()` | `SqlSessionFactory.openSession()` (설정의 `dataSource type="POOLED"`가 MyBatis 자체 커넥션 풀) |
| SQL 실행 객체 | `PreparedStatement` | `SqlSession`(`selectList`, `insert` …) 또는 **Mapper 인터페이스** |
| 파라미터 바인딩 | `pstmt.setString(1, …)` — `?` 순서대로 | `#{title}` — 이름으로 DTO 프로퍼티에서 꺼낸다. |
| 결과 매핑 | `while (rs.next())` 돌며 `dto.setXxx(rs.getXxx(...))` | `resultType` / `resultMap`으로 자동 |
| 자원 해제 | try-with-resources로 `Connection`, `PreparedStatement`, `ResultSet` | `session.close()` 하나 |
| 트랜잭션 | `conn.setAutoCommit(false)` → `commit()` / `rollback()` | `openSession()`이 기본으로 autoCommit **false** → `session.commit()` / `rollback()` |
| 예외 | `SQLException` (체크 예외) | `PersistenceException` (언체크 예외, `RuntimeException`의 하위) |
| 동적 SQL (조건 검색) | 문자열을 직접 이어 붙인다. | SQL 빌더 · `@SelectProvider` · XML `<if>` |

💡 **참고:** 4주차에서 `SQLException`을 `RuntimeException`으로 감싸 던졌던 일([4-1](../week04-db-design/4-1-transaction-and-db-design.md#왜-runtimeexception으로-바꿔-던지는가))을 MyBatis는 처음부터 해 준다.

---

## 3. 설치와 설정

### 의존성 (Gradle)

```groovy
dependencies {
    testImplementation 'org.junit.jupiter:junit-jupiter-api:5.6.0'
    testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine'
    implementation group: 'mysql', name: 'mysql-connector-java', version: '8.0.26'
    implementation 'org.mybatis:mybatis:3.5.19'
}
```

- 💡 **참고:** MySQL 드라이버는 8.0.31부터 `com.mysql:mysql-connector-j`로 좌표가 바뀌었다. 위 `mysql:mysql-connector-java`도 동작하지만 새 프로젝트라면 새 좌표를 쓴다.
- `Public Key Retrieval is not allowed` 오류가 나면 연결 URL에 `useSSL=false&allowPublicKeyRetrieval=true`를 추가한다.

### 파일 구성

```
src/main/resources/
├── config/
│   ├── db.properties
│   └── mybatis-config.xml     ← 설정 파일
└── sqlmapper/
    └── board.xml              ← 매퍼 XML
```

- 슬라이드 6의 프로젝트 화면 기준이다. 슬라이드 7의 화면에는 `config/` 아래가 `config.xml`, `db.yml`로 되어 있는데, 파일 이름은 달라도 된다. `Resources.getResourceAsReader("config/mybatis-config.xml")`(5절)와 `<mapper resource="…"/>`에 적는 경로만 실제 파일과 맞으면 된다.

### 설정 파일 `config/mybatis-config.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE configuration
        PUBLIC "-//mybatis.org//DTD Config 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-config.dtd">
<configuration>
    <typeAliases>
        <typeAlias alias="BoardDTO" type="org.example.persistence.dto.BoardDTO"/>
    </typeAliases>
    <environments default="development">
        <environment id="development">
            <transactionManager type="JDBC"/>
            <!-- connecting to Local MySQL -->
            <dataSource type="POOLED">
                <property name="driver" value="com.mysql.cj.jdbc.Driver"/>
                <property name="url" value="jdbc:mysql://localhost/mydb?characterEncoding=utf8&amp;serverTimezone=UTC&amp;useSSL=false"/>
                <property name="username" value="root"/>
                <property name="password" value="your_password"/>
            </dataSource>
        </environment>
    </environments>
    <mappers>
        <mapper resource="sqlmapper/board.xml"/>
    </mappers>
</configuration>
```

| 요소 | 역할 |
|---|---|
| `typeAliases` | 긴 클래스 전체 이름(패키지 포함) 대신 쓸 **별칭**. 📝 매번 `org.example.persistence.dto.BoardDTO`라고 쓰기 귀찮으므로 `BoardDTO`로 줄여 부른다. |
| `environments` | DB 연결 환경 목록. 테스트 · 운영 환경, 마이크로서비스처럼 여러 DB를 둘 때 `id`로 구분하고 `default`로 기본값을 고른다. |
| `transactionManager type="JDBC"` | JDBC의 commit / rollback으로 트랜잭션을 관리한다. |
| `dataSource type="POOLED"` | MyBatis가 제공하는 커넥션 풀을 쓴다(`UNPOOLED`, `JNDI`도 있다). |
| `mappers` | 매핑된 SQL(매퍼 XML)이 어디 있는지 MyBatis에 알려 준다. 매퍼가 여러 개면 `<mapper resource="…"/>`를 여러 줄 쓴다. |

```xml
<!-- typeAliases 적용 전: 매번 전체 패키지 경로 -->
<resultMap id="result" type="org.example.persistence.dto.BoardDTO"> ... </resultMap>
<!-- 적용 후: 별칭 -->
<resultMap id="result" type="BoardDTO"> ... </resultMap>
```

슬라이드 14의 예처럼 매퍼 XML과 별칭은 여러 개를 나란히 등록한다.

```xml
<!-- mappers: 매핑된 SQL이 있는 곳을 MyBatis에 알려 준다 -->
<mappers>
    <mapper resource="sqlmap/board.xml"/>
    <mapper resource="sqlmap/member.xml"/>
</mappers>

<!-- typeAliases: 패키지까지 붙은 긴 클래스 이름을 반복해 쓰지 않도록 -->
<typeAliases>
    <typeAlias alias="Author"  type="domain.blog.Author"/>
    <typeAlias alias="Blog"    type="domain.blog.Blog"/>
    <typeAlias alias="Comment" type="domain.blog.Comment"/>
    <typeAlias alias="Post"    type="domain.blog.Post"/>
    <typeAlias alias="Section" type="domain.blog.Section"/>
    <typeAlias alias="Tag"     type="domain.blog.Tag"/>
</typeAliases>
```

★ **요소 순서가 정해져 있다**(슬라이드의 "element order"). DTD가 `properties → settings → typeAliases → typeHandlers → … → environments → databaseIdProvider → mappers` 순서를 강제한다. 실제로 `environments`를 `typeAliases`보다 앞에 두고 `SqlSessionFactory`를 만들어 보면 `PersistenceException`(원인 `SAXParseException: The content of element type "configuration" must match …`)이 난다(MyBatis 3.5.19로 확인).

⚠ **주의:**
- XML 안에서 `&`는 특수 문자이다. URL의 `&`는 반드시 `&amp;`로 쓴다. `&`를 그대로 두면 위와 같은 `SAXParseException`이 난다(확인함).
- 슬라이드 원본에는 실제 DB 비밀번호가 적혀 있다. 비밀번호를 설정 파일에 그대로 쓰면 저장소에 올라간다. 위에서는 `your_password`로 바꿨다. 실제로는 `db.properties`(Git 제외)에 두고 `<properties resource="config/db.properties"/>` + `${password}`로 읽는 방법을 쓴다.
- 💡 `hashmap`, `int`, `string` 같은 별칭은 MyBatis에 미리 등록되어 있다(`hashmap` → `java.util.HashMap`).

---

## 4. resultType과 resultMap

### 매퍼 XML `sqlmapper/board.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper
        PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="mapper.BoardMapper">
    <resultMap id="result" type="org.example.persistence.dto.BoardDTO">
        <result property="id"       column="id"/>
        <result property="title"    column="title"/>
        <result property="writer"   column="writer"/>
        <result property="contents" column="contents"/>
        <result property="regdate"  column="regdate"/>
        <result property="hit"      column="hit"/>
    </resultMap>
    <select id="selectAll" resultMap="result">
        SELECT * FROM BOARD
    </select>
</mapper>
```

- `namespace` + `id`가 SQL의 이름이 된다. 자바에서는 `"mapper.BoardMapper.selectAll"`로 부른다.
- `property`는 자바 객체의 필드(프로퍼티) 이름, `column`은 DB 컬럼 이름이다.

⚠ **주의:** 슬라이드 7의 resultMap은 `property="content" column="content"`인데, 실습 `board` 테이블의 컬럼은 `contents`이다(4주차 실습, 슬라이드 18의 INSERT도 `contents`). 그대로 쓰면 본문이 `null`로 나온다. **컬럼 이름(`column`)과 DTO 필드 이름(`property`), `type`의 패키지 경로**를 실제 코드와 맞춰야 한다. 위 코드는 `contents`로 고친 것이다.

📝 수업 중 설명: 슬라이드 그대로 따라 했을 때 확인할 것은 두 가지이다.

1. **DB 컬럼 이름**: 테이블 컬럼은 `contents`(복수형)인데 resultMap은 `content`(단수형)이다. `column` 속성을 DB의 실제 컬럼 이름으로 고친다. `property`는 DTO 필드 이름이므로 DTO 필드가 `content`라면 그대로 둔다.

   ```xml
   <!-- 기존 -->
   <result property="content" column="content"/>
   <!-- 수정 후 (DTO 필드가 content일 때) -->
   <result property="content" column="contents"/>
   ```

2. **DTO 패키지 경로와 필드 이름**: `type="org.example.persistence.dto.BoardDTO"`가 실제 `BoardDTO.java`의 `package` 선언과 같은지 본다. 프로젝트 그룹(`build.gradle`의 `group`)이 다르면 패키지 경로도 다르므로 `type`도 똑같이 바꾼다. DTO의 필드 이름도 `property`와 하나씩 맞춰 본다.

   ```java
   package org.example.persistence.dto;   // XML의 type과 같아야 한다

   @Data   // Lombok
   public class BoardDTO {
       private Long id;                // property="id"
       private String title;           // property="title"
       private String writer;          // property="writer"
       private String content;         // property="content"
       private LocalDateTime regdate;  // property="regdate"
       private Integer hit;            // property="hit"
   }
   ```

### 둘 중 하나만 쓴다 ★

| 속성 | 언제 | 방식 |
|---|---|---|
| `resultType` | DB 컬럼 이름 = 자바 프로퍼티 이름 | **자동 매핑**. 같은 이름의 필드에 넣어 준다. |
| `resultMap` | 이름이 **다를 때**, 조인 등 복잡한 매핑 | `<resultMap>`에 어떤 컬럼이 어떤 필드로 갈지 **직접 지정** |

```xml
<!-- resultType: 컬럼 id, title, content = DTO 필드 id, title, content -->
<select id="selectBoard" resultType="BoardDTO">
    SELECT id, title, content FROM board
</select>

<!-- resultMap: 컬럼 board_id, board_title … ≠ 필드 id, title … -->
<resultMap id="boardResultMap" type="BoardDTO">
    <id     property="id"      column="board_id"/>
    <result property="title"   column="board_title"/>
    <result property="content" column="board_content"/>
</resultMap>
<select id="selectBoard2" resultMap="boardResultMap">
    SELECT board_id, board_title, board_content FROM board
</select>
```

- 📝 매핑하려는 BoardDTO의 필드는 `id`인데 테이블 컬럼이 `board_id`였다. 이렇게 이름이 다를 때 짝지어 주는 것이 resultMap이다. 이름이 같다면 굳이 하나하나 명시하지 말고 resultType을 쓰면 된다.
- `<id>`는 PK 컬럼을 표시한다(`<result>`와 매핑은 같고, MyBatis가 객체를 구분하는 데 쓴다).
- 💡 **참고:** DB는 `board_id`(스네이크 케이스), 자바는 `boardId`(카멜 케이스)처럼 규칙만 다르다면 설정에 `<settings><setting name="mapUnderscoreToCamelCase" value="true"/></settings>`를 추가하면 resultType만으로 자동 매핑된다(기본값 false).

### select 요소의 속성 (슬라이드 15)

```xml
<select
        id="selectPerson"
        parameterType="int"
        resultType="hashmap"
        resultMap="personResultMap"
        flushCache="false"
        useCache="true"
        timeout="10"
        fetchSize="256"
        statementType="PREPARED"
        resultSetType="FORWARD_ONLY">
```

| 속성 | 뜻 |
|---|---|
| `id` | SQL 식별자 |
| `parameterType` | 파라미터 타입(대부분 MyBatis가 추론하므로 생략 가능) |
| `resultType` / `resultMap` | 결과 매핑 방법 (둘 중 하나) |
| `flushCache` / `useCache` | 실행 시 캐시를 비울지 / 2차 캐시를 쓸지 (select 기본값: false / true) |
| `timeout` | DB 응답을 기다리는 최대 시간(초) |
| `fetchSize` | 한 번에 가져오는 행 수 힌트 |
| `statementType` | `STATEMENT`, `PREPARED`(기본), `CALLABLE` |
| `resultSetType` | `FORWARD_ONLY`, `SCROLL_SENSITIVE`, `SCROLL_INSENSITIVE`, `DEFAULT` |

- 슬라이드 15는 공식 문서의 속성 목록을 그대로 옮긴 것이라 `resultType`과 `resultMap`이 함께 적혀 있다. 실제로는 슬라이드 16처럼 **둘 중 하나만** 쓴다.
- ⚠ **주의:** 슬라이드에 `fetchSize`의 "default=10"이라고 적혀 있는데, MyBatis의 기본값은 "설정 안 함"이고 실제 값은 JDBC 드라이버가 정한다. 10은 Oracle 드라이버의 기본값이다. MySQL Connector/J는 기본적으로 결과를 한꺼번에 가져온다.

---

## 5. SqlSessionFactory와 SqlSession

```mermaid
flowchart LR
    X["XML 설정 파일<br/>(mybatis-config.xml)"] --> B[SqlSessionFactoryBuilder]
    J["Configuration 클래스<br/>(자바 코드)"] --> B
    B -->|build| F[SqlSessionFactory<br/>애플리케이션에 하나]
    F -->|openSession| S1[SqlSession]
    F -->|openSession| S2[SqlSession]
    F -->|openSession| S3[SqlSession]
```

| 객체 | 역할 | 수명 |
|---|---|---|
| `SqlSessionFactoryBuilder` | 설정을 읽어 팩토리를 만든다. | 만들고 나면 버린다. |
| `SqlSessionFactory` | `SqlSession`을 만들어 준다. | 애플리케이션 전체에서 **하나**(싱글톤) |
| `SqlSession` | SQL 실행에 필요한 모든 메소드 + commit / rollback 세션 관리 | 요청(작업) 하나마다 열고 **반드시 닫는다**. JDBC의 `Connection`에 해당 |

- 📝 SqlSessionFactory를 만드는 이유는 SqlSession을 쓰기 위해서이다. 설정은 자바 클래스로도 할 수 있지만 이번 수업에서는 XML로 작성했다.

### 팩토리를 하나만 만드는 클래스 (persistence 패키지)

```java
public class MyBatisConnectionFactory {
    private static SqlSessionFactory sqlSessionFactory;

    static {   // 클래스가 로딩될 때 한 번 실행
        try {
            String resource = "config/mybatis-config.xml";
            Reader reader = Resources.getResourceAsReader(resource);
            if (sqlSessionFactory == null) {
                sqlSessionFactory = new SqlSessionFactoryBuilder().build(reader, "development");
            }
        } catch (IOException e) {   // FileNotFoundException은 IOException의 하위
            e.printStackTrace();
        }
    }

    public static SqlSessionFactory getSqlSessionFactory() {
        return sqlSessionFactory;
    }
}
```

- `build(reader, "development")`의 두 번째 인자는 사용할 **environment id**이다.
- **static 블록**: 클래스가 로딩되고 클래스 변수가 준비된 뒤 자동으로 실행되는 블록이다. 한 클래스에 여러 개 넣을 수 있고, 주로 클래스 변수 초기화에 쓴다. → 3주차의 `PooledDataSource`([3-1](../week03-dbcp-transaction/3-1-connection-pool.md#6-pooleddatasource-커넥션-풀을-하나만-만들어-제공))와 같은 싱글톤 방식이다. static 블록 자체는 자바프로그래밍 [9-3 정적 필드 초기화](../../../computer-engineering/java-programming/week09-constructors/1-lecture/9-3-constructors-and-destructors.md#6-2-정적-필드-초기화)에서 배웠다.

### DAO에서 쓰기: 순수 JDBC 방식을 MyBatis 방식으로

```java
public class MyBoardDAO {
    private final SqlSessionFactory sqlSessionFactory;

    public MyBoardDAO(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    public List<BoardDTO> selectAll() {
        List<BoardDTO> list = null;
        SqlSession session = sqlSessionFactory.openSession();
        try {
            list = session.selectList("mapper.BoardMapper.selectAll");   // namespace.id
        } finally {
            session.close();
        }
        return list;
    }

    public BoardDTO selectById(Long id) { return null; }   // 나중에 구현
}
```

```java
// Main
MyBoardDAO myBoardDAO = new MyBoardDAO(MyBatisConnectionFactory.getSqlSessionFactory());
List<BoardDTO> boardDTOS = myBoardDAO.selectAll();
for (BoardDTO dto : boardDTOS) {
    System.out.println("dto.toString() = " + dto.toString());
}
```

- 2주차의 `findAll()`([2-2](../week02-jdbc-mvc/2-2-mvc-dao-dto.md#2-dto와-dao-), 커넥션 얻기 → `PreparedStatement` → `while (rs.next())` → 자원 해제)이 `selectList` 한 줄로 줄었다.
- 💡 **참고:** `SqlSession`은 `Closeable`이므로 `try (SqlSession session = sqlSessionFactory.openSession()) { … }`로 써도 된다.

---

## 6. insert · update · delete와 트랜잭션

### 속성 (슬라이드 17)

```xml
<insert
        id="insertAuthor"
        parameterType="domain.blog.Author"
        flushCache="true"
        statementType="PREPARED"
        keyProperty=""
        keyColumn=""
        useGeneratedKeys=""
        timeout="20">

<update
        id="updateAuthor"
        parameterType="domain.blog.Author"
        flushCache="true"
        statementType="PREPARED"
        timeout="20">

<delete
        id="deleteAuthor"
        parameterType="domain.blog.Author"
        flushCache="true"
        statementType="PREPARED"
        timeout="20">
```

| 속성 | 뜻 |
|---|---|
| `flushCache` | true면 실행할 때마다 1차(로컬) · 2차 캐시를 비운다. insert/update/delete의 기본값은 true |
| `useGeneratedKeys` + `keyProperty` | (insert · update) DB가 만든 키(AUTO_INCREMENT)를 받아 파라미터 객체의 `keyProperty` 필드에 넣는다. |
| `keyColumn` | (insert · update) 생성된 키가 있는 테이블 컬럼 이름 |
| `statementType`, `timeout` | select와 같다. |

### INSERT 예제

```xml
<!-- board.xml -->
<insert id="insertBoard">
    INSERT INTO BOARD (title, writer, contents, regdate, hit)
    VALUES (#{title}, #{writer}, #{contents}, #{regdate}, #{hit})
</insert>
```

```java
// MyBoardDAO
public int insertPost(InsertBoardDTO insertBoardDTO) {
    SqlSession session = sqlSessionFactory.openSession();
    int affectedRows = 0;
    try {
        affectedRows = session.insert("mapper.BoardMapper.insertBoard", insertBoardDTO);
        session.commit();     // ★ 커밋해야 반영된다
    } finally {
        session.close();
    }
    return affectedRows;
}
```

- `#{title}`은 파라미터 객체의 `title` 프로퍼티(getter) 값을 꺼내 `PreparedStatement`의 `?`에 바인딩한다.
- ★ 📝 MyBatis도 내부적으로 JDBC를 쓰므로 세션도 커밋을 해야 한다. `openSession()`은 autoCommit이 false인 세션을 연다. 커밋 없이 `close()` 하면 변경은 롤백된다.
- 💡 **참고:** `#{}`는 `?` 바인딩(PreparedStatement)이라 SQL 인젝션에 안전하다. `${}`는 문자열을 SQL에 그대로 끼워 넣으므로(테이블 · 정렬 컬럼 이름 등) 사용자 입력에는 쓰지 않는다.

```java
// Main (슬라이드 19)
MyBoardDAO myBoardDAO = new MyBoardDAO(MyBatisConnectionFactory.getSqlSessionFactory());
InsertBoardDTO insertBoardDTO = InsertBoardDTO.builder()
        .title("mybatis insert")
        .writer("soo")
        .contents("mybatis contents")
        .regDate(LocalDateTime.now())
        .hit(0).build();
myBoardDAO.insertPost(insertBoardDTO);
```

- 📝 이 예제는 Lombok의 빌더 패턴(`builder()`)을 썼기 때문에 그대로 따라 하지 않는 것을 추천한다고 했다. 기본 생성자 + 세터로 만들면 된다.
- ⚠ **주의:** 빌더의 `.regDate(...)`로 보아 DTO의 필드는 `regDate`인데, 매퍼는 `#{regdate}`이다. MyBatis는 파라미터 프로퍼티 이름을 **대소문자까지 정확히** 찾는다. `regDate` 필드만 있는 객체에서 `regdate`를 꺼내면 `ReflectionException: There is no getter for property named 'regdate'`가 난다(MyBatis 3.5.19의 `MetaObject`로 확인). 매퍼를 `#{regDate}`로 고치거나 필드 이름을 맞춘다. (결과 매핑의 자동 매핑은 대소문자를 가리지 않으므로 SELECT 쪽과 헷갈리기 쉽다.)

### 트랜잭션 제어 메소드

```java
void commit()
void commit(boolean force)
void rollback()
void rollback(boolean force)
```

- 기본적으로 `commit()`과 `rollback()`은 MyBatis가 현재 `SqlSession`에서 **변경을 감지했을 때만** 실제로 실행된다. `insert`, `update`, `delete`를 호출하면 세션이 "변경됨"으로 표시된다.
- `commit(true)` / `rollback(true)`는 변경 감지와 상관없이 **강제로** 실행한다. 📝 "강제 커밋 boolean force". 예: `select`로 호출한 저장 프로시저가 데이터를 바꾼 경우처럼 MyBatis가 변경을 알 수 없을 때 쓴다.

```mermaid
flowchart TB
    A["SqlSession.commit()"] --> B["MyBatis Transaction.commit()"] --> C["JDBC Connection.commit()"] --> D[(DB commit)]
```

- ★ 결국 4주차의 `conn.commit()`이 호출된다. 여러 DAO 작업을 한 트랜잭션으로 묶으려면 4주차처럼 **같은 SqlSession**을 공유하고 마지막에 한 번 `commit()` 한다.

---

## 7. Mapper 인터페이스와 어노테이션

### XML 매퍼의 단점

- 장황하다(verbose).
- **타입 안전하지 않다**: `"mapper.BoardMapper.selectAll"` 같은 문자열 ID는 오타가 나도 컴파일러가 잡지 못한다.
- IDE의 자동 완성이나 단위 테스트 지원을 받기 어렵다.
- → 더 흔한 방법은 **Mapper 클래스**, 즉 `SqlSession` 메소드에 대응하는 메소드를 정의한 **인터페이스**를 쓰는 것이다.
- 인터페이스에는 메소드 선언만 있고 몸체가 없다(자바프로그래밍 [10-2 인터페이스](../../../computer-engineering/java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#2-인터페이스)). 몸체(실제 SQL 실행)는 MyBatis가 실행 중에 만들어 준다.

### 1단계: Mapper 인터페이스 정의 (`persistence.mapper` 패키지)

```java
public interface BoardMapper {
    String getAll = "SELECT * FROM BOARD";   // 인터페이스 필드는 자동으로 public static final

    @Select(getAll)
    @Results(id = "boardResultSet", value = {
            @Result(property = "id",       column = "ID"),
            @Result(property = "title",    column = "TITLE"),
            @Result(property = "writer",   column = "WRITER"),
            @Result(property = "contents", column = "CONTENTS"),
            @Result(property = "regdate",  column = "REGDATE"),
            @Result(property = "hit",      column = "HIT")
    })
    List<BoardDTO> getAll();
}
```

### 2단계: 팩토리에 매퍼 등록

```java
if (sqlSessionFactory == null) {
    sqlSessionFactory = new SqlSessionFactoryBuilder().build(reader, "development");
    Class<?>[] mappers = { BoardMapper.class };
    for (Class<?> mapper : mappers) {
        sqlSessionFactory.getConfiguration().addMapper(mapper);
    }
}
```

- 💡 **참고:** 설정 XML의 `<mappers>`에 `<mapper class="persistence.mapper.BoardMapper"/>`나 `<package name="persistence.mapper"/>`를 써서 등록해도 된다.

### 3단계: DAO에서 사용

```java
public List<BoardDTO> selectAllWithAnnotation() {
    try (SqlSession session = sqlSessionFactory.openSession()) {
        BoardMapper mapper = session.getMapper(BoardMapper.class);   // MyBatis가 구현체를 만들어 준다
        return mapper.getAll();
    }
}
```

```java
// Test
List<BoardDTO> boardDTOS = myBoardDAO.selectAllWithAnnotation();
boardDTOS.forEach(v -> System.out.println("v.toString() = " + v.toString()));
```

⚠ **주의:** 슬라이드 25의 `selectAllWithAnnotation()`은 `session.close()`를 하지 않는다. 세션을 닫지 않으면 풀의 커넥션이 반납되지 않아 결국 고갈된다. 위 코드처럼 try-with-resources로 닫는다.

### 어노테이션 정리

| 어노테이션 | 뜻 |
|---|---|
| `@Select`, `@Insert`, `@Update`, `@Delete` | 메소드에 SQL을 붙인다. |
| `@Result` | 컬럼 하나 ↔ 프로퍼티 하나의 매핑 |
| `@Results` | `@Result`의 목록. **세터 기반 매핑**. `id`를 붙이면 재사용할 수 있다. |
| `@ConstructorArgs` + `@Arg` | 결과를 모아 생성자 인자로 넘긴다. **생성자 기반 매핑** |
| `@ResultMap("id")` | 다른 곳에 정의한 `@Results`(또는 XML resultMap)를 재사용한다. 같이 있으면 `@Results` · `@ConstructorArgs`보다 우선한다. |
| `@Param("이름")` | 파라미터에 이름을 붙여 `#{이름}`으로 참조한다. 선택 사항. 자바와 SQL의 이름 규칙이 다를 때, 파라미터가 여러 개일 때 쓴다. |
| `@SelectKey` | insert 앞(뒤)에 값을 조회해 다시 쓴다. |
| `@SelectProvider` 등 | SQL 문자열을 만들어 주는 클래스를 지정한다(동적 SQL, 8절). |

```java
// 세터 기반: new User() 후 setId(), setFirstName() … 호출
@Results(id = "userResult", value = {
        @Result(property = "id", column = "uid", id = true),
        @Result(property = "firstName", column = "first_name"),
        @Result(property = "lastName", column = "last_name")
})
@Select("select * from users where id = #{id}")
User getUserById(Integer id);

// 생성자 기반: new Company(cid, name)으로 한 번에 생성
@Results(id = "companyResults")
@ConstructorArgs({
        @Arg(column = "cid", javaType = Integer.class, id = true),
        @Arg(column = "name", javaType = String.class)
})
@Select("select * from company where id = #{id}")
Company getCompanyById(Integer id);

// 재사용 + 파라미터 이름
@Select("SELECT * FROM BOARD WHERE BOARD_ID = #{id}")
@ResultMap("boardResultSet")
BoardDTO selectById(@Param("id") Long id);
```

📝 두 매핑 방식의 차이

| 방식 | 동작 | 특징 |
|---|---|---|
| `@Results` / `@Result` | "빈 상자 만든 뒤 하나씩 넣기": `new User()` → `setId(1)` → `setName("kim")` | 객체를 만든 뒤에도 세터로 값이 바뀔 수 있다. |
| `@ConstructorArgs` / `@Arg` | "조립할 때 처음부터 완성하기": `new User(1, "kim")` | 세터가 없어도 되므로 **불변 객체**(예: `record`)를 만들 수 있다. |

### @SelectKey

- 언제 쓰나
  - PK에 AUTO_INCREMENT가 **없을 때** 다음 PK 값을 계산해 insert 앞에서 넣는다(`before = true`).
  - AUTO_INCREMENT PK 테이블에 insert한 **뒤** 새로 생긴 PK를 받아 쓴다(`before = false`).
  - 시퀀스 번호 관리
- 속성: `statement`(실행할 SQL), `keyProperty`(새 값으로 **갱신될** 파라미터 객체의 프로퍼티), `resultType`(keyProperty의 자바 타입), `before`(insert 전/후)
- `@Insert`, `@InsertProvider`, `@Update`, `@UpdateProvider`와 함께 쓸 수 있다.

```java
@Insert("INSERT INTO board(title, writer, contents) VALUES (#{title}, #{writer}, #{contents})")
@SelectKey(statement = "SELECT LAST_INSERT_ID()", keyProperty = "id",
           resultType = Long.class, before = false)
int insert(BoardDTO board);   // 실행 후 board.getId()에 새 PK가 들어 있다
```

(위 `@SelectKey` 예는 슬라이드의 속성 설명을 코드로 옮긴 것이다.)

---

## 8. 동적 SQL: @SelectProvider

검색 조건(제목, 작성자 등)이 들어올 수도 있고 안 들어올 수도 있는 **검색 기능**에서는 조건에 따라 `WHERE` 절이 바뀌어야 한다. `@SelectProvider`, `@UpdateProvider`, `@InsertProvider`, `@DeleteProvider`는 **SQL 문자열을 만들어 주는 클래스**를 지정한다.

```java
public interface BoardMapper {
    @Select("SELECT * FROM board WHERE id = #{id}")
    BoardDTO selectById(int id);

    @SelectProvider(type = BoardSqlProvider.class, method = "search")
    List<BoardDTO> search(@Param("title") String title,
                          @Param("writer") String writer);
}
```

```java
public class BoardSqlProvider {
    // 슬라이드는 search(String title, String writer): @Param이 없으면 실행 시 오류(아래 주의)
    public String search(@Param("title") String title, @Param("writer") String writer) {
        SQL sql = new SQL()            // org.apache.ibatis.jdbc.SQL: MyBatis의 SQL 빌더
                .SELECT("*")
                .FROM("board");
        if (title != null) {
            sql.WHERE("title LIKE CONCAT('%', #{title}, '%')");
        }
        if (writer != null) {
            sql.WHERE("writer = #{writer}");
        }
        return sql.toString();
    }
}
```

SQL 빌더가 만드는 문자열을 직접 출력해 보면 다음과 같다(MyBatis 3.5.19로 실행).

```
[둘 다 null]
SELECT *
FROM board
[title만]
SELECT *
FROM board
WHERE (title LIKE CONCAT('%', #{title}, '%'))
[둘 다]
SELECT *
FROM board
WHERE (title LIKE CONCAT('%', #{title}, '%') AND writer = #{writer})
```

- `WHERE()`를 여러 번 부르면 빌더가 알아서 `AND`로 잇는다. 조건이 하나도 없으면 `WHERE`가 아예 붙지 않는다. 문자열을 직접 이어 붙일 때 생기는 "`WHERE AND …`" 같은 실수가 없다.
- 반환한 문자열 안의 `#{title}`은 그대로 `?` 바인딩된다. 사용자 입력을 문자열에 직접 붙이지 않으므로 안전하다.
- `LIKE CONCAT('%', #{title}, '%')`는 "제목에 title이 포함된" 검색이다.
- ⚠ **주의:** 슬라이드 29의 Provider 메소드 `search(String title, String writer)`에는 `@Param`이 없다. Mapper 메소드의 파라미터가 여러 개이면 MyBatis는 Provider 메소드의 **파라미터 이름**으로 값을 찾아 넘기는데, 자바는 기본 컴파일에서 파라미터 이름을 남기지 않아 이름이 `arg0`, `arg1`이 된다. 그래서 그대로 실행하면 `BindingException: Parameter 'arg0' not found. Available parameters are [writer, title, param1, param2]`가 난다(MyBatis 3.5.19로 SQL을 만들어 보며 확인). 위 코드처럼 Provider 메소드에도 `@Param`을 붙이거나, 컴파일러 옵션 `-parameters`를 켜면(Gradle: `tasks.withType(JavaCompile) { options.compilerArgs << '-parameters' }`) 위 출력처럼 정상 동작한다.
- ⚠ **주의:** 슬라이드 28은 `WHERE BOARD_ID = #{id}`, 슬라이드 29는 `WHERE id = #{id}`로 같은 테이블의 PK 컬럼 이름이 다르다. 자기 테이블의 실제 컬럼 이름에 맞춰 쓴다.
- ★ 팀 프로젝트에서는 **프로젝트 검색(카테고리 · 진행/마감 필터 + 정렬)의 동적 쿼리를 반드시 MyBatis로** 작성해야 한다(XML 기반 / 자바 API 기반은 팀이 결정).
- 💡 **참고:** XML 매퍼에서는 `<where>`, `<if test="title != null">`, `<choose>`, `<foreach>` 태그로 같은 일을 한다.

---

## 종합 연습문제

### 문제 1. MyBatis 커밋 · 매핑 · JDBC 비교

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

① `openSession()`은 `autoCommit`이 **false**인 세션을 연다. 커밋 없이 `close()`하면 롤백된다. `insert` 뒤에 **`session.commit()`** 을 호출한다.
② 이름이 다르므로 **`resultMap`** 으로 `column="reg_date"`와 `property="regDate"`를 직접 매핑한다. (`resultType`과 `resultMap` 중 **하나만** 쓴다.)
③ 결과를 DTO로 **자동 매핑**, `#{이름}`으로 **파라미터 바인딩**, 자원 해제를 `session.close()` 하나로, `SQLException`을 언체크 예외(`PersistenceException`)로 전환, SQL을 XML · 어노테이션에 **모아 관리** 중 세 가지

</details>

<details><summary><b>풀이 보기</b></summary>

**① 왜 반영되지 않았나**

| 순서 | 일 |
|:-:|---|
| 1 | `openSession()` → `autoCommit = false`인 세션(= `conn.setAutoCommit(false)`) |
| 2 | `session.insert(...)` → INSERT 실행, 아직 커밋 전 |
| 3 | try-with-resources가 `session.close()` → 커밋되지 않은 변경은 **롤백** |

- 해결: `session.insert(...);` 다음 줄에 `session.commit();`을 넣는다. 트랜잭션으로 묶을 필요가 없을 때는 `openSession(true)`로 auto-commit 세션을 열 수도 있다.

**⚡ 헷갈리는 기본값 짝 (JDBC vs MyBatis)**

| 대상 | 기본값 | 반대로 바꾸려면 |
|---|---|---|
| JDBC `Connection` | `autoCommit = true` | `conn.setAutoCommit(false)` |
| MyBatis `openSession()` | `autoCommit = false` | `openSession(true)` |

**② `resultType`과 `resultMap`**

```xml
<!-- 이름이 같을 때: resultType 하나로 자동 매핑 -->
<select id="list" resultType="BoardDTO">SELECT * FROM board</select>

<!-- 이름이 다를 때: resultMap으로 직접 연결 -->
<resultMap id="boardMap" type="BoardDTO">
  <result column="reg_date" property="regDate"/>
</resultMap>
<select id="list" resultMap="boardMap">SELECT * FROM board</select>
```

- 대안으로 SQL에서 `SELECT reg_date AS regDate`처럼 별칭을 주거나, 설정에 `mapUnderscoreToCamelCase=true`를 켜면 `resultType`으로도 매핑된다.

**③** JDBC에서 직접 하던 `pstmt.setString(1, …)`, `rs.getString(…)`으로 DTO 채우기, `rs · pstmt · conn` 역순 닫기, `SQLException` 처리를 MyBatis가 대신한다. MyBatis도 내부적으로 JDBC를 쓰므로 여러 DAO 작업을 묶으려면 **같은 `SqlSession`** 을 공유하고 마지막에 한 번 커밋한다.

</details>

### 문제 2. O / X 함정 확인

> 1. MyBatis의 `openSession()`을 인자 없이 호출하면 `autoCommit`이 `true`인 세션을 연다.
> 2. `mybatis-config.xml`에서는 `<environments>`를 `<typeAliases>`보다 앞에 적을 수 있다.
> 3. `@SelectProvider`의 Mapper 메소드 파라미터가 여러 개일 때, Provider 메소드에도 `@Param`을 붙이지 않으면 `BindingException`이 날 수 있다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 | 3 |
|:-:|:-:|:-:|
| **X** | **X** | **O** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | `openSession()`은 트랜잭션 관리를 위해 `autoCommit = false`인 세션을 연다. | `openSession()`은 `autoCommit`이 **false**이므로 `INSERT`/`UPDATE`/`DELETE` 뒤 `session.commit()`이 필요하다. |
| 2 | X | DTD가 `properties → settings → typeAliases → … → environments → mappers` 순서를 강제한다. | 설정 XML은 정해진 **요소 순서**를 지켜야 한다(URL의 `&`도 `&amp;`로 표기). |
| 3 | O | 기본 컴파일에서는 파라미터 이름이 `arg0`, `arg1`로 바뀌므로 Provider 메소드에도 `@Param`을 붙이거나 `-parameters` 옵션을 켜야 한다. | |

</details>

---

[🏠 5주차 학습 가이드](README.md) · 다음 주차: [6주차 네트워크 프로그래밍 개요와 소켓 기초 ▶](../week06-socket-overview/README.md)
