# 9주차 예제 코드 (TCP 서버 · UDP)

[🏠 9주차 학습 가이드](../README.md)

강의 자료 `5-TCP 서버`와 `6-UDP`의 예제 코드를 한 폴더에 모았다. 노트([9-1 TCP 서버](../9-1-tcp-server.md) · [9-2 UDP](../9-2-udp.md))로 개념을 먼저 익힌 뒤 실행해 본다.

- 모든 코드는 **JDK 25**, Windows 11에서 실행을 확인하였다.
- 두 강의 자료의 파일 이름은 겹치지 않는다(`EchoServer_TCP` · `EchoClient_TCP`는 TCP 서버 자료에만, `EchoServer_UDP` · `EchoClient_UDP`는 UDP 자료에만 있다). `EchoServer_TCP` · `EchoClient_TCP`는 7주차 코드와 내용이 같다.
- 서버 · 클라이언트 예제는 모두 포트 **5000**을 쓴다(TCP 예제는 TCP 5000, UDP 예제는 UDP 5000). 서버를 하나씩만 띄워서 실행한다.
- 입력은 `printf '...' |`로 넣어 실행했다. 실제 화면에는 입력한 줄이 보이지 않으므로, 키보드로 입력했을 때처럼 보이도록 실행 결과에 입력을 함께 적었다. 클라이언트 포트 번호는 운영체제가 정하므로 실행할 때마다 다르다.

| 파일 | 내용 |
|---|---|
| [MakeServerSocket_Example.java](#서버-소켓-만들기-makeserversocket_example) | `new ServerSocket(80)` (⚠ 80번을 이미 쓰고 있으면 `BindException`) |
| [EchoServer_TCP.java](#에코-서버-echoserver_tcp--echoclient_tcp) | 에코 서버: 클라이언트 **하나만** `accept()`한다. IP 주소 미제공(`0.0.0.0`) / 제공(`127.0.0.1`) |
| [EchoClient_TCP.java](#에코-서버-echoserver_tcp--echoclient_tcp) | 에코 클라이언트 (7주차와 같은 코드) |
| [EchoServerIterative_TCP.java](#반복-에코-서버-echoserveriterative_tcp) | 반복 서버: `while (true)`로 `accept()`를 반복, 클라이언트를 한 번에 하나씩 |
| [ChattingServer_TCP.java](#채팅-프로그램-chattingserver_tcp--chattingclient_tcp) · [ChattingClient_TCP.java](#채팅-프로그램-chattingserver_tcp--chattingclient_tcp) | 번갈아 한 줄씩 주고받는 채팅 (어느 쪽이든 `quit`이면 종료) |
| [CalculatorServer_TCP.java](#계산기-프로그램-calculatorserver_tcp--calculatorclient_tcp) · [CalculatorClient_TCP.java](#계산기-프로그램-calculatorserver_tcp--calculatorclient_tcp) | `StringTokenizer`로 `"10 + 3"`을 나눠 계산 (⚠ 0으로 나누면 서버가 죽는 버그 수정) |
| [EchoServer_UDP.java](#udp-에코-서버와-클라이언트-echoserver_udp--echoclient_udp) · [EchoClient_UDP.java](#udp-에코-서버와-클라이언트-echoserver_udp--echoclient_udp) | UDP 에코: `DatagramSocket(5000)` / `DatagramSocket()`, 송신용 · 수신용 `DatagramPacket` |
| [EchoClient_ConnectedUDP.java](#connected-udp-에코-클라이언트-echoclient_connectedudp) | `connect()` / `disconnect()` 전후의 원격 주소 |
| [StringBytesCheck.java](#문자-수와-바이트-수-stringbytescheck) | 💡 `length()`(문자 수)와 `getBytes().length`(바이트 수)의 차이 |

---

## 서버 소켓 만들기 (MakeServerSocket_Example)

`9-1 TCP 서버` · 📄 [`MakeServerSocket_Example.java`](MakeServerSocket_Example.java)

<!-- code: MakeServerSocket_Example.java -->
```java
import java.io.*;
import java.net.*;

public class MakeServerSocket_Example {
    public static void main(String args[]) {
        try {
            ServerSocket listenSocket = new ServerSocket(80);
            System.out.println("ServerSocket Object Created");
            listenSocket.close();
        } catch (IOException e) {               // 이미 쓰는 포트이면 BindException
            System.err.println(e);
        }
    }
}
```
<!-- /code -->

**실행 결과** (이 PC)

```text
java.net.BindException: Address already in use: bind
```

**실행 결과** (강의 자료의 실행 예)

```text
ServerSocket Object Created
```

- `new ServerSocket(80)`은 포트 번호만 주고 대기 소켓을 만든다. 내부에서 `socket()` → `bind()` → `listen()`까지 한다.
- 이 PC에서는 Windows의 HTTP 서비스(시스템 프로세스, PID 4)가 이미 80번 포트를 쓰고 있어서 `BindException`이 났다. **하나의 포트에는 대기 소켓 하나만** 바인딩할 수 있다. 80번을 쓰는 프로그램이 없는 컴퓨터에서는 강의 자료처럼 `ServerSocket Object Created`가 출력된다.
- 포트 번호를 비어 있는 번호로 바꾸면 성공한다. 같은 PC에서 포트 3333으로 바꿔 확인한 결과는 다음과 같다(`getInetAddress()` · `getLocalSocketAddress()`를 덧붙여 출력).

```text
ServerSocket Object Created: 0.0.0.0/0.0.0.0, 3333 / 0.0.0.0/0.0.0.0:3333
```

- IP 주소를 주지 않았으므로 와일드카드 주소 `0.0.0.0`(모든 인터페이스)에 바인딩된다.
- 💡 포트 번호에 0을 주면 운영체제가 빈 포트를 골라 준다(확인 결과 `port 0 -> 55811`, 실행할 때마다 다름).

## 에코 서버 (EchoServer_TCP · EchoClient_TCP)

`9-1 TCP 서버` · 📄 [`EchoServer_TCP.java`](EchoServer_TCP.java) · [`EchoClient_TCP.java`](EchoClient_TCP.java)

**실행 순서:** ① 터미널 1에서 `java EchoServer_TCP.java`를 **먼저** 실행한다. ② `Waiting for connection...`이 보이면 터미널 2에서 `java EchoClient_TCP.java`를 실행한다. ③ 클라이언트에서 `quit`을 입력하면 둘 다 끝난다.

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

**실행 결과 - 서버 (실행 #2: IP 주소 제공, 위 코드 그대로)**

```text
Listen: /127.0.0.1, 5000
Waiting for connection...
Comm: /127.0.0.1, 5000
Client: /127.0.0.1, 55045
Hello
This is James.
How are you?
Good bye
quit
```

**실행 결과 - 클라이언트**

```text
Connection successful
Input Message: Hello
RX Message: Hello
Input Message: This is James.
RX Message: This is James.
Input Message: How are you?
RX Message: How are you?
Input Message: Good bye
RX Message: Good bye
Input Message: quit
```

**실행 결과 - 서버 (실행 #1: IP 주소 미제공)** 주석을 바꿔 `new ServerSocket(5000)`으로 실행하였다(입력: `Hello`, `quit`).

```text
Listen: 0.0.0.0/0.0.0.0, 5000
Waiting for connection...
Comm: /127.0.0.1, 5000
Client: /127.0.0.1, 50118
Hello
quit
```

- **대기 소켓**(`listenSocket`)은 지역 주소만 있다. IP를 주지 않으면 `0.0.0.0`(모든 인터페이스, Multihomed Host), 주면 그 주소(`127.0.0.1`)에서만 접속을 받는다.
- **통신 소켓**(`commSocket`)의 지역 포트(`Comm: ..., 5000`)는 대기 소켓의 포트와 **같다**. 원격 IP · 포트(`Client:`)는 클라이언트의 접속 요청 패킷에서 채워진다.
- 실행 #1에서도 통신 소켓의 지역 IP는 `0.0.0.0`이 아니라 실제로 접속을 받은 주소(`127.0.0.1`)이다.
- `ServerSocket(5000, 50, ir)`의 50은 `queueLimit`(accept 큐 길이)이다.
- `"quit"`을 받으면 출력만 하고 되돌려 보내지 않는다. 통신 소켓을 닫은 뒤 `finally`에서 대기 소켓도 닫고 서버가 끝난다.

**실행 결과 - 클라이언트 두 개를 동시에 접속** (클라이언트 1이 대화하는 동안 클라이언트 2가 접속)

```text
(클라이언트 2)
Connection successful
Input Message: I am second.
Input Message: quit
java.net.SocketException: Connection reset
```

- ★ 이 서버는 `accept()`를 **한 번만** 호출한다. 그런데도 클라이언트 2의 `new Socket()`은 성공한다(`Connection successful`). 3-way 핸드셰이크는 운영체제가 끝내고 연결을 **accept 큐**에 넣어 두기 때문이다.
- 클라이언트 2가 보낸 `I am second.`는 서버 응용 프로그램이 읽지 않으므로 답이 오지 않는다. 클라이언트 1이 `quit`해서 서버가 대기 소켓을 닫자, accept 큐에 있던 클라이언트 2의 연결은 리셋(RST)되어 `Connection reset`이 났다. 그래서 여러 클라이언트를 받으려면 아래의 반복 서버(또는 12주차의 멀티스레드 서버)가 필요하다.

## 반복 에코 서버 (EchoServerIterative_TCP)

`9-1 TCP 서버` · 📄 [`EchoServerIterative_TCP.java`](EchoServerIterative_TCP.java)

**실행 순서:** 터미널 1에서 서버를 먼저 실행하고, 다른 터미널에서 `java EchoClient_TCP.java`를 여러 번 실행한다. 서버는 `Ctrl + C`로 끝낸다.

<!-- code: EchoServerIterative_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoServerIterative_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf;
        int cnt = 0;

        try {
            listenSocket = new ServerSocket(5000);             // 대기 소켓
            System.out.println("Waiting for connection...");

            while (true) {                                     // 클라이언트 하나가 끝나면 다음 클라이언트
                cnt++;
                commSocket = listenSocket.accept();            // 통신 소켓
                System.err.println();
                System.err.println("Client #" + cnt + ": Connection successful");
                System.out.println("Client #" + cnt + ": " + commSocket.getInetAddress() + ", " + commSocket.getPort());

                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {
                    System.out.println("RX: " + readBuf);
                    if (readBuf.equals("quit")) break;
                    bw.write(readBuf + "\r\n");
                    bw.flush();
                }
                commSocket.close();                            // 이 클라이언트와의 연결만 끊는다
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (listenSocket != null) {
                try {
                    listenSocket.close();                      // 서버를 끝낼 때 대기 소켓을 닫는다
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }
    }
}
```
<!-- /code -->

**실행 결과 - 서버** (클라이언트 4개를 차례로 접속. 클라이언트 3이 대화하는 도중에 클라이언트 4가 접속)

```text
Waiting for connection...

Client #1: Connection successful
Client #1: /127.0.0.1, 55838
RX: Hi. This is James.
RX: bye.
RX: quit

Client #2: Connection successful
Client #2: /127.0.0.1, 55839
RX: Hello. I am Kim.
RX: See you next time.
RX: quit

Client #3: Connection successful
Client #3: /127.0.0.1, 55840
RX: Hi. I am Hong.
RX: bye bye
RX: quit

Client #4: Connection successful
Client #4: /127.0.0.1, 55841
RX: Am I served?
RX: quit
```

**실행 결과 - 클라이언트 1**

```text
Connection successful
Input Message: Hi. This is James.
RX Message: Hi. This is James.
Input Message: bye.
RX Message: bye.
Input Message: quit
```

**실행 결과 - 클라이언트 4** (클라이언트 3이 `quit`할 때까지 약 2.5초 기다림)

```text
Connection successful
Input Message: Am I served?
RX Message: Am I served?
Input Message: quit
```

- 바깥 `while (true)`가 `accept()`를 반복하므로, 클라이언트 하나와의 대화가 끝나면(통신 소켓만 `close()`) 다음 클라이언트를 서비스한다. 대기 소켓은 닫지 않는다.
- `Client #N: Connection successful`은 `System.err`, 나머지는 `System.out`으로 출력한다(강의 자료 화면에서 테두리로 표시한 부분).
- ★ 클라이언트 4는 접속하자마자 `Connection successful`을 출력했지만, `RX Message`는 클라이언트 3이 끝난 뒤(약 2.5초 뒤)에야 받았다. 연결은 운영체제가 이미 맺어 accept 큐에 넣었고, 서버 응용이 `accept()`로 꺼내 줄 때까지 기다린 것이다. **반복 서버는 동시에 한 클라이언트만** 서비스한다.
- 서버의 `while (true)`는 끝나지 않으므로 `finally`의 `listenSocket.close()`는 예외가 날 때만 실행된다. 서버는 `Ctrl + C`로 끝낸다.

## 채팅 프로그램 (ChattingServer_TCP · ChattingClient_TCP)

`9-1 TCP 서버` · 📄 [`ChattingServer_TCP.java`](ChattingServer_TCP.java) · [`ChattingClient_TCP.java`](ChattingClient_TCP.java)

**실행 순서:** ① 터미널 1에서 `java ChattingServer_TCP.java`를 먼저 실행한다. ② 터미널 2에서 `java ChattingClient_TCP.java`를 실행한다. ③ **클라이언트가 먼저** 입력하고, 이후 서버 → 클라이언트 → 서버 … 순서로 번갈아 입력한다. 서버도 키보드 입력을 받는다.

<!-- code: ChattingServer_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class ChattingServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        int cnt = 0;

        try {
            listenSocket = new ServerSocket(5000);
            System.out.println("Waiting for connection...");
            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {                                     // 반복 서버
                cnt++;
                commSocket = listenSocket.accept();
                System.err.println();
                System.err.println("Client #" + cnt + ": Connection successful");
                System.out.println("Client #" + cnt + ": " + commSocket.getInetAddress() + ", " + commSocket.getPort());

                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {    // 1. 클라이언트의 말을 받고
                    System.out.println("Client: " + readBuf);
                    if (readBuf.equals("quit")) break;

                    System.out.print("Server: ");              // 2. 서버가 키보드로 답한다
                    writeBuf = keyInput.readLine();
                    bw.write(writeBuf + "\r\n");
                    bw.flush();
                    if (writeBuf.equals("quit")) break;
                }
                commSocket.close();
            }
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

<!-- code: ChattingClient_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class ChattingClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        String host = "localhost";

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Client: ");                  // 1. 클라이언트가 먼저 말하고
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");
                bw.flush();

                if (writeBuf.equals("quit")) break;

                readBuf = br.readLine();                       // 2. 서버의 답을 기다린다
                System.out.println("Server: " + readBuf);
                if (readBuf.equals("quit")) break;
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();      // 💡 연결에 실패하면 cliSocket이 null이다
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과 - 클라이언트 1** (클라이언트가 `quit`)

```text
Connection successful
Client: Hello. Server
Server: Hi Client
Client: How are you?
Server: Fine.
Client: quit
```

**실행 결과 - 클라이언트 2** (서버가 `quit`)

```text
Connection successful
Client: Are you there?
Server: quit
```

**실행 결과 - 서버**

```text
Waiting for connection...

Client #1: Connection successful
Client #1: /127.0.0.1, 52026
Client: Hello. Server
Server: Hi Client
Client: How are you?
Server: Fine.
Client: quit

Client #2: Connection successful
Client #2: /127.0.0.1, 52035
Client: Are you there?
Server: quit
```

- 문자열 전송 순서는 **클라이언트 → 서버 → 클라이언트 → 서버 → …** 로 고정이다. 양쪽 모두 상대의 말을 받기 전에는 입력할 수 없다(`readLine()`에서 기다린다). 동시에 자유롭게 말하려면 송신과 수신을 다른 스레드로 나눠야 한다(12주차).
- 클라이언트가 `quit`을 보내면 서버는 받아서 출력한 뒤 연결을 끊는다. 서버가 `quit`을 보내면 클라이언트는 `Server: quit`을 출력하고 끝난다.
- 반복 서버이므로 한 클라이언트가 끝나면 다음 클라이언트를 받는다(`Client #2`).

## 계산기 프로그램 (CalculatorServer_TCP · CalculatorClient_TCP)

`9-1 TCP 서버` · 📄 [`CalculatorServer_TCP.java`](CalculatorServer_TCP.java) · [`CalculatorClient_TCP.java`](CalculatorClient_TCP.java)

**실행 순서:** 터미널 1에서 서버를 먼저 실행하고, 터미널 2에서 클라이언트를 실행한다. 수식은 `숫자 연산자 숫자`처럼 **연산자 앞뒤에 공백**을 넣어 입력한다(예: `3 + 5`).

<!-- code: CalculatorServer_TCP.java -->
```java
import java.io.*;
import java.net.*;
import java.util.StringTokenizer;

public class CalculatorServer_TCP {
    public static String calculate(String equation) {
        StringTokenizer st = new StringTokenizer(equation);   // 구분자 기본값 = 공백
        if (st.countTokens() != 3) return "error";             // "10+3"처럼 공백이 없으면 토큰 1개

        String ret = "";
        int result = 0;

        try {                                                  // 💡 강의 코드에는 없는 try-catch (README 참고)
            int operand1 = Integer.parseInt(st.nextToken());
            String operation = st.nextToken();
            int operand2 = Integer.parseInt(st.nextToken());

            switch (operation) {
                case "+":
                    result = operand1 + operand2;
                    break;
                case "-":
                    result = operand1 - operand2;
                    break;
                case "*":
                    result = operand1 * operand2;
                    break;
                case "/":
                    result = operand1 / operand2;              // 정수 나눗셈 (10 / 3 → 3)
                    break;
                default:                                       // 💡 강의 코드에는 없음 (없으면 "0"을 보낸다)
                    return "error";
            }
        } catch (NumberFormatException | ArithmeticException e) {   // 숫자가 아님 · 0으로 나누기
            return "error";
        }
        ret = Integer.toString(result);
        return ret;
    }

    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        int cnt = 0;

        try {
            listenSocket = new ServerSocket(5000);
            System.out.println("Waiting for connection...");

            while (true) {                                     // 반복 서버
                cnt++;
                commSocket = listenSocket.accept();
                System.err.println();
                System.err.println("Client #" + cnt + ": Connection successful");
                System.out.println("Client #" + cnt + ": " + commSocket.getInetAddress() + ", " + commSocket.getPort());

                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {
                    if (readBuf.equals("quit")) break;

                    System.out.println("Equation: " + readBuf);

                    writeBuf = calculate(readBuf);
                    System.out.println("Answer: " + writeBuf);
                    bw.write(writeBuf + "\r\n");
                    bw.flush();
                }
                commSocket.close();
            }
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

<!-- code: CalculatorClient_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class CalculatorClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        String host = "localhost";

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Enter the equation: ");
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");
                bw.flush();

                if (writeBuf.equals("quit")) break;

                readBuf = br.readLine();
                System.out.println("Answer: " + readBuf);
                System.out.println();
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();      // 💡 연결에 실패하면 cliSocket이 null이다
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과 - 클라이언트**

```text
Connection successful
Enter the equation: 10+3
Answer: error

Enter the equation: 10 + 3
Answer: 13

Enter the equation: 10 - 3
Answer: 7

Enter the equation: 10 * 3
Answer: 30

Enter the equation: 10 / 3
Answer: 3

Enter the equation: 10 / 0
Answer: error

Enter the equation: a + 3
Answer: error

Enter the equation: 10 % 3
Answer: error

Enter the equation: quit
```

**실행 결과 - 서버**

```text
Waiting for connection...

Client #1: Connection successful
Client #1: /127.0.0.1, 53237
Equation: 10+3
Answer: error
Equation: 10 + 3
Answer: 13
Equation: 10 - 3
Answer: 7
Equation: 10 * 3
Answer: 30
Equation: 10 / 3
Answer: 3
Equation: 10 / 0
Answer: error
Equation: a + 3
Answer: error
Equation: 10 % 3
Answer: error
```

- `StringTokenizer`는 구분자를 주지 않으면 공백으로 나눈다. `"10 + 3"`은 토큰 3개(`10`, `+`, `3`)이고, `"10+3"`은 공백이 없어 토큰 1개이므로 `error`이다.
- `/`는 정수 나눗셈이다(`10 / 3` → `3`).
- 서버는 `"quit"`을 받으면 출력 없이 그 클라이언트와의 연결만 끊고 다음 클라이언트를 기다린다(반복 서버).

> ⚠ **주의 (코드 수정):** 강의 코드의 `calculate()`는 예외를 처리하지 않는다. `main()`은 `IOException`만 잡으므로, 다음 입력이 들어오면 **서버 전체가 죽는다**. 강의 코드(백업본)로 확인한 결과이다.
>
> ```text
> (클라이언트)
> Enter the equation: 10 % 3
> Answer: 0
>
> Enter the equation: 10 / 0
> java.net.SocketException: Connection reset
>
> (서버)
> Equation: 10 % 3
> Answer: 0
> Equation: 10 / 0
> Exception in thread "main" java.lang.ArithmeticException: / by zero
> 	at CalculatorServer_TCP.calculate(CalculatorServer_TCP.java:28)
> 	at CalculatorServer_TCP.main(CalculatorServer_TCP.java:68)
> ```
>
> - `10 / 0` → `ArithmeticException`, `a + 3` → `NumberFormatException`으로 서버 종료. 서버 하나가 죽으면 다른 클라이언트도 모두 서비스를 못 받는다.
> - 지원하지 않는 연산자(`10 % 3`)는 `switch`에 해당하는 `case`가 없어 `result`의 초기값 `0`을 답으로 보낸다.
>
> 그래서 `calculate()` 안에 `try-catch (NumberFormatException | ArithmeticException e)`와 `default: return "error";`를 넣었다. 또 강의 코드의 서버에는 쓰지 않는 키보드 입력 `keyInput`이 있어서 지웠다.

## UDP 에코 서버와 클라이언트 (EchoServer_UDP · EchoClient_UDP)

`9-2 UDP` · 📄 [`EchoServer_UDP.java`](EchoServer_UDP.java) · [`EchoClient_UDP.java`](EchoClient_UDP.java)

**실행 순서:** ① 터미널 1에서 `java EchoServer_UDP.java`를 **먼저** 실행한다. ② 터미널 2에서 `java EchoClient_UDP.java`를 실행한다. 클라이언트에서 `quit`을 입력하면 클라이언트만 끝난다. 서버는 `Ctrl + C`로 끝낸다.

<!-- code: EchoServer_UDP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoServer_UDP {
    private static final int MAX_LEN = 255;

    public static void main(String args[]) {
        DatagramSocket dsocket = null;
        DatagramPacket dp_tx = null, dp_rx = null;
        int port = 5000;

        try {
            dsocket = new DatagramSocket(port);                // 포트만 준다 → 서버 (socket() + bind())
            System.out.println("Server socket created.");
            System.out.println("Waiting for incoming data...");
            System.out.println("Local: " + dsocket.getLocalAddress().getHostAddress() + ", " + dsocket.getLocalPort());
            System.out.println("Remote: " + dsocket.getInetAddress() + ", " + dsocket.getPort());   // 원격 정보 없음

            byte[] buffer = new byte[MAX_LEN];
            dp_rx = new DatagramPacket(buffer, buffer.length);  // 수신용: 버퍼와 길이만

            while (true) {                                     // 소켓 하나로 모든 클라이언트를 처리
                dsocket.receive(dp_rx);                        // 데이터그램이 올 때까지 기다림
                byte[] data = dp_rx.getData();
                String msg = new String(data, 0, dp_rx.getLength());   // 받은 길이만큼만 문자열로
                System.out.println("[IP: " + dp_rx.getAddress().getHostAddress() + ", Port: " + dp_rx.getPort() + "] " + msg);

                // 송신용: 데이터 + 상대 IP + 상대 포트 (받은 패킷에 들어 있던 송신자 정보)
                dp_tx = new DatagramPacket(msg.getBytes(), msg.getBytes().length, dp_rx.getAddress(), dp_rx.getPort());
                dsocket.send(dp_tx);
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (dsocket != null) dsocket.close();
        }
    }
}
```
<!-- /code -->

<!-- code: EchoClient_UDP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoClient_UDP {
    private static final int MAX_LEN = 255;

    public static void main(String args[]) {
        String host = "localhost";
        int port = 5000;
        InetAddress ia = null;
        DatagramSocket dsocket = null;
        DatagramPacket dp_tx = null, dp_rx = null;
        BufferedReader br;
        String buf_tx = null, buf_rx = null;

        try {
            dsocket = new DatagramSocket();                    // 포트를 주지 않는다 → 클라이언트 (운영체제가 임의 포트)
            br = new BufferedReader(new InputStreamReader(System.in));
            ia = InetAddress.getByName(host);

            while (true) {
                System.out.print("Enter Message: ");
                buf_tx = br.readLine();
                if (buf_tx.equals("quit")) break;              // TCP와 달리 "quit"을 서버로 보내지 않는다

                byte[] buf = buf_tx.getBytes();                // 문자열 → 바이트 배열 (길이는 바이트 수)
                dp_tx = new DatagramPacket(buf, buf.length, ia, port);   // 송신용: 데이터 + 서버 IP + 서버 포트
                dsocket.send(dp_tx);

                byte[] buffer = new byte[MAX_LEN];
                dp_rx = new DatagramPacket(buffer, buffer.length);       // 수신용: 버퍼만
                dsocket.receive(dp_rx);

                byte[] data = dp_rx.getData();
                buf_rx = new String(data, 0, dp_rx.getLength());

                System.out.println("[IP: " + dp_rx.getAddress().getHostAddress() + ", Port: " + dp_rx.getPort() + "] " + buf_rx);
                System.out.println();
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (dsocket != null) dsocket.close();
        }
    }
}
```
<!-- /code -->

**실행 결과 - 클라이언트**

```text
Enter Message: Hello
[IP: 127.0.0.1, Port: 5000] Hello

Enter Message: This is James.
[IP: 127.0.0.1, Port: 5000] This is James.

Enter Message: Hi
[IP: 127.0.0.1, Port: 5000] Hi

Enter Message: 안녕하세요
[IP: 127.0.0.1, Port: 5000] 안녕하세요

Enter Message: quit
```

**실행 결과 - 서버** (위 클라이언트 다음에 아래 Connected UDP 클라이언트가 이어서 접속)

```text
Server socket created.
Waiting for incoming data...
Local: 0:0:0:0:0:0:0:0, 5000
Remote: null, -1
[IP: 127.0.0.1, Port: 57170] Hello
[IP: 127.0.0.1, Port: 57170] This is James.
[IP: 127.0.0.1, Port: 57170] Hi
[IP: 127.0.0.1, Port: 57170] 안녕하세요
[IP: 127.0.0.1, Port: 57171] Hello.
[IP: 127.0.0.1, Port: 57171] This is James.
```

- 서버는 `DatagramSocket(5000)`으로 포트만 주고, 클라이언트는 `DatagramSocket()`으로 포트를 주지 않는다(운영체제가 57170 같은 임의 포트를 고른다). 이것이 UDP에서 서버와 클라이언트의 차이이다.
- `Local: 0:0:0:0:0:0:0:0`은 IPv6 표기의 와일드카드 주소(= IPv4의 `0.0.0.0`)이다. 이 PC의 자바는 IPv4 · IPv6를 함께 받는 소켓을 만들기 때문이다(강의 자료 실행 예도 같다).
- `Remote: null, -1`: UDP 소켓 구조체에는 원격 IP · 포트가 저장되지 않는다.
- 서버는 **소켓 하나**로 두 클라이언트(57170, 57171)를 모두 처리했다. 누가 보냈는지는 받은 패킷의 `getAddress()` · `getPort()`로 알고, 그 주소로 답을 보낸다.
- 클라이언트는 `"quit"`을 서버로 보내지 않고 바로 끝난다. 연결이 없으므로 서버에 알릴 필요도 없고, 서버는 계속 다음 데이터그램을 기다린다.
- 수신용 패킷 `dp_rx`를 반복해서 재사용해도, `Hi`(2바이트)를 받은 다음 `안녕하세요`(15바이트)가 잘리지 않고 그대로 왔다. `receive()`는 매번 버퍼 전체 길이(`MAX_LEN` = 255바이트)까지 받고, `getLength()`가 이번에 받은 길이를 알려 준다. 그래서 `new String(data, 0, dp_rx.getLength())`처럼 받은 길이만큼만 문자열로 바꾼다.
- `MAX_LEN`(255)보다 긴 데이터그램은 버퍼 크기에서 **잘린다**(UDP는 남은 부분을 다음 `receive()`로 넘겨주지 않는다).

> 💡 **참고:** 서버를 띄우지 않고 `EchoClient_UDP`만 실행하면, 연결 과정이 없으므로 `send()`는 아무 오류 없이 리턴하고 `receive()`에서 **영원히 기다린다**(TCP처럼 `Connection refused`가 나지 않는다). 확인용 코드로 `setSoTimeout(2000)`을 걸어 보면 `java.net.SocketTimeoutException: Receive timed out`이 났다.

## Connected UDP 에코 클라이언트 (EchoClient_ConnectedUDP)

`9-2 UDP` · 📄 [`EchoClient_ConnectedUDP.java`](EchoClient_ConnectedUDP.java)

**실행 순서:** 터미널 1에서 `java EchoServer_UDP.java`를 **먼저** 실행한 뒤, 터미널 2에서 `java EchoClient_ConnectedUDP.java`를 실행한다.

<!-- code: EchoClient_ConnectedUDP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoClient_ConnectedUDP {
    private static final int MAX_LEN = 255;

    public static void main(String args[]) {
        String host = "localhost";
        int port = 5000;
        InetAddress ia = null;
        DatagramSocket dsocket = null;
        DatagramPacket dp_tx = null, dp_rx = null;
        BufferedReader br;
        String buf_tx = null, buf_rx = null;

        try {
            dsocket = new DatagramSocket();                    // unconnected 소켓
            br = new BufferedReader(new InputStreamReader(System.in));

            System.out.print("Before connect() ==> ");
            System.out.println("Socket Remote: " + dsocket.getInetAddress() + ", " + dsocket.getPort());
            System.out.println();

            ia = InetAddress.getByName(host);
            dsocket.connect(ia, port);                         // connected 소켓 (TCP 연결 과정은 없다)

            System.out.print("After connect() ==> ");
            System.out.println("Socket Remote: " + dsocket.getInetAddress() + ", " + dsocket.getPort());
            System.out.println();

            while (true) {
                System.out.print("Enter Message: ");
                buf_tx = br.readLine();
                if (buf_tx.equals("quit")) break;

                byte[] buf = buf_tx.getBytes();
                dp_tx = new DatagramPacket(buf, buf.length);   // 목적지를 넣지 않는다 (소켓에 저장되어 있음)
                dsocket.send(dp_tx);

                byte[] buffer = new byte[MAX_LEN];
                dp_rx = new DatagramPacket(buffer, buffer.length);
                dsocket.receive(dp_rx);

                byte[] data = dp_rx.getData();
                buf_rx = new String(data, 0, dp_rx.getLength());

                System.out.println("[IP: " + dp_rx.getAddress().getHostAddress() + ", Port: " + dp_rx.getPort() + "] " + buf_rx);
                System.out.println();
            }
            dsocket.disconnect();                              // 소켓에 저장한 원격 IP · 포트를 지운다

            System.out.println();
            System.out.print("After disconnect() ==> ");
            System.out.println("Socket Remote: " + dsocket.getInetAddress() + ", " + dsocket.getPort());
            System.out.println();
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (dsocket != null) dsocket.close();
        }
    }
}
```
<!-- /code -->

**실행 결과 - 클라이언트** (서버 화면은 위 UDP 에코 서버 결과의 57171번 두 줄)

```text
Before connect() ==> Socket Remote: null, -1

After connect() ==> Socket Remote: localhost/127.0.0.1, 5000

Enter Message: Hello.
[IP: 127.0.0.1, Port: 5000] Hello.

Enter Message: This is James.
[IP: 127.0.0.1, Port: 5000] This is James.

Enter Message: quit

After disconnect() ==> Socket Remote: null, -1

```

- `connect()` 전에는 소켓에 원격 정보가 없고(`null, -1`), `connect()` 뒤에는 원격 IP · 포트가 저장되며, `disconnect()`로 다시 지워진다.
- 송신용 패킷을 `new DatagramPacket(buf, buf.length)`처럼 **목적지 없이** 만든다. 목적지는 소켓에 저장되어 있다.
- 서버 코드는 바꿀 필요가 없다. 서버 입장에서는 unconnected 클라이언트와 똑같이 보인다.

> 💡 **참고:** 확인용 코드로 다음 두 가지를 이 PC(Windows)에서 확인하였다.
>
> | 실험 | 결과 |
> |---|---|
> | 서버가 없는 포트(5998)로 `connect()` | 예외 없음. 연결 과정이 없으므로 잘못된 주소도 그대로 저장된다. 이어서 `send()`도 정상 리턴했고, `receive()`에서 `java.net.PortUnreachableException`이 났다(상대 호스트가 ICMP로 "포트에 도달할 수 없음"을 알려 준 경우이며, 운영체제 · 상황에 따라 예외 없이 기다리기만 할 수도 있다). |
> | connected 소켓으로 **다른 주소**를 넣은 패킷 `send()` | `java.lang.IllegalArgumentException: Connected and packet address differ` |

## 문자 수와 바이트 수 (StringBytesCheck)

`9-2 UDP` · 📄 [`StringBytesCheck.java`](StringBytesCheck.java) · 💡 강의 자료에는 없는 확인용 코드이다.

<!-- code: StringBytesCheck.java -->
```java
import java.nio.charset.StandardCharsets;

public class StringBytesCheck {
    public static void main(String[] args) {
        String[] samples = {"abcd", "안녕", "Hi 안녕"};
        for (String s : samples) {
            System.out.println("\"" + s + "\"  length() = " + s.length()
                    + ", getBytes() = " + s.getBytes().length                              // 기본 문자 집합 (JDK 18부터 UTF-8)
                    + ", UTF-16 = " + s.getBytes(StandardCharsets.UTF_16BE).length);       // char 하나 = 2바이트
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
"abcd"  length() = 4, getBytes() = 4, UTF-16 = 8
"안녕"  length() = 2, getBytes() = 6, UTF-16 = 4
"Hi 안녕"  length() = 5, getBytes() = 9, UTF-16 = 10
```

- `DatagramPacket`의 길이에는 `buf_tx.length()`(문자 수)가 아니라 `buf.length`(= `getBytes()`로 바꾼 **바이트 수**)를 넣어야 한다. 한글이 들어가면 둘이 다르다.
- UTF-8(JDK 18부터 `getBytes()`의 기본값)에서 영어 · 숫자 · 공백은 **1바이트**, 한글은 **3바이트**이다.
- 자바의 `char`는 2바이트(UTF-16)이므로 UTF-16으로 바꾸면 문자 수 × 2가 된다(한글 · 영어 모두 2바이트).

> ⚠ **주의:** 수업 필기의 "`abcd`를 `getBytes()` 하면 8", "UTF에서 한글 3바이트, 영어 2바이트"는 맞지 않다. 위 실행 결과처럼 `"abcd".getBytes()`는 **4바이트**(UTF-8에서 영어 1바이트)이다. 8바이트가 되는 것은 UTF-16으로 인코딩할 때이다.

---

[🏠 9주차 학습 가이드](../README.md)
