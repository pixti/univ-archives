# 10-2. TCP 소켓 종료: close()와 Half-Close

[🏠 10주차 학습 가이드](README.md) · [◀ 10-1. 데이터 경계](10-1-data-boundary.md) · 다음: [10-3. 데이터 직렬화 ▶](10-3-serialization-and-packet.md)

---

## 1. 소켓 종료의 두 가지 방법

**소켓 종료**: 소켓과 관련된 모든 자원을 운영체제에 반환하는 것이다.

| 구분 | 강제적인 종료 (Abortive, Ungraceful) | 일반적인 종료 (Normal, Orderly, Graceful) |
|---|---|---|
| 메소드 | `close()` | `shutdownInput()` · `shutdownOutput()` (마지막에 `close()`) |
| 다른 이름 | | **Half-Close** |
| 호출 주체 | 서버 · 클라이언트 관계없이 호출 가능 | 서버 · 클라이언트 관계없이 호출 가능 |
| 끊는 범위 | 입력 · 출력 스트림 **모두** | 입력 또는 출력 중 **한쪽만** 선택 |

📝 `close()`는 input, output, 소켓을 다 끝낸다. `shutdownInput()`은 "input만 끊어 주세요"(수신 불가, 송신 가능), `shutdownOutput()`은 "output만 끊어 주세요"(송신 불가, 수신 가능)이다.

> 💡 **참고:** "강제적인 종료"는 강의 자료의 용어이다. `close()`도 TCP 수준에서는 FIN을 보내는 정상적인 종료 절차를 밟는다(아래 절차 참고). "강제적"이라는 말은 **응용 입장에서 아직 받을 데이터가 있어도 더는 읽을 수 없게 된다**는 뜻으로 이해하면 된다. 수신 버퍼에 읽지 않은 데이터가 남은 채로 `close()`하면 운영체제가 FIN 대신 RST를 보낼 수도 있다.

---

## 2. 강제적인 종료: close()

`close()`를 호출하면 소켓 사용을 완전히 끝낸다.

- 입력 · 출력 스트림을 모두 종료한다. 더 이상 데이터를 주고받을 수 없다(`read()`, `write()` 호출 불가).
- 서버와 클라이언트 사이의 TCP 연결을 종료한다.
- 소켓 관련 자원을 운영체제에 반환한다.

### 종료 절차 (클라이언트가 먼저 close() 호출)

```mermaid
sequenceDiagram
    participant CA as 클라이언트 응용
    participant CT as 클라이언트 TCP
    participant ST as 서버 TCP
    participant SA as 서버 응용
    CA->>CT: ① close() (입·출력 스트림 종료)
    CT->>ST: ② FIN
    ST->>CT: ③ ACK
    SA->>ST: ④ read()
    ST-->>SA: NULL(EOF) 반환
    SA->>ST: ⑤ close() (입·출력 스트림 종료)
    ST->>CT: ⑥ FIN
    CT->>ST: ⑦ ACK
    Note over CT,ST: ⑧ TCP 연결 · 소켓 종료, 자원 반환
```

| 단계 | 주체 | 동작 |
|---|---|---|
| ① | 클라이언트 응용 | 더 보낼 데이터가 없어 `close()` 호출. 호출과 동시에 입 · 출력 스트림 모두 종료. 소켓 송신 버퍼 해제(더 이상 전송 불가). **수신 버퍼는 아직 해제되지 않음** |
| ② | 클라이언트 TCP | 서버 TCP에 **FIN** 전송("더 이상 보낼 데이터 없음") |
| ③ | 서버 TCP | FIN을 받고 **ACK** 응답("알았음") |
| ④ | 서버 응용 | `read()` 호출 → TCP가 더 받을 데이터가 없음을 알리려고 **NULL(EOF)** 반환. 응용은 반환값으로 클라이언트가 종료를 진행했음을 안다. |
| ⑤ | 서버 응용 | 더 보낼 데이터가 없어 `close()` 호출 |
| ⑥ | 서버 TCP | 클라이언트 TCP에 **FIN** 전송 |
| ⑦ | 클라이언트 TCP | FIN을 받고 **ACK** 응답 |
| ⑧ | 양쪽 | TCP 연결과 소켓이 종료되고 자원 반환 |

💡 **참고:** "NULL(EOF)"은 메소드에 따라 다르게 나타난다. `BufferedReader.readLine()`은 `null`, `InputStream.read()`는 `-1`, `DataInputStream.readInt()`/`readFully()`는 `EOFException`이다.

→ 컴퓨터네트워크 [9-3 연결 종료](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-종료) (FIN/ACK 4단계, half close, TIME_WAIT)

### close()의 문제점

- `close()`를 호출한 뒤에는 더 이상 데이터를 받을 수 없다(`read()` 호출 불가).
- 상대방이 보낸 데이터는 TCP 전송 동작으로 **내 수신 버퍼까지는 도착하지만**, `read()`를 호출할 수 없어 **응용 계층은 받지 못한다**.

```mermaid
sequenceDiagram
    participant CA as 클라이언트 응용
    participant CT as 클라이언트 TCP
    participant ST as 서버 TCP
    participant SA as 서버 응용
    CA->>CT: close() (입·출력 스트림 종료)
    CT->>ST: FIN
    ST->>CT: ACK
    SA->>ST: write() · write() (아직 보낼 데이터가 있음)
    ST->>CT: DATA
    CT-xCA: ✕ 응용으로 전달 안 됨 (read() 호출 불가)
    SA->>ST: close() (입·출력 스트림 종료)
    ST->>CT: FIN
    CT->>ST: ACK
```

📝 C가 `close()`하면 C는 송신도 수신도 안 된다. S가 아무리 C에게 데이터를 보내도 C의 TCP까지는 오지만 TCP에서 응용 계층으로 전달되지 않는다.

**해결 방법**: 더 보낼 데이터가 없을 때 **출력 스트림만 종료하고 입력 스트림은 유지**한다 → Half-Close(`shutdownOutput()`).

---

## 3. 일반적인 종료: Half-Close

`shutdownInput()` / `shutdownOutput()`으로 입력 · 출력 스트림(TCP 연결의 한 방향)을 **선택적으로** 종료한다.

- 자원은 반환하지 않는다. 연결 해제와 소켓 완전 종료가 아니므로 **마지막에 반드시 `close()`를 호출**해야 운영체제에 자원이 반환된다.

| 메소드 | 동작 | 상대에게 FIN? |
|---|---|---|
| `void shutdownInput()` | 소켓 입력 스트림 종료(더 이상 수신 불가). 수신 버퍼에서 응용 버퍼로 데이터를 가져오지 못한다. 이후 `read()`는 **NULL(EOF)** 반환. 상대가 보낸 데이터는 수신 버퍼에서 받은 뒤 **폐기**한다. | **보내지 않는다.** TCP 연결 종료 동작 없이 내부적으로만 처리 |
| `void shutdownOutput()` | 소켓 출력 스트림 종료(더 이상 송신 불가). 응용 버퍼의 데이터를 송신 버퍼로 넘기지 못한다. | **보낸다.** 송신 버퍼에 남은 데이터를 다 보낸 뒤 FIN-ACK 절차 진행 |

📝 `shutdownInput()`은 TCP 연결을 끊지 않는다(FIN-ACK 절차를 진행하지 않는다). `shutdownOutput()`은 그쪽 방향에서만 연결 종료를 진행하며 FIN-ACK를 한다.

| 비교 | `close()` | `shutdownOutput()` |
|---|---|---|
| 입력 스트림 | 종료 | **유지** (계속 `read()` 가능) |
| 출력 스트림 | 종료 | 종료 |
| TCP 연결 | 종료 | 내 → 상대 방향만 종료 (FIN 전송) |
| 자원 반환 | 한다 | 안 한다 → 나중에 `close()` 필요 |

### 종료 절차 (클라이언트가 shutdownOutput() 먼저 호출)

```mermaid
sequenceDiagram
    participant CA as 클라이언트 응용
    participant CT as 클라이언트 TCP
    participant ST as 서버 TCP
    participant SA as 서버 응용
    CA->>CT: shutdownOutput() (출력 스트림만 종료)
    CT->>ST: FIN
    ST->>CT: ACK
    SA->>ST: read()
    ST-->>SA: NULL 반환
    SA->>ST: write() · write() (남은 데이터)
    ST->>CT: DATA
    CA->>CT: read() · read() (데이터를 받을 수 있다)
    SA->>ST: close() (입·출력 스트림 종료)
    ST->>CT: FIN
    CT->>ST: ACK
    CA->>CT: read()
    CT-->>CA: NULL 반환
    CA->>CT: close() (소켓 종료)
```

📝 수업 중 설명을 대화로 옮기면 다음과 같다.
- C: `shutdownOutput()` "나 너에게 보낼 데이터가 없어." (FIN · ACK)
- S: `read()` → null "그래? 나는 너한테 보낼 데이터가 있는데?" `write()`로 데이터를 보낸다.
- C: `read()` "그래, 받았어."
- S: "아, 이제 보낼 게 없네." `close()` (FIN · ACK)
- C: `read()` → null "아, 나도 종료함." `close()`

### 상황별 종료 순서

| 상황 | 순서 |
|---|---|
| **내가 먼저 종료**(더 보낼 데이터가 없음) | ① `shutdownOutput()`으로 출력 스트림만 종료 → ② `read()`가 NULL(EOF)이 될 때까지 반복 수신 → ③ `close()` |
| **상대가 먼저 종료**(`shutdownOutput()` 전에 `read()`가 NULL) — 정상 종료 | ① 남은 데이터 전송 → ② `close()` |
| **비정상 종료**(통신 중 에러, 상대가 `close()` 없이 비정상 종료하여 Connection reset) | ① 바로 `close()` |

```java
commSocket.shutdownOutput();                       // 출력 스트림 종료
while ((readBuf = br.readLine()) != null) {        // 데이터 반복 수신 및 출력
    System.out.println("RX Message: " + readBuf);
}
commSocket.close();                                // 소켓 종료
```

---

## 4. 소켓 종료 확인 방법

| 구분 | 원인 | TCP 수준 | 응용 계층에서 보이는 것 |
|---|---|---|---|
| **정상 종료** | 상대가 `close()` 또는 `shutdownOutput()` 호출 | 상대 TCP가 **FIN** 전송, 내 TCP가 FIN 수신 | `read()`가 **NULL, -1, EOF** 반환 |
| **비정상 종료** | 상대가 강제로 종료되거나 소켓이 예기치 않게 닫힘 | 상대 TCP가 **RST**(Reset) 전송, 내 TCP가 RST 수신 | **예외**(`SocketException`) 발생 |

📝 정상적인 종료는 `read()`로 알 수 있다. 비정상적인 종료는 끝났지만 FIN-ACK가 오지 않으므로 `read()`로는 모르고, `try-catch`의 예외(`SocketException`)로 파악한다.

→ 컴퓨터네트워크 [9-3 연결 리셋 (RST)](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-리셋-rst)

```java
try (Socket socket = new Socket("example.com", 8080)) {
    InputStream in = socket.getInputStream();
    byte[] buffer = new byte[1024];
    int n;
    while ((n = in.read(buffer)) != -1) {          // 강의 자료: != NULL
        System.out.println("읽은 바이트 수: " + n);
    }
    System.out.println("상대방이 정상적으로 연결을 종료했습니다.");   // read() == -1 시점
} catch (SocketException e) {
    if (e.getMessage().contains("Connection reset")) {
        System.out.println("연결이 리셋되었습니다 (RST 수신).");
    } else if (e.getMessage().contains("Broken pipe")) {
        System.out.println("상대방이 닫힌 상태에서 write 시도함.");
    } else {
        System.out.println("소켓 예외: " + e);
    }
} catch (IOException e) {
    e.printStackTrace();
}
```

> ⚠ **주의:** 강의 자료의 코드는 `while ((n = in.read(buffer)) != NULL)`로 되어 있다. 자바에는 `NULL`이 없고(소문자 `null`도 `int`와 비교할 수 없다), `InputStream.read(byte[])`는 스트림 끝에서 **`-1`을** 반환하므로 `!= -1`로 써야 컴파일된다. "NULL(EOF)"은 개념상의 표현이다.

💡 **참고:** 예외 메시지 문자열("Connection reset", "Broken pipe")은 운영체제 · JDK 버전에 따라 다를 수 있다. Windows에서는 "Connection reset by peer"나 "An established connection was aborted..." 같은 메시지가 나오기도 한다.

### 나의 소켓 상태 확인: isConnected() · isClosed()

★ 두 메소드는 **상대방이 아닌 로컬(내) 소켓**의 상태를 반환한다.

| 메소드 | 반환하는 것 | 상대방에 의한 종료 |
|---|---|---|
| `isConnected()` | 로컬 소켓이 상대방과 **연결을 한 적이 있는지** | 무관 (상대가 끊어도 계속 `true`) |
| `isClosed()` | 로컬에서 **`close()`를 호출했는지** | 무관 (상대가 끊어도 내가 `close()` 안 했으면 `false`) |

📝 `isConnected()`는 "나 상대방과 연결해 봤었니?"이다. 지금 연결되어 있는지 끊어졌는지의 현재 상태를 반환하는 것이 아니다. `isClosed()`는 "나 `close()` 호출했었다"이다. 연결이 끊어진 것인지는 모른다.

⚠ **잘못 사용한 예**: `isClosed()`로 상대와의 TCP 연결 상태를 알 수 있다고 착각한 코드이다. 상대가 연결을 끊어도 `isClosed()`는 `false`이므로 반복문이 끝나지 않는다.

```java
// 서버
Socket commSocket = listenSocket.accept();        // 새로운 클라이언트 접속
while (!(commSocket.isClosed())) {                 // ❌ 클라이언트 접속 동안 계속 확인 (안 됨)
    // 클라이언트와 데이터 송·수신
}

// 클라이언트
Socket cliSocket = new Socket(host, 5000);         // 서버 접속
while (!(cliSocket.isClosed())) {                  // ❌ 서버 접속 동안 계속 확인 (안 됨)
    // 서버와 데이터 송·수신
}
```

상대의 종료는 `read()`의 반환값(NULL/-1/EOF)과 예외로 판단해야 한다.

---

## 5. 예제: 강제적인 종료 vs 일반적인 종료

두 예제 모두 서버는 같은 `EchoServerClose_TCP`이다. 서버는 받은 문자열을 되돌려 주다가, 클라이언트가 출력을 닫으면(`readLine()`이 `null`) **"Good bye"를 보내고** `close()`한다.

| 예제 | 클라이언트 | quit 입력 후 | "Good bye" 수신 |
|---|---|---|---|
| 강제적인 종료 | `EchoClientClose_TCP` | `close()` 호출 | **못 받는다** |
| 일반적인 종료 | `EchoClientHalfClose_TCP` | `shutdownOutput()` → `null`까지 수신 → `close()` | **받는다** |

```text
[강제적인 종료 - 클라이언트]           [일반적인 종료 - 클라이언트]
Input Message: Hello                  Input Message: Hello
RX Message: Hello                     RX Message: Hello
Input Message: This is James.         Input Message: This is James.
RX Message: This is James.            RX Message: This is James.
Input Message: quit                   Input Message: quit
Socket closing                        RX Message: Good bye
                                      Socket closing
```

→ 코드와 실제 실행 결과 [`EchoServerClose_TCP` / `EchoClientClose_TCP` / `EchoClientHalfClose_TCP`](code/README.md#강제적인-종료-예제)

> ⚠ **주의:** 강의 자료의 설명에는 "서버: quit 수신 후 Good bye 전송"이라고 되어 있지만, 두 클라이언트 모두 `quit`을 입력하면 **서버에 보내지 않고** 바로 반복문을 빠져나온다. 서버는 `quit`이 아니라 `readLine()`의 **`null`**(클라이언트의 FIN)을 보고 반복문을 끝낸 뒤 "Good bye"를 보낸다. 실행 결과의 서버 화면에도 `RX: quit`은 찍히지 않는다.

---

## 정리

- `close()`: 입 · 출력 모두 종료, 연결 종료, 자원 반환. 그 뒤로는 상대가 보낸 데이터를 응용이 읽을 수 없다.
- `shutdownOutput()`: 출력만 종료하고 FIN을 보낸다. 입력은 유지되므로 상대가 보낸 남은 데이터를 끝까지 받을 수 있다. 마지막에 `close()`.
- `shutdownInput()`: 입력만 종료. FIN을 보내지 않는다(내부 처리). 이후 도착한 데이터는 버린다.
- 정상 종료(FIN)는 `read()`의 NULL/-1/EOF로, 비정상 종료(RST)는 `SocketException`으로 안다.
- `isConnected()`, `isClosed()`는 **내 소켓**의 이력만 알려 준다. 상대와의 연결 상태 확인에 쓰면 안 된다.

---

## 컴퓨터네트워크 원리 ↔ 자바 소켓 대조 (연결 종료)

| 개념 | 🌐 컴퓨터네트워크 (원리) | 🔌 융합프로젝트 (자바 소켓 코드) | 연결 포인트 |
|---|---|---|---|
| ★ FIN과 half close | FIN도 순서 번호 1 소비, `FIN_WAIT` · `CLOSE_WAIT`에서 한쪽만 닫힌 상태 ([9-3](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-종료)) | `shutdownOutput()` = FIN 전송, 상대 `read()` = **−1** (`readLine()` `null`, `readFully()` `EOFException`) | `−1`(EOF)은 "상대의 FIN을 받았다"는 뜻이다. |
| ★ RST | 비정상 종료 · 모르는 연결에 대한 리셋 ([9-3](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-리셋-rst)) | RST 수신 시 **`SocketException`**, `SO_LINGER(true, 0)`으로 `close()`하면 RST 전송 ([10-4](10-4-socket-options.md#3-so_linger-소켓-종료-지연)) | FIN = 정상 종료(`−1`/EOF), RST = 비정상 종료(`SocketException`)로 구분한다. |

---

## 종합 연습문제

### 문제 1. 소켓 종료 · Half-Close · 종료 감지

> 클라이언트가 파일을 다 보낸 뒤 서버의 "수신 완료" 응답을 받으려 한다.
> ① 클라이언트가 파일을 보내고 바로 `close()`하면 어떤 문제가 생기는가?
> ② 어떻게 해야 하는가? 서버는 파일의 끝을 어떻게 아는가?
> ③ `shutdownInput()`과 `shutdownOutput()` 중 FIN을 보내는 것은?
> ④ 상대가 정상 종료(FIN)했을 때 다음 세 메소드의 반환값 또는 발생하는 예외를 쓰라: (가) `InputStream.read()`  (나) `BufferedReader.readLine()`  (다) `DataInputStream.readFully(buf)`. 비정상 종료(RST)일 때는?
> ⑤ `while (!socket.isClosed()) { ... }`로 상대의 종료를 감지하려는 코드의 문제는?

<details><summary><b>정답 보기</b></summary>

① `close()`는 입력 · 출력을 **모두** 닫으므로 서버의 응답을 **받을 수 없다**(닫힌 소켓에 온 데이터로 RST가 갈 수 있음).
② 파일을 다 보낸 뒤 **`shutdownOutput()`**(Half-Close)으로 출력만 닫는다. FIN이 가서 서버의 `read()`가 **`−1`(EOF)** 을 반환하므로 서버는 파일의 끝을 안다. 클라이언트는 입력 스트림이 열려 있으므로 응답을 끝까지 읽은 뒤 `close()`한다.
③ **`shutdownOutput()`**
④ 정상 종료(FIN): (가) **`−1`**  (나) **`null`**  (다) **`EOFException`** / 비정상 종료(RST): 모두 **`SocketException`**
⑤ `isClosed()`는 **내가 `close()`를 호출했는지**만 알려 준다. 상대가 끊어도 `false`이므로 반복문이 끝나지 않는다.

</details>

<details><summary><b>풀이 보기</b></summary>

**메소드별 비교**

| 메소드 | 동작 | FIN | 이후 받기 |
|---|---|:-:|:-:|
| `close()` | 입력 · 출력 · 소켓 모두 종료 | 보냄 | X |
| `shutdownOutput()` | 출력만 종료, 송신 버퍼 남은 데이터 전송 후 FIN | **보냄** | **O** |
| `shutdownInput()` | 입력만 종료, 이후 `read()`는 EOF, 받은 데이터 폐기 | **안 보냄** | X |

**상대 종료 방식별 반환 · 예외**

| 상대의 종료 | 세그먼트 | `read()` | `readLine()` | `readInt()` · `readFully()` |
|---|:-:|:-:|:-:|:-:|
| 정상 (`close()` · `shutdownOutput()`) | FIN | **−1** | **`null`** | **`EOFException`** |
| 비정상 (강제 종료, `SO_LINGER(true, 0)`) | RST | `SocketException` | `SocketException` | `SocketException` |

- `read()` · `readLine()`은 "더 없음"을 특별한 반환값으로 알리고, `readInt()` · `readFully()`는 정해진 바이트를 다 채우지 못하고 끝났으므로 `EOFException`을 던진다.
- `isConnected()` · `isClosed()`는 로컬 소켓의 이력일 뿐 상대와의 현재 연결 상태가 아니므로, 반복 조건은 반드시 `read()`의 반환값(`−1` · `null`)으로 정한다.

</details>

### 문제 2. [네트워크 연계] 소켓 호출과 TCP 세그먼트 추적

> 클라이언트(ISN `3000`)가 `new Socket(서버, 9000)`으로 서버(ISN `8000`)에 접속한다. 이어서 `"Hello"`(5바이트)를 `write()`하고 `shutdownOutput()`을 호출한다. 서버는 FIN을 받은 뒤 `"OK"`(2바이트)를 보내고 `close()`한다. 데이터 세그먼트는 ACK를 따로 받는다.
> ① 각 세그먼트의 Seq와 ACK 번호를 순서대로 쓰라.
> ② 서버의 `accept()`가 리턴되는 시점과 클라이언트의 `new Socket()`이 리턴되는 시점은?
> ③ 서버의 `read()`가 `−1`을 반환하게 만드는 세그먼트는?
> ④ `TIME_WAIT`에 들어가는 쪽은?

<details><summary><b>정답 보기</b></summary>

①

| # | 방향 | 소켓 호출 | 세그먼트 | Seq | ACK |
|:-:|:-:|---|---|:-:|:-:|
| 1 | C → S | `new Socket()` | SYN | 3000 | - |
| 2 | S → C | (운영체제) | SYN + ACK | 8000 | 3001 |
| 3 | C → S | (운영체제) | ACK | 3001 | 8001 |
| 4 | C → S | `write("Hello")` | 데이터 5바이트 | 3001 | 8001 |
| 5 | S → C | (운영체제) | ACK | 8001 | 3006 |
| 6 | C → S | `shutdownOutput()` | FIN | 3006 | 8001 |
| 7 | S → C | (운영체제) | ACK | 8001 | 3007 |
| 8 | S → C | `write("OK")` | 데이터 2바이트 | 8001 | 3007 |
| 9 | C → S | (운영체제) | ACK | 3007 | 8003 |
| 10 | S → C | `close()` | FIN | 8003 | 3007 |
| 11 | C → S | (운영체제) | ACK | 3007 | 8004 |

② 클라이언트의 `new Socket()`은 **SYN+ACK(2번)를 받고 ACK(3번)를 보낸 뒤** 리턴한다. 서버의 `accept()`는 핸드셰이크가 끝나 accept 큐에 들어간 연결을 **꺼낼 때** 리턴한다(3번 이후).
③ **6번 FIN**. 서버가 `"Hello"`를 다 읽은 뒤의 `read()`가 `−1`을 반환한다.
④ 먼저 FIN을 보낸 **클라이언트** (active close)

</details>

<details><summary><b>풀이 보기</b></summary>

- ⚡ `ACK = 상대 Seq + 소비한 길이`. SYN · FIN은 1, 데이터는 바이트 수, 빈 ACK는 0을 소비한다.
- 3번 ACK는 빈 ACK이므로 Seq를 소비하지 않아 4번 데이터의 Seq도 그대로 `3001`이다. 5바이트(3001\~3005) → ACK `3006`, 6번 FIN이 `3006`을 소비 → ACK `3007`.
- 서버는 8001부터 `"OK"` 2바이트(8001\~8002) → ACK `8003`, 10번 FIN이 `8003`을 소비 → ACK `8004`.
- 6번과 8번 사이가 **Half-Close** 상태이며, 클라이언트는 출력만 닫았으므로 서버의 `"OK"`를 받을 수 있다.
- `TIME_WAIT`(2 × MSL)는 **먼저 닫은 쪽**이 들어간다. 서버가 먼저 닫는 구조였다면 서버 포트가 `TIME_WAIT`에 남아 재시작 시 `SO_REUSEADDR`이 필요하다([10-4](10-4-socket-options.md#8-so_reuseaddr-주소-재사용)).

</details>

### 문제 3. O / X 함정 확인

> 1. TCP 소켓에서 `shutdownInput()`을 호출하면 상대방에게 FIN 패킷이 전송된다.
> 2. 상대가 보낸 FIN을 받으면 내 `read()`는 `−1`을 반환한다.
> 3. `Socket.isConnected()`는 현재 상대방과 네트워크 연결이 살아 있는지 실시간으로 확인하여 반환한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 | 3 |
|:-:|:-:|:-:|
| **X** | **O** | **X** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | 입력을 닫는 것은 내 쪽 결정이라 상대에게 보낼 세그먼트가 없다. | FIN은 **`shutdownOutput()`** 이나 `close()`가 보낸다. |
| 2 | O | FIN = 정상 종료 = EOF(`−1` / `null` / `EOFException`). RST이면 `SocketException`이다. | |
| 3 | X | `isConnected()`는 이 소켓이 연결된 **적이 있는지**(이력)를 돌려주므로 상대가 끊어도 `true`로 남는다. | 상대의 종료는 `read()`의 **`−1` · `null` · 예외**로만 알 수 있다. |

</details>

---

[🏠 10주차 학습 가이드](README.md) · [◀ 10-1. 데이터 경계](10-1-data-boundary.md) · 다음: [10-3. 데이터 직렬화 ▶](10-3-serialization-and-packet.md)
