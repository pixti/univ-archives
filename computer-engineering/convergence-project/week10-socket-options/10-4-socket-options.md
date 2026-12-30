# 10-4. 소켓 옵션

[🏠 10주차 학습 가이드](README.md) · [◀ 10-3. 데이터 직렬화](10-3-serialization-and-packet.md) · 다음 주차: [12주차 멀티쓰레드 ▶](../week12-multithreading/README.md)

---

## 1. Socket / ServerSocket 클래스의 옵션

소켓 옵션은 운영체제의 TCP가 소켓을 어떻게 다룰지(버퍼링, 대기 시간, 종료 방식, 버퍼 크기 등)를 바꾸는 설정이다. 자바에서는 `setXxx()` / `getXxx()` 메소드로 설정하고 확인한다.

| 옵션 | 설명 | 설정 메소드 | 기본값 | Socket | ServerSocket |
|---|---|---|---|---|---|
| **TCP_NODELAY** | 버퍼링 구조(Nagle 알고리즘) 사용 여부 | `setTcpNoDelay(boolean)` | `false` (Nagle 사용) | ○ | |
| **SO_REUSEADDR** | 다른 소켓이 해당 포트를 바인딩할 수 있는지 (주소 재사용) | `setReuseAddress(boolean)` | `false` | ○ | ○ |
| **SO_TIMEOUT** | `read()`(ServerSocket은 `accept()`)의 블록 시간 | `setSoTimeout(int ms)` | `0` (무한 대기) | ○ | ○ |
| **SO_LINGER** | 소켓 종료 시 아직 못 보낸 데이터의 처리 방법 | `setSoLinger(boolean, int s)` | 사용 안 함 (`-1`) | ○ | |
| **SO_SNDBUF** | 송신 버퍼 크기 변경 | `setSendBufferSize(int)` | OS가 정함 | ○ | |
| **SO_RCVBUF** | 수신 버퍼 크기 변경 | `setReceiveBufferSize(int)` | OS가 정함 | ○ | ○ |
| **SO_KEEPALIVE** | TCP keep-alive 동작(주기적으로 연결 상태 확인) 여부 | `setKeepAlive(boolean)` | `false` | ○ | |
| **OOBINLINE** | 단일 바이트 긴급 전송(Out Of Band) 데이터를 받을지 | `setOOBInline(boolean)` | `false` | ○ | |
| **IP_TOS** | 트래픽의 우선순위 결정 (TOS: Type Of Service) | `setTrafficClass(int)` | 0 | ○ | |

- `Socket` 클래스는 모든 옵션을 지원한다.
- `ServerSocket` 클래스는 일부만 지원한다: **SO_TIMEOUT, SO_REUSEADDR, SO_RCVBUF**.

📝 서버 소켓은 통신용이 아니라 (연결) 대기용 소켓이므로 이 3개만 쓸 수 있다.

💡 **참고:** 이 실행 환경(Windows, JDK 25)에서 아직 연결하지 않은 `Socket`의 기본값을 찍어 보면 `TCP_NODELAY false, SO_REUSEADDR false, SO_LINGER -1, SO_KEEPALIVE false, SO_TIMEOUT 0, SO_SNDBUF 65536, SO_RCVBUF 65536`이었다. 버퍼 크기와 `ServerSocket`의 SO_REUSEADDR 기본값은 운영체제마다 다르다(Linux의 JDK는 `ServerSocket`에 SO_REUSEADDR를 기본으로 켠다).

---

## 2. TCP_NODELAY: Nagle 알고리즘 켜기 · 끄기

### Nagle 알고리즘

- **ACK를 받기 전까지 작은 데이터는 보내지 않고 대기**한다.
- ACK가 도착하기 전에 생긴 작은 데이터들을 **모아서 한 번에** 보내 전송 효율을 높인다.

```mermaid
sequenceDiagram
    participant A as Host A
    participant B as Host B
    Note over A,B: Nagle ON (TCP 기본)
    A->>B: N
    Note over A: A, G, L, E 는 ACK 올 때까지 모아 둠
    B->>A: ACK
    A->>B: AGLE (한 번에)
    B->>A: ACK
```

```mermaid
sequenceDiagram
    participant A as Host A
    participant B as Host B
    Note over A,B: Nagle OFF (TCP_NODELAY = true)
    A->>B: N
    A->>B: A
    A->>B: G
    A->>B: L
    A->>B: E
    B->>A: ACK × 5
```

📝 데이터가 찔끔찔끔 생길 때마다 조금 보내고 ACK를 받으면 낭비가 심하다. 1바이트 데이터를 보내려고 50\~60바이트의 헤더가 덧붙는다. 그래서 처음 것은 어쩔 수 없이 보내고, 그다음부터는 데이터를 모아서 한 번에 보내자는 것이 Nagle 알고리즘이다. 모든 TCP는 이것이 기본이다.

💡 **참고:** 기본 헤더만 IPv4 20바이트 + TCP 20바이트 = 40바이트이고, 이더넷 프레임 헤더 · 트레일러(18바이트)까지 더하면 약 58바이트가 된다. 수업에서 말한 "50\~60바이트"가 이 정도이다.

📝 단점은 **지연(딜레이)** 이다. 위 그림에서 N은 바로 가지만 A, G, L, E는 ACK를 기다리느라 늦게 간다. TCP로 실시간 게임을 만들면 지연이 생기므로 이 알고리즘을 꺼야 한다. `TcpNoDelay`를 `true`로 한다.

| TCP_NODELAY | 동작 | 용도 |
|---|---|---|
| `true` | **즉시 전송** (버퍼링 없음, Nagle 끔) | 실시간 게임 등 지연에 민감한 프로그램 |
| `false` | 한 번에 모아서 전송 (버퍼링 수행, Nagle 켬) | **TCP 기본 설정** |

```java
public void setTcpNoDelay(boolean on) throws SocketException
public boolean getTcpNoDelay() throws SocketException

if (!s.getTcpNoDelay()) s.setTcpNoDelay(true);     // 사용 예
```

⚠ 이름이 헷갈리기 쉽다. **NODELAY = true가 Nagle을 끄는 것**이다("지연 없음").

💡 **참고:** Nagle 알고리즘은 수신 측의 **지연 ACK**(delayed ACK)와 겹치면 지연이 더 커질 수 있다. 송신 측은 ACK를 기다리며 데이터를 모으고, 수신 측은 ACK를 모아 보내려고 기다리기 때문이다. → 컴퓨터네트워크 [9-2 지연 ACK](../../computer-network/week09-tcp-control/9-2-tcp-reliable-transfer.md#지연-ack-delayed-ack)

---

## 3. SO_LINGER: 소켓 종료 지연

`close()`를 호출했을 때 **송신 버퍼에 남아 있는 데이터**를 어떻게 처리할지 정한다.

| LINGER on | time | `close()` 동작 | 비고 |
|---|---|---|---|
| `false` | (사용 안 함) | ① `close()`가 **바로 반환**. 송신 버퍼의 데이터는 백그라운드로 모두 보낸 뒤 TCP 연결 **정상 종료**. `close()`가 반환된 시점에 모든 데이터가 전송되었다는 보장은 없다. | **기본 동작** |
| `true` | `0` | ② `close()`가 **바로 반환**. 송신 버퍼 데이터를 **삭제**하고 TCP 연결 **강제 종료** | FIN 대신 RST |
| `true` | 양수 | ③ 송신 버퍼 데이터를 다 보내고 정상 종료한 뒤 `close()` 반환. **설정 시간 안에 다 못 보내면** 강제 종료 후 반환(남은 데이터는 삭제) | `close()`가 최대 그 시간만큼 블록 |

📝 `close()` 하면 응용 계층 입장에서 송신 버퍼에 남은 데이터를 다 버릴까, 다 보내고 끝낼까?
- `false`: 그냥 다 보내고, 시간이 얼마나 걸리든 다 보내면 종료시켜.
- `true, time`: 보내는데 이 시간을 넘기면 그냥 종료시켜.
- `true, 0`: 그냥 바로 종료시켜. 데이터가 있어도 버려.
- TCP는 언제 끝날지 모른다. 실질적으로 굳이 건드리지 않는 옵션이다.

```java
public void setSoLinger(boolean on, int seconds) throws SocketException
public int getSoLinger() throws SocketException

if (s.getSoLinger() == -1) s.setSoLinger(true, 240);   // 사용 예
```

- `seconds`: 대기 시간(초). 최대 65,535초(더 큰 값은 65535로 줄어든다. 직접 확인: `setSoLinger(true, 100000)` → `getSoLinger()` = 65535).
- `getSoLinger()`: 설정되지 않았으면 **-1**을 반환한다.

> ⚠ **주의:** 강의 자료에는 `getSoLinger()`가 "설정되면 남은 데이터 모두 전송하는 데 필요한 시간 반환"이라고 되어 있다. JDK 문서와 실제 동작은 **설정한 linger 시간**을 반환한다(직접 확인: `setSoLinger(true, 240)` 뒤 `getSoLinger()` = 240). 남은 데이터를 보내는 데 걸릴 시간을 계산해 주는 것이 아니다.

→ RST에 의한 연결 중단: 컴퓨터네트워크 [9-3 연결 리셋 (RST)](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-리셋-rst)

---

## 4. SO_TIMEOUT: 블록 시간

데이터나 연결 요청을 **기다리는 시간을 제한**하는 옵션이다.

| 대상 | 제한하는 것 | 기본값 | 설정 시간 안에 오면 | 설정 시간이 지나면 |
|---|---|---|---|---|
| `ServerSocket` | 클라이언트의 **연결 요청**을 기다리는 시간 | 무한 대기(`accept()`에서 계속 블록) | 정상 진행 | **`SocketTimeoutException`** 발생. 필요하면 `accept()` 다시 호출 |
| `Socket` | 상대가 보내는 **데이터를 수신**하는 시간 | 무한 대기(`read()`에서 계속 블록) | `read()`가 데이터를 받고 반환 | **`SocketTimeoutException`** 발생. 필요하면 `read()` 다시 호출 |

```java
public void setSoTimeout(int milliseconds) throws SocketException
public int getSoTimeout() throws SocketException

if (s.getSoTimeout() == 0) s.setSoTimeout(100000);   // 사용 예 (100초)
```

- 단위는 **밀리초**, 기본값 `0`은 무한 대기이다.
- 💡 `SocketTimeoutException`이 나도 소켓은 닫히지 않는다. 다시 `read()`/`accept()`를 호출할 수 있다.

📝 `read()`는 수신 버퍼에 데이터가 들어올 때까지 기본적으로 평생 기다린다. 상대가 끝까지 안 보내 주면? 일정 시간만 기다리고 안 오면 빠져나오게 하는 것이다. `accept()`도 새 클라이언트가 접속하지 않으면 평생 기다리는데, 타임아웃을 설정하면 그냥 반환(예외)한다. 다만 이것도 (나중에) 멀티스레드로 분리하기 때문에 쓸 일은 별로 없다.

---

## 5. SO_RCVBUF, SO_SNDBUF: 송 · 수신 버퍼 크기

- TCP는 송신 버퍼와 수신 버퍼를 갖는다.
  - `write()`를 호출하면 데이터를 송신 버퍼로 복사한다. 복사되면 시스템이 데이터를 전송한다.
  - 보낸 데이터는 ACK를 받을 때까지 보관했다가 ACK를 받은 뒤 삭제한다(재전송 대비).
  - 송신 버퍼가 가득 차면 `write()`는 **블록**된다.
- 송신 / 수신 버퍼 크기를 사용자가 정할 수 있다.
  - 네트워크 속도가 빠를수록 버퍼를 크게 설정한다.
  - 버퍼가 크면 전송 속도가 오르지만, 너무 크면 혼잡을 일으켜 오히려 성능이 떨어질 수 있다.
  - 강의 자료: 최근 운영체제는 128KB를 기본값으로 쓴다. (이 실행 환경의 Windows에서는 64KB(65536)로 나왔다. OS마다 다르다.)

| 옵션 | 메소드 | 설명 |
|---|---|---|
| SO_SNDBUF | `setSendBufferSize(int size)` / `getSendBufferSize()` | 송신 버퍼 크기 설정 · 확인(바이트) |
| SO_RCVBUF | `setReceiveBufferSize(int size)` / `getReceiveBufferSize()` | 수신 버퍼 크기 설정 · 확인(바이트) |

- `size`가 0 이하이면 `IllegalArgumentException`이 난다.
- 강의 자료: 메소드 선언만 보면 송신 버퍼와 수신 버퍼를 따로 정하는 것처럼 보이지만, 일반적으로 **두 값 중 작은 값**으로 동작한다(예: 송신 64K, 수신 128K → 둘 다 64K로 동작). 설정 자체는 입력한 값으로 되지만 내부 동작은 작은 값으로 한다.

> 💡 **참고:** 이 "작은 값으로 동작" 설명은 JDK 문서에는 없는 내용이다. 직접 `setSendBufferSize(32768)`, `setReceiveBufferSize(65536)`로 설정해 보면 `get` 메소드는 각각 32768, 65536을 그대로 돌려준다. 실제 전송량이 송신 측 송신 버퍼와 수신 측 수신 버퍼(rwnd) 중 작은 쪽에 묶인다는 의미로 이해하면 흐름 제어와도 맞는다. 운영체제 내부 동작이므로 확실하지 않다. 또 JDK 문서에 따르면 설정값은 운영체제에 대한 **힌트**이며 그대로 적용된다는 보장이 없다.

→ 컴퓨터네트워크 [9-3 흐름 제어](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#1-흐름-제어-flow-control) (송수신 버퍼와 rwnd), [9-4 혼잡 제어](../../computer-network/week09-tcp-control/9-4-congestion-control.md)

---

## 6. SO_KEEPALIVE: 연결 유지

- TCP는 연결되면 어느 한쪽이 종료하지 않는 한 연결이 계속 유지된다.
- 서버가 다운되어도(FIN이 오지 않으면) 클라이언트 쪽 연결은 계속 유지된 것으로 남아 **자원이 낭비**된다.
- SO_KEEPALIVE는 연결이 정상적으로 유지되는지를 **주기적으로 확인**하는 기능이다.
- 옵션이 `true`이면 TCP는 일정 시간(**2시간**) 동안 데이터 송수신이 없을 때 연결 확인 패킷(**keep-alive probe**)을 보낸다.

| probe에 대한 응답 | 의미 | TCP의 처리 |
|---|---|---|
| 상대가 **ACK** 전송 | 연결 정상 | 그대로 유지 |
| 상대가 **RST** 전송 | 상대 호스트가 꺼졌다가 재부팅된 상태(옛 연결을 모름) | 소켓 종료 |
| **응답 없음** | 상대가 죽었거나 네트워크 단절 | 여러 번 다시 보낸 뒤 계속(약 12분) 응답이 없으면 종료 |

```java
public void setKeepAlive(boolean on) throws SocketException
public boolean getKeepAlive() throws SocketException

if (s.getKeepAlive()) s.setKeepAlive(false);   // 사용 예
```

- 기본값은 `false`이다.
- ⚠ 강의 자료의 "keep alive prove"는 **probe**(탐색, 조사)의 오타이다.

→ 컴퓨터네트워크 [9-3 TCP 타이머의 종류](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#2-tcp-타이머의-종류) (연결 유지 타이머: 7200초 뒤 75초 간격으로 9번, 75 × 9 ≈ 11분 → 강의의 "약 12분")

---

## 7. OOBINLINE: 긴급 데이터 (Out Of Band)

- TCP는 **단일 바이트를 긴급하게** 보내는 기능을 제공한다. 이 데이터는 보내는 즉시 수신자에게 전달된다.
- 수신자는 긴급 데이터를 받으면 알림을 받고, 이미 도착한 다른 데이터보다 **먼저** 처리한다.

```java
public void setOOBInline(boolean on) throws SocketException    // 기본값 false
public boolean getOOBInline() throws SocketException
public void sendUrgentData(int data) throws IOException        // 하위 8비트만 즉시 전송

if (!s.getOOBInline()) s.setOOBInline(true);   // 사용 예
```

💡 **참고:** 자바에서 OOBINLINE이 `false`(기본)이면 받은 긴급 데이터는 **조용히 버려진다**. `true`로 하면 긴급 바이트가 일반 데이터 스트림 안에 섞여 들어온다(자바에는 긴급 데이터만 따로 읽는 API가 없다). TCP 헤더의 URG 플래그를 쓰는 기능이다.

---

## 8. SO_REUSEADDR: 주소 재사용

- 소켓을 종료할 때 로컬 포트를 바로 해제하지 않는 경우가 있다. 포트가 해제되지 않으면 그동안(**2MSL**) 재사용할 수 없다.
- 이 옵션은 **해제되지 않은 포트의 재사용을 허용**한다.
- **Active Close**, 즉 먼저 `close()`를 요청한 쪽에서 **TIME_WAIT** 상태가 생기며 2MSL 동안 기다린 뒤 최종 종료한다.
- **MSL**(Maximum Segment Lifetime): 표준값은 2분, 실제 구현은 보통 30초, 1분, 2분 중 하나이다.

```mermaid
sequenceDiagram
    participant S as Active close (먼저 close, 예: 서버)
    participant C as Passive close
    Note over S,C: ESTABLISHED
    S->>C: FIN
    Note over S: FIN_WAIT1
    Note over C: CLOSE_WAIT
    C->>S: ACK
    Note over S: FIN_WAIT2 (Half-Closed)
    C->>S: FIN
    Note over C: LAST_ACK
    S->>C: ACK
    Note over C: CLOSED
    Note over S: TIME_WAIT (2 × MSL)<br/>이 동안 포트가 묶여 같은 포트로 bind 불가
    Note over S: CLOSED<br/>(SO_REUSEADDR = true 이면 TIME_WAIT 중에도 다시 bind 가능)
```

★ 서버에서 특히 중요하다.

📝 서버든 클라이언트든 누구나 `close()`할 수 있다. 먼저 한쪽이 FIN · ACK를 하고, 실제 종료 시간은 나중에 종료한 쪽의 FIN · ACK에서 끝난다. 첫 종료 후부터 기다리는 시간이 MSL 기준(보통 2분)이고, 그동안 포트 번호가 묶여 있다. 이것이 심각한 문제를 일으킨다. 먼저 `close()`를 호출한 것이 서버라면(서버가 다운되었다면) 2 × 2 = 4분 동안 포트 번호가 묶여 다른 것으로 쓸 수 없다. 그래서 "reuseaddr 허용할래요"를 한다. 서버는 `setReuseAddress(true)`로 바꾸어 주어야 한다.

```java
public void setReuseAddress(boolean on) throws SocketException   // 기본값 false
public boolean getReuseAddress() throws SocketException
```

- `true`: 포트 재사용 가능, `false`: 재사용 불가
- 호출 시점: 서버는 **`bind()` 이전**, 클라이언트는 **`connect()` 이전**
- 소켓이 well-known port를 쓰는 경우 문제가 생길 수 있다. 특히 서버에서 중요하다.
  - 서버에서 먼저 `close()`를 호출하면 일정 시간 동안 대기한다.
  - 그래서 클라이언트가 먼저 `close()`를 호출하도록 설계하는 것이 좋다.

→ 컴퓨터네트워크 [9-3 TIME_WAIT과 자원 반납](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#time_wait과-자원-반납)

💡 **참고:** 클라이언트는 보통 운영체제가 매번 다른 임시 포트를 주므로 TIME_WAIT의 영향을 거의 받지 않는다. 서버는 정해진 포트를 다시 써야 하므로 문제가 된다.

---

## 9. 옵션 설정 시점

### 설정 시점 판단 방법

| 옵션 성격 | 설정 시점 | 옵션 |
|---|---|---|
| **소켓 객체**와 관련된 옵션 | `connect()` 또는 `bind()` **호출 이전** | SO_REUSEADDR, SO_SNDBUF, SO_RCVBUF |
| **TCP 연결 후 동작 제어**와 관련된 옵션 | `connect()` 또는 `bind()` 호출 이후 & 동작 실행 이전 | TCP_NODELAY, SO_TIMEOUT, SO_LINGER, SO_KEEPALIVE |

💡 **참고:** 버퍼 크기를 연결 전에 정해야 하는 이유: TCP는 연결을 맺는 SYN 단계에서 윈도우 크기(window scale)를 상대와 정한다. JDK 문서도 64KB보다 큰 수신 버퍼를 원하면 `ServerSocket`은 `bind()` 전에, `Socket`은 `connect()` 전에 설정해야 한다고 적고 있다.

### Socket: connect() 전후

```java
// connect() 호출 이전
Socket socket = new Socket();                          // 연결하지 않은 소켓
socket.setReuseAddress(true);
socket.connect(new InetSocketAddress("host", 8080));

// connect() 호출 이후
Socket socket = new Socket("example.com", 8080);       // 생성과 동시에 연결
socket.setSoTimeout(2000);
socket.setTcpNoDelay(true);
socket.setKeepAlive(true);

// ❌ 잘못된 예
Socket socket = new Socket("example.com", 8080);
socket.setReuseAddress(true);                          // connect() 호출 이후: 의미 없음
```

⚠ `new Socket(host, port)`는 **생성자 안에서 바로 연결**한다. connect 전에 설정해야 하는 옵션은 인자 없는 `new Socket()`으로 만든 뒤 설정하고 `connect()`를 따로 호출해야 한다.

### ServerSocket: bind() 전후

```java
// bind() 호출 이전
ServerSocket server = new ServerSocket();              // bind 하지 않은 서버 소켓
server.setReuseAddress(true);
server.setReceiveBufferSize(8192);
server.bind(new InetSocketAddress(8080));

// bind() 호출 이후 ~ accept() 호출 이전
server.setSoTimeout(5000);   // accept()가 5초 안에 연결이 없으면 SocketTimeoutException
```

⚠ `new ServerSocket(port)`도 생성자 안에서 바로 bind한다.

### accept()가 반환한 Socket

- `accept()`가 반환한 Socket은 이미 **바인드 · 연결된 상태**이다.
- 이 소켓에 설정하는 옵션은 그 **연결 하나의 동작**(송신 · 수신 · 타임아웃 · 종료 방식 등)에 영향을 준다.
- 대부분의 옵션은 설정 시점 **이후의** 입출력에만 영향을 준다. 이미 블록 중인 `read()`/`write()`에는 바로 반영되지 않을 수 있다.
- 버퍼 크기 옵션은 OS에 따라 적용되지 않을 수도 있다.
- **`accept()` 직후 가능한 한 빨리** 옵션을 설정한다.

```java
ServerSocket server = new ServerSocket(8080);
while (true) {
    Socket client = server.accept();                   // 새 연결 수락
    try {
        // 즉시 옵션 설정 (accept 직후)
        client.setTcpNoDelay(true);
        client.setKeepAlive(true);
        client.setSoTimeout(5000);
        client.setSendBufferSize(64 * 1024);
        client.setReceiveBufferSize(64 * 1024);
        // ...
    } catch (SocketException se) {
        client.close();                                // 옵션 설정 중 에러가 나면 소켓 정리
        throw se;
    }
}
```

### 옵션 설정 핵심 정리

- 옵션 종류에 따라 설정 가능한 시점, 실제 적용 시점, 적용 효과가 다르다.
  - 대부분은 연결 전후, 통신 도중에도 바꿀 수 있다.
  - 옵션의 특성이나 운영체제에 따라 적용 시점과 효과가 다를 수 있다.

★ **옵션 설정 기본 원칙**

| 소켓 | 설정 시점 |
|---|---|
| 클라이언트 | **`connect()` 전** |
| 서버 연결용 소켓(`ServerSocket`) | **`bind()` 전** |
| 서버 통신용 소켓(`accept()`가 반환한 `Socket`) | **`accept()` 직후** |

📝 다른 위치에서 하면 적용될지 안 될지 운영체제에 따라 보장할 수 없다. 이 원칙을 지켜야 보장된다. 정확하게 적용될 수 있는 시점을 파악해야 한다는 것이 기본 원칙이다.

```java
// 클라이언트: connect() 전에 옵션 설정
Socket cliSocket = new Socket();
cliSocket.setTcpNoDelay(true);
cliSocket.setKeepAlive(true);
cliSocket.setReceiveBufferSize(65536);
cliSocket.setSendBufferSize(65536);
cliSocket.setSoTimeout(5000);
cliSocket.connect(sAddr, 3000);                        // 서버 연결 (연결 시도 제한 3초)

// 서버 연결용 소켓: bind() 전에 ServerSocket 옵션 설정
ServerSocket serverSocket = new ServerSocket();
serverSocket.setReuseAddress(true);
serverSocket.setReceiveBufferSize(65536);
serverSocket.setSoTimeout(5000);
serverSocket.bind(new InetSocketAddress(3333));        // 포트 바인딩

// 서버 통신용 소켓: accept() 직후 옵션 설정
Socket commSocket = serverSocket.accept();
commSocket.setTcpNoDelay(true);
commSocket.setKeepAlive(true);
commSocket.setReceiveBufferSize(65536);
commSocket.setSendBufferSize(65536);
commSocket.setSoTimeout(5000);
// 데이터 송수신
```

💡 **참고:** 앞의 "판단 방법" 표에서는 TCP_NODELAY, SO_TIMEOUT 등을 "connect() 이후" 옵션으로 분류했지만, 기본 원칙의 클라이언트 예에서는 `connect()` 전에 설정한다. 자바에서는 두 시점 모두 가능하며, 연결 전에 정해 두면 연결 직후부터 확실히 적용되므로 기본 원칙을 따르면 된다. `connect(sAddr, 3000)`의 3000은 SO_TIMEOUT이 아니라 **연결 시도** 제한 시간(밀리초)이다.

### 예제: TCPOptionClient / TCPOptionServer

| 파일 | 설정한 옵션 | 동작 |
|---|---|---|
| `TCPOptionClient` | `new Socket()` → SO_REUSEADDR, TCP_NODELAY → `connect()` | 강의 코드는 `www.kumoh.ac.kr:80`에 접속해 한 줄 보내고 한 줄 받는다. |
| `TCPOptionServer` | `new ServerSocket()` → SO_TIMEOUT 10초, SO_REUSEADDR → `bind()` (포트 8800) | 10초 안에 접속이 없으면 `SocketTimeoutException`. 접속하면 1000바이트를 받아 그대로 돌려준다. |

→ 코드와 실제 실행 결과 [`TCPOptionClient` / `TCPOptionServer`](code/README.md#소켓-옵션-클라이언트)

---

## 정리

| 옵션 | 한 줄 요약 | 대표 용도 |
|---|---|---|
| TCP_NODELAY | `true`면 Nagle을 끄고 작은 데이터도 즉시 보낸다. | 실시간 게임 |
| SO_LINGER | `close()` 때 송신 버퍼에 남은 데이터를 보낼지 · 버릴지 · 얼마나 기다릴지 | (거의 건드리지 않음) |
| SO_TIMEOUT | `read()`/`accept()`를 정해진 시간만 기다리고 `SocketTimeoutException` | 무한 대기 방지 |
| SO_SNDBUF / SO_RCVBUF | 송 · 수신 버퍼 크기 | 고속 네트워크에서 처리량 향상 |
| SO_KEEPALIVE | 2시간 동안 조용하면 probe로 연결 확인 | 죽은 연결 정리 |
| OOBINLINE | 1바이트 긴급 데이터 | (드묾) |
| SO_REUSEADDR | TIME_WAIT 중인 포트도 다시 bind 허용 | **서버 재시작** |
| 설정 시점 | 클라이언트 `connect()` 전, 서버 `bind()` 전, 통신용 소켓 `accept()` 직후 | ★ |

---

## 컴퓨터네트워크 원리 ↔ 자바 소켓 옵션 1:1 대조

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 융합프로젝트 (소켓 옵션) | 연결 포인트 |
|---|---|---|---|
| 버퍼 크기 | 수신 버퍼 크기가 `rwnd`의 상한 | `SO_RCVBUF` · `SO_SNDBUF` (연결 **전** 설정) | 버퍼 크기는 3-way 핸드셰이크 때 알리므로 `connect()` · `bind()` 전에 정한다. |
| 작은 데이터 모으기 | 지연 ACK ([9-2](../../computer-network/week09-tcp-control/9-2-tcp-reliable-transfer.md#지연-ack-delayed-ack)) | **Nagle** 알고리즘, `TCP_NODELAY = true`이면 끔 | 지연 ACK와 Nagle이 겹치면 지연이 커진다. |
| ★ RST | 비정상 종료 · 리셋 ([9-3](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-리셋-rst)) | `SO_LINGER(true, 0)` → `close()` 시 버퍼 버리고 RST 전송 | RST를 받은 쪽은 `SocketException`이 발생한다. |
| ★ TIME_WAIT | 먼저 닫은 쪽이 `2 × MSL` 대기 ([9-3](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#time_wait과-자원-반납)) | 서버 재시작 시 `Address already in use` → **`SO_REUSEADDR`** | 서버가 먼저 `close()`하면 서버 포트가 `TIME_WAIT`에 남는다. |
| Keep-alive | 연결 유지 타이머: 7200초 무통신 → 75초 간격 9번 probe ([9-3](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#2-tcp-타이머의-종류)) | **`SO_KEEPALIVE`** | 같은 TCP 연결 유지 타이머를 켜는 옵션이다. |
| ⚠ 타이머 이름 주의 | **RTO** = TCP 내부 재전송 타이머 (`S + 4D`, [9-2](../../computer-network/week09-tcp-control/9-2-tcp-reliable-transfer.md)) | **`SO_TIMEOUT`** = 응용의 `read()` · `accept()` 대기 한도 | 이름이 비슷하지만 **완전히 다르다**. |

**⚡ 헷갈리는 기본값 짝**

| 옵션 | 기본값 | 반대로 바꾸려면 |
|---|---|---|
| `TCP_NODELAY` | `false` (Nagle **켬**) | `setTcpNoDelay(true)` → Nagle **끔** |
| `SO_TIMEOUT` | `0` (**무한** 대기) | `setSoTimeout(ms)` → 시간 초과 시 `SocketTimeoutException` |

---

## 종합 연습문제

### 문제 1. 소켓 옵션 5종과 설정 시점

> ① 다음 상황에 알맞은 소켓 옵션 이름과 자바 설정 메소드를 쓰라.
> (가) 실시간 게임에서 Nagle 알고리즘을 꺼서 작은 데이터를 모으지 않고 즉시 보내고 싶다.
> (나) 서버를 재시작했더니 `Address already in use`(`TIME_WAIT`)로 같은 포트에 bind할 수 없다.
> (다) 상대가 응답하지 않아도 `read()`나 `accept()`에서 10초 이상 기다리지 않게 하고 싶다.
> (라) 두 시간 동안 아무 통신이 없을 때 상대가 살아 있는지 확인하고 싶다.
> (마) `close()`할 때 송신 버퍼의 데이터를 버리고 `RST`를 보내 즉시 강제 종료하고 싶다.
> ② 다음 소켓의 올바른 옵션 설정 시점을 쓰라.
> (가) 클라이언트 `Socket`  (나) 서버 대기 `ServerSocket`  (다) 서버 통신 `Socket`

<details><summary><b>정답 보기</b></summary>

①

| (가) | (나) | (다) | (라) | (마) |
|---|---|---|---|---|
| `TCP_NODELAY`<br/>`setTcpNoDelay(true)` | `SO_REUSEADDR`<br/>`setReuseAddress(true)` | `SO_TIMEOUT`<br/>`setSoTimeout(10000)` | `SO_KEEPALIVE`<br/>`setKeepAlive(true)` | `SO_LINGER`<br/>`setSoLinger(true, 0)` |

② (가) 빈 `new Socket()` 후 **`connect()` 전**  (나) 빈 `new ServerSocket()` 후 **`bind()` 전**  (다) **`accept()` 반환 직후**

</details>

<details><summary><b>풀이 보기</b></summary>

**① 핵심어로 옵션 고르기**
- 즉시 · 실시간 · 작은 데이터 · Nagle 끔 → **`TCP_NODELAY`**
- 재시작 · `Address already in use` · `TIME_WAIT` → **`SO_REUSEADDR`**
- 제한 시간 · 무한 대기 방지 · `SocketTimeoutException` → **`SO_TIMEOUT`**
- 2시간 무통신 · 생존 확인 · probe → **`SO_KEEPALIVE`**
- `close()` 시 버퍼 버림 · 강제 종료 · RST → **`SO_LINGER(true, 0)`** (`(true, n)`이면 최대 n초 대기 후 닫음)

**② 설정 시점의 원리**

| 소켓 | 만드는 방법 | 설정 시점 | 이유 |
|---|---|---|---|
| 클라이언트 | `new Socket()` → 옵션 → `connect(addr)` | **`connect()` 전** | `connect()`가 핸드셰이크를 하며 버퍼 크기 등을 교환 |
| 서버 대기 | `new ServerSocket()` → 옵션 → `bind(port)` | **`bind()` 전** | `SO_REUSEADDR`는 `bind()`할 때 검사됨 |
| 서버 통신 | `Socket s = ss.accept();` → 옵션 | **`accept()` 직후** | 통신 소켓은 `accept()`가 만들어 주므로 그 전에는 대상이 없음 |

- ⚠ `new Socket(host, port)`나 `new ServerSocket(port)`는 생성자 안에서 바로 연결/바인딩하므로 연결 전 옵션을 줄 틈이 없다. `ServerSocket`은 `SO_TIMEOUT`, `SO_REUSEADDR`, `SO_RCVBUF` 3가지만 지원한다.

</details>

### 문제 2. O / X 함정 확인

> 1. `TCP_NODELAY`의 기본값은 `false`이며, 이는 Nagle 알고리즘을 쓴다는 뜻이다.
> 2. `SO_TIMEOUT` 시간이 지나면 `read()`는 `−1`을 반환한다.
> 3. `SO_TIMEOUT`은 TCP 재전송 타이머(RTO)의 값을 바꾸는 옵션이다.
> 4. `SO_KEEPALIVE`를 켜면 TCP의 연결 유지 타이머가 동작한다.
> 5. 서버 통신 소켓의 옵션은 `accept()` 직후에 설정한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 | 3 | 4 | 5 |
|:-:|:-:|:-:|:-:|:-:|
| **O** | **X** | **X** | **O** | **O** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | O | TCP는 기본으로 Nagle이 켜져 있고, `setTcpNoDelay(true)`가 Nagle을 **끈다**. | |
| 2 | X | 시간 초과는 "아직 안 왔다"이지 정상 종료(FIN)가 아니다. | `SO_TIMEOUT`이 지나면 **`SocketTimeoutException`** 이 발생한다(`−1`은 FIN). |
| 3 | X | RTO는 TCP 커널 내부의 재전송 타이머이다. | `SO_TIMEOUT`은 응용의 `read()` · `accept()` 대기 한도이다. |
| 4 | O | 7200초(2시간) 무통신 시 75초 간격으로 9번 probe를 보낸다. | |
| 5 | O | 통신 소켓은 `accept()`가 반환하므로 직후가 가장 빠른 설정 시점이다. | |

</details>

---

[🏠 10주차 학습 가이드](README.md) · [◀ 10-3. 데이터 직렬화](10-3-serialization-and-packet.md) · 다음 주차: [12주차 멀티쓰레드 ▶](../week12-multithreading/README.md)
