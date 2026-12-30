# 5-3. 배열 3: 배열 복사 · 다차원 배열

[🏠 5주차 학습 가이드](../README.md) · **[📖 강의 노트](5-1-array-declaration-creation-usage.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 5-2. 배열 2: 배열 정렬 · 배열 탐색](5-2-array-sorting-searching.md) · 다음: [5주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/ArrayCopy.java`](code/ArrayCopy.java), [`code/MultiDimensionArray.java`](code/MultiDimensionArray.java), [`code/JaggedArray.java`](code/JaggedArray.java), [`code/MultiDimensionTest.java`](code/MultiDimensionTest.java), [`code/MatrixAdd.java`](code/MatrixAdd.java), [`2-quiz/ArrayQuiz.java`](../2-quiz/ArrayQuiz.java)

---

## 1. 배열 복사: 레퍼런스 복사 (공유)

아래 코드는 배열 변수에 저장된 **레퍼런스가 복사**된다. 그래서 두 변수가 **같은 배열 객체를 공유**한다.

```java
public static void main(String[] args) {
    int[] myArray1 = new int[] {1, 2, 3};
    int[] myArray2 = myArray1;   // 레퍼런스가 복사되어 배열 공유
    myArray2[1] = 0;
    System.out.println(myArray1[1]);
}
```

```
=== 결과 ===
0
```

![레퍼런스 복사: 같은 배열을 공유](images/array-share.svg)

- 배열 변수에는 배열 자체가 아니라 **배열이 있는 곳(레퍼런스)** 이 들어 있다. (5-1 2절 그림)
- `myArray2 = myArray1`은 그 레퍼런스(주소)만 복사한다. 같은 배열을 가리키는 이름이 하나 더 생길 뿐이다.
- 그래서 `myArray2[1]`을 바꾸면 `myArray1[1]`도 바뀐 것처럼 보인다. 사실은 **같은 칸**이다.
- 퀴즈 5번에서 `int[] myarray2 = myarray1;`로 하면 myarray1 → 레퍼런스 1 (3,1,2,3), myarray2 → 레퍼런스 1 (3,1,2,3)이 된다. 따라서 값을 바꾸면 **둘 다** 레퍼런스 1 (3,0,2,3)을 보게 된다.

- 메소드에 배열을 인수로 넘길 때도 이렇게 **레퍼런스가 복사**된다. 그래서 메소드 안에서 배열 원소를 바꾸면 호출한 쪽의 배열도 바뀐다([7-4 배열 인수](../../week07-classes/1-lecture/7-4-argument-passing-command-line-arguments.md#2-배열-인수)).

---

## 2. 배열 복사: `clone()` (배열 자체를 복사)

배열 자체를 복사하고 싶으면 배열 객체의 **`clone` 메소드**를 사용한다.

```java
public static void main(String[] args) {
    int[] myArray1 = new int[] {1, 2, 3};
    int[] myArray2 = myArray1.clone();
    myArray2[1] = 0;
    System.out.println(myArray1[1]);
}
```

```
=== 결과 ===
2
```

![clone(): 새 배열에 값 복사](images/array-clone.svg)

- `clone()`은 **같은 크기의 새 배열**을 만들고 값을 하나씩 복사한 뒤, 새 배열의 레퍼런스를 돌려준다.
- 퀴즈 5번에서 myarray1 → 레퍼런스 1 (3,1,2,3)일 때 `.clone()`을 하면 myarray2 → **레퍼런스 2** (3,1,2,3). 값을 바꾸면 myarray2 → 레퍼런스 2 (3,0,2,3)이고, myarray1 → 레퍼런스 1 (3,1,2,3) 값은 유지된다.

> ⚠ **주의:** 퀴즈 4·5번에서 이 둘을 **반대로** 답하기 쉽다. "clone을 하면 레퍼런스 주소가 복사된다"는 틀린 답이다. 레퍼런스가 복사되는 것은 `=` 대입이고, **clone은 값이 복사된 새 배열**이다.
- 이 외에도 반복문으로 직접 복사하기(실습 배열(2) 1번), `Arrays.copyOf(원본, 길이)`, `System.arraycopy(...)` 방법이 있다.

---

## 3. 다차원 배열

일차원 배열과 사용법은 같고, **차원만 늘리면** 된다.

```java
// 2차원 배열 변수 선언
int [][] myArray2d;

// 2차원 배열 객체 생성 및 초기화
myArray2d = new int[][] { {1, 0, 3}, {6, 9, 12} };

// 3차원 배열 변수 선언 및 배열 객체 생성
int [][][] myArray3d = new int[2][3][2];

// 2차원 및 3차원 배열 객체 접근
int x = myArray3d[1][2][0] + myArray2d[0][1];
```

- `myArray2d`는 2행 3열이다. `myArray2d[행][열]` 순서로 접근한다. `myArray2d[0][1]`은 0행 1열의 `0`이다.
- `myArray3d`는 2 × 3 × 2 = 12칸이고, 모두 기본값 0이다. 그래서 `x = 0 + 0 = 0`이다.
- 초기화 값을 줄 때는 1차원처럼 **크기를 쓰면 안 된다.** `new int[2][3] {{...}}` ❌

---

## 4. 자바의 다차원 배열 구조

- 자바에서 다차원 배열은 **일차원 배열을 이용하여** 구현한다.
- 자바는 **행 개수 크기의 1차원 배열**을 만들고, 그 배열의 원소에 **각 행에 해당하는 1차원 배열의 레퍼런스**를 저장한다.

![자바의 2차원 배열 구조](images/array-2d.svg)

- 그래서 `myArray2d.length`는 **행 개수**(2)이고, `myArray2d[0]`은 **0행 전체(int[])** 이다. `myArray2d[0].length`는 0행의 **열 개수**(3)이다.

#### 자바와 C의 2차원 배열 (퀴즈 6번)

- 자바의 2차원 배열은 **1차원 배열의 레퍼런스를 값으로 가지는 배열**이다. 유연하지만 느리다.
- `int[]`가 1차원 배열을 가리키고, 그것을 가리키는 배열을 `int[][]`로 선언하는 것이다.
- 그래서 자바에서는 **들쭉날쭉하게** 행마다 열의 개수를 다르게 선언할 수 있다.
- C에서는 1차원 배열이 **연속적으로 나열된** 구조이다. 속도는 월등히 빠르지만, 열의 개수가 행마다 달라서는 안 된다. C의 2차원 배열은 정방행렬(n × n)만 되는 것이 아니라 **모든 행의 길이가 같은 직사각형(R × C)** 이면 된다. 즉 "직사각형만 가능하고, 행마다 길이가 다를 수 없다".

#### `data[r].length` (퀴즈 8번)

data의 각 원소는 r행이고, 그 값 하나하나가 1차원 배열에 매핑되어 있다. `data[r]`은 r행 그 자체, 즉 1차원 배열이다. 따라서 **`data[r].length`는 r행의 열 크기**이다.
- "느리다"는 말의 뜻: 원소 하나에 접근하려면 행 배열에서 레퍼런스를 꺼내고, 그 레퍼런스를 따라 한 번 더 가야 한다. 또 각 행이 메모리 여기저기에 흩어질 수 있다.

---

## 5. 다차원 배열과 `clone()`

위와 같은 구조이기 때문에 2차원 배열에 `clone` 메소드를 쓰면 **행 배열만 복사되고, 각 행은 공유**된다.

```java
myArray2d2 = myArray2d.clone();
```

![2차원 배열의 clone(): 얕은 복사](images/array-2d-clone.svg)

- 원소까지 복사하려면 **각 행의 배열도 일일이** 복사해 주어야 한다.

```java
int[][] copy = new int[myArray2d.length][];
for (int i = 0; i < myArray2d.length; i++)
    copy[i] = myArray2d[i].clone();   // 행마다 clone
```

- `clone()`이 복사하는 것은 배열의 **원소 값**이다. 2차원 배열에서 바깥 배열의 원소 값은 "각 행의 레퍼런스"다. 그래서 레퍼런스만 복사되고 행은 공유된다. 이것을 **얕은 복사(shallow copy)** 라고 한다. 위의 반복문처럼 안쪽까지 복사하는 것을 **깊은 복사(deep copy)** 라고 한다.
- `myArray2d2[0][1] = 100;`으로 바꾸면 `myArray2d[0][1]`도 100이 된다. 반대로 `myArray2d2[0] = new int[]{7, 7, 7};`처럼 **행 자체를 바꾸면** 원본은 영향을 받지 않는다. 행 배열은 따로 복사되었기 때문이다. → [`code/ArrayCopy.java`](code/ArrayCopy.java)에서 확인

---

## 6. Jagged 배열 (들쭉날쭉한 배열)

각 행의 길이가 다른 배열을 만들 수 있다. 이것을 **Jagged 배열**이라고 부른다. 배열 변수를 선언하고 초기화할 때 일차원 배열의 크기를 달리한다.

```java
int[][] jagged = { new int[] {1, 0, 3}, new int[] {6, 9} };
```

또 다른 방법:

```java
int [][] jagged;
jagged = new int[2][];             // 2개의 행을 생성
jagged[0] = new int[]{1, 0, 3};    // 첫 번째 행 배열 객체 생성
jagged[1] = new int[]{6, 9};       // 두 번째 행 배열 객체 생성
```

![Jagged 배열](images/jagged-array.svg)

- `new int[2][]`는 행 배열만 만든다. 이 시점에 `jagged[0]`, `jagged[1]`은 `null`이다. (5-1 5절 레퍼런스형 배열과 같은 이야기. 각 행은 `int[]` **객체**이기 때문)
- 열 크기만 비우는 것은 되지만 **행 크기를 비우는 것은 안 된다.** `new int[][3]` ❌
- 퀴즈 7번의 `int[][] data = new int [][] { {1,2,3}, {6,5}, {7,4,5,8} };`처럼 자바에서는 들쭉날쭉한 2차원 배열 선언이 가능하다.
- `{ {1, 0, 3}, {6, 9} }`처럼 `new int[]` 없이 써도 같은 jagged 배열이 된다.

---

## 7. 다차원 배열 출력: `array.length`와 `array[i].length`

```java
public class MultiDimensionTest {
    public static void main(String[] args) {
        int[][] array = {{62, 17, 4, 64}, {18, 96, 29, 5}, {6, 3, 6, 5}};

        for (int i = 0; i < array.length; i++) {            // 다차원 배열의 행 개수
            System.out.println();
            for (int j = 0; j < array[i].length; j++) {     // i 행의 1차원 배열 크기
                System.out.print(array[i][j] + " ");
            }
        }
        System.out.println();
    }
}
```

```
=== 결과 ===

62 17 4 64
18 96 29 5
6 3 6 5
```

- 바깥 for는 **행**(`array.length` = 3), 안쪽 for는 **열**(`array[i].length` = 4)을 담당한다.
- 안쪽 조건을 숫자 4나 `array[0].length`가 아니라 **`array[i].length`** 로 쓰면 jagged 배열도 그대로 출력할 수 있다.
- 줄바꿈을 행 출력 **앞**에 하므로 첫 줄이 빈 줄이고, 마지막에 `println()`을 한 번 더 한다. 보통은 안쪽 for **뒤**에 `println()`을 두는 형태(8절)를 더 많이 쓴다.
- 실습 배열(2) 6번에서도 바깥쪽 `i`는 행(row)을, 안쪽 `j`는 열(column)을 담당한다. 2차원 배열을 돌 때는 **for 문을 두 개** 사용하는 것이 핵심이다.

---

## 8. [실습] 행렬 덧셈

```java
import java.util.Random;

public class MatrixAdd {
    public static void main(String[] args) {
        int [][] m1 = new int[3][3];
        int [][] m2 = new int[3][3];
        int [][] m3 = new int[3][3];
        Random rnd = new Random();

        // 행렬 초기화
        for (int i = 0; i < m1.length; i++) {
            for (int j = 0; j < m1[i].length; j++) {
                m1[i][j] = rnd.nextInt(100);
                m2[i][j] = rnd.nextInt(100);
            }
        }

        // 행렬 덧셈
        for (int i = 0; i < m3.length; i++) {
            for (int j = 0; j < m3[i].length; j++) {
                m3[i][j] = m1[i][j] + m2[i][j];
            }
        }

        // m1 행렬 출력
        for (int i = 0; i < m1.length; i++) {
            for (int j = 0; j < m1[i].length; j++) {
                System.out.print(m1[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println();

        // m2 행렬 출력
        for (int i = 0; i < m2.length; i++) {
            for (int j = 0; j < m2[i].length; j++) {
                System.out.print(m2[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println("================");

        // m3 행렬 출력
        for (int i = 0; i < m3.length; i++) {
            for (int j = 0; j < m3[i].length; j++) {
                System.out.print(m3[i][j] + " ");
            }
            System.out.println();
        }
    }
}
```

```
=== 결과 (난수라 매번 다름) ===
31 99 99
84 64 97
17 73 35

18 83 23
86 48 22
51 46 22
================
49 182 122
170 112 119
68 119 57
```

- 행렬 덧셈은 **같은 위치끼리** 더한다. `m3[i][j] = m1[i][j] + m2[i][j]` (예: 31 + 18 = 49)
- `rnd.nextInt(100)`은 **0 이상 100 미만**(0 \~ 99)의 정수이다.
- 같은 "행렬 출력" 코드가 세 번 반복된다. 메소드로 빼면 `printMatrix(m1);`처럼 한 줄로 줄일 수 있다. (과제 배열(2) 3·4번의 리팩터링 코드가 이렇게 했다.)
- 행렬 곱셈은 덧셈과 달리 **같은 위치끼리 곱하는 것이 아니다.** 과제 배열(2) 4번 참고.

---

## 더 알아보기: 배열 복사 방법 비교

| 방법 | 새 배열? | 특징 |
|---|---|---|
| `b = a` | ❌ | 참조만 복사. 같은 배열을 공유 |
| `a.clone()` | ✅ | 같은 크기의 새 배열에 값 복사 (2차원은 얕은 복사) |
| `Arrays.copyOf(a, n)` | ✅ | 앞에서 n개. n이 길면 나머지는 기본값 |
| `Arrays.copyOfRange(a, from, to)` | ✅ | from부터 to 앞까지 |
| `System.arraycopy(src, s, dst, d, n)` | ❌ (이미 있는 dst에) | src의 s번부터 n개를 dst의 d번부터 덮어씀 |
| 반복문 | 직접 | 원하는 대로 바꿔서 복사 가능 |

### 얕은 복사와 깊은 복사

- **얕은 복사(shallow copy)**: 바깥 껍데기만 새로 만들고, 안에 든 참조는 그대로 복사한다. 2차원 배열의 `clone()`이 그렇다. 행은 공유된다.
- **깊은 복사(deep copy)**: 안쪽 객체(각 행)까지 모두 새로 만든다. 행마다 `clone()`해야 한다.

| `c3 = c2.clone()` 후 | `c2`에 영향 |
|---|---|
| `c3[0][0] = 9` (원소 변경) | **있음** — 같은 행을 공유하므로 |
| `c3[1] = new int[]{7, 7}` (행 교체) | **없음** — 행 배열 자체는 따로 복사되었으므로 |

### 2차원 배열의 행과 열

- `int[][] m = new int[행][열];` → `m.length`는 행 수, `m[i].length`는 i행의 열 수
- 출력: `Arrays.toString(m)`은 행의 참조만 나온다. 전체 내용은 **`Arrays.deepToString(m)`** 을 쓴다.
- **전치 행렬**(행과 열 바꾸기): `t[j][i] = m[i][j]`, t의 크기는 `[열][행]`

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
int[] a1 = {1, 2, 3};
int[] a2 = a1;
int[] a3 = a1.clone();
a2[0] = 9;
a3[1] = 8;
System.out.println(Arrays.toString(a1) + Arrays.toString(a2) + Arrays.toString(a3));
```

<details><summary>풀이</summary>

`[9, 2, 3][9, 2, 3][1, 8, 3]` — `a2`는 `a1`과 같은 배열을 공유하고, `a3`는 복사된 새 배열이다.

</details>

**02.** `int[][] t = {{1, 2, 3}, {4, 5}, {6}};`일 때 `t.length`, `t[1].length`, `t[2][0]`의 값을 쓰시오.

<details><summary>풀이</summary>

`3`, `2`, `6`

</details>

**03.** 2차원 배열 `m`의 모든 원소의 합을 구하는 코드를 쓰시오. 행마다 길이가 다를 수 있다.

<details><summary>풀이</summary>

```java
int sum = 0;
for (int i = 0; i < m.length; i++)
    for (int j = 0; j < m[i].length; j++)
        sum += m[i][j];
```

열 개수는 고정값 대신 `m[i].length`로 쓴다.

</details>

**04.** 2차원 배열 `src`를 원소까지 완전히 복사(깊은 복사)하는 코드를 쓰고, `src.clone()`만 하면 안 되는 이유를 쓰시오.

<details><summary>풀이</summary>

```java
int[][] copy = new int[src.length][];
for (int i = 0; i < src.length; i++)
    copy[i] = src[i].clone();
```

`src.clone()`은 행 배열(각 행의 참조)만 복사하므로 실제 행은 공유된다(얕은 복사).

</details>

**05.** 다음 중 옳은 선언을 모두 고르시오.

1. `int[][] a = new int[2][3];`
2. `int[][] a = new int[2][];`
3. `int[][] a = new int[][3];`
4. `int[][] a = {{1}, {2, 3}};`

<details><summary>풀이</summary>

1, 2, 4 — 행 크기는 생략할 수 없다(3번 오류). 열 크기만 비우면 행마다 따로 만드는 jagged 배열이 된다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
int[] a = {4, 1, 3};
int[] b = a;
int[] c = a.clone();
Arrays.sort(b);
c[0] = 9;
System.out.println(Arrays.toString(a) + " " + Arrays.toString(c) + " " + Arrays.binarySearch(a, 2));
```

<details><summary>풀이</summary>

`[1, 3, 4] [9, 1, 3] -2` — `b`는 `a`와 같은 배열이라 `Arrays.sort(b)`를 하면 `a`도 정렬된다. `c`는 정렬 전에 복사한 별개의 배열이다. `2`는 `[1, 3, 4]`의 1번 자리에 들어가므로 `-(1) - 1 = -2`를 돌려준다.

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
int[][] m = new int[3][];
m[0] = new int[2];
m[1] = new int[]{1, 2, 3};
System.out.println(m.length + " " + m[1].length + " " + m[0][1] + " " + m[2]);
```

<details><summary>풀이</summary>

`3 3 0 null` — `m[2]`는 아직 행 배열을 만들지 않아 `null`이다. 이때 `m[2][0]`에 접근하면 `NullPointerException`이 난다.

</details>

**08.** 정수 10개를 입력받아 배열에 저장하고, 짝수만 입력의 **역순**으로 출력하는 프로그램을 작성하시오.

<details><summary>풀이</summary>

```java
Scanner sc = new Scanner(System.in);
int[] a = new int[10];
for (int i = 0; i < a.length; i++) a[i] = sc.nextInt();
for (int i = a.length - 1; i >= 0; i--)
    if (a[i] % 2 == 0) System.out.print(a[i] + " ");
```

</details>

---

## 5주차 핵심 요약 및 함정

- ⚠ **배열 선언 · 생성 오류**: 선언에 크기 쓰기(`int[3] a;`), 크기와 초기값 동시 지정(`new int[3]{1, 2, 3}`), 2차원 배열 행 크기 생략(`new int[][3]`)은 모두 컴파일 오류이다.
- ⚠ **공유 vs 복사**: `b = a`는 같은 배열 공유, `a.clone()`은 1차원에서 새 배열이다. 단, **2차원 배열의 `clone()`은 얕은 복사**이므로 행마다 `clone()`해야 깊은 복사가 된다.
- ⚠ **`Arrays.binarySearch`**: 반드시 **정렬 후** 호출한다. 찾는 값이 없으면 `-(삽입 위치) - 1`을 반환한다.
- ⚠ **Jagged 배열**: 행마다 길이가 다르므로 안쪽 반복은 반드시 `data[r].length`를 쓰고, 생성하지 않은 행은 `null`이다.

---

[🏠 5주차 학습 가이드](../README.md) · **[📖 강의 노트](5-1-array-declaration-creation-usage.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 5-2. 배열 2: 배열 정렬 · 배열 탐색](5-2-array-sorting-searching.md) · 다음: [5주차 강의 예제 코드 ▶](code/README.md)
