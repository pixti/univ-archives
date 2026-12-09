# 12주차 실습 · collections1

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](README.md)** · [📮 과제](../../4-assignment/collections1/README.md)

[◀ 12주차 퀴즈](../../2-quiz/README.md) · 다음: [12주차 실습 · collections2 ▶](../collections2/README.md)

| 파일 | 내용 |
|---|---|
| [참고](#참고-arraylist와-linkedlist의-구조) | ArrayList와 LinkedList의 내부 구조와 시간 복잡도 (동적 배열 확장, 이중 연결 리스트) |
| [RandomListTest.java](#1-랜덤-리스트-randomlistt) | 1. 랜덤 리스트 `RandomList<T>` (지네릭 클래스, `select()` · `getCount()`, 배열로 직접 구현) |
| [ArrayQueueTest.java](#2-배열로-만드는-지네릭-큐-queuet-원형-큐) | 2. 배열로 만드는 지네릭 큐 `Queue<T>` (원형 큐, ⚠ `java.util.Queue`와 이름 충돌) |
| [CompareArraysTest.java](#3-두-배열을-비교하는-지네릭-메소드-compare_arrays) | 3. 두 배열을 비교하는 지네릭 메소드 `compare_Arrays` (⚠ `==`가 아니라 `equals()`, null 처리) |
| [HashSetPractice.java](#4-hashset-실습-a--e) | 4. HashSet 실습 (a) \~ (e): 추가 · 반복 · 크기 · 비우기 · 비었는지 검사 (⚠ HashSet의 출력 순서는 우연) |
| [ArrayListPractice.java](#5-arraylist-실습-a--g) | 5. ArrayList 실습 (a) \~ (g): 추가 · 반복 · `add(i, e)` · 검색 · `shuffle` · `swap` · 정렬(`Comparable` vs `Comparator`) |

원래 이클립스에서 `Main`, `Test2` 클래스로 작성했던 코드이다. 같은 폴더의 다른 문제와 겹치지 않도록 문제에 맞는 이름(`RandomListTest` 등)으로 바꾸었다. 문제 `main`의 `// Create instances of each vehicle type` 주석은 다른 문제에서 남은 것이라 이 문제들과는 관계없다.

---

## 참고: ArrayList와 LinkedList의 구조

실습 문제를 풀기 전에 정리한 내용이다. 둘 다 `List` 인터페이스의 구현 클래스이다. 차이는 데이터를 메모리에 어떻게 저장하느냐에 있고, 그 차이에서 성능 특성이 갈린다. → 강의 노트 [12-3](../../1-lecture/12-3-list-arraylist-vector-stack.md) · [12-4](../../1-lecture/12-4-queue-priorityqueue-linkedlist.md)

### 1. ArrayList: 배열 기반 리스트

내부에 `Object[] elementData` 배열을 하나 두고, 요소를 **메모리상에 연속해서** 저장한다.

```text
인덱스 :      [0]  [1]  [2]  [3]  [4]   [5] ...
elementData:  "A"  "B"  "C"  "D"  null  null
              ←── size = 4 ──→  ← 여유 공간 →
              ←──────── capacity(용량) = 10 ────────→
```

- **size**: 실제로 들어 있는 요소 수
- **capacity**: 배열이 담을 수 있는 최대 크기

**동적 확장:** 배열은 크기가 고정되어 있어서, 용량이 차면 다음 순서로 늘린다.

1. 기존보다 약 1.5배 큰 새 배열을 만든다(`old + (old >> 1)`).
2. 기존 데이터를 새 배열로 복사한다.
3. 기존 배열은 버린다(GC 대상).

처음 요소를 넣을 때 기본 용량은 10이고, 10 → 15 → 22 → 33 … 식으로 늘어난다.

**빠른 조회 O(1):** 배열은 연속된 메모리라서 위치를 계산으로 바로 찾는다(`i번째 요소 주소 = 배열 시작 주소 + i × 요소 크기`). `get(5000)`도 `get(0)`과 걸리는 시간이 같다. 이것을 **임의 접근**(Random Access)이라고 한다.

**느린 중간 삽입·삭제 O(n):** 중간에 값을 넣거나 빼면 **뒤에 있는 요소를 전부 한 칸씩 밀거나 당겨야** 한다. 요소가 100만 개면 최악의 경우 100만 번 이동한다.

```text
add(1, "X") 실행 시
전 : [A][B][C][D][ ]
         ↓ B, C, D 를 오른쪽으로 한 칸씩 이동
후 : [A][X][B][C][D]
```

### 2. LinkedList: 연결 리스트 기반

각 요소를 **노드(Node)** 객체로 감싸고, 노드끼리 참조(주소)로 연결한다. 자바의 LinkedList는 앞뒤를 모두 가리키는 **이중 연결 리스트**(Doubly Linked List)이다.

```java
private static class Node<E> {
    E item;          // 실제 데이터
    Node<E> next;    // 다음 노드 참조
    Node<E> prev;    // 이전 노드 참조
}
```

```text
first → [A] ⇄ [B] ⇄ [C] ⇄ [D] ← last
```

노드들은 메모리 여기저기에 흩어져 있어도 된다. 연속 공간이 필요 없으므로 크기 조정(배열 복사)이라는 개념 자체가 없다.

- **빠른 삽입·삭제:** B와 C 사이에 X를 넣을 때는 참조 4개만 고친다(`B.next = X`, `X.prev = B`, `X.next = C`, `C.prev = X`). 다른 요소는 하나도 움직이지 않는다. 맨 앞·맨 뒤 추가·삭제(`addFirst`, `addLast`, `removeFirst` 등)는 `first` / `last` 참조가 있어서 항상 O(1)이다.
- **느린 조회 O(n):** `get(i)`를 하려면 처음(또는 끝)부터 노드를 하나씩 따라가야 한다. 자바는 인덱스가 앞쪽 절반이면 `first`에서, 뒤쪽 절반이면 `last`에서 출발하지만 여전히 O(n)이다.

### 3. 한눈에 비교

| 연산 | ArrayList | LinkedList |
|---|---|---|
| `get(i)` 인덱스 조회 | **O(1)** | O(n) |
| 맨 뒤 추가 `add(e)` | 평균 O(1)* | **O(1)** |
| 맨 앞 추가·삭제 | O(n) | **O(1)** |
| 중간 삽입·삭제 (위치를 알 때) | O(n) | **O(1)** |
| 중간 삽입·삭제 (인덱스로 지정할 때) | O(n) | O(n) (탐색 비용) |
| 메모리 사용 | 적음 (데이터만 저장) | 많음 (노드마다 prev/next 참조 추가) |
| CPU 캐시 효율 | 높음 (연속 메모리) | 낮음 (흩어진 메모리) |

\* 가끔 확장이 일어나지만, 전체로 나누면 한 번당 O(1)이다. 이를 **분할 상환(amortized) O**(1)이라고 한다.

> ⚠ **주의: 흔히 하는 오해 두 가지**
> 1. "ArrayList는 추가·삭제 시 배열 크기를 조정해야 해서 느리다" → 정확히는 "**요소를 이동해야 해서 느리다**"이다. 배열 크기 조정(확장)은 용량이 찼을 때만 가끔 일어나고, 삭제할 때는 배열을 줄이지 않는다. 중간 삽입·삭제가 느린 진짜 이유는 뒤쪽 요소들을 한 칸씩 밀고 당기는 작업이다.
> 2. "LinkedList는 추가·삭제 성능이 우수하다" → **조건이 붙는다.** 참조 변경 자체는 O(1)이지만, `list.add(5000, x)`처럼 인덱스로 위치를 지정하면 먼저 그 위치까지 찾아가는 데 O(n)이 든다. LinkedList가 확실히 유리한 경우는 **맨 앞·맨 뒤 작업**이나 **Iterator로 순회하면서 바로 그 자리에서 삽입·삭제**하는 경우이다. 실제로 측정해 보면 CPU 캐시 효율 덕분에 중간 삽입조차 ArrayList가 더 빠른 경우가 많다.

```java
// ArrayList : 조회가 많을 때
List<String> arr = new ArrayList<>();
arr.add("A"); arr.add("B"); arr.add("C");
String s = arr.get(1);              // O(1), 즉시 접근

// LinkedList : 앞뒤 삽입·삭제가 많을 때 (큐/덱 용도)
LinkedList<String> linked = new LinkedList<>();
linked.addFirst("A");               // O(1)
linked.addLast("Z");                // O(1)
linked.removeFirst();               // O(1)

// 순회 중 삭제 : LinkedList 는 이동 없이 참조만 변경
Iterator<String> it = linked.iterator();
while (it.hasNext()) {
    if (it.next().equals("Z")) it.remove();   // O(1)
}
```

**언제 무엇을 쓸까?**

- **ArrayList (대부분의 경우 기본 선택):** 인덱스로 자주 조회할 때, 데이터를 주로 뒤에 쌓고 읽기만 할 때. 데이터 양을 대략 안다면 `new ArrayList<>(1000)`처럼 초기 용량을 정해 두어 확장 비용을 줄인다.
- **LinkedList:** 맨 앞·맨 뒤에서 넣고 빼는 작업이 많을 때(큐·덱), 순회하면서 그 자리에서 삽입·삭제를 많이 할 때. 단, 큐나 덱 용도라면 보통 `ArrayDeque`가 더 빠르므로 그쪽을 먼저 고려한다.

요약하면 ArrayList는 "연속된 배열 덕분에 찾기는 빠르지만 중간을 건드리면 밀어야 하는 구조"이고, LinkedList는 "줄줄이 연결되어 있어서 끼우기는 쉽지만 찾아가려면 따라가야 하는 구조"이다.

## 1. 랜덤 리스트 `RandomList<T>`

`12강 실습` · 📄 [`RandomListTest.java`](RandomListTest.java)

**문제:** 랜덤 리스트를 작성하여 보자. 랜덤 리스트란 `select()` 메서드가 호출되면 인수로 주어진 위치의 값을 반환한다. `add()` 메서드를 이용하여 랜덤 리스트 끝에 주어진 값을 저장한다. 모든 타입의 객체를 저장할 수 있도록 템플릿 클래스로 정의하라.

```java
public class Main {
    public static void main(String[] args) {
        // Create instances of each vehicle type
        RandomList<Integer> rl = new RandomList<Integer>();
        Random rnd = new Random();

        rl.add(12);
        rl.add(52);
        rl.add(38);
        rl.add(87);
        rl.add(28);
        rl.add(10);

        System.out.println("List 삽입 원소 : 12,52,38,87,28,10");
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
    }
}
```

<!-- code: RandomListTest.java -->
```java
import java.util.ArrayList;
import java.util.Random;

public class RandomListTest {
    public static void main(String[] args) {
        RandomList<Integer> rl = new RandomList<Integer>();
        Random rnd = new Random();

        rl.add(12);
        rl.add(52);
        rl.add(38);
        rl.add(87);
        rl.add(28);
        rl.add(10);

        System.out.println("List 삽입 원소 : 12,52,38,87,28,10");
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));

        System.out.println("---- 다른 풀이 : 배열로 직접 구현 ----");   // 💡 확인용
        ArrayRandomList<String> al = new ArrayRandomList<String>();
        for (int i = 0; i < 12; i++) {             // 기본 용량 10 을 넘겨서 확장이 일어나게 한다
            al.add("s" + i);
        }
        System.out.println("개수 : " + al.getCount() + ", select(0) : " + al.select(0) + ", select(11) : " + al.select(11));
    }
}

// 모든 타입의 객체를 저장할 수 있는 지네릭 클래스 (내부 저장소 : ArrayList)
class RandomList<T> {
    private ArrayList<T> list = new ArrayList<>();

    public void add(T item) {                      // 리스트 끝에 저장
        list.add(item);
    }

    public T select(int index) {                   // 인수로 주어진 위치의 값을 반환
        return list.get(index);
    }

    public int getCount() {                        // 저장된 요소 개수
        return list.size();
    }
}

// 다른 풀이 : ArrayList 없이 동적 배열의 원리를 직접 구현
class ArrayRandomList<T> {
    private Object[] data = new Object[10];        // new T[10] 은 불가능 → Object[] 사용
    private int count = 0;

    public void add(T item) {
        if (count == data.length) {                // 용량이 다 차면
            Object[] newData = new Object[data.length * 2];    // 더 큰 배열을 만들고
            System.arraycopy(data, 0, newData, 0, count);      // 기존 데이터를 복사
            data = newData;
        }
        data[count++] = item;                      // 끝에 저장한 뒤 개수 증가
    }

    @SuppressWarnings("unchecked")
    public T select(int index) {
        if (index < 0 || index >= count)
            throw new IndexOutOfBoundsException("잘못된 인덱스 : " + index);
        return (T) data[index];                    // Object → T 로 형변환
    }

    public int getCount() {
        return count;
    }
}
```
<!-- /code -->

**문제의 실행 예**

```text
List 삽입 원소 : 12,52,38,87,28,10
랜덤 출력 값 : 52
랜덤 출력 값 : 38
랜덤 출력 값 : 38
랜덤 출력 값 : 87
```

**이 코드의 실행 예** (랜덤 출력 값은 실행할 때마다 다르다)

```text
List 삽입 원소 : 12,52,38,87,28,10
랜덤 출력 값 : 38
랜덤 출력 값 : 12
랜덤 출력 값 : 87
랜덤 출력 값 : 28
---- 다른 풀이 : 배열로 직접 구현 ----
개수 : 12, select(0) : s0, select(11) : s11
```

### 1. 문제 분석

`main`이 사용하는 코드를 보면 클래스에 무엇이 필요한지 알 수 있다.

| main의 코드 | 필요한 것 |
|---|---|
| `RandomList<Integer> rl = new RandomList<Integer>();` | 지네릭 클래스 `RandomList<T>` |
| `rl.add(12);` | 리스트 끝에 값을 저장하는 `add(T item)` |
| `rl.getCount()` | 저장된 요소 개수를 돌려주는 `getCount()` |
| `rl.select(인덱스)` | 그 위치의 값을 돌려주는 `select(int index)` |

"랜덤"이라는 이름이 붙었지만, **무작위 인덱스는 `main`에서 `rnd.nextInt(0, rl.getCount())`로 만들어서 넘긴다.** 그래서 `select()`는 받은 위치의 값을 돌려주기만 하면 된다.

### 2. 실행 흐름

1. `add()`를 6번 호출하면 내부 리스트는 `[12, 52, 38, 87, 28, 10]`이 되고, `getCount()`는 6을 돌려준다.
2. `rnd.nextInt(0, 6)`은 0 이상 6 미만, 즉 0 \~ 5 중 하나를 무작위로 만든다.
3. 예를 들어 1이 나오면 `select(1)`은 52를 돌려준다.

| 인덱스 | 0 | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|---|
| 값 | 12 | 52 | 38 | 87 | 28 | 10 |

출력은 실행할 때마다 달라진다. 문제의 실행 결과(52, 38, 38, 87)는 그중 한 경우이다. 같은 값이 두 번 나와도 정상이다. 매번 독립적으로 뽑기 때문이다.

### 3. 다른 풀이: 배열로 직접 구현 (`ArrayRandomList`)

ArrayList 없이 [참고](#참고-arraylist와-linkedlist의-구조)에서 본 **동적 배열의 원리**를 직접 구현할 수도 있다. 출제 의도가 "내부 구조까지 만들어 보기"라면 이 방식이 더 맞을 수 있다. `add()`의 `if` 블록이 "용량이 차면 새 배열을 만들고 기존 데이터를 복사한다"를 그대로 코드로 옮긴 것이다(여기서는 2배로 늘렸다).

### 4. 핵심 개념

**① 지네릭(Generic, "템플릿 클래스")** — 문제의 "모든 타입의 객체를 저장할 수 있도록 템플릿 클래스로 정의하라"는 지네릭을 쓰라는 뜻이다(C++에서는 템플릿, 자바에서는 지네릭이라고 부른다).

```java
class RandomList<T> { ... }                        // T = 타입 매개변수 (Type)

RandomList<Integer> a = new RandomList<>();        // T → Integer
RandomList<String>  b = new RandomList<>();        // T → String
```

- **재사용성:** 클래스 하나로 모든 타입을 처리한다.
- **타입 안전성:** `RandomList<Integer>`에 `"hello"`를 넣으면 **컴파일 단계에서** 오류가 난다.
- **형변환이 필요 없음:** `select()`가 이미 `Integer`를 돌려주므로 `(Integer)` 캐스팅이 필요 없다.

**② 왜 `new T[10]`은 안 될까?** — 자바 지네릭은 **타입 소거(Type Erasure)** 방식으로 동작한다. 컴파일이 끝나면 `T` 정보가 지워지고 `Object`로 바뀐다. 그래서 실행 중에는 `T`가 무슨 타입인지 몰라 배열을 만들 수 없고, `Object[]`로 만든 뒤 꺼낼 때 `(T)`로 형변환한다. ArrayList도 내부적으로 똑같이 `Object[] elementData`를 쓴다. 강의의 지네릭 스택(`(T[]) new Object[size]`)도 같은 이유이다. → 강의 노트 [12-1](../../1-lecture/12-1-generic-classes-methods-wildcards.md)

**③ 오토박싱** — 지네릭에는 `int` 같은 기본형을 쓸 수 없고 `Integer` 같은 래퍼 클래스만 쓸 수 있다. 그런데도 `rl.add(12)`가 되는 것은 자바가 `int 12`를 자동으로 `Integer.valueOf(12)`로 바꿔 주기 때문이다(오토박싱). 반대 방향은 언박싱이다.

**④ `Random.nextInt(origin, bound)`** — 범위는 `origin` 이상 `bound` 미만이다. 그래서 `nextInt(0, 6)`은 6을 절대 만들지 않고, 인덱스 범위를 벗어나지 않는다. 💡 이 메소드는 **Java 17 이상**에서만 쓸 수 있다. 이전 버전에서 컴파일 오류가 나면 `rnd.nextInt(rl.getCount())`로 바꾸면 결과가 같다.

**⑤ ArrayList를 고른 이유** — 이 클래스의 핵심 동작은 `add()`(맨 뒤에 추가 → ArrayList에서 분할 상환 O(1))와 `select(index)`(인덱스로 조회 → ArrayList에서 O(1), LinkedList였다면 O(n))이다. 무작위 위치를 자주 조회하는 구조이므로 **임의 접근이 빠른 ArrayList(배열 기반)가 적합하다.**

## 2. 배열로 만드는 지네릭 큐 `Queue<T>` (원형 큐)

`12강 실습` · 📄 [`ArrayQueueTest.java`](ArrayQueueTest.java)

**문제:** 큐는 먼저 들어간 데이터가 먼저 나오는 자료 구조이다. 큐를 배열을 사용하여서 Queue라는 클래스로 작성하여 보자. `enqueue()`는 큐에 데이터를 추가한다. `dequeue()`는 큐에서 하나의 데이터를 꺼낸다. 다양한 타입에 대하여 동작하도록 지네릭 클래스로 정의하여 보자.

```java
public class Test2 {
    public static void main(String[] args) {
        // Create instances of each vehicle type
        Queue<Integer> q = new Queue<Integer>();
        System.out.println("Queue 삽입 데이터 : 34,26,68,20,24,23");

        q.enqueue(34);
        q.enqueue(26);
        q.enqueue(68);
        q.enqueue(20);
        q.enqueue(24);
        q.enqueue(23);

        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
    }
}
```

<!-- code: ArrayQueueTest.java -->
```java
public class ArrayQueueTest {
    public static void main(String[] args) {
        Queue<Integer> q = new Queue<Integer>();
        System.out.println("Queue 삽입 데이터 : 34,26,68,20,24,23");

        q.enqueue(34);
        q.enqueue(26);
        q.enqueue(68);
        q.enqueue(20);
        q.enqueue(24);
        q.enqueue(23);                             // 기본 용량 5 → 6 번째에서 확장

        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());

        try {                                      // 💡 확인용 : 빈 큐에서 꺼내기
            q.dequeue();
        } catch (IllegalStateException e) {
            System.out.println("빈 큐에서 dequeue() → " + e.getMessage());
        }
    }
}

// 배열로 만든 지네릭 원형 큐 (⚠ import java.util.*; 를 쓰면 java.util.Queue 와 이름이 겹친다)
class Queue<T> {
    private Object[] data;
    private int front = 0;                         // 꺼낼 위치
    private int rear = 0;                          // 넣을 위치
    private int size = 0;                          // 저장된 개수 (비었는지 · 가득 찼는지 구분)

    public Queue() {
        this(5);
    }

    public Queue(int capacity) {
        data = new Object[capacity];
    }

    public void enqueue(T item) {
        if (size == data.length) {                 // 가득 차면 확장
            resize();
        }
        data[rear] = item;
        rear = (rear + 1) % data.length;           // 끝에 닿으면 0 으로 돌아간다 (원형)
        size++;
    }

    @SuppressWarnings("unchecked")                 // 💡 Object → T 형변환 경고 끄기 (원래 코드에는 없음)
    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("큐가 비어 있습니다.");
        }
        T item = (T) data[front];
        data[front] = null;                        // 꺼낸 객체를 더 이상 참조하지 않게 (GC 회수)
        front = (front + 1) % data.length;
        size--;
        return item;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void resize() {
        Object[] newData = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newData[i] = data[(front + i) % data.length];   // front 부터 size 개를 순서대로
        }
        data = newData;
        front = 0;
        rear = size;
    }
}
```
<!-- /code -->

**문제의 실행 예**

```text
Queue 삽입 데이터 : 34,26,68,20,24,23
q.dequeue() : 34
q.dequeue() : 26
q.dequeue() : 68
q.dequeue() : 20
q.dequeue() : 24
q.dequeue() : 23
```

**이 코드의 실행 예**

```text
Queue 삽입 데이터 : 34,26,68,20,24,23
q.dequeue() : 34
q.dequeue() : 26
q.dequeue() : 68
q.dequeue() : 20
q.dequeue() : 24
q.dequeue() : 23
빈 큐에서 dequeue() → 큐가 비어 있습니다.
```

### 1. 문제 분석

| main의 코드 | 필요한 것 |
|---|---|
| `Queue<Integer> q = new Queue<Integer>();` | 지네릭 클래스 `Queue<T>` |
| `q.enqueue(34);` | 큐 뒤쪽에 데이터를 넣는 `enqueue(T item)` |
| `q.dequeue()` | 큐 앞쪽에서 데이터를 꺼내 돌려주는 `dequeue()` |
| "배열을 사용하여" | 내부 저장소는 ArrayList가 아니라 **배열**로 만들어야 한다 |

넣은 순서(34, 26, 68, 20, 24, 23) 그대로 나오면 된다. 이것이 **FIFO**(First In, First Out, 선입선출)이다.

> ⚠ **주의:** `import java.util.*;`를 쓰면 자바에 원래 있는 `java.util.Queue` 인터페이스와 이름이 겹친다. 이 문제에서는 import 없이 직접 만든 `Queue`만 쓴다.

### 2. 실행 과정 추적

기본 용량을 5로 잡았기 때문에 6번째 `enqueue`에서 확장이 일어난다.

| 동작 | 배열 상태 | front | rear | size |
|---|---|:-:|:-:|:-:|
| 시작 | `[ _, _, _, _, _ ]` | 0 | 0 | 0 |
| enqueue(34) | `[34, _, _, _, _ ]` | 0 | 1 | 1 |
| enqueue(26) | `[34,26, _, _, _ ]` | 0 | 2 | 2 |
| enqueue(68) | `[34,26,68, _, _ ]` | 0 | 3 | 3 |
| enqueue(20) | `[34,26,68,20, _ ]` | 0 | 4 | 4 |
| enqueue(24) | `[34,26,68,20,24]` | 0 | **0** ← 한 바퀴 돌아옴 | 5 |
| enqueue(23) | 가득 참 → **확장(10칸)** 후 저장 `[34,26,68,20,24,23,_,_,_,_]` | 0 | 6 | 6 |
| dequeue() → 34 | `[ _,26,68,20,24,23,…]` | 1 | 6 | 5 |
| dequeue() → 26 | `[ _, _,68,20,24,23,…]` | 2 | 6 | 4 |
| … | … | … | … | … |
| dequeue() → 23 | 모두 빔 | 6 | 6 | 0 |

`front`가 가리키는 값이 꺼내지고, 꺼낼 때마다 `front`가 한 칸씩 뒤로 이동한다.

### 3. 핵심 개념

**① 큐(Queue)와 FIFO** — 은행 번호표 줄과 같다. 먼저 온 사람이 먼저 처리된다. 반대로 나중에 넣은 것이 먼저 나오는 구조는 **스택**(Stack, LIFO)이다(11강 과제 3번).

```text
꺼내는 쪽(front)                      넣는 쪽(rear)
      ←  [34] [26] [68] [20] [24] [23]  ←
   dequeue                              enqueue
```

**② 왜 그냥 배열로 하지 않고 "원형"으로 만드는가?**

| 방법 | 동작 | 문제점 |
|---|---|---|
| A. 꺼낼 때마다 앞으로 당기기 | `dequeue 후 : [26,68,20,24,23, _ ]` | ArrayList 앞쪽 삭제와 같은 상황이다. 매번 나머지를 전부 한 칸씩 당기므로 O(n)이라 느리다. |
| B. front만 이동시키기 (선형 큐) | `[ _, _, _,20,24,23]  front=3, rear=6(끝)` | 당기지 않아서 빠르지만, 앞쪽에 빈칸이 있는데도 rear가 끝에 닿으면 더 넣을 수 없다. 이것을 **가짜 포화(false overflow)** 문제라고 한다. |
| **C. 원형 큐 (이 풀이)** | `rear = (rear + 1) % data.length;` | 배열의 끝과 처음을 이어 붙인 것처럼 쓴다. `%`(나머지 연산) 덕분에 인덱스가 4 → 0으로 돌아가므로 앞쪽 빈칸을 다시 쓴다. enqueue와 dequeue 모두 O(1)이다. |

```text
[0] → [1] → [2] → [3] → [4]
 ↑                       │
 └───────────────────────┘
```

**③ 비었는지·가득 찼는지 판단하기** — 원형 큐에서는 비었을 때와 가득 찼을 때 모두 `front == rear`가 되어 둘을 구분할 수 없다. 그래서 `size` 변수를 따로 두어 구분한다(`size == 0` → 비어 있음, `size == data.length` → 가득 참 → `resize()`).

**④ 배열 확장(`resize`)** — ArrayList처럼 가득 차면 더 큰 배열로 옮긴다. 단, 원형 큐는 데이터가 배열 중간에서 시작해 한 바퀴 돌아 있을 수 있으므로 `System.arraycopy`로 통째로 복사하면 순서가 꼬인다. 그래서 **front부터 size개를 순서대로** 새 배열의 0번부터 채우고 `front = 0`, `rear = size`로 다시 설정한다.

**⑤ 지네릭 + Object 배열** — 1번 문제와 같다.
- `new T[n]`은 타입 소거 때문에 쓸 수 없으므로 `Object[]`를 쓰고, 꺼낼 때 `(T)`로 형변환한다.
- `@SuppressWarnings("unchecked")`는 "이 형변환이 안전하다는 것을 알고 있다"고 컴파일러 경고를 끄는 표시이다. 넣을 때 `enqueue(T item)`으로 `T` 타입만 받으므로 실제로 안전하다. 이클립스에서는 이 줄에 노란 경고가 표시되는데, 원래 코드에는 이 어노테이션이 없어서 경고가 보였다.
- `q.enqueue(34)`는 오토박싱으로 `Integer`로 자동 변환된다.

**⑥ 예외 처리와 `null` 대입**
- 빈 큐에서 `dequeue()`를 호출하면 꺼낼 값이 없으므로 `IllegalStateException`을 던진다(11강). 대신 `null`을 돌려주게 만들어도 된다.
- `data[front] = null;`은 꺼낸 객체를 배열이 계속 참조하지 않게 한다. 이렇게 해야 GC가 그 객체를 회수할 수 있다.

| 연산 | 원형 큐의 시간 복잡도 |
|---|---|
| enqueue | 분할 상환 O(1) (확장할 때만 O(n)) |
| dequeue | O(1) |
| isEmpty / size | O(1) |

💡 이 원리는 실무에서 쓰는 `java.util.ArrayDeque`와 같다. [참고](#참고-arraylist와-linkedlist의-구조)에서 "큐 용도라면 LinkedList보다 ArrayDeque를 먼저 고려하라"고 한 이유가 이것이다. ArrayDeque가 바로 이런 **배열 기반 원형 버퍼**로 구현되어 있다.

## 3. 두 배열을 비교하는 지네릭 메소드 `compare_Arrays`

`12강 실습` · 📄 [`CompareArraysTest.java`](CompareArraysTest.java)

**문제:** 동일한 유형의 두 배열을 가져와 동일한 순서로 동일한 요소가 있는지 확인하는 지네릭 메소드를 작성하는 Java 프로그램을 작성하시오.

```java
public static void main(String[] args) {
    Integer[] arr1 = {1,2,3,4};
    Integer[] arr2 = {1,2,4,4};
    Integer[] arr3 = {1,2,3,4};
    String[] arr4 = {"Java","World"};
    String[] arr5 = {"JavaScript","World"};
    String[] arr6 = {"Java","World"};

    System.out.println("Original arrays:");
    System.out.println("arr1: " + Arrays.toString(arr1));
    ...
    System.out.println("arr6: " + Arrays.toString(arr6));
    System.out.println("\nCompare arr1 and arr2: " + compare_Arrays(arr1, arr2)); //false
    System.out.println("Compare arr1 and arr3: " + compare_Arrays(arr1, arr3)); //true
    System.out.println("Compare arr4 and arr5: " + compare_Arrays(arr4, arr5)); //false
    System.out.println("Compare arr4 and arr6: " + compare_Arrays(arr4, arr6)); //true
}
```

<!-- code: CompareArraysTest.java -->
```java
import java.util.Arrays;
import java.util.Objects;

public class CompareArraysTest {

    public static <T> boolean compare_Arrays(T[] arr1, T[] arr2) {
        if (arr1.length != arr2.length) {          // 길이가 다르면 바로 false
            return false;
        }
        for (int i = 0; i < arr1.length; i++) {
            if (!arr1[i].equals(arr2[i])) {        // == 가 아니라 equals() 로 내용 비교
                return false;
            }
        }
        return true;
    }

    // 💡 더 안전하게 : 배열이나 요소가 null 이어도 비교할 수 있다
    public static <T> boolean compareArraysSafe(T[] arr1, T[] arr2) {
        if (arr1 == arr2) return true;             // 같은 배열이거나 둘 다 null
        if (arr1 == null || arr2 == null) return false;
        if (arr1.length != arr2.length) return false;
        for (int i = 0; i < arr1.length; i++) {
            if (!Objects.equals(arr1[i], arr2[i])) return false;   // 둘 다 null → true, 한쪽만 null → false
        }
        return true;
    }

    public static void main(String[] args) {
        Integer[] arr1 = {1, 2, 3, 4};
        Integer[] arr2 = {1, 2, 4, 4};
        Integer[] arr3 = {1, 2, 3, 4};
        String[] arr4 = {"Java", "World"};
        String[] arr5 = {"JavaScript", "World"};
        String[] arr6 = {"Java", "World"};

        System.out.println("Original arrays:");
        System.out.println("arr1: " + Arrays.toString(arr1));
        System.out.println("arr2: " + Arrays.toString(arr2));
        System.out.println("arr3: " + Arrays.toString(arr3));
        System.out.println("arr4: " + Arrays.toString(arr4));
        System.out.println("arr5: " + Arrays.toString(arr5));
        System.out.println("arr6: " + Arrays.toString(arr6));
        System.out.println("\nCompare arr1 and arr2: " + compare_Arrays(arr1, arr2));   // false
        System.out.println("Compare arr1 and arr3: " + compare_Arrays(arr1, arr3));     // true
        System.out.println("Compare arr4 and arr5: " + compare_Arrays(arr4, arr5));     // false
        System.out.println("Compare arr4 and arr6: " + compare_Arrays(arr4, arr6));     // true

        System.out.println("---- == 와 equals() ----");   // 💡 확인용
        Integer a = 1000, b = 1000;
        Integer c = 100, d = 100;
        System.out.println("Integer 1000 : == " + (a == b) + ", equals " + a.equals(b));
        System.out.println("Integer 100  : == " + (c == d) + ", equals " + c.equals(d));
        String s1 = new String("Java");
        String s2 = new String("Java");
        System.out.println("new String   : == " + (s1 == s2) + ", equals " + s1.equals(s2));
        System.out.println("Arrays.equals(arr1, arr3) : " + Arrays.equals(arr1, arr3));
        System.out.println("null 요소 : " + compareArraysSafe(new String[] {null, "A"}, new String[] {null, "A"}));
    }
}
```
<!-- /code -->

**문제의 실행 예**

```text
Original arrays:
arr1: [1, 2, 3, 4]
arr2: [1, 2, 4, 4]
arr3: [1, 2, 3, 4]
arr4: [Java, World]
arr5: [JavaScript, World]
arr6: [Java, World]

Compare arr1 and arr2: false
Compare arr1 and arr3: true
Compare arr4 and arr5: false
Compare arr4 and arr6: true
```

**이 코드의 실행 예**

```text
Original arrays:
arr1: [1, 2, 3, 4]
arr2: [1, 2, 4, 4]
arr3: [1, 2, 3, 4]
arr4: [Java, World]
arr5: [JavaScript, World]
arr6: [Java, World]

Compare arr1 and arr2: false
Compare arr1 and arr3: true
Compare arr4 and arr5: false
Compare arr4 and arr6: true
---- == 와 equals() ----
Integer 1000 : == false, equals true
Integer 100  : == true, equals true
new String   : == false, equals true
Arrays.equals(arr1, arr3) : true
null 요소 : true
```

### 1. 문제 분석

`main`에서 `compare_Arrays(arr1, arr2)`처럼 호출하므로 필요한 것은 다음과 같다.

- **static 메소드:** `static`인 `main`에서 객체를 만들지 않고 바로 호출하기 때문이다.
- **지네릭 메소드:** `Integer[]`와 `String[]`을 하나의 메소드로 처리해야 한다.
- **반환형 boolean:** 같으면 `true`, 다르면 `false`를 돌려준다.

"동일한 순서로 동일한 요소"는 **길이가 같고, 같은 인덱스끼리 값이 모두 같다**는 뜻이다.

### 2. 실행 과정 추적

**arr1 vs arr2 → `false`**

| i | arr1[i] | arr2[i] | 결과 |
|:-:|:-:|:-:|---|
| 0 | 1 | 1 | 같음 |
| 1 | 2 | 2 | 같음 |
| 2 | 3 | 4 | 다름 → 즉시 `false` 반환 |

- arr1 vs arr3 → 4개 모두 같으므로 반복문을 끝까지 통과하고 `true`
- arr4 vs arr5 → i = 0에서 `"Java"`와 `"JavaScript"`가 달라서 `false`
- arr4 vs arr6 → `"Java"`와 `"Java"`, `"World"`와 `"World"`가 같으므로 `true`

### 3. 핵심 개념

**① 지네릭 메소드 vs 지네릭 클래스** — 앞의 두 문제는 **클래스 전체**에 `<T>`를 붙였고, 이번에는 **메소드 하나**에만 붙인다.

```java
class Queue<T> { ... }                                // 지네릭 클래스 : 객체 만들 때 T 결정
public static <T> boolean compare_Arrays(...)         // 지네릭 메소드 : 호출할 때 T 결정
```

- `<T>`의 위치는 **반환형(`boolean`) 바로 앞**이다. 이 메소드에서 `T`를 쓰겠다고 선언하는 자리이다.
- 호출할 때 타입을 적지 않아도 컴파일러가 인자를 보고 추론한다(타입 추론). `compare_Arrays(arr1, arr2)` → `T = Integer`, `compare_Arrays(arr4, arr6)` → `T = String`.
- 명시적으로 쓰려면 `CompareArraysTest.<Integer>compare_Arrays(arr1, arr2)`처럼 쓴다.

**② 왜 `==`가 아니라 `equals()`인가? (가장 중요)** — `Integer`와 `String`은 **객체**이다. 두 연산자는 비교하는 대상이 다르다(6강 문자열 비교).

| 연산자 | 비교 대상 |
|---|---|
| `==` | 두 변수가 **같은 객체**(같은 주소)를 가리키는지 |
| `equals()` | 두 객체의 **내용**(값)이 같은지 |

```java
String a = new String("Java");
String b = new String("Java");
a == b          // false (서로 다른 객체)
a.equals(b)     // true  (내용이 같음)
```

이 문제에서 `==`를 써도 우연히 정답이 나올 수 있다. 하지만 그것은 자바의 내부 최적화 덕분이다.

- 문자열 리터럴(`"Java"`)은 String Pool에서 같은 객체를 공유한다.
- `Integer`의 -128 \~ 127은 캐시된 객체를 재사용한다(10강 래퍼 클래스).

그래서 `Integer` 값이 1000이거나, 문자열을 `new String()`이나 입력으로 만들면 `==`는 틀린 결과를 낸다(실행 예의 "== 와 equals()" 부분).

★ 객체 비교는 `==`가 아닌 `.equals()`를 사용해야 한다.

**③ 지네릭에서 `equals()`를 쓸 수 있는 이유** — `T`가 무슨 타입인지 몰라도 **모든 클래스는 `Object`를 상속**하므로 `equals()`가 반드시 있다. 그리고 `Integer`, `String`은 `equals()`를 **값 비교로 재정의**(오버라이딩)해 두었기 때문에 각 타입에 맞는 비교가 자동으로 실행된다. 이것이 다형성이다(10강).

**④ 왜 `int[]`가 아니라 `Integer[]`인가?** — 지네릭의 `T`에는 참조형(객체)만 들어갈 수 있다. `int[]`를 넘기면 `T`를 `int`로 정할 수 없어서 컴파일 오류가 난다. 문제에서 일부러 `Integer[]`를 쓴 이유가 이것이다(퀴즈 1번).

**⑤ 길이 검사를 먼저 하는 이유**
- 길이가 다르면 비교할 필요 없이 바로 `false`이다(빠른 종료).
- 길이 검사 없이 `arr1.length`만큼 돌리면, `arr2`가 더 짧을 때 `ArrayIndexOutOfBoundsException`이 난다.

**⑥ 더 안전하게: null 처리 (`compareArraysSafe()`)** — 요소에 `null`이 있으면 `arr1[i].equals(...)`에서 `NullPointerException`이 난다. `java.util.Objects.equals(a, b)`를 쓰면 null도 안전하게 비교한다(둘 다 null → `true`, 한쪽만 null → `false`, 그 외 → `a.equals(b)`). 배열 자체가 null일 가능성까지 막으려면 맨 앞에 `if (arr1 == arr2) return true;`와 `if (arr1 == null || arr2 == null) return false;`를 추가한다.

**⑦ 참고: 자바 기본 제공 메소드** — 실무에서는 직접 만들지 않고 `Arrays.equals(arr1, arr3)`을 쓴다. 내부 로직은 위 코드와 거의 같다. `main`에서 쓴 `Arrays.toString()`도 같은 `java.util.Arrays` 클래스의 메소드로, 배열을 `[1, 2, 3, 4]` 형태의 문자열로 바꿔 준다. 배열을 그냥 출력하면 `[Ljava.lang.Integer;@1b6d3586` 같은 주소값이 나온다(5강).

**시간 복잡도:** 최악의 경우(모두 같거나 마지막만 다를 때) 모든 요소를 비교하므로 O(n)이다.

## 4. HashSet 실습 (a) \~ (e)

`12강 실습` · 📄 [`HashSetPractice.java`](HashSetPractice.java)

**문제:** HashSet 실습

> % Set은 중복을 허용하지 않는 컬렉션으로 구현 방식에 따라 HashSet, LinkedHashSet, TreeSet으로 나뉨. 이들은 데이터 처리 순서가 달라짐. 즉, 저장 순서와 무관하게 처리되며, LinkedHashSet은 저장 순서대로 처리됨. TreeSet은 데이터가 저장되면서 정렬된 형태로 저장. 그래서 처리될 때도 정렬 순으로 처리됨

| 문제 | 메소드 | 문제의 실행 결과 |
|---|---|---|
| (a) 해시 세트를 생성하고 색상(문자열)들을 하나씩 해시 세트의 끝에 추가하고 인쇄하는 Java 프로그램을 작성하시오. | `a()` | `The Hash Set: [Red, White, Pink, Yellow, Black, Green]` |
| (b) 해시 세트의 모든 요소를 반복하는 Java 프로그램을 작성하시오. | `b()` | `Red` `White` `Pink` `Yellow` `Black` `Green` (한 줄에 하나씩) |
| (c) 해시 세트의 요소 수를 가져오는 Java 프로그램을 작성하시오. | `c()` | `Original Hash Set: [...]`, `Size of the Hash Set: 6` |
| (d) 해시 세트를 비우는 Java 프로그램을 작성하시오. | `d()` | `Original Hash Set: [...]`, `Hash Set after removing all the elements []` |
| (e) 해시 세트가 비어 있는지 여부를 테스트하는 Java 프로그램을 작성하시오. | `e()` | `Checking the above array list is empty or not! false`, `Remove all the elements from a Hash Set:`, `Hash Set after removing all the elements []` |

원래는 문제마다 `Main` 클래스를 따로 만들었다. 한 파일에서 실행하려고 `a()` \~ `e()` 메소드로 나누었다.

<!-- code: HashSetPractice.java -->
```java
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;

public class HashSetPractice {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
        System.out.println("===== (e) =====");
        e();
        System.out.println("===== 출력 순서 비교 =====");
        compareOrder();
    }

    // (a) 해시 세트를 생성하고 색상(문자열)들을 하나씩 추가하고 인쇄
    static void a() {
        HashSet<String> hset = new HashSet<String>();

        hset.add("Red");
        hset.add("White");
        hset.add("Pink");
        hset.add("Yellow");
        hset.add("Black");
        hset.add("Green");

        System.out.println("The Hash Set: " + hset);
    }

    // (b) 해시 세트의 모든 요소를 반복
    static void b() {
        HashSet<String> hset = new HashSet<String>();
        hset.add("Red");    hset.add("White"); hset.add("Pink");
        hset.add("Yellow"); hset.add("Black"); hset.add("Green");

        Iterator<String> it = hset.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    // (c) 해시 세트의 요소 수를 가져오기
    static void c() {
        HashSet<String> hset = new HashSet<String>();
        hset.add("Red");    hset.add("White"); hset.add("Pink");
        hset.add("Yellow"); hset.add("Black"); hset.add("Green");

        System.out.println("Original Hash Set: " + hset);
        System.out.println("Size of the Hash Set: " + hset.size());
    }

    // (d) 해시 세트를 비우기
    static void d() {
        HashSet<String> hset = new HashSet<String>();
        hset.add("Red");    hset.add("White"); hset.add("Pink");
        hset.add("Yellow"); hset.add("Black"); hset.add("Green");

        System.out.println("Original Hash Set: " + hset);
        hset.clear();
        System.out.println("Hash Set after removing all the elements " + hset);
    }

    // (e) 해시 세트가 비어 있는지 여부를 테스트
    static void e() {
        HashSet<String> hset = new HashSet<String>();
        hset.add("Red");    hset.add("White"); hset.add("Pink");
        hset.add("Yellow"); hset.add("Black"); hset.add("Green");

        System.out.println("Original Hash Set: " + hset);
        System.out.println("Checking the above array list is empty or not! " + hset.isEmpty());   // "array list" 는 문제 원문의 오타

        System.out.println("Remove all the elements from a Hash Set: ");
        hset.clear();
        System.out.println("Hash Set after removing all the elements " + hset);
        System.out.println("isEmpty() : " + hset.isEmpty());                // 💡 확인용
    }

    // 💡 확인용 : 같은 단어를 세 가지 Set 에 넣으면 순서가 다르다
    static void compareOrder() {
        List<String> words = List.of("Banana", "Apple", "Cherry", "Kiwi");
        System.out.println("넣은 순서     : " + words);
        System.out.println("HashSet       : " + new HashSet<>(words) + "   ← 해시값 순서 (예측 불가)");
        System.out.println("LinkedHashSet : " + new LinkedHashSet<>(words) + "   ← 넣은 순서 유지");
        System.out.println("TreeSet       : " + new TreeSet<>(words) + "   ← 정렬된 순서 (사전순)");

        HashSet<String> hset = new HashSet<>();
        System.out.println("add(\"Red\") : " + hset.add("Red") + ", 한 번 더 add(\"Red\") : " + hset.add("Red") + ", size() : " + hset.size());
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
===== (a) =====
The Hash Set: [Red, White, Pink, Yellow, Black, Green]
===== (b) =====
Red
White
Pink
Yellow
Black
Green
===== (c) =====
Original Hash Set: [Red, White, Pink, Yellow, Black, Green]
Size of the Hash Set: 6
===== (d) =====
Original Hash Set: [Red, White, Pink, Yellow, Black, Green]
Hash Set after removing all the elements []
===== (e) =====
Original Hash Set: [Red, White, Pink, Yellow, Black, Green]
Checking the above array list is empty or not! false
Remove all the elements from a Hash Set: 
Hash Set after removing all the elements []
isEmpty() : true
===== 출력 순서 비교 =====
넣은 순서     : [Banana, Apple, Cherry, Kiwi]
HashSet       : [Apple, Kiwi, Cherry, Banana]   ← 해시값 순서 (예측 불가)
LinkedHashSet : [Banana, Apple, Cherry, Kiwi]   ← 넣은 순서 유지
TreeSet       : [Apple, Banana, Cherry, Kiwi]   ← 정렬된 순서 (사전순)
add("Red") : true, 한 번 더 add("Red") : false, size() : 1
```

(e)의 출력 문구 "array list"는 문제 원문에 있는 오타이다. 실행 결과를 맞추려고 그대로 두었다.

### 0. 먼저 알아둘 점: 출력 순서

> ⚠ **주의:** 문제의 실행 결과가 넣은 순서(Red, White, Pink, Yellow, Black, Green)와 같게 나온다. 하지만 **HashSet이 순서를 지켜 준 것이 아니라 우연히 같게 나온 것이다.**

HashSet은 각 문자열의 `hashCode()`로 내부 배열(기본 16칸)의 칸 번호를 계산하고, **칸 번호 순서대로** 출력한다. 이 6개 단어의 칸 번호를 직접 계산해 보면 다음과 같다.

| 단어 | Red | White | Pink | Yellow | Black | Green |
|---|:-:|:-:|:-:|:-:|:-:|:-:|
| 버킷(칸) 번호 | 0 | 3 | 3 | 5 | 11 | 14 |

칸 번호가 마침 넣은 순서대로 커지기 때문에 결과가 같아 보인다. 다른 단어로 해 보면 차이가 바로 드러난다(실행 예의 "출력 순서 비교": Banana, Apple, Cherry, Kiwi를 세 가지 Set에 넣은 결과). 그래서 문제의 "해시 세트의 **끝에** 추가"라는 표현은 정확하지 않다. HashSet에는 "끝"이라는 개념이 없다. 순서가 꼭 필요하면 `LinkedHashSet`을 쓴다.

### 1. Set: 중복을 허용하지 않는 컬렉션

| | List (ArrayList 등) | Set (HashSet 등) |
|---|---|---|
| 중복 | 허용 | **허용 안 함** |
| 인덱스 | 있음 (`get(i)`) | **없음** |
| 순서 | 넣은 순서 유지 | 구현체마다 다름 |

```java
hset.add("Red");                  // true  (추가 성공)
hset.add("Red");                  // false (이미 있어서 무시됨)
System.out.println(hset.size());  // 1
```

`add()`는 boolean을 돌려주므로 추가에 성공했는지 확인할 수 있다. 인덱스가 없어서 `get(0)`이 없다. 그래서 (b)처럼 **Iterator나 for-each로 순회**해야 한다. → 강의 노트 [12-2](../../1-lecture/12-2-collections-iterator-set.md)

### 2. HashSet의 내부 구조: 해싱(Hashing)

HashSet은 내부적으로 **HashMap**을 사용한다. 요소를 HashMap의 key로 저장하는 방식이다.

```text
add("Pink") → hashCode() 계산 → 버킷 번호 = 해시값 → 칸 번호 변환 → 그 칸에 같은 값이 있는가? (equals)
                                                                     ├─ 없음 → 저장
                                                                     └─ 있음 → 저장 안 함 (중복)

버킷 :  [0]   [1] [2]  [3]            [4]  [5]      ...  [11]   ...  [14]
        Red            White → Pink        Yellow        Black       Green
                       (같은 칸이라 연결해서 저장 = 충돌 처리)
```

- 값으로 위치를 바로 계산하므로 `add`, `remove`, `contains`가 평균 O(1)이다. ArrayList의 `contains()`는 처음부터 하나씩 찾아야 하므로 O(n)이다.
- White와 Pink처럼 같은 칸에 들어가는 경우를 **해시 충돌**이라고 한다. 같은 칸 안에서는 연결 리스트로 이어서 저장한다.

### 3. 중복 판단 기준: `hashCode()` + `equals()`

HashSet은 다음 두 단계로 "같은 값인지" 판단한다.

1. `hashCode()`가 같은가? → 같은 칸인지 확인
2. 같은 칸이면 `equals()`가 true인가? → 정말 같은 값인지 확인

`String`, `Integer`는 이 두 메소드가 이미 값 기준으로 구현되어 있어서 바로 중복이 걸러진다. 3번 문제에서 본 "**`equals()`로 내용을 비교한다**"는 원리가 여기서도 쓰인다. 직접 만든 클래스(예: `Student`, 강의의 `Cat`)를 HashSet에 넣으려면 **두 메소드를 반드시 함께 재정의**(오버라이딩)해야 중복이 제대로 걸러진다. → 강의 노트 [12-2 HashSet 사용자 정의 객체](../../1-lecture/12-2-collections-iterator-set.md)

### 4. HashSet / LinkedHashSet / TreeSet 비교

| | HashSet | LinkedHashSet | TreeSet |
|---|---|---|---|
| 순서 | 없음 (해시값 순) | **넣은 순서** | **정렬 순서** |
| 내부 구조 | 해시 테이블 | 해시 테이블 + 연결 리스트 | 레드-블랙 트리 |
| add / contains | O(1) | O(1) | O(log n) |
| 용도 | 중복 제거, 빠른 검색 | 중복 제거 + 순서 유지 | 중복 제거 + 정렬 |

문제에 붙은 설명의 "저장 순서와 무관하게 처리"(HashSet), "저장 순서대로"(LinkedHashSet), "정렬된 순으로"(TreeSet)가 실행 예의 "출력 순서 비교" 결과 그대로이다.

### 5. 사용한 주요 메소드

| 메소드 | 기능 | 사용한 문제 |
|---|---|---|
| `add(e)` | 추가 (중복이면 false) | 전체 |
| `iterator()` / for-each | 순회 | (b) |
| `size()` | 요소 개수 | (c) |
| `clear()` | 전체 삭제 | (d), (e) |
| `isEmpty()` | 비었는지 확인 (`size() == 0`과 같음) | (e) |
| `contains(e)` / `remove(e)` | 포함 여부 확인 / 하나 삭제 | 추가로 알아두면 좋음 |

`HashSet<String>`의 `<String>`은 앞 문제들에서 배운 지네릭이다. 이 Set에는 문자열만 넣을 수 있다는 뜻이다.

## 5. ArrayList 실습 (a) \~ (g)

`12강 실습` · 📄 [`ArrayListPractice.java`](ArrayListPractice.java)

| 문제 | 메소드 | 문제의 실행 결과 |
|---|---|---|
| (a) ArrayList를 생성하고 색상(문자열)을 추가하고 컬렉션을 인쇄하는 Java 프로그램을 작성하시오. | `a()` | `[Red, Green, Orange, White, Black]` |
| (b) ArrayList의 모든 요소를 반복하는 Java 프로그램을 작성하시오. | `b()` | `Red` `Green` `Orange` `White` `Black` (한 줄에 하나씩) |
| (c) 요소를 특정 위치에 추가하는 프로그램을 작성하라. | `c()` | `추가 전 : [Red, Green, Orange, White, Black]`, `추가 후 : [Pink, Red, Green, Orange, White, Yellow, Black]` |
| (d) ArrayList에서 요소를 검색하는 Java 프로그램을 작성하시오. | `d()` | `Original Hash Set: [Red, Green, Orange, White, Black]`, `Found the element Red.` |
| (e) Write a Java program to shuffle elements in an array list. | `e()` | `List before shuffling:` `[Red, Green, Orange, White, Black]` `List after shuffling:` `[White, Orange, Black, Red, Green]` |
| (f) ArrayList의 두 요소를 바꾸는 Java 프로그램을 작성하시오. | `f()` | `Array list before Swap:` Red Green Black White Pink `Array list after swap:` Black Green Red White Pink |
| (g) ArrayList 정렬하기 (아래 빈칸 채우기) | `g()` | 아래 참고 |

(g) 문제는 다음과 같다.

```java
참고 :
//Collections 클래스의 정적 메서드 sort 이용
Collections.sort(list); //오름차순 정렬
Collections.sort(list, Collections.reverseOrder()); //내림차순 정렬
Collections.sort(list, String.CASE_INSENSITIVE_ORDER); //대소문자 구분없이 오름차순
Collections.sort(list, Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER)); // 대소문자 구분없이, 내림차순으로 정렬

// ArrayList의 sort 메서드 이용 시
list.sort(Comparator.naturalOrder());
list.sort(Comparator.reverseOrder());
list.sort(String.CASE_INSENSITIVE_ORDER);
list.sort(Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));

메인 :
public static void main(String[] args) {
    // ArrayList 준비
    ArrayList<Fruit> list = new ArrayList<>();
    list.add(new Fruit("Apple", 2000));
    list.add(new Fruit("Orange", 3000));
    list.add(new Fruit("Banana", 1000));
    // 원본 출력
    System.out.println("원본 : " + list); // [[ Apple: 2000 ], [ Orange: 3000 ], [ Banana: 1000 ]]
    // price순 오름차순으로 정렬
    ____________________
    System.out.println("오름차순 : " + list); // [[ Banana: 1000 ], [ Apple: 2000 ], [ Orange: 3000 ]]
    // price순 내림차순으로 정렬
    ____________________
    System.out.println("내림차순 : " + list); // [[ Orange: 3000 ], [ Apple: 2000 ], [ Banana: 1000 ]]
}
```

원래는 문제마다 `Main` 클래스를 따로 만들었다. 한 파일에서 실행하려고 `a()` \~ `g()` 메소드로 나누고, (g)의 `Fruit`는 `static` 중첩 클래스로 넣었다.

<!-- code: ArrayListPractice.java -->
```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class ArrayListPractice {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
        System.out.println("===== (e) =====");
        e();
        System.out.println("===== (f) =====");
        f();
        System.out.println("===== (g) =====");
        g();
    }

    // (a) ArrayList 를 생성하고 색상(문자열)을 추가하고 컬렉션을 인쇄
    static void a() {
        List<String> list = new ArrayList<String>();   // 변수 타입은 인터페이스(List)로 선언
        list.add("Red");
        list.add("Green");
        list.add("Orange");
        list.add("White");
        list.add("Black");
        System.out.println(list);
    }

    // (b) ArrayList 의 모든 요소를 반복
    static void b() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Orange", "White", "Black"));

//        for (String color : list) {               // 방법 1 : for-each
//            System.out.println(color);
//        }

        for (int i = 0; i < list.size(); i++) {      // 방법 2 : 인덱스 (List 에서만 가능)
            System.out.println(list.get(i));
        }

//        list.forEach(System.out::println);        // 방법 3 : forEach + 메소드 참조
    }

    // (c) 요소를 특정 위치에 추가
    static void c() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Orange", "White", "Black"));
        System.out.println("추가 전 : " + list);

        list.add(0, "Pink");                         // 맨 앞에 추가 → 나머지가 한 칸씩 밀림
        list.add(5, "Yellow");                       // ⚠ White 와 Black 사이는 이제 5번

        System.out.println("추가 후 : " + list);
    }

    // (d) ArrayList 에서 요소를 검색
    static void d() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Orange", "White", "Black"));
        System.out.println("Original Hash Set: " + list);   // "Hash Set" 은 문제 원문의 오타

        if (list.contains("Red")) {
            System.out.println("Found the element Red.");
        } else {
            System.out.println("There is no element Red.");
        }
        System.out.println("indexOf(\"White\") : " + list.indexOf("White") + ", indexOf(\"Blue\") : " + list.indexOf("Blue"));   // 💡 확인용
    }

    // (e) ArrayList 의 요소를 무작위로 섞기
    static void e() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Orange", "White", "Black"));
        System.out.println("List before shuffling:\n" + list);

        Collections.shuffle(list, new Random(42));   // 원래 코드 : Collections.shuffle(list);  (실행마다 결과가 다름)

        System.out.println("List after shuffling:\n" + list);
    }

    // (f) ArrayList 의 두 요소를 바꾸기
    static void f() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Black", "White", "Pink"));

        System.out.println("Array list before Swap:");
        for (String s : list) System.out.println(s);

        Collections.swap(list, 0, 2);

        System.out.println("Array list after swap:");
        for (String s : list) System.out.println(s);

        String temp = list.get(0);                   // 💡 swap 을 직접 쓰면 (다시 원래대로)
        list.set(0, list.get(2));
        list.set(2, temp);
        System.out.println("직접 교환 후 : " + list);
    }

    // (g) ArrayList 정렬하기 : price 순 오름차순 / 내림차순
    static void g() {
        ArrayList<Fruit> list = new ArrayList<>();
        list.add(new Fruit("Apple", 2000));
        list.add(new Fruit("Orange", 3000));
        list.add(new Fruit("Banana", 1000));

        System.out.println("원본 : " + list);

        Collections.sort(list);                                  // 빈칸 1
        System.out.println("오름차순 : " + list);

        Collections.sort(list, Collections.reverseOrder());      // 빈칸 2
        System.out.println("내림차순 : " + list);

        list.sort(Comparator.comparing(Fruit::getName));         // 💡 이름순 (Comparator)
        System.out.println("이름순 : " + list);

        List<String> words = new ArrayList<>(List.of("banana", "Apple", "Cherry"));   // 💡 문자열 정렬
        Collections.sort(words);
        System.out.println("기본 정렬 : " + words);
        Collections.sort(words, String.CASE_INSENSITIVE_ORDER);
        System.out.println("CASE_INSENSITIVE_ORDER : " + words);
        String[] arr = words.toArray(new String[0]);
        Arrays.sort(arr, Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));
        System.out.println("대소문자 구분 없이 내림차순 : " + Arrays.toString(arr));
    }

    static class Fruit implements Comparable<Fruit> {
        private String name;
        private int price;

        public Fruit(String name, int price) {
            this.name = name;
            this.price = price;
        }

        public String getName() {                    // 💡 이름순 정렬(Comparator)용
            return name;
        }

        @Override
        public int compareTo(Fruit other) {          // price 기준 오름차순
            return Integer.compare(this.price, other.price);
        }

        @Override
        public String toString() {
            return "[ " + name + ": " + price + " ]";
        }
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
===== (a) =====
[Red, Green, Orange, White, Black]
===== (b) =====
Red
Green
Orange
White
Black
===== (c) =====
추가 전 : [Red, Green, Orange, White, Black]
추가 후 : [Pink, Red, Green, Orange, White, Yellow, Black]
===== (d) =====
Original Hash Set: [Red, Green, Orange, White, Black]
Found the element Red.
indexOf("White") : 3, indexOf("Blue") : -1
===== (e) =====
List before shuffling:
[Red, Green, Orange, White, Black]
List after shuffling:
[Green, Orange, White, Black, Red]
===== (f) =====
Array list before Swap:
Red
Green
Black
White
Pink
Array list after swap:
Black
Green
Red
White
Pink
직접 교환 후 : [Red, Green, Black, White, Pink]
===== (g) =====
원본 : [[ Apple: 2000 ], [ Orange: 3000 ], [ Banana: 1000 ]]
오름차순 : [[ Banana: 1000 ], [ Apple: 2000 ], [ Orange: 3000 ]]
내림차순 : [[ Orange: 3000 ], [ Apple: 2000 ], [ Banana: 1000 ]]
이름순 : [[ Apple: 2000 ], [ Banana: 1000 ], [ Orange: 3000 ]]
기본 정렬 : [Apple, Cherry, banana]
CASE_INSENSITIVE_ORDER : [Apple, banana, Cherry]
대소문자 구분 없이 내림차순 : [Cherry, banana, Apple]
```

### (a) 생성 · 추가 · 인쇄

- `List<String> list = new ArrayList<>();`처럼 **변수 타입을 인터페이스(`List`)로 선언**하는 것이 일반적이다. 나중에 `LinkedList`로 바꿔도 이 줄만 고치면 된다.
- HashSet과 달리 ArrayList는 **넣은 순서를 그대로 유지**한다.

### (b) 모든 요소 반복

| 방법 | 코드 |
|---|---|
| 1. for-each | `for (String color : list) System.out.println(color);` |
| 2. 인덱스 for 문 (풀이) | `for (int i = 0; i < list.size(); i++) System.out.println(list.get(i));` |
| 3. forEach + 메소드 참조 | `list.forEach(System.out::println);` |

- 방법 2의 인덱스 for 문은 HashSet에서는 쓸 수 없다. 인덱스가 있는 **List에서만** 가능한 방법이다.

> 💡 **참고:** `List.of(...)`는 Java 9 이상에서 쓸 수 있다. 이 메소드가 만든 리스트는 수정할 수 없으므로(`add`하면 `UnsupportedOperationException`) `new ArrayList<>(List.of(...))`로 감싸서 수정 가능한 리스트로 만들었다.

### (c) 특정 위치에 추가: `add(index, e)`

> ⚠ **주의: 인덱스가 5인 이유** — 원래 리스트에서 White와 Black 사이는 4번이다. 하지만 Pink를 먼저 맨 앞에 넣으면서 모든 요소가 한 칸씩 밀렸다.

| 단계 | 0 | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|---|
| 처음 | Red | Green | Orange | White | Black | | |
| `add(0, "Pink")` 후 | **Pink** | Red | Green | Orange | White | Black | |
| `add(5, "Yellow")` 후 | Pink | Red | Green | Orange | White | **Yellow** | Black |

Yellow를 먼저 넣는다면 `add(4, "Yellow")`를 먼저 하고 그다음에 `add(0, "Pink")`를 하면 된다. 이것이 [참고](#참고-arraylist와-linkedlist의-구조)에서 설명한 **ArrayList 중간 삽입이 O(n)인 이유**이다. `add(0, ...)`를 하면 뒤의 요소를 전부 한 칸씩 밀어야 한다.

### (d) 검색: `contains()` · `indexOf()`

| 메소드 | 반환값 |
|---|---|
| `contains(o)` | 있으면 `true`, 없으면 `false` |
| `indexOf(o)` | 처음 나오는 위치. 없으면 `-1` |
| `lastIndexOf(o)` | 마지막으로 나오는 위치 |

- 세 메소드 모두 내부에서 **`equals()`로 비교**한다. 3번 문제에서 배운 원리이다.
- 처음부터 하나씩 확인하므로 O(n)이다. HashSet의 `contains()`는 O(1)이라서, 검색이 많으면 HashSet이 훨씬 빠르다.
- 출력 문구의 "Hash Set"은 문제 원문의 오타이다. 결과를 맞추려고 그대로 두었다.

### (e) 섞기: `Collections.shuffle()`

- `Collections.shuffle(list)`는 리스트를 **무작위 순서로 섞는다.** 그래서 결과는 매번 다르다(문제의 결과와 같지 않아도 정상이다).
- 같은 결과를 다시 만들려면 시드를 고정한다: `Collections.shuffle(list, new Random(42));`. 이 파일은 실행 결과를 README와 맞추려고 시드를 고정하였다.

### (f) 두 요소 바꾸기: `Collections.swap()`

`Collections.swap(list, 0, 2)`는 0번(Red)과 2번(Black)을 바꾼다. 같은 일을 직접 쓰면 다음과 같다.

```java
String temp = list.get(0);
list.set(0, list.get(2));
list.set(2, temp);
// 한 줄 버전 : list.set(2, list.set(0, list.get(2)));
```

한 줄 버전은 `set()`이 **바꾸기 전 값을 돌려준다**는 점을 이용한 것이다.

### (g) 정렬: `Comparable`

**빈칸 정답**

1. `Collections.sort(list);`
2. `Collections.sort(list, Collections.reverseOrder());`

(`list.sort(Comparator.naturalOrder());`, `list.sort(Comparator.reverseOrder());`도 정답이다.)

**문제의 핵심:** `Collections.sort(list)`는 **요소끼리 크기를 비교할 수 있어야** 동작한다. `String`이나 `Integer`는 이미 비교 방법이 정해져 있지만, 직접 만든 `Fruit`는 무엇을 기준으로 비교할지 정해져 있지 않다. 그래서 **`Comparable` 인터페이스를 구현해서 "price로 비교한다"고 알려 줘야 한다.** `Comparable`을 구현하지 않으면 `Collections.sort(list)`는 컴파일 오류가 난다. 강의의 `TreeSet<Cat>`, `PriorityQueue<Cat>`도 같은 이유로 `Cat`이 `Comparable`을 구현한다. → 강의 노트 [12-2 TreeSet](../../1-lecture/12-2-collections-iterator-set.md) · [12-4 PriorityQueue](../../1-lecture/12-4-queue-priorityqueue-linkedlist.md)

**`compareTo()` 규칙:** `a.compareTo(b)`의 반환값은 다음 뜻을 가진다.

| 반환값 | 의미 | 정렬 결과 |
|---|---|---|
| 음수 | a < b | a가 앞으로 |
| 0 | a == b | 순서 유지 |
| 양수 | a > b | a가 뒤로 |

```java
return this.price - other.price;                  // 이렇게도 많이 쓰지만
return Integer.compare(this.price, other.price);  // 이 방식이 더 안전함
```

- 뺄셈 방식은 값이 아주 크면 **정수 오버플로**로 부호가 뒤집힐 수 있다. 그래서 `Integer.compare()`를 권장한다.
- `Collections.reverseOrder()`는 `compareTo()`의 결과를 **뒤집은 비교 기준**을 만든다. 그래서 `Comparable`만 구현하면 내림차순은 따로 만들 필요가 없다.

**`toString()`을 재정의한 이유:** 재정의하지 않으면 `Fruit@1b6d3586`처럼 주소값이 출력된다. `System.out.println(list)`를 하면 ArrayList가 각 요소의 `toString()`을 호출해서 `[ ... ]`로 묶어 출력한다.

**문자열 정렬 방법 정리 (문제의 참고)**

| 코드 | 결과 |
|---|---|
| `Collections.sort(list)` | 오름차순 |
| `Collections.sort(list, Collections.reverseOrder())` | 내림차순 |
| `Collections.sort(list, String.CASE_INSENSITIVE_ORDER)` | 대소문자 구분 없이 오름차순 |
| `Collections.sort(list, Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER))` | 대소문자 구분 없이 내림차순 |

- `list.sort(...)`는 Java 8에서 추가된 List의 메소드이다. 기능은 `Collections.sort`와 같다. 다만 비교 기준을 항상 직접 넘겨야 해서, 기본 정렬도 `Comparator.naturalOrder()`처럼 써야 한다.
- **대소문자 구분이 왜 중요할까?** 기본 정렬은 문자 코드 순서이다. 대문자(A = 65)가 소문자(a = 97)보다 작다. 그래서 `["banana", "Apple", "Cherry"]`를 기본 정렬하면 `[Apple, Cherry, banana]`(대문자가 모두 앞으로)가 되고, `CASE_INSENSITIVE_ORDER`로 정렬하면 사람이 기대하는 사전순 `[Apple, banana, Cherry]`가 된다.

**Comparable vs Comparator**

| | Comparable | Comparator |
|---|---|---|
| 위치 | 클래스 **안에** 구현 (`compareTo`) | 클래스 **밖에서** 따로 정의 (`compare`) |
| 기준 개수 | 하나 (기본 정렬 기준) | 여러 개 만들 수 있음 |
| 예 | `Fruit implements Comparable<Fruit>` | `String.CASE_INSENSITIVE_ORDER` |

이름순 정렬을 추가하고 싶다면 `Fruit`를 고치지 않고 Comparator로 만들면 된다: `list.sort(Comparator.comparing(Fruit::getName));`. 이렇게 하려면 `Fruit`에 `getName()`이 있어야 한다.

### 사용한 메소드 정리

| 메소드 | 기능 | 문제 | 시간 복잡도 |
|---|---|:-:|---|
| `add(e)` | 끝에 추가 | a | 분할 상환 O(1) |
| `add(i, e)` | i번 위치에 추가 | c | O(n) |
| `get(i)` / `set(i, e)` | 조회 / 교체 | b, f | O(1) |
| `contains(o)` / `indexOf(o)` | 검색 | d | O(n) |
| `Collections.shuffle(list)` | 무작위로 섞기 | e | O(n) |
| `Collections.swap(list, i, j)` | 두 요소 교환 | f | O(1) |
| `Collections.sort(list)` | 정렬 | g | O(n log n) |

> ⚠ **주의:** `Collections`(끝에 s가 붙음)는 **컬렉션을 다루는 static 메소드를 모아 둔 도구 클래스**이다. `Collection`(s 없음)은 List와 Set의 상위 **인터페이스**이므로 서로 다른 것이다.

---

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](README.md)** · [📮 과제](../../4-assignment/collections1/README.md)

[◀ 12주차 퀴즈](../../2-quiz/README.md) · 다음: [12주차 실습 · collections2 ▶](../collections2/README.md)
