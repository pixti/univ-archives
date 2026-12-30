# Week 5: 게이트의 전기적 특성 (Chapter 4.9)

[🏠 논리회로](../README.md) · **5주차 학습 가이드** · 📑 [5-1](5-1-timing-power-noise.md) · [5-2](5-2-fan-current-resistors.md) · [5-3](5-3-ic-families.md)

[◀ 4-4. XOR · XNOR 게이트 (4.7\~4.8)](../week04-logic-gates/4-4-exclusive-gates.md) · 다음: [5-1. 전파 지연 시간 · 전력 소모 · 잡음 여유도 (4.9.1\~4.9.3) ▶](5-1-timing-power-noise.md)

교재 Chapter 4의 4.9를 정리했다. 게이트를 평가하는 전기적 특성인 전파 지연 시간, 전력 소모, 잡음 여유도, 팬-인 · 팬-아웃과, 실제 회로에서 필요한 싱크 · 소스 전류, 풀-업 · 풀-다운 저항, TTL과 CMOS의 비교를 다룬다.

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 4.9.1\~3 | [전파 지연 시간 · 전력 소모 · 잡음 여유도](5-1-timing-power-noise.md) | IC의 발전, 게이트 평가 4요소, t<sub>PLH</sub> · t<sub>PHL</sub>, IC 계열별 특성표, P = V<sub>CC</sub> × I<sub>CC</sub>, V<sub>NH</sub> · V<sub>NL</sub> |
| 4.9.4\~6 | [팬-인 · 팬-아웃, 싱크 · 소스 전류, 풀-업 · 풀-다운 저항](5-2-fan-current-resistors.md) | 팬-아웃 계산(최악의 경우), LED 구동과 싱크 전류, 74LS06 · 07, 플로팅과 쇼트, 3\~10kΩ 저항 |
| 4.9.7 | [IC 계열별 특징](5-3-ic-families.md) | TTL(BJT) vs CMOS(FET), 74 · 54계열, LS · F · HC 타입, 특성 비교표 |

## 핵심 정리

```mermaid
flowchart LR
    G["게이트 평가"] --> D["전파 지연 시간<br/>속도"]
    G --> P["전력 소모<br/>P = V × I"]
    G --> N["잡음 여유도<br/>VNH, VNL"]
    G --> F["팬-아웃<br/>구동 능력"]
```

- **전파 지연 시간**
  - t<sub>PLH</sub>는 출력이 Low → High, t<sub>PHL</sub>는 High → Low로 바뀔 때의 지연이며, 평균 전파 지연 시간은 t<sub>pd</sub> = (t<sub>PLH</sub> + t<sub>PHL</sub>) / 2이다.
  - 입력 50% 지점부터 출력 50% 지점까지 잰다. 지연이 짧을수록 높은 주파수에서 동작한다.
- **전력 소모**
  - P<sub>CC</sub> = V<sub>CC</sub> × I<sub>CC</sub>이다.
- **잡음 여유도**
  - V<sub>NH</sub> = V<sub>OH</sub>(min) − V<sub>IH</sub>(min), V<sub>NL</sub> = V<sub>IL</sub>(max) − V<sub>OL</sub>(max)이다.
  - 클수록 잡음에 강하다. LS-TTL은 V<sub>NH</sub> = 0.7V, V<sub>NL</sub> = 0.3V이다.
- **팬-인 · 팬-아웃**
  - 팬-인은 한 게이트의 입력 수, 팬-아웃은 한 출력에 연결할 수 있는 입력 수이다.
  - 팬-아웃은 I<sub>OH</sub> / I<sub>IH</sub>와 I<sub>OL</sub> / I<sub>IL</sub> 중 작은 값이다.
- **싱크 · 소스 전류**
  - 싱크 전류는 출력으로 흘러 들어오고(출력 Low에서 동작), 소스 전류는 출력에서 흘러 나간다(출력 High에서 동작).
  - 74계열 TTL은 싱크 16mA, 소스 0.25mA까지이므로 LED는 싱크 전류로 켠다.
- **풀-업 · 풀-다운 저항**
  - 연결이 끊긴 입력은 플로팅되어 불안정하다. 전원에 직접 연결하면 쇼트가 날 수 있다.
  - 3\~10kΩ의 풀-업(전원 쪽) · 풀-다운(접지 쪽) 저항으로 입력 레벨을 정하고 회로를 보호한다.
- **TTL vs CMOS**
  - TTL은 빠르지만 전력 소모가 크고 잡음 여유도가 작다.
  - CMOS는 전력 소모가 작고 잡음 여유도가 크며 전원 범위가 넓고 집적하기 쉽지만, 정전기에 약하다.

---

[🏠 논리회로](../README.md) · **5주차 학습 가이드** · 📑 [5-1](5-1-timing-power-noise.md) · [5-2](5-2-fan-current-resistors.md) · [5-3](5-3-ic-families.md)

[◀ 4-4. XOR · XNOR 게이트 (4.7\~4.8)](../week04-logic-gates/4-4-exclusive-gates.md) · 다음: [5-1. 전파 지연 시간 · 전력 소모 · 잡음 여유도 (4.9.1\~4.9.3) ▶](5-1-timing-power-noise.md)
