# 9-3. 생성자와 소멸자

[🏠 9주차 학습 가이드](../README.md) · **[📖 강의 노트](9-1-date-and-time.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 9-2. 열거형 (Enumerations)](9-2-enumeration.md) · 다음: [9주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/ConstructorExample.java`](code/ConstructorExample.java), [`code/StudentScoreTest.java`](code/StudentScoreTest.java), [`code/CatOverloading.java`](code/CatOverloading.java), [`code/MyRectangleTest.java`](code/MyRectangleTest.java), [`code/MyRectangleThisTest.java`](code/MyRectangleThisTest.java), [`code/FieldInitTest.java`](code/FieldInitTest.java), [`code/FinalizeTest.java`](code/FinalizeTest.java), [`2-quiz/ConstructorQuiz.java`](../2-quiz/ConstructorQuiz.java)

**목차**

1. 생성자
2. [실습] 학생 성적 클래스 정의하기
3. 생성자 중복 정의 (오버로딩)
4. [실습] 생성자 중복
5. 생성자와 this 키워드
6. 상수 필드 및 정적 필드 초기화
7. 소멸자

---

## 1. 생성자

- 생성자: 클래스로부터 **객체가 생성되면서 자동으로 호출되는 메소드**
- 주로 객체의 데이터(필드)를 **초기화**하는 데 쓴다.
- **클래스 이름과 같은 이름**을 쓰며 **반환형이 없다**.
- 보통 `public` 접근자를 쓰지만 `private`와 `protected` 접근자도 가능하다.
  - `private`이면 같은 클래스 안에서만 생성할 수 있다.
  - `protected`는 추상 클래스에서 주로 쓴다.

```java
public class ConstructorExample {
    public static void main(String[] args) {
        Cat c = new Cat("이쁜이", 45);
        System.out.println(c.toString() + "의 몸무게는 " + c.getSize());
    }
}

class Cat {
    int size;
    String name;
    public Cat(String n, int s) {
        name = n;
        size = s;
    }
    public int getSize() { return size; }
    public String toString() { return name; }
}
```

```
이쁜이의 몸무게는 45
```

- 객체가 생성될 때 → 생성자. 객체가 소멸될 때 → 소멸자. 자바에서는 (소멸 시점을) **가비지 컬렉터가 결정**한다. → `finalize` (7절) (퀴즈)
- `new Cat("이쁜이", 45)`가 실행되는 순서
  1. Heap에 `Cat` 객체를 만들고 필드를 기본값(`size = 0`, `name = null`)으로 채운다.
  2. 인수 개수·자료형이 맞는 생성자 `Cat(String, int)`를 호출해 필드를 초기화한다.
  3. 만들어진 객체의 레퍼런스를 `c`에 대입한다.
- **생성자를 하나도 만들지 않으면** 컴파일러가 매개변수 없는 **기본 생성자** `Cat() {}`를 자동으로 넣어 준다. 7강까지 `new Book()`처럼 쓸 수 있었던 이유다.
  하지만 위처럼 `Cat(String, int)`를 하나라도 만들면 기본 생성자는 **자동으로 생기지 않는다**. 이때 `new Cat()`은 컴파일 오류다.
  ```
  error: constructor Cat in class Cat cannot be applied to given types;
    required: String,int
    found:    no arguments
  ```
- 생성자에 `void`를 붙이면 생성자가 아니라 **이름이 클래스와 같은 일반 메소드**가 된다. (퀴즈 1번의 `void Cat()`)
- `toString()`을 만들어 두면 `c.toString()` 대신 `System.out.println(c)`나 `"" + c`만 써도 자동으로 호출된다. (7강 과제 `@Override` 참고)
- **생성자와 getter / setter의 차이 (퀴즈):** 생성자는 객체가 **처음 만들어질 때 딱 한 번** 초기 상태를 세팅하고, getter / setter는 객체가 **만들어진 이후 필요할 때마다** 값을 안전하게 읽거나 바꾼다. 자세한 내용은 [`2-quiz/ConstructorQuiz.java`](../2-quiz/ConstructorQuiz.java)의 `q1Extra()`에 있다.

---

## 2. [실습] 학생 성적 클래스 정의하기 – 전체, 과목별 평균

- 7-1, 7-2에서 `setInfo(...)`로 값을 넣던 학생 성적 예제를 **생성자**로 바꾼 것이다.

```java
class StudentScore {
    String sname;
    int sid, kor, eng, math;
    public StudentScore(String name, int id, int k, int e, int m) {
        sname = name; sid = id; kor = k; eng = e; math = m;
    }
    double getAverage() {
        return (kor + eng + math) / 3.0;
    }
    String getInfo() {
        return sname + ", " + sid + ", " + kor + ", " + eng + ", " + math;
    }
}
```

```java
public class StudentScoreTest {
    public static void main(String[] args) {
        int korSum = 0, engSum = 0, mathSum = 0;
        double totalSum = 0.0, korAvg, engAvg, mathAvg, totalAvg;
        StudentScore[] students = new StudentScore[3];
        students[0] = new StudentScore("bmkim1", 2016001, 70, 80, 90);
        students[1] = new StudentScore("bmkim2", 2016002, 60, 70, 80);
        students[2] = new StudentScore("bmkim3", 2016003, 50, 60, 70);
        for (int i = 0; i < 3; i++) {
            System.out.println(students[i].getInfo());
            korSum += students[i].kor;
            engSum += students[i].eng;
            mathSum += students[i].math;
            totalSum += students[i].getAverage();
        }
        korAvg = korSum / 3.0;
        engAvg = engSum / 3.0;
        mathAvg = mathSum / 3.0;
        totalAvg = totalSum / 3.0;
        System.out.println("국어 평균 : " + korAvg);
        System.out.println("영어 평균 : " + engAvg);
        System.out.println("수학 평균 : " + mathAvg);
        System.out.println("전체 평균 : " + totalAvg);
    }
}
```

```
bmkim1, 2016001, 70, 80, 90
bmkim2, 2016002, 60, 70, 80
bmkim3, 2016003, 50, 60, 70
국어 평균 : 60.0
영어 평균 : 70.0
수학 평균 : 80.0
전체 평균 : 70.0
```

- ⚠ **주의:** 클래스 선언에서 `class` 키워드를 빠뜨리기 쉽다. `public StudentScoreTest {`는 컴파일 오류이고 `public class StudentScoreTest {`가 맞다.
- 7강 방식([7-1 학생 성적 클래스](../../week07-classes/1-lecture/7-1-class-definition-fields-methods.md#4-실습-학생-성적-클래스-정의하기))과 비교
  ```java
  // 7강: 객체를 만든 뒤 메소드로 값을 넣음 (2단계)
  students[0] = new Student();
  students[0].setInfo("bmkim1", 2016001, 70, 80, 90);
  // 9강: 만들면서 바로 초기화 (1단계)
  students[0] = new StudentScore("bmkim1", 2016001, 70, 80, 90);
  ```
  생성자를 쓰면 "값이 비어 있는 객체"가 생기는 순간이 없고, `setInfo`를 깜빡 잊는 실수도 막을 수 있다.

---

## 3. 생성자 중복 정의 (오버로딩)

- 생성자도 **메소드 오버로딩 규칙에 맞게** 여러 개를 중복 정의할 수 있다.

```java
class Cat {
    int size;
    String name;
    public Cat() {
        name = "영순이";
        size = 50;
    }
    public Cat(String n, int s) {
        name = n;
        size = s;
    }
    public int getSize() { return size; }
    public String toString() { return name; }
}
```

- **오버로딩 (퀴즈):** 메소드를 여러 형태로 제공해 주는 것. 파라미터의 개수나 타입이 다르게. **중복정의(overloading)** 라고 한다.
- **오버로딩 핵심 규칙 (퀴즈):**
  - 메소드 **이름**이 완전히 같아야 한다.
  - 파라미터의 **개수, 타입(자료형), 순서** 중 하나 이상이 반드시 달라야 한다.
  - 반환(return) 타입만 다르게 설정하는 것은 오버로딩으로 인정되지 않는다.
  - **도입 장점:** 가장 대표적인 예가 `System.out.println()`이다. 오버로딩이 없다면 숫자, 문자, 문자열을 출력할 때마다 `printlnInt()`, `printlnString()`처럼 각기 다른 이름을 외워야 한다. 오버로딩 덕분에 `println()` 하나만 기억하고 값을 넘기면 컴파일러가 알맞은 메소드를 찾아 실행하므로 가독성과 편의성이 크게 좋아진다.

---

## 4. [실습] 생성자 중복

```java
class MyPoint {
    private int x, y;
    public MyPoint() { x = 0; y = 0; }
    public MyPoint(int a, int b) { x = a; y = b; }
    public int getX() { return x; }
    public void setX(int newX) { x = newX; }
    public int getY() { return y; }
    public void setY(int newY) { y = newY; }
}

class MyRectangle {
    private MyPoint corner;
    private int width, height;
    public MyRectangle() {                          // 생성자 중복 정의
        corner = new MyPoint(0, 0);
        width = 0; height = 0;
    }
    public MyRectangle(MyPoint p, int w, int h) {   // 생성자 중복 정의
        corner = p;
        width = w; height = h;
    }
    public MyRectangle(int x, int y, int w, int h) { // 생성자 중복 정의
        corner = new MyPoint(x, y);
        width = w; height = h;
    }
    public MyPoint getPoint() { return corner; }
    public void setPoint(MyPoint newP) { corner = newP; }
    public int getWidth() { return width; }
    public void setWidth(int newW) { width = newW; }
    public int getHeight() { return height; }
    public void setHeight(int newY) { height = newY; }
    public void resize(int newW, int newH) {
        width = newW; height = newH;
    }
    public int getArea() { return width * height; }
}

public class MyRectangleTest {
    public static void main(String[] args) {
        MyRectangle r1 = new MyRectangle();
        MyRectangle r2 = new MyRectangle(new MyPoint(3, 3), 5, 6);
        MyRectangle r3 = new MyRectangle(3, 3, 6, 6);
        System.out.println("r1 면적은 " + r1.getArea() + "입니다.");
        System.out.println("r2 면적은 " + r2.getArea() + "입니다.");
        System.out.println("r3 면적은 " + r3.getArea() + "입니다.");
    }
}
```

```
r1 면적은 0입니다.
r2 면적은 30입니다.
r3 면적은 36입니다.
```

- 7-5의 `MyRectangle`은 `corner = new MyPoint()`를 필드 선언에서 했고 값은 setter로 넣었다. 여기서는 생성자 세 개 중 **어떤 것으로 만들어도** `corner`가 반드시 채워진다.
- `r2`는 밖에서 만든 `MyPoint` 객체를 그대로 받고, `r3`는 좌표(정수)만 받아 생성자 안에서 `MyPoint`를 만든다. 사용하는 쪽이 편한 방법을 고를 수 있는 것이 생성자 오버로딩의 장점이다.

---

## 5. 생성자와 this 키워드

### 5-1. 생성자 안에서 다른 생성자 호출: `this(...)`

- 생성자 안에서 **다른 생성자를 호출**할 때 `this` 키워드를 쓴다. 이때 **첫 문장**에 나와야 한다.

```java
class Cat {
    int size;
    String name;
    public Cat() {
        //System.out.println("test"); 이 줄이 주석이 아니면 오류
        this("영순이", 50); // this 사용, 첫 줄이 아니면 오류
    }
    public Cat(String n, int s) {
        name = n; // this.name = n; 과 동일
        size = s; // this.size = s; 와 동일
    }
    public int getSize() { return size; }
    public String toString() { return name; }
}
```

- 다른 생성자를 호출할 때는 반드시 1번째 줄에 와야 한다(퀴즈 1번).
- 생성자 체이닝 `this()` 기법. 매개변수가 가장 많은 생성자 하나에만 실제 대입 코드를 두고, 나머지 생성자는 `this(...)`로 기본값을 채워 그 생성자를 호출한다(실습 1번).
  ```java
  public Plane()                { this(0, null, 0); }
  public Plane(int id)          { this(id, null, 0); }
  public Plane(int id, String model) { this(id, model, 0); }
  public Plane(int id, String model, int passenger) {   // ← 실제 초기화는 여기서만
      this.id = id; this.model = model; this.passenger = passenger;
  }
  ```
  초기화 코드가 한 곳에 모이므로 중복이 없고, 고칠 때도 한 곳만 고치면 된다. 과제 4번의 `rectCount++`처럼 "객체가 만들어질 때마다 꼭 해야 하는 일"도 마지막 생성자 한 곳에만 쓰면 된다.
![this(...)로 생성자 체이닝](images/this-chaining.svg)

- ⚠ **JDK 25부터 바뀐 점 (Flexible Constructor Bodies, JEP 513):** 수업에서 배운 "첫 줄이 아니면 오류"는 **Java 24까지**의 규칙이다. 이 저장소에서 쓰는 **JDK 25**에서는 `this(...)` 앞에 `System.out.println("test");`처럼 **아직 만들어지지 않은 객체(`this`)를 건드리지 않는 문장**을 쓸 수 있다. 직접 컴파일해 보면 결과가 다르다.

  | 컴파일 | `System.out.println("test"); this("영순이", 50);` |
  |---|---|
  | JDK 21 (`javac --release 21`) | ❌ `error: flexible constructors is not supported in -source 21` |
  | JDK 25 | ✅ 정상 컴파일 (`test` 출력 후 `this(...)` 실행) |

  단, `this(...)` 앞에서 `name = "x";`처럼 **필드에 값을 읽거나 쓰는 것**(`this` 사용)은 JDK 25에서도 오류다. 시험은 수업 기준이므로 "**`this()`는 생성자의 첫 문장**"으로 답한다.

### 5-2. 매개변수 이름과 필드 이름이 같을 때: `this.필드`

- 메소드 인수명과 필드명이 같을 경우, 컴파일러가 혼동하지 않도록 `this` 키워드를 쓴다.

```java
public Cat(String name, int size) {
    name = name;      // ❌ 매개변수 name에 자기 자신을 대입 → 필드는 그대로 null
    size = size;      // ❌ 필드는 그대로 0
}
```

```java
public Cat(String name, int size) {
    this.name = name; // this 키워드 사용
    this.size = size; // this 키워드 사용
}
```

- 첫 번째 코드도 **컴파일은 된다**. 그래서 더 위험하다. 메소드 안에서는 매개변수가 필드보다 우선하므로 `name = name;`은 매개변수 → 매개변수 대입이 되어 아무 일도 하지 않는다. 결과적으로 `new Cat("나비", 3)`을 해도 `name`은 `null`, `size`는 `0`으로 남는다. (7-2 `this`가 필요한 이유 참고)
- `this`의 두 가지 쓰임 정리

  | 형태 | 의미 | 쓰는 곳 |
  |---|---|---|
  | `this.필드`, `this.메소드()` | 현재 객체의 필드·메소드 | 일반 메소드, 생성자 |
  | `this(인수...)` | 같은 클래스의 **다른 생성자** 호출 | **생성자 안에서만** (첫 문장) |

### 5-3. [실습] 다른 생성자 호출하기 – 이전 실습 부분 수정

```java
class MyPoint {
    private int x, y;
    public MyPoint() { this(0, 0); }
    public MyPoint(int x, int y) { this.x = x; this.y = y; } // this 키워드
    public int getX() { return x; }
    public void setX(int newX) { x = newX; }
    public int getY() { return y; }
    public void setY(int newY) { y = newY; }
}

class MyRectangle {
    private MyPoint corner;
    private int width, height;
    public MyRectangle() {
        this(new MyPoint(0, 0), 0, 0); // this 키워드
    }
    …
}
```

- 강의 코드는 `MyRectangle()`까지만 보여 준다. 나머지 `MyRectangle(int x, int y, int w, int h)`도 `this(new MyPoint(x, y), w, h);`로 바꿀 수 있다. 전체 코드는 [`code/MyRectangleThisTest.java`](code/MyRectangleThisTest.java)에 넣었다. 실행 결과는 4절과 같다.

- 자식 클래스의 생성자에서 **부모의** 생성자를 부를 때는 `this(...)` 대신 `super(...)`를 쓴다. 둘 다 생성자의 첫 줄에만 쓸 수 있다는 규칙이 같다([10-1 상위 클래스 생성자 호출](../../week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#4-상위-클래스-생성자-호출-순서)).

---

## 6. 상수 필드 및 정적 필드 초기화

### 6-1. 상수 필드 초기화

- `final` 키워드를 멤버 변수 앞에 붙여 **상수 필드**를 선언한다.
- 상수 필드는 ① 선언과 함께 초기화하거나, ② **생성자에서** 초기화할 수 있다.

```java
class Cat {
    private final int MAX_SIZE = 100;   // ① 선언과 함께 초기화
    private String name;
    ...
}
```

```java
class Cat {
    private final int MAX_SIZE;         // ② 생성자에서 초기화
    private String name;
    ...
    public Cat() {
        MAX_SIZE = 100;
    }
}
```

- `final` 필드는 **딱 한 번만** 값을 넣을 수 있다. 값을 넣은 뒤 다시 대입하면 `error: cannot assign a value to final variable MAX_SIZE`.
- ②처럼 선언만 해 둔 `final` 필드(blank final)는 **모든 생성자**에서 반드시 값을 넣어야 한다. 하나라도 빠뜨리면 `error: variable MAX_SIZE might not have been initialized`.
- ②의 장점: 객체마다 다른 상수 값을 줄 수 있다. 예를 들어 `public Cat(int max) { MAX_SIZE = max; }`로 만들면 고양이마다 최대 크기가 다르지만, 한 번 정해지면 바뀌지 않는다. 9-1의 `LocalDate`가 `private final int year;`를 이런 방식으로 쓴다.

### 6-2. 정적 필드 초기화

- 정적 필드는 선언과 함께 초기화할 수 있다.

```java
class Cat {
    private static int MAX_SIZE = 100;
    private String name;
    ...
}
```

- 정적 필드는 생성자에서 초기화할 수 없다. 대신 **정적 필드 초기화 문(static 블록)** 을 써서 초기화할 수 있다.

```java
class Cat {
    private static int MAX_SIZE;
    private String name;
    ...
    static { MAX_SIZE = 100; }
}
```

- 정적 필드는 객체가 아니라 **클래스가 처음 로드될 때 한 번** 만들어진다(7-2). 생성자는 객체를 만들 때마다 실행되므로 정적 필드를 초기화하기에 맞지 않다. 그래서 클래스가 로드될 때 **한 번만 실행되는 `static { ... }` 블록**을 쓴다.
- ⚠ "생성자에서 초기화할 수 없음"은 정확히 말하면 다음과 같다.
  - `static final` 필드(정적 상수): 생성자에서 대입하면 **컴파일 오류**다.
  - 그냥 `static` 필드: 생성자에서 대입하는 것 자체는 **문법상 가능**하다. 하지만 객체를 만들 때마다 값이 다시 덮어써지므로 "초기화"가 아니다. 객체를 하나도 만들지 않으면 아예 초기화되지 않는다.

  퀴즈 1번의 `Cat() { this("영순이", 50); MAX_WEIGHT = 100; }`가 두 번째 경우다(`MAX_WEIGHT`는 `final`이 아니라 컴파일은 된다). 직접 확인하는 코드는 [`code/FieldInitTest.java`](code/FieldInitTest.java)에 있다.
- static 블록은 계산이 필요한 초기화에 유용하다. 예: `static int[] squares = new int[10]; static { for (int i = 0; i < 10; i++) squares[i] = i * i; }`

| 필드 종류 | 선언과 함께 초기화 | 생성자에서 초기화 | static 블록에서 초기화 |
|---|---|---|---|
| 일반 필드 | ✅ | ✅ | ❌ |
| `final` 필드 (상수) | ✅ | ✅ (한 번만) | ❌ |
| `static` 필드 | ✅ | △ (가능하지만 매번 덮어씀) | ✅ |
| `static final` 필드 | ✅ | ❌ 컴파일 오류 | ✅ |

---

## 7. 소멸자

- 소멸자: **객체가 소멸될 때 자동으로 호출되는 메소드**
- C++에서는 클래스 이름 앞에 `~`를 붙인 형태다. (예: `~Cat()`)
- Java에서는 이런 형태의 소멸자가 없지만 `finalize` 메소드를 제공한다. 필요하면 `finalize` 메소드를 정의한다.
- 자바에서 객체 소멸은 **객체 변수를 `null`로 지정**한다.
  - **가비지 컬렉터(GC)** 가 적당한 시점에 그 객체를 제거하고, 그 시점에 `finalize` 메소드를 호출한다.
- 가비지 컬렉터가 적당한 시점에 객체를 소멸하기 때문에 **객체의 소멸 시기를 정확히 알 수 없다**는 점에 주의한다.

```java
Test obj = new Test();
…
obj = null;
```

```java
public class ConstructorExample {
    public static void main(String[] args) throws Throwable {
        Cat c = new Cat("이쁜이", 45);
        Cat c2 = new Cat();
        System.out.println(c.toString() + "의 몸무게는 " + c.getSize());
        System.out.println(c2.toString() + "의 몸무게는 " + c2.getSize());
        // c = null;
        // c2 = null;
    }
}

class Cat {
    int size;
    String name;
    public Cat() {
        this("영순이", 50);
    }
    public Cat(String n, int s) {
        name = n;
        size = s;
    }
    public int getSize() { return size; }
    public String toString() {
        return name;
    }
    public void finalize() {
        System.out.println(name + " 고양이가 소멸됨");
    }
}
```

```
이쁜이의 몸무게는 45
영순이의 몸무게는 50
```

- 객체가 소멸될 때 소멸자. 자바에서는 가비지 컬렉터가 결정함. → 파이널라이즈(`finalize`) (퀴즈)
- 위 코드를 실행해도 "고양이가 소멸됨"은 **출력되지 않는다**. `c = null;` 주석을 풀어도 마찬가지다. 프로그램이 너무 빨리 끝나서 GC가 돌 기회가 없고, 프로그램 종료 시에는 `finalize`를 호출해 주지 않기 때문이다. 이것이 "소멸 시기를 정확히 알 수 없다"는 말의 뜻이다.
  `System.gc();`로 GC를 **요청**하면 보통 호출되는 것을 볼 수 있지만 이것도 보장은 아니다. → [`code/FinalizeTest.java`](code/FinalizeTest.java)
- 레퍼런스가 끊겨 **아무 변수도 가리키지 않는 객체**가 GC 대상이 된다. `null` 대입 외에도 다른 객체를 대입하거나(`c = new Cat();`) 지역 변수의 블록이 끝나는 경우에도 대상이 된다.
  - 이 객체들은 프로세스 메모리의 **힙 영역**에 있다(운영체제 [4-1](../../../../computer-engineering/operating-systems/week04-process-thread/4-1-process.md#21-프로세스의-구성-요소)). C는 `malloc()`으로 받은 힙 메모리를 `free()`로 직접 돌려줘야 하지만, 자바는 GC가 대신 회수한다.
- `throws Throwable`은 `Object`의 `finalize()`가 `throws Throwable`로 선언되어 있어서 붙인 것이다. 위 코드처럼 `finalize()`를 직접 호출하지 않으면 없어도 된다(예외 처리는 [11강](../../week11-exceptions/1-lecture/11-1-exception-handling-basics-order.md)).
- `Object`의 `finalize()`는 `protected`인데 여기서는 `public`으로 재정의했다. 재정의할 때 접근 범위를 **넓히는 것**은 허용된다([10-1 메소드 재정의](../../week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#2-메소드-재정의-method-overriding)).
- ⚠ **`finalize()`는 Java 9부터 deprecated, Java 18부터 "삭제 예정(for removal)"** 이다(JEP 421). JDK 25로 컴파일하면 다음 경고가 나온다.
  ```
  warning: [removal] finalize() in Object has been deprecated and marked for removal
  ```
  호출 시점을 알 수 없고 성능 문제도 있기 때문이다. 실무에서는 파일·네트워크 같은 자원을 정리할 때 `close()` 메소드 + `try-with-resources`(`AutoCloseable`)를 쓴다(13강 파일 입출력). 융합프로젝트에서 DB 연결을 닫을 때 바로 이 방식을 쓴다([융합프로젝트 2-1 try-with-resources](../../../../computer-engineering/convergence-project/week02-jdbc-mvc/2-1-jdbc-programming.md#try-with-resources-java-7-)). 수업에서는 "자바의 소멸자 = `finalize`"로 개념만 이해하면 된다.

| | C++ | Java |
|---|---|---|
| 소멸자 형태 | `~클래스명()` | `finalize()` (deprecated) |
| 소멸 시점 | `delete` 또는 블록 끝 → **즉시** | GC가 결정 → **알 수 없음** |
| 메모리 해제 | 개발자가 직접 | 가비지 컬렉터가 자동으로 |

---

## 더 알아보기: 객체가 초기화되는 순서

`new`로 객체를 만들 때 필드는 다음 순서로 값이 정해진다.

1. 필드가 **기본값**(0, `null` …)으로 초기화된다.
2. 필드 선언에 쓴 **초기값**과 **인스턴스 초기화 블록** `{ … }`이 위에서부터 실행된다.
3. **생성자**의 본문이 실행된다(`this(…)`가 있으면 그 생성자부터).

```java
class Init {
    int a = 1;           // ② a = 1
    int b;               // ① b = 0
    { b = a * 10; }      // ② b = 10
    Init() { a = 5; }    // ③ a = 5
}
// new Init() → a = 5, b = 10
```

![객체 필드가 초기화되는 순서](images/init-order.svg)

정적(static) 필드는 객체와 상관없이 **클래스가 처음 쓰일 때 한 번** 초기화된다. 선언의 초기값과 **정적 초기화 블록** `static { … }`이 이때 실행된다.

### 생성자 체이닝의 실행 순서

`this(…)`로 다른 생성자를 부르면 **불려간 생성자가 먼저 끝난 뒤** 부른 생성자의 나머지가 실행된다.

```java
Box()        { this(1, 1); System.out.print("B() "); }
Box(int s)   { this(s, s); System.out.print("B(s) "); }
Box(int w, int h) { … System.out.print("B(w,h) "); }
// new Box()  → B(w,h) B()
// new Box(3) → B(w,h) B(s)
```

### 생성자와 메소드의 차이

| 구분 | 생성자 | 메소드 |
|---|---|---|
| 이름 | 클래스 이름과 같다 | 자유 |
| 반환형 | **없다** (`void`도 안 씀) | 반드시 있다 |
| 호출 | `new` 할 때 자동으로 한 번 | 필요할 때 여러 번 |
| 상속 | 상속되지 않는다 | 상속된다 |

- `void Cat() { }`처럼 반환형을 쓰면 생성자가 아니라 **이름이 클래스와 같은 일반 메소드**가 된다(퀴즈 1번).
- 생성자는 객체의 **처음 상태**를 정하고, setter는 만든 뒤에 **상태를 바꾼다**.

---

## 연습문제

**01.** 생성자의 특징을 세 가지 쓰시오.

<details><summary>풀이</summary>

1. 이름이 클래스 이름과 같다.
2. 반환형이 없다(`void`도 쓰지 않는다).
3. `new`로 객체를 만들 때 자동으로 한 번 호출된다.
4. 생성자를 하나도 만들지 않으면 컴파일러가 매개변수 없는 기본 생성자를 넣어 준다.

</details>

**02.** 다음 코드의 오류를 쓰시오.

```java
class Cat {
    String name;
    Cat(String name) { this.name = name; }
}

Cat c = new Cat();
```

<details><summary>풀이</summary>

생성자를 하나라도 만들면 기본 생성자가 자동으로 만들어지지 않는다. `Cat()`이 없으므로 `new Cat()`은 컴파일 오류이다. `Cat() { }`을 추가하거나 `new Cat("나비")`처럼 쓴다.

</details>

**03.** `Plane()`, `Plane(int id)`, `Plane(int id, String model)`이 모두 `Plane(int id, String model, int passenger)`를 호출하도록 `this(...)`를 사용해 작성하시오.

<details><summary>풀이</summary>

```java
public Plane()                     { this(0, null, 0); }
public Plane(int id)               { this(id, null, 0); }
public Plane(int id, String model) { this(id, model, 0); }
public Plane(int id, String model, int passenger) {
    this.id = id;
    this.model = model;
    this.passenger = passenger;
}
```

`this(...)`는 생성자의 **첫 문장**에 쓴다(수업 기준).

</details>

**04.** `final` 필드와 `static` 필드를 초기화할 수 있는 곳을 각각 쓰시오.

<details><summary>풀이</summary>

- `final` 인스턴스 필드: 선언할 때 또는 **생성자**에서 한 번만
- `static` 필드: 선언할 때 또는 **정적 블록** `static { ... }`에서 (클래스가 처음 로드될 때 한 번 실행)

</details>

**05.** 자바에 C++ 같은 소멸자가 없는 이유와 `finalize()`를 쓰지 않는 이유를 쓰시오.

<details><summary>풀이</summary>

자바는 쓰지 않는 객체를 **가비지 컬렉터**가 자동으로 정리한다. `finalize()`는 언제 호출될지, 호출될지조차 보장되지 않아 deprecated되었다. 파일 같은 자원은 `close()`나 try-with-resources로 직접 정리한다.

</details>

**06.** 다음 코드에서 `new Init()`의 `a`, `b` 값을 쓰시오.

```java
class Init {
    int a = 1;
    int b;
    { b = a * 10; }
    Init() { a = 5; }
}
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `a = 5`, `b = 10`

| 단계 | 실행 내용 | a | b |
|:-:|---|:-:|:-:|
| 1 | 객체 생성, 기본값 | 0 | 0 |
| 2 | 필드 초기값 `a = 1` | 1 | 0 |
| 3 | 초기화 블록 `{ b = a * 10; }` (이때 `a`는 1) | 1 | **10** |
| 4 | 생성자 몸체 `a = 5` | **5** | 10 |

- ⚠ 생성자가 먼저라고 보면 `b = 50`으로 틀린다. 필드 초기값과 초기화 블록은 **생성자 몸체보다 먼저**, 선언된 순서대로 실행된다.

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
class Box {
    static int made;
    final int id;
    static { made = 100; }
    Box()             { this(1, 1); System.out.print("B() "); }
    Box(int s)        { this(s, s); System.out.print("B(s) "); }
    Box(int w, int h) { id = ++made; System.out.print("B(w,h) "); }
}

new Box();
System.out.println();
new Box(3);
System.out.println();
System.out.println(Box.made);
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**

```text
B(w,h) B()
B(w,h) B(s)
102
```

| 단계 | 실행 내용 | made | 출력 |
|:-:|---|:-:|---|
| 0 | 클래스 로드 → `static { made = 100; }` (딱 1회) | 100 | |
| 1 | `new Box()` → `Box()` 진입, 첫 줄 `this(1, 1)` | 100 | |
| 2 | `Box(1, 1)` 실행: `id = ++made` → `id = 101` | **101** | `B(w,h) ` |
| 3 | `Box()`로 돌아와 나머지 실행 | 101 | `B() ` |
| 4 | `new Box(3)` → `Box(int)` 진입, 첫 줄 `this(3, 3)` | 101 | |
| 5 | `Box(3, 3)` 실행: `id = ++made` → `id = 102` | **102** | `B(w,h) ` |
| 6 | `Box(int)`로 돌아와 나머지 실행 | 102 | `B(s) ` |
| 7 | `println(Box.made)` | 102 | `102` |

```text
new Box()  ──▶ Box() ──this(1,1)──▶ Box(w,h)  출력 "B(w,h)"
                 ◀──────────── 복귀 ──────────┘
               출력 "B()"
```

- ⚠ `B() B(w,h)`처럼 호출 순서대로 쓰면 틀린다. **가장 안쪽 생성자의 출력이 먼저** 나온다.
- ⚠ `static { }` 블록은 클래스 로드 시 **한 번만** 실행되므로 객체가 새로 생겨도 `made`가 100으로 초기화되지 않는다.

</details>

**08.** `final` 인스턴스 필드 `id`를 선언만 하고 어느 생성자에서도 값을 넣지 않으면 어떻게 되는지 쓰시오.

<details><summary>풀이</summary>

컴파일 오류(`variable id might not have been initialized`)가 난다. `final` 필드는 선언할 때나 **모든 생성자**에서 반드시 한 번 값을 넣어야 한다.

</details>

**09.** `class Dog { String name; void Dog(String n) { name = n; } }`에서 `new Dog("바둑")`이 컴파일 오류인 이유를 쓰시오.

<details><summary>풀이</summary>

`void Dog(…)`는 반환형이 있어 생성자가 아니라 일반 메소드이다. 생성자가 하나도 없으므로 기본 생성자 `Dog()`만 있어 `Dog(String)`을 호출할 수 없다. `void`를 지워 생성자로 만든다.

</details>

**10.** 정사각형 `Square`를 생성자 체이닝으로 작성하시오. `Square()`는 한 변 1, `Square(int side)`는 주어진 길이로 만들고, 실제 대입은 한 생성자에서만 한다.

<details><summary>풀이</summary>

```java
class Square {
    private int side;
    Square() { this(1); }
    Square(int side) { this.side = side; }
    int area() { return side * side; }
}
```

</details>

**11.** 다음 코드가 컴파일 오류인 이유와 고치는 방법을 쓰시오.

```java
class Id {
    final int id;
    Id() { }
    Id(int id) { this.id = id; }
}
```

<details><summary>풀이</summary>

`Id()` 생성자에서 `final` 필드 `id`를 초기화하지 않아 컴파일 오류(`variable id might not have been initialized`)가 난다. `final` 필드는 선언할 때 또는 **모든 생성자**에서 한 번 초기화해야 한다. `Id() { id = 0; }` 또는 `Id() { this(0); }`으로 고친다.

</details>

**12.** `enum Level { LOW, MID, HIGH }`일 때 다음 식의 값을 쓰시오.

`Level.MID.name() + " " + Level.MID.ordinal() + " " + Level.values().length`

<details><summary>풀이</summary>

`MID 1 3` — `ordinal()`은 **0부터** 시작하는 선언 순서(`LOW=0`, `MID=1`, `HIGH=2`), `values()`는 모든 상수의 배열(길이 3)이다. 없는 이름으로 `valueOf()`를 부르면 `IllegalArgumentException`이 난다([9-2 연습문제](9-2-enumeration.md#연습문제)).

</details>

---

## 9주차 핵심 요약 및 함정

| 규칙 | 핵심 내용 |
|---|---|
| 이름 · 반환형 | 클래스 이름과 같고 **반환형이 없다**(`void`도 안 쓴다). ⚠ `void Cat()`은 생성자가 아니라 일반 메소드 |
| 기본 생성자 | 생성자를 **하나라도 만들면 기본 생성자가 사라진다** → `new Cat()`을 쓰려면 직접 작성 |
| `this(...)` | 같은 클래스의 다른 생성자 호출, 생성자의 **첫 줄**(수업 기준) |
| 복사 생성자 | `Cube(Cube c) { this.side = c.side; }`는 별개의 **새 객체**, `c2 = c1`은 **같은 객체 공유** |
| `final` · `static` | `final` 필드는 **모든 생성자**에서 1회 초기화, `static { }` 블록은 클래스 로드 시 **1회** 실행 |
| 초기화 순서 | **static 블록(1회)** → 필드 기본값 → 필드 초기값 · 초기화 블록(선언 순서) → 생성자 몸체 |
| 열거형 (`enum`) | `ordinal()`은 **0부터**, `values()`는 전체 배열, 없는 이름의 `valueOf()`는 `IllegalArgumentException`, `switch`의 `case`에는 상수명만 |
| 날짜 (`java.time`) | `LocalDate` 등은 **불변**(immutable) → `plusDays()`는 **새 객체를 반환**(`d` 자체는 그대로). `new` 대신 `now()` · `of()` 팩토리 메소드 사용 |

> ⚡ **`this(...)` 체이닝 출력 문제 푸는 법**: 호출을 **화살표로 끝까지 따라간 뒤, 거꾸로 올라오며** 각 생성자의 몸체(출력)를 적는다. 스택처럼 "가장 나중에 불린 생성자가 가장 먼저 끝난다".

### 퀴즈 자주 나오는 오류 점검표 (`Cat` · `Cube`)

- **Cat 코드 오류 4가지 점검 순서** ([9주차 퀴즈 1번](../2-quiz/README.md)): ① 한 파일에 `public class`가 둘인지 → ② 생성자에 반환형(`void`)이 붙었는지 → ③ `this(...)`가 첫 줄인지 → ④ `main`의 `new` 호출과 생성자 매개변수 목록이 모두 맞는지.
- **복사 생성자 vs 참조 대입 (`Cube`, [9주차 퀴즈 3번](../2-quiz/README.md))**:
  ```text
  c2 = new Cube(c1);  (복사 생성자)          c2 = c1;  (참조 대입)
  c1 ──▶ [ side: 20 ]                       c1 ──▶ [ side: 20 ]
  c2 ──▶ [ side: 20 ]  ← 별개의 새 객체      c2 ───┘              ← 같은 객체
  ```
  - ⚠ 부피는 `side * side * side`(= 8000), `side * side`(= 400)는 넓이이다.
- **생성자 vs setter**: 생성자는 객체 생성 시 **한 번만** 초기 상태를 정하고, setter는 생성 이후 **언제든** 상태를 변경하며 유효성 검사를 수행한다. 바뀌면 안 되는 값은 setter 없이 생성자로만 초기화한다.

---

[🏠 9주차 학습 가이드](../README.md) · **[📖 강의 노트](9-1-date-and-time.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 9-2. 열거형 (Enumerations)](9-2-enumeration.md) · 다음: [9주차 강의 예제 코드 ▶](code/README.md)
