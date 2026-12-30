# Week 09: TCP와 혼잡 제어 (Chapter 3.5\~3.7)

[🏠 컴퓨터네트워크](../README.md) · **9주차 학습 가이드** · 📑 [9-1](9-1-tcp-overview-and-segment.md) · [9-2](9-2-tcp-reliable-transfer.md) · [9-3](9-3-tcp-flow-control-and-connection.md) · [9-4](9-4-congestion-control.md)

[◀ 6-4. Go-Back-N과 Selective Repeat (3.4)](../week06-transport-layer/6-4-go-back-n-and-selective-repeat.md) · 다음: [9-1. TCP 개요와 세그먼트 구조 (3.5) ▶](9-1-tcp-overview-and-segment.md)

컴퓨터네트워크(GA1010) 9주차 정리이다. 교재 Chapter 3(Transport Layer)의 3.5\~3.7을 다룬다. 3.1\~3.4는 [6\~7주차](../week06-transport-layer/README.md)에 있다.

> ⚠ **시험:** 3.5부터 기말고사 범위이다.

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ★ | 시험 관련 안내, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 3.5 | [TCP 개요와 세그먼트 구조](9-1-tcp-overview-and-segment.md) | TCP = GBN + SR, 흐름·혼잡 제어 미리 보기, 바이트 스트림과 메시지 경계, 전이중, 세그먼트 필드와 플래그, 바이트 단위 순서 번호, ACK = Seq + 데이터 길이 |
| 3.5 | [TCP 신뢰성 있는 전송](9-2-tcp-reliable-transfer.md) | RTT 측정과 Karn 알고리즘, EWMA, DevRTT, RTO 계산 예, 송신자 이벤트, 재전송 시나리오, 지연 ACK, 빠른 재전송 |
| 3.5 | [TCP 흐름 제어와 연결 관리](9-3-tcp-flow-control-and-connection.md) | 송수신 버퍼, rwnd, 슬라이딩 윈도우 예, TCP 타이머 4종, 3-way 핸드셰이크, 연결 종료와 TIME_WAIT, RST, netstat |
| 3.6\~3.7 | [혼잡 제어](9-4-congestion-control.md) | 혼잡의 원인과 비용, 손실 이벤트, AIMD, 슬로 스타트, 혼잡 회피, ssthresh, Tahoe·Reno, 처리율, 공정성, ECN |

## 핵심 정리

![TCP 혼잡 제어(Tahoe vs Reno) & 핵심 공식 한 장 치트시트](images/tcp-cheat-sheet.svg)

- TCP는 누적 ACK(GBN)와 수신 버퍼(SR)를 결합한, 점대점·전이중·연결 지향·바이트 스트림 프로토콜이다. 메시지 경계가 없으므로 응용이 메시지를 구분해야 한다.
- 순서 번호는 세그먼트 데이터의 **첫 바이트 번호**(초기값은 난수)이고, ACK 번호는 **다음에 받고 싶은 바이트 번호**(= Seq + 데이터 길이)이다. SYN · SYN+ACK · FIN은 데이터가 없어도 **1 소비**, 데이터 없는 ACK는 소비하지 않는다.
- RTO = RTT<sub>S</sub> + 4 × RTT<sub>D</sub> (측정 전 초기값 6.00). 첫 측정은 RTT<sub>S</sub> = RTT<sub>M</sub>, RTT<sub>D</sub> = RTT<sub>M</sub> / 2. 이후 RTT<sub>S</sub>는 7/8 : 1/8, RTT<sub>D</sub>는 3/4 : 1/4로 갱신하며, 재전송한 세그먼트로는 RTT를 측정하지 않는다.
- TCP 재전송은 **타임아웃**과 **3중복 ACK**(빠른 재전송) 때 일어난다. 재전송 타이머는 하나이다.
- 흐름 제어는 수신 버퍼의 여유 공간(rwnd)으로, 혼잡 제어는 손실 추측(cwnd)으로 한다. 송신 윈도우 = **min(rwnd, cwnd)**.
- 연결 설정은 SYN → SYN+ACK → ACK의 3-way 핸드셰이크이다(⚠ 시험: 기본 개념 수준). 종료는 FIN/ACK를 양방향으로 주고받으며(4단계, 경우에 따라 3단계), 먼저 close한 쪽은 TIME_WAIT(2 × MSL) 동안 기다린다.
- 슬로 스타트는 cwnd를 2배씩(ssthresh에 닿으면 거기서 멈춤), 혼잡 회피는 1씩 늘린다. 손실 시 ssthresh = cwnd/2. 타임아웃이면 cwnd = 1(Tahoe·Reno 공통), 3중복 ACK이면 Tahoe는 cwnd = 1, Reno는 cwnd = ssthresh.

### ⚡ 빠른 계산 요약

- **RTO 증분형**: 가중 평균을 "기존 값에 차이의 일부를 더한다"로 바꾸면 곱셈이 줄어든다.
  - RTT<sub>S</sub> = 기존 + (RTT<sub>M</sub> − 기존) ÷ 8
  - RTT<sub>D</sub> = 기존 + (|새 RTT<sub>S</sub> − RTT<sub>M</sub>| − 기존) ÷ 4
  - ⚠ **RTT<sub>D</sub>는 반드시 새로 구한 RTT<sub>S</sub>로** 계산한다. 기존 RTT<sub>S</sub>를 쓰는 것이 가장 흔한 실수이다.
- **흐름 제어 윈도우**: `[ACK 번호, ACK 번호 + rwnd − 1]`. 끝 번호에서 1을 빼는 것을 잊지 않는다.
  - 예: 수신 버퍼 4000, 1\~2000번 바이트를 받았고 응용이 그중 1000바이트를 읽음 → rwnd = 4000 − (2000 − 1000) = **3000**, ACK = **2001** → `[2001, 5000]`
- **cwnd 추적표**: 손실이 난 라운드의 cwnd를 반으로 나눈 값(ssthresh)만 정확히 구하면 나머지는 규칙대로 채운다. Reno의 3중복 ACK는 "반에서 +1씩", 나머지 손실은 "1부터 2배씩, ssthresh에서 멈춤"이다.

## TCP 원리와 소켓 프로그래밍 대조

전송 계층(TCP · UDP)의 내부 동작은 자바 소켓 API(융합프로젝트)에서 다음과 같이 드러난다.

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 자바 소켓 구현 (융합프로젝트) | 연결 포인트 |
|---|---|---|---|
| ★ 바이트 스트림 | 순서 번호는 **바이트**마다 붙는다 ([9-1](9-1-tcp-overview-and-segment.md#바이트-스트림과-메시지-경계)) | **데이터 경계**가 없다 → 길이 헤더 · TLV ([10-1](../../convergence-project/week10-socket-options/10-1-data-boundary.md)) | TCP가 메시지가 아니라 바이트를 세기 때문에 응용이 경계를 만들어야 한다. |
| ★ 3-way 핸드셰이크 | SYN → SYN+ACK → ACK, SYN은 순서 번호 1 소비 ([9-3](9-3-tcp-flow-control-and-connection.md#tcp-3-way-핸드셰이크)) | `new Socket()`/`connect()`가 시작, **운영체제**가 수행, 진행 중 = SYN 큐, 완료 = accept 큐, `accept()`는 꺼내기만 ([9-1](../../convergence-project/week09-tcp-server-udp/9-1-tcp-server.md)) | `accept()`가 핸드셰이크를 하는 것이 아니다. 끝난 연결을 큐에서 꺼낼 뿐이다. |
| ★ 연결 구분 | TCP 역다중화 = 출발지 · 목적지 IP와 포트 4개 ([6-1](../week06-transport-layer/6-1-transport-services-and-multiplexing.md#연결-지향형-역다중화-tcp)) | 대기 소켓 1 + 통신 소켓 n, 통신 소켓은 서버 포트가 모두 같다 ([9-1](../../convergence-project/week09-tcp-server-udp/9-1-tcp-server.md)) | 서버 포트가 같아도 상대 IP · 포트가 다르면 다른 소켓이다. |
| 포트 번호 | 16비트, 잘 알려진 포트(HTTP 80, DNS 53 …) ([6-1](../week06-transport-layer/6-1-transport-services-and-multiplexing.md#포트-번호의-할당)) | 0\~1023 · 1024\~49151 · 49152\~65535 ([6-4](../../convergence-project/week06-socket-overview/6-4-socket-basics.md)) | 클라이언트 포트는 OS가 동적 범위에서 고른다. |
| 흐름 제어 | rwnd = 버퍼 − (받음 − 읽음), rwnd 0이면 송신 중지 ([9-3](9-3-tcp-flow-control-and-connection.md#1-흐름-제어-flow-control)) | `write()` = 송신 버퍼로 복사, `read()` = 수신 버퍼에서 복사 ([7-3](../../convergence-project/week07-tcp-client/7-3-stream-io-and-echo-client.md)) | 수신 응용이 `read()`를 안 하면 rwnd가 0이 되고, 송신 버퍼가 차서 상대의 `write()`가 **블로킹**된다. |
| 버퍼 크기 · Nagle | 수신 버퍼가 rwnd 상한, 지연 ACK · 세그먼트 모으기 ([9-2](9-2-tcp-reliable-transfer.md)) | SO_RCVBUF · SO_SNDBUF(연결 전 설정), **TCP_NODELAY** = Nagle 끔 ([10-4](../../convergence-project/week10-socket-options/10-4-socket-options.md)) | 버퍼 크기는 핸드셰이크 때 알리므로 `connect()` · `bind()` 전에 정한다. |
| 바이트 순서 | 네트워크 바이트 순서 = 빅 엔디안 | `DataOutputStream`은 빅 엔디안, C는 `htons` ([6-4](../../convergence-project/week06-socket-overview/6-4-socket-basics.md)) | 헤더의 포트 · 길이 필드를 읽는 방식과 같다. |
| ★ FIN과 half close | FIN도 순서 번호 1 소비, FIN_WAIT · CLOSE_WAIT ([9-3](9-3-tcp-flow-control-and-connection.md#연결-종료)) | `shutdownOutput()` = FIN 전송, 상대 `read()` = **−1** ([10-2](../../convergence-project/week10-socket-options/10-2-socket-close-and-half-close.md)) | −1(EOF)은 "FIN을 받았다"는 뜻이다. |
| ★ RST | 비정상 종료 · 모르는 연결에 대한 리셋 ([9-3](9-3-tcp-flow-control-and-connection.md#연결-리셋-rst)) | RST 수신 → **`SocketException`**, `SO_LINGER(true, 0)` → RST 전송 ([10-4](../../convergence-project/week10-socket-options/10-4-socket-options.md)) | FIN = 정상(−1), RST = 비정상(예외)으로 구분한다. |
| ★ TIME_WAIT | 먼저 닫은 쪽이 2 × MSL 대기 ([9-3](9-3-tcp-flow-control-and-connection.md#time_wait과-자원-반납)) | 서버 재시작 시 `Address already in use` → **SO_REUSEADDR** ([10-4](../../convergence-project/week10-socket-options/10-4-socket-options.md)) | 서버가 먼저 `close()`하면 서버 포트가 TIME_WAIT에 남는다. |
| Keep-alive | 연결 유지 타이머: 7200초 무통신 → probe 75초 간격 9번 ([9-3](9-3-tcp-flow-control-and-connection.md#2-tcp-타이머의-종류)) | **SO_KEEPALIVE** ([10-4](../../convergence-project/week10-socket-options/10-4-socket-options.md)) | 같은 타이머를 켜는 옵션이다. |
| ⚠ 타이머 이름 | **RTO** = TCP 내부 재전송 타이머 ([9-2](9-2-tcp-reliable-transfer.md)) | **SO_TIMEOUT** = 응용의 `read()` · `accept()` 대기 한도 ([10-4](../../convergence-project/week10-socket-options/10-4-socket-options.md)) | 이름이 비슷하지만 **서로 다르다**. SO_TIMEOUT 초과 시 `SocketTimeoutException`. |

---

[🏠 컴퓨터네트워크](../README.md) · **9주차 학습 가이드** · 📑 [9-1](9-1-tcp-overview-and-segment.md) · [9-2](9-2-tcp-reliable-transfer.md) · [9-3](9-3-tcp-flow-control-and-connection.md) · [9-4](9-4-congestion-control.md)

[◀ 6-4. Go-Back-N과 Selective Repeat (3.4)](../week06-transport-layer/6-4-go-back-n-and-selective-repeat.md) · 다음: [9-1. TCP 개요와 세그먼트 구조 (3.5) ▶](9-1-tcp-overview-and-segment.md)
