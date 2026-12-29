# 13-5. 파일 5: 토큰 분리하기

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-4. 파일 4: PrintWriter 클래스](13-4-printwriter.md) · 다음: [13-6. 파일 6: 객체 직렬화 ▶](13-6-serialization.md)

> 관련 코드: [`code/SplitTokenTest.java`](code/SplitTokenTest.java), [`code/ScoreAverageTest.java`](code/ScoreAverageTest.java), [`code/DelimiterTest.java`](code/DelimiterTest.java), [`2-quiz/FileQuiz.java`](../2-quiz/FileQuiz.java)

**목차**

1. String의 split 메소드를 이용한 토큰 분리
2. [실습] 토큰 분리하기: 반별 평균
3. Scanner의 useDelimiter 메소드를 이용한 토큰 분리
4. [실습] useDelimiter 메소드를 이용한 토큰 분리

---

## 1. String의 split 메소드를 이용한 토큰 분리

- 한 줄의 문자열을 의미 있는 부분들(**토큰**)로 나누는 과정을 **토크나이징**(tokenizing)이라 부른다.
- 토큰은 **델리미터**(delimiter, 분리 문자)를 기준으로 나눈다. 델리미터는 **정규식**으로 쓴다([6-4 정규식](../../week06-strings/1-lecture/6-4-regex-pattern-matcher.md#1-정규식이란)).
  - `[,]+`처럼 쓴다. `[]`는 그 안의 문자 중 하나(문자 클래스), `+`는 앞의 패턴이 **한 번 이상** 나온다는 뜻이다. 그래서 `,,`처럼 콤마가 이어져도 한 번에 자른다.
- `split`은 6강에서 배웠다([6-2 split](../../week06-strings/1-lecture/6-2-split-format-practice.md#1-문자열-분리-split)). 파일에서 읽은 한 줄을 나눌 때 그대로 쓴다.

<!-- code: code/SplitTokenTest.java#main -->
```java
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
```
<!-- /code -->

```text
콤마로 분리된 정수들을 입력 : 10,20,,30        ← 입력
10
20
30
```

- `split(",")`로 자르면 `,,` 사이의 빈 문자열 `""`이 토큰으로 들어가서 `Integer.parseInt("")`에서 `NumberFormatException`이 난다. `[,]+`는 이를 막는다.

---

## 2. [실습] 토큰 분리하기: 반별 평균

`score.txt` 파일에 각 줄마다 반 이름과 점수들이 `:`로 구분되어 저장되어 있다.

```text
1반:8:10:7:6:5
2반:4:4:5:10:8:8:8
3반:6:7:9:10:7:5
4반:9:10:9:3
```

<!-- code: code/ScoreAverageTest.java#main -->
```java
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
```
<!-- /code -->

```text
1반 평균  7.20
2반 평균  6.71
3반 평균  7.33
4반 평균  7.75
```

- 반마다 점수의 개수가 달라도 `st.length - 1`(반 이름을 뺀 토큰 수)로 나누므로 맞게 계산된다.
- `%5.2f`는 전체 5칸, 소수점 아래 2자리이다. `7.20`은 4칸이라 앞에 공백이 하나 붙는다([2-1 printf](../../week02-basics/1-lecture/2-1-program-structure-console-io-import.md#서식-지정-출력-printf)).

---

## 3. Scanner의 useDelimiter 메소드를 이용한 토큰 분리

- 스캐너의 `next` 메소드를 호출하면 **기본 델리미터(공백)** 를 기준으로 값을 읽어 온다.
- `useDelimiter`를 사용하여 델리미터 패턴을 **정규식**으로 쓸 수 있다.
- 특수 문자를 쓸 때는 `\`(백슬래시)를 하나 더 붙인다. 정규식의 `\s`를 자바 문자열로 쓰면 `"\\s"`이다.

| 정규식 문자 | 의미 |
|---|---|
| `.` | 임의의 한 글자 |
| `.*` | 임의의 한 글자가 0번 이상 반복. 빈 문자열을 포함한 임의 길이의 문자열 |
| `\s` (자바: `"\\s"`) | 하나의 공백 문자 (스페이스, 탭, 줄바꿈) |
| `\s+` (자바: `"\\s+"`) | 공백 문자가 한 번 이상 반복 |
| `\s*` (자바: `"\\s*"`) | 공백 문자가 0번 이상 반복 (없어도 됨) |
| `[abc]` | 괄호 안의 임의의 문자. 즉 a 또는 b 또는 c |

```java
String input = "one::two::three";
Scanner sc = new Scanner(input);
sc.useDelimiter("::");
sc.next();     // "one"
sc.next();     // "two"
sc.next();     // "three"

input = "one , two , three";
sc = new Scanner(input);
sc.useDelimiter("\\s+,\\s+");     // 공백 1개 이상 + 콤마 + 공백 1개 이상
sc.next();     // "one"
sc.next();     // "two"
sc.next();     // "three"
```

| 방법 | 대상 | 결과 | 장점 |
|---|---|---|---|
| `문자열.split(정규식)` | `String` | `String[]`를 한 번에 | 개수를 `length`로 바로 안다 |
| `Scanner.useDelimiter(정규식)` | 문자열 · 파일 · 키보드 | `next()` · `nextInt()`로 하나씩 | `nextInt()`로 바로 숫자로 읽는다 |

---

## 4. [실습] useDelimiter 메소드를 이용한 토큰 분리

<!-- code: code/DelimiterTest.java#main -->
```java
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
```
<!-- /code -->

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

- `"\\s*또는\\s*"`는 "앞뒤에 공백이 0개 이상 붙은 `또는`"이다. 그래서 `" 또는 "` 전체가 구분자로 잘려 나가고 토큰 `1`, `2`, `red`, `blue`만 남는다(퀴즈 5번).
- 구분자를 `"또는"`만 쓰면 토큰이 `"1 "`, `" 2 "`처럼 공백이 붙은 채로 잘린다. 이때 `nextInt()`를 부르면 `"1 "`을 정수로 바꾸지 못해 `InputMismatchException`이 난다.

![useDelimiter로 토큰 나누기](images/delimiter-tokens.svg)

---

## 더 알아보기: 토큰 분리 방법 세 가지

| 방법 | 쓰는 법 | 결과 | 특징 |
|---|---|---|---|
| `String.split(정규식)` | `line.split(",")` | `String[]` | 개수를 `length`로 바로 안다. 빈 토큰이 생길 수 있다 |
| `Scanner.useDelimiter(정규식)` | `new Scanner(line).useDelimiter(",")` | `next()` · `nextInt()`로 하나씩 | 숫자로 바로 읽는다 |
| `StringTokenizer` (옛 방식) | `new StringTokenizer(line, ",")` | `nextToken()` | 정규식이 아니라 **문자 목록**, 빈 토큰을 만들지 않는다 |

### CSV 한 줄을 객체로 만들기 (파싱)

```java
String line = "kim,90,85";
String[] t = line.split(",");
String name = t[0];
int kor = Integer.parseInt(t[1].trim());   // 공백이 섞일 수 있으면 trim
int eng = Integer.parseInt(t[2].trim());
```

- 칸 수가 모자라면 `ArrayIndexOutOfBoundsException`, 숫자가 아니면 `NumberFormatException`이 난다. 실제 파일을 읽을 때는 `t.length`를 확인하고 `try-catch`로 감싼다.
- 값 안에 쉼표가 들어 있는 CSV(`"Seoul, Korea"`)는 단순 `split(",")`으로는 나눌 수 없다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
String[] a = "apple,,banana,cherry".split(",");
String[] b = "apple,,banana,cherry".split("[,]+");
System.out.println(a.length + " " + b.length);
```

<details><summary>풀이</summary>

`4 3` — `split(",")`은 `,,` 사이의 빈 문자열까지 토큰으로 만들어 `{"apple", "", "banana", "cherry"}`이고, `[,]+`는 이어진 콤마를 한 번에 잘라 `{"apple", "banana", "cherry"}`이다.

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
Scanner s = new Scanner("10 and 20 and 30");
s.useDelimiter("\\s*and\\s*");
int sum = 0;
while (s.hasNextInt()) sum += s.nextInt();
System.out.println(sum);
```

<details><summary>풀이</summary>

`60`

</details>

**03.** `students.txt`의 각 줄이 `이름/국어/영어/수학` 형식이다(예: `홍길동/90/80/70`). 각 학생의 이름과 총점을 출력하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
Scanner sc = new Scanner(new File("students.txt"));
while (sc.hasNextLine()) {
    String[] t = sc.nextLine().split("/");
    int total = 0;
    for (int i = 1; i < t.length; i++) total += Integer.parseInt(t[i]);
    System.out.println(t[0] + " " + total);
}
sc.close();
```

</details>

**04.** 정규식 `\\s+`, `\\s*`, `[abc]`, `.*`의 의미를 쓰시오.

<details><summary>풀이</summary>

- `\\s+`: 공백 문자가 1번 이상
- `\\s*`: 공백 문자가 0번 이상(없어도 됨)
- `[abc]`: a 또는 b 또는 c 중 한 글자
- `.*`: 아무 글자가 0번 이상(빈 문자열 포함, 임의 길이의 문자열)

</details>

**05.** `"one , two , three"`를 `Scanner`로 `one`, `two`, `three`로 나누려고 `useDelimiter(",")`를 썼더니 토큰이 `"one "`, `" two "`처럼 나왔다. 올바른 구분자를 쓰시오.

<details><summary>풀이</summary>

`useDelimiter("\\s*,\\s*")` (강의 예처럼 양쪽에 공백이 꼭 있으면 `"\\s+,\\s+"`도 된다)

</details>

**06.** `"kim, 90 ,85"`를 `split(",")`으로 나눈 뒤 두 번째 값을 `Integer.parseInt`하면 어떻게 되는지 쓰고 고치시오.

<details><summary>풀이</summary>

두 번째 토큰이 `" 90 "`(공백 포함)이라 `NumberFormatException`이 난다. `Integer.parseInt(t[1].trim())`처럼 공백을 지우거나, `split("\\s*,\\s*")`으로 공백까지 구분자에 넣는다.

</details>

**07.** `"10:20:30"`의 합을 `Scanner`의 `useDelimiter`로 구하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
Scanner s = new Scanner("10:20:30").useDelimiter(":");
int sum = 0;
while (s.hasNextInt()) sum += s.nextInt();   // 60
```

</details>

**08.** `scores.txt`의 각 줄이 `이름,점수1,점수2,...`(점수 개수는 줄마다 다름)이다. 각 학생의 이름과 평균을 소수 첫째 자리까지 출력하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
try (BufferedReader br = new BufferedReader(new FileReader("scores.txt"))) {
    String line;
    while ((line = br.readLine()) != null) {
        String[] t = line.split(",");
        double sum = 0;
        for (int i = 1; i < t.length; i++) sum += Integer.parseInt(t[i].trim());
        System.out.printf("%s %.1f%n", t[0], sum / (t.length - 1));
    }
}
```

</details>

---

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-4. 파일 4: PrintWriter 클래스](13-4-printwriter.md) · 다음: [13-6. 파일 6: 객체 직렬화 ▶](13-6-serialization.md)
