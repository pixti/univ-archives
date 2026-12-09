# Week 14: Git 개요 — 버전 관리와 Git

[🏠 오픈소스소프트웨어](../README.md) · **14주차 학습 가이드** · 📑 [14-1](14-1-version-control.md) · [14-2](14-2-git-basics.md) · [14-3](14-3-git-setup-repository.md) · [14-4](14-4-recording-changes.md) · [14-5](14-5-commit-history.md)

[◀ 12-3. 소스 코드 디버깅 (gdb)](../week12-package-build-debug/12-3-gdb.md) · 다음: [14-1. 소스 코드 버전 관리 ▶](14-1-version-control.md)

오픈소스소프트웨어 14주차 정리이다. 앞부분(14-1, 14-2)은 소스 코드 버전 관리의 개념과 VCS의 형태(Local, Centralized, Distributed), SVN과 Git의 비교, Git의 데이터 관리 방식(스냅샷), 데이터 무결성, 세 가지 상태와 영역, 파일 라이프사이클, Git 용어를 다룬다. 뒷부분(14-3\~14-5)은 같은 강의 자료의 'Git 활용'으로, 설치와 설정, 저장소 만들기, 파일 상태 확인과 Stage, `.gitignore`, `diff`, `commit`, `rm` · `mv`, `log`를 다룬다.

> 💡 Git은 실습을 하지 않았으므로 **Git 명령은 시험에 출제되지 않는다**. 14-1, 14-2의 개념(VCS 형태, 스냅샷, 세 가지 상태와 영역, 라이프사이클)만 서술형으로 대비하고, 14-3\~14-5는 그 개념이 실제 명령에서 어떻게 나타나는지 보는 용도로 읽는다.

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용 |
| ⚠ **주의** | 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 14-1 | [소스 코드 버전 관리](14-1-version-control.md) | 버전 관리와 VCS, Local · Centralized · Distributed VCS, SVN vs Git |
| 14-2 | [Git 기초](14-2-git-basics.md) | Git의 탄생과 개발 목표, GitHub, 스냅샷, 로컬 실행, SHA-1 체크섬, 세 가지 상태와 영역, 파일 라이프사이클, 용어 |
| 14-3 | [Git 설치 · 설정과 저장소 만들기](14-3-git-setup-repository.md) | CLI · GUI, 설정 파일 3단계(`--system` · `--global` · 저장소), `config`, `help`, `init`, `.git` 구성, `add` · `commit`, `clone` |
| 14-4 | [수정하고 저장소에 저장하기](14-4-recording-changes.md) | `status`, Untracked → Staged, Modified → Staged, `status -s`, `.gitignore`, `diff` · `--staged`, `commit` · `-m` · `-a`, `rm` · `--cached`, `mv` |
| 14-5 | [커밋 히스토리 조회하기](14-5-commit-history.md) | `log`, `-p` · `--stat` · `--pretty` · `format` · `--graph`, 조회 범위 제한 옵션 |

## 핵심 정리

- **버전 관리**
  - 버전 관리는 같은 정보의 여러 버전을 관리하며, 변경 사항과 작성자를 시간순으로 추적한다.
  - 대표적인 버전 관리 시스템은 Git, SVN, Mercurial, Bazaar이며, 가장 많이 쓰이는 것은 Git이다.
- **VCS의 형태**
  - Local VCS는 로컬에서만 관리하므로 협업이 불가능하다.
  - Centralized VCS(SVN)는 중앙 서버에 저장소를 두므로 서버에 문제가 생기면 협업이 불가능하다.
  - Distributed VCS(Git)는 클라이언트와 서버 모두 저장소를 가지고 동기화하므로 오프라인에서도 작업할 수 있다.
- **Git**
  - 2005년 BitKeeper 유료화를 계기로 리누스 토발즈가 리눅스 커널 관리를 위해 만들었다.
  - Git은 로컬 버전 관리 도구이고, GitHub은 Git 저장소를 제공하는 클라우드 서비스이다.
- **데이터 관리**
  - 기존 VCS는 파일별 차이(델타)를 저장하고, Git은 커밋 시점의 스냅샷을 저장하며 바뀌지 않은 파일은 링크만 저장한다.
  - 데이터는 SHA-1 해시(40자 16진수 체크섬)로 저장하여 무결성을 보장한다.
- **세 가지 상태와 영역**
  - 파일은 Modified → Staged → Committed 순서로 상태가 바뀐다.
  - 각각 Working Directory, Staging Area(Index), .git directory(Repository)에 대응한다.
- **파일 라이프사이클**
  - 파일은 Untracked와 Tracked로 나뉘고, Tracked 파일은 Unmodified, Modified, Staged 중 하나의 상태에 있다.
  - pull은 fetch와 merge를 합친 것이다.
- **명령과 상태의 대응** (참고용, 출제 안 됨)
  - Git 설정은 시스템(`/etc/gitconfig`), 사용자(`~/.gitconfig`), 저장소(`.git/config`)의 세 단계로 적용된다.
  - `git add`는 Untracked 파일을 추적하거나 Modified 파일을 Staged로 만들고, `git commit`은 Staged 내용을 저장소에 기록한다.
  - Stage한 뒤 다시 수정한 파일은 Staged이면서 Modified인 상태가 된다.
  - `git diff`는 워킹 디렉터리와 Staging Area를, `git diff --staged`는 Staging Area와 마지막 커밋을 비교한다.
  - `git rm --cached`는 실제 파일은 남기고 관리 대상에서만 제외한다.

---

[🏠 오픈소스소프트웨어](../README.md) · **14주차 학습 가이드** · 📑 [14-1](14-1-version-control.md) · [14-2](14-2-git-basics.md) · [14-3](14-3-git-setup-repository.md) · [14-4](14-4-recording-changes.md) · [14-5](14-5-commit-history.md)

[◀ 12-3. 소스 코드 디버깅 (gdb)](../week12-package-build-debug/12-3-gdb.md) · 다음: [14-1. 소스 코드 버전 관리 ▶](14-1-version-control.md)
