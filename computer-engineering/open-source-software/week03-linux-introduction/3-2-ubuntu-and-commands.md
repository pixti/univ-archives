# 3-2. Ubuntu LINUX와 명령 사용

[🏠 3주차 학습 가이드](README.md) · [◀ 3-1. LINUX의 기초](3-1-linux-basics.md) · 다음 주차: [4주차 LINUX 명령 (1) — 파일 · 프로세스 ▶](../week04-file-process-commands/README.md)

---

## 1. Ubuntu LINUX 소개

- **Debian 계열** 리눅스이다.
- **GNOME**(GNU Network Object Model Environment, 그놈)을 기본 GUI 데스크톱 환경으로 사용한다.
- 영국 **캐노니컬(Canonical)** 사가 지원한다. 우분투 개발 지휘자는 마크 셔틀워스이다.
- 기본 철학: "전 세계의 누구나 어렵지 않게 리눅스를 사용하자"
- 응용 소프트웨어: LibreOffice, Firefox 웹 브라우저, Mozilla Thunderbird(메일 · 채팅), Remmina(원격 데스크톱), Shotwell(사진) 등
- **매 6개월마다** 새로운 버전을 공개하고, **LTS(Long Term Support) 버전은 2년에 한 번씩** 출시한다.

### Ubuntu 버전 관리

- 배포판이 나온 **연도와 월**로 버전을 구성한다. 예: 2026년 4월 → **26.04**
- 코드명은 **알파벳 순서의 형용사와 동물 이름**을 조합하여 붙인다.

| 버전 | 코드명 | 커널 버전 | 배포일 | 지원 기간 |
|---|---|---|---|---|
| 17.04 | Zesty Zapus (자극하는 자푸스) | 4.10.0 | 2017.04.13 | \~2018.02 |
| 18.04 LTS | Bionic Beaver (초인적인 비버) | 4.15.0 | 2018.04.26 | \~2023.04 |
| 18.10 | Cosmic Cuttlefish (우주의 오징어) | 4.18.0 | 2018.10.18 | \~2019.07 |
| 19.04 | Disco Dingo (춤추는 들개) | 5.0.0 | 2019.10.17 | \~2020.01 |
| 19.10 | Eoan Ermine (새벽녘의 족제비) | 5.3.0 | 2019.10.17 | \~2020.07 |
| 20.04 LTS | Focal Fossa (관심받는 고양이) | 5.4.0 | 2020.04.23 | \~2025.04 |
| 20.10 | Groovy Gorilla (멋진 고릴라) | 5.8 | 2020.10.22 | \~2021.07 |
| 21.04 | Hirsute Hippo (털 많은 하마) | 5.11 | 2021.04.22 | \~2022.01 |
| 21.10 | Impish Indri (장난꾸러기 여우원숭이) | 5.13 | 2021.10.14 | \~2022.07 |
| 22.04 LTS | Jammy Jellyfish (운 좋은 해파리) | 5.15 | 2022.04.21 | \~2027.04 |
| 24.04 LTS | Noble Numbat (고귀한 개미핥기) | 6.8 | 2024.04.25 | \~2029.06 |
| 26.04 LTS | Resolute Raccoon (단호한 너구리) | 7.0 | 2026.04.23 | \~2031.04 |

---

## 2. Ubuntu 윈도우 사용

### 2.1 화면 구성 (GNOME 데스크톱)

| 구성 요소 | 역할 |
|---|---|
| 현재 활동 | 자주 사용하는 프로그램의 아이콘과 현재 실행 중인 프로그램의 스냅샷을 출력한다. |
| 날짜와 시간 | 날짜와 시간, 알림 사항을 관리한다. |
| 한글 입력 방식 선택 | - |
| 기타 설정 | 소리 조절, 네트워크 설정, 사용자 정보, 시스템 설정, 리눅스 종료 |
| 우분투 데스크톱 | 왼쪽의 단축 아이콘 막대(독). 아래쪽에 "앱 표시" 버튼이 있다. |
| 바탕 화면 | - |

### 2.2 파일 탐색기

- 데스크톱에 로그인 사용자명과 같은 이름의 파일 탐색기가 표시된다.
- 윈도우즈와 같은 방식으로 탐색할 수 있다.
- 폴더 관리(생성 / 열기 / 삭제 / 이름 변경)와 파일 관리(열기 / 삭제 / 이름 변경)를 할 수 있다.

### 2.3 터미널

- "리눅스를 사용하려면 터미널을 사용할 수밖에 없다." 터미널은 리눅스의 **CLI(Command Line Interface)** 역할을 한다.
- 실행 방법
  - 바탕 화면에서 마우스 오른쪽 버튼을 누르고 "터미널로 열기"를 선택한다.
  - [앱 표시]를 누르고 "터미널" 아이콘을 누른다.
  - 파일 탐색기에서 폴더를 선택한 뒤 마우스 오른쪽 버튼을 누르고 "터미널에서 열기"를 선택한다.
  - 단축키 `Ctrl+Alt+T`

#### 프롬프트(prompt)

- 프롬프트는 사용자의 명령 입력을 기다리는 표시이다.
- 쉘에 따라 다르게 표시된다. **bash 쉘은 `$`, 시스템 관리자(root)는 `#`** 으로 표시한다.
  ```text
  oss@Ubuntu:~$              ← 일반 사용자 oss, 호스트 Ubuntu, 현재 디렉터리 ~
  root@Ubuntu:/home/oss#     ← 관리자 root
  ```
- `sudo`는 superuser do(substitute user do), `su`는 superuser(switch user)의 약자이다.
- 터미널의 기본 디렉터리는 **사용자의 홈 디렉터리**이다.
- 프롬프트는 홈 디렉터리의 쉘 리소스 파일(`.<쉘이름>rc`, 예: `.bashrc`)에서 바꿀 수 있다. 예를 들어 `\u@\h:\w`는 사용자 이름(username), 호스트 이름(hostname), 작업 디렉터리(working directory)를 뜻한다.

#### 명령 행 편집 방법

| 동작 | 키 |
|---|---|
| 명령 입력 시작 위치 | 프롬프트 뒤에 깜빡이는 커서 |
| 문자 지우기 | `Backspace`(←) 또는 `Delete` |
| 단어 지우기 | `Ctrl+w` |
| 문장 지우기 | `Ctrl+u` |
| 이전 명령 탐색 | `↑`, `↓` |

- 입력한 모든 명령은 홈 디렉터리의 `.<쉘 이름>_history` 파일(bash는 `.bash_history`)에 저장된다.

---

## 3. Ubuntu 명령 사용

### 3.1 명령의 구조

```text
명령 [옵션] [인자]
```

| 요소 | 설명 |
|---|---|
| **명령** | 리눅스를 사용하기 위해 사용자가 입력하는 명령어. `date`, `man`, `ls`, `cp`, `mv` 등 수백 가지가 있다. |
| **옵션** | 명령의 세부 기능을 선택한다. `-` 또는 `--`로 시작하고 영문 소문자나 대문자로 구성된다. 여러 옵션을 동시에 사용할 수 있으며, 명령별 옵션은 `man` 명령으로 확인한다. |
| **인자** | 명령으로 전달되는 값이다. 명령에 따라 인자가 없을 수도 있으며, `man` 명령으로 확인한다. |

프롬프트 뒤에 명령을 입력한 한 줄을 나누어 보면 다음과 같다.

![프롬프트 oss@Ubuntu:~$ 와 명령 ls -a /usr 의 각 부분](images/prompt-command.svg)

- 리눅스 배포판마다 옵션이 약간씩 다르지만 거의 같다.
- 입력된 명령은 리눅스를 구성하는 **쉘**이 해석하고 실행한다.

### 3.2 명령 사용법

| 형태 | 예 | 의미 |
|---|---|---|
| 명령만 사용 | `ls` | 현재 디렉터리의 파일 목록 |
| 명령 + 옵션 | `ls -a` | 숨김 파일(`.`으로 시작)까지 모두 표시 |
| 명령 + 인자 | `ls /usr` | `/usr` 디렉터리의 파일 목록 |
| 명령 + 옵션 + 인자 | `ls -a /usr` | `/usr`의 숨김 파일까지 모두 표시 |

```text
oss@Ubuntu:~$ ls
Desktop  Documents  Downloads  Music  Pictures  Public  Templates  Videos  snap
oss@Ubuntu:~$ ls -a
.   ..   .bash_history  .bash_logout  .bashrc  .cache  .config  .gnupg  .local  .profile  .ssh  ...
oss@Ubuntu:~$ ls -a /usr
.  ..  bin  games  include  lib  lib64  libexec  local  sbin  share  src
oss@Ubuntu:~$ ls /usr
bin  games  include  lib  lib64  libexec  local  sbin  share  src
```

### 3.3 [실습] 기초 명령

| 명령 | 설명 (manual) | 하는 일 |
|---|---|---|
| `ls` | list directory contents | 디렉터리 내용을 나열한다. |
| `uname` | print system information | 시스템 정보를 출력한다. `-a`는 모든 정보 |
| `date` | print or set the system date and time | 날짜와 시간을 출력하거나 설정한다. |
| `time` | run programs and summarize system usage | 프로그램을 실행하고 걸린 시간 등 자원 사용량을 요약한다. |
| `cat` | concatenate files and print on the standard output | 파일을 이어 붙여 표준 출력으로 내보낸다(파일 내용 보기). |
| `cal` | displays a calendar and the date of Easter | 달력을 출력한다. |
| `man` | an interface to the system reference manuals | 명령의 매뉴얼을 본다. |
| `clear` | clear the terminal screen | 터미널 화면을 지운다. |
| `exit` | close this terminal emulator | 터미널(쉘)을 종료한다. |

---

## 4. 과제 #2: Ubuntu 명령 사용

- 아래 명령을 터미널에서 입력하고, 출력 결과를 `사용자이름_학번_02.txt` 파일로 만들어 제출한다.
- 파일을 새로 만들지 않고 기존 파일에 **덧붙일(추가할) 때는 리디렉션 `>>`** 를 사용한다.
  ```bash
  ls >> 사용자이름_학번_02.txt
  uname -a >> 사용자이름_학번_02.txt
  ```
- 파일 제출은 우분투에 설치된 Firefox 웹 브라우저에서 강의지원시스템에 로그인하여 한다.

| 명령 | 의미 |
|---|---|
| `pwd` | 현재 작업 디렉터리를 출력한다. |
| `date` | 현재 날짜와 시간을 출력한다. |
| `uname -a` | 시스템 정보를 모두 출력한다. |
| `ls -a` | 숨김 파일까지 모두 나열한다. |
| `ls -al` | 숨김 파일까지 상세 정보(권한, 소유자, 크기, 시간)와 함께 나열한다. |
| `ncal -e 2026` | 2026년 부활절(Easter) 날짜를 출력한다. |
| `cal -B2 -A3` | 이번 달을 기준으로 이전(Before) 2개월, 이후(After) 3개월의 달력을 출력한다. |
| `cat /proc/cpuinfo` | CPU 정보를 출력한다. |
| `df -h` | 파일 시스템별 디스크 사용량을 알기 쉬운 단위로 출력한다. |
| `du -sh` | 현재 디렉터리의 전체 디스크 사용량을 알기 쉬운 단위로 출력한다. |

- 💡 `>`는 파일을 새로 만들어 덮어쓰고, `>>`는 파일 끝에 덧붙인다(8주차 쉘 메타 문자).

---

## 연습문제

**01.** Ubuntu의 버전 번호를 붙이는 방법과 코드명을 짓는 방법을 쓰시오. 또 일반 버전과 LTS 버전은 각각 얼마마다 나오는지 쓰시오.

<details><summary>풀이</summary>

- **버전 번호**: 배포판이 나온 **연도.월**. 예: 2026년 4월 → 26.04
- **코드명**: **알파벳 순서의 형용사 + 동물 이름**. 예: Noble Numbat, Resolute Raccoon
- 일반 버전은 **6개월마다**, LTS 버전은 **2년마다** 나온다.

</details>

**02.** 다음 프롬프트에서 각 부분이 뜻하는 것을 쓰시오.

```text
root@Ubuntu:/home/oss#
```

<details><summary>풀이</summary>

- `root`: 사용자 이름(관리자)
- `Ubuntu`: 호스트 이름
- `/home/oss`: 현재 작업 디렉터리
- `#`: 관리자(root)의 프롬프트. 일반 사용자는 `$`이다.

</details>

**03.** 명령 행에서 다음 동작을 하는 키를 쓰시오.

1. 커서 앞의 단어 하나 지우기
2. 입력 중인 문장 전체 지우기
3. 이전에 입력한 명령 불러오기

<details><summary>풀이</summary>

1. `Ctrl+w`
2. `Ctrl+u`
3. `↑` (다음 명령은 `↓`)

</details>

**04.** 리눅스 명령의 일반적인 형식을 쓰고, 옵션과 인자의 차이를 설명하시오.

<details><summary>풀이</summary>

```text
명령 [옵션] [인자]
```

- **옵션**: 명령의 세부 기능을 고른다. `-` 또는 `--`로 시작하며 여러 개를 함께 쓸 수 있다.
- **인자**: 명령이 처리할 대상(파일, 디렉터리 등)으로 전달되는 값이다. 명령에 따라 없을 수도 있다.

</details>

**05.** 다음 일을 하는 명령을 쓰시오.

1. `/usr` 디렉터리의 숨김 파일까지 모두 나열한다.
2. 현재 디렉터리의 파일을 숨김 파일까지 권한 · 소유자 · 크기 · 시간과 함께 나열한다.
3. `ls` 명령의 매뉴얼을 본다.
4. 2026년의 부활절 날짜를 출력한다.
5. 이번 달을 기준으로 이전 2개월, 이후 3개월의 달력을 출력한다.
6. CPU 정보를 출력한다.
7. 파일 시스템별 디스크 사용량을 알기 쉬운 단위로 출력한다.
8. 현재 디렉터리의 전체 디스크 사용량을 알기 쉬운 단위로 출력한다.

<details><summary>풀이</summary>

1. `ls -a /usr`
2. `ls -al`
3. `man ls`
4. `ncal -e 2026`
5. `cal -B2 -A3`
6. `cat /proc/cpuinfo`
7. `df -h`
8. `du -sh`

</details>

**06.** 다음 명령을 차례로 실행했을 때 `result.txt`에 남는 내용을 설명하시오.

```bash
$ date > result.txt
$ pwd > result.txt
$ uname -a >> result.txt
```

<details><summary>풀이</summary>

`>`는 파일을 새로 만들어 **덮어쓰고**, `>>`는 파일 끝에 **덧붙인다**. 두 번째 명령이 `date`의 결과를 덮어쓰므로, 남는 내용은 `pwd`의 결과(현재 작업 디렉터리) 한 줄과 그 아래 `uname -a`의 결과(시스템 정보)이다.

</details>

**07.** `ls`와 `ls -a`의 출력 차이를 설명하시오. 또 `ls -a`에서 보이는 `.`과 `..`은 무엇인지 쓰시오.

<details><summary>풀이</summary>

- `ls -a`는 이름이 `.`으로 시작하는 **숨김 파일**(`.bashrc`, `.profile` 등)까지 모두 보여 준다. `ls`는 숨김 파일을 보여 주지 않는다.
- `.`은 **현재 디렉터리**, `..`은 **상위(부모) 디렉터리**이다.

</details>

**08.** 터미널에서 입력한 명령은 어디에 기록되는지 쓰시오(bash 기준).

<details><summary>풀이</summary>

홈 디렉터리의 `.bash_history` 파일에 저장된다.

</details>

---

[🏠 3주차 학습 가이드](README.md) · [◀ 3-1. LINUX의 기초](3-1-linux-basics.md) · 다음 주차: [4주차 LINUX 명령 (1) — 파일 · 프로세스 ▶](../week04-file-process-commands/README.md)
