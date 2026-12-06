# 논리회로 (GA1003)

[🏠 컴퓨터 시스템](../README.md)

2026학년도 2학기 논리회로 정리본이다. 교재의 본문, 예제, 연습문제, 기출문제를 장 · 절 순서대로 정리했다. 연습문제와 기출문제는 각 장의 마지막 주차에 모았고, 간소화 · 설계 문제의 답은 진리표로 다시 확인했다.

## 표시

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용 |
| ⚠ **주의** | 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명, 다른 과목과의 연결 |

## 주차별 정리

| 주차 | 주제 | 노트 | 시험 범위 |
|---|---|---|---|
| 1 | [들어가기 (Chapter 1)](week01-digital-overview/README.md) | 아날로그 · 디지털, 전압 레벨, 비트 · 바이트 · 워드, SI · IEC 단위, 펄스 파형과 듀티 사이클, IC 패키지 · 집적도, ADC(표본화 · 양자화 · 부호화) · DAC | 중간 |
| 2 | [수의 체계 (Chapter 2)](week02-number-systems/README.md) | 2 · 8 · 16진수, 진법 변환, 부호와 절댓값 · 1의 보수 · 2의 보수, 부호 확장, 오버플로, IEEE 754 부동소수점 | 중간 |
| 3 | [디지털 코드 (Chapter 3)](week03-digital-codes/README.md) | BCD · 3초과 · 그레이 코드, 가중치 · 비가중치 코드, 패리티 · 병렬 패리티 · 해밍 코드, ASCII · EBCDIC · 유니코드 · 한글 코드 | 중간 |
| 4 | [논리 게이트 (Chapter 4.1\~4.8)](week04-logic-gates/README.md) | 정논리 · 부논리, NOT · 버퍼 · 3상태 버퍼, AND · OR · NAND · NOR · XOR · XNOR, IC 칩, 비트 연산 | 중간 |
| 5 | [게이트의 전기적 특성 (Chapter 4.9)](week05-gate-characteristics/README.md) | 전파 지연, 전력 소모, 잡음 여유도, 팬-아웃, 싱크 · 소스 전류, 풀-업 · 풀-다운 저항, TTL vs CMOS | 중간 |
| 6 | [불 대수 (Chapter 5.1\~5.5)](week06-boolean-algebra/README.md) | 불 대수 법칙, 드모르간 · 흡수 · 합의의 정리, 쌍대성, 회로 ↔ 논리식, SOP · POS, 최소항 · 최대항 | 중간 |
| 8 | [논리식의 간소화와 카르노 맵 (Chapter 5.6, 6.1\~6.4)](week08-karnaugh-map-basics/README.md) | 불 대수 간소화, 2 · 3 · 4변수 카르노 맵, 묶음 규칙, 무관항, 선택적 카르노 맵 | 기말 |
| 9 | [카르노 맵 응용과 게이트 변환 (Chapter 6.5\~6.8)](week09-kmap-and-gate-conversion/README.md) | 논리식의 카르노 맵, 5 · 6변수 카르노 맵, NAND-NAND · NOR-NOR 변환, XOR · XNOR 회로 | 기말 |
| 10 | [가산기와 비교기 (Chapter 7.1\~7.2)](week10-arithmetic-circuits/README.md) | 조합논리회로, 반가산기 · 전가산기, 병렬 가감산기, 리플 캐리, BCD 가산기, 비교기와 IC 7485 | 기말 |
| 11 | [디코더와 인코더 (Chapter 7.3\~7.4)](week11-decoders-and-encoders/README.md) | 디코더(74138 · 74154), BCD-7-세그먼트 디코더(7447), 인코더, 우선순위 인코더(74148 · 74147) | 기말 |
| 12 | [멀티플렉서와 코드 회로 (Chapter 7.5\~7.8)](week12-mux-and-code-circuits/README.md) | 멀티플렉서와 MUX로 함수 구현, 디멀티플렉서, 코드 변환기, 패리티 발생기 · 검출기(74280) | 기말 |
| 13 | [래치와 SR · D 플립플롭 (Chapter 8.1\~8.3)](week13-latches-sr-d-flipflops/README.md) | 순서논리회로, NOR · NAND SR 래치, 게이티드 · 에지 트리거, 특성표 · 특성 방정식, D 플립플롭 | 기말 |
| 14 | [JK · T 플립플롭과 비동기 입력 (Chapter 8.4\~8.6)](week14-jk-t-flipflops-async/README.md) | JK 플립플롭과 토글, 주종형과 레이스, T 플립플롭과 주파수 분할, PR̅ · CLR̅ | 기말 |
| - | [기말고사 이후 범위 (8.7, Chapter 9\~11)](extra/README.md) | 플립플롭 동작 특성, 동기 순서논리회로 해석 · 설계, 카운터 · 레지스터, 메모리(ROM · RAM · 플래시) | - |

- 7주차는 중간고사이다. 중간고사 범위는 Chapter 5의 5.5까지, 기말고사 범위는 5.6부터 8.6까지이다.
- 수업에서 다루지 않은 8.7과 Chapter 9\~11은 [extra](extra/README.md)에 정리했다.

## 연습문제 · 기출문제

| 장 | 노트 | 문항 |
|---|---|---|
| Chapter 1 | [1-6](week01-digital-overview/1-6-exercises.md) | 연습 15, 기출 34 |
| Chapter 2 | [2-5](week02-number-systems/2-5-exercises.md) | 연습 20, 기출 90 |
| Chapter 3 | [3-4](week03-digital-codes/3-4-exercises.md) | 연습 16, 기출 103 |
| Chapter 4 | [5-4](week05-gate-characteristics/5-4-exercises.md) | 연습 22, 기출 95 |
| Chapter 5 | [8-4](week08-karnaugh-map-basics/8-4-ch5-exercises.md) | 연습 23, 기출 120 |
| Chapter 6 | [9-5](week09-kmap-and-gate-conversion/9-5-ch6-exercises.md) | 연습 20, 기출 94 |
| Chapter 7 | [12-5](week12-mux-and-code-circuits/12-5-ch7-exercises.md) | 연습 34, 기출 125 |
| Chapter 8 | [14-4](week14-jk-t-flipflops-async/14-4-ch8-exercises.md) | 연습 23, 기출 110 |
| Chapter 9 | [9-5](extra/ch09-sequential-circuits/9-5-ch9-exercises.md) | 연습 22, 기출 31 |
| Chapter 10 | [10-5](extra/ch10-counters-and-registers/10-5-ch10-exercises.md) | 연습 25, 기출 113 |
| Chapter 11 | [11-6](extra/ch11-memory/11-6-ch11-exercises.md) | 연습 11, 기출 75 |

## 한눈에 보기

```mermaid
flowchart TD
    A["수와 코드<br/>(1 ~ 3주차)"] --> B["논리 게이트<br/>(4 ~ 5주차)"]
    B --> C["불 대수 · 카르노 맵<br/>(6 ~ 9주차)"]
    C --> D["조합논리회로<br/>가산기 · 디코더 · MUX (10 ~ 12주차)"]
    D --> E["순서논리회로의 기억 소자<br/>래치 · 플립플롭 (13 ~ 14주차)"]
    E --> F["순서논리회로 설계 · 카운터 · 레지스터 · 메모리<br/>(extra)"]
```

## 📁 구조

```
digital-logic/
├── README.md                     과목 가이드 (이 문서)
├── week01-digital-overview/
│   ├── README.md                 주차 가이드 (노트 목록, 핵심 정리)
│   ├── 1-1-....md                노트 (절 단위)
│   └── 1-6-exercises.md          연습문제 · 기출문제
├── ...
└── extra/                        기말고사 이후 범위
    ├── README.md
    ├── 8-7-flipflop-characteristics.md
    ├── ch09-sequential-circuits/
    ├── ch10-counters-and-registers/
    └── ch11-memory/
```

- 회로와 파형은 Mermaid 다이어그램과 텍스트 그림으로 그렸다. Mermaid는 GitHub에서 바로 렌더링된다.
- 다른 과목과 닿는 내용(자바의 자료형 · 비트 연산, 컴퓨터네트워크의 패리티 · 다중화, 운영체제의 레지스터 · 버스 · 캐시 · RAID)은 본문에 링크로 이어 두었다.
