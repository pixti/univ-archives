# 10-2. 동기식 카운터 (10.2)

[🏠 Ch.10 카운터와 레지스터](README.md) · [◀ 10-1. 비동기식 카운터](10-1-asynchronous-counters.md) · 다음: [10-3. 레지스터 ▶](10-3-registers.md)

---

**동기식 카운터**는 **병렬 카운터**라고도 하며, 카운터 안의 플립플롭들이 **공통의 클록 펄스**에 의해 동시에 트리거된다. 고속 동작에 적합하지만 비동기식 카운터([10-1](10-1-asynchronous-counters.md))보다 회로가 복잡하다.

동기식 카운터는 [9-3](../ch09-sequential-circuits/9-3-sequential-circuit-design.md)의 순서논리회로 설계 방식으로 설계한다.

1. 클록에 대한 각 플립플롭의 상태 변화(클록 이전 상태와 이후 상태)를 표(상태 여기표)로 작성한다.
2. 이러한 변화를 일으키도록 플립플롭의 제어 신호(J, K)를 정한다. 여기서 플립플롭의 여기표([9-2](../ch09-sequential-circuits/9-2-excitation-tables.md#2-jk-플립플롭의-여기표))가 필요하다.
3. 제어 신호를 카르노 맵으로 간소화한다.
4. 카운터 회로를 그린다.

## 1. 2비트 동기식 카운터

00 → 01 → 10 → 11 → 00을 반복한다. 상태가 4가지이므로 JK 플립플롭 2개(출력 Q<sub>B</sub>, Q<sub>A</sub>)가 필요하다.

| Q<sub>B</sub> Q<sub>A</sub> | 다음 Q<sub>B</sub> Q<sub>A</sub> | J<sub>B</sub> K<sub>B</sub> | J<sub>A</sub> K<sub>A</sub> |
|---|---|---|---|
| 0 0 | 0 1 | 0 × | 1 × |
| 0 1 | 1 0 | 1 × | × 1 |
| 1 0 | 1 1 | × 0 | 1 × |
| 1 1 | 0 0 | × 1 | × 1 |

- 예를 들어 Q<sub>B</sub>의 현재 상태가 0이고 다음 상태가 0이면 여기표에서 J<sub>B</sub> = 0, K<sub>B</sub> = ×이다. Q<sub>A</sub>가 0 → 1이면 J<sub>A</sub> = 1, K<sub>A</sub> = ×이다.
- 간소화하면 **J<sub>A</sub> = K<sub>A</sub> = 1, J<sub>B</sub> = K<sub>B</sub> = Q<sub>A</sub>** 이다.

**동작** (하강 에지, 초기 Q<sub>B</sub>Q<sub>A</sub> = 00)

- t₁: FF-A가 반전되어 Q<sub>A</sub> = 1, FF-B는 J<sub>B</sub> = K<sub>B</sub> = 0이었으므로 변하지 않는다.
- t₂: FF-A가 반전되어 Q<sub>A</sub> = 0, FF-B는 J<sub>B</sub> = K<sub>B</sub> = 1이었으므로 반전되어 Q<sub>B</sub> = 1이 된다.
- t₃: Q<sub>A</sub> = 1, FF-B는 J<sub>B</sub> = K<sub>B</sub> = 0이므로 유지한다.
- t₄: Q<sub>A</sub> = 0, FF-B는 반전되어 Q<sub>B</sub> = 0이 된다. 클록 4개로 처음 상태로 돌아온다.
- 타이밍도에서는 상태 전이와 클록 하강 에지가 같은 시점이지만, 실제로는 전파 지연 때문에 조금 뒤에 나타난다.

## 2. 3비트 동기식 카운터

000 → 001 → … → 111 → 000. JK 플립플롭 3개(Q<sub>C</sub>, Q<sub>B</sub>, Q<sub>A</sub>)로 같은 방법으로 상태 여기표를 만들고 간소화하면

$$
J_A = K_A = 1, \quad J_B = K_B = Q_A, \quad J_C = K_C = Q_B Q_A
$$

- JK 플립플롭 3개와 AND 게이트 1개로 구성된다. 이 구성 방법은 3비트 이상의 동기식 카운터에도 똑같이 적용된다.

## 3. 4비트 동기식 카운터

0000 → 0001 → … → 1111 → 0000. 상태 여기표(16행)를 카르노 맵으로 간소화하면

$$
J_A = K_A = 1, \quad J_B = K_B = Q_A, \quad J_C = K_C = Q_B Q_A, \quad J_D = K_D = Q_C Q_B Q_A
$$

- JK 플립플롭 4개와 AND 게이트 2개로 구성된다. FF-D의 입력은 Q<sub>A</sub> · Q<sub>B</sub>의 AND 출력과 Q<sub>C</sub>를 다시 AND한다.
- ★ 계수표를 보면 규칙이 보인다. **하위의 모든 출력이 1일 때** 그 위 비트가 0 → 1 또는 1 → 0으로 바뀐다(토글). 그래서 각 플립플롭의 입력은 **하위 비트들의 AND**이다. 더 늘리면 J<sub>E</sub> = K<sub>E</sub> = Q<sub>D</sub>Q<sub>C</sub>Q<sub>B</sub>Q<sub>A</sub>, J<sub>F</sub> = K<sub>F</sub> = Q<sub>E</sub>Q<sub>D</sub>Q<sub>C</sub>Q<sub>B</sub>Q<sub>A</sub>, …이다.
- 💡 [10-1 반가산기](../../week10-arithmetic-circuits/10-1-half-and-full-adders.md)에서 캐리가 "아래 자리가 모두 1일 때" 올라가는 것과 같은 원리이다.

### 동작 속도

동기식 카운터에서는 모든 플립플롭이 입력 클록의 하강 에지에 동기되어 동시에 상태가 바뀐다. 총 지연 시간은 플립플롭 하나의 반전 시간과 AND 게이트 1개를 지나 J, K에 도달하는 시간의 합이다.

$$
\text{총 지연 시간} = \text{플립플롭 } t_{pd} + \text{AND 게이트 } t_{pd}
$$

- 총 지연 시간은 플립플롭 수와 관계없이 같으며, 같은 수의 플립플롭을 가진 비동기식 카운터보다 훨씬 작다. 따라서 높은 입력 주파수가 필요한 응용에 알맞지만, 회로는 더 복잡하다.

> **예제 10-1.** 4비트 동기식 카운터에서 각 플립플롭의 t<sub>pd</sub>가 50ns, 각 AND 게이트의 t<sub>pd</sub>가 20ns일 때 f<sub>max</sub>를 구하고, mod-16 비동기식 카운터와 비교하라.
>
> - 동기식: 총 지연 = 50 + 20 = 70ns → f<sub>max</sub> ≤ 1 / 70ns ≈ **14.3MHz**
> - 비동기식: 플립플롭 4개 → f<sub>max</sub> ≤ 1 / (4 × 50ns) = **5MHz**
>
> 동기식 카운터가 더 고속으로 동작한다.

---

## 4. 3비트 동기식 상향 / 하향 카운터

**상향 / 하향 카운터**(binary up/down counter)는 0 → 1 → … → 7처럼 증가하거나 7 → 6 → … → 0처럼 감소한다. 외부 입력 **x = 0이면 상향**, **x = 1이면 하향** 카운터로 동작한다.

상태 여기표(16행)를 카르노 맵(행 Q<sub>C</sub>Q<sub>B</sub>, 열 Q<sub>A</sub>x)으로 간소화하면

$$
\begin{aligned}
J_A &= K_A = 1 \\
J_B &= K_B = Q_A\overline{x} + \overline{Q_A}x \\
J_C &= K_C = Q_BQ_A\overline{x} + \overline{Q_B}\,\overline{Q_A}x
\end{aligned}
$$

- 상향일 때는 하위 비트가 **모두 1**이면 토글하고, 하향일 때는 하위 비트가 **모두 0**이면 토글한다.
- 4비트, 5비트도 같은 패턴이 반복된다.

$$
J_D = K_D = Q_CQ_BQ_A\overline{x} + \overline{Q_C}\,\overline{Q_B}\,\overline{Q_A}x, \qquad J_E = K_E = Q_DQ_CQ_BQ_A\overline{x} + \overline{Q_D}\,\overline{Q_C}\,\overline{Q_B}\,\overline{Q_A}x
$$

---

## 5. 동기식 BCD 카운터

**모듈로-N 카운터**는 가질 수 있는 상태의 수가 N개인 카운터이다. 예를 들어 디지털 시계의 분(minute)이나 초(second)는 00\~59로 변한다. 앞자리 숫자는 0\~5를 반복하므로 모듈로-6, 뒷자리는 0\~9를 반복하므로 모듈로-10 카운터이다. 모듈로-10 카운터를 **BCD 카운터**라고도 한다.

동기식 BCD 카운터(동기식 10진 카운터, 동기식 mod-10 카운터)는 0000 → … → 1001 → 0000을 반복한다. BCD로 쓰이지 않는 1010\~1111은 **무관항**으로 처리해 간소화한다([9-4](../ch09-sequential-circuits/9-4-unused-states-and-equations.md#1-미사용-상태의-설계-95)).

| Q<sub>D</sub>Q<sub>C</sub>Q<sub>B</sub>Q<sub>A</sub> | 다음 | J<sub>D</sub> K<sub>D</sub> | J<sub>C</sub> K<sub>C</sub> | J<sub>B</sub> K<sub>B</sub> | J<sub>A</sub> K<sub>A</sub> |
|---|---|---|---|---|---|
| 0000 | 0001 | 0 × | 0 × | 0 × | 1 × |
| 0001 | 0010 | 0 × | 0 × | 1 × | × 1 |
| 0010 | 0011 | 0 × | 0 × | × 0 | 1 × |
| 0011 | 0100 | 0 × | 1 × | × 1 | × 1 |
| 0100 | 0101 | 0 × | × 0 | 0 × | 1 × |
| 0101 | 0110 | 0 × | × 0 | 1 × | × 1 |
| 0110 | 0111 | 0 × | × 0 | × 0 | 1 × |
| 0111 | 1000 | 1 × | × 1 | × 1 | × 1 |
| 1000 | 1001 | × 0 | 0 × | 0 × | 1 × |
| 1001 | 0000 | × 1 | 0 × | 0 × | × 1 |

$$
J_A = K_A = 1, \quad J_B = \overline{Q_D}Q_A, \quad K_B = Q_A, \quad J_C = K_C = Q_BQ_A, \quad J_D = Q_CQ_BQ_A, \quad K_D = Q_A
$$

- 4비트 2진 카운터와 다른 점은 J<sub>B</sub>에 Q̅<sub>D</sub>가 붙어 9(1001) → 10으로 가지 않고, K<sub>D</sub> = Q<sub>A</sub>로 9에서 0으로 돌아간다는 것이다.
- n자리 10진수를 세려면 10진 카운터 n개를 종속으로 연결한다. 4자리(0000\~9999) 카운터는 각 자리의 값이 9에서 0으로 바뀔 때, 즉 Q<sub>D</sub>가 1에서 0으로 바뀔 때 다음 자리 카운터가 1씩 증가하도록 연결한다.

---

## 6. 모듈로-N 카운터 (IC 74161 / 74163)

IC 74161 / 74163은 JK 플립플롭 4개로 된 **4비트 동기식 카운터**로, 4비트 병렬 입력(D, C, B, A)과 병렬 출력(Q<sub>D</sub>\~Q<sub>A</sub>)이 있다. 입력으로 CP(CLOCK), CLEAR̅, LOAD̅, ENP(ENABLE P), ENT(ENABLE T)가 있고, 출력으로 **RCO**(Ripple Carry Output)가 있다.

| CLEAR̅ | LOAD̅ | ENP, ENT | 기능 |
|:-:|:-:|:-:|---|
| 0 | × | × | 플립플롭이 클리어된다. |
| 1 | 0 | × | 병렬 입력이 수행된다(D\~A 값을 불러온다). |
| 1 | 1 | 0 | 불변 상태가 된다. |
| 1 | 1 | 1 | 카운터가 동작한다. |

- CLEAR̅와 LOAD̅가 1이고 ENP와 ENT가 1이면 카운터가 인에이블되어 클록의 **상승 에지**에서 상태가 바뀐다.
- 마지막 상태 15(1111)가 되면 RCO가 1이 된다. ENP, ENT, RCO는 더 높은 계수를 갖는 카운터를 만들 때 쓴다.
- 74161과 74163은 핀 기능, 동작, 사용법이 같은 16진 동기식 상향 카운터이다. 다만 **74161은 비동기적인 클리어** 입력을 가진다.

모듈로-N 카운터는 임의의 N개 상태를 나타내는 카운터를 설계할 때 많이 쓰며, 10개 계수의 순서는 임의로 정할 수 있다. 74161로 여러 모듈로-10 카운터를 만든다(ENP = ENT = 1).

| 순서 | 방법 | 동작 |
|---|---|---|
| **0\~9** (LOAD̅ 사용) | 병렬 입력 DCBA = 0000, Q<sub>D</sub>와 Q<sub>A</sub>를 NAND하여 LOAD̅에 연결 | 9(1001)에 도달하면 NAND 출력이 0이 되어 LOAD̅ = 0이므로, 다음 클록에 0000을 불러와 초기 상태로 돌아간다. |
| **0\~9** (CLEAR̅ 사용) | Q<sub>D</sub>와 Q<sub>B</sub>를 NAND하여 CLEAR̅에 연결 | 10(1010)에 도달하면 Q<sub>D</sub> = Q<sub>B</sub> = 1이라 NAND 출력이 0이 되어 바로 0으로 클리어된다. 아주 짧은 시간 10이었다가 0으로 바뀌므로 상태 10은 없는 것으로 볼 수 있다. |
| **3\~12** | 병렬 입력 0011, Q<sub>D</sub>와 Q<sub>C</sub>를 NAND하여 LOAD̅에 연결 | 12(1100)에 도달하면 LOAD̅ = 0이 되어 0011을 불러온다. |
| **6\~15** | 병렬 입력 0110, RCO를 NOT하여 LOAD̅에 연결 | 15(1111)에 도달하면 RCO = 1이므로 LOAD̅ = 0이 되어 0110을 불러온다. |

- 💡 LOAD̅는 동기식(다음 클록에 적용)이라 "마지막 카운트"에서 걸고, 74161의 CLEAR̅는 비동기식(즉시 적용)이라 "마지막 카운트 + 1"에서 건다. [10-1](10-1-asynchronous-counters.md#4-비동기식-10진-카운터)의 비동기식 10진 카운터도 CLR̅를 써서 1010에서 걸었다.

---

## 7. 불규칙한 순서를 갖는 카운터

순차적으로 변하지 않고 불규칙하게 변하는 카운터도 같은 방법으로 설계한다. 클록마다 000 → 001 → 011 → 010 → 110 → 111 → 101 → 100 → 000으로 바뀌는 **3비트 그레이 코드 카운터**([3-1](../../week03-digital-codes/3-1-numeric-codes.md#3-그레이-코드))를 JK 플립플롭으로 만들면

$$
\begin{aligned}
J_C &= Q_B\overline{Q_A}, & K_C &= \overline{Q_B}\,\overline{Q_A} \\
J_B &= \overline{Q_C}Q_A, & K_B &= Q_CQ_A \\
J_A &= \overline{Q_C}\,\overline{Q_B} + Q_CQ_B = Q_C \odot Q_B, & K_A &= Q_C\overline{Q_B} + \overline{Q_C}Q_B = Q_C \oplus Q_B
\end{aligned}
$$

- 회로는 JK 플립플롭 3개, XNOR · XOR 각 1개, AND 4개이다.

---

## 8. 주파수 분할

T 플립플롭의 출력은 입력 주파수의 1/2이므로([14-2](../../week14-jk-t-flipflops-async/14-2-t-flipflop.md#주파수-분할)), T 플립플롭 4개를 종속으로 연결하면 입력 주파수의 1/2, 1/4, 1/8, 1/16을 얻는다. mod-16 카운터의 Q<sub>A</sub>, Q<sub>B</sub>, Q<sub>C</sub>, Q<sub>D</sub>가 각각 ÷2, ÷4, ÷8, ÷16이다.

- ★ m진(mod-m) 카운터의 최상위 비트(MSB) 출력을 n진(mod-n) 카운터의 입력에 연결하면 **(m × n)의 주파수 분할**을 할 수 있다.
- 예를 들어 6진 카운터와 10진 카운터를 이으면 입력 주파수의 1/60을 얻는다. 입력이 60Hz이면 출력은 1Hz가 되어 디지털 시계의 초를 구동하는 클록으로 쓸 수 있다.

> **예제 10-2.** mod-5 → mod-16 → mod-10 카운터를 차례로 이었다. 입력 클록이 1MHz일 때
>
> - (a) mod-16의 Q<sub>C</sub>를 다음 단에 연결한 경우: 2번째 단은 8진으로 동작하므로 10⁶ / (5 × 8 × 10) = **2.5kHz**
> - (b) mod-16의 Q<sub>D</sub>를 다음 단에 연결한 경우: 10⁶ / (5 × 16 × 10) = **1.25kHz**

---

[🏠 Ch.10 카운터와 레지스터](README.md) · [◀ 10-1. 비동기식 카운터](10-1-asynchronous-counters.md) · 다음: [10-3. 레지스터 ▶](10-3-registers.md)
