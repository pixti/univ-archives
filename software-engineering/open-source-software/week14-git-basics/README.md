# Week 14: Git 개요 (1) — 소스 코드 버전 관리와 Git 기초

[🏠 오픈소스소프트웨어](../README.md)

오픈소스소프트웨어 14주차 정리이다. 소스 코드 버전 관리의 개념과 VCS의 형태(Local, Centralized, Distributed), SVN과 Git의 비교, Git의 데이터 관리 방식(스냅샷), 데이터 무결성, 세 가지 상태와 영역, 파일 라이프사이클, Git 용어를 다룬다. 같은 강의 자료의 Git 명령 실습(Git 활용)은 [15주차](../week15-git-workflow/README.md)에 정리한다.

> 💡 Git은 실습을 하지 않았으므로 **Git 명령은 시험에 출제되지 않는다**. 개념 학습용으로 정리한다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 14-1 | [소스 코드 버전 관리](14-1-version-control.md) | 버전 관리와 VCS, Local · Centralized · Distributed VCS, SVN vs Git |
| 14-2 | [Git 기초](14-2-git-basics.md) | Git의 탄생과 개발 목표, GitHub, 스냅샷, 로컬 실행, SHA-1 체크섬, 세 가지 상태와 영역, 파일 라이프사이클, 용어 |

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
