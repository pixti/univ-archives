# 13주차 강의 예제 코드

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../13-1-stream-byte-stream.md) · **[💻 예제 코드](README.md)** · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/files1/README.md) · [📮 과제](../../4-assignment/files1/README.md)

[◀ 13-7. 파일 7: 파일 관리 (File 클래스)](../13-7-file-class.md) · 다음: [13주차 퀴즈 ▶](../../2-quiz/README.md)

강의 노트([`1-lecture/`](../))에 나온 코드를 실행할 수 있는 파일로 정리하였다. 노트로 개념을 먼저 익힌 뒤, 여기서 코드를 실행하며 결과를 확인한다.

| 파일 | 차시 | 내용 |
|---|---|---|
| [FileInputStreamTest.java](#fileinputstream) | 13-1 | `read()`로 1바이트씩 읽기, EOF는 -1 |
| [FileStreamTest.java](#실습-fileinputstream과-fileoutputstream) | 13-1 | [실습] `write(int)` · `write(byte[])`, ⚠ -2 → 254, 351 → 95 |
| [DataStreamTest.java](#실습-datainputstream과-dataoutputstream) | 13-1 | [실습] `writeBoolean` · `writeDouble` · `writeChars`, `available()` + `readChar()` |
| [DefaultEncodingTest.java](#기본-인코딩-확인) | 13-2 | 기본 인코딩 확인(💡 JDK 18부터 UTF-8) |
| [StreamWriterReaderTest.java](#실습-outputstreamwriter와-inputstreamreader) | 13-2 | [실습] MS949로 저장 → UTF-8로 읽으면 깨짐, `getEncoding()`은 `UTF8` |
| [ConsoleToFileWriter.java](#실습-콘솔에서-읽어-들이고-filewriter로-출력) | 13-2 | [실습] `InputStreamReader(System.in)` → `FileWriter` |
| [BufferedOutputStreamTest.java](#실습-bufferedoutputstream) | 13-2 | [실습] 버퍼 크기 5, `flush()` |
| [ScannerConsoleTest.java](#실습-scanner로-콘솔에서-정수값-읽기) | 13-3 | [실습] `hasNextInt()` 반복 |
| [ScannerPitfallTest.java](#실습-scanner를-사용하면서-범하기-쉬운-오류) | 13-3 | [실습] ⚠ `nextInt()` 다음 `nextLine()` → 빈 문자열, 해결 두 가지 |
| [PrintWriterTest.java](#실습1-printwriter-사용하여-저장하기) | 13-4 | [실습1] `PrintWriter` + `useDelimiter` |
| [LineNumberTest.java](#실습2-줄-번호-붙여-저장하기) | 13-4 | [실습2] `Scanner`로 읽고 `PrintWriter`로 줄 번호 붙여 쓰기 |
| [SplitTokenTest.java](#split을-이용한-토큰-분리) | 13-5 | `split("[,]+")` |
| [ScoreAverageTest.java](#실습-토큰-분리하기-반별-평균) | 13-5 | [실습] `split("[:]+")`로 반별 평균 |
| [DelimiterTest.java](#usedelimiter를-이용한-토큰-분리) | 13-5 | `useDelimiter("::")` · `"\\s+,\\s+"` · `"\\s*또는\\s*"` |
| [SerializationTest.java](#실습-객체-직렬화-하기--복원--transient) | 13-6 | [실습] `Serializable`, `writeObject` · `readObject`, `transient` |
| [FileClassTest.java](#file-클래스-isfile--list--length--mkdir) | 13-7 | `isFile` · `getPath` · `list` · `length` · `mkdir` |
| [FileInfoTest.java](#실습-file-클래스-사용하기) | 13-7 | [실습] `exists` · `listFiles` · `lastModified` |

- **이 폴더에서 실행한다**(`cd 1-lecture/code`). 읽는 파일(`test.txt`, `scanner-test.txt`, `score.txt`, `Hello.txt`, `java_sample/`)이 이 폴더에 있고, 쓰는 파일(`*.out`, `*.dat`, `*.ser`)도 이 폴더에 만들어진다.
- 강의 코드의 경로 `c:\Temp\...`는 실행한 폴더의 파일 이름으로 바꾸었다. 강의에서 쓴 경로는 코드 주석에 남겼다.
- 강의 코드의 클래스 이름 `ProgramBasic`, `UserExceptionTest`는 파일 내용에 맞게 바꾸었다.
- 💡 표시가 있는 줄은 강의 코드에 덧붙인 확인용 코드이다.

---

## FileInputStream

`13-1 파일1` · 📄 [`FileInputStreamTest.java`](FileInputStreamTest.java)

`test.txt`를 1바이트씩 읽어 화면에 출력한다. `test.txt`는 이 폴더에 들어 있다.

<!-- code: FileInputStreamTest.java -->
```java
import java.io.FileInputStream;
import java.io.IOException;

public class FileInputStreamTest {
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
}
```
<!-- /code -->

**실행 결과**

```text
Hello, Java File I/O!
second line
```

- 한글이 든 파일을 이렇게 읽으면 한 글자(2\~3바이트)가 바이트마다 쪼개져 `(char)`로 바뀌므로 깨진다. 텍스트는 문자 스트림(`FileReader`)으로 읽는다.

---

## [실습] FileInputStream과 FileOutputStream

`13-1 파일1` · 📄 [`FileStreamTest.java`](FileStreamTest.java)

<!-- code: FileStreamTest.java -->
```java
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class FileStreamTest {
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
}
```
<!-- /code -->

**실행 결과**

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

- ⚠ `-2` → **254**, `351` → **95**: `write(int)`는 맨 끝 1바이트만 저장하고 `read()`는 0\~255로 돌려준다.
- `test.out`은 이진 파일이라 메모장으로 열면 깨져 보인다.

---

## [실습] DataInputStream과 DataOutputStream

`13-1 파일1` · 📄 [`DataStreamTest.java`](DataStreamTest.java)

<!-- code: DataStreamTest.java -->
```java
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class DataStreamTest {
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
}
```
<!-- /code -->

**실행 결과**

```text
성공적으로 쓰기를 마쳤습니다.
false
165.8
This is a test.
```

- `readChars()`는 없으므로 `available()`로 남은 바이트를 확인하며 `readChar()`를 반복한다.

---

## 기본 인코딩 확인

`13-2 파일2` · 📄 [`DefaultEncodingTest.java`](DefaultEncodingTest.java)

<!-- code: DefaultEncodingTest.java -->
```java
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;

public class DefaultEncodingTest {
    public static void main(String[] args) {
        byte[] bArray = {'w'};
        InputStream is = new ByteArrayInputStream(bArray);
        InputStreamReader reader = new InputStreamReader(is);      // 인코딩을 지정하지 않음 → 기본 인코딩
        String defaultCharacterEncoding = reader.getEncoding();
        System.out.println(defaultCharacterEncoding);

        // 💡 JDK 18부터 기본 인코딩은 운영체제와 상관없이 UTF-8 이다
        System.out.println("file.encoding = " + System.getProperty("file.encoding"));
    }
}
```
<!-- /code -->

**실행 결과** (JDK 25)

```text
UTF8
file.encoding = UTF-8
```

- 💡 수업 환경(JDK 17 이하, 한국어 Windows)에서는 `MS949`가 나온다. JDK 18부터는 기본 인코딩이 UTF-8이다.

---

## [실습] OutputStreamWriter와 InputStreamReader

`13-2 파일2` · 📄 [`StreamWriterReaderTest.java`](StreamWriterReaderTest.java)

<!-- code: StreamWriterReaderTest.java -->
```java
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class StreamWriterReaderTest {
    public static void main(String[] args) {
        double d = 32.3;
        try {
            FileOutputStream fout = new FileOutputStream("hangul.out");      // 강의: "c:\\Temp\\hangul.txt"
            OutputStreamWriter out = new OutputStreamWriter(fout, "MS949");  // 💡 수업 환경(기본 인코딩 MS949)을 재현
            System.out.println("인코딩 문자 집합은 " + out.getEncoding());
            out.write("한글 ");
            out.write(Double.toString(d));       // 문자열로 변환 후 저장
            out.close();                         // fout 도 함께 닫힌다
            System.out.println("성공적으로 쓰기를 마쳤습니다.");

            System.out.println("---- UTF-8 로 읽기 (인코딩 ≠ 디코딩) ----");
            read("UTF-8");
            System.out.println("---- MS949 로 읽기 (인코딩 = 디코딩) ----");
            read("MS949");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void read(String charset) throws IOException {
        FileInputStream fin = new FileInputStream("hangul.out");
        InputStreamReader in = new InputStreamReader(fin, charset);
        int c;
        System.out.println("디코딩 문자 집합은 " + in.getEncoding());
        while ((c = in.read()) != -1) {
            System.out.print((char) c);
        }
        System.out.println();
        in.close();
    }
}
```
<!-- /code -->

**실행 결과**

```text
인코딩 문자 집합은 MS949
성공적으로 쓰기를 마쳤습니다.
---- UTF-8 로 읽기 (인코딩 ≠ 디코딩) ----
디코딩 문자 집합은 UTF8
�ѱ� 32.3
---- MS949 로 읽기 (인코딩 = 디코딩) ----
디코딩 문자 집합은 MS949
한글 32.3
```

- MS949로 저장한 한글을 UTF-8로 읽으면 깨지고, 같은 인코딩(MS949)으로 읽으면 제대로 나온다. 숫자 `32.3`은 두 방식 모두 1바이트씩이라 깨지지 않는다.
- `getEncoding()`은 `UTF-8`이 아니라 `UTF8`을 돌려준다.

---

## [실습] 콘솔에서 읽어 들이고 FileWriter로 출력

`13-2 파일2` · 📄 [`ConsoleToFileWriter.java`](ConsoleToFileWriter.java)

<!-- code: ConsoleToFileWriter.java -->
```java
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

public class ConsoleToFileWriter {
    public static void main(String[] args) {
        try {
            System.out.println(">> ");
            InputStreamReader in = new InputStreamReader(System.in);
            FileWriter fout = new FileWriter("console.out");          // 강의: "c:\\Temp\\test.txt"
            int c;
            // 강의 코드: while ((c = in.read()) != 13)  → Enter 의 '\r'(13) 에서 멈춘다 (Windows 콘솔)
            // 💡 '\r' 이 없는 환경(리눅스, 입력 파이프)에서도 멈추도록 '\n'(10) 과 EOF(-1) 도 검사
            while ((c = in.read()) != 13 && c != 10 && c != -1)
                fout.write(c);
            in.close();
            fout.close();
            System.out.println("성공적으로 쓰기를 마쳤습니다.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과** (`hello java` 입력)

```text
>> 
성공적으로 쓰기를 마쳤습니다.
```

- 입력한 내용은 `console.out`에 저장된다.
- ⚠ 강의 코드는 `!= 13`(`'\r'`)만 검사한다. `'\r'`이 들어오지 않는 환경(리눅스, 입력 파이프)에서도 끝나도록 `'\n'`과 -1도 검사했다.

---

## [실습] BufferedOutputStream

`13-2 파일2` · 📄 [`BufferedOutputStreamTest.java`](BufferedOutputStreamTest.java)

<!-- code: BufferedOutputStreamTest.java -->
```java
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class BufferedOutputStreamTest {
    public static void main(String[] args) {
        InputStreamReader in = new InputStreamReader(System.in);
        BufferedOutputStream out = new BufferedOutputStream(System.out, 5);   // 버퍼 크기 5바이트
        try {
            int c;
            System.out.println(">> ");
            while ((c = in.read()) != 13 && c != 10 && c != -1) {   // 강의: != 13 (💡 '\n', EOF 도 검사)
                out.write(c);                    // 버퍼가 5바이트 차면 그때 한꺼번에 출력
            }
            System.out.println("성공적으로 쓰기를 마쳤습니다.");
            // 버퍼 크기를 5로 설정하여 5글자 출력 2글자는 버퍼에 남음 (7글자 입력 시)
            out.flush();                         // 버퍼에 남아 있던 문자 출력
            System.out.println();
            in.close();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과** (`ABCDEFG` 입력)

```text
>> 
ABCDE성공적으로 쓰기를 마쳤습니다.
FG
```

- 버퍼(5바이트)가 차서 `ABCDE`가 먼저 나오고, 남은 `FG`는 `flush()`를 호출한 뒤에 나온다.

---

## [실습] Scanner로 콘솔에서 정수값 읽기

`13-3 파일3` · 📄 [`ScannerConsoleTest.java`](ScannerConsoleTest.java)

<!-- code: ScannerConsoleTest.java -->
```java
import java.util.Scanner;

public class ScannerConsoleTest {
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print(">> ");
            while (sc.hasNextInt()) {            // 다음 토큰이 정수일 때만 반복
                int i = sc.nextInt();
                System.out.println("입력 값 : " + i);
                System.out.print(">> ");
            }
            System.out.println("입력이 완료되었습니다.");   // 정수가 아닌 값(또는 입력 끝)이 오면 종료
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과** (`10 20 30 a` 입력)

```text
>> 입력 값 : 10
>> 입력 값 : 20
>> 입력 값 : 30
>> 입력이 완료되었습니다.
```

- 정수가 아닌 `a`에서 `hasNextInt()`가 `false`가 되어 끝난다.

---

## [실습] Scanner를 사용하면서 범하기 쉬운 오류

`13-3 파일3` · 📄 [`ScannerPitfallTest.java`](ScannerPitfallTest.java)

`scanner-test.txt`의 내용은 `77`(줄바꿈)`hello`이다.

<!-- code: ScannerPitfallTest.java -->
```java
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class ScannerPitfallTest {
    public static void main(String[] args) throws IOException {
        File in = new File("scanner-test.txt");          // 강의: "c:\\Temp\\test.txt" (내용: 77 줄바꿈 hello)

        System.out.println("---- 오류 : nextInt() 다음 nextLine() ----");
        Scanner sc = new Scanner(in);
        int i = sc.nextInt();                            // 77 만 읽고, 뒤의 줄바꿈은 남는다
        String s = sc.nextLine();                        // 남은 줄바꿈까지만 읽음 → 빈 문자열
        System.out.println(i + ", " + s);
        sc.close();

        System.out.println("---- 해결 1 : next() ----");
        sc = new Scanner(in);
        i = sc.nextInt();
        s = sc.next();                                   // nextLine 을 수정 : 공백 · 줄바꿈을 건너뛰고 다음 토큰
        System.out.println(i + ", " + s);
        sc.close();

        System.out.println("---- 해결 2 : nextLine() + Integer.parseInt() ----");
        sc = new Scanner(in);
        i = Integer.parseInt(sc.nextLine());             // 한 줄("77")을 통째로 읽어 정수로 변환
        s = sc.nextLine();
        System.out.println(i + ", " + s);
        sc.close();
    }
}
```
<!-- /code -->

**실행 결과**

```text
---- 오류 : nextInt() 다음 nextLine() ----
77, 
---- 해결 1 : next() ----
77, hello
---- 해결 2 : nextLine() + Integer.parseInt() ----
77, hello
```

- `nextInt()` 뒤의 `nextLine()`은 77 뒤에 남은 줄바꿈만 읽어 빈 문자열이 된다.

---

## [실습1] PrintWriter 사용하여 저장하기

`13-4 파일4` · 📄 [`PrintWriterTest.java`](PrintWriterTest.java)

<!-- code: PrintWriterTest.java -->
```java
import java.io.PrintWriter;
import java.util.Scanner;

public class PrintWriterTest {
    public static void main(String[] args) {
        try {
            PrintWriter pw = new PrintWriter("test3.out");          // 강의: "c:\\Temp\\test3.txt"
            String input = "1 또는 2 또는 red 또는 blue";
            Scanner s = new Scanner(input);                         // 문자열을 입력 소스로
            s.useDelimiter("\\s*또는\\s*");                          // 구분자 : 앞뒤 공백을 포함한 "또는"
            pw.println(s.nextInt());                                // int 를 그대로 출력 (문자로 바꿀 필요 없음)
            pw.println(s.nextInt());
            pw.println(s.next());
            pw.println(s.next());
            s.close();
            pw.close();                                             // close() 해야 버퍼 내용이 파일에 기록된다

            Scanner check = new Scanner(new java.io.File("test3.out"));   // 💡 저장된 내용 확인
            while (check.hasNextLine()) System.out.println(check.nextLine());
            check.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
1
2
red
blue
```

- `test3.out`에 네 줄이 저장된다. 마지막 확인 코드가 그 내용을 출력한다.

---

## [실습2] 줄 번호 붙여 저장하기

`13-4 파일4` · 📄 [`LineNumberTest.java`](LineNumberTest.java)

<!-- code: LineNumberTest.java -->
```java
import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

public class LineNumberTest {
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("입력 파일명 >> ");
            String inFile = sc.next();
            System.out.print("출력 파일명 >> ");
            String outFile = sc.next();

            File reader = new File(inFile);
            Scanner in = new Scanner(reader);           // 파일을 입력 소스로
            PrintWriter out = new PrintWriter(outFile);

            int lineNumber = 1;
            while (in.hasNextLine()) {
                String line = in.nextLine();
                out.println("/* " + lineNumber + " */ " + line);
                lineNumber++;
            }
            in.close();
            out.close();
            System.out.println("작업을 성공적으로 마쳤습니다.");

            Scanner check = new Scanner(new File(outFile));   // 💡 저장된 내용 확인
            while (check.hasNextLine()) System.out.println(check.nextLine());
            check.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과** (`Hello.txt numbered.out` 입력)

```text
입력 파일명 >> 출력 파일명 >> 작업을 성공적으로 마쳤습니다.
/* 1 */ public class Hello {
/* 2 */     public static void main(String[] args) {
/* 3 */         System.out.println("Hello");
/* 4 */     }
/* 5 */ }
```

---

## split을 이용한 토큰 분리

`13-5 파일5` · 📄 [`SplitTokenTest.java`](SplitTokenTest.java)

<!-- code: SplitTokenTest.java -->
```java
import java.util.Scanner;

public class SplitTokenTest {
    public static void main(String[] args) {
        Scanner stdin = new Scanner(System.in);
        System.out.print("콤마로 분리된 정수들을 입력 : ");
        String input = stdin.nextLine();
        String[] st = input.split("[,]+");       // 콤마가 한 번 이상 나오는 곳에서 자른다
        for (int i = 0; i < st.length; i++) {
            int n = Integer.parseInt(st[i]);
            System.out.println(n);
        }
    }
}
```
<!-- /code -->

**실행 결과** (`10,20,,30` 입력)

```text
콤마로 분리된 정수들을 입력 : 10
20
30
```

- `[,]+`는 콤마가 이어져도 한 번에 자른다. `split(",")`이면 빈 문자열이 생겨 `NumberFormatException`이 난다.

---

## [실습] 토큰 분리하기: 반별 평균

`13-5 파일5` · 📄 [`ScoreAverageTest.java`](ScoreAverageTest.java)

<!-- code: ScoreAverageTest.java -->
```java
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class ScoreAverageTest {
    public static void main(String[] args) {
        try {
            File gradeFile = new File("score.txt");          // 강의: "c:\\Temp\\score.txt"
            Scanner inFile = new Scanner(gradeFile);
            while (inFile.hasNextLine()) {
                String line = inFile.nextLine();             // 예: "1반:8:10:7:6:5"
                String[] st = line.split("[:]+");            // 토큰 분리 → {"1반", "8", "10", "7", "6", "5"}
                double sum = 0;
                for (int n = 1; n < st.length; n++)          // 0번은 반 이름이므로 1번부터
                    sum += Integer.parseInt(st[n]);          // 정수형 변경
                System.out.printf("%s 평균 %5.2f\n", st[0], sum / (st.length - 1));
            }
            inFile.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
1반 평균  7.20
2반 평균  6.71
3반 평균  7.33
4반 평균  7.75
```

---

## useDelimiter를 이용한 토큰 분리

`13-5 파일5` · 📄 [`DelimiterTest.java`](DelimiterTest.java)

<!-- code: DelimiterTest.java -->
```java
import java.util.Scanner;

public class DelimiterTest {
    public static void main(String[] args) {
        String input = "one::two::three";
        Scanner sc = new Scanner(input);
        sc.useDelimiter("::");
        System.out.println(sc.next() + " / " + sc.next() + " / " + sc.next());

        input = "one , two , three";
        sc = new Scanner(input);
        sc.useDelimiter("\\s+,\\s+");                     // 공백 1개 이상 + 콤마 + 공백 1개 이상
        System.out.println(sc.next() + " / " + sc.next() + " / " + sc.next());

        System.out.println("---- [실습] useDelimiter ----");
        input = "1 또는 2 또는 red 또는 blue";
        Scanner s = new Scanner(input);
        s.useDelimiter("\\s*또는\\s*");
        System.out.println(s.nextInt());
        System.out.println(s.nextInt());
        System.out.println(s.next());
        System.out.println(s.next());
        s.close();

        System.out.println("---- 💡 구분자를 \"또는\" 만 쓰면 ----");
        s = new Scanner(input);
        s.useDelimiter("또는");
        System.out.println("[" + s.next() + "]");          // "1 " : 공백이 붙은 채로 잘린다
        s.close();
    }
}
```
<!-- /code -->

**실행 결과**

```text
one / two / three
one / two / three
---- [실습] useDelimiter ----
1
2
red
blue
---- 💡 구분자를 "또는" 만 쓰면 ----
[1 ]
```

---

## [실습] 객체 직렬화 하기 · 복원 · transient

`13-6 파일6` · 📄 [`SerializationTest.java`](SerializationTest.java)

<!-- code: SerializationTest.java -->
```java
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Iterator;
import java.util.Vector;

public class SerializationTest {

    static class Student implements Serializable {   // 직렬화 하기 위해 인터페이스 구현
        String name;
        int id;
        String address;

        public Student(int id, String name, String add) {
            this.id = id;
            this.name = name;
            this.address = add;
        }
        public int getID() { return id; }
        public String getName() { return name; }
        public String getAddress() { return address; }
    }

    static class TransientStudent implements Serializable {
        String name;
        transient int id;                             // 직렬화 시에 제외됨 → 복원하면 기본값 0
        String address;

        public TransientStudent(int id, String name, String add) {
            this.id = id;
            this.name = name;
            this.address = add;
        }
        public int getID() { return id; }
        public String getName() { return name; }
        public String getAddress() { return address; }
    }

    public static void main(String[] args) {
        Vector<Object> v = new Vector<>();            // 강의 코드 : raw 타입 Vector
        v.add(new Student(2011, "홍길동", "경북 구미시"));
        v.add(new Student(2011, "장길산", "서울 도봉구"));
        v.add(new TransientStudent(2011, "임꺽정", "강원 춘천시"));
        try {
            FileOutputStream fos = new FileOutputStream(new File("test3.ser"));   // 강의: "c:\\Temp\\test3.txt"
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(v);                       // 직렬화 : Vector 와 그 안의 객체들을 통째로
            oos.close();
            System.out.println("성공적으로 마쳤습니다.");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            FileInputStream fis = new FileInputStream(new File("test3.ser"));
            ObjectInputStream ois = new ObjectInputStream(fis);
            Vector<?> v2 = (Vector<?>) ois.readObject();   // 직렬화된 객체 읽기 (Object 로 반환 → 형변환)
            ois.close();
            Iterator<?> ite = v2.iterator();
            while (ite.hasNext()) {
                Object o = ite.next();
                if (o instanceof Student s) {
                    System.out.println(s.getID() + s.getName() + s.getAddress());
                } else if (o instanceof TransientStudent t) {
                    System.out.println(t.getID() + t.getName() + t.getAddress() + "   ← transient id");
                }
            }
        } catch (Exception e) {                       // IOException, ClassNotFoundException
            e.printStackTrace();
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
성공적으로 마쳤습니다.
2011홍길동경북 구미시
2011장길산서울 도봉구
0임꺽정강원 춘천시   ← transient id
```

- `transient`인 `id`는 저장되지 않아 복원하면 0이다.
- 강의 코드는 raw 타입 `Vector`와 `(Student) ite.next()` 형변환을 썼다. 정리 코드는 `Vector<Object>`와 `instanceof` 패턴 매칭으로 두 클래스를 함께 처리했다.

---

## File 클래스: isFile · list · length · mkdir

`13-7 파일7` · 📄 [`FileClassTest.java`](FileClassTest.java)

<!-- code: FileClassTest.java -->
```java
import java.io.File;

public class FileClassTest {
    public static void main(String[] args) {
        System.out.println("---- isFile · getPath ----");
        File f = new File("score.txt");                   // 강의: "c:\\windows\\system.ini"
        String res;
        if (f.isFile())                                   // 파일 타입이면
            res = "파일";
        else                                              // 디렉터리 타입이면
            res = "디렉터리";
        System.out.println(f.getPath() + "은 " + res + "입니다.");

        System.out.println("---- list · length ----");
        f = new File("java_sample");                      // 강의: "c:\\tmp\\java_sample"
        String[] filenames = f.list();                    // 파일명 리스트 얻기
        java.util.Arrays.sort(filenames);                 // 💡 list() 의 순서는 정해져 있지 않아서 정렬
        for (int i = 0; i < filenames.length; i++) {
            File sf = new File(f, filenames[i]);          // File(File parent, String child)
            System.out.print(filenames[i]);
            System.out.println("\t파일 크기: " + sf.length());
        }

        System.out.println("---- mkdir ----");
        File dir = new File("Texts");                     // 강의: "C:/Texts"
        boolean bool = dir.mkdir();                       // 이미 있으면 false
        System.out.println("Directory created? " + bool);
        System.out.println("Directory created again? " + dir.mkdir());
        dir.delete();                                     // 💡 확인용으로 만든 디렉터리 삭제
    }
}
```
<!-- /code -->

**실행 결과**

```text
---- isFile · getPath ----
score.txt은 파일입니다.
---- list · length ----
a.txt	파일 크기: 4
b.txt	파일 크기: 12
---- mkdir ----
Directory created? true
Directory created again? false
```

---

## [실습] File 클래스 사용하기

`13-7 파일7` · 📄 [`FileInfoTest.java`](FileInfoTest.java)

<!-- code: FileInfoTest.java -->
```java
import java.io.File;
import java.util.Scanner;

public class FileInfoTest {                               // 강의: public class ProgramBasic extends JFrame (JFrame 은 필요 없음)
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println(" 파일 명 입력 >> ");
        String str = in.next();
        File f = new File(str);
        if (f.exists()) {
            if (f.isFile()) {
                System.out.println("파일입니다");
                long t = f.lastModified();
                System.out.print("\t파일 크기: " + f.length());
                System.out.printf("\t수정한 시간: %tb %td %ta %tT\n", t, t, t, t);
            } else if (f.isDirectory()) {
                System.out.println("디렉토리입니다");
                File[] fnames = f.listFiles();
                for (File sf : fnames) {
                    long t = sf.lastModified();
                    System.out.print(sf.getName());       // 💡 어떤 파일인지 보이도록 이름도 출력
                    System.out.print("\t파일 크기: " + sf.length());
                    System.out.printf("\t수정한 시간: %tb %td %ta %tT\n", t, t, t, t);
                }
            }
        } else {
            System.out.println("입력한 이름의 파일이나 디렉토리가 존재하지 않습니다.");
        }
        in.close();
    }
}
```
<!-- /code -->

**실행 결과** (`java_sample` 입력)

```text
 파일 명 입력 >> 
디렉토리입니다
a.txt	파일 크기: 4	수정한 시간: 12월 09 수 09:56:35
b.txt	파일 크기: 12	수정한 시간: 12월 09 수 09:56:35
```

**실행 결과** (`none.txt` 입력)

```text
 파일 명 입력 >> 
입력한 이름의 파일이나 디렉토리가 존재하지 않습니다.
```

- 수정한 시간은 실행하는 컴퓨터와 시각에 따라 다르다.

---

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../13-1-stream-byte-stream.md) · **[💻 예제 코드](README.md)** · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/files1/README.md) · [📮 과제](../../4-assignment/files1/README.md)

[◀ 13-7. 파일 7: 파일 관리 (File 클래스)](../13-7-file-class.md) · 다음: [13주차 퀴즈 ▶](../../2-quiz/README.md)
