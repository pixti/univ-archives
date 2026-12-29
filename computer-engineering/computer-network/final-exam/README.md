# 컴퓨터네트워크 기말고사 대비

[🏠 컴퓨터네트워크](../README.md) · 다음: [1. TCP ▶](1-tcp.md)

---

> ⏱ **시험 직전이면 [컴퓨터네트워크 · 융합프로젝트 한 파일 요약](../../final-exam-cram.md)부터 본다.** 두 과목의 핵심 규칙, 계산 예시, RIP + BGP 예제, OX 함정을 한 파일에 모았다.

기말고사 범위는 **Chapter 3.5부터**, 즉 [9주차](../week09-tcp-control/README.md)\~[15주차](../week15-physical-layer/README.md)이다. 수업에서 출제를 예고한 내용(⚠ **시험**)과 꼭 기억할 내용(★)을 유형별 문제로 모았다. 모든 계산 문제의 답은 스크립트로 다시 계산해 확인하였다.

- 문제를 먼저 풀어 본 뒤 **"정답 보기"**, **"풀이 보기"** 를 눌러 맞춰 본다.
- 마지막에 [7. 실전 모의고사](7-mock-exam.md)를 시간을 재고 풀어 본다.
- 융합프로젝트(GA1011)의 소켓 프로그래밍과 겹치는 내용은 [두 과목 연결 학습 지도](../../final-exam-bridge.md)에 정리했다. 한 번 공부로 두 과목을 함께 대비할 수 있다.

## 수업에서 예고한 출제 내용

![컴퓨터네트워크 기말고사 출제 지도: 문서 1~6 영역별 출제 우선순위와 핵심 유형](images/exam-roadmap.svg)

| 예고 | 내용 | 출처 | 문제 |
|:-:|---|---|:-:|
| ⚠ **출제 거의 확실** | ★★★ **RIP + BGP 라우팅 테이블**: 각 AS의 RIP 테이블 → eBGP 메시지 → BGP로 외부 경로 추가 | [13-3 §5](../week13-dynamic-routing/13-3-bgp.md) | [4-7](4-routing.md#문제-7--rip--bgp-라우팅-테이블-수업-예제-출제-거의-확실) |
| ⚠ **출제 거의 확실** | **서브넷팅 → IP 할당 → 각 AS의 IGP(RIPv2 · OSPF) 테이블 → BGP** 종합 유형 | [13-3 §7](../week13-dynamic-routing/13-3-bgp.md) | [4-8](4-routing.md#문제-8--종합-ripv2--ospf--bgp-출제-거의-확실-유형) |
| ⚠ OX 가능성 높음 | RIP는 정보가 느리게 퍼지고(수렴 느림) OSPF는 빠르다 | [13-1](../week13-dynamic-routing/13-1-rip.md) | [4-9](4-routing.md#문제-9-o--x) |
| ⚠ OX | "RIP는 큰 네트워크에서 동작할 수 있다" = **X** (최대 15홉) | [13-2](../week13-dynamic-routing/13-2-ospf.md) | [4-9](4-routing.md#문제-9-o--x) |
| ⚠ 함정 주의 | VLSM 필요 IP에 **라우터 인터페이스** 포함 여부 (문제 문구로 판단) | [10-3](../week10-ip-addressing/10-3-vlsm-and-ip-assignment.md) | [2-7](2-ip-addressing.md#문제-7-vlsm-함정-라우터-인터페이스를-세는가) |
| ⚠ 출제 수준 | 3-way 핸드셰이크는 **기본 개념 수준** | [9-3](../week09-tcp-control/9-3-tcp-flow-control-and-connection.md) | [1-2](1-tcp.md#문제-2-3-way-핸드셰이크와-데이터-전송-수업-예제) |
| ⚠ 출제 제외 | **ICMP**는 다루지 않는다 | [11-3](../week11-ip-protocol/11-3-ip-datagram-and-ipv6.md) | - |

## 풀 순서

시험에 나올 비중과 단원 사이의 의존 관계를 함께 고려한 순서이다. 2번(IP 주소)은 4번 종합 문제의 첫 단계이므로 4번보다 먼저 끝낸다.

| # | 문서 | 주차 | 중요도 | 문제 수 |
|:-:|---|:-:|:-:|:-:|
| 1 | [TCP (순서 번호 · RTO · 흐름 제어 · 혼잡 제어)](1-tcp.md) | 9 | ★★ | 9 |
| 2 | [IP 주소 (서브넷팅 · VLSM · 수퍼넷팅 · 가장 긴 일치)](2-ip-addressing.md) | 10 | ★★★ | 10 |
| 3 | [NAT · DHCP · IP 단편화 · IPv6](3-nat-dhcp-fragmentation.md) | 11 | ★★ | 8 |
| 4 | [**라우팅 (RIP · OSPF · BGP)**](4-routing.md) | 12 \~ 13 | ★★★ | 9 |
| 5 | [링크 계층 (패리티 · CRC · CSMA · ARP · 스위치 · 802.11)](5-link-layer.md) | 14 | ★★ | 9 |
| 6 | [물리 계층 (주파수 · 맨체스터 · 멀티레벨 · PCM)](6-physical-layer.md) | 15 | ★ | 7 |
| 7 | [**실전 모의고사**](7-mock-exam.md) | 전체 | | 24 |

## 한 장 요약

| 유형 | 꼭 외울 것 |
|---|---|
| 순서 번호 · ACK | ACK = Seq + 길이(다음에 받을 번호). SYN · FIN은 1 소비, 빈 ACK는 소비 안 함 |
| RTO | RTT<sub>S</sub> = 기존 + (M − 기존)/8, RTT<sub>D</sub> = 기존 + (\|새 S − M\| − 기존)/4, RTO = S + 4D. 첫 측정은 S = M, D = M/2, 초기 RTO 6 |
| 흐름 제어 | rwnd = 버퍼 − (받음 − 읽음), 윈도우 = [ACK, ACK + rwnd − 1], 송신 윈도우 = min(rwnd, cwnd) |
| 혼잡 제어 | SS ×2(ssthresh에서 멈춤) → CA +1. 손실 시 ssthresh = cwnd/2. 타임아웃 → 1. 3중복 ACK → Tahoe 1, **Reno ssthresh** |
| 서브넷 계산 | 블록 = 256 − 마스크 옥텟, 네트워크 = ⌊x ÷ 블록⌋ × 블록, 브로드캐스트 = 네트워크 + 블록 − 1, 호스트 2<sup>m</sup> − 2 |
| VLSM | 큰 것부터. 필요 IP = 호스트 + 2 (+ 라우터 인터페이스?) → 4 · 8 · 16 · 32 · 64 · 128 블록. WAN은 /30 |
| 수퍼넷팅 | 2<sup>n</sup>개 · 같은 마스크 → 마지막 n비트 전부 → 앞부분 같음. ⚡ 가장 낮은 값이 (개수 × 블록)의 배수 |
| 단편화 | 조각 데이터 = (MTU − 20)을 8의 배수로 내림(1500 → 1480), Offset = 시작 바이트 ÷ 8(0, 185, 370, …), 마지막만 MF 0 |
| DHCP · NAT | Discover/Request: 0.0.0.0:68 → 255.255.255.255:67. PAT = 공인 IP 하나 + 포트로 구분 |
| RIP | 홉 수 +1 → 없으면 추가, 같은 Next Hop이면 교체, 다른 Next Hop이면 작을 때만. Next Hop = 정보를 준 이웃의 내 쪽 인터페이스 |
| OSPF | 10<sup>8</sup>/bps(버림, 최소 1): FE 1, E 10, E1 48, T1 64, 64k 1562. 비용 = 경로 링크 합 + 목적지 LAN. Dijkstra |
| BGP | 네트워크 + AS-PATH + NEXT-HOP(비용 없음). eBGP에서 NEXT-HOP 바뀜. 내부 라우터는 NEXT-HOP 네트워크의 IGP 엔트리를 복사, Cost `-`. 선택: LOCAL_PREF↑ → AS-PATH↓ → NEXT-HOP 가까움 |
| 관리 거리 | Connected 0, Static 1, eBGP 20, OSPF 110, RIP 120, iBGP 200 (작을수록 우선) |
| 오류 검출 | 2차원 패리티 = 1비트 정정. CRC: 0을 r개 붙여 XOR 나눗셈, 나머지 = R, 수신 나머지 0이면 정상 |
| 다중 접속 | Pure 18%, Slotted 37%. CSMA/CD: K ∈ 0\~2<sup>m</sup>−1, K × 512 비트 시간, ACK 없음. CSMA/CA: m은 5부터, busy면 타이머 정지, ACK 있음 |
| 주소 변화 | IP는 끝까지 그대로, MAC은 구간마다. ARP 질의 브로드캐스트 · 응답 유니캐스트. 스위치는 **송신자 MAC**으로 학습 |
| 802.11 | Addr1 수신, Addr2 송신, Addr3 라우터. AP가 헤더를 바꿔치기 |
| 물리 계층 | f = 1/T. 저주파 = 에너지↓ · 전방향 · 감쇄↓ · 회절↑. 맨체스터 0 = H→L, 1 = L→H. 비트율 = 신호 수 × log<sub>2</sub>S. PCM: 2배 표본화, δ = D/2<sup>n</sup>, 내림 |

## 시험 직전 확인

- [ ] RIP + BGP 예제를 **그림만 보고** R1 \~ R4 테이블과 eBGP 메시지를 처음부터 채울 수 있다.
- [ ] BGP로 받은 엔트리의 Next Hop을 "NEXT-HOP이 속한 네트워크의 IGP 엔트리"에서 복사할 수 있다.
- [ ] VLSM 문제에서 "호스트 수"와 "PC 대수"를 구분한다.
- [ ] RTT<sub>D</sub>를 **새** RTT<sub>S</sub>로 계산한다.
- [ ] Reno는 3중복 ACK에서만 반으로, 타임아웃에서는 1로 떨어진다.
- [ ] 단편화 Offset은 8로 나눈 값이고, 데이터 크기는 Total Length − 20이다.
- [ ] CRC에서 0을 **G의 비트 수 − 1**개 붙인다.

---

[🏠 컴퓨터네트워크](../README.md) · 다음: [1. TCP ▶](1-tcp.md)
