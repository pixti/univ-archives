# 6-2. 불 대수 법칙 (5.2)

[🏠 6주차 학습 가이드](README.md) · [◀ 6-1. 기본 논리식의 표현](6-1-boolean-expressions.md) · 다음: [6-3. 논리회로와 논리식의 변환 ▶](6-3-circuit-expression-conversion.md)

---

불 대수의 모든 항은 0 또는 1의 값을 가진다.

## 1. 불 대수 공리

**공리**(axiom)는 논리 체계를 구성하기 위해 가장 기본이 되는 몇 가지 명제로, 증명 없이 받아들이기로 하고 사용하는 것이다. 기본 연산 AND와 OR의 불 대수 공리는 다음과 같다.

| 번호 | 공리 |
|---|---|
| P1 | A = 0 or A = 1 |
| P2 | 0 · 0 = 0 |
| P3 | 1 · 1 = 1 |
| P4 | 0 + 0 = 0 |
| P5 | 1 + 1 = 1 |
| P6 | 1 · 0 = 0 · 1 = 0 |
| P7 | 1 + 0 = 0 + 1 = 1 |

- ⚠ **주의:** P5의 1 + 1 = 1은 일반 덧셈이 아니라 **논리합**(OR)이다. 2진수 덧셈 1 + 1 = 10₍₂₎([2-3](../week02-number-systems/2-3-binary-arithmetic-complements.md#1-2진수-양의-정수-덧셈))과 구별해야 한다.

---

## 2. 불 대수의 기본 법칙

불 대수에서는 이중부정의 법칙, 교환 법칙, 결합 법칙, 분배 법칙이 모두 성립하며, 집합에서처럼 **드모르간의 정리**(De Morgan's theorem)도 성립한다.

### 항등 · 누승 · 보간 · 이중부정 법칙

| 번호 | 법칙 | 이름 |
|:-:|---|---|
| ❶ | A + 0 = 0 + A = A | 항등 |
| ❷ | A · 1 = 1 · A = A | 항등 |
| ❸ | A + 1 = 1 + A = 1 | |
| ❹ | A · 0 = 0 · A = 0 | |
| ❺ | A + A = A | 누승 |
| ❻ | A · A = A | 누승 |
| ❼ | A + A̅ = 1 | 보간 |
| ❽ | A · A̅ = 0 | 보간 |
| ❾ | A̿ = A | 이중부정 |

### 교환 · 결합 · 분배 법칙

| 번호 | 법칙 | 이름 |
|:-:|---|---|
| ❿ | A + B = B + A | 교환 법칙(commutative law) |
| ⓫ | A · B = B · A | 교환 법칙 |
| ⓬ | (A + B) + C = A + (B + C) | 결합 법칙(associate law) |
| ⓭ | (A · B) · C = A · (B · C) | 결합 법칙 |
| ⓮ | A · (B + C) = A · B + A · C | 분배 법칙(distributive law) |
| ⓯ | A + B · C = (A + B) · (A + C) | 분배 법칙 |

### 드모르간의 정리 · 흡수 법칙 · 합의의 정리

| 번호 | 법칙 | 이름 |
|:-:|---|---|
| ⓰ | (A + B)̅ = A̅ · B̅ | 드모르간의 정리(De Morgan's theorem) |
| ⓱ | (A · B)̅ = A̅ + B̅ | 드모르간의 정리 |
| ⓲ | A + A · B = A | 흡수 법칙(absorptive law) |
| ⓳ | A · (A + B) = A | 흡수 법칙 |
| ⓴ | AB + BC + A̅C = AB + A̅C | 합의의 정리(consensus theorem) |
| ㉑ | (A + B)(B + C)(A̅ + C) = (A + B)(A̅ + C) | 합의의 정리 |

### 쌍대성

**쌍대성**(duality)은 불 대수 공리나 기본 법칙에서 좌우 한 쌍의 **0과 1을 서로 바꾸고**, 동시에 **'·'과 '+'를 서로 바꾸면** 다른 한쪽이 얻어지는 성질이다. 한쪽을 다른 쪽의 **쌍대**(dual)라 한다.

- 예: 기본 법칙 ❶과 ❷는 쌍대성이 성립한다. ❸과 ❹, ❺와 ❻, ❼과 ❽, 그리고 ⓮와 ⓯, ⓰과 ⓱, ⓲과 ⓳, ⓴과 ㉑도 마찬가지이다.
- 그래서 위 표의 법칙은 거의 다 **짝으로** 나온다. 하나를 증명하면 쌍대도 성립한다.

---

## 3. 진리표를 이용한 증명

### 분배 법칙 ⓯

A + B · C = (A + B) · (A + C)는 일반 수학식과 헷갈려 잘못된 식처럼 보인다. 진리표로 확인한다.

| A | B | C | B · C | **A + B · C** | A + B | A + C | **(A + B) · (A + C)** |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 | **0** | 0 | 0 | **0** |
| 0 | 0 | 1 | 0 | **0** | 0 | 1 | **0** |
| 0 | 1 | 0 | 0 | **0** | 1 | 0 | **0** |
| 0 | 1 | 1 | 1 | **1** | 1 | 1 | **1** |
| 1 | 0 | 0 | 0 | **1** | 1 | 1 | **1** |
| 1 | 0 | 1 | 0 | **1** | 1 | 1 | **1** |
| 1 | 1 | 0 | 0 | **1** | 1 | 1 | **1** |
| 1 | 1 | 1 | 1 | **1** | 1 | 1 | **1** |

왼쪽 식과 오른쪽 식이 모든 행에서 같다.

### 드모르간의 정리 ⓰

| A | B | A + B | **(A + B)̅** | A̅ | B̅ | **A̅ · B̅** |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | **1** | 1 | 1 | **1** |
| 0 | 1 | 1 | **0** | 1 | 0 | **0** |
| 1 | 0 | 1 | **0** | 0 | 1 | **0** |
| 1 | 1 | 1 | **0** | 0 | 0 | **0** |

### 드모르간 정리의 일반식

★ 항의 개수가 많아도 적용할 수 있다. **"전체 부정을 벗기면서 AND ↔ OR을 바꾸고, 각 항을 부정한다."**

| 구분 | 식 |
|---|---|
| 3항 | (A + B + C)̅ = A̅ · B̅ · C̅, (A · B · C)̅ = A̅ + B̅ + C̅ |
| 4항 | (A + B + C + D)̅ = A̅ · B̅ · C̅ · D̅, (A · B · C · D)̅ = A̅ + B̅ + C̅ + D̅ |
| 일반식 | (A₁ + A₂ + … + Aₙ)̅ = A̅₁ · A̅₂ · … · A̅ₙ, (A₁ · A₂ · … · Aₙ)̅ = A̅₁ + A̅₂ + … + A̅ₙ |

- 이 관계 덕분에 NAND = 입력을 부정한 OR, NOR = 입력을 부정한 AND로 볼 수 있다. [9-3](../week09-kmap-and-gate-conversion/9-3-nand-nor-conversion.md)의 NAND · NOR 변환은 이 정리를 회로에 적용한 것이다.

### 드모르간 정리의 적용 예

긴 윗줄(부정)은 그 아래 전체에 걸린다. 바깥 부정부터 하나씩 벗긴다.

① $`\mathrm{\overline{\overline{A + B} + C} = \overline{\overline{A + B}} \cdot  \overline{C} = (A + B)\overline{C} = A\overline{C} + B\overline{C}}`$

② $`\mathrm{\overline{\overline{\overline{A} + B} + \overline{C\cdot D}} = \overline{\overline{\overline{A} + B}} \cdot  \overline{\overline{C\cdot D}} = (\overline{A} + B)CD = \overline{A}CD + BCD}`$

③ $`\mathrm{\overline{(A + B)\cdot \overline{C}\cdot D + E + \overline{F}} = \overline{(A + B)\cdot \overline{C}\cdot D} \cdot  \overline{E} \cdot  F}`$ \
$`\mathrm{= (\overline{A + B} + C + \overline{D}) \cdot  \overline{E} \cdot  F}`$ \
$`\mathrm{= (\overline{A}\overline{B} + C + \overline{D}) \cdot  \overline{E} \cdot  F = \overline{A}\overline{B}\overline{E}F + C\overline{E}F + \overline{D}\overline{E}F}`$

④ $`\mathrm{\overline{\overline{AB} \cdot  (CD + \overline{E}\overline{F}) \cdot  (\overline{AB} + \overline{CD})}}`$ \
$`\mathrm{= AB + \overline{CD + \overline{E}\overline{F}} + \overline{\overline{AB} + \overline{CD}}}`$ \
$`\mathrm{= AB + \overline{CD}\cdot \overline{\overline{E}\overline{F}} + AB\cdot CD}`$ \
$`\mathrm{= AB + (\overline{C} + \overline{D})(E + F) + ABCD}`$ \
$`\mathrm{= AB + \overline{C}E + \overline{C}F + \overline{D}E + \overline{D}F + ABCD}`$

- ④의 ABCD는 흡수 법칙 ⓲(AB + AB·CD = AB)으로 더 지울 수 있다.

> **예제 5-1.** 다음 식이 성립함을 불 대수 법칙으로 확인하라.
>
> - (a) A(A̅ + B) = AA̅ + AB = 0 + AB = **AB** (법칙 ❽, ❶)
> - (b) A + A̅B = (A + A̅)(A + B) = 1 · (A + B) = **A + B** (법칙 ⓯, ❼, ❷)
> - (c) (A + B)(A + B̅) = A + AB̅ + AB + BB̅ = A(1 + B̅ + B) + 0 = **A** (법칙 ❻, ❽으로 전개한 뒤 A로 묶어 ❸ 적용)
>
> (b)의 A + A̅B = A + B는 간소화에서 자주 쓰므로 따로 기억해 둔다.

> **예제 5-2.** 합의의 정리 ⓴, ㉑을 증명하라.
>
> 합의의 정리는 AB + BC + A̅C = AB + A̅C에서 가운데 항의 B와 C가 각각 A와 A̅에 연관되어 있을 때(B와 C가 A 및 A̅와 함께 각 항에 나타날 때) 가운데 항을 제거할 수 있다는 것이다.
>
> **불 대수 법칙으로 증명**
>
> $`\mathrm{AB + BC + \overline{A}C = AB + (A + \overline{A})BC + \overline{A}C = AB + ABC + \overline{A}BC + \overline{A}C}`$ \
> $`\mathrm{= AB(1 + C) + \overline{A}C(1 + B)}`$ \
> $`\mathrm{= AB + \overline{A}C}`$
>
> $`\mathrm{(A + B)(B + C)(\overline{A} + C) = (A + B)(A\overline{A} + B + C)(\overline{A} + C)}`$ \
> $`\mathrm{= (A + B + 0)(A + B + C)(\overline{A} + B + C)(\overline{A} + 0 + C)}`$ \
> $`\mathrm{= (A + B + 0\cdot C)(\overline{A} + 0\cdot B + C)}`$ \
> $`\mathrm{= (A + B)(\overline{A} + C)}`$
>
> **진리표로 증명 (⓴)**
>
> | A | B | C | AB | BC | A̅C | **AB + BC + A̅C** | **AB + A̅C** |
> |:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
> | 0 | 0 | 0 | 0 | 0 | 0 | **0** | **0** |
> | 0 | 0 | 1 | 0 | 0 | 1 | **1** | **1** |
> | 0 | 1 | 0 | 0 | 0 | 0 | **0** | **0** |
> | 0 | 1 | 1 | 0 | 1 | 1 | **1** | **1** |
> | 1 | 0 | 0 | 0 | 0 | 0 | **0** | **0** |
> | 1 | 0 | 1 | 0 | 0 | 0 | **0** | **0** |
> | 1 | 1 | 0 | 1 | 0 | 0 | **1** | **1** |
> | 1 | 1 | 1 | 1 | 1 | 0 | **1** | **1** |
>
> **진리표로 증명 (㉑)**
>
> | A | B | C | A + B | B + C | A̅ + C | **(A + B)(B + C)(A̅ + C)** | **(A + B)(A̅ + C)** |
> |:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
> | 0 | 0 | 0 | 0 | 0 | 1 | **0** | **0** |
> | 0 | 0 | 1 | 0 | 1 | 1 | **0** | **0** |
> | 0 | 1 | 0 | 1 | 1 | 1 | **1** | **1** |
> | 0 | 1 | 1 | 1 | 1 | 1 | **1** | **1** |
> | 1 | 0 | 0 | 1 | 0 | 0 | **0** | **0** |
> | 1 | 0 | 1 | 1 | 1 | 1 | **1** | **1** |
> | 1 | 1 | 0 | 1 | 1 | 0 | **0** | **0** |
> | 1 | 1 | 1 | 1 | 1 | 1 | **1** | **1** |

> **예제 5-3.** 다음 함수의 부정(F̅)을 구하라.
>
> - (a) F = A̅BC̅ + A̅B̅C
>
> $`\mathrm{\overline{F} = (\overline{A}B\overline{C}\overline{)} \cdot  (\overline{A}\overline{B}C\overline{)} = (A + \overline{B} + C)(A + B + \overline{C})}`$
>
> - (b) F = A(B̅C̅ + BC)
>
> $`\mathrm{\overline{F} = \overline{A} + (\overline{B}\overline{C} + BC\overline{)} = \overline{A} + (\overline{B}\overline{C}\overline{)} \cdot  (BC\overline{)} = \overline{A} + (B + C)(\overline{B} + \overline{C}) = \overline{A} + B\overline{C} + \overline{B}C}`$
>
> 💡 부정을 구할 때는 **쌍대를 구한 뒤 각 변수를 부정**하면 된다(AND ↔ OR, 변수 ↔ 보수).

---

## 연습문제

**01.** 진리표를 이용해 다음 각 함수가 일치하는지 확인하라.

① $`\mathrm{F = \overline{ABC}, G = \overline{A} + \overline{B} + \overline{C}}`$ \
② F = XY̅ + YZ̅ + X̅Z, G = X̅Y + Y̅Z + XZ̅ \
③ F = A̅C̅ + A̅C + BC, G = (A̅ + C)(A̅ + B + C̅) \
④ F = A̅C̅ + BC + AB̅, G = B̅C̅ + AC + A̅B \
⑤ F = AB + AC + A̅BD, G = BD + AB̅C + ABD̅

<details><summary>풀이</summary>

진리표에서 출력이 1인 행(최소항 번호)을 모아 비교하면 다섯 쌍이 모두 **일치**한다([3. 진리표를 이용한 증명](#3-진리표를-이용한-증명)).

| 함수 | F가 1인 행 | G가 1인 행 | 결과 |
|:-:|:-:|:-:|---|
| ① | 0\~6 | 0\~6 | 일치 (드모르간의 정리 ⓱) |
| ② | 1\~6 | 1\~6 | 일치 (X, Y, Z가 모두 같을 때만 0) |
| ③ | 0, 1, 2, 3, 7 | 0, 1, 2, 3, 7 | 일치 (둘 다 A̅ + BC) |
| ④ | 0, 2, 3, 4, 5, 7 | 0, 2, 3, 4, 5, 7 | 일치 |
| ⑤ | 5, 7, 10\~15 | 5, 7, 10\~15 | 일치 |

</details>

**02.** 다음 식이 성립함을 불 대수 법칙을 이용해 확인하라.

① X̅Y̅ + XY + X̅Y = X̅ + Y \
② X̅Y + XY̅ + XY + X̅Y̅ = 1 \
③ X̅ + XY + XZ̅ + XY̅Z̅ = X̅ + Y + Z̅ \
④ XY̅ + Y̅Z̅ + X̅Z̅ = XY̅ + X̅Z̅

<details><summary>풀이</summary>

[2. 불 대수의 기본 법칙](#2-불-대수의-기본-법칙)의 번호를 써서 정리한다.

- ① X̅Y̅ + X̅Y + XY = X̅(Y̅ + Y) + XY = X̅ + XY = X̅ + Y (⓮, ❼, 그리고 A̅ + AB = A̅ + B)
- ② X̅(Y + Y̅) + X(Y̅ + Y) = X̅ + X = 1 (❼)
- ③ X̅ + XY = X̅ + Y이고 X̅ + XZ̅ = X̅ + Z̅이다. XY̅Z̅는 Z̅에 흡수되므로(⓲) 결과는 X̅ + Y + Z̅
- ④ Y̅Z̅는 XY̅와 X̅Z̅의 합의항이므로 합의의 정리 ⓴로 지워져 XY̅ + X̅Z̅

</details>

**03.** 드모르간의 정리를 이용해 다음 식을 지정된 형태로 변환하라.

$`\mathrm{F = XY + \overline{X}\overline{Y} + \overline{Y}Z}`$

① AND와 NOT만을 사용해 나타내라. \
② OR와 NOT만을 사용해 나타내라.

<details><summary>풀이</summary>

- ① 전체를 두 번 부정하고 안쪽에 드모르간의 정리 ⓰을 쓰면 OR가 AND로 바뀐다.
$`\mathrm{F = \overline{\overline{XY} \cdot  \overline{\overline{X}\overline{Y}} \cdot  \overline{\overline{Y}Z}}}`$
- ② 각 곱항에 드모르간의 정리 ⓱을 쓰면 AND가 OR로 바뀐다. $`\mathrm{XY = \overline{\overline{X} + \overline{Y}}, \overline{X}\overline{Y} = \overline{X + Y}, \overline{Y}Z = \overline{Y + \overline{Z}}}`$이므로
$`\mathrm{F = \overline{\overline{X} + \overline{Y}} + \overline{X + Y} + \overline{Y + \overline{Z}}}`$

</details>

**04.** XOR 동작에 대한 아래의 기본 정의를 증명하라.

① A ⊕ 0 = A \
② A ⊕ 1 = A̅ \
③ A ⊕ A = 0 \
④ A ⊕ A̅ = 1 \
⑤ $`\mathrm{A \oplus  \overline{B} = \overline{A} \oplus  B = \overline{A \oplus  B}}`$

<details><summary>풀이</summary>

XOR의 정의 A ⊕ B = AB̅ + A̅B([4-4 XOR 게이트](../week04-logic-gates/4-4-exclusive-gates.md#1-xor-게이트))에 대입한다.

- ① A ⊕ 0 = A · 1 + A̅ · 0 = A
- ② A ⊕ 1 = A · 0 + A̅ · 1 = A̅
- ③ A ⊕ A = AA̅ + A̅A = 0
- ④ A ⊕ A̅ = AA + A̅A̅ = A + A̅ = 1
- ⑤ A ⊕ B̅ = AB + A̅B̅이고 A̅ ⊕ B = A̅B̅ + AB이다. 둘 다 XNOR, 곧 $`\mathrm{\overline{A \oplus  B}}`$와 같다([4-4 XNOR 게이트](../week04-logic-gates/4-4-exclusive-gates.md#2-xnor-게이트)).

</details>

**05.** XOR에 대한 다음의 분배 법칙이 성립하는지 검토하라.

$`\mathrm{A \oplus  BC = (A \oplus  B)(A \oplus  C)}`$

<details><summary>풀이</summary>

**성립하지 않는다.** 반례 하나면 충분하다. A = 1, B = 0, C = 1이면 왼쪽은 1 ⊕ 0 = 1, 오른쪽은 (1 ⊕ 0)(1 ⊕ 1) = 1 · 0 = 0이다.

</details>

**06.** 다음 논리식의 부정(F̅)을 구하라.

① F = WX + YZ \
② F = XY̅ + X̅Y \
③ F = (AB̅ + C)D̅ + E \
④ F = AB(C̅D + CD̅) + A̅B̅(C̅ + D)(C + D̅) \
⑤ F = (A + B̅ + C)(A̅ + C̅)(A + B) \
⑥ F = ABD̅ + B̅C̅ + A̅CD + A̅BC̅D \
⑦ F = (A + B̅ + C)(A̅ + B + C)(A + B̅ + C̅) \
⑧ F = (A + B)(B̅ + C) + D̅(A̅B + C)

<details><summary>풀이</summary>

쌍대를 구한 뒤(AND ↔ OR) 각 변수를 부정하면 된다([예제 5-3](#드모르간-정리의-적용-예)).

| | F̅ |
|:-:|---|
| ① | (W̅ + X̅)(Y̅ + Z̅) |
| ② | XY + X̅Y̅ |
| ③ | ((A̅ + B)C̅ + D)E̅ |
| ④ | (A̅ + B̅ + CD + C̅D̅)(A + B + CD̅ + C̅D) |
| ⑤ | A̅BC̅ + AC + A̅B̅ |
| ⑥ | (A̅ + B̅ + D)(B + C)(A + C̅ + D̅)(A + B̅ + C + D̅) |
| ⑦ | A̅BC̅ + AB̅C̅ + A̅BC |
| ⑧ | (A̅B̅ + BC̅)(D + (A + B̅)C̅) |

</details>

**13.** 다음 논리회로의 출력 F를 구하라.

![A와 1을 XOR한 결과를 다시 0과 XOR하는 회로](images/ex6-13-xor.svg)

<details><summary>풀이</summary>

연습문제 04의 ②, ①을 차례로 쓰면 F = (A ⊕ 1) ⊕ 0 = A̅ ⊕ 0 = **A̅**이다.

</details>

## 기출문제

**01.** 논리식 중 성립되지 않는 것은?

① A · A = A \
② A = A̿ \
③ A + A̅ = A \
④ A · A̅ = 0

<details><summary>정답과 풀이</summary>

**③** — 보간 법칙 ❼에 따라 A + A̅ = 1이다.

</details>

**02.** 다음 논리식에서 옳지 않은 것은?

① A + A = A \
② A · A = A \
③ A + A̅ = 1 \
④ A · A̅ = 1

<details><summary>정답과 풀이</summary>

**④** — 보간 법칙 ❽에 따라 A · A̅ = 0이다.

</details>

**03.** 다음 논리식 중 옳은 것은?

① A + A̅ = A \
② A + A̅ = 0 \
③ A + A̅ = 1 \
④ A + A̅ = A̅

<details><summary>정답과 풀이</summary>

**③** — 보간 법칙 ❼이다.

</details>

**04.** 불 대수식 중 옳지 않은 것은?

① A · 1 = A \
② A + 1 = 1 \
③ A · A̅ = 0 \
④ A + A̅ = 0

<details><summary>정답과 풀이</summary>

**④** — A + A̅ = 1이다.

</details>

**05.** 다음 논리식 중 틀린 것은?

① A + 0 = A \
② A · 0 = 0 \
③ A · 1 = 1 \
④ A + 1 = 1

<details><summary>정답과 풀이</summary>

**③** — 항등 법칙 ❷에 따라 A · 1 = A이다.

</details>

**06.** 불 대수(Boolean algebra)가 옳지 않은 것은?

① A + A̅B = A \
② A · A = A \
③ A + AB̅ = A \
④ A(A + B) = A

<details><summary>정답과 풀이</summary>

**①** — A + A̅B = (A + A̅)(A + B) = A + B이다.

</details>

**07.** 불 대수에 관한 정리 중 옳지 않은 것은?

① A + A = A \
② AA̅ = 0 \
③ A + AB = A \
④ $`\mathrm{A + \overline{AB} = A + B}`$

<details><summary>정답과 풀이</summary>

**④** — 드모르간의 정리로 $`\mathrm{A + \overline{AB} = A + \overline{A} + \overline{B} = 1}`$이다.

</details>

**08.** 다음 중 불 대수 정리로 옳지 않은 것은?

① B + B̅ = 1 \
② AB + AB̅ = B \
③ (A + B)(A + B̅) = A \
④ A(A̅ + B) = AB

<details><summary>정답과 풀이</summary>

**②** — AB + AB̅ = A(B + B̅) = A이다.

</details>

**09.** 불 대수의 법칙에 어긋나는 것은?

① A̅B + AB̅ = A + B \
② A + AB = A \
③ A + A̅B = A + B \
④ (A + B) · (A + C) = A + B · C

<details><summary>정답과 풀이</summary>

**①** — A̅B + AB̅는 XOR(A ⊕ B)로, A = B = 1일 때 A + B와 값이 다르다.

</details>

**10.** 불 대수의 정리 중 옳지 않은 것은?

① A + B = B + A \
② A + B · C = (A + B)(A + C) \
③ A + A̅ = 1 \
④ $`\mathrm{A \cdot  B = \overline{A + \overline{B}}}`$

<details><summary>정답과 풀이</summary>

**④** — $`\mathrm{\overline{A + \overline{B}} = \overline{A}B}`$이다. 드모르간의 정리로는 $`\mathrm{A \cdot  B = \overline{\overline{A} + \overline{B}}}`$이다.

</details>

**11.** 다음 중 불 대수가 옳지 않은 것은?

① A + A̅B = A + B \
② A(A̅ + B) = AB \
③ A + AB = A \
④ A + A = 1

<details><summary>정답과 풀이</summary>

**④** — 누승 법칙 ❺에 따라 A + A = A이다.

</details>

**12.** 다음 불 대수의 정리 중 틀린 것은?

① x(x + y) = y \
② $`\mathrm{\overline{x + y} = \overline{x} \cdot  \overline{y}}`$ \
③ x + yz = (x + y)(x + z) \
④ x + xy = x

<details><summary>정답과 풀이</summary>

**①** — 흡수 법칙 ⓳에 따라 x(x + y) = x이다.

</details>

**13.** 불 대수의 정리 중에서 옳지 않은 것은?

① C + C · B = C \
② A · (A + B) = A \
③ A + AB + AD = A \
④ A · (A + AB) = A + B

<details><summary>정답과 풀이</summary>

**④** — A + AB = A이므로 A · (A + AB) = A · A = A이다.

</details>

**14.** 불 대수의 정리 중 옳지 않은 것은?

① $`\mathrm{\overline{A \cdot  B} = \overline{A} + \overline{B}}`$ \
② A · (A + B) = A \
③ A + A̅B = A + B \
④ A(A̅ + AB) = A + B

<details><summary>정답과 풀이</summary>

**④** — A(A̅ + AB) = AA̅ + AAB = AB이다.

</details>

**15.** 다음 불 함수 중 그 결과값이 항상 1인 것은?

① x + x \
② x · x \
③ x + 1 \
④ x · 0

<details><summary>정답과 풀이</summary>

**③** — ❸에 따라 x + 1 = 1이다. ①②는 x, ④는 0이다.

</details>

**16.** 다음 불 대수의 정리는?

(A + B)(A + C) = A + BC

① 결합 법칙 \
② 분배 법칙 \
③ 교환 법칙 \
④ 흡수 법칙

<details><summary>정답과 풀이</summary>

**②** — 분배 법칙 ⓯이다.

</details>

**17.** 논리식 A + AB = A의 불 대수 정리는?

① 결합 법칙 \
② 교환 법칙 \
③ 분배 법칙 \
④ 흡수 법칙

<details><summary>정답과 풀이</summary>

**④** — 흡수 법칙 ⓲이다.

</details>

**18.** 다음 논리회로 법칙 중 서로 잘못 연결된 것은?

① 교환 법칙 : A + B = B + A \
② 결합 법칙 : A · (B + C) = A · B + A · C \
③ 분배 법칙 : A + (B · C) = (A + B) · (A + C) \
④ 드모르간의 법칙 : $`\mathrm{\overline{A \cdot  B} = \overline{A} + \overline{B}}`$

<details><summary>정답과 풀이</summary>

**②** — A · (B + C) = A · B + A · C는 분배 법칙 ⓮이다.

</details>

**19.** 2개의 변수 A와 B로 표시된 것 중 옳지 않은 것은?

① 논리합의 부정 : $`\mathrm{\overline{A + B}}`$ \
② 논리곱의 부정 : $`\mathrm{\overline{A \cdot  B}}`$ \
③ 배타적 논리합 : A̅ · B̅ + A · B \
④ 논리합 : A + B

<details><summary>정답과 풀이</summary>

**③** — A̅B̅ + AB는 XNOR(일치)이다. 배타적 논리합은 A̅B + AB̅이다.

</details>

**20.** 다음 중 논리식 A̅ + B̅와 등가인 회로는?

![① NAND ② NOR ③ AND ④ OR 게이트](images/gi6-20-choices.svg)

<details><summary>정답과 풀이</summary>

**①** — 드모르간의 정리 ⓱에 따라 $`\mathrm{\overline{A} + \overline{B} = \overline{AB}}`$로, NAND 게이트다([4-3 NAND 게이트](../week04-logic-gates/4-3-universal-gates.md#1-nand-게이트)).

</details>

**21.** 드모르간(De Morgan)의 정리를 옳게 나타낸 것은?

① $`\mathrm{\overline{A + B} = A + B}`$ \
② $`\mathrm{\overline{A + B} = A \cdot  B}`$ \
③ $`\mathrm{\overline{A + B} = \overline{A} \cdot  \overline{B}}`$ \
④ $`\mathrm{\overline{A + B} = \overline{A} + \overline{B}}`$

<details><summary>정답과 풀이</summary>

**③** — 드모르간의 정리 ⓰이다.

</details>

**22.** 다음의 논리회로도에서 드모르간의 정리를 나타내는 것은 어느 것인가?

![왼쪽 게이트와 오른쪽 회로를 등호로 잇는 네 쌍](images/gi6-22-choices.svg)

<details><summary>정답과 풀이</summary>

**①** — $`\mathrm{\overline{AB} = \overline{A} + \overline{B}}`$이므로, NAND는 입력을 각각 NOT한 뒤 OR한 회로와 같다.

</details>

**23.** 다음 논리식은 무슨 법칙을 활용하여 전개한 것인가?

$`\mathrm{F = \overline{C}(\overline{AB}) = \overline{C}(\overline{A} + \overline{B}) = \overline{C + AB} = \overline{AB + C}}`$

① 보수와 병렬의 법칙 \
② 드모르간(De Morgan)의 법칙 \
③ 교차와 병렬의 법칙 \
④ 적(積)과 화(和)의 분배의 법칙

<details><summary>정답과 풀이</summary>

**②** — $`\mathrm{\overline{AB}}`$ = A̅ + B̅(⓱)와 C̅ · $`\mathrm{\overline{AB}}`$ = $`\mathrm{\overline{C + AB}}`$(⓰) 모두 드모르간의 법칙이다.

</details>

**24.** 다음 식을 쌍대(duality)식으로 표시한 것은?

$`\mathrm{\overline{A + B} = \overline{A} \cdot  \overline{B}}`$

① A + B = A · B \
② $`\mathrm{A \cdot  B = \overline{A + B}}`$ \
③ $`\mathrm{\overline{A} \cdot  \overline{B} = \overline{A + B}}`$ \
④ $`\mathrm{\overline{A \cdot  B} = \overline{A} + \overline{B}}`$

<details><summary>정답과 풀이</summary>

**④** — '+'와 '·'를 서로 바꾸면 ⓰의 쌍대인 ⓱이 된다([쌍대성](#쌍대성)).

</details>

**25.** A + A̅ = 1의 쌍대인 것을 표시한 식은?

① A · A̅ = 0 \
② A · A̅ = 1 \
③ A + A̅ = A \
④ A + A̅ = 0

<details><summary>정답과 풀이</summary>

**①** — '+'와 '·', 0과 1을 서로 바꾸면 ❽ A · A̅ = 0이 된다.

</details>

**26.** 다음 논리식의 조건이 옳은 것은?

$`\mathrm{A\overline{B} + \overline{C} = 1}`$

① A = 0, B = 1, C = 1 \
② A = 1, B = 1, C = 1 \
③ A = 0, B = 1, C = 0 \
④ A = 0, B = 0, C = 1

<details><summary>정답과 풀이</summary>

**③** — C = 0이면 C̅ = 1이므로 A, B에 관계없이 1이다. 나머지는 AB̅ = 0이고 C̅ = 0이다.

</details>

**112.** 논리 함수 f(a, b, c) = ab̅ + a̅ + b의 부정을 구한 것은?

① ab̅ \
② a̅ + b \
③ 0 \
④ 1

<details><summary>정답과 풀이</summary>

**③** — $`\mathrm{\overline{a} + b = \overline{a\overline{b}}}`$이므로 $`\mathrm{f = a\overline{b} + \overline{a\overline{b}} = 1}`$이고, 그 부정은 0이다.

</details>

**113.** 논리 함수 F = x̅y̅z + x̅yz̅의 보수는?

① F̅ = x + y̅z + yz̅ \
② F̅ = x̅y + xy̅ + z \
③ F̅ = xy + x̅y̅ + z̅ \
④ F̅ = x + yz + y̅z̅

<details><summary>정답과 풀이</summary>

**④** — F = x̅(y̅z + yz̅) = x̅(y ⊕ z)이므로 $`\mathrm{\overline{F} = x + \overline{y \oplus  z} = x + yz + \overline{y}\overline{z}}`$이다.

</details>

**114.** 논리식 Y = A̅BC̅ + AB̅C + A̅BC의 부정식(Y̅)은?

① (A + B̅ + C)(A̅ + B + C̅)(A + B̅ + C̅) \
② (A + B + C)(A̅ + B + C)(A + B̅ + C̅) \
③ (A + B̅ + C)(A̅ + B̅ + C)(A + B̅ + C̅) \
④ (A + B̅ + C)(A̅ + B̅ + C)(A̅ + B + C̅)

<details><summary>정답과 풀이</summary>

**①** — 곱항마다 드모르간의 정리를 쓰면 $`\mathrm{\overline{\overline{A}B\overline{C}} = A + \overline{B} + C, \overline{A\overline{B}C} = \overline{A} + B + \overline{C}, \overline{\overline{A}BC} = A + \overline{B} + \overline{C}}`$이다.

</details>

**115.** 논리 함수 F = (A̅ + B̅ + C̅)(A̅ + B + C̅)의 보수를 구한 결과식으로 옳은 것은?

① F̅ = AC \
② F̅ = A + C \
③ F̅ = AB + B̅C \
④ F̅ = ABC + ABC̅

<details><summary>정답과 풀이</summary>

**①** — F̅ = ABC + AB̅C = AC(B + B̅) = AC이다.

</details>

---

[🏠 6주차 학습 가이드](README.md) · [◀ 6-1. 기본 논리식의 표현](6-1-boolean-expressions.md) · 다음: [6-3. 논리회로와 논리식의 변환 ▶](6-3-circuit-expression-conversion.md)
