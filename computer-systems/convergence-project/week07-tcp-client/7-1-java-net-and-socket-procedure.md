# 7-1. 자바 네트워크 패키지와 소켓 프로그래밍 절차

[🏠 7주차 학습 가이드](README.md) · 다음: [7-2. Socket 생성과 연결 ▶](7-2-socket-creation-and-connection.md)

---

## 1. 자바 네트워크 관련 패키지

| 패키지 | 내용 | 계층 |
|---|---|---|
| `java.io` | 데이터 입 · 출력 관련 클래스 | |
| `java.net` | 네트워크 프로그래밍 관련 클래스 (`Socket`, `ServerSocket`, `DatagramSocket` 등) | **전송 계층** (TCP · UDP를 골라 직접 쓴다) |
| `java.rmi` | 네트워크 프로그래밍 관련 클래스. RMI = Remote Method Invocation(원격 메소드 호출) | 응용 계층 |

📝 수업 설명

- HTTP는 클라이언트가 데이터를 요청하고 가져오기만 하면 되는, 형태가 정해진 통신이다. RMI는 HTTP보다는 유연하지만 역시 거의 고정되어 있고 **자바에서만** 제공되므로 자바 프로그램끼리 통신할 때만 쓸 수 있다. 그래서 이 수업에서는 RMI를 쓰지 않고, `java.net`으로 TCP와 UDP를 직접 골라서 쓴다.
- `URL`처럼 HTTP와 관련된 클래스도 다루지 않는다.
- 소켓은 유닉스(C 언어로 개발된 운영체제)에서 처음 만들어졌다. 그래서 모든 언어의 소켓 API가 C 언어의 구조를 따르고, 언어마다 조금씩 다듬었을 뿐이다. 자바의 소켓도 내부적으로는 C의 소켓과 똑같이 동작한다.

---

## 2. java.net 패키지의 주요 클래스

| 분류 | 클래스 | 기능 |
|---|---|---|
| 주소 | `InetAddress` | IP 주소 저장 · 관리 (포트 번호는 관리하지 않는다). DNS 관련 메소드 제공(호스트 이름 → IP 주소) |
| | `SocketAddress` | IP 주소(호스트 이름) + 포트 번호 관리. = `InetAddress` + 포트 번호 |
| 소켓 | `DatagramPacket` | UDP 데이터 패킷을 만들고 보관 |
| | `DatagramSocket` | UDP 서버 **및** 클라이언트 소켓 |
| | `ServerSocket` | TCP 서버 소켓 |
| | `Socket` | TCP 클라이언트 소켓 |
| URL | `URL`, `URLConnection`, `URLEncoder`, `URLDecoder` | URL 표현, URL 객체와 응용 프로그램 사이의 통신, URL 인코딩 · 디코딩 (이 수업에서는 다루지 않는다) |

### java.net 패키지의 클래스 계층

슬라이드 4쪽의 그림이다. `java.net`의 클래스는 대부분 `java.lang.Object`를 바로 상속하고, 예외 클래스는 `java.io.IOException`을 상속한다.

```text
java.lang.Object
 ├─ ContentHandler
 ├─ DatagramPacket
 ├─ DatagramSocket ──── MulticastSocket
 ├─ DatagramSocketImpl
 ├─ InetAddress
 ├─ NetworkInterface
 ├─ ServerSocket
 ├─ Socket
 ├─ SocketAddress ───── InetSocketAddress
 ├─ SocketImpl
 ├─ URI
 ├─ URL
 ├─ URLConnection ───── HttpURLConnection, JarURLConnection
 ├─ URLEncoder
 ├─ URLDecoder
 └─ URLStreamHandler

java.io.IOException
 ├─ MalformedURLException
 ├─ ProtocolException
 ├─ SocketException ─── BindException, ConnectException,
 │                      NoRouteToHostException, PortUnreachableException
 ├─ UnknownHostException
 └─ UnknownServiceException
```

- `SocketAddress`는 추상 클래스이고, 실제 객체는 하위 클래스 `InetSocketAddress`로 만든다(7-2).
- 소켓 예외는 모두 `IOException`의 하위 클래스이다. 연결 실패(`ConnectException`)와 바인딩 실패(`BindException`)는 `SocketException`의 하위 클래스이므로, 예제 코드에서 `catch (SocketException e)` 하나로 둘 다 잡힌다.

★ 이 수업에서 실제로 쓰는 것은 다음 **6가지**이다.

| 클래스 | TCP/UDP | 비고 |
|---|---|---|
| `InetAddress` | TCP/UDP | 주소 객체 생성 |
| `SocketAddress` | TCP/UDP | 주소 객체 생성 |
| `Socket` | TCP | 클라이언트 소켓 구현 |
| `ServerSocket` | TCP | 서버 소켓 구현 |
| `DatagramPacket` | UDP | 송 · 수신 데이터 패킷 |
| `DatagramSocket` | UDP | 클라이언트/서버 소켓 구현 |

- TCP는 서버 소켓(`ServerSocket`)과 클라이언트 소켓(`Socket`)이 따로 있지만, UDP는 서버와 클라이언트가 같은 `DatagramSocket`을 쓴다. 이유는 아래 3절에 있다.

---

## 3. TCP와 UDP 비교

| 구분 | TCP | UDP |
|---|---|---|
| 자바 클래스 | `Socket`, `ServerSocket` | `DatagramSocket` |
| 연결 | 필요 | 불필요 |
| 서버의 기본 역할 | 연결 요청을 수락한 뒤 **클라이언트별로 별도 소켓** 사용 | **하나의 소켓**으로 여러 클라이언트의 데이터그램 처리 |
| 송신자 식별 | 연결된 소켓으로 구분 | 패킷의 IP 주소와 포트로 구분 |
| 데이터 전송 | 바이트 스트림 | 독립적인 데이터그램 |

### 서버와 클라이언트의 구분

- **TCP**는 한쪽이 먼저 기다리고(서버), 다른 쪽이 먼저 연결을 요청한다(클라이언트). 둘의 역할이 다르므로 클래스도 다르다.
- **UDP**는 연결 작업이 없다. "이쪽이 서버, 저쪽이 클라이언트"라는 구분이 소켓에는 없고 기능도 같다. 그래서 클래스가 하나(`DatagramSocket`)이다. UDP에서는 데이터를 먼저 받으려고 기다리는 쪽(포트 번호를 정해 둔 쪽)이 서버, 먼저 보내는 쪽이 클라이언트가 된다.

### 클라이언트별 별도 소켓 (TCP) ★

- TCP 서버는 연결 요청을 수락한 뒤 **클라이언트마다 새 소켓**을 만들어 준다. 클라이언트 수만큼 소켓이 늘어난다.
- 예: HTTP 서버의 포트 번호는 80이다. 그런데 80번 소켓은 **접속만 담당**한다. 연결을 맺은 다음 새 소켓을 만들고 "이제 이 소켓과 통신하세요"라고 넘긴다.
- UDP는 처음 만든 소켓 하나로 모든 클라이언트와 통신한다.

### 수신 데이터를 어느 소켓으로 보낼까 (소켓의 구분자)

운영체제는 받은 데이터를 알맞은 소켓의 수신 버퍼로 넘겨야 한다. 무엇으로 소켓을 구분할까?

| 프로토콜 | 구분자 | 이유 |
|---|---|---|
| UDP | **수신자 포트 번호** 하나 | 소켓이 하나뿐이므로 패킷에 들어 있는 수신자 포트만 보면 된다. |
| TCP | **수신자 IP, 수신자 포트, 송신자 IP, 송신자 포트** 4가지 모두 | 아래 설명 참고 |

📝 TCP에서 4가지가 모두 필요한 이유

- 클라이언트가 접속할 때마다 새로 만들어지는 소켓도 포트 번호가 모두 80이다(80, 80, 80, …). 포트만으로는 구분할 수 없다.
- 수신자 IP + 수신자 포트? 서버의 소켓들은 수신자 IP도 모두 같으므로 안 된다.
- 송신자 IP + 수신자 포트? PC 한 대에서 웹 브라우저 창을 여러 개 띄울 수 있으므로 안 된다.
- ★ 그래서 **수신자 IP, 수신자 Port, 송신자 IP, 송신자 Port 4가지**가 전부 있어야 TCP 소켓을 구분할 수 있다.
- 즉 처음 만든 접속 담당 소켓에는 내 쪽 정보(포트)만 있고, 클라이언트 때문에 새로 만들어진 소켓에는 4가지 정보가 모두 들어 있다.

→ 컴퓨터네트워크 [6-1 다중화와 역다중화](../../computer-network/week06-transport-layer/6-1-transport-services-and-multiplexing.md#3-다중화와-역다중화)(비연결형 · 연결 지향형 역다중화, 4-튜플)

### 상대방 정보는 누가 채우나

- **UDP**는 소켓이 수신자가 누구인지 기억하지 않는다. 데이터를 보낼 때마다 **개발자가** "수신자는 누구입니다"를 계속 채워 줘야 한다.
- **TCP**는 연결할 때 상대가 누구인지 소켓에 저장된다. **운영체제가** 자동으로 채워 주므로 이후에는 데이터만 넘기면 된다.

---

## 4. TCP 소켓 프로그래밍 절차 (C/C++)

| 순서 | 주체 | 함수 | 하는 일 |
|---|---|---|---|
| ① | 서버 | `socket()` | 새 소켓 생성 |
| ② | 서버 | `bind()` | 자신의 IP 주소와 포트 번호 설정 |
| ③ | 서버 | `listen()` | 클라이언트의 TCP 연결 요청 대기 |
| ④ | 클라이언트 | `socket()` | 서버와 통신할 새 소켓 생성 |
| ⑤ | 클라이언트 | `connect()` | 서버에 TCP 연결 요청. **서버의 IP 주소와 포트 번호**를 준다. |
| ⑥ | 서버 | `accept()` | 클라이언트의 연결 요청 허용 |
| ⑦ | 서버, 클라이언트 | `send()` & `recv()` | 데이터 송 · 수신 반복 |
| ⑧ | 서버, 클라이언트 | `close()` | TCP 연결 종료 |

```mermaid
sequenceDiagram
    participant C as 클라이언트
    participant S as 서버
    Note over S: ① socket()<br/>② bind() (IP · 포트 고정)<br/>③ listen() (접속 대기)
    Note over C: ④ socket()
    C->>S: ⑤ connect(서버 IP, 서버 포트)
    Note over S: ⑥ accept() → 이 클라이언트 전담 소켓
    loop ⑦ 데이터 송 · 수신 반복
        C->>S: 클라이언트 send() → 서버 recv()
        S->>C: 서버 send() → 클라이언트 recv()
    end
    C-->S: ⑧ close() (TCP 종료)
```

- 슬라이드 9쪽 그림에서 서버는 `socket()` → `bind()` → `listen()` → `accept()` → `recv()` ⇄ `send()` → `close()`, 클라이언트는 `socket()` → `connect()` → `send()` ⇄ `recv()` → `close()` 순서이다. `connect()` → `accept()` 사이가 **TCP 연결**, `send()` → `recv()`가 **데이터 송 · 수신**, 양쪽 `close()`가 **TCP 종료**이다.

📝 수업 설명

- 서버와 클라이언트의 가장 큰 차이는 **서버가 먼저 실행되어 클라이언트가 접속하기를 기다린다**는 것이다. 데이터를 주고받는 부분은 똑같다.
- 빈 소켓을 만드는 `socket()`은 양쪽이 같다.
- `bind()`: 서버는 IP와 포트 번호가 보통 고정되어 있다. 미리 만든 소켓에 이를 저장한다. 클라이언트는 `bind()`를 하지 않는다. 운영체제가 알아서 랜덤하게 포트를 할당해 준다. 클라이언트에서도 `bind()`를 쓸 수는 있지만 문제가 생길 확률이 높다(이미 쓰는 포트와 겹치는 등).
- `listen()`: 클라이언트가 접속하기를 기다린다. `connect()`: "서버에 연결할게요." `accept()`: "승인하고, 이 클라이언트를 전담하는 새 소켓을 만들어 줄게."
- ★ 클라이언트가 **무조건** 서버로 `connect()`를 시도한다. 서버는 미리 고정 IP와 포트를 `bind()`로 설정하고 `listen()`으로 클라이언트를 기다린다.
- `connect()`가 실제로 하는 일이 TCP의 3-way 핸드셰이크이다. → 컴퓨터네트워크 [9-3 TCP 3-way 핸드셰이크](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#tcp-3-way-핸드셰이크)

---

## 5. TCP 소켓 프로그래밍 절차 (자바)

자바는 C의 함수 여러 개를 생성자 하나로 묶었다. 내부적으로는 C와 똑같다.

| C/C++ | 자바 | 비고 |
|---|---|---|
| 서버 `socket()` + `bind()` + `listen()` | `new ServerSocket(port)` | 3개를 한 번에 |
| 서버 `accept()` | `serverSocket.accept()` | 통신용 `Socket` 객체를 돌려준다. |
| 클라이언트 `socket()` + `connect()` | `new Socket(host, port)` | 2개를 한 번에 |
| `send()` | `OutputStream`의 `write()` | 기능 동일 |
| `recv()` | `InputStream`의 `read()` | 기능 동일 |
| `close()` | `close()` | |

| 순서 | 주체 | 하는 일 |
|---|---|---|
| ① | 서버 | `ServerSocket`: 새 소켓 생성 및 서버 IP 주소 · 포트 번호 설정 |
| ② | 서버 | `accept()`: 클라이언트 접속 대기 |
| ③ | 클라이언트 | `Socket`: 새 소켓 생성 및 서버에 TCP 연결 요청. 서버의 IP 주소와 포트 번호를 준다. |
| ④ | 서버 | `accept()`: 클라이언트와 통신할 새 소켓을 만들고 연결 요청 허용 |
| ⑤ | 서버 | `accept()`가 돌려준 소켓으로 입 · 출력 스트림(`InputStream`, `OutputStream`) 개설 |
| ⑥ | 클라이언트 | `Socket`으로 입 · 출력 스트림 개설 |
| ⑦ | 서버, 클라이언트 | `OutputStream.write()`와 `InputStream.read()`로 송 · 수신 |
| ⑧ | 서버, 클라이언트 | `close()` |

슬라이드 11쪽 그림(C/C++ 그림의 자바판)은 다음과 같다. C/C++과 달리 양쪽 모두 소켓 다음에 **I/O Stream** 단계가 들어간다.

```text
       TCP 서버                              TCP 클라이언트
   ServerSocket()
         │
      accept()   ◀────── TCP 연결 ──────     Socket()
         │                                      │
     I/O Stream                             I/O Stream
         │                                      │
  ┌─▶  read()    ◀───────────────────────    write()  ◀─┐
  │      │              데이터 송 · 수신          │       │
  └──  write()   ───────────────────────▶    read()  ───┘
         │                                      │
      close()    ◀────── TCP 종료 ──────▶    close()
```

슬라이드 13쪽 그림은 같은 절차를 코드로 나타낸 것이다.

```mermaid
flowchart LR
    subgraph CL["클라이언트"]
        c1["clientSocket = new Socket(서버 IP, 서버 port)"] --> c2["clientSocket.getOutputStream()<br/>clientSocket.getInputStream()"]
        c2 --> c3["clientSocket으로 데이터 입출력"] --> c4["clientSocket.close()"]
    end
    subgraph SV["서버"]
        s1["listener = new ServerSocket(서버 port)"] --> s2["socket = listener.accept()"]
        s2 --> s3["socket.getInputStream()<br/>socket.getOutputStream()"]
        s3 --> s4["socket으로 데이터 입출력"] --> s5["socket.close()"]
    end
    c1 -. "접속" .-> s2
    c3 <-. "데이터" .-> s4
```

> ⚠ **주의:** 슬라이드 12쪽은 `ServerSocket`이 "C/C++의 `socket()`과 `bind()`", `accept()`가 "C/C++의 `listen()`과 `accept()`"를 구현한다고 설명한다. 그러나 다음 강의 자료(5-TCP 서버)와 수업 설명대로, 자바의 `ServerSocket`은 `bind()`가 내부적으로 `listen()`까지 한다. 즉 `new ServerSocket(port)`가 끝나면 이미 접속을 받을 수 있는 상태이다. 실제로 서버가 `accept()`를 호출하기 전에도 클라이언트의 `new Socket()`(연결)은 성공한다(9주차 반복 서버 실행 결과에서 확인).

📝 자바에서 다른 점

- C/C++는 응용 계층과 소켓 사이가 자동으로 연결된다. 자바는 그렇지 않아서 **입출력 스트림(I/O Stream)** 을 추가로 만들어 줘야 한다.
- 자바의 스트림은 **단방향**이다. 하드디스크와 응용 프로그램을 연결할 때도 `Writer`는 쓰기만, `Reader`는 읽기만 하므로 두 개를 만든다. 소켓도 똑같이 **송신 버퍼에 연결된 통로**(`getOutputStream()`, 데이터 보내기)와 **수신 버퍼에 연결된 통로**(`getInputStream()`, 데이터 읽어 오기)를 둘 다 만들어야 한다.
- 서버는 왜 포트 번호만 주고 IP는 주지 않을까? 운영체제가 내 컴퓨터의 IP를 읽어서 채워 넣는다. 개발자는 포트 번호만 준다.

---

## 6. TCP 소켓 구조체

소켓마다 크게 **6가지** 정보가 있다. 이 정보는 운영체제가 관리한다.

| 정보 | 설명 |
|---|---|
| 지역(Local) IP 주소 | 통신 당사자(자신)의 IP 주소. 서버 · 클라이언트를 구분하지 않고 현재 컴퓨터의 IP 주소 |
| 지역(Local) 포트 번호 | 자신의 포트 번호 |
| 원격(Remote) IP 주소 | 통신 상대방의 IP 주소 |
| 원격(Remote) 포트 번호 | 통신 상대방의 포트 번호 |
| 송신 버퍼 | 상대방에게 보낼 데이터를 임시 저장 |
| 수신 버퍼 | 상대방에게서 받은 데이터를 임시 저장 |

```mermaid
flowchart LR
    subgraph SV["서버 컴퓨터"]
        sa["응용 프로그램 (서버)"]
        subgraph sk["운영체제: 소켓"]
            s1["지역 IP 주소<br/>지역 포트 번호<br/>원격 IP 주소<br/>원격 포트 번호<br/>수신 버퍼 · 송신 버퍼"]
        end
        sa --- sk
    end
    subgraph CL["클라이언트 컴퓨터"]
        ca["응용 프로그램 (클라이언트)"]
        subgraph ck["운영체제: 소켓"]
            c1["지역 IP 주소<br/>지역 포트 번호<br/>원격 IP 주소<br/>원격 포트 번호<br/>수신 버퍼 · 송신 버퍼"]
        end
        ca --- ck
    end
    sk <-->|"네트워크"| ck
```

📝 수업 설명

- 내 IP와 내 포트는 운영체제가 채워 준다. 상대 IP와 상대 포트는 처음에는 정보가 없다.
- `connect()`가 되면 상대 IP · 포트가 채워진 **새 소켓**이 만들어진다. **연결을 담당하는 소켓**(서버의 대기 소켓)에는 상대 정보가 채워지지 않는다.
- 즉 소켓에는 **통신용**과 **연결용** 2가지가 있다. 자세한 내용은 9주차 TCP 서버([9-1 접속 요청 받기 및 소켓 생성](../week09-tcp-server-udp/9-1-tcp-server.md#3-접속-요청-받기-및-소켓-생성))에서 다룬다.

---

[🏠 7주차 학습 가이드](README.md) · 다음: [7-2. Socket 생성과 연결 ▶](7-2-socket-creation-and-connection.md)
