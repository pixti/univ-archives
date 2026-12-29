# 4주차 과제 · iteration1

[🏠 4주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/4-1-while-loop.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · **[📮 과제](../README.md)**

[◀ 4주차 과제](../README.md) · 다음: [4주차 과제 · iteration2 ▶](../iteration2/README.md)

| 파일 | 내용 |
|---|---|
| [Fibonacci.java](#반복문1---3번-문제) | 반복문1 - 3번 문제 |
| [FibonacciRefactored.java](#반복문1---3번-문제-리팩터링-버전) | 반복문1 - 3번 문제 (리팩터링 버전) |
| [MultiplesOfThree.java](#반복문1---1번-문제) | 반복문1 - 1번 문제 |
| [MultiplesOfThreeRefactored.java](#반복문1---1번-문제-리팩터링-버전) | 반복문1 - 1번 문제 (리팩터링 버전) |
| [PythagoreanTriple.java](#반복문1---2번-문제) | 반복문1 - 2번 문제 |
| [PythagoreanTripleRefactored.java](#반복문1---2번-문제-리팩터링-버전) | 반복문1 - 2번 문제 (리팩터링 버전) |
| [RockPaperScissorsRepeat.java](#반복문1---4번-문제) | 반복문1 - 4번 문제 |
| [RockPaperScissorsRepeatRefactored.java](#반복문1---4번-문제-리팩터링-버전) | 반복문1 - 4번 문제 (리팩터링 버전) |

반복문1 과제는 "반복 시 while이나 do while 문만 사용하시오."라는 조건이 붙어 있다. 리팩터링 버전은 원래 코드를 상수, 메소드 분리, 입력 검사 등으로 다듬은 코드이다.

---

## 반복문1 - 3번 문제

`4강 과제` · 📄 [`Fibonacci.java`](Fibonacci.java)

**문제:** 피보나치 수열은 앞의 2개의 원소를 합하여 다음 원소를 만드는 방식으로 만든 수열이다. 피보나치 수열의 처음 두 수는 0과 1이다. 5000보다 작은 피보나치 수를 생성하여 출력하는 프로그램을 작성하라.

<!-- code: Fibonacci.java -->
```java
public class Fibonacci {
    public static void main(String[] args) {

        int a = 0, b = 1, c;
        while (a < 5000) {
            System.out.print(a + " ");
            c = a + b;
            a = b;
            b = c;
        }
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
0 1 1 2 3 5 8 13 21 34 55 89 144 233 377 610 987 1597 2584 4181
```

변수 세 개로 "한 칸씩 밀기"를 한다. a는 지금 출력할 수, b는 그다음 수, c는 임시(a + b)이다.

| a | b | c = a + b | → a = b | b = c |
|---|---|---|---|---|
| 0 | 1 | 1 | 1 | 1 |
| 1 | 1 | 2 | 1 | 2 |
| 1 | 2 | 3 | 2 | 3 |
| 2 | 3 | 5 | 3 | 5 |

- c에 먼저 담아 두는 이유는, `a = b;`를 먼저 하면 원래 a 값이 사라져서 a + b를 계산할 수 없기 때문이다.
- 출력이 계산보다 먼저이므로 조건 `a < 5000`을 통과한 a만 출력된다.
- 값이 5000을 넘을 때까지 몇 번 반복할지 미리 알 수 없으므로 while이 자연스럽다.
- for 버전과, for로 옮기다 생긴 버그는 [iteration2/FibonacciFor.java](../iteration2/README.md#반복문2---3번-문제)에서 다룬다.

## 반복문1 - 3번 문제 (리팩터링 버전)

`4강 과제` · 📄 [`FibonacciRefactored.java`](FibonacciRefactored.java)

Fibonacci.java를 리팩터링한 코드이다.

<!-- code: FibonacciRefactored.java -->
```java
public class FibonacciRefactored {

    // 피보나치 수열의 상한을 상수로 분리해 의도를 명확히 합니다.
    private static final int MAX_TERMINATION = 5000;

    public static void main(String[] args) {
        // 피보나치 수열의 초기 두 항
        long previous = 0;
        long current = 1;

        // 피보나치 수열의 각 항을 출력하고, MAX_TERMINATION 미만일 때만 진행
        while (shouldContinue(previous, current)) {
            // 현재 항 출력: 공백으로 구분된 한 줄 출력 형식 유지
            System.out.print(previous + " ");

            // 다음 항 계산: next = previous + current
            long next = previous + current;

            // 시퀀스 업데이트: (previous, current) = (current, next)
            previous = current;
            current = next;
        }

        // 출력 종료를 위한 줄바꿈
        System.out.println();
    }

    // 루프의 다음 반복을 계속할지 결정합니다.
    private static boolean shouldContinue(long prev, long curr) {   // ⚠ curr 미사용
        return prev < MAX_TERMINATION;
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
0 1 1 2 3 5 8 13 21 34 55 89 144 233 377 610 987 1597 2584 4181
```

### 바뀐 점

- 상한 5000을 상수 MAX\_TERMINATION으로 바꾸었다.
- 변수 이름 a, b, c를 previous, current, next로 바꾸어 역할이 이름에 드러나게 하였다.
- int를 long으로 바꾸어, 상한을 크게 바꿔도 오버플로가 늦게 일어나도록 하였다(int는 약 21억, long은 약 922경).
- 반복 조건을 메소드 `shouldContinue(previous, current)`로 분리하였다.
- next를 반복문 안에서 선언하여, 반복마다 새로 만들어지는 임시 변수임이 드러나게 하였다.
- 마지막에 줄바꿈을 추가하였다.

`shouldContinue`의 Javadoc은 루프의 다음 반복을 계속할지 결정한다고 설명한다. 이 구현은 출력하는 현재 항(previous)이 MAX\_TERMINATION 미만인 경우에만 true를 반환한다. 즉 0, 1, 1, 2, 3, 5, 8, ... 이 값들이 MAX\_TERMINATION 미만일 때만 출력한다.

> ⚠ **주의:** `shouldContinue(long prev, long curr)`의 curr 매개변수는 쓰이지 않는다(prev만 비교한다). Eclipse의 노란 밑줄이 그 표시이다. 조건이 이렇게 단순하면 `while (previous < MAX_TERMINATION)`이 더 읽기 쉽다.

## 반복문1 - 1번 문제

`4강 과제` · 📄 [`MultiplesOfThree.java`](MultiplesOfThree.java)

**문제:** 특정한 정수를 읽어 들여서 0과 이 정수 사이에 있는 모든 3의 배수를 출력하는 프로그램을 작성하라. 만약 입력 정수의 값이 0보다 작으면 오류 메시지를 출력하라.

<!-- code: MultiplesOfThree.java -->
```java
import java.util.Scanner;

public class MultiplesOfThree {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int num, i;
        System.out.print("정수를 입력하세요 : ");
        num = sc.nextInt();

        if (num < 0) {
            System.out.println("오류");
        } else {
            i = 3;

            while (i <= num) {
                System.out.println("[" + i + "]");
                i += 3;
            }
        }
        sc.close();
    }
}
```
<!-- /code -->

**문제의 실행 예**

```text
정수를 입력하세요 : 40
[3]
[6]
...
[36]
[39]
```

**이 코드의 실행 예**

```text
정수를 입력하세요 : 16
[3]
[6]
[9]
[12]
[15]
```

- i를 3부터 시작해서 3씩 증가시키므로 3의 배수만 돈다. 1부터 1씩 증가하며 `if (i % 3 == 0)`으로 거르는 방법도 있지만 반복 횟수가 3배이다.
- 0은 3의 배수이지만 문제의 출력 예가 \[3]부터 시작하므로 i = 3에서 시작하였다.
- 입력이 0 \~ 2이면 조건 `i <= num`이 처음부터 거짓이므로 아무것도 출력하지 않는다.
- i는 else 블록 안에서만 쓰지만, 선언은 블록 밖에서 하였다(`int num, i;`). 블록 안에서 `int i = 3;`으로 선언해도 된다(퀴즈 "선언 위치" 참고).
- 리팩터링 버전은 MultiplesOfThreeRefactored.java이다.

## 반복문1 - 1번 문제 (리팩터링 버전)

`4강 과제` · 📄 [`MultiplesOfThreeRefactored.java`](MultiplesOfThreeRefactored.java)

MultiplesOfThree.java를 리팩터링한 코드이다.

<!-- code: MultiplesOfThreeRefactored.java -->
```java
import java.util.InputMismatchException;
import java.util.Scanner;

public class MultiplesOfThreeRefactored {

    // 3의 배수를 출력하는 한정된 범위 로직의 상수
    private static final int MULTIPLE = 3;

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            Integer inputNumber = readPositiveInteger(sc);
            if (inputNumber == null) {          // ⚠ dead code : null 이 반환되는 경로가 없다
                // 사용자가 입력을 포기했거나 비정상 입력으로 종료
                System.out.println("프로그램을 종료합니다.");
                return;
            }

            // 0은 3의 배수가 아니므로 출력 대상이 아닙니다(의도 명확화)
            //   (💡 수학적으로 0 은 3 의 배수다. "출력 대상이 아니다" 만 맞는 말)
            printMultiplesOfThreeUpTo(inputNumber);
        } // try-with-resources 구문으로 Scanner 자동 닫힘
    }

    // 사용자가 입력한 양의 정수 하나를 반환합니다.
    private static Integer readPositiveInteger(Scanner sc) {
        while (true) {
            System.out.print("정수를 입력하세요 : ");

            try {
                int value = sc.nextInt();
                if (value > 0) {
                    return value;               // int → Integer 자동 변환 (오토박싱)
                } else {
                    // 0 또는 음수인 경우
                    System.out.println("오류: 양의 정수를 입력해야 합니다.");
                    // 계속해서 재입력 받음
                }
            } catch (InputMismatchException e) {
                // 정수가 아닌 입력이 들어온 경우 버퍼를 비우고 재입력 요청
                System.out.println("오류: 정수를 입력해야 합니다.");
                sc.next(); // 입력 버퍼 정리
            }
        }
    }

    // 3의 배수들 중 입력값 이하까지 출력합니다.
    private static void printMultiplesOfThreeUpTo(int limit) {
        for (int i = MULTIPLE; i <= limit; i += MULTIPLE) {
            System.out.println("[" + i + "]");
        }
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
정수를 입력하세요 : 19
[3]
[6]
[9]
[12]
[15]
[18]
```

### 바뀐 점

- 매직 넘버 3을 상수 MULTIPLE(`private static final`)로 바꾸었다.
- 입력과 출력을 메소드 `readPositiveInteger()`, `printMultiplesOfThreeUpTo()`로 분리하였다.
- try-with-resources를 사용하였다. `try (Scanner sc = ...) { }`가 끝나면 `sc.close()`가 자동 호출된다.
- 잘못된 입력을 처리한다.
  - 정수가 아닌 입력(예: abc)이 들어오면 `nextInt()`가 InputMismatchException을 던진다. catch에서 메시지를 출력하고 `sc.next()`로 잘못된 토큰을 버린 뒤 다시 입력받는다. `sc.next()`를 빼면 같은 "abc"를 계속 읽어서 무한 반복한다.
  - 0 이하가 들어오면 오류 메시지를 출력한 뒤 다시 입력받는다.
- Integer(참조형)를 반환하므로 null로 "값 없음"을 표현할 수 있다.

`readPositiveInteger`의 Javadoc은 사용자가 입력한 양의 정수 하나를 반환하며, 입력이 음수이거나 0인 경우에는 null을 반환하여 호출부에서 명확히 처리하고, 입력이 정수가 아닐 경우 재입력을 요청하는 루프를 통해 안정적으로 입력받는다고 설명한다. `printMultiplesOfThreeUpTo`의 Javadoc은 3의 배수들 중 입력값 이하까지 출력한다고 설명한다(예: 입력이 12이면 \[3], \[6], \[9], \[12] 출력).

> ⚠ **주의:** `printMultiplesOfThreeUpTo()`가 for 문을 사용하므로 과제 조건(while / do-while만 허용)을 어긴다. 조건에 맞추려면 다음과 같이 쓴다.
> ```java
> int i = MULTIPLE;
> while (i <= limit) {
>     System.out.println("[" + i + "]");
>     i += MULTIPLE;
> }
> ```

> ⚠ **주의:** `readPositiveInteger()`는 양수를 받을 때까지 `while (true)`로 반복하므로 null을 반환하는 경우가 없다. 따라서 main의 `if (inputNumber == null)`은 실행될 일이 없는 코드(dead code)이다. Javadoc의 "음수이거나 0인 경우에는 null을 반환"도 실제 동작(재입력 요청)과 다르다.

> ⚠ **주의:** 문제는 "0보다 작으면 오류"인데, 이 버전은 0도 오류로 처리한다(MultiplesOfThree.java는 0이면 아무것도 출력하지 않는다). 0은 출력할 3의 배수가 없으므로 결과 차이는 오류 메시지뿐이다.

## 반복문1 - 2번 문제

`4강 과제` · 📄 [`PythagoreanTriple.java`](PythagoreanTriple.java)

**문제:** 피타고라스의 정리는 직각 삼각형에서 직각을 낀 두 변의 길이를 a, b라고 하고, 빗변의 길이를 c라고 하면 a^2 + b^2 = c^2의 수식이 성립한다는 것이다. 각 변의 길이가 100보다 작은 삼각형 중에서 피타고라스 정리가 성립하는 직각 삼각형은 몇 개나 있을까? 3중 반복문을 이용하여 피타고라스 정리를 만족하는 3개의 정수 각각을 출력하도록 한다.

<!-- code: PythagoreanTriple.java -->
```java
public class PythagoreanTriple {
    public static void main(String[] args) {

        int a, b, c = 1, count = 0;
        while (c <= 100) {          // c가 1~100 까지 반복
            a = 1;
            while (a < c) {         // a가 1~c-1까지 반복
                b = 1;
                while (b < c) {     // b가 1~c-1까지 반복
                    if (a * a + b * b == c * c) { System.out.println(c + " : " + a + " : " + b); count++; }
                    b++;
                }
                a++;
            }
            c++;
        }
        System.out.println("총 " + count + "개");
    }
}
```
<!-- /code -->

**문제의 실행 예 (끝부분)**

```text
85 : 36 : 77
...
100 : 96 : 28
총 104개
```

**이 코드의 실행 예 (끝부분)**

```text
91 : 84 : 35
95 : 57 : 76
95 : 76 : 57
97 : 65 : 72
97 : 72 : 65
100 : 28 : 96
100 : 60 : 80
100 : 80 : 60
100 : 96 : 28
총 104개
```

| 반복문 | 범위 |
|---|---|
| `while (c <= 100)` | c가 1 \~ 100까지 반복 |
| `while (a < c)` | a가 1 \~ c-1까지 반복 |
| `while (b < c)` | b가 1 \~ c-1까지 반복 |

- 빗변 c가 가장 긴 변이므로 a, b는 c보다 작은 값만 보면 된다(`a < c`, `b < c`).
- while로 3중 반복을 만들 때는 안쪽 변수를 바깥 반복 안에서 다시 1로 초기화해야 한다. c가 바뀔 때마다 `a = 1;`, a가 바뀔 때마다 `b = 1;`을 한다. 빼먹으면 두 번째 c부터 안쪽 반복이 돌지 않는다. 실습 Pyramid의 `col = 0;`과 같은 이야기이다.
- 제곱은 `a * a`로 계산한다. `Math.pow`는 double을 돌려주므로 `==` 비교에 부적합하다.
- (a, b)와 (b, a)를 모두 센다. 예를 들어 5 : 3 : 4와 5 : 4 : 3을 둘 다 세므로 총 104개이다. 순서를 무시한 서로 다른 삼각형은 52개이다(리팩터링 버전 PythagoreanTripleRefactored 참고). 문제의 출력 예도 104개이므로 이 방식이 의도된 답이다.
- 문제는 "100보다 작은"이지만 출력 예에 100 : 28 : 96이 있으므로 `c <= 100`으로 맞추었다.
- 반복 횟수는 c마다 (c-1)²번으로, 약 100 × 100 × 100 / 3 ≈ 33만 번이다. 컴퓨터에게는 순식간이다.

## 반복문1 - 2번 문제 (리팩터링 버전)

`4강 과제` · 📄 [`PythagoreanTripleRefactored.java`](PythagoreanTripleRefactored.java)

PythagoreanTriple.java를 리팩터링한 코드이다.

<!-- code: PythagoreanTripleRefactored.java -->
```java
public class PythagoreanTripleRefactored {

    // 탐색에 사용할 상수: 피타고라스 관계를 만족하는 세 변수 중 두 다리는 a, b고, 빗변은 c로 표현합니다.
    private static final int MAX_C = 100;
    private static final int PERYIM = 3; // 3의 배수 검증에 사용되는 기본 증가량   ← ⚠ 사용되지 않음

    public static void main(String[] args) {
        int count = 0;

        // c는 빗변으로 가정하며, 1부터 MAX_C까지 확인
        for (int c = 1; c <= MAX_C; c++) {
            // a와 b는 각각 루프를 통해 피타고라스 비교를 수행
            // a는 1부터 c-1까지, b는 a+1부터 c-1까지로 순서를 고정해 중복 탐색 제거
            for (int a = 1; a < c; a++) {
                for (int b = a + 1; b < c; b++) {
                    if (isPythagoreanTriple(a, b, c)) {
                        System.out.println("c = " + c + ", a = " + a + ", b = " + b);
                        count++;
                    }
                }
            }
        }

        System.out.println("총 " + count + "개");
    }

    /**
     * 피타고라스 삼각식 a^2 + b^2 = c^2를 만족하는지 검사합니다.
     * 주어진 입력이 양의 정수라고 가정하고, 필요 시 호출부에서 사전 조건을 확인합니다.
     */
    private static boolean isPythagoreanTriple(int a, int b, int c) {
        // (a^2 + b^2)와 (c^2)의 값을 비교
        int lhs = a * a + b * b;    // lhs : left-hand side (좌변)
        int rhs = c * c;            // rhs : right-hand side (우변)
        return lhs == rhs;
    }
}
```
<!-- /code -->

**이 코드의 실행 예 (끝부분)**

```text
c = 95, a = 57, b = 76
c = 97, a = 65, b = 72
c = 100, a = 28, b = 96
c = 100, a = 60, b = 80
총 52개
```

### 바뀐 점

- 상한 100을 상수 MAX\_C로 바꾸었다.
- 판정 로직을 메소드 `isPythagoreanTriple(a, b, c)`로 분리하여 if 문이 "읽히는" 코드가 되었다.
- b를 a + 1부터 시작하여 항상 a < b인 조합만 검사한다. (3, 4)와 (4, 3) 중 하나만 세므로 순서만 다른 중복이 사라져, 총 104개가 52개로 줄었다. 출력 형식도 "c = 5, a = 3, b = 4"로 바뀌었다.
- a = b인 경우(2a² = c²)는 √2가 무리수라 정수해가 없으므로, b를 a+1부터 시작해도 빠지는 답이 없다.

> ⚠ **주의:** 3중 반복을 for로 작성하여 과제 조건(while / do-while만 허용)을 어긴다.

> ⚠ **주의:** PERYIM 상수는 선언만 하고 쓰지 않는다(Eclipse 노란 경고: "The value of the field is not used"). 주석도 "3의 배수 검증에 사용되는 기본 증가량"이라 1번 문제(3의 배수)에서 잘못 섞여 들어온 것으로 보인다.

> ⚠ **주의:** 문제의 출력 예(104개, "c : a : b" 형식)와 결과가 달라졌다. 원래 답과 맞추려면 b = 1부터 시작해야 한다.

## 반복문1 - 4번 문제

`4강 과제` · 📄 [`RockPaperScissorsRepeat.java`](RockPaperScissorsRepeat.java)

**문제:** 조건문 과제에서 가위 바위 보 게임을 반복 수행하는 프로그램을 작성하시오. 한 번 끝나면 사용자에게 "계속 하시겠습니까? ('y' or 'n')"라는 안내문을 내주고, 'y'이면 새 게임을 진행하고, 'n'이면 프로그램을 종료토록 한다.

<!-- code: RockPaperScissorsRepeat.java -->
```java
import java.util.Random;
import java.util.Scanner;

public class RockPaperScissorsRepeat {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random random = new Random();

        int user, com;
        String answer = "y";

        while (answer.equals("y")) {
            System.out.print("가위(1), 바위(2), 보(3) : ");
            user = sc.nextInt();
            com = random.nextInt(3) + 1;

            System.out.print("컴퓨터 : ");

            if (com == 1) {
                System.out.println("가위");
            } else if (com == 2) {
                System.out.println("바위");
            } else {
                System.out.println("보");
            }

            if (user == com) {
                System.out.println("비겼습니다.");
            } else if ((user == 1 && com == 3) || (user == 2 && com == 1) || (user == 3 && com == 2)) {
                System.out.println("이겼습니다.");
            } else {
                System.out.println("졌습니다.");
            }
            System.out.print("계속 하시겠습니까? (y or n) : ");
            answer = sc.next();
        }
        sc.close();
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
가위(1), 바위(2), 보(3) : 3
컴퓨터 : 보
비겼습니다.
계속 하시겠습니까? (y or n) : n
```

- 3주차 조건문 과제([RockPaperScissors.java](../../../week03-conditionals/4-assignment/conditionals2/RockPaperScissors.java))를 while로 감쌌다.
- answer를 "y"로 초기화하므로 첫 판은 무조건 실행된다. while은 조건을 먼저 검사하므로 초기값이 없으면 컴파일 에러가 나고, "n"이면 한 판도 하지 않는다. "무조건 한 번 실행"이므로 do-while이 더 어울리는 문제이다(4-2 cont 초기화 비교 표).
- 문자열 비교는 `==`가 아니라 `equals()`로 한다. `==`는 같은 객체인지 비교한다.
- `random.nextInt(3)`은 0, 1, 2 중 하나이므로 1을 더해 1, 2, 3으로 만든다.
- 승리 조건은 가위(1) > 보(3), 바위(2) > 가위(1), 보(3) > 바위(2)이다.
- "Y"(대문자)를 넣으면 `equals("y")`가 거짓이라 종료된다. 대소문자를 모두 받으려면 `answer.equalsIgnoreCase("y")`를 쓴다.
- 1 \~ 3이 아닌 수를 넣어도 검사하지 않는다. 예를 들어 5를 넣으면 비기지도 이기지도 않으므로 "졌습니다."가 나온다. 리팩터링 버전에서 `isValidMove()`로 검사한다.
- 리팩터링 버전은 RockPaperScissorsRepeatRefactored.java이다.

## 반복문1 - 4번 문제 (리팩터링 버전)

`4강 과제` · 📄 [`RockPaperScissorsRepeatRefactored.java`](RockPaperScissorsRepeatRefactored.java)

RockPaperScissorsRepeat.java를 리팩터링한 코드이다.

<!-- code: RockPaperScissorsRepeatRefactored.java -->
```java
import java.util.InputMismatchException;
import java.util.Scanner;

public class RockPaperScissorsRepeatRefactored {

    // 가위/바위/보를 나타내는 상수
    private static final int SCISSOR = 1;
    private static final int ROCK    = 2;
    private static final int PAPER   = 3;

    // 게임 종료 여부의 공통 상수
    private static final String CONTINUE_YES = "y";
    private static final String CONTINUE_NO  = "n";

    // 컴퓨팅 엔트로피를 위한 난수 생성기
    // (필요 시 Random 대신 SecureRandom으로 바꿀 수 있음)       ← ⚠ 해당 필드 없음 (Math.random() 사용)
    // 의도: 사용자의 재시작 여부에 따라 게임 루프를 반복
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            boolean continuePlaying = true;

            while (continuePlaying) {
                int userChoice = promptUserChoice(sc);
                int computerChoice = generateComputerChoice();

                System.out.print("컴퓨터 : ");
                printMove(computerChoice);

                printResult(userChoice, computerChoice);

                continuePlaying = shouldContinue(sc);
            }
        }
    }

    /**
     * 사용자 입력을 받아 가위(1)/바위(2)/보(3) 중 하나를 반환합니다.
     * 입력이 잘못되면 재입력을 요청합니다.
     */
    private static int promptUserChoice(Scanner sc) {
        while (true) {
            System.out.print("가위(1), 바위(2), 보(3) : ");
            try {
                int choice = sc.nextInt();
                if (isValidMove(choice)) {
                    return choice;
                } else {
                    System.out.println("오류: 1, 2, 또는 3 중 하나를 입력해야 합니다.");
                }
            } catch (InputMismatchException e) {
                // 잘못된 타입의 입력 처리
                System.out.println("오류: 정수를 입력해야 합니다.");
                sc.next(); // 입력 버퍼 정리
            }
        }
    }

    /**
     * 컴퓨터의 가위/바위/보 선택을 1~3 사이의 난수로 생성합니다.
     */
    private static int generateComputerChoice() {
        // 1~3 중 임의의 정수 반환
        return (int) (Math.random() * 3) + 1;
    }

    /**
     * 입력된 값이 가위/바위/보(1/2/3) 중 하나인지 검사합니다.
     */
    private static boolean isValidMove(int move) {
        return move == SCISSOR || move == ROCK || move == PAPER;
    }

    /**
     * 플레이어의 선택에 따라 컴퓨터의 선택을 출력합니다.
     */
    private static void printMove(int move) {
        switch (move) {
            case SCISSOR:
                System.out.println("가위");
                break;
            case ROCK:
                System.out.println("바위");
                break;
            case PAPER:
                System.out.println("보");
                break;
            default:
                // 이 경로는 이론상 호출되지 않지만 안전하게 처리
                System.out.println("알 수 없음");
        }
    }

    /**
     * 가위바위보의 승패를 판단하고 결과를 출력합니다.
     */
    private static void printResult(int user, int computer) {
        if (user == computer) {
            System.out.println("비겼습니다.");
        } else if ((user == SCISSOR && computer == PAPER) ||
                   (user == ROCK && computer == SCISSOR) ||
                   (user == PAPER && computer == ROCK)) {
            System.out.println("이겼습니다.");
        } else {
            System.out.println("졌습니다.");
        }
    }

    /**
     * 사용자의 의사에 따라 게임을 계속할지 결정합니다.
     * 입력이 아닌 다른 문자나 공백이 들어오면 재입력을 요청합니다.
     */
    private static boolean shouldContinue(Scanner sc) {
        while (true) {
            System.out.print("계속 하시겠습니까? (y or n) : ");
            String answer = sc.next().trim().toLowerCase();
            if (CONTINUE_YES.equals(answer)) {
                return true;
            } else if (CONTINUE_NO.equals(answer)) {
                return false;
            } else {
                System.out.println("오류: 'y' 또는 'n'으로 답해 주세요.");
            }
        }
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
가위(1), 바위(2), 보(3) : 2
컴퓨터 : 보
졌습니다.
계속 하시겠습니까? (y or n) : n
```

### 바뀐 점

- 1, 2, 3을 상수 SCISSOR, ROCK, PAPER로, "y", "n"을 CONTINUE\_YES, CONTINUE\_NO로 바꾸었다.
- 역할별로 메소드를 분리하였다.

  | 메소드 | 역할 |
  |---|---|
  | `promptUserChoice()` | 사용자 입력 (잘못된 값이면 재입력) |
  | `generateComputerChoice()` | 컴퓨터 선택 (난수) |
  | `printMove()` | 숫자 → 가위/바위/보 출력 (switch) |
  | `printResult()` | 승패 판정 |
  | `shouldContinue()` | 계속 여부 (y/n이 아니면 재입력) |

- main의 반복 조건이 boolean 변수 continuePlaying이라 "계속할지"가 이름에 드러난다.
- `sc.next().trim().toLowerCase()`로 앞뒤 공백을 제거하고 소문자로 바꾸므로 "Y"도 계속으로 처리된다.
- "y"를 상수 쪽에 두고 `CONTINUE_YES.equals(answer)`로 비교한다. answer가 null이어도 NullPointerException이 나지 않는 습관적인 작성법이다.
- Random 대신 `Math.random()`을 사용한다. 0.0 이상 1.0 미만 실수에 3을 곱하면 0.0 \~ 2.999…이고, (int)로 0 \~ 2를 만든 뒤 1을 더한다.
- `isValidMove()`는 반복문2 리팩터링 버전과 같은 코드이다.
- 반복은 모두 while이므로 반복문1 과제 조건은 지켰다.

> ⚠ **주의:** "컴퓨팅 엔트로피를 위한 난수 생성기" 주석은 남아 있지만 Random 필드가 없다. `Math.random()`으로 바꾸면서 주석만 남은 것이다. 반복문2 버전에는 RANDOM 필드가 있다.

---

[🏠 4주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/4-1-while-loop.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · **[📮 과제](../README.md)**

[◀ 4주차 과제](../README.md) · 다음: [4주차 과제 · iteration2 ▶](../iteration2/README.md)
