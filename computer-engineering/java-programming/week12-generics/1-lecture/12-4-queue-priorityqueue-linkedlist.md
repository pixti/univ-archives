# 12-4. 지네릭과 컬렉션 4: Queue 관련 클래스 (PriorityQueue · LinkedList)

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12-3. 지네릭과 컬렉션 3: List 인터페이스와 관련 클래스 (ArrayList · Vector · Stack)](12-3-list-arraylist-vector-stack.md) · 다음: [12-5. 지네릭과 컬렉션 5: Map 관련 클래스 (HashMap · TreeMap · LinkedHashMap) ▶](12-5-map-hashmap-treemap-linkedhashmap.md)

> 관련 코드: [`code/PriorityQueueTest.java`](code/PriorityQueueTest.java), [`code/CatPriorityTest.java`](code/CatPriorityTest.java), [`code/LinkedListTest.java`](code/LinkedListTest.java), [`2-quiz/GenericCollectionQuiz.java`](../2-quiz/GenericCollectionQuiz.java)

**목차**

1. Queue 관련 클래스
2. [실습] PriorityQueue 실습
3. [실습] 객체 우선순위 지정하기 (Comparable · Comparator)
4. LinkedList
5. [실습] LinkedList 사용하기

---

## 1. Queue 관련 클래스

`Queue` 인터페이스를 구현한 클래스들은 기본적으로 요소들을 **FIFO**(First In First Out, 선입선출) 방식으로 처리할 수 있는 기능을 제공한다. 줄을 서서 먼저 온 사람이 먼저 나가는 것과 같다.

- 대표적으로 `LinkedList`와 `PriorityQueue`가 있다.
- `PriorityQueue`는 **우선순위가 높은 요소들을 먼저** 처리해야 하는 경우 자주 사용되는 컬렉션이다. 들어온 순서가 아니라 우선순위 순서로 나간다.

```mermaid
flowchart LR
    subgraph FIFO["LinkedList (FIFO)"]
        direction LR
        a1["넣은 순서<br/>30 → 10 → 20"] --> a2["poll() 순서<br/>30 → 10 → 20"]
    end
    subgraph PQ["PriorityQueue (우선순위)"]
        direction LR
        b1["넣은 순서<br/>30 → 10 → 20"] --> b2["poll() 순서<br/>10 → 20 → 30<br/>(작은 값이 먼저)"]
    end
```

```java
Queue<String> queue = new PriorityQueue<String>();
queue.add("aaa");        // 큐에 요소 추가. 내부에서 offer 메소드를 사용하여 구현됨 (Collection 인터페이스에서 상속)
queue.offer("bbb");      // 큐에 요소 추가. PriorityQueue 클래스 내에서는 add와 차이 없음 (Queue 인터페이스에서 상속)
queue.clear();           // 모든 요소 제거
queue.contains("aaa");   // 주어진 요소가 큐에 있는지 여부를 알려 줌
queue.peek();            // 최우선 순위 요소를 반환. 단, 반환 요소는 큐에서 제거되지 않음
queue.poll();            // 최우선 순위 요소를 반환. 단, 반환 요소는 큐에서 제거
queue.remove("aaa");     // 주어진 요소를 큐에서 제거하고 존재 여부를 반환
```

| 작업 | 실패하면 예외 | 실패하면 특수값 반환 |
|---|---|---|
| 추가 | `add(x)` | `offer(x)` → `false` |
| 꺼내고 삭제 | `remove()` | `poll()` → `null` |
| 보기만 | `element()` | `peek()` → `null` |

- 비어 있는 큐에서 `poll()`, `peek()`는 `null`을 돌려주지만, `remove()`, `element()`는 `NoSuchElementException`을 던진다. 크기 제한이 있는 큐에서는 꽉 찼을 때 `add()`는 예외, `offer()`는 `false`이다. PriorityQueue는 크기 제한이 없어서 둘의 차이가 없다.

---

## 2. [실습] PriorityQueue 실습

```java
public class QueueTest {
    public static void main(String[] args) {
        Queue<Integer> integerPriorityQueue = new PriorityQueue<Integer>(5);
        Random rand = new Random();
        for (int i = 0; i < 5; i++) {
            integerPriorityQueue.add(new Integer(rand.nextInt(100)));
        }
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
    }
}
```

```
Processing Integer:27       ← 난수라서 실행할 때마다 다르다
Processing Integer:53
Processing Integer:55
Processing Integer:74
Processing Integer:80
Processing String:abc
Processing String:def
Processing String:fff
```

→ [`code/PriorityQueueTest.java`](code/PriorityQueueTest.java)

- 요소들이 우선순위에 맞추어(**작은 값이 더 우선순위가 높게**) 처리된다. 정수는 오름차순, 문자열은 알파벳순으로 먼저 처리된다.
- `new PriorityQueue<Integer>(5)`의 5는 **초기 용량**이다. 최대 크기가 아니라서 5개보다 많이 넣어도 된다.
- PriorityQueue는 **null 값이나 비교 불가능한 요소를 허용하지 않는다.** `add(null)`은 `NullPointerException`이다.

> ⚠ **주의: 출력(`toString`)이나 for-each 순서는 정렬 순서가 아니다** — `System.out.println(integerPriorityQueue)`로 출력하면 `[27, 53, 80, 74, 55]`처럼 정렬되지 않은 모습이 나온다. PriorityQueue는 내부적으로 **힙(heap)** 이라는 트리 구조를 써서 "맨 앞(루트)이 가장 작다"는 것만 보장하기 때문이다. 우선순위 순서로 처리하려면 위 코드처럼 `poll()`로 하나씩 꺼내야 한다. `poll()`은 O(log n), `peek()`는 O(1)이다.

> 💡 **참고:** 강의 코드의 `new Integer(...)`는 Java 9부터 deprecated, Java 16부터 삭제 예정(for removal)이다. JDK 25에서는 `warning: [removal] Integer(int) in Integer has been deprecated and marked for removal` 경고가 난다. `add(rand.nextInt(100))`처럼 쓰면 자동으로 박싱된다(`Integer.valueOf()`).

---

## 3. [실습] 객체 우선순위 지정하기 (Comparable · Comparator)

사용자 정의 클래스 객체를 PriorityQueue에 저장할 경우, 객체 간의 순서를 정할 수 있도록 **`Comparable` 인터페이스를 구현**하거나 **`Comparator` 인터페이스를 구현한 객체를 제공**해야 한다. 12-2의 TreeSet과 같은 이유이다.

### 방법 1: `Comparable` 구현 (클래스의 기본 순서)

```java
class Cat implements Comparable {
    int size;
    public Cat(int s) { size = s; }
    public String toString() { return size + ""; }
    @Override
    public int compareTo(Object o) {
        return size - ((Cat) o).size;
    }
}
```

### 방법 2: `Comparator` 객체 제공 (원하는 순서)

```java
final Comparator<Cat> idComparator = new Comparator<Cat>() {
    public int compare(Cat c1, Cat c2) {
        return c1.size - c2.size;
    }
};
Queue<Cat> catPriorityQueue = new PriorityQueue<Cat>(3, idComparator);
catPriorityQueue.add(new Cat(5));
catPriorityQueue.add(new Cat(3));
catPriorityQueue.add(new Cat(7));
for (int i = 0; i < 3; i++) {
    Cat in = catPriorityQueue.poll();
    System.out.println("Processing Cat:" + in);
}
```

### [실습] 두 방법을 함께

```java
public class PriorityTest {
    public static void main(String[] args) {
        Queue<Cat> catPriorityQueue = new PriorityQueue<Cat>(3);   // Comparable 사용
        catPriorityQueue.add(new Cat(5));
        catPriorityQueue.add(new Cat(3));
        catPriorityQueue.add(new Cat(7));
        System.out.println("크기 순");
        for (int i = 0; i < 3; i++) {
            Cat in = catPriorityQueue.poll();
            System.out.println("Processing Cat:" + in);
        }
        final Comparator<Cat> idComparator = new Comparator<Cat>() {
            public int compare(Cat c1, Cat c2) {
                return c2.size - c1.size;                           // 큰 것이 우선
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
    }
}
```

```
크기 순
Processing Cat:3
Processing Cat:5
Processing Cat:7

크기 역순
Processing Cat:7
Processing Cat:5
Processing Cat:3
```

→ [`code/CatPriorityTest.java`](code/CatPriorityTest.java)

| 구분 | `Comparable<T>` | `Comparator<T>` |
|---|---|---|
| 패키지 | `java.lang` | `java.util` |
| 메소드 | `int compareTo(T o)` | `int compare(T o1, T o2)` |
| 구현 위치 | 비교할 클래스 **안** | 클래스 **밖**의 별도 객체 |
| 쓰는 법 | `new PriorityQueue<Cat>()` | `new PriorityQueue<Cat>(용량, comparator)` |
| 용도 | 그 클래스의 기본 순서(자연 순서) | 기본 순서와 다른 순서, 또는 Comparable이 아닌 클래스 |

- 반환값의 규칙은 같다. **음수면 앞(우선), 0이면 같음, 양수면 뒤**이다. `c1.size - c2.size`는 작은 것이 우선(오름차순), `c2.size - c1.size`는 큰 것이 우선(내림차순)이다.
- Comparator를 넘기면 Comparable보다 **Comparator가 우선**한다. 그래서 같은 Cat으로 크기 순과 크기 역순을 모두 만들 수 있다.

> 💡 **참고:** 강의 코드의 `implements Comparable`은 raw 타입이라 `(Cat) o` 형변환이 필요하다. `implements Comparable<Cat>`으로 쓰면 `compareTo(Cat o)`로 형변환 없이 쓸 수 있다. `compareTo()`의 반환값 규칙, TreeSet이 호출하는 순서, 자주 틀리는 컴파일 오류는 → [12-2 7절](12-2-collections-iterator-set.md#comparable-인터페이스와-compareto-자세히)

### `Comparator` 인터페이스와 `compare()` 자세히

`Comparator`는 **두 객체를 받아서 순서를 정해 주는 "심판" 객체**의 규칙이다. `Comparable`이 "나는 이렇게 비교된다"고 클래스 **스스로** 정하는 것이라면, `Comparator`는 클래스 **밖에서** 비교 기준을 따로 만들어 넘겨 주는 것이다.

```java
package java.util;                  // ⚠ java.util → import java.util.Comparator; 필요

public interface Comparator<T> {
    int compare(T o1, T o2);        // o1과 o2를 비교한 결과를 int로 돌려준다
}
```

| 반환값 | 뜻 | 우선순위 / 정렬 |
|---|---|---|
| 음수 | o1 < o2 | o1이 **앞** (먼저 나옴) |
| 0 | o1 = o2 | 같은 것 |
| 양수 | o1 > o2 | o1이 **뒤** |

`compareTo(o)`와 규칙이 똑같다. **`this` 자리가 `o1`, `o` 자리가 `o2`**로 바뀌었을 뿐이다.

**강의 코드 한 줄씩 보기**

```java
final Comparator<Cat> idComparator = new Comparator<Cat>() {
    public int compare(Cat c1, Cat c2) {
        return c2.size - c1.size;
    }
};
Queue<Cat> catPriorityQueue2 = new PriorityQueue<Cat>(3, idComparator);
```

| 코드 | 뜻 |
|---|---|
| `final Comparator<Cat> idComparator` | `Comparator<Cat>` 타입의 변수이다. `final`은 다른 Comparator를 다시 대입하지 못하게 막을 뿐이라 없어도 동작한다 |
| `= new Comparator<Cat>() {` | 인터페이스는 `new`로 객체를 만들 수 없으므로, **이름 없는 클래스를 그 자리에서 정의하면서 객체를 만든다**(익명 클래스, [10-3](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#2-익명-내부-클래스)) |
| `public int compare(Cat c1, Cat c2)` | 매개변수가 **2개**이다. `<Cat>`을 붙였으므로 `Object`가 아니라 `Cat`으로 받고, 형변환이 필요 없다 |
| `return c2.size - c1.size;` | c1이 크면 음수 → c1이 앞 → **큰 것이 우선**(내림차순) |
| `};` | 변수에 대입하는 문장의 끝이라 **세미콜론**이 필요하다 |
| `new PriorityQueue<Cat>(3, idComparator)` | 초기 용량 3, 비교 기준 `idComparator`인 PriorityQueue를 만든다 |

**PriorityQueue가 `compare()`를 부르는 모습** — `compare()` 안에 출력문을 넣어 실행해 보면 다음과 같다(JDK 25, `c2.size - c1.size`).

```text
add(new Cat(5))     (비교 없음, 첫 원소)
add(new Cat(3))     compare(3, 5) =  2    → 양수 → 3이 뒤 → 맨 앞은 그대로 5
add(new Cat(7))     compare(7, 5) = -2    → 음수 → 7이 앞 → 7이 맨 앞으로
poll()              7
```

- TreeSet의 `compareTo()`처럼 `compare()`도 우리가 직접 부르지 않고 **PriorityQueue가 `add()`, `poll()`할 때 알아서 호출**한다.
- 새로 넣는 원소가 `c1`, 비교 대상(부모 노드)이 `c2`로 들어온다.

**Comparator를 정의하는 세 가지 방법** — 모두 같은 "크기 역순" 기준이다.

```java
// ① 이름 있는 클래스로 정의 : 여러 곳에서 다시 쓸 때
class CatSizeDesc implements Comparator<Cat> {
    @Override
    public int compare(Cat c1, Cat c2) {
        return c2.size - c1.size;
    }
}
Queue<Cat> q1 = new PriorityQueue<Cat>(3, new CatSizeDesc());   // 객체를 만들어서 넘긴다

// ② 익명 클래스 (강의 코드) : 한 번만 쓸 때
Queue<Cat> q2 = new PriorityQueue<Cat>(3, new Comparator<Cat>() {
    public int compare(Cat c1, Cat c2) {
        return c2.size - c1.size;
    }
});

// ③ 람다식 (Java 8 이후) : compare() 하나뿐인 인터페이스라서 가능
Queue<Cat> q3 = new PriorityQueue<Cat>(3, (c1, c2) -> c2.size - c1.size);
```

- ①은 `class 이름 implements Comparator<Cat>`으로 **클래스를 정의**하고, 넘길 때는 `new CatSizeDesc()`처럼 **객체를 만들어서** 넘긴다. 클래스 이름(`CatSizeDesc`)만 넘기면 안 된다.
- ②는 ①의 클래스 정의와 객체 생성을 한 번에 한 것이다. 그래서 ①의 `class CatSizeDesc implements` 부분이 `new`로 바뀌었다.
- ③은 ②에서 바뀌지 않는 부분(`new Comparator<Cat>()`, `public int compare`)을 지우고 매개변수와 반환값만 남긴 것이다. `Comparator.comparingInt(c -> c.size)`(오름차순)처럼 쓸 수도 있다.
- 세 방법 모두 실행 결과는 `7 5 3`이다.

**Comparator는 PriorityQueue 말고도 쓴다**

```java
TreeSet<Cat> set = new TreeSet<Cat>(new CatSizeDesc());   // Cat이 Comparable이 아니어도 된다
// 1, 3, 2, 3 순서로 add → [3, 2, 1] (두 번째 3은 compare()가 0이라 추가 안 됨)

Collections.sort(list, new CatSizeDesc());               // list가 [2, 9, 4]이면 → [9, 4, 2]
```

TreeSet, TreeMap(12-5), `Collections.sort()`(실습 collections1 (g))도 생성자나 인자로 Comparator를 받는다. 이때도 `compare()`가 0이면 TreeSet은 같은 원소로 본다.

**오름차순 · 내림차순 한눈에 보기**

| 원하는 순서 | Comparable (`compareTo(Cat o)`) | Comparator (`compare(Cat c1, Cat c2)`) |
|---|---|---|
| 오름차순 (작은 것 먼저) | `return this.size - o.size;` | `return c1.size - c2.size;` |
| 내림차순 (큰 것 먼저) | `return o.size - this.size;` | `return c2.size - c1.size;` |
| 오버플로 걱정 없는 버전 | `return Integer.compare(this.size, o.size);` | `return Integer.compare(c1.size, c2.size);` |

> ⚠ **주의: 자주 틀리는 `Comparator` 컴파일 오류** — 모두 JDK 25로 컴파일해서 확인했다.
>
> | 잘못 쓴 코드 | 컴파일 오류 | 이유 |
> |---|---|---|
> | `public int compare(Cat c1)` (매개변수 1개) | `does not override abstract method compare(Cat,Cat) in Comparator` | `compare()`는 매개변수가 **2개**이다. 1개인 것은 `compareTo()` |
> | `public int compareTo(Cat c1, Cat c2)` | `does not override abstract method compare(Cat,Cat) in Comparator` | Comparator의 메소드 이름은 `compare`이다 |
> | `int compare(Cat c1, Cat c2)` (`public` 빠짐) | `attempting to assign weaker access privileges; was public` | 인터페이스 메소드를 재정의할 때는 `public`을 붙인다 |
> | 익명 클래스 끝 `}` 뒤에 `;` 빠짐 | `';' expected` | `Comparator<Cat> x = new Comparator<Cat>() { ... };`는 대입문이다 |
> | `import java.util.Comparator;` 빠짐 | `cannot find symbol: class Comparator` | `Comparable`은 `java.lang`이라 import가 필요 없지만 `Comparator`는 `java.util`이다 |

> ★ 실습 collections2의 PriorityQueue 문제(이벤트를 시작 시간 순서로 처리)도 같은 방식으로 `Comparator`를 쓴다. → [실습 collections2](../3-practice/collections2/README.md)

---

## 4. LinkedList

`LinkedList`는 **`List` 인터페이스와 `Queue` 인터페이스를 모두 구현**한 자료구조로, **연결 리스트** 형태로 자료를 저장한다. 각 요소(노드)가 앞뒤 요소의 위치(주소)를 기억해서 사슬처럼 연결되어 있다.

![LinkedList의 노드 구조](images/linkedlist-nodes.svg)

- 데이터가 많은 경우 **검색 시 처음 자료부터 순차적으로** 찾아가기 때문에 성능이 저하되는 단점이 있다. `get(i)`가 O(n)이다.
- 반면 데이터의 **추가, 삭제는 위치 정보의 수정만으로** 가능하여 추가, 삭제의 처리가 빠르다는 장점이 있다. 특히 맨 앞, 맨 뒤의 추가·삭제는 O(1)이다.

| 작업 | ArrayList | LinkedList |
|---|---|---|
| `get(i)` 인덱스 접근 | **O(1)** | O(n) |
| 맨 앞 삽입·삭제 | O(n) (뒤 요소를 모두 옮김) | **O(1)** |
| 맨 뒤 삽입 | O(1) (가끔 배열 확장) | **O(1)** |
| 메모리 | 적음 | 노드마다 앞뒤 주소를 저장해서 많음 |

```java
LinkedList<String> list = new LinkedList<String>();   // 생성
list.addFirst("aaa");    // 리스트 제일 앞에 추가
list.addLast("ccc");     // 리스트 끝에 추가
list.getLast();          // 마지막 위치의 데이터 반환
list.offer("ddd");       // 마지막 원소로 추가
list.peek();             // 리스트의 첫 번째 데이터 반환 (제거하지는 않음)
list.poll();             // 리스트의 첫 번째 데이터 제거 및 반환
list.push("eee");        // 리스트의 맨 앞에 추가      ⚠ 슬라이드에는 "마지막에 추가"
list.pop();              // 리스트의 첫 번째 데이터 제거 및 반환  ⚠ 슬라이드에는 "마지막 데이터"
```

> ⚠ **주의: `push()`와 `pop()`은 맨 앞에서 일어난다** — 강의 슬라이드에는 `push`가 "리스트의 마지막에 추가", `pop`이 "리스트의 마지막 데이터 제거 및 반환"이라고 되어 있지만, 실제로는 **맨 앞**이다. `push(x)`는 `addFirst(x)`, `pop()`은 `removeFirst()`와 같다(자바 API 문서). 넣는 곳과 꺼내는 곳이 같아서 스택(LIFO)으로 동작하는 것은 맞다. 5절의 실행 결과 `Stack : [bbb, aaa]`(aaa, bbb 순서로 push)로 확인할 수 있다.

### 스택(LIFO)처럼 사용

```java
LinkedList<String> stack = new LinkedList<String>();
stack.push("aaa");
stack.push("bbb");
String s = stack.pop();     // "bbb" (나중에 넣은 것이 먼저)
```

### 큐(FIFO)처럼 사용

```java
LinkedList<String> queue = new LinkedList<String>();
queue.offer("aaa");         // 맨 뒤에 추가
queue.offer("bbb");
String s = queue.poll();    // "aaa" (먼저 넣은 것이 먼저)
```

### 임의의 위치에 데이터를 저장하거나 제거

```java
LinkedList<String> list = new LinkedList<String>();
list.add("aaa");
list.add("bbb");
list.add(0, "ccc");          // [ccc, aaa, bbb]
String s = list.remove(1);   // "aaa" 제거 → [ccc, bbb]
String t = list.get(1);      // "bbb"
```

| 쓰임 | 넣기 | 꺼내기 | 보기 |
|---|---|---|---|
| 스택 (LIFO) | `push(x)` = `addFirst(x)` | `pop()` = `removeFirst()` | `peek()` = `peekFirst()` |
| 큐 (FIFO) | `offer(x)` = `offerLast(x)` | `poll()` = `pollFirst()` | `peek()` = `peekFirst()` |

> 💡 **참고: LinkedList에서는 인덱스 for문을 피한다** — `for (int i = 0; i < list.size(); i++) list.get(i)`는 `get(i)`마다 처음(또는 끝)부터 노드를 따라가므로 전체가 O(n²)이 된다. LinkedList는 for-each나 Iterator로 순회한다. 퀴즈 4번에서 `LinkedList<Employee>`를 for-each로 도는 이유이다. → [퀴즈](../2-quiz/README.md)

---

## 5. [실습] LinkedList 사용하기

```java
import java.util.*;
public class UserExceptionTest {            // ⚠ 11강 코드의 이름이 그대로 남은 것 → LinkedListTest
    public static void main(String[] args) {
        LinkedList<String> stack = new LinkedList<String>();
        stack.push("aaa");
        stack.push("bbb");
        System.out.println("Stack : " + stack);
        String s = stack.pop();
        System.out.println(s + "가(이) 팝업됨");
        System.out.println("Stack : " + stack);
        LinkedList<String> queue = new LinkedList<String>();
        queue.offer("ccc");
        queue.offer("ddd");
        System.out.println("Queue : " + queue);
        String ss = queue.poll();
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
    }
}
```

```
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
```

→ [`code/LinkedListTest.java`](code/LinkedListTest.java)

- 스택: "aaa", "bbb" 순서로 push하면 맨 앞에 차례로 들어가서 `[bbb, aaa]`가 된다. pop은 맨 앞의 "bbb"를 꺼낸다. 나중에 넣은 것이 먼저 나온다(LIFO).
- 큐: "ccc", "ddd" 순서로 offer하면 맨 뒤에 차례로 들어가서 `[ccc, ddd]`가 된다. poll은 맨 앞의 "ccc"를 꺼낸다. 먼저 넣은 것이 먼저 나온다(FIFO).
- 리스트: `add(0, "ggg")`로 맨 앞에 끼워 넣어 `[ggg, eee, fff]`, `remove(1)`로 "eee"를 지우면 `[ggg, fff]`가 되고 `get(1)`은 "fff"이다.

> ★ 과제 collections2 1번(LinkedList 과제 (a) \~ (e))과 4번(학생 정보 관리)이 LinkedList 문제이다. → [과제 collections2](../4-assignment/collections2/README.md)

---

## 더 알아보기: 스택 · 큐 · 덱과 우선순위 큐

![스택(LIFO)과 큐(FIFO)](images/stack-vs-queue.svg)

| 자료구조 | 규칙 | 넣기 | 꺼내기 | 보기 | 쓰는 곳 |
|---|---|---|---|---|---|
| 스택 | LIFO (나중에 넣은 것 먼저) | `push` | `pop` | `peek` | 되돌리기, 괄호 검사, 함수 호출 |
| 큐 | FIFO (먼저 넣은 것 먼저) | `offer` | `poll` | `peek` | 대기열, 순서대로 처리 |
| 덱 (Deque) | 양쪽 끝에서 넣고 꺼냄 | `offerFirst` · `offerLast` | `pollFirst` · `pollLast` | | 스택과 큐 모두 |
| 우선순위 큐 | **우선순위가 높은 것** 먼저 | `offer` | `poll` | `peek` | 작업 스케줄링, 최솟값 반복 추출 |

- `LinkedList`와 `ArrayDeque`는 `Deque`를 구현하므로 스택으로도 큐로도 쓸 수 있다. 이때 `push` / `pop`은 **맨 앞**에서 일어난다.
- `Stack` 클래스는 `Vector`를 상속한 옛 클래스이다. 새로 짤 때는 `Deque<Integer> st = new ArrayDeque<>();`를 권장한다.

### LinkedList의 구조

### PriorityQueue의 정렬 기준

| 만드는 법 | 먼저 나오는 것 |
|---|---|
| `new PriorityQueue<>()` | 작은 값 (`Comparable` 기준) |
| `new PriorityQueue<>(Comparator.reverseOrder())` | 큰 값 |
| `new PriorityQueue<>(Comparator.comparing(String::length))` | 길이가 짧은 것 |
| `Comparator.comparing(…).thenComparing(…)` | 첫 기준이 같으면 두 번째 기준 |

- 내부는 **힙**(완전 이진 트리)이라 맨 앞(루트)만 최우선이 보장된다. `println(pq)`나 for-each의 순서는 정렬 순서가 아니다. 우선순위 순서로 보려면 `poll()`을 반복한다.
- `compare(a, b)`가 음수이면 a가 먼저, 양수이면 b가 먼저 나온다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
PriorityQueue<Integer> pq = new PriorityQueue<>(List.of(5, 1, 4, 2));
while (!pq.isEmpty()) System.out.print(pq.poll() + " ");

PriorityQueue<Integer> pq2 = new PriorityQueue<>(Comparator.reverseOrder());
pq2.addAll(List.of(5, 1, 4, 2));
System.out.println(pq2.poll() + " " + pq2.peek());
```

<details><summary>풀이</summary>

`1 2 4 5 5 4` — 기본은 작은 값이 우선이고, `Comparator.reverseOrder()`를 주면 큰 값이 우선이다.

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
LinkedList<String> ll = new LinkedList<>();
ll.add("a"); ll.addFirst("b"); ll.push("c"); ll.addLast("d");
System.out.println(ll + " " + ll.pop() + " " + ll.pollLast() + " " + ll);
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `[c, b, a, d] c d [b, a]`

| 단계 | 실행 | 위치 | 리스트 상태 |
|:-:|---|---|---|
| 1 | `add("a")` | 맨 뒤 | `[a]` |
| 2 | `addFirst("b")` | 맨 앞 | `[b, a]` |
| 3 | `push("c")` | 맨 앞 (스택처럼) | `[c, b, a]` |
| 4 | `addLast("d")` | 맨 뒤 | `[c, b, a, d]` |
| 5 | `pop()` → `c` 꺼냄 | 맨 앞 | `[b, a, d]` |
| 6 | `pollLast()` → `d` 꺼냄 | 맨 뒤 | `[b, a]` |

- ⚠ 첫 번째 `ll`은 `pop()` **전에** 문자열로 바뀌므로 `[c, b, a, d]`, 마지막 `ll`은 두 번 꺼낸 뒤라 `[b, a]`이다.

</details>

**03.** 큐에서 `offer` / `poll` / `peek`과 `add` / `remove` / `element`의 차이를 쓰시오.

<details><summary>풀이</summary>

기능은 같지만 실패할 때 다르다. 비어 있는 큐에서 `poll()`, `peek()`은 `null`을 돌려주고, `remove()`, `element()`는 `NoSuchElementException`을 던진다.

</details>

**04.** `Comparable`과 `Comparator`의 차이를 쓰시오.

<details><summary>풀이</summary>

`Comparable`은 클래스 **자신**이 `compareTo(T o)`를 구현해 기본 정렬 기준을 정한다. `Comparator`는 **외부**의 비교 객체로 `compare(T a, T b)`를 구현해 필요할 때 다른 기준을 넘긴다(클래스를 고칠 수 없거나 기준이 여러 개일 때).

</details>

**05.** `PriorityQueue`를 `System.out.println(pq)`로 출력하면 정렬된 순서가 보장되지 않는 이유를 쓰시오.

<details><summary>풀이</summary>

내부가 힙(트리)이라 맨 앞(최우선) 원소만 정해져 있고 나머지는 정렬되어 있지 않다. 우선순위 순서로 보려면 `poll()`로 하나씩 꺼낸다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
Deque<Integer> st = new ArrayDeque<>();
st.push(1); st.push(2); st.push(3);
System.out.println(st.pop() + " " + st.peek() + " " + st);
Queue<String> q = new LinkedList<>();
q.offer("a"); q.offer("b"); q.poll(); q.offer("c");
System.out.println(q + " " + q.peek());
```

<details><summary>풀이</summary>

```text
3 2 [2, 1]
[b, c] b
```

</details>

**07.** `Stu`의 `compareTo`가 점수 내림차순, 같으면 이름 오름차순일 때 다음 코드의 결과를 쓰시오.

```java
PriorityQueue<Stu> pq = new PriorityQueue<>(List.of(new Stu("lee", 70), new Stu("kim", 95), new Stu("ahn", 70)));
while (!pq.isEmpty()) System.out.print(pq.poll() + " ");
```

<details><summary>풀이</summary>

`kim95 ahn70 lee70 `

</details>

**08.** 다음 코드의 실행 결과를 쓰시오.

```java
PriorityQueue<String> pqs = new PriorityQueue<>(
    Comparator.comparing(String::length).thenComparing(Comparator.reverseOrder()));
pqs.addAll(List.of("ccc", "b", "aa", "a"));
while (!pqs.isEmpty()) System.out.print(pqs.poll() + " ");
```

<details><summary>풀이</summary>

`b a aa ccc ` — 길이가 짧은 순, 길이가 같으면 사전 역순(`b`가 `a`보다 먼저)

</details>

**09.** 괄호 문자열 `s`(`(`, `)`만 있음)가 올바르게 짝지어졌는지 스택으로 검사하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
Deque<Character> st = new ArrayDeque<>();
boolean ok = true;
for (char c : s.toCharArray()) {
    if (c == '(') st.push(c);
    else if (st.isEmpty()) { ok = false; break; }
    else st.pop();
}
ok = ok && st.isEmpty();
```

</details>

**10.** 스택과 큐의 차이를 쓰고, 은행 번호표 대기와 웹 브라우저의 "뒤로 가기"에 각각 알맞은 것을 쓰시오.

<details><summary>풀이</summary>

스택은 나중에 넣은 것을 먼저 꺼내고(LIFO), 큐는 먼저 넣은 것을 먼저 꺼낸다(FIFO). 번호표 대기는 큐, 뒤로 가기는 가장 최근에 본 페이지부터 돌아가므로 스택이다.

</details>

**11.** 다음 코드의 실행 결과를 쓰시오.

```java
Queue<Integer> q = new LinkedList<>();
Stack<Integer> st = new Stack<>();
PriorityQueue<Integer> pq = new PriorityQueue<>();
for (int v : new int[] {3, 1, 2}) { q.offer(v); st.push(v); pq.offer(v); }
System.out.println(q.poll() + " " + st.pop() + " " + pq.poll());
```

<details><summary>풀이</summary>

**정답**: `3 2 1`

| 자료구조 | 규칙 | 3, 1, 2 삽입 후 첫 번째로 나오는 값 |
|---|---|:-:|
| `Queue` | FIFO — **먼저 넣은 것** | `3` |
| `Stack` | LIFO — **나중에 넣은 것** | `2` |
| `PriorityQueue` | **가장 작은 것** (자연 순서) | `1` |

</details>

**12.** 다음 코드의 실행 결과를 쓰시오.

```java
LinkedList<Integer> q = new LinkedList<>();
q.offer(1); q.push(2); q.offer(3); q.addFirst(4);
System.out.println(q + " " + q.poll() + " " + q.pollLast() + " " + q);
```

<details><summary>풀이</summary>

`[4, 2, 1, 3] 4 3 [2, 1]` — `offer`는 맨 뒤, `push` · `addFirst`는 맨 앞에 넣는다.

</details>

**13.** `Student`(이름 `name`, 점수 `score`)가 점수 **내림차순**, 점수가 같으면 이름 오름차순으로 정렬되도록 `Comparable<Student>`를 구현하시오.

<details><summary>풀이</summary>

```java
class Student implements Comparable<Student> {
    String name;
    int score;

    @Override
    public int compareTo(Student o) {
        if (score != o.score) return o.score - score;   // 큰 점수가 앞
        return name.compareTo(o.name);
    }
}
```

`Collections.sort(list)`나 `TreeSet`, `PriorityQueue`가 이 기준을 쓴다.

</details>

---

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12-3. 지네릭과 컬렉션 3: List 인터페이스와 관련 클래스 (ArrayList · Vector · Stack)](12-3-list-arraylist-vector-stack.md) · 다음: [12-5. 지네릭과 컬렉션 5: Map 관련 클래스 (HashMap · TreeMap · LinkedHashMap) ▶](12-5-map-hashmap-treemap-linkedhashmap.md)
