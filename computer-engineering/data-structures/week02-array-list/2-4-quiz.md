# 2-4. 2강 출석퀴즈 풀이 & 과제 설계 가이드

[🏠 2주차 학습 가이드](README.md) · [2-1](2-1-array-list.md) · [2-2](2-2-polynomial.md) · [2-3](2-3-sparse-matrix.md) · **[📖 2-4 퀴즈](2-4-quiz.md)**

[◀ 2-3. 배열 응용 (2): 희소 행렬](2-3-sparse-matrix.md) · 다음: [3주차: 연결 리스트 ▶](../week03-linked-list/README.md)

---

## 1. 2강 출석퀴즈 문제 코드

자바의 **Call by Value**(기본형 값 복사 vs 배열 · 객체 참조 주소 복사)와 Stack/Heap 메모리 구조를 정확히 이해하고 있는지 점검하는 출석퀴즈이다.

```java
public class Main {
    public static class MyInteger {
        private int value;
        public int get() { return value; }
        public void set(int n) { value = n; }
        public MyInteger(int n) { value = n; }
    }

    public static void main(String[] args) {
        final int MAX = 5;
        int[] list = new int[MAX];

        for (int i = 0; i < MAX; ++i)
            list[i] = i * 2 + 1;

        int position = 3;
        MyInteger value = new MyInteger(77);
        function(list, position, value);

        System.out.printf("position = %d, value = %d\n", position, value.get()); // line 21
        for (int i = 0; i < MAX; ++i)
            System.out.printf("list[%d] = %d | ", i, list[i]);                   // line 23
    }

    public static void function(int[] arr, int idx, MyInteger v) {
        arr[idx] = v.get();
        idx = 0;
        v.set(-1);
    }
}
```

---

## 2. Stack & Heap 메모리 변화 단계별 추적

![2강 출석퀴즈 메모리 추적: Call by Value (기본형 값 복사 vs 참조형 주소 복사)](images/quiz-call-by-value-memory.svg)

### 단계 1: `main()` 초기화

1. `MAX = 5`: `main()` 스택 프레임에 상수 값 `5` 저장.
2. `list = new int[MAX]`: **힙(Heap)** 영역(예: `1000`번지)에 크기 5의 배열 `[1, 3, 5, 7, 9]`가 생성되고, `main()` 스택의 `list` 변수에는 **시작 주소 `1000`**이 저장된다.
3. `position = 3`: `main()` 스택에 기본형 정수 값 `3` 저장.
4. `value = new MyInteger(77)`: **힙(Heap)** 영역(예: `2000`번지)에 `value = 77`을 가진 객체가 생성되고, `main()` 스택의 `value` 변수에는 **객체 주소 `2000`**이 저장된다.

### 단계 2: `function(list, position, value)` 호출 (값 복사)

`function`이 호출되면 새로운 스택 프레임이 생성되고, 세 인자의 값이 그대로 **복사(Call by Value)**된다.
- `arr = list`: 주소값 **`1000`** 복사 → `list`와 `arr`는 힙의 **동일한 배열**을 가리킨다.
- `idx = position`: 기본형 값 **`3`** 복사 → `position`과 `idx`는 **서로 완전히 독립된 스택 칸**이다.
- `v = value`: 주소값 **`2000`** 복사 → `value`와 `v`는 힙의 **동일한 `MyInteger` 객체**를 가리킨다.

### 단계 3: `function()` 내부 3줄 실행 ("주소를 아는 자 vs 값만 아는 자")

1. `arr[idx] = v.get();`
   - 현재 `idx`는 `3`, `v.get()`은 `77`이다.
   - `arr`는 힙의 `1000`번지를 가리키므로 `1000`번지 배열의 **`[3]`번 칸이 `7 → 77`**로 바뀐다. (`list[3]`도 같은 배열이므로 함께 변경!)
2. `idx = 0;`
   - `function` 스택의 지역 변수 `idx`만 `3 → 0`으로 바뀐다.
   - `main()`의 `position` 칸과는 무관하므로 **`position`은 여전히 `3`**이며, `arr[0]`에도 아무 변화가 없다.
3. `v.set(-1);`
   - `v`는 힙의 `2000`번지 객체를 가리키므로 객체 내부의 필드가 **`77 → -1`**로 바뀐다.
   - `main()`의 `value`도 같은 `2000`번지를 가리키므로 `value.get()`은 `-1`을 반환한다.

---

## 3. 문항별 정답 및 해설

### 문항 1: `line 21` 출력 결과

<details open>
<summary><strong>Q1.</strong> <code>line 21</code>에서 출력되는 값을 선택하시오.</summary>

- **정답**: `position = 3, value = -1`
- **오답 함정 분석**:
  - `position = 0`을 고르기 쉬우나, `position`은 `int` 기본형이므로 `idx = 0`의 영향을 받지 않는다.
  - `value = 77`을 고르기 쉬우나, `value`는 참조형 객체이며 `v.set(-1)`은 힙의 동일 객체 상태를 직접 수정한다.

</details>

### 문항 2: `line 23` 출력 결과

<details open>
<summary><strong>Q2.</strong> <code>line 23</code>에서 출력되는 값을 선택하시오.</summary>

- **정답**: `list[0] = 1 | list[1] = 3 | list[2] = 5 | list[3] = 77 | list[4] = 9 | `
- **오답 함정 분석**:
  - `arr[idx] = v.get()`이 `idx = 0`과 `v.set(-1)` **보다 먼저** 실행되므로 `list[3]`에 `77`이 들어간다(`-1`이 들어가거나 `list[0]`이 바뀌지 않는다).
  - 초기 루프는 `i * 2 + 1`이므로 짝수 `[2, 4, 6, 8, 10]`이 아니라 홀수 `[1, 3, 5, 7, 9]`이다.

</details>

---

## 4. ★ 수업 중 강조된 과제 설계 체크리스트

2강 출석퀴즈와 함께 교수님이 과제 풀이(행렬 회전 · 정렬 배열 병합) 시 반드시 지켜야 할 객체지향 · 알고리즘 설계 기준을 강조하였다.

| 항목 | ❌ 감점 / 비권장 설계 | ✅ 만점 / 권장 설계 |
|---|---|---|
| **단일 책임 원칙 (SOLID)** | 연산 클래스 내부에 `System.out.println()` 출력 코드를 섞어 넣음 | **하나의 클래스는 하나의 책임만!** Entity/연산 클래스는 시키는 계산만 수행하고, 출력은 호출 측(`main` / Boundary)으로 분리 |
| **원본 불변성 유지** | 행렬 회전 · 다항식 덧셈 시 원본 배열을 직접 덮어써 훼손 | 원본 객체는 보존하고 **새 객체를 생성해 `return`**으로 반환 |
| **일반화 · 확장성 테스트** | 예시 입력인 `4×4` 크기만 하드코딩해 통과 | `final int` 상수 또는 생성자 매개변수로 일반화하여 **`4×4`, `10×10`, `100×100`** 등 다양한 크기로 검증 (추가 점수 요소) |
| **병합 알고리즘 효율** | 정렬된 두 배열을 단순 이어 붙인 뒤 `sort()` 호출 ($O((N+M)\log(N+M))$) | **두 포인터(Two Pointers)**로 앞 원소끼리 비교하며 한 번에 병합 (**$O(N + M)$**) — 2-2 다항식 덧셈과 동일 원리 |
| **입력 유효성 검증 위치** | `main()`에서 뒤늦게 정렬 여부를 검사하거나 잘못된 입력을 그대로 진행 | **`readArrayList()` 입력 메소드 자체에서** 오름차순 여부를 검사하고 위반 시 다시 입력받도록 캡슐화 |

---

[🏠 2주차 학습 가이드](README.md) · [2-1](2-1-array-list.md) · [2-2](2-2-polynomial.md) · [2-3](2-3-sparse-matrix.md) · **[📖 2-4 퀴즈](2-4-quiz.md)**

[◀ 2-3. 배열 응용 (2): 희소 행렬](2-3-sparse-matrix.md) · 다음: [3주차: 연결 리스트 ▶](../week03-linked-list/README.md)
