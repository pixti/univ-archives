# 4-4. 반복문 4: break · continue · 이중 for · foreach

[🏠 4주차 학습 가이드](../README.md) · **[📖 강의 노트](4-1-while-loop.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 4-3. 반복문 3: for 문](4-3-for-loop.md) · 다음: [4주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/BreakExample.java`](code/BreakExample.java), [`code/PrimeCheck.java`](code/PrimeCheck.java), [`code/ContinueOddSum.java`](code/ContinueOddSum.java), [`code/StarPattern.java`](code/StarPattern.java), [`code/MultiplicationTableAll.java`](code/MultiplicationTableAll.java), [`code/PrimesBelowN.java`](code/PrimesBelowN.java), [`code/ForEach.java`](code/ForEach.java), [`2-quiz/IterationQuiz.java`](../2-quiz/IterationQuiz.java)

---

## 1. break 문

반복문을 사용할 때 **특정 조건을 만족해서 더 이상 반복하지 않을 때** 사용한다.

```java
int r;
for (r = 0; r < 10; r++) {
    if (r == 3)
        break;
}
// 여기서 r은 3
```

- break를 만나면 **가장 가까운(자신을 감싼) 반복문 하나**만 빠져나온다. 이중 반복문 안쪽에서 break하면 바깥 반복은 계속된다. (아래 "n보다 작은 소수 찾기")
- break로 빠져나오면 **증감식도 실행되지 않는다.** 그래서 위 코드에서 r은 4가 아니라 3이다.
- 3주차 switch 문의 break([3-3](../../week03-conditionals/1-lecture/3-3-if-practice-switch-statement.md#2-switch-문))와 같은 키워드다. switch 안에서는 switch를, 반복문 안에서는 반복문을 빠져나온다.

`x = 0; for (;;) { if (x > 10) break; System.out.print(x + " "); x++; }`의 출력은 `0 1 2 3 4 5 6 7 8 9 10`이다(퀴즈 1-④). break 검사가 출력보다 **앞에** 있으므로, x가 11이 되는 순간 출력 전에 빠져나와 10까지 출력된다.

---

## 2. [실습] 소수 판별하기

n보다 작은 수 중에 n을 나누어 떨어지게 하는 수가 있으면 **더 이상 반복할 필요가 없다.**

```java
import java.util.Scanner;

public class PrimeCheck {
    public static void main(String[] args) {
        System.out.println("n의 값을 입력하시오. ");
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int i;
        for (i = 2; i < n; i++) {
            if ((n % i) == 0) break;
        }
        if (i == n) System.out.println("소수입니다.");
        else System.out.println("소수가 아닙니다.");
        sc.close();
    }
}
```

```
n의 값을 입력하시오.
17
소수입니다.
```

#### `i == n`으로 소수를 판단하는 이유

- 2 \~ n-1 중 나누어 떨어지는 수가 **없으면** 끝까지 돌고, 조건 `i < n`이 깨질 때 i는 **n**이다.
- 나누어 떨어지는 수가 **있으면** break로 중간에 나오므로 i는 n보다 **작다.**
- 반복이 끝난 뒤 i를 써야 하므로 `int i;`를 for 문 **밖에서** 선언했다. (4-3 "반복 변수의 범위")
- n이 1 이하이면 반복을 한 번도 안 돈다. i는 2라서 `i == n`이 false가 되고 "소수가 아닙니다"가 나온다. 1은 소수가 아니므로 결과가 맞다. 단, n = 2이면 i = 2 = n이라서 "소수입니다"가 나온다. 이것도 맞다.
- 실제로는 √n까지만 검사해도 충분하다(`i * i <= n`). 수업에서는 단순한 형태로 배웠다.

---

## 3. continue 문

반복문을 사용할 때 **특정 조건을 만족하면 continue 아래의 문장들은 실행하지 않는다.** 바로 다음 반복으로 넘어간다.

```java
int sum = 0;
for (int i = 1; i <= 100; i++) {
    if ((i % 2) == 0) continue;
    sum += i;   // 짝수일때 실행되지 않음
}
System.out.println("홀수의 합" + sum);   // 홀수의 합2500
```

- for 문에서 continue를 만나면 **증감식(i++)으로 이동한 뒤** 조건을 검사한다.
- while 문에서 continue를 쓸 때는 조심해야 한다. 증감 문장이 continue **아래**에 있으면 건너뛰어져서 무한루프가 될 수 있다.
- break는 반복을 **끝내고**, continue는 이번 회차만 **건너뛴다.**

```mermaid
flowchart LR
    C{"반복 조건"} -->|true| B1["앞부분 문장"]
    B1 --> K{"break / continue?"}
    K -->|break| E["반복문 탈출<br/>(증감식도 실행 안 함)"]
    K -->|continue| U["증감식"]
    K -->|해당 없음| B2["뒷부분 문장"] --> U
    U --> C
    C -->|false| E
```

출력이 `홀수의 합2500`처럼 붙어 나온다. `"홀수의 합 : "`처럼 띄어 쓰는 편이 보기 좋다.

---

## 4. 이중 for 문

for 문 안에 또 다른 for 문이 중첩되어 있는 형태다.

```java
int r, c;
for (r = 0; r < 5; r++) {
    for (c = 0; c < 5; c++)
        System.out.print("*");
    System.out.println("");
}
```

```
=== 결과 ===
*****
*****
*****
*****
*****
```

안쪽 반복 조건이 바깥 반복 변수에 따라 달라지면 삼각형이 된다.

```java
int r, c;
for (r = 0; r < 5; r++) {
    for (c = 0; c < (r + 1); c++)
        System.out.print("*");
    System.out.println("");
}
```

```
=== 결과 ===
*
**
***
****
*****
```

![이중 for 문으로 삼각형 찍기](images/nested-loop-triangle.svg)

#### 이중 반복문 읽는 법

- **바깥 반복 = 행(row)**, **안쪽 반복 = 열**(column)로 생각하면 쉽다.
- 바깥이 한 번 돌 때 안쪽은 **처음부터 끝까지** 다 돈다. 5×5이면 `print("*")`가 25번 실행된다.
- 안쪽 for가 끝난 뒤 `println`으로 줄을 바꾼다. 이 줄이 안쪽 for 안에 들어가면 별이 한 줄에 하나씩 찍힌다.
- 두 번째 예제에서 r행에는 r+1개의 별이 찍힌다. (0행 → 1개, 4행 → 5개)

`for (x = 0; x < 3; x++) { for (y = 0; y <= 2; y++) System.out.println(x); System.out.println(); }`에서 바깥 x는 0 → 1 → 2, 안쪽 y는 매번 0 → 1 → 2로 돈다(퀴즈 1-③). 정답은 `000`(줄바꿈) `111`(줄바꿈) `222`(줄바꿈)이다.

> ⚠ **주의:** 정확히는 안쪽이 `println(x)`라서 숫자 하나마다 줄이 바뀐다. 실제 출력은 `0` `0` `0` `(빈 줄)` `1` `1` `1` `(빈 줄)` `2` `2` `2` `(빈 줄)`로 한 줄에 하나씩 나온다. 안쪽이 `print(x)`였다면 `000` / `111` / `222`가 된다.

실습 4번(피라미드)은 이중 반복문으로 별과 공백을 한 칸씩 찍는 문제다. "각 행마다 별이 시작하는 열과 끝나는 열"을 변수로 두고 행마다 바꾼다. ([`3-practice/iteration1/Pyramid.java`](../3-practice/iteration1/Pyramid.java))

---

## 5. [실습] 구구단 전체 출력하기

```java
public class MultiplicationTable {
    public static void main(String[] args) {
        int dan, index;
        for (dan = 2; dan <= 9; dan++) {
            System.out.println(dan + "단");
            for (index = 1; index <= 9; index++) {
                System.out.println(dan + " * " + index + " = " + dan*index);
            }
            System.out.println("");
        }
    }
}
```

```
2단
2 * 1 = 2
2 * 2 = 4
...
2 * 9 = 18

3단
3 * 1 = 3
...
9 * 9 = 81
```

#### ** 4-1, 4-3의 "특정 구구단 출력하기"는 단(dan)을 입력받았다. 이번에는 

단을 바깥 for로 돌리면서** 안쪽에 그 코드를 그대로 넣었다.

---

## 6. [실습] n보다 작은 소수 찾기

2번 "소수 판별하기"를 바깥 for로 감싸서 2 \~ n-1의 모든 수(p)를 검사한다.

```java
import java.util.Scanner;

public class PrimesBelowN {
    public static void main(String[] args) {
        System.out.println("n의 값을 입력하시오. ");
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        String result = "";
        int i, p;
        for (p = 2; p < n; p++) {
            for (i = 2; i < p; i++) {
                if ((p % i) == 0) break;
            }
            if (i == p) result = result + " " + p;
        }
        System.out.println(n + " 보다 작은 소수 : " + result);
        sc.close();
    }
}
```

```
n의 값을 입력하시오.
100
100 보다 작은 소수 :  2 3 5 7 11 13 17 19 23 29 31 37 41 43 47 53 59 61 67 71 73 79 83 89 97
```

- 안쪽 for의 `break`는 **안쪽 for만** 빠져나온다. 바깥 for(p)는 계속 돈다.
- `result = result + " " + p`: 문자열에 소수를 이어 붙여 두었다가 마지막에 한 번에 출력한다. 첫 소수 앞에도 공백이 붙으므로 `:` 뒤에 공백이 두 칸 나온다.

> ⚠ **주의:** `String result = "1";`, `for (p = 3; ...)`처럼 시작하면 결과가 `1 3 5 7 11 ...`로 나온다. **1은 소수가 아니고, 2(유일한 짝수 소수)가 빠진다.** 위 코드처럼 `result = ""`, `p = 2`에서 시작해야 한다.

---

## 7. foreach 문

- 배열이나 컬렉션에 있는 **모든 요소에 대해 반복**하는 문장이다.
- **인덱스를 사용해 직접 접근하지 않는다.**
- 배열 요소의 개수에 딱 맞게 루프를 돌리는 작업이다.
- 배열뿐 아니라 컬렉션(`ArrayList`, `HashSet` 등)에도 쓴다. 컴파일러가 foreach를 **Iterator**로 바꿔 주기 때문에, 인덱스가 없는 Set도 foreach로 돌 수 있다([12-2 반복자](../../week12-generics/1-lecture/12-2-collections-iterator-set.md#2-반복자-iterator)).

```java
int[] array = {88, 67, 56, 77, 99, 90, 44};
int total = 0;
for (int number : array)    // foreach : for(자료형 변수 : 배열 또는 컬렉션)
    total += number;
System.out.println(total);  // 521

// foreach를 for문으로
total = 0;
for (int counter = 0; counter < array.length; counter++)
    total += array[counter];
System.out.println(total);  // 521
```

| | foreach | 일반 for |
|---|---|---|
| 형식 | `for (int number : array)` | `for (int i = 0; i < array.length; i++)` |
| 요소 접근 | `number` (요소 값이 차례로 들어옴) | `array[i]` |
| 인덱스 | 없음 | i |
| 요소 값 바꾸기 | 불가 (복사본이라 `number = 0`은 배열에 영향 X) | 가능 (`array[i] = 0`) |

- 파이썬의 `for number in array:`와 같은 모양이다. 자바는 `:`를 "in"으로 읽으면 된다.
- `array.length`는 배열의 요소 개수다(여기서는 7). 배열 인덱스는 0부터 `length - 1`까지다. 배열은 [5주차](../../week05-arrays/1-lecture/5-1-array-declaration-creation-usage.md)에 자세히 배운다.
- 인덱스가 필요하거나(몇 번째인지 출력), 배열 값을 바꾸거나, 거꾸로 돌 때는 일반 for를 쓴다.

> ⚠ **주의:** 같은 누적 변수로 다시 합을 구할 때는 두 번째 반복 전에 `total = 0;`으로 되돌려야 한다. 빠뜨리면 첫 번째 합에 이어서 더해져 두 번째 출력이 521이 아니라 1042가 된다.

---

## 8. [실습] 학생 성적 처리하기

```java
public class ForEach {
    public static void main(String[] args) {
        int[] array = {88, 67, 56, 77, 99, 90, 44};
        double avg;
        int max = 0, min = 100, sum = 0;

        for (int number : array) {
            sum += number;
            if (number > max) max = number;
            if (number < min) min = number;
        }
        avg = ((double) sum) / array.length;
        System.out.println("평균 : " + avg);
        System.out.println("최고 : " + max);
        System.out.println("최저 : " + min);
    }
}
```

```
평균 : 74.42857142857143
최고 : 99
최저 : 44
```

- 4-1 "성적 처리"(while)와 같은 문제다. 이번에는 값을 입력받지 않고 배열에 들어 있는 값을 foreach로 돈다.
- max는 점수의 최솟값인 0, min은 최댓값인 100으로 시작한다. 그래서 첫 요소가 무조건 max와 min을 갱신한다. (4-1에서는 -1, 101을 썼다. 둘 다 "나올 수 있는 값의 바깥"이라 같은 결과다.)
- `((double) sum) / array.length`: sum을 double로 바꾼 뒤 나눠서 실수 결과를 얻는다.

---

## 더 알아보기: 반복 제어와 중첩 반복

### break와 continue가 이동하는 곳

| 문장 | while / do-while | for |
|---|---|---|
| `break` | 반복문 바로 다음 문장 | 반복문 바로 다음 문장 (증감식 실행 안 함) |
| `continue` | **조건 검사**로 | **증감식**으로 → 조건 검사 |

- `while`에서 `continue`를 쓸 때 변수를 바꾸는 문장이 `continue` 아래에 있으면 건너뛰어져 무한 반복이 될 수 있다.

### 레이블이 붙은 break (이중 반복을 한 번에 빠져나오기)

`break`는 자신을 감싼 **가장 안쪽** 반복문 하나만 빠져나온다. 바깥 반복까지 한 번에 끝내려면 바깥 반복문에 레이블을 붙인다.

```java
outer:
for (int p = 1; p <= 3; p++) {
    for (int q = 1; q <= 3; q++) {
        if (p * q == 4) break outer;    // 바깥 for 까지 끝낸다
        System.out.print(p * q + " ");
    }
}
// 출력 : 1 2 3 2
```

- `continue 레이블;`은 바깥 반복의 다음 회차로 넘어간다.

### 중첩 반복의 실행 횟수

| 중첩 반복 | 안쪽 문장 실행 횟수 |
|---|---|
| `for (p = 0; p < n; p++) for (q = 0; q < m; q++)` | n × m |
| `for (p = 0; p < n; p++) for (q = 0; q < p; q++)` | 0 + 1 + … + (n-1) = n(n-1)/2 |
| `for (p = 0; p < n; p++) for (q = p; q < n; q++)` | n + (n-1) + … + 1 = n(n+1)/2 |

### for-each(향상된 for)의 특징과 한계

`for (자료형 변수 : 배열)`은 배열의 원소를 처음부터 끝까지 하나씩 **복사해서** 변수에 넣는다.

- 첨자(i)가 없으므로 "몇 번째인지"가 필요하면 일반 for를 쓴다.
- 변수에 다른 값을 넣어도 **배열은 바뀌지 않는다**(복사본이기 때문).
- 거꾸로 돌거나 일부만 돌 수 없다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
for (int p = 1; p <= 3; p++) {
    for (int q = 1; q <= 3; q++) {
        if (q == 2) break;
        System.out.print(p + "" + q + " ");
    }
}
```

<details><summary>풀이</summary>

`11 21 31 ` — `break`는 자신을 감싼 **안쪽** 반복문만 빠져나온다. 바깥 반복은 계속된다.

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
int[] arr = {3, 1, 2};
for (int v : arr) v *= 2;
System.out.println(java.util.Arrays.toString(arr));
```

<details><summary>풀이</summary>

`[3, 1, 2]` — for-each의 `v`는 원소 값을 **복사한 변수**이므로 바꿔도 배열은 그대로이다. 배열을 바꾸려면 `for (int i = 0; i < arr.length; i++) arr[i] *= 2;`

</details>

**03.** 다음 모양을 출력하는 이중 for 문을 쓰시오.

```text
*****
****
***
**
*
```

<details><summary>풀이</summary>

```java
for (int r = 0; r < 5; r++) {
    for (int c = 0; c < 5 - r; c++)
        System.out.print("*");
    System.out.println();
}
```

</details>

**04.** 2부터 n까지의 소수를 모두 출력하는 코드를 `break`를 사용하여 쓰시오.

<details><summary>풀이</summary>

```java
for (int i = 2; i <= n; i++) {
    boolean prime = true;
    for (int j = 2; j * j <= i; j++) {
        if (i % j == 0) { prime = false; break; }
    }
    if (prime) System.out.print(i + " ");
}
```

</details>

**05.** `break`와 `continue`의 차이를 쓰시오. `for` 문에서 `continue`를 만나면 다음에 실행되는 부분은 무엇인가?

<details><summary>풀이</summary>

`break`는 반복문을 끝내고, `continue`는 이번 회차의 남은 문장만 건너뛴다. `for` 문에서 `continue`를 만나면 **증감식**으로 가서 조건을 다시 검사한다.

</details>

**06.** 다음 코드를 실행한 뒤 `sum`의 값을 쓰시오.

```java
int sum = 0;
for (int k = 1; k <= 10; k++) {
    if (k % 2 == 0) continue;
    if (k > 7) break;
    sum += k;
}
```

<details><summary>풀이</summary>

`16` — 홀수 1, 3, 5, 7을 더하고 k = 9에서 `break`

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
outer:
for (int p = 1; p <= 3; p++) {
    for (int q = 1; q <= 3; q++) {
        if (p * q == 4) break outer;
        System.out.print(p * q + " ");
    }
}
```

<details><summary>풀이</summary>

`1 2 3 2 ` — p = 2, q = 2에서 곱이 4가 되어 바깥 반복까지 끝난다.

</details>

**08.** 다음 코드를 실행한 뒤 `cnt`의 값을 쓰시오.

```java
int cnt = 0;
for (int p = 0; p < 4; p++)
    for (int q = p; q < 4; q++)
        cnt++;
```

<details><summary>풀이</summary>

`10` — 4 + 3 + 2 + 1

</details>

**09.** 다음 모양을 출력하는 이중 for 문을 쓰시오.

```text
  *
 ***
*****
```

<details><summary>풀이</summary>

```java
for (int r = 1; r <= 3; r++) {
    for (int s = 0; s < 3 - r; s++) System.out.print(" ");
    for (int s = 0; s < 2 * r - 1; s++) System.out.print("*");
    System.out.println();
}
```

r행의 공백은 3 - r개, 별은 2r - 1개이다.

</details>

**10.** for-each로 배열 `arr = {3, 8, 2, 9, 4}`의 최댓값을 구하는 코드를 쓰고, for-each로는 최댓값의 **위치**를 구하기 어려운 이유를 쓰시오.

<details><summary>풀이</summary>

```java
int max = arr[0];
for (int v : arr) if (v > max) max = v;    // 9
```

for-each에는 첨자가 없어 몇 번째 원소인지 알 수 없다. 위치가 필요하면 일반 for 문(`for (int i = 0; i < arr.length; i++)`)을 쓴다.

</details>

**11.** 다음 코드를 실행한 뒤 `count`의 값을 쓰시오.

```java
int count = 0;
for (int i = 1; i <= 20; i++) {
    if (i % 3 == 0) continue;
    if (i > 10) break;
    count++;
}
```

<details><summary>풀이</summary>

`7` — 1\~10 중 3의 배수(3, 6, 9)를 건너뛴 7개(1, 2, 4, 5, 7, 8, 10)를 세고 `i = 11`에서 `break`로 종료한다.

</details>

**12.** 다음 코드의 실행 결과를 쓰시오.

```java
for (int i = 1; i <= 4; i++) {
    for (int j = 1; j <= i; j++) System.out.print(j);
    System.out.println();
}
```

<details><summary>풀이</summary>

```text
1
12
123
1234
```

</details>

---

## 4주차 핵심 요약 및 함정

- ⚠ **`break`와 증감식**: `break`를 만나면 `for` 문의 증감식도 실행되지 않고 즉시 반복문을 빠져나온다.
- ⚠ **`while`에서의 `continue`**: `while` 문에서 반복 변수를 바꾸는 문장이 `continue` 아래에 있으면 건너뛰어져 무한 반복이 된다(`for` 문은 증감식으로 이동).
- ⚠ **for-each 변수는 복사본**: `for (int v : arr) v = 0;`처럼 변수를 바꿔도 원본 배열은 바뀌지 않는다.
- ⚠ **반복 변수의 범위**: `for (int i = 0; ...)` 안에서 선언한 `i`는 반복문이 끝나면 사라진다.

---

[🏠 4주차 학습 가이드](../README.md) · **[📖 강의 노트](4-1-while-loop.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 4-3. 반복문 3: for 문](4-3-for-loop.md) · 다음: [4주차 강의 예제 코드 ▶](code/README.md)
