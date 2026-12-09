# Week 4: 논리 게이트 (Chapter 4.1\~4.8)

[🏠 논리회로](../README.md) · **4주차 학습 가이드** · 📑 [4-1](4-1-logic-levels.md) · [4-2](4-2-basic-gates.md) · [4-3](4-3-universal-gates.md) · [4-4](4-4-exclusive-gates.md)

[◀ 3-3. 문자 코드 (3.3)](../week03-digital-codes/3-3-character-codes.md) · 다음: [4-1. 논리 레벨 (4.1) ▶](4-1-logic-levels.md)

교재 Chapter 4의 4.1\~4.8을 정리했다. 논리 레벨과 정논리 · 부논리, 그리고 NOT · 버퍼 · 3상태 버퍼 · AND · OR · NAND · NOR · XOR · XNOR 게이트의 진리표, 논리식, 회로 표현, IC 칩, 응용 예를 다룬다. 게이트의 전기적 특성(4.9)은 [5주차](../week05-gate-characteristics/README.md)에 있다.

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용 |
| ⚠ **주의** | 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 4.1 | [논리 레벨](4-1-logic-levels.md) | TTL · CMOS 논리 레벨, 트랜지스터 스위치, 기본 게이트와 조합 게이트, 정논리 · 부논리 |
| 4.2\~4.4 | [NOT · 버퍼 · AND · OR 게이트](4-2-basic-gates.md) | 인버터, 버퍼, 3상태 버퍼와 하이 임피던스, AND(논리곱) · OR(논리합)의 스위칭 · 트랜지스터 · 다이오드 회로, 3입력 게이트, 좌석 벨트 경보 · 침입 탐지, 마스크 연산 |
| 4.5\~4.6 | [NAND · NOR 게이트](4-3-universal-gates.md) | NAND · NOR 진리표와 회로, 3입력 NAND · NOR, 2입력 게이트로 다입력 게이트 만들기 |
| 4.7\~4.8 | [XOR · XNOR 게이트](4-4-exclusive-gates.md) | XOR = A̅B + AB̅, 홀수 검출, XNOR = A̅B̅ + AB, 3입력 XOR · XNOR 구성, AND · OR · XOR 비트 연산, 게이트 비교표 |

## 핵심 정리

```mermaid
flowchart LR
    B["기본 게이트"] --> NOT["NOT: A̅"]
    B --> AND["AND: AB"]
    B --> OR["OR: A + B"]
    AND --> NAND["NAND: (AB)̅"]
    OR --> NOR["NOR: (A + B)̅"]
    OR --> XOR["XOR: A̅B + AB̅"]
    XOR --> XNOR["XNOR: A̅B̅ + AB"]
```

- **논리 레벨**
  - TTL은 0\~0.8V가 0, 2.5\~5V가 1이고, CMOS는 0\~1.5V가 0, 3.5\~5V가 1이다.
  - 정논리는 High = 1, 부논리는 High = 0이며 보통 정논리를 쓴다.
- **NOT · 버퍼**
  - NOT(인버터)은 입력을 반전하고, 버퍼는 그대로 내보내며 지연 소자 역할을 한다.
  - 3상태 버퍼는 제어 단자가 비활성이면 출력이 하이 임피던스(연결이 끊긴 상태)이다.
- **AND · OR**
  - AND는 모두 1일 때만 1(직렬 스위치), OR는 하나라도 1이면 1(병렬 스위치)이다.
  - AND의 한 입력을 0으로 두면 출력은 항상 0, 1로 두면 다른 입력이 그대로 나온다.
  - OR의 한 입력을 1로 두면 출력은 항상 1, 0으로 두면 다른 입력이 그대로 나온다.
- **NAND · NOR**
  - NAND는 모두 1일 때만 0이고, NOR는 모두 0일 때만 1이다.
  - 3입력 NAND · NOR를 2입력 게이트로 만들 때는 첫 게이트를 AND · OR로 둔다.
- **XOR · XNOR**
  - XOR는 1이 홀수 개이면 1(2입력이면 다를 때 1)이고, XNOR는 짝수 개이면 1(같을 때 1)이다.
  - XOR의 한 입력을 1로 두면 다른 입력이 반전되어 나온다.
- **비트 연산**
  - AND는 비트 삭제(마스크), OR는 비트 삽입, XOR는 비교와 선택적 반전에 쓴다.

---

[🏠 논리회로](../README.md) · **4주차 학습 가이드** · 📑 [4-1](4-1-logic-levels.md) · [4-2](4-2-basic-gates.md) · [4-3](4-3-universal-gates.md) · [4-4](4-4-exclusive-gates.md)

[◀ 3-3. 문자 코드 (3.3)](../week03-digital-codes/3-3-character-codes.md) · 다음: [4-1. 논리 레벨 (4.1) ▶](4-1-logic-levels.md)
