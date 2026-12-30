# 4-1. 스택의 개념 · 배열 스택 · 연결 스택

[🏠 4-1주차 학습 가이드](README.md) · **[📖 4-1](4-1-stack-basics.md)** · [4-2](4-2-inheritance-vs-composition.md) · [4-3](4-3-expression-notation.md) · [4-4](4-4-maze-problem.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-1주차 학습 가이드](README.md) · 다음: [4-2. 상속(IS-A) vs 포함(HAS-A) · 괄호 검사 · 시스템 스택 ▶](4-2-inheritance-vs-composition.md)

---

## 1. 스택(Stack)의 개념과 LIFO 원칙

- **정의**: **한쪽 끝(`top`)에서만** 원소를 삽입(`push`)하거나 삭제(`pop`)하는 선형 자료구조이다.
- **후입 선출 (LIFO, Last-In First-Out / FILO, First-In Last-Out)**: 가장 나중에 들어온 데이터가 가장 먼저 나가는 규칙을 따른다.
  - 리스트에서는 중간 삽입 · 삭제를 뜻하는 `insert`/`delete` 용어를 쓰지만, 스택에서는 **끝에서만 밀어 넣고 빼므로 `push`/`pop` 용어를 고정**해서 사용한다.
  - 가장 최근에 삽입되어 맨 위에 위치한 원소를 가리키는 이름도 **`top`**으로 고정한다.
- **일상 속 스택의 예**: 컵 디스펜서, 프링글스 통, 식당의 쌓인 식판(가장 최근에 올려둔 맨 위 식판을 먼저 꺼낸다).

### 전산 분야에서의 활용

| 분류 | 활용 예시 | 스택이 필요한 이유 |
|---|---|---|
| **직접 활용** | 키보드 백스페이스(`←`) | 한 문자를 읽어 `←`가 아니면 `push`, `←`이면 가장 최근에 입력한 문자를 `pop`<br>예) `abcd←←efgh←←←ij←km←` → 결과: **`abeik`** |
| **직접 활용** | 문서 편집기 실행 취소(`Ctrl+Z`, Undo) | 중간 작업만 골라 취소할 수 없고, 가장 최근 작업부터 역순으로 취소 |
| **직접 활용** | 웹 브라우저 방문 기록(뒤로 가기) | 가장 최근에 방문한 페이지부터 역순으로 복귀 |
| **직접 활용** | 함수 호출 체인 (시스템 스택 / JVM Method Stack) | `main() → A() → B() → C()` 순으로 호출하면 가장 나중에 호출된 `C()`가 가장 먼저 종료·반환 |
| **알고리즘 응용** | 컴파일러 괄호 짝 맞추기, 회문(Palindrome) 검사, 중위→후위 수식 변환 및 후위 수식 계산, 미로 찾기(백트래킹), 트리 순회(Tree Traversal), 그래프 DFS(깊이 우선 탐색) | 최근 분기점 · 연산자 · 피연산자 상태를 임시 보관했다가 역순으로 복원 |

---

## 2. ADT 스택 (Abstract Data Type)

스택은 내부 구현이 배열이든 연결 리스트이든 **LIFO 규칙만 만족하면 동일한 스택**이다. 사용자는 오직 공개 인터페이스(`StackInterface<E>`)만으로 스택을 사용한다.

```java
public interface StackInterface<E> {
    public void push(E newItem); // 맨 위에 원소 x 삽입
    public E pop();              // 맨 위 원소를 삭제하면서 반환 (구현에 따라 void로 두기도 함)
    public E top();              // 맨 위 원소를 삭제하지 않고 조회 (peek)
    public boolean isEmpty();    // 스택이 비어 있는지 확인
    public void popAll();        // 스택의 모든 원소를 비움
}
```

> ★ **스택은 검색(`search`) 연산을 설계하지 않는다**: 유일하게 접근 가능한 원소는 **가장 최근에 삽입한 `top` 원소**뿐이다. 중간 원소를 검색하거나 끼워 넣어야 한다면 스택이 아니라 리스트나 트리 · 해시 테이블을 써야 한다.

![스택 LIFO 원리와 배열 스택 · 연결 스택 구조](images/stack-lifo-array-linked.svg)

---

## 3. 배열을 이용한 스택 (`ArrayStack`)

스택은 중간 원소의 삽입 · 삭제가 전혀 없고 **배열의 맨 끝에서만** 원소가 늘어나거나 줄어들기 때문에 배열과 궁합이 매우 좋다.

### 핵심 필드와 `topIndex` 규약

- `private E[] stack`: 원소를 저장하는 제네릭 배열. 자바에서는 `new E[n]`이 문법 오류이므로 `(E[]) new Object[n]`으로 생성한다.
- `private int topIndex`: 현재 `top` 원소가 저장된 인덱스.
- `private static final int DEFAULT_CAPACITY = 64`: 초기 크기를 지정하지 않았을 때 사용하는 공유 상수.
  - 💡 **수업 강조 (`private` / `static final`)**: 모든 멤버 변수는 반드시 **`private`**으로 선언해야 한다. 변경되지 않는 기본 용량 상수는 인스턴스마다 중복 저장할 필요가 없으므로 `static final`과 `UPPER_SNAKE_CASE`로 선언한다. 반면 크기나 데이터 배열처럼 객체마다 달라질 수 있는 필드에 `static`이나 불필요한 `final`을 남용하면 안 된다.

| `topIndex` 초기값 규약 | 빈 스택 판별 | `push(x)` | `pop()` | 특징 |
|---|---|---|---|---|
| **`topIndex = -1`** (교재 표준) | `topIndex < 0` *(또는 `== -1`)* | `stack[++topIndex] = x` | `stack[topIndex--]` | `topIndex`가 마지막 원소의 실제 위치를 가리킴 (원소 수 = `topIndex + 1`) |
| **`topIndex = 0`** (대안) | `topIndex == 0` | `stack[topIndex++] = x` | `stack[--topIndex]` | `topIndex`가 다음에 들어갈 빈 칸을 가리킴 (원소 수 = `topIndex`) |

> 💡 **참고 — `topIndex < 0` vs `topIndex == -1`**: 수업에서 강조했듯이 단일 값 비교(`== -1`)보다 범위 비교(`< 0`)가 예외 상황에 안전하고 선호된다. 또한 어떤 규약을 택하든 클래스 내부에서 일관되게 구현하기만 하면 외부 사용자는 차이를 전혀 느끼지 못한다(캡슐화).

### 배열 스택의 연산과 자바 구현

```java
public class ArrayStack<E> implements StackInterface<E> {
    private E[] stack;
    private int topIndex;
    private static final int DEFAULT_CAPACITY = 64;

    public ArrayStack(int n) {
        stack = (E[]) new Object[n];
        topIndex = -1;
    }

    public ArrayStack() {
        this(DEFAULT_CAPACITY);
    }

    public void push(E newItem) {
        if (isFull()) { /* 에러 처리 또는 2배 resize() */ }
        else stack[++topIndex] = newItem;
    }

    public E pop() {
        if (isEmpty()) { /* 에러 처리 (null 또는 예외) */ return null; }
        else {
            E topItem = stack[topIndex];
            stack[topIndex--] = null; // GC를 돕기 위한 참조 해제 (Goodrich 권장)
            return topItem;
        }
    }

    public E top() {
        if (isEmpty()) { return null; }
        else return stack[topIndex];
    }

    public boolean isEmpty() {
        return (topIndex < 0);
    }

    private boolean isFull() {
        return (topIndex == stack.length - 1);
    }

    public void popAll() {
        stack = (E[]) new Object[stack.length];
        topIndex = -1;
    }
}
```

> ⚠ **주의 — 교안 p.9 그림 6-12 오타**: `그림 6-12 배열 스택에서 원소를 삭제하는 예`의 빨간 화살표에 `push()`라고 적혀 있으나 **`pop()`**의 오타이다.

### ★ `popAll()`과 자바 가비지 컬렉션(GC) 메모리 누수

- ❌ **인덱스만 초기화 (`topIndex = -1;`)**: 논리적으로는 빈 스택처럼 동작하지만, 배열 슬롯들이 여전히 힙(Heap)의 `E` 객체 참조를 붙잡고 있다. 새 원소로 덮어쓰기 전까지 GC가 객체를 회수하지 못해 메모리 점유율이 높아지는 **메모리 누수(Memory Leak / Loitering)**가 발생한다.
- ✅ **새 배열 할당 (`stack = (E[]) new Object[stack.length]; topIndex = -1;`)**: 기존 배열에 대한 참조를 끊어 기존 배열과 모든 `E` 객체가 즉시 GC 수거 대상이 된다. 같은 이유로 Goodrich 교재는 `pop()`에서도 `data[t] = null; t--;`로 참조를 끊어 준다.

---

## 4. 연결 리스트를 이용한 스택 (`LinkedStack`)

배열의 고정 크기 한계(포화 상태 `isFull`)를 없애기 위해 단순 연결 리스트의 노드(`Node<E>`)로 스택을 구현한다.

### ★ 왜 `topNode`는 반드시 리스트의 맨 앞(`Head`)이어야 하는가

- ✅ **`topNode = Head` (권장)**: 단순 연결 리스트의 맨 앞 삽입(`addFirst`)과 맨 앞 삭제(`removeFirst`)는 포인터 변경만으로 항상 **$O(1)$**이다. `tail` 포인터도 필요 없다.
- ❌ **`topNode = Tail` (비권장)**: 맨 뒤 삽입은 `tail`로 $O(1)$이지만, `pop()` 시 `tail`의 **직전 노드**를 찾으려면 `head`부터 끝까지 순회해야 하므로 **$O(N)$**이 걸린다.

### 핵심 연산 구현 (`push` · `pop` · `popAll`)

```java
public class LinkedStack<E> implements StackInterface<E> {
    private Node<E> topNode;

    public LinkedStack() {
        topNode = null; // 스택은 단순하여 dummy node를 잘 쓰지 않음
    }

    public void push(E newItem) {
        topNode = new Node<>(newItem, topNode);
    }

    public E pop() {
        if (isEmpty()) { return null; }
        Node<E> temp = topNode;
        topNode = topNode.next;
        return temp.item;
    }

    public E top() {
        if (isEmpty()) { return null; }
        return topNode.item;
    }

    public boolean isEmpty() {
        return (topNode == null);
    }

    public void popAll() {
        topNode = null; // 참조가 끊긴 모든 노드는 GC가 연쇄 회수
    }
}
```

> 💡 **참고 — `topNode = new Node<>(newItem, topNode);`가 재귀처럼 보이는 이유**: 대입 연산자(`=`)는 우선순위가 가장 낮아 **우변이 완전히 먼저 실행**된다. 기존 `topNode` 주소를 새 노드의 `next`로 넘겨 노드를 생성한 뒤, 그 새 노드의 주소를 `topNode`에 덮어쓴다.

- **ADT 설계의 힘**: `ArrayStack<E>`과 `LinkedStack<E>`은 내부 구조가 완전히 다르지만 동일한 `StackInterface<E>`를 구현하므로, **사용자 코드(`sample.push(300); sample.pop();`)는 단 한 줄도 바뀌지 않는다.** 또한 제네릭 `<E>` 덕분에 `Integer`에서 `String`으로 타입만 바꿔 즉시 재사용할 수 있다.

---

## 5. 배열 스택 vs 연결 스택 수행시간 및 비교

| 항목 | 배열 스택 (`ArrayStack`) | 연결 스택 (`LinkedStack`) |
|---|---|---|
| **`push` / `pop` / `top`** | **$O(1)$** *(리사이징 발생 시 최악 $O(N)$, **상각 평균 $O(1)$**)* | **$O(1)$** *(항상 일정)* |
| **탐색 / 중간 접근** | $O(N)$ *(스택의 용도가 아님)* | $O(N)$ *(스택의 용도가 아님)* |
| **크기 제한** | 고정 크기 → 2배 `resize()` 필요 | 동적 할당 → 메모리 한도 내 무제한 |
| **메모리 특성** | 연속 메모리(캐시 효율 우수), 미사용 여분 공간 존재 | 노드마다 `next` 참조 공간 추가 필요 |
| **실전 선택** | 끝에서만 입출력하므로 **보통 배열 스택을 가장 많이 사용** | 최대 크기를 예측하기 어렵고 리사이징 지연이 없어야 할 때 |

> 💡 **상각 분석(Amortized Analysis) 직관**: 배열이 가득 찼을 때 2배 크기로 복사하는 비용은 $O(N)$이지만 아주 가끔 발생한다. 이 복사 비용을 그사이에 수행된 $N$번의 `push` 연산에 1씩 나누어 부담시키면 각 연산의 평균 수행시간은 여전히 **$O(1)$**이다.

---

## 6. 4강 출석퀴즈 (1/2)

> **Q1.** 정수형 stack에 `push 3 → push 8 → push 7`을 순서대로 진행한 뒤, `pop`을 하면 얻어지는 원소는?
> - **정답**: **`7`**
> - **해설**: 스택은 후입선출(LIFO)이므로 가장 마지막에 삽입된 `7`이 `top`에 위치하여 가장 먼저 꺼내진다.

---

## 핵심 요약

- 스택은 한쪽 끝(`top`)에서만 `push` · `pop`이 일어나는 **LIFO** 선형 자료구조이며, 중간 탐색을 지원하지 않는다.
- `ArrayStack`은 `topIndex = -1`로 시작해 `++topIndex` / `topIndex--`로 $O(1)$ 동작하며, `popAll()` 시 새 배열 할당(또는 `pop()` 시 `null` 대입)으로 GC 메모리 누수를 막는다.
- `LinkedStack`은 **Head를 `topNode`로 삼아야** `push` · `pop` 모두 $O(1)$이 되며, `popAll()`은 `topNode = null` 한 줄로 완료된다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 빈 스택에 <code>push(15) → push(20) → push(30) → push(10) → pop() → push(7) → push(3) → top() → pop()</code>을 순서대로 실행했을 때, 최종 스택의 <code>top</code> 원소와 남은 원소 개수는?</summary>

- **정답**: `top` = **`7`**, 남은 원소 개수 = **4개** (아래부터 `15, 20, 30, 7`)
- **해설**: `10`이 첫 번째 `pop()`에서 제거되고, `7, 3`이 쌓인 뒤 `top()`은 `3`을 읽기만 하고 제거하지 않으며, 마지막 `pop()`에서 `3`이 제거되어 `7`이 `top`이 된다.

</details>

<details>
<summary><strong>Q2.</strong> 단방향 연결 리스트로 스택을 구현할 때, 리스트의 맨 뒤(<code>tail</code>)를 <code>top</code>으로 삼으면 어떤 문제가 발생하는가?</summary>

- **정답**: `pop()` 연산의 시간 복잡도가 $O(1)$에서 **$O(N)$**으로 악화된다.
- **해설**: `tail` 노드를 삭제한 뒤 `tail`을 직전 노드로 옮겨야 하는데, 단방향 연결 리스트에는 `prev` 참조가 없어 `head`부터 끝까지 매번 순회해야 한다. 따라서 반드시 `head`를 `topNode`로 사용해야 한다.

</details>

<details>
<summary><strong>Q3.</strong> <code>ArrayStack</code>에서 <code>popAll()</code>을 단순히 <code>topIndex = -1;</code>로만 구현했을 때 생길 수 있는 문제점은?</summary>

- **정답**: 기존 배열이 여전히 `E` 객체들의 참조를 붙잡고 있어 가비지 컬렉터(GC)가 메모리를 회수하지 못하는 **메모리 누수(Loitering)**가 발생한다.
- **해설**: `stack = (E[]) new Object[stack.length]; topIndex = -1;`로 새 배열을 할당하면 기존 배열과 객체들의 참조가 모두 끊겨 GC 회수 대상이 된다.

</details>

---

[🏠 4-1주차 학습 가이드](README.md) · **[📖 4-1](4-1-stack-basics.md)** · [4-2](4-2-inheritance-vs-composition.md) · [4-3](4-3-expression-notation.md) · [4-4](4-4-maze-problem.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-1주차 학습 가이드](README.md) · 다음: [4-2. 상속(IS-A) vs 포함(HAS-A) · 괄호 검사 · 시스템 스택 ▶](4-2-inheritance-vs-composition.md)
