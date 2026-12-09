# 7주차 예제 코드 (TCP 클라이언트)

[🏠 7주차 학습 가이드](../README.md)

강의 자료 `4-TCP 클라이언트`의 예제 코드를 실행할 수 있게 정리하였다. 노트([7-1](../7-1-java-net-and-socket-procedure.md) · [7-2](../7-2-socket-creation-and-connection.md) · [7-3](../7-3-stream-io-and-echo-client.md))로 개념을 먼저 익힌 뒤 실행해 본다.

- 모든 코드는 **JDK 25**, Windows 11에서 실행을 확인하였다.
- `www.naver.com`에 접속하는 예제는 인터넷 연결이 필요하다. 접속한 IP 주소와 포트 번호는 실행할 때마다(네트워크 환경마다) 다르다.
- 에코 예제는 서버(`EchoServer_TCP`)를 **먼저** 실행해야 한다. 포트 5000을 다른 프로그램이 쓰고 있으면 서버에서 `BindException`이 난다.

| 파일 | 내용 |
|---|---|
| [MakeSocket_Example.java](#서버에-연결하기-makesocket_example) | `new Socket("www.naver.com", 80)` 한 줄로 소켓 생성 + TCP 연결 |
| [CheckPorts_Example.java](#열린-포트-검사-checkports_example) | 80, 81번 포트에 차례로 연결해 보기 (연결 거부 · 시간 초과는 `SocketException`) |
| [SocketMethods_Example.java](#소켓의-주소-정보-확인-socketmethods_example) | `getInetAddress()` · `getPort()` · `getLocalAddress()` · `getLocalPort()` |
| [EchoClient_TCP.java](#에코-클라이언트와-서버-echoclient_tcp--echoserver_tcp) | 에코 클라이언트: 입력 → `write()` + `flush()` → `readLine()` → 출력, `"quit"`이면 종료 |
| [EchoServer_TCP.java](#에코-클라이언트와-서버-echoclient_tcp--echoserver_tcp) | 에코 서버 (클라이언트를 시험하기 위한 서버. 서버 코드는 9주차에서 자세히 다룬다) |

---

## 서버에 연결하기 (MakeSocket_Example)

`7-2 Socket 생성과 연결` · 📄 [`MakeSocket_Example.java`](MakeSocket_Example.java)

<!-- code: MakeSocket_Example.java -->
```java
import java.io.*;
import java.net.*;

public class MakeSocket_Example {
    public static void main(String args[]) {
        try {
            Socket cliSocket = new Socket("www.naver.com", 80);   // socket() + connect()
            System.out.println("Server Connected");
            cliSocket.close();
        } catch (UnknownHostException e) {      // DNS로 이름을 찾지 못함
            System.err.println("Server not found");
        } catch (SocketException e) {           // 연결 거부 · 시간 초과 등 (ConnectException 포함)
            System.err.println("Server not connected");
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
Server Connected
```

- `Socket(String remoteHost, int remotePort)` 생성자는 C/C++의 `socket()`과 `connect()`를 한 번에 한다. 생성자가 리턴하면 이미 서버와 TCP 연결(3-way 핸드셰이크)이 끝난 상태이다.
- 호스트 이름(`www.naver.com`)을 주면 내부적으로 DNS가 IP 주소를 찾아 준다.
- 예외는 좁은 것부터 잡는다. `UnknownHostException`(이름을 IP로 바꾸지 못함)과 `SocketException`(연결 실패)은 모두 `IOException`의 하위 클래스이므로 `IOException`보다 먼저 써야 한다.

> ⚠ **주의:** 슬라이드는 `UnknownHostException`을 "주어진 호스트 이름이 알려져 있지 않거나 **서버가 작동하지 않는 경우**"라고 설명한다. 실제로 서버가 작동하지 않으면(그 포트에서 기다리는 프로그램이 없으면) `UnknownHostException`이 아니라 `ConnectException`(`SocketException`의 하위 클래스)이 난다. 이 PC에서 확인한 예외는 다음과 같다.
>
> | 상황 | 예외 |
> |---|---|
> | 없는 호스트 이름 (`no-such-host.invalid`) | `java.net.UnknownHostException: no-such-host.invalid` |
> | 서버 프로그램이 없는 포트 (`localhost:5999`) | `java.net.ConnectException: Connection refused: connect` |
> | 응답이 없는 포트 (`www.naver.com:81`) | `java.net.ConnectException: Connection timed out: connect` (약 21초 뒤) |

## 열린 포트 검사 (CheckPorts_Example)

`7-2 Socket 생성과 연결` · 📄 [`CheckPorts_Example.java`](CheckPorts_Example.java)

<!-- code: CheckPorts_Example.java -->
```java
import java.io.*;
import java.net.*;

public class CheckPorts_Example {
    public static void main(String args[]) {
        for (int i = 80; i < 82; i++) {          // 80, 81 두 개만 검사한다
            try {
                System.out.print("Checking Port number " + i + " ==> ");
                Socket cliSocket = new Socket("www.naver.com", i);
                System.out.println("in use");
                cliSocket.close();
            } catch (UnknownHostException e) {
                System.err.println("Server not found");
            } catch (SocketException e) {       // 연결 거부 · 시간 초과 → 그 포트로는 서비스하지 않음
                System.err.println("not connected");
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
Checking Port number 80 ==> in use
Checking Port number 81 ==> not connected
```

- 포트 번호를 바꿔 가며 `Socket`을 만들어 본다. 연결되면 그 포트에서 서비스(여기서는 웹 서버, 80번)가 동작하고 있다는 뜻이다.
- 81번은 응답이 없어 연결 시간 초과(`ConnectException: Connection timed out`)가 난다. 이 예외는 `SocketException`의 하위 클래스이므로 `"not connected"`가 출력된다. 이 PC에서는 81번 검사에 약 21초가 걸렸다(Windows의 기본 연결 시간 제한).
- `"not connected"`는 `System.err`로 출력하므로, 터미널에서는 같은 줄에 보이지만 표준 출력만 파일로 저장하면 빠진다.

> ⚠ **주의:** 검사 범위를 넓히면(예: 1 \~ 1024) 응답 없는 포트마다 수십 초씩 기다리므로 매우 오래 걸린다. 또 남의 서버 포트를 대량으로 검사하는 것은 포트 스캔으로 취급되어 차단될 수 있다. 연습은 범위를 좁게 하거나 `localhost`로 한다. 연결 시간 제한을 줄이려면 빈 소켓을 만든 뒤 `cliSocket.connect(new InetSocketAddress(host, i), 1000)`처럼 제한 시간(밀리초)을 주는 `connect()`를 쓴다.

## 소켓의 주소 정보 확인 (SocketMethods_Example)

`7-2 Socket 생성과 연결` · 📄 [`SocketMethods_Example.java`](SocketMethods_Example.java)

<!-- code: SocketMethods_Example.java -->
```java
import java.io.*;
import java.net.*;

public class SocketMethods_Example {
    public static void main(String args[]) {
        try {
            Socket cliSocket = new Socket("www.naver.com", 80);
            System.out.println("Server Connected");
            // 원격 IP 주소 · 원격 포트 번호 (연결한 서버)
            System.out.println("Server: " + cliSocket.getInetAddress() + ", " + cliSocket.getPort());
            // 지역 IP 주소 · 지역 포트 번호 (운영체제가 정해 준 클라이언트 쪽 값)
            System.out.println("Client: " + cliSocket.getLocalAddress() + ", " + cliSocket.getLocalPort());
            cliSocket.close();
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (SocketException e) {
            System.err.println("Server not connected");
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}
```
<!-- /code -->

**실행 결과** (두 번 실행)

```text
Server Connected
Server: www.naver.com/23.207.176.194, 80
Client: /192.168.0.10, 59561
```

```text
Server Connected
Server: www.naver.com/23.207.176.194, 80
Client: /192.168.0.10, 59562
```

- `Server:` 줄은 소켓 구조체의 **원격** IP 주소와 포트 번호, `Client:` 줄은 **지역** IP 주소와 포트 번호이다.
- 지역 IP 주소와 지역 포트 번호는 코드에서 주지 않았다. 운영체제가 채운다. 지역 포트(59561, 59562)는 운영체제가 실행할 때마다 비어 있는 번호를 골라 주므로 매번 달라진다.
- `InetAddress`를 출력하면 `호스트이름/IP주소` 형태이다. 이름 없이 IP로만 만든 주소는 `/192.168.0.10`처럼 앞부분이 비어 있다.
- 서버 IP 주소는 DNS가 돌려준 값이라 네트워크 환경과 시점에 따라 다르다(슬라이드 실행 예: `www.naver.com/223.130.200.104, 80`, `Client: /202.31.202.165, 62950`).

## 에코 클라이언트와 서버 (EchoClient_TCP · EchoServer_TCP)

`7-3 스트림 입출력과 에코 클라이언트` · 📄 [`EchoClient_TCP.java`](EchoClient_TCP.java) · [`EchoServer_TCP.java`](EchoServer_TCP.java)

**실행 순서:** 터미널 두 개를 연다. ① 터미널 1에서 서버를 **먼저** 실행한다. ② 서버에 `Waiting for connection...`이 보이면 터미널 2에서 클라이언트를 실행한다. ③ 클라이언트에서 문장을 입력하고, `quit`을 입력하면 둘 다 끝난다.

```text
(터미널 1) java EchoServer_TCP.java
(터미널 2) java EchoClient_TCP.java
```

<!-- code: EchoClient_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        String host = "localhost";

        try {
            // 1. 소켓 객체 생성 (서버 IP · 포트 → socket() + connect())
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            // 2. 입 · 출력 스트림 개설 (바이트 스트림 → 문자 스트림 → 버퍼 스트림)
            is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            // 3. 데이터 송 · 수신 (보내고 → 받고를 차례로 반복)
            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");    // readLine()은 줄바꿈을 빼고 돌려주므로 다시 붙인다
                bw.flush();                     // 버퍼에 남은 데이터를 지금 소켓 송신 버퍼로

                if (writeBuf.equals("quit")) break;

                readBuf = br.readLine();
                System.out.println("RX Message: " + readBuf);
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            // 4. 소켓 종료
            try {
                if (cliSocket != null) cliSocket.close();   // 💡 연결에 실패하면 cliSocket이 null이다
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

<!-- code: EchoServer_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf;

        try {
            // listenSocket = new ServerSocket(5000);          // IP 주소를 주지 않으면 0.0.0.0 (모든 인터페이스)
            InetAddress ir = InetAddress.getByName("127.0.0.1");
            listenSocket = new ServerSocket(5000, 50, ir);     // 포트 5000, 대기 큐 50, 127.0.0.1에서만 받음
            System.out.println("Listen: " + listenSocket.getInetAddress() + ", " + listenSocket.getLocalPort());
            System.out.println("Waiting for connection...");

            commSocket = listenSocket.accept();                // 클라이언트가 접속할 때까지 기다림
            System.out.println("Comm: " + commSocket.getLocalAddress() + ", " + commSocket.getLocalPort());
            System.out.println("Client: " + commSocket.getInetAddress() + ", " + commSocket.getPort());

            is = commSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = commSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            while ((readBuf = br.readLine()) != null) {        // null = 상대가 연결을 끊음
                System.out.println(readBuf);
                if (readBuf.equals("quit")) break;
                bw.write(readBuf + "\r\n");
                bw.flush();
            }
            commSocket.close();
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (listenSocket != null) {
                try {
                    listenSocket.close();
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }
    }
}
```
<!-- /code -->

**실행 결과 - 클라이언트** (입력: `Hello`, `This is James.`, `안녕하세요`, `Good bye`, `quit`)

```text
Connection successful
Input Message: Hello
RX Message: Hello
Input Message: This is James.
RX Message: This is James.
Input Message: 안녕하세요
RX Message: 안녕하세요
Input Message: Good bye
RX Message: Good bye
Input Message: quit
```

**실행 결과 - 서버**

```text
Listen: /127.0.0.1, 5000
Waiting for connection...
Comm: /127.0.0.1, 5000
Client: /127.0.0.1, 63014
Hello
This is James.
안녕하세요
Good bye
quit
```

- 입력은 `printf '...' |`로 넣었기 때문에 실제 화면에는 입력한 줄이 보이지 않는다. 키보드로 입력했을 때처럼 보이도록 입력을 함께 적었다.
- 클라이언트 포트(63014)는 운영체제가 정하므로 실행할 때마다 다르다(슬라이드 실행 예에서는 `Client: /127.0.0.1, 60835`).
- 클라이언트는 4단계로 동작한다: ① `new Socket(host, 5000)` ② `getInputStream()` · `getOutputStream()`으로 스트림 개설 ③ `write()` / `readLine()`으로 송수신 ④ `close()`.
- `keyInput.readLine()`은 줄바꿈 문자를 빼고 돌려준다. 서버의 `readLine()`이 한 줄의 끝을 알 수 있도록 `"\r\n"`을 다시 붙여 보낸다. 빼먹으면 서버의 `readLine()`이 줄 끝을 기다리며 멈춘다.
- `BufferedWriter`는 내부 버퍼가 찰 때까지 모아 두므로, `flush()`로 지금 바로 소켓 송신 버퍼에 복사하게 한다.
- 스레드가 없으므로 "입력 → 보내기 → 받기 → 출력"을 차례로 한다. 서버의 답이 오기 전에는 다음 입력을 받지 않는다.
- `"quit"`은 서버에도 보낸 뒤에 종료한다. 서버는 `"quit"`을 받으면 출력만 하고 되돌려 보내지 않고 끝난다.
- 서버는 `127.0.0.1`(루프백)에만 바인딩했으므로 같은 PC의 클라이언트만 접속할 수 있다. `Comm:`의 지역 포트가 대기 소켓의 포트(5000)와 같다는 점은 9주차(TCP 서버)에서 다룬다.
- 한글도 그대로 주고받는다. `InputStreamReader` · `OutputStreamWriter`는 문자 집합을 주지 않으면 기본 문자 집합(JDK 18부터 UTF-8)을 쓴다. 양쪽의 문자 집합이 다르면 한글이 깨진다.

**실행 결과 - 서버 없이 클라이언트만 실행**

```text
java.net.ConnectException: Connection refused: connect
```

> ⚠ **주의 (코드 수정):** 강의 코드의 `finally`는 `cliSocket.close()`를 바로 호출한다. 서버가 없어 `new Socket()`이 실패하면 `cliSocket`이 `null`이므로 `finally`에서 `NullPointerException`이 나서 프로그램이 비정상 종료한다. `if (cliSocket != null)`을 붙여 고쳤다.

---

[🏠 7주차 학습 가이드](../README.md)
