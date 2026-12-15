# 운영체제 (GA1009)

[🏠 컴퓨터 시스템](../README.md)

2026학년도 2학기 운영체제 정리본이다. 강의 자료(PDF)와 수업 녹음, 수업 중 문제 풀이를 합쳐 정리했다. 강의 자료에서 비워 두고 수업에서 설명한 내용과, 수업에서 푼 문제의 풀이 과정을 함께 담았다.

## 📌 기말고사 대비: [여기서 시작](final-exam/README.md)

기말에 나오는 유형만 순서대로 모았다. 교수님이 공개한 **답안지 양식**에 맞춰 칸마다 어떤 문제가 나올지 정리했다. 1번부터 차례로 풀고, 각 문서 위 · 아래의 "다음 ▶" 링크로 넘어가면 된다.

| # | 풀 것 |
|:-:|---|
| 1 | [페이지 교체 (FIFO · OPT · LRU · LFU · Clock)](final-exam/1-page-replacement.md) |
| 2 | [디스크 스케줄링](final-exam/2-disk-scheduling.md) |
| 3 | [디스크 용량 · 접근 시간 (연속 vs 임의)](final-exam/3-disk-access-time.md) |
| 4 | [메모리 할당 (최초 · 최적 · 최악 적합)](final-exam/4-memory-allocation.md) |
| 5 | [메모리 주소 계산 (비트 나누기 · TLB · 물리 메모리)](final-exam/5-virtual-address.md) |
| 6 | [RAID (단답형)](final-exam/6-raid.md) |
| 7 | [파일 시스템 (블록 수 · chmod)](final-exam/7-file-system.md) |
| 8 | [**실전 모의고사** (답안지 양식 그대로)](final-exam/8-mock-exam.md) |

- 8주차 동기화(임계 구역 · 피터슨)는 **출제되지 않는다**.

## 표시

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용 |
| ⚠ **주의** | 헷갈리기 쉬운 부분, 강의 자료의 오류를 바로잡은 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명 |
| 🧮 | 문제 풀이(풀이 순서와 계산 과정) |

## 주차별 정리

| 주차 | 주제 | 노트 | 시험 범위 |
|---|---|---|---|
| 2 | [운영체제 개요](week02-os-introduction/README.md) | 컴퓨터 시스템, 시스템 소프트웨어, 운영체제의 역할 · 구성 · 유형 · 목표 · 역사, 운영 방식(일괄 · 시분할 · 실시간 · 분산 · 가상화 · 클라우드), 커널 유형, 대표 운영체제 | 중간 |
| 3 | [컴퓨터 하드웨어 및 동작](week03-computer-hardware/README.md) | 시스템 버스, CPU와 레지스터, 명령어 사이클, 기억장치 계층, 캐시(적중률, 매핑, 교체, 쓰기 정책), 입출력 방식(폴링, 인터럽트, DMA) | 중간 |
| 4 | [프로세스 및 스레드](week04-process-thread/README.md) | 프로세스와 PCB, 계층 구조, 상태 전이도, 문맥 교환, 멀티프로그래밍 · 멀티태스킹 · 멀티프로세싱, 스레드 모델, `fork` · `exec` · `wait` | 중간 |
| 5 | [프로세스 스케줄링](week05-process-scheduling/README.md) | 장기 · 중기 · 단기, 선점 · 비선점, 성능 평가 기준, FCFS · SJF · HRN · RR · SRT · 다단계 큐, 🧮 예제 풀이 | 중간 |
| 6 | [교착 상태](week06-deadlock/README.md) | 4가지 필요 조건, 자원 할당 그래프, 식사하는 철학자, 예방 · 회피 · 탐지 · 복구, 🧮 은행가 알고리즘 풀이 | 중간 |
| 8 | [프로세스 동기화](week08-process-synchronization/README.md) | IPC, 경쟁 조건, 임계 구역과 3가지 조건, 데커 · 피터슨, Test-and-Set, 뮤텍스 · 세마포어 · 모니터 | 기말 (출제 제외) |
| 9 | [물리 메모리](week09-physical-memory/README.md) | 논리 · 물리 주소와 MMU, 기준 · 한계 레지스터, 오버레이, 스왑과 스레싱, 고정 · 동적 분할, 최초 · 최적 · 최악 적합, 버디 시스템, 🧮 예제 풀이 | 기말 |
| 10 | [가상 메모리와 페이지 교체](week10-virtual-memory/README.md) | 프레임 할당, 작업 집합, 지역성, 페이징 · 세그멘테이션, 역 · 다단계 페이지 테이블, TLB, 페이지 폴트, FIFO · OPT · LRU · LFU · NUR · 2차 기회 · Clock, 🧮 예제 풀이 | 기말 |
| 11 | [입출력 및 저장장치](week11-io-storage/README.md) | 버퍼링 · 스풀링, 입출력 버스, DMA 운영 방식, 인터럽트, 보조저장장치, 하드디스크 구조, 등각 · 등선 속도 | 기말 |
| 12 | [디스크 스케줄링](week12-disk-scheduling/README.md) | 🧮 디스크 접근 시간 계산, FCFS · SSTF · Block SSTF · SCAN · LOOK · C-SCAN · C-LOOK | 기말 |
| 13 | [RAID](week13-raid/README.md) | 스트라이핑 · 미러링 · 패리티, RAID 0\~6, 01 · 10 · 50 · 60, 용량 공식, 🧮 예제 풀이 | 기말 |
| 14 | [파일 시스템](week14-file-system/README.md) | 파일 시스템 종류와 구조, 연결 · 인덱스 할당, i-node 다단계 인덱스, 파티션 · 포맷, 파일 구조, chmod, 🧮 파일 시스템 · RAID 문제 풀이, 기말 출제 유형 | 기말 |

- 각 노트 끝에는 개념을 확인하는 **연습문제**가 있다. 풀이는 "풀이"를 눌러 펼쳐 본다. 계산 유형을 숫자만 바꿔 더 풀어 보려면 [시험 대비 문제 풀이](exam-review/README.md)를 본다.
- 7주차는 중간고사이다. 중간고사 범위는 6주차(교착 상태)까지, 기말고사 범위는 8주차(프로세스 동기화)부터이다.
- 기말고사 출제 유형은 14-3강에서 안내되었고, 풀 문제는 [기말고사 대비](final-exam/README.md)에 모았다. 8주차의 임계 구역 · 피터슨 같은 동기화 알고리즘은 출제에서 **제외**한다. 11주차는 출제 유형에 따로 나오지 않았지만 디스크 구조가 12주차 접근 시간 계산의 바탕이다.
- 주차 번호는 강의 자료를 다룬 주차를 기준으로 했다. 일부 문제 풀이 수업(예: 12-1강 물리 · 가상 메모리 풀이, 14-2강 RAID 풀이, 14-3강 파일 시스템 · RAID 풀이)은 해당 단원의 주차에 함께 정리했다.

## 문제 풀이 모음

- 시험 대비용으로 문제 · 풀이 · 풀이에 쓰는 개념을 유형별로 따로 모은 문서: [📝 시험 대비 문제 풀이](exam-review/README.md)

| 단원 | 풀이 노트 | 유형 |
|---|---|---|
| 캐시 | [3-2. 캐시 메모리](week03-computer-hardware/3-2-memory-cache.md#33-캐시-적중률과-평균-접근-시간) | 평균 접근 시간, 매핑 주소 분할 |
| 스케줄링 | [5-3. 스케줄링 예제 풀이](week05-process-scheduling/5-3-scheduling-exercises.md) | 간트 차트, 평균 반환 · 대기 시간 |
| 교착 상태 | [6-2. 은행가 알고리즘 예제 풀이](week06-deadlock/6-2-bankers-algorithm.md) | 안전 순서와 개수, 자원 요청 승인 |
| 동기화 | [8-2. 임계 구역 해결 방법](week08-process-synchronization/8-2-critical-section-solutions.md) | 코드가 어떤 조건을 깨는지 판단 |
| 물리 메모리 | [9-3. 물리 메모리 예제 풀이](week09-physical-memory/9-3-physical-memory-exercises.md) | 주소 변환, 프레임 · 비트 수, 페이지 테이블 크기, 적합 전략 |
| 가상 메모리 | [10-4. 가상 메모리 예제 풀이](week10-virtual-memory/10-4-virtual-memory-exercises.md) | 2단계 페이지 테이블, TLB, 페이지 교체 6종 |
| 디스크 | [12-1](week12-disk-scheduling/12-1-disk-access-time.md) · [12-2](week12-disk-scheduling/12-2-disk-scheduling.md) | 접근 시간, 헤드 이동 거리 |
| RAID | [13-2. RAID 예제 풀이](week13-raid/13-2-raid-exercises.md) · [14-3](week14-file-system/14-3-file-system-raid-exercises.md#3-raid-문제) | 모드별 용량, 고장 허용성, 저장 효율, RAID 10 vs 01, XOR 복구 |
| 파일 시스템 | [14-3. 파일 시스템 · RAID 문제 풀이](week14-file-system/14-3-file-system-raid-exercises.md) | 블록 수 · 내부 단편화, 비트맵, i-node 최대 블록, 블록 번호, O/X, chmod |

## 과제

| 과제 | 내용 | 관련 주차 |
|---|---|---|
| #1 운영체제 개론 조사 보고서 | 운영체제의 정의 · 목적 · 구조와 프로세스 · 메모리 · 입출력장치 · 저장장치 · 파일 시스템 조사 → [hw01](assignment/hw01/README.md) | 2 |
| #2 운영체제 및 실시간 프로세스 정보 모니터 | `psutil`로 OS · CPU · 메모리 · 디스크 정보와 실행 중인 프로세스를 실시간으로 보여 주는 Python GUI(백그라운드 스레드 수집) → [hw02-os-process-info](assignment/hw02-os-process-info/README.md) | 4 |
| #3 CPU 스케줄링 알고리즘 구현 | FCFS · SJF · HRN · RR · SRT를 수행하여 간트 차트와 대기 · 반환 시간을 출력하는 Java 프로그램(GUI · 콘솔) → [hw03-cpu-scheduling](assignment/hw03-cpu-scheduling/README.md) | 5 |
| #4 페이지 교체 알고리즘 구현 | FIFO · OPT · LRU · LFU · Clock(+ 2차 기회)의 페이지 적중 · 폴트 개수와 차트를 출력하는 Python 프로그램(GUI · 콘솔), 강의 예제 · 온라인 문제 정답 검증 테스트 포함 → [hw04-page-fault](assignment/hw04-page-fault/README.md) | 10 |
| #5 디스크 스케줄링 알고리즘 구현 | FCFS · SSTF · SCAN · LOOK · C-SCAN · C-LOOK의 헤드 이동 과정과 총 이동 거리를 출력하는 Python 프로그램(GUI · 콘솔), 강의 예제 검증 테스트 포함 → [hw05-disk-scheduling](assignment/hw05-disk-scheduling/README.md) | 12 |

## 📁 구조

```
operating-systems/
├── README.md                   과목 가이드 (이 문서)
├── exam-review/                시험 대비 문제 풀이 (유형별 개념 · 문제 · 풀이)
├── week02-os-introduction/
│   ├── README.md               주차 가이드 (노트 목록, 핵심 정리)
│   └── 2-1-....md              노트 (차시 단위)
├── ...
└── assignment/                 과제 코드
```

- 그림은 Mermaid 다이어그램과 텍스트 도식으로 그렸다. Mermaid는 GitHub에서 바로 렌더링된다.

---

[🏠 컴퓨터 시스템](../README.md)
