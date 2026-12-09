# Week 08: LINUX 개발 환경 (1) — Shell · vi 편집기

[🏠 오픈소스소프트웨어](../README.md) · **8주차 학습 가이드** · 📑 [8-1](8-1-shell-overview.md) · [8-2](8-2-shell-environment.md) · [8-3](8-3-vi-editor.md)

[◀ 6-4. LINUX 부팅과 종료](../week06-user-filesystem-commands/6-4-boot-shutdown.md) · 다음: [8-1. LINUX Shell 개요 ▶](8-1-shell-overview.md)

오픈소스소프트웨어 8주차 정리이다. 쉘의 기능과 종류, 쉘 명령의 종류, 메타 문자, 환경 변수와 alias · history · 프롬프트, 환경 설정 파일, vi 편집기를 다룬다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 8-1 | [Shell 개요](8-1-shell-overview.md) | 쉘의 기능, sh · csh · ksh · bash · dash, `chsh`, 로그인 쉘과 서브 쉘, `type`과 명령 우선순위, 메타 문자 |
| 8-2 | [Shell 환경](8-2-shell-environment.md) | 환경 변수 확인(`echo` `printenv` `set` `env` `export`), 변수 설정 · 해제, `alias` · 쉘 함수, `history`와 `!!`, `PS1` 프롬프트, 환경 설정 파일 |
| 8-3 | [vi 편집기](8-3-vi-editor.md) | 편집기 종류(ed, ex, sed, vi, emacs), 명령 · 입력 · 실행 모드, 커서 이동 · 수정 · 삭제 · 복사 · 붙이기, 검색 · 바꾸기 · 파일 명령, `:set`, `.exrc` |

## 핵심 정리

- **쉘**
  - 커널과 사용자 사이의 인터페이스로, 명령어 해석, 프로그래밍, 사용자 환경 설정 기능을 한다.
  - bash는 sh + csh + ksh의 기능을 합친 리눅스 기본 쉘이고, 우분투의 `/bin/sh`는 dash이다.
  - 로그인 쉘은 `/etc/passwd`의 마지막 항목이며, `chsh -s /bin/sh`처럼 절대 경로로 바꾼다.
- **명령 우선순위**
  - alias → 쉘 예약어 → 함수 → 내장 명령 → 일반 명령 순서이다. `type`으로 종류를 확인한다.
- **메타 문자**
  - `>`는 덮어쓰기, `>>`는 덧붙이기, `<`는 입력 리디렉션, `|`는 파이프이다.
  - `*`는 모든 문자열, `?`는 한 글자, `[ ]`는 괄호 안의 한 글자와 일치한다.
  - `;`는 차례로 실행, `&&`는 앞 명령이 성공하면, `||`는 실패하면 뒤 명령을 실행한다.
- **변수**
  - `변수=값`(공백 없음)으로 만들고, `export`하면 환경 변수가 되며, `unset`으로 지운다.
  - `set`은 모든 쉘 변수를, `env`는 export된 환경 변수만 보여 준다.
- **alias와 history**
  - alias에는 인자를 줄 수 없으므로 인자가 필요하면 쉘 함수(`$1`, `$2`)를 쓴다.
  - `!!`는 직전 명령, `!번호`는 해당 번호, `!문자열`은 그 문자열로 시작하는 마지막 명령을 다시 실행한다.
- **환경 설정 파일**
  - 시스템 전체는 `/etc/profile`, `/etc/bash.bashrc`이고, 사용자는 `~/.profile`, `~/.bashrc`, `~/.bash_aliases`, `~/.bash_logout`이다.
- **vi 모드**
  - 명령 모드에서 `i` `a` `o`로 입력 모드, `:` `/` `?`로 실행 모드에 들어가고, `Esc`로 명령 모드에 돌아온다.
  - `:wq`는 저장 후 종료, `:q!`는 저장하지 않고 종료, `ZZ`는 저장 후 종료이다.
  - `dd` 행 삭제, `yy` 행 복사, `p` 붙이기, `u` 취소, `:%s/A/B/g`는 전체 바꾸기이다.

## 과제 #5: LINUX Shell 실습

교안의 예제를 한 번씩 수행한 뒤, 다음 주제에 대해 예를 포함한 과제 보고서(`이름_학번_05.odt`)를 제출한다.

1. 쉘 환경 변수 설정에 사용되는 `env`, `set`, `export`, `declare` 명령을 비교 설명하라.
   - `set`은 지역 변수를 포함한 모든 쉘 변수를, `env`는 환경 변수만 출력한다(`env 변수=값 명령`처럼 환경을 바꿔 명령을 실행할 수도 있다).
   - `export`는 변수를 환경 변수로 만들어 자식 프로세스에 전달한다.
   - `declare`는 변수의 속성(`-x` export, `-i` 정수, `-r` 읽기 전용)을 지정하여 선언한다. → [8-2](8-2-shell-environment.md)
2. 파일명이 영문자로 시작하고 숫자로 끝나는 모든 파일의 목록을 출력하는 명령을 제시하라.
   ```bash
   $ ls [A-Za-z]*[0-9]
   ```
3. 다음 명령의 의미와 동작 과정을 설명하라.
   ```bash
   $ echo "Today is `date`"
   $ ls /usr/bin/`uname -m`
   ```
   - 역따옴표 안의 명령이 먼저 실행되고 그 결과로 바뀐다(명령 치환).
   - 첫 번째는 `date`의 결과(현재 날짜와 시간)를 넣어 `Today is ...`를 출력한다.
   - 두 번째는 `uname -m`의 결과(하드웨어 이름, 예: `x86_64`)로 경로를 만들어 `ls /usr/bin/x86_64`를 실행한다.
4. 다음 `aliasfunc` 함수의 의미와 수행 과정을 설명하라.
   ```bash
   $ function aliasfunc {
   > ls -alF $1; printf "Count = %d items\n" `ls -alF $1 | wc -l`;
   > }
   ```
   - 첫 번째 인자(`$1`)로 받은 디렉터리의 내용을 `ls -alF`로 자세히 출력한다.
   - 이어서 같은 출력의 행 수를 `wc -l`로 세어 `Count = N items` 형식으로 출력한다.

---

[🏠 오픈소스소프트웨어](../README.md) · **8주차 학습 가이드** · 📑 [8-1](8-1-shell-overview.md) · [8-2](8-2-shell-environment.md) · [8-3](8-3-vi-editor.md)

[◀ 6-4. LINUX 부팅과 종료](../week06-user-filesystem-commands/6-4-boot-shutdown.md) · 다음: [8-1. LINUX Shell 개요 ▶](8-1-shell-overview.md)
