# 4-4. 프로세스 관리 명령

[🏠 4주차 학습 가이드](README.md) · [◀ 4-3. 파일 속성 명령](4-3-file-attribute-commands.md) · 다음 주차: [6주차 LINUX 명령 (2) — 사용자 · 파일 시스템 · 부팅 ▶](../week06-user-filesystem-commands/README.md)

---

## 명령 한눈에 보기

| 하는 일 | 명령 |
|---|---|
| 프로세스 목록 보기 | `ps [옵션]` |
| 이름 등 패턴으로 프로세스 검색 | `pgrep [옵션] 패턴` |
| 프로세스에 시그널 보내기(종료) | `kill [-시그널] PID` |
| 프로세스 강제 종료 | `kill -9 PID` |
| 프로세스 이름으로 종료 | `pkill 명령이름` |
| 실행 중인 프로세스 정보를 주기적으로 보기 | `top` |
| 백그라운드로 실행 | `명령 &` |
| 백그라운드 작업 목록 보기 | `jobs [%작업번호]` |
| 정지된 작업을 백그라운드로 보내기 | `bg [%작업번호]` |
| 작업을 포그라운드로 가져오기 | `fg [%작업번호]` |
| 실행 중인 작업 종료 | `Ctrl+C` 또는 `kill %작업번호` |
| 로그아웃 이후에도 작업 계속 실행 | `nohup 명령 &` |

---

## 1. LINUX 프로세스 개념

- **프로세스**는 실행 중인 프로그램이다.
- 프로세스는 **부모-자식 관계**를 가진다.
  - `systemd`, `kthreadd`를 제외하고 모든 프로세스는 부모 프로세스를 가진다.
  - 부모 프로세스가 자식 프로세스를 생성하고, 자식 프로세스는 할 일이 끝나면 부모 프로세스에 결과를 돌려준 뒤 종료한다(종료 및 복귀).
  - 예: 부모 프로세스 bash 쉘에서 `vi`, `ls` 등을 실행하면 그 명령이 자식 프로세스가 된다.
- 각 프로세스는 고유 번호인 **PID**(Process ID)로 관리된다.
- 운영체제 [4-1](../../../computer-engineering/operating-systems/week04-process-thread/4-1-process.md#5-프로세스-계층-구조)에서 부모 · 자식 관계와 고아 · 좀비 프로세스를, [4-3](../../../computer-engineering/operating-systems/week04-process-thread/4-3-thread-unix.md#22-fork-프로세스-생성)에서 부모가 `fork()`로 자식을 만들고 `exec()`로 다른 프로그램을 실행하며 `wait()`로 기다리는 과정을 배운다. PID와 상태 같은 프로세스 정보는 운영체제가 PCB에 저장한다([4-1 PCB](../../../computer-engineering/operating-systems/week04-process-thread/4-1-process.md#3-프로세스-제어-블록-pcb-process-control-block)).

| 구분 | 설명 |
|---|---|
| **일반 프로세스**(general process) | 특정 기능을 수행하기 위해 부모 프로세스가 실행한다. |
| **데몬 프로세스**(daemon process) | 특정 서비스를 제공하기 위해 커널에 의해 실행된다. |
| **고아 프로세스**(orphan process) | 자식 프로세스가 실행 중인데 부모 프로세스가 종료된 프로세스이다. |
| **좀비 프로세스**(zombie process) | 자식 프로세스가 종료되었는데 프로세스 테이블 목록에 남아 있는 프로세스이다. |

```mermaid
flowchart TD
    S["systemd (PID 1)"] --> B["bash (부모)"]
    B -->|생성| V["vi (자식)"]
    B -->|생성| L["ls (자식)"]
    L -.->|"끝나면 결과를 돌려주고 종료"| B
```

---

## 2. 프로세스 목록 보기: `ps`

```text
ps [옵션]
```

| 옵션 형식 | 특징 | 예 |
|---|---|---|
| **유닉스 옵션** | 묶어서 사용할 수 있고, 붙임표(`-`)로 시작한다. | `-ef` |
| **BSD 옵션** | 묶어서 사용할 수 있고, 붙임표 없이 시작한다. | `aux` |
| **GNU 옵션** | 붙임표 두 개(`--`)로 시작한다. | `--pid` |

```text
oss@Ubuntu:~$ ps
    PID TTY          TIME CMD
  20816 pts/3    00:00:00 bash
  25787 pts/3    00:00:00 ps
oss@Ubuntu:~$ ps -f                  ← 프로세스 상세 정보 출력
 UID     PID   PPID  C STIME TTY          TIME CMD
 oss   20816   3626  0 04:03 pts/3    00:00:00 bash
 oss   25818  20816  0 21:07 pts/3    00:00:00 ps -f
```

- `PPID`(Parent PID)는 부모 프로세스의 PID이다. 위에서 `ps -f`의 부모는 `bash`(20816)이다.

| 명령 | 의미 |
|---|---|
| `ps -e` | 전체 프로세스 목록 출력 |
| `ps -ef` | 전체 프로세스 **상세** 목록 출력 |
| `ps a` | 터미널에서 실행한 프로세스 정보 출력 |
| `ps au` | 터미널에서 실행한 프로세스 상세 정보 출력 |
| `ps ax` | 시스템에서 실행 중인 모든 프로세스 출력 |
| `ps aux` | 시스템에서 실행 중인 모든 프로세스 상세 출력 |
| `ps -u oss` | 특정 사용자의 프로세스 목록 출력 |
| `ps -fu oss` | 특정 사용자의 프로세스 상세 목록 출력 |
| `ps -p 25818` | 특정 PID에 해당하는 프로세스 정보 출력 |
| `ps -ef \| grep bash` | 특정 프로세스에 대한 정보 검색 |

---

## 3. 특정 프로세스 정보 검색: `pgrep`

```text
pgrep [옵션] 패턴
```

| 명령 | 의미 |
|---|---|
| `pgrep -x bash` | `-x`: 이름이 패턴과 **정확히 일치**하는 프로세스의 PID를 출력한다. |
| `pgrep -l bash` | `-l`: PID와 함께 프로세스 **이름**을 출력한다. |
| `pgrep -u oss bash` | `-u`: 특정 사용자의 프로세스만 찾는다. |
| `ps -fp $(pgrep -x bash)` | `pgrep`이 찾은 PID로 상세 정보를 출력한다. |

```text
oss@Ubuntu:~$ pgrep -l bash
3637  bash
11120 bash
oss@Ubuntu:~$ ps -fp $(pgrep -u oss bash)
UID     PID   PPID  C STIME TTY    STAT  TIME CMD
oss    3637   3626  0 04:03 pts/0  Ss+   0:00 bash
oss   11120   3626  0 04:03 pts/0  Ss+   0:00 bash
```

- `$(명령)`은 명령의 실행 결과로 그 자리를 바꾸는 **명령 치환**이다.

| STAT 기호 | 의미 |
|---|---|
| `R` | 실행 중(Running) |
| `S` | 인터럽트 가능한 대기 상태(Sleep) |
| `T` | 작업 제어에 의해 정지된 상태(Stopped) |
| `Z` | 좀비 프로세스(defunct) |
| `s` | 세션 리더 프로세스 |
| `+` | 포그라운드 프로세스 그룹 |

---

## 4. LINUX 시그널(signal)

**시그널**은 프로세스에 어떤 사건이 발생했음을 알리는 간단한 메시지이다.

| 시그널 | 번호 | 기본 처리 | 의미 |
|---|:-:|---|---|
| SIGHUP | 1 | 종료 | 터미널과의 연결이 끊어졌을 때 발생 |
| SIGINT | 2 | 종료 | 인터럽트. 사용자가 `Ctrl+C`를 입력하면 발생 |
| SIGQUIT | 3 | 종료, 코어 덤프 | 종료 신호. 사용자가 `Ctrl+\`를 입력하면 발생 |
| SIGKILL | 9 | 종료 | 강제 종료. 이 시그널을 받은 프로세스는 **무시할 수 없다**. |
| SIGALRM | 14 | 종료 | 알람에 의해 발생 |
| SIGTERM | 15 | 종료 | **`kill` 명령이 보내는 기본 시그널** |

- 시그널은 운영체제 [8-1 IPC](../../../computer-engineering/operating-systems/week08-process-synchronization/8-1-ipc-synchronization.md#1-프로세스-간-통신-ipc-inter-process-communication)에서 배우는 프로세스 간 통신 방법 중 하나이다. 데이터는 전달하지 않고 사건만 알린다.

---

## 5. 프로세스 종료: `kill`, `pkill`

```text
kill [-시그널] PID
pkill 명령이름
```

### `kill PID`: SIGTERM(15)으로 종료

```text
[터미널 A]
oss@Ubuntu:~$ man ps
[터미널 B]
oss@Ubuntu:~$ ps -fp $(pgrep -x man)          ← man ps 명령의 PID 조회
UID     PID   PPID  C STIME TTY      TIME CMD
oss   31308   7207  0 14:07 pts/0  00:00:00 man ps
oss@Ubuntu:~$ kill 31308                       ← 프로세스 종료
oss@Ubuntu:~$ ps -fp $(pgrep -x man)          ← 종료 확인
error: list of process IDs must follow -p      ← 종료되어 PID 획득 실패
```

### `kill -9 PID`: SIGKILL(9)로 강제 종료

```text
[터미널 A]
oss@Ubuntu:~$ sh                                ← 쉘 실행
[터미널 B]
oss@Ubuntu:~$ ps -fp $(pgrep -x sh)
oss    1895   1556  0 07:19 ?      Ss   0:00 sh -c /usr/bin/ibus-daemo
oss   31333   7207  0 14:09 pts/0  S+   0:00 sh
oss@Ubuntu:~$ kill 31333                        ← 종료 시도
oss@Ubuntu:~$ ps -fp $(pgrep -x sh)
oss   31333   7207  0 14:09 pts/0  S+   0:00 sh  ← 종료되지 않음
oss@Ubuntu:~$ kill -9 31333                     ← 강제 종료
oss@Ubuntu:~$ pgrep -x sh                       ← 종료 확인
```

- 쉘(`sh`)처럼 SIGTERM을 무시하거나 처리하는 프로세스는 `kill`로 종료되지 않는다. 이때 무시할 수 없는 **SIGKILL(`-9`)** 을 보낸다.

### `pkill 명령이름`: 이름으로 종료

```text
[터미널 A] oss@Ubuntu:~$ man ps
[터미널 B] oss@Ubuntu:~$ pkill man         ← 종료 시도
           oss@Ubuntu:~$ pgrep -x man      ← 종료되어 출력 없음
[터미널 A] oss@Ubuntu:~$ sh
[터미널 B] oss@Ubuntu:~$ pkill sh          ← 종료 시도
           oss@Ubuntu:~$ pgrep -x sh       ← (어떻게 될까?)
```

- 💡 **참고**: `pkill`도 기본으로 SIGTERM을 보낸다. 따라서 `sh`는 `kill`과 마찬가지로 종료되지 않고 `pgrep -x sh`에 PID가 그대로 나온다. 강제로 끝내려면 `pkill -9 sh`를 쓴다.

---

## 6. 프로세스 관리 도구: `top`

- 현재 실행 중인 프로세스에 대한 정보를 **주기적으로** 출력한다.
- GUI 응용 프로그램으로는 [앱 표시] → [리소스]가 있다.

| 내부 명령 키 | 기능 |
|---|---|
| `Enter`, `Space` | 다시 출력 |
| `h`, `?` | 도움말 화면 출력 |
| `n` | 출력할 프로세스 개수 변경 |
| `m` | 메모리 정보 (토글 방식) |
| `u` | 사용자 기준 정렬 |
| `d` | 지연 시간(갱신 주기) |
| `k` | 프로세스 종료 |
| `↑` / `↓` | 목록 위로 / 아래로 스크롤 |
| `q` | `top` 명령 종료 |

---

## 7. LINUX 프로세스 작업 제어

| 구분 | 설명 |
|---|---|
| **포그라운드 작업**(Foreground Task) | 입력한 명령의 실행 결과가 출력될 때까지 기다려야 하는 작업. 일반적인 명령들은 포그라운드 작업으로 진행된다. |
| **백그라운드 작업**(Background Task) | 실행 결과가 출력되지 않아도 다른 작업을 할 수 있는 작업. 명령 뒤에 **`&`** 를 입력하면 백그라운드 작업으로 처리된다. |

- 포그라운드는 쉘이 자식 프로세스가 끝날 때까지 `wait()`로 기다리는 것이고, 백그라운드는 기다리지 않고 바로 다음 명령을 받는 것이다(운영체제 [4-3 wait()](../../../computer-engineering/operating-systems/week04-process-thread/4-3-thread-unix.md#25-wait-자식-종료-대기)). `&`는 [8-1 쉘 메타 문자](../week08-shell-vi-editor/8-1-shell-overview.md#4-쉘-메타-문자)에서 다시 나온다.

```text
oss@Ubuntu:~$ sleep 100 &       ← 백그라운드 실행
[1] 27736                       ← [작업번호] PID
oss@Ubuntu:~$ sleep 100         ← 포그라운드 실행 (100초 동안 프롬프트가 나오지 않음)
```

작업 제어 명령에 따라 작업의 상태는 다음과 같이 바뀐다.

![작업 제어 상태: 명령은 포그라운드, 명령 &는 백그라운드, Ctrl+Z로 정지, bg는 백그라운드로, fg는 포그라운드로, Ctrl+C와 kill로 종료](images/job-control.svg)

### 7.1 백그라운드 작업 목록 보기: `jobs`

```text
oss@Ubuntu:~$ sleep 100 &
oss@Ubuntu:~$ sleep 200 &
oss@Ubuntu:~$ jobs
[1]-  실행중    sleep 100 &      ← -는 +보다 이전에 접근한 작업
[2]+  실행중    sleep 200 &      ← +는 가장 최근에 접근한 작업
```

### 7.2 백그라운드로 보내기: `bg`

```text
oss@Ubuntu:~$ sleep 100
^Z                              ← Ctrl+Z로 포그라운드 작업 일시 정지
[1]+  정지됨     sleep 100
oss@Ubuntu:~$ bg %1             ← 정지된 1번 작업을 백그라운드에서 다시 실행
[1]+ sleep 100 &
oss@Ubuntu:~$ jobs
[1]+  실행중    sleep 100 &
```

### 7.3 포그라운드로 가져오기: `fg`, 작업 종료

```text
oss@Ubuntu:~$ jobs
[1]+  실행중    sleep 100 &
oss@Ubuntu:~$ fg                ← 백그라운드 작업을 포그라운드로
sleep 100
oss@Ubuntu:~$ sleep 100
^C                              ← Ctrl+C로 포그라운드 작업 종료
oss@Ubuntu:~$ sleep 100 &
[1] 27736
oss@Ubuntu:~$ kill %1           ← 작업 번호로 종료
oss@Ubuntu:~$ jobs
[1]+  종료됨    sleep 100
```

- `kill`에 **`%작업번호`** 를 쓰면 작업 번호로, **숫자만** 쓰면 PID로 대상을 지정한다.

### 7.4 로그아웃 이후에도 계속 실행: `nohup`

```text
nohup 명령 &
```

- `nohup`(no hangups)은 터미널이 끊어질 때 오는 SIGHUP을 무시하게 하여, **로그아웃한 뒤에도 백그라운드 작업이 계속 진행**되게 한다.
- 출력을 지정하지 않으면 결과는 `nohup.out` 파일에 저장된다.

```text
oss@Ubuntu:~$ nohup find / -name passwd &
[1] 27741
oss@Ubuntu:~$ nohup: 입력 무시 및 'nohup.out'에 출력 추가
oss@Ubuntu:~$ exit                                       ← 터미널 종료

oss@Ubuntu:~$ nohup find / -name passwd > pw.dat 2>&1 &  ← 출력 파일 지정
[1] 27741
oss@Ubuntu:~$ exit
[다시 터미널을 열어서 확인]
oss@Ubuntu:~$ more pw.dat
```

- 쉘 리디렉션 `n>&m`: `n`번 출력을 `m`번으로 보낸다. 파일 디스크립터 번호는 **0: 표준 입력, 1: 표준 출력, 2: 표준 오류**이다.
  - `> pw.dat 2>&1`은 표준 출력을 `pw.dat`로 보내고, 표준 오류(2)도 표준 출력(1)과 같은 곳으로 보낸다.

---

## 연습문제

**01.** 다음 용어를 설명하시오.

1. PID와 PPID
2. 데몬 프로세스
3. 고아 프로세스
4. 좀비 프로세스

<details><summary>풀이</summary>

1. **PID**는 프로세스의 고유 번호이고, **PPID**는 그 프로세스를 만든 부모 프로세스의 PID이다.
2. 특정 서비스를 제공하기 위해 커널에 의해 실행되는 프로세스이다.
3. 자식 프로세스가 실행 중인데 부모 프로세스가 먼저 종료된 프로세스이다.
4. 자식 프로세스가 종료되었는데 프로세스 테이블 목록에 남아 있는 프로세스이다.

</details>

**02.** 다음 일을 하는 명령을 쓰시오.

1. 시스템의 전체 프로세스를 상세 정보와 함께 출력한다(유닉스 옵션).
2. 사용자 `oss`의 프로세스를 상세 정보와 함께 출력한다.
3. 이름이 정확히 `bash`인 프로세스의 PID와 이름을 출력한다.
4. `pgrep`으로 찾은 `bash` 프로세스들의 상세 정보를 `ps`로 출력한다.
5. 실행 중인 프로세스 정보를 주기적으로 갱신하며 본다.

<details><summary>풀이</summary>

1. `ps -ef`
2. `ps -fu oss`
3. `pgrep -l -x bash` (또는 `pgrep -lx bash`)
4. `ps -fp $(pgrep -x bash)`
5. `top`

</details>

**03.** `ps` 명령의 옵션 형식 세 가지를 예와 함께 쓰시오.

<details><summary>풀이</summary>

- **유닉스 옵션**: `-`로 시작하고 묶어 쓸 수 있다. 예: `ps -ef`
- **BSD 옵션**: `-` 없이 묶어 쓴다. 예: `ps aux`
- **GNU 옵션**: `--`로 시작한다. 예: `ps --pid 1234`

</details>

**04.** 다음 시그널의 번호와 발생하는 상황을 쓰시오.

1. SIGINT
2. SIGKILL
3. SIGTERM
4. SIGHUP

<details><summary>풀이</summary>

1. **2**: 사용자가 `Ctrl+C`를 입력할 때
2. **9**: 강제 종료. 받은 프로세스가 무시할 수 없다.
3. **15**: `kill` 명령이 보내는 기본 시그널
4. **1**: 터미널과의 연결이 끊어졌을 때

</details>

**05.** PID가 31333인 `sh` 프로세스에 `kill 31333`을 실행했는데 종료되지 않았다. 그 이유를 쓰고, 확실히 종료하는 명령을 쓰시오.

<details><summary>풀이</summary>

- `kill`은 기본으로 **SIGTERM(15)** 을 보내는데, 쉘은 SIGTERM을 무시하거나 직접 처리하므로 종료되지 않는다.
- `kill -9 31333` (무시할 수 없는 SIGKILL을 보낸다)

</details>

**06.** 다음 명령을 차례로 실행했다. `jobs`의 출력을 쓰시오.

```bash
$ sleep 100 &
$ sleep 200 &
$ sleep 300
^Z
$ jobs
```

<details><summary>풀이</summary>

```text
[1]   실행중    sleep 100 &
[2]-  실행중    sleep 200 &
[3]+  정지됨    sleep 300
```

`+`는 가장 최근에 접근한 작업, `-`는 그 이전 작업이다. `Ctrl+Z`로 멈춘 3번 작업이 가장 최근 작업이 된다.

</details>

**07.** 06번 상황에 이어서 다음 일을 하는 명령을 쓰시오.

1. 정지된 3번 작업을 백그라운드에서 다시 실행한다.
2. 1번 작업을 포그라운드로 가져온다.
3. 포그라운드로 가져온 1번 작업을 종료한다.
4. 2번 작업을 작업 번호로 종료한다.

<details><summary>풀이</summary>

1. `bg %3`
2. `fg %1`
3. `Ctrl+C`
4. `kill %2` (`%` 없이 `kill 2`라고 쓰면 PID 2번 프로세스를 뜻한다)

</details>

**08.** 오래 걸리는 `find / -name passwd`를 실행해 두고 로그아웃하려 한다. 로그아웃한 뒤에도 계속 실행되고, 표준 출력과 표준 오류가 모두 `pw.dat`에 저장되도록 하는 명령을 쓰고, `2>&1`의 의미를 설명하시오.

<details><summary>풀이</summary>

```bash
$ nohup find / -name passwd > pw.dat 2>&1 &
```

- `nohup`은 터미널이 끊길 때 오는 SIGHUP을 무시하게 하고, `&`는 백그라운드로 실행한다.
- `2>&1`은 **표준 오류(2)를 표준 출력(1)과 같은 곳**(`pw.dat`)으로 보낸다는 뜻이다.

</details>

**09.** 포그라운드 작업과 백그라운드 작업의 차이를 쓰시오.

<details><summary>풀이</summary>

- **포그라운드 작업**: 명령의 실행이 끝날 때까지 기다려야 하며, 그동안 프롬프트가 나오지 않는다.
- **백그라운드 작업**: 명령 뒤에 `&`를 붙여 실행하며, 끝나기를 기다리지 않고 바로 다른 명령을 입력할 수 있다.

</details>

---

[🏠 4주차 학습 가이드](README.md) · [◀ 4-3. 파일 속성 명령](4-3-file-attribute-commands.md) · 다음 주차: [6주차 LINUX 명령 (2) — 사용자 · 파일 시스템 · 부팅 ▶](../week06-user-filesystem-commands/README.md)
