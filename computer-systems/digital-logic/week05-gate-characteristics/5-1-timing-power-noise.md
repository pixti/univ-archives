# 5-1. 전파 지연 시간 · 전력 소모 · 잡음 여유도 (4.9.1\~4.9.3)

[🏠 5주차 학습 가이드](README.md) · 다음: [5-2. 팬-인 · 팬-아웃, 싱크 · 소스 전류, 풀-업 · 풀-다운 저항 ▶](5-2-fan-current-resistors.md)

---

## 0. IC의 발전과 논리 계열

컴퓨터와 디지털 공학의 기반인 IC(Integrated Circuit, 집적회로)는 기술적으로 다양하게 발전해 왔다. 1947년 트랜지스터(transistor: transfer-resistance)의 개발은 전기 · 전자 기술에 엄청난 발전을 가져왔고, 트랜지스터의 성공과 고체물리학의 발전은 IC의 기반이 되었다.

| 시기 | 집적도 |
|---|---|
| 1959년 | 첫 IC. 텍사스 인스트루먼트(Texas Instruments), 페어차일드 카메라(Fairchild Camera) 등이 만든 SSI(칩 하나에 게이트 약 10개) |
| 1965년 | 매년 2배 정도의 집적도 향상으로 MSI(게이트 약 100개) |
| 1971년 | 수천 개의 게이트로 이루어진 LSI |
| 현재 | 수십만 · 수백만 게이트의 VLSI와 ULSI |

[1-4](../week01-digital-overview/1-4-digital-ic.md#2-집적회로의-분류)에서 본 것처럼 IC는 재료에 따라 특성과 기능이 정해진다.

- 바이폴라 트랜지스터를 쓰는 소자: **TTL**(Transistor-Transistor Logic), **ECL**(Emitter-Coupled Logic)
- 전계 효과 트랜지스터(FET: Field Effect Transistor)나 유니폴라 트랜지스터를 쓰는 소자: **PMOS**(P-type MOS), **NMOS**(N-type MOS), **CMOS**(Complementary MOS)
- 이들은 전력 소모, 온도 등의 사용 환경에 따라 그룹으로 묶는다. 기본 게이트로 TTL 계열은 NAND, ECL 계열은 NOR, CMOS는 인버터를 쓴다.

게이트는 다음 **4가지 특성**으로 평가한다.

| 특성 | 의미 |
|---|---|
| **전파 지연 시간** | 신호가 입력되고 출력될 때까지의 시간. 게이트의 동작 속도를 나타낸다. |
| **전력 소모** | 게이트가 동작할 때 소모하는 전력량 |
| **잡음 여유도** | 데이터 값을 바꾸지 않는 범위에서 허용되는 최대 잡음 마진 |
| **팬-아웃** | 한 게이트의 출력이 정상적으로 동작하면서 연결될 수 있는 최대 입력 수 |

디지털 회로에는 높은 전압을 논리 1(true, on)로 나타내는 **정논리**와, 낮은 전압을 논리 1로 나타내는 **부논리**가 있다([4-1](../week04-logic-gates/4-1-logic-levels.md#2-정논리와-부논리)).

---

## 1. 전파 지연 시간

논리 게이트는 상태가 변할 때 약간의 시간이 걸린다. 이것을 **전파 지연 시간**(gate propagation delay time)이라 한다.

| 기호 | 의미 |
|---|---|
| **t<sub>PLH</sub>** | 출력이 **Low → High**(0 → 1)로 변할 때의 전파 지연 시간 |
| **t<sub>PHL</sub>** | 출력이 **High → Low**(1 → 0)로 변할 때의 전파 지연 시간 |

- ★ 둘 다 **입력이 50%가 될 때부터 출력이 50%가 될 때까지** 측정한다.
- 게이트마다, IC를 만드는 방법에 따라 조금씩 다르다.

![인버터의 전파 지연 시간 t_PHL과 t_PLH](images/5-1-propagation-delay.svg)

### 주요 디지털 IC 계열별 특성

| IC | t<sub>PLH</sub> max [ns] | t<sub>PHL</sub> max [ns] | V<sub>OH</sub> min [V] | V<sub>OL</sub> max [V] | V<sub>IH</sub> min [V] | V<sub>IL</sub> max [V] | I<sub>OH</sub> max [mA] | I<sub>OL</sub> max [mA] | I<sub>IH</sub> max [μA] | I<sub>IL</sub> max [mA] |
|---|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| 7400 | 22 | 15 | 2.4 | 0.4 | 2 | 0.8 | −0.4 | 16 | 40 | −1.6 |
| 74S00 | 4.5 | 5 | 2.7 | 0.5 | 2 | 0.8 | −1 | 20 | 50 | −2 |
| 74LS00 | 15 | 15 | 2.7 | 0.4 | 2 | 0.8 | −0.4 | 8 | 20 | −0.4 |
| 74ALS00 | 11 | 8 | 3 | 0.4 | 2 | 0.8 | −0.4 | 8 | 20 | −0.1 |
| 74F00 | 5 | 4.3 | 2.5 | 0.5 | 2 | 0.8 | −1 | 20 | 20 | −0.6 |
| 74HC00 | 23 | 23 | 3.84 | 0.33 | 3.15 | 0.9 | −4 | 4 | | |
| 74AC00 | 8 | 6.5 | 4.4 | 0.1 | 3.15 | 1.35 | −75 | 75 | | |
| 74ACT00 | 9 | 7 | 4.4 | 0.1 | 2 | 0.8 | −75 | 75 | | |

- V<sub>OH</sub> · V<sub>OL</sub>: 논리 레벨이 High · Low일 때의 **출력** 전압
- V<sub>IH</sub> · V<sub>IL</sub>: 논리 레벨이 High · Low일 때의 **입력** 전압
- I<sub>OH</sub>, I<sub>OL</sub>, I<sub>IH</sub>, I<sub>IL</sub>: 위와 같은 상황에서의 전류. 전류의 부호(−)는 칩 밖으로 흘러나가는 방향을 뜻한다.

> **예제 4-12.** 게이트 X의 t<sub>PLH</sub> = 5ns, t<sub>PHL</sub> = 4.5ns이고, 게이트 Y의 t<sub>PLH</sub> = 8ns, t<sub>PHL</sub> = 7.5ns이다. 각 게이트의 전파 지연 시간을 구하고, 어느 게이트가 더 높은 주파수에서 동작하는지 설명하라.
>
> - 게이트 X의 전파 지연 시간: 5ns + 4.5ns = **9.5ns**
> - 게이트 Y의 전파 지연 시간: 8ns + 7.5ns = **15.5ns**
>
> 동작 가능한 최대 주파수는 전파 지연 시간의 역수이다.
>
> - 게이트 X: 1 / 9.5ns = **105.26MHz**
> - 게이트 Y: 1 / 15.5ns = **64.52MHz**
>
> 따라서 지연이 짧은 **게이트 X**가 더 높은 주파수에서 동작한다.
>
> 💡 출력이 한 번 0 → 1, 한 번 1 → 0으로 바뀌어야 한 주기가 되므로 교재는 두 값을 더해 한 주기의 최소 시간으로 보았다. 문헌에 따라 두 값의 평균 (t<sub>PLH</sub> + t<sub>PHL</sub>) / 2를 전파 지연 시간 t<sub>pd</sub>로 쓰기도 한다.

---

## 2. 전력 소모

논리 장치(IC Chip)의 **전력 소모**(power dissipation)는 공급 전압(V<sub>CC</sub>)과 공급 전류(I<sub>CC</sub>)의 곱이다.

$$
P_{CC} = V_{CC} \times I_{CC}
$$

- 공급 전압과 공급 전류는 제조사와 IC마다 다르며, 공급사가 제공하는 **데이터시트**(datasheet)에 표시되어 있다.
- TTL 계열은 양 전원을 V<sub>CC</sub>(Collector Voltage), 음 전원을 GND(ground), 접지를 V<sub>EE</sub>(Emitter voltage)로 나타낸다.
- FET 기반 MOS IC는 V<sub>DD</sub>(Drain voltage)와 V<sub>SS</sub>(Source voltage)로 나타낸다.
- 보통 TTL IC의 양 전원은 V<sub>CC</sub>, 음 전원은 GND로 표시하고, 공급되는 전류를 I<sub>CC</sub>라 한다.

> **예제 4-13.** +5V DC에서 동작하고 평균 4mA가 흐르는 게이트의 전력 소모는?
>
> P = 5 × 4 × 10⁻³ W = 20 × 10⁻³ W = **20mW**

---

## 3. 잡음 여유도

**잡음 여유도**(noise margin)는 출력과 입력 사이에 존재하는 식별 전압의 차이로, 입력 신호에 어느 정도 잡음(noise)이 섞여도 신호를 식별할 수 있게 해 준다. 입력 전압의 잡음을 견디는 회로의 능력을 **잡음 면역**(immunity)이라 하고, 잡음 면역의 정도를 잡음 여유도라 한다.

★ 앞 게이트가 내보낸 **최악의 출력**과 뒤 게이트가 받아들이는 **최악의 입력** 사이의 여유이다.

$$
V_{NH} = V_{OH}(\min) - V_{IH}(\min), \qquad V_{NL} = V_{IL}(\max) - V_{OL}(\max)
$$

- V<sub>NH</sub>: High 레벨의 잡음 여유도(V<sub>Noise High</sub>)
- V<sub>NL</sub>: Low 레벨의 잡음 여유도(V<sub>Noise Low</sub>)

![LS-TTL의 출력 · 입력 전압 범위와 잡음 여유](images/5-1-noise-margin.svg)

- LS-TTL은 V<sub>NH</sub> = 2.7V − 2.0V = **0.7V**, V<sub>NL</sub> = 0.8V − 0.5V = **0.3V**이다.
- [1-2](../week01-digital-overview/1-2-digital-information.md#1-디지털-정보의-전압-레벨)에서 "입력 신호의 허용 범위가 출력 신호보다 넓은 이유는 잡음에 강하게 대응하기 위해서"라고 했던 그 차이가 바로 잡음 여유도이다.
- **전기적인 잡음**은 원치 않는 전기적 불규칙성 때문에 디지털 논리 레벨을 변화시키는 것이다. 게이트 A의 출력 V<sub>o</sub>에 잡음이 섞여 게이트 B의 입력 V<sub>i</sub>(X)가 들쭉날쭉해도, 그 변동이 잡음 여유도 안에 있으면 B는 원래의 깨끗한 펄스를 출력한다.

> **예제 4-14.** 74HC 계열 IC의 잡음 여유도를 구하라(V<sub>IH</sub>(min) = 3.15V, V<sub>IL</sub>(max) = 0.9V, V<sub>OH</sub>(min) = 3.84V, V<sub>OL</sub>(max) = 0.33V).
>
> - Low: V<sub>NL</sub> = V<sub>IL</sub>(max) − V<sub>OL</sub>(max) = 0.9V − 0.33V = **0.57V**
> - High: V<sub>NH</sub> = V<sub>OH</sub>(min) − V<sub>IH</sub>(min) = 3.84V − 3.15V = **0.69V**

> **예제 4-15.** 잡음이 많은 산업 환경에 가장 알맞은 게이트를 고르라.
>
> | 게이트 | V<sub>OH</sub>(min) | V<sub>OL</sub>(max) | V<sub>IH</sub>(min) | V<sub>IL</sub>(max) | V<sub>NL</sub> | V<sub>NH</sub> |
> |---|--:|--:|--:|--:|--:|--:|
> | A | 2.4V | 0.4V | 2.0V | 0.8V | 0.8 − 0.4 = 0.4V | 2.4 − 2.0 = 0.4V |
> | B | 3.5V | 0.2V | 2.5V | 0.6V | 0.6 − 0.2 = 0.4V | 3.5 − 2.5 = 1.0V |
> | C | 4.2V | 0.2V | 3.2V | 0.8V | 0.8 − 0.2 = **0.6V** | 4.2 − 3.2 = **1.0V** |
>
> 게이트 C가 Low 레벨에서 잡음 여유도가 가장 크고 High 레벨에서도 가장 크므로 **게이트 C**가 가장 적합하다.

---

## 연습문제

**19.** 그림의 회로에서 입력 A에 구형파를 인가하였을 경우 개략적인 출력 파형 F를 그려라. 단, NOT 게이트에서의 전파 지연은 펄스 폭에 비해 매우 작다고 가정한다.

① NOT 게이트에서의 전파 지연을 무시한 경우 \
② NOT 게이트에서의 전파 지연을 고려한 경우

![A와 NOT A를 OR하는 회로와 입력 구형파](images/ex5-19-or-glitch.svg)

<details><summary>풀이</summary>

- ① 전파 지연을 무시하면 F = A + A̅ = 1이므로 F는 **항상 1**이다.
- ② 전파 지연을 고려하면 A가 1 → 0으로 떨어지는 순간 A̅는 지연 시간 t<sub>pd</sub>만큼 늦게 0 → 1로 바뀐다([1. 전파 지연 시간](#1-전파-지연-시간)). 그 짧은 동안 두 입력이 모두 0이므로 **A의 하강 에지마다 폭이 t<sub>pd</sub>인 짧은 0 펄스**(글리치)가 나타난다.

![F = A + A̅의 출력 파형](images/ex5-19-or-glitch-ans.svg)

</details>

**20.** 그림의 회로에 대해 연습문제 19를 반복하라.

![A와 NOT A를 AND하는 회로와 입력 구형파](images/ex5-20-and-glitch.svg)

<details><summary>풀이</summary>

- ① 전파 지연을 무시하면 F = A · A̅ = 0이므로 **항상 0**이다.
- ② 전파 지연을 고려하면 A가 0 → 1로 올라가는 순간 A̅가 아직 1이므로, **A의 상승 에지마다 폭이 t<sub>pd</sub>인 짧은 1 펄스**가 나타난다. 이 성질은 에지 검출기로 쓰인다([13-2](../week13-latches-sr-d-flipflops/13-2-sr-flipflop.md)).

![F = A · A̅의 출력 파형](images/ex5-20-and-glitch-ans.svg)

</details>

**21.** 다음과 같이 1ns의 지연이 있는 버퍼와 XOR 게이트로 구성된 회로의 입력 CP에 100MHz의 50% 듀티 사이클을 가지는 구형파를 인가하였다. 출력 F에서의 주파수와 듀티 사이클을 구하라.

![CP와 버퍼를 거친 CP를 XOR하는 회로](images/ex5-21-xor-delay.svg)

<details><summary>풀이</summary>

- CP의 주기는 1 / 100MHz = 10ns이다. 버퍼 출력은 CP보다 1ns 늦으므로, CP의 상승 에지와 하강 에지 직후 1ns 동안 두 입력이 서로 달라 F = 1이 된다.
- 펄스가 5ns마다 하나씩 나오므로 F의 주파수는 1 / 5ns = **200MHz**, 듀티 사이클은 1ns / 5ns = **20%** 이다.

![CP, 지연된 CP, F의 파형](images/ex5-21-xor-delay-ans.svg)

</details>

**22.** 어떤 논리 게이트가 +5V의 DC 전원에서 동작하고, 논리 1에서 전류는 1.5mA, 논리 0에서는 12.5mA의 전류가 흐른다면 이 게이트의 평균 전력 소모는 얼마인가?

<details><summary>풀이</summary>

출력이 1과 0을 같은 시간씩 낸다고 보면 평균 전류는 (1.5 + 12.5) / 2 = 7mA이다([2. 전력 소모](#2-전력-소모)).

$$P = V_{CC} \times I_{CC} = 5\text{V} \times 7\text{mA} = 35\text{mW}$$

</details>

## 기출문제

**89.** 논리회로 설계 시 최적화를 위한 고려 사항이 아닌 것은?

① 게이트 종류의 다양화 \
② 전파 지연 시간의 최소화 \
③ 사용 게이트 수의 최소화 \
④ 게이트 간의 상호 변수의 최소화

<details><summary>정답과 풀이</summary>

**①** — 게이트 종류는 오히려 적을수록 좋다(NAND나 NOR만으로 통일하는 것이 그 예).

</details>

**90.** 논리회로군의 성능을 평가하는 요소가 아닌 것은?

① fan-out \
② power-dissipation \
③ propagation delay \
④ turn-around time

<details><summary>정답과 풀이</summary>

**④** — turn-around time(반환 시간)은 운영체제에서 작업을 평가하는 척도다.

</details>

**91.** 디지털 IC의 특성을 나타내는 중요한 비교 평가 요소가 아닌 것은?

① 전파 지연 시간 \
② 전력 소모 \
③ 팬-아웃 \
④ 공급 전원 전압

<details><summary>정답과 풀이</summary>

**④** — 전파 지연 시간, 전력 소모, 팬-아웃, 잡음 여유도가 비교 평가 요소다.

</details>

**93.** 디지털 IC 계열에 대한 특성이 다음 표와 같다면, 논리 장치인 chip의 전력 소모를 줄이기 위하여 가장 낮은 전력을 소모하는 것은 어느 것인가?

| 종류 | 공급 전압[V] | 공급 전류[mA] |
|---|:-:|:-:|
| 7400 | 2 | 16 |
| 74LS00 | 2 | 8 |
| 74S00 | 2 | 20 |
| 74AC00 | 3.15 | 75 |

① 7400 \
② 74LS00 \
③ 74S00 \
④ 74AC00

<details><summary>정답과 풀이</summary>

**②** — P = V × I로 계산하면 7400은 32mW, 74LS00은 16mW, 74S00은 40mW, 74AC00은 약 236mW이다.

</details>

---

[🏠 5주차 학습 가이드](README.md) · 다음: [5-2. 팬-인 · 팬-아웃, 싱크 · 소스 전류, 풀-업 · 풀-다운 저항 ▶](5-2-fan-current-resistors.md)
