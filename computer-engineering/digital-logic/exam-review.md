# 논리회로 시험 대비 총정리

[🏠 논리회로](README.md)

---

논리회로(GA1003) 전 범위(**중간: 1\~6주차**, **기말: 8\~14주차**, **추가: extra**)의 핵심 공식, 진리표, 간소화 규칙, 대표 74xx IC 칩 번호, 플립플롭 특성표 · 특성방정식 · 여기표를 시험 직전에 한눈에 복습할 수 있도록 모은 요약 문서이다. 상세 개념과 1,200여 개 연습 · 기출문제는 각 주차 노트로 바로 이동해 확인한다.

## 1. 중간고사 핵심 요약 (1 \~ 6주차)

| 주차 | 단원 | 꼭 외울 공식 · 규칙 | 문제 바로가기 |
|:-:|---|---|---|
| 1 | 디지털 개요 · 파형 · ADC | 주기 $T = 1/f$, 듀티 사이클 $= (t_W / T) \times 100\%$. **SI**($10^3$: k, M, G) vs **IEC**($2^{10}$: Ki, Mi, Gi). ADC 3단계 = **표본화 → 양자화 → 부호화** (나이퀴스트 $f_s \ge 2 f_{\max}$) | [1주차](week01-digital-overview/README.md) |
| 2 | 수의 체계 · 보수 · 부동소수점 | $n$비트 **2의 보수** 범위: $-2^{n-1} \sim +2^{n-1}-1$ (0이 하나뿐, 1의 보수 + 1). 오버플로 판정: **같은 부호 더했는데 다른 부호**, 또는 MSB로의 캐리 $C_{n-1} \ne C_n$. IEEE 754 단정밀도(32비트) = 부호 1 + 지수 8(바이어스 127) + 가수 23 | [2주차](week02-number-systems/README.md) |
| 3 | 디지털 코드 | **BCD**(8421, 10진 1자리 = 4비트, 1010\~1111 무효), **3초과**(BCD+3, 자기보수), **그레이 코드**(인접 코드 1비트만 다름, 비가중치: $G_i = B_{i+1} \oplus B_i$). **해밍 코드**: 패리티 위치 $2^0, 2^1, 2^2, \dots$ (1비트 오류 검출 + **교정**) | [3주차](week03-digital-codes/README.md) |
| 4 | 논리 게이트 | **범용 게이트 = NAND, NOR** (단독으로 모든 논리 구현 가능). XOR($A \oplus B = A'B + AB'$: 다르면 1, 홀수 1 검출), XNOR($A \odot B = AB + A'B'$: 같으면 1, 일치 게이트). 3상태 버퍼 출력 = `0`, `1`, **High-Z(고임피던스)** | [4주차](week04-logic-gates/README.md) |
| 5 | 전기적 특성 · IC | 평균 전파 지연 $t_{pd} = (t_{PLH}+t_{PHL})/2$. 잡음 여유도: $V_{NH} = V_{OH} - V_{IH}$, $V_{NL} = V_{IL} - V_{OL}$. **팬-아웃** $= \min(\lfloor I_{OH}/I_{IH}\rfloor, \lfloor I_{OL}/I_{IL}\rfloor)$. TTL(고속, 소비전력↑) vs **CMOS**(초저전력, 잡음여유도↑, 정전기 주의) | [5주차](week05-gate-characteristics/README.md) |
| 6 | 불 대수 · SOP/POS | **드모르간**: $(A+B)' = A'B'$, $(AB)' = A'+B'$. **분배**: $A + BC = (A+B)(A+C)$. **흡수**: $A + AB = A$, $A + A'B = A + B$. **합의의 정리**: $AB + A'C + BC = AB + A'C$. SOP = 최소항($m$, 출력 1)의 합, POS = 최대항($M$, 출력 0)의 곱 | [6주차](week06-boolean-algebra/README.md) |

---

## 2. 기말고사 핵심 요약 (8 \~ 14주차)

### 2.1 카르노 맵과 게이트 변환 (8 \~ 9주차)

| 항목 | 핵심 규칙 | 바로가기 |
|---|---|---|
| 카르노 맵 배열 | 인접 칸은 **그레이 코드 순서** (`00 → 01 → 11 → 10`)로 1비트만 다르게 배치. 양 끝 행 · 열도 서로 인접 | [8-2](week08-karnaugh-map-basics/8-2-kmap-2-3-4-variables.md) |
| 묶음 규칙 | 크기는 **$2^k$개**(1, 2, 4, 8, 16)만 가능. 가능한 **크게**, 묶음 수는 **적게**, 필수 주항(EPI)부터 확보. **무관항(`X` / `d`)**은 묶음을 키울 때만 1(또는 POS에서 0)로 포함 | [8-3](week08-karnaugh-map-basics/8-3-dont-care-kmap.md) |
| NAND-NAND 변환 | **2단계 SOP(AND-OR) 회로의 모든 게이트를 NAND로 치환** (단독 입력은 인버터/NAND 1개 추가) | [9-3](week09-kmap-and-gate-conversion/9-3-nand-nor-conversion.md) |
| NOR-NOR 변환 | **2단계 POS(OR-AND) 회로의 모든 게이트를 NOR로 치환** | [9-3](week09-kmap-and-gate-conversion/9-3-nand-nor-conversion.md) |

### 2.2 조합논리회로와 대표 74xx IC 일람 (10 \~ 12주차)

| 회로 | 핵심 식 · 동작 | 대표 IC | 노트 |
|---|---|---|---|
| 반가산기 (HA) | $S = A \oplus B$, $C = AB$ | — | [10-1](week10-arithmetic-circuits/10-1-half-and-full-adders.md) |
| 전가산기 (FA) | $S = A \oplus B \oplus C_{in}$, $C_{out} = AB + C_{in}(A \oplus B)$ (반가산기 2개 + OR 1개) | **7483 / 74283** (4비트 병렬 가산기) | [10-1](week10-arithmetic-circuits/10-1-half-and-full-adders.md) · [10-2](week10-arithmetic-circuits/10-2-parallel-and-bcd-adders.md) |
| BCD 가산기 | 4비트 이진 합이 **9 초과($\ge 10$)** 또는 자리올림 $C_4=1$이면 **`+6` (`0110`) 보정** ($C_{out} = C_4 + S_3S_2 + S_3S_1$) | 7483 × 2 | [10-2](week10-arithmetic-circuits/10-2-parallel-and-bcd-adders.md) |
| 크기 비교기 | $A>B$, $A=B$, $A<B$ 출력, 종속(cascade) 입력으로 비트 확장 | **7485** (4비트 비교기) | [10-3](week10-arithmetic-circuits/10-3-comparators.md) |
| 디코더 ($n \to 2^n$) | $n$비트 입력에 해당하는 출력선 1개만 활성화. Active-Low 출력이면 최소항의 보수(NAND)로 함수 구현 | **74138**(3×8), **74154**(4×16), **7447**(BCD→7세그먼트) | [11-1](week11-decoders-and-encoders/11-1-decoders.md) · [11-2](week11-decoders-and-encoders/11-2-bcd-to-7segment.md) |
| 우선순위 인코더 | 여러 입력이 동시 활성화되면 **우선순위가 가장 높은 번호**를 이진 출력 | **74148**(8×3), **74147**(10×4 BCD) | [11-3](week11-decoders-and-encoders/11-3-encoders.md) |
| 멀티플렉서 (MUX) | $n$개 선택선으로 $2^n$개 입력 중 1개 선택. $n$변수 함수를 $2^{n-1}\times 1$ MUX로 구현 가능(마지막 변수를 $0, 1, D, D'$로 입력) | **74151**(8×1), **74153**(이중 4×1), **74157**(사중 2×1) | [12-1](week12-mux-and-code-circuits/12-1-multiplexers.md) |
| 패리티 발생 · 검출기 | XOR 트리 구조. 전체 1의 개수를 짝수/홀수로 맞춤 | **74280** (9비트 패리티 발생/검출) | [12-4](week12-mux-and-code-circuits/12-4-parity-generator-checker.md) |

### 2.3 래치와 플립플롭 총비교 (13 \~ 14주차) ★

> **래치 vs 플립플롭**: 래치는 **레벨(Enable High/Low)** 동안 투명하게 동작, 플립플롭은 **클록 에지(상승 ↑ / 하강 ↓)** 순간에만 출력이 바뀐다. **비동기 입력($\overline{PR}$, $\overline{CLR}$)**은 클록과 무관하게 즉시 출력 강제(`0`일 때 활성: $\overline{PR}=0 \Rightarrow Q=1$, $\overline{CLR}=0 \Rightarrow Q=0$, 둘 다 `0`은 금지).

| 플립플롭 | 입력 동작 요약 | 특성 방정식 $Q(t+1)$ | 여기표 ($Q \to Q^+$: `0→0`, `0→1`, `1→0`, `1→1`) | 노트 |
|---|---|---|---|---|
| **SR** | `00` 유지, `01` 리셋, `10` 세트, **`11` 금지(부정)** | $Q^+ = S + R'Q$ (단, $SR=0$) | `0X`, `10`, `01`, `X0` | [13-2](week13-latches-sr-d-flipflops/13-2-sr-flipflop.md) |
| **D** | 입력 `D`가 그대로 다음 출력 (지연 · 저장용) | $Q^+ = D$ | `0`, `1`, `0`, `1` | [13-3](week13-latches-sr-d-flipflops/13-3-d-flipflop.md) |
| **JK** | `00` 유지, `01` 리셋, `10` 세트, **`11` 토글($Q'$)** (SR 금지 해결) | $Q^+ = JQ' + K'Q$ | `0X`, `1X`, `X1`, `X0` | [14-1](week14-jk-t-flipflops-async/14-1-jk-flipflop.md) |
| **T** | `0` 유지, `1` 토글 (JK에서 $J=K=T$, 주파수 $1/2$ 분주) | $Q^+ = T \oplus Q = TQ' + T'Q$ | `0`, `1`, `1`, `0` | [14-2](week14-jk-t-flipflops-async/14-2-t-flipflop.md) |

- **플립플롭 변환 공식**:
  - JK → **D**: $J = D,\; K = D'$ (인버터 1개)
  - JK → **T**: $J = K = T$ (입력 묶기)
  - D → **T**: $D = T \oplus Q$ (XOR 1개)
- **주종형(Master-Slave) JK의 레이스(Race-around) 현상**: 레벨 트리거에서 $J=K=1$일 때 클록 펄스 폭이 전파 지연보다 길면 출력이 계속 반전 → **에지 트리거**로 해결!

---

## 3. 추가 범위 핵심 요약 (extra: Ch.8.7, 9 \~ 11)

| 단원 | 핵심 공식 · 요점 | 바로가기 |
|---|---|---|
| 플립플롭 타이밍 | 셋업 타임 $t_{su}$(에지 **전** 유지), 홀드 타임 $t_h$(에지 **후** 유지), 최대 클록 주파수 $f_{\max} = 1 / T_{\min}$ | [8-7](extra/8-7-flipflop-characteristics.md) |
| 동기 순서회로 | **무어(Moore)**: 출력 = 현재 상태만의 함수 / **밀리(Mealy)**: 출력 = 현재 상태 + 입력의 함수 | [Ch.09](extra/ch09-sequential-circuits/README.md) |
| 카운터 · 레지스터 | $n$비트 카운터 최대 모듈러스 $2^n$. 리플(비동기)은 지연 누적, 동기식은 공통 클록. **링 카운터**: $n$비트 → $n$상태 / **존슨 카운터**: $n$비트 → **$2n$상태** | [Ch.10](extra/ch10-counters-and-registers/README.md) |
| 메모리 · 확장 | 주소선 $k$개 · 데이터선 $m$개 → 용량 $2^k \times m$ 비트. **워드 길이 확장** = 칩 병렬 연결(주소 공유), **워드 수(주소) 확장** = 상위 주소선 + 디코더로 $\overline{CS}$ 선택 | [Ch.11](extra/ch11-memory/README.md) |

---

## 4. 시험 직전 함정 체크리스트

- [ ] **부호 없는 수 vs 2의 보수**: 같은 `1000`(4비트)도 부호 없으면 `8`, 2의 보수면 **`-8`**이다.
- [ ] **그레이 코드 변환**: 2진 → 그레이는 인접 비트끼리 XOR(MSB 유지), 그레이 → 2진은 **이전 구한 2진 비트**와 현재 그레이 비트를 XOR한다.
- [ ] **카르노 맵의 POS vs SOP**: SOP는 **`1`을 묶어** 곱항의 합, POS는 **`0`을 묶고 변수를 반전**해 합항의 곱으로 쓴다(또는 $F'$를 SOP로 구해 드모르간 적용).
- [ ] **NAND vs NOR Active-Low SR 래치**: NOR 래치는 `1` 활성(`S=R=1` 금지), **NAND 래치는 `0` 활성($\overline{S}=\overline{R}=0$ 금지)**이다.
- [ ] **클록 에지 화살표 확인**: 삼각형만 있으면 **상승 에지(↑)**, 삼각형 앞에 동그라미(버블)가 있으면 **하강 에지(↓)**에서만 출력이 바뀐다.
- [ ] **비동기 입력 우선순위**: $\overline{PR}$과 $\overline{CLR}$은 클록 · 동기 입력($J, K, D$)보다 **항상 우선**하며, 버블이 있으면 `0`일 때 동작한다.

---

[🏠 논리회로](README.md)
