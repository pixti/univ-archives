# 11-2. DHCP (Dynamic Host Configuration Protocol)

[🏠 11주차 학습 가이드](README.md) · [◀ 11-1. NAT](11-1-nat.md) · 다음: [11-3. IP 데이터그램과 IPv6 ▶](11-3-ip-datagram-and-ipv6.md)

---

## 1. DHCP

- IP 주소 배정을 자동으로 하고 IP 주소 관리를 편하게 해 준다.
- PC나 호스트가 고정 IP를 쓰는 대신, DHCP 서버에게서 동적으로 IP 주소 정보를 받아 온다(동적 IP 주소 할당).
- 서버는 IP 정보 풀(Pool)을 가지고 있다. 정보는 **IP 주소, 서브넷 마스크, 게이트웨이, DNS 서버**이다.
- DHCP는 **임대(Lease)** 서비스이므로 사용 기간을 정할 수 있다. 서버가 목록을 가지고 있다가 요청하면 클라이언트에게 빌려주고, 다 쓰면 돌려받는다.
- DHCP 서버 기능은 주로 전문 서버 장비가 수행한다. 시스코(Cisco) 라우터도 DHCP 기능을 지원한다.
- **UDP 포트 67(서버), 68(클라이언트)** 을 사용한다.

## 2. DHCP 절차

```mermaid
sequenceDiagram
    participant C as DHCP 클라이언트
    participant S as DHCP 서버
    C->>S: ① DHCP Discover (IP 주소 요청, 브로드캐스트)
    S-->>C: ② DHCP Offer (IP 주소 제안)
    C->>S: ③ DHCP Request (IP 주소 선택, 브로드캐스트)
    S-->>C: ④ DHCP ACK (IP 주소 확인)
```

| 단계 | 메시지 | 의미 |
|---|---|---|
| ① | **DHCP Discover** | "IP를 달라." DHCP 서버를 찾는다. |
| ② | **DHCP Offer** | "이 IP를 써라." 서버가 여러 개이면 여러 Offer가 올 수 있다. |
| ③ | **DHCP Request** | 클라이언트가 그중 하나를 선택한다. "나는 이것을 쓰겠다." |
| ④ | **DHCP ACK** | 선택받은 서버는 ACK를 보낸다. 선택받지 못한 서버는 ②에서 제안한 IP를 취소한다. |

## 3. DHCP 메시지

### DHCP Discover

- 단말이 DHCP 서버를 찾기 위한 메시지이다.
- 브로드캐스트 메시지이다(Destination MAC = FF:FF:FF:FF:FF:FF). LAN(같은 서브넷)에 브로드캐스팅하여 DHCP 서버를 찾는다.
  - 브로드캐스트는 같은 서브넷(브로드캐스트 도메인) 안의 모든 장치에 전달된다. 장치가 많아지면 이런 브로드캐스트가 부담이 되어, 스위치에서 LAN을 논리적으로 나누는 **VLAN**을 쓴다([14-5](../week14-link-layer/14-5-vlan-l4-l7-switch.md#1-vlan의-개념과-도입-목적)).
- 주요 파라미터: Client MAC(단말의 MAC 주소)

| | MAC | IP | Port |
|---|---|---|---|
| Client(출발지) | m1 | **0.0.0.0** | 68 |
| Server(목적지) | **FF:FF:FF:FF:FF:FF** | **255.255.255.255** | 67 |
| Payload | Client MAC: m1 | | |

헤더의 각 값을 어떻게 채우는지 보면 다음과 같다.

- **포트 번호**: 표준으로 이미 정해져 있다(클라이언트 68, 서버 67).
- **출발지 IP**: 클라이언트는 아직 IP가 없어서 달라고 하는 것이다. 그런데 이 요청도 통신이므로 내 IP가 필요하다. 그래서 나의 IP를 **0.0.0.0**으로 쓴다. 클래스에서 일반 PC가 쓰지 못하는 두 가지가 바로 이 0과 내부 테스트용 127이다.
- **목적지 IP**: 서버 주소를 알려 준 적이 없다. 그래서 **255.255.255.255**(브로드캐스트)로 "이 데이터를 다 퍼뜨려 달라"고 보낸다.
  - 받은 장치는 전송 계층으로 올려 UDP를 확인한다. 67번 포트가 열려 있으면 DHCP 서버가 동작하는 것이고, 없으면 서버가 아니므로 UDP에서 버린다.
- **출발지 MAC**: MAC 주소는 랜카드 제조사가 박아 둔 값이므로 운영체제가 알 수 있다(링크 계층에서 다룬다).
- **목적지 MAC**: 상대의 MAC 주소는 모른다. **FF:FF:FF:FF:FF:FF**로 보낸다. FF는 10진수로 255이므로 이것도 브로드캐스트 주소이다. "이것도 전파해 달라"는 뜻이다.

### DHCP Offer

- DHCP 서버가 자신의 존재와 단말에 할당할 IP 주소 정보를 담아 보낸다.
- 브로드캐스트(Destination MAC = FF:FF:FF:FF:FF:FF) 또는 유니캐스트로 보낸다. DHCP Discover 메시지의 Broadcast Flag가 1이면 브로드캐스트로, 0이면 유니캐스트로 보낸다.
- 송신자는 서버, 수신자는 클라이언트이다.

| 파라미터 | 의미 |
|---|---|
| Client MAC | 단말의 MAC 주소 |
| Your IP | 단말에 할당(임대)할 IP 주소 |
| Subnet Mask | 서브넷 마스크 |
| Router | 단말의 기본 게이트웨이(Default Gateway) IP 주소 |
| DNS | DNS 서버 IP 주소 |
| IP Lease Time | 단말이 IP 주소(Your IP)를 쓸 수 있는 시간 |
| DHCP Server Identifier | DHCP Offer를 보내는 DHCP 서버의 IP 주소. DHCP 서버가 2개 이상일 수 있으므로 각 서버가 자신의 IP를 넣는다. |

| | MAC | IP | Port |
|---|---|---|---|
| Server(출발지) | m2 | 1.1.1.254 | 67 |
| Client(목적지) | FF:FF:FF:FF:FF:FF | 255.255.255.255 | 68 |
| Payload | Client MAC: m1, Your IP: 1.1.1.10, Subnet Mask: 255.255.255.0, Router: 1.1.1.1, DNS: 10.1.1.1, IP Lease Time: 3,600s, DHCP Server Identifier: 1.1.1.254 | | |

### DHCP Request

- 단말은 DHCP 서버들 중 하나를 골라, 그 서버에게 단말이 쓸 네트워크 정보를 요청한다.
- **브로드캐스트**로 보낸다. 다른 DHCP 서버들에게 자신이 제안한 IP 주소 할당을 보류(취소)하도록 알리기 위해서이다.
- 주요 파라미터: Client MAC, Requested IP Address(단말이 쓸 IP 주소, 즉 DHCP Offer의 Your IP), DHCP Server Identifier(선택된 DHCP 서버의 IP 주소)

| | MAC | IP | Port |
|---|---|---|---|
| Client | m1 | 0.0.0.0 | 68 |
| Server | FF:FF:FF:FF:FF:FF | 255.255.255.255 | 67 |

### DHCP ACK

- DHCP 서버가 단말에게 네트워크 정보를 전달한다. DHCP Offer와 같은 파라미터를 담는다.
- 브로드캐스트 또는 유니캐스트로 보낸다. DHCP Request의 Broadcast Flag가 1이면 브로드캐스트, 0이면 유니캐스트이다.
- 이 메시지를 받으면 단말은 IP 주소(1.1.1.10)를 설정하고 인터넷에 접속할 수 있다.

---

## 4. DHCP Relay Agent

![DHCP 4단계(DORA) 헤더 주소 변화와 DHCP Relay Agent 중계 흐름](images/11-2-dhcp-dora-relay.svg)

- 255.255.255.255 브로드캐스트는 정의상 **자신이 속한 서브넷 안에서만** 전달된다.
- 따라서 DHCP 서버가 다른 서브넷에 있으면 IP 정보를 받을 수 없다. 즉 서버가 속한 서브넷에서만 IP를 할당할 수 있다.
- 학교만 해도 서브넷이 수십 개는 있을 텐데, 서브넷마다 DHCP 서버를 두어야 하는가? 이것이 단점이다.
- 해결책: **DHCP Relay Agent**. 클라이언트가 보낸 브로드캐스트 메시지를 받아, 다른 서브넷에 있는 DHCP 서버에게 **유니캐스트**로 중계한다.

```mermaid
sequenceDiagram
    participant C as DHCP 클라이언트
    participant R as DHCP Relay Agent<br/>(라우터)
    participant S as DHCP 서버<br/>(다른 서브넷)
    C->>R: DHCP Discover (브로드캐스트)
    R->>S: DHCP Discover (유니캐스트, SIP=Relay, DIP=Server)
    S-->>R: DHCP Offer (유니캐스트, SIP=Server, DIP=Relay)
    R-->>C: DHCP Offer (브로드캐스트)
    C->>R: DHCP Request (브로드캐스트)
    R->>S: DHCP Request (유니캐스트)
    S-->>R: DHCP ACK (유니캐스트)
    R-->>C: DHCP ACK (브로드캐스트)
```

1. [단말 → DHCP 서버] DHCP Discover: 단말이 브로드캐스트로 보내면 Relay Agent가 받아 유니캐스트로 바꿔 서버에 전달한다(SIP = Relay Agent, DIP = DHCP 서버).
2. [단말 ← DHCP 서버] DHCP Offer: 서버가 Relay Agent에 유니캐스트로 보내면(SIP = 서버, DIP = Relay Agent) Relay Agent가 브로드캐스트로 바꿔 단말에 전달한다.
3. [단말 → DHCP 서버] DHCP Request: 1과 같은 방식이다.
4. [단말 ← DHCP 서버] DHCP ACK: 2와 같은 방식이다.

- 관리자가 중간 라우터에 서버 IP를 미리 설정해 둔다. 라우터는 포트 번호(클라이언트 68, 서버 67)를 보고 DHCP 메시지임을 알아채 서버로 전달하고, 서버가 응답하면 다시 클라이언트 쪽으로 전달한다.
- 라우터는 관리자가 설정했으므로 서버의 IP를 안다. 서버도 Relay Agent가 보낸 메시지의 출발지로 라우터의 IP를 안다. 그래서 서로 유니캐스트(1:1)로 통신할 수 있다.
- 정리: **클라이언트와 라우터는 브로드캐스트**로, **서버와 라우터는 유니캐스트**로 통신한다.
- Relay Agent는 라우터일 수도 있고 다른 장치일 수도 있다.

## 5. DHCP Proxy Agent

**Proxy Server**: 클라이언트와 서버 사이에서 데이터를 중계하는 서버이다. 캐시를 써서 자원에 빠르게 접근하게 해 준다. Proxy는 대리, 대리인, 중계라는 뜻이다.

```mermaid
flowchart LR
    c1["클라이언트"] -->|"HTTP 요청"| p["Proxy 서버"]
    c2["클라이언트"] -->|"HTTP 요청"| p
    p -->|"캐시에 없을 때만 요청"| o["원 서버<br/>(origin server)"]
```

- 웹 프록시 서버의 예: 브라우저는 모든 HTTP 요청을 프록시 서버로 보낸다. 객체가 프록시에 있으면 프록시가 바로 돌려주고, 없으면 프록시가 원 서버에 요청해 받은 뒤 클라이언트에 돌려준다.

| 구분 | 역할 |
|---|---|
| **DHCP Relay Agent** | IP 주소 할당 절차에서만 중간에서 중계 기능을 한다. |
| **DHCP Proxy Agent** | IP 주소 할당, IP 주소 임대 기간 연장, IP 주소 반납 절차에서 DHCP 서버와 DHCP 클라이언트 기능을 대신 수행한다. |

---

## 연습문제

### 문제 1. DHCP 메시지의 주소

> 클라이언트(MAC m1)가 DHCP 서버(MAC m2, IP 1.1.1.254)에게서 IP 1.1.1.10을 받는다. Broadcast Flag는 1이다. 빈칸을 채워라.
>
> | 메시지 | 출발지 IP | 목적지 IP | 출발지 포트 | 목적지 포트 | 목적지 MAC |
> |---|:-:|:-:|:-:|:-:|:-:|
> | ① Discover | (가) | (나) | (다) | (라) | (마) |
> | ② Offer | 1.1.1.254 | (바) | 67 | 68 | FF:FF:FF:FF:FF:FF |
> | ③ Request | (사) | 255.255.255.255 | 68 | 67 | FF:FF:FF:FF:FF:FF |
> | ④ ACK | 1.1.1.254 | 255.255.255.255 | 67 | 68 | FF:FF:FF:FF:FF:FF |

<details><summary><b>정답 보기</b></summary>

| (가) | (나) | (다) | (라) | (마) | (바) | (사) |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| **0.0.0.0** | **255.255.255.255** | **68** | **67** | **FF:FF:FF:FF:FF:FF** | **255.255.255.255** | **0.0.0.0** |

</details>

<details><summary><b>풀이 보기</b></summary>

**판단 기준 두 가지**

1. 클라이언트는 **ACK를 받기 전까지 IP가 없다** → 클라이언트의 출발지 IP는 항상 0.0.0.0
2. 클라이언트에게 IP가 없으므로 서버가 보내는 메시지도 클라이언트 IP로 보낼 수 없다 → Broadcast Flag = 1이면 **브로드캐스트**

| 칸 | 답 | 이유 |
|---|:-:|---|
| (가) | 0.0.0.0 | 클라이언트는 아직 IP가 없다. "이 호스트(주소 없음)"를 뜻하는 0.0.0.0을 쓴다. |
| (나) | 255.255.255.255 | DHCP 서버가 어디 있는지 모르므로 같은 네트워크 전체에 브로드캐스트한다. |
| (다) | 68 | 클라이언트 포트는 표준으로 **68**이다. 응답을 받을 포트가 고정되어 있어야 서버가 브로드캐스트로 답할 수 있다. |
| (라) | 67 | 서버 포트는 **67**이다. |
| (마) | FF:FF:FF:FF:FF:FF | IP 브로드캐스트는 링크 계층에서 **MAC 브로드캐스트**로 보낸다. 서버의 MAC도 모른다. |
| (바) | 255.255.255.255 | Broadcast Flag = 1이면 Offer도 브로드캐스트로 보낸다. (Flag = 0이면 제안한 IP 1.1.1.10과 클라이언트 MAC m1로 유니캐스트) |
| (사) | 0.0.0.0 | Request는 "1.1.1.10을 쓰겠다"는 요청일 뿐, ACK를 받기 전이라 아직 그 IP를 쓸 수 없다. |

**네 메시지의 흐름**

| 순서 | 메시지 | 방향 | 뜻 | 포트 |
|:-:|---|:-:|---|:-:|
| 1 | Discover | C → 전체 | DHCP 서버 있습니까? | 68 → 67 |
| 2 | Offer | S → C | 1.1.1.10을 쓰세요 (마스크 · 게이트웨이 · DNS · 임대 시간 포함) | 67 → 68 |
| 3 | Request | C → 전체 | 1.1.1.254 서버의 제안을 받겠습니다 | 68 → 67 |
| 4 | ACK | S → C | 확정합니다 | 67 → 68 |

- ⚡ 포트는 "**클라이언트 68, 서버 67**"만 외우면 출발지 · 목적지는 방향으로 정해진다. DHCP는 **UDP**를 쓴다.
- **Request를 브로드캐스트하는 이유**: Offer를 보낸 다른 DHCP 서버들에게 "다른 서버를 골랐다"고 알려, 그들이 제안한 IP를 취소하게 하기 위해서이다.
- 다른 서브넷의 DHCP 서버는 브로드캐스트가 닿지 않으므로 라우터의 **Relay Agent**가 유니캐스트로 중계한다.

</details>

---

[🏠 11주차 학습 가이드](README.md) · [◀ 11-1. NAT](11-1-nat.md) · 다음: [11-3. IP 데이터그램과 IPv6 ▶](11-3-ip-datagram-and-ipv6.md)
