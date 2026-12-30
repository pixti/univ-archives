# 6-2. 이진 탐색 트리의 탐색 · 삽입 · 최솟값 연산

[🏠 6주차 학습 가이드](README.md) · [6-1](6-1-index-and-bst-basics.md) · **[📖 6-2](6-2-bst-search-and-insert.md)** · [6-3](6-3-bst-delete-and-analysis.md)

[◀ 6-1. 색인과 이진 탐색 트리의 기초](6-1-index-and-bst-basics.md) · 다음: [6-3. 이진 탐색 트리의 삭제 · 성능 분석 · TreeMap ▶](6-3-bst-delete-and-analysis.md)

---

## 1. 탐색 연산 (`TreeSearch` / `get`)

### 기본 논리와 성공 · 실패 경로

BST에서 키 `k`를 찾는 탐색은 항상 **루트 노드**에서 시작하여 현재 노드의 키 `id`와 `k`를 비교해 3가지 중 하나로 분기한다.

1. **`k == id`**: 탐색 **성공** — 해당 노드의 `Value`(또는 노드 위치)를 반환한다.
2. **`k < id`**: 현재 노드보다 작은 값은 왼쪽 서브트리에만 존재하므로 **왼쪽 자식**으로 내려간다.
3. **`k > id`**: 현재 노드보다 큰 값은 오른쪽 서브트리에만 존재하므로 **오른쪽 자식**으로 내려간다.
4. **현재 노드가 `null`(External)에 도달**: 키가 트리에 존재하지 않으므로 탐색 **실패**(`null` 반환)로 종료한다.

![이진 탐색 트리의 탐색 경로: 성공 vs 실패 및 시간 복잡도 O(h)](images/bst-search-paths.svg)

| 구분 | 성공적인 탐색 (Successful Search) | 실패한 탐색 (Unsuccessful Search) |
|---|---|---|
| **종료 지점** | 키 `k`와 일치하는 내부 노드 (예: `44 → 88 → 65`) | `null` 또는 외부 센티넬 노드 (예: `44 → 88 → 65 → 82 → 76 → null`) |
| **반환값** | 해당 노드의 `Value` (또는 노드 `Position`) | `null` (또는 도달한 외부 노드) |
| **비교 횟수** | 해당 노드의 깊이 + 1 (최대 $h$) | 해당 경로 끝까지의 높이 (최대 $h$) |

> 💡 **참고 — `external` 노드의 두 가지 용어**  
> 5주차 트리 개요에서는 자식이 없는 마지막 데이터 노드를 리프(Leaf) · 터미널(Terminal) · 외부(External) 노드라고 부르기도 했으나, 검색 트리(특히 Goodrich 교재 및 본 수업의 탐색/TreeMap 코드)에서는 **자식이 비어 있는 `null` 자리(센티넬 리프)**를 **외부 노드(`external`)**로, 실제 키-값이 들어 있는 노드를 **내부 노드(`internal`)**로 구분해 부르는 경우가 많다.

### 의사코드와 자바 구현 (교안 p.12~13)

```text
Algorithm TreeSearch(p, k):
    if p is external then
        return p                         // 탐색 실패 (unsuccessful search)
    else if k == key(p) then
        return p                         // 탐색 성공 (successful search)
    else if k < key(p) then
        return TreeSearch(left(p), k)    // 왼쪽 서브트리 재귀 탐색
    else                                 // k > key(p) 임이 보장됨!
        return TreeSearch(right(p), k)   // 오른쪽 서브트리 재귀 탐색
```

```java
public Value get(Key k) { return get(root, k); }

public Value get(Node<Key, Value> n, Key k) {
    if (n == null) return null;          // k를 발견 못함 (실패)
    int t = n.getKey().compareTo(k);
    if (t > 0)      return get(n.getLeft(), k);   // k < n.id → 왼쪽 서브트리 탐색
    else if (t < 0) return get(n.getRight(), k);  // k > n.id → 오른쪽 서브트리 탐색
    else            return n.getValue();          // k == n.id → 발견!
}
```

- 💡 **`compareTo()` 부호 암기 팁 (수업 강조)**: `n.getKey().compareTo(k)`의 부호가 헷갈릴 때는 **`n - k` (앞에서 뒤를 뺀 값)**로 생각하면 직관적이다.
  - `t > 0` $\iff n - k > 0 \iff n > k$ 이므로 찾으려는 `k`가 더 작다 → **왼쪽** 이동!
  - `t < 0` $\iff n - k < 0 \iff n < k$ 이므로 찾으려는 `k`가 더 크다 → **오른쪽** 이동!
  - `t == 0` $\iff n == k$ → 탐색 성공!
- 💡 **조건문 최적화 팁 (1주차 복습)**: 마지막 분기에서 `else if (k > key(p))`라고 쓰면 불필요한 비교 연산이 한 번 더 실행된다. 앞선 조건(`null`, `==`, `<`)을 모두 통과했다면 남은 경우는 하나뿐이므로 **`else`만 작성**하는 것이 실행 속도 면에서 유리하다.

### ★ 시험 필수 주의 — 탐색 시간 복잡도 표기

- 각 레벨에서 키 비교와 포인터 이동에 $O(1)$ 시간이 걸리고, 한쪽 가지만 따라 내려가므로 전체 탐색 시간은 트리의 높이 $h$에 비례하는 **$O(h)$**이다.
- ⚠ **시험 감점 주의 (교수님 직접 언급)**: 시험에서 *"노드 개수가 $N$개인 이진 탐색 트리의 탐색 시간 복잡도를 쓰시오"*라는 문제가 나왔을 때, 문제에 정의되지 않은 기호 $h$를 써서 **`O(h)`라고만 적으면 1점만 부여(감점)**된다! 반드시 $h$의 정의와 범위를 함께 적어야 만점이다.
  - ✅ **모범 답안**: **$O(h)$ (단, $h$는 트리의 높이이며 $\lceil \log_2(N+1) \rceil \le h \le N$, 즉 $\log_2 N \le h \le N$)**

---

## 2. 삽입 연산 (`insert` / `put`)

### 삽입의 핵심 원리

- **원리**: 삽입할 키 `x`로 탐색을 진행하다가 **탐색이 실패하여 `null`이 반환되어야 할 바로 그 위치**에 새 노드를 생성하고 부모와 연결한다.
- **특징**:
  1. 새로운 노드의 삽입은 **항상 리프(Leaf) 노드 위치**에서만 발생한다. 중간에 노드를 끼워 넣어 기존 노드를 밀어내는 복잡한 작업을 하지 않는다.
  2. 연결 구조이므로 위치만 찾으면 링크 1개 연결($O(1)$)로 삽입이 완료된다(정렬 배열의 $O(N)$ 원소 이동이 없음).
  3. **중복 키 처리 (`put`)**: 맵(Map) 스타일의 `put(Key k, Value v)`에서는 이미 동일한 키 `k`가 트리에 존재하면 새 노드를 만들지 않고 기존 노드의 **값(`Value`)만 `v`로 갱신(Update)**한다.

### 반복(Iterative) vs 재귀(Recursive) 버전 비교 (교안 p.15)

| 구분 | 비재귀적(반복) 버전 (`알고리즘 10-4`) | 재귀적 버전 (`알고리즘 10-3` / Java `put`) |
|---|---|---|
| **구현 방식** | `while (t != null)`로 내려가며 **`parent` 포인터를 함께 추적** | 서브트리 루트 `n`을 받아 재귀 호출 후, **갱신된 서브트리 루트를 반환**받아 `setLeft`/`setRight`로 재연결 |
| **빈 트리 처리** | `if (root == null) root = r;` 별도 분기 필요 | `root = put(root, k, v);`에서 기저 조건 `n == null`이 자연스럽게 처리 |
| **장단점** | 호출 스택 오버헤드가 없으나 `parent` 관리 코드가 추가됨 | 코드가 매우 간결하고 트리 구조와 잘 맞으나, 편향 시 깊은 재귀 호출 발생 |

```text
// 알고리즘 10-4: 이진 검색 트리의 삽입 (비재귀적 버전)
insert(x):
    r.item <- x; r.left <- null; r.right <- null      // 새 노드 생성
    if (root == null)
        root <- r
    else
        t <- root
        while (t != null)
            parent <- t                               // 부모 노드 기억
            if (x < t.item) t <- t.left
            else            t <- t.right
        if (x < parent.item) parent.left <- r
        else                 parent.right <- r
```

```java
// 자바 재귀적 버전 (교안 p.16, 양성봉)
public void put(Key k, Value v) { root = put(root, k, v); }

public Node<Key, Value> put(Node<Key, Value> n, Key k, Value v) {
    if (n == null) return new Node<>(k, v);           // 탐색 실패 지점 → 새 리프 생성
    int t = n.getKey().compareTo(k);
    if (t > 0)      n.setLeft(put(n.getLeft(), k, v));   // 왼쪽 서브트리에 삽입 후 재연결
    else if (t < 0) n.setRight(put(n.getRight(), k, v)); // 오른쪽 서브트리에 삽입 후 재연결
    else            n.setValue(v);                       // 이미 존재하는 키 → 값 갱신
    return n;                                            // (서브)트리의 루트 반환
}
```

> 💡 **참고 — 왜 `put(k, v)`와 `put(n, k, v)` 두 개를 오버로딩하는가? (수업 강조)**  
> 외부 사용자가 트리에 값을 넣을 때 `t.put(t.getRoot(), 35, "Pear")`처럼 매번 루트를 꺼내서 넘겨야 한다면 매우 불편하고 내부 구현(`root`)도 노출된다. 따라서 외부 공개 API는 직관적인 `put(k, v)`로 제공하고, 내부 재귀 처리는 특정 서브트리 루트 `n`을 받는 오버로딩 메소드 `put(n, k, v)`(가급적 `private`으로 은닉)에 위임하는 것이 객체지향 트리 설계의 정석이다.

### `[예제] 35("Pear") 삽입` 추적 및 수업 실습 함정

![이진 탐색 트리 삽입 연산 추적과 수업 실습 0점 함정](images/bst-insert-trace.svg)

1. **하향 탐색 (`50 → 30 → 40 → null`)**:
   - `50 > 35` → 왼쪽(`30`) 이동
   - `30 < 35` → 오른쪽(`40`) 이동
   - `40 > 35` → 왼쪽(`null`) 도달 → `new Node(35, "Pear")` 반환
2. **상향 재연결 (Re-linking)**:
   - 반환된 `35` 노드를 `40.setLeft(35)`로 연결하고 `40` 반환
   - `30.setRight(40)` 실행 후 `30` 반환 → `50.setLeft(30)` 실행 후 `50` 반환 → `root = 50`으로 마무리
   - 경로 위의 기존 링크도 동일한 참조로 다시 덮어쓰며 루트까지 올라오므로, 빈 트리에 최초 삽입할 때도 예외 분기 없이 깔끔하게 동작한다.

> ⚠ **교안 오타 주의 (교안 p.17 하단 그림)**: 슬라이드 17 하단 그림에는 새 노드 생성 코드가 `new Node(35, "Pear", 1)`처럼 인자 3개로 표기되어 있으나, 교안 p.9에서 정의한 기본 `Node` 생성자는 **`new Node(35, "Pear")`**(인자 2개)이다. 세 번째 인자 `1`은 교재 뒷부분(서브트리 노드 수나 높이를 함께 저장하는 확장판)의 코드가 그림에 섞여 들어간 것이다.

> ⚠ **시험 0점 함정 — 수업 실습 `[5, 7, 9, 4, 1, 2, 3, 6, 8]` 삽입 추적**:  
> 비어 있는 BST에 `5, 7, 9, 4, 1, 2, 3, 6, 8`을 순서대로 삽입할 때, `5 → 7 → 9 → 4 → 1`까지 그린 뒤 **`2`를 삽입할 차례**에 트리가 한쪽으로 기우는 것이 신경 쓰여 무심결에 **`4`의 오른쪽 자식에 `2`를 붙이는 실수**가 시험에서 매우 자주 발생한다.
> - `2`는 `4`보다 작으므로 `4`의 오른쪽에 올 수 없다(`5 → 4 → 1`을 거쳐 `1`의 오른쪽에 붙어야 한다).
> - 교수님은 **"단계별 문제에서 단 한 트이라도 BST 조건에 위배되면 부분 점수 없이 전체 0점 처리"**한다고 명확히 예고하였으므로, 매 삽입마다 루트부터 대소 비교를 끝까지 확인해야 한다.

---

## 3. 최솟값 찾기(`min`)와 최솟값 삭제(`deleteMin`)

정렬 배열에서는 최솟값과 최댓값이 양 끝에 있지만 새 원소를 넣을 때마다 $O(N)$ 정렬 유지 비용이 든다. 반면 BST는 평균 $O(\log N)$ 삽입을 유지하면서도 **최솟값과 최댓값을 $O(h)$ 시간에 즉시 조회**할 수 있다. 특히 `min()`과 `deleteMin()`은 다음 절의 **임의 노드 삭제(Case 3)**에서 핵심 보조 연산으로 재사용된다.

![최솟값 찾기와 최솟값 삭제 연산 추적](images/bst-min-and-deletemin.svg)

### ① 최솟값 찾기 (`min`)

- **원리**: 루트(또는 지정된 서브트리 루트)에서 시작해 **왼쪽 자식이 `null`일 때까지** 왼쪽 링크만 따라 내려가면 그 노드가 최솟값이다(중위 순회의 첫 번째 방문 노드).
- 최댓값(`max`)은 반대로 오른쪽 자식이 `null`일 때까지 오른쪽 링크를 따라 내려가면 된다.

```java
public Key min() {
    if (root == null) return null;
    return min(root).getKey();
}

private Node<Key, Value> min(Node<Key, Value> n) {
    if (n.getLeft() == null) return n;   // 왼쪽 자식이 null이면 n이 최솟값!
    return min(n.getLeft());             // 왼쪽으로 계속 이동
}
```

> 💡 **참고**: `min()` 정도는 `while (n.getLeft() != null) n = n.getLeft();`처럼 반복문으로 짜도 재귀와 거의 동일한 길이로 구현할 수 있다. 시험에서는 재귀가 헷갈리면 반복문으로 정확히 작성해도 무방하다(단, 코드를 외우지 말고 원리를 이해해 직접 작성할 것).

### ② 최솟값 삭제 (`deleteMin`)

- **핵심 관찰**: 최솟값 노드 `x`는 정의상 **왼쪽 자식이 절대 존재하지 않는다**(`x.left == null`).
- 따라서 `x`는 자식이 0개이거나 **오른쪽 자식 `c`만 1개** 가진다.
- `x`를 삭제하려면 **`x`의 부모 `p`의 왼쪽 링크를 `x`의 오른쪽 자식 `c`와 직접 연결**하면 된다.
  - `c`가 `null`이면 `p.left`가 `null`이 되어 리프 삭제가 완료된다.
  - `c` 아래에 더 많은 노드들(예: `15` 아래에 `12, 16`)이 서브트리로 주렁주렁 달려 있더라도, 그 서브트리의 모든 값은 `p`(`30`)보다 작으므로 **통째로 `p.left`에 그대로 연결**하면 BST 조건이 완벽히 유지된다!

```java
public void deleteMin() {
    if (root == null) {
        System.out.println("empty 트리");
        return; // 빈 트리일 때 deleteMin(null) 호출(NullPointerException) 방지!
    }
    root = deleteMin(root);
}

public Node<Key, Value> deleteMin(Node<Key, Value> n) {
    if (n.getLeft() == null) return n.getRight();  // n이 최솟값 → 오른쪽 자식(null 포함) 반환
    n.setLeft(deleteMin(n.getLeft()));             // 왼쪽 서브트리에서 최솟값 삭제 후 재연결
    return n;
}
```

> ⚠ **교안 코드 주의 (교안 p.19 2~3행)**: 교안의 `deleteMin()` 원본 코드에는 `if (root == null) System.out.println("empty 트리");` 뒤에 `return;`이 빠져 있어 빈 트리에서 호출 시 바로 다음 줄 `deleteMin(root)`가 `null.getLeft()`를 실행해 `NullPointerException`이 발생할 수 있다. 실제 구현 시 반드시 `return;` 또는 `else`로 분기해야 한다.

---

## 핵심 요약

- **탐색(`get`)**은 루트에서 `compareTo()` 결과(`n - k`)에 따라 왼쪽/오른쪽으로 내려가며, 성공 시 해당 노드에서, 실패 시 `null`(external)에서 종료된다. 시간 복잡도는 **$O(h)$ (단, $\lceil \log_2(N+1) \rceil \le h \le N$)**이다.
- **삽입(`put`/`insert`)**은 항상 **탐색이 실패한 리프(`null`) 위치**에 새 노드를 붙이며, 동일 키가 이미 있으면 `Value`만 갱신한다. 재귀 구현은 하향 탐색 후 `setLeft`/`setRight`로 상향 재연결한다.
- **최솟값(`min`)**은 왼쪽 끝 노드이며 왼쪽 자식이 절대 없으므로, **`deleteMin()`**은 최솟값의 오른쪽 자식(`null` 또는 서브트리 전체)을 부모의 왼쪽 링크에 바로 연결하여 $O(h)$에 삭제한다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 노드 개수가 $N$개인 이진 탐색 트리에서 키를 탐색하는 데 걸리는 시간 복잡도를 시험 답안으로 올바르게 표기하시오.</summary>

- **정답**: $O(h)$, 단 $h$는 트리의 높이이며 $\lceil \log_2(N+1) \rceil \le h \le N$ (또는 $\log_2 N \le h \le N$).
- **해설**: 문제에 주어지지 않은 변수 $h$만 단독으로 `O(h)`라고 적으면 감점된다. 최선(균형)일 때 $\log_2 N$, 최악(편향)일 때 $N$임을 함께 명시해야 완전한 답안이다.

</details>

<details>
<summary><strong>Q2.</strong> 비어 있는 BST에 키 <code>5, 7, 9, 4, 1, 2, 3, 6, 8</code>을 차례대로 삽입했을 때, 노드 <code>2</code>와 노드 <code>8</code>은 각각 어느 노드의 어느 쪽 자식으로 연결되는가?</summary>

- **정답**: `2`는 `1`의 **오른쪽 자식**, `8`은 `9`의 **왼쪽 자식**이다.
- **해설**: `2`는 $2 < 5 \to 2 < 4 \to 2 > 1$이므로 `1`의 오른쪽에 연결된다(`4`의 오른쪽에 붙이면 BST 위반!). `8`은 $8 > 5 \to 8 > 7 \to 8 < 9$이므로 `9`의 왼쪽에 연결된다.

</details>

<details>
<summary><strong>Q3.</strong> BST에서 <code>deleteMin()</code>을 수행할 때, 최솟값 노드 <code>x</code>가 오른쪽 자식 <code>c</code>를 가지고 있고 <code>c</code>의 왼쪽·오른쪽 자식이 모두 존재한다. <code>x</code>의 부모 <code>p</code>의 왼쪽 자식으로 <code>c</code>를 바로 연결해도 BST 조건이 깨지지 않는 이유는 무엇인가?</summary>

- **정답**: `c`를 루트로 하는 서브트리의 모든 노드는 원래 `p`의 왼쪽 서브트리에 속해 있었으므로 전부 `p`보다 작기 때문이다.
- **해설**: 또한 `x`는 최솟값이므로 왼쪽 자식이 없어 `p.left` 자리를 두고 경쟁할 다른 서브트리가 없다. 따라서 `c` 서브트리 전체를 `p.left`에 그대로 올려 붙여도 모든 BST 대소 조건이 유지된다.

</details>

---

[🏠 6주차 학습 가이드](README.md) · [6-1](6-1-index-and-bst-basics.md) · **[📖 6-2](6-2-bst-search-and-insert.md)** · [6-3](6-3-bst-delete-and-analysis.md)

[◀ 6-1. 색인과 이진 탐색 트리의 기초](6-1-index-and-bst-basics.md) · 다음: [6-3. 이진 탐색 트리의 삭제 · 성능 분석 · TreeMap ▶](6-3-bst-delete-and-analysis.md)
