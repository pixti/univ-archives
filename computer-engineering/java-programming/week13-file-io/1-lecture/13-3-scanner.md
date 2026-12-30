# 13-3. 파일 3: Scanner 클래스

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-2. 파일 2: 문자 스트림과 버퍼 스트림](13-2-char-stream-buffer-stream.md) · 다음: [13-4. 파일 4: PrintWriter 클래스 ▶](13-4-printwriter.md)

> 관련 코드: [`code/ScannerConsoleTest.java`](code/ScannerConsoleTest.java), [`code/ScannerPitfallTest.java`](code/ScannerPitfallTest.java)

**목차**

1. Scanner의 입력 소스
2. next 계열 메소드와 hasNext 계열 메소드
3. [실습] Scanner로 콘솔에서 정수값 읽기
4. nextLine + parseInt, FileReader · File로 Scanner 만들기
5. [실습] Scanner를 사용하면서 범하기 쉬운 오류

---

## 1. Scanner의 입력 소스

`Scanner`는 2주차부터 키보드 입력에 써 왔다([2-1 콘솔 입력](../../week02-basics/1-lecture/2-1-program-structure-console-io-import.md#3-콘솔-입력)). 키보드뿐 아니라 **파일, 문자열**에서도 다양한 형태로 값을 읽어 들일 수 있다.

| 입력 소스 | 스캐너 객체 생성 및 사용 방법 |
|---|---|
| `System.in` (키보드) | `Scanner sc = new Scanner(System.in);`<br>`int score = sc.nextInt();` |
| `File` (파일) | `Scanner sc = new Scanner(new File("scores.txt"));`<br>`while (sc.hasNextInt()) { int score = sc.nextInt(); }` |
| `String` (문자열) | `String input = "1 fish 2 fish red fish blue fish";`<br>`Scanner s = new Scanner(input);` |

- `Scanner`는 `java.util` 패키지, `File`은 `java.io` 패키지에 있다.
- `new Scanner(new File(...))`은 파일이 없으면 `FileNotFoundException`(checked 예외)을 던진다.

---

## 2. next 계열 메소드와 hasNext 계열 메소드

`next` 다음에 데이터 타입명이 붙는 형태의 메소드들을 제공한다.

| 메소드 | 읽는 것 |
|---|---|
| `String next()` | 공백 · 줄바꿈 전까지 **한 단어**(토큰) |
| `boolean nextBoolean()` | 불리안 값 |
| `byte nextByte()` | 바이트 |
| `int nextInt()` | 정수 |
| `float nextFloat()` / `double nextDouble()` | 실수 |
| `String nextLine()` | **한 줄 전체** (줄바꿈 전까지, 줄바꿈은 버린다) |

- `next()`는 **공백을 기준으로** 한 문자열을 읽고, `nextLine()`은 한 줄 전체를 읽는다.
- ★ 값과 일치하지 않는 메소드를 쓰면(예: `"abc"`를 `nextInt()`로) **`InputMismatchException`** 이 발생한다.

`has` 다음에 데이터 타입명이 붙는 메소드들은 **읽어 들일 데이터가 있는지** 확인한다.

| 메소드 | `true`인 경우 |
|---|---|
| `hasNext()` | 다음 토큰이 있다 |
| `hasNextInt()` | 다음 토큰이 **정수로 읽힐 수 있다** |
| `hasNextDouble()` 등 | 다음 토큰이 그 타입으로 읽힐 수 있다 |
| `hasNextLine()` | 다음 줄이 있다 |

- 파일을 끝까지 읽을 때 `while (sc.hasNextLine()) { String line = sc.nextLine(); }`처럼 쓴다. `BufferedReader`의 `(line = br.readLine()) != null`과 같은 역할이다.

---

## 3. [실습] Scanner로 콘솔에서 정수값 읽기

<!-- code: code/ScannerConsoleTest.java#main -->
```java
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
```
<!-- /code -->

```text
>> 10 20 30 a                       ← 입력
입력 값 : 10
>> 입력 값 : 20
>> 입력 값 : 30
>> 입력이 완료되었습니다.
```

- 한 줄에 여러 정수를 띄어 써도 공백을 기준으로 하나씩 읽는다. 정수가 아닌 `a`를 만나면 `hasNextInt()`가 `false`가 되어 반복이 끝난다.

---

## 4. nextLine + parseInt, FileReader · File로 Scanner 만들기

데이터에 맞는 `next` 메소드를 써도 되지만, `nextLine()`으로 한 줄을 읽어 들인 후 **문자열을 숫자로 변환**하는 방법도 있다.

```java
// nextInt() 이용
int number = scanner.nextInt();

// nextLine(), Integer.parseInt() 이용
String input = scanner.nextLine();
int number = Integer.parseInt(input);   // "abc" 이면 NumberFormatException
```

`FileReader` 객체를 인수로 `Scanner` 객체를 만들거나, `FileReader` 대신 `File` 객체를 쓰는 방법도 있다.

```java
// FileReader 객체를 만들고 이를 인수로 Scanner 객체 생성
FileReader reader = new FileReader("input.txt");
Scanner in = new Scanner(reader);

// FileReader 대신에 File 사용
File file = new File("input.txt");
Scanner in = new Scanner(file);
```

- `new Scanner(new FileInputStream("input.txt"))`처럼 바이트 스트림을 넘겨도 된다.

---

## 5. [실습] Scanner를 사용하면서 범하기 쉬운 오류

파일 내용이 다음과 같을 때 `nextInt()`로 77을, `nextLine()`으로 hello를 읽으려 한다.

```text
77
hello
```

<!-- code: code/ScannerPitfallTest.java#main -->
```java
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
```
<!-- /code -->

```text
---- 오류 : nextInt() 다음 nextLine() ----
77, 
---- 해결 1 : next() ----
77, hello
---- 해결 2 : nextLine() + Integer.parseInt() ----
77, hello
```

- **hello라는 문자열이 제대로 읽히지 않는다.** `nextInt()`는 숫자 `77`만 읽고 그 뒤의 줄바꿈(`↵`)을 남겨 둔다. 이어서 `nextLine()`을 부르면 **77 다음에 있는 줄바꿈 문자만** 읽고 끝나서 빈 문자열이 된다.
- 해결 방법
  1. `nextLine()` 대신 **`next()`** 로 읽는다. `next()`는 앞의 공백 · 줄바꿈을 건너뛰고 다음 토큰을 읽는다(단, 공백이 들어간 문장은 첫 단어만 읽힌다).
  2. 모든 줄을 **`nextLine()`** 으로 읽고, 숫자는 **`Integer.parseInt()`** 로 바꾼다.
  3. `nextInt()` 뒤에 `sc.nextLine();`을 한 번 더 불러 남은 줄바꿈을 비운다.
- 이 오류는 키보드 입력에서도 똑같이 생긴다(6강 [정규식 실습](../../week06-strings/1-lecture/6-4-regex-pattern-matcher.md#8-실습-정규식을-이용한-사용자-입력-값-검사), 12강 과제 `Dictionary`).

![nextInt() 뒤의 nextLine()이 빈 문자열을 읽는 이유](images/scanner-nextline.svg)

---

## 더 알아보기: Scanner와 BufferedReader 비교

| 구분 | `Scanner` | `BufferedReader` |
|---|---|---|
| 읽는 단위 | 토큰(`next`, `nextInt` …) 또는 줄(`nextLine`) | 줄(`readLine`) 또는 문자(`read`) |
| 숫자 변환 | `nextInt()`가 바로 해 준다 | 직접 `Integer.parseInt()` |
| 끝 판단 | `hasNext…()`가 `false` | `readLine()`이 `null` |
| 속도 | 느리다 (정규식으로 토큰을 나눔) | 빠르다 (버퍼) |
| 예외 | `IOException`을 던지지 않는다 | `IOException`을 처리해야 한다 |
| 알맞은 곳 | 키보드 입력, 형식이 섞인 작은 파일 | 큰 텍스트 파일 |

### 토큰 읽기와 줄 읽기를 섞을 때

```text
입력 : 3 4.5 hi↵next line↵7
nextInt() → 3, nextDouble() → 4.5, next() → "hi"
nextLine() → ""          ← hi 뒤에 남은 줄바꿈까지만
nextLine() → "next line"
hasNextInt() → true      ← 7
```

- 규칙: **토큰 메소드는 줄바꿈을 남기고, `nextLine()`은 줄바꿈까지 먹는다.** 토큰 다음에 줄 전체가 필요하면 `nextLine()`을 한 번 더 불러 비운다.

---

## 연습문제

**01.** `Scanner`로 읽을 수 있는 입력 소스 세 가지와 각각의 `Scanner` 객체 생성 코드를 쓰시오.

<details><summary>풀이</summary>

- 키보드: `new Scanner(System.in)`
- 파일: `new Scanner(new File("a.txt"))` (또는 `new Scanner(new FileReader("a.txt"))`, `new Scanner(new FileInputStream("a.txt"))`)
- 문자열: `new Scanner("1 fish 2 fish")`

</details>

**02.** 다음 코드에 `10 20 abc 30`을 입력했을 때의 출력을 쓰시오.

```java
Scanner sc = new Scanner(System.in);
int sum = 0;
while (sc.hasNextInt()) sum += sc.nextInt();
System.out.println(sum + " " + sc.next());
```

<details><summary>풀이</summary>

`30 abc` — `abc`에서 `hasNextInt()`가 `false`가 되어 반복이 끝나고, `next()`가 `abc`를 읽는다. 30은 읽지 않는다.

</details>

**03.** 다음 코드에 키보드로 `20` 엔터 `홍길동` 엔터를 입력하면 출력이 어떻게 되는지 쓰고, 고치시오.

```java
Scanner sc = new Scanner(System.in);
int age = sc.nextInt();
String name = sc.nextLine();
System.out.println(name + "(" + age + ")");
```

<details><summary>풀이</summary>

출력은 `(20)`이다. `nextInt()`가 남긴 줄바꿈을 `nextLine()`이 읽어 `name`이 빈 문자열이 된다. `홍길동`은 읽지 않는다.

```java
int age = sc.nextInt();
sc.nextLine();                 // 남은 줄바꿈 비우기
String name = sc.nextLine();
```

또는 `int age = Integer.parseInt(sc.nextLine());`처럼 모두 `nextLine()`으로 읽는다.

</details>

**04.** `scores.txt`에 정수가 공백과 줄바꿈으로 섞여 들어 있다. 모든 정수의 합과 개수를 출력하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
Scanner sc = new Scanner(new File("scores.txt"));
int sum = 0, cnt = 0;
while (sc.hasNextInt()) {
    sum += sc.nextInt();
    cnt++;
}
sc.close();
System.out.println("합 : " + sum + ", 개수 : " + cnt);
```

`nextInt()`는 공백과 줄바꿈을 모두 구분자로 보므로 줄이 바뀌어도 이어서 읽는다. 메소드에 `throws FileNotFoundException`(또는 `IOException`)이 필요하다.

</details>

**05.** `nextInt()`로 `"3.14"`를 읽으면 어떤 예외가 나는지 쓰고, `Integer.parseInt("3.14")`는 어떤 예외가 나는지 쓰시오.

<details><summary>풀이</summary>

`nextInt()`는 `InputMismatchException`, `Integer.parseInt()`는 `NumberFormatException`이다. 둘 다 unchecked 예외이다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
Scanner sc = new Scanner("3 4.5 hi\nnext line\n7");
System.out.println(sc.nextInt() + sc.nextDouble() + sc.next() + "|" + sc.nextLine()
        + "|" + sc.nextLine() + "|" + sc.hasNextInt());
```

<details><summary>풀이</summary>

`7.5hi||next line|true` — `3 + 4.5`가 먼저 계산되어 7.5, 그 뒤로 문자열 연결이다. 첫 `nextLine()`은 `hi` 뒤의 줄바꿈만 읽는다.

</details>

**07.** 다음 코드의 실행 결과를 쓰시오.

```java
Scanner s2 = new Scanner("a,b;;c").useDelimiter("[,;]+");
List<String> toks = new ArrayList<>();
while (s2.hasNext()) toks.add(s2.next());
System.out.println(toks);
```

<details><summary>풀이</summary>

`[a, b, c]` — 쉼표나 세미콜론이 하나 이상 이어진 곳에서 자른다.

</details>

**08.** 1만 줄짜리 로그 파일을 읽을 때 `Scanner`보다 `BufferedReader`가 알맞은 이유를 쓰시오.

<details><summary>풀이</summary>

`BufferedReader`는 버퍼로 한 줄씩 빠르게 읽는다. `Scanner`는 정규식으로 토큰을 나누는 과정이 있어 큰 파일에서는 느리다.

</details>

**09.** 파일 `nums.txt`에 정수가 공백과 줄바꿈으로 섞여 있다. `BufferedReader`로 모든 정수의 합을 구하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
int sum = 0;
try (BufferedReader br = new BufferedReader(new FileReader("nums.txt"))) {
    String line;
    while ((line = br.readLine()) != null) {
        line = line.trim();
        if (line.isEmpty()) continue;
        for (String t : line.split("\\s+")) sum += Integer.parseInt(t);
    }
}
```

</details>

**10.** 다음 코드를 실행한 뒤 `n`, `a`, `b`의 값을 쓰시오.

```java
Scanner sc = new Scanner("10\nhello world\n");
int n = sc.nextInt();
String a = sc.nextLine();
String b = sc.next();
```

<details><summary>풀이</summary>

`n = 10`, `a = ""`(10 뒤의 줄바꿈 `\n`만 읽음), `b = "hello"`

</details>

**11.** 텍스트 파일 `nums.txt`의 각 줄에 정수가 하나씩 들어 있다. 합계와 평균을 출력하고, 숫자가 아닌 줄은 건너뛰는 프로그램을 작성하시오.

<details><summary>풀이</summary>

```java
int sum = 0, cnt = 0;
try (BufferedReader br = new BufferedReader(new FileReader("nums.txt"))) {
    String line;
    while ((line = br.readLine()) != null) {
        try {
            sum += Integer.parseInt(line.trim());
            cnt++;
        } catch (NumberFormatException e) {
            // 숫자가 아닌 줄은 건너뛴다
        }
    }
} catch (IOException e) {
    e.printStackTrace();
}
System.out.println("합계 : " + sum + ", 평균 : " + (cnt == 0 ? 0 : (double) sum / cnt));
```

</details>

---

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-2. 파일 2: 문자 스트림과 버퍼 스트림](13-2-char-stream-buffer-stream.md) · 다음: [13-4. 파일 4: PrintWriter 클래스 ▶](13-4-printwriter.md)
