# Week 10: 프로그램 구현 개선과 소켓 옵션

[🏠 융합프로젝트](../README.md) · **10주차 학습 가이드** · 📑 [10-1](10-1-data-boundary.md) · [10-2](10-2-socket-close-and-half-close.md) · [10-3](10-3-serialization-and-packet.md) · [10-4](10-4-socket-options.md) · [💻 예제 코드](code/README.md)

[◀ 9-2. UDP (DatagramSocket · DatagramPacket · Connected UDP)](../week09-tcp-server-udp/9-2-udp.md) · 다음: [10-1. 데이터 경계: TCP 바이트 스트림과 UDP 데이터그램 ▶](10-1-data-boundary.md)

융합프로젝트(GA1011) 10주차 정리이다. 강의 자료 `7-프로그램 구현 개선`과 `8-소켓 옵션`을 다룬다. TCP 바이트 스트림에서 데이터 경계를 직접 만드는 방법(TLV), 소켓을 올바르게 끝내는 방법(Half-Close), 객체를 바이트로 바꿔 보내는 방법(직렬화), 소켓 옵션과 설정 시점을 배운다.

| 표시 | 의미 |
|---|---|
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| ⚠ **주의** | 자주 틀리는 부분, 강의 자료의 오류 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 10-1 | [데이터 경계](10-1-data-boundary.md) | TCP 바이트 스트림과 UDP 데이터그램, 송수신 단위 불일치, 길이 정보(헤더 + 데이터), TLV 형식, `readNBytes`와 `readFully`, ByteStream · TLV · UDP 예제 |
| 10-2 | [TCP 소켓 종료](10-2-socket-close-and-half-close.md) | 강제적인 종료 `close()`와 FIN/ACK 절차, Half-Close `shutdownInput`/`shutdownOutput`, 상황별 종료 순서, 정상(FIN) · 비정상(RST) 종료 확인, `isConnected`/`isClosed`의 오해 |
| 10-3 | [데이터 직렬화](10-3-serialization-and-packet.md) | 병렬 ↔ 직렬, 자바 직렬화(`Serializable`, `serialVersionUID`, `transient`, 스트림 개설 순서), 패킷 직렬화(로그인 패킷 9바이트 헤더, 비트 · int · short ↔ 바이트 변환) |
| 10-4 | [소켓 옵션](10-4-socket-options.md) | TCP_NODELAY(Nagle), SO_LINGER, SO_TIMEOUT, SO_SNDBUF/SO_RCVBUF, SO_KEEPALIVE, OOBINLINE, SO_REUSEADDR(TIME_WAIT), 옵션 설정 시점 |

## 핵심 정리

- ★ **데이터 경계**
  - TCP는 **바이트 스트림**이라 데이터 경계가 없다.
  - `write()` 한 번이 `read()` 한 번으로 오지 않는다.
  - UDP는 **데이터그램**이라 `send()` 한 번 = `receive()` 한 번이다(버퍼보다 크면 잘린다).
- **TCP 경계 만들기**
  - TCP에서 경계가 필요하면 응용이 만든다.
  - 고정 길이 헤더에 **길이**를 넣어 먼저 보낸다(TLV: Type, Length, Value).
  - 받는 쪽은 헤더를 읽은 뒤 **그 길이만큼** 읽는다.
  - `read()` 한 번으로는 안 되므로 반복하거나 `readFully()`/`readNBytes()`를 쓴다.
- **길이만큼 읽기**
  - `readNBytes()`는 다 못 채우고 스트림이 끝나면 읽은 만큼 반환한다.
  - `readFully()`는 `EOFException`을 던진다.
- **Half-Close**
  - `close()`는 입 · 출력을 모두 닫아 상대가 보낸 남은 데이터를 읽을 수 없다.
  - **`shutdownOutput()`**(Half-Close)은 출력만 닫고 FIN을 보내므로, `read()`가 NULL(EOF)이 될 때까지 받은 뒤 `close()`한다.
  - `shutdownInput()`은 FIN을 보내지 않는다.
- **종료 감지**
  - 정상 종료(FIN)는 `read()`의 NULL/−1/EOF로 안다.
  - 비정상 종료(RST)는 `SocketException`으로 안다.
  - `isConnected()`/`isClosed()`는 **내 소켓**의 이력일 뿐 상대와의 연결 상태가 아니다.
- **직렬화**
  - 자바 직렬화(`Serializable`, `ObjectOutputStream`을 **먼저** 생성)는 자바끼리만 통하고 메타 정보 때문에 2\~10배 길다.
  - 서버와 클라이언트의 언어가 다를 수 있으므로 **패킷 직렬화**(형식을 정의하고 값만 바이트로)를 쓴다.
- **소켓 옵션**
  - TCP_NODELAY `true` = Nagle 끔(즉시 전송, 실시간 게임)
  - SO_LINGER는 `close()` 때 남은 데이터 처리
  - SO_TIMEOUT은 `read()`/`accept()` 대기 제한(`SocketTimeoutException`)
  - SO_KEEPALIVE는 2시간 무통신 시 probe
  - SO_REUSEADDR는 TIME_WAIT 포트 재사용(서버에 중요)
- ★ **옵션 설정 시점**
  - 클라이언트는 **`connect()` 전**
  - 서버 연결용 소켓은 **`bind()` 전**
  - 서버 통신용 소켓은 **`accept()` 직후**

## 예제 코드

강의 자료의 `7-프로그램 구현 개선/`과 `8-소켓 옵션/`을 [`code/`](code/README.md) 한 폴더로 모았다.

| 노트 | 예제 | 내용 |
|---|---|---|
| 10-1 | [ByteStreamServer_TCP · ByteStreamClient_TCP](code/README.md#tcp-데이터-경계-예제) | `write()` 3번이 `readLine()` 1번으로 |
| 10-1 | [ByteStreamTLVServer_TCP · ByteStreamTLVClient_TCP](code/README.md#tlv-형식-프로그램-예제) | TLV 형식 송수신, `readFully()` |
| 10-1 | [DataBoundaryServer_UDP · DataBoundaryClient_UDP](code/README.md#udp-데이터-경계-예제) | UDP는 경계 유지 |
| 10-2 | [EchoServerClose_TCP · EchoClientClose_TCP](code/README.md#강제적인-종료-예제) | `close()` → "Good bye"를 못 받음 |
| 10-2 | [EchoClientHalfClose_TCP](code/README.md#일반적인-종료-예제-half-close) | `shutdownOutput()` → "Good bye"를 받음 |
| 10-3 | [LoginMessage · LoginServer_TCP · LoginClient_TCP](code/README.md#자바-직렬화를-이용한-로그인-프로그램) | 자바 직렬화 로그인 |
| 10-3 | [Packet · Message · LoginPacketServer_TCP · LoginPacketClient_TCP](code/README.md#패킷-직렬화를-이용한-로그인-프로그램) | 패킷 직렬화 로그인 |
| 10-4 | [TCPOptionClient](code/README.md#소켓-옵션-클라이언트) · [TCPOptionServer](code/README.md#소켓-옵션-서버) | `connect()`/`bind()` 전 옵션 설정, SO_TIMEOUT |

## 실행 방법

`code/` 폴더에서 실행한다. 서버 · 클라이언트 예제는 터미널 두 개를 열어 **서버를 먼저** 실행한다.

```text
cd code
java EchoServerClose_TCP.java         (터미널 1)
java EchoClientHalfClose_TCP.java     (터미널 2)
```

- 로그인 예제는 다른 파일의 클래스(`LoginMessage`, `Message`, `Packet`)를 쓴다. JDK 22 이상은 `java LoginServer_TCP.java`로 바로 실행되고, JDK 21 이하는 `javac -encoding UTF-8 *.java`로 먼저 컴파일한 뒤 `java LoginServer_TCP`처럼 실행한다. 자세한 내용은 [code/README.md의 실행 방법](code/README.md#실행-방법)에 있다.
- `TCPOption*`을 뺀 예제는 모두 5000번 포트를 쓰므로 서버는 한 번에 하나만 띄운다.

→ 컴퓨터네트워크 과목의 관련 노트: [9-1 바이트 스트림과 메시지 경계](../../computer-network/week09-tcp-control/9-1-tcp-overview-and-segment.md#바이트-스트림과-메시지-경계) · [9-2 지연 ACK](../../computer-network/week09-tcp-control/9-2-tcp-reliable-transfer.md#지연-ack-delayed-ack) · [9-3 흐름 제어와 연결 관리](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md) (버퍼, 타이머, 연결 종료, TIME_WAIT, RST) · [9-4 혼잡 제어](../../computer-network/week09-tcp-control/9-4-congestion-control.md)

---

[🏠 융합프로젝트](../README.md) · **10주차 학습 가이드** · 📑 [10-1](10-1-data-boundary.md) · [10-2](10-2-socket-close-and-half-close.md) · [10-3](10-3-serialization-and-packet.md) · [10-4](10-4-socket-options.md) · [💻 예제 코드](code/README.md)

[◀ 9-2. UDP (DatagramSocket · DatagramPacket · Connected UDP)](../week09-tcp-server-udp/9-2-udp.md) · 다음: [10-1. 데이터 경계: TCP 바이트 스트림과 UDP 데이터그램 ▶](10-1-data-boundary.md)
