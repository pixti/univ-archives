# 11-1. `static` · 컬렉션 프레임워크 · 제네릭 · 접근 제어자

[🏠 11주차 학습 가이드](README.md) · **[📖 11-1](11-1-static-and-collections.md)** · [12주차 ▶](../week12-polymorphism-collections/README.md)

[◀ 11주차 학습 가이드](README.md) · 다음: [12주차: 다형성과 카페 주문 시스템 ▶](../week12-polymorphism-collections/README.md)

---

## 1. 생성자 · `super(...)` · 오버라이딩 시그니처 일치 복습

본 단원에 들어가기에 앞서 9~10강에서 가장 자주 실수하는 **"이름과 파라미터 일치 규칙"**을 다시 짚는다.

1. **생성자 이름 및 파라미터 일치**:
   - 생성자 이름은 소속 클래스 이름과 반드시 일치해야 한다.
   - `Book b1 = new Book();`와 `Book b2 = new Book("Java", "Tommy Kim", 343);`을 모두 쓰려면 `Book()`과 `Book(String tit, String aut, int num)`이 각각 정의되어 있어야 하며, 호출 시 인자의 **개수 · 타입 · 순서**를 정확히 맞춰야 한다.
2. **부모 생성자 호출 `super(...)` 일치**:
   - `ScienceBook` 생성자에서 `super(title, author, numberOfPages);`를 호출할 때도 부모 `Book` 생성자의 파라미터 타입·순서(`String, String, int`)와 100% 일치해야 한다.
3. **메서드 오버라이딩 일치**:
   - `ScienceBook`에서 `Book.getInitials()`를 재정의할 때 **메서드명 · 매개변수 · 리턴 타입**이 모두 일치해야 하며, `@Override` 어노테이션을 붙여 컴파일 타임에 오타를 즉시 검증한다.

---

## 2. `static` (클래스 변수)과 JVM 메모리 영역

### ① 문제 상황: 모든 `Book` 객체가 같은 `owner`를 가져야 한다면?

`Book` 클래스 자체는 설계도(허상)이고 `new Book()`으로 만든 `b1`, `b2`, `b3`가 각각 Heap 메모리를 차지한다. 그런데 도서관의 모든 책이 동일한 주인(`owner = "구미도서관"`)을 갖도록 만들고 싶을 때, `owner`를 일반 인스턴스 변수로 두면 심각한 비효율이 발생한다.

```java
// ❌ static 없이 인스턴스 변수로 선언한 경우
public class Book {
    private String title;
    private String author;
    private int numberOfPages;
    String owner; // 책이 10,000권이면 owner 공간도 10,000개 중복 생성!

    public Book(String tit, String aut, int num, String owner) {
        this.title = tit;
        this.author = aut;
        this.numberOfPages = num;
        this.owner = owner;
    }
}
```

- **메모리 낭비**: 책 1만 권이 모두 같은 `"구미도서관"` 소속인데 객체마다 독립된 `owner` 공간을 1만 번 중복 생성한다.
- **유지보수 재앙**: 도서관 이름이 `"국립중앙도서관"`으로 바뀌면 이미 생성된 모든 객체(`b1`, `b2`, ..., `b10000`)의 `owner`를 일일이 찾아 수정해야 한다.

### ② 해결책: `static` 키워드와 JVM 메모리 구조

![static(클래스 변수) vs 인스턴스 변수: JVM 메모리 영역 비교](images/static-vs-instance-memory.svg)

```java
// ✅ static(클래스 변수)으로 모든 인스턴스가 단 하나의 공간을 공유
public class Book {
    private String title;
    private String author;
    private int numberOfPages;

    // 모든 Book 객체가 Method Area에서 공유하는 단일 변수
    public static String owner = "구미도서관";

    public Book(String tit, String aut, int num) {
        this.title = tit;
        this.author = aut;
        this.numberOfPages = num;
    }
}
```

| 메모리 영역 | 저장 대상 | 할당 시점 및 개수 |
|---|---|---|
| **메서드 영역 (Method / Static Area)** | 클래스 설계도(`Book.class`, `Main.class`), **`static` 변수·메서드** | 프로그램 시작 시(클래스 로딩 시) **단 1회 할당**. 객체가 0개여도 존재하고, 1,000개여도 오직 **1개만 공유** |
| **힙 영역 (Heap Area)** | `new`로 생성된 실제 객체(인스턴스)와 **인스턴스 변수**(`title`, `author`, `numberOfPages`) | `new Book()` 호출마다 **독립된 공간 생성** (1,000번 호출 → 1,000개) |
| **스택 영역 (Stack Area)** | 메서드의 지역 변수 및 참조 변수(`b1`, `b2`, `b3`) | 메서드 호출 시 생성, 종료 시 소멸 |

### ★ `static` 변수에 접근하는 올바른 표준 관습

`static` 변수는 특정 객체의 소유가 아니라 **클래스(설계도) 자체의 소유**이다. 따라서 `b1.owner`나 `this.owner` 대신 **클래스 이름으로 직접 접근**하는 것이 자바의 표준 규칙이다.

```java
// ✅ 올바른 사용법: 클래스명으로 직접 접근 (한 번 수정하면 b1, b2, ..., b1000 모두 즉시 반영)
Book.owner = "국립중앙도서관";
System.out.println(Book.owner);
```

> 💡 **캡슐화 확장**: 실습 코드([Book.java](code/Book.java))에서는 `owner`도 `private static String owner`로 은닉하고 `public static String getOwner()` / `public static void setOwner(String newOwner)` 정적 메서드로 접근하도록 한 단계 더 안전하게 설계하였다.

---

## 3. `Coffee` 클래스 설계와 생성자 `this` 작성 4가지 패턴 비교

11강 후반부터 12강까지 이어지는 **카페 주문 시스템**의 기반 클래스 `Coffee`를 설계하면서, 생성자 작성 시 자주 나오는 4가지 코드 패턴을 비교한다.

```java
// ❌ 패턴 1: 논리 오류 (자기 대입) + 접근 제어자 누락
Coffee(String name, int price, int count) {
    this.name = name;
    price = price;   // 매개변수 price에 자기 자신을 대입 -> 실제 필드 this.price는 0 유지!
    count = count;   // 매개변수 count에 자기 자신을 대입 -> 실제 필드 this.count는 0 유지!
}

// ✅ 패턴 2: 자바 실무 표준 (Best Practice) — 가장 권장!
public Coffee(String name, int price, int count) {
    this.name = name;
    this.price = price;
    this.count = count;
}

// ✅ 패턴 3: 매개변수 이름이 달라 this 생략해도 동작 (가독성 다소 하락)
public Coffee(String nam, int pri, int cou) {
    this.name = nam;
    price = pri;
    count = cou;
}

// ✅ 패턴 4: 매개변수 이름이 달라도 모든 필드에 명시적으로 this 부착 (정상 동작)
public Coffee(String nam, int pri, int cou) {
    this.name = nam;
    this.price = pri;
    this.count = cou;
}
```

- ⚠ **주의**: 패턴 1에서 `price = price;`는 컴파일 에러가 나지 않고 **조용히 잘못된 값(`0`)을 남기는 치명적 논리 버그**이다(IDE가 노란 경고 밑줄로 알려 준다). 실무에서는 99% **패턴 2**처럼 직관적인 매개변수명을 쓰고 `this.필드명 = 매개변수명;`으로 명확히 구분한다.

---

## 4. 자바 컬렉션 프레임워크(Collection Framework)와 제네릭

### ① 배열의 한계와 컬렉션 3대 계열

지금까지 `Book[] arr = new Book[10];`처럼 배열을 사용했으나, **배열은 처음에 크기를 정하면 실행 중에 늘리거나 줄일 수 없는 치명적 한계**가 있다. 여러 객체를 동적으로 넣고·빼고·정렬하기 위해 자바가 제공하는 표준 자료구조 클래스·인터페이스 묶음이 바로 **컬렉션 프레임워크(Collection Framework)**이다.

| 계열 | 핵심 특징 | 실생활 비유 | 대표 구현 클래스 | 예시 코드 |
|---|---|---|---|---|
| **List** | **순서(인덱스) 유지**, **중복 허용** | 은행 대기표, 장바구니 목록 | `ArrayList`, `LinkedList` | `list.add("아메리카노"); list.add("아메리카노");` (2개 모두 저장) |
| **Set** | **순서 없음**, **중복 불가** | 로또 번호, 동아리 회원 명부 | `HashSet`, `TreeSet` | `set.add("아메리카노"); set.add("아메리카노");` (1개만 유지) |
| **Map** | **Key-Value 쌍** 저장 (`Key` 중복 불가, `Value` 중복 가능) | 영어 사전(단어=Key, 뜻=Value), 주민번호-이름 | `HashMap`, `TreeMap` | `menu.put("아메리카노", 4000);` |

### ② ★ `List<Coffee> orderList = new ArrayList<>();` 심층 해부

![List 인터페이스 ↔ ArrayList 구현 계층 · 제네릭 타입 필터 · 접근 제어자 4단계](images/list-interface-generics.svg)

#### (1) 왜 `ArrayList` 대신 상위 인터페이스 `List`로 선언하는가? (인터페이스 다형성)

자바에서 `List`는 **상위 인터페이스("아버지": `add`, `get`, `remove` 규약만 정의)**이고, `ArrayList`와 `LinkedList`는 그 규약을 실제로 구현한 **하위 클래스("아들")**이다.

```java
// ❌ 구현 클래스에 직접 묶어 둔 코드 (유연성 부족)
ArrayList<Coffee> orderList = new ArrayList<>();
// ... orderList를 사용하는 코드와 메서드 파라미터 100줄 ...
// 나중에 중간 삽입/삭제가 많아 LinkedList로 바꾸고 싶다면?
// ArrayList<Coffee> orderList = new LinkedList<>(); // ❌ 컴파일 에러! 변수 타입·파라미터 전면 수정 필요!

// ✅ 상위 인터페이스 List로 선언한 코드 (유연성 · 대체 가능성 극대화)
List<Coffee> orderList = new ArrayList<>();
// ... orderList를 사용하는 코드 100줄 ...
// 나중에 LinkedList로 교체할 때 선언부 우변 단 1줄만 변경!
List<Coffee> orderList2 = new LinkedList<>(); // ✅ 하위 100줄 수정 0건!
```

> ★ **3과목 통합 핵심 원리 (프로그래밍응용 ↔ 자바프로그래밍 ↔ 자료구조)**:
> - **자료구조 관점**: `List`는 *"무엇을 할 수 있는가(What)"*를 정의한 **ADT([ListInterface](../../data-structures/week02-array-list/2-1-array-list.md))**이고, `ArrayList`(연속 배열 기반, 조회 $O(1)$)와 `LinkedList`(노드 링크 기반, 삽입·삭제 유리)는 *"어떻게 구현하는가(How)"*를 담당하는 **구체적 자료구조 구현체**이다.
> - **자바프로그래밍 관점**: 변수 타입을 상위 인터페이스 `List`로 두면, 실제 구현체가 무엇이든 **동적 바인딩**을 통해 동일한 메서드(`add`, `get`, `size`, `clear`)가 자동 호출되므로 설계와 구현이 완벽히 분리된다.

#### (2) 제네릭(`<Coffee>`)과 다이아몬드 연산자(`<>`)

- ❌ **Java 1.4 이전 (제네릭 없는 Raw Type)**:
  ```java
  ArrayList orderList = new ArrayList(); // 내부적으로 Object 타입만 취급
  orderList.add(new Coffee(...));
  orderList.add(new Book(...));          // ❌ 커피 리스트에 책이 들어가도 컴파일 에러 없음!
  Coffee c = (Coffee) orderList.get(1);  // 💥 실행 중 ClassCastException으로 프로그램 강제 종료!
  ```
- ✅ **제네릭 도입 + Java 7+ 다이아몬드 연산자(`<>`)**:
  ```java
  List<Coffee> orderList = new ArrayList<>(); // 좌변의 <Coffee>를 보고 우변 <> 타입 자동 추론
  orderList.add(new Latte(5));                // ✅ Coffee의 자식 객체 허용
  orderList.add(new Americano(5));            // ✅ Coffee의 자식 객체 허용
  // orderList.add(new Book(...));            // ✅ 컴파일 타임에 즉시 차단!
  Coffee first = orderList.get(0);            // ✅ (Coffee) 강제 형변환 불필요!
  ```

---

## 5. 접근 제어자 4단계와 공통 메서드 상향 리팩터링(Pull Up Method)

### ① 자바의 접근 제어자 4대장

다른 패키지(폴더)나 외부 클래스에서 생성자·메서드를 호출하려면 반드시 **`public`**을 명시해야 한다.

| 접근 제어자 | 같은 클래스 | 같은 패키지 | 다른 패키지의 자식 클래스 | 다른 패키지(전체) | 주요 용도 및 비유 |
|---|:---:|:---:|:---:|:---:|---|
| **`public`** | ✅ | ✅ | ✅ | ✅ | **광장** — 외부에서 호출해야 하는 생성자, Getter/Setter, 공개 API |
| **`protected`** | ✅ | ✅ | ✅ | ❌ | **자식 전용선** — 상속 관계의 자식에게만 열어 둘 멤버 |
| **`default` (생략)** | ✅ | ✅ | ❌ | ❌ | **우리 동네 주민센터** — 아무 키워드도 안 적을 때 기본 적용 |
| **`private`** | ✅ | ❌ | ❌ | ❌ | **개인 금고** — 모든 필드(멤버 변수)의 캡슐화 기본 원칙 ★ |

### ② ★ 공통 메서드의 부모 클래스 이동 (Pull Up Method)

11강 실습에서 `Americano`, `Decaf`, `Latte`가 각각 `Coffee`를 상속받도록 구현한 뒤, 총 가격 계산 메서드 `getTotalPrice()`를 처음에는 `Americano` 안에 작성하였다.

```java
// ❌ Before: Americano 안에만 정의하면 Decaf, Latte마다 똑같은 메서드를 중복 작성해야 함
public class Americano extends Coffee {
    public Americano() { super("아메리카노", 3000, 0); }
    public Americano(int count) { super("아메리카노", 3000, count); }

    public int getTotalPrice() {
        return count * price;
    }
}
```

```java
// ✅ After (Pull Up Method): 공통 기능인 getTotalPrice()를 부모 클래스 Coffee로 이동!
public class Coffee {
    private String name;
    private int price;
    private int count;
    // ... 생성자 및 Getter/Setter ...

    public int getTotalPrice() {
        return price * count;
    }
}
```

- 공통 기능을 부모 클래스 `Coffee`로 끌어올리면 `Americano`, `Decaf`, `Latte`뿐 아니라 앞으로 추가될 `Espresso`, `ColdBrew` 등 **모든 자식 클래스가 코드 중복 없이 즉시 `getTotalPrice()`를 상속받아 사용**할 수 있으며, 12강의 `List<Coffee>` 순회 시 부모 타입 `Coffee` 참조만으로도 `item.getTotalPrice()`를 바로 호출할 수 있게 된다!

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

| 연계 과목 | 연결 문서 | 심화 학습 포인트 |
|---|---|---|
| **자바프로그래밍** | [7-2. `this` · 정적 필드 · 정적 메서드](../../java-programming/week07-classes/1-lecture/7-2-this-static-fields-static-methods.md) | `static` 메서드 안에서 인스턴스 변수/`this`를 직접 참조할 수 없는 이유 |
| **자바프로그래밍** | [7-3. 접근 제어자 · 스코프 · 오버로딩](../../java-programming/week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md) | 4가지 접근 제어자의 패키지 간 접근 규칙 완전 정리 |
| **자바프로그래밍** | [10-2. 추상 클래스와 인터페이스](../../java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md) | `interface List`의 규약 설계와 `implements` 다중 구현 |
| **자바프로그래밍** | [12-1. 제네릭 클래스 · 메서드 · 와일드카드](../../java-programming/week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md) | 제네릭 타입 매개변수 `<T>`/`<E>`, 타입 소거(Type Erasure)와 타입 안전성 |
| **자바프로그래밍** | [12-3. List · ArrayList · Vector · Stack](../../java-programming/week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md) | `ArrayList`의 내부 용량 자동 확장과 주요 메서드(`add`, `get`, `remove`, `clear`) |
| **자료구조** | [1-1. 자료구조 소개 · 자바 컬렉션 계층 · ADT](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) | 자바 컬렉션 프레임워크 전체 계층도와 ADT 4단계 |
| **자료구조** | [1-4. 자료구조를 위한 자바 복습](../../data-structures/week01-intro/1-4-java-review.md) | 인터페이스(`ListInterface`) 기반 설계 및 제네릭 `<E>` 필수 원칙(`Object` 사용 금지) |
| **자료구조** | [2-1. 리스트 ADT와 배열 리스트](../../data-structures/week02-array-list/2-1-array-list.md) | `ArrayList`(연속 배열, 임의 접근 $O(1)$, 중간 삽입 시프트 $O(N)$) vs `LinkedList` 트레이드오프 |
| **자료구조** | [과제 1: 좋은 코드 원칙](../../data-structures/assignments/hw1-basics/README.md) | `Object` 대신 `<E>` 제네릭 사용 원칙(공통 피드백 0-6)과 `private` 캡슐화(0-9) |

---

## 핵심 요약

- **`static` 변수**는 JVM의 **Method Area**에 단 1개만 생성되어 모든 인스턴스가 공유하며, `Book.owner`처럼 **클래스 이름으로 접근**하는 것이 표준이다.
- 생성자에서 필드명과 매개변수명이 같을 때 `this.`를 누락(`price = price;`)하면 **자기 대입 버그**가 발생하므로 반드시 `this.price = price;`로 작성한다.
- **`List<Coffee> orderList = new ArrayList<>();`**는 **인터페이스 다형성**(구현체 교체 유연성, 자료구조 ADT 원리) + **제네릭**(컴파일 타임 타입 안전성) + **다이아몬드 연산자**가 결합된 자바 실무 표준 패턴이다.
- 접근 제어자는 `public` > `protected` > `default` > `private` 순으로 엄격하며, 여러 자식 클래스가 공통으로 쓰는 메서드(`getTotalPrice()`)는 부모 클래스로 올려(**Pull Up Method**) 중복을 제거한다.
- 전체 실습 코드는 [Book.java](code/Book.java)와 [LibraryCollectionDemo.java](code/LibraryCollectionDemo.java)에서 확인할 수 있다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>Book</code> 클래스에 <code>public static String owner = "구미도서관";</code>이 선언되어 있고, <code>Book b1 = new Book(...); Book b2 = new Book(...);</code>을 생성한 뒤 <code>Book.owner = "서울도서관";</code>을 실행했다. 이때 <code>b1.owner</code>와 <code>b2.owner</code>의 값은 각각 무엇인가?</summary>

- **정답**: 둘 다 `"서울도서관"`이다.
- **해설**: `static` 변수 `owner`는 Heap의 `b1`, `b2` 내부가 아니라 **Method Area에 단 1개만 존재**하며 모든 인스턴스가 공유한다. 따라서 `Book.owner`를 한 번 변경하면 모든 인스턴스에서 즉시 변경된 값을 바라본다.

</details>

<details>
<summary><strong>Q2.</strong> <code>ArrayList&lt;Coffee&gt; list = new ArrayList&lt;&gt;();</code>보다 <code>List&lt;Coffee&gt; list = new ArrayList&lt;&gt;();</code>를 권장하는 핵심 이유를 객체지향 다형성과 자료구조 ADT 관점에서 설명하라.</summary>

- **정답**: 변수 타입을 구체 구현체(`ArrayList`)가 아닌 상위 인터페이스(`List`, ADT 명세)에 의존하게 함으로써, 추후 내부 자료구조를 `LinkedList` 등으로 교체할 때 **선언부 1줄만 바꾸고 나머지 모든 코드를 그대로 유지**할 수 있기 때문이다.
- **해설**: 자료구조의 ADT(`ListInterface`)와 구현체(`ArrayList`/`LinkedList`) 분리 원리와 자바의 인터페이스 다형성이 그대로 적용된 설계이다.

</details>

<details>
<summary><strong>Q3.</strong> 제네릭을 사용하지 않은 Raw Type <code>List orderList = new ArrayList();</code>의 두 가지 치명적 단점은 무엇인가?</summary>

- **정답**: (1) 원소 타입을 `Object`로 취급하므로 `Coffee` 외에 `Book` 같은 엉뚱한 객체가 들어가도 **컴파일 타임에 걸러내지 못한다**, (2) 원소를 꺼낼 때마다 `(Coffee)` **수동 형변환**이 필요하며 잘못된 타입이 섞여 있으면 런타임에 **`ClassCastException`**이 발생한다.
- **해설**: `List<Coffee>`로 제네릭을 지정하면 컴파일러가 타입 안전성을 보장하고 강제 형변환을 완전히 없애 준다.

</details>

<details>
<summary><strong>Q4.</strong> <code>Americano</code>, <code>Decaf</code>, <code>Latte</code>가 모두 동일한 <code>getTotalPrice()</code> 로직(<code>return price * count;</code>)을 필요로 할 때, 각 자식 클래스에 복사해 넣지 않고 <code>Coffee</code> 부모 클래스로 옮기면 어떤 장점이 있는가?</summary>

- **정답**: (1) 코드 중복이 사라져 가격 계산 공식 변경 시 **부모 클래스 한 곳만 수정**하면 되고, (2) 부모 타입 참조(`Coffee item`)만으로도 자식 객체들의 `item.getTotalPrice()`를 다형적으로 일괄 호출할 수 있다.
- **해설**: 이를 객체지향 리팩터링 기법으로 **Pull Up Method(메서드 상향)**라 부른다.

</details>

---

[🏠 11주차 학습 가이드](README.md) · **[📖 11-1](11-1-static-and-collections.md)** · [12주차 ▶](../week12-polymorphism-collections/README.md)

[◀ 11주차 학습 가이드](README.md) · 다음: [12주차: 다형성과 카페 주문 시스템 ▶](../week12-polymorphism-collections/README.md)
