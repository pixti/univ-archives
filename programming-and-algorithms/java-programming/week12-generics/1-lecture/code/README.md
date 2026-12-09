# 12주차 강의 예제 코드

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../12-1-generic-classes-methods-wildcards.md) · **[💻 예제 코드](README.md)** · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/collections1/README.md) · [📮 과제](../../4-assignment/collections1/README.md)

[◀ 12-5. 지네릭과 컬렉션 5: Map 관련 클래스 (HashMap · TreeMap · LinkedHashMap)](../12-5-map-hashmap-treemap-linkedhashmap.md) · 다음: [12주차 퀴즈 ▶](../../2-quiz/README.md)

강의 노트([`1-lecture/`](../))에 나온 코드를 실행할 수 있는 파일로 정리하였다. 노트로 개념을 먼저 익힌 뒤, 여기서 코드를 실행하며 결과를 확인한다.

| 파일 | 차시 | 내용 |
|---|---|---|
| [GenericStackTest.java](#실습-지네릭-스택-클래스) | 12-1 | [실습] 지네릭 스택 `Stack<T>`, `FullException` · `EmptyException`, ⚠ `new T[size]` 불가 |
| [GenericMethodTest.java](#지네릭-메소드) | 12-1 | 지네릭 메소드 `<T> void print(T arg)`, 타입 추론 |
| [WildcardTest.java](#타입-변수와-와일드카드) | 12-1 | `List<?>`, `<T>`가 꼭 필요한 두 경우, `? extends Number`, `? super Integer` |
| [IteratorTest.java](#실습-반복자를-이용한-데이터-순차적-접근) | 12-2 | [실습] `Vector<Double>`을 `Iterator`로 합산, `remove()` |
| [HashSetCatTest.java](#실습-hashset-예제) | 12-2 | [실습] `HashSet<Cat>`의 중복: 다른 객체 · 같은 객체 · `hashCode()` / `equals()` 재정의 |
| [TreeSetCatTest.java](#실습-treeset-예제) | 12-2 | [실습] `TreeSet<Cat>`: `Comparable`이 아니면 `ClassCastException`, `compareTo()` 구현 |
| [ArrayListTest.java](#실습-arraylist-주요-기능) | 12-3 | [실습] ArrayList 추가 · 위치 · 검사 · 크기 · 반복 3가지 · 수정 · 제거 · 배열로 변환 |
| [VectorTest.java](#실습-vector-사용) | 12-3 | [실습] `addElement()`, `capacity()`(⚠ 100% 증가), 반복 3가지 |
| [StackTest.java](#실습-stack-예) | 12-3 | [실습] `java.util.Stack`의 `push` · `peek` · `pop` · `empty` · `search` |
| [PriorityQueueTest.java](#실습-priorityqueue-실습) | 12-4 | [실습] 작은 값이 우선, ⚠ 출력(`toString`)은 정렬 순서가 아님, `null` 불가 |
| [CatPriorityTest.java](#실습-객체-우선순위-지정하기) | 12-4 | [실습] `Comparable`(크기 순) · `Comparator`(크기 역순) · 람다 |
| [LinkedListTest.java](#실습-linkedlist-사용하기) | 12-4 | [실습] 스택(`push` / `pop`, ⚠ 맨 앞) · 큐(`offer` / `poll`) · 임의 위치 |
| [HashMapTest.java](#map-기본-사용과-hashmap-키) | 12-5 | Map 추가 · 접근 · 반복 · 제거, [실습] `Cat`을 HashMap 키로(`hashCode()` / `equals()`) |
| [TreeMapTest.java](#treemap) | 12-5 | 키 순서로 저장, [실습] `Comparable` Cat을 TreeMap 키로 |
| [LinkedHashMapTest.java](#linkedhashmap) | 12-5 | 추가한 순서대로 저장, [실습] Cat을 LinkedHashMap 키로 |

- 강의 코드의 클래스 이름 가운데 내용과 맞지 않는 것(`UserExceptionTest`, `QueueTest`, `PriorityTest` 등)은 파일 내용에 맞게 바꾸었다.
- 여러 예제에 나오는 `Cat`, `Stack` 같은 보조 클래스는 예제마다 모양이 달라서, 이름이 겹치지 않도록 각 파일의 `static` 중첩 클래스로 넣었다.
- 💡 표시가 있는 줄은 강의 코드에 덧붙인 확인용 코드이다.

---

## [실습] 지네릭 스택 클래스

`12-1 지네릭과 컬렉션1` · 📄 [`GenericStackTest.java`](GenericStackTest.java)

<!-- code: GenericStackTest.java -->
```java
public class GenericStackTest {

    static class Stack<T> {
        final int size;
        T[] items;
        int top;

        public Stack() { this(10); }

        @SuppressWarnings("unchecked")
        public Stack(int s) {
            size = s > 0 ? s : 10;
            items = (T[]) new Object[size];      // new T[size] 는 컴파일 오류 → Object 배열을 만들어 형변환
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

    static class FullException extends RuntimeException {
        public FullException() { this("스택 꽉 참"); }
        public FullException(String exception) { super(exception); }
    }

    static class EmptyException extends RuntimeException {
        public EmptyException() { this("스택 빔"); }
        public EmptyException(String exception) { super(exception); }
    }

    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<Integer>();
        stack.Push(3);
        int x = stack.Pop();
        System.out.println(x);

        Stack<String> names = new Stack<>(2);          // 💡 같은 클래스로 String 스택도 만든다
        names.Push("kim");
        names.Push("lee");
        try {
            names.Push("park");                         // 💡 크기 2 → 세 번째는 FullException
        } catch (FullException e) {
            System.out.println("FullException : " + e.getMessage());
        }
        System.out.println(names.Pop() + " " + names.Pop());   // 💡 LIFO : 나중에 넣은 것부터
        try {
            names.Pop();                                // 💡 비었는데 Pop → EmptyException
        } catch (EmptyException e) {
            System.out.println("EmptyException : " + e.getMessage());
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
3
FullException : 스택이 꽉 차 있습니다.
lee kim
EmptyException : 스택이 비어 있습니다.
```

- `IntStack`, `DoubleStack`처럼 자료형만 다르고 구현이 똑같은 클래스를 `Stack<T>` 하나로 합친 것이다. 객체를 만들 때 `Stack<Integer>`, `Stack<String>`처럼 타입을 정한다.
- `Push()`에서 `top == size - 1`이면 꽉 찬 것이므로 `FullException`을, `Pop()`에서 `top == -1`이면 빈 것이므로 `EmptyException`을 던진다. 두 예외 모두 `RuntimeException`을 상속한 unchecked 예외라서 `throws`를 쓰지 않아도 된다(11강).
- 스택은 LIFO(Last In First Out)이다. "kim", "lee" 순서로 넣으면 "lee", "kim" 순서로 나온다.

> ⚠ **주의: `new T[size]`는 컴파일 오류이다.** 자바 지네릭은 컴파일이 끝나면 `T` 정보가 지워지는 **타입 소거(type erasure)** 방식이라, 실행 중에는 `T`가 무슨 타입인지 몰라 배열을 만들 수 없다. 그래서 강의 코드처럼 `(T[]) new Object[size]`로 만든다. 이 형변환은 컴파일러가 안전한지 확인할 수 없어서 unchecked 경고가 나므로 `@SuppressWarnings("unchecked")`를 붙였다.

> 💡 **참고:** 강의 코드의 `Push`, `Pop`은 자바의 관례(메소드 이름은 소문자로 시작)와 다르다. `java.util.Stack`은 `push`, `pop`이다.

## 지네릭 메소드

`12-1 지네릭과 컬렉션1` · 📄 [`GenericMethodTest.java`](GenericMethodTest.java)

<!-- code: GenericMethodTest.java -->
```java
public class GenericMethodTest {

    static class Sample {
        private int data;
        public Sample() { data = 0; }
        public <T> void print(T arg) { System.out.println(arg); }   // T 는 이 메소드에만 적용된다
    }

    // 💡 static 지네릭 메소드 : 반환형에도 T 를 쓸 수 있다
    static <T> T firstOf(T[] arr) {
        return arr[0];
    }

    public static void main(String[] args) {
        Sample ob = new Sample();
        ob.print(1);            // T = Integer (오토박싱)
        ob.print(1.1);          // T = Double
        ob.print("one");        // T = String

        String s = firstOf(new String[] {"apple", "banana"});   // 💡 T = String 으로 추론 → 형변환 필요 없음
        Integer n = GenericMethodTest.<Integer>firstOf(new Integer[] {7, 8});   // 💡 타입을 직접 지정할 수도 있다
        System.out.println(s + " " + n);
    }
}
```
<!-- /code -->

**실행 결과**

```text
1
1.1
one
apple 7
```

- 지네릭 메소드는 `접근자 <타입변수> 반환형 메소드명(인수들)` 형태로 쓴다. 타입 변수 `<T>`는 **반환형 앞**에 쓰고, 그 메소드 안에서만 쓸 수 있다.
- 클래스(`Sample`)는 지네릭이 아니어도 메소드만 지네릭으로 만들 수 있다. `print(1)`, `print(1.1)`, `print("one")`을 호출하면 컴파일러가 인수를 보고 `T`를 `Integer`, `Double`, `String`으로 **추론**한다.
- `firstOf()`처럼 반환형에도 `T`를 쓰면, 꺼낸 값을 형변환 없이 받을 수 있다. `GenericMethodTest.<Integer>firstOf(...)`처럼 타입을 직접 지정할 수도 있지만 보통은 추론에 맡긴다.

## 타입 변수와 와일드카드

`12-1 지네릭과 컬렉션1` · 📄 [`WildcardTest.java`](WildcardTest.java)

<!-- code: WildcardTest.java -->
```java
import java.util.ArrayList;
import java.util.List;

public class WildcardTest {

    // ① ? 는 아무 타입이나 허용하는 무제한 와일드카드
    public static void printList(List<?> list) {
    // public static <T> void printList(List<T> list) {    // 결과 동일
        for (Object element : list) {
            System.out.println(element);                   // 요소는 Object 로 취급
        }
    }

    // ② ? 는 입력과 출력이 같은 타입임을 표시하지 못한다 → <T> 필요
    public static <T> T getFirst(List<T> list) {
        return list.get(0);                                // 강의 코드의 (T) 형변환은 필요 없다
    }

    // ③ ? 는 입력 값들이 같은 타입임을 표시하지 못한다 → <T> 필요
    public static <T> void add(List<T> list, T e) {
        list.add(e);
    }

    // ④ ? extends Number : Number 의 하위 타입만 허용 (꺼내서 읽기)
    public static double sumOfList(List<? extends Number> list) {
        double sum = 0.0;
        for (Number number : list) {
            sum += number.doubleValue();
        }
        return sum;
    }

    // ⑤ ? super Integer : Integer 의 상위 타입만 허용 (넣기)
    public static void addNumbers(List<? super Integer> list) {
        list.add(10);
        list.add(20);
    }

    public static void main(String[] args) {
        System.out.println("---- ① List<?> ----");
        List<Integer> integers = List.of(1, 2, 3);
        List<String> strings = List.of("Hello", "World");
        printList(integers);
        printList(strings);

        System.out.println("---- ② <T> T getFirst ----");
        System.out.println(getFirst(integers));
        System.out.println(getFirst(strings));
        int first = getFirst(integers);                    // 💡 반환형이 T(Integer) 라서 형변환 없이 받는다
        System.out.println("first + 1 = " + (first + 1));

        System.out.println("---- ③ <T> void add ----");
        List<Integer> intList = new ArrayList<Integer>(List.of(1, 2, 3));
        List<String> strList = new ArrayList<>(List.of("Hello", "World"));
        add(intList, 4);
        add(strList, "!!!");
        // add(intList, "!!!");                            // ❌ 컴파일 오류 : T 가 Integer 와 String 을 동시에 만족할 수 없다
        System.out.println(intList);
        System.out.println(strList);

        System.out.println("---- ④ ? extends Number ----");
        List<Integer> ints = List.of(1, 2, 3, 4);
        List<Double> doubles = List.of(1.5, 2.5, 3.5);
        System.out.println("Sum of integers: " + sumOfList(ints));
        System.out.println("Sum of doubles: " + sumOfList(doubles));

        System.out.println("---- ⑤ ? super Integer ----");
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        addNumbers(numbers);
        addNumbers(objects);
        System.out.println("Numbers: " + numbers);
        System.out.println("Objects: " + objects);
    }
}
```
<!-- /code -->

**실행 결과**

```text
---- ① List<?> ----
1
2
3
Hello
World
---- ② <T> T getFirst ----
1
Hello
first + 1 = 2
---- ③ <T> void add ----
[1, 2, 3, 4]
[Hello, World, !!!]
---- ④ ? extends Number ----
Sum of integers: 10.0
Sum of doubles: 7.5
---- ⑤ ? super Integer ----
Numbers: [10, 20]
Objects: [10, 20]
```

| 표기 | 뜻 | 이 파일의 예 |
|---|---|---|
| `List<?>` | 아무 타입의 List나 받는다. 요소는 `Object`로만 다룬다. | `printList()` |
| `<T> T getFirst(List<T>)` | 입력 List의 요소 타입과 **반환 타입이 같다**는 것을 표시한다. `?`로는 표시할 수 없다. | `getFirst()` |
| `<T> void add(List<T>, T)` | List의 요소 타입과 **넣을 값의 타입이 같다**는 것을 표시한다. `?`로는 표시할 수 없다. | `add()` |
| `List<? extends Number>` | `Number`와 그 **하위 타입**(Integer, Double, …)의 List만 받는다. 꺼내서 `Number`로 읽을 수 있다. | `sumOfList()` |
| `List<? super Integer>` | `Integer`와 그 **상위 타입**(Number, Object)의 List만 받는다. `Integer`를 넣을 수 있다. | `addNumbers()` |

- 강의 코드의 `getFirst()`는 `return (T) list.get(0);`처럼 형변환을 하지만, `List<T>`의 `get()`은 이미 `T`를 돌려주므로 형변환이 필요 없다.
- `List.of(...)`로 만든 리스트는 변경할 수 없다. 그래서 ③에서 값을 추가할 리스트는 `new ArrayList<>(List.of(1, 2, 3))`로 한 번 감쌌다.

## [실습] 반복자를 이용한 데이터 순차적 접근

`12-2 지네릭과 컬렉션2` · 📄 [`IteratorTest.java`](IteratorTest.java)

강의 코드의 클래스 이름은 `UserExceptionTest`(11강 코드 이름이 그대로 남은 것)라서 내용에 맞게 `IteratorTest`로 바꾸었다.

<!-- code: IteratorTest.java -->
```java
import java.util.Iterator;
import java.util.Vector;

public class IteratorTest {
    public static void main(String[] args) {
        Vector<Double> v = new Vector<Double>();
        v.add(4.5);
        v.add(3.4);
        v.add(2.9);

        Iterator<Double> it = v.iterator();
        double sum = 0.0, d;
        while (it.hasNext()) {
            d = it.next();
            sum += d;
        }
        System.out.println(sum);

        Iterator<Double> it2 = v.iterator();            // 💡 remove() : 마지막으로 반환된 요소 제거
        while (it2.hasNext()) {
            if (it2.next() < 3.0) it2.remove();
        }
        System.out.println(v);
    }
}
```
<!-- /code -->

**실행 결과**

```text
10.8
[4.5, 3.4]
```

- `v.iterator()`로 얻은 `Iterator<Double>`은 `hasNext()`(다음 요소가 있는가), `next()`(다음 요소 반환)로 처음부터 끝까지 순서대로 읽는다. 4.5 + 3.4 + 2.9 = 10.8이다.
- `next()`가 돌려주는 `Double`을 `double d`에 넣을 때 자동으로 언박싱된다.
- `remove()`는 **마지막으로 `next()`가 반환한 요소**를 지운다. 반복 중에 컬렉션의 `remove()`를 직접 부르면 `ConcurrentModificationException`이 나므로, 반복하면서 지울 때는 Iterator의 `remove()`를 쓴다.

## [실습] HashSet 예제

`12-2 지네릭과 컬렉션2` · 📄 [`HashSetCatTest.java`](HashSetCatTest.java)

강의의 네 가지 경우(Cat 5개 / `new Cat(2)` 추가 / 같은 객체 추가 / `hashCode()` · `equals()` 재정의)를 한 파일에 모았다. 재정의한 Cat은 `EqualsCat`으로 이름을 바꾸었다.

<!-- code: HashSetCatTest.java -->
```java
import java.util.HashSet;
import java.util.Iterator;

public class HashSetCatTest {

    static class Cat {                          // hashCode(), equals() 를 재정의하지 않은 Cat
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
    }

    static class EqualsCat {                    // 강의의 "사용자 정의 객체 중복 제거" Cat
        int size;
        public EqualsCat(int s) { size = s; }
        public String toString() { return size + ""; }

        @Override
        public int hashCode() {
            return Integer.toString(size).hashCode();
        }

        @Override
        public boolean equals(Object a) {
            if (!(a instanceof EqualsCat)) return false;   // 💡 강의 코드는 바로 형변환한다
            EqualsCat obj = (EqualsCat) a;
            return (obj.size == this.size);
        }
    }

    static void print(HashSet<?> set) {
        Iterator<?> iterator = set.iterator();
        while (iterator.hasNext()) {
            System.out.print(iterator.next() + " ");
        }
        System.out.println("(size " + set.size() + ")");
    }

    public static void main(String[] args) {
        System.out.println("---- (1) Cat 5개 ----");
        HashSet<Cat> cset = new HashSet<Cat>();
        cset.add(new Cat(2));
        cset.add(new Cat(1));
        cset.add(new Cat(3));
        cset.add(new Cat(5));
        cset.add(new Cat(4));
        print(cset);                            // 저장한 순서에 상관없이 처리된다

        System.out.println("---- (2) new Cat(2) 를 하나 더 ----");
        cset.add(new Cat(2));                   // 내용은 같지만 다른 객체 → 추가된다
        print(cset);

        System.out.println("---- (3) 같은 객체 c 를 두 번 ----");
        HashSet<Cat> cset2 = new HashSet<Cat>();
        Cat c = new Cat(2);
        cset2.add(c);
        cset2.add(new Cat(1));
        cset2.add(new Cat(3));
        cset2.add(new Cat(5));
        cset2.add(new Cat(4));
        cset2.add(c);                           // 같은 객체 → 한 번만 저장
        print(cset2);

        System.out.println("---- (4) hashCode() · equals() 재정의 ----");
        HashSet<EqualsCat> eset = new HashSet<EqualsCat>();
        eset.add(new EqualsCat(2));
        eset.add(new EqualsCat(1));
        eset.add(new EqualsCat(3));
        eset.add(new EqualsCat(5));
        eset.add(new EqualsCat(4));
        eset.add(new EqualsCat(2));             // 내용이 같으면 같은 원소 → 추가되지 않는다
        print(eset);
    }
}
```
<!-- /code -->

**실행 결과** (⚠ (1) \~ (3)의 출력 순서는 실행 환경에 따라 다를 수 있다)

```text
---- (1) Cat 5개 ----
1 4 5 3 2 (size 5)
---- (2) new Cat(2) 를 하나 더 ----
1 4 5 2 3 2 (size 6)
---- (3) 같은 객체 c 를 두 번 ----
1 4 3 2 5 (size 5)
---- (4) hashCode() · equals() 재정의 ----
1 2 3 4 5 (size 5)
```

| 경우 | 결과 | 이유 |
|---|---|---|
| (1) Cat 5개 | 5개, 넣은 순서와 다른 순서 | HashSet은 해시값으로 저장 위치를 정한다. 순서가 없다. |
| (2) `new Cat(2)`를 하나 더 | **6개** (2가 두 번) | 내용은 같지만 다른 객체이다. `hashCode()`, `equals()`를 재정의하지 않으면 `Object`의 것을 써서 **주소**로 비교한다. |
| (3) 같은 객체 `c`를 두 번 | 5개 | 같은 객체라서 `Object`의 `equals()`로도 같다. Set은 중복을 저장하지 않는다. |
| (4) `hashCode()` · `equals()` 재정의 | 5개 | 내용(`size`)이 같으면 같은 해시값, `equals()`가 `true` → 같은 원소로 본다. |

- (1) \~ (3)의 순서는 `Object`의 `hashCode()`(객체마다 JVM이 정하는 값)로 정해지므로, 강의 슬라이드(`4 2 1 3 5`)와 다르고 실행 환경에 따라서도 달라질 수 있다. (4)는 `"1"`, `"2"`, … 문자열의 해시값을 쓰므로 항상 `1 2 3 4 5`이다.
- `equals()`를 재정의할 때는 `hashCode()`도 **반드시 함께** 재정의한다. HashSet은 먼저 `hashCode()`로 칸을 찾고, 같은 칸 안에서 `equals()`로 비교하기 때문이다.

> ⚠ **주의:** 강의 코드의 `equals()`는 `Cat obj = (Cat) a;`로 바로 형변환한다. Cat이 아닌 객체와 비교하면 `ClassCastException`이 나므로, 여기서는 `instanceof`로 먼저 검사했다.

## [실습] TreeSet 예제

`12-2 지네릭과 컬렉션2` · 📄 [`TreeSetCatTest.java`](TreeSetCatTest.java)

<!-- code: TreeSetCatTest.java -->
```java
import java.util.Iterator;
import java.util.TreeSet;

public class TreeSetCatTest {

    static class Cat {                                       // 순서를 정하는 방법이 없는 Cat
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
    }

    static class ComparableCat implements Comparable<ComparableCat> {
        int size;
        public ComparableCat(int s) { size = s; }
        public String toString() { return size + ""; }

        @Override
        public int compareTo(ComparableCat o) {             // 강의 코드는 raw 타입 Comparable + (Cat) 형변환
            return size - o.size;                            // 음수 : this 가 앞, 0 : 같음, 양수 : this 가 뒤
        }
    }

    public static void main(String[] args) {
        System.out.println("---- (1) Comparable 이 아닌 Cat ----");
        TreeSet<Cat> cset = new TreeSet<Cat>();
        try {
            cset.add(new Cat(2));                            // 첫 번째 add 에서 바로 실행 오류
        } catch (ClassCastException e) {
            System.out.println("ClassCastException 발생");
        }

        System.out.println("---- (2) Comparable 을 구현한 Cat ----");
        TreeSet<ComparableCat> tset = new TreeSet<ComparableCat>();
        ComparableCat c = new ComparableCat(2);
        tset.add(c);
        tset.add(new ComparableCat(1));
        tset.add(new ComparableCat(3));
        tset.add(new ComparableCat(5));
        tset.add(new ComparableCat(4));
        tset.add(c);
        tset.add(new ComparableCat(2));                      // 💡 compareTo 가 0 → 같은 원소로 보고 추가하지 않는다
        Iterator<ComparableCat> iterator = tset.iterator();
        while (iterator.hasNext()) {
            System.out.print(iterator.next() + " ");
        }
        System.out.println("(size " + tset.size() + ")");
        System.out.println("first : " + tset.first() + ", last : " + tset.last());   // 💡 정렬되어 있어서 바로 꺼낸다
    }
}
```
<!-- /code -->

**실행 결과**

```text
---- (1) Comparable 이 아닌 Cat ----
ClassCastException 발생
---- (2) Comparable 을 구현한 Cat ----
1 2 3 4 5 (size 5)
first : 1, last : 5
```

- TreeSet은 저장하면서 **순서대로 정렬**한다. 그러려면 원소끼리 크기를 비교할 수 있어야 하는데, (1)의 Cat에는 비교하는 방법이 없어서 첫 번째 `add()`에서 `ClassCastException`(실행 오류)이 난다. 컴파일은 된다.
- (2)처럼 `Comparable<Cat>`을 구현하고 `compareTo()`에서 비교 기준(`size`)을 정하면 오류 없이 크기 순서로 저장된다.
- TreeSet은 `compareTo()`가 0이면 같은 원소로 본다. 그래서 `new ComparableCat(2)`를 다시 넣어도 추가되지 않는다. `hashCode()`, `equals()`가 없어도 중복이 걸러진다.
- 강의 코드는 `implements Comparable`(raw 타입)과 `compareTo(Object o)`, `(Cat) o` 형변환을 쓴다. `Comparable<Cat>`으로 쓰면 형변환이 필요 없다.

## [실습] ArrayList 주요 기능

`12-3 지네릭과 컬렉션3` · 📄 [`ArrayListTest.java`](ArrayListTest.java)

<!-- code: ArrayListTest.java -->
```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

public class ArrayListTest {
    public static void main(String[] args) {
        ArrayList<String> list = new ArrayList<String>();
        // 데이터 추가하기
        list.add("aaa");
        list.add("bbb");
        list.add(2, "ccc");
        list.add("ddd");
        System.out.println("구성 데이터 : " + list);

        // 데이터 위치 파악
        int pos = list.indexOf("bbb");
        System.out.println("bbb의 위치 : " + pos);

        // ArrayList가 비어 있는지 검사, 데이터 포함 여부 검사
        boolean check1 = list.isEmpty();
        boolean check2 = list.contains("ddd");
        System.out.println("비어 있음 : " + check1 + "포함 여부 : " + check2);

        // 데이터 갯수 구하기
        int size = list.size();
        System.out.println("리스트의 크기 : " + size);

        // 특정 위치 데이터 구하기
        String item = list.get(0);
        System.out.println("0번째 위치 데이터 : " + item);

        // 데이터 반복 처리 - 첫번째 방법
        System.out.println("데이터 반복 처리 - 첫번째 방법");
        for (int i = 0; i < list.size(); i++) {
            System.out.println("Index: " + i + " - Item: " + list.get(i));
        }

        // 데이터 반복 처리 - 두번째 방법
        System.out.println("데이터 반복 처리 - 두번째 방법");
        for (String str : list) {
            System.out.println("Item is: " + str);
        }

        // 데이터 반복 처리 - 세번째 방법
        System.out.println("데이터 반복 처리 - 세번째 방법");
        for (Iterator<String> it = list.iterator(); it.hasNext();) {
            System.out.println("데이터 : " + it.next());
        }

        // 데이터 수정
        list.set(1, "eee");
        System.out.println("수정 후 리스트 : " + list);

        // 지정 위치 데이터 제거 및 주어진 데이터가 저장되어 있는 첫 요소를 제거
        list.remove(0);
        list.remove("ccc");
        System.out.println("리스트의 최종 내용 : " + list);

        // ArrayList를 Array로 변환
        String[] simpleArray = list.toArray(new String[list.size()]);
        System.out.println("변환 배열 : " + Arrays.toString(simpleArray));
    }
}
```
<!-- /code -->

**실행 결과**

```text
구성 데이터 : [aaa, bbb, ccc, ddd]
bbb의 위치 : 1
비어 있음 : false포함 여부 : true
리스트의 크기 : 4
0번째 위치 데이터 : aaa
데이터 반복 처리 - 첫번째 방법
Index: 0 - Item: aaa
Index: 1 - Item: bbb
Index: 2 - Item: ccc
Index: 3 - Item: ddd
데이터 반복 처리 - 두번째 방법
Item is: aaa
Item is: bbb
Item is: ccc
Item is: ddd
데이터 반복 처리 - 세번째 방법
데이터 : aaa
데이터 : bbb
데이터 : ccc
데이터 : ddd
수정 후 리스트 : [aaa, eee, ccc, ddd]
리스트의 최종 내용 : [eee, ddd]
변환 배열 : [eee, ddd]
```

- `list.add(2, "ccc")`는 인덱스 2에 끼워 넣는다. 이때 리스트 크기가 2라서 맨 끝에 붙는 것과 같다. 인덱스가 크기보다 크면 `IndexOutOfBoundsException`이다.
- "비어 있음 : false포함 여부 : true"처럼 붙어 나오는 것은 강의 코드의 문자열에 띄어쓰기가 없기 때문이다.
- 반복 처리 세 가지: ① 인덱스 for문 + `get(i)`, ② for-each, ③ Iterator. ArrayList는 ①도 빠르지만, LinkedList에서는 ②나 ③을 쓴다(12-4).
- `list.remove(0)`은 **인덱스**로, `list.remove("ccc")`는 **값**으로 지운다(앞에서 처음 찾은 하나만).
- `toArray(new String[list.size()])`는 크기가 맞는 배열을 넘겨서 그 배열에 채워 받는다. `String[]` 타입으로 받으려면 이렇게 배열을 넘겨야 한다(인수 없는 `toArray()`는 `Object[]`을 돌려준다).

## [실습] Vector 사용

`12-3 지네릭과 컬렉션3` · 📄 [`VectorTest.java`](VectorTest.java)

<!-- code: VectorTest.java -->
```java
import java.util.Iterator;
import java.util.Vector;

public class VectorTest {
    public static void main(String[] args) {
        Vector<String> v = new Vector<String>();
        v.add("aaa");
        v.addElement("bbb");
        v.addElement("ccc");
        System.out.println(v.capacity());                 // 현 용량 반환 (강의 코드의 system 은 System 의 오타)

        // 데이터 반복 처리 - 첫번째 방법
        System.out.println("데이터 반복 처리 - 첫번째 방법");
        for (int i = 0; i < v.size(); i++) {
            System.out.println("Index: " + i + " - Item: " + v.get(i));
        }

        // 데이터 반복 처리 - 두번째 방법 (강의 코드의 … 부분)
        System.out.println("데이터 반복 처리 - 두번째 방법");
        for (String str : v) {
            System.out.println("Item is: " + str);
        }

        // 데이터 반복 처리 - 세번째 방법
        System.out.println("데이터 반복 처리 - 세번째 방법");
        for (Iterator<String> it = v.iterator(); it.hasNext();) {
            System.out.println("데이터 : " + it.next());
        }

        for (int i = 0; i < 8; i++) v.add("x" + i);       // 💡 11개가 되면 용량이 10 → 20 (100% 증가)
        System.out.println("size : " + v.size() + ", capacity : " + v.capacity());
        v.removeAllElements();                            // 💡 모든 요소 제거
        System.out.println("removeAllElements 후 size : " + v.size() + ", capacity : " + v.capacity());
    }
}
```
<!-- /code -->

**실행 결과**

```text
10
데이터 반복 처리 - 첫번째 방법
Index: 0 - Item: aaa
Index: 1 - Item: bbb
Index: 2 - Item: ccc
데이터 반복 처리 - 두번째 방법
Item is: aaa
Item is: bbb
Item is: ccc
데이터 반복 처리 - 세번째 방법
데이터 : aaa
데이터 : bbb
데이터 : ccc
size : 11, capacity : 20
removeAllElements 후 size : 0, capacity : 20
```

- `capacity()`는 요소 개수(`size()`)가 아니라 **내부 배열의 크기**(용량)이다. 기본 용량은 10이고, 꽉 차면 **100%(2배)** 늘어난다. 11번째 요소를 넣는 순간 10 → 20이 되었다. ArrayList는 50%(1.5배) 늘어나고 `capacity()` 메소드가 없다.
- `addElement()`는 Vector에만 있는 옛날 메소드로 `add()`와 같다. `removeAllElements()`도 `clear()`와 같다. 요소를 지워도 용량은 줄지 않는다.

> ⚠ **주의:** 강의 코드의 `system.out.println(v.capacity());`는 `System`의 오타라서 컴파일 오류이다. 자바는 대소문자를 구분한다.

## [실습] Stack 예

`12-3 지네릭과 컬렉션3` · 📄 [`StackTest.java`](StackTest.java)

<!-- code: StackTest.java -->
```java
import java.util.Stack;

public class StackTest {
    public static void main(String[] args) {
        Stack<String> st = new Stack<String>();          // 강의 코드는 raw 타입 Stack + (String) 형변환
        st.push("사랑");
        String e = st.peek();                            // 최상위 요소 반환, 제거하지 않음
        if (st.empty())
            System.out.println(e + "가 peek된 후 스택이 비었습니다.");
        e = st.pop();                                    // 최상위 요소 반환하면서 제거
        if (st.empty())
            System.out.println(e + "가 pop된 후 스택이 비었습니다.");
        st.push("온유");
        st.push("충성");
        System.out.println(st.search("충성"));           // 최상위로부터의 위치 (1부터 시작)
        System.out.println(st.search("온유"));
        System.out.println(st.search("사랑"));           // 💡 없으면 -1
        System.out.println(st);                          // 💡 Vector 를 상속해서 [바닥, ..., 꼭대기] 순서로 출력
    }
}
```
<!-- /code -->

**실행 결과**

```text
사랑가 pop된 후 스택이 비었습니다.
1
2
-1
[온유, 충성]
```

- `peek()`는 꼭대기 요소를 **보기만** 하므로, peek 뒤에는 스택이 비지 않아 첫 번째 메시지가 출력되지 않는다. `pop()`은 꺼내면서 제거하므로 두 번째 메시지가 출력된다.
- `search()`는 꼭대기에서부터의 위치를 **1부터** 센다. "온유", "충성" 순서로 넣었으므로 꼭대기인 "충성"이 1, "온유"가 2이다. 없으면 −1이다.
- `java.util.Stack`은 `Vector`를 상속하므로 `toString()`이 `[바닥, …, 꼭대기]` 순서로 출력된다.
- 강의 코드는 `Stack st = new Stack();`(raw 타입)이라서 `(String) st.peek()`처럼 형변환이 필요하고 unchecked 경고가 난다. `Stack<String>`으로 쓰면 형변환이 필요 없다.

## [실습] PriorityQueue 실습

`12-4 지네릭과 컬렉션4` · 📄 [`PriorityQueueTest.java`](PriorityQueueTest.java)

강의 코드의 클래스 이름 `QueueTest`를 `PriorityQueueTest`로 바꾸었다.

<!-- code: PriorityQueueTest.java -->
```java
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Random;

public class PriorityQueueTest {
    public static void main(String[] args) {
        Queue<Integer> integerPriorityQueue = new PriorityQueue<Integer>(5);
        Random rand = new Random();
        for (int i = 0; i < 5; i++) {
            integerPriorityQueue.add(rand.nextInt(100));   // 강의 코드의 new Integer(...) 는 삭제 예정 API → 오토박싱
        }
        System.out.println("저장된 모습 : " + integerPriorityQueue);   // 💡 toString 은 정렬된 순서가 아니다
        for (int i = 0; i < 5; i++) {
            Integer in = integerPriorityQueue.poll();
            System.out.println("Processing Integer:" + in);
        }

        Queue<String> stringPriorityQueue = new PriorityQueue<String>(3);
        stringPriorityQueue.add("def");
        stringPriorityQueue.add("abc");
        stringPriorityQueue.add("fff");
        for (int i = 0; i < 3; i++) {
            String in = stringPriorityQueue.poll();
            System.out.println("Processing String:" + in);
        }

        System.out.println("빈 큐 poll() : " + stringPriorityQueue.poll());   // 💡 비었으면 null
        try {
            stringPriorityQueue.add(null);                                  // 💡 null 은 허용하지 않는다
        } catch (NullPointerException e) {
            System.out.println("add(null) → NullPointerException");
        }
    }
}
```
<!-- /code -->

**실행 결과** (정수는 난수라서 실행할 때마다 다르다)

```text
저장된 모습 : [27, 53, 80, 74, 55]
Processing Integer:27
Processing Integer:53
Processing Integer:55
Processing Integer:74
Processing Integer:80
Processing String:abc
Processing String:def
Processing String:fff
빈 큐 poll() : null
add(null) → NullPointerException
```

- PriorityQueue는 넣은 순서와 상관없이 **작은 값이 먼저** 나온다. 정수는 오름차순, 문자열은 알파벳순으로 `poll()`된다.
- `poll()`은 최우선 요소를 꺼내면서 제거하고, 큐가 비었으면 `null`을 돌려준다. `peek()`는 꺼내기만 하고 제거하지 않는다.
- PriorityQueue는 `null`이나 비교할 수 없는 요소를 허용하지 않는다.

> ⚠ **주의: 출력(`toString`)은 정렬된 순서가 아니다.** "저장된 모습"을 보면 `[27, 53, 80, 74, 55]`처럼 정렬되어 있지 않다. PriorityQueue는 내부적으로 **힙(heap)** 구조라서 "맨 앞이 가장 작다"는 것만 보장한다. 정렬된 순서로 보려면 위처럼 `poll()`로 하나씩 꺼내야 한다.

> 💡 **참고:** 강의 코드의 `new Integer(rand.nextInt(100))`은 Java 9부터 deprecated, Java 16부터 삭제 예정(for removal)이라 JDK 25에서 경고가 난다. `add(rand.nextInt(100))`처럼 쓰면 오토박싱된다(`Integer.valueOf()`와 같다).

## [실습] 객체 우선순위 지정하기

`12-4 지네릭과 컬렉션4` · 📄 [`CatPriorityTest.java`](CatPriorityTest.java)

강의 코드의 클래스 이름 `PriorityTest`를 `CatPriorityTest`로 바꾸었다.

<!-- code: CatPriorityTest.java -->
```java
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

public class CatPriorityTest {

    static class Cat implements Comparable<Cat> {        // 강의 코드는 raw 타입 Comparable + (Cat) 형변환
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }

        @Override
        public int compareTo(Cat o) {
            return size - o.size;                        // 작은 Cat 이 우선
        }
    }

    public static void main(String[] args) {
        Queue<Cat> catPriorityQueue = new PriorityQueue<Cat>(3);
        catPriorityQueue.add(new Cat(5));
        catPriorityQueue.add(new Cat(3));
        catPriorityQueue.add(new Cat(7));
        System.out.println("크기 순");
        for (int i = 0; i < 3; i++) {
            Cat in = catPriorityQueue.poll();
            System.out.println("Processing Cat:" + in);
        }

        final Comparator<Cat> idComparator = new Comparator<Cat>() {   // 익명 클래스 (10강)
            public int compare(Cat c1, Cat c2) {
                return c2.size - c1.size;                // 큰 Cat 이 우선
            }
        };

        Queue<Cat> catPriorityQueue2 = new PriorityQueue<Cat>(3, idComparator);
        catPriorityQueue2.add(new Cat(5));
        catPriorityQueue2.add(new Cat(3));
        catPriorityQueue2.add(new Cat(7));
        System.out.println();
        System.out.println("크기 역순");
        for (int i = 0; i < 3; i++) {
            Cat in = catPriorityQueue2.poll();
            System.out.println("Processing Cat:" + in);
        }

        Queue<Cat> q3 = new PriorityQueue<>((c1, c2) -> c2.size - c1.size);   // 💡 같은 Comparator 를 람다로
        q3.add(new Cat(5));
        q3.add(new Cat(3));
        q3.add(new Cat(7));
        System.out.println();
        System.out.println("람다 Comparator : " + q3.poll() + " " + q3.poll() + " " + q3.poll());
    }
}
```
<!-- /code -->

**실행 결과**

```text
크기 순
Processing Cat:3
Processing Cat:5
Processing Cat:7

크기 역순
Processing Cat:7
Processing Cat:5
Processing Cat:3

람다 Comparator : 7 5 3
```

- 사용자 정의 클래스를 PriorityQueue에 넣으려면 순서를 정하는 방법을 알려 줘야 한다. 방법은 두 가지이다.

  | 방법 | 쓰는 곳 | 이 파일 |
  |---|---|---|
  | `Comparable` 구현 | 클래스 안에 `compareTo()` (기본 순서) | `Cat`: `size - o.size` → 크기 순 |
  | `Comparator` 객체 | PriorityQueue 생성자에 넘김 (다른 순서) | `idComparator`: `c2.size - c1.size` → 크기 역순 |

- `compareTo()`, `compare()`는 **음수면 앞, 0이면 같음, 양수면 뒤**이다. `c1.size - c2.size`는 오름차순, `c2.size - c1.size`는 내림차순이 된다.
- `new Comparator<Cat>() { ... }`는 이름 없는 클래스를 그 자리에서 만드는 **익명 클래스**이다(10강). Java 8부터는 람다식 `(c1, c2) -> c2.size - c1.size`로 짧게 쓸 수 있다.

## [실습] LinkedList 사용하기

`12-4 지네릭과 컬렉션4` · 📄 [`LinkedListTest.java`](LinkedListTest.java)

강의 코드의 클래스 이름 `UserExceptionTest`를 `LinkedListTest`로 바꾸었다.

<!-- code: LinkedListTest.java -->
```java
import java.util.LinkedList;

public class LinkedListTest {
    public static void main(String[] args) {
        LinkedList<String> stack = new LinkedList<String>();
        stack.push("aaa");
        stack.push("bbb");
        System.out.println("Stack : " + stack);           // push 는 맨 앞에 넣는다 → [bbb, aaa]
        String s = stack.pop();                          // pop 은 맨 앞에서 꺼낸다
        System.out.println(s + "가(이) 팝업됨");
        System.out.println("Stack : " + stack);

        LinkedList<String> queue = new LinkedList<String>();
        queue.offer("ccc");                              // offer 는 맨 뒤에 넣는다
        queue.offer("ddd");
        System.out.println("Queue : " + queue);
        String ss = queue.poll();                        // poll 은 맨 앞에서 꺼낸다
        System.out.println(ss + "가(이) 반환 및 제거됨");
        System.out.println("Queue : " + queue);

        LinkedList<String> list = new LinkedList<String>();
        list.add("eee");
        list.add("fff");
        list.add(0, "ggg");
        System.out.println("List : " + list);
        String sss = list.remove(1);
        System.out.println(sss + "가(이) 제거됨");
        String t = list.get(1);
        System.out.println("인덱스 1 위치의 값은 " + t);
        System.out.println("List : " + list);

        list.addLast("hhh");                             // 💡 슬라이드 메소드 확인
        list.addFirst("iii");
        System.out.println("addFirst/addLast 후 : " + list + ", getLast() : " + list.getLast()
                + ", peek() : " + list.peek());
    }
}
```
<!-- /code -->

**실행 결과**

```text
Stack : [bbb, aaa]
bbb가(이) 팝업됨
Stack : [aaa]
Queue : [ccc, ddd]
ccc가(이) 반환 및 제거됨
Queue : [ddd]
List : [ggg, eee, fff]
eee가(이) 제거됨
인덱스 1 위치의 값은 fff
List : [ggg, fff]
addFirst/addLast 후 : [iii, ggg, fff, hhh], getLast() : hhh, peek() : iii
```

| 쓰임 | 넣기 | 꺼내기 | 위치 |
|---|---|---|---|
| 스택(LIFO) | `push(x)` | `pop()` | 둘 다 **맨 앞** |
| 큐(FIFO) | `offer(x)` | `poll()` | 맨 뒤에 넣고 맨 앞에서 꺼냄 |

> ⚠ **주의: `push()`와 `pop()`은 맨 앞에서 일어난다.** 강의 슬라이드에는 `push`가 "리스트의 마지막에 추가", `pop`이 "마지막 데이터 제거"라고 되어 있지만 실제로는 반대이다. `push(x)`는 `addFirst(x)`, `pop()`은 `removeFirst()`와 같다. 실행 결과에서 "aaa", "bbb" 순서로 push하면 `[bbb, aaa]`가 되고, pop하면 맨 앞의 "bbb"가 나오는 것으로 확인할 수 있다. 넣고 꺼내는 쪽이 같으니 스택(LIFO)으로 동작하는 것은 맞다.

- `list.add(0, "ggg")`로 맨 앞에 넣어 `[ggg, eee, fff]`가 되고, `remove(1)`은 인덱스 1의 "eee"를 지우면서 반환한다. 그 뒤 `get(1)`은 "fff"이다.

## Map 기본 사용과 HashMap 키

`12-5 지네릭과 컬렉션5` · 📄 [`HashMapTest.java`](HashMapTest.java)

강의의 요소 추가 · 반복 · 제거 예(슬라이드 4 \~ 6)와 [실습] "사용자 정의 클래스 객체를 HashMap 키로 사용"(슬라이드 7 \~ 10)을 한 파일에 모았다. 재정의한 Cat은 `HashCat`으로 이름을 바꾸었다.

<!-- code: HashMapTest.java -->
```java
import java.util.HashMap;
import java.util.Iterator;

public class HashMapTest {

    static class Cat {                                   // hashCode(), equals() 가 없는 Cat (우선순위 큐의 Cat)
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
    }

    static class HashCat {                               // hashCode(), equals() 를 재정의한 Cat
        int size;
        public HashCat(int s) { size = s; }
        public String toString() { return size + ""; }
        public int hashCode() { return size % 100; }
        public boolean equals(Object ob) {
            HashCat other = (HashCat) ob;
            return other.size == this.size ? true : false;
        }
    }

    public static void main(String[] args) {
        System.out.println("---- (1) 요소 추가 · 접근 · 반복 · 제거 ----");
        HashMap<String, String> mapH = new HashMap<String, String>();
        mapH.put("키1", "값1");
        mapH.put("키2", "값2");
        mapH.put("키3", "값3");
        String e1 = mapH.get("키1");                      // 저장된 값 조회 (지네릭이라 형변환 필요 없음)
        System.out.println("키1 → " + e1);
        mapH.put("키1", "값4");                           // 같은 키 → 값을 덮어쓴다
        System.out.println("키1 → " + mapH.get("키1"));

        Iterator<String> iterator = mapH.keySet().iterator();   // 키 iterator 얻기
        while (iterator.hasNext()) {
            String key = iterator.next();
            String value = mapH.get(key);                // 강의 코드의 mapA 는 mapH 의 오타
            System.out.println(key + " = " + value);
        }
        mapH.remove("키2");                               // 키로 제거
        System.out.println("remove(\"키2\") 후 : " + mapH);

        System.out.println("---- (2) hashCode · equals 가 없는 Cat 을 키로 ----");
        HashMap<Cat, String> map1 = new HashMap<Cat, String>();
        map1.put(new Cat(50), "1");
        map1.put(new Cat(30), "2");
        map1.put(new Cat(20), "3");
        map1.put(new Cat(60), "4");
        map1.put(new Cat(60), "4");                      // 내용은 같지만 다른 객체 → 따로 추가됨
        System.out.println("size : " + map1.size());

        System.out.println("---- (3) hashCode · equals 를 재정의한 Cat 을 키로 ----");
        HashMap<HashCat, String> map2 = new HashMap<HashCat, String>();
        map2.put(new HashCat(50), "1");
        map2.put(new HashCat(30), "2");
        map2.put(new HashCat(20), "3");
        map2.put(new HashCat(60), "4");
        map2.put(new HashCat(60), "4");                  // 내용이 같은 객체 → 한 번만 저장
        for (HashCat s : map2.keySet()) {
            System.out.println(map2.get(s));
        }
        System.out.println("size : " + map2.size());
    }
}
```
<!-- /code -->

**실행 결과**

```text
---- (1) 요소 추가 · 접근 · 반복 · 제거 ----
키1 → 값1
키1 → 값4
키1 = 값4
키3 = 값3
키2 = 값2
remove("키2") 후 : {키1=값4, 키3=값3}
---- (2) hashCode · equals 가 없는 Cat 을 키로 ----
size : 5
---- (3) hashCode · equals 를 재정의한 Cat 을 키로 ----
1
3
4
2
size : 4
```

- `put(키, 값)`으로 넣고 `get(키)`로 꺼낸다. 같은 키로 다시 `put()`하면 새로 추가되지 않고 **값을 덮어쓴다**(값1 → 값4).
- 반복은 `keySet()`으로 키 집합을 얻어서, 키마다 `get()`으로 값을 찾는다. HashMap은 순서를 보장하지 않아서 키1, 키3, 키2 순서로 나왔다.
- (2) hashCode · equals가 없는 Cat은 `new Cat(60)`을 두 번 넣으면 **다른 키**로 보고 둘 다 저장한다(size 5). (3)처럼 재정의하면 내용이 같은 키는 한 번만 저장된다(size 4).
- (3)의 출력 순서 `1 3 4 2`는 키의 해시값 `size % 100`(50, 30, 20, 60)으로 정해진 칸 순서이다. 기본 16칸에서 50 → 2번, 20 → 4번, 60 → 12번, 30 → 14번 칸이라서 값 "1"(50), "3"(20), "4"(60), "2"(30) 순서이다.

> ⚠ **주의: 강의 코드의 raw 타입 `HashMap`** — `HashMap mapH = new HashMap();`처럼 타입을 쓰지 않으면 `get()`이 `Object`를 돌려주므로 `(String) mapH.get("키1")`처럼 형변환해야 하고, 반복할 때도 `Object key`로 받아야 한다. 여기서는 `HashMap<String, String>`으로 썼다. 반복 예의 `mapA.get(key)`는 `mapH`의 오타이다.

## TreeMap

`12-5 지네릭과 컬렉션5` · 📄 [`TreeMapTest.java`](TreeMapTest.java)

<!-- code: TreeMapTest.java -->
```java
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class TreeMapTest {

    static class Cat implements Comparable<Cat> {        // TreeMap 의 키는 순서를 정할 수 있어야 한다
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
        @Override
        public int compareTo(Cat o) { return size - o.size; }
    }

    public static void main(String[] args) {
        Map<String, String> mapT = new TreeMap<String, String>();   // 강의 코드는 raw 타입 Map → for (String s : ...) 가 컴파일 오류
        mapT.put("c", "3");
        mapT.put("a", "1");
        mapT.put("d", "4");
        mapT.put("b", "2");
        for (String s : mapT.keySet()) {
            System.out.println(s);                       // 넣은 순서와 상관없이 a b c d
        }

        TreeMap<Cat, String> trmap = new TreeMap<Cat, String>();
        trmap.put(new Cat(50), "Fat");
        trmap.put(new Cat(30), "Normal");
        trmap.put(new Cat(20), "Slim");
        trmap.put(new Cat(60), "Big");
        Set<Cat> ks = trmap.keySet();
        for (Cat key : ks) {
            System.out.println(key + " ==> " + trmap.get(key));
        }
        System.out.println("firstKey : " + trmap.firstKey() + ", lastKey : " + trmap.lastKey());   // 💡 정렬된 Map 의 메소드
    }
}
```
<!-- /code -->

**실행 결과**

```text
a
b
c
d
20 ==> Slim
30 ==> Normal
50 ==> Fat
60 ==> Big
firstKey : 20, lastKey : 60
```

- TreeMap은 내부적으로 레드-블랙 트리로 구현되어 **키의 순서대로** 저장한다. "c", "a", "d", "b" 순서로 넣어도 a b c d로 나온다.
- 키로 사용자 정의 클래스를 쓰려면 `Comparable`을 구현하거나 `Comparator`를 넘겨야 한다. 12-4의 Comparable Cat을 키로 쓰면 크기 순서(20, 30, 50, 60)로 저장된다. Comparable이 아닌 Cat을 키로 넣으면 TreeSet과 마찬가지로 `ClassCastException`이 난다.

> ⚠ **주의: 강의 코드는 컴파일 오류이다.** `Map mapT = new TreeMap();`처럼 raw 타입으로 선언하면 `keySet()`이 `Set`(요소는 `Object`)을 돌려주므로 `for (String s : mapT.keySet())`에서 `incompatible types: Object cannot be converted to String` 오류가 난다. `Map<String, String>`으로 타입을 지정하거나 `for (Object s : ...)`로 받아야 한다. LinkedHashMap 예도 같다.

## LinkedHashMap

`12-5 지네릭과 컬렉션5` · 📄 [`LinkedHashMapTest.java`](LinkedHashMapTest.java)

<!-- code: LinkedHashMapTest.java -->
```java
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class LinkedHashMapTest {

    static class Cat {
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
        public int hashCode() { return size % 100; }
        public boolean equals(Object ob) {
            return ob instanceof Cat other && other.size == this.size;
        }
    }

    public static void main(String[] args) {
        Map<String, String> mapL = new LinkedHashMap<String, String>();
        mapL.put("c", "3");
        mapL.put("a", "1");
        mapL.put("d", "4");
        mapL.put("b", "2");
        for (String s : mapL.keySet()) {
            System.out.println(s);                       // 넣은 순서대로 c a d b
        }

        LinkedHashMap<Cat, String> lhmap = new LinkedHashMap<Cat, String>();
        lhmap.put(new Cat(50), "Fat");
        lhmap.put(new Cat(30), "Normal");
        lhmap.put(new Cat(20), "Slim");
        lhmap.put(new Cat(60), "Big");
        Set<Cat> ks = lhmap.keySet();
        for (Cat key : ks) {
            System.out.println(key + " ==> " + lhmap.get(key));
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
c
a
d
b
50 ==> Fat
30 ==> Normal
20 ==> Slim
60 ==> Big
```

- LinkedHashMap은 HashMap에 **연결 리스트를 더해** 추가한 순서를 기억한다. 반복하면 넣은 순서(c a d b, 50 30 20 60) 그대로 나온다.
- 키 검색은 HashMap과 같은 해시 방식이라서 Cat 키에 `hashCode()`, `equals()`를 재정의했다. `equals()`의 `ob instanceof Cat other`는 검사와 형변환을 한 번에 하는 패턴 매칭(Java 16 이상)이다.

[🏠 12주차 학습 가이드](../../README.md)

---

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../12-1-generic-classes-methods-wildcards.md) · **[💻 예제 코드](README.md)** · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/collections1/README.md) · [📮 과제](../../4-assignment/collections1/README.md)

[◀ 12-5. 지네릭과 컬렉션 5: Map 관련 클래스 (HashMap · TreeMap · LinkedHashMap)](../12-5-map-hashmap-treemap-linkedhashmap.md) · 다음: [12주차 퀴즈 ▶](../../2-quiz/README.md)
