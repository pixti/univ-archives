# 컴퓨터네트워크 (GA1010)

[🏠 컴퓨터 시스템](../README.md)

2026학년도 2학기 컴퓨터네트워크 정리본이다. 교재 슬라이드와 추가 강의 자료, 수업 필기를 합쳐 정리했다.

## 📌 기말고사 대비: [여기서 시작](final-exam/README.md)

> ⏱ **시험 직전이면 [컴퓨터네트워크 · 융합프로젝트 한 파일 요약](../final-exam-cram.md)부터 본다.** 두 과목의 핵심 규칙, 계산 예시, RIP + BGP 예제, OX 함정을 한 파일에 모았다.

9\~15주차 기말 범위(Chapter 3.5\~)의 출제 예고 유형, 계산 문제, 라우팅 테이블 종합 문제, 실전 모의고사를 모았다.

- [기말고사 대비 목록 및 한 장 요약](final-exam/README.md) (1. TCP → 2. IP 주소 → 3. NAT·DHCP·단편화 → 4. 라우팅 → 5. 링크 계층 → 6. 물리 계층 → 7. 실전 모의고사)
- [컴퓨터네트워크 ↔ 융합프로젝트 연결 학습 지도](../final-exam-bridge.md) (TCP · UDP · 포트 이론과 자바 소켓 구현 비교)

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ⚠ **주의** / ★ | 시험 관련 안내, 헷갈리기 쉬운 부분, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 주차별 정리

| 주차 | 주제 | 노트 | 시험 범위 |
|---|---|---|---|
| 1 | [인터넷 개요 (Chapter 1)](week01-internet-overview/README.md) | 인터넷과 프로토콜, 네트워크 엣지, 네트워크 코어(패킷·서킷 스위칭), 지연·손실·처리율, 프로토콜 계층과 캡슐화 | 중간 |
| 2 | [네트워크 모델](week02-network-models/README.md) | 계층화, OSI 7계층, TCP/IP 모델과 계층별 장치, LAN·MAN·WAN | 중간 |
| 3\~4 | [응용 계층 (Chapter 2)](week03-application-layer/README.md) | 클라이언트-서버와 P2P, 포트 번호, TCP·UDP, 전자 메일(SMTP, MIME, Base64, POP3, IMAP), DNS | 중간 |
| 5 | [데이터 흐름](week05-data-flow/README.md) | 상위 계층 식별 정보, IP와 MAC 주소, 신뢰성, 계층별 헤더와 구간별 주소 변화 | 중간 |
| 6\~7 | [전송 계층 (Chapter 3.1\~3.4)](week06-transport-layer/README.md) | 다중화·역다중화, UDP와 체크섬, rdt 1.0\~3.0, Go-Back-N, Selective Repeat | 중간 |
| 9 | [TCP와 혼잡 제어 (Chapter 3.5\~3.7)](week09-tcp-control/README.md) | TCP 세그먼트, 순서 번호·ACK, RTT·RTO, 빠른 재전송, 흐름 제어, 연결 관리, 혼잡 제어(Tahoe·Reno) | 기말 |
| 10 | [IP 주소](week10-ip-addressing/README.md) | Network ID·Host ID, 클래스, 특수 주소, 서브넷팅, VLSM, 게이트웨이, 수퍼넷팅 | 기말 |
| 11 | [NAT, DHCP, IP 프로토콜 (Chapter 4)](week11-ip-protocol/README.md) | NAT 유형과 PAT, DHCP 메시지와 Relay Agent, IPv4 헤더, MTU·MSS, 단편화, IPv6, 터널링 | 기말 |
| 12 | [라우팅 프로토콜 기본 개념](week12-routing-basics/README.md) | 라우팅 테이블, 정적·디폴트·동적 라우팅, IGP·EGP와 AS, 관리 거리, 메트릭 | 기말 |
| 13 | [동적 라우팅 프로토콜](week13-dynamic-routing/README.md) | RIP, OSPF(Dijkstra, Area), BGP(AS-PATH, NEXT-HOP, 경로 선택) | 기말 |
| 14 | [링크 계층 (Chapter 6)](week14-link-layer/README.md) | 패리티 · CRC, 다중 접속(TDMA · FDMA, ALOHA, CSMA/CD, 폴링 · 토큰), MAC 주소와 ARP, 이더넷 프레임, 스위치 자가 학습, 무선 CSMA/CA와 802.11 주소, VLAN, L4 · L7 스위치 | 기말 |
| 15 | [물리 계층 (전송 매체, 신호 인코딩)](week15-physical-layer/README.md) | 꼬임선 · 동축 · 광섬유, 주파수 특징(에너지, 방향성, 감쇄, 회절), 대역폭, DC Component와 자기 동기화, 맨체스터, ASK · FSK · PSK · QAM과 멀티레벨, PCM(표본화 · 양자화 · 부호화), AM · FM · PM | 기말 |

- 8주차는 중간고사이다. 중간고사 범위는 Chapter 3의 3.4까지, 기말고사 범위는 3.5부터이다.

## 한눈에 보기

```mermaid
flowchart TD
    A["인터넷 개요 · 네트워크 모델<br/>(1 ~ 2주차)"] --> B["응용 계층 · 데이터 흐름<br/>(3 ~ 5주차)"]
    B --> C["전송 계층: UDP · rdt · GBN/SR<br/>(6 ~ 7주차, 중간 범위)"]
    C --> D["TCP 신뢰 전송 · 흐름/혼잡 제어<br/>(9주차, 기말 시작)"]
    D --> E["IP 주소 · 서브넷팅 · NAT · DHCP · IPv6<br/>(10 ~ 11주차)"]
    E --> F["라우팅: 정적 · RIP · OSPF · BGP<br/>(12 ~ 13주차)"]
    F --> G["링크 계층 · 물리 계층<br/>(14 ~ 15주차)"]
```

## 📁 구조

```
computer-network/
├── README.md                   과목 가이드 (이 문서)
├── final-exam/                 기말고사 대비 (단원별 문제 · 풀이 · 모의고사)
├── week01-internet-overview/
│   ├── README.md               주차 가이드 (노트 목록, 핵심 정리)
│   ├── 1-1-....md              노트 (절·차시 단위)
│   └── images/                 직접 그린 그림 (SVG)
└── ...
```

- 그림은 SVG 파일과 Mermaid 다이어그램으로 그렸다. Mermaid는 GitHub에서 바로 렌더링된다.
- 원본 강의 자료(PDF)는 `.gitignore`로 제외했다.

---

[🏠 컴퓨터 시스템](../README.md)
