# 1-3. 실습: tensDigit (10의 자리 추출) & 예외 처리

[🏠 1주차 학습 가이드](README.md) · [1-1](1-1-java-fundamentals.md) · [1-2](1-2-oop-classes-and-interfaces.md) · **[📖 1-3](1-3-tens-digit.md)**

[◀ 1-2. 객체지향 프로그래밍(OOP) · 클래스 · 인터페이스](1-2-oop-classes-and-interfaces.md) · 다음: [2주차: For-loop Star & firstDigit ▶](../week02-for-loop-star/README.md)

---

## 1. 문제 정의

주어진 정수 `num`에서 **10의 자리 숫자**를 구하여 반환하는 메소드 `tensDigit(int num)`을 작성한다.

| 입력 (`num`) | 기대 출력 | 설명 |
|---:|:---:|---|
| `45345` | `4` | `45345 / 10 = 4534` → `4534 % 10 = 4` |
| `3572` | `7` | 필기 퀴즈 예시 1 |
| `947` | `4` | 필기 퀴즈 예시 2 |
| `123456` | `5` | 수업 실습 예시 1 |
| `20` | `2` | 수업 실습 예시 2 |
| `5` | `0` | 10보다 작은 한 자리 수 → `5 / 10 = 0`, `0 % 10 = 0` (자연스럽게 0 반환) |

---

## 2. 자릿수 분리 원리와 두 가지 수학적 해법

![tensDigit(45345) 자릿수 분리 연산 흐름과 예외 처리(try-catch)](images/tens-digit-flow.svg)

자바에서 정수(`int`)끼리의 나눗셈(`/`)은 **소수점 이하를 버리는 정수 나눗셈(Truncating Division)**이다. 이 성질과 나머지 연산(`%`)을 조합하면 두 가지 동치 해법을 얻을 수 있다.

### ① 방법 1 (수업 정석): `(num / 10) % 10`

1. **`num / 10`**: 일의 자리를 절삭해 원래의 10의 자리가 새로운 1의 자리로 내려오게 한다 (`45345 / 10 = 4534`).
2. **`% 10`**: 10으로 나눈 나머지를 취해 맨 끝(1의 자리) 숫자를 추출한다 (`4534 % 10 = 4`).

```java
static int tensDigit(int num) {
    int value = (num / 10) % 10; // 또는 value = num / 10; value = value % 10;
    return value;
}
```

### ② 방법 2 (필기 퀴즈 변형): `(num % 100) / 10`

1. **`num % 100`**: 하위 두 자리(10의 자리와 1의 자리)만 남긴다 (`3572 % 100 = 72`).
2. **`/ 10`**: 10으로 나누어 몫인 10의 자리를 추출한다 (`72 / 10 = 7`).

> ⚠ **주의 — 손코딩(필기 시험) 자주 틀리는 실수 2가지**:
> 1. **변수 타입 선언 누락**: `value = (num / 10) % 10;`처럼 `int` 선언을 빠뜨리면 컴파일 오류이다. 반드시 **`int value = ...;`**로 선언한다.
> 2. **제수(Divisor) 오기**: `(num % 100) / 10`을 급히 쓰다 `/ 2` 등으로 잘못 적지 않도록 실제 숫자(`3572 → 72 → 7`)로 반드시 검산한다.

### ③ ★ 자료구조 관점의 경계값(Edge Case)과 복잡도 분석

- **음수 입력 함정**: 자바의 `%` 연산자는 피제수(왼쪽 숫자)의 부호를 따른다.
  - `(-45 / 10) % 10`은 `(-4) % 10 = -4`가 되어 자릿수(`4`)가 음수로 반환된다.
  - ⚠ 그렇다면 `Math.abs(num)`을 **먼저** 호출하면 완벽할까? **`num = Integer.MIN_VALUE` (`-2,147,483,648`)**일 때 `Math.abs(Integer.MIN_VALUE)`는 32비트 `int` 표현 범위를 초과해 오버플로우로 그대로 음수가 남는다!
  - ✅ **가장 안전한 해법**: 먼저 10으로 나누어 크기를 줄인 뒤 절댓값을 취한다!
    ```java
    public static int tensDigit(int num) {
        return Math.abs((num / 10) % 10); // Integer.MIN_VALUE(-2147483648) -> Math.abs(-4) = 4 ✅
    }
    ```
- **복잡도 분석**: 입력 크기에 무관하게 나눗셈 1회 + 나머지 1회만 수행하므로 **시간 복잡도 $O(1)$, 공간 복잡도 $O(1)$**이다.

---

## 3. ★ 예외 처리 실습: `throws Exception` vs `try - catch`

1주차 실습에서는 `int i = 20; System.out.println(tensDigit(i / 0));`을 실행해 **0으로 나누기(`ArithmeticException: / by zero`)** 상황을 직접 실험했다.

### ① `throws Exception`만 붙이면 왜 멈추는가?

```java
// ❌ throws Exception은 예외를 "처리"하는 것이 아니라 호출자(JVM)에게 "떠넘기는" 선언이다!
public static void main(String[] args) throws Exception {
    int i = 20;
    System.out.println(tensDigit(i / 0)); // Exception in thread "main" java.lang.ArithmeticException: / by zero
}
```

- `throws`는 해당 메소드 안에서 발생한 예외를 **상위 호출자에게 위임**할 뿐, 직접 복구하는 코드가 없으므로 결국 JVM까지 올라가 동일한 예외 메시지를 출력하고 비정상 종료된다.

### ② `try - catch`로 안전하게 포착하기

```java
public static void main(String[] args) {
    try {
        int i = 20;
        // 0으로 나누면 ArithmeticException이 발생해 즉시 catch 블록으로 점프한다.
        System.out.println(tensDigit(i / 0));
    } catch (ArithmeticException e) {
        System.out.println("에러 발생: " + e.toString());
    }
    System.out.println("예외 처리 후 다음 단계 정상 진행");
}
```

- **`try { ... }`**: 예외가 발생할 수 있는 위험한 코드를 감싼다.
- **`catch (예외타입 e) { ... }`**: 예외 발생 시 프로그램이 강제 종료되지 않도록 수습하며, `e.toString()`으로 예외 클래스와 원인을 확인할 수 있다.
- **실무 활용 상황**: 사용자가 숫자 대신 문자를 입력할 때, 0으로 나눗셈이 발생할 때, 네트워크 연결이 갑자기 끊길 때 등 통제 불가능한 외부 오류로부터 시스템 중단을 방어한다.

---

## 4. 실행 가능한 리팩터링 코드

매직 넘버(`10`, `100`) 상수화, 음수·`Integer.MIN_VALUE` 경계값 검증, `try-catch` 복구 데모를 포함한 전체 코드는 [code/TensDigit.java](code/TensDigit.java)에서 확인할 수 있다.

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍 (연산자 원리)**: [2-5. 수식과 산술 연산자](../../java-programming/week02-basics/1-lecture/2-5-expressions-arithmetic-operators.md) — 정수 나눗셈 절삭과 `%` 연산자의 부호 규칙을 자세히 다룬다.
- **자료구조 (예외 처리 · 좋은 코드 원칙)**: [1-4. 자료구조를 위한 자바 복습 (`throw` vs `throws`)](../../data-structures/week01-intro/1-4-java-review.md) · [1-3. 알고리즘의 성능 분석 ($O(1)$ 상수 시간)](../../data-structures/week01-intro/1-3-algorithm-performance.md) · [과제 1: 상수화와 경계값 검증 원칙](../../data-structures/assignments/hw1-basics/README.md).

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 정수의 <strong>백(100)의 자리</strong> 숫자를 구하는 식을 <code>/</code>와 <code>%</code>로 작성하시오. (단, <code>num = 45345</code>일 때 결과는 <code>3</code>)</summary>

- **정답**: `Math.abs((num / 100) % 10)` *(또는 `Math.abs((num % 1000) / 100)`)*
- **해설**: 10의 $k$승 자리($10^k$) 숫자를 추출하는 일반식은 `Math.abs((num / 10^k) % 10)`이다. 백의 자리는 $k = 2$이므로 100으로 나눈 뒤 10으로 나눈 나머지를 구한다.

</details>

<details>
<summary><strong>Q2.</strong> <code>main()</code> 선언부에 <code>throws Exception</code>을 추가했는데도 <code>20 / 0</code> 실행 시 프로그램이 비정상 종료되는 이유는 무엇인가?</summary>

- **정답**: `throws`는 예외를 처리(복구)하는 문법이 아니라 호출자에게 책임을 위임하는 선언이기 때문이다.
- **해설**: `main()`의 호출자는 JVM이므로, `main()`에서 처리되지 않은 예외가 JVM으로 전달되면 JVM의 기본 예외 처리기가 스택 트레이스를 출력하고 프로세스를 종료한다. 복구하려면 `try-catch`로 직접 포착해야 한다.

</details>

---

[🏠 1주차 학습 가이드](README.md) · [1-1](1-1-java-fundamentals.md) · [1-2](1-2-oop-classes-and-interfaces.md) · **[📖 1-3](1-3-tens-digit.md)**

[◀ 1-2. 객체지향 프로그래밍(OOP) · 클래스 · 인터페이스](1-2-oop-classes-and-interfaces.md) · 다음: [2주차: For-loop Star & firstDigit ▶](../week02-for-loop-star/README.md)
