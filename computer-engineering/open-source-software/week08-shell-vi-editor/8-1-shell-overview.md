# 8-1. LINUX Shell 개요

[🏠 8주차 학습 가이드](README.md) · 다음: [8-2. Shell 환경 ▶](8-2-shell-environment.md)

---

## 1. Shell이란

- **쉘(Shell)** 은 커널과 사용자 사이의 **인터페이스** 역할을 한다.
- 사용자로부터 명령을 받아 해석하고 프로그램을 실행한다.
- 쉘이 커널에 일을 시키는 통로가 **시스템 호출**이다(운영체제 [2-3](../../../computer-engineering/operating-systems/week02-os-introduction/2-3-kernel.md#2-커널의-역할)). 명령을 실행할 때 쉘은 `fork()`로 자식 프로세스를 만들고 `exec()`로 그 명령을 실행한다(운영체제 [4-3](../../../computer-engineering/operating-systems/week04-process-thread/4-3-thread-unix.md#22-fork-프로세스-생성)).

![사용자 - 쉘 - 커널 - 하드웨어 관계](images/shell-interface.svg)

### Shell의 기능

| 기능 | 설명 |
|---|---|
| **명령어 해석기 기능**(Interpreter/Translator) | 사용자 명령을 해석하여 해당 프로그램에 전달한다. 로그인하면 실행되는 **로그인 쉘(Login Shell)** 은 `/etc/passwd`에서 지정한다. |
| **프로그래밍 기능** | 반복적으로 수행하는 작업을 하나의 프로그램으로 작성할 수 있다. 쉘 프로그램을 **쉘 스크립트**라고 한다. |
| **사용자 환경 설정 기능** | 초기화 파일(`.<쉘이름>rc`, `.profile`, `.config` 등)로 사용자 환경을 설정한다. |

- **로그인 쉘**: 로그인하면 자동으로 실행되는 쉘 (`/etc/passwd` 파일에서 지정)

---

## 2. Shell의 종류

| 쉘 | 명령 | 개발 | 특징 |
|---|---|---|---|
| **본 쉘**(Bourne shell) | `sh` | 스티븐 본(Stephen Bourne). 유닉스 V7에 등장한 최초의 쉘 | 단순하고 처리 속도가 빨라 시스템 관리 작업용 쉘 스크립트에 쓴다. history, alias, 작업 제어 기능이 없어 다른 쉘들이 등장했다. |
| **C 쉘**(C shell) | `csh` | 캘리포니아 버클리 대학교의 빌 조이(Bill Joy). BSD 유닉스에 포함 | history, alias 등 사용자 편의 기능을 포함한다. 쉘 스크립트 구문 형식이 **C 언어와 같아서** C 쉘이라 한다. |
| **콘 쉘**(Korn shell) | `ksh` | AT&T 벨 연구소의 데이비드 콘(David Korn). 유닉스 SVR-4에 포함 | 본 쉘과 호환성을 유지하면서 history, alias 등의 기능을 제공한다. 처리 속도가 상대적으로 빠르다. |
| **배시 쉘**(bash, Bourne-again shell) | `bash` | 본 쉘을 기반으로 브라이언 폭스(Brian Fox)가 개발(1988) | **bash = sh + csh + ksh**. GPL 라이선스로 자유롭게 사용할 수 있다. **리눅스의 기본 쉘**로 채택되었다. |
| **대시 쉘**(dash shell) | `dash` | 암키스트 쉘(ash, Almquist shell)의 NetBSD 버전을 허버트 슈가 리눅스에 이식 | 본 쉘을 기반으로 POSIX 표준을 준수하면서 크기가 상대적으로 작다. 우분투 6.10부터 본 쉘 대신 대시 쉘을 쓴다(`ls -l /bin/sh`로 확인). |

### 기본 쉘(로그인 쉘) 확인

- `grep <사용자계정> /etc/passwd`로 확인한다. 해당 사용자 정보의 **가장 마지막 항목**이 로그인 쉘이다.
  - `/etc/passwd`의 각 필드는 [6-1](../week06-user-filesystem-commands/6-1-user-management.md#2-사용자-계정-정보-파일-etcpasswd)에서 배웠다. 마지막 필드가 로그인 쉘이다.
- 프롬프트 모양으로도 알 수 있다. `$`는 sh, bash, ksh이고 `%`는 csh이다.

---

## 3. Shell 사용

### 3.1 기본 쉘 바꾸기: `chsh`

```text
chsh [옵션] [사용자명]
```

```text
oss@Ubuntu:~$ cat /etc/shells          ← 바꿀 수 있는 쉘 종류 확인
/bin/sh
/usr/bin/sh
/bin/bash
/usr/bin/bash
/bin/rbash
/usr/bin/rbash
/bin/dash
/usr/bin/dash
oss@Ubuntu:~$ echo $SHELL              ← 자신의 쉘 확인
oss@Ubuntu:~$ chsh -s sh oss
암호:
chsh: sh is an invalid shell           ← 실패
oss@Ubuntu:~$ chsh -s /bin/sh oss      ← 성공
```

- ★ 바꾸려는 쉘은 **항상 절대 경로**로 지정한다.

### 3.2 로그인 쉘과 서브 쉘

- **로그인 쉘**: 로그인할 때 실행되는 쉘
- **서브 쉘**: 쉘 안에서 다시 실행한 쉘. `exit` 또는 `Ctrl+D`로 끝내면 이전 쉘로 돌아간다.
  - 서브 쉘은 지금 쉘의 **자식 프로세스**이다. 그래서 `exit`하면 부모 쉘로 돌아간다(운영체제 [4-1 프로세스 계층 구조](../../../computer-engineering/operating-systems/week04-process-thread/4-1-process.md#5-프로세스-계층-구조)). `export`한 환경 변수만 자식에게 전달되는 것도 이 부모-자식 관계 때문이다([8-2](8-2-shell-environment.md#1-쉘-환경-변수-확인)).

![로그인 쉘과 서브 쉘](images/login-subshell.svg)

```text
oss@Ubuntu:~$ sh        ← 서브 쉘 sh 실행
$ dash                  ← 서브 쉘 dash 실행
$ exit                  ← dash 종료 → sh로
$ exit                  ← sh 종료 → bash로
oss@Ubuntu:~$
```

### 3.3 쉘 명령의 종류 확인: `type`

```text
type 쉘명령
```

쉘은 같은 이름의 명령이 여러 종류로 있을 때 다음 **우선순위**로 실행한다.

| 우선순위 | 명령 유형 | 설명 |
|:-:|---|---|
| 1 | **alias** | 특정 명령을 옵션과 함께 짧은 별칭으로 정의한 것 |
| 2 | **쉘 예약어** | 쉘 스크립트를 작성할 때 쓰는 쉘 고유의 키워드. 예: `do`, `while`, `case` |
| 3 | **함수** | 일련의 쉘 명령을 함수로 정의한 것 |
| 4 | **내장 명령** | 쉘 자체에 포함된 built-in 명령. 예: `cd`, `echo`, `pwd`, `printf` |
| 5 | **일반 명령** | 파일 시스템(`/usr/bin`, `/usr/sbin`)에 실행 파일로 존재하는 명령. 예: `ls`, `grep`, `man`, `cal` |

```text
oss@Ubuntu:~$ type cd
cd is a shell builtin
oss@Ubuntu:~$ type case
case is a shell keyword
oss@Ubuntu:~$ type ls
ls 은/는 `ls --color=auto' 의 별칭
oss@Ubuntu:~$ type ll
ll 은/는 `ls -alF' 의 별칭
```

### 3.4 쉘 일반 명령 확인: `file`

```text
file [옵션] 파일명
```

- 쉘 일반 명령은 실행 파일로 존재한다(`/usr/bin`, `/usr/sbin`).
- 실행 파일은 **바이너리 파일**이므로 `cat` 명령으로 내용을 확인할 수 없다. `file`로 파일의 종류를 확인한다.

```text
oss@Ubuntu:~$ file /usr/bin/man
/usr/bin/man: ELF 64-bit LSB shared object, x86-64, version 1 (SYSV), dynamically linked,
interpreter /lib64/ld-linux-x86-64.so.2, BuildID[sha1]=1eb41e66..., for GNU/Linux 3.2.0, stripped
```

---

## 4. 쉘 메타 문자

**메타 문자**는 쉘이 특별한 의미로 해석하는 문자이다.

| 문자 | 의미 | 예 |
|---|---|---|
| `>` | 표준 출력을 파일에 기록하는 **출력 리디렉션** (덮어쓰기) | `ls > list.txt` |
| `>>` | 표준 출력을 파일의 **끝에 추가**하는 출력 리디렉션 | `date >> list.txt` |
| `<` | 파일로부터 표준 입력을 읽어 들이는 **입력 리디렉션** | `sort < list.txt` |
| `*` | 널 문자열을 포함한 **모든 문자열**로 치환 | `ls *.txt` |
| `?` | **모든 단일 문자**로 치환 | `ls file?.c` |
| `[ ]` | 대괄호 안의 **어떠한 문자와도 일치**하는 정규식 표현 | `ls [0-9]*`, `ls [A-Za-z]*[0-9]` |
| `\|` | 표준 출력을 다음 명령의 입력으로 보내는 **파이프** | `ls \| wc -l` |
| `\|\|` | 이전 명령이 **실패하면** 실행 (조건부 실행) | `cd dir \|\| mkdir dir` |
| `;` | 명령어 분리자. 연속 명령을 **왼쪽부터 차례로** 실행 | `date; ls; pwd` |
| `&` | **백그라운드** 모드 실행 | `sleep 100 &` |
| `&&` | 이전 명령이 **성공하면** 실행 (조건부 실행) | `mkdir dir && cd dir` |
| `#` | 주석 처리 | `# comment` |
| `$` | **변수에 접근** | `echo $HOME` |
| `-` | `cd` 명령으로 디렉터리를 옮기기 **직전의 작업 디렉터리** | `cd -` |

- `ls [0-9]*`는 숫자로 시작하는 모든 파일, `ls [A-Za-z]*[0-9]`는 **영문자로 시작하고 숫자로 끝나는** 모든 파일을 나열한다(과제 #5).
- 💡 **참고**: 역따옴표(`` ` ``)나 `$( )`로 감싼 명령은 먼저 실행되고 그 결과로 바뀐다(**명령 치환**). ``echo "Today is `date`"``는 `date`의 실행 결과를 문자열 안에 넣어 출력한다.

---

## 연습문제

**01.** 쉘의 기능 세 가지를 쓰고 각각 설명하시오.

<details><summary>풀이</summary>

- **명령어 해석기 기능**: 사용자가 입력한 명령을 해석하여 해당 프로그램에 전달한다.
- **프로그래밍 기능**: 반복 작업을 쉘 스크립트라는 프로그램으로 작성할 수 있다.
- **사용자 환경 설정 기능**: 초기화 파일로 사용자 환경을 설정한다.

</details>

**02.** 다음 설명에 해당하는 쉘의 이름을 쓰시오.

1. 유닉스 V7에 등장한 최초의 쉘로, history · alias · 작업 제어 기능이 없다.
2. 스크립트 구문 형식이 C 언어와 같고 history, alias를 처음 제공했다.
3. 본 쉘을 기반으로 개발되었고 sh, csh, ksh의 기능을 포함하며 리눅스의 기본 쉘이다.
4. 우분투에서 `/bin/sh`가 가리키는, POSIX 표준을 따르는 작은 쉘이다.

<details><summary>풀이</summary>

1. 본 쉘(`sh`)
2. C 쉘(`csh`)
3. 배시 쉘(`bash`)
4. 대시 쉘(`dash`)

</details>

**03.** 다음 일을 하는 명령을 쓰시오.

1. 사용자 `oss`의 로그인 쉘이 무엇인지 확인한다.
2. 시스템에서 바꿀 수 있는 쉘의 목록을 본다.
3. 현재 사용 중인 쉘을 확인한다.
4. 사용자 `oss`의 로그인 쉘을 `sh`로 바꾼다.

<details><summary>풀이</summary>

1. `grep oss /etc/passwd` (마지막 항목이 로그인 쉘)
2. `cat /etc/shells`
3. `echo $SHELL`
4. `chsh -s /bin/sh oss` (쉘은 반드시 **절대 경로**로 지정한다. `chsh -s sh oss`는 실패한다)

</details>

**04.** bash 로그인 쉘에서 다음을 차례로 입력했다. 입력할 때마다 지금 실행 중인 쉘이 무엇인지 쓰시오.

```text
$ sh
$ dash
$ exit
$ exit
```

<details><summary>풀이</summary>

1. `sh` → sh (bash의 서브 쉘)
2. `dash` → dash (sh의 서브 쉘)
3. `exit` → sh (dash가 끝나 부모로)
4. `exit` → bash (sh가 끝나 로그인 쉘로)

</details>

**05.** 같은 이름의 명령이 여러 종류로 있을 때 쉘이 실행하는 우선순위를 높은 순서대로 쓰시오. 또 명령의 종류를 확인하는 명령과, 일반 명령 파일의 종류를 확인하는 명령을 쓰시오.

<details><summary>풀이</summary>

- alias → 쉘 예약어 → 함수 → 내장 명령 → 일반 명령
- 명령 종류 확인: `type 명령` (예: `type cd` → shell builtin)
- 파일 종류 확인: `file /usr/bin/man` (실행 파일은 바이너리라 `cat`으로 볼 수 없다)

</details>

**06.** 다음 일을 하는 명령을 메타 문자를 사용하여 쓰시오.

1. `ls -l`의 결과를 `list.txt`에 저장한다(기존 내용은 지운다).
2. `date`의 결과를 `list.txt`의 끝에 덧붙인다.
3. 현재 디렉터리의 파일 개수를 센다.
4. 숫자로 시작하는 모든 파일을 나열한다.
5. 영문자로 시작하고 숫자로 끝나는 모든 파일을 나열한다.
6. `dir` 디렉터리를 만들고, **만들기에 성공하면** 그 디렉터리로 이동한다.
7. `dir`로 이동하고, **이동에 실패하면** `dir`을 만든다.
8. `sleep 100`을 백그라운드로 실행한다.

<details><summary>풀이</summary>

1. `ls -l > list.txt`
2. `date >> list.txt`
3. `ls | wc -l`
4. `ls [0-9]*`
5. `ls [A-Za-z]*[0-9]`
6. `mkdir dir && cd dir`
7. `cd dir || mkdir dir`
8. `sleep 100 &`

</details>

**07.** 현재 디렉터리에 `file1.c`, `file2.c`, `file10.c`, `filea.c`, `main.c`가 있다. 다음 명령의 출력을 쓰시오.

1. `ls file?.c`
2. `ls file*.c`
3. `ls file[0-9].c`

<details><summary>풀이</summary>

1. `file1.c file2.c filea.c` (`?`는 정확히 한 글자)
2. `file1.c file10.c file2.c filea.c` (`*`는 0개 이상의 아무 문자열)
3. `file1.c file2.c` (`[0-9]`는 숫자 한 글자)

</details>

**08.** 다음 명령의 출력을 쓰시오. 오늘은 `2026년 12월 9일 수요일`이라고 가정한다(`date +%Y` 출력은 `2026`).

```bash
echo "This year is `date +%Y`"
echo 'This year is $(date +%Y)'
```

<details><summary>풀이</summary>

```text
This year is 2026
This year is $(date +%Y)
```

큰따옴표 안에서는 명령 치환이 일어나지만, 작은따옴표 안에서는 모든 문자가 글자 그대로 출력된다.

</details>

---

[🏠 8주차 학습 가이드](README.md) · 다음: [8-2. Shell 환경 ▶](8-2-shell-environment.md)
