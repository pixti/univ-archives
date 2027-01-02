# Week 07: 중앙처리장치 (CPU)

[🏠 컴퓨터구조](../README.md) · [◀ 6주차](../week06-logic-circuits/README.md) · **7주차** · 📑 [객관식 16문제와 시험문제](practice.md) · [9주차 ▶](../week09-main-memory/README.md)

---

CPU의 구조와 명령어 처리 과정을 정리한다. 중간고사의 마지막 범위이며, ★ [객관식 16문제](practice.md)가 출제 유형으로 제시되었다.

### 학습 목표

- 폰 노이만 구조와 하버드 구조를 비교한다.
- ALU, 레지스터, 내부 버스의 역할을 설명한다.
- 명령어 사이클을 마이크로연산 수준에서 추적한다.
- 파이프라인 해저드의 종류와 엔디언을 구분한다.

---

## 1. 중앙처리장치의 개요

![폰 노이만 구조와 프로그램 내장 방식](images/01-von-neumann-architecture.svg)

CPU는 명령어를 해독하고 실행하는 장치로 **제어장치(CU) · 연산장치(ALU) · 레지스터**로 구성된다. 휴대전화용은 AP, 신경망 연산용은 NPU 또는 TPU라고 한다.

### 1.1 폰 노이만 구조와 프로그램 내장 방식 ★

- **폰 노이만 구조**(Von Neumann Architecture)는 **프로그램 내장 방식**(Stored Program Concept)이다. 명령어와 데이터를 모두 **주기억장치**에 저장하고, CPU가 이를 하나씩 읽어 처리한다.
- 명령어 실행 5단계: 인출 → 해독 → 실행 → 저장 → 라이트백
- **라이트백**(Write Back): 연산 결과가 다음 명령어의 입력으로 쓰이도록 결과를 레지스터에 다시 쓰는 단계이다.

### 1.2 구성 요소

![CPU 구성요소 표](images/02-cpu-components.svg)

![80386 다이의 기능 블록 배치](images/03-80386-die-floorplan.svg)

![CPU 내부 구조와 시스템 버스](images/09-cpu-internal-structure.svg)

CPU = ALU + CU + 레지스터 + 내부 버스 (+ 캐시)

### 1.3 CPU의 성능

![클럭 속도와 코어 수](images/04-clock-and-core.svg)

![CPU 제품 사양 비교표](images/05-cpu-spec-comparison.svg)

| 요소 | 의미 |
|---|---|
| **클록** | CPU의 모든 동작을 맞추는 일정한 주파수의 신호. 빠를수록 같은 시간에 더 많은 명령을 처리한다. |
| **코어** | CPU의 역할을 하는 블록. 2 듀얼, 4 쿼드, 6 헥사, 8 옥타, 10 데카 |
| 캐시 | 클수록 주기억장치 접근이 줄어든다. |

![MIPS와 FLOPS 비교](images/06-mips-and-flops.svg)

![2023년 11월 TOP500 상위 4대와 국가별 대수](images/07-top500-ranking.svg)

![TOP500의 한국 슈퍼컴퓨터](images/08-top500-korea.svg)

| 단위 | 뜻 | 특징 |
|---|---|---|
| **MIPS** | 1초에 실행하는 명령어 수 (100만 단위) | 명령어 종류를 구분하지 않아 신뢰도가 낮다. |
| **FLOPS** | 1초에 실행하는 부동소수점 연산 수 | 슈퍼컴퓨터의 성능 비교에 쓴다. |

---

## 2. 산술논리연산장치 (ALU)

![ALU의 입력과 출력](images/10-alu-inputs-outputs.svg)

ALU는 산술 연산(+, −, ×, ÷)과 논리 연산(AND, OR, NOT, XOR)을 수행하는 **조합논리회로**이다.

### 2.1 산술 연산 회로

![병렬 가산기 회로](images/11-parallel-adder.svg)

![병렬 감산기 회로](images/12-parallel-subtractor.svg)

![병렬 가감산기와 5 − 3 계산](images/13-parallel-adder-subtractor.svg)

뺄셈은 2의 보수를 더하여 처리한다. XOR가 1의 보수를 만들고 첫 올림수 입력 1이 +1을 담당한다([6주차](../week06-logic-circuits/README.md)).

### 2.2 논리 연산 회로와 ALU의 통합

![1비트 논리 연산기](images/14-logic-unit-1bit.svg)

![산술 · 논리 회로를 합친 ALU 한 단](images/15-alu-one-stage.svg)

![ALU 연산 선택표](images/16-alu-function-table.svg)

| S₂ S₁ S₀ | C_in = 0 | C_in = 1 |
|:-:|---|---|
| 000 | A (전송) | A + 1 (증가) |
| 001 | A + B (덧셈) | A + B + 1 |
| 010 | A + B' | **A + B' + 1 = A − B (뺄셈)** |
| 011 | A − 1 (감소) | A (전송) |
| 100 | A AND B | 무관 |
| 101 | A OR B | 무관 |
| 110 | A XOR B | 무관 |
| 111 | NOT A | 무관 |

> ⚡ S₂가 0이면 산술 연산, 1이면 논리 연산이다. 산술 연산에서 S₁S₀는 두 번째 피연산자를 0, B, B', 모두 1(= −1) 중에서 고르며, 여기에 C_in을 더한다.

![1비트 ALU 회로](images/17-one-bit-alu-circuit.svg)

![8비트 ALU 연결](images/18-eight-bit-alu.svg)

---

## 3. 레지스터

레지스터는 CPU 안에서 자료를 보관하는 **가장 빠른 기억장치**이며, 플립플롭으로 만든 **순차논리회로**이다.

![레지스터의 종류](images/19-register-types.svg)

### 3.1 특수 목적 레지스터 ★

![특수 목적 레지스터](images/20-special-purpose-registers.svg)

| 레지스터 | 저장하는 내용 |
|---|---|
| **PC** (Program Counter) | 다음에 실행할 명령어의 주소 |
| **IR** (Instruction Register) | 현재 실행 중인 명령어 |
| **MAR** (Memory Address Register) | 읽거나 쓸 주기억장치의 주소 |
| **MBR** (Memory Buffer Register) | 주기억장치에서 읽은 데이터 또는 쓸 데이터 |
| I/O AR | 입출력 모듈의 주소 |
| I/O BR | 입출력 모듈과 주고받는 데이터 |
| SP (Stack Pointer) | 스택의 최상위 위치 |
| 색인(Index) 레지스터 | 피연산자의 주소 계산에 쓰는 값 |

### 3.2 프로그램 상태 레지스터 (PSW)

연산 결과의 상태를 나타내는 플래그를 모은 레지스터이다.

![8086 프로그램 상태 워드와 플래그 표](images/21-psw-8086-flags.svg)

| 플래그 | 참이 되는 조건 |
|:-:|---|
| Z (Zero) | 결과가 0이다. |
| C (Carry) | **부호 없는** 연산의 결과가 비트 범위를 넘었다. |
| V, O (Overflow) | **부호 있는** 연산의 결과가 비트 범위를 넘었다. |
| N, S (Sign) | 결과가 음수이다. |
| A (Auxiliary Carry) | 하위 4비트에서 올림이 생겼다. BCD 연산에 쓴다. |
| P (Parity) | 결과에서 1의 개수가 짝수이다. |
| I (Interrupt) | 인터럽트 요구를 허용한다. |
| D (Direction) | 문자열 처리에서 주소를 감소시킨다. |
| T (Trap) | 명령을 하나 실행할 때마다 인터럽트를 일으킨다. 디버깅에 쓴다. |

> ⚠ **주의**: 캐리와 오버플로는 다르다. 8비트에서 52 + (−26)은 캐리가 생기지만 오버플로는 아니고, 82 + 46은 오버플로이지만 캐리는 없다.

### 3.3 시프트 레지스터

데이터의 입력과 출력이 직렬인지 병렬인지에 따라 나눈다.

![자리 이동 레지스터의 네 방식](images/22-shift-register-types.svg)

![SISO 회로와 추적표](images/23-siso-shift-register.svg)

![SIPO 회로와 추적표](images/24-sipo-shift-register.svg)

![PISO 회로와 추적표](images/25-piso-shift-register.svg)

![양방향 자리 이동 레지스터 회로](images/26-bidirectional-shift-register.svg)

![PIPO 회로](images/27-pipo-register.svg)

4비트를 처리할 때 필요한 클록 수는 다음과 같다.

| 방식 | 입력 | 출력 |
|---|:-:|:-:|
| SISO (직렬 입력, 직렬 출력) | 4 | 4 (마지막 입력이 끝난 시점부터) |
| SIPO (직렬 입력, 병렬 출력) | 4 | 1 |
| PISO (병렬 입력, 직렬 출력) | 1 | 4 |
| PIPO (병렬 입력, 병렬 출력) | 1 | 1 |

> ⚡ 직렬은 비트 수만큼, 병렬은 1클록이 걸린다. PISO의 Shift/Load' 신호는 1이면 이동, 0이면 적재이다.

### 3.4 비교 연산 회로

![1비트 비교 연산기 회로와 진리표](images/28-one-bit-comparator.svg)

![2비트 비교 연산기 회로와 진리표](images/29-two-bit-comparator.svg)

![4비트 크기 비교기 블록](images/30-four-bit-comparator-block.svg)

1비트 비교기에서 A > B는 A·B', A < B는 A'·B, A = B는 (A ⊕ B)'이다.

### 3.5 CPU 내부 버스

![CPU 내부 버스의 역할](images/31-internal-bus-transfers.svg)

- 데이터 버스와 제어 버스로 구성되며 ALU, 레지스터, CU 사이에서 데이터를 옮긴다.
- 외부의 시스템 버스와 직접 연결되지 않는다. **MAR과 MBR**이 둘 사이에서 속도 차이를 줄이는 버퍼 역할을 한다.

---

## 4. 명령어 사이클 (Instruction Cycle) ★

머신 사이클이라고도 한다. 명령어 하나를 처리하는 과정이다.

![명령어 사이클 3단계와 4단계](images/32-instruction-cycle-3-and-4-steps.svg)

![명령어 사이클의 2~5단계 구분](images/33-instruction-cycle-stages.svg)

| 구분 | 단계 |
|---|---|
| 2단계 | 인출(IF) → 실행(EX) |
| 3단계 | 인출(IF) → 해독(ID) → 실행(EX) |
| 4단계 | 인출(IF) → 해독(ID) → 실행(EX) → 저장(MEM · WB) |
| 5단계 | 인출(IF) → 해독(ID) → **피연산자 인출(OF)** → 실행(EX) → 저장(MEM · WB) |

### 4.1 단계별 동작

### 4.2 마이크로연산 ★

레지스터 사이의 전송 하나하나를 **마이크로연산**이라고 한다.

![인출 단계의 마이크로연산](images/34-fetch-micro-operations.svg)

**인출**: PC가 가리키는 명령어를 IR로 가져온다. 모든 명령어에 공통이다.

| 클록 | 마이크로연산 | 설명 |
|:-:|---|---|
| t₀ | MAR ← PC | 명령어의 주소를 주소 버스로 보낸다. |
| t₁ | MBR ← M[MAR], PC ← PC + 1 | 명령어를 데이터 버스로 읽고, PC를 증가시킨다. |
| t₂ | IR ← MBR | 명령어를 IR로 옮긴다. |

![LOAD R1 @A의 실행 마이크로연산](images/35-execute-load-micro-operations.svg)

**실행**: 명령어마다 다르다. `LOAD R1 @A`의 예는 다음과 같다.

| 클록 | 마이크로연산 | 설명 |
|:-:|---|---|
| t₀ | MAR ← IR(@A) | 명령어에 들어 있는 데이터 주소를 보낸다. |
| t₁ | MBR ← M[MAR] | 데이터를 읽는다. |
| t₂ | R1 ← MBR | 데이터를 레지스터로 옮긴다. |

> ⚡ 기억장치를 읽는 과정은 언제나 **주소 → MAR → 기억장치 → MBR → 목적지**이다. 주소의 출처(PC 또는 IR)와 목적지(IR 또는 레지스터)만 바뀐다.
>
> ⚠ **주의**: PC는 실행이 끝난 뒤가 아니라 **인출 단계**에서 증가한다.

---

## 5. 파이프라이닝 (Pipelining) ★

명령어의 각 단계를 겹쳐서 처리하여 단위 시간당 처리량을 높이는 기법이다.

![순차 실행과 파이프라인 비교](images/36-pipelining-vs-sequential.svg)

> ⚡ k단계 파이프라인에서 명령어 n개를 처리하면 **k + (n − 1)** 클록이 걸린다. 순차 처리는 k × n 클록이다. 5단계, 명령어 10개이면 14클록과 50클록이다. 명령어 하나의 실행 시간이 줄어드는 것은 아니다.

### 5.1 해저드 (Hazard)

파이프라인이 멈추는(stall) 상황이다.

![구조 해저드 간트 차트](images/37-structural-hazard.svg)

![데이터 해저드와 제어 해저드 간트 차트](images/38-data-and-control-hazard.svg)

| 종류 | 원인 | 예 |
|---|---|---|
| **구조 해저드** | 하드웨어 자원이 부족하다. | 앞 명령어의 EX가 1클록에 끝나지 않아 다음 명령어가 기다린다. |
| **데이터 해저드** | 앞 명령어의 **결과**가 아직 나오지 않았다. | ADD의 결과를 바로 다음 명령어가 사용한다. |
| **제어 해저드** | **분기** 결과가 나와야 다음 명령어가 정해진다. | 조건 분기 명령어 |

---

## 6. 엔디언 (Endianness) ★

한 워드를 이루는 바이트를 기억장치에 저장하는 순서이다. 0x12345678을 저장하면 다음과 같다.

![엔디언별 바이트 배치](images/39-endian-byte-order.svg)

![0x12345678의 저장과 이종 시스템 전송](images/40-endian-example-and-transfer.svg)

| 주소 | 0x00 | 0x01 | 0x02 | 0x03 | 사용 예 |
|---|:-:|:-:|:-:|:-:|---|
| **빅 엔디언** | 12 | 34 | 56 | 78 | PowerPC, SPARC, MIPS |
| **리틀 엔디언** | 78 | 56 | 34 | 12 | 인텔 x86 |

- **바이 엔디언**(Bi-Endian): 둘 중 하나를 선택할 수 있다. ARM이 해당한다.
- 엔디언이 다른 시스템끼리 데이터를 주고받을 때는 순서를 변환해야 한다.

> ⚡ **리틀 엔디언은 작은(끝자리) 바이트가 작은 주소**에 온다. 뒤집히는 단위는 비트나 16진수 한 자리가 아니라 **바이트(16진수 두 자리)** 이다.
>
> ⚠ **주의**: 교안 그림의 빅 엔디언 칸에는 `12 23 56 78`로 적혀 있으나 `12 34 56 78`이 맞다.

---

## 7. 하버드 구조 (Harvard Architecture)

![폰 노이만 구조와 하버드 구조](images/41-von-neumann-vs-harvard.svg)

| | 폰 노이만 구조 | 하버드 구조 |
|---|---|---|
| 기억장치 | 명령어와 데이터가 **같은** 기억장치 | 명령어와 데이터 기억장치를 **분리** |
| 버스 | 하나를 공유 | 각각 독립 |
| 특징 | 명령어와 데이터를 동시에 읽지 못해 **병목**이 생긴다. | 동시에 읽어 병목을 해소하지만 구조가 복잡하다. |

---

[🏠 컴퓨터구조](../README.md) · [◀ 6주차](../week06-logic-circuits/README.md) · **7주차** · 📑 [객관식 16문제와 시험문제](practice.md) · [9주차 ▶](../week09-main-memory/README.md)
