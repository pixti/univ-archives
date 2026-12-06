# univ-archives

![semester](https://img.shields.io/badge/semester-2026--2-4C6EF5)
![courses](https://img.shields.io/badge/courses-6-12B886)
![notes](https://img.shields.io/badge/notes-Markdown-555555?logo=markdown)
![diagrams](https://img.shields.io/badge/diagrams-Mermaid-FF3670?logo=mermaid&logoColor=white)

대학에서 수강한 강의의 필기와 과제들을 AI에게 다듬게 하여 정리한 학습용 Archive

## 한눈에 보기

```mermaid
mindmap
  root((univ-archives))
    Computer Systems
      컴퓨터네트워크
        TCP/IP 계층
        전송 계층 · 혼잡 제어
        IP 주소 · 라우팅
        링크 계층 · 이더넷 · Wi-Fi
      논리회로
        수의 체계 · 코드
        불 대수 · 카르노 맵
        조합 · 순서논리회로
      융합프로젝트
        JDBC · MyBatis
        자바 소켓 프로그래밍
      운영체제
        프로세스 · 스케줄링
        교착 상태 · 동기화
        메모리 · 디스크 · RAID
    Programming & Algorithms
      자바프로그래밍
        제어문 · 배열 · 문자열
        클래스 · 상속 · 인터페이스
        예외 · 지네릭 · 컬렉션
    Software Engineering
      오픈소스소프트웨어
        라이선스
        리눅스 명령 · 쉘 스크립트
        gcc · make · gdb · Git
```

## 분야별 정리

| 분야 | 과목 | 학기 | 주요 내용 |
|---|---|:-:|---|
| 🖥️ [Computer Systems](computer-systems/README.md) | 🌐 [컴퓨터네트워크 (GA1010)](computer-systems/computer-network/README.md) | 2026-2 | 네트워크 모델, 응용 · 전송 계층, TCP 혼잡 제어, IP 주소 · 서브넷팅, 라우팅, 링크 계층 |
| | 🔢 [논리회로 (GA1003)](computer-systems/digital-logic/README.md) | 2026-2 | 수의 체계 · 코드, 논리 게이트, 불 대수 · 카르노 맵, 조합논리회로, 플립플롭, 카운터 · 레지스터 · 메모리 |
| | 🔌 [융합프로젝트 (GA1011)](computer-systems/convergence-project/README.md) | 2026-2 | JDBC · MVC · DBCP · MyBatis, 자바 IO 스트림, TCP · UDP 소켓, 멀티쓰레드 |
| | ⚙️ [운영체제 (GA1009)](computer-systems/operating-systems/README.md) | 2026-2 | 프로세스 · 스레드, CPU 스케줄링, 교착 상태, 동기화, 메모리, 디스크 · RAID |
| 🧮 [Programming & Algorithms](programming-and-algorithms/README.md) | ☕ [자바프로그래밍 (GA1001)](programming-and-algorithms/java-programming/README.md) | 2026-2 | 기초 문법, 배열 · 문자열, 클래스 · 상속 · 인터페이스, 예외, 지네릭 · 컬렉션 |
| 🛠️ [Software Engineering](software-engineering/README.md) | 🐧 [오픈소스소프트웨어 (GA1012)](software-engineering/open-source-software/README.md) | 2026-2 | OSS 라이선스, 리눅스 명령, 쉘 · vi, 쉘 프로그래밍, gcc · make · gdb, Git |

## 노트 구성

```mermaid
flowchart LR
    F["분야 README"] --> C["과목 README<br/>표시 · 주차별 목차"]
    C --> W["주차 README<br/>핵심 정리"]
    W --> N["주제별 노트<br/>개념 · 예제 · 다이어그램"]
    W --> P["시험 대비 문제 풀이 · 퀴즈 · 과제<br/>(과목마다 다름)"]
```

- 각 과목 README의 **표시** 표에 ★(꼭 기억할 내용), ⚠(헷갈리기 쉬운 부분), 💡(보충 설명) 같은 기호의 뜻을 정리해 두었다.
- 개념의 흐름과 구조는 Mermaid 다이어그램으로 그려 두어 GitHub에서 바로 볼 수 있다.
