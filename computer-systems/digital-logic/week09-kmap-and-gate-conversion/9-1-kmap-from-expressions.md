# 9-1. 논리식의 카르노 맵 작성 (6.5)

[🏠 9주차 학습 가이드](README.md) · 다음: [9-2. 5변수 · 6변수 카르노 맵 ▶](9-2-kmap-5-6-variables.md)

---

[8-2](../week08-karnaugh-map-basics/8-2-kmap-2-3-4-variables.md)에서는 진리표나 최소항식에서 카르노 맵을 그렸다. 이 절에서는 이미 일부 간소화된 **논리식**을 카르노 맵으로 옮겨 간소화한다.

- 논리식을 카르노 맵으로 작성할 때는 **최소항으로 바꿔야** 한다. 꼭 바꾸지 않아도 되지만, 처음에는 익숙하지 않으므로 생략된 항을 모두 찾아 최소항으로 바꾸는 것이 좋다.
- 카르노 맵을 완전히 익혔다면 최소항으로 바꿀 필요 없이 **각 곱의 항을 바로 묶음으로** 표시하면 된다(3절).

## 1. 최소항으로 펼친 뒤 작성하기 (3변수)

F(A, B, C) = ABC + A̅B + A̅B̅에서 변수가 빠진 A̅B와 A̅B̅를 세 변수가 모두 나타나도록 바꾼다. 불 대수 간소화 과정을 거꾸로 적용하면 빠진 부분을 찾을 수 있다([6-4 예제 5-6](../week06-boolean-algebra/6-4-sop-and-pos.md)).

$`\mathrm{F = ABC + \overline{A}B + \overline{A}\overline{B}}`$ \
$`\mathrm{= ABC + \overline{A}B(\overline{C} + C) + \overline{A}\overline{B}(\overline{C} + C)}`$ \
$`\mathrm{= ABC + \overline{A}B\overline{C} + \overline{A}BC + \overline{A}\overline{B}\overline{C} + \overline{A}\overline{B}C}`$ \
= Σm(0, 1, 2, 3, 7)

![3변수 논리식의 카르노 맵](images/9-1-kmap-3var.svg)

## 2. 최소항으로 펼친 뒤 작성하기 (4변수)

$`\mathrm{F(A, B, C, D) = AB + ABC + \overline{A}CD + \overline{A}\overline{C}D + \overline{A}BC\overline{D}}`$ \
$`\mathrm{= AB(\overline{C} + C)(\overline{D} + D) + ABC(\overline{D} + D) + \overline{A}(\overline{B} + B)CD + \overline{A}(\overline{B} + B)\overline{C}D + \overline{A}BC\overline{D}}`$ \
$`\mathrm{= AB\overline{C}\overline{D} + AB\overline{C}D + ABC\overline{D} + ABCD + \overline{A}\overline{B}CD + \overline{A}BCD + \overline{A}\overline{B}\overline{C}D + \overline{A}B\overline{C}D + \overline{A}BC\overline{D}}`$ \
= Σm(1, 3, 5, 6, 7, 12, 13, 14, 15)

![4변수 논리식의 카르노 맵](images/9-1-kmap-4var.svg)

---

## 3. 각 항을 바로 카르노 맵에 표시하기

F = A̅ + AB̅ + ABC̅를 최소항식으로 펼치지 않고 직접 작성한다. 각 곱의 항을 하나씩 카르노 맵에 표시한 뒤 모두 합치면 원하는 맵을 얻는다.

| 항 | 의미 | 표시할 칸 |
|---|---|---|
| A̅ = A̅(B̅ + B)(C̅ + C) | B, C가 모두 제거된 형태 → 3변수에서 **4칸** 묶음 | A = 0 행 전체(0, 1, 3, 2) |
| AB̅ = AB̅(C̅ + C) | C가 제거된 형태 → **2칸** 묶음 | A = 1, B = 0인 칸(4, 5) |
| ABC̅ | 최소항 → **1칸** | 6 |

★ 곱의 항에 **없는 변수가 k개**이면 그 항은 **2ᵏ칸**을 차지한다. 항에 있는 변수의 값이 맞는 칸을 모두 칠하면 된다.

![항별로 표시해 병합한 카르노 맵](images/9-1-kmap-merge.svg)

- 독립적으로 만든 카르노 맵을 병합한 뒤 간소화했다.
- 💡 $`\mathrm{F = \overline{A} + \overline{B} + \overline{C} = \overline{ABC}}`$이므로 ABC = 111(7번)만 0인 함수이다. 맵에서도 7번 칸만 비어 있다.

> **예제 6-7.** F = AB + B̅C + ACD + ABD̅ + ACD̅는 4변수이고 모든 항이 어느 정도 간소화된 상태이다. 더 간소화할 수 있는지 카르노 맵으로 확인하라.
>
> | 항 | 차지하는 칸 |
> |---|---|
> | (a) AB | 11행 전체(12, 13, 15, 14) |
> | (b) B̅C | 00 · 10행의 11 · 10열(3, 2, 11, 10) |
> | (c) ACD | 11 · 10행의 11열(15, 11) |
> | (d) ABD̅ | 11행의 00 · 10열(12, 14) |
> | (e) ACD̅ | 11 · 10행의 10열(14, 10) |
>
> (a)\~(e)를 모두 합치면 다음 맵이 된다.
>
> ![예제 6-7 카르노 맵](images/9-1-ex6-7.svg)
>
> ACD, ABD̅, ACD̅는 모두 AB나 B̅C 묶음 안에 들어가므로 필요 없다.

---

## 연습문제

**07.** 다음 논리식을 카르노 맵으로 나타내고 간소화할 수 있으면 간소화하라.

① F = XY + YZ + XY̅Z \
② F = Y̅Z + WXY̅ + WXZ̅ + W̅X̅Z \
③ F = ABC + B̅D̅ + A̅BD \
④ F = A̅D + BD + B̅C + AB̅D \
⑤ F = X̅Z + W̅XY̅ + W(X̅Y + XY̅) \
⑥ F = ABC + CD + BC̅D + B̅C \
⑦ F = AB̅C + B̅C̅D̅ + BCD + ACD̅ + A̅B̅C + A̅BC̅D (2가지 답) \
⑧ F = W̅YZ + XY̅Z + WY + WXY̅Z̅ + WZ + XYZ̅

<details><summary>풀이</summary>

각 항이 맵에서 차지하는 칸을 바로 표시한다. 변수가 하나 빠진 항은 2칸, 둘 빠진 항은 4칸을 차지한다([3. 각 항을 바로 카르노 맵에 표시하기](#3-각-항을-바로-카르노-맵에-표시하기)). 그다음 [8-2에서 익힌 규칙](../week08-karnaugh-map-basics/8-2-kmap-2-3-4-variables.md#-카르노-맵을-묶는-규칙)대로 묶는다.

| 문제 | 맵에 표시되는 최소항 | 간소화 결과 |
|:-:|---|---|
| ① | Σm(3, 5, 6, 7) | XY + XZ + YZ |
| ② | Σm(1, 3, 5, 9, 12, 13, 14) | Y̅Z + WXZ̅ + W̅X̅Z |
| ③ | Σm(0, 2, 5, 7, 8, 10, 14, 15) | B̅D̅ + ABC + A̅BD |
| ④ | Σm(1, 2, 3, 5, 7, 9, 10, 11, 13, 15) | D + B̅C |
| ⑤ | Σm(1, 3, 4, 5, 9, 10, 11, 12, 13) | XY̅ + X̅Z + WX̅Y |
| ⑥ | Σm(2, 3, 5, 7, 10, 11, 13, 14, 15) | AC + BD + B̅C |
| ⑦ | Σm(0, 2, 3, 5, 7, 8, 10, 11, 14, 15) | AC + B̅C + B̅D̅ + A̅BD 또는 AC + B̅D̅ + CD + A̅BD |
| ⑧ | Σm(3, 5, 6, 7, 9, 10, 11, 12, 13, 14, 15) | WX + WY + WZ + XY + XZ + YZ |

①은 3변수, 나머지는 4변수 맵이다. ②의 WXY̅는 WXZ̅(m12, m14)와 Y̅Z(m13)에 모두 포함되므로 사라진다. ⑦의 m3은 B̅C(m2, m3, m10, m11)로 덮어도 되고 CD(m3, m7, m11, m15)로 덮어도 되므로 답이 두 가지다. ⑧은 넷 중 둘 이상이 1일 때 1이 되는 함수이다.

![연습문제 7 카르노 맵 풀이](images/ex9-07-ans.svg)

</details>

**14.** 다음 회로를 논리식으로 나타내고 간소화하여 다시 그려라.

![회로 ①\~④](images/ex9-14.svg)

<details><summary>풀이</summary>

- ① 위에서부터 게이트 출력을 차례로 쓰면 $`\mathrm{F = \overline{A}B + B\overline{D} + \overline{A + \overline{B}}(ACD + \overline{CD})}`$이다. $`\mathrm{\overline{A + \overline{B}} = \overline{A}B}`$이므로([드모르간의 정리](../week06-boolean-algebra/6-2-boolean-laws.md#드모르간의-정리--흡수-법칙--합의의-정리)) 마지막 항은 A̅B에 흡수된다. **F = A̅B + BD̅**
- ② A + AC = A이므로 아래쪽 AND는 AB이고, 위쪽은 A̅B(C̅D + D̅) = A̅B(C̅ + D̅)이다. F = A̅BC̅ + A̅BD̅ + AB를 맵에 옮겨 묶으면 **F = AB + BC̅ + BD̅**
- ③ F = A̅BC + A̅BC̅ + AC = A̅B(C + C̅) + AC이므로 **F = A̅B + AC**
- ④ A̅B̅C̅를 NOT하면 A + B + C이다. 이것과 C를 AND하면 C이므로 F = C + (A + B + C) + D, 곧 **F = A + B + C + D**

간소화한 식으로 다시 그린 회로는 다음과 같다.

![연습문제 14 간소화한 회로](images/ex9-14-ans.svg)

</details>

## 기출문제

**35.** 논리식 A + A̅B를 간단히 하면?

① A + B \
② A̅ + B \
③ A̅ + B̅ \
④ A

<details><summary>정답과 풀이</summary>

**①** — 분배 법칙으로 A + A̅B = (A + A̅)(A + B) = A + B이다([교환 · 결합 · 분배 법칙](../week06-boolean-algebra/6-2-boolean-laws.md#교환--결합--분배-법칙)). 맵에서도 A = 1인 2칸과 B = 1인 2칸으로 묶인다.

</details>

**36.** 논리식 B(A + B)를 간단히 한 것은?

① A \
② B \
③ 1 \
④ AB

<details><summary>정답과 풀이</summary>

**②** — AB + BB = AB + B = B(A + 1) = B이다(흡수 법칙).

</details>

**37.** 논리식 A̅B + AB + A̅B̅를 간소화한 식은?

① A + B \
② A̅ + B \
③ A + B̅ \
④ A̅ + B̅

<details><summary>정답과 풀이</summary>

**②** — 2변수 맵에서 0은 AB̅ 한 칸뿐이다. A̅B + A̅B̅ = A̅, A̅B + AB = B이므로 A̅ + B이다.

</details>

**38.** 논리식 Y = AB + AB̅ + A̅B를 간소화하면?

① A + B \
② AB \
③ A + B̅ \
④ A · B̅

<details><summary>정답과 풀이</summary>

**①** — AB + AB̅ = A, AB + A̅B = B이므로 Y = A + B이다. 0은 A̅B̅ 한 칸뿐이다.

</details>

**39.** 다음 논리식을 간소화하면 어떻게 되는가?

$`\mathrm{Y = \overline{A} + \overline{B} + AB}`$

① Y = A̅ \
② Y = 1 \
③ Y = B̅ \
④ Y = A̅ + B̅

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{\overline{A} + \overline{B} = \overline{AB}}`$이므로 $`\mathrm{Y = \overline{AB} + AB = 1}`$이다.

</details>

**40.** 논리식 A · B̅ + B + A · C를 간단히 하면?

① A + B \
② A̅ + B \
③ A + B̅ \
④ A̅ + B̅

<details><summary>정답과 풀이</summary>

**①** — AB̅ + B = A + B이고, AC는 A에 흡수되므로 A + B이다.

</details>

**41.** 다음 논리식을 간단히 하면?

$`\mathrm{AB + AC + B\overline{C}}`$

① AC + BC̅ \
② AB + B̅C \
③ AC + B \
④ AB + C

<details><summary>정답과 풀이</summary>

**①** — AB는 AC와 BC̅의 합의항이므로 없어진다([합의의 정리](../week06-boolean-algebra/6-2-boolean-laws.md#드모르간의-정리--흡수-법칙--합의의-정리)). 맵에서도 AB의 두 칸(m6, m7)이 AC와 BC̅에 이미 포함된다.

</details>

**42.** Y = AB + AC + AB̅C̅를 간단히 하면?

① A \
② A̅ \
③ B \
④ B̅

<details><summary>정답과 풀이</summary>

**①** — A(B + C + B̅C̅)에서 $`\mathrm{B + C + \overline{B}\overline{C} = B + C + \overline{B + C} = 1}`$이므로 Y = A이다.

</details>

**43.** 논리식 x̅y̅z + x̅yz + xy̅를 간소화하면?

① x̅z + xy̅ \
② xz̅ + xy̅ \
③ x̅z̅ + xy̅ \
④ x̅z + xy

<details><summary>정답과 풀이</summary>

**①** — x̅y̅z + x̅yz = x̅z(y̅ + y) = x̅z이므로 x̅z + xy̅이다.

</details>

**44.** 불 대수식 Y = ABC + AB̅C + ABC̅를 간단히 하면?

① AB \
② AC \
③ ABC \
④ A(B + C)

<details><summary>정답과 풀이</summary>

**④** — ABC를 두 번 써서 ABC + AB̅C = AC, ABC + ABC̅ = AB로 묶으면 Y = AB + AC = A(B + C)이다.

</details>

**45.** 다음과 같은 논리 함수를 카르노 맵을 이용해 간소화한 식은?

f = x̅y̅z̅ + xy̅z̅ + x̅yz̅ + xy̅z + xyz̅

① f = xy̅ + z̅y \
② f = xy + x̅z̅ \
③ f = z̅ + xy̅ \
④ f = xy + x̅y̅

<details><summary>정답과 풀이</summary>

**③** — 최소항은 m0, m4, m2, m5, m6이다. z = 0인 m0, m2, m4, m6을 묶으면 z̅, 남은 m5는 m4와 묶어 xy̅이다.

</details>

**46.** 논리식 Y = ABC + A̅BC + AB̅C + BC̅를 간단히 하면?

① AB + C \
② AC + B \
③ ABC \
④ A + BC

<details><summary>정답과 풀이</summary>

**②** — 최소항은 m7, m3, m5와 BC̅의 m2, m6이다. B = 1인 4칸(m2, m3, m6, m7)이 B, m5는 m7과 묶어 AC이다.

</details>

**47.** 다음 A̅C + A̅B + AB̅C + BC의 식을 간소화한 것은?

① AB̅ + A̅C \
② C + A̅B \
③ A̅ + B̅C \
④ B + A̅C

<details><summary>정답과 풀이</summary>

**②** — A̅C = m(1, 3), A̅B = m(2, 3), AB̅C = m5, BC = m(3, 7)이다. C = 1인 4칸(m1, m3, m5, m7)이 C, m2는 m3과 묶어 A̅B이다.

</details>

**48.** 다음 중 논리식 (A + B)(A̅ + C)를 간단히 하면?

① A̅B + AC \
② A̅B + BC \
③ AC + BC \
④ A̅ + ABC

<details><summary>정답과 풀이</summary>

**①** — 전개하면 AA̅ + AC + A̅B + BC = AC + A̅B + BC이고, BC는 AC와 A̅B의 합의항이므로 A̅B + AC이다.

</details>

**49.** 다음 논리식을 간단히 하면?

(A + B)(C + A) + ABC

① BC \
② 1 \
③ A + BC \
④ A + B + C

<details><summary>정답과 풀이</summary>

**③** — (A + B)(A + C) = A + BC이고(분배 법칙), ABC는 A에 흡수되므로 A + BC이다.

</details>

**50.** 다음 불 함수를 간소화한 것은?

$`\mathrm{F = \overline{A}\overline{B}\overline{C} + \overline{B}C\overline{D} + \overline{A}BC\overline{D} + A\overline{B}\overline{C}}`$

① F = B̅D + B̅C + ACD̅ \
② F = BD + B̅C̅ + A̅C̅D \
③ F = B̅D̅ + B̅C̅ + A̅CD̅ \
④ F = BD̅ + BC + A̅CD

<details><summary>정답과 풀이</summary>

**③** — 각 항을 맵에 옮기면 A̅B̅C̅ = m(0, 1), B̅CD̅ = m(2, 10), A̅BCD̅ = m6, AB̅C̅ = m(8, 9)이다. m0, m1, m8, m9는 B̅C̅, 네 모서리 m0, m2, m8, m10은 B̅D̅, m6은 m2와 묶어 A̅CD̅이다.

</details>

**51.** 다음 논리 함수를 간소화하면?

$`\mathrm{F(A, B, C, D) = A\overline{B}C + \overline{A}BD + A\overline{C}(B\overline{C} + \overline{C}\overline{D}) + A\overline{B}D}`$

① F(A, B, C, D) = AC̅ + AB̅ + A̅BD \
② F(A, B, C, D) = AC̅ + AB̅ + A̅BD + A̅BC \
③ F(A, B, C, D) = AC̅ + AB̅ + A̅BD + BC̅D \
④ F(A, B, C, D) = AC̅ + AB̅ + A̅BD + BD

<details><summary>정답과 풀이</summary>

**①** — AC̅(BC̅ + C̅D̅) = ABC̅ + AC̅D̅이므로 최소항은 AB̅C = m(10, 11), A̅BD = m(5, 7), ABC̅ = m(12, 13), AC̅D̅ = m(8, 12), AB̅D = m(9, 11)이다. m8, m9, m12, m13은 AC̅, m8\~m11은 AB̅, m5, m7은 A̅BD이다.

</details>

**60.** 다음 논리식 중 등식이 성립되지 않는 것은?

① A + A̅BC = A + BC \
② AB + AB̅ = A \
③ AB + A̅C + BC = AB + A̅C \
④ AB̅ + A̅B = (A + B)(A̅ · B̅)

<details><summary>정답과 풀이</summary>

**④** — 오른쪽은 $`\mathrm{(A + B) \cdot  \overline{A + B} = 0}`$이다. XOR가 되려면 (A + B)(A̅ + B̅)여야 한다. ③은 합의의 정리이다.

</details>

**61.** 다음 논리식 중 틀린 것은?

① (A + C)(A̅ + B) = AB + A̅C \
② A + A̅B = A + B \
③ (A + B)(A + C) = A + BC \
④ A(A + B) = A + B

<details><summary>정답과 풀이</summary>

**④** — A(A + B) = A + AB = A이다(흡수 법칙). ①은 전개한 뒤 BC를 합의항으로 지운 결과이다.

</details>

**69.** 그림에서 출력 X를 입력 A, B의 함수로 바르게 표시한 것은?

![NAND 게이트 2개로 된 회로](images/gi9-69.svg)

① X = AB \
② X = A + B \
③ X = A̅B + AB̅ \
④ X = AB + AB̅

<details><summary>정답과 풀이</summary>

**②** — 첫 NAND의 출력은 $`\mathrm{\overline{A\overline{B}}}`$이고, $`\mathrm{X = \overline{\overline{A\overline{B}} \cdot  \overline{B}} = A\overline{B} + B = A + B}`$이다.

</details>

**70.** 그림과 같은 논리회로를 간단히 하면?

![AND 게이트 3개와 OR 게이트로 된 회로](images/gi9-70.svg)

![보기 ①\~④의 게이트](images/gi9-70-choices.svg)

<details><summary>정답과 풀이</summary>

**④** — X = AB̅ + A̅B + AB이다. 0은 A̅B̅ 한 칸뿐이므로 X = A + B, 곧 OR 게이트 하나이다.

</details>

**71.** 다음 중 그림과 같은 회로의 논리식은?

![NAND 게이트 2개와 OR 게이트로 된 회로](images/gi9-71.svg)

① ABC \
② AB + C \
③ A + B + C \
④ A̅B̅C̅

<details><summary>정답과 풀이</summary>

**③** — 세 입력 NAND의 입력은 $`\mathrm{\overline{A\overline{C}}, \overline{C} + B, \overline{B}}`$이다. $`\mathrm{Y = A\overline{C} + \overline{\overline{C} + B} + B = A\overline{C} + \overline{B}C + B = A\overline{C} + C + B = A + B + C}`$이다.

</details>

---

[🏠 9주차 학습 가이드](README.md) · 다음: [9-2. 5변수 · 6변수 카르노 맵 ▶](9-2-kmap-5-6-variables.md)
