# 7-2. Socket 생성과 연결

[🏠 7주차 학습 가이드](README.md) · [◀ 7-1. 자바 네트워크 패키지와 소켓 프로그래밍 절차](7-1-java-net-and-socket-procedure.md) · 다음: [7-3. 스트림 입출력과 에코 클라이언트 ▶](7-3-stream-io-and-echo-client.md)

---

## 1. 클라이언트 프로그램 작성 절차

| C/C++ | 자바 |
|---|---|
| ① `socket()`: 소켓 개설 | **1. 소켓 객체 생성**: `new Socket(...)` |
| ② `sockaddr_in` 구성: 서버의 IP 주소와 포트 번호 지정 | (생성자의 파라미터로 준다) |
| ③ `connect()`: 서버로 연결 요구 | (생성자 안에서 한다) |
| | **2. 입 · 출력 스트림 개설**: `getInputStream()`, `getOutputStream()` |
| ④ `send()` / `recv()`: 데이터 송수신 | **3. 데이터 송 · 수신**: `OutputStream.write()`, `InputStream.read()` |
| ⑤ `close()` | **4. 소켓 종료**: `close()` |

```mermaid
flowchart TB
    a["1. Socket()<br/>소켓 객체 생성 + 서버에 연결"] --> b["2. I/O Stream<br/>입 · 출력 스트림 개설"]
    b --> c["3. OutputStream (write)<br/>InputStream (read)"]
    c --> d["4. close()"]
```

📝 우선 빈 껍데기 소켓을 만들고, `connect()`에서 서버 IP와 포트가 들어가 서버와 연결된다. 자바에서는 이 `socket()`과 `connect()`를 합쳐 놓았다. 그리고 자바에서는 소켓과 응용 계층을 연결해야 하므로 I/O 스트림이 필요하다.

---

## 2. 주소 객체 생성

| 클래스 | 하는 일 |
|---|---|
| `InetAddress` | IP 주소 저장 · 관리 (포트 번호는 관리하지 않음). DNS 관련 메소드 제공 (6주차 소켓 기초에서 배움) |
| `SocketAddress` | IP 주소(호스트 이름) + 포트 번호 관리. = `InetAddress` + 포트 번호 |

### SocketAddress와 InetSocketAddress

- `Socket` 클래스의 `bind()`와 `connect()` 메소드는 `SocketAddress`를 파라미터로 받는다.
- `SocketAddress`는 **추상 클래스**이므로 `new`로 객체를 만들 수 없다. 서브 클래스인 **`InetSocketAddress`** 의 생성자로 객체를 만든 뒤 `SocketAddress` 타입으로 넘긴다.

| `InetSocketAddress` 생성자 | 설명 |
|---|---|
| `InetSocketAddress(int port)` | **와일드카드 IP 주소**와 지정한 포트 번호. 포트는 0 \~ 65535이고, **0이면 운영체제가 임의의 포트**를 고른다. |
| `InetSocketAddress(InetAddress addr, int port)` | 지정한 IP 주소(`addr`)와 포트 번호 |
| `InetSocketAddress(String hostname, int port)` | 지정한 호스트 이름과 포트 번호. `hostname`은 DNS로 IP 주소를 얻는다. |

```java
SocketAddress sa = new InetSocketAddress("www.naver.com", 3333);     // 이름 → DNS로 IP 획득
SocketAddress sa = new InetSocketAddress("223.130.195.200", 3333);   // IP 주소 직접
```

> 💡 **참고:** 슬라이드는 와일드카드 IP 주소를 "내 컴퓨터에 있는 여러 IP 주소 중에서 하나를 임의 선택"한다고 설명하고, "또는 루프백 IP 주소인 `127.0.0.1`이 선택될 수도 있다"고 덧붙인다. 정확히는 와일드카드 주소는 `0.0.0.0`(특정 주소를 정하지 않음, "아무 주소나")이다. 서버 소켓을 와일드카드 주소에 바인딩하면 **모든** 네트워크 인터페이스로 오는 연결을 받는다(9주차 Multihomed Host). 클라이언트 소켓이면 실제로 쓸 지역 IP는 연결할 때 운영체제가 목적지에 맞게 고른다. 이 PC에서 `new InetSocketAddress(3333)`으로 바인딩한 서버 소켓의 주소는 `0.0.0.0/0.0.0.0:3333`이었다.

---

## 3. Socket 클래스 생성자

TCP 클라이언트 소켓을 만들고 서버와 TCP 연결을 한다.

```java
Socket();                                         // 연결되지 않은 소켓 생성. 내부 소켓 동작에 대한 제어 제공
Socket(InetAddress remoteAddr, int remotePort) throws IOException;
Socket(InetAddress remoteAddr, int remotePort, InetAddress localAddr, int localPort) throws IOException;
Socket(String remoteHost, int remotePort) throws UnknownHostException, IOException;
Socket(String remoteHost, int remotePort, InetAddress localAddr, int localPort) throws UnknownHostException, IOException;
```

| 파라미터 · 예외 | 설명 |
|---|---|
| `remoteAddr` | 원격(서버) 주소 |
| `remoteHost` | 원격(서버)의 이름이나 IP 주소(dotted-quad 형태, 예: `"223.130.195.200"`) |
| `remotePort` | 원격(서버) 포트 번호 |
| `localAddr` | 지역(클라이언트) 주소. 기본 주소를 쓰려면 `null` |
| `localPort` | 지역(클라이언트) 포트 번호. 0이면 사용 가능한 임의의 번호 할당 |
| `UnknownHostException` | 주어진 호스트 이름을 IP 주소로 바꿀 수 없는 경우 |
| `IOException` | 소켓을 만들거나 연결하지 못한 경우 |

> ⚠ **주의:** 슬라이드는 `UnknownHostException`을 "주어진 호스트 이름이 알려져 있지 않거나 **서버가 작동하지 않는 경우**"라고 설명한다. 서버가 작동하지 않으면 `UnknownHostException`이 아니라 `ConnectException: Connection refused`(`SocketException` → `IOException`의 하위 클래스)가 난다. 실제로 확인한 결과는 [예제 코드 README](code/README.md#서버에-연결하기-makesocket_example)에 있다.

### 생성자는 두 가지만 보면 된다

📝 생성자가 여러 개 있지만 **첫 번째**(`Socket()`)와 **네 번째**(`Socket(String remoteHost, int remotePort)`)의 차이만 알면 된다.

| 생성자 | C/C++로 치면 | 특징 |
|---|---|---|
| `Socket(String remoteHost, int remotePort)` | `socket()` + `connect()` | 서버 이름(→ DNS) 또는 IP와 포트 번호를 주면 생성과 연결을 한 번에 한다. 가장 많이 쓴다. |
| `Socket()` | `socket()`만 | 파라미터가 없는 빈 껍데기 소켓. 연결은 `connect()`를 직접 호출한다. |

**왜 굳이 빈 소켓을 만드는 방식도 남겨 두었을까?** ★

- TCP에는 바꿀 수 있는 **옵션**(파라미터 값)이 있다. 이 옵션을 설정하는 위치가 `socket()`과 `connect()` **사이**이다.
- `connect()`를 먼저 해 버리면(=`Socket(host, port)`) 옵션을 바꿀 기회가 없어 **운영체제가 제공하는 기본값**밖에 쓸 수 없다.
- 그래서 자바도 옵션을 바꾸기 위해 두 방식을 모두 제공한다. 소켓 옵션은 [10주차](../week10-socket-options/10-4-socket-options.md)에서 다룬다.

---

## 4. Socket 클래스 주요 메소드

| 메소드 | 설명 |
|---|---|
| `void close()` | 소켓을 닫는다. |
| `void bind(SocketAddress endpoint)` | 지역 IP 주소와 포트 번호 설정 |
| `void connect(SocketAddress endpoint)` | 소켓을 서버에 연결 |
| `InetAddress getInetAddress()` | 소켓이 연결한 **서버의 주소**(원격 IP) |
| `int getPort()` | 소켓이 연결한 **서버의 포트 번호**(원격 포트) |
| `InetAddress getLocalAddress()` | 소켓의 **지역 주소** |
| `int getLocalPort()` | 소켓의 **지역 포트 번호** |
| `InputStream getInputStream()` | 소켓의 입력 스트림 |
| `OutputStream getOutputStream()` | 소켓의 출력 스트림 |
| `boolean isBound()` | 소켓이 지역 주소에 바인딩되어 있으면 `true` |
| `boolean isConnected()` | 소켓이 서버에 연결되어 있으면 `true` |
| `boolean isClosed()` | 소켓이 닫혀 있으면 `true` |

- 이름에 `Local`이 붙으면 내 쪽(지역), 붙지 않으면 상대 쪽(원격) 정보이다. 6가지 소켓 구조체 정보(7-1의 6절) 중 주소 4가지를 돌려준다.

> 💡 **참고:** 이 PC에서 빈 소켓과 연결된 소켓을 비교해 보면 다음과 같았다. `isConnected()`는 "한 번이라도 연결된 적이 있는가"를 뜻하므로 `close()` 뒤에도 `true`이다(JDK 문서: 소켓을 닫아도 연결 상태는 지워지지 않는다). 닫혔는지는 `isClosed()`로 확인한다.
>
> ```text
> before: bound=false connected=false local=0.0.0.0/0.0.0.0:-1 remote=null:0
> after : bound=true connected=true local=/192.168.0.10:53148 remote=www.naver.com/23.207.176.194:80
> closed=true connected=true
> ```

---

## 5. 소켓 생성 및 서버와 TCP 연결 예

**예 #1: 원격 IP 주소(이름)와 포트 번호 제공** (가장 기본)

```java
Socket cliSocket = new Socket("www.naver.com", 3333);
```

- 내부적으로 DNS가 동작해서 IP를 찾아오고, 통신용 소켓을 만들어 연결한다.
- 슬라이드 26쪽 그림: 응용 프로그램(응용 계층)과 TCP(전송 계층) 사이에 소켓(콘센트 그림)이 있고, 연결이 끝난 소켓 구조체에는 다음 값이 들어 있다.

| 소켓 구조체 | 값 | 누가 채우나 |
|---|---|---|
| 지역 IP 주소 | `202.31.202.100` | 운영체제 (내 컴퓨터의 IP) |
| 지역 포트 번호 | `4521` | 운영체제 (비어 있는 번호를 임의로) |
| 원격 IP 주소 | `223.130.195.200` | 생성자 파라미터 (`www.naver.com`을 DNS로 바꾼 값) |
| 원격 포트 번호 | `3333` | 생성자 파라미터 |
| 송신 버퍼 | (빈 버퍼) | |
| 수신 버퍼 | (빈 버퍼) | |

- 📝 소켓 구조체: 나의 IP · 나의 포트 번호는 주지 않아도 운영체제가 제공한다(포트는 랜덤 선택). 서버 IP · 서버 포트 번호는 파라미터로 주고, 송신 버퍼 · 수신 버퍼는 처음에 비어 있다.

**예 #2: 지역 IP 주소와 포트 번호 / 원격 IP 주소와 포트 번호 제공**

```java
Socket cliSocket = new Socket();                                         // socket()
SocketAddress cAddr = new InetSocketAddress("202.31.202.100", 4521);     // 클라이언트(나) 주소
SocketAddress sAddr = new InetSocketAddress("www.naver.com", 3333);      // 서버 주소
cliSocket.bind(cAddr);                                                   // bind()
cliSocket.connect(sAddr);                                                // connect()
```

- 📝 옵션을 바꿀 것이라면 이렇게 진행한다. `cliSocket.bind(cAddr);` 전에 옵션을 설정하지만 지금은 생략하였다.
- 클라이언트의 지역 주소를 직접 정하는 방식이다. 7-1에서 본 것처럼 클라이언트의 `bind()`는 문제가 생기기 쉽다.

> ⚠ **주의:** `bind()`에 주는 지역 IP 주소는 **내 컴퓨터에 실제로 있는 주소**여야 한다. 슬라이드의 `202.31.202.100`을 그대로 쓰면 다른 컴퓨터에서는 `java.net.BindException: Cannot assign requested address: bind`가 난다(이 PC에서 확인). 이미 쓰고 있는 포트 번호를 주어도 `BindException`이 난다.

**예 #3: 원격 IP 주소와 포트 번호 제공** (빈 소켓 + `connect()`)

```java
Socket cliSocket = new Socket();
SocketAddress sAddr = new InetSocketAddress("www.naver.com", 3333);
cliSocket.connect(sAddr);
```

- `bind()`를 하지 않았으므로 지역 IP · 포트는 운영체제가 정한다. 예 #1과 결과는 같지만 `socket()`과 `connect()` 사이에서 옵션을 바꿀 수 있다.

> 💡 **참고:** `connect(SocketAddress endpoint, int timeout)`을 쓰면 연결 제한 시간(밀리초)을 줄 수 있다. 제한 시간이 없으면 응답 없는 서버에 연결할 때 운영체제 기본값만큼(이 PC에서는 약 21초) 기다린다.

---

## 6. 예제

자세한 코드 · 실행 결과는 [예제 코드 README](code/README.md)에 있다.

| 예제 | 하는 일 | 실행 결과 요약 |
|---|---|---|
| [MakeSocket_Example](code/README.md#서버에-연결하기-makesocket_example) | `new Socket("www.naver.com", 80)` | `Server Connected` |
| [CheckPorts_Example](code/README.md#열린-포트-검사-checkports_example) | 80, 81번 포트에 차례로 연결 | `80 ==> in use`, `81 ==> not connected` |
| [SocketMethods_Example](code/README.md#소켓의-주소-정보-확인-socketmethods_example) | `getInetAddress()`, `getPort()`, `getLocalAddress()`, `getLocalPort()` | `Server: www.naver.com/23.207.176.194, 80` / `Client: /192.168.0.10, 59561` (실행할 때마다 다름) |

- 세 예제 모두 `catch`를 `UnknownHostException` → `SocketException` → `IOException` 순서로 쓴다. 하위 클래스를 먼저 잡아야 한다(`IOException`을 먼저 쓰면 아래 `catch`가 도달할 수 없어 컴파일 오류).

---

[🏠 7주차 학습 가이드](README.md) · [◀ 7-1. 자바 네트워크 패키지와 소켓 프로그래밍 절차](7-1-java-net-and-socket-procedure.md) · 다음: [7-3. 스트림 입출력과 에코 클라이언트 ▶](7-3-stream-io-and-echo-client.md)
