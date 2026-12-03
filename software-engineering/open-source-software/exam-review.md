# 오픈소스소프트웨어 시험 대비 정리

[🏠 오픈소스소프트웨어](README.md)

주차별 노트의 내용을 시험 유형에 맞춰 다시 모은 문서이다. 자세한 설명과 예제는 각 주차 노트를 참고한다.

## 시험 출제 형식

| 유형 | 내용 | 대비 방법 |
|---|---|---|
| **개념** | 오픈 소스와 라이선스, 리눅스의 구조와 특징, 파일 · 프로세스 · 사용자 · 파일 시스템 · 부팅, 쉘, 패키지, 버전 관리 | [4. 핵심 개념 점검](#4-핵심-개념-점검) |
| **명령** | 명령의 기능과 옵션, 실행 결과 | [1. 상황별 명령](#1-상황별-명령), 각 주차의 명령 표 |
| **상황 → 명령** | "이런 일을 할 때 어떤 명령을 쓰면 좋은가" | [1. 상황별 명령](#1-상황별-명령), [2. 헷갈리는 명령 비교](#2-헷갈리는-명령-비교) |
| **Shell 프로그래밍** | 쉘 스크립트 읽기 · 작성 | [3. Shell 프로그래밍 요약](#3-shell-프로그래밍-요약), [10주차](week10-shell-scripting/README.md) |

- ⚠ **Git은 실습을 하지 않았으므로 Git 명령은 출제되지 않는다.** 버전 관리와 Git의 개념은 [14주차](week14-git-basics/README.md)에서 확인한다.

---

## 1. 상황별 명령

### 1.1 디렉터리와 파일 다루기 → [4주차](week04-file-process-commands/4-2-file-commands.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 현재 위치 확인 | `pwd` |
| 홈 디렉터리로 이동 / 직전 디렉터리로 이동 | `cd` 또는 `cd ~` / `cd -` |
| 숨김 파일까지 상세하게 보기 | `ls -al` |
| 하위 디렉터리까지 모두 보기 | `ls -R` |
| 파일 종류 기호(`/`, `*`, `@`)를 붙여 보기 | `ls -F` |
| inode 번호 보기 | `ls -i` |
| 디렉터리 자체의 정보 보기 | `ls -ld 디렉터리` |
| 중간 디렉터리까지 한 번에 만들기 | `mkdir -p a/b/c` |
| 빈 디렉터리 삭제 | `rmdir 디렉터리` |
| 내용이 있는 디렉터리 삭제 | `rm -r 디렉터리` |
| 삭제 전에 확인받기 | `rm -i 파일` |
| 파일 복사 / 디렉터리 복사 | `cp 원본 대상` / `cp -r 원본 대상` |
| 덮어쓰기 전에 확인받으며 복사 · 이동 | `cp -i`, `mv -i` |
| 파일 이름 바꾸기 · 이동 | `mv 원본 대상` |
| 하드 링크 / 심볼릭 링크 만들기 | `ln 원본 링크` / `ln -s 원본 링크` |
| 빈 파일 만들기, 수정 시간 바꾸기 | `touch 파일`, `touch -t 시간 파일` |

### 1.2 파일 내용 보기와 검색 → [4주차](week04-file-process-commands/4-2-file-commands.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 짧은 파일 내용을 한 번에 보기 (행 번호 포함) | `cat 파일` (`cat -n 파일`) |
| 긴 파일을 화면 단위로 보기 | `more 파일`, `less 파일` |
| 앞부분 / 뒷부분 n줄만 보기 | `head -n 5 파일` / `tail -n 5 파일` |
| 계속 추가되는 로그 파일 지켜보기 | `tail -f 파일` |
| 파일에서 특정 문자열이 들어 있는 행 찾기 | `grep 패턴 파일` |
| 패턴이 들어 있는 파일 이름만 보기 | `grep -l 패턴 *.txt` |
| 행 번호와 함께 찾기 | `grep -n 패턴 파일` |
| 패턴이 없는 행만 보기 | `grep -v 패턴 파일` |
| 이름으로 파일 찾기 | `find 경로 -name 이름` |
| 특정 사용자가 소유한 파일 찾기 | `find 경로 -user 사용자` |
| 일반 파일 / 디렉터리만 찾기 | `find 경로 -type f` / `-type d` |
| 크기가 큰 파일 찾기 | `find 경로 -size +5M` |
| 찾은 파일마다 명령 실행 (확인 없이 / 확인하며) | `find ... -exec 명령 {} \;` / `-ok 명령 {} \;` |
| 명령의 실행 파일 · 매뉴얼 위치 찾기 | `whereis 명령` |
| PATH에서 실행되는 명령의 위치 찾기 | `which 명령` |
| 파일 종류 확인 | `file 파일` |
| 명령 사용법 보기 | `man 명령` |

### 1.3 접근 권한과 소유권 → [4주차](week04-file-process-commands/4-3-file-attribute-commands.md), [6주차](week06-user-filesystem-commands/6-2-user-group-commands.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 소유자의 쓰기 권한 제거 | `chmod u-w 파일` |
| 모두에게 실행 권한 추가 | `chmod a+x 파일` (또는 `chmod +x`) |
| 소유자만 읽기 · 쓰기 (`rw-------`) | `chmod 600 파일` |
| 스크립트를 실행 가능하게 (`rwxr-xr-x`) | `chmod 755 파일` |
| 현재 기본 권한 마스크 확인 / 기호로 확인 | `umask` / `umask -S` |
| 새 파일을 소유자만 쓰게 만들기 | `umask 077` (새 파일 600, 새 디렉터리 700) |
| 파일 소유자 바꾸기 / 소유자와 그룹 함께 | `sudo chown 사용자 파일` / `sudo chown 사용자:그룹 파일` |
| 파일 소유 그룹 바꾸기 | `sudo chgrp 그룹 파일` |

### 1.4 프로세스와 작업 제어 → [4주차](week04-file-process-commands/4-4-process-commands.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 현재 터미널의 프로세스 보기 (상세) | `ps` (`ps -f`) |
| 시스템의 모든 프로세스 상세 보기 | `ps -ef` 또는 `ps aux` |
| 특정 사용자의 프로세스 보기 | `ps -u 사용자`, `ps -fu 사용자` |
| 특정 PID의 프로세스 보기 | `ps -p PID` |
| 특정 이름의 프로세스 찾기 | `ps -ef \| grep 이름`, `pgrep -l 이름` |
| 이름이 정확히 일치하는 프로세스의 PID | `pgrep -x 이름` |
| 프로세스 종료 (SIGTERM, 15) | `kill PID` |
| 종료되지 않는 프로세스 강제 종료 (SIGKILL, 9) | `kill -9 PID` |
| 이름으로 프로세스 종료 | `pkill 이름` |
| CPU · 메모리 사용 상황을 실시간으로 보기 | `top` |
| 명령을 백그라운드로 실행 | `명령 &` |
| 백그라운드 작업 목록 | `jobs` |
| 정지(`Ctrl+Z`)된 작업을 백그라운드에서 계속 | `bg %번호` |
| 백그라운드 작업을 포그라운드로 | `fg %번호` |
| 로그아웃해도 계속 실행 | `nohup 명령 &` |
| 프로세스 트리 보기 | `pstree` |

### 1.5 사용자와 그룹 → [6주차](week06-user-filesystem-commands/6-2-user-group-commands.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 홈 디렉터리와 함께 계정 만들기 | `sudo useradd -m -d /home/user2 user2` |
| UID · GID · 쉘을 지정하여 계정 만들기 | `sudo useradd -m -u 2000 -g 100 -s /bin/sh user3` |
| 대화형으로 계정 만들기 | `sudo adduser 사용자` |
| 계정 생성 기본값 확인 | `useradd -D` |
| UID / 로그인 이름 / 홈 디렉터리 바꾸기 | `sudo usermod -u` / `-l 새이름 옛이름` / `-d` |
| 비밀번호 바꾸기 / 삭제 | `passwd` (`sudo passwd 사용자`) / `sudo passwd -d 사용자` |
| 비밀번호 유효 기간 확인 · 설정 | `sudo chage -l 사용자`, `chage -m` `-M` `-W` `-I` `-E` |
| 계정 삭제 / 홈 디렉터리까지 삭제 | `sudo userdel 사용자` / `sudo userdel -r 사용자` |
| 그룹 만들기 (GID 지정) | `sudo groupadd -g 3000 그룹`, `sudo addgroup --gid 4000 그룹` |
| 그룹의 GID / 이름 바꾸기 | `sudo groupmod -g` / `-n 새이름 옛이름` |
| 그룹 삭제 | `sudo groupdel 그룹` |
| 그룹에 멤버 추가 / 삭제 | `sudo gpasswd -a 사용자 그룹` / `-d` |
| 그룹 암호 설정 / 제거 | `sudo gpasswd 그룹` / `sudo gpasswd -r 그룹` |
| 현재 소속 그룹을 바꾸기 | `newgrp 그룹` |
| 로그인한 사용자 보기 / 하는 일까지 | `who` / `w` |
| 로그인 · 로그아웃 기록 보기 | `last` |
| 현재 유효 사용자(EUID) / UID · GID 전체 | `whoami` / `id` |
| 소속 그룹 확인 | `groups [사용자]` |
| root 권한으로 명령 하나 실행 | `sudo 명령` |
| 다른 사용자로 전환 | `su - 사용자` |

### 1.6 파일 시스템, 디스크, 부팅 · 종료 → [6주차](week06-user-filesystem-commands/README.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 현재 마운트 정보 보기 | `mount` |
| 장치를 디렉터리에 연결 | `mount /dev/sdb1 /mnt` (`-t 종류`) |
| 마운트 해제 | `umount /mnt` 또는 `umount /dev/sdb1` |
| 부팅할 때 자동으로 마운트되게 | `/etc/fstab`에 설정 |
| 디스크 파티션 정보 보기 | `sudo fdisk -l /dev/sda` |
| 파일 시스템별 사용량 · 남은 공간 (읽기 쉬운 단위) | `df -h` (종류까지 `df -Th`) |
| 특정 디렉터리가 차지한 용량 (합계) | `du -sh 디렉터리` |
| 파일 시스템 점검 · 복구 | `sudo fsck /dev/sda1` (`-f` 강제, `-a` 자동 복구) |
| ext 파일 시스템 점검 | `sudo e2fsck /dev/sda1` |
| 배드 블록 검사 | `sudo badblocks -v /dev/sda1` |
| 시스템 즉시 종료 | `sudo shutdown now`, `sudo init 0`, `poweroff` |
| 재부팅 | `sudo shutdown -r now`, `sudo init 6`, `reboot` |

### 1.7 쉘 환경 → [8주차](week08-shell-vi-editor/8-2-shell-environment.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 현재 쉘 확인 / 사용 가능한 쉘 목록 | `echo $SHELL` / `cat /etc/shells` |
| 기본 쉘 바꾸기 | `chsh -s /bin/sh` |
| 명령이 내장 · alias · 외부 명령 중 무엇인지 | `type 명령` |
| 변수 값 보기 | `echo $변수`, `printenv 변수` |
| 모든 쉘 변수 / 환경 변수만 보기 | `set` / `env` (또는 `printenv`) |
| 변수 설정 / 환경 변수로 지정 / 해제 | `변수=값` / `export 변수=값` / `unset 변수` |
| 명령에 별명 붙이기 / 해제 | `alias ll='ls -alF'` / `unalias ll` |
| 이전 명령 목록 / 직전 명령 재실행 | `history` / `!!` |
| 히스토리 n번 명령 / 문자열로 시작하는 명령 재실행 | `!n` / `!문자열` |
| 프롬프트 바꾸기 | `PS1='[\u@\h \W]\$ '` |
| 출력을 파일에 저장 / 덧붙이기 | `명령 > 파일` / `명령 >> 파일` |
| 앞 명령의 출력을 다음 명령의 입력으로 | `명령1 \| 명령2` |
| 성공하면 다음 명령 / 실패하면 다음 명령 | `명령1 && 명령2` / `명령1 \|\| 명령2` |
| 표준 출력과 표준 오류를 한 파일에 저장 | `명령 > 파일 2>&1` |

### 1.8 vi 편집기 → [8주차](week08-shell-vi-editor/8-3-vi-editor.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 입력 모드로 (커서 앞 / 뒤 / 아래 새 줄) | `i` / `a` / `o` |
| 명령 모드로 돌아가기 | `Esc` |
| 저장하고 종료 / 저장하지 않고 종료 | `:wq` 또는 `ZZ` / `:q!` |
| 파일 처음 / 끝 / n번째 행으로 이동 | `gg` / `G` / `nG` 또는 `:n` |
| 글자 / 단어 / 행 삭제 | `x` / `dw` / `dd` (`3dd`는 3행) |
| 행 복사 / 아래에 붙이기 | `yy` / `p` (위에는 `P`) |
| 실행 취소 / 직전 명령 반복 | `u` / `.` |
| 아래 / 위 방향으로 검색, 다음 찾기 | `/문자열` / `?문자열`, `n` · `N` |
| 파일 전체에서 문자열 바꾸기 | `:%s/old/new/g` (확인하며 `gc`) |
| 행 번호 표시 / 숨기기 | `:set nu` / `:set nonu` |
| vi 안에서 쉘 명령 실행 | `:!명령` |
| 다른 파일 내용 끼워 넣기 / 다른 이름으로 저장 | `:r 파일` / `:w 파일` |

### 1.9 패키지, 아카이브, C 개발 → [12주차](week12-package-build-debug/README.md)

| 하고 싶은 일 | 명령 |
|---|---|
| 패키지 목록 갱신 / 설치 / 삭제 (Ubuntu) | `sudo apt update` / `sudo apt install 패키지` / `sudo apt remove 패키지` |
| `.deb` 파일 직접 설치 | `sudo dpkg -i 파일.deb` |
| 여러 파일을 하나로 묶기 | `tar cvf a.tar 파일들` |
| tar 내용 확인 / 풀기 | `tar tvf a.tar` / `tar xvf a.tar` |
| tar에 파일 추가 / 수정된 파일 갱신 | `tar rvf a.tar 파일` / `tar uvf a.tar 파일` |
| 묶으면서 gzip / bzip2 압축 | `tar cvzf a.tar.gz 디렉터리` / `tar cvjf a.tar.bz2 디렉터리` |
| 파일 압축 / 해제 (gzip) | `gzip 파일` / `gunzip 파일.gz` |
| 파일 압축 / 해제 (bzip2) | `bzip2 파일` / `bunzip2 파일.bz2` |
| 압축을 풀지 않고 내용 보기 | `zcat 파일.gz`, `bzcat 파일.bz2` |
| gcc 설치 확인 | `gcc -v` |
| 컴파일만 (목적 파일 생성) | `gcc -c a.c` |
| 실행 파일 이름을 정해 빌드 | `gcc -o prog a.c b.c` |
| 디버깅 정보를 넣어 컴파일 | `gcc -g -o prog a.c` |
| makefile로 빌드 / 산출물 정리 | `make` / `make clean` |
| 다른 이름의 makefile 사용 | `make -f mybuild.mak` |
| gdb로 디버깅 시작 | `gdb prog` |

| gdb에서 하고 싶은 일 | 명령 |
|---|---|
| 소스 보기 / 한 번에 보는 줄 수 바꾸기 | `l` (`l main`) / `set listsize n` |
| 중단점 설정 / 목록 / 삭제 | `b 10`, `b main` / `info b` / `clear 10`, `d` |
| 실행 | `r [인수]` |
| 한 줄 실행 (함수는 건너뜀 / 함수 안으로) | `n` / `s` |
| 다음 중단점까지 계속 | `c` |
| 반복문 빠져나오기 / 함수 끝까지 실행 | `u` / `finish` |
| 변수 값 / 자료형 / 지역 변수 전체 | `p 변수` / `whatis 변수` / `info locals` |
| 멈출 때마다 변수 값 표시 | `display 변수` |
| 프로그램 종료 / gdb 종료 | `k` / `quit` |

---

## 2. 헷갈리는 명령 비교

| 비교 | 차이 |
|---|---|
| `more` vs `less` | 둘 다 화면 단위로 보지만, `less`는 위로도 자유롭게 이동할 수 있다. |
| `head` vs `tail` | 앞부분 / 뒷부분 (기본 10행). `tail -f`는 추가되는 내용을 계속 출력한다. |
| 하드 링크 vs 심볼릭 링크 | 하드 링크(`ln`)는 원본과 **같은 inode**를 가리켜 원본을 지워도 내용이 남는다. 심볼릭 링크(`ln -s`)는 **원본 경로**를 가리켜 원본을 지우면 쓸 수 없다. |
| `rmdir` vs `rm -r` | `rmdir`는 **빈** 디렉터리만, `rm -r`은 내용까지 삭제한다. |
| `whereis` vs `which` | `whereis`는 정해진 디렉터리에서 실행 · 소스 · 매뉴얼 파일을, `which`는 **PATH**에서 실행 파일을 찾는다. |
| `kill` vs `kill -9` | 기본은 SIGTERM(15, 정상 종료 요청), `-9`는 SIGKILL(무시할 수 없는 강제 종료)이다. |
| `kill` vs `pkill` | `kill`은 **PID**로, `pkill`은 **이름**으로 종료한다. |
| `ps -ef` vs `ps aux` | 둘 다 모든 프로세스를 상세히 보여 준다. 유닉스 옵션(`-`)과 BSD 옵션(붙임표 없음)의 차이이다. |
| `useradd` vs `adduser` | `useradd`는 옵션으로 지정하고(`-m` 없으면 홈 디렉터리 없음), `adduser`는 대화형으로 홈 디렉터리와 암호까지 설정한다. |
| `userdel` vs `userdel -r` | `-r`이 있어야 홈 디렉터리까지 삭제된다. |
| `sudo` vs `su` | `sudo`는 다른 계정(root)의 **권한만 빌려** 명령 하나를 실행하고, `su`는 **사용자 계정을 전환**한다. |
| `df` vs `du` | `df`는 **파일 시스템 전체**의 사용량과 남은 공간, `du`는 **디렉터리** 단위 사용량이다. |
| `set` vs `env` | `set`은 **모든 쉘 변수**(지역 + 환경), `env`는 **환경 변수**만 출력한다. |
| 쉘 변수 vs 환경 변수 | `변수=값`은 현재 쉘에서만, `export`한 환경 변수는 자식 프로세스(서브 쉘)에도 전달된다. |
| `>` vs `>>` | 덮어쓰기 / 끝에 추가 |
| `&&` vs `\|\|` vs `;` | 앞 명령이 성공하면 / 실패하면 / 결과와 관계없이 다음 명령을 실행한다. |
| vi `p` vs `P` | 커서 행의 아래 / 위에 붙인다. |
| vi `/` vs `?` | 아래 / 위 방향으로 검색한다. |
| vi `:q` vs `:q!` vs `:wq` | 종료(변경 시 거부) / 저장하지 않고 강제 종료 / 저장 후 종료 |
| `tar` vs `gzip` | `tar`는 여러 파일을 **묶고**, `gzip`은 파일 하나를 **압축**한다. 디렉터리는 `tar`로 묶은 뒤 압축한다. |
| `dpkg` vs `apt` | `dpkg`는 패키지를 실제로 설치하는 **저수준** 도구, `apt`는 **의존성을 해결**하는 고수준 도구이다. |
| `gcc -c` vs `gcc -o` | `-c`는 컴파일만 하여 `.o`를 만들고, `-o`는 출력 파일 이름을 정한다. |
| gdb `n` vs `s` | `n`은 함수 호출을 한 줄로 실행하고, `s`는 함수 안으로 들어간다. |
| `while` vs `until` | `while`은 조건이 **참인 동안**, `until`은 조건이 **거짓인 동안** 반복한다. |

---

## 3. Shell 프로그래밍 요약

→ 자세한 내용: [10-1 기초](week10-shell-scripting/10-1-shell-script-basics.md) · [10-2 흐름 제어](week10-shell-scripting/10-2-flow-control.md) · [10-3 디버깅과 함수](week10-shell-scripting/10-3-debugging-functions.md)

### 3.1 작성과 실행

```bash
vi hello.sh            # 1. 작성 (첫 줄: #!/bin/bash)
chmod 755 hello.sh     # 2. 실행 권한 부여
./hello.sh             # 3. 실행 (또는 bash hello.sh)
bash -x hello.sh       # 디버깅: 실행되는 명령을 + 표시와 함께 출력
```

### 3.2 문법 한눈에 보기

| 항목 | 문법 | 주의 |
|---|---|---|
| 변수 대입 | `name=value` | `=` 양쪽에 **공백 없음** |
| 변수 사용 | `$name`, `"$name"` | 작은따옴표 안에서는 치환되지 않는다. |
| 입력 | `read 변수` | `echo -n`으로 줄바꿈 없이 안내문 출력 |
| 명령 치환 | `` `명령` ``, `$(명령)` | 명령의 실행 결과로 바뀐다. |
| 정수 연산 | ``sum=`expr $a + $b` `` | 연산자 양쪽 **공백 필수**, 곱셈은 `\*`, 괄호는 `\( \)` |
| 실수 연산 | `echo "scale=2; 10/3" \| bc` | 수학 함수는 `bc -l` |
| 위치 매개변수 | `$0` `$1` `$2` ... `$#` `$*` `$?` | `$0` 스크립트 이름, `$#` 인자 개수, `$?` 직전 종료 상태 |
| 조건식 | `[ $a -gt $b ]` | 대괄호 안쪽 **공백 필수**, 정수 비교는 `-gt -ge -eq -lt -le -ne` |
| 문자열 검사 | `[ -z "$s" ]`, `[ -n "$s" ]`, `[ "$a" = "$b" ]` | 비었음 / 비지 않음 / 같음 |
| 파일 검사 | `[ -f 파일 ]`, `[ -d 디렉터리 ]` | 일반 파일 / 디렉터리가 있으면 참 |
| `if` | `if [ 조건 ]; then ...; elif [ 조건 ]; then ...; else ...; fi` | 한 줄로 쓰면 `then` 앞에 `;` |
| `for` | `for i in 1 2 3; do ...; done` | `{1..5}`, `{1..10..2}`, `$(cat f)`, `((i=0; i<5; i++))` |
| `while` | `while [ 조건 ]; do ...; done` | 조건이 참인 동안 |
| `until` | `until [ 조건 ]; do ...; done` | 조건이 거짓인 동안 |
| `case` | `case $v in a) ...;; b) ...;; *) ...;; esac` | 각 패턴 끝에 `;;`, `*)`는 기본값 |
| `select` | `select v in 목록; do ...; done` | 번호 메뉴, `break`로 종료 |
| 함수 | `이름() { ...; }` 또는 `function 이름 { ...; }` | 호출은 `이름 인자1 인자2`, 안에서 `$1` `$2` |
| 반환 값 | `return n` → `$?` | 0\~255만 가능 |
| 부분 디버깅 | `set -x` ... `set +x` | 구간만 추적 |

### 3.3 대표 예제

```bash
#!/bin/bash
# 1부터 n까지의 합 (while + expr)
echo -n "n: "; read n
i=1; sum=0
while [ $i -le $n ]
do
    sum=`expr $sum + $i`
    i=`expr $i + 1`
done
echo "sum = $sum"
```

```bash
#!/bin/bash
# 인자로 받은 두 수 비교 (if / elif)
if [ $# -ne 2 ]; then echo "usage: $0 A B"; exit 1; fi
if [ $1 -gt $2 ]; then echo "$1 > $2"
elif [ $1 -lt $2 ]; then echo "$1 < $2"
else echo "$1 = $2"; fi
```

```bash
#!/bin/bash
# 메뉴 (select + case)
select cmd in ls ps df quit
do
    case $cmd in
        ls) ls -lF;;
        ps) ps -ef | tail -3;;
        df) df -h | head -5;;
        quit) break;;
        *) echo "invalid..";;
    esac
done
```

```bash
#!/bin/bash
# 함수와 반환 값
add() {
    return `expr $1 + $2`
}
add 3 5
echo "result: $?"          # 8
```

- ⚠ **자주 하는 실수**
  - `a = 10` (공백) → `a`라는 명령으로 해석되어 오류가 난다. `a=10`으로 쓴다.
  - `[$a -gt $b]` (대괄호 안 공백 없음) → 오류. `[ $a -gt $b ]`로 쓴다.
  - `[ $a > $b ]` → `>`가 리디렉션으로 해석된다. `-gt`를 쓴다.
  - `expr $a+$b` → 연산자 양쪽에 공백이 없으면 문자열 `3+5`가 그대로 출력된다.
  - `expr $a * $b` → `*`가 파일 이름으로 확장된다. `\*`로 쓴다.

---

## 4. 핵심 개념 점검

| 주차 | 점검할 개념 |
|---|---|
| [1주차](week01-oss-introduction/README.md) | 오픈 소스의 정의와 OSI 10가지 조건, GNU · FSF · 카피레프트, GPL · LGPL · MPL · BSD · Apache 라이선스의 차이(소스 공개 의무 범위), TCO |
| [2주차](week02-linux-setup/README.md) | 호스트와 게스트, 가상화(VT-x · AMD-V), 가상 머신 설정, 게스트 확장, 공유 폴더 |
| [3주차](week03-linux-introduction/README.md) | 리누스 토발즈와 리눅스의 시작, 배포판 계열(Debian · RedHat · Slackware), 리눅스의 특징과 단점, 커널 · 쉘 · 응용 프로그램 구조, 명령의 구조(명령 · 옵션 · 인자) |
| [4주차](week04-file-process-commands/README.md) | 파일 종류(일반 · 디렉터리 · 장치 · 링크), 주요 디렉터리, 절대 · 상대 경로, inode, 접근 권한(기호 · 숫자 모드), umask, 프로세스와 PID · PPID, 시그널, 포그라운드 · 백그라운드 |
| [6주차](week06-user-filesystem-commands/README.md) | `/etc/passwd`(7필드) · `/etc/shadow`(9필드) · `/etc/group` · `/etc/gshadow`, UID와 EUID, ext2\~4 · XFS, 가상 파일 시스템, 마운트와 `/etc/fstab`, 부팅 단계(BIOS → 부트 로더(GRUB) → 커널 → systemd), 런 레벨, 데몬 |
| [8주차](week08-shell-vi-editor/README.md) | 쉘의 기능과 종류, 로그인 쉘과 서브 쉘, 내장 명령과 명령 우선순위, 메타 문자, 환경 변수, 환경 설정 파일, vi의 세 가지 모드 |
| [10주차](week10-shell-scripting/README.md) | 쉘 스크립트와 쉘 프로그램, `#!`, 변수와 특수 변수, 흐름 제어, 디버깅, 함수 |
| [12주차](week12-package-build-debug/README.md) | 패키지와 의존성, 저수준 · 고수준 도구, 아카이브와 압축, 컴파일과 링크, 다중 모듈과 헤더 중복 방지, make와 의존 관계, gdb와 중단점 |
| [14주차](week14-git-basics/README.md) | 버전 관리, Local · Centralized · Distributed VCS, SVN vs Git, 스냅샷, SHA-1, 세 가지 상태와 영역, 파일 라이프사이클, Git 용어 |
