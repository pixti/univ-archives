# 13-1. 파일 1: 스트림과 바이트 스트림 클래스

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13주차 학습 가이드: 파일 입출력](../README.md) · 다음: [13-2. 파일 2: 문자 스트림과 버퍼 스트림 ▶](13-2-char-stream-buffer-stream.md)

> 관련 코드: [`code/FileInputStreamTest.java`](code/FileInputStreamTest.java), [`code/FileStreamTest.java`](code/FileStreamTest.java), [`code/DataStreamTest.java`](code/DataStreamTest.java)

**목차**

1. 스트림
2. 바이트 스트림과 문자 스트림
3. 바이트 스트림 클래스: FileInputStream · FileOutputStream
4. [실습] FileInputStream과 FileOutputStream
5. DataInputStream · DataOutputStream
6. [실습] DataInputStream과 DataOutputStream

---

## 1. 스트림

- **스트림**(stream)은 입출력 장치를, 데이터를 만들어 내거나(생성) 받아 가는(소모) **추상화된 객체**로 다루는 방식이다. 파일이든 키보드든 네트워크든 같은 방법(`read`, `write`)으로 읽고 쓴다.
- 파일은 디스크에 있고 프로그램은 메모리에서 실행된다. 그 사이에서 데이터가 물처럼 흘러가는 **한 방향 통로**가 스트림이다.
  - **입력 스트림**: 파일 → 프로그램 (`InputStream`, `Reader`)
  - **출력 스트림**: 프로그램 → 파일 (`OutputStream`, `Writer`)
  - 한 방향이므로, 읽기와 쓰기를 함께 하려면 스트림을 두 개 만든다.
- 입출력의 기본 단위는 **바이트**이다.
- 2주차에 쓴 `System.in`(키보드), `System.out`(화면)도 스트림이다([2-1 콘솔 입력](../../week02-basics/1-lecture/2-1-program-structure-console-io-import.md#3-콘솔-입력)). `System.in`은 `InputStream`, `System.out`은 `PrintStream`(`OutputStream`의 자식) 객체이다.

![입력 스트림과 출력 스트림](images/stream-concept.svg)

---

## 2. 바이트 스트림과 문자 스트림

스트림은 데이터를 **변환 없이 그대로** 넣는지, **문자로 바꿔서** 넣는지에 따라 두 가지로 나뉜다.

| 구분 | 바이트 스트림 | 문자 스트림 |
|---|---|---|
| 단위 | 바이트(8비트) | 문자(자바 `char`, 2바이트 유니코드) |
| 최상위 추상 클래스 | `InputStream`, `OutputStream` | `Reader`, `Writer` |
| 이름 | `~Stream`으로 끝난다 | `~Reader`, `~Writer`로 끝난다 |
| 저장 모양 | 메모리 모양 그대로(이진 파일) | 인코딩한 글자(텍스트 파일) |
| 메모장으로 열면 | 깨져 보인다 | 그대로 읽힌다 |

예를 들어 정수 `255`를 저장하면 다음과 같다.

- **바이트 스트림**: `int`는 4바이트이므로 `0x000000FF`(`00000000 00000000 00000000 11111111`) **4바이트**가 그대로 저장된다.
- **문자 스트림**: `'2'`, `'5'`, `'5'` 세 글자로 저장된다. 숫자 한 글자가 1바이트인 인코딩(MS949, UTF-8)이면 **3바이트**, 자바 메모리의 유니코드(UTF-16) 그대로이면 `0x0032 0x0035 0x0035` **6바이트**이다.

![int 255를 바이트 스트림과 문자 스트림으로 저장할 때](images/byte-vs-char.svg)

바이트 스트림은 `InputStream`, `OutputStream` 추상 클래스를 상위 클래스로 두고, 문자 스트림은 `Reader`, `Writer` 추상 클래스를 상위 클래스로 두어 다양한 기능의 하위 클래스를 제공한다. 추상 클래스이므로 `new InputStream()`처럼 직접 만들 수는 없고, 하위 클래스 객체를 만들어 부모 타입 변수에 담아 쓸 수 있다([10-2 추상 클래스](../../week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md)).

![바이트 스트림과 문자 스트림 클래스 계층](images/stream-hierarchy.svg)

★ `~Stream`은 바이트 스트림, `~Reader` · `~Writer`는 문자 스트림이다.

---

## 3. 바이트 스트림 클래스: FileInputStream · FileOutputStream

- `java.io` 패키지에 포함되어 있다. 그래서 `import java.io.*;`가 필요하다.
- 대표적으로 `FileInputStream` / `FileOutputStream`이 있다.
- 바이트나 바이트 배열을 **메모리 형태 그대로** 입출력한다.
- 바이트를 제외한 자료형 데이터(`int`, `double`, `String` 등)는 **바이트 배열로 변환한 후 저장**해야 하는 불편함이 있다. 이 불편을 `DataInputStream` / `DataOutputStream`이 해결한다(5절).

| 메소드 | 의미 |
|---|---|
| `int read()` | 1바이트를 읽어 0\~255의 `int`로 돌려준다. 파일 끝(EOF)이면 **-1** |
| `int read(byte[] b)` | 최대 `b.length` 바이트를 읽어 배열에 채우고, **실제로 읽은 바이트 수**를 돌려준다. 끝이면 -1 |
| `void write(int b)` | `b`의 **맨 끝 1바이트**만 저장한다 |
| `void write(byte[] b)` | 배열 전체를 저장한다 |
| `void close()` | 스트림을 닫는다 |

<!-- code: code/FileInputStreamTest.java#main -->
```java
public static void main(String[] args) {
    try {
        FileInputStream in = new FileInputStream("test.txt");   // 강의: "c:\\tmp\\test.txt"
        int c;
        while ((c = in.read()) != -1) {      // 1바이트씩 읽고, 파일 끝(EOF)이면 -1
            System.out.print((char) c);      // 읽은 바이트(0~255)를 문자로 바꿔 출력
        }
        in.close();
    } catch (IOException e) {
        // 파일이 존재하지 않는 경우 여러 에러가 발생 가능
        e.printStackTrace();
    }
}
```
<!-- /code -->

- `while ((c = in.read()) != -1)`은 **읽고 → `c`에 넣고 → -1과 비교**하는 세 동작을 한 줄에 쓴 것이다. 파일 입출력에서 가장 많이 쓰는 반복 모양이다.
- ★ `read()`의 반환형이 `byte`가 아니라 `int`인 이유: 0\~255의 정상 값과 **파일 끝을 뜻하는 -1**을 구별하려면 `byte`(-128\~127)로는 부족하기 때문이다.
- 파일 입출력 메소드는 `IOException`(checked 예외)을 던지므로 `try-catch`로 감싸거나 `throws IOException`을 붙여야 컴파일된다([11-2 checked 예외](../../week11-exceptions/1-lecture/11-2-checked-unchecked-custom-exceptions.md#1-checked-예외)). 파일이 없으면 그 자식인 `FileNotFoundException`이 난다.
- 경로를 `"c:\\tmp\\test.txt"`처럼 쓰는 것은 문자열 안의 `\`가 이스케이프 문자이기 때문이다([2-3 이스케이프 시퀀스](../../week02-basics/1-lecture/2-3-literals-symbolic-constants-assignment.md#이스케이프-시퀀스-escape-sequence)). `"c:/tmp/test.txt"`처럼 `/`를 써도 된다.
- 이 정리의 코드는 강의 경로(`c:\Temp\...`) 대신 **실행한 폴더의 파일**(`test.txt`)을 쓰도록 바꾸었다.

---

## 4. [실습] FileInputStream과 FileOutputStream

`int` 배열과 `byte` 배열을 `FileOutputStream`으로 저장한 뒤 `FileInputStream`으로 다시 읽는다.

<!-- code: code/FileStreamTest.java#main -->
```java
public static void main(String[] args) {
    try {
        FileOutputStream out = new FileOutputStream("test.out");   // 강의: "c:\\Temp\\test.out"
        int num[] = {2, 3, -2, 87, 351};
        byte b[] = {7, 50, 3, 4, 1, 24};
        for (int i = 0; i < num.length; i++) out.write(num[i]);    // write(int) : 맨 끝 1바이트만 저장
        out.write(b);                                               // write(byte[]) : 배열 전체 저장
        out.close();
        System.out.println("성공적으로 쓰기를 마쳤습니다.");

        FileInputStream in = new FileInputStream("test.out");
        int c = 0;
        for (int i = 0; i < num.length; i++) {
            c = in.read();                   // 1바이트를 0~255 사이의 int 로 읽음
            System.out.println(c);
        }
        byte[] d = new byte[6];
        in.read(d);                          // 남은 6바이트를 배열로 한 번에 읽음
        for (int i = 0; i < d.length; i++) System.out.println(d[i]);
        in.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```
<!-- /code -->

```text
성공적으로 쓰기를 마쳤습니다.
2
3
254
87
95
7
50
3
4
1
24
```

- 만들어진 `test.out`을 메모장으로 열면 깨진 것처럼 보인다. **이진(바이너리) 형태**로 저장한 것을 메모장이 **문자 형태**로 읽었기 때문이다.
- ★ 바이너리 형태로 출력했으면 바이너리 형태로 읽어야 깨지지 않는다. **`FileOutputStream`으로 출력하면 `FileInputStream`으로 읽는다.**
- ⚠ **주의**: `-2`와 `351`은 1바이트(0\~255)의 표현 범위를 벗어나서 다른 값이 나온다. `write(int)`는 4바이트 중 **맨 끝 1바이트만** 저장하기 때문이다.
  - `-2`는 2의 보수로 `11111111 11111111 11111111 11111110`이다. 끝 1바이트 `11111110`을 `read()`가 0\~255로 읽으면 **254**이다(비트 표현은 [2-6 비트 연산자](../../week02-basics/1-lecture/2-6-bitwise-relational-operators.md)).
  - `351`은 `00000000 00000000 00000001 01011111`이다. 끝 1바이트 `01011111`은 **95**(= 351 - 256)이다.

![write(int)는 맨 끝 1바이트만 저장한다](images/write-int-lowest-byte.svg)

---

## 5. DataInputStream · DataOutputStream

- `FileInputStream`과 `FileOutputStream`은 바이트나 바이트 배열만 다룬다. **기본 자료형의 값을 그대로 쓰거나 읽을 수 없다.** `DataInputStream`, `DataOutputStream`은 이 불편을 보완한다.
- `DataInputStream`, `DataOutputStream` 객체를 만들 때는 **반드시 `InputStream` 객체나 `OutputStream` 객체를 인수로** 준다.
  - 데이터를 실제로 파일에 쓰는 일은 인수로 받은 **저수준(기반) 스트림**(`FileOutputStream`)이 하고, `DataOutputStream`은 `int`, `double` 등을 바이트로 바꾸는 **전처리만** 맡는 **고수준(보조) 스트림**이다.
  - 이렇게 스트림을 다른 스트림으로 감싸서 기능을 더하는 구조를 **데코레이터 패턴**이라 한다. 문자 스트림(`OutputStreamWriter`), 버퍼 스트림(`BufferedReader`)도 같은 방식이다([13-2](13-2-char-stream-buffer-stream.md)).
- `FileOutputStream`과 같이 **바이너리 형태로 저장**한다.

```java
FileOutputStream fos = new FileOutputStream("a.dat");
DataOutputStream dos = new DataOutputStream(fos);   // OutputStream 객체를 인수로

FileInputStream fis = new FileInputStream("a.dat");
DataInputStream dis = new DataInputStream(fis);     // InputStream 객체를 인수로
```

![저수준 스트림을 보조 스트림으로 감싸기](images/stream-chaining.svg)

| `DataOutputStream` | `DataInputStream` | 크기 |
|---|---|---|
| `writeBoolean(b)` | `readBoolean()` | 1바이트 |
| `writeInt(i)` | `readInt()` | 4바이트 |
| `writeDouble(d)` | `readDouble()` | 8바이트 |
| `writeChar(c)` | `readChar()` | 2바이트 |
| `writeChars(s)` | **없음** → `readChar()`를 반복 | 글자 수 × 2바이트 |
| `writeUTF(s)` | `readUTF()` | 길이 2바이트 + UTF-8 |

- `DataOutputStream`은 여러 문자를 출력하는 `writeChars` 메소드를 제공하지만, 반대 기능(`readChars`)은 **제공하지 않는다**. 한 문자씩 읽는 `readChar`를 반복해서 읽어야 한다.
  - `writeChars("ABC")`는 `A`, `B`, `C`의 6바이트만 저장하고 **길이나 끝 표시를 저장하지 않는다**. 그래서 읽을 때 어디까지가 한 문자열인지 알 수 없다.
  - 문자열을 편하게 주고받으려면 길이 정보까지 저장하는 `writeUTF()` / `readUTF()`를 짝으로 쓴다(실습 3번 a).
- ★ 읽을 때는 **쓴 순서와 같은 순서, 같은 타입**으로 읽어야 한다. 이진 파일에는 "여기부터 `int`"라는 표시가 없기 때문이다.

---

## 6. [실습] DataInputStream과 DataOutputStream

<!-- code: code/DataStreamTest.java#main -->
```java
public static void main(String[] args) {
    try {
        FileOutputStream fos = new FileOutputStream("test2.dat");   // 강의: "c:\\Temp\\test2.txt"
        DataOutputStream dos = new DataOutputStream(fos);          // 반드시 OutputStream 객체를 인수로
        boolean b = false;
        double d = 165.8;
        String str = "This is a test.";
        dos.writeBoolean(b);                 // 1바이트
        dos.writeDouble(d);                  // 8바이트
        dos.writeChars(str);                 // 문자마다 2바이트 (15글자 → 30바이트)
        dos.close();
        System.out.println("성공적으로 쓰기를 마쳤습니다.");

        FileInputStream fis = new FileInputStream("test2.dat");
        DataInputStream dis = new DataInputStream(fis);
        boolean b2 = dis.readBoolean();      // 쓴 순서 그대로 읽어야 한다
        System.out.println(b2);
        double d2 = dis.readDouble();
        System.out.println(d2);
        char c;
        while (dis.available() > 0) {        // 남아있는 바이트수 검사 (readChars() 는 없다)
            c = dis.readChar();
            System.out.print(c);
        }
        System.out.println();
        dis.close();
    } catch (IOException e) {
        e.printStackTrace();
    }
}
```
<!-- /code -->

```text
성공적으로 쓰기를 마쳤습니다.
false
165.8
This is a test.
```

- `available()`은 **더 읽을 수 있는 남은 바이트 수**를 돌려준다. 0보다 크면 아직 읽을 문자가 남은 것이다.
- `dos.close()`를 하면 안에 있는 `fos`도 함께 닫힌다. 보조 스트림을 닫으면 감싼 스트림까지 닫힌다.
- 파일 크기는 1(`boolean`) + 8(`double`) + 30(15글자 × 2) = **39바이트**이다.

---

## 더 알아보기: 스트림을 안전하게 닫기 (try-with-resources)

파일 스트림은 운영체제의 자원(파일 핸들)을 쓴다. 다 쓰면 반드시 `close()`해야 하며, 예외가 나도 닫혀야 한다.

### 옛 방식: finally에서 닫기

```java
FileInputStream in = null;
try {
    in = new FileInputStream("a.txt");
    …
} catch (IOException e) {
    …
} finally {
    if (in != null) try { in.close(); } catch (IOException e) { }
}
```

### try-with-resources (Java 7+)

```java
try (FileInputStream in = new FileInputStream("a.txt");
     FileOutputStream out = new FileOutputStream("b.txt")) {
    …
}   // 블록이 끝나면 (예외가 나도) out → in 순서로 자동 close()
```

| 규칙 | 설명 |
|---|---|
| 대상 | `AutoCloseable`(`Closeable`)을 구현한 객체. 모든 스트림 · `Scanner` · `PrintWriter`가 해당 |
| 닫는 시점 | `try` 블록이 끝날 때, **예외가 나도** |
| 닫는 순서 | 연 순서의 **반대** (나중에 연 것을 먼저) |
| catch와의 순서 | 자원을 **먼저 닫은 뒤** `catch`가 실행된다 |

![try-with-resources의 실행 순서](images/try-with-resources.svg)

### 바이트 단위 크기 정리

`DataOutputStream`으로 쓸 때 파일에 기록되는 크기는 자료형의 크기와 같다.

| 메소드 | 크기 | 메소드 | 크기 |
|---|---|---|---|
| `writeBoolean` / `writeByte` | 1 | `writeChar` | 2 |
| `writeShort` | 2 | `writeChars(s)` | 2 × 글자 수 |
| `writeInt` / `writeFloat` | 4 | `writeUTF(s)` | 2 + UTF-8 바이트 수 |
| `writeLong` / `writeDouble` | 8 | | |

---

## 연습문제

**01.** 바이트 스트림과 문자 스트림의 최상위 추상 클래스를 각각 쓰고, 정수 `255`를 각 방식으로 저장할 때 몇 바이트가 되는지 쓰시오.

<details><summary>풀이</summary>

- 바이트 스트림: `InputStream`, `OutputStream`. `int` 그대로 **4바이트**
- 문자 스트림: `Reader`, `Writer`. 문자 `'2'`, `'5'`, `'5'`로 **3바이트**(MS949 · UTF-8), 유니코드(UTF-16) 기준이면 6바이트

</details>

**02.** 다음 코드를 실행한 뒤 `a.out`을 `FileInputStream`의 `read()`로 5번 읽은 값을 쓰시오.

```java
FileOutputStream out = new FileOutputStream("a.out");
out.write(65);
out.write(-1);
out.write(256);
out.write(300);
out.close();
```

<details><summary>풀이 (하위 1바이트 추적)</summary>

**정답**: `65`, `255`, `0`, `44`, `-1`

`write(int b)`는 4바이트 중 **맨 끝 1바이트(하위 8비트)**만 저장하고, `read()`는 0\~255(파일 끝은 `-1`)로 돌려준다.

| 호출 | 2진수 (오른쪽 8비트만 저장) | 저장되는 1바이트 | `read()` 값 |
|---|---|---|:-:|
| `write(65)` | `0100 0001` | `0x41` | `65` |
| `write(-1)` | `1111 … 1111 1111` | `0xFF` | `255` |
| `write(256)` | `1 0000 0000` | `0x00` | `0` |
| `write(300)` | `1 0010 1100` (300 − 256 = 44) | `0x2C` | `44` |
| (5번째 읽기) | 파일 끝 (EOF) | — | **`-1`** |

</details>

**03.** `FileInputStream`의 `read()` 반환형이 `byte`가 아니라 `int`인 이유를 쓰시오.

<details><summary>풀이</summary>

읽은 값 0\~255와 **파일 끝(EOF)을 뜻하는 -1**을 구별해야 하기 때문이다. `byte`(-128\~127)로는 256가지 값에 -1까지 담을 수 없다.

</details>

**04.** `DataOutputStream`으로 `writeInt(10)`, `writeDouble(3.5)`, `writeBoolean(true)` 순서로 저장한 파일을 읽는 코드를 쓰시오. 파일 크기도 쓰시오.

<details><summary>풀이</summary>

```java
DataInputStream dis = new DataInputStream(new FileInputStream("a.dat"));
int i = dis.readInt();
double d = dis.readDouble();
boolean b = dis.readBoolean();
dis.close();
```

쓴 순서 그대로 읽는다. 파일 크기는 4 + 8 + 1 = **13바이트**이다.

</details>

**05.** 다음 중 옳은 것은 O, 틀린 것은 X 하시오.

1. `DataOutputStream`은 생성자에 파일 이름을 바로 넘길 수 있다.
2. `DataInputStream`에는 `readChars()` 메소드가 없다.
3. `FileOutputStream`으로 저장한 파일은 메모장으로 열어도 숫자가 그대로 보인다.
4. `FileInputStream`, `FileOutputStream`은 `java.io` 패키지에 있다.

<details><summary>풀이</summary>

1. X (반드시 `OutputStream` 객체를 인수로 준다: `new DataOutputStream(new FileOutputStream("a.dat"))`)
2. O
3. X (이진 형태로 저장되므로 깨져 보인다)
4. O

</details>

**06.** 파일 입출력 코드를 `try-catch` 없이 쓰면 컴파일 오류가 나는 이유를 쓰고, 해결 방법 두 가지를 쓰시오.

<details><summary>풀이</summary>

`FileInputStream` 생성자, `read()`, `write()`, `close()`가 **checked 예외**인 `IOException`(`FileNotFoundException`)을 던지기 때문이다. `try-catch`로 감싸거나, 메소드 선언에 `throws IOException`을 붙인다.

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
class R implements AutoCloseable {
    String n;
    R(String n) { this.n = n; System.out.print("open-" + n + " "); }
    public void close() { System.out.print("close-" + n + " "); }
}

try (R a = new R("a"); R b = new R("b")) { System.out.print("body "); }
System.out.println();
try (R a = new R("x")) { throw new IllegalStateException(); }
catch (IllegalStateException e) { System.out.println("catch"); }
```

<details><summary>풀이 (단계별 추적)</summary>

**정답**

```text
open-a open-b body close-b close-a
open-x close-x catch
```

| 단계 | 첫 번째 `try` | 두 번째 `try` |
|:-:|---|---|
| 1 | 자원 `a` 생성 → `open-a` | 자원 `x` 생성 → `open-x` |
| 2 | 자원 `b` 생성 → `open-b` | 본문에서 예외 발생 |
| 3 | 본문 → `body` | **`catch`보다 먼저** 자원 닫기 → `close-x` |
| 4 | **연 순서의 반대**로 닫기 → `close-b`, `close-a` | `catch` → `catch` |

</details>

**08.** `DataOutputStream`으로 `writeShort(1)`, `writeLong(2)`, `writeChars("AB")`, `writeUTF("AB")`, `writeFloat(1f)`를 쓴 파일의 크기를 구하시오.

<details><summary>풀이</summary>

`22바이트` — 2 + 8 + 4 + (2 + 2) + 4

</details>

**09.** 위 파일을 다시 읽는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
try (DataInputStream d = new DataInputStream(new FileInputStream(f))) {
    short s = d.readShort();
    long l = d.readLong();
    String ab = "" + d.readChar() + d.readChar();   // readChars() 는 없다
    String u = d.readUTF();
    float x = d.readFloat();
}
```

</details>

**10.** try-with-resources를 쓰면 좋은 점을 두 가지 쓰시오.

<details><summary>풀이</summary>

1. `close()`를 깜빡해도 블록이 끝나면 자동으로 닫힌다(예외가 나도).
2. `finally` 안에서 다시 `try-catch`로 `close()`를 감싸는 긴 코드가 필요 없어 짧고 읽기 쉽다.

</details>

**11.** `DataOutputStream`으로 다음 데이터를 차례로 썼을 때 각 파일의 크기와 읽는 메소드 순서를 쓰시오.

1. `writeInt(1)`, `writeDouble(2.0)`, `writeBoolean(true)`, `writeUTF("자바")`
2. `writeInt(7)`, `writeChar('A')`, `writeUTF("AB")`

<details><summary>풀이</summary>

1. **21바이트** — `int`(4) + `double`(8) + `boolean`(1) + `writeUTF("자바")`(길이 정보 2 + 한글 2자 × UTF-8 3바이트 = 8) = `21` / 읽기: `readInt()` → `readDouble()` → `readBoolean()` → `readUTF()`
2. **10바이트** — `int`(4) + `char`(2) + `writeUTF("AB")`(길이 정보 2 + 영문 2바이트 = 4) = `10` / 읽기: `readInt()` → `readChar()` → `readUTF()`

- ⚠ `writeChars("AB")`였다면 4바이트이고 `readChars()`는 **없으므로** `readChar()`를 두 번 불러야 한다.

</details>

---

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13주차 학습 가이드: 파일 입출력](../README.md) · 다음: [13-2. 파일 2: 문자 스트림과 버퍼 스트림 ▶](13-2-char-stream-buffer-stream.md)
