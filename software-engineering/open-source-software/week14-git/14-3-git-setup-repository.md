# 14-3. Git 설치 · 설정과 저장소 만들기

[🏠 14주차 학습 가이드](README.md) · [◀ 14-2. Git 기초](14-2-git-basics.md) · 다음: [14-4. 수정하고 저장소에 저장하기 ▶](14-4-recording-changes.md)

> 💡 Git 명령은 시험에 출제되지 않는다. 개념 학습용으로 정리한다.

---

## 1. Git 설치

| 방식 | 설명 |
|---|---|
| **CLI** | Git의 모든 기능을 지원한다(Terminal, cmd, PowerShell 등에서 사용). |
| **GUI** | 편리성을 고려하여 CLI의 일부 기능만 제공한다(gitk, Sourcetree 등). |

| 운영체제 | 설치 방법 |
|---|---|
| Linux (Ubuntu) | `sudo apt install git` |
| Mac (OSX) | http://git-scm.com/download/mac |
| Windows | Git for Windows: http://git-scm.com/download/win<br>GitHub for Windows: http://windows.github.com |

---

## 2. Git 최초 설정

### 2.1 설정 파일의 위치와 적용 범위

| 설정 파일 | 적용 범위 | 옵션 |
|---|---|---|
| `/etc/gitconfig` | 시스템의 **모든 사용자와 모든 저장소** | `git config --system` |
| `~/.gitconfig`, `~/.config/git/config` | **특정 사용자** | `git config --global` |
| `.git/config` | **특정 저장소** | (옵션 없음 또는 `--local`) |

- 💡 **참고**: 같은 항목이 여러 곳에 설정되어 있으면 범위가 좁은 설정이 우선한다(저장소 > 사용자 > 시스템).

```mermaid
flowchart LR
    S["--system<br/>/etc/gitconfig<br/>모든 사용자"] -->|덮어씀| G["--global<br/>~/.gitconfig<br/>특정 사용자"]
    G -->|덮어씀| L["--local<br/>.git/config<br/>특정 저장소"]
    L --> E(["최종 적용 값"])
```

### 2.2 사용자 정보와 편집기 설정

```text
oss@Ubuntu:~$ git config --global user.name "<영문이름>"
oss@Ubuntu:~$ git config --global user.email "<개인 이메일>"
oss@Ubuntu:~$ git config --global core.editor vi
```

- 사용자 이름과 이메일은 커밋할 때마다 저자 정보로 기록된다.
- `core.editor`는 커밋 메시지 등을 입력할 때 사용할 편집기이다.

### 2.3 설정 상태 확인과 도움말

| 하는 일 | 명령 |
|---|---|
| 모든 설정 확인 | `git config --list` |
| 특정 항목 확인 | `git config user.name`, `git config user.email`, `git config core.editor` |
| 도움말 보기 | `git help <명령>`, `git <명령> --help`, `man git-<명령>` |
| 예: config 도움말 | `git help config` |

---

## 3. Git 저장소 만들기

Git 저장소를 만드는 방법은 두 가지이다.

| 방법 | 명령 | 용도 |
|---|---|---|
| 기존 디렉터리를 Git 저장소로 만들기 | `git init` | 프로젝트용 디렉터리를 Git으로 관리하고 싶을 때 |
| 기존 저장소를 복제하기 | `git clone <URL>` | 다른 프로젝트의 소스 코드와 히스토리를 모두 받아올 때 |

### 3.1 기존 디렉터리를 Git 저장소로 만들기: `init`

```text
oss@Ubuntu:~$ cd gcc_test
oss@Ubuntu:~/gcc_test$ git init
oss@Ubuntu:~/gcc_test$ ls -aF
./  ../  .git/  hello/  long/  long2/  long3/  main/  reverse/  test/
oss@Ubuntu:~/gcc_test$ ls -F .git
HEAD  branches/  config  description  hooks/  info/  objects/  refs/
```

- `git init`을 실행하면 현재 디렉터리에 **`.git` 디렉터리**가 만들어진다. 이것이 저장소이다.

### 3.2 [참고] `.git` 디렉터리 구성

| 항목 | 내용 |
|---|---|
| `HEAD` | 체크아웃된 브랜치(스냅샷의 시작 포인트 역할) |
| `branches/` | 브랜치에 대한 정보 저장 |
| `config` | 해당 저장소에만 적용되는 Git 환경 설정 파일 |
| `description` | GitWeb 프로그램에서만 사용 |
| `index` | Staging Area 정보 저장 (초기에는 존재하지 않음) |
| `hooks/` | 클라이언트 훅이나 서버 훅 내용을 저장 (초기에는 `.sample` 파일이 있음) |
| `objects/` | Git의 객체(object)가 저장되는 데이터베이스 디렉터리 |
| `refs/` | commit 객체의 포인터 저장 |
| `logs/` | commit 명령을 통해 생성되며, `git log` 명령으로 조회 |

### 3.3 저장소에 파일 추가 및 커밋: `add`, `commit`

```text
oss@Ubuntu:~/gcc_test$ git add *.c
oss@Ubuntu:~/gcc_test$ git commit -m 'initial project version'
[master (최상위-커밋) 4767b4c] initial project version
 13 files changed, 207 insertions(+)
 create mode 100644 hello/hello.c
 create mode 100755 long/long.c
 create mode 100755 long2/copy.c
 create mode 100755 long2/main.c
 ...
 create mode 100644 main/second.c
 create mode 100755 reverse/reverse.c
 create mode 100755 test/test1.c
 create mode 100755 test/test2.c
 create mode 100755 test/test3.c
```

- `git add`로 파일을 Staging Area에 올리고, `git commit -m '메시지'`로 저장소에 기록한다.
- 출력의 `4767b4c`는 커밋의 SHA-1 체크섬 앞부분이다.

### 3.4 기존 저장소를 복제하기: `clone`

```text
oss@Ubuntu:~$ git clone https://github.com/libgit2/libgit2
또는
oss@Ubuntu:~$ git clone https://github.com/libgit2/libgit2  mylibgit     ← 디렉터리 이름 지정
oss@Ubuntu:~$ ls libgit2
AUTHORS         SECURITY.md   deps      git.git-authors  src
CMakeLists.txt  api.docurium  docs      include          tests
COPYING         ci            examples  package.json
README.md       cmake         fuzzers   script
oss@Ubuntu:~$ ls -F libgit2/.git
HEAD       config       hooks/  info/  objects/     refs/
branches/  description  index   logs/  packed-refs
```

- 이 명령은 `libgit2`라는 디렉터리를 만들고 그 안에 `.git` 디렉터리를 만든다.
- 저장소의 데이터를 모두 가져와서 자동으로 **가장 최신 버전을 checkout**해 놓는다. 따라서 디렉터리로 이동하면 바로 파일을 보고 작업을 시작할 수 있다.
- 디렉터리 이름을 지정하면(`mylibgit`) 그 이름으로 만든다.

---

[🏠 14주차 학습 가이드](README.md) · [◀ 14-2. Git 기초](14-2-git-basics.md) · 다음: [14-4. 수정하고 저장소에 저장하기 ▶](14-4-recording-changes.md)
