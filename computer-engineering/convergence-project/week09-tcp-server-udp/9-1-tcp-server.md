# 9-1. TCP 서버 (ServerSocket · accept · 반복 서버)

[🏠 9주차 학습 가이드](README.md) · 다음: [9-2. UDP ▶](9-2-udp.md)

---

## 1. 서버 프로그램 작성 절차

| C/C++ | 하는 일 | 자바 |
|---|---|---|
| `socket()` | 소켓 개설 | **1. 서버 소켓 객체 생성**: `new ServerSocket(port)` |
| `bind()` | 소켓에 IP 주소와 포트 번호 설정 | (생성자 안에서) |
| `listen()` | 클라이언트 연결 대기 | (생성자 안의 `bind()`가 함께 한다) |
| `accept()` | 클라이언트 연결 허용 | **2. 접속 요청 받기 및 소켓 생성**: `accept()` |
| | | **3. 소켓에 대한 입 · 출력 스트림 개설** |
| `recv()` → 처리 → `send()` | 요청 수신, 처리, 결과 전송 | **4. 데이터 송 · 수신**: `read()` / `write()` |
| `close()` | 종료 | **5. 소켓 종료**: `close()` |

📝 수업 설명 (C/C++ 함수 하나씩)

- `socket()`: 빈 소켓을 만든다. 이 소켓은 처음에는 무조건 **통신용**이다.
- `bind()`: 내 IP와 내 포트 번호를 설정한다. 내가 서버이기 때문이다. (클라이언트도 운영체제에 떠넘기지 않고 `bind()`를 호출할 수는 있다.)
- `listen()`: 소켓에는 **통신 담당 소켓**과 **연결 담당 소켓** 2종류가 있다. 서버는 클라이언트를 기다려 줘야 하는데, 지금 만들어진 것은 통신용 소켓이다. 연결용 소켓으로 바꿔야 클라이언트 접속을 대기할 수 있다. 즉 **`listen()`은 통신용 소켓을 연결용 소켓으로 바꾼다**. 그래서 서버 쪽에만 `listen()`이 있다.
- `accept()`: 클라이언트가 연결용 소켓을 통해 접속하면 내부적으로 통신용 소켓이 새로 생긴다. 관리 주체는 **운영체제**이다. `accept()`는 운영체제에게 "접속한 클라이언트 있니? 통신용 소켓 만들었니?"라고 물어서, 그 통신용 소켓을 응용 계층에 돌려준다.

### 자바에는 listen()이 없다

- C/C++의 `socket()` → `bind()` → `listen()`이 자바에서는 `ServerSocket()`으로 통합되었다. 하지만 따로따로 쓸 수도 있다(빈 `ServerSocket()` + `bind()`).
- ★ 자바에는 **`listen()` 메소드가 없다**. `bind()`가 내부적으로 `bind()` → `listen()`을 한다. 그래서 정확히는 자바의 `ServerSocket()`은 `socket()` + `bind()`를 합쳐 놓은 것이고, 그 `bind()` 안에서 `listen()`까지 이루어진다.
- 그다음이 `accept()`이다.

![TCP 서버 구조: 대기 소켓, OS SYN/accept 큐, 통신 소켓과 멀티쓰레드](images/tcp-server-socket-queues.svg)

### java.net 패키지의 주요 클래스

| 클래스 | TCP/UDP | 비고 |
|---|---|---|
| `InetAddress`, `SocketAddress` | TCP/UDP | 주소 객체 생성 |
| `Socket` | TCP | 클라이언트 소켓 구현 (서버에서는 통신 소켓, 3절) |
| `ServerSocket` | TCP | 서버 소켓 구현 |
| `DatagramPacket` | UDP | 송 · 수신 데이터 패킷 (9-2) |
| `DatagramSocket` | UDP | 클라이언트/서버 소켓 구현 (9-2) |

| 주소 클래스 | 하는 일 |
|---|---|
| `InetAddress` | IP 주소를 저장 · 관리한다(포트 번호는 관리하지 않는다). 호스트 이름을 IP 주소로 바꾸는 DNS 관련 메소드를 제공한다. → [6-4 InetAddress 클래스](../week06-socket-overview/6-4-socket-basics.md#5-inetaddress-클래스) |
| `SocketAddress` | IP 주소(호스트 이름) + 포트 번호를 관리한다. 즉 `InetAddress` + 포트 번호이다(실제로 쓰는 것은 하위 클래스 `InetSocketAddress`). → [7-2 SocketAddress와 InetSocketAddress](../week07-tcp-client/7-2-socket-creation-and-connection.md#socketaddress와-inetsocketaddress) |

---

## 2. 서버 소켓 객체 생성

### ServerSocket 생성자

```java
ServerSocket() throws IOException;                         // 특정 포트에 바인딩되지 않은 서버 소켓 생성
ServerSocket(int localPort) throws IOException, BindException;
ServerSocket(int localPort, int queueLimit) throws IOException, BindException;
ServerSocket(int localPort, int queueLimit, InetAddress localAddr) throws IOException, BindException;
```

| 파라미터 | 설명 |
|---|---|
| `localPort` | 지역(서버)의 포트 번호. 0이면 사용 가능한 임의의 번호 할당 |
| `queueLimit` | `accept()`되기 위해 대기하는 최대 클라이언트 수 (아래 4절의 accept 큐 길이) |
| `localAddr` | 소켓에 연결하려는 서버 IP 주소. 지역 인터페이스의 IP 주소 중 하나여야 한다. 다중 인터페이스 호스트에서 특정 인터페이스를 지정할 때 쓴다. `localAddr`이 없는 생성자는 호스트의 **모든 인터페이스**에 연결한다. |

> ⚠ **주의:** 슬라이드에는 두 번째 생성자의 예외가 `throws IOException, IOException`으로 중복되어 있다. 같은 형태의 다른 생성자처럼 `IOException`, `BindException`(이미 쓰는 포트 등)으로 읽으면 된다. `BindException`은 `IOException`의 하위 클래스이다.

📝 어떤 생성자를 쓰나

- **`ServerSocket(포트번호)`** 가 가장 기본적인 방식이다. 왜 서버 IP를 넣지 않을까? "내 IP는 제공하지 않아도, 운영체제가 알아서 내 컴퓨터에 설정된 대로 해 주세요"라는 뜻이다.
- 그다음으로 많이 쓰는 것이 빈 **`ServerSocket()`** 이다. `ServerSocket(포트번호)`는 TCP 옵션을 바꿀 수 없기 때문이다.
- ★ TCP 옵션은 **`socket()`과 `bind()` 사이**, 즉 `bind()` 호출 전에 바꿔야 한다. (클라이언트는 `connect()` 호출 전에 바꿔야 한다고 7주차에 배웠다, [7-2](../week07-tcp-client/7-2-socket-creation-and-connection.md).)

### ServerSocket 주요 메소드

| 메소드 | 설명 |
|---|---|
| `Socket accept()` | 클라이언트 접속 요청을 기다리다가, 요청이 들어오면 수락하고 **새로운 `Socket` 객체**를 반환 |
| `void close()` | 서버 소켓 종료 |
| `void bind(SocketAddress bindpoint)` | 지역(서버) IP 주소와 포트 번호 설정 |
| `void bind(SocketAddress bindpoint, int queueLimit)` | 위와 같고 accept 큐 길이도 지정 |
| `InetAddress getInetAddress()` | 서버 소켓의 지역 IP 주소 |
| `int getLocalPort()` | 서버 소켓의 지역 포트 번호 (서버가 클라이언트의 접속을 listening하는 포트 번호) |
| `SocketAddress getLocalSocketAddress()` | 서버 소켓의 지역 IP 주소와 포트 번호 |
| `boolean isBound()` | 서버 소켓이 지역 주소에 바인딩되어 있으면 `true` |
| `boolean isClosed()` | 서버 소켓이 닫혀 있으면 `true` |

> ⚠ **주의:** 슬라이드에는 `InetAddress getLocalSocketAddress()`라고 되어 있지만, 실제 반환형은 IP와 포트를 함께 담는 **`SocketAddress`** 이다(출력 예: `0.0.0.0/0.0.0.0:3333`).

- `ServerSocket`의 `getInetAddress()`는 `Socket`과 달리 **지역** 주소이다. 대기 소켓에는 원격 주소가 없기 때문이다.

### 서버 소켓 생성 예

**예 #1: 지역 포트 번호만 제공** (일반적인 방식)

```java
ServerSocket listenSocket = new ServerSocket(3333);
```

이때 만들어지는 대기 소켓의 소켓 구조체는 다음과 같다(응용 계층의 응용 프로그램과 전송 계층의 TCP 사이에 소켓이 있다).

| 항목 | 값 |
|---|---|
| 지역 IP 주소 | **0.0.0.0** |
| 지역 포트 번호 | **3333** |
| 원격 IP 주소 | * (없음) |
| 원격 포트 번호 | * (없음) |
| 송신 버퍼 | (빈 버퍼) |
| 수신 버퍼 | (빈 버퍼) |

- 제공된 포트 번호가 지역 포트로 들어간다. 대기 소켓은 아직 특정 클라이언트와 연결되지 않았으므로 원격 정보가 없다.
- 생성자로 서버 IP 주소를 줄 수도 있지만 **일반적으로 하지 않는다**.
- 지역 IP 주소를 주지 않으면 호스트의 **모든 인터페이스**로 요청된 연결을 받을 수 있다.
- 특정 IP 주소로 설정하면, 서버 IP 주소가 바뀌거나 다른 서버에서 실행해야 할 때 서버 IP 주소를 다시 설정해야 한다. 📝 컴퓨터가 달라지면 IP도 달라지니 그냥 운영체제에 떠넘긴다.

**Multihomed Host (다중 인터페이스를 갖는 호스트)**

```mermaid
flowchart TB
    APP["응용 프로그램<br/>ServerSocket(3333)<br/>IP = 0.0.0.0"] --- TCP["TCP"] --- IP["IP"]
    IP --- N1["NIC #1"]
    IP --- N2["NIC #2"]
    IP --- N3["NIC #3"]
```

- 다중 인터페이스(NIC)를 갖는 호스트를 Multihomed Host라고 한다. 슬라이드 그림에서는 클라이언트 두 대가 각각 NIC #1과 NIC #3으로 접속하고, 둘 다 같은 응용 프로그램의 소켓으로 들어간다.
- 서버 소켓을 만들 때 IP 주소를 주지 않으면 IP 주소가 **`0.0.0.0`** 으로 설정되고, 호스트의 **모든 인터페이스**에 대해 클라이언트 접속을 기다린다.
- 📝 내부적으로 `socket()`과 `bind()`, 그리고 `listen()`이 이루어진다. 서버의 IP가 설정되어 있을 텐데 왜 `0.0.0.0`일까? 그게 바로 Multihomed Host 때문이다. `0.0.0.0`은 "모든 곳(인터페이스)으로 오는 것을 다 받아 줄게"라는 뜻이고, 운영체제가 `0.0.0.0`으로 알아서 채운다.

> ⚠ **주의:** 슬라이드에는 "Mmultihomed Host"로 오타가 있다. 바른 표기는 **Multihomed Host**이다.

**예 #2: 빈 서버 소켓 + `bind()`로 포트 번호 제공**

```java
ServerSocket listenSocket = new ServerSocket();
SocketAddress addr = new InetSocketAddress(3333);
listenSocket.bind(addr);
```

- 📝 일단 소켓 하나만 만들고(`ServerSocket()`) 나중에 `bind()`를 호출한다. `bind()`가 이루어지기 전에 TCP 옵션을 바꾸려는 것이다.

**예 #3: 빈 서버 소켓 + `bind()`로 IP 주소와 포트 번호 제공**

```java
ServerSocket listenSocket = new ServerSocket();
SocketAddress addr = new InetSocketAddress("223.130.195.200", 3333);
listenSocket.bind(addr);
```

- Multihomed Host 환경에서 **지정된 IP 주소(인터페이스)에 대해서만** 클라이언트 접속을 허용한다.

```mermaid
flowchart BT
    C1["클라이언트 A"] -->|"접속 허용"| N1["NIC #1<br/>(지정한 IP)"]
    C2["클라이언트 B"] -.->|"✘ 접속 불가"| N3["NIC #3"]
    N1 --- IP["IP"]
    N2["NIC #2"] --- IP
    N3 --- IP
    IP --- TCP["TCP"] --- APP["응용 프로그램<br/>bind(223.130.195.200, 3333)"]
```

- 슬라이드 그림에서는 NIC #1로 들어온 접속만 받아들이고, NIC #3으로 들어온 접속은 ✘로 막힌다.

예제 `MakeServerSocket_Example.java`(`new ServerSocket(80)`)는 서버 소켓을 만들고 `ServerSocket Object Created`를 출력한다(강의 자료의 실행 결과). 이 PC에서는 80번을 Windows가 이미 쓰고 있어 `BindException`이 났다. → [실행 결과](code/README.md#서버-소켓-만들기-makeserversocket_example)

---

## 3. 접속 요청 받기 및 소켓 생성

`ServerSocket`의 `accept()` 메소드를 호출한다.

```java
ServerSocket listenSocket = new ServerSocket(3333);
Socket commSocket = listenSocket.accept();
```

| 순서 | 동작 |
|---|---|
| ① | 서버는 `ServerSocket` 객체 생성 (포트 번호 설정) |
| ② | `accept()`를 호출하여 클라이언트 접속 요청 대기 |
| ③ | 클라이언트 접속 요청이 들어옴 |
| ④ | 연결 요청 허용 및 그 클라이언트와 통신을 담당할 **새로운 `Socket` 객체** 생성 |
| ⑤ | 그 `Socket` 객체로 서버와 클라이언트가 통신 |

```mermaid
sequenceDiagram
    participant C as TCP 클라이언트
    participant S as TCP 서버
    Note over S: new ServerSocket()<br/>(대기 소켓)
    Note over S: accept() 호출 → 기다림
    Note over C: new Socket()<br/>(통신 소켓)
    C->>S: 접속 및 연결 (3-way 핸드셰이크)
    Note over S: accept() return<br/>새 Socket 객체 (통신 소켓)
    C->>S: 데이터 송 · 수신
    S->>C: 데이터 송 · 수신
```

### 대기 소켓과 통신 소켓 ★

- `ServerSocket` 객체는 **클라이언트 접속 관련 기능만** 한다. 통신을 담당하지 않으므로 입 · 출력 스트림 관련 메소드가 **없다**.
- 통신은 `Socket` 객체로 한다. 그래서 "`Socket` 클래스가 클라이언트 소켓"이라는 설명은 정확하지 않다. 서버와 클라이언트 사이에 데이터를 송 · 수신하기 위한 **통신용**이라는 설명이 정확하다.
- 이 강의에서는 용어를 다음과 같이 정한다(⚠ 이 강의에서만 쓰는 용어이다).

| 용어 | 클래스 | 역할 |
|---|---|---|
| **대기 소켓** | `ServerSocket` | 접속을 기다리고 연결을 수락한다. (C의 `listen()`으로 바뀐 연결용 소켓) |
| **통신 소켓** | `Socket` | 실제로 데이터를 주고받는다. 서버에서는 `accept()`가 돌려준다. |

📝 `accept()`가 리턴하는 시점

- 서버에서 `new`로 소켓을 만들었고(연결용 대기 소켓), `accept()`를 호출해도 그 시점에 바로 리턴하지 않는다.
- 새 클라이언트가 접속해서 운영체제가 새 소켓을 만들고 3-way 핸드셰이크로 마무리를 지으면, 그때 리턴해서 응용 계층에 통신 소켓을 돌려준다.

### 접속 요청 대기 및 허용 과정

| 단계 | 수행 내용 | 누가 |
|---|---|---|
| 1. `socket()` | 소켓 생성 (빈 껍데기, 통신용) | 응용 |
| 2. `bind()` | 서버 IP 주소와 포트 연결 | 응용 |
| 3. `listen()` | 소켓을 **연결 수신용 소켓으로 전환** (수동 연결 대기 상태, passive listening state). 자바에는 `listen()`이 없고 `bind()`가 한다. | 응용 |
| 4. TCP 3-way handshake | 운영체제가 **통신용 소켓 생성** 및 클라이언트와 TCP 연결 설정 | **운영체제** |
| 5. `accept()` | 응용에서 연결된 클라이언트를 수락하고 통신용 소켓을 반환 | 응용 |

📝 여기까지(1 \~ 3)가 클라이언트 접속을 기다리는 단계이다. 클라이언트가 접속하면 통신용 새 소켓을 만들고 TCP 3-way 핸드셰이크를 해서 연결된다. 여기까지는 아직 **운영체제의 TCP**가 한 일이고 응용 계층이 아니다. 또 새 클라이언트가 접속하면 반복해서 3-way 핸드셰이크를 한다. 응용 계층에서 **`accept()`를 호출해야 응용 계층으로 넘어온다**. 한 번 호출하면 **하나**만 넘어오므로 반복해서 호출해야 한다.

→ 컴퓨터네트워크 [9-3 TCP 3-way 핸드셰이크](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#tcp-3-way-핸드셰이크) · [연결을 맺는 과정 자세히](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결을-맺는-과정-자세히)

---

## 4. SYN 큐와 Accept 큐 ★

운영체제는 **SYN Queue**와 **Accept Queue**의 길이를 각각 따로 관리한다.

| 단계 | 수행 내용 |
|---|---|
| 1. 클라이언트 연결 요청 (SYN) | |
| 2. **SYN Queue** | SYN을 받았지만 아직 연결이 완료되지 않은 요청 (핸드셰이크 진행 중) |
| 3. 3-way handshake 완료 | 운영체제에서 통신용 소켓 생성 및 연결 진행 |
| 4. **Accept Queue** | 연결은 완료되었지만 아직 `accept()`되지 않은 연결 |
| 5. 서버의 `accept()` 호출 | 응용 프로그램에 통신용 소켓 객체 전달. 이후 그 소켓으로 데이터 송수신 |

```mermaid
flowchart LR
    C1["클라이언트<br/>connect()"] -->|"SYN"| SQ["SYN Queue<br/>(핸드셰이크 진행 중)"]
    SQ -->|"3-way 핸드셰이크 완료<br/>통신용 소켓 생성"| AQ["Accept Queue<br/>(연결 완료, accept() 전)"]
    AQ -->|"accept() 한 번에 하나"| APP["서버 응용 프로그램<br/>통신 소켓"]
    subgraph OS["운영체제가 관리"]
        SQ
        AQ
    end
```

- 📝 상대방이 SYN을 보내면 SYN 큐에 저장한다. 운영체제가 3-way 핸드셰이크를 한다. 완료된 연결은 응용 계층에 바로 넘어가지 않는다. `accept()`를 해야 하나씩 넘어가므로, 완료된 것이 많이 쌓이면 어딘가에 대기시켜야 한다. 그것이 **accept 큐**이다. 응용 계층에서 `accept()`할 때까지 기다린다.

### queueLimit 파라미터

- `ServerSocket` 생성자의 `queueLimit`은 연결이 완료되었지만 아직 `accept()`되지 않은 연결의 대기 규모, 즉 **Accept Queue 길이**를 지정한다.
  - 운영체제가 정한 최대값 이하로 설정한다. 입력하지 않으면 운영체제 기본값을 쓴다.
  - Accept Queue가 가득 차면 새 연결 요청의 처리가 지연되거나 실패할 수 있다.
  - 실제 큐의 크기와 동작은 운영체제의 구현 및 설정에 따라 다르다.
- 📝 보통 잘 쓰지 않는다. 굳이 바꿀 이유는 없지만 바꾸고 싶다면 바꿀 수 있다.

### 비교: 예매 사이트의 대기열

동시 접속자가 많은 티켓 예매 사이트는 제한된 사용자에게만 서비스하려고 **예매 대기열**을 쓴다(사용자의 순서를 관리). 보통 `accept()` 후 통신용 소켓 객체를 대기열에 등록하거나, HTTP 요청을 받은 뒤 대기열에 등록하고, 별도의 대기열 서버가 접속 순서를 관리하여 브라우저에 대기 순번과 예상 대기 시간을 보여 준다(사이트마다 구현은 다르다).

| 구분 | 대기하는 대상 | 관리 주체 |
|---|---|---|
| SYN Queue | TCP 연결 요청 후 3-way handshake가 진행 중인 클라이언트 | 운영체제 |
| Accept Queue | TCP 연결이 완료되었지만 아직 `accept()`되지 않은 클라이언트 | 운영체제 |
| 예매 대기열 | 사이트에 접속했지만 예매 서비스를 이용할 차례를 기다리는 사용자 (접속 순번, 대기 인원 등) | 예매 사이트 서버 |

📝 예매 대기열에 들어간 사용자는 이미 `accept()`가 끝난 상태이다. `accept()`를 했기 때문에 통신 소켓의 정보가 채워졌고, 그래야 실제 통신 데이터(대기 순번 등)가 오갈 수 있다. 실제로는 `accept()`하고 HTTP 요청을 받은 다음 대기열 서버에서 멈춰 있다가, 앞사람이 빠져나가면 큐에서 꺼내서 서비스를 해 준다.

★ 대기 번호(예매 대기열), SYN 큐, accept 큐는 **서로 다르다**는 것이 중요하다.

📝 "동시 접속자가 많으면 서버가 다운된다"는 무슨 뜻일까? 실제 서버는 물리적으로 다운되지 않고 동작하는데 서비스가 안 되는 이유는 서버의 처리 능력보다 클라이언트가 많기 때문이다.

| 막히는 곳 | 클라이언트가 겪는 일 |
|---|---|
| ① SYN 큐 오버플로우 | `connect()`를 아무리 해도 연결이 안 된다. 클라이언트 입장에서 먹통 |
| ② accept 큐 오버플로우 | 연결은 되었지만 서버가 `accept()`해 주지 않는다. |
| ③ 예매 대기열 | 접속은 되어 있지만 대기열에서 순서를 기다린다. |

- accept 큐에서는 응용이 `accept()`를 호출해야만 하나를 꺼내서 리턴하므로, 그때 응용 계층에 통신용 소켓이 생긴다.

---

## 5. 통신 소켓 구조체와 소켓 구분

```mermaid
flowchart TB
    subgraph a["(a) 서버 실행 & 대기 소켓"]
        A1["TCP 서버<br/>□ 대기 소켓"]
    end
    subgraph b["(b) 클라이언트 1 접속 & 연결 요청"]
        B0["TCP 서버<br/>□ 대기 소켓"]
        B1["● 클라이언트 1"] -->|"연결 요청"| B0
    end
    subgraph c["(c) 클라이언트 1 연결 완료"]
        C0["TCP 서버<br/>□ 대기 소켓 + ● 통신 소켓 1개"]
        C0 <--> C1["● 클라이언트 1"]
    end
    subgraph d["(d) 클라이언트 1, 2, 3, 4 연결 완료"]
        D0["TCP 서버<br/>□ 대기 소켓 + ● 통신 소켓 4개"]
        D0 <--> D1["● 클라이언트 1"]
        D0 <--> D2["● 클라이언트 2"]
        D0 <--> D3["● 클라이언트 3"]
        D0 <--> D4["● 클라이언트 4"]
    end
    a --> b --> c --> d
```

- (b) 클라이언트의 연결 요청은 **대기 소켓**으로 들어온다. (c) 연결이 끝나면 서버에 그 클라이언트를 담당하는 **통신 소켓**이 새로 생기고, 이후 데이터는 통신 소켓끼리 주고받는다.
- 📝 ★ 서버는 연결용(대기) 소켓을 만들고, 클라이언트는 그 연결용 소켓으로 접속을 시도한다. 그러면 새로운 클라이언트를 위해 통신용 소켓을 만들어 주고 3-way 핸드셰이크를 한다.
- ★ 📝 클라이언트가 4개라면 서버에는 **총 5개**의 소켓(대기 소켓 1 + 통신 소켓 4)이 만들어진다.

**클라이언트 1, 2를 담당하는 통신 소켓 구조체** (서버 IP 223.130.195.200, 포트 3333)

| 항목 | 클라이언트 1 담당 | 클라이언트 2 담당 |
|---|---|---|
| 지역 IP 주소 | 223.130.195.200 | 223.130.195.200 |
| 지역 포트 번호 | **3333** | **3333** |
| 원격 IP 주소 | 202.31.100.10 | 200.10.1.35 |
| 원격 포트 번호 | 50000 | 40000 |
| 송신 버퍼 | (빈 버퍼) | (빈 버퍼) |
| 수신 버퍼 | (빈 버퍼) | (빈 버퍼) |

- 생성된 통신 소켓의 **지역 포트는 대기 소켓의 포트와 같다**. (실행 결과에서도 `Comm: /127.0.0.1, 5000`)
- 원격 정보는 클라이언트가 보낸 **접속 요청 패킷**을 바탕으로 채운다.
- 📝 첫 번째 클라이언트를 담당하는 소켓은 원래 소켓(대기 소켓)의 정보를 가져온다. 두 번째 클라이언트도 지역 IP와 지역 포트는 같지만 원격 IP와 원격 포트가 달라진다.
- 서버는 통신 소켓을 **지역(서버) IP, 지역(서버) 포트, 원격(클라이언트) IP, 원격(클라이언트) 포트** 4가지로 구분한다. 📝 왜 4개나 저장할까? 받은 데이터를 수신 버퍼에 전달하려면 4가지가 전부 같아야 맞는 소켓에게 전달할 수 있기 때문이다.

→ 컴퓨터네트워크 [6-1 연결 지향형 역다중화 (TCP)](../../computer-network/week06-transport-layer/6-1-transport-services-and-multiplexing.md#연결-지향형-역다중화-tcp)

---

## 6. 입 · 출력 스트림 개설 · 송수신 · 소켓 종료

**스트림 개설**: 통신 소켓 객체를 만든 것만으로는 통신할 수 없다. 응용 프로그램과 **통신 소켓**을 연결하는 스트림을 만든다(대기 소켓에는 스트림이 없다).

```java
ServerSocket listenSocket = new ServerSocket(3333);
Socket commSocket = listenSocket.accept();
InputStream is = commSocket.getInputStream();
OutputStream os = commSocket.getOutputStream();
```

- 서버의 출력 스트림은 클라이언트의 입력 스트림과, 서버의 입력 스트림은 클라이언트의 출력 스트림과 짝을 이룬다.

**서버-클라이언트 통신 소켓의 입 · 출력 스트림 연결** (응용 프로그램의 버퍼 ↔ 스트림 ↔ 소켓 버퍼 ↔ TCP, 클라이언트와 서버의 구조가 같다)

```mermaid
flowchart TB
    subgraph CL["TCP 클라이언트"]
        direction TB
        cr["readBuf"] ~~~ cw["writeBuf"]
        crb["수신 버퍼"] -->|"InputStream · read()"| cr
        cw -->|"write() · OutputStream"| csb["송신 버퍼"]
        ctcp["TCP"]
        ctcp -->|"원격으로부터 데이터 수신"| crb
        csb -->|"원격으로 데이터 송신"| ctcp
    end
    subgraph SV["TCP 서버"]
        direction TB
        sr["readBuf"] ~~~ sw["writeBuf"]
        srb["수신 버퍼"] -->|"InputStream · read()"| sr
        sw -->|"write() · OutputStream"| ssb["송신 버퍼"]
        stcp["TCP"]
        stcp -->|"원격으로부터 데이터 수신"| srb
        ssb -->|"원격으로 데이터 송신"| stcp
    end
    ctcp <-->|"인터넷"| stcp
```

- 클라이언트 송신 버퍼의 데이터는 인터넷을 거쳐 서버 수신 버퍼로, 서버 송신 버퍼의 데이터는 클라이언트 수신 버퍼로 간다.

**데이터 송 · 수신**: 클라이언트와 같다(7주차). 입 · 출력 스트림의 `read()` · `write()`로 주고받는다. 데이터의 종류에 따라 바이트 스트림 또는 문자 스트림을 쓰고(채팅처럼 문자열을 주고받으면 문자 스트림), 효율적인 입 · 출력을 위해 버퍼 스트림(Buffered Stream)을 쓴다.

```java
byte[] readBuf = new byte[1024];
int size;
InputStream is = commSocket.getInputStream();
size = is.read(readBuf);                      // 데이터 수신

byte[] writeBuf = new byte[10];
writeBuf[0] = 0x11;                           // writeBuf에 전송할 데이터 저장
OutputStream os = commSocket.getOutputStream();
os.write(writeBuf);                           // 데이터 송신
```

**소켓 종료**: 대기 소켓과 통신 소켓을 따로 닫는다.

```java
commSocket.close();     // 통신 소켓 종료: 클라이언트와 연결을 끊을 때
listenSocket.close();   // 대기 소켓 종료: 서버 프로그램을 끝낼 때
```

| 닫는 것 | 언제 | 결과 |
|---|---|---|
| 통신 소켓 | 클라이언트와 연결을 끝낼 때 | 그 클라이언트와의 연결만 끊긴다. 다른 클라이언트는 그대로. |
| 대기 소켓 | 서버 프로그램을 끝낼 때 | 더 이상 새 접속을 받지 않는다. |

---

## 7. 에코 서버

- 클라이언트: 키보드로 입력한 데이터를 서버에게 전송. 서버: 받은 데이터를 그대로 클라이언트에게 반환. `"quit"`을 입력하면 종료.
- 코드: `EchoServer_TCP.java`. 서버를 먼저 실행하고 `EchoClient_TCP.java`를 실행한다.

| 실행 | 생성자 | 대기 소켓(`Listen:`) | 통신 소켓(`Comm:`) |
|---|---|---|---|
| #1: IP 주소 미제공 | `new ServerSocket(5000)` | `0.0.0.0/0.0.0.0, 5000` | `/127.0.0.1, 5000` |
| #2: IP 주소 제공 | `new ServerSocket(5000, 50, ir)` (`ir` = 127.0.0.1) | `/127.0.0.1, 5000` | `/127.0.0.1, 5000` |

강의 자료의 서버 실행 결과(실행 #1)는 다음과 같다. 클라이언트가 보낸 문장을 받은 그대로 출력한다.

```text
Listen: 0.0.0.0/0.0.0.0, 5000
Waiting for connection...
Comm: /127.0.0.1, 5000
Client: /127.0.0.1, 59566
Hello
This is James.
How are you?
Good bye
```

- `Client:`는 통신 소켓의 원격 IP · 포트(클라이언트의 IP · 포트)이다. 실행 #2에서는 `Client: /127.0.0.1, 59188`이었다(클라이언트 포트는 실행할 때마다 다르다).

📝 여러 클라이언트가 서버에 접속하면?

- `accept()`는 운영체제의 핸드셰이크가 끝난 연결을 **하나 꺼내 오는** 메소드이다. 이 코드에서는 **한 번만** 호출된다. 즉 첫 번째 클라이언트만 서비스하고 두 번째 클라이언트부터는 안 된다.
- 또 다른 문제: **동시에** 서비스할 수 없다. 멀티스레드를 적용해야 한다(아직 배우지 않았다, [12-3 멀티 쓰레드 에코 서버](../week12-multithreading/12-3-multithreaded-servers.md#1-멀티-쓰레드-에코-서버)).
- 멀티스레드 말고 쉽게 하려면 `while`문으로 순차적으로 반복하는 **반복 서버**를 구현할 수 있다. 현실적으로 쓰지는 않는다.

> 💡 **참고:** 실제로 클라이언트 두 개를 동시에 접속시켜 보면, 두 번째 클라이언트도 `Connection successful`까지는 나온다. 연결은 운영체제가 맺어 accept 큐에 넣어 두기 때문이다. 하지만 서버가 꺼내 주지 않으므로 답을 받지 못하고, 서버가 끝나며 대기 소켓을 닫으면 `Connection reset`이 난다. → [실행 결과](code/README.md#에코-서버-echoserver_tcp--echoclient_tcp)

---

## 8. 반복(Iterative) 서버

| 구분 | 반복(Iterative) 서버 | 동시(Concurrent) 서버 |
|---|---|---|
| 서비스 방식 | 클라이언트 **요청 순서대로** 서비스 | 여러 클라이언트의 요청을 **동시에** 서비스 |
| 언제 쓰나 | 서비스 처리 시간이 **짧은** 경우 | 서비스 처리 시간이 **불규칙적인** 경우 |
| 구현 | 서버 프로그램 구현이 단순 | 서버의 다중 처리 기술(멀티스레드 등) 필요 |

**반복 서버 동작**

```mermaid
flowchart TB
    A["ServerSocket()<br/>서버 소켓 생성"] --> B["accept()<br/>클라이언트 접속 대기 & 새 소켓 생성 & TCP 연결"]
    B --> C["I/O Stream<br/>입출력 스트림 개설"]
    C --> D["read()<br/>클라이언트로부터 데이터 수신"]
    D --> E["write()<br/>클라이언트로 데이터 송신"]
    E -->|"quit이 아니면"| D
    E -->|"quit"| F["close()<br/>통신 소켓 종료"]
    F -->|"다음 클라이언트"| B
    F -.->|"서버 종료 시"| G["close()<br/>대기 소켓 종료"]
```

- 서버는 한 번에 **하나의 클라이언트**와 연결해 서비스한다. 입력한 문자열이 `"quit"`이면 서버와 클라이언트의 통신 소켓을 닫고, 서버는 **다음 클라이언트**에게 서비스한다.
- 코드: `EchoServerIterative_TCP.java`. `EchoClient_TCP.java`를 실행해 통신한다.
- 에코 서버와의 차이는 `accept()`부터 `commSocket.close()`까지를 `while (true)`로 감싼 것뿐이다.

강의 자료의 서버 실행 결과는 다음과 같다. 클라이언트 3개가 **차례로** 서비스를 받았다(강의 자료에서는 클라이언트마다 테두리로 묶어 표시했다).

```text
Waiting for connection...

Client #1: Connection successful
Client #1: /127.0.0.1, 57253
RX: Hi. This is James.
RX: bye.
RX: quit

Client #2: Connection successful
Client #2: /127.0.0.1, 57254
RX: Hello. I am Kim.
RX: See you next time.
RX: quit

Client #3: Connection successful
Client #3: /127.0.0.1, 57255
RX: Hi. I am Hong.
RX: bye bye
RX: quit
```

★ 실행해 보면, 앞 클라이언트가 대화하는 동안 접속한 클라이언트는 `Connection successful`까지 나오지만, 앞 클라이언트가 `quit`할 때까지 답을 받지 못한다(이 PC에서 약 2.5초 대기). → [실행 결과](code/README.md#반복-에코-서버-echoserveriterative_tcp)

---

## 9. 서버-클라이언트 프로그램 예제

### 채팅 프로그램

- 서버와 클라이언트가 **교대로 한 번씩** 상대방에게 채팅 문자열을 보내는 간단한 채팅 프로그램이다.
- 문자열 전송 순서: **클라이언트 → 서버 → 클라이언트 → 서버 → …**
- 서버 또는 클라이언트가 입력한 문자열이 `"quit"`이면 양쪽의 통신 소켓을 닫는다. 서버는 반복 서버이므로 다음 클라이언트를 서비스한다.
- 코드: `ChattingClient_TCP.java`, `ChattingServer_TCP.java`. 에코 서버와 달리 서버도 `keyInput`(키보드)에서 답을 읽어 보낸다.
- 강의 자료의 실행 결과에서 클라이언트는 `Connection successful`, 서버는 `Client #1: Connection successful`, `Client #1: /127.0.0.1, 52545`를 출력한 뒤 아래 대화를 양쪽 화면에 똑같이 `Client: …` / `Server: …` 형식으로 보여 준다.

```mermaid
sequenceDiagram
    participant C as 클라이언트
    participant S as 서버
    C->>S: Hello. Server
    S->>C: Hi Client
    C->>S: How are you?
    S->>C: Fine.
    C->>S: quit
    Note over C,S: 통신 소켓 종료 → 서버는 다음 클라이언트 accept()
```

### 계산기 프로그램

- 클라이언트는 수식을 입력받아 서버에게 보내고, 서버는 계산한 뒤 결과를 클라이언트에게 보낸다.
- 입력 양식: **숫자 연산자 숫자** (예: `3 + 5`). 숫자 2개와 연산자 1개(사칙연산 `+`, `-`, `*`, `/`), **연산자 앞뒤로 공백 필요**.
- 서버는 수식 문자열을 `StringTokenizer`로 **공백을 구분자로** 숫자와 연산자를 분리한 뒤 계산한다. 토큰이 3개가 아니면 `"error"`를 보낸다(`10+3` → `error`).
- 코드: `CalculatorClient_TCP.java`, `CalculatorServer_TCP.java`

강의 자료의 실행 결과(클라이언트)는 다음과 같다. 서버 화면에는 같은 내용이 `Equation: 10 + 3` / `Answer: 13` 형식으로 찍힌다.

```text
Connection successful
Enter the equation: 10+3
Answer: error

Enter the equation: 10 + 3
Answer: 13

Enter the equation: 10 - 3
Answer: 7

Enter the equation: 10 * 3
Answer: 30

Enter the equation: 10 / 3
Answer: 3

Enter the equation: quit
```

- `10 / 3`이 `3`인 것은 정수 나눗셈이기 때문이다.

> ⚠ **주의:** 강의 코드의 계산기 서버는 `10 / 0`(`ArithmeticException`)이나 `a + 3`(`NumberFormatException`)을 받으면 예외를 처리하지 않아 **서버 전체가 종료된다**. 지원하지 않는 연산자(`10 % 3`)에는 `0`을 답한다. 예제 코드에서는 `calculate()`에 `try-catch`와 `default`를 넣어 `error`를 보내도록 고쳤다. → [실행 결과와 수정 내용](code/README.md#계산기-프로그램-calculatorserver_tcp--calculatorclient_tcp)

---

## 컴퓨터네트워크 원리 ↔ TCP 서버 소켓 API 1:1 대조

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 융합프로젝트 (자바 소켓 코드) | 연결 포인트 |
|---|---|---|---|
| ★ 3-way 핸드셰이크 | SYN → SYN+ACK → ACK, SYN은 순서 번호 1 소비 ([9-3](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#tcp-3-way-핸드셰이크)) | `new Socket()`/`connect()`가 시작, **운영체제**가 수행, 진행 중 = SYN 큐, 완료 = accept 큐, `accept()`는 꺼내기만 | `accept()`가 핸드셰이크를 하는 것이 아니라 완료된 연결을 큐에서 꺼낼 뿐이다. |
| ★ 연결 구분 (역다중화) | TCP 역다중화 = 출발지 · 목적지 IP와 포트 **4개** ([6-1](../../computer-network/week06-transport-layer/6-1-transport-services-and-multiplexing.md#연결-지향형-역다중화-tcp)) | 대기 소켓 1 + 통신 소켓 n, 통신 소켓은 서버 포트가 모두 같다 | 서버 포트가 같아도 상대 IP · 포트가 다르면 다른 통신 소켓이다. |
| NAT · PAT | 공인 IP 하나 + 포트로 내부 호스트 구분 ([11-1](../../computer-network/week11-ip-protocol/11-1-nat.md#nat-오버로딩-pat)) | 서버가 보는 상대 주소 = `socket.getInetAddress()` · `getPort()` | 사설망 클라이언트는 서버에 **공인 IP와 라우터가 바꾼 포트**로 보인다. |
| TCP 응용 프로토콜 | BGP TCP 179 ([13-3](../../computer-network/week13-dynamic-routing/13-3-bgp.md)), SMTP · HTTP | `new ServerSocket(179)` → `accept()` | 신뢰성 · 순서가 필요한 긴 세션은 TCP 서버 소켓으로 구현한다. |

---

## 종합 연습문제

### 문제 1. TCP 서버 소켓과 4가지 구분자

> 서버(`223.130.195.200`)가 `new ServerSocket(3333)`으로 대기하고, 클라이언트 1(`202.31.100.10:50000`)과 클라이언트 2(`200.10.1.35:40000`)가 접속했다.
> ① 서버에 있는 소켓은 몇 개이고 각각 무엇인가? 클라이언트가 4개(또는 5개)라면?
> ② 클라이언트 1을 담당하는 통신 소켓의 지역 IP · 지역 포트 · 원격 IP · 원격 포트는?
> ③ 두 통신 소켓의 지역 포트가 같은데 서버는 어떻게 둘을 구분하는가?
> ④ C의 `socket()` → `bind()` → `listen()` → `accept()`에 대응하는 자바 코드를 쓰라.

<details><summary><b>정답 보기</b></summary>

① **3개**: 대기 소켓(`ServerSocket`) 1 + 통신 소켓(`Socket`) 2. 클라이언트가 4개면 **5개**, 5개면 **6개**(`n + 1개`).
② 지역 **`223.130.195.200 : 3333`**, 원격 **`202.31.100.10 : 50000`**
③ 지역 IP · 지역 포트 · **원격 IP · 원격 포트** 4가지로 구분한다. 원격 정보가 다르다.
④ `ServerSocket listenSocket = new ServerSocket(3333);` (socket + bind, 내부적으로 listen) → `Socket commSocket = listenSocket.accept();`

</details>

<details><summary><b>풀이 보기</b></summary>

| 소켓 | 종류 | 지역 IP : 포트 | 원격 IP : 포트 | 하는 일 |
|---|---|---|---|---|
| `ServerSocket` | 대기 소켓 | `223.130.195.200 : 3333` (또는 `0.0.0.0`) | (없음) | 연결 요청만 받음 (스트림 없음) |
| 통신 소켓 1 | `Socket` | `223.130.195.200 : 3333` | **`202.31.100.10 : 50000`** | 클라이언트 1과 송수신 |
| 통신 소켓 2 | `Socket` | `223.130.195.200 : 3333` | **`200.10.1.35 : 40000`** | 클라이언트 2와 송수신 |

- 소켓 수 = 대기 1 + 클라이언트 수(`n + 1`).
- 통신 소켓의 **지역 포트는 대기 소켓과 같다(3333)**. 들어온 세그먼트의 출발지 IP · 포트(원격)로 통신 소켓을 구분한다(TCP 역다중화).
- 자바에는 `listen()` 메소드가 없으며 `new ServerSocket(port)` 또는 `bind()`가 내부적으로 `listen()`까지 수행한다. 클라이언트는 지역 포트를 OS가 동적 범위에서 자동 할당하므로 `bind()` 없이 `connect()`한다.

</details>

### 문제 2. SYN 큐 · accept 큐 · 예매 대기열

> ① TCP 3-way 핸드셰이크를 수행하는 주체는 누구이며, 연결 과정 중 운영체제 커널이 관리하는 두 큐(진행 중 큐 / 완료 후 `accept()` 대기 큐)의 이름을 쓰라.
> ② 서버가 `accept()`를 **한 번만** 호출하는 에코 서버이다. 클라이언트 1이 대화하는 중에 클라이언트 2가 `new Socket(...)`을 실행했다. 클라이언트 2의 연결은 성공하는가? 클라이언트 2가 보낸 메시지에 답을 받는가?
> ③ 다음 상황에서 클라이언트가 겪는 일을 연결하라: (가) SYN 큐 오버플로우 (나) accept 큐 오버플로우 (다) 예매 대기열
> (ㄱ) 접속은 되어 있지만 서비스 차례를 기다린다. (ㄴ) `connect()`를 아무리 해도 연결이 안 된다. (ㄷ) 연결은 되었지만 서버가 `accept()`해 주지 않는다.
> ④ `ServerSocket(port, queueLimit)`의 `queueLimit`은 어느 큐의 길이인가?

<details><summary><b>정답 보기</b></summary>

① 수행 주체: **운영체제(커널 TCP 스택)** / 진행 중 큐: **SYN 큐** / 완료 후 대기 큐: **accept 큐**
② 연결은 **성공한다**(`Connection successful`). 그러나 서버가 그 연결을 `accept()`하지 않으므로 **답을 받지 못한다**.
③ (가) – **(ㄴ)**, (나) – **(ㄷ)**, (다) – **(ㄱ)**
④ **accept 큐** (연결은 완료되었지만 아직 `accept()`되지 않은 연결의 대기 규모)

</details>

<details><summary><b>풀이 보기</b></summary>

| 순서 | 클라이언트 2 | 서버 운영체제 | 서버 응용 |
|:-:|---|---|---|
| 1 | `new Socket()` → SYN 전송 | SYN 수신 → **SYN 큐**에 넣고 SYN+ACK | 클라이언트 1과 대화 중 |
| 2 | SYN+ACK 수신, ACK 전송 → `new Socket()` **리턴(성공)** | ACK 수신 → 핸드셰이크 완료 → **accept 큐**로 이동 | (`accept()` 재호출 안 함) |
| 3 | 메시지 `write()` → 서버 수신 버퍼에 도착 | 수신 버퍼에 보관 | 아무도 읽지 않음 → **응답 없음** |

- ★ 3-way 핸드셰이크는 응용이 아니라 **운영체제**가 한다. `accept()`는 완료된 연결을 accept 큐에서 하나씩 꺼낼 뿐이다.
- SYN 큐(핸드셰이크 진행 중, OS), accept 큐(완료 · `accept()` 전, OS), 예매 대기열(`accept()` 뒤 서비스 차례 대기, 응용 서버) 세 가지는 **서로 다르다**.

</details>

### 문제 3. [네트워크 연계] PAT 뒤의 클라이언트

> 사설망 `192.168.0.0/24`의 PC 3대(`192.168.0.11` · `.12` · `.13`)가 PAT 라우터(공인 IP `203.0.113.7`)를 거쳐 서버 `198.51.100.5:9000`에 접속했다. 라우터는 내부 포트를 각각 `5001` · `5002` · `5003`으로 바꾼다.
> ① 서버 프로그램에 만들어진 TCP 소켓은 모두 몇 개인가?
> ② 서버의 통신 소켓에서 `getInetAddress()`와 `getPort()`가 돌려주는 값은?
> ③ 서버는 세 연결을 무엇으로 구분하는가?

<details><summary><b>정답 · 풀이 보기</b></summary>

① **4개** (대기 소켓 1 + 통신 소켓 3)
② 세 소켓 모두 `getInetAddress()` = **`203.0.113.7`**, `getPort()` = 각각 **`5001` · `5002` · `5003`**
③ `(서버 IP, 서버 포트 9000, 상대 IP 203.0.113.7, 상대 포트)` 4개 값. 앞의 세 값이 모두 같으므로 **상대 포트**로 구분된다.

- 서버는 사설 IP(`192.168.0.x`)를 볼 수 없으며, PAT 라우터가 변환한 공인 IP와 포트를 원격 주소로 본다. 응답이 `203.0.113.7:5001`로 돌아가면 라우터가 NAT 테이블을 보고 내부 PC로 되돌린다.

</details>

### 문제 4. O / X 함정 확인

> 1. 자바의 `ServerSocket` 클래스에는 C/C++의 `listen()`에 해당하는 `listen()` 메소드가 별도로 존재한다.
> 2. TCP 서버에 클라이언트 5명이 동시에 접속해 통신 중이면, 서버 측에는 총 6개의 소켓이 열려 있다.
> 3. 서버 IP를 지정하지 않고 바인딩하면 `0.0.0.0`(모든 인터페이스)에 바인딩된다.
> 4. 3-way 핸드셰이크는 서버 응용이 `accept()`를 호출할 때 시작된다.
> 5. 통신 소켓은 클라이언트와의 통신이 끝날 때, 대기 소켓은 서버가 끝날 때 닫는다.
> 6. BGP 라우터 프로그램을 자바로 만든다면 `ServerSocket(179)`로 연결을 받는다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 | 3 | 4 | 5 | 6 |
|:-:|:-:|:-:|:-:|:-:|:-:|
| **X** | **O** | **O** | **X** | **O** | **O** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | 자바는 C의 `bind()` + `listen()`을 `bind()`(또는 포트 생성자) 하나로 합쳤다. | 자바 `ServerSocket`에는 `listen()` 메소드가 **없다**. |
| 2 | O | 대기 소켓 1 + 통신 소켓 5 = 6개(`n + 1`). | |
| 3 | O | IP를 생략하면 와일드카드 주소 `0.0.0.0`에 바인딩되어 Multihomed Host의 모든 인터페이스 접속을 받는다. | |
| 4 | X | 핸드셰이크는 OS가 `bind()`(`listen`) 이후 바로 처리해 accept 큐에 넣어 둔다. | `accept()`는 완료된 연결을 accept 큐에서 **꺼낼 뿐**이다. |
| 5 | O | 반복 서버는 `while (true) { 통신 소켓 = accept(); … 통신 소켓.close(); }` 구조이고, 대기 소켓은 서버 종료 시 닫는다. | |
| 6 | O | BGP는 전송 계층으로 **TCP 179**를 사용한다. | |

</details>

---

[🏠 9주차 학습 가이드](README.md) · 다음: [9-2. UDP ▶](9-2-udp.md)
