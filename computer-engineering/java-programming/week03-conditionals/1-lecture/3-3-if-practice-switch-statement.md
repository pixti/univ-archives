# 3-3. 조건문 3: if 문 실습 · switch 문

[🏠 3주차 학습 가이드](../README.md) · **[📖 강의 노트](3-1-if-statement.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 3-2. 조건문 2: if 문 실습](3-2-if-statement-practice.md) · 다음: [3주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/OddEven.java`](code/OddEven.java), [`code/FruitType.java`](code/FruitType.java), [`code/CalculatorSwitch.java`](code/CalculatorSwitch.java), [`code/Month.java`](code/Month.java), [`2-quiz/ConditionalQuiz.java`](../2-quiz/ConditionalQuiz.java)

---

## 1. [실습] 홀짝 맞히기

```java
import java.util.Random;
import java.util.Scanner;

public class OddEven {
    public static void main(String[] args) {
        Random rnd = new Random();
        int quest = rnd.nextInt(100);              // 무작위로 범위 내 숫자가 나옴 (0 ~ 99)
        char answer = (quest % 2) == 0 ? 'e' : 'o'; // 짝수(even)면 'e', 홀수(odd)면 'o'

        Scanner sc = new Scanner(System.in);
        System.out.println("짝수라 생각하면 e를, 홀수라고 생각하면 o를 입력하세요 : ");
        char guess = sc.next().charAt(0);
        sc.close();

        if (guess == answer)
            System.out.println("축하합니다!!!");
        else
            System.out.println("다음 기회에 ...");
    }
}
```

```
짝수라 생각하면 e를, 홀수라고 생각하면 o를 입력하세요 :
o
축하합니다!!!
```

### 난수(Random) 만들기

- `java.util.Random`을 `import`한 뒤 `new Random()`으로 객체를 만든다.
- `rnd.nextInt(n)`은 **0 이상 n 미만**의 정수를 돌려준다. `nextInt(100)`이면 0 \~ 99이다.
- 1 \~ 100을 원하면 `rnd.nextInt(100) + 1`로 쓴다.
- 다른 방법으로 `(int) (Math.random() * n)`이 있다. `Math.random()`은 0.0 이상 1.0 미만의 double이다. 이 방법은 [과제: 가위바위보](../4-assignment/conditionals2/RockPaperScissors.java)에서 썼다.
- 정답 문자는 2주차에 배운 **조건 연산자 `?:`**([2-7](../../week02-basics/1-lecture/2-7-logical-compound-assignment-conditional-operators.md))로 한 줄에 정했다.

> ⚠ **주의:** 큰따옴표로 연 문자열 리터럴은 줄을 넘길 수 없다. 안내문을 두 줄에 걸쳐 쓰면 컴파일 에러(`unclosed string literal`)가 난다. 길면 `"..." + "..."`로 나눠 쓴다.

---

## 2. switch 문

> **Python에는 없음** (참고: Python 3.10부터 비슷한 `match-case` 문이 생겼다.)

if-else if 문과 비슷한 조건문이다. 다만 **조건이 아니라 식의 값**에 따라 작업을 나눈다.

```java
switch (식) {
    case 값1 :
        실행문장들1;
        break;      // 없으면 switch 문 끝까지 실행됨
    case 값2 :
        실행문장들2;
        break;
    ...
    case 값m :
        실행문장들m;
        break;
    default :
        실행문장들n;
}
```

- `식`의 값과 일치하는 `case`로 **점프**해서 그 아래부터 실행한다.
- `break`를 만나면 switch 문을 빠져나간다.
- 일치하는 case가 없으면 `default`를 실행한다. `default`는 생략할 수 있다.

위 switch 문을 굳이 if-else if 문으로 바꾸면 아래와 같다.

```java
if (식 == 값1) {
    실행문장들1;
}
else if (식 == 값2) {
    실행문장들2;
}
...
else if (식 == 값m) {
    실행문장들m;
}
else {
    실행문장들n;
}
```

- if 문의 `else` 역할은 switch 안의 `default`가 맡는다(퀴즈 4번, [`2-quiz/ConditionalQuiz.java`](../2-quiz/ConditionalQuiz.java)).

> ⚠ **주의:** `else`에 해당하는 출력문을 switch **밖에** 두면 0, 1, 2일 때도 "그외"가 함께 출력된다. switch 밖의 문장은 case와 상관없이 항상 실행되기 때문이다.

### break가 없으면? (fall-through)

`break`가 없으면 일치한 case부터 **아래 case들을 계속 실행**한다(fall-through).

```mermaid
flowchart TD
    S{"switch (x)<br/>값을 한 번만 보고 점프"} -->|"x == 0"| C0["case 0:<br/>x = 1; y = 2;"]
    S -->|"x == 1"| C1["case 1:<br/>z = 3;"]
    S -->|그 외| E
    C0 -->|"break 없음 → 아래로 흘러감"| C1
    C1 -->|break| E["switch 다음 문장"]
```

`x = 0, y = 1, z = 2`일 때 아래 코드를 실행하면 **x = 1, y = 2, z = 3**이 된다(퀴즈 5번).

```java
switch (x) {
    case 0 :
        x = 1;
        y = 2;      // break 없음 → case 1 로 계속 내려감
    case 1 :
        z = 3;
        break;
}
```

- case 0에서 `x = 1`로 바꿨기 때문에 case 1로 "다시 점프"하는 것이 아니다. switch는 **처음 한 번만** 식의 값을 보고 점프한다. 그 뒤에는 break가 없어 아래로 흘러간 것이다.

이 성질을 이용하면 **여러 case를 하나로 묶을** 수 있다(아래 [월의 일수](#4-실습-월의-일수-맞히기) 예제 참고).

### 식에 쓸 수 있는 자료형

식에는 수식과 문자 변수뿐 아니라 **문자열 변수도 쓸 수 있다**(Java 7 이상).

```java
String s;
int type;
switch (s) {            // 여기
    case "apple":
        type = 1;
        break;
    case "banana":
        type = 2;
        break;
    case "carrot":
        type = 3;
        break;
    default:
        type = 4;
}
```

- switch 식에 쓸 수 있는 자료형은 `byte`, `short`, `char`, `int`, 그리고 각각의 래퍼 클래스, `String`, `enum`이다.
  - 래퍼 클래스(`Integer` 등)는 [10-3](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#6-wrapper-클래스), 열거형(`enum`)을 switch에 쓰는 예는 [9-2](../../week09-constructors/1-lecture/9-2-enumeration.md)에서 나온다.
- **`long`, `float`, `double`, `boolean`은 쓸 수 없다.**
- String switch는 내부적으로 `==`가 아니라 **`equals()`** 로 내용을 비교한다. 그래서 `sc.next()`로 입력받은 문자열도 제대로 비교된다. → [`4-assignment/conditionals2/DayToEnglish.java`](../4-assignment/conditionals2/DayToEnglish.java)
- 예제: [`code/FruitType.java`](code/FruitType.java)

### case에 올 수 없는 것

case에는 **값 이외의 변수나 수식(조건식)이 올 수 없다.**

```java
// 아래 코드들은 오류
case x : ...        // 변수
case x > 5 : ...    // 조건식
case x == 3 : ...   // 조건식
```

- case 값은 **컴파일할 때 값이 정해지는 상수**여야 한다. 그래서 `final int MAX = 3;`처럼 상수로 선언한 이름이나 `case 1 + 2:`(상수식)는 허용된다.
- 같은 값을 가진 case가 두 개 있으면 컴파일 에러가 난다.
- "x가 5보다 크면"처럼 **범위 조건**은 switch로 표현할 수 없다. 이런 경우는 if-else if를 쓴다(예: 학점, 소득세 계산).

### switch 안의 변수 선언

- switch 문 전체가 **하나의 블록 `{ }`** 이다. 그래서 case 아래에서 선언한 변수의 범위(scope)는 switch 블록 전체가 된다.
- 다른 case에서 같은 이름으로 또 선언하면 "이미 정의된 변수" 에러가 난다. 실습·과제에서 case마다 `r_width`, `t_width`처럼 변수 이름을 다르게 지은 이유이다.
- 각 case를 `{ }`로 감싸면 같은 이름을 써도 된다.
- 예제: [`3-practice/conditionals2/AreaCalculator.java`](../3-practice/conditionals2/AreaCalculator.java)

> 💡 **참고: 향상된 switch (Java 14+)** 수업 범위 밖이지만 알아 두면 편하다.
> ```java
> switch (c) {
>     case 'a' -> result = a + b;    // 화살표(->)를 쓰면 break 가 필요 없다 (fall-through 없음)
>     case 's' -> result = a - b;
>     default  -> System.out.println("허용되지 않는 문자");
> }
> int days = switch (m) {             // switch 를 '식'으로 써서 값을 돌려받을 수도 있다
>     case 1, 3, 5, 7, 8, 10, 12 -> 31;
>     case 4, 6, 9, 11 -> 30;
>     case 2 -> 28;
>     default -> -1;
> };
> ```

---

## 3. [실습] 메뉴 방식의 사칙 연산 (switch 버전)

[3-2의 "메뉴 방식의 사칙 연산"](3-2-if-statement-practice.md#2-실습-메뉴-방식의-사칙-연산) 예제에서 if 문으로 작성한 부분을 아래처럼 바꿔 본다.

```java
switch (c) {
    case 'a' : result = a + b; break;
    case 's' : result = a - b; break;
    case 'm' : result = a * b; break;
    case 'd' : result = a / b; break;
    default :
        System.out.println("허용되지 않는 문자");
        return;
}
```

- `c == 'a'`처럼 **같은 변수를 `==`로 여러 번 비교하는 if-else if** 는 switch로 바꾸면 더 깔끔하다.
- 한 줄에 `case 'a' : 실행문; break;`처럼 써도 된다.
- 예제: [`code/CalculatorSwitch.java`](code/CalculatorSwitch.java)

---

## 4. [실습] 월의 일수 맞히기

```java
import java.util.Scanner;

public class Month {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("월 (1 ~ 12) ? ");
        int m = sc.nextInt();
        sc.close();

        int days;
        switch (m) {
            case 1 : case 3 :
            case 5 : case 7 :
            case 8 : case 10 :
            case 12 : days = 31; break;
            case 4 : case 6 : case 9 : case 11 :
                days = 30; break;
            case 2 : days = 28; break;
            default :
                System.out.println("허용되지 않는 월입니다.");
                return;
        }
        System.out.println(m + "월은 " + days + "까지 입니다.");
    }
}
```

```
월 (1 ~ 12) ?
3
3월은 31까지 입니다.
```

- break 없이 case를 나열하면 **여러 값을 같은 동작으로 묶을** 수 있다(fall-through 활용).
- `default`에서 `return;`으로 끝내기 때문에 `days`를 초기화하지 않아도 컴파일 에러가 나지 않는다(확정 대입).
- 2월은 윤년이면 29일이다. 2주차에 배운 윤년식([2-7](../../week02-basics/1-lecture/2-7-logical-compound-assignment-conditional-operators.md)) `(year % 4 == 0 && year % 100 != 0) || year % 400 == 0`과 함께 쓰면 연도까지 고려할 수 있다.
- 예제: [`code/Month.java`](code/Month.java)

---

## 정리: if vs switch

| | if - else if | switch |
|---|---|---|
| 판단 기준 | **조건식** (boolean) | **식의 값** (정수, 문자, 문자열, enum) |
| 범위 조건 (`score >= 90`) | 가능 | 불가능 |
| 여러 값 중 하나와 같은지 | 가능 (`==` 반복) | **깔끔함** (case 나열) |
| 나머지 경우 | `else` | `default` |
| 주의 | 조건 **순서** (위에서부터 검사) | **break** 누락 시 fall-through |

---

## 더 알아보기: switch 문의 동작 원리와 if와의 선택

### switch는 "점프"한다

`switch`는 식의 값을 **한 번만** 계산해서 같은 값의 `case`로 **바로 이동**한 뒤, 거기서부터 아래로 실행한다. `break`를 만나거나 switch가 끝나면 빠져나온다.

- `break`가 없으면 다음 case의 문장도 계속 실행한다(fall-through). 이것을 이용해 여러 case를 묶는다.
- 어떤 case와도 같지 않으면 `default`로 이동한다. `default`가 없으면 아무것도 실행하지 않는다.
- `default`는 **어디에 써도** 맞는 case가 없을 때만 실행된다. 맨 위에 써도 마찬가지이며, 거기서도 `break`가 없으면 아래로 흘러간다.

### case에 올 수 있는 것

| 조건 | 예 |
|---|---|
| 식의 자료형: `byte`, `short`, `char`, `int`(과 Wrapper), `String`, 열거형 | `switch (grade)` |
| case 값은 **컴파일할 때 정해지는 상수** | `case 1:`, `case 'A':`, `case "SAT":`, `final` 상수 |
| case 값은 서로 **중복될 수 없다** | |
| 범위나 조건식은 쓸 수 없다 | `case x > 90:` ❌ → 이런 경우는 if |

### if와 switch의 선택

| 상황 | 알맞은 문장 |
|---|---|
| 값의 **범위**로 나눔 (점수 → 학점) | if-else if |
| 정해진 **값 몇 개** 중 하나 (메뉴 번호, 요일, 연산자) | switch |
| 조건이 여러 변수에 걸침 | if |

점수 → 학점도 `switch (score / 10)`처럼 범위를 값으로 바꾸면 switch로 쓸 수 있다(10, 9 → A, 8 → B …).

### 💡 참고: 화살표 switch (Java 14 이상)

수업 범위는 아니지만 최신 자바에는 `break`가 필요 없는 화살표 형식과, 값을 돌려주는 switch 식이 있다.

```java
int days = switch (month) {
    case 2 -> 28;
    case 4, 6, 9, 11 -> 30;
    default -> 31;
};
```

### 난수 범위 공식

`Random r = new Random();`의 `r.nextInt(n)`은 0 \~ n-1을 돌려준다. a 이상 b 이하의 정수는 `r.nextInt(b - a + 1) + a`이다. `Math.random()`은 0.0 이상 1.0 미만의 실수를 돌려주므로 `(int) (Math.random() * (b - a + 1)) + a`로도 만든다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
int k = 2;
switch (k) {
    case 1: System.out.print("one ");
    case 2: System.out.print("two ");
    case 3: System.out.print("three "); break;
    default: System.out.print("other");
}
```

<details><summary>풀이</summary>

`two three ` — case 2부터 실행하고 `break`가 없어 case 3까지 내려간다(fall-through). case 3의 `break`에서 멈춘다.

</details>

**02.** `switch`의 식으로 쓸 수 **없는** 자료형을 고르시오.

`int`, `char`, `String`, `long`, `double`, `boolean`, `byte`, 열거형

<details><summary>풀이</summary>

`long`, `double`, `boolean` — `switch`에는 `byte` · `short` · `char` · `int`(와 Wrapper), `String`, 열거형만 쓸 수 있다.

</details>

**03.** 월(1\~12)을 입력받아 그 달의 일수(2월은 28일)를 출력하는 `switch` 문을 쓰시오. 같은 일수의 case는 묶는다.

<details><summary>풀이</summary>

```java
switch (month) {
    case 1: case 3: case 5: case 7: case 8: case 10: case 12:
        System.out.println(31); break;
    case 4: case 6: case 9: case 11:
        System.out.println(30); break;
    case 2:
        System.out.println(28); break;
    default:
        System.out.println("잘못된 월");
}
```

</details>

**04.** `Random r = new Random();`일 때 1\~6의 주사위 값을 만드는 식을 쓰시오.

<details><summary>풀이</summary>

`r.nextInt(6) + 1` — `nextInt(6)`은 0\~5를 돌려준다.

</details>

**05.** 다음 `switch` 문의 오류를 쓰시오.

```java
int n = 1, m = 2;
switch (n) {
    case m: System.out.println("m"); break;
    case 1: System.out.println("1"); break;
    case 1: System.out.println("one"); break;
}
```

<details><summary>풀이</summary>

- `case m`: case에는 **상수**만 올 수 있다(변수 불가).
- `case 1`이 두 번 나온다: 같은 값의 case는 중복될 수 없다.

</details>

**06.** 다음 두 switch 문의 실행 결과를 각각 쓰시오.

```java
int m = 3;
switch (m) {
    default: System.out.print("D ");
    case 1: System.out.print("1 "); break;
    case 2: System.out.print("2 ");
}
```

`m = 2`일 때도 쓰시오.

<details><summary>풀이</summary>

- `m = 3`: `D 1 ` — 맞는 case가 없어 `default`로 가고, `break`가 없어 case 1까지 실행한다.
- `m = 2`: `2 ` — `default`가 위에 있어도 맞는 case가 있으면 그 case로 간다.

</details>

**07.** 다음 코드를 실행한 뒤 `s`의 값을 쓰시오.

```java
int k = 1, s = 0;
switch (k) {
    case 1: s += 1;
    case 2: s += 2;
    case 3: s += 3;
}
```

<details><summary>풀이</summary>

`6` — `break`가 하나도 없어 case 1부터 끝까지 모두 실행한다(1 + 2 + 3).

</details>

**08.** 다음 코드의 실행 결과를 쓰시오.

```java
char g = 'B';
switch (g) {
    case 'A':
    case 'B': System.out.print("good ");
    case 'C': System.out.print("ok "); break;
    case 'D': System.out.print("bad");
}
```

<details><summary>풀이</summary>

`good ok `

</details>

**09.** 점수 `score`(0 \~ 100)를 학점으로 바꾸는 코드를 `switch (score / 10)`을 이용해 쓰시오(90 이상 A, 80대 B, 70대 C, 60대 D, 그 밖에 F).

<details><summary>풀이</summary>

```java
char grade;
switch (score / 10) {
    case 10: case 9: grade = 'A'; break;
    case 8: grade = 'B'; break;
    case 7: grade = 'C'; break;
    case 6: grade = 'D'; break;
    default: grade = 'F';
}
```

</details>

**10.** 요일 문자열 `day`(`"MON"` \~ `"SUN"`)가 주말이면 `주말`, 평일이면 `평일`을 출력하는 switch 문을 쓰시오.

<details><summary>풀이</summary>

```java
switch (day) {
    case "SAT": case "SUN":
        System.out.println("주말"); break;
    default:
        System.out.println("평일");
}
```

</details>

**11.** `Random r`로 10 이상 20 이하의 정수를 만드는 식을 쓰시오. `Math.random()`으로도 쓰시오.

<details><summary>풀이</summary>

`r.nextInt(11) + 10`, `(int) (Math.random() * 11) + 10` — 개수는 20 - 10 + 1 = 11개이다.

</details>

**12.** 다음 코드를 실행한 뒤 `score`의 값을 쓰시오.

```java
String s = "B";
int score = 0;
switch (s) {
    case "A": score += 10;
    case "B": score += 5;
    case "C": score += 1; break;
    default: score = -1;
}
```

<details><summary>풀이</summary>

`6` — `case "B"`부터 시작해 `break`를 만날 때까지 아래로 흘러간다(fall-through: `5 + 1 = 6`).

</details>

---

## 3주차 핵심 요약 및 함정

- ⚠ **조건식은 `boolean`만 가능**: `if (x = 5)`는 대입식(`int`)이라 컴파일 오류(정답은 `==`).
- ⚠ **세미콜론과 `else` 짝짓기**: `if (cond); { ... }`처럼 조건 뒤에 `;`을 붙이면 빈 문장이 실행되고 블록은 무조건 실행된다. `else`는 중괄호가 없으면 **가장 가까운 `if`**와 짝을 이룬다.
- ⚠ **조건 검사 순서(논리 오류)**: `score >= 60`을 `score >= 90`보다 먼저 쓰면 95점도 D로 걸린다. 좁은 조건(높은 점수)부터 검사한다.
- ⚠ **switch 함정**: 처음 한 번만 점프하고 `break`가 없으면 아래 `case`까지 계속 실행된다(fall-through). `long` · `double` · `boolean`은 switch 식으로 쓸 수 없다.

---

[🏠 3주차 학습 가이드](../README.md) · **[📖 강의 노트](3-1-if-statement.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 3-2. 조건문 2: if 문 실습](3-2-if-statement-practice.md) · 다음: [3주차 강의 예제 코드 ▶](code/README.md)
