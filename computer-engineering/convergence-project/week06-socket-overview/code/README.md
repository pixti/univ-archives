# 6주차 예제 코드

[🏠 6주차 학습 가이드](../README.md)

강의 슬라이드의 예제 코드(`2-자바 IO 스트림/`, `3-소켓 기초/`)를 이 폴더로 모았다. 노트로 개념을 먼저 익힌 뒤, 여기서 코드를 실행하며 결과를 확인한다.

| 파일 | 노트 | 내용 |
|---|---|---|
| [IO_Example.java](#io_examplejava---scanner로-표준-입력-읽기) | 6-3 | `Scanner`로 표준 입력(`System.in`)에서 이름 · 나이 읽기 |
| [ElapsedTime.java](#elapsedtimejava---1바이트씩-파일-복사) | 6-3 | `FileInputStream` / `FileOutputStream`으로 1바이트씩 파일 복사, 걸린 시간 측정 |
| [ElapsedTimeBuffered.java](#elapsedtimebufferedjava---버퍼-스트림으로-파일-복사) | 6-3 | `BufferedInputStream` / `BufferedOutputStream`으로 파일 복사, 걸린 시간 측정 |
| [InetAddress_Example.java](#inetaddress_examplejava---호스트-이름으로-ip-주소-찾기) | 6-4 | `InetAddress.getByName` · `getAllByName` · `getLocalHost` |
| `test.txt` | 6-3 | 복사 예제의 입력 파일(강의에서 받은 영어 단어장, 5,476,405바이트, MS949). ⚠ 크기가 커서 **저장소에는 넣지 않았다.** 아래 "실행 방법"처럼 직접 만든다. |

## 실행 방법

> 💡 **입력 파일 만들기:** 강의 자료의 `test.txt` 대신 비슷한 크기(약 5MB)의 텍스트 파일을 만들어 쓴다. 파일 크기가 다르면 걸리는 시간도 달라진다.
> ```bash
> # Git Bash / Linux / macOS
> yes "apple banana cherry 사과 바나나 체리" | head -c 5000000 > test.txt
> # PowerShell
> "apple banana cherry " * 250000 | Set-Content -NoNewline test.txt
> ```

**반드시 이 `code/` 폴더에서 실행한다.** 복사 예제는 현재 폴더의 `test.txt`를 읽고 `copy.txt`를 만든다(다른 폴더에서 실행하면 `FileNotFoundException`).

```bash
cd computer-engineering/convergence-project/week06-socket-overview/code
java -Dstdout.encoding=UTF-8 ElapsedTime.java
java -Dstdout.encoding=UTF-8 ElapsedTimeBuffered.java
```

- JDK 11 이상은 `java 파일이름.java`로 컴파일 없이 바로 실행할 수 있다. 컴파일해서 실행하려면 `javac -encoding UTF-8 *.java` 후 `java ElapsedTime`.
- 실행 후 생기는 `copy.txt`(약 5.4MB)는 결과물이므로 지워도 된다.
- IntelliJ에서 실행하면 작업 폴더(Working directory)가 프로젝트 루트가 되므로, Run Configuration의 Working directory를 이 `code/` 폴더로 바꾼다.

---

## IO_Example.java - Scanner로 표준 입력 읽기

`6-3 자바 IO 스트림` · 📄 [`IO_Example.java`](IO_Example.java)

<!-- code: IO_Example.java -->
```java
import java.util.Scanner;

public class IO_Example {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Name: ");
        String name = sc.next();                       // 공백 전까지의 단어 하나

        System.out.print("Age: ");
        int age = sc.nextInt();

        System.out.println("Name " + name + ", Age " + age);

        sc.close();
    }
}
```
<!-- /code -->

**실행 결과** (입력: `Kim 23`)

```text
Name: Age: Name Kim, Age 23
```

**실행 결과** (입력: `Kim abc`)

```text
Name: Age: Exception in thread "main" java.util.InputMismatchException
	at java.base/java.util.Scanner.throwFor(Scanner.java:977)
	at java.base/java.util.Scanner.next(Scanner.java:1632)
	at java.base/java.util.Scanner.nextInt(Scanner.java:2297)
	at java.base/java.util.Scanner.nextInt(Scanner.java:2251)
	...
```

- 입력을 파이프(`printf 'Kim 23\n' | java IO_Example.java`)로 넣어서 실행했기 때문에 입력한 글자가 화면에 보이지 않고 안내 문구 `Name: Age: `가 이어 붙어 나온다. 키보드로 입력하면 `Name: Kim` 다음 줄에 `Age: 23`처럼 보인다.
- `System.in`은 바이트 스트림이다. `Scanner`가 그 바이트를 문자로 바꾸고, 공백 · 줄바꿈으로 토큰을 나눠 자료형에 맞게 변환해 준다.
- `next()`는 공백 전까지의 단어 하나만 읽는다. "Hong Gil Dong"처럼 띄어쓰기가 있는 이름은 `nextLine()`을 써야 한다.
- 정수 자리에 정수가 아닌 값이 오면 `nextInt()`가 `InputMismatchException`을 던진다.
- 💡 한글 이름을 입력하려면 `-Dstdin.encoding=UTF-8`(또는 콘솔 인코딩에 맞는 값)을 붙여 실행한다. JDK 18부터 기본 인코딩이 UTF-8로 바뀌었지만 콘솔 입력은 운영체제 설정을 따를 수 있다([6-3 InputStreamReader와 인코딩](../6-3-java-io-streams.md#inputstreamreader-outputstreamwriter와-인코딩)).

## ElapsedTime.java - 1바이트씩 파일 복사

`6-3 자바 IO 스트림` · 📄 [`ElapsedTime.java`](ElapsedTime.java)

<!-- code: ElapsedTime.java -->
```java
import java.io.*;

public class ElapsedTime {

    public static void main(String[] args) {
        InputStream in = null;
        OutputStream out = null;

        try {
            in = new FileInputStream("test.txt");      // 실행 위치(현재 폴더)의 test.txt
            out = new FileOutputStream("copy.txt");

            int dataRead;
            int bytes = 0;
            long startTime = System.currentTimeMillis();

            while (true) {
                dataRead = in.read();                  // 1바이트 읽기 (파일 끝이면 -1)
                if (dataRead == -1)
                    break;

                out.write(dataRead);                   // 1바이트 쓰기
                bytes++;
            }

            long endTime = System.currentTimeMillis();
            long elapsedTime = endTime - startTime;

            System.out.println("Number of Bytes: " + bytes);
            System.out.println("Elapsed Time(ms) : " + elapsedTime);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {                                    // 강의 코드에는 없음: 스트림 닫기
            try {
                if (in != null)
                    in.close();
                if (out != null)
                    out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (`code/` 폴더에서 실행, 입력 파일 `test.txt`. 시간은 컴퓨터와 실행마다 다르다)

```text
Number of Bytes: 5476405
Elapsed Time(ms) : 33139
```

같은 컴퓨터에서 3번 실행한 시간: 33139 ms, 31668 ms, 32789 ms (약 32초)

- `in.read()`는 1바이트를 읽어 0\~255의 int로 돌려주고, 파일 끝이면 -1을 돌려준다. -1이 나오면 반복을 끝낸다.
- `FileInputStream` / `FileOutputStream`은 버퍼가 없으므로 `read()` · `write()`를 부를 때마다 운영체제를 호출한다. 550만 바이트이면 읽기 · 쓰기를 합쳐 약 1100만 번이다. 그래서 30초 넘게 걸린다.
- 복사 결과 `copy.txt`는 `test.txt`와 바이트까지 같다(`cmp`로 확인). 바이트를 해석하지 않고 그대로 옮기므로 MS949 한글이 들어 있어도 깨지지 않는다.
- 강의 코드는 스트림을 닫지 않는다. `finally`에서 `in` · `out`을 닫도록 추가하였다(`FileOutputStream`은 버퍼가 없어 닫지 않아도 내용은 써지지만, 파일 핸들이 남는다).

## ElapsedTimeBuffered.java - 버퍼 스트림으로 파일 복사

`6-3 자바 IO 스트림` · 📄 [`ElapsedTimeBuffered.java`](ElapsedTimeBuffered.java)

<!-- code: ElapsedTimeBuffered.java -->
```java
import java.io.*;

public class ElapsedTimeBuffered {

    public static void main(String[] args) {
        InputStream in = null;
        BufferedInputStream bin = null;
        OutputStream out = null;
        BufferedOutputStream bout = null;

        try {
            in = new FileInputStream("test.txt");      // 기반 스트림
            bin = new BufferedInputStream(in);         // 보조 스트림 (기반 스트림을 생성자 인자로 받음)

            out = new FileOutputStream("copy.txt");
            bout = new BufferedOutputStream(out);

            byte[] buf = new byte[1024];
            int dataRead;
            int bytes = 0;
            long startTime = System.currentTimeMillis();

            while (true) {
                dataRead = bin.read(buf);              // 최대 1024바이트를 buf에 읽음, 읽은 개수 반환
                if (dataRead == -1)
                    break;

                bout.write(buf, 0, dataRead);          // 읽은 만큼만 쓰기
                bytes += dataRead;
            }
            bout.flush();                              // 💡 버퍼에 남은 내용까지 파일에 쓴 뒤 시간을 잰다

            long endTime = System.currentTimeMillis();
            long elapsedTime = endTime - startTime;

            System.out.println("Number of Bytes: " + bytes);
            System.out.println("Elapsed Time(ms) : " + elapsedTime);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (bin != null)
                    bin.close();                       // 보조 스트림을 닫으면 연결된 기반 스트림도 닫힌다
                if (bout != null)
                    bout.close();                      // close() 하면서 남은 버퍼 내용도 flush
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (`code/` 폴더에서 실행, 입력 파일 `test.txt`. 시간은 컴퓨터와 실행마다 다르다)

```text
Number of Bytes: 5476405
Elapsed Time(ms) : 19
```

같은 컴퓨터에서 3번 실행한 시간: 19 ms, 16 ms, 13 ms

| 예제 | 5,476,405바이트 복사 시간 |
|---|---|
| `ElapsedTime` (1바이트씩, 버퍼 없음) | 약 32,000 ms |
| `ElapsedTimeBuffered` (버퍼 스트림 + 1024바이트 배열) | 약 16 ms |

- `BufferedInputStream`은 보조 스트림이므로 기반 스트림 `FileInputStream`을 생성자 인자로 받는다. 내부 버퍼(기본 8192바이트)를 채울 때만 운영체제를 부르고, `read()`는 그 버퍼에서 꺼내 준다.
- `bin.read(buf)`는 최대 1024바이트를 읽어 **읽은 개수**를 돌려준다. 마지막에는 1024보다 적게 읽을 수 있으므로 `bout.write(buf, 0, dataRead)`처럼 읽은 만큼만 쓴다. `write(buf)`로 쓰면 마지막 블록 뒤에 이전 데이터 찌꺼기가 붙는다.
- `bin.close()`처럼 보조 스트림을 닫으면 연결된 기반 스트림(`in`)도 함께 닫힌다. `bout.close()`는 닫기 전에 버퍼에 남은 내용을 `flush()`한다.
- 강의 코드는 반복이 끝나자마자 시간을 잰다. 그때는 마지막 버퍼 내용이 아직 파일에 쓰이지 않았을 수 있으므로, 시간을 재기 전에 `bout.flush()`를 추가하였다(💡). 시간 차이는 거의 없다.
- 💡 이 예제는 버퍼 스트림과 1024바이트 배열을 함께 쓴다. 따로 재 보니 "버퍼 스트림 + 1바이트씩 `read()`"는 약 110 ms, "버퍼 스트림 없이 `FileInputStream` + `byte[1024]`"는 약 45 ms였다(같은 컴퓨터, 직접 측정). 둘 다 운영체제 호출 횟수를 줄이기 때문에 1바이트씩 직접 읽는 것보다 수백 배 빠르다.

## InetAddress_Example.java - 호스트 이름으로 IP 주소 찾기

`6-4 소켓 기초` · 📄 [`InetAddress_Example.java`](InetAddress_Example.java)

<!-- code: InetAddress_Example.java -->
```java
import java.io.*;
import java.net.*;

public class InetAddress_Example {
    public static void main(String args[]) {
        InetAddress ir = null;
        InetAddress[] irArr = null;
        String hostname;
        BufferedReader br;
        br = new BufferedReader(new InputStreamReader(System.in));   // 키보드 입력을 줄 단위로

        try {
            System.out.print("Input Host name: ");
            if ((hostname = br.readLine()) != null) {
                System.out.println();
                ir = InetAddress.getByName(hostname);                // DNS 조회 (첫 번째 주소)
                System.out.println("Host name: " + ir.getHostName());
                System.out.println("IP address: " + ir.getHostAddress());
                System.out.println();

                irArr = InetAddress.getAllByName(hostname);          // 그 이름의 모든 주소
                for (int i = 0; i < irArr.length; i++) {
                    System.out.println("IP[" + i + "]: " + irArr[i]); // toString() = "호스트이름/IP"
                }
                System.out.println();
            }

            InetAddress laddr = InetAddress.getLocalHost();          // 이 컴퓨터
            System.out.println("Local host name: " + laddr.getHostName());
            System.out.println("Local IP address: " + laddr.getHostAddress());
        } catch (UnknownHostException e) {
            System.out.println(e);
        } catch (IOException e) {
            System.out.println(e);
        }
    }
}
```
<!-- /code -->

결과가 **네트워크 상태 · DNS 서버 · 컴퓨터 설정에 따라 달라지므로** 어디서나 같은 결과가 나오는 `localhost`를 위주로 확인하였다.

**실행 결과** (입력: `localhost`)

```text
Input Host name: 
Host name: localhost
IP address: 127.0.0.1

IP[0]: localhost/127.0.0.1
IP[1]: localhost/0:0:0:0:0:0:0:1

Local host name: <컴퓨터 이름>
Local IP address: <이 컴퓨터의 IP>
```

**실행 결과** (입력: `no-such-host.invalid`, 존재하지 않는 이름)

```text
Input Host name: 
java.net.UnknownHostException: 알려진 호스트가 없습니다 (no-such-host.invalid)
```

**실행 결과** (강의 자료의 실행 예, 입력: `www.naver.com`)

```text
Input Host name: www.naver.com

Host name: www.naver.com
IP address: 223.130.195.200

IP[0]: www.naver.com/223.130.195.200
IP[1]: www.naver.com/223.130.200.107

Local host name: DESKTOP-27NVL43
Local IP address: 202.31.202.165
```

- `localhost`는 자기 자신을 가리키는 이름이다. IPv4 `127.0.0.1`과 IPv6 `::1`(`0:0:0:0:0:0:0:1`) 두 개가 나온다. `getByName`은 그중 첫 번째를 돌려준다.
- `InetAddress`의 `toString()`은 `호스트이름/IP주소` 형식이다. `getByName("127.0.0.1")`처럼 IP를 직접 넣으면 이름 없이 `/127.0.0.1`로 나온다.
- 마지막 두 줄(`getLocalHost()`)은 실행한 컴퓨터의 이름과 IP이므로 위 결과에서는 가렸다. 랜카드가 여러 개(유선 · 무선 · 가상 머신용 가상 어댑터 등)이면 기대한 주소가 아닌 다른 어댑터의 주소가 나올 수 있다. 실제로 이 예제를 실행한 컴퓨터에서는 가상 어댑터의 사설 IP(192.168.x.x)가 나왔다.
- 이름을 찾지 못하면 `UnknownHostException`이 발생한다. 오류 메시지는 운영체제 언어를 따른다(한국어 Windows에서는 "알려진 호스트가 없습니다"). 예외가 같은 `try` 안에서 나므로 그 뒤의 `getLocalHost()` 출력도 건너뛴다.
- 실제 도메인(예: `www.kumoh.ac.kr`)을 넣으면 인터넷 연결과 DNS가 필요하다. DNS의 부하 분산 때문에 실행할 때마다 IP 개수와 순서가 달라질 수 있다(강의 자료에서 www.naver.com은 IP 2개).
- `InputStreamReader(System.in)` → `BufferedReader`로 감싸 `readLine()`으로 한 줄을 읽는다([6-3](../6-3-java-io-streams.md)의 스트림 체인). 입력 없이 EOF가 오면 `readLine()`이 `null`이므로 조회를 건너뛰고 `getLocalHost()`만 출력한다.

---

[🏠 6주차 학습 가이드](../README.md)
