# 기말고사 이후 범위 (8.7, Chapter 9\~11)

[🏠 논리회로](../README.md) · **기말고사 이후 범위** · 📑 [8-7](8-7-flipflop-characteristics.md)

다음: [8-7. 플립플롭의 동작 특성 (8.7) ▶](8-7-flipflop-characteristics.md)

수업에서 다루지 않은 교재 뒷부분을 정리했다. 플립플롭의 동작 특성(8.7)과, 플립플롭을 이용하는 순서논리회로의 해석 · 설계(Chapter 9), 카운터와 레지스터(Chapter 10), 메모리(Chapter 11)를 다룬다. 14주차까지 배운 플립플롭이 실제 회로에서 어떻게 쓰이는지 이어지는 내용이다.

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용 |
| ⚠ **주의** | 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |

## 목차

| 범위 | 노트 | 주요 내용 |
|---|---|---|
| 8.7 | [플립플롭의 동작 특성](8-7-flipflop-characteristics.md) | 전파 지연(t<sub>PLH</sub>, t<sub>PHL</sub>), 설정 · 유지 시간, 펄스 폭, 최대 클록 주파수, 전력 소모, 7474 · 74112 특성표 |
| Ch.9 | [동기 순서논리회로](ch09-sequential-circuits/README.md) | 무어 · 밀리 머신, 상태표 · 상태도 · 상태 방정식, 여기표, 설계 8단계, 미사용 상태와 Lockout |
| Ch.10 | [카운터와 레지스터](ch10-counters-and-registers/README.md) | 비동기식(리플) · 동기식 카운터, m진 카운터와 IC, 레지스터 4종과 시프트 연산, 링 · 존슨 카운터 |
| Ch.11 | [메모리](ch11-memory/README.md) | MAR · MBR, ROM(디코더 + OR), SRAM · DRAM, 플래시(NAND · NOR, SLC \~ QLC), 메모리 확장 |

## 흐름

```mermaid
flowchart LR
    FF["플립플롭<br/>(13 · 14주차, 8.7)"] --> SEQ["순서논리회로<br/>해석 · 설계 (Ch.9)"]
    SEQ --> CNT["카운터<br/>(Ch.10)"]
    FF --> REG["레지스터<br/>(Ch.10)"]
    FF --> MEM["SRAM 셀<br/>(Ch.11)"]
    DEC["디코더 (11주차)"] --> MEM
```

- 8.7의 설정 · 유지 시간과 최대 클록 주파수는 Ch.10 카운터의 동작 속도 계산으로 이어진다.
- Ch.9의 여기표와 설계 과정은 Ch.10의 동기식 카운터 설계에 그대로 쓰인다.
- Ch.11의 ROM은 [11주차 디코더](../week11-decoders-and-encoders/11-1-decoders.md)와 OR 게이트, SRAM은 [13주차 래치](../week13-latches-sr-d-flipflops/13-1-sr-latches.md)로 만든다.

---

[🏠 논리회로](../README.md) · **기말고사 이후 범위** · 📑 [8-7](8-7-flipflop-characteristics.md)

다음: [8-7. 플립플롭의 동작 특성 (8.7) ▶](8-7-flipflop-characteristics.md)
