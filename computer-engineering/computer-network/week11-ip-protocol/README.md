# Week 11: NAT, DHCP, IP 프로토콜

[🏠 컴퓨터네트워크](../README.md) · **11주차 학습 가이드** · 📑 [11-1](11-1-nat.md) · [11-2](11-2-dhcp.md) · [11-3](11-3-ip-datagram-and-ipv6.md)

[◀ 10-4. 수퍼넷팅 (Supernetting)](../week10-ip-addressing/10-4-supernetting.md) · 다음: [11-1. NAT (Network Address Translation) ▶](11-1-nat.md)

컴퓨터네트워크(GA1010) 11주차 정리이다. 11-1강은 IPv4 주소 부족에 대한 대책인 NAT와 DHCP를, 11-2강은 교재 Chapter 4(Network Layer: Data Plane)의 IP 데이터그램, 단편화, IPv6을 다룬다.

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ⚠ **주의** | 시험 관련 안내, 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 11-1 | [NAT](11-1-nat.md) | IPv4 고갈과 대책, 공인·사설 주소, NAT 동작과 장단점, Inside/Outside Local/Global, 정적·동적 NAT, NAT 오버로딩(PAT), 서버 트래픽 분산 |
| 11-1 | [DHCP](11-2-dhcp.md) | DHCP 임대, Discover·Offer·Request·ACK, 메시지별 MAC·IP·포트(0.0.0.0, 255.255.255.255, FF:FF:…), Relay Agent, Proxy Agent |
| 11-2 | [IP 데이터그램과 IPv6](11-3-ip-datagram-and-ipv6.md) | IPv4 헤더 필드, TTL, MTU와 MSS, UDP 크기, 단편화 필드와 계산 예, IPv6 헤더와 변경점, 터널링 |

## 핵심 정리

![NAT(PAT) · DHCP · IPv4 단편화 한 장 치트시트](images/nat-dhcp-frag-sheet.svg)

> ⚠ **시험:** 이 수업에서는 **ICMP를 다루지 않는다**. ICMP 메시지 형식은 공부하지 않아도 된다.

- IPv4 고갈 대책: **NAT**(사설 IP ↔ 공인 IP 변환), **DHCP**(IP 자동 할당·회수), **IPv6**(128비트). 실제로는 DHCP가 사설 IP를 주고 NAT가 공인 IP로 바꾼다.
- NAT: 나갈 때 송신 IP를, 들어올 때 수신 IP를 바꾼다. 정적 NAT(1:1, 외부에서 먼저 접속하는 서버), 동적 NAT(풀에서 1:1), **NAT 오버로딩/PAT**(IP + 포트, 1:n, 현대의 기본 방식).
- DHCP: Discover → Offer → Request → ACK. UDP 67(서버)/68(클라이언트). IP가 없으므로 출발지 0.0.0.0, 서버를 모르므로 목적지 255.255.255.255와 FF:FF:FF:FF:FF:FF로 브로드캐스트한다. 다른 서브넷의 서버는 **Relay Agent**가 유니캐스트로 중계한다.
- IPv4 헤더는 20바이트 + 옵션(가변). TTL은 홉마다 1 감소하여 무한 루프를 막고, Protocol은 상위 계층(6 TCP, 17 UDP)을 식별한다.
- 이더넷 MTU 1500, MSS = 1500 − 40 = 1460, UDP 권장 페이로드 = 1500 − 28 = 1472. 단편화는 Identification(같은 원본, 유지), MF(뒤에 더 있으면 1, 마지막만 0), Offset(8바이트 단위 위치)으로 하고 재조립은 **최종 목적지에서만** 한다.
- IPv6: 40바이트 고정 헤더, 체크섬·단편화·브로드캐스트 없음. IPv4 구간은 IPv6 데이터그램에 IPv4 헤더를 덧붙이는 **터널링**으로 통과한다.

### ⚡ 단편화 빠른 계산

- 조각당 데이터 **d** = (MTU − IP 헤더 20)를 **8의 배수로 내림** (MTU 1500이면 **1480**).
- k번째 조각(0부터)의 Offset = **k × d ÷ 8** → MTU 1500이면 `0, 185, 370, 555, …`로 185씩 늘어난다.
- 원본 데이터 = Total Length − 20. **Total Length를 그대로 나누면 안 된다**(헤더 20바이트를 먼저 뺀다).
- 역산: 마지막 조각(MF = 0)의 `Offset × 8 + (Total Length − 20)` = 원본 데이터 길이.

---

[🏠 컴퓨터네트워크](../README.md) · **11주차 학습 가이드** · 📑 [11-1](11-1-nat.md) · [11-2](11-2-dhcp.md) · [11-3](11-3-ip-datagram-and-ipv6.md)

[◀ 10-4. 수퍼넷팅 (Supernetting)](../week10-ip-addressing/10-4-supernetting.md) · 다음: [11-1. NAT (Network Address Translation) ▶](11-1-nat.md)
