# 13주차 과제 · files1

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/files1/README.md) · **[📮 과제](README.md)**

[◀ 13주차 실습 · files2](../../3-practice/files2/README.md) · 다음: [13주차 과제 · files2 ▶](../files2/README.md)

| 파일 | 내용 |
|---|---|
| [CaesarCipher.java](#1-시저-암호) | 1. 시저 암호: `FileReader` · `FileWriter`로 한 글자씩, `(ch - 'a' + 3) % 26 + 'A'` |
| [FindWord.java](#2-파일에서-특정-단어를-찾아-파일-이름과-라인-번호-출력) | 2. `grep`: `Scanner`로 한 줄씩 `contains()` (⚠ `lineNum++` 위치) |
| [WordCount.java](#3-텍스트-파일의-문자-수-단어-수-라인-수) | 3. `wc`: 문자 · 단어 · 라인 수 (⚠ `split(" ")` → 16, `split("\\s+")` → 12) |

수업 자료(File1 과제)의 문제이다. 세 문제 모두 **명령행 인수**로 파일 이름을 받는다. 이 폴더에서 실행한다(`cd 4-assignment/files1`).

```bash
java CaesarCipher.java input.txt cipher.out
java FindWord.java input1.txt score
java WordCount.java test1.txt
```

---

## 1. 시저 암호

`13강 과제 · 파일1` · 📄 [`CaesarCipher.java`](CaesarCipher.java)

> 시저 암호를 구현하여 보자. 커맨드 라인 인수로 평문 파일명과 암호문 파일명을 받아들이도록 한다. 시저 암호의 규칙은 소문자를 3개 다음의 대문자로 바꾸는 것이다. 예를 들어, a의 다음 세 번째 글자는 d인데, 이의 대문자, 즉 D로, z의 다음 세 번째 글자는 c이고, 이의 대문자는 C이다.
>
> ```text
> C:\>ch15_2 input.txt output.txt
> 시저 암호로 암호화하였습니다.
> ```
>
> `input.txt` : `come to me` → `output.txt` : `FRPH WR PH`
>
> ```java
> public class Test2 {
>     public static void main(String[] args) throws IOException {
>         // command line 인수 개수 파악 및 개수 오류 처리
>         // 입력 파일, 출력 파일 파악
>         // FileReader와 FileWriter 객체 생성
>         // 입력 스트림에서 1바이트 읽고 이를 변환하여 출력 스트림에 저장. 이 과정을 반복
>         // FileReader와 FileWriter 객체 닫기
>     }
> }
> ```

원래 클래스 이름은 `Test2`, 결과 파일은 `output.txt`였다.

<!-- code: CaesarCipher.java -->
```java
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class CaesarCipher {                       // 원래: Test2
    public static void main(String[] args) throws IOException {
        // command line 인수 개수 파악 및 개수 오류 처리
        if (args.length != 2) {
            System.out.println("사용법: java CaesarCipher <평문파일명> <암호문파일명>");
            return;
        }

        // 입력 파일, 출력 파일 파악
        String inputFile = args[0];
        String outputFile = args[1];

        // FileReader와 FileWriter 객체 생성
        FileReader fr = new FileReader(inputFile);
        FileWriter fw = new FileWriter(outputFile);

        // 입력 스트림에서 1글자 읽고 이를 변환하여 출력 스트림에 저장. 이 과정을 반복
        int ch;                                   // read() 는 int : 파일 끝이면 -1
        while ((ch = fr.read()) != -1) {
            if (ch >= 'a' && ch <= 'z') {
                ch = (ch - 'a' + 3) % 26 + 'A';  // 0~25 로 바꿔 3칸 밀고, 26 으로 나눈 나머지로 순환, 대문자로
            }
            fw.write(ch);                         // 공백 · 줄바꿈 · 대문자는 그대로
        }

        // FileReader와 FileWriter 객체 닫기
        fr.close();
        fw.close();

        System.out.println("시저 암호로 암호화하였습니다.");
    }
}
```
<!-- /code -->

**실행 결과** (인수 없이)

```text
$ java CaesarCipher.java
사용법: java CaesarCipher <평문파일명> <암호문파일명>
```

**실행 결과**

```text
$ java CaesarCipher.java input.txt cipher.out
시저 암호로 암호화하였습니다.
```

`cipher.out`의 내용:

```text
FRPH WR PH
```

**해설**

- 변환 공식 `ch = (ch - 'a' + 3) % 26 + 'A'` (문자는 유니코드 번호로 계산된다. `'a'` = 97, `'A'` = 65)
  1. `ch - 'a'`: 소문자가 알파벳의 몇 번째(0\~25)인지 구한다. `'a'` → 0, `'z'` → 25
  2. `+ 3`: 3칸 뒤로 민다. `'z'` → 28 (25를 넘음)
  3. `% 26`: 26으로 나눈 나머지로 **순환**시킨다. 28 % 26 = 2 → 다시 `'a'` 쪽으로
  4. `+ 'A'`: 대문자로 바꾼다. `'a'` → 3 + 65 = `'D'`, `'z'` → 2 + 65 = `'C'`
- 공백이나 줄바꿈은 `if (ch >= 'a' && ch <= 'z')`를 만족하지 않으므로 그대로 복사된다. 그래서 `come to me` → `FRPH WR PH`이다.
- `FileReader.read()`의 반환형이 `char`가 아니라 `int`인 이유: 파일 끝을 뜻하는 **-1**을 돌려줘야 하는데 `char`는 음수를 표현할 수 없다. `int ch`로 받아 `!= -1`과 비교한다.
- `fw.write(ch)`의 `write(int c)`는 `c`를 **문자 하나**로 쓴다.
- ⚠ `fw.close()`를 빠뜨리면 버퍼의 내용이 저장되지 않아 결과 파일이 비어 있을 수 있다.

---

## 2. 파일에서 특정 단어를 찾아 파일 이름과 라인 번호 출력

`13강 과제 · 파일1` · 📄 [`FindWord.java`](FindWord.java)

> 파일에서 특정 단어를 찾아서 파일 이름과 단어가 위치한 라인 번호를 출력하는 프로그램을 작성하라.
>
> ```text
> C:\>ch15_4 input1.txt score
> input1.txt:7    int score[100];
> input1.txt:8    score[k] = score[i];
> ```
>
> ```java
> public class Test2 {
>     public static void main(String[] args) throws IOException {
>         // command line 인수 개수 파악 및 개수 오류 처리
>         // 입력 파일, 출력 파일 파악
>         // FileReader와 Scanner 객체 생성
>         // Scanner 객체를 통해 한 줄 읽고 그 안에 찾고자 하는 단어가 포함되어 있는지 파악한 후 있으면 라인 번호와 함께 라인을 출력. 이를 반복
>         // FileReader와 Scanner 객체 닫기
>     }
> }
> ```

`input1.txt`(이 폴더에 있다):

```text
line 1
line 2
line 3
line 4
line 5
line 6
int score[100];
score[k] = score[i];
```

문제 주석의 "출력 파일"은 "찾을 단어"를 뜻한다(`args[0]`이 입력 파일, `args[1]`이 찾을 단어). 리눅스의 `grep -n` 명령과 같은 일을 한다.

<!-- code: FindWord.java -->
```java
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class FindWord {                           // 원래: Test2
    public static void main(String[] args) throws IOException {
        // command line 인수 개수 파악 및 개수 오류 처리
        if (args.length < 2) {
            System.out.println("사용법: java FindWord <파일명> <찾을단어>");
            return;
        }

        // 입력 파일, 찾을 단어 파악
        String fileName = args[0];
        String keyword = args[1];

        // FileReader와 Scanner 객체 생성
        FileReader fr = new FileReader(fileName);
        Scanner sc = new Scanner(fr);

        // 한 줄 읽고 찾는 단어가 있으면 라인 번호와 함께 출력. 이를 반복
        int lineNum = 0;
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            lineNum++;                            // ⚠ if 밖에서 세야 모든 줄의 번호가 맞는다

            if (line.contains(keyword)) {
                System.out.println(fileName + ":" + lineNum + "\t" + line);
            }
        }

        // FileReader와 Scanner 객체 닫기
        sc.close();
        fr.close();
    }
}
```
<!-- /code -->

**실행 결과**

```text
$ java FindWord.java input1.txt score
input1.txt:7	int score[100];
input1.txt:8	score[k] = score[i];
```

**해설**

- `new Scanner(new FileReader(fileName))`: `Scanner`는 키보드뿐 아니라 파일도 읽는다(13-3). `hasNextLine()` + `nextLine()`은 `BufferedReader`의 `readLine() != null`과 같은 역할이다.
- ⚠ `lineNum++`는 **`if` 밖**에서 해야 한다. `if` 안에 넣으면 단어를 찾은 줄에서만 번호가 올라가 7, 8이 아니라 1, 2로 잘못 나온다.
- `line.contains(keyword)`: `keyword`가 들어 있으면 `true`. `line.indexOf(keyword) != -1`과 같다([6-1 문자열 검색](../../../week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md)). 대소문자 구분 없이 찾으려면 `line.toLowerCase().contains(keyword.toLowerCase())`.
- `"\t"`는 탭 문자로, 파일명:줄번호와 내용 사이를 띄운다.

---

## 3. 텍스트 파일의 문자 수, 단어 수, 라인 수

`13강 과제 · 파일1` · 📄 [`WordCount.java`](WordCount.java)

> 텍스트 파일을 입력받아서 파일 안에 포함된 전체 문자 수, 단어 수, 문장 수를 계산하여 출력하는 프로그램을 작성하라.
>
> ```text
> // 실행
> main test1.txt
>
> // test1.txt
> this is a test
> score is good
> score is bad,   or   good?
>
> 실행 결과)
> 문자 수 : 53
> 단어 수 : 16
> 라인 수 : 3
> ```
>
> ```java
> public class Main {
>     public static void main(String[] args) throws IOException {
>         // command line 인수 개수 파악 및 개수 오류 처리
>         // 입력 파일, 출력 파일 파악
>         // FileReader와 Scanner 객체 생성
>         // Scanner 객체를 통해 한 줄 읽고 라인 수 하나 증가, 라인에 있는 단어수 파악 및 단어 수 증가, 라인 안 문자 수 파악 및 문자 수 증가. 이를 반복
>         // FileReader와 Scanner 객체 닫기
>         System.out.println("문자 수 : " + charCnt);
>         System.out.println("단어 수 : " + wordCnt);
>         System.out.println("라인 수 : " + lineCnt);
>     }
> }
> ```

원래 클래스 이름은 `Main`이다. 리눅스의 `wc` 명령과 같은 일을 한다.

<!-- code: WordCount.java -->
```java
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class WordCount {                          // 원래: Main
    public static void main(String[] args) throws IOException {
        // command line 인수 개수 파악 및 개수 오류 처리
        if (args.length < 1) {
            System.out.println("사용법: java WordCount <파일명>");
            return;
        }

        String fileName = args[0];

        // FileReader와 Scanner 객체 생성
        FileReader fr = new FileReader(fileName);
        Scanner sc = new Scanner(fr);

        int charCnt = 0;
        int wordCnt = 0;
        int lineCnt = 0;
        int splitSpaceCnt = 0;                    // 💡 split(" ") 로 셌을 때 (문제의 실행 결과 16)

        // 한 줄 읽고 라인 수 증가, 단어 수 증가, 문자 수 증가. 이를 반복
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            lineCnt++;
            charCnt += line.length();             // 줄바꿈은 빼고 공백 · 기호는 포함

            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {             // 빈 줄을 단어 1개로 세지 않도록
                String[] words = trimmed.split("\\s+");   // 공백이 여러 칸이어도 하나로
                wordCnt += words.length;
            }
            splitSpaceCnt += line.split(" ").length;
        }

        // FileReader와 Scanner 객체 닫기
        sc.close();
        fr.close();

        System.out.println("문자 수 : " + charCnt);
        System.out.println("단어 수 : " + wordCnt);
        System.out.println("라인 수 : " + lineCnt);
        System.out.println("💡 split(\" \") 로 센 단어 수 : " + splitSpaceCnt);
    }
}
```
<!-- /code -->

**실행 결과**

```text
$ java WordCount.java test1.txt
문자 수 : 53
단어 수 : 12
라인 수 : 3
💡 split(" ") 로 센 단어 수 : 16
```

**해설**

- **문자 수** `charCnt += line.length();`: `nextLine()`은 줄바꿈을 떼고 돌려주므로, 알파벳 · 기호 · 공백은 세고 줄바꿈은 세지 않는다. 14 + 13 + 26 = **53**
- **단어 수** ★ 셋째 줄 `score is bad,   or   good?`에는 단어 사이에 공백이 여러 칸 있다.
  - `line.split(" ")`(공백 1칸 기준): 공백이 연속되면 그 사이의 빈 문자열 `""`도 배열에 들어간다. `["score", "is", "bad,", "", "", "or", "", "", "good?"]` → 9개, 전체 4 + 3 + 9 = **16**. 문제의 실행 결과 16은 이 방식으로 센 것이다.
  - `trimmed.split("\\s+")`(정규식, 공백 1칸 이상): 연속된 공백을 하나로 보고 자르므로 실제 단어만 센다. 4 + 3 + 5 = **12**. 정확한 단어 수는 12이다.
- `if (!trimmed.isEmpty())`: 빈 줄에서 `"".split("\\s+")`를 하면 길이 0이 아니라 **1**(`[""]`)이 나와 빈 줄을 단어 1개로 세게 된다. `trim()` 후 비어 있으면 건너뛴다.
- 💡 정리 코드는 두 방식의 결과를 모두 출력한다.

---

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/files1/README.md) · **[📮 과제](README.md)**

[◀ 13주차 실습 · files2](../../3-practice/files2/README.md) · 다음: [13주차 과제 · files2 ▶](../files2/README.md)
