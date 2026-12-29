# 2주차 실습 · variables

[🏠 2주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/2-1-program-structure-console-io-import.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../README.md)** · [📮 과제](../../4-assignment/README.md)

[◀ 2주차 실습 · expressions](../expressions/README.md) · 다음: [2주차 과제 ▶](../../4-assignment/README.md)

| 파일 | 내용 |
|---|---|
| [Literal.java](#리터럴-지역-변수-초기화-scanner) | 리터럴, 지역 변수 초기화, Scanner, import |
| [PersonInfo.java](#이름-나이-키-몸무게-입력-및-출력-printf) | 이름, 나이, 키, 몸무게 입력 및 출력 (`printf`) |

---

## 리터럴, 지역 변수 초기화, Scanner

`2강 실습` · 📄 [`Literal.java`](Literal.java)

<!-- code: Literal.java -->
```java
import java.util.Scanner; // import 하지 않으면 자바는 Scanner 클래스 정의가 안 되어 있어 사용 불가능

public class Literal {
    public static void main(String[] args) {
        // int x;  ← 초기화되지 않으면 에러
        //          (프로그래밍응용 시간에 배웠던 인스턴스 변수와 달리, 이건 지역 변수의 경우)
        int x = 0;
        System.out.print(x);

        // float f = 12.3;  ← float 변수에 대입 시 숫자에 f 를 명시해야 함.
        //                    12.3 은 double 이고 12.3f 가 float
        float f = 12.3f;
        System.out.print(f);

        // Scanner sc = new Scanner();  ← System.in 을 넣지 않으면 에러
        // 1바이트씩 읽어들이는 로우 레벨(Low-level) 스트림인 System.in 을 매개변수로 받아서,
        // 개발자가 쉽게 다룰 수 있도록 변환해 주는 하이 레벨(High-level) 클래스가 바로 Scanner
        Scanner sc = new Scanner(System.in);

        // double db = sc.next();  ← sc.next() 는 String, sc.nextDouble() 이 double
        double db = sc.nextDouble();

        // Scanner sc = new Scanner(System.in);  ← 스캐너는 프로그램에서 한 번만 생성하는 것이 좋음
        //                                          (같은 이름으로 다시 선언하면 중복 선언 에러이기도 함)
        String s = sc.next();

        sc.close(); // 다 쓰고 자원 낭비를 막기 위해 스캐너를 닫는 것이 좋음

        // (추가) 입력값 확인용
        // System.out.println();
        // System.out.println("db = " + db + ", s = " + s);
    }
}
```
<!-- /code -->

**실행 예 (입력: 12.5 hello)**

```text
012.3
```

- 원래 실습 코드는 입력받은 `db`, `s`를 출력하지 않는다. 확인용 출력은 코드에 주석으로 덧붙였다.

### 1. 블록과 들여쓰기: 자바와 파이썬의 구조 차이

| 언어 | 명령어의 레벨(Scope) 구분 | 들여쓰기 |
|---|---|---|
| 파이썬 | 들여쓰기 (`aaa`, `bbb`, `(탭)ccc`, `(탭)ddd`처럼) | 매우 엄격한 문법이다. |
| 자바 | 중괄호 `{ }` | 문법적으로 강제되지 않는다. 오직 개발자 사이의 가독성을 위해서만 쓴다. |

### 2. 변수 초기화와 리터럴

- **지역 변수의 초기화:** 메소드(예: main) 안에서 선언한 지역 변수(예: `int x;`)는 자동으로 초기화되지 않는다. 사용하기 전에 반드시 값을 할당해야 에러가 나지 않는다. 프로그래밍응용 과목에서 배운 인스턴스 변수는 예외적으로 자동 초기화된다.
- **실수형 리터럴 (float vs double):** 자바에서 소수점이 있는 숫자는 기본적으로 double로 인식한다(예: `12.3`). 그래서 float 변수에 대입할 때는 반드시 숫자 뒤에 `f`를 붙인다(예: `float f = 12.3f;`). `12.3`은 double, `12.3f`가 float이다.
- 자료형에 맞는 입력 메소드를 써야 한다. 문자열은 `sc.next()`, 실수는 `sc.nextDouble()`이다.

### 3. 입출력의 원리와 Scanner 클래스

- **출력:** `System.out.println()`을 쓴다. `System.out`은 `PrintStream` 객체이고, 여기에 저장된 내용을 출력하는 구조이다.
- **입력의 2단계 구조**

| 단계 | 객체 | 설명 |
|---|---|---|
| 로우 레벨(Low-level) | `System.in` | 타입은 `java.io.InputStream`이다. 콘솔 입력을 가장 원초적인 형태인 1바이트씩밖에 읽지 못해 직접 쓰기에는 매우 불편하다. |
| 하이 레벨(High-level) | `Scanner` | `System.in`이라는 로우 레벨 객체를 매개변수로 넘겨받아, 문자열·실수 등 여러 데이터를 편하게 읽을 수 있도록 변환해 준다. |

- 그래서 스캐너를 생성할 때 콘솔에서 읽어 들이는 로우 레벨 객체 `System.in`을 넘겨 주어야 한다.
- Scanner의 메소드를 호출해 입력을 읽어도, 최종적으로는 `System.in`을 사용해 로우 레벨에서 읽어 들인다.
- **자원 관리 규칙:** 스캐너는 프로그램 안에서 한 번만 생성(`new Scanner(System.in)`)하여 재사용하는 것이 좋다. 메모리와 자원 낭비를 막기 위해 다 쓴 뒤에는 `sc.close();`로 닫는다.

### 4. import 문의 역할

- 자바 컴파일러는 기본 패키지(`java.lang`) 밖의 클래스나 유틸리티의 위치를 스스로 알지 못한다.
- 이미 정의된 클래스라도 `import java.util.Scanner;`처럼 명시적으로 선언해야 컴파일러가 "이 클래스를 가져와서 쓴다"고 해석할 수 있다.

## 이름, 나이, 키, 몸무게 입력 및 출력 (printf)

`2강 실습` · 📄 [`PersonInfo.java`](PersonInfo.java)

**문제:** 이름, 나이, 키, 몸무게를 입력받아 한 줄로 출력하는 프로그램을 작성한다.

<!-- code: PersonInfo.java -->
```java
import java.util.Scanner;

public class PersonInfo {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("> 이름 : ");
        String name = sc.next();
        System.out.print("> 나이 : ");
        int age = sc.nextInt();
        System.out.print("> 키 : ");
        float height = sc.nextFloat();
        System.out.print("> 몸무게 : ");
        float weight = sc.nextFloat();
        sc.close();

        System.out.println(name + ", " + age + ", " + height + ", " + weight);

        // 교수님이 언급하신 지정자 printf 로 하는 방법
        // System.out.printf("%s, %d, %.1f, %.2f\n", name, age, height, weight);
        // %s 문자열 // %d 10진수 정수 int // %f 소수점 6자리, %.2f 하면 소수점 2자리 // \n 줄바꿈
    }
}
```
<!-- /code -->

**실행 예**

```text
> 이름 : 홍길동
> 나이 : 9999
> 키 : 170.3
> 몸무게 : 69.75
홍길동, 9999, 170.3, 69.75
```

### 서식 지정자를 쓰는 printf

수업에서 소개한 `printf`(서식 지정자)로 출력하는 방법은 다음과 같다.

```java
System.out.printf("%s, %d, %.1f, %.2f\n", name, age, height, weight);
```

| 서식 지정자 | 의미 |
|---|---|
| `%s` | 문자열(String) |
| `%d` | 10진 정수(int) |
| `%f` | 실수. 기본은 소수점 6자리이다. `%.1f`는 소수점 1자리, `%.2f`는 소수점 2자리이다. |
| `\n` | 줄바꿈. 한글 윈도우 폰트에서는 백슬래시 `\`가 원화 기호 `₩`로 보이지만 같은 문자이다. |

- `printf`는 `println`과 달리 자동 줄바꿈이 없으므로 `\n`(또는 `%n`)을 직접 넣어야 한다.

---

[🏠 2주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/2-1-program-structure-console-io-import.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../README.md)** · [📮 과제](../../4-assignment/README.md)

[◀ 2주차 실습 · expressions](../expressions/README.md) · 다음: [2주차 과제 ▶](../../4-assignment/README.md)
