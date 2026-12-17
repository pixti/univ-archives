# 자바프로그래밍 (GA1001)

[🏠 프로그래밍과 알고리즘](../README.md)

2026학년도 2학기 자바프로그래밍 정리본이다. 강의 자료와 수업 필기, 퀴즈 · 실습 · 과제 풀이를 합쳐 주차별로 정리하였다. 모든 코드는 JDK 25로 실행을 확인하였다.

## 폴더 구성

각 주차 폴더는 다음과 같이 나뉜다. 주차 폴더의 `README.md`가 그 주의 학습 가이드이다.

| 폴더 | 내용 |
|---|---|
| `1-lecture/` | 강의 노트(`.md`), 그림(`images/`), 강의 예제 코드(`code/`). 노트 끝에 시험 대비 **연습문제**와 풀이가 있다. |
| `2-quiz/` | 퀴즈 문제, 정답 코드, 해설 |
| `3-practice/` | 실습 문제, 풀이 코드, 해설 |
| `4-assignment/` | 과제 문제, 풀이 코드, 해설 (일부는 리팩터링 버전 포함) |

## 📝 시험 대비

- [기말고사 특집](final-exam/README.md): 7\~13주차 주제별 풀이, 통합 모의고사, 시험 직전용 [0. 핵심 개념 요약](final-exam/0-summary.md)
- [시험 대비 정리](exam-review.md): 주차별 **실제 퀴즈**와 노트 연습문제를 모으고, 실행 결과 · 오류 찾기 · 빈칸 · 코드 작성 유형별로 정리했다. 중간 · 기말 **모의고사**와 시험 직전에 보는 **자주 틀리는 함정** 표가 있다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 헷갈리기 쉬운 부분 |
| ★ | 시험 출제 예상, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명, 수업 기준과 최신 JDK의 차이 |
| ❌ / ✅ | 틀린 코드 / 고친 코드 |

## 주차별 정리

| 주차 | 주제 | 내용 | 시험 범위 |
|---|---|---|---|
| 1 | [자바 소개 · 개발 환경](week01-introduction/README.md) | 자바의 역사와 특성, 객체지향 프로그래밍, JDK 설치, 이클립스 한글 깨짐 해결 | 중간 |
| 2 | [자바 기초](week02-basics/README.md) | 프로그램 구성, 콘솔 입출력, 변수와 자료형, 리터럴과 기호 상수, 형변환, 연산자 | 중간 |
| 3 | [조건문](week03-conditionals/README.md) | if, if-else, 중첩 if, switch | 중간 |
| 4 | [반복문](week04-iteration/README.md) | while, do-while, for, break · continue, 이중 for, foreach | 중간 |
| 5 | [배열](week05-arrays/README.md) | 배열 선언 · 생성, 정렬과 탐색(`Arrays.sort`, `binarySearch`), 배열 복사(`clone`), 다차원 · Jagged 배열 | 중간 |
| 6 | [문자열](week06-strings/README.md) | String 생성 · 비교 · 검색 · 조작, `split` · `format`, StringBuilder, 정규식과 Pattern / Matcher | 중간 |
| 7 | [클래스](week07-classes/README.md) | 클래스와 객체, `this`, 정적 필드 · 메소드, 접근자와 유효 범위, 오버로딩, 인수 전달, 내부 클래스, 패키지 | 기말 |
| 9 | [DateTime · 열거형 · 생성자](week09-constructors/README.md) | Instant · LocalDateTime · ZonedDateTime, enum, 생성자 오버로딩과 `this()`, final · static 필드 초기화, 소멸자 | 기말 |
| 10 | [상속](week10-inheritance/README.md) | 접근 제어, 메소드 재정의, 생성자 호출 순서, 추상 클래스, 인터페이스, 바인딩, 익명 클래스, 형변환, Wrapper | 기말 |
| 11 | [예외 처리](week11-exceptions/README.md) | try-catch-finally, 다중 catch, checked / unchecked, 사용자 정의 예외, throw · throws, 상속 추가 실습 | 기말 |
| 12 | [지네릭과 컬렉션](week12-generics/README.md) | 지네릭 클래스 · 메소드, 와일드카드(`?` · `? extends` · `? super`), Iterator, Set(HashSet · TreeSet), List(ArrayList · Vector · Stack), Queue(PriorityQueue · LinkedList), Map(HashMap · TreeMap · LinkedHashMap), `Comparable` · `Comparator` | 기말 |
| 13 | [파일 입출력](week13-file-io/README.md) | 스트림, 바이트 스트림(`FileInputStream` · `DataOutputStream`), 문자 스트림과 인코딩(`OutputStreamWriter` · `FileReader`), 버퍼 스트림, `Scanner` · `PrintWriter`, 토큰 분리(`split` · `useDelimiter`), 객체 직렬화, `File` 클래스 | 기말 |

- 중간고사 범위는 **1\~6주차**(자바 소개 \~ 문자열), 기말고사 범위는 **7\~13주차**(클래스 \~ 파일 입출력)이다.

## 한눈에 보기

```mermaid
flowchart TD
    A["기초 문법 · 연산자 · 제어문<br/>(1 ~ 4주차)"] --> B["배열 · 문자열 · 정규식<br/>(5 ~ 6주차, 중간 범위)"]
    B --> C["클래스 · 생성자 · enum<br/>(7 · 9주차, 기말 시작)"]
    C --> D["상속 · 추상 클래스 · 인터페이스<br/>(10주차)"]
    D --> E["예외 처리 · 지네릭 · 컬렉션<br/>(11 ~ 12주차)"]
    E --> F["파일 입출력 · 직렬화<br/>(13주차)"]
```

## 코드 실행

각 `.java` 파일은 독립된 프로그램이다. JDK 11 이상에서는 컴파일 없이 바로 실행할 수 있다.

```text
java week04-iteration/1-lecture/code/WhileSum.java
```

> 💡 **IntelliJ에서 열 때:** IDE 설정(`.idea/`, `*.iml`)은 저장소에 포함하지 않는다. 실습 · 과제 폴더마다 같은 이름의 보조 클래스가 있으므로, IntelliJ에서 실행하려면 `1-lecture/code` · `2-quiz` · 각 실습 · 과제 폴더를 **각각 별도의 모듈**(소스 폴더)로 지정한다. 주차 폴더 전체를 하나의 소스 폴더로 잡으면 클래스 이름이 겹쳐 빌드 오류가 난다.

README의 코드 블록은 `tools/SyncCode.java`가 같은 폴더의 `.java` 파일에서 채운다. 코드를 고친 뒤에는 다음 명령으로 README를 다시 맞춘다.

```text
java -Dstdout.encoding=UTF-8 tools/SyncCode.java          # README 갱신
java -Dstdout.encoding=UTF-8 tools/SyncCode.java --check  # 확인만
```
