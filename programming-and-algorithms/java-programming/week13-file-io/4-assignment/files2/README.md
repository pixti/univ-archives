# 13주차 과제 · files2

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/files1/README.md) · **[📮 과제](../files1/README.md)**

[◀ 13주차 과제 · files1](../files1/README.md) · 다음: [자바프로그래밍 시험 대비 정리 ▶](../../../exam-review.md)

| 파일 | 내용 |
|---|---|
| [CompareFiles.java](#1-두-개의-텍스트-파일을-비교하여-일치하는지-검사) | 1. 두 파일 비교 (a) `readLine()` + `equals()` (b) `read()` + `!=` (⚠ 끝의 줄바꿈 차이) |
| [FilterFiles.java](#2-지정된-폴더에서-특정-확장자를-가진-파일명-출력) | 2. `list(FilenameFilter)` · 람다식 · `endsWith()` |
| [CheckPermission.java](#3-파일이나-디렉토리의-읽기-및-쓰기-권한-확인) | 3. `canRead()` · `canWrite()` (⚠ 없는 경로는 `false`) |

수업 자료(File2 과제)의 문제이다. 이 폴더에서 실행한다(`cd 4-assignment/files2`). 원래 경로 `d:\tmp`는 이 폴더의 `tmp/`로 바꾸었다.

---

## 1. 두 개의 텍스트 파일을 비교하여 일치하는지 검사

`13강 과제 · 파일2` · 📄 [`CompareFiles.java`](CompareFiles.java)

> 두 개의 텍스트 파일을 비교하여 일치하는지 검사하는 프로그램을 작성하시오.
>
> ```text
> C:\>ch15_8 src10.txt src20.txt
> src10.txt와 src20.txt는 일치합니다.
> ```
>
> (a) 한 줄씩 읽어 비교하기  
> (b) 한 글자씩 읽어 비교하기

원래는 `CompareByLine`, `CompareByChar` 두 클래스였다. 한 번에 비교하려고 `compareByLine()`, `compareByChar()` 메소드로 나누었다.

| 파일 | 내용 |
|---|---|
| `src10.txt`, `src20.txt` | `I love You` + 줄바꿈 |
| `src30.txt` | `I love     you` + 줄바꿈 (공백 여러 칸, 소문자 y) |
| `src40.txt` | `I love You` (끝에 줄바꿈 없음) |

<!-- code: CompareFiles.java -->
```java
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class CompareFiles {                       // 원래: CompareByLine, CompareByChar
    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.out.println("사용법: java CompareFiles <파일1> <파일2>");
            return;
        }
        String file1 = args[0];
        String file2 = args[1];

        System.out.print("(a) 한 줄씩  : ");
        print(file1, file2, compareByLine(file1, file2));
        System.out.print("(b) 한 글자씩 : ");
        print(file1, file2, compareByChar(file1, file2));
    }

    static void print(String file1, String file2, boolean isSame) {
        if (isSame) {
            System.out.println(file1 + "와 " + file2 + "는 일치합니다.");
        } else {
            System.out.println(file1 + "와 " + file2 + "는 일치하지 않습니다.");
        }
    }

    // (a) BufferedReader + readLine() : 줄바꿈 문자는 떼고 내용만 비교
    static boolean compareByLine(String file1, String file2) throws IOException {
        try (
            BufferedReader br1 = new BufferedReader(new FileReader(file1));
            BufferedReader br2 = new BufferedReader(new FileReader(file2))
        ) {
            while (true) {
                String line1 = br1.readLine();
                String line2 = br2.readLine();

                if (line1 == null && line2 == null) {
                    return true;                  // 둘 다 끝까지 같았다
                }
                if (line1 == null || line2 == null || !line1.equals(line2)) {
                    return false;                 // ⚠ 문자열은 == 가 아니라 equals()
                }
            }
        }
    }

    // (b) FileReader + read() : 줄바꿈 · 공백까지 한 글자씩 비교
    static boolean compareByChar(String file1, String file2) throws IOException {
        try (
            FileReader fr1 = new FileReader(file1);
            FileReader fr2 = new FileReader(file2)
        ) {
            while (true) {
                int ch1 = fr1.read();             // int : 파일 끝이면 -1
                int ch2 = fr2.read();

                if (ch1 != ch2) {
                    return false;                 // 한쪽만 끝난 경우(-1 과 글자)도 여기서 걸린다
                }
                if (ch1 == -1) {
                    return true;
                }
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (같은 파일)

```text
$ java CompareFiles.java src10.txt src20.txt
(a) 한 줄씩  : src10.txt와 src20.txt는 일치합니다.
(b) 한 글자씩 : src10.txt와 src20.txt는 일치합니다.
```

**실행 결과** (공백 수가 다른 파일)

```text
$ java CompareFiles.java src10.txt src30.txt
(a) 한 줄씩  : src10.txt와 src30.txt는 일치하지 않습니다.
(b) 한 글자씩 : src10.txt와 src30.txt는 일치하지 않습니다.
```

**실행 결과** (끝의 줄바꿈만 다른 파일)

```text
$ java CompareFiles.java src10.txt src40.txt
(a) 한 줄씩  : src10.txt와 src40.txt는 일치합니다.
(b) 한 글자씩 : src10.txt와 src40.txt는 일치하지 않습니다.
```

**해설**

- ★ **(a) 문자열 비교는 반드시 `equals()`** 이다. `line1 != line2`로 쓰면 내용이 같아도 서로 다른 객체(주소)라서 항상 다르다고 나온다([6-1 문자열 비교](../../../week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md)).
- **(b) `read()`는 `int`** 이다. 기본형이라 `ch1 != ch2`로 바로 비교한다. `-1`(파일 끝)을 표현하려고 `char`가 아니라 `int`이다.
- 길이가 다른 파일
  - (a): 한쪽만 끝나면 `line1 == null || line2 == null` 조건에 걸려 불일치. 이 검사를 `!line1.equals(line2)`보다 **먼저** 해야 `NullPointerException`이 나지 않는다.
  - (b): 한쪽은 -1, 다른 쪽은 글자 코드라 `ch1 != ch2`에서 불일치.
- **(a)와 (b)의 차이**: `readLine()`은 줄바꿈 문자를 떼고 내용만 비교하므로, **마지막 줄 끝의 줄바꿈 유무**나 Windows / 리눅스 줄바꿈(`\r\n` / `\n`) 차이는 무시한다. `read()`는 줄바꿈과 공백까지 한 글자씩 비교한다. 그래서 `src40.txt`(끝의 줄바꿈 없음)는 (a)로는 일치, (b)로는 불일치이다.
- `try ( A; B )`처럼 try-with-resources에 자원을 여러 개 쓰면 블록이 끝날 때 모두 자동으로 닫힌다.

---

## 2. 지정된 폴더에서 특정 확장자를 가진 파일명 출력

`13강 과제 · 파일2` · 📄 [`FilterFiles.java`](FilterFiles.java)

> 지정된 폴더에서 특정 확장자를 가진 특정 파일명을 출력하는 Java 프로그램을 작성하시오. (실행 결과: `abc.py`)

이 폴더의 `tmp/`에 `abc.py`, `data2.txt`, `memo.TXT`, `run.py.bak`이 들어 있다.

<!-- code: FilterFiles.java -->
```java
import java.io.File;
import java.io.FilenameFilter;
import java.util.Arrays;

public class FilterFiles {
    public static void main(String[] args) {
        File dir = new File("tmp");                // 원래: "d:\\tmp"
        String ext = ".py";                        // 문제의 실행 결과 : abc.py

        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("유효한 디렉토리가 아닙니다.");
            return;
        }

        System.out.println("---- 방법 1 : FilenameFilter (익명 클래스) ----");
        String[] list = dir.list(new FilenameFilter() {
            @Override
            public boolean accept(File d, String name) {     // 파일마다 호출 : true 면 결과에 포함
                return name.toLowerCase().endsWith(ext);
            }
        });
        print(list);

        System.out.println("---- 방법 2 : 람다식 (.txt) ----");
        list = dir.list((d, name) -> name.toLowerCase().endsWith(".txt"));
        print(list);

        System.out.println("---- 방법 3 : for 문 + if 문 ----");
        for (String name : sorted(dir.list())) {
            if (name.toLowerCase().endsWith(ext)) {
                System.out.println(name);
            }
        }
    }

    static String[] sorted(String[] a) {
        Arrays.sort(a);                            // 💡 list() 의 순서는 정해져 있지 않아서 정렬
        return a;
    }

    static void print(String[] list) {
        if (list != null) {
            for (String f : sorted(list)) {
                System.out.println(f);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
---- 방법 1 : FilenameFilter (익명 클래스) ----
abc.py
---- 방법 2 : 람다식 (.txt) ----
data2.txt
memo.TXT
---- 방법 3 : for 문 + if 문 ----
abc.py
```

**해설**

- 실습 4번의 `dir.list()`는 폴더 안의 **모든** 이름을 가져온다. `dir.list(FilenameFilter)`는 **거름망**을 넘겨서 조건에 맞는 이름만 가져온다.
  - 자바가 파일마다 `accept(폴더, 파일명)`을 호출하고, `true`를 돌려주면 결과 배열에 넣고 `false`면 뺀다.
- `FilenameFilter`는 메소드가 `accept()` 하나뿐인 **함수형 인터페이스**이다. 그래서 익명 클래스([10-3 익명 내부 클래스](../../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#2-익명-내부-클래스)) 대신 **람다식** `(d, name) -> name.toLowerCase().endsWith(".txt")`으로 짧게 쓸 수 있다.
- `toLowerCase()`: `memo.TXT`처럼 대문자 확장자도 찾도록 소문자로 바꿔 비교한다.
- ⚠ `contains(".py")`가 아니라 **`endsWith(".py")`** 이다. `contains`로 찾으면 `run.py.bak`(확장자는 `.bak`)도 걸린다.
- 방법 3처럼 `FilenameFilter` 없이 `for` + `if`로 걸러도 결과는 같다.

---

## 3. 파일이나 디렉토리의 읽기 및 쓰기 권한 확인

`13강 과제 · 파일2` · 📄 [`CheckPermission.java`](CheckPermission.java)

> 파일이나 디렉토리에 읽기 및 쓰기 권한이 있는지 확인하는 Java 프로그램을 작성하시오.
>
> ```text
> /home/students/abc.txt can write.
> /home/students/abc.txt can read.
> ```

<!-- code: CheckPermission.java -->
```java
import java.io.File;

public class CheckPermission {
    public static void main(String[] args) {
        check("tmp/data2.txt");                    // 원래: "d:\\tmp\\data2.txt"
        check("/home/students/abc.txt");           // 없는 파일 → 둘 다 false
    }

    static void check(String path) {
        File target = new File(path);

        if (target.canWrite()) {
            System.out.println(path + " can write.");
        } else {
            System.out.println(path + " cannot write.");
        }

        if (target.canRead()) {
            System.out.println(path + " can read.");
        } else {
            System.out.println(path + " cannot read.");
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
tmp/data2.txt can write.
tmp/data2.txt can read.
/home/students/abc.txt cannot write.
/home/students/abc.txt cannot read.
```

**해설**

| 메소드 | 역할 | 반환 |
|---|---|---|
| `canRead()` | 읽기 권한이 있는지 | `boolean` |
| `canWrite()` | 쓰기(수정 · 저장) 권한이 있는지 | `boolean` |
| `canExecute()` | 실행 권한이 있는지 | `boolean` |

- 실습 6번의 `isFile()`, `isDirectory()`처럼 `canRead()`, `canWrite()`도 **실제로 존재해야** `true`이다. 없는 경로(`/home/students/abc.txt`)는 둘 다 `false`이다. 문제의 실행 결과는 그 경로에 파일이 있는 리눅스에서 실행한 것이다.
- Windows 탐색기에서 파일 **속성 → 읽기 전용**을 체크하고 실행하면 `cannot write.` / `can read.`가 나온다. 리눅스에서는 `chmod`로 권한을 바꿔 확인할 수 있다.

---

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/files1/README.md) · **[📮 과제](../files1/README.md)**

[◀ 13주차 과제 · files1](../files1/README.md) · 다음: [자바프로그래밍 시험 대비 정리 ▶](../../../exam-review.md)
