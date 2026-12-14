# 9-3. NAND와 NOR 게이트로의 변환 (6.7)

[🏠 9주차 학습 가이드](README.md) · [◀ 9-2. 5변수 · 6변수 카르노 맵](9-2-kmap-5-6-variables.md) · 다음: [9-4. XOR와 XNOR 게이트 ▶](9-4-xor-xnor-circuits.md)

---

회로를 설계할 때 **NAND와 NOR 게이트**(universal gate, 유니버설 게이트)만으로 모든 회로를 만들 수 있다. NAND와 NOR를 **만능 게이트**라고도 부르는 이유는, 이 두 게이트가 다른 어떤 종류의 게이트라도 구성할 수 있기 때문이다([4-3](../week04-logic-gates/4-3-universal-gates.md)).

## 1. 기본 게이트의 NAND · NOR 표현

[6-2](../week06-boolean-algebra/6-2-boolean-laws.md#드모르간-정리의-일반식)의 드모르간의 정리를 이용하면 모든 게이트를 NAND나 NOR로 표시할 수 있다.

| 게이트 | NAND · NOR 식 |
|---|---|
| NOT | $`\mathrm{\overline{A} = \overline{A + A} = \overline{A \cdot  A}}`$ |
| AND | $`\mathrm{AB = \overline{\overline{AB}} = \overline{\overline{A} + \overline{B}}}`$ |
| OR | $`\mathrm{A + B = \overline{\overline{A + B}} = \overline{\overline{A} \cdot  \overline{B}}}`$ |
| NAND | $`\mathrm{\overline{AB} = \overline{\overline{\overline{AB}}} = \overline{\overline{\overline{A} + \overline{B}}}}`$ |
| NOR | $`\mathrm{\overline{A + B} = \overline{\overline{\overline{A + B}}} = \overline{\overline{\overline{A} \cdot  \overline{B}}}}`$ |
| XOR | $`\mathrm{\overline{A}B + A\overline{B} = \overline{\overline{\overline{A}B + A\overline{B}}} = \overline{\overline{\overline{A}B} \cdot  \overline{A\overline{B}}} = \overline{(A + \overline{B})(\overline{A} + B)} = \overline{A + \overline{B}} + \overline{\overline{A} + B} = \overline{\overline{\overline{A + \overline{B}} + \overline{\overline{A} + B}}}}`$ |

### ★ 버블 이동 규칙

NOT 게이트를 간단하게 표현하는 동그라미 모양의 기호를 **버블**(bubble, 기포)이라 한다.

| 기호 | 같은 게이트 | 논리식 (드모르간 정리) |
|---|---|---|
| 입력에 버블이 붙은 OR | NAND | $`\mathrm{\overline{A} + \overline{B} = \overline{AB}}`$ |
| 입력에 버블이 붙은 AND | NOR | $`\mathrm{\overline{A} \cdot  \overline{B} = \overline{A + B}}`$ |

### 기본 게이트의 NAND · NOR 회로

| 기본 게이트 | NAND 게이트 표현 | NOR 게이트 표현 |
|---|---|---|
| NOT | 입력을 묶은 NAND 1개: $`\mathrm{\overline{A \cdot  A} = \overline{A}}`$ | 입력을 묶은 NOR 1개: $`\mathrm{\overline{A + A} = \overline{A}}`$ |
| AND | NAND → NAND 인버터 (2개) | A, B를 각각 NOR 인버터로 반전 → NOR (3개) |
| OR | A, B를 각각 NAND 인버터로 반전 → NAND (3개) | NOR → NOR 인버터 (2개) |
| XOR | NAND 4개: 첫 NAND(A, B)의 출력을 두 NAND에 나누어 A, B와 각각 넣고 마지막 NAND로 묶는다 | NOR 5개(XNOR 회로 뒤에 인버터) |
| NAND | NAND 1개 | NOR 인버터 2개 → NOR → NOR 인버터 (4개) |
| NOR | NAND 인버터 2개 → NAND → NAND 인버터 (4개) | NOR 1개 |

- 💡 NAND로 AND를 만들 때는 2개, OR를 만들 때는 3개가 든다. NOR는 반대로 OR에 2개, AND에 3개가 든다.

---

## 2. NAND 게이트만 이용한 회로

★ **SOP 논리식을 이중부정하고 드모르간의 정리를 적용**하면 NAND 게이트만으로 회로를 만들 수 있다. 논리식을 카르노 맵으로 간소화한 다음 NAND만으로 나타내는 과정을 본다.

![NAND 구현을 위한 카르노 맵](images/9-3-kmap-sop.svg)

$`\mathrm{F = A\overline{B}\overline{C} + \overline{A}\overline{C}\overline{D} + BD}`$ \
$`\mathrm{= \overline{\overline{A\overline{B}\overline{C} + \overline{A}\overline{C}\overline{D} + BD}}}`$ \
$`\mathrm{= \overline{\overline{A\overline{B}\overline{C}} \cdot  \overline{\overline{A}\overline{C}\overline{D}} \cdot  \overline{BD}}}`$

- 이 식을 그대로 그리면 **1단의 AND를 NAND로, 2단의 OR를 NAND로** 바꾼 회로가 된다. AND-OR 2레벨 회로는 **NAND-NAND 2레벨 회로**와 같다.

### 회로에서 바로 바꾸는 방법

원래의 AND-OR 회로를 그린 다음, **AND 게이트 뒤쪽에 버블을 2개 붙여 이중부정**한다.

1. AND 게이트 출력 쪽 버블 하나가 붙어 AND → **NAND**가 된다.
2. OR 게이트 입력 쪽에 버블 3개가 붙어 "부정 입력 3개를 갖는 OR" 게이트가 된다. 이는 드모르간의 정리에 따라 **NAND**이다: $`\mathrm{\overline{A} + \overline{B} + \overline{C} = \overline{ABC}}`$

> **예제 6-10.** F = C̅D̅ + ABC̅ + A̅C + B̅C를 NAND 게이트만 사용해 설계하라.
>
> $`\mathrm{F = \overline{C}\overline{D} + AB\overline{C} + \overline{A}C + \overline{B}C}`$ \
> $`\mathrm{= \overline{\overline{\overline{C}\overline{D} + AB\overline{C} + \overline{A}C + \overline{B}C}}}`$ \
> $`\mathrm{= \overline{\overline{\overline{C}\overline{D}} \cdot  \overline{AB\overline{C}} \cdot  \overline{\overline{A}C} \cdot  \overline{\overline{B}C}}}`$
>
> - (a) 원래 논리식은 AND 4개(C̅D̅, ABC̅, A̅C, B̅C)와 4입력 OR이다.
> - (b) AND 출력에 버블을 붙이고 OR 입력에도 버블을 붙이면, AND 4개는 NAND 4개가 되고 부정 입력 OR는 4입력 NAND가 된다.

---

## 3. NOR 게이트만 이용한 회로

★ 논리식을 **POS로 나타내고 이중부정**하면 NOR 게이트만으로 회로를 만들 수 있다. 카르노 맵에서 **0인 항들을 묶어** SOP와 반대로 나타낸다.

- 각 묶음의 변수를 +로 연결한다.
- 변수 값이 **0일 때는 NOT을 하지 않고, 1일 때 NOT을 한다.** 최대항과 같은 규칙이다([6-4](../week06-boolean-algebra/6-4-sop-and-pos.md#최대항-maxterm)).
- 각 묶음은 AND로 연결한다.

![0을 묶는 카르노 맵 (POS)](images/9-3-kmap-pos.svg)

또는 0을 묶어 F̅를 SOP로 나타낸 뒤 부정해 F를 만들 수 있다.

$`\mathrm{\overline{F} = \overline{B}C + C\overline{D} + \overline{A}\overline{B}D + AB\overline{D}}`$

$`\mathrm{F = \overline{\overline{F}} = \overline{\overline{B}C + C\overline{D} + \overline{A}\overline{B}D + AB\overline{D}}}`$ \
$`\mathrm{= \overline{\overline{B}C} \cdot  \overline{C\overline{D}} \cdot  \overline{\overline{A}\overline{B}D} \cdot  \overline{AB\overline{D}}}`$ \
= (B + C̅)(C̅ + D)(A + B + D̅)(A̅ + B̅ + D) ← 같은 POS

이 식으로 OR-AND 회로를 그린 뒤, NAND 때와 같은 방법으로 **OR 게이트 뒤에 이중부정**을 한다.

$`\mathrm{F = \overline{\overline{F}} = \overline{\overline{(B + \overline{C})(\overline{C} + D)(A + B + \overline{D})(\overline{A} + \overline{B} + D)}}}`$ \
$`\mathrm{= \overline{\overline{B + \overline{C}} + \overline{\overline{C} + D} + \overline{A + B + \overline{D}} + \overline{\overline{A} + \overline{B} + D}}}`$

1. OR 게이트 출력 쪽 버블 하나가 붙어 OR → **NOR**가 된다.
2. AND 게이트 앞쪽에 모두 NOT이 붙은 "부정 입력 AND"가 되는데, 이는 **NOR**와 같다: $`\mathrm{\overline{A}\overline{B}\overline{C} = \overline{A + B + C}}`$
3. 결과적으로 OR-AND 2레벨 회로는 **NOR-NOR 2레벨 회로**와 같다.

> **예제 6-11.** 다음 진리표를 만족하는 회로를 NOR 게이트만으로 설계하라.
>
> | ABCD | F | ABCD | F |
> |---|:-:|---|:-:|
> | 0000 | 1 | 1000 | 0 |
> | 0001 | 1 | 1001 | 0 |
> | 0010 | 0 | 1010 | 1 |
> | 0011 | 1 | 1011 | 1 |
> | 0100 | 0 | 1100 | 0 |
> | 0101 | 1 | 1101 | 1 |
> | 0110 | 0 | 1110 | 0 |
> | 0111 | 1 | 1111 | 1 |
>
> **(a) 카르노 맵**: 0인 칸은 2, 4, 6, 8, 9, 12, 14이다.
>
> ![예제 6-11 카르노 맵 (0 묶기)](images/9-3-ex6-11.svg)
>
> - (b) OR-AND 회로: OR 3개(B̅ + D, A̅ + B + C, A + C̅ + D) → 3입력 AND
> - (c) OR 출력에 이중부정: OR → NOR, AND는 부정 입력 AND가 된다.
> - (d) 부정 입력 AND를 NOR로 대체하면 **NOR 4개**로 이루어진 회로가 된다.

---

## 연습문제

**09.** 다음 불 함수를 POS 형태로 간소화하라.

① F(X, Y, Z) = Σm(2, 3, 6, 7) \
② F(X, Y, Z) = Σm(3, 5, 6, 7) \
③ F(X, Y, Z) = Σm(0, 2, 3, 4, 6) \
④ F(X, Y, Z) = Σm(1, 3, 5, 7) \
⑤ F(A, B, C, D) = ΠM(1, 3, 5, 7, 13, 15) \
⑥ F(W, X, Y, Z) = Σm(0, 2, 5, 6, 7, 8, 10) \
⑦ F(A, B, C, D) = Σm(0, 2, 4, 5, 6, 7, 8, 10, 13, 15) \
⑧ F(A, B, C, D) = Σm(0, 2, 3, 5, 7, 8, 10, 11, 14, 15) \
⑨ F(A, B, C, D) = Σm(1, 3, 5, 10, 11, 12, 13, 14, 15)

<details><summary>풀이</summary>

카르노 맵에서 0인 칸을 묶고, 묶음마다 값이 0인 변수는 그대로, 1인 변수는 NOT을 붙여 +로 잇는다([3. NOR 게이트만 이용한 회로](#3-nor-게이트만-이용한-회로)). 최대항을 만드는 규칙과 같다([6-4 최대항](../week06-boolean-algebra/6-4-sop-and-pos.md#최대항-maxterm)).

| 문제 | POS 간소화 결과 | 문제 | POS 간소화 결과 |
|:-:|---|:-:|---|
| ① | Y | ⑥ | (W̅ + X̅)(X + Z̅)(X̅ + Y + Z) |
| ② | (X + Y)(X + Z)(Y + Z) | ⑦ | (B + D̅)(A̅ + B̅ + D) |
| ③ | (X̅ + Z̅)(Y + Z̅) | ⑧ | (A̅ + B̅ + C)(A + B̅ + D)(B + C + D̅) |
| ④ | Z | ⑨ | (A + D)(A̅ + B + C)(A + B̅ + C̅) |
| ⑤ | (A + D̅)(B̅ + D̅) | | |

①과 ④는 0이 한 줄(4칸)로 모여 있어 변수 하나만 남는다. ⑤는 처음부터 0인 칸(M1, M3, M5, M7, M13, M15)이 주어진 경우이다.

![연습문제 9 카르노 맵 풀이 (0을 묶음)](images/ex9-09-ans.svg)

</details>

**10.** 다음 불 함수를 SOP와 POS로 나타내라.

① F = (AB + C)(B + C̅D) \
② F = X̅ + X(X + Y̅)(Y + Z̅) \
③ F = AC̅ + B̅D + A̅CD + ABCD \
④ F = (A̅ + B̅ + D̅)(A + B̅ + C̅)(A̅ + B + D̅)(B + C̅ + D̅) \
⑤ F = (A̅ + B̅ + D)(A̅ + D̅)(A + B + D̅)(A + B̅ + C + D)

<details><summary>풀이</summary>

식을 맵에 옮긴 뒤 1을 묶어 SOP, 0을 묶어 POS를 얻는다. 곱의 형태로 주어진 ④, ⑤는 각 합의 항이 0이 되는 칸을 0으로 표시하면 된다.

| 문제 | 최소항 | SOP | POS |
|:-:|---|---|---|
| ① | Σm(6, 7, 12, 13, 14, 15) | AB + BC | B(A + C) |
| ② | Σm(0, 1, 2, 3, 4, 6, 7) | X̅ + Y + Z̅ | X̅ + Y + Z̅ |
| ③ | Σm(1, 3, 7, 8, 9, 11, 12, 13, 15) | AC̅ + B̅D + CD | (A + D)(C̅ + D)(A + B̅ + C) |
| ④ | Σm(0, 1, 2, 4, 5, 8, 10, 12, 14) | AD̅ + A̅C̅ + B̅D̅ | (A̅ + D̅)(C̅ + D̅)(A + B̅ + C̅) |
| ⑤ | Σm(0, 2, 5, 6, 7, 8, 10) | B̅D̅ + A̅BC + A̅BD 또는 B̅D̅ + A̅BD + A̅CD̅ | (A̅ + B̅)(B + D̅)(B̅ + C + D) |

- ① 전개하면 AB + ABC̅D + BC + CC̅D = AB + BC이다. 공통인 B를 묶으면 POS는 B(A + C)이다.
- ② X(X + Y̅) = X이므로 X̅ + X(Y + Z̅) = X̅ + Y + Z̅이다([흡수 법칙](../week06-boolean-algebra/6-2-boolean-laws.md#드모르간의-정리--흡수-법칙--합의의-정리)). 0은 M5 하나뿐이므로 SOP와 POS가 같은 식이 된다.

</details>

**11.** 다음 식을 SOP로 표현하라.

① F = (A + B + C + D̅)(B + C̅ + D)(A + C) \
② F = (A̅ + B + C̅)(B + C̅ + D)(B̅ + D̅) \
③ F = (A̅ + B)(C + D)(A̅ + C)(B + C̅ + D) \
④ F = (A + B + C)(B̅ + C + D)(A + B̅ + D)(B + C̅ + D̅)

<details><summary>풀이</summary>

각 합의 항이 0이 되는 칸에 0을 표시하고, 남은 1을 묶는다. 예를 들어 ①의 (A + C)는 A = 0, C = 0인 4칸(m0, m1, m4, m5)을 0으로 만든다.

| 문제 | 1인 칸 | SOP |
|:-:|---|---|
| ① | Σm(3, 6, 7, 8, 9, 11, 12, 13, 14, 15) | AC̅ + BC + CD |
| ② | Σm(0, 1, 3, 4, 6, 8, 9, 12, 14) | BD̅ + B̅C̅ + A̅B̅D |
| ③ | Σm(1, 3, 5, 6, 7, 14, 15) | A̅D + BC |
| ④ | Σm(2, 5, 7, 8, 9, 10, 13, 14, 15) | BD + ABC + AB̅C̅ + B̅CD̅ 또는 BD + AB̅C̅ + ACD̅ + B̅CD̅ |

</details>

**12.** 다음 SOP를 POS로 변환하라.

① F = AC + A̅D̅ \
② F = A̅BC̅ + ABC + BD \
③ F = BC̅D + A̅B̅D + B̅CD̅

<details><summary>풀이</summary>

SOP를 맵에 옮긴 뒤 빈칸(0)을 묶는다.

- ① **F = (A̅ + C)(A + D̅)**
- ② **F = B(A̅ + C + D)(A + C̅ + D)**
- ③ **F = (B̅ + C̅)(C + D)(A̅ + B + D̅)**

①은 분배 법칙으로도 확인할 수 있다. (A̅ + C)(A + D̅) = A̅D̅ + AC + CD̅이고, CD̅는 AC와 A̅D̅의 합의항이므로 AC + A̅D̅로 돌아간다.

![연습문제 12 카르노 맵 풀이 (0을 묶음)](images/ex9-12-ans.svg)

</details>

**13.** 다음 논리식에서 SOP 및 POS의 최소항과 최대항을 각각 구하라.

① F(A, B, C, D) = Σm(2, 3, 5, 7, 10, 13, 14, 15) (답 : SOP 1개, POS 1개) \
② F(A, B, C, D) = Σm(3, 4, 9, 13, 14, 15) + Σd(2, 5, 10, 12) (답 : SOP 1개, POS 2개) \
③ F(A, B, C, D) = Σm(4, 6, 11, 12, 13) + Σd(3, 5, 7, 9, 10, 15) (답 : SOP 2개, POS 8개) \
④ F(A, B, C, D) = Σm(1, 5, 6, 7, 8, 9, 10, 12, 13, 14, 15) (답 : SOP 1개, POS 2개) \
⑤ F(A, B, C, D) = Σm(0, 2, 4, 6, 7, 9, 11, 12, 13, 14, 15) (답 : SOP 2개, POS 1개) \
⑥ F(A, B, C, D) = Σm(1, 4, 5, 6, 7, 9, 11, 13, 15) (답 : SOP 1개, POS 1개) \
⑦ F(A, B, C, D) = Σm(2, 4, 5, 6, 7, 10, 11, 15) (답 : SOP 1개, POS 1개) \
⑧ F(A, B, C, D) = Σm(0, 4, 6, 9, 10, 11, 14) + Σd(1, 3, 5, 7) (답 : SOP 1개, POS 1개) \
⑨ F(A, B, C, D) = Σm(4, 6, 9, 10, 11, 13) + Σd(2, 12, 15) (답 : SOP 2개, POS 2개) \
⑩ F(A, B, C, D) = Σm(0, 1, 2, 5, 7, 9) + Σd(6, 8, 11, 13, 14, 15) (답 : SOP 4개, POS 2개) \
⑪ F(A, B, C, D) = Σm(0, 1, 4, 6, 10, 14) + Σd(5, 7, 8, 9, 11, 12, 15) (답 : SOP 13개, POS 3개) \
⑫ F(A, B, C, D) = Σm(1, 3, 7, 11, 13, 14) + Σd(0, 2, 5, 8, 10, 12, 15) (답 : SOP 6개, POS 1개)

<details><summary>풀이</summary>

같은 맵에서 1(과 필요한 무관항)을 묶으면 SOP, 0(과 필요한 무관항)을 묶으면 POS가 된다. 무관항은 SOP와 POS에서 서로 다르게 써도 된다([8-3 무관항이 있을 때의 선택적 묶음](../week08-karnaugh-map-basics/8-3-dont-care-kmap.md#3-무관항이-있을-때의-선택적-묶음)). 구한 답의 개수는 문제에 제시된 개수와 모두 같다.

| 문제 | SOP | POS |
|:-:|---|---|
| ① | BD + ACD̅ + A̅B̅C | (B + C)(C + D)(A̅ + B + D̅)(A + B̅ + D) |
| ② | AB + BC̅ + AC̅D + A̅B̅C | (B + D)(A̅ + B + C̅)(A + B̅ + C̅)(A + B + C) 또는 (B + D)(A̅ + B + C̅)(A + B̅ + C̅)(A + C + D̅) |
| ③ | AD + A̅B + BC̅ 또는 A̅B + BC̅ + CD | (A + B)(B + C)(A̅ + B̅ + C̅) 외 7가지 |
| ④ | AD̅ + BC + C̅D | (A + B + C̅)(A + C + D)(B + C̅ + D̅) 또는 (A + B + D)(A + C + D)(B + C̅ + D̅) |
| ⑤ | AB + AD + A̅D̅ + BC 또는 AD + A̅D̅ + BC + BD̅ | (A̅ + B + D)(A + B + D̅)(A + C + D̅) |
| ⑥ | AD + A̅B + C̅D | (A̅ + D)(B + D)(A + B + C̅) |
| ⑦ | A̅B + ACD + B̅CD̅ | (A̅ + C)(B + C)(A̅ + B̅ + D)(A + B + D̅) |
| ⑧ | A̅B + A̅C̅ + B̅D + ACD̅ | (B̅ + D̅)(A̅ + C + D)(A + B + C̅) |
| ⑨ | AD + AB̅C + A̅BD̅ 또는 AD + A̅BD̅ + B̅CD̅ | (A + D̅)(A̅ + B̅ + C̅)(B + C + D) 또는 (A + D̅)(A̅ + B̅ + D)(B + C + D) |
| ⑩ | BD + B̅C̅ + A̅B̅D̅ 외 3가지 | (A̅ + C̅)(B̅ + D)(B + C̅ + D̅) 또는 (A̅ + D)(B̅ + D)(B + C̅ + D̅) |
| ⑪ | AC + A̅B + A̅C̅ 외 12가지 | (A̅ + C)(A + B + C̅), (A̅ + D̅)(A + B + C̅), (B̅ + D̅)(A + B + C̅) |
| ⑫ | AB + A̅B̅ + CD 외 5가지 | (A + D)(A̅ + B + C) |

답이 여러 개인 문제의 나머지는 다음과 같다.

- ③ POS: (A + B)(B + D)(A̅ + B̅ + C̅), (A + D̅)(B + D)(A̅ + B̅ + C̅), (B + C)(B + D)(A̅ + B̅ + C̅), (A + B)(B + C)(A̅ + C̅ + D), (A + B)(B + D)(A̅ + C̅ + D), (A + D̅)(B + D)(A̅ + C̅ + D), (B + C)(B + D)(A̅ + C̅ + D)
- ⑩ SOP: BC + C̅D + A̅B̅D̅, BD + C̅D + A̅B̅D̅, BD + B̅C̅ + A̅CD̅
- ⑪ SOP: AD̅ + A̅B + A̅C̅, AC + A̅B + B̅C̅, AD̅ + A̅B + B̅C̅, AB̅ + A̅C̅ + BC, AB̅ + A̅C̅ + BD̅, AB̅ + BD̅ + B̅C̅, AC + A̅C̅ + BC, AC + A̅C̅ + BD̅, AD̅ + A̅C̅ + BC, AD̅ + A̅C̅ + BD̅, AC + BD̅ + B̅C̅, AD̅ + BD̅ + B̅C̅
- ⑫ SOP: AC + A̅B̅ + BD, AB + AC + A̅D, AB + A̅D + B̅C, AB + A̅D + CD, AC + A̅D + BD

그림은 문제마다 왼쪽에 SOP, 오른쪽에 POS의 첫 번째 답을 나타냈다.

![연습문제 13 ①\~⑥ SOP · POS 카르노 맵 풀이](images/ex9-13-ans1.svg)


![연습문제 13 ⑦\~⑫ SOP · POS 카르노 맵 풀이](images/ex9-13-ans2.svg)

</details>

**17.** 연습문제 14번의 결과를 NAND와 NOR 게이트만으로 나타내라.

<details><summary>풀이</summary>

[9-1 연습문제 14](9-1-kmap-from-expressions.md#연습문제)의 간소화 결과는 ① A̅B + BD̅, ② AB + BC̅ + BD̅, ③ A̅B + AC, ④ A + B + C + D이다. 입력의 NOT은 입력을 묶은 NAND(또는 NOR) 게이트로 만든다.

NAND만 쓸 때는 SOP를 이중부정해 AND-OR를 NAND-NAND로 바꾼다([2. NAND 게이트만 이용한 회로](#2-nand-게이트만-이용한-회로)).

- ① $`\mathrm{F = \overline{\overline{\overline{A}B} \cdot  \overline{B\overline{D}}}}`$
- ② $`\mathrm{F = \overline{\overline{AB} \cdot  \overline{B\overline{C}} \cdot  \overline{B\overline{D}}}}`$
- ③ $`\mathrm{F = \overline{\overline{\overline{A}B} \cdot  \overline{AC}}}`$
- ④ $`\mathrm{F = A + B + C + D = \overline{\overline{A} \cdot  \overline{B} \cdot  \overline{C} \cdot  \overline{D}}}`$

![연습문제 17 NAND 게이트만으로 그린 회로](images/ex9-17-nand.svg)


NOR만 쓸 때는 POS로 바꾼 뒤 이중부정해 OR-AND를 NOR-NOR로 바꾼다([3. NOR 게이트만 이용한 회로](#3-nor-게이트만-이용한-회로)).

- ① $`\mathrm{F = B(\overline{A} + \overline{D}) = \overline{\overline{B} + \overline{\overline{A} + \overline{D}}}}`$
- ② $`\mathrm{F = B(A + \overline{C} + \overline{D}) = \overline{\overline{B} + \overline{A + \overline{C} + \overline{D}}}}`$
- ③ $`\mathrm{F = (A + B)(\overline{A} + C) = \overline{\overline{A + B} + \overline{\overline{A} + C}}}`$
- ④ $`\mathrm{F = \overline{\overline{A + B + C + D}}}`$, 곧 4입력 NOR 뒤에 NOR 인버터를 붙인다.

![연습문제 17 NOR 게이트만으로 그린 회로](images/ex9-17-nor.svg)

</details>

**18.** 다음 불 대수식을 간소화하고 NAND 게이트만으로 나타내라. 단, 입력으로서 A, B, C, D뿐만 아니라 그 반전도 이용 가능하다고 가정한다.

① F = AB̅ + C̅D̅ + A̅CD̅ \
② F = A̅B + A(B̅ + CD)

<details><summary>풀이</summary>

- ① A̅CD̅와 A̅C̅D̅(C̅D̅에 포함)를 묶으면 A̅D̅이므로 **F = AB̅ + A̅D̅ + C̅D̅**이고, $`\mathrm{F = \overline{\overline{A\overline{B}} \cdot  \overline{\overline{A}\overline{D}} \cdot  \overline{\overline{C}\overline{D}}}}`$이다. 맵에서 C̅D̅의 칸은 AB̅와 A̅D̅로 모두 덮이지 않으므로(m12) 세 항이 모두 필요하다.
- ② 전개하면 A̅B + AB̅ + ACD이므로 $`\mathrm{F = \overline{\overline{\overline{A}B} \cdot  \overline{A\overline{B}} \cdot  \overline{ACD}}}`$이다. ACD 대신 BCD를 써도 같은 함수가 된다.

반전 입력을 쓸 수 있으므로 인버터 없이 2단 NAND로 그린다.

![연습문제 18 NAND 게이트만으로 그린 회로](images/ex9-18-ans.svg)

</details>

**19.** 다음 불 대수식을 간소화하고 NOR 게이트만으로 나타내라. 단, 입력으로서 A, B, C, D뿐만 아니라 그 반전도 이용 가능하다고 가정한다.

① F(A, B, C, D) = AB̅ + ABD + ABD̅ + A̅C̅D̅ + A̅BC̅ \
② F(A, B, C, D) = BD + BCD̅ + ABC̅D \
③ F(A, B, C, D) = Σm(0, 1, 2, 3, 7, 8, 10) + Σd(5, 6, 11, 15)

<details><summary>풀이</summary>

NOR로 그리려면 0을 묶어 POS를 구한 뒤 이중부정한다.

- ① AB̅ + ABD + ABD̅ = A이므로 F = A + A̅C̅D̅ + A̅BC̅ = A + C̅D̅ + BC̅이다. POS는 <b>F = (A + C̅)(A + B + D̅)</b>이고, $`\mathrm{F = \overline{\overline{A + \overline{C}} + \overline{A + B + \overline{D}}}}`$이다.
- ② BD + BCD̅ = B(D + C)이고 ABC̅D는 BD에 포함되므로 F = BC + BD이다. POS는 <b>F = B(C + D)</b>이고, $`\mathrm{F = \overline{\overline{B} + \overline{C + D}}}`$이다.
- ③ SOP는 A̅D + B̅D̅이고, 무관항 m5, m6, m11, m15를 활용해 0을 묶으면 <b>F = (A̅ + D̅)(B̅ + D)</b>이다. $`\mathrm{F = \overline{\overline{\overline{A} + \overline{D}} + \overline{\overline{B} + D}}}`$이다.

![연습문제 19 NOR 게이트만으로 그린 회로](images/ex9-19-ans.svg)

</details>

## 기출문제

**59.** F(A, B, C, D) = Σm(0, 1, 2, 5, 8, 9, 10)을 maxterm(product of sums)으로 간소화한 것은?

① F = B̅D̅ + B̅C̅ + A̅C̅D \
② F = AB + CD + BD̅ \
③ F = (A̅ + B̅)(C̅ + D̅)(B̅ + D) \
④ F = (B + D)(B + C)(A + C + D̅)

<details><summary>정답과 풀이</summary>

**③** — 0인 칸은 m3, m4, m6, m7, m11, m12, m13, m14, m15이다. AB = 11 행은 (A̅ + B̅), CD = 11 열은 (C̅ + D̅), B = 1이고 D = 0인 m4, m6, m12, m14는 (B̅ + D)로 묶인다. ①은 같은 함수의 SOP이다.

</details>

**74.** 다음 중 모든 디지털 시스템을 설계할 수 있는 범용 게이트(universal gate)는?

① AND 게이트 \
② OR 게이트 \
③ NOR 게이트 \
④ XOR 게이트

<details><summary>정답과 풀이</summary>

**③** — NAND와 NOR는 각각 한 종류만으로 NOT, AND, OR를 모두 만들 수 있으므로 범용 게이트이다([4-3 범용 게이트](../week04-logic-gates/4-3-universal-gates.md)).

</details>

**75.** 다음 중 논리 게이트의 설명으로 틀린 것은?

① 불 대수식은 AND, OR, NOT의 연산자로 이루어진다. \
② 기본 논리회로는 AND, OR, NOT 게이트로 나타낼 수 있다. \
③ 모든 불 대수식을 NAND 게이트로 나타낼 수 있다. \
④ 모든 불 대수식을 XOR 게이트로 나타낼 수 있다.

<details><summary>정답과 풀이</summary>

**④** — XOR만으로는 AND나 OR를 만들 수 없으므로 모든 식을 나타낼 수 없다. 모든 식을 한 종류로 나타낼 수 있는 것은 NAND와 NOR뿐이다.

</details>

**76.** 다음 논리회로의 구성에 대한 설명으로 옳은 것은?

![NAND 게이트 3개로 된 회로](images/gi9-76.svg)

① NAND 게이트를 연결하여 NOR 게이트를 구성하였다. \
② NAND 게이트를 연결하여 XOR 게이트를 구성하였다. \
③ NAND 게이트를 연결하여 OR 게이트를 구성하였다. \
④ NAND 게이트를 연결하여 AND 게이트를 구성하였다.

<details><summary>정답과 풀이</summary>

**③** — 앞의 두 NAND는 인버터이므로 $`\mathrm{Y = \overline{\overline{A} \cdot  \overline{B}} = A + B}`$이다([기본 게이트의 NAND · NOR 회로](#기본-게이트의-nand--nor-회로)).

</details>

**77.** 다음 회로를 NAND 게이트만을 사용해 구성하면?

![NOT, OR, NAND 게이트로 된 회로](images/gi9-77.svg)

![보기 ①\~④의 NAND 회로](images/gi9-77-choices.svg)

<details><summary>정답과 풀이</summary>

**①** — $`\mathrm{Y = \overline{(\overline{A} + B) \cdot  \overline{B}} = \overline{\overline{A}\overline{B}} = A + B}`$이다. A + B는 인버터 NAND 2개 뒤에 NAND를 붙여 만들므로 ①이다.

</details>

**78.** 논리식 Y = (A + B)(C + D)를 NOR 게이트만을 사용해 표시할 때 몇 개의 NOR 게이트가 필요한가?

① 2개 \
② 3개 \
③ 4개 \
④ 5개

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{Y = \overline{\overline{A + B} + \overline{C + D}}}`$이므로 NOR(A, B), NOR(C, D)와 이 둘을 받는 NOR로 3개가 필요하다.

</details>

**79.** 입력이 A, B, C인 다음 논리식을 입력이 2개인 NAND 게이트만으로 구성할 경우 최소 몇 개의 NAND 게이트가 필요한가?

$`\mathrm{F = \overline{A}\overline{B}C + A\overline{B}C + ABC}`$

① 6개 \
② 5개 \
③ 4개 \
④ 3개

<details><summary>정답과 풀이</summary>

**③** — 간소화하면 F = B̅C + AC = C(A + B̅)이다. $`\mathrm{A + \overline{B} = \overline{\overline{A}B}}`$이므로 NAND(A, A)로 A̅를 만들고 NAND(A̅, B)로 A + B̅를 얻는다(2개). 여기에 C를 AND하려면 NAND와 인버터 NAND가 필요하므로(2개) 모두 4개이다.

</details>

**80.** 불 함수가 $`\mathrm{F = A(B + CD) + \overline{BC}}`$일 때, NAND 게이트만을 사용해 조합논리회로를 구성한다면 필요한 게이트의 수는? 단, 모든 NAND 게이트는 2입력 NAND 게이트이다.

① 6개 \
② 7개 \
③ 8개 \
④ 9개

<details><summary>정답과 풀이</summary>

**②**

식의 모양 그대로 2입력 NAND로 옮기면 다음 7개이다.

- $`\mathrm{\overline{CD}}`$: NAND(C, D) 1개
- B̅: NAND(B, B) 1개
- $`\mathrm{B + CD = \overline{\overline{B} \cdot  \overline{CD}}}`$: 1개
- $`\mathrm{\overline{A(B + CD)}}`$: 1개
- $`\mathrm{\overline{BC}}`$: NAND(B, C) 1개
- BC: $`\mathrm{\overline{BC}}`$를 반전하는 NAND 1개
- $`\mathrm{F = \overline{\overline{A(B + CD)} \cdot  BC}}`$: 1개

</details>

**81.** 다음에 주어진 논리식 F₁, F₂, F₃을 2입력 NAND 게이트로 구현할 경우, 모두 몇 개의 게이트가 필요한가?

F₁ = AB + CD  F₂ = AB  F₃ = ABC

① 4개 \
② 5개 \
③ 6개 \
④ 7개

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{F_{1} = \overline{\overline{AB} \cdot  \overline{CD}}}`$는 NAND 3개이다. F₂는 F₁에서 만든 $`\mathrm{\overline{AB}}`$를 반전해 1개, F₃ = AB · C는 F₂와 C를 NAND한 뒤 반전해 2개이다. 게이트를 함께 쓰면 3 + 1 + 2 = 6개이다.

</details>

**82.** 다음의 논리식을 최소의 NAND 게이트만으로 구성하기 위해 필요로 하는 NAND 게이트의 종류와 개수가 옳은 것은? 단, 인버터는 2입력 NAND 게이트를 사용한다.

$`\mathrm{Y = ABC + A\overline{B}C + \overline{A}\overline{B}}`$

① 2입력 NAND 3개, 3입력 NAND 4개 \
② 2입력 NAND 3개, 3입력 NAND 3개 \
③ 2입력 NAND 4개, 3입력 NAND 3개 \
④ 2입력 NAND 2개, 3입력 NAND 4개

<details><summary>정답과 풀이</summary>

**②** — 식을 그대로 NAND-NAND로 옮기면 A̅, B̅를 만드는 인버터 2개와 A̅B̅ 항에 2입력 NAND 1개, ABC와 AB̅C 항에 3입력 NAND 2개, 세 항을 모으는 출력에 3입력 NAND 1개가 필요하다. 2입력 3개, 3입력 3개이다.

</details>

**83.** 불 함수 f = wx + x̅y + z를 NAND 게이트로 구성하기 위한 식은?

① $`\mathrm{f = \overline{\overline{wx} \cdot  \overline{\overline{x}y} \cdot  \overline{z}}}`$ \
② $`\mathrm{f = \overline{wx} \cdot  (\overline{x} \cdot  \overline{y}) \cdot  \overline{z}}`$ \
③ $`\mathrm{f = \overline{\overline{wx} + (\overline{x} \cdot  \overline{y}) + \overline{z}}}`$ \
④ $`\mathrm{f = \overline{wx} + (\overline{x} \cdot  \overline{y}) + \overline{z}}`$

<details><summary>정답과 풀이</summary>

**①** — 이중부정한 뒤 드모르간의 정리를 적용하면 $`\mathrm{f = \overline{\overline{wx + \overline{x}y + z}} = \overline{\overline{wx} \cdot  \overline{\overline{x}y} \cdot  \overline{z}}}`$이다. 한 변수 항 z는 NAND를 거치지 않고 반전해 넣는다.

</details>

**84.** 다음과 같은 논리회로가 주어졌을 때 출력 F의 값으로 가장 옳은 것은?

![NAND 게이트 6개로 된 회로](images/gi9-84.svg)

① $`\mathrm{F = \overline{A}B + A\overline{B} + \overline{AB}}`$ \
② F = AB̅ + A̅B̅ + A̅C \
③ F = AB + B̅C + AC̅ \
④ $`\mathrm{F = \overline{AB} + B\overline{C} + \overline{A}C}`$

<details><summary>정답과 풀이</summary>

**②** — 앞의 두 NAND는 A̅, B̅를 만든다. 가운데 NAND 3개의 출력은 $`\mathrm{\overline{A\overline{B}}, \overline{\overline{B}\overline{A}}, \overline{\overline{A}C}}`$이고, 이를 받는 3입력 NAND의 출력은 F = AB̅ + A̅B̅ + A̅C이다.

</details>

**85.** 다음 회로를 NOR 회로로 변경한 것으로 옳은 것은?

![AND와 OR 게이트로 된 회로](images/gi9-85.svg)

![보기 ①\~④의 NOR 회로](images/gi9-85-choices.svg)

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{Y = \overline{A}\overline{B}(C + D) = \overline{A + B} \cdot  (C + D)}`$이다. $`\mathrm{\overline{A + B}}`$는 NOR(A, B)이고, AND를 NOR로 바꾸려면 두 입력을 반전해야 하므로 $`\mathrm{Y = \overline{(A + B) + \overline{C + D}}}`$이다. 따라서 NOR(A, B) 뒤에 인버터 NOR를 붙여 A + B를 만들고, NOR(C, D)와 함께 마지막 NOR에 넣은 ③이다.

</details>

---

[🏠 9주차 학습 가이드](README.md) · [◀ 9-2. 5변수 · 6변수 카르노 맵](9-2-kmap-5-6-variables.md) · 다음: [9-4. XOR와 XNOR 게이트 ▶](9-4-xor-xnor-circuits.md)
