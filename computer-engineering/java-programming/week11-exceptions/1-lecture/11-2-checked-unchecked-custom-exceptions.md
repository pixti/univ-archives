# 11-2. 예외처리 2: checked 예외 · unchecked 예외 · 사용자 정의 예외

[🏠 11주차 학습 가이드](../README.md) · **[📖 강의 노트](11-1-exception-handling-basics-order.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 11-1. 예외처리 1: 기본 예외 처리 · 예외 처리 순서](11-1-exception-handling-basics-order.md) · 다음: [11주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/CheckedExceptionDemo.java`](code/CheckedExceptionDemo.java), [`code/UncheckedExceptionTest.java`](code/UncheckedExceptionTest.java), [`code/UserDefinedExceptionTest.java`](code/UserDefinedExceptionTest.java), [`code/UserExceptionTest.java`](code/UserExceptionTest.java), [`2-quiz/ExceptionQuiz.java`](../2-quiz/ExceptionQuiz.java), [`3-practice/exceptions/`](../3-practice/exceptions), [`4-assignment/exceptions/`](../4-assignment/exceptions)

**목차**

1. checked 예외
2. unchecked 예외
3. checked vs unchecked 정리
4. 사용자 정의 예외
5. throw와 throws
6. [실습] 사용자 정의 예외

---

## 1. checked 예외

- checked 예외와 unchecked 예외가 있다.
- **checked는 컴파일 시 검사**하고, unchecked는 검사하지 않는다는 차이점이 있다.

```java
import java.io.FileInputStream;
public class ExceptionDemo {   // 컴파일시 다음과 같은 에러가 발생
    public static void main(String[] args) {
        FileInputStream fis = null;                  // FileNotFoundException
        fis = new FileInputStream("C:/test.txt");

        int c;
        while ((c = fis.read()) != -1)              // IOException
        {
            System.out.print((char) c);
        }
        fis.close();                                // IOException
    }
}
```

```
error: unreported exception FileNotFoundException; must be caught or declared to be thrown
error: unreported exception IOException; must be caught or declared to be thrown
```

위의 코드를 다음과 같이 처리한다.

```java
import java.io.*;
public class ExceptionDemo {
    public static void main(String[] args) {
        try {
            FileInputStream fis = null;
            fis = new FileInputStream("C:/test.txt");
            int c;
            while ((c = fis.read()) != -1)
                System.out.print((char) c);

            fis.close();
        }
        catch (FileNotFoundException e) {
            System.out.println("The specified file is not present at the given path");
        }
        catch (IOException e) {
            System.out.println("I/O error occurred: " + e);
        }
    }
}
```

```
The specified file is not present at the given path        ← C:/test.txt 가 없을 때
```

→ [`code/CheckedExceptionDemo.java`](code/CheckedExceptionDemo.java)

- `FileInputStream`은 파일을 1바이트씩 읽는 클래스다(13강 파일 입출력, 융합프로젝트 [6-3 바이트 스트림](../../../../computer-engineering/convergence-project/week06-socket-overview/6-3-java-io-streams.md#4-바이트-스트림)). `read()`는 읽은 바이트를 `int`로 돌려주고, 파일 끝이면 `-1`을 돌려준다.
- ⚠ **주의:** `FileNotFoundException`은 `IOException`의 **자식**이다. 그래서 `catch (IOException e)`를 먼저 쓰면 `FileNotFoundException`의 `catch`에 도달할 수 없어 컴파일 오류가 난다(`exception FileNotFoundException has already been caught`).
- 강의 코드는 `fis.close()`를 `try` 안에 두었다. 읽다가 예외가 나면 `close()`가 건너뛰어지므로, 원래는 `finally`에서 닫거나 Java 7의 **try-with-resources**를 쓰는 것이 안전하다.
  ```java
  try (FileInputStream fis = new FileInputStream("C:/test.txt")) { ... }   // 블록이 끝나면 자동으로 close()
  ```

---

## 2. unchecked 예외

- 예외를 발생할 수 있지만, 별도의 예외 처리를 하지 않은 경우에도 **컴파일 오류를 유발하지 않는** 예외다.
- 모든 unchecked 예외는 **`RuntimeException` 클래스를 상속**한다.
- divide-by-zero에 의해 발생하는 `ArithmeticException`이 대표적이다.

```java
public class Example {
    public static void main(String args[])
    {
        int n1 = 3;
        int n2 = 0;

        int r = n1 / n2;   // 예외가 발생하지만 컴파일 오류없이 컴파일 됨
        System.out.println(r);
    }
}
```

```
Exception in thread "main" java.lang.ArithmeticException: / by zero
```

- unchecked 예외 처리는 **전적으로 프로그래머에게 달려 있다.**

```java
public class Example {
    public static void main(String args[])
    {
        try {
            String arr[] = {"a", "b", "c", "d", "e"};
            System.out.println(arr[6]);   // 예외발생
        }
        catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("배열 인덱스 범위를 벗어나 접근했습니다");
        }
    }
}
```

```java
public class Example {
    public static void main(String args[]) {
        try {
            int n = Integer.parseInt("XYZ");   // 예외발생
            System.out.println(n);
        } catch (NumberFormatException e) {
            System.out.println("숫자로 변환 불가능 문자열 사용");
        }
    }
}
```

```java
public class Example {
    public static void main(String args[]) {
        try {
            String str = null;                 // 예외발생
            System.out.println(str.length());
        } catch (NullPointerException e) {
            System.out.println("NullPointerException..");
        }
    }
}
```

→ 네 경우를 한 파일로: [`code/UncheckedExceptionTest.java`](code/UncheckedExceptionTest.java)

```
---- (1) ArithmeticException ----
(처리하지 않으면 프로그램 종료) java.lang.ArithmeticException: / by zero
---- (2) ArrayIndexOutOfBoundsException ----
배열 인덱스 범위를 벗어나 접근했습니다
---- (3) NumberFormatException ----
숫자로 변환 불가능 문자열 사용
---- (4) NullPointerException ----
NullPointerException..
```

> ⚠ **주의:** 강의의 마지막 코드는 `String str;`만 선언하고 `str.length()`를 부른다. 이것은 `NullPointerException`이 아니라 **컴파일 오류**다. 지역 변수는 값을 넣기 전에 쓸 수 없기 때문이다(`error: variable str might not have been initialized`). `NullPointerException`을 보려면 위 코드처럼 `String str = null;`로 `null`을 명시적으로 넣어야 한다. (필드는 자동으로 `null`로 초기화되므로, 필드라면 NPE가 난다)

| 예외 | 언제 나나 |
|---|---|
| `ArithmeticException` | 정수를 0으로 나눌 때 |
| `ArrayIndexOutOfBoundsException` | 배열의 범위(0 \~ 길이-1)를 벗어난 인덱스로 접근할 때 |
| `NumberFormatException` | `Integer.parseInt("XYZ")`처럼 숫자로 바꿀 수 없는 문자열을 변환할 때 |
| `NullPointerException` | `null`인 참조 변수로 필드나 메소드에 접근할 때 |
| `IllegalArgumentException` | 메소드에 부적절한 인자가 전달됐을 때 (실습 2번) |

---

## 3. checked vs unchecked 정리 (퀴즈 2번, 실습 3·4번)

★) `RuntimeException`과 `Exception` 차이에 대해 주의할 것 (실습 3번)

```mermaid
flowchart TD
    TH["Throwable"] --> ER["Error<br/>시스템의 치명적 오류<br/>(코드로 해결 불가)"]
    TH --> EX["Exception<br/>코드로 처리 가능한 예외"]
    ER --> ER2["OutOfMemoryError,<br/>StackOverflowError 등"]
    EX --> CK["Checked Exception<br/>(Exception을 직접 상속)"]
    EX --> RT["RuntimeException<br/>Unchecked Exception"]
    CK --> CK2["IOException, FileNotFoundException,<br/>사용자 정의 예외 (extends Exception)"]
    RT --> RT2["ArithmeticException,<br/>IllegalArgumentException,<br/>NullPointerException 등"]
    classDef checked fill:#fde2e2,stroke:#c0392b,color:#000
    classDef unchecked fill:#e2f0fd,stroke:#2471a3,color:#000
    class CK,CK2 checked
    class RT,RT2 unchecked
```

- 빨간색: **checked** (컴파일러가 `try-catch`/`throws`를 강제) · 파란색: **unchecked** (강제하지 않음)

| 구분 | `extends Exception` (Checked / 검사 예외) | `extends RuntimeException` (Unchecked / 비검사 예외) |
|---|---|---|
| 검사 시점 | **컴파일 시점**에 컴파일러가 강제 검사 | **실행 시점**에 발생 (컴파일러가 관여 안 함) |
| `try-catch` / `throws` | **반드시** 작성 (안 쓰면 컴파일 에러 ❌) | 선택 사항 (안 써도 컴파일 성공 ⭕) |
| 주된 사용 목적 | 복구 가능하거나, 호출하는 쪽이 반드시 인지하고 대처해야 하는 상황 (파일 없음, 네트워크 끊김, 입력 규칙 위반) | 주로 개발자의 코딩 실수(버그) (0으로 나누기, 배열 범위 초과, null 참조) |

`try ~ catch`로 하지 않는 경우 `throws`로 어떤 예외가 발생할 수 있다고 명시해야 한다. `throws FileNotFoundException, ArithmeticException`에서 `ArithmeticException`은 `RuntimeException`이라 명시하지 않아도 된다(퀴즈 2번).
- 예외가 발생할 수 있는 코드를 쓰면 **둘 중 하나**를 골라야 한다.
  1. **직접 처리(`try ~ catch`):** 예외가 발생한 그 메서드 안에서 바로 처리한다. → `throws` 불필요
  2. **예외 떠넘기기(`throws`):** 직접 처리하지 않고 이 메서드를 호출한 곳(상위 메서드)으로 예외 처리를 위임한다. → 호출한 쪽이 `try-catch`로 처리
- **왜 `RuntimeException`은 명시를 강제하지 않나?** 나눗셈이나 배열 접근처럼 코드 전반에서 언제든 발생할 수 있는 예외라서, 강제하면 코드 한 줄마다 `try-catch`나 `throws`를 써야 하는 비효율이 생긴다. 그래서 자바는 이를 코드를 올바르게 작성해 **예방**할 문제로 본다.
→ [`2-quiz/ExceptionQuiz.java`](../2-quiz/ExceptionQuiz.java) 2번

**실무 보너스 상식:** 자바의 원래 철학에서는 복구 가능한 예외에 `extends Exception`을 권장하지만, 현대 자바 실무(Spring 등)에서는 `throws`를 메서드마다 적어야 하는 번거로움 때문에 사용자 정의 예외를 `extends RuntimeException`으로 만드는 경우도 많다.

- 💡 checked 예외는 융합프로젝트에서 자주 만난다. JDBC의 `SQLException`([융합프로젝트 3-2](../../../../computer-engineering/convergence-project/week03-dbcp-transaction/3-2-transaction-and-sql-exception.md#6-sql-오류와-경고-관리)), 소켓 입출력의 `IOException`, 쓰레드 `join()`의 `InterruptedException`([융합프로젝트 12-1](../../../../computer-engineering/convergence-project/week12-multithreading/12-1-thread-basics.md#4-쓰레드-종료))이 모두 checked 예외라서 `try-catch`나 `throws`가 필요하다.

---

## 4. 사용자 정의 예외

- 프로그램을 작성하다 보면 프로그램에 맞는 예외를 정의하고, 이를 필요한 순간에 발생시키고 싶은 경우에 사용한다.
- 사용자 정의 예외 클래스는 **`Exception` 또는 `RuntimeException`을 상속**받는 형태로 정의해야 한다.
- `Exception` 클래스를 상속할 경우 사용자 정의 예외는 **checked 예외**, `RuntimeException` 클래스를 상속하면 **unchecked 예외**가 된다.

```java
class NullNameException extends Exception {   // 사용자 정의 예외 클래스
    public String toString() {
        return ("이름 미지정");
    }
}
public class Example {
    public static void main(String args[]) {
        try {
            throw new NullNameException();
        }
        catch (NullNameException e) {
            System.out.println("사용자 정의 예외 발생");
            System.out.println(e);
        }
    }
}
```

```
사용자 정의 예외 발생
이름 미지정
```

- 인수가 있는 예외 클래스를 정의할 경우, 예외 메시지를 별도의 필드에 저장해도 되지만 **상위 예외 클래스의 필드를 활용**할 수 있다.

```java
class CountZeroException extends Exception
{
    public CountZeroException() {}
    public CountZeroException(String message) {
        super(message);
    }
}
public class ExceptionDemo {
    public static void main(String[] args) {
        try {
            throw new CountZeroException("hoho");
        } catch (CountZeroException e) {
            System.out.println(e);
        }
    }
}
```

```
CountZeroException: hoho
```

→ 두 경우를 한 파일로: [`code/UserDefinedExceptionTest.java`](code/UserDefinedExceptionTest.java)

> ⚠ **주의:** 강의 코드의 `public CountZeroException(string message)`는 소문자 `string`이라 컴파일 오류다(`cannot find symbol  symbol: class string`). 위 코드는 `String`으로 고쳤다.

#### 사용자 정의 예외를 만드는 규칙 (퀴즈 3번)

- 일반 클래스로는 예외를 발생시킬 수 없고 `Throwable` 타입이어야만 한다. 따라서 `extends Exception` 또는 `extends RuntimeException`으로 상속을 받아야 한다.
- 모든 객체에 대해서 `toString`이 정의되어 있다. 예외 객체에 대해서도 재정의할 수 있다. → `NullNameException`처럼 `toString()`을 재정의하면 `System.out.println(e)`가 그 문자열을 출력한다.
- `NegativeSalary("임금이 음수입니다!");`처럼 에러 메시지를 넘겨줄 수도 있는데, 하위 클래스에서 직접 부모 클래스의 메시지를 세팅할 수 없다(메시지는 부모의 **private 필드**를 물려받은 것이기 때문). 세팅하려면 부모 생성자를 이용해야 하므로 **`super(e)`로 에러 메시지를 넘겨주어야** 한다.
  ```java
  // Java 내부의 Throwable 클래스 구조 (개념도)
  public class Throwable {
      private String detailMessage;          // private → 자식도 직접 접근 불가
      public Throwable(String message) {     // 부모의 생성자
          this.detailMessage = message;      // 자기 자신의 생성자에서는 세팅 가능
      }
      public String getMessage() {
          return this.detailMessage;
      }
  }
  ```
  그래서 `super(msg)`로 부모 생성자를 불러 메시지를 저장하고, 나중에 `e.getMessage()`로 꺼낸다. `super(message)`를 빼먹으면 `getMessage()`가 `null`을 반환한다.
→ [`2-quiz/ExceptionQuiz.java`](../2-quiz/ExceptionQuiz.java) 3번

#### 예외 정보를 출력하는 세 가지 방법 (실습 1번)

| 코드 | 출력 내용 | 주로 쓰는 상황 |
|---|---|---|
| `e.getMessage()` | `Cannot divide the given number by zero!` (메시지만) | 사용자에게 깔끔한 안내 문구만 보여 줄 때 |
| `e` (또는 `e.toString()`) | `java.lang.ArithmeticException: Cannot divide...` (예외 종류 + 메시지) | 어떤 예외인지 간단히 로그로 남길 때 |
| `e.printStackTrace()` | 예외 종류 + 메시지 + 발생한 코드 줄 번호(스택 트레이스) | 개발자가 디버깅할 때 |

`println(e)`는 자동으로 `e.toString()`을 부르고, `Throwable`의 `toString()`은 `"패키지명.예외클래스명: " + 메시지` 형태다. 메시지 없이 `new ArithmeticException()`으로 만들면 `getMessage()`는 `null`이다.

---

## 5. throw와 throws

- **`throw`**는 예외를 **강제로 발생**시킬 경우 사용하고, **`throws`**는 예외가 **발생함을 선언**할 때 사용한다.
- `throw`는 **메소드 몸체 안**에서 사용하고, `throws`는 **메소드 선언의 일부분**으로 사용한다.

| 키워드 | 위치 | 역할 | 개수 |
|---|---|---|---|
| `throw` | 메소드 내부 | 예외 객체를 생성해서 직접 발생시킴 | 한 번에 1개 (`throw new 예외();`) |
| `throws` | 메소드 선언부(헤더) | "여기서 이런 예외가 나갈 수 있으니 호출한 쪽이 처리하라"고 선언 | 쉼표로 여러 개 (`throws A, B`) |

![throws로 선언한 예외의 전파](images/exception-propagation.svg)

> ⚠ **주의:**
> - `else new NegativeSalary();`처럼 객체를 만들기만 하면 예외가 발생하지 않는다. 반드시 **`throw new ...`**로 던진다. (퀴즈 3번)
> - `main`에 `throws`를 붙이면 컴파일은 되지만 예외를 JVM으로 떠넘기는 것이라, 예외가 나면 프로그램이 스택 트레이스를 출력하고 비정상 종료된다. 깔끔하게 처리하려면 `main` 안에서 `try-catch`를 쓴다.

---

## 6. [실습] 사용자 정의 예외

```java
class MyException extends Exception {
    public MyException(String mymsg) {
        super(mymsg);
    }
}
public class UserExceptionTest {
    public static void main(String[] args) throws MyException {
        UserExceptionTest es = new UserExceptionTest();
        es.displayMymsg();
    }
    public void displayMymsg() throws MyException {
        for (int i = 8; i > 0; i--) {
            System.out.println("i= " + i);
            if (i == 3)
                throw new MyException("사용자 정의 예외");
        }
    }
}
```

```
i= 8
i= 7
i= 6
i= 5
i= 4
i= 3
Exception in thread "main" MyException: 사용자 정의 예외
	at UserExceptionTest.displayMymsg(UserExceptionTest.java:15)
	at UserExceptionTest.main(UserExceptionTest.java:9)
```

→ [`code/UserExceptionTest.java`](code/UserExceptionTest.java)

- `i == 3`에서 예외가 던져지면 반복문이 바로 끝나서 `i= 2`, `i= 1`은 출력되지 않는다.
- `MyException`은 `Exception`을 상속한 checked 예외라서 `displayMymsg()`에 `throws MyException`이 필요하다. `main`도 잡지 않고 `throws`로 다시 떠넘겼으므로 JVM이 받아서 프로그램을 멈춘다.
- `main`에서 잡으려면:
  ```java
  try { es.displayMymsg(); }
  catch (MyException e) { System.out.println("예외 처리 : " + e.getMessage()); }
  ```
- 사용자 정의 예외 클래스에 매개변수 있는 생성자를 만들면 **기본 생성자는 자동으로 생기지 않는다.** `throw new MyException();`도 쓰려면 기본 생성자를 따로 적는다(실습 4번).
- 이클립스는 사용자 정의 예외 클래스 줄에 `serialVersionUID` 노란 경고를 표시한다. 예외 클래스가 `Serializable`을 구현하기 때문인데, 직렬화(14강)를 쓰지 않으면 무시해도 된다.

---

## 더 알아보기: 예외를 설계하는 방법

### checked와 unchecked를 나누는 기준

| 구분 | checked | unchecked |
|---|---|---|
| 클래스 | `Exception`의 자식 (`RuntimeException` 제외) | `RuntimeException`과 그 자식 |
| 처리 강제 | `try-catch` 또는 `throws` **필수** (없으면 컴파일 오류) | 선택 |
| 원인 | 프로그램 밖의 상황 (파일 없음, 네트워크 끊김) | 대부분 **프로그래머의 실수** (null, 인덱스, 0 나누기) |
| 대처 | 미리 대비해 복구한다 | 코드를 고쳐 애초에 나지 않게 한다 |

### 사용자 정의 예외 만들기

```java
class InsufficientException extends Exception {     // checked 로 만들려면 Exception
    int need;                                         // 추가 정보를 필드로
    InsufficientException(String msg, int need) {
        super(msg);                                   // 메시지는 부모에게 넘긴다 → getMessage()
        this.need = need;
    }
}

static void withdraw(int a) throws InsufficientException {
    if (a > bal) throw new InsufficientException("잔액 부족", a - bal);
    bal -= a;
}
```

- 이름은 관례상 `~Exception`으로 끝낸다.
- 호출한 쪽이 반드시 대처해야 하면 `Exception`을, 잘못된 사용을 알리는 것이면 `RuntimeException`을 상속한다.
- 메시지는 `super(msg)`로 부모 생성자에 넘겨야 `getMessage()`로 꺼낼 수 있다.

### throw와 throws

| 키워드 | 위치 | 뒤에 오는 것 | 개수 |
|---|---|---|---|
| `throw` | 메소드 **몸체 안** | 예외 **객체** (`new …`) | 한 번에 하나 |
| `throws` | 메소드 **선언부** | 예외 **클래스 이름** | 쉼표로 여러 개 |

### 예외를 처리하는 세 가지 선택

1. **직접 처리**: `try-catch`로 잡아 그 자리에서 대처한다.
2. **떠넘기기**: `throws`로 선언해 호출한 쪽이 처리하게 한다.
3. **바꿔서 던지기**: 잡은 예외를 더 알맞은 예외로 감싸 다시 던진다. `throw new MyException("설명", e);` — 원래 예외는 `getCause()`로 꺼낸다.

---

## 연습문제

**01.** 다음 예외를 checked와 unchecked로 나누시오.

`IOException`, `NullPointerException`, `FileNotFoundException`, `ArithmeticException`, `ClassNotFoundException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`

<details><summary>풀이</summary>

- checked: `IOException`, `FileNotFoundException`, `ClassNotFoundException`
- unchecked(`RuntimeException`의 자식): `NullPointerException`, `ArithmeticException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`

</details>

**02.** checked 예외와 unchecked 예외의 차이를 쓰시오.

<details><summary>풀이</summary>

checked 예외는 컴파일러가 처리 여부를 검사해서 `try-catch`나 `throws`가 없으면 컴파일 오류이다. unchecked 예외(`RuntimeException`과 그 자식)는 처리하지 않아도 컴파일되고, 실행 중에 발생한다.

</details>

**03.** `throw`와 `throws`의 차이를 쓰시오.

<details><summary>풀이</summary>

`throw`는 메소드 **몸체 안**에서 예외 객체를 직접 발생시킨다(`throw new MyException("...");`). `throws`는 메소드 **선언부**에서 이 메소드가 던질 수 있는 예외를 알려 호출한 쪽이 처리하게 한다(`void f() throws IOException`).

</details>

**04.** 급여가 음수이면 `NegativeSalaryException`(checked 예외)을 던지는 `setSalary(int s)` 메소드와 예외 클래스를 작성하시오.

<details><summary>풀이</summary>

```java
class NegativeSalaryException extends Exception {
    public NegativeSalaryException(String msg) { super(msg); }
}

void setSalary(int s) throws NegativeSalaryException {
    if (s < 0) throw new NegativeSalaryException("급여는 음수일 수 없습니다 : " + s);
    salary = s;
}
```

`Exception`을 상속하면 checked, `RuntimeException`을 상속하면 unchecked 예외가 된다.

</details>

**05.** `main()`에서 b()가 던진 예외를 처리하지 않고 `main() throws Exception`으로 선언하면 예외가 났을 때 어떻게 되는지 쓰시오.

<details><summary>풀이</summary>

예외가 JVM까지 전달되어 스택 트레이스가 출력되고 프로그램이 비정상 종료된다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오(`bal`은 처음에 100).

```java
class InsufficientException extends Exception {
    int need;
    InsufficientException(String m, int need) { super(m); this.need = need; }
}
static void withdraw(int a) throws InsufficientException {
    if (a > bal) throw new InsufficientException("잔액 부족", a - bal);
    bal -= a;
}

try {
    withdraw(30);
    withdraw(100);
    withdraw(10);
} catch (InsufficientException e) {
    System.out.println(e.getMessage() + " " + e.need + " " + bal);
}
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `잔액 부족 30 70`

| 문장 | 조건 `a > bal` | 결과 | `bal` |
|---|---|---|:-:|
| 시작 | | | 100 |
| `withdraw(30)` | 30 > 100 거짓 | `bal -= 30` | **70** |
| `withdraw(100)` | 100 > 70 **참** | 예외 생성: 메시지 `"잔액 부족"`, `need = 100 - 70 = 30` | 70 (`bal -= a` 실행 안 됨) |
| `withdraw(10)` | — | **건너뜀** (try의 나머지) | 70 |

- ⚠ 예외가 나면 `throw` 뒤의 `bal -= a`가 실행되지 않으므로 `bal`은 `-30`이 아니라 `70`이다.

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
try { throw new IllegalStateException("상태"); }
catch (RuntimeException e) {
    System.out.println(e.getMessage() + " " + (e instanceof IllegalArgumentException));
}
```

<details><summary>풀이</summary>

`상태 false` — `IllegalStateException`은 `RuntimeException`의 자식이라 잡히지만 `IllegalArgumentException`과는 다른 클래스이다.

</details>

**08.** 다음 코드를 컴파일하면 어떤 경고 또는 오류가 나는지 쓰시오.

```java
try { new FileReader("a.txt"); }
catch (IOException e) { }
catch (FileNotFoundException e) { }
```

<details><summary>풀이</summary>

`FileNotFoundException`은 `IOException`의 자식이라 이미 앞에서 잡혀 두 번째 `catch`에 도달할 수 없다. 컴파일 오류(`exception FileNotFoundException has already been caught`)이다. 자식 예외를 먼저 쓴다.

</details>

**09.** 사용자 정의 예외를 `RuntimeException`으로 만들 때와 `Exception`으로 만들 때의 차이를 쓰시오.

<details><summary>풀이</summary>

`RuntimeException`을 상속하면 unchecked 예외라 호출하는 쪽에 `try-catch`나 `throws`가 없어도 컴파일된다. `Exception`을 상속하면 checked 예외라 반드시 처리하거나 선언해야 한다.

</details>

**10.** 나이가 0 미만이거나 150 초과이면 `IllegalArgumentException`을 던지는 `setAge(int age)`를 작성하시오. 이 메소드에 `throws`가 필요한지 쓰시오.

<details><summary>풀이</summary>

```java
void setAge(int age) {
    if (age < 0 || age > 150)
        throw new IllegalArgumentException("잘못된 나이 : " + age);
    this.age = age;
}
```

`IllegalArgumentException`은 unchecked 예외라 `throws`가 필요 없다.

</details>

**11.** 다음 코드의 실행 결과를 쓰시오.

```java
try { throw new Exception("원인", new ArithmeticException("근본")); }
catch (Exception e) { System.out.println(e.getCause().getMessage()); }
```

<details><summary>풀이</summary>

`근본` — 생성자의 두 번째 인수로 넘긴 원인 예외를 `getCause()`로 꺼낸다.

</details>

**12.** 다음 코드의 실행 결과를 쓰시오.

```java
static void check(int age) throws Exception {
    if (age < 0) throw new Exception("음수");
    System.out.print("OK ");
}

try {
    check(5);
    check(-1);
    check(3);
} catch (Exception e) {
    System.out.print(e.getMessage());
}
```

<details><summary>풀이</summary>

`OK 음수` — `check(-1)`에서 예외가 발생해 즉시 `catch`로 이동하므로 뒤의 `check(3)`은 실행되지 않는다.

</details>

**13.** 나이가 음수이면 checked 예외 `AgeException`을 던지고 `main`에서 처리한다. 빈칸 ①\~⑤를 채우시오.

```java
class AgeException extends ______①______ {
    AgeException(String msg) { ______②______; }
}
static void check(int age) ______③______ {
    if (age < 0) ______④______;
}
// main
try { check(-1); }
catch (AgeException e) { System.out.println(e.______⑤______); }   // "음수 나이" 출력
```

<details><summary>풀이</summary>

| 빈칸 | 정답 | 이유 |
|:-:|---|---|
| ① | `Exception` | checked 예외는 `Exception` 상속 (`RuntimeException`이면 unchecked) |
| ② | `super(msg)` | 메시지는 부모(`Throwable`)의 `private` 필드라 부모 생성자로 전달 |
| ③ | `throws AgeException` | checked 예외라 메소드 선언부에 필수 |
| ④ | `throw new AgeException("음수 나이")` | 메소드 몸체에서 객체를 생성해 직접 던짐 |
| ⑤ | `getMessage()` | `super(msg)`로 넘긴 메시지를 꺼냄 |

</details>

---

## 11주차 핵심 요약 및 함정

- **던질 수 있는 타입**: `Throwable` 계열(`Error`, `Exception`)만 `throw` · `catch` 가능. ⚠ `throw "문자열"` 불가(C++과 다름).
- **checked vs unchecked 외우는 법**:
  - **checked** (`IOException`, `FileNotFoundException`, `ClassNotFoundException`): 프로그램 **밖**(파일 · 네트워크 · 클래스 로딩) 문제 → `try-catch` 또는 `throws` **필수**.
  - **unchecked** (`RuntimeException` 계열: NPE, 0 나누기, 인덱스, `NumberFormat`, `ClassCast`, `IllegalArgument`): 프로그래머 **실수** → 처리 강제 안 함.
- **`throw` vs `throws`**: `throw`는 몸체 안에서 예외 **객체**를 직접 던짐(`throw new X();` — `new X();`만 쓰면 안 던져짐), `throws`는 선언부에서 예외 **클래스명**을 나열해 떠넘김.
- ⚠ **다중 catch 순서**: **자식 먼저, 부모 나중**(반대면 컴파일 오류). 처음 맞는 catch **하나만** 실행되며, 예외가 난 줄 이후의 `try` 문장은 건너뛴다.
- ⚠ **`finally`와 `return`**: `finally`는 `return`이 있어도 반드시 실행된다. 반환값은 `finally` **전에** 정해지며, `finally` 안의 `return`은 기존 반환값과 예외를 덮어쓴다.
- **사용자 정의 예외**: `extends Exception`(checked) / `extends RuntimeException`(unchecked), 메시지는 **`super(msg)`** → `getMessage()`. `println(e)` → `클래스명: msg`.

> ⚡ **`try-catch-finally` 출력 문제 푸는 법**
> 1. 예외가 나는 줄에 ✖ 표시 → 그 아래 `try` 안 문장은 **모두 건너뛴다**.
> 2. 위에서부터 `catch`를 보며 **처음 맞는 하나만** 실행한다(없으면 바깥으로 전파).
> 3. 어떤 경우든 마지막에 `finally`를 실행한다.
> 4. `return`을 만나면 **반환값을 먼저 메모**해 두고 `finally`를 실행한 뒤 돌아간다.

---

[🏠 11주차 학습 가이드](../README.md) · **[📖 강의 노트](11-1-exception-handling-basics-order.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 11-1. 예외처리 1: 기본 예외 처리 · 예외 처리 순서](11-1-exception-handling-basics-order.md) · 다음: [11주차 강의 예제 코드 ▶](code/README.md)
