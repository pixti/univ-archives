# 7. 파일 입출력 (13주차)

[🏠 기말 대비 목록](README.md) · [◀ 6. 지네릭과 컬렉션](6-generics-collections.md) · 다음: [실전 모의고사 ▶](8-mock-exam.md)

---

**출제 안내**: 13강 퀴즈는 **빈칸 채우기 (a)\~(o) · O/X 3문항 · 실행 결과 쓰기 3문항**이었고, 강의 자료의 문장과 실습 코드가 그대로 나왔다. 빈칸은 클래스 이름, 실행 결과는 `getEncoding()`과 `useDelimiter()`가 핵심이다.

> 📝 **꼭 풀 것**: 문제 1(★ 빈칸 (a)\~(o)), 문제 2(O/X `readChars`), 문제 3(★ `getEncoding` · `useDelimiter` 실행 결과)

## 먼저 외울 것

| 목적 | 바이트 스트림 (`~Stream`) | 문자 스트림 (`~Reader` · `~Writer`) |
|---|---|---|
| 최상위 추상 클래스 | `InputStream` · `OutputStream` | `Reader` · `Writer` |
| 파일 기본 | `FileInputStream` · `FileOutputStream` | `FileReader` · `FileWriter` (기본 인코딩 고정, 파일명만) |
| 기본형 그대로 저장 | `DataInputStream` · `DataOutputStream` | — |
| 바이트 ↔ 문자 변환 (인코딩 지정) | — | `InputStreamReader` · `OutputStreamWriter` |
| 버퍼 | `BufferedInputStream` · `BufferedOutputStream` | `BufferedReader` · `BufferedWriter` |
| 서식 출력 | — | `PrintWriter` (`println(255)` 바로 가능) |
| 객체 저장 | `ObjectInputStream` · `ObjectOutputStream` | — |

![바이트 스트림과 문자 스트림 계층](../week13-file-io/1-lecture/images/stream-hierarchy.svg)

**보조 스트림은 감싸서 만든다** (생성자에 파일명이 아니라 스트림 객체를 넘긴다)

```java
DataOutputStream  dos = new DataOutputStream(new FileOutputStream("a.dat"));
OutputStreamWriter ow = new OutputStreamWriter(new FileOutputStream("a.txt"), "UTF-8");
BufferedReader     br = new BufferedReader(new FileReader("a.txt"));
```

![스트림 연결](../week13-file-io/1-lecture/images/stream-chaining.svg)

| 크기 규칙 | 값 |
|---|---|
| `int` / `double` / `boolean` (`DataOutputStream`) | 4 / 8 / 1 바이트 |
| `writeChar('A')` · 자바 `char` | 2바이트 (유니코드) |
| `writeChars("ABC")` | 글자당 2바이트 → 6바이트, **길이 정보 없음** |
| `writeUTF(s)` | 길이 2바이트 + UTF-8 내용 |
| `'가'` 인코딩 | MS949 2바이트, UTF-8 3바이트 |
| 영문 · 숫자 | MS949 · UTF-8 모두 1바이트 |

- 쓴 스트림과 **짝이 맞는** 스트림으로 읽는다: `FileOutputStream` ↔ `FileInputStream`, `OutputStreamWriter` ↔ `InputStreamReader`, `writeInt` ↔ `readInt`
- `DataOutputStream`으로 쓴 값은 **같은 순서 · 같은 타입**으로 읽는다.
- 파일 입출력 메소드는 checked 예외 `IOException`을 던진다 → `try-catch` 또는 `throws IOException`
- 버퍼를 쓰는 스트림은 `close()` 또는 `flush()`를 해야 파일에 기록된다. `try (...) { }`(try-with-resources)는 자동으로 닫는다.

> ⚡ **글자 깨짐 한 줄 공식**: 저장 인코딩 ≠ 읽기 인코딩 → 한글 깨짐. 영문 · 숫자는 두 방식 모두 1바이트라 깨지지 않는다.

## 문제 1. 빈칸 채우기 (★ 퀴즈 1번)

> (a) 바이트 스트림은 ( ), ( ) 추상 클래스를 상위 클래스로 둔다.
> (b) 문자 스트림은 ( ), ( ) 추상 클래스를 상위 클래스로 둔다.
> (c) 255라는 정수형 값을 바이트 형태로 저장하면 ( ) 바이트, 문자 형태로 저장하면 ( ) 바이트로 저장된다.
> (d) ( )은 바이트를 제외한 다른 자료형 데이터는 바이트 배열로 변환한 후 저장해야 하는 불편함이 있다.
> (e) `FileOutputStream`으로 출력하면 ( )으로 읽어야 한다.
> (f) 바이트 스트림 클래스의 하나인 ( )은 데이터를 바이트 배열로 변환 없이 메모리 형태 그대로 저장 가능하다.
> (g) `DataInputStream`, `DataOutputStream`은 객체 생성 시 반드시 ( ) 객체나 ( ) 객체를 인수로 생성한다.
> (h) 자바의 문자는 ( )로 표현되어 메모리 상에 ( ) 바이트로 표현된다.
> (i) 문자 스트림으로 저장할 경우 ( ) 방식에 따라 저장되는 값이 달라진다.
> (j) `OutputStreamWriter` 생성 시 첫 번째 인수로 ( ) 객체를, 필요하면 두 번째 인수로 ( )을 지정한다.
> (k) `OutputStreamWriter`의 기본 인코딩 방식은 보통 ( )이다.
> (l) `OutputStreamWriter`로 저장된 파일은 ( )를 이용하여 읽어야 한다.
> (m) ( )와 ( )는 인코딩 방식이 기본 인코딩으로 고정되어 있고, 파일명만 기술한다.
> (n) 파일을 `Scanner`로 읽을 때 ( ) 객체를 인수로 `Scanner`를 생성하거나 ( ) 객체 대신 ( ) 객체를 사용한다.
> (o) 문자 스트림 클래스 중 ( )는 기본 자료형 데이터를 문자형으로 바꾸지 않고 바로 출력하는 메소드를 제공한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| | 정답 | 근거 한 줄 |
|:-:|---|---|
| (a) | `InputStream`, `OutputStream` | `~Stream` = 바이트 |
| (b) | `Reader`, `Writer` | `~Reader` · `~Writer` = 문자 |
| (c) | **4**, **3** (유니코드 기준 6) | `int`는 4바이트 / `'2' '5' '5'` 세 글자 |
| (d) | `FileOutputStream` | `byte`, `byte[]`만 쓴다 → `"Hi".getBytes()` 필요 |
| (e) | `FileInputStream` | 짝 맞추기 |
| (f) | `DataOutputStream` | `writeInt`, `writeDouble` … |
| (g) | `InputStream`, `OutputStream` | 보조 스트림은 기본 스트림을 감싼다 |
| (h) | 유니코드, **2** | `char`는 항상 2바이트 |
| (i) | 인코딩 | `'가'` → MS949 2바이트, UTF-8 3바이트 |
| (j) | `OutputStream`(`FileOutputStream`), 인코딩 방식 | `new OutputStreamWriter(fout, "UTF-8")` |
| (k) | `MS949` | 수업 환경(한국어 Windows). JDK 18+는 UTF-8 |
| (l) | `InputStreamReader` | 짝 맞추기 |
| (m) | `FileReader`, `FileWriter` | `new FileWriter("a.txt")` |
| (n) | `FileReader`, `FileReader`, `File` | `new Scanner(new File("a.txt"))` |
| (o) | `PrintWriter` | `pw.println(3.14)` |

**(c) 계산 과정**

```text
바이트 형태 (writeInt):  00 00 00 FF                    → 4바이트 (값과 상관없이 int는 항상 4)
문자 형태 (MS949/UTF-8): '2'(0x32) '5'(0x35) '5'(0x35)  → 3바이트
문자 형태 (유니코드):      0x0032  0x0035  0x0035         → 6바이트 (강의 자료의 예)
```

**외우는 요령 — 이름에서 답이 나온다**

| 이름 규칙 | 뜻 |
|---|---|
| `File~` | 파일에 직접 연결 (파일명 사용) |
| `Data~` · `Buffered~` · `Object~` | 다른 스트림을 **감싸는** 보조 스트림 |
| `~StreamReader` · `~StreamWriter` | 바이트 스트림 → 문자 스트림 **다리** (인코딩 지정) |

</details>

## 문제 2. O/X (퀴즈 2번)

> (a) `OutputStream` 객체는 데이터를 문자 형태로 저장한다.
> (b) `DataOutputStream`은 여러 문자들을 출력할 수 있는 `writeChars` 메소드를 제공한다.
> (c) `DataInputStream`은 여러 문자들을 읽을 수 있는 `readChars` 메소드를 제공하지 않는다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| | 답 | 이유 |
|:-:|:-:|---|
| (a) | **X** | `OutputStream`은 **바이트** 스트림의 최상위. 문자 형태는 `Writer` |
| (b) | **O** | `writeChars("ABC")` → 글자마다 2바이트, 총 6바이트 |
| (c) | **O** | `readChar()`만 있고 `readChars()`는 **없다** |

**(c)의 이유 — 길이 정보가 없다**

```text
writeChars("AB"); writeChars("CD");  →  파일: 00 41 00 42 00 43 00 44
                                              A     B     C     D
                                     → "AB" / "CD"의 경계를 알 수 없다
writeUTF("AB");                      →  파일: 00 02 41 42
                                            └길이┘ A  B   → readUTF()가 2바이트만 읽는다
```

| 출력 | 입력 | 특징 |
|---|---|---|
| `writeChar(c)` | `readChar()` | 1글자 2바이트 |
| `writeChars(s)` | ❌ 없음 → `readChar()` 반복 | 길이 정보 없음 |
| `writeUTF(s)` | `readUTF()` | 길이 + UTF-8, 문자열 저장의 정석 |

- ⚠ (c)는 문장이 "제공하지 **않음**"이라 O이다. 부정문을 끝까지 읽는다.

</details>

## 문제 3. 실행 결과 쓰기 (★ 퀴즈 3 \~ 5번)

> ❶
>
> ```java
> FileOutputStream fout = new FileOutputStream("c:\\Temp\\hangul.txt");
> OutputStreamWriter out = new OutputStreamWriter(fout);
> System.out.println("인코딩 문자 집합은 " + out.getEncoding());
> ```
>
> ❷
>
> ```java
> FileInputStream fin = new FileInputStream("c:\\Temp\\hangul.txt");
> InputStreamReader in = new InputStreamReader(fin, "UTF-8");
> System.out.println("디코딩 문자 집합은 " + in.getEncoding());
> ```
>
> ❸
>
> ```java
> String input = "1 또는 2 또는 red 또는 blue";
> Scanner s = new Scanner(input);
> s.useDelimiter("\\s*또는\\s*");
> System.out.println(s.nextInt());
> System.out.println(s.nextInt());
> System.out.println(s.next());
> System.out.println(s.next());
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답 (수업 환경 기준)**

| | 출력 |
|:-:|---|
| ❶ | `인코딩 문자 집합은 MS949` |
| ❷ | `디코딩 문자 집합은 UTF8` |
| ❸ | `1` / `2` / `red` / `blue` (한 줄에 하나씩) |

**❶ 판단 순서**

1. `new OutputStreamWriter(fout)` — 두 번째 인수(인코딩)가 **없다**.
2. → 플랫폼 기본 인코딩을 쓴다.
3. 수업 환경(한국어 Windows, JDK 17 이하) → **`MS949`**

- 💡 JDK 18 이상에서 실행하면 기본이 UTF-8이라 `UTF8`이 나온다. 답안에는 수업 기준 `MS949`를 쓰고, 필요하면 버전 차이를 함께 적는다.

**❷ 판단 순서**

1. 두 번째 인수로 `"UTF-8"`을 지정했다.
2. 그러나 `getEncoding()`은 자바 초기의 **옛 이름(historical name)**을 돌려준다 → 하이픈 없는 **`UTF8`**

| 지정한 이름 | `getEncoding()` 결과 |
|---|---|
| (생략, 수업 환경) | `MS949` |
| `"UTF-8"` | `UTF8` |
| `"MS949"` | `MS949` |
| `"US-ASCII"` | `ASCII` |

- ⚠ ❶ (MS949로 저장) → ❷ (UTF-8로 읽기) 조합이면 인코딩 ≠ 디코딩이라 **한글이 깨진다**.

**❸ 토큰 분리 따라가기**

구분자 정규식 `\\s*또는\\s*` = "공백 0개 이상 + `또는` + 공백 0개 이상"

```text
"1 또는 2 또는 red 또는 blue"
  └───┘   └───┘     └───┘      ← 구분자 (앞뒤 공백 포함)
"1"      "2"      "red"     "blue"   ← 토큰
```

| 호출 | 토큰 | 출력 |
|---|---|---|
| `nextInt()` | `"1"` → 정수 | `1` |
| `nextInt()` | `"2"` → 정수 | `2` |
| `next()` | `"red"` | `red` |
| `next()` | `"blue"` | `blue` |

- ⚠ `useDelimiter("또는")`만 쓰면 토큰이 `"1 "`처럼 공백을 포함해 `nextInt()`에서 **`InputMismatchException`**이 난다.
- 자바 문자열 안에서 정규식 `\s`는 `"\\s"`로 `\`를 두 번 쓴다.

![useDelimiter로 토큰 나누기](../week13-file-io/1-lecture/images/delimiter-tokens.svg)

</details>

## 문제 4. FileOutputStream.write(int)와 read() (연습)

> 다음 코드를 실행한 뒤 `a.out`을 `FileInputStream`의 `read()`로 5번 읽은 값을 쓰시오. 또 `read()`의 반환형이 `byte`가 아니라 `int`인 이유를 쓰시오.
>
> ```java
> FileOutputStream out = new FileOutputStream("a.out");
> out.write(65);
> out.write(-1);
> out.write(256);
> out.write(300);
> out.close();
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `65`, `255`, `0`, `44`, `-1`

**핵심**: `write(int b)`는 `int` 4바이트 중 **맨 끝 1바이트(하위 8비트)**만 저장한다. 즉 값을 256으로 나눈 나머지(0\~255)가 저장된다.

| 호출 | 2진수 (오른쪽 8비트만 저장) | 저장되는 1바이트 | `read()` 값 |
|---|---|---|:-:|
| `write(65)` | `0100 0001` | `0x41` | 65 |
| `write(-1)` | `1111 … 1111 1111` | `0xFF` | 255 |
| `write(256)` | `1 0000 0000` | `0x00` | 0 |
| `write(300)` | `1 0010 1100` (300 − 256 = 44) | `0x2C` | 44 |
| (5번째 읽기) | 파일 끝 | — | **-1** |

![write(int)는 하위 1바이트만 저장한다](../week13-file-io/1-lecture/images/write-int-lowest-byte.svg)

- `read()`는 읽은 바이트를 **0\~255**로, 파일 끝(EOF)을 **-1**로 돌려준다. `byte`(-128\~127)로는 256가지 값과 -1을 구별할 수 없어 `int`를 쓴다.
- 읽기 반복의 정석: `while ((b = in.read()) != -1) { ... }`

</details>

## 문제 5. DataOutputStream 쓰기 · 읽기 (연습)

> `DataOutputStream`으로 `writeInt(10)`, `writeDouble(3.5)`, `writeBoolean(true)` 순서로 `a.dat`에 저장했다. ❶ 파일 크기를 쓰고 ❷ 읽는 코드를 쓰시오. ❸ `new DataOutputStream("a.dat")`이 오류인 이유를 쓰시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ **13바이트**

| 메소드 | 크기 | 누적 |
|---|:-:|:-:|
| `writeInt(10)` | 4 | 4 |
| `writeDouble(3.5)` | 8 | 12 |
| `writeBoolean(true)` | 1 | 13 |

❷

```java
try (DataInputStream dis = new DataInputStream(new FileInputStream("a.dat"))) {
    int i = dis.readInt();             // 10
    double d = dis.readDouble();       // 3.5
    boolean b = dis.readBoolean();     // true
    System.out.println(i + " " + d + " " + b);
} catch (IOException e) {
    e.printStackTrace();
}
```

- 파일에는 **타입 정보가 없고 바이트만** 있다. 쓴 순서와 다르게 `readDouble()`을 먼저 부르면 앞 8바이트(int 4 + double 앞 4)를 double로 해석해 엉뚱한 값이 나온다.

❸ `DataOutputStream`은 보조 스트림이라 생성자가 `OutputStream`만 받는다 → `new DataOutputStream(new FileOutputStream("a.dat"))`

</details>

## 문제 6. 인코딩과 글자 깨짐 (연습)

> ❶ 각 식의 값을 쓰시오: `"가".getBytes("UTF-8").length`, `"가".getBytes("MS949").length`, `"A1".getBytes("UTF-8").length`
> ❷ MS949로 저장한 한글 파일을 `new InputStreamReader(fin, "UTF-8")`로 읽으면 어떻게 되는지 쓰고 고치시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ `3`, `2`, `2`

| 문자 | MS949 | UTF-8 | 자바 메모리(`char`) |
|---|:-:|:-:|:-:|
| `A`, `1` (영문 · 숫자) | 1 | 1 | 2 |
| `가` (한글) | 2 | 3 | 2 |

❷ 저장(인코딩) 방식 MS949와 읽기(디코딩) 방식 UTF-8이 달라 **한글이 깨진다**. 영문 · 숫자는 두 방식이 같은 1바이트라 정상으로 보인다.

```java
new InputStreamReader(fin, "MS949")     // 저장할 때와 같은 인코딩으로 읽는다
```

**비유**: 인코딩은 **암호표**이다. 한국어 암호표(MS949)로 적은 쪽지를 UTF-8 암호표로 풀면 엉뚱한 글자가 나온다. 영문 · 숫자는 두 암호표에서 같은 부호를 써서 우연히 맞는다.

![바이트 스트림과 문자 스트림](../week13-file-io/1-lecture/images/byte-vs-char.svg)

</details>

## 문제 7. 버퍼와 flush (연습)

> ❶ 버퍼 스트림을 쓰는 이유를 쓰시오.
> ❷ 버퍼 크기 5인 `BufferedOutputStream`으로 화면에 `"HELLOJAVA"`(9글자)를 쓰고 `flush()` 없이 프로그램이 끝나면 무엇이 출력되는가?
> ❸ `PrintWriter`로 파일에 썼는데 파일이 비어 있다. 가장 흔한 원인은?

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ 데이터를 버퍼에 모아 **한 번에** 전달해 운영체제 입출력 호출 횟수를 줄인다 → 성능 향상

❷ `HELLO`

| 쓴 글자 | 버퍼 (크기 5) | 화면 |
|---|---|---|
| `H E L L O` | `[H E L L O]` 가득 참 → **자동 출력** 후 비움 | `HELLO` |
| `J A V A` | `[J A V A _]` 아직 안 참 | `HELLO` |
| 프로그램 종료 (flush 없음) | 남은 4바이트 **버려짐** | `HELLO` |

❸ `close()` 또는 `flush()`를 하지 않았다. `println`은 버퍼에만 쓰고, 버퍼 내용은 `close()` · `flush()` 때 파일에 기록된다. → `try (PrintWriter pw = new PrintWriter("a.txt")) { ... }`로 자동으로 닫는다.

![버퍼와 flush](../week13-file-io/1-lecture/images/buffer-flush.svg)

</details>

## 문제 8. Scanner 실행 결과 (연습)

> 각 코드의 출력 결과를 쓰시오.
>
> ```java
> // ❶
> Scanner sc = new Scanner("10 20 abc 30");
> int sum = 0;
> while (sc.hasNextInt()) sum += sc.nextInt();
> System.out.println(sum + " " + sc.next());
>
> // ❷ 키보드로 20 엔터 홍길동 엔터
> Scanner kb = new Scanner(System.in);
> int age = kb.nextInt();
> String name = kb.nextLine();
> System.out.println(name + "(" + age + ")");
>
> // ❸
> System.out.println("apple,,banana,cherry".split(",").length + " "
>                  + "apple,,banana,cherry".split("[,]+").length);
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: ❶ `30 abc` ❷ `(20)` ❸ `4 3`

**❶ 따라가기**

| 다음 토큰 | `hasNextInt()` | 동작 | sum |
|---|:-:|---|:-:|
| `10` | true | 더함 | 10 |
| `20` | true | 더함 | 30 |
| `abc` | **false** | 반복 종료 | 30 |
| `sc.next()` | | `abc`를 읽음 | |

- `30`은 `abc` 뒤에 있어서 읽지 않는다.

**❷ 따라가기**

```text
입력 버퍼:  2 0 ⏎ 홍 길 동 ⏎
nextInt()  → "20"을 읽고 ⏎는 남긴다
nextLine() → 남은 ⏎까지 읽음 → 빈 문자열 ""
```

- 결과 `name = ""` → `(20)`. 고치기: `nextInt()` 뒤에 `kb.nextLine();`을 한 번 더 호출해 줄바꿈을 비운다.

![nextInt 뒤 nextLine 문제](../week13-file-io/1-lecture/images/scanner-nextline.svg)

**❸ 따라가기**

| 구분자 | 결과 배열 | 길이 |
|---|---|:-:|
| `","` | `{"apple", "", "banana", "cherry"}` (`,,` 사이 빈 문자열) | 4 |
| `"[,]+"` (콤마 1개 이상) | `{"apple", "banana", "cherry"}` | 3 |

</details>

## 문제 9. try-with-resources (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> class R implements AutoCloseable {
>     String n;
>     R(String n) { this.n = n; System.out.print("open-" + n + " "); }
>     public void close() { System.out.print("close-" + n + " "); }
> }
> try (R a = new R("a"); R b = new R("b")) { System.out.print("body "); }
> System.out.println();
> try (R a = new R("x")) { throw new IllegalStateException(); }
> catch (IllegalStateException e) { System.out.println("catch"); }
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

```text
open-a open-b body close-b close-a
open-x close-x catch
```

| 단계 | 첫 번째 try | 두 번째 try |
|:-:|---|---|
| 1 | 자원 `a` 생성 → `open-a` | 자원 `x` 생성 → `open-x` |
| 2 | 자원 `b` 생성 → `open-b` | 본문에서 예외 발생 |
| 3 | 본문 → `body` | **catch보다 먼저** 자원을 닫음 → `close-x` |
| 4 | 닫기는 **연 순서의 반대** → `close-b`, `close-a` | catch → `catch` |

- 자원은 스택처럼 **나중에 연 것을 먼저** 닫는다.
- try-with-resources의 자원 닫기는 catch · finally보다 **먼저** 실행된다.

![try-with-resources](../week13-file-io/1-lecture/images/try-with-resources.svg)

</details>

## 문제 10. 직렬화와 File (연습)

> ❶ 다음 객체 `new Member("hong", "1234", 20)`을 직렬화한 뒤 복원해 출력하면?
>
> ```java
> class Member implements Serializable {
>     String id;
>     transient String password;
>     int age;
>     Member(String id, String password, int age) { this.id = id; this.password = password; this.age = age; }
>     public String toString() { return id + "/" + password + "/" + age; }
> }
> ```
>
> ❷ `Serializable`을 구현하지 않은 객체를 `writeObject()`하면?
> ❸ `data.txt`가 없을 때 `File f = new File("data.txt");` 후 `f.exists() + " " + f.isFile() + " " + f.length()`의 값은?

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ `hong/null/20`

| 필드 | 직렬화 여부 | 복원 값 |
|---|---|---|
| `id` | O | `hong` |
| `password` (`transient`) | **X (제외)** | 기본값 `null` |
| `age` | O | `20` |

- 직렬화: `ObjectOutputStream.writeObject(obj)`, 복원: `(Member) ObjectInputStream.readObject()` (반환형이 `Object`라 형변환, `ClassNotFoundException` 처리 필요)
- `transient`는 비밀번호처럼 **저장하면 안 되는 필드**에 붙인다. `static` 필드도 객체와 함께 저장되지 않는다.

❷ `NotSerializableException` — `IOException`의 자식이라 checked 예외이다.

❸ `false false 0` — `File` 객체는 **경로 정보**일 뿐이라 만들어도 파일이 생기지 않는다. 내용을 읽고 쓰려면 스트림 · Reader · Writer가 필요하다.

| `File` 메소드 | 하는 일 |
|---|---|
| `exists()` · `isFile()` · `isDirectory()` | 존재 · 종류 확인 |
| `length()` | 크기(바이트) |
| `list()` / `listFiles()` | 디렉터리 안 이름(`String[]`) / `File[]` |
| `mkdir()` / `mkdirs()` | 한 단계 / 중간 디렉터리까지 생성 |
| `delete()` · `renameTo()` | 삭제 · 이름 변경 (`boolean` 반환) |

![객체 직렬화](../week13-file-io/1-lecture/images/serialization.svg)

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 6. 지네릭과 컬렉션](6-generics-collections.md) · 다음: [실전 모의고사 ▶](8-mock-exam.md)
