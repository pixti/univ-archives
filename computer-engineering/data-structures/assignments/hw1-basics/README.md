# 과제 1: Basics (재귀 · 복잡도 · 클래스 설계 · 병합)

[🏠 자료구조](../../README.md) · [📖 1주차 학습 가이드](../../week01-intro/README.md) · **📮 과제 1**

자료구조(GA1004) 1주차 과제(수기 연습문제 + 프로그래밍 4문항)의 전체 풀이, 교수님 공통 · 개인 피드백 정리, 그리고 피드백을 반영해 개선한 리팩터링 코드(`refactored/`)를 정리한 문서이다.

---

## 1. ★ 과제 #1 피드백 총정리 (좋은 코드의 기준)

교수님이 배포한 **공통 피드백(0-0 ~ 4-4)**, **제출 양식 오류(0-1 ~ 0-7)**, **연습문제 피드백**, **개인 피드백**의 핵심을 모든 과제에 재사용할 수 있도록 체크리스트로 정리했다.

### A. 설계 · 가독성 · 코딩 스타일 (공통 피드백 0-1 ~ 0-11)

| 번호 | 항목 | ❌ 피해야 할 나쁜 습관 | ✅ 좋은 코드 원칙 |
|---|---|---|---|
| **0-0** | 보고서 양식 | 가로 용지, 과도한 폰트(14pt 이상)로 분량 부풀리기 | 세로 용지, 적절한 여백, 본문 12pt 이하의 보편적 양식 |
| **0-1** | 가독성 있는 반복문 | `while (true)` + 중간 `continue` + 맨 끝 무조건 `break` (종료 조건 파악 불가) | `boolean isAscending = false; while (!isAscending)` + `if - else if - else`로 종료 조건과 분기 흐름을 명확히 표현 |
| **0-2** | 불필요한 멤버 변수 금지 | `MyMatrix` 필드에 `Random rnd`, 회전 상태 플래그, 2차원 배열 2개, `MyMatrix resultMatrix` 선언 | Entity는 **자신의 핵심 데이터만** 필드로 보유. `Random`, 연산 결과, 임시 변수는 **메소드 지역 변수**로 생성 · 소멸 |
| **0-3** | 불필요한 재귀 남용 금지 | 입력 오류 시 재입력을 재귀 호출로 처리 (반복 오입력 시 `StackOverflowError` 위험) | 반복과 재귀의 간결함이 비슷하면 **반복문** 사용 (속도 · 메모리 · 안정성 모두 우수) |
| **0-4** | 네이밍 관습 | 메소드명 대문자 시작(`IterationFibSeq`), `final` 상수를 소문자로 작성 | 클래스 `PascalCase`(`MyMatrix`), 변수 · 메소드 `camelCase`(`rowSize`, `readArray()`), `final` 상수 `UPPER_SNAKE_CASE`(`ROW_SIZE`, `MAX_SIZE`) |
| **0-5** | 단일 책임 원칙 (SRP) | `rightRotate` / `leftRotate` / `transpose`를 억지로 한 메소드에 합쳐 반복문 안에서 `switch` 분기 | **하나의 메소드는 하나의 기능만** 담당. 유지보수성과 성능을 해치면서까지 유사 코드를 합치지 말 것 |
| **0-6** | 잘못된 제네릭 (`Object`) | `E` 대신 `Object`로 구현 | 반드시 타입 매개변수 `<E>` 사용 (`Object`는 컴파일 타임 타입 검사 불가 + 불필요한 박싱/형변환) |
| **0-7** | 요구사항 의도 반영 | 크기 매개변수 `size`를 받는데 `"Input 5 integers..."`처럼 숫자 5를 하드코딩 | 매개변수 `size` 또는 멤버 `capacity`를 동적으로 출력해 `main()`의 크기 변경에 자동 대응 |
| **0-8** | 출력 정렬 포맷 | `\t`(탭, 8칸 단위)으로 열 맞춤 → 자릿수가 커지면 표가 깨짐 | `System.out.printf("%3d ", val)`처럼 고정 폭 서식 지정자 사용 |
| **0-9** | 캡슐화 (`private`) | 멤버 변수를 `default` 또는 `public`으로 공개 | 모든 멤버 변수는 **반드시 `private`** (미준수 시 큰 감점) |
| **0-10** | 의미 있는 변수명 | `int a, b`, `for (int o = 0; ...)`(`0`과 혼동), `rightRotated.originalMatrix`, 결과 리스트명을 동사 `sort`로 명명 | `prevPrev, prev, current`, `matrix` / `arr`, 결과 변수는 명사(`mergedArray`, `sortedArray`) |
| **0-11** | 들여쓰기 | 들쭉날쭉한 들여쓰기 | IDE 자동 정렬 기준을 일관되게 유지 |

### B. 제출 양식 체크리스트 (제출 양식 오류 0-1 ~ 0-7)

- [ ] 압축 파일명: `학번.zip` (공백 · 이름 · 과목명 금지)
- [ ] **압축 구조 (⚠ 개인 피드백 지적 사항)**: 압축을 풀었을 때 바깥 폴더 한 겹 더 없이 지정 폴더(`1.HanoiTower`, `2.FibonacciSequence`, ...)와 보고서 PDF가 **바로** 보여야 자동 채점이 정상 실행된다.
- [ ] 폴더명 공백 없음 (`1.HanoiTower` ✅ / `1. HanoiTower` ❌), 쓰기 금지 해제
- [ ] `package` 선언 전부 삭제, `Main.java` 안의 `public class Main`에 표준 시그니처 `public static void main(String[] args)` 사용 (확장자 `Main.java.java` 주의)

---

## 2. 수기 연습문제 완전 풀이 (연습문제 피드백 반영)

> ⚠ **연습문제 공통 피드백 핵심 감점 요인**:
> 1. Big-O 증명에서 **$c$와 $n_0$를 명시하지 않으면 0점**, 대입 검산이 틀려도 오답 (예: $10N^2 - 3N + 9$에서 $c=10, n_0=1$은 $10 < 16$으로 틀림!).
> 2. 단계 수 분석에서 `for (int i = 0; i < N; i++)`의 실행 횟수를 $N$으로 쓰면 큰 감점 — **반드시 탈출 검사 포함 $N + 1$**!
> 3. 재귀 Hand-Simulation 문제에서 **설명 없이 결과만 적으면 0점**!

### ① 재귀 알고리즘 기초 (연습문제 01, 02)

- **01. 수열 $a_n = 5a_{n-1} + 3, \; a_1 = 0$의 $n$번째 항을 구하는 재귀 알고리즘**
  ```text
  seq(n):
      if (n == 1)
          return 0
      else
          return 5 * seq(n - 1) + 3
  ```
- **02. `seq(n)`에서 `if (n == 1) return 1; else return seq(n - 1) + 3;`은 양의 정수 $n$에 대해 총 몇 회 호출되는가? (최초 호출 포함)**
  - **정답**: **$n$회**
  - **설명**: `seq(n) → seq(n-1) → ... → seq(2) → seq(1)` 순서로 인자가 1씩 줄어들며 $n$부터 $1$까지 각각 1번씩 호출된다.

### ② Big-O 증명 (연습문제 1.8)

| 문항 | 함수 $f(N)$ | Big-O | 증명 $(c, n_0)$ | 대입 검산 ($N \ge n_0$) |
|---|---|---|---|---|
| **(a)** | $10N^2 - 3N + 9$ | **$O(N^2)$** | $c = 10, \; n_0 = 3$ *(또는 $c = 19, \; n_0 = 1$)* | $N \ge 3$이면 $-3N + 9 \le 0$이므로 $10N^2 - 3N + 9 \le 10N^2$. *(⚠ $c=10, n_0=1$은 $16 > 10$으로 오답!)* |
| **(b)** | $2N^2 + N\log N + 5N$ | **$O(N^2)$** | $c = 8, \; n_0 = 1$ | $N \ge 1$에서 $N\log N \le N^2$, $5N \le 5N^2$이므로 $f(N) \le (2+1+5)N^2 = 8N^2$ |
| **(c)** | $8N^3 + 3N + 5$ | **$O(N^3)$** | $c = 16, \; n_0 = 1$ *(또는 $c = 9, \; n_0 = 3$)* | $N \ge 1$에서 $3N \le 3N^3$, $5 \le 5N^3$이므로 $f(N) \le 16N^3$ |
| **(d)** | $2^N + N^3 + 5$ | **$O(2^N)$** | $c = 2, \; n_0 = 10$ | $N = 10$일 때 $N^3 + 5 = 1005 \le 1024 = 2^{10}$, 이후 지수가 다항식보다 빠르게 증가하므로 $2^N + N^3 + 5 \le 2 \cdot 2^N$ |

### ③ 루프 단계 수 분석과 $\Theta$-표기 (연습문제 1.10, 1.11)

#### 1.10
```java
01 int s = 0;
02 for (int i = 0; i < N; i++)
03     for (int j = 0; j < N; j++)
04         s += N;
```

| 행 | s/e | 빈도 | 단계 수 |
|:-:|:-:|:-:|:-:|
| 01 | 1 | $1$ | $1$ |
| 02 | 1 | **$N + 1$** *(탈출 검사 포함!)* | $N + 1$ |
| 03 | 1 | $N(N + 1)$ | $N^2 + N$ |
| 04 | 1 | $N \cdot N$ | $N^2$ |
| **총합** | | | **$2N^2 + 2N + 2$** |

- **$\Theta$-증명**: $N \ge 1$에 대해 $2N^2 \le 2N^2 + 2N + 2 \le 6N^2$ ($c_2 = 2, c_1 = 6, N_0 = 1$)이므로 **$\Theta(N^2)$**.

#### 1.11
```java
01 int s = 0;
02 for (int i = 0; i < N; i++)
03     for (int j = 0; j < i; j++)
04         s += j;
```

| 행 | s/e | 빈도 | 단계 수 |
|:-:|:-:|:-:|:-:|
| 01 | 1 | $1$ | $1$ |
| 02 | 1 | **$N + 1$** | $N + 1$ |
| 03 | 1 | $\displaystyle\sum_{i=0}^{N-1}(i + 1) = 1 + 2 + \cdots + N$ | $\dfrac{N(N+1)}{2}$ |
| 04 | 1 | $\displaystyle\sum_{i=0}^{N-1} i = 0 + 1 + \cdots + (N-1)$ | $\dfrac{N(N-1)}{2}$ |
| **총합** | | $1 + (N+1) + \frac{N^2+N}{2} + \frac{N^2-N}{2}$ | **$N^2 + N + 2$** |

- **$\Theta$-증명**: $N \ge 1$에 대해 $1 \cdot N^2 \le N^2 + N + 2 \le 4N^2$ ($c_2 = 1, c_1 = 4, N_0 = 1$)이므로 **$\Theta(N^2)$**.

### ④ 재귀 메소드 Hand-Simulation (연습문제 1.19 ~ 1.25)

| 문항 | 호출 | 결과 | Hand-Simulation 설명 |
|---|---|---|---|
| **1.19** | `f(4)` | `43210` | **재귀 호출 전에 출력**: `f(4)`가 `4` 출력 → `f(3)` `3` → `f(2)` `2` → `f(1)` `1` → `f(0)` `0` 출력 후 `0 > 0` 거짓으로 종료. |
| **1.20** | `g(4)` | `01234` | **재귀 호출 후에 출력**: `g(4)→g(3)→g(2)→g(1)→g(0)`까지 먼저 내려간 뒤, `g(0)`부터 복귀(스택 pop)하며 `0`, `1`, `2`, `3`, `4`를 역순 출력. |
| **1.21** | `h(4)` | `420024` | 호출 전·후 **양쪽에서 출력**하며 2씩 감소: 내려가며 `4`→`2`→`0` 출력, `h(0)`은 `0 > 0` 거짓이라 바로 자기 4행의 `0` 출력, 복귀하며 `2`→`4` 출력. |
| **1.22** | `h(4)` | `1234` | 출력문이 `if (N > 0)` 블록 **안**에 있음! `h(0)`은 조건이 거짓이라 아무것도 출력하지 않고 반환, 복귀하며 `h(1)`→`h(4)`가 `1`, `2`, `3`, `4` 출력. |
| **1.23** | `abc(78)` | `*******1001110` | `78 → 39 → 19 → 9 → 4 → 2 → 1` 총 **7회** 호출되며 진입할 때마다 `*`을 출력(`*` 7개). 복귀하면서 각 단계의 `N % 2` 나머지(`1, 0, 0, 1, 1, 1, 0`)를 출력하므로 78의 2진수 `1001110`이 이어진다. |
| **1.24** | `test("110100111", 4)` | `26` | 문자열의 인덱스 `0..4` 부분(`"11010"`)을 **2진수 정수로 변환**한다. `test(s, -1)=0` → `idx 0('1'): 1+2·0=1` → `idx 1('1'): 1+2·1=3` → `idx 2('0'): 2·3=6` → `idx 3('1'): 1+2·6=13` → `idx 4('0'): 2·13=26`. |
| **1.25** | `t(N)` | 양의 정수 `N`의 **2진수 출력** | `N > 0`인 동안 `N/2`를 재귀 호출해 2로 나눈 나머지를 스택에 쌓았다가 복귀 시 역순(MSB → LSB)으로 출력하므로 10진수 `N`의 2진 표현을 출력한다. |

---

## 3. 프로그래밍 과제 4문항 — 제출 코드 리뷰 & 리팩터링

### 문제 1) 하노이 탑 (`1.HanoiTower`)

- **원본 제출 코드**: [1.HanoiTower/Main.java](1.HanoiTower/Main.java)
- **리팩터링 코드**: [refactored/1.HanoiTower/Main.java](refactored/1.HanoiTower/Main.java)
- **코드 리뷰 & 개선 포인트**:
  1. ❌ `public static StringBuilder moveRoute`, `public static int moveCount`: `public` 전역 상태는 캡슐화 위반(0-9)이며, `hanoi()`를 두 번 호출하면 이전 결과가 누적되는 부작용이 생긴다.
  2. ✅ `StringBuilder`를 매개변수로 전달하고 이동 횟수 `int`를 반환하는 **무상태(stateless) `private static` 메소드**로 개선하고, `diskCount <= 0` 방어 분기를 추가했다.
- **알고리즘 감상 핵심 (공통피드백 1-1)**:
  - 하노이 탑은 문제 본질상 $2^n - 1$회 이동이 최소이므로 $O(2^n)$보다 빠른 알고리즘이 존재하지 않는다.
  - 반복문으로 구현하려면 직접 스택을 만들어야 해 코드가 길어지지만, 재귀로 작성하면 호출 스택을 자연스럽게 활용하면서도 5줄 내외의 압도적인 가독성을 얻을 수 있어 **재귀가 "보약"이 되는 대표 사례**이다.

### 문제 2) 피보나치 수열 — 반복 vs 재귀 (`2.FibonacciSequence`)

- **원본 제출 코드**: [2.FibonacciSequence/Main.java](2.FibonacciSequence/Main.java)
- **리팩터링 코드**: [refactored/2.FibonacciSequence/Main.java](refactored/2.FibonacciSequence/Main.java)
- **코드 리뷰 & 개선 포인트**:
  1. ⚠ **요구사항 정의 불일치 수정**: 과제 명세는 `val_0 = 1, val_1 = 1` (`1, 1, 2, 3, 5, 8, ...`)인데, 원본 제출 코드는 `if (n <= 1) return n;` (`0, 1, 1, 2, 3, 5, ...`)으로 1항씩 어긋나 있었다 → `if (n <= 1) return 1;`과 `prevPrev = 1, prev = 1`로 정확히 수정.
  2. ❌ 변수명 `num1, num2, sum` → ✅ 역할이 명확한 **`prevPrev, prev, current`**로 개선(공통피드백 0-10), 메소드명도 `getFibonacciIter`, `getFibonacciRec`로 동사형 통일.
- **속도 비교 & 50번째 값이 이상하게 나오는 이유 (공통피드백 2-1)**:
  - **시간 복잡도**: 반복문은 **$O(n)$**, 단순 재귀는 동일 부분 문제 중복 계산으로 **$O(2^n)$**.
    - $n = 10, 20, 30$에서는 차이가 작아 보이지만, $n = 40$에서 재귀는 수 초, $n = 50$에서는 약 $2^{50} \approx 10^{15}$회 호출이 필요해 사실상 종료되지 않는다(반복문은 수 마이크로초 만에 즉시 완료).
  - **50번째 값이 이상하게 나오는 이유 (오버플로우)**:
    - ⚠ 재귀의 `StackOverflowError` 때문이 아니다(호출 깊이는 최대 $n=50$이라 스택 오버플로우는 나지 않고 시간만 폭증).
    - `val_50 = 20,365,011,074` (0-기반 $F_{50} = 12,586,269,025$)는 32비트 부호 있는 정수 **`int`의 최댓값(`2,147,483,647`)을 초과**해 **정수 오버플로우(Integer Overflow)**가 발생하여 음수 등 엉뚱한 값이 나온다.
    - 64비트 `long`(최대 약 $9.22 \times 10^{18}$)을 쓰면 $n=50$은 정확히 계산되지만 역시 91~92번째 부근에서 오버플로우가 발생하며, 임의 정밀도가 필요하면 `java.math.BigInteger`를 사용해야 한다.

### 문제 3) 4×4 행렬 회전 · 전치 (`3.Matrix`) — ★ 개인 피드백 반영

- **원본 제출 코드**: [3.Matrix/MyMatrix.java](3.Matrix/MyMatrix.java), [3.Matrix/Main.java](3.Matrix/Main.java)
- **리팩터링 코드**: [refactored/3.Matrix/MyMatrix.java](refactored/3.Matrix/MyMatrix.java), [refactored/3.Matrix/Main.java](refactored/3.Matrix/Main.java)
- **제출 코드 리뷰 (잘한 점 vs 개인·공통 피드백 개선점)**:
  - ✅ **잘한 점**: `private` 필드 + `rows`/`cols` 크기 멤버 포함(공통피드백 3-1, 0-9), `rand.nextInt(999) + 1`로 `1~999` 정확 구현(3-3), `\t` 대신 `printf("%3d ")` 고정 폭 출력(0-8)과 가로 나란히 출력 도전과제 완성.
  - ❌ **개선점 (개인 피드백 → 공통피드백 3-2)**:
    - 원본 코드는 생성자 `MyMatrix(int rows, int cols)`에서 무조건 랜덤값을 채우고, 회전/전치 결과 생성을 위해 **얕은 복사 전용 `private MyMatrix(int[][] data, int rows, int cols)`**를 따로 두었다.
    - 이는 *"같은 클래스 내 메소드에서 `this` 외의 다른 객체 `result.matrix`에도 접근할 수 있다"*는 점을 활용하지 못한 설계이며, 얕은 복사 생성자 패턴은 외부 배열 참조 공유 버그로 이어지기 쉽다.
    - 또한 `MyMatrix result = new MyMatrix(size); int[][] newData = ...; result.matrix = newData;`처럼 배열을 두 번 생성하면 첫 배열이 곧바로 GC 대상이 되어 메모리 · 시간 낭비가 더 심각하다.
  - ✅ **리팩터링 설계**:
    1. `MyMatrix(int rowSize, int colSize)`는 **빈 2차원 배열 할당만** 담당 (`final` 필드로 크기 불변성 보장).
    2. 랜덤 채우기는 **`randInit(int minValue, int maxValue)` 메소드로 분리** (`Random`은 지역 변수 — 공통피드백 0-2).
    3. `rightRotate()`, `leftRotate()`, `transpose()`는 `MyMatrix result = new MyMatrix(colSize, rowSize);`를 생성한 뒤 `result.matrix[...][...] = matrix[row][col];`로 직접 채워 반환! (얕은 복사 없음, 중복 할당 없음, 원본 행렬 불변!)
    4. `Main.java`의 `1`, `999`, `4`는 모두 `final int` 상수로 선언(0-4).

### 문제 4) 정렬된 두 배열 병합 (`4.MergeArray`)

- **원본 제출 코드**: [4.MergeArray/Main.java](4.MergeArray/Main.java)
- **리팩터링 코드**: [refactored/4.MergeArray/Main.java](refactored/4.MergeArray/Main.java)
- **제출 코드 리뷰 & 개선 포인트**:
  - ✅ **잘한 점**: `while (i < arr1.size() && j < arr2.size())` 후 남은 원소 별도 복사 구조(공통피드백 4-1 모범 구조!), `size` 동적 프롬프트 출력(0-7), 공백 구분 출력(4-3), 오름차순 위반 시 재입력(4-4).
  - ✅ **리팩터링 개선점**:
    1. `readArrayList`에서 `sc.next()`와 `continue`를 쓰던 방식을 **`sc.nextLine()` 줄 단위 입력 + `tryParseIntegers()` + `isAscendingOrder()`**로 분리하고 `if - else if - else` 구조로 개선(공통피드백 0-1, 0-5, 4-4 — `1 2 5 4 7` 입력 시 `7`이 버퍼에 남거나 토큰 개수가 모자랄 때 꼬이는 문제 원천 차단).
    2. `Main.java`의 `5`, `10`을 `final int ARRAY_SIZE = 5;`, `final int MERGED_SIZE = ARRAY_SIZE * 2;` 상수로 선언(0-4).
    3. `mergeArrayList` 변수명을 `i, j` 대신 `arr1Idx, arr2Idx`, 결과 리스트명을 `mergedArray`로 명확화(0-10, 4-1).

#### ★ `mergeArrayList()` 단계 수 분석 및 Big-O 증명 (공통피드백 4-2)

두 배열 `arr1`, `arr2`의 크기를 각각 $m$, $k$라 하고 전체 원소 수를 $N = m + k$라 하자.

```java
01 ArrayList<Integer> mergedArray = new ArrayList<>(totalSize);
02 int arr1Idx = 0;
03 int arr2Idx = 0;
04 int arr1Size = arr1.size();
05 int arr2Size = arr2.size();
06 while (arr1Idx < arr1Size && arr2Idx < arr2Size) {
07     if (arr1.get(arr1Idx) <= arr2.get(arr2Idx))
08         mergedArray.add(arr1.get(arr1Idx++));
09     else
10         mergedArray.add(arr2.get(arr2Idx++));
11 }
12 for (; arr1Idx < arr1Size; arr1Idx++)
13     mergedArray.add(arr1.get(arr1Idx));
14 for (; arr2Idx < arr2Size; arr2Idx++)
15     mergedArray.add(arr2.get(arr2Idx));
16 return mergedArray;
```

- `06`행 `while` 본문이 실행될 때마다 `arr1Idx` 또는 `arr2Idx` 중 **정확히 하나가 1 증가**한다. `while` 본문이 $t$회 실행되었다면($\min(m, k) \le t \le N - 1$), 남은 원소는 총 $N - t$개이다.

| 행 | s/e | 빈도 | 단계 수 |
|:-:|:-:|:-:|:-:|
| 01~05 | 1 | 각 1회 (5줄) | $5$ |
| 06 | 1 | $t + 1$ *(탈출 검사 1회 포함)* | $t + 1$ |
| 07 | 1 | $t$ | $t$ |
| 08 또는 10 | 1 | $t$ *(둘 중 하나만 실행)* | $t$ |
| 12 + 14 | 1 | $(N - t) + 2$ *(두 `for`문 탈출 검사 각 1회)* | $N - t + 2$ |
| 13 + 15 | 1 | $N - t$ | $N - t$ |
| 16 | 1 | $1$ | $1$ |
| **총 단계 수** | | $5 + (t+1) + t + t + (N-t+2) + (N-t) + 1$ | **$2N + t + 9$** |

- 최악의 경우 $t = N - 1$ (두 배열이 번갈아 소진될 때)이므로:
  $$T_{\text{worst}}(N) = 2N + (N - 1) + 9 = 3N + 8$$
- **Big-O 증명**: $f(N) = 3N + 8$, $g(N) = N$에 대해 **$c = 4, \; n_0 = 8$** (또는 $c = 11, \; n_0 = 1$)을 택하면 모든 $N \ge n_0$에서 $3N + 8 \le c \cdot N$이 성립한다.
  - 검산 ($c=4, N=8$): $3(8) + 8 = 32 \le 4(8) = 32$.
  - 따라서 `mergeArrayList()`의 시간 복잡도는 **$O(N)$** (단순 이어 붙여 정렬하는 $O(N^2)$ 대비 선형 시간)이다.

---

[🏠 자료구조](../../README.md) · [📖 1주차 학습 가이드](../../week01-intro/README.md) · **📮 과제 1**
