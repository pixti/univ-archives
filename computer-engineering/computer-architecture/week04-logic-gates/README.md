# Week 04: 논리 게이트 (Logic Gates)

[🏠 컴퓨터구조](../README.md) · [◀ 3주차](../week03-data-representation-2/README.md) · **4주차** · 📑 [연습문제](practice.md) · [5주차 ▶](../week05-boolean-algebra/README.md)

---

논리 게이트의 기호 · 논리식 · 진리표와 집적회로의 분류를 정리한다. ★ 회로에서 출력값을 구하는 문제와 부울대수로 식을 간단히 하는 문제가 시험 범위이다([연습문제](practice.md)).

### 학습 목표

- 일곱 가지 게이트의 기호, 논리식, 진리표를 서로 바꾸어 나타낸다.
- NAND 또는 NOR만으로 다른 게이트를 구성한다.
- 집적도에 따라 집적회로를 분류한다.

---

## 1. 논리 게이트의 기초

**논리 게이트**는 하나 이상의 2진 입력을 받아 논리 연산의 결과를 출력하는 회로이다.

![기본 논리 게이트 7종의 기호와 논리식](images/01-logic-gate-overview.svg)

### 1.1 트랜지스터

게이트는 트랜지스터로 만든다. 트랜지스터는 작은 신호로 큰 전류를 켜고 끄는 스위치 역할을 한다.

![NPN · PNP 트랜지스터의 구조와 기호](images/02-bjt-structure.svg)

![도핑과 pn 접합의 고갈 영역](images/03-doping-pn-junction.svg)

![NPN 트랜지스터의 꺼짐과 켜짐](images/04-npn-transistor-operation.svg)

![PNP 트랜지스터의 순방향 · 역방향 접합](images/05-pnp-transistor-operation.svg)

- **N형 반도체**: 5가 원소(인)를 넣어 남는 **전자**가 전하를 나른다.
- **P형 반도체**: 3가 원소(붕소)를 넣어 생긴 **양공**이 전하를 나른다.
- 이처럼 불순물을 넣어 전기적 성질을 바꾸는 것을 **도핑**이라고 한다.

---

## 2. 집적회로 (IC)

여러 게이트를 한 칩에 집적한 회로이다.

![집적도에 따른 IC 분류표](images/06-ic-integration-scale.svg)

| 분류 | 소자 수 | 예 |
|---|---|---|
| SSI (Small) | 10개 이하 | AND, OR, NOT 게이트 |
| MSI (Medium) | 10 \~ 100 | 가산기, 디코더, 카운터, 플립플롭, 멀티플렉서 |
| LSI (Large) | 100 \~ 1,000 | 입출력 칩, 메모리, ALU |
| VLSI (Very-Large) | 1,000 \~ 10,000 | 프로세서, 대용량 메모리 |
| SLSI (Super-Large) | 10,000 \~ 100,000 | 마이크로프로세서, 마이크로컨트롤러 |
| ULSI (Ultra-Large) | 100만 이상 | CPU, GPU, FPGA |

**무어의 법칙**(Moore's Law): 반도체 칩에 집적되는 트랜지스터의 수가 약 2년마다 두 배로 늘어난다는 경험 법칙이다. 인텔의 공동 창립자 고든 무어가 제시하였다.

![무어의 법칙 로그 그래프](images/07-moores-law.svg)

![1980년과 2021년의 예측값과 실제 트랜지스터 수](images/08-moore-prediction-vs-actual.svg)

---

## 3. 논리 게이트 ★

### 3.1 한눈에 비교

| 게이트 | 논리식 | 출력이 1이 되는 조건 | IC |
|:-:|---|---|:-:|
| AND | Q = A·B | 입력이 **모두 1** | 7408 |
| OR | Q = A + B | 입력 중 **하나라도 1** | 7432 |
| NOT | Q = A' | 입력이 0 | 7404 |
| XOR | Q = A⊕B = A'B + AB' | 두 입력이 **다를 때** | 7486 |
| NAND | Q = (A·B)' | 입력 중 **하나라도 0** | 7400 |
| NOR | Q = (A + B)' | 입력이 **모두 0** | 7402 |
| XNOR | Q = (A⊕B)' = AB + A'B' | 두 입력이 **같을 때** | 74266 |

| A | B | AND | OR | XOR | NAND | NOR | XNOR |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 | 0 | 1 | 1 | 1 |
| 0 | 1 | 0 | 1 | 1 | 1 | 0 | 0 |
| 1 | 0 | 0 | 1 | 1 | 1 | 0 | 0 |
| 1 | 1 | 1 | 1 | 0 | 0 | 0 | 1 |

> ⚡ NAND, NOR, XNOR의 열은 AND, OR, XOR의 열을 뒤집으면 된다. 기호에서는 출력의 **작은 원**이 NOT을 뜻한다.
>
> ⚡ 입력이 셋 이상인 XOR는 **1의 개수가 홀수이면 1**이다.

논리값은 0과 1, False와 True, Low와 High로 나타내며 뜻은 같다.

### 3.2 AND

![AND 게이트의 기호 · 진리표 · IC · 트랜지스터 회로](images/09-and-gate.svg)

### 3.3 OR

![OR 게이트의 기호 · 진리표 · IC · 트랜지스터 회로](images/10-or-gate.svg)

### 3.4 NOT

![NOT 게이트의 기호 · 진리표 · IC · 트랜지스터 회로](images/11-not-gate.svg)

### 3.5 XOR

![XOR 게이트의 기호 · 진리표 · IC · CMOS 회로](images/12-xor-gate.svg)

![AND · OR · NOT으로 만든 XOR 회로](images/13-xor-gate-design.svg)

XOR는 A'B + AB'이므로 NOT 2개, AND 2개, OR 1개로 만들 수 있다.

### 3.6 NAND

![NAND 게이트의 기호 · 진리표 · IC · 트랜지스터 회로](images/14-nand-gate.svg)

### 3.7 NOR

![NOR 게이트의 기호 · 진리표 · IC · 트랜지스터 회로](images/15-nor-gate.svg)

### 3.8 XNOR

![XNOR 게이트의 기호 · 진리표 · IC · 구성 회로](images/16-xnor-gate.svg)

> ⚠ **주의**: 7402(NOR)는 핀 배치가 다른 IC와 다르다. 1번 핀이 입력이 아니라 **출력**이다.

---

## 4. 범용 논리 게이트 (Universal Gate)

**NAND**와 **NOR**는 각각 한 종류만으로 모든 논리 게이트를 만들 수 있다.

![NAND만으로 구성한 논리 게이트](images/17-nand-universal-gate.svg)

![NOR만으로 구성한 논리 게이트](images/18-nor-universal-gate.svg)

| 만들 게이트 | NAND만 사용 | 개수 | NOR만 사용 | 개수 |
|:-:|---|:-:|---|:-:|
| NOT | (A·A)' | 1 | (A+A)' | 1 |
| AND | ((A·B)')' | 2 | (A' + B')' | 3 |
| OR | (A'·B')' | 3 | ((A+B)')' | 2 |

> ⚡ 두 입력을 묶으면 NOT이 된다. 나머지는 드모르간의 법칙으로 유도한다.

---

> 💡 **참고**: 게이트의 전기적 특성과 NAND · NOR 변환은 [논리회로 과목](../../digital-logic/README.md)에서 자세히 다룬다.

---

[🏠 컴퓨터구조](../README.md) · [◀ 3주차](../week03-data-representation-2/README.md) · **4주차** · 📑 [연습문제](practice.md) · [5주차 ▶](../week05-boolean-algebra/README.md)
