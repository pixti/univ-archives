# 논리회로 (GA1003)

[🏠 컴퓨터 시스템](../README.md)

2026학년도 2학기 논리회로 정리본이다. 교재의 본문, 예제, 연습문제, 기출문제를 장 · 절 순서대로 정리했다. 연습문제와 기출문제는 관련 개념 노트의 끝에 실었다.

## 📝 시험 대비: [전 범위 핵심 총정리](exam-review.md)

중간(1\~6주차) · 기말(8\~14주차) · extra 범위의 핵심 공식, 불 대수 법칙, 카르노 맵 규칙, 대표 74xx IC 칩 일람, SR · D · JK · T 플립플롭 특성표 · 특성방정식 · 여기표 비교와 시험 직전 함정 체크리스트를 한 문서에 모았다.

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

교재의 연습문제와 기출문제를 장 끝에 따로 모으지 않고, 각 문제를 푸는 데 필요한 개념을 마지막으로 다루는 노트의 끝에 실었다. 여러 개념이 섞인 문제는 뒤의 개념까지 배운 노트에 있다. 간소화 · 설계 문제의 답은 진리표로 다시 확인했다.

| 주차 | 문제가 있는 노트 | 연습 | 기출 |
|---|---|--:|--:|
| 1주차 | [1-1](week01-digital-overview/1-1-digital-and-analog.md#연습문제) · [1-2](week01-digital-overview/1-2-digital-information.md#연습문제) · [1-3](week01-digital-overview/1-3-pulse-waveforms.md#연습문제) · [1-4](week01-digital-overview/1-4-digital-ic.md#기출문제) · [1-5](week01-digital-overview/1-5-adc-and-dac.md#연습문제) | 15 | 34 |
| 2주차 | [2-1](week02-number-systems/2-1-number-bases.md#연습문제) · [2-2](week02-number-systems/2-2-base-conversion.md#연습문제) · [2-3](week02-number-systems/2-3-binary-arithmetic-complements.md#연습문제) · [2-4](week02-number-systems/2-4-floating-point.md#연습문제) | 20 | 90 |
| 3주차 | [3-1](week03-digital-codes/3-1-numeric-codes.md#연습문제) · [3-2](week03-digital-codes/3-2-error-detection-codes.md#연습문제) · [3-3](week03-digital-codes/3-3-character-codes.md#연습문제) | 16 | 115 |
| 4주차 | [4-1](week04-logic-gates/4-1-logic-levels.md#기출문제) · [4-2](week04-logic-gates/4-2-basic-gates.md#연습문제) · [4-3](week04-logic-gates/4-3-universal-gates.md#연습문제) · [4-4](week04-logic-gates/4-4-exclusive-gates.md#연습문제) | 15 | 118 |
| 5주차 | [5-1](week05-gate-characteristics/5-1-timing-power-noise.md#연습문제) · [5-2](week05-gate-characteristics/5-2-fan-current-resistors.md#연습문제) · [5-3](week05-gate-characteristics/5-3-ic-families.md#기출문제) | 7 | 8 |
| 6주차 | [6-2](week06-boolean-algebra/6-2-boolean-laws.md#연습문제) · [6-3](week06-boolean-algebra/6-3-circuit-expression-conversion.md#연습문제) · [6-4](week06-boolean-algebra/6-4-sop-and-pos.md#연습문제) | 16 | 99 |
| 8주차 | [8-1](week08-karnaugh-map-basics/8-1-boolean-simplification.md#연습문제) · [8-2](week08-karnaugh-map-basics/8-2-kmap-2-3-4-variables.md#연습문제) · [8-3](week08-karnaugh-map-basics/8-3-dont-care-kmap.md#연습문제) | 14 | 120 |
| 9주차 | [9-1](week09-kmap-and-gate-conversion/9-1-kmap-from-expressions.md#연습문제) · [9-2](week09-kmap-and-gate-conversion/9-2-kmap-5-6-variables.md#연습문제) · [9-3](week09-kmap-and-gate-conversion/9-3-nand-nor-conversion.md#연습문제) · [9-4](week09-kmap-and-gate-conversion/9-4-xor-xnor-circuits.md#연습문제) | 13 | 47 |
| 10주차 | [10-1](week10-arithmetic-circuits/10-1-half-and-full-adders.md#연습문제) · [10-2](week10-arithmetic-circuits/10-2-parallel-and-bcd-adders.md#연습문제) · [10-3](week10-arithmetic-circuits/10-3-comparators.md#연습문제) | 3 | 79 |
| 11주차 | [11-1](week11-decoders-and-encoders/11-1-decoders.md#연습문제) · [11-2](week11-decoders-and-encoders/11-2-bcd-to-7segment.md#연습문제) · [11-3](week11-decoders-and-encoders/11-3-encoders.md#연습문제) | 13 | 51 |
| 12주차 | [12-1](week12-mux-and-code-circuits/12-1-multiplexers.md#연습문제) · [12-2](week12-mux-and-code-circuits/12-2-demultiplexers.md#기출문제) · [12-3](week12-mux-and-code-circuits/12-3-code-converters.md#연습문제) · [12-4](week12-mux-and-code-circuits/12-4-parity-generator-checker.md#연습문제) | 18 | 46 |
| 13주차 | [13-1](week13-latches-sr-d-flipflops/13-1-sr-latches.md#연습문제) · [13-2](week13-latches-sr-d-flipflops/13-2-sr-flipflop.md#연습문제) · [13-3](week13-latches-sr-d-flipflops/13-3-d-flipflop.md#연습문제) | 8 | 46 |
| 14주차 | [14-1](week14-jk-t-flipflops-async/14-1-jk-flipflop.md#연습문제) · [14-2](week14-jk-t-flipflops-async/14-2-t-flipflop.md#연습문제) · [14-3](week14-jk-t-flipflops-async/14-3-asynchronous-inputs.md#연습문제) | 11 | 86 |
| extra | [8-7](extra/8-7-flipflop-characteristics.md#연습문제) · [9-1](extra/ch09-sequential-circuits/9-1-sequential-circuit-analysis.md#연습문제) · [9-2](extra/ch09-sequential-circuits/9-2-excitation-tables.md#기출문제) · [9-3](extra/ch09-sequential-circuits/9-3-sequential-circuit-design.md#연습문제) · [9-4](extra/ch09-sequential-circuits/9-4-unused-states-and-equations.md#연습문제) · [10-1](extra/ch10-counters-and-registers/10-1-asynchronous-counters.md#연습문제) · [10-2](extra/ch10-counters-and-registers/10-2-synchronous-counters.md#연습문제) · [10-3](extra/ch10-counters-and-registers/10-3-registers.md#연습문제) · [10-4](extra/ch10-counters-and-registers/10-4-shift-register-counters.md#연습문제) · [11-1](extra/ch11-memory/11-1-memory-overview.md#연습문제) · [11-2](extra/ch11-memory/11-2-rom.md#연습문제) · [11-3](extra/ch11-memory/11-3-ram.md#기출문제) · [11-4](extra/ch11-memory/11-4-flash-memory.md#연습문제) · [11-5](extra/ch11-memory/11-5-memory-expansion.md#연습문제) | 62 | 265 |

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
├── exam-review.md                시험 대비 핵심 총정리 (공식 · IC · 플립플롭 비교)
├── week01-digital-overview/
│   ├── README.md                 주차 가이드 (노트 목록, 핵심 정리)
│   ├── 1-1-....md                노트 (절 단위, 끝에 연습문제 · 기출문제)
├── ...
└── extra/                        기말고사 이후 범위
    ├── README.md
    ├── 8-7-flipflop-characteristics.md
    ├── ch09-sequential-circuits/
    ├── ch10-counters-and-registers/
    └── ch11-memory/
```

- 회로도, 파형, 카르노 맵, 비트 구성도 등은 SVG 그림으로 그려 각 주차 폴더의 `images/`에 두었다. 모바일에서도 깨지지 않고 확대해도 선명하다.
- 일부 흐름도는 Mermaid 다이어그램으로 그렸으며, GitHub에서 바로 렌더링된다.
- 다른 과목과 닿는 내용(자바의 자료형 · 비트 연산, 컴퓨터네트워크의 패리티 · 다중화, 운영체제의 레지스터 · 버스 · 캐시 · RAID)은 본문에 링크로 이어 두었다.

---

[🏠 컴퓨터 시스템](../README.md)
