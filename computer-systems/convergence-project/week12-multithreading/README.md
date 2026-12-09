# Week 12: 멀티쓰레드

[🏠 융합프로젝트](../README.md) · **12주차 학습 가이드** · 📑 [12-1](12-1-thread-basics.md) · [12-2](12-2-thread-synchronization.md) · [12-3](12-3-multithreaded-servers.md) · [💻 예제 코드](code/README.md)

[◀ 10-4. 소켓 옵션](../week10-socket-options/10-4-socket-options.md) · 다음: [12-1. 쓰레드 기초: 동시성 기술 · 쓰레드 생성과 종료 ▶](12-1-thread-basics.md)

융합프로젝트(GA1011) 12주차 정리이다. 강의 자료 `9-멀티쓰레드`를 다룬다. 동시성 기술과 자바 쓰레드의 생성 · 종료, synchronized를 이용한 동기화를 배우고, 이를 이용해 여러 클라이언트를 동시에 처리하는 에코 서버와 채팅 서버를 만든다.

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용, 시험에 나올 내용 |
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드 오류 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명과 질문 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 12-1 | [쓰레드 기초](12-1-thread-basics.md) | 동시성 기술 4가지(멀티프로세스 · 멀티쓰레드 · 논블로킹 · 비동기 I/O), 블로킹 I/O, 자바 쓰레드와 JVM, 자바 메모리 구조(공유 영역 · 쓰레드별 영역), Thread 상속 · Runnable 구현과 비교, main 쓰레드, 쓰레드와 프로그램의 종료 시점, interrupt · flag · join |
| 12-2 | [쓰레드 동기화](12-2-thread-synchronization.md) | 임계 영역, 동기화 문제(읽기 · 더하기 · 저장 사이의 문맥 교환), 화장실 비유와 데드락, 동기화 전후 출금 예제, synchronized 메소드 · 블록과 모니터, 객체 하나당 하나의 lock, 동기화 범위(this · key1 · key2, 객체 1개 공유 vs 2개), 크리티컬 섹션 찾기 |
| 12-3 | [멀티쓰레드 서버](12-3-multithreaded-servers.md) | 멀티 쓰레드 에코 서버(대기 소켓 = main, 통신 소켓 = 쓰레드), 송신 · 수신 쓰레드를 나눈 1:1 채팅, 클라이언트 목록을 synchronized로 관리하는 다중 채팅 서버, 이전 버전과의 차이, 비정상 종료 시 문제 |

## 핵심 정리

- **동시 처리 방법**
  - 기본 소켓 서버는 블로킹 I/O(`accept()`, `readLine()`) 때문에 한 번에 한 클라이언트만 처리한다.
  - 동시 처리 방법은 멀티프로세스, **멀티쓰레드**, 논블로킹 I/O(+ select/epoll), 비동기 I/O이다.
  - 자바는 멀티프로세스를 지원하지 않는다.
- **쓰레드의 메모리 영역**
  - 쓰레드는 **Stack(지역 변수 · 매개변수)만 따로** 가진다.
  - **Heap(`new`로 만든 객체)과 Method 영역(static 변수)은 공유**한다.
  - 공유 영역이 동기화 문제의 대상이다.
- **쓰레드 만들기**
  - 쓰레드는 `Thread`를 상속하거나 `Runnable`을 구현하여 `run()`에 코드를 쓴다.
  - **`start()`** 로 시작한다.
  - 다중 상속이 안 되므로 Runnable 방식이 권장된다.
- **쓰레드 종료와 대기**
  - 쓰레드는 `run()`이 리턴되면 끝난다.
  - 자바 프로그램은 **마지막 쓰레드가 끝날 때** 끝난다.
  - 다른 쓰레드를 끝내려면 `interrupt()`나 flag로 **요청**하고 그 쓰레드가 스스로 `return`한다.
  - 다른 쓰레드의 결과가 필요하면 `join()`으로 기다린다.
- **임계 영역과 동기화**
  - 임계 영역은 둘 이상의 쓰레드가 동시에 실행하면 문제를 일으키는 코드이다.
  - `synchronized` 메소드(lock = `this`)나 블록(`synchronized(객체)`)으로 한 번에 한 쓰레드만 실행하게 한다.
  - synchronized는 꼭 필요한 곳에만 쓴다(성능 저하).
- **객체와 lock**
  - **객체 하나당 lock은 하나**이다.
  - 같은 객체로 잠근 코드끼리만 서로 기다린다.
  - 쓰레드들이 서로 다른 객체를 쓰면 동기화되지 않는다(필요도 없다).
- **멀티쓰레드 서버**
  - 멀티쓰레드 서버는 main 쓰레드가 `accept()`를 반복하고 연결마다 쓰레드를 만든다.
  - 채팅처럼 보내기와 받기가 동시에 일어나면 송신 · 수신 쓰레드를 나눈다.
  - 다중 채팅 서버에서는 모든 쓰레드가 공유하는 **클라이언트 목록의 추가 · 삭제 · 전송**을 synchronized로 보호한다.

## 예제 코드

강의 자료의 코드를 [`code/`](code/) 폴더에 정리하였다. 해설과 실제 실행 결과는 [code/README.md](code/README.md)에 있다.

| 노트 | 예제 |
|---|---|
| 12-1 | [TestThread](code/README.md#testthread-thread-클래스-상속) · [TestRunnable](code/README.md#testrunnable-runnable-인터페이스-구현) · [ThreadSumMul](code/README.md#threadsummul-쓰레드-2개-동시-실행) · [ThreadSumMulRunnable](code/README.md#threadsummulrunnable-runnable로-다시-작성) · [ThreadInterrupt](code/README.md#threadinterrupt-interrupt로-종료) · [ThreadFlag](code/README.md#threadflag-flag로-종료) · [ExampleNonJoin · ExampleJoin](code/README.md#examplenonjoin--examplejoin-join으로-종료-대기) |
| 12-2 | [ThreadNonSync](code/README.md#threadnonsync-동기화하지-않은-출금) · [ThreadSync](code/README.md#threadsync-synchronized-메소드로-동기화한-출금) · [ThreadSyncScope](code/README.md#threadsyncscope-동기화-범위-thread-상속) · [ThreadSyncScopeRun](code/README.md#threadsyncscoperun-동기화-범위-runnable) · [ThreadSyncScopeRunModi](code/README.md#threadsyncscoperunmodi-counter를-runnable-안에서-생성) |
| 12-3 | [에코 서버 · 클라이언트](code/README.md#echoserver_multithread--echoclient_tcp-멀티-쓰레드-에코-서버) · [1:1 채팅](code/README.md#chatserversimple_multithread--chatclient_multithread-11-채팅) · [다중 채팅 서버](code/README.md#chatserver_multithread_sync--chatclient_multithread_sync-다중-채팅-서버) · [다중 채팅 서버 이전 버전](code/README.md#chatserver_multithread_syncold-다중-채팅-서버-이전-버전) |

## 실행 방법

`code/` 폴더에서 컴파일한 뒤 클래스 이름으로 실행한다.

```bash
cd code
javac -encoding UTF-8 -d out *.java
java -Dstdout.encoding=UTF-8 -cp out ThreadNonSync
java -Dstdout.encoding=UTF-8 -cp out ThreadSync
```

- 쓰레드 예제는 **실행할 때마다 출력 순서와 결과가 달라질 수 있다.** 동기화 전(ThreadNonSync)과 후(ThreadSync)를 여러 번 실행해 비교해 본다.
- `TestThread`, `TestRunnable`은 무한 루프이므로 Ctrl+C로 끝낸다.
- 서버 · 클라이언트 예제는 모두 `localhost:5000`을 쓴다. **서버를 먼저** 실행한 뒤 다른 터미널에서 클라이언트를 실행한다. 에코 서버와 다중 채팅 서버는 클라이언트를 여러 개 띄워 본다. 다른 서버가 5000번 포트를 쓰고 있으면 `BindException: Address already in use`가 나므로 먼저 끈다.

---

[🏠 융합프로젝트](../README.md) · **12주차 학습 가이드** · 📑 [12-1](12-1-thread-basics.md) · [12-2](12-2-thread-synchronization.md) · [12-3](12-3-multithreaded-servers.md) · [💻 예제 코드](code/README.md)

[◀ 10-4. 소켓 옵션](../week10-socket-options/10-4-socket-options.md) · 다음: [12-1. 쓰레드 기초: 동시성 기술 · 쓰레드 생성과 종료 ▶](12-1-thread-basics.md)
