# 4-2. 상속(IS-A) vs 포함(HAS-A) · 괄호 검사 · 시스템 스택

[🏠 4-1주차 학습 가이드](README.md) · [4-1](4-1-stack-basics.md) · **[📖 4-2](4-2-inheritance-vs-composition.md)** · [4-3](4-3-expression-notation.md) · [4-4](4-4-maze-problem.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-1. 스택의 개념 · 배열 스택 · 연결 스택](4-1-stack-basics.md) · 다음: [4-3. 수식 표기법 · 후위 변환(ISP/ICP) · 스택 계산기 ▶](4-3-expression-notation.md)

---

## 1. 객체지향 클래스 관계: 상속(IS-A) vs 포함(HAS-A)

이미 구현해 둔 `LinkedList<E>`를 재사용해 스택을 만들 때, 두 가지 객체지향 설계 관계 중 하나를 선택할 수 있다.

| 구분 | 상속 (Inheritance) | 포함 · 구성 (Composition) |
|---|---|---|
| **관계 의미** | **IS-A** (`is a kind of`, "~은 ~의 한 종류이다") | **HAS-A** ("~은 ~을 부품으로 가지고 있다") |
| **올바른 예시** | `Student`, `Professor` → `Person`<br>연구중심대학, 전문대학 → `University` | `University` → 컴퓨터공학과, 소프트웨어전공<br>`Car` → `Engine`, `Wheel` |
| **자바 표현** | `class Child extends Parent` | `private Component member;` (멤버 변수로 소유) |
| **재사용 방식** | 부모의 필드·메소드를 통째로 물려받음 | 내부 부품 객체에 작업을 **위임(Delegation)** |

> ⚠ **수업 강조 — 계층도(트리)만 보고 무조건 상속으로 짜면 안 된다**: *"소프트웨어전공은 대학교의 한 종류(IS-A)"*가 아니라 *"대학교가 소프트웨어전공을 포함(HAS-A)"*한다. 엔진이나 바퀴 역시 자동차의 속성을 물려받는 것이 아니다. IS-A와 HAS-A를 혼동하면 잘못된 상속 구조가 만들어진다.

![상속(IS-A) vs 포함(HAS-A) 스택 클래스 구조 비교](images/inheritance-vs-composition.svg)

---

## 2. 상속을 이용한 스택 (`InheritedStack`) vs 포함을 이용한 스택 (`ListStack`)

### ① 상속 구현 (`IS-A`)

`LinkedStack`을 `LinkedList`의 특수한 형태(맨 앞에서만 삽입 · 삭제)로 보고 상속받아 구현한다.

```java
public class InheritedStack<E> extends LinkedList<E> implements StackInterface<E> {
    public InheritedStack() {
        super();
    }
    public void push(E newItem) {
        addFirst(newItem); // super.addFirst(newItem)과 동일
    }
    public E pop() {
        E x = getFirst();
        removeFirst();
        return x;
    }
    public E top() {
        return getFirst();
    }
    // isEmpty()는 재정의하지 않으면 상위 클래스 LinkedList의 isEmpty()를 자동 호출
    public void popAll() {
        clear();
    }
}
```

- **메소드 탐색 순서 (Method Resolution)**: `InheritedStack`에서 `isEmpty()`를 호출하면 먼저 자기 자신에서 찾고, 없으면 부모 클래스 `LinkedList`로 올라가 탐색한다. (`super.`는 부모 메소드를 명시적으로 호출할 때 사용)
- ❌ **상속 구현의 치명적 한계 (ADT 무결성 파괴)**:
  - 부모인 `LinkedList`의 `add(int i, E x)`, `get(int i)`, `remove(int i)` 같은 **인덱스 기반 메소드까지 외부에 그대로 노출**된다.
  - 사용자가 `stack.get(3)`으로 스택 중간 데이터를 마음대로 꺼내거나 수정할 수 있어 **LIFO 규칙과 캡슐화가 무너진다**.
  - 💡 **자판기 비유**: 자판기(스택)는 출구(`top`)로만 음료를 꺼내야 하는데, 옆면(인덱스 접근)이 뚫려 있으면 자판기라는 ADT 자체가 성립하지 않는다.

### ② 포함 · 구성 구현 (`HAS-A`) — ★ 권장 설계

스택이 리스트를 **상속받지 않고 `private` 멤버 변수로 소유**하여 필요한 연산만 **위임(Delegation)**한다. (Goodrich 교재의 표준 방식이기도 하다.)

```java
public class ListStack<E> implements StackInterface<E> {
    private ListInterface<E> list; // 완벽한 정보 은닉 (외부 접근 차단)

    public ListStack() {
        list = new LinkedList<>(); // 필요 시 ArrayList<>로 부품만 교체 가능
    }
    public void push(E newItem) { list.addFirst(newItem); }
    public E pop() {
        E x = list.getFirst();
        list.removeFirst();
        return x;
    }
    public E top()       { return list.getFirst(); }
    public boolean isEmpty() { return list.isEmpty(); }
    public void popAll() { list.clear(); }
}
```

### ③ 세 가지 구현 방식 한눈에 비교

| 구현 방식 | 장점 | 단점 |
|---|---|---|
| **직접 구현 (`LinkedStack`)** | 불필요한 간접 호출 없음, 가장 가벼움 | 노드 조작 코드를 직접 작성해야 함 |
| **상속 (`InheritedStack`)** | 코드가 매우 짧음 (`isEmpty()` 등 그대로 상속) | 부모의 `get(i)`/`add(i, x)`가 노출되어 **LIFO 캡슐화 위반** |
| **포함 (`ListStack`) ✅** | **완벽한 정보 은닉** + `ListInterface` 기반으로 부품 교체 용이(낮은 결합도) | 모든 인터페이스 메소드를 위임 호출로 한 번 감싸야 함 |

> ⚠ **주의 — 교안 p.18~19 오타**: 비교 슬라이드의 `LinkedStack` 생성자가 `public LinkedStack(int n)`으로 적혀 있으나, 연결 스택은 초기 용량 `n`이 필요 없으므로 `public LinkedStack()`이 맞다.

---

## 3. 스택의 핵심 응용 ① — 컴파일러 괄호 짝 맞추기

컴파일러의 구문 분석(파싱, 푸시다운 오토마타)에서 가장 최근에 열린 괄호가 가장 먼저 닫혀야 하므로 스택이 정확히 들어맞는다.

- **핵심 아이디어**: **왼쪽 괄호(`(`, `{`, `[`)는 `push`**, **오른쪽 괄호(`)`, `}`, `]`)를 읽으면 `pop`**하여 종류가 일치하는지 검사한다.
- **정상 판정 조건**: 입력 끝까지 오류가 없고, 모든 문자를 처리한 뒤 **스택이 `empty`**이면 정상이다.
- **3가지 오류 상황**:
  1. **짝 불일치**: `pop()`한 왼쪽 괄호와 읽은 오른쪽 괄호의 종류가 다름 (예: `{ ( ) { ( ) ) }`의 7번째 문자에서 `{` ≠ `)`)
  2. **과잉 닫힘**: 오른쪽 괄호를 읽었는데 스택이 이미 비어 있음 (예: `( ) )`)
  3. **과잉 열림**: 수식을 끝까지 읽었는데 스택에 여는 괄호가 남아 있음 (예: `{ ( )`)

![괄호 짝 맞추기 · 시스템 스택 프레임 · 가상 메모리 4계층](images/bracket-and-system-stack.svg)

---

## 4. 스택의 핵심 응용 ② — 시스템 스택과 가상 메모리 구조

### 시스템 스택 (JVM Method Stack / Call Stack)

프로그램에서 `main() → function1(3) → function2(3)` 순으로 메소드를 호출할 때, 컴퓨터가 "돌아갈 위치와 이전 변수 값"을 기억하는 원리는 마법이 아니라 **시스템 스택**이다.

- **스택 프레임 (Stack Frame) / 활성 레코드 (Activation Record)**: 함수가 호출될 때마다 시스템 스택의 `top`에 생성되어 쌓이는 메모리 블록이다.
  - 포함 항목: **① 이전 스택 프레임 포인터(Previous FP)**, **② 복귀 주소(Return Address, Program Counter 위치)**, **③ 매개변수(Parameters)**, **④ 지역 변수(Local Variables)**.
- **실행 흐름 (`TestFunctionCall` 예제)**:
  1. `main()`의 16행에서 `function1(3)` 호출 → `main`의 복귀 주소(`line 16`)를 기록하고 `function1` 프레임(`a = 3`)을 `push`.
  2. `function1()`의 10행에서 `function2(a)` 호출 → 복귀 주소(`line 10`)를 기록하고 `function2` 프레임(`val = 3`)을 `push`. *(⚠ 교안 p.24 오른쪽 그림의 `line20`은 **`line10`**의 오타이다.)*
  3. `function2`가 `3 * 3 = 9`를 반환하며 프레임 `pop` → `function1`의 10행으로 복귀해 `a = 9` 갱신.
  4. `function1`이 `9 + 1 = 10`을 반환하며 프레임 `pop` → `main`의 16행으로 복귀해 `10` 출력.
- **재귀 호출과 `StackOverflowError`**:
  - `getNthFactorial(3) → (2) → (1)`처럼 자기 자신을 호출해도 호출마다 별도의 스택 프레임이 쌓인다.
  - 💡 **역사적 배경**: 초기 언어(COBOL, Fortran 등)는 함수당 메모리 공간이 고정으로 1개뿐이어서 재귀 호출 자체가 불가능했다. 스택 프레임 구조 덕분에 재귀 함수가 가능해졌다.
  - 재귀 종료 조건이 없거나 입력 검증 재입력 등을 재귀로 남용하면 스택 공간이 고갈되어 **`StackOverflowError`**가 발생한다. (반복문과 가독성이 비슷하면 반복문을 쓰는 것이 안전하다.)

### 가상 메모리(Virtual Memory) 4계층 구조

| 영역 분류 | 구역 | 저장 내용 및 특징 |
|---|---|---|
| **Dynamic (동적)** | **Heap** | 실행 중 `new`(Java), `malloc()`(C)으로 동적 할당되는 객체 저장. 낮은 주소 → 높은 주소 방향 성장 |
| **Dynamic (동적)** | **Stack** | 현재 실행(active) 중인 함수의 매개변수 · 지역변수 · 복귀 주소(스택 프레임). 높은 주소 → 낮은 주소 방향 성장 |
| **Static (정적)** | **Data** | 프로그램 시작부터 종료까지 유지되는 `static` 변수 · 전역 변수 |
| **Static (정적)** | **Code** | 컴파일된 기계어 / 바이트코드 명령어 |

- **Heap과 Stack의 상호작용**:
  - 지역 참조 변수(객체 주소 이름표)는 **Stack**에, `new`로 생성된 실제 객체 본체는 **Heap**에 저장된다.
  - 두 동적 영역이 서로 반대 방향으로 성장하며 한계를 넘으면 각각 `StackOverflowError`(스택 고갈) / `OutOfMemoryError`(힙 고갈)가 발생한다.
- ⚠ **전역 변수 사용 금지 (수업 강조)**: 멀티스레드 환경에서 여러 스레드가 전역 변수를 공유하면 한 스레드가 바꾼 값이 다른 스레드의 실행을 오염시켜 심각한 버그를 유발한다.

---

## 핵심 요약

- 기존 리스트를 재사용할 때 **상속(IS-A)**은 부모의 인덱스 접근 메소드까지 노출해 LIFO 캡슐화를 깨뜨리므로, 내부 리스트를 `private`으로 숨기고 위임하는 **포함(HAS-A)** 설계가 권장된다.
- 컴파일러의 **괄호 짝 맞추기**는 여는 괄호 `push`, 닫는 괄호 `pop` 후 일치 여부 비교로 3가지 오류(불일치 · 과잉 닫힘 · 과잉 열림)를 $O(N)$에 탐지한다.
- 함수 호출과 재귀는 **시스템 스택**에 복귀 주소 · 매개변수 · 지역변수를 담은 **스택 프레임**을 쌓고 제거함으로써 동작한다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>InheritedStack&lt;E&gt; extends LinkedList&lt;E&gt;</code>보다 <code>ListStack&lt;E&gt;</code>(<code>private ListInterface&lt;E&gt; list;</code> 포함)가 더 우수한 객체지향 설계인 이유 두 가지를 설명하시오.</summary>

- **정답**:
  1. **완벽한 캡슐화(ADT 무결성 보장)**: 상속은 부모의 `get(i)`, `add(i, x)`, `remove(i)`를 외부에 노출해 스택의 LIFO 규칙을 위반할 수 있지만, 포함은 `private` 필드로 내부 리스트를 완전히 숨겨 스택 인터페이스 연산만 허용한다.
  2. **낮은 결합도(유연한 부품 교체)**: `ListInterface<E>` 타입으로 선언하면 내부 구현을 `LinkedList`에서 `ArrayList`로 교체해도 외부 코드에 전혀 영향을 주지 않는다.

</details>

<details>
<summary><strong>Q2.</strong> 괄호 문자열 <code>[ ( { } ] )</code>를 스택으로 검사할 때 오류가 발생하는 시점과 이유는?</summary>

- **정답**: 5번째 문자 **`]`**를 읽는 시점에 **짝 불일치 오류**가 발생한다.
- **해설**: `[` push → `(` push → `{` push → `}`에서 `{` pop(일치) → `]`에서 `pop()`한 값은 `(`이므로 `(` ≠ `]` 불일치로 즉시 오류를 감지한다.

</details>

<details>
<summary><strong>Q3.</strong> 함수가 호출될 때 시스템 스택의 스택 프레임(활성 레코드)에 저장되는 핵심 정보 4가지는 무엇인가?</summary>

- **정답**: **이전 스택 프레임 포인터**, **복귀 주소(Program Counter)**, **매개변수**, **지역 변수**.

</details>

---

[🏠 4-1주차 학습 가이드](README.md) · [4-1](4-1-stack-basics.md) · **[📖 4-2](4-2-inheritance-vs-composition.md)** · [4-3](4-3-expression-notation.md) · [4-4](4-4-maze-problem.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-1. 스택의 개념 · 배열 스택 · 연결 스택](4-1-stack-basics.md) · 다음: [4-3. 수식 표기법 · 후위 변환(ISP/ICP) · 스택 계산기 ▶](4-3-expression-notation.md)
