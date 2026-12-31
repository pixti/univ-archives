# Week 03: 배열 정렬 검사(isSort) · 배열 뒤집기 · 과제 1

[🏠 프로그래밍응용](../README.md) · [◀ 2주차](../week02-for-loop-star/README.md) · **3주차: isSort** · [📮 과제 1](assignment/README.md) · [4주차 ▶](../week04-percent-even/README.md)

[◀ 2주차: For-loop Star](../week02-for-loop-star/README.md) · 다음: [4주차: percentEven · 부동소수점 · 복리 · 비트 연산 ▶](../week04-percent-even/README.md)

프로그래밍응용(GA1007) 3주차 정리이다. 3강 실습 교안(`3강 - isSort.pdf`)의 **배열 오름차순 정렬 여부 판별(`isSorted`)**, **배열 생성과 기본값**, **배열 역순 뒤집기 3가지 전략(새 배열 복사 · `for` 제자리 스왑 · `while` 투 포인터)**을 모두 수록하고, 연계 과제인 [3강 과제 1](assignment/README.md)까지 연결하였다.

---

## 1. 실습 1: 배열 오름차순 정렬 여부 검사 (`isSorted`)

![isSorted 인접 쌍 비교 · 조기 종료 Ω(1) · 경계 조건 i < d.length - 1](images/is-sorted-adjacent-check.svg)

실수형 배열 `double[] d`가 오름차순(비내림차순, $d[0] \le d[1] \le \cdots \le d[N-1]$)으로 정렬되어 있으면 `true`, 아니면 `false`를 반환하는 메소드이다.

```java
public static boolean isSorted(double[] d) {
    // 1. 경계값 방어: null이거나 원소가 0개 또는 1개이면 항상 정렬된 상태
    if (d == null || d.length <= 1) {
        return true;
    }
    // 2. 인접 쌍 (d[i], d[i + 1]) 비교: i + 1 참조를 위해 d.length - 1 직전까지만 순회!
    for (int i = 0; i < d.length - 1; i++) {
        if (d[i] > d[i + 1]) {
            return false; // 역전(Inversion) 발견 시 즉시 조기 종료!
        }
    }
    return true;
}
```

- 실행 예: `a1 = {8, 3, 5, 7, 2, 4}` → `false`, `a2 = {8, 30, 50, 70, 200, 407}` → `true`.

### ⚠ 자주 틀리는 3대 실수 완전 해부 (수업 Q&A 반영)

| 실수 유형 | ❌ 잘못된 코드 | ✅ 올바른 코드 | 원인 및 핵심 원리 |
|---|---|---|---|
| **1. 속성 vs 첨자 혼동** | `i < d.index`, `d.index > d.index + 1` | `i < d.length - 1`, `d[i] > d[i + 1]` | 자바 배열에 `.index` 속성은 없다! 길이는 **`d.length`**, `i`번째 칸의 데이터는 **`d[i]`**로 꺼낸다. |
| **2. `boolean` vs `0/1`** | `return 0;`, `return 1;` | `return false;`, `return true;` | C와 달리 자바는 정수와 논리형을 엄격히 분리한다. 반환 타입이 `boolean`이면 반드시 `true`/`false`만 반환한다. |
| **3. ★ 루프 경계 초과** | `for (int i = 0; i < d.length; i++)` | `for (int i = 0; i < d.length - 1; i++)` | 길이 4인 배열의 마지막 인덱스는 `3`이다. `i = 3`까지 돌면 `d[3 + 1] = d[4]`를 접근해 **`ArrayIndexOutOfBoundsException`**이 발생한다! |

> 💡 **헷갈리기 쉬운 질문**: *"조건이 `i < d.length - 1`이면 배열 길이보다 2번 적게 도는가?"*  
> **아니다 — 딱 1번 적게($N - 1$회) 돈다!** 길이가 4인 배열(`0, 1, 2, 3`)에서 `d.length - 1 = 3`이므로 `i`는 `0, 1, 2` 총 **3회** 실행되며, 마지막 `i = 2`에서 `(d[2], d[3])`을 비교하고 안전하게 종료된다.

### ★ 시간 · 공간 복잡도 분석

- **최선 (Best Case)**: `a1 = {8, 3, ...}`처럼 첫 번째 쌍에서 역전이 발견되면 즉시 `return false`로 조기 종료 → **$\Omega(1)$**.
- **최악 (Worst Case)**: `a2`처럼 이미 오름차순으로 정렬되어 있으면 $N - 1$쌍을 모두 확인해야 함 → **$O(N)$**.
- **공간 복잡도**: 추가 배열 없이 인덱스 변수 `i`만 사용 → **$O(1)$**.

---

## 2. 배열 생성 2단계와 메모리(Heap) · 기본값 복습

자바에서 배열은 **참조형(Reference Type)** 객체이므로, 크기가 가변적인 데이터를 저장하기 위해 `new` 키워드로 **Heap 영역**에 공간을 할당받고 그 주소(참조)를 변수에 저장한다.

1. **선언 (Declaration)**: `int[] d;` — 참조 변수만 생성(아직 Heap 공간 없음).
2. **생성 (Instantiation)**: `d = new int[5];` — Heap에 5칸 연속 메모리 할당 + 자동 기본값 초기화.

| 데이터 종류 | 생성 형식 | 자동 초기 기본값 |
|---|---|---|
| 정수 (`int[]`) | `int[] arr = new int[n];` | `0` |
| 실수 (`double[]`) | `double[] arr = new double[n];` | `0.0` |
| 논리 (`boolean[]`) | `boolean[] arr = new boolean[n];` | `false` |
| 문자열 (`String[]`) | `String[] arr = new String[n];` | `null` |

---

## 3. ★ 실습 2: 정수형 배열 원소 뒤집기 — 3가지 전략 비교

![배열 뒤집기 2가지 전략: 새 배열 복사 O(N) 공간 vs 제자리(In-place) 투 포인터 O(1) 공간](images/array-reverse-comparison.svg)

`{1, 3, 5, 7, 9}`를 `9,7,5,3,1`로, `{8, 9, 7, 5, 12, 14}`를 `14,12,5,7,9,8`로 뒤집는 3가지 구현 전략과 출력 팁을 비교한다.

> 💡 **출력 포맷 팁 (삼항 연산자)**: `System.out.print(a[i] + (i == a.length - 1 ? "" : ","));`를 쓰면 마지막 원소 뒤에만 쉼표를 깔끔하게 생략할 수 있다.

### ① 전략 A: 새 배열 생성 후 역순 복사 (원본 보존)

```java
int[] a2 = new int[a1.length];
for (int i = 0; i < a1.length; i++) {
    a2[(a1.length - 1) - i] = a1[i];
}
```

### ② 전략 B: 제자리(In-place) `for`문 스왑 (`i < a1.length / 2`)

```java
for (int i = 0; i < a1.length / 2; i++) {
    int temp = a1[i];
    a1[i] = a1[a1.length - 1 - i];
    a1[a1.length - 1 - i] = temp;
}
```

- ★ **왜 짝수 길이와 홀수 길이 모두 `a1.length / 2` 하나로 해결되는가?**
  - **짝수 길이 (`length = 6`)**: `6 / 2 = 3` → `i = 0, 1, 2` 총 **3회** 교환 (`(0↔5), (1↔4), (2↔3)`). 모든 짝이 교환된다.
  - **홀수 길이 (`length = 5`)**: 자바 정수 나눗셈 `5 / 2 = 2` → `i = 0, 1` 총 **2회** 교환 (`(0↔4), (1↔3)`). 정중앙 `a1[2]`는 짝이 없으므로 교환할 필요 없이 제자리에 남는다!

### ③ 전략 C: 투 포인터(Two-Pointer) `while (left < right)` 스왑

```java
int left = 0;
int right = a1.length - 1;
while (left < right) {
    int temp = a1[left];
    a1[left] = a1[right];
    a1[right] = temp;
    left++;
    right--;
}
```

- **장점 1 (직관성)**: *"왼쪽과 오른쪽 포인터가 만나기 전까지만 교환한다"*는 상태 중심 조건이라 짝수(`left=3, right=2`로 교차 종료)와 홀수(`left=2, right=2`로 중앙 종료)를 머릿속으로 따로 계산할 필요가 없다.
- **장점 2 (부분 구간 확장성)**: 배열 전체가 아니라 인덱스 `2..5` 구간만 뒤집고 싶을 때도 `left = 2; right = 5;`로 시작점만 바꾸면 즉시 재사용할 수 있다.

### 3가지 전략 종합 비교

| 비교 항목 | 전략 A (새 배열 복사) | 전략 B (`for` 제자리) | 전략 C (`while` 투 포인터) |
|---|---|---|---|
| **반복 횟수** | $N$회 | $\lfloor N / 2 \rfloor$회 | $\lfloor N / 2 \rfloor$회 |
| **시간 복잡도** | $O(N)$ | $O(N)$ *(실제 연산 절반)* | $O(N)$ *(실제 연산 절반)* |
| **추가 공간 복잡도** | **$O(N)$** (Heap 배열 추가 할당) | **$O(1)$** (`temp` 1개) | **$O(1)$** (`left, right, temp`) |
| **원본 배열 보존** | ✅ 보존됨 | ❌ 원본 직접 수정 | ❌ 원본 직접 수정 |
| **부분 구간 뒤집기** | 추가 인덱스 계산 필요 | 추가 인덱스 계산 필요 | ✅ `left`, `right` 인자만으로 즉시 지원 |

---

## 4. 실행 코드 & 📮 연계 과제

- 실행 코드: [code/IsSort.java](code/IsSort.java) — `isSorted` + 배열 뒤집기 3전략 + 경계값 테스트
- 📮 **연계 과제**: [3강 과제 1: 오른쪽 정렬 별 삼각형 & 숫자 삼각형 (코드 리뷰 및 리팩터링)](assignment/README.md)

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [5-1. 배열 선언 · 생성 · 사용](../../java-programming/week05-arrays/1-lecture/5-1-array-declaration-creation-usage.md) · [5-2. 배열 정렬과 탐색](../../java-programming/week05-arrays/1-lecture/5-2-array-sorting-searching.md) · [4-1. while 문](../../java-programming/week04-iteration/1-lecture/4-1-while-loop.md) · [2-7. 조건(삼항) 연산자](../../java-programming/week02-basics/1-lecture/2-7-logical-compound-assignment-conditional-operators.md)
- **자료구조**: [1-3. 알고리즘의 성능 분석 (최선 $\Omega$ · 최악 $O$ · 공간 복잡도)](../../data-structures/week01-intro/1-3-algorithm-performance.md) · [1-4. 배열 참조와 Stack/Heap 메모리 구조](../../data-structures/week01-intro/1-4-java-review.md)

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>isSorted(double[] d)</code>에서 <code>{5, 5, 10, 10}</code>처럼 같은 값이 연속으로 들어 있을 때 <code>true</code>를 반환하게 하려면 비교 조건을 <code>d[i] &gt; d[i + 1]</code>과 <code>d[i] &gt;= d[i + 1]</code> 중 무엇으로 써야 하는가?</summary>

- **정답**: **`d[i] > d[i + 1]`**을 써야 한다.
- **해설**: `d[i] >= d[i + 1]`을 쓰면 같은 값(`5 >= 5`)에서 `false`를 반환하므로 엄격한 오름차순(Strict Increasing)만 허용하게 된다. 일반적인 정렬(비내림차순, Non-decreasing)은 중복 값을 허용하므로 `>`로 역전만 검출한다.

</details>

<details>
<summary><strong>Q2.</strong> 길이가 1,000,000인 정수 배열을 뒤집을 때, 새 배열 생성 방식과 제자리(In-place) 방식의 메모리 사용량 차이를 설명하시오.</summary>

- **정답**: 새 배열 방식은 약 4MB($10^6 \times 4\text{B}$)의 추가 Heap 메모리를 요구하지만($O(N)$), 제자리 방식은 임시 변수 `temp` 등 상수 크기의 스택 메모리만 사용한다($O(1)$).
- **해설**: 원본 배열을 유지할 필요가 없는 대용량 데이터 처리에서는 제자리(In-place) 투 포인터 알고리즘이 메모리 효율과 캐시 지역성(Cache Locality) 면에서 압도적으로 유리하다.

</details>

---

[🏠 프로그래밍응용](../README.md) · [◀ 2주차](../week02-for-loop-star/README.md) · **3주차: isSort** · [📮 과제 1](assignment/README.md) · [4주차 ▶](../week04-percent-even/README.md)
