# 8-2. 임계 구역 문제 해결 방법

[🏠 8주차 학습 가이드](README.md) · [◀ 8-1. 프로세스 간 통신과 동기화](8-1-ipc-synchronization.md) · 다음 주차: [9주차 물리 메모리 ▶](../week09-physical-memory/README.md)

---

## 0. 🧮 코드가 임계 구역 문제를 해결하는지 판단하는 방법

1. 공유 변수의 **초기값**을 확인한다.
2. P1과 P2가 같은 코드를 번갈아 실행한다고 보고(RR 스케줄링), **가장 나쁜 위치에서 타임아웃**이 발생한다고 가정한다. 보통 "조건을 검사한 직후, 잠금 변수를 바꾸기 직전"이 가장 위험하다.
3. 세 조건을 차례로 검사한다.

| 조건 | 깨지는 상황 |
|---|---|
| 상호 배제 | 두 프로세스가 **동시에** 임계 구역에 들어간다. |
| 한정 대기 | 두 프로세스가 서로를 기다리며 **둘 다 영원히** 못 들어간다(무한 대기). |
| 진행의 융통성 | 임계 구역이 **비어 있는데도** 순서 때문에 들어가지 못한다. |

---

## 1. 소프트웨어 해결 방법

추가적인 하드웨어 지원 없이 프로그램(알고리즘)으로 두 개 이상의 프로세스를 동기화한다. 아래 코드에서 `balance = balance + 100`이 임계 구역(CS)이다.

### 1.1 시도 1: 공유 변수 `lock` 1개 (bool) — 상호 배제 미충족

```c
bool lock = false;      // 전역(공유) 변수
int balance = 100;

void main()             // P1, P2 모두 같은 코드
{
    while (lock == true)
        ;               // 다른 프로세스가 사용 중이면 대기
                        // ① 여기서 Time out 발생
    lock = true;
    balance = balance + 100;    // cs
    lock = false;
}
```

| 순서 | 상황 |
|:-:|---|
| 1 | P1 실행: `lock`이 false라 `while`을 통과 |
| 2 | P1이 `lock = true`를 하기 **직전(①)에 타임아웃** |
| 3 | P2 실행: `lock`이 아직 false라 통과하여 `lock = true`, CS 진입 |
| 4 | P1 재개: 이미 `while`을 통과했으므로 그대로 CS 진입 |

- **P1과 P2가 동시에 CS 진입 → 상호 배제 조건 미충족 → 해결 불가**
- 원인: "검사(`while`)"와 "잠금(`lock = true`)" 사이에 끼어들 틈이 있다.

### 1.2 시도 2: 공유 변수 `lock1`, `lock2` 2개 — 한정 대기 미충족

먼저 자기 잠금을 건 뒤 상대 잠금을 검사한다.

```c
bool lock1 = false;
bool lock2 = false;
int balance = 100;
```

| P1 | P2 |
|---|---|
| `lock1 = true;` ← ① Time out | `lock2 = true;` ← ② Time out |
| `while (lock2 == true) ;` | `while (lock1 == true) ;` |
| `balance = balance + 100; // cs` | `balance = balance + 100; // cs` |
| `lock1 = false;` | `lock2 = false;` |

| 순서 | 상황 |
|:-:|---|
| 1 | P1이 `lock1 = true` 후 ①에서 타임아웃 |
| 2 | P2가 `lock2 = true` 후 ②에서 타임아웃(또는 `while`에서 대기) |
| 3 | P1은 `lock2`가 true라서, P2는 `lock1`이 true라서 **둘 다 영원히 대기** |

- 두 프로세스가 동시에 CS에 들어가는 일은 없으므로 **상호 배제 충족**
- 하지만 **P1과 P2 모두 진입 불가(무한 대기) → 한정 대기 조건 미충족 → 해결 불가**

### 1.3 시도 3: 공유 변수 `lock` 1개 (정수형 순서) — 진행의 융통성 미충족

`lock`에 들어갈 차례인 프로세스 번호를 저장한다.

```c
int lock = 1;           // 1이면 P1 차례, 2이면 P2 차례
int balance = 100;
```

| P1 | P2 |
|---|---|
| `while (lock == 2) ;` | `while (lock == 1) ;` |
| `balance = balance + 100; // cs` | `balance = balance + 100; // cs` |
| `lock = 2;` | `lock = 1;` |

| 상황 | 결과 |
|---|---|
| P1 → P2 순서로 실행 | 문제없음 |
| **P2만** 먼저 실행 | 현재 `lock = 1`이므로 P2는 **진행 불가**. P1이 실행된 뒤에야 P2가 진행 가능 |

- 한 번에 하나만 들어가므로 **상호 배제 충족**, 언젠가 P1이 실행되면 들어가므로 무한 대기는 아니어서 **한정 대기 충족**
- 하지만 **CS가 비어 있는데도** 차례가 아니라서 들어가지 못한다(반드시 P1 → P2 → P1 … 번갈아야 함) → **진행의 융통성 미충족 → 해결 불가**

| 시도 | 상호 배제 | 한정 대기 | 진행의 융통성 | 결과 |
|---|:-:|:-:|:-:|---|
| 1. bool `lock` 1개 | ✗ | - | - | 해결 불가 |
| 2. bool `lock1`, `lock2` | ○ | ✗ | - | 해결 불가 |
| 3. int `lock`(순서) | ○ | ○ | ✗ | 해결 불가 |
| Dekker, Peterson | ○ | ○ | ○ | **해결** |

### 1.4 데커 알고리즘 (Dekker's Algorithm)

- 가장 초기의 소프트웨어 기반 동기화 알고리즘이다. **2개 프로세스에만 적용 가능**하다.
- **플래그**(`lock1`, `lock2`: 들어가고 싶다는 표시)와 **`turn`**(누구 차례인지) 두 종류의 변수를 함께 쓴다.

```c
bool lock1 = false;     // 전역(공유) 변수
bool lock2 = false;
int turn = 1;
int balance = 100;

// P1                                  // P2
lock1 = true;          // ① Time out   lock2 = true;
while (lock2 == true) {                while (lock1 == true) {
    if (turn == 2) {                       if (turn == 1) {
        lock1 = false;                         lock2 = false;    // ② lock 해제
        while (turn == 2)                      while (turn == 1)
            ;                                      ;
        lock1 = true;                          lock2 = true;
    }                                      }
}                                      }
balance = balance + 100;  // cs        balance = balance + 100;  // cs
turn = 2;                              turn = 1;
lock1 = false;                         lock2 = false;
```

- P1이 ①에서 타임아웃되어 두 플래그가 모두 true가 되어도, **`turn`이 1이면 P2가 자기 플래그를 내려(②) 양보**하므로 P1이 들어간다. P1은 끝나면 `turn = 2`로 넘겨 준다.
- 두 플래그가 동시에 true가 되어 서로 영원히 기다리는 시도 2의 문제를 `turn` 변수로 해결했다.
- **바쁜 대기**(Busy Waiting): `while (turn == 2) ;`처럼 기다리는 동안에도 CPU를 계속 사용하며 조건을 검사한다.
- 결론: **2개 프로세스에 대해 임계 구역 문제를 해결**한다. 코드가 복잡하고 다중 프로세스로 확장하기 어렵다.

### 1.5 피터슨 알고리즘 (Peterson's Algorithm)

- 데커 알고리즘보다 뒤에 나온, 2개 프로세스 동기화를 위한 **간단하고 효율적인** 알고리즘이다. 마찬가지로 플래그와 `turn`을 쓴다.
- 진입 조건: **상대방 플래그가 꺼져 있거나, `turn`이 내 차례**이면 들어간다.

```c
bool lock1 = false;     // 전역(공유) 변수
bool lock2 = false;
int turn = 1;
int balance = 100;

// P1                                       // P2
lock1 = true;                               lock2 = true;
turn = 2;           // ① Time out           turn = 1;           // ② Time out
while (lock2 == true && turn == 2)          while (lock1 == true && turn == 1)
    ;                                           ;
balance = balance + 100;   // cs            balance = balance + 100;   // cs
lock1 = false;                              lock2 = false;
```

- 핵심: 들어가고 싶다고 표시한 뒤 **`turn`을 상대방에게 양보**한다. 둘이 동시에 양보하면 **나중에 `turn`을 쓴 쪽의 양보가 남는다**.
- P1이 ①에서 타임아웃되고 P2가 실행되면 P2가 `turn = 1`로 바꾸므로, P1의 `while` 조건(`turn == 2`)이 거짓이 되어 P1이 들어간다. P2는 `lock1 == true && turn == 1`이 참이라 기다리다가, P1이 `lock1 = false`로 나오면 들어간다.
- 결론: **상호 배제, 진행 조건, 한정 대기를 모두 만족**하여 임계 구역 문제를 해결한다. 현재는 **2개 프로세스에만 적용 가능**하며, 3개 이상으로 일반화하는 논의가 진행 중이다.

---

## 2. 하드웨어 해결 방법

특수한 CPU 명령어로 상호 배제를 보장한다. 소프트웨어 방법보다 효율적이다.

| 원리 | 설명 |
|---|---|
| **원자적 연산**(Atomic Operation) | 한 명령의 실행 중에는 다른 명령이 끼어들 수 없다. 모두 실행되거나 전혀 실행되지 않는다. |
| **중단 불가능한 명령어** | 실행 중에 인터럽트나 타임아웃으로 방해할 수 없다. |
| **메모리 잠금** | 공유 데이터 접근을 위해 메모리를 잠근다. |

### 2.1 Test-and-Set (TAS)

플래그 변수를 **확인하고 동시에 설정**하는 원자적 명령이다.

```c
bool test_and_set(bool *flag) {   // 원자적 명령 (중간에 Time out 불가능)
    bool old = *flag;
    *flag = true;                 // 플래그 설정
    return old;                   // 기존 값을 반환
}

extern bool lock;
void main()
{
    while (test_and_set(&lock))   // 임계 구역 보호
        ;                         // 대기
    // 임계 구역
    lock = false;                 // 임계 구역 나옴
}
```

| `lock`의 값 | `test_and_set` 동작 | 결과 |
|---|---|---|
| **false**(아무도 없음) | `lock = true`로 만들고 **false 반환** | `while` 탈출 → **CS 진입** |
| **true**(누군가 사용 중) | `lock = true` 유지, **true 반환** | `while` 반복 → **대기** |

- 시도 1의 문제(검사와 잠금 사이의 틈)를 **검사와 잠금을 한 명령으로 묶어** 해결했다. → **임계 구역 문제 해결**
- 단점: 기다리는 동안 CPU를 계속 사용하는 **스핀락**(Spin-lock) 문제가 생긴다.
- **Compare-and-Swap**(CAS): 값을 비교하여 같으면 교환하는 원자적 명령으로, 같은 목적으로 쓰인다.

---

## 3. 운영체제 해결 방법

운영체제는 하드웨어와 소프트웨어를 통합하여 프로세스 · 스레드 간의 상호 배제를 보장하고, 교착 상태 · 기아 · 우선순위 역전을 방지하는 동기화 도구를 제공한다.

### 3.1 뮤텍스 (Mutex, MUTual EXclusion)

- 상호 배제를 보장하는 동기화 도구로, **한 번에 하나의** 프로세스(스레드)만 임계 구역에 들어가게 한다.
- 진입 전에 **잠금**(`lock()`)을 요청하고, 성공하면 들어가며 실패하면 대기한다. 나올 때 **해제**(`unlock()`)한다.
- 간단하고 효율적이지만, 동시에 들어갈 수 있는 개수를 조절할 수 없다(단일 임계 구역 보호).

```python
import threading

balance = 100
balance_lock = threading.Lock()

def deposit(amount):
    global balance
    with balance_lock:          # lock() — 다른 쪽이 잠갔으면 대기
        balance += amount       # 임계 구역
                                # 블록을 나오면 자동으로 unlock()
def withdraw(amount):
    global balance
    with balance_lock:          # 같은 잠금 변수를 사용
        balance -= amount
```

- 입금과 출금이 모두 `balance`를 건드리므로 **같은 잠금 변수**로 보호한다.

### 3.2 세마포어 (Semaphore)

- 임계 구역에 동시에 진입할 수 있는 **프로세스의 수를 제한**한다. 카운터를 사용한다.

| 연산 | 의미 |
|---|---|
| `Semaphore(n)` | 자원 수 n개 — **동시 접근 n개 가능** |
| `P()` | **잠금 수행**(진입 전 호출). 카운터 감소 |
| `V()` | **잠금 해제**(종료 후 호출). 카운터 증가 |

- `P()`, `V()`는 **원자적 함수**이다.
- 카운터가 양수이면 진입하고, 0이면 대기한다.
- **이진 세마포어**(Binary): 값이 0 또는 1 → 한 번에 하나(뮤텍스와 비슷), **계수 세마포어**(Counting): 값이 여러 개

```c
int RS = 2;              // 자원 수 2개
void main()
{
    P(RS);               // P() 호출 후 임계 구역 진입
    balance = balance + 100;   // cs
    V(RS);               // 임계 구역 종료 후 V() 호출
}
```

| 구현 | `P(S)` | `V(S)` |
|---|---|---|
| **바쁜 대기** 활용 | `while (S <= 0) ;` 후 `S--` — 기다리는 동안 CPU 사용 | `S++` |
| **wait queue** 활용 | `S--` 후 `S < 0`이면 **대기 큐에 넣고 블록** — CPU를 쓰지 않음 | `S++` 후 기다리는 프로세스가 있으면(`S <= 0`) **대기 큐에서 하나를 깨움**(wake up) |

- 단점: **개발자 실수 가능성**
  - `P()` 또는 `V()` 호출 누락
  - `P()`와 `V()` 호출 순서가 바뀜
  - `P()`만 2번 호출하는 등의 오류

### 3.3 모니터 (Monitor)

- 세마포어의 `P()`, `V()`를 개발자에게 맡겨 생기는 실수를 막기 위한 **고급 동기화 메커니즘**이다. 언어 수준에서 지원한다.
- **공유 자원을 내부로 숨기고 인터페이스(함수)만 제공**한다. 모니터 안의 함수는 한 번에 하나의 프로세스만 실행할 수 있어 **자동으로 상호 배제**가 보장된다.
- 내부에서 **조건 변수**(condition variable)의 `wait()`, `signal()`로 대기와 깨움을 처리한다.

```c
monitor account_balance
{
private:
    int balance = 100;      // shared data (외부에서 직접 접근 불가)
    bool busy = false;
    condition mon;          // condition variable
public:
    void increase(int amount)
    {
        if (busy == true)
            mon.wait();     // 누군가 사용 중이면 대기
        busy = true;
        balance += amount;
        busy = false;       // 사용 끝
        mon.signal();       // 기다리는 프로세스를 깨움
    }
}

// P1: increase(100);       // P2: increase(200);
```

- 프로세스는 `balance`를 직접 건드리지 않고 `increase()`만 호출하면 된다.
- 장점: 동기화 코드가 간단하고, 교착 상태 · 기아를 방지하기 쉽다. 단점: 언어 · 라이브러리에 의존한다.
- 작업이 끝나면 `busy = false`로 되돌린 뒤 `signal()`로 기다리던 프로세스를 깨워야 다음 프로세스가 들어올 수 있다.

- 💡 자바의 `synchronized`가 모니터 방식이다. 객체마다 lock(모니터)이 하나 있고, synchronized 블록에 먼저 들어간 쓰레드가 모니터를 가지며 나머지는 기다린다(융합프로젝트 [12-2 synchronized](../../convergence-project/week12-multithreading/12-2-thread-synchronization.md#3-synchronized)).

### 3.4 스핀락 (Spin-lock)

- 임계 구역 진입을 기다리는 동안 **CPU를 계속 사용하며**(바쁜 대기) 잠금이 풀렸는지 반복 확인한다. 대기 시간이 매우 짧을 때는 문맥 교환이 없어 유리하지만, 길어지면 CPU를 낭비한다.

---

## 연습문제

> 동기화 알고리즘은 기말고사 출제에서 제외한다고 안내되었다. 개념 확인용으로 풀어 본다.

**01.** 시도 1(공유 변수 `lock` 1개)이 상호 배제를 충족하지 못하는 이유를 쓰시오.

<details><summary>풀이</summary>

`while (lock == true)` 검사를 통과한 뒤 `lock = true`를 하기 직전에 타임아웃이 나면, 다른 프로세스도 `lock`이 아직 false라 검사를 통과한다. "검사"와 "잠금" 사이에 끼어들 틈이 있어 두 프로세스가 동시에 임계 구역에 들어간다([1.1](#11-시도-1-공유-변수-lock-1개-bool--상호-배제-미충족)).

</details>

**02.** 시도 3(차례 번호 `lock`)에서 P2가 임계 구역에 들어갈 생각이 없는데 P1이 두 번 연속 들어가려 하면 어떻게 되는가? 어떤 조건을 깨는가?

<details><summary>풀이</summary>

P1이 한 번 쓰고 나면 차례가 P2로 넘어가는데, P2가 들어가지 않으면 차례가 돌아오지 않아 P1은 비어 있는 임계 구역에 들어가지 못한다. 한 프로세스가 다른 프로세스의 진행을 방해하므로 **진행의 융통성**을 깬다.

</details>

**03.** Test-and-Set 같은 하드웨어 해결 방법이 시도 1의 문제를 해결하는 원리는?

<details><summary>풀이</summary>

"값을 읽어 검사"하고 "true로 바꾸는" 일을 **원자적 명령어** 하나로 처리하므로, 중간에 타임아웃으로 끼어들 수 없다.

</details>

**04.** 뮤텍스와 세마포어의 차이를 쓰고, `Semaphore(3)`의 의미를 쓰시오.

<details><summary>풀이</summary>

- 뮤텍스는 한 번에 **하나만** 들어가게 하고(lock / unlock), 세마포어는 카운터로 동시에 들어갈 수 있는 **개수를 제한**한다(P / V).
- `Semaphore(3)`은 자원이 3개라 **동시에 3개**까지 진입할 수 있다는 뜻이다.

</details>

**05.** 세마포어의 `P()`를 바쁜 대기로 구현할 때와 대기 큐로 구현할 때의 차이를 쓰시오.

<details><summary>풀이</summary>

- 바쁜 대기: `while (S <= 0) ;`로 기다리는 동안 CPU를 계속 쓴다(스핀락과 같음).
- 대기 큐: 진입할 수 없으면 대기 큐에 넣고 블록하여 CPU를 쓰지 않는다. `V()`가 대기 큐에서 하나를 깨운다.

</details>

**06.** 모니터가 세마포어의 단점을 어떻게 보완하는지 쓰시오.

<details><summary>풀이</summary>

세마포어는 개발자가 `P()`, `V()`를 빠뜨리거나 순서를 바꾸는 실수를 할 수 있다. 모니터는 공유 자원을 내부에 숨기고 함수만 제공하며, 모니터 함수는 한 번에 하나만 실행되므로 **상호 배제가 자동으로** 보장된다([3.3 모니터](#33-모니터-monitor)).

</details>

**07.** 스핀락이 유리한 경우와 불리한 경우를 쓰시오.

<details><summary>풀이</summary>

- 유리: 기다리는 시간이 매우 짧을 때(문맥 교환을 하지 않으므로)
- 불리: 기다림이 길어질 때(CPU를 계속 쓰며 낭비)

</details>

---

[🏠 8주차 학습 가이드](README.md) · [◀ 8-1. 프로세스 간 통신과 동기화](8-1-ipc-synchronization.md) · 다음 주차: [9주차 물리 메모리 ▶](../week09-physical-memory/README.md)
