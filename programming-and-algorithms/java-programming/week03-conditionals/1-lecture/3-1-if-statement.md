# 3-1. 조건문 1: if 문

[🏠 3주차 학습 가이드](../README.md) · 다음: [3-2. 조건문 2: if 문 실습 ▶](3-2-if-statement-practice.md)

> 관련 코드: [`code/Qualification.java`](code/Qualification.java), [`code/Grade.java`](code/Grade.java), [`code/Median.java`](code/Median.java), [`2-quiz/ConditionalQuiz.java`](../2-quiz/ConditionalQuiz.java)

---

## 1. if 문

가장 기본적인 조건문은 아래와 같은 형식이다.

```java
if (조건식) {
    실행문1;
    ...
    실행문n;
}
```

실행 문장이 하나면 중괄호 `{ }`를 생략할 수 있다.

```java
if (조건식) 실행문1;
```

| Java | Python |
|---|---|
| `if (조건식) { ... }` | `if 조건식:` + 들여쓰기 |
| 조건식을 **괄호 `( )`로 감싼다** | 괄호 없이 쓰고 **콜론 `:`**을 붙인다 |
| 블록을 **중괄호 `{ }`**로 구분한다 | 블록을 **들여쓰기**로 구분한다 |

### 조건식은 반드시 boolean이어야 한다

- 파이썬은 `if x:`처럼 숫자나 문자열도 조건으로 쓸 수 있다(0, 빈 문자열은 거짓).
- 자바는 조건식의 결과가 `true`/`false`가 아니면 **컴파일 에러**가 난다. 파이썬에서는 참으로 처리되는 식도 자바에서는 boolean이 아니면 문법 오류이다.

`int x = 3, y = 5, z = 2;`일 때(퀴즈 2번):

| 조건식 | 결과 |
|---|---|
| `if (x == z + 1)` | 3 == 3이므로 **참** |
| `if (z = 1)` | 대입식의 결과는 int 1이므로 **문법 오류** |
| `if (x)` | int이므로 **문법 오류** |
| `if (z = 3 == x)` | `3 == x`가 먼저 계산되어 true가 된 뒤, int 변수 z에 boolean을 대입하려 하므로 **문법 오류** |

- 문제: [`2-quiz/ConditionalQuiz.java`](../2-quiz/ConditionalQuiz.java)

> ⚠ **주의:** 중괄호 생략은 실행문이 **딱 하나**일 때만 가능하다. 두 줄을 들여쓰기만 해 두면 두 번째 줄은 if와 상관없이 항상 실행된다. 처음 배울 때는 한 줄이어도 중괄호를 쓰는 편이 안전하다.
> ```java
> if (x > 0)
>     System.out.println("양수");
>     System.out.println("이 줄은 항상 실행된다!");  // 들여쓰기는 의미 없음
> ```

---

## 2. if-else 문

조건을 만족하는 경우와 그렇지 않은 경우를 구분할 때 `if-else`를 쓴다.

```mermaid
flowchart LR
    C{"조건식"} -->|true| A["실행문1 ... 실행문n"]
    C -->|false| B["실행문21 ... (else 블록)"]
    A --> N["다음 문장"]
    B --> N
```

```java
if (조건식) {
    실행문1;
    ...
    실행문n;
}
else {
    실행문21;
    ...
    실행문2n;
}
```

```python
# Python
if 조건식:
    실행문1
else:
    실행문21
```

### 복합 조건식 예

나이가 40 이상이고 키가 170 이상이면 "자격이 됩니다", 그렇지 않으면 "자격이 안 됩니다"를 출력한다.

```java
if (age >= 40 && height >= 170) {
    System.out.println("자격이 됩니다");
}
else {
    System.out.println("자격이 안 됩니다");
}
```

### 중첩 if 문 예

같은 내용을 if 문 안에 if 문을 넣어서 쓸 수도 있다.

```java
if (age >= 40) {
    if (height >= 170)
        System.out.println("자격이 됩니다");
    else
        System.out.println("자격이 안됩니다");
}
else
    System.out.println("자격이 안됩니다");
```

- 복합 조건식(`&&`) 버전이 더 짧고 읽기 쉽다.
- 중첩 버전은 "나이 미달"과 "키 미달"을 **다른 메시지로 구분**하고 싶을 때 유리하다.
- `else`는 **가장 가까운, 짝이 없는 `if`** 와 짝을 이룬다(dangling else). 중첩할 때는 중괄호로 짝을 분명히 해 둔다.
- 예제: [`code/Qualification.java`](code/Qualification.java)

> ⚠ **주의:** 자바에서는 `if (20 <= age <= 65) {}` 같은 문장이 허용되지 않는다. `20 <= age`가 먼저 계산되어 boolean이 되고, 그다음 `boolean <= 65`를 비교하게 되어 컴파일 에러가 난다. 반드시 `&&`나 `||`로 나누어 `if (age >= 20 && age <= 65) count++;`처럼 쓴다(퀴즈 1번).

---

## 3. else if 문

조건에 따라 작업을 여러 갈래로 나누고 싶으면 `else if`를 쓴다.

```java
if (조건식1)
    A
else if (조건식2)
    B
...
else if (조건식n)
    N
else
    M
```

```python
# Python 은 else if 를 줄여서 elif
if 조건식1:
    A
elif 조건식2:
    B
else:
    M
```

> **조건은 위에서부터 순서대로 검사한다!**
> 어느 조건이 true이면 그 블록만 실행하고, **나머지 조건은 검사하지 않는다.**

```mermaid
flowchart TD
    C1{"조건식1"} -->|true| A["A"]
    C1 -->|false| C2{"조건식2"}
    C2 -->|true| B["B"]
    C2 -->|false| CN{"조건식n"}
    CN -->|true| N["N"]
    CN -->|false| M["M (else)"]
    A --> E["다음 문장"]
    B --> E
    N --> E
    M --> E
```

### else if 문 예: 점수에 따른 학점

```java
if (score >= 90)
    System.out.println("A 학점 입니다");
else if (score < 90 && score >= 80) System.out.println("B 학점 입니다");
else if (score < 80 && score >= 70) System.out.println("C 학점 입니다");
else if (score < 70 && score >= 60) System.out.println("D 학점 입니다");
else
    System.out.println("F 학점 입니다");
```

`score < 90`처럼 **불필요한 조건은 생략할 수 있다!** 두 번째 조건까지 왔다는 것은 이미 `score >= 90`이 거짓이라는 뜻이다. 즉 `score < 90`은 항상 참이다.

![점수 구간과 else if 검사 순서](images/grade-ranges.svg)

### else if 문 예 (수정)

```java
if (score >= 90)
    System.out.println("A 학점 입니다");
else if (score >= 80)
    System.out.println("B 학점 입니다");
else if (score >= 70)
    System.out.println("C 학점 입니다");
else if (score >= 60)
    System.out.println("D 학점 입니다");
else
    System.out.println("F 학점 입니다");
```

- 예제: [`code/Grade.java`](code/Grade.java)

### 조건을 검사하는 순서

조건을 거르는 **순서**가 틀리면 논리 오류가 난다(퀴즈 3-②번).

```java
float grade = 3.0;            // 문법 오류: 3.0 은 double → 3.0f 로 써야 함
if (grade >= 2.0)
    System.out.println("C");
else if (grade >= 3.0)        // 논리 오류: 3.0 이상이면 이미 위에서 걸러져 C 가 출력됨
    System.out.println("B");
```

- "2.0 이상이면 C, 3.0 이상이면 B"로 맞아 보이지만, 3.0인 경우도 첫 조건에 걸려 C를 출력하는 논리 오류가 있다.
- 위 학점 예제처럼 **큰 값부터** 검사해야 한다(`>= 3.0` → B를 먼저, 그다음 `>= 2.0` → C).
- 문제: [`2-quiz/ConditionalQuiz.java`](../2-quiz/ConditionalQuiz.java)

---

## 4. [실습] 3개의 정수 중 중간값 찾기

```java
import java.util.Scanner;

public class Median {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("첫 번째 숫자 (음수도 가능) >> ");
        int s1 = sc.nextInt();
        System.out.println("두 번째 숫자 (음수도 가능) >> ");
        int s2 = sc.nextInt();
        System.out.println("세 번째 숫자 (음수도 가능) >> ");
        int s3 = sc.nextInt();
        sc.close();

        int medianVal;
        if (s1 > s2) {
            if (s2 > s3)
                medianVal = s2;      // s1 > s2 > s3
            else if (s3 > s1)
                medianVal = s1;      // s3 > s1 > s2
            else
                medianVal = s3;      // s1 >= s3 >= s2
        }
        else {
            if (s1 > s3)
                medianVal = s1;      // s2 >= s1 > s3
            else if (s2 < s3)
                medianVal = s2;      // s3 > s2 >= s1
            else
                medianVal = s3;      // s2 >= s3 >= s1
        }
        System.out.println("중간값 : " + medianVal);
    }
}
```

```
첫 번째 숫자 (음수도 가능) >>
5
두 번째 숫자 (음수도 가능) >>
7
세 번째 숫자 (음수도 가능) >>
9
중간값 : 7
```

- 먼저 `s1 > s2`로 둘의 대소를 정해 둔다. 그다음 s3가 어디에 끼어드는지(맨 위, 가운데, 맨 아래)만 따지면 된다.
- `s1 > s2` 블록 안을 `if (s2 > s3) → s2`, `else if (s1 > s3) → s3`, `else → s1` 순서로 비교해도 된다. 비교 순서만 다르고 두 방식 모두 맞다.
- 예제: [`code/Median.java`](code/Median.java)

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
int x = 5;
if (x > 3)
    if (x > 10)
        System.out.println("A");
else
    System.out.println("B");
```

<details><summary>풀이</summary>

`B` — `else`는 들여쓰기와 상관없이 **가장 가까운 `if`**(`x > 10`)와 짝이 된다. 의도를 분명히 하려면 중괄호를 쓴다.

</details>

**02.** 다음 코드의 문제점을 쓰시오.

```java
int x = 3;
if (x > 10);
    System.out.println("big");
if (x = 5) System.out.println("five");
```

<details><summary>풀이</summary>

- `if (x > 10);`의 `;`가 빈 문장이 되어 `println("big")`은 조건과 상관없이 항상 실행된다.
- `if (x = 5)`는 대입식이라 결과가 `int`이다. 자바의 조건식은 `boolean`이어야 하므로 컴파일 오류이다. `x == 5`로 쓴다.

</details>

**03.** 다음 코드는 점수가 95일 때 무엇을 출력하는지 쓰고, 올바르게 고치시오.

```java
if (score >= 60) System.out.println("D");
else if (score >= 70) System.out.println("C");
else if (score >= 80) System.out.println("B");
else if (score >= 90) System.out.println("A");
```

<details><summary>풀이</summary>

`D` — 위에서부터 검사하므로 95는 첫 조건 `>= 60`에서 걸린다. **큰 값부터** 검사한다.

```java
if (score >= 90) System.out.println("A");
else if (score >= 80) System.out.println("B");
else if (score >= 70) System.out.println("C");
else if (score >= 60) System.out.println("D");
else System.out.println("F");
```

</details>

**04.** 세 정수 `a`, `b`, `c`의 중간값을 출력하는 코드를 `if`로 작성하시오.

<details><summary>풀이</summary>

```java
int mid;
if ((a >= b && a <= c) || (a <= b && a >= c)) mid = a;
else if ((b >= a && b <= c) || (b <= a && b >= c)) mid = b;
else mid = c;
System.out.println(mid);
```

</details>

**05.** 윤년은 4로 나누어떨어지고 100으로 나누어떨어지지 않거나, 400으로 나누어떨어지는 해이다. 정수 `year`가 윤년인지 검사하는 조건식을 쓰시오.

<details><summary>풀이</summary>

`(year % 4 == 0 && year % 100 != 0) || year % 400 == 0`

</details>
