# 3-1. 단순 연결 리스트와 배열 비교

[🏠 3주차 학습 가이드](README.md) · **[📖 3-1](3-1-singly-linked-list.md)** · [3-2](3-2-circular-linked-list.md) · [3-3](3-3-doubly-linked-list.md) · [📮 과제 2](../assignments/hw2-list/README.md)

[◀ 3주차 학습 가이드](README.md) · 다음: [3-2. 원형 연결 리스트 ▶](3-2-circular-linked-list.md)

---

## 1. 리스트(List)와 연결 리스트의 등장 배경

- **리스트(List)**: 일련의 동일한 타입의 항목(item)들이 **순서(order)**를 가지고 나열된 선형 자료구조이다.
  - 실생활 예시: 학생 명단, 시험 성적, 서점 신간 목록, 상점 판매 품목, 실시간 급상승 검색어, 버킷 리스트 등.
- **배열 기반 리스트의 한계**:
  - 1차원 배열은 물리적으로 **연속된 메모리 공간**에 원소를 밀집 배치한다(예: `int` 4바이트 기준 `100 → 104 → 108 → 112`번지).
  - 인덱스만 알면 주소 계산(`base + i × size`)으로 $O(1)$에 즉시 접근할 수 있지만, 중간에 원소를 삽입하거나 삭제할 때 뒤쪽 원소를 모두 밀거나 당기는 **시프팅($O(N)$)**이 불가피하며, 배열이 가득 차면 더 큰 배열을 새로 할당해 전체 복사하는 리사이징 오버헤드가 발생한다.
- **연결 리스트(Linked List)의 핵심 아이디어**:
  - 원소들을 물리적으로 연속된 공간에 두지 않고, 필요할 때마다 **동적 메모리 할당(`new`)**으로 **노드(Node)**를 하나씩 생성해 힙(Heap) 영역 곳곳에 배치한 뒤 **레퍼런스(링크)**로 다음 노드의 주소를 연결한다.
  - 예) `"월"`(100번지) → `"화"`(160번지) → `"수"`(130번지) → `"목"`(200번지). 물리 주소 순서는 뒤죽박죽이어도 링크를 따라가면 논리적 순서가 완벽하게 유지된다.

> 💡 **참고 — 하이퍼링크(Hyperlink) 비유**  
> 위키백과에서 '태종' 문서를 읽을 때 '세종대왕'의 전체 문서가 태종 문서 안에 통째로 복사되어 있지 않다. 단지 세종대왕 문서로 이동하는 **링크**만 들고 있을 뿐이다. 한글 창제자 문서에서도 같은 링크로 세종대왕 문서를 가리킨다. 연결 리스트의 레퍼런스도 데이터를 복사해 품는 것이 아니라 **다른 객체의 메모리 주소**를 가리키는 구조이다.

![리스트의 물리적 구현 비교: 1차원 배열 vs 단순 연결 리스트](images/array-vs-linked-memory.svg)

### 노드(Node): 연결 리스트의 원자(Atom)

- 노드는 실제 데이터를 가리키는 **데이터 필드(`item` / `element`)**와 다음 노드의 주소를 저장하는 **링크 필드(`next`)**로 구성된 사용자 정의 클래스이다.
- **자기 참조(Self-Referential) 구조**: `Node` 클래스 내부에 자신과 같은 타입인 `private Node<E> next;`를 멤버로 갖는다.
  - ⚠ **레퍼런스 주의**: 노드 객체 안에 또 다른 노드 객체가 물리적으로 중첩(내포)되는 것이 아니다. 자바에서 기본 자료형(`int`, `double`, `boolean`, `char` 등)을 제외한 **모든 클래스 인스턴스(`Integer`, `String`, `Node` 등)와 배열 변수는 실제 값이 아니라 힙(Heap)의 객체를 가리키는 주소(레퍼런스)만 저장**한다.

```java
public class Node<E> {
    private E item;          // 실제 저장할 데이터에 대한 레퍼런스
    private Node<E> next;    // 다음 Node 객체의 주소(레퍼런스)

    public Node(E newItem) {
        this.item = newItem;
        this.next = null;
    }

    public Node(E newItem, Node<E> nextNode) {
        this.item = newItem;
        this.next = nextNode;
    }

    public E getItem() { return item; }
    public Node<E> getNext() { return next; }
    public void setItem(E newItem) { this.item = newItem; }
    public void setNext(Node<E> newNext) { this.next = newNext; }
}
```

---

## 2. 단순 연결 리스트의 구조: `head`와 더미 헤드 노드

### ① 기본 구조 (`head`와 `numItems`)

- 꼬리에 꼬리를 무는 단방향 구조이므로, 리스트 관리 클래스(`SinglyLinkedList`)는 모든 노드를 기억할 필요 없이 **첫 번째 노드의 주소(`head`)**만 들고 있으면 전체 목록에 접근할 수 있다.
- 마지막 노드의 `next`에는 더 이상 다음 노드가 없음을 뜻하는 **`null`**을 저장한다.
- **`numItems` (`size`) 관리**:
  - 목록의 크기를 $O(1)$에 반환해야 한다면 `private int numItems;`를 유지한다. 반면 구글 사용자 수처럼 정확한 개수가 불필요한 응용에서는 생략할 수도 있다.
  - ✅ **가독성 좋은 `isEmpty()`**: `if (numItems == 0) return true; else return false;` 대신 `return numItems == 0;` (또는 `numItems`가 없다면 `return head == null;`)처럼 간결하게 작성한다.

```java
public void addFirst(Integer newItem) {
    // 1) new Node(newItem, head): 새 노드의 next가 기존 첫 노드(head)를 가리키게 생성
    // 2) head = ... : 새로 생성된 노드의 주소를 head에 덮어씀
    head = new Node(newItem, head);
    numItems++;
}
```

### ② 일반 헤드 vs 더미 헤드 노드(Dummy Head Node)

![단순 연결 리스트 구조 비교: 일반 헤드 vs 더미 헤드 노드](images/sll-head-and-dummy.svg)

| 구분 | 더미 헤드 없음 (`head == null`이 빈 리스트) | 더미 헤드 있음 (`head.next == null`이 빈 리스트) |
|---|---|---|
| **생성자** | `head = null; numItems = 0;` | `head = new Node<>(null, null); numItems = 0;` |
| **첫 노드 앞(`prevNode`)** | **없음** (`head` 변수 자체를 직접 수정해야 함) | **항상 존재** (더미 노드가 첫 노드의 `prevNode` 역할) |
| **삽입 · 삭제 코드** | 맨 앞(`k == 0`)과 중간·끝(`else`)을 **분기 처리** | 맨 앞 · 중간 · 맨 끝 모두 **단일 코드로 통일** |
| **트레이드오프** | 불필요한 빈 노드 메모리 0, 과제 2-2에서 직접 구현 훈련 | 노드 1개 분량 메모리 추가 대신 **분기 제거 · 유지보수성 극대화** |

> 💡 **수업 강조 — 왜 같은 코드를 복사-붙여넣기(`Ctrl+C/V`)하면 최악인가?**  
> 더미 헤드 없이 맨 앞 삽입 코드와 중간 삽입 코드를 따로 작성하면, 나중에 노드에 필드가 하나 추가되거나 버그가 발생했을 때 **두 군데를 모두 찾아 고쳐야** 한다. 실제 서비스 장애 상황에서 한쪽만 고치고 다른 쪽을 놓치면 장애가 재발한다. 중복 로직은 반드시 **메소드로 추출**하거나 **더미 헤드처럼 구조를 일반화**해 한 곳에서만 관리되도록 설계해야 한다.

---

## 3. ★ 삽입(Insertion) 연산과 링크 연결 순서의 함정

단순 연결 리스트는 뒤만 볼 수 있는 단방향 구조이므로, 어떤 노드를 삽입하려면 반드시 그 바로 앞 노드(**`prevNode`**)의 레퍼런스를 알아야 한다.

![단순 연결 리스트의 원소 삽입과 링크 연결 순서의 중요성](images/sll-insertion-order.svg)

### ① 삽입의 3가지 위치 (더미 헤드 없는 경우 vs 있는 경우)

1. **맨 앞 삽입 (예: `5`를 `10` 앞에 삽입)**:
   - 더미가 없으면 `newNode.next = head;` → `head = newNode;`로 `head`를 갱신한다.
   - 더미가 있으면 `prevNode = head`(더미 노드)이므로 아래 중간 삽입과 완전히 동일한 코드로 동작한다.
2. **중간 삽입 (예: `25`를 `17`과 `35` 사이에 삽입)**:
   - `prevNode`가 `17`을 가리킬 때:
     1. `newNode = new Node<>(25);`
     2. `newNode.next = prevNode.next;` *(뒷부분 `35`를 먼저 안전하게 붙잡는다)*
     3. `prevNode.next = newNode;` *(앞 노드 `17`이 새 노드 `25`를 가리키도록 변경한다)*
3. **맨 뒤 삽입 (예: `60`을 `55` 뒤에 삽입)**:
   - `55`의 `next`가 이미 `null`이므로, `newNode.next = prevNode.next;`를 실행하면 자동으로 `newNode.next = null`이 된다. 즉 **중간 삽입과 맨 뒤 삽입은 코드가 완전히 동일**하다.

### ② ⚠ ★ 두 문장의 순서가 바뀐다면?! (시험 · 디버깅 핵심)

```java
// ❌ 치명적 버그: 순서를 바꾼 경우
prevNode.next = newNode;       // 17.next가 25로 덮어써지면서 35의 주소를 영구 유실!
newNode.next  = prevNode.next; // prevNode.next는 이미 newNode(25)이므로 25.next = 25 (자기 참조 무한 루프!)
```

- `prevNode.next`를 먼저 덮어쓰는 순간, 뒤에 이어져 있던 `35 → 40 → 55`로 갈 수 있는 유일한 경로가 끊어진다(**Lost Reference / 고아 노드**).
- 접근할 방법이 사라진 뒷부분 노드들은 자바 **가비지 컬렉터(GC)**에 의해 메모리에서 영구 소실되며, 새 노드는 자기 자신을 가리켜 순회 시 **무한 루프**에 빠진다.
- **대원칙**: 연결 리스트에서 새 노드를 끼워 넣을 때는 **항상 새 노드의 링크(뒷부분)를 먼저 연결한 뒤, 기존 앞 노드의 링크를 변경**해야 한다.
- 자바에서는 생성자 인자로 전달하면 평가 순서상 `prevNode.getNext()`가 먼저 읽혀 한 줄로 안전하게 작성할 수 있다:
  ```java
  // ✅ 1) prevNode.getNext() 평가 → 2) new Node 생성(뒷부분 연결 완료) → 3) prevNode.setNext()
  prevNode.setNext(new Node<>(x, prevNode.getNext()));
  numItems++;
  ```

---

## 4. 삭제(Deletion) · 순차 탐색 · 효율적인 메소드 설계

![단순 연결 리스트의 원소 삭제와 순차 탐색](images/sll-deletion-and-traverse.svg)

### ① 삭제(Deletion): 스스로 지워질 수 없다

- 단순 연결 리스트에서 노드 `35`는 자기 앞 노드(`17`)가 누구인지 알지 못하므로 **스스로 목록에서 빠져나갈 방법이 없다**. 반드시 앞 노드(`prevNode = 17`)의 `next`를 건너뛰기(Bypass)하도록 수정해야 한다.
- **더미 헤드 없는 경우**: 맨 앞 삭제(`removeFirst`)는 `head = head.next;`, 중간/맨 끝 삭제는 `prevNode.next = prevNode.next.next;`.
- **더미 헤드 있는 경우 (`removeAfter(prevNode)`)**: 맨 앞 삭제도 `removeAfter(head)` 하나로 통일된다.

```java
public E removeAfter(Node<E> prevNode) {
    if (prevNode.getNext() == null)
        return null;                             // 삭제할 다음 노드가 없음
    Node<E> targetNode = prevNode.getNext();     // ① 삭제 대상 확보
    prevNode.setNext(targetNode.getNext());      // ② 건너뛰기 연결 (Bypass)
    targetNode.setNext(null);                    // ③ 삭제 대상 고립 (GC 명확화)
    numItems--;                                  // ④ 원소 개수 감소
    return targetNode.getItem();
}
```

- 💡 **왜 ③ `targetNode.setNext(null)`을 쓰는가?**  
  목록에서는 이미 연결이 끊어졌지만, 삭제된 노드가 리스트 내부 노드의 참조를 계속 쥐고 있으면 가비지 컬렉터(GC)나 디버거 관점에서 불필요한 참조가 남는다. 삭제된 노드의 링크를 `null`로 명시적 초기화해 완전히 **고립(Isolate)**시키는 것이 좋은 습관이다.
- ⚠ **`numItems--` 위치 주의**: 반드시 `if (prevNode.getNext() == null) return null;` 검사 **뒤**에 감소시켜야 한다. 맨 앞에 적으면 빈 리스트에서 삭제를 호출할 때 `numItems`가 음수(`-1`)가 되는 대참사가 발생한다.

### ② 순차 탐색(Traversal)과 $O(N^2)$ 함정

```java
// ✅ 올바른 순차 탐색: O(N) — curr 포인터를 한 칸씩 전진
for (Node<E> curr = head; curr != null; curr = curr.getNext()) {
    System.out.println(curr.getItem());
}

// ❌ 최악의 패턴: O(N²) — 매번 head부터 i번씩 다시 따라감!
for (int i = 0; i < list.size(); i++) {
    System.out.println(list.get(i)); // 1 + 2 + ... + N = N(N+1)/2 = O(N²)
}
```

- ⚠ **문병로 교재의 `getNode(int pos)` 설계 비판 (교안 슬라이드 14, 16)**:
  - 문병로 교재는 배열 리스트와 인터페이스를 맞추기 위해 `add(int pos, E x)`와 `remove(int pos)` 내부에서 매번 `getNode(pos - 1)`($O(N)$)을 호출한다.
  - 연결 리스트에서 인덱스(`pos`) 기준으로 접근하는 것은 구조적 장점을 버리는 비효율적 설계이다(`void add(int pos, E x)`는 Big-O는 같아도 실질적으로 2배 이상 느리거나 반복 사용 시 $O(N^2)$을 유발한다).
  - ✅ **교수님 제안 효율화 인터페이스 (`ListInterface<E>`)**: 인덱스 대신 **이전 노드 레퍼런스** 중심으로 연산을 구성한다 ([SinglyLinkedList2.java](SinglyLinkedList2.java) 참고).
    - `protected Node<E> findPrevNode(E x)` — 항목 `x`의 앞 노드를 한 번의 순회로 탐색
    - `void addAfter(Node<E> prevNode, E x)` — $O(1)$
    - `void addFirst(E x)` — `addAfter(head, x)` 재사용, $O(1)$
    - `E removeAfter(Node<E> prevNode)` — $O(1)$
    - `E removeItem(E x)` — `removeAfter(findPrevNode(x))` 재사용
    - `E removeFirst()` — `removeAfter(head)` 재사용, $O(1)$

> 💡 **시험 대비 — 외우지 말고 그려서 이해하라!**  
> 시험에는 손코딩 문항이 출제된다. `prevNode.next = prevNode.next.next` 같은 코드를 통째로 암기하면 변수 이름이 조금만 달라져도 실수해 0점을 받는다. 상자와 화살표를 직접 그려 *"어느 칸의 주소를 어느 칸에 덮어써야 하는가"*를 이해하면 어떤 변수명이 나와도 틀리지 않는다.

---

## 5. `tail` 포인터 도입과 도전과제 연산

![단순 연결 리스트의 변형(Tail 포인터)과 고급 연산 (결합 · 역순)](images/sll-tail-concat-reverse.svg)

### ① `head` + `tail` 구조 (Goodrich's Code: [SinglyLinkedList.java](SinglyLinkedList.java))

- **도입 목적**: 일반 단순 연결 리스트에서 맨 뒤에 원소를 추가(`addLast`)하려면 `null`을 만날 때까지 $O(N)$ 순회가 필요하다. 마지막 노드를 가리키는 **`tail` 레퍼런스** 하나를 추가하면 `addLast(e)`가 **$O(1)$**로 단축된다.
- **중첩 클래스 설계**: `Node`는 `SinglyLinkedList` 내부에서만 쓰이는 부품이므로 `private static class Node<E>`(Nested Class)로 은닉하면 캡슐화가 깔끔해진다.
- ⚠ **`tail` 사용 시 반드시 감수해야 하는 2가지 부담**:
  1. **경계 조건 관리 부담**: 더미 헤드가 없을 때, 빈 리스트에 첫 원소를 넣으면(`addFirst`/`addLast`) 그 노드가 **머리이자 꼬리**이므로 `head`와 `tail`을 동시에 갱신해야 한다. 반대로 유일한 노드를 `removeFirst()`로 지워 `size == 0`이 되면 **`tail = null`**도 반드시 갱신해야 한다.
  2. **맨 뒤 삭제(`removeLast`)는 여전히 $O(N)$**: `tail` 노드를 지우면 바로 앞 노드가 새 `tail`이 되어야 하는데, 단방향 구조에서는 `tail`의 이전 노드를 알 수 없어 결국 `head`부터 다시 $O(N)$ 순회를 해야 한다.
- ✅ **결론**: 순서가 중요하지 않거나 특수한 요구(큐의 `enqueue` 등)가 없다면, 연결 리스트는 `tail`을 두지 않고 **맨 앞에 삽입(`addFirst`, $O(1)$)**하는 것이 가장 단순하고 버그가 적다. *(과제 2-2의 발제 도서 목록을 맨 앞에 삽입하는 이유!)*

### ② 도전과제 연산 2가지 ([SinglyLinkedList2.java](SinglyLinkedList2.java))

1. **두 리스트 결합 (`concatenate`, $O(1)$)**:
   - `this` 리스트와 `targetList` 모두 `tail`을 유지하고 있다면, `this.tail.setNext(targetList.head)`(더미 헤드 사용 시 `targetList.head.getNext()`)와 `this.tail = targetList.tail`만으로 $O(1)$에 이어 붙이고 `targetList.clear()`로 소유권을 정리한다. (`this`가 빈 리스트일 때 분기 주의!)
2. **리스트 역순 변환 (`reverse`, $O(N)$)**:
   - `prevNode = null`, `currNode = head`, `nextNode = null` **3개의 포인터**를 피보나치 반복문처럼 한 칸씩 전진시키며 링크 방향을 뒤집는다.
   - 반복 본문 4줄: `nextNode = currNode.getNext();` → `currNode.setNext(prevNode);` → `prevNode = currNode;` → `currNode = nextNode;`. 종료 후 `head = prevNode;`로 갱신한다(원래 첫 노드가 새로운 `tail`).

> 💡 **수업 보충 — 연결 리스트 탐색을 빠르게 하는 실전 아이디어**  
> - **스킵 포인터(Skip Pointer / Skip List)**: `next` 외에 여러 칸을 건너뛰는 `jump` 링크를 추가로 두어 정렬된 연결 리스트에서도 빠르게 건너뛰며 탐색하는 기법이다.  
> - **포인터 배열 보조 + 야간 배치 정리**: 노드의 주소를 배열에 따로 모아 임의 접근을 지원하고, 삭제된 칸은 `null` 마킹해 두었다가 새벽 3~4시 점검 시간에 한꺼번에 압축(Cleanup)하는 방식도 쓰인다. (실제 DBMS는 배열·연결 리스트 대신 B-Tree와 해시를 사용한다.)

---

## 6. 자료 복제: 얕은 복사(Shallow Copy) vs 깊은 복사(Deep Copy)

레퍼런스의 동작을 정확히 이해하지 못하면 배열 · 객체 · 연결 리스트 복제에서 원본이 의도치 않게 오염되는 버그를 겪게 된다.

![자료 복제: 얕은 복사(Shallow Copy) vs 깊은 복사(Deep Copy)](images/shallow-vs-deep-copy.svg)

| 복제 대상 | 코드 | 결과 | 비고 |
|---|---|---|---|
| **기본형 1차원 배열** | `backup = data;` | ❌ **참조 복사** (같은 힙 배열 공유) | `backup[0]` 수정 시 `data[0]`도 변경. `data` 변수 자체는 4B(또는 8B) 주소값만 보유 |
| **기본형 1차원 배열** | `backup = data.clone();` | ✅ **깊은 복사** (독립된 배열 생성) | 원소가 기본형(`int`) 값 자체이므로 완전 분리 |
| **객체 1차원 배열** | `guests = contacts;` | ❌ **참조 복사** (기존 `new Person[8]`은 즉시 GC 쓰레기!) | 최악의 낭비 + 공유 버그 |
| **객체 1차원 배열** | `guests = contacts.clone();` | ⚠ **얕은 복사 (Shallow Copy)** | 배열 껍데기만 새로 만들고, 각 칸은 **동일한 `Person` 객체**를 가리킴 |
| **객체 1차원 배열** | 반복문으로 `guests[k] = (Person) contacts[k].clone();` | ✅ **진짜 깊은 복사 (Deep Copy)** | 배열과 각 `Person` 객체까지 모두 개별 복제 |
| **2차원 배열** | `backup = new int[orig.length][];` + 행마다 `backup[k] = orig[k].clone();` | ✅ **2차원 배열 깊은 복사** | 2차원 배열은 "1차원 배열의 참조 배열"이므로 행별 `clone()` 필수 |
| **단순 연결 리스트** | `walk` 포인터로 순회하며 `new Node<>(walk.getElement(), null)` 생성 | ✅ **노드 체인 복제** | `super.clone()`만 쓰면 `head`가 같은 노드를 공유하므로, 새 노드 체인을 직접 연결해야 함 |

---

## 7. ★ 배열 리스트 vs 연결 리스트 심층 비교

![선형 리스트 4종 핵심 연산 시간 복잡도 및 특성 비교](images/list-comparison-overview.svg)

### ① 핵심 작업 시간 비교표

| 작업 | 배열 리스트 (`ArrayList`) | 단순 연결 리스트 (`LinkedList`) | 비고 |
|---|---|---|---|
| `get(i)` | **$\Theta(1)$** | $O(n)$ | 배열의 압승 (주소 계산 임의 접근) |
| `add(i, x)` | 위치 접근 $\Theta(1)$ + **이동 $O(n)$** | **위치 탐색 $O(n)$** + 삽입 $\Theta(1)$ | 둘 다 $O(n)$이지만 병목 원인이 정반대 |
| `remove(i)` | 위치 접근 $\Theta(1)$ + **이동 $O(n)$** | **위치 탐색 $O(n)$** + 삭제 $\Theta(1)$ | 동일 |
| `removeItem(x)` | 원소 찾기 $O(n)$ + 이동 $O(n)$ | 원소 찾기 $O(n)$ + 삭제 $\Theta(1)$ | 둘 다 $O(n)$ |
| `append(x)` | **$\Theta(1)$** *(overflow 아닐 때)* | $\Theta(n)$ *(단, `tail` 있으면 $\Theta(1)$)* | 연결 리스트는 `addFirst`가 $\Theta(1)$ |
| `addAfter(prev, x)` | - | **$\Theta(1)$** | 위치를 알 때 연결 리스트 압승 |
| `removeAfter(prev)` | - | **$\Theta(1)$** | 위치를 알 때 연결 리스트 압승 |
| `find(x)` | $O(n)$ *(★ 정렬 시 이진 탐색 $O(\log n)$)* | $O(n)$ *(★ 정렬돼도 **이진 탐색 불가!**)* | 연결 리스트는 중간 점프 불가 |

### ② 장단점 및 선택 기준

> 💡 **카세트/비디오 테이프 vs MP3/CD 비유**  
> 배열은 MP3에서 `4분 40초` 지점으로 즉시 점프(Random Access)하는 것과 같고, 연결 리스트는 카세트 테이프를 처음부터 끝까지 감아 가며 찾아야 하는 순차 접근(Sequential Access)과 같다. *"배열과 연결 리스트 중 무엇이 더 좋은가?"*라는 질문은 잘못된 질문이며, **응용 도메인의 연산 패턴**에 따라 선택해야 한다.

- **배열 리스트(`ArrayList`)가 적합한 경우**:
  - 데이터 개수가 비교적 고정적이거나 예측 가능할 때.
  - 삽입·삭제보다 인덱스 기반 **조회(`get`)**와 정렬 후 **이진 탐색**이 압도적으로 많을 때.
- **연결 리스트(`LinkedList`)가 적합한 경우**:
  - 데이터 개수가 수시로 크게 변해 최대 크기를 예측하기 어렵고, 오버플로우·리사이징 복사를 피하고 싶을 때.
  - 맨 앞이나 이미 위치를 알고 있는 중간 지점에서의 **삽입·삭제가 매우 빈번**할 때.
  - ⚠ 단, 연결 리스트는 각 노드마다 `next` 링크를 저장할 추가 공간이 필요하고(단, 학생 정보처럼 레코드 자체가 크면 4~8B 링크 비용은 미미함), 링크를 잘못 조작하면 데이터 소실 위험이 있다.

---

## 8. ★ 출석퀴즈 완전 풀이 (3-1강 · 3-2강)

### A. 3-1강 출석퀴즈 (배열 리스트 시간 복잡도 복습)

| 번호 | 문제 | 정답 | 핵심 해설 |
|:-:|---|:-:|---|
| **1** | 배열로 저장된 리스트에서 지정된 위치(`i`)의 원소 값을 얻는 시간 복잡도는? | **$O(1)$** | 연속 메모리에 배치되어 인덱스 주소 계산으로 임의 접근(Random Access)이 가능하다. |
| **2** | 입력된 순서로 저장된(비정렬) 배열 리스트에서 원하는 값을 찾는 시간 복잡도는? | **$O(N)$** | 정렬되어 있지 않으므로 순차 탐색이 필요하다. 평균 $N/2$회, 최악 $N$회 비교하며 Big-O에서 상수 $1/2$는 무시하므로 $O(N)$이다. |
| **3** | 정렬된 배열 리스트에서 지정된 위치의 원소를 삭제하고 리스트를 정리하는 작업의 시간 복잡도는? | **$O(N)$** | 정렬 순서를 유지해야 하므로 삭제된 빈칸 뒤의 원소들을 모두 한 칸씩 앞으로 당겨야(Shift) 한다(최악 맨 앞 삭제 시 $N-1$회 이동). |
| **4** | ★ **원소 순서가 의미 없는** 배열 리스트에서 지정된 위치의 원소를 삭제하고 정리하는 작업을 최대한 효율적으로 구현할 때의 시간 복잡도는? | **$O(1)$** | 순서가 무관하므로 뒤 원소를 전부 당길 필요 없이, **배열의 맨 마지막 원소를 삭제된 빈칸에 덮어쓰고** `numItems--` 하면 단 한 번에 끝난다! |

### B. 3-2강 출석퀴즈 (Quiz 3 — 연결리스트 1-A)

| 번호 | 문제 | 정답 | 핵심 해설 및 교수님 채점 포인트 |
|:-:|---|:-:|---|
| **1** | 단순 연결 리스트의 **제일 앞**에 새로운 원소를 넣는 연산의 시간 복잡도는? | **$O(1)$** | 더미 헤드 유무와 무관하게 반복문 없이 새 노드 생성과 `head` 링크 변경만으로 상수 시간에 끝난다. |
| **2** | 단순 연결 리스트의 **제일 마지막**에 새로운 원소를 넣는 연산의 시간 복잡도는? | **$O(N)$** *(단, `tail` 유지 시 $O(1)$)* | ★ 별도 명시가 없는 표준 단순 연결 리스트는 `tail`이 없으므로 끝까지 순회해야 해 $O(N)$이다. *(교수님 채점 기준: 주관식/OX 시험에서 "`tail`이 없으면 $O(N)$, `tail`을 두면 $O(1)$"처럼 조건을 명확히 서술하면 모두 만점 인정!)* |
| **3** | 단순 연결 리스트에서 $i$번째 원소의 값을 확인하기 위한 `get(i)` 연산의 시간 복잡도는? | **$O(N)$** | 임의 접근이 불가능해 `head`부터 $0 \to 1 \to \dots \to i$까지 순차 이동해야 한다. 최선 $O(1)$, 최악 $O(N)$이므로 $O(N)$이다. *(⚠ $i$번째 위치 조회는 값 탐색이 아니므로 이진 탐색과 무관!)* |
| **4** | ★ **단조증가(오름차순) 순서로 값을 저장한** 단순 연결 리스트에서 원하는 값을 찾는 연산의 시간 복잡도는? | **$O(N)$** | **단골 시험 함정!** 값이 오름차순으로 정렬되어 있더라도 연결 리스트는 중간 노드로 $O(1)$ 점프할 수 없어 **이진 탐색($O(\log N)$)이 원천 불가**하다. 처음부터 따라가야 하므로 $O(N)$이다. |

---

## 핵심 요약

- 단순 연결 리스트는 비연속 힙 메모리에 `Node(item, next)`를 동적 할당해 링크로 잇는 구조이며, **삽입 시 반드시 `newNode.next = prevNode.next`를 먼저 연결**해야 뒷부분 유실(Lost Reference)과 무한 루프를 막을 수 있다.
- **더미 헤드 노드**를 두면 모든 실제 노드에 항상 `prevNode`가 존재하므로 맨 앞·중간·맨 끝의 삽입과 삭제 코드가 하나로 통일된다.
- 삭제 시 `targetNode.setNext(null)`로 고립해 GC를 돕고, `numItems--`는 반드시 유효성 검사 뒤에 수행한다.
- **`tail` 포인터**는 `addLast`를 $O(1)$로 만들지만, 빈 리스트/단일 노드 경계 관리 부담이 생기며 **맨 뒤 삭제는 여전히 $O(N)$**이다.
- 연결 리스트는 정렬되어 있어도 중간 노드 임의 접근이 불가능하므로 **이진 탐색($O(\log N)$)을 쓸 수 없다($O(N)$)**.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 단순 연결 리스트에서 <code>prevNode</code> 뒤에 <code>newNode</code>를 삽입할 때 <code>prevNode.setNext(newNode); newNode.setNext(prevNode.getNext());</code> 순서로 실행하면 어떤 문제가 발생하는가?</summary>

- **정답**: `prevNode` 뒤에 있던 모든 노드들의 참조를 잃어버려(Lost Reference) GC에 의해 영구 소실되며, `newNode.next`가 자기 자신(`newNode`)을 가리키게 되어 순회 시 무한 루프가 발생한다.
- **해설**: 첫 번째 문장에서 `prevNode.next`가 이미 `newNode`로 덮어써졌기 때문에, 두 번째 문장의 `prevNode.getNext()`는 기존 다음 노드가 아니라 `newNode` 자신을 반환한다.

</details>

<details>
<summary><strong>Q2.</strong> <code>Person[] contacts = new Person[8];</code>에 대해 <code>Person[] guests = contacts.clone();</code>을 실행한 뒤 <code>guests[0].setName("Kim");</code>을 호출하면 <code>contacts[0].getName()</code>도 바뀌는가?</summary>

- **정답**: **바뀐다.**
- **해설**: 객체 배열의 `.clone()`은 배열 껍데기만 새로 할당하고 각 칸에 들어있는 `Person` 레퍼런스를 그대로 복사하는 **얕은 복사(Shallow Copy)**이다. 따라서 `guests[0]`과 `contacts[0]`은 동일한 `Person` 객체를 가리킨다. 독립된 복사본이 필요하면 반복문으로 각 원소에 `contacts[k].clone()`을 호출해야 한다.

</details>

<details>
<summary><strong>Q3.</strong> 10만 개의 정수가 오름차순으로 정렬되어 단순 연결 리스트에 저장되어 있다. 특정 값 <code>x</code>를 찾는 최악의 시간 복잡도는 얼마인가?</summary>

- **정답**: **$O(N)$**
- **해설**: 정렬되어 있더라도 연결 리스트는 $N/2$번째 중간 노드로 $O(1)$에 점프할 수 없으므로 이진 탐색을 적용할 수 없다. 처음부터 순차 탐색해야 하므로 최악의 경우 $O(N)$이다. (단, 오름차순이므로 `curr.item > x`가 되는 순간 조기 종료하여 평균 탐색 길이를 줄일 수는 있으나 최악 Big-O는 여전히 $O(N)$이다.)

</details>

---

[🏠 3주차 학습 가이드](README.md) · **[📖 3-1](3-1-singly-linked-list.md)** · [3-2](3-2-circular-linked-list.md) · [3-3](3-3-doubly-linked-list.md) · [📮 과제 2](../assignments/hw2-list/README.md)

[◀ 3주차 학습 가이드](README.md) · 다음: [3-2. 원형 연결 리스트 ▶](3-2-circular-linked-list.md)
