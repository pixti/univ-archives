# 10-3. 비교기 (7.2)

[🏠 10주차 학습 가이드](README.md) · [◀ 10-2. 병렬 가감산기와 BCD 가산기](10-2-parallel-and-bcd-adders.md)

---

**2진 비교기**(comparator)는 두 2진수 값의 크기를 비교하는 회로이다.

## 1. 1비트 비교기

| A | B | A = B (F₁) | A ≠ B (F₂) | A > B (F₃) | A < B (F₄) |
|:-:|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 1 | 0 | 0 | 0 |
| 0 | 1 | 0 | 1 | 0 | 1 |
| 1 | 0 | 0 | 1 | 1 | 0 |
| 1 | 1 | 1 | 0 | 0 | 0 |

$$
F_1 = \overline{A \oplus B}, \quad F_2 = A \oplus B, \quad F_3 = A\overline{B}, \quad F_4 = \overline{A}B
$$

- A = B는 **XNOR**, A ≠ B는 **XOR**, A > B는 B에 부정 입력을 붙인 AND, A < B는 A에 부정 입력을 붙인 AND이다.
- [4-4](../week04-logic-gates/4-4-exclusive-gates.md#2-xnor-게이트)에서 XNOR를 "일치 회로"라고 부른 이유가 바로 이것이다.

---

## 2. 2비트 비교기

A = A₂A₁, B = B₂B₁을 비교한다. 진리표의 16행을 4변수 카르노 맵(행 A₂A₁, 열 B₂B₁)으로 옮겨 각 출력을 구한다.

| 출력 | 1인 칸 | 논리식 |
|---|---|---|
| **F₁ (A = B)** | 대각선 4칸(0, 5, 15, 10) | A̅₂A̅₁B̅₂B̅₁ + A̅₂A₁B̅₂B₁ + A₂A₁B₂B₁ + A₂A̅₁B₂B̅₁ = **$`\mathrm{\overline{A_{2} \oplus  B_{2}} \cdot  \overline{A_{1} \oplus  B_{1}}}`$** |
| **F₂ (A ≠ B)** | 대각선을 뺀 12칸 | A₂B̅₂ + A̅₂B₂ + A₁B̅₁ + A̅₁B₁ = **(A₂ ⊕ B₂) + (A₁ ⊕ B₁)** |
| **F₃ (A > B)** | 대각선 아래 6칸 | **A₂B̅₂ + A₁B̅₂B̅₁ + A₂A₁B̅₁** |
| **F₄ (A < B)** | 대각선 위 6칸 | **A̅₂B₂ + A̅₂A̅₁B₁ + A̅₁B₂B₁** |

F₁의 정리 과정은 다음과 같다.

$`\mathrm{F_{1} = \overline{A}_{2}\overline{B}_{2}(\overline{A}_{1}\overline{B}_{1} + A_{1}B_{1}) + A_{2}B_{2}(A_{1}B_{1} + \overline{A}_{1}\overline{B}_{1})}`$ \
$`\mathrm{= \overline{A}_{2}\overline{B}_{2} \cdot  \overline{A_{1} \oplus  B_{1}} + A_{2}B_{2} \cdot  \overline{A_{1} \oplus  B_{1}}}`$ \
$`\mathrm{= (\overline{A}_{2}\overline{B}_{2} + A_{2}B_{2}) \cdot  \overline{A_{1} \oplus  B_{1}}}`$ \
$`\mathrm{= \overline{A_{2} \oplus  B_{2}} \cdot  \overline{A_{1} \oplus  B_{1}}}`$

- ★ "두 수가 같다"는 **모든 자리가 같다**는 뜻이므로 자리별 XNOR를 AND한다. "다르다"는 **한 자리라도 다르다**는 뜻이므로 자리별 XOR를 OR한다.
- F₃ = A₂B̅₂ + A₁B̅₂B̅₁ + A₂A₁B̅₁은 "상위 비트에서 A가 크다" 또는 "하위 비트에서 A가 크고 상위 비트가 A를 막지 않는다"는 뜻이다.
- 회로는 XNOR 2개 + AND(F₁), XOR 2개 + OR(F₂), AND 3개 + OR(F₃), AND 3개 + OR(F₄)로 이루어진다.

---

## 3. IC 7485 (4비트 크기 비교기)

IC 7485는 4비트 2진 비교기로, A₃\~A₀과 B₃\~B₀의 크기를 비교한다. A₃와 B₃가 MSB이다.

| 입력 A₃B₃ | A₂B₂ | A₁B₁ | A₀B₀ | AGBI | ALBI | AEBI | AGBO | ALBO | AEBO |
|---|---|---|---|:-:|:-:|:-:|:-:|:-:|:-:|
| A₃ > B₃ | × | × | × | × | × | × | 1 | 0 | 0 |
| A₃ < B₃ | × | × | × | × | × | × | 0 | 1 | 0 |
| A₃ = B₃ | A₂ > B₂ | × | × | × | × | × | 1 | 0 | 0 |
| A₃ = B₃ | A₂ < B₂ | × | × | × | × | × | 0 | 1 | 0 |
| = | = | A₁ > B₁ | × | × | × | × | 1 | 0 | 0 |
| = | = | A₁ < B₁ | × | × | × | × | 0 | 1 | 0 |
| = | = | = | A₀ > B₀ | × | × | × | 1 | 0 | 0 |
| = | = | = | A₀ < B₀ | × | × | × | 0 | 1 | 0 |
| = | = | = | = | 1 | 0 | 0 | 1 | 0 | 0 |
| = | = | = | = | 0 | 1 | 0 | 0 | 1 | 0 |
| = | = | = | = | 0 | 0 | 1 | 0 | 0 | 1 |
| = | = | = | = | 0 | 1 | 1 | 0 | 0 | 1 |
| = | = | = | = | 1 | 0 | 1 | 0 | 0 | 1 |
| = | = | = | = | 1 | 1 | 1 | 0 | 0 | 1 |
| = | = | = | = | 1 | 1 | 0 | 0 | 0 | 0 |
| = | = | = | = | 0 | 0 | 0 | 1 | 1 | 0 |

- ★ **상위 비트부터** 비교한다. 상위 비트가 다르면 하위 비트와 관계없이 결과가 정해진다.
- 네 비트가 모두 같을 때만 **다단 입력**(cascade input) AGBI, ALBI, AEBI가 결과를 정한다.
- 마지막 다섯 행은 제조사에서 정의한 비정상적인 입력이다. AGBI나 ALBI보다 AEBI에 우선순위를 두고 정의한 것으로 보인다.

| 약어 | 뜻 |
|---|---|
| AGBI | A Greater than B Input |
| ALBI | A Less than B Input |
| AEBI | A Equal B Input |
| AGBO | A Greater than B Output |
| ALBO | A Less than B Output |
| AEBO | A Equal B Output |

### 다단 연결 (16비트 비교)

다단 입력은 4비트가 넘는 2진수를 비교할 때 쓴다.

![7485 4개를 직렬 연결한 16비트 비교기](images/10-3-7485-cascade.svg)

- 확장 입력 AGBI, ALBI, AEBI는 LSB 쪽으로 입력된다. 즉 **아랫단의 AGBO, ALBO, AEBO 출력이 윗단의 AGBI, ALBI, AEBI 입력**이 된다.
- **맨 아랫단의 AGBI, ALBI는 0을, AEBI는 1을** 입력한다. 하위 비트가 없으므로 "같다"로 시작하는 것이다.

> **예제 7-2.** IC 7485에 다음 입력이 들어올 때 각 시간 구간의 출력은?
>
> | 구간 | A₃A₂A₁A₀ | B₃B₂B₁B₀ | 출력 |
> |--:|---|---|---|
> | 1 | 0000 | 0001 | A < B |
> | 2 | 1011 | 1011 | A = B |
> | 3 | 1100 | 1001 | A > B |
> | 4 | 0110 | 1110 | A < B |
> | 5 | 0010 | 1000 | A < B |
> | 6 | 1001 | 0011 | A > B |
> | 7 | 0100 | 0100 | A = B |
> | 8 | 1010 | 1011 | A < B |
>
> 출력 파형은 해당 구간에서 그 출력만 High이고 나머지는 Low이다.

---

## 연습문제

**28.** 4입력 x₁, x₀, y₁, y₀가 x₁ = y₁ & x₀ = y₀일 때만 출력 F가 1이 되는 조합논리회로를 설계하라.

<details><summary>풀이</summary>

두 비트가 같은지는 XNOR로 판별하므로 자리마다 XNOR를 구해 AND로 묶는다.

<b>$`\mathrm{F = \overline{x_{1} \oplus  y_{1}} \cdot  \overline{x_{0} \oplus  y_{0}}}`$</b>

2비트 비교기의 A = B 출력([2. 2비트 비교기](#2-2비트-비교기))과 같다.

</details>

## 기출문제

**44.** 2개의 데이터를 비교하는 데 적합한 논리 연산은?

① AND \
② OR \
③ NOR \
④ XOR

<details><summary>정답과 풀이</summary>

**④** — XOR는 두 비트가 다를 때만 1이므로 같은지 다른지를 바로 알려 준다([1. 1비트 비교기](#1-1비트-비교기)).

</details>

**45.** 다음 논리회로는 무엇인가?

![XNOR 게이트 1개와 NOT을 붙인 AND 게이트 2개로 된 회로](images/gi10-45.svg)

① 가산기 \
② 디코더 \
③ 비교기 \
④ 인코더

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{X = \overline{A \oplus  B}}`$는 A = B, Y = AB̅는 A > B, Z = A̅B는 A < B일 때 1이므로 1비트 비교기이다.

</details>

**46.** 다음 중 X, Y 두 입력을 갖는 2진 비교기에 대한 내용으로 틀린 것은?

① X = Y일 때, $`\mathrm{\overline{X \oplus  Y}}`$ \
② X ≠ Y일 때, X ⊕ Y \
③ X > Y일 때, XY̅ \
④ X < Y일 때, X̅Y̅

<details><summary>정답과 풀이</summary>

**④** — X < Y는 X = 0, Y = 1인 경우뿐이므로 X̅Y이다. X̅Y̅는 X = Y = 0일 때만 1이다.

</details>

**47.** 다음 비교 회로에서 논리 F₁의 기능은?

![AND 게이트 4개와 OR 게이트 1개로 된 비교 회로](images/gi10-47.svg)

① A = B \
② A > B \
③ A < B \
④ A ≥ B

<details><summary>정답과 풀이</summary>

**①** — $`\mathrm{F_{1} = AB + \overline{A}\overline{B} = \overline{A \oplus  B}}`$이므로 두 입력이 같을 때 1이다. F₂ = AB̅는 A > B, F₃ = A̅B는 A < B이다.

</details>

**48.** 2진 비교기의 구성요소를 맞게 설명한 것은?

| A | B | A = B | A > B | A < B |
|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 1 | 0 | 0 |
| 0 | 1 | 0 | 0 | 1 |
| 1 | 0 | 0 | 1 | 0 |
| 1 | 1 | 1 | 0 | 0 |

① 인버터 2개, NOR 게이트 2개, NAND 게이트 1개 \
② 인버터 2개, AND 게이트 1개, NOR 게이트 2개 \
③ 인버터 2개, AND 게이트 2개, XNOR 게이트 1개 \
④ 인버터 2개, NAND 게이트 2개, XOR 게이트 1개

<details><summary>정답과 풀이</summary>

**③** — A = B는 XNOR 1개, A > B = AB̅와 A < B = A̅B는 인버터 2개와 AND 2개로 만든다.

</details>

**49.** 다음 1비트를 비교하는 진리표에서 a, b, c에 알맞은 값은?

| A | B | A > B | A = B | A < B |
|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 1 | 0 |
| 0 | 1 | 0 | 0 | (a) |
| 1 | 0 | 1 | (b) | 0 |
| 1 | 1 | (c) | 1 | 0 |

① a = 0, b = 0, c = 0 \
② a = 1, b = 0, c = 0 \
③ a = 1, b = 0, c = 1 \
④ a = 0, b = 0, c = 1

<details><summary>정답과 풀이</summary>

**②** — 0 < 1이므로 a = 1, 1 ≠ 0이므로 b = 0, 1 = 1이므로 A > B인 c = 0이다.

</details>

**50.** A > B일 때 Y = 1인 회로는?

![보기 ①\~④의 회로](images/gi10-50.svg)

<details><summary>정답과 풀이</summary>

**③** — A > B는 A = 1, B = 0일 때뿐이므로 Y = AB̅, 곧 B에만 버블이 있는 AND이다. ①은 A̅ + B, ②는 A̅B, ④는 $`\mathrm{\overline{A\overline{B} + \overline{A}B}}`$로 A = B일 때 1이다.

</details>

**51.** 두 입력 A, B를 비교하여 출력(Y)을 발생하는 회로의 논리식으로 옳지 않은 것은?

① Y(A > B) = AB̅ \
② Y(A < B) = A̅B \
③ $`\mathrm{Y(A = B) = \overline{A \oplus  B}}`$ \
④ Y(A > B) = A ⊕ B

<details><summary>정답과 풀이</summary>

**④** — A ⊕ B는 A > B와 A < B를 모두 1로 만드는 A ≠ B의 식이다.

</details>

**52.** 두 입력을 비교해 A > B이면 출력이 1, A ≤ B이면 출력이 0이 되는 조건을 만족하는 논리식은?

① AB̅ \
② AB \
③ A + B \
④ A + B̅

<details><summary>정답과 풀이</summary>

**①** — 출력이 1인 경우는 A = 1, B = 0 하나뿐이므로 AB̅이다.

</details>

**53.** 다음 중 두 입력 A와 B를 비교하여 B > A 및 A = B이면 출력(Y)이 1, 그리고 A > B이면 출력(Y)이 0이 되는 논리회로를 설계할 때, 조건을 만족하는 논리회로는?

![보기 ①\~④의 게이트](images/gi10-53.svg)

<details><summary>정답과 풀이</summary>

**④** — Y는 A > B(AB̅)일 때만 0이므로 $`\mathrm{Y = \overline{A\overline{B}} = \overline{A} + B}`$이다. A에 버블이 있는 OR 게이트가 이 식이다.

</details>

**54.** 2개의 6비트 데이터를 위한 비교기를 만들려면 몇 개의 XNOR 게이트가 필요한가?

① 2개 \
② 3개 \
③ 6개 \
④ 12개

<details><summary>정답과 풀이</summary>

**③** — 두 수가 같은지 보려면 자리마다 XNOR 하나로 같은지 확인하고 그 결과를 AND한다. 6비트이므로 6개이다.

</details>

**55.** XOR 논리회로가 응용되고 있는 것이 아닌 것은?

① 가산기 \
② 감산기 \
③ 비교기 \
④ 기억 장치

<details><summary>정답과 풀이</summary>

**④** — 가산기의 합, 감산기의 차, 비교기의 같음 판별에는 XOR가 쓰이지만, 기억 장치는 플립플롭으로 만든다.

</details>

---

[🏠 10주차 학습 가이드](README.md) · [◀ 10-2. 병렬 가감산기와 BCD 가산기](10-2-parallel-and-bcd-adders.md)
