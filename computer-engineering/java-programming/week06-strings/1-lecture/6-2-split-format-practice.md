# 6-2. 문자열 2: 문자열 분리 (split) · 문자열 포맷 · String 실습

[🏠 6주차 학습 가이드](../README.md) · **[📖 강의 노트](6-1-string-creation-comparison-search-manipulation.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 6-1. 문자열 1: String 클래스 (생성 · 비교 · 검색 · 조작)](6-1-string-creation-comparison-search-manipulation.md) · 다음: [6-3. 문자열 3: StringBuilder 클래스 ▶](6-3-stringbuilder.md)

> 관련 코드: [`code/SplitTest.java`](code/SplitTest.java), [`code/FormatTest.java`](code/FormatTest.java), [`code/IDPassword.java`](code/IDPassword.java), [`code/SearchReplace.java`](code/SearchReplace.java), [`code/VariableSum.java`](code/VariableSum.java), [`2-quiz/StringQuiz.java`](../2-quiz/StringQuiz.java)

---

## 1. 문자열 분리: split

**split**: 분리 문자를 기준으로 문자열을 나눈다.

```java
String delimStr = " ";                  // 분리 문자
String words = "minus one two,three:four.five";
String [] split = null;

split = words.split(delimStr);          // 분리 후 문자열 배열에 담음
for (String s : split) System.out.println("-"+s+"-");
```

```
-minus-
-one-
-two,three:four.five-
```

- 분리 문자가 공백 `" "` 하나뿐이라 쉼표·콜론·점에서는 나뉘지 않는다. 그래서 `two,three:four.five`가 한 덩어리로 남는다. (퀴즈 6번)
- split의 인자는 **정규식**이다. `.`, `+`, `|` 같은 특수문자로 나누려면 `\\.`처럼 이스케이프해야 한다(퀴즈 6번).

  | 코드 | 결과 |
  |---|---|
  | `words.split(" \|,\|:\|\\.")` | `minus`, `one`, `two`, `three`, `four`, `five` |
  | `"a.b.c".split(".")` | 길이 **0**: `.`은 "모든 문자"라서 전부 구분자가 된다. |
  | `"a.b.c".split("\\.")` | `a`, `b`, `c` |
- split의 두 가지 성질은 실습과 과제에서 계속 나온다.
  - 문자열 **맨 뒤**에 생기는 빈 문자열은 자동으로 지워진다.
  - **맨 앞**에 구분자가 있으면 결과 배열의 첫 원소가 빈 문자열 `""`이 된다. (실습 문자열1 1번 "2로 나오는 문제", 과제 문자열1 1번 trim)
- 구분자가 여러 개 이어질 수 있으면 `+`를 붙인다. 예: `"\\s+"`, `"( |,|\\.)+"`

---

## 2. 문자열 포맷하기: printf · String.format

- `java.io.PrintStream` 클래스의 `printf`와 `format`으로 결과를 포맷해 출력할 수 있다.
- **String 클래스의 `format`** 은 결과로 **String 객체를 반환**한다. 바로 출력하지 않고 문자열로 저장해 둘 수 있다.

```java
// PrintStream 의 printf 메소드 사용
String formatStr = "학과 %s - 최대값 : %d, 최소값 : %d, 평균 : %.1f";
System.out.printf(formatStr, depart, max, min, avg);

// String 클래스의 format 메소드로 재작성
String formatStr2 = "학과 %s - 최대값 : %d, 최소값 : %d, 평균 : %f";
String fs = String.format(formatStr2, depart, max, min, avg);
System.out.println(fs);
```

```
학과 컴퓨터공학 - 최대값 : 98, 최소값 : 72, 평균 : 85.3
학과 컴퓨터공학 - 최대값 : 98, 최소값 : 72, 평균 : 85.333333
```

- **서식 지정자:**

  | 지정자 | 의미 |
  |---|---|
  | `%s` | 문자열 |
  | `%d` | 정수 |
  | `%f` | 실수. 기본은 소수점 아래 6자리 |
  | `%.1f` | 소수점 아래 1자리까지 (반올림) |
  | `%5d` | 5칸 폭으로 오른쪽 정렬 |
  | `%n` | 줄바꿈 |
- `printf`는 줄을 바꾸지 않는다. 줄을 바꾸려면 서식 끝에 `%n`이나 `\n`을 붙인다.
- depart, max, min, avg의 값은 실행해 보려고 예제 코드에서 정했다.
- ⚠ **주의:** 같은 메소드 안에서 `String formatStr`을 두 번 선언하면 컴파일 에러(`variable already defined`)가 난다. 위 코드처럼 이름을 바꾸거나(`formatStr2`), 선언 없이 다시 대입한다.

---

## 3. [실습] 아이디와 패스워드 검사

```java
import java.util.Scanner;
public class IDPassword {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("아이디 : ");
        String login = sc.next();
        System.out.println("패스워드 : ");
        String password = sc.next();

        login = login.trim();                  // 앞뒤 공백 제거
        password = password.trim();

        login = login.toLowerCase();           // 소문자로 변환
        password = password.toLowerCase();

        if (login.equals("bmkim")) {
            if (password.equals("koala")) {
                System.out.println("아이디 패스워드 모두 일치");
            }
            else {
                System.out.println("패스워드 불일치");
            }
        }
        else {
            System.out.println("아이디 불일치");
        }
    }
}
```

- `trim()`, `toLowerCase()`는 새 문자열을 돌려주므로 `login = login.trim();`처럼 **다시 대입**한다. (String 불변)
- `sc.next()`는 공백 앞까지만 읽기 때문에 이미 앞뒤 공백이 없다. 여기서 `trim()`은 사실상 필요 없다. `nextLine()`으로 읽을 때 의미가 있다.
- 실제 서비스에서는 비밀번호를 소문자로 바꾸면 안 된다. `Koala`와 `koala`가 같은 비밀번호가 되어 버린다. 아이디만 대소문자를 무시하려면 `equalsIgnoreCase`를 쓰는 방법도 있다.

---

## 4. [실습] 부분 문자열 검색 및 치환하기

```java
import java.util.Scanner;
public class SearchReplace {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("문장 입력 : ");
        String statement = sc.nextLine();      // 공백 고려 nextLine

        System.out.println("찾고자 하는 단어 : ");
        String sword = sc.next();

        System.out.println("바꾸고자 하는 단어 : ");
        String rword = sc.next();

        statement = statement.replaceFirst(sword, rword);
        System.out.println(statement);
    }
}
```

```
문장 입력 :
I love you. You love me.
찾고자 하는 단어 :
love
바꾸고자 하는 단어 :
like
I like you. You love me.
```

- `replaceFirst`는 **첫 번째로** 일치하는 부분만 바꾼다. 모두 바꾸려면 `replaceAll`이나 `replace`를 쓴다.
- `replaceFirst`/`replaceAll`의 첫 번째 인자는 **정규식**이다. 사용자가 `.`이나 `+`가 들어간 단어를 입력하면 의도와 다르게 동작한다. 글자 그대로 찾으려면 `Pattern.quote(sword)`로 감싸거나 `replace`를 쓴다.
- 같은 프로그램을 StringBuilder로 다시 만든 버전이 6-3에 있다. → [`code/SearchReplaceBuilder.java`](code/SearchReplaceBuilder.java)

---

## 5. [실습] 가변 개수의 숫자 더하기

```java
import java.util.Scanner;
public class VariableSum {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("숫자들을 공백으로 구분하여 입력 : ");
        String statement = sc.nextLine();

        String [] split = null;
        split = statement.split(" ");
        int sum = 0;
        for (String s : split) sum += Integer.parseInt(s);
        System.out.println(sum);
    }
}
```

```
숫자들을 공백으로 구분하여 입력 :
1 2 3 4
10
```

- `Integer.parseInt(s)`는 문자열 `"12"`를 정수 `12`로 바꾼다. 숫자가 아닌 문자열이면 `NumberFormatException`이 발생한다.
- ⚠ `split(" ")`은 공백이 **두 칸 이상**이거나 맨 앞에 공백이 있으면 빈 문자열 `""`이 생긴다. 그러면 `Integer.parseInt("")`에서 `NumberFormatException`이 발생한다. `statement.trim().split("\\s+")`로 쓰면 안전하다.

---

## 더 알아보기: split의 동작 규칙과 문자열 만들기

### split(정규식)의 규칙

| 경우 | 예 | 결과 |
|---|---|---|
| 구분자 사이가 비어 있음 | `"kim,90,,85".split(",")` | `[kim, 90, , 85]` (빈 문자열 포함, 4개) |
| 끝에 빈 토큰이 있음 | `"a,b,,".split(",")` | `[a, b]` (뒤쪽 빈 문자열은 버림) |
| 정규식 구분자 | `"a1b22c333".split("[0-9]+")` | `[a, b, c]` |
| 공백 여러 칸 | `" a  b ".trim().split("\\s+")` | `[a, b]` |
| 개수 제한 | `"a:b:c:d".split(":", 2)` | `[a, b:c:d]` (최대 2개로) |

- 인자는 **정규식**이다. `.`, `|`, `+` 같은 문자로 나누려면 `split("\\.")`, `split("\\|")`처럼 이스케이프한다. `"1.2.3".split(".")`은 모든 문자가 구분자가 되어 빈 배열이 된다.

### 문자열을 만드는 방법 비교

| 방법 | 예 | 결과 |
|---|---|---|
| `+` 연결 | `"a" + 1 + 2` | `"a12"` |
| `String.format` | `String.format("%5.1f", 3.14)` | `"  3.1"` |
| `String.join` | `String.join("-", "a", "b", "c")` | `"a-b-c"` |
| `String.valueOf` | `String.valueOf(3.5)` | `"3.5"` |
| `repeat` | `"ab".repeat(3)` | `"ababab"` |

### 문자열 ↔ 숫자

| 변환 | 방법 | 잘못된 형식이면 |
|---|---|---|
| 문자열 → `int` | `Integer.parseInt("42")` | `NumberFormatException` |
| 문자열 → `double` | `Double.parseDouble("3.5")` | `NumberFormatException` |
| 숫자 → 문자열 | `String.valueOf(42)`, `"" + 42` | |

- `Integer.parseInt("42") + 1`은 43이지만, `"42" + 1`은 `"421"`이다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
String[] a = "a,b,,c".split(",");
System.out.println(Arrays.toString(a) + " " + a.length);
System.out.println(Arrays.toString("2026-12-09".split("-")));
```

<details><summary>풀이</summary>

```text
[a, b, , c] 4
[2026, 12, 09]
```

이어진 구분자 사이에는 빈 문자열이 들어간다.

</details>

**02.** 다음 코드의 실행 결과를 쓰시오. 공백은 `␣`로 표시하시오.

```java
System.out.println(String.format("%-6s|%06.2f|%x", "ab", 3.14159, 255));
```

<details><summary>풀이</summary>

`ab␣␣␣␣|003.14|ff`

`%-6s`: 6칸 왼쪽 정렬, `%06.2f`: 전체 6칸에 빈자리는 0, 소수 2자리, `%x`: 16진수

</details>

**03.** `"10 20 30"`처럼 공백으로 구분된 정수 문자열 `line`의 합을 구하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
int sum = 0;
for (String t : line.trim().split("\\s+"))
    sum += Integer.parseInt(t);
```

</details>

**04.** `printf`와 `String.format`의 차이를 쓰시오.

<details><summary>풀이</summary>

둘 다 같은 형식 문자열을 쓴다. `printf`는 화면에 바로 출력하고, `String.format`은 출력하지 않고 만든 **문자열을 돌려준다**.

</details>

---

[🏠 6주차 학습 가이드](../README.md) · **[📖 강의 노트](6-1-string-creation-comparison-search-manipulation.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 6-1. 문자열 1: String 클래스 (생성 · 비교 · 검색 · 조작)](6-1-string-creation-comparison-search-manipulation.md) · 다음: [6-3. 문자열 3: StringBuilder 클래스 ▶](6-3-stringbuilder.md)
