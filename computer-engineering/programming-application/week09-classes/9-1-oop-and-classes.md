# 9-1. 객체지향 프로그래밍(OOP)과 클래스 · 생성자 · 메서드

[🏠 9주차 학습 가이드](README.md) · **[📖 9-1](9-1-oop-and-classes.md)** · [10주차 ▶](../week10-encapsulation-inheritance/README.md)

[◀ 9주차 학습 가이드](README.md) · 다음: [10주차: 캡슐화와 상속 ▶](../week10-encapsulation-inheritance/README.md)

---

## 1. 객체지향 프로그래밍(OOP)과 4대 특성

**객체지향 프로그래밍(OOP: Object-Oriented Programming)**이란 프로그램을 단순히 명령어의 순차적 나열로 보는 것이 아니라, **데이터(속성)와 기능(메서드)을 가진 '객체(Object)'들의 집합**으로 파악하고 이들 간의 상호작용을 통해 프로그램을 구성하는 방식이다.

![객체지향 프로그래밍(OOP)의 4대 특성](images/oop-four-pillars.svg)

| ★ 4대 특성 | 개념 | 핵심 도구 | 목적 |
|---|---|---|---|
| **1. 캡슐화 (Encapsulation)** | 데이터(변수)와 그 데이터를 처리하는 함수(메서드)를 하나로 묶고 외부로부터 데이터를 보호 | 접근 제어자(`private`, `public` 등), Getter/Setter | **정보 은닉(Information Hiding)**을 통해 외부의 잘못된 조작으로부터 객체 상태 보호 |
| **2. 상속 (Inheritance)** | 기존 클래스(부모)의 기능을 그대로 물려받아 새로운 클래스(자식)를 생성 | `extends` 키워드, `super()` | 코드 **재사용성** 향상 및 계층 구조를 통한 프로그램의 논리적 조직화 |
| **3. 다형성 (Polymorphism)** | 하나의 타입이나 메서드가 여러 가지 형태로 동작하는 성질 | 오버라이딩(Overriding), 오버로딩(Overloading), 인터페이스 | 코드 **유연성** 향상 — 부모 타입 변수로 다양한 자식 객체 참조 가능 |
| **4. 추상화 (Abstraction)** | 객체의 복잡한 내부 구현을 숨기고 사용자에게 필요한 공통 특성(속성과 기능)만 추출하여 정의 | 추상 클래스(`abstract`), 인터페이스(`interface`) | 복잡성 감소 및 시스템 **설계와 구현의 분리** |

> 💡 **참고 — 연산자에도 나타나는 다형성(수업 보충)**:  
> 자료형에 따라서도 동일한 기호가 다르게 동작한다. 예를 들어 `+` 연산자는 `int` 타입에서는 **숫자 덧셈**(`1 + 2 → 3`)을 수행하지만, `String` 타입에서는 **문자열 결합**(`"Java" + "!" → "Java!"`)을 수행한다. 이 역시 하나의 연산이 타입에 따라 여러 형태로 동작하는 다형성의 직관적인 사례이다.

---

## 2. 클래스(Class)와 객체(Object) · 인스턴스(Instance)

### 설계도(Class) vs 실체(Object)

교안의 `Class Person` 예시처럼, 하나의 클래스는 객체가 가져야 할 **속성(Attributes)**과 **동작(Behaviour)**을 묶어 정의한 틀이다.

- **속성 (Attribute, Property, Member, Field)**: 객체의 상태를 저장하는 변수 (예: `Person`의 `age`, `name`, `height`, `Book`의 `title`, `author`, `numberOfPages`).
- **동작 (Behaviour, Method)**: 객체가 수행하는 행동을 정의한 메서드 (예: `Person`의 `walking()`, `speaking()`, `eating()`, `Book`의 `getInitials()`).
- **인스턴스 (Instance / Object)**: `Class Person` 설계도로부터 실제로 생성된 개별 실체 (`CAROL`, `JOHN`, `ALICE`).

![클래스(설계도) vs 객체(Heap 인스턴스) 및 객체 배열 메모리 구조](images/class-vs-object-memory.svg)

| 구분 | 클래스 (Class: 설계도) | 객체 (Object: 실체) |
|---|---|---|
| **개념** | 객체를 만들기 위한 틀이나 설계도 | 클래스 설계도를 바탕으로 **Heap 메모리**에 실제 생성된 실체 |
| **메모리** | 객체 생성 전까지 **인스턴스 메모리를 직접 차지하지 않음** (실체가 없는 추상적 상태) | `new` 연산자로 생성되어 **실제 Heap 메모리를 차지**함 |
| **특징** | 속성(변수)과 동작(메서드)을 정의 | 자신만의 고유한 상태(데이터)를 보유하고 정의된 기능을 수행 |
| **용어 / 예시** | `public class Car { ... }` | 생성 과정을 **인스턴스화(Instantiation)**, 생성된 객체를 **인스턴스(Instance)**라 함 (`Car myCar = new Car();`) |

### ★ 선언 문법과 명명 규칙 (수업 핵심 포인트)

```java
// 기본형 변수 선언과 클래스 객체 선언은 완전히 같은 위치·구조를 가진다.
int i;                       // 자료형(int)   + 변수명(i)
Book b1;                     // 클래스명(Book) + 객체(참조변수)명(b1)

// 객체 생성(인스턴스화) 기본 문법: 클래스명 객체명 = new 클래스명(파라미터);
Car myCar = new Car();
Book b2 = new Book();
b3 = new Book();             // 이미 Book 타입으로 선언된 변수 b3에 새 객체 할당
```

- 💡 **`int i;` vs `Book b1;`**: `Book`이라는 클래스를 먼저 정의해 두지 않고 `Book b1;`을 쓰면, 존재하지 않는 자료형을 쓰는 것과 마찬가지로 컴파일 오류가 발생한다. 즉 클래스는 **개발자가 직접 만드는 새로운 사용자 정의 자료형**이다.
- **명명 규칙 (Naming Convention)**:
  - **클래스명**: 반드시 **대문자로 시작**하는 `PascalCase` (예: `Book`, `ExampleBooks`, `Car`).
  - **변수명 · 메서드명**: 띄어쓰기 없이 **소문자로 시작**하고 단어 경계만 대문자로 쓰는 `camelCase` (예: `numberOfPages`, `getInitials`, `myCar`).

---

## 3. 인스턴스 변수와 Dot 표기법(`.`)

클래스 내부에 선언한 데이터 요소를 **인스턴스 변수(Instance Variable, 필드)**라 하며, 생성된 객체의 속성에 접근할 때는 **점 표기법(Dot notation, `.`)**을 사용한다.

```java
class Book {
    String title;
    String author;
    int numberOfPages;
}

class ExampleBooks {
    public static void main(String[] args) {
        Book b = new Book();
        b.title = "Thinking in Java";
        b.author = "Bruce Eckel";
        b.numberOfPages = 1129;

        System.out.println(b.title + " : " + b.author + " : " + b.numberOfPages);
    }
}
```

- 실행 결과: `Thinking in Java : Bruce Eckel : 1129`
- **동작 과정**: `new Book()`이 Heap에 `title`, `author`, `numberOfPages` 공간을 만들고, 참조 변수 `b`가 그 객체를 가리킨다. 이후 `b.title = ...`처럼 `.` 연산자로 해당 객체의 필드에 값을 설정하고 읽어 들인다.

> ⚠ **설계 예고 (10주차 캡슐화 연결)**: 위 코드는 문법 입문을 위해 `b.title`처럼 필드에 직접 접근하고 있다. 그러나 실전 객체지향과 [자료구조 좋은 코드 원칙](../../data-structures/assignments/hw1-basics/README.md)에서는 모든 필드를 `private`으로 숨기고 `public` 생성자 및 Getter/Setter를 통해 접근해야 한다. 9주차 실습 코드([Book.java](code/Book.java))에서는 캡슐화를 반영한 형태로 정리하였다.

---

## 4. 생성자(Constructor)와 생성자 오버로딩

### 생성자의 정의와 2가지 문법 규칙

**생성자(Constructor)**는 `new` 연산자로 객체가 생성될 때 자동으로 호출되어 **인스턴스를 올바르게 초기화(initialized)**하는 특수한 메서드이다.

1. **이름이 소속 클래스 이름과 완전히 동일**해야 한다 (대소문자 일치).
2. **반환 타입을 아예 표기하지 않는다** (`void`조차 적지 않는다).

```java
class Book {
    String title;
    String author;
    int numberOfPages;

    // 매개변수 3개를 받아 객체를 생성과 동시에 초기화하는 생성자
    Book(String tit, String aut, int num) {
        title = tit;
        author = aut;
        numberOfPages = num;
    }
}

class ExampleBooks2 {
    public static void main(String[] args) {
        Book b = new Book("Thinking in Java", "Bruce Eckel", 1129);
        System.out.println(b.title + " : " + b.author + " : " + b.numberOfPages);
    }
}
```

- **생성자의 장점**: 이전(`ExampleBooks`)에는 `new Book()`으로 빈 객체를 만든 뒤 `b.title`, `b.author`, `b.numberOfPages`를 3줄에 걸쳐 일일이 대입해야 했다. 생성자를 정의하면 `new Book("Thinking in Java", "Bruce Eckel", 1129)` **단 한 줄로 생성과 초기화를 동시에 완료**할 수 있다. 첫 번째 인자 `"Thinking in Java"`가 매개변수 `tit`로 전달되어 객체의 `title` 필드에 저장된다.

### ★ 기본 생성자(Default Constructor) 자동 생성과 소멸 함정

![기본 생성자 규칙과 생성자 오버로딩 호출 흐름](images/constructor-overloading-flow.svg)

- 클래스 안에 **생성자를 하나도 정의하지 않으면**, 자바 컴파일러가 매개변수가 없는 빈 **기본 생성자(`Book() {}`)**를 내부적으로 자동 추가한다.
- ⚠ **주의 — 수업 실습 컴파일 에러 사례**: VS Code(`Ctrl+Shift+P` → `Java: Create Java Project...` → 프로젝트 `Book`)에서 `Book(String tit, String aut, int num)` 생성자를 추가한 상태에서 기존 `ExampleBooks`의 `Book b = new Book();`를 실행하면 다음 컴파일 오류가 발생한다.

```text
The constructor Book() is undefined
```

- **원인**: 매개변수가 있는 생성자를 **하나라도 직접 정의하는 순간, 컴파일러는 기본 생성자 `Book() {}`를 더 이상 자동 제공하지 않기 때문**이다.
- **해결 방법 (생성자 오버로딩)**:
  - ✅ **방법 A — 기본 생성자 명시**: 내용 없는 `Book() {}`를 클래스에 직접 적어 `new Book()` 호출을 허용한다.
  - ✅ **방법 B — `this()`를 이용한 기본값 위임**: 빈 생성자로 호출하더라도 최소한의 기본값이 채워지도록 다른 생성자를 호출한다.
    ```java
    Book() {
        this("제목없음", "작가미상", 0); // 같은 클래스의 3-인자 생성자 호출
    }
    ```

### 다중 생성자 (Multiple Constructors / 생성자 오버로딩)

한 클래스 안에 **매개변수의 개수 또는 타입이 다르다면** 생성자를 여러 개 정의할 수 있다. 이를 **생성자 오버로딩(Constructor Overloading)**이라 한다.

```java
class Book {
    String title;
    String author;
    int numberOfPages;
    String ISBN;

    // 1. 기본 생성자
    Book() {}

    // 2. 저자만 받는 생성자 (수업 실습 확장 예시)
    Book(String aut) {
        title = "C++";
        author = aut;
        numberOfPages = 999;
        ISBN = "unknown";
    }

    // 3. ISBN 생략 시 기본값 "unknown" 설정 (교안 슬라이드 13)
    Book(String tit, String aut, int num) {
        title = tit;
        author = aut;
        numberOfPages = num;
        ISBN = "unknown";
    }

    // 4. ISBN까지 모두 지정하는 생성자 (교안 슬라이드 13)
    Book(String tit, String aut, int num, String isbn) {
        title = tit;
        author = aut;
        numberOfPages = num;
        ISBN = isbn;
    }
}
```

```java
// ExampleBooks3 실행 예시
Book b1 = new Book("Thinking in Java", "Bruce Eckel", 1129);
Book b2 = new Book("Thinking in Java", "Bruce Eckel", 1129, "0-13-027363-5");
// b1 출력 -> Thinking in Java : Bruce Eckel : 1129 : unknown
// b2 출력 -> Thinking in Java : Bruce Eckel : 1129 : 0-13-027363-5
```

> ⚠ **교안 오타 주의 (`0class1.pptx` 슬라이드 14)**: 교안 코드에는 `"0-13-027363-5"`가 전달되지만 하단 출력 예시에는 `0-13-027362-5`로 오타가 표기되어 있다. 실제 실행 결과는 전달한 문자열 그대로 `0-13-027363-5`가 출력된다.

---

## 5. 메서드(Method)와 객체 배열(`Book[]`)

### 인스턴스 메서드 작성과 호출 (`getInitials()`)

**메서드(Method)**는 인스턴스(또는 클래스)가 받을 수 있는 메시지(동작)를 함수 형태로 구현한 것이다. 매개변수와 반환 타입을 명시하며, 객체에 점 표기법(`.`)을 찍어 호출한다.

```java
// 저자 이름에서 영문 대문자만 뽑아 이니셜 생성 (예: "Bruce Eckel" -> "B.E.")
public String getInitials() {
    String initials = "";
    for (int i = 0; i < author.length(); i++) {
        char currentChar = author.charAt(i);
        if (currentChar >= 'A' && currentChar <= 'Z') {
            initials = initials + currentChar + '.';
        }
    }
    return initials;
}
```

- `ExampleBooks4` 호출: `Book b = new Book("Thinking in Java", "Bruce Eckel", 1129);` → `b.getInitials()`는 `"B.E."`를 반환한다.
- **수업 실습 예시**: `Book b1 = new Book("지비만 잡이도", "Tommy Kim", 333);` → `b1.author`는 `"Tommy Kim"`, `b1.getInitials()`는 `"T.K."`를 출력한다.
- 💡 **참고 (성능 개선 포인트)**: 반복문 안에서 `String`에 `+` 결합을 반복하면 매번 새 문자열 객체가 생성된다. 실무·실습 코드([Book.java](code/Book.java))에서는 `StringBuilder`를 사용하면 더 효율적이다.

### ★ 객체 배열 (`Book[]`, `ExampleBooks5`)

여러 권의 책 객체를 하나의 배열로 묶어 반복 처리할 수 있다.

```java
class ExampleBooks5 {
    public static void main(String[] args) {
        Book[] a = new Book[3]; // 1단계: Book 참조 변수 3칸짜리 배열 생성 (초기값은 모두 null!)

        // 2단계: 각 배열 칸에 실제 Book 인스턴스를 생성해 주소 저장
        a[0] = new Book("Thinking in Java", "Bruce Eckel", 1129);
        a[1] = new Book("Java in a nutshell", "David Flanagan", 353);
        a[2] = new Book("Java network programming", "Elliott Rusty Harold", 649);

        for (int i = 0; i < a.length; i++) {
            System.out.println("Initials: " + a[i].getInitials());
        }
    }
}
```

- 실행 결과:
  ```text
  Initials: B.E.
  Initials: D.F.
  Initials: E.R.H.
  ```
- ⚠ **주의 — `NullPointerException` 함정**: `Book[] a = new Book[3];`은 책 3권을 실제로 만드는 것이 아니라 **책의 주소를 담을 수 있는 빈 참조 칸 3개(`null`, `null`, `null`)만 확보**하는 것이다. 각 칸에 `a[i] = new Book(...)`을 할당하지 않고 `a[0].getInitials()`를 호출하면 즉시 `NullPointerException`이 발생한다.

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

이번 9주차의 클래스·생성자·객체 배열 개념은 다른 전공 과목의 이론과 1:1로 맞물려 있다.

| 연계 과목 | 연결 문서 | 심화 학습 포인트 |
|---|---|---|
| **자바프로그래밍** | [7-1. 클래스 정의 · 필드 · 메서드](../../java-programming/week07-classes/1-lecture/7-1-class-definition-fields-methods.md) | 클래스 구성 요소, 객체 생성과 참조 모델의 문법적 심화 |
| **자바프로그래밍** | [7-3. 접근 제어자 · 스코프 · 오버로딩](../../java-programming/week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md) | 메서드·생성자 오버로딩의 시그니처 판별 규칙(리턴 타입만 다른 경우 불가) |
| **자바프로그래밍** | [9-3. 생성자와 소멸자](../../java-programming/week09-constructors/1-lecture/9-3-constructors-and-destructors.md) | 기본 생성자, `this()` 체이닝, 객체 초기화 순서와 가비지 컬렉션 |
| **자료구조** | [1-1. 자료구조 소개 · 추상화 · ADT](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) | OOP의 **추상화·캡슐화**가 자료구조의 **ADT(추상데이터타입)** 설계로 확장되는 원리 |
| **자료구조** | [1-4. 자료구조를 위한 자바 복습](../../data-structures/week01-intro/1-4-java-review.md) | Entity 클래스 설계 원칙(`private` 필드, 불필요한 임시 멤버 금지, `final` 상수) |
| **자료구조** | [2-1. 리스트 ADT와 배열 리스트](../../data-structures/week02-array-list/2-1-array-list.md) | `Book[] a = new Book[3]`이 **참조 자료형 배열**로서 주소만 연속 저장해 $O(1)$ 임의 접근을 보장하는 메모리 원리 |
| **자료구조** | [과제 1: 좋은 코드 원칙 체크리스트](../../data-structures/assignments/hw1-basics/README.md) | `PascalCase`/`camelCase`/`UPPER_SNAKE_CASE` 네이밍, `private` 캡슐화, 생성자 초기화 |

---

## 핵심 요약

- **OOP 4대 특성**: **캡슐화**(정보 은닉), **상속**(재사용·계층화), **다형성**(하나의 타입/메서드가 다양한 형태로 동작), **추상화**(핵심 특성 추출·설계와 구현 분리).
- **클래스**는 메모리를 차지하지 않는 설계도이고, **객체(인스턴스)**는 `new`로 Heap에 생성된 실체이다.
- **생성자**는 클래스명과 같고 반환 타입이 없다. 매개변수가 있는 생성자를 하나라도 정의하면 **기본 생성자는 자동 생성되지 않으므로** 필요 시 직접 명시(생성자 오버로딩)해야 한다.
- **객체 배열(`Book[]`)**은 참조 변수 배열이므로 배열 생성 후 각 원소에 반드시 `new Book(...)`을 개별 할당해야 한다.
- 전체 실습 코드는 [Book.java](code/Book.java)와 [ExampleBooks.java](code/ExampleBooks.java)에서 직접 컴파일·실행해 볼 수 있다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>Book</code> 클래스에 <code>Book(String title, String author, int pages)</code> 생성자만 정의한 상태에서 <code>Book b = new Book();</code>을 작성하면 어떤 일이 발생하며, 해결 방법은 무엇인가?</summary>

- **정답**: `The constructor Book() is undefined` **컴파일 오류**가 발생한다.
- **해설**: 매개변수가 있는 생성자를 하나라도 정의하면 컴파일러가 기본 생성자 `Book() {}`를 자동 제공하지 않는다. 해결하려면 (1) `Book() {}` 기본 생성자를 명시적으로 추가하거나, (2) `Book() { this("제목없음", "작가미상", 0); }`처럼 `this()`로 기본값을 위임하는 기본 생성자를 오버로딩한다.

</details>

<details>
<summary><strong>Q2.</strong> 다음 코드가 런타임에 <code>NullPointerException</code>을 발생시키는 이유를 설명하라.<br><code>Book[] arr = new Book[3]; System.out.println(arr[0].getInitials());</code></summary>

- **정답**: `new Book[3]`은 `Book` 객체 3개를 만든 것이 아니라 `Book` 참조 변수 3칸(초기값 `null`)만 할당했기 때문이다.
- **해설**: `arr[0]`이 `null`인 상태에서 `.getInitials()`를 호출하면 가리키는 객체가 없어 `NullPointerException`이 발생한다. 반드시 `arr[0] = new Book("...", "...", 100);`처럼 실제 인스턴스를 생성해 대입한 뒤 메서드를 호출해야 한다.

</details>

<details>
<summary><strong>Q3.</strong> 생성자 오버로딩이 성립하기 위한 필수 조건은 무엇인가? 반환 타입을 다르게 적으면 오버로딩이 되는가?</summary>

- **정답**: 매개변수의 **개수** 또는 **타입**(순서 포함)이 달라야 한다. 또한 생성자는 애초에 **반환 타입 자체가 없으므로** 반환 타입으로 구분할 수 없다.
- **해설**: 컴파일러는 `new Book(...)` 호출 시 전달된 인자의 개수와 타입 목록(시그니처)만 보고 호출할 생성자를 결정한다.

</details>

<details>
<summary><strong>Q4.</strong> <code>Book</code> 객체의 <code>author</code>가 <code>"Elliott Rusty Harold"</code>일 때 <code>getInitials()</code>의 반환값은 무엇인가?</summary>

- **정답**: `"E.R.H."`
- **해설**: `getInitials()`는 문자열을 처음부터 끝까지 순회하며 `'A' <= ch && ch <= 'Z'` 조건을 만족하는 영문 대문자(`'E'`, `'R'`, `'H'`)를 찾을 때마다 뒤에 `'.'`을 붙여 누적 반환한다.

</details>

---

[🏠 9주차 학습 가이드](README.md) · **[📖 9-1](9-1-oop-and-classes.md)** · [10주차 ▶](../week10-encapsulation-inheritance/README.md)

[◀ 9주차 학습 가이드](README.md) · 다음: [10주차: 캡슐화와 상속 ▶](../week10-encapsulation-inheritance/README.md)
