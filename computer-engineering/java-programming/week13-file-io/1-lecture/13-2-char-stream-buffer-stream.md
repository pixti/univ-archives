# 13-2. 파일 2: 문자 스트림과 버퍼 스트림

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-1. 파일 1: 스트림과 바이트 스트림 클래스](13-1-stream-byte-stream.md) · 다음: [13-3. 파일 3: Scanner 클래스 ▶](13-3-scanner.md)

> 관련 코드: [`code/DefaultEncodingTest.java`](code/DefaultEncodingTest.java), [`code/StreamWriterReaderTest.java`](code/StreamWriterReaderTest.java), [`code/ConsoleToFileWriter.java`](code/ConsoleToFileWriter.java), [`code/BufferedOutputStreamTest.java`](code/BufferedOutputStreamTest.java), [`2-quiz/FileQuiz.java`](../2-quiz/FileQuiz.java)

**목차**

1. 문자 스트림 클래스와 인코딩
2. OutputStreamWriter로 한글과 double 저장하기
3. [실습] OutputStreamWriter와 InputStreamReader
4. FileReader · FileWriter
5. [실습] 콘솔에서 읽어 들이고 FileWriter로 출력
6. 버퍼 스트림 클래스
7. [실습] BufferedOutputStream

---

## 1. 문자 스트림 클래스와 인코딩

- `Reader`, `Writer`는 추상 클래스로, 문자 스트림을 다루는 모든 클래스의 슈퍼 클래스이다.
- 대표적으로 `InputStreamReader` / `OutputStreamWriter` 클래스가 있다.
- 자바의 문자는 **유니코드**로 표현한다. 메모리에서 문자(`char`) 하나는 **2바이트**이다([2-2 기본 자료형](../../week02-basics/1-lecture/2-2-variables-and-data-types.md#2-기본-자료형-primitive-type)).
- 문자를 파일에 저장할 때는 **인코딩 방식**에 따라 실제로 저장되는 값이 달라진다.
  - **인코딩**(encoding): 출력할 때 자바의 유니코드 문자 → 파일의 바이트
  - **디코딩**(decoding): 입력할 때 파일의 바이트 → 자바의 유니코드 문자

| 인코딩 | 영어 · 숫자 | 한글 | 특징 |
|---|---|---|---|
| MS949 (CP949) | 1바이트 | 2바이트 | 한국어 Windows의 예전 기본 인코딩(EUC-KR 확장) |
| UTF-8 | 1바이트 | 3바이트 | 현재 세계 표준. 웹, 리눅스, macOS, JDK 18 이상의 기본값 |
| UTF-16 | 2바이트 | 2바이트 | 자바 메모리의 `char` 표현 방식 |

- 기본 인코딩은 플랫폼에 따라 다르다. 수업 환경(한국어 Windows, 이클립스)에서는 보통 **MS949**였다.
- 💡 **참고**: **JDK 18부터는** 운영체제와 상관없이 기본 인코딩이 **UTF-8**이다. 이 정리의 코드를 JDK 25로 실행하면 기본 인코딩이 `UTF8`로 나온다. 시험에서는 수업 기준(MS949)으로 답한다.
- 기본 인코딩 방식을 확인하려면 아래 코드를 실행한다.

<!-- code: code/DefaultEncodingTest.java#main -->
```java
public static void main(String[] args) {
    byte[] bArray = {'w'};
    InputStream is = new ByteArrayInputStream(bArray);
    InputStreamReader reader = new InputStreamReader(is);      // 인코딩을 지정하지 않음 → 기본 인코딩
    String defaultCharacterEncoding = reader.getEncoding();
    System.out.println(defaultCharacterEncoding);

    // 💡 JDK 18부터 기본 인코딩은 운영체제와 상관없이 UTF-8 이다
    System.out.println("file.encoding = " + System.getProperty("file.encoding"));
}
```
<!-- /code -->

```text
UTF8
file.encoding = UTF-8
```

수업 환경에서는 첫 줄이 `MS949`로 나온다.

---

## 2. OutputStreamWriter로 한글과 double 저장하기

- `OutputStreamWriter`는 **문자 → 인코딩된 바이트**로 바꾸는 보조 스트림이다. 실제로 파일에 쓰는 저수준 `OutputStream`을 **첫 번째 인수**로 받는다.
- 필요하면 **두 번째 인수로 인코딩 방식**을 지정한다. 생략하면 기본 인코딩이다.

```java
FileOutputStream out = new FileOutputStream("c:\\Temp\\hangul.txt");
OutputStreamWriter fout = new OutputStreamWriter(out);          // 기본 인코딩
fout.write("한글 ");
fout.write(Double.toString(d));    // double 은 문자열로 변환 후 저장
fout.close();

fout = new OutputStreamWriter(out, "UTF-16");                    // 특정 인코딩으로 저장
```

- `write()`는 문자나 문자열만 받으므로, `double` 값은 `Double.toString(d)`로 문자열로 바꿔서 저장한다([10-3 Wrapper 클래스](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#6-wrapper-클래스)).
- ★ `OutputStreamWriter`를 이용하여 저장된 파일은 **`InputStreamReader`** 를 이용하여 읽는다.
- ★ **저장 방식(인코딩)과 읽어 오는 방식(디코딩)이 다르면** 원하는 결과를 얻지 못한다(글자가 깨진다).

---

## 3. [실습] OutputStreamWriter와 InputStreamReader

`OutputStreamWriter`(기본 인코딩)로 한글과 `32.3`을 저장한 뒤, `InputStreamReader`에 `"UTF-8"`을 지정해 읽는다. 강의 환경에서는 기본 인코딩이 MS949이므로 **인코딩(MS949) ≠ 디코딩(UTF-8)** 이 되어 한글이 깨진다. 그다음 `"UTF-8"`을 빼고(기본 인코딩) 다시 읽으면 제대로 나온다.

```java
//InputStreamReader in = new InputStreamReader(fin, "UTF-8");
InputStreamReader in = new InputStreamReader(fin);
```

정리 코드는 JDK 25에서도 강의와 같은 결과가 나오도록, 저장할 때 `"MS949"`를 직접 지정했다.

<!-- code: code/StreamWriterReaderTest.java#main,read -->
```java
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
```
<!-- /code -->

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

- 한글 `"한글"`은 MS949로 4바이트(글자당 2바이트)로 저장된다. 이것을 UTF-8 규칙으로 읽으면 올바른 글자가 아니어서 `�`처럼 깨진다. 숫자 `32.3`은 두 인코딩에서 모두 1바이트씩 같은 값이라 깨지지 않는다.
- ★ `getEncoding()`은 `"UTF-8"`이 아니라 **`"UTF8"`**(하이픈 없음)을 돌려준다. 자바 초기부터 쓰던 옛 이름(historical name)을 돌려주기 때문이다. `"MS949"`는 그대로 `MS949`이다(퀴즈 4번).

---

## 4. FileReader · FileWriter

- `InputStreamReader` / `OutputStreamWriter`와 비슷한 `FileReader` / `FileWriter`가 있다.
- `FileReader` / `FileWriter`는
  - 인코딩 방식이 **기본 인코딩 방식으로 고정**되어 있고,
  - 객체를 만들 때 **Stream 객체를 지정할 필요 없이 파일명만** 쓴다.

```java
FileWriter fw = new FileWriter("a.txt");     // = new OutputStreamWriter(new FileOutputStream("a.txt"))
FileReader fr = new FileReader("a.txt");     // = new InputStreamReader(new FileInputStream("a.txt"))
FileWriter fa = new FileWriter("a.txt", true);   // 두 번째 인수 true : 이어 쓰기(append)
```

| 하고 싶은 일 | 쓸 클래스 |
|---|---|
| 기본 인코딩으로 텍스트 파일 읽기 · 쓰기 | `FileReader` / `FileWriter` (간편) |
| 인코딩을 지정해서 읽기 · 쓰기 (UTF-16 등) | `InputStreamReader` / `OutputStreamWriter` + 파일 바이트 스트림 |
| 기존 내용 뒤에 이어 쓰기 | `new FileWriter(파일명, true)` (실습 5번) |

- 💡 **참고**: JDK 11부터는 `new FileReader("a.txt", StandardCharsets.UTF_16)`처럼 `FileReader`에도 인코딩을 줄 수 있다. 수업 기준으로는 "`FileReader`는 기본 인코딩 고정"으로 기억한다.

---

## 5. [실습] 콘솔에서 읽어 들이고 FileWriter로 출력

`System.in`(키보드, 바이트 스트림)을 `InputStreamReader`로 감싸 **문자 단위로** 읽고, `FileWriter`로 파일에 쓴다. 엔터를 치면 멈춘다.

<!-- code: code/ConsoleToFileWriter.java#main -->
```java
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
```
<!-- /code -->

```text
>> 
hello java                    ← 입력
성공적으로 쓰기를 마쳤습니다.
```

- `13`은 엔터의 **캐리지 리턴**(`'\r'`) 코드이다. Windows 콘솔에서 엔터를 치면 `'\r'`(13), `'\n'`(10)이 차례로 들어온다.
- ⚠ **주의**: 리눅스 · macOS나 입력을 파일로 넘기는 경우에는 `'\r'`이 없다. 강의 코드처럼 `!= 13`만 검사하면 끝나지 않고, 입력 끝에서 `read()`가 -1을 돌려줘도 계속 반복한다. 그래서 정리 코드는 `'\n'`(10)과 -1도 함께 검사했다.
- 바이트 스트림인 `System.in`을 `InputStreamReader`로 감쌌기 때문에 **한글도 한 글자씩** 읽힌다. `System.in.read()`로 직접 읽으면 한글 한 글자가 여러 바이트로 쪼개져 읽힌다.

---

## 6. 버퍼 스트림 클래스

- **버퍼**(buffer)는 입출력 데이터를 일시적으로 저장하는 메모리이다. 버퍼를 이용하여 **운영체제의 API 호출 횟수를 줄여** 입출력 능력을 개선한다.
  - 한 글자마다 디스크에 쓰면 느리다. 여러 번 입출력되는 데이터를 버퍼에 모아 두고 **한번에 전달**한다.
- 버퍼 스트림에도 바이트 버퍼 스트림, 문자 버퍼 스트림이 있다.

| 구분 | 입력 | 출력 |
|---|---|---|
| 바이트 | `BufferedInputStream` | `BufferedOutputStream` |
| 문자 (유니코드만 처리) | `BufferedReader` | `BufferedWriter` |

- `BufferedReader`는 **한 줄씩 읽는 `readLine()`** 을 제공한다. 파일 끝이면 `null`을 돌려준다(`read()`는 -1). `BufferedWriter`는 줄을 바꾸는 `newLine()`을 제공한다.
- ★ 버퍼에 남은 데이터는 **`flush()`** 를 호출하거나 **`close()`** 해야 실제로 출력된다. `close()`는 `flush()`를 한 뒤 스트림을 닫는다. 닫지 않고 프로그램이 끝나면 버퍼의 데이터가 사라져 파일 크기가 0바이트가 될 수도 있다.

```java
BufferedReader br = new BufferedReader(new FileReader("test.txt"));
String line;
while ((line = br.readLine()) != null) {   // 한 줄씩, 끝이면 null
    System.out.println(line);              // readLine() 은 줄바꿈 문자를 떼고 돌려준다
}
br.close();                                // 안의 FileReader 도 함께 닫힌다
```

---

## 7. [실습] BufferedOutputStream

버퍼 크기를 5로 정한 `BufferedOutputStream`을 화면(`System.out`)에 연결하고, 키보드로 7글자를 입력한다.

<!-- code: code/BufferedOutputStreamTest.java#main -->
```java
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
```
<!-- /code -->

```text
>> 
ABCDEFG                                ← 입력
ABCDE성공적으로 쓰기를 마쳤습니다.
FG
```

- 버퍼가 5바이트로 꽉 찬 순간 `ABCDE`가 한꺼번에 출력된다. 남은 `FG`는 버퍼에 머물러 있다가, "성공적으로…" 메시지 뒤에 `flush()`를 호출했을 때 출력된다.

![BufferedOutputStream의 버퍼와 flush](images/buffer-flush.svg)

---

## 더 알아보기: 인코딩별 바이트 수 비교

같은 문자열도 인코딩에 따라 파일에 저장되는 바이트 수가 다르다.

| 문자 | UTF-8 | MS949 | UTF-16 (`getBytes`) |
|---|---|---|---|
| `A`, `1` (영문 · 숫자) | 1 | 1 | 2 |
| `가` (한글) | **3** | **2** | 2 |
| 파일 맨 앞 표시(BOM) | 없음 | 없음 | 2 (자바의 `UTF-16`은 붙인다) |

- `"가".getBytes(StandardCharsets.UTF_8).length` → 3, `"가".getBytes("MS949").length` → 2, `"가".getBytes(StandardCharsets.UTF_16).length` → 4(BOM 2 + 글자 2)
- 인코딩 이름은 문자열(`"UTF-8"`)이나 상수(`StandardCharsets.UTF_8`)로 준다. 상수를 쓰면 오타로 인한 `UnsupportedEncodingException`을 피할 수 있다.

### 바이트 스트림 → 문자 스트림 연결 그림

![바이트 스트림 위에 문자 스트림을 쌓는 구조](images/char-stream-layers.svg)

- 문자 스트림은 결국 **바이트 스트림 위에** 인코딩 변환을 얹은 것이다. `FileReader` / `FileWriter`는 이 조합을 기본 인코딩으로 미리 만들어 둔 것이다.

### BufferedReader의 readLine 규칙

| 상황 | `readLine()`의 결과 |
|---|---|
| 내용이 있는 줄 | 줄바꿈을 뺀 문자열 |
| 빈 줄 | `""` (빈 문자열, `null` 아님) |
| 파일 끝 | `null` |

---

## 연습문제

**01.** 빈칸을 채우시오.

1. 문자 스트림은 ( ), ( ) 추상 클래스를 상위 클래스로 둔다.
2. 자바의 문자는 ( )로 표현되어 메모리 상에 ( ) 바이트로 표현된다.
3. 문자 스트림으로 저장할 때는 ( ) 방식에 따라 저장되는 값이 달라진다.
4. `OutputStreamWriter`를 만들 때 첫 번째 인수로 ( ) 객체를, 필요하면 두 번째 인수로 ( )을 지정한다.
5. ( )와 ( )는 인코딩 방식이 기본 인코딩으로 고정되어 있고, 객체를 만들 때 파일명만 쓴다.

<details><summary>풀이</summary>

1. `Reader`, `Writer`
2. 유니코드, 2
3. 인코딩
4. `OutputStream`(`FileOutputStream`), 인코딩 방식
5. `FileReader`, `FileWriter`

</details>

**02.** 다음 코드의 실행 결과를 쓰시오(수업 환경: 기본 인코딩 MS949).

```java
OutputStreamWriter out = new OutputStreamWriter(new FileOutputStream("a.txt"));
System.out.println(out.getEncoding());
InputStreamReader in = new InputStreamReader(new FileInputStream("a.txt"), "UTF-8");
System.out.println(in.getEncoding());
```

<details><summary>풀이</summary>

```text
MS949
UTF8
```

`getEncoding()`은 자바 초기의 **옛 이름(historical name)**을 돌려준다.

| 지정한 이름 | `getEncoding()` 결과 |
|---|---|
| (생략, 수업 환경) | `MS949` (JDK 18+는 `UTF8`) |
| `"UTF-8"` | **`UTF8`** (하이픈 없음) |
| `"MS949"` | `MS949` |
| `"US-ASCII"` | `ASCII` |

</details>

**03.** MS949로 저장한 한글 파일을 `new InputStreamReader(fin, "UTF-8")`로 읽으면 어떻게 되는지 쓰고, 고치는 방법을 쓰시오.

<details><summary>풀이</summary>

인코딩(MS949)과 디코딩(UTF-8) 방식이 달라 **한글이 깨진다**(한국어 암호표로 적은 쪽지를 UTF-8 암호표로 푸는 것과 같다). 숫자 · 영어는 두 방식 모두 1바이트로 같아서 깨지지 않는다. 저장할 때와 같은 인코딩으로 읽도록 `new InputStreamReader(fin, "MS949")`로 쓰거나, 처음부터 둘 다 같은 인코딩을 지정한다.

</details>

**04.** 버퍼 스트림을 쓰는 이유를 쓰고, 버퍼 크기 5인 `BufferedOutputStream`에 `"HELLOJAVA"`(9글자)를 쓰고 `flush()`를 하지 않고 프로그램이 끝나면 화면에 무엇이 출력되는지 쓰시오.

<details><summary>풀이</summary>

- 데이터를 버퍼에 모아 한 번에 전달해서 **운영체제 API 호출 횟수를 줄여** 입출력 성능을 높인다.
- 출력 결과: **`HELLO`**

| 쓴 글자 | 버퍼 (크기 5) | 화면 |
|---|---|---|
| `H E L L O` | `[H E L L O]` 가득 참 → **자동 출력** 후 비움 | `HELLO` |
| `J A V A` | `[J A V A _]` 아직 안 참 | `HELLO` |
| 프로그램 종료 (`flush` 없음) | 남은 4바이트 **버려짐** | `HELLO` |

</details>

**05.** `BufferedReader`로 `data.txt`를 한 줄씩 읽어 줄 번호와 함께 출력하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
try (BufferedReader br = new BufferedReader(new FileReader("data.txt"))) {
    String line;
    int n = 1;
    while ((line = br.readLine()) != null) {
        System.out.println(n++ + ": " + line);
    }
} catch (IOException e) {
    e.printStackTrace();
}
```

`readLine()`은 파일 끝에서 `null`을 돌려준다. `try (...)`에 쓴 스트림은 블록이 끝나면 자동으로 닫힌다(try-with-resources).

</details>

**06.** `FileWriter`로 `log.txt`에 내용을 쓰는데, 기존 내용을 지우지 않고 뒤에 이어 쓰려면 객체를 어떻게 만드는지 쓰시오.

<details><summary>풀이</summary>

`new FileWriter("log.txt", true)` — 두 번째 인수 `true`가 이어 쓰기(append) 모드이다. 생략하거나 `false`이면 기존 내용을 지우고 새로 쓴다.

</details>

**07.** 다음 식의 값을 쓰시오.

`"가".getBytes(StandardCharsets.UTF_8).length`, `"가".getBytes("MS949").length`, `"가".getBytes(StandardCharsets.UTF_16).length`, `"A1".getBytes(StandardCharsets.UTF_8).length`

<details><summary>풀이</summary>

`3`, `2`, `4`(BOM 2바이트 포함), `2`

</details>

**08.** 다음 코드의 실행 결과를 쓰시오.

```java
BufferedReader br = new BufferedReader(new StringReader("L1\n\nL3"));
String line;
int cnt = 0, empty = 0;
while ((line = br.readLine()) != null) {
    cnt++;
    if (line.isEmpty()) empty++;
}
System.out.println(cnt + " " + empty);
```

<details><summary>풀이</summary>

`3 1` — 빈 줄은 `null`이 아니라 빈 문자열이라 반복이 계속된다.

</details>

**09.** UTF-8로 저장된 `in.txt`를 한 줄씩 읽어 MS949로 `out.txt`에 저장하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
try (BufferedReader br = new BufferedReader(
         new InputStreamReader(new FileInputStream("in.txt"), "UTF-8"));
     BufferedWriter bw = new BufferedWriter(
         new OutputStreamWriter(new FileOutputStream("out.txt"), "MS949"))) {
    String line;
    while ((line = br.readLine()) != null) {
        bw.write(line);
        bw.newLine();
    }
}
```

</details>

**10.** `FileReader`와 `InputStreamReader`의 관계를 설명하시오.

<details><summary>풀이</summary>

`FileReader`는 `InputStreamReader`의 자식 클래스로, `new InputStreamReader(new FileInputStream(파일))`을 기본 인코딩으로 미리 묶어 둔 간편 클래스이다. 인코딩을 지정하려면 `InputStreamReader`를 직접 쓴다(JDK 11부터는 `FileReader`에도 인코딩을 줄 수 있다).

</details>

---

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-1. 파일 1: 스트림과 바이트 스트림 클래스](13-1-stream-byte-stream.md) · 다음: [13-3. 파일 3: Scanner 클래스 ▶](13-3-scanner.md)
