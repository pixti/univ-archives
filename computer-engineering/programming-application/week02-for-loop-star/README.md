# Week 02: 중첩 for문 별 찍기(For-loop Star) · firstDigit

[🏠 프로그래밍응용](../README.md) · [◀ 1주차](../week01-java-basics/README.md) · **2주차: For-loop Star** · [3주차 ▶](../week03-is-sort/README.md)

[◀ 1주차: 자바 기초 · OOP · tensDigit](../week01-java-basics/README.md) · 다음: [3주차: isSort · 배열 뒤집기 · 과제 1 ▶](../week03-is-sort/README.md)

프로그래밍응용(GA1007) 2주차 정리이다. 2강 실습 교안(`2강 - For-loop Star.pdf`)의 **직사각형 별 찍기**, **`''` vs `""` 리터럴 오류**, **가장 앞자리 수 추출(`firstDigit`)**, **삼각형 별 찍기(`j < i` vs `j < i + 1` 인덱스 분석)**를 자바 문법 원리와 자료구조 시간 복잡도 관점으로 함께 정리하였다.

---

## 1. 실습 1: 직사각형 별 찍기 (4행 × 5열)

별(`*`)을 한 줄에 5개씩 총 4줄 출력하는 문제이다.

```text
*****
*****
*****
*****
```

### ① 방법 1: 중첩 `for`문 (표준 방식)

- **바깥 루프 (`row`)**: 총 몇 **줄(행)**을 출력할지 제어한다 (`0..3`, 4회).
- **안쪽 루프 (`col`)**: 한 줄에 별을 몇 **개(열)** 출력할지 제어한다 (`0..4`, 5회).
- 안쪽 루프가 끝날 때마다 `System.out.println();`으로 줄을 바꾼다.

```java
for (int i = 0; i < 4; i++) {          // 4행 반복
    for (int j = 0; j < 5; j++) {      // 열(별 5개) 반복
        System.out.print("*");
    }
    System.out.println();              // 한 행 종료 후 줄바꿈
}
```

### ② 방법 2: Java 11+ `String.repeat(int count)` 활용

자바 11부터 제공되는 `repeat()` 메소드를 이용하면 안쪽 반복문 없이 단일 루프로 간결하게 작성할 수 있다.

```java
for (int i = 0; i < 4; i++) {
    System.out.println("*".repeat(5));
}
```

---

## 2. ★ 핵심 문법 함정: 작은따옴표(`''`) vs 큰따옴표(`""`)

실습 중 `System.out.print('*');`는 정상 동작하지만, 줄바꿈을 하려고 **`System.out.println('');`**처럼 빈 작은따옴표를 쓰면 **컴파일 오류(Empty character literal)**가 발생한다.

| 구분 | 작은따옴표 (`' '`) | 큰따옴표 (`" "`) |
|---|---|---|
| **데이터 타입** | `char` (기본형 문자 1개) | `String` (참조형 문자열 객체) |
| **문자 개수 제한** | **반드시 정확히 1글자** (0글자·2글자 이상 불가) | 0글자(빈 문자열 `""`)부터 여러 글자까지 허용 |
| **올바른 예시** | `'A'`, `'*'`, `' '` *(공백 1칸 문자)* | `"Hello"`, `"*****"`, `""` |
| **오류 예시** | ❌ `''` (빈 문자), ❌ `'*****'` (여러 글자) | — |

- ✅ **줄바꿈 정석**: `System.out.println();` (인자를 비우는 것이 가장 깔끔하다) 또는 `System.out.println("");`.

---

## 3. 실습 2: 가장 앞자리 수 추출 (`firstDigit`)

1주차 `tensDigit`의 확장 문제로, 어떤 정수가 들어와도 **가장 왼쪽(최상위) 자릿수**를 반환하는 `firstDigit(int num)`을 작성한다 (`1234 → 1`, `567895 → 5`).

### ① 반복문 기반 수학적 풀이 (정석)

정수가 두 자리 이상(`num >= 10`)인 동안 계속 10으로 나누면, 정수 나눗셈의 소수점 버림 성질에 의해 오른쪽 끝자리가 한 자리씩 사라지고 마지막에 한 자리 수만 남는다 (`1234 → 123 → 12 → 1`).

```java
public static int firstDigit(int num) {
    long value = Math.abs((long) num); // 음수 방어 + Integer.MIN_VALUE 오버플로우 방지!
    while (value >= 10) {
        value /= 10;
    }
    return (int) value;
}
```

> ⚠ **경계값 주의 (`Integer.MIN_VALUE`)**: 수업 기본 풀이인 `num = Math.abs(num);`은 일반 음수(`-1234`)는 잘 처리하지만, 32비트 `int`의 최솟값 **`-2,147,483,648`**에서는 `Math.abs()`가 오버플로우되어 음수 그대로 남으므로 `while (num >= 10)`을 통과하지 못하고 `-2147483648`을 반환한다. **`(long) num`으로 확장 후 `Math.abs()`**를 적용하면 모든 `int` 범위에서 완벽하게 동작한다.

- 💡 **예외 안전성**: 제수가 항상 상수 `10`(0이 아님)이므로 `ArithmeticException` 위험이 없다.
- **복잡도 분석**: 입력 크기를 $N$이라 할 때 10으로 나누는 횟수는 자릿수 $d = \lfloor \log_{10} |N| \rfloor + 1$에 비례하므로 **시간 복잡도 $O(\log_{10} N)$, 공간 복잡도 $O(1)$**이다.

---

## 4. ★ 실습 3: 왼쪽 정렬 삼각형 별 찍기와 `j < i` vs `j < i + 1`

![이중 for문 별 찍기 인덱스 규칙: 직사각형 · 삼각형(j < i vs j < i + 1)](images/nested-loop-star-grid.svg)

다음과 같이 1개부터 5개까지 증가하는 직각삼각형을 출력할 때, 0-based 바깥 인덱스 `i = 0..4`에서 안쪽 조건을 **`j < i`**로 쓸지 **`j < i + 1`**로 쓸지에 따라 결과가 완전히 달라진다.

```java
for (int i = 0; i < 5; i++) {
    for (int j = 0; j < i + 1; j++) { // ✅ 0행에서 1개, ..., 4행에서 5개
        System.out.print("*");
    }
    System.out.println();
}
```

### `j < i` vs `j < i + 1` 추적 비교표

| 바깥 루프 `i` | `j < i` (❌ Off-by-one 버그) | `j < i + 1` (✅ 정상 삼각형) |
|---|---|---|
| **`i = 0` (1행)** | `j < 0` 처음부터 거짓 → **0회 (빈 줄 발생!)** | `j < 1` → **1회 (`*`)** |
| **`i = 1` (2행)** | `j < 1` → 1회 (`*`) | `j < 2` → **2회 (`**`)** |
| **`i = 2` (3행)** | `j < 2` → 2회 (`**`) | `j < 3` → **3회 (`***`)** |
| **`i = 3` (4행)** | `j < 3` → 3회 (`***`) | `j < 4` → **4회 (`****`)** |
| **`i = 4` (5행)** | `j < 4` → 4회 (`****`) | `j < 5` → **5회 (`*****`)** |

### ★ 자료구조 관점: 중첩 반복문의 단계 수와 시간 복잡도

- **직사각형 ($R$행 $\times$ $C$열)**: 안쪽 `print` 실행 횟수 = $R \cdot C \Rightarrow \Theta(R \cdot C)$.
- **삼각형 (높이 $N$)**: 안쪽 `print` 실행 횟수는 등차수열의 합이다:
  $$\sum_{i=0}^{N-1} (i + 1) = 1 + 2 + \cdots + N = \frac{N(N+1)}{2} = \frac{1}{2}N^2 + \frac{1}{2}N \Rightarrow \Theta(N^2)$$
- 자료구조 1주차 과제에서 다루는 삼각 중첩 루프(`for (i=0..N-1) for (j=0..i-1)`)와 정확히 같은 2차 증가율 구조이다.

---

## 5. 실행 가능한 리팩터링 코드

매직 넘버(`4`, `5`, `10`) 상수화, 기능별 메소드 분리, `Integer.MIN_VALUE` 경계값 검증까지 반영한 전체 코드는 [code/ForLoopStar.java](code/ForLoopStar.java)에서 실행해 볼 수 있다.

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [2-3. 리터럴(`char` vs `String`)](../../java-programming/week02-basics/1-lecture/2-3-literals-symbolic-constants-assignment.md) · [4-1. while 문 (`firstDigit`)](../../java-programming/week04-iteration/1-lecture/4-1-while-loop.md) · [4-3. for 문](../../java-programming/week04-iteration/1-lecture/4-3-for-loop.md) · [4-4. 중첩 for 문](../../java-programming/week04-iteration/1-lecture/4-4-break-continue-nested-for-foreach.md)
- **자료구조**: [1-3. 알고리즘의 성능 분석 (중첩 루프 단계 수 테이블)](../../data-structures/week01-intro/1-3-algorithm-performance.md) · [과제 1: 연습문제 1.11 삼각 루프 $\Theta(N^2)$ 증명](../../data-structures/assignments/hw1-basics/README.md)

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 0부터 시작하는 <code>for (int i = 0; i &lt; N; i++)</code> 대신 1부터 시작하는 <code>for (int i = 1; i &lt;= N; i++)</code>로 왼쪽 정렬 삼각형을 작성할 때, 안쪽 <code>for</code>문의 조건식은 어떻게 써야 하는가?</summary>

- **정답**: `for (int j = 1; j <= i; j++)` *(또는 `for (int j = 0; j < i; j++)`)*
- **해설**: `i`가 1부터 시작하면 1행에서 `i = 1`이므로 `j = 1..1` (또는 `j = 0..0`)이 되어 별이 정확히 `i`개 출력된다.

</details>

<details>
<summary><strong>Q2.</strong> <code>firstDigit(int num)</code>이 10억 자리 이하의 정수 $N$을 처리할 때 <code>while (value &gt;= 10)</code> 루프 본문은 최대 몇 회 실행되는가?</summary>

- **정답**: 32비트 `int` 최댓값(`2,147,483,647`, 10자리) 기준 최대 **9회**이다.
- **해설**: 매 반복마다 자릿수가 1씩 줄어들므로 $d$자리 정수는 정확히 $d - 1 = \lfloor \log_{10} |N| \rfloor$회 나눗셈을 수행한다.

</details>

---

[🏠 프로그래밍응용](../README.md) · [◀ 1주차](../week01-java-basics/README.md) · **2주차: For-loop Star** · [3주차 ▶](../week03-is-sort/README.md)
