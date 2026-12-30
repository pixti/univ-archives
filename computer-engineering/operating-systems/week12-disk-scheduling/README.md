# Week 12: 디스크 스케줄링

[🏠 운영체제](../README.md) · **12주차 학습 가이드** · 📑 [12-1](12-1-disk-access-time.md) · [12-2](12-2-disk-scheduling.md)

[◀ 11-2. 보조저장장치와 하드디스크](../week11-io-storage/11-2-secondary-storage-hdd.md) · 다음: [12-1. 디스크 접근 시간 ▶](12-1-disk-access-time.md)

운영체제(GA1009) 12주차(12강) 정리이다. 디스크 접근 시간(탐색 시간, 회전 지연, 전송 시간)과 계산, 디스크 스케줄링 알고리즘(FCFS, SSTF, Block SSTF, SCAN, LOOK, C-SCAN, C-LOOK)과 예제 풀이를 다룬다.

- 시험 범위: **기말고사**. 디스크 스케줄링(FCFS, SSTF, SCAN, LOOK, C-SCAN · C-LOOK)과 연속 / 임의 배치의 디스크 접근 시간이 출제 유형으로 안내되었다. → 계산 연습: [12-1. 디스크 용량 · 접근 시간](12-1-disk-access-time.md#계산-연습문제-디스크-용량--접근-시간) · [12-2. 디스크 스케줄링](12-2-disk-scheduling.md#계산-연습문제-트랙-이동-거리-종합)

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 12-1 | [디스크 접근 시간](12-1-disk-access-time.md) | 탐색 시간 · 회전 지연 · 전송 시간, 🧮 rpm으로 회전 지연과 블록 전송 시간 구하기, 임의 섹터 vs 연속 섹터 |
| 12-2 | [디스크 스케줄링 알고리즘](12-2-disk-scheduling.md) | 🧮 공통 예제(헤드 5, 우측)로 FCFS 83 · SSTF 25 · Block SSTF 49 · SCAN 50 · LOOK 40 · C-SCAN 56 · C-LOOK 40, 동일 거리 정책, 풀이 요령 |

## 핵심 정리

- **디스크 접근 시간**
  - 디스크 접근 시간 = 탐색 시간 + 회전 지연 시간 + 전송 시간이다.
  - 평균 회전 지연은 1회전 시간의 1/2, 1블록 전송 시간은 1회전 시간 ÷ 트랙당 블록 수이다.
  - 임의의 섹터는 섹터마다 세 시간이 모두 들지만, 연속된 섹터는 탐색과 회전 지연이 한 번이면 된다.
- **디스크 스케줄링**
  - FCFS는 도착 순서, SSTF는 가장 가까운 요청 순서이며 SSTF는 기아가 생기고 거리가 같으면 정책이 필요하다.
  - SCAN은 끝 트랙까지 갔다가 돌아오며 처리하고, LOOK은 마지막 요청에서 바로 방향을 바꾼다.
  - C-SCAN은 끝까지 간 뒤 처음 트랙으로 돌아가 같은 방향으로만 처리하고, C-LOOK은 마지막 요청 뒤 가장 작은 요청으로 건너뛴다.

## 과제

- **과제 #5: 디스크 스케줄링 알고리즘 시뮬레이터** — FCFS, SSTF, SCAN, LOOK, C-SCAN, C-LOOK의 헤드 이동 과정과 총 이동 거리를 출력하는 Python 프로그램이다(GUI · 콘솔). SSTF의 거리가 같으면 먼저 들어온 요청을 우선한다(과제 조건). → [hw05-disk-scheduling](../assignment/hw05-disk-scheduling/README.md)

---

[🏠 운영체제](../README.md) · **12주차 학습 가이드** · 📑 [12-1](12-1-disk-access-time.md) · [12-2](12-2-disk-scheduling.md)

[◀ 11-2. 보조저장장치와 하드디스크](../week11-io-storage/11-2-secondary-storage-hdd.md) · 다음: [12-1. 디스크 접근 시간 ▶](12-1-disk-access-time.md)
