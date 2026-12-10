# 7. 프로세스 동기화 (임계 구역) 문제

[🏠 시험 대비 문제 풀이](README.md) · [◀ 6. RAID 문제](6-raid.md) · 다음: [8. 파일 시스템 문제 ▶](8-file-system.md)

---

> ⚠ 기말고사에서는 프로세스 후반부의 임계 구역 · 피터슨 같은 알고리즘 등 **동기화 관련 내용은 제외**한다고 안내되었다([14-3](../week14-file-system/14-3-file-system-raid-exercises.md#1--기말고사-출제-유형-수업-안내)).

## 개념 정리

### 용어

| 용어 | 의미 |
|---|---|
| **경쟁 조건**(Race Condition) | 여러 프로세스가 공유 자원에 동시에 접근하여, 실행 순서에 따라 결과가 달라지는 상황 |
| **임계 구역**(Critical Section, CS) | 공유 자원에 접근하는 코드 영역. 한 번에 하나의 프로세스만 실행해야 한다. |
| **바쁜 대기**(Busy Waiting) | `while`로 조건을 계속 검사하며 기다리는 것. 기다리는 동안 CPU를 쓴다. |
| **스핀락**(Spin-lock) | 바쁜 대기로 잠금이 풀리기를 기다리는 잠금 |
| **원자적 연산**(Atomic Operation) | 중간에 끼어들 수 없이 한 번에 실행되는 연산 |

### ★ 임계 구역 해결의 3가지 조건

| 조건 | 의미 | 깨지는 상황 |
|---|---|---|
| **상호 배제**(Mutual Exclusion) | 한 프로세스가 CS에 있으면 다른 프로세스는 들어갈 수 없다. | 두 프로세스가 **동시에** CS에 들어간다. |
| **한정 대기**(Bounded Waiting) | 어떤 프로세스도 무한히 기다리지 않는다. | 둘이 서로를 기다리며 **둘 다 영원히** 못 들어간다. |
| **진행의 융통성**(Progress) | CS가 비어 있으면 들어가려는 프로세스가 들어갈 수 있어야 한다. | CS가 **비어 있는데도** 순서 때문에 못 들어간다. |

### 판단 순서

1. 공유 변수의 **초기값**을 확인한다.
2. P1과 P2가 같은 코드를 번갈아 실행한다고 보고, **가장 나쁜 위치에서 타임아웃**이 발생한다고 가정한다. 보통 "조건을 검사한 직후, 잠금 변수를 바꾸기 직전"이 가장 위험하다.
3. 상호 배제 → 한정 대기 → 진행의 융통성 순으로 검사한다.

| 코드 | 상호 배제 | 한정 대기 | 진행의 융통성 | 결과 |
|---|:-:|:-:|:-:|---|
| 시도 1. bool `lock` 1개 | ✗ | - | - | 해결 불가 |
| 시도 2. bool `lock1`, `lock2` | ○ | ✗ | - | 해결 불가 |
| 시도 3. int `lock`(순서) | ○ | ○ | ✗ | 해결 불가 |
| 데커, 피터슨 | ○ | ○ | ○ | **해결**(2개 프로세스) |
| Test-and-Set | ○ | ○ | ○ | **해결**(스핀락 문제) |

---

## 문제 1. 공유 변수 `lock` 1개 (bool)

> 다음 코드를 P1, P2가 함께 실행한다. 이 코드는 임계 구역 문제를 해결하는가? 해결하지 못한다면 어떤 조건을 만족하지 못하는가?
>
> ```c
> bool lock = false;      // 전역(공유) 변수
> int balance = 100;
>
> void main()             // P1, P2 모두 같은 코드
> {
>     while (lock == true)
>         ;               // 다른 프로세스가 사용 중이면 대기
>     lock = true;
>     balance = balance + 100;    // cs
>     lock = false;
> }
> ```

### 풀이

`while`을 통과한 직후, `lock = true` 직전(①)에 타임아웃이 난다고 가정한다.

```mermaid
sequenceDiagram
    participant P1
    participant L as lock
    participant P2
    P1->>L: lock == true? (false → 통과)
    Note over P1: ① lock = true 직전 Time out
    P2->>L: lock == true? (false → 통과)
    P2->>L: lock = true
    Note over P2: CS 진입
    Note over P1: 재개: 이미 while을 통과했으므로 CS 진입
    Note over P1,P2: 두 프로세스가 동시에 CS 안
```

- **답: 해결 불가 — 상호 배제 조건 미충족**
- 원인: 검사(`while`)와 잠금(`lock = true`) 사이에 끼어들 틈이 있다.

---

## 문제 2. 공유 변수 `lock1`, `lock2` 2개

> 다음 코드는 임계 구역 문제를 해결하는가? 해결하지 못한다면 어떤 조건을 만족하지 못하는가?
>
> ```c
> bool lock1 = false;
> bool lock2 = false;
> int balance = 100;
> ```
>
> | P1 | P2 |
> |---|---|
> | `lock1 = true;` | `lock2 = true;` |
> | `while (lock2 == true) ;` | `while (lock1 == true) ;` |
> | `balance = balance + 100; // cs` | `balance = balance + 100; // cs` |
> | `lock1 = false;` | `lock2 = false;` |

### 풀이

| 순서 | 상황 |
|:-:|---|
| 1 | P1이 `lock1 = true` 직후 타임아웃 |
| 2 | P2가 `lock2 = true` 후 `while (lock1 == true)`에서 대기 |
| 3 | P1 재개: `lock2`가 true라 `while`에서 대기 |
| 4 | **둘 다 영원히 대기** |

- 동시에 들어가는 일은 없으므로 상호 배제는 충족한다.
- **답: 해결 불가 — 한정 대기 조건 미충족**(무한 대기)

---

## 문제 3. 공유 변수 `lock` 1개 (정수형 순서)

> 다음 코드는 임계 구역 문제를 해결하는가? 해결하지 못한다면 어떤 조건을 만족하지 못하는가?
>
> ```c
> int lock = 1;           // 1이면 P1 차례, 2이면 P2 차례
> int balance = 100;
> ```
>
> | P1 | P2 |
> |---|---|
> | `while (lock == 2) ;` | `while (lock == 1) ;` |
> | `balance = balance + 100; // cs` | `balance = balance + 100; // cs` |
> | `lock = 2;` | `lock = 1;` |

### 풀이

| 상황 | 결과 |
|---|---|
| P1 → P2 순서로 실행 | 문제없음 |
| **P2만** 먼저 실행 | `lock = 1`이므로 P2는 CS가 비어 있는데도 **들어가지 못한다**. P1이 한 번 실행된 뒤에야 가능 |

- 한 번에 하나만 들어가므로 상호 배제 충족, 언젠가 P1이 실행되면 들어가므로 한정 대기 충족
- **답: 해결 불가 — 진행의 융통성 조건 미충족**(반드시 P1 → P2 → P1 … 번갈아야 함)

---

## 문제 4. 데커 알고리즘

> 다음 코드에서 P1이 ①에서 타임아웃되었을 때의 동작을 설명하고, 임계 구역 문제를 해결하는지 판단하시오.
>
> ```c
> bool lock1 = false;  bool lock2 = false;  int turn = 1;
>
> // P1                                  // P2
> lock1 = true;          // ① Time out   lock2 = true;
> while (lock2 == true) {                while (lock1 == true) {
>     if (turn == 2) {                       if (turn == 1) {
>         lock1 = false;                         lock2 = false;
>         while (turn == 2) ;                    while (turn == 1) ;
>         lock1 = true;                          lock2 = true;
>     }                                      }
> }                                      }
> balance = balance + 100;  // cs        balance = balance + 100;  // cs
> turn = 2;                              turn = 1;
> lock1 = false;                         lock2 = false;
> ```

### 풀이

1. P1이 `lock1 = true` 후 타임아웃 → P2가 `lock2 = true`. 두 플래그가 모두 true(시도 2와 같은 상황)
2. P2: `lock1 == true`이고 `turn == 1`이므로 **자기 플래그를 내리고**(`lock2 = false`) `turn`이 바뀔 때까지 대기
3. P1 재개: `lock2 == false`이므로 CS 진입 → 끝나면 `turn = 2`, `lock1 = false`
4. P2: `turn == 2`가 되어 `lock2 = true`로 다시 올리고, `lock1 == false`이므로 CS 진입

- **답: 해결**(상호 배제 · 한정 대기 · 진행의 융통성 충족). `turn` 변수가 시도 2의 무한 대기를 없앤다.
- 한계: **2개 프로세스에만** 적용 가능, 코드가 복잡, 바쁜 대기

---

## 문제 5. 피터슨 알고리즘

> 다음 코드에서 P1이 ①에서 타임아웃된 뒤 P2가 실행될 때의 동작을 설명하고, 임계 구역 문제를 해결하는지 판단하시오.
>
> ```c
> bool lock1 = false;  bool lock2 = false;  int turn = 1;
>
> // P1                                       // P2
> lock1 = true;                               lock2 = true;
> turn = 2;           // ① Time out           turn = 1;
> while (lock2 == true && turn == 2) ;        while (lock1 == true && turn == 1) ;
> balance = balance + 100;   // cs            balance = balance + 100;   // cs
> lock1 = false;                              lock2 = false;
> ```

### 풀이

| 순서 | 상황 | lock1 | lock2 | turn |
|:-:|---|:-:|:-:|:-:|
| 1 | P1: `lock1 = true`, `turn = 2` 후 ①에서 타임아웃 | true | false | 2 |
| 2 | P2: `lock2 = true`, `turn = 1` | true | true | **1** |
| 3 | P2: `lock1 == true && turn == 1` → 참 → **대기** | | | |
| 4 | P1 재개: `lock2 == true && turn == 2` → `turn`이 1이므로 거짓 → **CS 진입** | | | |
| 5 | P1: `lock1 = false` | false | true | 1 |
| 6 | P2: 조건이 거짓이 되어 **CS 진입** | | | |

- 핵심: 둘이 동시에 양보하면 **나중에 `turn`을 쓴 쪽의 양보가 남는다**.
- **답: 해결**(세 조건 모두 충족). 2개 프로세스에만 적용 가능하다.

---

## 문제 6. Test-and-Set

> 다음 코드는 문제 1(bool `lock` 1개)의 문제를 어떻게 해결하는가? 남는 단점은 무엇인가?
>
> ```c
> bool test_and_set(bool *flag) {   // 원자적 명령
>     bool old = *flag;
>     *flag = true;
>     return old;
> }
> while (test_and_set(&lock)) ;     // 대기
> // 임계 구역
> lock = false;
> ```

### 풀이

| `lock`의 값 | `test_and_set` 동작 | 결과 |
|---|---|---|
| **false**(아무도 없음) | `lock = true`로 만들고 **false 반환** | `while` 탈출 → CS 진입 |
| **true**(사용 중) | `lock = true` 유지, **true 반환** | `while` 반복 → 대기 |

- 검사와 잠금을 **하나의 원자적 명령**으로 묶어, 그 사이에 타임아웃이 끼어들 틈을 없앴다 → **상호 배제 보장, 해결**
- 단점: 기다리는 동안 CPU를 계속 쓰는 **스핀락**(바쁜 대기)

---

[🏠 시험 대비 문제 풀이](README.md) · [◀ 6. RAID 문제](6-raid.md) · 다음: [8. 파일 시스템 문제 ▶](8-file-system.md)
