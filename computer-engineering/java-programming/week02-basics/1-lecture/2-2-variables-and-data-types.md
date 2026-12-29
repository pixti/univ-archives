# 2-2. 변수와 자료형 2: 변수와 자료형

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2-1. 변수와 자료형 1: 프로그램 구성 · 콘솔 입출력 · import](2-1-program-structure-console-io-import.md) · 다음: [2-3. 변수와 자료형 3: 리터럴 · 기호 상수 · 대입문 ▶](2-3-literals-symbolic-constants-assignment.md)

> 관련 코드: [`code/VariablesTest.java`](code/VariablesTest.java), [`3-practice/variables/PersonInfo.java`](../3-practice/variables/PersonInfo.java), [`2-quiz/VariableQuiz.java`](../2-quiz/VariableQuiz.java)

---

## 1. 변수 선언

- **Python**에는 변수 선언이 없고, 변수에 아무 유형의 값이나 저장할 수 있다.
- **Java**는 변수를 반드시 선언해야 한다. 선언할 때 저장할 수 있는 유형(**type**)을 지정하며, 변수에는 지정된 유형의 값만 저장할 수 있다.
- 같은 변수는 **한 번만** 선언한다.
- 선언과 동시에 값을 초기화할 수 있다.

```java
// 한 줄에 여러 개 선언
int x, y, z;
double r1, r2;

// 위와 같은 의미
int x;
int y;
int z;
double r1;
double r2;
```

```java
// 선언 후 대입
int x;
int y;
int z;
x = 1;
y = 0;
z = -1;

// 선언과 동시에 초기화
int x = 1;
int y = 0;
int z = -1;
```

### 지역 변수의 초기화

- 메소드(예: `main`) 안에서 선언한 **지역 변수**는 자동으로 초기화되지 **않는다**.
- 그래서 사용하기 전에 반드시 값을 넣어야 한다. 예를 들어 `int x; System.out.print(x);`는 컴파일 에러이다.
- 반면 **인스턴스 변수**(필드)는 자동으로 초기화된다(0, false, null). 프로그래밍응용 과목에서 다룬 내용이다.
- 예제: [`3-practice/variables/Literal.java`](../3-practice/variables/Literal.java)

---

## 2. 기본 자료형 (Primitive Type)

자바의 자료형은 크게 **기본 자료형**과 **참조 자료형**(3절)으로 나뉜다.

```mermaid
flowchart TD
    T["자바 자료형"] --> P["기본 자료형 (8개)<br/>값 자체를 저장"]
    T --> R["참조 자료형<br/>객체의 참조(주소)를 저장"]
    P --> PB["논리: boolean"]
    P --> PC["문자: char"]
    P --> PI["정수: byte · short · int · long"]
    P --> PF["실수: float · double"]
    R --> RC["클래스: String, Scanner, ..."]
    R --> RI["인터페이스"]
    R --> RA["배열 (5주차)"]
```

| 자료형 | 값의 유형 | 크기 | 값의 범위 |
|---|---|---|---|
| `boolean` | true, false | 1 byte | `true`, `false` |
| `byte` | 정수 | 1 byte | -128 \~ 127 |
| `char` | 문자 | 2 byte | 유니코드 `\u0000` \~ `\uFFFF` (0 \~ 65535) |
| `short` | 정수 | 2 byte | -32768 \~ 32767 |
| `int` | 정수 | 4 byte | -2147483648 \~ 2147483647 |
| `long` | 정수 | 8 byte | -9223372036854775808 \~ 9223372036854775807 |
| `float` | 실수 | 4 byte | ±3.40282347E38 |
| `double` | 실수 | 8 byte | ±1.79769313486231570E308 |

![기본 자료형 8개의 크기](images/primitive-sizes.svg)

- 크기가 같아도 `float`(4 byte)는 `int`(4 byte)보다 훨씬 큰 수를 표현한다. 대신 유효 숫자가 약 7자리라 정밀도가 낮다. `double`은 약 15자리이다.
- 각 자료형의 최대·최소값은 `Integer.MAX_VALUE`, `Long.MIN_VALUE`, `Float.MAX_VALUE`처럼 상수로 확인할 수 있다.
- `boolean`의 크기는 자바 명세에 정해져 있지 않다. 표의 1 byte는 보통 그렇게 다룬다는 뜻이다.

### 자료형과 변수 이름 고르기

데이터의 성질에 맞는 자료형을 고르고, 의미가 드러나는 이름을 붙인다.

| 데이터 | 자료형 | 변수 이름 |
|---|---|---|
| 학생 수, 시험 점수 | `int` | `studentCount`, `score` |
| 거리, 몸무게, 키, 빛의 속도 | `double` | `distance`, `weight`, `height`, `speedOfLight` |

- 자바의 변수 이름은 **카멜 표기법**(`studentCount`)을 쓰는 것이 관례이다. 단어 사이를 `_`로 잇는 방식(`student_count`)은 스네이크 표기법이라 한다.
- 문제: [`2-quiz/VariableQuiz.java`](../2-quiz/VariableQuiz.java) 1번

### 변수 저장 예제

```java
public class VariablesTest {
    public static void main(String[] args) {
        boolean bln = true;              // true 또는 false 만 가능
        byte val1 = 127;
        char ch = 'a';                   // ch = '한'; 한글 저장 가능
        short val2 = 32767;
        int val3 = 2147483647;
        long val4 = 9223372036854775807L;   // int 범위를 넘는 정수 리터럴은 L 필수
        float val5 = 3.40282347E38f;        // float 리터럴은 f 필수
        double val6 = 1.79769313486231570E308;
    }
}
```

> ⚠ **주의: 리터럴 접미사 `L`, `f`**
> - `long val4 = 9223372036854775807;`은 컴파일 에러이다(`integer number too large`). 정수 리터럴은 기본이 **int**라서 int 범위를 넘으면 안 된다. 끝에 `L`을 붙여 long 리터럴로 만든다. 소문자 `l`은 숫자 `1`과 헷갈리므로 대문자를 쓴다.
> - `float val5 = 3.40282347E38;`도 컴파일 에러이다(`possible lossy conversion from double to float`). 소수점 리터럴은 기본이 **double**이라 `f`를 붙여야 한다.
> - 문자는 작은따옴표 `'a'`로 감싼다. 워드나 PPT에서 복사한 `‘a’` 같은 둥근 따옴표는 자바가 인식하지 못한다.

---

## 3. 참조 자료형 (Reference Type)

- 참조 자료형은 **객체의 참조(주소)** 를 저장하는 자료형이다.
- 자바가 제공하는 클래스와 인터페이스, 또는 필요해서 직접 작성한 클래스와 인터페이스가 여기에 속한다.
- 기본 자료형과 달리, 선언만 해서는 객체가 자동으로 생성되지 않는다. **객체의 참조를 저장할 공간만** 확보된다.
- 그래서 참조형 변수는 선언할 때 객체를 만들어 초기화하거나, 선언한 뒤 나중에 객체를 만들어 그 참조를 저장한다.

```java
String s = new String("bmkim");   // 선언 시에 객체를 생성하여 초기화

String s;
s = new String("bmkim");          // 선언 후에 객체를 생성하여 초기화

String s = "bmkim";               // 편의상 기본 자료형처럼 사용 가능 (문자열 리터럴)
```

기본형 변수에는 **값이 그대로** 들어가고, 참조형 변수에는 객체가 있는 곳의 **참조**가 들어간다.

```mermaid
flowchart LR
    subgraph 변수["변수 (스택)"]
        n["int n<br/>10"]
        s["String s<br/>참조 ●"]
    end
    subgraph 힙["객체 (힙)"]
        o["String 객체<br/>&quot;bmkim&quot;"]
    end
    s --> o
```

- 💡 그림의 스택과 힙은 운영체제 [4-1 프로세스의 구성 요소](../../../../computer-engineering/operating-systems/week04-process-thread/4-1-process.md#21-프로세스의-구성-요소)에서 배우는 프로세스 메모리 영역이다. 지역 변수는 함수(메소드)가 호출될 때 스택에 생겼다가 끝나면 사라지고, `new`로 만든 객체는 힙에 만들어진다.
- 참조 자료형은 뒤 주차에서 계속 나온다.
  - 배열 변수는 배열 객체를 **가리키는** 참조 변수이다([5-1](../../week05-arrays/1-lecture/5-1-array-declaration-creation-usage.md#2-배열-선언-및-생성)). 그래서 `b = a`로 대입하면 배열이 복사되지 않고 같은 배열을 공유한다([5-3](../../week05-arrays/1-lecture/5-3-array-copy-multidimensional-arrays.md#1-배열-복사-레퍼런스-복사-공유)).
  - 문자열을 `==`로 비교하면 **같은 객체인지**를, `equals()`로 비교하면 **내용이 같은지**를 본다([6-1](../../week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md#3-문자열-비교-equals-vs-)). 참조형이기 때문에 생기는 차이이다.
  - 직접 정의한 클래스로 만든 객체도 참조형이다([7-1](../../week07-classes/1-lecture/7-1-class-definition-fields-methods.md)). 메소드에 넘기면 참조가 복사되어 원본 객체를 바꿀 수 있다([7-4](../../week07-classes/1-lecture/7-4-argument-passing-command-line-arguments.md#1-메소드-인수-전달)).

---

## 4. 변수명 (식별자) 규칙

1. 첫 글자는 문자나 특수문자 `_`, `$`로 시작해야 한다.
2. 숫자로 시작할 수 없다.
3. 첫 글자가 아니라면 문자, `_`, `$`, 숫자로 구성할 수 있다.
4. 자바의 예약어는 식별자로 쓸 수 없다.
5. 대소문자를 구분한다. `count`와 `Count`는 다른 변수다.
6. 길이 제한은 없지만 공백은 포함할 수 없다.

메소드, 클래스, 상수의 이름도 식별자 규칙을 따라야 한다.

```java
int _count, $price, age2;       // OK
int 2age;                       // ✗ 숫자로 시작
int my age;                     // ✗ 공백 포함
int class;                      // ✗ 예약어
```

| 변수 이름 | 유효 | 이유 |
|---|:---:|---|
| `#_of_workers` | X | `#`는 쓸 수 없다. |
| `CountOfLettersInString` | O | 문법상 맞다. 다만 변수 이름은 소문자로 시작하는 관례에 어긋난다. |
| `comment-flag` | X | `-`는 빼기 연산자로 해석된다. |
| `$person` | O | `$`는 쓸 수 있다. |
| `1st_base` | X | 숫자로 시작한다. |
| `<x>` | X | `<`, `>`는 쓸 수 없다. |
| `class` | X | 예약어이다. |
| `_length` | O | `_`는 쓸 수 있다. |

- 상수 이름과 클래스 이름은 보통 대문자로 시작하고, 변수 이름은 소문자로 시작하는 것이 관례이다.
- 문제: [`2-quiz/VariableQuiz.java`](../2-quiz/VariableQuiz.java) 2번

### 자바 예약어 (키워드)

| | | | | |
|---|---|---|---|---|
| abstract | assert | boolean | break | byte |
| case | catch | char | class | const |
| continue | default | do | double | else |
| extends | false | final | finally | float |
| for | goto | if | implements | import |
| instanceof | int | interface | long | native |
| new | null | package | private | protected |
| public | return | short | static | super |
| switch | synchronized | this | throw | throws |
| transient | true | try | void | volatile |
| while | | | | |

> 💡 **참고:** `const`와 `goto`는 예약만 되어 있고 실제로는 쓰이지 않는다. `true`, `false`, `null`은 정확히는 리터럴이지만 식별자로 쓸 수 없다는 점은 같다.

---

## 더 알아보기: 자료형의 크기와 범위가 정해지는 원리

### 정수형의 범위 = 비트 수로 정해진다

n비트 정수는 2ⁿ가지 값을 나타낸다. 자바의 정수형은 모두 **부호 있는 2의 보수** 표현이라 절반은 음수, 절반은 0과 양수에 쓴다.

| 자료형 | 비트 | 범위 공식 | 범위 |
|---|---|---|---|
| `byte` | 8 | -2⁷ \~ 2⁷ - 1 | -128 \~ 127 |
| `short` | 16 | -2¹⁵ \~ 2¹⁵ - 1 | -32,768 \~ 32,767 |
| `int` | 32 | -2³¹ \~ 2³¹ - 1 | 약 ±21억 |
| `long` | 64 | -2⁶³ \~ 2⁶³ - 1 | 약 ±922경 |

- 음수가 양수보다 하나 더 많은 것은 0이 양수 쪽 자리를 하나 차지하기 때문이다.
- `char`는 16비트지만 부호가 없어 0 \~ 65535이다. 그래서 `char`와 `short`는 크기가 같아도 서로 자동 형변환되지 않는다.

### 실수형은 근사값이다

`float`, `double`은 IEEE 754 **부동소수점** 형식으로 `부호 × 가수 × 2^지수`를 저장한다. 0.1처럼 2진수로 끝나지 않는 소수는 가장 가까운 값으로 반올림되어 저장된다.

- `0.1 + 0.2`는 `0.30000000000000004`이다. 실수는 `==`로 비교하지 않고, 차이가 아주 작은지(`Math.abs(a - b) < 1e-9`)로 비교한다.
- 돈 계산처럼 정확해야 하면 정수(원 단위)나 `BigDecimal`을 쓴다.
- `float`는 유효 숫자 약 7자리, `double`은 약 15\~16자리이다. 특별한 이유가 없으면 `double`을 쓴다(실수 리터럴의 기본형도 `double`).

### 기본 자료형과 참조 자료형 비교

| 구분 | 기본 자료형 | 참조 자료형 |
|---|---|---|
| 종류 | 8개 (`boolean`, `char`, `byte`, `short`, `int`, `long`, `float`, `double`) | 클래스, 인터페이스, 배열 등 나머지 전부 |
| 변수에 저장되는 것 | **값 자체** | 객체의 **참조(주소)** |
| 이름 | 소문자로 시작 (`int`) | 대문자로 시작 (`String`, `Scanner`) |
| 필드의 기본값 | `0`, `0.0`, `false`, `'\u0000'` | `null` |
| `==` 비교 | 값이 같은가 | **같은 객체**인가 |
| 대입 `b = a` | 값을 복사 (서로 독립) | 참조를 복사 (같은 객체를 공유) |

- 참조형 변수에 `null`이 들어 있을 때 메소드를 부르면 `NullPointerException`이 난다.

---

## 연습문제

**01.** 다음 값을 저장할 때 가장 알맞은 기본 자료형을 쓰시오.

1. 학생 수
2. 키(cm, 소수점 포함)
3. 학점 `'A'`
4. 합격 여부
5. 지구에서 태양까지의 거리(m, 약 1500억)

<details><summary>풀이</summary>

1. `int`
2. `double`
3. `char`
4. `boolean`
5. `long` (`int`의 최대값은 약 21억이다. 리터럴에는 `L`을 붙인다: `150000000000L`)

</details>

**02.** 다음 중 변수 이름으로 쓸 수 **없는** 것을 모두 고르고 이유를 쓰시오.

`2nd`, `_count`, `$money`, `class`, `my-name`, `myName`, `한글변수`

<details><summary>풀이</summary>

- `2nd`: 숫자로 시작할 수 없다.
- `class`: 예약어이다.
- `my-name`: `-`는 쓸 수 없다(`_`, `$`만 가능).

`_count`, `$money`, `myName`, `한글변수`는 쓸 수 있다(한글도 문법상 가능하지만 권장하지 않는다).

</details>

**03.** 다음 코드를 컴파일하면 어떻게 되는지 쓰시오.

```java
int x;
System.out.println(x);
byte b = 128;
```

<details><summary>풀이</summary>

두 곳에서 컴파일 오류가 난다.

- `x`: 지역 변수는 자동으로 초기화되지 않는다. `variable x might not have been initialized`
- `b`: `byte`의 범위는 -128\~127이므로 128은 넣을 수 없다. `incompatible types: possible lossy conversion from int to byte`

</details>

**04.** `int n = 10;`과 `String s = new String("hi");`에서 각 변수에 실제로 저장되는 것을 비교하여 쓰시오.

<details><summary>풀이</summary>

`n`에는 값 `10` 자체가 저장된다(기본 자료형). `s`에는 힙에 만들어진 `String` 객체의 **참조(주소)** 가 저장된다(참조 자료형).

</details>

**05.** `char`와 `short`는 둘 다 2바이트이다. 두 자료형이 표현하는 값의 범위를 쓰시오.

<details><summary>풀이</summary>

`char`: 0\~65535 (부호 없는 유니코드 문자), `short`: -32768\~32767 (부호 있는 정수)

</details>

**06.** `short`의 범위를 비트 수를 이용해 구하고, `char`와 크기가 같은데도 `short s = 'A';`는 되지만 `char c = s;`는 컴파일 오류인 이유를 쓰시오.

<details><summary>풀이</summary>

`short`는 16비트 부호 있는 정수라 -2¹⁵ \~ 2¹⁵ - 1 = -32768 \~ 32767이다. `'A'`는 범위 안의 **상수**라 넣을 수 있지만, 변수 `s`는 음수일 수 있어 0 \~ 65535인 `char`에 안전하게 넣을 수 없으므로 강제 형변환이 필요하다(`char c = (char) s;`).

</details>

**07.** 다음 코드의 실행 결과를 쓰고, 실수를 비교하는 올바른 방법을 쓰시오.

```java
System.out.println(0.1 + 0.2);
System.out.println(0.1 + 0.2 == 0.3);
```

<details><summary>풀이</summary>

```text
0.30000000000000004
false
```

0.1과 0.2는 2진수로 정확히 나타낼 수 없어 근사값으로 저장된다. `Math.abs((0.1 + 0.2) - 0.3) < 1e-9`처럼 차이가 충분히 작은지로 비교한다.

</details>

**08.** 다음 변수 선언 중 컴파일 오류가 나는 것을 모두 고르시오.

1. `long a = 3000000000;`
2. `long b = 3000000000L;`
3. `int c = 2147483647;`
4. `float d = 1e10f;`
5. `boolean e = 0;`

<details><summary>풀이</summary>

1, 5 — 1은 `int` 범위를 넘는 정수 리터럴이라 `L`을 붙여야 한다. 5는 자바의 `boolean`이 `true` / `false`만 가질 수 있기 때문이다(C처럼 0을 거짓으로 쓰지 않는다).

</details>

**09.** 다음 코드의 실행 결과를 쓰시오.

```java
int a = 10;
int b = a;
b = 20;
int[] x = {10};
int[] y = x;
y[0] = 20;
System.out.println(a + " " + x[0]);
```

<details><summary>풀이</summary>

`10 20` — 기본형은 값이 복사되어 `a`와 `b`가 독립이고, 배열(참조형)은 참조가 복사되어 `x`와 `y`가 같은 배열을 공유한다.

</details>

**10.** 참조형 변수 `String s = null;`일 때 `s.length()`를 호출하면 어떻게 되는지 쓰시오.

<details><summary>풀이</summary>

`s`가 가리키는 객체가 없으므로 실행 중 `NullPointerException`이 난다.

</details>

---

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2-1. 변수와 자료형 1: 프로그램 구성 · 콘솔 입출력 · import](2-1-program-structure-console-io-import.md) · 다음: [2-3. 변수와 자료형 3: 리터럴 · 기호 상수 · 대입문 ▶](2-3-literals-symbolic-constants-assignment.md)
