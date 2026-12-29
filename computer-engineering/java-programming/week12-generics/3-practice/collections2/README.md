# 12주차 실습 · collections2

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../collections1/README.md)** · [📮 과제](../../4-assignment/collections1/README.md)

[◀ 12주차 실습 · collections1](../collections1/README.md) · 다음: [12주차 과제 · collections1 ▶](../../4-assignment/collections1/README.md)

| 파일 | 내용 |
|---|---|
| [LinkedListPractice.java](#1-linkedlist-실습-a--d) | 1. LinkedList 실습 (a) \~ (d): 반복 · `listIterator(1)` · `addFirst` / `addLast` / `add(i, e)` · `peekFirst` (Deque 메소드 비교) |
| [PriorityQueuePractice.java](#2-priorityqueue-실습-a--d) | 2. PriorityQueue 실습 (a) \~ (d): 최소 힙과 출력 순서(⚠ `println`은 정렬 순서가 아님) · `addAll` · `clear` · `contains` |
| [EventQueueTest.java](#3-시작-시간-순서대로-이벤트-처리-priorityqueue-e) | 3. 시작 시간 순서대로 이벤트 처리 (PriorityQueue (e)): Comparable / Comparator 클래스 / 익명 클래스 / `Comparator.comparing` (⚠ 무한 재귀 `compareTo`) |

원래는 문제마다 이클립스에서 `Main` 클래스를 따로 만들었다(문제의 코드 일부에는 `Exercise2`, `Exercise3` 등으로 되어 있다). 한 파일에서 실행하려고 소문제를 `a()`, `b()` … 메소드로 나누었다.

---

## 1. LinkedList 실습 (a) \~ (d)

`12강 실습` · 📄 [`LinkedListPractice.java`](LinkedListPractice.java)

| 문제 | 메소드 | 문제의 실행 결과 |
|---|---|---|
| (a) LinkedList를 생성하고 색상을 이 LinkedList에 추가한 후 LinkedList의 모든 요소를 반복하는 Java 프로그램을 작성하시오. | `a()` | Red Green Black White Pink (한 줄에 하나씩) |
| (b) 지정된 위치에서부터 LinkedList의 모든 요소를 반복하는 Java 프로그램을 작성하시오. | `b()` | Green Black White Pink (한 줄에 하나씩) |
| (c) LinkedList의 첫 번째 위치와 마지막 위치에 요소를 삽입하는 Java 프로그램을 작성하시오. | `c()` | `Original linked list:[Red, Green, Black]`, `After adding at the first and the last : [White, Red, Green, Black, Pink]`, `After adding at the second : [White, Yellow, Red, Green, Black, Pink]` |
| (d) LinkedList의 첫 번째 요소를 검색하지만 제거하지는 않는 Java 프로그램을 작성하시오. | `d()` | `Original linked list: [Red, Green, Black, White, Pink]`, `First element in the list: Red`, `Original linked list: [Red, Green, Black, White, Pink]` |

문제에는 다음과 같은 코드 일부가 주어졌다((b)의 예).

```java
import java.util.LinkedList;
import java.util.Iterator;
public class Exercise3 {
  public static void main(String[] args) {
    // create an empty linked list
    LinkedList<String> l_list = new LinkedList<String>();
    // use add() method to add values in the linked list
    l_list.add("Red");
    l_list.add("Green");
    l_list.add("Black");
    l_list.add("White");
    l_list.add("Pink");
    // set Iterator at specified index
    ....

    // print list from second position
    ...
  }
}
```

(c)의 문제 아래에는 다음 영어 메모가 붙어 있다.

> % The difference is what happens when the addition fails, due to a queue capacity restriction:
> .addFirst() throws an (unchecked) exception.
> .offerFirst() returns false.

<!-- code: LinkedListPractice.java -->
```java
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

public class LinkedListPractice {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
    }

    // (a) LinkedList 를 생성하고 색상을 추가한 후 모든 요소를 반복
    static void a() {
        LinkedList<String> l_list = new LinkedList<String>();   // 빈 연결 리스트 (first = null, last = null)

        l_list.add("Red");                           // 맨 끝(last)에 새 노드를 연결
        l_list.add("Green");
        l_list.add("Black");
        l_list.add("White");
        l_list.add("Pink");

        for (String element : l_list) {              // 방법 1 : for-each (다음 노드의 참조를 따라감)
            System.out.println(element);
        }

        System.out.println("-- Iterator --");       // 방법 2 : Iterator
        Iterator<String> it = l_list.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    // (b) 지정된 위치에서부터 LinkedList 의 모든 요소를 반복
    static void b() {
        LinkedList<String> l_list = new LinkedList<String>();
        l_list.add("Red");
        l_list.add("Green");
        l_list.add("Black");
        l_list.add("White");
        l_list.add("Pink");

        // set Iterator at specified index
        Iterator<String> p = l_list.listIterator(1);   // 인덱스 1 직전에 커서를 놓은 반복자 (ListIterator → Iterator 업캐스팅)

        // print list from second position
        while (p.hasNext()) {
            System.out.println(p.next());
        }

        System.out.println("-- 역순 (ListIterator.previous) --");   // 💡 ListIterator 는 뒤로도 이동할 수 있다
        ListIterator<String> back = l_list.listIterator(l_list.size());
        while (back.hasPrevious()) {
            System.out.print(back.previous() + " ");
        }
        System.out.println();
    }

    // (c) LinkedList 의 첫 번째 위치와 마지막 위치(그리고 두 번째 위치)에 요소를 삽입
    static void c() {
        LinkedList<String> l_list = new LinkedList<String>();
        l_list.add("Red");
        l_list.add("Green");
        l_list.add("Black");
        System.out.println("Original linked list:" + l_list);

        // Add an element at the beginning
        l_list.addFirst("White");

        // Add an element at the end of list
        l_list.addLast("Pink");
        System.out.println("After adding at the first and the last : " + l_list);

        // Add an element at the specified position
        l_list.add(1, "Yellow");
        System.out.println("After adding at the second : " + l_list);

        System.out.println("offerFirst(\"Blue\") : " + l_list.offerFirst("Blue") + " → " + l_list);   // 💡 확인용
    }

    // (d) LinkedList 의 첫 번째 요소를 검색하지만 제거하지는 않기
    static void d() {
        LinkedList<String> c1 = new LinkedList<String>();
        c1.add("Red");
        c1.add("Green");
        c1.add("Black");
        c1.add("White");
        c1.add("Pink");
        System.out.println("Original linked list: " + c1);

        // Retrieve but does not remove, the first element of a linked list
        String x = c1.peekFirst();
        System.out.println("First element in the list: " + x);
        System.out.println("Original linked list: " + c1);

        String y = c1.pollFirst();                   // 💡 비교 : poll 은 꺼내면서 삭제한다
        System.out.println("pollFirst() : " + y + " → " + c1);

        LinkedList<String> empty = new LinkedList<>();   // 💡 빈 리스트에서의 차이
        System.out.println("빈 리스트 peekFirst() : " + empty.peekFirst());
        try {
            empty.getFirst();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("빈 리스트 getFirst() : " + e.getClass().getSimpleName());
        }
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
===== (a) =====
Red
Green
Black
White
Pink
-- Iterator --
Red
Green
Black
White
Pink
===== (b) =====
Green
Black
White
Pink
-- 역순 (ListIterator.previous) --
Pink White Black Green Red 
===== (c) =====
Original linked list:[Red, Green, Black]
After adding at the first and the last : [White, Red, Green, Black, Pink]
After adding at the second : [White, Yellow, Red, Green, Black, Pink]
offerFirst("Blue") : true → [Blue, White, Yellow, Red, Green, Black, Pink]
===== (d) =====
Original linked list: [Red, Green, Black, White, Pink]
First element in the list: Red
Original linked list: [Red, Green, Black, White, Pink]
pollFirst() : Red → [Green, Black, White, Pink]
빈 리스트 peekFirst() : null
빈 리스트 getFirst() : NoSuchElementException
```

### (a) 생성 → 추가 → 반복

**① 생성:** `new LinkedList<String>()`은 메모리에 **비어 있는** LinkedList 객체를 하나 만든다. 이때 내부 상태는 `first = null`(맨 앞 노드 없음), `last = null`(맨 뒤 노드 없음), `size = 0`이다. `<String>`은 각 노드에 들어갈 데이터 타입을 문자열로 고정한다(지네릭).

**② 추가(`add()`의 내부 동작):** `add()`는 리스트의 **맨 끝(`last`)에 새 노드를 연결**한다.

```text
l_list.add("Red");     first, last ──▶ [null | "Red" | null]

l_list.add("Green");   first ──▶ [null | "Red" | ●] ◀──▶ [● | "Green" | null] ◀── last
                       (기존 last 였던 "Red"의 next 가 "Green"을, "Green"의 prev 가 "Red"를 가리키고, last 가 "Green"으로 바뀐다)

Pink 까지 추가 후      first ──▶ [Red] ◀─▶ [Green] ◀─▶ [Black] ◀─▶ [White] ◀─▶ [Pink] ◀── last
```

이 과정에서 ArrayList처럼 배열 크기를 늘리거나 기존 데이터를 복사하는 일은 **한 번도 일어나지 않는다.** 매번 새 노드 하나를 만들고 `last`의 참조만 연결한다. → [collections1의 참고](../collections1/README.md#참고-arraylist와-linkedlist의-구조)

**③ 반복:** for-each 문(`for (String element : l_list)`)은 `first`가 가리키는 "Red"를 꺼내 출력하고, "Red"가 알고 있는 다음 참조(`next`)를 따라 "Green"으로 이동하는 식으로, "Pink"의 다음 참조가 `null`인 것을 확인하면 끝난다. **처음부터 끝까지 딱 한 번만 훑고 지나간다.**

> ⚠ **주의:** `for (int i = 0; i < l_list.size(); i++) System.out.println(l_list.get(i));`도 결과는 같지만 LinkedList의 단점을 정면으로 건드리는 코드이다. LinkedList는 인덱스로 접근할 때마다 처음부터 순차 탐색을 한다(i = 0 → Red, i = 1 → Red → Green, i = 2 → Red → Green → Black …). 요소가 많으면 불필요한 탐색을 반복하므로, LinkedList의 모든 요소를 반복할 때는 **향상된 for 문이나 Iterator를 쓰는 것이 정석이다.** (퀴즈 4번)

### (b) 지정된 위치부터 반복: `listIterator(index)`

(a)의 향상된 for 문은 무조건 맨 첫 번째 요소(인덱스 0)부터 시작한다. 중간부터 시작하는 기능이 없다. (b)는 "Red"를 건너뛰고 **두 번째 요소인 "Green"부터** 출력해야 하므로, 시작 위치를 지정할 수 있는 `listIterator(인덱스)`와 Iterator를 쓰는 것이 핵심이다. 주어진 코드에 `import java.util.Iterator;`가 미리 적혀 있는 것이 힌트이다.

- **인덱스는 0부터 시작한다.** 주석의 "print list from second position"(두 번째 위치부터 출력)은 **인덱스 1부터** 시작하라는 뜻이다.

| 위치 | 첫 번째 | 두 번째 | 세 번째 | 네 번째 | 다섯 번째 |
|---|---|---|---|---|---|
| 인덱스 | 0 | 1 | 2 | 3 | 4 |
| 값 | Red | **Green** | Black | White | Pink |

- **Iterator(반복자):** 컬렉션의 요소를 하나씩 꺼내 읽어 주는 "책갈피(커서)" 같은 객체이다. `hasNext()`는 현재 커서 위치에서 다음에 읽을 요소가 남아 있는지 확인하고, `next()`는 커서를 한 칸 이동시키면서 지나간 요소의 값을 돌려준다. → 강의 노트 [12-2](../../1-lecture/12-2-collections-iterator-set.md)
- **`iterator()` vs `listIterator(int index)`:** `l_list.iterator()`는 무조건 맨 처음(인덱스 0 직전)에 커서를 놓는다. `l_list.listIterator(1)`은 **지정한 인덱스(1) 직전에** 커서를 놓는다.
  ```text
  커서 시작 위치 (listIterator(1))
                ▼
  [Red(0)] ◀─▶ [Green(1)] ◀─▶ [Black(2)] ◀─▶ [White(3)] ◀─▶ [Pink(4)]
  ```
  `listIterator(1)`을 호출하면 LinkedList가 내부적으로 인덱스 1의 위치까지 딱 한 번 이동해 커서를 세팅하고, 그 뒤로는 `next()`를 부를 때마다 참조만 따라가며 Green → Black → White → Pink 순서로 출력한다.

| 회차 | `p.hasNext()` | `p.next()` |
|:-:|---|---|
| 1 | true (Green 있음) | "Green" 출력 후 다음으로 이동 |
| 2 | true (Black 있음) | "Black" |
| 3 | true (White 있음) | "White" |
| 4 | true (Pink 있음) | "Pink" |
| 5 | false (더 이상 없음) | while 문 종료 |

- **인터페이스 상속과 다형성:** `l_list.listIterator(1)`은 사실 `Iterator`가 아니라 **`ListIterator`** 타입의 객체를 돌려준다. 그런데도 `ListIterator`를 import하지 않고 `Iterator<String> p = l_list.listIterator(1);`처럼 `Iterator` 변수에 담을 수 있다. `ListIterator` 인터페이스는 `Iterator` 인터페이스를 상속(`extends`)받아 만들어졌기 때문이다. 부모 타입(`Iterator`)의 변수에 자식 타입(`ListIterator`)의 객체를 담는 업캐스팅이다(10강). 이 문제에서는 앞으로만 이동하면 충분하므로 부모 타입으로 받아서 쓴다.

| 구분 | Iterator | ListIterator |
|---|---|---|
| 사용 가능 대상 | 모든 컬렉션 (List, Set 등) | List 계열만 (ArrayList, LinkedList) |
| 이동 방향 | 단방향 (앞으로만 `next()`) | 양방향 (앞으로 `next()`, 뒤로 `previous()`) |
| 시작 위치 지정 | 불가능 (항상 0부터) | 가능 (`listIterator(index)`) |
| 요소 수정/추가 | 삭제(`remove`)만 가능 | 삭제(`remove`), 수정(`set`), 추가(`add`) 모두 가능 |

- "LinkedList를 역순으로 출력하시오" 같은 문제라면 `ListIterator`의 `hasPrevious()`와 `previous()`(또는 `descendingIterator()`)를 쓴다(실행 예의 "역순" 부분).
- `listIterator(index)`에 넣을 수 있는 인덱스는 `0` 이상 `l_list.size()` 이하이다. `listIterator(-1)`이나 `listIterator(6)`처럼 범위를 벗어나면 `IndexOutOfBoundsException`이 난다. `listIterator(5)`처럼 `size()`와 같은 값을 넣으면 맨 끝 요소 뒤에 커서가 놓이므로 오류가 나지 않는다. 역순 탐색을 시작할 때 이렇게 쓴다.
- 옛날 예제 코드에서는 `Iterator p = l_list.listIterator(1);`처럼 `<String>`을 빼고 쓰기도 한다(raw type). 동작은 하지만 타입 안정성을 위해 `Iterator<String>`처럼 지네릭 타입을 명시하는 것이 정석이다.

### (c) 처음 · 끝 · 중간에 삽입

실행 결과를 보면 총 3번의 변화가 일어난다. 초기 상태 `[Red, Green, Black]` → 맨 앞에 "White", 맨 뒤에 "Pink" 추가 → 두 번째 위치(**인덱스 1**)에 "Yellow" 추가.

| 메소드 | 동작 | 시간 복잡도 |
|---|---|---|
| `addFirst(e)` | 리스트의 가장 앞(`first`)에 새 노드를 연결한다. 기존 `first`였던 "Red"의 앞에 "White"를 붙이고 `first` 참조만 "White"로 바꾼다. | O(1) (데이터가 100만 개여도 단번에 끝난다. ArrayList는 맨 앞에 넣으면 100만 개를 다 뒤로 밀어야 해서 느리다.) |
| `addLast(e)` | 리스트의 가장 뒤(`last`)에 새 노드를 연결한다. `add("Pink")`도 맨 뒤에 추가하므로 결과는 같지만, "명시적으로 맨 뒤에 넣는다"는 의도를 드러낼 때 `addLast()`를 쓴다. | O(1) |
| `add(int index, E e)` | 인덱스 1 자리에 "Yellow"를 끼워 넣는다. 기존의 "Red"가 사라지는(덮어쓰는) 것이 아니라, "White"와 "Red" 사이에 들어가고 "Red"부터 뒤 요소들의 인덱스가 자동으로 1씩 밀린다. | 위치 탐색 O(n) + 연결 변경 O(1) |

```text
[삽입 전]                   [White(0)] ◀──────────────▶ [Red(1)] ◀─▶ [Green(2)] ◀─▶ [Black(3)] ◀─▶ [Pink(4)]
[add(1, "Yellow") 실행 후]  [White(0)] ◀─▶ [Yellow(1)] ◀─▶ [Red(2)] ◀─▶ [Green(3)] ◀─▶ [Black(4)] ◀─▶ [Pink(5)]
```

연결선(`prev`, `next`)만 쏙 바꿔 주면 끝난다. 단, 인덱스 1 위치를 찾아가는 데는 순차 탐색이 필요하다.

**영어 메모 해석: `addFirst` vs `offerFirst`** — "차이점은 **큐의 용량 제한 때문에 추가에 실패했을 때** 어떤 일이 일어나는가이다. `addFirst()`는 unchecked 예외를 발생시키고, `offerFirst()`는 `false`를 반환한다."

- 자바의 LinkedList는 `List`뿐 아니라 양쪽 끝에서 넣고 뺄 수 있는 **`Deque`(Double-Ended Queue, 덱)** 인터페이스도 구현하고 있다. Deque를 구현한 클래스 중에는 최대 저장 개수가 정해진(용량 제한이 있는) 큐도 있다(예: 최대 크기를 10으로 설정한 `LinkedBlockingDeque`).
- 공간이 꽉 찼을 때 `addFirst()` / `addLast()`(반환형 `void`)는 `IllegalStateException`을 던진다. `offerFirst()` / `offerLast()`(반환형 `boolean`)는 성공하면 `true`, 실패하면 예외 대신 `false`를 돌려준다.
- LinkedList 자체는 크기(용량) 제한이 없다(메모리가 허용하는 한 추가 가능). 그래서 LinkedList에서는 `addFirst()`와 `offerFirst()`가 실패할 일이 없어 사실상 똑같이 동작하지만, Deque 인터페이스의 규칙 때문에 두 메소드가 모두 제공된다.
- **Unchecked 예외:** `RuntimeException`을 상속받은 예외로, 컴파일러가 예외 처리를 강제하지 않는다(11강). 그래서 `addFirst()`를 쓸 때 굳이 try-catch로 감싸지 않아도 컴파일이 된다.

**Deque 메소드 비교 (큐·덱을 배울 때 꼭 알아두면 좋은 짝꿍 표)**

| 동작 | 실패 시 예외 발생 | 실패 시 특수값(`false` / `null`) 반환 |
|---|---|---|
| 맨 앞 삽입 | `addFirst(e)` | `offerFirst(e)` |
| 맨 뒤 삽입 | `addLast(e)` | `offerLast(e)` |
| 맨 앞 삭제 | `removeFirst()` | `pollFirst()` |
| 맨 뒤 삭제 | `removeLast()` | `pollLast()` |
| 맨 앞 조회 | `getFirst()` | `peekFirst()` |
| 맨 뒤 조회 | `getLast()` | `peekLast()` |

- **반복문 없이 출력했는데 `[Red, Green, Black]`이 나오는 이유:** 문자열과 객체를 `+`로 연결하면 자바가 내부적으로 `l_list.toString()`을 호출한다. LinkedList의 조상 클래스(`AbstractCollection`)에 모든 요소를 `[요소1, 요소2, ...]` 형태로 만드는 `toString()`이 재정의되어 있다.
- **메소드 오버로딩:** `l_list.add("Red")`(매개변수 1개, 맨 뒤에 추가)와 `l_list.add(1, "Yellow")`(매개변수 2개, 지정 인덱스에 추가)는 이름이 같고 매개변수가 다른 메소드이다(7강).

### (d) 첫 번째 요소를 제거하지 않고 조회: `peekFirst()`

큐나 스택 같은 자료구조에서 맨 앞의 데이터를 확인하는 작업은 두 가지로 나뉜다.

1. **꺼내기(`poll`, `pop`, `remove`):** 첫 번째 값을 가져오면서 리스트에서 **삭제**한다.
2. **엿보기(`peek`, `getFirst`):** 첫 번째 값이 무엇인지 **확인만** 하고 리스트는 그대로 둔다.

문제의 실행 결과는 첫 번째 요소(Red)를 출력한 뒤 마지막 줄에 원본 리스트를 한 번 더 출력하여 "Red"가 지워지지 않고 그대로 남아 있음을 보여 준다.

- **`peekFirst()`:** 영어로 peek은 "몰래 살짝 엿보다"는 뜻이다. 문제 코드의 주석(`// Retrieve but does not remove, the first element ...`)은 자바 공식 문서에 적힌 `peekFirst()`의 설명 그대로이다. LinkedList는 항상 맨 앞 노드를 가리키는 `first` 참조를 따로 들고 있어서, 탐색할 필요도 없이 `first` 노드의 값만 읽어 온다(O(1)). 노드나 참조를 건드리지 않으므로 리스트 상태는 그대로 유지된다.
- **`peekFirst()` vs `pollFirst()`:** `peekFirst()`는 "Red"를 돌려주고 리스트를 그대로 두지만, `pollFirst()`는 "Red"를 돌려주면서 삭제한다(`[Green, Black, White, Pink]`). 데이터를 단순히 확인만 할 때는 `peek` 계열, 꺼내서 처리하고 없애야 할 때는 `poll` / `remove` 계열을 쓴다.

**첫 번째 요소를 제거하지 않고 조회하는 방법** — 데이터가 있을 때는 모두 "Red"를 돌려주지만, **리스트가 비어 있을 때**의 동작이 다르다((c)의 `addFirst` vs `offerFirst`와 같은 원리이다).

| 메소드 | 소속 인터페이스 | 리스트가 비어 있을 때 | 특징 |
|---|---|---|---|
| `peekFirst()` | Deque | `null` 반환 (안전함) | 맨 앞 요소 조회임을 명확히 표현 (이 문제의 정석) |
| `peek()` | Queue | `null` 반환 (안전함) | `peekFirst()`와 내부 동작이 같음 |
| `getFirst()` | Deque | `NoSuchElementException` 예외 | 빈 리스트일 때 에러를 내야 하는 상황에서 사용 |
| `element()` | Queue | `NoSuchElementException` 예외 | `getFirst()`와 동작이 같음 |
| `get(0)` | List | `IndexOutOfBoundsException` 예외 | 인덱스 기반 조회 방식 |

마지막 요소를 제거하지 않고 조회하려면 `c1.peekLast()`(또는 `c1.getLast()`)를 쓴다.

> 💡 **참고: `import java.util.*;`** — (a) \~ (c)에서는 `import java.util.LinkedList;`처럼 클래스 이름을 정확히 적었는데, (d)의 문제 코드에는 `import java.util.*;`라고 적혀 있다. `*`는 java.util 패키지 안에 들어 있는 모든 클래스(LinkedList, ArrayList, Iterator, Scanner 등)를 한꺼번에 불러오겠다는 뜻이다. 자주 틀리는 상식 두 가지:
> 1. **하위 패키지는 포함되지 않는다.** `java.util.*`를 써도 `java.util.regex`나 `java.util.concurrent` 같은 하위 패키지의 클래스는 불러와지지 않는다.
> 2. **프로그램 실행 속도가 느려지지 않는다.** import는 컴파일러가 코드에서 클래스 위치를 찾을 때만 참고하는 안내서일 뿐이고, 실제 실행 파일에는 사용한 클래스만 연결되므로 실행 성능 차이는 없다. 다만 실무에서는 코드 가독성과 이름 충돌(실습 collections1 2번의 `Queue`)을 막기 위해 클래스 이름을 하나씩 명시하는 편을 선호한다.

## 2. PriorityQueue 실습 (a) \~ (d)

`12강 실습` · 📄 [`PriorityQueuePractice.java`](PriorityQueuePractice.java)

| 문제 | 메소드 | 문제의 실행 결과 |
|---|---|---|
| (a) 우선순위 큐를 생성하고, 색상(문자열)을 추가하고, 우선순위 큐의 요소를 인쇄하는 Java 프로그램을 작성하시오. Red, Green, Orange, White, Black 순으로 추가 | `a()` | `Elements of the Priority Queue:` `[Black, Green, Orange, White, Red]` |
| (b) 두 번째 우선순위 큐의 모든 요소를 첫 번째 우선순위 큐에 추가하는 Java 프로그램을 작성하시오. | `b()` | `Priority Queue1: [Green, Red, Orange]`, `Priority Queue2: [Black, White, Pink]`, `New Priority Queue1: [Black, Green, Orange, Red, White, Pink]` |
| (c) 우선순위 큐에서 모든 요소를 제거하는 Java 프로그램을 작성하시오. | `c()` | `Original Priority Queue: [Black, Red, Green, White]`, `The New Priority Queue: []` |
| (d) 두 개의 우선순위 큐를 비교하는 Java 프로그램을 작성하십시오. 첫째 큐의 값이 두 번째 큐에 존재하면 Yes, 그렇지 않으면 No | `d()` | `First Priority Queue: [Black, Red, Green, White]`, `Second Priority Queue: [Black, Orange, Pink, Red]`, Yes Yes No No |

<!-- code: PriorityQueuePractice.java -->
```java
import java.util.Collections;
import java.util.PriorityQueue;

public class PriorityQueuePractice {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
    }

    // (a) 우선순위 큐를 생성하고 색상(문자열)을 추가하고 요소를 인쇄 (Red, Green, Orange, White, Black 순으로 추가)
    static void a() {
        PriorityQueue<String> queue = new PriorityQueue<String>();
        queue.add("Red");
        queue.add("Green");
        queue.add("Orange");
        queue.add("White");
        queue.add("Black");

        System.out.println("Elements of the Priority Queue: ");
        System.out.println(queue);                   // 힙 내부 배열 순서 (정렬된 순서가 아님)

        System.out.print("poll() 로 꺼낸 순서 : ");   // 💡 확인용 : 꺼낼 때마다 가장 작은 값이 나온다
        while (!queue.isEmpty()) {
            System.out.print(queue.poll() + " ");
        }
        System.out.println();

        PriorityQueue<String> maxQueue = new PriorityQueue<>(Collections.reverseOrder());   // 💡 최대 힙
        maxQueue.add("Red"); maxQueue.add("Green"); maxQueue.add("White");
        System.out.println("reverseOrder() 의 peek() : " + maxQueue.peek());
    }

    // (b) 두 번째 우선순위 큐의 모든 요소를 첫 번째 우선순위 큐에 추가
    static void b() {
        PriorityQueue<String> queue1 = new PriorityQueue<String>();
        queue1.add("Red");
        queue1.add("Green");
        queue1.add("Orange");
        System.out.println("Priority Queue1: " + queue1);

        PriorityQueue<String> queue2 = new PriorityQueue<String>();
        queue2.add("Pink");
        queue2.add("White");
        queue2.add("Black");
        System.out.println("Priority Queue2: " + queue2);

        // adding queue2 to queue1
        queue1.addAll(queue2);
        System.out.println("New Priority Queue1: " + queue1);
        System.out.println("(queue2 는 그대로 : " + queue2 + ")");   // 💡 확인용 : 이동이 아니라 복사
    }

    // (c) 우선순위 큐에서 모든 요소를 제거
    static void c() {
        PriorityQueue<String> pq1 = new PriorityQueue<String>();
        pq1.add("Red");
        pq1.add("Green");
        pq1.add("Black");
        pq1.add("White");
        System.out.println("Original Priority Queue: " + pq1);

        // Removing all the elements from the Priority Queue
        pq1.clear();
        System.out.println("The New Priority Queue: " + pq1);
    }

    // (d) 두 개의 우선순위 큐를 비교 : 첫째 큐의 값이 두 번째 큐에 존재하면 Yes, 그렇지 않으면 No
    static void d() {
        PriorityQueue<String> pq1 = new PriorityQueue<String>();
        pq1.add("Red");
        pq1.add("Green");
        pq1.add("Black");
        pq1.add("White");
        System.out.println("First Priority Queue: " + pq1);

        PriorityQueue<String> pq2 = new PriorityQueue<String>();
        pq2.add("Red");
        pq2.add("Pink");
        pq2.add("Black");
        pq2.add("Orange");
        System.out.println("Second Priority Queue: " + pq2);

        // comparison output in Priority Queue
        for (String element : pq1) {                 // 힙 내부 배열 순서 [Black, Red, Green, White] 로 돈다
            System.out.println(pq2.contains(element) ? "Yes" : "No");
        }

        PriorityQueue<String> common = new PriorityQueue<>(pq1);   // 💡 공통 요소만 남기기
        common.retainAll(pq2);
        System.out.println("retainAll : " + common);
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
===== (a) =====
Elements of the Priority Queue: 
[Black, Green, Orange, White, Red]
poll() 로 꺼낸 순서 : Black Green Orange Red White 
reverseOrder() 의 peek() : White
===== (b) =====
Priority Queue1: [Green, Red, Orange]
Priority Queue2: [Black, White, Pink]
New Priority Queue1: [Black, Green, Orange, Red, White, Pink]
(queue2 는 그대로 : [Black, White, Pink])
===== (c) =====
Original Priority Queue: [Black, Red, Green, White]
The New Priority Queue: []
===== (d) =====
First Priority Queue: [Black, Red, Green, White]
Second Priority Queue: [Black, Orange, Pink, Red]
Yes
Yes
No
No
retainAll : [Black, Red]
```

### (a) PriorityQueue와 힙(Heap) — 왜 `[Black, Green, Orange, White, Red]`일까?

> "알파벳 순서라면 Red가 White보다 앞에 나와야 하는 것 아닌가? 왜 White 뒤에 Red가 있지?" — 이 의문을 풀면 PriorityQueue의 절반 이상을 이해한 것이다.

- **일반 큐(Queue):** FIFO 방식이다. 먼저 들어온 데이터가 먼저 나간다.
- **우선순위 큐(PriorityQueue):** 들어온 순서와 상관없이 **우선순위가 가장 높은 데이터가 먼저 나간다.** 병원 응급실에서 먼저 접수한 가벼운 감기 환자보다 나중에 실려 왔더라도 위급한 중환자가 먼저 진료를 받는 것과 같다. → 강의 노트 [12-4](../../1-lecture/12-4-queue-priorityqueue-linkedlist.md)
- **기본 우선순위 기준(Natural Ordering):** 별도의 기준을 지정하지 않으면 PriorityQueue는 "**값이 작을수록 우선순위가 높다**"(최소 힙, Min-Heap)고 판단한다. 숫자는 작은 숫자부터, 문자열은 사전순(A → Z)으로 앞에 있는 단어가 우선이다. 문제의 5개 색상의 실제 우선순위는 Black > Green > Orange > Red > White이다.

PriorityQueue는 데이터를 완벽하게 정렬된 배열로 저장하지 않고, **이진 최소 힙**(Binary Min-Heap)이라는 트리 모양을 배열에 저장한다. 최소 힙의 유일한 규칙은 "**부모 노드는 항상 자신의 두 자식 노드보다 작다**"이다. 왼쪽 자식과 오른쪽 자식 사이나, 다른 가지에 있는 노드들끼리의 순서는 신경 쓰지 않는다.

| 단계 | 동작 | 내부 배열 |
|---|---|---|
| `add("Red")` | 루트에 배치 | `[Red]` |
| `add("Green")` | Green < Red 이므로 부모와 자리 교체 | `[Green, Red]` |
| `add("Orange")` | Green의 오른쪽 자식으로 들어감 (Green < Orange 이므로 유지) | `[Green, Red, Orange]` |
| `add("White")` | Red의 왼쪽 자식으로 들어감 (Red < White 이므로 유지) | `[Green, Red, Orange, White]` |
| `add("Black")` | Red의 오른쪽 자식으로 들어갔다가, 부모 Red보다 앞이라 올라가고, 또 부모 Green보다 앞이라 맨 꼭대기까지 올라감 | `[Black, Green, Orange, White, Red]` |

```text
            Black (0)          ← 무조건 가장 우선순위 높은 값이 루트(맨 위)
           /         \
      Green (1)    Orange (2)
      /      \
 White (3)  Red (4)
```

- 부모-자식 관계: Black < Green, Orange (성립), Green < White, Red (성립)
- `System.out.println(queue)`는 이 트리를 **위에서 아래로, 왼쪽에서 오른쪽 순서**(인덱스 0 → 4)대로 그대로 출력한다. 그래서 `[Black, Green, Orange, White, Red]`가 출력된다. PriorityQueue도 `AbstractCollection`을 상속받기 때문에 `toString()`이 자동 호출되어 `[...]` 형태로 출력된다.

> ⚠ **주의 (시험·면접 단골 함정):** `System.out.println(queue)`나 for-each 반복문으로 순회할 때는 **완벽한 정렬 순서가 보장되지 않는다.** 오직 맨 첫 번째 요소가 최솟값이라는 것만 보장한다. 완벽하게 정렬된 순서(Black → Green → Orange → Red → White)로 데이터를 얻고 싶다면 반드시 **`queue.poll()`을 반복해서 하나씩 꺼내야** 한다. `poll()`로 맨 위 값을 꺼낼 때마다 힙이 자동으로 재정렬되어 그다음 최솟값이 맨 위로 올라온다(실행 예의 "poll() 로 꺼낸 순서").

**왜 굳이 힙 구조를 쓸까?** 데이터를 넣을 때마다 매번 전체를 정렬하면 O(N log N)이나 O(N)이 걸려 느리다. 힙 구조를 쓰면 데이터 삽입(`add` / `offer`)은 트리 높이만큼만 부모와 비교하며 올라가면 되므로 O(log N), 최솟값 꺼내기(`poll` / `remove`)는 루트를 빼고 트리 높이만큼만 재정렬하면 되므로 O(log N), 최솟값 확인(`peek`)은 루트(인덱스 0)만 보면 되므로 O(1)이다.

**특징과 주의사항**

1. **null을 저장할 수 없다.** 우선순위를 비교해야 하는데 null은 비교할 수 없으므로 `queue.add(null)`을 실행하면 `NullPointerException`이 난다(LinkedList는 null 저장 가능).
2. **중복 데이터는 허용된다.** "Red"를 두 번 넣어도 정상 저장된다.
3. **우선순위를 반대로(내림차순, 최대 힙) 바꾸고 싶다면** 생성자에 `Collections.reverseOrder()`를 넘긴다: `new PriorityQueue<>(Collections.reverseOrder())`. 그러면 가장 큰 값(White)이 맨 위로 올라온다. 직접 Comparator를 작성해 원하는 기준(예: 글자 길이가 짧은 순)을 만들 수도 있다.

### (b) 두 우선순위 큐 합치기: `addAll()`

- **역할:** `queue1.addAll(queue2)`는 queue2에 들어 있는 모든 요소를 꺼내어 queue1에 차례대로 추가한다. 내부적으로 queue2를 처음부터 끝까지 순회하면서 각 요소에 대해 `queue1.add(요소)`를 반복 호출한다.
- **반환값(boolean):** queue2에 요소가 하나라도 있어서 queue1에 변화가 생기면 `true`, queue2가 비어 있어서 아무것도 추가되지 않으면 `false`이다.
- **원본 유지:** queue2의 요소들이 queue1으로 "이동(잘라내기)"되는 것이 아니라 "복사"되어 추가된다. 그래서 `queue1.addAll(queue2);`를 실행한 뒤에도 queue2는 여전히 `[Black, White, Pink]` 상태를 그대로 유지한다.

**두 힙이 합쳐질 때 내부 트리 변화** — 합치기 전 queue1은 `[Green, Red, Orange]`, queue2는 `[Black, White, Pink]`이다. `addAll`은 queue2의 내부 배열 순서(Black → White → Pink)대로 queue1에 `add()`한다.

1. Black 추가: Red 아래로 들어갔다가 Black < Red, Black < Green 이므로 맨 꼭대기(루트)까지 올라간다 → `[Black, Green, Orange, Red]`
2. White 추가: Green의 오른쪽 자식으로 들어간다(Green < White 이므로 유지) → `[Black, Green, Orange, Red, White]`
3. Pink 추가: Orange의 왼쪽 자식으로 들어간다(Orange < Pink 이므로 유지) → `[Black, Green, Orange, Red, White, Pink]`

```text
              Black (0)
            /           \
      Green (1)        Orange (2)
      /      \          /
  Red (3)  White (4)  Pink (5)
```

모든 부모가 자식보다 알파벳 순서상 앞에 있는 최소 힙 상태가 되었다.

**더 알아두면 좋은 개념**

- **PriorityQueue끼리만 합칠 수 있는 것이 아니다.** `addAll()`의 선언부는 `boolean addAll(Collection<? extends E> c)`이다. 매개변수 타입이 PriorityQueue가 아니라 최상위 인터페이스 중 하나인 `Collection`이므로 LinkedList나 ArrayList, HashSet에 들어 있던 데이터도 한 줄로 우선순위 큐에 통째로 쏟아부을 수 있다. `<? extends E>`(상한 경계 와일드카드)는 E 자신뿐 아니라 E를 상속받은 자식 타입의 컬렉션도 모두 받아들일 수 있다는 뜻이다(예: `PriorityQueue<Number>`에 `ArrayList<Integer>`를 통째로 추가 가능). → 강의 노트 [12-1 와일드카드](../../1-lecture/12-1-generic-classes-methods-wildcards.md#5--extends--상위-타입-제한)
- **`addAll()` 호출 시 주의해야 할 예외 3가지**
  1. 자기 자신을 자기 자신에게 추가할 때(`queue1.addAll(queue1)`): 자기 자신을 읽으면서 동시에 늘리면 무한 루프에 빠지므로 `IllegalArgumentException`을 발생시켜 막는다.
  2. 매개변수로 null을 넘길 때(`queue1.addAll(null)`): `NullPointerException`이 난다.
  3. 합치려는 다른 컬렉션 안에 null 요소가 섞여 있을 때: PriorityQueue는 null을 허용하지 않으므로 `NullPointerException`이 난다.
- **얕은 복사(Shallow Copy):** `addAll()`은 문자열 객체를 새로 복제하는 것이 아니라 기존 문자열 객체의 참조(주소)만 복사해서 넣는다. 단, String은 불변(immutable) 객체이고, queue1에서 요소를 `poll()`로 제거해도 queue2에는 전혀 영향이 없으므로 안전하다.
- **시간 복잡도:** queue1의 크기가 N, queue2의 크기가 M일 때, 요소 M개를 하나씩 힙에 삽입하므로 전체 시간 복잡도는 O(M log(N + M))이다.

### (c) 모든 요소 제거: `clear()`

**출력 순서가 왜 `[Black, Red, Green, White]`일까?** 알파벳순이라면 `[Black, Green, Red, White]`여야 할 것 같지만, `println(pq1)`은 힙 내부 배열을 저장된 그대로 출력한다.

| 단계 | 동작 | 내부 배열 |
|---|---|---|
| `add("Red")` | 루트에 배치 | `[Red]` |
| `add("Green")` | Green < Red 이므로 부모와 교환 | `[Green, Red]` |
| `add("Black")` | Black < Green 이므로 루트와 교환 | `[Black, Red, Green]` |
| `add("White")` | 부모 Red보다 크므로 그대로 둠 | `[Black, Red, Green, White]` |

```text
      Black
     /     \
   Red    Green
   /
 White
```

그래서 맨 앞(루트)이 가장 작은 값이라는 것만 보장되고, 나머지 순서는 정렬되어 있지 않다.

**모든 요소를 제거하는 방법**

| 방법 | 코드 | 설명 |
|---|---|---|
| (1) `clear()` (정답) | `pq1.clear();` | 가장 간단하고 일반적인 방법이다. |
| (2) `poll()` 반복 | `while (!pq1.isEmpty()) pq1.poll();` | 우선순위 순서대로 하나씩 꺼내며 제거한다. 꺼내는 값을 출력하면 Black → Green → Red → White 순으로 정렬된 순서가 나온다. 힙의 특성을 확인할 때 좋은 방법이다. |
| (3) `removeAll()` | `pq1.removeAll(pq1);` | 다른 컬렉션에 있는 요소들을 제거하는 메소드이다. 동작은 하지만 일부러 이렇게 쓸 이유는 없으니 `clear()`를 쓴다. |

**자주 쓰는 PriorityQueue 메소드**

| 메소드 | 기능 |
|---|---|
| `add(e)` / `offer(e)` | 요소 추가 |
| `peek()` | 가장 우선순위 높은 요소 조회 (제거 안 함), 비어 있으면 `null` |
| `poll()` | 가장 우선순위 높은 요소 꺼내고 제거, 비어 있으면 `null` |
| `remove(Object)` | 특정 요소 제거 |
| `clear()` | 모든 요소 제거 |
| `size()` / `isEmpty()` | 개수 / 비어 있는지 확인 |

### (d) 두 우선순위 큐 비교: `contains()`

`...` 자리의 핵심은 **pq1의 요소를 하나씩 꺼내서, 그 값이 pq2에 있는지 `contains()`로 확인하는 것**이다.

```java
for (String element : pq1) {
    System.out.println(pq2.contains(element) ? "Yes" : "No");
}
```

| pq1 요소 (반복 순서) | pq2에 있나? | 출력 |
|---|---|---|
| Black | 있음 | Yes |
| Red | 있음 | Yes |
| Green | 없음 | No |
| White | 없음 | No |

- **`contains(Object o)`:** 컬렉션 안에 해당 값이 있으면 `true`, 없으면 `false`를 돌려준다. 내부적으로 `equals()`로 비교하므로 String은 문자열 내용이 같은지 확인한다(collections1 3번). PriorityQueue는 처음부터 끝까지 훑어보며 찾으므로 O(n)이다.
- **삼항 연산자 `조건 ? A : B`:** 조건이 참이면 A, 거짓이면 B를 선택한다. `if (pq2.contains(element)) { System.out.println("Yes"); } else { System.out.println("No"); }`와 같은 코드이다(2강).
- **출력 순서가 왜 Yes, Yes, No, No일까?** (c)에서 본 것처럼 for-each는 힙 내부 배열에 저장된 순서대로 돈다. pq1의 내부 배열은 `[Black, Red, Green, White]`이므로 이 순서로 검사한다. pq2의 출력 `[Black, Orange, Pink, Red]`도 힙 삽입 과정의 결과이다.

| 단계 | 동작 | 내부 배열 |
|---|---|---|
| `add("Red")` | 루트에 배치 | `[Red]` |
| `add("Pink")` | Pink < Red → 교환 | `[Pink, Red]` |
| `add("Black")` | Black < Pink → 루트와 교환 | `[Black, Red, Pink]` |
| `add("Orange")` | 부모 Red보다 작음 → 교환, Black보다는 큼 → 멈춤 | `[Black, Orange, Pink, Red]` |

> ⚠ **주의:** `poll()`로 꺼내면서 비교하면 정렬된 순서(Black → Green → Red → White)로 나오기 때문에 결과가 **Yes, No, Yes, No**가 되어 문제의 실행 결과와 달라진다. 게다가 pq1의 요소가 지워진다. 그러니 for-each나 Iterator로 순회한다.

**다른 풀이**

```java
// (1) Iterator 사용
Iterator<String> it = pq1.iterator();
while (it.hasNext()) {
    System.out.println(pq2.contains(it.next()) ? "Yes" : "No");
}

// (2) forEach + 람다식 (Java 8 이상)
pq1.forEach(e -> System.out.println(pq2.contains(e) ? "Yes" : "No"));
```

💡 두 큐의 공통 요소만 구하고 싶을 때는 `retainAll()`을 쓴다: `PriorityQueue<String> common = new PriorityQueue<>(pq1); common.retainAll(pq2);` → `[Black, Red]`(pq2에도 있는 요소만 남김).

## 3. 시작 시간 순서대로 이벤트 처리 (PriorityQueue (e))

`12강 실습` · 📄 [`EventQueueTest.java`](EventQueueTest.java)

**문제:** (e) 시작 시간을 기준으로 이벤트를 처리하는 예를 고려해 보자. 우선순위 대기열을 사용하여 이벤트를 관리하고 시작 시간 순서대로 처리할 수 있도록 한다.

문제에는 같은 일을 하는 코드가 네 가지 방법으로 주어졌다.

```java
// Comparable 인터페이스 사용
public class Test2 {
    public static void main(String[] args) {
        PriorityQueue<Event> eventQueue = new PriorityQueue<>();
        eventQueue.add(new Event("Event 1", LocalDateTime.of(2022, 1, 1, 10, 0)));
        eventQueue.add(new Event("Event 2", LocalDateTime.of(2022, 1, 1, 12, 0)));
        eventQueue.add(new Event("Event 3", LocalDateTime.of(2022, 1, 1, 11, 0)));

        while (!eventQueue.isEmpty()) {
            Event event = eventQueue.poll();
            System.out.println("Scheduled event: " + event.getName());
        }
    }
}

//Comparable 인터페이스 사용
class Event implements Comparable<Event> {
    private String name;
    private LocalDateTime startTime;

    public Event(String name, LocalDateTime startTime) {
        this.name = name;
        this.startTime = startTime;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }
    public int compareTo(Event e) {
        return this.startTime.compareTo(e.startTime);
    }
}

// Comparator 사용
... PriorityQueue<Event> eventQueue = new PriorityQueue<>(new EventComparator()); ...
class EventComparator implements Comparator<Event> {
    @Override
    public int compare(Event o1, Event o2) {
        return o1.getStartTime().compareTo(o2.getStartTime());
    }
}

// 익명 클래스 형태로
... PriorityQueue<Event> eventQueue = new PriorityQueue<Event>(new Comparator<Event>() {
        public int compare(Event o1, Event o2) {
            return o1.getStartTime().compareTo(o2.getStartTime());
        }
    }); ...

// Comparator.comparing 메서드와 메서드 참조를 사용 (Java 8 이후)
... PriorityQueue<Event> eventQueue = new PriorityQueue<>(Comparator.comparing(Event::getStartTime)); ...
```

(Comparator를 쓰는 방법 2 \~ 4의 `Event` 클래스는 `Comparable`을 구현하지 않는다.)

이 파일에서는 네 방법을 한 파일에서 실행하려고 방법 1의 `Event`를 `ComparableEvent`로 이름을 바꾸고, 방법 2 \~ 4에서 같은 부분(이벤트 3개를 넣고 꺼내기)은 `schedule()` 메소드로 묶었다.

<!-- code: EventQueueTest.java -->
```java
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.PriorityQueue;

public class EventQueueTest {
    public static void main(String[] args) {
        System.out.println("---- 방법 1 : Comparable ----");
        PriorityQueue<ComparableEvent> q1 = new PriorityQueue<>();   // 기준을 따로 안 줘도 됨
        q1.add(new ComparableEvent("Event 1", LocalDateTime.of(2022, 1, 1, 10, 0)));
        q1.add(new ComparableEvent("Event 2", LocalDateTime.of(2022, 1, 1, 12, 0)));
        q1.add(new ComparableEvent("Event 3", LocalDateTime.of(2022, 1, 1, 11, 0)));
        while (!q1.isEmpty()) {
            ComparableEvent event = q1.poll();
            System.out.println("Scheduled event: " + event.getName());
        }

        System.out.println("---- 방법 2 : Comparator 클래스 ----");
        schedule(new PriorityQueue<Event>(new EventComparator()));

        System.out.println("---- 방법 3 : 익명 클래스 ----");
        schedule(new PriorityQueue<Event>(new Comparator<Event>() {
            public int compare(Event o1, Event o2) {
                return o1.getStartTime().compareTo(o2.getStartTime());
            }
        }));

        System.out.println("---- 방법 4 : Comparator.comparing + 메소드 참조 ----");
        schedule(new PriorityQueue<>(Comparator.comparing(Event::getStartTime)));

        System.out.println("---- 정렬 기준이 없으면 ----");   // 💡 확인용
        try {
            PriorityQueue<Event> noOrder = new PriorityQueue<>();
            noOrder.add(new Event("Event 1", LocalDateTime.of(2022, 1, 1, 10, 0)));
        } catch (ClassCastException e) {
            System.out.println("ClassCastException : Event 는 Comparable 이 아니다");
        }
    }

    // 방법 2 ~ 4 에서 공통으로 쓰는 부분 : 이벤트 3 개를 넣고 시작 시간 순서대로 꺼낸다
    static void schedule(PriorityQueue<Event> eventQueue) {
        eventQueue.add(new Event("Event 1", LocalDateTime.of(2022, 1, 1, 10, 0)));
        eventQueue.add(new Event("Event 2", LocalDateTime.of(2022, 1, 1, 12, 0)));
        eventQueue.add(new Event("Event 3", LocalDateTime.of(2022, 1, 1, 11, 0)));

        while (!eventQueue.isEmpty()) {
            Event event = eventQueue.poll();
            System.out.println("Scheduled event: " + event.getName());
        }
    }

    // 방법 1 : Event 내부에 정렬 기준 정의 (문제의 이름은 Event)
    static class ComparableEvent implements Comparable<ComparableEvent> {
        private String name;
        private LocalDateTime startTime;

        public ComparableEvent(String name, LocalDateTime startTime) {
            this.name = name;
            this.startTime = startTime;
        }

        public String getName() { return name; }
        public LocalDateTime getStartTime() { return startTime; }

        @Override
        public int compareTo(ComparableEvent e) {
            return this.startTime.compareTo(e.startTime);   // 이른 시간일수록 작다
        }
    }

    // 방법 2 ~ 4 : Comparable 을 구현하지 않은 Event
    static class Event {
        private String name;
        private LocalDateTime startTime;

        public Event(String name, LocalDateTime startTime) {
            this.name = name;
            this.startTime = startTime;
        }

        public String getName() { return name; }
        public LocalDateTime getStartTime() { return startTime; }
    }

    // 방법 2 : 정렬 기준을 별도 클래스로 분리
    static class EventComparator implements Comparator<Event> {
        @Override
        public int compare(Event o1, Event o2) {
            return o1.getStartTime().compareTo(o2.getStartTime());
        }
    }
}
```
<!-- /code -->

**이 코드의 실행 예** (네 가지 방법 모두 결과가 같다)

```text
---- 방법 1 : Comparable ----
Scheduled event: Event 1
Scheduled event: Event 3
Scheduled event: Event 2
---- 방법 2 : Comparator 클래스 ----
Scheduled event: Event 1
Scheduled event: Event 3
Scheduled event: Event 2
---- 방법 3 : 익명 클래스 ----
Scheduled event: Event 1
Scheduled event: Event 3
Scheduled event: Event 2
---- 방법 4 : Comparator.comparing + 메소드 참조 ----
Scheduled event: Event 1
Scheduled event: Event 3
Scheduled event: Event 2
---- 정렬 기준이 없으면 ----
ClassCastException : Event 는 Comparable 이 아니다
```

넣은 순서는 1 → 2 → 3이지만 **시작 시간(10시 → 11시 → 12시) 순으로** 꺼내진다.

### 1. 왜 정렬 기준이 필요할까?

PriorityQueue는 "가장 작은 것"을 먼저 꺼낸다. String이나 Integer는 자바가 이미 크기 비교 방법을 알고 있지만, **직접 만든 Event 클래스는 무엇이 더 작은지 자바가 모른다.** 그래서 정렬 기준을 알려 주지 않고 `add()`하면 `ClassCastException`이 난다(`Event cannot be cast to class java.lang.Comparable`). 정렬 기준을 알려 주는 방법은 크게 두 가지이다(collections1 5번 (g)).

| 구분 | Comparable | Comparator |
|---|---|---|
| 패키지 | `java.lang` | `java.util` |
| 구현 위치 | 비교 대상 클래스 **내부** (Event가 직접 구현) | 별도 클래스나 람다 (**외부**) |
| 메소드 | `compareTo(T o)` 인자 1개 | `compare(T o1, T o2)` 인자 2개 |
| 의미 | 객체의 **기본 정렬 기준** | 상황에 따라 바꿔 끼우는 **추가 정렬 기준** |
| PriorityQueue 생성 | `new PriorityQueue<>()` | `new PriorityQueue<>(comparator)` |

**`compareTo` / `compare`의 반환값 규칙:** 음수면 내가(o1이) 더 작음 → 앞에 옴, 0이면 같음, 양수면 내가(o1이) 더 큼 → 뒤로 감. `LocalDateTime`(9강)은 이미 `compareTo()`를 가지고 있어서 **이른 시간일수록 작다**고 판단한다. 그래서 `startTime.compareTo(...)`를 그대로 돌려주면 시간순 정렬이 된다. 💡 늦은 시간부터 처리하려면 순서를 뒤집는다: `return e.startTime.compareTo(this.startTime);`

### 2. 네 가지 방법 비교

| 방법 | 코드 | 특징 |
|---|---|---|
| 1. Comparable | `class Event implements Comparable<Event> { public int compareTo(Event e) {...} }`, `new PriorityQueue<>()` | Event 자체가 "나는 시작 시간으로 비교된다"는 기준을 가진다. 단점: 기준이 하나로 고정된다. 이름순으로도 정렬하고 싶다면 클래스를 고쳐야 한다. |
| 2. Comparator 클래스 | `class EventComparator implements Comparator<Event> {...}`, `new PriorityQueue<>(new EventComparator())` | Event 클래스는 손대지 않고(Comparable 구현 안 함), 정렬 기준을 **외부에서 주입**한다. `NameComparator`, `TimeComparator`처럼 여러 기준을 만들어 골라 쓸 수 있다. |
| 3. 익명 클래스 | `new PriorityQueue<Event>(new Comparator<Event>() { public int compare(...) {...} })` | 방법 2와 동작은 같지만, 한 번만 쓸 클래스를 따로 만들지 않고 그 자리에서 정의한다. `new 인터페이스() { 구현 }` 형태가 익명 클래스 문법이다(10강). |
| 4. `Comparator.comparing` + 메소드 참조 (Java 8 이후) | `new PriorityQueue<>(Comparator.comparing(Event::getStartTime))` | "각 Event에서 `getStartTime()` 값을 꺼내 그걸로 비교하라"는 뜻이다. `Event::getStartTime`은 메소드 참조로, 람다 `e -> e.getStartTime()`을 줄여 쓴 것이다. 가장 짧고 읽기 쉬워서 실무에서 가장 많이 쓴다. |

💡 방법 3을 람다로 쓰면 `new PriorityQueue<>((o1, o2) -> o1.getStartTime().compareTo(o2.getStartTime()));`이 된다. 정리하면 **익명 클래스 → 람다 → 메소드 참조** 순서로 코드가 점점 짧아진다.

> ⚠ **주의: 문제의 방법 4 코드의 문제점** — 방법 4의 Event 클래스에는 다음 코드가 들어 있다.
> ```java
> public int compareTo(Event e) {
>     return this.compareTo(e);   // 자기 자신을 끝없이 다시 호출
> }
> ```
> 이 메소드는 자기 자신을 무한히 재귀 호출하므로, 호출되면 `StackOverflowError`가 난다. 이 예제에서는 `Comparator.comparing`이 정렬을 맡고 Event도 Comparable을 구현하지 않았기 때문에 **이 메소드가 한 번도 호출되지 않아서** 우연히 정상 동작할 뿐이다. 필요 없는 코드이니 지우는 것이 맞다(이 파일에서는 뺐다).

### 3. 내부 동작 따라가기 (힙)

| 단계 | 동작 | 힙 내부 배열 |
|---|---|---|
| add(E1, 10시) | 루트에 배치 | `[E1]` |
| add(E2, 12시) | 부모 E1보다 늦음 → 그대로 | `[E1, E2]` |
| add(E3, 11시) | 부모 E1보다 늦음 → 그대로 | `[E1, E2, E3]` |
| poll() | **E1 출력**, 마지막 E3를 루트로 올리고 자식 E2와 비교하니 E3가 더 이름 → 유지 | `[E3, E2]` |
| poll() | **E3 출력** | `[E2]` |
| poll() | **E2 출력** | `[]` |

`poll()`은 꺼낼 때마다 힙을 재정렬하므로 **항상 가장 이른 이벤트**가 나온다. 그래서 앞 문제 (d)의 for-each 출력과 달리 정확히 정렬된 순서로 처리된다.

### 4. 주의할 점

- **한 파일에 public 클래스는 하나만** 둘 수 있고, 파일 이름은 public 클래스 이름과 같아야 한다(`Test2.java`). 문제의 코드에서 Event에 public을 붙이지 않은 이유이다.
- 방법 2 · 3 · 4는 `import java.util.Comparator;`가 추가로 필요하다. 모든 방법에 `java.time.LocalDateTime`과 `java.util.PriorityQueue` import가 필요하다. `import java.util.*;`로 한 번에 처리해도 된다(단, `java.time`은 따로 import해야 한다).
- `@Override`는 생략해도 동작하지만, 메소드 이름을 오타 냈을 때 컴파일러가 잡아 주므로 붙이는 습관을 들인다(10강).

---

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../collections1/README.md)** · [📮 과제](../../4-assignment/collections1/README.md)

[◀ 12주차 실습 · collections1](../collections1/README.md) · 다음: [12주차 과제 · collections1 ▶](../../4-assignment/collections1/README.md)
