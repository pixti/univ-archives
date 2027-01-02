# Week 14: 중앙처리장치 명령어 (CPU Instructions)

[🏠 컴퓨터구조](../README.md) · [◀ 13주차](../week13-io-devices/README.md) · **14주차** · 📑 [연습문제](practice.md) · [시험문제](exam-questions.md)

---

명령어의 형식과 실행 과정, 주소 지정 방식, 오퍼랜드 수에 따른 명령어, 병렬 처리 명령어를 정리한다. ★ 0주소 명령어의 스택 계산, 명령어 길이, 메모리 접근 횟수, 주소 지정 방식별 레지스터 값 추적이 출제 유형이다([연습문제](practice.md)).

### 학습 목표

- 고급 언어의 한 문장이 기계어로 바뀌어 실행되는 과정을 추적한다.
- CISC와 RISC를 비교한다.
- 주소 지정 방식별 유효 주소와 메모리 접근 횟수를 구한다.
- 0 · 1 · 2 · 3주소 명령어로 같은 식을 계산한다.
- 플린의 분류에 따라 병렬 처리를 구분한다.

---

## 1. 명령어와 프로그램

### 1.1 언어의 수준

![기계어 · 어셈블리어 · 고급언어의 관계](images/01-language-levels.svg)

![역어셈블 결과의 주소 · 기계어 · 명령어 대응표](images/02-disassembly-listing.svg)

| 언어 | 형태 | 번역기 |
|---|---|---|
| 기계어 | CPU를 직접 제어하는 2진 코드 | — |
| 어셈블리어 | 기계어와 대응하는 저수준 언어 | 어셈블러 |
| 고급 언어 | 사람이 이해하기 쉬운 언어 | 컴파일러, 인터프리터 |

### 1.2 프로그램의 메모리 배치

![주기억장치와 프로세스의 메모리 배치](images/03-process-memory-layout.svg)

프로그램은 주기억장치에서 **코드, 데이터, 힙, 스택** 영역으로 나뉜다.

---

## 2. 명령어의 실행 과정 ★

`C = A + B`를 16비트 CPU가 실행하는 과정이다.

![C = A + B의 기계어 변환과 기억장치 배치](images/04-instruction-encoding.svg)

| 어셈블리어 | 동작 | 기계어 |
|---|---|:-:|
| `LOAD R1 @A` | R1 ← M[A] | 0x1112 |
| `LOAD R2 @B` | R2 ← M[B] | 0x1214 |
| `ADD R1 R2 R3` | R3 ← R1 + R2 | 0x8123 |
| `STORE R3 @C` | M[C] ← R3 | 0x2316 |

> ⚠ **주의**: 교안 9쪽은 ADD의 연산 코드를 0100으로 적었으나, 0x8123이 되려면 **1000**이어야 한다. 0100이면 0x4123이다.

### 2.1 단계별 추적

![명령어 실행 전 CPU와 주기억장치의 상태](images/05-cpu-initial-state.svg)

![C = A + B 실행 추적표](images/10-trace-summary.svg)

![LOAD R1 @A의 인출 · 해독 · 실행 과정](images/06-trace-load-r1.svg)

![LOAD R2 @B의 인출 · 해독 · 실행 과정](images/07-trace-load-r2.svg)

![ADD R1 R2 R3의 인출 · 해독 · 실행 과정](images/08-trace-add.svg)

![STORE R3 @C의 인출 · 해독 · 실행 과정](images/09-trace-store.svg)

모든 명령어는 **인출 → 해독 → 실행**을 반복한다.

1. **인출**: PC → MAR, M[MAR] → MBR → IR, PC는 다음 명령어의 주소로 증가한다. 16비트 명령어이므로 주소는 2씩 늘어난다.
2. **해독**: CU가 IR의 연산 코드와 오퍼랜드를 해석한다.
3. **실행**: 데이터를 옮기거나 ALU가 연산한다.

> ⚡ 명령어를 하나 실행할 때마다 PC는 0x02 → 0x04 → 0x06 → 0x08 → 0x0A로 바뀐다. 인출이 끝난 시점의 PC는 항상 **다음** 명령어를 가리킨다.

---

## 3. 명령어 집합

![명령어 집합이 다른 CPU의 실행 불가 관계](images/11-isa-incompatibility.svg)

![명령어 집합의 설계 고려 사항](images/12-instruction-set-design.svg)

**명령어 집합**(Instruction Set)은 CPU가 수행할 동작을 정의한 2진 코드의 모음이다. CPU마다 다르므로 x86용 윈도우 프로그램은 ARM 기반 안드로이드에서 바로 실행되지 않는다.

**설계 고려 사항**: 연산 종류, 데이터 형태, 명령어 형식, 주소 지정 방식

### 3.1 명령어 형식

![명령어의 구성과 연산코드의 종류](images/13-instruction-format.svg)

- **연산 코드**(Op code): 수행할 연산. 연산 명령, 제어 명령, 전송 명령으로 나뉜다.
- **오퍼랜드**(Operand): 연산에 필요한 데이터 또는 그 위치

### 3.2 명령어 길이

![고정 길이와 가변 길이 명령어의 비교](images/14-fixed-vs-variable-length.svg)

![인텔 8086의 내부 구성](images/15-8086-die-structure.svg)

![인텔 8086의 1~6바이트 명령어 예](images/16-8086-variable-length.svg)

| | 고정 길이 | 가변 길이 |
|---|---|---|
| 해독 | 단순하고 빠르다 | 복잡하다 |
| 공간 | 불필요한 비트가 생긴다 | 효율적이다 |
| 예 | RISC (ARM) | CISC. 인텔 8086은 1 \~ 6바이트 |

> ⚡ **명령어 길이 계산**: 각 필드의 비트 수 = ⌈log₂(경우의 수)⌉를 구하여 더한다. 연산 32가지 → 5비트, 주소 지정 방식 2가지 → 1비트, 레지스터 4개 → 2비트, 기억장치 4KB → 12비트.

### 3.3 인텔 8086 명령어

![인텔 8086 명령어 집합의 분류](images/17-8086-instruction-map.svg)

| 분류 | 명령어 |
|---|---|
| 데이터 이동 | MOV, PUSH, POP, LDS, LES, LEA |
| 산술 연산 | ADD, SUB, MUL, DIV, INC, DEC |
| 논리 연산 | AND, OR, XOR, NOT |
| 회전 | ROL, ROR, RCL, RCR |
| 시프트 | SHL, SHR |
| 흐름 제어 | JMP, CALL, RET, JE/JZ, LOOP, INT |
| 플래그 · 제어 | CLC, STC, CLI, STI, HLT, WAIT, LOCK |
| 문자열 | MOVS, CMPS, LODS, STOS |

![8086 데이터 이동 명령어와 스택의 동작](images/18-8086-data-transfer.svg)

![8086 산술 연산과 논리 연산 명령어](images/19-8086-arithmetic-logic.svg)

![8086 회전 연산과 시프트 연산](images/20-8086-rotate-shift.svg)

![8086 흐름 제어 명령어의 동작](images/21-8086-branch.svg)

![8086 플래그 변경 · 프로세서 제어 · 문자열 명령어](images/22-8086-flag-control-string.svg)

---

## 4. CISC와 RISC ★

![CISC와 RISC의 곱셈 수행 방식](images/23-cisc-vs-risc-multiply.svg)

![CISC와 RISC의 비교표](images/24-cisc-risc-comparison.svg)

| | CISC (Complex) | RISC (Reduced) |
|---|---|---|
| 명령어의 수 | 많다 | 적다 |
| 명령어 해석 | 복잡하고 오래 걸린다 | 단순하고 빠르다 |
| 명령어 길이 | **가변** | **고정** |
| 주소 지정 방식 | 다양하다 | 적다 |
| 명령어 사이클 | 여러 클록 | 짧은 클록 |
| 파이프라이닝 | 어렵다 | **쉽다** |
| 프로그램 길이 | **짧다** | 길다 |
| 예 | 인텔, AMD | ARM, 매킨토시 |

---

## 5. 주소 지정 방식 ★

![인텔 프로세서의 주소 크기와 데이터 크기](images/25-intel-address-data-size.svg)

![주소지정방식 7가지의 구조](images/26-addressing-modes-overview.svg)

![주소지정방식별 유효주소와 데이터 계산 예](images/37-addressing-numeric-example.svg)

**유효 주소**(EA, Effective Address)는 데이터가 실제로 저장된 위치이다. 짧은 명령어로 넓은 기억장치를 지정하기 위해 여러 방식을 쓴다. 괄호 ( )는 그 주소의 **내용**을 뜻한다.

![주소지정방식의 비교표](images/36-addressing-mode-summary.svg)

| 방식 | EA | 메모리 접근 (데이터) | 장점 | 단점 |
|---|:-:|:-:|---|---|
| **즉치** (Immediate) | 데이터 = A | **0** | 빠르다 | 데이터 크기가 제한된다 |
| **직접** (Direct) | A | **1** | 단순하다 | 주소 공간이 제한된다 |
| **간접** (Indirect) | (A) | **2** | 주소 공간이 넓다 | 메모리에 두 번 접근한다 |
| **레지스터** (Register) | R | **0** | 빠르고 명령어가 짧다 | 레지스터 수가 적다 |
| **레지스터 간접** | (R) | **1** | 주소 공간이 넓다 | 메모리에 한 번 접근한다 |
| **변위** (Displacement) | (R) + A | **1** | 유연하다 | 복잡하다 |
| **스택** (Stack) | 스택의 최상위 | 0 | 명령어가 짧다 | 쓸 수 있는 명령이 적다 |

> ⚠ **주의**: 메모리 접근 횟수에 **명령어 인출 1회**를 포함하는지 확인한다. 포함하면 즉치 1, 직접 2, 간접 3이다.

### 5.1 방식별 구조

![즉치 주소지정방식](images/27-immediate-addressing.svg)

![직접 주소지정방식](images/28-direct-addressing.svg)

![간접 주소지정방식](images/29-indirect-addressing.svg)

![레지스터 주소지정방식](images/30-register-addressing.svg)

![레지스터 간접 주소지정방식](images/31-register-indirect-addressing.svg)

![스택 주소지정방식](images/32-stack-addressing.svg)

![변위 주소지정방식](images/33-displacement-addressing.svg)

### 5.2 변위 주소 지정의 세 종류

![상대 · 인덱스 · 베이스 레지스터 주소지정방식](images/34-displacement-variants.svg)

![세그먼트의 주기억장치 배치](images/35-memory-segments.svg)

| 방식 | EA | 용도 |
|---|---|---|
| **상대** (Relative) | (PC) + A | 분기 명령어 |
| **인덱스** (Index) | (IX) + A | 배열을 차례로 처리 |
| **베이스 레지스터** (Base-Register) | (BR) + A | 세그먼트 안의 위치 지정, 프로그램 재배치 |

---

## 6. 오퍼랜드 수에 따른 명령어 ★

![오퍼랜드 필드 수에 따른 명령어 형식](images/38-operand-count-formats.svg)

`X = (A + B) × (C + D)`를 계산한다.

### 6.1 0주소 명령어

![0주소 명령어의 스택 연산](images/39-zero-address-stack.svg)

![오퍼랜드 필드 수의 증가에 따른 특징](images/43-operand-count-comparison.svg)

**스택**을 사용한다. 연산 명령(ADD, MUL)은 오퍼랜드 없이 스택의 맨 위 두 값을 꺼내 계산하고 결과를 다시 넣는다.

> ⚠ **빼는 순서**: SUB는 **나중에 꺼낸 값(아래) − 먼저 꺼낸 값(위)** 이다. 스택이 [18, 8]이면 18 − 8 = 10이다.

### 6.2 1주소 명령어

![1주소 명령어의 누산기 연산](images/40-one-address-accumulator.svg)

**누산기**(AC)를 사용한다. 중간 결과는 임시 위치 T에 저장한다.

### 6.3 2주소 명령어

![2주소 명령어의 연산](images/41-two-address-instructions.svg)

첫째 오퍼랜드가 피연산자이면서 결과를 저장하는 곳이다. 원래 값이 지워진다.

### 6.4 3주소 명령어

![3주소 명령어의 연산](images/42-three-address-instructions.svg)

결과를 저장할 곳을 따로 지정하므로 원래 값이 보존된다.

### 6.5 비교

| | 0주소 | 1주소 | 2주소 | 3주소 |
|---|:-:|:-:|:-:|:-:|
| 사용하는 곳 | 스택 | 누산기 | 레지스터, 메모리 | 레지스터, 메모리 |
| 명령어 수 | 8 | 7 | 6 | 3 |
| 명령어 하나의 길이 | 짧다 | → | → | 길다 |

오퍼랜드가 많을수록 **프로그램(명령어 수)은 짧아지지만**, 마이크로코드가 복잡해져 명령어 하나의 처리 시간이 길어진다.

---

## 7. 병렬 처리 명령어 ★

### 7.1 플린의 분류 (Flynn's Taxonomy)

![플린의 분류표](images/44-flynn-taxonomy.svg)

| | 명령어 하나 | 명령어 여럿 |
|---|---|---|
| **데이터 하나** | **SISD**: 직렬 컴퓨터 | **MISD**: 거의 쓰이지 않는다 |
| **데이터 여럿** | **SIMD**: 영상 처리, 행렬 연산 | **MIMD**: 대부분의 병렬 · 슈퍼컴퓨터 |

![SISD의 구조와 실행 순서](images/45-sisd.svg)

![SIMD의 구조와 실행 순서](images/46-simd.svg)

![스칼라 덧셈과 SIMD 덧셈](images/49-scalar-vs-simd-add.svg)

![MISD의 구조와 실행 순서](images/47-misd.svg)

![MIMD의 구조와 실행 순서](images/48-mimd.svg)

> ⚡ 앞의 두 글자는 명령어(Instruction), 뒤의 두 글자는 데이터(Data)이다. S는 하나, M은 여럿이다.

SIMT(Single Instruction, Multiple Thread)는 엔비디아가 GPU에 적용한 방식이다.

### 7.2 인텔의 SIMD 명령어

![인텔 x86 SIMD 명령어 집합의 발전](images/50-intel-simd-evolution.svg)

![MMX · SSE · AVX의 레지스터 크기와 동시 처리 개수](images/51-simd-register-widths.svg)

| 명령어 | 특징 |
|---|---|
| **MMX** (MultiMedia eXtension) | 1997년 펜티엄. 정수 연산, 64비트 |
| **SSE** (Streaming SIMD Extensions) | 1999년 펜티엄 III. 부동소수점 지원, 128비트 |
| **AVX** (Advanced Vector Extensions) | 256비트, 512비트 연산 |

> 📑 교안 끝의 시험문제와 답은 [시험문제](exam-questions.md)에 있다.

---

[🏠 컴퓨터구조](../README.md) · [◀ 13주차](../week13-io-devices/README.md) · **14주차** · 📑 [연습문제](practice.md) · [시험문제](exam-questions.md)
