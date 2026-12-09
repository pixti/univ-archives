# 12주차 예제 코드

[🏠 12주차 학습 가이드](../README.md)

강의 자료(`10-쓰레드/`)의 코드를 실행할 수 있는 파일로 정리하였다. 노트([12-1](../12-1-thread-basics.md) · [12-2](../12-2-thread-synchronization.md) · [12-3](../12-3-multithreaded-servers.md))로 개념을 먼저 익힌 뒤, 여기서 코드를 실행하며 결과를 확인한다.

강의 코드에서 바꾼 공통 사항

- 강의 코드는 여러 파일이 `TimerThread`, `SumThread`, `Counter`, `CounterThread`, `ReadData`, `SendData`, `ClientHandler`, `ClientsList` 같은 **같은 이름의 클래스**를 최상위 클래스로 따로 선언한다. 한 폴더에서 함께 컴파일할 수 있도록 각 파일의 public 클래스 안에 **static 중첩 클래스**로 넣었다. 동작은 같다.
- 들여쓰기를 공백 4칸으로 맞추고, 파일 인코딩을 EUC-KR에서 UTF-8로 바꾸었다.
- 💡 표시는 강의 코드에 없는, 확인용으로 덧붙인 코드이다.

| 파일 | 노트 | 내용 |
|---|---|---|
| [TestThread.java](#testthread-thread-클래스-상속) | 12-1 | Thread 클래스 상속으로 쓰레드 만들기, 1초마다 카운트 |
| [TestRunnable.java](#testrunnable-runnable-인터페이스-구현) | 12-1 | Runnable 인터페이스 구현으로 쓰레드 만들기 |
| [ThreadSumMul.java](#threadsummul-쓰레드-2개-동시-실행) | 12-1 | 더하기 쓰레드와 곱하기 쓰레드를 동시에 실행, 출력 순서가 매번 다름 |
| [ThreadSumMulRunnable.java](#threadsummulrunnable-runnable로-다시-작성) | 12-1 | 💡 슬라이드 문제: ThreadSumMul을 Runnable로 다시 작성 |
| [ThreadInterrupt.java](#threadinterrupt-interrupt로-종료) | 12-1 | 💡 슬라이드 코드: `interrupt()`로 다른 쓰레드 종료 |
| [ThreadFlag.java](#threadflag-flag로-종료) | 12-1 | flag로 다른 쓰레드 종료 |
| [ExampleNonJoin.java · ExampleJoin.java](#examplenonjoin--examplejoin-join으로-종료-대기) | 12-1 | `join()` 없이 `sum: 0` / `join()`으로 `sum: 500500` |
| [ThreadNonSync.java](#threadnonsync-동기화하지-않은-출금) | 12-2 | 💡 슬라이드 코드: 동기화하지 않은 출금, 잔액이 음수가 됨 |
| [ThreadSync.java](#threadsync-synchronized-메소드로-동기화한-출금) | 12-2 | `synchronized` 메소드로 동기화한 출금 |
| [ThreadSyncScope.java](#threadsyncscope-동기화-범위-thread-상속) | 12-2 | 동기화 범위: 객체 1개 공유 / 객체 1개씩 (Thread 상속) |
| [ThreadSyncScopeRun.java](#threadsyncscoperun-동기화-범위-runnable) | 12-2 | 동기화 범위: Runnable 과 Counter 개수에 따른 세 경우 |
| [ThreadSyncScopeRunModi.java](#threadsyncscoperunmodi-counter를-runnable-안에서-생성) | 12-2 | 동기화 범위: Counter를 Runnable 안에서 `new` |
| [EchoServer_MultiThread.java · EchoClient_TCP.java](#echoserver_multithread--echoclient_tcp-멀티-쓰레드-에코-서버) | 12-3 | 클라이언트마다 쓰레드를 붙이는 에코 서버 |
| [ChatServerSimple_MultiThread.java · ChatClient_MultiThread.java](#chatserversimple_multithread--chatclient_multithread-11-채팅) | 12-3 | 송신 · 수신 쓰레드를 나눈 1:1 채팅 |
| [ChatServer_MultiThread_Sync.java · ChatClient_MultiThread_Sync.java](#chatserver_multithread_sync--chatclient_multithread_sync-다중-채팅-서버) | 12-3 | 클라이언트 목록을 synchronized로 관리하는 다중 채팅 |
| [ChatServer_MultiThread_SyncOld.java](#chatserver_multithread_syncold-다중-채팅-서버-이전-버전) | 12-3 | 다중 채팅 서버 이전 버전 (원본 `ChatServer_MultiThread_Sync(기존).java`) |

**컴파일 · 실행** (이 폴더에서)

```bash
javac -encoding UTF-8 -d out *.java
java -Dstdout.encoding=UTF-8 -cp out ThreadSync
```

- `Thread.getId()`를 쓰는 `ThreadSyncScope*` 3개 파일은 JDK 19 이후에서 컴파일하면 `Note: ... uses or overrides a deprecated API.`가 나온다. 경고일 뿐 실행에는 문제가 없다(새 메소드 이름은 `threadId()`).
- ⚠ **주의:** 쓰레드 예제는 **실행할 때마다 출력 순서가 달라질 수 있다.** 아래 실행 결과는 JDK 25 · Windows에서 실제로 실행한 한 예이다.

---

## TestThread: Thread 클래스 상속

`12-1 쓰레드 기초` · 📄 [`TestThread.java`](TestThread.java)

<!-- code: TestThread.java -->
```java
public class TestThread {

    // 쓰레드 클래스 정의 : Thread 를 상속하고 run() 을 오버라이딩
    static class TimerThread extends Thread {
        int n = 0;

        @Override
        public void run() {                    // 쓰레드 코드
            System.out.println("쓰레드 실행");
            while (true) {                     // 무한루프 실행
                System.out.println(n);
                n++;
                try {
                    sleep(1000);               // 1초 동안 잠을 잔 후 깨어남 (Thread 의 메소드라 바로 호출)
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    public static void main(String[] args) {
        TimerThread th = new TimerThread();    // 쓰레드 객체 생성
        th.start();                            // 쓰레드 시작 → JVM 이 run() 을 호출
    }
}
```
<!-- /code -->

**실행 결과** (4.5초 뒤 강제 종료)

```text
쓰레드 실행
0
1
2
3
4
```

- `Thread`를 상속한 `TimerThread`의 `run()`이 쓰레드 코드이다. `main()`은 `th.start()`만 호출하고, 실제로 `run()`을 호출하는 것은 JVM이다.
- `main()`은 `start()` 직후 끝나지만 TimerThread가 살아 있으므로 프로그램은 끝나지 않는다. 자바 프로그램은 마지막 쓰레드가 끝나야 종료한다. 무한 루프이므로 **Ctrl+C로 끝낸다.**
- `sleep()`은 Thread의 static 메소드라 Thread를 상속한 클래스에서는 이름만으로 호출할 수 있다. `sleep()`은 checked 예외인 `InterruptedException`을 던지므로 try-catch가 필요하다.

## TestRunnable: Runnable 인터페이스 구현

`12-1 쓰레드 기초` · 📄 [`TestRunnable.java`](TestRunnable.java)

<!-- code: TestRunnable.java -->
```java
public class TestRunnable {

    // Runnable 을 구현한 클래스 : 쓰레드가 "할 일"(run) 만 가지고 있다
    static class TimerRunnable implements Runnable {
        int n = 0;

        @Override
        public void run() {
            System.out.println("쓰레드 실행");
            while (true) {                     // 무한루프 실행
                System.out.println(n);
                n++;
                try {
                    Thread.sleep(1000);        // Thread 를 상속하지 않았으므로 Thread.sleep() 으로 호출
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    public static void main(String[] args) {
        Runnable r = new TimerRunnable();
        Thread th = new Thread(r);             // 쓰레드 객체는 직접 만들어야 한다
        th.start();
    }
}
```
<!-- /code -->

**실행 결과** (3.5초 뒤 강제 종료)

```text
쓰레드 실행
0
1
2
3
```

- TestThread와 결과가 같다. 다른 점은 쓰레드 객체를 `new Thread(r)`로 **직접 만든다는 것**과, Thread를 상속하지 않았으므로 `Thread.sleep()`으로 부른다는 것이다.
- `TimerRunnable`은 다른 클래스를 상속하면서 `implements Runnable`을 함께 쓸 수 있다. 그래서 Runnable 방식을 권장한다.

## ThreadSumMul: 쓰레드 2개 동시 실행

`12-1 쓰레드 기초` · 📄 [`ThreadSumMul.java`](ThreadSumMul.java)

<!-- code: ThreadSumMul.java -->
```java
public class ThreadSumMul {

    static class ThreadSum extends Thread {
        @Override
        public void run() {
            // 1부터 10까지 더해서 결과 출력하기
            int sum = 0;
            for (int i = 1; i <= 10; i++) {
                sum = sum + i;
                System.out.println(i + "더하기: " + sum);
            }
            System.out.println("1~10 합계 결과: " + sum);
        }
    }

    static class ThreadMul extends Thread {
        @Override
        public void run() {
            // 1부터 10까지 곱해서 결과 출력하기
            int multiply = 1;
            for (int i = 1; i <= 10; i++) {
                multiply = multiply * i;
                System.out.println(i + "곱하기: " + multiply);
            }
            System.out.println("1~10 곱하기 결과: " + multiply);
        }
    }

    public static void main(String[] args) {
        ThreadSum ths = new ThreadSum();
        ths.start();

        ThreadMul thm = new ThreadMul();
        thm.start();
    }
}
```
<!-- /code -->

**실행 결과** (실행할 때마다 다르다)

```text
1더하기: 1
2더하기: 3
1곱하기: 1
2곱하기: 2
3곱하기: 6
4곱하기: 24
5곱하기: 120
3더하기: 6
4더하기: 10
6곱하기: 720
5더하기: 15
7곱하기: 5040
6더하기: 21
7더하기: 28
8더하기: 36
9더하기: 45
10더하기: 55
8곱하기: 40320
9곱하기: 362880
10곱하기: 3628800
1~10 합계 결과: 55
1~10 곱하기 결과: 3628800
```

다른 실행에서는 처음 몇 줄이 이렇게 나왔다.

```text
(실행 A) 1곱하기: 1 → 2곱하기: 2 → 3곱하기: 6 → 1더하기: 1 → 4곱하기: 24 → 2더하기: 3 → ...
(실행 B) 1곱하기: 1 → 1더하기: 1 → 2더하기: 3 → 2곱하기: 2 → 3더하기: 6 → 4더하기: 10 → ...
```

- `ths.start()`를 먼저 불렀다고 더하기 쓰레드가 먼저 끝나는 것이 아니다. 두 쓰레드가 동시에 실행되고, 언제 어느 쓰레드가 CPU를 쓰는지는 JVM과 OS의 스케줄링이 정한다. 그래서 **섞이는 순서가 매번 다르다.**
- 각 쓰레드 안의 순서(1더하기 → 2더하기 → … → 합계 결과)는 항상 지켜진다. 결과 값(55, 3628800)도 항상 같다. 두 쓰레드가 공유하는 데이터가 없기 때문이다(`sum`, `multiply`는 각자의 지역 변수 → 각자의 Stack).

## ThreadSumMulRunnable: Runnable로 다시 작성

`12-1 쓰레드 기초` · 📄 [`ThreadSumMulRunnable.java`](ThreadSumMulRunnable.java)

슬라이드 29쪽 문제 "Thread 클래스를 상속받아 작성한 코드(ThreadSumMul.java)를 Runnable 인터페이스로 다시 작성하시오."의 풀이이다(강의 코드 폴더에는 없음).

<!-- code: ThreadSumMulRunnable.java -->
```java
public class ThreadSumMulRunnable {

    static class SumRunnable implements Runnable {
        @Override
        public void run() {
            int sum = 0;
            for (int i = 1; i <= 10; i++) {
                sum = sum + i;
                System.out.println(i + "더하기: " + sum);
            }
            System.out.println("1~10 합계 결과: " + sum);
        }
    }

    static class MulRunnable implements Runnable {
        @Override
        public void run() {
            int multiply = 1;
            for (int i = 1; i <= 10; i++) {
                multiply = multiply * i;
                System.out.println(i + "곱하기: " + multiply);
            }
            System.out.println("1~10 곱하기 결과: " + multiply);
        }
    }

    public static void main(String[] args) {
        Thread ths = new Thread(new SumRunnable());    // Runnable 객체를 Thread 생성자에 넘긴다
        ths.start();

        Thread thm = new Thread(new MulRunnable());
        thm.start();
    }
}
```
<!-- /code -->

**실행 결과** (실행할 때마다 다르다)

```text
1더하기: 1
1곱하기: 1
2더하기: 3
2곱하기: 2
3더하기: 6
3곱하기: 6
4더하기: 10
4곱하기: 24
5더하기: 15
6더하기: 21
7더하기: 28
8더하기: 36
9더하기: 45
10더하기: 55
5곱하기: 120
6곱하기: 720
7곱하기: 5040
8곱하기: 40320
9곱하기: 362880
10곱하기: 3628800
1~10 합계 결과: 55
1~10 곱하기 결과: 3628800
```

- 바뀌는 곳은 ① `extends Thread` → `implements Runnable`, ② `new ThreadSum()` → `new Thread(new SumRunnable())` 두 가지뿐이다.

## ThreadInterrupt: interrupt()로 종료

`12-1 쓰레드 기초` · 📄 [`ThreadInterrupt.java`](ThreadInterrupt.java)

슬라이드 34쪽 코드로 만든 파일이다(강의 코드 폴더에는 없음).

<!-- code: ThreadInterrupt.java -->
```java
public class ThreadInterrupt {

    static class TimerThread extends Thread {
        int n = 0;

        @Override
        public void run() {
            while (true) {
                System.out.println(n);         // 화면에 카운트 값 출력
                n++;
                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    System.out.println("InterruptedException 발생 → run() 에서 return");   // 💡 확인용
                    return;                    // 예외를 받고 스스로 리턴하여 종료
                }
            }
        }
    }

    public static void main(String[] args) {
        TimerThread th = new TimerThread();
        th.start();

        th.interrupt();                        // TimerThread 강제 종료 (요청)
    }
}
```
<!-- /code -->

**실행 결과** (3번 실행, 모두 같음)

```text
0
InterruptedException 발생 → run() 에서 return
```

- main이 `start()` 직후 `interrupt()`를 부르므로, TimerThread는 `0`을 출력하고 `sleep()`에 들어가자마자 `InterruptedException`을 받는다(인터럽트가 `sleep()` 전에 걸렸어도, `sleep()`이 시작할 때 인터럽트 상태를 확인하고 바로 예외를 던진다).
- catch에서 `return`하여 `run()`이 끝나므로 쓰레드가 종료한다. ⚠ catch에서 `return`하지 않으면 while 루프가 계속 돌아 쓰레드는 종료하지 않는다. `interrupt()`는 "종료 요청"이고, 종료는 쓰레드가 스스로 한다.

## ThreadFlag: flag로 종료

`12-1 쓰레드 기초` · 📄 [`ThreadFlag.java`](ThreadFlag.java)

강의 코드의 `ThreadFlag`는 public이 아닌 클래스였다. 파일 이름과 맞추어 public으로 하였다.

<!-- code: ThreadFlag.java -->
```java
public class ThreadFlag {

    static class TimerThread extends Thread {
        int n = 0;
        boolean flag = false;                  // false 로 초기화

        public void finish() {
            flag = true;
        }

        @Override
        public void run() {
            while (true) {
                System.out.println(n);         // 화면에 카운트 값 출력
                n++;
                try {
                    sleep(1000);
                    if (flag == true)
                        return;                // 쓰레드 종료
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    public static void main(String[] args) {
        TimerThread th = new TimerThread();
        th.start();

        th.finish();                           // TimerThread 강제 종료 (flag = true)
    }
}
```
<!-- /code -->

**실행 결과** (3번 실행, 모두 같음. 약 1.15초 뒤 종료)

```text
0
```

- main이 `start()` 직후 `finish()`로 flag를 true로 만든다. TimerThread는 `0`을 출력하고 1초 잔 뒤 flag를 확인하여 `return`한다.
- interrupt 방식과 달리 `sleep(1000)`이 끝날 때까지 기다린 뒤에 끝난다(그래서 약 1초 뒤 종료).
- 💡 여러 쓰레드가 보는 flag는 `volatile boolean flag`로 선언하는 것이 안전하다([12-1 노트](../12-1-thread-basics.md#다른-쓰레드-종료-2-flag-사용)).

## ExampleNonJoin · ExampleJoin: join()으로 종료 대기

`12-1 쓰레드 기초` · 📄 [`ExampleNonJoin.java`](ExampleNonJoin.java) · [`ExampleJoin.java`](ExampleJoin.java)

<!-- code: ExampleNonJoin.java#main -->
```java
public static void main(String[] args) {
    SumThread sumThread = new SumThread();
    sumThread.start();

    System.out.println("sum: " + sumThread.getSum());   // 계산이 끝나기 전에 읽는다
}
```
<!-- /code -->

<!-- code: ExampleJoin.java#main -->
```java
public static void main(String[] args) {
    SumThread sumThread = new SumThread();
    sumThread.start();

    try {
        sumThread.join();                  // sumThread 가 끝날 때까지 main 쓰레드가 대기
    } catch (InterruptedException e) {
        e.printStackTrace();
    }

    System.out.println("sum: " + sumThread.getSum());
}
```
<!-- /code -->

두 파일의 `SumThread`(1\~1000을 `sum`에 더함)는 같다.

<!-- code: ExampleJoin.java#SumThread -->
```java
static class SumThread extends Thread {
    private long sum = 0;

    public long getSum() {
        return sum;
    }

    @Override
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            sum += i;
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
$ java ExampleNonJoin      (20번 실행, 20번 모두)
sum: 0
$ java ExampleJoin         (5번 실행, 5번 모두)
sum: 500500
```

- ExampleNonJoin은 main이 `start()` 직후 `getSum()`을 읽는다. 새 쓰레드가 계산을 시작하기도 전이므로 `0`이 나온다. ⚠ 이것은 보장된 값이 아니다. 쓰레드가 먼저 실행되면 0 \~ 500500 사이의 다른 값이 나올 수도 있다.
- ExampleJoin은 `sumThread.join()`으로 계산 쓰레드가 끝날 때까지 기다린 뒤 읽으므로 항상 `500500`이다. 다른 쓰레드의 **결과를 받아 쓸 때** join이 필요하다.

---

## ThreadNonSync: 동기화하지 않은 출금

`12-2 쓰레드 동기화` · 📄 [`ThreadNonSync.java`](ThreadNonSync.java)

슬라이드 48쪽 코드로 만든 파일이다(강의 코드 폴더에는 동기화한 ThreadSync만 있음).

<!-- code: ThreadNonSync.java -->
```java
public class ThreadNonSync {

    static class Account {
        int balance = 1000;

        public void withdraw(int money) {      // ⚠ synchronized 없음
            if (balance >= money) {
                try {
                    Thread.sleep(1000);        // 조건 검사와 출금 사이에 다른 쓰레드가 끼어들 시간
                } catch (Exception e) {}
                balance -= money;
            }
        }
    }

    static class Withdraw implements Runnable {
        Account acc = new Account();           // Runnable 객체 하나 → 두 쓰레드가 acc 를 공유

        @Override
        public void run() {
            while (acc.balance > 0) {
                // 100, 200, 300 중의 한 값을 임의로 선택해서 출금(withdraw)
                int money = (int) (Math.random() * 3 + 1) * 100;
                acc.withdraw(money);
                System.out.println("balance:" + acc.balance);
            }
        }
    }

    public static void main(String[] args) {
        Runnable r = new Withdraw();
        Thread t1 = new Thread(r);
        Thread t2 = new Thread(r);

        t1.start();
        t2.start();
    }
}
```
<!-- /code -->

**실행 결과** (실행할 때마다 다르다. 실제 4번 실행)

```text
(1회) balance:700 balance:700 balance:600 balance:600 balance:500 balance:400 balance:100 balance:-100 balance:-200
(2회) balance:600 balance:600 balance:400 balance:400 balance:200 balance:200 balance:200 balance:100 balance:100 balance:100 balance:100 balance:0 balance:-100
(3회) balance:700 balance:800 balance:500 balance:500 balance:0 balance:300
(4회) balance:700 balance:700 balance:600 balance:600 balance:400 balance:300 balance:100 balance:100 balance:100 (… 100 이 여러 번) balance:0 balance:0
```

(실제로는 한 줄에 하나씩 출력된다. 비교하기 쉽게 한 줄로 모았다.)

- ★ 1 · 2회에서 잔액이 **음수**가 되었다. 두 쓰레드가 같은 `Account`를 공유하는데(Runnable 객체 `r` 하나로 Thread 2개), 한 쓰레드가 `if (balance >= money)`를 통과하고 `sleep(1000)` 하는 동안 다른 쓰레드도 같은 조건을 통과해 둘 다 출금하기 때문이다.
- 3회의 `700 → 800`은 잔액이 늘어난 것처럼 보인다. 1000원에서 두 쓰레드가 300원, 200원을 동시에 빼면서 `balance -= money`(읽기 → 빼기 → 저장)가 겹쳐 한쪽 결과가 다른 쪽 결과를 덮어쓴 것이다(갱신 손실). 마지막 `0 → 300`도 출력용 문자열을 만든 시점과 실제로 출력한 순서가 엇갈린 것이다.
- 4회처럼 우연히 음수가 나오지 않는 실행도 있다. **동기화 문제는 "항상" 나는 것이 아니라 "날 수 있는" 것**이라 찾기 어렵다.
- 잔액이 100원일 때 200 · 300원을 고르면 `if`에서 걸러져 출금되지 않고 잔액만 출력하므로 `balance:100`이 여러 번 나온다.

## ThreadSync: synchronized 메소드로 동기화한 출금

`12-2 쓰레드 동기화` · 📄 [`ThreadSync.java`](ThreadSync.java)

<!-- code: ThreadSync.java#Account -->
```java
static class Account {
    int balance = 1000;

    // synchronized 키워드를 추가하여 간단히 동기화 문제 해결
    public synchronized void withdraw(int money) {
        if (balance >= money) {
            try {
                Thread.sleep(1000);
            } catch (Exception e) {}
            balance -= money;
        }
    }
}
```
<!-- /code -->

`Withdraw`와 `main()`은 ThreadNonSync와 같다.

**실행 결과** (실행할 때마다 다르다. 실제 4번 실행)

```text
(1회) balance:900 balance:800 balance:700 balance:500 balance:400 balance:300 balance:0 balance:0
(2회) balance:900 balance:600 balance:500 balance:300 balance:0 balance:0
(3회) balance:700 balance:600 balance:500 balance:300 balance:0 balance:0
(4회) balance:700 balance:600 balance:300 balance:100 balance:0 balance:0
```

- 출금 금액은 매번 다르지만 **잔액은 항상 줄어들기만 하고, 음수가 되지 않고 0으로 끝난다.** `withdraw()`에 synchronized를 붙여 "잔액 확인 → 출금"을 한 쓰레드가 끊김 없이 실행하기 때문이다. 다른 쓰레드는 `withdraw()` 앞에서 기다린다.
- 마지막의 `balance:0`이 두 번인 것은 두 쓰레드가 각자 출력하기 때문이다(출력문은 synchronized 밖).
- 블록 방식(`synchronized (this) { ... }`)으로 바꿔도 결과는 같다([12-2 노트](../12-2-thread-synchronization.md#예제-동기화한-출금-threadsync)).

## ThreadSyncScope: 동기화 범위 (Thread 상속)

`12-2 쓰레드 동기화` · 📄 [`ThreadSyncScope.java`](ThreadSyncScope.java)

강의 코드는 (2)의 `main()`을 주석으로 넣어 두고 바꿔 가며 실행한다. 한 번에 두 경우를 볼 수 있도록 `shared()` · `separate()` 메소드로 나누고, 출력이 섞이지 않게 `join()`으로 기다리게 하였다.

<!-- code: ThreadSyncScope.java -->
```java
public class ThreadSyncScope {

    static class Counter {
        long count = 0;

        public synchronized void add(long value) {
            this.count += value;
            System.out.println(Thread.currentThread().getId() + " : " + this.count);
        }
    }

    static class CounterThread extends Thread {
        protected Counter counter = null;

        public CounterThread(Counter counter) {
            this.counter = counter;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                counter.add(i);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("---- (1) 쓰레드 2개 생성, 객체 1개 공유 사용 ----");
        shared();
        System.out.println("---- (2) 쓰레드 2개 생성, 객체 1개씩 독립적 사용 ----");
        separate();
    }

    // (1) 쓰레드 2개 생성, 객체 1개 공유 사용 → 동기화 제공
    static void shared() throws InterruptedException {
        Counter counter = new Counter();
        Thread threadA = new CounterThread(counter);
        Thread threadB = new CounterThread(counter);

        threadA.start();
        threadB.start();
        threadA.join();                        // 💡 (2) 의 출력과 섞이지 않도록 기다림
        threadB.join();
    }

    // (2) 쓰레드 2개 생성, 객체 1개씩 독립적 사용 → 서로 상관없이 동작
    static void separate() throws InterruptedException {
        Counter counter1 = new Counter();
        Counter counter2 = new Counter();
        Thread threadA = new CounterThread(counter1);
        Thread threadB = new CounterThread(counter2);

        threadA.start();
        threadB.start();
        threadA.join();
        threadB.join();
    }
}
```
<!-- /code -->

**실행 결과** (실행할 때마다 다르다. 앞 숫자 = 쓰레드 ID, 뒤 숫자 = count)

```text
---- (1) 쓰레드 2개 생성, 객체 1개 공유 사용 ----
35 : 0
35 : 1
35 : 3
35 : 6
35 : 10
35 : 15
35 : 21
35 : 28
35 : 36
35 : 45
36 : 45
36 : 46
36 : 48
36 : 51
36 : 55
36 : 60
36 : 66
36 : 73
36 : 81
36 : 90
---- (2) 쓰레드 2개 생성, 객체 1개씩 독립적 사용 ----
37 : 0
38 : 0
37 : 1
37 : 3
37 : 6
37 : 10
37 : 15
37 : 21
37 : 28
37 : 36
38 : 1
37 : 45
38 : 3
38 : 6
38 : 10
38 : 15
38 : 21
38 : 28
38 : 36
38 : 45
```

다른 실행의 (1)은 이렇게 번갈아 나왔다.

```text
35 : 0  35 : 1  35 : 3  36 : 3  36 : 4  36 : 6  36 : 9  36 : 13  35 : 16  35 : 20  ...  36 : 81  36 : 90
```

- (1) 두 쓰레드가 **같은 counter**에 더하므로 count가 0부터 **90**(= 45 × 2)까지 이어서 늘어난다. 어느 쓰레드가 몇 번 이어서 실행되는지는 매번 다르지만, `add()`가 synchronized라 count가 꼬이지 않는다.
- (2) 각 쓰레드가 **자기 counter**에 더하므로 둘 다 0부터 **45**까지 따로 늘어난다. 서로 공유하지 않으므로 기다리지도 않는다(두 쓰레드의 줄이 마구 섞인다).

## ThreadSyncScopeRun: 동기화 범위 (Runnable)

`12-2 쓰레드 동기화` · 📄 [`ThreadSyncScopeRun.java`](ThreadSyncScopeRun.java)

강의 코드는 (2) · (3)의 `main()`을 주석으로 넣어 두었다. ThreadSyncScope처럼 세 경우를 메소드로 나누었다.

<!-- code: ThreadSyncScopeRun.java#main,oneRunnable,twoRunnablesSharedCounter,twoRunnablesTwoCounters -->
```java
public static void main(String[] args) throws InterruptedException {
    System.out.println("---- (1) Runnable 1개, Counter 1개 ----");
    oneRunnable();
    System.out.println("---- (2) Runnable 2개, Counter 1개 공유 ----");
    twoRunnablesSharedCounter();
    System.out.println("---- (3) Runnable 2개, Counter 2개 ----");
    twoRunnablesTwoCounters();
}

// (1) 같은 Runnable 객체로 쓰레드 2개 → Counter 1개 공유
static void oneRunnable() throws InterruptedException {
    Counter counter = new Counter();
    Runnable rA = new CounterThread(counter);
    Thread threadA = new Thread(rA);
    Thread threadB = new Thread(rA);

    threadA.start();
    threadB.start();
    threadA.join();                        // 💡 다음 경우의 출력과 섞이지 않도록 기다림
    threadB.join();
}

// (2) Runnable 객체는 2개지만 같은 Counter 를 넘김 → Counter 1개 공유
static void twoRunnablesSharedCounter() throws InterruptedException {
    Counter counter = new Counter();
    Runnable rA = new CounterThread(counter);
    Runnable rB = new CounterThread(counter);
    Thread threadA = new Thread(rA);
    Thread threadB = new Thread(rB);

    threadA.start();
    threadB.start();
    threadA.join();
    threadB.join();
}

// (3) Runnable 2개, Counter 2개 → 공유하지 않음
static void twoRunnablesTwoCounters() throws InterruptedException {
    Counter counter1 = new Counter();
    Counter counter2 = new Counter();
    Runnable rA = new CounterThread(counter1);
    Runnable rB = new CounterThread(counter2);
    Thread threadA = new Thread(rA);
    Thread threadB = new Thread(rB);

    threadA.start();
    threadB.start();
    threadA.join();
    threadB.join();
}
```
<!-- /code -->

`Counter`는 ThreadSyncScope와 같고, `CounterThread`는 `extends Thread` 대신 `implements Runnable`이다.

**실행 결과** (실행할 때마다 다르다)

```text
---- (1) Runnable 1개, Counter 1개 ----
35 : 0
35 : 1
35 : 3
35 : 6
35 : 10
36 : 10
36 : 11
36 : 13
36 : 16
36 : 20
36 : 25
36 : 31
36 : 38
36 : 46
36 : 55
35 : 60
35 : 66
35 : 73
35 : 81
35 : 90
---- (2) Runnable 2개, Counter 1개 공유 ----
37 : 0
37 : 1
37 : 3
37 : 6
37 : 10
37 : 15
37 : 21
37 : 28
37 : 36
37 : 45
38 : 45
38 : 46
38 : 48
38 : 51
38 : 55
38 : 60
38 : 66
38 : 73
38 : 81
38 : 90
---- (3) Runnable 2개, Counter 2개 ----
39 : 0
39 : 1
39 : 3
40 : 0
40 : 1
39 : 6
40 : 3
39 : 10
39 : 15
39 : 21
39 : 28
40 : 6
40 : 10
40 : 15
40 : 21
40 : 28
40 : 36
40 : 45
39 : 36
39 : 45
```

- (1) · (2)는 Counter가 1개라 공유 → 90에서 끝난다. (3)은 Counter가 2개 → 각자 45에서 끝난다.
- 쓰레드 개수나 Runnable 개수가 아니라 **공유하는 객체(Counter)가 몇 개인가**가 동기화 범위를 정한다.

## ThreadSyncScopeRunModi: Counter를 Runnable 안에서 생성

`12-2 쓰레드 동기화` · 📄 [`ThreadSyncScopeRunModi.java`](ThreadSyncScopeRunModi.java)

<!-- code: ThreadSyncScopeRunModi.java#CounterThread,oneRunnable,twoRunnables -->
```java
static class CounterThread implements Runnable {
    protected Counter counter = new Counter();   // Runnable 객체마다 Counter 가 하나씩 생긴다

    @Override
    public void run() {
        for (int i = 0; i < 10; i++) {
            counter.add(i);
        }
    }
}

// (1) Runnable 1개 → 그 안의 Counter 1개를 두 쓰레드가 공유
static void oneRunnable() throws InterruptedException {
    Runnable rA = new CounterThread();
    Thread threadA = new Thread(rA);
    Thread threadB = new Thread(rA);

    threadA.start();
    threadB.start();
    threadA.join();                        // 💡 (2) 의 출력과 섞이지 않도록 기다림
    threadB.join();
}

// (2) Runnable 2개 → Counter 도 2개, 공유하지 않음
static void twoRunnables() throws InterruptedException {
    Runnable rA = new CounterThread();
    Runnable rB = new CounterThread();
    Thread threadA = new Thread(rA);
    Thread threadB = new Thread(rB);

    threadA.start();
    threadB.start();
    threadA.join();
    threadB.join();
}
```
<!-- /code -->

**실행 결과** (실행할 때마다 다르다)

```text
---- (1) Runnable 1개로 쓰레드 2개 ----
35 : 0
35 : 1
35 : 3
35 : 6
35 : 10
35 : 15
35 : 21
35 : 28
35 : 36
35 : 45
36 : 45
36 : 46
36 : 48
36 : 51
36 : 55
36 : 60
36 : 66
36 : 73
36 : 81
36 : 90
---- (2) Runnable 2개로 쓰레드 2개 ----
37 : 0
38 : 0
38 : 1
38 : 3
38 : 6
37 : 1
37 : 3
37 : 6
37 : 10
37 : 15
37 : 21
38 : 10
37 : 28
37 : 36
37 : 45
38 : 15
38 : 21
38 : 28
38 : 36
38 : 45
```

- Counter를 생성자로 받지 않고 `CounterThread`의 필드에서 `new Counter()`로 만든다. **Runnable 객체 1개 = Counter 1개**가 된다.
- (1) Runnable 1개를 두 Thread에 넘기면, 두 쓰레드는 같은 Runnable 객체의 `run()`을 실행하므로 그 안의 counter도 공유한다 → 90.
- (2) Runnable 2개면 Counter도 2개 → 각자 45.

---

## EchoServer_MultiThread · EchoClient_TCP: 멀티 쓰레드 에코 서버

`12-3 멀티쓰레드 서버` · 📄 [`EchoServer_MultiThread.java`](EchoServer_MultiThread.java) · [`EchoClient_TCP.java`](EchoClient_TCP.java)

<!-- code: EchoServer_MultiThread.java -->
```java
import java.io.*;
import java.net.*;

public class EchoServer_MultiThread {

    public static final int PORT = 5000;

    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        int cnt = 0;

        try {
            listenSocket = new ServerSocket(PORT);
            System.out.println("Waiting for connection...");

            while (true) {
                commSocket = listenSocket.accept();   // 대기 소켓 : 메인 쓰레드
                cnt++;

                System.out.println("Connection received from " + commSocket.getInetAddress().getHostName() + " : " + commSocket.getPort());

                ClientHandler cliHandler = new ClientHandler(commSocket, cnt);   // 통신 소켓 : 클라이언트마다 쓰레드
                cliHandler.start();
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (listenSocket != null) {
                try {
                    listenSocket.close();
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }
    }

    static class ClientHandler extends Thread {
        private Socket commSocket;
        private int cliID;

        ClientHandler(Socket commSocket, int cliID) {
            this.commSocket = commSocket;
            this.cliID = cliID;
        }

        @Override
        public void run() {
            InputStream is;
            OutputStream os;
            BufferedReader br;
            BufferedWriter bw;
            String readBuf;

            try {
                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {
                    System.out.println("Client #" + cliID + ": " + readBuf);
                    if (readBuf.equals("quit")) break;
                    bw.write(readBuf + "\r\n");
                    bw.flush();
                }

                System.out.println("Client #" + cliID + ": " + "Socket closing");
                commSocket.close();
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }
}
```
<!-- /code -->

<!-- code: EchoClient_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoClient_TCP {

    public static final String HOST = "localhost";
    public static final int PORT = 5000;

    public static void main(String args[]) {
        Socket cliSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;

        try {
            cliSocket = new Socket(HOST, PORT);
            System.out.println("Connection successful");

            is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");
                bw.flush();

                if (writeBuf.equals("quit")) break;

                readBuf = br.readLine();
                System.out.println("RX Message: " + readBuf);
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();   // 강의 코드 : null 검사 없음
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 방법**: 터미널 세 개를 연다. **서버를 먼저** 실행하고, 다른 두 터미널에서 클라이언트를 하나씩 실행한다.

```bash
java -Dstdout.encoding=UTF-8 -cp out EchoServer_MultiThread     # 터미널 1
java -Dstdout.encoding=UTF-8 -cp out EchoClient_TCP             # 터미널 2, 3
```

**실행 결과** (클라이언트 1: `hello`, `안녕하세요`, `quit` 입력 / 클라이언트 2: 1번이 접속해 있는 동안 `hi from client 2`, `quit` 입력)

서버

```text
Waiting for connection...
Connection received from 127.0.0.1 : 50120
Connection received from 127.0.0.1 : 50121
Client #1: hello
Client #2: hi from client 2
Client #2: quit
Client #2: Socket closing
Client #1: 안녕하세요
Client #1: quit
Client #1: Socket closing
```

클라이언트 1

```text
Connection successful
Input Message: RX Message: hello
Input Message: RX Message: 안녕하세요
Input Message:
```

클라이언트 2

```text
Connection successful
Input Message: RX Message: hi from client 2
Input Message:
```

(키보드 대신 파이프로 입력을 넣어서 입력한 글자는 화면에 찍히지 않았다. 직접 입력하면 `Input Message: hello` 다음 줄에 `RX Message: hello`가 나온다.)

- 두 클라이언트가 동시에 접속해 있고, **나중에 접속한 2번이 먼저 서비스받고 먼저 끝났다.** 1번이 입력하지 않는 동안 1번의 ClientHandler 쓰레드만 `readLine()`에서 기다리고, 메인 쓰레드와 2번의 쓰레드는 계속 동작하기 때문이다.
- 클라이언트 번호(`cnt`)는 메인 쓰레드만 바꾸고, 각 ClientHandler는 생성자로 받은 자기 번호(`cliID`)만 쓰므로 공유 데이터가 없다 → 동기화가 필요 없다.
- `getHostName()`은 IP 주소의 이름을 찾지 못하면 IP 문자열을 그대로 돌려준다(이 실행에서는 `127.0.0.1`). 포트 번호(50120 등)는 클라이언트 쪽의 임시 포트라 매번 다르다.
- 강의 코드의 클라이언트 `finally`는 `cliSocket`이 null인지 검사하지 않아, 서버가 없을 때 `NullPointerException`이 났다. `if (cliSocket != null)`을 추가하였다.

## ChatServerSimple_MultiThread · ChatClient_MultiThread: 1:1 채팅

`12-3 멀티쓰레드 서버` · 📄 [`ChatServerSimple_MultiThread.java`](ChatServerSimple_MultiThread.java) · [`ChatClient_MultiThread.java`](ChatClient_MultiThread.java)

<!-- code: ChatServerSimple_MultiThread.java -->
```java
import java.io.*;
import java.net.*;

public class ChatServerSimple_MultiThread {

    public static final int PORT = 5000;

    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;

        try {
            listenSocket = new ServerSocket(PORT);
            System.out.println("Waiting for connection...");

            commSocket = listenSocket.accept();      // 클라이언트 1개만 받는다
            System.err.println();
            System.err.println("Connection successful");

            ReadData rd = new ReadData(commSocket);  // 수신 담당 쓰레드
            rd.start();

            SendData sd = new SendData(commSocket);  // 송신 담당 쓰레드
            sd.start();
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (listenSocket != null) {              // 대기 소켓만 닫는다 (통신 소켓은 두 쓰레드가 계속 사용)
                try {
                    listenSocket.close();
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }
    }

    static class ReadData extends Thread {
        private Socket commSocket;

        ReadData(Socket commSocket) {
            this.commSocket = commSocket;
        }

        @Override
        public void run() {
            InputStream is;
            BufferedReader br;
            String readBuf;

            try {
                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                while ((readBuf = br.readLine()) != null) {
                    System.out.println("Client: " + readBuf);
                    System.out.println();
                }
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }

    static class SendData extends Thread {
        private Socket commSocket;

        SendData(Socket commSocket) {
            this.commSocket = commSocket;
        }

        @Override
        public void run() {
            OutputStream os;
            BufferedReader keyInput;
            BufferedWriter bw;
            String writeBuf;

            try {
                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                keyInput = new BufferedReader(new InputStreamReader(System.in));

                while (true) {
                    writeBuf = keyInput.readLine();
                    bw.write(writeBuf + "\r\n");
                    bw.flush();

                    if (writeBuf.equals("quit")) break;
                }
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }
}
```
<!-- /code -->

클라이언트는 `main()`에서 서버에 연결한 뒤 같은 모양의 ReadData · SendData 쓰레드를 시작한다(받은 줄 앞에 `Server: `를 붙인다).

<!-- code: ChatClient_MultiThread.java#main -->
```java
public static void main(String args[]) {
    Socket cliSocket = null;

    try {
        cliSocket = new Socket(HOST, PORT);
        System.out.println("Connection successful");

        ReadData rd = new ReadData(cliSocket);
        rd.start();

        SendData sd = new SendData(cliSocket);
        sd.start();
    } catch (IOException e) {
        System.err.println(e);
    }
}
```
<!-- /code -->

**실행 방법**: 터미널 두 개에서 **서버를 먼저** 실행하고 클라이언트를 실행한다. 양쪽 어디서든 언제든 입력할 수 있다.

**실행 결과** (클라이언트: `hi server` → 서버: `hello client`, `how are you?` → 클라이언트: `fine, bye` → 서버 `quit` → 클라이언트 `quit`)

서버

```text
Waiting for connection...

Connection successful
Client: hi server

Client: fine, bye

Client: quit

java.net.SocketException: Connection reset
```

클라이언트

```text
Connection successful
Server: hello client

Server: how are you?

Server: quit

```

- 서버와 클라이언트가 **차례를 지키지 않고** 메시지를 주고받는다. 서버가 두 줄을 연달아 보내도 클라이언트의 ReadData가 바로바로 출력한다. 수신 쓰레드와 송신 쓰레드가 따로 있기 때문이다.
- 강의 코드에서 main의 쓰지 않는 지역 변수(`is`, `os`, `br`, `bw`, `readBuf`)는 지웠다. `Connection successful`을 `System.err`로 찍는 것은 강의 코드 그대로이다.
- ⚠ **주의:** 양쪽 모두 `quit`을 입력해도 프로그램이 끝나지 않았다(실제 실행: 12초 timeout으로 클라이언트를 강제 종료). SendData는 `quit`을 보내고 끝나지만 **소켓을 닫지 않아** 양쪽 ReadData가 `readLine()`에서 계속 기다린다. 클라이언트를 강제 종료하자 서버의 ReadData가 `Connection reset` 예외를 받고 끝나면서 서버도 종료했다. 직접 실행할 때는 Ctrl+C로 끝낸다.
- ⚠ **주의:** 키보드 입력이 끝나면(Ctrl+Z / Ctrl+D) `readLine()`이 `null`을 돌려주고, 강의 코드는 `"null"`을 보낸 뒤 `writeBuf.equals("quit")`에서 `NullPointerException`이 난다.

## ChatServer_MultiThread_Sync · ChatClient_MultiThread_Sync: 다중 채팅 서버

`12-3 멀티쓰레드 서버` · 📄 [`ChatServer_MultiThread_Sync.java`](ChatServer_MultiThread_Sync.java) · [`ChatClient_MultiThread_Sync.java`](ChatClient_MultiThread_Sync.java)

<!-- code: ChatServer_MultiThread_Sync.java -->
```java
import java.net.*;
import java.io.*;
import java.util.*;

public class ChatServer_MultiThread_Sync {

    public static final int PORT = 5000;

    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        ClientsList cliList = new ClientsList();     // 모든 ClientHandler 쓰레드가 공유하는 객체 (Heap)

        try {
            listenSocket = new ServerSocket(PORT);
            System.out.println("Waiting for connection...");

            while (true) {
                commSocket = listenSocket.accept();

                System.out.println("Connection received from " + commSocket.getInetAddress().getHostName() + " : " + commSocket.getPort());

                ClientHandler cliHandler = new ClientHandler(commSocket, cliList);
                cliHandler.start();
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (listenSocket != null) {
                try {
                    listenSocket.close();
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }
    }

    // 클라이언트 한 명의 정보 : 통신 소켓, 출력 스트림, 닉네임
    static class ClientInfo {
        private Socket commSocket;
        private BufferedWriter bw;
        private String nickname;

        public ClientInfo(Socket commSocket) {
            this.commSocket = commSocket;
        }

        public void setCommSocket(Socket commSocket) {
            this.commSocket = commSocket;
        }

        public Socket getCommSocket() {
            return commSocket;
        }

        public void setBufferedWriter(BufferedWriter bw) {
            this.bw = bw;
        }

        public BufferedWriter getBufferedWriter() {
            return bw;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getNickname() {
            return nickname;
        }
    }

    // 현재 접속 중인 클라이언트 목록 : 추가 · 삭제 · 검색(전송)을 모두 synchronized 메소드로
    static class ClientsList {
        private ArrayList<ClientInfo> cliList;

        public ClientsList() {
            cliList = new ArrayList<ClientInfo>();
        }

        public synchronized void addClient(ClientInfo cliInfo) {
            cliList.add(cliInfo);
        }

        public synchronized void removeClient(ClientInfo cliInfo) {
            cliList.remove(cliInfo);
        }

        public synchronized void sendDataToAllClients(ClientInfo cliInfo, String msg) {
            BufferedWriter bw = null;
            try {
                for (ClientInfo aClient : cliList) {
                    if (aClient != cliInfo) {        // 보낸 사람을 뺀 모두에게
                        bw = aClient.getBufferedWriter();
                        bw.write(msg + "\r\n");
                        bw.flush();
                    }
                }
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }

    // 클라이언트 한 명을 담당하는 쓰레드
    static class ClientHandler extends Thread {
        private Socket commSocket;
        private ClientsList cliList;
        private ClientInfo cliInfo;

        public ClientHandler(Socket commSocket, ClientsList cliList) {
            this.commSocket = commSocket;
            this.cliList = cliList;
            this.cliInfo = new ClientInfo(commSocket);
        }

        @Override
        public void run() {
            InputStream is;
            OutputStream os;
            BufferedReader br;
            BufferedWriter bw;
            String readBuf;

            try {
                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                doJoin(br, bw);

                while ((readBuf = br.readLine()) != null) {
                    if (readBuf.equals("quit")) {
                        doQuit();
                        break;
                    }

                    doSend(readBuf);
                }
                commSocket.close();
            } catch (IOException e) {
                System.err.println(e);
            } finally {
                if (commSocket != null) {
                    try {
                        commSocket.close();
                    } catch (IOException e) {
                        System.out.println(e);
                    }
                }
            }
        }

        // 입장 : 첫 줄 = 닉네임, 환영 메시지, 다른 사람들에게 입장 알림, 목록에 추가
        private void doJoin(BufferedReader br, BufferedWriter bw) {
            try {
                String nickname = br.readLine();

                cliInfo.setBufferedWriter(bw);
                cliInfo.setNickname(nickname);

                bw.write("Welcome " + nickname + "\r\n");
                bw.flush();

                String msg = nickname + " entered the room";
                System.out.println(msg);
                cliList.sendDataToAllClients(cliInfo, msg);

                cliList.addClient(cliInfo);
            } catch (IOException e) {
                System.err.println(e);
            }
        }

        // 퇴장 : 다른 사람들에게 알리고 목록에서 삭제
        private void doQuit() {
            String nickname = cliInfo.getNickname();
            String msg = nickname + " left the room";
            System.out.println(msg);
            cliList.sendDataToAllClients(cliInfo, msg);

            cliList.removeClient(cliInfo);
        }

        // 메시지 전달 : "닉네임: 메시지" 를 다른 모든 클라이언트에게
        private void doSend(String data) {
            String nickname = cliInfo.getNickname();
            String msg = nickname + ": " + data;
            cliList.sendDataToAllClients(cliInfo, msg);
        }
    }
}
```
<!-- /code -->

클라이언트는 1:1 채팅 클라이언트와 같고, SendData가 처음에 닉네임을 묻는 것과 ReadData가 받은 줄을 그대로 출력하는 것만 다르다.

<!-- code: ChatClient_MultiThread_Sync.java#SendData -->
```java
static class SendData extends Thread {
    private Socket cliSocket;

    SendData(Socket cliSocket) {
        this.cliSocket = cliSocket;
    }

    @Override
    public void run() {
        OutputStream os;
        BufferedReader keyInput;
        BufferedWriter bw;
        String writeBuf;

        try {
            os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            System.out.print("Enter your nickname: ");   // 첫 번째로 보내는 줄 = 닉네임
            while (true) {
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");
                bw.flush();

                if (writeBuf.equals("quit")) break;
            }
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}
```
<!-- /code -->

**실행 방법**: 서버를 먼저 실행하고, 터미널 여러 개에서 클라이언트를 실행한다. 클라이언트는 **첫 줄에 닉네임**을 입력한다.

**실행 결과** (alice → bob → carol 순서로 접속. alice `hi everyone` → bob `hello alice` → alice `quit` → bob `alice left?` → bob `quit` → carol `quit`)

서버

```text
Waiting for connection...
Connection received from 127.0.0.1 : 55070
Connection received from 127.0.0.1 : 55071
Connection received from 127.0.0.1 : 55072
alice entered the room
bob entered the room
carol entered the room
alice left the room
bob left the room
carol left the room
```

클라이언트 1 (alice)

```text
Connection successful
Enter your nickname: Welcome alice

bob entered the room

carol entered the room

bob: hello alice

```

클라이언트 2 (bob)

```text
Connection successful
Enter your nickname: Welcome bob

carol entered the room

alice: hi everyone

alice left the room

```

클라이언트 3 (carol)

```text
Connection successful
Enter your nickname: Welcome carol

alice: hi everyone

bob: hello alice

alice left the room

bob: alice left?

bob left the room

```

- 각 클라이언트는 **자기가 보낸 메시지와 자기 입장 알림은 받지 않는다**(`aClient != cliInfo`, 입장 알림 뒤에 `addClient`). 그래서 bob은 자기보다 먼저 들어온 alice의 입장 알림을 받지 못하고, carol은 아무의 입장 알림도 받지 않는다.
- alice가 나간 뒤 bob이 보낸 `alice left?`는 carol만 받는다. alice는 이미 목록에서 삭제되었기 때문이다.
- `quit`을 입력하면 서버가 소켓을 닫고, 클라이언트의 ReadData가 `null`을 받아 끝나므로 **클라이언트 프로그램이 정상 종료한다**(실제 실행: 세 클라이언트 모두 종료 코드 0). 1:1 채팅과 다른 점이다.
- 공유 데이터는 main이 만든 `ClientsList` 객체 하나이고, 그 메소드 3개(`addClient`, `removeClient`, `sendDataToAllClients`)가 모두 synchronized이다. 같은 객체(`this`)로 잠그므로 추가 · 삭제 · 전송이 한 순간에 하나만 실행된다.
- `ClientInfo`의 `setCommSocket()` · `getCommSocket()`은 강의 코드에 있지만 쓰이지 않는다. 귓속말, 강제 퇴장 같은 기능을 붙일 때 쓸 수 있다.
- ⚠ **주의:** 클라이언트가 `quit` 없이 끊기면 목록에 남고, 그 뒤의 전송이 `Socket closed` 예외로 중간에 멈춘다. 실제로 alice를 강제 종료한 뒤 carol이 메시지 3개를 보내자 bob은 하나도 받지 못했고 서버에는 다음이 찍혔다. 고치는 방법은 [12-3 노트](../12-3-multithreaded-servers.md#동기화로-해결되지-않는-문제)에 있다.

```text
alice entered the room
bob entered the room
carol entered the room
java.net.SocketException: Connection reset      ← alice 강제 종료 (doQuit 이 불리지 않음)
java.net.SocketException: Socket closed         ← carol 의 msg1 : 목록 맨 앞의 alice 에게 쓰다 실패 → bob 에게 안 감
java.net.SocketException: Socket closed         ← msg2
java.net.SocketException: Socket closed         ← msg3
bob left the room
java.net.SocketException: Socket closed
carol left the room
java.net.SocketException: Socket closed
```

## ChatServer_MultiThread_SyncOld: 다중 채팅 서버 이전 버전

`12-3 멀티쓰레드 서버` · 📄 [`ChatServer_MultiThread_SyncOld.java`](ChatServer_MultiThread_SyncOld.java)

강의 자료의 `ChatServer_MultiThread_Sync(기존).java`이다. 파일 이름에 괄호와 한글이 있어 클래스 이름(`ChatServer_MultiThread_Sync`)과 맞지 않고 현재 버전과 이름도 겹치므로, `ChatServer_MultiThread_SyncOld`로 바꾸었다. 클라이언트는 `ChatClient_MultiThread_Sync`를 그대로 쓴다.

<!-- code: ChatServer_MultiThread_SyncOld.java#ClientsList,ClientHandler -->
```java
// 목록의 원소 = 각 클라이언트로 보내는 출력 스트림(BufferedWriter)
static class ClientsList {
    private ArrayList<BufferedWriter> cliList;

    public ClientsList() {
        cliList = new ArrayList<BufferedWriter>();
    }

    public synchronized void addClient(BufferedWriter bw) {
        cliList.add(bw);
    }

    public synchronized void removeClient(BufferedWriter bw) {
        cliList.remove(bw);
    }

    public synchronized void sendDataToAllClients(BufferedWriter fromBw, String msg) {
        try {
            for (BufferedWriter bw : cliList) {
                if (bw != fromBw) {
                    bw.write(msg + "\r\n");
                    bw.flush();
                }
            }
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}

static class ClientHandler extends Thread {
    private Socket commSocket;
    private ClientsList cliList;
    private String nickname;                    // 닉네임은 쓰레드(ClientHandler)가 들고 있다

    public ClientHandler(Socket commSocket, ClientsList cliList) {
        this.commSocket = commSocket;
        this.cliList = cliList;
    }

    @Override
    public void run() {
        InputStream is;
        OutputStream os;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf;

        try {
            is = commSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = commSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            doJoin(br, bw);

            while ((readBuf = br.readLine()) != null) {
                if (readBuf.equals("quit")) {
                    doQuit(bw);
                    break;
                }

                doSend(bw, readBuf);
            }
            commSocket.close();
        } catch (IOException e) {
            System.err.println(e);
        }
    }

    private void doJoin(BufferedReader br, BufferedWriter bw) {
        try {
            nickname = br.readLine();

            bw.write("Welcome " + nickname + "\r\n");
            bw.flush();

            String msg = nickname + " entered the room";
            System.out.println(msg);
            cliList.sendDataToAllClients(bw, msg);

            cliList.addClient(bw);
        } catch (IOException e) {
            System.err.println(e);
        }
    }

    private void doQuit(BufferedWriter bw) {
        String msg = nickname + " left the room";
        System.out.println(msg);
        cliList.sendDataToAllClients(bw, msg);

        cliList.removeClient(bw);
    }

    private void doSend(BufferedWriter bw, String data) {
        String msg = nickname + ": " + data;
        cliList.sendDataToAllClients(bw, msg);
    }
}
```
<!-- /code -->

**실행 결과**: 위 다중 채팅 서버와 같은 순서로 실행하여 **서버 · 클라이언트 출력이 글자 하나까지 같았다**(포트 번호만 다름).

| | 이전 버전 (SyncOld) | 현재 버전 (Sync) |
|---|---|---|
| 목록 원소 | `BufferedWriter` (그 클라이언트로 가는 출력 스트림) | `ClientInfo` (소켓 + 출력 스트림 + 닉네임) |
| 닉네임 보관 | `ClientHandler`의 `nickname` 필드 | `ClientInfo`의 `nickname` 필드 |
| 보낸 사람 구분 | `bw != fromBw` | `aClient != cliInfo` |
| `doQuit` · `doSend` 인자 | `BufferedWriter bw`를 넘김 | 필드 `cliInfo`를 사용 (인자 없음) |
| 소켓 정리 | `try` 안에서만 `close()` | `finally`에서도 `close()` |

- 이전 버전은 목록에 출력 스트림만 있으므로, 서버가 "누가 접속해 있는지(닉네임)"를 목록에서 알 수 없다. 현재 버전은 클라이언트 정보를 `ClientInfo` 하나로 묶어서 접속자 목록 보기, 귓속말 같은 기능을 붙이기 쉽다.
- 현재 버전은 `finally`에서도 소켓을 닫으므로 예외로 빠져나와도 소켓이 남지 않는다. 다만 두 버전 모두 끊긴 클라이언트를 목록에서 빼지 않는 문제는 같다.

---

[🏠 12주차 학습 가이드](../README.md)
