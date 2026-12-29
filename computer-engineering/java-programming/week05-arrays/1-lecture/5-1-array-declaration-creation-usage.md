# 5-1. 배열 1: 배열이란? · 배열 선언 및 생성 · 배열 사용

[🏠 5주차 학습 가이드](../README.md) · **[📖 강의 노트](5-1-array-declaration-creation-usage.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 5주차 학습 가이드: 배열](../README.md) · 다음: [5-2. 배열 2: 배열 정렬 · 배열 탐색 ▶](5-2-array-sorting-searching.md)

> 관련 코드: [`code/ArrayBasics.java`](code/ArrayBasics.java), [`code/ReferenceArray.java`](code/ReferenceArray.java), [`code/ArrayTypicalUsage.java`](code/ArrayTypicalUsage.java), [`code/ReadIntoArray.java`](code/ReadIntoArray.java), [`code/ScoreStatistics.java`](code/ScoreStatistics.java), [`2-quiz/ArrayQuiz.java`](../2-quiz/ArrayQuiz.java)

---

## 1. 배열이란?

- **많은 값을 한꺼번에 저장**할 수 있는 방법이다.
- 비슷한 유형의 데이터를 개별 변수에 따로 담지 않고 배열 하나에 담는다.
- 배열 이름에 **첨자(인덱스)** 를 붙여 원소에 접근한다.

```
score0, score1, score2, ... score99   ← 변수 100개
score[0], score[1], ..., score[99]    ← 배열 1개 + 인덱스
```

- 배열의 진짜 장점은 **인덱스에 변수를 쓸 수 있다**는 것이다. `score[i]`처럼 쓰면 4주차의 반복문([4-3 for 문](../../week04-iteration/1-lecture/4-3-for-loop.md))으로 원소 전체를 한 번에 처리할 수 있다. 변수 100개로는 이렇게 할 수 없다.
- 배열의 원소는 모두 **같은 타입**이다. 크기는 만들 때 정해지고 **나중에 바꿀 수 없다.** (실습 배열(1) 3번 "원소 제거" 참고)

---

## 2. 배열 선언 및 생성

```java
double [] array;          // double array[]도 가능하나 권장 x
array = new double[3];    // double 형 데이터 3개 저장 가능
```

아래 그림은 일반 변수와 배열을 나란히 비교한다.

![일반 변수와 배열 변수](images/array-declare.svg)

- 선언(`double [] array;`)은 **참조 변수만** 만든다. 실제 값을 담을 공간은 `new double[3]`으로 생성할 때 만들어진다.
- `double array[]`는 C 언어 스타일이다. 자바에서도 되지만, `double[]` 전체가 "double 배열 타입"이라는 뜻이 잘 드러나도록 **`double[] array`** 를 권장한다.
- `new`로 만든 배열의 원소는 **기본값으로 자동 초기화**된다. 정수는 `0`, 실수는 `0.0`, boolean은 `false`, char는 `'\u0000'`, 참조형은 `null`이다. (5-2 정렬 실습에서 "결과가 모두 0"이 나오는 이유)

---

## 3. 원소에 접근하기 (첨자)

```java
array[0] = 1.0;   // 첨자를 붙여 접근, 초기화
array[1] = 2.0;
array[2] = 3.0;
```

```
double real;   real = 3.0;      →  real  [ 3.0 ]

array ──▶ [ 1.0 | 2.0 | 3.0 ]
            [0]   [1]   [2]
```

- 인덱스는 **0부터** 시작한다. 크기가 3이면 사용할 수 있는 인덱스는 0, 1, 2이다.
- 즉 인덱스는 0 \~ `array.length - 1`까지이다(퀴즈 2번).
- 범위를 벗어난 인덱스(`array[3]`, `array[-1]`)를 쓰면 컴파일은 되지만 실행할 때 **`ArrayIndexOutOfBoundsException`** 이 발생한다. (퀴즈 2, 3번) 이 예외를 `try-catch`로 잡아 처리하는 방법은 [11-1](../../week11-exceptions/1-lecture/11-1-exception-handling-basics-order.md#3-예외-처리-순서)에서 배운다.

---

## 4. 선언과 동시에 초기화

- 선언과 동시에 초기화할 수 있다.
- 배열의 크기는 **초기화 값의 개수로 자동으로** 정해진다.
- 크기를 **명시적으로 기술하면 컴파일 오류**가 발생한다.

```java
double [] array = new double[] {1.0, 2.0, 3.0};
double [] array = {1.0, 2.0, 3.0};               // 축약 형태
```

```java
double [] array = new double[3] {1.0, 2.0, 3.0}; // ❌ 컴파일 오류
```

- 값을 초기화하지 않는 경우에는 `double [] data = new double[5];`처럼 개수를 지정해도 된다. 하지만 `double [] data = new double[]{1.0, 2.0, 3.0, 4.0, 5.0};`처럼 값을 지정한 경우에는 **반드시 개수를 지정해서는 안 된다**(퀴즈 1-③).
- 축약 형태 `{...}`는 **선언할 때만** 쓸 수 있다. 이미 선언된 변수에 다시 대입할 때는 `array = new double[] {4.0, 5.0};`처럼 `new double[]`을 붙여야 한다. `array = {4.0, 5.0};`은 컴파일 오류이다.
- 변수의 타입과 초기화 값의 타입이 맞아야 한다(퀴즈 1-①, ②).
  - `int test = new int[]{...};` → `int`는 숫자 값 타입이고 `int[]`는 int 배열 객체 타입이라 맞지 않는다. `int[] test`로 선언해야 한다.
  - `char[] symbol = {"h","o","u"};` → `"h"`는 String이다. `String[] symbol = {"h","o","u"};` 또는 `char[] symbol = {'h','o','u'};`로 써야 한다.

---

## 5. 레퍼런스형(객체) 배열

- 레퍼런스형인 경우 **추가 작업**이 필요하다.
- 배열 객체가 생성되면 객체의 **레퍼런스를 저장할 공간만** 확보된다. (실제 객체는 생성되지 않는다.)

```java
ExampleClass [] array = new ExampleClass[3];
for (int i = 0; i < 3; i++) {
    array[i] = new ExampleClass(i);
}
```

![레퍼런스형 배열](images/array-of-objects.svg)

- `new ExampleClass[3]` 직후에는 세 칸이 모두 `null`이다. 이 상태로 `array[0].메소드()`를 부르면 `NullPointerException`이 난다. 컴파일러가 미리 잡아 주지 않는 실행 중 예외(unchecked 예외)이다([11-2](../../week11-exceptions/1-lecture/11-2-checked-unchecked-custom-exceptions.md#2-unchecked-예외)).
- 그래서 반복문으로 **각 칸마다 `new`로 객체를 하나씩** 만들어 넣어야 한다.
- `String[] s = {"aa", "bb"};`처럼 쓰면 문자열 객체가 함께 만들어진다. 그래서 String 배열은 이 작업을 따로 할 필요가 없어 보인다. 직접 만든 클래스는 위 코드처럼 해야 한다. (클래스는 이후 주차에서 배움)

---

## 6. 배열 사용: 전형적인 사용 예

전형적인 사용 예를 배워두면 도움이 된다.

### 6-1. 출력

```java
int[] array = {1, 2, 3, 4, 5};
for (int i = 0; i < array.length; i++)
    System.out.println(array[i] + " ");
```

### 6-2. 원소의 합

```java
int sum = 0;
for (int i = 0; i < array.length; i++)
    sum += array[i];
```

### 6-3. 원소의 최대값 (위치까지)

```java
int max = array[0], maxPos = 0;
for (int i = 1; i < array.length; i++) {
    if (array[i] > max) {
        max = array[i];
        maxPos = i;
    }
}
System.out.println("최대 : " + max + ", 최대 위치 : " + maxPos);
```

### 6-4. 원소의 최소값 (위치까지)

```java
int min = array[0], minPos = 0;
for (int i = 1; i < array.length; i++) {
    if (array[i] < min) {
        min = array[i];
        minPos = i;
    }
}
System.out.println("최소 : " + min + ", 최소 위치 : " + minPos);
```

```
=== 결과 ===  (array = {1, 2, 3, 4, 5})
최대 : 5, 최대 위치 : 4
최소 : 1, 최소 위치 : 0
```

- `array.length`는 배열의 크기이다. 메소드가 아니라 **필드**라서 괄호를 붙이지 않는다. (String의 `length()`와 헷갈리지 말 것)
- 최대값과 최소값은 **첫 원소 `array[0]`로 시작**하고, 반복은 `i = 1`부터 한다. 4주차 성적 처리에서는 `max = -1`, `min = 101`처럼 "나올 수 없는 값"으로 시작했다. 배열은 값이 이미 다 있으므로 첫 원소로 시작하면 값의 범위를 몰라도 된다.
- `>`(엄격한 비교)를 쓰므로 최대값이 여러 개면 **가장 앞의 위치**가 maxPos가 된다. `>=`로 바꾸면 가장 뒤의 위치가 된다.
- 6-1은 `println`이라 `" "`를 붙여도 한 줄에 하나씩 찍힌다. 한 줄로 찍으려면 `print`를 써야 한다.

---

## 7. 값을 배열에 읽어들이기

몇 개가 입력될지 모를 때는 **최대 크기로** 배열을 만들어 두고, 실제 개수는 따로 센다.

```java
final int MAX_SIZE = 100;
int [] array = new int [MAX_SIZE];   // 최대 크기로
int val, idx = 0;
Scanner sc = new Scanner(System.in);
val = sc.nextInt();
while (val >= 0) {
    array[idx] = val; idx++;
    val = sc.nextInt();
}
System.out.println("읽어들인 데이터 개수 : " + idx);
```

```
=== 결과 ===  (입력: 10 20 30 -1)
읽어들인 데이터 개수 : 3
```

- `final`은 값을 바꿀 수 없는 **상수**이다. 크기 100을 여러 곳에서 쓸 때 숫자 대신 이름을 쓰면 뜻이 드러나고, 고칠 때도 한 곳만 고치면 된다.
- `idx`는 두 가지 역할을 한다. **"다음에 넣을 위치"** 이면서 **"지금까지 읽은 개수"** 다.
- 이후 처리는 `array.length`(100)가 아니라 **`idx`(실제 개수)** 까지만 해야 한다. 나머지 칸에는 기본값 0이 들어 있다.
- 값을 100개보다 많이 넣으면 `array[100]`에서 `ArrayIndexOutOfBoundsException`이 난다. 안전하게 하려면 `while (val >= 0 && idx < MAX_SIZE)`로 써야 한다.
- 4주차 "입력 → 검사 → 처리 → 다시 입력" 구조 그대로다. 종료 값(음수)은 배열에 들어가지 않는다.

---

## 8. [실습] 학생 성적 데이터 처리하기: 평균, 최대(소)값

```java
import java.util.Scanner;

public class ScoreStatistics {
    public static void main(String[] args) {
        int val, cnt = 0, sum = 0;
        int [] array = new int[100];

        Scanner sc = new Scanner(System.in);
        System.out.println("0과 100 사이의 값을 입력 (그외의 값 종료) : ");
        val = sc.nextInt();
        while (val >= 0 && val <= 100) {
            array[cnt] = val;
            cnt = cnt + 1;   // 입력 정수의 개수 세기
            System.out.println("0과 100 사이 값 입력 (그외의 값 종료) : ");
            val = sc.nextInt();
        }

        if (cnt != 0) {
            sum = array[0];                          // 합도 첫 원소부터 시작
            int min = array[0];
            int max = array[0];
            for (int i = 1; i < cnt; i++) {
                sum += array[i];                     // 합 구하기
                if (array[i] > max) max = array[i];  // 최대값 구하기
                if (array[i] < min) min = array[i];  // 최소값 구하기
            }
            System.out.println("평균 : " + (double) sum / cnt);
            System.out.println("최대값 : " + max);
            System.out.println("최소값 : " + min);
        } else {
            System.out.println("입력된 성적이 없습니다.");
        }
        sc.close();
    }
}
```

실행 화면(입력 50, 60, 70, -1):

```
=== 결과 ===
0과 100 사이의 값을 입력 (그외의 값 종료) :
50
0과 100 사이 값 입력 (그외의 값 종료) :
60
0과 100 사이 값 입력 (그외의 값 종료) :
70
0과 100 사이 값 입력 (그외의 값 종료) :
-1
평균 : 60.0
최대값 : 70
최소값 : 50
```

- 4주차 성적 처리(`ScoreProcessing`)는 입력받는 순간 합과 최대·최소를 계산했다. 여기서는 **일단 배열에 모두 저장한 뒤** 반복문으로 처리한다. 값이 남아 있으니 정렬(5-2)이나 표준편차(과제 4번)처럼 **두 번 이상 훑어야 하는 처리**도 할 수 있다.
- 최대·최소와 합을 **한 반복문에서** 구한다. 셋 다 `array[0]`으로 시작하고 `i = 1`부터 나머지를 처리한다.

> ⚠ **주의: 합에서 `array[0]`이 빠지는 경우**
> 최대·최소에 맞춰 `i = 1`부터 돌리면서 `sum = 0`으로 시작하면 **`array[0]`이 합에 빠진다.** 50, 60, 70을 넣으면 평균이 60.0이 아니라 `43.333333333333336`(= 130 / 3)이 나온다. 합도 `sum = array[0]`으로 시작하거나, 합만 따로 `i = 0`부터 더해야 한다.

> ⚠ **주의: if 문이 한 줄에만 걸리는 경우**
> `if (cnt != 0)` 뒤에 중괄호 없이 평균만 쓰면, 처음부터 범위 밖 값을 넣었을 때(cnt = 0) 평균은 출력되지 않지만 최대값·최소값은 **0**으로 출력된다. 세 줄을 모두 `if (cnt != 0) { ... }` 안에 넣어야 한다.
> → [`code/ScoreStatistics.java`](code/ScoreStatistics.java)

---

## 더 알아보기: 배열의 성질과 메모리

### 배열의 다섯 가지 성질

1. **같은 자료형**의 값만 담는다. `int[]`에는 `int`만 들어간다.
2. **크기가 고정**된다. 만든 뒤에는 늘리거나 줄일 수 없다. 크기를 바꾸려면 새 배열을 만들어 복사한다(`Arrays.copyOf`). 크기가 변해야 하면 `ArrayList`를 쓴다([12-3](../../week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md#2-arraylist)).
3. 원소는 **첨자(index) 0부터** `length - 1`까지이다. 범위를 벗어나면 실행 중 `ArrayIndexOutOfBoundsException`이 난다(컴파일 오류가 아니다).
4. `배열.length`는 **필드**이다(괄호 없음). 문자열의 `length()`는 메소드라 괄호가 있다.
5. 배열은 **객체**이다. 배열 변수에는 배열의 참조가 저장되고, 원소는 힙에 연속으로 놓인다.

### 원소의 기본값

| 원소의 자료형 | 기본값 |
|---|---|
| `byte`, `short`, `int`, `long` | `0` |
| `float`, `double` | `0.0` |
| `char` | `'\u0000'` (빈 문자) |
| `boolean` | `false` |
| 참조형 (`String`, 클래스) | `null` |

### 배열과 메소드

- 배열을 메소드에 넘기면 **참조가 복사**된다. 메소드 안에서 원소를 바꾸면 호출한 쪽의 배열도 바뀐다([7-4](../../week07-classes/1-lecture/7-4-argument-passing-command-line-arguments.md#2-배열-인수)).
- 배열 두 개의 내용을 비교할 때 `==`와 `a.equals(b)`는 **같은 배열 객체인지**를 본다. 내용 비교는 `Arrays.equals(a, b)`를 쓴다.
- 배열을 출력할 때 `System.out.println(a)`는 `[I@1b6d3586` 같은 참조 정보가 나온다. 내용은 `Arrays.toString(a)`로 출력한다.

### 배열에서 자주 쓰는 알고리즘

| 하고 싶은 일 | 방법 |
|---|---|
| 뒤집기 | 앞 `i`와 뒤 `length - 1 - i`를 `length / 2`번 맞바꾼다 |
| 개수 세기 (도수) | 값을 첨자로 쓰는 배열: `cnt[v]++` |
| 최댓값 · 최솟값 | 첫 원소로 초기화하고 비교 |
| 평균 | 합 / `length` (실수 나눗셈) |

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
int[] d = new int[3];
double[] dd = new double[2];
String[] ss = new String[2];
boolean[] bb = new boolean[1];
System.out.println(d[0] + " " + dd[1] + " " + ss[0] + " " + bb[0]);
```

<details><summary>풀이</summary>

`0 0.0 null false` — `new`로 만든 배열의 원소는 기본값으로 초기화된다.

</details>

**02.** `int[] a = {10, 20, 30};`에서 `a[3]`에 접근하면 어떻게 되는지 쓰고, 배열의 마지막 원소를 나타내는 식을 쓰시오.

<details><summary>풀이</summary>

실행 중 `ArrayIndexOutOfBoundsException`이 난다(첨자는 0\~2). 마지막 원소는 `a[a.length - 1]`이다.

</details>

**03.** 정수 배열 `a`의 최대값과 그 위치를 구하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
int max = a[0], pos = 0;
for (int i = 1; i < a.length; i++) {
    if (a[i] > max) {
        max = a[i];
        pos = i;
    }
}
```

최대값의 초기값을 0으로 두면 모든 원소가 음수일 때 틀린다. 첫 원소로 둔다.

</details>

**04.** 다음 코드를 실행하면 어떻게 되는지 쓰고 고치시오.

```java
Student[] list = new Student[3];
list[0].setName("홍길동");
```

<details><summary>풀이</summary>

`new Student[3]`은 참조를 담을 칸만 만들고 객체는 만들지 않는다. `list[0]`이 `null`이라 `NullPointerException`이 난다. `list[0] = new Student();`로 객체를 먼저 만든다.

</details>

**05.** 배열 선언 중 옳은 것을 모두 고르시오.

1. `int[] a = new int[3];`
2. `int a[] = {1, 2};`
3. `int[3] a;`
4. `int[] a = new int[]{1, 2, 3};`
5. `int[] a = new int[3]{1, 2, 3};`

<details><summary>풀이</summary>

1, 2, 4 — 선언에는 크기를 쓰지 않으며(3번 오류), 초기값을 주면서 크기를 함께 쓸 수 없다(5번 오류).

</details>

---

[🏠 5주차 학습 가이드](../README.md) · **[📖 강의 노트](5-1-array-declaration-creation-usage.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 5주차 학습 가이드: 배열](../README.md) · 다음: [5-2. 배열 2: 배열 정렬 · 배열 탐색 ▶](5-2-array-sorting-searching.md)
