# 4-3. 반복문 3: for 문

[🏠 4주차 학습 가이드](../README.md) · **[📖 강의 노트](4-1-while-loop.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 4-2. 반복문 2: do-while 문](4-2-do-while-loop.md) · 다음: [4-4. 반복문 4: break · continue · 이중 for · foreach ▶](4-4-break-continue-nested-for-foreach.md)

> 관련 코드: [`code/ForSum.java`](code/ForSum.java), [`code/ForScope.java`](code/ForScope.java), [`code/MultiplicationTableFor.java`](code/MultiplicationTableFor.java), [`code/Factorial.java`](code/Factorial.java), [`code/MultipleSum.java`](code/MultipleSum.java), [`code/MenuCalculatorFor.java`](code/MenuCalculatorFor.java), [`2-quiz/IterationQuiz.java`](../2-quiz/IterationQuiz.java)

---

## 1. for 문

- while 문과 함께 널리 쓰이는 반복문이다.
- **반복 횟수가 정해져 있을 때** 주로 사용한다.
- **초기식**: 반복문이 실행되기 전에 초기화해야 할 내용을 쓴다. 반복문이 실행되기 전 **딱 한 번** 실행된다.
- **조건을 만족하면 반복 내용을 실행한 후 증감식을 실행**한다.

```java
for (초기식; 반복 조건; 증감식) {
    반복 내용
}
```

| Java | Python |
|---|---|
| `for (초기식; 반복 조건; 증감식) { ... }` | `for 반복변수 in 시퀀스 :` + 들여쓰기 |

실행 순서는 다음과 같다.

```mermaid
flowchart LR
    I["① 초기식<br/>(한 번만)"] --> C{"② 반복 조건"}
    C -->|true| B["③ 반복 내용"]
    B --> U["④ 증감식"]
    U -->|"⑤ 다시 검사"| C
    C -->|false| E["종료"]
```

#### for를 while로 바꾸면

```java
초기식;
while (반복 조건) {
    반복 내용
    증감식;
}
```
while과 for는 표현력이 같다. 퀴즈 2번과 실습 반복문2는 이 대응 관계를 이용하는 문제다.

**증감식은 반복 내용 "뒤에" 실행된다.** 과제 반복문2-3번(피보나치)에서 이 순서를 착각해 `for (int c = 0; a < 5000; c = a + b)`로 쓰면 첫 반복에서 `b = c`가 0이 되어 수열이 `0 1 0 1 1 2 ...`로 틀어진다. ([`4-assignment/iteration2/FibonacciFor.java`](../4-assignment/iteration2/FibonacciFor.java))

---

## 2. 파이썬 for 문을 자바 for 문으로

파이썬으로 작성한 for 문:

```python
sum = 0
for i in range(10, 0, -1):
    sum += i
print("합 : " + str(sum))
```

위의 코드를 자바 for 문으로 코딩하면:

```java
int sum = 0;
for (int i = 10; i > 0; i--) {  // 한줄인 경우 중괄호 생략 가능
    sum += i;
}
System.out.println("합 : " + sum);   // 합 : 55
```

초기식에서 누적 변수까지 함께 선언하는 형태도 가능하다.

```java
for (int sum = 0, i = 10; i > 0; i--)
```

#### 초기식에 여러 개 쓰기

- 초기식에는 쉼표(`,`)로 여러 개를 쓸 수 있다. 위처럼 **같은 자료형의 변수 여러 개를 선언**하거나, `i = 1, factorial = 1`처럼 **식 여러 개**를 쓸 수 있다.
- 하지만 **선언과 식을 섞어 쓸 수는 없다.** `for (System.out.print("n ? "), int n = sc.nextInt(); ...)`는 컴파일 에러다. ([실습 반복문2-1번](../3-practice/iteration2/ArithmeticMeanFor.java)에서 겪은 에러)
- `for (int sum = 0, i = 10; ...)`처럼 sum을 초기식에서 선언하면 sum도 for 문 안에서만 쓸 수 있는 지역 변수가 된다. for 문이 끝난 뒤 `System.out.println("합 : " + sum);`을 쓰면 에러가 난다. 그래서 결과를 반복문 밖에서 쓰려면 sum은 for 문 **앞에서** 선언해야 한다. (다음 절)
- 반복할 문장이 하나뿐이면 중괄호를 생략할 수 있다. 다만 나중에 문장을 추가하다 실수하기 쉬우므로 붙여 두는 편이 안전하다.

---

## 3. 반복 변수의 범위

**for 문의 초기화 부분에서 선언한 반복 변수는 지역 변수이기 때문에 for 문 안에서만 사용할 수 있다.**

```java
for (int cnt = 1; cnt <= 5; cnt++) {
    System.out.println("사랑합니다.");
}
System.out.println(cnt);    // 오류
```

반복이 끝난 뒤에도 반복 변수를 쓰고 싶다면 for 문 **앞에서** 선언한다.

```java
int cnt;
for (cnt = 1; cnt <= 5; cnt++) {
    System.out.println("사랑합니다.");
}
System.out.println(cnt);    // 6
```

- 반복이 끝났을 때 cnt는 마지막으로 조건 검사에 실패한 값인 **6**이다.
- 4-4의 소수 판별(`if (i == n)`)은 이 성질을 이용한다. 반복이 끝난 뒤 i 값을 보고 break로 중간에 나왔는지 끝까지 돌았는지 판단한다. 그래서 거기서는 `int i;`를 for 앞에서 선언한다.

#### 변수를 반복문 밖에서 선언할 때와 안에서 선언할 때

- 퀴즈 3번의 강의 코드처럼 `int prod;`를 반복문 밖에서 선언하고 안에서 `prod = 1;`로 초기화하면, **반복문이 끝난 뒤에도 변수를 쓸 수 있다.**
- 반복문 안에서 선언하면 그 반복문 블록이 변수의 범위이다. 블록이 끝나면 사라지므로 밖에서 쓰면 에러이다.
- **선언**(변수를 만드는 것)과 **초기화**(값을 넣는 것)는 별개이다. 선언 위치는 "어디까지 쓸 것인가"(범위)를 정하고, 초기화 위치는 "언제 값을 리셋할 것인가"를 정한다. 안쪽 누적 변수는 어디서 선언하든 **바깥 반복이 한 번 돌 때마다 다시 초기화**해야 한다.
- 반복문 안에서 선언한다고 매번 메모리를 새로 잡아 느려지는 것은 아니다. 성능 차이는 사실상 없으므로 **필요한 범위만큼 좁게** 선언하는 것이 일반적인 권장 사항이다.

---

## 4. 증감식의 여러 형태

보통 반복 변수를 하나씩 증가시키면서 작업한다. 감소시키거나 여러 개씩 증가시키는 형태도 가능하다.

```java
for (i = 1; i <= 10; i++) {     // 하나씩 증가
    sum = sum + i;
}

for (i = 10; i >= 1; i--) {     // 하나씩 감소
    sum = sum + i;
}

for (i = 1; i < 10; i = i + 3) {    // 세개씩 증가
    sum = sum + i;
}
```

| Java | Python | 반복되는 i |
|---|---|---|
| `for (i = 1; i <= 10; i++)` | `for i in range(1, 11)` | 1, 2, …, 10 |
| `for (i = 10; i >= 1; i--)` | `for i in range(10, 0, -1)` | 10, 9, …, 1 |
| `for (i = 1; i < 10; i = i + 3)` | `for i in range(1, 11, 3)` | 1, 4, 7 (자바) / 1, 4, 7, 10 (파이썬) |

- 파이썬 `range(a, b)`는 **b를 포함하지 않는다.** 그래서 `range(1, 11)` ↔ `i <= 10`(또는 `i < 11`)이다.
- ⚠ **주의:** 표의 세 번째 짝은 정확히 대응하지 않는다. 자바 `i < 10`은 10을 빼고, 파이썬 `range(1, 11, 3)`은 10을 포함한다. 같게 하려면 자바 쪽을 `i <= 10`(또는 `i < 11`)으로 써야 한다.
- `i = i + 3`은 `i += 3`으로 줄여 쓸 수 있다.

---

## 5. 무한 반복

**반복 조건이 생략되면 항상 참이 되어 무한 반복한다.**

```java
for (;;) {
    반복 내용들
}
```

- 초기식, 반복 조건, 증감식은 **모두 생략할 수 있다.** 단, 세미콜론 두 개는 반드시 남겨야 한다.
- `for (;;)`는 `while (true)`와 같다. 보통 안에서 `break`로 빠져나온다.
- 퀴즈 1-④가 `for (;;) { if (x > 10) break; ... }` 형태였다.
- 조건만 남기면 `for (; 조건; )`가 되어 사실상 `while (조건)`이다. 과제 반복문2(for만 사용)의 피보나치, 가위바위보에서 이 형태를 썼다.

---

## 6. [실습] 특정 구구단 출력하기

구구단 프로그램(4-1)을 for 문으로 작성한다.

```java
import java.util.Scanner;

public class MultiplicationTable {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("원하는 단 ? ");
        int dan = sc.nextInt();
        sc.close();
        for (int index = 1; index <= 9; index++) {
            System.out.println(dan + " * " + index + " = " + dan*index);
        }
    }
}
```

while 버전의 `int index = 1;`(초기식), `index <= 9`(조건), `index++`(증감식) 세 줄이 for 한 줄로 모였다. 반복 횟수(9번)가 정해져 있으므로 for가 더 읽기 쉽다.

---

## 7. [실습] 팩토리얼 구하기

```java
import java.util.Scanner;

public class Factorial {
    public static void main(String[] args) {
        System.out.println("n의 값을 입력하시오. ");
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        sc.close();
        int i, factorial;   // 큰숫자는 double형 선언해야 오버플로 발생 x
        for (i = 1, factorial = 1; i <= n; i++) {   // i=n, factorial=1; i >= 1; i--
            factorial = factorial * i;              // 위의 조건식은 감소 방법
        }
        System.out.println("1 ~ " + n + "까지의 곱은 " + factorial + "입니다.");
    }
}
```

```
n의 값을 입력하시오.
5
1 ~ 5까지의 곱은 120입니다.
```

#### 오버플로

- int는 약 21억(2,147,483,647)까지만 담을 수 있다. 12! = 479,001,600은 괜찮지만 **13! = 6,227,020,800은 int 범위를 넘어 엉뚱한 값**(1932053504)이 나온다.
- 코드 주석처럼 double을 쓰면 아주 큰 수까지 근사값으로 담을 수 있다. 정확한 정수가 필요하면 `long`을 쓴다. long은 20!까지 정확하다. 그보다 크면 `java.math.BigInteger`를 쓴다.
- 주석의 `i = n, factorial = 1; i >= 1; i--`는 n부터 1까지 **감소**하면서 곱하는 방법이다. 곱셈은 순서와 상관없으므로 결과가 같다.
- 초기식 `i = 1, factorial = 1`은 **식 두 개를 쉼표로 이어 쓴** 것이다. 두 변수는 for 앞에서 미리 선언했다.

---

## 8. [실습] 1에서 n까지 3의 배수의 합 구하기

```java
import java.util.Scanner;

public class MultipleSum {
    public static void main(String[] args) {
        System.out.println("n의 값을 입력하시오. ");
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        int i, sum = 0;
        for (i = 3; i <= n; i += 3) {
            sum = sum + i;
        }
        System.out.println(n + "까지의 3의 배수의 합은 " + sum + "입니다.");
        sc.close();
    }
}
```

```
n의 값을 입력하시오.
10
10까지의 3의 배수의 합은 18입니다.
```

#### ** `i`를 1부터 하나씩 올리며 `if (i % 3 == 0)`으로 검사하는 방법도 있다. 하지만 3부터 

3씩 증가**하면 3의 배수만 돌기 때문에 검사가 필요 없고 반복 횟수도 1/3로 줄어든다. 과제 1번(3의 배수 출력)도 같은 방법이다.

---

## 9. [실습] 메뉴 반복 처리하기

앞서 while 문으로 작성한 "메뉴 방식의 사칙 연산"을 for 문으로 바꾼다.

```java
for (boolean cont = true; cont == true; ) {     // 증감문은 생략
    System.out.println("a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈, q : 종료");
    char c = sc.next().charAt(0);

    if (c == 'q') {
        System.out.println("프로그램을 종료하였습니다.");
        cont = false;   // 무한루프를 종료
    }
    else if (!(c == 'a' || c == 's' || c == 'm' || c == 'd')) {
        System.out.println("유효하지 않는 메뉴입니다.");
    }
    else {
        System.out.println("첫 번째 숫자 (음수도 가능) >> ");
        int a = sc.nextInt();
        ...
        System.out.println("결과는 " + result + "입니다.");
    }
}
```

- 초기식에서 boolean 변수를 선언하고, 증감식은 비웠다. cont의 값은 블록 안에서 바뀐다.
- `cont == true`는 `cont`와 같다. boolean 변수는 그대로 조건식에 쓸 수 있다.
- 반복 횟수가 정해지지 않은 문제이므로 for보다 while/do-while이 더 자연스럽다. "for로도 쓸 수 있다"(표현력이 같다)는 것을 보여 주는 예제다.

---

## 더 알아보기: for 문의 형태와 반복 횟수 세기

### 반복 횟수 공식

`for (int i = 시작; i <= 끝; i += 증가)`의 반복 횟수는 **(끝 - 시작) / 증가 + 1** (정수 나눗셈)이다. 조건이 `<`이면 끝에서 1을 뺀 값으로 계산한다.

| for 문 | 반복 횟수 | i의 값 |
|---|---|---|
| `for (i = 0; i < 10; i++)` | 10 | 0 \~ 9 |
| `for (i = 1; i <= 10; i++)` | 10 | 1 \~ 10 |
| `for (i = 0; i < 10; i += 3)` | 4 | 0, 3, 6, 9 |
| `for (i = 10; i > 0; i /= 2)` | 4 | 10, 5, 2, 1 |
| `for (i = 1; i < 100; i *= 2)` | 7 | 1, 2, 4, …, 64 |

- 반복 횟수가 하나 많거나 적게 되는 실수(off-by-one)는 `<`와 `<=`, 시작값 0과 1에서 생긴다. 배열은 `i = 0; i < 배열.length`가 표준이다.

### 여러 가지 형태

```java
for (int a = 0, b = 10; a < b; a += 3, b -= 2) { … }   // 쉼표로 변수 여러 개
for (; i < 5; i++) { … }                               // 초기식 생략 (앞에서 이미 초기화)
for (;;) { … }                                         // 조건 생략 = 무한 반복 (break 로 탈출)
```

- ⚠ `for (int i = 0; i < 5; i++);`처럼 괄호 뒤에 `;`를 붙이면 빈 문장을 5번 반복하고, 아래 블록은 한 번만 실행된다.
- 초기식에서 선언한 변수(`int i`)는 for 문 **안에서만** 쓸 수 있다. 반복이 끝난 뒤 값이 필요하면 for 앞에 선언한다.

### for와 while의 선택

| 상황 | 알맞은 반복문 |
|---|---|
| 반복 횟수가 정해져 있다 (n번, 배열 전체) | `for` |
| 조건이 만족될 때까지 (센티널, 수렴) | `while` |
| 최소 한 번은 실행해야 한다 | `do-while` |

---

## 연습문제

**01.** 다음 반복문이 몇 번 반복되는지 쓰시오.

```java
for (int p = 0; p < 10; p += 3) cnt++;
```

<details><summary>풀이</summary>

4번 (p = 0, 3, 6, 9)

</details>

**02.** 다음 `for` 문을 같은 일을 하는 `while` 문으로 바꾸시오.

```java
for (int i = 10; i > 0; i -= 2) System.out.print(i + " ");
```

<details><summary>풀이</summary>

```java
int i = 10;
while (i > 0) {
    System.out.print(i + " ");
    i -= 2;
}
```

출력은 `10 8 6 4 2 `이다.

</details>

**03.** 다음 코드의 오류를 쓰고 고치시오.

```java
for (int i = 0; i < 3; i++) { }
System.out.println(i);
```

<details><summary>풀이</summary>

`i`는 for 문의 초기식에서 선언했으므로 for 문 안에서만 쓸 수 있다. 밖에서 쓰려면 for 문 앞에 선언한다.

```java
int i;
for (i = 0; i < 3; i++) { }
System.out.println(i);     // 3
```

</details>

**04.** 1부터 n까지의 수 중 3의 배수의 합을 구하는 `for` 문을 두 가지 방법(조건 검사 / 증감식)으로 쓰시오.

<details><summary>풀이</summary>

```java
int sum = 0;
for (int i = 1; i <= n; i++)
    if (i % 3 == 0) sum += i;

int sum2 = 0;
for (int i = 3; i <= n; i += 3)
    sum2 += i;
```

</details>

**05.** 다음 코드를 실행한 뒤 `c`의 값을 쓰시오.

```java
int c = 0;
for (int a = 10; a > 0; a /= 2) c++;
```

<details><summary>풀이</summary>

`4` — a는 10, 5, 2, 1이고 0이 되면 멈춘다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
for (int a = 0, b = 10; a < b; a += 3, b -= 2)
    System.out.print(a + "," + b + " ");
```

<details><summary>풀이</summary>

`0,10 3,8 ` — 다음은 a = 6, b = 6이라 `a < b`가 거짓이다.

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
int z = 0;
for (; z < 5; z++) ;
System.out.println(z);
```

<details><summary>풀이</summary>

`5` — 본문이 빈 문장(`;`)이라 z만 5까지 증가한다.

</details>

**08.** `for (int i = 3; i <= 30; i += 4)`의 반복 횟수를 공식으로 구하시오.

<details><summary>풀이</summary>

(30 - 3) / 4 + 1 = 6 + 1 = **7**번 (i = 3, 7, 11, 15, 19, 23, 27)

</details>

**09.** 피보나치 수열의 처음 10개(0 1 1 2 3 5 8 13 21 34)를 출력하는 `for` 문을 쓰시오.

<details><summary>풀이</summary>

```java
int a = 0, b = 1;
for (int k = 0; k < 10; k++) {
    System.out.print(a + " ");
    int t = a + b;
    a = b;
    b = t;
}
```

</details>

**10.** 1부터 20까지의 곱(20!)을 구할 때 변수를 `int`로 하면 안 되는 이유를 쓰고 결과를 쓰시오.

<details><summary>풀이</summary>

20! = 2432902008176640000으로 `int`의 최댓값(약 21억)을 훨씬 넘는다. `long`으로 구하면 `2432902008176640000`이다(`long`도 21!부터는 넘친다).

</details>

---

[🏠 4주차 학습 가이드](../README.md) · **[📖 강의 노트](4-1-while-loop.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 4-2. 반복문 2: do-while 문](4-2-do-while-loop.md) · 다음: [4-4. 반복문 4: break · continue · 이중 for · foreach ▶](4-4-break-continue-nested-for-foreach.md)
