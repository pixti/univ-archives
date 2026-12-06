# 6-3. 논리회로와 논리식의 변환 (5.3\~5.4)

[🏠 6주차 학습 가이드](README.md) · [◀ 6-2. 불 대수 법칙](6-2-boolean-laws.md) · 다음: [6-4. 곱의 합 · 최소항과 합의 곱 · 최대항 ▶](6-4-sop-and-pos.md)

---

## 1. 논리회로 → 논리식 (5.3)

논리회로를 분석하려면 회로를 논리식으로 나타낸다.

★ 방법: 입력 변수를 파악하고(없으면 정의하고), **입력단부터 출력단 쪽으로** 게이트를 하나씩 거칠 때마다 **그 게이트의 출력 식을 적어 나간다.**

### 예: F = (C + D)AB + B̅C

```text
C ─┐
   OR ── C+D ─┐
D ─┘          AND ── (C+D)AB ─┐
A ─┐          │               OR ── F = (C+D)AB + B̅C
   AND ── AB ─┘               │
B ─┘                          │
B̅ ─┐                          │
   AND ── B̅C ─────────────────┘
C ─┘
```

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
> ```text
> B, C ──AND── BC
> BC, A̅ ──OR── BC + A̅            ─┐
> A, B, C̅ ──OR── A + B + C̅        ─┴─ AND ── F = (BC + A̅)(A + B + C̅)
> ```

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

**07.** 경고 버저: 전조등(H)이 켜지고 문(D)이 열려 있거나, 키(K)가 꽂혀 있고 문(D)이 열려 있을 때

- Z = HD + KD → AND 2개(HD, KD)와 OR 1개
- Z = D(H + K) → OR 1개(H + K)와 AND 1개

**08.** B = 1이면 X = A, Y = 0이고, B = 0이면 X = 0, Y = A

- **X = AB, Y = AB̅** (AND 2개와 B에 NOT 1개)

**09.** 출력식과 High 조건

| 회로 | 출력식 | High 조건 |
| ① | F = A̅ + B | A = 0 또는 B = 1 |
| ② | F = AB + B = B | B = 1 |
| ③ | F = (A + B) + AB = A + B | A = 1 또는 B = 1 |
| ④ | F = (A + B)(B̅ + C) | (A = 1 또는 B = 1)이고 (B = 0 또는 C = 1) |
| ⑤ | F = A̅B + A̅ + AC = A̅ + C | A = 0 또는 C = 1 |
| ⑥ | F = ‾(A̅B + A̅CD + A̅BD̅) = ‾(A̅(B + CD)) = A + B̅(C̅ + D̅) | A = 1, 또는 B = 0이고 C · D 중 하나가 0 |

**10.** 논리회로 그리기 (각 항을 게이트로 그리고 합친다)

- ① F = BC̅ + AB + ACD: AND 3개(BC̅, AB, ACD) → 3입력 OR
- ② F = (A + B)(C + D)(A̅ + B + D): OR 3개 → 3입력 AND
- ③ F = (AB + A̅B̅)(CD̅ + C̅D): AND 4개, OR 2개(각각 XNOR, XOR 모양) → AND
- ④ F = A̅B̅ + AC + B̅C: AND 3개 → OR
- ⑤ F = AB + C(A + B): OR(A + B) → AND(C), AND(AB) → OR
- ⑥ F = WX̅(V + Y̅Z) + (W̅Y + V̅)‾(X + YZ): 앞단부터 Y̅Z, V + Y̅Z, WX̅(…), W̅Y, W̅Y + V̅, YZ, X + YZ의 NOR를 차례로 만들어 마지막 OR로 묶는다.

**11.** NAND 5개 회로의 타이밍도

- NAND(A, B) = ‾(AB), NAND(A, A) = A̅, NAND(B, B) = B̅, NAND(A̅, B̅) = A + B이다.
- F = ‾( ‾(AB) · (A + B) ) = ‾(A ⊕ B) = **A ⊙ B**이므로, A와 B가 **같은 구간에서 High**, 다른 구간에서 Low이다.

**12.** NOR 회로: NOR(A, A) = A̅, NOR(A̅, A) = ‾(A̅ + A) = 0, NOR(0, 0) = 1

- **F = 1**이다. NAND로 바꾸면 F = A + A̅ = ‾(A̅ · A) = NAND(A, NAND(A, A))로, NAND 게이트 2개로 만든다.

## 기출문제

| 번호 | 문제 요지 | 정답 | 풀이 |
|--:|---|:-:|---|
| 56 | OR → AND(D) | ③ | (A + B + C)D |
| 57 | AND 2개 → OR | ④ | AB + CD |
| 58 | AND와 NOT C → OR | ④ | AB + C̅ |
| 59 | NOR와 AND → OR | ③ | ‾(A + B) + AB |
| 60 | NAND 2개 → OR | ① | ‾(AB) + ‾(CD) |
| 61 | NAND-NAND | ④ | AB + CD |
| 62 | NOR(A, B) → AND(B) | ④ | ‾(A + B) · B (= 0) |
| 63 | AND 3개 → OR 회로의 식 | ① | X = A̅B̅C + A̅BC̅ + AB̅ |
| 64 | NOT 2개, AND 2개, OR | ④ | AB̅ + A̅B |
| 65 | NAND 3개 → OR | ④ | ‾(AB · CD · EF) |
| 66 | NAND 출력을 A, B와 각각 AND → OR | ② | (AB)̅(A + B) |
| 67 | OR와 NAND → AND | ④ | (A + B)(A̅ + B̅) |
| 68 | NOT 2개 → NAND → NOT | ③ | A̅B̅ = NOR |
| 69 | 기능이 다른 것 | ① | 입력 부정 NAND는 OR, 나머지는 NOR |
| 70 | AND → NAND(C) | ② | ‾(AB) + C̅ |
| 71 | NAND(A, A) → NAND(·, A) | ③ | ‾(A̅ · A) = 1 |
| 72 | 입력 부정 NAND 2개 → AND | ④ | (A + B)(C + D) |
| 73 | 입력 부정 NAND → NOR → 입력 부정 AND | ③ | (A + B + C)D̅ |
| 74 | NOR 뒤에 NOR(인버터) | ② | OR |
| 75 | NAND 인버터 2개 → NAND | ① | A + B = OR |
| 76 | NOR와 NAND → NAND | ② | (A + B) + AB = A + B, OR |
| 77 | 2입력 OR를 NAND로 | ③ | NAND 인버터 2개 + NAND 1개 = 3개 |
| 78 | NOT 2개 → NAND | ② | A + B |
| 79 | NOR 인버터 2개 → NOR | ④ | ‾(A̅ + B̅) = AB, AND |
| 80 | NAND 인버터 → 입력 부정 OR | ① | X + Y |
| 81 | Y가 0이 되는 입력 | ① | 회로는 OR이므로 A = 0, B = 0 |
| 82 | NOT 2개 → OR | ② | A̅ + B̅ = NAND |
| 83 | NOT 2개 → OR → NOT | ② | ‾(A̅ + B̅) = AB |
| 84 | 등가 게이트 | ③ | A̅ + B = ‾(AB̅) |
| 85 | 등가가 성립하지 않는 것 | ② | 입력 부정 AND는 OR가 아니라 NOR이다. |
| 86 | OR(A, B) → AND(B) | ② | B(A + B) = B |
| 87 | NOR 2개 → NOR | ④ | A + B |
| 88 | AB + ‾(A̅B̅) | ② | A + B |
| 89 | NOR 2개 → NAND | ④ | (A + B) + (B + C̅) = A + B + C̅ |
| 90 | 출력이 다른 것 | ② | ①③④는 XOR, ②는 다르다. |
| 103 | X = AB + CD의 회로 | ① | NAND-NAND |
| 104 | F = ‾(ac) + ab̅로 잘못 설계한 것 | ③ | |
| 105 | ‾((A + B) · (A ⊕ B)) + ‾(A · B)의 게이트 | ④ | OR 2개, XOR 1개, NAND 2개 |

---

[🏠 6주차 학습 가이드](README.md) · [◀ 6-2. 불 대수 법칙](6-2-boolean-laws.md) · 다음: [6-4. 곱의 합 · 최소항과 합의 곱 · 최대항 ▶](6-4-sop-and-pos.md)
