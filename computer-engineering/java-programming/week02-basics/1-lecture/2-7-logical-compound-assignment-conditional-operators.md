# 2-7. 수식 3: 논리 연산자 · 축약 대입 연산자 · 조건 연산자

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2-6. 수식 2: 비트 연산자 · 관계 연산자](2-6-bitwise-relational-operators.md) · 다음: [2주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/LogicOperation.java`](code/LogicOperation.java), [`code/IncDecOperation.java`](code/IncDecOperation.java), [`code/ConditionOperation.java`](code/ConditionOperation.java), [`4-assignment/expressions/Quadrant.java`](../4-assignment/expressions/Quadrant.java)

---

## 1. 논리 연산자

`조건식1 논리연산자 조건식2` 또는 `논리연산자 조건식` 형태로 쓴다.

| e1 | e2 | e1 && e2 | e1 \|\| e2 | e1 ^ e2 | !e1 |
|:-:|:-:|:-:|:-:|:-:|:-:|
| true | true | true | true | false | false |
| true | false | false | true | true | false |
| false | true | false | true | true | true |
| false | false | false | false | false | true |

- `&&` (AND): 둘 다 true일 때만 true
- `||` (OR): 하나라도 true이면 true
- `^` (XOR): 둘이 다르면 true
- `!` (NOT): 반대로

### 단축 평가 (Short-circuit)

```mermaid
flowchart LR
    subgraph AND["e1 && e2"]
        a1{"e1"} -->|false| af["결과 false<br/>(e2 계산 안 함)"]
        a1 -->|true| a2{"e2"} --> ar["결과 = e2"]
    end
    subgraph OR["e1 || e2"]
        o1{"e1"} -->|true| ot["결과 true<br/>(e2 계산 안 함)"]
        o1 -->|false| o2{"e2"} --> orr["결과 = e2"]
    end
```

- `&&`는 왼쪽이 false이면, `||`는 왼쪽이 true이면 오른쪽을 **아예 계산하지 않는다**. 결과가 이미 정해졌기 때문이다.
- 그래서 `(x != 0 && 10 / x > 1)`처럼 오른쪽 계산이 위험한 경우를 막을 수 있다. x가 0이면 나눗셈을 하지 않는다.
- `&`, `|`를 boolean에 쓰면 단축 평가 없이 양쪽을 모두 계산한다.

### 논리식 해석 예

| 논리식 | 의미 |
|---|---|
| `(x >= 10) \|\| (x < 30)` | x에 어떤 값이 들어가도 **항상 참**이다. |
| `!(x == 20) && !(x == 30)` | `(x != 20) && (x != 30)`과 같다. |
| `!(x > 20)` | `x <= 20`과 같다. |
| `(year % 4 == 0 && year % 100 != 0) \|\| (year % 400 == 0)` | 윤년 조건이다. |

- `&&`가 `||`보다 우선순위가 높다. 그래서 `ave >= 3.0 && (toefl >= 300 || toefl <= 700)`에서 괄호를 빼면 의미가 달라지므로 괄호가 꼭 필요하다.
- 문제: [`2-quiz/ExpressionQuiz.java`](../2-quiz/ExpressionQuiz.java) 2·5번

### [실습] 논리 연산자

```java
public class LogicOperation {
    public static void main(String[] args) {
        int x = 3, y = 9;
        System.out.println("논리 AND 테스트");
        System.out.println((x < y) + ", " + (x > 0) + " : " + (x < y && x > 0));
        System.out.println((x > y) + ", " + (x > 0) + " : " + (x > y && x > 0));
        System.out.println((x < y) + ", " + (x < 0) + " : " + (x < y && x < 0));
        System.out.println((x > y) + ", " + (x < 0) + " : " + (x > y && x < 0));
        System.out.println("논리 OR 테스트");
        System.out.println((x < y) + ", " + (x > 0) + " : " + (x < y || x > 0));
        System.out.println((x > y) + ", " + (x > 0) + " : " + (x > y || x > 0));
        System.out.println((x < y) + ", " + (x < 0) + " : " + (x < y || x < 0));
        System.out.println((x > y) + ", " + (x < 0) + " : " + (x > y || x < 0));
        System.out.println("논리 XOR 테스트");
        System.out.println((x < y) + ", " + (x > 0) + " : " + (x < y ^ x > 0));
        System.out.println((x > y) + ", " + (x > 0) + " : " + (x > y ^ x > 0));
        System.out.println((x < y) + ", " + (x < 0) + " : " + (x < y ^ x < 0));
        System.out.println((x > y) + ", " + (x < 0) + " : " + (x > y ^ x < 0));
        System.out.println("논리 NOT 테스트");
        System.out.println((x < y) + " : " + !(x < y));
        System.out.println((x > y) + " : " + !(x > y));
    }
}
```

> ⚠ **주의:** 문자열과 이어 붙일 때 `(x < y)`처럼 괄호를 꼭 친다. 괄호가 없으면 `+`가 `<`보다 먼저 계산되어 `"문자열" + x`가 된 뒤 `<` 비교를 하게 되고, 컴파일 에러가 난다.

---

## 2. 축약(복합) 대입 연산자

코드를 짧게 쓸 때 자주 사용한다.

| 축약 대입 | 의미 | 축약 대입 | 의미 |
|---|---|---|---|
| `a += b;` | `a = a + b;` | `a &= b;` | `a = a & b;` |
| `a -= b;` | `a = a - b;` | `a \|= b;` | `a = a \| b;` |
| `a *= b;` | `a = a * b;` | `a ^= b;` | `a = a ^ b;` |
| `a /= b;` | `a = a / b;` | `a >>= b;` | `a = a >> b;` |
| `a %= b;` | `a = a % b;` | `a >>>= b;` | `a = a >>> b;` |
| `a <<= b;` | `a = a << b;` | | |

- 축약 대입은 **자동으로 강제 형변환**을 해 준다. `byte b = 10; b += 5;`는 문제없다. 하지만 `b = b + 5;`는 결과가 int이므로 컴파일 에러이다.
- `x *= y + 1`은 `x = x * (y + 1)`이다. 오른쪽 전체가 먼저 계산된다.

---

## 3. 증감 연산자

정수형 변수의 값을 1 증가시키거나 감소시키는 연산자이다.

| 연산자 | 동작 |
|---|---|
| `++a` | a를 **증가시킨 후** a를 사용 (전위) |
| `a++` | a를 **사용한 후** a를 증가 (후위) |
| `--a` | a를 **감소시킨 후** a를 사용 (전위) |
| `a--` | a를 **사용한 후** a를 감소 (후위) |

```java
int a = 3;
int b = 0;
int c;
c = ++a + b;   // a = a + 1;  c = a + b;   → a=4, c=4
c = a++ + b;   // c = a + b;  a = a + 1;   → c=4, a=5
++a;           // 단독으로 쓰면 결과는 a++ 와 같다
// 감소 연산자도 같은 방식
```

![전위 증가와 후위 증가](images/pre-post-increment.svg)

### [실습] 증감 연산자

```java
public class IncDecOperation {
    public static void main(String[] args) {
        int a, b, c, d;
        a = 3; b = 5; c = 6;
        d = a++ + b++ - c--;      // 3 + 5 - 6 = 2
        System.out.println("a=" + a + " b=" + b + " c=" + c + " d=" + d);
        a = 3; b = 5; c = 6;
        d = ++a + ++b - --c;      // 4 + 6 - 5 = 5
        System.out.println("a=" + a + " b=" + b + " c=" + c + " d=" + d);
        a = 3; b = 5; c = 6;
        d = ++a + b++ - --c;      // 4 + 5 - 5 = 4
        System.out.println("a=" + a + " b=" + b + " c=" + c + " d=" + d);
    }
}
```

```
a=4 b=6 c=5 d=2
a=4 b=6 c=5 d=5
a=4 b=6 c=5 d=4
```

- a, b, c의 최종값은 세 경우 모두 같다. 차이는 수식 안에서 **증감 전 값을 쓰느냐, 증감 후 값을 쓰느냐**뿐이다.

`x = 5, y = 3, z = 2`일 때 결과는 다음과 같다(퀴즈 1번).

| 수식 | 결과 |
|---|---|
| `z = ++x + ++y;` | x=6, y=4, z=10 |
| `z = x++ + ++y;` | x=6, y=4, z=9. 후위 `x++`는 기존 값 5를 수식에 쓴 뒤에 증가한다. |

- 피연산자는 항상 **왼쪽(x)부터** 평가된다. 자세한 내용은 [2-5 노트](2-5-expressions-arithmetic-operators.md)를 보라.
- 문제: [`2-quiz/ExpressionQuiz.java`](../2-quiz/ExpressionQuiz.java)

---

## 4. 조건 연산자 `?:`

- 연산자 중 유일한 **삼항** 연산자이다.
- `조건 ? 피연산자1 : 피연산자2` 형태로 쓴다.
- 조건이 true이면 피연산자1, false이면 피연산자2가 결과가 된다.
- 간단한 if-else를 한 줄로 줄일 수 있다.

```java
a   = c > 0 ? 1 : 0;   // c 가 0 보다 크면 1, 아니면 0 을 a 에 대입
max = a > b ? a : b;   // a, b 중 최대값
abs = a > 0 ? a : -a;  // a 의 절대값
```

> ⚠ **주의: 조건 연산자의 결합 방향**
> - 조건 연산자는 대입 연산자처럼 **오른쪽 → 왼쪽**으로 결합한다. `a ? b : c ? d : e`는 `a ? b : (c ? d : e)`로 해석한다.
> - 중첩해서 쓸 수 있지만 가독성을 위해 괄호를 치는 편이 좋다.
> - 연산자 우선순위 표는 [2-5 노트](2-5-expressions-arithmetic-operators.md)를 보라.

조건 연산자를 중첩하면 사분면도 판별할 수 있다.

```java
int quadrant = (x > 0) ? ((y > 0) ? 1 : 4) : ((y > 0) ? 2 : 3);
```

- 예제: [`4-assignment/expressions/Quadrant.java`](../4-assignment/expressions/Quadrant.java)

### [실습] 조건 연산자

```java
import java.util.Scanner;

public class ConditionOperation {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("첫 번째 숫자 (음수도 가능) >> ");
        int s1 = sc.nextInt();
        System.out.println("두 번째 숫자 (음수도 가능) >> ");
        int s2 = sc.nextInt();
        sc.close();
        s1 = s1 > 0 ? s1 : -s1;          // s1 의 절대값
        s2 = s2 > 0 ? s2 : -s2;          // s2 의 절대값
        int sum = s1 + s2;
        int max = s1 > s2 ? s1 : s2;
        System.out.println("절대값 합 : " + sum);
        System.out.println("절대값 최대 : " + max);
    }
}
```

```
첫 번째 숫자 (음수도 가능) >>
-3
두 번째 숫자 (음수도 가능) >>
5
절대값 합 : 8
절대값 최대 : 5
```

---

## 더 알아보기: 단축 평가와 증감 연산자의 함정

### 단축 평가 (short-circuit evaluation)

| 연산자 | 왼쪽 값 | 오른쪽 계산 |
|---|---|---|
| `A && B` | `false` | **하지 않는다** (결과가 이미 `false`) |
| `A \|\| B` | `true` | **하지 않는다** (결과가 이미 `true`) |
| `A & B`, `A \| B` | 상관없음 | 항상 한다 |

- 오른쪽 식에 `++x` 같은 **부수 효과**가 있으면 `&&`와 `&`의 결과가 달라진다.
- 단축 평가를 이용하면 안전 검사를 앞에 둘 수 있다. `if (s != null && s.length() > 0)` — `s`가 `null`이면 뒤의 `s.length()`를 부르지 않아 `NullPointerException`을 피한다. 순서를 바꾸면 위험하다.

### 증감 연산자의 함정

- `i = i++;`의 결과는 `i`가 **그대로**이다. `i++`는 원래 값(5)을 결과로 내고 `i`를 6으로 만든 뒤, 대입이 그 결과값 5를 다시 넣기 때문이다.
- 한 식에서 같은 변수를 여러 번 증감하면 왼쪽부터 차례로 계산한다. `j = 3; k = j++ + j++ + j;` → 3 + 4 + 5 = 12, `j`는 5
- 이런 코드는 읽기 어렵고 실수하기 쉬우므로 실제로는 증감을 **한 문장에 하나만** 쓴다. 시험에서는 계산 순서를 묻는 문제로 자주 나온다.

### 조건 연산자 중첩

`조건 ? 값1 : 값2`는 if-else를 식으로 쓴 것이다. 오른쪽부터 결합하므로 `a ? b : c ? d : e`는 `a ? b : (c ? d : e)`이다.

```java
String g = score >= 90 ? "A" : score >= 80 ? "B" : "C";   // else if 처럼 읽는다
```

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
int a = 5;
int b = a++ * 2 + --a;
System.out.println("a=" + a + " b=" + b);
```

<details><summary>풀이</summary>

`a=5 b=15`

`a++`는 5를 쓰고 a를 6으로, `--a`는 a를 5로 줄인 뒤 5를 쓴다. b = 5 × 2 + 5 = 15

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
int i = 10;
int j = i-- - --i;
System.out.println(i + " " + j);
```

<details><summary>풀이</summary>

`8 2` — `i--`는 10을 쓰고 i는 9, `--i`는 8로 줄인 뒤 8을 쓴다. j = 10 - 8 = 2

</details>

**03.** `int x = 0;`일 때 다음 두 문장의 차이를 쓰시오.

```java
if (x != 0 && 10 / x > 1) System.out.println("A");
if (x != 0 & 10 / x > 1) System.out.println("B");
```

<details><summary>풀이</summary>

첫 줄은 `&&`의 **단축 평가**로 왼쪽이 `false`이면 오른쪽을 계산하지 않아 아무것도 출력하지 않는다. 둘째 줄의 `&`는 양쪽을 모두 계산하므로 `10 / 0`에서 `ArithmeticException`이 난다.

</details>

**04.** `int x = 1;`일 때 `x += 3.7;`과 `x = x + 3.7;`의 차이를 쓰시오.

<details><summary>풀이</summary>

`x += 3.7;`은 `x = (int) (x + 3.7);`로 자동 형변환되어 x는 4가 된다. `x = x + 3.7;`은 `double`을 `int`에 넣으므로 컴파일 오류이다.

</details>

**05.** 조건 연산자를 써서 정수 `n`이 짝수이면 `"짝수"`, 홀수이면 `"홀수"`를 변수 `s`에 넣는 문장을 쓰시오.

<details><summary>풀이</summary>

`String s = (n % 2 == 0) ? "짝수" : "홀수";`

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
int x = 7, y = 2;
double d = x / y;
System.out.println(d + " " + x % y + " " + (double) x / y);
```

<details><summary>풀이</summary>

`3.0 1 3.5` — `x / y`는 정수 나눗셈(`3`)을 한 뒤 `double`로 바뀐다. `(double) x / y`는 `x`를 먼저 실수로 바꾸므로 `3.5`가 된다.

</details>

**07.** 다음 코드를 실행한 뒤 `a`의 값을 쓰시오.

```java
int a = 10;
a += a++ + ++a;
```

<details><summary>풀이</summary>

`32` — `a += 식`은 `a = a + (식)`이고 왼쪽 `a`(10)를 먼저 읽는다.

| 계산 단계 | 값 | 연산 후 `a` |
|---|:-:|:-:|
| 왼쪽 `a` 읽기 | 10 | 10 |
| `a++` (후위) | 10 | 11 |
| `++a` (전위) | 12 | 12 |
| `10 + (10 + 12)` 대입 | **32** | **32** |

</details>

**08.** 다음 코드의 실행 결과를 쓰시오.

```java
char c = 'A';
c += 2;
System.out.println(c + 1);
System.out.println(c);
```

<details><summary>풀이</summary>

```text
68
C
```

`c += 2`는 자동 형변환되어 `'C'`(유니코드 67)가 된다. `c + 1`은 `int` 연산이라 `67 + 1 = 68`이 출력된다.

</details>

---

## 2주차 핵심 요약 및 함정

- ⚠ **문자열 연결 순서**: `"1+2=" + 1 + 2`는 왼쪽부터 문자열 연결이 일어나 `"1+2=12"`가 된다. 덧셈을 먼저 하려면 `"1+2=" + (1 + 2)`.
- ⚠ **정수 나눗셈과 나머지**: `7 / 2 = 3`(소수점 버림), `%`의 부호는 **왼쪽 피연산자**를 따른다(`-7 % 2 = -1`).
- ⚠ **축약 대입의 자동 형변환**: `x += 3.7`은 `x = (int) (x + 3.7)`로 자동 형변환되지만, `x = x + 3.7`은 컴파일 오류이다.
- ⚠ **자주 틀리는 컴파일 오류**: 초기화하지 않은 지역 변수 사용, 자료형 범위를 넘는 리터럴, `float f = 3.14;`(`double` 리터럴 → `3.14f` 필요).

---

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2-6. 수식 2: 비트 연산자 · 관계 연산자](2-6-bitwise-relational-operators.md) · 다음: [2주차 강의 예제 코드 ▶](code/README.md)
