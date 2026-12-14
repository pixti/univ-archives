# 8-1. 불 대수 법칙을 이용한 논리식의 간소화 (5.6)

[🏠 8주차 학습 가이드](README.md) · 다음: [8-2. 2 · 3 · 4변수 카르노 맵 ▶](8-2-kmap-2-3-4-variables.md)

---

[6-2](../week06-boolean-algebra/6-2-boolean-laws.md)의 불 대수 법칙으로 논리식을 간소화한다. [6-4](../week06-boolean-algebra/6-4-sop-and-pos.md#최소항-minterm)에서 "같은 결과를 만드는 식"으로 소개했던 다음 네 식이 어떤 관계인지 간소화하며 살펴본다.

1. A̅BC̅ + A̅BC + AB̅C̅ + AB̅C + ABC
2. A̅B + AB̅ + ABC
3. A̅B + AB̅ + AC
4. A̅B + AB̅ + BC

## 1. 최소항식에서 출발하는 간소화

최소항식 ①은 모든 항을 간소화하지 않고 그대로 나타낸 것이므로 간소화할 여지가 남아 있다. 1번째 항과 2번째 항, 3번째 항과 4번째 항을 묶으면 각각 C 변수가 없어진다.

$`\mathrm{\overline{A}B\overline{C} + \overline{A}BC + A\overline{B}\overline{C} + A\overline{B}C + ABC}`$ \
$`\mathrm{= (\overline{A}B\overline{C} + \overline{A}BC) + (A\overline{B}\overline{C} + A\overline{B}C) + ABC}`$ \
$`\mathrm{= \overline{A}B(\overline{C} + C) + A\overline{B}(\overline{C} + C) + ABC}`$ \
$`\mathrm{= \overline{A}B \cdot  1 + A\overline{B} \cdot  1 + ABC}`$ \
= A̅B + AB̅ + ABC ← ②

★ 핵심은 **한 변수만 다른 두 항을 묶으면 그 변수가 사라진다**는 것이다: XY + XY̅ = X(Y + Y̅) = X

### 같은 항을 더해서 간소화하기

②는 최소화된 것처럼 보이지만 아직 아니다. ABC 항에서 변수 하나를 더 줄일 수 있다. ABC와 변수 하나만 다른 항을 찾으면 그 항과 ABC가 줄어든다.

[6-2](../week06-boolean-algebra/6-2-boolean-laws.md#항등--누승--보간--이중부정-법칙)의 법칙 ❺ A + A = A에 따르면 같은 항을 여러 번 더해도 값은 변하지 않는다. 그래서 ABC와 변수 하나만 다른 **AB̅C를 하나 더 추가**한다.

$`\mathrm{\overline{A}B\overline{C} + \overline{A}BC + A\overline{B}\overline{C} + A\overline{B}C + ABC + A\overline{B}C}`$ \
$`\mathrm{= (\overline{A}B\overline{C} + \overline{A}BC) + (A\overline{B}\overline{C} + A\overline{B}C) + (ABC + A\overline{B}C)}`$ \
$`\mathrm{= \overline{A}B(\overline{C} + C) + A\overline{B}(\overline{C} + C) + AC(B + \overline{B})}`$ \
= A̅B + AB̅ + AC ← ③

이번에는 AB̅C 대신 ABC와 변수 하나만 다른 **A̅BC**를 추가해 본다.

$`\mathrm{\overline{A}B\overline{C} + \overline{A}BC + A\overline{B}\overline{C} + A\overline{B}C + ABC + \overline{A}BC}`$ \
$`\mathrm{= (\overline{A}B\overline{C} + \overline{A}BC) + (A\overline{B}\overline{C} + A\overline{B}C) + (ABC + \overline{A}BC)}`$ \
$`\mathrm{= \overline{A}B + A\overline{B} + BC(A + \overline{A})}`$ \
= A̅B + AB̅ + BC ← ④

- ③과 ④는 더 이상 간소화할 수 없는 **최소 SOP**이다. 형태는 다르지만 논리회로의 출력은 같다.
- 출력이 같으면서 형태가 다른 논리식이 여러 개 있을 수 있다.
- 같은 항을 몇 개 추가해도 결과는 변하지 않으므로, 간소화할 여지가 있으면 같은 항을 추가해 간소화한다. 이것이 카르노 맵에서 **한 칸을 여러 묶음이 겹쳐 쓰는** 원리이다([8-2](8-2-kmap-2-3-4-variables.md)).

---

## 2. A + A̅B = A + B를 이용한 간소화

식 ①이 없고 식 ②만 주어졌을 때 ③이나 ④로 바로 간소화하는 방법이다. 먼저 A + A̅B와 그 쌍대는 분배 법칙(⓮ 또는 ⓯)으로 다음과 같이 간소화된다([6-2 예제 5-1](../week06-boolean-algebra/6-2-boolean-laws.md#드모르간-정리의-적용-예)).

$`\mathrm{A(\overline{A} + B) = A\overline{A} + AB = 0 + AB = AB}`$ \
$`\mathrm{A + \overline{A}B = (A + \overline{A})(A + B) = 1 \cdot  (A + B) = A + B}`$

이것을 ②에 바로 적용한다.

$`\mathrm{\overline{A}B + A\overline{B} + ABC = \overline{A}B + A(\overline{B} + BC) = \overline{A}B + A(\overline{B} + B)(\overline{B} + C)}`$ \
= A̅B + A · 1 · (B̅ + C) = A̅B + AB̅ + AC ← ③

$`\mathrm{\overline{A}B + A\overline{B} + ABC = B(\overline{A} + AC) + A\overline{B} = B(\overline{A} + A)(\overline{A} + C) + A\overline{B}}`$ \
= B · 1 · (A̅ + C) + AB̅ = A̅B + AB̅ + BC ← ④

- 규칙을 적용할 수 있는 항이 여럿일 때 **어느 항에 적용하느냐에 따라** 간소화 결과가 달라질 수 있다.

---

## 3. 예제

> **예제 5-10.** A̅B̅C̅ + A̅BC̅ + A̅BC + AB̅C̅를 간소화하라.
>
> $`\mathrm{\overline{A}\overline{B}\overline{C} + \overline{A}B\overline{C} + \overline{A}BC + A\overline{B}\overline{C} = \overline{A}\overline{B}\overline{C} + A\overline{B}\overline{C} + \overline{A}B\overline{C} + \overline{A}BC}`$ \
> $`\mathrm{= \overline{B}\overline{C}(\overline{A} + A) + \overline{A}B(\overline{C} + C)}`$ \
> $`\mathrm{= \overline{B}\overline{C} + \overline{A}B}`$

### 최소항식 Σm(0, 1, 3, 5, 7)의 간소화

m₃ = A̅BC를 한 번 더 써서 짝을 만든다.

F(A, B, C) = Σm(0, 1, 3, 5, 7) \
$`\mathrm{= \overline{A}\overline{B}\overline{C} + \overline{A}\overline{B}C + \overline{A}BC + A\overline{B}C + ABC}`$ \
$`\mathrm{= \overline{A}\overline{B}\overline{C} + \overline{A}\overline{B}C + \overline{A}BC + \overline{A}BC + A\overline{B}C + ABC}`$ \
$`\mathrm{= \overline{A}\overline{B}(\overline{C} + C) + \overline{A}C(\overline{B} + B) + AC(\overline{B} + B)}`$ \
$`\mathrm{= \overline{A}\overline{B} + \overline{A}C + AC}`$ \
$`\mathrm{= \overline{A}\overline{B} + C(\overline{A} + A)}`$ \
$`\mathrm{= \overline{A}\overline{B} + C}`$

F̅는 F의 부정이므로 결과가 0인 항을 고른다. 이번에는 m₆ = ABC̅를 한 번 더 쓴다.

$`\mathrm{\overline{F}(A, B, C) = \overline{\Sigma m(0, 1, 3, 5, 7)} = \Sigma m(2, 4, 6)}`$ \
$`\mathrm{= \overline{A}B\overline{C} + A\overline{B}\overline{C} + AB\overline{C}}`$ \
$`\mathrm{= \overline{A}B\overline{C} + AB\overline{C} + AB\overline{C} + A\overline{B}\overline{C}}`$ \
$`\mathrm{= B\overline{C}(\overline{A} + A) + A\overline{C}(B + \overline{B}) = B\overline{C} + A\overline{C} = (A + B)\overline{C}}`$

- 확인: 드모르간으로 F = A̅B̅ + C를 부정하면 F̅ = (A + B)C̅이다. 둘이 일치한다.

> **예제 5-11.** 진리표(F = 0, 1, 1, 1, 1, 1, 0, 0)에서 논리식을 구하고 간소화하라.
>
> $`\mathrm{F(A, B, C) = \Sigma m(1, 2, 3, 4, 5) = \overline{A}\overline{B}C + \overline{A}B\overline{C} + \overline{A}BC + A\overline{B}\overline{C} + A\overline{B}C}`$ \
> $`\mathrm{\overline{F}(A, B, C) = \Sigma m(0, 6, 7) = \overline{A}\overline{B}\overline{C} + AB\overline{C} + ABC}`$
>
> AB̅C(m₅)를 한 번 더 써서 간소화한다.
>
> $`\mathrm{F = \overline{A}\overline{B}C + \overline{A}B\overline{C} + \overline{A}BC + A\overline{B}\overline{C} + A\overline{B}C + A\overline{B}C}`$ \
> $`\mathrm{= \overline{B}C(\overline{A} + A) + \overline{A}B(\overline{C} + C) + A\overline{B}(\overline{C} + C)}`$ \
> $`\mathrm{= \overline{B}C + \overline{A}B + A\overline{B}}`$
>
> $`\mathrm{\overline{F} = \overline{A}\overline{B}\overline{C} + AB\overline{C} + ABC = \overline{A}\overline{B}\overline{C} + AB(\overline{C} + C) = \overline{A}\overline{B}\overline{C} + AB}`$

> **예제 5-12.** 다음 회로의 논리식을 간소화하라. A, B가 NOR 게이트로, B와 C̅가 NOR 게이트로 들어가고, 두 NOR 출력이 NAND 게이트로 들어간다.
>
> 입력단부터 게이트 출력을 적어 나간다([6-3](../week06-boolean-algebra/6-3-circuit-expression-conversion.md#1-논리회로--논리식-53)).
>
> $`\mathrm{NOR(A, B) = \overline{A + B}}`$ \
> $`\mathrm{NOR(B, \overline{C}) = \overline{B + \overline{C}}}`$ \
> $`\mathrm{F = \overline{\overline{A + B} \cdot  \overline{B + \overline{C}}} = \overline{\overline{A + B}} + \overline{\overline{B + \overline{C}}} = A + B + B + \overline{C} = A + B + \overline{C}}`$

---

## 연습문제

**14.** 다음 논리 함수에 대한 질문에 답하라.

F(A, B, C) = Σm(0, 1, 3, 5, 7)

① 진리표를 그려라. \
② 최소항의 논리식을 구하라. \
③ 간소화 SOP를 구하라. \
④ F̅를 최소항 기호로 나타내라.

<details><summary>풀이</summary>

- ① ABC = 000부터 111까지 F = 1, 1, 0, 1, 0, 1, 0, 1
- ② F = A̅B̅C̅ + A̅B̅C + A̅BC + AB̅C + ABC ([6-4 최소항의 기호 표기](../week06-boolean-algebra/6-4-sop-and-pos.md#최소항의-기호-표기))
- ③ C가 1인 네 항(1, 3, 5, 7)을 묶으면 C, 남은 A̅B̅C̅는 A̅B̅C와 묶어 A̅B̅이므로 **F = A̅B̅ + C** ([3. 예제](#3-예제))
- ④ F가 0인 행을 모으면 F̅ = Σm(2, 4, 6)

</details>

**17.** 진리표에 주어진 불 함수 E와 F에 대해서 다음 물음에 답하라.

| X | Y | Z | E | F |
|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 1 | 0 |
| 0 | 0 | 1 | 1 | 0 |
| 0 | 1 | 0 | 1 | 1 |
| 0 | 1 | 1 | 0 | 1 |
| 1 | 0 | 0 | 0 | 0 |
| 1 | 0 | 1 | 0 | 0 |
| 1 | 1 | 0 | 0 | 1 |
| 1 | 1 | 1 | 0 | 1 |

① 각 함수의 최소항과 최대항을 기호로 나타내라. \
② E̅와 F̅의 최소항을 기호로 나타내라. \
③ E와 F를 최소항의 합으로 나타내라. \
④ E와 F를 간소화하여 나타내라.

<details><summary>풀이</summary>

- ① E = Σm(0, 1, 2) = ΠM(3, 4, 5, 6, 7), F = Σm(2, 3, 6, 7) = ΠM(0, 1, 4, 5)
- ② E̅ = Σm(3, 4, 5, 6, 7), F̅ = Σm(0, 1, 4, 5)
- ③ E = X̅Y̅Z̅ + X̅Y̅Z + X̅YZ̅, F = X̅YZ̅ + X̅YZ + XYZ̅ + XYZ
- ④ E = X̅Y̅(Z̅ + Z) + X̅Z̅(Y̅ + Y)처럼 X̅Y̅Z̅를 두 번 써서 묶으면 **E = X̅Y̅ + X̅Z̅** ([같은 항을 더해서 간소화하기](#같은-항을-더해서-간소화하기)). F는 X, Z에 관계없이 Y = 1일 때 1이므로 **F = Y**

</details>

**18.** 다음 진리표를 참고하여 질문에 답하라.

| A | B | C | F |
|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 |
| 0 | 0 | 1 | 1 |
| 0 | 1 | 0 | 0 |
| 0 | 1 | 1 | 1 |
| 1 | 0 | 0 | 1 |
| 1 | 0 | 1 | 0 |
| 1 | 1 | 0 | 1 |
| 1 | 1 | 1 | 1 |

① F를 숫자 형태의 최소항으로 표현하라. \
② F를 최소항의 합으로 나타내라. \
③ F를 간소화하여 나타내라. \
④ F̅를 숫자 형태의 최소항으로 표현하라.

<details><summary>풀이</summary>

- ① F = Σm(1, 3, 4, 6, 7)
- ② F = A̅B̅C + A̅BC + AB̅C̅ + ABC̅ + ABC
- ③ A̅B̅C + A̅BC = A̅C, AB̅C̅ + ABC̅ = AC̅이고 남은 ABC는 ABC̅와 묶어 AB이므로 **F = A̅C + AC̅ + AB** (ABC를 A̅BC와 묶으면 A̅C + AC̅ + BC도 된다)
- ④ F̅ = Σm(0, 2, 5)

</details>

**20.** 다음 논리식을 불 대수 법칙을 이용해 간소화하라.

① 1 · (A + B + C) \
② A + B + C + 1 \
③ ABC + 1 \
④ (A̅ · 1) + A \
⑤ (A̅AB + D)(CEE̅ + D̅) \
⑥ (A + 0)(C + DD̅) \
⑦ (A + A̅)B + (C + C̅)B \
⑧ A̿A̅ \
⑨ ABA̅ + (BB̅C + C) + C(D + 1) \
⑩ (A + B) + (A̅ + B̅)

<details><summary>풀이</summary>

[6-2 불 대수의 기본 법칙](../week06-boolean-algebra/6-2-boolean-laws.md#2-불-대수의-기본-법칙)의 항등 · 보수 법칙만으로 정리된다.

| 문제 | 결과 | 문제 | 결과 |
|:-:|---|:-:|---|
| ① | A + B + C | ⑥ | A · C = AC |
| ② | 1 | ⑦ | B + B = B |
| ③ | 1 | ⑧ | A · A̅ = 0 |
| ④ | A̅ + A = 1 | ⑨ | 0 + C + C = C |
| ⑤ | D · D̅ = 0 | ⑩ | A + A̅ + B + B̅ = 1 |

</details>

**21.** 불 대수 법칙을 이용해 논리식을 간소화하라.

① (AB + CD) + (A + C) \
② A(AB + C) \
③ A̅B + AB + A̅B̅ \
④ A + AB̅ + A̅B \
⑤ AB + AB̅C \
⑥ AB̅ + ABC \
⑦ AB̅C̅ + AB̅C + ABC̅ + ABC \
⑧ AB + A(B + C) + B(B + C) \
⑨ (AB̅(C + BD) + A̅B̅)C \
⑩ $`\mathrm{\overline{AB + AC} + \overline{A}\overline{B}C}`$

<details><summary>풀이</summary>

| 문제 | 풀이 | 결과 |
|:-:|---|---|
| ① | AB는 A에, CD는 C에 흡수 | A + C |
| ② | AAB + AC | AB + AC |
| ③ | B(A̅ + A) + A̅B̅ = B + A̅B̅ | A̅ + B |
| ④ | A + AB̅ = A, A + A̅B = A + B | A + B |
| ⑤ | A(B + B̅C) = A(B + C) | AB + AC |
| ⑥ | A(B̅ + BC) = A(B̅ + C) | AB̅ + AC |
| ⑦ | AB̅ + AB | A |
| ⑧ | AB + AB + AC + B + BC | B + AC |
| ⑨ | (AB̅C + A̅B̅)C = AB̅C + A̅B̅C | B̅C |
| ⑩ | $`\mathrm{\overline{A(B + C)} = \overline{A} + \overline{B}\overline{C}}`$이고 A̅B̅C는 A̅에 흡수 | A̅ + B̅C̅ |

</details>

**22.** 다음 불 대수식을 간소화하라.

① F = XYZ + X̅Y + XYZ̅ \
② F = X̅YZ + XZ \
③ $`\mathrm{F = \overline{X + Y}(\overline{X} + \overline{Y})}`$ \
④ F = XY + X(WZ + WZ̅) \
⑤ F = (X + Y̅ + XY̅)(XY + X̅Z + YZ) \
⑥ F = A̅C̅ + ABC + AC̅ \
⑦ $`\mathrm{F = \overline{\overline{CD} + A} + A + CD + AB}`$

<details><summary>풀이</summary>

| 문제 | 풀이 | 결과 |
|:-:|---|---|
| ① | XY(Z + Z̅) + X̅Y = XY + X̅Y | Y |
| ② | Z(X̅Y + X) = Z(X + Y) | XZ + YZ |
| ③ | X̅Y̅(X̅ + Y̅) = X̅Y̅ (흡수) | X̅Y̅ |
| ④ | XY + XW(Z + Z̅) | XY + WX |
| ⑤ | XY̅는 X에 흡수, YZ는 합의항 → (X + Y̅)(XY + X̅Z) | XY + X̅Y̅Z |
| ⑥ | C̅(A̅ + A) + ABC = C̅ + ABC | C̅ + AB |
| ⑦ | A̅CD + A + CD + AB에서 A̅CD와 AB는 흡수 | A + CD |

</details>

**23.** 다음 논리식을 간소화하라.

$`\mathrm{F = \overline{A}B \oplus  BC \oplus  AB \oplus  \overline{B}\overline{C}}`$

<details><summary>풀이</summary>

A̅B와 AB는 동시에 1이 되지 않으므로 A̅B ⊕ AB = A̅B + AB = B이다. 같은 이유로 BC ⊕ B̅C̅ = BC + B̅C̅이다. 따라서 F = B ⊕ (BC + B̅C̅)이고

- B = 1이면 F = 1 ⊕ C = C̅
- B = 0이면 F = 0 ⊕ C̅ = C̅

이므로 **F = C̅**이다. 진리표로 확인해도 F = Σm(0, 2, 4, 6)이다.

</details>

## 기출문제

**27.** 논리식 A + AB를 간단히 한 결과는?

① A + B \
② A \
③ B \
④ 1

<details><summary>정답과 풀이</summary>

**②** — A(1 + B) = A이다(흡수 법칙).

</details>

**28.** 불 대수식 A(A̅ + B)를 간단히 하면?

① A \
② B \
③ AB \
④ A + B

<details><summary>정답과 풀이</summary>

**③** — AA̅ + AB = 0 + AB = AB이다.

</details>

**29.** 논리식 A̅ + B + A̅ + B̅를 최소화하여 정리하면?

① A̅ \
② B̅ \
③ 1 \
④ B

<details><summary>정답과 풀이</summary>

**③** — B + B̅ = 1이므로 전체가 1이다.

</details>

**30.** $`\mathrm{X = (A + B)(\overline{A \cdot  B})}`$와 같은 것은?

① A + B̅ \
② A̅B + AB̅ \
③ A + B \
④ A̅ + B

<details><summary>정답과 풀이</summary>

**②** — (A + B)(A̅ + B̅) = AA̅ + AB̅ + A̅B + BB̅ = A̅B + AB̅, 곧 XOR이다.

</details>

**31.** 다음 논리식을 최소화시킬 때 올바른 것은?

$`\mathrm{F = (A + B)(A + \overline{B})}`$

① A \
② A + B \
③ A + B̅ \
④ AB̅

<details><summary>정답과 풀이</summary>

**①** — 분배 법칙으로 A + BB̅ = A + 0 = A이다.

</details>

**32.** 논리식 $`\mathrm{Y = \overline{A + A\overline{B}}}`$를 간략화하면?

① Y = AB̅ \
② Y = A̅ \
③ Y = 1 \
④ Y = AB

<details><summary>정답과 풀이</summary>

**②** — A + AB̅ = A이므로 Y = A̅이다.

</details>

**33.** 다음 논리식 $`\mathrm{\overline{\overline{A}B} + A\overline{B} + AB}`$를 간단히 표현하면?

① A + B \
② A̅ + B \
③ A + B̅ \
④ A̅ + B̅

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{\overline{\overline{A}B} = A + \overline{B}}`$이고 AB̅ + AB = A이므로 A + B̅ + A = A + B̅이다.

</details>

**34.** 다음 중 결과가 다른 하나는?

① A(A + B) \
② A + AB \
③ 1 · A \
④ A + 1

<details><summary>정답과 풀이</summary>

**④** — A + 1 = 1이고, 나머지는 모두 A이다.

</details>

**35.** 논리식 Y = A + AB + AC를 간소화하면?

① Y = A \
② Y = B \
③ Y = A + B \
④ Y = A + C

<details><summary>정답과 풀이</summary>

**①** — A(1 + B + C) = A이다.

</details>

**36.** 논리식 A(A + B + C)를 간단히 하면 어느 것과 같은가?

① 1 \
② 0 \
③ B + C \
④ A

<details><summary>정답과 풀이</summary>

**④** — A + AB + AC = A이다.

</details>

**37.** 논리식 $`\mathrm{\overline{\overline{A}B + A\overline{B}}}`$와 같은 것은?

① AB + A̅B̅ \
② A̅B + AB̅ \
③ $`\mathrm{AB + \overline{AB}}`$ \
④ AB̅ + A̅ + B̅

<details><summary>정답과 풀이</summary>

**①** — XOR의 부정은 XNOR이다. $`\mathrm{\overline{\overline{A}B} \cdot  \overline{A\overline{B}} = (A + \overline{B})(\overline{A} + B) = AB + \overline{A}\overline{B}}`$이다.

</details>

**38.** 다음 논리식을 간단히 하면?

$`\mathrm{\overline{\overline{A} + B} + \overline{\overline{A} + \overline{B}}}`$

① A + B \
② AB \
③ A \
④ B

<details><summary>정답과 풀이</summary>

**③** — 드모르간의 정리로 AB̅ + AB = A(B̅ + B) = A이다.

</details>

**39.** 불 대수식 $`\mathrm{\overline{\overline{\overline{A}B} \cdot  \overline{A\overline{B}}}}`$를 간단히 한 결과는?

① $`\mathrm{\overline{AB} + AB}`$ \
② 1 \
③ $`\mathrm{\overline{A}B + \overline{AB}}`$ \
④ A̅B + AB̅

<details><summary>정답과 풀이</summary>

**④** — 드모르간의 정리로 $`\mathrm{\overline{\overline{\overline{A}B}} + \overline{\overline{A\overline{B}}} = \overline{A}B + A\overline{B}}`$이다.

</details>

**40.** 다음 식을 간소화하면 어떻게 표시되는가?

$`\mathrm{\overline{\overline{\overline{A} + B}} + \overline{A + \overline{B}} + (\overline{\overline{A}B}) \cdot  (\overline{A\overline{B}})}`$

① 1 \
② 0 \
③ A + B \
④ AB

<details><summary>정답과 풀이</summary>

**①** — 앞 두 항은 A̅ + B와 A̅B, 셋째 항은 (A + B̅)(A̅ + B) = AB + A̅B̅이다. 합하면 A̅ + B + AB + A̅B̅ = 1이다.

</details>

**41.** 다음 논리식을 간소화하면 어떻게 되는가?

$`\mathrm{Y = \overline{A}\overline{B} + A\overline{B} + \overline{A}B + AB}`$

① Y = A̅ + B̅ \
② Y = A + B̅ \
③ Y = 1 \
④ Y = AB

<details><summary>정답과 풀이</summary>

**③** — 2변수의 최소항 4개를 모두 더했으므로 1이다. B̅(A̅ + A) + B(A̅ + A) = B̅ + B = 1이다.

</details>

**42.** 논리식 중 다른 값을 나타내는 논리식은?

① XY + XY̅ \
② (X + Y)(X + Y̅) \
③ X(X + Y) \
④ X(X̅ + Y)

<details><summary>정답과 풀이</summary>

**④** — X(X̅ + Y) = XY이고, 나머지는 모두 X이다.

</details>

**43.** 다음 불 대수식과 등가인 것은?

A + B · C

① A · B · (A + C) \
② (A + B) · (A + C) \
③ (A + B) · A · C \
④ $`\mathrm{(A + B) \cdot  \overline{A + C}}`$

<details><summary>정답과 풀이</summary>

**②** — OR에 대한 분배 법칙 A + BC = (A + B)(A + C)이다.

</details>

**44.** 다음 논리식과 다른 것은?

$`\mathrm{Z = \overline{A + \overline{B} \cdot  C}}`$

① $`\mathrm{Z = \overline{A} \cdot  B + \overline{A \cdot  C}}`$ \
② $`\mathrm{Z = \overline{A} \cdot  \overline{\overline{B} \cdot  C}}`$ \
③ Z = A̅ · B + A̅ · C̅ \
④ Z = A̅ · (B + C̅)

<details><summary>정답과 풀이</summary>

**①** — $`\mathrm{Z = \overline{A} \cdot  \overline{\overline{B}C} = \overline{A}(B + \overline{C}) = \overline{A}B + \overline{A}\overline{C}}`$이다. ①의 $`\mathrm{\overline{AC} = \overline{A} + \overline{C}}`$는 A̅C̅가 아니다.

</details>

**45.** 불 대수식 (A + B)(A + C)와 등가인 것은?

① BC \
② ABC \
③ A + B + C \
④ A + BC

<details><summary>정답과 풀이</summary>

**④** — 분배 법칙이다.

</details>

**46.** 다음 논리식 F를 간소화한 것은?

$`\mathrm{F = \overline{A}(BC + B\overline{C}) + A(BC + B\overline{C})}`$

① B \
② BC \
③ AC \
④ A + BC̅

<details><summary>정답과 풀이</summary>

**①** — BC + BC̅ = B이므로 F = A̅B + AB = B이다.

</details>

**47.** 논리식 B̅(A̅ + C)(B + C̅)를 간소화하면?

① ABC \
② A̅ · B̅ · C̅ \
③ A + B + C \
④ A̅ + B̅ + C̅

<details><summary>정답과 풀이</summary>

**②** — B̅(B + C̅) = B̅C̅이므로 B̅C̅(A̅ + C) = A̅B̅C̅이다.

</details>

**48.** 논리식 f = xy + wxy를 간단히 하면?

① xy \
② w \
③ wxy \
④ wx

<details><summary>정답과 풀이</summary>

**①** — xy(1 + w) = xy이다.

</details>

**49.** 논리식 AB̅C̅ + ABC̅를 간소화하면?

① AC̅ \
② A̅C \
③ AC \
④ AB

<details><summary>정답과 풀이</summary>

**①** — AC̅(B̅ + B) = AC̅이다.

</details>

**50.** 다음 불 대수식을 간소화할 때 맞는 것은?

$`\mathrm{RST + RS(\overline{T} + V)}`$

① RST̅ \
② RSV \
③ RST \
④ RS

<details><summary>정답과 풀이</summary>

**④** — RS(T + T̅ + V) = RS · 1 = RS이다.

</details>

**51.** 불 대수식 A + B̅C + CD̅ + A̅를 간단히 하면?

① 1 \
② A \
③ B \
④ C

<details><summary>정답과 풀이</summary>

**①** — A + A̅ = 1이므로 전체가 1이다.

</details>

**52.** 다음 논리 함수식 A(A + B + C + D)를 간략화하면?

① 1 \
② 0 \
③ A \
④ B

<details><summary>정답과 풀이</summary>

**③** — A + AB + AC + AD = A이다.

</details>

**53.** 논리식 AB̅ + AB̅C + AB̅(D + E)를 간단히 하면?

① AB̅(D + E) \
② A̅B(D + E) \
③ A̅B \
④ AB̅

<details><summary>정답과 풀이</summary>

**④** — AB̅(1 + C + D + E) = AB̅이다.

</details>

**54.** 다음 논리식을 간단히 하면?

$`\mathrm{Y = \overline{(A + B)\overline{C}\overline{D} + E + \overline{F}}}`$

① $`\mathrm{Y = (AB + C + D)\overline{EF}}`$ \
② $`\mathrm{Y = (\overline{A}\overline{B} + C + D)\overline{EF}}`$ \
③ Y = (A̅B̅ + C + D)E̅F \
④ Y = (A̅B̅ + C̅ + D̅)EF

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{Y = \overline{(A + B)\overline{C}\overline{D}} \cdot  \overline{E} \cdot  F = (\overline{A}\overline{B} + C + D)\overline{E}F}`$이다.

</details>

**55.** 다음과 같이 주어지는 논리식을 불 대수를 적용하여 간소화한 것은?

$`\mathrm{Z = (A + \overline{B}C + D + EF)(A + \overline{B}C + \overline{D + EF})}`$

① Z = D + EF \
② Z = B̅C + D + EF \
③ Z = A + B̅C \
④ Z = A + D

<details><summary>정답과 풀이</summary>

**③** — X = A + B̅C, Y = D + EF로 두면 Z = (X + Y)(X + Y̅) = X이므로 A + B̅C이다.

</details>

**91.** 그림과 같은 회로의 논리식은 어느 것인가?

![네 게이트로 된 회로](images/gi8-91.svg)

① XY \
② X̅ + Y \
③ X̅Y \
④ X + Y

<details><summary>정답과 풀이</summary>

**③** — F = (XY + X + Y) · X̅Y = (X + Y)X̅Y = X̅Y이다.

</details>

**92.** 그림과 같은 논리회로의 출력 X는?

![회로](images/gi8-92.svg)

① B + C̅ \
② ABC \
③ AB + BC \
④ ABC + A̅C̅

<details><summary>정답과 풀이</summary>

**④** — X = (ABC + A̅)(A + C̅) = ABC + ABCC̅ + A̅A + A̅C̅ = ABC + A̅C̅이다.

</details>

**93.** 논리회로의 출력 X는?

![OR 2개 뒤에 AND](images/gi8-93.svg)

① AB \
② A \
③ B \
④ A̅B

<details><summary>정답과 풀이</summary>

**③** — X = (A + B)(A̅ + B) = AA̅ + B = B이다.

</details>

**94.** 그림의 연산 결과로 옳은 것은?

![NAND 2개 뒤에 OR](images/gi8-94.svg)

① X \
② Y \
③ X + Y \
④ XY̅ + X

<details><summary>정답과 풀이</summary>

**③** — 두 번째 NAND 출력은 $`\mathrm{\overline{\overline{X\overline{Y}} \cdot  \overline{Y}} = X\overline{Y} + Y}`$이므로 F = X + XY̅ + Y = X + Y이다.

</details>

**95.** 그림과 같은 논리회로를 간소화한 회로는?

![회로](images/gi8-95.svg)

![네 회로](images/gi8-95-choices.svg)

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{X = A \cdot  \overline{\overline{A} + BC} \cdot  B = AB \cdot  \overline{BC} = AB(\overline{B} + \overline{C}) = AB\overline{C}}`$이다. ②는 NOR(A̅, B̅, C) = ABC̅이다.

</details>

**96.** 다음과 같은 논리회로의 출력(F)은?

![회로](images/gi8-96.svg)

① ABC + A̅C̅ \
② AB + A̅B̅C̅ \
③ A + B + C \
④ ABC

<details><summary>정답과 풀이</summary>

**①** — F = (A̅ + BC)(A + C̅) = A̅C̅ + ABC이다(A̅A와 BCC̅는 0).

</details>

**97.** 그림과 같은 논리회로를 간소화하면?

![회로](images/gi8-97.svg)

① X = A + B + C \
② X = B + C \
③ X = A̅B̅C̅ \
④ X = ABC

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{X = \overline{B} \cdot  \overline{A\overline{C}} \cdot  (B + \overline{C})}`$이다. B̅(B + C̅) = B̅C̅이고, B̅C̅(A̅ + C) = A̅B̅C̅이다.

</details>

**98.** 다음 논리회로를 간단히 하면?

![3입력 AND 2개 뒤에 OR](images/gi8-98.svg)

![네 게이트](images/gi8-98-choices.svg)

<details><summary>정답과 풀이</summary>

**③** — X = ABC + ABC̅ = AB이므로 2입력 AND(A, B)이다.

</details>

**99.** 그림의 논리회로를 간소화하였을 때 출력 X는?

![AND 3개 뒤에 OR](images/gi8-99.svg)

① X = AB̅ + BC \
② X = A + B \
③ X = AB + C̅ \
④ X = AB

<details><summary>정답과 풀이</summary>

**③** — X = AB + B̅C̅ + BC̅ = AB + C̅(B̅ + B) = AB + C̅이다.

</details>

**100.** 다음 논리회로의 출력은?

![AND 2개 뒤에 OR](images/gi8-100.svg)

① AB \
② AC \
③ ABC \
④ AB + A̅C

<details><summary>정답과 풀이</summary>

**②** — Y = AC + ABC = AC(1 + B) = AC이다.

</details>

**101.** 그림의 논리회로에서 출력 X의 논리식은?

![회로](images/gi8-101.svg)

① X = L̅M \
② X = LK + K̅M \
③ X = M + L̅ + K \
④ X = K̅(K + L) + L̅

<details><summary>정답과 풀이</summary>

**①** — X = L̅(K̅(K + L) + M) = L̅(K̅L + M) = L̅K̅L + L̅M = L̅M이다.

</details>

**102.** 다음 그림의 논리회로에 대한 논리식은?

![NAND 2개 뒤에 OR](images/gi8-102.svg)

① D = (A̅ + B)C \
② D = (A + B̅) + C \
③ D = (A̅ + B̅) + C \
④ D = (A + B) + C̅

<details><summary>정답과 풀이</summary>

**②** — NAND(A, A) = A̅이고 NAND(A̅, B) = A + B̅이므로 D = (A + B̅) + C이다.

</details>

---

[🏠 8주차 학습 가이드](README.md) · 다음: [8-2. 2 · 3 · 4변수 카르노 맵 ▶](8-2-kmap-2-3-4-variables.md)
