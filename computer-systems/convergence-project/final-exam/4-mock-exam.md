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

1. **O** — JDBC 4.0부터 `ServiceLoader`로 자동 등록되므로 `Class.forName()`을 생략할 수 있다.
2. **X** — 커넥션 풀의 `close()`는 실제 TCP 연결을 끊지 않고 **풀에 반납(Active → Idle)**한다. `close()`를 안 부르면 풀이 고갈된다.
3. **X** — JDBC의 새 `Connection`은 기본 **`autoCommit = true`**이다. 트랜잭션으로 묶으려면 `setAutoCommit(false)`를 호출해야 한다. (MyBatis `openSession()`의 기본값 `false`와 헷갈리지 않도록 주의!)
4. **O** — MyBatis `openSession()`은 기본 `autoCommit = false`이다. `openSession(true)`로 열거나 명시적으로 `session.commit()`을 호출해야 한다.
5. **X** — 자바에는 `listen()` 메소드가 없다. `ServerSocket`의 `bind()`(또는 포트 지정 생성자) 내부에서 `bind()`와 `listen()`을 함께 수행한다.
6. **O** — 대기 소켓(`ServerSocket`) 1개 + 클라이언트별 통신 소켓(`Socket`) 5개 = 총 `N + 1 = 6`개이다.
7. **X** — Connected UDP의 `connect()`는 실제 네트워크 핸드셰이크를 하지 않고 로컬 소켓에 기본 상대 주소만 등록하므로, 연결 시점에는 오류가 나지 않는다.
8. **X** — `FIN`을 보내는 것은 **`shutdownOutput()`**이다. `shutdownInput()`은 로컬 입력만 막을 뿐 FIN을 보내지 않는다.
9. **X** — `isConnected()`는 "이 소켓이 한 번이라도 연결된 적이 있는지"라는 **내 소켓의 이력**만 반환한다. 상대가 끊어도 `true`로 남는다.
10. **O** — 새 실행 흐름(쓰레드)을 만들려면 반드시 `start()`를 호출해야 하며, JVM이 새 스택을 만들고 그 안에서 `run()`을 실행한다.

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
- `try-with-resources`는 괄호 안 선언 순서대로 열고, 블록이 끝나면 **선언의 역순**으로 `close()`를 자동 호출한다.

**12.** ① `?`  ② `setString`  ③ `executeQuery`  ④ `next`
- `SELECT`는 `executeQuery()`로 `ResultSet`을 받으며, 커서가 첫 행 앞(BOF)에 있으므로 `rs.next()`를 먼저 호출해야 한다. `?` 번호는 1부터 시작한다.

**13.**
- 대소 관계: **`maxTotal ≥ initialSize`**, **`maxIdle ≥ minIdle`** (또한 `maxTotal ≥ maxIdle`)
- 권장 설정: **`maxTotal = maxIdle`** (커넥션을 불필요하게 만들었다가 끊는 오버헤드를 줄임)

**14.**
- ① `s.length()` = **`4`** (유니코드 문자 개수)
- ② UTF-8 바이트 길이 = **`10`** (한글 3글자 × 3바이트 + 영문 `'A'` 1바이트 = 10바이트)
- TLV `LENGTH` 필드에는 반드시 **바이트 수(`10`)**를 넣어야 한다. 문자 수(`4`)를 넣으면 수신 측이 4바이트만 읽어 데이터가 잘리고 한글이 깨진다.

**15.**
- (가) `InputStream.read()` → **`-1`**
- (나) `BufferedReader.readLine()` → **`null`**
- (다) `DataInputStream.readFully(buf)` → **`EOFException`** 발생
- 참고: 상대가 비정상 종료(RST)하면 `SocketException`이 발생한다.

**16.**
| 구간 | 포트 번호 |
|---|---|
| 잘 알려진 포트 (Well-known) | `0 ~ 1023` |
| 등록된 포트 (Registered) | `1024 ~ 49151` |
| 동적 · 사설 포트 (Dynamic / Ephemeral) | `49152 ~ 65535` |

**17.**
- 수행 주체: **운영체제(커널 TCP 스택)**
- ① 진행 중 큐: **SYN 큐** (SYN 수신 후 3-way 완료 전)
- ② 완료 후 대기 큐: **accept 큐** (3-way 완료 후 응용이 `accept()`로 꺼내기 전, 크기는 `queueLimit`)

**18.**
- (가) **`TCP_NODELAY`** = `true` (`socket.setTcpNoDelay(true)`)
- (나) **`SO_REUSEADDR`** = `true` (`serverSocket.setReuseAddress(true)`)
- (다) **`SO_TIMEOUT`** = 밀리초 (`socket.setSoTimeout(ms)`)
- (라) **`SO_LINGER`** = `(true, 0)` (`socket.setSoLinger(true, 0)`)

**19.**
- (가) 클라이언트 `Socket`: 빈 `new Socket()` 생성 후 **`connect()` 호출 전**
- (나) 서버 대기 `ServerSocket`: 빈 `new ServerSocket()` 생성 후 **`bind()` 호출 전**
- (다) 서버 통신 `Socket`: **`accept()` 반환 직후**

**20.**
- 쓰레드마다 따로 가지는 영역: **Stack** (지역 변수 · 메소드 호출 프레임)
- 모든 쓰레드가 공유(동기화 대상): **Heap** (`new`로 만든 객체 · 인스턴스 필드), **Method 영역** (`static` 필드)

</details>

<details><summary><b>Ⅲ. 서술 · 설계 정답 · 풀이 (21 ~ 24번)</b></summary>

**21. 트랜잭션 경계 설계**
- **문제점**: 트랜잭션은 **커넥션 단위**로 묶인다. `FundingDAO`와 `RewardDAO`가 각각 새 `Connection`을 얻으면 서로 다른 트랜잭션이 되므로, ① `INSERT`가 이미 커밋된 상태에서 ② `UPDATE`가 실패(예: 잔여 수량 부족)하더라도 ①을 롤백할 수 없어 데이터 불일치가 생긴다.
- **해결책**: **Service 계층**에서 커넥션을 하나만 빌려 `conn.setAutoCommit(false)`로 설정한 뒤, **같은 `conn`을 두 DAO 메소드에 매개변수로 전달**한다. 두 작업이 모두 성공하면 `conn.commit()`, 예외가 발생하면 `conn.rollback()`을 호출하고 `finally`에서 `conn.close()`로 풀에 반납한다.

**22. TCP 데이터 경계와 TLV**
- **이유**: TCP는 **데이터 경계가 없는 바이트 스트림**이다. 송신 측의 `write()` 두 번은 소켓 송신 버퍼에 경계 없이 이어져 복사되고, 수신 측 TCP 버퍼에도 연속된 바이트로 쌓이므로 `read()`는 그 순간 버퍼에 있는 만큼(`"HelloWorld"`)을 한꺼번에 읽어 올 수 있다.
- **TLV 해결 방식**: 메시지마다 **고정 길이 헤더(`TYPE`, `LENGTH`)** 뒤에 **가변 길이 본문(`VALUE`)**을 붙인다. 수신 측은 ① 먼저 고정 크기만큼 `TYPE`과 `LENGTH`(바이트 수)를 읽고, ② `byte[length]` 버퍼를 만든 뒤 `readFully(buf)`(또는 반복 `read`)로 정확히 `LENGTH`바이트를 채울 때까지 읽어 메시지 경계를 복원한다.

**23. Half-Close가 필요한 이유**
- 클라이언트가 `socket.close()`를 호출하면 출력 스트림뿐 아니라 **입력 스트림까지 즉시 닫힌다**. 서버가 이후 응답 데이터를 보내더라도 클라이언트 TCP 버퍼에는 도착하지만 응용 계층에서 `read()`를 호출할 수 없어 응답을 받지 못한다.
- 반면 `socket.shutdownOutput()`을 호출하면 **출력 방향만 닫고 `FIN`을 전송**하여 서버에 "요청 전송이 끝났다(`EOF`)"고 알리면서도 **입력 스트림은 살아 있으므로**, 서버가 보내는 응답을 끝까지 `read()`로 받은 뒤 마지막에 `close()`로 완전히 종료할 수 있다.

**24. `synchronized`와 객체 락**
- **보장 여부**: **보장하지 않는다** (실행할 때마다 20000보다 작은 값이 나올 수 있다).
- **이유**: 인스턴스 메소드의 `synchronized`는 해당 메소드 호출 대상인 **`this` 객체의 락**을 잡는다. `t1`은 `c1`의 락을, `t2`는 `c2`의 락을 각자 잡으므로 서로 다른 락을 사용해 상호 배제가 일어나지 않고, 공유 변수 `static int count`에 경쟁 조건(race condition)이 발생한다.
- **올바른 수정 방법** (둘 중 하나):
  1. `inc()`를 **`static synchronized void inc()`**로 바꾸어 두 쓰레드가 같은 클래스 락(`Counter.class`)을 공유하게 한다. (또는 `synchronized (Counter.class) { count++; }`)
  2. `Counter c = new Counter();` 객체를 **하나만 만들어** `t1`과 `t2`가 같은 인스턴스 `c`를 공유하게 한다.

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 3. 데이터 경계 · 옵션 · 쓰레드](3-boundary-options-thread.md)
