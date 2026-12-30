# 12-1. 쓰레드 기초: 동시성 기술 · 쓰레드 생성과 종료

[🏠 12주차 학습 가이드](README.md) · 다음: [12-2. 쓰레드 동기화 ▶](12-2-thread-synchronization.md)

---

## 1. 동시성 기술

**동시성 기술**은 소켓 프로그래밍에서 여러 클라이언트를 동시에 처리하기 위한 기술이다. 필요한 이유는 두 가지이다.

1. **여러 클라이언트의 접속을 동시에 처리하기 위해**
   - 지금까지 만든 서버(10-1강 TCP 서버)의 기본 동작은 한 번에 한 클라이언트의 요청만 처리한다.
   - 다른 클라이언트는 앞선 요청이 끝날 때까지 기다려야 한다. 지연, 타임아웃이 생긴다.
2. **블로킹 I/O 때문에 프로그램 전체가 멈추지 않도록 하기 위해**
   - 네트워크 I/O는 기본적으로 **블로킹**(blocking)된다.

| 호출 | 블로킹되는 경우 |
|---|---|
| `recv()` (자바: `read()`, `readLine()`) | 데이터가 올 때까지 대기 |
| `send()` (자바: `write()`) | 내부(송신) 버퍼가 꽉 차면 대기 |
| `accept()` | 새로운 연결이 올 때까지 대기 |

📝 블로킹이란, 예를 들어 데이터를 read하려는데 상대가 보내지 않으면(수신 버퍼가 비어 있으면) 코드가 계속 그 자리에 머물러 있는 것이다. 논블로킹은 실행이 안 되더라도 바로 return해 주어 다음 코드가 실행되게 하는 방식이다.

💡 **참고:** `send()`가 송신 버퍼가 꽉 차서 기다리는 것은 TCP 흐름 제어와 연결된다(수신자가 읽지 않으면 rwnd가 줄고, 송신자는 더 보내지 못한다). → 컴퓨터네트워크 [9-3 TCP 흐름 제어와 연결 관리](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md)

### 네 가지 동시성 기술

| 기술 | 방식 | 비유 · 특징 |
|---|---|---|
| **멀티프로세스** | 독립적으로 처리해야 할 작업의 수만큼 **프로세스**를 생성한다. 새 연결이 생길 때마다 새 프로세스를 만들고, 각 프로세스는 독립된 메모리 공간에서 클라이언트 1명을 처리한다. | 📝 필요하면 **은행을 여러 개** 짓는 것 |
| **멀티쓰레드** | 프로세스 안에서 여러 **쓰레드**를 실행한다. 새 연결이 생길 때마다 새 쓰레드를 만든다. | 📝 필요하면 **은행 직원을 여러 명** 채용하는 것 |
| **논블로킹 I/O** | read/write 호출이 절대 기다리지 않고 즉시 반환한다(준비가 안 됐으면 0 또는 null). 응용 프로그램이 반복적으로 확인해야 한다. 보통 **I/O 다중화**(select/poll/epoll)와 함께 써서 **쓰레드 1개**로 많은 소켓을 감시하고, 이벤트가 생기면 콜백/핸들러를 실행한다. | 맛집에서 줄 서서 기다리지 않고 계속 들러서 자리가 났는지 확인하는 방식 |
| **비동기 I/O** (AIO) | I/O 요청을 **운영체제에게 맡기고** 회신을 기다린다. 완료되면 OS가 이벤트나 콜백으로 알려 준다. 쓰레드가 I/O를 기다리지 않으므로 CPU 효율이 가장 좋다. | 자리가 나면 가게에서 카톡으로 알려 주는 방식 |

📝 멀티프로세스는 잘 쓰지 않고 멀티쓰레드를 가장 많이 사용한다. 논블로킹, 비동기도 사용되는 방식이다. 논블로킹은 여러 소켓을 select · poll · epoll에 등록해 놓으면 쓰레드 하나로 모든 작업을 서비스할 수 있다. 응용 계층에서 봐야 할 기능을 OS에 등록해 놓고, OS가 응용 계층에 알려 주는 것이다.

#### 멀티프로세스

- 장점: 구현이 간편하다.
- 단점
  - 프로세스가 늘어나면 프로그램 성능이 떨어진다(메모리 사용량 증가, 프로세스 스케줄링 횟수 증가).
  - 프로세스 사이의 데이터 공유가 불편하다. 데이터를 공유하려면 **IPC**(Inter-Process Communication)를 써야 하고, 그러면 프로그램이 복잡해진다.
- ⚠ **주의:** 자바는 멀티프로세스를 지원하지 않는다(C/C++은 지원). 자세한 것은 [2절](#자바-쓰레드와-jvm)에서 다룬다.

#### 멀티쓰레드

- 쓰레드는 **프로세스 안에서 독립적으로 실행되는 작업 단위**이다. 프로세스 안에서 여러 쓰레드를 실행해도 외부에서는 하나의 프로세스로 취급한다.
- 쓰레드는 원래 프로세스의 이미지(코드 · 데이터 · 힙)를 **같이 사용(공유)** 한다. 단, 쓰레드마다 **스택 영역은 별도로** 배정하며, 스택은 쓰레드끼리 공유하지 않는다.
- 프로세스 이미지를 공유하므로 전역 변수를 같이 사용한다 → **동기화 문제**가 생긴다([12-2](12-2-thread-synchronization.md)).

#### 자바의 논블로킹 · 비동기 I/O

| API | 방식 | 대표 클래스 |
|---|---|---|
| **Java NIO** (Java 1.4\~) | 논블로킹 I/O 기반, select 기반 이벤트 루프. 가장 범용적이며 모든 주요 OS가 지원한다. 사용자가 직접 폴링하며 이벤트를 처리한다(= 논블로킹 패턴). | `SocketChannel` + `Selector` |
| **Java NIO.2** (Java 7\~) | 비동기 I/O 기반. OS에 I/O를 맡기고 완료 시 콜백이 발생한다(윈도우즈는 IOCP 활용). | `AsynchronousSocketChannel`, `CompletionHandler`, `Future` 기반 처리 |

#### 어떤 기술을 언제 쓰는가

| 서버 규모 | 적합한 기술 | 이유 |
|---|---|---|
| 단순 서버 | 멀티프로세스 | |
| 소규모 서버 | 멀티쓰레드 | |
| **대규모 서버** | I/O 다중화 + 논블로킹 I/O, 비동기 I/O | 쓰레드 1\~수십 개만으로 수만 클라이언트 연결을 처리할 수 있다. |

- 프로세스 · 쓰레드는 **메모리 비용**이 매우 크다. 프로세스는 전체 메모리 공간이 필요하고(수 MB \~ 수십 MB), 쓰레드는 스택만 따로 있으면 된다(보통 1MB).
- 프로세스 · 쓰레드 사이의 **컨텍스트 스위칭 비용**도 매우 크다. 프로세스/쓰레드 수 ↑ → 컨텍스트 스위칭 ↑ → CPU 낭비 ↑ → 처리량 감소.

★ 이 수업(과 팀 프로젝트)에서는 **멀티쓰레드**로 여러 클라이언트를 동시에 처리한다.

---

## 2. 쓰레드 개념

### 멀티프로세스와 멀티쓰레드

```mermaid
flowchart LR
    subgraph MP["멀티프로세스"]
        direction TB
        subgraph PA["Process A"]
            a1["데이터"] --- a2["힙"] --- a3["스택"]
        end
        subgraph PB["Process B"]
            b1["데이터"] --- b2["힙"] --- b3["스택"]
        end
        subgraph PC["Process C"]
            c1["데이터"] --- c2["힙"] --- c3["스택"]
        end
    end
    subgraph MT["싱글프로세스 - 멀티쓰레드"]
        direction TB
        s1["Thread A<br/>스택"]
        s2["Thread B<br/>스택"]
        s3["Thread C<br/>스택"]
        d["Thread 공유<br/>데이터 영역"]
        h["Thread 공유<br/>힙 영역"]
        s1 --- d
        s2 --- d
        s3 --- d
        d --- h
    end
```

- 멀티프로세스는 프로세스마다 데이터 · 힙 · 스택을 각각 가진다.
- 멀티쓰레드는 **스택만 쓰레드마다** 가지고, 데이터 영역과 힙 영역은 **모든 쓰레드가 공유**한다.
- 운영체제 [4-1 프로세스의 구성 요소](../../operating-systems/week04-process-thread/4-1-process.md#21-프로세스의-구성-요소)에서 프로세스 메모리를 코드 · 데이터 · 스택 · 힙 영역으로 나눴고, [4-3 스레드](../../operating-systems/week04-process-thread/4-3-thread-unix.md#1-스레드-thread)에서 "스레드마다 PC와 스택을 따로 갖고, 코드 · 데이터 · 열린 파일은 공유한다"고 배웠다. 자바 쓰레드도 같은 구조이다.

📝 멀티쓰레드에서 봐야 할 것은 각 직원(쓰레드)마다 독점적으로 가지는 것이 있다는 점이다. 바로 **Stack 공간**이다. 그런데 **Heap 영역은 공유**된다. `int i, j` 같은 지역 변수는 stack에, `new`로 만든 객체는 heap에 들어간다. 멀티쓰레드에서 `new`로 만든 객체는 heap에 있으니 동기화 문제가 일어날 수 있다.

### 직렬 처리와 병렬 처리

| 작업 - 직렬 처리 (단일 쓰레드) | 작업 - 병렬 처리 (다중 쓰레드) |
|---|---|
| `main()`이 작업1() → 작업1 수행 → 돌아와서 작업2() → … 처럼 하나씩 차례로 처리한다. | `main()`이 작업1 · 2 · 3을 각각의 쓰레드로 띄워 동시에 수행한다. |

### 자바 쓰레드와 JVM

- **자바 쓰레드**는 JVM에 의해 스케줄되는 실행 단위의 코드 블록이다.
  - 쓰레드의 생명 주기는 JVM이 관리한다. JVM은 쓰레드 단위로 스케줄링한다.
- **JVM과 멀티쓰레드의 관계**
  - 하나의 JVM은 하나의 자바 응용 프로그램만 실행한다. 자바 응용 프로그램이 시작될 때 JVM이 함께 실행되고, 응용 프로그램이 끝나면 JVM도 함께 종료한다.
  - 멀티프로세스를 지원하지 않는다.
  - 하나의 응용 프로그램은 하나 이상의 쓰레드로 구성할 수 있다.
- 두 개의 자바 응용 프로그램을 동시에 실행하려면 **두 개의 JVM**을 이용하고, 응용 프로그램끼리는 소켓 등을 이용하여 통신한다.

```text
 (1) 가능                (2) 불가능                    (3) 가능
 [자바 응용 프로그램]     [응용1] [응용2] [응용3]  ✗     [ 자바 응용 프로그램        ]
                                                        [ 쓰레드  쓰레드  쓰레드    ]
 [      JVM       ]     [         JVM          ]       [          JVM              ]
 [    운영체제     ]     [       운영체제        ]       [        운영체제            ]
 [    하드웨어     ]     [       하드웨어        ]       [        하드웨어            ]
 JVM은 한 개의 응용      JVM은 여러 개의 응용          하나의 응용 프로그램이
 프로그램만 실행 가능    프로그램을 실행할 수 없음     여러 개의 쓰레드를 가질 수 있음

 두 응용 프로그램을 동시에 실행할 때:
 [자바 응용 프로그램 1] <---- 통신(소켓 등) ----> [자바 응용 프로그램 2]
 [       JVM        ]                            [       JVM        ]
 [                     운영체제 · 하드웨어 (공유)                    ]
```

📝 Java에서는 하나의 JVM에 하나의 프로세스만 실행되므로 멀티프로세스를 지원하지 않는다.

💡 **참고:** "멀티프로세스를 지원하지 않는다"는 것은 C의 `fork()`처럼 **실행 중인 자기 자신을 복제**해 클라이언트마다 프로세스를 하나씩 붙이는 방식을 쓸 수 없다는 뜻이다. 자바에도 `ProcessBuilder`, `Runtime.exec()`로 **다른 프로그램을 새 프로세스로 실행**하는 기능은 있지만, 서버의 동시 처리에는 쓰레드를 쓴다.

### 자바 메모리 구조

JVM이 실행되면 OS가 JVM에게 필요한 메모리를 할당한다. 이 메모리를 **Runtime Data Area**라고 하며, JVM은 이를 5개 영역으로 나눠 관리한다.

| 영역 | 저장하는 것 | 공유 |
|---|---|---|
| **Method Area** (= Class Area, Static Area) | 클래스 파일의 바이트 코드, 런타임 상수 풀, 필드 정보, **클래스 변수(static 변수)**, 생성자와 메소드 | **모든 쓰레드 공유** |
| **Heap Area** | 런타임에 동적으로 할당하는 영역. **`new` 연산자로 생성된 객체(인스턴스)**. 메소드 호출이 끝나도 사라지지 않고 가비지 컬렉터가 지우거나 JVM이 끝날 때까지 유지된다. | **모든 쓰레드 공유** |
| **Stack Area** | 쓰레드가 시작될 때 할당. 메소드 정보, **지역 변수**, **매개변수** | 쓰레드마다 하나 |
| **Native Method Stack Area** | 자바 외 언어(JNI로 호출하는 C/C++ 등)로 작성된 네이티브 코드를 위한 스택 | 쓰레드마다 하나 |
| **PC Register** | 현재 수행 중인 JVM 명령의 주소 | 쓰레드마다 하나 |

★ **Method · Heap 영역은 모든 쓰레드가 공유하고, Stack · Native Method Stack · PC Register는 쓰레드마다 따로 있다.** 그래서 static 변수와 `new`로 만든 객체가 동기화 문제의 대상이 된다([12-2 1절](12-2-thread-synchronization.md#1-임계-영역과-동기화-문제)).

💡 **참고:** 슬라이드의 PC Register 설명 중 "연산 결과 값을 메모리에 전달하기 전 저장하는 CPU 내의 기억장치"는 CPU 레지스터 일반에 대한 설명이다. JVM의 PC Register는 각 쓰레드가 "지금 어느 명령을 실행하고 있는지"를 기억하는 곳이고, 쓰레드마다 따로 있어야 쓰레드를 번갈아 실행해도 각자 하던 곳에서 이어 갈 수 있다.

---

## 3. 쓰레드 생성

쓰레드를 실행하기 위해 개발자가 하는 일은 두 가지이다.

1. **쓰레드 코드 작성**: 쓰레드가 실행할 코드를 `run()` 메소드에 쓴다.
2. **쓰레드를 생성하고 쓰레드 코드를 실행하도록 JVM에게 요청**: `start()`를 호출한다.

쓰레드를 만드는 방법은 두 가지이다: **`java.lang.Thread` 클래스를 상속**하거나, **`java.lang.Runnable` 인터페이스를 구현**한다.

### Thread 클래스

`java.lang` 패키지에 들어 있으므로 import 없이 쓴다. ([JDK 문서](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Thread.html), 슬라이드는 Java 7 문서를 가리킨다)

| 생성자 | 설명 |
|---|---|
| `Thread()` | 쓰레드 객체 생성 |
| `Thread(String name)` | `name`: 쓰레드를 구별할 수 있는 이름 |
| `Thread(Runnable target)` | `target`: Runnable 인터페이스 객체 |
| `Thread(Runnable target, String name)` | |

| 메소드 | 설명 |
|---|---|
| `static void sleep(long msec) throws InterruptedException` | `msec` 밀리초 동안 대기 |
| `static void sleep(long msec, int nsec) throws InterruptedException` | 밀리초 + 나노초 동안 대기 |
| `String getName()` / `void setName(String s)` | 쓰레드 이름 반환 / 설정 |
| `void start()` | 쓰레드 시작. JVM이 `run()` 메소드를 호출한다 |
| `final int getPriority()` / `final void setPriority(int p)` | 쓰레드 우선순위 반환 / 설정 |
| `boolean isAlive()` | 쓰레드가 실행 가능 · 실행 · 대기 상태이면 true, 아니면 false |
| `void join() throws InterruptedException` | 쓰레드가 끝날 때까지 대기 |
| `void run()` | 쓰레드가 실행할 코드. 하위 클래스에서 오버라이딩한다 |
| `void interrupt()` | 쓰레드에 인터럽트를 건다(슬라이드 표에는 없고 [4절](#다른-쓰레드-종료-1-interrupt)에서 사용) |
| ~~`void suspend()`~~ / ~~`void resume()`~~ | 쓰레드 일시 정지 / 다시 시작 |

⚠ **주의:** `suspend()`와 `resume()`은 교착 상태를 일으키기 쉬워 JDK 1.2부터 deprecated되었고, **최신 JDK에서는 아예 삭제되었다.** JDK 25에서 `t.suspend()`를 컴파일하면 `error: cannot find symbol`이 난다(직접 확인). 쓰레드를 멈추게 하려면 아래의 flag 방식이나 `wait()`/`notify()` 등을 쓴다.

### 방법 1: Thread 클래스 상속

```java
class TimerThread extends Thread {      // ① Thread 를 상속한 쓰레드 클래스 작성
    public void run() {                 // ② run() 오버라이딩 = 쓰레드 코드
        ...
    }
}

TimerThread th = new TimerThread();     // ③ 쓰레드 객체 생성
th.start();                             // ④ 쓰레드 시작 → JVM 에 의해 스케줄되기 시작
```

- `run()` 메소드를 **쓰레드 코드**라고 부른다. 쓰레드는 `run()`에서 실행을 시작한다.
- `start()`를 호출해야 쓰레드로 동작을 시작한다.

📝 `start()`는 그냥 호출만 한다. 실제로 실행되는 코드는 `run()`이다. `TimerThread`는 Thread를 상속받았기 때문에 내부적으로 쓰레드도 만들고, `run()` 안의 코드도 가지고 있어 실행된다. 개발자는 `run()` 안의 코드만 작성하면 된다. `start()`만 호출하면 `run()`의 코드를 자동으로 가져와 동작한다.

📝 하나의 쓰레드는 하나의 메소드(`run()`) 단위로 동작한다. 그 쓰레드의 독립적인 공간은 하나의 stack 영역이 된다.

예제 [`TestThread`](code/README.md#testthread-thread-클래스-상속)는 1초마다 `n`을 1씩 늘리며 출력한다(0, 1, 2, 3, 4, …). `run()`이 무한 루프이므로 Ctrl+C로 끝낸다.

⚠ **주의:** `th.run()`을 직접 호출하면 새 쓰레드가 생기지 않고 **main 쓰레드가 그냥 메소드를 호출**한 것이 된다. 쓰레드를 만들려면 반드시 `start()`를 호출한다.

### 방법 2: Runnable 인터페이스 구현

```java
class TimerRunnable implements Runnable {   // ① Runnable 을 구현하는 새 클래스 작성
    public void run() {                     // ② run() 메소드 구현 = 쓰레드 코드
        ...
    }
}

Runnable r = new TimerRunnable();
Thread th = new Thread(r);                  // ③ 쓰레드 객체 생성 : Thread 생성자에 Runnable 객체를 넘긴다
th.start();                                 // ④ 쓰레드 시작
```

예제 [`TestRunnable`](code/README.md#testrunnable-runnable-인터페이스-구현)은 TestThread와 결과가 같다.

📝 Runnable 방식은 쓰레드가 자동으로 생성되지 않는다. Thread를 상속받지 않았기 때문이다. 실제 코드상으로는 한 줄밖에 차이가 없지만, Runnable 인터페이스를 구현한 경우에는 `new Thread()`로 쓰레드를 직접 만들어 줘야 한다.

- `Runnable`은 `run()` 메소드 하나만 가진 인터페이스이다. Runnable 객체는 "쓰레드가 할 일"이고, `Thread` 객체가 "일을 하는 쓰레드"이다.
- Thread를 상속하지 않았으므로 `sleep()`도 `Thread.sleep()`처럼 클래스 이름을 붙여 호출한다.

💡 **참고:** Runnable은 메소드가 하나뿐인 인터페이스(함수형 인터페이스)이므로 익명 클래스나 람다로도 바로 쓸 수 있다. `new Thread(new Runnable() { public void run() { ... } }).start();` 또는 `new Thread(() -> { ... }).start();` → 자바프로그래밍 [10-2 인터페이스](../../../computer-engineering/java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#2-인터페이스), [10-3 익명 내부 클래스](../../../computer-engineering/java-programming/week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#2-익명-내부-클래스)

### 예제: 쓰레드 2개 동시 실행 (ThreadSumMul)

- 쓰레드 1: 1부터 10까지 더해서 결과 출력
- 쓰레드 2: 1부터 10까지 곱해서 결과 출력

두 쓰레드가 동시에 실행되므로 **"더하기" 줄과 "곱하기" 줄이 섞여 나오고, 섞이는 순서는 실행할 때마다 달라진다**(실제 3번 실행 결과 → [code/README](code/README.md#threadsummul-쓰레드-2개-동시-실행)). 각 쓰레드 안에서의 순서(1더하기 → 2더하기 → …)는 항상 지켜진다. 슬라이드의 문제 "ThreadSumMul을 Runnable 인터페이스로 다시 작성하시오"의 풀이는 [`ThreadSumMulRunnable`](code/README.md#threadsummulrunnable-runnable로-다시-작성)에 있다.

### 두 방법 비교

| | Thread 클래스 상속 | Runnable 인터페이스 구현 |
|---|---|---|
| 공통점 | 멀티쓰레드 환경을 구현하는 데 사용, `run()`을 정의해야 함 | (같음) |
| 다른 클래스 상속 | **불가능**: 자바는 다중 상속을 지원하지 않으므로 Thread 외에 다른 클래스를 상속받을 수 없다 | **가능**: `class TimerRunnable extends AAA implements Runnable { ... }` |
| Thread의 메소드 | `start()`, `join()`, `sleep()` 등을 **바로** 사용 | 바로 사용 불가 (`Thread.sleep()`, `Thread.currentThread()`, 또는 만든 Thread 객체를 통해 사용) |
| 쓰레드 객체 | 자기 자신이 쓰레드 | `new Thread(r)`로 따로 만든다 |

★ 상위 클래스를 상속할 수 있다는 장점 때문에 **Runnable을 이용하여 멀티쓰레드 환경을 구현하는 것이 좋다.**

📝 상속은 Java에서 최대 1개밖에 되지 않는다. 2개 이상 상속받는 것이 불가능하다(C++은 가능). 다른 클래스를 상속받아야 하는 클래스는 Runnable 인터페이스를 사용할 수밖에 없다. → 자바프로그래밍 [10-2 인터페이스를 이용한 다중 상속](../../../computer-engineering/java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#4-인터페이스를-이용한-다중-상속)

⚠ **주의:** 슬라이드는 Runnable 방식을 "인터페이스를 상속하였기 때문에"라고 적었지만, 클래스가 인터페이스를 받는 것은 **구현**(`implements`)이라고 한다.

---

## 4. 쓰레드 종료

### main 쓰레드

- JVM은 응용 프로그램이 실행될 때 쓰레드를 하나 만든다. 이것이 **main 쓰레드**이다.
- main 쓰레드가 `main()` 메소드를 실행하고, `main()`이 끝나면 main 쓰레드가 종료한다.

### 쓰레드와 프로그램이 끝나는 시점

- **쓰레드**는 `run()` 메소드가 리턴되면 종료한다.
  - 쓰레드가 끝나지 않게 하려면 `run()` 안에 무한 루프를 둔다.
  - **한 번 종료한 쓰레드는 다시 시작할 수 없다.** 쓰레드 객체를 새로 만들어 다시 `start()` 해야 한다(같은 객체에 `start()`를 두 번 부르면 `IllegalThreadStateException`).
- **프로그램**(자바)은 **마지막 쓰레드가 끝날 때** 종료한다. 쓰레드들은 서로 독립적으로 실행된다.

```mermaid
gantt
    dateFormat x
    axisFormat %Q
    title 프로그램과 쓰레드의 종료 시점 (쓰레드는 서로 독립적으로 실행)
    section main 쓰레드
    main()            :0, 3
    section 쓰레드 1
    run()             :1, 10
    section 쓰레드 2
    run()             :2, 6
    section 쓰레드 3 (쓰레드 2가 생성)
    run()             :3, 8
```

슬라이드 그림에서 쓰레드 1 · 2는 main 쓰레드가 만들고, **쓰레드 3은 쓰레드 2가 만든다.** 쓰레드 3을 만든 쓰레드 2가 먼저 끝나도 쓰레드 3은 계속 실행된다. 만든 쪽과 만들어진 쪽 사이에 부모 · 자식 관계가 없이 서로 독립적이기 때문이다.

위 그림에서 main 쓰레드가 가장 먼저 끝나도 프로그램은 계속 실행되고, 마지막으로 쓰레드 1이 끝날 때 프로그램이 종료한다.

📝 프로그램은 언제 끝나는가? 프로그래밍 언어마다 다르다. Java는 마지막 Thread가 끝나야 그때 프로그램이 종료된다. C나 C++은 main이 끝나면 프로그램이 다 끝나 버린다. 그래서 C/C++에서는 다른 Thread가 동작하도록 보장해 줘야 한다. 즉 main이 계속 대기하게 해 줘야 하고, 이를 위한 별도의 메소드가 `join()`이다.

💡 **참고:** 정확히는 **데몬(daemon)이 아닌** 쓰레드가 모두 끝나면 JVM이 종료한다. `th.setDaemon(true)`로 지정한 데몬 쓰레드는 다른 일반 쓰레드가 모두 끝나면 함께 강제 종료된다(가비지 컬렉터 같은 보조 작업용).

### 다른 쓰레드 종료 (1) interrupt()

한 쓰레드에서 다른 쓰레드를 종료시키려면 `interrupt()` 메소드를 사용한다.

```java
// TimerThread 의 run()
while (true) {
    System.out.println(n);
    n++;
    try {
        sleep(1000);
    } catch (InterruptedException e) {
        return;                  // 예외를 받고 스스로 리턴하여 종료
    }
}

// main()
TimerThread th = new TimerThread();
th.start();
th.interrupt();                  // TimerThread 강제 종료
```

```mermaid
sequenceDiagram
    participant M as main 쓰레드
    participant T as TimerThread
    M->>T: th.start()
    M->>T: th.interrupt()
    Note over T: sleep() 중(또는 sleep 진입 시)<br/>InterruptedException 발생
    T->>T: catch 문에서 return
    Note over T: run() 리턴 → 쓰레드 종료
```

- `th.interrupt()`를 호출하면, `th`가 `sleep()` · `join()` · `wait()`처럼 기다리는 중일 때 `InterruptedException`이 발생한다. 쓰레드는 catch 문을 실행하고 `return`하여 종료한다.
- ⚠ **주의:** 슬라이드는 "강제 종료"라고 적었지만 `interrupt()`는 쓰레드를 바로 죽이지 않는다. **"그만하라"는 신호만 보낼 뿐이고, 종료는 쓰레드가 스스로 `return`해서 한다.** catch 문에서 `return`하지 않으면 쓰레드는 종료하지 않는다.
- 실제 실행 결과는 `0` 한 줄을 찍고 바로 끝난다. → [code/README `ThreadInterrupt`](code/README.md#threadinterrupt-interrupt로-종료)

### 다른 쓰레드 종료 (2) flag 사용

쓰레드 A가 쓰레드 B의 flag를 true로 만들면, 쓰레드 B가 flag를 보고 스스로 종료하는 방식이다.

```java
class TimerThread extends Thread {
    int n = 0;
    boolean flag = false;                // false 로 초기화
    public void finish() { flag = true; }
    public void run() {
        while (true) {
            System.out.println(n);
            n++;
            try {
                sleep(1000);
                if (flag == true)
                    return;              // 쓰레드 종료
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}
// main() : th.start(); th.finish();
```

- main이 `start()` 직후 바로 `finish()`를 부르므로 `0`을 출력하고 1초 뒤 flag를 확인해 끝난다(실행 결과: `0`, 약 1.15초 후 종료). → [code/README `ThreadFlag`](code/README.md#threadflag-flag로-종료)
- interrupt 방식은 `sleep()` 중에도 바로 깨어나지만, flag 방식은 쓰레드가 flag를 **확인하는 시점**에야 끝난다.

💡 **참고:** 여러 쓰레드가 함께 보는 flag는 `volatile boolean flag`로 선언하는 것이 정석이다. `volatile`이 없으면 JVM 최적화 때문에 다른 쓰레드가 바꾼 값을 늦게(최악의 경우 영영) 보지 못할 수 있다. 이 예제는 `sleep()`이 끼어 있어 실제로는 문제없이 끝난다.

### 다른 쓰레드의 종료 대기: join()

쓰레드는 다른 쓰레드와 독립적으로 실행하는 것이 기본이지만, **다른 쓰레드가 끝날 때까지 기다렸다가 실행해야 하는 경우**가 있다. 이때 `join()`을 쓴다.

```mermaid
sequenceDiagram
    participant M as main
    participant T1 as t1
    participant T2 as t2
    M->>T1: start t1
    M->>T2: start t2
    T1-->>M: t1 completes
    Note over M: t1.join() 대기 끝
    T2-->>M: t2 completes
    Note over M: t2.join() 대기 끝 → 결과 사용
```

예제: 1\~1000까지 정수의 합 계산

| 예제 | main의 동작 | 결과 |
|---|---|---|
| `ExampleNonJoin` | `sumThread.start()` 후 바로 `getSum()` 출력 | **`sum: 0`** (계산이 끝나기 전에 읽음) |
| `ExampleJoin` | `sumThread.start()` → `sumThread.join()` → `getSum()` 출력 | **`sum: 500500`** |

- 실제로 ExampleNonJoin을 20번 실행해 보니 20번 모두 `sum: 0`이었다. 쓰레드가 시작되어 계산을 시작하기도 전에 main이 값을 읽기 때문이다. 다만 이것은 **보장된 결과가 아니다.** 쓰레드 스케줄링에 따라 0과 500500 사이의 값이 나올 수도 있다. → [code/README](code/README.md#examplenonjoin--examplejoin-join으로-종료-대기)
- `join()`은 `InterruptedException`을 던질 수 있는 checked 예외 메소드이므로 try-catch로 감싼다. → 자바프로그래밍 [11-1 예외처리](../../../computer-engineering/java-programming/week11-exceptions/1-lecture/11-1-exception-handling-basics-order.md)

📝 C/C++에서 `join()`은 main이 종료되지 않게 기다릴 때 사용된다. Java에서는 마지막 쓰레드가 끝나야 프로그램이 끝나므로 join이 필요 없어 보일 수 있다. Java에서는 **다른 Thread의 결과를 받아서 처리하고 싶을 때** join을 쓴다. 계산을 담당하는 Thread가 끝날 때까지 기다려야 한다. 안 기다리면 출력을 미리 해 버려서 틀린 값이 나온다.

📝 여러 가지 일을 동시에 수행한다면 일마다 Thread를 하나씩 맡기면 된다. 그런데 클라이언트별로 쓰레드를 하나씩만 주면, 그 쓰레드 안의 일(보내기, 받기)은 순차적으로 진행되니 지연된다. 각각의 동작마다 또 별도의 Thread를 줄 필요가 있다. → [12-3 1:1 채팅](12-3-multithreaded-servers.md#2-멀티-쓰레드-11-채팅-프로그램)

---

## 종합 연습문제

### 문제 1. JVM 메모리 영역 · 쓰레드 생성과 종료

> ① JVM 메모리 영역(**Stack · Heap · Method**) 중 멀티쓰레드 환경에서 **쓰레드마다 따로 가지는 영역**과 **모든 쓰레드가 공유하여 동기화 대상이 되는 영역**을 구분해 쓰라.
> ② `Thread th = new MyThread(); th.run();`의 문제는?
> ③ `Thread` 상속보다 `Runnable` 구현을 권장하는 이유는?
> ④ `main` 쓰레드가 작업 쓰레드의 계산 결과를 써야 한다. 무엇을 호출하는가? 작업 쓰레드를 멈추게 하려면?

<details><summary><b>정답 보기</b></summary>

① 따로: **Stack**(지역 변수 · 매개변수), Native Method Stack, PC Register / 공유(동기화 대상): **Heap**(`new`로 만든 객체와 인스턴스 필드), **Method 영역**(`static` 변수)
② 새 쓰레드가 생기지 않고 **`main` 쓰레드가 `run()`을 일반 메소드처럼 호출**한다. **`th.start()`** 를 써야 한다.
③ 자바는 **다중 상속이 안 되므로** `Thread`를 상속하면 다른 클래스를 상속할 수 없다.
④ **`join()`** 으로 끝날 때까지 기다린다. 멈추게 하려면 **`interrupt()`** 나 flag로 **요청**하고, 그 쓰레드가 스스로 `return`한다.

</details>

<details><summary><b>풀이 보기</b></summary>

**① JVM 메모리 영역**

| 영역 | 저장하는 것 | 쓰레드마다? | 동기화 대상? |
|---|---|:-:|:-:|
| **Stack** | 지역 변수, 매개변수, 메소드 호출 프레임 | **따로** | X |
| PC Register · Native Method Stack | 실행 위치, 네이티브 호출 | 따로 | X |
| **Heap** | `new`로 만든 객체와 그 필드 | **공유** | **O** |
| **Method 영역** | 클래스 정보, **`static` 변수** | **공유** | **O** |

- 지역 변수는 쓰레드마다 따로라 안전하지만, 지역 변수가 가리키는 **Heap 객체**가 여러 쓰레드에 공유되면 동기화 대상이다.

**② `run()` vs `start()`**: `start()`만이 JVM에게 새 쓰레드(새 Stack)를 만들어 `run()`을 실행하게 요청한다. `run()`을 직접 부르면 `main`의 Stack에서 순차적으로 실행된다.

**③ `Runnable` 권장**: `class MyTask extends Base implements Runnable`처럼 다른 클래스를 상속하면서 쓰레드 작업도 정의할 수 있다.

**④ `join()`과 종료**: `stop()`은 락 · 자원을 정리하지 못해 쓰지 않는다. `interrupt()`로 신호를 보내면 `sleep()` 중 `InterruptedException`을 받아 쓰레드가 스스로 정리하고 `return`한다. 자바 프로그램은 **마지막 일반 쓰레드가 끝날 때** 종료된다.

</details>

### 문제 2. O / X 함정 확인

> 1. `static` 변수는 쓰레드마다 따로 있다.
> 2. 자바에서 `Thread`의 `start()` 대신 `run()`을 직접 호출하면 새 쓰레드가 생성되지 않고 현재 쓰레드에서 일반 메소드처럼 실행된다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 |
|:-:|:-:|
| **X** | **O** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | `static` 변수는 클래스에 하나뿐이며 Method 영역에 있어 모든 쓰레드가 공유한다. | `static` 변수는 **공유**된다. 쓰레드마다 따로 있는 것은 Stack(지역 변수)이다. |
| 2 | O | 새 쓰레드(새 Stack)를 생성하는 것은 `start()`뿐이다. | |

</details>

---

[🏠 12주차 학습 가이드](README.md) · 다음: [12-2. 쓰레드 동기화 ▶](12-2-thread-synchronization.md)
