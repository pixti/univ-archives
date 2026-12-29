# 3주차 강의 예제 코드

[🏠 3주차 학습 가이드](../../README.md) · [📖 강의 노트](../3-1-if-statement.md) · **[💻 예제 코드](README.md)** · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · [📮 과제](../../4-assignment/README.md)

[◀ 3-3. 조건문 3: if 문 실습 · switch 문](../3-3-if-practice-switch-statement.md) · 다음: [3주차 퀴즈 ▶](../../2-quiz/README.md)

강의 노트([`1-lecture/`](../))에 나온 코드를 실행할 수 있는 파일로 정리하였다. 노트로 개념을 먼저 익힌 뒤, 여기서 코드를 실행하며 결과를 확인한다.

| 파일 | 내용 |
|---|---|
| [Qualification.java](#if-문---복합-조건식-vs-중첩-if-문) | 복합 조건식(`&&`)과 중첩 if 비교 |
| [Grade.java](#else-if-문---점수에-따른-학점-판단) | 점수에 따른 학점 (else if) |
| [Median.java](#실습-3개의-정수-중-중간-값-찾기) | 3개의 정수 중 중간값 |
| [Quadrant.java](#실습-좌표값의-분면-결정하기) | 좌표값의 분면 결정 |
| [Calculator.java](#실습-메뉴-방식의-사칙-연산-if---else-if-버전) | 메뉴 방식의 사칙 연산 (if) |
| [CaseConversion.java](#실습-문자-변환-소문자--대문자-대문자--소문자) | 대문자 ↔ 소문자 변환 |
| [OddEven.java](#실습-홀짝-맞히기) | 홀짝 맞히기 (Random) |
| [FruitType.java](#switch-문---식에-문자열string-변수-사용) | String switch |
| [CalculatorSwitch.java](#실습-메뉴-방식의-사칙-연산-switch-버전) | 메뉴 방식의 사칙 연산 (switch) |
| [Month.java](#실습-월의-일수-맞히기) | 월의 일수 (case 묶기) |

---

## if 문 - 복합 조건식 vs 중첩 if 문

`3-1` · 📄 [`Qualification.java`](Qualification.java)

나이가 40 이상이고 키가 170 이상이면 "자격이 됩니다", 그렇지 않으면 "자격이 안 됩니다"를 출력한다. 같은 판단을 두 가지 방법으로 작성해 비교한다.

1. 복합 조건식: 조건 두 개를 `&&`로 묶어 if-else 한 번에 처리한다.
2. 중첩 if 문: if 안에 if를 넣어 단계적으로 처리한다.

<!-- code: Qualification.java -->
```java
import java.util.Scanner;

public class Qualification {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("나이 ? ");
        int age = sc.nextInt();
        System.out.print("키 ? ");
        int height = sc.nextInt();
        sc.close();

        // 1) 복합 조건식
        System.out.print("[복합 조건식] ");
        if (age >= 40 && height >= 170) {
            System.out.println("자격이 됩니다");
        }
        else {
            System.out.println("자격이 안 됩니다");
        }

        // 2) 중첩 if 문 - 실행문이 한 줄이라 중괄호 생략 가능
        System.out.print("[중첩 if 문 ] ");
        if (age >= 40) {
            if (height >= 170)
                System.out.println("자격이 됩니다");
            else
                System.out.println("자격이 안 됩니다");  // 나이는 되지만 키가 미달
        }
        else
            System.out.println("자격이 안 됩니다");      // 나이가 미달
    }
}
```
<!-- /code -->

**실행 예**

```text
나이 ? 45
키 ? 172
[복합 조건식] 자격이 됩니다
[중첩 if 문 ] 자격이 됩니다
```

- `else`는 "가장 가까운, 짝이 없는 if"와 짝을 이룬다(dangling else). 중첩할 때는 중괄호로 짝을 분명히 해 두는 것이 안전하다.

## else if 문 - 점수에 따른 학점 판단

`3-1` · 📄 [`Grade.java`](Grade.java)

else if는 위에서부터 순서대로 진행된다. 어느 조건이 true이면 그 블록만 실행하고, 다음 조건은 검사하지 않는다.

<!-- code: Grade.java -->
```java
import java.util.Scanner;

public class Grade {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("점수 ? ");
        int score = sc.nextInt();
        sc.close();

        // 수정 버전
        if (score >= 90)
            System.out.println("A 학점 입니다");
        else if (score >= 80)       // 여기까지 왔다면 score < 90 은 이미 참
            System.out.println("B 학점 입니다");
        else if (score >= 70)
            System.out.println("C 학점 입니다");
        else if (score >= 60)
            System.out.println("D 학점 입니다");
        else
            System.out.println("F 학점 입니다");
    }
}
```
<!-- /code -->

**실행 예**

```text
점수 ? 85
B 학점 입니다
```

첫 번째 버전에는 불필요한 조건이 들어 있었다.

```java
if (score >= 90) ...A
else if (score < 90 && score >= 80) ...B
else if (score < 80 && score >= 70) ...C
else if (score < 70 && score >= 60) ...D
else ...F
```

- 두 번째 조건까지 왔다는 것은 이미 `score >= 90`이 거짓이라는 뜻이다. 즉 `score < 90`은 항상 참이므로 생략할 수 있고, 이를 고친 것이 위 코드이다.
- 조건의 **순서**가 틀리면 논리 오류가 난다(퀴즈 3-②). `if (grade >= 2.0) C else if (grade >= 3.0) B`로 쓰면 3.0 이상도 첫 조건(`>= 2.0`)에서 먼저 걸려 C가 출력된다. 이 예제처럼 큰 값부터 검사해야 한다.

## [실습] 3개의 정수 중 중간 값 찾기

`3-1` · 📄 [`Median.java`](Median.java)

<!-- code: Median.java -->
```java
import java.util.Scanner;

public class Median {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("첫 번째 숫자 (음수도 가능) >> ");
        int s1 = sc.nextInt();
        System.out.println("두 번째 숫자 (음수도 가능) >> ");
        int s2 = sc.nextInt();
        System.out.println("세 번째 숫자 (음수도 가능) >> ");
        int s3 = sc.nextInt();
        sc.close();

        int medianVal;
        if (s1 > s2) {
            if (s2 > s3)
                medianVal = s2;     // s1 > s2 > s3
            else if (s3 > s1)
                medianVal = s1;     // s3 > s1 > s2
            else
                medianVal = s3;     // s1 >= s3 >= s2
        }
        else {                      // s2 >= s1
            if (s1 > s3)
                medianVal = s1;     // s2 >= s1 > s3
            else if (s2 < s3)
                medianVal = s2;     // s3 > s2 >= s1
            else
                medianVal = s3;     // s2 >= s3 >= s1
        }
        System.out.println("중간값 : " + medianVal);
    }
}
```
<!-- /code -->

**실행 예**

```text
첫 번째 숫자 (음수도 가능) >>
5
두 번째 숫자 (음수도 가능) >>
7
세 번째 숫자 (음수도 가능) >>
9
중간값 : 7
```

- 먼저 `s1 > s2`로 두 수의 대소를 정해 둔다. 그다음 s3가 어디에 끼어드는지(맨 위, 가운데, 맨 아래)만 따지면 된다.
- `s1 > s2` 블록 안을 `if (s2 > s3) s2; else if (s1 > s3) s3; else s1;` 순서로 비교해도 된다. 비교 순서만 다르고 두 방식 모두 정답이다.

## [실습] 좌표값의 분면 결정하기

`3-2` · 📄 [`Quadrant.java`](Quadrant.java)

<!-- code: Quadrant.java -->
```java
import java.util.Scanner;

public class Quadrant {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("좌표의 x값 >> ");
        int x = sc.nextInt();
        System.out.println("좌표의 y값 >> ");
        int y = sc.nextInt();
        sc.close();

        int qud;
        if (x == 0 || y == 0) {
            System.out.println("x나 y 중 하나가 0이면 분면 판단 불가");
            return;
        }

        // 방법 1) 중첩 if - 비교 횟수가 항상 2번
        if (x > 0) {
            if (y > 0) qud = 1;
            else qud = 4;
        }
        else {
            if (y > 0) qud = 2;
            else qud = 3;
        }

        /*
         * 방법 2) 복합 조건식 + else if - 이해하기 쉬움
         *  하지만 최악의 경우(3분면) 이전 코드보다 많은 비교를 한다.
         *  (x > 0) → (x > 0) → (x < 0, y > 0) 로 총 4번 비교
         *
         *  if (x > 0 && y > 0) qud = 1;
         *  else if (x > 0 && y < 0) qud = 4;
         *  else if (x < 0 && y > 0) qud = 2;
         *  else qud = 3;
         */

        System.out.println("좌표 (" + x + ", " + y + ")의 분면은 "
                + qud + "분면입니다.");
    }
}
```
<!-- /code -->

**실행 예**

```text
좌표의 x값 >>
4
좌표의 y값 >>
-3
좌표 (4, -3)의 분면은 4분면입니다.
```

- x나 y가 0이면 축 위의 점이라 분면을 판단할 수 없으므로 먼저 걸러낸다.
- `return;`은 메소드를 즉시 끝낸다. main에서 쓰면 프로그램이 그 자리에서 종료된다. 잘못된 입력을 걸러낼 때 자주 쓰는 패턴이다.
- 2주차 과제 Quadrant.java는 `?:`만으로 풀어서 0을 처리하지 못했지만, if 문을 쓰면 축 위의 점을 따로 처리할 수 있다.

## [실습] 메뉴 방식의 사칙 연산 (if - else if 버전)

`3-2` · 📄 [`Calculator.java`](Calculator.java)

switch 버전은 [CalculatorSwitch.java](#실습-메뉴-방식의-사칙-연산-switch-버전)(3-3)이다.

<!-- code: Calculator.java -->
```java
import java.util.Scanner;

public class Calculator {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("첫 번째 숫자 (음수도 가능) >> ");
        int a = sc.nextInt();
        System.out.println("두 번째 숫자 (음수도 가능) >> ");
        int b = sc.nextInt();
        System.out.println("연산 (a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈)을 선택하세요.");
        /* Scanner 클래스는 한 글자를 읽어 들이는 메소드가 제공되지 않기 때문에
           next() 메소드로 문자열을 읽은 후
           charAt() 메소드를 이용하여 첫 번째 문자 가져옴 */
        char c = sc.next().charAt(0);
        sc.close();

        double result;
        if (c == 'a') result = a + b;
        else if (c == 's') result = a - b;
        else if (c == 'm') result = a * b;
        else if (c == 'd') result = a / b;   // 💡 정수 나눗셈! (double) a / b 로 쓰면 소수점까지
        else {
            System.out.println("허용되지 않는 문자입니다.");
            return;
        }
        System.out.println("결과는 " + result + "입니다.");
    }
}
```
<!-- /code -->

**실행 예**

```text
첫 번째 숫자 (음수도 가능) >>
3
두 번째 숫자 (음수도 가능) >>
5
연산 (a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈)을 선택하세요.
m
결과는 15.0입니다.
```

- `sc.next()`는 공백 전까지의 단어 하나를 String으로 읽고, `.charAt(0)`은 그 문자열의 0번째(첫 번째) 글자를 char로 꺼낸다(인덱스는 0부터).
- `result`를 초기화하지 않았는데도 에러가 나지 않는 이유는, else 블록이 `return;`으로 끝나므로 출력문까지 오는 모든 경로에서 result에 값이 대입되기 때문이다(확정 대입, definite assignment).

> ⚠ **주의**
> 1. `result`는 double이지만 `a / b`는 int끼리의 나눗셈이다. `7 / 2`는 3이 먼저 계산된 뒤 3.0으로 저장된다. 소수점까지 원하면 `(double) a / b`로 써야 한다(2주차 형변환).
> 2. `b`가 0인데 `'d'`를 고르면 `ArithmeticException: / by zero`로 프로그램이 죽는다.

## [실습] 문자 변환 (소문자 → 대문자, 대문자 → 소문자)

`3-2` · 📄 [`CaseConversion.java`](CaseConversion.java)

문자는 내부적으로 2Byte 숫자(유니코드)로 표현된다. 그래서 코드값을 비교하여(`c >= 'a' && c <= 'z'`) 대소문자를 판별할 수 있다.

<!-- code: CaseConversion.java -->
```java
import java.util.Scanner;

public class CaseConversion {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("영문자를 입력하세요 : ");
        char c = sc.next().charAt(0);
        sc.close();

        if (c >= 'a' && c <= 'z') c = (char) (c - 'a' + 'A');        // 소문자 → 대문자
        else if (c >= 'A' && c <= 'Z') c = (char) (c - 'A' + 'a');   // 대문자 → 소문자
        else {
            System.out.println("영문자가 아닙니다.");
            return;
        }
        System.out.println("변환 결과 : " + c);
    }
}
```
<!-- /code -->

**실행 예**

```text
영문자를 입력하세요 :
B
변환 결과 : b
```

### 문자 사이의 거리

- 코드상 `A`는 65, …, `Z`는 90, `[`는 91, …, `a`는 97, …, `z`는 122이다.
- char 타입은 내부적으로 코드(정수) 값으로 저장된다. 따라서 두 문자를 빼면 알파벳 순서상 떨어진 "거리(알파벳 위치 차이)"를 구할 수 있다.
  - `'B' - 'A'` → 66 - 65 = 1 (A로부터 1번째 뒤에 위치)
  - `'Z' - 'A'` → 90 - 65 = 25 (A로부터 25번째 뒤에 위치)
- 대문자 → 소문자: `'a' + (x - 'A')`. x가 `'B'`이면 `x - 'A'` = 1(거리) → `'a' + 1` = 98 → `(char) 98` = `'b'`이다.
- 소문자 → 대문자는 반대로 `'A' + (x - 'a')`이다. 코드의 `c - 'a' + 'A'`와 같다.
- `char - char`, `char + int`의 결과는 int이다(연산 시 int로 자동 형변환). 그래서 다시 char 변수에 넣으려면 `(char)`로 강제 형변환해야 한다.
- 대문자와 소문자는 항상 32만큼 차이 난다(`'a' - 'A'` = 97 - 65 = 32). `c + 32`로도 되지만 `'a' - 'A'`처럼 의미가 보이게 쓰는 편이 읽기 좋다.

## [실습] 홀짝 맞히기

`3-3` · 📄 [`OddEven.java`](OddEven.java)

<!-- code: OddEven.java -->
```java
import java.util.Random;
import java.util.Scanner;

public class OddEven {
    public static void main(String[] args) {
        Random rnd = new Random();
        int quest = rnd.nextInt(100);                 // 무작위로 범위 내 숫자가 나옴 (0 ~ 99)
        char answer = (quest % 2) == 0 ? 'e' : 'o';   // 짝수(even) 'e', 홀수(odd) 'o'

        Scanner sc = new Scanner(System.in);
        System.out.println("짝수라 생각하면 e를, "
                + "홀수라고 생각하면 o를 입력하세요 : ");
        char guess = sc.next().charAt(0);
        sc.close();

        if (guess == answer)
            System.out.println("축하합니다!!!");
        else
            System.out.println("다음 기회에 ...");

        System.out.println("(정답 숫자 : " + quest + ")");  // 확인용으로 추가한 출력
    }
}
```
<!-- /code -->

**실행 예**

```text
짝수라 생각하면 e를, 홀수라고 생각하면 o를 입력하세요 :
o
축하합니다!!!
```

- `java.util.Random`을 import한 뒤 `new Random()`으로 객체를 만든다.
- `rnd.nextInt(n)`은 0 이상 n 미만의 정수를 돌려준다. `nextInt(100)` → 0 \~ 99이다. 1 \~ 100을 원하면 `rnd.nextInt(100) + 1`로 쓴다.
- 다른 방법으로 `(int) (Math.random() * n)`이 있다. 과제 RockPaperScissors.java에서 사용하였다.
- 정답 문자는 2주차에 배운 조건 연산자 `?:`로 한 줄에 정했다.

> ⚠ **주의:** 문자열 리터럴은 줄을 넘길 수 없다. 안내문을 두 줄에 걸쳐 쓰면 컴파일 에러가 난다. 길면 `"..." + "..."`로 나눠 쓴다.

## switch 문 - 식에 문자열(String) 변수 사용

`3-3` · 📄 [`FruitType.java`](FruitType.java)

```java
switch (식) {
    case 값1 : 실행문장들1; break;   // break 가 없으면 switch 문 끝까지 실행됨
    ...
    default  : 실행문장들n;
}
```

- if - else if 문과 비슷하지만, "조건"이 아닌 "식의 값"에 따라 작업을 나눈다.
- Python에는 없다(Python 3.10부터 비슷한 match-case 문이 생겼다).
- 식에는 수식, 문자 변수뿐만 아니라 문자열 변수도 쓸 수 있다(Java 7 이상).
- 실행할 수 있도록 과일 이름을 입력받는 코드를 덧붙였다.

<!-- code: FruitType.java -->
```java
import java.util.Scanner;

public class FruitType {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("과일 이름 ? ");
        String s = sc.next();
        sc.close();

        int type;
        switch (s) { // 여기 - 문자열 변수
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
        System.out.println("type = " + type);
    }
}
```
<!-- /code -->

**실행 예**

```text
과일 이름 ? banana
type = 2
```

- switch 식에 쓸 수 있는 자료형은 byte, short, char, int(와 각 래퍼 클래스), String, enum이다. long, float, double, boolean은 쓸 수 없다.
- String switch는 내부적으로 `==`가 아니라 `equals()`로 내용을 비교한다.
- case에는 값 외의 변수나 수식(조건식)이 올 수 없다. 단, final 상수나 `case 1 + 2:` 같은 "컴파일 시간 상수식"은 허용된다.

```text
case x : ...        // 오류 (변수)
case x > 5 : ...    // 오류 (조건식)
case x == 3 : ...   // 오류 (조건식)
```

## [실습] 메뉴 방식의 사칙 연산 (switch 버전)

`3-3` · 📄 [`CalculatorSwitch.java`](CalculatorSwitch.java)

3-2의 "메뉴 방식의 사칙 연산" 예제(Calculator.java)에서 if 문으로 작성한 부분을 switch 문으로 바꾼다.

```java
if (c == 'a') result = a + b;          switch (c) {
else if (c == 's') result = a - b;  →      case 'a' : result = a + b; break;
...                                         ...
else { ...; return; }                      default : ...; return;
                                        }
```

- 같은 변수를 `==`로 여러 번 비교하는 if - else if는 switch로 바꾸면 더 깔끔하다.
- else의 역할은 default가 맡는다.

<!-- code: CalculatorSwitch.java -->
```java
import java.util.Scanner;

public class CalculatorSwitch {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("첫 번째 숫자 (음수도 가능) >> ");
        int a = sc.nextInt();
        System.out.println("두 번째 숫자 (음수도 가능) >> ");
        int b = sc.nextInt();
        System.out.println("연산 (a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈)을 선택하세요.");
        char c = sc.next().charAt(0);
        sc.close();

        double result;
        switch (c) {
            case 'a' : result = a + b; break;
            case 's' : result = a - b; break;
            case 'm' : result = a * b; break;
            case 'd' : result = a / b; break;   // 💡 정수 나눗셈 (Calculator.java 주석 참고)
            default :
                System.out.println("허용되지 않는 문자");
                return;
        }
        System.out.println("결과는 " + result + "입니다.");
    }
}
```
<!-- /code -->

**실행 예**

```text
첫 번째 숫자 (음수도 가능) >>
3
두 번째 숫자 (음수도 가능) >>
5
연산 (a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈)을 선택하세요.
a
결과는 8.0입니다.
```

## [실습] 월의 일수 맞히기

`3-3` · 📄 [`Month.java`](Month.java)

<!-- code: Month.java -->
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
<!-- /code -->

**실행 예**

```text
월 (1 ~ 12) ?
3
3월은 31까지 입니다.
```

- break 없이 case를 나열하면 여러 값을 같은 동작으로 묶을 수 있다(fall-through 활용). `case 1 : case 3 : ... case 12 : days = 31; break;`에서 1이 들어오면 case 1로 점프한 뒤, break를 만날 때까지 아래로 흘러가 `days = 31`을 실행한다.
- default에서 `return;`으로 끝내므로 days를 초기화하지 않아도 컴파일 에러가 없다(확정 대입).
- 2월은 윤년이면 29일이다. 2주차의 윤년식 `(year % 4 == 0 && year % 100 != 0) || year % 400 == 0`과 함께 쓰면 연도까지 고려할 수 있다.

---

[🏠 3주차 학습 가이드](../../README.md) · [📖 강의 노트](../3-1-if-statement.md) · **[💻 예제 코드](README.md)** · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · [📮 과제](../../4-assignment/README.md)

[◀ 3-3. 조건문 3: if 문 실습 · switch 문](../3-3-if-practice-switch-statement.md) · 다음: [3주차 퀴즈 ▶](../../2-quiz/README.md)
