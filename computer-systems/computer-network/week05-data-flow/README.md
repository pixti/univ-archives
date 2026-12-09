# Week 05: 데이터 흐름

[🏠 컴퓨터네트워크](../README.md) · **5주차 학습 가이드** · 📑 [5-1](5-1-layer-identifiers-and-addresses.md) · [5-2](5-2-reliability-and-data-flow.md)

[◀ 3-3. DNS (Domain Name System)](../week03-application-layer/3-3-dns.md) · 다음: [5-1. 상위 계층 식별 정보와 주소 ▶](5-1-layer-identifiers-and-addresses.md)

컴퓨터네트워크(GA1010) 5주차 정리이다. 계층별 상위 계층 식별 정보, IP 주소와 MAC 주소, 신뢰성, 송신에서 수신까지의 데이터 흐름을 다룬다.

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ⚠ **주의** | 시험 관련 안내, 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 5-1 | [상위 계층 식별 정보와 주소](5-1-layer-identifiers-and-addresses.md) | 계층별 프로토콜, EtherType·Protocol·포트 번호, IP 주소와 MAC 주소, 택배 바코드 비유 |
| 5-2 | [신뢰성과 데이터 흐름](5-2-reliability-and-data-flow.md) | 손실과 오류, 전송·링크 계층 재전송, 송신 측 헤더 추가, 구간마다 바뀌는 MAC과 유지되는 IP, LAN·WAN 연결 구간 |

## 핵심 정리

- 각 계층의 헤더에는 바로 위 계층을 알려 주는 **상위 계층 식별 필드**가 있다. 링크는 EtherType(0x0800 = IPv4, 0x0806 = ARP), 네트워크는 Protocol(6 = TCP, 17 = UDP, 1 = ICMP), 전송은 포트 번호(80 = HTTP, 25 = SMTP)이다. 물리와 응용 계층에는 없다.
- **IP 주소**는 3계층의 논리적 주소로 최종 목적지까지의 경로를 정한다. **MAC 주소**는 2계층의 물리적 주소로 한 구간(LAN) 안에서 다음 장치로 전달할 때 쓴다.
- 송신 시 IP 주소는 (최초) 송신자와 (최종) 수신자로, MAC 주소는 (현재) 송신자와 (다음) 수신자로 설정한다. 라우터를 지날 때마다 MAC 주소는 바뀌고 IP 주소는 바뀌지 않는다.
- 손실은 큐 오버플로우로, 오류는 신호 감쇠·잡음으로 생긴다. TCP는 순서 번호로 종단 간 신뢰성을, 링크 계층은 이웃 장치 간 신뢰성을 제공한다. 네트워크 계층은 신뢰성을 제공하지 않는다.
- ACK도 데이터이므로 헤더 추가·제거 과정을 똑같이 거친다.

---

[🏠 컴퓨터네트워크](../README.md) · **5주차 학습 가이드** · 📑 [5-1](5-1-layer-identifiers-and-addresses.md) · [5-2](5-2-reliability-and-data-flow.md)

[◀ 3-3. DNS (Domain Name System)](../week03-application-layer/3-3-dns.md) · 다음: [5-1. 상위 계층 식별 정보와 주소 ▶](5-1-layer-identifiers-and-addresses.md)
