# 4-5. 큐 · 원형 큐(Circular Queue) · 연결 큐

[🏠 4-2주차 학습 가이드](README.md) · **[📖 4-5](4-5-queue-and-circular-queue.md)** · [4-6](4-6-deque.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-2주차 학습 가이드](README.md) · 다음: [4-6. 데크(Deque)와 스택·큐·데크 총비교 ▶](4-6-deque.md)

---

## 1. 큐(Queue)의 정의와 ADT

- **정의**: **삽입(`enqueue`)은 뒤(`rear` / `tail`)에서, 삭제(`dequeue`)는 앞(`front`)에서** 각각 수행되는 선형 자료구조이다.
- **선입 선출 (FIFO, First-In First-Out)**: 은행 · 관공서 · 병원의 번호표 줄서기처럼 가장 먼저 들어온 데이터가 가장 먼저 나간다.
  - 스택은 `push`/`pop`으로 용어가 완전히 고정되어 있지만, 큐는 교재에 따라 `enqueue`/`dequeue`, `add`/`remove`, `offer`/`poll`, 심지어 `push`/`pop`으로도 부른다. 본 강의에서는 **`enqueue` / `dequeue` / `front`**를 표준으로 사용한다.

```java
public interface QueueInterface<E> {
    public void enqueue(E newItem); // 맨 뒤(rear)에 원소 추가
    public E dequeue();             // 맨 앞(front) 원소를 삭제하면서 반환
    public E front();               // 맨 앞(front) 원소를 삭제하지 않고 조회
    public boolean isEmpty();       // 큐가 비어 있는지 확인
    public void dequeueAll();       // 큐를 깨끗이 비움
}
```

> ★ 큐 역시 스택과 마찬가지로 **중간 검색(`search`) 연산을 설계하지 않는다.** 유일하게 접근 가능한 원소는 **가장 먼저 삽입된 `front` 원소**뿐이다.

---

## 2. 선형 배열 큐의 문제점과 원형 큐 (Circular Queue)

### 선형 배열 큐의 한계: 가짜 포화 (False Full / Memory Drift)

단순 배열에서 `enqueue` 시 `rear++`, `dequeue` 시 `front++`만 수행하면 삽입 · 삭제를 반복할수록 유효 원소들이 배열의 오른쪽 끝으로 편중된다.

- 앞쪽 `[0..4]`에 빈 공간이 5칸이나 남아 있어도 `rear`가 마지막 인덱스(`N-1`)에 도달하면 더 이상 삽입할 수 없는 **가짜 포화** 상태가 발생한다.
- ❌ **해결 방안 1 (앞으로 당기기, Shifting)**: `dequeue` 또는 끝에 도달할 때마다 원소 전체를 앞쪽으로 복사 → **$O(N)$** 시간이 소요되어 큐의 장점이 사라진다.
- ✅ **해결 방안 2 (원형 큐, Circular Queue)**: 배열의 마지막 칸(`N-1`)과 첫 칸(`0`)이 맞닿아 원형을 이룬다고 간주하고 **나머지 연산(`%`)**으로 인덱스를 순환시킨다!
  $$\text{rear} = (\text{rear} + 1) \bmod N, \qquad \text{front} = (\text{front} + 1) \bmod N$$
  - `if (rear == N) rear = 0;` 대신 모듈러 연산 한 줄로 작성하는 편이 간결하고 가독성이 높다.

![큐 FIFO 원리와 선형 배열 큐의 가짜 포화 문제](images/queue-fifo-linear-problem.svg)

---

## 3. ★ 원형 큐의 Empty vs Full 구분 전략

원형 큐에서 배열의 $N$칸을 모두 사용하면 **비둘기집 원리** 때문에 치명적인 모호성이 생긴다.
- 원소 개수는 $0, 1, 2, \dots, N$으로 총 **$N + 1$가지** 상태이지만, `front`와 `rear`의 상대 위치 차이는 **$N$가지**뿐이다.
- 따라서 **빈 큐(Empty)**와 **가득 찬 큐(Full)** 모두 **`front == rear`**가 되어 둘을 구분할 수 없다!

| 전략 | 원리 | 장단점 |
|---|---|---|
| **방법 1. 직전 연산 기억** | 마지막 연산이 `dequeue`이고 `front == rear`면 Empty, `enqueue`였으면 Full | 플래그 메모리 + 매 연산마다 추가 분기 검사 비용 발생 |
| **방법 2. 원소 개수(`size`/`numItems`) 유지** | `size == 0`이면 Empty, `size == N`이면 Full (Goodrich 교재 `ArrayQueue` 방식) | 배열 $N$칸을 100% 활용 가능. 단, 모든 삽입·삭제에서 `size`를 정확히 관리해야 함 |
| **방법 3. 한 칸을 비워두기 (★ 표준 해법)** | `front`는 항상 **첫 원소 바로 앞의 빈 칸**을 가리키고, `rear`는 마지막 원소를 가리킴 | 최대 $N - 1$개만 저장하지만, 추가 변수 없이 **가장 빠르고 명확하게** 구분 가능 |

### 표준 해법 (한 칸 비우기) 핵심 불변식

- **초기 상태**: `front = 0; rear = 0;`
- **Empty 조건**: `front == rear`
- **Full 조건**: `(rear + 1) % queue.length == front`
- **삽입 (`enqueue`)**: `rear = (rear + 1) % queue.length; queue[rear] = newItem;`
- **삭제 (`dequeue`)**: `front = (front + 1) % queue.length; E item = queue[front]; queue[front] = null; return item;`

> ⚠ **치명적 버그 주의 (교안 p.13 `ArrayQueue.front()` 오타 교정!)**:  
> 교안 p.13의 `front()` 메소드가 `return queue[front];`로 적혀 있으나, `front`는 **실제 첫 원소의 바로 앞 빈 칸**을 가리키므로 `queue[front]`를 반환하면 항상 `null`이 나온다! (수업 녹음 4-5차시 14:08에서도 교수님이 *"여기도 `front` 수정해야 되네요"*라고 직접 언급하였다.)
> ```java
> // ❌ 교안 p.13 버그
> public E front() { return queue[front]; }
>
> // ✅ 올바른 구현
> public E front() {
>     if (isEmpty()) { return null; }
>     return queue[(front + 1) % queue.length];
> }
> ```

![원형 큐 공백 vs 포화 모호성과 한 칸 비우기 해법](images/circular-queue-empty-full.svg)

---

## 4. ★ 원형 큐의 동적 확장 (`resize`) — Unwrapping 재배치

스택은 배열을 2배로 키운 뒤 `0..N-1`을 그대로 복사하면 끝이지만, **원형 큐는 단순 복사하면 치명적인 오류가 발생**한다!

- **왜 단순 복사가 실패하는가?**:
  - 예) `capacity = 8, front = 5, rear = 4`에 `[C, D, E, F, G, (빈칸), A, B]` (논리 순서: `A→B→C→D→E→F→G`)가 들어 있을 때 배열만 16칸으로 늘려 그대로 복사하면, 인덱스 `[8..15]`가 `B`와 `C` 사이를 갈라놓아 FIFO 순서가 깨지고 `(rear + 1) % 16`은 여전히 `5 == front`로 Full 오판이 일어난다!
- **올바른 해법 — Unwrapping (논리 순서대로 2구간 재배치)**:
  1. 크기가 2배(`newCapacity = 2 * oldCapacity`)인 `newQueue`를 생성한다.
  2. **Part 1 (먼저 나갈 구간)**: `front + 1`부터 `oldCapacity - 1`까지(`A, B`)를 새 배열의 **`0`번 인덱스**부터 복사한다.
  3. **Part 2 (감겨 돌아온 구간)**: `0`부터 `rear`까지(`C, D, E, F, G`)를 Part 1 바로 뒤에 이어서 복사한다. *(단, `start = (front + 1) % oldCapacity < 2`이면 데이터가 끊기지 않고 연속되어 있으므로 한 번에 복사 가능)*
  4. **포인터 재설정**: `front = newCapacity - 1` (새 배열 맨 끝 빈 칸, `(front + 1) % newCap == 0`), `rear = oldCapacity - 2` (원소 개수 - 1).

```java
// 가장 직관적이고 버그 없는 모듈러 Unwrapping 구현 (O(N))
@SuppressWarnings("unchecked")
private void resize(int newCapacity) {
    E[] newQueue = (E[]) new Object[newCapacity];
    int oldCapacity = queue.length;
    int count = 0;
    int idx = (front + 1) % oldCapacity;
    while (idx != (rear + 1) % oldCapacity) { // 또는 numItems 회 반복
        newQueue[count++] = queue[idx];
        idx = (idx + 1) % oldCapacity;
    }
    front = newCapacity - 1;
    rear = count - 1;
    queue = newQueue;
}
```

> ⚠ **교안 p.12 오타**: `front = newCcapacity - 1;` → `newCapacity`의 오타이다.

![원형 큐 resize: 단순 복사의 실패 vs Unwrapping 재배치](images/circular-queue-resize.svg)

---

## 5. 연결 리스트 기반 큐 (`LinkedQueue`)와 재사용 구현

배열 큐가 원형 인덱스와 Unwrapping 때문에 까다로운 반면, **연결 리스트 큐는 앞 노드를 삭제하면 공간이 즉시 회수되므로 원형으로 만들 필요가 없고** 단순 연결 리스트에 `front`(head)와 `rear`(tail) 두 레퍼런스만 유지하면 직관적으로 구현된다.

![연결 리스트 기반 큐(LinkedQueue)의 enqueue / dequeue 및 경계 조건](images/linked-queue-ops.svg)

### 핵심 구현과 2가지 경계 조건 (Edge Cases)

```java
public class LinkedQueue<E> implements QueueInterface<E> {
    private Node<E> front, rear;

    public LinkedQueue() {
        front = rear = null; // ⚠ 교안 p.18 'front, rear = null;'은 자바 문법 오류!
    }

    public void enqueue(E newItem) {
        Node<E> newNode = new Node<>(newItem, null);
        if (isEmpty()) {          // [경계 1] 빈 큐 첫 삽입
            front = rear = newNode;
        } else {                  // 일반 삽입
            rear.next = newNode;
            rear = newNode;
        }
    }

    public E dequeue() {
        if (isEmpty()) { return null; }
        E tmp = front.item;
        if (front == rear) {      // [경계 2] 원소가 1개뿐일 때 → rear도 반드시 null!
            front = rear = null;
        } else {
            front = front.next;   // ⚠ 교안 p.18 'font = front.next;' 오타 주의!
        }
        return tmp;
    }

    public E front() {
        return isEmpty() ? null : front.item;
    }

    public boolean isEmpty() {
        return (front == null);   // rear == null과 동치 (경계 2를 정확히 처리한 경우)
    }

    public void dequeueAll() {
        front = rear = null;
    }
}
```

> ⚠ **교안 p.18~20 오타 모음**:
> - p.18: `front, rear = null;` (자바 문법 오류 → `front = rear = null;`), `font = front.next;` (`front` 오타)
> - p.19~20: `dequeue()` 내부에서 `E tmp = getFront();`로 받아 놓고 `return x;`를 반환 (미선언 변수 `x` → `return tmp;`)

### 기존 `LinkedList` 재사용: 상속(`InheritedQueue`) vs 포함(`ListQueue`)

- **상속 (`InheritedQueue<E> extends LinkedList<E>`)**: `enqueue(x)` → `addLast(x)`, `dequeue()` → `getFirst()` + `removeFirst()`. 스택과 마찬가지로 부모의 중간 접근 메소드가 노출되는 단점이 있다.
- **포함 (`ListQueue<E>`, 권장)**: `private ListInterface<E> list;`를 소유하고 위임(`list.addLast(x)`, `list.removeFirst()`). 캡슐화와 부품 교체 유연성 모두 우수하다.

---

## 6. 원형 배열 큐 vs 연결 리스트 큐 비교 (★ `front == rear`의 의미 차이!)

| 비교 항목 | 원형 배열 큐 (`ArrayQueue`) | 연결 리스트 큐 (`LinkedQueue`) |
|---|---|---|
| **메모리 할당** | 정적 연속 배열 (가득 차면 2배 Unwrapping resize) | 동적 노드 할당 (Full 상태 없음) |
| **`enqueue` / `dequeue`** | **$O(1)$** *(resize 시 $O(N)$, **상각 $O(1)$**)* | **$O(1)$** *(항상 일정)* |
| **★ `front == rear` 의미** | **빈 큐(Empty)** *(한 칸 비우기 기준; 미적용 시 Empty/Full 모호)* | `front != null`이면 **원소가 정확히 1개**, `null`이면 빈 큐 |
| **Empty 판별** | `front == rear` *(또는 `numItems == 0`)* | `front == null` *(또는 `rear == null`)* |
| **Full 판별** | `(rear + 1) % N == front` | **불필요** (메모리 허용 범위 내 무제한) |

---

## 7. 큐의 응용

1. **회문(Palindrome) 검사** (예: `"lioninoil"`, `"우영우"`):
   - 문자열의 각 문자를 **스택(LIFO, 역순)**과 **큐(FIFO, 정순)**에 동시에 넣은 뒤, 하나씩 `s.pop() == q.dequeue()`로 비교해 모두 일치하면 회문이다.
   - 💡 *수업 참고*: 실전에서는 양끝 투 포인터로 절반만 비교하는 편이 메모리·속도 면에서 더 효율적이며, 위 코드는 스택(역순)과 큐(정순)의 대조적 성질을 보여주는 교육용 예제이다.
2. **운영체제 CPU 태스크 스케줄링 (Round-Robin / Time Slicing)**: 한 프로세스가 무한 루프로 CPU를 독점하지 못하도록 원형 큐 대기열에서 타임 슬라이스만큼 번갈아 실행.
3. **네트워크 프린터 스풀링 · 실시간 인터럽트 처리 · 이벤트 구동 시뮬레이션 · 콜센터 대기열**.
4. **자료구조 · 알고리즘 응용**: **이진 트리의 레벨 순서 순회(Level-Order Traversal)**, **그래프의 너비 우선 탐색(BFS, 최단 경로 탐색)**.

---

## 핵심 요약

- 선형 배열 큐의 가짜 포화 문제는 **`(idx + 1) % N` 원형 큐**로 해결하며, Empty(`front == rear`)와 Full(`(rear + 1) % N == front`)을 구분하기 위해 **`front` 자리 1칸을 비워 두는 방식**이 표준이다.
- 원형 큐 `resize()`는 단순 복사가 아니라 **논리 순서대로 2구간 Unwrapping 재배치**를 수행해야 한다.
- `LinkedQueue`는 `front`와 `rear`로 $O(1)$ 삽입·삭제를 지원하며, **빈 큐 첫 삽입**과 **마지막 1개 원소 삭제 시 `rear = null` 처리** 두 가지 경계 조건을 반드시 챙겨야 한다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 크기가 6인 원형 배열 큐(한 칸 비우기 규약, 초기 <code>front = rear = 0</code>)에 원소를 최대 몇 개까지 저장할 수 있으며, <code>front = 4, rear = 3</code>일 때 <code>isFull()</code>의 결과는?</summary>

- **정답**: 최대 **5개**($N - 1$), `isFull()` = **`true`**
- **해설**: `(rear + 1) % 6 = (3 + 1) % 6 = 4 == front`이므로 포화 상태이다. 실제 원소는 인덱스 `5, 0, 1, 2, 3`에 5개가 들어 있다.

</details>

<details>
<summary><strong>Q2.</strong> 한 칸 비우기 규약을 쓰는 원형 배열 큐에서 <code>front()</code>를 <code>return queue[front];</code>로 구현하면 왜 오동작하는가?</summary>

- **정답**: `front`는 첫 번째 원소가 아니라 **첫 번째 원소 바로 앞의 비어 있는 칸**을 가리키기 때문이다.
- **해설**: 따라서 실제 맨 앞 원소를 조회하려면 반드시 **`queue[(front + 1) % queue.length]`**를 반환해야 한다.

</details>

<details>
<summary><strong>Q3.</strong> <code>LinkedQueue</code>에서 원소가 1개만 남았을 때 <code>dequeue()</code>를 호출하면서 <code>front = front.next;</code>만 실행하고 <code>rear = null;</code>을 빠뜨리면 어떤 버그가 발생하는가?</summary>

- **정답**: `front`는 `null`이 되지만 `rear`가 여전히 삭제된 노드를 가리키는 **댕글링 참조(Dangling Reference)**가 남는다.
- **해설**: `isEmpty()`가 `rear == null` 기준이면 큐가 비었는데도 비어 있지 않다고 오판하고, 다음 `enqueue()` 시 삭제된 노드 뒤에 새 노드가 붙어 큐가 완전히 망가진다.

</details>

---

[🏠 4-2주차 학습 가이드](README.md) · **[📖 4-5](4-5-queue-and-circular-queue.md)** · [4-6](4-6-deque.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-2주차 학습 가이드](README.md) · 다음: [4-6. 데크(Deque)와 스택·큐·데크 총비교 ▶](4-6-deque.md)
