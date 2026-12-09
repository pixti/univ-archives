# Week 12: 라우팅 프로토콜 기본 개념

[🏠 컴퓨터네트워크](../README.md) · **12주차 학습 가이드** · 📑 [12-1](12-1-routing-table-and-static-default.md) · [12-2](12-2-dynamic-routing-overview.md)

[◀ 11-3. IP 데이터그램과 IPv6 (Chapter 4)](../week11-ip-protocol/11-3-ip-datagram-and-ipv6.md) · 다음: [12-1. 라우팅 테이블과 정적·디폴트 라우팅 ▶](12-1-routing-table-and-static-default.md)

컴퓨터네트워크(GA1010) 12주차(12-1강) 정리이다. 라우팅 테이블, 정적·디폴트·동적 라우팅, IGP·EGP와 AS, 관리 거리, 메트릭을 다룬다. 동적 라우팅 프로토콜(RIP, OSPF, BGP)의 동작은 [13주차](../week13-dynamic-routing/README.md)에서 이어진다.

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ★ | 시험 관련 안내, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 12-1 | [라우팅 테이블과 정적·디폴트 라우팅](12-1-routing-table-and-static-default.md) | 라우팅 테이블 구성(Network, Mask, Cost, Next Hop, Interface), 직접 연결(C), 정적 라우팅 장단점과 스텁 네트워크, 디폴트 라우팅, 설정 명령 |
| 12-1 | [동적 라우팅의 분류와 메트릭](12-2-dynamic-routing-overview.md) | IGP·EGP와 AS, Distance Vector·Link State·Path Vector, Classful·Classless, 관리 거리, RIP 홉 수, OSPF 대역폭 비용 |

## 핵심 정리

- 라우팅 테이블 = 네트워크 주소 + 서브넷 마스크 + 비용 + Next Hop(직접 연결된 다음 장치의 IP) + 인터페이스(라우터 내부 이름). 라우터는 처음에 직접 연결된 네트워크(C)만 알고, 라우팅 프로토콜로 나머지를 채운다.
- **정적**: 관리자가 경로를 입력(빠르고 안전하지만 변화에 대응 못 함, 스텁 네트워크). **디폴트**: 테이블에 없을 때 보낼 경로(`0.0.0.0 0.0.0.0`). **동적**: 라우터끼리 정보를 교환해 자동 갱신.
- **AS**는 단일 기관이 관리하는 네트워크(나라). AS 안은 **IGP**(RIP, OSPF 등 자유 선택), AS 사이는 **EGP**(BGP 하나).
- Classful(RIPv1, IGRP)은 서브넷 마스크를 교환하지 않고, Classless(RIPv2, OSPF, EIGRP, IS-IS, BGP)는 교환한다.
- 여러 프로토콜이 경로를 내면 **관리 거리**가 작은 것을 쓴다(Connected 0, Static 1, OSPF 110, RIP 120).
- 메트릭: RIP는 **홉 수**(직접 연결 = 0), OSPF는 **대역폭**(10<sup>8</sup> / 인터페이스 bps, 소수점 버림, 1 미만은 1).

---

[🏠 컴퓨터네트워크](../README.md) · **12주차 학습 가이드** · 📑 [12-1](12-1-routing-table-and-static-default.md) · [12-2](12-2-dynamic-routing-overview.md)

[◀ 11-3. IP 데이터그램과 IPv6 (Chapter 4)](../week11-ip-protocol/11-3-ip-datagram-and-ipv6.md) · 다음: [12-1. 라우팅 테이블과 정적·디폴트 라우팅 ▶](12-1-routing-table-and-static-default.md)
