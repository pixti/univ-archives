# 1-4. 디지털 집적회로 (1.4)

[🏠 1주차 학습 가이드](README.md) · [◀ 1-3. 펄스 파형](1-3-pulse-waveforms.md) · 다음: [1-5. ADC와 DAC ▶](1-5-adc-and-dac.md)

---

디지털 정보를 처리하는 디지털 시스템의 하드웨어를 **디지털 회로**라 한다. 디지털 회로는 2진 상태와 회로를 구성하는 논리에 따라 2진 출력 신호를 만들며, 그 반응이 내부 회로의 논리에 의존하므로 **논리회로**라고도 한다. 이 노트에서는 디지털 하드웨어, 디지털 회로, 논리회로를 같은 뜻으로 쓴다.

- 1960년대의 논리회로는 저항, 다이오드, 트랜지스터 같은 부피가 큰 개별 부품으로 만들었다.
- **집적회로**(IC: Integrated Circuit) 기술이 발전하면서 여러 트랜지스터를 칩(chip) 하나에 통합할 수 있게 되었다.
- 집적회로는 작은 **실리콘**(silicon) 칩 위에 저항, 커패시터, 다이오드, 트랜지스터 등을 여러 단계의 공정으로 만들어 내부에서 서로 연결한 것이다. 칩은 세라믹이나 플라스틱 기판에 부착하고 외부 핀(pin)에 연결한다. 핀 수는 적게는 14개, 많게는 100개 이상이다.

---

## 1. IC 패키지

IC 패키지는 PCB(Printed Circuit Board)에 장착하는 방법에 따라 두 가지로 나뉜다.

| 구분 | 장착 방법 | 종류 |
|---|---|---|
| **삽입 장착형**(through-hole mounted) | PCB의 구멍에 핀을 끼우고 뒷면 도체에 납땜한다. | **DIP**(Dual-In-line Package) |
| **표면 실장형**(SMD: Surface-Mounted Device) | PCB 표면의 금속 처리된 곳에 직접 납땜한다. | **SOIC**(Small Outline IC), **QFP**(Quad Flat Package), **PLCC**(Plastic Leaded Chip Carrier) |

| 패키지 | 특징 |
|---|---|
| **DIP** | 1965년 개발 후 1980년대까지 IC 패키지의 주류였다. 지금도 범용 로직, EEPROM 등에 쓰인다. 세라믹 DIP는 CerDIP(서딥), 플라스틱 DIP는 PDIP(피딥)라 한다. |

![DIP 패키지 7400의 핀 배치: 1~7번은 아래쪽 왼쪽에서 오른쪽, 8~14번은 위쪽 오른쪽에서 왼쪽, 7번 GND, 14번 Vcc](images/1-4-dip-7400-pinout.svg)
| **SOP**(Small Outline Package) | DIP의 리드 간격을 절반으로 줄이고, 리드를 표면 실장용으로 바깥쪽으로 구부렸다. 미국에서는 SOIC라 부른다. |
| **QFP** | 패키지의 4방향으로 리드 핀을 냈다. |
| **PLCC** | QFP처럼 4변에 리드가 있으며, 리드 끝이 J자 모양으로 안쪽으로 구부러져 있다. |

- SMD는 DIP보다 크기를 약 70%, 무게를 약 90% 줄였고 PCB 제조 비용도 크게 낮췄다. 다만 크기가 작아 제거할 때 특별한 도구와 기술이 필요하다.
- 1990년대에는 트랜지스터 수백만 개를 집적한 **마이크로프로세서**가 등장했고, 지금은 수천만 개 이상을 집적한다.

---

## 2. 집적회로의 분류

### 집적도에 따른 분류

| 종류 | 소자 수 | 예 |
|---|--:|---|
| **SSI**(Small Scale IC, 소규모) | 100개 이하 | 기본 게이트, 플립플롭 |
| **MSI**(Medium Scale IC, 중규모) | 100\~1,000개 | 디코더, 인코더, 멀티플렉서, 디멀티플렉서, 카운터, 레지스터, 소형 기억장치 |
| **LSI**(Large Scale IC, 대규모) | 1,000\~10,000개 | 반도체 기억장치 칩, 휴대용 계산기 |
| **VLSI**(Very Large Scale IC, 초대규모) | 10,000\~1,000,000개 | 대용량 반도체 메모리, 1만 게이트 이상의 논리회로, 단일 칩 마이크로프로세서 |
| **ULSI**(Ultra Large Scale IC, 극초대규모) | 1,000,000개 이상 | 인텔 486, 펜티엄 |

- LSI와 VLSI의 개수는 "등가 게이트" 수로 센다.
- VLSI와 ULSI 사이의 정확한 구분은 모호하다.
- MSI에 속하는 디코더 · 멀티플렉서 등은 [11주차](../week11-decoders-and-encoders/README.md)와 [12주차](../week12-mux-and-code-circuits/README.md)에서 다룬다.

### 트랜지스터 기술에 따른 분류

모든 집적회로는 두 가지 트랜지스터 중 하나로 구현한다.

| 트랜지스터 | 논리 계열 |
|---|---|
| **바이폴라 접합 트랜지스터**(BJT: Bipolar Junction Transistor) | **TTL**(Transistor-Transistor Logic), **ECL**(Emitter-Coupled Logic). 이 중 TTL을 더 많이 쓴다. |
| **MOSFET**(Metal-Oxide Semiconductor Field-Effect Transistor) | **CMOS**(Complementary MOS), **NMOS**(N-channel MOS). 마이크로프로세서는 MOS 기술을 쓴다. |

- SSI와 MSI 회로에는 TTL과 CMOS를 모두 쓴다.
- LSI, VLSI, ULSI는 공간을 적게 차지하고 전력 소모가 적은 CMOS나 NMOS로 구현한다.
- 논리 계열별 전기적 특성 비교는 [5-3](../week05-gate-characteristics/5-3-ic-families.md)에서 다룬다.

---

## 기출문제

**19.** 집적회로와 가장 관계가 깊은 것은?

① 외부와의 연결 회로가 복잡하고 비경제적이다. \
② 제작한 시스템의 크기가 작아진다. \
③ 수명이 짧고, 고장률이 높아 신뢰성이 낮다. \
④ 동작 속도는 빠르지만 전력 소비가 많다.

<details><summary>정답과 풀이</summary>

**②** — 집적회로는 많은 소자를 칩 하나에 넣으므로 시스템이 작아진다. 외부 연결이 간단해지고, 신뢰성이 높으며, 전력 소비도 적다.

</details>

---

[🏠 1주차 학습 가이드](README.md) · [◀ 1-3. 펄스 파형](1-3-pulse-waveforms.md) · 다음: [1-5. ADC와 DAC ▶](1-5-adc-and-dac.md)
