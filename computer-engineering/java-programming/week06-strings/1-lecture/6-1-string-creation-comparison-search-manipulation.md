# 6-1. 문자열 1: String 클래스 (생성 · 비교 · 검색 · 조작)

[🏠 6주차 학습 가이드](../README.md) · **[📖 강의 노트](6-1-string-creation-comparison-search-manipulation.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 6주차 학습 가이드: 문자열](../README.md) · 다음: [6-2. 문자열 2: 문자열 분리 (split) · 문자열 포맷 · String 실습 ▶](6-2-split-format-practice.md)

> 관련 코드: [`code/StringCreate.java`](code/StringCreate.java), [`code/StringCompare.java`](code/StringCompare.java), [`code/StringSearch.java`](code/StringSearch.java), [`code/StringManipulation.java`](code/StringManipulation.java), [`2-quiz/StringQuiz.java`](../2-quiz/StringQuiz.java)

---

## 1. 문자열 저장하기

- String은 **레퍼런스형**이지만, `new`로 객체를 만들지 않고 문자열을 직접 지정해서 쓸 수 있다.
- String 객체는 **생성된 뒤에 변경할 수 없다.** 변경 가능한 문자열이 필요하면 `StringBuffer`, `StringBuilder` 클래스를 쓴다. (→ 6-3)

```java
String str1, str2, str3, str4, str5;
char [] charArray = {'I', ' ', 'L', 'o', 'v', 'e', ' ', 'Y', 'o', 'u'};
str1 = "Hi, Byeong Man";                // new 없이 객체 생성
str2 = new String(str1);                // new를 이용한 객체 생성
// str2 = new String("Hi, Byeong Man");
str3 = new String(charArray);           // 캐릭터 배열을 인자로 초기화
str4 = new String(charArray, 2, 4);     // 2번 첨자부터 4의 길이만큼

System.out.println(str1 + str2 + str3 + str4);
// Hi, Byeong ManHi, Byeong ManI Love YouLove
```

```
인덱스  0   1   2   3   4   5   6   7   8   9
문자    I  ' '  L   o   v   e  ' '  Y   o   u
                └─── 4개 ───┘     → new String(charArray, 2, 4) = "Love"
```

- 변수에는 객체를 지칭하는 레퍼런스 값이 들어가고, 객체는 별도로 있다. (`str1 -> [Hi, Byeong Man]`, `str2 -> [Hi, Byeong Man]`) `str1 = ""`을 하면 String Constant Pool에 있는 빈 문자열의 **참조값**이 저장된다. 변수에는 참조값만 있고, 객체는 힙에 따로 있다(퀴즈 1번).
- ⚠ **주의:** "str1에는 처음에 쓰레기값이 들어 있다"는 틀린 말이다. 자바에는 C 같은 "쓰레기값"이 없다. 값을 넣지 않은 **지역 변수**를 쓰면 **컴파일 에러**가 나고, **필드**는 자동으로 `null`이 된다.
- `char [] charArray = {...}`는 `new char[] {...}`에서 `new char[]`가 문법적으로 생략된 것이다. 이 생략형은 **선언과 동시에** 초기화할 때만 쓸 수 있다. 따로 대입할 때는 `charArray = new char[] {...}`처럼 써야 한다.
- `new String(배열, 시작, 개수)`의 세 번째 인자는 끝 인덱스가 아니라 **개수**다. `substring(시작, 끝)`과 헷갈리기 쉽다.
- `"Hi, Byeong Man"`처럼 리터럴로 만든 문자열은 상수 풀에 하나만 만들어져 공유된다. `new String(...)`은 매번 새 객체를 만든다. 이 차이 때문에 3절의 `==` 결과가 달라진다.

---

## 2. 문자열에서 문자 다루기

**toCharArray**: 문자열 안의 문자들에 접근할 때 쓴다.

```java
String str1 = "Hi, Byeong Man";
char[] t = str1.toCharArray();        // String을 문자배열로 변환
for (int i = 0; i < t.length; i++)
    System.out.print(t[i]);
```

**문자열 안의 문자 변경**: String 객체는 직접 변경할 수 없다는 점에 주의한다.

```java
String str = "I lobe You";
char[] t = str.toCharArray();   // 문자 배열로 변경
t[4] = 'v';                     // 특정 문자 변경
str = new String(t);            // "I love You" 문자열로 변경됨
```

- 위 코드 3줄이 답이다. 문자는 작은따옴표(`'v'`)로 쓴다. b는 인덱스 4이다. String은 불변이라 `str.charAt(4) = 'v'`처럼 직접 고칠 수 없다(퀴즈 2번).
- `charAt(i)`를 쓰면 배열로 바꾸지 않고도 i번째 문자를 **읽을** 수 있다. 하지만 바꿀 수는 없다.
- 다른 방법으로 `str.replace('b', 'v')`나 StringBuilder의 `setCharAt(4, 'v')`가 있다. (6-3)

---

## 3. 문자열 비교: equals vs ==

**equals**는 두 문자열의 구성 문자들이 같은지 검사한다.

```java
String Str1 = new String("I Love You!!");
String Str2 = Str1;
String Str3 = new String("I Love You!!");

boolean retVal;
retVal = Str1.equals( Str2 );   // true
retVal = Str1.equals( Str3 );   // true
```

**주의!!! `==` 연산자는 같은 객체를 가리키는지 검사한다.**

```java
if (Str1 == Str2) System.out.println("true");   // true
if (Str1 == Str3) System.out.println("true");   // false
// 문자의 구성은 같지만, 다른 객체이기 때문
```

![== 와 equals()](images/string-equals.svg)

- `equals()`는 실제 문자열 내용이 같은지를, `==`는 동일한 메모리 위치의 객체인지를 비교한다(퀴즈 3번).
- 문자열은 참조 자료형이라([2-2](../../week02-basics/1-lecture/2-2-variables-and-data-types.md#3-참조-자료형-reference-type)) 변수에 문자열 객체의 참조가 들어 있다. 그래서 `==`는 참조(같은 객체인지)를 비교한다.
- 직접 만든 클래스도 `equals()`를 재정의해야 내용으로 비교된다. `HashSet`에서 같은 내용의 객체를 중복으로 보게 하려면 `equals()`와 `hashCode()`를 함께 재정의한다([12-2](../../week12-generics/1-lecture/12-2-collections-iterator-set.md#6-실습-hashset-사용자-정의-객체-중복-제거)).
- 문자열 내용을 비교할 때는 **항상 `equals`** 를 쓴다. 리터럴끼리는 상수 풀 덕분에 `==`가 우연히 true일 때가 있지만 믿으면 안 된다.
- ⚠ **주의:** `String Str1`로 선언하고 `if(str1 == str2)`처럼 **소문자**로 비교하면 컴파일 에러가 난다. 자바는 대소문자를 구분한다.

---

## 4. 문자열 비교: compareTo

**compareTo**는 사전 순서를 비교한다. 크면 양수, 같으면 0, 작으면 음수를 반환한다.

```java
String Str1 = new String("I Love You!!");
String Str2 = Str1;
String Str3 = new String("I Hate You!!");
// Str1, Str2 같은 문자열인지 검사
if (Str1.compareTo(Str2) == 0) System.out.println("Equal");
else                           System.out.println("Not Equal");

// Str1이 사전 순서상 Str3보다 큰지 작은지 검사
if (Str1.compareTo(Str3) > 0)      System.out.println("Greater");
else if (Str1.compareTo(Str3) < 0) System.out.println("Less");
else                               System.out.println("Equal");
// Equal
// Greater
```

- 처음으로 **다른 글자**를 찾아 두 글자의 유니코드 값 차이를 돌려준다(퀴즈 4번).

  | 비교 | 결과 | 이유 |
  |---|---|---|
  | `"I Love..."` vs `"I Hate..."` | `4` | 인덱스 2: `'L'`(76) − `'H'`(72) |
  | `"Apple"` vs `"Banana"` | `-1` | `'A'`(65) − `'B'`(66) |
  | `"Java"` vs `"JavaScript"` | `-6` | 앞부분이 같으면 **길이 차이** 4 − 10 |
  | `"apple"` vs `"APPLE"` | `32` | `'a'`(97) − `'A'`(65) |
  | `"apple".compareToIgnoreCase("APPLE")` | `0` | 대소문자 무시 |
- ⚠ **주의:** "3번째 인덱스에서 차이"라고 세기 쉽지만, 인덱스로는 **2번**(세 번째 글자)이다.

- `compareTo()`는 `String`이 **Comparable** 인터페이스를 구현해서 가진 메소드이다. 직접 만든 클래스에 `compareTo()`를 재정의하면 `TreeSet`, `Arrays.sort`가 그 순서로 정렬한다([12-2](../../week12-generics/1-lecture/12-2-collections-iterator-set.md#comparable-인터페이스와-compareto-자세히)).

---

## 5. 문자열 검색: startsWith · endsWith · indexOf · lastIndexOf

- **startsWith**: 특정 문자열로 시작하는지 검사한다.
- **endsWith**: 특정 문자열로 끝나는지 검사한다. 둘 다 true/false를 반환한다.

```java
if (string1.startsWith("st")) ...
if (string1.endsWith("ed")) ...
```

- **indexOf**: 특정 문자열이 처음 나오는 위치
- **lastIndexOf**: 특정 문자열이 마지막으로 나오는 위치

```java
String str1 = "abcisabcisabc";
System.out.println(str1.indexOf("abc"));       // 0
System.out.println(str1.indexOf('i'));         // 3
System.out.println(str1.indexOf('i', 4));      // 8   ← 인덱스 4부터 찾기
System.out.println(str1.lastIndexOf("abc"));   // 10
System.out.println(str1.lastIndexOf('z'));     // -1 , 문자열 X
```

```
인덱스  0 1 2 3 4 5 6 7 8 9 10 11 12
문자    a b c i s a b c i s a  b  c
        ↑     ↑         ↑   ↑
     indexOf  indexOf  ('i',4)  lastIndexOf("abc")
     ("abc")  ('i')     = 8     = 10
```

- 못 찾으면 **-1**을 돌려준다. 찾은 위치를 `substring`이나 StringBuilder의 `replace`에 넘길 때는 먼저 -1인지 검사해야 한다. (6-3 SearchReplaceBuilder ⚠ 참고)
- `contains("abc")`는 포함 여부만 true/false로 알려 준다.
- ⚠ **주의:** 자바 키워드는 소문자다. `If (...)`처럼 대문자로 쓰면 컴파일되지 않는다.

---

## 6. 문자열 조작: substring · concat

- **substring**: 부분 문자열을 만든다.

```java
str.substring(20);     // str 문자열의 인덱스 20부터 끝까지 해당하는 문자열
str.substring(0, 6);   // str 문자열의 인덱스 0부터 5까지의 부분문자열
```

- **concat**: 두 문자열을 하나로 합친다.

```java
str.concat("abcd");    // str 에 "abcd" 추가
str + "abcd";          // concat 대신 + 연산자 사용 가능
```

![문자열의 인덱스와 substring](images/substring-index.svg)

- `substring(a, b)`에서 **끝 인덱스 b는 포함하지 않는다.** 길이는 `b - a`다.
- 시작 인덱스가 문자열 길이보다 크면 `StringIndexOutOfBoundsException`이 발생한다. `substring(길이)`는 빈 문자열 `""`을 돌려준다. (퀴즈 5번 ⚠ 참고)
- `concat`도 원본을 바꾸지 않고 **새 문자열**을 돌려준다. 결과를 쓰려면 `str = str.concat("abcd");`처럼 다시 대입한다.

---

## 7. 문자열 조작: replace · replaceAll · replaceFirst

- **replace**는 문자열의 일부를 치환한다. **주의!!! 치환된 결과는 새로운 문자열로 만들어진다.**

```java
str.replace('e', 'E');   // 모든 소문자 e를 대문자 E로 치환
```

- `replaceAll`과 `replaceFirst`는 replace보다 강력하다.
  - 바꿀 부분 문자열을 **문자열 패턴(정규식)** 으로 적을 수 있다.
  - `replaceAll`은 패턴과 일치하는 모든 부분을, `replaceFirst`는 첫 번째 부분만 바꾼다.

```java
String regExp = " |,|:|\\.";
String words = "one two,three:four.five";
String newStr = words.replaceAll(regExp, "-");
System.out.println(newStr);   // one-two-three-four-five
```

- 정규식 `" |,|:|\\."`는 공백 **또는** 쉼표 **또는** 콜론 **또는** 점이라는 뜻이다. `|`는 OR이다. 정규식에서 `.`은 "아무 문자"라서 진짜 점은 `\\.`으로 쓴다. (→ 6-4)
- `replace`도 일치하는 **모든** 부분을 바꾼다. 차이는 정규식을 쓰느냐이다. 글자 그대로 바꿀 때는 `replace`가 안전하다. (실습 문자열2 3번)
- ★ String 객체는 한번 생성하면 변경할 수 없다(퀴즈 5번). `str1.replace('a', 'A');`만 쓰고 다시 대입하지 않으면 str1은 그대로이다.

---

## 8. 문자열 조작: toLowerCase · toUpperCase · trim

- **toLowerCase**는 소문자로, **toUpperCase**는 대문자로 바꾼다. **두 메소드 모두 원본 문자열을 바꾸지 않는다.**

```java
String upperStr = str.toUpperCase();
String lowerStr = str.toLowerCase();
```

- **trim**: 문자열 **앞뒤의** 공백 문자를 제거한다.

```java
String str0 = " this is a test *** ";
String str1 = str0.trim();
System.out.println(str1);                    // "this is a test ***"
String str3 = str0.replaceAll("^\\s+", "");  // ltrim 예제 → "this is a test *** "
String str4 = str0.replaceAll("\\s+$", "");  // rtrim 예제 → " this is a test ***"
```

- ⚠ **주의:** trim이 가운데 공백까지 지워서 `thisisatest***`가 된다고 생각하기 쉽지만, **앞뒤 공백만** 지운다. 강의에서 trim이 중간 공백도 제거한다고 설명한 부분은 실습 자료에서 정정되었다. 앞과 뒤에 있는 공백만 제거하므로, `" abc def ".trim()`을 실행하면 `"abc def"` 문자열이 반환된다.
- `^\\s+`는 맨 앞(`^`)의 공백(`\s`) 1개 이상(`+`)이고, `\\s+$`는 맨 뒤(`$`)의 공백 1개 이상이다.
- 가운데 공백까지 모두 지우려면 `replaceAll("\\s", "")` 또는 `replace(" ", "")`를 쓴다. (실습 문자열1 2번 회문)
- Java 11부터는 `strip()`, `stripLeading()`(ltrim), `stripTrailing()`(rtrim)도 있다.

---

## 더 알아보기: String은 바뀌지 않는다 (불변 객체)

### 문자열 상수 풀

문자열 리터럴(`"Java"`)은 JVM의 **문자열 상수 풀**에 한 번만 만들어지고, 같은 리터럴은 같은 객체를 공유한다. `new String("Java")`는 풀과 상관없이 힙에 **새 객체**를 만든다.

| 코드 | `a == ?` (`a = "Java"`) | 이유 |
|---|---|---|
| `"Java"` | `true` | 같은 리터럴 → 풀의 같은 객체 |
| `"Ja" + "va"` | `true` | 리터럴끼리의 연결은 **컴파일할 때** `"Java"`로 바뀐다 |
| `c + "va"` (`c = "Ja"` 변수) | `false` | 변수가 끼면 **실행 중에** 새 객체를 만든다 |
| `new String("Java")` | `false` | 항상 새 객체 |

![문자열 상수 풀과 힙](images/string-pool.svg)

결론: **문자열 내용 비교는 항상 `equals()`**. `==`의 결과는 만든 방법에 따라 달라지므로 믿으면 안 된다.

### 불변(immutable)이라는 뜻

`String` 객체는 한 번 만들어지면 내용이 **절대 바뀌지 않는다**. `toUpperCase()`, `replace()`, `trim()`, `concat()`, `substring()`은 모두 원본을 그대로 두고 **새 문자열을 돌려준다**.

```java
String t = "banana";
t.toUpperCase();          // 결과를 버림 → t 는 여전히 "banana"
t = t.toUpperCase();      // ✅ 새 문자열을 다시 대입 → "BANANA"
```

불변이라서 여러 변수가 같은 문자열 객체를 안전하게 공유할 수 있다(상수 풀이 가능한 이유).

### 검색 메소드 정리

| 메소드 | 돌려주는 값 | 예 (`"banana"`) |
|---|---|---|
| `indexOf(str)` | 처음 나오는 위치, 없으면 **-1** | `indexOf("an")` → 1 |
| `indexOf(str, from)` | from부터 찾은 위치 | `indexOf("an", 2)` → 3 |
| `lastIndexOf(str)` | 마지막 위치 | `lastIndexOf("an")` → 3 |
| `contains(str)` | 들어 있는가 | `contains("nan")` → true |
| `startsWith` / `endsWith` | 시작 / 끝이 같은가 | |
| `charAt(i)` | i번째 문자 (범위 밖이면 예외) | `charAt(0)` → `'b'` |

### 비교 메소드 정리

| 메소드 | 대소문자 | 돌려주는 값 |
|---|---|---|
| `equals` | 구별 | `boolean` |
| `equalsIgnoreCase` | 무시 | `boolean` |
| `compareTo` | 구별 | 사전 순 차이 (음수 · 0 · 양수) |
| `compareToIgnoreCase` | 무시 | 사전 순 차이 |

---

## 연습문제

**01.** `String str = "Hello, Java!";`일 때 다음 식의 값을 쓰시오.

`str.length()`, `str.charAt(7)`, `str.indexOf('a')`, `str.lastIndexOf('a')`, `str.substring(7)`, `str.substring(0, 5)`, `str.indexOf("xyz")`

<details><summary>풀이</summary>

`12`, `'J'`, `8`, `10`, `"Java!"`, `"Hello"`, `-1`

`substring(a, b)`는 a부터 b **앞**까지이다.

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
String l1 = "java";
String l2 = "java";
String l3 = new String("java");
System.out.println((l1 == l2) + " " + (l1 == l3) + " " + l1.equals(l3));
```

<details><summary>풀이</summary>

`true false true` — 같은 리터럴은 상수 풀의 같은 객체를 공유하지만, `new String`은 새 객체를 만든다. 내용 비교는 항상 `equals()`로 한다.

</details>

**03.** 다음 식의 값을 쓰시오.

`"apple".compareTo("banana")`, `"b".compareTo("a")`, `"abc".compareTo("abcd")`, `"Java".compareTo("java")`

<details><summary>풀이</summary>

`-1`, `1`, `-1`, `-32`

처음으로 다른 글자의 코드 차이를 돌려준다('a' - 'b' = -1, 'J' - 'j' = -32). 앞부분이 모두 같으면 길이의 차이이다.

</details>

**04.** 다음 코드의 실행 결과를 쓰시오.

```java
String r = "  Hi Java  ";
r.trim();
System.out.println("[" + r + "]");
System.out.println("banana".replace('a', 'o'));
```

<details><summary>풀이</summary>

```text
[  Hi Java  ]
bonono
```

`String`은 바뀌지 않는다(immutable). `trim()`은 새 문자열을 돌려주므로 `r = r.trim();`처럼 다시 대입해야 한다.

</details>

**05.** 문자열 `s`에서 문자 `'a'`가 몇 번 나오는지 세는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
int cnt = 0;
for (int i = 0; i < s.length(); i++)
    if (s.charAt(i) == 'a') cnt++;
```

</details>

---

[🏠 6주차 학습 가이드](../README.md) · **[📖 강의 노트](6-1-string-creation-comparison-search-manipulation.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 6주차 학습 가이드: 문자열](../README.md) · 다음: [6-2. 문자열 2: 문자열 분리 (split) · 문자열 포맷 · String 실습 ▶](6-2-split-format-practice.md)
