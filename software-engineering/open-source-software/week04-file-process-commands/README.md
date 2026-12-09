# Week 04: LINUX 명령 (1) — 파일 · 프로세스

[🏠 오픈소스소프트웨어](../README.md) · **4주차 학습 가이드** · 📑 [4-1](4-1-linux-files.md) · [4-2](4-2-file-commands.md) · [4-3](4-3-file-attribute-commands.md) · [4-4](4-4-process-commands.md)

[◀ 3-2. Ubuntu LINUX와 명령 사용](../week03-linux-introduction/3-2-ubuntu-and-commands.md) · 다음: [4-1. LINUX 파일 개요 ▶](4-1-linux-files.md)

오픈소스소프트웨어 4주차 정리이다. 리눅스 파일의 종류와 디렉터리 구조, 파일 관련 명령, 접근 권한, 프로세스 관리 명령을 다룬다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 4-1 | [LINUX 파일 개요](4-1-linux-files.md) | 파일 종류, 디렉터리 계층 구조와 주요 디렉터리, 절대 · 상대 경로, 이름 규칙, inode |
| 4-2 | [파일 관련 명령](4-2-file-commands.md) | `pwd` `cd` `ls` `mkdir` `rmdir` `cat` `more` `less` `head` `tail` `cp` `mv` `rm` `ln` `touch` `grep` `find` `whereis` `which` |
| 4-3 | [파일 속성 명령](4-3-file-attribute-commands.md) | `file` `groups`, 접근 권한(기호 · 숫자 모드), `chmod`, `umask` |
| 4-4 | [프로세스 관리 명령](4-4-process-commands.md) | 프로세스 개념, `ps` `pgrep`, 시그널, `kill` `pkill` `top`, 포그라운드 · 백그라운드, `jobs` `bg` `fg` `nohup` |

## 핵심 정리

- **경로**
  - 절대 경로는 `/`부터 시작하고, 상대 경로는 현재 디렉터리를 기준으로 한다.
  - `.`은 현재, `..`은 상위, `~`는 홈 디렉터리이다.
- **inode**
  - 파일 = 파일명 + inode + 데이터 블록이다.
  - 하드 링크는 원본과 inode가 같고, 심볼릭 링크는 inode가 다르며 원본 경로를 내용으로 가진다.
- **디렉터리 명령의 차이**
  - `rmdir`은 빈 디렉터리만 지운다. 내용이 있으면 `rm -r`을 쓴다.
  - `cp`로 디렉터리를 복사하려면 `-r`이 필요하지만, `mv`는 옵션 없이 디렉터리를 옮기거나 이름을 바꾼다.
- **접근 권한**
  - 소유자 · 그룹 · 기타 사용자 순서로 rwx를 표시한다.
  - 숫자 모드는 r = 4, w = 2, x = 1을 더한 값이다(`rwxr-xr-x` = 755).
  - `umask`는 새 파일에 부여하지 않을 권한이다. `umask 077`이면 새 파일은 600이 된다.
- **시그널**
  - `kill`의 기본 시그널은 SIGTERM(15)이다.
  - SIGKILL(9)은 무시할 수 없어서 강제 종료에 쓴다.
  - `Ctrl+C`는 SIGINT(2)를 보낸다.
- **작업 제어**
  - `명령 &`는 백그라운드로 실행한다.
  - `Ctrl+Z`는 정지시키고, `bg`는 백그라운드에서, `fg`는 포그라운드에서 다시 실행한다.
  - `nohup`은 로그아웃 후에도 작업을 계속 실행한다.

## 과제 #3: LINUX 명령 설명

다음 명령들을 설명하고 실행 결과를 포함한 과제 보고서(`사용자 이름_학번_03.odt`)를 제출한다. 보고서의 첫 장은 표지(제목, 주제, 작성자, 작성 일자)이며, 두 번째 장부터 환경, 내용, 결과, 후기 등을 자유롭게 작성한다. 문서는 반드시 LibreOffice Writer로 작성한다.

| 명령 | 의미 |
|---|---|
| `ls -l \| grep ^d \| wc -l` | 상세 목록에서 `d`로 시작하는 행(디렉터리)만 골라 개수를 센다. → 현재 위치의 **디렉터리 개수** |
| `ls -l \| grep ^- \| wc -l` | `-`로 시작하는 행(일반 파일)의 개수를 센다. → 현재 위치의 **일반 파일 개수** |
| `ls -l /bin/* \| grep "rwxr-xr-x" \| wc -l` | `/bin`의 파일 중 접근 권한이 `rwxr-xr-x`(755)인 것의 개수를 센다. → 모두에게 실행 권한이 있는 **명령어 개수** 확인 |
| `cat /etc/services > ~/message` | `/etc/services`의 내용을 출력 리디렉션으로 **홈 디렉터리의 `message` 파일에 저장**한다(파일이 있으면 덮어씀). |
| `grep -l dev ~/*.txt \| head -3` | 홈 디렉터리의 `.txt` 파일 중 `dev`가 들어 있는 **파일 이름**을 찾아 **앞의 3개만** 출력한다. |
| `find . -type f \| wc -l` | 현재 디렉터리와 그 하위에 있는 **일반 파일의 전체 개수**를 센다. |
| `find . -type f -size +5M -exec ls -l {} \;` | 현재 디렉터리 아래에서 크기가 **5 MB보다 큰 일반 파일**을 찾아 `ls -l` 형태로 출력한다. |
| `chmod 755 ~/dir1/text1` | 홈의 `dir1/text1` 파일 권한을 소유자는 모든 권한(rwx), 그룹과 기타 사용자는 읽기 · 실행(r-x)으로 바꾼다. |
| `ps aux \| grep tty \| grep -v 'grep'` | 모든 프로세스 중 `tty`가 들어 있는 행을 출력하되, 검색에 쓰인 `grep` 자신의 행은 **`-v`로 제외**한다. |

- `wc -l`은 입력의 **행 수**를 센다. `grep ^d`의 `^`는 "행의 시작"을 뜻하는 정규 표현식이다.

---

[🏠 오픈소스소프트웨어](../README.md) · **4주차 학습 가이드** · 📑 [4-1](4-1-linux-files.md) · [4-2](4-2-file-commands.md) · [4-3](4-3-file-attribute-commands.md) · [4-4](4-4-process-commands.md)

[◀ 3-2. Ubuntu LINUX와 명령 사용](../week03-linux-introduction/3-2-ubuntu-and-commands.md) · 다음: [4-1. LINUX 파일 개요 ▶](4-1-linux-files.md)
