# Week 09: TCP 서버와 UDP (ServerSocket · accept · 반복 서버 · DatagramSocket · Connected UDP)

[🏠 융합프로젝트](../README.md) · **9주차 학습 가이드** · 📑 [9-1](9-1-tcp-server.md) · [9-2](9-2-udp.md) · [💻 예제 코드](code/README.md)

[◀ 7-3. 스트림 입출력과 에코 클라이언트](../week07-tcp-client/7-3-stream-io-and-echo-client.md) · 다음: [9-1. TCP 서버 (ServerSocket · accept · 반복 서버) ▶](9-1-tcp-server.md)

융합프로젝트(GA1011) 9주차 정리이다. 강의 자료 `5-TCP 서버` · `6-UDP`와 수업 필기를 합쳐 정리하였다.

- 모든 코드는 **JDK 25**로 실행을 확인하였다.
- 3-way 핸드셰이크, 역다중화(4-튜플), UDP 헤더는 같은 학기 **컴퓨터네트워크** 과목의 노트로 연결해 두었다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드의 오류 |
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명 (수업 필기) |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 9-1 | [TCP 서버](9-1-tcp-server.md) | 서버 작성 5단계, java.net 주요 클래스, `listen()`은 통신용 → 연결용 전환(자바에는 없음, `bind()`가 함), `ServerSocket` 생성자 · 메소드(⚠ `getLocalSocketAddress()` 반환형), 대기 소켓 구조체(`0.0.0.0`, 원격 정보 없음), Multihomed Host와 `0.0.0.0`(예 #3은 지정 인터페이스만), 대기 소켓 vs 통신 소켓(연결 단계 (a) \~ (d)), 입 · 출력 스트림 연결, `accept()`가 리턴하는 시점, SYN 큐 · accept 큐 · 예매 대기열, 통신 소켓 구조체(지역 포트 = 대기 소켓 포트), 에코 서버, 반복 vs 동시 서버, 채팅 · 계산기(⚠ 0으로 나누면 서버 종료) |
| 9-2 | [UDP](9-2-udp.md) | `sendto()` · `recvfrom()` = Data + IP + Port, 원격 정보는 보낼 때만 임시 저장, `DatagramPacket` 송신용 · 수신용 생성자와 메소드, 최대 크기(65,507 · 8K · 512바이트), ⚠ 문자 수 vs 바이트 수, 자바 UDP 작성 절차, `DatagramSocket`(⚠ `connect()` 뒤 다른 주소의 수신은 예외 없이 버림), 클라이언트 · 서버 소켓 구조체, 서버(포트 지정) vs 클라이언트, 1:N 통신, 에코 예제, Connected UDP(⚠ 슬라이드 변수 이름 · 소켓 구조체의 지역 포트), TCP vs UDP 비교 |

## 핵심 정리

- **서버 소켓 생성**
  - C/C++ 서버는 `socket()` → `bind()` → `listen()` → `accept()`이다.
  - 자바는 `new ServerSocket(port)`가 `socket()` + `bind()`를 한다.
  - **`bind()`가 내부적으로 `listen()`까지** 한다(자바에는 `listen()` 메소드가 없다).
- **옵션 설정과 바인딩**
  - TCP 옵션은 **`bind()` 전**에 바꿔야 하므로 빈 `ServerSocket()` + `bind(SocketAddress)` 방식이 있다.
  - IP 주소를 주지 않으면 `0.0.0.0`(모든 인터페이스, Multihomed Host)에 바인딩된다.
- **대기 소켓과 통신 소켓**
  - `ServerSocket` = **대기 소켓**(접속만 담당, 스트림 없음)
  - `accept()`가 돌려주는 `Socket` = **통신 소켓**
  - 클라이언트가 4개면 서버 소켓은 5개이다.
  - 통신 소켓의 지역 포트는 대기 소켓과 같다.
  - 서버는 통신 소켓을 지역 IP · 지역 포트 · 원격 IP · 원격 포트 4가지로 구분한다.
- **연결 대기 큐**
  - 3-way 핸드셰이크는 **운영체제**가 한다.
  - 진행 중인 요청은 **SYN 큐**, 완료되었지만 `accept()` 전인 연결은 **accept 큐**(`queueLimit`)에 있다.
  - `accept()`는 한 번에 **하나**를 꺼낸다.
  - 예매 대기열은 응용(사이트 서버)이 관리하는 별개의 것이다.
- **반복 서버와 동시 서버**
  - `accept()`를 한 번만 부르는 에코 서버는 클라이언트 하나만 서비스한다.
  - `while (true)`로 감싼 **반복 서버**는 차례로 하나씩 서비스한다.
  - **동시 서버**(멀티스레드)는 동시에 서비스한다.
  - 통신 소켓은 클라이언트가 끝날 때, 대기 소켓은 서버가 끝날 때 닫는다.
- **UDP 통신**
  - UDP는 연결이 없어 소켓에 상대 정보를 저장하지 않는다.
  - 보낼 때마다 **데이터 + 상대 IP + 상대 포트**를 `DatagramPacket`에 담아 `send()`한다.
  - `receive()`한 패킷에서 보낸 쪽 IP · 포트를 얻는다.
  - 입 · 출력 스트림은 쓰지 않는다.
- **UDP 서버와 클라이언트**
  - UDP 서버는 `new DatagramSocket(port)`로 포트를 정하고 먼저 `receive()`로 기다린다.
  - 클라이언트는 `new DatagramSocket()`으로 먼저 `send()`한다.
  - 소켓 **하나**로 여러 상대와 통신한다(1:N).
- **Connected UDP**
  - `connect()`로 원격 IP · 포트를 소켓에 저장해 `send()`의 설정 · 삭제 단계(처리 시간의 약 1/3)를 줄인다.
  - 연결 과정이 없으므로 잘못된 주소를 넣어도 오류가 나지 않는다.
  - 끝나면 `disconnect()`한다.
  - connected 소켓으로 다른 주소에 보내면 예외가 나고, 다른 주소에서 온 데이터그램은 받지 않고 버린다.

## 예제 코드 ([`code/`](code/README.md))

| 파일 | 차시 | 내용 |
|---|---|---|
| [MakeServerSocket_Example.java](code/README.md#서버-소켓-만들기-makeserversocket_example) | 9-1 | `new ServerSocket(80)` (이 PC는 80번 사용 중 → `BindException`) |
| [EchoServer_TCP.java](code/README.md#에코-서버-echoserver_tcp--echoclient_tcp) · [EchoClient_TCP.java](code/README.md#에코-서버-echoserver_tcp--echoclient_tcp) | 9-1 | 에코 서버: IP 미제공 `0.0.0.0` / 제공 `127.0.0.1`, 두 번째 클라이언트는 `Connection reset` |
| [EchoServerIterative_TCP.java](code/README.md#반복-에코-서버-echoserveriterative_tcp) | 9-1 | 반복 서버: 클라이언트 4개를 차례로, 나중 클라이언트는 accept 큐에서 대기 |
| [ChattingServer_TCP.java](code/README.md#채팅-프로그램-chattingserver_tcp--chattingclient_tcp) · [ChattingClient_TCP.java](code/README.md#채팅-프로그램-chattingserver_tcp--chattingclient_tcp) | 9-1 | 번갈아 한 줄씩 채팅, 어느 쪽이든 `quit`이면 종료 |
| [CalculatorServer_TCP.java](code/README.md#계산기-프로그램-calculatorserver_tcp--calculatorclient_tcp) · [CalculatorClient_TCP.java](code/README.md#계산기-프로그램-calculatorserver_tcp--calculatorclient_tcp) | 9-1 | `StringTokenizer`로 계산 (⚠ 예외 처리 추가) |
| [EchoServer_UDP.java](code/README.md#udp-에코-서버와-클라이언트-echoserver_udp--echoclient_udp) · [EchoClient_UDP.java](code/README.md#udp-에코-서버와-클라이언트-echoserver_udp--echoclient_udp) | 9-2 | UDP 에코: 소켓 하나로 두 클라이언트 처리, `Remote: null, -1` |
| [EchoClient_ConnectedUDP.java](code/README.md#connected-udp-에코-클라이언트-echoclient_connectedudp) | 9-2 | `connect()` 전후 · `disconnect()` 뒤의 원격 주소 |
| [StringBytesCheck.java](code/README.md#문자-수와-바이트-수-stringbytescheck) | 9-2 | 💡 `length()` vs `getBytes().length` (UTF-8 · UTF-16) |

## 실행 방법

`code/` 폴더에서 실행한다. 한글을 입출력할 때는 인코딩 옵션을 붙인다.

```text
java -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 StringBytesCheck.java
```

- 서버 · 클라이언트 예제는 터미널 두 개(반복 서버를 여러 클라이언트로 시험하려면 그 이상)가 필요하다. **서버를 먼저** 실행하고, 서버에 `Waiting for connection...`(UDP는 `Waiting for incoming data...`)이 보이면 클라이언트를 실행한다.
  - TCP: `EchoServer_TCP` / `EchoServerIterative_TCP` ↔ `EchoClient_TCP`, `ChattingServer_TCP` ↔ `ChattingClient_TCP`, `CalculatorServer_TCP` ↔ `CalculatorClient_TCP`
  - UDP: `EchoServer_UDP` ↔ `EchoClient_UDP` 또는 `EchoClient_ConnectedUDP`
- 모든 서버가 포트 5000을 쓰므로 서버는 하나씩만 실행한다. `BindException: Address already in use`가 나면 포트 5000을 쓰는 다른 프로그램을 끝내고 다시 실행한다.
- 반복 서버 · 채팅 서버 · 계산기 서버 · UDP 서버는 `while (true)`로 계속 기다리므로 `Ctrl + C`로 끝낸다.

---

[🏠 융합프로젝트](../README.md) · **9주차 학습 가이드** · 📑 [9-1](9-1-tcp-server.md) · [9-2](9-2-udp.md) · [💻 예제 코드](code/README.md)

[◀ 7-3. 스트림 입출력과 에코 클라이언트](../week07-tcp-client/7-3-stream-io-and-echo-client.md) · 다음: [9-1. TCP 서버 (ServerSocket · accept · 반복 서버) ▶](9-1-tcp-server.md)
