# Week 02: 네트워크 모델

[🏠 컴퓨터네트워크](../README.md) · **2주차 학습 가이드** · 📑 [2-1](2-1-communication-and-layering.md) · [2-2](2-2-osi-7-layer-model.md) · [2-3](2-3-tcp-ip-model-and-devices.md) · [2-4](2-4-network-classification-and-protocols.md)

[◀ 1-5. 프로토콜 계층과 캡슐화](../week01-internet-overview/1-5-protocol-layers.md) · 다음: [2-1. 통신과 계층화 ▶](2-1-communication-and-layering.md)

컴퓨터네트워크(GA1010) 2주차 정리이다. 통신과 프로토콜의 개념, OSI 7계층 모델, TCP/IP 모델, 네트워크 분류를 다룬다.

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ⚠ **주의** | 시험 관련 안내, 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 2-1 | [통신과 계층화](2-1-communication-and-layering.md) | 통신·프로토콜, 운송 비유, 계층화의 이유(역할 분담 + 표준 인터페이스) |
| 2-2 | [OSI 7계층 모델](2-2-osi-7-layer-model.md) | 계층별 기능, 세션과 전송의 관리 단위, 택배 비유, 도로 표지판·신호등·바퀴, 다중화·역다중화와 소켓 |
| 2-3 | [TCP/IP 모델과 계층별 장치](2-3-tcp-ip-model-and-devices.md) | OSI와 TCP/IP의 대응, 계층별 구현 위치, 라우터·스위치·허브, 장치별 경로 결정 능력 |
| 2-4 | [네트워크 분류와 프로토콜](2-4-network-classification-and-protocols.md) | LAN·MAN·WAN, 인터넷, 계층별 프로토콜, LAN·WAN 프로토콜과 IEEE 802 |

## 핵심 정리

- **OSI 7계층**: 물리(1), 데이터 링크(2), 네트워크(3), 전송(4), 세션(5), 표현(6), 응용(7). ISO가 만든 참조 모델이다.
- 위 계층(응용 \~ 전송)은 사용자 관점이고, 아래 계층(네트워크 \~ 물리)은 택배 업체 관점이다. 송신은 위에서 아래로, 수신은 아래에서 위로 처리한다.
- 세션 계층은 체크포인트로 큰 흐름을 관리하고, 전송 계층은 낱개 단위로 오류·흐름을 관리한다.
- 네트워크 계층은 도로 표지판(방향 결정), 데이터 링크 계층은 신호등(전송 순서·시간 결정), 물리 계층은 바퀴(실제 이동)이다.
- **TCP/IP 4계층**: 응용(= 응용 + 표현 + 세션), 전송, 인터넷, 네트워크 접속(= 데이터 링크 + 물리).
- **계층별 장치**: 라우터는 3계층, 스위치는 2계층, 리피터·허브는 1계층이며, PC·서버는 7계층을 모두 가진다.
- **LAN < MAN < WAN** 순으로 넓다. 요즘은 MAN을 거의 쓰지 않는다.

---

[🏠 컴퓨터네트워크](../README.md) · **2주차 학습 가이드** · 📑 [2-1](2-1-communication-and-layering.md) · [2-2](2-2-osi-7-layer-model.md) · [2-3](2-3-tcp-ip-model-and-devices.md) · [2-4](2-4-network-classification-and-protocols.md)

[◀ 1-5. 프로토콜 계층과 캡슐화](../week01-internet-overview/1-5-protocol-layers.md) · 다음: [2-1. 통신과 계층화 ▶](2-1-communication-and-layering.md)
