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

**바이트가 이동하는 과정**

```text
클라이언트 응용   write("Hello")  write("Hello")  write("\r\n")
                    │                │                │
송신 버퍼         [H e l l o H e l l o \r \n]   ← 경계 없이 이어 붙음
                    │  TCP가 알아서 나눠(또는 모아) 전송
수신 버퍼         [H e l l o H e l l o \r \n]
                    │
서버 응용         readLine() → "\r\n"까지 한 줄 → "HelloHello"
```

| 과정 | 어긋나는 것 |
|---|---|
| 송신 | 응용이 보낸 단위 ≠ TCP가 전달하는 단위 (TCP가 모으거나 자를 수 있음, Nagle) |
| 수신 | 수신 버퍼에 쌓인 단위 ≠ 응용이 읽는 단위 |

- `readLine()`은 `\r\n`이 나올 때까지를 한 줄로 읽으므로, 세 번의 `write()`가 한 줄 `HelloHello`가 된다. 줄 구분자가 마지막에 한 번만 있으므로 **한 번** 출력된다.
- ③ 지금까지의 에코 예제는 "한 줄 쓰고 `\r\n` → 상대가 `readLine()`"의 짝이 항상 맞았다. 메시지 끝마다 구분자가 있었으므로 TCP가 어떻게 나누어 보내든 `readLine()`이 경계를 되살렸다.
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

**송신 · 수신 짝 맞추기**

| 송신 (`DataOutputStream`) | 보내는 바이트 | 수신 (`DataInputStream`) |
|---|---|---|
| ① `writeInt(body.length)` | 길이 4바이트 (빅 엔디안) | ③ `readInt()` → 4바이트를 읽어 `len` |
| `write(body)` | 본문 len바이트 | ④ `readFully(buf)` → len바이트를 **다 채울 때까지** |
| ② `flush()` | (버퍼에 남은 것을 내보냄) | |

- 쓰는 메소드와 읽는 메소드는 **짝**이다: `writeInt` ↔ `readInt`, `writeShort` ↔ `readShort`, `writeUTF` ↔ `readUTF`
- 헤더가 고정 길이(4바이트)이므로 수신자는 먼저 4바이트를 읽어 길이를 알아내고, 그 길이만큼 읽어 송신 단위와 수신 단위를 맞춘다.

**⑤ `read(buf)`가 덜 읽는 예**: 1,000바이트 메시지가 300 + 700으로 나뉘어 도착했다.

| 호출 | 그 순간 수신 버퍼 | `read(buf)` 결과 | `readFully(buf)` 결과 |
|---|---|---|---|
| 첫 호출 | 300바이트 | **300 반환**하고 리턴 (buf 뒷부분 700은 빈칸) | 300을 채우고 **계속 기다림** |
| 나머지 도착 | 700바이트 | 다음 `readInt()`가 이 700바이트의 앞 4바이트를 **길이로 잘못 해석** | 700을 마저 채우고 리턴 |

- `read(buf)`를 쓰려면 반환값을 더해 가며 len이 될 때까지 반복해야 한다. `readFully()`가 그 반복을 대신한다.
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

**① 패킷 조립**

1. `"Hi안녕"`의 UTF-8 바이트 = H(1) + i(1) + 안(3) + 녕(3) = **8**
2. DATA = [문자열 길이 2바이트] + [문자열 8바이트] = 2 + 8 = **10** = 0x000A
3. 헤더 = TYPE `01`, CODE `10`, LENGTH `00 0A` (빅 엔디안, 상위 바이트 먼저)

```text
| TYPE | CODE | LENGTH  | DATA (10바이트)                               |
|  01  |  10  | 00 0A   | 00 08 | 48 69 | EC 95 88 | EB 85 95          |
                          ↑길이8  ↑"Hi"   ↑"안"      ↑"녕"
전체 = 헤더 4 + DATA 10 = 14바이트
```

- ⚠ LENGTH는 **DATA의 크기**이다. 헤더 4바이트는 포함하지 않는다. 또 문자열 앞의 길이 2바이트를 빠뜨려 8로 쓰는 실수를 조심한다.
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

**②의 흐름 (Half-Close)**

| 순서 | 클라이언트 | 서버 |
|:-:|---|---|
| 1 | 파일 데이터 `write()` | `read()`로 받아 저장 |
| 2 | **`shutdownOutput()`** → 송신 버퍼를 다 보낸 뒤 FIN | |
| 3 | (입력은 열려 있음) | 남은 데이터를 읽은 뒤 `read()` = **−1** → 파일 끝을 앎 |
| 4 | `read()` / `readLine()`으로 응답 대기 | "수신 완료" `write()` |
| 5 | 응답을 읽음 → `close()` | `close()` |

**④ 종료 방식별로 보이는 것**

| 상대의 종료 | 오는 세그먼트 | `read()` | `readLine()` | `readInt()` · `readFully()` |
|---|:-:|:-:|:-:|:-:|
| 정상 (`close()` · `shutdownOutput()`) | FIN | −1 | `null` | `EOFException` |
| 비정상 (강제 종료, SO_LINGER(true, 0)) | RST | `SocketException` | `SocketException` | `SocketException` |

**⑤** `isClosed()`는 내 소켓에 대해 **내가** `close()`를 불렀는지만 기록한다. 상대가 FIN을 보내도 바뀌지 않으므로 반복문이 끝나지 않는다. 반복 조건은 `read()`의 반환값(−1 · null)으로 정해야 한다.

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

**① 교착이 생기는 과정**

| 시점 | 서버 | 클라이언트 |
|:-:|---|---|
| 1 | `new ObjectInputStream(in)` → 클라이언트의 **스트림 헤더**를 기다림 | `new ObjectInputStream(in)` → 서버의 **스트림 헤더**를 기다림 |
| 2 | 멈춤 (다음 줄의 `new ObjectOutputStream`까지 못 감) | 멈춤 |
| 결과 | 헤더는 `ObjectOutputStream`을 만들 때 보내지는데, 양쪽 모두 그 전에 멈춤 → **서로 영원히 기다림** | |

- ★ 그래서 `ObjectOutputStream`을 `ObjectInputStream`보다 **먼저** 만든다(만들고 `flush()`하면 헤더가 바로 나간다). 한쪽만 지켜도 풀리지만 양쪽 모두 출력 먼저로 맞추는 것이 안전하다.

**② 비교**

| 항목 | 자바 객체 직렬화 | 패킷 직렬화 (프로젝트) |
|---|---|---|
| 보내는 것 | 객체 + 클래스 정보(이름, 필드 이름 · 타입 등) | 정해 둔 형식의 **값만** |
| 상대 언어 | **자바만** (같은 클래스 필요) | 어느 언어든 형식만 알면 됨 |
| 크기 | 메타 정보 때문에 **2\~10배** | 최소 |
| 코드 | `writeObject()` 한 줄 | 필드마다 직접 쓰고 읽음 |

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

**① 상황 → 옵션 고르는 법**

| 상황의 핵심어 | 옵션 |
|---|---|
| 작은 데이터 · 즉시 · 실시간 · 지연 | **TCP_NODELAY** (Nagle 끔) |
| 재시작 · `Address already in use` · TIME_WAIT | **SO_REUSEADDR** |
| 제한 시간 · 무한히 기다리지 않게 · `read()` / `accept()` | **SO_TIMEOUT** |
| 오래 통신 없음 · 살아 있는지 확인 | **SO_KEEPALIVE** |
| `close()` 동작 · 버림 · 강제 종료 · RST | **SO_LINGER** |

- (마)의 SO_LINGER는 두 값을 받는다: (on, 시간). (true, 0)이면 송신 버퍼를 버리고 RST, (true, n초)이면 최대 n초까지 남은 데이터를 보내고 닫힌다.

**② 설정 시점의 원리**

| 소켓 | 만드는 방법 | 옵션 설정 시점 | 이유 |
|---|---|---|---|
| 클라이언트 | `new Socket()` → 옵션 → `connect(addr)` | **`connect()` 전** | `connect()`가 핸드셰이크를 하며 버퍼 크기 등을 상대에게 알림 |
| 서버 대기 | `new ServerSocket()` → 옵션 → `bind(port)` | **`bind()` 전** | SO_REUSEADDR는 bind할 때 검사됨, 받는 연결의 버퍼 크기도 미리 정함 |
| 서버 통신 | `Socket s = ss.accept();` → 옵션 | **`accept()` 직후** | 통신 소켓은 `accept()`가 만들어 주므로 그 전에는 설정할 대상이 없음 |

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

**① JVM 메모리 영역**

| 영역 | 저장하는 것 | 쓰레드마다? | 동기화 대상? |
|---|---|:-:|:-:|
| Stack | 지역 변수, 매개변수, 메소드 호출 정보 | **따로** | X |
| PC Register · Native Method Stack | 실행 위치, 네이티브 호출 | 따로 | X |
| Heap | `new`로 만든 객체와 그 필드 | **공유** | **O** |
| Method 영역 | 클래스 정보, **static 변수** | **공유** | **O** |

- 동기화 문제는 **공유 영역**(Heap의 객체, static 변수)에서만 생긴다. 지역 변수는 쓰레드마다 따로라 문제가 없다. 단, 지역 변수가 가리키는 **객체**가 여러 쓰레드에 공유되면 그 객체는 동기화 대상이다.

**② `run()` vs `start()`**

| 호출 | 새 쓰레드 | `run()`을 실행하는 쓰레드 | main은 |
|---|:-:|---|---|
| `th.run()` | 생기지 않음 | **main** | `run()`이 끝날 때까지 기다림 (순차 실행) |
| `th.start()` | 생김 | **새 쓰레드** | 바로 다음 줄로 진행 (동시 실행) |

- `start()`는 JVM에게 쓰레드를 만들어 그 Stack에서 `run()`을 실행해 달라고 요청한다.

**③ Thread 상속 vs Runnable 구현**

```java
class MyThread extends Thread { public void run() { … } }          // 다른 클래스를 더 상속할 수 없음
class MyTask extends Base implements Runnable { public void run() { … } }  // 상속도 하고 쓰레드 작업도 됨
new Thread(new MyTask()).start();
```

**④** `join()`은 그 쓰레드가 끝날 때까지 호출한 쓰레드(main)를 기다리게 한다. 쓰레드를 밖에서 강제로 죽이는 `stop()`은 자원 · 락을 정리하지 못해 쓰지 않는다. 대신 `interrupt()`로 신호를 보내면, 대상 쓰레드가 `isInterrupted()`를 확인하거나 `sleep()` 중 `InterruptedException`을 받아 **스스로** 정리하고 끝난다.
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

**① 잔액이 음수가 되는 순서** (잔액 100, 두 쓰레드 모두 100원 출금)

| 시점 | 쓰레드 A | 쓰레드 B | balance |
|:-:|---|---|:-:|
| 1 | `if (100 >= 100)` → 통과 | | 100 |
| 2 | `sleep(1000)` | | 100 |
| 3 | | `if (100 >= 100)` → 통과 (A가 아직 안 뺌) | 100 |
| 4 | | `sleep(1000)` | 100 |
| 5 | `balance -= 100` | | 0 |
| 6 | | `balance -= 100` | **−100** |

- 검사(`if`)와 변경(`-=`) 사이에 다른 쓰레드가 끼어든 것이 원인이다. `sleep()`은 끼어들 틈을 일부러 넓혀 문제를 잘 보이게 한 것이다.

**② 고친 코드**

```java
synchronized void withdraw(int money) {      // this(= Account 객체)의 lock을 잡음
    if (balance >= money) {
        try { Thread.sleep(1000); } catch (Exception e) {}
        balance -= money;
    }
}                                            // 메소드가 끝나면 lock을 놓음
```

- 쓰레드 A가 lock을 잡고 있는 동안 B는 `withdraw()` 입구에서 기다린다. A가 끝나 잔액이 0이 된 뒤 B가 들어오면 `if (0 >= 100)`이 거짓이라 출금하지 않는다.
- ⚠ `if` 블록만 따로 잠그거나, `balance -= money`만 잠그면 검사와 변경 사이에 여전히 끼어들 수 있다. **검사 + 변경 전체**가 임계 영역이다.

**③** Runnable 객체 **하나**로 Thread를 여러 개 만들면 그 Runnable의 필드(`acc`)를 **공유**한다. 공유 객체 하나 → 동기화 문제. `new Withdraw()`를 두 번 하면 `acc`도 두 개라 각자 자기 계좌만 쓴다.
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

**① 멀티쓰레드 서버 구조**

```java
ServerSocket ss = new ServerSocket(9000);
while (true) {
    Socket s = ss.accept();                    // main 쓰레드: 연결을 받기만 한다
    new Thread(new ClientHandler(s)).start();  // 연결마다 작업 쓰레드를 만들어 넘긴다
}
// ClientHandler.run(): s의 입출력 스트림으로 그 클라이언트와 read/write 반복, 끝나면 s.close()
```

- main이 다시 `accept()`로 돌아가므로 한 클라이언트와 대화하는 동안에도 새 연결을 받을 수 있다.

**② 채팅 서버의 공유 데이터**

| 작업 | 언제 | 동기화하지 않으면 |
|---|---|---|
| 목록에 추가 | 클라이언트 접속 | 두 쓰레드가 동시에 추가하면 하나가 사라질 수 있음 |
| 목록에서 삭제 | 클라이언트 퇴장 | 전송 반복 중 삭제되면 반복이 깨짐(`ConcurrentModificationException`) |
| 전체 전송 | 메시지 수신 | 위와 같음 |

- 세 메소드를 같은 목록 객체(`this`)로 `synchronized` 하면 한 순간에 하나만 실행된다.

**③ synchronized vs DB 행 잠금**

| 구분 | `synchronized` | `SELECT … FOR UPDATE` |
|---|---|---|
| 막는 범위 | 같은 **JVM 안**의 쓰레드 | 같은 **DB**를 쓰는 모든 트랜잭션 (서버 여러 대, 다른 프로그램 포함) |
| 잠그는 대상 | 자바 객체 | DB의 **행** (해당 리워드만) |
| 끝나는 시점 | 블록 · 메소드 종료 | 트랜잭션 `commit()` · `rollback()` |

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

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | TCP는 경계가 없어 세 번 보낸 것이 한 번에 읽힐 수도, 한 번 보낸 것이 나뉘어 읽힐 수도 있다(문제 1의 `HelloHello`). | `write()` 횟수와 `read()` 횟수는 **같다는 보장이 없다**. |
| 2 | O | UDP는 데이터그램 하나가 한 단위로 전달되므로 `send()` 한 번이 `receive()` 한 번이다. 단, 받는 버퍼가 작으면 넘치는 부분은 잘린다. | |
| 3 | X | 입력을 닫는 것은 "나는 더 안 읽겠다"는 내 쪽 결정이라 상대에게 알릴 세그먼트가 없다. | FIN은 `shutdownOutput()`이나 `close()`가 보낸다. `shutdownInput()`은 FIN을 **보내지 않는다**. |
| 4 | X | `isConnected()`는 이 소켓이 연결된 **적이 있는지**를 돌려주므로 한 번 연결되면 계속 `true`이다. | 상대의 종료는 `read()`의 **−1 · null · 예외**로만 알 수 있다. |
| 5 | X | 자바 직렬화 형식에는 자바 클래스 정보가 들어 있어 다른 언어는 해석할 수 없다. | 자바 직렬화는 **자바끼리만** 통한다. 다른 언어와는 패킷 직렬화를 쓴다. |
| 6 | O | 모든 TCP는 작은 세그먼트를 줄이려고 Nagle이 기본으로 켜져 있다. `setTcpNoDelay(true)`가 Nagle을 **끈다**(이름이 반대라 헷갈림 주의). | |
| 7 | X | 시간 초과는 "아직 안 왔다"이지 "끝났다"가 아니다. 예외를 잡고 계속 기다리거나 포기할 수 있다. | SO_TIMEOUT이 지나면 **`SocketTimeoutException`** 이 발생한다. −1은 정상 종료(FIN)이다. |
| 8 | O | 통신 소켓은 `accept()`가 만들어 돌려주므로 그 직후가 가장 빠른 시점이다. | |
| 9 | X | static 변수는 클래스에 하나뿐이며 Method 영역에 있어 모든 쓰레드가 **공유**한다. | static 변수는 **공유**된다. 쓰레드마다 따로 있는 것은 Stack(지역 변수)이다. |
| 10 | X | `synchronized` 메소드는 `this`의 lock을 잡는다. 객체가 다르면 lock도 달라 서로 기다리지 않는다. | `synchronized` 메소드끼리는 **같은 객체**일 때만 서로 기다린다. |

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 2. 소켓 기초](2-socket-basics.md) · 다음: [4. 실전 모의고사 ▶](4-mock-exam.md)
