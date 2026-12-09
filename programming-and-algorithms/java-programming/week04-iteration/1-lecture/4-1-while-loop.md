# 4-1. 반복문 1: while 문

[🏠 4주차 학습 가이드](../README.md) · **[📖 강의 노트](4-1-while-loop.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 4주차 학습 가이드: 반복문](../README.md) · 다음: [4-2. 반복문 2: do-while 문 ▶](4-2-do-while-loop.md)

> 관련 코드: [`code/WhileTable.java`](code/WhileTable.java), [`code/WhileSum.java`](code/WhileSum.java), [`code/WhileProduct.java`](code/WhileProduct.java), [`code/MultiplicationTableWhile.java`](code/MultiplicationTableWhile.java), [`code/ContinueQuestion.java`](code/ContinueQuestion.java), [`code/ScoreProcessing.java`](code/ScoreProcessing.java), [`code/MenuCalculatorWhile.java`](code/MenuCalculatorWhile.java), [`code/NumberGuessing.java`](code/NumberGuessing.java)

이번 주(반복문)에서 배우는 것:

- while 문
- do-while 문
- for 문
- break 문
- continue 문
- 이중 for 문
- foreach 문

---

## 1. while 문

- **while 문과 for 문은 표현력이 동일하다.** 한쪽으로 쓴 코드는 다른 쪽으로도 쓸 수 있다. ([퀴즈 2번](../2-quiz/IterationQuiz.java)이 while을 for로 바꾸는 문제다.)
- 조건식을 검사해서 **true이면 블록 안의 문장을 실행**하고, 다시 조건식을 검사한다.
- 조건식이 false가 되면 반복을 끝내고 블록 다음 문장으로 넘어간다.

```java
while (조건식) {
    ...
}

while (true) {   // 의도적인 무한루프
    ...
}
```

```mermaid
flowchart LR
    C{"조건식"} -->|true| B["블록 실행"]
    B --> C
    C -->|false| N["블록 다음 문장"]
```

| Java | Python |
|---|---|
| `while (조건식) { ... }` | `while 조건식 :` + 들여쓰기 |

#### 무한루프

- `while (true)`는 조건이 항상 참이라 끝나지 않는다. 일부러 이렇게 쓰고 블록 안에서 `break`(4-4)나 `return`으로 빠져나오는 방식을 자주 쓴다.
- 반대로 조건식의 변수를 블록 안에서 바꾸지 않으면 **실수로** 무한루프가 된다. 예를 들어 아래 예제에서 `i++`를 빼먹으면 i가 계속 1이라 끝나지 않는다.

---

## 2. 예제: 1 / 10 / 100 표 출력

다음을 출력하는 프로그램을 작성한다.

```
1 10 100
2 20 200
3 30 300
4 40 400
5 50 500
```

```java
int i = 1;
while (i <= 5) {
    System.out.println(i + " " + i*10 + " " + i*100);
    i++;
}
```

반복할 때마다 i가 1, 2, 3, 4, 5로 바뀌면서 **같은 문장** `i, i*10, i*100`이 실행된다.

| 반복 | i | 출력 |
|---|---|---|
| 1회 | 1 | `1 10 100` |
| 2회 | 2 | `2 20 200` |
| 3회 | 3 | `3 30 300` |
| 4회 | 4 | `4 40 400` |
| 5회 | 5 | `5 50 500` |
| — | 6 | 조건 `6 <= 5`가 거짓 → 종료 |

---

## 3. 예제: 1 \~ 5까지의 합

반복문 없이 쓰면 이렇다.

```java
int sum = 0;
sum = sum + 1;  // 1까지 합
sum = sum + 2;  // 2까지 합
sum = sum + 3;  // 3까지 합
sum = sum + 4;  // 4까지 합
sum = sum + 5;  // 5까지 합
```

바뀌는 부분(1 \~ 5)을 변수 i로 바꾸면 매번 `sum = sum + i;`라는 같은 문장이 된다. 그래서 반복문으로 쓸 수 있다.

```java
int i = 1, sum = 0;
while (i <= 5) {        // while (i < 6) { 와 같다
    sum = sum + i;
    i++;
}
System.out.println("합 : " + sum);   // 합 : 15
```

![while 문으로 1~5의 합을 구하는 과정](images/while-sum-trace.svg)

#### 누적 변수의 초기값

- 합을 구할 때는 `sum = 0`에서 시작한다. 0은 덧셈의 항등원이다.
- 곱을 구할 때는 `1`에서 시작해야 한다. 0에서 시작하면 무엇을 곱해도 0이다. (다음 예제)
- 퀴즈 3번(Σ · Π)에서 이 차이가 그대로 나온다. Σ → `sum = 0`, Π → `prod = 1`.

---

## 4. 예제: 1 \~ 5까지의 곱

```java
int i = 1, sum = 1;     // 곱이므로 1로 초기화
while (i <= 5) {        // while (i < 6) {
    sum = sum * i;
    i++;
}
System.out.println("곱 : " + sum);   // 곱 : 120
```

> ⚠ **주의:** 자바는 대소문자를 구분한다. `While( I <= 5)`처럼 쓰면 `While`은 키워드가 아니고 `I`는 선언하지 않은 변수라서 컴파일 에러가 난다. 키워드는 모두 소문자(`while`)다.

위 코드는 합 예제의 변수 이름 `sum`을 그대로 썼지만 실제로는 곱을 담는다. 직접 짤 때는 `prod`처럼 의미에 맞는 이름을 쓰는 편이 읽기 좋다. 출력 문구도 `"곱 : "`이어야 한다. → [`code/WhileProduct.java`](code/WhileProduct.java)

---

## 5. [실습] 특정 구구단 출력하기

```java
import java.util.Scanner;

public class MultiplicationTable {
    public static void main(String[] args) {
        int dan;

        Scanner sc = new Scanner(System.in);
        System.out.print("원하는 단 ? ");
        dan = sc.nextInt();
        sc.close();

        int index = 1;
        while (index <= 9) {
            System.out.println(dan + " * " + index + " = " + dan*index);
            index++;
        }
    }
}
```

```
원하는 단 ? 7
7 * 1 = 7
7 * 2 = 14
...
7 * 9 = 63
```

> 같은 문제를 4-3에서 for 문으로, 4-4에서 이중 for 문(2 \~ 9단 전체)으로 다시 푼다.

---

## 6. 반복 횟수가 정해지지 않은 경우

**while 문은 반복 횟수가 미리 정해지지 않은 경우에 편리하다.** 사용자에게 "계속할지"를 묻는 구조가 대표적이다.

```java
char cont = 'y';    // y로 초기화 하지 않으면 while문 접근 X
Scanner sc = new Scanner(System.in);
while (cont == 'y') {
    // 반복작업 내용
    ...
    System.out.println("계속 하시겠습니까 ? ('y' or 'n') ");
    cont = sc.next().charAt(0);
}
```

- while은 **조건을 먼저 검사**한다. 그래서 첫 반복에 들어가려면 cont가 처음부터 `'y'`여야 한다.
- 지역 변수는 초기화하지 않으면 사용할 수 없다. `char cont;`만 쓰고 `while (cont == 'y')`를 쓰면 컴파일 에러(`variable cont might not have been initialized`)가 난다.
- 4-2의 **do-while**로 바꾸면 이 초기화가 필요 없어진다.
- `sc.next().charAt(0)`: 단어 하나를 읽어 첫 글자를 char로 꺼낸다. (3주차 메뉴 계산기에서 배운 방법)

---

## 7. [실습] 성적 처리

0 \~ 100 사이의 점수를 계속 입력받는다. 범위 밖의 값이 들어오면 입력을 끝내고 평균, 최대값, 최소값을 출력한다.

```java
import java.util.Scanner;

public class ScoreProcessing {
    public static void main(String[] args) {
        int val, cnt = 0, sum = 0, max = -1, min = 101;
        Scanner sc = new Scanner(System.in);
        System.out.println("0과 100 사이의 값을 입력 (그외 값은 종료) : ");
        val = sc.nextInt();
        while (val >= 0 && val <= 100) {
            cnt = cnt + 1;              // 입력 정수의 개수 세기
            sum = sum + val;            // 합 구하기
            if (val > max) max = val;   // 최대값 구하기
            if (val < min) min = val;   // 최소값 구하기
            System.out.println("0과 100 사이의 값을 입력 (그외 값은 종료) : ");
            val = sc.nextInt();
        }
        if (cnt != 0) {
            System.out.println("평균 : " + (double) sum / cnt);
            System.out.println("최대값 : " + max);
            System.out.println("최소값 : " + min);
        }
        sc.close();
    }
}
```

```
0과 100 사이의 값을 입력 (그외 값은 종료) :
30
0과 100 사이의 값을 입력 (그외 값은 종료) :
40
0과 100 사이의 값을 입력 (그외 값은 종료) :
50
0과 100 사이의 값을 입력 (그외 값은 종료) :
-1
평균 : 40.0
최대값 : 50
최소값 : 30
```

#### 이 실습에서 볼 패턴

- **입력 → 검사 → 처리 → 다시 입력**: 첫 값을 반복문 **밖에서** 한 번 읽고, 블록의 **마지막**에서 다음 값을 읽는다. 그래야 "종료 값"이 처리(합계 등)에 섞이지 않는다. 실습 1번(산술 평균)도 같은 구조다.
- **최대값/최소값 초기값**: max는 나올 수 있는 값보다 작은 `-1`, min은 큰 `101`로 시작한다. 그래야 첫 입력이 무조건 max와 min이 된다.
- **`(double) sum / cnt`**: 형변환이 나눗셈보다 먼저 일어나 실수 나눗셈이 된다. `(double)(sum / cnt)`로 쓰면 정수 나눗셈 결과를 바꾸는 것이라 소수점이 사라진다.
- **`if (cnt != 0)`**: 처음부터 범위 밖의 값을 넣으면 cnt가 0이다. 0으로 나누는 것을 막는다.

---

## 8. [실습] 메뉴 반복 처리하기: 조건문 실습에 반복 추가

3주차의 "메뉴 방식의 사칙 연산"을 `q`를 누를 때까지 반복하도록 바꾼다.

```java
...
boolean cont = true; char c;
while (cont) {  // cont가 false 될때 까지 무한 루프
    System.out.println("a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈, q : 종료");
    c = sc.next().charAt(0);

    if (c == 'q') {
        System.out.println("프로그램을 종료하였습니다.");
        cont = false;
    }
    else if (!(c == 'a' || c == 's' || c == 'm' || c == 'd')) {
        System.out.println("유효하지 않는 메뉴입니다.");
    }
    else {
        ... // 생략
    }
}
```

```
연산 (a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈, q : 종료)을 선택하세요.
a
첫 번째 숫자 (음수도 가능) >>
3
두 번째 숫자 (음수도 가능) >>
7
결과는 10.0입니다.
연산 (a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈, q : 종료)을 선택하세요.
q
프로그램을 종료하였습니다.
```

- **boolean 플래그로 반복 제어**: `cont`가 true인 동안 돌다가 `q`가 들어오면 false로 바꾼다. 그러면 다음 조건 검사에서 빠져나온다.
- **다른 풀이:** `while(true)`로 돌리면서 q일 때 `break;`, 잘못된 메뉴일 때 `continue;`를 써도 된다. break와 continue는 4-4에서 배운다. 플래그 방식과 결과는 같다.
- 생략된 부분(숫자 두 개 입력 → 계산 → 출력)은 [`code/MenuCalculatorWhile.java`](code/MenuCalculatorWhile.java)에 채워 넣었다.

---

## 9. [실습] 숫자 맞히기 게임

1 \~ 100 사이의 무작위 숫자를 맞힐 때까지 반복한다.

```java
import java.util.Random;
import java.util.Scanner;

public class NumberGuessing {
    public static void main(String[] args) {
        int answer = (new Random()).nextInt(100) + 1;   // 1~100 무작위 숫자
        int guess;
        Scanner sc = new Scanner(System.in);
        boolean cont = true;
        while (cont) {  // 정답이 될 때 까지 무한 루프
            System.out.println("예측값 ? ");
            guess = sc.nextInt();
            if (guess > answer) System.out.println("정답보다 크다");
            else if (guess < answer) System.out.println("정답보다 작다");
            else {
                System.out.println("정답!!!");
                cont = false;
            }
        }
        sc.close();
    }
}
```

```
예측값 ?
50
정답보다 크다
예측값 ?
25
정답보다 작다
...
예측값 ?
37
정답!!!
```

- `(new Random()).nextInt(100)`은 0 \~ 99이므로 `+ 1`을 해서 1 \~ 100으로 만든다. (3주차 홀짝 맞히기에서 배운 방법)
- 몇 번 만에 맞힐지 모르므로 **반복 횟수가 정해지지 않은 경우**다. 그래서 while이 어울린다.
- 4-2에서 "게임을 계속할지"를 묻는 바깥 반복문(do-while)을 추가한다.

---

## 더 알아보기: 반복문을 설계하는 방법

### 반복문의 세 요소

모든 반복은 다음 세 가지가 맞아야 의도한 횟수만큼 돌고 끝난다.

| 요소 | 하는 일 | 예 (`1~5`의 합) |
|---|---|---|
| ① 초기화 | 반복에 쓸 변수의 시작값 | `int i = 1, sum = 0;` |
| ② 조건 | 계속 반복할지 검사 | `i <= 5` |
| ③ 변화 | 조건이 언젠가 거짓이 되도록 변수를 바꿈 | `i++` |

- ③이 없거나 조건을 거짓으로 만들지 못하면 **무한 반복**이 된다. 예: `while (i <= 5) { sum += i; }` (i가 안 바뀜), `while (i != 10) i += 3;` (1, 4, 7, 10 … i가 1에서 시작하면 끝나지만 0에서 시작하면 10을 건너뛰어 끝나지 않는다)
- 반복을 손으로 추적할 때는 변수마다 열을 만든 **추적표**를 그린다.

### 자주 쓰는 반복 패턴

| 패턴 | 초기값 | 반복 안에서 | 예 |
|---|---|---|---|
| 합계(누적) | `sum = 0` | `sum += 값` | 총점 |
| 곱 | `prod = 1` | `prod *= 값` | 팩토리얼 |
| 개수 세기 | `cnt = 0` | 조건이 맞으면 `cnt++` | 합격자 수 |
| 최댓값 | `max = 첫 값` (또는 가장 작은 값) | `if (값 > max) max = 값` | 최고 점수 |
| 자릿수 분해 | | `n % 10`으로 꺼내고 `n /= 10` | 자릿수 합, 숫자 뒤집기 |

### 반복 횟수를 모를 때: 센티널(sentinel) 값

"0이 입력될 때까지", "q를 입력하면 끝"처럼 **끝을 알리는 특별한 값**(센티널)으로 반복을 멈춘다. 반복 횟수가 정해지지 않았으므로 `for`보다 `while`이 자연스럽다.

```java
int n = sc.nextInt();
while (n != 0) {     // 0 이 센티널
    sum += n;
    n = sc.nextInt();
}
```

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
int n = 0, s = 0;
while (n < 5) {
    n++;
    if (n == 3) continue;
    s += n;
}
System.out.println(n + " " + s);
```

<details><summary>풀이</summary>

`5 12` — n이 1, 2, 4, 5일 때만 더한다(1 + 2 + 4 + 5 = 12).

</details>

**02.** 다음 코드가 끝나지 않는 이유를 쓰고 고치시오.

```java
int i = 1;
while (i <= 10)
    System.out.println(i);
    i++;
```

<details><summary>풀이</summary>

중괄호가 없어서 `println`만 반복되고 `i++`는 반복문 밖에 있다. i가 계속 1이라 무한 반복한다.

```java
while (i <= 10) {
    System.out.println(i);
    i++;
}
```

</details>

**03.** 0이 입력될 때까지 정수를 입력받아 합계를 출력하는 코드를 `while`로 쓰시오.

<details><summary>풀이</summary>

```java
int sum = 0;
int n = sc.nextInt();
while (n != 0) {
    sum += n;
    n = sc.nextInt();
}
System.out.println(sum);
```

</details>

**04.** 1부터 n까지의 곱(n!)을 `while`로 구하는 코드를 쓰시오. 변수의 자료형도 생각하시오.

<details><summary>풀이</summary>

```java
long fact = 1;
int i = 1;
while (i <= n) {
    fact *= i;
    i++;
}
```

13!부터는 `int` 범위를 넘으므로 `long`을 쓴다. 곱을 구할 때는 초기값을 1로 둔다.

</details>

**05.** 다음 코드를 실행한 뒤 `i`의 값을 쓰시오.

```java
int i = 0;
while (i < 10) { i += 3; }
```

<details><summary>풀이</summary>

`12` — i는 0 → 3 → 6 → 9 → 12. 9일 때 조건이 참이라 한 번 더 더한다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
int n = 12345, rev = 0;
while (n > 0) {
    rev = rev * 10 + n % 10;
    n /= 10;
}
System.out.println(rev);
```

<details><summary>풀이</summary>

`54321` — 마지막 자리를 하나씩 꺼내 `rev`의 뒤에 붙인다.

</details>

**07.** 다음 코드를 실행한 뒤의 출력을 쓰시오.

```java
int y = 1;
while (y < 100) y *= 3;
System.out.println(y);
```

<details><summary>풀이</summary>

`243` — 1, 3, 9, 27, 81, 243. 81일 때 조건이 참이라 한 번 더 곱한다.

</details>

**08.** `int i = 0; while (i != 10) i += 3;`이 끝나지 않는 이유를 쓰고 고치시오.

<details><summary>풀이</summary>

i가 0, 3, 6, 9, 12 …로 10을 건너뛰어 `i != 10`이 계속 참이다. 같은지(`!=`) 대신 범위로 검사한다: `while (i < 10)`

</details>

**09.** 양의 정수를 계속 입력받다가 음수가 입력되면 멈추고, 입력된 양수의 개수와 평균을 출력하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
int cnt = 0, sum = 0;
int n = sc.nextInt();
while (n >= 0) {
    sum += n;
    cnt++;
    n = sc.nextInt();
}
if (cnt > 0) System.out.println(cnt + "개, 평균 " + (double) sum / cnt);
```

개수가 0이면 0으로 나누게 되므로 따로 처리한다.

</details>

---

[🏠 4주차 학습 가이드](../README.md) · **[📖 강의 노트](4-1-while-loop.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 4주차 학습 가이드: 반복문](../README.md) · 다음: [4-2. 반복문 2: do-while 문 ▶](4-2-do-while-loop.md)
