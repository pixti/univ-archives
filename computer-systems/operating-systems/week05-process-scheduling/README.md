# Week 05: 프로세스 스케줄링

[🏠 운영체제](../README.md) · **5주차 학습 가이드** · 📑 [5-1](5-1-scheduling-concepts.md) · [5-2](5-2-scheduling-algorithms.md) · [5-3](5-3-scheduling-exercises.md)

[◀ 4-3. 스레드와 UNIX 프로세스 시스템 호출](../week04-process-thread/4-3-thread-unix.md) · 다음: [5-1. 프로세스 스케줄링 개요 ▶](5-1-scheduling-concepts.md)

운영체제(GA1009) 5주차(5-1, 5-2, 5-3강) 정리이다. 장기 · 중기 · 단기 스케줄링, 스케줄링의 목적, CPU · I/O 집중 프로세스와 전면 · 후면 프로세스, 선점형 · 비선점형, 성능 평가 기준, FCFS · SJF · Priority · HRN · RR · SRT · 다단계 큐 · 다단계 피드백 큐 알고리즘과 예제 풀이를 다룬다.

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 5-1 | [프로세스 스케줄링 개요](5-1-scheduling-concepts.md) | 장기 · 중기 · 단기 스케줄링, 스케줄링 목적, CPU 집중 · I/O 집중 프로세스, 전면 · 후면 프로세스, 선점형 · 비선점형, 콘보이 효과 · 기아 · 에이징, 반환 · 대기 · 응답 시간 |
| 5-2 | [CPU 스케줄링 알고리즘](5-2-scheduling-algorithms.md) | FCFS, SJF, Priority, HRN(응답비), RR(타임 퀀텀), SRT, Multilevel Queue, Multilevel Feedback Queue, 알고리즘 비교 |
| 5-3 | [🧮 스케줄링 예제 풀이](5-3-scheduling-exercises.md) | 풀이 순서와 동점 규칙, 예제 1(프로세스 4개) · 예제 2(프로세스 5개)를 FCFS · SJF · HRN · RR · SRT로 풀이 |

## 핵심 정리

- **스케줄링의 종류**
  - 장기 스케줄링은 프로세스의 실행(생성) 여부, 중기 스케줄링은 스와핑할 프로세스, 단기(CPU) 스케줄링은 CPU를 배정할 프로세스를 결정한다.
- **프로세스 유형**
  - I/O 집중 프로세스에 CPU 집중 프로세스보다 높은 우선순위를 주면 CPU 유휴 시간이 줄어 효율이 높아진다.
  - 전면 프로세스는 사용자와 상호작용하며 우선순위가 높고, 후면 프로세스는 상호작용 없이 독립적으로 실행된다.
- **선점형과 비선점형**
  - 비선점형(FCFS, SJF, HRN)은 문맥 교환이 적지만 콘보이 효과와 긴 응답 시간이 문제이다.
  - 선점형(RR, SRT, 선점 Priority, 다단계 큐)은 응답이 빠르지만 문맥 교환 비용이 크고 기아가 생길 수 있다.
- **성능 평가**
  - CPU 사용률과 처리량은 클수록, 반환 · 대기 · 응답 시간은 짧을수록 좋다.
  - 반환 시간 = 종료 시간 − 도착 시간, 대기 시간 = 반환 시간 − 작업 시간이다.
- **알고리즘**
  - SJF는 평균 대기 시간이 짧지만 긴 작업이 기아에 빠지고, HRN은 (대기 + 작업) / 작업으로 오래 기다린 작업의 우선순위를 높인다.
  - RR은 타임 퀀텀마다 준비 큐 맨 뒤로 보내며, SRT는 새 프로세스가 도착할 때마다 남은 시간이 가장 짧은 것을 실행한다.
  - 다단계 큐는 큐 사이를 이동하지 않고, 다단계 피드백 큐는 실행 후 아래 큐로 내려가며 마지막 큐는 타임 퀀텀이 무한대(FCFS)이다.
- **풀이 요령**
  - 비선점형은 종료 시점에만, RR은 타임아웃 · 종료 시점에, SRT는 도착 · 종료 시점에 다음 프로세스를 고른다.
  - RR에서 신규 도착과 타임아웃이 같은 시각이면 신규 프로세스를 먼저 준비 큐에 넣는다.

## 과제

- **과제 #3: CPU 스케줄링 알고리즘 시뮬레이터** — FCFS, SJF, HRN, RR, SRT를 수행하여 간트 차트, 프로세스별 대기 · 반환 시간, 평균을 출력하는 Java 프로그램이다. → [CPU Scheduling Algorithm](../assignment/CPU%20Scheduling%20Algorithm/README.md)

---

[🏠 운영체제](../README.md) · **5주차 학습 가이드** · 📑 [5-1](5-1-scheduling-concepts.md) · [5-2](5-2-scheduling-algorithms.md) · [5-3](5-3-scheduling-exercises.md)

[◀ 4-3. 스레드와 UNIX 프로세스 시스템 호출](../week04-process-thread/4-3-thread-unix.md) · 다음: [5-1. 프로세스 스케줄링 개요 ▶](5-1-scheduling-concepts.md)
