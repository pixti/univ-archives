# 4주차 실습 · iteration2

[🏠 4주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/4-1-while-loop.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../README.md)** · [📮 과제](../../4-assignment/README.md)

[◀ 4주차 실습 · iteration1](../iteration1/README.md) · 다음: [4주차 과제 ▶](../../4-assignment/README.md)

| 파일 | 내용 |
|---|---|
| [ArithmeticMeanFor.java](#1-산술-평균-for-초기식에-선언과-식을-섞은-컴파일-오류-분석) | 1. 산술 평균 (for). 초기식에 선언과 식을 섞은 컴파일 오류 분석 |
| [FuelEfficiencyFor.java](#2-연비-계산-반복-for---조건--) | 2. 연비 계산 반복 (`for ( ; 조건 ; )`) |
| [PermutationFor.java](#3-순열-npr-for) | 3. 순열 nPr (for) |
| [PyramidFor.java](#4-피라미드-출력-for--쌍둥이-피라미드) | 4. 피라미드 출력 (for) + 쌍둥이 피라미드 |

모든 문제는 "반복 시 for 문만 사용하시오."라는 조건이 붙어 있다. 실습 iteration1(while / do-while)과 같은 문제를 for로 다시 푼다.

---

## 1. 산술 평균 (for). 초기식에 선언과 식을 섞은 컴파일 오류 분석

`4강 실습` · 📄 [`ArithmeticMeanFor.java`](ArithmeticMeanFor.java)

**문제:** 사용자로부터 일련의 데이터를 입력받아서 산술 평균을 구하는 프로그램을 작성하여 보자. 음수가 입력되면 데이터의 끝이라고 간주한다.

- 산술 평균 = (x1 + x2 + ... + xn) / n

<!-- code: ArithmeticMeanFor.java -->
```java
import java.util.Scanner;

public class ArithmeticMeanFor {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n, sum = 0, count = 0;
        for (System.out.print("n ? "), n = sc.nextInt(); n >= 0; n = sc.nextInt()) {
            sum += n;
            count++;
        }

        if (count != 0)             // ⚠ 추가 : 첫 입력이 음수일 때 NaN 방지
            System.out.println("산술 평균 : " + sum / (double) count);
        else
            System.out.println("입력된 데이터가 없습니다.");
        sc.close();
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
n ? 10 5 2 8 -1
산술 평균 : 6.25
```

### while 버전과의 대응

while 버전(반복문1-1)의 구조를 for의 세 칸에 나눠 담았다.

| while 버전 | for 버전 |
|---|---|
| `print("값 ? "); x = nextInt();` | 초기화: 안내 출력 + 첫 값 읽기 |
| `while (x >= 0)` | 조건: 음수가 아니면 계속 |
| `x = nextInt();` (블록 마지막) | 증가식: 다음 값 읽기 (본문 실행 후 실행) |

- 증가식은 본문이 끝난 뒤에 실행되므로 "처리 → 다음 값 읽기" 순서가 그대로 지켜진다.
- sum, count가 int라서 `sum / (double) count`로 실수 나눗셈을 만든다.

> ⚠ **주의:** 반복문1-1과 같이 처음부터 음수를 넣으면 0 / 0.0 = NaN이다. `if (count != 0)`을 추가하였다.

### 처음 작성한 코드의 컴파일 에러

처음에는 다음과 같이 작성하여 컴파일 에러가 났다.

```java
int sum = 0, count = 0;
for (System.out.print("n ? "), int n = sc.nextInt(); n >= 0; n = sc.nextInt()) {   // ❌
    sum += n;
    count++;
}
```

고친 코드는 int n을 for 밖에서 선언하고, 초기화 부분에서는 `n = sc.nextInt()`로 "대입"만 한다.

```java
int n, sum = 0, count = 0;
for (System.out.print("n ? "), n = sc.nextInt(); n >= 0; n = sc.nextInt()) {     // ⭕
```

질문해서 받은 설명은 다음과 같았다.

- 자바의 `for (초기화; 조건; 증가)` 형식에서 "초기화" 자리는 하나의 문장이어야 하며, 일반적으로 변수 선언이나 간단한 할당이어야 한다. `System.out.print(...)`는 표현식이고 문장이 아니므로 초기화 위치에 올 수 없다.
- 증가식으로 쓰인 `n = sc.nextInt()`도, 이 자리엔 보통 증가 연산이나 변수에 대한 재할당이 와야 하므로 별도의 while / 무한루프 처리가 더 자연스럽다.
- 요약하면 초기화 부분의 `System.out.print("n ? ")`는 허용되지 않고, 두 번째 부분에 int 선언을 포함할 수 없다. 루프 변수 선언은 초기화 부분에서 한 번만 해야 하고, 이후에는 n만 다루어야 한다.

이 설명은 절반만 맞다. 고친 코드가 그대로 컴파일되는 것이 증거이다.

- `System.out.print(...)` 같은 메소드 호출은 for 초기화 부분에 쓸 수 있다. 초기화 부분에는 다음 둘 중 하나가 온다(4-3 강의 노트 참고).

  | 형태 | 예 |
  |---|---|
  | ① 변수 선언 하나 | `for (int i = 0, j = 10; ...)` |
  | ② 식(expression) 목록 | `for (System.out.print("n ? "), n = sc.nextInt(); ...)` |

  ②는 메소드 호출, 대입, `++`/`--`처럼 "문장이 될 수 있는 식"을 쉼표로 나열한 것이다.
- 진짜 원인은 ①과 ②를 섞어 쓴 것이다(print 호출은 식, `int n = ...`은 선언). 쉼표 뒤에 int가 오면 컴파일러는 그것을 식으로 읽으려다 실패한다. 실제 javac 에러는 `'.class' expected`와 `not a statement`이며, 둘 다 int 위치를 가리킨다.
- 증가식 자리의 `n = sc.nextInt()`도 문제없다. 증가식 자리 역시 "식 목록"이라 `i++`뿐 아니라 대입이나 메소드 호출도 쓸 수 있다(실제로 잘 돌아간다).

## 2. 연비 계산 반복 (`for ( ; 조건 ; )`)

`4강 실습` · 📄 [`FuelEfficiencyFor.java`](FuelEfficiencyFor.java)

**문제:** 자동차의 연비를 반복적으로 계산해 주는 프로그램을 작성하여 보자.

<!-- code: FuelEfficiencyFor.java -->
```java
import java.util.Scanner;

public class FuelEfficiencyFor {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        char cont; int dist, fuel; double ratio;
        System.out.print("계속 (y or n) ? "); cont = sc.next().charAt(0);

        for (; cont == 'y' || cont == 'Y'; ) {      // 초기화, 증가식 생략 → while (cont == 'y' || cont == 'Y') 과 같다
            System.out.print("주행 거리 ? ");
            dist = sc.nextInt();
            System.out.print("연료량 ? ");
            fuel = sc.nextInt();
            ratio = dist / (double) fuel;
            System.out.println("연비 : " + ratio);

            System.out.print("계속 (y or n) ? ");
            cont = sc.next().charAt(0);
        }
        sc.close();
    }
}
```
<!-- /code -->

**문제의 실행 예**

```text
연료의 양을 입력하시오(l) : 10
주행한 거리를 입력하세요(km) : 100
연비는  10km/l 입니다.
다시 계산하겠습니까?(Y/N) : N
```

**이 코드의 실행 예**

```text
계속 (y or n) ? y
주행 거리 ? 30
연료량 ? 700
연비 : 0.04285714285714286
계속 (y or n) ? y
주행 거리 ? 40
연료량 ? 20
연비 : 2.0
계속 (y or n) ? n
```

- `for (; 조건; )`: 초기화와 증가식을 비우면 `while (조건)`과 똑같다.
- 반복문1-2(do-while)와 달리 for는 조건을 "먼저" 검사한다. 그래서 반복문에 들어가기 전에 cont를 미리 입력받아야 한다(4-2의 cont 초기화 비교 표 참고). 시작하자마자 "계속 (y or n) ?"을 묻고, 처음에 n을 넣으면 한 번도 계산하지 않는다.
- 계속 여부를 묻는 코드가 for 앞과 본문 끝, 두 군데에 들어간다. do-while이 "적어도 한 번 실행"하는 문제에 더 잘 맞는 이유이다.
- 실행 예 첫 번째 계산의 0.04285714285714286은 주행 거리 30, 연료량 700을 넣은 결과(30 / 700)이다. 입력 순서가 반복문1-2와 반대로, 여기서는 주행 거리를 먼저 묻는다.

"계속 묻기"를 for의 세 칸에 다 넣을 수도 있다(반복문2-1과 같은 방식). 짧아지기는 하지만 읽기는 더 어렵다.

```java
for (System.out.print("계속 (y or n) ? "), cont = sc.next().charAt(0);
     cont == 'y' || cont == 'Y';
     System.out.print("계속 (y or n) ? "), cont = sc.next().charAt(0)) { ... }
```

## 3. 순열 nPr (for)

`4강 실습` · 📄 [`PermutationFor.java`](PermutationFor.java)

**문제:** 서로 다른 n개에서 r개를 택하여 일렬로 나열할 수 있는 경우의 수를 순열(permutation)이라 하고, nPr로 표시한다. 순열은 아래의 수식에 의해 구할 수 있는데, 이를 프로그램으로 작성하라. n과 r은 사용자로부터 입력받도록 한다.

- nPr = n(n-1) ... (n-(r-1))

<!-- code: PermutationFor.java -->
```java
import java.util.Scanner;

public class PermutationFor {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("n ? ");
        int n = sc.nextInt();
        System.out.print("r ? ");
        int r = sc.nextInt();
        sc.close();                 // ⚠ 추가

        int prod = 1;
        for (int i = 0; i < r; i++) {
            prod *= (n - i);
        }
        System.out.print(n + "P" + r + " : " + prod);
    }
}
```
<!-- /code -->

**문제의 실행 예**

```text
순열의 n값과 r값을 입력하시오 : 3 2
3P2순열의 값은 6입니다.
```

**이 코드의 실행 예**

```text
n ? 6
r ? 4
6P4 : 360
```

반복문1-3(while)을 for로 옮겼다.

| while 버전 | for 버전 |
|---|---|
| `int i = 0;` (반복문 앞) | `for (int i = 0;` |
| `while (i < r)` | `i < r;` |
| `i++;` (블록 마지막) | `i++)` |

- 반복 횟수(r번)가 정해져 있으므로 while보다 for가 자연스럽다.
- i를 for 안에서 선언했으므로 반복문이 끝나면 i는 사라진다(4-3 변수 범위).
- prod는 반복문 밖에서도 써야 하므로(출력) 밖에서 선언하였다.

> ⚠ **주의:** 반복문1-3과 달리 처음에는 `sc.close()`를 하지 않았다. 프로그램이 끝나면 함께 정리되긴 하지만, Eclipse가 "Resource leak: 'sc' is never closed" 경고를 띄운다. 그래서 코드 끝에 추가하였다.

## 4. 피라미드 출력 (for) + 쌍둥이 피라미드

`4강 실습` · 📄 [`PyramidFor.java`](PyramidFor.java)

**문제:** 아래와 같은 모양을 출력하는 프로그램을 작성하시오. 중첩 반복문을 사용토록 한다. 한 개의 공백과 한 개의 '\*'를 출력하는 문을 반복 사용하여 작성하여야 한다.

```text
   *
  ***
 *****
*******
```

<!-- code: PyramidFor.java -->
```java
public class PyramidFor {
    public static void main(String[] args) {
        pyramid();
        System.out.println();
        twinPyramid();
    }

    // 실습 4번 : 피라미드 하나
    static void pyramid() {
        int start = 3, end = 3;
        for (int r = 0; r <= 3; r++) {          // 행 : 0 ~ 3
            for (int c = 0; c <= 6; c++) {      // 열 : 0 ~ 6 (행이 바뀔 때마다 c = 0 부터 다시)
                if (start <= c && c <= end) {
                    System.out.print('*');
                } else {
                    System.out.print(' ');
                }
            }
            System.out.println();
            start--; end++;
        }
    }

    // 확장 : 피라미드 두 개
    static void twinPyramid() {
        int start1 = 3, end1 = 3, start2 = 11, end2 = 11;
        for (int r = 0; r <= 3; r++) {
            for (int c = 0; c <= 14; c++) {
                if (start1 <= c && c <= end1) System.out.print("*");
                else if (start2 <= c && c <= end2) System.out.print("*");
                else System.out.print(" ");
            }
            System.out.println();
            start1--; end1++; start2--; end2++;
        }
    }
}
```
<!-- /code -->

**실행 예 (pyramid)**

```text
   *
  ***
 *****
*******
```

**실행 예 (twinPyramid)**

```text
   *       *
  ***     ***
 *****   *****
******* *******
```

- 반복문1-4(while)의 "start, end 발상"을 그대로 for로 옮겼다. (start, end)는 3,3 → 2,4 → 1,5 → 0,6으로 바뀐다.
- while 버전에서 직접 해 줘야 했던 `col = 0;`(행마다 초기화)을 for에서는 안쪽 for의 초기화 부분 `int c = 0`이 자동으로 해 준다. 안쪽 for가 다시 시작될 때마다 초기화 부분이 다시 실행되기 때문이다.
- 행/열 변수 r, c는 for 안에서 선언했으므로 반복문 밖에서는 쓸 수 없다. start, end는 행이 바뀌어도 값이 이어져야 하므로 바깥에서 선언하였다.

### 확장: 피라미드 두 개

칠판에서 피라미드 두 개를 나란히 찍는 방법으로 확장하였다.

```text
열 :  0 1 2 3 4 5 6 7 8 9 10 11 12 13 14
0행         *                  *
1행       * * *             *  *  *
2행     * * * * *        *  *  *  *  *
3행   * * * * * * *   *  *  *  *  *  *  *
```

- 폭을 15칸(0 \~ 14)으로 늘리고, 두 번째 피라미드의 꼭대기를 11열에 둔다.
- 피라미드마다 start, end를 따로 둔다(start1, end1 = 3,3 / start2, end2 = 11,11).
- if에서 첫 번째 구간이 아니면 else if로 두 번째 구간을 검사하고, 둘 다 아니면 공백을 찍는다.
- 행이 끝날 때 네 변수를 모두 갱신한다(`start1--`, `end1++`, `start2--`, `end2++`).
- 마지막 행에서 첫 번째는 0 \~ 6, 두 번째는 8 \~ 14이므로 7열 한 칸이 비어 두 피라미드가 붙지 않는다.

---

[🏠 4주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/4-1-while-loop.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../README.md)** · [📮 과제](../../4-assignment/README.md)

[◀ 4주차 실습 · iteration1](../iteration1/README.md) · 다음: [4주차 과제 ▶](../../4-assignment/README.md)
