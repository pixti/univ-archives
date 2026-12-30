# 11-1. 예외처리 1: 기본 예외 처리 · 예외 처리 순서

[🏠 11주차 학습 가이드](../README.md) · **[📖 강의 노트](11-1-exception-handling-basics-order.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 11주차 학습 가이드: 예외 처리](../README.md) · 다음: [11-2. 예외처리 2: checked 예외 · unchecked 예외 · 사용자 정의 예외 ▶](11-2-checked-unchecked-custom-exceptions.md)

> 관련 코드: [`code/DivideExample.java`](code/DivideExample.java), [`code/FinallyTest.java`](code/FinallyTest.java), [`code/MultipleCatchTest.java`](code/MultipleCatchTest.java), [`code/RethrowTest.java`](code/RethrowTest.java), [`2-quiz/ExceptionQuiz.java`](../2-quiz/ExceptionQuiz.java)

**목차**

1. 기본 예외 처리 (try-catch)
2. finally 블록
3. 예외 처리 순서 (다중 catch, rethrow, 중첩 try-catch)
4. 예외 클래스의 계층 구조

---

## 1. 기본 예외 처리 (Exception Handling)

- 예외 처리는 프로그램의 정상적인 흐름을 방해하는 예외들을 **조치하여 계속 프로그램이 진행될 수 있게** 하는 것이 목적이다.
- `try-catch` 문을 사용한다.
  - `try` 블록에는 예외 발생 가능한 코드가 포함된다.
  - `catch` 블록은 `try` 블록에서 발생한 exception을 처리한다.

```java
public class Example {
    public static void main(String args[])
    {
        Scanner sc = new Scanner(System.in);
        int a = sc.nextInt();
        int b = sc.nextInt();
        int c;                     // ✅ try 바깥에서 선언
        try {
            c = a / b;             // divide-by-zero 예외 발생 가능
        }
        catch (ArithmeticException e) {
            c = -1;
        }
        System.out.println("결과는 " + c + "입니다.");
    }
}
```

```
(입력 : 10 0)  결과는 -1입니다.
(입력 : 10 3)  결과는 3입니다.
```

→ [`code/DivideExample.java`](code/DivideExample.java)

> ⚠ **주의:** 강의 코드는 `int c = a / b;`처럼 `c`를 **`try` 블록 안에서** 선언한다. 그러면 `catch` 블록과 그 아래 `println`에서 `c`를 찾을 수 없어 컴파일 오류가 난다(`error: cannot find symbol`). 변수의 유효 범위는 선언한 블록 `{ }` 안이다(7강). `try`, `catch`, 그 아래에서 모두 쓰려면 위처럼 **`try` 앞에서 선언**한다.

- `try-catch`가 없으면 예외가 난 순간 프로그램이 멈추고 다음 메시지가 출력된다.
  ```
  Exception in thread "main" java.lang.ArithmeticException: / by zero
  ```
- 0으로 나누기 예외는 **정수** 나눗셈에서만 난다. 실수(`double`)를 0으로 나누면 예외 없이 `Infinity`나 `NaN`이 된다(`5.0 / 0` → `Infinity`).
- 컴파일 오류는 실행하기 전에 잡히는 **문법** 오류이고, 예외는 **실행 중**에 생기는 오류다. `try-catch`로는 컴파일 오류를 처리할 수 없다.

---

## 2. finally 블록

- `finally` 블록이 추가로 올 수 있다.
- `try` 블록에서 할당된 리소스를 정리하고, **예외 발생 여부에 관계없이 항상 실행해야 하는 코드**를 기술한다.

```java
try
{
    // try block
}
catch (Exception arg) {
    // catch block
}
finally {
    // finally block
}
```

### [실습] finally 블록 – 예외가 발생하지 않은 경우

```java
class FinallyTest {
    public static void main(String args[]) {
        try {
            System.out.println("First statement of try block");
            int num = 3;
            System.out.println(num);
        }
        catch (ArithmeticException e) {
            System.out.println("ArithmeticException");
        }
        finally {   // 예외발생 없이도 실행됨
            System.out.println("finally 블록 내 ...");
        }
        System.out.println("try-catch 블락 밖 ...");
    }
}
```

```
First statement of try block
3
finally 블록 내 ...
try-catch 블락 밖 ...
```

> ⚠ **주의:** 강의 코드는 `int num = 3.14;`다. 이 줄은 컴파일 오류다(`possible lossy conversion from double to int`, [2-4 자료형 변환](../../week02-basics/1-lecture/2-4-assignment-practice-type-casting-user-defined-types.md#2-자료형-변환-type-casting)). "예외가 나지 않는 코드"의 예로 쓰려면 `int num = 3;`처럼 정수를 쓰거나 `(int) 3.14`로 형변환한다. 위 코드는 `int num = 3;`으로 고쳤다.

### [실습] finally 블록 – 예외가 발생한 경우

```java
class FinallyTest {
    public static void main(String args[]) {
        try {
            System.out.println("First statement of try block");
            int num = 5 / 0;   // 예외 발생
            System.out.println(num);
        }
        catch (ArithmeticException e) {
            System.out.println("ArithmeticException");
        }
        finally {
            System.out.println("finally 블록 내 ...");
        }
        System.out.println("try-catch 블락 밖 ...");
    }
}
```

```
First statement of try block
ArithmeticException
finally 블록 내 ...
try-catch 블락 밖 ...
```

### [실습] finally 블록 – catch문과 일치하지 않는 예외

```java
class FinallyTest {
    public static void main(String args[]) {
        try {
            System.out.println("First statement of try block");
            throw new ArrayIndexOutOfBoundsException();
        }
        catch (ArithmeticException e) {
            System.out.println("ArithmeticException");
        }
        finally {
            System.out.println("finally 블록 내 ...");
        }
        System.out.println("try-catch 블락 밖 ...");
    }
}
```

```
First statement of try block
finally 블록 내 ...
Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException
	at FinallyTest.main(FinallyTest.java:5)
```

→ 세 경우를 한 파일로: [`code/FinallyTest.java`](code/FinallyTest.java)

#### 세 경우의 흐름 비교

```mermaid
flowchart TD
    T["try 블록 실행"] --> Q{"예외 발생?"}
    Q -->|아니오| F["finally"]
    Q -->|예| C{"일치하는 catch?"}
    C -->|예| CB["catch 블록"] --> F
    C -->|아니오| F2["finally"]
    F --> N["try-catch 다음 줄"]
    F2 --> O["예외가 메소드 밖으로 전달<br/>(main이면 비정상 종료)"]
```

| 경우 | 실행 순서 | "try-catch 블락 밖" |
|---|---|:-:|
| 예외 없음 | `try` 끝까지 → (`catch` 건너뜀) → `finally` → 다음 줄 | 출력 |
| 예외 발생, `catch`와 일치 | `try` 중단 → `catch` → `finally` → 다음 줄 | 출력 |
| 예외 발생, `catch`와 불일치 | `try` 중단 → (맞는 `catch` 없음) → `finally` → **예외가 메소드 밖으로 전달** | 출력 안 됨 |

- 세 번째 경우 `main`에서 예외가 빠져나가면 프로그램이 비정상 종료된다. 그래도 **`finally`는 실행된다.**
- `finally`는 `try`나 `catch` 안에서 `return`을 만나도 실행된다. 그래서 `Scanner`·파일 닫기 같은 자원 정리를 넣는다.
- `throw new ArrayIndexOutOfBoundsException();`은 실제 배열 없이 예외를 직접 발생시킨 것이다(`throw`는 11-2).

- 💡 융합프로젝트에서 DB 연결(`Connection`, `PreparedStatement`, `ResultSet`)을 닫는 코드를 `finally`에 두다가, 더 간단한 **try-with-resources**로 바꾸는 과정이 나온다([융합프로젝트 2-1 JDBC 자원 해제](../../../../computer-engineering/convergence-project/week02-jdbc-mvc/2-1-jdbc-programming.md#3-jdbc-자원-해제)). "예외가 나도 반드시 실행"이라는 `finally`의 성질을 자원 정리에 쓴 것이다.

---

## 3. 예외 처리 순서

- `try-catch` 문에서 **여러 `catch`문**을 사용할 수 있다.
- `catch`문은 **순서대로** 검사한다.
- 바깥쪽에 정의된 메소드에서 처리하고자 하는 경우, `throw`문을 사용하여 **rethrow**하면 된다.
- **중첩**하여 `try-catch` 문을 사용할 수 있다.

```java
catch (ArithmeticException e)
{
    throw (e);   // 예외 e를 다시 발생
}
```

→ 다시 던지기와 중첩 `try-catch` 확인: [`code/RethrowTest.java`](code/RethrowTest.java)

```
---- 다시 던지기 ----
calculate 에서 일부 처리 : / by zero
main 에서 최종 처리 : java.lang.ArithmeticException: / by zero
---- 중첩 try-catch ----
안쪽 try-catch : 배열 인덱스 오류
바깥 try 계속 실행
바깥 try-catch : 0 으로 나누기
```

다시 던지는 이유: 예외가 난 곳에서 할 수 있는 일(기록 남기기, 일부 정리)만 하고, 최종 판단은 호출한 쪽에 맡기기 위해서다. `throw (e);`의 괄호는 없어도 된다.

### [실습] 다중 catch 문 – ArithmeticException

```java
class MultipleCatchTest {
    public static void main(String args[]) {
        try {
            int arr[] = new int[5];
            arr[4] = 20 / 0;   // 예외발생
            System.out.println("First print statement in try block");
        }
        catch (ArithmeticException e) {   // 여기서 받음
            System.out.println("Warning: ArithmeticException");
        }
        catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Warning: ArrayIndexOutOfBoundsException");
        }
        catch (Exception e) {
            System.out.println("Warning: Some Other exception");
        }
        System.out.println("try-catch 블락 밖...");
    }
}
```

```
Warning: ArithmeticException
try-catch 블락 밖...
```

### [실습] 다중 catch 문 – ArrayIndexOutOfBoundsException

```java
class MultipleCatchTest {
    public static void main(String args[]) {
        try {
            int arr[] = new int[5];
            arr[6] = 20 / 5;   // 예외발생
            System.out.println("First print statement in try block");
        }
        catch (ArithmeticException e) {
            System.out.println("Warning: ArithmeticException");
        }
        catch (ArrayIndexOutOfBoundsException e) {   // 여기서 받음
            System.out.println("Warning: ArrayIndexOutOfBoundsException");
        }
        catch (Exception e) {
            System.out.println("Warning: Some Other exception");
        }
        System.out.println("try-catch 블락 밖...");
    }
}
```

```
Warning: ArrayIndexOutOfBoundsException
try-catch 블락 밖...
```

→ 두 경우를 한 파일로: [`code/MultipleCatchTest.java`](code/MultipleCatchTest.java)

- 처음으로 타입이 맞는 `catch` **하나만** 실행되고 나머지는 건너뛴다.
- `arr[4] = 20/0;`처럼 대입문은 **오른쪽 식을 먼저** 계산한다. 그래서 첫 번째 경우에는 인덱스와 상관없이 나눗셈 예외가 먼저 난다. 두 번째 경우는 `20 / 5 = 4`는 문제없고, 인덱스 6에 저장하다가 예외가 난다.
- 두 경우 모두 예외가 난 다음 줄인 `"First print statement in try block"`은 출력되지 않는다.

> ⚠ **자주 틀리는 부분 (퀴즈 4번):** `catch (Exception e)`를 맨 위에 두면 아래 `catch`는 절대 실행될 수 없어서 **컴파일 오류**가 난다.
> ```
> error: exception ArithmeticException has already been caught
> ```
> `Exception`은 모든 예외의 부모라서, 위에 있으면 자식 예외까지 다 잡아 버린다. **구체적인 하위(자식) 예외를 위에, 포괄적인 상위(부모) 예외를 아래에** 쓴다. `Exception`은 "위에서 미처 잡지 못한 나머지 모든 예외"를 처리하는 용도로 맨 마지막에 둔다.
> ```java
> try { .... }
> catch (IOException e) { ... }   // 1. 하위(자식) 예외 클래스를 먼저 배치
> catch (Exception e)   { ... }   // 2. 상위(부모) 예외 클래스를 나중에 배치
> ```
> → [`2-quiz/ExceptionQuiz.java`](../2-quiz/ExceptionQuiz.java) 4번

- `ArrayIndexOutOfBoundsException`은 배열에서 범위를 벗어난 인덱스를 쓸 때 나던 그 예외이다([5-1](../../week05-arrays/1-lecture/5-1-array-declaration-creation-usage.md#3-원소에-접근하기-첨자)).

---

## 4. 예외 클래스의 계층 구조 (퀴즈 1번)

`throw`로 던질 수 있는 유형이 Java에서는 **`Throwable` 타입만** 가능하도록 한정되어 있다. `Throwable`은 클래스로, 이를 상속받아 만들어진 `Error`, `Exception` 객체도 가능하다.
- 프로그래머가 조치를 취할 수 있는 경우의 에러가 아닌 하드웨어 등 → **`Error`**
- 소프트웨어적으로 조치를 취할 수 있는 경우 → **`Exception`**
- `Exception` 밑에는 또 **`RuntimeException`**이 있다.

```mermaid
classDiagram
    Object <|-- Throwable
    Throwable <|-- Error
    Throwable <|-- Exception
    Exception <|-- RuntimeException
```

| 클래스 | 설명 |
|---|---|
| `Throwable` | Java에서 예외 처리를 할 수 있는 최상위 클래스. 오직 `Throwable`과 그 자식 클래스의 객체만 `throw`로 던질 수 있고, `catch` 블록의 매개변수로 선언될 수 있다. |
| `Error` | 하드웨어의 고장, JVM의 리소스 부족(`OutOfMemoryError`, `StackOverflowError`) 등 시스템 레벨의 심각한 문제. 코드로는 조치·복구할 수 없어서 `try-catch`로 잡으려고 하지 않는다. |
| `Exception` | 프로그램 실행 중 발생할 수 있는 비교적 경미한 오류. 파일이 없거나 네트워크가 끊기는 등의 상황에서 `try-catch`로 비정상 종료를 막고 정상 흐름을 유지할 수 있다. |
| `RuntimeException` | `Exception`의 하위 클래스. 주로 프로그래머의 실수로 발생한다(`ArrayIndexOutOfBoundsException`, `NullPointerException`, `ArithmeticException`). 컴파일러가 예외 처리를 강제하지 않는다(11-2 unchecked). |

> ⚠ **주의 (퀴즈 1번):** `throw "하드디스크가 가득 찼습니다.";`와 `catch (String s)`는 컴파일 오류다. `String`은 `Throwable`을 상속하지 않았기 때문이다(`error: incompatible types: String cannot be converted to Throwable`). C++은 아무 타입이나 던질 수 있어서 헷갈리기 쉽다. 자바에서는 `throw new Exception("하드디스크가 가득 찼습니다.");`처럼 예외 **객체**를 만들어 던진다.
> → [`2-quiz/ExceptionQuiz.java`](../2-quiz/ExceptionQuiz.java) 1번

---

## 더 알아보기: 예외 처리의 흐름 정확히 따라가기

### 오류(Error)와 예외(Exception)

| 구분 | 뜻 | 예 | 처리 |
|---|---|---|---|
| 컴파일 오류 | 문법이 틀려 실행 파일을 만들 수 없음 | `;` 빠짐, 타입 불일치 | 코드를 고친다 |
| `Error` | JVM 수준의 심각한 문제 | `OutOfMemoryError`, `StackOverflowError` | 프로그램에서 처리하지 않는다 |
| `Exception` | 실행 중 생기는, **코드로 대처할 수 있는** 문제 | 파일 없음, 0으로 나누기, 잘못된 입력 | `try-catch`로 처리 |

### try-catch-finally의 실행 규칙

1. `try` 블록을 실행하다 예외가 나면 **그 자리에서 멈추고** 아래 문장은 실행하지 않는다.
2. 위에서부터 `catch`를 검사해 예외 타입이 **같거나 부모 타입인 첫 번째** `catch` 하나만 실행한다.
3. `finally`는 예외가 나든 안 나든, `catch`에서 `return`을 하든 **항상** 실행된다(`System.exit()`은 예외).
4. 맞는 `catch`가 없으면 `finally`를 실행한 뒤 예외가 **호출한 메소드로 전달**된다.

### return과 finally

| 코드 | 결과 | 이유 |
|---|---|---|
| `try { return x; } finally { x = 2; }` (x는 1) | `1` | `return`할 값은 `finally` 전에 이미 정해진다 |
| `try { return 1; } finally { return 3; }` | `3` | `finally`의 `return`이 덮어쓴다 (나쁜 습관, 경고가 난다) |
| 객체를 돌려줄 때 `finally`에서 그 객체 내용을 바꿈 | 바뀐 내용이 보일 수 있다 | 돌려주는 것은 참조이기 때문 |

![finally와 return의 실행 순서](images/finally-return.svg)

### 다중 catch와 멀티 catch

- 여러 `catch`는 **자식 예외를 먼저**, 부모 예외를 나중에 쓴다. 부모가 먼저 오면 자식 `catch`에 도달할 수 없어 컴파일 오류이다.
- Java 7부터는 처리 방법이 같은 예외를 `catch (NullPointerException | ArithmeticException e)`처럼 하나로 묶을 수 있다. 이때 묶는 예외끼리 부모 · 자식 관계이면 안 된다.

### 예외 객체에서 정보 얻기

| 메소드 | 돌려주는 것 |
|---|---|
| `getMessage()` | 예외 메시지 (`"/ by zero"`) |
| `toString()` | `클래스이름: 메시지` |
| `printStackTrace()` | 예외가 난 위치와 호출 경로 출력 |
| `getCause()` | 이 예외를 일으킨 원인 예외 |

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
static int f(int n) {
    try {
        if (n == 0) throw new ArithmeticException();
        return 1;
    } catch (ArithmeticException e) {
        return 2;
    } finally {
        System.out.print("F ");
    }
}

System.out.println(f(0) + " " + f(1));
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `F F 2 1`

`println`은 **인자를 다 계산한 뒤** 출력하므로, 계산 중에 `f` 안의 `print("F ")`가 먼저 화면에 나온다.

| 단계 | 실행 | 메모한 반환값 | 화면 출력 누적 |
|:-:|---|:-:|---|
| 1 | `f(0)`: `n == 0` → 예외 던짐, `return 1` 건너뜀 | | |
| 2 | catch: `return 2` → 반환값 **2 메모** | 2 | |
| 3 | finally 실행 → 메소드 종료 | 2 | `F ` |
| 4 | `f(1)`: 예외 없음, `return 1` → **1 메모** | 1 | `F ` |
| 5 | finally 실행 → 메소드 종료 | 1 | `F F ` |
| 6 | 인자 완성 `"2 1"` → `println` | | `F F 2 1` |

- ⚠ `2 F 1 F`나 `2 1 F F`로 쓰지 않도록 주의한다.

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
try {
    int[] arr = new int[2];
    arr[2] = 1;
    System.out.println("x");
} catch (ArrayIndexOutOfBoundsException e) {
    System.out.println("AIOOBE");
} finally {
    System.out.println("fin");
}
```

<details><summary>풀이</summary>

```text
AIOOBE
fin
```

예외가 난 줄 다음 문장(`println("x")`)은 실행되지 않는다.

</details>

**03.** 다음 다중 catch 문의 오류를 쓰고 고치시오.

```java
try { ... }
catch (Exception e) { ... }
catch (ArithmeticException e) { ... }
```

<details><summary>풀이</summary>

부모 예외 `Exception`이 먼저 오면 자식 예외 `ArithmeticException`의 catch에는 도달할 수 없어서 컴파일 오류(`exception ArithmeticException has already been caught`)이다. **그물망 비유**: 구멍이 큰 그물(`Exception`)을 맨 위에 두면 모든 예외가 거기서 걸려 아래의 촘촘한 그물(`ArithmeticException`)에는 아무것도 오지 않는다. **자식 예외를 먼저**, 부모 예외를 마지막에 쓴다.

</details>

**04.** `Error`와 `Exception`의 차이를 쓰시오.

<details><summary>풀이</summary>

`Error`는 메모리 부족(`OutOfMemoryError`)처럼 프로그램이 처리할 수 없는 시스템의 심각한 오류이고, `Exception`은 코드로 처리할 수 있는 예외이다. 둘 다 `Throwable`의 자식이다.

</details>

**05.** 다음 메소드들의 반환값을 쓰시오.

```java
static String t1() {
    StringBuilder sb = new StringBuilder();
    try { sb.append("T"); throw new RuntimeException(); }
    catch (RuntimeException e) { sb.append("C"); return sb.toString(); }
    finally { sb.append("F"); }
}
static int t2() { int x = 1; try { return x; } finally { x = 2; } }
static int t3() { try { return 1; } finally { return 3; } }
```

<details><summary>풀이 (반환 상자 추적)</summary>

**정답**: `t1()` → `"TC"`, `t2()` → `1`, `t3()` → `3`

`return 식;`을 만나면 ① 식의 값을 계산해 **반환 상자에 넣고** ② `finally`를 실행한 뒤 ③ 상자 안의 값을 돌려준다.

| 단계 (`t1`) | 실행 | `sb` | 반환 상자 |
|:-:|---|---|---|
| 1 | `append("T")` → 예외 → catch `append("C")` | `TC` | |
| 2 | `return sb.toString()` → 새 문자열 `"TC"` 생성 | `TC` | `"TC"` |
| 3 | finally `append("F")` (`sb`만 바뀜) | `TCF` | `"TC"` |
| 4 | 반환 | | **`"TC"`** |

- `t2`: `x`(1)를 반환 상자에 넣은 뒤 `finally`에서 `x = 2`로 바꿔도 상자 안의 `1`이 반환된다.
- `t3`: `finally` 안의 `return 3`이 반환 상자를 `3`으로 덮어쓴다(예외까지 삼켜 실무에서는 금지).

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
try {
    try { int z = 1 / 0; }
    finally { System.out.print("inner-finally "); }
} catch (ArithmeticException e) {
    System.out.println("outer " + e.getMessage());
}
```

<details><summary>풀이</summary>

`inner-finally outer / by zero` — 안쪽 `try`에 `catch`가 없어 `finally`만 실행된 뒤 예외가 바깥으로 전달된다.

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
static void a() { b(); System.out.print("a-end "); }
static void b() { int[] arr = new int[1]; arr[1] = 0; }

try { a(); }
catch (ArrayIndexOutOfBoundsException e) {
    System.out.println("caught " + e.getClass().getSimpleName());
}
```

<details><summary>풀이 (호출 스택 전파)</summary>

**정답**: `caught ArrayIndexOutOfBoundsException`

```text
main ─호출─▶ a() ─호출─▶ b()   arr[1] ✖ 예외 발생
                          │ b에 catch 없음 → b 즉시 종료
              a() ◀───────┘ a에도 catch 없음 → "a-end" 출력 못 하고 종료
main ◀────────┘ try-catch 있음 → 여기서 잡힘
```

`getSimpleName()`은 패키지명을 뺀 클래스 이름만 돌려준다.

</details>

**08.** 다음 코드의 실행 결과를 쓰시오.

```java
static int parse(String s) {
    try { return Integer.parseInt(s); }
    catch (NumberFormatException e) { return -1; }
}
System.out.println(parse("12") + parse("x") + parse(""));
```

<details><summary>풀이</summary>

`10` (12 + (-1) + (-1))

</details>

**09.** `catch (Exception e)` 하나로 모든 예외를 잡는 것의 문제점을 쓰시오.

<details><summary>풀이</summary>

어떤 예외인지 구별하지 못해 상황에 맞게 처리할 수 없고, 예상하지 못한 버그(예: `NullPointerException`)까지 조용히 삼켜 원인을 찾기 어려워진다. 처리할 수 있는 구체적인 예외만 잡는다.

</details>

**10.** `Exception e = new Exception("msg");`일 때 `e.getMessage()`와 `e.toString()`의 결과를 쓰시오.

<details><summary>풀이</summary>

`msg`, `java.lang.Exception: msg`

</details>

**11.** 다음 코드의 실행 결과를 쓰시오.

```java
static int test(String s) {
    try {
        int n = Integer.parseInt(s);
        return 10 / n;
    } catch (NumberFormatException e) {
        System.out.print("NFE "); return -1;
    } catch (ArithmeticException e) {
        System.out.print("AE "); return -2;
    } finally {
        System.out.print("F ");
    }
}

System.out.println(test("5"));
System.out.println(test("x"));
System.out.println(test("0"));
```

<details><summary>풀이</summary>

```text
F 2
NFE F -1
AE F -2
```

`finally`는 `return` 값이 정해진 뒤 메소드가 끝나기 전에 실행된다. `test("x")`는 `parseInt`에서 `NumberFormatException`, `test("0")`은 `10 / 0`에서 `ArithmeticException`이 난다.

</details>

**12.** 다음 코드의 실행 결과를 쓰시오.

```java
static int g() {
    try { System.out.print("T "); return 1; }
    finally { System.out.print("F "); }
}
System.out.println(g());
```

<details><summary>풀이</summary>

`T F 1` — `T ` 출력 → 반환값 `1` 메모 → `finally`에서 `F ` 출력 → `println(1)` 실행.

</details>

**13.** 다음 코드의 실행 결과를 쓰시오.

```java
try {
    String s = null;
    s.length();
} catch (ArithmeticException e) { System.out.print("A"); }
  catch (RuntimeException e)    { System.out.print("R"); }
  catch (Exception e)           { System.out.print("E"); }
  finally                       { System.out.println("F"); }
```

<details><summary>풀이</summary>

`RF` — `s.length()`에서 `NullPointerException`이 나고, 위에서부터 처음 맞는 부모 타입 `RuntimeException` catch **하나만** 실행된 뒤 `finally`가 실행된다.

</details>

---

[🏠 11주차 학습 가이드](../README.md) · **[📖 강의 노트](11-1-exception-handling-basics-order.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 11주차 학습 가이드: 예외 처리](../README.md) · 다음: [11-2. 예외처리 2: checked 예외 · unchecked 예외 · 사용자 정의 예외 ▶](11-2-checked-unchecked-custom-exceptions.md)
