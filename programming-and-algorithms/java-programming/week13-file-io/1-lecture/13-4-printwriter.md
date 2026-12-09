# 13-4. 파일 4: PrintWriter 클래스

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-3. 파일 3: Scanner 클래스](13-3-scanner.md) · 다음: [13-5. 파일 5: 토큰 분리하기 ▶](13-5-tokenizing.md)

> 관련 코드: [`code/PrintWriterTest.java`](code/PrintWriterTest.java), [`code/LineNumberTest.java`](code/LineNumberTest.java)

**목차**

1. PrintWriter 클래스
2. [실습1] PrintWriter 사용하여 저장하기
3. [실습2] 파일의 각 줄에 줄 번호 붙여 저장하기
4. 파일 쓰기 방법 비교

---

## 1. PrintWriter 클래스

- 문자 스트림 클래스 중 하나로, **기본 자료형 데이터를 문자형 데이터로 바꾸지 않고 바로 출력**할 수 있는 메소드를 제공한다.
  - `FileWriter`의 `write()`는 문자 · 문자열만 받아서 `int`, `double`을 `String.valueOf()`로 직접 바꿔야 한다. `PrintWriter`는 `println(29.95)`처럼 그대로 쓰면 된다.
  - 우리가 늘 쓰던 `System.out.println()`과 같은 사용법이다.
- `print`, `println`, `printf`, `flush`, `close` 등을 제공한다.
  - `print`, `println`은 데이터를 **버퍼**에 출력한다.
  - `flush`는 버퍼 내용을 파일로 출력하고, `close`는 `flush` 후 스트림을 닫는다.

```java
PrintWriter out = new PrintWriter("output.txt");        // 파일명으로 바로
out.println(29.95);
out.println("Hello, World!");

// 또는
PrintWriter out = new PrintWriter(new FileWriter("output.txt", false), true);
out.println(29.95);
out.println("Hello, World!");
```

- 두 번째 형태에서 `FileWriter`의 `false`는 **이어 쓰기(append)를 하지 않음**(덮어쓰기), `PrintWriter`의 두 번째 인수 `true`는 **자동 flush**(`println`할 때마다 비움)이다.
- 이어 쓰기를 하려면 `new PrintWriter(new FileWriter("output.txt", true))`처럼 `FileWriter`에 `true`를 준다. `PrintWriter` 생성자에는 append 인수가 없다.
- ⚠ **주의**: `close()`(또는 `flush()`)를 하지 않으면 버퍼에 있던 내용이 파일에 저장되지 않아 **빈 파일**이 될 수 있다.

---

## 2. [실습1] PrintWriter 사용하여 저장하기

문자열 `"1 또는 2 또는 red 또는 blue"`를 `Scanner`로 토큰 분리해서(구분자는 [13-5](13-5-tokenizing.md)) 파일에 한 줄씩 저장한다.

<!-- code: code/PrintWriterTest.java#main -->
```java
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
```
<!-- /code -->

`test3.out`의 내용:

```text
1
2
red
blue
```

---

## 3. [실습2] 파일의 각 줄에 줄 번호 붙여 저장하기

입력 파일명과 출력 파일명을 키보드로 받아, 입력 파일의 각 줄 앞에 `/* 번호 */`를 붙여 출력 파일에 저장한다. **파일을 `Scanner`로 읽고 `PrintWriter`로 쓰는** 대표적인 모양이다.

<!-- code: code/LineNumberTest.java#main -->
```java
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
```
<!-- /code -->

```text
입력 파일명 >> Hello.txt                   ← 입력
출력 파일명 >> numbered.out                ← 입력
작업을 성공적으로 마쳤습니다.
/* 1 */ public class Hello {
/* 2 */     public static void main(String[] args) {
/* 3 */         System.out.println("Hello");
/* 4 */     }
/* 5 */ }
```

---

## 4. 파일 쓰기 방법 비교

| 방법 | 파일 형태 | 숫자 저장 | 읽을 때 |
|---|---|---|---|
| `DataOutputStream` (바이트) | 이진 파일 (메모장에서 깨짐) | `writeInt(x)` : 메모리 모양 그대로 | `DataInputStream`의 `readInt()` |
| `FileWriter` (문자) | 텍스트 파일 | `write(String.valueOf(x) + "\n")` : 직접 변환 | `BufferedReader` + `Integer.parseInt()` |
| `PrintWriter` (문자) | 텍스트 파일 | `println(x)` : 변환 없이 | `Scanner`의 `nextInt()` |

같은 값을 세 방법으로 저장하고 읽는 코드는 실습 3번([`StoreAndLoadTest`](../3-practice/files1/README.md))에 있다.

---

## 더 알아보기: 출력 스트림의 비교

| 클래스 | 기본형 바로 출력 | 줄바꿈 | 형식 지정 | 예외 |
|---|---|---|---|---|
| `FileWriter` | ✗ (문자 · 문자열만) | `"\n"`을 직접 | ✗ | `IOException` |
| `BufferedWriter` | ✗ | `newLine()` | ✗ | `IOException` |
| `PrintWriter` | ✅ `print(3.5)` | `println()` | ✅ `printf` | **던지지 않는다** (`checkError()`로 확인) |
| `PrintStream` (`System.out`) | ✅ | `println()` | ✅ | 던지지 않는다 |

- `PrintWriter`는 생성자에 파일 이름, `File`, `Writer`, `OutputStream` 무엇이든 받을 수 있다.
- `PrintWriter`의 출력 메소드는 `IOException`을 던지지 않아 편하지만, 쓰기에 실패해도 조용히 넘어간다. 중요한 데이터라면 `checkError()`로 확인한다.
- `System.out`도 같은 계열(`PrintStream`)이라 사용법이 똑같다. 화면 출력 코드를 `pw.println`으로 바꾸기만 하면 파일 출력이 된다.

### 이어 쓰기와 자동 flush

| 생성자 | 뜻 |
|---|---|
| `new PrintWriter("a.txt")` | 새로 쓰기 (기존 내용 삭제) |
| `new PrintWriter(new FileWriter("a.txt", true))` | **이어 쓰기** |
| `new PrintWriter(new FileWriter("a.txt"), true)` | `println`할 때마다 자동 flush |

---

## 연습문제

**01.** `PrintWriter`가 `FileWriter`보다 편리한 점을 쓰고, `close()`를 빠뜨리면 생길 수 있는 문제를 쓰시오.

<details><summary>풀이</summary>

- `int`, `double` 같은 기본 자료형을 문자열로 바꾸지 않고 `print` · `println` · `printf`로 바로 출력할 수 있다.
- `println`은 버퍼에 쓰므로, `close()`(또는 `flush()`)를 하지 않으면 버퍼의 내용이 파일에 기록되지 않아 파일이 비어 있을 수 있다.

</details>

**02.** `scores.txt`에 `PrintWriter`로 학생 3명의 이름과 점수를 `홍길동 90` 형식으로 한 줄씩 저장하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
String[] names = {"홍길동", "임꺽정", "장길산"};
int[] scores = {90, 85, 77};
try (PrintWriter pw = new PrintWriter("scores.txt")) {
    for (int i = 0; i < names.length; i++) {
        pw.println(names[i] + " " + scores[i]);   // 또는 pw.printf("%s %d%n", names[i], scores[i]);
    }
} catch (IOException e) {
    e.printStackTrace();
}
```

</details>

**03.** 2번에서 저장한 파일을 읽어 평균 점수를 출력하는 코드를 `Scanner`로 쓰시오.

<details><summary>풀이</summary>

```java
Scanner sc = new Scanner(new File("scores.txt"));
int sum = 0, cnt = 0;
while (sc.hasNext()) {
    String name = sc.next();
    sum += sc.nextInt();
    cnt++;
}
sc.close();
System.out.println("평균 : " + (double) sum / cnt);
```

</details>

**04.** 다음 두 코드의 차이를 쓰시오.

```java
PrintWriter a = new PrintWriter(new FileWriter("log.txt", true));
PrintWriter b = new PrintWriter(new FileWriter("log.txt"), true);
```

<details><summary>풀이</summary>

- `a`: `FileWriter`의 `true` → **이어 쓰기** 모드. 기존 내용 뒤에 붙인다.
- `b`: `FileWriter`는 덮어쓰기, `PrintWriter`의 `true` → `println`할 때마다 **자동 flush**.

</details>

**05.** 다음 코드에서 `sw`에 들어가는 내용을 쓰시오.

```java
StringWriter sw = new StringWriter();
PrintWriter pw = new PrintWriter(sw);
pw.printf("%d,%s%n", 3, "x");
pw.print(2.5);
pw.println(true);
pw.flush();
```

<details><summary>풀이</summary>

```text
3,x
2.5true
```

`print`는 줄을 바꾸지 않으므로 `2.5`와 `true`가 붙는다.

</details>

**06.** `FileWriter`, `BufferedWriter`, `PrintWriter` 중 `double` 값을 문자열로 바꾸지 않고 바로 쓸 수 있는 것과, 쓰기 메소드가 `IOException`을 던지지 않는 것을 쓰시오.

<details><summary>풀이</summary>

둘 다 `PrintWriter`이다.

</details>

**07.** 학생 이름과 점수 배열을 `report.txt`에 `이름   점수` 형식(이름 6칸 왼쪽 정렬, 점수 3칸)으로 저장하는 코드를 `PrintWriter`의 `printf`로 쓰시오.

<details><summary>풀이</summary>

```java
try (PrintWriter pw = new PrintWriter("report.txt")) {
    for (int i = 0; i < names.length; i++)
        pw.printf("%-6s%3d%n", names[i], scores[i]);
}
```

</details>

**08.** 기존 `log.txt`의 내용을 지우지 않고 한 줄을 추가하는 `PrintWriter` 생성 코드를 쓰시오.

<details><summary>풀이</summary>

`new PrintWriter(new FileWriter("log.txt", true))` — 이어 쓰기 여부는 `FileWriter`의 두 번째 인수로 정한다.

</details>

---

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-3. 파일 3: Scanner 클래스](13-3-scanner.md) · 다음: [13-5. 파일 5: 토큰 분리하기 ▶](13-5-tokenizing.md)
