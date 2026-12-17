# 10-1. 데이터 경계: TCP 바이트 스트림과 UDP 데이터그램

[🏠 10주차 학습 가이드](README.md) · 다음: [10-2. TCP 소켓 종료 ▶](10-2-socket-close-and-half-close.md)

---

## 1. 데이터 경계란

파일에 문장 세 개를 이어서 저장한다고 하자.

| 저장 방식 | 파일 내용 | 원래 세 문장으로 나눌 수 있는가 |
|---|---|---|
| 경계 표시 없음 | `Java Socket programming can be ... connection-less. Socket and ServerSocket classes are ... DatagramSocket and ...` | 사람은 마침표를 보고 짐작할 수 있지만, 프로그램은 어디서 끊어야 할지 알 수 없다. |
| 경계 표시 있음 | `... connection-less. ⊙Socket and ServerSocket ... ⊙DatagramSocket and ...` | `⊙`를 기준으로 정확히 나눌 수 있다. |

네트워크로 보내는 데이터도 마찬가지이다. **데이터 경계**(data boundary)란 "보낸 데이터 하나가 어디서 시작해서 어디서 끝나는가"를 구분하는 정보이다.

| 프로토콜 | 데이터 경계 | 응용이 할 일 |
|---|---|---|
| **TCP** | **없다** (바이트 스트림) | 필요하면 응용 프로그램이 직접 경계를 구현한다. |
| **UDP** | **있다** (데이터그램) | 따로 할 일이 없다. |

📝 TCP는 송신 단위와 수신 단위가 같을 수도 다를 수도 있으며, 같다는 보장이 없다. UDP는 송신 단위와 수신 단위가 같다. TCP에서 송수신 단위를 맞추고 싶으면 내가 구현해야 한다.

→ 컴퓨터네트워크 [9-1 바이트 스트림과 메시지 경계](../../computer-network/week09-tcp-control/9-1-tcp-overview-and-segment.md#바이트-스트림과-메시지-경계)

---

## 2. TCP 데이터 송수신 과정

### 송신 과정

```mermaid
flowchart TB
    subgraph APP["응용 프로그램"]
        d["Data 1 · Data 2 · Data 3 · Data 4<br/>(write() 4번)"]
    end
    subgraph SOCK["소켓"]
        sb["송신 버퍼<br/>1010101010101010... (경계 없이 이어짐)"]
    end
    subgraph TL["전송 계층 (TCP)"]
        seg["세그먼트 Data 1 | 세그먼트 Data 2<br/>(TCP가 정한 크기로 잘라 보냄)"]
    end
    APP -->|"OutputStream"| SOCK --> TL -->|"인터넷"| net(("수신 측"))
```

- 응용 프로그램이 `write()`를 네 번 호출하면 네 개의 데이터가 송신 버퍼에 **이어서** 복사된다. 이 순간 "어디까지가 Data 1"이라는 정보는 사라진다.
- TCP는 송신 버퍼의 바이트들을 자신이 정한 크기로 잘라 세그먼트로 보낸다. 응용의 데이터 4개가 세그먼트 2개가 될 수도 있다.

### 수신 과정

```text
전송 계층 (TCP)   [세그먼트 Data 1][세그먼트 Data 2]          ← 인터넷에서 도착
                          │
소켓 수신 버퍼    1010101010101010101010101010101010    ← 경계 없이 이어서 쌓임
                          │  InputStream
응용 프로그램     read() → Data 1 (짧게) | read() → Data 2 (길게)
                  (readBuf)  ← 읽는 순간 버퍼에 있는 만큼 가져오므로 세그먼트 단위와도 다르다
```

- 도착한 세그먼트의 데이터는 수신 버퍼에 경계 없이 차례로 쌓인다.
- 응용 프로그램이 `read()`를 호출하면 **그 순간 버퍼에 있는 만큼**(최대 요청한 크기까지) 읽어 온다.

### 요약

| 과정 | 무엇이 어긋나는가 |
|---|---|
| 송신 | 응용 프로그램이 보낸 데이터 단위 ≠ TCP가 전달하는 데이터 단위 |
| 수신 | TCP 수신 버퍼에 저장된 데이터 단위 ≠ 응용 프로그램이 읽는 데이터 단위 |
| **결론** | **송신 응용과 수신 응용의 데이터 단위가 다르다** (데이터 경계가 유지되지 않음) |

★ TCP는 데이터 경계를 구분하지 않고 연속적인 바이트들을 전송한다(**byte stream**). 송신 측에서 `write()`를 한 번 호출해 보낸 데이터를 수신 측에서 `read()` 한 번으로 받는다는 보장이 없다. 즉 데이터 단위로 주고받기 어렵다.

![TCP 데이터 경계 해결(TLV)과 Half-Close 흐름](images/tcp-boundary-tlv-halfclose.svg)

### 지금까지의 예제는 왜 문제가 없었나

- 지금까지의 실습 예제는 데이터가 항상 개행 문자(`\r\n`)로 끝나도록 만들었다.
  - 송신 측: 키보드로 입력받은 문자열 끝에 `"\r\n"`을 붙여 `write()`로 보낸다.
  - 수신 측: `readLine()`으로 `"\r\n"`이 나올 때까지를 한 번에 읽는다.
- 즉 **개행 문자가 구분자**(delimiter) 역할을 했기 때문에 데이터 경계 문제가 드러나지 않았다.

### 예제: TCP 데이터 경계 (ByteStream)

- 클라이언트: 키보드로 입력받은 문자열을 **세 번에 나누어** 보낸다. ① 문자열 ② 같은 문자열 한 번 더 ③ 개행 문자
- 서버: `readLine()`으로 받아 출력한다. "quit" 입력 시 종료한다.

```text
[클라이언트]                        [서버]
Connection successful               HelloHello
Input Message: Hello                This is James.This is James.
Input Message: This is James.       byebye
Input Message: bye                  quitquit
Input Message: quit
```

- 클라이언트는 `write()`를 세 번 호출했지만, 서버는 `readLine()` 한 번에 `HelloHello`를 받는다. 송신 단위(3번)와 수신 단위(1번)가 다르다. → 코드 [`ByteStreamClient_TCP` / `ByteStreamServer_TCP`](code/README.md#tcp-데이터-경계-예제)

---

## 3. TCP 데이터 경계 문제 해결: 길이 정보

응용 프로그램이 데이터 경계를 구분하는 작업을 따로 해야 한다. 강의에서는 **데이터 길이 정보**를 이용한다.

```mermaid
flowchart LR
    subgraph S["송신자: 두 번 송신"]
        h1["① 헤더 (데이터 길이)<br/>고정 길이"] --> b1["② 데이터<br/>가변 길이"]
    end
    subgraph R["수신자: 두 번 수신"]
        h2["① 고정 길이만큼 읽고<br/>데이터 길이 파악"] --> b2["② 데이터 길이만큼 읽음"]
    end
    S --> R
```

| 순서 | 송신자 | 수신자 |
|---|---|---|
| 1차 | 고정 길이로 데이터 길이(헤더)를 보낸다. | 고정 길이만큼 받아 데이터 길이를 알아낸다. |
| 2차 | 가변 길이 데이터를 보낸다. | 알아낸 길이만큼 데이터를 받는다. |

📝 헤더가 고정 길이이므로 수신자는 헤더를 몇 바이트 읽어야 하는지 미리 안다. 헤더에서 길이를 알아낸 뒤 그 길이만큼 읽으면 송신과 수신의 단위를 맞출 수 있다.

💡 **참고:** 경계를 나누는 방법은 크게 세 가지이다. ① **구분자**(지금까지의 `\r\n`), ② **길이 명시**(이번 TLV), ③ **고정 길이**(모든 메시지를 같은 크기로). 구분자 방식은 데이터 안에 구분자가 들어 있으면 깨지지만, 길이 명시 방식은 어떤 바이트든 보낼 수 있다.

---

## 4. TLV(Type, Length, Value) 형식

```text
 고정 길이   고정 길이        가변 길이
 (1바이트)   (4바이트)        (N바이트)
┌────────┬────────────┬──────────────────────────┐
│  Type  │   Length   │          Value           │
└────────┴────────────┴──────────────────────────┘
└──────── Header ─────┘└────────── Body ─────────┘
```

| 구분 | 필드 | 설명 |
|---|---|---|
| 헤더(Header) · 고정 길이 | **Type**(형식) | Value 필드에 있는 데이터의 종류(자료형). 보통 알파벳 · 숫자를 부호화한 이진 코드를 쓴다(예: 0x00 char, 0x01 int, 0x02 float, 0x03 String). 보통 1바이트(형식 종류가 많으면 더 길게). |
| | **Length**(길이) | Value 필드에 있는 데이터의 길이(보통 바이트 단위). 보통 4바이트(데이터가 아주 길면 더 길게). |
| 바디(Body) · 가변 길이 | **Value**(값) | 보낼 데이터(보통 바이트 열). N바이트. |

### 강의에서 정의한 TLV 필드

| 필드 | 크기(바이트) | 자료형 | 값 범위 | 설명 |
|---|---|---|---|---|
| Type | 1 | 문자 | A \~ Z | 자바 자료형을 알파벳 대문자 하나로 표현. 예: B byte, C char, I int, S String |
| Length | 4 | 정수 | 0 \~ 255 | Value의 길이(바이트 단위) |
| Value | 최대 255 | 바이트 배열 | | 보낼 데이터. Type에 따라 내용이 다르다. |

> ⚠ **주의:** 표에는 Type이 **1바이트**라고 되어 있지만, 예제 코드가 쓰는 `DataOutputStream.writeChar()`는 자바 `char`(UTF-16)를 **2바이트**로 쓴다(`readChar()`도 2바이트를 읽는다). 실제로 예제의 헤더는 2 + 4 = **6바이트**이다. 정말 1바이트로 보내려면 `writeByte('S')` / `readByte()`를 쓴다. 보내는 쪽과 받는 쪽이 같은 메소드 짝을 쓰기만 하면 동작에는 문제가 없다.

### TLV 형식으로 보내기

`write()` 계열 메소드를 세 번 호출하여 Type, Length, Value를 차례로 보낸다. `DataOutputStream`의 `writeChar()`, `writeInt()`, `write()`를 쓴다.

```java
char type = 'S';                   // S: 문자열(String)
String buf = "Hello";              // 보낼 데이터
byte[] data = buf.getBytes();
out.writeChar(type);               // Type 전송
out.writeInt(data.length);         // Length 전송 (문자 수가 아니라 바이트 수)
out.write(data);                   // Value 전송
```

💡 **참고:** Length는 `buf.length()`(문자 수)가 아니라 `data.length`(바이트 수)여야 한다. 한글 "안녕"은 2글자이지만 UTF-8로 6바이트이다(예제 실행 결과에서 `Length: 6`으로 확인).

### TLV 형식으로 받기

받는 쪽도 두 번 받는다. ① 고정 길이 헤더를 받아 Type과 Length를 알아내고, ② Length만큼 데이터를 받는다.

```java
char type = in.readChar();
int length = in.readInt();
byte[] data = new byte[length];
in.readFully(data);                // data 배열 크기만큼 읽음
// in.readFully(data, 0, length);  // length 만큼 읽음
```

---

## 5. 주어진 길이만큼 받기: readNBytes · readFully

📝 수업 중 질문: Length가 10이면 10바이트를 어떻게 정확히 받을까?

`read()`를 한 번 호출해서 주어진 길이를 한 번에 받는 것은 **불가능하다**(그때 수신 버퍼에 있는 만큼만 돌려주므로). `while` 문으로 `read()`를 반복해야 한다.

```java
public int readNBytes(byte[] b, int off, int len) throws IOException {
    if (off < 0 || len < 0 || len > b.length - off)
        throw new IndexOutOfBoundsException();
    int n = 0;                                  // 지금까지 받은 길이
    while (n < len) {
        int count = read(b, off + n, len - n);  // 남은 만큼 다시 요청
        if (count < 0) break;                   // -1: 스트림 끝(EOF)
        n += count;
    }
    return n;
}
```

📝 while 문으로 `read()`를 반복한다. 이진수를 바이트 단위로 읽어 들인 다음 int든 char든 원하는 자료형으로 바꿔 주어야 한다.

이 반복을 이미 구현해 둔 메소드가 있다.

| 메소드 | 클래스 | 동작 | 길이를 다 못 채우고 스트림이 끝나면 |
|---|---|---|---|
| `int readNBytes(byte[] b, int off, int len)` | `InputStream` | `b[off]`부터 `len`바이트를 읽어 저장. 반환값은 실제로 읽은 길이 | **읽은 만큼 정상 반환**(반환값 < len) |
| `void readFully(byte[] b)` | `DataInputStream` | 배열 `b`의 크기만큼 읽어 저장 | **`EOFException` 발생** |
| `void readFully(byte[] b, int off, int len)` | `DataInputStream` | `b[off]`부터 `len`바이트를 읽어 저장 | **`EOFException` 발생** |

📝 10바이트를 읽어야 하는데 5바이트만 읽힌(그 뒤 연결이 끊긴) 경우, `readNBytes`는 5를 정상 반환하고 `readFully`는 예외를 던진다. 데이터 경계를 구분할 때는 `readFully`가 좋을 수 있다(덜 받은 것을 놓치지 않는다).

💡 **참고:** 둘 다 연결이 살아 있는 동안에는 요청한 길이를 채울 때까지 **블록**된다. 차이는 "다 채우기 전에 스트림이 끝났을 때"뿐이다.

### 예제: TLV 형식 프로그램

- 클라이언트: 키보드로 입력받은 문자열을 TLV 형식으로 보낸다.
- 서버: 헤더(Type, Length)를 먼저 읽어 출력하고, Length만큼 읽어 문자열을 출력한다. "quit"이면 종료한다.

```text
[서버]                         [클라이언트]
Server socket created.         Connection successful
Client connected.              Input Message: Hello
Type: S, Length: 5             Input Message: This is james.
Hello                          Input Message: Good bye
                               Input Message: quit
Type: S, Length: 14
This is james.

Type: S, Length: 8
Good bye

Type: S, Length: 4
quit
```

- 클라이언트가 입력한 문자열 하나하나가 서버에서 정확히 그 길이(바이트 수)만큼 나뉘어 출력된다(강의 자료 실행 결과).
- → 코드 [`ByteStreamTLVClient_TCP` / `ByteStreamTLVServer_TCP`](code/README.md#tlv-형식-프로그램-예제)

---

## 6. UDP 데이터 경계

### UDP 데이터 송수신 과정

```mermaid
flowchart LR
    subgraph S["송신 응용"]
        s1["send(Data 1)"]
        s2["send(Data 2)"]
    end
    subgraph R["수신 응용"]
        r1["receive() → Data 1"]
        r2["receive() → Data 2"]
    end
    s1 -->|"데이터그램 1"| r1
    s2 -->|"데이터그램 2"| r2
```

```text
             송신 측 (send() 4번)                   수신 측 (receive() 4번)
응용         [Data 1][Data 2][Data 3][Data 4]       [Data 1][Data 2][Data 3][Data 4]
소켓 버퍼    [Data 1]|[Data 2]|[Data 3]|[Data 4]    [Data 1]|[Data 2]|[Data 3]|[Data 4]
UDP          [Data 1][Data 2][Data 3][Data 4]       [Data 1][Data 2][Data 3][Data 4]
```

- TCP와 달리 송신 버퍼 · 수신 버퍼 안에서도 데이터그램 하나하나가 **따로 구분된 채** 저장된다(`txPacket` → `send()`, `receive()` → `rxPacket`).

| 과정 | 데이터 단위 |
|---|---|
| 송신 | 응용 프로그램이 보낸 데이터 단위 = UDP가 전달하는 데이터 단위 |
| 수신 | UDP 수신 버퍼에 저장된 데이터 단위 = 응용 프로그램이 받는 데이터 단위 |
| **결론** | **송신 응용과 수신 응용의 데이터 단위가 같다** (데이터 경계 유지) |

- UDP는 데이터 경계를 구분한다(**datagram**). `receive()`는 한 번에 **데이터그램(패킷) 하나**를 읽는다.
- ⚠ 데이터그램이 수신 버퍼(`DatagramPacket`의 배열)보다 크면 **버퍼 크기만큼만 읽고 나머지는 버린다**. 다음 `receive()`에서 나머지가 나오지 않는다.
- 따라서 응용 프로그램에서 데이터 경계를 구분하는 작업이 필요 없다.

→ 컴퓨터네트워크 [6-2 UDP와 체크섬](../../computer-network/week06-transport-layer/6-2-udp-and-checksum.md)

### 예제: UDP 데이터 경계

- 클라이언트: 키보드로 입력받은 문자열 하나를 데이터그램 하나로 보낸다. "quit"이면 종료한다.
- 서버: `receive()` 한 번에 하나씩 받아 번호와 함께 출력한다.

```text
[서버]                              [클라이언트]
Server socket created.              Enter Message(1): Hello
Waiting for incoming data...        Enter Message(2): This is James.
RX message(1): Hello                Enter Message(3): How are you?
RX message(2): This is James.       Enter Message(4): Good bye
RX message(3): How are you?
RX message(4): Good bye
```

- `send()` 4번이 `receive()` 4번으로 그대로 받아진다(강의 자료 실행 결과).
- → 코드 [`DataBoundaryClient_UDP` / `DataBoundaryServer_UDP`](code/README.md#udp-데이터-경계-예제)

---

## 정리

| 구분 | TCP | UDP |
|---|---|---|
| 전송 단위 | 바이트 스트림 | 데이터그램 |
| 데이터 경계 | 없음 | 있음 |
| `write()`/`send()` 1번 ↔ `read()`/`receive()` 1번 | 보장 안 됨 | 같다 |
| 응용이 할 일 | 구분자, 길이 정보(TLV) 등으로 경계를 직접 구현 | 없음 (단, 버퍼보다 큰 데이터는 잘린다) |
| 정해진 길이만큼 받기 | `read()` 반복, `readNBytes()`, `readFully()` | 해당 없음 |

---

[🏠 10주차 학습 가이드](README.md) · 다음: [10-2. TCP 소켓 종료 ▶](10-2-socket-close-and-half-close.md)
