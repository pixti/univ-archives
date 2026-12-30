# 9-2. UDP (DatagramSocket · DatagramPacket · Connected UDP)

[🏠 9주차 학습 가이드](README.md) · [◀ 9-1. TCP 서버](9-1-tcp-server.md) · 다음 주차: [10주차 프로그램 구현 개선과 소켓 옵션 ▶](../week10-socket-options/README.md)

---

## 1. UDP 소켓 프로그래밍 절차 (C/C++)

| 순서 | 주체 | 함수 | 하는 일 |
|---|---|---|---|
| ① | 서버 | `socket()` | 새 소켓 생성 |
| ② | 서버 | `bind()` | 자신의 IP 주소와 포트 번호 설정 |
| ③ | 클라이언트 | `socket()` | 서버와 통신할 새 소켓 생성 (`bind()` 없음, 운영체제가 설정) |
| ④ | 서버, 클라이언트 | `sendto()` & `recvfrom()` | 데이터 송 · 수신 반복. **보낼 때마다** 상대방 IP 주소와 포트 번호를 주고, **받을 때마다** 상대방 IP 주소와 포트 번호를 확인한다. |
| ⑤ | 서버, 클라이언트 | `close()` | 소켓 종료 |

```mermaid
sequenceDiagram
    participant C as UDP 클라이언트
    participant S as UDP 서버
    Note over S: socket()<br/>bind() (서버 IP · 포트)
    Note over C: socket()
    C->>S: sendto(데이터, 서버 IP, 서버 포트)
    Note over S: recvfrom() → 데이터 + 보낸 쪽 IP · 포트
    S->>C: sendto(데이터, 클라이언트 IP, 클라이언트 포트)
    Note over C: recvfrom()
    Note over C,S: close()
```

### TCP 절차와 비교

- UDP 서버와 클라이언트는 **서로 연결하지 않는다**. 그래서 TCP의 연결 관련 함수를 쓰지 않는다.
  - 서버: `listen()`, `accept()` 없음
  - 클라이언트: `connect()` 없음
  - 📝 소켓을 만들고 나서 데이터를 **바로** 주고받는다.
- 연결하지 않으므로 송 · 수신 함수도 다르다.

| 구분 | TCP | UDP |
|---|---|---|
| 상대방 정보 | 연결 과정에서 소켓 구조체에 상대방 IP 주소와 포트 번호를 저장한다. 상대방을 **항상 알고 있다**. | 소켓 구조체에 상대방 IP 주소와 포트 번호를 저장하지 않는다. 상대방을 **모른다**. |
| 송신할 때 | 상대방 정보를 따로 줄 필요가 없다. | **보낼 때마다** 상대방 정보를 줘야 한다. |
| 함수 | `send()`, `recv()` | `sendto()`, `recvfrom()` |

📝 `sendto()`는 "나는 **누구에게** 보낸다", 즉 상대방 IP와 포트를 함께 보낸다. TCP에서는 `to` 없이 `send()`만 쓰는데 UDP는 왜 포함시킬까?

- 소켓 구조체에는 나의 IP, 나의 포트 번호, 상대방 IP, 상대방 포트 번호, 송신 버퍼, 수신 버퍼가 들어간다.
- **TCP 서버**: 나의 IP · 포트는 `bind()`로 채워진다. 클라이언트가 접속해 오면 통신용 소켓 하나가 서버 정보를 그대로 가져오고, 클라이언트 정보는 클라이언트가 보내 준 것으로 채운다. **TCP 클라이언트**: 빈 소켓을 만들 때 운영체제가 내 정보를 채우고, `connect()`할 때 상대 정보가 채워진다. `connect()`가 끝나면 이미 소켓 안에 정보가 다 있다. 그래서 응용 계층은 **데이터만** 보내면 된다.
- **UDP**: `connect()`를 맺지 않는다. 서버의 내 IP · 포트, 클라이언트의 내 IP · 포트는 운영체제가 채우지만, 상대의 IP · 포트는 기본적으로 **채워지지 않는다**. 그래서 응용 계층이 순수 데이터만이 아니라 **상대 IP, 상대 포트까지** 항상 제공해야 한다.
- 받을 때도 마찬가지이다. 운영체제(UDP)는 데이터만이 아니라 패킷에 들어 있던 **송신자의 IP · 포트를 같이 첨부해서** 응용 계층에 넘겨준다. 그래야 응용 계층이 누구의 데이터를 받았는지 알 수 있다.
- ★ `sendto()` · `recvfrom()` = **Data + IP + Port**. TCP와 UDP의 가장 큰 차이점이다.

---

## 2. UDP 소켓 구조체: 정보를 설정하는 시점

TCP와 UDP의 소켓 구조체는 같지만 **정보를 설정하는 시점**이 다르다.

| 구분 | 지역 IP · 포트 | 원격 IP · 포트 |
|---|---|---|
| TCP | 연결 후 통신 소켓에 저장 | 연결 후 통신 소켓에 저장 (계속 유지) |
| UDP 서버 | `bind()`로 저장 | **저장하지 않음** |
| UDP 클라이언트 | `sendto()`로 처음 보낼 때 운영체제가 자동 저장 (한 번) | `sendto()`의 파라미터로 받은 값을 **임시 저장** → 전송이 끝나면 **삭제** |

```mermaid
flowchart LR
    subgraph SV["UDP 서버"]
        s["지역 IP 주소 ✔<br/>지역 포트 번호 ✔<br/>원격 IP 주소 ✘<br/>원격 포트 번호 ✘<br/>수신 버퍼 · 송신 버퍼"]
    end
    subgraph CL["UDP 클라이언트"]
        c["지역 IP 주소 ✔<br/>지역 포트 번호 ✔<br/>원격 IP 주소 ✘<br/>원격 포트 번호 ✘<br/>수신 버퍼 · 송신 버퍼"]
    end
    SV <-->|"네트워크"| CL
```

- 원격 IP 주소와 포트 번호는 관리하지 않는다.
- 💡 위 표의 "처음 보낼 때"는 C/C++ 기준이다. 자바의 `new DatagramSocket()`은 생성자 안에서 바로 임의 포트에 바인딩한다(이 PC에서 생성 직후 `getLocalPort()` → `58333`, 지역 주소 `0:0:0:0:0:0:0:0`).
- 📝 ★ UDP는 데이터를 보내는 **그 순간에만** 상대 정보가 채워져서 소켓이 완성되고, 데이터가 빠져나가면 **삭제**된다. 순간적으로만 유지했다가 지운다는 것이 중요하다.

---

## 3. UDP 소켓 프로그래밍 절차 (자바)

| 순서 | 주체 | 하는 일 |
|---|---|---|
| ① | 서버 | `DatagramSocket`: 새 소켓 생성 및 서버의 IP 주소 · 포트 번호 설정 (C/C++의 `socket()`과 `bind()`) |
| ② | 클라이언트 | `DatagramSocket`: 서버와 통신할 새 소켓 생성 |
| ③ | 서버, 클라이언트 | 데이터 송 · 수신용 `DatagramPacket` 객체 생성. 데이터를 저장할 **버퍼**와 **원격 IP 주소 · 포트 번호**를 담는다. |
| ④ | 서버, 클라이언트 | `DatagramSocket`의 `send()`와 `receive()`로 `DatagramPacket`을 주고받는다. **TCP와 달리 입 · 출력 스트림을 개설하지 않는다.** |
| ⑤ | 서버, 클라이언트 | `close()` |

```mermaid
sequenceDiagram
    participant S as UDP 서버
    participant C as UDP 클라이언트
    Note over S: DatagramSocket() 소켓 생성<br/>DatagramPacket() 데이터그램 패킷 생성
    Note over C: DatagramSocket() 소켓 생성<br/>DatagramPacket() 데이터그램 패킷 생성
    Note over S: receive() 클라이언트로부터 데이터 수신 (기다림)
    loop 데이터 송 · 수신 반복
        C->>S: send() 서버로 데이터 송신 → 서버 receive()
        S->>C: send() 클라이언트로 데이터 송신 → 클라이언트 receive()
    end
    Note over S,C: close() 소켓 종료
```

- 자바의 UDP 서버와 클라이언트 프로그램은 **순서가 같은 5단계**(`DatagramSocket()` → `DatagramPacket()` → 송 · 수신 → `close()`)이다. 다른 점은 서버가 `receive()`로 먼저 기다리고, 클라이언트가 `send()`로 먼저 보낸다는 것뿐이다(6절).
- 사용하는 java.net 클래스(`InetAddress` · `SocketAddress` · `DatagramPacket` · `DatagramSocket`)와 주소 클래스 설명은 [9-1의 java.net 패키지 표](9-1-tcp-server.md#javanet-패키지의-주요-클래스)와 같다.
- 📝 `DatagramPacket()`은 **D(데이터) + IP + Port** 3가지 정보를 저장하는 객체이다. 응용 계층이 상대 정보를 알아야 하기 때문이다. TCP는 데이터만 보내면 끝이다.
- 📝 TCP와 달리 UDP는 소켓을 만들면 바로 응용 계층과 연결된다. 입출력 스트림을 개설하지 않는다.
- 서버에서는 포트만 준다. 📝 IP를 주지 않는 이유는 컴퓨터가 달라지면 IP도 달라지니 운영체제에 떠넘기는 것이다.

---

## 4. DatagramPacket 클래스

### 생성자: 송신용 데이터그램

목적지 주소가 지정되어 있으므로 **송신용**이다.

```java
DatagramPacket(byte[] buffer, int length, InetAddress remoteAddr, int remotePort);
DatagramPacket(byte[] buffer, int offset, int length, InetAddress remoteAddr, int remotePort);
DatagramPacket(byte[] buffer, int length, SocketAddress remoteSocAddr);
DatagramPacket(byte[] buffer, int offset, int length, SocketAddress remoteSocAddr);
```

| 파라미터 | 설명 |
|---|---|
| `buffer` | 전송할 데이터가 저장된 바이트 배열 |
| `offset` | 전송할 데이터의 시작 위치 (`buffer[offset]`부터 전송, 없으면 `buffer[0]`) |
| `length` | 전송할 바이트 수 |
| `remoteAddr` / `remotePort` | 원격(목적지) IP 주소 / 포트 번호 |
| `remoteSocAddr` | 원격(목적지) IP 주소와 포트 번호 |

```java
String s = "This is a test data";
byte[] buffer = s.getBytes();                     // String → 바이트 배열
try {
    InetAddress ia = InetAddress.getByName("www.kumoh.ac.kr");
    int port = 80;
    DatagramPacket dp_tx = new DatagramPacket(buffer, buffer.length, ia, port);
    // DatagramSocket 객체를 이용하여 패킷 전송
} catch (IOException e) {
    System.out.println(e);
}
```

### 생성자: 수신용 데이터그램

목적지 주소가 지정되지 않았으므로 **수신용**이다. 받은 데이터그램의 바이트 데이터를 저장할 바이트 배열을 갖는다.

```java
DatagramPacket(byte[] buffer, int length);
DatagramPacket(byte[] buffer, int offset, int length);
```

| 파라미터 | 설명 |
|---|---|
| `buffer` | 받은 데이터를 저장할 바이트 배열 |
| `offset` | 저장 시작 위치 |
| `length` | 수신할 **최대** 바이트 수. `buffer.length - offset` 이하여야 하고, 크면 `IllegalArgumentException` |

```java
byte[] buffer = new byte[8192];
DatagramPacket dp = new DatagramPacket(buffer, buffer.length);
```

📝 송신용은 파라미터가 기본 **3개**(데이터 · IP · 포트), 수신용은 기본 **1개**(버퍼)이다. 수신용은 어디에 받아 올지만 정해 주면 운영체제가 나머지를 채워 준다. 내부적으로는 같은 클래스이지만 응용 계층이 하는 일이 다르다.

### length 필드: 한 번에 보낼 수 있는 크기

| 기준 | 크기 |
|---|---|
| UDP 길이 필드 16비트 | 최대 65,535바이트 (헤더 포함) |
| UDP 헤더(8바이트)와 IP 헤더(20바이트, 옵션 제외)를 빼면 | 이론적 최대 **65,507바이트** |
| 많은 플랫폼의 제한 | 8,192(8K)바이트. 8K를 넘는 데이터는 잘라서 전송 (플랫폼마다 다르다) |
| 실제 구현 프로그램 | 일반적으로 데이터와 헤더를 합쳐 576바이트를 넘지 않는다. |
| 권장 | 안정적인 송수신을 위해 데이터 부분을 **512바이트 이하**로 유지 |

- 📝 UDP 길이 정보는 16비트라 65,535바이트이지만 헤더 정보를 빼면 실제 한계는 운영체제마다 다르다.
- → 컴퓨터네트워크 [6-2 UDP 세그먼트 헤더](../../computer-network/week06-transport-layer/6-2-udp-and-checksum.md#2-udp-세그먼트-헤더)

> ⚠ **주의:** 수업 필기에 "UDP 길이정보 16비트 65535**비트**"라고 적혀 있다. 16비트 필드로 나타낼 수 있는 최대값 65,535의 단위는 **바이트**이다.

### 주요 메소드

| 메소드 | 수신용 데이터그램에서 | 송신용 데이터그램에서 |
|---|---|---|
| `InetAddress getAddress()` / `void setAddress(InetAddress remote)` | 송신자 IP 주소 반환 | 목적지 IP 주소 설정 |
| `int getPort()` / `void setPort(int port)` | 송신자 포트 번호 반환 | 목적지 포트 번호 설정 |
| `SocketAddress getSocketAddress()` / `void setSocketAddress(SocketAddress address)` | 송신자 IP 주소와 포트 번호 반환 | 목적지 IP 주소와 포트 번호 설정 |

| 메소드 | 설명 |
|---|---|
| `int getOffset()` | 송 · 수신할 데이터의 시작 위치(offset). 지정하지 않았으면 0 |
| `void setData(byte[] buffer)` | 데이터그램 버퍼 내용을 `buffer`로 변경 (전체) |
| `void setData(byte[] buffer, int offset, int length)` | 버퍼 내용 중 `offset`부터 `length` 바이트만큼 변경 (일부) |
| `byte[] getData()` | 데이터그램의 데이터(버퍼)를 바이트 배열로 반환 |
| `int getLength()` / `void setLength(int length)` | 데이터 길이 반환 / 설정. 수신 후에는 **실제로 받은 바이트 수** |

- `getData()`는 버퍼 배열 **전체**를 돌려주므로, 문자열로 바꿀 때는 `new String(data, 0, dp.getLength())`처럼 받은 길이만큼만 쓴다.

### 문자 수와 바이트 수

📝 `buf_tx.length()`와 `buf_tx.getBytes().length`는 같을까? `String`의 `length()`는 **문자 수**이고, 네트워크로 보내는 것은 **바이트**이다. 그래서 길이는 바이트 수(`getBytes()`한 배열의 `length`)로 잡아야 한다. 한글은 인코딩 방식마다 다르다.

| 문자열 | `length()` | `getBytes().length` (UTF-8) | UTF-16 |
|---|---|---|---|
| `"abcd"` | 4 | 4 | 8 |
| `"안녕"` | 2 | 6 | 4 |
| `"Hi 안녕"` | 5 | 9 | 10 |

- 자바의 `char`는 2바이트(UTF-16)이지만, `getBytes()`는 문자열을 기본 문자 집합(JDK 18부터 UTF-8)으로 바꾼다. 그래서 `"abcd".getBytes().length`는 **4**이다.
- UTF-8에서 영어는 **1바이트**, 한글은 **3바이트**이다. UTF-16에서는 영어와 한글 모두 2바이트이다.
- 위 표는 실제로 실행한 결과이다. → [StringBytesCheck](code/README.md#문자-수와-바이트-수-stringbytescheck)

---

## 5. DatagramSocket 클래스

### 생성자

```java
DatagramSocket();                                   // 포트 생략 → 사용 가능한 임의의 포트 (보통 클라이언트)
DatagramSocket(int localPort);                      // 포트 번호 설정 (보통 서버)
DatagramSocket(int localPort, InetAddress localAddr);
DatagramSocket(SocketAddress bindaddr);
```

- UDP 소켓을 만들고 지역 포트 번호 또는 IP 주소를 설정한다. 서버는 보통 **포트 번호 설정만** 쓴다.
- `localAddr`: 지역 IP 주소, `localPort`: 지역 포트 번호, `bindaddr`: 지역 IP 주소와 포트 번호

### 메소드

| 메소드 | 설명 |
|---|---|
| `void send(DatagramPacket packet)` | 데이터그램 송신 |
| `void receive(DatagramPacket packet)` | 데이터그램 수신 (올 때까지 기다린다) |
| `void connect(InetAddress remoteAddr, int remotePort)` | 소켓의 원격 주소와 포트 설정. 다른 주소의 데이터그램을 송신하면 예외 발생 (Connected UDP, 8절) |
| `void disconnect()` | 설정한 원격 주소와 포트 삭제 |
| `void close()` | 소켓 종료. 이후 송 · 수신 불가 |

> ⚠ **주의:** 슬라이드는 `connect()` 뒤에 "다른 주소의 데이터그램을 **송수신**하면 예외 발생"이라고 한다. 예외가 나는 것은 **송신**뿐이다(`IllegalArgumentException: Connected and packet address differ`). 다른 주소에서 온 데이터그램은 예외 없이 **버려져서** `receive()`에 전달되지 않는다. 이 PC(JDK 25)에서 connected 소켓에 연결 상대와 다른 소켓이 먼저 보내고 연결 상대가 나중에 보내 보니, `receive()`는 연결 상대의 데이터만 받았고 다음 `receive()`는 시간 초과로 끝났다.

📝 UDP인데 연결을 안 맺는데 `connect()` · `disconnect()`가 있다? **Connected UDP**라는 것이 있는데, TCP처럼 연결을 맺는 것은 아니다(8절).

### 클라이언트 프로그램 작성 절차

| 순서 | 메소드 | 하는 일 |
|---|---|---|
| 1 | `DatagramSocket()` | 소켓 생성 |
| 2 | `DatagramPacket()` | 데이터그램 패킷 생성 |
| 3 | `send()` | 서버로 데이터 송신 |
| 4 | `receive()` | 서버로부터 데이터 수신 |
| 5 | `close()` | 소켓 종료 |

### 클라이언트 소켓 객체 생성

```java
DatagramSocket cliSocket = new DatagramSocket();
```

| 항목 | 값 (슬라이드 예) |
|---|---|
| 지역 IP 주소 | 0.0.0.0 |
| 지역 포트 번호 | 4521 (운영체제가 임의로 선택) |
| 원격 IP 주소 | * (없음) |
| 원격 포트 번호 | * (없음) |
| 송신 버퍼 | (빈 버퍼) |
| 수신 버퍼 | (빈 버퍼) |

- IP 주소: 주지 않았으므로 `0.0.0.0`으로 설정. 포트 번호: 운영체제가 임의로 선택.
- TCP 소켓과 달리 응용 프로그램 아래의 전송 계층이 **UDP**이다.
- 📝 운영체제가 내 IP와 내 포트를 채운다. 상대방 것은 채우지 않는다.

### 데이터 송 · 수신 과정

```mermaid
flowchart TB
    subgraph APP["응용 프로그램"]
        rx["rxPacket"]
        tx["txPacket"]
    end
    subgraph SOCK["소켓"]
        rb["수신 버퍼"]
        sb["송신 버퍼"]
    end
    tx -->|"send()"| sb
    rb -->|"receive()"| rx
    sb -->|"원격으로 데이터 송신"| UDP["UDP (전송 계층)"]
    UDP -->|"원격으로부터 데이터 수신"| rb
    UDP <--> NET(("인터넷"))
```

**송신 과정**

- 응용 프로그램은 `txPacket`에 보낼 데이터와 상대방 IP 주소 · 포트 번호를 저장한다.
- `send()`를 호출해 전송한다. 여기서 "전송"이란 `txPacket`의 데이터를 소켓 **송신 버퍼로 복사**하는 것이다.
- UDP는 송신 버퍼에 있는 데이터를 상대방에게 보낸다. `send()`와 UDP의 동작은 독립적이다. `send()` 완료가 상대방에게 전송 완료를 의미하지 **않는다**(TCP의 `write()`와 같다).

**수신 과정**

- UDP는 인터넷에서 데이터를 받아 소켓 수신 버퍼에 저장한다.
- 응용 프로그램은 `receive()`를 호출해 수신 버퍼의 데이터를 `rxPacket`으로 복사한다.

**소켓 종료**

```java
DatagramSocket cliSocket = new DatagramSocket();
cliSocket.close();
```

---

## 6. 서버와 클라이언트

UDP에서는 서버와 클라이언트가 **같은 `DatagramSocket` 클래스**로 송 · 수신한다.

| 구분 | 서버 | 클라이언트 |
|---|---|---|
| 소켓 생성 | 특정 포트 번호를 입력해 설정 `new DatagramSocket(3333)` | 포트 번호를 입력하지 않음 `new DatagramSocket()` |
| 처음 하는 일 | `receive()`로 상대방의 데이터를 **기다린다** | `send()`로 상대방에게 **먼저 보낸다** |
| 작성 절차 | `DatagramSocket()` → `DatagramPacket()` → `receive()`(클라이언트로부터 수신) → `send()`(클라이언트로 송신) → `close()` | `DatagramSocket()` → `DatagramPacket()` → `send()` → `receive()` → `close()` |

- 📝 데이터(포트)를 아무것도 주지 않으면 클라이언트, 포트를 주면 서버이다. 내 포트만 제공하면 서버이고, 하나의 소켓이 여러 클라이언트와 통신한다.
- 서버 소켓 구조체의 IP 주소도 주지 않았으므로 `0.0.0.0`이다.

```java
DatagramSocket cliSocket = new DatagramSocket(3333);   // 슬라이드 그대로 (서버 소켓인데 이름이 cliSocket)
```

| 항목 | 값 (서버 소켓 구조체) |
|---|---|
| 지역 IP 주소 | 0.0.0.0 |
| 지역 포트 번호 | **3333** (생성자에서 지정) |
| 원격 IP 주소 | * (없음) |
| 원격 포트 번호 | * (없음) |
| 송신 버퍼 | (빈 버퍼) |
| 수신 버퍼 | (빈 버퍼) |

> 💡 **참고:** 슬라이드 36쪽은 서버 소켓 예에서 변수 이름을 `cliSocket`으로 썼다. 동작에는 문제가 없지만, 서버 소켓이므로 `serverSocket`이나 예제 코드처럼 `dsocket`으로 읽으면 헷갈리지 않는다.

```mermaid
flowchart TB
    subgraph a["(a) 서버 실행 & 대기"]
        A["UDP 서버<br/>● UDP 소켓 1개"]
    end
    subgraph b["(b) 클라이언트 1 데이터 통신"]
        B["UDP 서버<br/>● UDP 소켓 1개"] <--> B1["● 클라이언트 1"]
    end
    subgraph c["(c) 클라이언트 1, 2, 3, 4 데이터 통신"]
        S["UDP 서버<br/>● UDP 소켓 1개"]
        S <--> C1["● 클라이언트 1"]
        S <--> C2["● 클라이언트 2"]
        S <--> C3["● 클라이언트 3"]
        S <--> C4["● 클라이언트 4"]
    end
    a --> b --> c
```

- TCP와 달리 클라이언트가 늘어도 서버에 새 소켓이 생기지 않는다(대기 소켓 · 통신 소켓 구분이 없다).
- TCP 서버는 클라이언트 4개에 소켓 5개(대기 1 + 통신 4)가 필요했지만, UDP 서버는 **소켓 1개**로 모든 클라이언트와 통신한다.

### UDP 소켓의 다자간 통신

```mermaid
flowchart LR
    A["UDP 프로그램 ●"] <--> B["UDP 프로그램 ●"]
    B <--> C["UDP 프로그램 ●"]
    C <--> A
```

- 📝 UDP는 1:N이므로 **삼각형** 형태로도 통신할 수 있다. 소켓 하나가 여러 상대와 주고받는다. TCP는 1:1이므로 안 된다(연결마다 소켓이 따로 있다).
- → 컴퓨터네트워크 [6-1 비연결형 역다중화 (UDP)](../../computer-network/week06-transport-layer/6-1-transport-services-and-multiplexing.md#비연결형-역다중화-udp) · [UDP와 TCP의 역다중화 비교](../../computer-network/week06-transport-layer/6-1-transport-services-and-multiplexing.md#udp와-tcp의-역다중화-비교)

---

## 7. 에코 서버 · 클라이언트 예제

- 클라이언트: 키보드로 입력한 데이터를 서버에게 전송. 서버: 받은 데이터를 그대로 다시 클라이언트에게 반환. 클라이언트에서 `"quit"`을 입력하면 종료.
- 코드: `EchoClient_UDP.java`, `EchoServer_UDP.java`. **`EchoServer_UDP.java`를 먼저** 실행한다.

| 쪽 | 핵심 코드 |
|---|---|
| 서버 | `new DatagramSocket(5000)` → 수신용 `new DatagramPacket(buffer, buffer.length)` → `receive()` → 받은 패킷의 `getAddress()` · `getPort()`로 송신용 패킷을 만들어 `send()` |
| 클라이언트 | `new DatagramSocket()` → `getBytes()` → 송신용 `new DatagramPacket(buf, buf.length, ia, port)` → `send()` → 수신용 패킷으로 `receive()` |

실행 결과(요약, 전체는 [예제 코드 README](code/README.md#udp-에코-서버와-클라이언트-echoserver_udp--echoclient_udp)):

```text
(서버)
Server socket created.
Waiting for incoming data...
Local: 0:0:0:0:0:0:0:0, 5000
Remote: null, -1
[IP: 127.0.0.1, Port: 57170] Hello
[IP: 127.0.0.1, Port: 57170] This is James.

(클라이언트)
Enter Message: Hello
[IP: 127.0.0.1, Port: 5000] Hello
```

- 강의 자료의 서버 실행 결과에서도 서버 소켓 하나가 두 클라이언트(포트 64979, 64980)의 데이터를 모두 받았다.

```text
Local: 0:0:0:0:0:0:0:0, 5000
Remote: null, -1
[IP: 127.0.0.1, Port: 64979] Hello
[IP: 127.0.0.1, Port: 64979] This is James.
[IP: 127.0.0.1, Port: 64979] Good bye
[IP: 127.0.0.1, Port: 64980] Hi. This is Kim.
[IP: 127.0.0.1, Port: 64980] How are you?
[IP: 127.0.0.1, Port: 64980] Bye.
```

- 서버의 `Remote: null, -1`: UDP 소켓에는 원격 정보가 없다.
- 클라이언트의 `"quit"`은 서버에 보내지 않는다. 연결이 없으므로 끝을 알릴 필요가 없고, 서버는 계속 다음 데이터그램을 기다린다.
- 서버가 없을 때 클라이언트를 실행하면 TCP처럼 `Connection refused`가 나지 않고 `receive()`에서 계속 기다린다. 연결 과정이 없기 때문이다.

---

## 8. Connected UDP

### send()의 전송 과정 3단계

`send()`로 데이터그램 패킷을 보낼 때마다 운영체제는 다음 3단계를 반복한다.

| 단계 | 하는 일 |
|---|---|
| ① | UDP 소켓 구조체에 원격 IP 주소와 포트 번호 **설정** |
| ② | 데이터 전송 |
| ③ | UDP 소켓 구조체에 설정된 원격 IP 주소와 포트 번호 **삭제** |

- 운영체제가 데이터그램 패킷을 처리하는 시간의 **1/3 정도**가 원격 IP 주소 · 포트 번호를 설정하고 삭제하는 데 든다.
- 📝 항상 **고정된 상대**와 UDP 통신을 한다면, 상대방 정보를 지우지 않고 저장해 두고 쓰면 어떨까? `connect()`를 맺는 것은 아니지만, "내 소켓에 상대방 IP, 상대방 포트를 이걸로 설정해 주고 지우지 마세요"라고 하는 것이다. 그러면 내부적으로 1/3이 낭비될 이유가 없다.

### UDP 소켓 종류

| 종류 | 만드는 방법 | 소켓 구조체의 원격 IP · 포트 |
|---|---|---|
| **Unconnected** UDP 소켓 | 일반적인 UDP 소켓. `DatagramSocket` 생성자로 생성 | 설정하지 않음 |
| **Connected** UDP 소켓 | Unconnected 소켓에 `connect()`를 호출해 전환. `connect()`로 원격 IP 주소와 포트 번호 설정 | **설정함** |

- ★ `connect()`를 호출해도 TCP처럼 서버와 클라이언트 사이에 **연결 과정을 수행하지 않는다**.
- 📝 상대방 정보가 없는 형태가 unconnected이다.

### 사용 이유와 유의 사항

- **사용 이유**: `send()` 3단계 중 ①, ③을 하지 않으므로 UDP 소켓의 **처리 속도가 향상**된다.
- **유의 사항** ★: `connect()`를 호출할 때 **잘못된 IP 주소와 포트 번호를 입력해도 에러가 나지 않는다**. 서버와 클라이언트 사이에 연결 과정을 수행하지 않기 때문이다.
- 📝 상대방 IP와 포트를 채우는 것이 전부라서 **검증이 안 된다**. TCP는 `connect()`를 호출하면서 검증(3-way 핸드셰이크)하지만, UDP는 잘못 입력하면 잘못된 값으로 주고받는다.

### 사용 방법

- **특정 목적지로 연속적으로** 데이터를 보낼 때 쓴다.
- `connect()`로 소켓 구조체에 원격 IP 주소와 포트 번호를 설정 → 여러 데이터 송 · 수신 → 전송이 끝나면 `disconnect()`로 설정한 원격 IP 주소와 포트 번호 삭제.

```mermaid
sequenceDiagram
    participant C as UDP 클라이언트
    participant S as UDP 서버
    Note over S: DatagramSocket()<br/>DatagramPacket()
    Note over C: DatagramSocket()<br/>DatagramPacket()
    Note over C: connect() (원격 IP · 포트 저장)
    loop 데이터 송 · 수신
        C->>S: send()
        S->>C: send() → 클라이언트 receive()
    end
    Note over C: disconnect() (원격 IP · 포트 삭제)
    Note over C,S: close()
```

- 슬라이드의 흐름도에서는 `disconnect()` 뒤에 다시 `connect()`로 돌아가는 화살표가 있다. 끝낸 뒤 다른 목적지로 `connect()`해서 다시 연속 전송할 수 있다는 뜻이다. 서버 쪽 절차는 일반 UDP 서버와 같다(서버 코드는 바꿀 필요가 없다).

```java
// 데이터그램 소켓 객체 생성 (Unconnected 소켓)
DatagramSocket dSocket = new DatagramSocket();
// 소켓에 원격 IP 주소와 포트 번호 설정 (Connected 소켓)
InetAddress remoteIP = InetAddress.getByName("223.130.195.200");
int remotePort = 12345;
dSocket.connect(remoteIP, remotePort);
```

> ⚠ **주의:** 슬라이드 46쪽 코드는 `dSocket.connect(remoteIPAddress, remotePort);`로 되어 있다. 위에서 선언한 변수 이름은 `remoteIP`이므로 그대로 쓰면 `cannot find symbol` 컴파일 오류가 난다. `remoteIP`로 고쳐 썼다.

**Connected 소켓의 소켓 구조체**

| 항목 | 값 |
|---|---|
| 지역 IP 주소 | 0.0.0.0 |
| 지역 포트 번호 | 3333 |
| 원격 IP 주소 | **223.130.195.200** |
| 원격 포트 번호 | **12345** |
| 송신 버퍼 | (빈 버퍼) |
| 수신 버퍼 | (빈 버퍼) |

- 원격 IP 주소 · 포트 번호 칸이 `*`가 아니라 `connect()`로 넣은 값으로 채워져 있다는 것이 Unconnected 소켓과 다르다.

> ⚠ **주의:** 슬라이드 47쪽 소켓 구조체의 지역 포트가 `3333`으로 되어 있다. 바로 앞 코드는 `new DatagramSocket()`으로 포트를 주지 않았으므로, 실제로는 운영체제가 고른 임의의 포트가 들어간다(23쪽 클라이언트 예의 `4521`처럼). `3333`이 되려면 `new DatagramSocket(3333)`으로 만들어야 한다.

- 📝 당연히 서버에서도 필요하다면 `connect()`를 쓸 수 있다.

### Connected UDP 에코 클라이언트 예제

- 코드: `EchoClient_ConnectedUDP.java`. `EchoServer_UDP.java`를 먼저 실행한다(서버는 그대로).
- 송신용 패킷을 `new DatagramPacket(buf, buf.length)`처럼 **목적지 없이** 만든다.

```text
Before connect() ==> Socket Remote: null, -1

After connect() ==> Socket Remote: localhost/127.0.0.1, 5000

Enter Message: Hello.
[IP: 127.0.0.1, Port: 5000] Hello.

Enter Message: quit

After disconnect() ==> Socket Remote: null, -1
```

- `connect()` 전후, `disconnect()` 뒤에 `getInetAddress()` · `getPort()`가 바뀌는 것으로 소켓 구조체의 원격 정보가 저장되고 지워지는 것을 확인할 수 있다.
- 💡 이 PC에서 확인한 결과, 서버가 없는 포트로 `connect()`해도 예외가 나지 않았고, connected 소켓으로 다른 주소가 적힌 패킷을 `send()`하면 `IllegalArgumentException: Connected and packet address differ`가 났다. → [예제 코드 README](code/README.md#connected-udp-에코-클라이언트-echoclient_connectedudp)

---

## 9. 정리: TCP와 UDP 프로그래밍 비교 ★

| 구분 | TCP | UDP |
|---|---|---|
| 자바 클래스 | 서버 `ServerSocket`(대기) + `Socket`(통신), 클라이언트 `Socket` | 서버 · 클라이언트 모두 `DatagramSocket` + `DatagramPacket` |
| 연결 | `connect()`(→ 3-way 핸드셰이크) / `accept()` | 없음 (Connected UDP의 `connect()`도 연결 과정 없음) |
| 서버 소켓 수 | 대기 소켓 1 + 클라이언트마다 통신 소켓 1 | 소켓 1개로 모든 클라이언트 |
| 소켓에 저장된 원격 정보 | 있음 (연결할 때 저장) | 없음 (보낼 때 임시 저장 후 삭제). Connected UDP는 저장 |
| 보낼 때 응용이 주는 것 | 데이터만 | 데이터 + 상대 IP + 상대 포트 (`DatagramPacket`) |
| 받을 때 응용이 받는 것 | 데이터만 | 데이터 + 보낸 쪽 IP + 포트 |
| 응용과 소켓 연결 | 입 · 출력 스트림 개설 필요 | 스트림 없이 `send()` / `receive()` |
| 송수신 메소드 | `OutputStream.write()` / `InputStream.read()` | `DatagramSocket.send()` / `receive()` |
| 데이터 단위 | 바이트 스트림 (메시지 경계 없음) | 독립적인 데이터그램 (경계 보존) |
| 상대가 끝났음을 아는 방법 | `read()`가 -1 (`readLine()`은 `null`) | 없음 (응용이 직접 약속해야 한다) |
| 서버가 없을 때 클라이언트 | `ConnectException: Connection refused` | `send()`는 성공, `receive()`에서 계속 대기 |

→ 컴퓨터네트워크 [6-2 UDP](../../computer-network/week06-transport-layer/6-2-udp-and-checksum.md#1-udp-user-datagram-protocol-rfc-768) · [9-1 바이트 스트림과 메시지 경계](../../computer-network/week09-tcp-control/9-1-tcp-overview-and-segment.md#바이트-스트림과-메시지-경계)

---

## 컴퓨터네트워크 원리 ↔ UDP 소켓 API 1:1 대조

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 융합프로젝트 (자바 소켓 코드) | 연결 포인트 |
|---|---|---|---|
| ★ UDP 역다중화 | 비연결, 헤더 8바이트, **수신 포트 하나**로 역다중화 ([6-2](../../computer-network/week06-transport-layer/6-2-udp-and-checksum.md)) | `DatagramSocket` 하나로 1:N, `DatagramPacket`에 매번 주소 포함, **경계 유지** | 연결이 없으므로 Connected UDP의 `connect()`도 핸드셰이크를 하지 않는다. |
| UDP 응용 프로토콜 | DHCP UDP 67/68 ([11-2](../../computer-network/week11-ip-protocol/11-2-dhcp.md)), RIP UDP 520 ([13-1](../../computer-network/week13-dynamic-routing/13-1-rip.md)) | `new DatagramSocket(67)` / `new DatagramSocket(520)` | 요청 1 · 응답 1, 브로드캐스트 특성에 맞춘 UDP 소켓 사용. |
| IP 단편화와 경계 | 이더넷 MTU 1500 초과 시 IP 계층 단편화, **최종 목적지에서만 재조립** ([11-3](../../computer-network/week11-ip-protocol/11-3-ip-datagram-and-ipv6.md)) | `receive()`는 재조립된 데이터그램 전체를 **한 번에** 받음 (단, 버퍼보다 크면 잘림) | 단편화는 IP 계층에서 숨겨지지만 조각 하나라도 잃으면 데이터그램 전체가 버려진다. |

---

## 종합 연습문제

### 문제 1. TCP와 UDP 프로그래밍 비교 · Connected UDP

> ① 빈칸을 채워라.
>
> | 구분 | TCP | UDP |
> |---|---|---|
> | 서버 클래스 | (가) + `Socket` | (나) |
> | 보낼 때 응용이 주는 것 | 데이터만 | (다) |
> | 데이터 단위 | (라) | 데이터그램 (경계 보존) |
> | 서버 소켓 수 (클라이언트 n개) | (마) | 1개 |
> | 서버가 꺼져 있을 때 클라이언트 | (바) | `send()`는 성공, `receive()`에서 계속 대기 |
>
> ② Connected UDP에서 `connect()`에 존재하지 않는 서버 주소를 넣으면 어떻게 되는가? Connected UDP를 쓰는 이유는?

<details><summary><b>정답 보기</b></summary>

① (가) `ServerSocket` (나) `DatagramSocket` (+ `DatagramPacket`) (다) **데이터 + 상대 IP + 상대 포트** (라) **바이트 스트림**(경계 없음) (마) **n + 1개** (바) **`ConnectException: Connection refused`**

② **오류가 나지 않는다.** `connect()`가 연결 과정을 수행하지 않고 원격 IP · 포트를 소켓에 **저장만** 하기 때문이다. 보낼 때마다 상대 정보를 설정 · 삭제하는 단계(처리 시간의 약 1/3)를 줄이려고 쓴다.

</details>

<details><summary><b>풀이 보기</b></summary>

- UDP는 연결이 없으므로 소켓에 상대 정보를 저장하지 않는다. 보낼 때 그 순간만 상대 정보가 채워졌다가 **삭제**된다. 그래서 매번 `DatagramPacket`에 상대 IP · 포트를 담는다.
- 서버가 꺼져 있을 때 TCP는 SYN에 RST가 돌아와 즉시 `ConnectException`이 나지만, UDP는 확인 과정이 없어 `send()`가 성공한 것처럼 보이고 `receive()`에서 계속 대기한다.
- Connected UDP 소켓으로 다른 주소에 보내면 예외(`IllegalArgumentException`)가 나고, 다른 주소에서 온 데이터그램은 버린다. 끝나면 `disconnect()`한다.

</details>

### 문제 2. [네트워크 연계] 큰 UDP 데이터그램과 IP 단편화

> 자바 프로그램이 `DatagramPacket`에 2,000바이트를 담아 `send()`했다. 경로의 MTU는 1,500바이트이고 IP 헤더는 20바이트이다.
> ① UDP 세그먼트의 크기는?
> ② IP 조각 각각의 Total Length, Fragment Offset, MF는?
> ③ 수신 프로그램의 `receive()`는 몇 번 호출되어야 이 데이터를 모두 받는가?

<details><summary><b>정답 · 풀이 보기</b></summary>

① **2,008바이트** (UDP 헤더 8 + 데이터 2,000)
②

| 조각 | 데이터 | Total Length | Fragment Offset | MF |
|:-:|:-:|:-:|:-:|:-:|
| 1 | 1,480 | 1,500 | 0 | 1 |
| 2 | 528 | 548 | 185 | 0 |

③ **한 번**. 수신 버퍼(`DatagramPacket`의 배열)가 2,000바이트 이상이면 `receive()` 한 번으로 2,000바이트를 모두 받는다.

- IP가 나르는 데이터는 UDP 세그먼트 전체(2,008바이트)이다. 조각당 데이터 = `1500 − 20 = 1480`(8의 배수).
- 두 번째 조각: `2008 − 1480 = 528`, Total Length = `528 + 20 = 548`, Offset = `1480 ÷ 8 = 185`.
- 단편화는 IP 계층에서 일어나고 **목적지 호스트에서 재조립**되므로, 응용 계층의 `receive()`는 데이터그램 경계(`send` 1번 = `receive` 1번)를 그대로 유지한다. 단, 수신 버퍼가 2,000바이트보다 작으면 남는 부분은 **잘린다**.

</details>

### 문제 3. O / X 함정 확인

> 1. UDP는 소켓 하나로 여러 클라이언트와 통신할 수 있다.
> 2. Connected UDP에서 `DatagramSocket.connect()`를 호출할 때 존재하지 않는 IP나 닫힌 포트를 넣으면 즉시 `ConnectException`이 발생한다.
> 3. RIP 라우터 프로그램을 자바로 만든다면 `DatagramSocket`을 쓴다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 | 3 |
|:-:|:-:|:-:|
| **O** | **X** | **O** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | O | UDP 소켓은 상대가 고정되지 않아 하나로 여러 상대와 주고받는다(1:N). TCP는 클라이언트마다 통신 소켓이 1:1로 생긴다. | |
| 2 | X | UDP에는 연결 과정(핸드셰이크)이 없다. `connect()`는 상대 주소를 소켓에 기록만 한다. | Connected UDP의 `connect()`는 잘못된 주소를 넣어도 **오류가 나지 않는다**. |
| 3 | O | RIP는 전송 계층으로 **UDP 520**을 사용한다. | |

</details>

---

[🏠 9주차 학습 가이드](README.md) · [◀ 9-1. TCP 서버](9-1-tcp-server.md) · 다음 주차: [10주차 프로그램 구현 개선과 소켓 옵션 ▶](../week10-socket-options/README.md)
