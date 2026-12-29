# 3주차 퀴즈

[🏠 3주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/3-1-if-statement.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 3주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [3주차 실습 ▶](../3-practice/README.md)

| 파일 | 내용 |
|---|---|
| [ConditionalQuiz.java](#조건문-연습문제-1--5번) | 조건문 1\~5번: 조건문 작성, boolean 조건식, 오류 찾기(문법·논리), if → switch, fall-through |

---

## 조건문 연습문제 (1 \~ 5번)

`3강 퀴즈` · 📄 [`ConditionalQuiz.java`](ConditionalQuiz.java)

각 문제는 메소드 하나(q1 \~ q5)로 정리하였다. 채점 후 정리한 해설과, 헷갈리기 쉬운 오답(⚠)을 함께 적었다.

**실행 결과**

```text
[Q1-①] age=30 → count=1
[Q1-②] x=3, y=7 → max=7, min=3
[Q1-③] x=15 → y=15
[Q2-①] x == z+1 → true
[Q3-①] age=15 → 청소년
[Q3-②] grade=3.0 → B
[Q4] n=0 → 제로
[Q5] x=1, y=2, z=3
```

## 1. 다음의 작업을 수행하는 문장을 작성하라.

**① age가 20 이상이고 65 이하이면 count를 증가한다.**

```java
if (age >= 20 && age <= 65) { count++; }
```

- 자바에서는 `if (20 <= age <= 65) {}` 같은 문장이 허용되지 않는다. 반드시 `&&`나 `||`로 나누어야 한다.
- `20 <= age`가 먼저 계산되어 boolean이 되고, 그다음 `boolean <= 65`를 비교하게 되어 컴파일 에러가 난다. 파이썬은 `20 <= age <= 65` 같은 연쇄 비교를 허용하지만 자바는 그렇지 않다.

**② x와 y 중에서 큰 값을 max에 저장하고 작은 값을 min에 저장한다.**

```java
if (x > y) { max = x; min = y; }
else       { max = y; min = x; }
```

> ⚠ **주의:** 두 번째 조건을 `else if (y < x)`로 쓰는 경우가 많다. `y < x`는 `x > y`와 "같은 조건"이므로, 첫 if가 거짓이면 else if도 항상 거짓이 되어 두 번째 블록은 절대 실행되지 않는다. 그래서 y가 더 클 때 max, min이 0 그대로 남는다. 나머지 경우는 그냥 `else`로 처리하면 된다(x == y인 경우도 함께 처리된다).

**③ x가 1부터 20 사이에 있으면 x의 값을 y에 대입한다. x가 그 범위에 있지 않으면 y의 값은 바뀌지 않는다.**

```java
if (1 <= x && x <= 20) { y = x; }
```

- 범위 밖이면 아무것도 하지 않으면 되므로 else가 필요 없다.

**확인 코드**

<!-- code: ConditionalQuiz.java#q1 -->
```java
// 1. 다음의 작업을 수행하는 문장을 작성하라.
static void q1() {
    // ①
    int age = 30;
    int count = 0;
    if (age >= 20 && age <= 65) {
        count++;
    }
    System.out.println("[Q1-①] age=" + age + " → count=" + count);

    // ②
    int x = 3, y = 7;
    int max, min;
    if (x > y) {
        max = x;
        min = y;
    }
    else {                  // else if (y < x) 로 쓰면 이 블록은 절대 실행되지 않는다
        max = y;
        min = x;
    }
    System.out.println("[Q1-②] x=" + x + ", y=" + y + " → max=" + max + ", min=" + min);

    // ③
    x = 15;
    y = 0;
    if (1 <= x && x <= 20) {
        y = x;
    }
    System.out.println("[Q1-③] x=" + x + " → y=" + y);
}
```
<!-- /code -->

## 2. 아래와 같이 변수들이 선언되어 있는 경우, 다음은 참으로 계산되는가 아니면 거짓으로 계산되는가?

```java
int x = 3, y = 5, z = 2;
```

| 번호 | 조건 | 정답 | 이유 |
|:-:|---|---|---|
| ① | `if (x == z+1)` | 참 | 3 == 2 + 1 → true. 산술 연산자(`+`)가 관계 연산자(`==`)보다 먼저 계산된다. |
| ② | `if (z = 1)` | 문법 오류 | `z = 1`은 "비교"가 아니라 "대입"이고, 대입식의 결과는 int 1이다. C 언어에서는 0이 아니면 참이라 통과하지만 자바는 boolean만 허용한다. |
| ③ | `if (x)` | 문법 오류 | x는 int라 조건식이 될 수 없다(파이썬의 `if x:`와 다르다). |
| ④ | `if (z = 3 == x)` | 문법 오류 | `==`가 `=`보다 우선순위가 높아 `3 == x`가 먼저 계산되어 true가 된다. 그 결과 `z = true`가 되는데, int 변수 z에 boolean을 대입할 수 없으므로 컴파일 에러이다. |

- 파이썬에서는 참으로 처리되는 식도 자바에서는 boolean이 아니면 문법 오류이다.

> ⚠ **주의:** 파이썬이나 C처럼 생각해서 ②\~④를 모두 "참"이라고 답하기 쉽다. 자바의 조건식은 반드시 boolean이어야 한다.

②\~④는 컴파일되지 않으므로 코드에는 주석으로만 남겼다.

```java
if (z = 1) { }        // error: incompatible types: int cannot be converted to boolean
if (x) { }            // error: incompatible types: int cannot be converted to boolean
if (z = 3 == x) { }   // error: incompatible types: boolean cannot be converted to int
```

**확인 코드**

<!-- code: ConditionalQuiz.java#q2 -->
```java
// 2. 아래와 같이 변수들이 선언되어 있는 경우, 다음은 참으로 계산되는가 아니면 거짓으로 계산되는가?
static void q2() {
    int x = 3, y = 5, z = 2;
    System.out.println("[Q2-①] x == z+1 → " + (x == z + 1));
}
```
<!-- /code -->

## 3. 다음 문장의 오류를 찾아서 수정하라. 오류가 없을 수도 있고 2개 이상의 오류가 있을 수도 있다.

문법적인 오류뿐만 아니라 논리적인 오류도 지적한다.

**① 청소년 판별 (청소년 정의를 참고)**

```java
if (0 < age < 18)
    System.out.println("청소년");
```

| 구분 | 수정 | 이유 |
|---|---|---|
| 문법적 오류 | `(0 < age && age <= 18)` | `0 < age < 18`은 1번 문제처럼 `boolean < int` 비교라 컴파일 에러이므로 `&&`로 나눈다. |
| 논리적 오류 | `(9 <= age && age <= 24)` | "청소년 정의를 참고" → 청소년기본법상 청소년은 9세 이상 24세 이하이다. |

> ⚠ **주의**
> - "중괄호 `{ }`가 빠졌다"는 오류가 아니다. 실행문이 하나면 중괄호는 생략할 수 있다.
> - `if (0 < age || age < 18)`처럼 `||`(OR)로 나누면 모든 나이가 참이 된다(0보다 크거나 18보다 작은 수 = 모든 수). 반드시 `&&`(AND)를 쓴다.
> - "`int age;` 선언이 없다"는 지적할 대상이 아니다. 문장 일부만 주어진 문제이다.

**② 학점 판별**

```java
float grade = 3.0;
if (grade >= 2.0)
    System.out.println("C");
else if (grade >= 3.0)
    System.out.println("B");
```

| 구분 | 내용 |
|---|---|
| 문법적 오류 | float 선언 시 `3.0`이 아니라 `3.0f`로 써야 한다. 소수점 리터럴은 기본이 double이라 float에 그냥 넣으면 컴파일 에러가 난다. |
| 논리적 오류 | "2.0 이상이면 C, 3.0 이상이면 B"로 맞아 보이지만, 3.0인 경우도 C를 출력한다. 첫 조건(`>= 2.0`)에서 이미 걸러지므로 `else if (>= 3.0)`은 절대 실행되지 않는다. 큰 값부터 검사하도록 순서를 바꾼다. |

**확인 코드**

<!-- code: ConditionalQuiz.java#q3 -->
```java
// 3. 다음 문장의 오류를 찾아서 수정하라. 오류가 없을 수도 있고 2개 이상의 오류가 있을 수도 있다.
static void q3() {
    // ① 수정
    int age = 15;
    if (9 <= age && age <= 24)
        System.out.println("[Q3-①] age=" + age + " → 청소년");

    // ② 수정 - f 붙이기 + 조건 순서 바꾸기
    float grade = 3.0f;
    if (grade >= 3.0)
        System.out.println("[Q3-②] grade=" + grade + " → B");
    else if (grade >= 2.0)
        System.out.println("[Q3-②] grade=" + grade + " → C");
}
```
<!-- /code -->

## 4. 다음 코드를 같은 결과가 나오도록 switch 문으로 작성하시오.

```java
if (n == 0) System.out.println("제로");
else if (n == 1) System.out.println("하나");
else if (n == 2) System.out.println("둘");
else System.out.println("그외");
```

- if 문의 else는 switch의 `default :`로 표현한다.
- 마지막 default 뒤에는 더 실행할 case가 없으므로 break를 생략해도 된다.

> ⚠ **주의:** else에 해당하는 출력을 switch 밖에 쓰면 결과가 달라진다.
> ```java
> switch (n) {
>     case 0 : System.out.println("제로"); break;
>     case 1 : System.out.println("하나"); break;
>     case 2 : System.out.println("둘"); break;
> }
> System.out.println("그외");     // ← switch 밖에 있어서 항상 출력된다
> ```
> 이 코드는 n이 0이어도 "제로" 다음에 "그외"가 또 출력되어 원래 코드와 결과가 다르다.

**확인 코드**

<!-- code: ConditionalQuiz.java#q4 -->
```java
// 4. 다음 코드를 같은 결과가 나오도록 switch 문으로 작성하시오.
static void q4() {
    int n = 0;
    System.out.print("[Q4] n=" + n + " → ");
    switch (n) {
        case 0 : System.out.println("제로"); break;
        case 1 : System.out.println("하나"); break;
        case 2 : System.out.println("둘"); break;
        default : System.out.println("그외");
    }
}
```
<!-- /code -->

## 5. x = 0, y = 1, z = 2 인 상태에서 다음과 같은 코드가 실행되었을 경우, x, y, z 의 최종값은?

```java
switch (x) {
    case 0 :
        x = 1;
        y = 2;
    case 1 :
        z = 3;
        break;
}
```

**정답:** x = 1, y = 2, z = 3

1. x가 0이므로 case 0으로 점프한다 → x = 1, y = 2
2. case 0에 break가 없으므로 case 1의 `z = 3`까지 이어서 실행한다(fall-through).
3. break를 만나 switch를 끝낸다.

- case 0에서 x를 1로 바꿨기 때문에 case 1로 간 것이 아니다. switch는 처음 한 번만 식의 값을 보고 점프하고, 그 뒤로는 break가 없어 아래로 흘러간 것이다.

**확인 코드**

<!-- code: ConditionalQuiz.java#q5 -->
```java
// 5. x = 0, y = 1, z = 2 인 상태에서 다음과 같은 코드가 실행되었을 경우, x, y, z 의 최종값은?
static void q5() {
    int x = 0, y = 1, z = 2;
    switch (x) {
        case 0 :
            x = 1;
            y = 2;
        case 1 :
            z = 3;
            break;
    }
    System.out.println("[Q5] x=" + x + ", y=" + y + ", z=" + z);
}
```
<!-- /code -->

## 📎 main 과 문제에 쓰인 클래스

<!-- code: ConditionalQuiz.java#main -->
```java
public static void main(String[] args) {
    q1();
    q2();
    q3();
    q4();
    q5();
}
```
<!-- /code -->

---

[🏠 3주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/3-1-if-statement.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 3주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [3주차 실습 ▶](../3-practice/README.md)
