# 7-4. 클래스 4: 메소드 인수 전달 · 배열 인수 · 명령행 인수

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-3. 클래스 3: 필드 접근자 · 변수의 유효 범위 · 메소드 중복정의](7-3-access-modifiers-scope-overloading.md) · 다음: [7-5. 클래스 5: 내부 클래스 ▶](7-5-inner-classes.md)

> 관련 코드: [`code/SwapTest.java`](code/SwapTest.java), [`code/ModifyArrayTest.java`](code/ModifyArrayTest.java), [`code/ArrayArgument.java`](code/ArrayArgument.java), [`code/CommandLineTest.java`](code/CommandLineTest.java)

---

## 1. 메소드 인수 전달

- 메소드를 호출할 때 **기본 자료형** 인자의 값은 **call-by-value**로 전달된다.
- **레퍼런스형**인 경우는 **call-by-reference** 방식으로 전달된다.

```java
public class SwapTest {
    public static void main(String[] args) {
        int x= 5, y=3;
        swap(x, y); // 값이 바뀌지 않음
        System.out.println(x);
        System.out.println(y);
    }
    public static void swap(int a, int b) {
        int tmp;
        tmp = a;
        a = b;
        b = tmp;
    }
}
```

![기본형 인수와 배열 인수의 전달](images/argument-passing.svg)

- **배열**은 call-by-reference 방식으로 호출된다.

```java
public class SwapTest {
    public static void main(String[] args) {
        int [] arr = new int[] {5, 3};
        swap(arr, 0, 1); // 값이 바뀜
        System.out.println(arr[0]);
        System.out.println(arr[1]);
    }
    public static void swap(int[] arr, int idx1, int idx2) {
        int tmp;
        tmp = arr[idx1];
        arr[idx1] = arr[idx2];
        arr[idx2] = tmp;
    }
}
```

- ⚠ **주의:** 배열 swap을 `public void swap(...)`처럼 **static 없이** 만들고 static인 main에서 바로 호출하면 컴파일 오류가 난다. 위에서는 `static`을 붙였다. (퀴즈 8번과 같은 종류의 오류)
  ```
  error: non-static method swap(int[],int,int) cannot be referenced from a static context
  ```
- 엄밀히 말하면 자바는 **항상 값으로 전달**(call-by-value)한다. 레퍼런스형은 "레퍼런스 값(주소)"이 복사되어 넘어간다. 그래서 두 변수가 같은 객체를 가리키게 되고, 결과적으로 call-by-reference처럼 동작한다. 그래서 메소드 안에서 `arr = new int[]{9, 9};`처럼 **새 배열을 대입**하면 main의 배열은 바뀌지 않는다. 메소드 안의 `arr`만 다른 곳을 가리키게 될 뿐이다.
- 두 swap은 매개변수가 달라서 한 클래스 안에 **중복정의**(오버로딩)로 같이 둘 수 있다. [`code/SwapTest.java`](code/SwapTest.java)는 두 예제를 한 파일로 합친 것이다.

- 참조형 인수는 **참조가 복사**되므로 원본 객체를 공유한다. 배열 변수를 다른 변수에 대입했을 때 같은 배열을 공유하던 것([5-3 레퍼런스 복사](../../week05-arrays/1-lecture/5-3-array-copy-multidimensional-arrays.md#1-배열-복사-레퍼런스-복사-공유))과 같은 이유이다.

---

## 2. 배열 인수

- 배열도 **객체**이기 때문에 값이 아닌 **참조**(레퍼런스)가 전달된다.
- 배열을 인수로 전달할 때는 **배열명만** 인수로 전달한다. 메소드 선언부에서는 배열의 레퍼런스가 넘어온다고 표시한다.

```java
// 배열을 선언
double[] hourlyTemperatures = new double[ 24 ];
// 메소드 호출
ModifyArray( hourlyTemperatures );
// 메소드 선언
void ModifyArray( double[] b ) { ... }
```

- 메소드에서 배열을 인수로 받아들이는 예: 배열은 레퍼런스가 값으로 전달되기 때문에 작업 후 **원래 배열의 원소도 바뀐다.**

```java
public static void main(String[ ] args){
    int[] t = new int[] {1, 2, 3};
    ModifyArray( t );
    for(int j=0; j < t.length; j++) System.out.print(t[j] + " ");
    System.out.println();
}
static void ModifyArray( int[] b )
{
    for (int j=0; j < b.length; j++) b[j] *= 2;
}
```

```
2 4 6
```

- 실습 클래스1 4번 DynamicArray의 `append`도 같은 원리를 쓴다. 용량이 부족하면 새 배열을 만들어 값을 복사한 뒤 `array = newArray;`로 필드가 새 배열을 가리키게 한다.

---

## 3. [실습] 배열 데이터 메소드에서 변경하기

```java
import java.util.Random;

public class ArrayArgument {
    public static void main(String[] args) {
        int [] array = new int[10];
        Random rnd = new Random();
        for(int i=0; i < 10; i++) array[i] = rnd.nextInt();
        System.out.print("변경 전 : ");
        printArray(array);
        increaseArray(array);
        System.out.print("변경 후 : ");
        printArray(array);
    }
    public static void increaseArray(int[] arr) {
        for(int i=0; i < arr.length; i++) arr[i]++;
    }
    public static void printArray(int[] arr) {
        for(int i=0; i < arr.length; i++) System.out.print(arr[i] + " ");
        System.out.println();
    }
}
```

```
변경 전 : -1095185654 -1848370672 -16527252 616845863 -199029536 1150806519 -1088861535 -545424265 39827381 -116428477
변경 후 : -1095185653 -1848370671 -16527251 616845864 -199029535 1150806520 -1088861534 -545424264 39827382 -116428476
```

- `rnd.nextInt()`는 int 범위 전체(음수 포함)에서 난수를 만든다. 그래서 실행할 때마다 값이 다르다. `rnd.nextInt(100)`처럼 범위를 주면 0\~99 사이의 값이 나온다.
- 주사위처럼 1\~6이 필요하면 `rnd.nextInt(6) + 1` 또는 `(int)(Math.random() * 6) + 1`을 쓴다. (과제 클래스2 1번 Dice)

---

## 4. 명령행 인수

- `main`은 **String 타입의 배열**을 인수로 받는다.
- foreach 문을 이용해 출력할 수 있다.
- 이클립스에서 명령행 인수를 쓰려면 **Run Configuration** 메뉴를 이용한다.

```java
class CommandLineTest{
    public static void main(String[ ] args) {
        for (String arg : args)
        {
            System.out.println(arg);
        }
    }
}
```

```
> java CommandLineTest aaa bbb
aaa
bbb
```

- 이클립스 설정 방법: **Run → Run Configurations → Arguments 탭**을 연다. **Program arguments** 칸에 원하는 명령행 인수들을 입력한다.

```
┌ Run Configurations ─────────────────────────────┐
│  Main │ (x)= Arguments │ JRE │ ...              │
│  Program arguments:                              │
│  ┌────────────────────────────────────────────┐ │
│  │ aaa bbb                                    │ │
│  └────────────────────────────────────────────┘ │
│                                 [Apply] [Run]    │
└──────────────────────────────────────────────────┘
```

- 명령행 인수도 String 배열이기 때문에 **첨자**를 이용해 접근할 수 있다.

```java
class CommandLineTest{
    public static void main(String[ ] args) {
        System.out.println(args[0]); // aaa
        System.out.println(args[1]); // bbb
    }
}
```

- 인수 없이 실행하면 `args.length`가 0이라서 `args[0]`에서 `ArrayIndexOutOfBoundsException`이 난다. [`code/CommandLineTest.java`](code/CommandLineTest.java)에는 길이를 검사하는 코드를 추가했다.
- 공백이 들어간 값을 인수 하나로 넘기려면 따옴표로 묶는다: `java CommandLineTest "hello world"` → `args[0]`은 `"hello world"`다.
- 명령행 인수는 항상 문자열이다. 숫자로 쓰려면 `Integer.parseInt(args[0])`처럼 변환한다.
- ⚠ **주의:** 명령어는 소문자 `java`다. `Java xxx aaa bbb`처럼 대문자로 쓰지 않는다.
- ⚠ 표지 제목이 `[ 클래스3 ]`으로 되어 있지만 파일 이름으로 보면 클래스4 자료다.

---

## 더 알아보기: 자바는 항상 값으로 전달한다

자바의 인수 전달은 **언제나 call-by-value**(값 복사)이다. 다만 복사되는 "값"이 무엇인지가 자료형에 따라 다르다.

| 인수의 자료형 | 복사되는 값 | 메소드 안에서 매개변수에 새 값 대입 | 메소드 안에서 객체의 내용 변경 |
|---|---|---|---|
| 기본형 (`int` 등) | 값 자체 | 호출한 쪽에 영향 **없음** | (해당 없음) |
| 참조형 (배열, 객체) | **참조(주소)** | 호출한 쪽에 영향 **없음** | 호출한 쪽에도 **보인다** (같은 객체) |

```java
static void swapP(Point a, Point b) { Point t = a; a = b; b = t; }   // 참조를 바꿈 → 효과 없음
static void swapXY(Point p) { int t = p.x; p.x = p.y; p.y = t; }      // 내용을 바꿈 → 효과 있음
static void setNull(Point p) { p = null; }                             // 매개변수만 null → 효과 없음
```

- `swapP`는 메소드 안의 `a`, `b`가 가리키는 대상만 바꿀 뿐, 호출한 쪽의 변수는 그대로이다.
- `swapXY`는 같은 객체의 필드를 바꾸므로 호출한 쪽에서도 바뀐 값이 보인다.
- `String`은 참조형이지만 불변이라 메소드 안에서 내용을 바꿀 수 없다. `s += "b"`는 새 문자열을 매개변수에 대입할 뿐이다.

### 메소드에서 여러 값을 돌려받는 방법

`return`은 값 하나만 돌려준다. 여러 값이 필요하면 배열이나 객체에 담아 돌려주거나, 인수로 받은 배열 · 객체의 내용을 바꾼다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
static void change(int n, int[] arr) {
    n = 100;
    arr[0] = 100;
}

int n = 1;
int[] arr = {1, 2};
change(n, arr);
System.out.println(n + " " + arr[0]);
```

<details><summary>풀이</summary>

`1 100` — 기본형은 값이 복사되어 원본이 그대로이고, 배열은 참조가 복사되어 같은 배열을 바꾼다.

</details>

**02.** 다음 코드의 실행 결과를 쓰고 이유를 쓰시오.

```java
static void reset(int[] arr) {
    arr = new int[]{0, 0};
}

int[] a = {5, 3};
reset(a);
System.out.println(a[0]);
```

<details><summary>풀이</summary>

`5` — 메소드 안의 `arr`에 새 배열을 대입하면 메소드 안의 변수만 다른 배열을 가리킨다. main의 `a`는 원래 배열을 그대로 가리킨다.

</details>

**03.** `java Calc 3 + 5`로 실행했을 때 `args.length`와 `args[1]`의 값을 쓰고, 두 수의 합을 구하는 식을 쓰시오.

<details><summary>풀이</summary>

`args.length`는 3, `args[1]`은 `"+"`. 합은 `Integer.parseInt(args[0]) + Integer.parseInt(args[2])` (명령행 인수는 모두 `String`이다).

</details>

**04.** 배열의 원소를 거꾸로 뒤집는 `static void reverse(int[] a)` 메소드를 작성하시오.

<details><summary>풀이</summary>

```java
static void reverse(int[] a) {
    for (int i = 0, j = a.length - 1; i < j; i++, j--) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }
}
```

배열은 참조가 전달되므로 반환하지 않아도 호출한 쪽의 배열이 바뀐다.

</details>

**05.** 다음 코드의 실행 결과를 쓰시오(`Point`의 `toString()`은 `(x,y)`).

```java
static void swapP(Point a, Point b) { Point t = a; a = b; b = t; }
static void swapXY(Point p) { int t = p.x; p.x = p.y; p.y = t; }
static void setNull(Point p) { p = null; }

Point m = new Point(1, 2), n = new Point(3, 4);
swapP(m, n);
System.out.println(m + " " + n);
swapXY(m);
System.out.println(m);
setNull(m);
System.out.println(m);
```

<details><summary>풀이</summary>

```text
(1,2) (3,4)
(2,1)
(2,1)
```

참조 자체를 바꾸는 것(`swapP`, `setNull`)은 호출한 쪽에 영향이 없고, 객체의 내용을 바꾸는 것(`swapXY`)만 보인다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
String s = "a";
String t = s;
t += "b";
System.out.println(s + " " + t);
```

<details><summary>풀이</summary>

`a ab` — `String`은 불변이라 `t += "b"`는 새 문자열을 `t`에 대입할 뿐 `s`가 가리키는 객체는 그대로이다.

</details>

**07.** "자바의 배열 인수는 call-by-reference이다"라는 말이 엄밀하게는 틀린 이유를 쓰시오.

<details><summary>풀이</summary>

자바는 항상 값을 복사해 전달한다. 배열 인수는 배열의 **참조 값**이 복사되어 전달되므로 같은 배열을 공유하게 되어 결과적으로 call-by-reference처럼 보일 뿐이다. 메소드 안에서 매개변수에 새 배열을 대입하면 호출한 쪽은 바뀌지 않는 것이 그 증거이다.

</details>

**08.** 정수 배열을 받아 최솟값과 최댓값을 함께 돌려주는 메소드를 작성하시오.

<details><summary>풀이</summary>

```java
static int[] minMax(int[] a) {
    int min = a[0], max = a[0];
    for (int v : a) {
        if (v < min) min = v;
        if (v > max) max = v;
    }
    return new int[]{min, max};   // 값 두 개를 배열에 담아 돌려준다
}
```

</details>

**09.** `java Calc 10 3`으로 실행했을 때 두 수의 합 · 차 · 곱 · 몫을 출력하는 `main`을 작성하시오. 인수가 2개가 아니면 사용법을 출력하고 끝낸다.

<details><summary>풀이</summary>

```java
public static void main(String[] args) {
    if (args.length != 2) {
        System.out.println("사용법: java Calc 수1 수2");
        return;
    }
    int a = Integer.parseInt(args[0]);
    int b = Integer.parseInt(args[1]);
    System.out.println(a + b);
    System.out.println(a - b);
    System.out.println(a * b);
    System.out.println(a / b);
}
```

</details>

---

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-3. 클래스 3: 필드 접근자 · 변수의 유효 범위 · 메소드 중복정의](7-3-access-modifiers-scope-overloading.md) · 다음: [7-5. 클래스 5: 내부 클래스 ▶](7-5-inner-classes.md)
