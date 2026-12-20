# 시험 직전 요약: 컴퓨터네트워크 · 융합프로젝트

[🏠 컴퓨터 시스템](README.md) · [컴퓨터네트워크 기말 대비](computer-network/final-exam/README.md) · [융합프로젝트 기말 대비](convergence-project/final-exam/README.md) · [두 과목 연결 지도](final-exam-bridge.md)

---

시험 직전에 **이 파일 하나만** 위에서 아래로 훑도록 만든 요약이다. 기말 대비 문서 11개의 핵심 규칙, 계산 예시, OX 함정을 모았다.

- 볼 부분: 컴퓨터네트워크 시험이면 **[Part A](#part-a-컴퓨터네트워크)**, 융합프로젝트 시험이면 **[Part B](#part-b-융합프로젝트)**. 두 과목에 겹치는 내용은 **[Part C](#part-c-두-과목-공통)** 에 있다.
- 시간이 부족하면 ★★★ → ★★ → ★ 순서로 본다. 계산 문제는 **예시 숫자를 한 번 손으로 따라 계산**하면 공식이 기억에 남는다.

## 목차

- [Part A. 컴퓨터네트워크](#part-a-컴퓨터네트워크)
  - [A0. 수업에서 예고한 출제 내용](#a0-수업에서-예고한-출제-내용)
  - [A1. TCP](#a1-tcp-)
  - [A2. IP 주소](#a2-ip-주소-)
  - [A3. NAT · DHCP · 단편화](#a3-nat--dhcp--단편화-)
  - [A4. 라우팅](#a4-라우팅-)
  - [A5. 링크 계층](#a5-링크-계층-)
  - [A6. 물리 계층](#a6-물리-계층-)
  - [A7. OX 함정](#a7-ox-함정)
- [Part B. 융합프로젝트](#part-b-융합프로젝트)
  - [B1. DB 프로그래밍](#b1-db-프로그래밍-)
  - [B2. 소켓 기초](#b2-소켓-기초-)
  - [B3. 데이터 경계 · 종료 · 옵션 · 쓰레드](#b3-데이터-경계--종료--옵션--쓰레드-)
  - [B4. OX 함정](#b4-ox-함정)
- [Part C. 두 과목 공통](#part-c-두-과목-공통)
- [마지막 1분 체크](#마지막-1분-체크)

---

# Part A. 컴퓨터네트워크

범위: Chapter 3.5부터 (9\~15주차)

## A0. 수업에서 예고한 출제 내용

| 예고 | 내용 |
|:-:|---|
| ⚠ **거의 확실** | ★★★ **RIP + BGP 라우팅 테이블** (각 AS의 RIP 테이블 → eBGP 메시지 → BGP 경로 추가) → [A4](#a4-라우팅-) |
| ⚠ **거의 확실** | 서브넷팅 → IP 할당 → 각 AS의 IGP(RIPv2 · OSPF) 테이블 → BGP 종합 유형 |
| ⚠ OX | RIP는 수렴이 **느리고** OSPF는 **빠르다** / "RIP는 큰 네트워크에서 동작할 수 있다" = **X** (최대 15홉) |
| ⚠ 함정 | VLSM에서 필요 IP 수에 **라우터 인터페이스**를 넣는지는 문제 문구로 판단한다 |
| ⚠ 수준 | 3-way 핸드셰이크는 기본 개념만 |
| ⚠ 제외 | **ICMP**는 출제하지 않는다 |

## A1. TCP ★★

| 항목 | 규칙 |
|---|---|
| ACK 번호 | **Seq + 데이터 길이** = 다음에 받고 싶은 바이트 번호 (누적 ACK) |
| 번호 소비 | SYN · SYN+ACK · FIN은 데이터가 없어도 **1 소비**. 데이터 없는 ACK는 소비하지 않음 |
| RTO | RTT<sub>S</sub> = 7/8 × 기존 + 1/8 × M, RTT<sub>D</sub> = 3/4 × 기존 + 1/4 × \|**새** S − M\|, **RTO = S + 4D** |
| RTO 첫 측정 | 측정 전 RTO = **6.00**. 첫 측정: S = M, D = M / 2 |
| rwnd | 수신 버퍼 − (받았지만 응용이 아직 안 읽은 바이트). 송신 윈도우 = **min(rwnd, cwnd)** |
| 슬로 스타트 | RTT마다 ×2, **ssthresh에 닿으면 거기서 멈추고** 혼잡 회피 |
| 혼잡 회피 | RTT마다 +1 |
| 타임아웃 | ssthresh = cwnd / 2, **cwnd = 1** (Tahoe · Reno 같음) |
| 3중복 ACK | ssthresh = cwnd / 2. **Tahoe → cwnd 1**, **Reno → cwnd = ssthresh** |

**예시 1. Seq · ACK** (클라이언트 ISN 8000, 서버 ISN 15000, 데이터 1000바이트)

| 세그먼트 | Seq | ACK | 이유 |
|---|:-:|:-:|---|
| SYN (C → S) | 8000 | - | ISN |
| SYN+ACK (S → C) | 15000 | **8001** | SYN이 1 소비 |
| ACK (C → S) | 8001 | 15001 | 빈 ACK라 Seq를 소비하지 않음 |
| 데이터 1000 (C → S) | **8001** | 15001 | 빈 ACK 다음이라 Seq가 그대로 8001 |
| ACK (S → C) | 15001 | **9001** | 8001 + 1000 |

**예시 2. RTO** (측정값 M = 1.5, 다음 M = 2.5)

| 단계 | RTT<sub>S</sub> | RTT<sub>D</sub> | RTO |
|---|---|---|---|
| 측정 전 | - | - | 6.00 |
| M = 1.5 (첫 측정) | 1.5 | 1.5 / 2 = 0.75 | 1.5 + 4 × 0.75 = **4.5** |
| M = 2.5 | 1.5 + (2.5 − 1.5) ÷ 8 = **1.625** | 0.75 + (\|1.625 − 2.5\| − 0.75) ÷ 4 = **0.78125** | 1.625 + 3.125 = **4.75** |

- ⚡ 증분형: 새 값 = 기존 + (목표 − 기존) ÷ 8 (S의 경우), ÷ 4 (D의 경우)
- ⚠ RTT<sub>D</sub>에는 **새로 구한 S**(1.625)를 쓴다. 기존 S(1.5)를 쓰면 틀린다.

**예시 3. cwnd** (처음 cwnd 1, ssthresh 16, cwnd가 20일 때 3중복 ACK)

```text
라운드  1  2  3  4   5   6   7   8   9 | 손실 후
cwnd    1  2  4  8  16  17  18  19  20 | Reno: 10 → 11 → 12 …   (ssthresh = 10)
        └── SS ×2 ──┘ └─── CA +1 ───┘  | Tahoe: 1 → 2 → 4 → 8 → 10 → 11 …
```

- 16에서 멈춘 이유: 16이 ssthresh이기 때문이다. Tahoe도 8 다음에 16이 아니라 **10**(새 ssthresh)에서 멈춘다.

**예시 4. 흐름 제어**: 수신 버퍼 4000, 1\~2000번 바이트를 받았고 응용이 그중 1000바이트를 읽음 → rwnd = 4000 − (2000 − 1000) = **3000**, ACK = **2001** → 보낼 수 있는 범위 **[2001, 2001 + 3000 − 1] = [2001, 5000]**

## A2. IP 주소 ★★★

**블록 크기 표 (⚡ 이것만 외우면 2진수가 필요 없다)**

| Prefix | /24 | /25 | /26 | /27 | /28 | /29 | /30 |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| 마스크 옥텟 | 0 | 128 | 192 | 224 | 240 | 248 | 252 |
| 블록 크기 | 256 | 128 | 64 | 32 | 16 | 8 | 4 |
| 호스트 수 (2<sup>m</sup> − 2) | 254 | 126 | 62 | 30 | 14 | 6 | 2 |

- 네트워크 주소 = ⌊옥텟 ÷ 블록⌋ × 블록, 브로드캐스트 = 네트워크 + 블록 − 1
- **예**: 202.31.150.75/27 → 블록 32 → 75 ÷ 32 = 2 → 네트워크 **.64**, 브로드캐스트 **.95**, 호스트 **.65\~.94** (30개)
- 서브넷 n개가 필요하면 2<sup>n'</sup> ≥ n인 최소 n'비트를 빌린다. 호스트 h개가 필요하면 2<sup>m</sup> − 2 ≥ h인 최소 m비트를 남긴다.

**VLSM**: 호스트가 **많은 서브넷부터** 앞에서 잘라 준다.

예: 192.168.1.0/24를 A 100대, B 50대, C 20대, WAN 링크 1개로 나누기

| 서브넷 | 필요 IP (+2) | 블록 | 할당 | Prefix |
|---|:-:|:-:|---|:-:|
| A | 102 | 128 | 192.168.1.**0 \~ 127** | /25 |
| B | 52 | 64 | 192.168.1.**128 \~ 191** | /26 |
| C | 22 | 32 | 192.168.1.**192 \~ 223** | /27 |
| WAN | 4 (2 + 2) | 4 | 192.168.1.**224 \~ 227** | /30 |

- ⚠ 문제가 "라우터 인터페이스 포함"이라고 하면 각 LAN에 +1을 더 한다. 그러면 A는 103이 되어도 블록 128이라 결과가 같지만, 경계에 걸리는 수(예: 30대 → 33개 → 블록 64)에서는 답이 바뀐다.

**수퍼넷팅**: ① 개수가 2<sup>n</sup>, 마스크가 같음 ② 연속 ③ ⚡ **가장 낮은 주소의 해당 옥텟이 (개수 × 원래 블록)의 배수** → 마스크를 n비트 줄인다.

- 172.16.8.0/24 \~ 172.16.15.0/24 (8개) → 8은 8의 배수 → **172.16.8.0/21** 가능
- 210.1.1.96/27 + 210.1.1.128/27 (2개, 블록 32) → 96은 64의 배수가 아님 → **불가**

**가장 긴 일치(LPM)**: 목적지와 맞는 항목이 여럿이면 **Prefix가 가장 긴** 항목으로 보낸다.

## A3. NAT · DHCP · 단편화 ★★

| 항목 | 규칙 |
|---|---|
| MTU · MSS | 이더넷 MTU **1500**, TCP MSS = 1500 − 40 = **1460** |
| 조각 데이터 | (MTU − 20)을 **8의 배수로 내림** → 1500이면 **1480** |
| Offset | 조각 데이터 시작 바이트 **÷ 8** → 0, 185, 370, 555 … |
| MF | 뒤에 조각이 더 있으면 1, **마지막만 0** |
| Identification | 원본마다 하나, 조각이 나뉘어도 **그대로** |
| 재조립 | **최종 목적지에서만** |
| DHCP | Discover → Offer → Request → ACK. 클라이언트 0.0.0.0:**68** → 255.255.255.255:**67** (UDP) |
| PAT | 공인 IP 하나 + **포트 번호**로 내부 호스트 구분 |

**예시. 단편화** (Total Length 4000, MTU 1500)

| 단계 | 계산 |
|---|---|
| 원본 데이터 | 4000 − 20 = **3980** (⚠ 헤더를 먼저 뺀다) |
| 조각 데이터 | 1480, 1480, 3980 − 2960 = **1020** |

| 조각 | 데이터 | Total Length | Offset | MF |
|:-:|:-:|:-:|:-:|:-:|
| 1 | 1480 | 1500 | 0 | 1 |
| 2 | 1480 | 1500 | **185** | 1 |
| 3 | 1020 | **1040** | **370** | **0** |

## A4. 라우팅 ★★★

| 항목 | RIP | OSPF | BGP |
|---|---|---|---|
| 분류 | IGP, Distance Vector | IGP, Link State | EGP, Path Vector |
| 교환 상대 | **이웃** | Area 안 **모든** 라우터 | 다른 AS(eBGP), 같은 AS(iBGP) |
| 전송 | **UDP 520** (응용 계층) | **IP 89** (네트워크 계층) | **TCP 179** (응용 계층) |
| 메트릭 | 홉 수 (직접 연결 0, 최대 15) | 비용 10<sup>8</sup> / bps | 정책 → AS-PATH → NEXT-HOP |
| 갱신 | 30초마다 **전체** | 변경 시 **변경분만** | 점진적 |
| 규모 · 수렴 | 소규모, **느림** | 대규모, **빠름** | 인터넷 전체 |

**테이블 칸 채우는 법**

| 칸 | 규칙 |
|---|---|
| Cost | RIP: 지나는 라우터 수(직접 연결 0) / OSPF: 경로 링크 비용 합 + 목적지 LAN 비용 / BGP로 받은 경로: **`-`** |
| Next Hop | 직접 연결이면 **C**. 아니면 **경로상 다음 라우터의, 나와 같은 네트워크에 있는 인터페이스 IP** |
| Interface | Next Hop(또는 네트워크)이 붙은 **내** 인터페이스 |

- **RIP 갱신 규칙**: 받은 홉 + 1 → 없으면 추가 / 같은 Next Hop이면 **무조건 교체** / 다른 Next Hop이면 **작을 때만** 교체
- **OSPF 비용** (10<sup>8</sup> ÷ bps, 버림, 최소 1): FE 이상 **1**, Ethernet **10**, E1 **48**, T1 **64**, 128k **781**, 64k **1562**, 56k **1785**
- **관리 거리** (작을수록 우선): Connected 0, Static 1, eBGP 20, OSPF 110, RIP 120, iBGP 200
- **BGP 경로 선택**: ① LOCAL_PREF **높은** 것 ② AS-PATH **짧은** 것 ③ NEXT-HOP까지 IGP 비용 **작은** 것

**★★★ RIP + BGP 수업 예제 (출제 거의 확실)**

```text
        AS 100 (RIP)                          AS 200 (RIP)
PC ─ 200.1.10.0/24 ─ .2 [R1] .1 ─ 10.10.10.0/24 ─ .2 [R2] .1 ─ 202.31.10.0/24 ─ .2 [R3] .1 ─ 202.31.20.0/24 ─ .2 [R4]
                      a      b                     a      b                        a      b                        a
                              └────── eBGP ──────┘
```

푸는 순서 (4단계)

1. **각 AS 안에서만** RIP 테이블을 채운다. RIP는 AS 경계를 넘지 않는다.
2. 경계 라우터가 eBGP 메시지를 보낸다: **네트워크 · 마스크 + AS-PATH + NEXT-HOP** (비용은 보내지 않음). NEXT-HOP = 보내는 경계 라우터의 인터페이스 IP
3. 받은 네트워크 중 **이미 아는 것은 무시**, 모르는 것만 추가한다. Cost는 `-`
4. Next Hop · Interface: NEXT-HOP과 직접 연결이면 그대로. 아니면 ⚡ **자기 테이블에서 NEXT-HOP이 속한 네트워크의 줄을 그대로 복사**

**① RIP 테이블**

| 라우터 | Network | Cost | Next Hop | IF |
|---|---|:-:|---|:-:|
| R1 | 200.1.10.0/24 | 0 | C | a |
| R1 | 10.10.10.0/24 | 0 | C | b |
| R2 | 10.10.10.0/24 | 0 | C | a |
| R2 | 202.31.10.0/24 | 0 | C | b |
| R2 | 202.31.20.0/24 | 1 | 202.31.10.2 | b |
| R3 | 202.31.10.0/24 | 0 | C | a |
| R3 | 202.31.20.0/24 | 0 | C | b |
| R3 | 10.10.10.0/24 | 1 | 202.31.10.1 | a |
| R4 | 202.31.20.0/24 | 0 | C | a |
| R4 | 202.31.10.0/24 | 1 | 202.31.20.1 | a |
| R4 | 10.10.10.0/24 | 2 | 202.31.20.1 | a |

**② R1 → R2 eBGP 메시지**: 200.1.10.0/24와 10.10.10.0/24, AS-PATH **100**, NEXT-HOP **10.10.10.1**

**③ 추가되는 엔트리** (10.10.10.0은 이미 알고 있으므로 무시)

| 라우터 | Network | Cost | Next Hop | IF | 이유 |
|---|---|:-:|---|:-:|---|
| R2 | 200.1.10.0/24 | - | **10.10.10.1** | a | NEXT-HOP과 직접 연결 → 그대로 |
| R3 | 200.1.10.0/24 | - | **202.31.10.1** | a | R3의 10.10.10.0 줄 복사 |
| R4 | 200.1.10.0/24 | - | **202.31.20.1** | a | R4의 10.10.10.0 줄 복사 |

**④ 반대 방향**: R2 → R1 메시지 = 10.10.10.0, 202.31.10.0, 202.31.20.0, AS-PATH **200**, NEXT-HOP **10.10.10.2**. R1은 202.31.10.0과 202.31.20.0을 추가한다(Cost `-`, Next Hop **10.10.10.2**, IF **b**).

- NEXT-HOP은 **eBGP로 넘어갈 때만 바뀌고** iBGP 안에서는 그대로이다. 그래서 R3 · R4도 10.10.10.1을 받지만, 직접 보낼 수 없으므로 그 네트워크로 가는 줄을 복사한다.

## A5. 링크 계층 ★★

| 항목 | 규칙 |
|---|---|
| 단일 패리티 | 1비트 오류 **검출**만. 2비트 오류는 못 잡음 |
| 2차원 패리티 | 1비트 오류 **검출 + 정정**. 1의 개수가 홀수인 **행 × 열**이 오류 비트 (짝수 패리티 기준) |
| CRC | D 뒤에 **0을 r개**(= G 비트 수 − 1) 붙여 G로 **XOR 나눗셈** → 나머지가 R. 수신자는 나머지 0이면 정상 |
| ALOHA | Pure **18%**, Slotted **37%** |
| CSMA/CD | m번째 충돌 후 K ∈ {0, …, 2<sup>m</sup> − 1}, 대기 = **K × 512 비트 시간**. **ACK 없음** |
| CSMA/CA | DIFS 후 rand(0, 2<sup>m</sup> − 1) × 슬롯, **m은 5부터**. busy면 타이머 **정지** 후 남은 값으로 재개. **ACK 있음** |
| 이더넷 프레임 | Preamble 8 · 목적지 MAC 6 · 출발지 MAC 6 · Type 2 · Data **46\~1500** · CRC 4 |
| ARP | 질의 **브로드캐스트**, 응답 **유니캐스트**. IP는 끝까지 그대로, **MAC은 구간마다 바뀜** |
| 스위치 | **송신자 MAC**으로 학습, 목적지 모르면 **플러딩**, 알면 그 포트로만, 같은 포트 쪽이면 버림 |
| 802.11 주소 | Addr1 = **수신**, Addr2 = **송신**, Addr3 = **라우터** 인터페이스 MAC |

**예시. CRC** (D = 101110, G = 1001 → r = 3)

```text
101110 000      ← 0을 3개 붙임
1001            맨 앞이 1이면 G를 XOR
----
  1010          (앞의 0은 버리고 다음 비트를 내림)
  1001
  ----
    1100
    1001
    ----
     1010
     1001
     ----
      011       ← 내릴 비트가 없음 → R = 011
```

- 송신 비트열 = **101110 011**. 이것을 다시 1001로 나누면 나머지 000 → 정상 (검산에 쓴다)

**예시. 백오프**: 10 Mbps에서 512 비트 시간 = 512 ÷ 10<sup>7</sup> = **51.2 μs**. 3번째 충돌이면 K ∈ {0, …, 7}, K = 5이면 5 × 51.2 = **256 μs**

## A6. 물리 계층 ★

| 항목 | 규칙 |
|---|---|
| 주파수 | **f = 1 / T**. 1 ms → 1 kHz, 1 μs → 1 MHz |
| 저주파수 | 에너지 **적음**, **모든 방향**, 감쇄 **작음**(멀리 감), 회절 **큼**. 고주파수는 모두 반대 |
| 맨체스터 | 비트 **중간**에 반드시 전이: **0 = High → Low**, **1 = Low → High**. DC 성분 · 동기화 문제를 모두 해결 |
| 변조 | ASK 진폭, FSK 주파수, PSK 위상, QAM 진폭 + 위상 |
| 멀티레벨 | 신호 S종류 → 신호당 **log<sub>2</sub>S비트**. 비트율 = 초당 신호 수 × log<sub>2</sub>S |
| PCM | 표본화(최고 주파수의 **2배 이상**) → 양자화(**L = 2<sup>n</sup>**, **δ = D / 2<sup>n</sup>**) → 부호화(n비트) |

- **맨체스터 예**: 1 0 1 1 → (L, H) (H, L) (L, H) (L, H). 같은 비트가 이어질 때만 비트 경계에서 전이가 하나 더 생긴다. ⚡ "1은 올라가고 0은 내려간다"
- **멀티레벨 예**: 16-QAM → 4비트. 초당 1000개 신호 → **4000 bps**
- **PCM 예**: 범위 0\~8 V, n = 3 → δ = 8 / 8 = 1 V. 측정값 5.7 V → 레벨 ⌊5.7⌋ = 5 → 부호 **101**, 복원값 5 V (오차 0.7 V)
- **비트율 예**: 최고 4 kHz 음성 → 초당 8,000번 표본화, 16비트면 8,000 × 16 = **128 kbps**

## A7. OX 함정

| 문장 | 답 | 핵심 |
|---|:-:|---|
| ACK 번호는 마지막으로 받은 바이트 번호이다 | X | **다음에 받을** 바이트 번호 |
| 데이터 없는 ACK도 순서 번호를 1 소비한다 | X | SYN · FIN만 소비 |
| Reno는 타임아웃이 나도 cwnd를 반으로 줄인다 | X | 타임아웃은 Tahoe · Reno 모두 **1** |
| 단편화된 조각은 중간 라우터에서 재조립된다 | X | **최종 목적지**에서만 |
| Fragment Offset은 바이트 단위이다 | X | **8바이트** 단위 |
| RIP는 큰 네트워크에서 동작할 수 있다 | X | 최대 15홉 |
| RIP는 OSPF보다 수렴이 빠르다 | X | RIP가 **느리다** |
| OSPF는 UDP를 쓴다 | X | **IP 프로토콜 89** (RIP가 UDP 520, BGP가 TCP 179) |
| BGP 메시지에는 경로 비용이 들어 있다 | X | 네트워크 + AS-PATH + NEXT-HOP만 |
| 2차원 패리티는 2비트 오류를 정정한다 | X | **1비트** 정정 |
| CSMA/CD는 ACK를 쓴다 | X | ACK는 **CSMA/CA**(무선) |
| 스위치는 목적지 MAC으로 학습한다 | X | **송신자(출발지) MAC** |
| ARP 응답은 브로드캐스트이다 | X | 질의 브로드캐스트, 응답 **유니캐스트** |
| 패킷이 라우터를 지나면 목적지 IP가 바뀐다 | X | IP는 그대로, **MAC**이 바뀜 (NAT 제외) |
| 저주파수는 감쇄가 크다 | X | 저주파수는 감쇄가 **작다** |

---

# Part B. 융합프로젝트

범위: 1\~12주차 전체 (DB 프로그래밍 1\~5주차 + 네트워크 프로그래밍 6\~12주차) + 팀 프로젝트

## B1. DB 프로그래밍 ★★★

| 항목 | 규칙 |
|---|---|
| JDBC 절차 | 드라이버 로드 → `Connection` → `PreparedStatement` → 실행 → `ResultSet` → **역순 close** |
| 드라이버 로드 | JDBC 4.0부터 `Class.forName()` **생략 가능** (자동 등록) |
| try-with-resources | 선언 순서대로 열고 **역순으로 자동 close**. 예외가 나도 닫힘 |
| 번호 | 열 번호 · `?` 번호는 **1부터** |
| 커서 | 처음엔 첫 행 **앞** → 읽기 전에 **`next()`** |
| 실행 메소드 | `executeQuery` = SELECT → `ResultSet` / `executeUpdate` = INSERT · UPDATE · DELETE → 행 수 `int` / `execute` = 아무 SQL → `boolean` |
| SQL 인젝션 | `Statement` + 문자열 연결은 입력이 SQL로 해석됨 → **`PreparedStatement` `?` 바인딩**으로 막음 |
| 커넥션 풀 | `getConnection()` = **빌림**, `close()` = **반납**(끊지 않음). 그래도 **반드시 close** |
| 풀 설정 | `maxTotal ≥ initialSize`, `maxIdle ≥ minIdle`, 권장 **`maxTotal = maxIdle`** (안 맞으면 반납 때 닫고 다시 만드는 일이 반복됨) |
| auto-commit | JDBC 새 연결 = **true** / MyBatis `openSession()` = **false** (→ `session.commit()` 필요) |
| 트랜잭션 단위 | **커넥션 단위**. 여러 DAO를 묶으려면 **Service가 커넥션 하나를 넘긴다** |
| DB 설계 | 1:N의 FK는 **N 쪽**, N:M은 **중간 테이블**, 인조키(BIGINT AUTO_INCREMENT), PK와 FK 이름 통일 |
| MyBatis 매핑 | 컬럼 이름 = 프로퍼티 이름이면 `resultType`, 다르면 `resultMap` |

**ACID와 격리 수준**

| 성질 | 뜻 | 키워드 |
|---|---|---|
| 원자성 (Atomicity) | 전부 되거나 전부 안 되거나 | commit · rollback |
| 일관성 (Consistency) | 규칙(제약 조건)이 항상 지켜짐 | 잔액 ≥ 0 |
| 격리성 (Isolation) | 동시에 실행해도 순서대로 한 결과와 같음 | 격리 수준 |
| 지속성 (Durability) | 커밋한 것은 장애가 나도 남음 | 로그 |

- 격리 수준: Read Uncommitted < Read Committed < Repeatable Read < Serializable. **높을수록 안전, 느림**

**try-with-resources 출력 순서** (자주 나옴)

```java
try (Res a = new Res("Conn"); Res b = new Res("Pstmt"); Res c = new Res("Rs")) { System.out.println("exec"); }
// open Conn → open Pstmt → open Rs → exec → close Rs → close Pstmt → close Conn
```

**PreparedStatement 빈칸** (자주 나옴)

```java
String sql = "SELECT id, name FROM member WHERE id = ?";       // 따옴표 없이 ?
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, "user1");                                 // 1부터
    try (ResultSet rs = pstmt.executeQuery()) {                  // SELECT → executeQuery
        if (rs.next()) System.out.println(rs.getString("name")); // next() 먼저
    }
}
```

**Service 트랜잭션** (서술 · 설계 문제)

```java
try (Connection conn = ds.getConnection()) {
    conn.setAutoCommit(false);                  // ① 트랜잭션 시작
    try {
        fundingDAO.insert(conn, f);             // ② 같은 conn을 넘긴다
        rewardDAO.decreaseStock(conn, rewardId);
        conn.commit();                          // ③ 둘 다 성공
    } catch (SQLException e) {
        conn.rollback();                        // ④ 하나라도 실패하면 모두 취소
        throw e;
    }
}                                               // ⑤ close() = 풀에 반납
```

- 각 DAO가 `ds.getConnection()`을 따로 부르면 트랜잭션이 둘로 나뉜다. 그러면 INSERT는 이미 커밋됐는데 UPDATE만 실패하는 일이 생기고, INSERT를 되돌릴 수 없다.

## B2. 소켓 기초 ★★

| 항목 | 규칙 |
|---|---|
| 프로토콜 3요소 | **구문**(무엇을: 포맷) · **의미**(어떻게: 해석 · 동작) · **타이밍**(언제: 순서 · 이벤트) |
| TLV | Type(고정) · Length(고정) · Value(가변). 고정 헤더를 먼저 읽고 Length만큼 더 읽는다 |
| 스트림 분류 | 방향(입력 · 출력), 데이터(바이트 · 문자), 기능(**기반** = 대상에 직접 / **보조** = 기반에 붙여서만) |
| `read()` | 0\~255, **끝이면 −1** (소켓에서는 상대가 끊었다는 뜻). `readLine()`은 끝이면 **`null`**, 줄바꿈은 빼고 돌려줌 |
| `flush()` | 버퍼 출력 스트림은 `flush()`해야 실제로 나간다 |
| 포트 | 잘 알려진 **0\~1023**, 등록된 **1024\~49151**, 동적 **49152\~65535** |
| 바이트 순서 | 네트워크 = **빅 엔디안**. 자바 `DataOutputStream`은 빅 엔디안 (C는 `htons`) |
| 문자 수 ≠ 바이트 수 | `"안녕".length()` = 2, UTF-8 = **6바이트**. LENGTH 필드에는 **바이트 수** |
| TCP 소켓 구분 | 지역 IP · 지역 포트 · 원격 IP · 원격 포트 **4가지** |
| 서버 소켓 수 | `ServerSocket` = 대기 소켓 1, `accept()`가 연결마다 통신 소켓 → 클라이언트 n명이면 **n + 1개** |
| 자바 대응 | `new Socket(host, port)` = socket + connect, `new ServerSocket(port)` = socket + bind + listen. **`listen()` 메소드는 없다** |
| SYN · accept 큐 | 3-way 핸드셰이크는 **운영체제**가 한다. 진행 중 = **SYN 큐**, 완료 · accept 전 = **accept 큐**(`queueLimit`). `accept()`는 **꺼내기만** |
| `write()` · `read()` 리턴 | 버퍼로 **복사가 끝나면** 리턴 (전송 완료 · 상대 수신이 아님) |
| UDP | `DatagramSocket` 하나로 1:N, 보낼 때마다 데이터 + 상대 IP + 포트, **경계 유지** |
| Connected UDP | `connect()`는 주소를 **기록만** 함 → 잘못된 주소여도 **오류 없음** |

- ⚡ 0x012C = 300 → 빅 엔디안 메모리 `01 2C`, 리틀 엔디안 `2C 01`
- ⚡ 49152 = 65536 × 3/4

## B3. 데이터 경계 · 종료 · 옵션 · 쓰레드 ★★★

**데이터 경계**

- TCP = **바이트 스트림**, 경계 없음: `write()` 1번 ≠ `read()` 1번. UDP = 데이터그램, 경계 유지
- 예: `write("Hello")`, `write("Hello")`, `write("\r\n")` → 서버 `readLine()` = **`HelloHello`** 한 번 출력
- 해결: 구분자, **길이 헤더(TLV)**, 고정 길이. 길이만큼 읽을 때는 `read(buf)`가 아니라 **`readFully(buf)`** (덜 읽을 수 있어서)

```java
out.writeInt(body.length); out.write(body); out.flush();      // 송신: 길이 → 본문 → flush
int len = in.readInt(); byte[] buf = new byte[len]; in.readFully(buf);  // 수신: 길이 → 그만큼 다 채움
```

**팀 프로젝트 패킷**: `TYPE(1) · CODE(1) · LENGTH(2, 부호 없음) · DATA`, 빅 엔디안, 문자열 = [길이 2바이트][UTF-8]

- 예: TYPE 1, CODE 0x10, DATA = `"Hi안녕"` → 문자열 8바이트(H 1 + i 1 + 안 3 + 녕 3) + 길이 2 = **10** → 헤더 **`01 10 00 0A`**
- LENGTH 최대 65,535 → 5 MB 이미지는 **32 KB 조각**으로 나눔. 자바 `short`는 부호가 있으므로 `readUnsignedShort()`로 읽는다

**소켓 종료**

| 메소드 | 동작 | FIN | 이후 받기 |
|---|---|:-:|:-:|
| `close()` | 입력 · 출력 모두 닫음 | 보냄 | X |
| `shutdownOutput()` | 출력만 닫음 (**Half-Close**) | **보냄** | **O** |
| `shutdownInput()` | 입력만 닫음 | **안 보냄** | X |

| 상대의 종료 | `read()` | `readLine()` | `readInt()` · `readFully()` |
|---|:-:|:-:|:-:|
| 정상 (FIN) | **−1** | **null** | **`EOFException`** |
| 비정상 (RST) | `SocketException` | `SocketException` | `SocketException` |

- 파일을 다 보내고 응답을 받아야 하면 `close()`가 아니라 **`shutdownOutput()`**. 그래야 서버 `read()`가 −1로 파일 끝을 알고, 클라이언트는 응답을 받을 수 있다.
- `isConnected()` · `isClosed()`는 **내 소켓의 이력**이다. 상대가 끊어도 바뀌지 않는다.

**직렬화**: `ObjectOutputStream`을 **먼저** 만든다(둘 다 `ObjectInputStream` 먼저면 서로 헤더를 기다리며 **교착**). 자바 직렬화는 **자바끼리만**, 크기 **2\~10배** → 프로젝트는 **패킷 직렬화**

**소켓 옵션**

| 상황 핵심어 | 옵션 | 설정 |
|---|---|---|
| 즉시 · 실시간 · 작은 데이터 | **TCP_NODELAY** | `setTcpNoDelay(true)` = Nagle **끔** |
| 재시작 · `Address already in use` · TIME_WAIT | **SO_REUSEADDR** | `setReuseAddress(true)` |
| 제한 시간 · 무한 대기 방지 | **SO_TIMEOUT** | `setSoTimeout(ms)` → **`SocketTimeoutException`** (−1 아님) |
| 오랫동안 통신 없음 · 생존 확인 | **SO_KEEPALIVE** | `setKeepAlive(true)` (2시간 무통신 시 probe) |
| 강제 종료 · RST · 버퍼 버림 | **SO_LINGER** | `setSoLinger(true, 0)` |

- **설정 시점**: 클라이언트 **`connect()` 전**, 서버 대기 소켓 **`bind()` 전**, 서버 통신 소켓 **`accept()` 직후**

**쓰레드**

| 영역 | 내용 | 쓰레드마다? |
|---|---|:-:|
| **Stack** | 지역 변수, 매개변수 | **따로** |
| **Heap** | `new`로 만든 객체 | **공유** → 동기화 대상 |
| **Method** | 클래스 정보, **static 변수** | **공유** → 동기화 대상 |

- `run()`을 직접 부르면 새 쓰레드가 **안 생기고** main이 그냥 실행한다 → **`start()`**
- 다중 상속이 안 되므로 **`Runnable`** 권장. Runnable 객체 **하나**로 Thread 여러 개 → 그 필드를 **공유**
- `join()` = 끝날 때까지 기다림. 멈추게 하려면 `stop()`이 아니라 `interrupt()`나 flag로 **요청**
- **`synchronized` = 객체 하나당 lock 하나**. 같은 객체로 잠근 코드끼리만 서로 기다린다.

**잔액이 음수가 되는 이유** (잔액 100, 두 쓰레드가 100씩 출금)

```text
A: if (100 >= 100) 통과 → sleep
B: if (100 >= 100) 통과 → sleep      ← A가 아직 안 뺐음
A: balance = 0
B: balance = -100
```

- 해결: **검사 + 변경 전체**를 `synchronized`로 묶는다 (`synchronized void withdraw(...)`)

**자주 나오는 함정 코드**

```java
class Counter { static int count = 0; synchronized void inc() { count++; } }
// t1은 c1.inc(), t2는 c2.inc() → 20000을 보장하지 않는다
```

- `synchronized` 인스턴스 메소드는 **`this`** 를 잠근다. c1과 c2의 lock이 서로 달라 막지 못하는데, `count`는 static이라 둘이 **공유**한다.
- 고치는 법: **`static synchronized`** (= `Counter.class` lock) 또는 객체를 **하나만** 만들어 함께 쓴다.
- `count++` = 읽기 → 더하기 → 쓰기. 두 쓰레드가 같은 값(5)을 읽으면 둘 다 6을 써서 1이 사라진다.

**멀티쓰레드 서버**: main은 `while (true) { accept(); new Thread(handler).start(); }`로 연결만 받고, 작업 쓰레드가 클라이언트와 통신한다. 채팅 서버는 **클라이언트 목록의 추가 · 삭제 · 전체 전송**을 동기화한다. 팀 프로젝트의 마지막 1개 리워드 동시 신청은 `synchronized`가 아니라 **DB 행 잠금 `SELECT … FOR UPDATE`** 로 막았다. 행 잠금은 서버가 여러 대여도 동작한다.

## B4. OX 함정

| 문장 | 답 | 핵심 |
|---|:-:|---|
| JDBC 4.0 이상은 `Class.forName()`을 생략해도 된다 | O | 자동 등록 |
| 풀에서 빌린 Connection은 `close()`하면 안 된다 | X | `close()` = **반납**, 꼭 호출 |
| JDBC Connection의 기본 autoCommit은 false이다 | X | **true** (MyBatis `openSession()`이 false) |
| `executeUpdate()`는 `ResultSet`을 돌려준다 | X | 적용된 **행 수(int)** |
| `?` 번호는 0부터이다 | X | **1부터** |
| 자바 `ServerSocket`에는 `listen()` 메소드가 있다 | X | 없다 (생성자 · `bind()`가 수행) |
| 클라이언트 5명이면 서버 소켓은 6개이다 | O | n + 1 |
| `accept()`가 3-way 핸드셰이크를 한다 | X | **운영체제**가 함. `accept()`는 꺼내기만 |
| `write()`가 리턴하면 상대가 받은 것이다 | X | 송신 버퍼로 **복사**만 끝남 |
| Connected UDP의 `connect()`는 잘못된 주소면 바로 예외가 난다 | X | 연결 과정이 없어 **오류 없음** |
| `write()` 3번이면 `read()`도 3번 해야 한다 | X | TCP는 경계가 없다 |
| UDP는 `send()` 1번 = `receive()` 1번 | O | 경계 유지 |
| `shutdownInput()`은 FIN을 보낸다 | X | FIN은 **`shutdownOutput()`** · `close()` |
| 상대가 끊으면 `isConnected()`가 false가 된다 | X | 연결된 **적이 있는지**라서 계속 true |
| SO_TIMEOUT이 지나면 `read()`는 −1을 반환한다 | X | **`SocketTimeoutException`** |
| TCP_NODELAY 기본값 false = Nagle 사용 | O | true로 하면 Nagle 끔 |
| static 변수는 쓰레드마다 따로 있다 | X | **공유** (Method 영역) |
| `run()`을 직접 호출해도 새 쓰레드가 생긴다 | X | **`start()`** 만 새 쓰레드 |
| `synchronized` 메소드끼리는 객체가 달라도 기다린다 | X | **같은 객체**일 때만 |

---

# Part C. 두 과목 공통

같은 개념을 컴퓨터네트워크는 **원리**로, 융합프로젝트는 **소켓 코드**로 묻는다.

| 개념 | 🌐 컴퓨터네트워크 | 🔌 융합프로젝트 |
|---|---|---|
| 바이트 스트림 | 순서 번호는 **바이트마다** 붙는다 | **데이터 경계 없음** → 길이 헤더 · TLV |
| 3-way 핸드셰이크 | SYN → SYN+ACK → ACK, SYN이 번호 1 소비 | **운영체제**가 수행, SYN 큐 → accept 큐, `accept()`는 꺼내기만 |
| 연결 구분 | TCP는 IP · 포트 **4개**로 구분 | 서버 통신 소켓은 서버 포트가 모두 같아도 상대 주소로 구분 |
| 흐름 제어 | rwnd = 버퍼 − 안 읽은 양 | 상대가 `read()` 안 하면 rwnd 0 → 내 `write()`가 **블로킹** |
| FIN | FIN_WAIT · CLOSE_WAIT (half close) | `shutdownOutput()` → 상대 `read()` = **−1** |
| RST | 비정상 종료 | **`SocketException`**, `SO_LINGER(true, 0)`이면 RST 전송 |
| TIME_WAIT | 먼저 닫은 쪽이 2 × MSL 대기 | 서버 재시작 실패 → **SO_REUSEADDR** |
| Keep-alive | 7200초 무통신 → 75초 간격 9번 probe | **SO_KEEPALIVE** |
| ⚠ 타이머 이름 | **RTO** = TCP 내부 재전송 타이머 | **SO_TIMEOUT** = 응용의 `read()` · `accept()` 대기 한도 (서로 다름) |
| 바이트 순서 | 네트워크 바이트 순서 = 빅 엔디안 | `DataOutputStream` = 빅 엔디안 |
| 길이 필드 | IP Total Length, UDP Length | 프로젝트 LENGTH(2바이트, 최대 65,535) |
| UDP · TCP 포트 | DHCP UDP 67/68, RIP UDP 520, BGP TCP 179 | `DatagramSocket(67)`, `ServerSocket(179)` |

---

## 마지막 1분 체크

**컴퓨터네트워크**

- [ ] ACK = Seq + 길이, SYN · FIN은 1 소비
- [ ] RTT<sub>D</sub>는 **새** RTT<sub>S</sub>로 계산, RTO = S + 4D, 초기 6
- [ ] 3중복 ACK: Tahoe 1, Reno ssthresh / 타임아웃: 둘 다 1
- [ ] 블록 = 256 − 마스크 옥텟, 호스트 2<sup>m</sup> − 2, VLSM은 큰 것부터
- [ ] 단편화: 데이터 = TL − 20, 1480씩, Offset ÷ 8 (0, 185, 370), 마지막만 MF 0
- [ ] RIP + BGP: AS 안에서 RIP → eBGP(AS-PATH, NEXT-HOP) → 모르는 것만 추가, Cost `-`, **NEXT-HOP 네트워크 줄 복사**
- [ ] OSPF 비용: FE 1, Ethernet 10, E1 48, T1 64, 64k 1562
- [ ] CRC: 0을 (G 비트 수 − 1)개 붙여 XOR
- [ ] 맨체스터: 1 = L→H, 0 = H→L

**융합프로젝트**

- [ ] try-with-resources: 선언 순서대로 열고 **역순** close
- [ ] `?`, `setString(1, …)`, `executeQuery`, `next()`
- [ ] JDBC autoCommit **true**, MyBatis `openSession()` **false**
- [ ] 트랜잭션은 커넥션 단위 → Service가 conn 하나를 두 DAO에 넘김
- [ ] 포트 0\~1023 / 1024\~49151 / 49152\~65535
- [ ] 클라이언트 n명 → 서버 소켓 n + 1, `listen()` 메소드 없음, 핸드셰이크는 OS
- [ ] LENGTH = **바이트 수** (한글 3바이트)
- [ ] FIN은 `shutdownOutput()`, 정상 종료 −1 / null / EOFException, RST는 SocketException
- [ ] 옵션 시점: `connect()` 전, `bind()` 전, `accept()` 직후
- [ ] Stack만 따로, static은 공유, `synchronized`는 **같은 객체**일 때만 막음

---

[🏠 컴퓨터 시스템](README.md) · [컴퓨터네트워크 기말 대비](computer-network/final-exam/README.md) · [융합프로젝트 기말 대비](convergence-project/final-exam/README.md) · [두 과목 연결 지도](final-exam-bridge.md)
