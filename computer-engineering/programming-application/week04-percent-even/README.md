# Week 04: 짝수 비율(percentEven) · 부동소수점 · 복리 · 비트 연산

[🏠 프로그래밍응용](../README.md) · [◀ 3주차](../week03-is-sort/README.md) · **4주차: percentEven** · [5주차 ▶](../week05-contain-string/README.md)

[◀ 3주차: isSort · 배열 뒤집기](../week03-is-sort/README.md) · 다음: [5주차: ContainString · 문자열 메소드 6종 ▶](../week05-contain-string/README.md)

프로그래밍응용(GA1007) 4주차 정리이다. 4강 교안(`4강 - percentEven.pdf`)의 **짝수 백분율 계산(`percentEven`)**, **`float` vs `double` 부동소수점 정밀도 오차 실험**, **`printf` 서식 지정자(`%.2f`, `%,.0f`)**, **복리 계산과 메소드 스코프**, 그리고 **짝수·홀수 판별에서 `% 2` vs `& 1` (비트 연산·음수 2의 보수·실수 대응)** 심화 비교까지 빠짐없이 정리하였다.

---

## 1. 실습 1: 배열 내 짝수 비율 계산 (`percentEven`)

![percentEven: 정수 나눗셈 vs float vs double 정밀도 · 짝수 판별(% 2 vs & 1)](images/percent-even-casting-and-bit.svg)

정수 배열 `int[] a`에서 짝수가 차지하는 비율(%)을 `double`로 반환하는 메소드이다.
- 실행 예: `a1 = {10, 15, 35, 20}` → `50.0`, `a2 = {8, 11, 3, 23, 33}` → `20.0`.

```java
public static double percentEven(int[] a) {
    // ⚠ 경계값 방어: 빈 배열(length == 0)이면 0.0 / 0.0 -> NaN 발생!
    if (a == null || a.length == 0) {
        return 0.0;
    }
    int count = 0;
    for (int i = 0; i < a.length; i++) {
        if (a[i] % 2 == 0) {
            count++;
        }
    }
    return (double) count / a.length * 100.0;
}
```

### ① ★ 정수 나눗셈 함정과 형변환 (Casting)

- ❌ `return count / a.length * 100.0;`
  - `count = 1`, `a.length = 5`일 때, 왼쪽부터 `int / int`가 먼저 계산되어 `1 / 5 = 0`이 된 뒤 `0 * 100.0 = 0.0`이라는 치명적 버그가 발생한다!
- ✅ `return (double) count / a.length * 100.0;`
  - 분자 `(double) count`를 먼저 실수로 변환하면, 자바의 산술 승격(Binary Numeric Promotion) 규칙에 따라 `a.length`도 자동으로 `double`로 변환되어 정확한 `20.0`이 계산된다 *(교안처럼 `(double) count / (double) a.length * 100.0`으로 양쪽을 명시해도 동일하다)*.

### ② ★ `float` vs `double` 부동소수점 정밀도 오차 (IEEE 754)

수업에서 `(float) count / (float) a.length * 100.0`으로 실행했을 때, `a2`(짝수 1/5개)의 결과가 `20.0`이 아니라 **`20.000000298023224`**로 출력되었다!

| 구분 | `float` (단정밀도, 32-bit) | `double` (배정밀도, 64-bit) |
|---|---|---|
| **IEEE 754 비트 구성** | 부호(1) + 지수(8) + 가수(23) | 부호(1) + 지수(11) + 가수(52) |
| **유효 자릿수** | 소수점 약 **7자리** | 소수점 약 **15~16자리** |
| **리터럴 표기** | 접미사 `f`/`F` 필수 (`3.14f`) | 접미사 생략 (`3.14`, **자바 기본 실수형**) |
| **`1 / 5 * 100.0` 결과** | `20.000000298023224` (근사 오차 노출!) | `20.0` (정확) |

- **오차 원인**: 컴퓨터는 소수를 2진수로 저장하므로 $1/5 = 0.2_{10} = 0.00110011\dots_2$는 무한 순환소수가 된다. 32비트 `float`로 먼저 반올림된 근사치(`0.20000000298023224f`)에 64비트 `double` 상수 `100.0`을 곱하면서 `float`가 `double`로 승격되어 오차가 그대로 드러난 것이다.
- ✅ **실무 원칙**: 특별한 메모리 제약이 없다면 자바에서는 항상 **`double`**을 기본으로 사용한다 (`Math` 클래스 메소드들도 모두 `double` 기반).

### ③ `System.out.printf()` 서식 지정자와 포맷 플래그

| 서식 지정자 | 의미 | 예시 및 출력 |
|---|---|---|
| **`%.2f`** | 소수점 아래 2자리까지 반올림해 실수 출력 | `printf("%.2f", 50.0)` → `50.00` |
| **`%,.0f`** | **`,`(Grouping Flag)**로 3자리마다 천 단위 쉼표 + 소수점 0자리(정수 형태) | `printf("%,.0f", 1050000.0)` → `1,050,000` |
| **`%d`** | 10진 정수 (Decimal) | `printf("%d년", 1)` → `1년` |
| **`%s`** | 문자열 (String) | `printf("%s", "Java")` → `Java` |
| **`%n`** | OS 독립적 줄바꿈 (`\n`보다 이식성 우수) | Windows `\r\n`, Unix `\n` 자동 대응 |

> 💡 **참고 (`Locale`과 쉼표 `,`)**: `printf`의 `,` 플래그는 운영체제의 로케일(Locale) 설정을 따른다. 한국/미국은 천 단위 구분자로 `,`를 찍지만, 독일·이탈리아 로케일에서는 `.` (`1.000.000`)을 자동으로 출력한다.

---

## 2. 실습 2: 복리 계산 프로그램과 메소드 스코프

원금 `1,000,000`원에 연이율 `5%` (`0.05`)를 5년간 복리 적용해 매년 잔액을 출력하는 문제이다.

```text
1년 후 잔액: 1,050,000 원 입니다.
2년 후 잔액: 1,102,500 원 입니다.
3년 후 잔액: 1,157,625 원 입니다.
4년 후 잔액: 1,215,506 원 입니다.
5년 후 잔액: 1,276,282 원 입니다.
```

### ① 수식 최적화와 메소드 분리

- 기본 식: `totalMoney = totalMoney + totalMoney * rate;` → 복합 대입 `totalMoney += totalMoney * rate;`
- **수학적 최적화**: $\text{totalMoney} \times (1 + \text{rate})$를 적용해 **`totalMoney *= (1 + rate);`**로 곱셈 1회·덧셈 1회로 축약할 수 있다.
- **메소드 구조와 스코프(Scope) / 값에 의한 호출(Call by Value)**:

```java
public static double getAccumulated(double totalMoney, double rate) {
    return totalMoney * (1.0 + rate);
}
```

- `main()`의 `totalMoney`와 `getAccumulated()`의 매개변수 `totalMoney`는 이름이 같더라도 **서로 다른 스택 프레임(메모리 공간)**에 존재한다. 호출 시 값이 복사되어 전달되고, 반환값을 `main()`의 `totalMoney`에 다시 대입해야 갱신된다.

---

## 3. ★ 심화: 짝수·홀수 판별 — 나머지 연산(`% 2`) vs 비트 연산(`& 1`)

*"자료구조 시간에는 `% 2`보다 비트 연산 `& 1`이 빠르다고 들었는데, 음수 홀수나 실수에서는 어떻게 다른가?"*에 대한 완벽 정리이다.

### ① 하드웨어 비용과 컴파일러 강도 감소(Strength Reduction)

- **나머지 연산 (`% 2`)**: CPU 내부에서 복잡한 나눗셈 명령(`IDIV`)을 수행해 여러 클럭 사이클이 소모된다.
- **비트 AND (`& 1`)**: 최하위 비트(LSB) 하나만 논리 게이트에 통과시키므로 **단 1클럭**에 끝난다.
- **현대 컴파일러의 한계**: 대상이 양수(unsigned)임이 보장되면 컴파일러가 `% 2`를 자동으로 `& 1`로 치환(**강도 감소**)하지만, **부호 있는 `int`에서 음수 가능성이 있으면 결과가 달라질 수 있어 함부로 치환하지 못한다!**

### ② ⚠ 음수 홀수 함정 (2의 보수 표현)

컴퓨터가 음수를 **2의 보수(Two's Complement)**로 저장하기 때문에 `-3`에 대해 두 연산 결과가 달라진다:

| 연산식 | 양수 홀수 (`3`) | 음수 홀수 (`-3`, 8비트 `1111 1101`) | 이유 |
|---|:---:|:---:|---|
| **`n % 2`** | `1` | **`-1`** | Java/C의 `%`는 **피제수(나뉘는 수)의 부호**를 유지한다! |
| **`n & 1`** | `1` | **`1`** | 오직 최하위 비트(LSB = `1`)만 검사하므로 항상 `0` 또는 `1` |

- ❌ **홀수 판별 버그**: `if (n % 2 == 1)`로 작성하면 `-3 % 2 == -1`이므로 **음수 홀수를 놓친다!**
- ✅ **안전한 관례**:
  - 홀수 판별: **`if (n % 2 != 0)`** 또는 **`if ((n & 1) == 1)`**
  - 짝수 판별: **`if (n % 2 == 0)`** 또는 **`if ((n & 1) == 0)`** *(짝수는 두 방식 모두 음수에서도 `0`이므로 안전하다!)*

### ③ 실수(`float`/`double`) 지원 여부 및 종합 비교

| 구분 | `% 2` (Modulo) | `& 1` (Bitwise AND) |
|---|---|---|
| **연산 속도** | 상대적으로 느림 (나눗셈 ALU) | 압도적으로 빠름 (단일 게이트) |
| **음수 홀수 결과** | `-1` (부호 유지) | 항상 `1` |
| **실수(`double`) 대응** | ✅ 가능 (`3.5 % 2.0 == 1.5`) | ❌ **컴파일 오류** (IEEE 754 부동소수점 비트 파괴) |
| **추천 용도** | 가독성 중시 일반 비즈니스 로직 | 극한 성능이 필요한 알고리즘 · 임베디드 |

- **복잡도 분석**: `percentEven`은 배열을 1회 순회하므로 **시간 복잡도 $O(N)$, 공간 복잡도 $O(1)$**이다.

---

## 4. 실행 가능한 리팩터링 코드

`percentEven` (`% 2` 및 `& 1` 버전), 빈 배열 경계값 방어, `float` vs `double` 오차 실측, 음수 홀수 판별 비교, 5년 복리 계산을 모두 포함한 코드는 [code/PercentEven.java](code/PercentEven.java)에서 확인할 수 있다.

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [2-2. 변수와 실수 자료형](../../java-programming/week02-basics/1-lecture/2-2-variables-and-data-types.md) · [2-4. 형변환 (Casting)](../../java-programming/week02-basics/1-lecture/2-4-assignment-practice-type-casting-user-defined-types.md) · [2-5. 산술 연산자](../../java-programming/week02-basics/1-lecture/2-5-expressions-arithmetic-operators.md) · [2-6. 비트 연산자](../../java-programming/week02-basics/1-lecture/2-6-bitwise-relational-operators.md) · [2-7. 복합 대입 연산자](../../java-programming/week02-basics/1-lecture/2-7-logical-compound-assignment-conditional-operators.md)
- **자료구조**: [1-3. 알고리즘의 성능 분석 ($O(N)$ 순회와 상수 계수 최적화)](../../data-structures/week01-intro/1-3-algorithm-performance.md) · [과제 1: `printf` 고정 폭 서식 & 경계값 검증](../../data-structures/assignments/hw1-basics/README.md)

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>percentEven(new int[]{})</code> 호출 시 경계값 검사(<code>a.length == 0</code>)를 빼먹고 <code>(double) count / a.length * 100.0</code>을 실행하면 어떤 결과가 나오는가?</summary>

- **정답**: 예외가 터지지 않고 **`NaN` (Not a Number)**이 반환된다.
- **해설**: 자바에서 정수 `0 / 0`은 `ArithmeticException`을 발생시키지만, IEEE 754 실수 연산 `0.0 / 0.0`은 예외 대신 특수 부동소수점 값인 `Double.NaN`을 반환한다. 따라서 빈 배열 가드 절이 필수이다.

</details>

<details>
<summary><strong>Q2.</strong> 배열에 음수가 포함될 수 있을 때, 홀수의 개수를 세는 조건식으로 <code>a[i] % 2 == 1</code>이 틀린 이유와 올바른 대안 2가지를 쓰시오.</summary>

- **정답**: 자바에서 음수 홀수(예: `-3`)의 `-3 % 2` 결과는 `1`이 아니라 `-1`이기 때문이다. 올바른 대안은 **`a[i] % 2 != 0`** 또는 **`(a[i] & 1) == 1`**이다.

</details>

---

[🏠 프로그래밍응용](../README.md) · [◀ 3주차](../week03-is-sort/README.md) · **4주차: percentEven** · [5주차 ▶](../week05-contain-string/README.md)
