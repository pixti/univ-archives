# 3. 데이터 경계 · 소켓 종료 · 직렬화 · 소켓 옵션 · 멀티쓰레드

[🏠 기말 대비 목록](README.md) · [◀ 2. 소켓 기초](2-socket-basics.md) · 다음: [4. 실전 모의고사 ▶](4-mock-exam.md)

---

**범위**: [10주차 프로그램 구현 개선과 소켓 옵션](../week10-socket-options/README.md), [12주차 멀티쓰레드](../week12-multithreading/README.md), [팀 프로젝트](../project/README.md)

## 먼저 외울 것

| 항목 | 규칙 |
|---|---|
| ★ 데이터 경계 | TCP = **바이트 스트림**(경계 없음): `write()` 한 번 ≠ `read()` 한 번. UDP = 데이터그램: `send()` 한 번 = `receive()` 한 번 |
| 경계 만드는 법 | ① 구분자(`\r\n`) ② **길이 명시**(TLV, 수업 · 프로젝트 방식) ③ 고정 길이 |
| 길이만큼 읽기 | `read()` 한 번으로는 부족할 수 있다 → 반복, `readFully()`(끝나면 `EOFException`), `readNBytes()`(끝나면 읽은 만큼 반환) |
| Half-Close | `shutdownOutput()` = 출력만 닫고 **FIN 전송**, 계속 받을 수 있음. `shutdownInput()`은 FIN을 **보내지 않음** |
| 종료 감지 | 정상(FIN): `read()` −1, `readLine()` null, `readInt()`/`readFully()` `EOFException` / 비정상(RST): **`SocketException`** |
| `isConnected()` · `isClosed()` | **내 소켓의 이력**(연결한 적 있나, 내가 close했나). 상대와의 현재 연결 상태가 아님 |
| ★ 자바 직렬화 | `ObjectOutputStream`을 **먼저** 생성. 자바끼리만 통함, 2\~10배 길다 → 프로젝트는 **패킷 직렬화** |
| 소켓 옵션 | TCP_NODELAY true = Nagle 끔(실시간 게임), SO_LINGER(true, 0) = RST로 강제 종료, SO_TIMEOUT = `read()`/`accept()` 제한(`SocketTimeoutException`), SO_KEEPALIVE = 2시간 무통신 시 probe, SO_REUSEADDR = TIME_WAIT 포트 재사용(서버 재시작) |
| ★ 옵션 설정 시점 | 클라이언트 **`connect()` 전**, 서버 대기 소켓 **`bind()` 전**, 서버 통신 소켓 **`accept()` 직후** |
| ★ 쓰레드 메모리 | **Stack만 쓰레드마다 따로**, Heap(`new` 객체) · Method(static)는 **공유** → 공유 영역이 동기화 대상 |
| 쓰레드 시작 | `run()`에 코드, **`start()`** 로 시작. `run()`을 직접 부르면 새 쓰레드가 생기지 않음 |
| ★ Runnable | 다중 상속이 안 되므로 **Runnable 권장**. Runnable 객체 1개로 Thread 여러 개 → 그 필드를 **공유** |
| ★ synchronized | **객체 하나당 lock 하나**. 같은 객체로 잠근 코드끼리만 서로 기다린다. 필요한 곳(임계 영역)에만 |

![TCP 데이터 경계 해결(TLV)과 Half-Close 흐름](../week10-socket-options/images/tcp-boundary-tlv-halfclose.svg)

---

## 문제 1. TCP 데이터 경계

> 클라이언트가 키보드 입력 문자열을 **세 번에 나누어** 보낸다: ① 문자열 ② 같은 문자열 ③ `"\r\n"`. 서버는 `readLine()`으로 받아 출력한다. 사용자가 `Hello`를 입력했다.
> ① 서버의 출력은? 서버는 몇 번 출력하는가?
> ② 이런 현상이 생기는 이유는?
> ③ 지금까지의 에코 예제에서 이 문제가 드러나지 않았던 이유는?

<details><summary><b>정답 보기</b></summary>

① `HelloHello`, **한 번** 출력한다.
② TCP는 **데이터 경계가 없는 바이트 스트림**이라 `write()` 세 번으로 보낸 바이트가 수신 버퍼에 경계 없이 차례로 쌓이고, `read`는 그 순간 버퍼에 있는 만큼 읽어 오기 때문이다.
③ 데이터가 항상 `\r\n`으로 끝나고 `readLine()`으로 받아서, **개행 문자가 구분자** 역할을 했기 때문이다.

</details>

<details><summary><b>풀이 보기</b></summary>

| 과정 | 어긋나는 것 |
|---|---|
| 송신 | 응용이 보낸 단위 ≠ TCP가 전달하는 단위 (TCP가 모으거나 자를 수 있음, Nagle) |
| 수신 | 수신 버퍼에 쌓인 단위 ≠ 응용이 읽는 단위 |

- `readLine()`은 `\r\n`이 나올 때까지를 한 줄로 읽으므로, 세 번의 `write()`가 한 줄 `HelloHello`가 된다.
- 해결: 응용이 경계를 직접 만든다. 수업과 팀 프로젝트는 **고정 길이 헤더에 길이(LENGTH)를 넣는 방식**을 쓴다. 구분자 방식은 데이터 안에 구분자가 들어 있으면 깨지지만, 길이 방식은 어떤 바이트든 보낼 수 있다.
- UDP는 `send()` 한 번이 `receive()` 한 번이라 경계가 유지된다. 대신 받는 버퍼보다 크면 잘린다.
- 컴퓨터네트워크 연결: TCP 순서 번호는 **메시지가 아니라 바이트**마다 붙는다(9-1). 그래서 TCP에는 메시지 경계가 없다.

</details>

## 문제 2. 길이 헤더로 메시지 주고받기

> 빈칸을 채워 "4바이트 길이 + UTF-8 문자열"을 주고받는 코드를 완성하라.
>
> ```java
> // 송신
> byte[] body = msg.getBytes(StandardCharsets.UTF_8);
> out.①(body.length);       // DataOutputStream
> out.write(body);
> out.②();
>
> // 수신
> int len = in.③();         // DataInputStream
> byte[] buf = new byte[len];
> in.④(buf);               // len 바이트를 다 채울 때까지 읽음
> String msg = new String(buf, StandardCharsets.UTF_8);
> ```
> ⑤ ④ 대신 `in.read(buf)`를 쓰면 어떤 문제가 생길 수 있는가?

<details><summary><b>정답 보기</b></summary>

| ① | ② | ③ | ④ |
|:-:|:-:|:-:|:-:|
| `writeInt` | `flush` | `readInt` | `readFully` |

⑤ `read(buf)`는 **그 순간 수신 버퍼에 있는 만큼만** 읽고 리턴하므로 `len`보다 적게 읽을 수 있다. 나머지 바이트는 다음 메시지의 헤더로 잘못 해석된다.

</details>

<details><summary><b>풀이 보기</b></summary>

- 헤더가 고정 길이(4바이트)이므로 수신자는 먼저 4바이트를 읽어 길이를 알아내고, 그 길이만큼 읽어 송신 단위와 수신 단위를 맞춘다.
- `body.length`는 **바이트 수**이다. `msg.length()`(문자 수)를 쓰면 한글에서 틀린다.
- 상대가 도중에 끊으면 `readFully()`는 **`EOFException`** 을 던지고, `readNBytes(buf, 0, len)`은 읽은 만큼의 개수를 반환한다.
- `writeInt`는 빅 엔디안으로 쓴다. 네트워크 바이트 순서와 같다.

</details>

## 문제 3. 팀 프로젝트 패킷

> 팀 프로젝트 패킷은 `TYPE(1) · CODE(1) · LENGTH(2, 부호 없음) · DATA(LENGTH 바이트)`이고 정수는 빅 엔디안이다. 문자열은 `[UTF-8 바이트 길이 2바이트][UTF-8 바이트]`로 담는다.
> ① 요청(TYPE 1), 로그인(CODE 0x10), DATA가 문자열 `"Hi안녕"` 하나일 때 LENGTH와 헤더 4바이트(16진수)는?
> ② 한 패킷에 담을 수 있는 DATA의 최대 크기는? 5 MB 이미지는 어떻게 보냈는가?
> ③ 서버가 클라이언트가 보낸 회원 번호를 믿지 않고 ClientHandler에 로그인 정보를 저장한 이유는?

<details><summary><b>정답 보기</b></summary>

① LENGTH = **10**, 헤더 = **`01 10 00 0A`**
② **65,535바이트**. 이미지는 **32 KB 조각**(IMAGE_CHUNK, 순번 4바이트 + 조각)으로 나눠 보냈다.
③ 클라이언트는 패킷을 조작해 다른 회원 번호를 보낼 수 있다. 서버가 로그인할 때 확인한 번호와 역할을 **자기 쪽(ClientHandler)** 에 보관해야 권한을 지킬 수 있다.

</details>

<details><summary><b>풀이 보기</b></summary>

1. `"Hi안녕"`의 UTF-8 바이트 = 1 + 1 + 3 + 3 = 8
2. DATA = 문자열 길이 2바이트 + 8바이트 = **10** = 0x000A
3. 헤더 = TYPE `01`, CODE `10`, LENGTH `00 0A` (빅 엔디안, 상위 바이트 먼저)

- LENGTH는 2바이트 부호 없는 정수이므로 최대 2<sup>16</sup> − 1 = 65,535이다. 자바 `short`는 부호가 있으므로(`(short)0xFFFF` = −1) 읽을 때 `readUnsignedShort()`나 `& 0xFFFF`로 0\~65,535로 바꾼다.
- 응답 텍스트가 65,535바이트를 넘으면 여러 패킷으로 나누고 중간 패킷은 CODE = MORE(0x7E)로 표시했다.
- 이미지 전송 중에는 `setSoTimeout(30초)`로 상대가 멈춰도 무한히 기다리지 않게 했다(SO_TIMEOUT).

</details>

## 문제 4. 소켓 종료와 Half-Close

> 클라이언트가 파일을 다 보낸 뒤 서버의 "수신 완료" 응답을 받으려 한다.
> ① 클라이언트가 파일을 보내고 바로 `close()`하면 어떤 문제가 생기는가?
> ② 어떻게 해야 하는가? 서버는 파일의 끝을 어떻게 아는가?
> ③ `shutdownInput()`과 `shutdownOutput()` 중 FIN을 보내는 것은?
> ④ 상대가 정상 종료했을 때와 비정상 종료(강제 종료)했을 때 내 프로그램은 각각 어떻게 아는가?
> ⑤ `while (!socket.isClosed()) { ... }`로 상대의 종료를 감지하려는 코드의 문제는?

<details><summary><b>정답 보기</b></summary>

① `close()`는 입력 · 출력을 **모두** 닫으므로 서버의 응답을 **받을 수 없다**.
② 파일을 다 보낸 뒤 **`shutdownOutput()`**(Half-Close)으로 출력만 닫는다. FIN이 가서 서버의 `read()`가 **−1(EOF)** 을 반환하므로 서버는 파일의 끝을 안다. 서버가 응답을 보내면 클라이언트는 그것을 읽은 뒤 `close()`한다.
③ **`shutdownOutput()`**
④ 정상 종료(FIN): `read()`가 **−1**(`readLine()` null, `readInt()` `EOFException`). 비정상 종료(RST): **`SocketException`** 예외
⑤ `isClosed()`는 **내가 `close()`를 호출했는지**만 알려 준다. 상대가 끊어도 `false`이므로 반복문이 끝나지 않는다.

</details>

<details><summary><b>풀이 보기</b></summary>

| 메소드 | 동작 | FIN |
|---|---|:-:|
| `close()` | 입력 · 출력 · 소켓 모두 종료 | 보냄 |
| `shutdownOutput()` | 출력만 종료, 송신 버퍼에 남은 데이터를 다 보낸 뒤 FIN | **보냄** |
| `shutdownInput()` | 입력만 종료, 이후 `read()`는 EOF, 받은 데이터는 폐기 | 보내지 **않음** |

- 컴퓨터네트워크 연결: FIN을 보낸 쪽은 FIN_WAIT, 받은 쪽은 CLOSE_WAIT에서 남은 데이터를 보낼 수 있다(**half close**). `shutdownOutput()`이 이것을 응용에서 직접 쓰는 방법이다.
- RST는 상대가 강제로 끝났거나 재부팅되어 옛 연결을 모를 때 온다. SO_LINGER(true, 0)로 `close()`해도 FIN 대신 RST가 간다.
- 상대의 종료를 아는 방법은 `read()`의 리턴 값(−1/null/EOF)과 예외뿐이다.

</details>

## 문제 5. 자바 직렬화와 패킷 직렬화

> ① 서버와 클라이언트가 둘 다 `ObjectInputStream`을 먼저 만들면 어떻게 되는가? 이유는?
> ② 팀 프로젝트에서 자바 객체 직렬화 대신 패킷 직렬화를 쓴 이유 두 가지는?

<details><summary><b>정답 보기</b></summary>

① 둘 다 생성자에서 **멈춘다(교착 상태)**. `ObjectInputStream`은 생성될 때 상대의 스트림 헤더가 도착할 때까지 기다리고, 헤더는 상대가 `ObjectOutputStream`을 만들 때 보내지는데 양쪽 모두 그 전에 멈췄기 때문이다.
② 자바 직렬화는 **자바끼리만** 통한다(서버와 클라이언트가 다른 언어일 수 있음). 클래스 메타 정보 때문에 데이터가 **2\~10배 길다**.

</details>

<details><summary><b>풀이 보기</b></summary>

- ★ 그래서 `ObjectOutputStream`을 `ObjectInputStream`보다 **먼저** 만든다. 한쪽만 지켜도 풀리지만 양쪽 모두 출력 먼저로 맞추는 것이 안전하다.
- 직렬화할 클래스는 `Serializable`을 구현해야 하고, `readObject()`는 `Object`를 돌려주므로 원래 클래스로 형 변환한다.
- 패킷 직렬화는 형식(필드 순서, 크기, 바이트 순서)을 정해 두고 **값만** 바이트로 보낸다. 어느 언어로든 같은 형식으로 읽을 수 있다.

</details>

## 문제 6. 소켓 옵션

> ① 다음 상황에 알맞은 옵션을 쓰라.
> (가) 실시간 게임에서 작은 데이터를 모으지 않고 즉시 보내고 싶다. (나) 서버를 재시작했더니 `Address already in use`로 같은 포트에 bind할 수 없다. (다) 상대가 응답하지 않아도 `read()`에서 10초 이상 기다리지 않게 하고 싶다. (라) 두 시간 동안 아무 통신이 없을 때 상대가 살아 있는지 확인하고 싶다. (마) `close()`할 때 송신 버퍼의 데이터를 버리고 바로 강제 종료하고 싶다.
> ② 다음 소켓의 옵션 설정 시점을 쓰라. (가) 클라이언트 `Socket` (나) 서버 대기 소켓 `ServerSocket` (다) 서버 통신 소켓

<details><summary><b>정답 보기</b></summary>

①

| (가) | (나) | (다) | (라) | (마) |
|---|---|---|---|---|
| `setTcpNoDelay(true)` | `setReuseAddress(true)` | `setSoTimeout(10000)` | `setKeepAlive(true)` | `setSoLinger(true, 0)` |

② (가) **`connect()` 전** (나) **`bind()` 전** (다) **`accept()` 직후**

</details>

<details><summary><b>풀이 보기</b></summary>

| 옵션 | 기본값 | 의미 | 네트워크 개념 |
|---|---|---|---|
| TCP_NODELAY | false (Nagle 켬) | true면 모으지 않고 즉시 전송 | Nagle 알고리즘 |
| SO_REUSEADDR | false | TIME_WAIT 중인 포트도 bind 허용 | **TIME_WAIT**(2 × MSL) |
| SO_TIMEOUT | 0 (무한 대기) | 시간이 지나면 **`SocketTimeoutException`** | |
| SO_KEEPALIVE | false | 2시간 무통신 시 probe | **Keep-alive 타이머**(7200초, 75초 간격 9번) |
| SO_LINGER | −1 (사용 안 함) | (true, 0)이면 데이터 삭제 후 **RST** | **RST** |

- ★ 연결 과정(3-way 핸드셰이크)에서 쓰이는 옵션(버퍼 크기 등)은 연결 **전에** 정해야 한다. 그래서 빈 `Socket()` → 옵션 → `connect()`, 빈 `ServerSocket()` → 옵션 → `bind()` 방식이 따로 있다.
- 통신 소켓은 `accept()`가 만들어 주므로 받은 **직후**에 설정한다.
- `ServerSocket`은 SO_TIMEOUT(`accept()` 대기), SO_REUSEADDR, SO_RCVBUF만 지원한다.

</details>

## 문제 7. 쓰레드 기초

> ① 쓰레드마다 따로 가지는 메모리 영역과 모든 쓰레드가 공유하는 영역은?
> ② `Thread th = new MyThread(); th.run();`의 문제는?
> ③ Thread 상속보다 Runnable 구현을 권장하는 이유는?
> ④ main 쓰레드가 작업 쓰레드의 계산 결과를 써야 한다. 무엇을 호출하는가? 작업 쓰레드를 멈추게 하려면?

<details><summary><b>정답 보기</b></summary>

① 따로: **Stack**(지역 변수 · 매개변수), Native Method Stack, PC Register / 공유: **Heap**(`new`로 만든 객체), **Method 영역**(static 변수)
② 새 쓰레드가 생기지 않고 **main 쓰레드가 `run()`을 그냥 메소드로 호출**한다. `th.start()`를 써야 한다.
③ 자바는 **다중 상속이 안 되므로** Thread를 상속하면 다른 클래스를 상속할 수 없다.
④ **`join()`** 으로 끝날 때까지 기다린다. 멈추게 하려면 **`interrupt()`** 나 flag로 **요청**하고, 그 쓰레드가 스스로 `return`한다.

</details>

<details><summary><b>풀이 보기</b></summary>

- 동기화 문제는 **공유 영역**(Heap의 객체, static 변수)에서만 생긴다. 지역 변수는 쓰레드마다 따로라 문제가 없다.
- `start()`는 JVM에게 쓰레드를 만들어 `run()`을 실행해 달라고 요청한다.
- 쓰레드는 `run()`이 리턴되면 끝나고, 자바 프로그램은 **마지막 쓰레드**가 끝날 때 끝난다(main이 먼저 끝나도 다른 쓰레드가 돌면 계속 실행).

</details>

## 문제 8. 동기화

> 다음 코드에서 두 쓰레드가 같은 `Withdraw` 객체(`r`)로 만들어졌다.
>
> ```java
> class Account {
>     int balance = 1000;
>     void withdraw(int money) {
>         if (balance >= money) {
>             try { Thread.sleep(1000); } catch (Exception e) {}
>             balance -= money;
>         }
>     }
> }
> class Withdraw implements Runnable {
>     Account acc = new Account();
>     public void run() {
>         while (acc.balance > 0) {
>             int money = (int)(Math.random() * 3 + 1) * 100;
>             acc.withdraw(money);
>             System.out.println("balance:" + acc.balance);
>         }
>     }
> }
> // main: Runnable r = new Withdraw(); new Thread(r).start(); new Thread(r).start();
> ```
> ① 잔액이 음수가 될 수 있는 이유는? ② 임계 영역은 어디이고 어떻게 고치는가? ③ main에서 `new Thread(new Withdraw())`로 쓰레드를 두 개 만들면 동기화가 필요한가?

<details><summary><b>정답 보기</b></summary>

① 한 쓰레드가 `if (balance >= money)`를 **통과한 뒤 출금하기 전에** 다른 쓰레드가 끼어들어 먼저 출금하기 때문이다. 예: 잔액 100원에서 두 쓰레드가 모두 `100 >= 100`을 통과 → 둘 다 100원을 빼 **−100**.
② `withdraw()`의 **검사 + 출금** 전체가 임계 영역이다. `synchronized void withdraw(int money)`로 바꾸거나 블록을 `synchronized (this) { ... }`로 감싼다.
③ **필요 없다.** `Withdraw` 객체가 둘이므로 `Account`도 둘이 되어 공유하는 객체가 없다.

</details>

<details><summary><b>풀이 보기</b></summary>

- Runnable 객체 **하나**로 Thread를 여러 개 만들면 그 Runnable의 필드(`acc`)를 **공유**한다. 공유 객체 하나 → 동기화 문제
- `balance -= money`도 읽기 → 빼기 → 저장으로 나뉘어 겹치면 한쪽 출금이 덮어써져 잔액이 **늘어나는** 결과도 나온다.
- ★ lock은 **객체 하나당 하나**이다. `synchronized` 메소드는 `this`를 잠그므로, 같은 `Account`의 `withdraw()`를 부르는 쓰레드끼리만 서로 기다린다. 서로 다른 객체를 쓰는 쓰레드는 기다리지 않는다(필요도 없다).
- synchronized는 성능을 떨어뜨리므로 **임계 영역에만** 쓴다. 📝 ★ 중요한 것은 임계 영역을 찾을 수 있는가이다.

</details>

## 문제 9. 멀티쓰레드 서버

> ① 멀티쓰레드 에코 서버에서 main 쓰레드와 작업 쓰레드가 하는 일은?
> ② 다중 채팅 서버에서 동기화해야 하는 공유 데이터와 작업은?
> ③ 팀 프로젝트는 남은 수량 1개인 리워드에 두 서포터가 동시에 신청하는 문제를 `synchronized`가 아니라 무엇으로 해결했는가? 그 이유는?

<details><summary><b>정답 보기</b></summary>

① main 쓰레드는 `while (true)`로 **`accept()`를 반복**하고, 연결마다 통신 소켓을 넘겨 **쓰레드를 만든다**. 작업 쓰레드(ClientHandler)는 그 클라이언트와 읽기 · 쓰기를 한다.
② 모든 쓰레드가 공유하는 **클라이언트 목록**의 **추가 · 삭제 · 전체 전송**
③ **DB 행 잠금**(`SELECT … FOR UPDATE`)을 트랜잭션 안에서 걸었다. `synchronized`는 한 서버 프로세스 안의 쓰레드끼리만 막지만, 행 잠금은 **서버가 여러 대여도** 정합성을 지킨다.

</details>

<details><summary><b>풀이 보기</b></summary>

- 기본 소켓 서버는 `accept()`, `readLine()`이 블로킹이라 한 번에 한 클라이언트만 처리한다. 동시 처리 방법은 멀티프로세스, **멀티쓰레드**, 논블로킹 I/O, 비동기 I/O이고 자바는 멀티프로세스를 지원하지 않는다.
- 채팅처럼 보내기와 받기가 동시에 일어나는 클라이언트는 송신 쓰레드와 수신 쓰레드를 나눈다.
- 채팅 서버에서 한 쓰레드가 목록을 돌며 전송하는 중에 다른 쓰레드가 목록에서 삭제하면 오류가 나므로 세 작업을 같은 객체로 `synchronized` 한다.
- 프로젝트의 행 잠금 흐름: 트랜잭션 시작 → 서포터 행과 리워드 행을 `FOR UPDATE`로 잠금 → 재고 확인 → 차감 · 후원 저장 → 커밋. 다른 트랜잭션은 잠금에서 기다렸다가 재고 0을 보고 STOCK으로 롤백된다. 1부 [문제 6](1-db-programming.md#문제-6-jdbc-트랜잭션-코드)의 트랜잭션과 이 문제의 동시성이 만나는 지점이다.

</details>

## 문제 10. O / X

> 1. TCP에서 `write()`를 세 번 호출하면 수신 측도 `read()`를 세 번 호출해야 모두 받는다.
> 2. UDP는 `send()` 한 번으로 보낸 데이터를 `receive()` 한 번으로 받는다.
> 3. `shutdownInput()`을 호출하면 상대에게 FIN이 전송된다.
> 4. 상대가 연결을 끊으면 내 소켓의 `isConnected()`는 `false`가 된다.
> 5. 자바 직렬화된 객체는 C++ 프로그램이 그대로 읽을 수 있다.
> 6. TCP_NODELAY의 기본값은 false이며, 이는 Nagle 알고리즘을 쓴다는 뜻이다.
> 7. SO_TIMEOUT 시간이 지나면 `read()`는 −1을 반환한다.
> 8. 서버 통신 소켓의 옵션은 `accept()` 직후에 설정한다.
> 9. static 변수는 쓰레드마다 따로 있다.
> 10. `synchronized` 메소드끼리는 객체가 달라도 서로 기다린다.

<details><summary><b>정답 보기</b></summary>

| 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| X | O | X | X | X | O | X | O | X | X |

</details>

<details><summary><b>풀이 보기</b></summary>

| # | 답 | 근거 |
|:-:|:-:|---|
| 1 | X | 경계가 없으므로 횟수가 맞을 보장이 없다(문제 1의 `HelloHello`). |
| 2 | O | 데이터그램 단위로 경계가 유지된다. |
| 3 | X | `shutdownInput()`은 FIN을 보내지 않는다. FIN은 `shutdownOutput()` · `close()` |
| 4 | X | 연결한 **적이 있는지**이므로 계속 `true`이다. |
| 5 | X | 자바끼리만 통한다. |
| 6 | O | 모든 TCP는 Nagle이 기본이다. |
| 7 | X | **`SocketTimeoutException`** 이 발생한다. −1은 정상 종료(FIN)이다. |
| 8 | O | 통신 소켓은 `accept()`가 만들기 때문이다. |
| 9 | X | Method 영역에 있어 **공유**된다. 따로 있는 것은 Stack(지역 변수)이다. |
| 10 | X | lock은 객체마다 하나이므로 **같은 객체**일 때만 기다린다. |

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 2. 소켓 기초](2-socket-basics.md) · 다음: [4. 실전 모의고사 ▶](4-mock-exam.md)
