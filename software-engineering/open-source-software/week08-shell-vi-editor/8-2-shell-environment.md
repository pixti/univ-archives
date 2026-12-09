# 8-2. Shell 환경 (변수, alias, history, 프롬프트, 환경 설정 파일)

[🏠 8주차 학습 가이드](README.md) · [◀ 8-1. Shell 개요](8-1-shell-overview.md) · 다음: [8-3. vi 편집기 ▶](8-3-vi-editor.md)

---

## 1. 쉘 환경 변수 확인

| 명령 | 의미 |
|---|---|
| `echo $환경변수명` | 변수의 값을 출력한다. |
| `printf $환경변수명` | 변수의 값을 형식에 맞춰 출력한다. |
| `printenv [환경변수명]` | 환경 변수를 출력한다. 이름을 주면 그 변수만 출력한다. |
| `set` | **모든 쉘 변수**(지역 변수와 환경 변수, 함수까지)를 출력한다. |
| `env` | **환경 변수**(`export`된 변수)만 출력한다. |
| `export` | `export`된 환경 변수 목록을 출력한다. |

```text
$ echo $UID
1000
$ printenv PWD
/home/oss
```

### 주요 환경 변수

| 변수 | 의미 |
|---|---|
| `BASH` | 사용하고 있는 bash의 경로 |
| `BASH_VERSION` | 사용하고 있는 bash의 버전 |
| `COLUMNS` | 터미널의 **열(칸) 수** (기본 80) |
| `DISPLAY` | 현재 X-Window 디스플레이 위치 |
| `HISTFILE` | 히스토리 파일명 |
| `HISTFILESIZE` | 히스토리 파일의 크기 |
| `HISTSIZE` | 히스토리 개수 |
| `HOME` | 사용자의 홈 디렉터리 |
| `HOSTNAME` | 시스템의 호스트명 |
| `HOSTTYPE` | 시스템의 타입 값 |
| `LINES` | 터미널의 라인(행) 수 |
| `LOGNAME` | 로그인 사용자명 |
| `OSTYPE` | 운영체제의 타입 |
| `PS1` | 주 프롬프트 문자열 설정값 |
| `PATH` | 명령을 찾을 검색 경로 |
| `UID` | 현재 사용자의 UID 값 |


### `set`과 `env`의 차이

```text
oss@Ubuntu:~$ PROGDIR=/usr/local/src/        ← export 하지 않은 쉘(지역) 변수
oss@Ubuntu:~$ echo $PROGDIR
/usr/local/src/
oss@Ubuntu:~$ set | grep ^PROGDIR
PROGDIR=/usr/local/src/                      ← set에는 나온다
oss@Ubuntu:~$ env | grep ^PROGDIR
oss@Ubuntu:~$                                ← env에는 나오지 않는다
```

- `set`은 현재 쉘의 **모든 변수**를 보여 주므로, `export`하지 않은 지역 변수 `PROGDIR`도 나온다.
- `env`는 자식 프로세스에 전달되는 **환경 변수만** 보여 주므로 `PROGDIR`이 나오지 않는다. `export PROGDIR` 하면 `env`에도 나온다.

![지역 변수와 환경 변수의 전달 범위](images/variable-scope.svg)

---

## 2. 쉘 변수 설정과 해제

| 명령 | 의미 |
|---|---|
| `변수명=문자열` | 쉘 변수를 설정한다. `=` 양쪽에 공백을 두지 않는다. |
| `export [환경변수명]=[변수값]` | 환경 변수로 설정한다(자식 프로세스에도 전달된다). |
| `unset 변수명` | 변수를 해제(삭제)한다. |

```text
oss@Ubuntu:~$ PGMDIR=/home/oss/src
oss@Ubuntu:~$ echo $PGMDIR            ← 설정 확인
oss@Ubuntu:~$ export                  ← 환경 변수 목록 출력
oss@Ubuntu:~$ export myvar            ← 변수를 환경 변수로 지정
oss@Ubuntu:~$ export myvar=100        ← 값 설정
oss@Ubuntu:~$ echo $myvar
oss@Ubuntu:~$ export myvar=200        ← 값 변경
oss@Ubuntu:~$ echo $myvar
oss@Ubuntu:~$ unset myvar             ← 변수 해제
oss@Ubuntu:~$ echo $myvar             ← 빈 줄 출력
```

- 💡 **참고**: `declare`는 변수의 속성을 지정하여 선언하는 bash 내장 명령이다. `declare -x 변수`는 `export`와 같고, `declare -i 변수`는 정수형 변수, `declare -r 변수`는 읽기 전용 변수로 선언한다. 인자 없이 쓰면 `set`처럼 모든 변수를 출력한다.

---

## 3. 별명(alias)

```text
alias [이름='명령']      ← 별명 설정
unalias 별명             ← 별명 해제
```

```text
oss@Ubuntu:~$ alias                    ← 설정된 alias 표시
oss@Ubuntu:~$ alias list='ls -alF'     ← alias 설정
oss@Ubuntu:~$ list                     ← alias 사용
oss@Ubuntu:~$ alias rm='rm -i'         ← rm 할 때마다 확인하도록
oss@Ubuntu:~$ unalias list
oss@Ubuntu:~$ unalias rm
oss@Ubuntu:~$ unalias list rm          ← 여러 개를 한 번에 해제
```

### 별명에 인자 전달: 쉘 함수

- 쉘 함수의 정의 · 호출 · 매개변수 전달은 쉘 프로그래밍 [10-3 함수](../week10-shell-scripting/10-3-debugging-functions.md#2-함수)에서 자세히 다룬다.

- alias에는 인자를 전달할 수 없으므로, 인자가 필요하면 **쉘 함수**를 작성한다.
- 인자는 전달된 순서대로 `$1`, `$2`, `$3` ... 으로 사용한다. `$0`은 실행된 스크립트 이름이다.

```text
oss@Ubuntu:~$ function mycd {
> cd $1; pwd;
> }
oss@Ubuntu:~$ mycd /etc
/etc
oss@Ubuntu:/etc$
```

---

## 4. 히스토리(history)

- 쉘에 입력된 명령들은 로그아웃할 때 `~/.bash_history` 파일에 기록된다.
- 키보드의 `↑`, `↓` 키로 이전에 입력한 명령을 불러올 수 있다.

| 입력 | 기능 |
|---|---|
| `history` | 히스토리 목록을 번호와 함께 출력한다. |
| `!!` | 바로 직전에 실행한 명령을 재실행한다. |
| `!번호` | 히스토리에서 해당 번호의 명령을 재실행한다. |
| `!문자열` | 히스토리에서 해당 문자열로 시작하는 마지막 명령을 재실행한다. |

```text
oss@Ubuntu:~$ history
oss@Ubuntu:~$ ls -ld .?*                 ← 숨김 파일만 표시
oss@Ubuntu:~$ !!                         ← 직전 명령 재실행
oss@Ubuntu:~$ !ls                        ← ls로 시작하는 마지막 명령 재실행
oss@Ubuntu:~$ tail -n 10 .bash_history
```

---

## 5. 프롬프트 변경

- 쉘 환경 변수 **`PS1`** 에 새로운 형태의 문자열을 지정한다.
- 프롬프트에서 쓸 수 있는 이스케이프 문자를 활용하며, 색상도 지정할 수 있다.

```text
oss@Ubuntu:~$ PS1='[$PWD]'
[/home/oss] cd ..
[/home] PS1='[\u \T] (\!) $ '
[oss 14:38:01] (164) $
```

| 문자 | 기능 | 문자 | 기능 |
|---|---|---|---|
| `\a` | ASCII 벨 문자 | `\@` | 현재 시간(오전/오후) |
| `\d` | '요일 월 일' 형식 | `\u` | 사용자 이름 |
| `\h` | 호스트명 | `\v` | 배시 쉘 버전 |
| `\H` | 전체 호스트명 | `\w` | 현재 작업 디렉터리 |
| `\s` | 쉘 이름 | `\W` | 최종 작업 디렉터리(마지막 이름만) |
| `\t` | HH:MM:SS (24시간) | `\!` | 히스토리 번호 |
| `\T` | HH:MM:SS (12시간) | `\n` | 줄 바꾸기 |

---

## 6. Shell 환경 설정 파일

- **환경 설정 파일**은 사용자가 로그인할 때마다 자동으로 실행되는 명령을 저장한다. 쉘마다 다른 이름의 파일을 쓴다.

### 6.1 시스템 환경 설정 파일

시스템을 사용하는 **전체 사용자의 공통 환경**을 설정한다.

| 파일 | 기능 |
|---|---|
| `/etc/profile` | 본 쉘이나 호환되는 모든 쉘에 공통으로 적용된다(`.profile`). bash는 `/etc/bash.bashrc` 파일을 실행하고, `/etc/profile.d/*.sh` 파일을 실행한다. |
| `/etc/bash.bashrc` | 시스템 공통으로 적용되는 `.bashrc` 파일. 기본 프롬프트를 설정하고, `sudo` 명령과 관련된 힌트를 설정한다. |
| `/etc/profile.d/*.sh` | 언어나 명령별로 각각 필요한 환경을 설정한다. 필요하면 설정 파일을 추가할 수 있다. |

### 6.2 사용자 환경 설정 파일

각 사용자의 **홈 디렉터리에 숨김 파일**로 생성되며, 사용자가 직접 수정하고 관리한다.

| 파일 | 기능 |
|---|---|
| `~/.profile` | 경로 추가 등 사용자가 정의하는 환경을 설정한다. `.bashrc` 파일이 있으면 실행한다. |
| `~/.bashrc` | 히스토리의 크기를 설정하고, 기본 alias나 함수 등을 설정한다. |
| `~/.bash_aliases` | 사용자가 정의한 alias를 별도 파일로 저장한다. |
| `~/.bash_logout` | 로그아웃할 때 실행할 필요가 있는 함수 등을 설정한다. |

bash로 로그인할 때 설정 파일은 대략 다음 순서로 읽힌다. 시스템 파일이 먼저, 사용자 파일이 나중이다.

![bash 환경 설정 파일 실행 순서](images/bash-startup-files.svg)

### 6.3 다른 쉘의 환경 설정 파일

| 쉘 | 시스템 초기화 파일 | 사용자 초기화 파일 | 로그인 | 서브 쉘 | 로그아웃 |
|---|---|---|:-:|:-:|:-:|
| 본 쉘(sh) | `/etc/profile` | `$HOME/.profile` | ○ | | |
| 콘 쉘(ksh) | `/etc/profile` | `$HOME/.profile` | ○ | | |
| | | `$HOME/.kshrc` | ○ | ○ | |
| C 쉘(csh) | `/etc/.login` | `$HOME/.login` | ○ | | |
| | | `$HOME/.cshrc` | ○ | ○ | |
| | | `$HOME/.logout` | | | ○ |

- `rc` 파일(`.kshrc`, `.cshrc`)은 로그인할 때뿐 아니라 **서브 쉘을 실행할 때마다** 읽힌다.

---

## 연습문제

**01.** `set`, `env`, `export`(인자 없이)의 출력 차이를 쓰시오.

<details><summary>풀이</summary>

- `set`: 지역 변수와 환경 변수, 함수까지 **모든 쉘 변수**
- `env`: 자식 프로세스에 전달되는 **환경 변수만**
- `export`: `export`된 환경 변수 목록 (`declare -x` 형식)

</details>

**02.** 다음을 차례로 실행했을 때 각 `echo`의 출력을 쓰시오.

```bash
$ A=hello
$ export B=world
$ bash
$ echo $A
$ echo $B
$ exit
$ echo $A
```

<details><summary>풀이</summary>

1. 서브 쉘에서 `echo $A` → **빈 줄** (`A`는 export하지 않은 지역 변수라 자식에게 전달되지 않는다)
2. 서브 쉘에서 `echo $B` → `world`
3. 원래 쉘에서 `echo $A` → `hello`

</details>

**03.** 다음 일을 하는 명령을 쓰시오.

1. 변수 `PGMDIR`에 `/home/oss/src`를 저장한다.
2. 변수 `myvar`를 값 100인 환경 변수로 만든다.
3. 변수 `myvar`를 삭제한다.
4. 환경 변수 `HOME`의 값만 출력한다(두 가지 방법).
5. 현재 터미널 한 줄의 칸 수와 줄 수를 출력한다.

<details><summary>풀이</summary>

1. `PGMDIR=/home/oss/src` (`=` 양쪽에 공백을 두지 않는다)
2. `export myvar=100`
3. `unset myvar`
4. `echo $HOME`, `printenv HOME`
5. `echo $COLUMNS $LINES`

</details>

**04.** `PGMDIR = /home/oss/src`라고 입력하면 어떻게 되는지 설명하시오.

<details><summary>풀이</summary>

`=` 양쪽에 공백이 있으면 쉘은 `PGMDIR`을 **명령 이름**으로, `=`와 `/home/oss/src`를 그 인자로 해석한다. 그런 명령이 없으므로 `PGMDIR: command not found` 오류가 난다.

</details>

**05.** 다음 상황에 알맞은 명령을 쓰시오.

1. `ls -alF`를 `list`로 줄여 쓰고 싶다.
2. `rm`을 쓸 때마다 삭제 여부를 확인받고 싶다.
3. 1, 2에서 만든 별명을 한 번에 해제한다.
4. 디렉터리로 이동한 다음 현재 위치를 출력하는 `mycd`를 만든다. 디렉터리는 인자로 받는다.

<details><summary>풀이</summary>

1. `alias list='ls -alF'`
2. `alias rm='rm -i'`
3. `unalias list rm`
4. alias에는 인자를 줄 수 없으므로 함수로 만든다.

```bash
function mycd {
    cd $1; pwd;
}
```

</details>

**06.** 히스토리 목록에서 다음을 실행하는 입력을 쓰시오.

1. 바로 직전 명령
2. 히스토리 번호 52번 명령
3. `ls`로 시작하는 가장 최근 명령

<details><summary>풀이</summary>

1. `!!`
2. `!52`
3. `!ls`

</details>

**07.** 프롬프트가 `[사용자이름@호스트명 현재디렉터리전체경로]$ `처럼 보이도록 설정하는 명령을 쓰시오. 또 `PS1='[\u \T] (\!) $ '`로 설정했을 때 프롬프트에 나오는 정보를 쓰시오.

<details><summary>풀이</summary>

- `PS1='[\u@\h \w]$ '`
- 사용자 이름, 12시간 형식의 현재 시각(HH:MM:SS), 히스토리 번호. 예: `[oss 02:38:01] (164) $ `

</details>

**08.** 다음 설정 파일의 용도를 쓰고, 시스템 공통 파일과 사용자 파일로 나누시오.

> `/etc/profile`, `~/.bashrc`, `/etc/bash.bashrc`, `~/.bash_logout`, `~/.profile`

<details><summary>풀이</summary>

- **시스템 공통**: `/etc/profile`(모든 쉘에 공통 적용되는 환경), `/etc/bash.bashrc`(시스템 공통 `.bashrc`, 기본 프롬프트 설정)
- **사용자**: `~/.profile`(경로 추가 등 사용자 환경, `.bashrc` 실행), `~/.bashrc`(히스토리 크기, alias, 함수 설정), `~/.bash_logout`(로그아웃할 때 실행)

</details>

**09.** 로그인할 때마다 `ll`을 `ls -alF`로 쓰고 싶다. 어느 파일에 무엇을 추가해야 하는지 쓰고, 다시 로그인하지 않고 바로 적용하는 명령을 쓰시오.

<details><summary>풀이</summary>

- `~/.bashrc`(또는 `~/.bash_aliases`)에 `alias ll='ls -alF'`를 추가한다.
- 바로 적용: `source ~/.bashrc` (또는 `. ~/.bashrc`)

</details>

---

[🏠 8주차 학습 가이드](README.md) · [◀ 8-1. Shell 개요](8-1-shell-overview.md) · 다음: [8-3. vi 편집기 ▶](8-3-vi-editor.md)
