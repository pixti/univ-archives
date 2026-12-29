# 2-1. 변수와 자료형 1: 프로그램 구성 · 콘솔 입출력 · import

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2주차 학습 가이드: 자바 기초](../README.md) · 다음: [2-2. 변수와 자료형 2: 변수와 자료형 ▶](2-2-variables-and-data-types.md)

> 관련 코드: [`code/ProgramBasic.java`](code/ProgramBasic.java), [`3-practice/variables/Literal.java`](../3-practice/variables/Literal.java)

---

## 1. 프로그램 및 클래스 구성: 메인 메소드

이클립스에서 `ProgramBasic` 클래스를 만들면 아래 코드가 자동으로 생성된다.

```java
public class ProgramBasic {
    public static void main(String[] args) {
        // 이 부분은 한 줄짜리 주석
        /* 이 부분은
           여러 줄짜리
           주석 */
    }
}
```

- 프로그램을 이루는 클래스 중 **적어도 하나**는 `main` 메소드를 제공해야 한다.

```java
public static void main(String[] args)
```

| 키워드 | 의미 |
|---|---|
| `public` | 외부(JVM)에서 호출할 수 있다. |
| `static` | 객체를 만들지 않고 호출할 수 있다. |
| `void` | 돌려주는 값이 없다. |
| `String[] args` | 실행 파일명과 함께 주어지는 인라인 인수(명령행 인수)를 받아서 쓸 수 있게 한다. |

```bash
java Hello2030 aaa bbb    # args[0] = "aaa", args[1] = "bbb"
```

> ⚠ **주의:** main의 반환형은 반드시 **`void`** 이다. C처럼 `int main`으로 쓰면 컴파일은 되지만 JVM이 시작점으로 인식하지 못해 실행되지 않는다(`Main method not found`).

> 💡 **참고: JDK 25의 인스턴스 main 메소드 (JEP 512)**
> JDK 25부터는 `static`이나 `public`이 없는 `void main()`도 실행된다. JVM이 객체를 먼저 만든 뒤 main을 호출한다. 그러나 수업과 시험의 기준은 **`public static void main(String[] args)`** 이다. 퀴즈에서도 "main에 static이 빠졌다"를 오류로 답한다. → [`2-quiz/VariableQuiz.java`](../2-quiz/VariableQuiz.java) 5번

### 블록과 들여쓰기: 자바와 파이썬의 차이

| 언어 | 명령어의 레벨(Scope) 구분 | 들여쓰기 |
|---|---|---|
| 파이썬 | 들여쓰기 | 문법이다. 규칙이 매우 엄격하다. |
| 자바 | 중괄호 `{ }` | 문법적으로 강제되지 않는다. 개발자 사이의 **가독성**을 위해서만 쓴다. |

---

## 2. 콘솔 출력

- 콘솔 출력은 `System.out` 필드에 저장된 객체가 담당한다.
- `java.lang.System`의 `out` 필드는 `java.io.PrintStream` 클래스로 만든 객체이다. 이 객체에 저장된 내용을 출력하는 구조이다.
- `out.필드명` 또는 `out.메소드명` 형태로 사용한다.

| 메소드 | 동작 | C++ 비유 |
|---|---|---|
| `print` | 문자열을 출력하고 줄을 바꾸지 않는다. | `cout << ...` |
| `println` | 문자열을 출력하고 줄을 바꾼다. | `cout << ... << endl` |

두 메소드 모두 출력할 내용을 인수로 받는다.

```java
// "Hello, Java!" 출력 후 줄바꿈 (패키지 이름까지 붙인 풀네임으로 호출)
java.lang.System.out.println("Hello, Java!");
```

### 서식 지정 출력: printf

수업에서는 서식 지정자를 쓰는 `printf`도 소개하였다.

```java
System.out.printf("%s, %d, %.1f, %.2f\n", name, age, height, weight);
```

| 서식 지정자 | 의미 |
|---|---|
| `%s` | 문자열 |
| `%d` | 10진 정수 |
| `%f` | 실수. 기본은 소수점 아래 6자리이다. `%.1f`는 1자리, `%.2f`는 2자리로 출력한다. |

- `printf`는 `println`과 달리 자동으로 줄을 바꾸지 않는다. `\n`(또는 `%n`)을 직접 넣어야 한다.
- 한글 윈도우 폰트에서는 `\`가 `₩`로 보이지만 같은 문자이다.
- 예제: [`3-practice/variables/PersonInfo.java`](../3-practice/variables/PersonInfo.java)

---

## 3. 콘솔 입력

- 콘솔 입력은 `System.in` 필드에 저장된 객체가 담당한다.
- 그러나 이 객체는 기본 자료형 단위로 입력받는 기능을 제공하지 않는다.
- 그래서 `System.in`을 이용해 더 편한 입력 기능을 제공하는 **`java.util.Scanner`** 클래스를 사용한다.

```java
// Scanner를 이용한 콘솔 입력
Scanner sc = new Scanner(System.in);
int i = sc.nextInt();   // int형 읽기
```

| 메소드 | 읽는 값 |
|---|---|
| `next()` | String (공백 전까지 한 단어) |
| `nextInt()` | int |
| `nextBoolean()` | boolean |
| `nextByte()` | byte |
| `nextDouble()` | double |
| `nextFloat()` | float |
| `nextLine()` | 한 줄 전체 |

![next · nextLine · nextInt가 읽는 범위](images/scanner-tokens.svg)

- 입력받을 값의 자료형에 맞는 메소드를 써야 한다. 예를 들어 `double db = sc.next();`는 에러이다. `next()`는 String을 반환하므로 `sc.nextDouble()`을 써야 한다.

### 입력의 2단계 구조

```mermaid
flowchart LR
    K["⌨️ 키보드"] -->|바이트| IN["System.in<br/>(InputStream, 로우 레벨)"]
    IN -->|"new Scanner(System.in)"| SC["Scanner<br/>(하이 레벨)"]
    SC -->|"nextInt() · nextDouble() · next() ..."| V["int · double · String 변수"]
```

| 단계 | 객체 | 설명 |
|---|---|---|
| 로우 레벨(Low-level) | `System.in` | 타입은 `java.io.InputStream`이다. 콘솔 입력을 가장 원초적인 형태인 **1바이트씩**만 읽을 수 있어 직접 쓰기에는 매우 불편하다. |
| 하이 레벨(High-level) | `Scanner` | 로우 레벨 객체 `System.in`을 매개변수로 넘겨받아, 입력을 문자열·실수 등 다루기 쉬운 형태로 변환해 준다. |

- 그래서 스캐너를 만들 때 `System.in`을 반드시 넘겨야 한다. `new Scanner()`처럼 비워 두면 에러가 난다.
- Scanner의 메소드를 호출해도 최종적으로는 `System.in`을 통해 로우 레벨에서 읽는다.
- 💡 `System.in`의 타입인 `InputStream`은 **바이트 단위 입력 스트림**의 최상위 클래스이다. 융합프로젝트 [6-3 자바 IO 스트림](../../../../computer-engineering/convergence-project/week06-socket-overview/6-3-java-io-streams.md#2-바이트-스트림과-문자-스트림-기반-스트림과-보조-스트림)에서 바이트를 읽는 **기반 스트림**에 편리한 기능을 주는 **보조 스트림**을 사슬처럼 연결해 쓴다고 배운다. `new Scanner(System.in)`도 로우 레벨 스트림을 하이 레벨 객체로 감싸는 같은 발상이다. 소켓에서 받은 `InputStream`도 똑같이 감싸서 쓴다.

### Scanner 닫기

Scanner 객체는 시스템 리소스(자원)를 잡고 있다. 다 쓴 뒤에는 `close()`를 호출해 자원을 돌려준다.

```java
Scanner sc = new Scanner(System.in);
int i = sc.nextInt();
// ...
sc.close();   // 사용 후 꼭 닫아 자원을 환원!
```

- 스캐너는 프로그램 안에서 **한 번만 생성**하고 재사용하는 것이 좋다. 같은 이름으로 다시 선언하면 중복 선언 에러도 난다.
- 메모리와 자원 낭비를 막기 위해 다 쓴 뒤 `sc.close();`로 닫는다.

> ⚠ **주의:** 닫은 뒤에는 그 스캐너를 다시 쓸 수 없다. `close()`를 먼저 호출한 다음 `nextInt()`를 부르면 `IllegalStateException`이 발생한다(과제 Test1의 오류 중 하나). → [`4-assignment/variables/Test1.java`](../4-assignment/variables/Test1.java)

---

## 4. import 문의 필요성

`import`를 쓰면 클래스의 풀네임을 한 번만 쓰면 된다.

```java
import java.lang.System;
// ...
System.out.println("Hello, Java!");     // java.lang.System 대신 System 만 써도 된다
// ...
System.out.println("Bye, Java!");
```

- **`java.lang` 패키지에 있는 모든 클래스는 자동으로 import된다.** 그래서 위 예제의 `import java.lang.System;`은 생략할 수 있다. `String`, `Math`, `Integer`, `System` 등이 여기에 속한다.
- 다른 패키지의 클래스를 쓸 때는 import를 반드시 적어야 한다.

```java
import java.util.Random;
import java.util.Date;
// ...
import java.util.*;
/* 같은 패키지에서 쓰는 클래스가 한두 개가 아니면
   위처럼 .* 를 사용해 패키지 전체를 import 하는 것이 좋다 */
```

### import 문의 역할

- 자바 컴파일러는 기본 패키지(`java.lang`) 밖에 있는 클래스나 유틸리티의 위치를 스스로 알지 못한다.
- 이미 정의된 클래스라도 `import java.util.Scanner;`처럼 명시해야 컴파일러가 "이 클래스를 가져와서 쓴다"고 해석할 수 있다.
- import하지 않으면 자바는 Scanner 클래스 정의를 알 수 없어 사용할 수 없다. 이클립스에서는 `Scanner cannot be resolved to a type` 에러가 난다.

- 패키지를 직접 만들어 클래스를 묶고, `-d` 옵션으로 패키지 폴더 구조대로 컴파일하는 방법은 [7-6 패키지](../../week07-classes/1-lecture/7-6-packages.md)에서 다룬다.

---

## 5. Python import 문과의 차이점

| 언어 | import의 의미 |
|---|---|
| Python | 객체를 프로그램 **네임스페이스로 가져온다**. import 없이는 쓸 수 없다. |
| Java | 전체 이름을 쓰지 않고도 참조할 수 있게 하여 **타이핑을 줄여줄 뿐**이다. import 문 없이도 풀네임으로 클래스를 쓸 수 있다. |

```java
// In Java
java.util.ArrayList ob = new java.util.ArrayList();     // import 없이 풀네임 사용

import java.util.ArrayList;
ArrayList ob = new ArrayList();                          // import 후 짧은 이름 사용
```

```python
# In Python
import os.path        # 사용 시 os.path 로 사용
from os import path   # 사용 시 path 로 사용
```

---

## 더 알아보기: 프로그램이 실행되기까지와 출력 · 입력의 원리

### main 메소드 선언의 각 단어

| 단어 | 뜻 | 빠지면 |
|---|---|---|
| `public` | 어디서나 호출할 수 있다. JVM이 클래스 밖에서 호출해야 하므로 필요하다. | 수업 기준(JDK 24 이전)에서는 시작점으로 인정되지 않는다. |
| `static` | 객체를 만들지 않고 **클래스 이름으로** 호출한다. 프로그램 시작 시점에는 아직 객체가 없다. | 수업 기준에서는 오류. JDK 25는 객체를 만들어 대신 호출해 준다(위 💡 JEP 512). |
| `void` | 돌려주는 값이 없다. 프로그램의 종료 상태는 `System.exit(n)`으로 따로 정한다. | |
| `main` | JVM이 찾는 **약속된 이름**이다. 대소문자도 정확히 맞아야 한다. | |
| `String[] args` | 명령행 인수가 문자열 배열로 들어온다([7-4](../../week07-classes/1-lecture/7-4-argument-passing-command-line-arguments.md#4-명령행-인수)). | |

### 출력 메소드 세 가지

| 메소드 | 줄바꿈 | 형식 지정 | 예 |
|---|---|---|---|
| `print(값)` | 하지 않음 | 없음 | `print("A")` |
| `println(값)` | 출력 후 줄바꿈 | 없음 | `println("A")` |
| `printf(형식, 값...)` | 형식에 `%n`이 있을 때만 | 있음 | `printf("%d%n", 3)` |

`printf`의 형식 지정자는 `%[플래그][폭][.정밀도]변환문자` 구조이다.

| 변환 문자 | 대상 | 예 → 출력 |
|---|---|---|
| `%d` | 정수 (10진) | `printf("%d", 7)` → `7` |
| `%x` / `%o` | 정수 (16진 / 8진) | `%x`, 255 → `ff` / `%o`, 8 → `10` |
| `%f` | 실수 (기본 소수 6자리) | `%.2f`, 3.14159 → `3.14` |
| `%e` | 실수 (지수 표기) | `%e`, 1234.5 → `1.234500e+03` |
| `%s` | 문자열 (어떤 값이든) | `%s`, "ab" → `ab` |
| `%c` | 문자 | `%c`, 'Z' → `Z` |
| `%b` | 논리값 | `%b`, true → `true` |
| `%n` | 줄바꿈 (운영체제에 맞게) | |
| `%%` | `%` 문자 자체 | |

| 플래그 · 폭 | 뜻 | 예 → 출력 (공백은 `␣`) |
|---|---|---|
| `%5d` | 5칸, 오른쪽 정렬 | `␣␣␣42` |
| `%-5d` | 5칸, 왼쪽 정렬 | `42␣␣␣` |
| `%05d` | 5칸, 빈칸을 0으로 | `00042` |
| `%,d` | 세 자리마다 쉼표 | `1,234,567` |
| `%8.3f` | 전체 8칸, 소수 3자리 | `␣␣␣3.142` |

- 폭보다 값이 길면 잘리지 않고 그대로 다 출력된다.
- 형식 지정자와 값의 개수 · 종류가 맞지 않으면 실행 중 예외가 난다. 예: `printf("%d", 3.5)` → `IllegalFormatConversionException`

### Scanner가 입력을 읽는 원리

키보드로 친 내용은 엔터를 누르는 순간 **입력 버퍼**에 한 줄 통째로 들어간다. `Scanner`는 이 버퍼에서 공백 · 탭 · 줄바꿈을 **구분자**로 삼아 **토큰** 단위로 잘라 읽는다.

- `nextInt()`, `nextDouble()`, `next()`는 앞의 구분자를 건너뛰고 토큰 하나만 읽는다. 뒤의 줄바꿈은 버퍼에 **남긴다**.
- `nextLine()`은 현재 위치부터 줄바꿈까지 읽고, 줄바꿈은 버린다. 그래서 `nextInt()` 바로 뒤의 `nextLine()`은 남은 줄바꿈만 읽어 **빈 문자열**을 돌려준다([13-3](../../week13-file-io/1-lecture/13-3-scanner.md#5-실습-scanner를-사용하면서-범하기-쉬운-오류)).
- 한 줄에 `10 20 30`을 입력하고 `nextInt()`를 세 번 부르면 세 값을 차례로 읽는다. 엔터를 세 번 칠 필요가 없다.
- 기대한 형식이 아닌 토큰(`abc`를 `nextInt()`로)을 만나면 `InputMismatchException`이 난다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오. 칸을 알 수 있도록 공백을 `␣`로 표시하시오.

```java
System.out.printf("[%5d|%-5d|%.2f]%n", 42, 42, 3.14159);
```

<details><summary>풀이</summary>

`[␣␣␣42|42␣␣␣|3.14]`

- `%5d`: 5칸에 오른쪽 정렬, `%-5d`: 5칸에 왼쪽 정렬, `%.2f`: 소수점 아래 2자리(반올림), `%n`: 줄바꿈

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
System.out.print("A");
System.out.println("B");
System.out.print("C");
System.out.println();
System.out.println("D");
```

<details><summary>풀이</summary>

```text
AB
C
D
```

`print`는 줄을 바꾸지 않고, `println`은 출력한 뒤 줄을 바꾼다. 인자 없는 `println()`은 줄바꿈만 한다.

</details>

**03.** 자바 프로그램의 시작점이 되는 메소드의 선언을 정확히 쓰고, `static`이 필요한 이유를 쓰시오.

<details><summary>풀이</summary>

`public static void main(String[] args)`

프로그램이 시작할 때는 아직 객체가 없으므로, 객체를 만들지 않고 클래스 이름으로 바로 호출할 수 있도록 `static`이어야 한다.

</details>

**04.** `import java.util.Scanner;`를 빼고 `Scanner sc = new Scanner(System.in);`을 쓰면 어떻게 되는지 쓰고, `import` 없이 쓰는 방법을 쓰시오.

<details><summary>풀이</summary>

`cannot find symbol` 컴파일 오류가 난다. `java.util.Scanner sc = new java.util.Scanner(System.in);`처럼 패키지 이름까지 붙인 전체 이름으로 쓰면 `import` 없이도 된다. `System`, `String`이 있는 `java.lang` 패키지는 자동으로 import된다.

</details>

**05.** 정수 두 개를 입력받아 합과 곱을 `합 = 7, 곱 = 12` 형식으로 출력하는 프로그램을 작성하시오.

<details><summary>풀이</summary>

```java
import java.util.Scanner;

public class SumProduct {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int a = sc.nextInt();
        int b = sc.nextInt();
        System.out.println("합 = " + (a + b) + ", 곱 = " + (a * b));
        sc.close();
    }
}
```

`"합 = " + a + b`로 쓰면 문자열 연결이 왼쪽부터 일어나 `34`처럼 붙으므로 `(a + b)`로 괄호를 친다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오. 공백은 `␣`로 표시하시오.

```java
System.out.printf("%d|%5.1f|%-4s|%c|%b%n", 7, 3.14159, "ab", 'Z', true);
System.out.printf("%,d|%x|%o|%08.3f%n", 1234567, 255, 8, -3.14159);
```

<details><summary>풀이</summary>

```text
7|␣␣3.1|ab␣␣|Z|true
1,234,567|ff|10|-003.142
```

`%08.3f`는 부호를 포함해 전체 8칸이고, 빈칸은 부호 뒤에 0으로 채운다.

</details>

**07.** 다음 중 `printf`에서 실행 중 예외가 나는 것을 모두 고르시오.

1. `printf("%d", 3.5)`
2. `printf("%f", 3)`
3. `printf("%s", 3.5)`
4. `printf("%.2f", 3.0)`

<details><summary>풀이</summary>

1, 2 — `%d`에는 정수, `%f`에는 실수만 넣을 수 있다(`IllegalFormatConversionException`). `%s`는 어떤 값이든 문자열로 바꿔 출력한다.

</details>

**08.** 키보드로 `10 20` 엔터 `30` 엔터를 입력했을 때 다음 코드의 출력을 쓰시오.

```java
Scanner sc = new Scanner(System.in);
int a = sc.nextInt();
int b = sc.nextInt();
String rest = sc.nextLine();
int c = sc.nextInt();
System.out.println(a + b + c + "[" + rest + "]");
```

<details><summary>풀이</summary>

`60[]` — `nextInt()`는 공백과 줄바꿈을 구분자로 보므로 한 줄의 두 값을 차례로 읽는다. `nextLine()`은 `20` 뒤에 남은 줄바꿈만 읽어 빈 문자열이다.

</details>

**09.** `main` 메소드를 `public void main(String[] args)`처럼 `static` 없이 쓰면 왜 문제가 되는지 쓰시오.

<details><summary>풀이</summary>

프로그램이 시작할 때는 아직 객체가 하나도 없다. `static`이 아니면 객체를 만들어야 호출할 수 있으므로, 수업 기준(JDK 24 이전)에서는 시작점으로 쓸 수 없다. 그래서 `main`은 객체 없이 클래스 이름으로 호출되는 `static`이어야 한다. (JDK 25부터는 JVM이 객체를 만들어 인스턴스 `main`도 실행해 주지만, 시험은 수업 기준으로 답한다.)

</details>

**10.** 이름(공백 포함 가능)과 나이를 입력받아 `홍길동님(20세) 환영합니다`를 출력하는 프로그램을 작성하시오. 나이를 먼저 입력받는다.

<details><summary>풀이</summary>

```java
Scanner sc = new Scanner(System.in);
System.out.print("나이 : ");
int age = sc.nextInt();
sc.nextLine();                         // 남은 줄바꿈 비우기
System.out.print("이름 : ");
String name = sc.nextLine();           // 공백이 있으므로 nextLine
System.out.printf("%s님(%d세) 환영합니다%n", name, age);
```

</details>

---

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2주차 학습 가이드: 자바 기초](../README.md) · 다음: [2-2. 변수와 자료형 2: 변수와 자료형 ▶](2-2-variables-and-data-types.md)
