# 13주차 실습 · files1

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](README.md)** · [📮 과제](../../4-assignment/files1/README.md)

[◀ 13주차 퀴즈](../../2-quiz/README.md) · 다음: [13주차 실습 · files2 ▶](../files2/README.md)

| 파일 | 내용 |
|---|---|
| [ReadFileToByteArray.java](#1-파일의-내용을-바이트-배열로-읽기) | 1. `read(byte[])`로 읽기 (⚠ `new String(b, 0, readCount)`) |
| [ReadFileLineByLine.java](#2-파일-내용을-한-줄씩-읽기) | 2. `BufferedReader.readLine()`(끝이면 `null`), `Scanner.nextLine()` |
| [StoreAndLoadTest.java](#3-정수형-더블형-스트링형-변수의-값을-저장하고-읽어-오기) | 3. 같은 값을 a) `DataOutputStream` b) `FileWriter` c) `PrintWriter`로 저장하고 읽기 (⚠ `nextDouble()` 뒤 `nextLine()`) |
| [EncodingTest.java](#4-인코딩-방식이-다른-문자열-스트림-읽기) | 4. `OutputStreamWriter` / `InputStreamReader`로 UTF-16 저장 · 읽기, 인코딩 ≠ 디코딩이면 `NumberFormatException` |
| [AppendModeTest.java](#5-append-mode로-write-하기) | 5. `new FileWriter(이름, true)` 이어 쓰기 |

수업 자료(File1 실습)의 문제이다. 원래는 바탕화면의 `test.txt`, `data_a.txt` 등을 썼다. 정리 코드는 **이 폴더**에서 실행하도록 경로를 바꾸었다(`cd 3-practice/files1`). 문제의 일부는 외부 연습문제 사이트의 영어 예제를 옮긴 것이다.

---

## 1. 파일의 내용을 바이트 배열로 읽기

`13강 실습 · 파일1` · 📄 [`ReadFileToByteArray.java`](ReadFileToByteArray.java)

> 파일의 내용을 바이트 배열로 읽는 Java 프로그램을 작성하시오. `read(byte[] b)`는 입력 스트림에서 최대 `b.length` 바이트의 데이터를 바이트 배열로 읽어들인다.

`test.txt`의 내용(이 폴더에 있다):

```text
Welcome to w3resource.com.
Append this text.Append this text.Append this text.
Append this text.
Append this text.
Append this text.
Append this text.
```

<!-- code: ReadFileToByteArray.java -->
```java
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

public class ReadFileToByteArray {
    public static void main(String[] args) {
        String fileName = "test.txt";             // 원래: "C:\\Users\\User\\Desktop\\test.txt"
        InputStream fins = null;                   // 부모 타입 변수에 자식 객체 (다형성)

        try {
            fins = new FileInputStream(fileName);
            byte[] fileContent = new byte[2 * 1024];
            int readCount = 0;

            // read(byte[]) : 최대 b.length 바이트를 읽고, 실제로 읽은 바이트 수를 반환 (끝이면 -1)
            while ((readCount = fins.read(fileContent)) != -1) {
                System.out.print(new String(fileContent, 0, readCount));   // 읽은 만큼만 문자열로
            }
        } catch (FileNotFoundException e) {       // 더 구체적인 예외를 먼저
            System.out.println("파일을 찾을 수 없습니다.");
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("파일을 읽는 중 오류가 발생했습니다.");
            e.printStackTrace();
        } finally {
            try {
                if (fins != null) {
                    fins.close();                  // 예외가 나도 반드시 닫는다
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
Welcome to w3resource.com.
Append this text.Append this text.Append this text.
Append this text.
Append this text.
Append this text.
Append this text.
```

**해설**

- `read()`(매개변수 없음)는 1바이트씩 읽어서 디스크 접근이 많다. **`read(byte[] b)`** 는 배열 크기(여기서는 2048바이트)만큼 한꺼번에 읽어 훨씬 빠르다.
- `while ((readCount = fins.read(fileContent)) != -1)` 한 줄에 세 동작이 있다.
  1. 파일에서 최대 2048바이트를 읽어 `fileContent` 배열의 앞쪽부터 채운다.
  2. **실제로 읽은 바이트 수**를 `readCount`에 넣는다(파일이 130바이트이면 130).
  3. -1(파일 끝)이 아니면 반복한다.
- ★ `new String(fileContent)`가 아니라 **`new String(fileContent, 0, readCount)`** 로 쓴다. 배열 전체를 문자열로 만들면 이번에 채우지 않은 뒤쪽 칸(빈 값이나 이전에 읽은 데이터)까지 출력된다. 0번부터 **실제로 읽은 개수만큼만** 문자열로 바꾼다.
- `InputStream fins = new FileInputStream(...)`: 추상 클래스 `InputStream` 타입 변수에 자식 객체를 담았다(다형성).
- `catch`는 자식 예외 `FileNotFoundException`을 부모 `IOException`보다 **먼저** 쓴다([11-1 예외 처리 순서](../../../week11-exceptions/1-lecture/11-1-exception-handling-basics-order.md#3-예외-처리-순서)).
- `finally`에서 `close()`해서 예외가 나도 파일을 닫는다. `close()`도 `IOException`을 던지므로 `try-catch`로 한 번 더 감쌌다. Java 7부터는 `try (InputStream fins = new FileInputStream(fileName)) { ... }`처럼 **try-with-resources**로 쓰면 `finally` 없이 자동으로 닫힌다.
- 💡 영어 파일은 1글자 = 1바이트라 문제없지만, 한글(2\~3바이트)이 든 큰 파일은 배열 경계에서 한 글자의 바이트가 잘려 깨질 수 있다. 텍스트 파일은 문자 스트림(`FileReader` + `BufferedReader`)으로 읽는 것이 안전하다.

---

## 2. 파일 내용을 한 줄씩 읽기

`13강 실습 · 파일1` · 📄 [`ReadFileLineByLine.java`](ReadFileLineByLine.java)

> 파일 내용을 한 줄씩 읽는 Java 프로그램을 작성하시오.

<!-- code: ReadFileLineByLine.java -->
```java
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class ReadFileLineByLine {
    public static void main(String[] args) {
        String fileName = "test.txt";             // 원래: "C:\\Users\\User\\Desktop\\test.txt"

        System.out.println("---- 방법 1 : BufferedReader + FileReader ----");
        BufferedReader br = null;
        String strLine = "";
        try {
            br = new BufferedReader(new FileReader(fileName));
            while ((strLine = br.readLine()) != null) {   // 파일 끝이면 null (read() 는 -1)
                System.out.println(strLine);               // readLine() 은 줄바꿈을 떼고 반환 → println
            }
        } catch (FileNotFoundException e) {
            System.out.println("파일을 찾을 수 없습니다.");
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("파일을 읽는 중 오류가 발생했습니다.");
            e.printStackTrace();
        } finally {
            try {
                if (br != null) {
                    br.close();                    // 바깥(보조) 스트림을 닫으면 안의 FileReader 도 닫힌다
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        System.out.println("---- 방법 2 : Scanner ----");
        try (Scanner sc = new Scanner(new File(fileName))) {   // try-with-resources : 자동으로 close()
            while (sc.hasNextLine()) {
                System.out.println(sc.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("파일을 찾을 수 없습니다.");
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
---- 방법 1 : BufferedReader + FileReader ----
Welcome to w3resource.com.
Append this text.Append this text.Append this text.
Append this text.
Append this text.
Append this text.
Append this text.
---- 방법 2 : Scanner ----
Welcome to w3resource.com.
Append this text.Append this text.Append this text.
Append this text.
Append this text.
Append this text.
Append this text.
```

**해설**

- `FileReader`는 문자 스트림이지만 한 글자씩(`read()`)만 읽는다. **고수준(보조) 스트림 `BufferedReader`** 로 감싸면 버퍼로 빠르게 읽고 **`readLine()`** 으로 한 줄씩 읽을 수 있다.
- ★ 파일 끝 판단: `FileInputStream.read()`는 **-1**, `BufferedReader.readLine()`은 **`null`** 이다.
- `readLine()`은 줄 끝의 줄바꿈 문자(`\n`, `\r\n`)를 떼고 돌려주므로 `print()`가 아니라 `println()`으로 출력한다.
- `br.close()`만 해도 안에 있는 `FileReader`까지 닫힌다.
- 방법 2: 13-3에서 배운 `Scanner`로도 `hasNextLine()` + `nextLine()`으로 간단히 읽을 수 있다. 성능은 `BufferedReader`가 더 빠르다.

---

## 3. 정수형, 더블형, 스트링형 변수의 값을 저장하고 읽어 오기

`13강 실습 · 파일1` · 📄 [`StoreAndLoadTest.java`](StoreAndLoadTest.java)

> 다음 변수의 값을 저장하고 읽어 오시오.
>
> ```java
> int x = 1234567;
> double y = 12.34567;
> String s = "abcdef";
> String ss = "한글 예제";
> ```
>
> a) 바이트 스트림 이용 시  
> b) 문자열 스트림 (`FileReader`, `FileWriter`) 이용 시  
> c) 문자열 스트림 (`PrintWriter`) 이용 시

원래는 소문제마다 `ByteStreamTest`, `FileReaderWriterTest`, `PrintWriterTest` 클래스를 따로 만들었다. 한 파일에서 실행하려고 `a()`, `b()`, `c()` 메소드로 나누었다.

<!-- code: StoreAndLoadTest.java -->
```java
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class StoreAndLoadTest {
    static int x = 1234567;
    static double y = 12.34567;
    static String s = "abcdef";
    static String ss = "한글 예제";

    public static void main(String[] args) {
        System.out.println("===== a) =====");
        a();
        System.out.println("===== b) =====");
        b();
        System.out.println("===== c) =====");
        c();
    }

    // a) 바이트 스트림 : DataOutputStream / DataInputStream (이진 파일)
    static void a() {
        String fileName = "data_a.dat";
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(fileName))) {
            dos.writeInt(x);                     // 4바이트
            dos.writeDouble(y);                  // 8바이트
            dos.writeUTF(s);                     // 길이 2바이트 + 6바이트
            dos.writeUTF(ss);                    // 길이 2바이트 + 한글 4자 × 3 + 공백 1 = 15바이트
            System.out.println("a) 바이트 스트림 저장 완료!");
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("파일 크기 : " + new File(fileName).length() + " 바이트");   // 💡 4 + 8 + 8 + 15 = 35

        try (DataInputStream dis = new DataInputStream(new FileInputStream(fileName))) {
            int rx = dis.readInt();              // 쓴 순서 그대로 읽는다
            double ry = dis.readDouble();
            String rs = dis.readUTF();
            String rss = dis.readUTF();
            System.out.println("x = " + rx);
            System.out.println("y = " + ry);
            System.out.println("s = " + rs);
            System.out.println("ss = " + rss);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // b) 문자 스트림 : FileWriter / FileReader + BufferedReader (텍스트 파일)
    static void b() {
        String fileName = "data_b.out";
        try (FileWriter fw = new FileWriter(fileName)) {
            fw.write(String.valueOf(x) + "\n");  // 숫자는 직접 문자열로 바꾸고, 줄바꿈으로 구분
            fw.write(String.valueOf(y) + "\n");
            fw.write(s + "\n");
            fw.write(ss + "\n");
            System.out.println("b) FileWriter 저장 완료!");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            int rx = Integer.parseInt(br.readLine());        // 문자열 → 숫자 변환 필요
            double ry = Double.parseDouble(br.readLine());
            String rs = br.readLine();
            String rss = br.readLine();
            System.out.println("x = " + rx);
            System.out.println("y = " + ry);
            System.out.println("s = " + rs);
            System.out.println("ss = " + rss);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // c) 문자 스트림 : PrintWriter / Scanner (텍스트 파일, 변환 없이 println)
    static void c() {
        String fileName = "data_c.out";
        try (PrintWriter pw = new PrintWriter(fileName)) {
            pw.println(x);                       // 기본형을 그대로 출력
            pw.println(y);
            pw.println(s);
            pw.println(ss);
            System.out.println("c) PrintWriter 저장 완료!");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (Scanner sc = new Scanner(new File(fileName))) {
            int rx = sc.nextInt();
            double ry = sc.nextDouble();
            sc.nextLine();                       // ⚠ nextDouble() 뒤에 남은 줄바꿈 비우기
            String rs = sc.nextLine();
            String rss = sc.nextLine();          // ⚠ "한글 예제" 는 공백이 있어 next() 로는 "한글" 만 읽힌다
            System.out.println("x = " + rx);
            System.out.println("y = " + ry);
            System.out.println("s = " + rs);
            System.out.println("ss = " + rss);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
===== a) =====
a) 바이트 스트림 저장 완료!
파일 크기 : 35 바이트
x = 1234567
y = 12.34567
s = abcdef
ss = 한글 예제
===== b) =====
b) FileWriter 저장 완료!
x = 1234567
y = 12.34567
s = abcdef
ss = 한글 예제
===== c) =====
c) PrintWriter 저장 완료!
x = 1234567
y = 12.34567
s = abcdef
ss = 한글 예제
```

**해설**

**a) 바이트 스트림** (`DataOutputStream` / `DataInputStream`)

- 저수준 `FileOutputStream`은 `byte`만 쓸 수 있으므로, 보조 스트림 `DataOutputStream`이 `int`, `double`, `String`을 바이트로 바꿔 준다.
- 파일 크기는 정확히 **35바이트**이다.
  - `writeInt(1234567)`: 7자리여도 `int`는 **4바이트**
  - `writeDouble(12.34567)`: **8바이트**
  - `writeUTF("abcdef")`: 길이 정보 2바이트 + 영어 6바이트 = **8바이트**
  - `writeUTF("한글 예제")`: 길이 정보 2바이트 + 한글 4자 × 3바이트 + 공백 1바이트 = **15바이트**
- 장점: 숫자를 문자열로 바꾸고 다시 파싱하는 과정이 없어 빠르고, 소수점 정밀도가 그대로 유지된다. 단점: 메모장으로 열면 깨져 보이고, 저장한 **순서와 자료형을 정확히 맞춰** 읽어야 한다.
- 💡 파일 확장자(`.txt`, `.dat`)는 내용과 상관없는 이름표이다. 이진 파일에는 보통 `.dat`, `.bin`을 붙여 텍스트 파일과 구분한다.

**b) 문자 스트림** (`FileWriter` / `FileReader` + `BufferedReader`)

- `FileWriter`는 문자만 쓸 수 있으므로 숫자를 **직접 문자열로 바꿔야** 한다(`String.valueOf(x)`).
  - ⚠ `fw.write(x)`처럼 `int`를 그대로 넣으면 1234567이 아니라 **유니코드 번호 1234567인 문자 1개**로 저장된다.
- 값 사이에 구분자(`"\n"`)를 넣어야 한다. 없으면 `123456712.34567abcdef한글 예제`처럼 붙어서 어디서 끊어 읽을지 알 수 없다.
- 읽을 때는 `readLine()`으로 문자열을 읽고 `Integer.parseInt()`, `Double.parseDouble()`로 **다시 숫자로 바꾼다**.
- 파일에는 사람이 읽을 수 있는 텍스트가 저장되고, 숫자 1234567은 4바이트 `int`가 아니라 **7글자 문자열(7바이트)** 이다.

**c) 문자 스트림** (`PrintWriter` / `Scanner`)

- `PrintWriter`는 `println(x)`, `println(y)`로 기본형을 **변환 없이** 출력하고 줄바꿈까지 붙인다. b)의 불편을 없앤 클래스이다.
- `Scanner`의 `nextInt()`, `nextDouble()`은 읽으면서 바로 `int`, `double`로 바꾼다.
- ⚠ 함정 두 가지
  1. `nextDouble()`은 `12.34567`만 읽고 줄바꿈을 남긴다. 그래서 `sc.nextLine();`으로 한 번 비운 뒤 `s`를 읽는다(13-3).
  2. `"한글 예제"`는 가운데에 공백이 있어 `next()`로 읽으면 `"한글"`만 읽힌다. 한 줄 전체를 `nextLine()`으로 읽는다.
- b)와 c)가 만든 파일 내용은 똑같다. 차이는 코드의 편의성뿐이다.

| 구분 | 사용 클래스 | 파일 형태 | 숫자 저장 방식 |
|---|---|---|---|
| a) 바이트 스트림 | `DataOutputStream` / `DataInputStream` | 이진 파일(깨져 보임) | `writeInt()`, `writeDouble()`로 메모리 모양 그대로 |
| b) 문자 스트림(기본) | `FileWriter` / `FileReader` (+ `BufferedReader`) | 텍스트 파일 | `String.valueOf()`로 직접 문자열 변환 |
| c) 문자 스트림(편의) | `PrintWriter` / `Scanner` | 텍스트 파일 | `println()`으로 변환 없이 |

| 상황 | 추천 |
|---|---|
| 프로그램끼리 빠르고 정확하게 숫자 데이터를 주고받을 때(게임 세이브, 대용량 데이터) | a) 바이트 스트림 |
| 문자 스트림의 기본 동작이나 단순 문자열만 다룰 때 | b) `FileWriter` / `BufferedReader` |
| 사람이 읽을 수 있는 텍스트 파일에 숫자와 문자를 섞어 쓰고 읽을 때 | c) `PrintWriter` / `Scanner` |

---

## 4. 인코딩 방식이 다른 문자열 스트림 읽기

`13강 실습 · 파일1` · 📄 [`EncodingTest.java`](EncodingTest.java)

> 3번과 같은 변수의 값을 저장하고 읽어 오시오.
>
> a) Writer의 기본 인코딩 MS949에서 UTF-16으로  
> b) Reader의 기본 인코딩 MS949에서 UTF-16으로

<!-- code: EncodingTest.java -->
```java
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class EncodingTest {
    public static void main(String[] args) {
        int x = 1234567;
        double y = 12.34567;
        String s = "abcdef";
        String ss = "한글 예제";

        String fileName = "data_utf16.out";

        // a) 저장 : OutputStreamWriter 의 두 번째 인수로 인코딩 지정
        try (OutputStreamWriter osw =
                     new OutputStreamWriter(new FileOutputStream(fileName), "UTF-16")) {
            System.out.println("저장 인코딩: " + osw.getEncoding());
            osw.write(String.valueOf(x) + "\n");
            osw.write(String.valueOf(y) + "\n");
            osw.write(s + "\n");
            osw.write(ss + "\n");
            System.out.println("a) UTF-16 저장 완료!\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("파일 크기 : " + new File(fileName).length() + " 바이트");   // 💡 BOM 2 + 글자 수 × 2

        // b) 읽기 : 저장할 때와 같은 인코딩으로 디코딩
        try (InputStreamReader isr =
                     new InputStreamReader(new FileInputStream(fileName), "UTF-16");
             BufferedReader br = new BufferedReader(isr)) {

            System.out.println("읽기 인코딩: " + isr.getEncoding());
            int rx = Integer.parseInt(br.readLine());
            double ry = Double.parseDouble(br.readLine());
            String rs = br.readLine();
            String rss = br.readLine();
            System.out.println("x = " + rx);
            System.out.println("y = " + ry);
            System.out.println("s = " + rs);
            System.out.println("ss = " + rss);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 💡 저장은 UTF-16, 읽기는 다른 인코딩이면? → 글자가 깨지고 parseInt 에서 NumberFormatException
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), "MS949"))) {
            System.out.println("MS949 로 읽은 첫 줄 길이 : " + br.readLine().length());
            System.out.println(Integer.parseInt(br.readLine()));
        } catch (NumberFormatException e) {
            System.out.println("NumberFormatException : 인코딩과 디코딩 방식이 다르다");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
저장 인코딩: UTF-16
a) UTF-16 저장 완료!

파일 크기 : 62 바이트
읽기 인코딩: UTF-16
x = 1234567
y = 12.34567
s = abcdef
ss = 한글 예제
MS949 로 읽은 첫 줄 길이 : 16
NumberFormatException : 인코딩과 디코딩 방식이 다르다
```

**해설**

- `FileWriter` / `FileReader`는 **기본 인코딩으로 고정**되어 있어 인코딩을 바꿀 수 없다(퀴즈 1-(m)). 그래서 **바이트 스트림 + 문자 변환 스트림** 조합을 쓴다.
  - 쓰기: `new OutputStreamWriter(new FileOutputStream(fileName), "UTF-16")` — 첫 번째 인수는 저수준 바이트 출력 스트림, 두 번째 인수는 인코딩
  - 읽기: `new InputStreamReader(new FileInputStream(fileName), "UTF-16")` — 저장할 때와 **똑같은** 인코딩
- 파일 크기를 비교하면 인코딩의 차이가 보인다.
  - MS949(3번 b): 영어 · 숫자 · 공백 · 줄바꿈은 1바이트, 한글만 2바이트 → 약 34바이트
  - UTF-16: 모든 글자가 2바이트 + 파일 맨 앞의 표시(BOM) 2바이트 → **62바이트**
- 저장은 UTF-16, 읽기는 MS949처럼 방식이 다르면 영어 · 숫자도 1바이트씩 쪼개져 읽혀서(사이에 `00` 바이트가 끼어 있다) 모든 글자가 깨지고, `Integer.parseInt()`에서 `NumberFormatException`이 난다. 정리 코드의 마지막 부분이 이것을 보여 준다.
- ★ 인코딩(저장)과 디코딩(읽기) 방식은 반드시 짝을 맞춘다.
- 💡 3번 c)처럼 `PrintWriter`, `Scanner`를 쓰고 싶으면 `new PrintWriter(fileName, "UTF-16")`, `new Scanner(new File(fileName), "UTF-16")`으로 인코딩을 줄 수 있다.

---

## 5. append mode로 write 하기

`13강 실습 · 파일1` · 📄 [`AppendModeTest.java`](AppendModeTest.java)

> `FileWriter` 이용. `FileWriter` 객체 생성 시 두 번째 인수의 값을 `true`로.

원래는 바탕화면의 `test.txt`에 추가했다. 정리 코드는 결과가 매번 같도록 `append.out`을 지우고 시작해서, 프로그램을 세 번 실행한 것처럼 세 번 추가한다.

<!-- code: AppendModeTest.java -->
```java
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class AppendModeTest {
    public static void main(String[] args) {
        String fileName = "append.out";            // 원래: "C:\\Users\\User\\Desktop\\test.txt"

        new java.io.File(fileName).delete();       // 💡 실행할 때마다 같은 결과가 나오도록 처음에 지운다

        for (int run = 1; run <= 3; run++) {       // 💡 프로그램을 세 번 실행한 것처럼 세 번 추가
            try (FileWriter fw = new FileWriter(fileName, true)) {   // true : 기존 내용 뒤에 이어 쓰기
                fw.write("Append this text.\n");
                System.out.println("파일 끝에 내용 추가 완료!");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            System.out.println("=== 현재 파일 내용 ===");
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter fw = new FileWriter(fileName)) {   // 💡 false(기본값) : 기존 내용을 지우고 새로 쓴다
            fw.write("Overwrite!\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            System.out.println("=== 덮어쓴 뒤 ===");
            System.out.println(br.readLine());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
파일 끝에 내용 추가 완료!
파일 끝에 내용 추가 완료!
파일 끝에 내용 추가 완료!
=== 현재 파일 내용 ===
Append this text.
Append this text.
Append this text.
=== 덮어쓴 뒤 ===
Overwrite!
```

**해설**

| 생성자 | 모드 | 동작 |
|---|---|---|
| `new FileWriter(fileName)` | 덮어쓰기(기본값) | 기존 내용을 **전부 지우고** 처음부터 새로 쓴다 |
| `new FileWriter(fileName, false)` | 덮어쓰기 | 위와 같다 |
| `new FileWriter(fileName, true)` | **추가(append)** | 기존 내용은 그대로 두고 **파일 끝에** 이어 쓴다 |

- `true`로 열었을 때 파일이 없으면 오류가 나지 않고 새 파일을 만든다.
- 로그 파일, 채팅 기록, 성적 · 매출 누적 기록처럼 **기존 데이터를 유지하면서 새 데이터를 뒤에 계속 추가**할 때 쓴다.
- `"\n"`을 빼고 쓰면 `Append this text.Append this text.`처럼 한 줄에 이어 붙는다. 1번 문제의 `test.txt` 둘째 줄이 그렇게 만들어진 것이다.
- 바이트 스트림은 `new FileOutputStream(fileName, true)`, `PrintWriter`는 `new PrintWriter(new FileWriter(fileName, true))`로 append 모드를 쓴다.

---

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](README.md)** · [📮 과제](../../4-assignment/files1/README.md)

[◀ 13주차 퀴즈](../../2-quiz/README.md) · 다음: [13주차 실습 · files2 ▶](../files2/README.md)
