# Week 13: 파일 입출력 (스트림 · 문자 스트림 · Scanner · PrintWriter · 토큰 분리 · 객체 직렬화 · File)

[🏠 자바프로그래밍](../README.md) · **13주차 학습 가이드** · [📖 강의 노트](1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](1-lecture/code/README.md) · [📝 퀴즈](2-quiz/README.md) · [🧪 실습](3-practice/files1/README.md) · [📮 과제](4-assignment/files1/README.md)

[◀ 12주차 과제 · collections2](../week12-generics/4-assignment/collections2/README.md) · 다음: [13-1. 파일 1: 스트림과 바이트 스트림 클래스 ▶](1-lecture/13-1-stream-byte-stream.md)

자바프로그래밍(GA1001) 13주차 정리이다. 기말고사 범위의 마지막 주차이다.

- 강의 내용은 `1-lecture/`에 정리하였다. 그림은 `1-lecture/images/`에 있다.
- 퀴즈 · 실습 · 과제는 폴더마다 `README.md`에 **문제 → 풀이 코드 → 실행 결과 → 해설** 순서로 정리하였다. 같은 폴더의 `.java` 파일은 바로 실행해 볼 수 있는 코드이다.
- 실습과 과제는 수업 자료(File1 · File2)에 맞추어 `files1/`, `files2/` 폴더로 나누었다.
- 강의 노트마다 끝에 **연습문제**(빈칸 · O/X · 실행 결과 · 코드 작성)와 풀이를 넣었다.
- 모든 코드는 **JDK 25**로 실행을 확인하였다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 헷갈리기 쉬운 부분 |
| ★ | 시험 출제 예상, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명, 수업 기준과 최신 JDK의 차이 |
| ❌ / ✅ | 틀린 코드 / 고친 코드 |

## 📚 학습 순서

| 단계 | 공부 방법 | 바로가기 |
|---|---|---|
| 1️⃣ 강의 | 강의 노트로 개념을 익히고, 예제 코드를 직접 실행해 결과를 확인한다. 노트 끝의 연습문제를 풀어 본다. | 노트 [13-1](1-lecture/13-1-stream-byte-stream.md) · [13-2](1-lecture/13-2-char-stream-buffer-stream.md) · [13-3](1-lecture/13-3-scanner.md) · [13-4](1-lecture/13-4-printwriter.md) · [13-5](1-lecture/13-5-tokenizing.md) · [13-6](1-lecture/13-6-serialization.md) · [13-7](1-lecture/13-7-file-class.md) · [예제 코드](1-lecture/code/README.md) |
| 2️⃣ 퀴즈 | 문제만 보고 답을 먼저 떠올린 뒤, 정답과 해설로 확인한다. | [퀴즈](2-quiz/README.md) |
| 3️⃣ 실습 | 문제를 직접 풀어 본 뒤, 풀이 코드 · 실행 결과 · 해설과 비교한다. | [files1](3-practice/files1/README.md) · [files2](3-practice/files2/README.md) |
| 4️⃣ 과제 | 실습에서 익힌 내용을 응용한다. ⚠ 표시한 자주 틀리는 부분을 다시 확인한다. | [files1](4-assignment/files1/README.md) · [files2](4-assignment/files2/README.md) |

## 1️⃣ 강의 노트 (`1-lecture/`)

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 13-1 | [파일 1: 스트림과 바이트 스트림 클래스](1-lecture/13-1-stream-byte-stream.md) | 스트림, 바이트 vs 문자 스트림(255 → 4바이트 / 3바이트), `FileInputStream` · `FileOutputStream`(⚠ `write(int)`는 맨 끝 1바이트, -2 → 254), `DataInputStream` · `DataOutputStream`(⚠ `readChars()` 없음) |
| 13-2 | [파일 2: 문자 스트림과 버퍼 스트림](1-lecture/13-2-char-stream-buffer-stream.md) | 인코딩(MS949 · UTF-8 · UTF-16), `OutputStreamWriter` · `InputStreamReader`(⚠ 인코딩 ≠ 디코딩이면 깨짐, `getEncoding()`은 `UTF8`), `FileReader` · `FileWriter`, 버퍼 스트림과 `flush()` |
| 13-3 | [파일 3: Scanner 클래스](1-lecture/13-3-scanner.md) | 입력 소스(키보드 · 파일 · 문자열), `next~` · `hasNext~`, ⚠ `nextInt()` 다음 `nextLine()` |
| 13-4 | [파일 4: PrintWriter 클래스](1-lecture/13-4-printwriter.md) | `print` · `println`으로 기본형 바로 출력, `close()` · `flush()`, 줄 번호 붙여 저장 |
| 13-5 | [파일 5: 토큰 분리하기](1-lecture/13-5-tokenizing.md) | `split("[,]+")`, 반별 평균, `useDelimiter("\\s*또는\\s*")` |
| 13-6 | [파일 6: 객체 직렬화](1-lecture/13-6-serialization.md) | `Serializable`, `writeObject` · `readObject`(형변환, `ClassNotFoundException`), `transient` |
| 13-7 | [파일 7: 파일 관리 (File 클래스)](1-lecture/13-7-file-class.md) | `exists` · `isFile` · `isDirectory`(⚠ 없는 경로는 둘 다 `false`) · `list` / `listFiles` · `length` · `lastModified` · `mkdir` |

### 그림

| 그림 | 노트 |
|---|---|
| [입력 스트림과 출력 스트림](1-lecture/images/stream-concept.svg) · [스트림 클래스 계층](1-lecture/images/stream-hierarchy.svg) · [255를 바이트 / 문자로 저장](1-lecture/images/byte-vs-char.svg) · [`write(int)`는 맨 끝 1바이트](1-lecture/images/write-int-lowest-byte.svg) · [보조 스트림으로 감싸기](1-lecture/images/stream-chaining.svg) | 13-1 |
| [버퍼와 `flush()`](1-lecture/images/buffer-flush.svg) | 13-2 |
| [`nextInt()` 다음 `nextLine()`](1-lecture/images/scanner-nextline.svg) | 13-3 |
| [`useDelimiter`로 토큰 나누기](1-lecture/images/delimiter-tokens.svg) | 13-5 |
| [객체 직렬화와 `transient`](1-lecture/images/serialization.svg) | 13-6 |

### 강의 예제 코드 ([`1-lecture/code/`](1-lecture/code/README.md))

| 파일 | 차시 | 내용 |
|---|---|---|
| [FileInputStreamTest.java](1-lecture/code/README.md#fileinputstream) | 13-1 | `read()`로 1바이트씩 |
| [FileStreamTest.java](1-lecture/code/README.md#실습-fileinputstream과-fileoutputstream) | 13-1 | [실습] `write(int)` · `write(byte[])` |
| [DataStreamTest.java](1-lecture/code/README.md#실습-datainputstream과-dataoutputstream) | 13-1 | [실습] `DataOutputStream` · `DataInputStream` |
| [DefaultEncodingTest.java](1-lecture/code/README.md#기본-인코딩-확인) | 13-2 | 기본 인코딩 확인 |
| [StreamWriterReaderTest.java](1-lecture/code/README.md#실습-outputstreamwriter와-inputstreamreader) | 13-2 | [실습] 인코딩 ≠ 디코딩 |
| [ConsoleToFileWriter.java](1-lecture/code/README.md#실습-콘솔에서-읽어-들이고-filewriter로-출력) | 13-2 | [실습] 콘솔 → `FileWriter` |
| [BufferedOutputStreamTest.java](1-lecture/code/README.md#실습-bufferedoutputstream) | 13-2 | [실습] 버퍼 크기 5와 `flush()` |
| [ScannerConsoleTest.java](1-lecture/code/README.md#실습-scanner로-콘솔에서-정수값-읽기) | 13-3 | [실습] `hasNextInt()` |
| [ScannerPitfallTest.java](1-lecture/code/README.md#실습-scanner를-사용하면서-범하기-쉬운-오류) | 13-3 | [실습] `nextInt()` 다음 `nextLine()` |
| [PrintWriterTest.java](1-lecture/code/README.md#실습1-printwriter-사용하여-저장하기) | 13-4 | [실습1] `PrintWriter` |
| [LineNumberTest.java](1-lecture/code/README.md#실습2-줄-번호-붙여-저장하기) | 13-4 | [실습2] 줄 번호 붙이기 |
| [SplitTokenTest.java](1-lecture/code/README.md#split을-이용한-토큰-분리) | 13-5 | `split("[,]+")` |
| [ScoreAverageTest.java](1-lecture/code/README.md#실습-토큰-분리하기-반별-평균) | 13-5 | [실습] 반별 평균 |
| [DelimiterTest.java](1-lecture/code/README.md#usedelimiter를-이용한-토큰-분리) | 13-5 | `useDelimiter` |
| [SerializationTest.java](1-lecture/code/README.md#실습-객체-직렬화-하기--복원--transient) | 13-6 | [실습] 직렬화 · 복원 · `transient` |
| [FileClassTest.java](1-lecture/code/README.md#file-클래스-isfile--list--length--mkdir) | 13-7 | `File` 메소드 |
| [FileInfoTest.java](1-lecture/code/README.md#실습-file-클래스-사용하기) | 13-7 | [실습] 파일 · 디렉토리 정보 |

## 2️⃣ 퀴즈 ([`2-quiz/`](2-quiz/README.md))

| 파일 | 내용 |
|---|---|
| [README](2-quiz/README.md#1-빈-곳-채우기-a--o) | 1번 빈칸 (a) \~ (o), 2번 O / X (⚠ `readChars()`는 없음) |
| [FileQuiz.java](2-quiz/README.md#3--5-실행-결과-쓰기) | 3번 기본 인코딩 `MS949`, 4번 `getEncoding()` → `UTF8`, 5번 `useDelimiter` → `1` `2` `red` `blue` |

## 3️⃣ 실습 (`3-practice/`)

| 파일 | 문제 |
|---|---|
| [files1/ReadFileToByteArray.java](3-practice/files1/README.md#1-파일의-내용을-바이트-배열로-읽기) | 1. `read(byte[])` (⚠ `new String(b, 0, readCount)`) |
| [files1/ReadFileLineByLine.java](3-practice/files1/README.md#2-파일-내용을-한-줄씩-읽기) | 2. `BufferedReader.readLine()` · `Scanner` |
| [files1/StoreAndLoadTest.java](3-practice/files1/README.md#3-정수형-더블형-스트링형-변수의-값을-저장하고-읽어-오기) | 3. 같은 값을 a) `DataOutputStream` b) `FileWriter` c) `PrintWriter`로 (★ 세 방식 비교) |
| [files1/EncodingTest.java](3-practice/files1/README.md#4-인코딩-방식이-다른-문자열-스트림-읽기) | 4. UTF-16으로 저장 · 읽기 |
| [files1/AppendModeTest.java](3-practice/files1/README.md#5-append-mode로-write-하기) | 5. `new FileWriter(이름, true)` |
| [files2/CsvTest.java](3-practice/files2/README.md#1-csv-파일로-저장-및-읽기) | 1. `Student[]` → CSV → `Student[]` |
| [files2/SerializeStudentsTest.java](3-practice/files2/README.md#2-1번-문제를-객체-직렬화-방식으로) | 2. 같은 배열을 객체 직렬화로 |
| [files2/MergeFiles.java](3-practice/files2/README.md#3-명령어-라인으로-주어진-2개의-텍스트-파일을-합하여-하나의-파일로-만들기) | 3. 명령행 인수의 두 파일 합치기 |
| [files2/FileClassPractice.java](3-practice/files2/README.md#4--8-file-클래스) | 4 \~ 8. `File` 클래스 (⚠ `/ 1024.0`, 없는 파일의 `lastModified()`는 0) |

## 4️⃣ 과제 (`4-assignment/`)

| 파일 | 문제 |
|---|---|
| [files1/CaesarCipher.java](4-assignment/files1/README.md#1-시저-암호) | 1. 시저 암호 `(ch - 'a' + 3) % 26 + 'A'` |
| [files1/FindWord.java](4-assignment/files1/README.md#2-파일에서-특정-단어를-찾아-파일-이름과-라인-번호-출력) | 2. 단어가 있는 줄 번호 출력 (⚠ `lineNum++` 위치) |
| [files1/WordCount.java](4-assignment/files1/README.md#3-텍스트-파일의-문자-수-단어-수-라인-수) | 3. 문자 · 단어 · 라인 수 (⚠ `split(" ")` → 16, `split("\\s+")` → 12) |
| [files2/CompareFiles.java](4-assignment/files2/README.md#1-두-개의-텍스트-파일을-비교하여-일치하는지-검사) | 1. 두 파일 비교 (a) 한 줄씩 (b) 한 글자씩 |
| [files2/FilterFiles.java](4-assignment/files2/README.md#2-지정된-폴더에서-특정-확장자를-가진-파일명-출력) | 2. `FilenameFilter` · 람다식 |
| [files2/CheckPermission.java](4-assignment/files2/README.md#3-파일이나-디렉토리의-읽기-및-쓰기-권한-확인) | 3. `canRead()` · `canWrite()` |

## 핵심 정리

- **스트림의 종류**
  - 바이트 스트림(`InputStream` / `OutputStream`, `~Stream`)은 메모리 모양 그대로 저장하고, 문자 스트림(`Reader` / `Writer`)은 인코딩한 글자로 저장한다.
  - 저수준 스트림(`FileInputStream`, `FileReader` 등)은 파일에 직접 연결되고, 보조 스트림(`DataOutputStream`, `OutputStreamWriter`, `BufferedReader`, `ObjectOutputStream`)은 생성자 인수로 다른 스트림을 받아 감싼다.
- **바이트 스트림**
  - `read()`는 0\~255, 파일 끝이면 -1을 돌려주고, `write(int)`는 맨 끝 1바이트만 저장한다.
  - `DataOutputStream`은 기본형을 그대로 저장하며, 쓴 순서 그대로 읽어야 한다. `readChars()`는 없다.
- **문자 스트림과 인코딩**
  - 자바 문자는 유니코드 2바이트이고, 저장할 때 인코딩(MS949 · UTF-8 · UTF-16)에 따라 값이 달라진다.
  - 인코딩과 디코딩 방식이 다르면 글자가 깨진다. `FileReader` / `FileWriter`는 기본 인코딩으로 고정되어 있다.
- **버퍼와 닫기**
  - 버퍼 스트림은 API 호출 횟수를 줄인다. `flush()` 또는 `close()`를 해야 버퍼의 데이터가 출력된다.
  - `BufferedReader.readLine()`은 파일 끝에서 `null`을 돌려준다.
- **Scanner · PrintWriter · 토큰**
  - `Scanner`는 키보드 · 파일 · 문자열을 읽는다. `nextInt()` 다음 `nextLine()`은 빈 문자열을 읽는다.
  - `PrintWriter`는 기본형을 변환 없이 출력한다.
  - 토큰 분리는 `split(정규식)` 또는 `useDelimiter(정규식)`로 한다.
- **직렬화와 File**
  - `Serializable`을 구현한 클래스만 직렬화된다. `readObject()`는 형변환하고, `transient` 필드는 복원하면 기본값이다.
  - `File` 객체를 만들어도 파일은 생기지 않으며, 없는 경로는 `isFile()` · `isDirectory()` 모두 `false`이다.

## 📁 구조

```
week13-file-io/
├── README.md              학습 가이드 (이 문서)
├── 1-lecture/             1️⃣ 강의 노트 (13-1 ~ 13-7)
│   ├── images/            　  그림 (SVG)
│   └── code/              　  강의 예제 코드 (README + .java + 입력 파일)
├── 2-quiz/                2️⃣ 퀴즈 (README + .java)
├── 3-practice/            3️⃣ 실습
│   ├── files1/            바이트 배열 · 한 줄씩 읽기, 세 가지 저장 방식, 인코딩, append
│   └── files2/            CSV, 객체 직렬화, 파일 합치기, File 클래스
└── 4-assignment/          4️⃣ 과제
    ├── files1/            시저 암호, 단어 찾기, 문자 · 단어 · 라인 수
    └── files2/            파일 비교, 확장자 거르기, 권한 확인
```

## ▶ 실행 방법

파일을 읽고 쓰는 예제라서 **코드가 있는 폴더로 이동한 뒤** 실행한다. 입력 파일이 그 폴더에 있고, 결과 파일(`*.out`, `*.dat`, `*.ser`, `*.csv`)도 그 폴더에 만들어진다.

```bash
cd 1-lecture/code
java FileStreamTest.java

cd 3-practice/files2
java CsvTest.java
java MergeFiles.java src1.txt src2.txt dst.out          # 명령행 인수
```

키보드 입력을 받는 파일(`ConsoleToFileWriter`, `BufferedOutputStreamTest`, `ScannerConsoleTest`, `LineNumberTest`, `SplitTokenTest`, `FileInfoTest`)은 실행한 뒤 값을 입력하거나, 입력을 넘겨서 실행한다.

```bash
printf 'ABCDEFG\n' | java BufferedOutputStreamTest.java
```

Windows 콘솔에서 한글이 깨지면 `java -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 파일.java`로 실행한다.

> 💡 강의 코드는 `c:\Temp\...`, 실습 코드는 바탕화면이나 `d:\tmp\...`처럼 절대 경로를 썼다. 정리 코드는 어느 컴퓨터에서나 실행되도록 **실행한 폴더 기준의 상대 경로**로 바꾸었고, 원래 경로는 주석에 남겼다.

---

[🏠 자바프로그래밍](../README.md) · **13주차 학습 가이드** · [📖 강의 노트](1-lecture/13-1-stream-byte-stream.md) · [💻 예제 코드](1-lecture/code/README.md) · [📝 퀴즈](2-quiz/README.md) · [🧪 실습](3-practice/files1/README.md) · [📮 과제](4-assignment/files1/README.md)

[◀ 12주차 과제 · collections2](../week12-generics/4-assignment/collections2/README.md) · 다음: [13-1. 파일 1: 스트림과 바이트 스트림 클래스 ▶](1-lecture/13-1-stream-byte-stream.md)
