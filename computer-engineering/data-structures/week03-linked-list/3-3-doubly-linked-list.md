# 3-3. 이중 연결 리스트와 이중 원형 연결 리스트

[🏠 3주차 학습 가이드](README.md) · [3-1](3-1-singly-linked-list.md) · [3-2](3-2-circular-linked-list.md) · **[📖 3-3](3-3-doubly-linked-list.md)** · [📮 과제 2](../assignments/hw2-list/README.md)

[◀ 3-2. 원형 연결 리스트](3-2-circular-linked-list.md) · 다음: [4주차: 스택 ▶](../week04-1-stack/README.md)

---

## 1. 이중 연결 리스트(Doubly Linked List, DLL)의 구조

- **등장 배경**: 단순 연결 리스트와 단방향 원형 리스트는 앞 노드를 볼 수 없어 ① 삭제할 때 반드시 `prevNode`를 별도로 찾아야 했고, ② 역방향(내림차순) 탐색이 불가능했으며, ③ 맨 뒤 노드 삭제가 $O(N)$이었다.
- **해결책**: 각 노드가 다음 노드를 가리키는 `next` 외에 **이전 노드를 가리키는 `prev` 레퍼런스**를 하나 더 갖도록 확장한 구조가 **이중 연결 리스트(Doubly Linked List)**이다.

![이중 연결 리스트와 센티넬(Header / Trailer) 구조](images/dll-structure-sentinel.svg)

### 장단점 비교

| 구분 | 내용 |
|---|---|
| ✅ **장점 1 (스스로 삭제)** | 삭제 대상 노드 `p`의 주소만 알면 `p.getPrev()`와 `p.getNext()`로 양옆 노드에 즉시 접근해 **$O(1)$ 스스로 삭제** 가능 |
| ✅ **장점 2 (양방향 탐색)** | `header`에서 정순 탐색뿐 아니라 `trailer`에서 `prev`를 따라 **역순 탐색** 가능 |
| ✅ **장점 3 (양 끝 $O(1)$)** | 맨 앞·맨 뒤의 삽입과 삭제가 **모두 $O(1)$** (단방향의 Tail 삭제 $O(N)$ 한계 극복) |
| ⚠ **단점 (비용과 복잡도)** | 노드마다 `prev` 레퍼런스 메모리 추가(4~8B). 삽입 시 4개, 삭제 시 2개 링크를 갱신해야 하므로 **하나라도 빠뜨리면 앞·뒤 링크가 어긋나는 치명적 버그** 발생 |

---

## 2. 센티넬(더미) 노드 구조: `header`와 `trailer`

실전 구현([DoublyLinkedList.java](DoublyLinkedList.java))에서는 양 끝 경계 조건(`head == null`, 첫/마지막 노드 특수 분기)을 완전히 제거하기 위해 데이터가 없는 가짜 노드 두 개 — **`header`(맨 앞 더미)**와 **`trailer`(맨 뒤 더미)** — 를 세워둔다.

- **초기 빈 리스트 상태 (`size == 0`)**:
  ```java
  header = new Node<>(null, null, null);      // header.prev = null
  trailer = new Node<>(null, header, null);   // trailer.prev = header, trailer.next = null
  header.setNext(trailer);                    // header.next = trailer
  ```
- **효과**: 리스트가 비어 있어도 모든 삽입 위치에 항상 앞 노드(`predecessor`)와 뒤 노드(`successor`)가 존재하고, 모든 삭제 대상 노드 양옆에도 항상 유효한 노드가 존재한다.
- **양 끝 조회 ($O(1)$)**:
  - `first()`: `isEmpty() ? null : header.getNext().getElement()`
  - `last()`: `isEmpty() ? null : trailer.getPrev().getElement()`

---

## 3. ★ 삽입(`addBetween`)과 삭제(`remove`) 메커니즘

![이중 연결 리스트의 삽입(addBetween 4링크)과 삭제(remove 2링크)](images/dll-insert-remove.svg)

### ① 노드 삽입: `addBetween(E e, Node<E> predecessor, Node<E> successor)`

두 노드 `p`(`predecessor`)와 `s`(`successor`) 사이에 새 노드 `q`(`newest`)를 삽입할 때는 총 **4개의 링크**를 수정한다.

1. `q.prev = p;` *(새 노드의 앞 연결)*
2. `q.next = s;` *(새 노드의 뒤 연결)*
3. `p.next = q;` *(앞 노드의 뒤 연결 교체)*
4. `s.prev = q;` *(뒷 노드의 앞 연결 교체)*

> ⚠ **주의 — 링크 1개라도 누락하면?**  
> 예컨대 `s.prev = q;`를 깜빡하면 정방향(`next`)으로 갈 때는 `B → X → C`로 정상 출력되지만, 역방향(`prev`)으로 돌아올 때는 `C → B`로 `X`를 건너뛰는 심각한 구조 파괴가 발생한다. 또한 단순 연결 리스트와 마찬가지로 **새 노드의 두 링크(`q.prev`, `q.next`)를 먼저 세팅**한 뒤 기존 노드의 링크를 수정하는 것이 안전하다.

```java
// private 헬퍼 메소드: 새 노드 생성 시 prev, next를 생성자에서 먼저 연결
private void addBetween(E e, Node<E> predecessor, Node<E> successor) {
    Node<E> newest = new Node<>(e, predecessor, successor); // ① q.prev = p, ② q.next = s
    predecessor.setNext(newest);                            // ③ p.next = q
    successor.setPrev(newest);                              // ④ s.prev = q
    size++;
}

// public 메소드는 addBetween()을 재사용해 1줄로 깔끔하게 구현!
public void addFirst(E e) { addBetween(e, header, header.getNext()); }
public void addLast(E e)  { addBetween(e, trailer.getPrev(), trailer); }
```

> 💡 **설계 개선 제안 (교안 슬라이드 42)**: `successor`는 항상 `predecessor.getNext()`이므로, 두 노드를 모두 받는 `addBetween(e, pred, succ)` 대신 **앞 노드 하나만 인자로 받는 `addNext(E e, Node<E> predecessor)`**로 설계하면 호출자가 서로 인접하지 않은 두 노드를 잘못 넘기는 실수를 원천 차단할 수 있다.

### ② 노드 삭제: `remove(Node<E> node)`

삭제 대상 `node`가 자신의 앞(`predecessor`)과 뒤(`successor`)를 직접 꺼내 서로 이어주면 된다(총 **2개 링크** 갱신).

```java
private E remove(Node<E> node) {
    Node<E> predecessor = node.getPrev();
    Node<E> successor = node.getNext();
    predecessor.setNext(successor);   // ① 앞 노드 → 뒷 노드
    successor.setPrev(predecessor);   // ② 뒷 노드 → 앞 노드
    // (권장) node.setPrev(null); node.setNext(null); // GC 고립 처리
    size--;
    return node.getElement();
}

// public 메소드는 remove()를 재사용!
public E removeFirst() { return isEmpty() ? null : remove(header.getNext()); }
public E removeLast()  { return isEmpty() ? null : remove(trailer.getPrev()); }
```

---

## 4. ★ 이중 원형 연결 리스트 (Circular Doubly Linked List)

이중 연결 리스트의 양쪽 더미 노드(`header`와 `trailer`)를 원형으로 묶어 **단 하나의 더미 헤드 노드(`dummy`)로 통합**한 완성형 구조이다. *(과제 2-3의 구현 대상!)*

![이중 원형 연결 리스트 — 더미 헤드 1개 통합 구조](images/cdll-dummy-structure.svg)

### ① 왜 더미 노드 1개로 충분한가?

- **`dummy.getNext()`**: 리스트의 **첫 번째 실제 데이터 노드**를 가리킨다(오름차순 정방향 순회의 시작점).
- **`dummy.getPrev()`**: 리스트의 **마지막 실제 데이터 노드**를 가리킨다(내림차순 역방향 순회의 시작점).
- 마지막 노드의 `next`가 다시 `dummy`를 가리키고, 첫 번째 노드의 `prev`도 `dummy`를 가리켜 양방향 원형 고리가 완성된다.

### ② 초기 빈 상태 (Empty List)

```java
dummy = new Node<>(null, null, null);
dummy.setNext(dummy);
dummy.setPrev(dummy);
```

- 데이터가 하나도 없을 때 `dummy.next`와 `dummy.prev`가 모두 **자기 자신(`dummy`)**을 가리킨다.
- 이 불변식(Invariant) 덕분에 빈 리스트에 첫 노드를 삽입할 때도 별도의 `if (isEmpty())` 분기 없이 일반 삽입 로직(`addBetween(e, pred, succ)`)이 그대로 작동한다.

### ③ 순회 패턴 3가지 (과제 2-3 핵심)

| 순회 방식 | 시작 노드 | 이동 방향 | 종료 조건 | 주의점 |
|---|---|---|---|---|
| **오름차순 전체 출력** | `dummy.getNext()` | `curr = curr.getNext()` | `curr != dummy` | `dummy` 만나면 종료 |
| **내림차순 전체 출력** | `dummy.getPrev()` | `curr = curr.getPrev()` | `curr != dummy` | `prev` 링크만 따라가면 $O(N)$ |
| **특정 회원부터 전체 순환 출력** | `startNode = findKeyNode(key)` | `curr = curr.getNext()` | `curr != startNode` | ★ 순회 중 **`if (curr != dummy)`** 검사로 더미 노드는 출력에서 건너뛰어야 한다! |

---

## 5. ★ 4종 선형 리스트 최종 성능 비교와 시험 OX 함정

### 최악의 경우 수행 시간 요약 (교안 슬라이드 47)

| 자료구조 | $i$번째 요소 접근 | 값 탐색 | 삽입 *(위치 앎)* | 삭제 *(위치 앎)* | 비고 |
|---|:-:|:-:|:-:|:-:|---|
| **1차원 배열** | **$O(1)$** | $O(N)$ *(정렬 시 $O(\log N)$)* | $O(N)$ | $O(N)$ | 임의 접근 압승, 시프팅 오버헤드 |
| **단순 연결 리스트** | $O(N)$ | $O(N)$ | **$O(1)$** | **$O(1)$** | 이전 노드(`prevNode`) 레퍼런스 필요 |
| **원형 연결 리스트** | $O(N)$ | $O(N)$ | **$O(1)$** | **$O(1)$** | `last`로 양 끝 접근, 단 Tail 삭제 $O(N)$ |
| **이중 (원형) 연결 리스트** | $O(N)$ | $O(N)$ | **$O(1)$** | **$O(1)$** | 노드 스스로 삭제 가능, 양 끝 삽입·삭제 모두 $O(1)$ |

### ★ 시험 단골 OX · 주관식 함정 3가지 (수업 녹음 강조)

1. **"1차원 배열에서 원하는 값을 탐색하는 시간 복잡도는 $O(\log N)$이다." → (O / X)?**
   - ❌ 단순 O 또는 X만 쓰면 감점! **"정렬되어 있으면 이진 탐색으로 $O(\log N)$이지만, 정렬되어 있지 않으면 순차 탐색으로 $O(N)$이다"**라고 조건을 명시해야 만점이다.
2. **"오름차순으로 정렬된 이중 연결 리스트에서 원하는 값을 $O(\log N)$에 찾을 수 있다." → (O / X)?**
   - ❌ **명백한 X!** 단순·원형·이중 연결 리스트 모두 정렬 여부와 무관하게 중간 노드로 $O(1)$ 점프할 수 없으므로 **이진 탐색이 불가능($O(N)$)**하다.
3. **1차원 배열 삽입의 평균 시간 복잡도 유도**:
   - $N$개 원소가 있을 때 $0, 1, \dots, N$번 위치에 들어갈 확률이 균등($\frac{1}{N+1}$)하다면, 평균 이동 횟수는 $\frac{1}{N+1}(0 + 1 + 2 + \dots + N) = \frac{N}{2}$이므로 평균 시간 복잡도 역시 **$O(N)$**이다.

---

## 6. 💡 심화 참고 (시험 범위 외): Positional List · Iterator · Java Collections

교안 후반부(슬라이드 48~59)는 실무 자바 컬렉션과 연결되는 고급 추상화 개념을 소개한다. *(수업에서 시험 범위 제외로 안내된 보충 내용이다.)*

### ① Positional List ADT

- 대기열이나 문서 편집기 커서처럼 앞사람이 빠지거나 새치기를 하면 **"내가 몇 번째(인덱스)인가"**가 계속 변하는 문제에서는 인덱스 기반 배열보다 **위치(Position) 토큰**을 추상화하는 편이 자연스럽다.
- 내부적으로 이중 연결 리스트(`LinkedPositionalList`)로 구현하되, 외부 사용자에게는 `Node`를 직접 노출하지 않고 `Position<E>` 인터페이스(`getElement()`만 제공)로 감싸 센티넬 노출과 링크 훼손을 차단한다.

### ② 반복자 (`java.util.Iterator<E>`)

- 자료구조 내부 표현(배열인지 연결 리스트인지)을 몰라도 원소를 하나씩 순회할 수 있게 추상화한 디자인 패턴이다(`Scanner`도 `Iterator<String>`을 구현).
- 핵심 메소드: `hasNext()`, `next()`, `remove()`(가장 최근 `next()`가 반환한 원소를 안전하게 제거; `next()` 미호출 또는 중복 `remove()` 시 `IllegalStateException`).
- `Iterable<E>` 인터페이스의 `iterator()`를 구현하면 자바의 향상된 `for-each` 문(`for (E x : collection)`)을 그대로 사용할 수 있다.

### ③ Java Collections Framework 리스트 요약

| 클래스 | 구현 인터페이스 | 내부 저장 구조 | 특징 |
|---|---|---|---|
| `java.util.ArrayList` | `List` | 동적 배열 | `get(i)` $O(1)$, `add(0, e)` $O(N)$ |
| `java.util.LinkedList` | `List`, `Queue`, `Deque` | 이중 연결 리스트 | `addFirst`/`addLast`/`removeFirst`/`removeLast` $O(1)$, `get(i)`는 양 끝 중 가까운 쪽에서 탐색 $O(\min(i, n-i))$ |
| `java.util.ArrayDeque` | `Queue`, `Deque` | 원형 배열 | 스택·큐 대용으로 빠름 |

- `ListIterator<E>`: `Iterator`를 양방향으로 확장(`hasPrevious()`, `previous()`, `add(e)`, `set(e)`).
- 변환 유틸리티: `list.toArray(A)` (리스트 → 배열), `Arrays.asList(arr)` (배열 → 리스트 뷰; `Collections.shuffle(listArr)` 호출 시 원본 배열도 함께 섞이는 부작용 주의!).

---

## 핵심 요약

- **이중 연결 리스트**는 `prev`와 `next` 두 링크를 유지해 **양방향 탐색**과 **노드 스스로 $O(1)$ 삭제**를 가능하게 한다.
- 양쪽 센티넬(`header`, `trailer`)을 두면 `addFirst`/`addLast`는 `addBetween()`으로, `removeFirst`/`removeLast`는 `remove()`로 깔끔하게 통합된다.
- **이중 원형 연결 리스트**는 더미 헤드 **1개**만으로 `dummy.next`(첫 노드)와 `dummy.prev`(마지막 노드)를 모두 관리하며, 빈 상태는 `dummy.next == dummy && dummy.prev == dummy`이다.
- 연결 리스트 계열은 어떠한 변형(단순 · 원형 · 이중 · 이중 원형)이라도 **임의 접근과 이진 탐색이 불가능($O(N)$)**하다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 이중 연결 리스트에서 <code>predecessor</code>와 <code>successor</code> 사이에 새 노드 <code>newest</code>를 삽입할 때 갱신해야 하는 레퍼런스는 총 몇 개이며, 그 4가지를 순서대로 쓰시오.</summary>

- **정답**: 총 **4개**
  1. `newest.setPrev(predecessor);`
  2. `newest.setNext(successor);`
  3. `predecessor.setNext(newest);`
  4. `successor.setPrev(newest);`
- **해설**: 새 노드의 `prev`와 `next`를 먼저 설정한 뒤 기존 양옆 노드의 `next`와 `prev`를 새 노드로 변경해야 연결 유실 없이 안전하게 삽입된다.

</details>

<details>
<summary><strong>Q2.</strong> 더미 헤드 1개를 사용하는 이중 원형 연결 리스트에서, 리스트가 비어 있는지 확인하는 조건과 마지막 원소를 $O(1)$에 삭제하는 코드를 작성하시오.</summary>

- **빈 리스트 조건**: `dummy.getNext() == dummy` *(또는 `dummy.getPrev() == dummy`, 또는 `size == 0`)*
- **마지막 원소 삭제 ($O(1)$)**:
  ```java
  if (dummy.getPrev() == dummy) return null; // 빈 리스트
  Node<E> lastNode = dummy.getPrev();
  lastNode.getPrev().setNext(dummy);
  dummy.setPrev(lastNode.getPrev());
  lastNode.setPrev(null);
  lastNode.setNext(null);
  size--;
  return lastNode.getElement();
  ```

</details>

<details>
<summary><strong>Q3.</strong> 더미 헤드 1개를 사용하는 이중 원형 연결 리스트에서 특정 노드 <code>startNode</code>부터 시작해 모든 실제 데이터를 한 바퀴 출력하려 한다. 다음 코드의 버그는 무엇인가?</summary>

```java
Node<E> curr = startNode;
do {
    System.out.println(curr.getElement());
    curr = curr.getNext();
} while (curr != startNode);
```

- **정답**: 한 바퀴 도는 과정에서 **`dummy` 노드의 `null` 데이터까지 출력**해 버린다!
- **수정**: 출력문 앞에 `if (curr != dummy)` 검사를 추가해야 한다.

</details>

---

[🏠 3주차 학습 가이드](README.md) · [3-1](3-1-singly-linked-list.md) · [3-2](3-2-circular-linked-list.md) · **[📖 3-3](3-3-doubly-linked-list.md)** · [📮 과제 2](../assignments/hw2-list/README.md)

[◀ 3-2. 원형 연결 리스트](3-2-circular-linked-list.md) · 다음: [4주차: 스택 ▶](../week04-1-stack/README.md)
