# Week 00: 강의 소개 · 개발 환경 구축 (VS Code · JDK · JAVA_HOME)

[🏠 프로그래밍응용](../README.md) · **0주차 강의 소개** · [1주차 ▶](../week01-java-basics/README.md)

다음: [1주차: 자바 기초 · OOP · tensDigit ▶](../week01-java-basics/README.md)

프로그래밍응용(GA1007 / 교육과정 코드 12210) 0주차 오리엔테이션 정리이다. 강의 소개 교안(`intro프로그래밍응용2026.pptx`), VS Code 설치 교안(`00install.pptx`), 그리고 0강 블로그 정리(IDE · JDK · `JAVA_HOME`/`Path` 환경변수 · 파일명/클래스명 규칙)를 빠짐없이 반영하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 문법, 컴파일·실행 오류, 감점 요소 |
| ★ | 시험·실습 핵심 출제 포인트 |
| 💡 **참고** | 이해를 돕는 배경 원리와 실전 팁 |
| ❌ / ✅ | 잘못된 코드·설계 / 올바른 코드·설계 |

---

## 1. 강의 개요 및 운영 안내

- **교과목**: 프로그래밍응용 (교육과정 코드 `12210`, 학수번호 `GA1007`) — 2026학년도 1학기
- **담당 교수**: 김시관 교수 (`sgkim@kumoh.ac.kr`, D 334호, `054-478-7545`)
  - 자료실: 강의지원시스템 — *프로그래밍응용* 선택
  - 질문 창구: 수업 시간 / 금오네이버톡 / 이메일 (*"Feel free to contact me~"* · **"No Pains, No Gains"**)
  - 0주차 활동: 사전 설문 조사 실시
- **교재**: 별도 지정 교재 없음(No Textbook) — 인터넷 자료(Internet Materials) 및 배포 교안 활용
- **사전 지식 (Prerequisites)**: Java 언어 *(Python 언어 경험도 문제 해결에 도움)*
- **수업 내용**:
  - 자바(Java) 언어 기반의 실습 중심 수업
  - 기본 지식 점검: 자바 문법 복습, 코딩 실습 및 **필기(손코딩) 시험**
  - 프로그래밍 과제: **개별 발표와 점검**(수업 시작 즉시 실행 결과를 1명씩 차례대로 검사)
- **필수 준비물**: 연습장, 연필/지우개, 개인 노트북 혹은 강의실 컴퓨터
- **성적 등급 결정 (Grading)**:
  - 시험(Exams): 중간고사 / 기말고사 / 수시 필기시험
  - 출석(Attendance)

---

## 2. 개발 환경 이해: IDE와 JDK

![Java 개발 환경(VS Code · JDK · JAVA_HOME)과 컴파일 · JVM 실행 흐름](images/java-dev-toolchain.svg)

### ① IDE (Integrated Development Environment, 통합 개발 환경)

- **정의**: 개발자가 소프트웨어를 효율적으로 작성·실행·관리할 수 있도록 다양한 도구를 하나로 묶어 놓은 소프트웨어이다.
- **핵심 역할**: 코드 에디터(자동 완성, 문법 오류 강조), 디버거(단계별 실행·변수 추적), 프로젝트 빌드 관리, 버전 관리(Git) 통합.
- **대표 도구**: IntelliJ IDEA, Eclipse, **Visual Studio Code (VS Code)**.

### ② JDK (Java Development Kit)

- **정의**: 자바 프로그램을 개발하고 실행하기 위한 종합 도구 모음이다.
- **핵심 구성 요소**:
  - **`javac` (컴파일러)**: 사람이 작성한 소스 코드(`.java`)를 플랫폼 독립적인 바이트코드(`.class`)로 변환한다.
  - **JRE (Java Runtime Environment) & JVM (Java Virtual Machine)**: 생성된 `.class` 바이트코드를 해석·최적화(JIT)하여 각 OS(Windows · macOS · Linux) 위에서 실행한다.
  - **개발/디버깅 도구**: `java`, `javadoc`, `jdb` 등.
- **배포판**: Oracle JDK 21(`https://www.oracle.com/kr/java/technologies/downloads/#java21`) 또는 Eclipse Adoptium(OpenJDK 21 LTS).

---

## 3. VS Code 및 Coding Pack for Java 설치

1. **VS Code 설치**: 공식 사이트(`https://code.visualstudio.com/`)에서 Windows용 설치 파일을 내려받아 설치한다.
2. **Coding Pack for Java 설치**:
   - 공식 문서(`https://code.visualstudio.com/docs/languages/java`)에서 **Install the Coding Pack for Java - Windows**를 선택한다.
   - 설치 마법사(Setup Wizard)에서 라이선스에 동의하고 `Next` → 구성 요소 확인(**Java Development Kit 21**, **Visual Studio Code**, **Java Extensions**) → `Install` → `Finish`(Launch Visual Studio Code) 순서로 완료한다.
3. **첫 Java 프로젝트 생성**:
   - VS Code 왼쪽 탐색기(Explorer)에서 **`Create Java Project`** 클릭 → **`No build tools`** 선택 → 프로젝트 폴더 선택 → 프로젝트명 입력.
   - 생성된 `src/App.java`에서 `Run` 버튼을 눌러 `"Hello, World!"` 출력을 확인한다.

---

## 4. Windows 환경변수 설정 (`JAVA_HOME` & `Path`)

### ① `JAVA_HOME` 설정

- **역할**: 운영체제와 외부 도구(IDE, Gradle, Maven, Tomcat 등)에게 *"JDK가 설치된 루트 경로가 어디인지"* 알려 주는 주소 표지판이다.
- **필요성**:
  1. **프로그램 연동**: 빌드 도구·IDE가 JDK 위치를 일일이 묻지 않고 `JAVA_HOME` 변수만 조회해 자동으로 찾는다.
  2. **버전 관리 용이**: 향후 JDK 21에서 상위 버전으로 업그레이드할 때 `JAVA_HOME` 경로 한 곳만 수정하면 연동된 모든 도구가 함께 전환된다.
- **설정 절차**:
  1. Windows 검색창에 `시스템 환경 변수 편집` 입력 → 시스템 속성 `[고급]` 탭 → `[환경 변수(N)...]` 클릭.
  2. `[시스템 변수(S)]`에서 `[새로 만들기(W)...]` 선택:
     - 변수 이름: `JAVA_HOME`
     - 변수 값: JDK 설치 루트 경로 (예: `C:\Program Files\Java\jdk-21` 또는 `C:\Program Files\Eclipse Adoptium\jdk-21...`)

### ② `Path` 연결 및 우선순위 조정

- **역할**: 터미널(CMD / PowerShell)의 어느 디렉토리에서나 `javac`, `java` 명령어를 경로 없이 바로 실행할 수 있도록 실행 파일 폴더(`bin`)를 등록한다.
- **설정 절차**:
  1. `[시스템 변수(S)]`에서 `Path` 선택 → `[편집(I)...]` → `[새로 만들기(N)]`에 `%JAVA_HOME%\bin` 입력.
  2. ⚠ **주의 (탐색 순서 — 위로 이동)**: PC에 JDK 11, JDK 17, JDK 21 등 여러 버전이 설치되어 있으면 OS는 `Path` 목록을 **위에서 아래로** 검색해 가장 먼저 일치하는 `java.exe`를 실행한다. 사용하려는 JDK 21 경로를 `[위로 이동(U)]`으로 최상단에 올려야 의도한 버전이 선택된다.
  3. **검증**: 새 터미널을 열어 아래 명령어로 설치 버전을 확인한다.

```powershell
java -version
javac -version
```

---

## 5. ★ 자바 소스 파일명과 클래스명 일치 규칙

자바 컴파일러(`javac`)는 소스 파일 안에 선언된 클래스 이름을 기준으로 `.class` 바이트코드 파일을 생성한다.

| 규칙 | 설명 | 예시 |
|---|---|---|
| **`public class` 존재 시** | 소스 파일명은 **반드시 `public class` 이름과 대소문자까지 완전히 일치**해야 한다. | `public class App` → `App.java` ✅ |
| **`public class` 개수 제한** | 하나의 `.java` 파일에는 최대 **1개의 `public class`**만 선언할 수 있다. | 한 파일에 `public class A`, `public class B` 동시 선언 ❌ |
| **대소문자 엄격 구분** | Windows 파일 시스템은 대소문자를 구분하지 않더라도 **자바 컴파일러는 대소문자를 엄격히 구분**한다. | `hello.java` 안에 `public class Hello` ❌ (컴파일 오류) |
| **`public` 없는 클래스** | `class App`처럼 `public`을 생략하면 파일명과 달라도 컴파일은 되나, 유지보수를 위해 대표 클래스명과 일치시키는 것이 관례이다. | `App.java` 안에 `class App` ✅ |

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍 (문법 원리)**: [1주차 자바 소개 및 환경 설정](../../java-programming/week01-introduction/README.md) · [2-1. 프로그램 구조와 콘솔 입출력](../../java-programming/week02-basics/1-lecture/2-1-program-structure-console-io-import.md) — JDK/JVM 구조와 `public static void main(String[] args)` 진입점의 동작 원리를 함께 복습할 수 있다.
- **자료구조 (설계·제출 관점)**: [1-1. 자료구조 소개 · 시스템 생명 주기 · 알고리즘 · ADT](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) · [과제 1: 좋은 코드와 제출 양식 기준](../../data-structures/assignments/hw1-basics/README.md) — 코딩 전 설계 습관과 `package` 제거·`Main.java` 파일명 일치 등 자동 채점 기준을 0주차부터 체화해 두면 유리하다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 시스템 환경변수 <code>Path</code>에 JDK 17과 JDK 21의 <code>bin</code> 폴더가 모두 등록되어 있을 때, 터미널에서 <code>java -version</code>을 실행하면 어떤 버전이 선택되는가?</summary>

- **정답**: `Path` 목록에서 **더 위쪽(먼저 나오는 순서)**에 등록된 JDK 버전이 선택된다.
- **해설**: 운영체제는 실행 파일을 찾을 때 `Path` 항목을 위에서 아래로 순차 탐색하여 최초 일치 항목을 실행한다. 따라서 JDK 21을 기본으로 쓰려면 해당 항목을 `[위로 이동]`으로 상단에 배치해야 한다.

</details>

<details>
<summary><strong>Q2.</strong> <code>hello.java</code> 파일 내부에 <code>public class Hello { ... }</code>를 작성하고 <code>javac hello.java</code>를 실행하면 어떻게 되는가?</summary>

- **정답**: **컴파일 오류**가 발생한다 (`class Hello is public, should be declared in a file named Hello.java`).
- **해설**: 자바 언어 명세상 `public` 클래스는 반드시 동일한 이름(대소문자 포함)의 `.java` 파일에 선언되어야 한다.

</details>

---

[🏠 프로그래밍응용](../README.md) · **0주차 강의 소개** · [1주차 ▶](../week01-java-basics/README.md)
