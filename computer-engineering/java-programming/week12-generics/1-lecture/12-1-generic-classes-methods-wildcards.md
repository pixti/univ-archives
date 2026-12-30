# 12-1. 지네릭과 컬렉션 1: 지네릭 클래스 · 지네릭 메소드 · 와일드카드

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12주차 학습 가이드: 지네릭과 컬렉션](../README.md) · 다음: [12-2. 지네릭과 컬렉션 2: 컬렉션 · Iterator · Set 인터페이스와 관련 클래스 ▶](12-2-collections-iterator-set.md)

> 관련 코드: [`code/GenericStackTest.java`](code/GenericStackTest.java), [`code/GenericMethodTest.java`](code/GenericMethodTest.java), [`code/WildcardTest.java`](code/WildcardTest.java), [`2-quiz/GenericCollectionQuiz.java`](../2-quiz/GenericCollectionQuiz.java)

**목차**

1. 지네릭 클래스
2. [실습] 지네릭 스택 클래스
3. 지네릭 메소드
4. 타입 변수와 와일드카드 `?`
5. `? extends` — 상위 타입 제한
6. `? super` — 하위 타입 제한

---

## 1. 지네릭 클래스

구현이 아주 비슷한 클래스들이 존재하는 경우가 있다. 다음 두 스택은 저장하는 자료형(`int`, `double`)만 다르고 나머지는 똑같다.

```java
public class IntStack {                    public class DoubleStack {
    final int size = 100;                      final int size = 100;
    int[] items;                               double[] items;
    int top;                                   int top;
    public IntStack() {…}                      public DoubleStack() {…}
    public void Push(int item) {}              public void Push(double item) {}
    public int Pop() {…}                       public double Pop() {…}
}                                          }
```

**지네릭 클래스**(generic class)는 사용할 자료형을 **매개변수로 전달받아** 하나의 클래스로 다양한 자료형을 지원한다.

```java
public class Stack<T> {          // T : 타입 매개변수 (type parameter)
    final int size = 100;
    T[] items;
    int top;
    public Stack() {…}
    public void Push(T item) {}
    public T Pop() {…}
}

Stack<Integer> stack = new Stack<Integer>();
stack.Push(3);   int x = stack.Pop();

Stack<Double> stack2 = new Stack<Double>();
stack2.Push(3.0);   double y = stack2.Pop();
```

- 객체를 생성할 때 `<>` 안에 타입을 지정하여 사용한다. `Stack<Integer>`의 `T`는 `Integer`, `Stack<Double>`의 `T`는 `Double`이 된다.
- ★ 타입 매개변수에는 **기본 자료형을 사용할 수 없다.** 대신 **wrapper 클래스**를 쓴다(`int` → `Integer`, `double` → `Double`, `char` → `Character`, `boolean` → `Boolean`). `Stack<int>`는 컴파일 오류이다.
- `stack.Push(3)`처럼 `int`를 넘겨도 되는 것은 자동으로 `Integer`로 바뀌기 때문이다(**오토박싱**, [10-3 Wrapper](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#boxing과-unboxing)). 꺼낼 때도 `int x = stack.Pop();`처럼 자동으로 언박싱된다.
- 타입 매개변수 이름은 관례적으로 대문자 한 글자를 쓴다. `T`(Type), `E`(Element), `K`(Key), `V`(Value), `N`(Number) 등이다.

> 💡 **참고: 다이아몬드 연산자 `<>`** — Java 7부터는 `Stack<Integer> stack = new Stack<>();`처럼 오른쪽 타입을 생략할 수 있다. 컴파일러가 왼쪽 변수의 타입을 보고 추론한다.

> 💡 **참고: 지네릭을 쓰는 이유** — 모든 타입을 담으려고 `Object`를 쓰면, 꺼낼 때마다 `(Integer) stack.Pop()`처럼 형변환해야 하고, 잘못된 타입을 넣어도 **실행해야** 오류(`ClassCastException`)를 알 수 있다. 지네릭을 쓰면 `Stack<Integer>`에 `"abc"`를 넣는 실수를 **컴파일할 때** 잡아 주고, 형변환도 필요 없다.

---

## 2. [실습] 지네릭 스택 클래스

```java
class Stack<T> {
    final int size;    T[] items;    int top;
    public Stack() { this(10); }
    public Stack(int s) {
        size = s > 0 ? s : 10;
        items = (T []) new Object[size];
        top = -1;
    }
    public void Push(T item) {
        if (top == size - 1)
            throw new FullException("스택이 꽉 차 있습니다.");
        items[++top] = item;
    }
    public T Pop() {
        if (top == -1)
            throw new EmptyException("스택이 비어 있습니다.");
        return items[top--];
    }
}

class FullException extends RuntimeException {
    public FullException() { this("스택 꽉 참"); }
    public FullException(String exception) { super(exception); }
}
class EmptyException extends RuntimeException {
    public EmptyException() { this("스택 빔"); }
    public EmptyException(String exception) { super(exception); }
}

public class GenericStackTest {
    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<Integer>();
        stack.Push(3);
        int x = stack.Pop();
        System.out.println(x);      // 3
    }
}
```

→ [`code/GenericStackTest.java`](code/GenericStackTest.java) (꽉 찬 스택과 빈 스택에서 예외가 나는 경우도 확인)

- `this(10)`은 같은 클래스의 다른 생성자 `Stack(int s)`를 호출한다(9강). 크기를 주지 않으면 10으로 만든다.
- `top`은 마지막으로 넣은 요소의 인덱스이다. 비어 있으면 −1이다. `items[++top] = item`은 top을 먼저 1 늘리고 그 자리에 넣고, `return items[top--]`는 그 자리의 값을 돌려준 뒤 top을 1 줄인다(2강 증감 연산자).
- `FullException`, `EmptyException`은 `RuntimeException`을 상속한 **사용자 정의 unchecked 예외**이다([11-2](../../week11-exceptions/1-lecture/11-2-checked-unchecked-custom-exceptions.md#4-사용자-정의-예외)). 그래서 `Push()`, `Pop()`에 `throws`를 쓰지 않아도 된다. 인수 없는 생성자는 `this("스택 꽉 참")`으로 기본 메시지를 넣는다.

> ⚠ **주의: `new T[size]`는 안 된다** — 자바 지네릭은 컴파일이 끝나면 `T` 정보를 지우는 **타입 소거(type erasure)** 방식이다. 실행 중에는 `T`가 무슨 타입인지 모르기 때문에 `T` 배열을 만들 수 없다. 그래서 `Object` 배열을 만들고 `(T[])`로 형변환한다. 이 형변환은 컴파일러가 안전한지 확인할 수 없어 unchecked 경고가 난다(예제 코드에서는 `@SuppressWarnings("unchecked")`로 숨겼다). `ArrayList`도 내부적으로 `Object[]`를 쓴다.

---

## 3. 지네릭 메소드

**지네릭 메소드**(generic method)는 메소드 레벨에서 타입 변수를 사용하여 하나의 메소드로 다양한 자료형을 지원한다. 타입 변수는 **해당 메소드에만** 적용된다.

```
접근자 <타입변수> 반환형 메소드명(인수들) { … }
```

```java
public class Test2 {
    public static void main(String[] args) {
        Sample ob = new Sample();
        ob.print(1);  ob.print(1.1);  ob.print("one");
    }
}
class Sample {
    private int data;
    public Sample() { data = 0; }
    public <T> void print(T arg) { System.out.println(arg); }
}
```

```
1
1.1
one
```

→ [`code/GenericMethodTest.java`](code/GenericMethodTest.java)

- 타입 변수 `<T>`는 **반환형 앞**에 쓴다. `public void <T> print(T arg)`처럼 반환형 뒤에 쓰면 컴파일 오류이다.
- `Sample` 클래스 자체는 지네릭이 아니다. 클래스 전체가 아니라 그 메소드 하나만 여러 타입을 받는다.
- 호출할 때 타입을 쓰지 않아도 컴파일러가 인수를 보고 `T`를 정한다(**타입 추론**). `print(1)`에서 `T`는 `Integer`, `print("one")`에서는 `String`이다.
- 반환형에도 `T`를 쓸 수 있다. `static <T> T firstOf(T[] arr) { return arr[0]; }`는 넘긴 배열과 같은 타입을 돌려주므로, 받을 때 형변환이 필요 없다.

> ★ 퀴즈 1번(`printArray()`를 오버로딩 대신 지네릭 메소드로), 2번(두 값 중 최대값 `max()`)이 지네릭 메소드 문제이다. → [퀴즈](../2-quiz/README.md)

---

## 4. 타입 변수와 와일드카드 `?`

`?`는 **아무 타입이나 허용**되는 **무제한 와일드카드**(unbounded wildcard)이다.

```java
public class WildcardExample {
    // 제네릭 메서드: List의 모든 요소 출력
    public static void printList(List<?> list) {
    // public static <T> void printList(List<T> list) {   // 결과 동일
        for (Object element : list) {
            System.out.println(element);     // 요소는 Object로 취급
        }
    }
    public static void main(String[] args) {
        List<Integer> integers = List.of(1, 2, 3);
        List<String> strings = List.of("Hello", "World");
        printList(integers);     // 출력: 1, 2, 3
        printList(strings);      // 출력: Hello, World
    }
}
```

- `List<?>`는 `List<Integer>`, `List<String>` 등 어떤 List든 받는다. 요소가 무슨 타입인지 모르므로 `Object`로 꺼낸다.
- 요소 타입을 쓸 필요가 없다면 `<T>` 대신 `?`로 간단히 쓸 수 있다.

### `?`로 대체할 수 없는 경우

`?`는 "어떤 타입"인지 **이름을 붙이지 못한다.** 그래서 두 곳의 타입이 **같다**는 것을 표시해야 할 때는 `<T>`를 써야 한다.

| 경우 | 코드 | `?`로 바꾸면 |
|---|---|---|
| **입력과 출력이 동일 타입** | `public static <T> T getFirst(List<T> list) { return list.get(0); }` | 반환 타입을 쓸 수 없다(`Object`로만 돌려줄 수 있음) |
| **입력 값들이 동일 타입** | `public static <T> void add(List<T> list, T e) { list.add(e); }` | List의 요소 타입과 `e`의 타입이 같다는 보장이 없어 `add()`할 수 없다 |

```java
System.out.println(getFirst(integers));   // 1
System.out.println(getFirst(strings));    // Hello

List<Integer> integers = new ArrayList<Integer>(List.of(1, 2, 3));
List<String> strings = new ArrayList<>(List.of("Hello", "World"));
add(integers, 4);
add(strings, "!!!");
System.out.println(integers);   // [1, 2, 3, 4]
System.out.println(strings);    // [Hello, World, !!!]
```

→ [`code/WildcardTest.java`](code/WildcardTest.java)

- `add(integers, "!!!")`는 컴파일 오류이다. `T`가 `Integer`이면서 동시에 `String`일 수 없기 때문이다. 이렇게 지네릭은 잘못된 값이 섞이는 것을 컴파일 단계에서 막아 준다.
- 강의 코드의 `getFirst()`는 `return (T) list.get(0);`이지만, `List<T>`의 `get()`은 이미 `T`를 돌려주므로 형변환은 필요 없다.

> ⚠ **주의: `List.of()`로 만든 리스트는 바꿀 수 없다** — `List.of(1, 2, 3)`(Java 9 이상)은 **변경 불가능한 리스트**를 만든다. 여기에 `add()`하면 `UnsupportedOperationException`이 난다. 그래서 강의 코드도 값을 추가하는 예에서는 `new ArrayList<Integer>(List.of(1, 2, 3))`처럼 ArrayList로 감싼다.

---

## 5. `? extends` — 상위 타입 제한

`? extends 클래스`는 그 클래스와 **그 하위 타입만** 허용한다(상한 경계, upper bounded wildcard). 타입의 "위쪽 끝"을 정한다는 뜻이다.

```java
public class WildcardExample {
    // 제네릭 메서드: List의 요소를 읽어 합산
    public static double sumOfList(List<? extends Number> list) {
        double sum = 0.0;
        for (Number number : list) {
            sum += number.doubleValue();
        }
        return sum;
    }
    public static void main(String[] args) {
        List<Integer> integers = List.of(1, 2, 3, 4);
        List<Double> doubles = List.of(1.5, 2.5, 3.5);
        System.out.println("Sum of integers: " + sumOfList(integers));   // 10.0
        System.out.println("Sum of doubles: " + sumOfList(doubles));     // 7.5
    }
}
```

- `Byte`, `Short`, `Integer`, `Long`, `Float`, `Double`의 상위 클래스는 `Number`이다. 그래서 `List<? extends Number>`는 `List<Integer>`도, `List<Double>`도 받는다. `List<String>`은 받지 않는다(컴파일 오류).
- 요소가 적어도 `Number`라는 것이 보장되므로 `Number`로 꺼내서 `doubleValue()` 같은 `Number`의 메소드를 쓸 수 있다.

> ⚠ **주의: 지네릭은 불공변(invariant)이다** — `Integer`가 `Number`의 하위 클래스이더라도 **`List<Integer>`는 `List<Number>`의 하위 타입이 아니다.** 그래서 매개변수를 `List<Number>`로 선언하면 `List<Integer>`를 넘길 수 없다(컴파일 오류). 여러 하위 타입의 List를 받으려면 `List<? extends Number>`를 써야 한다. 퀴즈 3번에서 `ArrayList<Number>`로 선언하면 `ArrayList<Double>`을 넘길 수 없는 것도 같은 이유이다.

- 지네릭 클래스나 메소드의 **타입 매개변수**에도 `extends`로 제한을 둘 수 있다. `<T extends Number>`는 `T`가 `Number`의 하위 타입이어야 한다는 뜻이다. 퀴즈 2번의 `<T extends Comparable<T>>`처럼 **인터페이스**를 제한할 때도 `implements`가 아니라 `extends`라고 쓴다.

> 💡 **참고: `? extends`에는 넣을 수 없다** — `List<? extends Number>`가 실제로 `List<Integer>`인지 `List<Double>`인지 모르기 때문에, `list.add(1)`도 `list.add(1.5)`도 컴파일 오류이다(`null`만 넣을 수 있다). `? extends`는 **꺼내서 읽을 때** 쓴다.

![? extends와 ? super가 허용하는 타입](images/wildcard-bounds.svg)

---

## 6. `? super` — 하위 타입 제한

`? super 클래스`는 그 클래스와 **그 상위 타입만** 허용한다(하한 경계, lower bounded wildcard). 타입의 "아래쪽 끝"을 정한다는 뜻이다.

```java
public class WildcardExample {
    // 제네릭 메서드: List에 요소 추가
    public static void addNumbers(List<? super Integer> list) {
        list.add(10);    // Integer 추가
        list.add(20);
    }
    public static void main(String[] args) {
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        addNumbers(numbers);
        addNumbers(objects);
        System.out.println("Numbers: " + numbers);   // Numbers: [10, 20]
        System.out.println("Objects: " + objects);   // Objects: [10, 20]
    }
}
```

- `Integer`의 상위 타입은 `Number`, `Object`이다. 그래서 `List<? super Integer>`는 `List<Integer>`, `List<Number>`, `List<Object>`를 받는다. `List<Double>`은 받지 않는다.
- 어떤 List가 오든 `Integer`를 담을 수 있다는 것이 보장되므로 `add(10)`처럼 **넣을 수 있다.** 반대로 꺼낼 때는 무슨 타입인지 몰라서 `Object`로만 받을 수 있다.

| 와일드카드 | 허용 범위 | 주된 용도 | 예 |
|---|---|---|---|
| `<?>` | 모든 타입 | 타입과 상관없는 작업 | `printList(List<?>)` |
| `<? extends T>` | T와 T의 **하위** 타입 | 꺼내서 **읽기** | `sumOfList(List<? extends Number>)` |
| `<? super T>` | T와 T의 **상위** 타입 | **넣기** | `addNumbers(List<? super Integer>)` |

> 💡 **참고: PECS** — 읽기(생산, Producer)에는 `extends`, 넣기(소비, Consumer)에는 `super`를 쓴다는 규칙을 "Producer Extends, Consumer Super"라고 한다. 자바 API에서도 `Collections.copy(List<? super T> dest, List<? extends T> src)`처럼 이 규칙을 따른다. 실습 collections2의 `addAll(Collection<? extends E> c)`도 같은 예이다.

---

## 더 알아보기: 지네릭을 쓰는 이유와 규칙

### 지네릭이 없을 때의 문제

```java
ArrayList list = new ArrayList();      // raw 타입 : 무엇이든 Object 로 담는다
list.add("hi");
list.add(3);                            // 실수로 다른 타입을 넣어도 컴파일된다
String s = (String) list.get(1);        // 실행 중 ClassCastException
```

지네릭 `ArrayList<String>`을 쓰면

1. **타입 안전성**: `String`이 아닌 값을 넣으면 **컴파일 오류**로 미리 잡힌다.
2. **형변환 불필요**: `get()`이 처음부터 `String`을 돌려준다.
3. **코드 재사용**: 하나의 클래스 · 메소드로 여러 타입을 다룬다.

### 이름 짓기 관례

| 타입 변수 | 뜻 | 예 |
|---|---|---|
| `T` | Type | `Box<T>` |
| `E` | Element | `List<E>` |
| `K`, `V` | Key, Value | `Map<K, V>` |
| `N` | Number | |

### 지네릭의 제약

| 할 수 없는 것 | 이유 · 대안 |
|---|---|
| 기본형 타입 인수 `List<int>` | 참조형만 된다 → `List<Integer>` (오토박싱) |
| `new T()`, `new T[10]` | 실행 중에는 `T`의 정보가 지워진다(**타입 소거**) → `(T[]) new Object[10]` |
| static 필드에 `T` 사용 | `T`는 객체마다 다를 수 있는데 static은 클래스에 하나뿐 |
| `instanceof List<String>` | 실행 중에는 `List`인지만 알 수 있다 |

### 불공변과 와일드카드

`Integer`는 `Number`의 자식이지만 `List<Integer>`는 `List<Number>`의 자식이 **아니다**(불공변). `List<Number>`에는 `Double`도 넣을 수 있는데, 그 자리에 `List<Integer>`를 넘기면 안전하지 않기 때문이다.

| 선언 | 받을 수 있는 것 | 꺼내기 (읽기) | 넣기 (쓰기) |
|---|---|---|---|
| `List<?>` | 모든 `List` | `Object`로 | `null`만 |
| `List<? extends Number>` | `List<Number>`, `List<Integer>`, `List<Double>` … | `Number`로 ✅ | ❌ |
| `List<? super Integer>` | `List<Integer>`, `List<Number>`, `List<Object>` | `Object`로 | `Integer` ✅ |

외우기: **꺼내 쓰면 extends, 넣으면 super** (PECS: Producer-Extends, Consumer-Super)

---

## 연습문제

**01.** 다음 코드의 오류를 쓰시오.

```java
ArrayList<int> list = new ArrayList<>();

class Stack<T> {
    T[] items = new T[10];
}
```

<details><summary>풀이</summary>

- 지네릭의 타입 인수로 기본형은 쓸 수 없다: `ArrayList<Integer>`
- `new T[10]`은 만들 수 없다(실행 중에는 `T`의 타입 정보가 지워진다). `(T[]) new Object[10]`으로 만든다.

</details>

**02.** 두 값 중 큰 값을 돌려주는 지네릭 메소드 `max`를 작성하고, `max(5, 6)`, `max(6.78, 3.52)`, `max(6, 3.52)` 호출 시 각각 문제가 생기는지 쓰시오.

<details><summary>풀이 (★ 12주차 퀴즈 2번)</summary>

```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) > 0 ? a : b;
}
```

`<T>`는 반환형 앞에 쓰고, 참조형 `T`끼리는 `>`를 못 쓰므로 `Comparable<T>`로 제한해 `compareTo()`로 비교한다.

| 문장 | 박싱 결과 | `T` 추론 | 결과 |
|---|---|---|---|
| `max(5, 6)` | `Integer`, `Integer` | `Integer` | 정상 (`6`) |
| `max(6.78, 3.52)` | `Double`, `Double` | `Double` | 정상 (`6.78`) |
| `max(6, 3.52)` | `Integer`, **`Double`** | 결정 불가 | **컴파일 오류** |

- ⚠ `max(6, 3.52)`가 오류인 이유: `6`은 `Integer`, `3.52`는 `Double`로 각각 박싱된다. 둘의 공통 부모인 `Number`는 `Comparable`을 구현하지 않아 `T extends Comparable<T>`를 만족하지 못한다(`Integer`는 `Double`로 자동 변환되지 않는다). `max(6.0, 3.52)`로 고친다.

</details>

**03.** `void printAll(List<Number> list)`에 `List<Integer>`를 넘기면 어떻게 되는지 쓰고, 넘길 수 있게 고치시오.

<details><summary>풀이</summary>

`Integer`가 `Number`의 자식이어도 `List<Integer>`는 `List<Number>`의 자식이 아니라서(지네릭은 불공변) 컴파일 오류이다. `void printAll(List<? extends Number> list)`로 고친다.

</details>

**04.** `? extends T`와 `? super T`가 허용하는 타입의 범위를 쓰시오.

<details><summary>풀이</summary>

`? extends T`는 `T`와 그 자식 타입, `? super T`는 `T`와 그 부모 타입이다. 꺼내서 읽을 때는 `extends`, 넣을 때는 `super`를 쓴다.

</details>

**05.** 다음 코드의 실행 결과를 쓰시오.

```java
static double sum(List<? extends Number> l) {
    double s = 0;
    for (Number n : l) s += n.doubleValue();
    return s;
}
static void addInts(List<? super Integer> l) { l.add(1); l.add(2); }

System.out.println(sum(List.of(1, 2.5, 3L)));
List<Number> nums = new ArrayList<>();
addInts(nums);
System.out.println(nums);
```

<details><summary>풀이</summary>

```text
6.5
[1, 2]
```

</details>

**06.** raw 타입 `ArrayList list = new ArrayList();`를 쓰면 생기는 문제를 지네릭과 비교해 쓰시오.

<details><summary>풀이</summary>

아무 타입이나 넣을 수 있어 잘못된 타입을 넣어도 컴파일 오류가 나지 않고, 꺼낼 때 형변환이 필요하며 실행 중 `ClassCastException`이 날 수 있다. 지네릭은 컴파일할 때 타입을 검사하고 형변환이 필요 없다.

</details>

**07.** 다음 중 컴파일 오류가 나는 것을 모두 고르시오.

1. `List<Number> a = new ArrayList<Integer>();`
2. `List<? extends Number> b = new ArrayList<Integer>();`
3. `b.add(3);` (2번의 `b`)
4. `List<? super Integer> c = new ArrayList<Number>();`
5. `c.add(3);` (4번의 `c`)

<details><summary>풀이 (PECS 규칙)</summary>

**정답**: **1, 3**

| 번호 | 판정 | 이유 |
|:-:|:-:|---|
| 1 | ❌ | 지네릭은 불공변 (허용하면 `Integer` 리스트에 `Double`이 들어감) |
| 2 | ✅ | `? extends Number`는 `Integer` 리스트를 받을 수 있다 |
| 3 | ❌ | 실제가 `List<Integer>`인지 `List<Double>`인지 컴파일러가 모르므로 넣기 불가(`null` 제외) |
| 4 | ✅ | `? super Integer`는 `Number` · `Object` 리스트를 받는다 |
| 5 | ✅ | 어떤 부모 리스트든 `Integer`를 담을 수 있어 안전 |

> ⚡ **PECS**: **P**roducer **E**xtends, **C**onsumer **S**uper — 꺼내 읽기만 하면 `extends`, 넣기만 하면 `super`

</details>

**08.** 두 개의 값을 담는 지네릭 클래스 `Pair<K, V>`를 작성하고, `new Pair<>("a", 1)`을 출력하면 `a=1`이 나오게 하시오.

<details><summary>풀이</summary>

```java
class Pair<K, V> {
    K k;
    V v;
    Pair(K k, V v) { this.k = k; this.v = v; }
    public String toString() { return k + "=" + v; }
}
```

</details>

**09.** 리스트의 첫 번째 원소를 돌려주는 지네릭 메소드 `first`를 작성하고, `first(List.of(7, 8))`의 결과를 쓰시오.

<details><summary>풀이</summary>

```java
static <T> T first(List<T> l) { return l.get(0); }
// 7
```

`<T>`는 반환형 앞에 써서 이 메소드의 타입 변수임을 선언한다.

</details>

**10.** `List<? extends Number> list = new ArrayList<Integer>(List.of(1, 2));`일 때 다음 문장이 컴파일되는지 O/X로 답하시오.

(1) `Number x = list.get(0);`
(2) `list.add(3);`

<details><summary>풀이</summary>

- (1) **O** — 무엇이 들어 있든 `Number`의 자식이므로 `Number`로 읽기는 안전하다.
- (2) **X** — 실제가 `List<Integer>`인지 `List<Double>`인지 컴파일러가 알 수 없어 추가 불가(`null`만 가능). 넣으려면 `List<? super Integer>`를 쓴다.

</details>

---

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12주차 학습 가이드: 지네릭과 컬렉션](../README.md) · 다음: [12-2. 지네릭과 컬렉션 2: 컬렉션 · Iterator · Set 인터페이스와 관련 클래스 ▶](12-2-collections-iterator-set.md)
