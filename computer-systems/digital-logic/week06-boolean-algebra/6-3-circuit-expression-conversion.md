# 6-3. 논리회로와 논리식의 변환 (5.3\~5.4)

[🏠 6주차 학습 가이드](README.md) · [◀ 6-2. 불 대수 법칙](6-2-boolean-laws.md) · 다음: [6-4. 곱의 합 · 최소항과 합의 곱 · 최대항 ▶](6-4-sop-and-pos.md)

---

## 1. 논리회로 → 논리식 (5.3)

논리회로를 분석하려면 회로를 논리식으로 나타낸다.

★ 방법: 입력 변수를 파악하고(없으면 정의하고), **입력단부터 출력단 쪽으로** 게이트를 하나씩 거칠 때마다 **그 게이트의 출력 식을 적어 나간다.**

### 예: F = (C + D)AB + B̅C

![회로에서 논리식 구하기](images/6-3-circuit-to-expr.svg)

1. C, D가 OR 게이트로 연결되어 있으므로 C + D이다.
2. A, B가 AND 게이트로 연결되어 있으므로 AB이다.
3. B̅와 C도 AND 게이트로 연결되어 있으므로 B̅C이다.
4. 2번째 단에서 C + D와 AB가 AND 게이트로 들어가므로 (C + D)AB이다.
5. B̅C는 2번째 단을 거치지 않고 (C + D)AB와 함께 마지막 단 OR 게이트의 입력이 된다. 최종 논리식은 **(C + D)AB + B̅C** 이다.

### 2단계 회로의 예

| 회로 | 각 게이트의 출력 | 논리식 |
|---|---|---|
| AND 3개(A̅BC, B̅D, A̅C) → OR | A̅BC, B̅D, A̅C | F = A̅BC + B̅D + A̅C |
| OR 3개(A̅ + B + C, B̅ + D, A̅ + C) → AND | A̅ + B + C, B̅ + D, A̅ + C | F = (A̅ + B + C)(B̅ + D)(A̅ + C) |

> **예제 5-4.** 다음 회로의 논리식을 구하라. B, C는 AND로 묶이고, 그 출력과 A̅가 OR로 묶인다. A, B, C̅는 OR로 묶인다. 두 OR 출력이 마지막 AND로 들어간다.
>
> ![예제 5-4 회로](images/6-3-ex5-4.svg)

---

## 2. 논리식 → 논리회로 (5.4)

기본 게이트 AND, OR, NOT으로 논리식에서 회로를 구성한다.

### AND-OR 회로

F = A̅B + AB̅ + BC는 **AND-OR** 회로이다.

1. 각 항 A̅B, AB̅, BC는 AND이므로 각각 AND 게이트로 그린다. NOT은 우선 생각하지 않는다.
2. 세 AND 게이트의 출력을 OR 게이트의 입력으로 쓴다.

| (a) 보수 입력 사용 | (b) NOT 게이트 사용 |
|---|---|
| A̅, B̅ 같은 보수 입력을 그대로 받는다고 보고 그린다. 보수 입력이 가능할 때나 회로를 간단히 나타낼 때 쓴다. | 입력은 A, B, C만 받고, NOT 게이트로 A̅, B̅를 만들어 AND 게이트에 넣는다. |

```mermaid
flowchart LR
    A["A"] --> NA["NOT → A̅"]
    B["B"] --> NB["NOT → B̅"]
    NA --> G1["AND: A̅B"]
    B --> G1
    A --> G2["AND: AB̅"]
    NB --> G2
    B --> G3["AND: BC"]
    C["C"] --> G3
    G1 --> O["OR"]
    G2 --> O
    G3 --> O
    O --> F["F = A̅B + AB̅ + BC"]
```

F(A, B, C) = A̅B̅C̅ + A̅BC + AB̅C̅ + AB̅C + ABC처럼 항이 많아도 회로는 어렵지 않다. 각 항마다 3입력 AND 게이트를 그리고, 다섯 AND의 출력을 **5입력 OR 게이트**에 넣는다.

### OR-AND 회로

F = (A + B)(A̅ + B̅ + C)는 **OR-AND** 회로이다. 각 OR 항에 대해 OR 게이트를 그리고, 모든 OR 게이트 출력을 AND 게이트 입력으로 쓴다.

### 다단계 회로

F = E̅ + BC̅D + (CE + B̅)A는 AND-OR나 OR-AND의 2단계로 구성되지 않고 복합적으로 구성된다. 입력 순서대로 따라가며 같은 방법으로 그린다.

1. 1단계: E̅, BC̅D, CE, B̅를 만든다.
2. 2단계: CE + B̅를 만든다.
3. 3단계: (CE + B̅)A를 만든다.
4. 마지막: E̅, BC̅D, (CE + B̅)A를 OR 게이트의 입력으로 연결한다.

```mermaid
flowchart LR
    C["C"] --> CE["AND: CE"]
    E["E"] --> CE
    B["B"] --> NB["NOT: B̅"]
    CE --> OR1["OR: CE + B̅"]
    NB --> OR1
    OR1 --> AND2["AND: (CE + B̅)A"]
    A["A"] --> AND2
    C --> NC["NOT: C̅"]
    B --> BCD["AND: BC̅D"]
    NC --> BCD
    D["D"] --> BCD
    E --> NE["NOT: E̅"]
    NE --> OUT["OR"]
    BCD --> OUT
    AND2 --> OUT
    OUT --> F["F = E̅ + BC̅D + (CE + B̅)A"]
```

- 이처럼 논리식의 가장 앞단 회로부터 최종 출력단까지 순서대로 게이트를 그려 나가면 원하는 회로를 만들 수 있다.

---

## 연습문제

**07.** 자동차 경고 버저(buzzer)의 논리를 설계하려고 한다. 경고 버저는 전조등(H)이 켜지고 운전석 문(D)이 열려 있거나, 또는 시동장치에 키(K)가 꽂혀 있고 운전석 문(D)이 열려 있을 때 동작한다. 자동차 경고 버저의 논리식을 작성하라. 작성한 논리식을 AND 게이트 2개, OR 게이트 1개를 사용해 논리회로를 그려라. 또 AND 게이트 1개, OR 게이트 1개를 사용해 논리회로를 그려라.

<details><summary>풀이</summary>

"H이고 D" 또는 "K이고 D"이므로 **Z = HD + KD**이다. 분배 법칙으로 D를 묶으면 <b>Z = D(H + K)</b>가 된다.

- ① Z = HD + KD: AND 2개(HD, KD)의 출력을 OR 1개로 모은 AND-OR 회로([AND-OR 회로](#and-or-회로))
- ② Z = D(H + K): OR 1개(H + K)의 출력과 D를 AND 1개로 묶은 회로


![① AND 2개와 OR 1개, ② OR 1개와 AND 1개로 그린 경고 버저 회로](images/ex6-07-ans.svg)

</details>

**08.** 입력 신호 A, 제어 신호 B, 출력 X와 Y가 다음과 같이 동작하는 논리회로를 설계하라.

- B = 1이면 출력 X는 입력 A를 따르고, 출력 Y는 0이 된다.
- B = 0이면 출력 X는 0이 되고, 출력 Y는 입력 A를 따른다.

<details><summary>풀이</summary>

X는 B = 1일 때만 A를 내보내므로 **X = AB**, Y는 B = 0일 때만 A를 내보내므로 **Y = AB̅**이다. AND 게이트 2개와 B를 반전하는 NOT 게이트 1개로 만든다.


![X = AB, Y = AB̅ 회로](images/ex6-08-ans.svg)

</details>

**09.** 다음 각 회로에 대한 출력식을 구하고 각 출력이 High가 되는 입력의 조건을 구하라.

![회로 ①\~⑥](images/ex6-09-circuits.svg)

<details><summary>풀이</summary>

입력 쪽 게이트부터 출력을 차례로 적어 나간다([1. 논리회로 → 논리식](#1-논리회로--논리식-53)).

| 회로 | 출력식 | High 조건 |
|:-:|---|---|
| ① | F = A̅ + B | A = 0 또는 B = 1 |
| ② | F = AB + B = B | B = 1 |
| ③ | F = (A + B) + AB = A + B | A = 1 또는 B = 1 |
| ④ | F = (A + B)(B̅ + C) | (A = 1 또는 B = 1)이고 (B = 0 또는 C = 1) |
| ⑤ | F = A̅ + A̅B + AC = A̅ + C | A = 0 또는 C = 1 |
| ⑥ | $`\mathrm{F = \overline{\overline{A}B + \overline{A}CD + \overline{A}B\overline{D}} = \overline{\overline{A}(B + CD)} = A + \overline{B}(\overline{C} + \overline{D})}`$ | A = 1, 또는 B = 0이고 C와 D 중 하나 이상이 0 |

</details>

**10.** 다음 불 대수식을 논리회로로 그려라.

① F = BC̅ + AB + ACD \
② F = (A + B)(C + D)(A̅ + B + D) \
③ F = (AB + A̅B̅)(CD̅ + C̅D) \
④ F = A̅B̅ + AC + B̅C \
⑤ F = AB + C(A + B) \
⑥ $`\mathrm{F = W\overline{X}(V + \overline{Y}Z) + (\overline{W}Y + \overline{V})\overline{X + YZ}}`$

<details><summary>풀이</summary>

각 항을 게이트 하나로 만들고 마지막 게이트로 합친다([2. 논리식 → 논리회로](#2-논리식--논리회로-54)).

- ① AND 3개(BC̅, AB, ACD) → 3입력 OR (AND-OR 회로)
- ② OR 3개(A + B, C + D, A̅ + B + D) → 3입력 AND ([OR-AND 회로](#or-and-회로))
- ③ AND 4개와 OR 2개로 AB + A̅B̅, CD̅ + C̅D를 만들고 AND로 묶는다.
- ④ AND 3개(A̅B̅, AC, B̅C) → 3입력 OR
- ⑤ AND(AB)와, OR(A + B) 뒤의 AND(C)를 OR로 묶는다.
- ⑥ 안쪽부터 $`\mathrm{\overline{Y}Z, V + \overline{Y}Z, W\overline{X}(V + \overline{Y}Z), \overline{W}Y + \overline{V}, YZ, \overline{X + YZ}}`$를 차례로 만들고 마지막 OR로 묶는다([다단계 회로](#다단계-회로)).


![①\~⑤의 논리회로](images/ex6-10-ans.svg)


![⑥의 논리회로](images/ex6-10-ans6.svg)

</details>

**11.** 다음 논리회로 (a)에서 입력 A, B는 시간의 경과에 따라 (b)와 같이 입력된다. 출력 F의 타이밍도를 그려라.

![(a) NAND 5개 회로와 (b) 입력 파형](images/ex6-11-circuit-wave.svg)

<details><summary>풀이</summary>

$`\mathrm{NAND(A, B) = \overline{AB}, NAND(A, A) = \overline{A}, NAND(B, B) = \overline{B}}`$이고 NAND(A̅, B̅) = A + B이다([4-3 NAND 게이트](../week04-logic-gates/4-3-universal-gates.md#1-nand-게이트)). 따라서

$`\mathrm{F = \overline{\overline{AB} \cdot  (A + B)} = \overline{A \oplus  B} =}`$ **A ⊙ B**

이므로 A와 B가 **같은 구간에서 High**, 다른 구간에서 Low이다.


![출력 F의 타이밍도](images/ex6-11-wave-ans.svg)

</details>

**12.** 다음과 같은 NOR 회로의 출력 F를 구하라. 그리고 이를 NAND 회로로 변환하라.

![NOR 게이트 3개로 된 회로](images/ex6-12-nor.svg)

<details><summary>풀이</summary>

$`\mathrm{NOR(A, A) = \overline{A}, NOR(\overline{A}, A) = \overline{\overline{A} + A} = 0, NOR(0, 0) = 1}`$이므로 **F = 1**이다([4-3 NOR 게이트](../week04-logic-gates/4-3-universal-gates.md#2-nor-게이트)).

NAND로 바꾸면 $`\mathrm{F = A + \overline{A} = \overline{\overline{A} \cdot  A} = NAND(A, NAND(A, A))}`$이므로 NAND 게이트 2개로 만든다.


![NAND 게이트 2개로 바꾼 회로](images/ex6-12-nand-ans.svg)

</details>

## 기출문제

**56.** 그림과 같은 논리회로의 출력 F를 나타낸 논리식은?

![3입력 OR 뒤에 D와 AND](images/gi6-56.svg)

① (ABC)D \
② (ABC) + D \
③ (A + B + C)D \
④ A + B + C + D

<details><summary>정답과 풀이</summary>

**③** — OR 게이트가 A + B + C를 만들고, AND 게이트가 이것과 D를 곱한다.

</details>

**57.** 그림과 같은 논리 게이트의 출력은?

![AND 2개 뒤에 OR](images/gi6-57.svg)

① A + B + C + D \
② (A + B) + CD \
③ AB + (C + D) \
④ AB + CD

<details><summary>정답과 풀이</summary>

**④** — AND 게이트 2개가 AB와 CD를 만들고 OR가 이를 더하는 AND-OR 회로다.

</details>

**58.** 그림과 같은 논리회로의 출력 X는?

![AND(A, B)와 NOT C를 OR](images/gi6-58.svg)

① (A + B)C̅ \
② ABC \
③ $`\mathrm{\overline{AB} + C}`$ \
④ AB + C̅

<details><summary>정답과 풀이</summary>

**④** — AND 출력 AB와 NOT 출력 C̅를 OR로 더한다.

</details>

**59.** 그림과 같은 논리회로의 출력 X는?

![NOR와 AND를 OR](images/gi6-59.svg)

① $`\mathrm{X = (\overline{A + B}) \cdot  (\overline{A \cdot  B})}`$ \
② $`\mathrm{X = (A + B) \cdot  (\overline{A \cdot  B})}`$ \
③ $`\mathrm{X = (\overline{A + B}) + (A \cdot  B)}`$ \
④ X = (A + B) + (A · B)

<details><summary>정답과 풀이</summary>

**③** — 위 NOR가 $`\mathrm{\overline{A + B}}`$, 아래 AND가 AB를 만들고, 마지막이 OR이므로 두 값을 더한다.

</details>

**60.** 그림의 회로를 논리식으로 표시한 것 중 옳은 것은?

![NAND 2개 뒤에 OR](images/gi6-60.svg)

① $`\mathrm{Y = \overline{AB} + \overline{CD}}`$ \
② Y = (A + B)(C + D) \
③ Y = AB + CD \
④ $`\mathrm{Y = \overline{A + B} + \overline{C + D}}`$

<details><summary>정답과 풀이</summary>

**①** — NAND 출력 $`\mathrm{\overline{AB}, \overline{CD}}`$를 OR로 더한다.

</details>

**61.** 다음 논리회로의 출력 F는?

![NAND-NAND 회로](images/gi6-61.svg)

① $`\mathrm{\overline{AB + CD}}`$ \
② $`\mathrm{(\overline{A + B})(C + D)}`$ \
③ (A + B)(C + D) \
④ AB + CD

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{F = \overline{\overline{AB} \cdot  \overline{CD}} = AB + CD}`$이다. NAND-NAND 회로는 AND-OR 회로와 같다([4-3 NAND 게이트](../week04-logic-gates/4-3-universal-gates.md#1-nand-게이트)).

</details>

**62.** 그림과 같은 회로에서 출력 Y는?

![OR 뒤 NOT과 B를 AND](images/gi6-62.svg)

① Y = A · B + B \
② $`\mathrm{Y = \overline{A \cdot  B} + B}`$ \
③ $`\mathrm{Y = \overline{A + B} + B}`$ \
④ $`\mathrm{Y = (\overline{A + B}) \cdot  B}`$

<details><summary>정답과 풀이</summary>

**④** — OR 뒤의 NOT이 $`\mathrm{\overline{A + B}}`$를 만들고 이를 B와 AND한다. 정리하면 A̅B̅ · B = 0이다.

</details>

**63.** 다음과 같은 논리회로를 논리식으로 표시하면?

![NOT 3개, AND 3개, OR 1개](images/gi6-63.svg)

① X = A̅B̅C + A̅BC̅ + AB̅ \
② X = ABC + ABC̅ + A̅B \
③ X = A̅BC̅ + A̅BC̅ + AB̅ \
④ X = A̅B̅C + AB̅C + AB̅

<details><summary>정답과 풀이</summary>

**①** — 세 AND 게이트가 각각 A̅B̅C, A̅BC̅, AB̅를 만들고 OR가 이를 더한다.

</details>

**64.** 다음 회로의 출력 Y의 논리식은?

![NOT 2개, AND 2개, OR 1개](images/gi6-64.svg)

① Y = AB + A̅B̅ \
② Y = A̅B̅ + AB̅ \
③ Y = AB̅ + AB \
④ Y = AB̅ + A̅B

<details><summary>정답과 풀이</summary>

**④** — 위 AND는 A̅B, 아래 AND는 AB̅를 만든다. 합은 XOR이다([4-4 XOR 게이트](../week04-logic-gates/4-4-exclusive-gates.md#1-xor-게이트)).

</details>

**65.** 다음 논리회로의 출력식으로 옳은 것은?

![NAND 3개 뒤에 3입력 OR](images/gi6-65.svg)

① $`\mathrm{Y = \overline{AB} \cdot  \overline{CD} \cdot  \overline{EF}}`$ \
② $`\mathrm{Y = \overline{AB + CD + EF}}`$ \
③ Y = AB + CD + EF \
④ $`\mathrm{Y = \overline{AB \cdot  CD \cdot  EF}}`$

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{Y = \overline{AB} + \overline{CD} + \overline{EF}}`$이고, 드모르간의 정리로 묶으면 $`\mathrm{\overline{AB \cdot  CD \cdot  EF}}`$이다.

</details>

**66.** 그림과 같이 결선된 논리회로의 논리식은?

![NAND 출력을 A, B와 각각 AND한 뒤 OR](images/gi6-66.svg)

① Z = (A + B)AB \
② $`\mathrm{Z = (\overline{AB})(A + B)}`$ \
③ $`\mathrm{Z = (\overline{AB})(\overline{A} + \overline{B})}`$ \
④ $`\mathrm{Z = (A + B)(\overline{A + B})}`$

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{N = \overline{AB}}`$라 하면 $`\mathrm{Z = AN + NB = N(A + B) = \overline{AB}(A + B)}`$이다. 이는 XOR와 같다.

</details>

**67.** 다음과 같은 논리회로의 출력 Y는?

![OR와 NAND를 AND](images/gi6-67.svg)

① AB + A̅B \
② (A + B̅)A̅B̅ \
③ AB(A̅ + B̅) \
④ (A + B)(A̅ + B̅)

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{Y = (A + B) \cdot  \overline{AB} = (A + B)(\overline{A} + \overline{B})}`$이다.

</details>

**68.** 다음 논리회로를 간단히 하면?

![NOT 2개 뒤 NAND, 다시 NOT](images/gi6-68.svg)

![① AND ② NAND ③ NOR ④ OR 게이트](images/gi6-68-choices.svg)

<details><summary>정답과 풀이</summary>

**③** — NAND 뒤에 NOT을 붙이면 AND이므로 $`\mathrm{X = \overline{A} \cdot  \overline{B} = \overline{A + B}}`$, 곧 NOR 게이트다.

</details>

**69.** 다음 논리회로 중 기능이 다른 것은?

![네 회로](images/gi6-69-choices.svg)

<details><summary>정답과 풀이</summary>

**①** — 입력을 부정한 NAND는 $`\mathrm{\overline{\overline{A}\overline{B}} = A + B}`$로 OR이다. ②는 NOR, ③은 $`\mathrm{\overline{A} \cdot  \overline{B} = \overline{A + B}}`$, ④는 OR 뒤 NOT이므로 셋 다 NOR이다.

</details>

**70.** 다음과 같은 논리회로의 출력은?

![AND 뒤에 C와 NAND](images/gi6-70.svg)

① A + BC̅ \
② $`\mathrm{\overline{AB} + \overline{C}}`$ \
③ ABC \
④ A + B + C

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{F = \overline{AB \cdot  C}}`$이고, 드모르간의 정리로 $`\mathrm{\overline{AB} + \overline{C}}`$이다.

</details>

**71.** 다음 논리회로의 출력식은?

![NAND(A, A) 뒤에 A와 NAND](images/gi6-71.svg)

① Y = A \
② Y = A̅ \
③ Y = 1 \
④ Y = 0

<details><summary>정답과 풀이</summary>

**③** — NAND(A, A) = A̅이므로 $`\mathrm{Y = \overline{\overline{A} \cdot  A} = \overline{0} = 1}`$이다.

</details>

**72.** 다음 논리회로의 논리식은?

![입력 부정 NAND 2개 뒤에 AND](images/gi6-72.svg)

① A + B + C + D \
② $`\mathrm{\overline{AB \cdot  CD}}`$ \
③ AB + CD \
④ (A + B)(C + D)

<details><summary>정답과 풀이</summary>

**④** — 입력을 부정한 NAND는 $`\mathrm{\overline{\overline{A}\overline{B}} = A + B}`$이므로 X = (A + B)(C + D)이다.

</details>

**73.** 다음 논리회로의 출력(X)이 옳은 것은?

![입력 부정 NAND, NOR, 입력 부정 AND](images/gi6-73.svg)

① (AB + C)D̅ \
② A + B + C + D̅ \
③ (A + B + C)D̅ \
④ (AB + CD)

<details><summary>정답과 풀이</summary>

**③** — 첫 게이트가 A + B, NOR가 $`\mathrm{\overline{A + B + C}}`$를 만든다. 마지막 AND는 입력을 부정하므로 X = (A + B + C) · D̅이다.

</details>

**74.** 그림은 무슨 게이트를 나타낸 것인가?

![NOR 뒤에 입력을 묶은 NOR](images/gi6-74.svg)

① AND 게이트 \
② OR 게이트 \
③ NOR 게이트 \
④ NAND 게이트

<details><summary>정답과 풀이</summary>

**②** — 입력을 묶은 NOR는 NOT이므로 $`\mathrm{F = \overline{\overline{X + Y}} = X + Y, OR}`$ 게이트다([4-3 NOR 게이트](../week04-logic-gates/4-3-universal-gates.md#2-nor-게이트)).

</details>

**75.** 그림과 같이 NAND 게이트가 연결되어 있다. 이 회로와 등가인 게이트는?

![NAND 인버터 2개 뒤에 NAND](images/gi6-75.svg)

① OR 게이트 \
② AND 게이트 \
③ NOR 게이트 \
④ NAND 게이트

<details><summary>정답과 풀이</summary>

**①** — $`\mathrm{X = \overline{\overline{A} \cdot  \overline{B}} = A + B}`$이므로 OR 게이트다.

</details>

**76.** 다음 논리회로의 출력 Y와 같은 게이트는?

![NOR와 NAND 뒤에 NAND](images/gi6-76.svg)

① XNOR 게이트 \
② OR 게이트 \
③ XOR 게이트 \
④ NOR 게이트

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{Y = \overline{\overline{A + B} \cdot  \overline{AB}} = (A + B) + AB = A + B}`$이므로 OR 게이트다.

</details>

**77.** 2입력을 갖는 OR 게이트를 NAND 게이트로 구현하려면 최소한 몇 개의 NAND 게이트가 필요한가?

① 1개 \
② 2개 \
③ 3개 \
④ 4개

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{A + B = \overline{\overline{A} \cdot  \overline{B}}}`$이므로 A̅, B̅를 만드는 NAND 인버터 2개와 마지막 NAND 1개, 모두 3개가 필요하다.

</details>

**78.** 다음 논리회로의 출력 F는?

![NOT 2개 뒤에 NAND](images/gi6-78.svg)

① A · B \
② A + B \
③ $`\mathrm{\overline{A \cdot  B}}`$ \
④ $`\mathrm{\overline{A + B}}`$

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{F = \overline{\overline{A} \cdot  \overline{B}} = A + B}`$이다.

</details>

**79.** 그림은 어떤 논리 연산을 표시하는가?

![NOR 인버터 2개 뒤에 NOR](images/gi6-79.svg)

① NOR \
② OR \
③ NAND \
④ AND

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{X = \overline{\overline{A} + \overline{B}} = AB}`$이므로 AND 연산이다.

</details>

**80.** 그림의 논리 다이어그램이 나타내는 논리식은?

![NAND 인버터 2개 뒤에 입력 부정 OR](images/gi6-80.svg)

① Z = X + Y \
② Z = X · Y \
③ Z = X̅ + Y̅ \
④ $`\mathrm{Z = \overline{X + Y}}`$

<details><summary>정답과 풀이</summary>

**①** — NAND 인버터가 X̅, Y̅를 만들고, OR 입력의 버블이 다시 부정하므로 Z = X + Y이다.

</details>

**81.** 다음 논리회로의 출력 Y가 0이 될 입력의 조합은?

![NAND 인버터 2개 뒤에 NAND](images/gi6-81.svg)

① A = 0, B = 0 \
② A = 0, B = 1 \
③ A = 1, B = 0 \
④ A = 1, B = 1

<details><summary>정답과 풀이</summary>

**①** — $`\mathrm{Y = \overline{\overline{A} \cdot  \overline{B}} = A + B}`$이므로 A와 B가 모두 0일 때만 0이다.

</details>

**82.** 그림의 논리회로는 어떤 게이트 함수와 같은가?

![NOT 2개 뒤에 OR](images/gi6-82.svg)

① NOR \
② NAND \
③ XOR \
④ AND

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{Y = \overline{A} + \overline{B} = \overline{AB}}`$이므로 NAND다.

</details>

**83.** 다음 논리회로를 간소화하면?

![NOT 2개 뒤 OR, 다시 NOT](images/gi6-83.svg)

![① OR ② AND ③ NOR ④ NAND 게이트](images/gi6-83-choices.svg)

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{X = \overline{\overline{A} + \overline{B}} = AB}`$이므로 AND 게이트다.

</details>

**84.** 그림과 등가인 게이트는?

![A 입력에 버블이 붙은 OR](images/gi6-84.svg)

![① AND ② 입력 부정 NAND ③ B 입력 부정 NAND ④ A 입력 부정 NAND](images/gi6-84-choices.svg)

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{Y = \overline{A} + B = \overline{A \cdot  \overline{B}}}`$이므로 B 입력만 부정한 NAND와 같다.

</details>

**85.** 그림에서 회로의 등가가 성립되지 않는 것은?

![왼쪽 회로와 오른쪽 회로를 등호로 잇는 네 쌍](images/gi6-85-choices.svg)

<details><summary>정답과 풀이</summary>

**②** — 입력을 부정한 AND는 $`\mathrm{\overline{x} \cdot  \overline{y} = \overline{x + y}}`$로 NOR이지 OR가 아니다. ①은 $`\mathrm{\overline{\overline{x} + \overline{y}} = xy}`$, ③은 $`\mathrm{\overline{\overline{x} + y} = x\overline{y}}`$, ④는 $`\mathrm{\overline{xy + \overline{x}\overline{y}} = x \oplus  y}`$로 모두 성립한다.

</details>

**86.** 다음 논리회로의 출력 F는?

![OR 뒤에 B와 AND](images/gi6-86.svg)

① A \
② B \
③ A + B \
④ A · B

<details><summary>정답과 풀이</summary>

**②** — F = (A + B)B = B이다(흡수 법칙, [6-2 불 대수의 기본 법칙](6-2-boolean-laws.md#2-불-대수의-기본-법칙)).

</details>

**87.** 논리회로를 바르게 표시한 논리식은?

![NOR 2개 뒤에 NOR](images/gi6-87.svg)

① F = A · B \
② F = A̅ + B̅ \
③ F = A̅ · B̅ \
④ F = A + B

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{F = \overline{\overline{A + B} + \overline{A + B}} = \overline{\overline{A + B}} = A + B}`$이다.

</details>

**88.** 그림과 같은 회로의 논리식은?

![AND(A, B)와 AND(A̅, B̅)의 NOT을 OR](images/gi6-88.svg)

① AB \
② A + B \
③ A̅ + B̅ \
④ A̅ · B̅

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{F = AB + \overline{\overline{A}\overline{B}} = AB + A + B = A + B}`$이다.

</details>

**89.** 다음 회로에서 출력 X에 대한 불 대수식은?

![NOR 2개 뒤에 NAND](images/gi6-89.svg)

① X = A + B + C \
② X = B + AC \
③ X = A + BC \
④ X = A + B + C̅

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{X = \overline{\overline{A + B} \cdot  \overline{B + \overline{C}}} = (A + B) + (B + \overline{C}) = A + B + \overline{C}}`$이다.

</details>

**90.** 다음 논리회로 중 출력 Y가 논리적으로 같지 않은 것은?

![네 회로](images/gi6-90-choices.svg)

<details><summary>정답과 풀이</summary>

**②** — ①은 $`\mathrm{(A + B)\overline{AB}}`$, ③은 $`\mathrm{\overline{AB + \overline{A}\overline{B}}}`$, ④는 (A + B)(A̅ + B̅)로 모두 XOR이다. ②는 AB + A̅B̅로 XNOR이다.

</details>

**103.** X = AB + CD를 논리회로로 표현하면?

![네 회로](images/gi6-103-choices.svg)

<details><summary>정답과 풀이</summary>

**①** — AND-OR 회로는 NAND-NAND 회로와 같다. $`\mathrm{\overline{\overline{AB} \cdot  \overline{CD}} = AB + CD}`$이다.

</details>

**104.** $`\mathrm{F = \overline{ac} + a\overline{b}}`$의 회로로 잘못 설계된 것은?

![네 회로](images/gi6-104-choices.svg)

<details><summary>정답과 풀이</summary>

**③** — ①은 그대로 $`\mathrm{\overline{ac} + a\overline{b}}`$, ②는 $`\mathrm{\overline{ac} = \overline{a} + \overline{c}}`$를 쓴 것, ④는 $`\mathrm{\overline{ac \cdot  \overline{a\overline{b}}} = \overline{ac} + a\overline{b}}`$로 맞다. ③은 $`\mathrm{\overline{\overline{ac} + \overline{\overline{a} + b}} = ac \cdot  (\overline{a} + b)}`$로 원래 식과 다르다.

</details>

**105.** 다음의 논리식을 회로로 구성하기 위해 필요한 논리 게이트의 종류와 개수를 바르게 나타낸 것은?

$`\mathrm{Y = \overline{(A + B) \cdot  (A \oplus  B)} + \overline{A \cdot  B}}`$

① NOR 2개, XOR 1개, AND 2개 \
② OR 2개, AND 1개, XOR 1개, NAND 1개 \
③ OR 3개, AND 2개, NOT 2개 \
④ OR 2개, XOR 1개, NAND 2개

<details><summary>정답과 풀이</summary>

**④** — A + B에 OR 1개, A ⊕ B에 XOR 1개, $`\mathrm{\overline{(A + B) \cdot  (A \oplus  B)}}`$에 NAND 1개, $`\mathrm{\overline{A \cdot  B}}`$에 NAND 1개, 마지막 합에 OR 1개가 든다.

</details>

---

[🏠 6주차 학습 가이드](README.md) · [◀ 6-2. 불 대수 법칙](6-2-boolean-laws.md) · 다음: [6-4. 곱의 합 · 최소항과 합의 곱 · 최대항 ▶](6-4-sop-and-pos.md)
