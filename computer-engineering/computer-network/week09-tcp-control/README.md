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

- TCP는 누적 ACK(GBN)와 수신 버퍼(SR)를 결합한, 점대점·전이중·연결 지향·바이트 스트림 프로토콜이다. 메시지 경계가 없으므로 응용이 메시지를 구분해야 한다.
- 순서 번호는 세그먼트 데이터의 **첫 바이트 번호**(초기값은 난수)이고, ACK 번호는 **다음에 받고 싶은 바이트 번호**(= Seq + 데이터 길이)이다.
- RTO = RTT<sub>S</sub> + 4 × RTT<sub>D</sub>. RTT<sub>S</sub>는 7/8 : 1/8, RTT<sub>D</sub>는 3/4 : 1/4로 갱신하며, 재전송한 세그먼트로는 RTT를 측정하지 않는다.
- TCP 재전송은 **타임아웃**과 **3중복 ACK**(빠른 재전송) 때 일어난다. 재전송 타이머는 하나이다.
- 흐름 제어는 수신 버퍼의 여유 공간(rwnd)으로, 혼잡 제어는 손실 추측(cwnd)으로 한다. 송신 윈도우 = min(rwnd, cwnd).
- 연결 설정은 SYN → SYN+ACK → ACK의 3-way 핸드셰이크이다. 종료는 FIN/ACK를 양방향으로 주고받으며(4단계, 경우에 따라 3단계), 먼저 close한 쪽은 TIME_WAIT(2 × MSL) 동안 기다린다.
- 슬로 스타트는 cwnd를 2배씩, 혼잡 회피는 1씩 늘린다. 손실 시 ssthresh = cwnd/2. 타임아웃이면 cwnd = 1(Tahoe·Reno 공통), 3중복 ACK이면 Tahoe는 cwnd = 1, Reno는 cwnd = ssthresh.

---

[🏠 컴퓨터네트워크](../README.md) · **9주차 학습 가이드** · 📑 [9-1](9-1-tcp-overview-and-segment.md) · [9-2](9-2-tcp-reliable-transfer.md) · [9-3](9-3-tcp-flow-control-and-connection.md) · [9-4](9-4-congestion-control.md)

[◀ 6-4. Go-Back-N과 Selective Repeat (3.4)](../week06-transport-layer/6-4-go-back-n-and-selective-repeat.md) · 다음: [9-1. TCP 개요와 세그먼트 구조 (3.5) ▶](9-1-tcp-overview-and-segment.md)
