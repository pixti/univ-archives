# 12-2. 쓰레드 동기화: 임계 영역 · synchronized · 동기화 범위

[🏠 12주차 학습 가이드](README.md) · [◀ 12-1. 쓰레드 기초](12-1-thread-basics.md) · 다음: [12-3. 멀티쓰레드 서버 ▶](12-3-multithreaded-servers.md)

---

📝 쓰레드에서는 **동기화가 제일 중요**하다. 쓰레드에는 독점 공간(Stack)과 공유 공간(Heap)이 있고, 공유 공간에서 생기는 문제의 해결책이 필요하다. 운영체제 수업에서 배운 **임계 영역**이 바로 이것이다.

## 1. 임계 영역과 동기화 문제

| 용어 | 뜻 |
|---|---|
| **임계 영역**(Critical Section) | 둘 이상의 쓰레드가 동시에 실행하면 문제를 일으키는 영역(코드) |
| **동기화 문제** | 여러 쓰레드가 공유 데이터를 액세스할 때 공유 데이터의 값을 정확히 예측할 수 없는 문제 |

어떤 데이터가 공유되는가? ([12-1 자바 메모리 구조](12-1-thread-basics.md#자바-메모리-구조))

| 영역 | 쓰레드 간 공유 | 동기화 문제 |
|---|---|---|
| Stack 영역 (지역 변수, 매개변수) | 공유 불가 | 없음 |
| Method 영역 (**static 변수**) | 모든 쓰레드 공유 | 발생 가능 |
| Heap 영역 (**`new`로 생성한 객체**) | 모든 쓰레드 공유 | 발생 가능 |

📝 Heap 영역에서 문제가 된다. 특히 `new`로 만든 것들이다. 하지만 `new`로 만든 객체가 모두 문제가 되는 것은 아니다. **한 객체를 2개 이상의 쓰레드(기능)가 같이 쓸 때** 문제가 된다. 하나만 접근하면 상관없지만, 누구는 삭제하고 누구는 저장하는 일을 같이 하면 문제가 생긴다. 예를 들어 데이터를 보내려고 하는데 동시에 그 데이터를 삭제해 버리면 문제가 생긴다. 그래서 코드를 읽어 보면 문제가 생길 수 있는지 판단할 수 있다.

### 한 줄짜리 코드도 끼어들 수 있다

공유 변수 `int money = 1000`에 쓰레드 1은 2000을 더하고, 쓰레드 2는 4000을 더한다.

```text
          쓰레드 1                              쓰레드 2
  ① read money into ECX              ① read money into ECX
  ② ECX = ECX + 2000                 ② ECX = ECX + 4000
  ③ write ECX into money             ③ write ECX into money
```

- `money = money + 2000`은 자바 코드로는 한 줄이지만, 실제 기계어로는 **읽기 → 더하기 → 저장** 세 단계이다.
- 문맥 교환(context switching)은 이 기계어 명령 단위로 일어날 수 있다.
  - 문맥 교환은 실행 중인 프로세스(쓰레드)의 레지스터 상태를 PCB에 저장하고 다른 것을 불러오는 일이다(운영체제 [4-2 문맥 교환](../../operating-systems/week04-process-thread/4-2-state-transition-context-switch.md#2-문맥-교환-context-switching)). `ECX`에 읽어 둔 값이 저장된 채 다른 쓰레드로 넘어가기 때문에 결과가 꼬인다.

| 실행 순서 | 결과 |
|---|---|
| 쓰레드 1의 ①②③ → 쓰레드 2의 ①②③ (차례대로) | 1000 + 2000 = 3000 → 3000 + 4000 = **7000** (정상) |
| 쓰레드 1 ① → 쓰레드 2 ①②③ → 쓰레드 1 ②③ | 쓰레드 1이 읽어 둔 1000에 2000을 더해 저장 → **3000** (4000이 사라짐) |
| 쓰레드 2 ① → 쓰레드 1 ①②③ → 쓰레드 2 ②③ | → **5000** (2000이 사라짐) |

📝 순차적으로 진행된다면 7000이지만, 동시에 진행된다면 3000, 5000, 7000 중 무엇이 될지 모른다. 슬라이드 그림의 번호(1 → 2 → 3) 순서대로 실행되면 값은 3000이 될 것이다.

### 해결 방법

- 공유 데이터를 접근하는 모든 쓰레드를 **한 줄로 세운다.**
- 한 쓰레드가 공유 데이터에 대한 작업을 끝낼 때까지 다른 쓰레드가 **대기**하도록 한다.

📝 운영체제에서 뮤텍스, 세마포어 등을 배웠을 것이다(운영체제 [8-2 운영체제 해결 방법](../../operating-systems/week08-process-synchronization/8-2-critical-section-solutions.md#31-뮤텍스-mutex-mutual-exclusion)). Java에서 제일 많이 쓰이는 것은 `synchronized`이다. 운영체제의 lock / unlock과 같다.

- 임계 영역(임계 구역)과 그 조건(상호 배제, 진행의 융통성, 한정 대기)은 운영체제 [8-1 임계 구역](../../operating-systems/week08-process-synchronization/8-1-ipc-synchronization.md#3-임계-구역-critical-section)에서 배운 그대로이다.

📝 내 코드에서 "이 영역은 같이 쓰면 문제가 될 부분이네" 하고 임계 영역을 찾는다. 이 부분을 **화장실**에 비유하면, 화장실 문을 잠그지 않으면 문제가 생길 여지가 있으니 들어가면서 **lock**을 건다. 나올 때는 풀고 나와야 한다(**unlock**). 문을 잠그면(lock) 다른 사람은 대기하게 되고, unlock하면 대기하던 사람이 들어간다. 뮤텍스, 세마포어도 이렇게 동작한다. 임계 영역의 시작에서 lock을 걸고 임계 영역의 끝에서 unlock을 하는데, 자바에서는 이것을 `synchronized`가 해 준다.

📝 세마포어에서는 화장실이 여러 칸 있으면? 입구가 여러 군데면 어디를 잠글래? 용도에 따라 2칸, 3칸을 동시에 쓴다면? 공유 자원이 2개 이상일 때, 1명은 손 씻는 칸을 점유한 채 화장실 칸에 가려고 하고 다른 1명은 화장실 칸을 점유한 채 손 씻는 칸에 가려고 하면 서로 영원히 기다리게 된다. 이것이 **데드락**(교착 상태)이다.

- 서로 자원을 하나씩 쥔 채 상대 자원을 기다리는 이 상황은 운영체제 [6-1 교착 상태](../../operating-systems/week06-deadlock/6-1-deadlock-concepts.md#2-교착-상태의-4가지-필요-조건-coffman-조건)의 4가지 조건(상호 배제, 점유와 대기, 비선점, 순환 대기)을 모두 만족한다. 여러 칸을 세어 관리하는 것이 [8-2 세마포어](../../operating-systems/week08-process-synchronization/8-2-critical-section-solutions.md#32-세마포어-semaphore)이다.

```mermaid
flowchart LR
    A["사람 A<br/>(손 씻는 칸 점유)"] -- "화장실 칸 기다림" --> R2["화장실 칸"]
    R2 -. "B가 점유 중" .-> B["사람 B<br/>(화장실 칸 점유)"]
    B -- "손 씻는 칸 기다림" --> R1["손 씻는 칸"]
    R1 -. "A가 점유 중" .-> A
```

---

## 2. 예제: 동기화하지 않은 출금 (ThreadNonSync)

잔액 1000원인 계좌 **하나**에서 두 쓰레드가 100 · 200 · 300원 중 하나를 골라 잔액이 0이 될 때까지 계속 출금한다.

```java
class Account {
    int balance = 1000;
    public void withdraw(int money) {
        if (balance >= money) {          // ① 잔액 확인
            try {
                Thread.sleep(1000);      //    (이 사이에 다른 쓰레드가 끼어든다)
            } catch (Exception e) {}
            balance -= money;            // ② 출금
        }
    }
}

class Withdraw implements Runnable {
    Account acc = new Account();         // Runnable 객체 1개 → t1, t2 가 같은 acc 를 공유
    public void run() {
        while (acc.balance > 0) {
            int money = (int) (Math.random() * 3 + 1) * 100;   // 100, 200, 300
            acc.withdraw(money);
            System.out.println("balance:" + acc.balance);
        }
    }
}

// main : Runnable r = new Withdraw();  new Thread(r).start();  new Thread(r).start();
```

**실제 실행 결과** (실행할 때마다 다르다)

```text
balance:700
balance:700
balance:600
balance:600
balance:500
balance:400
balance:100
balance:-100
balance:-200
```

- ★ 잔액(balance)이 **음수**가 된다. 한 쓰레드가 `if` 문의 조건식을 통과하고 출금하기 전에, 다른 쓰레드가 끼어들어 먼저 출금했기 때문이다. 예: 잔액 100원일 때 두 쓰레드가 모두 `100 >= 100`을 통과 → 둘 다 100원을 빼서 -100.
- 다른 실행에서는 `balance:700` 다음에 `balance:800`이 나오기도 했다. 잔액이 **늘어난** 것은 `balance -= money`(읽기 → 빼기 → 저장)가 겹쳐 한쪽 출금이 덮어써져 사라졌다는 뜻이다(위 1절의 money 예와 같은 현상). 매번 결과가 다르며 음수가 안 나오는 실행도 있다. 실제 4번 실행 결과 → [code/README](code/README.md#threadnonsync-동기화하지-않은-출금)

⚠ **주의:** 슬라이드 53쪽 "ThreadSync.java"의 코드에도 클래스 이름이 `ThreadNonSync`로 남아 있다. 강의 코드 파일(`ThreadSync.java`)의 클래스 이름은 `ThreadSync`이다. 동기화하지 않은 버전(48쪽)은 강의 코드 폴더에 없어서 슬라이드를 보고 [`ThreadNonSync.java`](code/ThreadNonSync.java)로 만들었다.

---

## 3. synchronized

자바는 임계 영역을 지정하기 위해 `synchronized` 키워드를 제공한다.

- **한 쓰레드가 독점적으로 실행해야 하는 부분(동기화 코드)을 표시**하는 키워드이다.
- 하나의 쓰레드가 **Lock**을 얻어 일을 수행하고, Lock을 풀 때까지 다른 쓰레드들은 대기한다.
- 사용 범위: **메소드 전체** 또는 **코드 블록**
- synchronized 블록이 실행될 때 먼저 실행한 쓰레드가 **모니터**(monitor)를 소유한다. 모니터는 해당 객체를 독점적으로 사용할 수 있는 권한이다. 모니터를 소유한 쓰레드가 모니터를 내놓을 때까지 다른 쓰레드는 대기한다.
  - 모니터는 운영체제 [8-2 모니터](../../operating-systems/week08-process-synchronization/8-2-critical-section-solutions.md#33-모니터-monitor)에서 배운 동기화 도구이다. 공유 자원과 그 자원을 다루는 연산을 하나로 묶고, 한 번에 한 쓰레드만 들어가게 한다.

```mermaid
sequenceDiagram
    participant A as 쓰레드 A
    participant L as Lock (모니터)
    participant B as 쓰레드 B
    A->>L: t0 lock을 얻는다
    Note over A: t1~t3 synchronized method<br/>임계 영역 문장들 실행
    B->>L: t1 lock을 요청하지만 이미 사용 중 → 기다린다
    A->>L: t4 lock을 양보한다
    L->>B: t5 lock을 얻는다
    Note over B: t6~t8 임계 영역 문장들 실행
    B->>L: t9 lock을 양보한다
```

⚠ **주의:** synchronized를 많이 사용하면 대기하는 쓰레드가 많아져서 전체 성능이 떨어진다 → **synchronized 사용을 최소화**해야 한다.

### 사용 방법: 메소드 방식과 블록 방식

```java
// synchronized 메소드 : 메소드 전체가 임계 영역
synchronized void 메소드명(파라미터) {
    // 단 하나의 쓰레드만 실행 가능
}

// synchronized 블록 : 필요한 부분만 임계 영역
void 메소드명(파라미터) {
    // 여러 쓰레드 동시 실행 가능
    synchronized (this) {
        // 단 하나의 쓰레드만 실행 가능
    }
    // 여러 쓰레드 동시 실행 가능
}
```

| 방식 | Lock Object | 특징 |
|---|---|---|
| synchronized **메소드** | **암묵적으로 객체 자신 `this`** | 메소드가 시작하면 lock, 끝나면 unlock |
| synchronized **블록** | `synchronized(객체)`로 **명시적으로 설정** | 임계 영역을 좁힐 수 있어 성능 향상을 위해 **블록 방식을 선호** |

```java
synchronized void add() {               // synchronized 메소드
    int n = getCurrentSum();
    n += 10;
    setCurrentSum(n);
}

void execute() {                        // synchronized 블록
    // 다른 코드들 ...
    synchronized (this) {
        int n = getCurrentSum();
        n += 10;
        setCurrentSum(n);
    }
    // ... 다른 코드들
}
```

📝 메소드 앞에 쓰는 것은 "이 메소드 전체를 같이 쓰면 안 돼요"라는 뜻이다. 메소드가 시작하면 lock, 끝나면 unlock. 그런데 자물쇠로 잠근다면 **그 자물쇠가 무엇인지 식별**할 수 있어야 한다. 블록 방식의 `synchronized(객체이름)`은 "이 객체를 가지고 자물쇠를 쓸게요"라고 알려 주는 것이다.

### 예제: 동기화한 출금 (ThreadSync)

ThreadNonSync에서 `withdraw()`에 `synchronized`만 붙인다.

```java
public synchronized void withdraw(int money) {   // 메소드 방식
    if (balance >= money) {
        try { Thread.sleep(1000); } catch (Exception e) {}
        balance -= money;
    }
}

public void withdraw(int money) {                // 블록 방식 (같은 동작)
    synchronized (this) {
        if (balance >= money) {
            try { Thread.sleep(1000); } catch (Exception e) {}
            balance -= money;
        }
    }
}
```

**실제 실행 결과** (실행할 때마다 다르다)

```text
balance:900
balance:800
balance:700
balance:500
balance:400
balance:300
balance:0
balance:0
```

- 잔액 확인(`if`)과 출금(`balance -= money`)이 한 쓰레드에서 **끊기지 않고** 실행되므로 잔액이 음수가 되지 않고 계속 줄어들기만 한다. 4번 실행해 모두 `0`으로 끝났다(→ [code/README](code/README.md#threadsync-synchronized-메소드로-동기화한-출금)).
- 마지막에 `balance:0`이 두 번 나오는 것은 두 쓰레드가 각자 마지막 출금 뒤에 잔액을 출력하기 때문이다(출력문은 synchronized 밖).

| | ThreadNonSync (동기화 전) | ThreadSync (동기화 후) |
|---|---|---|
| `withdraw()` | 두 쓰레드가 동시에 실행 | 한 번에 한 쓰레드만 실행 |
| 최종 잔액 | 실행마다 다름, **음수** 가능 | 항상 0 |
| 실행 시간 | 짧다 (sleep이 겹침) | 길다 (sleep도 한 줄로 서서 함) |

---

## 4. 쓰레드 동기화 범위

★ **객체 하나당 하나의 동기화(lock)를 제공한다.** 서로 **공유하는 객체에 대해서만** 동기화 문제가 생기고, 동기화도 그 객체 단위로 된다.

```java
Object obj = new SomeClass();
synchronized (obj) {
    // something...
}
```

- synchronized에 진입한 쓰레드는 객체 `obj`에 대한 소유권을 가지고, 다른 쓰레드는 `obj`에 대해 대기한다.
- `synchronized(obj)`는 `obj` 객체에 대한 소유권을 가진다.
- `synchronized(this)`는 **현재 객체(this)** 에 대한 소유권을 가진다.

⚠ **주의:** 슬라이드 55쪽은 "Synchronized(this)는 현재 클래스 전체에 대한 소유권 가짐"이라고 적었지만, `this`는 **지금 메소드를 실행하고 있는 객체 하나**이다. 같은 클래스라도 객체가 다르면 lock도 다르다(아래 [객체 2개](#쓰레드-2개-객체-1개-vs-객체-2개) 예). 클래스 전체에 하나뿐인 lock이 필요하면 `synchronized(MyClass.class)` 또는 `static synchronized` 메소드를 쓴다.

📝 `synchronized(객체이름)` 하나가 **화장실 1칸**을 의미한다. 코드상 물리적으로 떨어져 있어도 같은 이름이 여러 번 나오면 화장실 1칸이고, 다른 이름이 2개 있으면 화장실 2칸이다.

### 잠금 객체가 몇 개인가 (MyClass 예)

`log.writeln(msg)`를 하는 메소드들이 있을 때, 메소드가 어떤 객체로 잠그는지에 따라 동시에 실행될 수 있는지가 정해진다.

| 경우 | 코드 요약 | 잠금 객체 | 결과 |
|---|---|---|---|
| 동기화 메소드만 | `synchronized log1()`, `synchronized log2()` | `this` 1개 | 한 순간에 한 메소드만 실행 (동기화 맞춤) |
| 동기화 메소드 + 블록 | `synchronized log1()`, `log2() { synchronized(this) {…} }` | `this` 1개 | 한 순간에 한 메소드만 실행 (동기화 맞춤) |
| 동기화 블록만 | `log1() { synchronized(this) }`, `log2() { synchronized(this) }` | `this` 1개 | 한 순간에 한 메소드만 실행 (동기화 맞춤) |
| 객체 2개 | `synchronized log1()`, `log2() { synchronized(key1) }` | `this`, `key1` 2개 | **log1()과 log2()는 동시에 실행 가능** |
| 객체 2개 | `log1() { synchronized(key1) }`, `log2() { synchronized(key2) }` | `key1`, `key2` 2개 | **log1()과 log2()는 동시에 실행 가능** |
| 메소드 4개, 객체 1개 | `synchronized log1()` \~ `log4()` | `this` 1개 | 넷 중 한 순간에 하나만 실행 |
| 메소드 4개, 객체 2개 | log1 · log2는 `key1`, log3 · log4는 `key2` | `key1`, `key2` 2개 | log1 · log2 중 하나, log3 · log4 중 하나가 **동시에** 실행 가능 |

```java
public class MyClass {
    Object key1 = new Object();          // 최상위 클래스 Object 의 객체를 자물쇠로 사용
    Object key2 = new Object();

    public void log1(String msg) { synchronized (key1) { log.writeln(msg); } }
    public void log2(String msg) { synchronized (key1) { log.writeln(msg); } }   // log1 과 같은 칸
    public void log3(String msg) { synchronized (key2) { log.writeln(msg); } }
    public void log4(String msg) { synchronized (key2) { log.writeln(msg); } }   // log3 과 같은 칸
}
```

📝 어떤 메소드 안에 동기화 섹션이 2개 있는데, 첫 번째 섹션은 `synchronized` 메소드이고 두 번째 섹션은 `synchronized(this)`라면 화장실이 2칸인가? 아니다. 메소드 방식은 `this`가 생략된 것이니 `this`라는 화장실 1칸만 존재한다. `this`와 `key1`이면 화장실 2칸이라 서로 문제없고, `key1` · `key2`도 2칸이다. 크리티컬 섹션이 4개라도 모두 `this`라면 화장실 1칸이므로 누가 쓰고 있으면 나머지는 못 쓴다.

### 쓰레드 2개: 객체 1개 vs 객체 2개

`Counter` 클래스 안의 메소드는 동기화되어 있다고 가정한다(`synchronized void add(long value)`).

```java
// 객체 1개 : threadA 와 threadB 가 counter 하나를 공유 → 두 쓰레드 사이에 동기화
Counter counter = new Counter();
Thread threadA = new CounterThread(counter);
Thread threadB = new CounterThread(counter);

// 객체 2개 : 각자 자기 Counter 만 사용 → 공유하지 않으므로 동기화하지 않음
Counter counterA = new Counter();
Counter counterB = new Counter();
Thread threadA = new CounterThread(counterA);
Thread threadB = new CounterThread(counterB);
```

```mermaid
flowchart LR
    subgraph S1["객체 1개 공유"]
        A1["threadA"] --> C1(["counter<br/>lock 1개"])
        B1["threadB"] --> C1
    end
    subgraph S2["객체 2개"]
        A2["threadA"] --> CA(["counterA"])
        B2["threadB"] --> CB(["counterB"])
    end
```

| | 객체 1개 공유 | 객체 2개 |
|---|---|---|
| 한 쓰레드가 동기화 메소드 실행 중일 때 | 다른 쓰레드는 **블록됨** | 다른 쓰레드도 **실행 가능** |
| 결과 (`add(0)` \~ `add(9)`를 쓰레드마다 10번) | 공유 count가 0 → **90**까지 | 각자 0 → **45**까지 |

📝 counter 객체 하나를 두 쓰레드가 같이 쓰면, 즉 자원을 공유하면 동기화 문제가 생길 가능성이 있다(그래서 synchronized가 필요). counterA와 counterB 두 객체를 쓰면 문제가 생기지 않는다.

### 예제: ThreadSyncScope · ThreadSyncScopeRun · ThreadSyncScopeRunModi

출력의 앞 숫자는 쓰레드 ID(`Thread.currentThread().getId()`), 뒤 숫자는 그 Counter의 count이다.

| 예제 | 경우 | 공유하는 Counter | 실제 결과 |
|---|---|---|---|
| `ThreadSyncScope` (Thread 상속) | (1) Counter 1개를 두 쓰레드에 넘김 | 1개 | 두 쓰레드가 이어서 더해 **90**에서 끝 |
| | (2) Counter 2개를 하나씩 넘김 | 없음 | 각 쓰레드가 **45**에서 끝 |
| `ThreadSyncScopeRun` (Runnable) | (1) Runnable 1개로 Thread 2개 | 1개 | 90 |
| | (2) Runnable 2개, 같은 Counter를 넘김 | 1개 | 90 |
| | (3) Runnable 2개, Counter 2개 | 없음 | 각자 45 |
| `ThreadSyncScopeRunModi` (Runnable, 객체 생성 방법 변경) | (1) Runnable 1개로 Thread 2개 | 1개 (Runnable 안의 필드) | 90 |
| | (2) Runnable 2개 | 없음 (Runnable마다 `new Counter()`) | 각자 45 |

- ★ Runnable 방식에서 **Runnable 객체 1개로 Thread를 여러 개 만들면, 그 Runnable의 필드도 공유**된다. ThreadSyncScopeRunModi처럼 Counter를 Runnable 안에서 `new`하면, Runnable 객체를 몇 개 만드느냐가 곧 Counter 객체 개수가 된다. ThreadNonSync/ThreadSync의 `Withdraw`(안에 `Account`를 `new`)도 Runnable 1개를 두 쓰레드에 넘겼기 때문에 계좌를 공유한 것이다.
- 슬라이드의 ThreadSyncScope 실행 결과(쓰레드 ID 13, 14)는 다음과 같다.

| 쓰레드 2개가 객체 1개 공유 → 동기화 제공 | 쓰레드 2개가 객체 1개씩 사용 → 독립적으로 동작 |
|---|---|
| `13 : 0`, `13 : 1`, `13 : 3`, … `13 : 45`까지 쓰레드 13이 먼저 10번 더하고, 이어서 `14 : 45`, `14 : 46`, `14 : 48`, … `14 : 90`까지 쓰레드 14가 같은 count에 더한다. | `14 : 0`, `13 : 0`, `14 : 1`, `13 : 1`, `14 : 3`, `13 : 3`, … `14 : 45`, `13 : 45`처럼 두 쓰레드가 각자의 count를 0 → 45로 늘린다. |

- 쓰레드 사이의 출력 순서(어느 쓰레드가 먼저, 몇 번씩 이어서)는 실행할 때마다 달라진다. 하지만 공유하는 경우 count는 항상 **겹침 없이** 0 → 90으로 늘어난다. 실제 출력 → [code/README](code/README.md#threadsyncscope-동기화-범위-thread-상속)

### 크리티컬 섹션 찾기

📝 ★ 중요한 것은 **크리티컬 섹션을 찾을 수 있는가 없는가**이다.

```mermaid
flowchart TD
    Q1{"어떤 자원(객체 · static 변수)을<br/>여러 쓰레드가 공유하는가?"}
    Q1 -- "아니오" --> N1["동기화 필요 없음"]
    Q1 -- "예" --> Q2{"그 값을 변경하는가?<br/>(추가 · 삭제 · 수정)"}
    Q2 -- "아니오 (읽기만)" --> N2["동기화 필요 없음"]
    Q2 -- "예" --> Y["그 부분이 임계 영역 → synchronized"]
```

📝 크리티컬 섹션의 문제점은 한순간에 하나밖에 못 쓰니까 **기다리는 시간이 길어진다**는 것이다. 크리티컬 섹션이 많은 코드는 실행 시간이 길어지니 좋은 코드가 아니다. 필요한 곳에만, 필요한 만큼만 건다.

💡 **참고:** 자바 컬렉션 중 `ArrayList`는 동기화되지 않고 `Vector`는 메소드가 synchronized로 동기화되어 있다(그만큼 느리다). → 자바프로그래밍 [12-3 Vector](../../../computer-engineering/java-programming/week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md#4-vector). [12-3](12-3-multithreaded-servers.md)의 채팅 서버는 `ArrayList`를 쓰는 대신, 목록을 다루는 메소드에 직접 synchronized를 건다.

---

## 종합 연습문제

### 문제 1. 임계 영역과 출금 동기화

> 다음 코드에서 두 쓰레드가 같은 `Withdraw` 객체(`r`)로 만들어졌다.
>
> ```java
> class Account {
>     int balance = 1000;
>     void withdraw(int money) {
>         if (balance >= money) {
>             try { Thread.sleep(1000); } catch (Exception e) {}
>             balance -= money;
>         }
>     }
> }
> class Withdraw implements Runnable {
>     Account acc = new Account();
>     public void run() {
>         while (acc.balance > 0) {
>             int money = (int)(Math.random() * 3 + 1) * 100;
>             acc.withdraw(money);
>             System.out.println("balance:" + acc.balance);
>         }
>     }
> }
> // main: Runnable r = new Withdraw(); new Thread(r).start(); new Thread(r).start();
> ```
> ① 잔액이 음수가 될 수 있는 이유는?
> ② 임계 영역은 어디이고 어떻게 고치는가?
> ③ `main`에서 `new Thread(new Withdraw())`로 쓰레드를 두 개 만들면 동기화가 필요한가?

<details><summary><b>정답 보기</b></summary>

① 한 쓰레드가 `if (balance >= money)`를 **통과한 뒤 출금하기 전에** 다른 쓰레드가 끼어들어 먼저 출금하기 때문이다. 예: 잔액 100원에서 두 쓰레드가 모두 `100 >= 100`을 통과 → 둘 다 100원을 빼 **−100**.
② `withdraw()`의 **검사 + 출금** 전체가 임계 영역이다. `synchronized void withdraw(int money)`로 바꾸거나 블록을 `synchronized (this) { ... }`로 감싼다.
③ **필요 없다.** `Withdraw` 객체가 둘이므로 `Account`도 둘이 되어 공유하는 객체가 없다.

</details>

<details><summary><b>풀이 보기</b></summary>

**① 잔액이 음수가 되는 순서** (잔액 100, 두 쓰레드 모두 100원 출금)

| 시점 | 쓰레드 A | 쓰레드 B | `balance` |
|:-:|---|---|:-:|
| 1 | `if (100 >= 100)` → 통과 | | 100 |
| 2 | `sleep(1000)` | | 100 |
| 3 | | `if (100 >= 100)` → 통과 (A가 아직 안 뺌) | 100 |
| 4 | | `sleep(1000)` | 100 |
| 5 | `balance -= 100` | | 0 |
| 6 | | `balance -= 100` | **−100** |

**②** `if`만 잠그거나 `balance -= money`만 잠그면 검사와 변경 사이에 여전히 끼어들 수 있다. **검사 + 변경 전체**를 하나의 `synchronized`로 묶어야 한다.

**③** `Runnable` 객체 **하나**로 `Thread`를 여러 개 만들면 그 필드(`acc`)를 공유한다. `new Withdraw()`를 두 번 하면 각자 별개의 `Account`를 쓰므로 공유 자원이 없다.

</details>

### 문제 2. `synchronized`와 객체 락 함정 (서술 · 코드 추적)

> 아래 코드에서 두 쓰레드 `t1`, `t2`가 동시에 `inc()`를 10,000번씩 호출한다. 이 코드가 기대값 `20000`을 보장하는지 판단하고, 이유와 올바른 수정 방법을 쓰라.
>
> ```java
> class Counter {
>     static int count = 0;
>     synchronized void inc() {
>         count++;
>     }
> }
> // main:
> Thread t1 = new Thread(() -> { Counter c1 = new Counter(); for (int i = 0; i < 10000; i++) c1.inc(); });
> Thread t2 = new Thread(() -> { Counter c2 = new Counter(); for (int i = 0; i < 10000; i++) c2.inc(); });
> t1.start(); t2.start();
> t1.join();  t2.join();
> ```

<details><summary><b>정답 보기</b></summary>

- **보장 여부**: **보장하지 않는다**. 실행할 때마다 20000보다 작은 값이 나올 수 있다.
- **이유**: 인스턴스 메소드의 `synchronized`는 **`this` 객체의 락**을 잡는다. `t1`은 `c1`의 락을, `t2`는 `c2`의 락을 잡으므로 서로 기다리지 않는다. 그런데 `count`는 `static`이라 Method 영역에서 **하나를 공유**하므로 경쟁 조건이 생긴다.
- **수정 방법** (둘 중 하나):
  1. `inc()`를 **`static synchronized void inc()`** 로 바꾸어 클래스 락(`Counter.class`)을 쓰게 한다(또는 `synchronized (Counter.class) { count++; }`).
  2. `Counter` 객체를 **하나만 만들어** `t1`과 `t2`가 같은 인스턴스를 공유하게 한다.

</details>

<details><summary><b>풀이 보기</b></summary>

`count++`는 한 줄이지만 **읽기 → 더하기 → 쓰기** 세 단계이다. 두 쓰레드가 서로 다른 락(`c1`, `c2`)을 잡고 동시에 `count`(예: 5)를 읽으면 둘 다 6을 써서 증가 1번이 사라진다.

**어떤 락을 잡는가**

| 코드 | 잡는 락 | `t1`과 `t2`가 서로 기다리는가 |
|---|---|:-:|
| `synchronized void inc()` + 객체 `c1`, `c2` | `c1`, `c2` (다른 락) | **X** |
| `synchronized void inc()` + 객체 하나 `c` | `c` (같은 락) | **O** |
| `static synchronized void inc()` | `Counter.class` (클래스에 하나) | **O** |
| `synchronized (Counter.class) { count++; }` | `Counter.class` | **O** |

- ⚡ 판단 순서: ① 공유 데이터가 어디 있는가(`static` → Method 영역 공유) → ② 각 쓰레드가 잡는 락은 무엇인가 → ③ 락이 같은가. `join()`은 `main`이 끝난 뒤 결과를 읽게 할 뿐 쓰레드 간 경쟁을 막지 않는다.

</details>

### 문제 3. O / X 함정 확인

> 1. `synchronized` 메소드끼리는 객체가 달라도 서로 기다린다.

<details><summary><b>정답 · 풀이 보기</b></summary>

**X** — `synchronized` 인스턴스 메소드는 `this`의 락을 잡는다. 객체가 다르면 락도 다르므로 **같은 객체**일 때만 서로 기다린다.

</details>

---

[🏠 12주차 학습 가이드](README.md) · [◀ 12-1. 쓰레드 기초](12-1-thread-basics.md) · 다음: [12-3. 멀티쓰레드 서버 ▶](12-3-multithreaded-servers.md)
