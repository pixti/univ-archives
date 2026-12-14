# 9-4. 미사용 상태와 상태 방정식을 이용한 설계 (9.5\~9.6)

[🏠 Ch.9 동기 순서논리회로](README.md) · [◀ 9-3. 동기 순서논리회로의 설계 과정](9-3-sequential-circuit-design.md)

---

## 1. 미사용 상태의 설계 (9.5)

m개의 플립플롭을 가진 순서논리회로는 최대 2ᵐ가지 상태를 가진다. 그러나 2ᵐ가지 상태를 모두 쓰지 않는 경우가 있으며, 카운터를 설계할 때도 마찬가지이다.

- 설계할 때 쓰지 않는 상태는 상태표나 상태 여기표에 표시하지 않는다.
- 플립플롭의 입력 함수를 간소화할 때는 **무관항**으로 처리한다([8-3](../../week08-karnaugh-map-basics/8-3-dont-care-kmap.md)).

### 예: 6가지 상태를 쓰는 회로 (JK 플립플롭 3개)

상태도에서 010, 011, 100, 101, 110, 111의 6가지 상태를 쓰고, 000과 001은 쓰지 않는다. 입력 변수 x만 있고 출력은 없다.

| A B C | x | 다음 A B C | J<sub>A</sub> K<sub>A</sub> | J<sub>B</sub> K<sub>B</sub> | J<sub>C</sub> K<sub>C</sub> |
|---|:-:|---|---|---|---|
| 0 1 0 | 0 | 0 1 1 | 0 × | × 0 | 1 × |
| 0 1 0 | 1 | 0 1 0 | 0 × | × 0 | 0 × |
| 0 1 1 | 0 | 0 1 1 | 0 × | × 0 | × 0 |
| 0 1 1 | 1 | 1 1 1 | 1 × | × 0 | × 0 |
| 1 0 0 | 0 | 1 0 0 | × 0 | 0 × | 0 × |
| 1 0 0 | 1 | 1 1 0 | × 0 | 1 × | 0 × |
| 1 0 1 | 0 | 1 0 1 | × 0 | 0 × | × 0 |
| 1 0 1 | 1 | 1 0 0 | × 0 | 0 × | × 1 |
| 1 1 0 | 0 | 1 1 0 | × 0 | × 0 | 0 × |
| 1 1 0 | 1 | 0 1 0 | × 1 | × 0 | 0 × |
| 1 1 1 | 0 | 1 0 1 | × 0 | × 1 | × 0 |
| 1 1 1 | 1 | 1 1 1 | × 0 | × 0 | × 0 |

000과 001(카르노 맵의 AB = 00 행)을 무관항으로 처리해 간소화하면 다음과 같다.

$$
J_A = Cx, \quad K_A = B\overline{C}x, \quad J_B = \overline{C}x, \quad K_B = AC\overline{x}, \quad J_C = \overline{A}\,\overline{x}, \quad K_C = \overline{B}x
$$

### 미사용 상태의 다음 상태

순서논리회로에서는 **어떤 상태든 초기 상태가 될 수 있다.** 미사용 상태가 초기 상태가 될 수도 있으므로, 완성된 회로에 미사용 상태를 대입해 다음 상태를 구해야 한다.

| A B C | x | J<sub>A</sub> K<sub>A</sub> | J<sub>B</sub> K<sub>B</sub> | J<sub>C</sub> K<sub>C</sub> | 다음 A B C |
|---|:-:|---|---|---|---|
| 0 0 0 | 0 | 0 0 (유지) | 0 0 (유지) | 1 0 (세트) | 0 0 1 |
| 0 0 0 | 1 | 0 0 (유지) | 1 0 (세트) | 0 1 (클리어) | 0 1 0 |
| 0 0 1 | 0 | 0 0 (유지) | 0 0 (유지) | 1 0 (세트) | 0 0 1 |
| 0 0 1 | 1 | 1 0 (세트) | 0 0 (유지) | 0 1 (클리어) | 1 0 0 |

- 미사용 상태 001은 x = 0이면 클록이 들어와도 그대로이지만, x = 1이면 유효 상태 **100**으로 바뀐다.
- 미사용 상태 000은 x = 0이면 같은 미사용 상태 001로 바뀌지만, x = 1이면 유효 상태 **010**으로 바뀐다.
- 이처럼 미사용 상태도 1개 또는 2개 이상의 클록 펄스가 들어오면 유효한 상태로 전이된다. 미사용 상태에서 유효한 상태로 **복귀하지 않는** 상태를 **Lockout**이라 하며, 이런 상태가 생기지 않도록 회로를 구성해야 한다.

---

## 2. 상태 방정식을 이용한 설계 (9.6)

순서논리회로는 상태 여기표를 쓰지 않고 **상태 방정식**으로 설계할 수도 있다. 상태 방정식은 현재 상태와 입력 변수의 함수로서, 플립플롭의 다음 상태에 관한 조건이 주어지는 불 대수식이다([9-1](9-1-sequential-circuit-analysis.md#5단계-상태-방정식-유도)).

- 상태표에 표시된 정보와 똑같은 내용을 대수적으로 표시하며, 형태가 플립플롭의 특성 방정식과 비슷하다.
- 상태표에서 쉽게 유도할 수 있고, 어떤 순서논리회로든 상태 방정식으로 표시할 수 있다.
- 특히 **D나 JK 플립플롭**을 쓰는 경우 상태 방정식을 이용하는 것이 더 편리하다. SR이나 T 플립플롭에도 적용할 수 있지만 대수적 처리가 많이 필요하다.

★ 방법: 상태 방정식을 플립플롭의 **특성 방정식과 같은 형태**로 바꾸면 입력 함수를 바로 읽을 수 있다.

### JK 플립플롭의 상태 방정식을 이용한 경우

JK의 특성 방정식 Q(t+1) = JQ̅ + K̅Q([14-1](../../week14-jk-t-flipflops-async/14-1-jk-flipflop.md#진리표--특성표--특성-방정식))와 같은 꼴, 즉 **(…)Q̅ + (…)Q**로 정리한다.

```mermaid
stateDiagram-v2
    direction LR
    state "00" as S00
    state "01" as S01
    state "10" as S10
    state "11" as S11
    S00 --> S00: 1/0
    S00 --> S01: 0/0
    S01 --> S01: 1/1
    S01 --> S10: 0/0
    S10 --> S10: 1/1
    S10 --> S11: 0/0
    S11 --> S11: 1/0
    S11 --> S00: 0/0
```

| A B | x | 다음 A B | y |
|---|:-:|---|:-:|
| 0 0 | 0 | 0 1 | 0 |
| 0 0 | 1 | 0 0 | 0 |
| 0 1 | 0 | 1 0 | 0 |
| 0 1 | 1 | 0 1 | 1 |
| 1 0 | 0 | 1 1 | 0 |
| 1 0 | 1 | 1 0 | 1 |
| 1 1 | 0 | 0 0 | 0 |
| 1 1 | 1 | 1 1 | 0 |

다음 상태가 1인 항을 최소항으로 하는 곱의 합(sum of product)으로 상태 방정식을 구한다.

$`\mathrm{A(t+1) = \overline{A}B\overline{x} + A\overline{B}\overline{x} + A\overline{B}x + ABx}`$ \
$`\mathrm{= (B\overline{x})\overline{A} + (\overline{B}\overline{x} + \overline{B}x + Bx)A}`$ \
$`\mathrm{= (B\overline{x})\overline{A} + \overline{\overline{\overline{B}\overline{x} + \overline{B}x + Bx}}\cdot A}`$

→ JA = Bx̅ \
$`\mathrm{KA = \overline{\overline{B}\overline{x} + \overline{B}x + Bx} = \overline{\overline{B}(\overline{x} + x) + (\overline{B} + B)x} = \overline{\overline{B} + x} = B\overline{x}}`$

$`\mathrm{B(t+1) = \overline{A}\overline{B}\overline{x} + A\overline{B}\overline{x} + \overline{A}Bx + ABx}`$ \
$`\mathrm{= (\overline{A}\overline{x} + A\overline{x})\overline{B} + (\overline{A}x + Ax)B}`$ \
$`\mathrm{= (\overline{A}\overline{x} + A\overline{x})\overline{B} + \overline{\overline{\overline{A}x + Ax}}\cdot B}`$

→ JB = A̅x̅ + Ax̅ = (A̅ + A)x̅ = x̅ \
$`\mathrm{KB = \overline{\overline{A}x + Ax} = \overline{(\overline{A} + A)x} = \overline{x}}`$

출력 y는 상태표에서 논리 1이 되는 곱의 합형을 구한다.

$$
y = \overline{A}Bx + A\overline{B}x = (\overline{A}B + A\overline{B})x = (A \oplus B)x
$$

- 회로: x̅와 B의 AND → J<sub>A</sub> = K<sub>A</sub>, x̅ → J<sub>B</sub> = K<sub>B</sub>, A와 B의 XOR와 x의 AND → y
- J = K이므로 두 플립플롭 모두 T 플립플롭처럼 동작한다. FF-B는 x = 0일 때마다 토글하고, FF-A는 B = 1이고 x = 0일 때 토글한다.

### D 플립플롭의 상태 방정식을 이용한 경우

D의 특성 방정식은 Q(t+1) = D([13-3](../../week13-latches-sr-d-flipflops/13-3-d-flipflop.md#진리표--특성표--특성-방정식))이므로, 상태 방정식을 간소화한 식이 바로 D 입력이다.

| A B | x | 다음 A B |
|---|:-:|---|
| 0 0 | 0 | 1 0 |
| 0 0 | 1 | 0 0 |
| 0 1 | 0 | 0 1 |
| 0 1 | 1 | 0 0 |
| 1 0 | 0 | 1 0 |
| 1 0 | 1 | 1 1 |
| 1 1 | 0 | 0 1 |
| 1 1 | 1 | 1 1 |

$`\mathrm{A(t+1) = \overline{A}\overline{B}\overline{x} + A\overline{B}\overline{x} + A\overline{B}x + ABx}`$ \
= (A̅ + A)B̅x̅ + (B̅ + B)Ax = B̅x̅ + Ax → DA = B̅x̅ + Ax

$`\mathrm{B(t+1) = \overline{A}B\overline{x} + AB\overline{x} + A\overline{B}x + ABx}`$ \
= (A̅ + A)Bx̅ + (B̅ + B)Ax = Bx̅ + Ax → DB = Bx̅ + Ax

- 회로는 NOT 1개(x̅), AND 4개, OR 2개로 두 D 입력을 만든다.

---

## 연습문제

**10.** 세 플립플롭 A, B, C와 입력 x, 출력 F로 구성된 순서논리회로의 상태도가 그림에 표시되어 있다. D 플립플롭을 사용해 순서논리회로를 구현하라.

![연습문제 10 상태 000, 001, 010, 011, 100 5개의 상태도. 화살표에는 x/F가 적혀 있다.](images/ex09-10.svg)

<details><summary>풀이</summary>

상태도에서 상태표를 만든다. D 플립플롭은 D 열이 다음 상태 열과 같다([9-3 D 플립플롭을 이용한 설계](9-3-sequential-circuit-design.md#2-d-플립플롭을-이용한-설계)). 쓰지 않는 101, 110, 111은 무관항이다([1. 미사용 상태의 설계](#1-미사용-상태의-설계-95)).

| 현재 A B C | x | 다음 A B C = D<sub>A</sub> D<sub>B</sub> D<sub>C</sub> | F |
|:-:|:-:|:-:|:-:|
| 0 0 0 | 0 | 0 1 1 | 0 |
| 0 0 0 | 1 | 1 0 0 | 1 |
| 0 0 1 | 0 | 0 0 1 | 0 |
| 0 0 1 | 1 | 1 0 0 | 1 |
| 0 1 0 | 0 | 0 1 0 | 0 |
| 0 1 0 | 1 | 0 0 0 | 1 |
| 0 1 1 | 0 | 0 0 1 | 0 |
| 0 1 1 | 1 | 0 1 0 | 1 |
| 1 0 0 | 0 | 0 1 0 | 0 |
| 1 0 0 | 1 | 0 1 1 | 0 |

4변수(A, B, C, x) 카르노 맵으로 간소화하면

- D<sub>A</sub> = A̅B̅x
- D<sub>B</sub> = A + C̅x̅ + BCx
- D<sub>C</sub> = Ax + Cx̅ + A̅B̅x̅
- F = A̅x

이다. 회로는 이 네 식을 AND-OR로 만들어 각 D 입력과 출력에 연결한다.

</details>

**11.** T 플립플롭을 사용해 다음 상태도를 갖는 순서논리회로를 구현하라.

![연습문제 11 000 → 001 → 010 → 011 → 100 → 101 → 110 → 100의 상태도. 각 화살표에 출력이 /0 또는 /1로 적혀 있다.](images/ex09-11.svg)

<details><summary>풀이</summary>

입력이 없고, 각 상태에서 나가는 화살표의 출력이 정해져 있다. T 플립플롭은 값이 바뀌는 비트에만 T = 1을 준다([9-2 T 플립플롭의 여기표](9-2-excitation-tables.md#4-t-플립플롭의-여기표)). 111은 쓰지 않으므로 무관항이다.

| 현재 A B C | 다음 A B C | T<sub>A</sub> T<sub>B</sub> T<sub>C</sub> | 출력 |
|:-:|:-:|:-:|:-:|
| 0 0 0 | 0 0 1 | 0 0 1 | 0 |
| 0 0 1 | 0 1 0 | 0 1 1 | 1 |
| 0 1 0 | 0 1 1 | 0 0 1 | 0 |
| 0 1 1 | 1 0 0 | 1 1 1 | 1 |
| 1 0 0 | 1 0 1 | 0 0 1 | 1 |
| 1 0 1 | 1 1 0 | 0 1 1 | 1 |
| 1 1 0 | 1 0 0 | 0 1 0 | 0 |

카르노 맵(111 = ×)으로 간소화하면

- T<sub>A</sub> = BC
- T<sub>B</sub> = C + AB
- T<sub>C</sub> = A̅ + B̅
- 출력 = C + AB̅

</details>

**15.** 다음 상태표에 주어진 순서논리회로를 JK 플립플롭을 사용해 설계하라. 여기서 x는 시스템 입력이다.

| 현재 A B C | 다음 상태 x = 0 | 다음 상태 x = 1 | 출력 F (x = 0) | 출력 F (x = 1) |
|:-:|:-:|:-:|:-:|:-:|
| 0 0 1 | 0 0 1 | 0 1 0 | 0 | 0 |
| 0 1 0 | 0 1 1 | 1 0 0 | 0 | 0 |
| 0 1 1 | 0 0 1 | 1 0 0 | 0 | 0 |
| 1 0 0 | 1 0 1 | 1 0 0 | 0 | 1 |
| 1 0 1 | 0 0 1 | 1 0 0 | 0 | 1 |

<details><summary>풀이</summary>

상태 000, 110, 111은 쓰지 않으므로 무관항이다([1. 미사용 상태의 설계](#1-미사용-상태의-설계-95)). 각 비트에 JK 여기표를 적용한다.

| A B C | x | 다음 A B C | J<sub>A</sub> K<sub>A</sub> | J<sub>B</sub> K<sub>B</sub> | J<sub>C</sub> K<sub>C</sub> | F |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| 0 0 1 | 0 | 0 0 1 | 0 × | 0 × | × 0 | 0 |
| 0 0 1 | 1 | 0 1 0 | 0 × | 1 × | × 1 | 0 |
| 0 1 0 | 0 | 0 1 1 | 0 × | × 0 | 1 × | 0 |
| 0 1 0 | 1 | 1 0 0 | 1 × | × 1 | 0 × | 0 |
| 0 1 1 | 0 | 0 0 1 | 0 × | × 1 | × 0 | 0 |
| 0 1 1 | 1 | 1 0 0 | 1 × | × 1 | × 1 | 0 |
| 1 0 0 | 0 | 1 0 1 | × 0 | 0 × | 1 × | 0 |
| 1 0 0 | 1 | 1 0 0 | × 0 | 0 × | 0 × | 1 |
| 1 0 1 | 0 | 0 0 1 | × 1 | 0 × | × 0 | 0 |
| 1 0 1 | 1 | 1 0 0 | × 0 | 0 × | × 1 | 1 |

4변수 카르노 맵(A, B, C, x)으로 간소화하면

- J<sub>A</sub> = Bx, K<sub>A</sub> = Cx̅
- J<sub>B</sub> = A̅x, K<sub>B</sub> = C + x
- J<sub>C</sub> = x̅, K<sub>C</sub> = x
- F = Ax

</details>

**16.** D 플립플롭을 사용해 아래와 같은 상태표에 해당하는 카운터를 설계하고, 미사용 상태에 대한 상태도를 구하라. 여기서 x는 시스템 입력이다.

| 현재 A B C | 다음 상태 x = 0 | 다음 상태 x = 1 |
|:-:|:-:|:-:|
| 0 0 1 | 0 0 1 | 0 1 0 |
| 0 1 0 | 0 1 1 | 1 0 0 |
| 0 1 1 | 0 0 1 | 1 0 0 |
| 1 0 0 | 1 0 1 | 1 0 0 |
| 1 0 1 | 0 0 1 | 1 0 0 |

<details><summary>풀이</summary>

15와 같은 상태표를 D 플립플롭으로 구현한다. D 입력은 다음 상태 비트 그대로이고, 000 · 110 · 111을 무관항으로 두고 간소화하면

- D<sub>A</sub> = Ax + Bx + B̅C̅
- D<sub>B</sub> = A̅B̅x + A̅C̅x̅
- D<sub>C</sub> = x̅

이다. 완성된 식에 미사용 상태를 대입해 다음 상태를 구한다([미사용 상태의 다음 상태](#미사용-상태의-다음-상태)).

| 미사용 A B C | x = 0일 때 다음 | x = 1일 때 다음 |
|:-:|:-:|:-:|
| 0 0 0 | 1 1 1 | 1 1 0 |
| 1 1 0 | 0 0 1 | 1 0 0 |
| 1 1 1 | 0 0 1 | 1 0 0 |

000은 한 클록 뒤 110 또는 111로 가고, 110 · 111은 한 클록 뒤 사용 상태 001 또는 100으로 들어간다. 따라서 어느 미사용 상태에서 시작해도 2클록 안에 정상 순서로 복귀한다.

</details>

**17.** JK 플립플롭을 사용해 아래와 같은 순서로 진행되는 카운터를 설계하라.

![연습문제 17 1 → 4 → 3 → 5 → 7 → 6 → 2 → 1 순서로 도는 상태도](images/ex09-17.svg)

<details><summary>풀이</summary>

상태가 7개이므로 플립플롭 3개(A가 MSB)가 필요하고, 0(000)은 쓰지 않는다.

| 현재 A B C | 다음 A B C | J<sub>A</sub> K<sub>A</sub> | J<sub>B</sub> K<sub>B</sub> | J<sub>C</sub> K<sub>C</sub> |
|:-:|:-:|:-:|:-:|:-:|
| 0 0 1 (1) | 1 0 0 (4) | 1 × | 0 × | × 1 |
| 1 0 0 (4) | 0 1 1 (3) | × 1 | 1 × | 1 × |
| 0 1 1 (3) | 1 0 1 (5) | 1 × | × 1 | × 0 |
| 1 0 1 (5) | 1 1 1 (7) | × 0 | 1 × | × 0 |
| 1 1 1 (7) | 1 1 0 (6) | × 0 | × 0 | × 1 |
| 1 1 0 (6) | 0 1 0 (2) | × 1 | × 0 | 0 × |
| 0 1 0 (2) | 0 0 1 (1) | 0 × | × 1 | 1 × |

000을 무관항으로 두고 간소화하면

- J<sub>A</sub> = C, K<sub>A</sub> = C̅
- J<sub>B</sub> = A, K<sub>B</sub> = A̅
- J<sub>C</sub> = A̅ + B̅, K<sub>C</sub> = AB + A̅B̅ = A ⊙ B

미사용 상태 000을 대입하면 J<sub>C</sub> = 1, K<sub>C</sub> = 1이고 나머지는 0이므로 다음 상태는 001(1)이다. 즉 0에서 시작해도 바로 정상 순서로 들어간다.

</details>

**19.** 아래 상태 방정식으로 표시되는 순서논리회로를 JK 플립플롭을 사용해 구현하라. 여기서 x는 시스템 입력이고 y는 출력이다.

$`\mathrm{A(t + 1) = xAB + y\overline{A}C + xy}`$ \
$`\mathrm{B(t + 1) = xAC + \overline{y}B\overline{C}}`$ \
$`\mathrm{C(t + 1) = \overline{x}B + yA\overline{B}}`$

<details><summary>풀이</summary>

각 식을 JK 특성 방정식 꼴 (…)Q̅ + (…)Q로 정리한다([JK 플립플롭의 상태 방정식을 이용한 경우](#jk-플립플롭의-상태-방정식을-이용한-경우)). Q = 0을 넣은 식이 J, Q = 1을 넣은 식의 보수가 K이다.

- A: A = 0이면 yC + xy, A = 1이면 xB + xy → <b>J<sub>A</sub> = Cy + xy</b>, $`\mathrm{K_{A} = \overline{xB + xy} =}`$ <b>x̅ + B̅y̅</b>
- B: B = 0이면 xAC, B = 1이면 xAC + y̅C̅ → <b>J<sub>B</sub> = ACx</b>, $`\mathrm{K_{B} = \overline{xAC + \overline{y}\overline{C}} =}`$ <b>A̅C + Cx̅ + C̅y</b>
- C: C = 0이면 x̅B + yAB̅, C = 1이면 x̅B + yAB̅ → <b>J<sub>C</sub> = Bx̅ + AB̅y</b>, $`\mathrm{K_{C} = \overline{\overline{x}B + yA\overline{B}} =}`$ <b>A̅B̅ + Bx + B̅y̅</b>

K 식은 드모르간 법칙으로 보수를 구한 뒤 카르노 맵으로 간소화했다.

</details>

**20.** 아래 상태 방정식으로 표시되는 순서논리회로를 D 플립플롭을 사용해 설계하라. 여기서 x는 시스템 입력이다.

$`\mathrm{A(t + 1) = \overline{x}\overline{A}B + \overline{x}A\overline{B} + x\overline{A}\overline{B} + xAB}`$ \
$`\mathrm{B(t + 1) = \overline{x}\overline{A}\overline{B} + \overline{x}A\overline{B} + x\overline{A}\overline{B} + xAB}`$

<details><summary>풀이</summary>

D 플립플롭은 Q(t+1) = D이므로 상태 방정식을 간소화한 식이 바로 D 입력이다([D 플립플롭의 상태 방정식을 이용한 경우](#d-플립플롭의-상태-방정식을-이용한-경우)).

- A(t+1)의 네 항은 x, A, B 중 1의 개수가 홀수인 최소항이므로 <b>D<sub>A</sub> = A ⊕ B ⊕ x</b>
- B(t+1) = x̅B̅(A̅ + A) + xA̅B̅ + xAB = x̅B̅ + A̅B̅ + ABx → <b>D<sub>B</sub> = A̅B̅ + B̅x̅ + ABx</b>

D<sub>A</sub>는 3입력 XOR 하나로, D<sub>B</sub>는 AND 3개와 OR 1개로 만든다.

</details>

**21.** MN 플립플롭은 다음과 같이 동작한다고 가정한다.

- MN = 00이면, 플립플롭의 다음 상태는 0이다.
- MN = 01이면, 플립플롭의 다음 상태는 현재 상태와 같다.
- MN = 10이면, 플립플롭의 다음 상태는 현재 상태의 보수(complement)다.
- MN = 11이면, 플립플롭의 다음 상태는 1이다.

① 다음 표를 완성하라(무관 조건을 사용해도 좋음).

| 현재 상태 | 다음 상태 | M | N |
|:-:|:-:|:-:|:-:|
| 0 | 0 | | |
| 0 | 1 | | |
| 1 | 0 | | |
| 1 | 1 | | |

② 위의 여기표를 사용해 아래와 같은 순서를 갖는 카운터를 설계한다. MN 플립플롭 3개를 사용해 회로를 설계하라.

ABC = 000, 001, 011, 111, 101, 100, 000, ……

<details><summary>풀이</summary>

① 현재 상태 Q = 0이면 MN = 00 → 0, 01 → 0, 10 → 1, 11 → 1이므로 다음 상태는 M과 같다. Q = 1이면 00 → 0, 01 → 1, 10 → 0, 11 → 1이므로 다음 상태는 N과 같다. 즉 특성 방정식은 Q(t+1) = MQ̅ + NQ이다.

| 현재 상태 | 다음 상태 | M | N |
|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | × |
| 0 | 1 | 1 | × |
| 1 | 0 | × | 0 |
| 1 | 1 | × | 1 |

JK 여기표([9-2 JK 플립플롭의 여기표](9-2-excitation-tables.md#2-jk-플립플롭의-여기표))와 비교하면 M = J, N = K̅이다.

② 쓰지 않는 010, 110을 무관항으로 둔다.

| 현재 A B C | 다음 A B C | M<sub>A</sub> N<sub>A</sub> | M<sub>B</sub> N<sub>B</sub> | M<sub>C</sub> N<sub>C</sub> |
|:-:|:-:|:-:|:-:|:-:|
| 0 0 0 | 0 0 1 | 0 × | 0 × | 1 × |
| 0 0 1 | 0 1 1 | 0 × | 1 × | × 1 |
| 0 1 1 | 1 1 1 | 1 × | × 1 | × 1 |
| 1 1 1 | 1 0 1 | × 1 | × 0 | × 1 |
| 1 0 1 | 1 0 0 | × 1 | 0 × | × 0 |
| 1 0 0 | 0 0 0 | × 0 | 0 × | 0 × |

카르노 맵으로 간소화하면

- M<sub>A</sub> = B, N<sub>A</sub> = C
- M<sub>B</sub> = A̅C, N<sub>B</sub> = A̅
- M<sub>C</sub> = A̅, N<sub>C</sub> = A̅ + B

같은 카운터를 JK로 설계한 J<sub>A</sub> = B, K<sub>A</sub> = C̅, J<sub>B</sub> = A̅C, K<sub>B</sub> = A, J<sub>C</sub> = A̅, K<sub>C</sub> = AB̅에서 M = J, N = K̅로 바꾼 것과 같다.

</details>

**22.** 설계하려는 시스템은 입력 x와 출력 z를 갖는다. 출력 z는 입력 x가 3회 연속해서 1이 입력되면 z = 1이다. 이러한 시스템의 동작은 예를 들면 다음과 같다.

x  0 1 1 1 1 1 1 1 0 1 1 0 1 1 1 0 1 \
z  0 0 0 1 1 1 1 1 0 0 0 0 0 0 1 0 0

① 시스템의 상태를 아래와 같이 정의하는 경우 상태도를 그려라.

S<sub>0</sub> : 이전 입력이 0인 경우 \
S<sub>1</sub> : 이전 입력에서 1이 1회인 경우 \
S<sub>2</sub> : 이전 입력에서 1이 2회 이상인 경우

② 시스템의 상태표를 작성하라. \
③ 시스템의 상태를 아래와 같이 할당하는 경우 시스템의 상태 여기표를 작성하라. 단, 플립플롭은 JK 플립플롭을 사용하고 상태 변수명은 A, B이다.

| 상태 | 할당 |
|:-:|:-:|
| S<sub>0</sub> | 0 0 |
| S<sub>1</sub> | 0 1 |
| S<sub>2</sub> | 1 0 |

④ 카르노 맵을 이용해 각 플립플롭의 입력 J<sub>A</sub>, K<sub>A</sub>, J<sub>B</sub>, K<sub>B</sub>와 출력을 구하라. \
⑤ 시스템의 회로도를 그려라.

<details><summary>풀이</summary>

① 입력 0이 들어오면 어느 상태에서든 S<sub>0</sub>로 돌아간다. 1이 들어오면 S<sub>0</sub> → S<sub>1</sub> → S<sub>2</sub>로 가고, S<sub>2</sub>에서 1이 또 들어오면 3회 연속이므로 z = 1을 내며 S<sub>2</sub>에 머문다. 출력이 입력에 따라 달라지므로 밀리 머신이다([9-1 무어 머신과 밀리 머신](9-1-sequential-circuit-analysis.md#무어-머신과-밀리-머신)).

![연습문제 22 풀이 상태도. S<sub>0</sub> --1/0--> S<sub>1</sub> --1/0--> S<sub>2</sub>, S<sub>2</sub>에서 1/1이면 제자리, 모든 상태에서 0/0이면 S<sub>0</sub>로 간다.](images/ex09-22-ans.svg)


② 상태표

| 현재 상태 | x = 0일 때 다음 / z | x = 1일 때 다음 / z |
|:-:|:-:|:-:|
| S<sub>0</sub> | S<sub>0</sub> / 0 | S<sub>1</sub> / 0 |
| S<sub>1</sub> | S<sub>0</sub> / 0 | S<sub>2</sub> / 0 |
| S<sub>2</sub> | S<sub>0</sub> / 0 | S<sub>2</sub> / 1 |

③ 상태 여기표(11은 쓰지 않으므로 무관항)

| 현재 A B | x | 다음 A B | J<sub>A</sub> K<sub>A</sub> | J<sub>B</sub> K<sub>B</sub> | z |
|:-:|:-:|:-:|:-:|:-:|:-:|
| 0 0 | 0 | 0 0 | 0 × | 0 × | 0 |
| 0 0 | 1 | 0 1 | 0 × | 1 × | 0 |
| 0 1 | 0 | 0 0 | 0 × | × 1 | 0 |
| 0 1 | 1 | 1 0 | 1 × | × 1 | 0 |
| 1 0 | 0 | 0 0 | × 1 | 0 × | 0 |
| 1 0 | 1 | 1 0 | × 0 | 0 × | 1 |

④ 행 A, 열 Bx인 카르노 맵에서 AB = 11 행을 ×로 두고 묶으면

- J<sub>A</sub> = Bx, K<sub>A</sub> = x̅
- J<sub>B</sub> = A̅x, K<sub>B</sub> = 1
- z = Ax

⑤ 회로도

![연습문제 22 풀이 회로. J<sub>A</sub> = Bx, K<sub>A</sub> = x̅, J<sub>B</sub> = A̅x, K<sub>B</sub> = 1이고 출력 z = Ax이다.](images/ex09-22-ans-c.svg)

</details>

## 기출문제

**29.** 순서 회로의 차기 출력(next state output)이 A(t + 1) = A̅BC̅ + A̅B̅C + ABC로 주어진 경우 A 플립플롭의 입력식을 구하면? 단, A, B, C는 JK 플립플롭을 사용한다고 가정한다.

① J = B ⊕ C, K = B · C \
② J = B · C, K = B ⊕ C \
③ $`\mathrm{J = B + C, K = \overline{BC}}`$ \
④ $`\mathrm{J = B \oplus  C, K = \overline{BC}}`$

<details><summary>정답과 풀이</summary>

**④**

JK 특성 방정식 A(t+1) = JA̅ + K̅A 꼴로 정리한다([JK 플립플롭의 상태 방정식을 이용한 경우](#jk-플립플롭의-상태-방정식을-이용한-경우)).

$`\mathrm{A(t+1) = (B\overline{C} + \overline{B}C)\overline{A} + (BC)A}`$

따라서 J = BC̅ + B̅C = B ⊕ C이고, K̅ = BC에서 $`\mathrm{K = \overline{BC}}`$이다.

</details>

**30.** 다음에 주어진 상태표를 순서논리회로로 구현하고자 한다. JK 플립플롭의 입력 논리식은?

| Q | A | Q(t+1) |
|:-:|:-:|:-:|
| 1 | 0 | 1 |
| 1 | 1 | 0 |
| 0 | 0 | 1 |
| 0 | 1 | 0 |

① J = Q, K = A̅ \
② J = A, K = A \
③ J = A̅, K = A̅ \
④ J = A̅, K = A

<details><summary>정답과 풀이</summary>

**④** — 다음 상태가 항상 A̅이다. Q = 0일 때 1이 되려면(A = 0) J = 1, 0을 유지하려면(A = 1) J = 0이므로 J = A̅이다. Q = 1일 때 1을 유지하려면(A = 0) K = 0, 0이 되려면(A = 1) K = 1이므로 K = A이다.

</details>

**31.** 일반적으로 미사용 상태가 발생하더라도 문제없이 정상적인 카운트 루프로 복귀하는 카운터를 사용하는 것이 안전하다. 이와 같이 미사용 상태에서 정상의 카운트 루프로 복귀하지 않는 상태를 무엇이라 하는가?

① glitch \
② Lockout \
③ drop \
④ jitter

<details><summary>정답과 풀이</summary>

**②** — 미사용 상태끼리 맴돌며 정상 루프로 돌아오지 못하는 현상을 록아웃(lockout)이라 한다([미사용 상태의 다음 상태](#미사용-상태의-다음-상태)). 연습문제 06의 존슨 카운터에서 010 ↔ 101이 그 예이다.

</details>

---

[🏠 Ch.9 동기 순서논리회로](README.md) · [◀ 9-3. 동기 순서논리회로의 설계 과정](9-3-sequential-circuit-design.md)
