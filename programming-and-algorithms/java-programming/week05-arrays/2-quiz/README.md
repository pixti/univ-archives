# 5주차 퀴즈

[🏠 5주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/5-1-array-declaration-creation-usage.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 5주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [5주차 실습 ▶](../3-practice/README.md)

| 파일 | 내용 |
|---|---|
| [ArrayQuiz.java](#배열) | 배열 1\~8번: 선언·초기화 오류 수정, 범위를 벗어난 인덱스, `clone()` vs 대입(⚠ 4·5번 자주 틀리는 부분), 2차원 배열·Jagged 배열 생성, 행마다 원소 개수 |

---

## 배열

`5강 퀴즈` · 📄 [`ArrayQuiz.java`](ArrayQuiz.java)

| 문제 | 메소드 |
|---|---|
| 1. 다음 문장에서 잘못된 부분을 찾아 수정하시오. | `q1_1()` \~ `q1_3()` |
| 2. 다음 코드에서 잘못된 부분을 찾아 수정하시오. | `q2()` |
| 3. 다음 코드의 출력 결과를 쓰고 그 이유를 설명하시오. | `q3()` |
| 4. `int[] myArray1 = new int[]{3,1,2,3};`일 때 표의 각 코드의 출력 결과를 쓰시오. | `q4()` |
| 5. 4번과 같은 결과가 나오는 이유를 설명하시오. | `q5()` |
| 6. 다음 값을 가지는 2x3 int형 배열 data를 생성하시오. (1 2 3 / 6 5 4 / 7 4 5) | `q6()` |
| 7. 다음 값을 가지는 2차원 int형 배열 data를 생성하시오. (1 2 3 / 6 5 / 7 4 5 8) | `q7()` |
| 8. 7번에서 만든 배열의 각 행의 원소 개수를 for 문을 사용하여 출력하시오. | `q8()` |

1번의 세 문장은 다음과 같다.

```java
int test = new int[]{1,2,3,4,5};                        // ①
char [] symbol = {"h","o","u"};                         // ②
double [] data = new double[5]{1.0,2.0,3.0,4.0,5.0};    // ③
```

2번과 3번의 코드는 다음과 같다.

```java
// 2번
int[] test = new int[10];
for (int i = 1; i <= 10; i++) test[i] = 0;

// 3번
char[] array = new char[]{'h','o','u','s','e'};
for (int i = 0; i <= array.length; i++) System.out.print(array[i] + " ");
```

4번의 표는 다음과 같다.

```java
(왼쪽)  myArray2 = myArray1.clone();  myArray2[1] = 0;  System.out.println(myArray1[1]);
(오른쪽) myArray2 = myArray1;          myArray2[1] = 0;  System.out.println(myArray1[1]);
```

각 문제에는 정답과 해설을 적고, 헷갈리기 쉬운 오답은 ⚠ **주의**로 표시하였다.

**실행 결과**

```text
===== 1-① =====
[1, 2, 3, 4, 5]
===== 1-② =====
[h, o, u] / [h, o, u]
===== 1-③ =====
[1.0, 2.0, 3.0, 4.0, 5.0]
===== 2 =====
틀린 코드 → java.lang.ArrayIndexOutOfBoundsException: Index 10 out of bounds for length 10
고친 코드 → [0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
===== 3 =====
h o u s e
→ java.lang.ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5
===== 4 =====
왼쪽 (clone)  : 1
오른쪽 (대입) : 0
===== 5 =====
clone : myArray1 == myArray2 ? false
대입  : myArray1 == myArray2 ? true
===== 6 =====
1 2 3
6 5 4
7 4 5
===== 7 =====
1 2 3
6 5
7 4 5 8
===== 8 =====
0행의 원소 개수 : 3
1행의 원소 개수 : 2
2행의 원소 개수 : 4
전체 원소 개수 : 9
```

## 1-①  int test = new int\[]{1,2,3,4,5};

int는 숫자 값 타입이고, `int[]`는 int 배열 객체 타입이므로 타입이 맞지 않는다. `int[] test = new int[]{1,2,3,4,5};`로 선언해야 한다.

컴파일 오류 메시지는 `incompatible types: int[] cannot be converted to int`이다.

<!-- code: ArrayQuiz.java#q1_1 -->
```java
// 1-①  int test = new int[]{1,2,3,4,5};
static void q1_1() {
    // int test = new int[]{1, 2, 3, 4, 5};   // ❌ 컴파일 오류
    int[] test = new int[]{1, 2, 3, 4, 5};    // ✅
    System.out.println(java.util.Arrays.toString(test));
}
```
<!-- /code -->

## 1-②  char \[] symbol = {"h","o","u"};

`String[] symbol = {"h","o","u"};`로 하든지 `char [] symbol = {'h','o','u'};`로 해야 한다.

큰따옴표 "h"는 문자열(String), 작은따옴표 'h'는 문자(char)이다(2주차 자료형). 배열의 타입과 원소의 타입이 같아야 한다.

<!-- code: ArrayQuiz.java#q1_2 -->
```java
// 1-②  char [] symbol = {"h","o","u"};
static void q1_2() {
    // char [] symbol = {"h", "o", "u"};     // ❌ String 을 char 칸에 넣을 수 없음
    String[] symbol1 = {"h", "o", "u"};      // ✅ 방법 1 : 배열 타입을 String[] 로
    char [] symbol2 = {'h', 'o', 'u'};       // ✅ 방법 2 : 원소를 char 로
    System.out.println(java.util.Arrays.toString(symbol1) + " / " + java.util.Arrays.toString(symbol2));
}
```
<!-- /code -->

## 1-③  double \[] data = new double\[5]{1.0,2.0,3.0,4.0,5.0};

값을 초기화하지 않는 경우에는 `double [] data = new double[5];`처럼 개수를 지정해도 되지만, `double [] data = new double[]{1.0, 2.0, 3.0, 4.0, 5.0};`처럼 값을 지정한 경우에는 반드시 개수를 지정해서는 안 된다.

크기는 초기화 값의 개수로 자동으로 정해진다(5-1 강의 "명시적으로 기술할 경우 컴파일 오류"). 축약형 `double [] data = {1.0, 2.0, 3.0, 4.0, 5.0};`도 가능하다.

<!-- code: ArrayQuiz.java#q1_3 -->
```java
// 1-③  double [] data = new double[5]{1.0,2.0,3.0,4.0,5.0};
static void q1_3() {
    // double [] data = new double[5]{1.0, 2.0, 3.0, 4.0, 5.0};   // ❌ 컴파일 오류
    double [] data = new double[]{1.0, 2.0, 3.0, 4.0, 5.0};       // ✅
    System.out.println(java.util.Arrays.toString(data));
}
```
<!-- /code -->

## 2.  int\[] test = new int\[10];  for (int i = 1; i &lt;= 10; i++) test\[i] = 0;

`for (int i = 0; i < 10; i++)` 또는 `for (int i = 0; i <= 9; i++)`로 수정해야 한다. 인덱스는 0 \~ `array.length - 1`까지이다.

이 코드는 두 가지가 틀렸다.

- i = 1부터 시작하므로 `test[0]`을 건너뛴다. 값이 0이라 티는 나지 않지만 의도와 다르다.
- `i <= 10`이므로 `test[10]`에서 ArrayIndexOutOfBoundsException이 발생한다.

숫자 10 대신 `test.length`를 쓰면 배열 크기가 바뀌어도 고칠 곳이 없다.

```java
for (int i = 0; i < test.length; i++)
```

`new int[10]`은 이미 0으로 채워져 있으므로, 사실 이 반복문 자체가 필요 없다.

<!-- code: ArrayQuiz.java#q2 -->
```java
// 2.  int[] test = new int[10];  for (int i = 1; i <= 10; i++) test[i] = 0;
static void q2() {
    int[] test = new int[10];
    try {
        for (int i = 1; i <= 10; i++) test[i] = 0;   // ❌ 틀린 코드
    } catch (ArrayIndexOutOfBoundsException e) {
        System.out.println("틀린 코드 → " + e);
    }

    for (int i = 0; i < test.length; i++) test[i] = 0;   // ✅ 고친 코드
    System.out.println("고친 코드 → " + java.util.Arrays.toString(test));
}
```
<!-- /code -->

## 3.  char\[] array = {'h','o','u','s','e'};  for (int i = 0; i &lt;= array.length; i++) print(array\[i] + " ");

정답은 "h o u s e "까지 출력되다가 i = 5에서 에러가 난다는 것이다. 배열의 인덱스는 `array.length - 1`까지이므로 다음과 같이 고쳐야 한다.

```java
for (int i = 0; i < array.length; i++) System.out.print(array[i] + " ");
```

그래야 i가 0에서 4까지, 즉 배열 끝까지만 순회한 뒤 종료된다.

- 발생하는 에러의 정확한 이름은 ArrayIndexOutOfBoundsException(실행 중 예외)이다. 컴파일은 된다. 인덱스 값은 실행해 봐야 알 수 있기 때문이다.
- 예외가 나기 전까지 찍힌 "h o u s e "는 이미 화면에 출력된 상태로 남는다.
- char + String은 String이므로 `'h' + " "`는 "h "가 된다. char + char였다면 숫자 덧셈이 된다.

<!-- code: ArrayQuiz.java#q3 -->
```java
// 3.  char[] array = {'h','o','u','s','e'};  for (int i = 0; i <= array.length; i++) print(array[i] + " ");
static void q3() {
    char[] array = new char[]{'h', 'o', 'u', 's', 'e'};
    try {
        for (int i = 0; i <= array.length; i++) System.out.print(array[i] + " ");
    } catch (ArrayIndexOutOfBoundsException e) {
        System.out.println();
        System.out.println("→ " + e);
    }
}
```
<!-- /code -->

## 4.  int\[] myArray1 = new int\[]{3,1,2,3};

```java
(왼쪽)  myArray2 = myArray1.clone();  myArray2[1] = 0;  println(myArray1[1]);
(오른쪽) myArray2 = myArray1;          myArray2[1] = 0;  println(myArray1[1]);
```

정답은 왼쪽 1, 오른쪽 0이다.

- 왼쪽: clone은 새 배열을 만든다. myArray2를 바꿔도 myArray1은 그대로이므로 `myArray1[1]` = 1이다.
- 오른쪽: 대입은 같은 배열을 공유한다. `myArray2[1]`이 곧 `myArray1[1]`이므로 0이다.
- 5-3 강의 "배열 복사" 1 · 2절과 같은 코드이다. 강의 예제는 {1,2,3}이라 0 / 2가 나온다.

> ⚠ **주의:** clone과 대입을 반대로 이해해서 "왼쪽 0, 오른쪽 1"로 답하기 쉽다.

<!-- code: ArrayQuiz.java#q4 -->
```java
// 4.  int[] myArray1 = new int[]{3,1,2,3};
static void q4() {
    int[] myArray1 = new int[]{3, 1, 2, 3};
    int[] myArray2 = myArray1.clone();
    myArray2[1] = 0;
    System.out.println("왼쪽 (clone)  : " + myArray1[1]);

    myArray1 = new int[]{3, 1, 2, 3};
    myArray2 = myArray1;
    myArray2[1] = 0;
    System.out.println("오른쪽 (대입) : " + myArray1[1]);
}
```
<!-- /code -->

## 5. 4번과 같은 결과가 나오는 이유

정답: 레퍼런스(주소)가 복사되는 것은 = 대입이고, clone은 값이 복사된 "새 배열"을 만든다. 그래서 clone한 배열을 바꿔도 원래 배열은 그대로이고, 대입한 배열을 바꾸면 원래 배열도 바뀐다.

| 복사 방법 | 복사 직후 | `myarray2[1] = 0` 후 |
|---|---|---|
| `.clone()` | myarray1 → 레퍼런스 1 (3,1,2,3)<br>myarray2 → 레퍼런스 2 (3,1,2,3) | myarray2 → 레퍼런스 2 (3,0,2,3)<br>myarray1 → 레퍼런스 1 (3,1,2,3) 값은 유지 |
| `int[] myarray2 = myarray1;` | myarray1 → 레퍼런스 1 (3,1,2,3)<br>myarray2 → 레퍼런스 1 (3,1,2,3) | myarray1 → 레퍼런스 1 (3,0,2,3)<br>myarray2 → 레퍼런스 1 (3,0,2,3) |

대입이면 myarray1, myarray2 둘 다 레퍼런스 1이다(레퍼런스 2가 아니다). 그림으로 보면 다음과 같다.

```text
clone : myArray1 ──▶ [3|1|2|3]      대입 : myArray1 ──┐
        myArray2 ──▶ [3|0|2|3]             myArray2 ──┴──▶ [3|0|2|3]
```

"깊은 복사 / 얕은 복사"로 정리하면 다음과 같다.

| 방법 | 복사되는 것 | 결과 |
|---|---|---|
| 대입(=) | 레퍼런스만 | 공유 (복사라고 부르기도 어렵다) |
| clone (1차원) | 원소 값까지 | 독립된 새 배열 |
| clone (2차원) | 행 배열만, 각 행은 공유 | 얕은 복사 (5-3 강의 5절) |

`==`로 두 배열 변수를 비교하면 "같은 배열 객체를 가리키는지"를 비교한다. 위 실행 결과로 확인할 수 있다.

> ⚠ **주의:** clone과 = 대입을 반대로 이해하기 쉽다. "clone을 하면 값이 아니라 레퍼런스 주소가 복사되어, myArray1과 myArray2의 레퍼런스가 같다"는 틀린 답이다. 주소가 복사되는 것은 = 대입이다.

<!-- code: ArrayQuiz.java#q5 -->
```java
// 5. 4번과 같은 결과가 나오는 이유
static void q5() {
    int[] myArray1 = new int[]{3, 1, 2, 3};
    int[] cloned = myArray1.clone();
    int[] assigned = myArray1;
    System.out.println("clone : myArray1 == myArray2 ? " + (myArray1 == cloned));
    System.out.println("대입  : myArray1 == myArray2 ? " + (myArray1 == assigned));
}
```
<!-- /code -->

## 6. 다음 값을 가지는 2x3 int 형 배열 data 를 생성  (1 2 3 / 6 5 4 / 7 4 5)

`int [][] data = new int[][] { {1,2,3}, {6,5,4}, {7,4,5} };`로 쓰면 3x3 2차원 배열이 생성된다.

> ⚠ **주의:** 문제에는 "2x3"이라고 되어 있지만 주어진 값은 3행이다. 실제로는 3x3 배열이다.

```text
data ──▶ [ ● ]──▶ [ 1 | 2 | 3 ]
         [ ● ]──▶ [ 6 | 5 | 4 ]
         [ ● ]──▶ [ 7 | 4 | 5 ]
```

### 자바와 C의 2차원 배열

- 자바의 2차원 배열은 1차원 배열의 레퍼런스를 값으로 가지는 배열이다. 유연하지만 느리다.
- `int[]`가 1차원 배열을 가리키고, 그것을 가리키는 배열을 `int[][]`로 선언하는 것이다.
- 자바에서는 들쭉날쭉하게 열의 개수가 행마다 다르게 선언할 수 있다.
- C에서는 1차원 배열이 연속적으로 나열된 구조이다. 속도는 월등히 빠르지만, 열의 개수가 행마다 달라서는 안 된다.
- C의 2차원 배열도 정방행렬(n × n)만 되는 것은 아니다. `int a[2][5];`처럼 모든 행의 길이가 같은 직사각형(R × C)이면 된다. "행마다 길이가 다를 수 없다"가 정확한 차이이다.
- "느리다"의 이유: 원소 하나에 접근할 때 행 배열 → 행 레퍼런스 → 원소로 한 번 더 따라가야 하고, 행들이 메모리 여기저기에 흩어질 수 있다.

<!-- code: ArrayQuiz.java#q6 -->
```java
// 6. 다음 값을 가지는 2x3 int 형 배열 data 를 생성  (1 2 3 / 6 5 4 / 7 4 5)
static void q6() {
    int [][] data = new int[][] { {1, 2, 3}, {6, 5, 4}, {7, 4, 5} };
    print(data);
}
```
<!-- /code -->

## 7. 다음 값을 가지는 2 차원 int 형 배열 data 를 생성  (1 2 3 / 6 5 / 7 4 5 8)

`int[][] data = new int [][] { {1,2,3}, {6,5}, {7,4,5,8} };`로 쓴다. 자바에서는 들쭉날쭉한 2차원 배열 선언이 가능하다.

이런 배열을 Jagged 배열이라고 부른다(5-3 강의 6절).

```text
data ──▶ [ ● ]──▶ [ 1 | 2 | 3 ]
         [ ● ]──▶ [ 6 | 5 ]
         [ ● ]──▶ [ 7 | 4 | 5 | 8 ]
```

<!-- code: ArrayQuiz.java#q7 -->
```java
// 7. 다음 값을 가지는 2 차원 int 형 배열 data 를 생성  (1 2 3 / 6 5 / 7 4 5 8)
static void q7() {
    int[][] data = new int [][] { {1, 2, 3}, {6, 5}, {7, 4, 5, 8} };
    print(data);
}
```
<!-- /code -->

## 8. 7번에서 만든 배열의 각 행의 원소 개수를 for 문을 사용하여 출력

data의 각 원소는 r행이고, 그 값 하나하나가 1차원 배열에 매핑되어 있다. `data[r]`은 r행 그 자체, 즉 1차원 배열이다. 따라서 `data[r].length`는 r행의 열의 크기이다.

수업에서 적은 코드는 다음과 같다.

```java
int count = 0;
for (int r = 0; r < data.length; r++) {        // 행 반복
    for (int c = 0; c < data[r].length; c++) { // 열 반복
        count++;
    }
}
```

이 코드는 "전체 원소 개수"(9)를 센다. 문제는 "각 행의" 원소 개수이므로 행마다 `data[r].length`를 출력해야 하며, 이 경우 안쪽 for 없이 바로 알 수 있다. 아래에 두 가지를 모두 넣었다.

<!-- code: ArrayQuiz.java#q8,print -->
```java
// 8. 7번에서 만든 배열의 각 행의 원소 개수를 for 문을 사용하여 출력
static void q8() {
    int[][] data = new int [][] { {1, 2, 3}, {6, 5}, {7, 4, 5, 8} };

    // 각 행의 원소 개수 (문제의 요구)
    for (int r = 0; r < data.length; r++) {
        System.out.println(r + "행의 원소 개수 : " + data[r].length);
    }

    // 코드 : 전체 원소 개수
    int count = 0;
    for (int r = 0; r < data.length; r++) {        // 행 반복
        for (int c = 0; c < data[r].length; c++) { // 열 반복
            count++;
        }
    }
    System.out.println("전체 원소 개수 : " + count);
}

/** 2차원 배열 출력 (행마다 길이가 달라도 됨) */
static void print(int[][] data) {
    for (int r = 0; r < data.length; r++) {
        for (int c = 0; c < data[r].length; c++) {
            System.out.print(data[r][c] + (c < data[r].length - 1 ? " " : ""));
        }
        System.out.println();
    }
}
```
<!-- /code -->

## main과 문제에 쓰인 클래스

<!-- code: ArrayQuiz.java#main -->
```java
public static void main(String[] args) {
    System.out.println("===== 1-① =====");   q1_1();
    System.out.println("===== 1-② =====");   q1_2();
    System.out.println("===== 1-③ =====");   q1_3();
    System.out.println("===== 2 =====");     q2();
    System.out.println("===== 3 =====");     q3();
    System.out.println("===== 4 =====");     q4();
    System.out.println("===== 5 =====");     q5();
    System.out.println("===== 6 =====");     q6();
    System.out.println("===== 7 =====");     q7();
    System.out.println("===== 8 =====");     q8();
}
```
<!-- /code -->

---

[🏠 5주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/5-1-array-declaration-creation-usage.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 5주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [5주차 실습 ▶](../3-practice/README.md)
