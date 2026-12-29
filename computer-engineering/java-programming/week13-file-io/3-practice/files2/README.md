# 13주차 실습 · files2

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../files1/README.md)** · [📮 과제](../../4-assignment/files1/README.md)

[◀ 13주차 실습 · files1](../files1/README.md) · 다음: [13주차 과제 · files1 ▶](../../4-assignment/files1/README.md)

| 파일 | 내용 |
|---|---|
| [CsvTest.java](#1-csv-파일로-저장-및-읽기) | 1. `Student[]`를 CSV로 저장(`BufferedWriter`) · 읽기(`split` · `parseInt`) |
| [SerializeStudentsTest.java](#2-1번-문제를-객체-직렬화-방식으로) | 2. 같은 배열을 `writeObject` · `readObject`로 (`Serializable`, `ClassNotFoundException`) |
| [MergeFiles.java](#3-명령어-라인으로-주어진-2개의-텍스트-파일을-합하여-하나의-파일로-만들기) | 3. 명령행 인수로 받은 두 파일 합치기 |
| [FileClassPractice.java](#4--8-file-클래스) | 4 \~ 8. `list()` · `exists()` · `isDirectory()` / `isFile()`(⚠ 없는 경로는 둘 다 `false`) · `lastModified()`(⚠ 없으면 0 → 1970년) · `length()`(⚠ `/ 1024.0`) |

수업 자료(File2 실습)의 문제이다. 원래는 `d:\tmp`에 파일을 만들었다. 정리 코드는 **이 폴더**의 `tmp/`를 쓰도록 바꾸었다(`cd 3-practice/files2`).

---

## 1. csv 파일로 저장 및 읽기

`13강 실습 · 파일2` · 📄 [`CsvTest.java`](CsvTest.java)

> `Student` 배열 5개를 csv 파일로 저장하고, 다시 읽어 출력하시오.
>
> ```java
> public class Main {
>     public static void main(String[] args) throws IOException {
>         // Student 배열 준비
>         Student[] list = new Student[5];
>         list[0] = new Student("1", "kim", 40, 50, 60);
>         list[1] = new Student("2", "lee", 30, 40, 50);
>         list[2] = new Student("3", "kang", 40, 50, 60);
>         list[3] = new Student("4", "ko", 30, 50, 30);
>         list[4] = new Student("5", "park", 70, 20, 60);
>
>         String fname = "d:\\tmp\\data2.txt";
>         // csv 파일로 저장
>         ...
>         // csv 파일로부터 읽기
>         ...
>         for (Student s : list) {
>             System.out.println(s);
>         }
>     }
> }
>
> class Student {
>     ...
> }
> ```

<!-- code: CsvTest.java -->
```java
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class CsvTest {                            // 원래: Main
    public static void main(String[] args) throws IOException {
        // Student 배열 준비
        Student[] list = new Student[5];
        list[0] = new Student("1", "kim", 40, 50, 60);
        list[1] = new Student("2", "lee", 30, 40, 50);
        list[2] = new Student("3", "kang", 40, 50, 60);
        list[3] = new Student("4", "ko", 30, 50, 30);
        list[4] = new Student("5", "park", 70, 20, 60);

        String fname = "tmp/data2.csv";           // 원래: "d:\\tmp\\data2.txt"

        File parentDir = new File(fname).getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();                   // 폴더가 없으면 만든다 (중간 폴더까지)
        }

        // csv 파일로 저장
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fname))) {
            for (Student s : list) {
                bw.write(s.toString());           // "1,kim,40,50,60"
                bw.newLine();
            }
        }

        list = new Student[5];                    // 메모리의 데이터를 비워서 정말 파일에서 읽는지 확인

        // csv 파일로부터 읽기
        try (BufferedReader br = new BufferedReader(new FileReader(fname))) {
            String line;
            int idx = 0;
            while ((line = br.readLine()) != null && idx < list.length) {
                String[] parts = line.split(",");

                String id = parts[0];
                String name = parts[1];
                int kor = Integer.parseInt(parts[2]);
                int eng = Integer.parseInt(parts[3]);
                int math = Integer.parseInt(parts[4]);

                list[idx++] = new Student(id, name, kor, eng, math);
            }
        }
        for (Student s : list) {
            System.out.println(s);
        }
    }
}

class Student {
    private String id;
    private String name;
    private int kor;
    private int eng;
    private int math;

    public Student(String id, String name, int kor, int eng, int math) {
        this.id = id;
        this.name = name;
        this.kor = kor;
        this.eng = eng;
        this.math = math;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + kor + "," + eng + "," + math;
    }
}
```
<!-- /code -->

**실행 결과**

```text
1,kim,40,50,60
2,lee,30,40,50
3,kang,40,50,60
4,ko,30,50,30
5,park,70,20,60
```

**해설**

- 프로그램이 끝나면 메모리의 객체는 사라진다. 이 문제는 **객체 → 파일(영구 저장) → 객체(복원)** 의 흐름을 연습한다.
  - 저장: 객체를 `toString()`으로 `"1,kim,40,50,60"` 문자열로 만들어 한 줄씩 쓴다.
  - 복원: 한 줄을 읽어 `split(",")`로 나누고 `Integer.parseInt()`로 숫자로 바꿔 `new Student(...)`로 다시 만든다.
- **CSV**(Comma-Separated Values)는 값을 콤마로 구분한 텍스트 형식이다. 엑셀로도 열린다.
- `new Student[5]`는 학생 5명을 만드는 것이 아니라 **참조를 담을 빈칸 5개**(`null`)를 만드는 것이다. `list[0] = new Student(...)`로 객체를 하나씩 연결한다.
- `getParentFile()`은 경로의 부모 디렉토리(`tmp`)를 돌려주고, `mkdirs()`는 없는 폴더를 중간 폴더까지 만든다(`mkdir()`은 마지막 한 단계만).
- `BufferedWriter`의 `newLine()`은 운영체제에 맞는 줄바꿈을 쓴다.
- 중간에 `list = new Student[5];`로 배열을 비운 것은 **정말 파일에서 읽어 온 데이터인지** 확인하기 위해서이다. 이 줄이 없으면 읽기 코드가 틀려도 원래 값이 출력되어 알아채지 못한다.
- `while ((line = br.readLine()) != null && idx < list.length)`: 파일에 5줄보다 많은 데이터가 있어도 `ArrayIndexOutOfBoundsException`이 나지 않게 막는다.
- `list[idx++] = ...`는 현재 `idx` 칸에 넣은 **다음에** `idx`를 1 늘린다(후위 증가).
- `toString()`을 재정의(`@Override`)했으므로 `System.out.println(s)`가 `Student@15db9742` 같은 주소 대신 `1,kim,40,50,60`을 출력한다([10-1 메소드 재정의](../../../week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md)).
- 이 폴더의 `tmp/data2.csv`가 만들어진다(원래 문제는 `d:\tmp\data2.txt`).

---

## 2. 1번 문제를 객체 직렬화 방식으로

`13강 실습 · 파일2` · 📄 [`SerializeStudentsTest.java`](SerializeStudentsTest.java)

> 1번 문제를 객체 직렬화 방식으로 작성하시오.
>
> ```java
> public class Test2 {
>     public static void main(String[] args) throws IOException {
>         // Student 배열 준비 (1번과 같음)
>         ...
>         String fname = "d:\\tmp\\data32.txt";
>         // 객체 직렬화
>         ...
>         // 객체 역직렬화
>         ...
>         for (Student s : list) {
>             System.out.println(s);
>         }
>     }
> }
> ```

같은 폴더의 `CsvTest.java`에 `Student` 클래스가 있어서, 이 파일의 클래스 이름은 `SStudent`로 바꾸었다.

<!-- code: SerializeStudentsTest.java -->
```java
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class SerializeStudentsTest {              // 원래: Test2
    public static void main(String[] args) throws IOException {
        SStudent[] list = new SStudent[5];
        list[0] = new SStudent("1", "kim", 40, 50, 60);
        list[1] = new SStudent("2", "lee", 30, 40, 50);
        list[2] = new SStudent("3", "kang", 40, 50, 60);
        list[3] = new SStudent("4", "ko", 30, 50, 30);
        list[4] = new SStudent("5", "park", 70, 20, 60);

        String fname = "tmp/data32.ser";          // 원래: "d:\\tmp\\data32.txt"

        File parentDir = new File(fname).getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        // 객체 직렬화 : 배열도 객체이므로 한 번에
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fname))) {
            oos.writeObject(list);
        }

        list = null;

        // 객체 역직렬화 : readObject() 는 Object 를 반환 → 형변환
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fname))) {
            list = (SStudent[]) ois.readObject();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        for (SStudent s : list) {
            System.out.println(s);
        }
    }
}

class SStudent implements Serializable {          // 원래 이름은 Student (같은 폴더의 CsvTest 와 겹치지 않게 바꿈)
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private int kor;
    private int eng;
    private int math;

    public SStudent(String id, String name, int kor, int eng, int math) {
        this.id = id;
        this.name = name;
        this.kor = kor;
        this.eng = eng;
        this.math = math;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + kor + "," + eng + "," + math;
    }
}
```
<!-- /code -->

**실행 결과**

```text
1,kim,40,50,60
2,lee,30,40,50
3,kang,40,50,60
4,ko,30,50,30
5,park,70,20,60
```

**해설**

| 비교 | 1번 (CSV) | 2번 (객체 직렬화) |
|---|---|---|
| 저장 형태 | 사람이 읽을 수 있는 문자열(텍스트) | JVM이 읽는 이진(바이트) 데이터 |
| 사용 스트림 | `FileWriter` / `BufferedWriter`, `FileReader` / `BufferedReader` | `FileOutputStream` / `ObjectOutputStream`, `FileInputStream` / `ObjectInputStream` |
| 저장 · 복원 방식 | 직접 문자열로 만들고(`toString`) 직접 쪼개서(`split`, `parseInt`) 객체 생성 | `writeObject()` / `readObject()`로 파싱 없이 통째로 |
| 필수 조건 | 없음 | 대상 클래스에 `implements Serializable` |
| 메모장으로 열면 | `1,kim,40,50,60`이 깔끔하게 보인다 | 깨진 문자(이진 데이터)로 보인다 |

- `oos.writeObject(list)` **한 줄**로 끝난다. 자바에서는 배열(`Student[]`)도 하나의 객체이고 직렬화를 지원하므로, 배열과 그 안의 `Student` 5개가 한 번에 저장된다.
- `readObject()`는 무엇이 들어 있는지 모르므로 `Object`를 돌려준다. 저장한 것이 `Student[]`인 것을 알고 있으니 `(SStudent[])`로 **형변환**한다.
- `readObject()`는 `IOException` 외에 **`ClassNotFoundException`**(파일의 바이트로 객체를 만들려는데 그 클래스가 없음)도 처리해야 한다. `main`에 `throws IOException`만 있으므로 `ClassNotFoundException`은 `try-catch`로 잡았다.
- `implements Serializable`: 메소드가 없는 **마커 인터페이스**로, JVM에게 "이 클래스는 직렬화해도 된다"고 표시한다. 빼면 `NotSerializableException`이 난다.
- `serialVersionUID`: 클래스의 **버전 번호**이다. 저장한 뒤 클래스에 필드를 추가하는 등 모양이 바뀌었을 때, 저장된 파일과 현재 클래스가 호환되는지 확인하는 신분증 역할을 한다.
- 직렬화에서 빼고 싶은 필드(예: 비밀번호)는 `private transient String password;`처럼 `transient`를 붙인다. 저장할 때 제외되고 복원하면 기본값(`null`, `0`)이 된다.
- 💡 직렬화 파일을 메모장으로 열면 깨져 보이지만 `[LSStudent;`(배열 표시 `[` + 클래스 이름), 필드 이름 `kor`, `eng`, `math`, 타입 표시 `I`(int) · `Ljava/lang/String;` 같은 정보가 들어 있는 것을 볼 수 있다.

---

## 3. 명령어 라인으로 주어진 2개의 텍스트 파일을 합하여 하나의 파일로 만들기

`13강 실습 · 파일2` · 📄 [`MergeFiles.java`](MergeFiles.java)

> 명령어 라인으로 주어진 2개의 텍스트 파일을 합하여 하나의 파일로 만드는 프로그램을 작성하시오.
>
> ```text
> C:\>ch15_7 src1.txt src2.txt dst.txt
> src1.txt와 src2.txt를 합하여 dst.txt를 작성하였습니다.
> ```
>
> `src1.txt` : `I love you`, `src2.txt` : `You love me` → `dst.txt` : `I love you` / `You love me`

원래 클래스 이름은 `Test3`이고 결과 파일은 `dst.txt`였다.

<!-- code: MergeFiles.java -->
```java
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class MergeFiles {                         // 원래: Test3
    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.out.println("사용법: java MergeFiles <원본파일1> <원본파일2> <결과파일>");
            return;
        }

        String src1 = args[0];
        String src2 = args[1];
        String dst = args[2];

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dst))) {   // 결과 파일은 한 번만 연다

            try (BufferedReader br1 = new BufferedReader(new FileReader(src1))) {
                String line;
                while ((line = br1.readLine()) != null) {
                    bw.write(line);
                    bw.newLine();
                }
            }

            bw.newLine();                         // 두 파일 사이에 빈 줄

            try (BufferedReader br2 = new BufferedReader(new FileReader(src2))) {
                String line;
                while ((line = br2.readLine()) != null) {
                    bw.write(line);
                    bw.newLine();
                }
            }
        }

        System.out.println(src1 + "와 " + src2 + "를 합하여 " + dst + "를 작성하였습니다.");
    }
}
```
<!-- /code -->

**실행 결과** (인수 없이)

```text
$ java MergeFiles.java
사용법: java MergeFiles <원본파일1> <원본파일2> <결과파일>
```

**실행 결과** (`src1.txt src2.txt dst.out`)

```text
$ java MergeFiles.java src1.txt src2.txt dst.out
src1.txt와 src2.txt를 합하여 dst.out를 작성하였습니다.
```

`dst.out`의 내용:

```text
I love you

You love me
```

**해설**

- `main(String[] args)`의 `args`가 **명령행 인수**이다([7-4 명령행 인수](../../../week07-classes/1-lecture/7-4-argument-passing-command-line-arguments.md#4-명령행-인수)). 실행할 때 프로그램 이름 뒤에 공백으로 구분해서 넘긴 값들이 차례로 들어온다.
  - `java MergeFiles src1.txt src2.txt dst.out` → `args[0] = "src1.txt"`, `args[1] = "src2.txt"`, `args[2] = "dst.out"`, `args.length = 3`
- `if (args.length < 3)`을 먼저 검사하는 이유: 인수를 빠뜨리고 실행하면 `args[2]`에 접근하는 순간 `ArrayIndexOutOfBoundsException`이 난다. 사용법을 안내하고 `return`으로 끝내는 것이 정석이다.
- 결과 파일의 `BufferedWriter bw`는 바깥 `try`에서 **한 번만** 연다. 그 안에서 `src1`을 끝까지 읽어 쓰고, 이어서 `src2`를 읽어 같은 `bw`에 쓰면 두 파일이 차례로 합쳐진다.
- 💡 실행할 때마다 기존 `dst`에 이어 붙이고 싶다면 `new FileWriter(dst, true)`로 연다.
- IDE에서 인수를 주는 방법
  - 이클립스: **Run → Run Configurations… → Arguments 탭 → Program arguments**에 `src1.txt src2.txt dst.out`
  - IntelliJ: 실행 버튼 옆 **Edit Configurations… → Program arguments**
  - IDE에서는 프로젝트 최상위 폴더가 작업 디렉토리이므로 `src1.txt`, `src2.txt`를 그 폴더에 둔다. 헷갈리면 `System.out.println(System.getProperty("user.dir"));`로 현재 기준 폴더를 확인한다.

---

## 4 \~ 8. File 클래스

`13강 실습 · 파일2` · 📄 [`FileClassPractice.java`](FileClassPractice.java)

> 4. 주어진 디렉토리에 있는 모든 파일/디렉토리 이름 목록을 출력하는 Java 프로그램을 작성하시오.
> 5. 지정된 파일이나 디렉토리가 존재하는지 확인하는 Java 프로그램을 작성하시오. (실행 결과: `The directory or file does not exist.`)
> 6. 주어진 경로명이 디렉토리인지 파일인지 확인하는 Java 프로그램을 작성하시오. (실행 결과: `/home/students/abc.txt is not a directory.` / `/home/students/abc.txt is not a file.`)
> 7. 파일의 마지막 수정 날짜를 확인하는 Java 프로그램을 작성하시오. (실행 결과: `The file was last modified on: Thu Jan 01 05:30:00 IST 1970`)
> 8. 파일 크기를 바이트, KB, MB 단위로 출력하는 Java 프로그램을 작성하시오. (실행 결과: `151 bytes` / `0.1474609375 kb` / `1.4400482177734375E-4 mb`)

원래는 `Test4` \~ `Test8` 클래스로 따로 만들었다. 한 파일에서 실행하려고 `q4()` \~ `q8()` 메소드로 나누었다. 4 · 5 · 8번은 1 · 2번이 만든 `tmp` 폴더를 쓰므로 **1 · 2번을 먼저 실행**한다. 실행 결과는 한국 시간대 기준이다.

<!-- code: FileClassPractice.java -->
```java
import java.io.File;
import java.util.Arrays;
import java.util.Date;

public class FileClassPractice {                  // 원래: Test4 ~ Test8
    public static void main(String[] args) {
        System.out.println("===== 4 =====");
        q4();
        System.out.println("===== 5 =====");
        q5("tmp/not_exist.txt");
        q5("tmp/data2.csv");
        System.out.println("===== 6 =====");
        q6("/home/students/abc.txt");
        q6("tmp");
        q6("tmp/data2.csv");
        System.out.println("===== 7 =====");
        q7("tmp/none.txt");
        System.out.println("===== 8 =====");
        q8("tmp/data2.csv");
    }

    // 4. 주어진 디렉토리에 있는 모든 파일/디렉토리 이름 목록 출력
    static void q4() {
        File dir = new File("tmp");                // 원래: "d:\\tmp"
        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("유효한 디렉토리가 아닙니다: " + dir.getPath());
            return;
        }
        String[] list = dir.list();                // 이름만 String[] 로 (File[] 가 필요하면 listFiles())
        if (list != null) {                        // 접근 권한이 없으면 null
            Arrays.sort(list);                     // 💡 순서가 정해져 있지 않아서 정렬
            for (String name : list) {
                System.out.println(name);
            }
        }
    }

    // 5. 지정된 파일이나 디렉토리가 존재하는지 확인
    static void q5(String path) {
        File target = new File(path);              // File 객체를 만들어도 실제 파일이 생기지는 않는다
        if (target.exists()) {
            System.out.println("The directory or file exists.");
        } else {
            System.out.println("The directory or file does not exist.");
        }
    }

    // 6. 주어진 경로명이 디렉토리인지 파일인지 확인
    static void q6(String path) {
        File target = new File(path);
        if (target.isDirectory()) {
            System.out.println(path + " is a directory.");
        } else {
            System.out.println(path + " is not a directory.");
        }
        if (target.isFile()) {
            System.out.println(path + " is a file.");
        } else {
            System.out.println(path + " is not a file.");
        }
    }

    // 7. 파일의 마지막 수정 날짜 (없는 파일은 0 → 1970년 1월 1일)
    static void q7(String path) {
        File file = new File(path);
        long lastModified = file.lastModified();   // 1970-01-01 00:00:00 UTC 부터의 밀리초
        Date date = new Date(lastModified);
        System.out.println("lastModified() = " + lastModified);
        System.out.println("The file was last modified on: " + date);
    }

    // 8. 파일 크기를 바이트, KB, MB 단위로 출력
    static void q8(String path) {
        File file = new File(path);
        if (!file.exists()) {
            System.out.println("파일이 존재하지 않습니다.");
            return;
        }
        long bytes = file.length();                // long 타입
        double kb = bytes / 1024.0;                // ⚠ 1024 로 나누면 정수 나눗셈 → 0
        double mb = kb / 1024.0;
        System.out.println(bytes + " bytes");
        System.out.println(kb + " kb");
        System.out.println(mb + " mb");
    }
}
```
<!-- /code -->

**실행 결과**

```text
===== 4 =====
data2.csv
data32.ser
===== 5 =====
The directory or file does not exist.
The directory or file exists.
===== 6 =====
/home/students/abc.txt is not a directory.
/home/students/abc.txt is not a file.
tmp is a directory.
tmp is not a file.
tmp/data2.csv is not a directory.
tmp/data2.csv is a file.
===== 7 =====
lastModified() = 0
The file was last modified on: Thu Jan 01 09:00:00 KST 1970
===== 8 =====
81 bytes
0.0791015625 kb
7.724761962890625E-5 mb
```

**해설**

- **4번** `list()`는 이름만 `String[]`로, `listFiles()`는 `File[]`로 돌려준다. 폴더가 아니거나 접근 권한이 없으면 `null`을 돌려주므로 `if (list != null)`을 검사한다.
- **5번** ★ `new File("...")`을 해도 **실제 파일은 생기지 않는다.** 경로를 가리키는 `File` 객체(정보표)만 메모리에 만들어진다. `exists()`를 호출해야 운영체제에 실제로 있는지 물어본다. `exists()`는 파일이든 디렉토리든 있기만 하면 `true`이다.
- **6번** ★ "디렉토리도 아니고 파일도 아니다"가 둘 다 나오는 이유: `isDirectory()`와 `isFile()`은 **실제로 존재할 때만** `true`이다. `/home/students/abc.txt`는 없는 경로라 둘 다 `false`이다. **`!isDirectory()`라고 해서 파일인 것이 아니다.**

  | 경로 | `isDirectory()` | `isFile()` |
  |---|---|---|
  | `/home/students/abc.txt` (없는 경로) | `false` | `false` |
  | `tmp` (실제 폴더) | `true` | `false` |
  | `tmp/data2.csv` (실제 파일) | `false` | `true` |

- **7번** `lastModified()`는 날짜 문자열이 아니라 1970년 1월 1일 00:00:00 UTC부터 흐른 시간을 **밀리초**로 센 `long` 숫자를 돌려준다(`int`로는 약 21억까지라 부족하다). `new Date(밀리초)`로 바꾸면 날짜로 출력된다.
  - 문제의 `05:30:00 IST 1970`은 **없는 파일**로 실행해서 `lastModified()`가 **0**을 돌려준 결과이다. 인도 시간(UTC+5:30)에서 실행한 출력이고, 한국(UTC+9)에서는 `09:00:00 KST 1970`이 나온다. 실제로는 `exists()`로 먼저 확인한다.
  - 💡 `new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date)`로 `2026-12-08 15:40:00`처럼 출력할 수 있다.
- **8번** `length()`는 바이트 단위의 `long`이다. 1 KB = 1024 bytes, 1 MB = 1024 KB이다.
  - ⚠ `bytes / 1024`처럼 정수끼리 나누면 소수점이 버려져 151 / 1024 = **0**이 된다. **`1024.0`** 으로 나누거나 `(double)`로 바꿔 실수 나눗셈을 한다.
  - `7.72...E-5`는 ×10⁻⁵이라는 지수 표기이다. `double`은 아주 작은 값을 지수 표기로 출력한다. `System.out.printf("%.6f mb%n", mb)`로 쓰면 소수로 나온다.
  - 정리 코드의 `data2.csv`는 81바이트이다(Windows 줄바꿈 `\r\n` 기준, 리눅스에서는 76바이트).

---

[🏠 13주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../files1/README.md)** · [📮 과제](../../4-assignment/files1/README.md)

[◀ 13주차 실습 · files1](../files1/README.md) · 다음: [13주차 과제 · files1 ▶](../../4-assignment/files1/README.md)
