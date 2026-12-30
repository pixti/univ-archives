# 5-2. 이진 트리 순회 · 수식 트리 · 트리 연산

[🏠 5주차 학습 가이드](README.md) · [5-1](5-1-tree-and-binary-tree.md) · **[📖 5-2](5-2-tree-traversal-and-operations.md)** · [5-3](5-3-threaded-tree-and-forest.md) · [5-4](5-4-disjoint-set-and-reconstruction.md)

[◀ 5-1. 일반 트리 · LCRS · 이진 트리와 표현](5-1-tree-and-binary-tree.md) · 다음: [5-3. 스레드 이진 트리 · 승자/패자 트리 · 포리스트 ▶](5-3-threaded-tree-and-forest.md)

---

## 1. 이진 트리 순회(Binary Tree Traversal)의 원리

배열은 인덱스 `0 → N-1`로, 연결 리스트는 `next` 링크를 따라 일렬로 모든 원소를 방문하면 되지만, 트리는 매 노드마다 갈림길(왼쪽·오른쪽 서브트리)이 생기는 비선형 구조이다. **순회(Traversal)**는 루트에서 시작하여 트리의 모든 노드를 **빠짐없이 정확히 한 번씩 방문**하는 체계적인 절차를 뜻한다.

- **부모 포인터가 없는데 어떻게 돌아오는가?**: 재귀 호출을 사용하면 현재 노드에서 왼쪽 서브트리로 내려갈 때, 함수의 복귀 지점과 지역 변수가 **시스템 스택(Call Stack)**에 자동으로 저장된다. 왼쪽 탐색이 끝나면 스택에서 복귀해 오른쪽 서브트리로 자연스럽게 이동할 수 있다.
- **4가지 순회 분류**:
  - **깊이 우선 탐색(DFS) 3종** — 노드 `V(Visit)`를 왼쪽(`L`), 오른쪽(`R`) 탐색 대비 **언제 방문하느냐**에 따라 구분:
    1. **전위 순회 (Preorder)**: `V → L → R` (또는 `NLR`)
    2. **중위 순회 (Inorder)**: `L → V → R` (또는 `LNR`)
    3. **후위 순회 (Postorder)**: `L → R → V` (또는 `LRN`)
  - **너비 우선 탐색(BFS) 1종**:
    4. **레벨 순회 (Level-Order)**: 최상위 레벨(루트)부터 층별로 좌→우 방문 (**큐(Queue)** 사용)

> 💡 **참고 — 폴더 탐색과 집 방문 비유 (교안 p.27)**  
> 노드를 '집'으로 보면, 노드에 도착한 뒤 곧바로 문을 열고 들어가면 **전위(VLR)**, 왼쪽 마을을 다 둘러보고 돌아와 들어가면 **중위(LVR)**, 왼쪽·오른쪽 마을을 모두 다녀온 마지막에 들어가면 **후위(LRV)**이다. 운영체제 폴더 탐색에서도 현재 폴더를 먼저 확인하고 하위 폴더로 내려가면 전위, 하위 폴더의 파일들을 모두 확인한 뒤 현재 폴더를 처리(삭제·용량 합산)하면 후위 방식이다.

---

## 2. ★ 깊이 우선 순회 3종: 전위 · 중위 · 후위

![이진 트리 깊이 우선 순회(DFS) 3종 비교: 전위 · 중위 · 후위](images/tree-traversal-dfs-overview.svg)

위 그림의 공통 트리(`A` 루트, `B-D-G / E-H`, `C-F`)에 대해 3가지 DFS 순회 코드는 **단 한 줄(`System.out.print`)의 위치만 다르다**.

```java
// 1. 전위 순회 (Preorder: V → L → R) — 출력: A B D G E H C F
public void preorder(Node n) {
    if (n != null) {
        System.out.print(n.getKey() + " "); // V: 현재 노드 방문
        preorder(n.getLeft());              // L: 왼쪽 서브트리 순회
        preorder(n.getRight());             // R: 오른쪽 서브트리 순회
    }
}

// 2. 중위 순회 (Inorder: L → V → R) — 출력: D G B H E A C F
public void inorder(Node n) {
    if (n != null) {
        inorder(n.getLeft());               // L: 왼쪽 서브트리 순회
        System.out.print(n.getKey() + " "); // V: 현재 노드 방문
        inorder(n.getRight());              // R: 오른쪽 서브트리 순회
    }
}

// 3. 후위 순회 (Postorder: L → R → V) — 출력: G D H E B F C A
public void postorder(Node n) {
    if (n != null) {
        postorder(n.getLeft());             // L: 왼쪽 서브트리 순회
        postorder(n.getRight());            // R: 오른쪽 서브트리 순회
        System.out.print(n.getKey() + " "); // V: 현재 노드 방문
    }
}
```

### ① 전위 순회 (Preorder, `V → L → R`) 실행 추적

현재 노드를 도착 즉시 출력하므로 **루트 `A`가 항상 맨 앞**에 출력된다.

| 단계 | 호출 및 수행 내용 (`V → L → R`) | 시스템 스택(대기 작업) | 누적 출력 |
|---|---|---|---|
| 1 | `pre(A)`: **A** 출력 → `pre(B)` 호출 | `pre(C)` | `A` |
| 2 | `pre(B)`: **B** 출력 → `pre(D)` 호출 | `pre(E)` → `pre(C)` | `A B` |
| 3 | `pre(D)`: **D** 출력 → L=`null` → `pre(G)` 호출 | `pre(E)` → `pre(C)` | `A B D` |
| 4 | `pre(G)`: **G** 출력 → L/R=`null` → `D`, `B`로 복귀 | `pre(E)` → `pre(C)` | `A B D G` |
| 5 | `pre(E)`: **E** 출력 → `pre(H)` 호출 | `pre(C)` | `A B D G E` |
| 6 | `pre(H)`: **H** 출력 → L/R=`null` → `E`, `B`, `A`로 복귀 | `pre(C)` | `A B D G E H` |
| 7 | `pre(C)`: **C** 출력 → L=`null` → `pre(F)` 호출 | (비어 있음) | `A B D G E H C` |
| 8 | `pre(F)`: **F** 출력 → L/R=`null` → 전체 종료 | (비어 있음) | **`A B D G E H C F`** |

- **주요 활용**: 계층 구조(디렉토리) 출력, 수식의 전위 표기법(Prefix), 두 트리의 조기 종료 동일성 비교(`isEqual`).

### ② 중위 순회 (Inorder, `L → V → R`) 실행 추적

왼쪽 서브트리를 끝까지 파고들어 더 이상 왼쪽 자식이 없을 때 비로소 출력한다.

| 단계 | 호출 및 수행 내용 (`L → V → R`) | 시스템 스택(대기 작업) | 누적 출력 |
|---|---|---|---|
| 1 | `in(A)` → `in(B)` → `in(D)` (모두 L로 하강) | `V(B),in(E)` → `V(A),in(C)` | - |
| 2 | `in(D)`: L=`null` → **D** 출력 → `in(G)` 호출 | `V(B),in(E)` → `V(A),in(C)` | `D` |
| 3 | `in(G)`: L=`null` → **G** 출력 → R=`null` → `B` 복귀 | `V(B),in(E)` → `V(A),in(C)` | `D G` |
| 4 | `in(B)` 재개: **B** 출력 → `in(E)` → `in(H)` 하강 | `V(E)` → `V(A),in(C)` | `D G B` |
| 5 | `in(H)`: **H** 출력 → `E` 복귀 → **E** 출력 (R=`null`) → `A` 복귀 | `V(A),in(C)` | `D G B H E` |
| 6 | `in(A)` 재개: **A** 출력 → `in(C)` 호출 | (비어 있음) | `D G B H E A` |
| 7 | `in(C)`: L=`null` → **C** 출력 → `in(F)`: **F** 출력 → 종료 | (비어 있음) | **`D G B H E A C F`** |

- **주요 활용**: ★ **이진 탐색 트리(BST)의 오름차순 정렬 출력**, 수식의 중위 표기법(Infix), GUI 트리 가로 좌표 배치(`layout`).

### ③ 후위 순회 (Postorder, `L → R → V`) 실행 추적

양쪽 자식의 방문이 모두 끝나야 부모를 방문하므로 **루트 `A`가 항상 맨 끝**에 출력된다.

| 단계 | 호출 및 수행 내용 (`L → R → V`) | 시스템 스택(대기 작업) | 누적 출력 |
|---|---|---|---|
| 1 | `post(A)` → `post(B)` → `post(D)`(L=`null`) → `post(G)` | `V(D)` → `V(B),post(E)` → `V(A),post(C)` | - |
| 2 | `post(G)`: **G** 출력 → `D` 복귀 → **D** 출력 → `B` 복귀 | `V(B),post(E)` → `V(A),post(C)` | `G D` |
| 3 | `post(B)` R호출: `post(E)` → `post(H)`: **H** 출력 | `V(E)` → `V(B)` → `V(A),post(C)` | `G D H` |
| 4 | `E` 복귀(R=`null`): **E** 출력 → `B` 복귀: **B** 출력 | `V(A),post(C)` | `G D H E B` |
| 5 | `post(A)` R호출: `post(C)`(L=`null`) → `post(F)`: **F** 출력 | `V(C)` → `V(A)` | `G D H E B F` |
| 6 | `C` 복귀: **C** 출력 → `A` 복귀: **A** 출력 → 종료 | (비어 있음) | **`G D H E B F C A`** |

- **주요 활용**: **트리 삭제**(자식 메모리 해제 후 부모 해제), **폴더 용량 계산**(`diskSpace`), 수식의 후위 표기법(Postfix) 평가, `size()` · `height()` · `copy()`(Bottom-up 정보 취합).

### 복잡도 분석 (전위 · 중위 · 후위 공통)

- **시간 복잡도**: $O(N)$ — 모든 노드를 정확히 1회 방문한다.
- **공간 복잡도**: $O(H)$ — 재귀 호출 스택의 최대 깊이가 트리 높이 $H$에 비례한다. 균형 트리이면 $O(\log N)$, 편향 트리이면 최악 $O(N)$이다.

---

## 3. ★ 레벨 순회(Level-Order, BFS)와 수식 트리

![레벨 순회(큐 기반 BFS)와 수식 트리(Expression Tree)](images/tree-traversal-levelorder-and-expr.svg)

### ① 레벨 순회 (Level-Order Traversal)

최상위 레벨(루트)부터 아래층으로 내려가며 각 층의 노드를 **왼쪽에서 오른쪽으로** 방문한다. 앞서 방문한 노드의 자식을 먼저 방문하는 **선입선출(FIFO)** 순서가 필요하므로, 재귀(스택)가 아니라 **큐(Queue)**를 사용해 반복문으로 구현한다.

```java
// 교안 p.35 — 레벨 순회 (Queue 이용)
public void levelorder(Node root) {
    if (root == null) return;               // 빈 트리 방어
    Queue<Node> q = new LinkedList<Node>(); // (과제에서는 직접 구현한 MyQueue 사용!)
    Node t;

    q.add(root);                            // 1. 루트 노드 큐에 삽입
    while (!q.isEmpty()) {
        t = q.remove();                     // 2. 큐의 맨 앞 노드 꺼내기
        System.out.print(t.getKey() + " "); // 3. 노드 방문
        if (t.getLeft() != null)            // 4. 왼쪽 자식 enqueue
            q.add(t.getLeft());
        if (t.getRight() != null)           // 5. 오른쪽 자식 enqueue
            q.add(t.getRight());
    }
}
```

- **큐 동작 추적 (`A B C D E F G H`)**:
  - 초기: `[A]` → `A` 출력, 자식 `B, C` 삽입 → `[B, C]`
  - `B` 출력, 자식 `D, E` 삽입 → `[C, D, E]` → `C` 출력, 자식 `F` 삽입 → `[D, E, F]`
  - `D` 출력, `G` 삽입 → `[E, F, G]` → `E` 출력, `H` 삽입 → `[F, G, H]` → `F, G, H` 차례로 출력 종료.
- **복잡도**:
  - **시간 복잡도**: $O(N)$ (각 노드당 enqueue 1회, dequeue 1회)
  - **공간 복잡도**: $O(W)$ ($W$는 트리의 최대 너비). 완전 이진 트리의 마지막 레벨에는 최대 약 $N/2$개의 노드가 있으므로 최악의 경우 $O(N)$이다.
- ⚠ **과제 주의**: 교안 예제에는 이해를 돕기 위해 `java.util.Queue` / `LinkedList`가 쓰였으나, 과제 구현 시에는 4주차에 직접 구현한 `MyQueue`를 사용해야 한다!

### ② 수식 트리 (Expression Tree)

수식을 이진 트리로 표현하면 **내부 노드에는 연산자(`+`, `-`, `*`, `/`)**, **리프 노드에는 피연산자(숫자 · 변수)**가 배치된다.

위 그림 오른쪽(교안 p.22)의 수식 트리를 3가지 DFS 방식으로 순회하면 정확히 3가지 수식 표기법이 나온다.

| 순회 방식 | 출력 결과 | 대응 표기법 | 특징 |
|---|---|---|---|
| **전위 순회 (VLR)** | `/ * + 3 1 4 + - 9 5 2` | 전위 표기법 (Prefix) | 괄호 불필요 |
| **중위 순회 (LVR)** | `((3 + 1) * 4) / ((9 - 5) + 2)` | 중위 표기법 (Infix) | 연산자 우선순위 보존을 위해 괄호 출력 필요 |
| **후위 순회 (LRV)** | `3 1 + 4 * 9 5 - 2 + /` | 후위 표기법 (Postfix) | 괄호 불필요, **후위 순회로 직접 수식 계산** |

```java
// 후위 순회 기반 수식 트리 평가 (Bottom-up)
public double evaluate(Node<String> n) {
    if (n == null) return 0;
    if (n.getLeft() == null && n.getRight() == null) {
        return Double.parseDouble(n.getKey()); // 리프 노드: 피연산자 반환
    }
    double leftVal  = evaluate(n.getLeft());   // L: 왼쪽 식 계산
    double rightVal = evaluate(n.getRight());  // R: 오른쪽 식 계산
    switch (n.getKey()) {                      // V: 연산자 적용
        case "+": return leftVal + rightVal;
        case "-": return leftVal - rightVal;
        case "*": return leftVal * rightVal;
        case "/": return leftVal / rightVal;
        default:  throw new IllegalArgumentException("Unknown operator: " + n.getKey());
    }
}
```

> 💡 **과제 연계 예고**: 수업(5-1차시)에서 공지되었듯, 중간고사 이후 이전 스택 계산기 과제를 **수식 트리 기반 계산기**로 리팩터링하는 과제가 출제된다. 후위 표기식 토큰을 스택에 쌓아 연산자를 만날 때마다 두 피연산자 서브트리를 `right`, `left`로 묶어 수식 트리를 구축한 뒤, 위 `evaluate()`처럼 재귀 평가하는 구조이다.

---

## 4. ★ 5강 출석퀴즈 풀이 (`Quiz5 Tree Traversal-A`)

교안 p.36 및 5강 출석퀴즈에 출제된 트리와 4종 순회 결과이다.

![5강 출석퀴즈 대상 이진 트리 및 4종 순회 정답](images/quiz5-traversal-tree.svg)

| 문항 | 순회 방식 | 정답 | 단계별 풀이 핵심 |
|---|---|---|---|
| **1번** | **Preorder** (`V→L→R`) | **`A B C E D F H I J`** | 루트 `A` → 왼쪽(`B → C → E`, `D → F`) → 오른쪽(`H → I → J`) |
| **2번** | **Inorder** (`L→V→R`) | **`E C B D F A I H J`** | `C`의 왼쪽 `E` 방문 → `C` → `B` → `D`(왼쪽 없음) → `D`의 오른쪽 `F` → `A` → `I → H → J` |
| **3번** | **Postorder** (`L→R→V`) | **`E C F D B I J H A`** | `C` 서브트리(`E, C`) → `D` 서브트리(`F, D`) → `B` → `H` 서브트리(`I, J, H`) → 루트 `A` |
| **4번** | **Level-Order** (BFS) | **`A B H C D I J E F`** | L1(`A`) → L2(`B, H`) → L3(`C, D, I, J`) → L4(`E, F`) |

> ⚠ **주의 — 출석퀴즈 2번 오답 포인트**  
> 실제 출석퀴즈에서 중위 순회(2번)에 후위 순회 선지(`E C F D B I J H A`)를 선택해 오답이 발생하기 쉽다. 특히 자식이 1개뿐인 노드(`C`의 **왼쪽** 자식 `E`, `D`의 **오른쪽** 자식 `F`)에서 중위 순회(`L→V→R`)는 **`E → C`**와 **`D → F`** 순서로 갈라진다는 점을 반드시 짚고 넘어가야 한다!

---

## 5. ★ 이진 트리의 추가 재귀 연산

![이진 트리 기본 재귀 연산: size, height, isEqual, copy](images/tree-operations-size-height-equal.svg)

### ① 노드 수 계산: `size(Node n)` (후위 순회 기반)

$$S(n) = \begin{cases} 0 & \text{if } n = \text{null} \\ 1 + S(n.\text{left}) + S(n.\text{right}) & \text{otherwise} \end{cases}$$

```java
// 교안 p.39 — n을 루트로 하는 (서브)트리의 총 노드 수
public int size(Node n) {
    if (n == null)
        return 0; // Base Case: 빈 트리
    else
        return 1 + size(n.getLeft()) + size(n.getRight());
}
```

### ② 단말(리프) 노드 수 계산: `countLeaves(Node n)` (보충)

```java
// 리프 노드(좌·우 자식이 모두 null인 노드)의 개수 계산
public int countLeaves(Node n) {
    if (n == null) return 0;
    if (n.getLeft() == null && n.getRight() == null) return 1;
    return countLeaves(n.getLeft()) + countLeaves(n.getRight());
}
```

### ③ 트리 높이 계산: `height(Node n)` (후위 순회 기반)

$$H(n) = \begin{cases} 0 & \text{if } n = \text{null} \\ 1 + \max\big(H(n.\text{left}),\; H(n.\text{right})\big) & \text{otherwise} \end{cases}$$

```java
// 교안 p.40 — n을 루트로 하는 (서브)트리의 높이 (빈 트리 = 0, 루트만 = 1)
public int height(Node n) {
    if (n == null)
        return 0; // Base Case
    else
        return 1 + Math.max(height(n.getLeft()), height(n.getRight()));
}
```

### ④ ★ 두 이진 트리의 동일성 검사: `isEqual(Node n, Node m)` (전위 순회 기반)

두 트리의 **구조**와 **모든 대응 노드의 키 값**이 완전히 일치하는지 검사한다. 다른 점을 발견하는 즉시 탐색을 멈추기 위해 **전위 순회(루트 먼저 비교)**와 `&&` **단락 평가(Short-circuit Evaluation)**를 사용한다.

```java
// 교안 p.41 — 두 이진 트리의 동일성 검사
public static boolean isEqual(Node n, Node m) {
    if (n == null || m == null) // 둘 중 하나라도 null이면
        return n == m;          // 둘 다 null이면 true, 하나만 null이면 false

    if (n.getKey().compareTo(m.getKey()) != 0) // 키 값 불일치 시 즉시 종료
        return false;

    return isEqual(n.getLeft(), m.getLeft()) && // 왼쪽이 false면 오른쪽 호출 생략!
           isEqual(n.getRight(), m.getRight());
}
```

> 💡 **참고 — `if (n == null || m == null) return n == m;` 관용구**  
> 수업에서 교수님이 강조한 실무 관용구이다. `if` 조건에 진입했다는 것은 최소 둘 중 하나가 `null`이라는 뜻이므로, `n == m`은 **둘 다 `null`일 때만 `true`**, 한쪽만 `null`일 때는 `false`를 한 줄로 깔끔하게 반환한다.

### ⑤ 이진 트리 깊은 복사: `copy(Node n)` (후위 순회 기반)

단순 참조 복사(`root2 = root1`)는 두 트리가 같은 노드 객체를 공유하는 얕은 복사(Shallow Copy)가 된다. 완전히 독립된 복제본을 만들려면 자식 서브트리를 먼저 복제한 뒤 새 부모 노드를 생성하는 후위 기반 재귀가 간결하다.

```java
// 이진 트리 깊은 복사 (Deep Copy)
public Node<Key> copy(Node<Key> n) {
    if (n == null) return null;
    Node<Key> leftCopy  = copy(n.getLeft());
    Node<Key> rightCopy = copy(n.getRight());
    return new Node<Key>(n.getKey(), leftCopy, rightCopy);
}
```

### 추가 연산 복잡도 요약

| 연산 | 기반 순회 | 시간 복잡도 | 공간 복잡도 | 핵심 포인트 |
|---|---|---|---|---|
| `size(n)` | 후위 (Bottom-up) | $O(N)$ | $O(H)$ | `1 + size(L) + size(R)` |
| `countLeaves(n)` | 후위 (Bottom-up) | $O(N)$ | $O(H)$ | 좌·우 모두 `null`이면 `1` |
| `height(n)` | 후위 (Bottom-up) | $O(N)$ | $O(H)$ | `1 + Math.max(H(L), H(R))` |
| `isEqual(n, m)` | **전위 (Top-down)** | $O(\min(N, M))$ | $O(\min(H_1, H_2))$ | 불일치 즉시 `false` + 단락 평가 `&&` |
| `copy(n)` | 후위 (Bottom-up) | $O(N)$ | $O(H)$ | 새 `Node` 객체를 재귀적으로 할당 |

---

## 6. 💡 참고: 객체지향 트리 설계와 추가 응용 (Goodrich 교재, 교안 p.78~87)

수업 말미(5-3차시)에 *"관심 있는 학생을 위한 완성도 높은 객체지향 설계 예시"*로 소개된 Goodrich 교재의 핵심 아이디어 요약이다.

1. **`Position<E>` 추상화와 계층 구조**:
   - `Tree<E> extends Iterable<E>` → `AbstractTree<E>` → `BinaryTree<E>` → `AbstractBinaryTree<E>` → `LinkedBinaryTree<E>`.
   - 내부 노드 클래스(`Node<E> implements Position<E>`)는 `element`, `parent`, `left`, `right` 4개 필드를 가지며, 삭제된 노드(defunct node)는 `node.setParent(node)`로 표시해 `validate(p)`에서 잘못된 위치 접근을 차단한다.
2. **스냅샷 기반 `Tree Iterator` (교안 p.82~84)**:
   - `preorder()`, `postorder()`, `inorder()`, `breadthfirst()`가 방문 순서대로 `List<Position<E>> snapshot`을 채워 `Iterable<Position<E>>`로 반환함으로써, 향상된 `for-each` 문으로 트리를 선형 컬렉션처럼 순회할 수 있다.
3. **후위 순회 응용 — 디스크 용량 합산 `diskSpace()` (교안 p.86)**:
   ```java
   public static int diskSpace(Tree<Integer> T, Position<Integer> p) {
       int subtotal = p.getElement();              // 현재 폴더 자체 크기
       for (Position<Integer> c : T.children(p))
           subtotal += diskSpace(T, c);            // 하위 폴더 크기 재귀 합산
       return subtotal;
   }
   ```
4. **중위 순회 응용 — GUI 이진 트리 좌표 배치 `layout()` (교안 p.87)**:
   - 노드 $p$의 화면 좌표 $(x(p), y(p))$를 **`x(p)` = 중위 순회 시 $p$ 이전에 방문한 노드 수**, **`y(p)` = $p$의 깊이(`depth`)**로 지정하면, 모든 간선이 서로 겹치지 않는 깔끔한 이진 트리 시각화가 완성된다!

---

## 핵심 요약

- **전위(VLR) · 중위(LVR) · 후위(LRV)**는 재귀(시스템 스택)를 사용하며 시간 $O(N)$, 공간 $O(H)$이다. 코드에서 `visit` 한 줄의 위치만 바뀐다.
- **레벨 순회(BFS)**는 **큐(Queue)**를 사용하며 시간 $O(N)$, 공간 $O(W)$이다.
- **수식 트리**에서 전위·중위·후위 순회는 각각 Prefix · Infix · Postfix 표기법에 대응하며, 후위 순회로 수식을 평가한다.
- **`size()`, `height()`, `copy()`**는 자식 결과를 취합하는 **후위 기반**, **`isEqual()`**은 다른 점을 발견하자마자 종료하는 **전위 기반**이다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 수식 <code>(A + B) * (C - D)</code>를 수식 트리로 구성했을 때, 전위 순회와 후위 순회 결과는 각각 무엇인가?</summary>

- **정답**:
  - 전위(Prefix): `* + A B - C D`
  - 후위(Postfix): `A B + C D - *`
- **해설**: 루트는 `*`, 왼쪽 서브트리는 `+(A, B)`, 오른쪽 서브트리는 `-(C, D)`이다.

</details>

<details>
<summary><strong>Q2.</strong> <code>isEqual(Node n, Node m)</code>을 후위 순회 방식 대신 전위 순회 방식으로 구현하는 이유는 무엇인가?</summary>

- **정답**: 두 트리의 루트나 상위 노드에서 키 값이 다르거나 구조(`null` 여부)가 다르면 하위 서브트리를 탐색하지 않고 즉시 `false`를 반환(조기 종료)할 수 있기 때문이다.
- **해설**: 후위 순회로 구현하면 루트 값이 이미 다른데도 모든 리프 노드까지 내려갔다 올라온 뒤에야 `false`를 판정하게 되어 불필요한 연산이 발생한다.

</details>

<details>
<summary><strong>Q3.</strong> <code>height(Node n)</code>에서 <code>if (n == null) return 0;</code> 대신 <code>return -1;</code>을 반환하도록 바꾸면 트리 높이의 정의는 어떻게 달라지는가?</summary>

- **정답**: 노드가 1개(루트만) 있는 트리의 높이가 `1`이 아니라 **`0`**(간선 수 기준 높이)으로 계산된다.
- **해설**: 루트 1개일 때 `1 + max(-1, -1) = 0`이 된다. 본 강의(양성봉 · Horowitz)는 노드 수(레벨) 기준이므로 `null → 0`, 루트만 있을 때 `1`을 반환한다.

</details>

---

[🏠 5주차 학습 가이드](README.md) · [5-1](5-1-tree-and-binary-tree.md) · **[📖 5-2](5-2-tree-traversal-and-operations.md)** · [5-3](5-3-threaded-tree-and-forest.md) · [5-4](5-4-disjoint-set-and-reconstruction.md)

[◀ 5-1. 일반 트리 · LCRS · 이진 트리와 표현](5-1-tree-and-binary-tree.md) · 다음: [5-3. 스레드 이진 트리 · 승자/패자 트리 · 포리스트 ▶](5-3-threaded-tree-and-forest.md)
