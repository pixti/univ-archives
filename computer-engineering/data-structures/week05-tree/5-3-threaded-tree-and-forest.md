# 5-3. 스레드 이진 트리 · 승자/패자 트리 · 포리스트

[🏠 5주차 학습 가이드](README.md) · [5-1](5-1-tree-and-binary-tree.md) · [5-2](5-2-tree-traversal-and-operations.md) · **[📖 5-3](5-3-threaded-tree-and-forest.md)** · [5-4](5-4-disjoint-set-and-reconstruction.md)

[◀ 5-2. 이진 트리 순회 · 수식 트리 · 트리 연산](5-2-tree-traversal-and-operations.md) · 다음: [5-4. 상호배타적 집합 · 동치 관계 · 이진 트리 복원 ▶](5-4-disjoint-set-and-reconstruction.md)

---

## 1. 스레드 이진 트리 (Threaded Binary Tree)

### 등장 배경과 `null` 레퍼런스 $N+1$개 증명

전위 · 중위 · 후위 순회는 모두 **시스템 스택(재귀)** 또는 명시적 스택을 사용하므로 트리 높이 $H$에 비례하는 $O(H)$ 추가 메모리가 필요하다. 스택 없이 순회를 구현하는 방법은 크게 두 가지이다.

1. 각 `Node`에 **부모 레퍼런스(`parent`)** 필드를 추가하는 방법.
2. 이미 존재하는 **버려진 `null` 레퍼런스 공간을 재활용**하는 방법 → **스레드 이진 트리(Threaded Binary Tree)**.

> 💡 **참고**: 여기서의 '스레드(Thread)'는 운영체제(OS)의 실행 단위 스레드와 전혀 무관하며, 노드 사이를 순회 순서대로 바느질하듯 꿰어 놓은 **실(Thread)**을 뜻한다. (수업 5-2차시 공지: 스레드 이진 트리는 개념과 원리 중심으로 이해하며, 시험 구현 범위에서는 제외되었다.)

노드가 $N$개인 이진 트리에는 항상 과반수 이상의 링크가 `null`로 비어 있다.

- **총 레퍼런스 필드 수**: 각 노드마다 `left`, `right` 2개씩 $\implies 2N$개
- **실제 부모-자식 연결에 사용된 링크 수**: 루트를 제외한 모든 노드가 부모 링크 1개씩 받음 $\implies N - 1$개
- **비어 있는 `null` 레퍼런스 필드 수**:

$$2N - (N - 1) = \mathbf{N + 1}$$

### 구조와 5필드 메모리 표현

![스레드 이진 트리: 논리 구조와 헤드 노드 메모리 표현](images/threaded-binary-tree.svg)

스레드 이진 트리는 이 $N + 1$개의 `null` 링크에 **중위 순회 기준 선행자(Predecessor)와 후속자(Successor)의 주소**를 저장한다. 링크가 실제 자식인지 스레드인지 구분하기 위해 2개의 `boolean` 태그 필드를 둔다.

| 필드 | 자료형 | 의미 |
|---|---|---|
| `leftThread` | `boolean` | `true`: `left`가 **중위 선행자** 스레드 / `false`: `left`가 실제 **왼쪽 자식** |
| `left` | `ThreadedNode` | 왼쪽 자식 또는 중위 선행자 참조 |
| `key` | `Key` | 노드 데이터 |
| `right` | `ThreadedNode` | 오른쪽 자식 또는 중위 후속자 참조 |
| `rightThread` | `boolean` | `true`: `right`가 **중위 후속자** 스레드 / `false`: `right`가 실제 **오른쪽 자식** |

### 더미 헤드 노드(Dummy Head Node)의 역할

중위 순회에서 **맨 처음 방문하는 노드**(그림 (b)의 `H`)는 선행자가 없고, **맨 마지막 방문 노드**(`G`)는 후속자가 없어 두 링크가 붕 뜨게 된다. 이를 해결하기 위해 트리 맨 위에 **더미 헤드 노드(`head`)**를 둔다.

- `head.left = root` (`head.leftThread = false`) — 빈 트리일 때는 `head.left = head`, `head.leftThread = true`
- `head.right = head` (`head.rightThread = false`) — 자기 자신을 가리킴
- 중위 첫 노드의 `left` 스레드 → `head`, 중위 마지막 노드의 `right` 스레드 → `head`

이렇게 원형으로 닫아 두면 순회 시작과 종료 조건(`curr != head`)이 단 하나의 통일된 루프로 처리된다.

### ★ 중위 후속자 탐색(`insuc`), 스택 없는 순회(`tinorder`), 삽입(`insertRight`)

```java
// 1. 노드 x의 중위 후속자(Inorder Successor) 찾기 — 스택 불필요!
public ThreadedNode insuc(ThreadedNode x) {
    ThreadedNode temp = x.right;
    // right가 스레드(true)이면 temp 자체가 곧바로 중위 후속자!
    if (!x.rightThread) {
        // right가 실제 오른쪽 자식이면, 오른쪽 서브트리에서 가장 왼쪽 노드가 후속자
        while (!temp.leftThread) {
            temp = temp.left;
        }
    }
    return temp;
}

// 2. 더미 헤드 노드 기반 스택 없는 중위 순회 — 시간 O(N), 추가 공간 O(1)
public void tinorder(ThreadedNode head) {
    ThreadedNode temp = head;
    while (true) {
        temp = insuc(temp);
        if (temp == head) break;            // 한 바퀴 돌아 head에 복귀하면 종료
        System.out.print(temp.key + " ");
    }
}
```

#### 오른쪽 자식 삽입: `insertRight(ThreadedNode s, ThreadedNode r)`

기존 노드 `s`의 오른쪽 자식으로 새 노드 `r`을 삽입할 때는 두 가지 경우를 모두 처리해야 한다.

```java
// 노드 s의 오른쪽 자식으로 새 노드 r 삽입 (Horowitz 표준 알고리즘)
public void insertRight(ThreadedNode s, ThreadedNode r) {
    r.right = s.right;
    r.rightThread = s.rightThread;
    r.left = s;                 // r의 중위 선행자는 항상 s
    r.leftThread = true;

    s.right = r;
    s.rightThread = false;      // 이제 s의 right는 실제 자식 r

    // Case 2: s에게 원래 오른쪽 자식(서브트리)이 있었던 경우
    if (!r.rightThread) {
        // r의 오른쪽 서브트리에서 중위 첫 노드의 왼쪽 스레드가 원래 s를 가리키고 있었음 → r로 갱신!
        ThreadedNode temp = insuc(r);
        temp.left = r;
    }
}
```

### 장단점과 복잡도

- **장점**: 재귀 호출 오버헤드와 스택 메모리($O(H)$) 없이 **시간 $O(N)$, 추가 공간 $O(1)$**로 빠르게 중위 순회를 수행할 수 있다.
- **단점**: 노드마다 `boolean` 태그 2개가 추가되며, 삽입·삭제가 빈번한 동적 환경에서는 스레드 포인터 갱신이 복잡하여 유지 비용이 크다.

---

## 2. 토너먼트 트리 응용: 승자 트리 vs 패자 트리

여러 개의 이미 정렬된 데이터 묶음(**런, Run**)을 하나로 합병($k$-way Merge)할 때, 매번 $k$개의 선두 원소를 전부 비교하면 1개를 뽑는 데 $k - 1$번의 비교가 필요하다. 스포츠 토너먼트처럼 완전 이진 트리를 구성하면 비교 횟수를 **$\log_2 k$번**으로 획기적으로 줄일 수 있다.

> 💡 **수업 비유 (5-2차시)**: 서울시·경기도·대구·경북 등 $k$개 교육청에서 각각 성적순으로 정렬된 학생 명단이 올라올 때, 전국 통합 석차를 매기는 상황이다. 1등(최솟값)을 뽑아낸 뒤 그 교육청의 다음 학생이 올라오면, 나머지 모든 교육청과 다시 비교할 필요 없이 **토너먼트 대진표의 자기 경로($\log_2 k$단계)만 재경기**하면 된다.

![승자 트리(Winner Tree) vs 패자 트리(Loser Tree)](images/winner-and-loser-tree.svg)

### ① 승자 트리 (Winner Tree)

- **구조**: 완전 이진 트리(1-based 배열 표현). 리프 노드에 $k$개 런의 현재 첫 번째 원소를 배치하고, 각 내부 노드에는 두 자식 중 **승자(최솟값)**를 기록한다. 따라서 루트(`arr[1]`)가 전체 최솟값이다.
- **재구성(Reconstruction)**: 루트의 승자(`6`, run 4)가 출력되면 run 4의 다음 원소(`15`)를 리프에 넣고, **해당 리프에서 루트까지의 경로**를 따라 올라가며 **형제 노드**와 비교해 승자를 갱신한다(`15 vs 20 → 15`, `15 vs 9 → 9`, `9 vs 8 → 8`).
- **한계**: 재구성 시 매 층마다 자신의 **형제 노드**(이전 경기에서 졌던 패자)의 인덱스를 계산(짝수면 `+1`, 홀수면 `-1`)해 메모리에 추가 접근해야 하며, 최종 승자(`6`)가 경로상에 중복 저장된다.

### ② 패자 트리 (Loser Tree)

승자 트리의 형제 노드 참조 문제를 발상의 전환으로 개선한 구조이다.

- **구조**: 각 내부 노드에 경기의 승자가 아니라 **패자(더 큰 값)**를 남겨 두고, 승자는 임시 변수에 담아 위로 올라가며 다음 경기를 치른다. 최종 승자는 1-based 배열에서 어차피 비어 있던 **`arr[0]`(노드 0)**에 저장한다!
- **재구성**: 리프에 새 원소(`15`)가 들어오면 형제 노드를 볼 필요 없이 **오직 부모 노드(`arr[i / 2]`)에 저장된 패자와만 비교**하며 올라간다. 더 큰 쪽(패자)을 부모 자리에 남겨 두고, 더 작은 쪽(승자)을 들고 계속 루트 위로 올라가 최종 승자를 `arr[0]`에 기록한다.

### 승자 트리 vs 패자 트리 비교

| 비교 항목 | 승자 트리 (Winner Tree) | 패자 트리 (Loser Tree) |
|---|---|---|
| **내부 노드 저장값** | 해당 경기의 **승자** | 해당 경기의 **패자** |
| **전체 최종 승자 위치** | 루트 노드 (`arr[1]`) | 별도 최상단 노드 0 (`arr[0]`) |
| **재구성 시 비교 대상** | **형제 노드** (`i+1` 또는 `i-1`) | **부모 노드** (`i / 2`) — 형제 접근 불필요 |
| **초기 구성 / 재구성 / $n$개 합병** | $O(k)$ / $O(\log_2 k)$ / $O(n \log_2 k)$ | $O(k)$ / $O(\log_2 k)$ / $O(n \log_2 k)$ (상수 계수·캐시 지역성 우수) |

---

## 3. 포리스트(Forest)와 이진 트리 상호 변환

### 포리스트의 정의

**포리스트(Forest)**는 $n(\ge 0)$개의 **서로 분리된(Disjoint) 트리들의 집합**이다.

- 하나의 일반 트리에서 **루트 노드를 제거**하면 그 자식들이 각각 루트가 되는 **포리스트**가 생성된다.
- 반대로 포리스트의 모든 트리 루트 위에 **새로운 루트 하나를 추가**해 연결하면 **단일 트리**가 된다.

### 포리스트 ↔ 이진 트리 1:1 변환

![포리스트(Forest)와 이진 트리(Binary Tree)의 1:1 상호 변환](images/forest-to-binary-tree.svg)

[5-1. LCRS 변환](5-1-tree-and-binary-tree.md)에서 단일 일반 트리를 이진 트리로 바꾸면 **루트의 오른쪽 링크(`rightChild`)가 항상 비어 있다**는 점에 착안한다. 포리스트를 구성하는 여러 트리의 루트들을 서로 형제 관계로 간주해 `rightChild`로 연쇄 연결하면, **포리스트 전체를 단 하나의 이진 트리**로 표현할 수 있다.

#### 재귀적 정의 (교안 p.54)

$T_1, T_2, \dots, T_n$으로 구성된 포리스트에 대응하는 이진 트리 $B(T_1, T_2, \dots, T_n)$은 다음과 같다.

$$B(T_1, T_2, \dots, T_n) = \begin{cases} \text{null} & \text{if } n = 0 \\ \text{Root}(B) = \text{Root}(T_1) \\ \text{LeftChild}(B) = B(T_{11}, T_{12}, \dots, T_{1m}) & (T_{1i}\text{는 } T_1\text{ 루트의 서브트리}) \\ \text{RightChild}(B) = B(T_2, \dots, T_n) \end{cases}$$

#### 변환 · 역변환 절차

- **포리스트 → 이진 트리**:
  1. 포리스트의 각 트리 $T_1, T_2, \dots, T_n$을 LCRS 규칙으로 개별 이진 트리로 변환한다.
  2. 변환된 이진 트리들의 루트를 $T_1 \rightarrow T_2 \rightarrow \dots \rightarrow T_n$ 순으로 `rightChild` 링크로 연결한다.
  - 위 그림 예시: `A`의 왼쪽은 첫 자식 `B` (`B → C → D`는 오른쪽 형제 체인), `A`의 오른쪽은 다음 트리 루트 `E`, `E`의 왼쪽은 `F`, `E`의 오른쪽은 다음 트리 루트 `G`, `G`의 왼쪽은 `H` (`H → I`는 오른쪽 형제).
- **이진 트리 → 포리스트 (역변환)**:
  1. 루트(`A`)부터 오른쪽 자식(`rightChild`)을 따라가는 최상위 체인(`A → E → G`)의 간선을 모두 끊어 각 트리의 루트로 분리한다.
  2. 분리된 각 이진 트리에서 왼쪽 간선은 '첫 자식', 오른쪽 간선은 '형제'로 해석해 원래의 일반 트리로 복원한다.
- **복잡도**: 모든 노드의 링크를 한 번씩 재설정하므로 **시간 $O(N)$**, 재귀 구현 시 **공간 $O(H)$**이다.

---

## 핵심 요약

- **스레드 이진 트리**는 $N$개 노드 이진 트리의 빈 `null` 링크 **$N+1$개**를 중위 선행자/후속자 스레드로 재활용하고 더미 헤드 노드를 두어, 스택 없이 **시간 $O(N)$, 공간 $O(1)$**로 중위 순회를 수행한다.
- **승자 트리**와 **패자 트리**는 $k$개의 정렬된 런을 $O(n \log_2 k)$에 합병하는 완전 이진 트리이다. **패자 트리**는 내부 노드에 패자를, `arr[0]`에 전체 승자를 저장해 형제 노드 접근 없이 부모(`i/2`)와만 비교하므로 더 효율적이다.
- **포리스트**는 LCRS 변환 후 각 트리의 루트를 `rightChild`로 연결함으로써 단일 이진 트리와 **1:1 상호 변환**이 가능하다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 노드가 15개인 이진 트리를 중위 스레드 이진 트리(더미 헤드 노드 제외 순수 노드 기준)로 구성하면, 실제 부모-자식 링크 수와 스레드로 전환되는 <code>null</code> 링크 수는 각각 몇 개인가?</summary>

- **정답**: 부모-자식 링크 **14개**, 스레드(`null` 링크 재활용) **16개**
- **해설**: 전체 링크 $2N = 30$개 중 부모-자식 연결은 $N - 1 = 14$개, `null` 링크는 $N + 1 = 16$개이다.

</details>

<details>
<summary><strong>Q2.</strong> 패자 트리(Loser Tree)가 승자 트리(Winner Tree)보다 재구성 시 유리한 이유를 배열 인덱스 접근 관점에서 설명하시오.</summary>

- **정답**: 승자 트리는 재구성 시 매 층마다 자신의 형제 노드(`i+1` 또는 `i-1`)와 비교한 뒤 부모(`i/2`)에 기록해야 하지만, 패자 트리는 이전 경기의 패자가 이미 부모 노드(`i/2`)에 저장되어 있으므로 형제 노드에 접근할 필요 없이 오직 부모 노드와만 비교하며 루트까지 올라갈 수 있다.

</details>

<details>
<summary><strong>Q3.</strong> 임의의 이진 트리 <code>B</code>에서 루트 노드를 시작으로 오른쪽 자식 링크(<code>rightChild</code>)만 계속 따라갔더니 루트를 포함해 총 4개의 노드를 만났다. 이 이진 트리 <code>B</code>를 포리스트로 역변환하면 몇 개의 트리가 생성되는가?</summary>

- **정답**: **4개**
- **해설**: 포리스트 → 이진 트리 변환에서 각 트리의 루트들이 최상위 `rightChild` 체인으로 연쇄 연결되므로, 루트부터 `rightChild`를 따라 만나는 노드의 개수가 곧 포리스트에 포함된 트리의 개수이다.

</details>

---

[🏠 5주차 학습 가이드](README.md) · [5-1](5-1-tree-and-binary-tree.md) · [5-2](5-2-tree-traversal-and-operations.md) · **[📖 5-3](5-3-threaded-tree-and-forest.md)** · [5-4](5-4-disjoint-set-and-reconstruction.md)

[◀ 5-2. 이진 트리 순회 · 수식 트리 · 트리 연산](5-2-tree-traversal-and-operations.md) · 다음: [5-4. 상호배타적 집합 · 동치 관계 · 이진 트리 복원 ▶](5-4-disjoint-set-and-reconstruction.md)
