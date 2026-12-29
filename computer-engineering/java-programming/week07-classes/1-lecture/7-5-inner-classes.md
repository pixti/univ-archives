# 7-5. 클래스 5: 내부 클래스

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-4. 클래스 4: 메소드 인수 전달 · 배열 인수 · 명령행 인수](7-4-argument-passing-command-line-arguments.md) · 다음: [7-6. 클래스 6: 패키지 ▶](7-6-packages.md)

> 관련 코드: [`code/InnerTest.java`](code/InnerTest.java), [`code/MethodLocalInnerTest.java`](code/MethodLocalInnerTest.java), [`code/MyRectangleInnerPoint.java`](code/MyRectangleInnerPoint.java), [`code/MyRectangleOuterPoint.java`](code/MyRectangleOuterPoint.java), [`2-quiz/ClassQuiz.java`](../2-quiz/ClassQuiz.java) (9번), [`3-practice/classes2/CircleInnerPointTest.java`](../3-practice/classes2/CircleInnerPointTest.java)

---

## 1. 내부 클래스

- 클래스 내부(outer class)에 다시 클래스(**inner class**)를 정의할 수 있다.
- 내부 클래스는 외부 클래스의 필드, 메소드에 **마음대로 접근**할 수 있다.

```java
class Outer{
    int num = 10;
    private class Inner{
        public void print(){
            System.out.println("This is an inner class : " + num); // outer의 num 사용
        }
    }
    void display_Inner(){
        Inner inner = new Inner();
        inner.print();
    }
}
```

- 반대로 **Inner의 private도 Outer에서 접근**할 수 있다.

```java
class Outer {
    int num = 10;
    private class Inner{
        private int x=5;
        public void print(){
            System.out.println("This is an inner class : " + num);
        }
    }
    void display_Inner(){
        Inner inner = new Inner();
        System.out.println(inner.x); // inner의 private도 outer에서 접근
        inner.print();
    }
}
```

```
5
This is an inner class : 10
```

- 바깥 클래스와 내부 클래스는 서로의 private 멤버에 접근할 수 있다. private의 범위가 "가장 바깥 클래스의 `{ }` 전체"이기 때문이다.

- 내부 클래스는 10주차에서 **이름 없는 내부 클래스**(익명 클래스)로 이어진다. 인터페이스를 구현하는 객체를 그 자리에서 한 번만 만들 때 쓴다([10-3 익명 내부 클래스](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#2-익명-내부-클래스)). 12주차의 `Comparator`([12-4](../../week12-generics/1-lecture/12-4-queue-priorityqueue-linkedlist.md)), 융합프로젝트의 쓰레드 `Runnable`([융합프로젝트 12-1](../../../../computer-engineering/convergence-project/week12-multithreading/12-1-thread-basics.md))도 익명 클래스로 자주 만든다.

---

## 2. 다른 클래스에서 내부 클래스 객체 만들기

- 내부 클래스를 **public이나 접근자 없이** 선언하면, 다른 클래스에서도 내부 클래스 타입의 객체를 직접 생성해 쓸 수 있다.

```java
public class InnerTest {
    public static void main(String[] args) {
        Outer outer = new Outer();
        Outer.Inner inner = outer.new Inner();
        inner.print();
    }
}
// % 앞의 Inner 클래스의 접근자를 private에서 public으로 바꾼 후 실행
```

```
This is an inner class : 10
```

```
outer ──▶ [ Outer : num = 10 ]
                 ▲
                 │ 바깥 객체를 기억
inner ──▶ [ Inner : x = 5 ]   → print()의 num은 "이 outer"의 num
```

- **Java 내부 클래스 문법 (퀴즈 9번):** `new A`, `new B`로 각각 생성했었는데, B가 **내부 클래스**(inner class)가 되었다. 그래서 `A outer = new A(); B inner = new B();`에서 B 클래스에 접근할 때는 아래처럼 바꾼다.
  ```java
  A.B inner = outer.new B();
  ```
- 인스턴스 멤버 클래스(내부 클래스)는 **외부 클래스의 객체가 먼저 있어야** 만들 수 있다. 그래서 `outer.new B()`처럼 외부 객체를 통해 생성하고, 타입도 `A.B`처럼 바깥 클래스 이름을 붙여 쓴다(퀴즈 9번).
- 내부 클래스의 객체는 `외부객체.new 내부클래스()` 형태로 생성한다. → `Circle.Point p1 = c1.new Point();` (실습 클래스2 1번)
- ⚠ **주의:** Inner가 `private`이면 바깥에서 `Outer.Inner`를 쓸 수 없어 오류가 난다.
  ```
  error: Outer.Inner has private access in Outer
  ```
- 내부 클래스 앞에 `static`을 붙이면(정적 중첩 클래스) 외부 객체 없이 `new Outer.Inner()`로 만들 수 있다. 대신 바깥의 일반 필드(`num`)는 직접 쓸 수 없다. static 메소드에서 일반 필드를 못 쓰는 것과 같은 이유다.

---

## 3. 메소드 내부 클래스 (method-local inner class)

- 메소드 안에서도 클래스를 선언해 쓸 수 있다. 이것을 **메소드 내부 클래스**(method-local inner class)라고 한다.
- 지역 변수처럼 **메소드 안에서만** 사용할 수 있다.
- `public`, `private`는 붙일 수 없다. `abstract`나 `final`을 붙이거나 접근자 없이 쓴다.

```java
public class InnerTest {
    public static void main(String[] args) {
        Outer outer = new Outer();
        outer.display_Inner();
    }
}

class Outer {
    int num = 10;
    void display_Inner() {
        class Inner {                 // 접근자 없이
            int x=5;
            public void print(){
                System.out.println("This is an inner class : " + num);
            }
        }
        Inner inner = new Inner();
        System.out.println(inner.x);
        inner.print();
    }
}
```

```
5
This is an inner class : 10
```

- ⚠ **주의:** 메소드 안에서 `private class Inner`로 선언하면 컴파일 오류가 난다. 메소드 지역 내부 클래스에는 public, private를 붙일 수 없다. 위 코드는 `private` 없이 썼다.
  ```
  error: illegal start of expression
  ```
- 지역 변수에 `public`/`private`를 붙일 수 없는 것과 같은 이유다. 어차피 메소드 밖에서는 보이지 않으므로 접근 제어가 의미 없다.

---

## 4. [실습] 내부 클래스와 일반 클래스로 선언할 경우의 차이

### (1) MyPoint 클래스를 내부 클래스로 작성

- MyPoint 클래스를 MyRectangle 클래스의 내부 클래스로 정의하면, MyRectangle 클래스에서 MyPoint를 바로 쓸 수 있다.
- main에서 MyPoint를 쓸 때는 **외부 클래스 객체를 먼저 만든 뒤** 내부 클래스 객체를 만든다.

```java
public class MyRectangleTest {
    public static void main(String[] args) {
        MyRectangle r1 = new MyRectangle();
        r1.setX(10); r1.setY(10); r1.setWidth(5); r1.setHeight(4);
        System.out.println("면적은 " + r1.getArea() + "입니다.");
        MyRectangle.MyPoint p = r1.new MyPoint();
        p.setX(3); p.setY(5);
        System.out.println(p.getX() + ", " + p.getY());
    }
}

class MyRectangle {
    private MyPoint corner = new MyPoint(); // 필드 정의
    private int width, height;
    public int getX() {return corner.x;}    // 메소드 정의
    public void setX(int newX) {corner.x = newX;}
    public int getY() {return corner.y;}
    public void setY(int newY) {corner.y = newY;}
    public int getWidth() {return width;}
    public void setWidth(int newW) {width = newW;}
    public int getHeight() {return height;}
    public void setHeight(int newY) {height = newY;}
    public void resize(int newW, int newH) {width = newW; height = newH;}
    public int getArea() {return width *height;}
    class MyPoint {
        private int x, y;
        public int getX() {return x;}             // x값을 읽는 기능
        public void setX(int newX) {x = newX;}    // x값을 변경하는 기능
        public int getY() {return y;}             // y값을 읽는 기능
        public void setY(int newY) {y = newY;}    // y값을 변경하는 기능
    }
}
```

### (2) MyPoint 클래스를 일반 클래스로 작성

```java
public class MyRectangleTest {
    public static void main(String[] args) {
        MyRectangle r1 = new MyRectangle();
        r1.setX(10); r1.setY(10); r1.setWidth(5); r1.setHeight(4);
        System.out.println("면적은 " + r1.getArea() + "입니다.");
        MyPoint p = new MyPoint();
        p.setX(3); p.setY(5);
        System.out.println(p.getX() + ", " + p.getY());
    }
}

class MyRectangle {
    private MyPoint corner = new MyPoint();   // 필드 정의
    private int width, height;
    public int getX() {return corner.getX();} // 메소드 정의
    public void setX(int newX) {corner.setX(newX);}
    public int getY() {return corner.getY();}
    public void setY(int newY) {corner.setY(newY);}
    ... (width, height, resize, getArea는 (1)과 같음)
}

class MyPoint {
    private int x, y;
    public int getX() {return x;}
    public void setX(int newX) {x = newX;}
    public int getY() {return y;}
    public void setY(int newY) {y = newY;}
}
```

```
면적은 20입니다.
3, 5
```

| | (1) 내부 클래스 | (2) 일반 클래스 |
|---|---|---|
| MyRectangle에서 좌표 접근 | `corner.x` (private에 **직접** 접근 가능) | `corner.getX()` (getter를 거쳐야 함) |
| main에서 MyPoint 생성 | `r1.new MyPoint()` (외부 객체 필요) | `new MyPoint()` |
| 타입 이름 | `MyRectangle.MyPoint` | `MyPoint` |
| 쓰임 | MyRectangle 전용 부품일 때 | 여러 클래스가 함께 쓸 때 (Circle, Rectangle …) |

- (2)에서 `corner.x`처럼 쓰면 `error: x has private access in MyPoint` 오류가 난다. MyPoint가 MyRectangle 밖의 별도 클래스이기 때문이다.
- 두 경우 모두 MyRectangle이 MyPoint를 필드로 **가지고 있다**. 이런 구조를 **포함 관계**(Composition)라고 한다. (과제 클래스2 4번, 실습 클래스2 1번)
- Circle 안에서 중심 좌표를 읽을 때 `this.center.getX()`, `center.getX()`, `this.getCenter().getX()`, `getCenter().getX()` 네 가지가 모두 같은 결과다. 마지막 두 개처럼 메소드를 이어 부르는 것을 **메서드 체이닝**이라고 한다(실습 클래스2 1번).

---

## 더 알아보기: 중첩 클래스의 종류

| 종류 | 선언 위치 | 바깥 객체 필요? | 만드는 법 | 쓰는 곳 |
|---|---|---|---|---|
| 인스턴스 내부 클래스 | 클래스 안 (static 아님) | **필요** | `outer.new Inner()` | 바깥 객체의 필드를 함께 쓰는 보조 클래스 |
| 정적 중첩 클래스 | 클래스 안, `static` | 필요 없음 | `new Outer.Nested()` | 바깥 클래스와 관련 있지만 객체와는 독립 |
| 지역(메소드) 내부 클래스 | 메소드 안 | (메소드 실행 중) | 메소드 안에서만 `new` | 그 메소드에서만 쓰는 클래스 |
| 익명 클래스 | 식 안 | | `new 부모() { … }` | 한 번만 쓰는 구현 ([10-3](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#2-익명-내부-클래스)) |

- 인스턴스 내부 클래스는 바깥 객체의 필드와 메소드(`private` 포함)를 **이름만으로** 쓸 수 있다. 내부 클래스의 객체가 자신을 만든 바깥 객체를 기억하기 때문이다.
- 정적 메소드인 `main`에서 인스턴스 내부 클래스의 객체를 바로 `new Inner()`할 수 없는 것도 같은 이유이다(바깥 객체가 없음).
- 컴파일하면 `Outer$Inner.class`처럼 `$`가 들어간 별도의 클래스 파일이 만들어진다. 익명 클래스는 `Outer$1.class`이다.

---

## 연습문제

**01.** 내부 클래스를 쓰는 이유를 두 가지 쓰시오.

<details><summary>풀이</summary>

바깥 클래스의 필드와 메소드(`private` 포함)를 바로 쓸 수 있고, 바깥 클래스 안에서만 쓰는 클래스를 묶어 두어 코드를 정리하고 감출 수 있다.

</details>

**02.** `Outer` 안에 `class Inner`(static 아님)가 있다. 다른 클래스에서 `Inner` 객체를 만드는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
Outer outer = new Outer();
Outer.Inner inner = outer.new Inner();
```

인스턴스 내부 클래스의 객체는 바깥 클래스의 객체가 있어야 만들 수 있다.

</details>

**03.** 메소드 안에 선언한 클래스(메소드 내부 클래스)의 사용 범위를 쓰시오.

<details><summary>풀이</summary>

선언한 메소드 안에서만 쓸 수 있다. 지역 변수처럼 메소드 밖에서는 보이지 않는다.

</details>

**04.** 컴파일하면 `Outer` 안의 `Inner` 클래스는 어떤 이름의 `.class` 파일로 만들어지는지 쓰시오.

<details><summary>풀이</summary>

`Outer$Inner.class`

</details>

**05.** 다음 코드의 실행 결과를 쓰시오.

```java
public class W7 {
    static int x = 10;
    class Inner { int get() { return x * 2; } }

    public static void main(String[] args) {
        W7 outer = new W7();
        W7.Inner in = outer.new Inner();
        System.out.println(in.get());
    }
}
```

<details><summary>풀이</summary>

`20` — 내부 클래스는 바깥 클래스의 멤버를 이름만으로 쓴다.

</details>

**06.** `main`에서 `Inner in = new Inner();`(인스턴스 내부 클래스)가 컴파일 오류인 이유를 쓰고, 오류 없이 쓰는 방법 두 가지를 쓰시오.

<details><summary>풀이</summary>

인스턴스 내부 클래스의 객체는 바깥 객체가 있어야 만들 수 있는데 정적 메소드 `main`에는 바깥 객체(`this`)가 없다.

1. `new Outer().new Inner()`처럼 바깥 객체를 먼저 만든다.
2. 내부 클래스를 `static class Inner`로 선언한다(정적 중첩 클래스).

</details>

**07.** 인스턴스 내부 클래스와 정적 중첩 클래스의 차이를 쓰시오.

<details><summary>풀이</summary>

인스턴스 내부 클래스는 바깥 객체에 묶여 있어 바깥 객체의 인스턴스 필드를 쓸 수 있지만, 만들 때 바깥 객체가 필요하다. 정적 중첩 클래스는 바깥 객체와 독립이라 `new Outer.Nested()`로 바로 만들 수 있지만 바깥의 인스턴스 필드는 직접 쓸 수 없다.

</details>

**08.** `Outer` 안에 인스턴스 내부 클래스 `A`, 정적 중첩 클래스 `B`, 익명 클래스 하나가 있다. 컴파일하면 만들어지는 `.class` 파일을 모두 쓰시오.

<details><summary>풀이</summary>

`Outer.class`, `Outer$A.class`, `Outer$B.class`, `Outer$1.class`

</details>

---

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-4. 클래스 4: 메소드 인수 전달 · 배열 인수 · 명령행 인수](7-4-argument-passing-command-line-arguments.md) · 다음: [7-6. 클래스 6: 패키지 ▶](7-6-packages.md)
