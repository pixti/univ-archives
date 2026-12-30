# 3-2. 원형 연결 리스트 (Circular Linked List)

[🏠 3주차 학습 가이드](README.md) · [3-1](3-1-singly-linked-list.md) · **[📖 3-2](3-2-circular-linked-list.md)** · [3-3](3-3-doubly-linked-list.md) · [📮 과제 2](../assignments/hw2-list/README.md)

[◀ 3-1. 단순 연결 리스트와 배열 비교](3-1-singly-linked-list.md) · 다음: [3-3. 이중 연결 리스트와 이중 원형 연결 리스트 ▶](3-3-doubly-linked-list.md)

---

## 1. 원형 연결 리스트의 개념과 핵심 구조

- **등장 아이디어**: 단순 연결 리스트에서는 마지막 노드의 `next` 필드가 늘 `null`로 비어 있다. 이 마지막 노드의 `next`가 `null` 대신 **첫 번째 노드**를 가리키도록 고리(Loop) 형태로 연결한 구조가 **원형(환형) 연결 리스트(Circular Linked List)**이다.
- **핵심 혁신 — `last`(또는 `tail`) 포인터 하나만으로 양 끝 $O(1)$ 접근**:
  - 단방향으로 고리가 이어져 있으므로 **`last.getNext()`가 곧 첫 번째 노드(`head`)**이다.
  - 따라서 별도의 `head` 변수를 따로 관리할 필요 없이 `last` 포인터 하나만으로 **마지막 노드(`last`)**와 **첫 번째 노드(`last.getNext()`)** 모두에 $O(1)$로 접근할 수 있다. *(단, 변수가 1개 줄어 관리 부담이 감소하는 대신 첫 노드 접근 시 역참조가 1번 더 일어나나 상수 시간 $O(1)$이다.)*
- **장점**:
  1. 리스트의 시작(Head)과 끝(Tail)에 모두 $O(1)$ 시간에 접근 · 삽입할 수 있다.
  2. 리스트가 비어 있지 않은 한 어떤 노드도 `null` 레퍼런스를 갖지 않으므로, 연산 중 `node == null` 검사를 줄일 수 있다.
  3. 어느 노드에서 출발하더라도 중단 없이 전체 노드를 한 바퀴 순회할 수 있다.
- **단점과 주의사항**:
  1. ⚠ **무한 루프 위험**: 끝을 알리는 `null`이 없으므로 순회 탈출 조건을 잘못 작성하면 영원히 루프를 돈다.
  2. **단방향의 한계**: 여전히 `next` 방향으로만 이동하므로 역방향 탐색과 마지막 노드 삭제($O(N)$)가 불편하다(이중 원형 연결 리스트에서 완전히 해결).

![원형 연결 리스트: 구조 · 삽입 · 삭제](images/cll-structure-ops.svg)

### 빈 리스트(Empty List) 표현 비교

| 구조 | 빈 리스트 상태 | 판별 조건 |
|---|---|---|
| **더미 헤드 없음** ([CList.java](CList.java)) | `last` 자체가 `null` | `last == null` (또는 `size == 0`) |
| **더미 헤드 있음** | `last`가 더미 노드를 가리키고, **더미의 `next`가 자기 자신**을 가리킴 | `last.getNext() == last` (또는 `size == 0`) |

---

## 2. 실생활 및 시스템 응용

1. **턴제 보드게임의 플레이어 순환**:
   - 플레이어 0 → 1 → 2 → 3 → 4가 차례로 턴을 마친 뒤 다시 0번으로 돌아가야 한다.
   - 💡 **배열에서의 모듈로(`%`) 연산 비교**: 배열로 턴을 구현할 때는 `if (turn == 4) turn = 0;`보다 `turn = (turn + 1) % playerCount;`처럼 나머지(`%`) 연산을 쓰는 것이 개발자 관습상 선호된다. 원형 연결 리스트는 이 순환 개념 자체를 자료구조의 링크로 구현한 것이다.
2. **운영체제(OS)의 CPU 라운드 로빈(Round-Robin) 스케줄링**:
   - 다중 작업 환경에서 하나의 CPU 시간을 타임 슬라이스(Time Slice) 단위로 분할해 여러 프로세스에 공평하게 배정한다. 입출력 대기가 발생하거나 할당 시간이 끝난 작업을 뒤로 넘기고 다음 작업을 실행하며 계속 순환한다. *(추후 원형 큐에서도 같은 원리를 다룬다.)*
3. **고급 우선순위 큐 구현**:
   - 이항 힙(Binomial Heap)이나 피보나치 힙(Fibonacci Heap)의 루트 리스트를 관리하는 데 원형 연결 리스트가 부분적으로 활용된다.

---

## 3. `CList` 삽입 · 삭제 상세 추적 ([CList.java](CList.java))

교안과 실습 코드 [CList.java](CList.java)는 **더미 헤드 없는 구조**에서 `last` 포인터만 유지하며, 맨 앞(`last.getNext()` 자리)에 삽입하고 맨 앞 노드를 삭제하는 구현을 보여준다.

> 💡 **네이밍 팁 (수업 지적)**: 교안에서는 `CList`, `insert()`, `delete()`라는 짧은 이름을 사용했지만, 실무와 과제에서는 **`CircularLinkedList`**, **`insertFirst()`**, **`removeFirst()`**처럼 길더라도 역할이 즉시 드러나는 이름을 쓰는 것이 좋다.

### ① 맨 앞 삽입: `insert(E newItem)`

- **[Case 1] 리스트가 비어 있을 때 (`last == null`)**:
  1. 새 노드 `newNode` 생성.
  2. **자기 참조로 원형 형성**: `newNode.setNext(newNode);`
  3. `last = newNode;`
- **[Case 2] 리스트에 원소가 있을 때 (`last` = 오렌지, 첫 노드 = 체리, 새 노드 = 사과)**:
  1. 새 노드 `newNode`(사과) 생성.
  2. **뒷부분 먼저 연결**: `newNode.setNext(last.getNext());` *(사과 → 체리)*
  3. **앞부분 연결**: `last.setNext(newNode);` *(오렌지 → 사과)*
  - 결과: `last`는 그대로 오렌지를 가리키므로, `last.getNext()`인 사과가 새로운 첫 번째 노드가 된다.
  - 💡 **만약 맨 뒤(Tail)에 삽입하고 싶다면?** 위 Case 2와 로직이 **완전히 동일**하며, 마지막에 **`last = newNode;`** 한 줄만 추가하면 새 노드가 새로운 마지막 노드가 된다($O(1)$).

```java
public void insert(E newItem) {
    Node<E> newNode = new Node<>(newItem, null);
    if (last == null) {               // [Case 1] 빈 리스트
        newNode.setNext(newNode);     // 자기 자신을 가리켜 원형 형성
        last = newNode;
    } else {                          // [Case 2] 원소 존재 (맨 앞에 삽입)
        newNode.setNext(last.getNext()); // ① 기존 첫 노드(체리)와 먼저 연결
        last.setNext(newNode);           // ② last(오렌지)가 새 노드(사과)를 가리킴
    }
    size++;
}
```

### ② 맨 앞 삭제: `delete()`

- **[Case 1] 원소가 1개일 때 (`target == last`)**:
  - `last = null;`로 만들어 리스트를 비운다.
- **[Case 2] 원소가 여러 개일 때 (`last` = 오렌지, `target` = 사과, 다음 = 체리)**:
  1. 삭제 대상 확보: `Node<E> target = last.getNext();`
  2. 건너뛰기 연결: `last.setNext(target.getNext());` *(오렌지 → 체리)*
  3. 삭제 노드 고립: `target.setNext(null);` *(GC 수거 명확화)*

> ⚠ **수업 코드 리팩터링 포인트 — `target.setNext(null)`의 위치!**  
> 교재 원문 [CList.java](CList.java)에서는 `target.setNext(null);`이 `else` 블록 안에만 들어 있어, 원소가 1개일 때(`target == last`) 삭제된 노드가 **여전히 자기 자신을 가리키는 순환 참조**를 남긴 채 반환된다.  
> ✅ `target.setNext(null);`을 **`if-else` 블록 밖으로 빼내 공통 처리**하면 두 경우 모두 깔끔하게 고립되며 코드 일관성과 GC 안전성이 높아진다.

```java
public Node<E> delete() {
    if (isEmpty()) throw new NoSuchElementException("삭제할 원소가 없습니다.");

    Node<E> target = last.getNext();  // ① 삭제 대상(첫 번째 노드) 확보
    if (target == last) {             // [Case 1] 노드가 1개뿐인 경우
        last = null;
    } else {                          // [Case 2] 노드가 2개 이상인 경우
        last.setNext(target.getNext()); // ② 건너뛰기 연결
    }
    target.setNext(null);             // ③ 공통 고립 처리 (else 밖으로 추출!)
    size--;
    return target;
}
```

---

## 4. ⚠ 원형 리스트 순회와 무한 루프 방지

원형 연결 리스트에는 `null`이 없으므로 단순 연결 리스트처럼 `while (curr != null)`을 작성하면 **무한 루프**에 빠진다. 반드시 아래 두 가지 방식 중 하나를 사용한다.

```java
// ✅ 방법 1: size만큼 정확히 반복 (가장 안전하고 직관적)
Node<E> curr = last.getNext();
for (int i = 0; i < size; i++) {
    System.out.print(curr.getItem() + " -> ");
    curr = curr.getNext();
}

// ✅ 방법 2: 출발점으로 돌아올 때까지 do-while 반복 (size가 없을 때도 사용 가능)
if (!isEmpty()) {
    Node<E> start = last.getNext();
    Node<E> curr = start;
    do {
        System.out.print(curr.getItem() + " -> ");
        curr = curr.getNext();
    } while (curr != start);
}
```

- 💡 왜 방법 2에서 `while` 대신 `do-while`을 쓰는가? 처음 진입 시 이미 `curr == start`이므로 일반 `while (curr != start)`를 쓰면 본문이 단 한 번도 실행되지 않고 즉시 종료되기 때문이다.

---

## 5. ★ 시간 복잡도 분석 — 왜 Tail 삭제는 여전히 $O(N)$인가?

| 연산 | 시간 복잡도 | 설명 |
|---|:-:|---|
| **맨 앞(Head) 삽입** | **$O(1)$** | `last.getNext()`를 통해 즉시 삽입 |
| **맨 뒤(Tail) 삽입** | **$O(1)$** | 맨 앞 삽입 후 `last = newNode;` 한 줄 추가 |
| **맨 앞(Head) 삭제** | **$O(1)$** | `last.setNext(target.getNext())`로 즉시 제거 |
| **맨 뒤(Tail) 삭제** | **$O(N)$** | ⚠ 새로운 `last`가 될 **`last`의 바로 앞 노드**를 찾으려면 한 바퀴 순회해야 함 |
| **특정 노드 뒤 삽입/삭제** | **$O(1)$** | 앞 노드(`prevNode`)의 레퍼런스가 주어진 경우 |
| **탐색 (`search`)** | **$O(N)$** | `last.getNext()`부터 순차 탐색 (정렬돼도 이진 탐색 불가) |

- ★ **핵심 이해**: `last` 포인터로 마지막 노드를 바로 가리키고 있더라도, 그 노드를 삭제하면 **그 직전 노드**가 새로운 `last`가 되어야 하고 그 노드의 `next`가 첫 노드를 가리키게 고쳐야 한다. 하지만 단방향 원형 리스트는 앞을 볼 수 없으므로 `last.getNext()`부터 `curr.getNext() == last`가 될 때까지 전체를 훑어야 해 결국 **$O(N)$**이 소요된다. 이 마지막 한계를 해결하는 것이 다음 장의 **이중 (원형) 연결 리스트**이다.

---

## 핵심 요약

- 원형 연결 리스트는 마지막 노드의 `next`를 첫 노드에 연결해 **`last` 포인터 하나만으로 맨 앞(`last.next`)과 맨 뒤(`last`) 모두에 $O(1)$ 접근**한다.
- 빈 리스트 삽입 시 **자기 참조(`newNode.setNext(newNode)`)**로 고리를 형성하고, 삭제 시 `target.setNext(null)`은 `if-else` 밖에서 공통 고립 처리하는 것이 바람직하다.
- `null` 종단자가 없으므로 순회 시 `size` 횟수 제한 또는 `do-while (curr != start)`로 무한 루프를 반드시 방지해야 한다.
- 단방향 특성상 Head 삽입·삭제와 Tail 삽입은 모두 $O(1)$이지만, **Tail 삭제는 앞 노드를 찾아야 하므로 여전히 $O(N)$**이다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>last</code> 포인터만 사용하는 더미 없는 원형 연결 리스트에서, 맨 앞 삽입(<code>insertFirst</code>)과 맨 뒤 삽입(<code>insertLast</code>)의 코드 차이는 무엇인가?</summary>

- **정답**: 리스트가 비어 있지 않을 때 `newNode.setNext(last.getNext()); last.setNext(newNode);`까지는 완전히 동일하며, **맨 뒤 삽입(`insertLast`)은 그 뒤에 `last = newNode;` 한 줄만 추가**하면 된다.
- **해설**: 원형 고리에서 `last`와 `last.next` 사이에 끼워진 새 노드는 `last`를 그대로 두면 새로운 첫 노드(`last.next`)가 되고, `last`를 새 노드로 옮기면 새로운 마지막 노드(`last`)가 된다.

</details>

<details>
<summary><strong>Q2.</strong> 원형 연결 리스트의 모든 노드를 출력하려는데 <code>while (curr != null)</code>을 사용하면 어떤 일이 발생하는가? 올바른 대안 2가지는?</summary>

- **정답**: 비어 있지 않은 원형 연결 리스트에는 `null` 링크가 존재하지 않으므로 **무한 루프**에 빠진다.
- **대안**: ① 원소 개수 `size`를 알고 있다면 `for (int i = 0; i < size; i++)`로 정확히 `size`번만 순회한다. ② 출발 노드 `start = last.getNext()`를 기록한 뒤 `do { ... curr = curr.getNext(); } while (curr != start);`로 한 바퀴 돌고 종료한다.

</details>

<details>
<summary><strong>Q3.</strong> 원형 연결 리스트는 <code>last</code> 포인터로 마지막 노드를 $O(1)$에 알고 있음에도, 마지막 노드를 삭제하는 연산이 $O(N)$인 이유를 설명하라.</summary>

- **정답**: 마지막 노드(`last`)를 삭제한 뒤에는 **`last` 바로 앞에 있던 노드**가 새로운 `last`가 되어야 하고, 그 앞 노드의 `next`를 첫 번째 노드(`last.getNext()`)로 갱신해야 한다. 단방향 링크만 존재하므로 `last`의 이전 노드를 찾으려면 `last.getNext()`부터 리스트 전체를 순차 탐색해야 하므로 $O(N)$이 걸린다.

</details>

---

[🏠 3주차 학습 가이드](README.md) · [3-1](3-1-singly-linked-list.md) · **[📖 3-2](3-2-circular-linked-list.md)** · [3-3](3-3-doubly-linked-list.md) · [📮 과제 2](../assignments/hw2-list/README.md)

[◀ 3-1. 단순 연결 리스트와 배열 비교](3-1-singly-linked-list.md) · 다음: [3-3. 이중 연결 리스트와 이중 원형 연결 리스트 ▶](3-3-doubly-linked-list.md)
