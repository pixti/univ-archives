# 12-3. 지네릭과 컬렉션 3: List 인터페이스와 관련 클래스 (ArrayList · Vector · Stack)

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12-2. 지네릭과 컬렉션 2: 컬렉션 · Iterator · Set 인터페이스와 관련 클래스](12-2-collections-iterator-set.md) · 다음: [12-4. 지네릭과 컬렉션 4: Queue 관련 클래스 (PriorityQueue · LinkedList) ▶](12-4-queue-priorityqueue-linkedlist.md)

> 관련 코드: [`code/ArrayListTest.java`](code/ArrayListTest.java), [`code/VectorTest.java`](code/VectorTest.java), [`code/StackTest.java`](code/StackTest.java), [`2-quiz/GenericCollectionQuiz.java`](../2-quiz/GenericCollectionQuiz.java)

**목차**

1. List 인터페이스와 관련 클래스
2. ArrayList
3. [실습] ArrayList 주요 기능
4. Vector
5. Stack

---

## 1. List 인터페이스와 관련 클래스

`List`를 구현한 클래스들은 요소들에 **순서를 부여**하여 저장한다.

- **인덱스로 위치를 지정**하여 찾을 수 있다(`get(0)`, `set(1, x)`). 배열처럼 0부터 시작한다.
- **동일한 요소를 중복 저장**할 수 있다. 중복을 허용하지 않는 Set(12-2)과 다른 점이다.

| 클래스 | 구현 | 특징 |
|---|---|---|
| `ArrayList` | 동적 배열 | 가장 많이 사용한다. 크기가 자동으로 늘어난다. |
| `Vector` | 동적 배열 | ArrayList와 거의 동일하다. **동기화**를 제공한다(thread-safe). |
| `Stack` | Vector 상속 | LIFO(후입선출) 스택 |
| `LinkedList` | 연결 리스트 | List와 Queue를 모두 구현한다(12-4). |

```mermaid
classDiagram
    direction TB
    class List { <<interface>> }
    class Queue { <<interface>> }
    List <|.. ArrayList
    List <|.. Vector
    Vector <|-- Stack
    List <|.. LinkedList
    Queue <|.. LinkedList
```

---

## 2. ArrayList

`List` 인터페이스를 구현한 클래스 중 **가장 많이 사용**되는 클래스이다.

- 필요한 경우 **현 크기보다 50%** 자동으로 크기를 확장한다(내부 배열이 꽉 차면 1.5배 크기의 새 배열을 만들어 복사한다).
- `get` 메소드와 `set` 메소드를 이용하여 인덱스로 **직접 접근**할 수 있다. 내부가 배열이라 몇 번째 요소든 바로 찾는다(O(1)).
- `add` 메소드와 `remove` 메소드를 이용하여 요소를 추가하거나 제거한다.

```java
ArrayList<Integer> al = new ArrayList<Integer>();
al.add(5);              // 5가 boxing되어 Integer 객체로 변환되어 리스트의 맨 끝에 추가
al.add(0, 10);          // 인덱스 0의 위치에 10을 추가 (뒤의 요소는 한 칸씩 밀린다) → [10, 5]
int n = al.get(1);      // 인덱스 1의 위치의 값을 읽음 → 5 (unboxing)
al.set(0, 8);           // 인덱스 0의 위치의 요소의 값을 8로 변경 → [8, 5]
int len = al.size();    // 요소의 개수 반환 → 2
al.remove(1);           // 인덱스 1 위치의 요소 삭제 → [8]
```

| 메소드 | 동작 | 크기 변화 | 반환값 |
|---|---|---|---|
| `add(x)` | 맨 끝에 추가 | +1 | `true` |
| `add(i, x)` | 인덱스 i에 **끼워 넣기** (뒤를 밀어냄) | +1 | 없음 |
| `get(i)` | 인덱스 i의 값 읽기 | 그대로 | 값 |
| `set(i, x)` | 인덱스 i의 값 **덮어쓰기** | 그대로 | 이전 값 |
| `remove(i)` | 인덱스 i의 요소 삭제 (뒤를 당김) | −1 | 지운 값 |
| `remove(x)` | 값 x를 앞에서 찾아 하나 삭제 | −1 | 지웠으면 `true` |

> ⚠ **주의: 슬라이드 코드의 `a1`과 `removeRange`**
> - 슬라이드의 `a1.add(0, 10);`, `a1.removeRange(0,3);`은 `al`(소문자 L)의 오타이다. 숫자 1과 소문자 l은 헷갈리기 쉬워서 변수 이름에는 잘 쓰지 않는다.
> - `removeRange(from, to)`는 ArrayList의 **`protected` 메소드**라서 다른 클래스에서 `al.removeRange(0, 3)`처럼 호출하면 컴파일 오류이다([10-1 접근 제어](../../week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#접근자에-따른-접근-범위)). 범위를 지우려면 `al.subList(0, 3).clear();`를 쓴다.
> - 또 범위는 "0부터 3까지"가 아니라 **시작 포함, 끝 미포함**이다. `subList(0, 3)`은 인덱스 0, 1, 2이다(과제 collections1 4-(e)).

> ⚠ **주의: `Integer` 리스트의 `remove()`** — `al.remove(1)`의 `1`은 `int`이므로 **인덱스 1**을 지운다. 값 1을 지우려면 `al.remove(Integer.valueOf(1))`처럼 객체로 넘긴다(과제 collections1 4-(c)).

![ArrayList의 add · set · remove](images/arraylist-ops.svg)

---

## 3. [실습] ArrayList 주요 기능

```java
import java.util.*;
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
        for (int i = 0; i < list.size(); i++) {
            System.out.println("Index: " + i + " - Item: " + list.get(i));
        }
        // 데이터 반복 처리 - 두번째 방법
        for (String str : list) {
            System.out.println("Item is: " + str);
        }
        // 데이터 반복 처리 - 세번째 방법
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

```
구성 데이터 : [aaa, bbb, ccc, ddd]
bbb의 위치 : 1
비어 있음 : false포함 여부 : true
리스트의 크기 : 4
0번째 위치 데이터 : aaa
(반복 처리 3가지 : aaa bbb ccc ddd)
수정 후 리스트 : [aaa, eee, ccc, ddd]
리스트의 최종 내용 : [eee, ddd]
변환 배열 : [eee, ddd]
```

→ [`code/ArrayListTest.java`](code/ArrayListTest.java) (전체 실행 결과는 [예제 코드 README](code/README.md#실습-arraylist-주요-기능))

- `System.out.println("구성 데이터 : " + list)`처럼 리스트를 문자열과 이으면 `toString()`이 호출되어 `[aaa, bbb, ccc, ddd]` 형태로 출력된다.
- `indexOf(x)`는 값 x의 인덱스를 앞에서부터 찾는다. 없으면 −1이다. `contains(x)`는 있는지만 알려 준다. 둘 다 내부적으로 `equals()`로 비교하고 처음부터 훑으므로 O(n)이다.

| 반복 방법 | 코드 | 특징 |
|---|---|---|
| ① 인덱스 for문 | `for (int i = 0; i < list.size(); i++) list.get(i)` | 인덱스가 필요할 때. LinkedList에서는 느리다(12-4). |
| ② for-each | `for (String str : list)` | 가장 간단하다. 내부적으로 Iterator를 쓴다. |
| ③ Iterator | `for (Iterator<String> it = list.iterator(); it.hasNext();)` | 반복하면서 `it.remove()`로 지울 수 있다. |

- `list.remove(0)`은 인덱스 0("aaa")을, `list.remove("ccc")`는 값이 "ccc"인 첫 요소를 지운다. 이 순서로 지우면 `[aaa, eee, ccc, ddd]` → `[eee, ccc, ddd]` → `[eee, ddd]`가 된다.
- `toArray(new String[list.size()])`는 크기가 맞는 `String` 배열을 넘겨 그 배열에 채워 받는다. 인수 없는 `toArray()`는 `Object[]`을 돌려주므로 `String[]`에 바로 넣을 수 없다.

---

## 4. Vector

`ArrayList`와 다르게 Vector는 **한 순간에 한 쓰레드에서만 접근** 가능하게 데이터가 **동기화**(synchronized)된다.

- Vector는 꽉 차면 **현 사이즈의 100%만큼** 증가한다(2배). ArrayList는 50%(1.5배)이다.
- ArrayList는 동기화되어 있지 않아 Vector보다 **속도는 빠르나**, 여러 쓰레드가 동시에 접근하면 **데이터의 불일치 문제**가 발생할 소지가 있다.

```java
Vector<Integer> v = new Vector<Integer>();
int c = v.capacity();      // 현 용량 반환 (기본 10)
v.removeAllElements();     // 모든 요소 제거 (ArrayList에도 적용 → ArrayList는 clear())
```

| 구분 | ArrayList | Vector |
|---|---|---|
| 동기화 (thread-safe) | ❌ | ✅ |
| 속도 | 빠름 | 동기화 비용만큼 느림 |
| 꽉 찼을 때 증가 | 50% (1.5배) | 100% (2배) |
| `capacity()` | 없음 | 있음 |

- 💡 "동기화"는 여러 쓰레드가 같은 객체를 동시에 고칠 때 한 번에 하나만 들어가게 하는 것이다. 융합프로젝트 [12-2 쓰레드 동기화](../../../../computer-engineering/convergence-project/week12-multithreading/12-2-thread-synchronization.md#3-synchronized)의 `synchronized`가 그 방법이며, `Vector`의 메소드는 모두 `synchronized`로 되어 있다.

### [실습] Vector 사용

```java
import java.util.*;
public class VectorTest {
    public static void main(String[] args) {
        Vector<String> v = new Vector<String>();
        v.add("aaa"); v.addElement("bbb"); v.addElement("ccc");
        system.out.println(v.capacity());     // ⚠ System 의 오타 → 컴파일 오류
        // 데이터 반복 처리 - 첫번째 방법
        System.out.println("데이터 반복 처리 - 첫번째 방법");
        for (int i = 0; i < v.size(); i++) {
            System.out.println("Index: " + i + " - Item: " + v.get(i));
        }
        …
        System.out.println("데이터 반복 처리 - 세번째 방법");
        for (Iterator<String> it = v.iterator(); it.hasNext();) {
            System.out.println("데이터 : " + it.next());
        }
    }
}
```

→ [`code/VectorTest.java`](code/VectorTest.java) (`…` 부분의 두 번째 방법을 채우고, 용량이 10 → 20으로 늘어나는 것도 확인)

- `capacity()`는 요소 개수가 아니라 **내부 배열의 크기**이다. 요소가 3개여도 용량은 10이다. 11번째 요소를 넣으면 20이 된다.
- `addElement()`, `removeAllElements()`는 Vector에만 있는 옛날 메소드로, 각각 `add()`, `clear()`와 같다.

> ⚠ **주의:** 슬라이드의 `system.out.println(...)`은 `System`의 오타이다. 자바는 대소문자를 구분하므로 `error: package system does not exist` 컴파일 오류가 난다.

> 💡 **참고:** 요즘은 여러 쓰레드에서 쓸 때도 Vector 대신 `Collections.synchronizedList(new ArrayList<>())`나 `java.util.concurrent` 패키지의 컬렉션을 주로 쓴다. 한 쓰레드에서 쓰는 보통의 프로그램에서는 ArrayList를 쓴다.

---

## 5. Stack

지네릭 클래스로 직접 구현하여 사용해도 되지만(12-1 지네릭 스택), `java.util` 패키지 안에 `Stack` 클래스가 지네릭 형태로 정의되어 있다.

- `Stack` 클래스는 **`Vector` 클래스를 상속**받는 형태로 구현되어 있다.
- 인수 없는 생성자(무인 생성자)만 제공한다.

| 메소드 | 기능 |
|---|---|
| `boolean empty()` | 스택이 비어 있는지를 검사한다. |
| `E peek()` | 최상위 요소를 반환한다. 단, **제거하지는 않는다.** |
| `E pop()` | 최상위 요소를 반환하면서 그를 스택에서 **제거**한다. |
| `E push(E element)` | 주어진 요소를 스택에 추가하고 그 요소를 반환한다. |
| `int search(Object element)` | 주어진 요소를 스택에서 찾는다. 있을 경우 최상위 요소로부터의 offset 값(**1부터**)이 반환되며, 없을 경우는 −1을 반환한다. |

![스택(LIFO)과 큐(FIFO)](images/stack-vs-queue.svg)

### [실습] Stack 예

```java
import java.util.*;
public class StackTest {
    public static void main(String[] args) {
        Stack st = new Stack();
        st.push("사랑");
        String e = (String) st.peek();
        if (st.empty())
            System.out.println(e + "가 peek된 후 스택이 비었습니다.");
        e = (String) st.pop();
        if (st.empty())
            System.out.println(e + "가 pop된 후 스택이 비었습니다.");
        st.push("온유");
        st.push("충성");
        System.out.println(st.search("충성"));
        System.out.println(st.search("온유"));
    }
}
```

```
사랑가 pop된 후 스택이 비었습니다.
1
2
```

→ [`code/StackTest.java`](code/StackTest.java)

- `peek()` 뒤에는 "사랑"이 그대로 남아 있으므로 첫 번째 `if`는 거짓이다. `pop()` 뒤에야 스택이 비어 두 번째 메시지가 출력된다. ★ peek(보기만)와 pop(꺼내서 제거)의 차이를 묻는 문제로 자주 나온다.
- "온유", "충성" 순서로 push하면 꼭대기는 "충성"이다. `search()`는 꼭대기를 1로 세므로 "충성"은 1, "온유"는 2이다. 인덱스(0부터)와 다르다.
- 강의 코드는 `Stack st = new Stack();`처럼 **raw 타입**이라 꺼낼 때 `(String)` 형변환이 필요하고 unchecked 경고가 난다. `Stack<String> st = new Stack<String>();`으로 쓰면 형변환이 필요 없다(예제 코드).

> 💡 **참고: Stack 대신 Deque** — `Stack`은 `Vector`를 상속해서 `get(i)`, `add(i, x)`처럼 스택에 어울리지 않는 메소드까지 쓸 수 있다. 자바 문서는 스택이 필요하면 `Deque<String> stack = new ArrayDeque<>();`(또는 12-4의 LinkedList)를 쓰라고 권장한다. 메소드 이름(`push`, `pop`, `peek`)은 같다.

---

## 더 알아보기: List 구현 클래스의 선택

| 구분 | `ArrayList` | `LinkedList` | `Vector` |
|---|---|---|---|
| 내부 구조 | 배열 | 노드를 잇는 연결 리스트 | 배열 |
| `get(i)` | **빠르다** O(1) | 느리다 O(n) | 빠르다 |
| 맨 앞 · 중간에 추가 · 삭제 | 느리다 (원소 이동) | 위치를 알면 빠르다 | 느리다 |
| 맨 끝에 추가 | 빠르다 | 빠르다 | 빠르다 |
| 동기화 (여러 스레드) | ✗ | ✗ | ✅ (그만큼 느림) |
| 용량 증가 | 50% | (필요 없음) | 100% |

### 헷갈리는 메소드 쌍

| 메소드 | 뜻 |
|---|---|
| `add(e)` / `add(i, e)` | 맨 끝에 추가 / i번에 끼워 넣기 (뒤는 밀림) |
| `set(i, e)` | i번을 바꾸기 (크기 그대로, 이전 값을 돌려줌) |
| `remove(int i)` / `remove(Object o)` | **i번 위치** 삭제 / **값** o를 찾아 처음 것 하나 삭제 |
| `indexOf(o)` / `lastIndexOf(o)` | 처음 / 마지막 위치, 없으면 -1 |
| `size()` | 원소 개수 (배열은 `length`, 문자열은 `length()`) |

- `List<Integer>`에서 `list.remove(3)`은 **3번 위치**를 지운다. 값 3을 지우려면 `list.remove(Integer.valueOf(3))`
- `subList(a, b)`는 복사본이 아니라 원본의 **일부를 보여 주는 창**이다. 창을 바꾸면 원본도 바뀐다.
- `List.of(…)`로 만든 리스트는 **변경할 수 없다**. `add`하면 `UnsupportedOperationException`. 바꾸려면 `new ArrayList<>(List.of(…))`로 복사한다.

### Collections 유틸리티

| 메소드 | 하는 일 |
|---|---|
| `Collections.sort(list)` | 오름차순 정렬 (`Comparable`) |
| `Collections.reverse(list)`, `shuffle(list)` | 뒤집기, 섞기 |
| `Collections.max(list)`, `min(list)` | 최댓값, 최솟값 |
| `Collections.frequency(list, o)` | o의 개수 |

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
ArrayList<Integer> list = new ArrayList<>(List.of(10, 20, 30, 40));
list.remove(1);
list.remove(Integer.valueOf(40));
list.add(0, 5);
System.out.println(list + " " + list.indexOf(30) + " " + list.contains(20));
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `[5, 10, 30] 2 false`

| 문장 | 의미 | 리스트 상태 |
|---|---|---|
| 생성 | | `[10, 20, 30, 40]` |
| `remove(1)` | `int` 인자 → **1번 위치**(20) 삭제 | `[10, 30, 40]` |
| `remove(Integer.valueOf(40))` | 객체 인자 → **값 40** 삭제 | `[10, 30]` |
| `add(0, 5)` | 0번 위치에 끼워 넣기 (뒤는 밀림) | `[5, 10, 30]` |

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
Stack<Integer> st = new Stack<>();
st.push(1); st.push(2); st.push(3);
System.out.println(st.pop() + " " + st.peek() + " " + st + " " + st.search(1));
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `3 2 [1, 2] 2`

| 단계 | 실행 | 스택 (오른쪽이 맨 위) | 반환값 |
|:-:|---|---|---|
| 1 | `push(1)`, `push(2)`, `push(3)` | `[1, 2, 3]` | |
| 2 | `pop()` — 맨 위를 **꺼내고 삭제** | `[1, 2]` | `3` |
| 3 | `peek()` — 맨 위를 **보기만** | `[1, 2]` | `2` |
| 4 | `search(1)` — 맨 위(2)가 1번, 그 아래(1)가 2번 | `[1, 2]` | `2` |

</details>

**03.** `ArrayList`와 `Vector`의 차이를 쓰시오.

<details><summary>풀이</summary>

`Vector`는 메소드가 동기화되어 여러 스레드에서 안전하지만 느리고, 용량이 부족하면 100% 늘린다. `ArrayList`는 동기화하지 않아 빠르고 50%씩 늘린다.

</details>

**04.** `list.set(1, 99)`와 `list.add(1, 99)`의 차이를 쓰시오.

<details><summary>풀이</summary>

`set`은 1번 위치의 값을 99로 **바꾸고**(크기 그대로), `add`는 1번 위치에 99를 **끼워 넣고** 뒤의 원소를 한 칸씩 민다(크기 1 증가).

</details>

**05.** 다음 코드의 실행 결과를 쓰시오.

```java
List<Integer> al = new ArrayList<>(List.of(5, 3, 8, 3));
al.add(1, 9);
al.set(0, 0);
al.remove(Integer.valueOf(3));
System.out.println(al + " " + al.size() + " " + al.indexOf(8) + " " + al.lastIndexOf(3));
Collections.sort(al);
System.out.println(al + " " + Collections.max(al) + " " + al.contains(9));
```

<details><summary>풀이</summary>

```text
[0, 9, 8, 3] 4 2 3
[0, 3, 8, 9] 9 true
```

`[5, 3, 8, 3]` → `add(1, 9)` `[5, 9, 3, 8, 3]` → `set(0, 0)` `[0, 9, 3, 8, 3]` → 처음 나오는 3 삭제

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
List<Integer> sub = new ArrayList<>(List.of(1, 2, 3, 4, 5));
List<Integer> view = sub.subList(1, 3);
view.set(0, 20);
System.out.println(sub + " " + view);
```

<details><summary>풀이</summary>

`[1, 20, 3, 4, 5] [20, 3]` — `subList`는 원본의 창이라 창을 바꾸면 원본도 바뀐다.

</details>

**07.** `List<Integer> fixed = List.of(1, 2); fixed.add(3);`의 결과를 쓰고, 원소를 추가할 수 있게 고치시오.

<details><summary>풀이</summary>

`UnsupportedOperationException`이 난다(`List.of`는 변경할 수 없는 리스트). `List<Integer> list = new ArrayList<>(List.of(1, 2));`로 복사해서 쓴다.

</details>

**08.** 10만 개의 원소에서 `get(i)`로 무작위 위치를 자주 읽어야 할 때와, 맨 앞에 원소를 자주 끼워 넣어야 할 때 각각 어떤 List가 알맞은지 쓰시오.

<details><summary>풀이</summary>

무작위 읽기는 `ArrayList`(배열이라 `get(i)`가 바로 된다), 맨 앞 삽입은 `LinkedList`(노드 연결만 바꾸면 된다).

</details>

**09.** `ArrayList<String> names`에서 `"kim"`이 몇 번 나오는지 세는 방법 두 가지를 쓰시오.

<details><summary>풀이</summary>

```java
int c1 = Collections.frequency(names, "kim");

int c2 = 0;
for (String s : names) if (s.equals("kim")) c2++;
```

</details>

**10.** 다음 코드의 실행 결과를 쓰시오.

```java
List<Integer> l = new ArrayList<>(List.of(1, 2, 3, 4));
l.remove(1);
l.remove(Integer.valueOf(1));
l.add(0, 9);
System.out.println(l);
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `[9, 3, 4]`

| 문장 | 의미 | 상태 |
|---|---|---|
| 생성 | | `[1, 2, 3, 4]` |
| `remove(1)` | `int` → **1번 위치**(값 2) 삭제 | `[1, 3, 4]` |
| `remove(Integer.valueOf(1))` | 객체 → **값 1** 삭제 | `[3, 4]` |
| `add(0, 9)` | 0번 위치에 끼워 넣기 | `[9, 3, 4]` |

</details>

---

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12-2. 지네릭과 컬렉션 2: 컬렉션 · Iterator · Set 인터페이스와 관련 클래스](12-2-collections-iterator-set.md) · 다음: [12-4. 지네릭과 컬렉션 4: Queue 관련 클래스 (PriorityQueue · LinkedList) ▶](12-4-queue-priorityqueue-linkedlist.md)
