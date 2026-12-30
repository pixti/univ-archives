# Week 9: 카르노 맵 응용과 게이트 변환 (Chapter 6.5\~6.8)

[🏠 논리회로](../README.md) · **9주차 학습 가이드** · 📑 [9-1](9-1-kmap-from-expressions.md) · [9-2](9-2-kmap-5-6-variables.md) · [9-3](9-3-nand-nor-conversion.md) · [9-4](9-4-xor-xnor-circuits.md)

[◀ 8-3. 무관항과 선택적 카르노 맵 (6.3 · 6.4)](../week08-karnaugh-map-basics/8-3-dont-care-kmap.md) · 다음: [9-1. 논리식의 카르노 맵 작성 (6.5) ▶](9-1-kmap-from-expressions.md)

교재 Chapter 6의 6.5\~6.8을 정리했다. 이미 일부 간소화된 논리식을 카르노 맵으로 옮기는 방법, 5 · 6변수 카르노 맵, SOP를 NAND만으로 · POS를 NOR만으로 구현하는 방법, XOR · XNOR의 카르노 맵과 여러 회로 표현을 다룬다.

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용 |
| ⚠ **주의** | 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 6.5 | [논리식의 카르노 맵 작성](9-1-kmap-from-expressions.md) | 빠진 변수를 채워 최소항으로 펼치기, 곱의 항을 바로 2ᵏ칸 묶음으로 표시하기, 맵 병합 후 간소화 |
| 6.6 | [5변수 · 6변수 카르노 맵](9-2-kmap-5-6-variables.md) | 4변수 맵 여러 장을 겹친 것으로 보기, A = 0 · 1 면, AB = 00 · 01 · 11 · 10 면, 단계별로 나누어 묶기 |
| 6.7 | [NAND와 NOR 게이트로의 변환](9-3-nand-nor-conversion.md) | 만능 게이트, 기본 게이트의 NAND · NOR 회로, 버블 이동, SOP → NAND-NAND, POS → NOR-NOR, 0을 묶어 POS 만들기 |
| 6.8 | [XOR와 XNOR 게이트](9-4-xor-xnor-circuits.md) | 체크무늬 카르노 맵, A ⊕ B ⊕ C ⊕ D, 2칸 묶음에서 XOR · XNOR 판별, XOR의 네 가지 회로 표현, NAND 4개 XOR, NOR 4개 XNOR |

## 핵심 정리

```mermaid
flowchart LR
    K["카르노 맵"] -- "1을 묶기" --> S["SOP<br/>AND-OR"]
    K -- "0을 묶기" --> P["POS<br/>OR-AND"]
    S -- "이중부정 + 드모르간" --> N1["NAND-NAND"]
    P -- "이중부정 + 드모르간" --> N2["NOR-NOR"]
```

- **논리식의 카르노 맵 작성**
  - 빠진 변수 X는 (X + X̅)를 곱해 최소항으로 펼친다.
  - 익숙해지면 없는 변수가 k개인 항을 바로 2ᵏ칸 묶음으로 표시한다.
- **5 · 6변수 카르노 맵**
  - 4변수 맵 2장(5변수) 또는 4장(6변수)을 같은 자리끼리 겹친 것으로 보고 묶는다.
  - 6변수의 면 순서도 00, 01, 11, 10이며 AB = 00과 10인 면도 이웃이다.
- **NAND · NOR 변환**
  - NAND와 NOR는 만능 게이트로, 이것만으로 모든 회로를 만든다.
  - 입력에 버블이 붙은 OR는 NAND, 입력에 버블이 붙은 AND는 NOR이다.
  - SOP(AND-OR)는 NAND-NAND로(단독 입력은 인버터/NAND 1개 추가), POS(OR-AND)는 NOR-NOR로 바로 바뀐다.
  - ⚠ **주의**: 카르노 맵에서 SOP는 **`1`을 묶어** 곱항의 합으로 쓰고, POS는 **`0`을 묶고 변수를 반전**(0이면 그대로 · 1이면 보수)해 합항의 곱으로 쓴다(또는 F̅를 SOP로 구한 뒤 드모르간 정리 적용).
- **XOR · XNOR**
  - XOR는 1이 홀수 개, XNOR는 짝수 개일 때 1이며 카르노 맵이 체크무늬라 묶이지 않는다.
  - 2칸 묶음에서 지워지지 않은 변수의 1의 개수가 홀수면 XOR, 짝수면 XNOR이다.
  - ![XOR = (A + B) · ‾(AB) = (A + B)(A̅ + B̅)](images/eq/0bebfd15a9.svg)이며, NAND 4개로 XOR, NOR 4개로 XNOR를 만든다.

---

[🏠 논리회로](../README.md) · **9주차 학습 가이드** · 📑 [9-1](9-1-kmap-from-expressions.md) · [9-2](9-2-kmap-5-6-variables.md) · [9-3](9-3-nand-nor-conversion.md) · [9-4](9-4-xor-xnor-circuits.md)

[◀ 8-3. 무관항과 선택적 카르노 맵 (6.3 · 6.4)](../week08-karnaugh-map-basics/8-3-dont-care-kmap.md) · 다음: [9-1. 논리식의 카르노 맵 작성 (6.5) ▶](9-1-kmap-from-expressions.md)
