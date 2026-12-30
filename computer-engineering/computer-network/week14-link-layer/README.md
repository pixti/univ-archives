# Week 14: 링크 계층 (Chapter 6)

[🏠 컴퓨터네트워크](../README.md) · **14주차 학습 가이드** · 📑 [14-1](14-1-link-layer-services-error-detection.md) · [14-2](14-2-multiple-access-protocols.md) · [14-3](14-3-mac-arp-ethernet-switch.md) · [14-4](14-4-wireless-mac-csma-ca.md) · [14-5](14-5-vlan-l4-l7-switch.md)

[◀ 13-3. BGP (Border Gateway Protocol)](../week13-dynamic-routing/13-3-bgp.md) · 다음: [14-1. 링크 계층 서비스와 오류 검출 (Chapter 6.1\~6.2) ▶](14-1-link-layer-services-error-detection.md)

컴퓨터네트워크(GA1010) 14주차(13\~14강, 14-2강) 정리이다. 교재 Chapter 6(The Link Layer and LANs)의 6.1\~6.4와 추가 강의 자료(무선 MAC 프로토콜), 그리고 스위치와 이어지는 VLAN · L4/L7 스위치를 다룬다. 이웃한 두 장치 사이에서 프레임을 주고받는 방법, 즉 오류 검출, 다중 접속, MAC 주소와 ARP, 이더넷과 스위치, 와이파이의 CSMA/CA를 정리했다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** / ★ | 헷갈리기 쉬운 부분, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 14-1 | [링크 계층 서비스와 오류 검출](14-1-link-layer-services-error-detection.md) | 노드 · 링크 · 프레임, LAN과 WAN, 링크 계층 서비스, 반이중 · 전이중, 단일 · 2차원 패리티, 체크섬 복습, CRC 계산 예제 3개, CRC-32 |
| 14-2 | [다중 접속 프로토콜](14-2-multiple-access-protocols.md) | 점대점 · 브로드캐스트 링크, 충돌과 오류, 다중화 vs 다중 접속, TDMA · FDMA, Slotted · Pure ALOHA 효율, CSMA, CSMA/CD와 이진 지수 백오프, 폴링 · 토큰 패싱 |
| 14-3 | [MAC 주소, ARP, 이더넷, 스위치](14-3-mac-arp-ethernet-switch.md) | 48비트 MAC 주소, ARP 테이블과 질의 · 응답, A → R → B 주소 변화, 이더넷 토폴로지와 프레임 구조, 비신뢰성, 스위치 자가 학습 · 필터링 · 포워딩, 다중 스위치 예제, 스위치 vs 라우터 |
| 14-4 | [무선 MAC 프로토콜 (CSMA/CA)](14-4-wireless-mac-csma-ca.md) | LLC와 MAC, 무선의 특징, 숨은 단말 문제, DCF · PCF, DIFS와 백오프 타이머, ACK 재전송, AP와 802.11 프레임의 주소 4개 |
| 14-5 | [VLAN과 L4 · L7 스위치](14-5-vlan-l4-l7-switch.md) | 5계층과 L2 · L3 · L4 · L7의 대응, VLAN 도입 목적, VLAN별 스위치 테이블, 802.1Q 태그, Access · Trunk 포트와 Native VLAN, Inter-VLAN 라우팅(Router-on-a-stick, L3 스위치 SVI), L4 부하 분산(NAT · DSR, 헬스 체크, SYN Flood 방어), L7 콘텐츠 분산 · 쿠키 세션 유지 · SSL 오프로드, L2 \~ L7 비교 |

## 핵심 정리

![링크 계층 · 무선 MAC · VLAN · L4/L7 한 장 치트시트](images/link-cheat-sheet.svg)

```mermaid
flowchart TD
    L["링크 계층<br/>이웃한 두 장치 사이의 프레임 전달"] --> E["오류 검출<br/>패리티, CRC"]
    L --> M["다중 접속 (MAC)"]
    L --> AD["주소: MAC, ARP"]
    L --> DV["장치: 스위치"]
    DV --> VL["VLAN<br/>논리적 LAN 분리"]
    DV --> L47["L3 · L4 · L7 스위치<br/>라우팅, 부하 분산"]
    M --> CP["채널 분할<br/>TDMA, FDMA"]
    M --> RA["랜덤 액세스"]
    M --> TT["차례 돌기<br/>폴링, 토큰"]
    RA --> AL["ALOHA<br/>Slotted ALOHA"]
    RA --> CD["CSMA/CD<br/>이더넷, ACK 없음"]
    RA --> CA["CSMA/CA<br/>Wi-Fi, ACK 있음"]
```

- **링크 계층의 역할**
  - 네트워크 계층이 정한 Next Hop까지 프레임을 실제로 전달한다.
  - IP 대신 MAC 주소를 쓰며, 둘을 이어 주는 것이 ARP이다.
  - 사용자가 있는 LAN은 1:N 연결이라 보낼 순서를 정하는 다중 접속 프로토콜이 필요하다.
- **오류 검출**
  - 2차원 패리티는 1비트 오류를 검출하고 정정한다.
  - CRC는 D 뒤에 0을 r개 붙여 G로 modulo 2 나눗셈을 한 나머지 R을 붙여 보낸다.
  - 수신자가 G로 나눈 나머지가 0이 아니면 오류이다. 이더넷은 CRC-32(G는 33비트)를 쓴다.
- **다중 접속**
  - Pure ALOHA는 바로 보내고 ACK로 확인한다. 효율 18%이다.
  - Slotted ALOHA는 슬롯 시작점에서만 보내 효율이 37%이지만 동기화가 필요하다.
  - CSMA는 듣고 보내지만, 보내는 동안에는 감지하지 않아 충돌 시 프레임 전체 시간이 낭비된다.
  - CSMA/CD는 보내면서 충돌을 감지해 중단하고, m번째 충돌 후 K × 512 비트 시간(K는 0 \~ 2^m − 1)만큼 기다린다. ACK가 없다.
- **MAC 주소와 ARP**
  - MAC 주소는 48비트(회사 24비트 + 일련번호 24비트)이고 브로드캐스트는 FF-FF-FF-FF-FF-FF이다.
  - ARP 질의는 브로드캐스트, 응답은 유니캐스트이며, 결과는 ARP 테이블에 TTL(보통 20분) 동안 저장된다.
  - 라우터를 지나도 IP 주소는 그대로이고, MAC 주소는 서브넷마다 바뀐다.
- **이더넷과 스위치**
  - 이더넷 프레임은 Preamble(8) + 목적지 · 출발지 MAC(6 + 6) + Type(2) + Data(46 \~ 1500) + CRC(4)이다.
  - 이더넷은 비연결형이고 신뢰성이 없다. CD는 충돌만 감지하고, 잡음 오류는 CRC로 버릴 뿐 알리지 않으므로 TCP가 복구한다.
  - 스위치는 투명한 2계층 장치이다. 송신자 MAC으로 위치를 학습하고, 목적지를 모르면 플러딩, 알면 그 포트로만 보낸다.
  - 스위치로 연결된 범위는 하나의 서브넷이고, 그 안에서 MAC 주소는 바뀌지 않는다.
- **무선 (CSMA/CA)**
  - 신호 감쇠와 숨은 단말 때문에 송신자가 충돌을 감지할 수 없어 CSMA/CD를 쓰지 못한다.
  - DIFS 동안 여러 번 감지하고, rand(0, 2^m − 1) × 슬롯 시간(m은 5부터)의 백오프 타이머가 0이 되면 보낸다.
  - 채널이 busy이면 타이머를 멈췄다가 남은 값으로 이어 간다. 충돌 감지 대신 ACK로 재전송한다.
  - 802.11 프레임의 Address 1은 수신자, Address 2는 송신자, Address 3은 라우터 MAC이다. AP가 802.11 ↔ 802.3 헤더를 바꿔치기하고, 라우터는 AP의 존재를 모른다.
- **VLAN**
  - 스위치 안에서 LAN을 논리적으로 나눈다. VLAN마다 브로드캐스트 도메인과 서브넷이 따로이다.
  - Access 포트는 단말과 한 VLAN을 잇고 태그 없는 프레임을 쓴다. Trunk 포트는 802.1Q 태그(VID 12비트)로 여러 VLAN을 한 링크로 나른다.
  - VLAN끼리는 L2로 통신할 수 없어 라우터 서브인터페이스(Router-on-a-stick)나 L3 스위치의 SVI를 거친다. IP는 그대로이고 MAC과 태그는 바뀐다.
- **L4 · L7 스위치**
  - L4 스위치는 IP와 포트를 보고 VIP로 들어온 요청을 여러 서버에 나눈다(라운드 로빈, 최소 연결, 헬스 체크, 세션 유지).
  - L7 스위치는 URL · 헤더 · 쿠키 같은 응용 데이터까지 보고 나누며, 보안과 캐싱도 한다. 대신 TCP 연결을 먼저 맺어야 해서 부담이 크다.

---

[🏠 컴퓨터네트워크](../README.md) · **14주차 학습 가이드** · 📑 [14-1](14-1-link-layer-services-error-detection.md) · [14-2](14-2-multiple-access-protocols.md) · [14-3](14-3-mac-arp-ethernet-switch.md) · [14-4](14-4-wireless-mac-csma-ca.md) · [14-5](14-5-vlan-l4-l7-switch.md)

[◀ 13-3. BGP (Border Gateway Protocol)](../week13-dynamic-routing/13-3-bgp.md) · 다음: [14-1. 링크 계층 서비스와 오류 검출 (Chapter 6.1\~6.2) ▶](14-1-link-layer-services-error-detection.md)
