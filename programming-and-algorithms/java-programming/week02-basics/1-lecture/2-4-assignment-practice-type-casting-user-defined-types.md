# 2-4. 변수와 자료형 4: 대입문 실습 · 자료형 변환 · 사용자 정의 자료형

[🏠 2주차 학습 가이드](../README.md) · [◀ 2-3. 변수와 자료형 3: 리터럴 · 기호 상수 · 대입문](2-3-literals-symbolic-constants-assignment.md) · 다음: [2-5. 수식 1: 수식 · 산술 연산자 ▶](2-5-expressions-arithmetic-operators.md)

> 관련 코드: [`code/SayHello.java`](code/SayHello.java), [`code/Assignment.java`](code/Assignment.java), [`4-assignment/variables/Test1.java`](../4-assignment/variables/Test1.java)

---

## 1. [실습] 사용자 이름을 입력받아 인사말 출력하기

1. 이클립스에서 **File → New → Java Project**를 선택한다. 프로젝트 이름은 `SayHelloTest`로 한다.
2. 프로젝트 탐색기(Project Explorer)에서 프로젝트를 우클릭하고 **New → Class**를 선택한다.
3. 클래스 이름(`SayHello`)을 입력하고, main 메소드를 자동으로 만드는 옵션을 체크한다.

```java
import java.util.Scanner;   // ← 이 줄이 없으면 컴파일 에러!

public class SayHello {
    public static void main(String[] args) {
        System.out.println("이름 입력 >> ");
        Scanner sc = new Scanner(System.in);
        String name = sc.next();
        sc.close();
        // + 기호로 긴 문자열 연결
        String helloMessage = "안녕하세요. " + name +
                " 님, 자바 세계에 오실 것을 축하드립니다.";
        System.out.println(helloMessage);
    }
}
```

- `import`를 쓰지 않으면 Scanner의 패키지를 알 수 없어 **컴파일 에러**가 난다(`Scanner cannot be resolved to a type`).
- 맨 윗줄에 `import java.util.Scanner;`를 추가하면 해결된다.
- 이클립스에서는 빨간 줄 위에 마우스를 올리면 해결 창이 뜬다. 맨 위의 해결책 **Import 'Scanner' (java.util)** 를 고르면 자동으로 추가된다.
  - 단축키 **Ctrl + Shift + O**로 필요한 import를 한 번에 정리할 수도 있다.
- 빨간 줄이 사라지면 **File → Save All**로 저장한 뒤 실행한다.
- 한글 메뉴에서는 빠른 수정 목록의 맨 위 항목이 **"'Scanner' (java.util) 가져오기"** 로 표시된다. 예제: [`3-practice/expressions/BoxVolume.java`](../3-practice/expressions/BoxVolume.java)

### 코드 설명

- `sc.next()`는 공백 전까지 한 단어만 읽는다. "홍 길동"처럼 띄어 쓰면 "홍"만 들어간다. 한 줄 전체를 받으려면 `sc.nextLine()`을 쓴다.
- 문자열이 길면 `+`로 이어 붙이면서 여러 줄에 나눠 쓸 수 있다. 줄을 바꿀 때는 `+`를 줄 끝에 둔다.

---

## 2. 자료형 변환 (Type Casting)

### 자동 형변환 (묵시적, Promotion)

- 대입할 때는 왼쪽 변수의 자료형과 오른쪽 값(변수)의 자료형이 일치해야 한다.
- 다만 **오른쪽 자료형이 왼쪽보다 작으면** 대입이 허용된다. 컴파일러가 작은 자료형의 값을 큰 자료형으로 **자동 변환**한다.

```java
int x;
x = 6;      // 자료형 일치, OK
x = 3.7;    // ✗ 자료형 불일치. 우측(double)이 더 크다
double d;
d = 3;      // OK. int 3 → double 3.0 자동 변환
```

### 강제 형변환 (명시적, Casting)

- 왼쪽 자료형이 오른쪽보다 작으면 정보가 손실될 수 있어 허용하지 않는다.
- 손실이 생겨도 저장하고 싶다면 `(자료형)`으로 **강제 형변환**한다.

```java
double d;
int x = 10;
d = x;              // OK
x = d;              // ✗ 자료형 불일치 오류
x = (int) 3.14;     // 강제 형변환. x 에 3 이 대입된다 (소수점 이하 버림)
```

### 자동 형변환이 일어나는 방향

```mermaid
flowchart LR
    byte --> short --> int
    char --> int
    int --> long --> float --> double
```

화살표 방향(작은 범위 → 큰 범위)으로는 **자동**으로 바뀌고, 반대 방향은 `(int)`처럼 **강제** 형변환이 필요하다.

- `long`(8 byte)이 `float`(4 byte)으로 자동 변환되는 이유는 float이 표현할 수 있는 **범위**가 더 크기 때문이다. 대신 정밀도는 손실될 수 있다.
- `byte`/`short`와 `char` 사이에는 자동 변환이 없다. `char`는 부호가 없기 때문이다.
- `int i = d;`처럼 double을 int에 넣으면 에러이므로 `(int) d`로 강제 형변환해야 한다.
- `'abc'`처럼 작은따옴표에 여러 글자를 넣을 수 없다. 문자열은 `"abc"`로 쓴다.
- 예제: [`4-assignment/variables/Test1.java`](../4-assignment/variables/Test1.java)

### 자동 형변환 예제

```java
public class Assignment {
    public static void main(String[] args) {
        char c = '한';
        System.out.println("문자 : " + c);
        int code = c;                       // 자동 형변환 (char → int)
        System.out.println("유니코드 : " + Integer.toHexString(code));
        int i = 0xd55d;
        char c2 = (char) i;                 // 강제 형변환 필요 (int → char)
        System.out.println("문자 : " + c2);
    }
}
```

```
== 결과 ==
문자 : 한
유니코드 : d55c
문자 : 핝
```

- `int code = c;`는 char(2 byte)를 int(4 byte)에 넣으므로 자동 형변환된다.
- `Integer.toHexString(code)`는 정수를 16진수 문자열로 바꾼다. `'한'`의 유니코드는 `d55c`이고, 그다음 코드 `d55d`는 `'핝'`이다.

> ⚠ **주의:** `char c2 = i;`는 컴파일 에러이다(`possible lossy conversion from int to char`). int(4 byte)를 char(2 byte)에 넣으면 값이 잘릴 수 있기 때문이다. 변수 `i`의 값이 char 범위 안이어도 마찬가지다. `char c2 = (char) i;`처럼 강제 형변환해야 한다.
> 반면 `char c3 = 0xd55d;`처럼 **상수**를 넣을 때는 값이 char 범위 안이면 형변환 없이 대입된다.

- 여기서 배운 것은 **기본형끼리**의 형변환이다. 같은 규칙이 뒤에서 다시 나온다.
  - 객체끼리의 형변환: 하위 클래스 → 상위 클래스는 **묵시적**, 상위 → 하위는 **명시적**이다([10-3 클래스 형변환](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#3-클래스-형변환-type-casting)). 범위가 좁은 쪽에서 넓은 쪽으로는 자동, 반대는 강제라는 이 절의 규칙과 같은 모양이다.
  - 기본형과 객체 사이의 변환: `int` ↔ `Integer`처럼 Wrapper 클래스로 감싸고 푸는 **박싱 · 언박싱**([10-3 Wrapper 클래스](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#6-wrapper-클래스))

---

## 3. 사용자 정의 자료형

- 자바에서는 필요할 때 자료형을 추가로 정의해서 쓸 수 있다. 이것이 **클래스**이다.
- 변수를 선언하면 객체가 생성되는 것이 아니다. 객체를 조작할 수 있는 값(**레퍼런스**)을 저장할 공간만 확보된다.
- 그래서 객체를 다루려면 레퍼런스 변수를 선언한 뒤 반드시 `new`로 **객체를 생성**해야 한다.

```java
클래스명 변수명 = new 클래스명(필요한 값들);   // 선언과 동시에 생성

클래스명 변수명;                              // 그냥 사용하면 오류 (객체가 없음)
변수명 = new 클래스명(필요한 값들);            // 선언 후 생성
```

```java
// 예시: 지금까지 쓴 Scanner 도 이 형태이다
Scanner sc = new Scanner(System.in);
```

---

## 연습문제

**01.** 다음 식의 값을 쓰시오.

1. `(int) 3.99`
2. `(int) -3.99`
3. `(double) 7 / 2`
4. `(double) (7 / 2)`
5. `(byte) 200`

<details><summary>풀이</summary>

1. `3` (소수점 아래를 버린다)
2. `-3` (0 쪽으로 버린다)
3. `3.5` (7을 먼저 `double`로 바꾼 뒤 나눈다)
4. `3.0` (정수 나눗셈 3을 `double`로 바꾼다)
5. `-56` (200 - 256. 맨 끝 1바이트만 남는다)

</details>

**02.** 다음 중 컴파일 오류가 나는 줄을 고르고, 오류가 없는 줄은 변수의 값을 쓰시오.

```java
int i = 3.5;
double d = 3;
long l = 100;
int j = 100L;
float f = 10;
```

<details><summary>풀이</summary>

- `int i = 3.5;` 오류 (`double` → `int`는 강제 형변환이 필요하다)
- `double d = 3;` → `3.0` (자동 형변환)
- `long l = 100;` → `100`
- `int j = 100L;` 오류 (`long` → `int`)
- `float f = 10;` → `10.0`

</details>

**03.** 다음 코드의 실행 결과를 쓰시오.

```java
char c = 'a';
System.out.println(c + 1);
System.out.println((char) (c + 1));
```

<details><summary>풀이</summary>

```text
98
b
```

`char + int`는 `int`로 계산된다(`'a'` = 97). 문자로 보려면 `(char)`로 다시 바꾼다.

</details>

**04.** 자동 형변환(promotion)이 일어나는 방향을 작은 자료형부터 순서대로 쓰시오.

<details><summary>풀이</summary>

`byte` → `short` → `int` → `long` → `float` → `double`, 그리고 `char` → `int`

`long`(8바이트)에서 `float`(4바이트)로도 자동 변환된다. `float`이 표현하는 범위가 더 넓기 때문이다(정밀도는 떨어질 수 있다).

</details>
