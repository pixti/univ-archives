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

## 문제 1. O/X (★ 퀴즈 2번 (5)\~(9))

> (5) 추상 메소드를 포함하는 클래스는 반드시 추상 클래스로 선언되어야 한다.
> (6) 추상 클래스를 상속할 경우, 자식 클래스도 추상 클래스로 선언하든지 아니면 부모 클래스의 추상 메소드를 재정의해 주면 된다.
> (7) 인터페이스 안에는 필드는 올 수 없고 추상 메소드만 올 수 있다.
> (8) 인터페이스에는 정적 메소드는 올 수 있다.
> (9) 인터페이스에는 일반 필드는 허용되지 않지만 `final` 필드는 허용이 된다. 그래서 일반 필드처럼 선언해도 내부적으로 `final`로 취급이 되며, 그래서 필드 선언 시 초기화해야 한다.

<details><summary><b>정답 보기</b></summary>

| | 답 | 이유 |
|:-:|:-:|---|
| (5) | **O** | 미완성 설계도라 `abstract`를 붙이지 않으면 컴파일 오류 |
| (6) | **O** | 추상 메소드를 모두 구현해 일반 클래스가 되거나, 남겨 두고 자신도 `abstract` |
| (7) | **X** | 상수 필드(`public static final`)가 올 수 있고, `default` · `static` 메소드도 올 수 있다. |
| (8) | **O** | Java 8부터. `인터페이스이름.메소드()`로 호출 |
| (9) | **O** | `int MAX = 10;` → `public static final int MAX = 10;`. 바꿀 수 없으므로 선언할 때 초기화 |

- (1)\~(4)는 [3번 문서 문제 2](3-inheritance.md#문제-2-ox-퀴즈-2번-14)에 있다. 전체 답: **X X X O O O X O O**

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

<details><summary><b>풀이 보기</b></summary>

1. 추상 메소드는 몸체를 가질 수 없다 → `abstract double area();`
2. `Circle`이 `area()`를 구현하지 않았다 → 구현하거나 `abstract class Circle`
3. 추상 클래스는 `new Shape()`로 객체를 만들 수 없다.

</details>

## 문제 3. 추상 클래스 vs 인터페이스 (연습)

> ❶ 두 가지의 공통점과 차이점을 쓰시오.
> ❷ 각 상황에 알맞은 것을 고르시오. (a) `Dog`, `Cat`이 공통 필드 `name`, `age`와 공통 메소드 `sleep()`을 물려받고 `sound()`만 각자 만든다. (b) 관계없는 `Bird`, `Airplane`, `Drone`이 모두 `fly()` 기능을 가져야 한다.
> ❸ 인터페이스 `Flyable { void fly(); }`와 `Swimmable { void swim(); }`를 모두 구현하는 `Duck`을 작성하시오.

<details><summary><b>풀이 보기</b></summary>

❶ 공통점: 객체를 직접 만들 수 없고, 자식(구현) 클래스가 추상 메소드를 모두 구현해야 객체를 만든다. 차이점: 위 "먼저 외울 것"의 표(상속 개수, 필드, 생성자)

❷ (a) 추상 클래스 `Animal` (b) 인터페이스 `Flyable`

❸

```java
class Duck implements Flyable, Swimmable {
    public void fly()  { System.out.println("날기"); }     // public 필수
    public void swim() { System.out.println("헤엄"); }
}
```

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

<details><summary><b>풀이 보기</b></summary>

`6.0 Rect:6.0` — `Base`가 `default` 메소드 `info()`를 재정의했으므로 그 버전이 실행된다. `w * h`는 `double`이라 `6.0`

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

<details><summary><b>풀이 보기</b></summary>

`B2 1 sA 2`

- `a.show()` → 실제 객체 `B`의 `show()`(동적 바인딩). 그 안의 `v`는 `B`의 필드 → `B2`
- `a.v` → 변수 타입 `A`의 필드 → `1`
- `a.s()` → static 메소드는 변수 타입 `A` → `sA`
- `((B) a).v` → 변수 타입이 `B`가 되어 `2`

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

<details><summary><b>풀이 보기</b></summary>

`P.str C.obj C.obj `

- **어떤 오버로딩**을 쓸지는 인자의 **컴파일 타입**으로 정한다. `"x"`는 `String` → `f(String)`, `o`는 `Object` → `f(Object)`, `1`은 `Integer`로 박싱 → `f(Object)`
- 그 메소드의 **어느 버전**을 실행할지는 실제 객체(`C`)로 정한다. `f(String)`은 `C`가 재정의하지 않아 `P.str`

</details>

## 문제 7. 형변환 구분 (연습)

> `Dog extends Animal`, `Cat extends Animal`일 때 컴파일 오류 / 실행 중 예외 / 정상을 구분하시오.
>
> 1. `Animal a = new Dog(); Dog d = (Dog) a;`
> 2. `Animal a = new Cat(); Dog d = (Dog) a;`
> 3. `Dog d = new Dog(); Cat c = (Cat) d;`
> 4. `Animal a = new Dog(); a.fetch();` (`fetch`는 `Dog`에만 있음)
> 5. `Object o = "hi"; Integer i = (Integer) o;`

<details><summary><b>풀이 보기</b></summary>

1. 정상
2. 실행 중 `ClassCastException` (실제 객체가 `Cat`)
3. 컴파일 오류 (`Dog`와 `Cat`은 서로 형변환할 수 없는 관계)
4. 컴파일 오류 (변수 타입 `Animal`에 `fetch`가 없다 → `((Dog) a).fetch()`)
5. 실행 중 `ClassCastException` (실제 객체가 `String`). 미리 `o instanceof Integer`로 검사한다.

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

<details><summary><b>풀이 보기</b></summary>

```text
true false true
15 24 2
```

마지막 줄에서 `null`을 언박싱해 **`NullPointerException`**

- 오토박싱은 -128\~127의 `Integer`를 캐시해 같은 객체를 쓴다. 128은 새 객체라 `==`가 `false`. Wrapper는 **`equals()`**로 비교한다.
- 박싱: `Integer a = 10;`(`Integer.valueOf(10)`), 언박싱: `int b = a;`(`a.intValue()`)

</details>

## 문제 9. 익명 클래스 (연습)

> ❶ 익명 클래스로 `Runnable`을 구현해 `"실행"`을 출력하는 객체를 만들고 실행하시오.
> ❷ 문자열 길이 순으로 정렬하는 `Comparator<String>`을 익명 클래스로 만들어 `{"ccc", "a", "bb"}`를 정렬하고 결과를 쓰시오.

<details><summary><b>풀이 보기</b></summary>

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

- 이름 없는 클래스를 선언과 동시에 객체로 만든다. 한 번만 쓰는 구현에 알맞다. 컴파일하면 `바깥클래스$1.class`

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 3. 상속](3-inheritance.md) · 다음: [5. 예외 처리 ▶](5-exceptions.md)
