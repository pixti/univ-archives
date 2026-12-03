# Week 15: Git 개요 (2) — Git 활용

[🏠 오픈소스소프트웨어](../README.md)

오픈소스소프트웨어 15주차 정리이다. 14주차 강의 자료(Git 개요)의 'Git 활용' 부분으로, Git 설치와 최초 설정, 저장소 만들기(`init`, `clone`), 파일 상태 확인과 Stage(`status`, `add`), 제외 패턴(`.gitignore`), 변경 비교(`diff`), 커밋(`commit`), 삭제와 이름 변경(`rm`, `mv`), 히스토리 조회(`log`)를 다룬다. 개념은 [14주차 Git 기초](../week14-git-basics/README.md)를 먼저 본다.

> ⚠ Git은 실습을 하지 않았으므로 **이 주차의 Git 명령은 시험에 출제되지 않는다**. 14주차의 세 가지 상태 · 영역과 파일 라이프사이클이 실제 명령에서 어떻게 나타나는지 이해하는 용도로 정리한다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 15-1 | [Git 설치 · 설정과 저장소 만들기](15-1-git-setup-repository.md) | CLI · GUI, 설정 파일 3단계(`--system` · `--global` · 저장소), `config`, `help`, `init`, `.git` 구성, `add` · `commit`, `clone` |
| 15-2 | [수정하고 저장소에 저장하기](15-2-recording-changes.md) | `status`, Untracked → Staged, Modified → Staged, `status -s`, `.gitignore`, `diff` · `--staged`, `commit` · `-m` · `-a`, `rm` · `--cached`, `mv` |
| 15-3 | [커밋 히스토리 조회하기](15-3-commit-history.md) | `log`, `-p` · `--stat` · `--pretty` · `format` · `--graph`, 조회 범위 제한 옵션 |

## 핵심 정리

- **설정**
  - Git 설정은 시스템(`/etc/gitconfig`), 사용자(`~/.gitconfig`), 저장소(`.git/config`)의 세 단계로 적용된다.
  - 처음에 `user.name`, `user.email`을 설정하며, 이 정보가 커밋의 저자로 기록된다.
- **저장소 만들기**
  - `git init`은 기존 디렉터리에 `.git` 디렉터리를 만들어 저장소로 만든다.
  - `git clone`은 원격 저장소의 파일과 히스토리 전체를 복제하고 최신 버전을 checkout한다.
- **상태와 명령의 대응**
  - `git add`는 Untracked 파일을 추적하거나 Modified 파일을 Staged로 만들고, `git commit`은 Staged 내용을 저장소에 기록한다.
  - Stage한 뒤 다시 수정한 파일은 Staged이면서 Modified인 상태가 된다.
- **변경 확인**
  - `git status`는 파일의 상태를, `git status -s`는 `M` · `A` · `??`로 짧게 보여 준다.
  - `git diff`는 워킹 디렉터리와 Staging Area를, `git diff --staged`는 Staging Area와 마지막 커밋을 비교한다.
- **삭제와 이름 변경**
  - `git rm`은 실제 파일까지 지우고, `git rm --cached`는 관리 대상에서만 제외한다.
  - `git mv`는 `mv`, `git rm --cached`, `git add`를 한 번에 수행한다.
- **히스토리 조회**
  - `git log`는 커밋을 최신순으로 보여 주며, `-p`, `--stat`, `--pretty`, `--graph`로 형식을 바꾼다.
  - `--since`, `--until`, `--author`, `--grep` 등으로 조회 범위를 제한한다.
