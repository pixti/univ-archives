# 5. 예외 처리 (11주차)

[🏠 기말 대비 목록](README.md) · [◀ 4. 추상 클래스 · 인터페이스 · 바인딩](4-abstract-interface-binding.md) · 다음: [6. 지네릭과 컬렉션 ▶](6-generics-collections.md)

---

**출제 안내**: 11강 퀴즈 4문항은 **문자열을 throw할 수 없는 이유 · throw / throws 빈칸 · 사용자 정의 예외 · catch 순서**였다. 실행 결과 문제는 **finally와 return**이 가장 자주 나온다.

> 📝 **꼭 풀 것**: 문제 2(★ 빈칸 ①\~⑤), 문제 4(catch 순서), 문제 5 · 6(finally 출력)

## 먼저 외울 것

```text
       Object
         ↑
     Throwable                 ← throw / catch 할 수 있는 최상위
      ↗     ↖
  Error   Exception            ← Error: 복구 불가 (OutOfMemoryError)
             ↑
       RuntimeException        ← 이것과 그 자식만 unchecked
```

| 분류 | 예 | 처리 강제 |
|---|---|---|
| **checked** (`Exception`의 자식 중 `RuntimeException` 계열이 아닌 것) | `IOException`, `FileNotFoundException`, `ClassNotFoundException` | **try-catch 또는 throws 필수** (없으면 컴파일 오류) |
| **unchecked** (`RuntimeException`과 그 자식) | `ArithmeticException`, `NullPointerException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`, `ClassCastException`, `IllegalArgumentException` | 강제하지 않음 |

| 키워드 | 위치 | 하는 일 |
|---|---|---|
| `throw` | 메소드 **몸체 안** | 예외 객체를 직접 던진다: `throw new 예외();` |
| `throws` | 메소드 **선언부** | 이 메소드가 던질 수 있는 예외를 알리고 호출한 쪽에 떠넘긴다 |

- catch는 위에서부터 검사한다. **자식 예외를 먼저**, 부모 예외를 나중에(반대면 컴파일 오류)
- `finally`는 `return`이 있어도 **반드시** 실행된다. 돌려줄 값은 `finally` 전에 정해지고, `finally`에 `return`이 있으면 그 값이 덮어쓴다.
- 사용자 정의 예외: `extends Exception`(checked) 또는 `extends RuntimeException`(unchecked). 메시지는 **`super(msg)`**로 넘기고 `getMessage()`로 꺼낸다.
- `e.getMessage()` → `msg`, `e.toString()` · `println(e)` → `java.lang.Exception: msg`

![finally와 return의 실행 순서](../week11-exceptions/1-lecture/images/finally-return.svg)

## 문제 1. 문자열은 왜 throw할 수 없나 (퀴즈 1번)

> 다음 코드에서 try 블록에서 던진 것을 catch 블록에서 잡을 수 없는 이유를 쓰고 고치시오.
>
> ```java
> try {
>     throw "하드디스크가 가득 찼습니다.";
> } catch (String s) {
>     System.out.println(s);
> }
> ```

<details><summary><b>정답 보기</b></summary>

`throw` · `catch`에는 **`Throwable`과 그 자식 클래스(`Error`, `Exception`)의 객체만** 쓸 수 있다. `String`은 `Throwable`을 상속하지 않아서 던질 수도 잡을 수도 없다(`String cannot be converted to Throwable`).

```java
try {
    throw new Exception("하드디스크가 가득 찼습니다.");
} catch (Exception e) {
    System.out.println(e.getMessage());
}
```

- ⚠ C++은 아무 타입이나 던질 수 있어서 헷갈린다. 자바는 `Throwable`만 된다.

</details>

## 문제 2. throw / throws 빈칸 (★ 퀴즈 2번)

> `process()`가 `FileNotFoundException` 또는 `ArithmeticException`을 발생시키고, 이것을 `main()`에서 처리한다. 빈칸을 채우시오.
>
> ```java
> public static void main(String[] args) {
>     try {
>         process();
>     }
>     catch (______①______) { ... }
>     catch (______②______) { ... }
> }
> public static void process() ______③______ {
>     int x = 3;
>     if (x > 0) ______④______   // FileNotFoundException 예외를 발생
>     else       ______⑤______   // ArithmeticException 예외를 발생
> }
> ```

<details><summary><b>정답 보기</b></summary>

| 빈칸 | 답 |
|:-:|---|
| ① | `FileNotFoundException e` |
| ② | `ArithmeticException e` (①과 순서가 바뀌어도 된다. 서로 상속 관계가 아니다) |
| ③ | `throws FileNotFoundException, ArithmeticException` |
| ④ | `throw new FileNotFoundException();` |
| ⑤ | `throw new ArithmeticException();` |

- ③에서 `FileNotFoundException`은 **checked**라 반드시 적는다. `ArithmeticException`은 unchecked라 생략해도 컴파일되지만, 문제 의도상 둘 다 적는다.
- ④ · ⑤는 `new`로 객체를 만들어 `throw` 한다. `new FileNotFoundException();`만 쓰면 객체만 만들고 던지지 않는다.
- `process()` 안에서 try-catch로 직접 처리하면 `throws`가 필요 없다. 문제는 "main에서 처리"이므로 떠넘긴다.
- ⚠ 원래 문제는 `public void process()`(static 아님)였다. static `main`에서 바로 부르려면 static이어야 한다.

</details>

## 문제 3. 사용자 정의 예외 (퀴즈 3번)

> 월급의 세금을 계산하는 메소드에 사용자 정의 예외 `NegativeSalary`를 적용하시오. 월급이 0 이하이면 예외를 던지고, `main`에서 잡아 메시지 `"임금이 음수입니다!"`를 출력한다.
>
> ```java
> public double getTax(int salary, double rate) {
>     return salary * rate;
> }
> ```

<details><summary><b>정답 보기</b></summary>

```java
class NegativeSalary extends Exception {          // 또는 extends RuntimeException
    public NegativeSalary(String msg) {
        super(msg);                               // 메시지는 부모(Throwable)의 private 필드에 저장된다
    }
}

public static double getTax(int salary, double rate) throws NegativeSalary {
    if (salary > 0)
        return salary * rate;
    else
        throw new NegativeSalary("임금이 음수입니다!");
}

// main
try {
    getTax(-100, 0.1);
} catch (NegativeSalary e) {
    System.out.println(e.getMessage());           // 임금이 음수입니다!
}
```

- 일반 클래스는 던질 수 없으므로 `Exception` 또는 `RuntimeException`을 **상속**해야 한다.
- `extends Exception`이면 checked → `throws NegativeSalary` **필수**. `extends RuntimeException`이면 생략 가능
- 메시지를 저장하는 필드는 부모의 `private`이라 자식이 직접 못 넣는다. 그래서 **`super(msg)`**로 부모 생성자에 넘긴다.
- 다른 방법: 생성자 대신 `public String toString() { return "예외 발생: 월급은 0보다 커야 합니다."; }`를 재정의하고 `println(e)`로 출력한다.

</details>

## 문제 4. catch 순서 (퀴즈 4번)

> 다음 코드에서 논리적으로 잘못된 부분을 지적하시오.
>
> ```java
> try { ... }
> catch (Exception e) { ... }
> catch (IOException e) { ... }
> ```

<details><summary><b>정답 보기</b></summary>

부모 예외 `Exception`이 자식 예외 `IOException`보다 **위**에 있다. `IOException`이 나도 첫 번째 `catch(Exception e)`가 모두 잡으므로(업캐스팅) 두 번째 catch에는 **절대 도달할 수 없다**. 컴파일러는 이를 오류로 처리한다(`exception IOException has already been caught`).

→ **자식(`IOException`)을 먼저**, 부모(`Exception`)를 마지막에 쓴다.

</details>

## 문제 5. finally 실행 결과 (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> static int f(int n) {
>     try {
>         if (n == 0) throw new ArithmeticException();
>         return 1;
>     } catch (ArithmeticException e) {
>         return 2;
>     } finally {
>         System.out.print("F ");
>     }
> }
>
> System.out.println(f(0) + " " + f(1));
> try {
>     int[] arr = new int[2];
>     arr[2] = 1;
>     System.out.println("x");
> } catch (ArrayIndexOutOfBoundsException e) {
>     System.out.println("AIOOBE");
> } finally {
>     System.out.println("fin");
> }
> ```

<details><summary><b>풀이 보기</b></summary>

```text
F F 2 1
AIOOBE
fin
```

- `println`의 인자 `f(0) + " " + f(1)`을 **모두 계산하는 동안** `F `가 두 번 먼저 출력된다. 그 뒤 `2 1`
- 예외가 난 줄 다음 문장(`println("x")`)은 실행되지 않는다.

</details>

## 문제 6. finally와 return (연습)

> 각 메소드의 반환값을 쓰시오.
>
> ```java
> static String t1() {
>     StringBuilder sb = new StringBuilder();
>     try { sb.append("T"); throw new RuntimeException(); }
>     catch (RuntimeException e) { sb.append("C"); return sb.toString(); }
>     finally { sb.append("F"); }
> }
> static int t2() { int x = 1; try { return x; } finally { x = 2; } }
> static int t3() { try { return 1; } finally { return 3; } }
> ```

<details><summary><b>풀이 보기</b></summary>

`t1()` → `"TC"`, `t2()` → `1`, `t3()` → `3`

- 돌려줄 값은 `finally` **전에** 정해진다. `t1`은 `toString()`으로 이미 `"TC"` 문자열을 만들었고, `t2`는 1을 정해 둔 뒤 `x`를 바꿨다.
- `finally`에 `return`이 있으면 그 값이 **덮어쓴다**(`t3`).

</details>

## 문제 7. 예외의 전파 (연습)

> 각 코드의 출력 결과를 쓰시오.
>
> ```java
> // ❶
> static void a() { b(); System.out.print("a-end "); }
> static void b() { int[] arr = new int[1]; arr[1] = 0; }
> try { a(); }
> catch (ArrayIndexOutOfBoundsException e) {
>     System.out.println("caught " + e.getClass().getSimpleName());
> }
>
> // ❷
> try {
>     try { int z = 1 / 0; }
>     finally { System.out.print("inner-finally "); }
> } catch (ArithmeticException e) {
>     System.out.println("outer " + e.getMessage());
> }
> ```

<details><summary><b>풀이 보기</b></summary>

❶ `caught ArrayIndexOutOfBoundsException` — `b()`에서 처리하지 않은 예외가 `a()`로, 다시 `main`의 try로 전달된다. `a-end`는 출력되지 않는다.

❷ `inner-finally outer / by zero` — 안쪽 try에 catch가 없어 `finally`만 실행된 뒤 예외가 바깥으로 간다.

![throws로 선언한 예외의 전파](../week11-exceptions/1-lecture/images/exception-propagation.svg)

</details>

## 문제 8. checked / unchecked 분류 (연습)

> ❶ 다음 예외를 checked와 unchecked로 나누시오.
> `IOException`, `NullPointerException`, `FileNotFoundException`, `ArithmeticException`, `ClassNotFoundException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`
>
> ❷ `RuntimeException`의 처리를 강제하지 않는 이유를 쓰시오.

<details><summary><b>풀이 보기</b></summary>

❶

- checked: `IOException`, `FileNotFoundException`, `ClassNotFoundException`
- unchecked: `NullPointerException`, `ArithmeticException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`

❷ 나눗셈 · 배열 접근처럼 코드 어디서나 날 수 있어서, 강제하면 모든 줄에 try-catch를 써야 한다. 프로그래머가 코드를 올바르게 작성해 **예방**할 문제로 본다.

</details>

## 문제 9. 사용자 정의 예외의 실행 결과 (연습)

> `bal`은 처음에 100이다. 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> class InsufficientException extends Exception {
>     int need;
>     InsufficientException(String m, int need) { super(m); this.need = need; }
> }
> static void withdraw(int a) throws InsufficientException {
>     if (a > bal) throw new InsufficientException("잔액 부족", a - bal);
>     bal -= a;
> }
>
> try {
>     withdraw(30);
>     withdraw(100);
>     withdraw(10);
> } catch (InsufficientException e) {
>     System.out.println(e.getMessage() + " " + e.need + " " + bal);
> }
> Exception ex = new Exception("msg");
> System.out.println(ex.getMessage() + " / " + ex);
> ```

<details><summary><b>풀이 보기</b></summary>

```text
잔액 부족 30 70
msg / java.lang.Exception: msg
```

- 첫 출금 후 잔액 70, 두 번째에서 30이 모자라 예외. 세 번째 `withdraw(10)`은 실행되지 않는다.
- `toString()`은 `클래스 전체 이름: 메시지`

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 4. 추상 클래스 · 인터페이스 · 바인딩](4-abstract-interface-binding.md) · 다음: [6. 지네릭과 컬렉션 ▶](6-generics-collections.md)
