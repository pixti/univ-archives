# 2-5. 수식 1: 수식 · 산술 연산자

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2-4. 변수와 자료형 4: 대입문 실습 · 자료형 변환 · 사용자 정의 자료형](2-4-assignment-practice-type-casting-user-defined-types.md) · 다음: [2-6. 수식 2: 비트 연산자 · 관계 연산자 ▶](2-6-bitwise-relational-operators.md)

> 관련 코드: [`code/IntegerToTime.java`](code/IntegerToTime.java), [`code/SumNAvg.java`](code/SumNAvg.java), [`code/Overflow.java`](code/Overflow.java), [`2-quiz/ExpressionQuiz.java`](../2-quiz/ExpressionQuiz.java)

---

## 1. 수식 (Expression)

- 대입 연산자의 오른쪽에는 변수와 상수 말고도 **수식**이 올 수 있다.
- 수식은 **피연산자**와 **연산자**가 결합한 것이다.
- 피연산자는 연산(계산)의 대상이다. 값, 변수, 또는 수식이 피연산자가 될 수 있다.

| 종류 | 형태 | 예 |
|---|---|---|
| 단항 연산자 | `연산자 피연산자` 또는 `피연산자 연산자` | `-x`, `!b`, `x++` |
| 이항 연산자 | `피연산자1 연산자 피연산자2` | `a + b` |
| 삼항 연산자 | `피연산자1 ? 피연산자2 : 피연산자3` | `a > b ? a : b` |

---

## 2. 연산자 우선순위 (위쪽일수록 먼저 계산)

| 순위 | 연산자 | 종류 |
|:-:|---|---|
| 1 | `expr++` `expr--` | 후위(postfix) 단항 |
| 2 | `++expr` `--expr` `+expr` `-expr` `~` `!` | 전위(prefix) 단항 |
| 3 | `*` `/` `%` | 곱셈 · 나눗셈 · 나머지 |
| 4 | `+` `-` | 덧셈 · 뺄셈 |
| 5 | `<<` `>>` `>>>` | 시프트 |
| 6 | `<` `>` `<=` `>=` `instanceof` | 관계 |
| 7 | `==` `!=` | 동일 |
| 8 | `&` | 비트 AND |
| 9 | `^` | 비트 XOR |
| 10 | `\|` | 비트 OR |
| 11 | `&&` | 논리 AND |
| 12 | `\|\|` | 논리 OR |
| 13 | `? :` | 삼항(조건) |
| 14 | `=` `+=` `-=` `*=` `/=` `%=` `&=` `^=` `\|=` `<<=` `>>=` `>>>=` | 대입 |

### Python과 다른 점

- Python의 **지수 연산자 `**`** 와 **정수 나눗셈 연산자 `//`** 는 자바에 없다.
  - 거듭제곱은 `Math.pow(a, b)`나 `x * x * x`로 계산한다.
  - 정수끼리의 `/`는 원래 정수 나눗셈이다.
- `++` `--` `>>>` `instanceof` `?:` 등은 Python에 없고 Java에만 있는 연산자이다.

### 수학 공식을 수식으로 옮기기

**2차 방정식의 근** ([`3-practice/expressions/QuadraticEquation.java`](../3-practice/expressions/QuadraticEquation.java), [`4-assignment/expressions/Polynomial.java`](../4-assignment/expressions/Polynomial.java))

- 근의 공식 `(-b ± √(b² - 4ac)) / 2a`를 그대로 수식으로 옮긴다. 제곱근은 `Math.sqrt()`로 구한다.
- `import java.lang.Math;`는 쓰지 않아도 된다. `java.lang`은 기본으로 import되는 패키지이다.

> ⚠ **주의**
> - `^`는 거듭제곱이 아니라 **비트 XOR**이다. `b^2`가 아니라 `b*b`로 써야 한다.
> - `(-b + tmp) / 2*a`로 쓰면 "2로 나눈 다음 a를 곱하는" 계산이 된다. 반드시 `(2*a)`처럼 괄호를 친다.

**복리 계산** ([`3-practice/expressions/Savings.java`](../3-practice/expressions/Savings.java))

- 원금 x는 1년 뒤 `x + x*r`가 된다.
- 2년 뒤에는 그 금액을 다시 원금으로 삼아 `(x + x*r) + (x + x*r)*r` = `x * (1 + r) * (1 + r)`가 된다.

## 3. 결합 법칙 (Associativity)

- 연산은 우선순위에 따라 진행한다.
- 우선순위가 같으면 **결합 법칙**에 따라 처리한다.
  - **대입 연산자를 뺀 모든 이항 연산자**는 왼쪽 → 오른쪽으로 연산한다.
  - **단항(unary) 연산자, 삼항 연산자, 대입 연산자**는 오른쪽 → 왼쪽으로 연산한다.

```java
x = y - 3 + z;       // ① y - 3   ② (①) + z   ③ x = (②)
x = y - (3 + z);     // ① 3 + z   ② y - (①)   ③ x = (②)
```

### 피연산자 평가 순서

자바는 연산자 우선순위와 별개로 **피연산자(항)를 무조건 왼쪽에서 오른쪽으로 평가**한다. `x = 5, y = 3`일 때 `z = ++x + ++y;`는 다음 순서로 실행된다.

1. 왼쪽 항 `++x`를 먼저 계산한다 → 6
2. 오른쪽 항 `++y`를 계산한다 → 4
3. 덧셈 `6 + 4` = 10
4. 우선순위가 가장 낮은 `=`가 마지막에 실행되어 z에 10이 저장된다.

- C/C++은 컴파일러에 따라 오른쪽 항을 먼저 계산하기도 한다. 자바는 어디서 실행해도 결과가 같도록 왼쪽부터 처리하는 것을 언어 스펙으로 정해 두었다.

### 결합 방향의 예

| 수식 | 실행 순서 |
|---|---|
| `x += y -= 2;` | 오른쪽의 `y -= 2`가 먼저 실행된다(대입 연산자는 오른쪽 → 왼쪽). |
| `x = y = z % w` | `%` → 오른쪽 `=` → 왼쪽 `=` |
| `x % y / z * w` | 우선순위가 같으므로 왼쪽부터 `%` → `/` → `*` |

- 문제: [`2-quiz/ExpressionQuiz.java`](../2-quiz/ExpressionQuiz.java) 1·3번 (우선순위 · 결합 순위 참고표 포함)

---

## 4. 산술 연산자

| 연산자 | 의미 | 예 (`int`) |
|---|---|---|
| `+` | 덧셈 | `7 + 2` → 9 |
| `-` | 뺄셈 | `7 - 2` → 5 |
| `*` | 곱셈 | `7 * 2` → 14 |
| `/` | 나눗셈 (정수끼리는 **몫**) | `7 / 2` → 3 |
| `%` | 나머지 | `7 % 2` → 1 |

### 산술 연산 시 주의할 것

**① 실수형 수식을 정수형 변수에 저장하는 경우**
```java
float x = 2.0f, y = 3.0f;
int z = (int) (y / x);   // 1.5 가 아닌 1 이 저장된다
```

**② 정수끼리 나눈 결과를 실수형 변수에 저장하는 경우**
```java
int x = 2, y = 3;
double z = y / x;        // 1.5 가 아닌 1.0 이 저장된다 (정수 나눗셈 3/2=1 이 먼저 일어남)
```

**③ 원하는 값을 정확히 저장하려면** 나누기 **전에** 피연산자 하나를 실수로 바꾼다.
```java
double z = (double) y / x;   // 1.5   ← 형변환이 / 보다 우선순위가 높다
double z = y / (double) x;   // 1.5

// 주의! 이미 계산된 정수값 1 을 1.0 으로 바꿔주는 것에 불과!
double z = (double) (y / x); // 1.0
```

> ⚠ **주의:** 평균을 구할 때 `sum / 4`는 정수 나눗셈이라 소수점이 버려진다. `sum / 4.0`이나 `(double) sum / 4`로 써야 한다. → [`4-assignment/expressions/AverageScore.java`](../4-assignment/expressions/AverageScore.java)

---

## 5. [실습] 양의 정수를 시·분·초로 변환하기

입력이 `3665`이면 `1시 1분 5초`, `65`이면 `0시 1분 5초`를 출력한다.

```java
import java.util.Scanner;

public class IntegerToTime {
    public static void main(String[] args) {
        System.out.println("숫자 입력 >> ");
        Scanner sc = new Scanner(System.in);   // Scanner 객체 생성
        int i = sc.nextInt();                  // 정수 입력
        sc.close();                            // 사용 후 꼭! 닫아줌
        int hour = i / 3600;                   // 1시간 = 3600초
        int remain = i % 3600;                 // 시간을 빼고 남은 초
        int minute = remain / 60;
        int second = remain % 60;
        System.out.println(hour + "시 " + minute + "분 " + second + "초");
    }
}
```

입력이 3665일 때의 계산 과정은 다음과 같다.

1. `hour = 3665 / 3600` = 1
2. `remain = 3665 % 3600` = 65 (1시간을 빼고 남은 초)
3. `minute = 65 / 60` = 1
4. `second = 65 % 60` = 5

- `/`로 몫을 구하고 `%`로 나머지를 넘기는 패턴은 과제 [`DigitSplit.java`](../4-assignment/expressions/DigitSplit.java)(자릿수 분리)와 실습 [`TimeToSeconds.java`](../3-practice/expressions/TimeToSeconds.java)에서도 쓴다.

## 6. [실습] 학생 3명의 성적을 입력받아 총점과 평균 구하기

```java
import java.util.Scanner;

public class SumNAvg {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("첫 번째 성적 >> ");
        int s1 = sc.nextInt();
        System.out.println("두 번째 성적 >> ");
        int s2 = sc.nextInt();
        System.out.println("세 번째 성적 >> ");
        int s3 = sc.nextInt();
        sc.close();
        int sum = s1 + s2 + s3;
        double avg = sum / 3.0;        // 3 이 아니라 3.0 으로 나눠야 실수 나눗셈
        System.out.println("합 : " + sum);
        System.out.println("평균 : " + avg);
    }
}
```

---

## 7. 오버플로우와 언더플로우

- 자료형마다 저장할 수 있는 값의 범위가 정해져 있다.
- 값이 범위보다 크거나(**오버플로우**) 작으면(**언더플로우**) 엉뚱한 결과가 나온다. 값이 반대쪽 끝으로 돌아간다.
- 각 기본형의 대응 클래스(Wrapper Class)는 최대값 `MAX_VALUE`와 최소값 `MIN_VALUE`를 정적(static) 필드로 제공한다.

| 자료형 | 대응 클래스 | 자료형 | 대응 클래스 |
|---|---|---|---|
| `boolean` | `Boolean` | `byte` | `Byte` |
| `char` | `Character` | `short` | `Short` |
| `int` | `Integer` | `long` | `Long` |
| `float` | `Float` | `double` | `Double` |

```java
public class Overflow {
    public static void main(String[] args) {
        int x = Integer.MAX_VALUE;   // int 형의 최대값
        int y = Integer.MIN_VALUE;   // int 형의 최소값
        System.out.println("x = " + x);
        System.out.println("y = " + y);
        int w = x + 1;               // 오버플로우
        int z = y - 1;               // 언더플로우
        System.out.println("w = " + w);
        System.out.println("z = " + z);
    }
}
```

```
=== 결과 ===
x = 2147483647
y = -2147483648
w = -2147483648
z = 2147483647
```

![int의 오버플로우와 언더플로우](images/overflow-circle.svg)

---

## 더 알아보기: 연산자 우선순위와 0으로 나누기

### 우선순위 요약 (위가 먼저)

| 순위 | 연산자 | 결합 방향 |
|---|---|---|
| 1 | `()` `[]` `.` | → |
| 2 | 단항 `++` `--` `+` `-` `!` `~` `(형변환)` | ← |
| 3 | `*` `/` `%` | → |
| 4 | `+` `-` | → |
| 5 | `<<` `>>` `>>>` | → |
| 6 | `<` `>` `<=` `>=` `instanceof` | → |
| 7 | `==` `!=` | → |
| 8 | `&` → `^` → `\|` | → |
| 9 | `&&` → `\|\|` | → |
| 10 | `? :` | ← |
| 11 | `=` `+=` `-=` … | ← |

![연산자 우선순위](images/operator-precedence.svg)

- 외우기: **단항 > 산술(곱셈 > 덧셈) > 시프트 > 비교 > 비트 > 논리 > 조건 > 대입**
- 같은 순위는 결합 방향대로 계산한다. `10 / 4 * 4`는 왼쪽부터 `(10 / 4) * 4 = 8`이다. 대입은 오른쪽부터라 `a = b = 3`이 된다.
- 헷갈리면 괄호를 친다. 괄호는 계산 순서를 분명히 하고 읽기도 쉽게 한다.

### 0으로 나누기: 정수와 실수가 다르다

| 식 | 결과 |
|---|---|
| `1 / 0`, `1 % 0` (정수) | 실행 중 `ArithmeticException: / by zero` |
| `1.0 / 0` | `Infinity` |
| `-1.0 / 0` | `-Infinity` |
| `0.0 / 0.0` | `NaN` (Not a Number) |

- 정수는 무한대를 표현할 방법이 없어 예외가 나고, 실수(IEEE 754)는 무한대와 NaN을 값으로 가진다.
- `NaN`은 자기 자신과도 같지 않다(`NaN == NaN`은 `false`). 검사는 `Double.isNaN(x)`로 한다.

### 나머지 연산의 부호

`%`의 결과는 **왼쪽 피연산자의 부호**를 따른다. `a == (a / b) * b + a % b`가 항상 성립하도록 정해져 있기 때문이다.

| 식 | 몫 | 나머지 |
|---|---|---|
| `17 / 5`, `17 % 5` | 3 | 2 |
| `-17 / 5`, `-17 % 5` | -3 | -2 |
| `17 / -5`, `17 % -5` | -3 | 2 |

---

## 연습문제

**01.** 다음 식의 값을 쓰시오.

`7 / 2`, `7 % 3`, `-7 / 2`, `-7 % 3`, `7 % -3`, `7.0 / 2`, `1 + 2 * 3`, `(1 + 2) * 3`

<details><summary>풀이</summary>

`3`, `1`, `-3`, `-1`, `1`, `3.5`, `7`, `9`

정수 나눗셈은 0 쪽으로 버리고, `%`의 부호는 **왼쪽 피연산자**를 따른다.

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
System.out.println("1+2=" + 1 + 2);
System.out.println(1 + 2 + "=3");
```

<details><summary>풀이</summary>

```text
1+2=12
3=3
```

`+`는 왼쪽부터 계산한다. 문자열을 만난 뒤의 `+`는 문자열 연결이 된다.

</details>

**03.** 정수 세 개의 평균을 `int a, b, c`로 구할 때 `(a + b + c) / 3`의 문제점과 고친 식을 쓰시오.

<details><summary>풀이</summary>

정수끼리 나누므로 소수점 아래가 버려진다(예: 1, 2, 2 → 1). `(a + b + c) / 3.0` 또는 `(double) (a + b + c) / 3`으로 쓴다.

</details>

**04.** 초 단위 정수 `sec`(예: 3725)를 `1시간 2분 5초`로 바꾸는 식을 쓰시오.

<details><summary>풀이</summary>

```java
int h = sec / 3600;
int m = sec % 3600 / 60;
int s = sec % 60;
System.out.println(h + "시간 " + m + "분 " + s + "초");
```

</details>

**05.** `int x = Integer.MAX_VALUE;`일 때 `x + 1`의 값과 그 이유를 쓰시오.

<details><summary>풀이</summary>

`-2147483648`(`Integer.MIN_VALUE`). `int`의 범위를 넘으면 반대쪽 끝으로 돌아가는 **오버플로우**가 일어난다. 오류는 나지 않는다.

</details>

**06.** 다음 식의 값을 쓰시오.

1. `10 / 4 * 4 + 10 % 4`
2. `5 / 2.0 + 5 / 2`
3. `17 % 5 * 2 - 6 / 4`
4. `-17 % 5`와 `17 % -5`

<details><summary>풀이</summary>

1. `10` (2 × 4 + 2)
2. `4.5` (2.5 + 2)
3. `3` (2 × 2 - 1)
4. `-2`, `2` (나머지의 부호는 왼쪽을 따른다)

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
System.out.println(1.0 / 0 + " " + (0.0 / 0.0) + " " + (-1.0 / 0));
System.out.println(1 / 0);
```

<details><summary>풀이</summary>

첫 줄은 `Infinity NaN -Infinity`를 출력하고, 둘째 줄에서 `ArithmeticException: / by zero`가 나며 프로그램이 멈춘다. 정수의 0 나누기만 예외이다.

</details>

**08.** `Integer.MAX_VALUE * 2`의 값을 쓰고 그 이유를 쓰시오.

<details><summary>풀이</summary>

`-2` — 2147483647 × 2 = 4294967294는 `int` 범위를 넘어 2³²를 뺀 값(-2)이 된다(오버플로우).

</details>

**09.** 정수 `n`(0 이상)의 각 자릿수의 합을 구하는 코드를 `/`와 `%`를 이용해 쓰시오. 예: 1234 → 10

<details><summary>풀이</summary>

```java
int sum = 0;
while (n > 0) {
    sum += n % 10;   // 마지막 자리
    n /= 10;         // 마지막 자리 제거
}
```

</details>

**10.** 화씨 온도 `f`를 섭씨로 바꾸는 식 `C = 5 / 9 × (F - 32)`를 자바로 옮길 때 `5 / 9 * (f - 32)`가 항상 0이 되는 이유와 고친 식을 쓰시오.

<details><summary>풀이</summary>

`5 / 9`가 정수 나눗셈이라 0이 되기 때문이다. `5.0 / 9 * (f - 32)` 또는 `(f - 32) * 5 / 9.0`처럼 한쪽을 실수로 만든다.

</details>

---

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2-4. 변수와 자료형 4: 대입문 실습 · 자료형 변환 · 사용자 정의 자료형](2-4-assignment-practice-type-casting-user-defined-types.md) · 다음: [2-6. 수식 2: 비트 연산자 · 관계 연산자 ▶](2-6-bitwise-relational-operators.md)
