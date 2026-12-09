# Week 03: LINUX 개요

[🏠 오픈소스소프트웨어](../README.md) · **3주차 학습 가이드** · 📑 [3-1](3-1-linux-basics.md) · [3-2](3-2-ubuntu-and-commands.md)

[◀ 1-3. LINUX 실습 환경 구축 (VirtualBox, Ubuntu)](../week01-oss-introduction/1-3-virtualbox-ubuntu-setup.md) · 다음: [3-1. LINUX의 기초 ▶](3-1-linux-basics.md)

오픈소스소프트웨어 3주차 정리이다. 리눅스의 역사와 특징, 구조, Ubuntu의 사용법, 명령의 구조를 다룬다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 3-1 | [LINUX의 기초](3-1-linux-basics.md) | 리눅스의 시작과 발전, 배포판 계열, 일반적 특징과 단점, 기술적 특징(장치의 파일화, 가상 콘솔, 파이프, 리디렉션), 커널 · 쉘 · 응용 프로그램 구조 |
| 3-2 | [Ubuntu LINUX와 명령 사용](3-2-ubuntu-and-commands.md) | Ubuntu 특징과 버전 관리, GNOME 화면, 터미널과 프롬프트, 명령 행 편집, 명령의 구조(명령 · 옵션 · 인자), 기초 명령 |

## 핵심 정리

- **리눅스의 시작**
  - 리누스 토르발스가 MINIX를 참조하여 개발했고, 1991년 8월 26일이 리눅스 탄생일이다.
  - GNU 프로젝트의 응용 프로그램과 합쳐져 GNU/리눅스라고도 부른다.
- **배포판**
  - 커널과 응용 프로그램을 엮어 배포한 것으로, Slackware · Debian · RedHat 계열이 있다.
  - 최초의 배포판은 SLS이고, Ubuntu는 Debian 계열이다.
- **기술적 특징**
  - 파일 구조는 `/`를 정점으로 한 트리 구조이다.
  - 장치도 파일로 다룬다.
  - 파이프(`|`)는 앞 명령의 출력을 뒤 명령의 입력으로 넘긴다.
  - 리디렉션(`>`, `<`)은 입출력 방향을 파일로 바꾼다.
- **리눅스의 구조**
  - 커널은 프로세스 · 메모리 · 파일 · 장치를 관리한다.
  - 쉘은 사용자 명령을 해석하는 인터페이스이다.
- **명령의 구조**
  - `명령 [옵션] [인자]`의 형태이다.
  - 옵션은 `-` 또는 `--`로 시작하고, 사용법은 `man`으로 확인한다.
- **프롬프트**
  - 일반 사용자는 `$`, 관리자(root)는 `#`로 표시한다.

---

[🏠 오픈소스소프트웨어](../README.md) · **3주차 학습 가이드** · 📑 [3-1](3-1-linux-basics.md) · [3-2](3-2-ubuntu-and-commands.md)

[◀ 1-3. LINUX 실습 환경 구축 (VirtualBox, Ubuntu)](../week01-oss-introduction/1-3-virtualbox-ubuntu-setup.md) · 다음: [3-1. LINUX의 기초 ▶](3-1-linux-basics.md)
