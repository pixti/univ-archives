# 1-1. 자바 기초 문법 · 제어문 · 배열 · 예외 · I/O 스트림

[🏠 1주차 학습 가이드](README.md) · **[📖 1-1](1-1-java-fundamentals.md)** · [1-2](1-2-oop-classes-and-interfaces.md) · [1-3](1-3-tens-digit.md)

[◀ 1주차 학습 가이드](README.md) · 다음: [1-2. 객체지향 프로그래밍(OOP) · 클래스 · 상속 · 인터페이스 ▶](1-2-oop-classes-and-interfaces.md)

---

## 1. Java 플랫폼과 첫 프로그램

- **바이트코드와 JVM**: 자바 소스 코드(`Test.java`)는 컴파일러(`javac`)에 의해 기계 독립적인 중간 표현인 **바이트코드(`Test.class`)**로 변환되고, 각 운영체제(Windows · macOS · Linux)에 설치된 **JVM(Java Virtual Machine)**이 이를 해석·실행한다.
  - **장점**: 한 번 작성해 컴파일하면 어떤 OS에서도 실행된다(Write Once, Run Anywhere).
  - **트레이드오프**: 네이티브 기계어를 직접 실행하는 C/C++에 비해 JVM 계층을 거치므로 상대적으로 실행 속도가 느릴 수 있다 *(현대 JVM은 JIT 컴파일러로 격차를 크게 줄였다)*.
- **첫 프로그램 구조 (`HelloWorld.java`)**:

```java
/**
 * Hello World Application (Javadoc 문서 주석)
 */
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello World!"); // 단일 행 주석
    }
}
```

---

## 2. 8가지 기본 타입 · 변수 · 리터럴 · 상수

### ① 8가지 기본 타입 (Primitive Data Types)

| 분류 | 타입 | 크기 | 표현 범위 · 특징 | 리터럴 접미사 / 예시 |
|---|---|---|---|---|
| **정수형** | `byte` | 1 byte (8 bit) | $-128 \sim 127$ | `byte b = 100;` |
| **정수형** | `short` | 2 byte (16 bit) | $-32,768 \sim 32,767$ | `short s = 7;` |
| **정수형** | `int` | 4 byte (32 bit) | 약 $-21\text{억} \sim +21\text{억}$ (기본 정수형) | `34`, `0x3ef`(16진), `0772`(8진) |
| **정수형** | `long` | 8 byte (64 bit) | 약 $\pm 9.22 \times 10^{18}$ | **`L`** 접미사 필수: `240395922L` |
| **실수형** | `float` | 4 byte (32 bit) | 단정밀도(약 7자리) | **`F`/`f`** 접미사 필수: `6.28F` |
| **실수형** | `double` | 8 byte (64 bit) | 배정밀도(약 15~16자리, **기본 실수형**) | `6.28` |
| **문자형** | `char` | 2 byte (16 bit) | 유니코드(UTF-16) 단일 문자 | `'a'`, `'\n'`, `'\u2122'`(™) |
| **논리형** | `boolean` | 1 bit (JVM 1B) | 오직 `true` / `false` (0/1 변환 불가) | `boolean ready = true;` |

### ② 상수 (`final`)

- 변수 선언 앞에 **`final`**을 붙이면 한 번 초기화한 뒤 값을 바꿀 수 없는 상수가 된다(초기값 지정 필수).
- 예: `final double PI = 3.1415;`, `final int MAX_SIZE = 100;` *(자료구조·자바 관습상 상수는 `UPPER_SNAKE_CASE`를 권장한다)*.

---

## 3. 연산자와 형변환

### ① 산술 · 복합 대입 · 증감 연산자

- **산술**: `+`, `-`, `*`, `/` (정수끼리는 소수점 버림), `%` (나머지).
- **복합 대입 (Shorthand)**: `x += 5;` (`x = x + 5`), `x *= 2;` (`x = x * 2`).
- **전위(`++y`) vs 후위(`x++`)**:

```java
int x = 12, y = 12;
System.out.println(x++); // 12 출력 후 13으로 증가
System.out.println(x);   // 13
System.out.println(++y); // 13으로 먼저 증가 후 13 출력
System.out.println(y);   // 13
```

### ② 관계 · 논리 연산자

- **관계**: `==`, `!=`, `<`, `>`, `<=`, `>=` — **항상 `boolean` 값을 반환**한다.
- **논리**: `&&` (AND), `||` (OR), `!` (NOT) — 피연산자와 반환값 모두 **`boolean`만 허용**한다.

### ③ ★ 비트 연산자 (`&`, `|`, `~`, `<<`, `>>`, `>>>`)

- **중요 규칙**: `byte`, `short`, `char` 피연산자는 비트 연산 전에 **자동으로 `int`(32비트)로 승격(Promotion)**되며 결과도 `int`이다.
  - 예: `short s = 7;` (`0000...0000_0111`) → `~s`는 32비트 전체가 반전된 `1111...1111_1000` (`-8`)이 된다.
- **부호 확장 시프트(`>>`) vs 0 확장 시프트(`>>>`)**:
  - 양수 `x = 9`: `x >> 3`과 `x >>> 3` 모두 `1`로 동일하다.
  - **음수 `x = -9`** (`1111...1111_0111`):
    - `x >> 3` (산술 시프트): 왼쪽 빈자리를 **부호 비트 `1`**로 채움 → `1111...1111_1110` (`-2`)
    - `x >>> 3` (논리 시프트): 왼쪽 빈자리를 **무조건 `0`**으로 채움 → `0001_1111...1111_1110` (거대한 양수!)

### ④ ★ 문자열 연결 (`+`)과 비교 주의사항

- `+` 연산은 왼쪽에서 오른쪽으로 평가되며, **문자열을 만나는 순간 뒤의 숫자도 문자열로 자동 변환**된다.
  - `10 + 20 + "점"` → `"30점"` (숫자 덧셈 먼저 수행 후 문자열 결합)
  - `"점수: " + 10 + 20` → `"점수: 1020"` (문자열이 먼저라 `10`과 `20`이 차례로 이어 붙음)
- ⚠ **주의**: 문자열의 내용 비교에 `==`, `!=`를 사용하면 안 되고 반드시 **`s1.equals(s2)`**를 사용해야 한다.

### ⑤ 형변환 (Casting)

- **자동 형변환 (Widening)**: 데이터 손실 위험이 없는 넓은 타입으로의 변환은 자동 수행된다 (`char → int → long → float → double`).
  - 예: `int a = 'x';`, `long b = 34;`, `float c = 1002;`, `double d = 3.45F;`
- **강제 형변환 (Narrowing)**: 손실 가능성이 있는 좁은 타입으로 변환할 때는 캐스트 연산자를 명시해야 한다.
  - 예: `int b = (int) a;`, `float f = (float) d;`

---

## 4. 제어 구조 (Control Structures)

- C 언어와 문법은 거의 같지만, **`if`, `while`, `for`의 조건식은 반드시 `boolean`이어야 한다** (`if (1)` ❌).
- **`break` vs `continue`**: `continue`는 현재 반복의 남은 본문을 건너뛰고 다음 반복으로 이동하며, `break`는 가장 가까운 반복문 또는 `switch`문을 즉시 탈출한다.
  - 교안 예제(`BreakContinue`): `0..9`에서 홀수는 `continue`, `counter == 8`이면 `break` → 출력: `0 2 4 6 done.`
- **`switch` 문과 Fall-through**:
  - `case 1: case 3: case 5: case 7: case 8: case 10: case 12: days += 31; break;`처럼 여러 `case`가 같은 동작을 공유할 때 `break` 생략을 의도적으로 활용할 수 있다(윤년 `leapYear = true`일 때 1~12월 합계 = `366`).

---

## 5. 배열 기초 (Arrays)

- **선언과 생성**: 선언 시에는 크기를 적지 않는다 (`int[] a;`).
  - 초기화 리스트: `int[] a = {13, 56, 2034, 4, 55};` (크기 5 자동 추론)
  - `new` 동적 할당: `double[] d = new double[i + j];` (실행 시점 표현식으로 크기 결정 가능)
- **자동 기본값 초기화**: 숫자형 `0` / `0.0`, 문자형 `'\0'`, 논리형 `false`, 참조형 `null`.
- **인덱스와 길이**: `0`부터 `a.length - 1`까지 접근하며, `a.length`는 메소드가 아닌 **배열의 길이 필드**이다.

---

## 6. 명령어줄 인자와 ★ 파라미터(Parameter) vs 아규먼트(Argument)

`public static void main(String[] args)`는 프로그램 실행 시 터미널 명령어줄에서 전달한 인자들을 문자열 배열로 받는다. 메소드에 데이터를 전달하는 두 용어의 차이는 시험 단골 주제이다.

| 구분 | 파라미터 (Parameter, 매개변수) | 아규먼트 (Argument, 전달인자) |
|---|---|---|
| **위치** | 메소드 **선언부 (Definition)** | 메소드 **호출부 (Invocation)** |
| **성격** | 값을 받을 변수의 이름 (Placeholder) | 실제로 넘기는 데이터 값 (Value) |
| **결정 시점** | 컴파일 타임 (설계 시점) | 런타임 (실행 시점) |
| **예시** | `int add(int x, int y)`의 **`x, y`** | `add(10, 20)`의 **`10, 20`** |

---

## 7. 예외 처리 (Exceptions)

- 런타임 오류가 처리되지 않으면 프로그램은 즉시 중단된다 (예: `"Hello".charAt(10)` → `StringIndexOutOfBoundsException`).
- **`try - catch` 블록**으로 예외를 포착하면 프로그램 중단을 막고 복구할 수 있다.
  - 범용 `catch (Exception e)`보다 구체적인 `catch (StringIndexOutOfBoundsException e)`를 지정하면 오류 원인을 정밀하게 처리할 수 있다.
  - 예외 객체에 `e.toString()` 메시지를 보내 예외 클래스명과 상세 원인을 출력할 수 있다.
- **Checked vs Unchecked**: 파일 입출력(`IOException`)처럼 컴파일러가 `try-catch` 또는 `throws`를 **강제(compulsory)**하는 예외(Checked Exception)와 `StringIndexOutOfBoundsException` · `ArithmeticException` 같은 실행 예외(Unchecked Exception)가 존재한다.

---

## 8. 자바 입출력 (Input / Output Streams)

### ① 스트림(Stream)의 핵심 개념

- 파일, 키보드, 메모리, 네트워크 등 **대상과 무관하게 동일한 추상화(스트림)**로 입출력을 처리한다.
- **일방향성**: 입력 스트림(Data Source)과 출력 스트림(Data Sink)은 단방향 통로이다(빨대 비유).
- **연속성**: 데이터가 끊기지 않고 순서대로 흐른다.

### ② 바이트 스트림 vs 문자 스트림 & Non-buffered vs Buffered

| 비교 축 | 구분 | 특징 및 주요 클래스 |
|---|---|---|
| **처리 단위** | **바이트 스트림 (Byte Stream)** | 8비트(1바이트) 단위. 이미지·오디오·동영상 등 **이진(Binary) 데이터** 처리 (`InputStream`/`OutputStream`, `FileInputStream`/`FileOutputStream`) |
| **처리 단위** | **문자 스트림 (Character Stream)** | 16비트(2바이트) 유니코드 단위. `.txt`/`.csv` 등 **텍스트 데이터**에 최적화, 인코딩(UTF-8 등) 자동 변환 (`Reader`/`Writer`, `FileReader`/`FileWriter`) |
| **버퍼링** | **Non-buffered (기본)** | 읽고 쓸 때마다 OS 시스템 콜 호출 → 디스크/네트워크 직접 접근으로 속도 저하 |
| **버퍼링** | **Buffered (보조 스트림)** | 메모리 내 임시 버퍼에 모아 한 번에 처리 → 시스템 콜 대폭 감소 (`BufferedInputStream`/`BufferedOutputStream`, `BufferedReader`/`BufferedWriter`) |

### ③ 교안 주요 I/O 패턴 5종 요약

1. **표준 입력 (`Scanner`)**: `Scanner sc = new Scanner(System.in); while (sc.hasNextInt()) sum += sc.nextInt();` (EOF `Ctrl+D`/`Ctrl+Z`까지 합산).
2. **바이트 파일 입출력**: `FileOutputStream.write(int)` / `write(byte[], 0, len)` 및 `FileInputStream.read()` (`-1` 반환 시 파일 끝 EOF).
3. **버퍼 바이트 스트림**: `new BufferedOutputStream(new FileOutputStream("file1.data"))`처럼 데코레이터(Decorator) 패턴으로 감싸 성능 향상.
4. **기본 자료형 직렬화 (`DataOutputStream` / `DataInputStream`)**: `writeInt`/`readInt`, `writeDouble`/`readDouble`, `writeBoolean`/`readBoolean`으로 자바 기본형 크기를 보존해 저장·복원한다.
   - ⚠ **교안 오타 주의 (`01.java_intro1.pdf` 58쪽 `ReadData`)**: 교안 코드에서 변수 선언이 `FileOutputStream f; BufferedOutputStream bf; DataOutputStream ds;`로 되어 있으나 `new FileInputStream(...)`을 대입하므로 실제로는 **`FileInputStream`, `BufferedInputStream`, `DataInputStream`**으로 선언해야 컴파일된다.
5. **버퍼 문자 스트림 & 표준 입력**:
   - 쓰기: `BufferedWriter`의 `write(String, off, len)`과 OS 독립 줄바꿈 `newLine()`.
   - 읽기: `BufferedReader`의 `readLine()` (`null` 반환 시 EOF).
   - 키보드 줄 단위 입력: `new BufferedReader(new InputStreamReader(System.in))` (바이트 스트림 `System.in`을 문자 스트림으로 변환하는 브리지 `InputStreamReader` 활용!).

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [2-2. 변수와 자료형](../../java-programming/week02-basics/1-lecture/2-2-variables-and-data-types.md) · [2-3. 리터럴·상수·대입](../../java-programming/week02-basics/1-lecture/2-3-literals-symbolic-constants-assignment.md) · [2-4. 형변환](../../java-programming/week02-basics/1-lecture/2-4-assignment-practice-type-casting-user-defined-types.md) · [2-6. 비트·관계 연산자](../../java-programming/week02-basics/1-lecture/2-6-bitwise-relational-operators.md) · [3-3. switch 문](../../java-programming/week03-conditionals/1-lecture/3-3-if-practice-switch-statement.md)
- **자료구조**: [1-4. 자료구조를 위한 자바 복습](../../data-structures/week01-intro/1-4-java-review.md) — `final` 상수, 배열 참조 구조, 예외 처리 원칙과 직결된다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>System.out.println("합계: " + 10 + 20);</code>과 <code>System.out.println(10 + 20 + "합계");</code>의 출력 결과를 각각 쓰시오.</summary>

- **정답**: 첫 번째는 `합계: 1020`, 두 번째는 `30합계`이다.
- **해설**: `+` 연산자는 좌결합(왼쪽 → 오른쪽)으로 평가된다. 첫 번째 식은 `"합계: " + 10`이 먼저 문자열 `"합계: 10"`이 되어 뒤의 `20`도 문자열 결합된다. 두 번째 식은 `10 + 20`이 정수 덧셈 `30`으로 먼저 계산된 뒤 `"합계"`와 결합된다.

</details>

<details>
<summary><strong>Q2.</strong> <code>FileInputStream</code>을 단독으로 쓸 때보다 <code>BufferedInputStream</code>으로 감싸서 쓸 때 성능이 크게 좋아지는 이유는 무엇인가?</summary>

- **정답**: OS 시스템 콜(디스크/I/O 직접 접근) 횟수를 획기적으로 줄이기 때문이다.
- **해설**: Non-buffered 스트림은 1바이트를 읽을 때마다 커널 모드로 전환해 디스크 I/O를 요청하지만, `BufferedInputStream`은 메모리 버퍼(기본 8KB)에 한 번에 큰 덩어리를 읽어 두고 메모리에서 바이트를 꺼내 주므로 오버헤드가 크게 줄어든다.

</details>

---

[🏠 1주차 학습 가이드](README.md) · **[📖 1-1](1-1-java-fundamentals.md)** · [1-2](1-2-oop-classes-and-interfaces.md) · [1-3](1-3-tens-digit.md)

[◀ 1주차 학습 가이드](README.md) · 다음: [1-2. 객체지향 프로그래밍(OOP) · 클래스 · 상속 · 인터페이스 ▶](1-2-oop-classes-and-interfaces.md)
