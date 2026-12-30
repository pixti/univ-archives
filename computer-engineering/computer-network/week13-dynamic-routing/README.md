# Week 13: 동적 라우팅 프로토콜 (RIP, OSPF, BGP)

[🏠 컴퓨터네트워크](../README.md) · **13주차 학습 가이드** · 📑 [13-1](13-1-rip.md) · [13-2](13-2-ospf.md) · [13-3](13-3-bgp.md)

[◀ 12-2. 동적 라우팅의 분류와 메트릭](../week12-routing-basics/12-2-dynamic-routing-overview.md) · 다음: [13-1. RIP (Routing Information Protocol) ▶](13-1-rip.md)

컴퓨터네트워크(GA1010) 13주차(12\~13강) 정리이다. 대표적인 동적 라우팅 프로토콜인 RIP, OSPF, BGP의 동작과 라우팅 테이블 작성법을 다룬다. 라우팅의 기본 개념은 [12주차](../week12-routing-basics/README.md)에 있다.

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ★ | 시험 관련 안내, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 13-1 | [RIP](13-1-rip.md) | 이웃 라우터와 교환, UDP 520·응용 계층, 브로드캐스트, 홉 수(최대 15), 30초 전체 교환, Next Hop 채우는 법, 갱신 알고리즘, 라우팅 테이블 작성 예, RIPv1·v2 |
| 13-2 | [OSPF](13-2-ospf.md) | 모든 라우터와 멀티캐스트 교환, 네트워크 계층, 링크 상태 DB, Dijkstra 예제 2개, 대역폭 비용 테이블 작성 예, Area와 Area 0 규칙, RIP와 비교 |
| 13-3 | [BGP](13-3-bgp.md) | AS·ASN, TCP 179·응용 계층, eBGP·iBGP(full mesh), AS-PATH·NEXT-HOP, IGP와 결합한 테이블 갱신, ★★★ RIP + BGP 예제, 경로 선택(Local Preference, AS-PATH, NEXT-HOP) |

## 핵심 정리

![라우팅 테이블 작성 한 장 치트시트: RIP · OSPF · BGP 비교 및 4단계 작성 공식](images/routing-cheat-sheet.svg)

| 항목 | RIP | OSPF | BGP |
|---|---|---|---|
| 분류 | IGP, Distance Vector | IGP, Link State | EGP, Path Vector |
| 교환 대상 | 이웃 라우터 | 모든 라우터(같은 Area) | 다른 AS(eBGP), 같은 AS 전체(iBGP) |
| 전송·계층 | UDP 520, 응용 계층 | IP(89), 네트워크 계층 | TCP 179, 응용 계층 |
| 목적지 주소 | 255.255.255.255 (v2: 224.0.0.9) | 224.0.0.5, 224.0.0.6 | 상대 라우터(유니캐스트 TCP) |
| 메트릭 | 홉 수(직접 연결 0, 최대 15) | 대역폭(10<sup>8</sup>/bps) | 정책(Local Preference) → AS-PATH 길이 → NEXT-HOP |
| 갱신 | 30초마다 테이블 전체 | 변경 시 변경분만 | 점진적 갱신 |
| 규모·수렴 | 소규모, **느림** | 대규모, **빠름** | 인터넷 전체 |

### 라우팅 테이블 칸 채우는 법 & 핵심 규칙

| 라우팅 테이블 칸 | 채우는 법 |
|---|---|
| Network · Mask | 목적지 네트워크 주소와 마스크 |
| Cost | RIP: 중간에 낀 라우터 수(직접 연결 0) / OSPF: 경로상 링크 비용 합 + 목적지 네트워크 링크 비용 / BGP로 받은 경로: **`-`** (환산 불가) |
| Next Hop | 직접 연결이면 **C**. 아니면 **그 정보를 보내 준 이웃의, 나와 직접 연결된 인터페이스 IP** |
| Interface | Next Hop이 있는 (또는 네트워크가 붙은) 내 인터페이스 이름 |

- **RIP 갱신 규칙**: 받은 홉 수 + 1 → 없으면 추가 / Next Hop 같으면 **무조건 교체** / Next Hop 다르면 **더 작을 때만** 교체.
- **관리 거리** (작을수록 우선): Connected 0, Static 1, eBGP 20, OSPF 110, RIP 120, iBGP 200.
- **OSPF 비용** (10<sup>8</sup> ÷ bps, 소수점 버림, 1 미만은 1): FE 이상 **1**, Ethernet **10**, E1 **48**, T1 **64**, 128k **781**, 64k **1562**, 56k **1785**.
- **OSPF Area**: 여러 Area로 나눌 때 **Area 0**(백본)이 반드시 있어야 하고, 다른 Area는 Area 0에 직접 붙어야 한다.
- **BGP 경로를 IGP 테이블에 넣기**: BGP는 네트워크 주소 · 마스크 + **AS-PATH** + **NEXT-HOP**(비용 없음)을 전달한다. NEXT-HOP은 **eBGP에서만** 바뀌고 iBGP에서는 그대로이며, 내부 라우터는 ⚡ **자기 IGP 테이블에서 BGP NEXT-HOP이 속한 네트워크의 줄(Next Hop · Interface)을 그대로 복사**하고 Cost는 `-`로 둔다.
- **BGP 경로 선택**: ① LOCAL_PREF **높은** 것 ② AS-PATH **짧은** 것 ③ NEXT-HOP까지 IGP 비용 **작은** 것(hot potato).

---

[🏠 컴퓨터네트워크](../README.md) · **13주차 학습 가이드** · 📑 [13-1](13-1-rip.md) · [13-2](13-2-ospf.md) · [13-3](13-3-bgp.md)

[◀ 12-2. 동적 라우팅의 분류와 메트릭](../week12-routing-basics/12-2-dynamic-routing-overview.md) · 다음: [13-1. RIP (Routing Information Protocol) ▶](13-1-rip.md)
