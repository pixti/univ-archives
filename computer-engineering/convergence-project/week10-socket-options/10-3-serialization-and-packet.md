# 10-3. 데이터 직렬화: 자바 직렬화와 패킷 직렬화

[🏠 10주차 학습 가이드](README.md) · [◀ 10-2. TCP 소켓 종료](10-2-socket-close-and-half-close.md) · 다음: [10-4. 소켓 옵션 ▶](10-4-socket-options.md)

---

## 1. 데이터 직렬화

| 구분 | 구조 | 예 |
|---|---|---|
| 응용 프로그램 데이터 | **병렬 구조** | 객체의 멤버 변수들(이름, 주소, 나이가 각각 따로 있음) |
| 자바 입 · 출력 스트림 | **직렬 구조** | 바이트 단위 처리만 지원(한 줄로 이어진 바이트) |

- 병렬 구조 데이터(객체)는 바이트형이 아니므로 그대로는 스트림으로 파일에 저장하거나 네트워크로 보낼 수 없다.
- 파일에 저장하거나 네트워크로 보내려면 **직렬 형태의 바이트 단위로 변환**해야 한다.

| 용어 | 변환 |
|---|---|
| **직렬화**(Serialization) | 병렬 구조 데이터 → 직렬 구조 데이터 (객체 → 바이트 배열) |
| **역직렬화**(Deserialization) | 직렬 구조 데이터 → 병렬 구조 데이터 (바이트 배열 → 객체) |

📝 데이터는 병렬 구조이지만 통신은 직렬 구조이다. 병렬을 직렬로 바꾸고, 필요하다면 역직렬화를 한다.

```mermaid
flowchart LR
    subgraph A["송신 측"]
        o1["Person 객체<br/>name · address · age"]
    end
    subgraph B["수신 측"]
        o2["Person 객체<br/>name · address · age"]
    end
    o1 -->|"직렬화"| bytes["바이트 열<br/>▮▮▮▮▮▮▮▮▮▮"]
    bytes -->|"전송 · 저장"| bytes2["바이트 열<br/>▮▮▮▮▮▮▮▮▮▮"]
    bytes2 -->|"역직렬화"| o2
```

- 강의 자료 그림: 객체 → **직렬화** → 바이트 열 → `write()` → 저장/통신(**파일** 또는 **소켓**), 반대로 파일 · 소켓 → `read()` → 바이트 열 → **역직렬화** → 객체.

```java
class Person {
    private String name;
    private String address;
    private int age;
}
```

```text
병렬 구조 (객체)                    직렬 구조 (바이트 열)
  이름  [홍길동]
  주소  [경상북도 구미시 양호동]  ── 직렬화 ──▶  [홍길동][경상북도 구미시 양호동][25]
  나이  [25]
```

- 강의 자료는 패킷 직렬화(3절)를 설명할 때도 같은 그림을 쓴다.

직렬화 방법은 두 가지를 배운다.

| 방법 | 설명 | 상대가 다른 언어여도 되는가 |
|---|---|---|
| ① **자바 직렬화** | `java.io`가 제공하는 `Serializable` + `ObjectOutputStream`/`ObjectInputStream` | **안 된다** (자바끼리만) |
| ② **패킷 직렬화** | 패킷 형식을 직접 정의하고, 멤버 변수를 바이트 배열로 직접 바꿔 이어 붙인다. | 된다 |

---

## 2. 자바 직렬화

`java.io` 패키지가 직렬화 관련 클래스를 제공한다.

| 클래스 | 설명 |
|---|---|
| `Serializable` | 객체 직렬화를 할 클래스를 정의(인터페이스) |
| `ObjectOutputStream` | 객체를 직렬화하여 저장 · 전송. 메소드 `writeObject()` |
| `ObjectInputStream` | 데이터를 읽어 객체로 역직렬화. 메소드 `readObject()` |

직렬화 과정은 3단계이다. ① 직렬화 가능한 클래스 구현 → ② 객체 직렬화 및 전송 → ③ 직렬화된 객체 데이터 수신 및 역직렬화

### ① 직렬화 가능한 클래스 구현

```java
import java.io.Serializable;

public class Person implements Serializable {
    static final long serialVersionUID = 1L;
    private String name;
    private String address;
    private transient int age;       // 직렬화에서 제외
    // 이하 생략 (생성자 및 Getter/Setter 메소드 구현)
}
```

- 직렬화 대상: `java.io.Serializable` 인터페이스를 구현한 클래스의 객체. 클래스의 **멤버 변수는 직렬화 대상**이고, **메소드는 대상이 아니다**.
- **`serialVersionUID`**: 객체(클래스)의 버전을 나타낸다.
  - 장치 A, B가 Person 객체를 주고받는다면 두 장치 모두 Person 클래스를 갖고 있어야 하고, 둘의 Person 클래스가 같은지 확인해야 한다.
  - 직렬화할 때의 `serialVersionUID`와 역직렬화할 때의 값이 **다르면 예외(`InvalidClassException`)가 발생**하여 역직렬화할 수 없다.
  - 지정하지 않으면 컴파일러(정확히는 JVM이 클래스 구조로 계산)가 값을 정한다. 이 경우 필드 하나만 바꿔도 값이 달라질 수 있으므로 직접 지정하는 것이 좋다. `1L`은 개발자가 임의로 정한 값이다.
- **`transient`**: 이 키워드를 붙인 멤버 변수는 직렬화에서 **제외**된다. 위 Person은 `name`과 `address`만 직렬화되고, 받은 쪽에서 `age`는 기본값(0)이 된다.

### ② 객체 직렬화 및 전송

`ObjectOutputStream`은 보조 스트림이므로 기반 스트림(소켓의 `OutputStream`)이 필요하다. `writeObject()`로 객체를 보낸다.

```java
cliSocket = new Socket(host, port);                    // 클라이언트가 서버에 접속
OutputStream os = cliSocket.getOutputStream();         // 출력 스트림 개설
ObjectOutputStream oos = new ObjectOutputStream(os);
Person person = new Person("홍길동", "경북 구미시 양호동", 25);
oos.writeObject(person);                               // 직렬화 + 전송
```

### ③ 직렬화된 객체 데이터 수신 및 역직렬화

`ObjectInputStream`도 보조 스트림이다. `readObject()`는 `Object`를 반환하므로 **원래 클래스로 형 변환**해야 한다.

```java
commSocket = listenSocket.accept();
InputStream is = commSocket.getInputStream();
ObjectInputStream ois = new ObjectInputStream(is);
Person person = (Person) ois.readObject();             // 수신 + 역직렬화 + 형 변환
String name = person.getName();                        // 객체 메소드 호출
```

### 자바 직렬화 주의사항

**① 입 · 출력 스트림 개설 순서**: ★ `ObjectOutputStream`을 `ObjectInputStream`보다 **먼저** 만든다.

```java
ObjectOutputStream oos = new ObjectOutputStream(os);   // 먼저
ObjectInputStream ois = new ObjectInputStream(is);     // 나중
```

📝 혹시 나중에 쓰게 되면 항상 코드 순서상 output이 input보다 먼저 나와야 한다. 순서가 바뀌면 자바에서 동작하지 않는다.

> ⚠ **주의:** 강의 자료는 "ObjectInputStream을 먼저 개설하면 writeObject()를 호출하여도 해당 객체를 전송하지 않음"이라고 설명한다. 정확한 원인은 다음과 같다. `ObjectOutputStream`은 생성될 때 **스트림 헤더**를 상대에게 보내고, `ObjectInputStream`은 생성될 때 상대의 스트림 헤더가 **도착할 때까지 블록**된다(JDK 문서). 서버와 클라이언트가 둘 다 `ObjectInputStream`을 먼저 만들면 서로 상대의 헤더를 기다리며 생성자에서 멈춰 `writeObject()`까지 가지 못한다(교착 상태). 한쪽이라도 `ObjectOutputStream`을 먼저 만들면 풀리지만, 양쪽 모두 출력 먼저로 맞추는 것이 안전하다.

**② 시스템 간 데이터 교환**: 자바 직렬화는 **자바 시스템끼리** 데이터를 교환하는 방법이다. 직렬화된 자바 객체를 C++이 이해하지 못하고, C++ 구조체를 자바가 이해하지 못한다. 다른 시스템과 교환하려면 **바이트 단위로** 데이터를 교환해야 한다.

📝 자바에서는 객체 직렬화를 제공하지만 (프로젝트에서는) 사용하면 안 된다. 서버와 클라이언트는 서로 다른 언어를 쓸 수 있고, 같은 언어를 쓴다는 보장이 없기 때문이다.

**③ 직렬화 후 데이터 길이와 성능**

- 자바 직렬화는 멤버 변수의 자료형, 길이 등 **메타 정보**를 많이 포함하므로 직렬화된 데이터가 다른 방법보다 약 **2\~10배** 길어 비효율적이다.
- 역직렬화할 때 멤버 변수의 타입 검사가 매우 엄격하므로 타입 변경은 피한다.
- 직렬화 · 역직렬화 과정이 상당히 복잡하여 시간이 오래 걸린다.

### 예제: 자바 직렬화를 이용한 로그인 프로그램

```mermaid
sequenceDiagram
    participant C as 클라이언트
    participant S as 서버
    C->>S: 접속
    S->>C: LoginMessage(type = REQUEST) 로그인 정보 요청
    Note over C: ID, PWD 입력
    C->>S: LoginMessage(type = RESPONSE, id, pwd)
    Note over S: ID, PWD 확인
    S->>C: LoginMessage(type = RESULT, code = SUCCESS / FAIL_ID / FAIL_PWD)
```

프로토콜(메시지 클래스) 정의:

```text
  4바이트     4바이트      N바이트      N바이트
   (int)       (int)      (String)     (String)
┌─────────┬──────────┬────────────┬────────────┐
│  Type   │   Code   │ Value (id) │ Value (pwd)│
└─────────┴──────────┴────────────┴────────────┘
```

```java
public class LoginMessage implements Serializable {
    static final long serialVersionUID = 1L;
    private int type;      // 1 요청, 2 응답, 3 결과
    private int code;      // 1 성공, 2 ID 불일치, 3 PWD 불일치 (type 이 3일 때)
    private String id;
    private String pwd;
    // 이하 생략
}
```

- 서버: `LoginMessage.java` + `LoginServer_TCP.java`, 클라이언트: `LoginMessage.java` + `LoginClient_TCP.java`. 양쪽에 **같은 `LoginMessage` 클래스**가 있어야 한다.
- 예제용 계정은 ID `software`, PWD `1234`이다.
- 강의 자료 실행 결과: 클라이언트를 세 번 실행해 ① ID `soft` / PWD `12` → 서버 `Wrong ID`, 클라이언트 `Login Failure: Wrong ID` ② `software` / `12` → `Wrong Password` ③ `software` / `1234` → `Login Success`가 나온다. 서버는 접속마다 `Client connected.`, `Login Message Received`, `ID: ..., PWD: ...`를 찍는다.
- → 코드 [`LoginMessage` / `LoginServer_TCP` / `LoginClient_TCP`](code/README.md#자바-직렬화를-이용한-로그인-프로그램)

- `Serializable`은 메소드가 하나도 없는 인터페이스이다. `implements Serializable`은 "이 클래스의 객체는 직렬화해도 된다"는 표시만 한다(인터페이스는 자바프로그래밍 [10-2](../../../computer-engineering/java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#2-인터페이스)).

---

## 3. 패킷 직렬화

- **패킷**: 클라이언트와 서버가 주고받는 데이터 단위. 직렬화된 구조이며 **데이터 값만** 포함한다(자바 직렬화와 달리 메타 정보가 없다).
- **패킷 직렬화**: 응용 프로그램이 쓰는 객체의 멤버 변수 값을 **패킷 형식에 맞게** 바이트 배열에 저장하는 것이다.

📝 패킷 직렬화는 "직렬화를 내가 직접 만들겠다"는 것이다.

### 로그인 패킷 형식

앞의 "자바 직렬화를 이용한 로그인 프로그램" 프로토콜을 바꾼 것이다. 직렬화 과정을 자세히 설명하려고 꼭 필요하지 않은 필드도 여럿 넣었다.

```mermaid
flowchart LR
    subgraph H["헤더 (고정 길이 9바이트)"]
        direction LR
        a["Type<br/>4bit"] --- b["Code<br/>4bit"] --- c["SEQ<br/>4B"] --- d["ID Length<br/>1B"] --- e["PWD Length<br/>1B"] --- f["Body Length<br/>2B"]
    end
    subgraph D["바디 (가변 길이)"]
        direction LR
        g["ID<br/>최대 255B"] --- h["PWD<br/>최대 255B"]
    end
    H --- D
```

| 필드 | 크기 | 자료형 | 값 | 설명 |
|---|---|---|---|---|
| Type | 4비트 | byte | 1\~3 | 프로토콜 타입. 1 로그인 정보 요청, 2 로그인 정보 응답, 3 로그인 결과. 1바이트(Type + Code) 중 **상위 4비트** |
| Code | 4비트 | byte | 1\~3 | 프로토콜 코드. Type이 3일 때만 의미: 1 로그인 성공, 2 실패(ID 불일치), 3 실패(PWD 불일치). 1바이트 중 **하위 4비트** |
| SEQ | 4바이트 | int | 0 \~ 65535 | 패킷 순서 번호. 서버가 처음 보내는 로그인 정보 요청 패킷이 1이고, 이후 1씩 증가 |
| ID Length | 1바이트 | byte | 0\~255 | 바디의 ID 필드 길이(바이트) |
| PWD Length | 1바이트 | byte | 0\~255 | 바디의 PWD 필드 길이(바이트) |
| Body Length | 2바이트 | short | 0\~510 | 바디 전체 길이(= ID Length + PWD Length) |
| ID | 최대 255바이트 | String | | 입력한 ID 문자열 |
| PWD | 최대 255바이트 | String | | 입력한 PWD 문자열 |

- Type과 Code는 4비트 데이터이지만 자바에 비트 단위 자료형이 없어 `byte`를 쓴다.
- 헤더 길이 = 1(Type+Code) + 4(SEQ) + 1 + 1 + 2 = **9바이트** (`Packet.LEN_HEADER`).
- 수신 측은 10-1의 TLV와 같은 방식으로 받는다. ① 고정 길이 헤더 9바이트를 `readFully()`로 받고 → ② 헤더의 **Body Length**만큼 바디를 받는다. 바디 안의 ID와 PWD 경계는 **ID Length**, **PWD Length**로 나눈다.

> ⚠ **주의:** 강의 자료의 메시지 클래스(73쪽)에는 `private short seq;`, `private int bodyLength;`로 되어 있는데, 필드 표(SEQ 4바이트 Integer, Body Length 2바이트 Short)와 74쪽 그림, 그리고 실제 예제 코드 `Message.java`(`int seqNo`, `short bodyLength`)와 **서로 바뀌어 있다**. 표와 코드가 맞다: **SEQ는 int(4바이트), Body Length는 short(2바이트)**.

> ⚠ **주의:** 표의 SEQ 값 범위 "0 \~ 65535"는 2바이트 부호 없는 정수의 범위이다. 4바이트 int는 −2,147,483,648 \~ 2,147,483,647까지 담을 수 있다. 강의에서 순서 번호를 그 범위로 쓰기로 정한 것으로 이해하면 된다.

> ⚠ **주의:** ID Length, PWD Length는 "0\~255"라고 되어 있지만 자바 `byte`는 부호가 있어(−128 \~ 127) 128 이상을 그대로 읽으면 음수가 된다. 예제 코드는 ID가 128바이트 이상이면 `new byte[음수]`에서 예외가 난다(직접 확인: 200바이트 ID → ID Length −56). 255까지 쓰려면 읽을 때 `idLength & 0xff`로 부호 없는 값으로 바꿔야 한다.

### 응용 프로그램에서 쓰는 메시지 클래스

```java
public class Message {
    private byte type;          // 4비트 (비트 자료형이 없어 byte)
    private byte code;          // 4비트
    private int seqNo;          // 4바이트
    private byte idLength;      // 1바이트
    private byte pwdLength;     // 1바이트
    private short bodyLength;   // 2바이트
    private String id;
    private String pwd;
    // 생성자 및 관련 메소드 생략
}
```

### 패킷 직렬화 / 역직렬화 과정

```mermaid
flowchart TB
    obj["Message 객체<br/>type · code · seqNo · idLength · pwdLength · bodyLength · id · pwd"]
    subgraph T["멤버 변수의 자료형"]
        t1["bit | bit"] --- t2["int"] --- t3["byte"] --- t4["byte"] --- t5["short"] --- t6["String"] --- t7["String"]
    end
    subgraph B["멤버 변수별 바이트 배열 (경계 구분됨)"]
        b1["byte[1]"] --- b2["byte[4]"] --- b3["byte[1]"] --- b4["byte[1]"] --- b5["byte[2]"] --- b6["byte[]"] --- b7["byte[]"]
    end
    P["패킷 바이트 배열 byte[] (경계 구분 안 됨)"]
    obj --> T
    T -->|"직렬화 ↓ / 역직렬화 ↑"| B
    B -->|"하나로 합침 ↓ / 길이로 나눔 ↑"| P
```

| 과정 | 단계 |
|---|---|
| **직렬화** | ① 메시지 객체는 멤버 변수의 자료형에 맞게 데이터를 갖고 있다. ② 각 멤버 변수를 바이트 배열로 바꾼다(Type과 Code는 한 바이트로 합친 뒤). 이때까지는 멤버 변수끼리 경계가 구분된다. ③ 각 바이트 배열을 하나의 패킷 바이트 배열로 합친다. 패킷 바이트 배열에서는 멤버 변수의 경계가 **구분되지 않는다**. |
| **역직렬화** | ① 패킷 바이트 배열에서 각 멤버 변수의 길이에 맞게 경계를 나눈다. ② 각 바이트 배열을 자기 자료형으로 바꾼다. ③ 메시지 클래스 객체에 저장한다. |

### 변환 메소드 (Packet.java)

| 메소드 | 변환 | 핵심 |
|---|---|---|
| `bitsToByte(type, code)` | 4비트 2개 → 1바이트 | `(0x0f & type) << 4 \| (0x0f & code)` |
| `byteToBits(data)` | 1바이트 → 4비트 2개 | `(data >> 4) & 0x0f`, `data & 0x0f` |
| `intToBytes(data)` | int → byte[4] | `(data >> 24) & 0xff`, `>> 16`, `>> 8`, `>> 0` |
| `bytesToInt(data)` | byte[4] → int | `(0xff & data[0]) << 24 \| ... \| (0xff & data[3])` |
| `shortToBytes(data)` | short → byte[2] | `(data >> 8) & 0xff`, `data & 0xff` |
| `bytesToShort(data)` | byte[2] → short | `(0xff & data[0]) << 8 \| (0xff & data[1])` |

```java
public static byte bitsToByte(byte type, byte code) {
    return (byte) (
        (0x0f & type) << 4 |   // Type: 상위 4비트
        (0x0f & code) << 0     // Code: 하위 4비트
    );
}
```

강의 자료 그림의 예: Type = 5(`0101`), Code = 2(`0010`)

```text
0x0F    0000 1111            0x0F    0000 1111
Type  & 0000 0101            Code  & 0000 0010
&결과   0000 0101            &결과   0000 0010
<<4결과 0101 0000            <<0결과 0000 0010
                 OR(|) 결과  0101 0010  (= 0x52)
```

`0x0f &`는 하위 4비트만 남겨, 혹시 4비트를 넘는 값이 들어와도 옆 필드를 침범하지 않게 한다.

또 다른 예: Type = 3(`0011`), Code = 2(`0010`)

```text
0x0f & type  = 0000 0011   →  << 4  →  0011 0000
0x0f & code  = 0000 0010   →  << 0  →  0000 0010
                                   OR  →  0011 0010  = 0x32 = 50
```

```java
public static byte[] intToBytes(int data) {
    return new byte[] {
        (byte) ((data >> 24) & 0xff),   // 가장 높은 바이트부터
        (byte) ((data >> 16) & 0xff),
        (byte) ((data >> 8) & 0xff),
        (byte) ((data >> 0) & 0xff),
    };
}

public static int bytesToInt(byte[] data) {
    return (int) (
        (0xff & data[0]) << 24 |
        (0xff & data[1]) << 16 |
        (0xff & data[2]) << 8  |
        (0xff & data[3]) << 0
    );
}
```

- `>>`로 원하는 바이트를 맨 아래로 내린 뒤 `& 0xff`로 그 바이트만 남긴다.
- 되돌릴 때 `0xff &`를 하는 이유: `byte`는 부호가 있어 `(byte)0x80`을 그냥 `int`로 바꾸면 `0xFFFFFF80`(음수)이 된다. `0xff &`로 상위 비트를 0으로 만든 뒤 자리로 올린다.
- 높은 자리 바이트를 먼저 놓는 이 순서를 **빅 엔디언**(big-endian, 네트워크 바이트 순서)이라고 한다. `DataOutputStream.writeInt()`도 같은 순서이다.

💡 **참고:** 서버가 받는 로그인 응답 패킷(ID `software`, PWD `1234`, SEQ 2)을 `Packet.convertBytesToHex()`로 찍으면 다음과 같다(직접 실행하여 확인).

```text
20 00000002 08 04 000c 736f667477617265 31323334
│  │        │  │  │    └ ID "software"   └ PWD "1234"
│  │        │  │  └ Body Length 12
│  │        │  └ PWD Length 4
│  │        └ ID Length 8
│  └ SEQ 2
└ Type 2 · Code 0
```

### 예제: 패킷 직렬화를 이용한 로그인 프로그램

동작은 자바 직렬화 예제와 같다(접속 → 서버가 요청 → 클라이언트가 ID · PWD 응답 → 서버가 결과 전송).

| 구분 | 파일 | 설명 |
|---|---|---|
| 서버 · 클라이언트 공통 | `Packet.java` | 자료형 데이터 ↔ 바이트 배열 변환, 바이트 배열들을 하나의 패킷 바이트 배열로 합침 |
| 서버 · 클라이언트 공통 | `Message.java` | 패킷 바이트 배열을 각 자료형 길이에 맞게 나눔, 자료형 데이터를 객체에 저장 |
| 서버 | `LoginPacketServer_TCP.java` | 서버 프로그램 |
| 클라이언트 | `LoginPacketClient_TCP.java` | 클라이언트 프로그램 |

순서 번호는 서버 요청 1 → 클라이언트 응답 2 → 서버 결과 3으로 늘어난다.

강의 자료 실행 결과(받은 패킷의 필드를 찍은 것):

| 받는 쪽 | 패킷 | Type | Code | Seq | ID Len | PWD Len | Body Len | ID / PWD | 이어서 찍는 줄 |
|---|---|---|---|---|---|---|---|---|---|
| 클라이언트 | 로그인 정보 요청 | 1 | 0 | 1 | 0 | 0 | 0 | (없음) | `Login Request Received` → ID · Password 입력 |
| 서버 | 로그인 정보 응답 | 2 | 0 | 2 | 8 | 4 | 12 | `software` / `1234` | `Login Response Received`, `Login Success` |
| 클라이언트 | 로그인 결과 | 3 | 1 | 3 | 0 | 0 | 0 | (없음) | `Login Result Received`, `>> Login success` |

→ 코드 [`Packet` / `Message` / `LoginPacketServer_TCP` / `LoginPacketClient_TCP`](code/README.md#패킷-직렬화를-이용한-로그인-프로그램)

---

## 정리

| 비교 | 자바 직렬화 | 패킷 직렬화 |
|---|---|---|
| 구현 | `Serializable` + `writeObject()`/`readObject()` | 패킷 형식 정의 + 자료형 ↔ 바이트 배열 변환을 직접 구현 |
| 담기는 정보 | 값 + 메타 정보(클래스 이름, 필드 타입 등) | **값만** |
| 길이 | 약 2\~10배 길다 | 필요한 만큼만 |
| 다른 언어와 통신 | 불가 | 가능 (형식만 맞추면 된다) |
| 주의 | `serialVersionUID` 일치, `ObjectOutputStream` 먼저 생성, `transient` 제외 | 바이트 순서, `byte`의 부호, 헤더 → 바디 두 번 수신 |

---

## 종합 연습문제

### 문제 1. 자바 직렬화 교착 상태와 패킷 직렬화

> ① 서버와 클라이언트가 둘 다 `ObjectInputStream`을 먼저 만들면 어떻게 되는가? 이유는?
> ② 팀 프로젝트에서 자바 객체 직렬화 대신 패킷 직렬화를 쓴 이유 두 가지는?
> ③ (O / X) 자바 직렬화된 객체는 C++ 프로그램이 그대로 읽을 수 있다.

<details><summary><b>정답 · 풀이 보기</b></summary>

① 둘 다 생성자에서 **멈춘다(교착 상태)**. `ObjectInputStream`은 생성될 때 상대의 스트림 헤더가 도착할 때까지 기다리고, 헤더는 상대가 `ObjectOutputStream`을 만들 때 보내지는데 양쪽 모두 그 전에 멈췄기 때문이다.
② 자바 직렬화는 **자바끼리만** 통한다(서버와 클라이언트가 다른 언어일 수 있음). 클래스 메타 정보 때문에 데이터가 **2\~10배 길다**.
③ **X** — 자바 직렬화 형식에는 자바 클래스 메타 정보가 들어 있어 다른 언어는 해석할 수 없다. 다른 언어와는 패킷 직렬화를 쓴다.

**① 교착이 생기는 과정**

| 시점 | 서버 | 클라이언트 |
|:-:|---|---|
| 1 | `new ObjectInputStream(in)` → 클라이언트의 스트림 헤더 대기 | `new ObjectInputStream(in)` → 서버의 스트림 헤더 대기 |
| 2 | 멈춤 (`new ObjectOutputStream`까지 못 감) | 멈춤 |
| 결과 | 양쪽 모두 헤더를 보내지 못한 채 서로 영원히 기다림 | |

- ★ 그래서 양쪽 모두 **`ObjectOutputStream`을 먼저** 생성한다(생성 후 `flush()`하면 헤더가 즉시 나간다).

</details>

---

[🏠 10주차 학습 가이드](README.md) · [◀ 10-2. TCP 소켓 종료](10-2-socket-close-and-half-close.md) · 다음: [10-4. 소켓 옵션 ▶](10-4-socket-options.md)
