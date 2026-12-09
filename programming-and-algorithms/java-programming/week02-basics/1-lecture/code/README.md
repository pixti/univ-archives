# 2주차 강의 예제 코드

[🏠 2주차 학습 가이드](../../README.md) · [📖 강의 노트](../2-1-program-structure-console-io-import.md) · **[💻 예제 코드](README.md)** · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · [📮 과제](../../4-assignment/README.md)

[◀ 2-7. 수식 3: 논리 연산자 · 축약 대입 연산자 · 조건 연산자](../2-7-logical-compound-assignment-conditional-operators.md) · 다음: [2주차 퀴즈 ▶](../../2-quiz/README.md)

강의 노트([`1-lecture/`](../))에 나온 코드를 실행할 수 있는 파일로 정리하였다. 노트로 개념을 먼저 익힌 뒤, 여기서 코드를 실행하며 결과를 확인한다.

| 파일 | 내용 |
|---|---|
| [ProgramBasic.java](#프로그램-및-클래스-구성---메인-메소드) | main 메소드와 명령행 인수 |
| [VariablesTest.java](#변수와-자료형---변수-저장-예제) | 기본 자료형 8가지, String 생성 |
| [SayHello.java](#실습-사용자-이름을-입력-받아-인사말-출력하기) | 이름을 입력받아 인사말 출력 |
| [Assignment.java](#자료형-변환---자동-형변환-예제) | char ↔ int 형변환 |
| [IntegerToTime.java](#실습-임의의-양의-정수값을-시분초로-변환하기) | 초 → 시·분·초 |
| [SumNAvg.java](#실습-3명의-학생의-성적을-입력-받아-총점-및-평균-구하기) | 성적 3개의 합계와 평균 |
| [Overflow.java](#오버플로우와-언더플로우---예제) | 오버플로우와 언더플로우 |
| [BitOperation.java](#실습-비트-연산자-실습하기) | 비트 논리 연산 |
| [ShiftOperation.java](#실습-시프트-연산자-실습하기) | 시프트 연산 |
| [RelationOperation.java](#실습-관계-연산자-실습하기) | 관계 연산 |
| [LogicOperation.java](#실습-논리-연산자-실습하기) | 논리 연산 |
| [IncDecOperation.java](#실습-증감-연산자-실습하기) | 증감 연산 |
| [ConditionOperation.java](#실습-조건-연산자-실습하기) | 조건 연산 (절대값, 최대값) |

---

## 프로그램 및 클래스 구성 - 메인 메소드

`2-1` · 📄 [`ProgramBasic.java`](ProgramBasic.java)

이클립스에서 `ProgramBasic` 클래스를 정의하면 자동으로 생성되는 코드에, 명령행 인수를 확인하는 코드를 덧붙였다.

<!-- code: ProgramBasic.java -->
```java
public class ProgramBasic {
    public static void main(String[] args) {
        // 이 부분은 한 줄짜리 주석
        /* 이 부분은
           여러 줄짜리
           주석 */

        // 명령행 인수 확인용 (추가 코드)
        // 실행 예) java ProgramBasic.java aaa bbb
        System.out.println("전달된 인수 개수 : " + args.length);
        for (String arg : args) {
            System.out.println(arg);
        }
    }
}
```
<!-- /code -->

### main 메소드

프로그램을 구성하는 클래스 중 적어도 한 클래스는 main 메소드를 제공해야 한다.

| 키워드 | 의미 |
|---|---|
| `public` | 외부(JVM)에서 호출할 수 있다. |
| `static` | 객체를 생성하지 않고 호출할 수 있다. |
| `void` | 반환값이 없다. |
| `String[] args` | 실행 파일명과 함께 주어지는 인라인(명령행) 인수를 받아 쓸 수 있게 한다. 예: `java ProgramBasic aaa bbb` → `args[0] = "aaa"`, `args[1] = "bbb"` |

- 파이썬은 들여쓰기로 명령어의 레벨(블록)을 구분하지만, 자바는 중괄호 `{ }`로 구분한다. 자바의 들여쓰기는 문법이 아니라 가독성을 위한 것이다.

> ⚠ **주의**
> - C처럼 `public static int main(...)`으로 쓰면 컴파일은 되지만 실행되지 않는다(`Main method not found`). main의 반환형은 반드시 `void`이다.
> - JDK 25부터는 static 없는 `void main()`도 실행된다(JEP 512). 그러나 수업과 시험의 기준은 `public static void main(String[] args)`이다.

## 변수와 자료형 - 변수 저장 예제

`2-2` · 📄 [`VariablesTest.java`](VariablesTest.java)

| 자료형 | 값의 유형 | 크기 / 범위 |
|---|---|---|
| `boolean` | true, false | 1 byte |
| `byte` | 정수 | 1 byte (-128 \~ 127) |
| `char` | 문자 | 2 byte (유니코드 0 \~ 65535) |
| `short` | 정수 | 2 byte (-32768 \~ 32767) |
| `int` | 정수 | 4 byte (-2147483648 \~ 2147483647) |
| `long` | 정수 | 8 byte (-9223372036854775808 \~ 9223372036854775807) |
| `float` | 실수 | 4 byte (±3.40282347E38) |
| `double` | 실수 | 8 byte (±1.79769313486231570E308) |

<!-- code: VariablesTest.java -->
```java
public class VariablesTest {
    public static void main(String[] args) {
        boolean bln = true;                       // true 또는 false 만 가능
        byte val1 = 127;                          // byte 최대값
        char ch = 'a';                            // ch = '한'; 처럼 한글도 저장 가능 (2byte 유니코드)
        short val2 = 32767;                       // short 최대값
        int val3 = 2147483647;                    // int 최대값
        long val4 = 9223372036854775807L;         // long 최대값 - L 필수!
        float val5 = 3.40282347E38f;              // float 최대값 - f 필수!
        double val6 = 1.79769313486231570E308;    // double 최대값

        System.out.println("boolean : " + bln);
        System.out.println("byte    : " + val1);
        System.out.println("char    : " + ch);
        System.out.println("short   : " + val2);
        System.out.println("int     : " + val3);
        System.out.println("long    : " + val4);
        System.out.println("float   : " + val5);
        System.out.println("double  : " + val6);

        // 변수 선언 방법
        int x, y, z;          // 같은 타입은 한 줄에 여러 개 선언 가능
        x = 1;
        y = 0;
        z = -1;
        int a = 1, b = 0;     // 선언과 동시에 초기화도 가능
        System.out.println(x + " " + y + " " + z + " " + a + " " + b);
        // 동일 변수에 대해 선언은 한 번만! (int x; 를 또 쓰면 에러)

        // 참조 자료형 String
        String s1 = new String("bmkim");   // 선언 시에 객체 생성하여 초기화
        String s2;
        s2 = new String("bmkim");          // 선언 후에 객체 생성하여 초기화
        String s3 = "bmkim";               // 편의상 기본 자료형처럼 사용 가능
        System.out.println(s1 + " " + s2 + " " + s3);
    }
}
```
<!-- /code -->

> ⚠ **주의: 리터럴 접미사**
> 1. `long val4 = 9223372036854775807;`은 컴파일 에러이다(`integer number too large`). 정수 리터럴은 기본이 int라서 int 범위를 넘으면 안 된다. 끝에 `L`을 붙인다.
> 2. `float val5 = 3.40282347E38;`도 컴파일 에러이다(`possible lossy conversion from double to float`). 소수점 리터럴은 기본이 double이므로 float에 넣으려면 끝에 `f`를 붙인다.
> 3. float의 최대값(`Float.MAX_VALUE`)은 3.40282347E38이다. 이보다 큰 `3.4029E38f` 같은 값은 `f`를 붙여도 `floating-point number too large` 에러가 난다.

## [실습] 사용자 이름을 입력 받아 인사말 출력하기

`2-4` · 📄 [`SayHello.java`](SayHello.java)

<!-- code: SayHello.java -->
```java
import java.util.Scanner; // ← 이 줄이 없으면 "Scanner cannot be resolved to a type" 컴파일 에러

public class SayHello {
    public static void main(String[] args) {
        System.out.println("이름 입력 >> ");
        Scanner sc = new Scanner(System.in);
        String name = sc.next();   // 공백 전까지의 문자열(단어) 하나를 읽음
        sc.close();

        // + 기호로 긴 문자열 연결 (문자열 + 변수 + 문자열)
        String helloMessage = "안녕하세요. " + name +
                " 님, 자바 세계에 오실 것을 축하드립니다.";
        System.out.println(helloMessage);
    }
}
```
<!-- /code -->

### 이클립스 실습 순서

1. **File → New → Java Project**를 선택하고, 프로젝트 이름을 `SayHelloTest`로 한다.
2. 프로젝트 탐색기(Project Explorer)에서 프로젝트를 우클릭하고 **New → Class**를 선택한다.
3. 클래스 이름(`SayHello`)을 입력하고 main 메소드 자동 생성 옵션(`public static void main`)을 선택한다.

### import가 필요한 이유

- import 없이 Scanner를 쓰면 컴파일러가 Scanner 클래스의 위치를 몰라 컴파일 에러가 난다. 이미 정의된 클래스라도 어디에 있는지 알려 주어야 한다.
- 맨 윗줄에 `import java.util.Scanner;`를 추가하면 컴파일러가 "이 클래스를 가져와서 쓴다"고 해석한다.
- 이클립스에서는 빨간 줄 위에 마우스를 올리면 해결 창이 뜬다. 맨 위의 **"'Scanner' (java.util) 가져오기"** 를 선택하면 import가 자동으로 추가된다. 빨간 줄이 사라지면 **File → Save All**로 저장한 뒤 실행한다.
- 단, `java.lang` 패키지(System, String, Math 등)는 자동으로 import된다.

## 자료형 변환 - 자동 형변환 예제

`2-4` · 📄 [`Assignment.java`](Assignment.java)

<!-- code: Assignment.java -->
```java
public class Assignment {
    public static void main(String[] args) {
        char c = '한';
        System.out.println("문자 : " + c);

        int code = c; // 자동 형변환 (char 2byte -> int 4byte)
        System.out.println("유니코드 : " + Integer.toHexString(code)); // 16진수 문자열로 변환

        int i = 0xd55d; // '한'(d55c) 의 다음 코드값
        // char c2 = i;     // 컴파일 에러! int(4byte) -> char(2byte) 는 자동 변환 불가
        char c2 = (char) i; // 강제 형변환 필요
        System.out.println("문자 : " + c2);

        // 자동 형변환과 강제 형변환 비교
        int x;
        x = 6;            // 자료형 일치, OK
        // x = 3.7;       // 자료형 불일치 에러 - 우측(double)이 더 크다
        double d;
        d = 3;            // OK - int 3 이 3.0 으로 자동 형변환
        d = x;            // OK
        // x = d;         // 자료형 불일치 에러
        x = (int) 3.14;   // 강제 형변환, x 에 3 이 대입
        System.out.println("d = " + d + ", x = " + x);
    }
}
```
<!-- /code -->

**실행 결과**

```text
문자 : 한
유니코드 : d55c
문자 : 핝
d = 6.0, x = 3
```

### 자동 형변환 (묵시적 형변환)

- 대입문에서 왼쪽 변수의 자료형과 오른쪽 값의 자료형이 일치해야 한다.
- 오른쪽 자료형이 왼쪽보다 "작은" 경우에는 컴파일러가 큰 자료형으로 자동 변환해서 허용한다.
- 자동 형변환 방향: `byte → short → int → long → float → double`, `char → int`

### 강제 형변환 (명시적 형변환, casting)

- 왼쪽 자료형이 더 작으면 정보가 손실될 수 있어 허용하지 않는다(컴파일 에러).
- 손실을 감수하고 저장하려면 `(자료형)`을 붙여 강제 형변환한다. 예: `int x = (int) 3.14;` → x에 3이 대입된다(소수점 아래 버림).

## [실습] 임의의 양의 정수값을 시분초로 변환하기

`2-5` · 📄 [`IntegerToTime.java`](IntegerToTime.java)

사용자에게 정수값(초)을 받아 시·분·초로 변환하여 출력한다. 입력이 3665이면 `1시 1분 5초`, 65이면 `0시 1분 5초`를 출력한다.

<!-- code: IntegerToTime.java -->
```java
import java.util.Scanner; // 이 줄이 없으면 Scanner 를 찾지 못해 컴파일 에러

public class IntegerToTime {
    public static void main(String[] args) {
        System.out.println("숫자 입력 >> ");
        Scanner sc = new Scanner(System.in); // Scanner 객체 생성
        int i = sc.nextInt();                // 정수 입력
        sc.close();                          // 사용 후 꼭! 닫아줌

        int hour = i / 3600;
        int remain = i % 3600;
        int minute = remain / 60;
        int second = remain % 60;
        System.out.println(hour + "시 " + minute + "분 " + second + "초");
    }
}
```
<!-- /code -->

정수 나눗셈(`/`)은 몫을, 나머지 연산(`%`)은 나머지를 구한다. 1시간은 3600초, 1분은 60초이다.

| 변수 | 계산 |
|---|---|
| `hour` | 전체 / 3600 |
| `remain` | 전체 % 3600 (시간을 빼고 남은 초) |
| `minute` | remain / 60 |
| `second` | remain % 60 |

## [실습] 3명의 학생의 성적을 입력 받아 총점 및 평균 구하기

`2-5` · 📄 [`SumNAvg.java`](SumNAvg.java)

<!-- code: SumNAvg.java -->
```java
import java.util.Scanner;

public class SumNAvg {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("첫 번째 성적 >> ");
        int s1 = sc.nextInt();
        System.out.println("두 번째 성적 >> ");
        int s2 = sc.nextInt();
        System.out.println("세 번째 성적 >> ");
        int s3 = sc.nextInt();
        sc.close();

        int sum = s1 + s2 + s3;
        double avg = sum / 3.0;
        System.out.println("합 : " + sum);
        System.out.println("평균 : " + avg);
    }
}
```
<!-- /code -->

핵심은 `double avg = sum / 3.0;`이다.

| 수식 | 연산 | 결과 |
|---|---|---|
| `sum / 3` | int / int = 정수 나눗셈 | 소수점 이하가 버려진다(예: 250 / 3 = 83). |
| `sum / 3.0` | int / double = 실수 나눗셈 | 83.333... |

- 피연산자 중 하나라도 실수여야 실수 나눗셈이 된다.

## 오버플로우와 언더플로우 - 예제

`2-5` · 📄 [`Overflow.java`](Overflow.java)

- 자료형마다 저장할 수 있는 값의 범위가 정해져 있다.
- 범위보다 크면 오버플로우, 작으면 언더플로우가 일어나 엉뚱한 결과가 나온다. 에러가 나지 않으므로 주의해야 한다.
- 각 기본 자료형의 대응 클래스(래퍼 클래스)는 최대값(`MAX_VALUE`)과 최소값(`MIN_VALUE`)을 정적(static) 필드로 제공한다.

| 기본형 | 래퍼 클래스 | 기본형 | 래퍼 클래스 |
|---|---|---|---|
| `boolean` | `Boolean` | `byte` | `Byte` |
| `char` | `Character` | `short` | `Short` |
| `int` | `Integer` | `long` | `Long` |
| `float` | `Float` | `double` | `Double` |

<!-- code: Overflow.java -->
```java
public class Overflow {
    public static void main(String[] args) {
        int x = Integer.MAX_VALUE; // int 형의 최대값
        int y = Integer.MIN_VALUE; // int 형의 최소값
        System.out.println("x = " + x);
        System.out.println("y = " + y);

        int w = x + 1;
        int z = y - 1;
        System.out.println("w = " + w);
        System.out.println("z = " + z);
    }
}
```
<!-- /code -->

**실행 결과**

```text
x = 2147483647
y = -2147483648
w = -2147483648   ← 최대값 + 1 이 최소값으로 넘어감 (오버플로우)
z = 2147483647    ← 최소값 - 1 이 최대값으로 넘어감 (언더플로우)
```

## [실습] 비트 연산자 실습하기

`2-6` · 📄 [`BitOperation.java`](BitOperation.java)

<!-- code: BitOperation.java -->
```java
public class BitOperation {
    public static void main(String[] args) {
        byte x = (byte) 0x00, y = (byte) 0xFF;
        byte z;

        z = (byte) (x & y);
        System.out.println("& : " + z);

        z = (byte) (x | y);
        // 부호 있는 정수 -1 로 해석하여 출력되기 때문에 toUnsignedInt 사용
        System.out.println("| : " + Byte.toUnsignedInt(z));

        z = (byte) (x ^ y);
        System.out.println("^ : " + Byte.toUnsignedInt(z));

        z = (byte) ~y;
        System.out.println("~ : " + z);
    }
}
```
<!-- /code -->

**실행 결과**

```text
& : 0
| : 255
^ : 255
~ : 0
```

| 연산자 | 이름 | 규칙 |
|---|---|---|
| `&` | 비트 AND | 두 비트가 모두 1일 때만 1 |
| `\|` | 비트 OR | 두 비트 중 하나라도 1이면 1 |
| `^` | 비트 XOR | 두 비트가 같으면 0, 다르면 1 |
| `~` | 비트 NOT | 0 → 1, 1 → 0 (현재 비트를 반대로) |

- 예제에서 `x = 0x00` = `0000 0000`, `y = 0xFF` = `1111 1111`이다.
- **`(byte)` 캐스팅을 하는 이유:** byte, short끼리 연산해도 결과는 int로 자동 승격된다. 그래서 byte 변수에 다시 넣으려면 `(byte)` 강제 형변환이 필요하다.
- **`Byte.toUnsignedInt()`를 쓰는 이유:** `1111 1111`을 byte로 출력하면 부호 있는 정수 -1로 해석된다. 부호 없는 값 255로 보려면 `Byte.toUnsignedInt()`를 쓴다.

## [실습] 시프트 연산자 실습하기

`2-6` · 📄 [`ShiftOperation.java`](ShiftOperation.java)

| 연산 | 의미 |
|---|---|
| `a >> b` | a의 각 비트를 오른쪽으로 b비트 이동한다. 최상위 빈자리는 원래 최상위 비트(부호)로 채운다. |
| `a >>> b` | a의 각 비트를 오른쪽으로 b비트 이동한다. 최상위 빈자리는 0으로 채운다. |
| `a << b` | a의 각 비트를 왼쪽으로 b비트 이동한다. 최하위 빈자리는 0으로 채운다. |

<!-- code: ShiftOperation.java -->
```java
public class ShiftOperation {
    public static void main(String[] args) {
        int x = 128, y = -128;
        System.out.println("x >> 2 : " + Integer.toBinaryString(x) + " -> "
                + Integer.toBinaryString(x >> 2));
        System.out.println("y >> 2 : " + Integer.toBinaryString(y) + " -> "
                + Integer.toBinaryString(y >> 2));
        System.out.println("x >>> 2 : " + Integer.toBinaryString(x) + " -> "
                + Integer.toBinaryString(x >>> 2));
        System.out.println("y >>> 2 : " + Integer.toBinaryString(y) + " -> "
                + Integer.toBinaryString(y >>> 2));
        System.out.println("x << 2 : " + Integer.toBinaryString(x) + " -> "
                + Integer.toBinaryString(x << 2));
        System.out.println("y << 2 : " + Integer.toBinaryString(y) + " -> "
                + Integer.toBinaryString(y << 2));

        // 10진수로도 확인 (추가)
        System.out.println(x + " >> 2 = " + (x >> 2) + ", " + y + " >> 2 = " + (y >> 2));
        System.out.println(y + " >>> 2 = " + (y >>> 2));
        System.out.println(x + " << 2 = " + (x << 2) + ", " + y + " << 2 = " + (y << 2));
    }
}
```
<!-- /code -->

**실행 결과**

```text
x >> 2 : 10000000 -> 100000
y >> 2 : 11111111111111111111111110000000 -> 11111111111111111111111111100000
x >>> 2 : 10000000 -> 100000
y >>> 2 : 11111111111111111111111110000000 -> 111111111111111111111111100000
x << 2 : 10000000 -> 1000000000
y << 2 : 11111111111111111111111110000000 -> 11111111111111111111111000000000
128 >> 2 = 32, -128 >> 2 = -32
-128 >>> 2 = 1073741792
128 << 2 = 512, -128 << 2 = -512
```

- `>>`는 부호를 유지하는 산술 시프트이다. 양수와 음수 모두 "2<sup>b</sup>로 나누기" 효과를 낸다.
- `>>>`는 부호를 무시하는 논리 시프트이다. 음수에 쓰면 큰 양수가 된다.
- `<<`는 "2<sup>b</sup> 곱하기" 효과를 낸다.
- `Integer.toBinaryString()`은 정수를 2진수 문자열로 바꾼다. 앞의 0은 생략하고, 음수는 32비트 전체를 표시한다.

## [실습] 관계 연산자 실습하기

`2-6` · 📄 [`RelationOperation.java`](RelationOperation.java)

관계 연산자는 두 피연산자가 주어진 관계를 만족하는지 검사하여, 만족하면 true, 아니면 false를 돌려준다. 조건식을 쓸 때 많이 사용한다.

| 연산 | 의미 | 예 |
|---|---|---|
| `a < b` | a가 b보다 작으면 true | `3 < 5` : true, `5 < 3` : false |
| `a > b` | a가 b보다 크면 true | `5 > 3` : true, `3 > 5` : false |
| `a <= b` | a가 b보다 작거나 같으면 true | `3 <= 5` : true, `5 <= 3` : false |
| `a >= b` | a가 b보다 크거나 같으면 true | `5 >= 3` : true, `3 >= 5` : false |
| `a == b` | a가 b와 같으면 true | `5 == 5` : true, `5 == 3` : false |
| `a != b` | a가 b와 다르면 true | `5 != 3` : true, `5 != 5` : false |

<!-- code: RelationOperation.java -->
```java
public class RelationOperation {
    public static void main(String[] args) {
        int x = 3, y = 5;
        System.out.println(x < y);
        System.out.println(x > y);
        System.out.println(x <= y);
        System.out.println(x >= y);
        System.out.println(x == y);
        System.out.println(x != y);
    }
}
```
<!-- /code -->

**실행 결과 (x = 3, y = 5)**

```text
true
false
true
false
false
true
```

## [실습] 논리 연산자 실습하기

`2-7` · 📄 [`LogicOperation.java`](LogicOperation.java)

사용 형태는 `조건식1 논리연산자 조건식2` 또는 `논리연산자 조건식`이다.

| e1 | e2 | e1 && e2 | e1 \|\| e2 | e1 ^ e2 | !e1 |
|:-:|:-:|:-:|:-:|:-:|:-:|
| true | true | true | true | false | false |
| true | false | false | true | true | false |
| false | true | false | true | true | true |
| false | false | false | false | false | true |

- `&&` (AND): 둘 다 true일 때만 true
- `||` (OR): 하나라도 true이면 true
- `^` (XOR): 두 값이 다를 때 true
- `!` (NOT): 반대로
- `&&`와 `||`는 단축 평가(short-circuit)를 한다. `false && ...`는 오른쪽을 계산하지 않고 바로 false, `true || ...`는 오른쪽을 계산하지 않고 바로 true가 된다.

<!-- code: LogicOperation.java -->
```java
public class LogicOperation {
    public static void main(String[] args) {
        int x = 3, y = 9;

        System.out.println("논리 AND 테스트");
        System.out.println((x < y) + ", " + (x > 0) + " : " + (x < y && x > 0));
        System.out.println((x > y) + ", " + (x > 0) + " : " + (x > y && x > 0));
        System.out.println((x < y) + ", " + (x < 0) + " : " + (x < y && x < 0));
        System.out.println((x > y) + ", " + (x < 0) + " : " + (x > y && x < 0));

        System.out.println("논리 OR 테스트");
        System.out.println((x < y) + ", " + (x > 0) + " : " + (x < y || x > 0));
        System.out.println((x > y) + ", " + (x > 0) + " : " + (x > y || x > 0));
        System.out.println((x < y) + ", " + (x < 0) + " : " + (x < y || x < 0));
        System.out.println((x > y) + ", " + (x < 0) + " : " + (x > y || x < 0));

        System.out.println("논리 XOR 테스트");
        System.out.println((x < y) + ", " + (x > 0) + " : " + (x < y ^ x > 0));
        System.out.println((x > y) + ", " + (x > 0) + " : " + (x > y ^ x > 0));
        System.out.println((x < y) + ", " + (x < 0) + " : " + (x < y ^ x < 0));
        System.out.println((x > y) + ", " + (x < 0) + " : " + (x > y ^ x < 0));

        System.out.println("논리 NOT 테스트");
        System.out.println((x < y) + " : " + !(x < y));
        System.out.println((x > y) + " : " + !(x > y));
    }
}
```
<!-- /code -->

## [실습] 증감 연산자 실습하기

`2-7` · 📄 [`IncDecOperation.java`](IncDecOperation.java)

| 연산 | 의미 |
|---|---|
| `++a` | a를 증가시킨 후 a를 사용 (전위) |
| `a++` | a를 사용한 후 a를 증가 (후위) |
| `--a` | a를 감소시킨 후 a를 사용 (전위) |
| `a--` | a를 사용한 후 a를 감소 (후위) |

<!-- code: IncDecOperation.java -->
```java
public class IncDecOperation {
    public static void main(String[] args) {
        int a, b, c, d;

        a = 3; b = 5; c = 6;
        d = a++ + b++ - c--;
        System.out.println("a=" + a + " b=" + b + " c=" + c + " d=" + d);

        a = 3; b = 5; c = 6;
        d = ++a + ++b - --c;
        System.out.println("a=" + a + " b=" + b + " c=" + c + " d=" + d);

        a = 3; b = 5; c = 6;
        d = ++a + b++ - --c;
        System.out.println("a=" + a + " b=" + b + " c=" + c + " d=" + d);
    }
}
```
<!-- /code -->

**실행 결과**

```text
a=4 b=6 c=5 d=2    ← d = 3 + 5 - 6 (사용 후 증감)
a=4 b=6 c=5 d=5    ← d = 4 + 6 - 5 (증감 후 사용)
a=4 b=6 c=5 d=4    ← d = 4 + 5 - 5
```

```java
int a = 3, b = 0, c;
c = ++a + b;   // a = a + 1;  c = a + b;
c = a++ + b;   // c = a + b;  a = a + 1;
++a;           // 단독으로 쓰일 경우 결과는 a++ 와 같다
```

- 감소 연산자(`--`)도 같은 방식으로 동작한다.

### 피연산자 평가 순서

`z = ++x + ++y;`에서 전위 증가는 x가 먼저 처리되고 그다음 y가 처리된다. 자바는 연산자 우선순위와 별개로 **피연산자를 무조건 왼쪽에서 오른쪽(Left-to-Right) 순서로 평가**한다.

1. 왼쪽 항 `++x`를 실행한다 → x 증가 (왼쪽 값 확정)
2. 오른쪽 항 `++y`를 실행한다 → y 증가 (오른쪽 값 확정)
3. 덧셈을 한다.
4. 우선순위가 가장 낮은 대입(`=`)이 마지막에 실행된다.

- C/C++은 컴파일러 최적화 방식에 따라 오른쪽 항을 먼저 계산하기도 한다. 자바는 어떤 컴퓨터에서 실행해도 결과가 같도록 "왼쪽부터 순서대로"를 언어 스펙으로 정해 두었다.

## [실습] 조건 연산자 실습하기

`2-7` · 📄 [`ConditionOperation.java`](ConditionOperation.java)

두 정수(음수 가능)를 입력받아 절대값의 합과 절대값의 최대값을 출력한다.

<!-- code: ConditionOperation.java -->
```java
import java.util.Scanner;

public class ConditionOperation {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("첫 번째 숫자 (음수도 가능) >> ");
        int s1 = sc.nextInt();
        System.out.println("두 번째 숫자 (음수도 가능) >> ");
        int s2 = sc.nextInt();
        sc.close();

        s1 = s1 > 0 ? s1 : -s1; // s1 절대값을 구한다
        s2 = s2 > 0 ? s2 : -s2; // s2 절대값을 구한다
        int sum = s1 + s2;
        int max = s1 > s2 ? s1 : s2;
        System.out.println("절대값 합 : " + sum);
        System.out.println("절대값 최대 : " + max);
    }
}
```
<!-- /code -->

조건 연산자(`?:`)는 자바의 유일한 삼항 연산자이다. `조건 ? 피연산자1 : 피연산자2` 형태로 쓰며, 조건이 true이면 피연산자1, false이면 피연산자2가 결과값이 된다. if-else를 한 줄로 간단히 쓸 수 있다.

```java
a   = c > 0 ? 1 : 0;   // c 가 0 보다 크면 1, 아니면 0 을 a 에 대입
max = a > b ? a : b;   // a, b 중 최대값
abs = a > 0 ? a : -a;  // a 의 절대값
```

---

[🏠 2주차 학습 가이드](../../README.md) · [📖 강의 노트](../2-1-program-structure-console-io-import.md) · **[💻 예제 코드](README.md)** · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · [📮 과제](../../4-assignment/README.md)

[◀ 2-7. 수식 3: 논리 연산자 · 축약 대입 연산자 · 조건 연산자](../2-7-logical-compound-assignment-conditional-operators.md) · 다음: [2주차 퀴즈 ▶](../../2-quiz/README.md)
