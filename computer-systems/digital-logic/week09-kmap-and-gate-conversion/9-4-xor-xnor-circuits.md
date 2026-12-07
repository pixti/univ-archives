# 9-4. XOR와 XNOR 게이트 (6.8)

[🏠 9주차 학습 가이드](README.md) · [◀ 9-3. NAND와 NOR 게이트로의 변환](9-3-nand-nor-conversion.md)

---

## 1. XOR의 카르노 맵

[4-4](../week04-logic-gates/4-4-exclusive-gates.md)에서 본 것처럼 XOR는 여러 입력 중 **1이 홀수 개**이면 출력이 1이 되는 게이트이다(홀함수, 기함수). XNOR는 **짝수 개**이면 1이다(짝함수, 우함수).

![XOR의 체크무늬 카르노 맵](images/9-4-xor-kmaps.svg)

- ★ XOR · XNOR의 카르노 맵은 **체크무늬**가 되어 그룹으로 묶을 수 있는 것이 없다. 이웃한 칸은 한 비트만 다르므로 1의 개수의 홀짝이 항상 바뀌기 때문이다.

이 맵의 논리식은 다음과 같이 XOR 식으로 바꿀 수 있다. ‾(…)는 괄호 전체의 부정이다.

```text
[3변수]
F = A̅B̅C + A̅BC̅ + AB̅C̅ + ABC
  = A̅(B̅C + BC̅) + A(B̅C̅ + BC)
  = A̅(B ⊕ C) + A · ‾(B ⊕ C)
  = A ⊕ (B ⊕ C) = A ⊕ B ⊕ C

[4변수]
F = A̅B̅(C̅D + CD̅) + A̅B(C̅D̅ + CD) + AB̅(C̅D̅ + CD) + AB(C̅D + CD̅)
  = A̅B̅(C ⊕ D) + A̅B · ‾(C ⊕ D) + AB̅ · ‾(C ⊕ D) + AB(C ⊕ D)
  = (A̅B̅ + AB)(C ⊕ D) + (A̅B + AB̅) · ‾(C ⊕ D)
  = ‾(A ⊕ B)(C ⊕ D) + (A ⊕ B) · ‾(C ⊕ D)
  = A ⊕ B ⊕ C ⊕ D
```

## 2. XNOR의 카르노 맵

XNOR는 XOR와 반대로 1의 개수가 짝수일 때 1이므로, 카르노 맵에서도 **XOR와 반대 칸**에 1이 배치된다.

```text
[3변수]
F = A̅B̅C̅ + A̅BC + AB̅C + ABC̅
  = A̅(B̅C̅ + BC) + A(B̅C + BC̅)
  = A̅ · ‾(B ⊕ C) + A(B ⊕ C)
  = ‾(A ⊕ B ⊕ C) = A ⊙ B ⊙ C

[4변수]
F = A̅B̅(C̅D̅ + CD) + A̅B(C̅D + CD̅) + AB̅(C̅D + CD̅) + AB(C̅D̅ + CD)
  = ‾(A ⊕ B ⊕ C ⊕ D) = A ⊙ B ⊙ C ⊙ D
```

- ⚠ **주의:** 짝수 개 변수의 XNOR 연쇄는 성질이 다르다. 3변수에서는 A ⊙ B ⊙ C = A ⊕ B ⊕ C이고, ‾(A ⊕ B ⊕ C)와 다르다([4-4 예제 4-11](../week04-logic-gates/4-4-exclusive-gates.md#2-xnor-게이트)). 교재는 ‾(A ⊕ B ⊕ C)를 A ⊙ B ⊙ C로 표기했는데, 여기서 ⊙는 "XOR 전체의 부정"이라는 뜻으로 읽어야 한다.

## 3. 2개씩 묶었을 때 XOR · XNOR가 되는 경우

| 맵 | 묶음 | 결과 |
|---|---|---|
| (a) 3변수, 1이 01 · 10열에 세로로 | BC̅(10열), B̅C(01열) | F = B̅C + BC̅ = B ⊕ C |
| (b) 3변수, 1이 00 · 11열에 세로로 | B̅C̅, BC | F = B̅C̅ + BC = ‾(B ⊕ C) = B ⊙ C |
| (c) 4변수, 2칸 묶음 4개 | A̅B̅D, A̅BD̅, ABD, AB̅D̅ | F = A̅(B̅D + BD̅) + A(B̅D̅ + BD) = A ⊕ B ⊕ D |
| (d) 4변수, 2칸 묶음 4개 | A̅B̅C̅, A̅BC, ABC̅, AB̅C | F = A̅ · ‾(B ⊕ C) + A(B ⊕ C) = ‾(A ⊕ B ⊕ C) |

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
| (a) F = ‾(AB + A̅B̅) | AND와 입력 부정 AND → NOR |
| (b) F = ‾(AB) · ‾(A̅B̅) | NAND와 입력 부정 NAND → AND |
| (c) F = (A + B) · ‾(AB) | NAND와 OR → AND |
| (d) F = (A + B)(A̅ + B̅) | OR와 입력 부정 OR → AND |

### NAND 게이트만으로 XOR 만들기

이중부정을 취하고 드모르간의 정리를 적용한다.

```text
F = (A + B) · ‾(AB) = A · ‾(AB) + B · ‾(AB)
  = ‾‾( A · ‾(AB) + B · ‾(AB) )
  = ‾( ‾(A · ‾(AB)) · ‾(B · ‾(AB)) )
```

- 첫 NAND로 ‾(AB)를 만들고, 그 출력을 A, B와 각각 NAND한 뒤, 두 출력을 다시 NAND하면 된다. **NAND 4개**로 XOR가 된다([9-3](9-3-nand-nor-conversion.md#기본-게이트의-nand--nor-회로)의 표와 같다).

> **예제 6-13.** NOR 게이트 4개로 이루어진 다음 회로는 어떤 게이트와 같은가? 첫 NOR에 A, B를 넣고, 그 출력을 A, B와 각각 NOR한 뒤, 두 출력을 다시 NOR한다.
>
> ```text
> F = ‾( ‾(A + ‾(A + B)) + ‾(B + ‾(A + B)) )
>   = ‾‾(A + ‾(A + B)) · ‾‾(B + ‾(A + B))
>   = (A + ‾(A + B)) · (B + ‾(A + B))
>   = (A + A̅B̅) · (B + A̅B̅)
>   = (A + B̅)(A̅ + B)          ← A + A̅B̅ = A + B̅
>   = AB + A̅B̅ = A ⊙ B
> ```
>
> **XNOR 게이트**와 같다. NAND 4개의 같은 구조는 XOR, NOR 4개는 XNOR가 된다.

---

## 연습문제

**20.** F = AB̅CD̅ + A̅BCD̅ + AB̅C̅D + A̅BC̅D = (AB̅ + A̅B)(CD̅ + C̅D) = **(A ⊕ B)(C ⊕ D)** — XOR 2개와 AND 1개

## 기출문제

| 번호 | 문제 요지 | 정답 | 풀이 |
|--:|---|:-:|---|
| 33 | 체크무늬 | ① | A ⊕ B ⊕ C ⊕ D |
| 34 | AB = 01 · 10행 | ④ | A ⊕ B, XOR 게이트 |
| 52 | XOR 4개의 식 | ③ | A̅B + ABC̅ |
| 86 | 다른 값 | ④ | ①②③은 XOR, ④는 A̅ |
| 87 | XOR가 아닌 것 | ④ | ‾(A + B) · AB = 0 |
| 88 | 틀린 변환 | ④ | (A̅B̅)(A + B) = 0 |
| 89 | OR와 부정 입력 OR → AND | ④ | A̅B + AB̅ |
| 90 | NOR(A̅, B), NOR(A, B̅) → NOR | ④ | AB + A̅B̅ |
| 91 | XOR에 필요한 NAND 수 | ③ | 4개 |
| 92 | NAND 4개 회로 | ③ | XOR |
| 93 | 같은 회로의 출력 | ① | (A + B)(A̅ + B̅) |
| 94 | NOT 2개 + NAND 3개 | ① | A ⊕ B |

---

[🏠 9주차 학습 가이드](README.md) · [◀ 9-3. NAND와 NOR 게이트로의 변환](9-3-nand-nor-conversion.md)
