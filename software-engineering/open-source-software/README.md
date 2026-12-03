# 오픈소스소프트웨어 (GA1012)

[🏠 소프트웨어 공학](../README.md)

2026학년도 2학기 오픈소스소프트웨어 정리본이다. 오픈 소스 소프트웨어의 개념과 라이선스, 리눅스 실습 환경 구축, 리눅스 명령(파일 · 프로세스 · 사용자 · 파일 시스템), 쉘과 vi 편집기, 쉘 프로그래밍, 패키지 관리와 C 개발 환경(gcc, make, gdb), Git을 이용한 버전 관리를 강의 자료에 따라 정리했다.

## 시험 안내

- 시험은 **개념**, **명령**, **상황에 맞는 명령 고르기**(이런 일을 할 때 어떤 명령을 쓰면 좋은가), **Shell 프로그래밍**으로 출제된다.
- Git은 실습을 하지 않았으므로 **Git 명령은 출제되지 않는다**. 버전 관리와 Git의 개념은 정리해 둔다.
- 시험 유형별로 다시 모은 문서: [📝 시험 대비 정리](exam-review.md)

## 표시

| 표시 | 의미 |
|---|---|
| ★ | 꼭 기억할 내용 |
| ⚠ **주의** | 헷갈리기 쉬운 부분, 강의 자료의 오류를 바로잡은 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |

## 주차별 정리

| 주차 | 주제 | 노트 |
|---|---|---|
| 1 | [오픈 소스 소프트웨어 개요](week01-oss-introduction/README.md) | 오픈 소스의 배경과 정의, OSI 10가지 조건, 라이선스(GPL, LGPL, MPL, BSD, Apache), TCO, 솔루션 맵, 기업과 커뮤니티 |
| 2 | [LINUX 실습 환경 구축](week02-linux-setup/README.md) | VirtualBox, CPU 가상화, 가상 머신 생성과 설정, Ubuntu 설치, 게스트 확장, 공유 폴더 |
| 3 | [LINUX 개요](week03-linux-introduction/README.md) | 리눅스의 역사와 배포판, 특징과 구조, Ubuntu와 GNOME, 터미널, 명령의 구조 |
| 4 | [LINUX 명령 (1) — 파일 · 프로세스](week04-file-process-commands/README.md) | 파일 종류와 디렉터리 구조, inode, 파일 명령, 접근 권한(`chmod`, `umask`), 프로세스와 시그널, 작업 제어 |
| 6 | [LINUX 명령 (2) — 사용자 · 파일 시스템 · 부팅](week06-user-filesystem-commands/README.md) | 계정 파일, 사용자 · 그룹 명령, `sudo` · `su`, 파일 시스템과 마운트, 디스크 명령, 부팅과 종료, 데몬 |
| 8 | [LINUX 개발 환경 (1) — Shell · vi 편집기](week08-shell-vi-editor/README.md) | 쉘의 종류와 기능, 메타 문자, 환경 변수, alias · history · 프롬프트, 환경 설정 파일, vi 편집기 |
| 10 | [LINUX 개발 환경 (2) — Shell 프로그래밍](week10-shell-scripting/README.md) | 쉘 스크립트, 변수와 입력, `expr` · `bc`, `if` · `for` · `while` · `until` · `case` · `select`, 디버깅, 함수 |
| 12 | [LINUX 개발 환경 (3) — 패키지 · C 프로그래밍 · 디버깅](week12-package-build-debug/README.md) | 패키지 관리(`dpkg` · `apt`), `tar` · `gzip` · `bzip2`, gcc, 다중 모듈, make, gdb |
| 14 | [Git 개요 (1) — 버전 관리와 Git 기초](week14-git-basics/README.md) | 버전 관리와 VCS 형태, SVN vs Git, 스냅샷, SHA-1, 세 가지 상태와 영역, 파일 라이프사이클, 용어 |
| 15 | [Git 개요 (2) — Git 활용](week15-git-workflow/README.md) | 설정, `init` · `clone`, `status` · `add` · `commit`, `.gitignore`, `diff`, `rm` · `mv`, `log` (시험 출제 안 됨) |

- 15주차는 14주차 강의 자료(Git 개요)의 'Git 활용' 부분을 나누어 정리한 것이다.

## 과제

| 과제 | 주제 | 정리 위치 |
|---|---|---|
| #1 | LINUX 설치 확인 | [2주차](week02-linux-setup/2-1-virtualbox-ubuntu-setup.md) |
| #2 | Ubuntu 명령 사용 | [3주차](week03-linux-introduction/3-2-ubuntu-and-commands.md) |
| #3 | LINUX 명령 설명 (파일 · 프로세스) | [4주차](week04-file-process-commands/README.md) |
| #4 | LINUX 명령 설명 (사용자 · 파일 시스템) | [6주차](week06-user-filesystem-commands/README.md) |
| #5 | LINUX Shell 실습 | [8주차](week08-shell-vi-editor/README.md) |
| #6 | LINUX Shell 프로그래밍 | [10주차](week10-shell-scripting/README.md) |
| #7 | LINUX C/C++ 프로그래밍 실습 | [12주차](week12-package-build-debug/README.md) |

## 📁 구조

```
open-source-software/
├── README.md                     과목 가이드 (이 문서)
├── exam-review.md                시험 대비 정리 (상황별 명령, 명령 비교, 쉘 프로그래밍)
├── week01-oss-introduction/
│   ├── README.md                 주차 가이드 (노트 목록, 핵심 정리, 과제)
│   └── 1-1-....md                노트 (절 단위)
└── ...
```

- 그림은 Mermaid 다이어그램으로 그렸다. Mermaid는 GitHub에서 바로 렌더링된다.
