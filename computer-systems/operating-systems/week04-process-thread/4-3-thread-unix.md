# 4-3. 스레드와 UNIX 프로세스 시스템 호출

[🏠 4주차 학습 가이드](README.md) · [◀ 4-2. 상태 전이도와 문맥 교환](4-2-state-transition-context-switch.md) · 다음 주차: [5주차 프로세스 스케줄링 ▶](../week05-process-scheduling/README.md)

---

## 1. 스레드 (Thread)

**스레드**는 프로세스 내에서 실행되는 **작은 실행 단위**(실행 흐름)이다. 하나의 프로세스는 여러 스레드를 가질 수 있으며, **CPU가 처리하는 작업의 단위**는 스레드이다.

- 스레드는 프로세스의 자원을 **공유**하면서 각자 **독립적으로** 실행된다.
- 프로세스에 스레드가 하나뿐이면 코어를 하나만 쓰지만, 스레드가 여러 개이면 멀티코어에서 각 스레드가 다른 코어를 차지하여 **병렬 처리**가 된다.

| 주요 특징 | 설명 |
|---|---|
| **독립적 실행 흐름** | 스레드마다 고유한 프로그램 카운터(PC)와 스택을 가진다. |
| **자원 공유** | 같은 프로세스의 스레드끼리 코드, 데이터, 열린 파일을 공유한다. |
| **경량성** | 프로세스보다 생성 · 관리 비용과 문맥 교환 비용이 적다. |
| **병렬 처리** | 멀티코어 · 멀티프로세서에서 여러 스레드가 동시에 실행된다. |

### 1.1 스레드의 구성 요소: 독립 소유와 공유

```mermaid
flowchart TB
    subgraph S["단일 스레드 프로세스"]
        direction TB
        S1["코드 | 데이터 | 파일"]
        S2["레지스터 | 스택"]
        S1 --- S2
    end
    subgraph M["다중 스레드 프로세스"]
        direction TB
        M1["코드 | 데이터 | 파일 (공유)"]
        T1["스레드 1<br>레지스터 · 스택"]
        T2["스레드 2<br>레지스터 · 스택"]
        T3["스레드 3<br>레지스터 · 스택"]
        M1 --- T1
        M1 --- T2
        M1 --- T3
    end
```

| 스레드마다 **독립적으로 소유** | 스레드끼리 **공유** |
|---|---|
| **스레드 ID** | **코드 영역** |
| **프로그램 카운터**(PC) — 실행 중인 명령어 위치 | **데이터 영역** |
| **레지스터 집합** — 스레드의 상태 정보 | **열린 파일** 등의 시스템 자원 |
| **스택** — 함수 호출, 지역 변수 | (힙 영역) |

- 💡 **참고**: 힙도 프로세스의 메모리이므로 스레드들이 공유한다(강의 자료 그림은 코드 · 데이터 · 파일만 표시).

- 💡 자바 쓰레드도 같은 구조이다. 쓰레드마다 스택을 따로 갖고, 힙과 데이터(static) 영역은 공유한다(융합프로젝트 [12-1 자바 메모리 구조](../../convergence-project/week12-multithreading/12-1-thread-basics.md#자바-메모리-구조)). 공유 영역 때문에 동기화가 필요해진다([융합프로젝트 12-2](../../convergence-project/week12-multithreading/12-2-thread-synchronization.md#1-임계-영역과-동기화-문제)).

### 1.2 프로세스와 스레드 비교

| 비교 항목 | 프로세스 | 스레드 |
|---|---|---|
| 독립성 | 독립적인 실행 단위 | 프로세스 내부의 실행 단위 |
| 메모리 공간 | 독립적인 메모리 공간 | 프로세스의 메모리 · 자원 공유 |
| 생성 · 관리 비용 | 높음 | 낮음 |
| 문맥 교환 비용 | 높음 | 낮음 |
| 데이터 공유 | IPC 필요 | 공유 메모리로 쉽게 공유 |
| **연결성** | 프로세스 vs 프로세스: **약함** | 스레드 vs 스레드: **강함** |

| 스레드의 장점 | 스레드의 단점 |
|---|---|
| **효율적 자원 활용**: 메모리를 공유하여 낭비가 적다. | **동기화 문제**: 공유 자원에 동시 접근하면 경쟁 조건(Race Condition), 교착 상태(Deadlock)가 생길 수 있다. → [8주차 프로세스 동기화](../week08-process-synchronization/README.md) |
| **빠른 문맥 교환**: 같은 프로세스 안에서 전환된다. | **디버깅 문제**: 스레드 간 상호작용이 복잡하여 원인을 찾기 어렵다. |
| **병렬 처리**: 멀티코어에서 성능 향상 | **스레드 실패 영향**: 한 스레드가 실패하면 같은 프로세스의 다른 스레드도 영향을 받는다. |
| **응답성 향상**: 사용자 요청에 빠르게 반응 | |

- 📝 예전 Windows 탐색기 · 인터넷 익스플로러에서 창 하나를 강제 종료하면 다른 창도 함께 꺼지던 것이 스레드 실패가 같은 프로세스 전체에 영향을 준 예이다.

### 1.3 스레드의 종류

| 구분 | **사용자 레벨 스레드** | **커널 레벨 스레드** |
|---|---|---|
| 관리 주체 | 사용자 공간의 **스레드 라이브러리**(커널은 스레드 존재를 모름, 프로세스 단위로만 관리) | **운영체제 커널**이 각 스레드를 독립적으로 관리 · 스케줄링 |
| 장점 | **빠른 문맥 교환**(커널 개입 없음), 플랫폼 독립성, 응용 프로그램이 스케줄링 제어 가능 | **병렬 처리** 가능(멀티코어), 한 스레드가 블록되어도 다른 스레드는 실행, 최적화된 자원 제공 |
| 단점 | **블로킹**: 한 스레드가 시스템 호출로 블록되면 프로세스의 **모든 스레드가 블록**, 멀티코어에서도 **병렬 처리 불가** | 생성 · 문맥 교환 **오버헤드 증가**, 커널 복잡성 증가 |

### 1.4 하이브리드 모델 (스레드 매핑)

사용자 레벨 스레드와 커널 레벨 스레드를 결합하며, 둘의 **매핑 관계**에 따라 세 모델로 나눈다.

```mermaid
flowchart TB
    subgraph M1["다대일 (Many-to-One)"]
        direction TB
        u1(("U")) --> k1["K"]
        u2(("U")) --> k1
        u3(("U")) --> k1
    end
    subgraph M2["일대일 (One-to-One)"]
        direction TB
        v1(("U")) --> j1["K"]
        v2(("U")) --> j2["K"]
        v3(("U")) --> j3["K"]
    end
    subgraph M3["다대다 (Many-to-Many)"]
        direction TB
        w1(("U")) --> i1["K"]
        w2(("U")) --> i1
        w2 --> i2["K"]
        w3(("U")) --> i2
    end
```

| 모델 | 매핑 | 특징 |
|---|---|---|
| **다대일**(Many-to-One) | 여러 사용자 스레드 → 커널 스레드 1개 | 커널 스레드 하나에서 실행되므로 **병렬 처리 불가** |
| **일대일**(One-to-One) | 사용자 스레드 1개 → 커널 스레드 1개 | **병렬 처리 가능**, 사용자 스레드가 많아지면 커널 스레드도 많아져 **커널 자원 소비가 큼** |
| **다대다**(Many-to-Many) | 여러 사용자 스레드 ↔ 여러 커널 스레드 | 병렬 처리 가능, 자원을 효율적으로 사용 |

- 하이브리드 모델의 장점: 사용자 · 커널 레벨 스레드의 장점을 모두 활용, 작업에 맞는 관리 방식을 선택하는 유연성
- 단점: 구현이 복잡하고(운영체제와 스레드 라이브러리의 조정 필요), 둘 사이 상호작용 비용이 증가

| 비교 | 사용자 레벨 | 커널 레벨 | 하이브리드 |
|---|---|---|---|
| 관리 주체 | 사용자 애플리케이션 | 운영체제 | 사용자 + 커널 공동 |
| 문맥 교환 속도 | 빠름 | 느림 | 중간 |
| 병렬 처리 | 불가능 | 가능 | 가능 |
| 블로킹 문제 | 있음 | 없음 | 없음 |
| 구현 복잡성 | 낮음 | 높음 | 매우 높음 |
| 적합한 환경 | **싱글 코어** | **멀티코어** | **멀티코어** |

---

## 2. UNIX의 프로세스 관리

### 2.1 프로세스 계층 구조

- **init**: 시스템 부팅 시 생성되는 프로세스로, 사용자가 만드는 **모든 프로세스의 최상위 부모**이다. → [4-1. 프로세스 계층 구조](4-1-process.md#5-프로세스-계층-구조)

### 2.2 `fork()`: 프로세스 생성

- **시스템 호출**로, 대부분의 UNIX 계열 OS는 `fork()`로 프로세스를 생성한다.
- 새 프로세스는 **부모 프로세스의 복제본**으로 생성되며, 독립적인 실행 흐름을 가진다(새 PCB와 메모리 공간).

| PCB 항목 | 부모 (PID 100) | 자식 |
|---|---|---|
| PID | 100 | **200** (새로 할당, 부모와 다름) |
| 메모리 관리 정보 | 부모 메모리 | **새 메모리 공간**(내용은 복제) |
| PPID | - | **100** |
| CPID | **200** | - |

| `fork()` 리턴값 | 의미 |
|---|---|
| `pid == 0` | **자식** 프로세스 |
| `pid > 0` | **부모** 프로세스 (값은 자식의 PID) |
| `pid < 0` | **생성 오류** |

```c
#include <stdio.h>
#include <unistd.h>

int main() {
    pid_t pid = fork();          // 이 줄 이후는 부모와 자식이 각각 실행

    if (pid == 0) {
        // 자식 프로세스
        printf("This is the child process. PID: %d\n", getpid());
    } else if (pid > 0) {
        // 부모 프로세스
        printf("This is the parent process. PID: %d\n", getpid());
    } else {
        // 오류
        perror("fork failed");
    }
    return 0;
}
```

```mermaid
flowchart TB
    P["부모 프로세스<br>TEXT: pid = fork(); · DATA · HEAP · STACK"] --> F{"fork()"}
    F --> PA["부모<br>fork()가 자식 PID 반환"]
    F --> CH["자식<br>fork()가 0 반환"]
```

- `fork()`를 호출하는 순간 메모리가 복제되므로, `fork()` 다음 줄부터는 부모와 자식이 **같은 코드를 각각** 실행한다. 리턴값으로 자신이 부모인지 자식인지 구분하여 서로 다른 일을 한다.
- 두 프로세스는 독립적으로 실행되므로 누가 먼저 끝날지 알 수 없다. 위 코드는 부모가 자식의 종료를 기다리지 않는다.

### 2.3 `exec()`: 프로세스 대체

- 현재 프로세스의 내용을 **새로운 프로그램으로 대체**하는 시스템 호출이다(프로세스를 없애는 것이 아니다).
- 성공하면 **PID는 유지**하고 **코드, 데이터, 스택, 힙이 모두 교체**되며, 새 프로그램의 `main()`부터 실행된다. 성공 시에는 반환하지 않고, 실패하면 −1을 반환한다.
- 계열 함수: `execl`, `execlp`, `execv`, `execve`, `execvp` 등(인수를 개별 전달하는지, 환경 변수를 전달하는지 등에 따라 다르다).
- 사용 사례: 쉘이 명령어를 실행할 때, `fork()`로 자식을 만든 뒤 자식에서 `exec()`로 새 프로그램 실행
- 제약: 실행 가능한 바이너리 파일과 실행 권한이 필요하고, 기존 코드 · 데이터가 대체되므로 **이전 상태로 복구할 수 없다**. 파일이 없거나 권한이 없으면 실패한다.

| 비교 | `fork()` | `exec()` |
|---|---|---|
| 목적 | **새 프로세스 생성** | 현재 프로세스의 내용을 **새 프로그램으로 대체** |
| 메모리 | 부모와 자식이 독립된 메모리(복제) | 기존 메모리를 새 프로그램으로 대체 |
| PID | 부모와 자식이 **서로 다른** PID | **같은 PID 유지** |
| 실행 코드 | 부모와 자식이 같은 코드를 각각 실행 | 새 프로그램의 코드만 실행 |

- ★ 보통 **`fork()`로 복제 → 자식에서 `exec()`로 새 프로그램 실행**의 순서로 함께 사용한다.

### 2.4 `exit()`: 프로세스 종료

- 프로세스가 종료될 때 호출하는 시스템 호출이다.
- 열린 파일, 할당받은 메모리 등 **자원을 해제**하고, **부모 프로세스에 종료 상태를 반환**한다.
- 부모가 이 종료 상태를 회수하지 않으면 자식은 **좀비 프로세스**가 된다.

### 2.5 `wait()`: 자식 종료 대기

- 부모 프로세스가 **자식 프로세스가 종료될 때까지 기다리는** 시스템 호출이다.
- 부모는 **블록(대기) 상태**로 전환되었다가, 자식이 `exit()`하면 깨어나 자식의 종료 상태를 확인하고 정리한다. 이렇게 하여 **좀비 프로세스를 예방**한다.

```c
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>
#include <stdio.h>

int main() {
    pid_t pid = fork();                  // 자식 프로세스 생성

    if (pid == 0) {                      // 자식 프로세스
        printf("Child process started.\n");
        sleep(2);                        // 실행 중 대기
        exit(0);                         // 종료 (부모에게 0 반환)
    } else if (pid > 0) {                // 부모 프로세스
        int status;
        wait(&status);                   // 자식 종료 대기 (부모는 블록 상태)
        if (WIFEXITED(status)) {         // 정상 종료 확인
            printf("Child exited with status %d\n", WEXITSTATUS(status));
        }
    } else {
        perror("fork failed");
    }
    return 0;
}
```

```mermaid
sequenceDiagram
    participant P as 부모
    participant C as 자식
    P->>C: fork()
    P->>P: wait(&status) → 블록 상태
    C->>C: printf, sleep(2)
    C-->>P: exit(0) → 부모를 깨움
    P->>P: 종료 상태 확인, 출력
```

- 쉘이 명령을 실행하는 과정이 바로 이 세 호출이다. bash가 `fork()`로 자신을 복제하고, 자식이 `exec()`로 `ls` 같은 프로그램으로 바뀌며, bash는 `wait()`로 끝나기를 기다린다(포그라운드). 명령 뒤에 `&`를 붙이면 기다리지 않고 바로 다음 명령을 받는다(백그라운드, 오픈소스소프트웨어 [4-4 작업 제어](../../../software-engineering/open-source-software/week04-file-process-commands/4-4-process-commands.md#7-linux-프로세스-작업-제어)). 쉘 안에서 `sh`를 입력해 서브 쉘을 띄우는 것도 같은 원리이다([8-1](../../../software-engineering/open-source-software/week08-shell-vi-editor/8-1-shell-overview.md#32-로그인-쉘과-서브-쉘)).
- 💡 자바에는 `fork()`처럼 프로세스를 복제하는 API가 없어서, 클라이언트마다 쓰레드를 만들어 동시에 서비스한다(융합프로젝트 [6-1](../../convergence-project/week06-socket-overview/6-1-network-programming-overview.md#3-서버-구현-기술), [12-3 멀티 쓰레드 에코 서버](../../convergence-project/week12-multithreading/12-3-multithreaded-servers.md#1-멀티-쓰레드-에코-서버)).

### 2.6 스레드 생성

**C 언어 (POSIX 스레드)**: `pthread_create()`로 생성, `pthread_join()`으로 종료 대기

```c
// 스레드 함수
void* print_thread_name(void* arg) {
    const char* thread_name = (const char*)arg;
    printf("Thread name: %s\n", thread_name);
    return NULL;
}

int main() {
    pthread_t thread1, thread2;
    const char* name1 = "Thread-1";
    const char* name2 = "Thread-2";

    // 첫 번째 스레드 생성
    if (pthread_create(&thread1, NULL, print_thread_name, (void*)name1) != 0) {
        perror("Failed to create thread1");
        return 1;
    }
    // 두 번째 스레드 생성
    if (pthread_create(&thread2, NULL, print_thread_name, (void*)name2) != 0) {
        perror("Failed to create thread2");
        return 1;
    }
    // 스레드가 종료될 때까지 대기
    pthread_join(thread1, NULL);
    pthread_join(thread2, NULL);
    printf("Both threads have finished execution.\n");
    return 0;
}
```

**Python**: `threading.Thread()`로 생성, `start()`로 시작, `join()`으로 종료 대기

```python
import threading

# 스레드 함수
def print_thread_name():
    # 현재 실행 중인 스레드 이름 출력
    print(f"Thread name: {threading.current_thread().name}")

# 스레드 생성 (이름 설정 포함)
thread1 = threading.Thread(target=print_thread_name, name="Thread-1")
thread2 = threading.Thread(target=print_thread_name, name="Thread-2")

# 스레드 시작
thread1.start()
thread2.start()

# 스레드가 종료될 때까지 대기
thread1.join()
thread2.join()

print("Both threads have finished execution.")
```

```text
Thread name: Thread-1
Thread name: Thread-2
Both threads have finished execution.
```

- 프로세스의 `wait()`처럼, 스레드를 만든 쪽은 `join()`으로 스레드가 끝날 때까지 기다린다.

---

## 연습문제

**01.** 같은 프로세스의 스레드끼리 공유하는 것과 스레드마다 따로 갖는 것을 구분하시오.

<details><summary>풀이</summary>

- **공유**: 코드 영역, 데이터 영역, 힙, 열린 파일
- **따로 소유**: 스레드 ID, 프로그램 카운터, 레지스터 집합, 스택

([1.1 스레드의 구성 요소](#11-스레드의-구성-요소-독립-소유와-공유))

</details>

**02.** 스레드의 문맥 교환이 프로세스의 문맥 교환보다 빠른 이유는? 스레드의 대표적인 단점은?

<details><summary>풀이</summary>

- 같은 프로세스 안의 스레드는 메모리(코드 · 데이터 · 힙)를 공유하므로, 바꿀 때 메모리 정보를 교체할 필요 없이 PC · 레지스터 · 스택 위치만 바꾸면 된다.
- 공유 자원에 동시에 접근하면 **경쟁 조건 · 교착 상태** 같은 동기화 문제가 생기고, 한 스레드의 실패가 같은 프로세스의 다른 스레드에 영향을 준다.

</details>

**03.** 사용자 레벨 스레드에서 한 스레드가 입출력 시스템 호출로 블록되면 어떻게 되는가? 그 이유는?

<details><summary>풀이</summary>

프로세스의 **모든 스레드가 블록**된다. 커널은 스레드의 존재를 모르고 프로세스 단위로만 관리하므로, 프로세스 전체를 대기 상태로 보낸다. 같은 이유로 멀티코어에서도 병렬 처리를 하지 못한다([1.3 스레드의 종류](#13-스레드의-종류)).

</details>

**04.** 스레드 매핑 모델 중 병렬 처리가 불가능한 것과, 병렬 처리는 되지만 커널 자원 소비가 큰 것은?

<details><summary>풀이</summary>

- 병렬 처리 불가: **다대일**(여러 사용자 스레드가 커널 스레드 하나에서 실행)
- 커널 자원 소비가 큼: **일대일**(사용자 스레드마다 커널 스레드가 하나씩 필요)

</details>

**05.** 다음 코드를 실행하면 "Hello"는 몇 번 출력되는가? (`fork()`는 모두 성공한다)

```c
int main() {
    fork();
    fork();
    printf("Hello\n");
}
```

<details><summary>풀이</summary>

**4번** — 첫 `fork()`로 2개, 두 프로세스가 각각 두 번째 `fork()`를 실행해 4개가 되고, 4개가 모두 `printf`를 실행한다. `fork()`를 n번 하면 2<sup>n</sup>개이다([2.2 fork()](#22-fork-프로세스-생성)).

</details>

**06.** `fork()`의 리턴값으로 부모와 자식을 구분하는 방법을 쓰시오.

<details><summary>풀이</summary>

리턴값이 **0이면 자식**, **양수이면 부모**(값은 자식의 PID), **음수이면 생성 오류**이다.

</details>

**07.** `fork()`와 `exec()`를 PID, 메모리, 목적으로 비교하고, 쉘이 `ls` 명령을 실행하는 과정을 두 호출과 `wait()`로 설명하시오.

<details><summary>풀이</summary>

| | `fork()` | `exec()` |
|---|---|---|
| 목적 | 새 프로세스 생성(복제) | 현재 프로세스를 새 프로그램으로 대체 |
| PID | 부모와 자식이 다름 | 그대로 유지 |
| 메모리 | 복제된 독립 메모리 | 코드 · 데이터 · 스택 · 힙 모두 교체 |

- bash가 `fork()`로 자신을 복제 → 자식이 `exec()`로 `ls`가 됨 → bash는 `wait()`로 자식이 끝나기를 기다린다(포그라운드)([2.5 wait()](#25-wait-자식-종료-대기)).

</details>

**08.** `wait()`를 호출한 부모 프로세스는 어느 상태가 되며, `wait()`가 좀비 프로세스를 막는 원리는?

<details><summary>풀이</summary>

부모는 **블록(대기) 상태**가 된다. 자식이 `exit()`하면 깨어나 자식의 종료 상태를 회수하므로, 종료된 자식의 PCB가 남지 않아 좀비가 생기지 않는다.

</details>

---

[🏠 4주차 학습 가이드](README.md) · [◀ 4-2. 상태 전이도와 문맥 교환](4-2-state-transition-context-switch.md) · 다음 주차: [5주차 프로세스 스케줄링 ▶](../week05-process-scheduling/README.md)
