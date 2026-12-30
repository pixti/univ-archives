# 9-3. 우선순위 큐 ADT · 이진 힙 · 삽입/삭제 · buildHeap

[🏠 9-2주차 학습 가이드](README.md) · **[📖 9-3](9-3-priority-queue-and-heap.md)** · [9-4](9-4-heap-applications-and-huffman.md)

[◀ 9-2주차 학습 가이드](README.md) · 다음: [9-4. 힙 응용 · 허프만 코딩 · 심화 우선순위 큐 ▶](9-4-heap-applications-and-huffman.md)

---

## 1. 우선순위 큐(Priority Queue)의 필요성과 개념

### 정적(Static) vs 동적(Dynamic) 데이터 집합

- **정적 데이터 집합**: 한 번 구축된 뒤 삽입·삭제가 일어나지 않는다. 최초 1회 정렬해 두고 이진 탐색만 반복하면 충분하다.
- **동적 데이터 집합**: 실행 중에 새 데이터가 계속 들어오고 기존 데이터가 빠져나간다. 지금까지 배운 **Dictionary(Table)** 계열(검색 트리 · 해시 테이블)은 임의의 키에 대한 빠른 탐색·삽입·삭제가 목적이었다.

### 문제의 전환: "당장 가장 급한 작업 1개만 꺼내라"

운영체제의 CPU/GPU 스케줄링이나 네트워크 라우터를 생각해 보자. 대기열에는 수많은 프로세스·작업이 임의의 우선순위를 가지고 수시로 생성된다. 이때 CPU가 필요한 것은 *"우선순위가 정확히 7인 작업을 검색해 달라"* 가 아니라, **지금 대기 중인 작업 중 우선순위가 가장 높은 작업 1개를 찾아 꺼내고(삭제), 새로 도착하는 작업을 대기열에 넣는(삽입)** 일이다.

- **우선순위 큐 (Priority Queue)**: **가장 높은 우선순위를 가진 항목에 접근 · 삭제**하고, **임의의 우선순위를 가진 항목을 삽입**하는 추상 자료구조이다.
- **스택과 큐의 재해석**: 사실 우리가 이미 배운 스택과 큐도 **'도착 시각'을 우선순위로 삼은 특수한 우선순위 큐**로 볼 수 있다.
  - **스택 (Stack)**: 가장 최근(마지막)에 삽입된 항목이 최고 우선순위 (LIFO).
  - **큐 (Queue)**: 가장 먼저(이른 시각에) 삽입된 항목이 최고 우선순위 (FIFO).

### Dictionary(색인 구조) vs Priority Queue 핵심 비교 ★

| 비교 항목 | Dictionary / Table (BST · 해시) | Priority Queue (힙) |
|---|---|---|
| **삭제 대상** | 임의(랜덤) 키를 지정해 삭제 가능 | **가장 우선순위가 높은 원소 1개만** 삭제 |
| **삽입** | 임의의 원소 삽입 가능 | 임의의 원소 삽입 가능 |
| **키(우선순위) 중복** | **불허** (키는 고유해야 함) | **허용** (같은 우선순위를 가진 작업이 여러 개 존재 가능) |

---

## 2. 우선순위 큐 ADT와 Java 추상 기반 클래스

![우선순위 큐 ADT 계층 구조 및 구현 방식별 성능 비교](images/pq-adt-and-comparison.svg)

### 첨부 코드 해설: [AbstractPriorityQueue.java](AbstractPriorityQueue.java)

교안 p.4(Goodrich *Data Structures and Algorithms in Java* Code Fragment 9.1~9.2)와 첨부된 [AbstractPriorityQueue.java](AbstractPriorityQueue.java)는 우선순위 큐 ADT를 객체지향적으로 설계하는 교과서적 구조를 보여 준다.

1. **`Entry<K, V>` 인터페이스**: 우선순위 `key`와 실제 작업 데이터 `value`를 한 쌍으로 묶는다(`getKey()`, `getValue()`). 수업 예제에서는 편의를 위해 숫자(우선순위)만 표기하지만, 실제 시스템에서는 `(우선순위, 프로세스 ID/작업 정보)` 쌍의 `Entry` 객체가 저장된다.
2. **`PriorityQueue<K, V>` 인터페이스**: ADT의 5대 공개 연산을 명세한다.
   - `size()` / `isEmpty()`: 저장된 항목 수 및 공백 여부 확인.
   - `insert(K key, V value)`: 우선순위 `key`와 값 `value`를 가진 항목 삽입.
   - `min()` *(최대 우선순위 기준 시 `max()`)*: 가장 우선순위가 높은 항목을 제거하지 않고 조회.
   - `removeMin()` *(최대 우선순위 기준 시 `deleteMax()`)*: 가장 우선순위가 높은 항목을 반환하며 삭제.
3. **`AbstractPriorityQueue<K, V>` 추상 클래스**: 구체 구현체(비정렬 리스트 · 정렬 리스트 · 힙)가 공통으로 쓰는 코드를 모아 중복을 제거한다.
   - **`protected static class PQEntry<K,V>`**: `Entry`를 구현하되 `setKey`/`setValue`는 `protected`로 숨겨 외부 캡슐화를 지킨다.
   - **`Comparator<K> comp`**: 기본 생성자는 자연 순서(`DefaultComparator<K>`)를 쓰고, 사용자 정의 `Comparator`를 주입하면 최대/최소 기준이나 복합 우선순위 기준을 자유롭게 바꿀 수 있다.
   - **`compare(a, b)` & `checkKey(key)`**: `comp.compare(key, key) == 0`을 시도해 비교 불가능한 키가 들어오면 `IllegalArgumentException`을 던져 안전성을 검증한다.

### 구현 방식별 시간 복잡도 비교

| 연산 | 정렬되지 않은 리스트 (Unsorted) | 정렬된 리스트 (Sorted) | 균형 BST (AVL · RB) | **이진 힙 (Binary Heap)** ★ |
|---|:---:|:---:|:---:|:---:|
| `size()` / `isEmpty()` | $O(1)$ | $O(1)$ | $O(1)$ | **$O(1)$** |
| `insert(k, v)` | $O(1)$ | $O(N)$ *(위치 탐색+밀어내기)* | $O(\log N)$ | **$O(\log N)$** |
| `min()` / `max()` | $O(N)$ *(전체 스캔)* | $O(1)$ | $O(\log N)$ *(좌/우 끝)* | **$O(1)$** *(루트 즉시 조회)* |
| `removeMin()` / `deleteMax()` | $O(N)$ | $O(1)$ *(역정렬 끝 제거)* | $O(\log N)$ | **$O(\log N)$** |

- 비정렬 리스트는 삽입이 $O(1)$이지만 최우선 원소 탐색·삭제가 $O(N)$이고, 정렬 리스트는 반대로 삽입 시 밀어내기(Shifting)가 $O(N)$이다.
- 균형 BST는 모두 $O(\log N)$이지만 회전 오버헤드와 노드 포인터 메모리가 크고 최솟값 조회에도 매번 루트에서 왼쪽 끝까지 $O(\log N)$ 내려가야 한다.
- **이진 힙(Binary Heap)** 은 최우선 원소가 항상 루트에 있어 **조회가 $O(1)$**, **삽입·삭제가 $O(\log N)$** 이며, 포인터 없이 **1차원 배열만으로 구현**되어 메모리 효율과 캐시 지역성까지 압도적이다.

---

## 3. 이진 힙(Binary Heap)의 정의와 1차원 배열 표현 ★

> ⚠ **주의 — 자바 메모리 영역 '힙(Heap)'과 혼동 금지**  
> 자바에서 `new`로 생성된 객체가 할당되는 동적 메모리 영역인 '힙(Heap) 메모리'와는 이름만 같을 뿐 완전히 다른 개념이다. 자료구조의 힙은 우선순위 큐를 구현하는 특수한 이진 트리이다.

### 이진 힙이 되기 위한 2가지 필수 조건 ★

어떤 이진 트리가 **이진 힙(Binary Heap)** 이 되려면 다음 두 조건을 **모두** 만족해야 한다.

1. **구조적 조건 — 완전 이진 트리 (Complete Binary Tree)**:
   - 마지막 레벨을 제외한 모든 레벨이 완전히 채워져 있고, 마지막 레벨은 **왼쪽부터 오른쪽으로 빈틈없이** 채워져 있어야 한다.
   - 트리의 중간에 빈 구멍이 하나라도 있으면 완전 이진 트리가 아니므로 힙이 아니다.
   - ⚠ **시험 주의**: *"시험에서 힙의 삽입·삭제 과정을 그릴 때, 중간 단계라도 완전이진트리 형태가 한 번이라도 깨지면 0점 처리한다."* (수업 강조)
2. **순서적 조건 — 힙 특성 (Heap Property)**:
   - **모든 노드에서 부모의 우선순위가 자식(들)의 우선순위보다 높거나 같아야 한다.**
   - **형제 노드(왼쪽 자식 vs 오른쪽 자식) 사이의 대소 관계는 전혀 따지지 않는다.**
   - 재귀적 구조: 전체 트리가 힙이면 모든 서브트리 역시 힙이며, 결과적으로 **루트(Root) 노드에 항상 전체에서 가장 우선순위가 높은 값**이 놓인다.

### 최대 힙(Max Heap)과 최소 힙(Min Heap)

- **최대 힙 (Max Heap)**: 키값이 **클수록** 높은 우선순위 (`부모 >= 자식`, 루트 = 최댓값).
- **최소 힙 (Min Heap)**: 키값이 **작을수록** 높은 우선순위 (`부모 <= 자식`, 루트 = 최솟값).
- 두 힙은 비교 부등호 방향만 반대일 뿐 구조와 알고리즘이 완전히 대칭적이다.

![이진 힙의 2대 조건 · 반례 · 1차원 배열 인덱스 매핑](images/heap-structure-and-array.svg)

### 완전 이진 트리의 1차원 배열 매핑

BST는 한쪽으로 치우칠 수 있어 배열로 표현하면 빈 공간이 폭증하지만, 이진 힙은 **항상 완전 이진 트리**이므로 트리의 노드를 **레벨 순회(Level-order Traversal) 순서**대로 1차원 배열에 빈틈없이 저장할 수 있다. 노드 객체나 `left`/`right` 포인터가 전혀 필요 없다!

| 구분 | 1-based 인덱싱 (`A[1..N]`, `A[0]` 비움) | 0-based 인덱싱 (`A[0..N-1]`, 공간 낭비 0) |
|---|---|---|
| **루트 위치** | `A[1]` | `A[0]` |
| **노드 `i`의 왼쪽 자식** | `2 * i` | `2 * i + 1` |
| **노드 `i`의 오른쪽 자식** | `2 * i + 1` | `2 * i + 2` |
| **노드 `i`의 부모** | `i / 2` *(단, $i > 1$)* | `(i - 1) / 2` *(단, $i > 0$)* |
| **마지막 내부 노드** | `N / 2` | `(N - 2) / 2` |
| **채택 예시** | 양성봉 교재 · 트리 과제 (수식 가장 간결) | 문병로 교재 · Java 표준 라이브러리 스타일 |

### 힙 객체 구조 (문병로 교재 기준)

- **필드 (Fields)**:
  - `A[]`: 힙 원소들이 저장되는 1차원 배열
  - `numItems`: 현재 힙에 실제로 저장된 원소의 개수 (`A.length`가 아님!)
- **핵심 연산 (Operations)**:
  - `insert(x)`: 원소 `x` 삽입 ($O(\log N)$)
  - `deleteMax()` / `deleteMin()`: 최우선 원소(루트) 반환 및 삭제 ($O(\log N)$)
  - `max()` / `min()`: 최우선 원소(루트) 조회 ($O(1)$)
  - `buildHeap()`: 임의의 배열 `A[]`를 힙으로 변환 ($O(N)$)
  - `isEmpty()` / `clear()`: 공백 여부 확인 및 초기화 ($O(1)$)

---

## 4. 힙 삽입 (`insert` / `percolateUp` / `upheap`) ★

새로운 원소 `x`를 BST처럼 루트에서 비교해 내려가며 넣으려 하면 완전 이진 트리 형태를 유지할 수 없다. 배열 앞·중간에 끼워 넣으면 밀어내기($O(N)$)가 발생한다.

### 삽입 2단계 원리 (최대 힙 기준)

1. **맨 끝 삽입 (완전이진트리 보존)**: 새 원소 `x`를 배열의 **가장 마지막 빈자리 `A[numItems]`** 에 우선 배치한다.
2. **상향식 재구조화 (`percolateUp` / `upheap`)**: 현재 위치 `i`에서 부모 `(i-1)/2`와 비교하여 `A[i] > A[parent]`(최소 힙이면 `A[i] < A[parent]`)이면 두 원소를 교환하고 `i = parent`로 한 층 올라간다. 부모가 더 크거나 같아지거나 루트에 도달하면 즉시 종료한다.

![힙 삽입 insert 및 상향식 재구조화 percolateUp 추적](images/heap-insert-percolate-up.svg)

- **최소 힙 삽입 예시 (교안 p.12~13)**: 마지막 원소 `90` 다음 칸 `a[12]`에 `5`를 삽입 → 부모 `a[6]=40`과 교환 → 부모 `a[3]=20`과 교환 → 부모 `a[1]=15`와 교환하여 루트 안착.
- **시간 복잡도**: 완전 이진 트리의 높이는 항상 $\lfloor \log_2 N \rfloor$이므로 최악의 경우(루트까지 상승)에도 **$O(\log N)$**, 최선의 경우(부모보다 작아 즉시 종료) **$O(1)$** 이다.

### 반복문 vs 재귀 구현 비교 (0-based 최대 힙 기준)

```java
// ① 반복문(Iterative) 방식 — 수업 권장: 스택 오버헤드 없이 직관적이고 효율적
public void insertIterative(int x) {
    int i = numItems;
    A[i] = x;
    int parent = (i - 1) / 2;
    while (i > 0 && A[i] > A[parent]) {
        swap(i, parent);
        i = parent;
        parent = (i - 1) / 2;
    }
    numItems++;
}

// ② 재귀(Recursive) 방식 — 트리 자체의 재귀적 성질 활용
public void insertRecursive(int x) {
    A[numItems] = x;
    percolateUp(numItems);
    numItems++;
}

private void percolateUp(int i) {
    int parent = (i - 1) / 2;
    if (i > 0 && A[i] > A[parent]) {
        swap(i, parent);
        percolateUp(parent);
    }
}
```

> 💡 **참고 — 교환(Swap) 최적화**  
> 실제 코드에서는 매 층마다 3번의 대입으로 `swap`하지 않고, 삽입할 원소 `x`를 지역 변수에 보관한 채 자신보다 작은 부모만 아래로 끌어내린 뒤 최종 위치에 `x`를 한 번만 대입하는 방식(구멍 이동)으로 상수 시간을 더 줄일 수 있다.

---

## 5. 힙 삭제 (`deleteMax` / `percolateDown` / `downheap`) ★

힙의 삭제는 임의 원소가 아니라 **항상 루트(최댓값 또는 최솟값)만 제거**한다.

### ❌ 자식을 바로 끌어올리면 안 되는 이유

루트를 제거한 빈자리에 두 자식 중 큰 값(승자)을 바로 끌어올리고, 그 빈자리에 다시 그 자식을 끌어올리는 식으로 처리하면 **트리의 맨 아래 중간에 구멍이 뚫려 완전 이진 트리 구조가 즉시 붕괴**된다!

### ✅ 올바른 삭제 3단계 원리 (최대 힙 기준)

1. **루트 백업 및 마지막 원소 대체**: 루트 `A[0]`을 백업한 뒤, 크기와 무관하게 **배열의 맨 마지막 원소 `A[numItems - 1]`을 루트 `A[0]`으로 옮긴다.** (완전이진트리 형태 즉시 보존!)
2. **힙 크기 감소**: `numItems`를 1 감소시켜 마지막 칸을 힙 범위에서 제외한다.
3. **하향식 재구조화 (`percolateDown` / `downheap`)**: 루트에서 시작해 왼쪽·오른쪽 자식 중 **우선순위가 더 높은 '승자 자식'** 을 고르고, 부모가 승자 자식보다 우선순위가 낮으면 맞바꾼 뒤 내려간 위치에서 반복한다. 자신이 두 자식보다 크거나 같아지거나 리프 노드에 도달하면 종료한다.

![힙 삭제 deleteMax 및 하향식 재구조화 percolateDown 추적](images/heap-delete-percolate-down.svg)

- **시간 복잡도**: 최악의 경우(루트에서 리프까지 하강) **$\Theta(\log N)$**, 최선의 경우(교환 없이 즉시 종료) **$O(1)$** 이다.

### ★ 시험 단골 OX 함정: "k번째 큰 값의 위치"

> **Q. 최대 힙에서 3번째로 큰 값은 반드시 레벨 2에 있고, 4번째로 큰 값은 반드시 레벨 3에 있는가?**  
> **정답: ❌ (거짓이다!)**

- 최대 힙은 오직 `부모 >= 자식`만 요구하며 **형제 서브트리 간의 대소 관계는 전혀 제한하지 않는다.** 또한 중복 키도 허용한다.
- **반례**: 루트가 `9`, 레벨 1이 `(8, 5)`, `8`의 자식(레벨 2)이 `(7, 6)`이라면 최대 힙 조건을 완벽히 만족하지만 **3번째로 큰 값 `7`이 레벨 2**에 있다! 마찬가지로 `8`의 서브트리 아래로 내림차순 사슬이 이어진다면 4번째·5번째 큰 값이 레벨 3, 4, 5 어디에든 존재할 수 있다. (정확히는 $k$번째 큰 값은 레벨 $1$ 이상, 깊이 최대 $k-1$ 이내에 존재할 수 있다.)

---

## 6. 상향식 힙 만들기 (`buildHeap` / `heapify`)와 $O(N)$ 증명 ★

이미 임의의 순서로 값이 채워진 배열 `A[0..N-1]`이 주어졌을 때, 이를 단번에 힙으로 변환하고 싶다.

- 빈 힙에 원소 $N$개를 하나씩 `insert`하면 최악 $O(N \log N)$이 걸린다.
- 그러나 배열의 모든 원소가 이미 주어져 있다면 **상향식(Bottom-up) 방식**으로 훨씬 빠른 **$O(N)$** 에 힙을 구축할 수 있다!

### 핵심 아이디어

1. **리프 노드 건너뛰기**: 전체 $N$개 노드 중 뒤쪽 절반인 리프 노드들(0-based: `A[N/2 .. N-1]`, 1-based: `A[N/2+1 .. N]`)은 자식이 없으므로 **그 자체로 이미 크기 1짜리 올바른 힙**이다. 아무 작업도 할 필요가 없다!
2. **마지막 내부 노드부터 루트까지 역순 `percolateDown`**: 자식을 가진 가장 마지막 내부 노드(`(N-2)/2`, 1-based에서는 `N/2`)부터 시작해 루트(`0` 또는 `1`)까지 인덱스를 1씩 줄여 가며 각 노드에 `percolateDown`을 수행한다.
   - 노드 `i`를 처리할 시점에는 왼쪽·오른쪽 서브트리가 이미 힙으로 완성되어 있으므로, `i`를 아래로 한 번만 스며내리면(Divide & Conquer 관점) `i`를 루트로 하는 서브트리 전체가 즉시 힙이 된다.

```java
// 0-based 배열 A[0..n-1]을 상향식으로 힙 변환
public void buildHeap() {
    if (numItems >= 2) {
        for (int i = (numItems - 2) / 2; i >= 0; i--) {
            percolateDown(i);
        }
    }
}
```

![상향식 힙 만들기 buildHeap 과정 및 O(N) 시간 복잡도 직관](images/heap-build-bottom-up.svg)

### 교안 두 가지 추적 예제

1. **예제 1 (0-based, 문병로 교재)**: `[4, 1, 8, 7, 3, 3, 5, 2, 9]` ($n=9$, 시작 $i = (9-2)/2 = 3$)
   - `i=3 (7)`: 자식 `(2, 9)` 중 `9`와 교환 → `[4, 1, 8, 9, 3, 3, 5, 2, 7]`
   - `i=2 (8)`: 자식 `(3, 5)`보다 크므로 유지
   - `i=1 (1)`: `1↔9`, 이어서 `1↔7` → `[4, 9, 8, 7, 3, 3, 5, 2, 1]`
   - `i=0 (4)`: `4↔9`, 이어서 `4↔7` → **`[9, 7, 8, 4, 3, 3, 5, 2, 1]`** 완성!
2. **예제 2 (1-based, 양성봉 교재)**: `[26, 5, 77, 1, 61, 11, 59, 15, 48, 19]` ($N=10$, 시작 $i = 10/2 = 5$)
   - `i=5(61)` 유지 → `i=4(1)` `48`과 교환 → `i=3(77)` 유지 → `i=2(5)` `61`, `19`와 연쇄 교환 → `i=1(26)` `77`, `59`와 연쇄 교환 → **`[77, 61, 59, 48, 19, 11, 26, 15, 1, 5]`** 완성!

### 왜 수행 시간이 $O(N \log N)$이 아니라 $O(N)$인가?

단순히 "$N/2$개 노드에 각각 최대 $O(\log N)$"으로 어림하면 $O(N \log N)$처럼 보이지만, 실제로는 **노드의 대부분이 트리 아래쪽(높이 $h$가 작은 층)에 몰려 있어** 내려가는 거리가 매우 짧다.

포화 이진 트리 $N = 2^k - 1$이라 가정할 때, 리프에서의 높이 $h$인 층의 노드 수는 약 $\dfrac{N}{2^{h+1}}$개이고, 각 노드의 `percolateDown` 최대 이동 횟수는 $h$이다. 따라서 전체 작업량 $T(N)$은:

$$T(N) = \sum_{h=1}^{\lfloor \log_2 N \rfloor} h \cdot \frac{N}{2^{h+1}} = \frac{N}{2} \sum_{h=1}^{\lfloor \log_2 N \rfloor} \frac{h}{2^h} \le \frac{N}{2} \cdot \underbrace{\sum_{x=0}^{\infty} \frac{x}{2^x}}_{= \, 2} = N = O(N)$$

---

## 7. 이진 힙의 Java 전체 구현 (교안 오타 수정본 포함)

> ⚠ **주의 — 교안 p.30 `deleteMax()` 코드 오타!**  
> 교안 30쪽의 `deleteMax()` 코드를 자세히 보면 다음과 같이 **`numItems`를 두 번 연속 감소시키는 오타**가 들어 있다:
> ```java
> // ❌ 교안 p.30 오타 (원소 1개 삭제했는데 numItems가 2 감소함!)
> A[0] = A[--numItems];
> numItems--;
> ```
> 실제로는 `A[0] = A[numItems - 1]; numItems--;` 또는 `A[0] = A[--numItems];` 중 **한 번만** 감소시켜야 한다!

```java
public interface PQInterface<E> {
    void insert(E newItem) throws Exception;
    E deleteMax() throws Exception;
    E max() throws Exception;
    void buildHeap();
    boolean isEmpty();
    void clear();
}

public class Heap<E extends Comparable<E>> implements PQInterface<E> {
    private E[] A;
    private int numItems;

    @SuppressWarnings("unchecked")
    public Heap(int arraySize) {
        A = (E[]) new Comparable[arraySize];
        numItems = 0;
    }

    public Heap(E[] B, int numElements) {
        A = B;                       // 기존 배열을 받아 buildHeap()으로 힙 변환 가능
        numItems = numElements;
    }

    @Override
    public void insert(E newItem) {
        if (numItems >= A.length) resize();
        A[numItems] = newItem;
        percolateUp(numItems);
        numItems++;
    }

    @Override
    public E deleteMax() throws PQException {
        if (isEmpty()) throw new PQException("HeapErr: DeleteMax() - Underflow");
        E max = A[0];
        A[0] = A[--numItems];        // ✅ 교안 오타 수정: numItems는 1회만 감소!
        percolateDown(0);
        return max;
    }

    @Override
    public E max() throws PQException {
        if (isEmpty()) throw new PQException("HeapErr: Max() - Empty!");
        return A[0];
    }

    @Override
    public void buildHeap() {
        if (numItems >= 2) {
            for (int i = (numItems - 2) / 2; i >= 0; i--) {
                percolateDown(i);
            }
        }
    }

    @Override
    public boolean isEmpty() { return numItems == 0; }

    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        A = (E[]) new Comparable[A.length];
        numItems = 0;
    }

    private void percolateUp(int i) {
        int parent = (i - 1) / 2;
        if (i > 0 && A[i].compareTo(A[parent]) > 0) {
            E tmp = A[i]; A[i] = A[parent]; A[parent] = tmp;
            percolateUp(parent);
        }
    }

    private void percolateDown(int i) {
        int child = 2 * i + 1;       // 왼쪽 자식
        int rightChild = 2 * i + 2;  // 오른쪽 자식
        if (child <= numItems - 1) {
            if (rightChild <= numItems - 1 && A[child].compareTo(A[rightChild]) < 0) {
                child = rightChild;  // 더 큰 자식(승자) 선택
            }
            if (A[i].compareTo(A[child]) < 0) {
                E tmp = A[i]; A[i] = A[child]; A[child] = tmp;
                percolateDown(child);
            }
        }
    }

    // 참고: 다음 주차(정렬)에서 배울 힙 정렬(Heap Sort)의 핵심 골격
    public void heapSort() {
        buildHeap();
        for (int i = numItems - 1; i >= 1; i--) {
            A[i] = deleteMax();
        }
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        E[] newA = (E[]) new Comparable[A.length * 2];
        System.arraycopy(A, 0, newA, 0, numItems);
        A = newA;
    }
}
```

---

## 핵심 요약

- **우선순위 큐**는 임의 원소 삽입과 **최우선 원소 조회($O(1)$) · 삭제($O(\log N)$)** 에 특화된 동적 자료구조이며, Dictionary와 달리 **우선순위 중복을 허용**한다.
- **이진 힙**은 **완전이진트리 + 힙 특성** 두 조건을 동시에 만족하며, 1차원 배열로 구현해 포인터 없이 인덱스 사칙연산만으로 부모·자식에 즉시 접근한다.
- **삽입**은 맨 끝 배치 → `percolateUp`($O(\log N)$), **삭제**는 마지막 원소 루트 대체 → `percolateDown`($O(\log N)$)으로 완전이진트리를 항상 보존한다.
- **상향식 `buildHeap`** 은 리프를 제외하고 `(N-2)/2`부터 루트까지 역순 `percolateDown`을 수행해 **$O(N)$** 시간에 임의 배열을 힙으로 만든다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 힙에서 최댓값(루트)을 삭제할 때 두 자식 중 더 큰 값을 바로 루트로 끌어올리지 않고, 굳이 배열의 맨 마지막 원소를 루트로 옮긴 뒤 <code>percolateDown</code>하는 이유는 무엇인가?</summary>

- **해설**: 두 자식 중 큰 값을 계속 빈자리로 끌어올리면 리프 레벨의 **중간 위치에 빈 구멍이 생겨 완전 이진 트리 조건이 깨지기 때문**이다. 완전 이진 트리가 깨지면 1차원 배열의 인덱스 공식(`2i+1`, `2i+2`)이 모두 무너진다. 마지막 원소를 루트로 옮겨 완전 이진 트리 형태를 먼저 보장한 뒤 하향 수선하면 구조와 힙 특성을 모두 $O(\log N)$에 유지할 수 있다.

</details>

<details>
<summary><strong>Q2.</strong> 0-based 최대 힙 배열 <code>A = [9, 8, 8, 4, 7, 3, 5, 2, 1, 3]</code>에서 (1) <code>A[4]</code>의 부모와 왼쪽 자식의 인덱스 및 값은 무엇인가? (2) 이 힙에서 <code>deleteMax()</code>를 1회 수행한 결과 배열은?</summary>

- **정답**:
  1. `A[4] = 7`의 부모는 `(4 - 1) / 2 = 1` (`A[1] = 8`), 왼쪽 자식은 `2 * 4 + 1 = 9` (`A[9] = 3`).
  2. `deleteMax()` 후: 루트 `9` 제거 → 마지막 원소 `A[9] = 3`을 `A[0]`으로 이동(`numItems = 9`) → 자식 `A[1]=8, A[2]=8` 중 `A[1]=8`과 교환 → 다시 `A[1]=3`과 자식 `A[3]=4, A[4]=7` 중 승자 `A[4]=7`과 교환 → **`[8, 7, 8, 4, 3, 3, 5, 2, 1]`** (또는 오른쪽 `A[2]=8` 선택 시 `A[2]=3`과 자식 `3, 5` 중 `5`와 교환되어 **`[8, 8, 5, 4, 7, 3, 3, 2, 1]`** 도 유효한 최대 힙이다).

</details>

<details>
<summary><strong>Q3.</strong> 100만 개의 임의 숫자가 들어 있는 배열을 힙으로 바꿀 때, (A) 빈 힙에 100만 번 <code>insert</code>하는 방법과 (B) 상향식 <code>buildHeap()</code>을 호출하는 방법의 시간 복잡도 차이를 설명하라.</summary>

- **해설**: (A)는 원소가 늘어날수록 루트까지 올라가는 비용이 커져 최악 **$O(N \log N)$** 이 걸린다. 반면 (B) 상향식 `buildHeap()`은 전체의 절반인 리프 노드(50만 개)를 아예 건드리지 않고, 아래층의 대다수 노드는 1~2칸만 내려가므로 무한 급수 합에 의해 **$O(N)$** 으로 훨씬 빠르다.

</details>

---

[🏠 9-2주차 학습 가이드](README.md) · **[📖 9-3](9-3-priority-queue-and-heap.md)** · [9-4](9-4-heap-applications-and-huffman.md)

[◀ 9-2주차 학습 가이드](README.md) · 다음: [9-4. 힙 응용 · 허프만 코딩 · 심화 우선순위 큐 ▶](9-4-heap-applications-and-huffman.md)
