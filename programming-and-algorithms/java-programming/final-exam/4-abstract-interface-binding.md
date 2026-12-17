# 4. 추상 클래스 · 인터페이스 · 바인딩 · 형변환 (10주차 ②)

[🏠 기말 대비 목록](README.md) · [◀ 3. 상속](3-inheritance.md) · 다음: [5. 예외 처리 ▶](5-exceptions.md)

---

**출제 안내**: 10강 퀴즈 O/X의 (5)\~(9)가 추상 클래스 · 인터페이스였다. 퀴즈 3번 추가 정리에서 **"자바는 동적 바인딩인가?"**, **업캐스팅**을 다뤘다. 실행 결과 문제는 "필드는 변수 타입, 메소드는 실제 객체"를 묻는 형태가 가장 자주 나온다.

> 📝 **꼭 풀 것**: 문제 1(★ O/X), 문제 5(바인딩 출력), 문제 7(형변환 구분)

## 먼저 외울 것

| 구분 | 추상 클래스 | 인터페이스 |
|---|---|---|
| 상속 | `extends`, **하나만** | `implements`, **여러 개** |
| 객체 생성 | ❌ `new` 불가 | ❌ `new` 불가 |
| 필드 | 일반 필드 가능 | **`public static final` 상수만** (선언 때 초기화) |
| 메소드 | 추상 + 일반 메소드 | 추상(`public abstract`), `default`, `static` (Java 8+) |
| 생성자 | 있음 | 없음 |
| 관계 | is-a (공통 필드 · 구현 물려주기) | can-do (기능 규격) |

![추상 클래스와 인터페이스](../week10-inheritance/1-lecture/images/abstract-vs-interface.svg)

| 무엇으로 정해지나 | 컴파일 타입 (변수 타입) | 실제 객체 |
|---|:-:|:-:|
| 인스턴스 메소드 (재정의) | | ✅ 동적 바인딩 |
| 필드 | ✅ | |
| static 메소드 | ✅ | |
| 어느 오버로딩을 고를지 | ✅ (인자의 컴파일 타입) | |
| 호출할 수 있는 메소드 목록 | ✅ (변수 타입에 있어야 함) | |

![필드는 정적 바인딩, 메소드는 동적 바인딩](../week10-inheritance/1-lecture/images/dynamic-binding.svg)

- 추상 메소드를 하나라도 가지면 클래스도 `abstract`. 추상 메소드는 몸체 `{ }`가 없다.
- 인터페이스 메소드는 `public`이라 구현할 때도 **`public`**을 붙여야 한다(안 붙이면 접근 범위를 좁힌 것).
- 업캐스팅(자식 → 부모 타입)은 자동, 다운캐스팅은 `(자식타입)` 명시 + **원래 그 타입일 때만** 성공(아니면 `ClassCastException`)
- 자바는 **정적 타입** 언어이고, 재정의된 메소드 호출만 **동적 바인딩**이다.

> ⚡ **바인딩 문제 한 줄 공식**: `A a = new B();`에서 **"컴파일은 왼쪽(A), 메소드 실행은 오른쪽(B)"**. 단, 필드 · static은 끝까지 왼쪽(A).
>
> 비유: 변수 타입은 **리모컨의 버튼 목록**, 실제 객체는 **TV 본체**이다. 리모컨(A)에 없는 버튼은 누를 수 없고(컴파일 오류), 누른 버튼에 반응하는 것은 TV 본체(B)이다.

## 문제 1. O/X (★ 퀴즈 2번 (5)\~(9))

> (5) 추상 메소드를 포함하는 클래스는 반드시 추상 클래스로 선언되어야 한다.
> (6) 추상 클래스를 상속할 경우, 자식 클래스도 추상 클래스로 선언하든지 아니면 부모 클래스의 추상 메소드를 재정의해 주면 된다.
> (7) 인터페이스 안에는 필드는 올 수 없고 추상 메소드만 올 수 있다.
> (8) 인터페이스에는 정적 메소드는 올 수 있다.
> (9) 인터페이스에는 일반 필드는 허용되지 않지만 `final` 필드는 허용이 된다. 그래서 일반 필드처럼 선언해도 내부적으로 `final`로 취급이 되며, 그래서 필드 선언 시 초기화해야 한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| | 답 | 이유 |
|:-:|:-:|---|
| (5) | **O** | 미완성 설계도라 `abstract`를 붙이지 않으면 컴파일 오류 |
| (6) | **O** | 추상 메소드를 모두 구현해 일반 클래스가 되거나, 남겨 두고 자신도 `abstract` |
| (7) | **X** | 상수 필드(`public static final`)가 올 수 있고, `default` · `static` 메소드도 올 수 있다. |
| (8) | **O** | Java 8부터. `인터페이스이름.메소드()`로 호출 |
| (9) | **O** | `int MAX = 10;` → `public static final int MAX = 10;`. 바꿀 수 없으므로 선언할 때 초기화 |

**(7) · (8) · (9)를 한 번에 보여 주는 인터페이스**

```java
interface Calc {
    int MAX = 10;                                   // (9) = public static final int MAX = 10;
    int add(int a, int b);                          //     = public abstract int add(...);
    default int twice(int a) { return add(a, a); }  // (7) 추상 메소드가 아닌 것도 온다
    static int zero() { return 0; }                 // (8) 호출: Calc.zero()
}
```

**(6)의 두 가지 선택**

```java
abstract class Shape { abstract double area(); }
class Circle extends Shape { double area() { return 3.14; } }   // ① 모두 구현 → 일반 클래스
abstract class Polygon extends Shape { }                         // ② 구현 안 함 → 자신도 abstract
```

- (1)\~(4)는 [3번 문서 문제 2](3-inheritance.md#문제-2-ox--퀴즈-2번-14)에 있다. 전체 답: **X X X O O O X O O**

</details>

## 문제 2. 추상 클래스의 오류 (연습)

> 다음 코드의 오류를 모두 쓰시오.
>
> ```java
> abstract class Shape {
>     abstract double area() { return 0; }
> }
> class Circle extends Shape { }
> Shape s = new Shape();
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

| 번호 | 줄 | 오류 | 고치기 |
|:-:|---|---|---|
| 1 | `abstract double area() { return 0; }` | 추상 메소드는 몸체를 가질 수 없다 | `abstract double area();` |
| 2 | `class Circle extends Shape { }` | 상속받은 추상 메소드 `area()`를 구현하지 않았다 | `double area() { ... }` 구현 또는 `abstract class Circle` |
| 3 | `new Shape()` | 추상 클래스는 객체를 만들 수 없다 | `Shape s = new Circle();` (업캐스팅) |

```java
abstract class Shape {
    abstract double area();
}
class Circle extends Shape {
    double r = 1;
    double area() { return 3.14 * r * r; }
}
Shape s = new Circle();       // 변수 타입으로는 추상 클래스를 쓸 수 있다
```

- ⚠ 추상 클래스는 **`new`만 불가**하고 **변수 타입으로는 쓸 수 있다**. `Shape s;`는 정상이다.

</details>

## 문제 3. 추상 클래스 vs 인터페이스 (연습)

> ❶ 두 가지의 공통점과 차이점을 쓰시오.
> ❷ 각 상황에 알맞은 것을 고르시오. (a) `Dog`, `Cat`이 공통 필드 `name`, `age`와 공통 메소드 `sleep()`을 물려받고 `sound()`만 각자 만든다. (b) 관계없는 `Bird`, `Airplane`, `Drone`이 모두 `fly()` 기능을 가져야 한다.
> ❸ 인터페이스 `Flyable { void fly(); }`와 `Swimmable { void swim(); }`를 모두 구현하는 `Duck`을 작성하시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ 공통점: 객체를 직접 만들 수 없고, 자식(구현) 클래스가 추상 메소드를 모두 구현해야 객체를 만든다. 둘 다 변수 타입으로 써서 다형성을 만든다.

차이점: 위 "먼저 외울 것"의 표(상속 개수, 필드, 생성자, 관계)

❷

| 상황 | 답 | 판단 근거 |
|---|---|---|
| (a) | 추상 클래스 `Animal` | 공통 **필드**와 **구현된 메소드**(`sleep()`)를 물려줘야 한다 → 인터페이스는 일반 필드를 못 가진다 |
| (b) | 인터페이스 `Flyable` | 서로 **관계없는** 클래스들이 같은 **기능**만 공유한다. `Bird`는 이미 `Animal`을 상속할 수 있으므로 단일 상속인 추상 클래스로는 곤란 |

❸

```java
class Duck implements Flyable, Swimmable {
    public void fly()  { System.out.println("날기"); }     // public 필수
    public void swim() { System.out.println("헤엄"); }
}
```

- ⚠ `void fly() { ... }`처럼 `public`을 빼면 인터페이스의 `public`보다 좁아져 **컴파일 오류**이다.

</details>

## 문제 4. default 메소드와 재정의 (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> interface Shape {
>     double area();
>     default String info() { return "도형 " + area(); }
> }
> abstract class Base implements Shape {
>     abstract String name();
>     public String info() { return name() + ":" + area(); }
> }
> class Rect extends Base {
>     double w, h;
>     Rect(double w, double h) { this.w = w; this.h = h; }
>     public double area() { return w * h; }
>     String name() { return "Rect"; }
> }
>
> Shape s = new Rect(2, 3);
> System.out.println(s.area() + " " + s.info());
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `6.0 Rect:6.0`

**① 메소드별로 "어느 클래스의 것이 실행되나" 표를 그린다**

| 메소드 | `Shape` | `Base` | `Rect` | 실제 실행 |
|---|:-:|:-:|:-:|---|
| `area()` | 추상 | — | **구현** | `Rect.area()` |
| `info()` | default | **재정의** | — | `Base.info()` (가장 아래쪽 구현) |
| `name()` | — | 추상 | **구현** | `Rect.name()` |

**② 따라가기**

1. `s.area()` → `Rect.area()` → 2.0 × 3.0 = `6.0` (`double`이라 `.0`이 붙는다)
2. `s.info()` → `Base.info()` → `name()` + `":"` + `area()` → `"Rect"` + `":"` + `6.0` → `Rect:6.0`
3. `6.0 + " " + "Rect:6.0"` → `6.0 Rect:6.0`

- ⚠ `default` 메소드는 "기본 구현"일 뿐이므로, 구현 클래스(`Base`)가 재정의하면 그 버전이 우선한다. `도형 6.0`은 오답이다.
- ⚠ `new Rect(2, 3)`의 `int` 인자는 `double` 매개변수로 자동 형변환된다 → `w = 2.0`

</details>

## 문제 5. 필드 · static은 변수 타입, 메소드는 실제 객체 (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> class A {
>     int v = 1;
>     void show() { System.out.print("A" + v + " "); }
>     static void s() { System.out.print("sA "); }
> }
> class B extends A {
>     int v = 2;
>     void show() { System.out.print("B" + v + " "); }
>     static void s() { System.out.print("sB "); }
> }
>
> A a = new B();
> a.show();
> System.out.print(a.v + " ");
> a.s();
> System.out.println(((B) a).v);
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `B2 1 sA 2`

**① 객체 안의 모습**

```text
a (타입 A) ──▶ ┌─ B 객체 ─────────────┐
               │ A 부분:  v = 1       │  ← A 타입으로 보면 이 v
               │ B 부분:  v = 2       │  ← B 타입으로 보면 이 v
               │ show() → B의 것       │  ← 재정의되어 하나로 덮임
               └──────────────────────┘
```

필드 `v`는 재정의되지 않고 **두 개가 공존**한다(필드 숨김). 메소드 `show()`는 재정의되어 B의 것 하나만 쓰인다.

**② 한 줄씩 따라가기**

| 문장 | 종류 | 기준 | 결과 |
|---|---|---|---|
| `a.show()` | 인스턴스 메소드 | **실제 객체 B** | `B.show()` 실행, 그 안의 `v`는 B 클래스 코드이므로 B의 `v` → `B2 ` |
| `a.v` | 필드 | **변수 타입 A** | A의 `v` → `1 ` |
| `a.s()` | static 메소드 | **변수 타입 A** | `A.s()` → `sA ` |
| `((B) a).v` | 필드 | 변수 타입이 **B**로 바뀜 | B의 `v` → `2` |

- ⚠ `a.show()`를 `B1`이라고 쓰는 실수가 많다. `show()` 안의 `v`는 **그 메소드가 선언된 클래스(B)** 기준으로 정해진다.
- static 메소드는 재정의가 아니라 **숨김(hiding)**이다. 그래서 `@Override`를 붙이면 오류이다.

</details>

## 문제 6. 오버로딩 + 오버라이딩 (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> class P {
>     void f(Object o) { System.out.print("P.obj "); }
>     void f(String s) { System.out.print("P.str "); }
> }
> class C extends P {
>     @Override void f(Object o) { System.out.print("C.obj "); }
> }
>
> P p = new C();
> Object o = "x";
> p.f("x");
> p.f(o);
> p.f(1);
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `P.str C.obj C.obj `

**① 2단계로 나눠 푼다**

- **1단계 (컴파일 시점)**: 변수 타입 `P`의 메소드 중 **인자의 선언 타입**에 가장 잘 맞는 오버로딩을 고른다.
- **2단계 (실행 시점)**: 고른 시그니처를 실제 객체 `C`가 재정의했으면 `C`의 것을 실행한다.

**② 호출별 따라가기**

| 호출 | 인자의 컴파일 타입 | 1단계: 고른 시그니처 | 2단계: `C`가 재정의? | 출력 |
|---|---|---|:-:|---|
| `p.f("x")` | `String` | `f(String)` | X | `P.str ` |
| `p.f(o)` | `Object` (실제는 String이지만 **무시**) | `f(Object)` | O | `C.obj ` |
| `p.f(1)` | `int` → `Integer`로 박싱 | `f(Object)` | O | `C.obj ` |

- ⚠ `p.f(o)`에서 `o`의 실제 값이 문자열이라고 `f(String)`을 고르면 틀린다. **오버로딩 선택은 선언 타입**, 실제 객체를 보는 것은 재정의뿐이다.

</details>

## 문제 7. 형변환 구분 (연습)

> `Dog extends Animal`, `Cat extends Animal`일 때 컴파일 오류 / 실행 중 예외 / 정상을 구분하시오.
>
> 1. `Animal a = new Dog(); Dog d = (Dog) a;`
> 2. `Animal a = new Cat(); Dog d = (Dog) a;`
> 3. `Dog d = new Dog(); Cat c = (Cat) d;`
> 4. `Animal a = new Dog(); a.fetch();` (`fetch`는 `Dog`에만 있음)
> 5. `Object o = "hi"; Integer i = (Integer) o;`

<details><summary><b>정답 · 풀이 보기</b></summary>

**판별 순서도**

```text
① 컴파일러: 두 타입이 상속 관계(위아래)인가?   ── 아니다 ──▶ 컴파일 오류
                      │ 그렇다
② 컴파일러: 변수 타입에 그 메소드가 있는가?     ── 없다 ────▶ 컴파일 오류
                      │ 있다
③ 실행 시: 실제 객체가 그 타입(또는 자식)인가?  ── 아니다 ──▶ ClassCastException
                      │ 그렇다
                    정상
```

| 번호 | 변수 타입 → 목표 | 실제 객체 | 판정 | 이유 |
|:-:|---|---|---|---|
| 1 | `Animal` → `Dog` | `Dog` | **정상** | 원래 `Dog`였던 것을 되돌림 |
| 2 | `Animal` → `Dog` | `Cat` | **실행 중 `ClassCastException`** | 컴파일은 통과(위아래 관계), 실행 때 실제가 `Cat` |
| 3 | `Dog` → `Cat` | `Dog` | **컴파일 오류** | 형제 관계는 형변환 불가 |
| 4 | `Animal`로 `fetch()` 호출 | `Dog` | **컴파일 오류** | 리모컨(`Animal`)에 `fetch` 버튼이 없다 → `((Dog) a).fetch()` |
| 5 | `Object` → `Integer` | `String` | **실행 중 `ClassCastException`** | 실제 객체가 `String` |

- 안전한 다운캐스팅: `if (a instanceof Dog) { Dog d = (Dog) a; }` 또는 Java 16+ `if (a instanceof Dog d) { ... }`

</details>

## 문제 8. Wrapper 클래스 (연습)

> 다음 코드의 출력 결과를 쓰시오. 마지막 두 줄은 어떻게 되는가?
>
> ```java
> Integer i1 = 127, i2 = 127, i3 = 128, i4 = 128;
> System.out.println((i1 == i2) + " " + (i3 == i4) + " " + i3.equals(i4));
> Integer n = 10;
> int m = n + 5;
> System.out.println(m + " " + Integer.parseInt("12") * 2 + " " + Double.valueOf(2.5).intValue());
> Integer nul = null;
> int bad = nul;
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

```text
true false true
15 24 2
```

마지막 줄에서 `null`을 언박싱해 **`NullPointerException`**

**식마다 따라가기**

| 식 | 내부 동작 | 값 |
|---|---|---|
| `i1 == i2` | `Integer.valueOf(127)` 둘 다 **캐시된 같은 객체** → 참조 비교 | `true` |
| `i3 == i4` | 128은 캐시 범위(-128\~127) 밖 → **새 객체 두 개** → 참조 비교 | `false` |
| `i3.equals(i4)` | 값 비교 128 == 128 | `true` |
| `n + 5` | `n.intValue() + 5` (언박싱) | `15` |
| `Integer.parseInt("12") * 2` | 문자열 → `int` 12, × 2 | `24` |
| `Double.valueOf(2.5).intValue()` | 소수점 **버림** | `2` |
| `int bad = nul;` | `nul.intValue()` → `null`에 메소드 호출 | `NullPointerException` |

- 박싱: `Integer a = 10;`(`Integer.valueOf(10)`), 언박싱: `int b = a;`(`a.intValue()`)
- ⚠ Wrapper끼리는 **`equals()`**로 비교한다. `==`는 127까지만 우연히 맞는다.

</details>

## 문제 9. 익명 클래스 (연습)

> ❶ 익명 클래스로 `Runnable`을 구현해 `"실행"`을 출력하는 객체를 만들고 실행하시오.
> ❷ 문자열 길이 순으로 정렬하는 `Comparator<String>`을 익명 클래스로 만들어 `{"ccc", "a", "bb"}`를 정렬하고 결과를 쓰시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

```java
Runnable r = new Runnable() {
    @Override
    public void run() { System.out.println("실행"); }
};
r.run();

String[] arr = {"ccc", "a", "bb"};
Arrays.sort(arr, new Comparator<String>() {
    public int compare(String x, String y) { return x.length() - y.length(); }
});
System.out.println(Arrays.toString(arr));    // [a, bb, ccc]
```

**익명 클래스 = "클래스 선언 + 객체 생성"을 한 번에**

```java
// 이름 있는 클래스로 풀어 쓰면
class MyTask implements Runnable {
    public void run() { System.out.println("실행"); }
}
Runnable r = new MyTask();
```

**`compare`의 반환값 규칙**

| `compare(x, y)` 결과 | 의미 |
|---|---|
| 음수 | `x`가 앞 |
| 0 | 같음 |
| 양수 | `y`가 앞 |

- 길이 1(`a`) < 2(`bb`) < 3(`ccc`) → `[a, bb, ccc]`
- 이름 없는 클래스를 선언과 동시에 객체로 만든다. 한 번만 쓰는 구현에 알맞다. 컴파일하면 `바깥클래스$1.class`
- 람다로 줄이면: `Arrays.sort(arr, (x, y) -> x.length() - y.length());`

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 3. 상속](3-inheritance.md) · 다음: [5. 예외 처리 ▶](5-exceptions.md)
