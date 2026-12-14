# 4-4. XOR · XNOR 게이트 (4.7\~4.8)

[🏠 4주차 학습 가이드](README.md) · [◀ 4-3. NAND · NOR 게이트](4-3-universal-gates.md) · 다음: [5주차 게이트의 전기적 특성 ▶](../week05-gate-characteristics/README.md)

---

## 1. XOR 게이트

**XOR**(eXclusive OR) **게이트**는 **홀수 개의 1**이 입력되면 출력이 1이 되고, 그렇지 않으면 0이 된다. 2입력이면 "두 입력이 **다르면** 1, 같으면 0"이라고 생각하면 이해하기 쉽다.

- 불 대수식: **F = A ⊕ B = A̅B + AB̅ = A'B + AB'**
- IC 칩: **7486** (2입력 XOR 4개)

| A | B | F = A ⊕ B |
|:-:|:-:|:-:|
| 0 | 0 | 0 |
| 0 | 1 | 1 |
| 1 | 0 | 1 |
| 1 | 1 | 0 |

### AND-OR 게이트로 표현

F = A̅B + AB̅를 그대로 회로로 그리면 NOT 2개, AND 2개, OR 1개가 필요하다.

```mermaid
flowchart LR
    A["A"] --> NA["NOT"]
    B["B"] --> NB["NOT"]
    NA --> G1["AND: A̅B"]
    B --> G1
    A --> G2["AND: AB̅"]
    NB --> G2
    G1 --> O["OR"] --> F["F = A ⊕ B"]
    G2 --> O
```

### 3입력 XOR 게이트

| A | B | C | F = A ⊕ B ⊕ C |
|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 |
| 0 | 0 | 1 | 1 |
| 0 | 1 | 0 | 1 |
| 0 | 1 | 1 | 0 |
| 1 | 0 | 0 | 1 |
| 1 | 0 | 1 | 0 |
| 1 | 1 | 0 | 0 |
| 1 | 1 | 1 | 1 |

- 1의 개수가 홀수(1개 또는 3개)인 행에서만 F = 1이다. 그래서 XOR는 **홀수 검출기**이며, 패리티 발생기 · 검출기를 XOR로 만든다([3-2](../week03-digital-codes/3-2-error-detection-codes.md#패리티-발생기와-검출기), [12-4](../week12-mux-and-code-circuits/12-4-parity-generator-checker.md)).

> **예제 4-9.** 2입력 XOR 게이트의 입력 A에 구형파를 넣고, B에 0 또는 1을 넣으면?
>
> - (a) B = 0: AB = 00이면 F = 0, AB = 10이면 F = 1이므로 **A와 같은 파형**이 나온다.
> - (b) B = 1: AB = 01이면 F = 1, AB = 11이면 F = 0이므로 **A를 반전한 파형**이 나온다.
>
> 즉 XOR의 한 입력은 다른 입력을 그대로 보낼지(0) 반전할지(1) 정하는 **제어 입력**이 된다. 이 성질은 [10-2 병렬 가감산기](../week10-arithmetic-circuits/10-2-parallel-and-bcd-adders.md)에서 B를 보수로 바꿀 때 쓰인다.

> **예제 4-10.** 2입력 XOR 게이트 2개로 3입력 XOR 게이트를 구성하라.
>
> G₁에 A, B를 넣고, G₁의 출력 ①과 C를 G₂에 넣는다.
>
> | A | B | C | ① = A ⊕ B | F = ① ⊕ C |
> |:-:|:-:|:-:|:-:|:-:|
> | 0 | 0 | 0 | 0 | 0 |
> | 0 | 0 | 1 | 0 | 1 |
> | 0 | 1 | 0 | 1 | 1 |
> | 0 | 1 | 1 | 1 | 0 |
> | 1 | 0 | 0 | 1 | 1 |
> | 1 | 0 | 1 | 1 | 0 |
> | 1 | 1 | 0 | 0 | 0 |
> | 1 | 1 | 1 | 0 | 1 |
>
> F 열이 3입력 XOR의 진리표와 같다. 3입력 AND와 OR도 2입력 게이트를 이렇게 이어서 만든다.

---

## 2. XNOR 게이트

**XNOR**(eXclusive NOR) **게이트**는 **짝수 개의 1**이 입력되면 출력이 1이 되고, 그렇지 않으면 0이 된다. XOR 게이트에 NOT 게이트를 연결한 것이므로 출력이 XOR와 반대이다. 2입력이면 "두 입력이 **같으면** 1, 다르면 0"이다. 그래서 **일치 회로**(동치 게이트)라고도 한다.

- 불 대수식: **![F = A̅B̅ + AB = A'B' + AB = ‾(A ⊕ B) = A ⊙ B](images/eq/23123a6920.svg)**
- IC 칩: **74266** (2입력 XNOR 4개)

| A | B | ![F = ‾(A ⊕ B)](images/eq/3c859b9ca1.svg) |
|:-:|:-:|:-:|
| 0 | 0 | 1 |
| 0 | 1 | 0 |
| 1 | 0 | 0 |
| 1 | 1 | 1 |

### 표현 방법

- **XOR-NOT 표현**: XOR 게이트 뒤에 NOT 게이트를 붙인다.
- **AND-OR 표현**: AB를 만드는 AND, A̅B̅를 만드는 AND(입력 앞에 NOT 2개)를 OR로 묶는다.

### 3입력 XNOR 게이트

| A | B | C | ![F = ‾(A ⊕ B ⊕ C)](images/eq/221c49e2c6.svg) |
|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 1 |
| 0 | 0 | 1 | 0 |
| 0 | 1 | 0 | 0 |
| 0 | 1 | 1 | 1 |
| 1 | 0 | 0 | 0 |
| 1 | 0 | 1 | 1 |
| 1 | 1 | 0 | 1 |
| 1 | 1 | 1 | 0 |

> **예제 4-11.** 2입력 게이트로 3입력 XNOR 게이트를 구성하라.
>
> | A | B | C | (a) ① = A ⊕ B | (a) F = ![‾(① ⊕ C)](images/eq/cd66821498.svg) | (b) ② ![= ‾(A ⊕ B)](images/eq/a971fac790.svg) | (b) F = ![‾(② ⊕ C)](images/eq/7993b54dd2.svg) |
> |:-:|:-:|:-:|:-:|:-:|:-:|:-:|
> | 0 | 0 | 0 | 0 | **1** | 1 | 0 |
> | 0 | 0 | 1 | 0 | **0** | 1 | 1 |
> | 0 | 1 | 0 | 1 | **0** | 0 | 1 |
> | 0 | 1 | 1 | 1 | **1** | 0 | 0 |
> | 1 | 0 | 0 | 1 | **0** | 0 | 1 |
> | 1 | 0 | 1 | 1 | **1** | 0 | 0 |
> | 1 | 1 | 0 | 0 | **1** | 1 | 0 |
> | 1 | 1 | 1 | 0 | **0** | 1 | 1 |
>
> - (a) G₁을 **XOR**, G₂를 **XNOR**로 연결하면 3입력 XNOR로 동작한다.
> - (b) G₁, G₂를 모두 XNOR로 연결하면 XNOR를 두 번 거쳐 반전이 상쇄되므로 **XOR**로 동작한다.
> - 2입력 게이트 2개로 3입력 NAND · NOR를 만들 때도 같은 방법을 쓴다(첫 게이트는 AND · OR, 둘째 게이트만 NAND · NOR, [4-3](4-3-universal-gates.md#3-다입력-게이트를-2입력-게이트로-만들기)).

---

## 3. 논리 연산 (2진 연산)

게이트의 동작은 여러 비트에 한꺼번에 적용하는 비트 연산으로도 쓴다.

| 연산 | 용도 | 예 |
|---|---|---|
| **AND 연산** | 불필요한 비트나 문자를 **제거**한다. 이때 삭제되는 비트를 **마스크**(mask)라 한다. | 11101010 AND 00001111 = 00001010 (상위 4비트 삭제) |
| **OR 연산** | 필요한 비트나 문자를 **삽입**한다. | 00001110 OR 10110000 = 10111110 (상위 4비트 값 삽입) |
| **XOR 연산** | 두 입력을 **비교**하거나, 특정 비트의 값을 선택적으로 **반전**한다. | 11101010 XOR 11110000 = 00011010 (상위 4비트 반전) |

- 자바프로그래밍 [2-6 비트 논리 연산자](../../../programming-and-algorithms/java-programming/week02-basics/1-lecture/2-6-bitwise-relational-operators.md#1-비트-논리-연산자)의 `&`, `|`, `^`가 바로 이 AND, OR, XOR 연산이다.

---

## 4. 게이트 한눈에 보기

| 게이트 | 논리식 | 출력이 1인 조건 | 2입력 출력 (00, 01, 10, 11) | IC |
|---|---|---|---|---|
| NOT | A̅ | 입력이 0 | 1, 0 (1입력) | 7404 |
| 버퍼 | A | 입력이 1 | 0, 1 (1입력) | 7407 |
| AND | AB | 모두 1 | 0, 0, 0, 1 | 7408, 7411 |
| OR | A + B | 하나 이상 1 | 0, 1, 1, 1 | 7432 |
| NAND | ![‾(AB)](images/eq/051212af74.svg) | 하나 이상 0 | 1, 1, 1, 0 | 7400, 7410 |
| NOR | ![‾(A + B)](images/eq/e5d695a996.svg) | 모두 0 | 1, 0, 0, 0 | 7402, 7427 |
| XOR | A ⊕ B | 1이 홀수 개 | 0, 1, 1, 0 | 7486 |
| XNOR | ![‾(A ⊕ B)](images/eq/9fc9610edf.svg) | 1이 짝수 개 | 1, 0, 0, 1 | 74266 |

---

## 연습문제

**16.** 다음 물음에 답하라.

① 어떤 의사결정 회의에서 두 위원(A, B)이 찬성할 때는 스위치를 누르고, 반대할 때는 누르지 않는다고 하자. 두 위원의 의견이 같은 경우에만 램프가 켜지는 장치를 구성하기 위해서는 어떤 논리 게이트를 사용하면 되는가? 단, 스위치를 누르면 논리 1, 누르지 않으면 논리 0이다. 또한 램프는 논리 1이면 on된다. \
② 두 위원의 의견이 같더라도 위원장인 C가 확인 스위치를 눌러야 램프가 켜지도록 장치를 보완한다면 전체 회로를 어떻게 구성해야 되는가? 단, 확인 스위치도 누르면 논리 1, 누르지 않으면 논리 0이다.

<details><summary>풀이</summary>

- ① 두 입력이 같을 때만 1을 내는 **XNOR 게이트**를 쓴다([2. XNOR 게이트](#2-xnor-게이트)). F = A ⊙ B
- ② XNOR 출력과 C를 **AND** 게이트에 넣는다. F = (A ⊙ B) · C

![XNOR 출력과 C를 AND하는 회로](images/ex4-16-vote-ans.svg)

</details>

**17.** 다음 3입력 XOR 게이트의 입력 파형을 보고 출력 파형 F를 구하라.

![3입력 XOR 게이트의 입력 파형](images/ex4-17-xor3-wave.svg)

<details><summary>풀이</summary>

A, B, C 중 High인 입력이 **홀수 개(1개 또는 3개)** 인 칸에서 F = 1이다([3입력 XOR 게이트](#3입력-xor-게이트)).

![3입력 XOR 게이트의 출력 파형](images/ex4-17-xor3-wave-ans.svg)

</details>

**18.** 2입력 XOR 게이트 2개를 사용해 2입력 XNOR 게이트를 기능을 수행하는 회로를 구현하라.

<details><summary>풀이</summary>

첫 XOR에 A, B를 넣고, 그 출력과 **High(1)** 를 둘째 XOR에 넣는다. XOR의 한 입력이 1이면 다른 입력이 반전되어 나오므로([1. XOR 게이트](#1-xor-게이트)) 출력은 XNOR이 된다.

$$F = (A \oplus B) \oplus 1 = \overline{A \oplus B}$$

![XOR 2개로 만든 XNOR](images/ex4-18-xnor-ans.svg)

</details>

## 기출문제

**44.** 2입력 XOR에 대한 설명으로 옳은 것은?

① 입력이 같을 때 출력 = 0, 다를 때 출력 = 0이 발생 \
② 입력이 같을 때 출력 = 0, 다를 때 출력 = 1이 발생 \
③ 입력이 같을 때 출력 = 1, 다를 때 출력 = 0이 발생 \
④ 입력이 같을 때 출력 = 1, 다를 때 출력 = 1이 발생

<details><summary>정답과 풀이</summary>

**②** — ③은 XNOR에 대한 설명이다.

</details>

**45.** 다음 진리표와 같은 연산을 하는 게이트는?

| A | B | F |
|:-:|:-:|:-:|
| 0 | 0 | 0 |
| 0 | 1 | 1 |
| 1 | 0 | 1 |
| 1 | 1 | 0 |

① OR \
② AND \
③ XOR \
④ NAND

<details><summary>정답과 풀이</summary>

**③** — 두 입력이 다를 때만 1이다.

</details>

**46.** 다음과 같은 게이트의 출력을 나타낸 것은?

![2입력 XOR 게이트](images/gi4-46-xor.svg)

① A + B \
② AB̅ + A̅B \
③ ![‾(AB)](images/eq/051212af74.svg) \
④ AB

<details><summary>정답과 풀이</summary>

**②** — XOR = AB̅ + A̅B ([AND-OR 게이트로 표현](#and-or-게이트로-표현))

</details>

**47.** 2개의 입력 파형 A, B에 대하여 출력 파형 Y가 그림과 같을 때 어떤 게이트를 통과한 것인가?

![입력 A, B와 출력 Y의 파형](images/gi4-47-wave.svg)

① OR \
② NOR \
③ NAND \
④ XOR

<details><summary>정답과 풀이</summary>

**④** — A와 B가 서로 다른 칸에서만 Y = 1이다.

</details>

**48.** 다음 진리표에 해당하는 논리식(F)으로 맞는 것은?

| A | B | F |
|:-:|:-:|:-:|
| 0 | 0 | 0 |
| 0 | 1 | 1 |
| 1 | 0 | 1 |
| 1 | 1 | 0 |

① F = A̅B + AB̅ \
② F = AB + A̅B̅ \
③ F = AA̅ + BB̅ \
④ F = A̅B + AB

<details><summary>정답과 풀이</summary>

**①** — F = 1인 행이 01(A̅B)과 10(AB̅)이다.

</details>

**49.** 다음 회로에서 출력 Y는 어떤 논리식과 같은가?

![NOT 게이트 2개, AND 게이트 2개, OR 게이트 1개로 만든 회로](images/gi4-49-xor-aoi.svg)

① Y = AB + A̅B̅ \
② Y = A̅B̅ + AB̅ \
③ Y = AB̅ + AB \
④ Y = AB̅ + A̅B

<details><summary>정답과 풀이</summary>

**④** — 위 AND에는 A와 B̅가, 아래 AND에는 A̅와 B가 들어가므로 Y = AB̅ + A̅B이다(XOR).

</details>

**50.** 다음 그림의 연산 결과는?

![1100과 1010을 ALU에서 XOR 연산하는 그림](images/gi4-50-alu-xor.svg)

① 0111 \
② 0110 \
③ 1001 \
④ 1010

<details><summary>정답과 풀이</summary>

**②** — 1100 XOR 1010 = 0110

</details>

**51.** 컴퓨터의 연산 장치에서 2개의 자료 11011101와 01101101을 XOR 연산하였을 때의 결과는?

① 01001111 \
② 10110000 \
③ 11111101 \
④ 01001101

<details><summary>정답과 풀이</summary>

**②** — 11011101 XOR 01101101 = 10110000

</details>

**52.** 레지스터 A에 11011001이 들어 있다. 레지스터 A의 내용이 01101101로 바뀌었다면 레지스터 B의 내용이 10110100이면 A, B에 수행된 논리 마이크로 동작은?

① A ← AB \
② A ← A + B \
③ A ← A ⊕ B \
④ A ← ![‾(A + B)](images/eq/e5d695a996.svg)

<details><summary>정답과 풀이</summary>

**③** — 11011001 XOR 10110100 = 01101101이다.

</details>

**53.** 그림의 XOR 게이트를 이용해 출력값이 Y = B인 버퍼로 활용하기 위한 입력의 결선 방법으로 가장 옳은 것은?

![입력이 A, B인 XOR 게이트](images/gi4-53-xor.svg)

① 입력 A는 open 시킨다. \
② 입력 A를 +5V로 고정한다. \
③ 입력 A를 0V로 고정한다. \
④ 입력 A를 출력 Y와 연결한다.

<details><summary>정답과 풀이</summary>

**③** — 0 ⊕ B = B이다. A를 +5V(1)로 고정하면 1 ⊕ B = B̅가 되어 인버터가 된다.

</details>

**54.** XOR 게이트의 입력 A, B, C에 대한 출력(F) 진리값 중 틀린 것은? 단, F = A ⊕ B ⊕ C이다.

① 0 = 0 ⊕ 0 ⊕ 0 \
② 1 = 0 ⊕ 0 ⊕ 1 \
③ 1 = 0 ⊕ 1 ⊕ 1 \
④ 1 = 1 ⊕ 1 ⊕ 1

<details><summary>정답과 풀이</summary>

**③** — 1의 개수가 짝수(2개)이므로 0 ⊕ 1 ⊕ 1 = 0이다.

</details>

**55.** 어느 게이트의 진리표 일부가 다음과 같을 때 이 진리표에 부합될 수 있는 게이트는?

| X | Y | F |
|:-:|:-:|:-:|
| 1 | 0 | 1 |
| 1 | 1 | 0 |

① AND와 OR \
② XOR와 NAND \
③ XOR와 NOR \
④ OR와 NOR

<details><summary>정답과 풀이</summary>

**②** — XOR와 NAND는 둘 다 10 → 1, 11 → 0이다. NOR는 10에서 0이다.

</details>

**56.** 다음 중 특정 비트를 반전시킬 때 사용하는 연산은?

① AND \
② OR \
③ XOR \
④ MOVE

<details><summary>정답과 풀이</summary>

**③** — 반전할 자리에 1을 둔 값과 XOR한다.

</details>

**57.** 다음 중 2진수 1011을 0100으로 각 비트의 값을 반전시키거나 보수를 구할 때 사용하는 연산은?

① AND 연산 \
② OR 연산 \
③ NOT 연산 \
④ XOR 연산

<details><summary>정답과 풀이</summary>

**④** — 1011 XOR 1111 = 0100이다.

</details>

**58.** 두 입력이 같을 때에만 1을 출력하는 게이트는?

① AND \
② OR \
③ XOR \
④ XNOR

<details><summary>정답과 풀이</summary>

**④**

</details>

**59.** 두 비트의 값이 같은지를 판단하기 위해 사용할 수 있는 가장 적절한 게이트는?

① AND \
② OR \
③ NOR \
④ XNOR

<details><summary>정답과 풀이</summary>

**④** — XNOR는 두 비트가 같으면 1, 다르면 0을 낸다.

</details>

**60.** 두 입력이 0과 1일 때, 1의 출력이 나오지 않는 것은?

① NAND 게이트 \
② OR 게이트 \
③ XNOR 게이트 \
④ XOR 게이트

<details><summary>정답과 풀이</summary>

**③** — XNOR는 두 입력이 다르면 0이다.

</details>

**61.** 다음 진리표와 같은 연산을 하는 게이트는?

| A | B | F |
|:-:|:-:|:-:|
| 0 | 0 | 1 |
| 0 | 1 | 0 |
| 1 | 0 | 0 |
| 1 | 1 | 1 |

① AND 게이트 \
② NAND 게이트 \
③ XOR 게이트 \
④ XNOR 게이트

<details><summary>정답과 풀이</summary>

**④**

</details>

**62.** 다음 입력 A, B가 인가될 때 출력 F가 나타나는 게이트는?

![입력 A, B와 출력 F의 파형](images/gi4-62-wave.svg)

① AND \
② XOR \
③ XNOR \
④ OR

<details><summary>정답과 풀이</summary>

**③** — A와 B가 같은 칸에서만 F = 1이다.

</details>

**63.** 다음 회로의 연산 결과는?

![A, B를 XOR한 출력과 C를 XNOR하는 회로](images/gi4-63-xor-xnor.svg)

① (A ⊕ B) ⊕ C \
② ![A ⊕ ‾(B ⊕ C)](images/eq/dcaebbf282.svg) \
③ ![‾(A ⊕ B) ⊕ C](images/eq/51498f5c41.svg) \
④ ![‾(A ⊕ B ⊕ C)](images/eq/d50e183ff1.svg)

<details><summary>정답과 풀이</summary>

**④** — XNOR는 XOR의 반전이므로 ![F = ‾((A ⊕ B) ⊕ C)](images/eq/44b86cd4a5.svg)이다.

</details>

**64.** 다음과 같은 논리회로에 대한 설명으로 틀린 것은?

![XOR 게이트 3개로 만든 4입력 회로](images/gi4-64-xor4.svg)

① 입력 A, B, C, D가 모두 0이면, Y = 1이다. \
② 입력 A, B, C, D가 모두 1이면, Y = 0이다. \
③ 입력 A, B, C, D에서 1의 상태의 개수가 홀수이면, Y = 1이다. \
④ 입력 A, B, C, D에서 1의 상태의 개수가 짝수이면, Y = 0이다.

<details><summary>정답과 풀이</summary>

**①** — Y = A ⊕ B ⊕ C ⊕ D이므로 1의 개수가 홀수일 때만 1이다. 모두 0이면 1이 0개(짝수)이므로 Y = 0이다.

</details>

**65.** 배타적 OR 논리가 1 ⊕ A인 결과는?

① 0 \
② 1 \
③ A \
④ A̅

<details><summary>정답과 풀이</summary>

**④** — XOR의 한 입력이 1이면 다른 입력이 반전된다.

</details>

**66.** A = 0, B = 1, C = 1, D = 1일 때 논리값이 1이 되는 것은?

① A̅BCD \
② AB̅CD \
③ ABC̅D \
④ ABCD̅

<details><summary>정답과 풀이</summary>

**①** — A̅ = 1, B = 1, C = 1, D = 1이므로 A̅BCD = 1이다.

</details>

**67.** A = 1, B = 0, C = 1, D = 0일 때, 논리값이 1이 되는 것은?

① AB̅ + CD̅ \
② A̅B + C̅D \
③ A̅B̅ + C̅D̅ \
④ AB + CD

<details><summary>정답과 풀이</summary>

**①** — AB̅ = 1 · 1 = 1, CD̅ = 1 · 1 = 1이므로 1 + 1 = 1이다.

</details>

**68.** 다음 게이트의 출력은? (단, A = B = S = 1)

![S 입력에 버블이 있는 3입력 AND 게이트](images/gi4-68-and-bubble.svg)

① 0 \
② 1 \
③ AB \
④ S

<details><summary>정답과 풀이</summary>

**①** — Y = A · B · S̅이고, S = 1이면 S̅ = 0이므로 Y = 0이다.

</details>

**69.** 다음 논리회로의 출력 결과는?

![0111과, 0101을 NOT한 값을 AND하는 그림](images/gi4-69-and-not.svg)

① 0000₍₂₎ \
② 0101₍₂₎ \
③ 1111₍₂₎ \
④ 0010₍₂₎

<details><summary>정답과 풀이</summary>

**④** — NOT 0101 = 1010이고, 0111 AND 1010 = 0010이다.

</details>

**70.** 단자 A에 0000, 단자 B에 0101이 입력된다고 할 때, 그 출력 F는?

![A, B를 AND한 출력과 B를 OR하는 회로](images/gi4-70-absorb.svg)

① 1111 \
② 0110 \
③ 1001 \
④ 0101

<details><summary>정답과 풀이</summary>

**④** — F = AB + B = B(A + 1) = B이므로 F = 0101이다.

</details>

**71.** A값이 0011이고, B값이 1000일 때 출력 Y는?

![A, B를 OR한 출력과 B를 NOT한 값을 XOR하는 회로](images/gi4-71-or-xor.svg)

① 1100 \
② 0011 \
③ 1011 \
④ 1101

<details><summary>정답과 풀이</summary>

**①** — Y = (A + B) ⊕ B̅ = 1011 ⊕ 0111 = 1100

</details>

**72.** 출력 F가 0이 되기 위한 조건은?

![A, B를 각각 넣은 NAND 게이트 2개의 출력을 OR하는 회로](images/gi4-72-nand-or.svg)

① A = 0, B = 0 \
② A = 0, B = 1 \
③ A = 1, B = 0 \
④ A = 1, B = 1

<details><summary>정답과 풀이</summary>

**④** — 두 NAND의 출력이 모두 ![‾(AB)](images/eq/051212af74.svg)이므로 ![F = ‾(AB)](images/eq/322370a8d9.svg)이다. F = 0이려면 A = B = 1이어야 한다.

</details>

**73.** A의 입력은 1000, B의 입력은 1011일 때의 출력은?

![A, B의 OR 출력과 NOR 출력을 AND하는 회로](images/gi4-73-or-nor-and.svg)

① 0011 \
② 1000 \
③ 1011 \
④ 0000

<details><summary>정답과 풀이</summary>

**④** — OR 출력과 NOR 출력은 서로 보수이므로 AND하면 입력과 관계없이 항상 0000이다.

</details>

**74.** 다음 논리회로에 대한 진리값 중 틀린 것은?

![A와 B̅를 NAND한 출력과 C를 XOR하는 회로](images/gi4-74-nand-xor.svg)

① B = 0, C = 0, Y = A̅ \
② B = 0, C = 1, Y = A \
③ B = 1, C = 0, Y = 0 \
④ B = 1, C = 1, Y = 0

<details><summary>정답과 풀이</summary>

**③** — ![Y = ‾(AB̅) ⊕ C](images/eq/19ea68a098.svg)이다. B = 1이면 AB̅ = 0이므로 NAND 출력이 1이고, C = 0이면 Y = 1 ⊕ 0 = 1이다.

</details>

**75.** A = 1010, B = 1100이 입력되어 있을 때 출력 Y는?

![A, B의 OR 출력과, AND 출력을 반전한 값을 AND하는 회로](images/gi4-75-xor-aoi.svg)

① 1100 \
② 0011 \
③ 1001 \
④ 0110

<details><summary>정답과 풀이</summary>

**④** — ![Y = (A + B) · ‾(AB) = A ⊕ B](images/eq/f7536d3e36.svg)이므로 1010 ⊕ 1100 = 0110이다.

</details>

**76.** 다음과 같은 회로에 A의 값을 0011, B의 값을 1100과 같은 순서로 입력할 때 출력(F)으로 옳은 것은?

![A, B의 AND 출력과 A̅, B̅의 OR 출력을 AND하는 회로](images/gi4-76-and-or-and.svg)

① 1101 \
② 1100 \
③ 0000 \
④ 1001

<details><summary>정답과 풀이</summary>

**③** — ![F = AB · (A̅ + B̅) = AB · ‾(AB) = 0](images/eq/924cd89ef2.svg)이므로 입력과 관계없이 0000이다.

</details>

**77.** 입력 A = 1, B = 0일 때 출력 X와 Y의 값은?

![NAND 게이트 2개와 NOR 게이트 2개로 만든 회로](images/gi4-77-nand-nor.svg)

① X = 1, Y = 1 \
② X = 1, Y = 0 \
③ X = 0, Y = 0 \
④ X = 0, Y = 1

<details><summary>정답과 풀이</summary>

**②** — 두 번째 NAND는 입력을 묶어 인버터로 쓰므로 Y = AB = 0이다. 아래 NOR 출력은 ![‾(A + B) = 0](images/eq/332e79c0f2.svg)이고, ![X = ‾(Y + 0) = ‾(0 + 0) = 1](images/eq/5d166d6a59.svg)이다.

</details>

**78.** 다음 회로에서 A = 1, B = 0, C = 1, D = 1일 때 출력 Y, Z의 논리 상태로 옳은 것은?

![NAND 출력과 NOR 출력을 XOR해 Y를, NOR 출력과 접지를 XOR해 Z를 얻는 회로](images/gi4-78-nand-nor-xor.svg)

① Y = 0, Z = 1 \
② Y = 1, Z = 1 \
③ Y = 1, Z = 0 \
④ Y = 0, Z = 0

<details><summary>정답과 풀이</summary>

**③** — NAND(1, 0) = 1, NOR(1, 1) = 0이다. Y = 1 ⊕ 0 = 1, Z = 0 ⊕ 0 = 0이다.

</details>

**79.** 다음 논리회로에서 A의 데이터는 0101, B의 데이터는 1001이 입력될 때 출력 X값은?

![A, B의 XOR 출력과, B̅와 A의 NOR 출력을 NAND하는 회로](images/gi4-79-xor-nor-nand.svg)

① 0111 \
② 1110 \
③ 1100 \
④ 1001

<details><summary>정답과 풀이</summary>

**①** — A ⊕ B = 1100이고, B̅ = 0110이므로 ![‾(B̅ + A) = ‾(0111) = 1000](images/eq/192728926f.svg)이다. ![X = ‾(1100 · 1000) = ‾(1000) = 0111](images/eq/e971249f8b.svg)

</details>

**80.** A값은 1010, B값은 0011이 입력될 때 출력 X값은?

![A, B의 OR 출력과 A, B̅의 OR 출력을 AND하는 회로](images/gi4-80-or-or-and.svg)

① 1100 \
② 0011 \
③ 1010 \
④ 0101

<details><summary>정답과 풀이</summary>

**③** — X = (A + B)(A + B̅) = A + BB̅ = A이므로 X = 1010이다.

</details>

**81.** 3개의 입력 단자에 각각 1의 입력이 들어오면 출력 A와 B의 값은?

![NOT, OR, NAND, AND 게이트로 만든 3입력 회로](images/gi4-81-not-or-nand.svg)

① A = 1, B = 0 \
② A = 1, B = 1 \
③ A = 0, B = 0 \
④ A = 0, B = 1

<details><summary>정답과 풀이</summary>

**④** — 첫 입력을 반전한 0과 둘째 입력 1을 OR하면 1이고, 이를 셋째 입력 1과 NAND하면 A = 0이다. B는 둘째와 셋째 입력의 AND이므로 1이다.

</details>

**82.** A = 1, B = 0일 때 출력 X, Y의 값으로 옳은 것은?

![OR, NOT, AND, NAND 게이트로 만든 2입력 회로](images/gi4-82-or-and-nand.svg)

① X = 1, Y = 1 \
② X = 1, Y = 0 \
③ X = 0, Y = 1 \
④ X = 0, Y = 0

<details><summary>정답과 풀이</summary>

**④** — A + B = 1, B̅ = 1, AB̅ = 1이므로 ![X = ‾(1 · 1) = 0](images/eq/5a4b3056f1.svg)이다. ![Y = ‾(B̅ · A) = ‾(1 · 1) = 0](images/eq/b75e1b02a5.svg)이다.

</details>

**83.** 입력이 A = 1, B = 1, C = 1로 될 경우 출력 X와 Y의 값은?

![XOR 2개, AND 2개, OR 1개로 만든 3입력 회로](images/gi4-83-full-adder.svg)

① X = 0, Y = 0 \
② X = 0, Y = 1 \
③ X = 1, Y = 0 \
④ X = 1, Y = 1

<details><summary>정답과 풀이</summary>

**④** — X = A ⊕ B ⊕ C = 1 ⊕ 1 ⊕ 1 = 1이다. Y = AB + (A ⊕ B)C = 1 + 0 = 1이다. 이 회로는 뒤에서 배우는 전가산기이다.

</details>

**84.** 각 입력에 대한 출력(Y₁ Y₂ Y₃ Y₄)은?

![입력 1, 0, 1, 0, 1의 이웃한 두 비트를 XOR하는 회로](images/gi4-84-xor-chain.svg)

① 1000 \
② 1111 \
③ 1100 \
④ 1101

<details><summary>정답과 풀이</summary>

**②** — 이웃한 두 비트가 1과 0, 0과 1, 1과 0, 0과 1로 모두 다르므로 출력이 모두 1이다.

</details>

**85.** A = 1, B = 1, C = 0, D = 1일 때 논리 연산 ![‾((AB ⊕ C) + C̅D) + ‾(A ⊕ CD)](images/eq/4edc7b3b34.svg)의 결과값과 (AB̅C + BC̅) ⊕ (A̅ + C̅)(B̅AD̅)의 결과값을 순서대로 옳게 나열한 것은?

① 0, 0 \
② 0, 1 \
③ 1, 0 \
④ 1, 1

<details><summary>정답과 풀이</summary>

**②**

- 첫째 식: AB ⊕ C = 1 ⊕ 0 = 1, C̅D = 1 · 1 = 1이므로 ![‾(1 + 1) = 0](images/eq/2fdd4b3b02.svg)이다. A ⊕ CD = 1 ⊕ 0 = 1이므로 ![‾(1) = 0](images/eq/719e1ca476.svg)이다. 결과는 0 + 0 = **0**이다.
- 둘째 식: AB̅C = 0, BC̅ = 1이므로 AB̅C + BC̅ = 1이다. A̅ + C̅ = 0 + 1 = 1이고, B̅AD̅ = 0 · 1 · 0 = 0이므로 곱은 0이다. 결과는 1 ⊕ 0 = **1**이다.

</details>

**95.** 진리표를 구하는 절차의 순서가 옳은 것은?

| | |
|---|---|
| ㉠ | 입력 변수들만의 함수인 게이트들의 출력에 대하여 진리표를 구한다. |
| ㉡ | 선택된 게이트들의 출력에 임의의 기호들을 붙인다. |
| ㉢ | 게이트들의 출력에 대해서 최종 출력이 결정될 때까지 진리표를 완성한다. |
| ㉣ | 입력 변수의 개수를 결정한다. n개 입력에 대해 2ⁿ개의 가능한 1과 0들의 입력 조합들을 목록으로 작성한다. |

① ㉠ → ㉢ → ㉣ → ㉡ \
② ㉡ → ㉣ → ㉠ → ㉢ \
③ ㉣ → ㉠ → ㉢ → ㉡ \
④ ㉣ → ㉡ → ㉠ → ㉢

<details><summary>정답과 풀이</summary>

**④** — 입력 조합을 먼저 적고(㉣), 중간 게이트 출력에 이름을 붙인 다음(㉡), 입력만으로 정해지는 게이트부터(㉠) 최종 출력까지(㉢) 차례로 채운다.

</details>

---

[🏠 4주차 학습 가이드](README.md) · [◀ 4-3. NAND · NOR 게이트](4-3-universal-gates.md) · 다음: [5주차 게이트의 전기적 특성 ▶](../week05-gate-characteristics/README.md)
