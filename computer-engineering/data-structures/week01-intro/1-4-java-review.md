# 1-4. 자료구조를 위한 자바 복습

[🏠 1주차 학습 가이드](README.md) · [1-1](1-1-data-structures-and-adt.md) · [1-2](1-2-recursion-and-induction.md) · [1-3](1-3-algorithm-performance.md) · **[📖 1-4](1-4-java-review.md)** · [📮 과제 1](../assignments/hw1-basics/README.md)

[◀ 1-3. 알고리즘의 성능 분석](1-3-algorithm-performance.md) · 다음: [📮 과제 1: Basics 풀이 · 피드백 분석 ▶](../assignments/hw1-basics/README.md)

---

## 1. 클래스: ADT 선언과 Entity 설계 원칙

자료구조에서 하나의 ADT는 자바의 **클래스**(필드 · 생성자 · 메소드)로 구현된다.

![클래스의 전형적 구조](images/java-class-structure.svg)

### ★ 과제 감점 방지 핵심 원칙 3가지

1. **모든 멤버 변수(필드)는 반드시 `private`으로 선언**
   - 정보은닉(Information Hiding)의 가장 기본 원칙이다. 필드를 `default`나 특히 `public`으로 열어두면 과제 채점에서 **큰 감점** 대상이 된다. 외부 접근이 필요하면 getter / setter를 통해 통제한다.
2. **Entity-Control-Boundary (ECB) 구분에서 Entity 클래스는 반드시 데이터 멤버를 보유**
   - 데이터를 표현하는 Entity 클래스(`Heap`, `MyMatrix`, `ArrayList` 등)는 반드시 자신의 상태를 저장하는 데이터 멤버를 가져야 한다.
3. **저장된 원소 개수(`numItems`)를 별도 필드로 유지 (Memory-Time Trade-off)**
   ```java
   public class Sample {
       private int[] A;
       private int numItems;   // 실제 저장된 원소 개수

       public Sample(int n) {
           A = new int[n];
           numItems = 0;
       }
       public void insert(int newItem) { /* ... */ }
       public int delete() { /* ... */ }
       private void percolate(int i) { /* ... */ }
   }
   ```
   - 배열은 생성 시 최대 크기로 할당하지만, 실제 들어 있는 원소는 그 일부일 수 있다(`A.length` ≠ 실제 원소 수).
   - `int` 변수 하나(`4바이트`)만 더 써서 `numItems`를 관리하면 현재 크기 조회 · 맨 뒤 삽입을 $O(1)$에 처리할 수 있어 **Memory-Time Trade-off에서 훨씬 유리**하다.

---

## 2. 상수(`final`)와 제어문 (`if - else if - else`) — ★ 주요 감점 요소

### ① 배열 크기 등은 반드시 `final int` 상수로 선언

```java
// ✅ 좋은 예: 의미 있는 상수 이름 + 한 곳만 수정하면 전체 반영
final int DEFAULT_CAPACITY = 1000;
final float PI = 3.14159f;
```

- 배열 크기 `5`, `10` 같은 **매직 넘버(Magic Number)**를 코드 곳곳에 직접 적으면, 크기를 `5`에서 `100`으로 바꿀 때 모든 위치를 찾아 고쳐야 하므로 버그가 생기고 가독성이 떨어진다.
- `final int` 상수(관례상 `UPPER_SNAKE_CASE`)로 선언해 두면 **선언부 한 줄만 수정**해도 전체 코드에 자동 반영된다.

### ② 제어문: `if - else if - else` 올바른 사용

```java
// ✅ 상호 배타적인 조건은 반드시 if - else if - else로 연결
if (i < N) {
    System.out.println("i < " + N);
} else if (i < K) {
    System.out.println(N + " <= i < " + K);
    ...
} else {
    System.out.println(K + " <= i");
}
```

- ⚠ **`if - else if`가 가능한 상호 배타적 조건을 `if - if`로 나열하면 절대 안 된다** (앞 조건이 참이어도 뒤의 `if` 조건을 불필요하게 전부 재검사해 속도가 느려지고 논리 의도도 흐려진다).
- **중요하거나 발생 빈도가 높은 조건을 위쪽에** 배치해 불필요한 분기 평가를 줄인다.
- IDE가 잡아 주는 **들여쓰기**를 임의로 깨뜨리지 않는다.

---

## 3. 메소드 인자 전달: 복사 호출(Call by Value)과 배열 참조

![자바 함수에 배열과 기본형을 넘길 때의 메모리 동작](images/java-array-call-by-value.svg)

```java
int[] A = new int[10];
A[5] = 7;
int k = 5;
sampleAccess(A, k);

void sampleAccess(int[] B, int n) {
    B[n] = 8;
    // Q. 여기에 n = 99; 가 들어가면 호출자의 k는 바뀔까?
}
```

- 자바의 인자 전달은 **기본형 · 참조형 모두 값 복사(Call by Value)**이다.
- **배열 `A`를 넘길 때**: 힙(Heap)에 있는 `int` 10칸(40바이트)을 통째로 복사하면 매우 느리다. 대신 `A`가 들고 있는 **힙 배열의 시작 주소(`id_23`) 값만 복사**되어 `B`로 전달된다.
  - 따라서 `A`와 `B`는 **같은 힙 배열을 공유**하게 되므로 `B[n] = 8;`을 실행하면 호출자의 `A[5]` 값도 `8`로 바뀐다.
- **기본형 `k`를 넘길 때**: 정수 값 `5` 자체가 `n`에 복사된다.
  - 따라서 메소드 안에서 **`n = 99;`를 실행해도 호출자의 `k`는 여전히 `5`로 바뀌지 않는다.**

---

## 4. 상속 (Inheritance)과 인터페이스 (Interface)

### 상속 (`extends`)

기존 부모 클래스의 필드와 메소드를 물려받아 새 클래스를 정의한다(`is-a` 관계).

```java
// 그림 4-11 상속을 사용한 스택 구현 (LinkedList의 기능을 물려받음)
public class InheritedStack<E> extends LinkedList<E> {
    private boolean warning;

    public InheritedStack() {
        super();
        warning = false;   // ⚠ 교안 원본(그림 4-11)에 'waring' 오타 있음 → warning이 맞음
    }

    public E pop() {
        E x = get(0);
        remove(0);
        return x;
    }

    public E top() {
        return get(0);
    }

    public void popAll() {
        clear();
    }
}
```

### 인터페이스 (`interface` / `implements`)

- 구현 세부 사항 없이 **외부에 제공할 연산의 규약(ADT 명세)**만 정의한다.
- 자바에서 클래스 상속(`extends`)은 단일 상속만 가능하지만, 인터페이스는 **`implements A, B`처럼 다중 구현**이 가능하다.

```java
public interface A {
    public void insert(String x);
    public Object search(String x);
    public void remove(String x);
}

// (a) 인터페이스 A만 따르는 경우
public class BST implements A { /* ... */ }

// (b) 인터페이스 A와 B를 모두 따르는 경우
public class BST implements A, B { /* ... */ }
```

- **ADT 설계의 장점**: 같은 `ListInterface`를 배열(`ArrayList`)로 구현할 수도, 연결 리스트(`LinkedList`)로 구현할 수도, 트리(`BST`)로 구현할 수도 있으며, 사용자 코드는 인터페이스에 의존하므로 내부 구현을 교체해도 영향을 받지 않는다.

---

## 5. 대소 비교를 위한 인터페이스: `Comparable`

정수(`int`)는 `<`, `>`로 바로 비교할 수 있지만, 사용자 정의 객체(예: `Student`를 학번 순으로 정렬, `File`을 경로 순으로 비교)는 자바가 대소 기준을 알 수 없다. 이를 위해 `Comparable<T>` 인터페이스의 `compareTo()`를 구현한다.

- **반환값 규약**: `this < other`이면 **음수(`-1`)**, `this > other`이면 **양수(`1`)**, 같으면 **`0`**.

```java
// 그림 4-16 래퍼 클래스 Float의 compareTo() 구현 개념
public class Float implements Comparable<Float> {
    private final float value;
    public Float(float v) { value = v; }

    @Override
    public int compareTo(Float f) {
        if (this.value < f.value) return -1;
        else if (this.value > f.value) return 1;
        else return 0;
    }
}

// 그림 4-18 java.io.File의 compareTo() 구현 개념 (String의 compareTo에 위임)
public class File implements Comparable<File> {
    private String path;

    @Override
    public int compareTo(File other) {
        return path.compareTo(other.path);
    }
}
```

---

## 6. 제네릭 (Generics)

> *"정수만 저장하는 자료구조는 없다."* — 자료구조는 `Integer`, `String`, `Student` 등 **어떤 타입의 데이터라도 저장하고 처리**할 수 있어야 하므로, 타입 자체를 매개변수화하는 제네릭은 자료구조 수업의 필수 기본기이다.

### ① 제네릭 클래스와 제네릭 인터페이스

```java
// 제네릭 인터페이스
public interface ListInterface<E> {
    public void add(int i, E x);
    public void append(E x);
    public E remove(int i);
}

// 제네릭 인터페이스를 구현하는 제네릭 클래스
public class ArrayList<E> implements ListInterface<E> {
    private E[] item;
    ...
    public void add(int i, E x) {
        ...
        item[i] = x;
    }
}

// 실제 사용 시 구체 타입 지정
ArrayList<Integer> list = new ArrayList<>();
```

### ② 인터페이스 타입의 파라미터화 (다중 타입 매개변수)

```java
// (a) 타입 고정 — String만 삽입, Object 반환(형변환 필요)
public interface InterfaceA {
    public void insert(String x);
    public Object search(String x);
    public void remove(String x);
}

// (b) 원소 타입 E만 파라미터화
public interface InterfaceA<E> {
    public void insert(E x);
    public Object search(E x);
    public void remove(E x);
}

// (c) 원소 타입 E와 검색 반환 타입 T를 모두 파라미터화
public interface InterfaceA<E, T> {
    public void insert(E x);
    public T search(E x);
    public void remove(E x);
}

// 사용 예: E → Float, T → TreeNode로 치환되어 동작
public class SampleClass implements InterfaceA<Float, TreeNode> {
    public void insert(Float x) { /* ... */ }
    public TreeNode search(Float x) { /* ... */ }
    public void remove(Float x) { /* ... */ }
}
```

---

## 7. 패키지 · 예외 처리 · 메모리 사용 관행

### ① 패키지 (Package)

- 교재의 자료구조 코드는 기능별로 패키지 디렉터리(`DS/list`, `DS/stack`, `DS/queue`, `DS/heap`, `DS/BST`, `DS/sorting`, `DS/hashTable`)로 체계화되어 있다.
- ⚠ **과제 주의**: 자바 표준 라이브러리가 제공하는 자료구조 패키지(`java.util.ArrayList`, `LinkedList`, `Stack`, `Queue`, `PriorityQueue`, `HashMap`, `Arrays.sort` 등)를 **과제에서 사용하면 0점 처리**된다.

### ② 프로그램 수행과 `try-catch` 예외 처리

`main()`이 프로그램의 시작점이며, 오버플로우 등 비정상 상황은 사용자 정의 예외 클래스(`extends Exception`)와 `try-catch`로 안전하게 처리한다.

```java
class HeapException extends Exception {      // ① 사용자 정의 예외 클래스
    public HeapException(String msg) {
        super(msg);
    }
}

public class Heap {
    private int[] item;
    private int size;
    private int maxHeap;

    public Heap(int n) {
        item = new int[n];
        size = 0;
        maxHeap = n;
    }

    public void insert(int newItem) throws HeapException {  // ② 예외 던짐 선언
        if (size == maxHeap) {
            throw new HeapException("Overflow in insert()"); // ③ 실제 예외 발생
        } else {
            /* 정상 삽입 수행 */
        }
    }

    public static void main(String[] args) {
        Heap h = new Heap(3);
        try {                                               // ④ 예외 발생 가능 블록
            h.insert(1);
            h.insert(10);
            h.insert(30);
            h.insert(20);  // 여기서 HeapException 발생 → 아래 h.insert(100) 미실행
            h.insert(100);
        } catch (HeapException ex) {                        // ⑤ 예외 포착 및 처리
            System.out.println("HeapException: " + ex.getMessage());
        }
    }
}
```

> ⚠ **교안 그림 4-26 문법 오타 주의**: 교안 슬라이드 12쪽의 ③번 줄에는 `throws new HeapException(...)`이라고 적혀 있으나, 실제 자바 문법에서는 메소드 선언부에 **`throws`**, 예외 객체를 실제로 던지는 문장에는 **`throw`**를 써야 컴파일된다.

### ③ 메모리 사용 관행: 정적 영역 · 동적 영역 · 가비지 컬렉션

![프로그래밍 언어의 전형적인 메모리 분할 방식](images/memory-layout.svg)

| 영역 | 세부 영역 | 저장 대상 및 특징 |
|---|---|---|
| **정적 영역** | **코드 (Code)** | 프로그램 수행 명령어(기계어 · 바이트코드). 실행 중 변하지 않음 |
| | **데이터 (Data)** | 프로그램이 끝날 때까지 유지되는 전역 변수, `static` 변수, 상수 |
| **동적 영역** | **스택 (Stack)** | 활성 상태 함수의 매개변수, 지역 변수, 반환 주소. 함수 종료 시 자동 해제 |
| | **힙 (Heap)** | 실행 중 `new`(C의 `malloc()`)로 동적 할당되는 객체와 배열 |

- **가비지 컬렉션 (Garbage Collection, GC)**: C/C++에서는 `malloc`/`new`로 할당한 힙 메모리를 개발자가 직접 `free`/`delete`해야 하지만, 자바에서는 더 이상 어떤 참조 변수도 가리키지 않는 힙 객체를 JVM의 **가비지 컬렉터가 자동으로 수거**해 준다.

---

## 핵심 요약

- Entity 클래스의 모든 필드는 **`private`**, 배열 크기 등은 **`final int` 상수**, 배타적 조건은 **`if - else if - else`**를 지키는 것이 기본이자 핵심 과제 채점 기준이다.
- 자바의 인자 전달은 모두 **값 복사(Call by Value)**이며, 배열은 힙 시작 주소가 복사되므로 원소 변경은 반영되지만 기본형 매개변수 변경은 호출자에 반영되지 않는다.
- 자료구조는 다양한 타입을 다루어야 하므로 **`Comparable<T>`**와 **제네릭(`<E>`, `<E, T>`)**을 자유롭게 쓸 수 있어야 한다.
- 메모리는 **정적 영역(코드 · 데이터)**과 **동적 영역(스택 · 힙)**으로 나뉘며, 힙 객체는 가비지 컬렉터가 자동 회수한다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>sampleAccess(A, k)</code> 안에서 <code>B = new int[20]; B[0] = 99;</code>를 실행하면 호출자의 배열 <code>A</code>도 바뀌는가?</summary>

- **정답**: 바뀌지 않는다.
- **해설**: `B`에는 `A`가 가리키던 배열의 주소가 **값으로 복사**되어 있다. `B[5] = 8`은 같은 힙 배열의 원소를 수정하므로 `A`에 반영되지만, `B = new int[20]`은 지역 참조 변수 `B`가 새 배열을 가리키도록 바꿀 뿐이므로 호출자의 `A`는 원래 배열을 그대로 가리킨다.

</details>

<details>
<summary><strong>Q2.</strong> 배열 기반 리스트 클래스에서 <code>A.length</code>가 있는데도 굳이 <code>private int numItems</code> 필드를 따로 두는 이유는 무엇인가?</summary>

- **해설**: `A.length`는 배열에 할당된 **최대 용량(capacity)**이지, 실제로 유효하게 저장된 원소 개수(size)가 아니다. `numItems`를 별도로 관리하면 `4바이트`의 적은 메모리 비용으로 현재 원소 수 조회와 맨 끝 삽입 위치를 $O(1)$에 바로 알 수 있다(Memory-Time Trade-off).

</details>

---

[🏠 1주차 학습 가이드](README.md) · [1-1](1-1-data-structures-and-adt.md) · [1-2](1-2-recursion-and-induction.md) · [1-3](1-3-algorithm-performance.md) · **[📖 1-4](1-4-java-review.md)** · [📮 과제 1](../assignments/hw1-basics/README.md)

[◀ 1-3. 알고리즘의 성능 분석](1-3-algorithm-performance.md) · 다음: [📮 과제 1: Basics 풀이 · 피드백 분석 ▶](../assignments/hw1-basics/README.md)
