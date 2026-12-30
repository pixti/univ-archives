# 7-3. 스트림 입출력과 에코 클라이언트

[🏠 7주차 학습 가이드](README.md) · [◀ 7-2. Socket 생성과 연결](7-2-socket-creation-and-connection.md) · 다음 주차: [9주차 TCP 서버와 UDP ▶](../week09-tcp-server-udp/README.md)

---

## 1. 입 · 출력 스트림 개설

- 소켓 객체를 만든 것만으로는 서버와 통신할 수 없다. 통신하려면 **응용 프로그램과 소켓을 연결하는 입 · 출력 스트림**을 만들어야 한다.

| 스트림 | 메소드 | 연결되는 곳 |
|---|---|---|
| 입력 스트림 | `getInputStream()` | 소켓의 **수신 버퍼** → 응용 프로그램 (데이터 읽어 오기) |
| 출력 스트림 | `getOutputStream()` | 응용 프로그램 → 소켓의 **송신 버퍼** (데이터 보내기) |

```java
Socket cliSocket = new Socket("www.naver.com", 80);
InputStream is = cliSocket.getInputStream();
OutputStream os = cliSocket.getOutputStream();
```

- 📝 새 통신용 소켓을 만들고 → `getInputStream()`, `getOutputStream()`을 해 준다. 자바의 스트림은 단방향이므로 둘 다 만들어야 한다.

### 응용 프로그램 버퍼

데이터를 송 · 수신하려면 응용 프로그램 쪽에도 버퍼(`readBuf`, `writeBuf`)가 필요하다. 소켓의 송신 · 수신 버퍼(운영체제)와는 다른 것이다.

```mermaid
flowchart LR
    subgraph APP["응용 프로그램"]
        wb["writeBuf"]
        rb["readBuf"]
    end
    subgraph SOCK["소켓 (운영체제)"]
        sb["송신 버퍼"]
        rcv["수신 버퍼"]
    end
    wb -->|"OutputStream.write()"| sb
    rcv -->|"InputStream.read()"| rb
    sb -->|"TCP 송신"| NET(("네트워크"))
    NET -->|"TCP 수신"| rcv
```

---

## 2. 데이터 송 · 수신

- 입 · 출력 스트림의 `read()`, `write()` 메소드로 송 · 수신한다.
- 데이터의 종류에 따라 **바이트 스트림** 또는 **문자 스트림**을 쓴다. 채팅처럼 문자열을 주고받으면 문자 스트림을 쓴다.
- 효율적인 입 · 출력을 위해 **버퍼 스트림**(Buffered Stream)을 쓴다.

### 바이트 단위 송 · 수신

```java
// 데이터 송신
Socket cliSocket = new Socket("www.naver.com", 80);
byte[] writeBuf = new byte[10];
writeBuf[0] = 0x11;                       // writeBuf에 전송할 데이터 저장
OutputStream os = cliSocket.getOutputStream();
os.write(writeBuf);

// 데이터 수신
Socket cliSocket = new Socket("www.naver.com", 80);
byte[] readBuf = new byte[1024];
int size;
InputStream is = cliSocket.getInputStream();
size = is.read(readBuf);                  // 실제로 읽은 바이트 수
```

📝 순수 통신에서, 그리고 컴퓨터 내부에서 데이터는 **2진수**로 오간다. `getInputStream()` · `getOutputStream()`은 "101010으로 보낼게요, 101010으로 받을게요"라는 뜻이다. 여러 글자(문장)를 주고받으려면 그 위에 문자 스트림과 버퍼 스트림을 씌운다.

### 문자 · 버퍼 스트림 (일반적인 스트림 입 · 출력 방식과 같다)

```java
BufferedReader br = new BufferedReader(
        new InputStreamReader(cliSocket.getInputStream()));
BufferedWriter bw = new BufferedWriter(
        new OutputStreamWriter(cliSocket.getOutputStream()));

bw.write("hello" + "\n");                 // 데이터 송신
bw.flush();                               // 스트림 안의 모든 데이터를 바로 전송

int x = br.read();                        // 서버로부터 문자 한 개 수신
String line = br.readLine();              // 서버로부터 한 행의 문자열 수신
```

| 층 | 클래스 | 단위 |
|---|---|---|
| 1 | `InputStream` / `OutputStream` (`getInputStream()` / `getOutputStream()`) | 바이트 (2진수) |
| 2 | `InputStreamReader` / `OutputStreamWriter` | 문자 ("문자로 주고받겠다") |
| 3 | `BufferedReader` / `BufferedWriter` | 버퍼 · 줄("문장 단위로 주고받겠다", 자바에서는 엔터 단위) |

📝 수업 설명 ★

- 키보드에서 `readLine()`(또는 `Scanner`)으로 읽으면 **엔터(줄바꿈)를 빼고** 순수 데이터만 읽는다. 그래서 송신할 때 일부러 `+ "\n"`을 붙여야 한다. 그래야 상대방이 `readLine()`으로 한 줄을 제대로 읽을 수 있다.
- `read()`로 문자를 한 개씩 받을 수도 있다.
- `flush()`를 하는 이유는 `BufferedWriter` 때문이다. `BufferedWriter`는 내부 버퍼가 **가득 차야만** 소켓 송신 버퍼로 복사한다. 가득 차지 않았다면 임시로 간직하고 있다. `flush()`는 "지금 당장 송신 버퍼에 복사해"라는 뜻이다. 응용 계층 → 버퍼 → 송신 사이에서 시간 차이가 생기므로 `flush()`로 바로 보낸다.

---

## 3. write()와 read()가 리턴한다는 것의 의미 ★

| 순서 | 동작 |
|---|---|
| ① | 응용 계층이 데이터를 준비한 뒤 `write()` 호출 |
| ② | 응용 프로그램 버퍼(`writeBuf`)의 데이터를 소켓 **송신 버퍼에 복사**한 뒤 `write()` 리턴 |
| ③ | TCP가 원격으로 데이터 송신 |
| ④ | (상대편) TCP가 원격으로부터 데이터를 받아 소켓 수신 버퍼에 저장 |
| ⑤ | `read()`를 호출하면 소켓 **수신 버퍼의 데이터를 응용 프로그램 버퍼(`readBuf`)로 복사** |

```mermaid
sequenceDiagram
    participant A as 송신 응용 (writeBuf)
    participant SB as 송신 버퍼
    participant RB as 수신 버퍼 (상대)
    participant B as 수신 응용 (readBuf)
    A->>SB: ① write() 호출
    SB-->>A: ② 복사 완료 → write() 리턴
    SB->>RB: ③ ④ TCP 전송 (응용과 따로 진행)
    B->>RB: ⑤ read() 호출
    RB-->>B: 수신 버퍼 → readBuf 복사 → read() 리턴
```

- `write()` 리턴 = 응용 프로그램 버퍼에서 소켓 송신 버퍼로 **복사 완료**. 수신자에게 데이터 전송 완료를 **보장하지 않는다**.
- `read()` 리턴 = 소켓 수신 버퍼에서 응용 프로그램 버퍼로 **복사 완료**.

📝 버퍼가 가득 차거나 비어 있으면

- 송신 버퍼가 가득 찬 상태에서 `write()`를 호출하면, 송신 버퍼가 빌 때까지 **기다린다**(블로킹). 10바이트를 쓰고 싶은데 9바이트만 비어 있다면 10바이트가 빌 때까지 기다렸다가 복사를 다 하고 나서야 `write()`가 리턴한다.
- `read()`도 수신 버퍼에 데이터가 없으면 바로 리턴하지 않고, 데이터가 들어올 때까지 계속 기다린다.

📝 최악의 경우: 양쪽 버퍼가 모두 가득 차면

- 상대방이 계속 보내는데 내 수신 버퍼가 가득 차면, 수신 윈도우(rwnd) 0이 상대에게 전달된다. 상대는 더 보내지 못하고 송신 버퍼가 계속 찬다.
- 송신 · 수신 버퍼가 모두 가득 차면 데이터를 안 보내는데, 뭔가를 보내야 ACK가 온다. 그래서 실제 TCP에서는 송신자가 **한 번씩 물어본다**("수신 버퍼 비었니?"). 답변으로 ACK를 돌려주고, 진짜 가득 찼으면 여유가 없다고 답한다.
- → 컴퓨터네트워크 [9-3 흐름 제어](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#1-흐름-제어-flow-control)(rwnd)와 [TCP 타이머의 종류](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#2-tcp-타이머의-종류)(지속 타이머)

### 데이터가 없는데도 read()가 리턴하는 경우: 연결 종료 ★

- `read()`는 데이터가 있으면 리턴하고, 없으면 수신 버퍼에서 기다린다. 그런데 데이터가 없어도 리턴하는 경우가 있다. **상대방과 TCP 연결이 끊어졌을 때**이다.
- 상대 응용 계층이 `close()`로 종료하면 → 상대 TCP가 내 TCP에게 알리고(FIN) → 내 TCP가 응용 계층의 `read()`에 전달한다.
- `read()`가 **-1**을 리턴하면 "끊어졌네, 나도 종료해야겠네" 하고 나도 `close()`한다.
- 내가 종료했을 때는 알 수 있지만, **상대방이 종료했을 때 알 수 있는 방법은 이 리턴 값(-1)밖에 없다**.
- → 컴퓨터네트워크 [9-3 연결 종료](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-종료)

---

## 4. 참고: OutputStream · InputStream 메소드

| `OutputStream` 메소드 | 설명 |
|---|---|
| `abstract void write(int data)` | 단일 바이트 전송 (`data`의 가장 낮은 바이트) |
| `void write(byte[] data)` | 바이트 배열 전송 |
| `void write(byte[] data, int offset, int length)` | `data[offset]`부터 `length` 바이트 전송 |
| `void flush()` | 버퍼에 있는 데이터를 출력 스트림 바깥으로 전송 |
| `void close()` | 스트림 종료 |

| `InputStream` 메소드 | 설명 |
|---|---|
| `abstract int read()` | 단일 바이트 수신. 받은 바이트는 반환된 정수의 최하위 바이트에 저장 |
| `int read(byte[] data)` | `data.length`만큼(또는 스트림 끝까지) 수신해 `data`에 저장. 실제로 읽은 바이트 수를 반환 |
| `int read(byte[] data, int offset, int length)` | `data[offset]`부터 최대 `length` 바이트 수신 |
| `int available()` | 지금 블로킹 없이 읽을 수 있는 바이트 수 |
| `void close()` | 스트림 종료 |

> ⚠ **주의:** 슬라이드에는 `abstract void read()`라고 되어 있지만 실제 선언은 `public abstract int read()`이다. 읽은 바이트(0 \~ 255)를 `int`로 돌려주고, 연결이 끝나면 -1을 돌려준다.

> ⚠ **주의:** 슬라이드의 "read()는 TCP 연결 종료 시 -1(null) 반환"은 두 메소드를 섞어 쓴 표현이다. `InputStream.read()`와 `BufferedReader.read()`는 **-1**, `BufferedReader.readLine()`은 **`null`** 을 돌려준다. 에코 서버가 `while ((readBuf = br.readLine()) != null)`로 반복하는 이유이다.

> 💡 **참고:** `read(byte[] data)`는 `data.length`를 **최대** 길이로 쓸 뿐, 그만큼 다 채워질 때까지 기다리지는 않는다. TCP는 메시지 경계가 없는 바이트 스트림이므로 한 번의 `write()`가 여러 번의 `read()`로 나뉘어 도착할 수도 있다. 그래서 반환값(`size`)을 꼭 확인한다. → 컴퓨터네트워크 [9-1 바이트 스트림과 메시지 경계](../../computer-network/week09-tcp-control/9-1-tcp-overview-and-segment.md#바이트-스트림과-메시지-경계)

---

## 5. 소켓 종료

데이터 송 · 수신을 마친 뒤 소켓을 닫는다.

```java
Socket cliSocket = new Socket("www.naver.com", 80);
cliSocket.close();
```

- 소켓을 닫으면 그 소켓에서 얻은 입 · 출력 스트림도 함께 닫힌다.

---

## 6. 에코 클라이언트 프로그램

| 쪽 | 하는 일 |
|---|---|
| 클라이언트 | 키보드로 데이터를 입력받아 서버에게 전송 |
| 서버 | 데이터를 받아 그대로 다시 클라이언트에게 반환 |
| 반복 | 위 과정을 반복하고, `"quit"`을 입력하면 종료 |

- 코드: `EchoClient_TCP.java`. **`EchoServer_TCP.java`를 먼저 실행한 뒤** 클라이언트를 실행한다.

```mermaid
sequenceDiagram
    participant K as 키보드
    participant C as EchoClient_TCP
    participant S as EchoServer_TCP
    C->>S: new Socket("localhost", 5000) → Connection successful
    loop "quit"이 아닐 때까지
        K->>C: keyInput.readLine()
        C->>S: bw.write(문장 + "\r\n"), bw.flush()
        S->>C: 받은 문장을 그대로 write
        C->>C: br.readLine() → "RX Message: ..." 출력
    end
    C->>S: "quit" 전송 후 cliSocket.close()
```

📝 코드 설명

- `String host = "localhost"; cliSocket = new Socket(host, 5000);`: 통신용 소켓을 만든다. 파라미터는 서버의 IP와 서버의 포트 번호이다.
- `localhost`는 DNS가 `127.0.0.1`(루프백 주소)을 돌려준다. PC 안에서 혼자 테스트하고 싶을 때 쓴다. 데이터가 외부로 빠져나가지 않고 내 컴퓨터 안에서만 동작한다.
- `new BufferedReader(new InputStreamReader(is))`: 2진수를 받아서 문자로 바꾸고 버퍼 처리한다. `OutputStreamWriter`는 "문자로 해 주세요"이다.
- `System.in`은 표준 입력(키보드), `System.out`은 표준 출력(모니터)이다.
- 쓰레드가 없으므로 **보내고 → 받고 → 보내고 → 받고**를 순차적으로 한다. 서버의 답을 받기 전에는 다음 입력을 받지 않는다.

코드 전체와 실제 실행 결과(클라이언트 · 서버 화면)는 [예제 코드 README의 에코 클라이언트와 서버](code/README.md#에코-클라이언트와-서버-echoclient_tcp--echoserver_tcp)에 있다.

```text
Connection successful
Input Message: Hello
RX Message: Hello
Input Message: This is James.
RX Message: This is James.
Input Message: quit
```

---

## 컴퓨터네트워크 원리 ↔ 자바 소켓 대조 (흐름 제어와 버퍼)

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 융합프로젝트 (자바 소켓 코드) | 연결 포인트 |
|---|---|---|---|
| ★ 흐름 제어 | `rwnd` = 수신 버퍼 − (받음 − 읽음), `rwnd = 0`이면 송신 중지 ([9-3 흐름 제어](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#1-흐름-제어-flow-control)) | `write()` = 송신 버퍼로 복사, `read()` = 수신 버퍼에서 복사 | 수신 응용이 `read()`를 안 하면 `rwnd`가 0이 되고, 송신 버퍼가 차서 상대의 `write()`가 **블로킹**된다. |
| 소켓 옵션 전 설정 | 3-way 핸드셰이크(SYN)에서 윈도우 크기 등을 교환 | 빈 `new Socket()` → 옵션 설정 → `connect()` ([7-2](7-2-socket-creation-and-connection.md#3-socket-클래스-생성자)) | `new Socket(host, port)`는 만들자마자 연결하므로 연결 전 옵션을 줄 수 없다. |

---

## 종합 연습문제

### 문제 1. `write()`와 `read()`의 리턴 · `flush()`

> ① `out.write(data)`가 리턴했다. 상대가 데이터를 받았다고 할 수 있는가?
> ② 송신 버퍼가 가득 찬 상태에서 `write()`를 호출하면? 수신 버퍼가 빈 상태에서 `read()`를 호출하면?
> ③ `BufferedWriter`로 `"hello\n"`을 썼는데 상대가 받지 못한다. 무엇을 빠뜨렸는가?

<details><summary><b>정답 보기</b></summary>

① **할 수 없다.** `write()` 리턴은 응용 버퍼의 데이터를 소켓 **송신 버퍼로 복사 완료**했다는 뜻일 뿐이다.
② 둘 다 **기다린다(블로킹)**. `write()`는 송신 버퍼에 자리가 날 때까지, `read()`는 데이터가 들어올 때까지(또는 연결이 끊길 때까지) 대기한다.
③ **`flush()`** (버퍼 출력 스트림은 버퍼가 차거나 `flush()` / `close()`해야 실제로 내보낸다.)

</details>

<details><summary><b>풀이 보기</b></summary>

```text
write() → [응용 버퍼 → 송신 버퍼 복사] → 리턴     (실제 전송은 TCP가 따로 진행)
read()  → [수신 버퍼 → 응용 버퍼 복사] → 리턴
```

| 호출 | 버퍼 상태 | 결과 |
|---|---|---|
| `write()` | 송신 버퍼에 자리 있음 | 복사하고 **바로 리턴** |
| `write()` | 송신 버퍼 **가득 참** | 자리가 날 때까지 **대기** (TCP가 보내고 ACK를 받아 비워야 함) |
| `read()` | 수신 버퍼에 데이터 있음 | 있는 만큼(최대 요청 크기) 복사하고 리턴 |
| `read()` | 수신 버퍼 **비어 있음** | 데이터가 올 때까지 **대기**. 상대가 끊으면(FIN) `−1`(`readLine()`은 `null`) 리턴 |

- 상대가 받았는지 응용이 알려면 프로토콜에 **응답 메시지**를 넣어야 한다([6-2 프로토콜 설계](../week06-socket-overview/6-2-protocol-design.md)).
- `BufferedWriter`는 성능을 위해 자기 버퍼에 모았다가 가득 차거나 `flush()` · `close()`할 때 소켓으로 넘기므로, 작은 메시지를 보낸 뒤에는 반드시 `flush()`를 호출한다.

</details>

### 문제 2. [네트워크 연계] 읽지 않는 서버와 흐름 제어

> 서버가 연결을 `accept()`한 뒤 `read()`를 전혀 호출하지 않는다. 서버의 수신 버퍼는 4,000바이트이고 클라이언트는 1,000바이트씩 계속 `write()`한다.
> ① 수신 버퍼가 가득 찼을 때 서버가 알리는 `rwnd`는?
> ② 그 뒤 클라이언트 프로그램에서는 어떤 일이 생기는가?
> ③ 클라이언트의 `write()`가 리턴되었다는 것은 서버가 데이터를 받았다는 뜻인가?

<details><summary><b>정답 · 풀이 보기</b></summary>

① **`rwnd = 0`** (`4000 − (4000 − 0)`)
② 클라이언트 TCP는 더 보내지 못하고, 보내지 못한 데이터가 **송신 버퍼**에 쌓인다. 송신 버퍼까지 가득 차면 클라이언트의 `write()`가 **블로킹**된다(리턴되지 않는다).
③ **아니다.** `write()` 리턴은 데이터가 **송신 버퍼로 복사 완료**되었다는 뜻이다.

- `rwnd` = 수신 버퍼 크기 − (받은 바이트 − 응용이 읽은 바이트).
- `rwnd = 0`이면 송신 측 TCP는 영속 타이머(Persistence Timer)로 윈도우가 다시 열렸는지 확인한다.
- 서버가 `read()`를 호출해 수신 버퍼를 비우면 `rwnd`가 커져 전송이 재개되고, 클라이언트의 `write()`도 리턴된다.

</details>

### 문제 3. O / X 함정 확인

> 1. TCP 옵션을 바꾸려면 빈 `Socket()`을 만든 뒤 옵션을 설정하고 `connect()`한다.
> 2. `write()`가 리턴하면 상대방 응용이 데이터를 이미 수신한 것이다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 |
|:-:|:-:|
| **O** | **X** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | O | 버퍼 크기 같은 옵션은 3-way 핸드셰이크 때 쓰이므로 `connect()` 전에 바꿔야 한다. 그래서 빈 `new Socket()` → 옵션 설정 → `connect()` 방식을 사용한다. | |
| 2 | X | `write()` 리턴은 송신 버퍼로 복사가 끝났다는 뜻이며, 실제 네트워크 전송은 TCP가 별도로 수행한다. | `write()` 리턴은 소켓 **송신 버퍼로 복사 완료**를 뜻한다. |

</details>

---

[🏠 7주차 학습 가이드](README.md) · [◀ 7-2. Socket 생성과 연결](7-2-socket-creation-and-connection.md) · 다음 주차: [9주차 TCP 서버와 UDP ▶](../week09-tcp-server-udp/README.md)
