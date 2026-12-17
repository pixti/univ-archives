# 컴퓨터네트워크 × 융합프로젝트 연결 학습 지도

[🏠 컴퓨터 시스템](README.md) · [컴퓨터네트워크 기말 대비](computer-network/final-exam/README.md) · [융합프로젝트 기말 대비](convergence-project/final-exam/README.md)

---

융합프로젝트의 네트워크 프로그래밍 파트(6\~12주차)는 컴퓨터네트워크의 **전송 계층(TCP · UDP)** 을 자바 소켓으로 직접 다루는 수업이다. 컴퓨터네트워크가 "TCP가 안에서 무엇을 하는가"를 다룬다면, 융합프로젝트는 "그 동작이 소켓 API에서 어떻게 보이는가"를 다룬다. 같은 개념을 양쪽에서 한 번에 정리하면 두 과목의 기말을 함께 대비할 수 있다.

- 아래 표에서 한 줄은 **한 개념**이다. 왼쪽(원리)을 먼저 읽고 오른쪽(코드)으로 넘어간다.
- 마지막의 [연결 문제](#3-연결-문제)는 두 과목을 한 문제에 섞었다. 양쪽 모두 출제될 수 있는 관점이다.

## 1. 개념 대응표

### 연결과 데이터 전송

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 융합프로젝트 (소켓 코드) | 연결 포인트 |
|---|---|---|---|
| ★ 바이트 스트림 | 순서 번호는 **바이트**마다 붙는다 ([9-1](computer-network/week09-tcp-control/9-1-tcp-overview-and-segment.md#바이트-스트림과-메시지-경계), 문제 [1-1](computer-network/final-exam/1-tcp.md#문제-1-순서-번호와-ack-번호-수업-질문)) | **데이터 경계**가 없다 → 길이 헤더 · TLV ([10-1](convergence-project/week10-socket-options/10-1-data-boundary.md), 문제 [3-1](convergence-project/final-exam/3-boundary-options-thread.md#문제-1-tcp-데이터-경계) · [3-2](convergence-project/final-exam/3-boundary-options-thread.md#문제-2-길이-헤더로-메시지-주고받기)) | TCP가 메시지가 아니라 바이트를 세기 때문에 응용이 경계를 만들어야 한다. |
| ★ 3-way 핸드셰이크 | SYN → SYN+ACK → ACK, SYN은 순서 번호 1 소비 ([9-3](computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#tcp-3-way-핸드셰이크), 문제 [1-2](computer-network/final-exam/1-tcp.md#문제-2-3-way-핸드셰이크와-데이터-전송-수업-예제)) | `new Socket()`/`connect()`가 시작, **운영체제**가 수행, 진행 중 = SYN 큐, 완료 = accept 큐, `accept()`는 꺼내기만 ([9-1 §4](convergence-project/week09-tcp-server-udp/9-1-tcp-server.md), 문제 [2-6](convergence-project/final-exam/2-socket-basics.md#문제-6-syn-큐--accept-큐)) | `accept()`가 핸드셰이크를 하는 것이 아니다. 핸드셰이크가 끝난 연결을 꺼낼 뿐이다. |
| ★ 연결 구분 | TCP 역다중화 = 출발지 · 목적지 IP와 포트 4개 ([6-1](computer-network/week06-transport-layer/6-1-transport-services-and-multiplexing.md#연결-지향형-역다중화-tcp)) | 대기 소켓 1 + 통신 소켓 n, 통신 소켓은 서버 포트가 모두 같다 ([9-1](convergence-project/week09-tcp-server-udp/9-1-tcp-server.md), 문제 [2-5](convergence-project/final-exam/2-socket-basics.md#문제-5-tcp-서버-소켓)) | 서버 포트가 같아도 상대 IP · 포트가 다르면 다른 소켓이다. |
| 포트 번호 | 16비트, 잘 알려진 포트(HTTP 80, DNS 53 …) ([3-1](computer-network/week03-application-layer/3-1-application-architectures.md), [6-1](computer-network/week06-transport-layer/6-1-transport-services-and-multiplexing.md#포트-번호의-할당)) | 0\~1023 · 1024\~49151 · 49152\~65535 ([6-4](convergence-project/week06-socket-overview/6-4-socket-basics.md), 문제 [2-3](convergence-project/final-exam/2-socket-basics.md#문제-3-포트와-바이트-순서)) | 클라이언트 포트는 OS가 동적 범위에서 고른다. |
| 흐름 제어 | rwnd = 버퍼 − (받음 − 읽음), rwnd 0이면 송신 중지 ([9-3](computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#1-흐름-제어-flow-control), 문제 [1-5](computer-network/final-exam/1-tcp.md#문제-5-흐름-제어-수업-예제)) | `write()` = 송신 버퍼로 복사, `read()` = 수신 버퍼에서 복사 ([7-3 §3](convergence-project/week07-tcp-client/7-3-stream-io-and-echo-client.md), 문제 [2-7](convergence-project/final-exam/2-socket-basics.md#문제-7-write와-read의-리턴)) | 수신 응용이 `read()`를 안 하면 rwnd가 0이 되고, 송신 버퍼가 차서 상대의 `write()`가 **블로킹**된다. |
| 버퍼 크기 | 수신 버퍼 크기가 rwnd의 상한 | SO_RCVBUF · SO_SNDBUF, 연결 **전에** 설정 ([10-4 §5](convergence-project/week10-socket-options/10-4-socket-options.md)) | 버퍼 크기는 핸드셰이크 때 알려 주므로 `connect()` · `bind()` 전에 정한다. |
| 작은 데이터 모으기 | (지연 ACK, 송신 측이 세그먼트를 모아 보냄) ([9-2](computer-network/week09-tcp-control/9-2-tcp-reliable-transfer.md)) | **Nagle** 알고리즘, TCP_NODELAY true = 끔 ([10-4 §2](convergence-project/week10-socket-options/10-4-socket-options.md)) | Nagle은 컴퓨터네트워크 노트에는 없고 융합프로젝트에서 다룬다. |
| 바이트 순서 | 네트워크 바이트 순서 = 빅 엔디안 | `DataOutputStream`은 빅 엔디안, C는 `htons` ([6-4 §6](convergence-project/week06-socket-overview/6-4-socket-basics.md), 문제 [2-3](convergence-project/final-exam/2-socket-basics.md#문제-3-포트와-바이트-순서)) | 헤더의 포트 · 길이 필드를 읽는 방식과 같다. |

### 연결 종료

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 융합프로젝트 (소켓 코드) | 연결 포인트 |
|---|---|---|---|
| ★ FIN과 half close | FIN도 순서 번호 1 소비, FIN_WAIT · CLOSE_WAIT에서 한쪽만 닫힌 상태 ([9-3](computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-종료)) | `shutdownOutput()` = FIN 전송, 상대 `read()` = **−1** ([10-2](convergence-project/week10-socket-options/10-2-socket-close-and-half-close.md), 문제 [3-4](convergence-project/final-exam/3-boundary-options-thread.md#문제-4-소켓-종료와-half-close)) | −1(EOF)은 "FIN을 받았다"는 뜻이다. |
| ★ RST | 비정상 종료 · 모르는 연결에 대한 리셋 ([9-3](computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-리셋-rst)) | RST를 받으면 **`SocketException`**, SO_LINGER(true, 0)으로 `close()`하면 RST 전송 ([10-4 §3](convergence-project/week10-socket-options/10-4-socket-options.md)) | FIN = 정상(−1), RST = 비정상(예외)으로 구분한다. |
| ★ TIME_WAIT | 먼저 닫은 쪽이 2 × MSL 대기 ([9-3](computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#time_wait과-자원-반납)) | 서버 재시작 시 `Address already in use` → **SO_REUSEADDR** ([10-4 §8](convergence-project/week10-socket-options/10-4-socket-options.md)) | 서버가 먼저 `close()`하면 서버 포트가 TIME_WAIT에 남는다. |
| Keep-alive | 연결 유지 타이머: 7200초 무통신 → probe 75초 간격 9번 ([9-3 §2](computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#2-tcp-타이머의-종류)) | **SO_KEEPALIVE** ([10-4 §6](convergence-project/week10-socket-options/10-4-socket-options.md)) | 같은 타이머를 켜는 옵션이다. |
| 재전송 타이머 | RTO = S + 4D ([9-2](computer-network/week09-tcp-control/9-2-tcp-reliable-transfer.md), 문제 [1-3](computer-network/final-exam/1-tcp.md#문제-3-rto-계산-수업-예제)) | SO_TIMEOUT은 응용의 `read()` · `accept()` 대기 한도 ([10-4 §4](convergence-project/week10-socket-options/10-4-socket-options.md)) | ⚠ 이름이 비슷하지만 **다르다**. RTO는 TCP 내부 재전송, SO_TIMEOUT은 응용의 블로킹 한도이다. |

### UDP와 응용 프로토콜

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 융합프로젝트 (소켓 코드) | 연결 포인트 |
|---|---|---|---|
| ★ UDP | 비연결, 헤더 8바이트, 수신 포트 하나로 역다중화 ([6-2](computer-network/week06-transport-layer/6-2-udp-and-checksum.md)) | `DatagramSocket` 하나로 1:N, 패킷마다 주소, **경계 유지** ([9-2](convergence-project/week09-tcp-server-udp/9-2-udp.md), 문제 [2-8](convergence-project/final-exam/2-socket-basics.md#문제-8-tcp와-udp-프로그래밍)) | 연결이 없으므로 Connected UDP의 `connect()`는 아무것도 주고받지 않는다. |
| UDP를 쓰는 프로토콜 | DHCP UDP 67/68 ([11-2](computer-network/week11-ip-protocol/11-2-dhcp.md)), RIP UDP 520 ([13-1](computer-network/week13-dynamic-routing/13-1-rip.md)) | `DatagramSocket(67)`처럼 포트에 bind | 요청 하나 · 응답 하나, 브로드캐스트 → UDP |
| TCP를 쓰는 프로토콜 | BGP TCP 179 ([13-3](computer-network/week13-dynamic-routing/13-3-bgp.md)), SMTP · HTTP | `ServerSocket(179)` → `accept()` | 신뢰성 · 순서가 필요한 긴 세션 → TCP |
| 프로토콜 설계 | 헤더 필드(TCP · IP · UDP) | 구문 · 의미 · 타이밍, **TLV**, 프로젝트 패킷 `TYPE · CODE · LENGTH · DATA` ([6-2](convergence-project/week06-socket-overview/6-2-protocol-design.md), 문제 [3-3](convergence-project/final-exam/3-boundary-options-thread.md#문제-3-팀-프로젝트-패킷)) | IP 헤더의 Total Length, UDP의 Length처럼 **길이 필드**로 경계를 표시하는 방식이 같다. |
| 크기 제한 | MTU 1500 → MSS 1460, 단편화 ([11-3](computer-network/week11-ip-protocol/11-3-ip-datagram-and-ipv6.md), 문제 [3-1](computer-network/final-exam/3-nat-dhcp-fragmentation.md#문제-1-ip-단편화-수업-예제)) | LENGTH 2바이트 → 최대 65,535, 이미지 32 KB 조각 | TCP는 큰 `write()`도 MSS로 알아서 자른다. 프로젝트의 조각은 **응용 패킷 크기 제한** 때문이다. |
| NAT · PAT | 공인 IP 하나 + 포트로 내부 호스트 구분 ([11-1](computer-network/week11-ip-protocol/11-1-nat.md#nat-오버로딩-pat), 문제 [3-7](computer-network/final-exam/3-nat-dhcp-fragmentation.md#문제-7-nat-오버로딩-pat)) | 서버가 보는 상대 주소 = `socket.getInetAddress()` · `getPort()` | 사설망 클라이언트는 서버에 **공인 IP와 바뀐 포트**로 보인다. |

### 동시성과 트랜잭션 (융합프로젝트 안의 연결)

| 개념 | 🗄 DB 파트 | 🔌 쓰레드 파트 | 연결 포인트 |
|---|---|---|---|
| 동시 접근 | 격리성, 격리 수준 (문제 [1-5](convergence-project/final-exam/1-db-programming.md#문제-5-acid와-격리-수준)) | 임계 영역, `synchronized` (문제 [3-8](convergence-project/final-exam/3-boundary-options-thread.md#문제-8-동기화)) | 같은 문제(동시에 같은 데이터를 바꿈)를 DB와 JVM에서 각각 푼다. |
| 묶어서 실행 | 원자성, `commit` · `rollback` (문제 [1-6](convergence-project/final-exam/1-db-programming.md#문제-6-jdbc-트랜잭션-코드)) | 검사 + 변경을 한 lock 안에 | 잔액 검사와 출금을 쪼개면 둘 다 깨진다. |
| 프로젝트 | `SELECT … FOR UPDATE` 행 잠금 | ClientHandler 쓰레드마다 커넥션 하나 (문제 [3-9](convergence-project/final-exam/3-boundary-options-thread.md#문제-9-멀티쓰레드-서버)) | 서버가 여러 대여도 지켜지는 쪽은 DB 잠금이다. |

## 2. 묶음 학습 순서

각 묶음은 왼쪽 과목 문제를 먼저 풀고 바로 오른쪽 과목 문제로 넘어간다. 원리 → 코드 순서로 보면 한 번 이해한 내용을 두 번 쓰게 된다.

| 묶음 | 🌐 컴퓨터네트워크 | 🔌 융합프로젝트 | 핵심 질문 |
|:-:|---|---|---|
| A | [1-1](computer-network/final-exam/1-tcp.md#문제-1-순서-번호와-ack-번호-수업-질문) 순서 번호 · ACK | [3-1](convergence-project/final-exam/3-boundary-options-thread.md#문제-1-tcp-데이터-경계) · [3-2](convergence-project/final-exam/3-boundary-options-thread.md#문제-2-길이-헤더로-메시지-주고받기) · [3-3](convergence-project/final-exam/3-boundary-options-thread.md#문제-3-팀-프로젝트-패킷) 데이터 경계 · 패킷 | 왜 바이트 스트림에는 경계가 없는가? |
| B | [1-2](computer-network/final-exam/1-tcp.md#문제-2-3-way-핸드셰이크와-데이터-전송-수업-예제) 3-way 핸드셰이크 | [2-5](convergence-project/final-exam/2-socket-basics.md#문제-5-tcp-서버-소켓) · [2-6](convergence-project/final-exam/2-socket-basics.md#문제-6-syn-큐--accept-큐) 서버 소켓 · 큐 | 핸드셰이크는 누가, 언제 하는가? |
| C | [1-5](computer-network/final-exam/1-tcp.md#문제-5-흐름-제어-수업-예제) · [1-6](computer-network/final-exam/1-tcp.md#문제-6-흐름-제어-변형) 흐름 제어 | [2-7](convergence-project/final-exam/2-socket-basics.md#문제-7-write와-read의-리턴) `write()` · `read()` 리턴 | 버퍼가 차면 소켓 코드에서 무엇이 보이는가? |
| D | [1-9](computer-network/final-exam/1-tcp.md#문제-9-o--x) 연결 종료 · 타이머 OX | [3-4](convergence-project/final-exam/3-boundary-options-thread.md#문제-4-소켓-종료와-half-close) · [3-6](convergence-project/final-exam/3-boundary-options-thread.md#문제-6-소켓-옵션) 종료 · 옵션 | FIN · RST · TIME_WAIT · Keep-alive가 어떤 리턴 · 예외 · 옵션으로 보이는가? |
| E | [3-6](computer-network/final-exam/3-nat-dhcp-fragmentation.md#문제-6-dhcp-메시지의-주소) · [3-7](computer-network/final-exam/3-nat-dhcp-fragmentation.md#문제-7-nat-오버로딩-pat) DHCP · PAT, [4-9](computer-network/final-exam/4-routing.md#문제-9-o--x) 라우팅 프로토콜 OX | [2-3](convergence-project/final-exam/2-socket-basics.md#문제-3-포트와-바이트-순서) · [2-8](convergence-project/final-exam/2-socket-basics.md#문제-8-tcp와-udp-프로그래밍) 포트 · TCP vs UDP | 이 프로토콜은 TCP인가 UDP인가, 몇 번 포트인가? |

- 묶음에 없는 내용은 각 과목에만 있다. 컴퓨터네트워크의 IP 주소 · 라우팅 계산 · 링크 · 물리 계층, 융합프로젝트의 DB 파트 · 직렬화 · 쓰레드는 각 과목 문서로 따로 공부한다.

## 3. 연결 문제

### 연결 문제 1. 소켓 호출과 세그먼트

> 클라이언트(ISN 3000)가 `new Socket(서버, 9000)`으로 서버(ISN 8000)에 접속한다. 이어서 `"Hello"`(5바이트)를 `write()`하고 `shutdownOutput()`을 호출한다. 서버는 FIN을 받은 뒤 `"OK"`(2바이트)를 보내고 `close()`한다. 데이터 세그먼트는 ACK를 따로 받는다.
> ① 각 세그먼트의 Seq와 ACK 번호를 순서대로 쓰라.
> ② 서버의 `accept()`가 리턴되는 시점과 클라이언트의 `new Socket()`이 리턴되는 시점은?
> ③ 서버의 `read()`가 −1을 반환하게 만드는 세그먼트는? ④ TIME_WAIT에 들어가는 쪽은?

<details><summary><b>정답 보기</b></summary>

①

| # | 방향 | 소켓 호출 | 세그먼트 | Seq | ACK |
|:-:|:-:|---|---|:-:|:-:|
| 1 | C → S | `new Socket()` | SYN | 3000 | - |
| 2 | S → C | (운영체제) | SYN + ACK | 8000 | 3001 |
| 3 | C → S | (운영체제) | ACK | 3001 | 8001 |
| 4 | C → S | `write("Hello")` | 데이터 5바이트 | 3001 | 8001 |
| 5 | S → C | (운영체제) | ACK | 8001 | 3006 |
| 6 | C → S | `shutdownOutput()` | FIN | 3006 | 8001 |
| 7 | S → C | (운영체제) | ACK | 8001 | 3007 |
| 8 | S → C | `write("OK")` | 데이터 2바이트 | 8001 | 3007 |
| 9 | C → S | (운영체제) | ACK | 3007 | 8003 |
| 10 | S → C | `close()` | FIN | 8003 | 3007 |
| 11 | C → S | (운영체제) | ACK | 3007 | 8004 |

② 클라이언트의 `new Socket()`은 **SYN+ACK(2번)를 받고 ACK(3번)를 보낸 뒤** 리턴한다. 서버의 `accept()`는 핸드셰이크가 끝나 accept 큐에 들어간 연결을 **꺼낼 때** 리턴한다(3번 이후. 서버가 `accept()`를 늦게 부르면 연결은 그동안 accept 큐에서 기다린다).
③ **6번 FIN**. 서버가 "Hello"를 다 읽은 뒤의 `read()`가 −1을 반환한다.
④ 먼저 FIN을 보낸 **클라이언트**

</details>

<details><summary><b>풀이 보기</b></summary>

- ⚡ ACK = 상대 Seq + 소비한 길이. SYN · FIN은 1, 데이터는 바이트 수, 빈 ACK는 0을 소비한다.
- 3번 ACK는 데이터가 없으므로 Seq를 소비하지 않는다. 그래서 4번 데이터의 Seq도 **3001**이다.
- 4번 데이터 5바이트(3001\~3005) → 서버 ACK **3006**. 6번 FIN이 3006을 소비 → ACK **3007**.
- 서버는 SYN에 8000을 쓰고 8001부터 데이터를 보낸다. "OK" 2바이트(8001\~8002) → ACK **8003**. 서버 FIN이 8003을 소비 → ACK **8004**.
- 6번과 8번 사이가 **half close** 상태이다. 클라이언트는 출력만 닫았으므로 서버의 "OK"를 받을 수 있다. 클라이언트가 `shutdownOutput()` 대신 `close()`를 썼다면 "OK"를 받을 수 없다.
- TIME_WAIT(2 × MSL)는 **먼저 닫은 쪽**(active close)이 들어간다. 서버가 먼저 닫는 구조였다면 서버 포트가 TIME_WAIT에 남아, 재시작할 때 SO_REUSEADDR이 필요하다.
- 근거: 컴퓨터네트워크 [1-2](computer-network/final-exam/1-tcp.md#문제-2-3-way-핸드셰이크와-데이터-전송-수업-예제), 융합프로젝트 [2-6](convergence-project/final-exam/2-socket-basics.md#문제-6-syn-큐--accept-큐) · [3-4](convergence-project/final-exam/3-boundary-options-thread.md#문제-4-소켓-종료와-half-close)

</details>

### 연결 문제 2. 읽지 않는 서버

> 서버가 연결을 `accept()`한 뒤 `read()`를 전혀 호출하지 않는다. 서버의 수신 버퍼는 4,000바이트이고 클라이언트는 1,000바이트씩 계속 `write()`한다.
> ① 수신 버퍼가 가득 찼을 때 서버가 알리는 rwnd는?
> ② 그 뒤 클라이언트 프로그램에서는 어떤 일이 생기는가?
> ③ 클라이언트의 `write()`가 리턴되었다는 것은 서버가 데이터를 받았다는 뜻인가?

<details><summary><b>정답 보기</b></summary>

① **rwnd = 0** (= 4000 − (4000 − 0))
② 클라이언트 TCP는 더 보내지 못하고, 보내지 못한 데이터가 **송신 버퍼**에 쌓인다. 송신 버퍼까지 가득 차면 클라이언트의 `write()`가 **블로킹**된다(리턴되지 않는다).
③ **아니다.** `write()` 리턴은 데이터가 **송신 버퍼로 복사 완료**되었다는 뜻이다.

</details>

<details><summary><b>풀이 보기</b></summary>

- rwnd = 버퍼 크기 − (받은 바이트 − 응용이 읽은 바이트). 응용이 읽지 않으면 받은 만큼 그대로 줄어든다.
- rwnd가 0이면 송신 측은 영속 타이머(Persistence Timer)로 윈도우가 다시 열렸는지 확인한다.
- 서버가 `read()`를 호출하면 수신 버퍼가 비고 rwnd가 커져 전송이 다시 시작되고, 클라이언트의 `write()`도 리턴된다.
- 근거: 컴퓨터네트워크 [1-5](computer-network/final-exam/1-tcp.md#문제-5-흐름-제어-수업-예제), 융합프로젝트 [2-7](convergence-project/final-exam/2-socket-basics.md#문제-7-write와-read의-리턴)

</details>

### 연결 문제 3. PAT 뒤의 클라이언트

> 사설망 192.168.0.0/24의 PC 3대(192.168.0.11 · .12 · .13)가 PAT 라우터(공인 IP 203.0.113.7)를 거쳐 서버 198.51.100.5:9000에 접속했다. 라우터는 내부 포트를 각각 5001 · 5002 · 5003으로 바꾼다.
> ① 서버 프로그램에 만들어진 TCP 소켓은 모두 몇 개인가?
> ② 서버의 통신 소켓에서 `getInetAddress()`와 `getPort()`가 돌려주는 값은?
> ③ 서버는 세 연결을 무엇으로 구분하는가?

<details><summary><b>정답 보기</b></summary>

① **4개** (대기 소켓 1 + 통신 소켓 3)
② 세 소켓 모두 `getInetAddress()` = **203.0.113.7**, `getPort()` = 각각 **5001 · 5002 · 5003**
③ **(서버 IP, 서버 포트 9000, 상대 IP 203.0.113.7, 상대 포트)** 4개 값. 앞의 세 값이 모두 같으므로 **상대 포트**로 구분된다.

</details>

<details><summary><b>풀이 보기</b></summary>

- 서버는 사설 주소(192.168.0.x)를 볼 수 없다. PAT 라우터가 출발지 IP를 공인 IP로, 출발지 포트를 라우터가 고른 포트로 바꾸기 때문이다.
- 응답은 203.0.113.7:5001로 가고, 라우터가 NAT 테이블을 보고 192.168.0.11의 원래 포트로 되돌린다.
- 근거: 컴퓨터네트워크 [3-7](computer-network/final-exam/3-nat-dhcp-fragmentation.md#문제-7-nat-오버로딩-pat), 융합프로젝트 [2-5](convergence-project/final-exam/2-socket-basics.md#문제-5-tcp-서버-소켓)

</details>

### 연결 문제 4. 큰 UDP 데이터그램

> 자바 프로그램이 `DatagramPacket`에 2,000바이트를 담아 `send()`했다. 경로의 MTU는 1,500바이트이고 IP 헤더는 20바이트이다.
> ① UDP 세그먼트의 크기는? ② IP 조각 각각의 Total Length, Offset, MF는?
> ③ 수신 프로그램의 `receive()`는 몇 번 호출되어야 이 데이터를 모두 받는가?

<details><summary><b>정답 보기</b></summary>

① **2,008바이트** (UDP 헤더 8 + 데이터 2,000)
②

| 조각 | 데이터 | Total Length | Offset | MF |
|:-:|:-:|:-:|:-:|:-:|
| 1 | 1,480 | 1,500 | 0 | 1 |
| 2 | 528 | 548 | 185 | 0 |

③ **한 번**. 버퍼가 2,000바이트 이상이면 `receive()` 한 번으로 2,000바이트를 모두 받는다.

</details>

<details><summary><b>풀이 보기</b></summary>

- IP가 나르는 데이터는 UDP 세그먼트 전체(2,008바이트)이다. 조각당 데이터 = 1,500 − 20 = 1,480(8의 배수)
- 2,008 − 1,480 = 528, Total Length = 528 + 20 = 548, Offset = 1,480 ÷ 8 = 185
- 단편화는 IP 계층에서 일어나고 **목적지 호스트에서 재조립**된다. UDP와 응용은 조각을 보지 못하므로 데이터그램 경계(send 한 번 = receive 한 번)가 유지된다. 단, 조각 하나라도 잃으면 데이터그램 전체가 버려진다.
- 수신 버퍼(`DatagramPacket`의 배열)가 2,000바이트보다 작으면 남는 부분은 **잘린다**.
- 근거: 컴퓨터네트워크 [3-1](computer-network/final-exam/3-nat-dhcp-fragmentation.md#문제-1-ip-단편화-수업-예제), 융합프로젝트 [3-1](convergence-project/final-exam/3-boundary-options-thread.md#문제-1-tcp-데이터-경계)

</details>

### 연결 문제 5. O / X

> 1. 서버의 `accept()`가 호출되어야 3-way 핸드셰이크가 시작된다.
> 2. 상대가 보낸 FIN을 받으면 내 `read()`는 −1을 반환한다.
> 3. SO_TIMEOUT은 TCP 재전송 타이머(RTO)의 값을 바꾸는 옵션이다.
> 4. SO_KEEPALIVE를 켜면 TCP의 연결 유지 타이머가 동작한다.
> 5. RIP 라우터 프로그램을 자바로 만든다면 `DatagramSocket`을 쓴다.
> 6. BGP 라우터 프로그램을 자바로 만든다면 `ServerSocket(179)`로 연결을 받는다.
> 7. TCP는 응용이 `write()`한 단위를 그대로 한 세그먼트로 보낸다.

<details><summary><b>정답 보기</b></summary>

| 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| X | O | X | O | O | O | X |

</details>

<details><summary><b>풀이 보기</b></summary>

| # | 답 | 근거 |
|:-:|:-:|---|
| 1 | X | 핸드셰이크는 운영체제가 `bind()`(listen) 이후 바로 처리한다. `accept()`는 끝난 연결을 accept 큐에서 꺼낸다. |
| 2 | O | FIN = 정상 종료 = EOF. RST이면 `SocketException`이다. |
| 3 | X | SO_TIMEOUT은 응용의 `read()` · `accept()`가 기다리는 한도이다. 넘으면 `SocketTimeoutException` |
| 4 | O | 7200초 무통신 → probe 75초 간격 9번 |
| 5 | O | RIP는 UDP 520을 쓴다. |
| 6 | O | BGP는 TCP 179를 쓴다. 연결을 받는 쪽은 179에서 대기한다. |
| 7 | X | 바이트 스트림이므로 모으거나(Nagle) MSS로 나눌 수 있다. 그래서 데이터 경계 문제가 생긴다. |

</details>

---

[🏠 컴퓨터 시스템](README.md) · [컴퓨터네트워크 기말 대비](computer-network/final-exam/README.md) · [융합프로젝트 기말 대비](convergence-project/final-exam/README.md)
