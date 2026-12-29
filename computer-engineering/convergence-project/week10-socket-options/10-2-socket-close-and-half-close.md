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

[🏠 10주차 학습 가이드](README.md) · [◀ 10-1. 데이터 경계](10-1-data-boundary.md) · 다음: [10-3. 데이터 직렬화 ▶](10-3-serialization-and-packet.md)
