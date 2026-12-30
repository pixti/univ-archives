# 10-3. 상속 3: 상속과 바인딩 · 익명 내부 클래스 · 클래스 및 인터페이스 형변환 · Wrapper 클래스

[🏠 10주차 학습 가이드](../README.md) · **[📖 강의 노트](10-1-inheritance-access-control-overriding.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 10-2. 상속 2: 추상 클래스 · 추상 메소드 · 인터페이스](10-2-abstract-classes-interfaces.md) · 다음: [10주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/BindingTest.java`](code/BindingTest.java), [`code/StaticBindingTest.java`](code/StaticBindingTest.java), [`code/AnonymousTest.java`](code/AnonymousTest.java), [`code/AnonymousArgumentTest.java`](code/AnonymousArgumentTest.java), [`code/TypeCastingTest.java`](code/TypeCastingTest.java), [`code/InterfaceCastingTest.java`](code/InterfaceCastingTest.java), [`code/IsTest.java`](code/IsTest.java), [`code/WrapperTest.java`](code/WrapperTest.java), [`code/BoxingUnBoxingTest.java`](code/BoxingUnBoxingTest.java), [`2-quiz/InheritanceQuiz.java`](../2-quiz/InheritanceQuiz.java)

**목차**

1. 상속과 바인딩
2. 익명 내부 클래스
3. 클래스 형변환 (Type Casting)
4. 인터페이스의 형변환
5. instanceof 연산자
6. Wrapper 클래스

---

## 1. 상속과 바인딩

- **필드는 정적 바인딩**: 컴파일 시에 (변수의) 타입을 보고 결정한다.
- **메소드는 동적 바인딩**: 실행 시에 객체의 타입에 따라 결정한다.

```java
class A {
    public int X = 2;
    public void f() { System.out.println("kkk"); }
}
class B extends A {
    public int X = 0;
    public void f() { System.out.println("hhh"); }
}
public class Test {
    public static void main(String[] args) {
        A c = new B();
        System.out.println(c.X); // A에서 상속받은 X -> (정적 바인딩)
        c.f();                   // B의 f() -> (동적 바인딩)
    }
}
```

```
2
hhh
```

![필드는 정적 바인딩, 메소드는 동적 바인딩](images/dynamic-binding.svg)

→ [`code/BindingTest.java`](code/BindingTest.java)

### 상속과 바인딩 – static

- 정적 필드, 정적 메소드는 **모두 정적 바인딩**(컴파일 시 결정)이다.

```java
class A {
    public static int X = 2;
    public static void f() { System.out.println("kkk"); }
}
class B extends A {
    public static int X = 0;
    public static void f() { System.out.println("hhh"); }
}
public class Test {
    public static void main(String[] args) {
        A c = new B();
        System.out.println(c.X); // A의 X
        c.f();                   // A의 f()
    }
}
```

```
2
kkk
```

→ [`code/StaticBindingTest.java`](code/StaticBindingTest.java)

#### 자바는 동적 바인딩 (퀴즈)

**질문:** 자바는 동적 바인딩이면 동적 타입 언어인가? → **아니다.** 자바는 대표적인 **정적 타입(Statically Typed) 언어**이다. 다만 객체지향의 다형성을 구현할 때 **동적 바인딩**(Dynamic Binding)을 쓰기 때문에 용어가 비슷해 헷갈리기 쉽다.
1. **정적 타입 언어로서의 자바 (Static Typing)**
   - 변수를 선언할 때 자료형(`int`, `String`, `Human` 등)을 명시해야 하며, **컴파일 시점**에 변수의 타입이 결정되고 타입 검사가 이루어진다.
   - 한 번 선언된 변수의 타입은 실행 중에 바뀔 수 없으며, 맞지 않는 타입의 값을 대입하면 컴파일 에러가 발생한다.
     ```java
     int age = 10;
     age = "열살"; // 컴파일 에러 발생 (정적 타입 검사)
     ```
   - (참고: 파이썬이나 자바스크립트처럼 변수 선언 시 타입을 적지 않고 실행 시점에 타입이 결정되는 언어가 "동적 타입 언어"이다)
2. **동적 바인딩 (Dynamic Binding)과의 차이**: 자바는 정적 타입 언어이지만, 상속 관계에서 메서드를 호출할 때는 동적 바인딩을 쓴다.
   ```java
   Human h = new Student("철수", 20, "컴퓨터");
   h.print();
   ```
   - **정적 타입 결정 (컴파일 시점):** 컴파일러는 참조 변수 `h`의 타입을 `Human`으로 고정하고, `Human` 클래스에 `print()` 메서드가 존재하는지만 검사한다.
   - **동적 바인딩 (실행 시점):** 프로그램이 실제로 실행될 때 JVM이 `h`가 가리키는 실제 객체가 `Student`임을 확인하고, 부모(`Human`)가 아닌 자식(`Student`)이 재정의한 `print()`를 연결하여 실행한다.

**요약**
- 언어의 타입 시스템: **정적 타입** (컴파일 시점에 변수의 자료형 결정 및 검사)
- 오버라이딩된 메서드 호출 방식: **동적 바인딩** (실행 시점에 실제 객체의 메서드 연결)

실제 실행될 때는 상위 타입의 변수라고 해서 상위 타입의 메소드를 호출하는 것이 아니라, **실제 객체가 무엇이냐에 따라 결정**된다.

- ⚠ **주의:** 필드는 재정의되지 않는다. `B`에 같은 이름의 `X`를 만들면 `A`의 `X`를 **가릴(hide)** 뿐이고, `B` 객체 안에는 `A`의 `X`(2)와 `B`의 `X`(0)가 둘 다 들어 있다. 어느 `X`를 쓸지는 **변수의 타입**이 정한다. `((B) c).X`는 0이다. 그래서 부모와 자식에 같은 이름의 필드를 만들지 않는 것이 좋다.
- static 메소드는 객체가 아니라 **클래스**에 속한다. `c.f()`라고 써도 컴파일러는 변수 `c`의 타입(`A`)만 보고 `A.f()`로 바꿔 호출한다. 그래서 static 멤버는 `A.X`, `B.f()`처럼 **클래스 이름으로** 쓰는 것이 좋다.
- ⚠ **주의:** `B`의 static `f()`는 `A`의 `f()`를 재정의(override)한 것이 아니라 **숨긴(hide)** 것이다. static 메소드에 `@Override`를 붙이면 컴파일 오류가 난다.

---

## 2. 익명 내부 클래스

- **클래스명이 없는** 클래스다.
- 익명 내부 클래스는 **선언과 함께 객체 생성이 동시에** 된다.
- 보통 기존 클래스의 메소드를 재정의할 경우, 또는 인터페이스를 구현할 경우에 쓴다.

```java
MyInterface an_inner = new MyInterface() {
    public void test() {
        ........
        ........
    }
};
```

### 익명 클래스를 사용한 경우

```java
interface MyInterface {
    public void test();
}
// 인터페이스 구현하는 익명 클래스를 정의함과 동시에 객체를 생성
public class AnonymousTest {
    public static void main(String[] args) {
        MyInterface inner = new MyInterface() {
            public void test() {
                System.out.println("테스트입니다.");
            }
        };
        inner.test();
    }
}
```

### 익명 클래스를 사용하지 않았을 경우

```java
interface MyInterface {
    public void test();
}
class MyClass implements MyInterface {
    public void test() {
        System.out.println("테스트입니다.");
    }
}
public class AnonymousTest {
    public static void main(String[] args) {
        MyClass inner = new MyClass();
        inner.test();
    }
}
```

```
테스트입니다.
```

→ 두 방법을 한 파일로: [`code/AnonymousTest.java`](code/AnonymousTest.java)

### 생성과 동시에 인수로 사용

```java
interface Greeting {
    String message();
}
public class AnonymousTest {
    public void display(Greeting g) {
        System.out.println(g.message());
    }
    public static void main(String args[]) {
        AnonymousTest ob = new AnonymousTest();

        ob.display(new Greeting() { // 생성과 동시에 인수로 사용
            public String message() {
                return "안녕하세요";
            }
        });
    }
}
```

```
안녕하세요
```

→ [`code/AnonymousArgumentTest.java`](code/AnonymousArgumentTest.java)

> ⚠ **주의:**
> - 강의 코드의 `Interface MyInterface`처럼 대문자로 쓰면 컴파일 오류다. 자바의 키워드는 모두 소문자 **`interface`**다. 위 코드는 고쳐서 실었다.
> - 익명 클래스는 마지막이 **`};`**로 끝난다. 클래스 몸체를 닫는 `}`와 대입문을 끝내는 `;`를 둘 다 써야 한다. 인수로 넘길 때는 `});` (`}` 몸체, `)` 메소드 호출 괄호, `;` 문장 끝)다.

- 한 번만 쓰고 말 클래스라면 이름을 붙여 따로 만들지 않고 익명 클래스로 바로 만들면 코드가 짧아진다.
- 익명 클래스도 컴파일하면 `AnonymousTest$1.class`처럼 번호가 붙은 클래스 파일이 따로 생긴다. "이름이 없다"는 것은 코드에서 부를 이름이 없다는 뜻이다.
- 인터페이스의 메소드는 `public`이므로 익명 클래스 안의 `test()`도 `public`이어야 한다.
- `display`는 static이 아닌 인스턴스 메소드라서, static `main`에서 부르려면 먼저 객체 `ob`를 만든다.
- 메소드가 하나뿐인 인터페이스는 Java 8의 **람다식**으로 더 짧게 쓸 수 있다.
  ```java
  MyInterface inner3 = () -> System.out.println("람다식 테스트입니다.");
  ob.display(() -> "반갑습니다");
  ```

- 익명 클래스는 7주차의 내부 클래스([7-5](../../week07-classes/1-lecture/7-5-inner-classes.md#1-내부-클래스))에 이름을 붙이지 않은 형태이다. 12주차에는 `Comparator`를 익명 클래스로 만들어 정렬 순서를 넘긴다([12-4](../../week12-generics/1-lecture/12-4-queue-priorityqueue-linkedlist.md#comparator-인터페이스와-compare-자세히)).

---

## 3. 클래스 형변환 (Type Casting)

- 하위 클래스에서 상위 클래스로의 변환은 **묵시적**이다.
- 상위 클래스에서 하위 클래스로의 변환은 **명시적**(강제적)이다.
- 기본형의 형변환([2-4](../../week02-basics/1-lecture/2-4-assignment-practice-type-casting-user-defined-types.md#2-자료형-변환-type-casting))과 같은 모양이다. 기본형은 범위가 넓은 쪽으로 자동, 좁은 쪽으로 강제였고, 클래스는 상위(더 일반적인) 쪽으로 자동, 하위 쪽으로 강제이다.
- 필드에 대한 접근은 **객체 변수의 타입**에 의해 결정된다.
- 메소드 호출은 **실제 저장된 인스턴스의 타입**에 의해 결정된다.

```mermaid
flowchart LR
    P["Poly (상위)"] -->|"다운캐스팅: (Square) 명시 필요<br/>원래 Square였던 객체만 성공"| S["Square (하위)"]
    S -->|"업캐스팅: 묵시적 (자동)"| P
```

```java
class Poly
{   ...   }
class Square extends Poly
{   ...   }
public class Program
{
    public static void main(String[] args)
    {
        Square x = (Square) new Poly(); // 명시적
        Poly y = new Square();          // 묵시적
    }
}
```

> ⚠ **주의:** `Square x = (Square) new Poly();`는 **명시적 형변환을 쓰는 문법의 예**일 뿐, 실제로 실행하면 `ClassCastException`이 난다. `new Poly()`로 만든 객체는 `Square`가 아니기 때문이다. 아래 (2)의 `B p = (B) new A();`와 같은 경우다. 다운캐스팅은 **원래 하위 타입이었던 객체**를 되돌릴 때만 성공한다.

### (1) [실습] 하위 타입의 객체를 상위 타입의 변수에 저장하기

```java
class A {
    public int x = 53;
    public void print() {
        System.out.println("Parent method :" + x);
    }
}
class B extends A {
    public int x = 17;
    public String y = "abc";
    public void print() {
        System.out.println("Child method :" + x);
        System.out.println("Child method :" + y);
    }
}
public class Example {
    public static void main(String arg[]) {
        A p = new B();
        p.print();                                    // B의 메소드 호출
        System.out.println("Parent value : " + p.x);  // A의 필드 접근
    }
}
```

```
Child method :17
Child method :abc
Parent value : 53
```

### (2) [실습] 상위 타입의 객체를 하위 타입의 변수에 저장하기

```java
public class Example {
    public static void main(String arg[]) {
        B p = (B) new A(); // 컴파일 오류 아님. 실행 오류
        p.print();
        System.out.println("Child value : " + p.x);
    }
}
```

```
Exception in thread "main" java.lang.ClassCastException: class A cannot be cast to class B
```

```java
// 아래의 형태는 허용
public class Example {
    public static void main(String arg[]) {
        A p = new B();
        B c = (B) p;
        c.print();
        System.out.println("Child value : " + c.x);
    }
}
```

```
Child method :17
Child method :abc
Child value : 17
```

→ (1), (2)와 `Poly` / `Square`를 한 파일로: [`code/TypeCastingTest.java`](code/TypeCastingTest.java)

- 업캐스팅한 변수로는 **부모에 있는 것만** 쓸 수 있다. `A p = new B();`에서 `p.y`는 컴파일 오류다(`A`에는 `y`가 없다).
  ```
  error: cannot find symbol
    symbol:   variable y
    location: variable p of type A
  ```
- 업캐스팅을 쓰는 이유: 서로 다른 자식 객체들을 부모 타입 하나로 묶어서(배열, 매개변수) 똑같이 다룰 수 있기 때문이다. (10-2 실습의 `Car[] cars`, 퀴즈 3번의 `Human[] arr`)
- 상위 클래스 (변수에) 하위 타입 객체를 저장할 수 있다. new Human 으로 작성도 가능. 자식 클래스에서 오버라이딩 가능. 부모 기능 그대로 가져다 쓰려면 super(퀴즈).
  1. **업캐스팅(Upcasting):** 상위 클래스(`Human`) 타입의 변수나 배열에 하위 클래스(`Student`) 타입의 객체를 저장할 수 있다.
  2. **오버라이딩과 `super`:** 자식 클래스에서 부모의 메서드를 재정의할 수 있으며, 부모에 구현된 기존 기능을 그대로 가져다 쓰려면 `super.메서드()`를 호출한다.
  3. **동적 바인딩:** 실제 프로그램이 실행될 때는 변수의 선언 타입(`Human`)이 아니라, 그 변수에 실제로 저장된 객체가 무엇인지(`Student`)에 따라 호출될 메서드가 결정된다.
  ```java
  Human[] arr = new Human[3];                    // 1. 상위 클래스(Human) 타입의 배열 생성
  arr[0] = new Student("순이", 10, "식품");        // 2. 상위 타입 배열에 하위 타입 객체 저장 (업캐스팅)
  arr[1] = new Student("철수", 20, "컴퓨터");
  arr[2] = new Student("바둑이", 21, "철학");
  for (Human e : arr) {
      e.print();                                 // 3. Student 에서 오버라이딩한 print() 가 호출됨 (동적 바인딩)
  }
  ```
  → [`2-quiz/InheritanceQuiz.java`](../2-quiz/InheritanceQuiz.java) `q3Extra()`

---

## 4. 인터페이스의 형변환

- 인터페이스로 객체를 생성하지는 못하지만, 인터페이스 유형의 객체 참조 변수에 **인터페이스를 구현하고 있는 클래스 객체**를 할당할 수 있다.
- 클래스 형변환과 마찬가지로, 인터페이스 유형의 객체 참조 변수는 **인터페이스에 선언된 요소에만** 접근할 수 있다.

```java
public class Example {
    public static void main(String[] args) {
        IA p = new A();
        p.print();
        System.out.println("x : " + p.x); // 접근 불가능
    }
}
interface IA {
    public void print();
}
class A implements IA {
    public int x = 17;
    public String y = "abc";
    public void print() {
        System.out.println("print method :" + x);
        System.out.println("print method :" + y);
    }
}
```

```
error: cannot find symbol
  symbol:   variable x
  location: variable p of type IA
```

→ [`code/InterfaceCastingTest.java`](code/InterfaceCastingTest.java) (오류 줄은 주석 처리하고 `((A) p).x`로 접근)

```
print method :17
print method :abc
x : 17
```

---

## 5. instanceof 연산자

- 주로 **조건문**에 쓴다.
- 왼쪽에는 레퍼런스 변수, 오른쪽에는 타입(클래스명) 피연산자가 온다.
- 연산 결과로 `boolean` 값인 `true`, `false` 중 하나를 반환한다.
- 실제 인스턴스와 같은 타입뿐만 아니라 **조상 타입에 대해서도 `true`**를 반환한다. 따라서 `instanceof` 연산의 결과가 `true`라는 것은 **검사한 타입으로 형변환이 가능하다**는 것을 뜻한다.

### [실습] instanceof 연산자 사용하기

```java
class Class1 {}
class Class2 {}
class IsTest {
    static void test(Object o) {
        Class1 ob1;
        Class2 ob2;
        if (o instanceof Class1) {
            System.out.println("o is Class1");
            ob1 = (Class1) o;
        }
        else if (o instanceof Class2) {
            System.out.println("o is Class2");
            ob2 = (Class2) o;
        }
        else { System.out.println("o is neither Class1 nor Class2."); }
    }
    public static void main(String[] args)
    {
        Class1 c1 = new Class1();
        Class2 c2 = new Class2();
        test(c1);         // if문
        test(c2);         // else if문
        test("a string"); // else 문
    }
}
```

```
o is Class1
o is Class2
o is neither Class1 nor Class2.
```

→ [`code/IsTest.java`](code/IsTest.java)

- 마지막 줄은 코드대로 **마침표까지** 출력된다. (강의 자료의 실행 결과에는 마침표가 빠져 있다)
- `test(Object o)`: `Object`는 모든 클래스의 조상이므로 어떤 객체든(`Class1`, `Class2`, `String`) 받을 수 있다. 그래서 `c1 instanceof Object`는 항상 `true`다.
- `null instanceof 아무타입`은 항상 `false`다. `instanceof` 검사를 통과하면 `null`이 아님도 보장된다.
- Java 16부터는 검사와 형변환을 한 번에 쓸 수 있다(패턴 매칭): `if (o instanceof Class1 ob1) { … }`
- 다운캐스팅 전에 `instanceof`로 검사하면 3절의 `ClassCastException`을 피할 수 있다.

---

## 6. Wrapper 클래스

- 기본형 타입을 **객체로 사용해야 하는 경우**에 쓴다.
- Wrapper 클래스는 기본형 자료에 대한 메소드를 제공한다.

| 기본형 | Wrapper 클래스 |
|---|---|
| `int` | `Integer` |
| `double` | `Double` |
| `byte` | `Byte` |
| `short` | `Short` |
| `long` | `Long` |
| `float` | `Float` |
| `char` | `Character` |
| `boolean` | `Boolean` |
| `void` | `Void` |

- `Void` 클래스는 실체화될 수 없으며 단지 공 참조(`null`) 개념이다.
- `Void`를 제외한 포장 클래스의 생성자는 저장할 기본형 타입 값을 인수로 받는다.
- 포장 클래스는 다양한 메소드 및 상수를 제공한다.
  - 예를 들어 `Integer.MAX_VALUE`는 int형 변수가 가질 수 있는 최대값을, `Integer.MIN_VALUE`는 최소값을, `Integer.SIZE`는 int형 변수의 비트 크기를 나타낸다.

### boxing과 unboxing

- **boxing**: 기본 자료형을 포장 클래스로 변환
- **unboxing**: 포장 클래스를 기본 자료형으로 변환

```java
Integer iObj = new Integer(30);   // boxing 과정
int age2 = iObj.intValue();       // unboxing 과정
```

- JDK 1.5 버전 이후는 자동으로 boxing, unboxing이 처리되도록 **autoboxing, autounboxing**을 제공한다.

```java
int i = 123;
Integer o = i;   // autoboxing
int j = o;       // autounboxing
```

```
 i  [ 123 ]
 o  [  ●──]──────▶ ┌───────┐
                   │  int  │
                   │  123  │
                   └───────┘
 j  [ 123 ]
```

- autoboxing과 autounboxing은 **기본형 타입과 그에 상응하는 포장 클래스에서만** 일어난다. 다른 경우 컴파일 에러가 발생한다.

```java
Double dObj = 1.23;
int n2 = dObj;              // 오류 발생
int n = dObj.intValue();
```

```
error: incompatible types: Double cannot be converted to int
```

→ [`code/WrapperTest.java`](code/WrapperTest.java)

```
Integer.MAX_VALUE = 2147483647
Integer.MIN_VALUE = -2147483648
Integer.SIZE = 32
boxing 30 → unboxing 30
autoboxing 123 → autounboxing 123
dObj.intValue() = 1
Integer.parseInt("123") + 1 = 124
equals : true
```

- 지네릭과 컬렉션에는 **객체만** 넣을 수 있다. 그래서 `ArrayList<int>`가 아니라 `ArrayList<Integer>`로 쓰고, `int`를 넣고 꺼낼 때 자동 박싱 · 언박싱이 일어난다([12-1](../../week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md#1-지네릭-클래스)).

### [실습] boxing과 unboxing

```java
public class BoxingUnBoxingTest {
    public static void main(String[] args) {
        int val = 30;
        Integer iOb = Integer.valueOf(val); // boxing
        Integer jOb = val;                  // autoboxing

        System.out.println(val + " " + iOb + " " + jOb);

        Integer ob = new Integer(5);
        int i = ob.intValue();              // unboxing
        int j = ob;                         // autounboxing

        System.out.println(ob + " " + i + " " + j);
    }
}
```

```
30 30 30
5 5 5
```

→ [`code/BoxingUnBoxingTest.java`](code/BoxingUnBoxingTest.java)

> ⚠ **주의:**
> - `new Integer(30)`, `new Integer(5)`처럼 포장 클래스의 **생성자를 쓰는 방법은 JDK 9부터 deprecated**(사용 자제)다. JDK 25에서도 컴파일은 되지만 "uses or overrides a deprecated API" 안내가 나온다. `Integer.valueOf(30)` 또는 autoboxing을 쓴다. 예제 코드는 `Integer.valueOf`로 바꿨다.
> - `null`인 포장 객체를 autounboxing하면 `NullPointerException`이 난다. `Integer none = null; int k = none;`은 `none.intValue()`를 부르는 것과 같기 때문이다.
> - 포장 객체끼리 값을 비교할 때는 `==`가 아니라 **`equals()`**를 쓴다. `==`는 참조(주소) 비교다. (`String`과 같은 이유)

- autoboxing은 컴파일러가 `Integer.valueOf(val)`로, autounboxing은 `ob.intValue()`로 바꿔 주는 것이다.
- `println`에 포장 객체를 넣으면 `toString()`이 불려 안의 값이 출력된다.
- `int n = dObj.intValue();`는 소수점 이하를 버려서 1이 된다.
- 포장 클래스가 필요한 대표적인 곳: `ArrayList<Integer>`처럼 **객체만 담을 수 있는 컬렉션**, `null`이 필요한 값.
- `Integer.parseInt("123")`처럼 문자열을 기본형으로 바꾸는 static 메소드도 포장 클래스에 있다.

---

## 더 알아보기: 컴파일 타입과 실행 타입

`Animal a = new Dog();`에서

- **컴파일 타입(선언 타입)** = `Animal`: 컴파일러는 이것만 보고 **어떤 멤버를 쓸 수 있는지** 검사한다. `a.fetch()`는 `Animal`에 없으므로 컴파일 오류이다.
- **실행 타입(실제 객체)** = `Dog`: 실행할 때 **어떤 메소드 몸체가 실행될지**는 이것으로 정해진다.

| 멤버 | 무엇으로 결정 | `Animal a = new Dog();`에서 |
|---|---|---|
| 인스턴스 메소드 | **실행 타입** (동적 바인딩) | `a.speak()` → `Dog`의 것 |
| 필드 | 컴파일 타입 (정적 바인딩) | `a.name` → `Animal`의 필드 |
| static 메소드 | 컴파일 타입 | `a.kind()` → `Animal.kind()` |
| 오버로딩 선택 | 인자의 **컴파일 타입** | 아래 예 |

```java
class P { void f(Object o) {…"P.obj"…}  void f(String s) {…"P.str"…} }
class C extends P { @Override void f(Object o) {…"C.obj"…} }
P p = new C();
Object o = "x";
p.f("x");   // P.str : 인자가 String → f(String) 선택, C 는 재정의 안 함
p.f(o);     // C.obj : 인자의 컴파일 타입이 Object → f(Object) 선택 → 실행은 C 의 것
```

### 형변환과 instanceof

| 방향 | 쓰는 법 | 실패 |
|---|---|---|
| 업캐스팅 (자식 → 부모) | 자동 | 없음 |
| 다운캐스팅 (부모 → 자식) | `(Dog) a` 명시 | 실제 객체가 `Dog`가 아니면 **실행 중** `ClassCastException` |
| 관계없는 클래스 사이 | | **컴파일 오류** |

- 다운캐스팅 전에는 `a instanceof Dog`로 확인한다. Java 16부터는 `if (a instanceof Dog d) d.fetch();`처럼 검사와 형변환을 한 번에 쓸 수 있다.

### Wrapper 클래스 정리

| 기본형 | Wrapper | 문자열 → 값 |
|---|---|---|
| `int` | `Integer` | `Integer.parseInt("20")`, `Integer.valueOf("20")` |
| `double` | `Double` | `Double.parseDouble("2.5")` |
| `char` | `Character` | |
| `boolean` | `Boolean` | `Boolean.parseBoolean("true")` |

- 오토박싱 / 언박싱은 자동이지만, `null`인 Wrapper를 언박싱하면 `NullPointerException`이 난다(`Integer i = null; int x = i;`).
- 컬렉션에는 기본형을 넣을 수 없어 Wrapper가 필요하다([12-1](../../week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md#1-지네릭-클래스)).

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
class A {
    int v = 1;
    void show() { System.out.print("A" + v + " "); }
    static void s() { System.out.print("sA "); }
}
class B extends A {
    int v = 2;
    void show() { System.out.print("B" + v + " "); }
    static void s() { System.out.print("sB "); }
}

A a = new B();
a.show();
System.out.print(a.v + " ");
a.s();
System.out.println(((B) a).v);
```

<details><summary>풀이 (객체 구조 · 한 줄씩 따라가기)</summary>

**정답**: `B2 1 sA 2`

```text
a (타입 A) ──▶ ┌─ B 객체 ─────────────┐
               │ A 부분:  v = 1       │  ← A 타입으로 보면 이 v
               │ B 부분:  v = 2       │  ← B 타입으로 보면 이 v
               │ show() → B의 것       │  ← 재정의되어 하나로 덮임
               └──────────────────────┘
```

| 문장 | 종류 | 기준 | 결과 |
|---|---|---|---|
| `a.show()` | 인스턴스 메소드 | **실제 객체 B** | `B.show()` 안의 `v`는 B의 `v` → `B2 ` |
| `a.v` | 필드 | **변수 타입 A** | A의 `v` → `1 ` |
| `a.s()` | static 메소드 | **변수 타입 A** | `A.s()` → `sA ` |
| `((B) a).v` | 필드 | 변수 타입 **B** | B의 `v` → `2` |

- ⚠ `a.show()`를 `B1`로 쓰지 않도록 주의한다. 메소드 안의 `v`는 그 메소드가 선언된 클래스(`B`) 기준으로 정해진다. static 메소드는 재정의가 아니라 숨김(hiding)이다.

</details>

**02.** 업캐스팅과 다운캐스팅을 설명하고, 다음 코드가 실행 중 어떻게 되는지 쓰시오.

```java
Object o = "hi";
Integer i = (Integer) o;
```

<details><summary>풀이</summary>

업캐스팅은 자식 객체를 부모 타입 변수에 넣는 것으로 자동으로 된다. 다운캐스팅은 부모 타입 변수를 자식 타입으로 바꾸는 것으로 `(자식타입)`을 명시해야 하며, 원래 그 타입의 객체였을 때만 성공한다. `o`는 실제로 `String`이므로 `ClassCastException`이 난다. 미리 `o instanceof Integer`로 검사한다.

</details>

**03.** 다음 코드의 실행 결과를 쓰시오.

```java
Integer i1 = 127, i2 = 127, i3 = 128, i4 = 128;
System.out.println((i1 == i2) + " " + (i3 == i4) + " " + i3.equals(i4));
```

<details><summary>풀이</summary>

`true false true` — 오토박싱은 -128\~127의 `Integer`를 캐시해서 같은 객체를 쓰지만, 128은 새 객체를 만든다. Wrapper 객체는 `equals()`로 비교한다.

</details>

**04.** 익명 클래스로 `Runnable`을 구현해 `"실행"`을 출력하는 객체를 만들고 실행하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
Runnable r = new Runnable() {
    @Override
    public void run() { System.out.println("실행"); }
};
r.run();
```

이름 없는 클래스를 선언과 동시에 객체로 만든다. 한 번만 쓰는 구현에 알맞다.

</details>

**05.** 박싱(boxing)과 언박싱(unboxing)을 예를 들어 설명하시오.

<details><summary>풀이</summary>

기본형을 Wrapper 객체로 바꾸는 것이 박싱(`Integer a = 10;` → `Integer.valueOf(10)`), Wrapper 객체를 기본형으로 바꾸는 것이 언박싱(`int b = a;` → `a.intValue()`)이다. 자바 5부터 자동으로 된다(오토박싱).

</details>

**06.** 다음 코드의 실행 결과를 쓰시오(10-1 연습문제의 `Animal`, `Dog`에 `String name` 필드가 각각 `"animal"`, `"dog"`로 있고, static 메소드 `kind()`가 `"Animal"`, `"Dog"`를 돌려준다).

```java
Animal a = new Dog();
System.out.println(a.name + " " + ((Dog) a).name + " " + a.kind() + " " + Dog.kind());
```

<details><summary>풀이</summary>

`animal dog Animal Dog` (생성자의 출력 `A null D `는 앞에 따로 나온다) — 필드와 static 메소드는 변수의 컴파일 타입으로 정해진다.

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
class P {
    void f(Object o) { System.out.print("P.obj "); }
    void f(String s) { System.out.print("P.str "); }
}
class C extends P {
    @Override void f(Object o) { System.out.print("C.obj "); }
}

P p = new C();
Object o = "x";
p.f("x");
p.f(o);
p.f(1);
```

<details><summary>풀이 (2단계 판별)</summary>

**정답**: `P.str C.obj C.obj `

| 호출 | 인자의 컴파일 타입 | 1단계: 고른 시그니처 | 2단계: `C`가 재정의? | 출력 |
|---|---|---|:-:|---|
| `p.f("x")` | `String` | `f(String)` | X | `P.str ` |
| `p.f(o)` | `Object` (실제값 무시) | `f(Object)` | O | `C.obj ` |
| `p.f(1)` | `int` → `Integer` 박싱 | `f(Object)` | O | `C.obj ` |

- ⚠ **오버로딩 선택은 인자의 선언(컴파일) 타입**, 실제 객체를 보는 것은 재정의(오버라이딩)뿐이다.

</details>

**08.** 다음 중 컴파일 오류, 실행 중 예외, 정상을 구분하시오(`Dog extends Animal`, `Cat extends Animal`).

1. `Animal a = new Dog(); Dog d = (Dog) a;`
2. `Animal a = new Cat(); Dog d = (Dog) a;`
3. `Dog d = new Dog(); Cat c = (Cat) d;`
4. `Animal a = new Dog(); a.fetch();` (`fetch`는 `Dog`에만 있음)

<details><summary>풀이 (형변환 판별 순서도)</summary>

```text
① 컴파일러: 두 타입이 상속 관계(위아래)인가?   ── 아니다 ──▶ 컴파일 오류
                      │ 그렇다
② 컴파일러: 변수 타입에 그 메소드가 있는가?     ── 없다 ────▶ 컴파일 오류
                      │ 있다
③ 실행 시: 실제 객체가 그 타입(또는 자식)인가?  ── 아니다 ──▶ ClassCastException
                      │ 그렇다
                    정상
```

1. **정상** (원래 `Dog`였던 것을 되돌림)
2. **실행 중 `ClassCastException`** (위아래 관계라 컴파일 통과, 실제 객체가 `Cat`)
3. **컴파일 오류** (`Dog`와 `Cat`은 형제 관계라 형변환 불가)
4. **컴파일 오류** (변수 타입 `Animal`에 `fetch()`가 없음 → `((Dog) a).fetch()`)

</details>

**09.** 다음 코드의 실행 결과를 쓰시오.

```java
Integer i1 = 10;
int i2 = i1 + 5;
System.out.println(i2 + " " + Integer.toBinaryString(10) + " " + Double.valueOf(2.5).intValue());
Integer i3 = null;
int bad = i3;
```

<details><summary>풀이</summary>

첫 줄은 `15 1010 2`를 출력하고, 마지막 줄에서 `null`을 언박싱하므로 `NullPointerException`이 난다.

</details>

**10.** 문자열 길이 순으로 정렬하는 `Comparator<String>`을 익명 클래스로 만들어 `{"ccc", "a", "bb"}`를 정렬하는 코드와 결과를 쓰시오.

<details><summary>풀이</summary>

```java
Comparator<String> byLen = new Comparator<String>() {
    public int compare(String x, String y) { return x.length() - y.length(); }
};
String[] arr = {"ccc", "a", "bb"};
Arrays.sort(arr, byLen);
// [a, bb, ccc]
```

</details>

**11.** 다음 두 코드의 실행 결과를 각각 쓰시오.

```java
// ❶
class P {
    void show() { System.out.print("P "); }
    void call() { show(); }
}
class C extends P {
    void show() { System.out.print("C "); }
}
P p = new C();
p.call();
((P) p).show();

// ❷
class A { int v = 1; int get() { return v; } }
class B extends A { int v = 2; int get() { return v; } }
A a = new B();
System.out.println(a.v + " " + a.get() + " " + ((B) a).v);
```

<details><summary>풀이</summary>

- ❶ **`C C `** — `call()` 안에서 부르는 `show()`도 실제 객체(`C`)의 메소드가 실행된다(동적 바인딩). `(P) p`로 형변환해도 객체 자체는 `C` 그대로이다.
- ❷ **`1 2 2`** — `a.v`는 변수 타입 `A`의 필드(1), `a.get()`은 실제 객체 `B`의 메소드(B의 `v` = 2), `((B) a).v`는 `B` 타입의 필드(2)이다.

</details>

**12.** `Dog extends Animal`, `Cat extends Animal`일 때 다음 코드의 실행 결과를 쓰고, 안전하게 고치시오.

```java
Animal an = new Cat();
Dog d = (Dog) an;
```

<details><summary>풀이</summary>

컴파일은 되지만 실행 중 **`ClassCastException`**이 난다(`Animal` → `Dog`는 상속 관계라 문법은 통과하지만 실제 객체가 `Cat`이기 때문). `instanceof`로 먼저 검사한다.

```java
if (an instanceof Dog) {        // Java 16+: if (an instanceof Dog d) { ... }
    Dog d = (Dog) an;
}
```

</details>

---

## 10주차 핵심 요약 및 함정

- **생성 순서 (1층 → 2층 비유)**: 자식 생성자 첫 줄에 `super(...)`가 없으면 **`super()` 자동 삽입** → 생성은 **부모 → 자식**, 소멸은 반대. ⚠ 부모에 기본 생성자 `P()`가 없으면 자식 생성자에서 `super(값)`을 직접 불러야 한다.
- **재정의와 `super`**: 재정의할 때 접근 범위(`public` > `protected` > default > `private`)를 **좁힐 수 없고**, `final` 메소드는 재정의 불가, `final` 클래스는 상속 불가. 재정의한 메소드 안에서 부모 메소드를 부를 때 `super.`를 빼면 **무한 재귀**(`StackOverflowError`).
- **추상 클래스 vs 인터페이스**: 둘 다 `new` 불가, **변수 타입으로는 사용 가능**. 추상 클래스는 `extends` **1개**(일반 필드 · 생성자 가능), 인터페이스는 `implements` **여러 개**(`public static final` 상수만, 추상 · `default` · `static` 메소드). ⚠ 인터페이스 메소드 구현 시 **`public` 필수**.
- **바인딩 한 줄 공식** (`A a = new B();` — 리모컨/TV 비유):
  - 호출 가능 여부 · 필드 · `static` 메소드 · 오버로딩 선택 → **왼쪽(변수 타입 A)** (리모컨 버튼 목록)
  - 재정의된 인스턴스 메소드 실행 → **오른쪽(실제 객체 B)** (TV 본체의 반응, 동적 바인딩)
- **형변환 & Wrapper**: 업캐스팅은 자동, 다운캐스팅은 원래 그 타입일 때만 성공(아니면 `ClassCastException`, 형제끼리는 컴파일 오류) → `instanceof` 검사. `Integer`는 -128\~127만 캐시하므로 **비교는 `equals()`**, `null` 언박싱은 `NullPointerException`.
- **★ 10주차 퀴즈 O/X (1)\~(9) 핵심 답**: **X X X O O O X O O** ([10주차 퀴즈](../2-quiz/README.md))
  - (1)\~(4) 상속 · 생성자: 숨은 `super()` 존재(X), 부모가 자식 `private` 접근 불가(X), 부모 → 자식 순 생성(X), 소멸은 자식 → 부모(O)
  - (5)\~(9) 추상 클래스 · 인터페이스: 추상 메소드 있으면 추상 클래스(O), 자식은 구현하거나 `abstract`(O), 인터페이스에 상수 · `default` · `static` 가능(X), 정적 메소드 가능(O), 필드는 암묵적 `public static final`이라 선언 시 초기화(O)

---

[🏠 10주차 학습 가이드](../README.md) · **[📖 강의 노트](10-1-inheritance-access-control-overriding.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 10-2. 상속 2: 추상 클래스 · 추상 메소드 · 인터페이스](10-2-abstract-classes-interfaces.md) · 다음: [10주차 강의 예제 코드 ▶](code/README.md)
