# 13-7. 파일 7: 파일 관리 (File 클래스)

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-6. 파일 6: 객체 직렬화](13-6-serialization.md) · 다음: [13주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/FileClassTest.java`](code/FileClassTest.java), [`code/FileInfoTest.java`](code/FileInfoTest.java), [`3-practice/files2/FileClassPractice.java`](../3-practice/files2/FileClassPractice.java)

**목차**

1. File 클래스의 생성자와 메소드
2. 파일인지 디렉토리인지, 목록과 크기, 디렉토리 만들기
3. [실습] File 클래스 사용하기

---

## 1. File 클래스의 생성자와 메소드

- 파일 이름 변경, 삭제, 디렉터리 생성 등 **파일 관리**와 관련된 작업을 지원하는 클래스가 `File`이다(`java.io.File`).
- `File` 객체는 **경로를 가리키는 정보표**일 뿐이다. `new File("a.txt")`를 해도 실제 파일이 만들어지지 않는다. 파일이 실제로 있는지는 `exists()`로 확인한다.
- `File`은 **파일과 디렉토리(폴더) 둘 다** 나타낸다.

| 생성자 및 메소드 | 내용 |
|---|---|
| `File(String pathname)` | `pathname`의 `File` 객체 생성 |
| `File(File parent, String child)` | `parent` 디렉토리에 `child` 이름의 `File` 객체 생성 |
| `File(String parent, String child)` | `parent` 디렉토리에 `child` 이름의 `File` 객체 생성 |
| `boolean mkdir()` | `File` 객체에 지정된 이름으로 디렉토리 생성 (`mkdirs()`는 중간 디렉토리까지) |
| `String[] list()` | 디렉토리인 경우, 그 밑의 파일과 서브디렉토리 **이름**을 `String` 배열로 반환 |
| `File[] listFiles()` | 디렉토리인 경우, 그 밑의 파일과 서브디렉토리의 **`File` 객체들**을 반환 |
| `boolean renameTo(File dest)` | `dest`가 지정하는 이름으로 이름 변경 |
| `boolean delete()` | 파일 또는 디렉토리 삭제 (디렉토리는 비어 있어야 한다) |
| `long length()` | 파일 크기(바이트) 반환 |
| `String getPath()` | 파일 또는 디렉토리의 경로 반환 |
| `String getName()` | 파일 또는 디렉토리의 이름 반환 |
| `boolean isFile()` | 파일인지 검사 |
| `boolean isDirectory()` | 디렉토리인지 검사 |
| `long lastModified()` | 마지막으로 변경된 시간 반환 (1970년 1월 1일부터의 밀리초) |
| `boolean exists()` | 파일 또는 디렉토리의 존재 여부 검사 |
| `boolean canRead()` / `canWrite()` | 읽기 / 쓰기 권한이 있는지 검사 (과제 files2 3번) |

- ★ `isFile()`, `isDirectory()`, `canRead()` 등은 **실제로 존재할 때만** `true`이다. 없는 경로는 `isDirectory()`도 `isFile()`도 `false`이다. 그래서 "`!isDirectory()`이면 파일"이라고 판단하면 틀린다(실습 6번).
- ★ 없는 파일의 `length()`, `lastModified()`는 예외 없이 **0**을 돌려준다. `new Date(0)`은 1970년 1월 1일 00:00 UTC(한국 시간 09:00)이다(실습 7번).
- `File`의 조회 메소드는 `IOException`을 던지지 않으므로 `try-catch`가 없어도 된다.
- `list()`, `listFiles()`는 디렉토리가 아니거나 접근 권한이 없으면 `null`을 돌려준다.

---

## 2. 파일인지 디렉토리인지, 목록과 크기, 디렉토리 만들기

```java
File f = new File("c:\\windows\\system.ini");
String res;
if (f.isFile())          // 파일 타입이면
    res = "파일";
else                     // 디렉터리 타입이면
    res = "디렉터리";
System.out.println(f.getPath() + "은 " + res + "입니다.");
```

```java
File f = new File("c:\\tmp\\java_sample");
String[] filenames = f.list();                   // 파일명 리스트 얻기
for (int i = 0; i < filenames.length; i++) {
    File sf = new File(f, filenames[i]);         // 디렉토리 f 안의 파일
    System.out.print(filenames[i]);
    System.out.print("\t파일 크기: " + sf.length());
}
```

```java
File f = new File("C:/Texts");
boolean bool = f.mkdir();                        // 디렉토리를 만들면 true, 이미 있으면 false
System.out.print("Directory created? " + bool);
```

세 예를 한 파일로 실행할 수 있게 정리한 코드:

<!-- code: code/FileClassTest.java#main -->
```java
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
```
<!-- /code -->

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

## 3. [실습] File 클래스 사용하기

파일명을 입력받아 파일이면 크기와 수정 시간을, 디렉토리면 그 안의 파일들의 크기와 수정 시간을 출력한다.

<!-- code: code/FileInfoTest.java#main -->
```java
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
```
<!-- /code -->

```text
 파일 명 입력 >> 
java_sample                                          ← 입력
디렉토리입니다
a.txt	파일 크기: 4	수정한 시간: 12월 09 수 09:56:35
b.txt	파일 크기: 12	수정한 시간: 12월 09 수 09:56:35
```

- `%tb`(월), `%td`(일), `%ta`(요일), `%tT`(시:분:초)는 `long` 시간 값을 날짜 형식으로 출력하는 `printf` 변환이다. 시간 값은 실행할 때마다 다르다.
- 강의 코드의 클래스는 `extends JFrame`(화면 창 클래스)이었지만 이 예제에서는 쓰이지 않아 뺐다.

---

## 더 알아보기: 경로를 다루는 메소드

| 메소드 | 뜻 | `new File("data/a.txt")` |
|---|---|---|
| `getName()` | 마지막 이름 | `a.txt` |
| `getPath()` | 만들 때 준 경로 그대로 | `data/a.txt` |
| `getAbsolutePath()` | 현재 작업 폴더를 붙인 절대 경로 | `D:\…\data\a.txt` |
| `getParent()` | 부모 경로 (없으면 `null`) | `data` |
| `isAbsolute()` | 절대 경로인가 | `false` |

- **상대 경로의 기준은 실행한 폴더**(작업 디렉터리, `System.getProperty("user.dir")`)이다. IDE에서는 프로젝트 폴더이다.
- 경로 구분자는 Windows `\`, 리눅스 `/`이지만, 자바에서는 `/`를 써도 Windows에서 동작한다. `File.separator`로 운영체제에 맞는 구분자를 얻을 수 있다.

### 만들기 · 지우기 · 바꾸기는 boolean을 돌려준다

| 메소드 | 성공 | 실패하는 경우 (`false`) |
|---|---|---|
| `mkdir()` | 디렉터리 하나 생성 | 이미 있음, **부모 디렉터리가 없음** |
| `mkdirs()` | 중간 디렉터리까지 생성 | 이미 있음 |
| `delete()` | 파일 · **빈** 디렉터리 삭제 | 없음, 디렉터리가 비어 있지 않음 |
| `renameTo(dest)` | 이름 변경 · 이동 | 대상이 이미 있음 등 |
| `createNewFile()` | 빈 파일 생성 | 이미 있음 (`IOException`을 던질 수 있다) |

- 예외를 던지지 않고 `false`로 실패를 알리므로, 반환값을 확인하지 않으면 실패를 모르고 지나간다.
- `File`은 **파일 내용을 읽고 쓰지 않는다**. 내용은 스트림으로 다룬다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오. `data.txt`는 없는 파일이다.

```java
File f = new File("data.txt");
System.out.println(f.exists() + " " + f.isFile() + " " + f.isDirectory() + " " + f.length());
```

<details><summary>풀이</summary>

`false false false 0` — `File` 객체를 만들어도 파일이 생기지 않는다. 없는 경로는 `isFile()`, `isDirectory()` 모두 `false`이고 `length()`는 0이다.

</details>

**02.** `list()`와 `listFiles()`의 차이를 쓰시오.

<details><summary>풀이</summary>

`list()`는 디렉토리 안의 이름들을 `String[]`로, `listFiles()`는 `File[]`로 돌려준다. 크기나 파일인지 여부를 알려면 `listFiles()`가 편하다(`list()`는 `new File(dir, name)`을 다시 만들어야 한다).

</details>

**03.** `c:\tmp` 디렉토리 안의 파일 중 `.java`로 끝나는 파일의 이름과 크기를 출력하는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
File dir = new File("c:\\tmp");
File[] files = dir.listFiles();
if (files != null) {
    for (File f : files) {
        if (f.isFile() && f.getName().endsWith(".java")) {
            System.out.println(f.getName() + " " + f.length() + " bytes");
        }
    }
}
```

</details>

**04.** 파일 크기를 KB로 구하려고 `double kb = f.length() / 1024;`라고 썼더니 151바이트 파일이 `0.0`으로 나왔다. 이유와 고친 코드를 쓰시오.

<details><summary>풀이</summary>

`long / int`는 정수 나눗셈이라 151 / 1024 = 0이 된 뒤에 `double`로 바뀐다. `f.length() / 1024.0` 또는 `(double) f.length() / 1024`로 실수 나눗셈을 한다.

</details>

**05.** `backup/2026/12` 디렉토리를 중간 디렉토리까지 한 번에 만드는 코드와, `a.txt`의 이름을 `b.txt`로 바꾸는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
new File("backup/2026/12").mkdirs();               // mkdir() 은 마지막 한 단계만 만든다
new File("a.txt").renameTo(new File("b.txt"));
```

</details>

**06.** `File dir = new File("no/such/dir");`(존재하지 않음)일 때 다음 식의 값을 쓰시오.

`dir.exists()`, `dir.getName()`, `dir.isAbsolute()`, `dir.mkdir()`

<details><summary>풀이</summary>

`false`, `"dir"`, `false`, `false` — 부모 디렉터리(`no/such`)가 없어 `mkdir()`은 실패한다. `mkdirs()`라면 만든다.

</details>

**07.** 다음 코드를 실행했을 때 출력을 쓰시오.

```java
File g = new File("w13x.txt");
try (FileWriter fw = new FileWriter(g)) { fw.write("abc"); }
try (FileWriter fw = new FileWriter(g, true)) { fw.write("de"); }
System.out.println(g.length() + " " + g.delete() + " " + g.exists());
```

<details><summary>풀이</summary>

`5 true false` — 이어 쓰기로 5바이트가 되고, 지운 뒤에는 존재하지 않는다.

</details>

**08.** 디렉터리 `backup`을 지우려고 `new File("backup").delete()`를 했더니 `false`가 나왔다. 가능한 원인 두 가지를 쓰시오.

<details><summary>풀이</summary>

디렉터리 안에 파일이 남아 있거나(비어 있어야 지울 수 있다), 그런 디렉터리가 없을 때이다. 권한이 없어도 실패한다.

</details>

**09.** 디렉터리 `dir` 아래의 파일 크기 합계를 하위 디렉터리까지 포함해 구하는 재귀 메소드를 작성하시오.

<details><summary>풀이</summary>

```java
static long totalSize(File dir) {
    long sum = 0;
    File[] files = dir.listFiles();
    if (files == null) return 0;
    for (File f : files) {
        if (f.isFile()) sum += f.length();
        else if (f.isDirectory()) sum += totalSize(f);   // 하위 디렉터리
    }
    return sum;
}
```

</details>

---

## 13주차 핵심 요약 및 함정

### 스트림 계층과 이름 규칙

| 목적 | 바이트 스트림 (`~Stream`) | 문자 스트림 (`~Reader` · `~Writer`) |
|---|---|---|
| 최상위 추상 클래스 | `InputStream` · `OutputStream` | `Reader` · `Writer` |
| 파일 기본 (파일명만) | `FileInputStream` · `FileOutputStream` | `FileReader` · `FileWriter` (기본 인코딩 고정) |
| 기본형 그대로 저장 | `DataInputStream` · `DataOutputStream` | — |
| 바이트 ↔ 문자 변환 (인코딩 지정) | — | `InputStreamReader` · `OutputStreamWriter` |
| 버퍼 | `BufferedInputStream` · `BufferedOutputStream` | `BufferedReader` · `BufferedWriter` |
| 서식 출력 | — | `PrintWriter` (`println(3.14)` 바로 가능) |
| 객체 저장 (직렬화) | `ObjectInputStream` · `ObjectOutputStream` | — |

![바이트 스트림과 문자 스트림 계층](images/stream-hierarchy.svg)

- **이름으로 암기하기**: `File~`은 파일명 직접 연결, `Data~` · `Buffered~` · `Object~`는 다른 스트림을 **감싸는** 보조 스트림, `~StreamReader` · `~StreamWriter`는 바이트↔문자 다리(인코딩 지정).
- **짝 맞추기**: `FileOutputStream` ↔ `FileInputStream`, `OutputStreamWriter` ↔ `InputStreamReader`, `writeInt` ↔ `readInt`. `DataOutputStream`으로 쓴 값은 **쓴 순서 · 같은 타입 그대로** 읽는다.

![스트림 연결](images/stream-chaining.svg)

### 크기 · 인코딩 · 자주 나오는 함정

| 항목 | 핵심 규칙 / 함정 |
|---|---|
| `write(int)` · `read()` | `write(int)`는 **하위 1바이트**만 저장. `read()`는 `0~255`, 파일 끝이면 **`-1`** |
| 255 저장 크기 | 바이트 형태(`writeInt`) **4바이트**, 문자 형태 **3바이트**(MS949/UTF-8) · 유니코드(UTF-16) 기준 6바이트 |
| `writeChars` vs `writeUTF` | ⚠ **`readChars()`는 없다**(길이 정보가 없어 경계 구분 불가). 문자열 저장은 길이(2바이트) + UTF-8을 쓰는 `writeUTF` / `readUTF` |
| 자바 `char` & 인코딩 | `char` = 유니코드 **2바이트**. `'가'`는 MS949 2바이트, UTF-8 3바이트. 영문 · 숫자는 둘 다 1바이트 |
| `getEncoding()` | `OutputStreamWriter` 기본 인코딩 = **`MS949`**(수업 환경, JDK 18+는 `UTF8`). ⚠ `"UTF-8"`을 지정해도 **`UTF8`**(하이픈 없음) 반환 |
| 한글 깨짐 공식 | **저장 인코딩 ≠ 읽기 인코딩 → 한글 깨짐** (영문 · 숫자는 정상) |
| `Scanner` 구분자 · 줄바꿈 | `useDelimiter("\\s*또는\\s*")`처럼 앞뒤 공백 포함 필수(`"또는"`만 쓰면 `"1 "` 공백 남아 `InputMismatchException`). ⚠ `nextInt()` 뒤 `nextLine()`은 남은 줄바꿈만 읽어 **빈 문자열** |
| 버퍼 · `close()` | 버퍼 스트림과 `PrintWriter`는 `close()` · `flush()`를 해야 기록된다. `try (...)`는 연 순서의 **반대**로 자동 닫기(`catch`보다 먼저) |
| 직렬화 | `Serializable` 구현 + `writeObject` / `readObject`, **`transient` · `static` 필드는 제외**(복원 시 기본값). 미구현 시 `NotSerializableException`(checked) |
| `File` 클래스 | **경로 정보**일 뿐 내용을 읽고 쓰지 않는다. 없는 경로는 `exists()` · `isFile()` · `isDirectory()` 모두 `false`, `length()`는 `0` |

```text
writeChars("AB"); writeChars("CD");  →  파일: 00 41 00 42 00 43 00 44  (경계 없음 → readChars() 없음)
writeUTF("AB");                      →  파일: 00 02 41 42              (길이 2 + "AB" → readUTF() 가능)
```

> 📝 **13주차 퀴즈 필수 확인**: 빈칸 채우기 (a)\~(o), O/X 3문항(`readChars()` 없음), 실행 결과 3문항(`getEncoding()` · `useDelimiter("\\s*또는\\s*")`) 전체 풀이는 [13주차 퀴즈](../2-quiz/README.md)에 정리되어 있다.

---

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-6. 파일 6: 객체 직렬화](13-6-serialization.md) · 다음: [13주차 강의 예제 코드 ▶](code/README.md)
