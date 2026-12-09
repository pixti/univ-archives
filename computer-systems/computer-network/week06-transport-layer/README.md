# Week 06\~07: 전송 계층 (Chapter 3.1\~3.4)

[🏠 컴퓨터네트워크](../README.md) · **6주차 학습 가이드** · 📑 [6-1](6-1-transport-services-and-multiplexing.md) · [6-2](6-2-udp-and-checksum.md) · [6-3](6-3-reliable-data-transfer.md) · [6-4](6-4-go-back-n-and-selective-repeat.md)

[◀ 5-2. 신뢰성과 데이터 흐름](../week05-data-flow/5-2-reliability-and-data-flow.md) · 다음: [6-1. 전송 계층 서비스와 다중화·역다중화 (3.1\~3.2) ▶](6-1-transport-services-and-multiplexing.md)

컴퓨터네트워크(GA1010) 6\~7주차 정리이다. 교재 Chapter 3(Transport Layer)의 3.1\~3.4를 다룬다. TCP(3.5\~3.7)는 [9주차](../week09-tcp-control/README.md)에서 이어진다.

> ⚠ **시험:** 3.4까지가 중간고사 범위이다.

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ⚠ **중요** | 시험 관련 안내, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 3.1\~3.2 | [전송 계층 서비스와 다중화·역다중화](6-1-transport-services-and-multiplexing.md) | 논리적 통신, 전송 계층과 네트워크 계층, TCP·UDP, 포트 할당, UDP는 목적지 포트로·TCP는 4-튜플로 역다중화 |
| 3.3 | [UDP와 체크섬](6-2-udp-and-checksum.md) | UDP의 특징, 8바이트 헤더, 패리티 비트, 1의 보수 합, IP 체크섬과 UDP/TCP 체크섬(의사 헤더) 계산 예 |
| 3.4 | [신뢰성 있는 데이터 전송의 원리](6-3-reliable-data-transfer.md) | 신뢰성의 조건, rdt 1.0\~3.0, 조기 타임아웃, 이용률, 파이프라이닝 |
| 3.4 | [Go-Back-N과 Selective Repeat](6-4-go-back-n-and-selective-repeat.md) | 누적·개별 ACK, 수신 버퍼, 타이머 개수, 매개변수, 단계별 변수 변화, 순서 번호 공간 ≥ SN + RN |

## 핵심 정리

- 전송 계층은 **프로세스 사이**의, 네트워크 계층은 **호스트 사이**의 논리적 통신을 제공한다.
- UDP는 **목적지 포트 번호**만으로, TCP는 **4-튜플**(출발지 IP·포트, 목적지 IP·포트)로 역다중화한다. UDP 소켓은 1:N, TCP 소켓은 1:1이다.
- UDP 헤더는 8바이트 고정(포트 2개, 길이, 체크섬)이다. 체크섬은 16비트씩 1의 보수로 더하고 캐리를 다시 더한 뒤 뒤집는다. UDP/TCP 체크섬은 의사 헤더를 포함한다.
- rdt: 비트 오류 → 체크섬·피드백·재전송, 피드백 오류 → 순서 번호, NAK 대신 중복 ACK, 손실 → 타이머.
- Stop-and-wait은 이용률이 매우 낮으므로 파이프라이닝(GBN, SR)을 쓴다.
- **GBN**: 누적 ACK, 수신 버퍼 없음, 타이머 1개, 타임아웃 시 미확인 패킷 전부 재전송.
- **SR**: 개별 ACK, 수신 버퍼 있음, 타이머 N개, 타임아웃 시 그 패킷만 재전송. 순서 번호 공간 ≥ 송신 윈도우 + 수신 윈도우.

---

[🏠 컴퓨터네트워크](../README.md) · **6주차 학습 가이드** · 📑 [6-1](6-1-transport-services-and-multiplexing.md) · [6-2](6-2-udp-and-checksum.md) · [6-3](6-3-reliable-data-transfer.md) · [6-4](6-4-go-back-n-and-selective-repeat.md)

[◀ 5-2. 신뢰성과 데이터 흐름](../week05-data-flow/5-2-reliability-and-data-flow.md) · 다음: [6-1. 전송 계층 서비스와 다중화·역다중화 (3.1\~3.2) ▶](6-1-transport-services-and-multiplexing.md)
