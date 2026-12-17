# 2. 소켓 기초: 프로토콜 설계 · IO 스트림 · 포트 · TCP 서버 · UDP

[🏠 기말 대비 목록](README.md) · [◀ 1. DB 프로그래밍](1-db-programming.md) · 다음: [3. 데이터 경계 · 옵션 · 쓰레드 ▶](3-boundary-options-thread.md)

---

**범위**: [6주차](../week06-socket-overview/README.md), [7주차](../week07-tcp-client/README.md), [9주차](../week09-tcp-server-udp/README.md). 이 단원은 컴퓨터네트워크의 TCP · UDP · 포트를 자바로 구현하는 부분이므로 [두 과목 연결 학습 지도](../../final-exam-bridge.md)와 함께 보면 좋다.

## 먼저 외울 것

| 항목 | 규칙 |
|---|---|
| ★ 프로토콜 3요소 | **구문**(무엇을: 포맷, 헤더 · 바디), **의미**(어떻게: 해석과 동작), **타이밍**(언제: 이벤트) |
| ★ TLV | Type(고정) · Length(고정) · Value(가변). 받는 쪽은 고정 길이 헤더를 먼저 읽고 Length만큼 읽는다 |
| ★ 스트림 분류 | 방향(입력 · 출력), 데이터(바이트 · 문자), 기능(**기반**: 대상에 직접 / **보조**: 기반에 연결해서만) |
| ★ `read()` | 0\~255(문자는 0\~65535), **끝이면 −1**. 소켓에서 −1 = **상대가 연결을 끊음**. `readLine()`은 `null` |
| ★ `readLine()` | 줄 구분자(`\r\n`, `\n`)를 **포함하지 않고** 돌려준다. 보낼 때 `"\n"`을 붙이고 `flush()` |
| ★ 포트 범위 | 잘 알려진 **0\~1023**, 등록된 **1024\~49151**, 동적 **49152\~65535** (16비트) |
| ★ 바이트 순서 | 네트워크 바이트 순서 = **빅 엔디안**. 자바(`DataOutputStream`)는 빅 엔디안이라 변환 불필요, C는 `htons` · `ntohl` |
| ★ 문자 수 ≠ 바이트 수 | `"안녕".length()` = 2, UTF-8 바이트 = 6. LENGTH 필드에는 **바이트 수** |
| ★ TCP 소켓 구분 | **지역 IP · 지역 포트 · 원격 IP · 원격 포트** 4가지 (UDP는 수신 포트 하나) |
| ★ 대기 · 통신 소켓 | `ServerSocket` = 대기 소켓(스트림 없음), `accept()`가 돌려준 `Socket` = 통신 소켓. 클라이언트 n개면 서버 소켓 **n + 1개** |
| ★ 자바 대응 | `new Socket(host, port)` = socket() + connect(), `new ServerSocket(port)` = socket() + bind() (+ listen). 자바에는 **`listen()` 메소드가 없다** |
| ★ SYN · accept 큐 | 3-way 핸드셰이크는 **운영체제**가 한다. 진행 중 = SYN 큐, 완료 · accept 전 = accept 큐(`queueLimit`). `accept()`는 하나씩 꺼냄 |
| ★ write · read 리턴 | `write()` 리턴 = 송신 버퍼로 **복사 완료**(전송 완료 아님), `read()` 리턴 = 수신 버퍼에서 **복사 완료** |
| ★ UDP | 보낼 때마다 **데이터 + 상대 IP + 상대 포트**(`DatagramPacket`). 소켓 하나로 1:N. 스트림 없음 |
| ★ Connected UDP | `connect()`는 연결 과정이 **없다** → 잘못된 주소를 넣어도 오류가 나지 않는다 |

![자바 IO 스트림 데코레이터 체인](../week06-socket-overview/images/java-io-stream-chain.svg)

![TCP 서버 구조: 대기 소켓, OS SYN/accept 큐, 통신 소켓과 멀티쓰레드](../week09-tcp-server-udp/images/tcp-server-socket-queues.svg)

---

## 문제 1. 프로토콜 설계

> ① 채팅 프로토콜의 다음 설계 항목을 구문 · 의미 · 타이밍으로 분류하라.
> (가) 헤더는 TYPE 1바이트, LENGTH 2바이트로 한다. (나) 사용자가 엔터를 누르면 메시지를 보낸다. (다) TYPE이 3이면 귓속말로 해석해 해당 사용자에게만 전달한다. (라) 서버는 메시지를 받으면 성공/실패 응답을 돌려준다.
> ② TLV 형식에서 Type과 Length를 고정 길이로 두는 이유는?

<details><summary><b>정답 보기</b></summary>

① (가) **구문** (나) **타이밍** (다) **의미** (라) **의미**(받은 메시지에 대해 할 동작) — 응답을 "언제" 보내는가로 보면 타이밍 요소도 함께 있다.
② 수신자가 헤더를 **몇 바이트 읽어야 하는지 미리 알아야** Length를 꺼내고, 그 길이만큼 Value를 읽을 수 있기 때문이다.

</details>

<details><summary><b>풀이 보기</b></summary>

| 요소 | 질문 | 설계할 것 |
|---|---|---|
| 구문 | 무엇을 | 헤더(필드 내용), 바디(데이터) 형식 |
| 의미 | 어떻게 | 필드를 어떻게 해석하고 어떤 동작을 할지 |
| 타이밍 | 언제 | 이벤트(키 입력, 메시지 수신 등)가 생겼을 때 |

- (라)는 "받은 요청을 어떻게 처리하는가"이므로 의미가 기본 답이다. 다만 "요청을 받았을 때 응답한다"는 이벤트 측면은 타이밍이므로, 문제에서 이벤트를 묻는다면 타이밍으로 답한다.
- 요청에는 **성공/실패를 알리는 응답**이 있어야 한다. 응답이 없으면 송신자는 처리되었는지 알 수 없다.
- 팀 프로젝트 패킷은 `TYPE(1) · CODE(1) · LENGTH(2) · DATA`로, TLV에 요청 종류(CODE)를 더한 형태이다.

</details>

## 문제 2. IO 스트림

> ① 다음 스트림을 바이트/문자, 기반/보조로 분류하라: `FileInputStream`, `BufferedInputStream`, `InputStreamReader`, `BufferedReader`, `DataOutputStream`, `ObjectOutputStream`
> ② 다음 코드의 출력은?
>
> ```java
> InputStream in = new ByteArrayInputStream(new byte[]{65, 66});
> System.out.println(in.read() + " " + in.read() + " " + in.read());
> BufferedReader br = new BufferedReader(new StringReader("Hello\r\nWorld"));
> System.out.println(br.readLine() + "|" + br.readLine() + "|" + br.readLine());
> ```
> ③ 소켓에서 `read()`가 −1을 반환하면 무슨 뜻이고, 응용은 무엇을 해야 하는가?

<details><summary><b>정답 보기</b></summary>

①

| 스트림 | 데이터 | 기능 |
|---|:-:|:-:|
| `FileInputStream` | 바이트 | 기반 |
| `BufferedInputStream` | 바이트 | 보조 |
| `InputStreamReader` | 바이트 → 문자 변환 | 보조 |
| `BufferedReader` | 문자 | 보조 |
| `DataOutputStream` | 바이트 | 보조 |
| `ObjectOutputStream` | 바이트 | 보조 |

② 
```text
65 66 -1
Hello|World|null
```

③ **상대방이 연결을 끊었다**(FIN을 받음)는 뜻이다. 나도 `close()`한다.

</details>

<details><summary><b>풀이 보기</b></summary>

- 보조 스트림은 단독으로 쓸 수 없고 기반 스트림에 연결한다. 소켓에서는 `socket.getInputStream()`(기반)에 `InputStreamReader` → `BufferedReader`를 차례로 연결한다.
- `InputStreamReader`는 바이트 스트림을 문자 스트림으로 바꾸는 **다리** 역할을 한다.
- ② `read()`는 읽은 바이트를 0\~255의 `int`로 돌려주고, 더 읽을 것이 없으면 **−1**이다. `readLine()`은 줄 구분자 `\r\n`을 **빼고** 돌려주며, 끝이면 **`null`** 이다. 실제 실행 결과이다.
- ③ 데이터가 없는데도 `read()`가 리턴하는 유일한 경우가 연결 종료이다. **상대가 종료했음을 아는 방법은 이 리턴 값뿐**이다. 컴퓨터네트워크의 **FIN**이 응용 계층에 −1로 전달된 것이다.

</details>

## 문제 3. 포트와 바이트 순서

> ① 포트 80, 443, 3306, 9000, 50000을 잘 알려진 · 등록된 · 동적 포트로 분류하라.
> ② 한 컴퓨터에서 TCP 71번과 UDP 71번 소켓을 동시에 열 수 있는가?
> ③ 다음 코드가 보내는 바이트를 16진수로 쓰라.
>
> ```java
> DataOutputStream out = new DataOutputStream(socket.getOutputStream());
> out.writeInt(0x12345678);
> out.writeShort(300);
> ```
> ④ 같은 정수 0x12345678을 리틀 엔디안으로 저장하면 바이트 순서는?

<details><summary><b>정답 보기</b></summary>

① 잘 알려진: **80, 443** / 등록된: **3306, 9000** / 동적: **50000**
② **열 수 있다** (전송 계층이 다르면 다른 소켓이다)
③ `12 34 56 78 01 2C`
④ `78 56 34 12`

</details>

<details><summary><b>풀이 보기</b></summary>

- ① 0\~1023은 IANA가 표준 서비스에 할당(HTTP 80, HTTPS 443), 1024\~49151은 업체가 등록해 씀(MySQL 3306), 49152\~65535는 누구나(클라이언트 임시 포트). 팀 프로젝트 서버 9000은 등록된 포트 영역이다.
- ③ `DataOutputStream`은 **빅 엔디안**(최상위 바이트부터)으로 쓴다. 300 = 0x012C → `01 2C`. 실제 실행 결과이다.
- ④ 리틀 엔디안은 최하위 바이트부터 저장한다. Intel CPU의 메모리 순서이다.
- 네트워크로 보낼 때는 **무조건 빅 엔디안**이 표준이다. 자바는 알아서 빅 엔디안으로 맞춰 주고, C는 CPU를 따르므로 `htons()` · `htonl()`로 바꿔 보내고 `ntohs()` · `ntohl()`로 받는다. 1바이트 데이터는 순서가 없다.

</details>

## 문제 4. 문자 수와 바이트 수

> 다음 값을 구하라. ① `"안녕".length()` ② `"안녕".getBytes(UTF_8).length` ③ `"Hi안녕".length()` ④ `"Hi안녕".getBytes(UTF_8).length` ⑤ 패킷의 LENGTH 필드에는 어느 값을 넣어야 하는가?

<details><summary><b>정답 보기</b></summary>

| ① | ② | ③ | ④ | ⑤ |
|:-:|:-:|:-:|:-:|:-:|
| **2** | **6** | **4** | **8** | **바이트 수**(②, ④) |

</details>

<details><summary><b>풀이 보기</b></summary>

- `length()`는 **문자(char) 개수**이다. UTF-8에서 영문은 1바이트, 한글은 3바이트이므로 "Hi안녕" = 1 + 1 + 3 + 3 = 8바이트이다(실행 확인).
- 받는 쪽은 LENGTH만큼 **바이트를** 읽으므로, 문자 수를 넣으면 한글이 섞인 순간 덜 읽고 다음 메시지와 섞인다.
- ⚠ 슬라이드의 "한글은 2바이트"는 인코딩에 따라 다르다. UTF-16(자바 `char`)이면 2바이트, UTF-8이면 3바이트이다.

</details>

## 문제 5. TCP 서버 소켓

> 서버(223.130.195.200)가 `new ServerSocket(3333)`으로 대기하고, 클라이언트 1(202.31.100.10:50000)과 클라이언트 2(200.10.1.35:40000)가 접속했다.
> ① 서버에 있는 소켓은 몇 개이고 각각 무엇인가? 클라이언트가 4개라면?
> ② 클라이언트 1을 담당하는 통신 소켓의 지역 IP · 지역 포트 · 원격 IP · 원격 포트는?
> ③ 두 통신 소켓의 지역 포트가 같은데 서버는 어떻게 둘을 구분하는가?
> ④ C의 `socket()` → `bind()` → `listen()` → `accept()`에 대응하는 자바 코드를 쓰라.

<details><summary><b>정답 보기</b></summary>

① **3개**: 대기 소켓(`ServerSocket`) 1 + 통신 소켓(`Socket`) 2. 클라이언트가 4개면 **5개**
② 지역 **223.130.195.200 : 3333**, 원격 **202.31.100.10 : 50000**
③ 지역 IP · 지역 포트 · **원격 IP · 원격 포트** 4가지로 구분한다. 원격 정보가 다르다.
④ `ServerSocket listenSocket = new ServerSocket(3333);` (socket + bind, 내부적으로 listen) → `Socket commSocket = listenSocket.accept();`

</details>

<details><summary><b>풀이 보기</b></summary>

- 클라이언트의 연결 요청은 **대기 소켓**으로 들어오고, 연결이 끝나면 그 클라이언트를 전담하는 **통신 소켓**이 새로 생긴다. 데이터는 통신 소켓끼리 주고받는다. 대기 소켓에는 입출력 스트림이 없다.
- 통신 소켓의 **지역 포트는 대기 소켓과 같다**(3333). 원격 정보는 클라이언트의 접속 요청 패킷으로 채운다.
- 자바에는 `listen()` 메소드가 없고, `bind()`가 내부적으로 listen까지 한다.
- 클라이언트의 지역 IP · 포트는 운영체제가 자동으로 채운다(동적 포트). 그래서 클라이언트는 `bind()`를 하지 않고 **무조건 `connect()`** 한다.

</details>

## 문제 6. SYN 큐 · accept 큐

> ① 서버가 `accept()`를 **한 번만** 호출하는 에코 서버이다. 클라이언트 1이 대화하는 중에 클라이언트 2가 `new Socket(...)`을 실행했다. 클라이언트 2의 연결은 성공하는가? 클라이언트 2가 보낸 메시지에 답을 받는가?
> ② 다음 상황에서 클라이언트가 겪는 일을 연결하라: (가) SYN 큐 오버플로우 (나) accept 큐 오버플로우 (다) 예매 대기열
> (ㄱ) 접속은 되어 있지만 서비스 차례를 기다린다. (ㄴ) `connect()`를 아무리 해도 연결이 안 된다. (ㄷ) 연결은 되었지만 서버가 `accept()`해 주지 않는다.
> ③ `ServerSocket(port, queueLimit)`의 `queueLimit`은 어느 큐의 길이인가?

<details><summary><b>정답 보기</b></summary>

① 연결은 **성공한다**(`Connection successful`). 그러나 서버가 그 연결을 `accept()`하지 않으므로 **답을 받지 못한다**.
② (가) – **(ㄴ)**, (나) – **(ㄷ)**, (다) – **(ㄱ)**
③ **accept 큐** (연결은 완료되었지만 아직 `accept()`되지 않은 연결의 대기 규모)

</details>

<details><summary><b>풀이 보기</b></summary>

- ★ 3-way 핸드셰이크는 응용이 아니라 **운영체제**가 한다. 클라이언트 2의 SYN → SYN 큐 → 핸드셰이크 완료 → accept 큐에 들어가므로, 클라이언트 쪽 `new Socket()`은 이미 성공한다. 응용이 `accept()`로 꺼내야 비로소 통신 소켓이 응용에 전달된다.
- 그래서 `while (true)`로 `accept()`를 반복하는 **반복 서버**는 차례로 하나씩, **멀티쓰레드(동시) 서버**는 동시에 서비스한다.

| 구분 | 대기 대상 | 관리 주체 |
|---|---|---|
| SYN 큐 | 3-way 핸드셰이크 진행 중 | 운영체제 |
| accept 큐 | 연결 완료, `accept()` 전 | 운영체제 |
| 예매 대기열 | `accept()` 뒤, 서비스 차례 대기 | 응용(사이트 서버) |

- ★ 세 가지는 **서로 다르다**.

</details>

## 문제 7. write()와 read()의 리턴

> ① `out.write(data)`가 리턴했다. 상대가 데이터를 받았다고 할 수 있는가?
> ② 송신 버퍼가 가득 찬 상태에서 `write()`를 호출하면? 수신 버퍼가 빈 상태에서 `read()`를 호출하면?
> ③ `BufferedWriter`로 `"hello\n"`을 썼는데 상대가 받지 못한다. 무엇을 빠뜨렸는가?

<details><summary><b>정답 보기</b></summary>

① **할 수 없다.** `write()` 리턴은 응용 버퍼의 데이터를 소켓 **송신 버퍼로 복사 완료**했다는 뜻일 뿐이다.
② 둘 다 **기다린다(블로킹)**. `write()`는 송신 버퍼에 자리가 날 때까지, `read()`는 데이터가 들어올 때까지(또는 연결이 끊길 때까지)
③ **`flush()`** (버퍼 출력 스트림은 `flush()` 또는 `close()`해야 내보낸다)

</details>

<details><summary><b>풀이 보기</b></summary>

```text
write() → [응용 버퍼 → 송신 버퍼 복사] → 리턴     (실제 전송은 TCP가 따로 진행)
read()  → [수신 버퍼 → 응용 버퍼 복사] → 리턴
```

- 실제 전송과 재전송은 TCP가 맡는다. 상대가 받았는지 응용이 알려면 **응답 메시지**를 프로토콜에 넣어야 한다(문제 1의 성공/실패 응답).
- 상대 응용이 `read()`를 하지 않으면 상대 수신 버퍼가 차고, rwnd = 0이 전달되어 내 송신 버퍼도 차고, 결국 내 `write()`가 멈춘다. 이것이 컴퓨터네트워크의 **흐름 제어**이다.

</details>

## 문제 8. TCP와 UDP 프로그래밍

> ① 빈칸을 채워라.
>
> | 구분 | TCP | UDP |
> |---|---|---|
> | 서버 클래스 | (가) + `Socket` | (나) |
> | 보낼 때 응용이 주는 것 | 데이터만 | (다) |
> | 데이터 단위 | (라) | 데이터그램 (경계 보존) |
> | 서버 소켓 수 (클라이언트 n개) | (마) | 1개 |
> | 서버가 꺼져 있을 때 클라이언트 | (바) | `send()`는 성공, `receive()`에서 계속 대기 |
>
> ② Connected UDP에서 `connect()`에 존재하지 않는 서버 주소를 넣으면 어떻게 되는가? Connected UDP를 쓰는 이유는?

<details><summary><b>정답 보기</b></summary>

① (가) `ServerSocket` (나) `DatagramSocket` (+ `DatagramPacket`) (다) **데이터 + 상대 IP + 상대 포트** (라) **바이트 스트림**(경계 없음) (마) **n + 1개** (바) **`ConnectException: Connection refused`**

② **오류가 나지 않는다.** `connect()`가 연결 과정을 수행하지 않고 원격 IP · 포트를 소켓에 **저장만** 하기 때문이다. 보낼 때마다 상대 정보를 설정 · 삭제하는 단계(처리 시간의 약 1/3)를 줄이려고 쓴다.

</details>

<details><summary><b>풀이 보기</b></summary>

- ★ UDP는 연결이 없으므로 소켓에 상대 정보를 저장하지 않는다. 보낼 때 그 순간만 상대 정보가 채워졌다가 **삭제**된다. 그래서 매번 `DatagramPacket`에 상대 IP · 포트를 담는다. 받을 때는 `receive()`한 패킷에서 보낸 쪽 IP · 포트를 얻는다.
- UDP 서버는 `new DatagramSocket(port)`로 포트를 정하고 먼저 `receive()`로 기다린다. 클라이언트는 `new DatagramSocket()`으로 먼저 `send()`한다.
- Connected UDP 소켓으로 다른 주소에 보내면 예외가 나고, 다른 주소에서 온 데이터그램은 버린다. 끝나면 `disconnect()`한다.
- UDP는 상대가 끝났음을 알 방법이 없다(TCP의 −1 같은 것이 없음). 응용이 직접 약속해야 한다.

</details>

## 문제 9. O / X

> 1. 이 과목의 소켓 프로그래밍은 트랜스포트 계층 프로그래밍이다.
> 2. 보조 스트림은 단독으로 파일을 읽을 수 있다.
> 3. `readLine()`이 돌려준 문자열에는 줄 끝의 `\n`이 포함되어 있다.
> 4. 자바의 `DataOutputStream`은 호스트 CPU의 바이트 순서로 정수를 쓴다.
> 5. UDP 소켓은 수신 포트 번호 하나로 구분된다.
> 6. 자바의 `ServerSocket`에는 `listen()` 메소드가 있다.
> 7. TCP 옵션을 바꾸려면 빈 `Socket()`을 만든 뒤 옵션을 설정하고 `connect()`한다.
> 8. 서버 IP를 지정하지 않고 바인딩하면 0.0.0.0(모든 인터페이스)에 바인딩된다.
> 9. 3-way 핸드셰이크는 서버 응용이 `accept()`를 호출할 때 시작된다.
> 10. UDP는 소켓 하나로 여러 클라이언트와 통신할 수 있다.
> 11. 통신 소켓은 클라이언트와의 통신이 끝날 때, 대기 소켓은 서버가 끝날 때 닫는다.

<details><summary><b>정답 보기</b></summary>

| 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| O | X | X | X | O | X | O | O | X | O | O |

</details>

<details><summary><b>풀이 보기</b></summary>

| # | 답 | 근거 |
|:-:|:-:|---|
| 1 | O | ★ 소켓 API로 TCP · UDP를 직접 쓴다. HTTP 같은 응용 프로토콜을 쓰지 않고 응용 프로토콜도 직접 설계한다. |
| 2 | X | 보조 스트림은 기반 스트림에 연결해야 쓸 수 있다. |
| 3 | X | 줄 구분자를 **포함하지 않는다**. |
| 4 | X | 자바는 항상 **빅 엔디안**이다. CPU를 따르는 것은 C이다. |
| 5 | O | TCP는 4가지(지역 · 원격 IP와 포트)로 구분한다. |
| 6 | X | 없다. `bind()`가 내부적으로 listen까지 한다. |
| 7 | O | 옵션은 `connect()` **전**에 바꿔야 하므로 빈 소켓 방식이 따로 있다. 서버는 빈 `ServerSocket()` → 옵션 → `bind()` |
| 8 | O | Multihomed Host에서 모든 인터페이스로 들어오는 연결을 받는다. |
| 9 | X | 운영체제가 미리 끝내 accept 큐에 넣어 둔다. `accept()`는 큐에서 꺼낼 뿐이다. |
| 10 | O | UDP는 1:N, TCP는 클라이언트마다 통신 소켓 1:1이다. |
| 11 | O | 9주차 반복 서버 코드의 구조이다. |

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 1. DB 프로그래밍](1-db-programming.md) · 다음: [3. 데이터 경계 · 옵션 · 쓰레드 ▶](3-boundary-options-thread.md)
