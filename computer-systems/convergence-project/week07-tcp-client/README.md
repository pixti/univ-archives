# Week 07: TCP 클라이언트 (java.net · Socket · 입출력 스트림 · 에코 클라이언트)

[🏠 융합프로젝트](../README.md) · **7주차 학습 가이드** · 📑 [7-1](7-1-java-net-and-socket-procedure.md) · [7-2](7-2-socket-creation-and-connection.md) · [7-3](7-3-stream-io-and-echo-client.md) · [💻 예제 코드](code/README.md)

[◀ 6-4. 소켓 기초](../week06-socket-overview/6-4-socket-basics.md) · 다음: [7-1. 자바 네트워크 패키지와 소켓 프로그래밍 절차 ▶](7-1-java-net-and-socket-procedure.md)

융합프로젝트(GA1011) 7주차 정리이다. 강의 자료 `4-TCP 클라이언트`와 수업 필기를 합쳐 정리하였다. 내용이 길어서 주제별로 노트 3개로 나누었다.

- 모든 코드는 **JDK 25**로 실행을 확인하였다.
- TCP · UDP, 포트, 다중화, 3-way 핸드셰이크, 흐름 제어는 같은 학기 **컴퓨터네트워크** 과목의 노트로 연결해 두었다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드의 오류 |
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명 (수업 필기) |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 7-1 | [자바 네트워크 패키지와 소켓 프로그래밍 절차](7-1-java-net-and-socket-procedure.md) | `java.io` · `java.net` · `java.rmi`, `java.net` 클래스 · 예외 계층, 이 수업의 6가지 클래스, TCP vs UDP(클라이언트별 소켓, 4가지 구분자), C/C++ 절차(`socket` · `bind` · `listen` · `connect` · `accept`), 자바 절차(⚠ `listen()`은 `ServerSocket`에서), 소켓 구조체 6가지 정보 |
| 7-2 | [Socket 생성과 연결](7-2-socket-creation-and-connection.md) | 클라이언트 작성 4단계, `InetAddress` · `SocketAddress` · `InetSocketAddress`, `Socket` 생성자(⚠ `UnknownHostException`), 빈 소켓이 필요한 이유(옵션은 `connect()` 전에), 주요 메소드, 연결 예 #1 \~ #3(⚠ 클라이언트 `bind()`) |
| 7-3 | [스트림 입출력과 에코 클라이언트](7-3-stream-io-and-echo-client.md) | `getInputStream()` · `getOutputStream()`, 바이트 → 문자 → 버퍼 스트림, `"\n"`과 `flush()`, `write()` · `read()` 리턴의 의미와 블로킹, `read()`의 -1(⚠ `readLine()`은 `null`), 에코 클라이언트 |

## 핵심 정리

- **자바 소켓 클래스**
  - 이 수업은 `java.net`(전송 계층)의 6가지 클래스 `InetAddress`, `SocketAddress`, `Socket`, `ServerSocket`, `DatagramPacket`, `DatagramSocket`을 쓴다.
  - TCP는 서버(`ServerSocket`)와 클라이언트(`Socket`) 클래스가 다르다.
  - UDP는 둘 다 `DatagramSocket`이다.
- **소켓 구분**
  - TCP 서버는 연결을 수락한 뒤 **클라이언트마다 새 소켓**을 만든다.
  - 그래서 TCP 소켓은 **수신자 IP · 수신자 포트 · 송신자 IP · 송신자 포트 4가지**로 구분한다.
  - UDP 소켓은 **수신자 포트** 하나로 구분한다.
- **C/C++과 자바 대응**
  - C/C++의 `socket()` + `connect()`는 자바의 `new Socket(host, port)`이다.
  - `socket()` + `bind()` + `listen()`은 `new ServerSocket(port)`이다.
  - 클라이언트가 **무조건** `connect()`한다.
  - 서버는 `bind()`로 IP · 포트를 고정한 뒤 기다린다.
- **소켓 구조체**
  - 지역 IP · 지역 포트 · 원격 IP · 원격 포트 · 송신 버퍼 · 수신 버퍼
  - 클라이언트의 지역 IP · 포트는 운영체제가 채운다.
- **빈 소켓 연결**
  - TCP 옵션은 `socket()`과 `connect()` **사이**에서 바꿔야 하므로, 빈 소켓 `new Socket()` + `connect(SocketAddress)` 방식이 따로 있다.
- **입출력 스트림**
  - 자바는 소켓과 응용 계층을 **입 · 출력 스트림** 두 개로 연결한다.
  - 문자열은 `BufferedReader(InputStreamReader)` · `BufferedWriter(OutputStreamWriter)`로 주고받는다.
  - 보낼 때 `"\n"`을 붙이고 `flush()`한다.
- **버퍼 복사와 연결 끊김**
  - `write()` 리턴 = 송신 버퍼로 **복사 완료**(전송 완료가 아님)
  - `read()` 리턴 = 수신 버퍼에서 **복사 완료**
  - 버퍼가 가득 차거나 비면 기다린다.
  - 상대가 연결을 끊으면 `read()`는 **-1**, `readLine()`은 **`null`** 을 돌려준다.

## 예제 코드 ([`code/`](code/README.md))

| 파일 | 차시 | 내용 |
|---|---|---|
| [MakeSocket_Example.java](code/README.md#서버에-연결하기-makesocket_example) | 7-2 | `new Socket("www.naver.com", 80)`으로 생성 + 연결 (⚠ 서버가 없으면 `ConnectException`) |
| [CheckPorts_Example.java](code/README.md#열린-포트-검사-checkports_example) | 7-2 | 80, 81번 포트 검사 (81번은 약 21초 뒤 시간 초과) |
| [SocketMethods_Example.java](code/README.md#소켓의-주소-정보-확인-socketmethods_example) | 7-2 | 원격 · 지역 IP 주소와 포트 번호 출력 (지역 포트는 매번 다름) |
| [EchoClient_TCP.java](code/README.md#에코-클라이언트와-서버-echoclient_tcp--echoserver_tcp) | 7-3 | 에코 클라이언트 (⚠ 연결 실패 시 `finally`의 `NullPointerException` 수정) |
| [EchoServer_TCP.java](code/README.md#에코-클라이언트와-서버-echoclient_tcp--echoserver_tcp) | 7-3 | 에코 클라이언트를 시험하는 서버 (127.0.0.1:5000) |

## 실행 방법

`code/` 폴더에서 실행한다. 한글을 입출력할 때는 인코딩 옵션을 붙인다.

```text
java -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 MakeSocket_Example.java
```

- `MakeSocket_Example`, `CheckPorts_Example`, `SocketMethods_Example`은 인터넷 연결이 필요하다.
- 에코 예제는 터미널 두 개가 필요하다. 터미널 1에서 `java EchoServer_TCP.java`를 **먼저** 실행하고, `Waiting for connection...`이 보이면 터미널 2에서 `java EchoClient_TCP.java`를 실행한다. 클라이언트에서 `quit`을 입력하면 둘 다 끝난다.
- 서버가 `java.net.BindException: Address already in use`로 끝나면 포트 5000을 다른 프로그램이 쓰고 있는 것이다. 그 프로그램을 끝내거나 잠시 뒤 다시 실행한다.

---

[🏠 융합프로젝트](../README.md) · **7주차 학습 가이드** · 📑 [7-1](7-1-java-net-and-socket-procedure.md) · [7-2](7-2-socket-creation-and-connection.md) · [7-3](7-3-stream-io-and-echo-client.md) · [💻 예제 코드](code/README.md)

[◀ 6-4. 소켓 기초](../week06-socket-overview/6-4-socket-basics.md) · 다음: [7-1. 자바 네트워크 패키지와 소켓 프로그래밍 절차 ▶](7-1-java-net-and-socket-procedure.md)
