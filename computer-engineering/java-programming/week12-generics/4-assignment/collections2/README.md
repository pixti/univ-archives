# 12주차 과제 · collections2

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/collections1/README.md) · **[📮 과제](../collections1/README.md)**

[◀ 12주차 과제 · collections1](../collections1/README.md) · 다음: [13주차 학습 가이드: 파일 입출력 ▶](../../../week13-file-io/README.md)

| 파일 | 내용 |
|---|---|
| [LinkedListAssignment.java](#1-linkedlist-과제-a--e) | 1. LinkedList 과제 (a) \~ (e): `descendingIterator()` · `getFirst()` / `getLast()`(⚠ 빈 리스트) · `contains()` · ArrayList로 변환(⚠ 대입은 변환이 아님) · `isEmpty()` / `clear()` |
| [ScoreTest.java](#2-장기-자랑-심사-점수-집계-scoretest) | 2. 장기 자랑 심사 점수 집계: `ArrayList<Double>`, `Collections.min()` / `max()`, ⚠ `remove()`의 두 가지 버전 |
| [Dictionary.java](#3-영어-사전-dictionary) | 3. 영어 사전: `HashMap<String, String>`의 `put()` · `get()` · `remove()` · `containsKey()`, ⚠ `nextInt()`와 `nextLine()`을 섞으면 생기는 버그 |
| [StudentManager.java](#4-학생-정보-관리-studentmanager) | 4. 학생 정보 관리: `LinkedList<Student>`, getter / setter, ⚠ 객체 리스트에서 `contains()`를 못 쓰는 이유, ⚠ 삭제는 Iterator의 `remove()` |
| [Lotto.java](#5-로또-번호-생성기-lotto) | 5. 로또 번호 생성기: `HashSet<Integer>`로 중복 제거, ⚠ `Random.nextInt(n)`의 범위 |

원래는 이클립스에서 LinkedList 과제를 모두 `Exercise` 클래스로, 나머지는 `ScoreTest`, `Dictionary`, `StudentManager`, `Lotto` 클래스로 작성했다. LinkedList 과제 (a) \~ (e)는 한 파일에서 실행하려고 `a()` \~ `e()` 메소드로 나누었다. 💡 표시가 있는 줄은 해설을 확인하려고 덧붙인 코드이다.

---

## 1. LinkedList 과제 (a) \~ (e)

`12강 과제` · 📄 [`LinkedListAssignment.java`](LinkedListAssignment.java)

| 문제 | 메소드 | 문제의 실행 예 |
|---|---|---|
| (a) LinkedList를 역순으로 반복하는 Java 프로그램을 작성하시오. | `a()` | `Original linked list:[Red, Green, Black, Pink, orange]`, `Elements in Reverse Order:` orange Pink Black Green Red (한 줄에 하나씩) |
| (b) LinkedList에서 첫 번째와 마지막 요소를 가져오는 Java 프로그램을 작성하시오. | `b()` | `Original linked list:[Red, Green, Black, Pink, orange]`, `First Element is: Red`, `Last Element is: orange` |
| (c) LinkedList에 특정 요소가 존재하는지 확인하는 Java 프로그램을 작성하시오. | `c()` | `Original linked list: [Red, Green, Black, White, Pink]`, `Color Green is present in the linked list.`, `Color Orange is not present in the linked list.` |
| (d) 연결리스트를 배열리스트로 변환하는 자바 프로그램을 작성해 보세요. | `d()` | `Original linked list: [Red, Green, Black, White, Pink]`, Red Green Black White Pink (한 줄에 하나씩) |
| (e) LinkedList가 비어 있는지 확인하는 Java 프로그램을 작성하시오. | `e()` | `Original linked list: [Red, Green, Black, White, Pink]`, `Check the above linked list is empty or not! false`, `Linked list after remove all elements []`, `Check the above linked list is empty or not! true` |

문제마다 "코드 일부"(리스트를 만들고 원소를 넣는 부분)가 주어지고, `...` 자리를 채우는 문제이다.

<!-- code: LinkedListAssignment.java -->
```java
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class LinkedListAssignment {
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
    }

    // (a) LinkedList를 역순으로 반복
    static void a() {
        LinkedList<String> l_list = new LinkedList<String>();
        l_list.add("Red");
        l_list.add("Green");
        l_list.add("Black");
        l_list.add("Pink");
        l_list.add("orange");

        System.out.println("Original linked list:" + l_list);

        System.out.println("Elements in Reverse Order:");
        Iterator<String> it = l_list.descendingIterator();   // 마지막 원소부터 거꾸로 도는 Iterator
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    // (b) LinkedList에서 첫 번째와 마지막 요소 가져오기
    static void b() {
        LinkedList<String> l_list = new LinkedList<String>();
        l_list.add("Red");
        l_list.add("Green");
        l_list.add("Black");
        l_list.add("Pink");
        l_list.add("orange");

        System.out.println("Original linked list:" + l_list);

        String firstElement = l_list.getFirst();
        System.out.println("First Element is: " + firstElement);

        String lastElement = l_list.getLast();
        System.out.println("Last Element is: " + lastElement);

        LinkedList<String> empty = new LinkedList<>();                      // 💡 빈 리스트에서는?
        System.out.println("빈 리스트 peekFirst() : " + empty.peekFirst());   // null (getFirst() 는 예외)
    }

    // (c) LinkedList에 특정 요소가 존재하는지 확인
    static void c() {
        LinkedList<String> c1 = new LinkedList<String>();
        c1.add("Red");
        c1.add("Green");
        c1.add("Black");
        c1.add("White");
        c1.add("Pink");
        System.out.println("Original linked list: " + c1);

        if (c1.contains("Green")) {
            System.out.println("Color Green is present in the linked list.");
        } else {
            System.out.println("Color Green is not present in the linked list.");
        }

        if (c1.contains("Orange")) {
            System.out.println("Color Orange is present in the linked list.");
        } else {
            System.out.println("Color Orange is not present in the linked list.");
        }

        System.out.println("contains(\"green\") : " + c1.contains("green"));   // 💡 대소문자를 구분한다
    }

    // (d) 연결 리스트를 배열 리스트로 변환
    static void d() {
        LinkedList<String> linked_list = new LinkedList<String>();
        linked_list.add("Red");
        linked_list.add("Green");
        linked_list.add("Black");
        linked_list.add("White");
        linked_list.add("Pink");
        System.out.println("Original linked list: " + linked_list);

        List<String> list = new ArrayList<String>(linked_list);   // 복사 생성자로 변환
        for (String str : list) {
            System.out.println(str);
        }

        list.set(0, "Blue");                                        // 💡 변환 결과는 독립된 새 리스트
        System.out.println("ArrayList 수정 후 원본 : " + linked_list);
    }

    // (e) LinkedList가 비어 있는지 확인
    static void e() {
        LinkedList<String> c1 = new LinkedList<String>();
        c1.add("Red");
        c1.add("Green");
        c1.add("Black");
        c1.add("White");
        c1.add("Pink");
        System.out.println("Original linked list: " + c1);
        System.out.println("Check the above linked list is empty or not! " + c1.isEmpty());
        c1.clear();
        System.out.println("Linked list after remove all elements " + c1);
        System.out.println("Check the above linked list is empty or not! " + c1.isEmpty());
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
===== (a) =====
Original linked list:[Red, Green, Black, Pink, orange]
Elements in Reverse Order:
orange
Pink
Black
Green
Red
===== (b) =====
Original linked list:[Red, Green, Black, Pink, orange]
First Element is: Red
Last Element is: orange
빈 리스트 peekFirst() : null
===== (c) =====
Original linked list: [Red, Green, Black, White, Pink]
Color Green is present in the linked list.
Color Orange is not present in the linked list.
contains("green") : false
===== (d) =====
Original linked list: [Red, Green, Black, White, Pink]
Red
Green
Black
White
Pink
ArrayList 수정 후 원본 : [Red, Green, Black, White, Pink]
===== (e) =====
Original linked list: [Red, Green, Black, White, Pink]
Check the above linked list is empty or not! false
Linked list after remove all elements []
Check the above linked list is empty or not! true
```

(a), (b)의 `list:[Red`처럼 콜론 뒤에 띄어쓰기가 없는 것과 `orange`가 소문자인 것은 문제 코드 그대로이다.

### LinkedList란?

원소들을 **노드**(상자)에 담고, 각 노드가 **앞·뒤 노드의 주소를 기억**해서 사슬처럼 연결한 리스트이다. 자바의 LinkedList는 양쪽 방향으로 연결된 **이중 연결 리스트**이고, 맨 앞 노드(head)와 맨 뒤 노드(tail)를 항상 알고 있다. → 강의 노트 [12-4](../../1-lecture/12-4-queue-priorityqueue-linkedlist.md)

```text
null ← [Red] ⇄ [Green] ⇄ [Black] ⇄ [Pink] ⇄ [orange] → null
        head                                  tail
```

collections1 4번의 ArrayList와 비교하면 다음과 같다.

| 작업 | ArrayList (배열 기반) | LinkedList (노드 연결) |
|---|---|---|
| `get(i)` 인덱스 접근 | **O(1)** 빠름 | O(n) 처음(또는 끝)부터 따라가야 함 |
| 맨 앞 / 중간 삽입·삭제 | O(n) 뒤 원소를 밀거나 당김 | **O(1)** 연결만 바꿈 (위치를 알 때) |
| 맨 앞 / 맨 뒤 추가·삭제 | 뒤는 빠름, 앞은 느림 | **양쪽 다 빠름** |
| 메모리 | 적게 씀 | 노드마다 앞뒤 주소를 저장해서 더 씀 |

collections1 4-(c)에서 `remove(2)`를 하면 ArrayList는 뒤 원소를 당겨야 했지만, LinkedList는 앞뒤 노드의 연결만 바꾸면 된다.

### (a) 역순으로 반복: `descendingIterator()`

1. **주어진 코드 확인:** `import java.util.Iterator;`가 이미 있다. **Iterator로 역순 반복하라는 의도**이다.
2. **원본 출력:** `"Original linked list:" + l_list`로 리스트 전체를 출력한다.
3. **역순 Iterator 얻기:** `l_list.descendingIterator()`는 **마지막 원소부터 첫 원소 방향으로** 도는 Iterator를 돌려준다.
4. **반복 출력:** `hasNext()`로 남은 원소가 있는지 확인하고, `next()`로 하나씩 꺼내 출력한다.

| 순서 | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|
| 일반 `iterator()` | Red | Green | Black | Pink | orange |
| `descendingIterator()` | orange | Pink | Black | Green | Red |

**Iterator의 기본 사용법** — collections1 3-(c), 3-(e)에서 잠깐 봤던 Iterator를 이번에는 직접 쓴다. → 강의 노트 [12-2](../../1-lecture/12-2-collections-iterator-set.md)

| 메소드 | 의미 |
|---|---|
| `hasNext()` | 다음 원소가 남아 있으면 `true` |
| `next()` | 다음 원소를 꺼내고 한 칸 이동 |
| `remove()` | 방금 꺼낸 원소를 안전하게 삭제 (4번 문제에서 사용) |

`descendingIterator()`도 메소드 이름은 똑같이 `hasNext()`, `next()`를 쓴다. **방향만 반대**일 뿐이다.

**역순으로 반복하는 다른 방법들** — 모두 `orange Pink Black Green Red`가 나오는 것을 확인했다.

```java
// 방법 2 : ListIterator로 뒤에서부터 (hasPrevious, previous) — import java.util.ListIterator; 필요
ListIterator<String> li = l_list.listIterator(l_list.size());   // 맨 끝에서 시작
while (li.hasPrevious()) {
    System.out.println(li.previous());
}

// 방법 3 : 인덱스 for문 (비추천)
for (int i = l_list.size() - 1; i >= 0; i--) {
    System.out.println(l_list.get(i));
}

// 방법 4 : Collections.reverse() — 원본을 뒤집으므로 복사본에 쓴다
List<String> copy = new ArrayList<>(l_list);
Collections.reverse(copy);   // [orange, Pink, Black, Green, Red]
```

- `ListIterator`는 **앞뒤 양방향**으로 움직일 수 있는 Iterator이다.
- 방법 3은 결과는 같지만, LinkedList의 `get(i)`는 매번 노드를 따라가야 해서 O(n)이다. 전체를 돌면 O(n²)이 되어 느리다. **LinkedList에서는 Iterator를 쓰는 것이 정석**이다.
- 방법 4의 `Collections.reverse()`는 리스트 자체를 뒤집기 때문에, 원본을 지키려면 복사본에 써야 한다. 이 문제는 "역순으로 **반복**"이므로 원본을 바꾸지 않는 `descendingIterator()`가 의도에 가장 맞다.

> 💡 **참고: 왜 `descendingIterator()`는 `List` 변수로는 안 되나?**
> ```java
> List<String> list = new LinkedList<>();
> list.descendingIterator();   // ❌ 컴파일 오류
> ```
> `descendingIterator()`는 `List` 인터페이스가 아니라 **`Deque`(덱, 양쪽 끝 큐) 인터페이스**의 메소드이다. LinkedList는 `List`와 `Deque`를 둘 다 구현한다. collections1 4번에서 `List<String> list = new ArrayList<>()`처럼 인터페이스 타입으로 선언하는 방식을 배웠는데, 변수를 `List`로 선언하면 `List`에 있는 메소드만 쓸 수 있다. 그래서 문제 코드처럼 **`LinkedList<String>`으로 선언**해야 이 메소드를 쓸 수 있다.

### (b) 첫 번째와 마지막 요소: `getFirst()` / `getLast()`

1. **원본 출력:** (a)와 같다.
2. **첫 번째 요소:** `getFirst()`로 맨 앞 노드(head)의 값 `Red`를 가져온다.
3. **마지막 요소:** `getLast()`로 맨 뒤 노드(tail)의 값 `orange`를 가져온다.
4. 두 메소드 모두 **값을 읽기만 하고 리스트는 바꾸지 않는다.**

```text
[Red] ⇄ [Green] ⇄ [Black] ⇄ [Pink] ⇄ [orange]
  ↑ getFirst()                         ↑ getLast()
  head                                 tail
```

- LinkedList는 head와 tail의 주소를 항상 기억하므로 두 메소드 모두 노드를 따라갈 필요 없이 바로 꺼내는 **O**(1)이다.
- 이 두 메소드도 (a)의 `descendingIterator()`처럼 `Deque` 인터페이스의 메소드라서, 변수를 `LinkedList`로 선언해야 쓸 수 있다.

> 💡 **참고:** Java 21부터는 `List`에도 `getFirst()`, `getLast()`가 추가되어(`SequencedCollection`) ArrayList에서도 쓸 수 있다. Java 17 이하라면 LinkedList에서만 쓸 수 있다고 알아 두면 된다.

**`get(0)` / `get(size() - 1)`과 비교** — collections1 4-(a)에서 배운 방법으로도 같은 결과(`Red`, `orange`)가 나온다. LinkedList의 `get(i)`는 원래 O(n)이지만, 자바는 **인덱스가 앞쪽 절반이면 head부터, 뒤쪽 절반이면 tail부터** 찾기 때문에 맨 앞과 맨 뒤는 바로 찾는다. 그래도 `getFirst()`, `getLast()`가 **뜻이 바로 보여서** 이 문제의 의도에 더 맞다.

> ⚠ **주의: 빈 리스트에서는 `get` 계열과 `peek` 계열이 다르다**
>
> | 메소드 | 원소가 있을 때 | 빈 리스트일 때 |
> |---|---|---|
> | `getFirst()` / `getLast()` | Red / orange | ❌ `NoSuchElementException` |
> | `peekFirst()` / `peekLast()` | Red / orange | `null` 반환 (예외 없음) |
>
> 실행 결과의 `빈 리스트 peekFirst() : null`로 확인할 수 있다. 리스트가 비어 있을 수 있다면 `peek` 계열을 쓰거나, (e)의 `isEmpty()`로 먼저 확인한다(`if (!l_list.isEmpty()) System.out.println(l_list.getFirst());`).

**꺼내면서 삭제하기: `remove` / `poll` 계열** — `get`, `peek`는 **보기만** 하고, 아래 메소드는 **꺼내면서 리스트에서 지운다.**

```java
l_list.removeFirst();   // Red 반환, 리스트에서 삭제
l_list.pollLast();      // orange 반환, 리스트에서 삭제
System.out.println(l_list);   // [Green, Black, Pink]
```

**양쪽 끝 메소드 총정리 (Deque)** — LinkedList가 양쪽 끝 작업에 강한 이유가 이 메소드들이다. **빈 리스트일 때 예외를 던지는 쪽**과 **특수값(null/false)을 돌려주는 쪽**으로 짝이 맞춰져 있다.

| 작업 | 예외 발생 | null / false 반환 |
|---|---|---|
| 앞에 추가 | `addFirst(x)` | `offerFirst(x)` |
| 뒤에 추가 | `addLast(x)` | `offerLast(x)` |
| 앞 보기 | `getFirst()` | `peekFirst()` |
| 뒤 보기 | `getLast()` | `peekLast()` |
| 앞 꺼내고 삭제 | `removeFirst()` | `pollFirst()` |
| 뒤 꺼내고 삭제 | `removeLast()` | `pollLast()` |

### (c) 요소가 있는지 확인: `contains()`

1. **원본 출력:** 주어진 코드에 이미 있다.
2. **Green 확인:** `c1.contains("Green")`이 `true`라서 "is present"를 출력한다.
3. **Orange 확인:** 리스트에 Orange가 없어서 `false`이므로 `else`로 가서 "is not present"를 출력한다.

- `contains(Object o)`는 반환 타입이 `boolean`이라서 `if` 조건에 바로 넣을 수 있다.
- collections1 3-(c)에서 HashSet의 `contains()`를 썼는데, **이름은 같지만 동작 방식이 다르다.**

  | 컬렉션 | `contains()` 동작 | 속도 |
  |---|---|---|
  | HashSet (collections1 3-(c)) | 해시값으로 칸을 바로 찾음 | 평균 O(1) |
  | LinkedList / ArrayList | head부터 노드를 하나씩 따라가며 비교 | O(n) |

  "있는지 없는지" 검사를 아주 많이 해야 한다면 List보다 HashSet이 훨씬 빠르다.

- **`contains()`는 내부적으로 `equals()`로 비교한다.** collections1 2번에서 배운 "`==`는 주소 비교, `equals()`는 내용 비교"가 여기서도 적용된다. `String s = new String("Green");`처럼 새 객체를 만들면 `s == "Green"`은 `false`이지만 `c1.contains(s)`는 `true`이다. collections1 2번에서 직접 만든 `Set<T>`의 중복 검사도 같은 원리로 구현했다.

> ⚠ **주의: 대소문자를 구분한다** — `c1.contains("green")`은 `false`이다(실행 결과의 `contains("green") : false`). String의 `equals()`가 대소문자를 구분하기 때문이다. 대소문자 없이 찾으려면 반복문으로 `equalsIgnoreCase()`를 쓴다.
> ```java
> boolean found = false;
> for (String color : c1) {
>     if (color.equalsIgnoreCase("green")) {
>         found = true;
>         break;
>     }
> }
> ```

- **같은 코드 반복 줄이기:** Green과 Orange 검사 코드가 색 이름만 다르고 똑같다. 메소드로 빼고 collections1 3-(c)에서 배운 **삼항 연산자**를 쓰면 짧아진다. 과제 제출용으로는 주어진 주석 구조에 맞춘 정답 코드가 채점자가 보기에 더 명확하다.
  ```java
  static void check(LinkedList<String> list, String color) {
      System.out.println("Color " + color
              + (list.contains(color) ? " is" : " is not")
              + " present in the linked list.");
  }
  ```
- **위치까지 알고 싶다면 `indexOf()`:** collections1 4-(a)에서 배운 `indexOf()`를 쓰면 **있는지 + 어디 있는지**를 한 번에 알 수 있다(`c1.indexOf("Green")` → 1, `c1.indexOf("Orange")` → −1). `contains(x)`는 사실상 `indexOf(x) >= 0`과 같은 뜻이고, 자바의 LinkedList도 내부에서 실제로 이렇게 구현되어 있다.

### (d) ArrayList로 변환: 복사 생성자

1. **원본 출력:** `"Original linked list: " + linked_list` (콜론 뒤에 띄어쓰기가 있다)
2. **변환:** `new ArrayList<String>(linked_list)`로 LinkedList의 원소를 **같은 순서로** 담은 새 ArrayList를 만든다.
3. **출력:** 실행 결과가 `[...]` 형태가 아니라 **한 줄에 하나씩**이므로, for-each문으로 ArrayList의 원소를 하나씩 `println`한다.

문제의 코드 일부를 보면 `...` 다음에 닫는 중괄호 `}`가 하나 더 있다. 변환 뒤에 **블록이 있는 반복문(for문)으로 출력**하라는 뜻이라서, for-each문 `{ }`로 한 줄씩 출력했다.

- collections1 3-(a)에서 HashSet을 복제할 때 쓴 **복사 생성자**와 같다. ArrayList의 생성자는 **어떤 Collection이든** 받을 수 있어서, LinkedList, HashSet 등을 넣으면 그 원소들을 담은 ArrayList가 만들어진다.

  | 넣는 컬렉션 | 결과 ArrayList의 순서 |
  |---|---|
  | LinkedList (이 문제) | 원래 순서 그대로 |
  | HashSet | 해시 칸 순서 (collections1 3-(a) 참고) |
  | LinkedHashSet | 넣은 순서 |

  collections1 4-(d)에서 HashSet을 정렬하려고 `new ArrayList<>(hSet)`로 옮긴 것도 같은 방법이다.
- **변환 결과는 독립된 새 리스트이다.** 복사 생성자는 새 객체를 만들기 때문에, ArrayList를 바꿔도 원래 LinkedList는 그대로이다(실행 결과의 `ArrayList 수정 후 원본 : [Red, Green, Black, White, Pink]`). collections1 4-(e)의 `subList()`가 원본과 연결된 "창"이었던 것과 다르다.
- **다른 변환 방법:** collections1 4-(f)에서 배운 `addAll()`로도 같은 결과가 나온다(`ArrayList<String> list2 = new ArrayList<>(); list2.addAll(linked_list);`). 반대로 ArrayList를 LinkedList로 바꿀 때도 똑같이 `new LinkedList<>(arrayList)`를 쓰면 된다.

> ⚠ **주의: 대입(`=`)은 변환이 아니다**
> ```java
> List<String> bad = linked_list;                    // 컴파일은 되지만 변환이 아님!
> System.out.println(bad.getClass().getSimpleName()); // LinkedList
> ```
> `List` 타입 변수에 넣었을 뿐, 객체는 **여전히 LinkedList**이다. collections1 3-(a)에서 배운 것처럼 `=`는 같은 객체를 가리킬 뿐이니, 변환하려면 반드시 `new ArrayList<>(...)`로 **새 객체**를 만들어야 한다.

- **왜 변환하는가?** (a)의 표에서 봤듯이 LinkedList는 `get(i)`가 O(n)으로 느리고, ArrayList는 O(1)로 빠르다. 앞뒤로 넣고 빼는 작업이 많을 때는 LinkedList를 쓰고, 데이터를 다 넣은 뒤 **인덱스로 자주 꺼내 읽을 때**는 ArrayList로 변환해서 쓴다.
- **(참고) 왜 변수 타입을 `List`로 썼나?** collections1 4번에서 설명한 **인터페이스 타입으로 선언하는 방식**이다. `ArrayList<String> list = ...`로 써도 정답이다. 다만 (a), (b)에서 본 것처럼 `List`로 선언하면 `List`에 있는 메소드만 쓸 수 있다. 이 문제는 for-each로 출력만 하니 어느 쪽이든 상관없다.

### (e) 비었는지 확인: `isEmpty()` / `clear()`

1. **원본 출력:** (c), (d)와 같은 형식으로 출력한다.
2. **첫 번째 검사:** 원소가 5개 있으므로 `isEmpty()`가 `false`이다. 이 줄은 문제에 이미 주어져 있다.
3. **전부 지우기:** `c1.clear()`로 모든 원소를 삭제하고, 빈 리스트 `[]`를 출력한다.
4. **두 번째 검사:** 첫 번째 검사와 같은 줄을 한 번 더 쓴다. 이번에는 `true`가 나온다.

| 시점 | `size()` | `isEmpty()` | 출력 |
|---|---|---|---|
| clear 전 | 5 | `false` | `[Red, Green, Black, White, Pink]` |
| clear 후 | 0 | `true` | `[]` |

- `isEmpty()`의 반환 타입은 `boolean`이다. 문자열과 `+`로 이으면 `"false"`, `"true"`라는 글자로 바뀌어 출력된다. `size() == 0`과 같은 뜻이지만, collections1 3-(e)에서 말했듯이 `isEmpty()`가 의도를 더 바로 보여 준다. LinkedList는 원소 개수를 따로 저장해 두기 때문에 `isEmpty()`와 `size()`는 모두 O(1)이다.
- `clear()`는 collections1 3-(e)에서 HashSet에 썼던 것과 같은 메소드이다. List와 Set 모두 `Collection` 인터페이스를 구현하기 때문에 이름과 사용법이 같다. 반환값은 없고(`void`), **리스트 객체는 남고 내용만 비워진다.** 그래서 지운 뒤에도 `c1.add("X")`처럼 다시 쓸 수 있다.

> ⚠ **주의: "빈 리스트"와 `null`은 다르다**
>
> | 상태 | 뜻 | `isEmpty()` 호출 |
> |---|---|---|
> | `c1.clear()` 후 | 리스트는 **있는데** 원소가 0개 | `true` |
> | `c1 = null` | 리스트 객체가 **없음** | ❌ `NullPointerException` |
>
> `null`일 수도 있는 변수를 검사할 때는 `null`인지 먼저 확인한다.
> ```java
> if (c1 == null || c1.isEmpty()) {
>     System.out.println("리스트가 없거나 비어 있습니다.");
> }
> ```
> `||`는 앞의 조건이 `true`면 뒤를 실행하지 않는다(**단락 평가**, 2강). 그래서 `c1`이 `null`이면 `isEmpty()`를 호출하지 않아 예외가 나지 않는다.

**빈 리스트에서 조심할 메소드 ((b)와 연결)** — 리스트가 비었을 때 예외를 던지는 메소드가 있으니, `isEmpty()`로 먼저 확인하는 습관이 중요하다.

| 메소드 | 빈 리스트일 때 |
|---|---|
| `getFirst()`, `getLast()`, `removeFirst()` | ❌ `NoSuchElementException` |
| `get(0)`, `remove(0)` | ❌ `IndexOutOfBoundsException` |
| `peekFirst()`, `pollFirst()` | `null` 반환 (안전) |

### 1번 전체 정리

| 문제 | 작업 | 핵심 메소드 |
|---|---|---|
| (a) | 역순으로 반복 | `descendingIterator()` |
| (b) | 첫 번째 / 마지막 요소 | `getFirst()`, `getLast()` |
| (c) | 요소가 있는지 확인 | `contains(x)` |
| (d) | ArrayList로 변환 | `new ArrayList<>(linkedList)` |
| (e) | 비었는지 확인 | `isEmpty()`, `clear()` |

---

## 2. 장기 자랑 심사 점수 집계 (`ScoreTest`)

`12강 과제` · 📄 [`ScoreTest.java`](ScoreTest.java)

**문제:** 장기 자랑 프로그램에 필요한 심사 위원들의 점수를 집계하는 프로그램을 작성하여 보자. 점수는 0.0에서 10.0까지 가능하다. 10명의 점수 중에서 최저 점수와 최고 점수는 제외된다. ArrayList 컬렉션을 사용하라.

```text
점수를 입력하시오. : 1
점수를 입력하시오. : 2
...
점수를 입력하시오. : 10
최종점수 : 44.0
```

<!-- code: ScoreTest.java -->
```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class ScoreTest {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Double> scores = new ArrayList<>();

        while (scores.size() < 10) {                  // 실제로 저장된 개수를 기준으로 반복
            System.out.print("점수를 입력하시오. : ");
            double score = sc.nextDouble();
            if (score < 0.0 || score > 10.0) {
                System.out.println("0.0에서 10.0 사이의 점수를 입력하세요.");
                continue;
            }
            scores.add(score);                        // double → Double (오토박싱)
        }

        Double min = Collections.min(scores);
        Double max = Collections.max(scores);
        scores.remove(min);                           // Double 객체 → 값 버전 remove(Object)
        scores.remove(max);

        double total = 0.0;
        for (double s : scores) {                     // Double → double (언박싱)
            total += s;
        }

        System.out.println("최종점수 : " + total);
        sc.close();
    }
}
```
<!-- /code -->

**이 코드의 실행 예** (입력: 1 \~ 10)

```text
점수를 입력하시오. : 1
점수를 입력하시오. : 2
점수를 입력하시오. : 3
점수를 입력하시오. : 4
점수를 입력하시오. : 5
점수를 입력하시오. : 6
점수를 입력하시오. : 7
점수를 입력하시오. : 8
점수를 입력하시오. : 9
점수를 입력하시오. : 10
최종점수 : 44.0
```

**이 코드의 실행 예** (입력: 11, −1, 그다음 10 10 1 1 5 5 5 5 5 5)

```text
점수를 입력하시오. : 11
0.0에서 10.0 사이의 점수를 입력하세요.
점수를 입력하시오. : -1
0.0에서 10.0 사이의 점수를 입력하세요.
점수를 입력하시오. : 10
점수를 입력하시오. : 10
점수를 입력하시오. : 1
점수를 입력하시오. : 1
점수를 입력하시오. : 5
점수를 입력하시오. : 5
점수를 입력하시오. : 5
점수를 입력하시오. : 5
점수를 입력하시오. : 5
점수를 입력하시오. : 5
최종점수 : 41.0
```

범위를 벗어난 점수는 저장하지 않고 다시 입력받는다. 최고점(10)과 최저점(1)이 두 개씩 있어도 **하나씩만** 빠져서 10 + 1 + 5 × 6 = 41.0이 된다. 이 밖에 소수 점수(7.5 8.0 9.5 6.0 8.5 9.0 7.0 8.0 10.0 5.5 → 63.5)도 확인하였다.

### 1. 실행 결과에서 계산 방법 찾기

문제에 "최종점수"를 어떻게 계산하는지는 나와 있지 않아서, 실행 결과로 거꾸로 확인한다.

- 전체 합: 1 + 2 + … + 10 = **55**
- 최저 1과 최고 10을 빼면: 55 − 1 − 10 = **44** ✅
- 평균이라면 44 ÷ 8 = 5.5가 나와야 하니 평균은 아니다.

따라서 **최종점수 = 최저·최고를 뺀 나머지 8개 점수의 합**이다.

```text
10개 입력 (0.0~10.0 아니면 다시 입력)
  → ArrayList에 저장
  → 최솟값 1개, 최댓값 1개 삭제
  → 남은 8개 합산 → 출력
```

### 2. 핵심 개념

**① `ArrayList<Double>` — 왜 `double`이 아니라 `Double`인가** — collections1 1번에서 배운 것처럼 지네릭에는 **기본형을 넣을 수 없다.** 그래서 `ArrayList<double>`은 안 되고 래퍼 클래스 `Double`을 쓴다. 값을 넣고 꺼낼 때는 컴파일러가 자동으로 변환해 준다.

```java
scores.add(score);            // double → Double (오토박싱)
for (double s : scores)       // Double → double (언박싱)
```

**② 입력 개수 대신 리스트 크기로 반복하기** — `for (int i = 0; i < 10; i++)`로 쓰면 잘못된 점수를 입력했을 때도 한 번이 지나가 버린다. `while (scores.size() < 10)`처럼 **리스트에 실제로 저장된 개수**를 기준으로 반복하면, 잘못 입력한 경우 `continue`로 저장을 건너뛰고 10개가 모일 때까지 계속 입력받는다.

**③ `Collections.min()` / `Collections.max()`** — collections1 4-(d)의 `Collections.sort()`처럼 `Collections` 클래스의 static 메소드이다. 리스트 전체를 한 번 훑어서 가장 작은 값, 가장 큰 값을 돌려준다. 비교 기준은 collections1 4-(d)에서 배운 `compareTo()`이다.

> ⚠ **주의: `remove()`의 함정 (collections1 4-(c)와 연결)** — collections1 4-(c)에서 `remove()`는 **인덱스 버전**과 **값 버전** 두 가지가 있다고 배웠다.
> ```java
> Double min = Collections.min(scores);
> scores.remove(min);   // Double 객체 → 값 버전 remove(Object) 호출 ✅
> ```
> - 값 버전은 **앞에서부터 처음 찾은 것 하나만** 지운다. 그래서 `10 10 1 1 ...`처럼 최고점이 두 개여도 하나만 빠져서 41.0이 나왔다. "최저 점수와 최고 점수는 제외"라는 조건에 맞는 동작이다.
> - 만약 점수가 `Integer`였다면 `scores.remove(1)`처럼 `int`를 넘기는 순간 **인덱스 1번이 지워지는** 버그가 생긴다. 이 코드는 `min`, `max`를 `Double` 객체 변수로 받아서 넘기므로 안전하다. 값을 지울 때는 **래퍼 객체로 넘기는 습관**을 들인다.

**④ 다른 풀이: 정렬 후 양 끝 빼기** — collections1 4-(d)(정렬)와 4-(e)(`subList`)를 합치면 이렇게도 풀 수 있다. 직접 실행해서 44.0을 확인했다.

```java
Collections.sort(scores);   // [1.0, 2.0, ..., 10.0]
double total = 0.0;
for (double s : scores.subList(1, scores.size() - 1)) {   // 맨 앞(최저)·맨 뒤(최고) 제외
    total += s;
}
```

또는 리스트를 바꾸지 않고 계산만 할 수도 있다.

```java
double sum = 0.0;
for (double s : scores) sum += s;
double total = sum - Collections.min(scores) - Collections.max(scores);
```

세 방법 모두 결과가 같다. 정답 코드는 "최저·최고를 **제외**한다"는 문제의 뜻이 가장 잘 보이는 `remove()` 방식을 썼다.

> 💡 **참고: 실수 계산의 오차** — `System.out.println(0.1 + 0.2);`는 `0.30000000000000004`이다. `double`은 2진수로 저장되기 때문에 0.1 같은 소수를 정확히 표현하지 못한다(2강). 실제 대회처럼 7.3, 8.1 같은 점수를 많이 더하면 결과 끝자리에 오차가 붙을 수 있다. 출력을 깔끔하게 하려면 소수 첫째 자리까지만 표시한다(`System.out.printf("최종점수 : %.1f%n", total);`).

---

## 3. 영어 사전 (`Dictionary`)

`12강 과제` · 📄 [`Dictionary.java`](Dictionary.java)

**문제:** 영어 사전을 구현하여 보자. 사용자가 단어를 입력하면 단어의 설명을 보여준다. 사전에 단어를 추가하거나 검색, 삭제할 수 있는 간단한 메뉴 시스템도 구현한다. Map 컬렉션을 사용하도록 한다.

```text
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>2
단어 입력 : boy
boy의 의미는 소년
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>2
단어 입력 : girl
찾는 단어가 없습니다.
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>3
단어 입력 : evening
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>2
단어 입력 : evening
찾는 단어가 없습니다.
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>4
```

<!-- code: Dictionary.java -->
```java
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Dictionary {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Map<String, String> dic = new HashMap<>();

        dic.put("boy", "소년");
        dic.put("evening", "저녁");
        dic.put("school", "학교");
        dic.put("apple", "사과");

        while (true) {
            System.out.println("1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT");
            System.out.print(">>");
            String menu = sc.nextLine().trim();

            if (menu.equals("1")) {
                System.out.print("단어 입력 : ");
                String word = sc.nextLine().trim();
                System.out.print("의미 입력 : ");
                String meaning = sc.nextLine().trim();
                if (dic.containsKey(word)) {
                    System.out.println("이미 있는 단어라서 의미를 수정했습니다.");
                }
                dic.put(word, meaning);
            } else if (menu.equals("2")) {
                System.out.print("단어 입력 : ");
                String word = sc.nextLine().trim();
                String meaning = dic.get(word);           // 없으면 null
                if (meaning != null) {
                    System.out.println(word + "의 의미는 " + meaning);
                } else {
                    System.out.println("찾는 단어가 없습니다.");
                }
            } else if (menu.equals("3")) {
                System.out.print("단어 입력 : ");
                String word = sc.nextLine().trim();
                if (dic.remove(word) == null) {           // 지운 값을 돌려준다. 없으면 null
                    System.out.println("찾는 단어가 없습니다.");
                }
            } else if (menu.equals("4")) {
                break;
            } else {
                System.out.println("잘못된 메뉴입니다.");
            }
        }
        sc.close();
    }
}
```
<!-- /code -->

**이 코드의 실행 예** (문제의 입력 + 단어 추가 · 수정 · 잘못된 메뉴)

```text
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>2
단어 입력 : boy
boy의 의미는 소년
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>2
단어 입력 : girl
찾는 단어가 없습니다.
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>3
단어 입력 : evening
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>2
단어 입력 : evening
찾는 단어가 없습니다.
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>1
단어 입력 : boy
의미 입력 : 남자 아이
이미 있는 단어라서 의미를 수정했습니다.
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>2
단어 입력 : boy
boy의 의미는 남자 아이
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>9
잘못된 메뉴입니다.
1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT
>>4
```

### 1. 실행 결과에서 조건 읽어 내기

| 실행 결과 | 알 수 있는 것 |
|---|---|
| 추가하지 않았는데 `boy의 의미는 소년`이 나옴 | 사전에 **미리 넣어 둔 단어**가 있어야 함 |
| `girl` → 찾는 단어가 없습니다 | girl은 미리 넣으면 안 됨 |
| 3번으로 `evening` 삭제 → 메시지 없이 바로 메뉴 | evening도 미리 들어 있어야 하고, 삭제에 성공하면 **아무것도 출력하지 않음** |
| 삭제 후 `evening` 검색 → 없음 | 실제로 지워졌는지 확인하는 장면 |
| 4 입력 후 출력 없음 | 종료 메시지 없이 끝냄 |

단어 추가(1번) 화면은 실행 결과에 나오지 않아서, `단어 입력 : `, `의미 입력 : ` 순서로 받도록 만들었다. "단어 → 뜻"처럼 **하나를 넣으면 짝이 되는 값이 나오는 구조**이므로 `Map<String, String>`을 쓴다. 메뉴 반복은 collections1 2번(`Set`)에서 쓴 `while (true)` 구조를 그대로 쓴다.

### 2. 핵심 개념

**① Map이란? — 키(key)와 값(value)의 쌍** → 강의 노트 [12-5](../../1-lecture/12-5-map-hashmap-treemap-linkedhashmap.md)

| key (영어 단어) | value (뜻) |
|---|---|
| boy | 소년 |
| evening | 저녁 |
| school | 학교 |

- **키는 중복될 수 없고, 값은 중복될 수 있다.** collections1 3번의 Set이 "중복 없는 값의 모음"이었다면, Map은 "**중복 없는 키 + 거기에 붙은 값**"이다.
- 실제로 `HashMap`의 키들은 내부에서 HashSet과 같은 해시 방식으로 관리된다. 그래서 검색, 추가, 삭제가 평균 O(1)로 빠르고, 출력 순서는 보장되지 않는다.

**② 이 문제에서 쓴 Map 메소드**

| 메소드 | 기능 | 반환값 |
|---|---|---|
| `put(key, value)` | 추가. **키가 이미 있으면 값을 덮어씀** | 이전 값 (없었으면 `null`) |
| `get(key)` | 키로 값 찾기 | 값 (없으면 `null`) |
| `remove(key)` | 키로 삭제 | 지운 값 (없었으면 `null`) |
| `containsKey(key)` | 키가 있는지 검사 | `true` / `false` |

`get()`과 `remove()`가 **없으면 `null`을 돌려준다**는 점을 이용해서, 따로 `containsKey()`를 부르지 않고 `null`인지만 검사해서 "찾는 단어가 없습니다."를 출력했다.

> ⚠ **주의: `put()`은 덮어쓴다**
> ```java
> dic.put("boy", "소년");
> dic.put("boy", "남자 아이");   // 새로 추가되지 않고 값이 바뀜
> dic.get("boy");                // "남자 아이"
> ```
> collections1 4-(b)의 `set()`처럼 **덮어쓰기**이다. 그래서 추가 메뉴에서 `containsKey()`로 먼저 검사해서, 이미 있는 단어면 수정했다고 알려 주도록 했다. 덮어쓰지 않고 막고 싶다면 `putIfAbsent(word, meaning)`을 쓰면 된다.

> ⚠ **주의: `nextInt()`와 `nextLine()`을 섞으면 생기는 버그** — 메뉴를 `nextInt()`로 받고 뜻을 `nextLine()`으로 받으면 흔히 이런 문제가 생긴다.
> ```java
> int menu = sc.nextInt();        // "1"만 읽고, 엔터(\n)는 남김
> String word = sc.nextLine();    // 남은 엔터를 읽어서 빈 문자열 ""이 들어감!
> ```
> 그래서 정답 코드는 **모든 입력을 `nextLine()`으로 받고**, 메뉴는 문자열로 비교했다. 이렇게 하면 "남자 아이"처럼 **띄어쓰기가 있는 뜻**도 한 번에 받을 수 있고, 숫자가 아닌 값을 입력해도 프로그램이 멈추지 않는다. `.trim()`은 앞뒤 공백을 지워서 `" boy"`처럼 실수로 띄어 쓴 입력도 찾을 수 있게 한다.

**③ 문자열 비교는 `equals()`** — `menu.equals("1")`은 ✅, `menu == "1"`은 ❌이다. 입력받은 문자열은 새 객체라서 `==`로 비교하면 `false`가 나올 수 있다. collections1 2번부터 계속 나온 **`==`는 주소, `equals()`는 내용** 비교 원칙이다. HashMap도 키를 찾을 때 내부에서 `hashCode()`와 `equals()`를 쓰기 때문에, 입력받은 `"boy"`로 미리 넣은 `"boy"`를 찾을 수 있다.

**④ (참고) 전체 단어 출력과 다른 Map** — 사전 전체를 보여 주는 메뉴를 추가하고 싶다면 `entrySet()`으로 순회한다(퀴즈 5번).

```java
for (Map.Entry<String, String> e : dic.entrySet()) {
    System.out.println(e.getKey() + " : " + e.getValue());
}
```

collections1 3-(c)에서 본 Set 종류처럼 Map에도 세 가지가 있다.

| 클래스 | 순서 |
|---|---|
| `HashMap` | 순서 보장 안 됨 (정답 코드) |
| `LinkedHashMap` | 넣은 순서 유지 |
| `TreeMap` | 키의 알파벳순 정렬 → 진짜 사전처럼 출력하려면 이것 |

`new HashMap<>()`을 `new TreeMap<>()`으로 바꾸기만 하면 나머지 코드는 그대로 동작한다. 변수를 `Map` 인터페이스 타입으로 선언해 둔 덕분이다(collections1 4번에서 설명한 방식).

---

## 4. 학생 정보 관리 (`StudentManager`)

`12강 과제` · 📄 [`StudentManager.java`](StudentManager.java)

**문제:** 학생들의 정보를 저장하고 검색할 수 있는 프로그램을 작성하여 보자. 학생들의 정보는 Student 클래스로 표현된다. Student 클래스는 학생의 이름, 주소, 학번, 전화번호 등을 필드로 갖는다. 적절한 getter와 setter를 추가하라. 학생들의 정보를 추가하고 검색, 삭제하는 간단한 메뉴 시스템도 제공한다. LinkedList 컬렉션을 사용하도록 한다.

```text
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>1
학생 이름 : kkk
주     소 : ad1
학     번 : 1
전화 번호 : 123-456
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>1
학생 이름 : ppp
주     소 : ad2
학     번 : 2
전화 번호 : 234-567
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>2
학번 : 1
학생 이름 : kkk
주     소 : ad1
학     번 : 1
전화 번호 : 123-456
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>3
학번 : 1
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>2
학번 : 1
찾는 이름이 없습니다.
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>
```

<!-- code: StudentManager.java -->
```java
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Scanner;

class Student {
    private String name;
    private String address;
    private String id;
    private String phone;

    public Student(String name, String address, String id, String phone) {
        this.name = name;
        this.address = address;
        this.id = id;
        this.phone = phone;
    }

    public String getName()    { return name; }
    public String getAddress() { return address; }
    public String getId()      { return id; }
    public String getPhone()   { return phone; }

    public void setName(String name)       { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setId(String id)           { this.id = id; }
    public void setPhone(String phone)     { this.phone = phone; }

    public void print() {
        System.out.println("학생 이름 : " + name);
        System.out.println("주     소 : " + address);
        System.out.println("학     번 : " + id);
        System.out.println("전화 번호 : " + phone);
    }
}

public class StudentManager {
    private static LinkedList<Student> list = new LinkedList<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT");
            System.out.print(">>");
            String menu = sc.nextLine().trim();

            switch (menu) {
                case "1": addStudent();    break;
                case "2": searchStudent(); break;
                case "3": deleteStudent(); break;
                case "4": sc.close(); return;
                default: System.out.println("잘못된 메뉴입니다.");
            }
        }
    }

    private static void addStudent() {
        System.out.print("학생 이름 : ");
        String name = sc.nextLine().trim();
        System.out.print("주     소 : ");
        String address = sc.nextLine().trim();
        System.out.print("학     번 : ");
        String id = sc.nextLine().trim();
        System.out.print("전화 번호 : ");
        String phone = sc.nextLine().trim();

        if (findById(id) != null) {
            System.out.println("이미 존재하는 학번입니다.");
            return;
        }
        list.add(new Student(name, address, id, phone));
    }

    private static void searchStudent() {
        System.out.print("학번 : ");
        String id = sc.nextLine().trim();
        Student s = findById(id);
        if (s != null) {
            s.print();
        } else {
            System.out.println("찾는 이름이 없습니다.");
        }
    }

    private static void deleteStudent() {
        System.out.print("학번 : ");
        String id = sc.nextLine().trim();
        Iterator<Student> it = list.iterator();
        while (it.hasNext()) {
            if (it.next().getId().equals(id)) {
                it.remove();                      // 방금 next() 로 꺼낸 학생을 안전하게 삭제
                return;
            }
        }
        System.out.println("찾는 이름이 없습니다.");
    }

    private static Student findById(String id) {
        for (Student s : list) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }
}
```
<!-- /code -->

**이 코드의 실행 예** (문제의 입력 + 같은 학번 다시 추가 · 종료)

```text
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>1
학생 이름 : kkk
주     소 : ad1
학     번 : 1
전화 번호 : 123-456
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>1
학생 이름 : ppp
주     소 : ad2
학     번 : 2
전화 번호 : 234-567
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>2
학번 : 1
학생 이름 : kkk
주     소 : ad1
학     번 : 1
전화 번호 : 123-456
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>3
학번 : 1
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>2
학번 : 1
찾는 이름이 없습니다.
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>1
학생 이름 : qqq
주     소 : ad3
학     번 : 2
전화 번호 : 345-678
이미 존재하는 학번입니다.
1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT
>>4
```

### 1. 실행 결과에서 조건 읽어 내기

| 실행 결과 | 알 수 있는 것 |
|---|---|
| 이름, 주소, 학번, 전화번호를 입력 | Student 필드 4개 |
| 검색과 삭제 모두 `학번 : `으로 입력 | **학번이 학생을 구분하는 기준(키)** |
| 삭제에 성공하면 메시지 없이 바로 메뉴 | 3번 문제(사전)와 같은 방식 |
| 삭제 후 같은 학번을 검색하면 없음 | 실제로 리스트에서 지워졌는지 확인하는 장면 |

```text
Student 클래스    : 학생 한 명의 데이터 (필드 + getter/setter + print)
StudentManager  : LinkedList<Student>로 여러 학생 관리, 메뉴 처리
  ├ addStudent()     추가
  ├ searchStudent()  검색
  ├ deleteStudent()  삭제
  └ findById()       학번으로 찾기 (추가·검색에서 함께 사용)
```

기능마다 메소드를 나누면 `main`의 `switch`가 짧고 읽기 쉬워진다. 학번으로 찾는 코드는 추가(중복 검사)와 검색에서 둘 다 필요해서 `findById()` 하나로 묶었다.

### 2. 핵심 개념

**① 클래스 = 데이터를 묶는 틀** — 학생 한 명의 정보 4개를 따로 저장하면 리스트가 4개 필요하다. `Student` 클래스로 묶으면 **학생 1명 = 객체 1개**가 되어, `LinkedList<Student>` 하나로 관리할 수 있다. collections1 1번의 지네릭 덕분에 리스트에 **직접 만든 클래스**도 넣을 수 있다.

**② 캡슐화와 getter / setter** — collections1 1번(`Pair`)에서 배운 캡슐화를 그대로 쓴다(7강).

- 필드는 `private`으로 숨겨서 밖에서 `s.name = ...`처럼 직접 바꾸지 못하게 한다.
- 읽을 때는 `getXxx()`, 바꿀 때는 `setXxx()`를 쓴다.
- 문제에서 "적절한 getter와 setter를 추가하라"고 했으니 필드 4개 모두 만들었다. 지금 메뉴에서는 setter를 쓰지 않지만, "학생정보 수정" 메뉴를 추가한다면 이렇게 쓴다.
  ```java
  Student s = findById("2");
  if (s != null) s.setPhone("010-1111-2222");
  ```

> ⚠ **주의: 학번을 `String`으로 저장한 이유**
> - `nextInt()`와 `nextLine()`을 섞으면 남은 엔터 때문에 다음 입력이 빈 문자열이 되는 버그가 생긴다(3번 문제 ⚠). 모든 입력을 `nextLine()`으로 받으면 이 문제가 없다.
> - 학번은 더하거나 빼는 숫자가 아니라 **식별 번호**이다. `"2024001"`, `"0012"`처럼 앞자리 0이 있어도 문자열이면 그대로 지켜진다. 전화번호 `123-456`도 `-`가 있어서 문자열이어야 한다.
> - 문자열이니까 비교는 반드시 `equals()`로 한다.

> ⚠ **주의: 객체 리스트에서는 `contains()`로 찾을 수 없다** — 1-(c)에서 `contains("Green")`으로 찾았지만, 여기서는 쓸 수 없다.
> ```java
> list.contains("1");   // ❌ Student 객체와 문자열 "1"을 비교하니 항상 false
> ```
> `contains()`는 원소 전체를 `equals()`로 비교하는데, 우리가 가진 건 학번 하나뿐이다. 그래서 for-each로 돌면서 **각 학생의 `getId()`를 꺼내 비교**한다. 이것이 `findById()`이다.

> ⚠ **주의: 삭제는 Iterator의 `remove()`로** — collections1 3-(e)에서 for-each 안에서 `list.remove()`를 하면 `ConcurrentModificationException`이 난다고 배웠다. 그래서 삭제는 Iterator로 돌면서 `it.remove()`를 쓴다(방금 `next()`로 꺼낸 학생을 삭제).
>
> 1-(a)에서 비교했듯이 LinkedList는 노드의 연결만 바꾸면 되기 때문에, Iterator로 위치를 찾은 뒤 지우는 작업이 **O**(1)로 빠르다. 이 문제에서 LinkedList를 쓰는 이유가 여기에 있다. Java 8 이상이라면 한 줄로도 쓸 수 있다.
> ```java
> boolean removed = list.removeIf(s -> s.getId().equals(id));
> if (!removed) System.out.println("찾는 이름이 없습니다.");
> ```

**③ `static` 필드와 메소드** — `main`이 `static`이라서, `main`에서 바로 부르는 `addStudent()` 같은 메소드와 함께 쓰는 `list`, `sc`도 `static`으로 선언했다(7강). `Scanner`를 메소드마다 새로 만들지 않고 **하나를 같이 쓰는 것**이 입력 버그를 막는 데도 좋다.

**④ (참고) Map으로 바꾸면?** — 3번 문제처럼 학번을 키로 쓰는 `Map<String, Student>`를 쓰면 검색과 삭제가 `get(id)`, `remove(id)` 한 줄로 끝나고 O(1)로 빠르다. 이 문제는 **LinkedList를 쓰라는 조건**이 있어서 리스트로 구현했지만, 실무에서 "키로 찾기"가 주된 작업이라면 Map이 더 알맞은 자료구조이다.

| 작업 | LinkedList (정답 코드) | HashMap |
|---|---|---|
| 학번으로 검색 | 처음부터 훑음 O(n) | `get(id)` O(1) |
| 학번으로 삭제 | 훑어서 찾은 뒤 삭제 O(n) | `remove(id)` O(1) |
| 넣은 순서 유지 | ✅ | ❌ (LinkedHashMap이면 ✅) |

---

## 5. 로또 번호 생성기 (`Lotto`)

`12강 과제` · 📄 [`Lotto.java`](Lotto.java)

**문제:** 로또 번호를 생성하는 프로그램을 작성하여 보자. 로또는 1부터 45까지의 숫자 중에서 6개를 무작위로 선택한다. 로또 번호는 중복되면 안 된다. 따라서 컬렉션 중에서 Set을 사용하는 것이 바람직하다. 난수 발생기를 이용하여 0부터 45 사이의 난수를 발생한다. 생성된 난수는 삽입 메서드를 사용하여 Set에 추가한다.

```text
로또 번호 발생기
로또 번호 : 2 37 38 23 9 31
```

<!-- code: Lotto.java -->
```java
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class Lotto {
    public static void main(String[] args) {
        Set<Integer> lotto = new HashSet<>();
        Random rand = new Random();

        while (lotto.size() < 6) {           // 중복이면 add() 가 무시되므로 6개가 될 때까지 반복
            int num = rand.nextInt(45) + 1;  // 0 ~ 44 → 1 ~ 45
            lotto.add(num);
        }

        System.out.println("로또 번호 발생기");
        System.out.print("로또 번호 : ");
        for (int n : lotto) {
            System.out.print(n + " ");
        }
        System.out.println();
    }
}
```
<!-- /code -->

**이 코드의 실행 예** (난수라서 실행할 때마다 번호가 다르다)

```text
로또 번호 발생기
로또 번호 : 16 19 7 41 10 44
```

추가로 10만 번 돌려서 확인했다. 번호는 항상 정확히 6개였고, 가장 작은 번호는 1, 가장 큰 번호는 45였다.

> 💡 **참고:** 문제에는 "0부터 45 사이의 난수"라고 되어 있지만, 0번 공은 없으니 1 \~ 45가 맞다. 그래서 `nextInt(45) + 1`로 만들었다(아래 ② 참고).

### 1. 풀이 과정

1. **Set 준비:** 로또 번호는 중복되면 안 되므로 `HashSet<Integer>`를 쓴다.
2. **난수 발생:** `Random`으로 1 \~ 45 사이의 수를 만든다.
3. **추가 반복:** `add()`로 넣다가 **Set의 크기가 6이 되면** 멈춘다. 같은 번호가 나오면 Set이 알아서 무시하기 때문에, 그 번은 크기가 늘지 않고 한 번 더 뽑는다.
4. **출력:** for-each로 Set의 번호를 하나씩 출력한다.

```text
뽑기: 7  → {7}           size 1
뽑기: 23 → {7, 23}       size 2
뽑기: 7  → 중복! 무시     size 2  ← 한 번 더 뽑음
뽑기: 41 → {7, 23, 41}   size 3
...
size 6 → 종료
```

### 2. 핵심 개념

**① Set으로 중복을 자동으로 막기** — collections1 3번에서 배운 Set의 "**중복 불가**" 성질을 그대로 이용한다. `add()`는 이미 있는 값이면 넣지 않고 `false`를 돌려준다.

```java
Set<Integer> t = new HashSet<>();
t.add(5);   // true  (추가됨)
t.add(5);   // false (이미 있음 → 무시)
```

배열을 쓰면 "이미 뽑은 번호인가?"를 매번 직접 검사해야 하는데(collections1 2번의 `contains()`처럼), Set은 이 일을 대신 해 준다.

**② ⚠ `Random.nextInt(n)`의 범위**

| 코드 | 나오는 수 |
|---|---|
| `rand.nextInt(45)` | 0 \~ 44 (45는 안 나옴) |
| `rand.nextInt(45) + 1` | 1 \~ 45 ✅ |
| `rand.nextInt(46)` | 0 \~ 45 (0이 나올 수 있어 ❌) |

`nextInt(n)`은 **0 이상 n 미만**이다. collections1 4-(e)의 `subList(from, to)`처럼 끝 숫자는 포함되지 않는다. 그래서 1부터 시작하게 하려면 +1을 한다. `Math.random()`으로도 같은 범위를 만들 수 있다(`int num = (int) (Math.random() * 45) + 1;` → 0.0 이상 1.0 미만 × 45 = 0 \~ 44 → +1).

**③ 출력 순서** — 실행 결과의 번호가 뽑은 순서도, 크기순도 아닌 것은 HashSet이 **순서를 보장하지 않기** 때문이다(collections1 3-(a)). 실제 로또처럼 작은 수부터 보여 주려면 `TreeSet<Integer>`를 쓰면 된다. `new HashSet<>()`을 `new TreeSet<>()`으로 바꾸기만 하면 `로또 번호 : 7 10 16 19 41 44`처럼 정렬되어 나온다.

> 💡 **참고: 다른 풀이 — 섞어서 앞 6개 뽑기** — 1 \~ 45를 리스트에 다 넣고 `Collections.shuffle()`로 섞은 뒤 앞에서 6개를 꺼내도 된다. 중복 검사 자체가 필요 없는 방법이다.
> ```java
> List<Integer> balls = new ArrayList<>();
> for (int i = 1; i <= 45; i++) balls.add(i);
> Collections.shuffle(balls);
> List<Integer> pick = balls.subList(0, 6);
> ```

[🏠 12주차 학습 가이드](../../README.md)

---

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/collections1/README.md) · **[📮 과제](../collections1/README.md)**

[◀ 12주차 과제 · collections1](../collections1/README.md) · 다음: [13주차 학습 가이드: 파일 입출력 ▶](../../../week13-file-io/README.md)
