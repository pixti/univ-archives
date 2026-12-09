# 4주차 실습 · iteration1

[🏠 4주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/4-1-while-loop.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../README.md)** · [📮 과제](../../4-assignment/README.md)

[◀ 4주차 실습](../README.md) · 다음: [4주차 실습 · iteration2 ▶](../iteration2/README.md)

| 파일 | 내용 |
|---|---|
| [ArithmeticMean.java](#1-음수가-입력될-때까지-산술-평균-while-0으로-나누기-방지) | 1. 음수가 입력될 때까지 산술 평균 (while, 0으로 나누기 방지) |
| [FuelEfficiency.java](#2-연비-계산-반복-do-while이-어울리는-이유) | 2. 연비 계산 반복 (do-while이 어울리는 이유) |
| [Permutation.java](#3-순열-npr-while) | 3. 순열 nPr (while) |
| [Pyramid.java](#4-피라미드-출력-중첩-while-안쪽-변수-초기화) | 4. 피라미드 출력 (중첩 while, 안쪽 변수 초기화) |

모든 문제는 "반복 시 while이나 do while 문만 사용하시오."라는 조건이 붙어 있다.

---

## 1. 음수가 입력될 때까지 산술 평균 (while, 0으로 나누기 방지)

`4강 실습` · 📄 [`ArithmeticMean.java`](ArithmeticMean.java)

**문제:** 사용자로부터 일련의 데이터를 입력받아서 산술 평균을 구하는 프로그램을 작성하여 보자. 음수가 입력되면 데이터의 끝이라고 간주한다.

- 산술 평균 = (x1 + x2 + ... + xn) / n

<!-- code: ArithmeticMean.java -->
```java
import java.util.Scanner;

public class ArithmeticMean {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        double sum = 0;     // 누적합
        int count = 0;      // 카운트

        System.out.print("값 ? ");  // 음수면 종료
        int x = sc.nextInt();       // 첫 값 x 읽기

        while (x >= 0) {            // 음수가 아니면 계속
            sum += x;
            count++;
            x = sc.nextInt();       // 다음 값 읽기 (음수 입력 받을 수 있어서 무한 루프가 아님)
        }

        if (count != 0) {           // ⚠ 추가 : 첫 입력이 음수일 때 NaN 방지
            double avg = sum / (double) count;
            System.out.println("산술 평균 : " + avg);
        }
        else {
            System.out.println("입력된 데이터가 없습니다.");
        }
        sc.close();
    }
}
```
<!-- /code -->

**이 코드의 실행 예** (문제에는 실행 예 없이 수식만 주어졌다)

```text
값 ? 2
3
4
-1
산술 평균 : 3.0
```

코드의 각 줄은 다음 역할을 한다.

| 코드 | 역할 |
|---|---|
| `double sum = 0;` | 누적합 |
| `int count = 0;` | 카운트 |
| `print("값 ? ");` | 안내 출력 (음수면 종료) |
| `int x = sc.nextInt();` | 첫 값 x 읽기 |
| `while (x >= 0) {` | 음수가 아니면 계속 |
| `x = sc.nextInt();` | 다음 값 읽기. 음수를 입력받을 수 있으므로 무한 루프가 아니다. |

- **입력 → 검사 → 처리 → 다시 입력:** 4-1 성적 처리와 같은 구조이다. 첫 값은 반복문 밖에서 읽고, 블록 마지막에서 다음 값을 읽는다. 그래서 종료 신호인 음수가 합계에 섞이지 않는다.
- 음수가 언제 들어올지 모르므로 반복 횟수가 정해지지 않았다. 그래서 while을 쓴다.
- `sum / (double) count`는 실수 나눗셈이다. sum이 이미 double이라 사실 형변환 없이도 실수 결과가 나온다.
- Scanner는 공백이나 줄바꿈으로 값을 나누므로 "2 3 4 -1"처럼 한 줄에 넣어도 된다.

> ⚠ **주의:** 처음부터 음수를 넣으면 count = 0이 되어 0.0 / 0.0 = NaN이 출력된다. 4-1 성적 처리처럼 `if (count != 0)`으로 막았다.

## 2. 연비 계산 반복 (do-while이 어울리는 이유)

`4강 실습` · 📄 [`FuelEfficiency.java`](FuelEfficiency.java)

**문제:** 자동차의 연비를 반복적으로 계산해 주는 프로그램을 작성하여 보자.

<!-- code: FuelEfficiency.java -->
```java
import java.util.Scanner;

public class FuelEfficiency {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int fuel, distance; double ratio; char cont;
        do {
            System.out.print("연료의 양 ? ");
            fuel = sc.nextInt();
            System.out.print("주행한 거리 ? ");
            distance = sc.nextInt();
            ratio = distance / (double) fuel;
            System.out.println("연비는 " + ratio + " 입니다.");

            System.out.print("계속 진행 ? (Y/N) : ");
            cont = sc.next().charAt(0);
        } while (cont == 'Y' || cont == 'y');   // True이면 반복 False이면 do-while문 빠져나옴.
        System.out.println("프로그램 종료");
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
연료의 양 ? 10
주행한 거리 ? 5000
연비는 500.0 입니다.
계속 진행 ? (Y/N) : n
프로그램 종료
```

- 반복 횟수가 일정하지 않으므로 for보다 while이 적절하고, 무조건 한 번은 실행되므로 do while이 적절하다.
- `} while (cont == 'Y' || cont == 'y');`는 조건이 true이면 반복하고, false이면 do-while 문을 빠져나온다. 대문자 'Y'와 소문자 'y'를 모두 받기 위해 `||`로 묶었다.
- do-while이라 cont를 미리 초기화할 필요가 없다(4-2 강의 내용).
- 연비 = 주행 거리 / 연료의 양 (km/l)이다.
- `distance / (double) fuel`: 둘 다 int라서 형변환하지 않으면 정수 나눗셈이 된다(예: 100 / 30 = 3, 소수점 버림).
- fuel에 0을 넣으면 distance / 0.0 = Infinity가 출력된다. 실수 나눗셈은 예외 대신 Infinity를 낸다.

## 3. 순열 nPr (while)

`4강 실습` · 📄 [`Permutation.java`](Permutation.java)

**문제:** 서로 다른 n개에서 r개를 택하여 일렬로 나열할 수 있는 경우의 수를 순열(permutation)이라 하고, nPr로 표시한다. 순열은 아래의 수식에 의해 구할 수 있는데, 이를 프로그램으로 작성하라. n과 r은 사용자로부터 입력받도록 한다.

- nPr = n(n-1) ... (n-(r-1))

<!-- code: Permutation.java -->
```java
import java.util.Scanner;

public class Permutation {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("n ? ");
        int n = sc.nextInt();
        System.out.print("r ? ");
        int r = sc.nextInt();
        sc.close();

        int prod = 1, i = 0;
        while (i < r) {             // ( i <= r-1 ) 과 동일한 의미.
            prod *= (n - i);        // prod = prod * (n - i); 과 동일한 의미.
            i++;
        }
        System.out.println(n + "P" + r + " : " + prod);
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
n ? 5
r ? 3
5P3 : 60
```

- 곱하는 항은 n - 0, n - 1, ..., n - (r-1)로 총 r개이다. i를 0 \~ r-1로 돌리면서 (n - i)를 곱한다.
- `while (i < r)`은 `(i <= r-1)`과 같은 의미이다.
- `prod *= (n - i);`는 `prod = prod * (n - i);`와 같은 의미이다.
- 곱이므로 prod는 1로 초기화한다(퀴즈 3번 Π → prod = 1).
- r = 0이면 반복을 한 번도 돌지 않아 prod = 1이다. nP0 = 1이므로 수학적으로도 맞다.
- n, r이 크면 int 오버플로가 일어난다(4-3 팩토리얼 참고). 예를 들어 20P15는 int 범위를 넘는다.

## 4. 피라미드 출력 (중첩 while, 안쪽 변수 초기화)

`4강 실습` · 📄 [`Pyramid.java`](Pyramid.java)

**문제:** 아래와 같은 모양을 출력하는 프로그램을 작성하시오. 중첩 반복문을 사용토록 한다. 한 개의 공백과 한 개의 '\*'를 출력하는 문을 반복 사용하여 작성하여야 한다.

```text
   *
  ***
 *****
*******
```

<!-- code: Pyramid.java -->
```java
public class Pyramid {
    public static void main(String[] args) {
        int start = 3, end = 3, row = 0, col = 0;
        while (row < 4) {           // row : 0~3까지 반복
            col = 0;                // col 6까지 순회 -> 다음 행 시작시 col 0으로 초기화

            while (col < 7) {       // col : 0~6까지 열 반복하여 한 행 처리
                if (start <= col && col <= end) {
                    System.out.print('*');
                } else {
                    System.out.print(' ');
                }
                col++;
            }
            start--;
            end++;
            System.out.println();
            row++;
        }
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
   *
  ***
 *****
*******
```

### 발상: start 위치와 end 위치

행마다 '\*'가 시작하는 위치(start)와 끝나는 위치(end)가 달라진다. (start, end)는 3,3 → 2,4 → 1,5 → 0,6으로 바뀐다.

폭이 7칸(열 0 \~ 6)인 판에 4줄(행 0 \~ 3)을 찍는다. 각 행에서 '\*'가 찍히는 열의 구간은 다음과 같다.

```text
열 :  0 1 2 3 4 5 6       start, end
0행         *              3, 3
1행       * * *            2, 4
2행     * * * * *          1, 5
3행   * * * * * * *        0, 6
```

- 행이 하나 내려갈 때마다 start는 1 감소, end는 1 증가한다.
- 각 칸(col)이 `start <= col <= end`이면 '\*', 아니면 ' '를 찍는다.
- `while (row < 4)`: row는 0 \~ 3까지 반복한다.
- `while (col < 7)`: col은 0 \~ 6까지 열을 반복하여 한 행을 처리한다.
- `col = 0;`: col이 6까지 순회한 뒤, 다음 행을 시작할 때 col을 0으로 초기화한다.
- 오른쪽 공백(end 뒤)도 찍히지만 화면에서는 보이지 않는다.

> ⚠ **주의:** `col = 0;`을 바깥 while 안에서 해 주는 것이 핵심이다. while은 for와 달리 초기식이 따로 없어서, 이것을 빼먹으면 두 번째 행부터 col이 이미 7이라 안쪽 while이 한 번도 돌지 않는다(빈 줄만 3개 나온다). NumberGuessingRepeat의 `cont = true;`, 퀴즈 3번 안쪽 `sum = 0;`과 같은 이야기이다.

---

[🏠 4주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/4-1-while-loop.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../README.md)** · [📮 과제](../../4-assignment/README.md)

[◀ 4주차 실습](../README.md) · 다음: [4주차 실습 · iteration2 ▶](../iteration2/README.md)
