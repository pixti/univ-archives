# 과제 3: Stack & Queue (`1.Deque` · `2.StackCalculator`)

[🏠 자료구조](../../README.md) · [📖 4-1주차: 스택](../../week04-1-stack/README.md) · [📖 4-2주차: 큐와 데크](../../week04-2-queue/README.md) · **📮 과제 3**

자료구조(GA1004) 4주차 과제(이중연결리스트 기반 `MyDeque` + 중위→후위 변환 및 스택 계산기 `StackCalculator`)의 요구사항 정리, 교수님 공통 피드백 총정리, 원본 제출 코드에 대한 정직한 리뷰, 그리고 모든 피드백과 추가 점수 요건을 반영해 개선한 리팩터링 코드(`refactored/`)를 정리한 문서이다.

---

## 1. ★ 과제 #3 공통 피드백 총정리

교수님이 배포한 **공통 피드백(0-1 ~ 0-5, 2-1 ~ 2-5, 2-9)**을 정리했다. 특히 이번 과제부터 **적절하지 않은 상수(매직 넘버) 사용**과 **`Object[]` 유사 제네릭**에 대해 감점 및 가산점 미인정 기준이 엄격히 적용되었다.

### A. 공통 설계 원칙 (0-1 ~ 0-5)

| 번호 | 항목 | ❌ 피해야 할 나쁜 습관 | ✅ 좋은 코드 원칙 |
|---|---|---|---|
| **0-1** | 단일 함수 단일 기능 (SRP) | `getPostfix()` 안에서 `split → 변환 → 출력 → return calculate()`까지 꼬리에 꼬리를 물며 처리; `MyDeque.front()`가 값을 반환하지 않고 직접 `System.out.println` 호출 | 상위 `run()`에서 `readInput → splitInfix → getPostfix → printPostfix → calculate` 흐름이 한눈에 보이도록 분리. 데이터 클래스는 값만 반환하고 I/O는 `Main`/Boundary에서 담당 |
| **0-2** | 진정한 제네릭 구현 (`E[]` vs `Object[]`) | `class MyStack<E>` 내부 필드를 `Object[] elementData;`로 선언 *(제네릭 가산점 미인정!)* | 멤버 배열을 **`private E[] elements;`**로 선언하고 생성자에서 `(E[]) new Object[DEFAULT_CAPACITY]`로 형변환 |
| **0-3** | 데이터 클래스에 응용 종속 메소드 금지 | `MyDeque` 안에 백준 커맨드 파싱용 `run(String commandLine)` 구현 | `MyDeque`는 범용 컨테이너 ADT로만 유지하고, 응용별 명령어 파싱은 `Main`에서 `MyDeque` 객체를 받아 처리 |
| **0-4** | 매직 넘버 상수 사용 금지 *(★ 큰 감점)* | `if (pr.ISP(top) == 8)`처럼 우선순위 숫자를 직접 하드코딩 → 연산자 추가 시 버그 직결 | `"("` 기호 자체를 검사하거나 `private static final int PRIORITY_LEFT_PAREN_IN_STACK = 8;` 상수를 우선순위 정의부 근처에 선언 |
| **0-5** | 일관성 있는 코드 구현 | 첫 번째 연산자, 단항 연산자, 여는 괄호를 예외 `if`문으로 덕지덕지 분리 처리 | 스택 바닥에 최저 우선순위 센티널 `#`을 깔고 ISP/ICP + 결합법칙으로 **모든 연산자를 단일 루프로 일관 처리** |

### B. 스택 계산기 특화 피드백 (2-1 ~ 2-5, 2-9)

| 번호 | 항목 | ❌ 나쁜 구현 | ✅ 권장 구현 |
|---|---|---|---|
| **2-1** | 단항 연산자 일관 처리 | `if (op.equals("m") \|\| op.equals("~")) stack.push(op);`처럼 단항 연산자만 별도 분기 *(연산자 추가 시 조건문 계속 증가)* | `ISP(top) < ICP(cur) \|\| (ISP(top) == ICP(cur) && cur.isLeftAssociative())` 일반화 공식으로 우결합 단항 연산자 자동 처리 |
| **2-2** | `inStackPriority` 캐싱 | 스택 `top`과 비교할 때마다 `ISP(String op)` 함수를 반복 호출 | `Token` 객체 생성 시 `inStackPriority`, `incomingPriority`, `isLeftAssociative`를 **필드로 저장**해 즉시 조회 |
| **2-3** | 비트 연산자 우선순위 | `&`, `^`, `\|`를 동순위로 묶어 처리 | 반드시 자바 표준 **`&` > `^` > `\|`** (모두 좌결합) 순서로 별도 우선순위 부여 |
| **2-4** | 기능 중심 분리 (단항 `-` 분류 위치) | 복잡한 `getPostfix()` 안에서 앞 토큰을 되짚어 `-`를 `m`으로 변환 | 선형 입력을 읽는 **`tokenize()` / `splitInfix()` 단계에서 단항 `-`를 `m`으로 먼저 분류** → `getPostfix()` 가독성 극대화 |
| **2-5** | 정확한 공백 처리 | `input.split(" ")`만 사용해 `" 1 + 2 "`나 `" - - 3 "`에서 빈 토큰 오류 발생 | 앞뒤·연속 공백 및 공백 없는 입력(`3*5%(4&-2+4>>--2)`)까지 어떤 입력에서도 정확히 동작 |
| **2-9** | `Token` 연산자 테이블 초기화 | `switch`문을 여러 메소드에 중복 작성 | `static final Token[] OPERATOR_TYPE_LIST = { ... };` 테이블에서 조회해 반환 *(또는 Java `enum` + `record` + 람다 활용 가능)* |

### C. 제출 양식 체크리스트

- [ ] 압축 파일명: `학번.zip` — 압축 해제 시 바깥 폴더 없이 `1.Deque/`, `2.StackCalculator/` 폴더 2개가 바로 노출
- [ ] 각 폴더에 `.java` 파일만 포함 (`package` 선언 제거, `java.util.ArrayDeque` / `LinkedList` / `ArrayList` / `Stack` / `Collections` 및 정규표현식 `regex` 금지)
- [ ] 오류 메시지는 채점 인코딩 문제 방지를 위해 **영어**로 작성

---

## 2. 문제 1: 이중 연결 리스트 기반 데크 (`1.Deque` — 백준 10866)

### 요구사항 요약

- Dummy head / dummy tail이 **없는** 이중 연결 리스트 기반 `MyDeque` 구현 (제네릭 `<E>` 구현 시 추가 점수).
- ADT 설계 및 **메소드 네이밍** 유의, `Main.java`와 `MyDeque.java` 분리.
- 입출력은 [백준 10866번 (덱)](백준_10866_Deque/백준_10866_Deque%201.png) 8개 명령(`push_front`, `push_back`, `pop_front`, `pop_back`, `size`, `empty`, `front`, `back`)과 동일하게 동작.

### 제출 코드 리뷰 & 리팩터링 비교

- **원본 제출 코드**: [1.Deque/MyDeque.java](1.Deque/MyDeque.java) · [1.Deque/Node.java](1.Deque/Node.java) · [1.Deque/Main.java](1.Deque/Main.java)
- **리팩터링 코드**: [refactored/1.Deque/MyDeque.java](refactored/1.Deque/MyDeque.java) · [refactored/1.Deque/Main.java](refactored/1.Deque/Main.java)

| 구분 | 내용 |
|---|---|
| ✅ **원본에서 잘한 점** | • Dummy 노드 없는 이중 연결 리스트 + 제네릭 `<E>`로 양쪽 삽입·삭제를 모두 $O(1)$에 구현했다.<br>• `MyDeque` 내부에서 직접 출력하지 않고 `null`을 반환해 `Main`에서 `-1`을 출력했다(공통피드백 0-1, 0-3 준수). |
| ❌ **개선 필요 사항** | 1. **네이밍 및 응용 종속성**: `push_front`, `pop_back`은 자바 `camelCase` 관습에 어긋나며, `empty()`가 `boolean` 대신 백준 전용 정수 `1`/`0`을 반환해 범용 ADT 재사용성을 해친다.<br>2. **노드 캡슐화 미흡**: `Node<E>`의 `data`, `prev`, `next`가 default 접근 제어자로 노출되어 있다.<br>3. **`Main` 구조 및 I/O**: `main()`에 76줄의 로직이 모두 들어 있고, `Scanner` + 반복 `System.out.println`은 $N \le 10,000$에서 느리다. |
| ✅ **리팩터링 반영** | 1. `MyDeque<E>`를 순수 자바 ADT(`addFirst`, `addLast`, `removeFirst`, `removeLast`, `first`, `last`, `size`, `isEmpty(): boolean`, `clear`)로 정돈하고, 백준 출력 포맷(`1`/`0`, `-1`)은 `Main`으로 완전 분리했다.<br>2. `Node<E>`를 `MyDeque<E>` 내부의 `private static class Node<E>`(모든 필드 `private`)로 캡슐화했다.<br>3. `Main.main()`은 `run()` 호출 1줄로 간결화하고 `BufferedReader` + `StringBuilder`로 입출력을 최적화했다. |

### 실행 테스트 검증 (`javac -Xlint:all` 경고 0건)

- 백준 10866 **예제 입력 1** (15개 명령) → `2, 1, 2, 0, 2, 1, -1, 0, 1, -1, 0, 3` **100% 일치 통과** ✅
- 백준 10866 **예제 입력 2** (22개 명령) → `-1, -1, -1, -1, 1, 1, 2, 2, 333, 10, 10, 333, 20, 1234, 1234, 20` **100% 일치 통과** ✅

---

## 3. 문제 2: 스택 계산기 (`2.StackCalculator`)

### 요구사항 및 추가 점수 요소

- 중위 수식을 **1) 후위 표기식으로 변환해 출력**하고, **2) 정수 계산 결과를 출력**한다.
- **대상 연산자 (Java 우선순위 · 결합법칙)**:
  - 단항(우결합): `-`(`m`), `~`
  - 이항(좌결합): `* / %` > `+ -` > `<< >>` > `&` > `^` > `|`
  - 괄호: `(`, `)`
- **필수 자료구조**: 직접 구현한 `MyStack` 및 (`MyArrayList` 또는 `MyQueue`) — 배열 초기 크기 **4**, 동적 리사이징.
- **추가 점수 요소 (리팩터링에서 모두 구현 ✅)**:
  1. 입력 중위식과 변환된 후위식을 직접 구현한 원형 배열 큐 **`MyQueue<Token>`**에 저장
  2. 피연산자와 연산자 사이 **공백이 없는 수식**까지 정상 동작 (정규표현식 미사용 문자 파서)
  3. **`MyStack<E>` · `MyQueue<E>`**를 진정한 제네릭(`private E[]`)으로 구현

### 제출 코드 리뷰 (공통 피드백 기준 정직한 분석)

- **원본 제출 코드**: [2.StackCalculator/Main.java](2.StackCalculator/Main.java) · [MyArrayList.java](2.StackCalculator/MyArrayList.java) · [MyStack.java](2.StackCalculator/MyStack.java) · [Token.java](2.StackCalculator/Token.java) · [PostfixConverter.java](2.StackCalculator/PostfixConverter.java) · [StackCalculator.java](2.StackCalculator/StackCalculator.java)
- **리팩터링 코드**: [refactored/2.StackCalculator/Main.java](refactored/2.StackCalculator/Main.java) · [MyStack.java](refactored/2.StackCalculator/MyStack.java) · [MyQueue.java](refactored/2.StackCalculator/MyQueue.java) · [Token.java](refactored/2.StackCalculator/Token.java) · [InfixTokenizer.java](refactored/2.StackCalculator/InfixTokenizer.java) · [PostfixConverter.java](refactored/2.StackCalculator/PostfixConverter.java) · [StackCalculator.java](refactored/2.StackCalculator/StackCalculator.java)

#### ✅ 원본에서 잘한 점
- `MyStack`, `MyArrayList`, `Token`, `PostfixConverter`, `StackCalculator`, `Main`으로 클래스 역할을 명확히 분리했다.
- 비트 연산자 우선순위를 `&`(5) > `^`(6) > `|`(7)로 정확히 설정했다(공통피드백 2-3 준수).
- 배열 초기 크기 `4`와 2배 확장을 직접 구현했다.

#### ❌ 원본에서 발견된 피드백 위반 및 치명적 버그

| 항목 | 원본 코드의 문제점 | 리팩터링 해결 방법 |
|---|---|---|
| **공통피드백 0-2** | `MyStack<E>`, `MyArrayList<E>` 모두 `private Object[] data;`로 선언 → **제네릭 가산점 미인정** | `MyStack<E>`, `MyQueue<E>` 모두 **`private E[] elements;`**로 선언, 초기 용량 `DEFAULT_CAPACITY = 4` 상수화 |
| **공통피드백 0-4** | `if (ISP(op) == 1) break;` 및 `1~10` 매직 넘버 하드코딩 → 우선순위 변경 시 즉각 오동작 | 모든 우선순위를 `PRIORITY_*` 상수로 정의하고 `cur.isLeftAssociative()`로 결합법칙 판별 |
| **공통피드백 0-5, 2-1, 2-2, 2-9** | `Token`에 우선순위·결합성이 없어 `PostfixConverter`가 매번 `ISP(String)`/`ICP(String)` 재호출; 단항 연산자 예외 `break` 사용 | `Token`에 **`OPERATOR_TYPE_LIST`** 테이블 + `inStackPriority`/`incomingPriority`/`isLeftAssociative`/`isUnary` 저장; 스택 바닥 **`Token.SENTINEL("#")`** + 일반화 조건 `topIsp < incomingIcp \|\| (topIsp == incomingIcp && incoming.isLeftAssociative())` 적용 |
| **공통피드백 2-4, 2-5** | `input.trim().split(" ")`만 사용해 연속 공백(`" 1 +  2 "`), 앞뒤 공백(`" - - 3 "`)에서 빈 토큰 오류 발생, **공백 없는 수식(예제 5번) 동작 불가** | 정규식 없이 문자 단위로 읽는 **`InfixTokenizer`** 클래스 분리 → 연속 공백·무공백 모두 완벽 파싱 + 토크나이징 단계에서 단항 `-`를 `m`으로 분류 |
| **⚠ 버그 1 (감점 규정)** | `isNumber("-1")`이 `Integer.parseInt("-1")`을 통과시켜 **`-1`을 단항 연산자 `m`이 아닌 음수 정수로 저장**해 버림 | `Character.isDigit(ch)`로 부호 없는 양의 정수만 읽고, `-`는 항상 `expectingOperand` 상태에 따라 단항 `m` 또는 이항 `-` 토큰으로 생성 |
| **⚠ 버그 2 (오류 검증 누락)** | 괄호 짝 불일치(`"( 1 + 2"`, `"1 + 2 )"`), 연산자 부족(`"1 2 3 +"`), 미지원 문자(`"1 @ 2"`) 미검출 | `PostfixConverter`에서 `(` / `)` 불일치 검출, `InfixTokenizer`에서 잘못된 문자 거부, `StackCalculator`에서 계산 종료 후 스택에 여분 피연산자가 남으면 오류 발생 |

### 리팩터링 클래스 파이프라인 (공통피드백 0-1 준수)

```text
Main.run()
  └─ processExpression(input)
       ├─ 1. InfixTokenizer.tokenize(input)        → MyQueue<Token> (공백·무공백 파싱 + 단항 '-' → 'm')
       ├─ 2. PostfixConverter.toPostfix(infixQ)    → MyQueue<Token> (센티널 '#' + ISP/ICP + 결합법칙)
       ├─ 3. Main.formatPostfix(postfixQ)          → 후위식 출력 (큐 원소 보존)
       └─ 4. StackCalculator.calculate(postfixQ)   → 최종 정수 결과 (단항 1 pop / 이항 2 pop + 0 나눗셈 검증)
```

### 실행 테스트 검증 (`javac -Xlint:all` 경고 0건)

과제 명세(`과제03.pdf` p.4) 공식 실행 예제 5건과 추가 엣지 케이스 6건을 모두 컴파일 · 실행 검증하였다.

| 테스트 입력 | 출력된 후위식 (`Postfix`) | 결과 (`Result` / `[Error]`) | 판정 |
|---|---|---|---|
| `1 + 2 * 4 * ( 5 - 3 + 1 ) + ( 4 + 2 ^ 3 * 2 - 1 )` | `1 2 4 * 5 3 - 1 + * + 4 2 + 3 2 * 1 - ^ +` | `Result: 28` | ✅ 공식 예제 1 일치 |
| `11 / 3 * 2 << ( 3 * ( 1 + 7 ) / 5 )` | `11 3 / 2 * 3 1 7 + * 5 / <<` | `Result: 96` | ✅ 공식 예제 2 일치 |
| `( 1 - 7 / 2 ) - - ~ - 3 * - - 2` | `1 7 2 / - 3 m ~ m 2 m m * -` | `Result: 2` | ✅ 공식 예제 3 일치 |
| `3 * 5 + 4 + * 3` | `3 5 * 4 + 3 * +` | `[Error] One or more additional operands are required.` | ✅ 공식 예제 4 일치 |
| `3*5%(4&-2+4>>--2)` | `3 5 * 4 2 m 4 + 2 m m >> & %` | `[Error] Divide by zero` | ✅ 공식 예제 5 일치 (무공백!) |
| `   1   +   2   ` *(앞뒤·연속 공백)* | `1 2 +` | `Result: 3` | ✅ 피드백 2-5 통과 |
| ` - - 3 ` *(공백 포함 연속 단항)* | `3 m m` | `Result: 3` | ✅ 피드백 2-5 통과 |
| `1 2 3 +` *(연산자 부족)* | `1 2 3 +` | `[Error] One or more additional operators are required.` | ✅ 여분 피연산자 검출 |
| `( 1 + 2` / `1 + 2 )` *(괄호 불일치)* | — | `[Error] Mismatched parentheses: missing ')' / '('` | ✅ 괄호 오류 검출 |
| `1 @ 2` *(잘못된 기호)* | — | `[Error] Invalid token: @` | ✅ 미지원 토큰 검출 |

---

[🏠 자료구조](../../README.md) · [📖 4-1주차: 스택](../../week04-1-stack/README.md) · [📖 4-2주차: 큐와 데크](../../week04-2-queue/README.md) · **📮 과제 3**
