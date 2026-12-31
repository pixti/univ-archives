# 1-2. 객체지향 프로그래밍(OOP) · 클래스 · 상속 · 인터페이스

[🏠 1주차 학습 가이드](README.md) · [1-1](1-1-java-fundamentals.md) · **[📖 1-2](1-2-oop-classes-and-interfaces.md)** · [1-3](1-3-tens-digit.md)

[◀ 1-1. 자바 기초 문법 · I/O 스트림](1-1-java-fundamentals.md) · 다음: [1-3. 실습: tensDigit & 예외 처리 ▶](1-3-tens-digit.md)

---

## 1. 객체지향 프로그래밍(OOP)의 4대 특성

프로그램을 단순한 명령어의 나열이 아니라, **데이터(속성)와 기능(메소드)을 함께 가진 객체(Object)들의 상호작용**으로 구성하는 패러다임이다.

| 특성 | 개념 | 핵심 도구 | 목적 |
|---|---|---|---|
| **1. 캡슐화 (Encapsulation)** | 데이터(필드)와 이를 다루는 메소드를 하나로 묶고 외부 접근을 제한 | 접근 제어자(`private`, `public`), Getter/Setter | 정보 은닉(Information Hiding)을 통한 객체 상태 보호 |
| **2. 상속 (Inheritance)** | 기존 부모 클래스의 속성과 기능을 물려받아 새 자식 클래스를 정의 | `extends` 키워드 | 코드 재사용성 극대화 및 논리적 계층 구조화 |
| **3. 다형성 (Polymorphism)** | 하나의 타입·메소드가 상황에 따라 여러 형태로 동작하는 성질 | 오버라이딩, 오버로딩, 인터페이스 | 부모 타입 변수로 다양한 자식 객체를 일관되게 참조 |
| **4. 추상화 (Abstraction)** | 복잡한 내부 구현을 숨기고 필수 공통 특성(속성·기능)만 추출 | `abstract` 클래스, `interface` | 복잡도 감소, 시스템 설계(명세)와 구현의 분리 |

---

## 2. 클래스(Class)와 객체(Object) · 생성자 · 메소드

- **클래스 (설계도)**: 객체가 가져야 할 속성(Attribute / Member / Field)과 동작(Method)을 정의한 틀이며, 메모리에 직접 실체로 존재하지 않는다.
- **객체 / 인스턴스 (실체)**: 클래스를 바탕으로 **`new` 연산자**를 통해 **Heap 메모리**에 실제로 생성된 실체(인스턴스화, Instantiation).
- **생성자 (Constructor)**:
  - 인스턴스 생성 시 필드를 적절히 초기화하는 특수 메소드이다.
  - **규칙**: 클래스명과 이름이 같고, **반환 타입을 적지 않는다**(`void`도 금지).
  - **기본 생성자 (Default Constructor)**: 클래스에 생성자를 하나도 정의하지 않았을 때만 자바가 매개변수 없는 기본 생성자 `Book() {}`를 자동 제공한다. 생성자를 1개라도 직접 정의하면 자동 제공되지 않는다!
  - **생성자 오버로딩 (Multiple Constructors)**: 매개변수의 **개수 또는 타입**이 다르면 여러 생성자를 정의할 수 있다 (`Book(title, author, pages)` vs `Book(title, author, pages, isbn)`).
- **인스턴스 초기화 기본값**: 객체의 멤버 변수(필드)는 초기화하지 않아도 자동으로 기본값이 채워진다(`byte/short/int/long → 0`, `float → 0.0F`, `double → 0.0`, `char → '\0'`, `boolean → false`, 참조형 → `null`). *(⚠ 반면 메소드 내부의 지역 변수는 자동 초기화되지 않는다.)*
- **객체 배열 (`Book[]`)**: `Book[] a = new Book[3];`은 `Book` 참조 변수 3칸짜리 배열만 만들며(초기값 `null`), 각 칸마다 `a[i] = new Book(...);`로 실제 인스턴스를 생성해 연결해야 한다.

---

## 3. ★ 동일성(`==`) vs 동등성(`.equals()`)과 참조 공유 함정

![객체 참조 공유(얕은 복사) vs 복사 생성자(독립 인스턴스) — Stack · Heap 메모리 비교](images/oop-reference-vs-copy.svg)

- **`==` (동일성, Identity)**: 두 참조 변수가 **Heap의 같은 메모리 주소(동일 인스턴스)**를 가리키는지 비교한다.
  - `b1 = new Book("Thinking in Java", ...); b2 = new Book("Thinking in Java", ...);` → 내용이 같아도 서로 다른 객체이므로 `b1 == b2`는 **`false`**이다.
  - `b2 = b1;` → 두 변수가 같은 주소를 공유하므로 `b1 == b2`는 **`true`**이다.
- **`.equals()` (동등성, Equivalence)**: 객체 내부의 **필드 값이 논리적으로 같은지** 비교하도록 메소드를 정의한다.
- ★ **`Complex` 복소수 클래스의 참조 복사 함정과 복사 생성자**:
  - `Complex e = a;` 후 `e.addReal(5.6);`을 호출하면 `a`와 `e`가 같은 인스턴스를 가리키므로 **원본 `a`의 실수부까지 함께 오염**된다!
  - ✅ 해결책 — **복사 생성자(Copy Constructor)** 정의:

```java
class Complex {
    private double real;
    private double im;

    Complex(double r, double i) {
        this.real = r;
        this.im = i;
    }

    // 복사 생성자: 기존 객체의 값을 복사한 독립된 새 인스턴스 생성
    Complex(Complex other) {
        this(other.real, other.im);
    }

    public Complex addReal(double x) {
        real += x;
        return this; // this 반환을 이용한 메소드 체이닝: a.addReal(3.0).addReal(3.23)
    }
}
```

---

## 4. `static` (클래스 멤버)와 `this` 키워드

### ① `static` 변수와 `static` 메소드

- **클래스 변수 (`static String owner;`)**: 개별 인스턴스가 아닌 **클래스 자체에 단 1개만 존재**하며 모든 인스턴스가 값을 공유한다. `b1.setOwner("Carlos Kavka")`로 바꾸면 `b2.getOwner()`도 바뀐다.
- **클래스 메소드 (`public static String description()`)**: 인스턴스 생성 없이 `Book.description()`처럼 클래스명으로 직접 호출할 수 있다. `main()`도 JVM이 객체 생성 없이 호출해야 하므로 `static`이다.

### ② `this` 키워드의 2가지 핵심 용도

1. **수신 객체(자기 자신) 참조 반환**: `return this;`를 통해 `a.addReal(3.0).addReal(3.23);` 또는 `b1.setOwner("...").getInitials();`처럼 **메소드 체이닝(Method Chaining)**을 구현한다. *(매개변수와 필드명이 같을 때 `this.real = real;`로 구분하는 용도도 필수이다.)*
2. **같은 클래스 내 다른 생성자 호출 (`this(...)`)**:
   ```java
   Book(String tit, String aut, int num, String isbn) {
       this(tit, aut, num); // 코드 중복 제거! 반드시 생성자 첫 줄에 위치
       this.ISBN = isbn;
   }
   ```

---

## 5. 상속(Inheritance) · 오버라이딩 · 런타임 타입 검사

- **상속 계층 (`Object` 루트)**: 자바의 모든 클래스는 최상위 `java.lang.Object`를 상속한다 (`Object ← Book ← ScientificBook`, `Object ← Book ← Novel ← ScienceFiction / Crime`).
- **생성자 연쇄 (`super(...)`)**: 자식 생성자에서 `super(tit, aut, num, isbn);`으로 부모의 필드를 먼저 초기화한 뒤 자신의 추가 필드(`area = a;`)를 초기화한다.
- **메소드 탐색 및 오버라이딩 (Overriding)**:
  - 객체에 메소드를 호출하면 먼저 자신의 클래스에서 찾고, 없으면 상속 계층 위쪽(부모)으로 올라가며 탐색한다 (`sb.getInitials()`는 `Book`에서 상속받아 실행).
  - ★ **오버라이딩 시 `super` 재사용의 중요성** (교안 54쪽 질문 *"Which one is better?"*):
    - ❌ `title.equals(b.title) && author.equals(b.author) && ... && area.equals(b.area)` — 부모 필드가 `private`이면 접근 불가하고, 부모에 필드가 추가될 때마다 자식 코드도 모두 고쳐야 한다.
    - ✅ **`return super.equals(b) && area.equals(b.area) && proceeding == b.proceeding;`** — 부모의 캡슐화와 단일 책임을 존중하며 유지보수성이 압도적으로 높다!
- **`instanceof` vs `getClass()`**:
  - `sb1 instanceof Book` → **`true`** (상속 관계 포함: `ScientificBook`은 `Book`의 일종(IS-A)이다).
  - `b1 instanceof ScientificBook` → **`false`** (부모 객체는 자식 타입이 아니다).
  - `sb1.getClass().getName()` → `"ScientificBook"` (정확한 **런타임 실제 클래스명**을 반환한다).

---

## 6. 패키지(Package)와 접근 제어자(Access Control)

- **패키지**: 관련 클래스·인터페이스를 폴더(디렉토리) 계층으로 묶어 이름 충돌을 막고 접근 권한을 관리하는 메커니즘이다 (`package it.infn.ts;` → `it/infn/ts/Book.java` 위치, `import it.infn.ts.Book;`). `package` 선언이 없으면 **디폴트 패키지(Default Package)**에 속한다.
- **4단계 접근 제어자**:

| 접근 제어자 | 같은 클래스 | 같은 패키지 | 다른 패키지 자식 | 전체(외부) | 주 용도 |
|---|:---:|:---:|:---:|:---:|---|
| **`private`** | ✅ | ❌ | ❌ | ❌ | **캡슐화 기본값** — 필드 및 내부 보조 메소드 (`initialized()`) 은닉 |
| *(default)* | ✅ | ✅ | ❌ | ❌ | 패키지 내부 전용 협력 클래스·멤버 |
| **`protected`** | ✅ | ✅ | ✅ | ❌ | 자식 클래스에게만 확장 허용 |
| **`public`** | ✅ | ✅ | ✅ | ✅ | 외부 공개 API 인터페이스 |

> 💡 **교안 68쪽 질문**: `private boolean initialized()`는 어디에서 호출할 수 있는가? → 오직 **선언된 자기 자신 클래스(`ScientificBook`) 내부의 메소드**에서만 호출할 수 있다.

---

## 7. `final` · 추상 클래스(`abstract`) · 인터페이스(`interface`) · 다형성

### ① `final` vs `abstract`

- **`final` 클래스**: 상속(서브클래싱) 금지 (예: `String`, `Math`).
- **`final` 메소드**: 자식 클래스에서 오버라이딩(재정의) 금지.
- **`abstract` 클래스**: `new Animal()`처럼 **직접 인스턴스화 불가**. 공통 필드·생성자·일반 메소드(`sleep()`)를 공유하면서, 핵심 동작(`abstract void sound();`)만 자식(`Dog`, `Cat`)에게 **강제 구현**시킨다.

### ② ★ 추상 클래스(Abstract Class) vs 인터페이스(Interface)

| 구분 | 추상 클래스 (`abstract class`) | 인터페이스 (`interface`) |
|---|---|---|
| **설계 목적** | 상속을 통한 공통 코드 재사용 및 계층 확장 (*IS-A*) | 서로 다른 클래스 간 **동일한 동작 규격(계약)** 보장 (*CAN-DO*) |
| **키워드 / 다중성** | `extends` (**단일 상속만 가능**) | `implements` (**다중 구현 가능** — 예: `IOBoardInterface, NiceBehavior`) |
| **필드 (상태)** | 일반 인스턴스 변수 · 상수 모두 가능 | **상수(`public static final`)만 가능** (생략 시 자동 부여) |
| **메소드** | 추상 · 일반 · 정적 메소드 모두 가능 | 주로 추상 메소드 (`public abstract` 생략 가능; Java 8+ `default`/`static` 지원) |
| **생성자** | 가질 수 있음 | **가질 수 없음** |
| **교안 예제** | `Animal` ← `Dog`, `Cat` | `RemoteControl` ← `Television`, `Audio` / `IOBoardInterface` ← `IOSerialBoard2` |

### ③ 다형성(Polymorphism)의 위력

```java
// 부모 타입/인터페이스 배열 하나로 서로 다른 구현 객체를 일관되게 제어
IOBoard[] board = new IOBoard[3];
board[0] = new IOSerialBoard("my first port", 0x2f8);
board[1] = new IOEthernetBoard("my second port", 0x3ef8dda8);
board[2] = new IOEthernetBoard("my third port", 0x3ef8dda9);

for (int i = 0; i < board.length; i++) {
    board[i].initialize(); // 실행 시점(동적 바인딩)에 각 객체의 오버라이딩된 메소드 호출!
}
```

> 💡 **교안 80쪽 질문**: `class IOSerialBoard2 implements IOBoardInterface, NiceBehavior`는 어떤 메소드를 구현해야 하는가? → 두 인터페이스에 선언된 **모든 추상 메소드 7개**(`initialize`, `read`, `write`, `close`, `getName`, `getGreeting`, `sayGoodBye`)를 전부 `public`으로 구현해야 컴파일된다.

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자료구조 (ADT · 캡슐화 설계)**: [1-1. 추상화 · 캡슐화 · ADT](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) · [1-4. 자료구조를 위한 자바 복습](../../data-structures/week01-intro/1-4-java-review.md) — 자바의 `interface`가 자료구조의 **ADT 명세**에, `implements`하는 클래스가 **구체적 자료구조**에 대응되며, `Complex`의 복사 생성자 원리는 [과제 1 행렬 깊은/얕은 복사 피드백](../../data-structures/assignments/hw1-basics/README.md)과 직결된다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 클래스에 매개변수가 있는 생성자 <code>Book(String title)</code>을 하나 정의한 뒤, <code>new Book()</code>을 호출하면 컴파일되는가?</summary>

- **정답**: **컴파일 오류**가 발생한다.
- **해설**: 컴파일러는 클래스에 생성자가 **단 하나도 없을 때만** 기본 생성자 `Book()`을 자동 삽입한다. 생성자를 하나라도 직접 작성했다면 기본 생성자도 필요 시 명시적으로 정의해야 한다.

</details>

<details>
<summary><strong>Q2.</strong> <code>Complex a = new Complex(1.0, 2.0); Complex b = a; b.addReal(5.0);</code> 실행 후 <code>a.getReal()</code>의 값은 얼마이며, 이를 방지하려면 어떻게 작성해야 하는가?</summary>

- **정답**: `6.0`이 된다. 방지하려면 **복사 생성자**를 이용해 `Complex b = new Complex(a);`로 독립된 새 객체를 생성해야 한다.
- **해설**: `b = a`는 객체의 내용 복사가 아니라 **참조 주소 복사**이므로 `a`와 `b`가 Heap의 동일 객체를 공유한다.

</details>

---

[🏠 1주차 학습 가이드](README.md) · [1-1](1-1-java-fundamentals.md) · **[📖 1-2](1-2-oop-classes-and-interfaces.md)** · [1-3](1-3-tens-digit.md)

[◀ 1-1. 자바 기초 문법 · I/O 스트림](1-1-java-fundamentals.md) · 다음: [1-3. 실습: tensDigit & 예외 처리 ▶](1-3-tens-digit.md)
