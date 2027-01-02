# 컴퓨터구조 (GA1005)

[🏠 컴퓨터공학](../README.md)

2026학년도 1학기 컴퓨터구조(GA1005, 이해연 교수) 정리본이다. 1\~14주차 교안과 수업 문제 풀이, 기말 대비 49문제, 과제를 통합하였다. 교안의 그림과 풀이 도식을 SVG 457장으로 그려 본문의 해당 설명 옆에 두었다.

> **교재**: 개발자를 위한 컴퓨터구조 (강의 자료) · 부교재 『컴퓨터구조와 원리 3.0』 (신종홍, 한빛아카데미), 『최신 컴퓨터구조』 (임석구 · 홍경호, 한빛아카데미)

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 개념, 교안의 오류, 해석에 따라 답이 달라지는 부분 |
| ★ | 시험 출제 예상, 핵심 개념 |
| ⚡ | 문제를 빠르게 푸는 방법 |
| 💡 **참고** | 보충 설명, 다른 과목과의 연계 |

## 주차별 정리

| 주차 | 주제 | 주요 내용 | 문제 | 시험 범위 |
|---|---|---|---|:-:|
| 0 | [강의 소개](week00-course-introduction/README.md) | 평가 기준, 일정, 시험 범위 | — | — |
| 1 | [컴퓨터구조 개요](week01-overview/README.md) | 구성 요소, 기억장치 계층, 시스템 버스 | [시험문제](week01-overview/README.md#7-시험문제-컴퓨터구조-개요) | 중간 |
| 2 | [데이터 표현 1](week02-data-representation-1/README.md) | 2 · 8 · 10 · 16진수의 변환, MSB와 LSB | [연습문제](week02-data-representation-1/practice.md) | 중간 |
| 3 | [데이터 표현 2](week03-data-representation-2/README.md) | 음수, IEEE 754, ASCII와 UTF-8, 산술 · 비트 연산 | [연습문제](week03-data-representation-2/practice.md) | 중간 |
| 4 | [논리 게이트](week04-logic-gates/README.md) | 게이트 7종, 집적회로, 범용 게이트 | [연습문제](week04-logic-gates/practice.md) | 중간 |
| 5 | [부울대수와 카르노 맵](week05-boolean-algebra/README.md) | 기본 법칙, SOP와 POS, 카르노 맵 간소화 | [연습문제](week05-boolean-algebra/practice.md) | 중간 |
| 6 | [논리회로](week06-logic-circuits/README.md) | 가감산기, 인코더 · 디코더, MUX · DEMUX, 플립플롭 | [시험문제](week06-logic-circuits/practice.md) | 중간 |
| 7 | [중앙처리장치](week07-cpu/README.md) | ALU, 레지스터, 명령어 사이클, 파이프라인, 엔디언 | [객관식 16문제](week07-cpu/practice.md) | 중간 |
| 9 | [주기억장치](week09-main-memory/README.md) | 성능 기준, RAM과 ROM, 칩의 직렬 · 병렬 연결 | [연습문제](week09-main-memory/practice.md) | 기말 |
| 10 | [캐시 기억장치](week10-cache-memory/README.md) | 평균 접근 시간, 매핑, 교체 알고리즘, 쓰기 정책 | [연습문제](week10-cache-memory/practice.md) | 기말 |
| 11 | [보조기억장치](week11-secondary-storage-1/README.md) | HDD, 디스크 스케줄링, 광학 · 반도체 저장장치, RAID | [캐시 적중률](week11-secondary-storage-1/cache-practice.md), [시험문제](week11-secondary-storage-1/practice.md) | 기말 |
| 12 | [하드디스크 계산](week12-secondary-storage-2/README.md) | 용량, 전송 속도, 접근 시간 | 본문 | 기말 |
| 13 | [입출력장치](week13-io-devices/README.md) | 입출력 모듈, 주소 지정, 인터럽트와 DMA | [디스크 문제](week13-io-devices/practice.md), [시험문제](week13-io-devices/exam-questions.md) | 기말 |
| 14 | [중앙처리장치 명령어](week14-cpu-instructions/README.md) | 명령어 형식, 주소 지정 방식, 오퍼랜드 수, 병렬 처리 | [연습문제](week14-cpu-instructions/practice.md), [시험문제](week14-cpu-instructions/exam-questions.md) | 기말 |

> 💡 **주차 구성**: 번호는 실제 수업의 주차를 따른다. 8주차는 중간고사이다.

## 과제

| 과제 | 내용 |
|---|---|
| [캐시 적중률 시뮬레이터](assignments/hw-cache-simulator/README.md) | 직접 매핑, FIFO, LRU, LFU의 추적과 적중률 그래프 (Python, tkinter) |
| [컴퓨터 하드웨어 정보 출력](assignments/hw-hardware-info/README.md) | CPU · 메모리 · 디스크 · 네트워크의 정보와 실시간 사용률 (Python, psutil) |
| [데이터 표현 퀴즈](week03-data-representation-2/practice.md) | 음수, 실수, 문자 코드, 비트 연산 |
| [캐시 적중률 추적](week11-secondary-storage-1/cache-practice.md) | 블록 20회 요청에 대한 여섯 가지 방식의 추적 |

---

## 기말 대비 49문제 색인

| 번호 | 유형 | 풀이 |
|:-:|---|---|
| 1 \~ 4 | 사이클 시간, 기억장치 용량, 칩의 직렬 · 병렬 연결 | [9주차](week09-main-memory/practice.md) |
| 5 \~ 13 | 적중률, 다단계 캐시의 평균 접근 시간 | [10주차](week10-cache-memory/practice.md#1-평균-접근-시간) |
| 14 \~ 18 | 매핑과 교체 알고리즘의 추적 (10회 요청) | [10주차](week10-cache-memory/practice.md) |
| 19 | 매핑과 교체 알고리즘의 추적 (20회 요청) | [11주차](week11-secondary-storage-1/cache-practice.md) |
| 20 \~ 36 | 디스크의 용량과 접근 시간 | [12주차](week12-secondary-storage-2/README.md) |
| 37 \~ 42 | 디스크 스케줄링의 이동 거리 | [13주차](week13-io-devices/practice.md) |
| 43 \~ 44 | 0주소 명령어의 스택 계산 | [14주차](week14-cpu-instructions/practice.md) |
| 45 \~ 47 | 명령어의 길이, 메모리 접근 횟수 | [14주차](week14-cpu-instructions/practice.md) |
| 48 \~ 49 | 주소 지정 방식별 레지스터 값과 유효 주소 | [14주차](week14-cpu-instructions/practice.md) |

## 계산 공식

| 구하는 값 | 공식 |
|---|---|
| 기억장치 용량 (주소 n비트, 데이터 m비트) | 2ⁿ × m비트 |
| 평균 접근 시간 | T_c + (1 − H) × T_m. 여러 단계이면 가장 아래부터 계산한다. |
| 1회전 시간 / 평균 회전 지연 | 60,000 ÷ rpm / 그 절반 (ms) |
| 임의 블록 n개 | (탐색 + 회전 지연 + 전송) × n |
| 연속 블록 n개 | 탐색 + 회전 지연 + 전송 × n |
| 파이프라인 (k단계, 명령어 n개) | k + (n − 1)클록, 순차 실행은 k × n클록 |
| 메모리 접근 횟수 | 인출 1 + 오퍼랜드 수 × (즉치 0, 직접 1, 간접 2) |

## 한눈에 보기

```mermaid
flowchart TD
    A["개요<br/>1주차: 구성 요소, 버스"] --> B["데이터 표현<br/>2 ~ 3주차: 진수, 음수, 실수, 문자"]
    B --> C["논리 게이트와 부울대수<br/>4 ~ 5주차"]
    C --> D["논리회로<br/>6주차: 가산기, MUX, 플립플롭"]
    D --> E["중앙처리장치<br/>7주차: ALU, 레지스터, 명령어 사이클"]
    E --> F["기억장치 계층<br/>9주차: 주기억장치<br/>10주차: 캐시<br/>11 ~ 12주차: 보조기억장치"]
    F --> G["입출력장치<br/>13주차: 모듈, 인터럽트, DMA"]
    E --> H["명령어<br/>14주차: 형식, 주소 지정"]
```

## 다른 과목과의 연계

| 이 과목 | 연계 과목 |
|---|---|
| 게이트, 카르노 맵, 플립플롭 ([4](week04-logic-gates/README.md) \~ [6주차](week06-logic-circuits/README.md)) | [논리회로](../digital-logic/README.md): 게이트 특성, 조합 · 순차 회로 설계 |
| 페이지 교체, 가상 메모리, 디스크 스케줄링, 인터럽트 ([9](week09-main-memory/README.md) \~ [13주차](week13-io-devices/README.md)) | [운영체제](../operating-systems/README.md): 메모리 관리, 저장장치 |
| 블록 단위 접근 ([12주차](week12-secondary-storage-2/README.md)) | [자료구조](../data-structures/README.md): B 트리, 외부 정렬 |

---

[🏠 컴퓨터공학](../README.md)
