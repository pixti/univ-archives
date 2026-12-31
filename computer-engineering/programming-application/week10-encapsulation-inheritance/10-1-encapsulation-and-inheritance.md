# 10-1. 캡슐화 · `this` · 상속 · `super()` · 오버라이딩

[🏠 10주차 학습 가이드](README.md) · **[📖 10-1](10-1-encapsulation-and-inheritance.md)** · [11주차 ▶](../week11-static-collections/README.md)

[◀ 10주차 학습 가이드](README.md) · 다음: [11주차: static과 컬렉션 ▶](../week11-static-collections/README.md)

---

## 1. 캡슐화(Encapsulation)와 Getter / Setter

**캡슐화(Encapsulation)**는 객체의 **필드(변수)를 `private`으로 숨겨 외부의 직접 접근을 막고(보호)**, **메서드(Getter/Setter)를 `public`으로 열어 정해진 규칙을 통해서만 데이터에 접근하게 하는(제어)** 객체지향의 핵심 원칙이다.

![캡슐화 보호막과 Stack → Heap 메모리 참조 구조](images/encapsulation-vault-memory.svg)

### 개인 금고 비유: 왜 변수에 직접 접근하면 안 되는가?

- ❌ **필드를 `public`으로 공개한 경우**: 금고 문을 활짝 열어 두고 지나가는 누구나 돈을 넣거나 빼게 두는 것과 같다. 누군가 실수로 `b1.numberOfPages = -100;`처럼 논리적으로 말이 안 되는 음수 값을 넣더라도 막을 방법이 없다.
- ✅ **Setter ("데이터를 넣는 입구")**: 외부에서 값을 전달받아 **유효성 검사(Validation)**를 거친 뒤에만 필드에 저장한다. 잘못된 데이터를 입구에서 원천 차단하여 데이터의 **무결성(Integrity)**을 지킨다.
- ✅ **Getter ("데이터를 꺼내는 출구")**: 내부 필드 값을 외부로 안전하게 반환한다. 외부 코드가 내부 구현이나 원본 저장 방식을 직접 건드리지 못하게 보호한다.

```java
public class Book {
    private String title;
    private String author;
    private int numberOfPages;

    // Getter: 내용물 확인 창구
    public String getTitle() {
        return title;
    }

    // Setter: 입금 구멍 (검사 로직 추가 가능)
    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getNumberOfPages() {
        return numberOfPages;
    }

    public void setNumberOfPages(int numberOfPages) {
        if (numberOfPages > 0) { // 유효성 검사 단계
            this.numberOfPages = numberOfPages;
        } else {
            System.out.println("페이지는 0보다 커야 합니다.");
        }
    }
}
```

---

## 2. `new` 연산자와 메모리 구조 (Stack vs Heap · GC)

다음 코드가 실행될 때 JVM 메모리 내부에서 어떤 일이 벌어지는지 정확히 이해해야 한다.

```java
public class ExampleBook {
    public static void main(String[] args) {
        Book b1 = new Book();
        b1.setAuthor("Tom");
        b1.setTitle("Java");
        b1.setNumberOfPages(123);

        System.out.println(b1.getAuthor() + b1.getTitle()); // TomJava
    }
}
```

### ① `new` 연산자의 3단계 동작

1. **공간 확보 (Heap 할당)**: `new Book()`이 호출되면 JVM이 `Book` 클래스 설계도를 보고 필요한 메모리 크기(`String` 참조 2개 + `int` 1개 등)를 계산해 **힙(Heap) 영역**에 빈 공간을 할당한다.
2. **생성자 호출 (초기화)**: 할당된 공간에 생성자를 실행해 초기값을 채운다(매개변수 생성자가 실행되면 `"Java"`, `"Tom"`, `100` 등이 즉시 채워진다).
3. **주소 반환 (Stack 연결)**: 완성된 Heap 객체의 주소값(참조)을 **스택(Stack)**에 선언된 지역 변수 `b1`에 저장한다.

### ② Stack vs Heap 이원 구조와 Getter/Setter 동작

- **힙(Heap) — "실제 물건(객체)이 들어가는 창고"**: `new`로 생성된 `Book` 객체의 실제 데이터(`title`, `author`, `numberOfPages`)가 저장된다.
- **스택(Stack) — "주소록(참조 변수)"**: 메서드 내부의 지역 변수 `b1`이 저장된다. `b1`은 책 객체 자체가 아니라 **Heap 객체의 위치(번지수)를 적은 쪽지**만 들고 있다.
- **`b1.setAuthor("Tom")` 실행 흐름**: (1) Stack의 `b1` 주소 확인 → (2) 주소를 따라 Heap의 실제 `Book` 객체로 이동 → (3) 해당 객체 안의 `author` 공간에 `"Tom"` 저장. (Getter는 반대로 Heap에서 값을 읽어 반환한다.)

### ③ 가비지 컬렉터 (GC: Garbage Collector)

`b1 = null;`처럼 더 이상 어떤 참조 변수도 해당 Heap 객체를 가리키지 않게 되면, 자바의 **가비지 컬렉터(GC)**가 도달 불가능한 객체를 감지하여 자동으로 메모리를 회수한다. 덕분에 개발자가 C/C++처럼 `free`/`delete`로 메모리를 수동 해제할 필요가 없다.

---

## 3. 생성자 심화와 `this` 키워드

### 생성자를 사용하는 이유 3가지

1. **객체 생성과 동시에 초기화**: `new Book()` 후 Setter 3번(총 4줄)을 `new Book("자바의 정석", "남궁성", 500)` **단 1줄**로 단축한다.
2. **필수 데이터 누락 방지 (강제성)**: 제목 없는 책이 존재하지 않도록 필수 인자를 받는 생성자만 두어 객체의 무결성을 높인다.
3. **메모리 효율과 가독성**: 공간 확보와 동시에 값이 채워져 로직이 깔끔해진다.

```java
// 생성자 오버로딩 예시 (10강 실습)
public class Book {
    private String title;
    private String author;
    private int numberOfPages;

    // 1. 기본 생성자: 빈 공간만 먼저 생성 (title=null, author=null, numberOfPages=0)
    public Book() {}

    // 2. 매개변수 생성자: 생성과 동시에 필수 값 초기화
    public Book(String title, String author, int numberOfPages) {
        this.title = title;
        this.author = author;
        this.numberOfPages = numberOfPages;
    }
}
```

### ★ `this` 키워드의 3가지 핵심 용도

`this`는 **"현재 코드를 실행하고 있는 바로 그 객체 자신"**을 가리키는 예약어이다.

| 용도 | 코드 예시 | 설명 |
|---|---|---|
| **1. 필드와 매개변수 이름 구분** | `this.title = title;` | 매개변수를 `a, b, c` 대신 `title, author`처럼 직관적으로 지을 수 있다. `this.`를 빼고 `title = title;`이라 쓰면 매개변수가 자기 자신에게 대입되어 **필드 값이 변하지 않는 심각한 버그**가 발생한다. |
| **2. 같은 클래스 내 다른 생성자 호출 (`this()`)** | `public Book(String title) { this(title, "작가미상", 0); }` | 여러 생성자 간의 중복 초기화 코드를 제거한다. ⚠ **주의: `this(...)`는 반드시 생성자의 첫 번째 줄에만 올 수 있다.** |
| **3. 자기 자신(객체) 전달/출력** | `public void printMyself() { System.out.println(this); }` | 메서드 내부에서 현재 실행 중인 객체 자체의 참조를 다른 메서드나 출력문으로 넘길 때 사용한다. |

### `getInitials()`의 자바 표준 API 리팩터링 (수업 실습)

9강의 아스키 범위 비교(`currentChar >= 'A' && currentChar <= 'Z'`)를 10강에서는 `this.author` 명시와 **`Character.isUpperCase()`** 메서드로 더 읽기 쉽게 개선하였다.

```java
public String getInitials() {
    String initials = "";
    for (int i = 0; i < this.author.length(); i++) {
        char currentChar = this.author.charAt(i);
        if (Character.isUpperCase(currentChar)) { // 대문자 판별 표준 메서드
            initials = initials + currentChar + '.';
        }
    }
    return initials;
}
```

---

## 4. 상속(Inheritance)과 `super()` 생성자 체이닝

**상속(Inheritance)**은 `extends` 키워드를 사용해 기존 부모 클래스(`Book`)의 필드와 메서드를 물려받아 새로운 자식 클래스(`ScienceBook`)를 정의하는 기법이다.

![상속 계층(extends) · super() 생성자 체이닝 · @Override 동적 바인딩](images/inheritance-super-override.svg)

### ① 상속의 힘: 코드 0줄로 부모 기능 재사용

```java
public class ScienceBook extends Book {}
```

`ScienceBook` 내부가 비어 있더라도 `Book`을 상속받았기 때문에 아래 코드가 즉시 동작한다.

```java
ScienceBook sb1 = new ScienceBook();
sb1.setAuthor("Ann Kim");
System.out.println(sb1.getAuthor()); // Ann Kim
```

### ② 자식 고유 필드 추가와 `super(...)` 생성자 체이닝

`ScienceBook`에 전공 분야(`area`)를 추가하고, 생성자에서 `super(...)`로 부모 생성자를 호출해 코드 중복을 제거한다.

```java
public class ScienceBook extends Book {
    private String area; // 💡 수업 캡처에서는 package-private 'String area;'였으나 캡슐화 원칙상 private 권장

    public ScienceBook(String title, String author, int numberOfPages, String area) {
        super(title, author, numberOfPages); // ① 부모(Book) 영역 먼저 초기화
        this.area = area;                    // ② 자식(ScienceBook) 고유 필드 초기화
    }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
}
```

- **`super(title, author, numberOfPages)`의 의미**: *"자식 객체를 완성하기 전에 부모(`Book`) 생성자 로직을 먼저 실행해 부모 영역을 초기화하라"*는 명령이다. (`this()`와 마찬가지로 **생성자의 첫 번째 줄**에 와야 한다.)
- **Heap 메모리 내부 구조**: `new ScienceBook("Flutter", "Jimmy Park", 999, "Computer")`가 생성되면, Heap의 **하나의 객체 내부에 부모 영역(`title`, `author`, `numberOfPages`)과 자식 영역(`area`)이 합쳐진 상태**로 존재한다.
- 실행 예시: `sb2.getTitle() + sb2.getAuthor() + sb2.getNumberOfPages() + sb2.getArea()` → `FlutterJimmy Park999Computer`.

---

## 5. ★ 오버라이딩(Override) vs 오버로딩(Overload) vs 오버라이트(Overwrite)

### 3가지 용어 완벽 구분

| 구분 | 의미 | 발생 위치 | 규칙 | 비유 |
|---|---|---|---|---|
| **오버라이딩 (Override)** | **재정의** (부모 메서드 로직 교체) | **상속 관계** (부모-자식 클래스) | 메서드 **이름 · 매개변수 · 리턴 타입** 모두 동일 | 물려받은 집의 외관은 그대로 두고 내부 인테리어만 교체 |
| **오버로딩 (Overload)** | **다중 정의** (같은 이름, 다른 인자) | **같은 클래스** 내부 | 이름은 같고 **매개변수의 개수나 타입**이 반드시 다름 | 종이 넣으면 문서, 인화지 넣으면 사진이 나오는 프린터 |
| **오버라이트 (Overwrite)** | **덮어쓰기** (파일 저장 용어) | 자바 다형성 공식 용어 **아님** ❌ | 파일 시스템에서 기존 파일을 지우고 새로 덮어쓰는 것 | "메서드를 오버라이트했다"는 표현은 대부분 오버라이드의 오용 |

```java
// 오버라이딩 예시 (상속 관계)
class Animal {
    void sound() { System.out.println("소리를 냅니다."); }
}
class Dog extends Animal {
    @Override
    void sound() { System.out.println("멍멍!"); }
}

// 오버로딩 예시 (같은 클래스 내부)
class Calculator {
    int add(int a, int b) { return a + b; }
    double add(double a, double b) { return a + b; }
}
```

### ★ 오버라이딩의 4가지 필수 규칙과 `@Override`

1. **메서드 이름 동일**: 부모 메서드와 이름이 정확히 같아야 한다.
2. **매개변수(파라미터) 동일**: 개수, 타입, 순서가 모두 일치해야 한다 (하나라도 다르면 오버로딩이 되어 버린다).
3. **리턴 타입 동일**: 반환하는 자료형이 같아야 한다(자식 타입을 반환하는 공변 반환 타입은 허용).
4. **접근 제어자 축소 금지**: 부모가 `public`으로 열어 둔 메서드를 자식이 `private`이나 `default`로 좁힐 수 없다 (**같거나 더 넓은 범위로만 가능**).
5. **`@Override` 어노테이션**: 컴파일러에게 보내는 **"재정의 검증 요청서"**이다. 만약 부모에 `getInitials()`가 있는데 자식에 `getInitial()`로 오타를 내면 `@Override`가 컴파일 오류를 즉시 띄워 실수를 막아 주며, 다른 개발자에게도 재정의 메서드임을 한눈에 알려 준다.

### 수업 실습: `super.getInitials()`를 활용한 확장형 오버라이딩

```java
@Override
public String getInitials() {
    // 1. super.getInitials()로 부모가 계산한 이니셜을 먼저 재사용 (예: "J.P.")
    String parentInitials = super.getInitials();

    // 2. 자식 고유의 과학 분야 정보를 덧붙여서 반환 (예: "J.P. [Computer]")
    return parentInitials + " [" + this.area + "]";
}
```

- 부모 로직을 통째로 복사·붙여넣기하지 않고 `super.getInitials()`로 호출해 재사용함으로써 유지보수성을 극대화한다.
- 또한 `Book ref = sb2; ref.getInitials();`처럼 **부모 타입 참조 변수로 자식 객체를 가리킬 때**, 컴파일 시점이 아닌 **실행 시점(런타임)의 실제 객체(`ScienceBook`)의 메서드가 호출되는 동적 바인딩(Dynamic Binding)**이 동작해 `"J.P. [Computer]"`가 반환된다.

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

| 연계 과목 | 연결 문서 | 심화 학습 포인트 |
|---|---|---|
| **자바프로그래밍** | [7-2. `this` · 정적 필드 · 정적 메서드](../../java-programming/week07-classes/1-lecture/7-2-this-static-fields-static-methods.md) | `this` 참조와 `this()` 생성자 호출 제약 규칙 심화 |
| **자바프로그래밍** | [7-3. 접근 제어자 · 스코프 · 오버로딩](../../java-programming/week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md) | 변수 섀도잉(Shadowing)과 메서드 오버로딩 판별 기준 |
| **자바프로그래밍** | [10-1. 상속 · 접근 제어 · 오버라이딩](../../java-programming/week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md) | `super()`, `super.method()`, 오버라이딩 접근 제어자 규칙, `final` 클래스/메서드 |
| **자바프로그래밍** | [10-3. 바인딩 · 익명 클래스 · 캐스팅](../../java-programming/week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md) | 업캐스팅과 **동적 바인딩(Dynamic Binding)**의 런타임 동작 원리 |
| **자료구조** | [1-1. 자료구조 소개 · 추상화 · 캡슐화](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) | `Date` 클래스의 `month=2, day=30` 차단 사례와 본 강의 `setNumberOfPages(-100)` 차단의 동일한 캡슐화 원리 |
| **자료구조** | [1-4. 자료구조를 위한 자바 복습](../../data-structures/week01-intro/1-4-java-review.md) | 모든 멤버 변수 `private` 필수 원칙, `InheritedStack extends LinkedList` 상속 사례, JVM 메모리와 GC |
| **자료구조** | [과제 1: 좋은 코드 원칙](../../data-structures/assignments/hw1-basics/README.md) | `private` 미준수 시 감점, Entity 클래스 불필요한 임시 변수 배제 원칙 |

---

## 핵심 요약

- **캡슐화**: 필드는 `private`으로 보호하고, 유효성 검사가 담긴 `public` Getter/Setter를 통해 안전하게 제어한다.
- **`new`와 메모리**: `new`는 Heap에 객체를 할당 → 생성자 초기화 → Stack 변수에 주소 반환 순으로 동작하며, 참조가 끊긴 객체는 GC가 회수한다.
- **`this`**: (1) 필드/매개변수 구분(`this.title = title`), (2) 다른 생성자 호출(`this(...)`, 반드시 첫 줄), (3) 객체 자신 참조 전달.
- **상속과 `super()`**: `extends`로 부모 기능을 물려받고, 자식 생성자 첫 줄에서 `super(...)`로 부모 영역을 먼저 초기화한다.
- **오버라이딩(`@Override`)**: 상속 관계에서 이름·매개변수·리턴 타입을 동일하게 유지하며 로직을 재정의하며, 접근 제어자는 부모보다 좁힐 수 없다.
- 전체 실습 코드는 [Book.java](code/Book.java), [ScienceBook.java](code/ScienceBook.java), [ExampleBook.java](code/ExampleBook.java)에서 확인할 수 있다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 생성자 <code>public Book(String title) { title = title; }</code>처럼 <code>this.</code>를 빠뜨리면 어떤 문제가 발생하는가?</summary>

- **정답**: 매개변수 `title`에 자기 자신의 값을 다시 대입하는 **자기 대입(Self-assignment)**이 일어나며, 객체의 실제 필드 `this.title`은 초기화되지 않고 `null`로 남는다.
- **해설**: 지역 변수(매개변수)가 필드보다 우선순위가 높아 필드가 가려진다(Shadowing). 반드시 `this.title = title;`로 작성해야 Heap 객체의 필드에 값이 저장된다.

</details>

<details>
<summary><strong>Q2.</strong> <code>ScienceBook</code> 생성자에서 <code>this.area = area;</code>를 먼저 쓰고 둘째 줄에 <code>super(title, author, numberOfPages);</code>를 적으면 컴파일이 되는가?</summary>

- **정답**: **컴파일 오류**가 발생한다.
- **해설**: 자바 문법상 `super(...)`(및 `this(...)`) 호출은 **생성자의 반드시 첫 번째 실행 문장**이어야 한다. 부모 객체 영역이 먼저 초기화되어야 자식 객체가 안전하게 확장될 수 있기 때문이다.

</details>

<details>
<summary><strong>Q3.</strong> 부모 클래스 <code>Book</code>에 <code>public String getInitials()</code>가 정의되어 있을 때, 자식 클래스 <code>ScienceBook</code>에서 <code>@Override private String getInitials()</code>로 재정의할 수 있는가?</summary>

- **정답**: **불가능하다 (컴파일 오류).**
- **해설**: 오버라이딩 시 자식 메서드의 접근 제어자는 부모보다 **더 좁은 범위로 축소할 수 없다**(`public` → `private` 불가). 부모가 `public`이면 자식도 반드시 `public`이어야 한다.

</details>

<details>
<summary><strong>Q4.</strong> <code>Book b = new ScienceBook("Flutter", "Jimmy Park", 999, "Computer");</code>일 때 <code>b.getInitials()</code>의 실행 결과는 무엇이며, 그 이유는 무엇인가?</summary>

- **정답**: `"J.P. [Computer]"`가 반환된다.
- **해설**: 참조 변수의 선언 타입은 부모(`Book`)이지만 실제 Heap에 생성된 객체는 자식(`ScienceBook`)이다. 자바의 **동적 바인딩(Dynamic Binding)**에 의해 런타임에 `ScienceBook`의 오버라이딩된 `getInitials()`가 실행되어, `super.getInitials()`(`"J.P."`)에 `" [Computer]"`가 결합되어 반환된다.

</details>

---

[🏠 10주차 학습 가이드](README.md) · **[📖 10-1](10-1-encapsulation-and-inheritance.md)** · [11주차 ▶](../week11-static-collections/README.md)

[◀ 10주차 학습 가이드](README.md) · 다음: [11주차: static과 컬렉션 ▶](../week11-static-collections/README.md)
