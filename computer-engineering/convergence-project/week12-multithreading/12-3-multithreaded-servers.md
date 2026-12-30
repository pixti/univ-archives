# 12-3. 멀티쓰레드 서버: 에코 서버 · 1:1 채팅 · 다중 채팅 서버

[🏠 12주차 학습 가이드](README.md) · [◀ 12-2. 쓰레드 동기화](12-2-thread-synchronization.md)

---

[12-1](12-1-thread-basics.md)의 쓰레드와 [12-2](12-2-thread-synchronization.md)의 동기화를 소켓 프로그래밍에 적용한다. 세 프로그램 모두 포트 5000을 쓰는 TCP 프로그램이다.

| 프로그램 | 쓰레드를 쓰는 곳 | 공유 데이터 · 동기화 |
|---|---|---|
| 멀티 쓰레드 에코 서버 | 서버: 클라이언트마다 쓰레드 1개 | 없음 |
| 1:1 채팅 | 서버 · 클라이언트: 송신 쓰레드 + 수신 쓰레드 | 없음 |
| 다중 채팅 (Synchronized) | 서버: 클라이언트마다 쓰레드 1개 / 클라이언트: 송신 + 수신 쓰레드 | 서버의 **클라이언트 목록** → synchronized |

## 1. 멀티 쓰레드 에코 서버

서버가 **동시(Concurrent) 서비스**를 위해 쓰레드를 사용한다.

- **대기 소켓**(`ServerSocket`)은 **메인 쓰레드**가 사용한다. 메인 쓰레드는 `accept()`만 반복한다.
- 각 클라이언트를 위한 **통신 소켓**(`Socket`)에 **하나의 쓰레드**(`ClientHandler`)를 할당한다.

```mermaid
flowchart TB
    subgraph ES["EchoServer (프로세스 1개)"]
        direction LR
        L["대기 소켓<br/>(main 쓰레드)<br/>accept() 반복"]
        H1["ClientHandler<br/>(통신 소켓 쓰레드)"]
        H2["ClientHandler"]
        H3["ClientHandler"]
        Hn["ClientHandler"]
    end
    C1["Client 1"] <--> H1
    C2["Client 2"] <--> H2
    C3["Client 3"] <--> H3
    Cn["Client n"] <--> Hn
    L -. "연결마다 new ClientHandler(...).start()" .-> H1
```

```java
// main 쓰레드 : 연결을 받으면 쓰레드를 만들어 넘기고, 곧바로 다음 accept() 로 돌아간다
while (true) {
    commSocket = listenSocket.accept();
    cnt++;
    ClientHandler cliHandler = new ClientHandler(commSocket, cnt);
    cliHandler.start();
}

// ClientHandler 쓰레드 : 클라이언트 1명과 에코를 주고받는다
public void run() {
    ...
    while ((readBuf = br.readLine()) != null) {
        System.out.println("Client #" + cliID + ": " + readBuf);
        if (readBuf.equals("quit")) break;
        bw.write(readBuf + "\r\n");
        bw.flush();
    }
    commSocket.close();
}
```

- 메인 쓰레드가 `readLine()`에서 블로킹되지 않으므로, **한 클라이언트가 입력을 안 하고 있어도 다른 클라이언트가 접속하고 서비스받을 수 있다.** 9주차의 반복(iterative) 서버([9-1](../week09-tcp-server-udp/9-1-tcp-server.md#8-반복iterative-서버))는 앞 클라이언트가 끝나야 다음 클라이언트를 받았다.
- 실제 실행: 클라이언트 2개를 거의 동시에 붙이고, 1번이 접속해 있는 동안 2번이 메시지를 보내고 먼저 끝냈다. 서버 로그에 `Client #1`과 `Client #2`가 섞여 찍힌다. → [code/README 실행 결과](code/README.md#echoserver_multithread--echoclient_tcp-멀티-쓰레드-에코-서버)
- 슬라이드의 실행 결과도 같다. 클라이언트 1(`Hello`, `This ia James`, `quit`)과 클라이언트 2(`Hi`, `I am Sun`, `Good bye`, `quit`)의 메시지가 서버 로그에 섞여 찍히고, 나중에 접속한 2번이 먼저 끝난다.

```text
서버
Waiting for connection...
Connection received from 127.0.0.1 : 52944
Client #1: Hello
Connection received from 127.0.0.1 : 52946
Client #2: Hi
Client #1: This ia James
Client #2: I am Sun
Client #2: Good bye
Client #2: quit
Client #2: Socket closing
Client #1: quit
Client #1: Socket closing
```

```text
클라이언트 1                      클라이언트 2
Connection successful             Connection successful
Input Message: Hello              Input Message: Hi
RX Message: Hello                 RX Message: Hi
Input Message: This ia James      Input Message: I am Sun
RX Message: This ia James         RX Message: I am Sun
Input Message: quit               Input Message: Good bye
                                  RX Message: Good bye
                                  Input Message: quit
```

- 클라이언트(`EchoClient_TCP`)는 지금까지의 TCP 에코 클라이언트와 같다. 서버만 바꾸면 여러 클라이언트를 동시에 받을 수 있다.

💡 **참고:** 서버 쪽에서 `accept()`가 돌려주는 통신 소켓은 연결마다 하나씩 생긴다. 서버 포트(5000)는 같아도 TCP는 (출발지 IP, 출발지 포트, 목적지 IP, 목적지 포트) 4개 값으로 연결을 구분하므로, 클라이언트마다 다른 소켓으로 데이터가 전달된다. → 컴퓨터네트워크 [6-1 연결 지향형 역다중화 (TCP)](../../computer-network/week06-transport-layer/6-1-transport-services-and-multiplexing.md#연결-지향형-역다중화-tcp)

---

## 2. 멀티 쓰레드 1:1 채팅 프로그램

서버와 클라이언트가 1:1로 채팅한다(**클라이언트 1개만 지원**). 서버와 클라이언트 모두 **데이터 송신과 수신을 위해 쓰레드를 따로** 만든다.

```mermaid
flowchart TB
    subgraph CS["ChatServer"]
        direction LR
        L["대기 소켓"]
        subgraph S["통신 소켓"]
            SR["Read 쓰레드<br/>(ReadData)"]
            SS["Send 쓰레드<br/>(SendData)"]
        end
    end
    subgraph CL["Client"]
        CSd["Send 쓰레드"]
        CRd["Read 쓰레드"]
    end
    CSd -- "키보드 입력 → 전송" --> SR
    SS -- "키보드 입력 → 전송" --> CRd
```

왜 쓰레드를 둘로 나누는가?

- 에코 클라이언트는 "입력 → 전송 → 수신 → 출력"을 **차례대로** 했다. 그래서 내가 입력하기 전에는 상대의 메시지를 받을 수 없었다(`keyInput.readLine()`에서 블로킹).
- 채팅은 내가 입력하는 중에도 상대 메시지가 와야 한다. 그래서 **키보드를 읽어 보내는 쓰레드(SendData)** 와 **소켓을 읽어 화면에 찍는 쓰레드(ReadData)** 를 따로 둔다. 둘은 같은 소켓을 쓰지만 하나는 출력 스트림, 하나는 입력 스트림만 쓰므로 서로 간섭하지 않는다.

📝 클라이언트별로 쓰레드를 하나씩만 주면 그 안에서는 순차적으로 진행하니 지연된다. 각각의 동작마다 또 별도의 Thread를 줄 필요가 있다.

| 클래스 | 하는 일 |
|---|---|
| `ChatServerSimple_MultiThread` (main) | `accept()`로 클라이언트 1개를 받고 ReadData · SendData 쓰레드를 시작한 뒤 **대기 소켓을 닫는다** (더 받지 않음) |
| `ChatClient_MultiThread` (main) | 서버에 연결하고 ReadData · SendData 쓰레드를 시작 |
| `ReadData` | `readLine()`으로 받은 줄을 `Client: ...` / `Server: ...`로 출력 |
| `SendData` | 키보드에서 한 줄 읽어 전송, `quit`이면 반복 종료 |

슬라이드의 실행 결과는 다음과 같다. 자기가 입력한 줄은 그대로 보이고, 상대가 보낸 줄은 `Client:` / `Server:`를 붙여 출력한다. 서버가 `Hi`, `This is Server`, `How are you?` 세 줄을 연달아 보내도 클라이언트가 바로바로 받는다.

```text
서버                                  클라이언트
Waiting for connection...             Connection successful
                                      Hello
Connection successful                 Server: Hi
Client: Hello
                                      Server: This is Server
Hi
This is Server                        Server: How are you?
How are you?
Client: Thanks                        Thanks
```

- main 메소드는 쓰레드 2개를 시작하고 곧바로 끝나지만, 프로그램은 ReadData · SendData가 살아 있는 동안 계속 실행된다([12-1 쓰레드 종료 시점](12-1-thread-basics.md#쓰레드와-프로그램이-끝나는-시점)).

⚠ **주의:** 강의 코드는 `quit`을 입력해도 **프로그램이 끝나지 않는다.** SendData는 `quit`을 보내고 끝나지만, 소켓을 닫는 코드가 없어서 양쪽의 ReadData가 `readLine()`에서 계속 기다리기 때문이다(실제 실행: 양쪽 모두 `quit` 후에도 종료하지 않아 timeout으로 끝냈다). 한쪽을 Ctrl+C로 끝내면 다른 쪽 ReadData가 예외(`Connection reset`)나 `null`을 받아 끝난다. 다중 채팅 서버(3절)는 서버가 `quit`을 받으면 소켓을 닫아 이 문제가 없다.

---

## 3. 채팅 프로그램 (Synchronized)

한 클라이언트가 전송한 메시지를 서버가 받은 뒤 **다른 모든 클라이언트에게 전달**한다(단체 채팅방).

```mermaid
flowchart TB
    X["Client x<br/>(Send / Read)"] -- "메시지" --> CS["ChatServer"]
    subgraph SRV["서버"]
        L["대기 소켓"]
        H1["ClientHandler"]
        H2["ClientHandler"]
        H3["ClientHandler"]
        Hn["ClientHandler"]
    end
    CS --> H1 & H2 & H3 & Hn
    H1 --> C1["Client 1"]
    H2 --> C2["Client 2"]
    H3 --> C3["Client 3"]
    Hn --> Cn["Client n"]
```

### 서버에서 동기화가 필요한 이유

- 서버는 각 클라이언트의 통신 소켓을 담당하는 쓰레드를 할당한다(**멀티 쓰레드**, 에코 서버와 같은 구조).
- 서버는 **현재 접속 중인 클라이언트 목록**을 관리한다. 메시지를 "다른 모든 클라이언트"에게 보내려면 목록이 있어야 한다.
- ★ **공유 데이터: 클라이언트 목록.** 모든 ClientHandler 쓰레드가 main에서 만든 `ClientsList` 객체 하나를 공유한다(Heap). 다음 작업이 동시에 일어나면 동기화 문제가 생길 수 있다.

| 작업 | 언제 | 목록에 하는 일 |
|---|---|---|
| 클라이언트 **추가** | 새로운 클라이언트 접속 | `add` |
| 클라이언트 **삭제** | 클라이언트 접속 종료 | `remove` |
| 클라이언트 **검색** | 데이터 전달을 위해 클라이언트 찾기 | 목록을 돌며(`for`) 전송 |

- 예를 들어 한 쓰레드가 목록을 돌며 메시지를 보내는 중에 다른 쓰레드가 클라이언트를 삭제하면, 반복이 꼬이거나 `ConcurrentModificationException`이 날 수 있다(📝 "데이터를 보내려고 하는데 동시에 데이터를 삭제해 버리면 문제가 생긴다"). 그래서 세 메소드를 모두 `synchronized`로 만든다. 세 메소드가 같은 `ClientsList` 객체(`this`)로 잠그므로 한 순간에 하나만 실행된다([12-2 동기화 범위](12-2-thread-synchronization.md#4-쓰레드-동기화-범위)).
- **클라이언트는 동기화 문제가 생기지 않는다.** 클라이언트의 ReadData와 SendData는 각자 입력 스트림 / 출력 스트림만 쓰고 공유해서 바꾸는 데이터가 없기 때문이다. 그래서 `ChatClient_MultiThread_Sync`는 1:1 채팅 클라이언트와 거의 같다(처음에 닉네임을 묻고, 받은 줄을 그대로 출력하는 것만 다르다).

### 서버의 클래스 구성

```mermaid
classDiagram
    class ChatServer_MultiThread_Sync {
        +PORT = 5000
        +main()
    }
    class ClientsList {
        -ArrayList~ClientInfo~ cliList
        +synchronized addClient(ClientInfo)
        +synchronized removeClient(ClientInfo)
        +synchronized sendDataToAllClients(ClientInfo, String)
    }
    class ClientInfo {
        -Socket commSocket
        -BufferedWriter bw
        -String nickname
    }
    class ClientHandler {
        -Socket commSocket
        -ClientsList cliList
        -ClientInfo cliInfo
        +run()
        -doJoin(br, bw)
        -doQuit()
        -doSend(data)
    }
    ChatServer_MultiThread_Sync --> ClientsList : 1개 생성
    ChatServer_MultiThread_Sync --> ClientHandler : 연결마다 생성
    ClientHandler --> ClientsList : 공유
    ClientsList o-- ClientInfo
    ClientHandler --> ClientInfo : 자기 정보
```

### 메시지 흐름 (프로토콜)

클라이언트가 보내는 **첫 줄은 닉네임**이고, 그 뒤의 줄은 채팅 메시지, `quit`은 퇴장이다.

```mermaid
sequenceDiagram
    participant A as alice
    participant S as 서버 (alice 담당 ClientHandler)
    participant O as 다른 클라이언트들
    A->>S: alice (첫 줄 = 닉네임)
    S->>A: Welcome alice
    S->>O: alice entered the room
    Note over S: addClient(alice)
    A->>S: hi everyone
    S->>O: alice: hi everyone
    A->>S: quit
    S->>O: alice left the room
    Note over S: removeClient(alice) → 소켓 close
    Note over A: ReadData가 null을 받아 종료 → 프로그램 종료
```

| 메소드 | 동작 |
|---|---|
| `doJoin()` | 첫 줄(닉네임)을 읽어 `ClientInfo`에 저장 → 본인에게 `Welcome 닉네임` → 다른 모든 클라이언트에게 `닉네임 entered the room` → 목록에 **추가** |
| `doSend()` | `닉네임: 메시지`를 보낸 사람을 뺀 모든 클라이언트에게 전달 |
| `doQuit()` | 다른 모든 클라이언트에게 `닉네임 left the room` → 목록에서 **삭제** (그 뒤 `run()`이 소켓을 닫는다) |

- `sendDataToAllClients(cliInfo, msg)`는 목록을 돌며 `aClient != cliInfo`인(보낸 사람이 아닌) 클라이언트의 `BufferedWriter`로 보낸다.
- `doJoin()`은 입장 알림을 **먼저 보내고 나서** 목록에 추가하므로, 본인에게는 자기 입장 알림이 가지 않는다.
- 실제로 클라이언트 3개(alice, bob, carol)로 실행한 결과 → [code/README](code/README.md#chatserver_multithread_sync--chatclient_multithread_sync-다중-채팅-서버)

슬라이드의 실행 결과(KIM → SUN → MYE 순서로 접속)는 다음과 같다. 각 클라이언트 화면에서 접두어가 없는 줄은 자기가 입력한 줄이다.

```text
서버
Waiting for connection...
Connection received from 127.0.0.1 : 53309
KIM entered the room
Connection received from 127.0.0.1 : 53318
SUN entered the room
Connection received from 127.0.0.1 : 53319
MYE entered the room
KIM left the room
SUN left the room
MYE left the room
```

| 클라이언트 1 (KIM) | 클라이언트 2 (SUN) | 클라이언트 3 (MYE) |
|---|---|---|
| `Enter your nickname: KIM` | `Enter your nickname: SUN` | `Enter your nickname: MYE` |
| `Welcome KIM` | `Welcome SUN` | `Welcome MYE` |
| `SUN entered the room` | `MYE entered the room` | |
| `MYE entered the room` | | |
| `HI!!!` | `KIM: HI!!!` | `KIM: HI!!!` |
| `SUN: Hello` | `Hello` | `SUN: Hello` |
| `MYE: Good afternoon` | `MYE: Good afternoon` | `Good afternoon` |
| `How are you?` | `KIM: How are you?` | `KIM: How are you?` |
| `SUN: Thanks` | `Thanks` | `SUN: Thanks` |
| `quit` | `KIM left the room` | `KIM left the room` |
| | `quit` | `SUN left the room` |
| | | `quit` |

- 먼저 들어온 사람일수록 나중에 들어온 사람의 입장 알림을 더 많이 받는다(KIM 2개, SUN 1개, MYE 0개). 퇴장 알림도 아직 남아 있는 사람만 받는다.

### 이전 버전(`ChatServer_MultiThread_Sync(기존).java`)과의 차이

강의 자료에는 같은 서버의 이전 버전이 함께 들어 있다. 동작(화면 출력)은 같고, **목록에 무엇을 저장하느냐**가 다르다. 코드는 [`ChatServer_MultiThread_SyncOld.java`](code/ChatServer_MultiThread_SyncOld.java)로 이름을 바꿔 남겼다.

| | 이전 버전 (SyncOld) | 현재 버전 (Sync) |
|---|---|---|
| 목록 | `ArrayList<BufferedWriter>` | `ArrayList<ClientInfo>` |
| 닉네임 | ClientHandler의 필드 | `ClientInfo`의 필드 |
| 메소드 인자 | `BufferedWriter`를 넘겨 "보낸 사람"을 구분 | `ClientInfo`를 넘김 |
| 소켓 닫기 | `try` 안에서만 | `finally`에서도 닫음 |

- 현재 버전은 클라이언트 한 명의 정보(소켓, 출력 스트림, 닉네임)를 `ClientInfo` 객체 하나로 묶었다. 목록에서 닉네임으로 클라이언트를 찾을 수 있으므로 **귓속말, 접속자 목록 보기** 같은 기능을 붙이기 쉽다(팀 프로젝트에서 확장하기 좋은 구조).

### 동기화로 해결되지 않는 문제

⚠ **주의:** 클라이언트가 `quit` 없이 끊기면(창을 닫거나 Ctrl+C, 네트워크 끊김) 서버의 `readLine()`이 예외(Windows에서는 `Connection reset`)를 던지거나 `null`을 돌려준다. 이때 `doQuit()`이 불리지 않아 **끊긴 클라이언트가 목록에 남는다.** 그다음 누가 메시지를 보내면 끊긴 소켓에 쓰다가 예외가 나는데, 예외를 `for` 문 **바깥**에서 잡으므로 **목록에서 그 뒤에 있는 클라이언트들은 메시지를 받지 못한다.**

실제로 alice → bob → carol 순으로 접속시킨 뒤 alice를 강제 종료하고 carol이 메시지 3개를 보내 보았다. bob은 carol의 메시지를 하나도 받지 못했고, 서버에는 `java.net.SocketException: Socket closed`가 계속 찍혔다. 프로젝트에서 쓰려면 다음처럼 고친다.

```java
// ① 끊긴 경우에도 목록에서 빼기 : run() 의 finally 에서
cliList.removeClient(cliInfo);

// ② 한 클라이언트에 대한 전송 실패가 나머지에게 영향을 주지 않도록 : try 를 for 안으로
for (ClientInfo aClient : cliList) {
    if (aClient != cliInfo) {
        try {
            BufferedWriter bw = aClient.getBufferedWriter();
            bw.write(msg + "\r\n");
            bw.flush();
        } catch (IOException e) {
            System.err.println(e);       // 이 클라이언트만 건너뛴다
        }
    }
}
```

💡 **참고:** `sendDataToAllClients()`는 lock을 쥔 채로 모든 클라이언트에게 네트워크 쓰기를 한다. 받는 쪽이 느려 송신 버퍼가 꽉 차면 `write()`가 블로킹되고([12-1 1절](12-1-thread-basics.md#1-동시성-기술)), 그동안 다른 쓰레드는 입장 · 퇴장 · 전송을 모두 기다린다. 12-2에서 본 "synchronized를 최소화하라"는 말이 이런 경우이다. 클라이언트 수가 적은 수업 · 프로젝트 규모에서는 문제가 되지 않는다.

---

## DB 트랜잭션 ↔ 쓰레드 동기화 대조

융합프로젝트 전반부(DB)와 후반부(멀티쓰레드)는 **동시 접근 시 데이터 정합성을 지킨다**는 같은 문제를 서로 다른 계층에서 푼다.

| 개념 | 🗄 DB 파트 (3\~4주차) | 🔌 쓰레드 파트 (12주차) | 연결 포인트 |
|---|---|---|---|
| 동시 접근 제어 | 격리성, 격리 수준 ([3-2](../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md#3-격리-수준-isolation-level-)) | 임계 영역, `synchronized` ([12-2](12-2-thread-synchronization.md)) | 같은 문제(동시에 같은 데이터를 바꿈)를 DB와 JVM에서 각각 푼다. |
| 묶어서 실행 | 원자성, `commit` · `rollback` ([3-2](../week03-dbcp-transaction/3-2-transaction-and-sql-exception.md#4-jdbc로-트랜잭션-관리-auto-commit-)) | 검사 + 변경을 한 lock 안에 | 잔액 검사와 출금을 쪼개면 DB든 쓰레드든 둘 다 깨진다. |
| 팀 프로젝트 적용 | `SELECT … FOR UPDATE` 행 잠금 ([project](../project/README.md)) | `ClientHandler` 쓰레드마다 커넥션 하나 | 서버가 여러 대여도 지켜지는 쪽은 DB 행 잠금이다. |

---

## 종합 연습문제

### 문제 1. 멀티쓰레드 서버 구조 · 채팅 동기화 · DB 행 잠금

> ① 멀티쓰레드 에코 서버에서 `main` 쓰레드와 작업 쓰레드(`ClientHandler`)가 하는 일은?
> ② 다중 채팅 서버에서 동기화해야 하는 공유 데이터와 세 가지 작업은?
> ③ [팀 프로젝트](../project/README.md)는 남은 수량 1개인 리워드에 두 서포터가 동시에 신청하는 문제를 `synchronized`가 아니라 무엇으로 해결했는가? 그 이유는?

<details><summary><b>정답 보기</b></summary>

① `main` 쓰레드는 `while (true)`로 **`accept()`를 반복**하고, 연결마다 통신 소켓을 넘겨 **작업 쓰레드를 생성 · 시작**한다. 작업 쓰레드(`ClientHandler`)는 그 클라이언트와 읽기 · 쓰기를 담당한다.
② 모든 쓰레드가 공유하는 **클라이언트 목록(`ClientsList`)** 의 **추가 · 삭제 · 전체 전송(검색)**
③ **DB 행 잠금(`SELECT … FOR UPDATE`)** 을 트랜잭션 안에서 걸었다. `synchronized`는 한 서버 프로세스(JVM) 안의 쓰레드끼리만 막지만, 행 잠금은 **서버가 여러 대여도** 정합성을 지킨다.

</details>

<details><summary><b>풀이 보기</b></summary>

**① 멀티쓰레드 서버 구조**

```java
ServerSocket ss = new ServerSocket(9000);
while (true) {
    Socket s = ss.accept();                    // main 쓰레드: 연결만 수락
    new Thread(new ClientHandler(s)).start();  // 연결마다 작업 쓰레드를 만들어 넘김
}
// ClientHandler.run(): s의 입출력 스트림으로 read/write 반복, 끝나면 s.close()
```

- `main`이 곧바로 `accept()`로 돌아가므로 한 클라이언트와 대화하는 동안에도 새 연결을 동시에 받을 수 있다.

**② 채팅 서버의 공유 데이터**

| 작업 | 언제 | 동기화하지 않으면 |
|---|---|---|
| 목록에 추가 | 클라이언트 접속 | 두 쓰레드가 동시에 추가하면 하나가 유실될 수 있음 |
| 목록에서 삭제 | 클라이언트 퇴장 | 전송 반복 중 삭제되면 반복이 깨짐(`ConcurrentModificationException`) |
| 전체 전송 | 메시지 수신 | 위와 같음 |

- 세 메소드를 같은 목록 객체(`this`)로 `synchronized` 해야 한 순간에 하나만 실행된다.

**③ `synchronized` vs `SELECT … FOR UPDATE`**

| 구분 | `synchronized` | `SELECT … FOR UPDATE` |
|---|---|---|
| 막는 범위 | 같은 **JVM 안**의 쓰레드 | 같은 **DB**를 쓰는 모든 트랜잭션 (서버 여러 대, 다른 프로그램 포함) |
| 잠그는 대상 | 자바 객체 | DB의 **행** (해당 리워드만) |
| 끝나는 시점 | 블록 · 메소드 종료 | 트랜잭션 `commit()` · `rollback()` |

- 팀 프로젝트 흐름: 트랜잭션 시작 → 서포터 행과 리워드 행을 `FOR UPDATE`로 잠금 → 재고 확인 → 차감 · 후원 저장 → 커밋. 다른 트랜잭션은 잠금에서 기다렸다가 재고 0을 확인하고 롤백된다([4-1 트랜잭션 경계 설계](../week04-db-design/4-1-transaction-and-db-design.md#문제-1-트랜잭션-경계-설계-서포터-후원-시나리오) 참고).

</details>

---

[🏠 12주차 학습 가이드](README.md) · [◀ 12-2. 쓰레드 동기화](12-2-thread-synchronization.md)
