# 10주차 과제 · inheritance2

[🏠 10주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/10-1-inheritance-access-control-overriding.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · **[📮 과제](../README.md)**

[◀ 10주차 과제 · inheritance1](../inheritance1/README.md) · 다음: [11주차 학습 가이드: 예외 처리 ▶](../../../week11-exceptions/README.md)

| 파일 | 내용 |
|---|---|
| [PersonAbstractTest.java](#1-추상-person--athlete--lazyperson) | 1. 추상 Person / Athlete / LazyPerson |
| [GeometricShapeTest.java](#2-추상-geometricshape--triangle--square) | 2. 추상 GeometricShape / Triangle / Square (헤론의 공식) |

두 문제 모두 원래 이클립스에서 Main 클래스로 작성한 코드이며, 문제에 맞는 이름으로 바꾸었다.

---

## 1. 추상 Person / Athlete / LazyPerson

`10강 과제` · 📄 [`PersonAbstractTest.java`](PersonAbstractTest.java)

**문제:** 추상 메서드 `eat()` 및 `exercise()`를 갖는 추상 클래스 Person을 작성하라. Person 클래스를 상속하고 각 사람이 어떻게 먹고 운동하는지 설명하는 각각의 메서드를 구현하는 하위 클래스 Athlete 및 LazyPerson 클래스를 작성하라.

```java
//Main
public class Main {
    public static void main(String[] args) {
        Person athlete = new Athlete();
        Person lazyPerson = new LazyPerson();
        athlete.eat();
        athlete.exercise();
        lazyPerson.eat();
        lazyPerson.exercise();
    }
}
```

<!-- code: PersonAbstractTest.java -->
```java
public class PersonAbstractTest {
    public static void main(String[] args) {
        Person athlete = new Athlete();
        Person lazyPerson = new LazyPerson();
        athlete.eat();
        athlete.exercise();
        lazyPerson.eat();
        lazyPerson.exercise();
    }
}

abstract class Person {
    public abstract void eat();
    public abstract void exercise();
}

class Athlete extends Person {
    @Override
    public void eat() {
        System.out.println("Athlete: Include foods full of calcium, iron, potassium, and fiber.");
    }

    @Override
    public void exercise() {
        System.out.println("Athlete: Training allows the body to gradually build up strength and endurance, improve skill levels and build motivation, ambition and confidence.");
    }
}

class LazyPerson extends Person {
    @Override
    public void eat() {
        System.out.println("Couch Potato: Eating while watching TV also prolongs the time period that we're eating.");
    }

    @Override
    public void exercise() {
        System.out.println("Couch Potato: Rarely exercising or being physically active.");
    }
}
```
<!-- /code -->

**실행 결과**

```text
Athlete: Include foods full of calcium, iron, potassium, and fiber.
Athlete: Training allows the body to gradually build up strength and endurance, improve skill levels and build motivation, ambition and confidence.
Couch Potato: Eating while watching TV also prolongs the time period that we're eating.
Couch Potato: Rarely exercising or being physically active.
```

- `abstract class Person`에 몸체 없는 추상 메서드 `eat()`, `exercise()`를 선언한다.
- Athlete, LazyPerson은 두 추상 메서드를 모두 구현(재정의)해야 일반 클래스가 되어 객체를 만들 수 있다.
- main에서는 Person 타입 변수에 자식 객체를 담고(업캐스팅), 실제 객체의 메서드가 실행된다(동적 바인딩).
- 출력 문구의 "Couch Potato"는 LazyPerson(소파에서 TV만 보는 사람)을 뜻한다. 클래스 이름과 출력 문구가 다르지만 문제의 실행 결과 그대로 썼다.

## 2. 추상 GeometricShape / Triangle / Square

`10강 과제` · 📄 [`GeometricShapeTest.java`](GeometricShapeTest.java)

**문제:** 추상 메소드 `area()` 및 `perimeter()`를 갖는 추상 클래스 GeometricShape 클래스를 작성하라. GeometricShape 클래스를 상속하고 각 모양의 면적과 둘레를 계산하는 해당 메서드를 구현하는 하위 클래스 Triangle 및 Square를 작성하라.

```java
//Main.java
public class Main {
    public static void main(String[] args) {
        GeometricShape triangle = new Triangle(4, 5, 6);
        GeometricShape square = new Square(6);

        System.out.println("Triangle Area: " + triangle.area());
        System.out.println("Triangle Perimeter: " + triangle.perimeter());

        System.out.println("Square Area: " + square.area());
        System.out.println("Square Perimeter: " + square.perimeter());
    }
}
```

<!-- code: GeometricShapeTest.java -->
```java
public class GeometricShapeTest {
    public static void main(String[] args) {
        GeometricShape triangle = new Triangle(4, 5, 6);
        GeometricShape square = new Square(6);

        System.out.println("Triangle Area: " + triangle.area());
        System.out.println("Triangle Perimeter: " + triangle.perimeter());

        System.out.println("Square Area: " + square.area());
        System.out.println("Square Perimeter: " + square.perimeter());
    }
}

abstract class GeometricShape {
    public abstract double area();
    public abstract double perimeter();
}

class Triangle extends GeometricShape {
    private double side1, side2, side3;

    public Triangle(double side1, double side2, double side3) {
        this.side1 = side1;
        this.side2 = side2;
        this.side3 = side3;
    }

    @Override
    public double area() {
        double s = (side1 + side2 + side3) / 2;                          // 헤론의 공식
        return Math.sqrt(s * (s - side1) * (s - side2) * (s - side3));
    }

    @Override
    public double perimeter() {
        return side1 + side2 + side3;
    }
}

class Square extends GeometricShape {
    private double side;

    public Square(double side) {
        this.side = side;
    }

    @Override
    public double area() {
        return side * side;
    }

    @Override
    public double perimeter() {
        return 4 * side;
    }
}
```
<!-- /code -->

**실행 결과**

```text
Triangle Area: 9.921567416492215
Triangle Perimeter: 15.0
Square Area: 36.0
Square Perimeter: 24.0
```

### 헤론의 공식

세 변의 길이 a, b, c만 알 때 삼각형의 넓이를 구하는 공식이다.

```text
s = (a + b + c) / 2          (둘레의 절반)
넓이 = √( s (s - a) (s - b) (s - c) )
```

a = 4, b = 5, c = 6이면 s = 7.5이고, 넓이 = √(7.5 x 3.5 x 2.5 x 1.5) = √98.4375 = 9.921567416492215이다.

- 생성자 `Triangle(4, 5, 6)`, `Square(6)`은 정수를 넘기지만 매개변수가 double이라 4.0, 5.0, 6.0으로 자동 형변환된다. 그래서 둘레가 15.0, 24.0처럼 실수로 출력된다.
- s를 구할 때 `(side1 + side2 + side3) / 2`는 side들이 double이라 실수 나눗셈이다. 정수였다면 15 / 2 = 7로 잘린다.
- 제곱근은 `Math.sqrt()`로 구한다.

> ⚠ **주의:** 세 변이 삼각형을 만들 수 없는 길이(예: 1, 2, 10)이면 s - c가 음수가 되어 `Math.sqrt`가 NaN을 돌려준다. 실제로 쓰려면 "가장 긴 변 < 나머지 두 변의 합"인지 생성자에서 검사하는 것이 좋다.

---

[🏠 10주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/10-1-inheritance-access-control-overriding.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · **[📮 과제](../README.md)**

[◀ 10주차 과제 · inheritance1](../inheritance1/README.md) · 다음: [11주차 학습 가이드: 예외 처리 ▶](../../../week11-exceptions/README.md)
