# 4-6. 데크(Deque)와 스택·큐·데크 총비교

[🏠 4-2주차 학습 가이드](README.md) · [4-5](4-5-queue-and-circular-queue.md) · **[📖 4-6](4-6-deque.md)** · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-5. 큐 · 원형 큐(Circular Queue) · 연결 큐](4-5-queue-and-circular-queue.md) · 다음: [5주차: 트리 ▶](../week05-tree/README.md)

---

## 1. 데크(Deque, Double-Ended Queue)의 개념과 ADT

- **정의**: **양쪽 끝(`front`와 `rear`) 모두에서 삽입과 삭제를 허용**하는 선형 자료구조이다.
  - **스택(LIFO)과 큐(FIFO)의 성질을 모두 합친 혼합(일반화) 구조**이다. 앞쪽만 쓰면 스택, 뒤로 넣고 앞으로 빼면 큐로 동작한다.
- **자바 표준 라이브러리**: Java SE 7부터 `java.util.Deque<E>` 인터페이스를 제공하며, `Queue<E>` 인터페이스를 상속한다. *(⚠ 자료구조 과제에서는 `java.util.ArrayDeque`, `java.util.LinkedList` 사용 시 0점!)*

### Deque ADT (`Deque<E>` 인터페이스 — Goodrich 표준)

```java
public interface Deque<E> {
    int size();              // 원소 개수 반환
    boolean isEmpty();       // 비어 있는지 확인
    E first();               // 맨 앞 원소 조회 (비었으면 null)
    E last();                // 맨 뒤 원소 조회 (비었으면 null)
    void addFirst(E e);      // 맨 앞에 원소 삽입
    void addLast(E e);       // 맨 뒤에 원소 삽입
    E removeFirst();         // 맨 앞 원소 삭제 및 반환 (비었으면 null)
    E removeLast();          // 맨 뒤 원소 삭제 및 반환 (비었으면 null)
}
```

### 데크의 실전 응용

1. **스크롤(Scroll) 버퍼**: 화면을 위아래로 스크롤할 때 양쪽 끝에서 새 항목이 들어오고 반대편 항목이 밀려나는 구조.
2. **웹 브라우저 방문 기록**: 최근 방문 페이지는 `front`에 추가하고, 최대 저장 개수를 초과하면 가장 오래된 기록을 `rear`에서 삭제.
3. **개수 제한이 있는 문서 편집기 Undo**: 최근 작업은 계속 쌓되(스택), 최대 Undo 횟수(예: 100회)를 넘기면 가장 오래된 작업 기록을 반대쪽 끝에서 폐기.
4. **관련 알고리즘 문제**: 백준 10866번(덱 — 과제 3 출제), 백준 28279번(덱 2).

![데크 양방향 입출력과 이중 연결 리스트 구현](images/deque-doubly-linked.svg)

---

## 2. ★ 왜 이중 연결 리스트(Doubly Linked List)로 구현해야 하는가

데크를 연결 리스트로 구현할 때 **단순 연결 리스트(Singly Linked List)를 쓰면 치명적인 성능 함정**에 빠진다.

| 연산 | 단순 연결 리스트 (`front`, `rear`) | 이중 연결 리스트 (`prev`, `next`) | 이유 |
|---|:-:|:-:|---|
| `addFirst(e)` | $O(1)$ | $O(1)$ | `front` 앞 연결 |
| `addLast(e)` | $O(1)$ | $O(1)$ | `rear.next` 연결 |
| `removeFirst()` | $O(1)$ | $O(1)$ | `front = front.next` |
| **`removeLast()`** | **❌ $O(N)$** | **✅ $O(1)$** | `rear` 삭제 후 **직전 노드**로 `rear`를 옮겨야 하는데, 단순 연결 리스트는 `prev`가 없어 `front`부터 끝까지 매번 순회해야 함! |

- 💡 **수업 Q&A**: *"그럼 `rear` 직전 노드를 가리키는 포인터 하나를 더 두면 안 되나요?"* → 한 번 지우고 나면 **그 앞의 앞 노드**는 또 찾을 수 없으므로 근본 해결이 불가능하다! 각 노드가 `prev`와 `next`를 모두 가지는 **이중 연결 리스트**만이 `rear = rear.prev;` 한 줄로 모든 양단 연산을 $O(1)$에 보장한다.
- 💡 **배열 기반 데크는?**: 원형 배열로도 데크를 구현할 수 있지만(Java의 `ArrayDeque`), 양쪽으로 확장·축소하며 모듈러 음수 보정(`(front - 1 + N) % N`)과 Unwrapping 리사이징까지 다뤄야 하므로, **크기 제한이 없고 구현이 직관적인 이중 연결 리스트**가 교육 · 실무 기본 구현으로 가장 편리하다.

### 이중 연결 리스트 데크 핵심 구현 (Dummy Head/Tail 없음 — 과제 3 요구 구조)

Dummy 노드 없이 구현할 때는 **빈 데크에서의 첫 삽입**과 **원소 1개일 때의 삭제** 경계 조건을 정확히 처리해야 한다.

```java
public void addFirst(E item) {
    Node<E> newNode = new Node<>(item, null, front);
    if (isEmpty()) {
        front = rear = newNode;
    } else {
        front.prev = newNode;
        front = newNode;
    }
    size++;
}

public E removeLast() {
    if (isEmpty()) return null;
    E item = rear.item;
    if (front == rear) {       // 원소 1개뿐일 때
        front = rear = null;
    } else {
        rear = rear.prev;      // O(1) 직전 노드 이동!
        rear.next = null;      // 삭제된 노드의 역참조 끊기 (GC)
    }
    size--;
    return item;
}
```

---

## 3. ★ 스택 · 큐 · 데크 총비교 (시험 핵심 정리)

### ① 기능 및 대표 메소드 명칭 비교

| 기능 | 스택 (Stack, LIFO) | 큐 (Queue, FIFO) | 데크 (Deque, 양방향) |
|---|---|---|---|
| **입출력 규칙** | 한쪽 끝(`top`)에서만 삽입 · 삭제 | 뒤(`rear`) 삽입, 앞(`front`) 삭제 | 양쪽 끝(`front`, `rear`) 모두 삽입 · 삭제 |
| **앞쪽 삽입** | — | — | `addFirst()` / `push()` |
| **뒤쪽 삽입** | `push()` *(top)* | `enqueue()` / `add()` / `offer()` | `addLast()` / `offerLast()` |
| **앞쪽 삭제** | — | `dequeue()` / `remove()` / `poll()` | `removeFirst()` / `pop()` |
| **뒤쪽 삭제** | `pop()` *(top)* | — | `removeLast()` / `pollLast()` |
| **조회 (삭제 X)** | `top()` / `peek()` | `front()` / `peek()` | `first()` / `last()` |
| **상태 확인** | `isEmpty()`, `size()` | `isEmpty()`, `size()` | `isEmpty()`, `size()` |

### ② 구현 방식별 연산 수행시간 비교

| 자료구조 | 구현 방식 | 삽입 | 삭제 | 조회 | 탐색(중간) | 비고 |
|---|---|:---:|:---:|:---:|:---:|---|
| **스택 · 큐 · 데크** | **배열 (원형 배열)** | **$O(1)^*$** | **$O(1)^*$** | $O(1)$ | $O(N)$ | $^*$ 리사이징 발생 시 최악 $O(N)$, **상각분석 평균 $O(1)$** |
| **스택 · 큐 · 데크** | **연결 리스트$^\dagger$** | **$O(1)$** | **$O(1)$** | $O(1)$ | $O(N)$ | $^\dagger$ 스택·큐는 단순 연결 리스트, **데크는 반드시 이중 연결 리스트** |

### ③ 언제 무엇을 선택하는가

- **스택**: 괄호 검사, 수식 변환/계산, 함수 호출, Undo, 미로/DFS 백트래킹. 구현이 가장 간단해 배열 스택을 가장 널리 쓴다.
- **큐**: 선착순 대기열, OS CPU 스케줄링, 이벤트 버퍼, 트리 레벨 순회, 그래프 BFS.
- **데크**: 양끝 입출력이 모두 필요하거나, 크기 제한이 있는 히스토리(브라우저 방문 기록, 유한 Undo), 슬라이딩 윈도우 알고리즘.

---

## 핵심 요약

- **데크(Deque)**는 양쪽 끝(`front`, `rear`)에서 모두 삽입 · 삭제가 가능한 스택+큐 혼합 자료구조이다.
- 연결 리스트로 데크를 구현할 때 단순 연결 리스트는 `removeLast()`가 $O(N)$이므로, 반드시 `prev` 링크를 가진 **이중 연결 리스트**로 구현해야 모든 양단 연산이 **$O(1)$**이 된다.
- 스택 · 큐 · 데크 모두 배열 기반은 **상각 $O(1)$**, 적절한 연결 리스트 기반은 **항상 $O(1)$**의 삽입 · 삭제 성능을 보장한다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 데크를 단순 연결 리스트(<code>front</code>, <code>rear</code> 포인터 보유)로 구현했을 때 $O(N)$ 시간이 걸리는 연산은 무엇이며, 그 이유는?</summary>

- **정답**: **`removeLast()`** (뒤쪽 원소 삭제)
- **해설**: 마지막 노드(`rear`)를 제거한 뒤 `rear`를 그 직전 노드로 이동시켜야 하지만, 단순 연결 리스트에는 역방향 링크(`prev`)가 없어 `front`부터 끝까지 매번 $N-1$개의 노드를 순회해야 한다.

</details>

<details>
<summary><strong>Q2.</strong> 개수 제한이 최대 50개인 문서 편집기의 실행 취소(Undo) 기능을 구현하려 한다. 단순 스택 대신 데크가 적합한 이유를 설명하시오.</summary>

- **정답**: 51번째 작업이 추가될 때 가장 오래된 1번째 작업 기록을 **반대쪽 끝(`rear`)에서 $O(1)$에 제거**해야 하기 때문이다.
- **해설**: 스택은 `top` 한쪽만 접근 가능해 바닥에 쌓인 가장 오래된 기록을 제거할 수 없다. 데크는 `front`로 최근 작업을 push/pop(Undo)하고, 용량 초과 시 `rear`에서 `removeLast()`로 가장 오래된 기록을 즉시 폐기할 수 있다.

</details>

---

[🏠 4-2주차 학습 가이드](README.md) · [4-5](4-5-queue-and-circular-queue.md) · **[📖 4-6](4-6-deque.md)** · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-5. 큐 · 원형 큐(Circular Queue) · 연결 큐](4-5-queue-and-circular-queue.md) · 다음: [5주차: 트리 ▶](../week05-tree/README.md)
