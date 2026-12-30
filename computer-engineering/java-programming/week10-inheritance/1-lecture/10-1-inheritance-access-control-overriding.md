# 10-1. 상속 1: 상속 및 접근 제어 · 메소드 재정의 · 상위 클래스 생성자 호출 순서

[🏠 10주차 학습 가이드](../README.md) · **[📖 강의 노트](10-1-inheritance-access-control-overriding.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 10주차 학습 가이드: 상속](../README.md) · 다음: [10-2. 상속 2: 추상 클래스 · 추상 메소드 · 인터페이스 ▶](10-2-abstract-classes-interfaces.md)

> 관련 코드: [`code/AccessControlTest.java`](code/AccessControlTest.java), [`code/OtherPackageAccessTest.java`](code/OtherPackageAccessTest.java), [`code/MethodOverridingTest.java`](code/MethodOverridingTest.java), [`code/FinalMethodTest.java`](code/FinalMethodTest.java), [`code/SportsCarTest.java`](code/SportsCarTest.java), [`code/ConstructorOrderTest.java`](code/ConstructorOrderTest.java), [`code/ConstructorChainTest.java`](code/ConstructorChainTest.java), [`2-quiz/InheritanceQuiz.java`](../2-quiz/InheritanceQuiz.java)

**목차**

1. 상속 및 접근 제어
2. 메소드 재정의 (method overriding)
3. final 메소드 상속
4. 상위 클래스 생성자 호출 순서

---

## 1. 상속 및 접근 제어

### 상속이란

- **상속**은 부모 클래스에 정의된 필드와 메소드를 물려받는 것이다.
- 상속받은 클래스의 일부 기능을 **재정의**해서 쓸 수 있다.
- 상속을 통해 **소프트웨어 재사용성**이 높아진다.

| 구분 | 부르는 이름 |
|---|---|
| 기능을 물려주는 클래스 | 부모, 상위, 슈퍼 클래스 |
| 기능을 받는 클래스 | 자식, 하위, 파생 클래스 |

- `extends` 키워드로 부모 클래스를 지정한다.

```java
class Subclass extends Superclass { … }
```

- 접근자에 따라 하위 클래스에서 쓸 수 있는 부모 클래스의 기능이 제한된다.

### 상속의 구조 예: SportsCar

부모 클래스 `Car`를 상속한 `SportsCar`는 다음과 같은 구조다(UML에서 `+`는 public, `-`는 private).

```mermaid
classDiagram
    direction LR
    class Car {
        +speed
        +gear
        +color
        +setGear()
        +speedUp()
        +speedDown()
    }
    class SportsCar {
        -turbo : bool
        +setTurbo()
    }
    Car <|-- SportsCar : extends
    note for SportsCar "Car의 필드 · 메소드는 모두 물려받고<br/>turbo, setTurbo()만 새로 추가"
```

- 자식 클래스에는 새로 필요한 `turbo`와 `setTurbo()`만 쓰면 된다. 나머지는 부모에게서 물려받는다.

- 자바에는 `bool`이 없다. 코드로 옮길 때는 `boolean`을 쓴다. → [`code/SportsCarTest.java`](code/SportsCarTest.java)
- 자식 객체는 부모의 필드와 자기 필드를 **모두** 가진다. 하지만 부모 객체(`new Car()`)에는 `turbo`가 없다.
- 자바는 클래스를 **하나만** `extends`할 수 있다(단일 상속). 여러 부모의 기능이 필요하면 인터페이스를 쓴다(10-2).

### 접근자에 따른 접근 범위

| | `private` | `default` | `protected` | `public` |
|---|:-:|:-:|:-:|:-:|
| 동일 클래스 | O | O | O | O |
| 동일 패키지 하위 클래스 | | O | O | O |
| 동일 패키지 비하위 클래스 | | O | O | O |
| 다른 패키지 내 하위 클래스 | | | O | O |
| 다른 패키지 내 비하위 클래스 | | | | O |

- 7주차에는 같은 패키지 안에서 `private`, `default`, `public`의 차이만 봤다([7-3 필드 접근자](../../week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md#1-필드-접근자)). 상속과 패키지가 들어오면서 `protected`의 의미가 생긴다.

- `default`는 접근자를 **아무것도 쓰지 않은** 경우다. package-private이라고도 한다.
- 같은 패키지 안에서는 `default`와 `protected`의 차이가 없다. 차이는 **다른 패키지의 하위 클래스**에서 생긴다.
  즉 `protected` = `default`(같은 패키지) + 다른 패키지의 하위 클래스.
- 어떤 필드가 package private으로 선언되었다면, 그 필드가 선언된 **자기 자신의 클래스**와 **같은 패키지(같은 디렉터리)** 안의 클래스에서만 직접 접근할 수 있다(퀴즈 1번 (5)).
  - 같은 패키지 내부: 상속 여부와 상관없이 어떤 클래스에서든 직접 접근할 수 있다.
  - 다른 패키지 외부: 절대 직접 접근할 수 없다. 해당 클래스를 상속받은 자식 클래스라도 다른 패키지에 있으면 접근할 수 없다. (다른 패키지의 자식 클래스까지 허용하려면 `protected`를 쓴다)

### (1) 동일 클래스 내 접근 원칙

접근자의 종류와 무관하게 모든 필드 및 메소드에 접근할 수 있다.

```java
class A {
    private int a = 1;
    int b = 5;
    protected int c = 10;
    public int d = 15;
    void test() {
        System.out.println(a);
        System.out.println(b);
        System.out.println(c);
        System.out.println(d);
    }
}
```

### (2) 동일 패키지 내 하위 클래스의 접근 원칙

`private` 필드나 메소드를 제외한 나머지에 접근할 수 있다.

```java
class A {
    private int a = 1;
    int b = 5;
    protected int c = 10;
    public int d = 15;
}
class B extends A {
    void test() {
        System.out.println(a); // 접근 오류
        System.out.println(b);
        System.out.println(c);
        System.out.println(d);
    }
}
```

```
error: a has private access in A
```

> ⚠ **주의:** `private` 필드도 **물려받기는 한다.** `B` 객체 안에는 `a`가 들어 있다. 다만 `B`의 코드에서 `a`라는 이름으로 직접 쓸 수 없을 뿐이다. 부모의 public 메소드(getter 등)를 거치면 쓸 수 있다.

상속을 받으면 부모 클래스의 private 데이터도 물려받지만 임의로 건드릴 수 없다. 공개된 메서드를 사용하든지, 부모 생성자에서 호출하는 방향으로 초기화해야 한다(퀴즈 2번 (2)).

### (3) 동일 패키지 내 비하위 클래스의 접근 원칙

하위 클래스와 똑같이 `private` 필드나 메소드를 제외한 나머지에 접근할 수 있다.

```java
class A {
    private int a = 1;
    int b = 5;
    protected int c = 10;
    public int d = 15;
}
class B {
    void test() {
        A ob = new A();
        System.out.println(ob.a); // 접근 오류
        System.out.println(ob.b);
        System.out.println(ob.c);
        System.out.println(ob.d);
    }
}
```

→ (1)\~(3)을 한 파일로 실행: [`code/AccessControlTest.java`](code/AccessControlTest.java) ((3)의 비하위 클래스는 (2)와 이름이 겹쳐서 `C`로 바꿨다)

```
---- (1) A 안에서 ----
1
5
10
15
---- (2) 하위 클래스 B 안에서 ----
5
10
15
a 는 getA() 로 : 1
---- (3) 비하위 클래스 C 안에서 ----
5
10
15
```

### (4) 다른 패키지 내의 하위 클래스의 접근 원칙

`protected`와 `public`만 접근할 수 있다.

```java
package otherpkg;      // 부모 클래스 A가 있는 다른 패키지 (패키지 이름은 예시)
public class A {
    private int a = 1;
    int b = 5;
    protected int c = 10;
    public int d = 15;
}
```

```java
import otherpkg.A;
class B extends A {
    void test() {
        System.out.println(a); // 접근 오류
        System.out.println(b); // 접근 오류
        System.out.println(c);
        System.out.println(d);
    }
}
```

### (5) 다른 패키지 내의 비하위 클래스의 접근 원칙

`public`만 접근할 수 있다.

```java
class B {
    void test() {
        A ob = new A();
        System.out.println(ob.a); // 접근 오류
        System.out.println(ob.b); // 접근 오류
        System.out.println(ob.c); // 접근 오류
        System.out.println(ob.d);
    }
}
```

→ [`code/OtherPackageAccessTest.java`](code/OtherPackageAccessTest.java) (부모 `A`는 [`code/otherpkg/A.java`](code/otherpkg/A.java))

```
---- (4) 다른 패키지의 하위 클래스 ----
10
15
---- (5) 다른 패키지의 비하위 클래스 ----
15
```

- 다른 패키지에서 쓰려면 **클래스 자체도 `public`**이어야 한다. `public`이 없는 클래스는 다른 패키지에서 import할 수 없다.
- 컴파일 오류 메시지
  ```
  error: a has private access in A
  error: b is not public in A; cannot be accessed from outside package
  error: c has protected access in A
  ```
- ⚠ **주의:** 다른 패키지의 하위 클래스라도 `A ob = new A(); ob.c`처럼 **부모 타입 객체를 새로 만들어서** protected 멤버에 접근할 수는 없다. 자기 자신이 물려받은 `c`로만 접근할 수 있다.

---

## 2. 메소드 재정의 (method overriding)

- 상위 클래스의 메소드를 **똑같은 형태**로 다시 정의하는 것이다. (이름이 동일하고, 인수의 개수와 타입도 동일)

```java
class A {
    ...
    void f1() {...}
    void f1(int x) {...}
}
class B extends A {
    ...
    // A의 f1() 도 사용 가능
    void f1(int x) {...}        // A의 인수 한 개 f1을 재정의
    void f1(int x, int y) {...} // B에 새로 추가된 인수 두 개 f1
}
```

- 재정의되는 메소드에서 기존 메소드를 사용할 경우 **재귀에 빠질 위험**이 있으니 주의한다.
- 다음과 같은 형태로 새로운 재정의 메소드에서 기존 메소드를 호출한다.

```java
class B extends A {
    ...
    void f1(int x) { f1(5); ...}       // 재귀 호출로 인한 무한 반복
    void f1(int x, int y) {...}
}
```

```java
class B extends A {
    ...
    void f1(int x) { super.f1(5); ...} // 올바른 기존 메소드 호출
    void f1(int x, int y) {...}
}
```

→ [`code/MethodOverridingTest.java`](code/MethodOverridingTest.java)

```
---- B 객체 ----
A.f1()
B.f1(int) : x = 1
A.f1(int) : x = 5
B.f1(int, int) : x = 2, y = 3
---- A 타입 변수에 B 객체 ----
B.f1(int) : x = 7
A.f1(int) : x = 5
---- super 없이 f1(5) 를 부르면 ----
StackOverflowError : 자기 자신을 끝없이 호출했다
```

#### 재정의된 부모 메서드 호출하기 (퀴즈 1번 (1))

- `super` 키워드를 써서 `super.메서드이름()` 형태로 호출한다.
- 자식 클래스에서 부모 클래스의 메서드를 재정의(오버라이딩)하면 부모의 메서드는 가려진다(은닉). 그래서 자식 클래스 안에서 그냥 `메서드이름()`으로 호출하면 자식이 재정의한 메서드가 실행된다.
- 가려진 부모의 원래 메서드를 호출하려면 부모 클래스의 참조값을 가지고 있는 예약어 `super`와 도트 연산자(`.`)를 써서 명시적으로 호출한다.
  ```java
  class Parent {
      void display() { System.out.println("부모 메서드"); }
  }
  class Child extends Parent {
      @Override
      void display() {
          super.display(); // 부모 클래스의 display() 호출
          System.out.println("자식 메서드");
      }
  }
  ```

#### 중복 정의(overloading)와 재정의(overriding)의 차이 (퀴즈 1번 (2))

- **중복 정의:** 같은 클래스 안(또는 상속 관계)에서 메서드 이름은 같지만 **매개변수의 개수나 타입(시그니처)을 다르게** 하여 새 메서드를 여러 개 정의하는 것
- **재정의:** **상속 관계**에서 부모 클래스에 정의된 메서드를 자식 클래스에서 **동일한 시그니처**(이름, 매개변수, 반환형)로 다시 작성(덮어쓰기)하는 것

| 구분 | 중복 정의 (Overloading) | 재정의 (Overriding) |
|---|---|---|
| 관계 | 주로 같은 클래스 내부 (상속 관계도 가능) | 반드시 부모-자식 간의 상속 관계 |
| 메서드 이름 | 동일함 | 동일함 |
| 매개변수 (개수, 타입) | 반드시 달라야 함 | 반드시 같아야 함 |
| 반환형 | 상관없음 | 같아야 함 (또는 하위 타입) |
| 접근 지정자 | 상관없음 | 부모보다 좁은 범위로 변경 불가 |
| 목적 | 같은 기능에 대해 다양한 입력을 처리 (편의성) | 부모의 기능을 자식의 특성에 맞게 변경 (다형성) |

자식 클래스에 부모 클래스의 멤버 함수와 **시그니처가 같은** 멤버 함수가 있으면 → **재정의**이다(퀴즈 1번 (3)).
- 메서드 시그니처(Method Signature)란 "메서드의 이름"과 "매개변수 리스트(개수, 데이터 타입, 순서)"를 뜻한다.
- 시그니처(매개변수)가 달랐다면 중복 정의이다. 그래서 위 `B`의 `f1(int x, int y)`는 상속 관계에서의 **중복 정의**이다.

#### 메서드 재정의는 어떤 용도로 쓰나? (퀴즈 1번 (4))

부모 클래스로부터 상속받은 기본 기능을 **자식 클래스의 상황과 특성에 맞게 변경(수정)하거나 확장**하기 위해 쓴다. 이를 통해 객체지향의 핵심인 **다형성**(Polymorphism)을 구현한다.
1. **특수화(Specialization):** 부모 클래스가 제공하는 일반적인 기능이 자식 클래스에 맞지 않을 때, 자식 클래스에 알맞은 동작으로 교체하기 위해 쓴다. (예: 동물 클래스의 `소리내기()`를 강아지 클래스에서는 "멍멍", 고양이 클래스에서는 "야옹"이 출력되도록 재정의)
2. **다형성 및 동적 바인딩 구현:** 부모 타입의 참조 변수로 여러 자식 객체를 다룰 때, 같은 메서드를 호출해도 실행 시점(Runtime)에 실제 자식 객체의 재정의된 메서드가 알아서 실행되게 만든다. 코드의 유지보수성과 확장성이 크게 좋아진다. (10-3)

- 메소드 위에 `@Override`를 붙이면 컴파일러가 "정말 부모에 같은 메소드가 있는지" 검사해 준다. `f1(int x)`를 `f1(long x)`처럼 잘못 쓰면 재정의가 아니라 새 메소드(중복 정의)가 되는데, `@Override`가 있으면 오류로 알려 준다.
  ```
  error: method does not override or implement a method from a supertype
  ```
- 재정의할 때 접근 범위를 좁힐 수 없다. 부모가 `public`이면 자식도 `public`이어야 한다.
- ⚠ **주의:** 재정의한 메소드 안에서 `super.`를 빼고 같은 메소드를 부르면 **자기 자신을 다시 부르는 무한 재귀**가 되어 `StackOverflowError`로 끝난다. 퀴즈 3번 (9) `Student.print()`에서 `super.print()`를 쓰는 이유다.

---

## 3. final 메소드 상속

- `final` 키워드가 붙은 메소드는 하위 클래스에서 **재정의할 수 없다**.
- 클래스 앞에 `final` 키워드가 붙으면 **상속할 수 없다**.

```java
class Parent { final void show() {...} }
class Child extends Parent {
    void show() {...}          // ❌ 재정의 불가
}

final class Last {...}
class Next extends Last {...}  // ❌ 상속 불가
```

```
error: show() in Child cannot override show() in Parent
  overridden method is final
error: cannot inherit from final Last
```

→ [`code/FinalMethodTest.java`](code/FinalMethodTest.java)

#### `final`의 세 가지 쓰임

| 붙는 곳 | 의미 |
|---|---|
| 변수 | 값을 한 번만 정할 수 있다 (상수) |
| 메소드 | 재정의할 수 없다 |
| 클래스 | 상속할 수 없다. 예: `String`, `Integer`, `Math` |

`final` 메소드도 물려받아서 **호출하는 것**은 된다. 바꿀 수만 없다.

---

## 4. 상위 클래스 생성자 호출 순서

- 자식 클래스는 부모 클래스로부터 상속받은 멤버들이 있다. 그것을 초기화하기 위해 **부모 클래스의 생성자도 자동으로 호출**된다.
- C++에서 소멸자는 역순으로 호출되지만, Java의 경우 가비지 컬렉터에 따라 달라질 수 있다.
- 자식 클래스에서 부모 클래스의 **특정 생성자**를 호출할 때는 `super` 키워드를 사용한다.
  - 같은 클래스의 다른 생성자를 부르던 `this(...)`([9-3](../../week09-constructors/1-lecture/9-3-constructors-and-destructors.md#5-1-생성자-안에서-다른-생성자-호출-this))와 짝을 이룬다. `this(...)`는 내 다른 생성자, `super(...)`는 부모 생성자이다.
- 부모 생성자 호출은 코드 **제일 앞**에 위치시켜야 한다.

### 상속에서의 생성자와 소멸자 순서

자식 클래스의 객체가 생성될 때에 당연히 자식 클래스의 생성자는 호출된다. 이때에 부모 클래스 생성자도 호출될까? → **호출된다. 부모가 먼저다.**

![상속에서 생성자 호출 순서](images/constructor-order.svg)

\* 위의 순서는 일반적인 얘기다. 소멸자의 실행 순서는 보장할 수 없다. 가비지 컬렉터에 따른다.

```java
public class Program {
    public static void main(String[] args) {
        Rectangle r;
        r = new Rectangle();
    }
}
class Shape {
    private int x, y;
    public Shape() {
        System.out.println("Shape 생성자");
    }
    public void finalize() {
        System.out.println("Shape 소멸자");
    }
}
class Rectangle extends Shape {
    private int width, height;
    public Rectangle() {
        System.out.println("Rectangle 생성자");
    }
    public void finalize() {
        System.out.println("Rectangle 소멸자");
    }
}
```

```
Shape 생성자
Rectangle 생성자
```

→ [`code/ConstructorOrderTest.java`](code/ConstructorOrderTest.java) (GC를 요청해서 소멸자 출력까지 확인)

> ⚠ **주의:**
> - 강의 코드의 main은 `static void main(string args[])`이다. 자바의 문자열 클래스는 대문자 **`String`**이고, main에는 **`public`**이 있어야 시작점이 된다. (C#은 소문자 `string`을 쓴다) 위 코드는 `public static void main(String[] args)`로 고쳐서 실었다.
> - 자바의 `finalize()`는 C++ 소멸자와 달리 **부모 것이 자동으로 호출되지 않는다.** 위 `Rectangle`처럼 `finalize()`를 재정의하고 `super.finalize()`를 부르지 않으면 "Shape 소멸자"는 출력되지 않는다. 부모 쪽 정리도 하려면 마지막에 `super.finalize()`를 직접 호출해야 한다.
>   ```
>   ---- GC 요청 ----
>   Rectangle 소멸자          ← 강의 코드 : Shape 소멸자는 안 나옴
>   RectangleSuper 소멸자     ← super.finalize() 를 부른 버전
>   Shape 소멸자
>   ```
> - `finalize()`는 Java 9부터 deprecated, Java 18부터 삭제 예정(for removal)이다. 호출 시점도, 호출 여부도 보장되지 않는다. (9-3 소멸자)

#### 생성자 · 소멸자 호출 순서 O/X (퀴즈 2번)

- (1) "자식 생성자가 부모 생성자를 명시적으로 호출하지 않으면 부모 생성자는 호출되지 않는다" → **X**. 컴파일러가 자동으로 부모의 기본 생성자 `super()`를 (자식 생성자의 첫 줄에) 넣어 호출한다.
- (3) "자식 생성자가 먼저 호출된 후 부모 생성자가 호출된다" → **X**. 부모가 먼저 호출되고 그다음 자식이 호출된다. 자식이 부모의 멤버를 쓰려면 부모 쪽 멤버가 먼저 초기화되어 있어야 하기 때문이다.
- (4) "소멸자는 자식 → 부모 순서" → **O**. 객체가 소멸될 때는 생성자의 역순으로 진행된다. 부모가 먼저 소멸해 버리면 자식이 소멸하는 과정에서 부모의 자원을 참조할 때 문제가 생길 수 있기 때문이다.
  자바는 소멸자가 없는 방향으로 가고 있어서 이 문항은 중복 정답으로 처리되었다. C++ 등에서는 이 순서가 적용되므로 알아 둔다.

### 상위 클래스 생성자 및 동일 클래스 다른 생성자 호출

베이스 클래스의 생성자 또는 동일 클래스의 다른 생성자 호출하기

```java
public class Program {
    public static void main(String[] args) {
        Rectangle r;
        r = new Rectangle();
    }
}
class Shape {
    private int x, y;
    public Shape() {
        this(0, 0);
        System.out.println("Shape 생성자");
    }
    public Shape(int xloc, int yloc) {
        x = xloc; y = yloc;
        System.out.println("Shape 유인 생성자");
    }
}
class Rectangle extends Shape {
    private int width, height;
    public Rectangle() {
        this(0, 0, 0, 0);
        System.out.println("Rectangle 생성자");
    }
    public Rectangle(int x, int y, int w, int h) {
        super(x, y);
        width = w; height = h;
        System.out.println("Rectangle 유인 생성자");
    }
}
```

```
Shape 유인 생성자
Rectangle 유인 생성자
Rectangle 생성자
```

`new Rectangle()`의 실행 순서:

```
Rectangle()
  └ this(0, 0, 0, 0)              → Rectangle(int, int, int, int)
      └ super(x, y)               → Shape(int, int)        : "Shape 유인 생성자"
      └ width = w; height = h;      "Rectangle 유인 생성자"
  └ "Rectangle 생성자"
```

→ [`code/ConstructorChainTest.java`](code/ConstructorChainTest.java)

- "유인 생성자"는 인수가 있는 생성자를 뜻한다.
- ⚠ **주의:** `Shape()`는 `this(0, 0)`을 부르지만 결과에 "Shape 생성자"가 나오지 않는다. `Rectangle(int, int, int, int)`가 `super(x, y)`로 `Shape(int, int)`를 **직접** 골랐기 때문에 `Shape()`는 한 번도 불리지 않는다. (`super(...)`를 안 썼다면 컴파일러가 넣는 `super()` 때문에 `Shape()` → `this(0, 0)` 순서로 불렸을 것이다)
- ⚠ **주의:** 한 생성자 안에서 `this(...)`와 `super(...)`를 함께 쓸 수 없다. 둘 다 "첫 문장"이어야 하기 때문이다. 그래서 `Rectangle()`은 `this(...)`로 다른 생성자에게 넘기고, 그 생성자가 `super(...)`를 부른다.
- ⚠ **주의:** 부모에 **매개변수 없는 생성자가 없으면** 자식 생성자에서 `super(...)`를 꼭 써야 한다. 컴파일러가 넣는 `super()`가 부를 생성자가 없기 때문이다.
  ```
  error: constructor Shape in class Shape cannot be applied to given types;
  ```
- JDK 25(JEP 513)부터는 `super(...)` / `this(...)` 앞에 `this`를 쓰지 않는 문장(인수 검사 등)을 쓸 수 있다. 시험은 수업 기준 "**생성자 호출은 첫 문장**"으로 답한다. (9-3)
- 퀴즈 3번 (7): `super()`로 부모 클래스 생성자를 호출해 초기화한다. → `Student(String name, int age, String major) { super(name, age); this.major = major; }`

---

## 더 알아보기: 상속에서 자식 객체가 만들어지는 과정

자식 객체 안에는 **부모 부분과 자식 부분이 함께** 들어 있다. 그래서 부모 부분을 먼저 초기화해야 한다.

1. `new Dog()` → `Dog()` 생성자 시작
2. 첫 줄의 `super()`(없으면 컴파일러가 넣음) → `Animal()` 실행 (부모 필드 초기화)
3. `Dog`의 필드 초기값(`String sound = "멍";`) 대입
4. `Dog()` 생성자의 나머지 실행

⚠ **부모 생성자에서 재정의된 메소드를 부르면** 자식의 메소드가 실행되지만(동적 바인딩), 그 시점에는 3번 전이라 **자식 필드가 아직 기본값**이다.

```java
class Animal { Animal() { System.out.print("A "); speak(); } void speak() { … } }
class Dog extends Animal {
    String sound = "멍";
    Dog() { super(); System.out.print("D "); }
    void speak() { System.out.print(sound + " "); }
}
new Dog();   // 출력 : A null D
```

### 재정의(overriding)의 규칙

| 규칙 | 설명 |
|---|---|
| 시그니처 | 이름 · 매개변수 목록이 부모와 **같아야** 한다 (다르면 오버로딩이 된다) |
| 반환형 | 같거나, 부모 반환형의 **자식 타입** |
| 접근자 | 부모보다 **좁힐 수 없다** (`public` → `protected` ❌) |
| 예외 | 부모보다 **넓은 checked 예외**를 던질 수 없다 |
| 재정의 불가 | `final` 메소드, `private` 메소드(상속 안 됨), `static` 메소드(숨김일 뿐) |
| `@Override` | 붙이면 재정의가 아닐 때 컴파일 오류로 알려 준다 (오타 방지) |

### super의 두 가지 쓰임

- `super(…)`: 자식 생성자의 **첫 문장**에서 부모 생성자 호출
- `super.메소드()`: 재정의한 메소드 안에서 **부모의 원래 메소드**를 호출 (부모 동작 + 추가 동작)

### 오버로딩 vs 오버라이딩

| 구분 | 오버로딩 (중복정의) | 오버라이딩 (재정의) |
|---|---|---|
| 위치 | 같은 클래스 (또는 상속받은 것과 함께) | 부모 ↔ 자식 |
| 매개변수 | **달라야** 함 | **같아야** 함 |
| 결정 시점 | 컴파일할 때 (인자의 타입) | 실행할 때 (실제 객체) |

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
class P {
    P()      { System.out.print("P "); }
    P(int x) { System.out.print("P" + x + " "); }
}
class C extends P {
    C()      { System.out.print("C "); }
    C(int x) { super(x); System.out.print("C" + x + " "); }
}

new C();
new C(5);
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `P C P5 C5 `

| 단계 | 실행 | 출력 누적 |
|:-:|---|---|
| 1 | `new C()` → `C()` 첫 줄 숨은 `super()` → `P()` 몸체 | `P ` |
| 2 | `C()` 나머지 몸체 | `P C ` |
| 3 | `new C(5)` → `C(5)` 첫 줄 `super(5)` → `P(int)` 몸체 | `P C P5 ` |
| 4 | `C(5)` 나머지 몸체 | `P C P5 C5 ` |

- ⚠ `new C(5)`에서는 `super(x)`를 직접 썼으므로 `P()`가 아니라 `P(int)`만 불린다. 숨은 `super()`는 `super(...)`를 안 썼을 때만 들어간다.

</details>

**02.** 부모 클래스 `P`에 매개변수가 있는 생성자 `P(int x)`만 있을 때, `class C extends P { C() { } }`가 컴파일 오류인 이유와 고치는 방법을 쓰시오.

<details><summary>풀이</summary>

`C()`의 첫 줄에 `super()`가 자동으로 들어가는데 `P()`가 없다. `C() { super(0); }`처럼 부모의 생성자를 직접 부르거나, `P`에 `P() { }`를 추가한다.

</details>

**03.** 메소드 오버로딩과 오버라이딩의 차이를 쓰시오.

<details><summary>풀이</summary>

- 오버로딩(중복정의): **같은 클래스**에서 이름은 같고 매개변수가 다른 메소드를 여러 개 만든다.
- 오버라이딩(재정의): 자식 클래스가 부모의 메소드를 **이름 · 매개변수 · 반환형을 같게** 다시 정의한다. 접근 범위는 좁힐 수 없고, `@Override`로 확인한다.

</details>

**04.** 다음 중 자식 클래스에서 재정의할 수 **없는** 것을 고르시오.

1. `public void f()`를 `public void f()`로
2. `public void f()`를 `void f()`로
3. `final void g()`를 `void g()`로
4. `protected int h()`를 `public int h()`로

<details><summary>풀이</summary>

2, 3 — 2는 접근 범위를 좁혔고(public → default), 3은 `final` 메소드라 재정의할 수 없다. 4처럼 넓히는 것은 된다.

</details>

**05.** 접근자에 따라 다른 패키지의 **자식** 클래스에서 부모의 멤버에 접근할 수 있는지 O/X로 쓰시오.

`public`, `protected`, (default), `private`

<details><summary>풀이</summary>

`public` O, `protected` O, (default) X, `private` X

</details>

**06.** 다음 코드에서 `new Dog();`의 출력을 쓰고, 그런 결과가 나오는 이유를 쓰시오.

```java
class Animal {
    Animal() { System.out.print("A "); speak(); }
    void speak() { System.out.print("..."); }
}
class Dog extends Animal {
    String sound = "멍";
    Dog() { super(); System.out.print("D "); }
    @Override void speak() { System.out.print(sound + " "); }
}
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `A null D `

| 단계 | 실행 | `sound` 값 | 출력 누적 |
|:-:|---|:-:|---|
| 1 | `new Dog()` — 메모리 할당, 모든 필드 기본값 | `null` | |
| 2 | `Dog()` 첫 줄 `super()` → `Animal()` 몸체 | `null` | `A ` |
| 3 | `Animal()` 안의 `speak()` → 실제 객체 `Dog`의 **`Dog.speak()`** (동적 바인딩) | `null` | `A null ` |
| 4 | `Animal()` 종료 → `Dog`의 필드 초기화 `sound = "멍"` | `"멍"` | |
| 5 | `Dog()` 나머지 몸체 | `"멍"` | `A null D ` |

- ⚠ "부모 생성자 안이니까 `Animal.speak()`"라고 보면 `A ... D `로 틀린다. 자식의 필드 초기화는 부모 생성자가 끝난 뒤에 실행된다.

</details>

**07.** 다음 중 재정의(overriding)로 올바른 것을 고르시오. 부모: `protected Number get() throws IOException`

1. `public Integer get() throws IOException`
2. `private Number get()`
3. `protected Number get() throws Exception`
4. `protected Number get(int x)`

<details><summary>풀이</summary>

1 — 반환형을 자식 타입(`Integer`)으로, 접근자를 넓게(`public`) 바꾸는 것은 된다. 2는 접근자를 좁혔고, 3은 더 넓은 checked 예외를 던진다. 4는 매개변수가 달라 오버로딩이다.

</details>

**08.** `@Override`를 붙이는 이유를 쓰시오. `public String tostring()`(소문자 s)에 붙이면 어떻게 되는지 쓰시오.

<details><summary>풀이</summary>

재정의할 의도임을 컴파일러에 알려, 부모에 같은 시그니처의 메소드가 없으면 컴파일 오류로 알려 준다. `tostring()`은 `Object`의 `toString()`과 이름이 달라 재정의가 아니므로 `@Override`를 붙이면 컴파일 오류가 난다(붙이지 않으면 새 메소드가 조용히 추가된다).

</details>

**09.** 부모 `Employee`의 `String info()`가 `"이름: 홍길동"`을 돌려줄 때, 자식 `Manager`가 부모의 결과 뒤에 `", 부서: 개발"`을 덧붙여 돌려주도록 재정의하시오.

<details><summary>풀이</summary>

```java
class Manager extends Employee {
    String dept = "개발";
    @Override
    String info() {
        return super.info() + ", 부서: " + dept;
    }
}
```

</details>

**10.** 자식 클래스에서 부모의 `private` 필드에 직접 접근할 수 없을 때 값을 쓰는 방법 두 가지를 쓰시오.

<details><summary>풀이</summary>

부모가 제공하는 `public` · `protected` getter / setter 메소드를 쓰거나, 자식 생성자에서 `super(값)`으로 부모 생성자에 넘겨 부모가 초기화하게 한다.

</details>

**11.** 다음 두 코드에서 각각 `new B(2);`와 `new C();`의 실행 결과를 쓰시오.

```java
// ❶
class A {
    A()      { this(1); System.out.print("A "); }
    A(int x) { System.out.print("A" + x + " "); }
}
class B extends A {
    B()      { System.out.print("B "); }
    B(int y) { this(); System.out.print("B" + y + " "); }
}
// new B(2);

// ❷
class P { P() { System.out.print("P "); } }
class C extends P {
    C()      { this(0); System.out.print("C "); }
    C(int x) { System.out.print("C" + x + " "); }
}
// new C();
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

- ❶ **`A1 A B B2 `** — `B(2)` → `this()` → `B()`의 숨은 `super()` → `A()` → `this(1)` → `A(1)`. 가장 안쪽부터 출력된다.
- ❷ **`P C0 C `**

| 단계 | 실행 | 출력 누적 |
|:-:|---|---|
| 1 | `C()` 진입 → 첫 줄 `this(0)` (`this`가 있으므로 `super()`는 여기 안 들어감) | |
| 2 | `C(int)` 진입 → 숨은 `super()` → `P()` | `P ` |
| 3 | `C(int)` 나머지 | `P C0 ` |
| 4 | `C()` 나머지 | `P C0 C ` |

- 한 생성자의 첫 줄에는 `this(...)`와 `super(...)` 중 **하나만** 올 수 있으며, `this(...)`로 넘긴 생성자 쪽에서 `super()`가 실행되므로 부모 생성자는 **정확히 한 번** 불린다.

</details>

**12.** 다음 코드의 실행 결과를 쓰시오.

```java
class A { String name() { return "A"; } }
class B extends A { @Override String name() { return super.name() + "B"; } }
A x = new B();
System.out.println(x.name());
```

<details><summary>풀이</summary>

`AB` — 변수 타입은 `A`이지만 실제 객체가 `B`이므로 `B.name()`이 실행되고(동적 바인딩), `super.name()`이 부모 `A.name()`(`"A"`)을 돌려주어 `"AB"`가 된다. `super.`를 빼면 자기 자신을 무한 호출해 `StackOverflowError`가 난다.

</details>

---

[🏠 10주차 학습 가이드](../README.md) · **[📖 강의 노트](10-1-inheritance-access-control-overriding.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 10주차 학습 가이드: 상속](../README.md) · 다음: [10-2. 상속 2: 추상 클래스 · 추상 메소드 · 인터페이스 ▶](10-2-abstract-classes-interfaces.md)
