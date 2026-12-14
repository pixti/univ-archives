# 9-4. XOR와 XNOR 게이트 (6.8)

[🏠 9주차 학습 가이드](README.md) · [◀ 9-3. NAND와 NOR 게이트로의 변환](9-3-nand-nor-conversion.md)

---

## 1. XOR의 카르노 맵

[4-4](../week04-logic-gates/4-4-exclusive-gates.md)에서 본 것처럼 XOR는 여러 입력 중 **1이 홀수 개**이면 출력이 1이 되는 게이트이다(홀함수, 기함수). XNOR는 **짝수 개**이면 1이다(짝함수, 우함수).

![XOR의 체크무늬 카르노 맵](images/9-4-xor-kmaps.svg)

- ★ XOR · XNOR의 카르노 맵은 **체크무늬**가 되어 그룹으로 묶을 수 있는 것이 없다. 이웃한 칸은 한 비트만 다르므로 1의 개수의 홀짝이 항상 바뀌기 때문이다.

이 맵의 논리식은 다음과 같이 XOR 식으로 바꿀 수 있다.

**3변수** \
$`\mathrm{F = \overline{A}\overline{B}C + \overline{A}B\overline{C} + A\overline{B}\overline{C} + ABC}`$ \
$`\mathrm{= \overline{A}(\overline{B}C + B\overline{C}) + A(\overline{B}\overline{C} + BC)}`$ \
$`\mathrm{= \overline{A}(B \oplus  C) + A \cdot  \overline{B \oplus  C}}`$ \
$`\mathrm{= A \oplus  (B \oplus  C) = A \oplus  B \oplus  C}`$

**4변수** \
$`\mathrm{F = \overline{A}\overline{B}(\overline{C}D + C\overline{D}) + \overline{A}B(\overline{C}\overline{D} + CD) + A\overline{B}(\overline{C}\overline{D} + CD) + AB(\overline{C}D + C\overline{D})}`$ \
$`\mathrm{= \overline{A}\overline{B}(C \oplus  D) + \overline{A}B \cdot  \overline{C \oplus  D} + A\overline{B} \cdot  \overline{C \oplus  D} + AB(C \oplus  D)}`$ \
$`\mathrm{= (\overline{A}\overline{B} + AB)(C \oplus  D) + (\overline{A}B + A\overline{B}) \cdot  \overline{C \oplus  D}}`$ \
$`\mathrm{= \overline{A \oplus  B}(C \oplus  D) + (A \oplus  B) \cdot  \overline{C \oplus  D}}`$ \
$`\mathrm{= A \oplus  B \oplus  C \oplus  D}`$

## 2. XNOR의 카르노 맵

XNOR는 XOR와 반대로 1의 개수가 짝수일 때 1이므로, 카르노 맵에서도 **XOR와 반대 칸**에 1이 배치된다.

**3변수** \
$`\mathrm{F = \overline{A}\overline{B}\overline{C} + \overline{A}BC + A\overline{B}C + AB\overline{C}}`$ \
$`\mathrm{= \overline{A}(\overline{B}\overline{C} + BC) + A(\overline{B}C + B\overline{C})}`$ \
$`\mathrm{= \overline{A} \cdot  \overline{B \oplus  C} + A(B \oplus  C)}`$ \
$`\mathrm{= \overline{A \oplus  B \oplus  C} = A \odot  B \odot  C}`$

**4변수** \
$`\mathrm{F = \overline{A}\overline{B}(\overline{C}\overline{D} + CD) + \overline{A}B(\overline{C}D + C\overline{D}) + A\overline{B}(\overline{C}D + C\overline{D}) + AB(\overline{C}\overline{D} + CD)}`$ \
$`\mathrm{= \overline{A \oplus  B \oplus  C \oplus  D} = A \odot  B \odot  C \odot  D}`$

- ⚠ **주의:** 짝수 개 변수의 XNOR 연쇄는 성질이 다르다. 3변수에서는 A ⊙ B ⊙ C = A ⊕ B ⊕ C이고, $`\mathrm{\overline{A \oplus  B \oplus  C}}`$와 다르다([4-4 예제 4-11](../week04-logic-gates/4-4-exclusive-gates.md#2-xnor-게이트)). 교재는 $`\mathrm{\overline{A \oplus  B \oplus  C}}`$를 A ⊙ B ⊙ C로 표기했는데, 여기서 ⊙는 "XOR 전체의 부정"이라는 뜻으로 읽어야 한다.

## 3. 2개씩 묶었을 때 XOR · XNOR가 되는 경우

| 맵 | 묶음 | 결과 |
|---|---|---|
| (a) 3변수, 1이 01 · 10열에 세로로 | BC̅(10열), B̅C(01열) | F = B̅C + BC̅ = B ⊕ C |
| (b) 3변수, 1이 00 · 11열에 세로로 | B̅C̅, BC | $`\mathrm{F = \overline{B}\overline{C} + BC = \overline{B \oplus  C} = B \odot  C}`$ |
| (c) 4변수, 2칸 묶음 4개 | A̅B̅D, A̅BD̅, ABD, AB̅D̅ | F = A̅(B̅D + BD̅) + A(B̅D̅ + BD) = A ⊕ B ⊕ D |
| (d) 4변수, 2칸 묶음 4개 | A̅B̅C̅, A̅BC, ABC̅, AB̅C | $`\mathrm{F = \overline{A} \cdot  \overline{B \oplus  C} + A(B \oplus  C) = \overline{A \oplus  B \oplus  C}}`$ |

> 💡 **XOR 또는 XNOR 카르노 맵 판별법**
>
> 논리식을 써서 묶지 않고 카르노 맵만 봐도 XOR인지 XNOR인지 알 수 있다. 그룹으로 묶은 다음, **제거되는 변수를 제외한 나머지 입력 변수의 1의 개수**를 센다. 홀수 개이면 XOR, 짝수 개이면 XNOR이다. 예를 들어 (a)에서 A가 제거되고 나머지 BC가 01 또는 10이므로 1이 홀수 개 → XOR이다.

> **예제 6-12.** F와 G를 XOR 또는 XNOR 게이트로 표현할 수 있는지 알아보라.
>
> - F(A, B, C, D) = Σm(1, 3, 5, 7, 8, 10, 12, 14)
> - G(A, B, C, D) = Σm(0, 2, 4, 6, 9, 11, 13, 15)
>
> ![예제 6-12 카르노 맵](images/9-4-ex6-12.svg)

---

## 4. XOR 게이트의 여러 회로 표현

2입력 XOR의 출력은 두 입력이 서로 다를 때 1이 되므로 **배타적**이라 한다. F = A̅B + AB̅ = A ⊕ B를 회로로 나타내면 NOT-AND-OR 회로가 된다([4-4](../week04-logic-gates/4-4-exclusive-gates.md#and-or-게이트로-표현)).

XOR는 두 입력이 모두 0이거나 1이면 출력이 0이다. 이를 불 대수식으로 쓰면

$$
F = \overline{AB + \overline{A}\,\overline{B}} = (\overline{AB})(\overline{\overline{A}\,\overline{B}}) = (A + B)\overline{AB} = (A + B)(\overline{A} + \overline{B})
$$

이고, 각 식을 그대로 회로로 그리면 네 가지 표현이 나온다.

| 표현 | 회로 |
|---|---|
| $`\mathrm{(a) F = \overline{AB + \overline{A}\overline{B}}}`$ | AND와 입력 부정 AND → NOR |
| $`\mathrm{(b) F = \overline{AB} \cdot  \overline{\overline{A}\overline{B}}}`$ | NAND와 입력 부정 NAND → AND |
| $`\mathrm{(c) F = (A + B) \cdot  \overline{AB}}`$ | NAND와 OR → AND |
| (d) F = (A + B)(A̅ + B̅) | OR와 입력 부정 OR → AND |

### NAND 게이트만으로 XOR 만들기

이중부정을 취하고 드모르간의 정리를 적용한다.

$`\mathrm{F = (A + B) \cdot  \overline{AB} = A \cdot  \overline{AB} + B \cdot  \overline{AB}}`$ \
$`\mathrm{= \overline{\overline{A \cdot  \overline{AB} + B \cdot  \overline{AB}}}}`$ \
$`\mathrm{= \overline{\overline{A \cdot  \overline{AB}} \cdot  \overline{B \cdot  \overline{AB}}}}`$

- 첫 NAND로 $`\mathrm{\overline{AB}}`$를 만들고, 그 출력을 A, B와 각각 NAND한 뒤, 두 출력을 다시 NAND하면 된다. **NAND 4개**로 XOR가 된다([9-3](9-3-nand-nor-conversion.md#기본-게이트의-nand--nor-회로)의 표와 같다).

> **예제 6-13.** NOR 게이트 4개로 이루어진 다음 회로는 어떤 게이트와 같은가? 첫 NOR에 A, B를 넣고, 그 출력을 A, B와 각각 NOR한 뒤, 두 출력을 다시 NOR한다.
>
> $`\mathrm{F = \overline{\overline{A + \overline{A + B}} + \overline{B + \overline{A + B}}}}`$ \
> $`\mathrm{= \overline{\overline{A + \overline{A + B}}} \cdot  \overline{\overline{B + \overline{A + B}}}}`$ \
> $`\mathrm{= (A + \overline{A + B}) \cdot  (B + \overline{A + B})}`$ \
> $`\mathrm{= (A + \overline{A}\overline{B}) \cdot  (B + \overline{A}\overline{B})}`$ \
> = (A + B̅)(A̅ + B) ← A + A̅B̅ = A + B̅ \
> $`\mathrm{= AB + \overline{A}\overline{B} = A \odot  B}`$
>
> **XNOR 게이트**와 같다. NAND 4개의 같은 구조는 XOR, NOR 4개는 XNOR가 된다.

---

## 연습문제

**20.** 다음 불 대수식을 XOR와 AND 게이트로 나타내라.

$`\mathrm{F = A\overline{B}C\overline{D} + \overline{A}BC\overline{D} + A\overline{B}\overline{C}D + \overline{A}B\overline{C}D}`$

<details><summary>풀이</summary>

앞의 두 항과 뒤의 두 항에서 각각 공통 인수를 묶는다.

$`\mathrm{F = (A\overline{B} + \overline{A}B)C\overline{D} + (A\overline{B} + \overline{A}B)\overline{C}D = (A\overline{B} + \overline{A}B)(C\overline{D} + \overline{C}D)}`$

AB̅ + A̅B = A ⊕ B, CD̅ + C̅D = C ⊕ D이므로([1. XOR의 카르노 맵](#1-xor의-카르노-맵)) <b>F = (A ⊕ B)(C ⊕ D)</b>로, XOR 2개와 AND 1개로 그린다. 맵에서도 1인 칸 m5, m6, m9, m10은 A ⊕ B = 1인 두 행과 C ⊕ D = 1인 두 열이 겹치는 자리이다.

![연습문제 20 XOR와 AND 게이트로 그린 회로](images/ex9-20-ans.svg)

</details>

## 기출문제

**33.** 4변수들에 대한 카르노 맵이 그림과 같이 주어졌을 경우 이를 불 대수식으로 표현하면?

![체크무늬 4변수 카르노 맵](images/gi9-33.svg)

① A ⊕ B ⊕ C ⊕ D \
② (A + B) ⊕ (C + D) \
③ (A ⊕ B) + (C ⊕ D) \
④ AB ⊕ CD

<details><summary>정답과 풀이</summary>

**①** — 이웃한 칸끼리 1과 0이 번갈아 나오는 체크무늬로, 1의 개수가 홀수인 입력에서만 1이다. 하나도 묶이지 않는 이 모양은 4변수 XOR이다([1. XOR의 카르노 맵](#1-xor의-카르노-맵)).

</details>

**34.** 다음 카르노 맵을 간단히 한 논리식 F와 같은 게이트는?

![4변수 카르노 맵](images/gi9-34.svg)

![보기 ①\~④의 게이트](images/gi9-34-choices.svg)

<details><summary>정답과 풀이</summary>

**④** — AB = 01, 10인 두 행이 모두 1이다. 각 행을 묶으면 A̅B와 AB̅이므로 F = A̅B + AB̅ = A ⊕ B, 곧 XOR 게이트이다.

</details>

**52.** 다음 불 대수식을 간단히 하면?

$`\mathrm{AB\overline{C} \oplus  \overline{B}C \oplus  (\overline{A}C + B\overline{C}) \oplus  A\overline{B}}`$

① AB + A̅C + AB̅C \
② AB + BC + AB̅C \
③ A̅B + AB̅C̅ \
④ A̅B + BC̅ + AC̅

<details><summary>정답과 풀이</summary>

**③**

각 항의 최소항을 구한 뒤, 최소항마다 1이 되는 항의 개수가 홀수이면 1이다.

| 항 | 최소항 |
|---|---|
| ABC̅ | m6 |
| B̅C | m1, m5 |
| A̅C + BC̅ | m1, m2, m3, m6 |
| AB̅ | m4, m5 |

m1은 2번, m2는 1번, m3은 1번, m4는 1번, m5는 2번, m6은 2번 나오므로 결과는 Σm(2, 3, 4)이다. m2, m3을 묶으면 A̅B, m4는 홀로 AB̅C̅이므로 A̅B + AB̅C̅이다.

</details>

**86.** 다음 중 나머지 셋과 다른 논리값을 갖는 것은?

① (A + B)(A̅ + B̅) \
② $`\mathrm{(A + B)(\overline{AB})}`$ \
③ A̅B + AB̅ \
④ $`\mathrm{\overline{(A + \overline{B})(A + B)}}`$

<details><summary>정답과 풀이</summary>

**④** — ①, ②, ③은 모두 A ⊕ B이다. ④는 (A + B̅)(A + B) = A + BB̅ = A이므로 A̅이다.

</details>

**87.** 그림과 같은 논리회로의 출력 논리식이 아닌 것은?

![XOR 게이트](images/gi9-87.svg)

① $`\mathrm{Z = \overline{A \cdot  B + \overline{A + B}}}`$ \
② Z = A · B̅ + A̅ · B \
③ $`\mathrm{Z = (A + B)\overline{A \cdot  B}}`$ \
④ $`\mathrm{Z = \overline{A + B}(A \cdot  B)}`$

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{\overline{A + B} \cdot  AB = \overline{A}\overline{B} \cdot  AB = 0}`$이므로 XOR가 아니다. ①은 XNOR(AB + A̅B̅)의 부정이고, ③은 (A + B)(A̅ + B̅)이므로 모두 XOR이다([4-4 XOR 게이트](../week04-logic-gates/4-4-exclusive-gates.md#1-xor-게이트)).

</details>

**88.** XOR와 XNOR에 해당하는 논리식을 상호 변환한 아래의 식 중에서 틀린 것은?

① $`\mathrm{(\overline{A} + B)(A + \overline{B}) = \overline{A \oplus  B}}`$ \
② (A̅ · B) + (A · B̅) = A ⊕ B \
③ (A̅ + B̅)(A + B) = A ⊕ B \
④ $`\mathrm{(\overline{A} \cdot  \overline{B})(A + B) = \overline{A \oplus  B}}`$

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{\overline{A}\overline{B} \cdot  (A + B) = \overline{A}\overline{B} \cdot  \overline{\overline{A}\overline{B}} = 0}`$이므로 XNOR가 아니다. ①을 전개하면 A̅B̅ + AB이므로 XNOR가 맞다.

</details>

**89.** 그림과 같은 논리회로의 출력은?

![OR 게이트 2개와 AND 게이트로 된 회로](images/gi9-89.svg)

① Y = AB \
② Y = A̅B + AB \
③ Y = AB + AB̅ \
④ Y = A̅B + AB̅

<details><summary>정답과 풀이</summary>

**④** — 아래 OR는 입력에 버블이 있으므로 A̅ + B̅이다. Y = (A + B)(A̅ + B̅) = A̅B + AB̅이다.

</details>

**90.** 그림과 같은 논리회로에서 Y는 어떻게 표시되는가?

![NOR 게이트 3개로 된 회로](images/gi9-90.svg)

① Y = A̅B̅ \
② Y = A̅B + AB \
③ Y = AB̅ + A̅B \
④ Y = AB + A̅B̅

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{\overline{\overline{A} + B} = A\overline{B}, \overline{A + \overline{B}} = \overline{A}B}`$이므로 $`\mathrm{Y = \overline{A\overline{B} + \overline{A}B} = AB + \overline{A}\overline{B}}`$, 곧 XNOR이다.

</details>

**91.** XOR 기능을 수행하기 위해 필요한 NAND 게이트의 수는?

① 2개 \
② 3개 \
③ 4개 \
④ 5개

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{\overline{AB}}`$를 공통으로 써서 NAND 4개로 만든다([NAND 게이트만으로 XOR 만들기](#nand-게이트만으로-xor-만들기)).

</details>

**92.** 그림에서 NAND 게이트로 구성된 논리회로의 기능은 어느 게이트와 같은가? 단, A, B는 입력 단자, Y는 출력 단자다.

![NAND 게이트 4개로 된 회로](images/gi9-92.svg)

① AND 게이트 \
② NOR 게이트 \
③ XOR 게이트 \
④ XNOR 게이트

<details><summary>정답과 풀이</summary>

**③** — 첫 NAND 출력을 $`\mathrm{N = \overline{AB}}`$라 하면 가운데 두 NAND는 $`\mathrm{\overline{AN}, \overline{BN}}`$이고 $`\mathrm{Y = AN + BN = (A + B)\overline{AB} = A \oplus  B}`$이다.

</details>

**93.** 다음 논리회로의 출력은?

![NAND 게이트 4개로 된 회로](images/gi9-93.svg)

① (A + B)(A̅ + B̅) \
② $`\mathrm{AB \cdot  \overline{AB}}`$ \
③ A̅B̅(A + B) \
④ AB

<details><summary>정답과 풀이</summary>

**①** — 기출 92번과 같은 회로이다. $`\mathrm{X = (A + B) \cdot  \overline{AB} = (A + B)(\overline{A} + \overline{B})}`$이다.

</details>

**94.** 그림과 같은 논리회로의 출력 X는?

![NOT 게이트 2개와 NAND 게이트 3개로 된 회로](images/gi9-94.svg)

① A ⊕ B \
② AB + A̅B̅ \
③ AB̅ \
④ $`\mathrm{\overline{\overline{A} + \overline{B}}}`$

<details><summary>정답과 풀이</summary>

**①** — $`\mathrm{X = \overline{\overline{A\overline{B}} \cdot  \overline{\overline{A}B}} = A\overline{B} + \overline{A}B = A \oplus  B}`$이다. AND-OR 회로를 NAND-NAND로 바꾼 모양이다.

</details>

---

[🏠 9주차 학습 가이드](README.md) · [◀ 9-3. NAND와 NOR 게이트로의 변환](9-3-nand-nor-conversion.md)
