# Week 11: 보조기억장치 (Secondary Storage)

[🏠 컴퓨터구조](../README.md) · [◀ 10주차](../week10-cache-memory/README.md) · **11주차** · 📑 [캐시 적중률 문제](cache-practice.md) · [시험문제](practice.md) · [12주차 ▶](../week12-secondary-storage-2/README.md)

---

하드디스크의 구조와 접근 시간, 디스크 스케줄링, 광학 · 반도체 저장장치, RAID를 정리한다. 이 주차에는 과제 4로 [캐시 적중률 문제](cache-practice.md)도 다루었다(★ 기말 출제). 디스크의 용량과 시간 계산은 [12주차](../week12-secondary-storage-2/README.md), 스케줄링 계산은 [13주차 문제](../week13-io-devices/practice.md)에서 연습한다.

### 학습 목표

- 하드디스크의 트랙, 섹터, 실린더를 설명하고 접근 시간을 구성 요소로 나눈다.
- 여섯 가지 디스크 스케줄링의 처리 순서와 이동 거리를 구한다.
- RAID 레벨별 용량, 속도, 고장 허용 개수를 비교한다.

---

## 1. 보조기억장치의 개요

![기억장치 계층과 보조기억장치의 위치](images/01-memory-hierarchy.svg)

주기억장치의 용량 부족을 보완하는 장치이다. **비휘발성, 대용량, 낮은 가격**이 장점이고 속도가 느린 것이 단점이다.

![보조기억장치의 종류](images/02-secondary-storage-types.svg)

| 종류 | 예 |
|---|---|
| 자기 저장장치 | 하드디스크, 플로피디스크, 자기 테이프 |
| 광학 저장장치 | CD, DVD, Blu-ray |
| 반도체 저장장치 | SSD, USB 메모리, MicroSD |

**성능 평가 요소**: 저장 용량, 접근 시간, 전송률, 비용, 내구성

### 1.1 인터페이스

![메인보드의 부품과 저장장치 연결 위치](images/03-motherboard-connectors.svg)

![IDE(PATA)와 SATA의 전송 방식](images/04-pata-vs-sata.svg)

![보조기억장치 인터페이스 6종](images/05-storage-interfaces.svg)

| | IDE (PATA) | SATA |
|---|---|---|
| 이름 | Integrated Drive Electronics | **Serial** Advanced Technology Attachment |
| 전송 | **병렬** | **직렬** |
| 특징 | 신호 간섭과 노이즈가 생긴다 | 간섭이 적어 더 빠르다 |

### 1.2 접근 방식

![순차적 접근과 직접 접근](images/06-sequential-vs-direct-access.svg)

- **순차적 접근**: 자기 테이프(DAT, DLT)
- **직접 접근**: 하드디스크, 플로피디스크, CD, DVD

---

## 2. 하드디스크 (HDD) ★

![자기 기록의 쓰기와 읽기](images/07-magnetic-recording.svg)

![하드디스크의 내부 구조](images/08-hdd-components.svg)

### 2.1 트랙, 섹터, 실린더

![플래터 표면의 구획](images/09-track-sector-cluster.svg)

![실린더와 플래터, 헤드의 배치](images/10-cylinder-platters-heads.svg)

| 용어 | 뜻 |
|---|---|
| 트랙 (Track) | 원판 표면의 동심원 하나 |
| 섹터 (Sector) | 트랙을 나눈 조각. 읽고 쓰는 최소 단위 |
| 실린더 (Cylinder) | 모든 표면에서 **같은 반지름에 있는 트랙의 모음** |
| 갭 (Gap) | 섹터 사이의 빈 구간. 데이터를 저장하지 않는다. |

> ⚡ 실린더의 수 = 한 표면의 트랙 수, 한 실린더의 트랙 수 = 기록면의 수이다. 헤드를 움직이지 않고 읽을 수 있는 양이 한 실린더이다.

### 2.2 등각속도와 등선속도

![등각속도(CAV)와 등선속도(CLV)](images/11-cav-vs-clv.svg)

| | 등각속도 (CAV) | 등선속도 (CLV) |
|---|---|---|
| 회전 속도 | **일정** | 트랙 위치에 따라 **변한다** (안쪽은 빠르게) |
| 사용 | HDD 등 자기 디스크 | CD-ROM 등 광학 디스크 |
| 저장 밀도 | 바깥쪽 공간이 낭비된다 | 균일하다 |

### 2.3 포맷팅

![디스크 포맷팅의 섹터 형식](images/12-disk-format-st506.svg)

디스크를 검사하고 트랙의 시작점, 섹터의 시작과 끝 등 **제어 정보**를 기록하는 과정이다. 제어 정보 영역과 데이터 영역은 갭으로 구분한다. 이 때문에 총 용량보다 실제로 쓸 수 있는 **가용 용량**이 작다.

### 2.4 접근 시간 ★

![하드디스크 접근시간](images/13-disk-access-time.svg)

**접근 시간 = 탐색 시간 + 회전 지연 시간 + 전송 시간**

| 요소 | 뜻 | 계산 |
|---|---|---|
| 탐색 시간 (Seek Time) | 헤드가 원하는 트랙으로 이동하는 시간 | 문제에서 주어진다 |
| 회전 지연 (Rotational Latency) | 섹터가 헤드 아래로 오기까지의 시간 | 평균 = 1회전 시간 ÷ 2 |
| 전송 시간 (Transfer Time) | 섹터의 데이터를 읽는 시간 | 데이터양 ÷ 전송 속도 |

---

## 3. 디스크 스케줄링 ★

대기 중인 요청의 처리 순서를 정하여 헤드의 이동을 줄인다. 교안의 예는 헤드 53, 요청 `98 183 37 122 14 124 65 67`, 실린더 0 \~ 199이다.

![디스크 스케줄링 6종 비교](images/20-disk-scheduling-comparison.svg)

| 알고리즘 | 규칙 | 끝까지 이동 | 이동 거리 |
|---|---|:-:|:-:|
| **FCFS** | 도착한 순서대로 | × | 640 |
| **SSTF** | 현재 위치에서 가장 가까운 것부터 | × | 236 |
| **SCAN** | 한 방향의 **끝까지** 갔다가 반대로 돌아오며 처리 | ○ | 236 (왼쪽 시작) |
| **LOOK** | 마지막 요청까지만 갔다가 돌아온다 | × | 208 (왼쪽 시작) |
| **C-SCAN** | 한 방향으로만 처리하고 **끝에서 반대쪽 끝으로** 복귀 | ○ | 382 (오른쪽 시작) |
| **C-LOOK** | 마지막 요청에서 **반대쪽 첫 요청으로** 복귀 | × | 322 (오른쪽 시작) |

![FCFS 디스크 스케줄링](images/14-disk-scheduling-fcfs.svg)

![SSTF 디스크 스케줄링](images/15-disk-scheduling-sstf.svg)

![SCAN 디스크 스케줄링](images/16-disk-scheduling-scan.svg)

![C-SCAN 디스크 스케줄링](images/17-disk-scheduling-c-scan.svg)

![LOOK 디스크 스케줄링](images/18-disk-scheduling-look.svg)

![C-LOOK 디스크 스케줄링](images/19-disk-scheduling-c-look.svg)

> ⚡ **거리를 빨리 구하는 법** (시작 h, 최소 요청 a, 최대 요청 b, 끝 0과 M)
>
> | 알고리즘 | 오른쪽으로 시작할 때 |
> |---|---|
> | SCAN | (M − h) + (M − a) |
> | LOOK | (b − h) + (b − a) |
> | C-SCAN | (M − h) + M + c (c는 h보다 작은 요청 중 가장 큰 값) |
> | C-LOOK | (b − h) + (b − a) + (c − a) |
>
> 중간의 요청은 지나가면서 처리되므로 **방향이 바뀌는 지점만** 계산한다.

> ⚠ **주의**: 교안은 C-SCAN과 C-LOOK의 **복귀 이동도 거리에 포함**한다. 복귀를 빼라는 조건이 있으면 C-SCAN은 183, C-LOOK은 153이 된다.

- SSTF는 가까운 요청이 계속 들어오면 먼 요청이 처리되지 않는 **기아**가 생길 수 있다.
- C-SCAN과 C-LOOK은 한 방향으로만 처리하여 대기 시간이 고르다.

> 💡 **참고**: [운영체제 과목](../../operating-systems/README.md)의 디스크 스케줄링과 같은 내용이다.

---

## 4. 플로피디스크와 자기 테이프

![플로피디스크의 구조와 규격](images/21-floppy-disk.svg)

![자기테이프의 기록 원리](images/22-magnetic-tape-recording.svg)

![자기테이프의 트랙과 패리티 비트](images/23-tape-tracks-parity.svg)

- **플로피디스크**: 자성체를 입힌 플라스틱 원판이 저속으로 회전하고 헤드가 접촉한다. 5.25인치 1.2MB, 3.5인치 1.44MB
- **자기 테이프**: 대용량이고 싸며 장기 보관에 알맞지만, 순차 접근이라 느리다.

---

## 5. 광학 저장장치

![CD, DVD, HD DVD, Blu-ray의 기록 밀도](images/24-optical-media-comparison.svg)

![광학 픽업의 구조와 빛의 경로](images/25-optical-pickup.svg)

![랜드와 피트의 반사 차이](images/26-land-pit-reflection.svg)

레이저를 비추어 **랜드**(Land, 정상 반사)와 **피트**(Pit, 난반사)를 구별한다.

| 기록 방식 | 뜻 | 예 |
|---|---|---|
| ROM | 읽기만 한다 | CD-ROM, DVD-ROM |
| WORM (Write Once, Read Many) | 한 번 쓰고 여러 번 읽는다 | CD-R, DVD-R |
| RW (Rewritable) | 반복해서 쓰고 읽는다 | CD-RW, DVD-RW, DVD-RAM |

![기록 가능 여부에 따른 광학 디스크 분류](images/27-optical-write-types.svg)

![광학 디스크의 용량](images/28-optical-capacity.svg)

| 매체 | 용량 |
|---|---|
| CD | 650MB, 700MB |
| DVD | 4.7GB (단면 단일층) \~ 17GB (양면 이중층) |
| Blu-ray | 25GB (단일층), 50GB (이중층). DVD의 약 5배 |

---

## 6. 반도체 저장장치

![플래시 메모리 카드의 종류와 크기](images/29-flash-memory-cards.svg)

플래시 메모리를 사용하며 SSD, USB 메모리, SD · MicroSD · CF 카드가 있다. 움직이는 부품이 없어 빠르고 충격에 강하다.

---

## 7. RAID ★

**R**edundant **A**rray of **I**ndependent (Inexpensive) **D**isks. 여러 디스크를 하나처럼 묶어 속도와 안정성을 높인다.

![RAID의 스트라이핑과 미러링](images/30-striping-vs-mirroring.svg)

- **스트라이핑**(Striping): 데이터를 **나누어** 여러 디스크에 저장한다. → 속도 향상
- **미러링**(Mirroring): 데이터를 **복제하여** 여러 디스크에 저장한다. → 안정성 향상
- **패리티**(Parity): 데이터의 XOR 값을 저장하여 고장 난 디스크의 내용을 복원한다.

### 7.1 레벨 비교

디스크 N개를 사용할 때의 값이다.

![RAID 0~6 비교표](images/39-raid-levels-summary.svg)

| 레벨 | 방식 | 최소 디스크 | 용량 | 고장 허용 | 비고 |
|:-:|---|:-:|:-:|:-:|---|
| **0** | 스트라이핑 | 2 | N | **0** | 가장 빠르지만 안전하지 않다 |
| **1** | 미러링 | 2 | 1 | N − 1 | 읽기 N배, 쓰기 1배 |
| 2 | 비트 단위, 해밍 코드 | 3 | — | 1 | 현재 쓰지 않는다 |
| 3 | 바이트 단위, 패리티 디스크 1개 | 3 | N − 1 | 1 | 현재 쓰지 않는다 |
| 4 | 블록 단위, 패리티 디스크 1개 | 3 | N − 1 | 1 | 패리티 디스크가 병목이 된다 |
| **5** | 블록 단위, **분산 패리티 1개** | **3** | **N − 1** | **1** | 가장 널리 쓰인다 |
| **6** | 블록 단위, **분산 패리티 2개** | **4** | **N − 2** | **2** | RAID 5보다 안전하고 쓰기가 느리다 |
| 1+0 | 미러링한 묶음을 스트라이핑 | 4 | N/2 | 최소 1 | |
| 5+0 | RAID 5 묶음 2개를 스트라이핑 | 6 | N − 2 | 최소 1 | |
| 6+0 | RAID 6 묶음 2개를 스트라이핑 | 8 | **N − 4** | 최소 2 | |

> ⚡ 1TB 디스크 4개일 때의 용량: RAID 0은 4TB, RAID 1은 1TB, RAID 5는 3TB, RAID 6과 1+0은 2TB이다. 용량에서 빠지는 개수가 **패리티에 쓰이는 디스크 수**이다.

> ⚠ **주의**: 교안은 RAID 6+0의 용량을 "4TB (N-2)"로 적었으나 디스크 8개에서 4TB이므로 N − 4가 맞다. RAID 5 · 6의 읽기 속도는 교안 본문이 N − 1배 · N − 2배, 비교표가 N배로 서로 다르다. 시험에서는 본문의 값을 우선한다.

### 7.2 레벨별 구조

![RAID 0의 데이터 배치](images/31-raid0.svg)

![RAID 1의 데이터 배치](images/32-raid1.svg)

![RAID 2의 데이터 배치](images/33-raid2.svg)

![(7,4) 해밍 코드 표와 오류 정정](images/34-raid2-hamming-code.svg)

![RAID 3의 데이터 배치](images/35-raid3.svg)

![RAID 4의 데이터 배치](images/36-raid4.svg)

![RAID 5의 데이터 배치](images/37-raid5.svg)

![RAID 6의 데이터 배치](images/38-raid6.svg)

### 7.3 중첩 RAID

![RAID 0+1의 구조](images/40-raid01.svg)

![RAID 1+0의 구조](images/41-raid10.svg)

- **RAID 0+1**: 스트라이핑한 묶음을 미러링한다.
- **RAID 1+0**: 미러링한 쌍을 스트라이핑한다. 두 번째 고장까지 견딜 가능성이 더 높아 0+1보다 안전하다.

![RAID 5+0의 구조](images/42-raid50.svg)

![RAID 6+0의 구조](images/43-raid60.svg)

> ⚡ 이름의 **앞 숫자가 디스크에 가까운(아래쪽) 구성**이다. 1+0은 아래가 RAID 1, 위가 RAID 0이다.

> 📑 교안 끝의 시험문제와 답은 [시험문제](practice.md)에 있다.

---

[🏠 컴퓨터구조](../README.md) · [◀ 10주차](../week10-cache-memory/README.md) · **11주차** · 📑 [캐시 적중률 문제](cache-practice.md) · [시험문제](practice.md) · [12주차 ▶](../week12-secondary-storage-2/README.md)
