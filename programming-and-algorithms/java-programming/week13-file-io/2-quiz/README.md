# 13주차 퀴즈

[🏠 13주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [13주차 실습 · files1 ▶](../3-practice/files1/README.md)

| 파일 | 내용 |
|---|---|
| [README (1 · 2번)](#1-빈-곳-채우기-a--o) | 1번 빈칸 채우기 (a) \~ (o): 바이트 · 문자 스트림, 인코딩, `FileReader` · `Scanner` · `PrintWriter`, 2번 O / X (⚠ `readChars()`는 없음) |
| [FileQuiz.java (3 \~ 5번)](#3--5-실행-결과-쓰기) | 3번 `OutputStreamWriter`의 기본 인코딩, 4번 `getEncoding()`은 `UTF8`(⚠ 하이픈 없음), 5번 `useDelimiter("\\s*또는\\s*")` |

13강 퀴즈는 **빈칸 채우기 · O/X · 실행 결과 쓰기**로, 강의 자료의 문장과 실습 코드가 그대로 나왔다. 시험도 같은 형태로 나올 가능성이 높으므로, 정답의 **이유**까지 함께 정리하였다.

---

## 1. 빈 곳 채우기 (a) \~ (o)

`13강 퀴즈` · 강의 노트 [13-1](../1-lecture/13-1-stream-byte-stream.md) \~ [13-4](../1-lecture/13-4-printwriter.md)

| | 문제 | 정답 |
|---|---|---|
| (a) | 바이트 스트림은 ( ), ( ) 추상 클래스를 상위 클래스로 두고 다양한 기능을 제공하는 하위 클래스를 제공 | `InputStream`, `OutputStream` |
| (b) | 문자 스트림은 ( ), ( ) 추상 클래스를 상위 클래스로 두고 다양한 기능을 제공하는 하위 클래스를 제공 | `Reader`, `Writer` |
| (c) | 255라는 정수형 값을 바이트 형태로 저장한다면 ( ) 바이트로 저장, 문자 형태로 저장한다면 ( ) 바이트로 저장 | 4, 3 (또는 6) |
| (d) | ( )은 바이트를 제외한 다른 자료형 데이터는 바이트 배열로 변환한 후 저장해야 하는 불편함이 있음 | `FileOutputStream` |
| (e) | `FileOutputStream`으로 출력하면 ( )으로 읽어야 함 | `FileInputStream` |
| (f) | 바이트 스트림 클래스의 하나인 ( )은 데이터를 바이트 배열로 변환 없이 메모리 형태 그대로 저장 가능 | `DataOutputStream` |
| (g) | `DataInputStream`, `DataOutputStream` 클래스는 객체 생성 시에 반드시 ( ) 객체나 ( ) 객체를 인수로 생성 | `InputStream`, `OutputStream` |
| (h) | 자바의 문자는 ( )로 표현되어 메모리 상에 ( ) 바이트로 표현 | 유니코드(Unicode), 2 |
| (i) | 문자 스트림 객체를 이용하여 데이터를 저장할 경우는 ( ) 방식에 따라 저장되는 값이 달라짐 | 인코딩 |
| (j) | `OutputStreamWriter` 객체 생성 시에 생성자의 첫 번째 인수로 ( ) 객체를 지정해 주어야 하며, 필요할 경우 두 번째 인수로 ( )을 지정 | `OutputStream`(`FileOutputStream`), 인코딩 방식(문자 집합) |
| (k) | `OutputStreamWriter` 객체의 기본 인코딩 방식은 플랫폼에 따라 다르지만 보통 ( ) 인코딩 방식임 | `MS949` |
| (l) | `OutputStreamWriter`를 이용하여 저장된 파일은 ( )를 이용하여 읽어야 함 | `InputStreamReader` |
| (m) | ( )와 ( )는 인코딩 방식이 기본 인코딩 방식으로 고정되어 있고, 객체 생성 시 Stream 객체를 지정할 필요 없이 파일명만 기술 | `FileReader`, `FileWriter` |
| (n) | 파일을 `Scanner` 객체를 통하여 읽고자 할 경우, ( ) 객체를 인수로 `Scanner` 객체를 생성하거나 ( ) 객체 대신 ( ) 객체를 사용하는 방법도 있음 | `FileReader`, `FileReader`, `File` |
| (o) | 문자 스트림 클래스 중 하나인 ( ) 클래스는 기본 자료형 데이터를 문자형 데이터로 바꾸지 않고 바로 출력할 수 있는 메소드를 제공 | `PrintWriter` |

### 풀이

- **(a) · (b)** `~Stream`으로 끝나면 바이트 스트림, `~Reader` · `~Writer`로 끝나면 문자 스트림이다.
  - 읽기: `InputStream` → `FileInputStream`, `DataInputStream` / `Reader` → `InputStreamReader`, `FileReader`
  - 쓰기: `OutputStream` → `FileOutputStream`, `DataOutputStream` / `Writer` → `OutputStreamWriter`, `FileWriter`, `PrintWriter`
- **(c)** `int`는 값과 상관없이 4바이트이고, 메모리 모양 그대로 저장하면 `0x000000FF`의 **4바이트**이다. 문자로 저장하면 `'2'`, `'5'`, `'5'` 세 글자이다. MS949 · UTF-8에서 숫자는 1바이트라 **3바이트**, 자바 메모리의 유니코드(UTF-16) 기준으로는 2바이트씩 **6바이트**이다. 강의 자료의 예는 6바이트(`0x0032 0x0035 0x0035`)였다.
- **(d)** `FileOutputStream`은 저수준 스트림이라 `byte`나 `byte[]`만 저장한다. 문자열은 `"Hello".getBytes()`처럼 직접 바이트 배열로 바꿔야 한다.
- **(e)** 출력 스트림과 입력 스트림은 짝이 맞아야 한다. 이진 형태로 저장했으면 이진 형태로 읽는다.
- **(f)** `DataOutputStream`은 (d)의 불편을 해결한 **보조(고수준) 스트림**이다. `writeInt()`, `writeDouble()`, `writeBoolean()`, `writeChar()` 등으로 기본형을 그대로 저장한다.
- **(g)** 데이터를 실제로 파일에 쓰고 읽는 것은 저수준 스트림이므로, 보조 스트림은 생성자 인수로 저수준 스트림을 받아 감싼다. 파일 입출력에서는 `FileInputStream`, `FileOutputStream`을 넘긴다.
  ```java
  DataInputStream dis = new DataInputStream(new FileInputStream("a.dat"));
  DataOutputStream dos = new DataOutputStream(new FileOutputStream("a.dat"));
  ```
- **(h)** 자바의 `char`는 전 세계 문자를 표현하는 유니코드(UTF-16)이며 항상 2바이트이다.
- **(i)** 같은 `'가'`라도 MS949로 인코딩하면 2바이트(`B0 A1`), UTF-8이면 3바이트(`EA B0 80`)로 저장된다.
- **(j)** `OutputStreamWriter`는 문자 → 인코딩된 바이트로 바꾸는 보조 스트림이다. `new OutputStreamWriter(new FileOutputStream("a.txt"), "UTF-8")`
- **(k)** 두 번째 인수를 생략하면 플랫폼의 기본 인코딩이 쓰인다. 한국어 Windows(JDK 17 이하)에서는 `MS949`이다. 💡 JDK 18부터는 기본이 UTF-8이다.
- **(l)** 같은 인코딩을 지정한 `InputStreamReader`로 읽어야 글자가 깨지지 않는다.
- **(m)** `new OutputStreamWriter(new FileOutputStream("a.txt"))`를 줄여 쓴 간편 클래스이다. `new FileWriter("a.txt")`, `new FileReader("a.txt")`
- **(n)** `new Scanner(new FileReader("a.txt"))`, `new Scanner(new File("a.txt"))`. 강의 자료의 문장 그대로라 첫 두 칸이 모두 `FileReader`이다. `new Scanner(new FileInputStream("a.txt"))`도 된다.
- **(o)** `FileWriter`는 숫자를 직접 문자열로 바꿔야 하지만 `PrintWriter`는 `pw.println(255)`, `pw.println(3.14)`처럼 바로 쓴다.

### 함께 기억할 것

- `FileOutputStream.write(int b)`는 `int`의 **맨 끝 1바이트**(0\~255)만 저장한다. `int` 4바이트를 모두 저장하려면 `DataOutputStream.writeInt()`를 쓴다.
- `DataOutputStream`으로 쓴 파일은 반드시 **같은 순서 · 같은 타입**으로 읽는다(`writeInt()` → `writeDouble()`로 썼으면 `readInt()` → `readDouble()`).
- 스트림은 버퍼에 모았다가 쓰는 경우가 많으므로 `close()`(또는 `flush()`)를 꼭 호출한다. `try (...)`로 열면 자동으로 닫힌다(try-with-resources).
- 파일 입출력 메소드는 대부분 checked 예외인 `IOException`을 던지므로 `try-catch`나 `throws IOException`이 필요하다([11-2](../../week11-exceptions/1-lecture/11-2-checked-unchecked-custom-exceptions.md#1-checked-예외)).
- 글자가 깨지는 이유는 **인코딩 ≠ 디코딩**이다. UTF-8로 저장한 `"안녕"`(6바이트)을 MS949로 읽으면 2바이트씩 3글자로 잘못 해석한다.

---

## 2. O 또는 X

`13강 퀴즈` · 강의 노트 [13-1 §5](../1-lecture/13-1-stream-byte-stream.md#5-datainputstream--dataoutputstream)

| | 문제 | 정답 |
|---|---|---|
| (a) | `OutputStream` 객체는 데이터를 문자 형태로 저장 | **X** |
| (b) | `DataOutputStream`은 여러 문자들을 출력할 수 있는 `writeChars` 메소드를 제공 | **O** |
| (c) | `DataInputStream`은 여러 문자들을 읽을 수 있는 `readChars` 메소드를 제공하지 않음 | **O** |

- **(a)** `OutputStream`은 **바이트 스트림**의 최상위 추상 클래스라 데이터를 **바이트 형태**(이진 데이터)로 저장한다. 문자 형태로 저장하는 것은 `Writer`이다.
- **(b)** `writeChar(int v)`는 한 글자, `writeChars(String s)`는 문자열의 각 글자를 2바이트씩 차례로 저장한다. `writeChars("ABC")`는 6바이트이다.
- **(c)** `readChar()`만 있고 `readChars()`는 **없다**(그래서 "제공하지 않음"이 맞는 말이다). `writeChars()`는 문자열의 길이나 끝 표시를 저장하지 않아서, 읽을 때 어디까지가 한 문자열인지 알 수 없기 때문이다.
  - 글자 수를 알면 `readChar()`를 그 횟수만큼 반복하거나, `available() > 0`인 동안 반복한다([13-1 실습](../1-lecture/13-1-stream-byte-stream.md#6-실습-datainputstream과-dataoutputstream)).
  - 문자열을 편하게 주고받으려면 길이 정보까지 저장하는 `writeUTF()` / `readUTF()`를 쓴다.

| 출력 (`DataOutputStream`) | 입력 (`DataInputStream`) | 특징 |
|---|---|---|
| `writeChar(int v)` | `readChar()` | 문자 1개(2바이트) |
| `writeChars(String s)` | ❌ `readChars()` 없음 | 각 글자를 2바이트씩, 길이 정보 없음 → `readChar()` 반복 |
| `writeUTF(String s)` | `readUTF()` | 맨 앞에 길이 2바이트 + UTF-8. 문자열 입출력에 가장 많이 쓴다 |

---

## 3 \~ 5. 실행 결과 쓰기

`13강 퀴즈` · 📄 [`FileQuiz.java`](FileQuiz.java)

**3.** 다음 코드의 실행 결과는?

```java
FileOutputStream fout = new FileOutputStream("c:\\Temp\\hangul.txt");
OutputStreamWriter out = new OutputStreamWriter(fout);
System.out.println("인코딩 문자 집합은 " + out.getEncoding());
```

**4.** 다음 코드의 실행 결과는?

```java
FileInputStream fin = new FileInputStream("c:\\Temp\\hangul.txt");
InputStreamReader in = new InputStreamReader(fin, "UTF-8");
System.out.println("디코딩 문자 집합은 " + in.getEncoding());
```

**5.** 다음 코드의 실행 결과는?

```java
String input = "1 또는 2 또는 red 또는 blue";
Scanner s = new Scanner(input);
s.useDelimiter("\\s*또는\\s*");
System.out.println(s.nextInt());
System.out.println(s.nextInt());
System.out.println(s.next());
System.out.println(s.next());
```

### 정답

| 문제 | 정답 (수업 환경) |
|---|---|
| 3 | `인코딩 문자 집합은 MS949` |
| 4 | `디코딩 문자 집합은 UTF8` |
| 5 | `1` / `2` / `red` / `blue` (한 줄에 하나씩) |

- **3번**: 두 번째 인수(인코딩)를 생략했으므로 플랫폼의 기본 인코딩이 쓰인다. 수업 환경(한국어 Windows)은 `MS949`이다.
  - 💡 JDK 18부터는 기본 인코딩이 UTF-8이어서 JDK 25로 실행하면 `인코딩 문자 집합은 UTF8`이 나온다(아래 실행 결과).
- **4번**: `"UTF-8"`을 지정했지만 `getEncoding()`은 **`UTF8`**(하이픈 없음)을 돌려준다. 자바 초기부터 쓰던 옛 이름(historical name)을 돌려주도록 만들어졌기 때문이다. `"MS949"`를 지정하면 `MS949`, `"US-ASCII"`를 지정하면 `ASCII`가 나온다.
  - 손으로 쓰는 퀴즈에서는 `UTF-8`도 정답 처리될 수 있지만, 실제 실행 결과는 `UTF8`이다.
  - 3번처럼 MS949로 저장한 파일을 4번처럼 UTF-8로 읽으면 인코딩과 디코딩이 달라 한글이 깨진다.
- **5번**: `\\s*`는 "공백 문자(`\s`)가 0개 이상(`*`)"이다. 자바 문자열 안에서는 `\`를 두 번 쓴다. 따라서 구분자는 "앞뒤에 공백이 붙은 `또는` 전체"이고, 토큰 `1`, `2`, `red`, `blue`가 남는다([13-5](../1-lecture/13-5-tokenizing.md#4-실습-usedelimiter-메소드를-이용한-토큰-분리)).
  - `useDelimiter("또는")`만 쓰면 토큰이 `"1 "`처럼 공백이 붙은 채로 잘려 `nextInt()`에서 `InputMismatchException`이 난다.

<!-- code: FileQuiz.java -->
```java
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Scanner;

public class FileQuiz {
    public static void main(String[] args) throws IOException {
        System.out.println("===== 3 =====");
        q3();
        System.out.println("===== 4 =====");
        q4();
        System.out.println("===== 5 =====");
        q5();
    }

    // 3. OutputStreamWriter 의 기본 인코딩
    static void q3() throws IOException {
        FileOutputStream fout = new FileOutputStream("hangul.out");    // 문제: "c:\Temp\hangul.txt"
        OutputStreamWriter out = new OutputStreamWriter(fout);          // 인코딩 생략 → 기본 인코딩
        System.out.println("인코딩 문자 집합은 " + out.getEncoding());
        out.close();
    }

    // 4. InputStreamReader 에 "UTF-8" 을 지정
    static void q4() throws IOException {
        FileInputStream fin = new FileInputStream("hangul.out");
        InputStreamReader in = new InputStreamReader(fin, "UTF-8");
        System.out.println("디코딩 문자 집합은 " + in.getEncoding());  // "UTF-8" 이 아니라 "UTF8"
        in.close();
    }

    // 5. useDelimiter 로 토큰 분리
    static void q5() {
        String input = "1 또는 2 또는 red 또는 blue";
        Scanner s = new Scanner(input);
        s.useDelimiter("\\s*또는\\s*");
        System.out.println(s.nextInt());
        System.out.println(s.nextInt());
        System.out.println(s.next());
        System.out.println(s.next());
        s.close();
    }
}
```
<!-- /code -->

**실행 결과** (JDK 25)

```text
===== 3 =====
인코딩 문자 집합은 UTF8
===== 4 =====
디코딩 문자 집합은 UTF8
===== 5 =====
1
2
red
blue
```

---

[🏠 13주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [13주차 실습 · files1 ▶](../3-practice/files1/README.md)
