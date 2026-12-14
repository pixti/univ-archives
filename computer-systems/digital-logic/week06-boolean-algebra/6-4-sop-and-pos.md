# 6-4. 곱의 합 · 최소항과 합의 곱 · 최대항 (5.5)

[🏠 6주차 학습 가이드](README.md) · [◀ 6-3. 논리회로와 논리식의 변환](6-3-circuit-expression-conversion.md)

---

불 대수식을 나타내는 두 가지 기본 형태는 다음과 같다.

| 형태 | 구조 | 결합 형태 | 표준형 |
|---|---|---|---|
| **곱의 합**(SOP: Sum Of Product) | AND 항들을 OR로 묶는다. | AND-OR | 최소항(minterm)의 합 Σm |
| **합의 곱**(POS: Product Of Sum) | OR 항들을 AND로 묶는다. | OR-AND | 최대항(maxterm)의 곱 ΠM |

## 1. 곱의 합과 최소항

### 곱의 합 (SOP)

**곱의 합**은 입력 쪽 1단계가 AND 항(**곱의 항**, product term)으로 구성되고, 출력 쪽 2단계가 OR 항(**합의 항**, sum term)으로 만들어진 논리식이다.

AB̅ + BC̅D + A̅D + D̅ ← 곱의 항 4개, 변수 A, B, C, D

SOP의 여러 가지 예:

- F = A̅BCD̅ + AB̅C̅D̅ + AB̅CD + ABCD
- F = B + A̅C + ABC̅D
- F = A̅ + B + C (곱의 항이 변수 하나씩인 경우)
- F = AC̅ (곱의 항이 하나인 경우)
- F = D

SOP 형태의 논리식은 **AND-OR 2레벨 회로**로 나타낸다. **레벨**(level)이란 입력단에서 출력단까지 거치는 최대 게이트 수를 뜻한다. 예를 들어 F = A̅BC + B̅D + A̅C는 AND 3개와 OR 1개의 2레벨 회로이다([6-3](6-3-circuit-expression-conversion.md#2단계-회로의-예)).

### 최소항 (minterm)

- **표준 곱의 항**(standard product term)이란 함수의 **모든 변수를 포함**하고 있는 곱의 항이다. 이것을 **최소항**이라 한다.
- **표준 곱의 항들의 합**(canonical sum, sum of standard product terms)은 모든 항이 표준 곱의 항으로 이루어진 SOP이다.
- 예: A, B, C, D 네 변수를 쓰는 함수에서 A̅BCD̅, ABCD는 최소항이지만, AB̅C는 3개 변수만 있으므로 최소항이 아니다.
- ★ 최소항식은 SOP이지만, 모든 SOP가 최소항식은 아니다.

**최소 SOP**(minimum sum of products)는 SOP로 나타낸 함수 중 최소 곱의 항들로 나타낸 것이다. 다음 식은 모두 같은 결과를 만들며, 이 중 ③과 ④가 최소 SOP이다. 간소화하는 방법은 [8-1](../week08-karnaugh-map-basics/8-1-boolean-simplification.md)과 카르노 맵에서 다룬다.

1. A̅BC̅ + A̅BC + AB̅C̅ + AB̅C + ABC
2. A̅B + AB̅ + ABC
3. A̅B + AB̅ + AC
4. A̅B + AB̅ + BC

### 진리표에서 최소항식 만들기

| A | B | F |
|:-:|:-:|:-:|
| 0 | 0 | 0 |
| 0 | 1 | 1 |
| 1 | 0 | 1 |
| 1 | 1 | 1 |

이 진리표는 "A = 0 AND B = 1, 또는 A = 1 AND B = 0, 또는 A = 1 AND B = 1일 때 F = 1"이라는 뜻이다. 다르게 쓰면 "A̅ = 1 AND B = 1, 또는 A = 1 AND B̅ = 1, 또는 A = 1 AND B = 1일 때 F = 1"이므로,

$$
F = \overline{A}B + A\overline{B} + AB
$$

- ★ 진리표의 각 행을 곱의 형태로 나타내고, **F가 1인 행의 곱의 항을 OR**하여 SOP로 만든다.
- 진리표에서 바로 만든 식은 각 항이 모든 변수를 포함하는, 즉 간소화하지 않은 최소항으로 표현된다.

### 최소항의 기호 표기

최소항은 소문자 **m**으로 나타내고, 아래 첨자는 그 항의 입력을 10진수로 읽은 값이다. 예를 들어 AB = 10₍₂₎ = 2₍₁₀₎이면 m₂이다. 최소항들의 합이므로 **Σ**를 쓴다.

$$
F = \overline{A}B + A\overline{B} + AB = m_1 + m_2 + m_3 = \Sigma m(1, 2, 3)
$$

| 2변수 A B | 최소항 | 기호 | | 3변수 A B C | 최소항 | 기호 |
|---|---|---|---|---|---|---|
| 0 0 | A̅B̅ | m₀ | | 0 0 0 | A̅B̅C̅ | m₀ |
| 0 1 | A̅B | m₁ | | 0 0 1 | A̅B̅C | m₁ |
| 1 0 | AB̅ | m₂ | | 0 1 0 | A̅BC̅ | m₂ |
| 1 1 | AB | m₃ | | 0 1 1 | A̅BC | m₃ |
| | | | | 1 0 0 | AB̅C̅ | m₄ |
| | | | | 1 0 1 | AB̅C | m₅ |
| | | | | 1 1 0 | ABC̅ | m₆ |
| | | | | 1 1 1 | ABC | m₇ |

| 4변수 A B C D | 최소항 | 기호 | | A B C D | 최소항 | 기호 |
|---|---|---|---|---|---|---|
| 0 0 0 0 | A̅B̅C̅D̅ | m₀ | | 1 0 0 0 | AB̅C̅D̅ | m₈ |
| 0 0 0 1 | A̅B̅C̅D | m₁ | | 1 0 0 1 | AB̅C̅D | m₉ |
| 0 0 1 0 | A̅B̅CD̅ | m₂ | | 1 0 1 0 | AB̅CD̅ | m₁₀ |
| 0 0 1 1 | A̅B̅CD | m₃ | | 1 0 1 1 | AB̅CD | m₁₁ |
| 0 1 0 0 | A̅BC̅D̅ | m₄ | | 1 1 0 0 | ABC̅D̅ | m₁₂ |
| 0 1 0 1 | A̅BC̅D | m₅ | | 1 1 0 1 | ABC̅D | m₁₃ |
| 0 1 1 0 | A̅BCD̅ | m₆ | | 1 1 1 0 | ABCD̅ | m₁₄ |
| 0 1 1 1 | A̅BCD | m₇ | | 1 1 1 1 | ABCD | m₁₅ |

### F와 F̅의 최소항식

F(A, B, C) = Σm(0, 1, 3, 5, 7)의 진리표는 다음과 같다.

| A B C | F | 최소항 | 기호 |
|---|:-:|---|---|
| 0 0 0 | 1 | A̅B̅C̅ | m₀ |
| 0 0 1 | 1 | A̅B̅C | m₁ |
| 0 1 0 | 0 | A̅BC̅ | m₂ |
| 0 1 1 | 1 | A̅BC | m₃ |
| 1 0 0 | 0 | AB̅C̅ | m₄ |
| 1 0 1 | 1 | AB̅C | m₅ |
| 1 1 0 | 0 | ABC̅ | m₆ |
| 1 1 1 | 1 | ABC | m₇ |

$`\mathrm{F(A, B, C) = \Sigma m(0, 1, 3, 5, 7) = \overline{A}\overline{B}\overline{C} + \overline{A}\overline{B}C + \overline{A}BC + A\overline{B}C + ABC}`$ \
F̅(A, B, C) = Σm(2, 4, 6) = A̅BC̅ + AB̅C̅ + ABC̅ ← 결과가 0인 행을 고른다

- F와 F̅는 서로를 부정한 관계이다: $`\mathrm{F = \overline{\overline{F}} = \overline{\Sigma m(2, 4, 6)}, \overline{F} = \overline{\Sigma m(0, 1, 3, 5, 7)}}`$

> **예제 5-5.** 진리표(F = 0, 1, 1, 1, 1, 1, 0, 0)로 F와 F̅를 최소항식으로 나타내라.
>
> - F(A, B, C) = Σm(1, 2, 3, 4, 5) = A̅B̅C + A̅BC̅ + A̅BC + AB̅C̅ + AB̅C
> - F̅(A, B, C) = Σm(0, 6, 7) = A̅B̅C̅ + ABC̅ + ABC

4변수의 예로 F(A, B, C, D) = Σm(0, 1, 5, 9, 11, 15)는 다음과 같이 쓸 수 있다.

$$
F = \overline{A}\overline{B}\overline{C}\overline{D} + \overline{A}\overline{B}\overline{C}D + \overline{A}B\overline{C}D + A\overline{B}\overline{C}D + A\overline{B}CD + ABCD
$$

> **예제 5-6.** F(A, B, C, D) = AB̅C + A̅B̅ + ABC̅D를 최소항식으로 변환하라.
>
> ★ 빠진 변수 X가 있으면 (X̅ + X) = 1을 곱해서 펼친다.
>
> - 1번째 항 AB̅C에는 D가 없으므로 (D̅ + D)를 곱한다: AB̅C = AB̅C(D̅ + D) = AB̅CD̅ + AB̅CD
> - 2번째 항 A̅B̅에는 C, D가 없으므로 (C̅ + C)(D̅ + D)를 곱한다: A̅B̅ = A̅B̅C̅D̅ + A̅B̅C̅D + A̅B̅CD̅ + A̅B̅CD
> - 3번째 항 ABC̅D는 이미 최소항이다.
>
> $`\mathrm{F = A\overline{B}C\overline{D} + A\overline{B}CD + \overline{A}\overline{B}\overline{C}\overline{D} + \overline{A}\overline{B}\overline{C}D + \overline{A}\overline{B}C\overline{D} + \overline{A}\overline{B}CD + AB\overline{C}D}`$ \
> = Σm(0, 1, 2, 3, 10, 11, 13)

---

## 2. 합의 곱과 최대항

### 합의 곱 (POS)

**합의 곱**은 입력 쪽 1단계가 OR 항(합의 항, sum term)으로 구성되고, 출력 쪽 2단계가 AND 항(곱의 항, product term)으로 만들어진 논리식이다. 각 합의 항은 하나 이상의 변수를 OR로 묶은 것이다.

POS의 여러 가지 예:

- (A + B̅ + C̅ + D̅)(A̅ + B + C + D̅)
- (A + B)(A + C)
- A(B + C)
- A + B (합의 항이 하나인 경우)
- A

### 최대항 (maxterm)

- **표준 합의 항**, 즉 모든 변수를 포함하는 OR 항을 **최대항**이라 한다. A, B, C, D 변수에서 A̅ + B + C + D̅, A + B + C + D가 표준 합의 항이다.
- **표준 합의 항의 곱**(product of standard sum terms)은 최대항들의 곱으로 이루어진 식이다.
- ★ 최대항은 변수가 **0이면 그대로(A)**, **1이면 보수(A̅)** 로 쓴다. 최소항과 반대이다. 그 행에서만 0이 되는 OR 항을 만들기 위해서이다.
- 최대항은 대문자 **M**으로 표시하고, 곱의 형태이므로 **Π**를 쓴다.

| 2변수 A B | 최대항 | 기호 | | 3변수 A B C | 최대항 | 기호 |
|---|---|---|---|---|---|---|
| 0 0 | A + B | M₀ | | 0 0 0 | A + B + C | M₀ |
| 0 1 | A + B̅ | M₁ | | 0 0 1 | A + B + C̅ | M₁ |
| 1 0 | A̅ + B | M₂ | | 0 1 0 | A + B̅ + C | M₂ |
| 1 1 | A̅ + B̅ | M₃ | | 0 1 1 | A + B̅ + C̅ | M₃ |
| | | | | 1 0 0 | A̅ + B + C | M₄ |
| | | | | 1 0 1 | A̅ + B + C̅ | M₅ |
| | | | | 1 1 0 | A̅ + B̅ + C | M₆ |
| | | | | 1 1 1 | A̅ + B̅ + C̅ | M₇ |

| 4변수 A B C D | 최대항 | 기호 | | A B C D | 최대항 | 기호 |
|---|---|---|---|---|---|---|
| 0 0 0 0 | A + B + C + D | M₀ | | 1 0 0 0 | A̅ + B + C + D | M₈ |
| 0 0 0 1 | A + B + C + D̅ | M₁ | | 1 0 0 1 | A̅ + B + C + D̅ | M₉ |
| 0 0 1 0 | A + B + C̅ + D | M₂ | | 1 0 1 0 | A̅ + B + C̅ + D | M₁₀ |
| 0 0 1 1 | A + B + C̅ + D̅ | M₃ | | 1 0 1 1 | A̅ + B + C̅ + D̅ | M₁₁ |
| 0 1 0 0 | A + B̅ + C + D | M₄ | | 1 1 0 0 | A̅ + B̅ + C + D | M₁₂ |
| 0 1 0 1 | A + B̅ + C + D̅ | M₅ | | 1 1 0 1 | A̅ + B̅ + C + D̅ | M₁₃ |
| 0 1 1 0 | A + B̅ + C̅ + D | M₆ | | 1 1 1 0 | A̅ + B̅ + C̅ + D | M₁₄ |
| 0 1 1 1 | A + B̅ + C̅ + D̅ | M₇ | | 1 1 1 1 | A̅ + B̅ + C̅ + D̅ | M₁₅ |

2변수 논리식 (A + B)(A + B̅)(A̅ + B)를 최대항식으로 나타내면 다음과 같다.

$$
F(A, B) = (A + B)(A + \overline{B})(\overline{A} + B) = M_0 \cdot M_1 \cdot M_2 = \Pi M(0, 1, 2)
$$

| A | B | F |
|:-:|:-:|:-:|
| 0 | 0 | 0 |
| 0 | 1 | 0 |
| 1 | 0 | 0 |
| 1 | 1 | 1 |

- ★ 최대항식은 최소항과 반대로 **출력이 0인 행**을 골라 최대항으로 만들고, 이들을 **AND**로 결합한 POS이다.

> **예제 5-7.** F(A, B, C) = ΠM(0, 1, 3, 5, 7)을 진리표로 만들고 논리식을 구하라.
>
> | A B C | F | 최대항 | 기호 |
> |---|:-:|---|---|
> | 0 0 0 | 0 | A + B + C | M₀ |
> | 0 0 1 | 0 | A + B + C̅ | M₁ |
> | 0 1 0 | 1 | A + B̅ + C | M₂ |
> | 0 1 1 | 0 | A + B̅ + C̅ | M₃ |
> | 1 0 0 | 1 | A̅ + B + C | M₄ |
> | 1 0 1 | 0 | A̅ + B + C̅ | M₅ |
> | 1 1 0 | 1 | A̅ + B̅ + C | M₆ |
> | 1 1 1 | 0 | A̅ + B̅ + C̅ | M₇ |
>
> F가 0인 항을 모두 찾아 최대항식으로 나타내면
>
> $`\mathrm{F = (A + B + C)(A + B + \overline{C})(A + \overline{B} + \overline{C})(\overline{A} + B + \overline{C})(\overline{A} + \overline{B} + \overline{C})}`$

> **예제 5-8.** F(A, B, C, D) = (A + B̅ + C)(B̅ + C + D̅)(A + B̅ + C̅ + D)를 최대항식으로 변환하라.
>
> ★ 빠진 변수 X가 있으면 XX̅ = 0을 **더한** 뒤 분배 법칙 ⓯(A + BC = (A + B)(A + C), [6-2](6-2-boolean-laws.md#교환--결합--분배-법칙))을 적용한다. 최소항에서 (X̅ + X)를 곱한 것의 쌍대이다.
>
> - 1번째 항: A + B̅ + C = A + B̅ + C + DD̅ = (A + B̅ + C + D̅)(A + B̅ + C + D)
> - 2번째 항: B̅ + C + D̅ = AA̅ + B̅ + C + D̅ = (A̅ + B̅ + C + D̅)(A + B̅ + C + D̅)
> - 3번째 항 A + B̅ + C̅ + D는 이미 최대항이다.
>
> 겹치는 (A + B̅ + C + D̅)는 한 번만 쓴다(A · A = A).
>
> $`\mathrm{F = (A + \overline{B} + C + \overline{D})(A + \overline{B} + C + D)(\overline{A} + \overline{B} + C + \overline{D})(A + \overline{B} + \overline{C} + D)}`$ \
> = ΠM(4, 5, 6, 13)

---

## 3. 최소항과 최대항의 관계

최소항은 출력이 1인 항을 SOP로, 최대항은 출력이 0인 항을 POS로 나타낸 것이다. ★ 같은 행의 최소항과 최대항은 **서로 보수**이다: **Mᵢ = m̅ᵢ**

| A B C | F | F̅ | 최소항 | 기호 | 최대항 | 기호 | 관계 |
|---|:-:|:-:|---|---|---|---|---|
| 0 0 0 | 0 | 1 | A̅B̅C̅ | m₀ | A + B + C | M₀ | M₀ = m̅₀ |
| 0 0 1 | 1 | 0 | A̅B̅C | m₁ | A + B + C̅ | M₁ | M₁ = m̅₁ |
| 0 1 0 | 1 | 0 | A̅BC̅ | m₂ | A + B̅ + C | M₂ | M₂ = m̅₂ |
| 0 1 1 | 1 | 0 | A̅BC | m₃ | A + B̅ + C̅ | M₃ | M₃ = m̅₃ |
| 1 0 0 | 1 | 0 | AB̅C̅ | m₄ | A̅ + B + C | M₄ | M₄ = m̅₄ |
| 1 0 1 | 1 | 0 | AB̅C | m₅ | A̅ + B + C̅ | M₅ | M₅ = m̅₅ |
| 1 1 0 | 0 | 1 | ABC̅ | m₆ | A̅ + B̅ + C | M₆ | M₆ = m̅₆ |
| 1 1 1 | 0 | 1 | ABC | m₇ | A̅ + B̅ + C̅ | M₇ | M₇ = m̅₇ |

F를 최소항식으로 나타낸 뒤 **이중부정**하고 안쪽에 드모르간의 정리를 적용하면 최대항식이 나온다.

F(A, B, C) = Σm(1, 2, 3, 4, 5) \
$`\mathrm{= \overline{A}\overline{B}C + \overline{A}B\overline{C} + \overline{A}BC + A\overline{B}\overline{C} + A\overline{B}C}`$ \
$`\mathrm{= \overline{\overline{\overline{A}\overline{B}C + \overline{A}B\overline{C} + \overline{A}BC + A\overline{B}\overline{C} + A\overline{B}C}}}`$ \
$`\mathrm{= \overline{\overline{\overline{A}\overline{B}C} \cdot  \overline{\overline{A}B\overline{C}} \cdot  \overline{\overline{A}BC} \cdot  \overline{A\overline{B}\overline{C}} \cdot  \overline{A\overline{B}C}}}`$ \
$`\mathrm{= \overline{(A + B + \overline{C})(A + \overline{B} + C)(A + \overline{B} + \overline{C})(\overline{A} + B + C)(\overline{A} + B + \overline{C})}}`$ \
$`\mathrm{= \overline{\Pi M(1, 2, 3, 4, 5)}}`$

즉 F의 최소항식 Σm(1, 2, 3, 4, 5)는 F̅의 최대항식 ΠM(1, 2, 3, 4, 5)를 부정한 식이다. 실제로는 같은 식이지만 최소항과 최대항은 표기가 부정 관계이다. 정리하면 다음과 같다.

$$
F = \Sigma m(1,2,3,4,5) = \overline{\Pi M(1,2,3,4,5)} = \Pi M(0,6,7) = \overline{\Sigma m(0,6,7)}
$$

$$
\overline{F} = \Sigma m(0,6,7) = \overline{\Pi M(0,6,7)} = \Pi M(1,2,3,4,5) = \overline{\Sigma m(1,2,3,4,5)}
$$

- ★ **같은 함수의 Σm과 ΠM은 번호가 서로 겹치지 않고 합쳐서 전체가 된다.** F = Σm(1, 2, 3, 4, 5) = ΠM(0, 6, 7)
- 최소항을 부정하면 최대항 형식이 되고, 최대항을 부정하면 최소항 형식이 된다.
- 회로를 간소화할 수 있는 방향으로 최소항과 최대항을 골라 쓰면 되며, 일반적으로 **최소항을 선호**한다.

> **예제 5-9.** F(A, B, C) = ΠM(0, 2, 3, 7)을 최소항식으로 바꾸고, F̅도 최소항식과 최대항식으로 나타내라.
>
> $`\mathrm{F = \Pi M(0, 2, 3, 7) = (A + B + C)(A + \overline{B} + C)(A + \overline{B} + \overline{C})(\overline{A} + \overline{B} + \overline{C})}`$ \
> $`\mathrm{= \overline{\overline{(A + B + C)(A + \overline{B} + C)(A + \overline{B} + \overline{C})(\overline{A} + \overline{B} + \overline{C})}}}`$ \
> $`\mathrm{= \overline{\overline{A}\overline{B}\overline{C} + \overline{A}B\overline{C} + \overline{A}BC + ABC} = \overline{\Sigma m(0, 2, 3, 7)}}`$ \
> = Σm(1, 4, 5, 6) \
> $`\mathrm{= \overline{A}\overline{B}C + A\overline{B}\overline{C} + A\overline{B}C + AB\overline{C}}`$
>
> $`\mathrm{\overline{F} = \overline{\Pi M(0, 2, 3, 7)} = \Sigma m(0, 2, 3, 7) = \overline{\Sigma m(1, 4, 5, 6)} = \Pi M(1, 4, 5, 6)}`$

---

## 연습문제

**15.** 다음 식을 최소항식으로 확장하여 표현하라.

① F(A, B, C) = AB̅ + B̅C̅ \
② F(A, B, C) = A̅ + BC + B̅C̅ \
③ F(A, B, C, D) = AB̅C + BD + A̅D̅

<details><summary>풀이</summary>

빠진 변수를 (X + X̅)로 곱해 넣거나, 각 곱항이 1이 되는 행 번호를 모두 모은다([최소항의 기호 표기](#최소항의-기호-표기)).

- ① AB̅ → 4, 5이고 B̅C̅ → 0, 4이므로 F = Σm(0, 4, 5)
- ② A̅ → 0\~3, BC → 3, 7, B̅C̅ → 0, 4이므로 F = Σm(0, 1, 2, 3, 4, 7)
- ③ AB̅C → 10, 11, BD → 5, 7, 13, 15, A̅D̅ → 0, 2, 4, 6이므로 F = Σm(0, 2, 4, 5, 6, 7, 10, 11, 13, 15)

</details>

**16.** 다음 논리식의 진리표를 구하고 최소항식과 최대항식으로 나타내라.

① F(X, Y, Z) = (XY + Z)(Y + XZ) \
② F(A, B, C) = (A̅ + B)(B̅ + C) \
③ F(W, X, Y, Z) = Y̅Z + WXY̅ + WXZ̅ + W̅X̅Z \
④ F(A, B, C) = A + B̅C \
⑤ F(A, B, C, D) = A̅C̅D̅ + A̅CD̅ + BC \
⑥ F(W, X, Y, Z) = WXY̅ + XY̅Z + WX̅Z̅

<details><summary>풀이</summary>

진리표에서 F = 1인 행이 최소항, F = 0인 행이 최대항이다. 두 번호 목록은 서로를 채운다([3. 최소항과 최대항의 관계](#3-최소항과-최대항의-관계)).

| 함수 | 최소항식 | 최대항식 |
|:-:|---|---|
| ① | Σm(3, 5, 6, 7) | ΠM(0, 1, 2, 4) |
| ② | Σm(0, 1, 3, 7) | ΠM(2, 4, 5, 6) |
| ③ | Σm(1, 3, 5, 9, 12, 13, 14) | ΠM(0, 2, 4, 6, 7, 8, 10, 11, 15) |
| ④ | Σm(1, 4, 5, 6, 7) | ΠM(0, 2, 3) |
| ⑤ | Σm(0, 2, 4, 6, 7, 14, 15) | ΠM(1, 3, 5, 8, 9, 10, 11, 12, 13) |
| ⑥ | Σm(5, 8, 10, 12, 13) | ΠM(0, 1, 2, 3, 4, 6, 7, 9, 11, 14, 15) |

</details>

**19.** 동전 3개는 각각 앞면과 뒷면을 가지고 있다. 동전 3개를 A, B, C라고 하고, 앞면에 대한 논리 변수를 1, 뒷면은 0으로 한다. 동전을 던진 후에 동전 중 단지 하나만 앞면일 때 1이 되는 논리 함수 F(A, B, C)를 고려한다.

① 진리표를 구하라. \
② 출력 F를 최소항 기호로 나타내라. \
③ 출력 F를 최대항 기호로 나타내라.

<details><summary>풀이</summary>

- ① ABC = 000부터 111까지 F = 0, 1, 1, 0, 1, 0, 0, 0
- ② 1이 하나뿐인 행은 001, 010, 100이므로 F = Σm(1, 2, 4)
- ③ 나머지 행이 최대항이므로 F = ΠM(0, 3, 5, 6, 7) ([최대항 (maxterm)](#최대항-maxterm))

</details>

## 기출문제

**106.** 다음의 진리표에 해당하는 논리식은?

| A | B | C | F |
|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 |
| 0 | 0 | 1 | 0 |
| 0 | 1 | 0 | 0 |
| 0 | 1 | 1 | 1 |
| 1 | 0 | 0 | 0 |
| 1 | 0 | 1 | 1 |
| 1 | 1 | 0 | 1 |
| 1 | 1 | 1 | 1 |

① F = ABC + ABC̅ + AB̅C + A̅BC \
② F = ABC + AB̅C + AB̅C + A̅BC \
③ F = ABC + ABC̅ + A̅BC + A̅BC \
④ F = ABC + ABC̅ + AB̅C + AB̅C

<details><summary>정답과 풀이</summary>

**①** — F = 1인 행은 011, 101, 110, 111이므로 A̅BC + AB̅C + ABC̅ + ABC이다([1. 곱의 합과 최소항](#1-곱의-합과-최소항)).

</details>

**107.** 다음 진리표를 곱의 합 형식으로 표현한 것은?

| A | B | C | F |
|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 |
| 0 | 0 | 1 | 1 |
| 0 | 1 | 0 | 0 |
| 0 | 1 | 1 | 1 |
| 1 | 0 | 0 | 0 |
| 1 | 0 | 1 | 1 |
| 1 | 1 | 0 | 1 |
| 1 | 1 | 1 | 0 |

① F(A, B, C) = Σm(1, 2, 5, 6) \
② F(A, B, C) = Σm(1, 3, 5, 6) \
③ F(A, B, C) = Σm(1, 4, 5, 6) \
④ F(A, B, C) = Σm(3, 5, 6, 7)

<details><summary>정답과 풀이</summary>

**②** — F = 1인 행 번호는 1, 3, 5, 6이다.

</details>

**108.** 다음 중 최소항에 대해 바르게 설명한 것은?

① 출력값이 0인 부분 \
② 출력값이 그 자체인 부분 \
③ 출력값이 1인 부분 \
④ 출력값이 OR 형태로 결합된 부분

<details><summary>정답과 풀이</summary>

**③** — 최소항은 출력이 1인 행을 나타내는 곱항이다. 출력이 0인 행은 최대항으로 나타낸다.

</details>

**109.** A, B 2개의 변수로 구성된 논리 함수의 최소항에 속하지 않는 것은?

① AB \
② AB̅ \
③ $`\mathrm{\overline{AB}}`$ \
④ A̅B

<details><summary>정답과 풀이</summary>

**③** — 최소항은 모든 변수가 한 번씩(원래 꼴 또는 보수 꼴로) 들어간 곱항이다. $`\mathrm{\overline{AB} = \overline{A} + \overline{B}}`$는 곱항이 아니다.

</details>

**110.** 다음 논리회로의 구성은?

![NAND 2개 뒤에 입력 부정 OR](images/gi6-110.svg)

① XOR 회로 \
② XNOR 회로 \
③ OR-AND 회로 \
④ AND-OR 회로

<details><summary>정답과 풀이</summary>

**④** — 입력을 부정한 OR가 NAND 출력을 다시 부정하므로 Y = AB + CD, 곧 AND-OR 회로다([6-3 AND-OR 회로](6-3-circuit-expression-conversion.md#and-or-회로)).

</details>

**111.** 다음 논리회로에 대한 진리표는?

![AND(A, B) 뒤에 B와 OR](images/gi6-111.svg)

| A | B | ① X | ② X | ③ X | ④ X |
|:-:|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 | 0 | 1 |
| 0 | 1 | 1 | 1 | 0 | 0 |
| 1 | 0 | 1 | 0 | 0 | 1 |
| 1 | 1 | 1 | 1 | 1 | 0 |

<details><summary>정답과 풀이</summary>

**②** — X = AB + B = B이므로 X는 B와 같은 0, 1, 0, 1이다.

</details>

**116.** 불 함수 F = A + B̅C를 최소항의 합으로 바르게 표시한 것은?

① F(A, B, C) = Σm(1, 4, 5, 6, 7) \
② F(A, B, C) = Σm(1, 2, 3, 6, 7) \
③ F(A, B, C) = Σm(1, 3, 5, 6, 7) \
④ F(A, B, C) = Σm(1, 2, 4, 6, 7)

<details><summary>정답과 풀이</summary>

**①** — A → 4\~7이고 B̅C → 1, 5이므로 Σm(1, 4, 5, 6, 7)이다.

</details>

**117.** 다음 논리식을 최대항으로 나타낸 것은?

F = A + BC

① (A + B + C)(A̅ + B + C)(A + B + C̅) \
② (A + B + C)(A + B̅ + C)(A + B + C̅) \
③ (A + B + C)(A + B + C̅)(A + B̅ + C)(A̅ + B + C̅) \
④ (A + B + C)(A + B + C̅)(A + B̅ + C̅)(A̅ + B + C̅)

<details><summary>정답과 풀이</summary>

**②** — F = Σm(3, 4, 5, 6, 7)이므로 F = ΠM(0, 1, 2) = (A + B + C)(A + B + C̅)(A + B̅ + C)이다([2. 합의 곱과 최대항](#2-합의-곱과-최대항)).

</details>

**118.** F(X, Y, Z) = Σm(0, 2, 3, 4, 7)인 논리식이 있다. 이것을 F(X, Y, Z) = ΠM( )의 형식으로 표현하면?

① ΠM(1, 3, 6) \
② ΠM(1, 5, 6) \
③ ΠM(1, 6) \
④ ΠM(5, 6)

<details><summary>정답과 풀이</summary>

**②** — 최소항에 없는 번호 1, 5, 6이 최대항이 된다.

</details>

**119.** F(A, B, C) = Σm(1, 2, 3, 5)일 때 F를 바르게 나타낸 것은?

ⓐ Σm(1, 4, 6, 7) \
ⓑ Σm(1, 2, 3, 5) \
ⓒ ΠM(1, 2, 3, 5) \
ⓓ ΠM(0, 4, 6, 7)

① ⓐ, ⓒ \
② ⓐ, ⓓ \
③ ⓑ, ⓒ \
④ ⓑ, ⓓ

<details><summary>정답과 풀이</summary>

**④** — F는 최소항 1, 2, 3, 5의 합이고, 나머지 번호 0, 4, 6, 7의 최대항의 곱이다.

</details>

**120.** F(A, B, C) = Σm(1, 2, 3, 5)일 때 F̅를 바르게 나타낸 것은?

ⓐ Σm(0, 4, 6, 7) \
ⓑ Σm(1, 2, 3, 5) \
ⓒ ΠM(1, 2, 3, 5) \
ⓓ ΠM(0, 4, 6, 7)

① ⓐ, ⓒ \
② ⓐ, ⓓ \
③ ⓑ, ⓒ \
④ ⓑ, ⓓ

<details><summary>정답과 풀이</summary>

**①** — F̅는 F가 0인 행 0, 4, 6, 7의 최소항 합이고, F가 1인 행 1, 2, 3, 5의 최대항 곱이다.

</details>

---

[🏠 6주차 학습 가이드](README.md) · [◀ 6-3. 논리회로와 논리식의 변환](6-3-circuit-expression-conversion.md)
