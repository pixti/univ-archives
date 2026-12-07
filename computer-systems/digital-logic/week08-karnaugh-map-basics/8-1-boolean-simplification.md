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

```text
A̅BC̅ + A̅BC + AB̅C̅ + AB̅C + ABC
  = (A̅BC̅ + A̅BC) + (AB̅C̅ + AB̅C) + ABC
  = A̅B(C̅ + C) + AB̅(C̅ + C) + ABC
  = A̅B · 1 + AB̅ · 1 + ABC
  = A̅B + AB̅ + ABC                     ← ②
```

★ 핵심은 **한 변수만 다른 두 항을 묶으면 그 변수가 사라진다**는 것이다: XY + XY̅ = X(Y + Y̅) = X

### 같은 항을 더해서 간소화하기

②는 최소화된 것처럼 보이지만 아직 아니다. ABC 항에서 변수 하나를 더 줄일 수 있다. ABC와 변수 하나만 다른 항을 찾으면 그 항과 ABC가 줄어든다.

[6-2](../week06-boolean-algebra/6-2-boolean-laws.md#항등--누승--보간--이중부정-법칙)의 법칙 ❺ A + A = A에 따르면 같은 항을 여러 번 더해도 값은 변하지 않는다. 그래서 ABC와 변수 하나만 다른 **AB̅C를 하나 더 추가**한다.

```text
A̅BC̅ + A̅BC + AB̅C̅ + AB̅C + ABC + AB̅C
  = (A̅BC̅ + A̅BC) + (AB̅C̅ + AB̅C) + (ABC + AB̅C)
  = A̅B(C̅ + C) + AB̅(C̅ + C) + AC(B + B̅)
  = A̅B + AB̅ + AC                       ← ③
```

이번에는 AB̅C 대신 ABC와 변수 하나만 다른 **A̅BC**를 추가해 본다.

```text
A̅BC̅ + A̅BC + AB̅C̅ + AB̅C + ABC + A̅BC
  = (A̅BC̅ + A̅BC) + (AB̅C̅ + AB̅C) + (ABC + A̅BC)
  = A̅B + AB̅ + BC(A + A̅)
  = A̅B + AB̅ + BC                       ← ④
```

- ③과 ④는 더 이상 간소화할 수 없는 **최소 SOP**이다. 형태는 다르지만 논리회로의 출력은 같다.
- 출력이 같으면서 형태가 다른 논리식이 여러 개 있을 수 있다.
- 같은 항을 몇 개 추가해도 결과는 변하지 않으므로, 간소화할 여지가 있으면 같은 항을 추가해 간소화한다. 이것이 카르노 맵에서 **한 칸을 여러 묶음이 겹쳐 쓰는** 원리이다([8-2](8-2-kmap-2-3-4-variables.md)).

---

## 2. A + A̅B = A + B를 이용한 간소화

식 ①이 없고 식 ②만 주어졌을 때 ③이나 ④로 바로 간소화하는 방법이다. 먼저 A + A̅B와 그 쌍대는 분배 법칙(⓮ 또는 ⓯)으로 다음과 같이 간소화된다([6-2 예제 5-1](../week06-boolean-algebra/6-2-boolean-laws.md#드모르간-정리의-적용-예)).

```text
A(A̅ + B) = AA̅ + AB = 0 + AB = AB
A + A̅B   = (A + A̅)(A + B) = 1 · (A + B) = A + B
```

이것을 ②에 바로 적용한다.

```text
A̅B + AB̅ + ABC = A̅B + A(B̅ + BC) = A̅B + A(B̅ + B)(B̅ + C)
              = A̅B + A · 1 · (B̅ + C) = A̅B + AB̅ + AC      ← ③

A̅B + AB̅ + ABC = B(A̅ + AC) + AB̅ = B(A̅ + A)(A̅ + C) + AB̅
              = B · 1 · (A̅ + C) + AB̅ = A̅B + AB̅ + BC      ← ④
```

- 규칙을 적용할 수 있는 항이 여럿일 때 **어느 항에 적용하느냐에 따라** 간소화 결과가 달라질 수 있다.

---

## 3. 예제

> **예제 5-10.** A̅B̅C̅ + A̅BC̅ + A̅BC + AB̅C̅를 간소화하라.
>
> ```text
> A̅B̅C̅ + A̅BC̅ + A̅BC + AB̅C̅ = A̅B̅C̅ + AB̅C̅ + A̅BC̅ + A̅BC
>                         = B̅C̅(A̅ + A) + A̅B(C̅ + C)
>                         = B̅C̅ + A̅B
> ```

### 최소항식 Σm(0, 1, 3, 5, 7)의 간소화

m₃ = A̅BC를 한 번 더 써서 짝을 만든다.

```text
F(A, B, C) = Σm(0, 1, 3, 5, 7)
           = A̅B̅C̅ + A̅B̅C + A̅BC + AB̅C + ABC
           = A̅B̅C̅ + A̅B̅C + A̅BC + A̅BC + AB̅C + ABC
           = A̅B̅(C̅ + C) + A̅C(B̅ + B) + AC(B̅ + B)
           = A̅B̅ + A̅C + AC
           = A̅B̅ + C(A̅ + A)
           = A̅B̅ + C
```

F̅는 F의 부정이므로 결과가 0인 항을 고른다. 이번에는 m₆ = ABC̅를 한 번 더 쓴다.

```text
F̅(A, B, C) = ‾Σm(0, 1, 3, 5, 7) = Σm(2, 4, 6)
           = A̅BC̅ + AB̅C̅ + ABC̅
           = A̅BC̅ + ABC̅ + ABC̅ + AB̅C̅
           = BC̅(A̅ + A) + AC̅(B + B̅) = BC̅ + AC̅ = (A + B)C̅
```

- 확인: 드모르간으로 F = A̅B̅ + C를 부정하면 F̅ = (A + B)C̅이다. 둘이 일치한다.

> **예제 5-11.** 진리표(F = 0, 1, 1, 1, 1, 1, 0, 0)에서 논리식을 구하고 간소화하라.
>
> ```text
> F(A, B, C) = Σm(1, 2, 3, 4, 5) = A̅B̅C + A̅BC̅ + A̅BC + AB̅C̅ + AB̅C
> F̅(A, B, C) = Σm(0, 6, 7)       = A̅B̅C̅ + ABC̅ + ABC
> ```
>
> AB̅C(m₅)를 한 번 더 써서 간소화한다.
>
> ```text
> F = A̅B̅C + A̅BC̅ + A̅BC + AB̅C̅ + AB̅C + AB̅C
>   = B̅C(A̅ + A) + A̅B(C̅ + C) + AB̅(C̅ + C)
>   = B̅C + A̅B + AB̅
>
> F̅ = A̅B̅C̅ + ABC̅ + ABC = A̅B̅C̅ + AB(C̅ + C) = A̅B̅C̅ + AB
> ```

> **예제 5-12.** 다음 회로의 논리식을 간소화하라. A, B가 NOR 게이트로, B와 C̅가 NOR 게이트로 들어가고, 두 NOR 출력이 NAND 게이트로 들어간다.
>
> 입력단부터 게이트 출력을 적어 나간다([6-3](../week06-boolean-algebra/6-3-circuit-expression-conversion.md#1-논리회로--논리식-53)).
>
> ```text
> NOR(A, B)  = ‾(A + B)
> NOR(B, C̅)  = ‾(B + C̅)
> F = ‾( ‾(A + B) · ‾(B + C̅) ) = ‾‾(A + B) + ‾‾(B + C̅) = A + B + B + C̅ = A + B + C̅
> ```

---

## 연습문제

**14.** F(A, B, C) = Σm(0, 1, 3, 5, 7)

- ① 진리표: F = 1, 1, 0, 1, 0, 1, 0, 1
- ② F = A̅B̅C̅ + A̅B̅C + A̅BC + AB̅C + ABC
- ③ F = A̅B̅ + C ([8-1](#3-예제))
- ④ F̅ = Σm(2, 4, 6)

**17.** E = 1, 1, 1, 0, 0, 0, 0, 0과 F = 0, 0, 1, 1, 0, 0, 1, 1

- ① E = Σm(0, 1, 2) = ΠM(3, 4, 5, 6, 7), F = Σm(2, 3, 6, 7) = ΠM(0, 1, 4, 5)
- ② E̅ = Σm(3, 4, 5, 6, 7), F̅ = Σm(0, 1, 4, 5)
- ③ E = X̅Y̅Z̅ + X̅Y̅Z + X̅YZ̅, F = X̅YZ̅ + X̅YZ + XYZ̅ + XYZ
- ④ E = X̅Y̅ + X̅Z̅, F = Y

**18.** F = 0, 1, 0, 1, 1, 0, 1, 1

- ① F = Σm(1, 3, 4, 6, 7)
- ② F = A̅B̅C + A̅BC + AB̅C̅ + ABC̅ + ABC
- ③ F = A̅C + AC̅ + AB (또는 A̅C + AC̅ + BC)
- ④ F̅ = Σm(0, 2, 5)

**20.** 간소화

| ① 1 · (A + B + C) | ② A + B + C + 1 | ③ ABC + 1 | ④ (A̅ · 1) + A | ⑤ (A̅AB + D)(CEE̅ + D̅) |
| A + B + C | 1 | 1 | 1 | D · D̅ = 0 |

| ⑥ (A + 0)(C + DD̅) | ⑦ (A + A̅)B + (C + C̅)B | ⑧ A̿ · A̅ | ⑨ ABA̅ + (BB̅C + C) + C(D + 1) | ⑩ (A + B) + (A̅ + B̅) |
| AC | B | 0 | C | 1 |

**21.** 간소화

| ① (AB + CD) + (A + C) | A + C | ⑥ AB̅ + ABC | AB̅ + AC |
| ② A(AB + C) | AB + AC | ⑦ AB̅C̅ + AB̅C + ABC̅ + ABC | A |
| ③ A̅B + AB + A̅B̅ | A̅ + B | ⑧ AB + A(B + C) + B(B + C) | B + AC |
| ④ A + AB̅ + A̅B | A + B | ⑨ (AB̅(C + BD) + A̅B̅)C | B̅C |
| ⑤ AB + AB̅C | AB + AC | ⑩ ‾(AB + AC) + AB̅C | A̅ + B̅ |

**22.** 간소화

| ① XYZ + X̅Y + XYZ̅ | Y |
| ② X̅YZ + XZ | XZ + YZ |
| ③ ‾(X + Y)(X̅ + Y̅) | X̅Y̅ |
| ④ XY + X(WZ + WZ̅) | XY + WX |
| ⑤ (X + Y̅ + XY̅)(XY + X̅Z + YZ) | XY + X̅Y̅Z |
| ⑥ A̅C̅ + ABC + AC̅ | C̅ + AB |
| ⑦ ‾(‾(CD) + A) + A + CD + AB | A + CD |

**23.** F = A̅B ⊕ BC ⊕ AB ⊕ B̅C̅

- 진리표를 만들면 F = Σm(0, 2, 4, 6)이므로 **F = C̅**이다.

## 기출문제

| 번호 | 문제 요지 | 정답 | 풀이 |
|--:|---|:-:|---|
| 27 | A + AB | ② | A |
| 28 | A(A̅ + B) | ③ | AB |
| 29 | A̅ + B + A̅ + B̅ | ③ | B + B̅ = 1 |
| 30 | (A + B)(AB)̅ | ② | A̅B + AB̅ |
| 31 | (A + B)(A + B̅) | ① | A |
| 32 | ‾(A + AB̅) | ② | ‾A = A̅ |
| 33 | ‾(A̅B) + AB̅ + AB | ③ | (A + B̅) + A = A + B̅ |
| 34 | 결과가 다른 것 | ④ | A + 1 = 1, 나머지는 A |
| 35 | A + AB + AC | ① | A |
| 36 | A(A + B + C) | ④ | A |
| 37 | ‾(A̅B + AB̅) | ① | XNOR = AB + A̅B̅ |
| 38 | ‾(A̅ + B) + ‾(A̅ + B̅) | ③ | AB̅ + AB = A |
| 39 | ‾( ‾(A̅B) · ‾(AB̅) ) | ④ | A̅B + AB̅ |
| 40 | 네 항의 합 | ① | 모든 경우를 덮어 1 |
| 41 | A̅B̅ + AB̅ + A̅B + AB | ③ | 1 |
| 42 | 다른 값 | ④ | X(X̅ + Y) = XY, 나머지는 X |
| 43 | A + B · C와 등가 | ② | (A + B)(A + C) |
| 44 | ‾(A + B̅C)와 다른 것 | ① | ‾(A + B̅C) = A̅(B + C̅) = A̅B + A̅C̅ |
| 45 | (A + B)(A + C) | ④ | A + BC |
| 46 | A̅(BC + BC̅) + A(BC + BC̅) | ① | A̅B + AB = B |
| 47 | B̅(A̅ + C)(B + C̅) | ② | B̅C̅(A̅ + C) = A̅B̅C̅ |
| 48 | xy + wxy | ① | xy |
| 49 | AB̅C̅ + ABC̅ | ① | AC̅ |
| 50 | RST + RS(T̅ + V) | ④ | RS(T + T̅ + V) = RS |
| 51 | A + B̅C + CD̅ + A̅ | ① | 1 |
| 52 | A(A + B + C + D) | ③ | A |
| 53 | AB̅ + AB̅C + AB̅(D + E) | ④ | AB̅ |
| 54 | ‾((A + B)C̅D̅ + E + F̅) | ③ | (A̅B̅ + C + D)E̅F |
| 55 | (X + Y)(X + Y̅) 꼴 | ③ | X = A + B̅C로 두면 A + B̅C |
| 91 | (XY + (X + Y)) · X̅Y | ③ | X̅Y |
| 92 | (ABC + A̅)(A + C̅) | ④ | ABC + A̅C̅ |
| 93 | (A + B)(A̅ + B) | ③ | B |
| 94 | 연산 결과 | ③ | X + Y |
| 95 | 간소화한 회로 | ② | |
| 96 | 회로의 출력 F | ① | ABC + A̅C̅ |
| 97 | ‾(AC̅) · (B + C̅) · B̅ | ③ | A̅B̅C̅ |
| 98 | ABC + ABC̅ | ③ | AB |
| 99 | AB + B̅C̅ + BC̅ | ③ | AB + C̅ |
| 100 | AC + ABC | ② | AC |
| 101 | (K̅(K + L) + M)L̅ | ① | (K̅L + M)L̅ = L̅M |
| 102 | NAND(A, A) → NAND(·, B) → OR(C) | ② | ‾(A̅B) + C = A + B̅ + C |

---

[🏠 8주차 학습 가이드](README.md) · 다음: [8-2. 2 · 3 · 4변수 카르노 맵 ▶](8-2-kmap-2-3-4-variables.md)
