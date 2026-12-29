# 4. 실전 모의고사

[🏠 기말 대비 목록](README.md) · [◀ 3. 데이터 경계 · 옵션 · 쓰레드](3-boundary-options-thread.md)

---

1\~3번 문서와 팀 프로젝트에서 다룬 **DB 프로그래밍(1\~5주차)** 과 **네트워크 프로그래밍(6\~12주차)** 전 범위를 한 세트로 모았다. **Ⅰ. O / X → Ⅱ. 코드 · 빈칸 · 단답 → Ⅲ. 서술 · 설계** 순으로 시간을 재고(권장 50분) 먼저 모두 푼 뒤 정답을 맞춰 본다.

## 문제지

### Ⅰ. O / X (각 1점)

1. JDBC 4.0 이상에서는 `Class.forName()`으로 드라이버를 명시적으로 로드하지 않아도 자동으로 등록된다.
2. 커넥션 풀(DBCP)에서 빌린 `Connection`은 연결을 재사용해야 하므로 사용이 끝나도 `close()`를 호출하면 안 된다.
3. JDBC에서 새로 얻은 `Connection`의 기본 `autoCommit` 설정은 `false`이다.
4. MyBatis에서 `sqlSessionFactory.openSession()`을 인자 없이 호출하면 `autoCommit`이 `false`이므로, `INSERT` · `UPDATE` · `DELETE` 뒤에는 `session.commit()`을 호출해야 DB에 반영된다.
5. 자바의 `ServerSocket` 클래스에는 C/C++의 `listen()`에 해당하는 `listen()` 메소드가 별도로 존재한다.
6. TCP 서버에 클라이언트 5명이 동시에 접속해 통신 중이면, 서버 측에는 대기 소켓 1개와 통신 소켓 5개로 총 6개의 소켓이 열려 있다.
7. Connected UDP에서 `DatagramSocket.connect()`를 호출할 때 존재하지 않는 IP나 닫힌 포트를 넣으면 즉시 `ConnectException`이 발생한다.
8. TCP 소켓에서 `shutdownInput()`을 호출하면 상대방에게 FIN 패킷이 전송된다.
9. `Socket.isConnected()`는 현재 상대방과 네트워크 연결이 살아 있는지 실시간으로 확인하여 반환한다.
10. 자바에서 `Thread`의 `start()` 대신 `run()`을 직접 호출하면 새 쓰레드가 생성되지 않고 현재 쓰레드에서 일반 메소드처럼 실행된다.

---

### Ⅱ. 단답 · 빈칸 · 코드 추적

11. 다음 코드의 출력 결과를 순서대로 쓰라. (`Res`는 생성 시 `open 이름`, `close()` 시 `close 이름`을 출력하는 `AutoCloseable` 클래스이다.)

    ```java
    try (Res a = new Res("Conn"); Res b = new Res("Pstmt"); Res c = new Res("Rs")) {
        System.out.println("exec");
    }
    ```

12. JDBC `PreparedStatement`로 회원을 조회하는 코드의 빈칸 ①\~④를 채우라.

    ```java
    String sql = "SELECT id, name FROM member WHERE id = ①";
    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.②(1, "user1");
        try (ResultSet rs = pstmt.③()) {
            if (rs.④()) {
                System.out.println(rs.getString("name"));
            }
        }
    }
    ```

13. 커넥션 풀(DBCP)의 4가지 핵심 크기 속성(`initialSize`, `maxTotal`, `maxIdle`, `minIdle`)이 지켜야 할 대소 관계 2가지와 권장 설정 1가지를 쓰라.

14. 다음 문자열 `"가나다A"`에 대해 ① 자바 `s.length()` 값과 ② UTF-8로 인코딩한 바이트 배열의 길이(`s.getBytes(StandardCharsets.UTF_8).length`)를 각각 구하고, TLV 패킷의 `LENGTH` 필드에 어느 값을 넣어야 하는지 쓰라.

15. 소켓에서 상대방이 정상적으로 연결을 종료(FIN 전송)했을 때 다음 세 메소드의 반환값 또는 발생하는 예외를 각각 쓰라.
    (가) `InputStream.read()`  (나) `BufferedReader.readLine()`  (다) `DataInputStream.readFully(buf)`

16. 포트 번호 16비트 범위(0\~65535)를 세 구간으로 나누어 각각의 이름과 숫자 범위를 쓰라.

17. TCP 3-way 핸드셰이크를 수행하는 주체는 누구이며, 연결 과정 중 운영체제 커널이 관리하는 두 큐(**① 진행 중 큐**, **② 완료 후 `accept()` 대기 큐**)의 이름을 각각 쓰라.

18. 다음 각 상황에 맞는 소켓 옵션 이름과 설정값(또는 핵심 동작)을 쓰라.
    (가) 실시간 게임에서 Nagle 알고리즘을 꺼서 작은 패킷을 즉시 전송하고 싶다.
    (나) 서버를 재시작했을 때 `TIME_WAIT` 상태의 포트를 즉시 다시 바인딩하고 싶다.
    (다) `read()`나 `accept()`가 지정된 시간 이상 응답이 없으면 `SocketTimeoutException`을 발생시키고 싶다.
    (라) `close()` 시 남은 데이터를 버리고 `RST`를 보내 즉시 연결을 끊고 싶다.

19. 소켓 옵션을 설정해야 하는 올바른 시점을 각각 쓰라.
    (가) 클라이언트 `Socket`  (나) 서버 대기 `ServerSocket`  (다) 서버 통신 `Socket`

20. JVM 메모리 영역(**Stack · Heap · Method**) 중 멀티쓰레드 환경에서 **쓰레드마다 따로 가지는 영역**과 **모든 쓰레드가 공유하여 동기화 대상이 되는 영역**을 구분해 쓰라.

---

### Ⅲ. 서술 · 설계

21. **트랜잭션 경계 설계**: 서포터가 리워드를 후원할 때 ① `funding` 테이블에 `INSERT`하고, ② `reward` 테이블의 잔여 수량을 `UPDATE`해야 한다. 두 작업을 각각 `FundingDAO`와 `RewardDAO`가 담당할 때, 각 DAO가 내부에서 `ds.getConnection()`을 따로 호출하면 어떤 문제가 생기며 어떻게 고쳐야 하는지 설명하라.

22. **TCP 데이터 경계와 TLV**: 송신 측이 `out.write("Hello".getBytes())`와 `out.write("World".getBytes())`를 두 번 호출했을 때, 수신 측이 `read()` 한 번으로 `"HelloWorld"`를 받을 수 있는 이유를 설명하고, TLV(Type-Length-Value) 방식이 이를 어떻게 해결하는지(수신 측 읽기 절차 포함) 설명하라.

23. **Half-Close가 필요한 이유**: 클라이언트가 요청 파일을 서버로 모두 보낸 뒤, 서버로부터 처리 결과 응답을 받아야 하는 상황이다. 이때 클라이언트가 `socket.close()` 대신 `socket.shutdownOutput()`을 호출해야 하는 이유를 TCP `FIN`과 입출력 스트림 관점에서 설명하라.

24. **`synchronized`와 객체 락**: 아래 코드에서 두 쓰레드 `t1`, `t2`가 동시에 `inc()`를 10,000번씩 호출한다. 이 코드가 기대값 `20000`을 보장하는지 판단하고, 이유와 올바른 수정 방법을 쓰라.

    ```java
    class Counter {
        static int count = 0;
        synchronized void inc() {
            count++;
        }
    }
    // main:
    Thread t1 = new Thread(() -> { Counter c1 = new Counter(); for (int i = 0; i < 10000; i++) c1.inc(); });
    Thread t2 = new Thread(() -> { Counter c2 = new Counter(); for (int i = 0; i < 10000; i++) c2.inc(); });
    t1.start(); t2.start();
    t1.join();  t2.join();
    ```

---

## 정답 · 풀이

<details><summary><b>Ⅰ. O / X 정답 · 풀이 (1 ~ 10번)</b></summary>

| 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| **O** | **X** | **X** | **O** | **X** | **O** | **X** | **X** | **X** | **O** |

| # | 답 | 근거 | 바른 문장 (X일 때) | 복습 |
|:-:|:-:|---|---|---|
| 1 | O | JDBC 4.0부터 드라이버 jar 안의 등록 정보를 `ServiceLoader`가 읽어 자동으로 등록한다. | | [1부 문제 1](1-db-programming.md#문제-1-jdbc-절차와-자원-해제) |
| 2 | X | 풀에서 빌린 `Connection`의 `close()`는 TCP 연결을 끊지 않고 **풀에 반납(Active → Idle)** 한다. 부르지 않으면 Active가 줄지 않아 풀이 고갈된다. | 풀에서 빌린 `Connection`도 다 쓰면 **반드시 `close()`** 해서 반납한다. | [1부 문제 4](1-db-programming.md#문제-4-커넥션-풀-설정) |
| 3 | X | JDBC는 SQL 한 문장마다 바로 커밋하는 것이 기본이다. 여러 SQL을 묶으려면 `setAutoCommit(false)`를 직접 호출한다. | JDBC `Connection`의 기본값은 **`autoCommit = true`** 이다. | [1부 문제 6](1-db-programming.md#문제-6-jdbc-트랜잭션-코드) |
| 4 | O | MyBatis는 반대로 `openSession()`의 기본이 `autoCommit = false`이다. `commit()` 없이 `close()`하면 변경이 롤백된다. `openSession(true)`이면 자동 커밋 | | [1부 문제 8](1-db-programming.md#문제-8-mybatis) |
| 5 | X | 자바는 C의 `socket()` · `bind()` · `listen()`을 `new ServerSocket(port)` 하나(또는 `bind()`)에 묶었다. 대기 큐 크기는 생성자의 `queueLimit`으로 준다. | 자바 `ServerSocket`에는 `listen()`이 **없고**, 생성자 · `bind()`가 `listen()`까지 한다. | [2부 문제 5](2-socket-basics.md#문제-5-tcp-서버-소켓) |
| 6 | O | 대기 소켓은 연결을 받기만 하고, `accept()`가 연결마다 통신 소켓을 새로 만든다 → **N + 1** = 5 + 1 | | [2부 문제 5](2-socket-basics.md#문제-5-tcp-서버-소켓) |
| 7 | X | UDP에는 연결 과정이 없다. `connect()`는 상대 주소를 소켓에 **기록만** 하므로 주소가 틀려도 그 자리에서 알 수 없다. | Connected UDP의 `connect()`는 잘못된 주소를 넣어도 **오류가 나지 않는다**. | [2부 문제 8](2-socket-basics.md#문제-8-tcp와-udp-프로그래밍) |
| 8 | X | 입력을 닫는 것은 내 쪽 결정이라 상대에게 보낼 세그먼트가 없다. | FIN을 보내는 것은 **`shutdownOutput()`** · `close()`이다. | [3부 문제 4](3-boundary-options-thread.md#문제-4-소켓-종료와-half-close) |
| 9 | X | `isConnected()`는 이 소켓이 연결된 **적이 있는지**(이력)를 돌려준다. 상대가 끊어도 `true`로 남는다. | 상대의 종료는 `read()`의 **−1 · null · 예외**로 안다. | [3부 문제 4](3-boundary-options-thread.md#문제-4-소켓-종료와-half-close) |
| 10 | O | `start()`만이 JVM에게 새 쓰레드(새 Stack)를 만들게 한다. `run()`을 직접 부르면 main의 Stack에서 일반 메소드로 실행된다. | | [3부 문제 7](3-boundary-options-thread.md#문제-7-쓰레드-기초) |

**⚡ 헷갈리는 기본값 짝**

| 대상 | 기본값 | 반대로 바꾸려면 |
|---|---|---|
| JDBC `Connection` | `autoCommit = true` | `conn.setAutoCommit(false)` |
| MyBatis `openSession()` | `autoCommit = false` | `openSession(true)` |
| TCP_NODELAY | false (Nagle **켬**) | `setTcpNoDelay(true)` |
| SO_TIMEOUT | 0 (**무한** 대기) | `setSoTimeout(ms)` |

</details>

<details><summary><b>Ⅱ. 단답 · 빈칸 · 코드 추적 정답 · 풀이 (11 ~ 20번)</b></summary>

**11.**

```text
open Conn
open Pstmt
open Rs
exec
close Rs
close Pstmt
close Conn
```

| 단계 | 출력 | 이유 |
|:-:|---|---|
| 1 \~ 3 | `open Conn` → `open Pstmt` → `open Rs` | 괄호 안 자원은 **선언 순서대로** 만든다 |
| 4 | `exec` | 블록 본문 실행 |
| 5 \~ 7 | `close Rs` → `close Pstmt` → `close Conn` | 블록이 끝나면 **선언의 역순**으로 `close()` |

- 역순인 이유: 뒤에 만든 자원이 앞의 자원에 기대어 있다. `ResultSet`은 `PreparedStatement`로, `PreparedStatement`는 `Connection`으로 만들었으므로 의존하는 쪽부터 닫는다.
- 본문에서 예외가 나도 같은 역순으로 세 개 모두 `close()`한 뒤 `catch`로 넘어간다. 그래서 `finally`에 `close()`를 직접 쓸 필요가 없다.

**12.** ① `?`  ② `setString`  ③ `executeQuery`  ④ `next`

| 빈칸 | 답 | 판단 근거 |
|:-:|---|---|
| ① | `?` | 값이 들어갈 자리는 **자리 표시자**로 둔다. 따옴표로 감싸지 않는다(`'?'`는 문자 그대로가 됨) |
| ② | `setString` | 넣는 값 `"user1"`이 문자열이다. 첫 인자 `1`은 첫 번째 `?`(번호는 **1부터**) |
| ③ | `executeQuery` | `SELECT`는 결과 표를 돌려받으므로 `ResultSet`을 반환하는 메소드 |
| ④ | `next` | 커서는 처음에 첫 행 **앞**에 있다. `next()`가 다음 행으로 옮기고 행이 있으면 `true` |

- 결과가 한 행이면 `if (rs.next())`, 여러 행이면 `while (rs.next())`로 읽는다.
- 값을 SQL 문자열에 이어 붙이지 않고 `setXxx()`로 넣으므로 SQL 인젝션이 막힌다.

**13.**

- 대소 관계: **`maxTotal ≥ initialSize`**, **`maxIdle ≥ minIdle`** (또한 `maxTotal ≥ maxIdle`)
- 권장 설정: **`maxTotal = maxIdle`**

| 속성 | 의미 | 관계가 깨지면 |
|---|---|---|
| `initialSize` | 풀을 만들 때 미리 여는 수 | `maxTotal`보다 크면 최대보다 많이 만들라는 모순 |
| `maxTotal` | 동시에 빌려줄 수 있는 최대 수 (Active + Idle) | |
| `maxIdle` | 반납 후 쉬고 있을 수 있는 최대 수. 넘으면 반납할 때 닫음 | `minIdle`보다 작으면 최소 유지 수를 지킬 수 없음 |
| `minIdle` | 쉬고 있게 유지하는 최소 수 | |

- 권장 이유: `maxTotal = 15`, `maxIdle = 10`이면 15개를 다 쓰고 반납할 때 11\~15번째는 Idle이 꽉 차 **닫힌다**. 다시 몰리면 또 만들어야 하므로 생성 · 삭제가 반복된다. 둘을 같게 하면 만든 커넥션을 버리지 않는다.

**14.**

- ① `s.length()` = **4** (문자 개수)
- ② UTF-8 바이트 길이 = **10**
- `LENGTH`에는 **바이트 수 10**을 넣는다.

| 문자 | 가 | 나 | 다 | A | 합 |
|---|:-:|:-:|:-:|:-:|:-:|
| `length()` 기여 | 1 | 1 | 1 | 1 | **4** |
| UTF-8 바이트 | `EA B0 80` | `EB 82 98` | `EB 8B A4` | `41` | |
| 바이트 수 | 3 | 3 | 3 | 1 | **10** |

- ⚡ UTF-8 바이트 수 = 한글 글자 수 × 3 + 영문 · 숫자 글자 수 × 1 = 3 × 3 + 1 = 10
- 문자 수 4를 넣으면 수신자는 4바이트(`EA B0 80 EB`)만 읽는다. "가"까지만 읽히고 "나"의 첫 바이트가 잘려 깨지며, 남은 6바이트는 다음 메시지의 헤더로 잘못 해석된다.

**15.**

| 상대의 종료 | (가) `read()` | (나) `readLine()` | (다) `readFully(buf)` |
|---|:-:|:-:|:-:|
| 정상 (FIN) | **−1** | **`null`** | **`EOFException`** |
| 비정상 (RST) | `SocketException` | `SocketException` | `SocketException` |

- (가) · (나)는 "더 없음"을 **특별한 반환값**으로 알린다. (다)는 정해진 길이를 **다 채워야** 하는 메소드라 채우지 못하고 끝나면 예외로 알린다(`readInt()`도 같다).

**16.**

| 구간 | 포트 번호 | 쓰임 |
|---|---|---|
| 잘 알려진 포트 (Well-known) | `0 ~ 1023` | 표준 서버 (HTTP 80, HTTPS 443, SSH 22) |
| 등록된 포트 (Registered) | `1024 ~ 49151` | 응용 서버 (MySQL 3306, 수업 · 프로젝트 서버) |
| 동적 · 사설 포트 (Dynamic / Ephemeral) | `49152 ~ 65535` | 클라이언트의 임시 포트 (운영체제가 배정) |

- ⚡ 1024 = 2<sup>10</sup>, 49152 = 65536 × 3/4 (= 0xC000, 상위 2비트가 `11`). 각 구간의 끝은 다음 구간의 시작 − 1이다.

**17.**

- 수행 주체: **운영체제(커널 TCP 스택)**
- ① **SYN 큐**  ② **accept 큐** (크기 = `queueLimit`)

| 단계 | 클라이언트 | 서버 운영체제 | 서버 응용 |
|:-:|---|---|---|
| 1 | SYN 보냄 | SYN 받음 → **SYN 큐**에 넣고 SYN+ACK | 다른 일을 해도 됨 |
| 2 | SYN+ACK 받고 ACK → `new Socket()` 리턴 | ACK 받음 → 핸드셰이크 완료 → **accept 큐**로 옮김 | |
| 3 | | | `accept()`가 accept 큐에서 **하나 꺼내** 통신 소켓 반환 |

- 응용이 `accept()`를 부르지 않아도 핸드셰이크는 끝난다. `accept()`는 핸드셰이크를 하는 것이 아니라 완료된 연결을 꺼낼 뿐이다.

**18.**

| | 옵션 | 설정 | 핵심 동작 |
|:-:|---|---|---|
| (가) | **TCP_NODELAY** | `setTcpNoDelay(true)` | Nagle을 꺼서 작은 데이터도 모으지 않고 즉시 전송 |
| (나) | **SO_REUSEADDR** | `setReuseAddress(true)` | TIME_WAIT(2 × MSL) 중인 포트에도 bind 허용 |
| (다) | **SO_TIMEOUT** | `setSoTimeout(ms)` | 시간이 지나면 `SocketTimeoutException` (0이면 무한 대기) |
| (라) | **SO_LINGER** | `setSoLinger(true, 0)` | 송신 버퍼를 버리고 FIN 대신 **RST** |

- ⚡ 핵심어로 고른다: 즉시 · 실시간 → NODELAY, 재시작 · TIME_WAIT → REUSEADDR, 제한 시간 → TIMEOUT, 강제 종료 · RST → LINGER

**19.**

| | 소켓 | 시점 | 이유 |
|:-:|---|---|---|
| (가) | 클라이언트 `Socket` | 빈 `new Socket()` 후 **`connect()` 전** | `connect()`가 핸드셰이크를 하며 버퍼 크기 등을 상대와 주고받음 |
| (나) | 서버 대기 `ServerSocket` | 빈 `new ServerSocket()` 후 **`bind()` 전** | SO_REUSEADDR는 bind할 때 검사됨 |
| (다) | 서버 통신 `Socket` | **`accept()` 반환 직후** | 통신 소켓은 `accept()`가 만들어 주므로 그 전에는 대상이 없음 |

- ⚠ `new Socket(host, port)`처럼 주소를 주는 생성자는 만들면서 바로 연결하므로, 연결 전에 정해야 하는 옵션을 넣을 틈이 없다.

**20.**

| 영역 | 저장하는 것 | 쓰레드마다 따로 / 공유 |
|---|---|---|
| **Stack** | 지역 변수, 매개변수, 메소드 호출 프레임 | **따로** |
| **Heap** | `new`로 만든 객체와 인스턴스 필드 | **공유** → 동기화 대상 |
| **Method** | 클래스 정보, `static` 필드 | **공유** → 동기화 대상 |

- 24번의 `static int count`는 Method 영역에 하나뿐이라 두 쓰레드가 공유한다. 이 구분이 24번 판단의 출발점이다.

</details>

<details><summary><b>Ⅲ. 서술 · 설계 정답 · 풀이 (21 ~ 24번)</b></summary>

**21. 트랜잭션 경계 설계**

- **문제점**: 트랜잭션은 **커넥션 단위**로 묶인다. 두 DAO가 각자 `Connection`을 얻으면 서로 다른 트랜잭션이 되므로, ① `INSERT`가 이미 커밋된 뒤 ② `UPDATE`가 실패해도 ①을 롤백할 수 없어 데이터가 어긋난다.
- **해결책**: **Service 계층**에서 커넥션을 하나만 빌려 `setAutoCommit(false)`로 두고, **같은 `conn`을 두 DAO 메소드에 넘긴다**. 모두 성공하면 `commit()`, 예외면 `rollback()`, 끝나면 `close()`로 풀에 반납한다.

**실패하는 흐름 비교** (잔여 수량 0인 리워드에 후원)

| 단계 | 각 DAO가 따로 연결 | Service가 연결 하나를 넘김 |
|:-:|---|---|
| 1 | FundingDAO: conn A로 `INSERT` → autoCommit이라 **즉시 커밋** | `INSERT` (아직 커밋 안 됨) |
| 2 | RewardDAO: conn B로 `UPDATE` → 수량 부족으로 실패 | `UPDATE` 실패 → 예외 |
| 3 | conn B만 롤백 가능, conn A의 `INSERT`는 **이미 반영** | `rollback()` → `INSERT`까지 **함께 취소** |
| 결과 | 수량은 그대로인데 후원 기록만 남음 (원자성 위반) | 아무 일도 없었던 상태 |

```java
public void fund(Funding f, long rewardId) throws SQLException {
    try (Connection conn = ds.getConnection()) {
        conn.setAutoCommit(false);              // 트랜잭션 시작
        try {
            fundingDAO.insert(conn, f);          // 같은 conn
            rewardDAO.decreaseStock(conn, rewardId);  // 같은 conn
            conn.commit();                       // 둘 다 성공
        } catch (SQLException e) {
            conn.rollback();                     // 하나라도 실패하면 모두 취소
            throw e;
        } finally {
            conn.setAutoCommit(true);            // 풀에 돌려줄 때 기본값으로 복구
        }
    }                                            // close() = 풀에 반납
}
```

- 두 서포터가 동시에 마지막 1개를 신청하는 문제는 이 트랜잭션 안에서 `SELECT … FOR UPDATE`로 리워드 행을 잠가 막는다([3부 문제 9](3-boundary-options-thread.md#문제-9-멀티쓰레드-서버)).

**22. TCP 데이터 경계와 TLV**

- **이유**: TCP는 **데이터 경계가 없는 바이트 스트림**이다. `write()` 두 번의 바이트는 송신 버퍼와 수신 버퍼에 경계 없이 이어져 쌓이고, `read()`는 그 순간 버퍼에 있는 만큼을 가져오므로 `"HelloWorld"`를 한꺼번에 읽을 수 있다.
- **TLV 해결 방식**: 메시지마다 **고정 길이 헤더(TYPE, LENGTH)** 뒤에 **가변 길이 본문(VALUE)** 을 붙인다. 수신자는 헤더를 먼저 읽어 길이를 알고, 정확히 그 길이만큼 읽어 경계를 되살린다.

**바이트 흐름 비교** (프로젝트 형식: TYPE 1바이트, LENGTH 2바이트 기준)

```text
경계 없음   송신: write("Hello") write("World")
            수신 버퍼: [H e l l o W o r l d]          → read() 한 번에 "HelloWorld"

TLV        송신: [01 | 00 05 | H e l l o] [01 | 00 05 | W o r l d]
            수신 버퍼: [01 00 05 H e l l o 01 00 05 W o r l d]
                         └ 헤더 3 ┘└ 5바이트 ┘└ 헤더 3 ┘└ 5바이트 ┘
```

| 단계 | 수신 코드 | 읽는 바이트 | 결과 |
|:-:|---|---|---|
| 1 | `int type = in.readUnsignedByte();` | `01` | TYPE = 1 |
| 2 | `int len = in.readUnsignedShort();` | `00 05` | LENGTH = 5 |
| 3 | `byte[] v = new byte[len]; in.readFully(v);` | `48 65 6C 6C 6F` | `"Hello"` |
| 4 | 1로 돌아감 | `01` `00 05` `57 6F 72 6C 64` | `"World"` |

- 3단계에서 `read(v)`를 쓰면 버퍼에 있는 만큼만 읽어 5바이트를 못 채울 수 있다. `readFully()`는 다 채울 때까지 기다린다.
- 헤더가 **고정 길이**라는 점이 핵심이다. 헤더 크기를 미리 알기 때문에 어디까지가 헤더인지 헷갈리지 않는다.

**23. Half-Close가 필요한 이유**

- `close()`는 출력과 **입력을 모두** 닫는다. 서버의 응답이 클라이언트 TCP 버퍼에 도착해도 응용이 `read()`할 스트림이 없어 받지 못한다.
- `shutdownOutput()`은 **출력만 닫고 FIN**을 보내 "요청이 끝났다(EOF)"를 알린다. **입력은 살아 있으므로** 응답을 끝까지 읽은 뒤 `close()`한다.

| 단계 | `close()`를 쓴 경우 | `shutdownOutput()`을 쓴 경우 |
|:-:|---|---|
| 1 | 파일 전송 후 `close()` → FIN, **입력 · 출력 모두 닫힘** | 파일 전송 후 `shutdownOutput()` → FIN, **출력만** 닫힘 |
| 2 | 서버 `read()` = −1 → 파일 끝을 앎 | 서버 `read()` = −1 → 파일 끝을 앎 |
| 3 | 서버가 응답 `write()` | 서버가 응답 `write()` |
| 4 | 클라이언트는 읽을 스트림이 없음 → **응답 유실** (닫힌 소켓에 온 데이터로 RST가 갈 수 있음) | 클라이언트 `read()`로 응답 수신 |
| 5 | | 클라이언트 `close()` |

- 왜 FIN이 꼭 필요한가: 서버는 파일이 **어디서 끝나는지** 알아야 응답을 보낼 수 있다. 파일 길이를 미리 보내지 않는 방식에서는 FIN(`read()` = −1)이 그 신호이다.

**24. `synchronized`와 객체 락**

- **보장 여부**: **보장하지 않는다**. 실행할 때마다 20000보다 작은 값이 나올 수 있다.
- **이유**: 인스턴스 메소드의 `synchronized`는 **`this` 객체의 락**을 잡는다. `t1`은 `c1`의 락을, `t2`는 `c2`의 락을 잡으므로 서로 기다리지 않는다. 그런데 `count`는 `static`이라 두 객체가 **하나를 공유**하므로 경쟁 조건이 생긴다.
- **수정 방법** (둘 중 하나):
  1. `inc()`를 **`static synchronized void inc()`** 로 바꾸어 두 쓰레드가 같은 클래스 락(`Counter.class`)을 쓰게 한다. (또는 `synchronized (Counter.class) { count++; }`)
  2. `Counter` 객체를 **하나만 만들어** `t1`과 `t2`가 같은 인스턴스를 쓰게 한다.

**값이 사라지는 순서**: `count++`는 한 줄이지만 **읽기 → 더하기 → 쓰기** 세 단계이다.

| 시점 | t1 (`c1`의 락 보유) | t2 (`c2`의 락 보유) | `count` |
|:-:|---|---|:-:|
| 1 | `count` 읽기 → 5 | | 5 |
| 2 | | `count` 읽기 → 5 (락이 달라 막히지 않음) | 5 |
| 3 | 5 + 1 = 6 쓰기 | | 6 |
| 4 | | 5 + 1 = 6 쓰기 | **6** (7이어야 함) |

**어떤 락을 잡는가**

| 코드 | 잡는 락 | t1과 t2가 서로 기다리는가 |
|---|---|:-:|
| `synchronized void inc()` + 객체 `c1`, `c2` | `c1`, `c2` (다른 락) | **X** |
| `synchronized void inc()` + 객체 하나 `c` | `c` (같은 락) | O |
| `static synchronized void inc()` | `Counter.class` (클래스에 하나) | O |
| `synchronized (Counter.class) { count++; }` | `Counter.class` | O |

- ⚡ 판단 순서: ① 공유 데이터는 어디 있나(`static` → Method 영역, 공유) → ② 각 쓰레드가 잡는 락은 무엇인가 → ③ 락이 같은가. 공유 데이터는 하나인데 락이 둘이면 동기화가 되지 않는다.
- `join()`은 main이 두 쓰레드가 끝난 뒤 결과를 읽게 할 뿐, 두 쓰레드 사이의 경쟁은 막지 못한다.

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 3. 데이터 경계 · 옵션 · 쓰레드](3-boundary-options-thread.md)
