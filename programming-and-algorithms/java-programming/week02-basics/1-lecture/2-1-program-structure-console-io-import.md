# 2-1. 변수와 자료형 1: 프로그램 구성 · 콘솔 입출력 · import

[🏠 2주차 학습 가이드](../README.md) · 다음: [2-2. 변수와 자료형 2: 변수와 자료형 ▶](2-2-variables-and-data-types.md)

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
- 💡 `System.in`의 타입인 `InputStream`은 **바이트 단위 입력 스트림**의 최상위 클래스이다. 융합프로젝트 [6-3 자바 IO 스트림](../../../../computer-systems/convergence-project/week06-socket-overview/6-3-java-io-streams.md#2-바이트-스트림과-문자-스트림-기반-스트림과-보조-스트림)에서 바이트를 읽는 **기반 스트림**에 편리한 기능을 주는 **보조 스트림**을 사슬처럼 연결해 쓴다고 배운다. `new Scanner(System.in)`도 로우 레벨 스트림을 하이 레벨 객체로 감싸는 같은 발상이다. 소켓에서 받은 `InputStream`도 똑같이 감싸서 쓴다.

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
