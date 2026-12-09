# 10주차 예제 코드

[🏠 10주차 학습 가이드](../README.md)

강의 자료 `7-프로그램 구현 개선`과 `8-소켓 옵션`의 예제를 한 폴더에 모아 실행할 수 있게 정리하였다. 노트로 개념을 먼저 익힌 뒤, 여기서 서버와 클라이언트를 직접 띄워 결과를 확인한다.

| 파일 | 내용 |
|---|---|
| [ByteStreamServer_TCP.java](#tcp-데이터-경계-예제) · [ByteStreamClient_TCP.java](#tcp-데이터-경계-예제) | `write()` 3번 → `readLine()` 1번. TCP에는 데이터 경계가 없다 |
| [ByteStreamTLVServer_TCP.java](#tlv-형식-프로그램-예제) · [ByteStreamTLVClient_TCP.java](#tlv-형식-프로그램-예제) | TLV(Type, Length, Value) 형식, `readFully()`로 Length만큼 받기 |
| [DataBoundaryServer_UDP.java](#udp-데이터-경계-예제) · [DataBoundaryClient_UDP.java](#udp-데이터-경계-예제) | `send()` 1번 = `receive()` 1번. UDP에는 데이터 경계가 있다 |
| [EchoServerClose_TCP.java](#강제적인-종료-예제) · [EchoClientClose_TCP.java](#강제적인-종료-예제) | `close()`로 끝내면 서버의 "Good bye"를 받지 못한다 |
| [EchoClientHalfClose_TCP.java](#일반적인-종료-예제-half-close) | `shutdownOutput()` 후 `null`까지 읽으면 "Good bye"를 받는다 |
| [LoginMessage.java](#자바-직렬화를-이용한-로그인-프로그램) · [LoginServer_TCP.java](#자바-직렬화를-이용한-로그인-프로그램) · [LoginClient_TCP.java](#자바-직렬화를-이용한-로그인-프로그램) | `Serializable` 객체를 `ObjectOutputStream`/`ObjectInputStream`으로 주고받는 로그인 |
| [Packet.java](#패킷-직렬화를-이용한-로그인-프로그램) · [Message.java](#패킷-직렬화를-이용한-로그인-프로그램) · [LoginPacketServer_TCP.java](#패킷-직렬화를-이용한-로그인-프로그램) · [LoginPacketClient_TCP.java](#패킷-직렬화를-이용한-로그인-프로그램) | 직접 정의한 바이트 패킷(헤더 9바이트 + 바디)으로 하는 로그인 |
| [TCPOptionClient.java](#소켓-옵션-클라이언트) | `connect()` 전에 SO_REUSEADDR · TCP_NODELAY 설정 |
| [TCPOptionServer.java](#소켓-옵션-서버) | `bind()` 전에 SO_TIMEOUT · SO_REUSEADDR 설정, 1000바이트 에코 |

## 실행 방법

이 폴더(`code/`)에서 실행한다. 서버 · 클라이언트 예제는 **터미널 두 개**를 열어 **서버를 먼저** 실행하고, 다른 터미널에서 클라이언트를 실행한다.

**(1) 혼자 실행되는 파일** (ByteStream*, ByteStreamTLV*, DataBoundary*, Echo*, TCPOption*)

```text
java ByteStreamServer_TCP.java        (터미널 1)
java ByteStreamClient_TCP.java        (터미널 2)
```

**(2) 다른 파일의 클래스를 쓰는 파일** (로그인 예제)

| 실행할 파일 | 함께 있어야 하는 파일 |
|---|---|
| `LoginServer_TCP`, `LoginClient_TCP` | `LoginMessage.java` |
| `LoginPacketServer_TCP`, `LoginPacketClient_TCP` | `Message.java`, `Packet.java` |

JDK 버전에 따라 실행 방법이 다르다.

- **JDK 22 이상**: `java LoginServer_TCP.java`처럼 그대로 실행된다. 소스 파일 실행기가 같은 폴더의 `LoginMessage.java`를 찾아 함께 컴파일한다(JDK 25에서 확인).
- **JDK 21 이하**: 소스 파일 실행기가 파일 하나만 컴파일하므로 `LoginMessage`를 찾지 못해 `cannot find symbol` 오류가 난다. 먼저 폴더 전체를 컴파일한 뒤 클래스 이름으로 실행한다.

```text
javac -encoding UTF-8 *.java          (한 번만)
java LoginServer_TCP                  (터미널 1)
java LoginClient_TCP                  (터미널 2)
```

> ⚠ **주의:** `TCPOption*`을 뺀 모든 예제가 **5000번 포트**를 쓴다(TCP와 UDP 모두). 서버는 한 번에 하나만 띄운다. 이전 서버가 아직 살아 있으면 `java.net.BindException: Address already in use`가 나므로 Ctrl+C로 먼저 끈다. `EchoServerClose_TCP`, `LoginServer_TCP`, `LoginPacketServer_TCP`, `DataBoundaryServer_UDP`는 끝나지 않고 다음 클라이언트를 기다리므로 Ctrl+C로 끝낸다.

💡 **참고:** 한글을 입력 · 출력할 때 깨지면 `java -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 X.java`로 실행한다.

💡 **참고:** 아래 실행 결과는 실제로 localhost에서 서버와 클라이언트를 띄워 얻은 출력이다. 클라이언트 화면의 `Input Message: Hello` 같은 줄에서 프롬프트 뒤의 글자는 키보드로 입력한 내용이다.

### 강의 코드에서 바꾼 점

- 들여쓰기를 4칸으로 맞추고, 쓰지 않는 변수(`InputStream is` 등의 중복 선언, `LoginPacketClient_TCP`의 쓰지 않는 `LoginMessage loginData`)를 정리하였다. `LoginPacketClient_TCP`는 이제 `LoginMessage.java` 없이도 컴파일된다.
- 클라이언트의 `finally`에서 `cliSocket.close()`를 `if (cliSocket != null)`로 감쌌다. 강의 코드는 서버가 없어 접속에 실패하면 "Connection refused" 뒤에 `NullPointerException`이 한 번 더 난다.
- 키보드 입력이 끝났을 때(`readLine()`이 `null`) 반복문을 빠져나오게 하였다. 강의 코드는 `null.equals("quit")`에서 `NullPointerException`이 난다.
- 그 밖에 파일별로 바꾼 점은 각 절에 적었다.

---

## TCP 데이터 경계 예제

`10-1 데이터 경계` · 📄 [`ByteStreamServer_TCP.java`](ByteStreamServer_TCP.java) · 📄 [`ByteStreamClient_TCP.java`](ByteStreamClient_TCP.java)

클라이언트는 입력한 문자열을 `write()` **세 번**(문자열, 같은 문자열, `\r\n`)으로 나누어 보내고, 서버는 `readLine()` **한 번**으로 받는다.

<!-- code: ByteStreamClient_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class ByteStreamClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        BufferedReader keyInput;
        BufferedWriter bw;
        String writeBuf = null;
        String host = "localhost";

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            OutputStream os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();
                if (writeBuf == null) break;        // 💡 입력이 끝나면(EOF) 종료

                bw.write(writeBuf);                 // ① 입력받은 문자열 전송
                bw.write(writeBuf);                 // ② 입력받은 문자열 한 번 더 전송
                bw.write("\r\n");                   // ③ 개행 문자 전송
                bw.flush();

                if (writeBuf.equals("quit")) break;
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

<!-- code: ByteStreamServer_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class ByteStreamServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        BufferedReader br;
        String readBuf;

        try {
            listenSocket = new ServerSocket(5000);
            commSocket = listenSocket.accept();

            InputStream is = commSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            while ((readBuf = br.readLine()) != null) {   // "\r\n" 이 나올 때까지 한 줄을 읽는다
                System.out.println(readBuf);
                if (readBuf.equals("quit")) break;        // 💡 "quitquit" 이 오므로 실제로는 맞지 않는다 (README)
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

**실행 결과** (터미널 1: `java ByteStreamServer_TCP.java` → 터미널 2: `java ByteStreamClient_TCP.java`)

클라이언트

```text
Connection successful
Input Message: Hello
Input Message: This is James.
Input Message: bye
Input Message: quit
```

서버

```text
HelloHello
This is James.This is James.
byebye
quitquit
```

- 클라이언트는 `write()`를 세 번 호출했지만 서버의 `readLine()`은 개행 문자까지를 **한 번에** 읽어 `HelloHello`를 출력한다. 송신 단위와 수신 단위가 다르다. TCP는 바이트 스트림이므로 `write()` 호출의 경계가 수신 측에 전달되지 않는다.
- `BufferedWriter`가 세 번의 `write()`를 모았다가 `flush()` 때 한 번에 보내기도 하지만, 따로따로 `flush()`해도 수신 측이 몇 번에 나누어 받을지는 보장되지 않는다. 데이터 경계는 응용이 정해야 한다(여기서는 `\r\n`이 경계).
- ⚠ 서버의 `if (readBuf.equals("quit")) break;`는 실제로는 맞지 않는다. 클라이언트가 "quit"을 두 번 붙여 `quitquit`을 보내기 때문이다. 서버는 클라이언트가 `close()`하여 `readLine()`이 `null`을 반환할 때 끝난다.
- 강의 자료의 서버 실행 화면에는 `Listen: ...`, `Waiting for connection...`, `Comm: ...` 같은 줄이 있지만, 제공된 코드에는 그 출력문이 없다.

## TLV 형식 프로그램 예제

`10-1 데이터 경계` · 📄 [`ByteStreamTLVServer_TCP.java`](ByteStreamTLVServer_TCP.java) · 📄 [`ByteStreamTLVClient_TCP.java`](ByteStreamTLVClient_TCP.java)

클라이언트는 Type(`'S'`), Length(바이트 수), Value(문자열 바이트)를 차례로 보낸다. 서버는 고정 길이 헤더를 먼저 읽고, Length만큼 Value를 읽는다.

<!-- code: ByteStreamTLVClient_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class ByteStreamTLVClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        BufferedReader keyInput;
        DataOutputStream dos;
        String writeBuf = null;
        String host = "localhost";
        char type = '\0';
        byte[] data = null;

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            OutputStream os = cliSocket.getOutputStream();
            dos = new DataOutputStream(os);

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();
                if (writeBuf == null) break;        // 💡 입력이 끝나면(EOF) 종료

                type = 'S';                         // S: 문자열(String)
                data = writeBuf.getBytes();

                dos.writeChar(type);                // Type   (⚠ writeChar 는 2바이트)
                dos.writeInt(data.length);          // Length (4바이트)
                dos.write(data);                    // Value  (Length 바이트)
                dos.flush();

                if (writeBuf.equals("quit")) break;
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

<!-- code: ByteStreamTLVServer_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class ByteStreamTLVServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        DataInputStream dis;
        String readBuf;
        char type = '\0';
        int length = 0;
        byte[] data = null;

        try {
            listenSocket = new ServerSocket(5000);
            System.out.println("Server socket created.");

            commSocket = listenSocket.accept();
            System.out.println("Client connected.");

            InputStream is = commSocket.getInputStream();
            dis = new DataInputStream(is);

            while (true) {
                // 1차 수신: 고정 길이 헤더
                type = dis.readChar();
                length = dis.readInt();
                System.out.println("Type: " + type + ", Length: " + length);

                // 2차 수신: Length 만큼 데이터
                data = new byte[length];            // 강의 코드는 length > 0 일 때만 만든다 (README)
                dis.readFully(data, 0, length);     // = dis.readFully(data);

                readBuf = new String(data);
                System.out.println(readBuf);
                System.out.println();
                if (readBuf.equals("quit")) break;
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

**실행 결과** (터미널 1: `java -Dstdout.encoding=UTF-8 ByteStreamTLVServer_TCP.java` → 터미널 2: `java -Dstdin.encoding=UTF-8 ByteStreamTLVClient_TCP.java`)

클라이언트

```text
Connection successful
Input Message: Hello
Input Message: This is james.
Input Message: Good bye
Input Message: 안녕
Input Message: quit
```

서버

```text
Server socket created.
Client connected.
Type: S, Length: 5
Hello

Type: S, Length: 14
This is james.

Type: S, Length: 8
Good bye

Type: S, Length: 6
안녕

Type: S, Length: 4
quit
```

- 서버는 ① `readChar()` + `readInt()`로 헤더를 받고 ② `readFully(data, 0, length)`로 정확히 Length 바이트를 받는다. `readFully()`는 그만큼 다 받을 때까지 `read()`를 반복하므로, 데이터가 여러 조각으로 도착해도 메시지 하나를 정확히 잘라 낸다.
- "안녕"은 2글자이지만 UTF-8로 **6바이트**이므로 `Length: 6`이다. Length는 문자 수가 아니라 바이트 수이다.
- 이번에는 "quit"을 한 번만 보내므로 서버의 `equals("quit")`가 맞아 서버도 스스로 끝난다.
- ⚠ 강의 자료의 TLV 표에는 Type이 1바이트로 되어 있지만 `writeChar()`/`readChar()`는 **2바이트**를 쓰고 읽는다. 이 예제의 헤더는 2 + 4 = 6바이트이다.
- 바꾼 점: 강의 코드는 `if (type == 'S' && length > 0)`일 때만 `data`를 새로 만든다. 그래서 빈 줄(Length 0)을 보내면 첫 메시지에서는 `new String(null)`로 `NullPointerException`이 나고, 그 뒤에는 **이전 메시지가 다시 출력**된다. 항상 `new byte[length]`를 만들도록 바꾸었다(길이 0이면 빈 문자열).

## UDP 데이터 경계 예제

`10-1 데이터 경계` · 📄 [`DataBoundaryServer_UDP.java`](DataBoundaryServer_UDP.java) · 📄 [`DataBoundaryClient_UDP.java`](DataBoundaryClient_UDP.java)

<!-- code: DataBoundaryClient_UDP.java -->
```java
import java.io.*;
import java.net.*;

public class DataBoundaryClient_UDP {
    public static void main(String args[]) {
        String host = "localhost";
        int port = 5000;
        DatagramSocket dsocket = null;
        BufferedReader br;
        String buf_tx = null;
        int count = 0;

        try {
            dsocket = new DatagramSocket();
            br = new BufferedReader(new InputStreamReader(System.in));
            InetAddress ia = InetAddress.getByName(host);

            while (true) {
                count++;
                System.out.print("Enter Message(#" + count + "): ");
                buf_tx = br.readLine();
                if (buf_tx == null || buf_tx.equals("quit")) break;

                byte[] buf = buf_tx.getBytes();
                DatagramPacket dp_tx = new DatagramPacket(buf, buf.length, ia, port);
                dsocket.send(dp_tx);                // send() 한 번 = 데이터그램 하나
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

<!-- code: DataBoundaryServer_UDP.java -->
```java
import java.io.*;
import java.net.*;

public class DataBoundaryServer_UDP {
    private static final int MAX_LEN = 255;

    public static void main(String args[]) {
        DatagramSocket dsocket = null;
        int port = 5000;
        int count = 0;

        try {
            dsocket = new DatagramSocket(port);
            System.out.println("Server socket created.");
            System.out.println("Waiting for incoming data...");

            byte[] buffer = new byte[MAX_LEN];
            DatagramPacket dp_rx = new DatagramPacket(buffer, buffer.length);

            while (true) {                          // 💡 종료 조건이 없다: Ctrl+C 로 끝낸다
                count++;
                dsocket.receive(dp_rx);             // receive() 한 번 = 데이터그램 하나
                byte[] data = dp_rx.getData();
                String msg = new String(data, 0, dp_rx.getLength());
                System.out.println("RX message(#" + count + "): " + msg);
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

**실행 결과** (터미널 1: `java DataBoundaryServer_UDP.java` → 터미널 2: `java DataBoundaryClient_UDP.java`)

클라이언트

```text
Enter Message(#1): Hello
Enter Message(#2): This is James.
Enter Message(#3): How are you?
Enter Message(#4): Good bye
Enter Message(#5): quit
```

서버 (클라이언트가 끝난 뒤에도 계속 기다리므로 Ctrl+C로 종료)

```text
Server socket created.
Waiting for incoming data...
RX message(#1): Hello
RX message(#2): This is James.
RX message(#3): How are you?
RX message(#4): Good bye
```

- `send()` 한 번에 보낸 데이터그램 하나가 `receive()` 한 번에 그대로 나온다. UDP는 데이터 경계를 유지한다.
- `dp_rx.getLength()`는 **이번에 받은** 데이터그램의 길이이다. 배열 전체(`buffer.length` = 255)가 아니라 이 길이만큼만 문자열로 바꿔야 이전 데이터의 찌꺼기가 섞이지 않는다.
- 같은 `DatagramPacket`을 계속 재사용해도, 짧은 메시지(`Hello`, 5바이트) 다음에 긴 메시지(`This is James.`, 14바이트)가 잘리지 않고 들어온다(JDK 25에서 확인).
- ⚠ 수신 배열이 255바이트이므로 255바이트보다 긴 데이터그램은 **앞 255바이트만 남고 나머지는 버려진다**.
- 클라이언트는 `quit`을 서버에 보내지 않고 혼자 끝난다. UDP는 연결이 없으므로 서버는 클라이언트가 끝난 것을 알 수 없다.

## 강제적인 종료 예제

`10-2 TCP 소켓 종료` · 📄 [`EchoServerClose_TCP.java`](EchoServerClose_TCP.java) · 📄 [`EchoClientClose_TCP.java`](EchoClientClose_TCP.java)

서버는 받은 줄을 그대로 돌려주다가, `readLine()`이 `null`(클라이언트가 출력을 닫음)이 되거나 `quit`을 받으면 **"Good bye"를 보낸 뒤** `close()`한다. 다음 일반적인 종료 예제에서도 같은 서버를 쓴다.

<!-- code: EchoServerClose_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoServerClose_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf;

        try {
            listenSocket = new ServerSocket(5000);
            System.out.println("Waiting for connection...");

            while (true) {                          // 클라이언트를 하나씩 계속 받는다 (Ctrl+C 로 종료)
                commSocket = listenSocket.accept();

                InputStream is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                OutputStream os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {   // null(EOF) = 상대가 출력 스트림을 닫음
                    System.out.println("RX: " + readBuf);
                    if (readBuf.equals("quit")) break;
                    bw.write(readBuf + "\r\n");               // 받은 문자열을 그대로 돌려준다
                    bw.flush();
                }

                bw.write("Good bye\r\n");           // 더 보낼 데이터
                bw.flush();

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

<!-- code: EchoClientClose_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoClientClose_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        String host = "localhost";

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            InputStream is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            OutputStream os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();

                if (writeBuf == null || writeBuf.equals("quit")) break;   // ⚠ quit 은 서버에 보내지 않는다

                bw.write(writeBuf + "\r\n");
                bw.flush();

                if ((readBuf = br.readLine()) != null) {
                    System.out.println("RX Message: " + readBuf);
                }
            }

            System.out.println("Socket closing");
            cliSocket.close();                      // 입력 · 출력 스트림 모두 종료 → "Good bye" 를 읽을 수 없다
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (터미널 1: `java EchoServerClose_TCP.java` → 터미널 2: `java EchoClientClose_TCP.java`)

클라이언트

```text
Connection successful
Input Message: Hello
RX Message: Hello
Input Message: This is James.
RX Message: This is James.
Input Message: quit
Socket closing
```

서버

```text
Waiting for connection...
RX: Hello
RX: This is James.
```

- 클라이언트는 `quit`을 입력하면 서버에 보내지 않고 바로 `close()`한다. 입력 · 출력 스트림이 모두 닫히므로 서버가 그 뒤에 보낸 **"Good bye"를 읽을 수 없다**. "Good bye"는 클라이언트 TCP까지는 도착하지만 응용이 `read()`할 수 없다.
- 서버 화면에 `RX: quit`이 없는 것에 주의한다. 서버는 `quit`이 아니라 `readLine()`의 `null`(클라이언트의 FIN)을 보고 반복문을 끝낸다.
- 💡 이미 닫힌 소켓에 데이터가 도착하면 클라이언트 TCP는 RST로 응답한다. 서버가 그 뒤에 또 `write()`했다면 `SocketException`(Connection reset 등)이 났을 것이다. 이 예제는 "Good bye" 한 번만 보내고 바로 `close()`하므로 서버에 예외가 찍히지 않았다.

## 일반적인 종료 예제 (Half-Close)

`10-2 TCP 소켓 종료` · 📄 [`EchoClientHalfClose_TCP.java`](EchoClientHalfClose_TCP.java) (서버는 위의 [`EchoServerClose_TCP.java`](EchoServerClose_TCP.java))

<!-- code: EchoClientHalfClose_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class EchoClientHalfClose_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        String host = "localhost";

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            InputStream is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            OutputStream os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();

                if (writeBuf == null || writeBuf.equals("quit")) break;

                bw.write(writeBuf + "\r\n");
                bw.flush();

                if ((readBuf = br.readLine()) != null) {
                    System.out.println("RX Message: " + readBuf);
                }
            }

            cliSocket.shutdownOutput();             // ① 출력 스트림만 종료 (서버에 FIN 전송)

            while ((readBuf = br.readLine()) != null) {   // ② null(EOF)이 나올 때까지 계속 수신
                System.out.println("RX Message: " + readBuf);
            }

            System.out.println("Socket closing");
            cliSocket.close();                      // ③ 소켓 종료 (자원 반환)
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (터미널 1: `java EchoServerClose_TCP.java` → 터미널 2: `java EchoClientHalfClose_TCP.java`)

클라이언트

```text
Connection successful
Input Message: Hello
RX Message: Hello
Input Message: This is James.
RX Message: This is James.
Input Message: quit
RX Message: Good bye
Socket closing
```

서버

```text
Waiting for connection...
RX: Hello
RX: This is James.
```

- ① `shutdownOutput()`으로 출력만 닫으면 서버에 FIN이 가고, 서버의 `readLine()`이 `null`을 반환한다. ② 서버는 "Good bye"를 보내고 `close()`한다. ③ 클라이언트는 입력 스트림이 살아 있으므로 `"Good bye"`를 받고, 서버의 FIN으로 `readLine()`이 `null`이 되면 반복문을 끝낸다. ④ 마지막에 `close()`로 자원을 반환한다.
- 서버 코드는 강제적인 종료 예제와 똑같다. **클라이언트가 어떻게 끝내느냐**에 따라 "Good bye"를 받느냐 못 받느냐가 갈린다.

## 자바 직렬화를 이용한 로그인 프로그램

`10-3 데이터 직렬화` · 📄 [`LoginMessage.java`](LoginMessage.java) · 📄 [`LoginServer_TCP.java`](LoginServer_TCP.java) · 📄 [`LoginClient_TCP.java`](LoginClient_TCP.java)

서버와 클라이언트가 **같은 `LoginMessage` 클래스**를 갖고, 그 객체를 `writeObject()`/`readObject()`로 주고받는다. 예제용 계정은 ID `software`, PWD `1234`이다.

<!-- code: LoginMessage.java -->
```java
import java.io.Serializable;

public class LoginMessage implements Serializable {
    private static final long serialVersionUID = 1L;   // 보내는 쪽과 받는 쪽의 클래스 버전

    // Protocol Type
    public static final int REQUEST = 1;    // 로그인 정보 요청
    public static final int RESPONSE = 2;   // 로그인 정보 응답
    public static final int RESULT = 3;     // 로그인 결과

    // Protocol Code (Type 이 RESULT 일 때만 사용)
    public static final int SUCCESS = 1;
    public static final int FAIL_ID = 2;    // Wrong ID
    public static final int FAIL_PWD = 3;   // Wrong PWD

    private int type;
    private int code;
    private String id;
    private String pwd;

    public LoginMessage() {
        this.type = 0;   // not defined yet
        this.code = 0;   // not defined yet
        this.id = null;
        this.pwd = null;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPwd() {
        return pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }
}
```
<!-- /code -->

<!-- code: LoginServer_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class LoginServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        ObjectInputStream ois;
        ObjectOutputStream oos;
        LoginMessage loginData;
        int port = 5000;

        try {
            listenSocket = new ServerSocket(port);
            System.out.println("Server socket created.");

            while (true) {                          // 클라이언트를 하나씩 계속 받는다 (Ctrl+C 로 종료)
                commSocket = listenSocket.accept();
                System.out.println("Client connected.");

                // ⚠ ObjectOutputStream 을 먼저 만든다
                OutputStream os = commSocket.getOutputStream();
                oos = new ObjectOutputStream(os);
                InputStream is = commSocket.getInputStream();
                ois = new ObjectInputStream(is);

                // 서버 → 클라이언트 : 로그인 정보 요청
                loginData = new LoginMessage();
                loginData.setType(LoginMessage.REQUEST);
                oos.writeObject(loginData);

                // 클라이언트 → 서버 : 로그인 정보 응답
                loginData = (LoginMessage) ois.readObject();
                int type = loginData.getType();

                switch (type) {
                    case LoginMessage.RESPONSE:
                        System.out.println("Login Message Received");
                        String id = loginData.getId();
                        String pwd = loginData.getPwd();
                        System.out.println("ID: " + id + ", PWD: " + pwd);

                        loginData = new LoginMessage();
                        loginData.setType(LoginMessage.RESULT);
                        if (id.equals("software")) {          // 예제용 계정 (software / 1234)
                            if (pwd.equals("1234")) {
                                loginData.setCode(LoginMessage.SUCCESS);
                                System.out.println("Login Success");
                            } else {
                                loginData.setCode(LoginMessage.FAIL_PWD);
                                System.out.println("Wrong Password");
                            }
                        } else {
                            loginData.setCode(LoginMessage.FAIL_ID);
                            System.out.println("Wrong ID");
                        }

                        // 서버 → 클라이언트 : 로그인 결과
                        oos.writeObject(loginData);
                        break;
                }
                System.out.println();
                commSocket.close();
            }
        } catch (IOException e) {
            System.err.println(e);
        } catch (ClassNotFoundException e) {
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

<!-- code: LoginClient_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class LoginClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        ObjectInputStream ois;
        ObjectOutputStream oos;
        BufferedReader keyInput;
        LoginMessage loginData;
        String host = "localhost";
        int port = 5000;
        boolean login_try = true;

        try {
            cliSocket = new Socket(host, port);
            System.out.println("Connection successful");

            // ⚠ ObjectOutputStream 을 먼저 만든다
            OutputStream os = cliSocket.getOutputStream();
            oos = new ObjectOutputStream(os);
            InputStream is = cliSocket.getInputStream();
            ois = new ObjectInputStream(is);

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (login_try) {
                loginData = (LoginMessage) ois.readObject();   // 서버가 보낸 메시지 수신 (역직렬화)

                int type = loginData.getType();

                switch (type) {
                    case LoginMessage.REQUEST:
                        System.out.println("Login Request Received");
                        System.out.print("ID: ");
                        String id = keyInput.readLine();
                        System.out.print("Password: ");
                        String pwd = keyInput.readLine();

                        loginData = new LoginMessage();
                        loginData.setType(LoginMessage.RESPONSE);
                        loginData.setId(id);
                        loginData.setPwd(pwd);

                        oos.writeObject(loginData);   // 직렬화하여 전송
                        break;

                    case LoginMessage.RESULT:
                        System.out.println("Login Result Received");
                        int code = loginData.getCode();

                        if (code == LoginMessage.SUCCESS) {
                            System.out.println("Login success");
                        } else if (code == LoginMessage.FAIL_ID) {
                            System.out.println("Login Failure: Wrong ID");
                        } else if (code == LoginMessage.FAIL_PWD) {
                            System.out.println("Login Failure: Wrong password");
                        }
                        login_try = false;
                        break;
                }
            }
            cliSocket.close();
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } catch (ClassNotFoundException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (터미널 1: `java LoginServer_TCP.java` → 터미널 2에서 `java LoginClient_TCP.java`를 세 번 실행. JDK 21 이하는 [실행 방법](#실행-방법)의 `javac *.java` 방식)

클라이언트 (1회: soft / 12, 2회: software / 12, 3회: software / 1234)

```text
Connection successful
Login Request Received
ID: soft
Password: 12
Login Result Received
Login Failure: Wrong ID
```

```text
Connection successful
Login Request Received
ID: software
Password: 12
Login Result Received
Login Failure: Wrong password
```

```text
Connection successful
Login Request Received
ID: software
Password: 1234
Login Result Received
Login success
```

서버

```text
Server socket created.
Client connected.
Login Message Received
ID: soft, PWD: 12
Wrong ID

Client connected.
Login Message Received
ID: software, PWD: 12
Wrong Password

Client connected.
Login Message Received
ID: software, PWD: 1234
Login Success
```

- 서버와 클라이언트 모두 **`ObjectOutputStream`을 먼저** 만든다. `ObjectInputStream` 생성자는 상대의 스트림 헤더가 올 때까지 블록되므로, 양쪽이 모두 입력 스트림을 먼저 만들면 서로 기다리며 멈춘다.
- `readObject()`는 `Object`를 반환하므로 `(LoginMessage)`로 형 변환한다. 받는 쪽에 `LoginMessage` 클래스가 없으면 `ClassNotFoundException`, `serialVersionUID`가 다르면 `InvalidClassException`이 난다.
- 서버는 `while (true)`로 다음 클라이언트를 계속 받는다. 한 클라이언트를 처리하고 `close()`한 뒤 다시 `accept()`한다.
- 바꾼 점: 서버에서 세 갈래마다 반복되던 `new LoginMessage()` · `setType(RESULT)`를 한 번으로 줄였다.

## 패킷 직렬화를 이용한 로그인 프로그램

`10-3 데이터 직렬화` · 📄 [`Packet.java`](Packet.java) · 📄 [`Message.java`](Message.java) · 📄 [`LoginPacketServer_TCP.java`](LoginPacketServer_TCP.java) · 📄 [`LoginPacketClient_TCP.java`](LoginPacketClient_TCP.java)

자바 직렬화 대신 **패킷 형식을 직접 정의**한다. 헤더 9바이트 = Type(4비트) + Code(4비트) + SEQ(4) + ID Length(1) + PWD Length(1) + Body Length(2), 바디 = ID + PWD.

`Packet.java`: 필드 길이 · 프로토콜 상수, 자료형 ↔ 바이트 배열 변환, Message → 패킷 (직렬화)

<!-- code: Packet.java -->
```java
public class Packet {
    // Size (in bytes) of each field in packet format
    public static final int LEN_HEADER = 9;     // 1 + 4 + 1 + 1 + 2
    public static final int LEN_TYPECODE = 1;   // Type: upper 4 bits, Code: lower 4 bits
    public static final int LEN_SEQ = 4;
    public static final int LEN_ID = 1;
    public static final int LEN_PWD = 1;
    public static final int LEN_BODY = 2;

    // Protocol Type
    public static final byte REQUEST = 1;       // 로그인 정보 요청
    public static final byte RESPONSE = 2;      // 로그인 정보 응답
    public static final byte RESULT = 3;        // 로그인 결과

    // Protocol Code
    public static final byte NOT_USED = 0;
    public static final byte SUCCESS = 1;
    public static final byte FAIL_ID = 2;       // Wrong ID
    public static final byte FAIL_PWD = 3;      // Wrong PWD

    // int(4바이트) → byte[4]  (상위 바이트부터: 빅 엔디언)
    public static byte[] intToBytes(int data) {
        return new byte[] {
            (byte) ((data >> 24) & 0xff),
            (byte) ((data >> 16) & 0xff),
            (byte) ((data >> 8) & 0xff),
            (byte) ((data >> 0) & 0xff),
        };
    }

    // byte[4] → int
    public static int bytesToInt(byte[] data) {
        return (int) (
            (0xff & data[0]) << 24 |
            (0xff & data[1]) << 16 |
            (0xff & data[2]) << 8  |
            (0xff & data[3]) << 0
        );
    }

    // short(2바이트) → byte[2]
    public static byte[] shortToBytes(int data) {
        return new byte[] {
            (byte) ((data >> 8) & 0xff),
            (byte) ((data >> 0) & 0xff),
        };
    }

    // byte[2] → short
    public static short bytesToShort(byte[] data) {
        return (short) (
            (0xff & data[0]) << 8 |
            (0xff & data[1]) << 0
        );
    }

    // 4비트 두 개(Type, Code) → 1바이트
    public static byte bitsToByte(byte data1, byte data2) {
        return (byte) (
            (0x0f & data1) << 4 |   // Type: upper 4 bits
            (0x0f & data2) << 0     // Code: lower 4 bits
        );
    }

    // 1바이트 → 4비트 두 개(Type, Code)
    public static byte[] byteToBits(byte data) {
        return new byte[] {
            (byte) ((data >> 4) & 0x0f),
            (byte) ((data >> 0) & 0x0f),
        };
    }

    // Message 객체 → 패킷 바이트 배열 (패킷 직렬화)
    public static byte[] makePacket(Message msg) {
        byte type = msg.getType();
        byte code = msg.getCode();
        int seqNo = msg.getSeqNo();
        byte idLenByte = msg.getIDLength();
        byte pwdLenByte = msg.getPWDLength();
        short bodyLen = msg.getBodyLength();
        String id = msg.getId();
        String pwd = msg.getPwd();

        byte[] packet = new byte[LEN_HEADER + (int) bodyLen];
        int index = 0;   // index of packet byte array

        // Type + Code (1바이트)
        packet[index] = bitsToByte(type, code);
        index = index + LEN_TYPECODE;

        // SEQ (4바이트)
        byte[] seqNoByte = intToBytes(seqNo);
        System.arraycopy(seqNoByte, 0, packet, index, seqNoByte.length);
        index = index + seqNoByte.length;

        // ID Length, PWD Length (각 1바이트)
        packet[index] = idLenByte;
        index = index + LEN_ID;

        packet[index] = pwdLenByte;
        index = index + LEN_PWD;

        // Body Length (2바이트)
        byte[] bodyLenByte = shortToBytes(bodyLen);
        System.arraycopy(bodyLenByte, 0, packet, index, bodyLenByte.length);
        index = index + bodyLenByte.length;

        // Body: ID, PWD
        if (bodyLen > 0) {
            byte[] idByte = id.getBytes();
            byte[] pwdByte = pwd.getBytes();

            System.arraycopy(idByte, 0, packet, index, idByte.length);
            index = index + idByte.length;
            System.arraycopy(pwdByte, 0, packet, index, pwdByte.length);
        }

        // System.out.println("Packet(Hex): " + convertBytesToHex(packet));   // 💡 주석을 풀면 패킷 내용을 16진수로 볼 수 있다
        return packet;
    }

    // Convert Bytes to Hex to see Packet
    public static String convertBytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte temp : bytes) {
            sb.append(String.format("%02x", temp));
        }
        return sb.toString();
    }
}
```
<!-- /code -->

`Message.java`: 보낼 메시지 만들기, 헤더 · 바디 바이트 배열 → Message (역직렬화). getter/setter와 `printMessage`는 생략

<!-- code: Message.java#makeMessage,makeMessageHeader,makeMessageBody -->
```java
// 보낼 Message 객체 만들기 (길이 필드는 ID · PWD 에서 계산)
public static Message makeMessage(byte type, byte code, int seqNo, String id, String pwd) {
    Message msg = new Message();

    msg.setType(type);
    msg.setCode(code);
    msg.setSeqNo(seqNo);

    if (id == null && pwd == null) {   // without ID and PWD
        msg.setIDLength((byte) 0);
        msg.setPWDLength((byte) 0);
        msg.setBodyLength((short) 0);
    } else {                           // with ID and PWD
        byte idLenByte = (byte) id.getBytes().length;
        byte pwdLenByte = (byte) pwd.getBytes().length;
        int bodyLen = id.getBytes().length + pwd.getBytes().length;

        msg.setIDLength(idLenByte);
        msg.setPWDLength(pwdLenByte);
        msg.setBodyLength((short) bodyLen);

        msg.setId(id);
        msg.setPwd(pwd);
    }
    return msg;
}

// 헤더 바이트 배열(9바이트) → Type, Code, SEQ, ID Length, PWD Length, Body Length
public static void makeMessageHeader(Message msg, byte[] header) {
    int index = 0;   // index of Header byte array

    // Extract Type and Code information
    byte typeCodeByte = header[index];
    byte[] typeCode = Packet.byteToBits(typeCodeByte);
    index = index + 1;

    msg.setType(typeCode[0]);
    msg.setCode(typeCode[1]);

    // Extract SEQ information
    byte[] seqNoByte = new byte[Packet.LEN_SEQ];
    for (int i = 0; i < Packet.LEN_SEQ; i++) {
        seqNoByte[i] = header[index];
        index++;
    }

    int seqNo = Packet.bytesToInt(seqNoByte);
    msg.setSeqNo(seqNo);

    // Extract ID Length information
    byte idLenByte = header[index];
    index = index + 1;
    msg.setIDLength(idLenByte);

    // Extract PWD Length information
    byte pwdLenByte = header[index];
    index = index + 1;
    msg.setPWDLength(pwdLenByte);

    // Extract Body Length information
    byte[] bodyLenByte = new byte[Packet.LEN_BODY];
    for (int i = 0; i < Packet.LEN_BODY; i++) {
        bodyLenByte[i] = header[index];
        index++;
    }

    short bodyLen = Packet.bytesToShort(bodyLenByte);
    msg.setBodyLength(bodyLen);
}

// 바디 바이트 배열 → ID, PWD (헤더의 ID Length, PWD Length 로 경계를 나눈다)
public static void makeMessageBody(Message msg, byte[] body) {
    int index = 0;   // index of Body byte array

    // Extract ID information from body
    byte[] idByte = new byte[msg.getIDLength()];
    for (int i = 0; i < msg.getIDLength(); i++) {
        idByte[i] = body[index];
        index++;
    }

    String id = new String(idByte);
    msg.setId(id);

    // Extract PWD information from body
    byte[] pwdByte = new byte[msg.getPWDLength()];
    for (int i = 0; i < msg.getPWDLength(); i++) {
        pwdByte[i] = body[index];
        index++;
    }

    String pwd = new String(pwdByte);
    msg.setPwd(pwd);
}
```
<!-- /code -->

<!-- code: LoginPacketServer_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class LoginPacketServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        DataInputStream dis;
        DataOutputStream dos;
        int port = 5000;
        byte[] header = null;
        byte[] body = null;
        byte[] packet = null;
        Message txMsg = null;
        Message rxMsg = null;
        int seqNo = 0;

        try {
            listenSocket = new ServerSocket(port);
            System.out.println("Server socket created.");

            while (true) {                          // 클라이언트를 하나씩 계속 받는다 (Ctrl+C 로 종료)
                commSocket = listenSocket.accept();
                System.out.println("Client connected.");

                dis = new DataInputStream(commSocket.getInputStream());
                dos = new DataOutputStream(commSocket.getOutputStream());

                seqNo = 1;                          // 서버가 처음 보내는 패킷의 순서 번호는 1

                // 로그인 정보 요청 메시지 → 패킷 → 전송
                txMsg = Message.makeMessage(Packet.REQUEST, Packet.NOT_USED, seqNo, null, null);
                packet = Packet.makePacket(txMsg);
                dos.write(packet);
                dos.flush();

                // 1차 수신: 고정 길이 헤더 (9바이트)
                rxMsg = new Message();
                header = new byte[Packet.LEN_HEADER];
                dis.readFully(header);
                Message.makeMessageHeader(rxMsg, header);

                // 2차 수신: 헤더의 Body Length 만큼 바디
                body = new byte[rxMsg.getBodyLength()];
                dis.readFully(body);
                Message.makeMessageBody(rxMsg, body);

                Message.printMessage(rxMsg);

                byte type = rxMsg.getType();

                switch (type) {
                    case Packet.RESPONSE:
                        System.out.println("Login Response Received");
                        String id = rxMsg.getId();
                        String pwd = rxMsg.getPwd();

                        seqNo = rxMsg.getSeqNo();
                        seqNo++;
                        if (id.equals("software")) {          // 예제용 계정 (software / 1234)
                            if (pwd.equals("1234")) {
                                txMsg = Message.makeMessage(Packet.RESULT, Packet.SUCCESS, seqNo, null, null);
                                System.out.println("Login Success");
                            } else {
                                txMsg = Message.makeMessage(Packet.RESULT, Packet.FAIL_PWD, seqNo, null, null);
                                System.out.println("Wrong Password");
                            }
                        } else {
                            txMsg = Message.makeMessage(Packet.RESULT, Packet.FAIL_ID, seqNo, null, null);
                            System.out.println("Wrong ID");
                        }

                        // 로그인 결과 패킷 전송
                        packet = Packet.makePacket(txMsg);
                        dos.write(packet);
                        dos.flush();
                        break;
                }
                System.out.println();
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

<!-- code: LoginPacketClient_TCP.java -->
```java
import java.io.*;
import java.net.*;

public class LoginPacketClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        DataInputStream dis;
        DataOutputStream dos;
        BufferedReader keyInput;
        String host = "localhost";
        int port = 5000;
        boolean login_try = true;
        byte[] header = null;
        byte[] body = null;
        byte[] packet = null;
        Message txMsg = null;
        Message rxMsg = null;

        try {
            cliSocket = new Socket(host, port);
            System.out.println("Connection successful");

            dis = new DataInputStream(cliSocket.getInputStream());
            dos = new DataOutputStream(cliSocket.getOutputStream());

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (login_try) {
                rxMsg = new Message();

                // 1차 수신: 고정 길이 헤더 (9바이트)
                header = new byte[Packet.LEN_HEADER];
                dis.readFully(header);
                Message.makeMessageHeader(rxMsg, header);

                // 2차 수신: 헤더의 Body Length 만큼 바디
                body = new byte[rxMsg.getBodyLength()];
                dis.readFully(body);
                Message.makeMessageBody(rxMsg, body);

                Message.printMessage(rxMsg);

                byte type = rxMsg.getType();

                switch (type) {
                    case Packet.REQUEST:
                        System.out.println("Login Request Received");
                        System.out.println();
                        System.out.print("ID: ");
                        String id = keyInput.readLine();
                        System.out.print("Password: ");
                        String pwd = keyInput.readLine();
                        System.out.println();

                        int seqNo = rxMsg.getSeqNo();
                        seqNo++;                    // 받은 순서 번호 + 1

                        // 로그인 정보 응답 메시지 → 패킷 → 전송
                        txMsg = Message.makeMessage(Packet.RESPONSE, Packet.NOT_USED, seqNo, id, pwd);
                        packet = Packet.makePacket(txMsg);
                        dos.write(packet);
                        dos.flush();
                        break;

                    case Packet.RESULT:
                        System.out.println("Login Result Received");
                        System.out.println();
                        byte code = rxMsg.getCode();

                        if (code == Packet.SUCCESS) {
                            System.out.println(">> Login success");
                        } else if (code == Packet.FAIL_ID) {
                            System.out.println(">> Login Failure: Wrong ID");
                        } else if (code == Packet.FAIL_PWD) {
                            System.out.println(">> Login Failure: Wrong password");
                        }
                        login_try = false;
                        break;
                }
            }
            cliSocket.close();
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (터미널 1: `java LoginPacketServer_TCP.java` → 터미널 2에서 `java LoginPacketClient_TCP.java`를 두 번 실행)

클라이언트 (1회: soft / 12)

```text
Connection successful
>> New Packet Received
   Type    : 1
   Code    : 0
   Seq     : 1
   ID Len  : 0
   PWD Len : 0
   Body Len: 0
   ID      : 
   PWD     : 

Login Request Received

ID: soft
Password: 12

>> New Packet Received
   Type    : 3
   Code    : 2
   Seq     : 3
   ID Len  : 0
   PWD Len : 0
   Body Len: 0
   ID      : 
   PWD     : 

Login Result Received

>> Login Failure: Wrong ID
```

클라이언트 (2회: software / 1234, 앞부분은 1회와 같아 생략)

```text
...
ID: software
Password: 1234

>> New Packet Received
   Type    : 3
   Code    : 1
   Seq     : 3
   ID Len  : 0
   PWD Len : 0
   Body Len: 0
   ID      : 
   PWD     : 

Login Result Received

>> Login success
```

서버

```text
Server socket created.
Client connected.
>> New Packet Received
   Type    : 2
   Code    : 0
   Seq     : 2
   ID Len  : 4
   PWD Len : 2
   Body Len: 6
   ID      : soft
   PWD     : 12

Login Response Received
Wrong ID

Client connected.
>> New Packet Received
   Type    : 2
   Code    : 0
   Seq     : 2
   ID Len  : 8
   PWD Len : 4
   Body Len: 12
   ID      : software
   PWD     : 1234

Login Response Received
Login Success
```

- 받는 쪽은 언제나 **두 번** 받는다. ① `readFully(header)`로 9바이트 헤더 → `makeMessageHeader()`로 Body Length를 알아낸다. ② `new byte[bodyLength]`를 만들어 `readFully(body)` → `makeMessageBody()`가 ID Length, PWD Length로 ID와 PWD의 경계를 나눈다. 10-1의 TLV와 같은 원리이다.
- 순서 번호(Seq)는 서버 요청 1 → 클라이언트 응답 2 → 서버 결과 3으로 늘어난다. 서로 받은 Seq에 1을 더해 보낸다.
- 요청 · 결과 패킷은 바디가 없어(Body Len 0) 헤더 9바이트만 간다. 이때 `makeMessageBody()`는 길이 0인 배열로 빈 문자열을 만들므로 `ID :` 뒤가 비어 있다.
- Code는 결과 패킷에서만 의미가 있다(1 성공, 2 ID 불일치, 3 PWD 불일치). 요청 · 응답 패킷은 `NOT_USED`(0)이다.
- 💡 `Packet.makePacket()` 끝의 주석을 풀면 보내는 패킷을 16진수로 볼 수 있다. 서버가 받는 응답 패킷(software / 1234)은 `20 00000002 08 04 000c 736f667477617265 31323334`이다(Type 2 · Code 0, SEQ 2, ID Length 8, PWD Length 4, Body Length 12, "software", "1234"). 자세한 해석은 노트 [10-3](../10-3-serialization-and-packet.md#변환-메소드-packetjava) 참고.
- ⚠ `idLength`, `pwdLength`가 부호 있는 `byte`이므로 ID나 PWD가 128바이트 이상이면 길이가 음수로 읽혀(200바이트 → −56) `new byte[음수]`에서 `NegativeArraySizeException`이 난다. 강의 코드 그대로 두었다. 255까지 쓰려면 `msg.getIDLength() & 0xff`처럼 부호 없는 값으로 바꿔 쓴다.
- 바꾼 점: `LoginPacketClient_TCP`에 선언만 있고 쓰지 않던 `LoginMessage loginData`를 지웠다. 이 때문에 강의 코드에서는 패킷 예제도 `LoginMessage.java`가 있어야 컴파일되었다.

## 소켓 옵션 클라이언트

`10-4 소켓 옵션` · 📄 [`TCPOptionClient.java`](TCPOptionClient.java)

인자 없는 `new Socket()`으로 연결 전 소켓을 만들고, **`connect()` 전에** SO_REUSEADDR와 TCP_NODELAY를 설정한다.

<!-- code: TCPOptionClient.java -->
```java
import java.io.*;
import java.net.*;

public class TCPOptionClient {
    public static void main(String args[]) {
        Socket theSocket = null;
        BufferedReader reader, userInput;
        BufferedWriter writer;
        String theLine;
        // 강의 코드는 www.kumoh.ac.kr:80 고정. 💡 인자로 다른 서버를 줄 수 있게 하였다 (예: localhost 5000)
        String host = args.length > 0 ? args[0] : "www.kumoh.ac.kr";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 80;

        try {
            theSocket = new Socket();               // 아직 연결하지 않은 소켓
            theSocket.setReuseAddress(true);        // connect() 전에 설정
            theSocket.setTcpNoDelay(true);          // Nagle 알고리즘 끄기
            SocketAddress addr = new InetSocketAddress(host, port);
            theSocket.connect(addr);

            // 💡 확인용 : 현재 옵션 값 출력
            System.out.println("TCP_NODELAY  : " + theSocket.getTcpNoDelay());
            System.out.println("SO_REUSEADDR : " + theSocket.getReuseAddress());
            System.out.println("SO_TIMEOUT   : " + theSocket.getSoTimeout());
            System.out.println("SO_LINGER    : " + theSocket.getSoLinger());
            System.out.println("SO_KEEPALIVE : " + theSocket.getKeepAlive());
            System.out.println("SO_SNDBUF    : " + theSocket.getSendBufferSize());
            System.out.println("SO_RCVBUF    : " + theSocket.getReceiveBufferSize());

            reader = new BufferedReader(new InputStreamReader(theSocket.getInputStream()));
            userInput = new BufferedReader(new InputStreamReader(System.in));
            writer = new BufferedWriter(new OutputStreamWriter(theSocket.getOutputStream()));
            System.out.println("전송할 문장을 입력하십시오.");
            while (true) {
                theLine = userInput.readLine();     // 데이터를 입력한다.
                if (theLine == null || theLine.equals("quit")) break;   // 프로그램 종료
                writer.write(theLine + "\r\n");
                writer.flush();                     // 서버에 데이터 전송
                System.out.println(reader.readLine());   // 되돌려 받고, 화면에 출력한다.
            }
        } catch (UnknownHostException e) {
            System.err.println(host + " 호스트를 찾을 수 없습니다.");   // 강의 코드는 args[0] (⚠ 인자가 없으면 예외)
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                theSocket.close();                  // 소켓을 닫는다.
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
```
<!-- /code -->

**실행 결과** (터미널 1: `java EchoServerClose_TCP.java` → 터미널 2: `java -Dstdout.encoding=UTF-8 TCPOptionClient.java localhost 5000`)

에코 서버를 상대로 실행한 결과이다. 클라이언트

```text
TCP_NODELAY  : true
SO_REUSEADDR : true
SO_TIMEOUT   : 0
SO_LINGER    : -1
SO_KEEPALIVE : false
SO_SNDBUF    : 65536
SO_RCVBUF    : 65536
전송할 문장을 입력하십시오.
Hello
Hello
This is James.
This is James.
quit
```

서버 (EchoServerClose_TCP)

```text
Waiting for connection...
RX: Hello
RX: This is James.
```

- 앞의 7줄(💡 확인용 출력)로 설정한 TCP_NODELAY와 SO_REUSEADDR가 `true`이고, 나머지는 기본값(SO_TIMEOUT 0 = 무한 대기, SO_LINGER −1 = 사용 안 함, SO_KEEPALIVE false)임을 확인할 수 있다. 버퍼 크기 65536은 이 실행 환경(Windows)의 기본값이며 OS마다 다르다.
- 입력 줄 다음 줄이 서버가 되돌려 준 문자열이다.
- 바꾼 점: 강의 코드는 `www.kumoh.ac.kr`의 80번 포트(웹 서버)에 고정으로 접속한다. 로컬에서도 확인할 수 있게 `java TCPOptionClient.java <호스트> <포트>`로 상대를 바꿀 수 있게 하였다(인자가 없으면 강의 코드와 같이 `www.kumoh.ac.kr 80`). 또 강의 코드는 `UnknownHostException` 처리에서 `args[0]`을 출력하는데, 인자 없이 실행하면 그 자리에서 `ArrayIndexOutOfBoundsException`이 나므로 `host`를 출력하게 바꾸었다.
- 💡 웹 서버(80번)에 접속하면 HTTP 형식이 아닌 줄을 보내므로 서버가 오류 응답의 첫 줄(예: `HTTP/1.1 400 Bad Request`)을 돌려줄 것으로 예상되지만, 이 실행 환경에서는 외부 접속이 되지 않아 확인하지 못했다.

## 소켓 옵션 서버

`10-4 소켓 옵션` · 📄 [`TCPOptionServer.java`](TCPOptionServer.java)

인자 없는 `new ServerSocket()`으로 bind 전 서버 소켓을 만들고, **`bind()` 전에** SO_TIMEOUT(10초)과 SO_REUSEADDR를 설정한다. 접속한 클라이언트에게서 1000바이트를 받아 그대로 돌려준다.

<!-- code: TCPOptionServer.java -->
```java
import java.io.*;
import java.net.*;

public class TCPOptionServer {
    public static void main(String args[]) {
        try {
            // bind() 사용하는 경우
            ServerSocket serverSocket = new ServerSocket();   // 아직 bind 하지 않은 서버 소켓
            serverSocket.setSoTimeout(10000);                 // accept() 를 10초까지만 기다린다
            System.out.println("SO_REUSEADDR is enabled: " + serverSocket.getReuseAddress());
            serverSocket.setReuseAddress(true);               // bind() 전에 설정
            System.out.println("SO_REUSEADDR is enabled: " + serverSocket.getReuseAddress());
            InetAddress address = InetAddress.getLocalHost();
            SocketAddress addr = new InetSocketAddress(address, 8800);
            serverSocket.bind(addr);
            System.out.println("Listening on " + serverSocket.getLocalSocketAddress());   // 💡 확인용

            // bind() 사용하지 않는 경우
            // ServerSocket serverSocket = new ServerSocket(8800);   // 생성과 동시에 bind 된다
            // serverSocket.setSoTimeout(10000);
            // serverSocket.setReuseAddress(true);                   // ⚠ 이미 bind 된 뒤라 효과가 보장되지 않는다

            // accept a new client
            Socket clientSocket = serverSocket.accept();

            // read data from client (1000바이트를 다 받을 때까지 read() 반복)
            byte[] dataReceived = new byte[1000];
            int read = 0;
            do {
                int n = clientSocket.getInputStream().read(dataReceived, read, dataReceived.length - read);
                if (n < 0) break;                   // 강의 코드에는 없음: 상대가 먼저 끊으면(-1) 무한 반복
                read += n;
            } while (read < dataReceived.length);
            System.out.println("Received " + read + " bytes");   // 💡 확인용

            // write data back to client
            clientSocket.getOutputStream().write(dataReceived, 0, read);

            clientSocket.close();
            serverSocket.close();
        } catch (IOException e) {
            System.out.println(e);
        }
    }
}
```
<!-- /code -->

**실행 결과 1** (`java TCPOptionServer.java` 실행 후 10초 동안 아무도 접속하지 않음)

```text
SO_REUSEADDR is enabled: false
SO_REUSEADDR is enabled: true
Listening on <컴퓨터 이름>/<IP 주소>:8800
java.net.SocketTimeoutException: Accept timed out
```

**실행 결과 2** (10초 안에 클라이언트가 접속하여 1000바이트를 보냄)

```text
SO_REUSEADDR is enabled: false
SO_REUSEADDR is enabled: true
Listening on <컴퓨터 이름>/<IP 주소>:8800
Received 1000 bytes
```

- 결과 1: SO_TIMEOUT을 10000ms로 설정했으므로 `accept()`가 10초 뒤 `SocketTimeoutException`을 던진다. 이 예제는 예외를 잡아 출력하고 끝나지만, 필요하면 `accept()`를 다시 호출할 수 있다(서버 소켓은 여전히 유효).
- SO_REUSEADDR는 이 실행 환경(Windows)에서 기본값이 `false`였고, 설정 후 `true`가 되었다. (Linux의 JDK는 `ServerSocket`에 기본으로 `true`를 설정하므로 첫 줄이 `true`로 나올 수 있다.)
- `InetAddress.getLocalHost()`는 `localhost`(127.0.0.1)가 아니라 **이 컴퓨터의 이름과 IP 주소**이다. 그래서 `localhost:8800`으로는 접속되지 않을 수 있고, 컴퓨터 이름이나 그 IP로 접속해야 한다. (`<컴퓨터 이름>/<IP 주소>`는 실행한 컴퓨터마다 다르므로 가렸다.)
- 결과 2는 다음 Python 코드를 클라이언트로 써서 250바이트씩 4번 보내 확인하였다. 서버는 `read()`를 반복하여 1000바이트를 다 모은 뒤에 돌려주고, 클라이언트는 1000바이트를 그대로 받았다(`client received 1000 bytes`). `TCPOptionClient`는 한 줄 보내고 바로 답을 기다리므로 이 서버와는 짝이 맞지 않는다.

  ```python
  import socket, time
  s = socket.create_connection((socket.gethostbyname(socket.gethostname()), 8800))
  for i in range(4):
      s.sendall(b'x' * 250); time.sleep(0.2)
  buf = b''
  while (d := s.recv(4096)):
      buf += d
  print('client received', len(buf), 'bytes')
  ```

- 바꾼 점: 강의 코드의 읽기 반복은 `read += read(...)`이므로 클라이언트가 1000바이트를 채우기 전에 끊으면 `read()`가 −1을 반환해 `read`가 줄어들며 **무한 반복**한다. −1이면 멈추도록 고쳤고, 받은 만큼만 돌려주도록 `write(dataReceived, 0, read)`로 바꾸었다. 확인용 출력(`Listening on`, `Received ... bytes`)을 추가하였다.
- 주석으로 남긴 "bind() 사용하지 않는 경우"처럼 `new ServerSocket(8800)`으로 만들면 생성자에서 이미 bind되므로, 그 뒤의 `setReuseAddress(true)`는 효과가 보장되지 않는다.

---

[🏠 10주차 학습 가이드](../README.md)
