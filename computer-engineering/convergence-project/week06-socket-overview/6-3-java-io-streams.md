# 6-3. 자바 IO 스트림

[🏠 6주차 학습 가이드](README.md) · [◀ 6-2. 프로토콜 설계](6-2-protocol-design.md) · 다음: [6-4. 소켓 기초 ▶](6-4-socket-basics.md)

---

소켓으로 데이터를 주고받는 것도 결국 **스트림 입출력**이다. 소켓에서 `getInputStream()` · `getOutputStream()`으로 얻은 스트림에 이 장의 보조 스트림을 연결해서 쓴다(7주차). 그래서 소켓 전에 자바 IO 스트림을 정리한다.

## 1. 스트림의 개념

**스트림**(stream)은 "개울, 시내, 흐르는 물"이라는 뜻으로, **순서가 있는 일련의 데이터 흐름**을 나타내는 추상적인 개념이다. 운영체제가 만들어 주는 가상의 연결 고리이며, 프로그램과 장치 사이에서 중간 매개자 역할을 한다.

- 자바는 운영체제와 시스템에 관계없이 동작하도록, 키보드 · 파일 · 네트워크 · 단말기 등 **모든 입출력 장치에 스트림을 이용**한다. 장치가 달라도 `read()` · `write()`로 똑같이 다룬다.

### 스트림의 특징

| 특징 | 설명 |
|---|---|
| 기본 단위: **바이트** | 컴퓨터에 있는 모든 데이터는 바이트(8비트) 단위로 구성된다 |
| **단방향** | 입력 스트림은 읽기만, 출력 스트림은 쓰기만 한다. 양방향이 필요하면 두 개를 만든다(소켓도 입력 · 출력 스트림을 따로 얻는다). |
| **선입선출**(FIFO) | 먼저 들어간 데이터가 먼저 나온다 |

📝 수업 중 설명

- 모든 장치와 장치 사이에는 **바이트 단위**로 데이터가 흘러 다닌다. 비트 단위가 아니다. 10비트를 원하면? 2바이트(16비트)를 받고 6비트를 버린다. 물리적으로는 8의 배수 비트만큼만 왔다 갔다 한다.
- 바이트 스트림(`1010110…`)이 **기반 스트림**이다. 사람이 보기에는 불편하므로, 자바는 2진수를 문자로 자동 변환해 주는 문자 스트림 같은 **보조 스트림**(기능 클래스)을 제공한다.
- 자바프로그래밍 [2-1 콘솔 입력](../../../computer-engineering/java-programming/week02-basics/1-lecture/2-1-program-structure-console-io-import.md#입력의-2단계-구조)에서 키보드 입력에 쓴 `System.in`이 바이트 단위 기반 스트림(`InputStream`)이고, 그것을 감싸 `nextInt()` 같은 편한 기능을 준 `Scanner`가 보조 역할을 했다.

### 스트림의 분류 ★

| 기준 | 종류 | 설명 |
|---|---|---|
| **대상**(방향) | 입력 스트림 | 입력 장치 → 자바 프로그램. 프로그램이 데이터를 읽는다. 예: 파일 읽기, 통신에서 데이터 **수신** |
| | 출력 스트림 | 자바 프로그램 → 출력 장치. 프로그램이 데이터를 쓴다. 예: 파일 쓰기, 통신에서 데이터 **전송** |
| **데이터 종류** | 바이트 스트림 | 단순 바이트(2진 데이터)의 흐름. 바이너리 파일(음악, 그림, 동영상, 실행 파일)에 쓴다 |
| | 문자 스트림 | 알파벳 · 한글 같은 문자를 다룬다(16비트 유니코드). 읽을 때 바이트 → 문자로 변환하고, 쓸 때 문자 → 바이트로 변환(인코딩)해서 보낸다. 바이너리 데이터는 처리하지 못한다 |
| **기능** | 기반 스트림 | 입출력 대상에 **직접** 연결되어 읽고 쓴다. 단독으로 쓸 수 있다 |
| | 보조 스트림 | 스스로 입출력을 못 하고 **기반 스트림에 연결해서** 쓴다(단독 사용 불가). 문자 변환, 입출력 성능 향상, 기본 자료형 입출력, 객체 입출력 같은 편리한 기능을 준다 |

입출력 스트림의 출발지와 목적지는 다음과 같다. 어느 장치든 스트림 위로는 `1010…` 바이트가 흐른다.

```mermaid
flowchart LR
    subgraph IN["입력 스트림"]
        direction LR
        K["키보드"] --> A1["응용 프로그램"]
        M["마우스"] --> A1
        F1["파일"] --> A1
        N1["네트워크"] --> A1
    end
    subgraph OUT["출력 스트림"]
        direction LR
        A2["응용 프로그램"] --> MO["모니터"]
        A2 --> PR["프린터"]
        A2 --> F2["파일"]
        A2 --> N2["네트워크"]
    end
```

---

## 2. 바이트 스트림과 문자 스트림, 기반 스트림과 보조 스트림

### 왜 문자 스트림이 따로 있는가

- 자바의 스트림은 바이트 단위로 입출력한다. 그런데 자바의 `char`는 2바이트이므로 1바이트씩 읽으면 한글 같은 문자는 깨질 수 있다.
- 입출력에서 가장 많이 쓰는 자료가 문자이므로, 자바는 **문자 스트림**을 따로 제공한다.

### 스트림 체인 (IO stream chain)

보조 스트림은 기반 스트림에 사슬처럼 연결한다. 슬라이드 12쪽의 바이트 스트림 예는 다음과 같다.

```mermaid
flowchart LR
    D1[("Disk File")] -->|"byte"| A["FileInputStream<br/>(기반)"] -->|"block of bytes<br/>(buffer)"| B["BufferedInputStream<br/>(보조)"] --> J1["Java Program"]
    D2[("Disk File")] -->|"byte"| C["FileInputStream<br/>(기반)"] -->|"block of bytes<br/>(buffer)"| E["BufferedInputStream<br/>(보조)"] -->|"data<br/>(int, double 등)"| G["DataInputStream<br/>(보조)"] --> J2["Java Program"]
```

- 기반 스트림(`FileInputStream`)이 파일에서 바이트를 읽고, 보조 스트림(`BufferedInputStream`)이 바이트를 버퍼에 모으고, 그 위의 보조 스트림(`DataInputStream`)이 int · double 같은 자료형으로 바꿔 준다.

![자바 IO 스트림 데코레이터 체인: 텍스트 체인과 바이너리·TLV 체인](images/java-io-stream-chain.svg)

문자를 읽을 때는 앞의 문제를 하나씩 보조 스트림으로 해결한다.

| 단계 | 문제 | 해결 |
|---|---|---|
| 바이트 입출력 스트림 | 1바이트 단위로 읽고 쓴다. 영어는 1바이트로 표현되지만 한글 등은 여러 바이트이므로 읽는 과정에서 잘못 읽을 수 있다 | 문자 입출력 스트림 |
| 문자 입출력 스트림 | 한 글자씩(16비트 유니코드) 읽고 쓰므로 느리다 | 버퍼를 써서 **한 줄씩** 읽고 쓴다 |

```mermaid
flowchart LR
    F["파일 / 소켓<br/>11000001 10001100 11010101 …<br/>(10바이트)"] -->|"1바이트씩"| B["바이트 스트림<br/>FileInputStream"]
    B -->|"2바이트씩 묶어 문자로"| C["문자 스트림<br/>InputStreamReader<br/>(소)(프)(트)(웨)(어)"]
    C -->|"모아서 한 번에"| BU["Buffer<br/>BufferedReader<br/>(소프트웨어)"]
    BU --> P["자바 프로그램"]
```

```java
BufferedReader br = new BufferedReader(          // 보조: 버퍼, 줄 단위
                        new InputStreamReader(   // 보조: 바이트 → 문자
                            new FileInputStream("test.txt")));   // 기반: 파일에 직접 연결
```

> ⚠ **주의:** 슬라이드는 "한글은 2바이트"라고 설명한다. 이것은 **인코딩에 따라 다르다.** 자바의 `char`는 UTF-16이라 2바이트이지만, 바이트로 바꾸면 MS949(EUC-KR 확장)에서는 한글 1글자가 2바이트, **UTF-8에서는 3바이트**이다. 직접 확인한 결과: `"소프트웨어".length()` = 5, MS949 바이트 = 10, UTF-8 바이트 = 15. 슬라이드 그림의 비트열 `11000001 10001100 11010101 00000100 …`(16진수 `C1 8C D5 04 D2 B8 C6 E8 C5 B4`)은 MS949가 아니라 **UTF-16**(빅 엔디안), 즉 자바 `char` 값 그대로이다('소' = U+C18C). MS949였다면 `BC D2 C7 C1 C6 AE BF FE BE EE`이다(직접 확인). 둘 다 10바이트라 길이는 같다.

---

## 3. java.io 패키지 클래스

| | 입력 스트림 | 출력 스트림 |
|---|---|---|
| 바이트 스트림 최상위 클래스 | `InputStream` | `OutputStream` |
| 하위 클래스 (예) | `XXXInputStream` (`FileInputStream`) | `XXXOutputStream` (`FileOutputStream`) |
| 문자 스트림 최상위 클래스 | `Reader` | `Writer` |
| 하위 클래스 (예) | `XXXReader` (`FileReader`) | `XXXWriter` (`FileWriter`) |

- 이름 끝이 `InputStream` / `OutputStream`이면 바이트 스트림, `Reader` / `Writer`이면 문자 스트림이다.

### 표준 입출력

키보드 입력과 화면 출력을 위한 표준 입출력 객체는 프로그램이 시작될 때 만들어지므로 따로 생성하지 않는다.

| 이름 | 종류 | 대상 |
|---|---|---|
| `System.in` | 표준 입력 스트림 (`InputStream`) | 키보드 |
| `System.out` | 표준 출력 스트림 (`PrintStream`) | 화면 |
| `System.err` | 표준 에러 스트림 (`PrintStream`) | 화면(에러 메시지) |

> ⚠ **주의:** 슬라이드의 `System.error`는 오타이다. 올바른 이름은 **`System.err`**이다.

`Scanner`는 `System.in`을 감싸서 자료형별로 읽게 해 준다: `nextBoolean()`, `nextByte()`, `nextShort()`, `nextInt()`, `nextLong()`, `nextFloat()`, `nextDouble()`, `nextLine()`(한 줄 문자열), `next()`(단어 하나).

→ 예제: [IO_Example.java](code/README.md#io_examplejava---scanner로-표준-입력-읽기)

---

## 4. 바이트 스트림

### 많이 쓰는 바이트 스트림

| 클래스 | 기반/보조 | 설명 |
|---|---|---|
| `InputStream` | (추상) | 입력 장치(키보드 등)에서 데이터를 읽는다(수신) |
| `OutputStream` | (추상) | 출력 장치(모니터 등)에 데이터를 쓴다(전송) |
| `FileInputStream` | 기반 | 파일에서 데이터를 읽는다 |
| `FileOutputStream` | 기반 | 파일에 데이터를 쓴다 |
| `BufferedInputStream` | 보조 | 읽을 내용을 한 번에 모아서 수신한다 |
| `BufferedOutputStream` | 보조 | 쓸 내용을 한 번에 모아서 전송한다 |
| `DataInputStream` | 보조 | 자바 기본 자료형(int, float 등)에 맞게 데이터를 수신한다 |
| `DataOutputStream` | 보조 | 자바 기본 자료형에 맞게 데이터를 전송한다 |
| `ObjectInputStream` | 보조 | 데이터를 수신하여 객체로 **역직렬화**한다 |
| `ObjectOutputStream` | 보조 | 객체를 **직렬화**하여 데이터를 전송한다 |

JDK에서 제공하는 바이트 스트림 클래스의 계층 구조이다(슬라이드 20쪽). **[기반]** 표시가 슬라이드에서 빨간 상자로 표시한 기반 스트림이고, 나머지는 보조 스트림이다.

```text
InputStream                              OutputStream
├── FileInputStream            [기반]    ├── FileOutputStream         [기반]
├── FilterInputStream                    ├── FilterOutputStream
│   ├── BufferedInputStream              │   ├── BufferedOutputStream
│   ├── DataInputStream                  │   ├── DataOutputStream
│   ├── LineNumberInputStream            │   └── PrintStream
│   └── PushbackInputStream              ├── PipedOutputStream        [기반]
├── PipedInputStream           [기반]    ├── ByteArrayOutputStream    [기반]
├── SequenceInputStream                  └── ObjectOutputStream
├── ByteArrayInputStream       [기반]
├── StringBufferInputStream    [기반]
└── ObjectInputStream
```

### InputStream 메소드

| 메소드 | 설명 |
|---|---|
| `abstract int read()` | 다음 1바이트를 읽어 int로 반환한다. **EOF이면 -1** |
| `int read(byte[] b)` | 바이트 배열에 저장하고 **읽은 길이**를 반환한다. `read(b, 0, b.length)`와 같다 |
| `int read(byte[] b, int off, int len)` | 최대 len바이트를 읽어 `b[off]`부터 저장하고 읽은 길이를 반환한다 |
| `void close()` | 연결된 리소스를 닫는다(예: `FileInputStream`이면 파일을 닫는다) |

- `read()`의 반환값은 **0 \~ 255** 범위의 int이다. 4바이트 int 중 마지막 1바이트에 데이터가 들어간다. 문자로 나타내려면 `char`로 캐스팅한다.
- 반환형이 byte가 아니라 int인 이유: byte(-128\~127)로는 "데이터 255"와 "끝(-1)"을 구별할 수 없기 때문이다.
- `read(byte[])`는 배열을 **가득 채운다는 보장이 없다.** 반드시 반환값(읽은 길이)만큼만 사용한다.

> ⚠ **주의:** 슬라이드는 `read()`의 반환값을 "0\~255의 아스키코드 값"이라고 쓴다. 아스키는 0\~127만 정의하므로, 정확히는 **읽은 바이트의 값**(부호 없는 0\~255)이다. 바이너리 파일이면 문자와 아무 관계가 없다.

#### ★ -1의 의미: 파일과 소켓

| 대상 | `read()`가 -1을 반환하는 뜻 |
|---|---|
| 파일 | 파일 끝(EOF)에 도달했다 |
| 소켓 | 더 이상 읽어 올 데이터가 없다. 즉 **상대방이 TCP 연결을 끊었다(종료했다)** |

📝 수업 중 설명

- 파일 IO는 하드디스크에 있는 특정한 파일에 대해 read 또는 write를 한다(`new …`로 연다). 파일 IO를 알고 있다면 어렵지 않다.

  | 메소드 | 뜻 |
  |---|---|
  | `FileWriter` | 문자 데이터 쓰기로 파일 열기 |
  | `FileReader` | 문자 데이터 읽기로 파일 열기 |
  | `write()` | 데이터를 파일에 쓰기 |
  | `read()` | 문자 하나 읽기. 파일 끝에 도달하면 -1 반환 |
  | `close()` | 파일 닫기 |

- TCP/UDP는 특정 소켓에 대해 read 또는 write를 한다. **송신 버퍼와 수신 버퍼가 소켓마다** 있다.
- 소켓에서는 같은 동작을 다르게 말한다. write가 끝났다는 것은 상대방이 받았다는 뜻이 아니라, **응용 계층에서 송신 버퍼로 복사가 끝났다**는 뜻이다.

📝 "쟤가 끊었네 → 나도 끊어야지"라고 해석한다. read 했을 때 -1이 오는 것 말고는 상대방이 종료했는지 알 방법이 따로 없다. 그리고 `read()`는 소켓의 **수신 버퍼**에서 가져온 데이터이다(상대방이 보낸 것이 TCP 수신 버퍼에 쌓여 있다가 읽힌다).

→ 컴퓨터네트워크 [9-3 TCP 흐름 제어와 연결 관리 - 연결 종료](../../computer-network/week09-tcp-control/9-3-tcp-flow-control-and-connection.md#연결-종료) (상대가 FIN을 보내면 수신 측 응용의 read가 -1을 받는다)

### OutputStream 메소드

| 메소드 | 설명 |
|---|---|
| `abstract void write(int b)` | b의 **마지막 1바이트**를 쓴다 |
| `void write(byte[] b)` | 배열 b 전체를 쓴다. `write(b, 0, b.length)`와 같다 |
| `void write(byte[] b, int off, int len)` | `b[off]`부터 len바이트를 쓴다 |
| `void flush()` | 출력 버퍼를 강제로 비워 내보낸다 |
| `void close()` | 연결된 리소스를 닫는다. 닫으면서 출력 버퍼도 비운다 |

📝 **flush**: 파일 IO를 할 때 중간에 버퍼(임시 저장소)를 두고, 가득 차면 그제서야 하드디스크에 쓰는 것이 기본 동작이다. `flush()`는 가득 차지 않았더라도 **지금 당장** 내보내라는 뜻이다. 소켓에서도 버퍼 스트림을 쓰면 `flush()`를 해야 상대방에게 실제로 전송된다.

### 예제: 표준 입력을 그대로 출력하기 (슬라이드)

```java
// 1바이트씩
int data;
while ((data = System.in.read()) >= 0)       // -1(EOF)이 아닐 동안
    System.out.write(data);

// 블록 단위 (80바이트 배열)
byte[] buffer = new byte[80];
int numberRead;
while ((numberRead = System.in.read(buffer)) >= 0)
    System.out.write(buffer, 0, numberRead);  // 읽은 만큼만 쓴다
```

- 두 번째가 `read()` 호출 횟수가 훨씬 적다. 키보드 입력이라면 Windows에서 `Ctrl+Z` 후 Enter, 리눅스에서 `Ctrl+D`가 EOF이다.
- 💡 `System.out.write(int)`는 `PrintStream`의 버퍼에 쓴다. 줄바꿈 문자가 나오거나 `flush()`할 때 화면에 나타난다.

### BufferedInputStream, BufferedOutputStream

기본 입출력 스트림에 **버퍼를 추가해 전송 속도를 높인다.** 데이터를 일단 버퍼에 모은 뒤 한 번에 정해진 양만큼 읽거나 쓴다.

- 버퍼 입출력의 목적: 입출력할 때 **운영체제 API 호출 횟수를 줄여** 성능을 높인다.
  - 출력: 여러 번 출력할 데이터를 버퍼에 모았다가 한 번에 장치로 출력한다.
  - 입력: 입력 데이터를 버퍼에 모아 두고 한 번에 프로그램에 전달한다.

```java
public BufferedInputStream(InputStream in)              // 기본 크기 버퍼
public BufferedInputStream(InputStream in, int size)    // size 크기 버퍼
public BufferedOutputStream(OutputStream out)
public BufferedOutputStream(OutputStream out, int size)
```

- 자체적으로 정의한 메소드는 없고 `InputStream` / `OutputStream`의 메소드를 그대로 쓴다.

> ⚠ **주의:** 슬라이드는 기본 버퍼 크기를 2048이라고 쓴다. 현재 JDK에서 `BufferedInputStream` · `BufferedOutputStream` · `BufferedReader` · `BufferedWriter`의 기본 버퍼 크기는 **8192**(8KB)이다. (JDK 25로 확인: `BufferedOutputStream`, `BufferedReader`의 내부 배열 길이 8192. `BufferedInputStream`은 처음 읽을 때 8192 크기로 버퍼를 만든다.)

#### 예제: 파일 복사 속도 비교 ★

| | FileInputStream / FileOutputStream | BufferedInputStream / BufferedOutputStream |
|---|---|---|
| 입출력 대상 | 모든 입출력이 **1바이트 단위로 하드디스크 파일**에 일어난다 | 내부 **버퍼**를 대상으로 입출력한다. 하드디스크 파일 입출력은 간헐적으로 일어난다 |
| 성능 | 낮다 | 높다(버퍼 크기만큼 한 번에 많이 읽고 쓴다) |
| 생성 | 기반 스트림이므로 자기 객체를 바로 만든다 | 보조 스트림이므로 미리 만든 스트림을 **생성자 인자로 받아야** 한다 |

5,476,405바이트 파일(`test.txt`)을 복사한 실제 결과(시간은 실행마다 다름):

| 예제 | 방법 | 걸린 시간 (3회) |
|---|---|---|
| [ElapsedTime.java](code/README.md#elapsedtimejava---1바이트씩-파일-복사) | `FileInputStream.read()` 1바이트씩 | 33139 / 31668 / 32789 ms (약 32초) |
| [ElapsedTimeBuffered.java](code/README.md#elapsedtimebufferedjava---버퍼-스트림으로-파일-복사) | `BufferedInputStream.read(byte[1024])` | 19 / 16 / 13 ms |

- 1바이트마다 운영체제를 부르면 약 550만 번 × 2(읽기 · 쓰기)의 시스템 호출이 일어난다. 버퍼를 쓰면 8KB에 한 번꼴로 줄어든다.

> 💡 **참고:** `ElapsedTimeBuffered`는 버퍼 스트림과 1024바이트 배열을 **함께** 쓴다. 따로 재 보니(💡 직접 확인) 버퍼 스트림 + 1바이트씩 `read()`는 약 110 ms, 버퍼 스트림 없이 `FileInputStream` + `byte[1024]`는 약 45 ms였다. 둘 다 운영체제 호출 횟수를 줄이는 방법이며, 어느 쪽이든 1바이트씩 직접 읽는 것보다 수백 배 빠르다.

### DataInputStream, DataOutputStream

기본 `InputStream` / `OutputStream`은 1바이트씩 읽고 쓰므로 정수 · 실수 등을 다루려면 별도의 처리가 필요하다. `DataInputStream` / `DataOutputStream`은 **기본 자료형을 직접 읽고 쓰는** 기능을 제공한다.

```java
public DataInputStream(InputStream in)
public DataOutputStream(OutputStream out)
```

| 자료형 | DataOutputStream | DataInputStream | 바이트 수 |
|---|---|---|---|
| boolean | `writeBoolean(boolean)` | `readBoolean()` | 1 |
| byte | `writeByte(int)` | `readByte()`, `readUnsignedByte()` | 1 |
| short | `writeShort(int)` | `readShort()`, `readUnsignedShort()` | 2 |
| char | `writeChar(int)` | `readChar()` | 2 |
| int | `writeInt(int)` | `readInt()` | 4 |
| long | `writeLong(long)` | `readLong()` | 8 |
| float | `writeFloat(float)` | `readFloat()` | 4 |
| double | `writeDouble(double)` | `readDouble()` | 8 |
| 문자열 | `writeBytes(String)`, `writeChars(String)`, `writeUTF(String)` | `readUTF()` | |
| 바이트 배열 | `write(byte[])` | `readFully(byte[])`, `readFully(byte[], off, len)` | |

- `DataInputStream`은 위 메소드 외에 `InputStream`의 기본 메소드(`read()`, `read(byte[])`, `read(byte[], off, len)`)와 `readLine()`, `int skipBytes(int n)`(n바이트 건너뛰기)도 갖는다.

- 여러 바이트 값은 **빅 엔디안**(큰 자리 바이트 먼저)으로 쓴다. 네트워크 바이트 순서와 같으므로 [6-2](6-2-protocol-design.md)의 헤더를 그대로 만들 수 있다([6-4 바이트 순서](6-4-socket-basics.md#바이트-순서)). 직접 확인: `writeInt(0x12345678)` → `12 34 56 78`.
- `readFully(b)`는 b를 **가득 채울 때까지** 읽는다(중간에 스트림이 끝나면 `EOFException`). TCP에서 "Length만큼 정확히 읽기"에 쓴다. `read(b)`는 덜 읽고 돌아올 수 있다.
- `writeUTF`는 앞에 2바이트 길이를 붙이고 수정된 UTF-8로 쓴다(직접 확인: `writeUTF("가")` → `00 03 EA B0 80`). 자바끼리만 쓰기 좋은 형식이다.

> ⚠ **주의:** `DataInputStream.readLine()`은 바이트를 문자로 제대로 변환하지 못해 **deprecated**(사용 중단 권고)이다. 줄 단위로 읽으려면 `BufferedReader.readLine()`을 쓴다. 슬라이드의 `IOExceptiom`(writeByte 줄)은 `IOException`의 오타이다.

#### 예제: 정수 쓰고 읽기 (슬라이드)

```java
// WriteInteger: 1 ~ 500을 int(4바이트)로 저장
FileOutputStream fout = new FileOutputStream("integer.txt");
DataOutputStream dos = new DataOutputStream(fout);     // 파일과 연결된 보조(필터) 스트림
for (int i = 1; i <= 500; i++)
    dos.writeInt(i);
dos.close();                                            // finally에서 닫는다

// ReadInteger: 끝까지 읽기
DataInputStream dis = new DataInputStream(new FileInputStream("integer.txt"));
try {
    while (true) {
        int number = dis.readInt();
        System.out.print(number + " ");
    }
} catch (EOFException e) {
    System.out.println("데이터를 모두 읽었습니다.");    // 정상 종료
} catch (IOException e) {
    System.err.println(e);                              // 비정상 종료
}
```

- `readInt()`는 -1을 반환하는 방식으로 끝을 알릴 수 없다(-1도 정상적인 int 값이다). 그래서 **`EOFException`으로 끝을 알린다.**
- `integer.txt`는 이름만 txt일 뿐 **바이너리 파일**이다. 크기는 500 × 4 = 2000바이트이며(직접 확인), 메모장으로 열면 읽을 수 없다.

---

## 5. 문자 스트림

### 많이 쓰는 문자 스트림

| 클래스 | 설명 |
|---|---|
| `Reader` | 문자 단위로 데이터를 읽는다(이미지, 오디오 파일 등은 사용 불가) |
| `Writer` | 문자 단위로 데이터를 쓴다(이미지, 오디오 파일 등은 사용 불가) |
| `InputStreamReader` | `InputStream`을 인수로 받아 **바이트 스트림 → 문자 스트림**으로 변환한다 |
| `OutputStreamWriter` | `OutputStream`을 인수로 받아 **문자 스트림 → 바이트 스트림**으로 변환한다 |
| `BufferedReader` | 읽을 내용을 한 번에 모아서 읽는 보조 스트림 |
| `BufferedWriter` | 쓸 내용을 한 번에 모아서 쓰는 보조 스트림 |

```mermaid
flowchart LR
    subgraph IN["입력"]
        direction LR
        i1["InputStream<br/>byte로 읽음"] --> i2["InputStreamReader<br/>byte → 문자"] --> i3["프로그램"]
    end
    subgraph OUT["출력"]
        direction LR
        o1["프로그램"] --> o2["OutputStreamWriter<br/>문자 → byte"] --> o3["OutputStream<br/>byte로 출력"]
    end
```

JDK에서 제공하는 문자 스트림 클래스의 계층 구조이다(슬라이드 36쪽). **[기반]** 표시가 기반 스트림이다.

```text
Reader                                   Writer
├── InputStreamReader                    ├── OutputStreamWriter
│   └── FileReader             [기반]    │   └── FileWriter           [기반]
├── BufferedReader                       ├── BufferedWriter
│   └── LineNumberReader                 ├── FilterWriter
├── FilterReader                         ├── CharArrayWriter          [기반]
│   └── PushbackReader                   ├── PipedWriter              [기반]
├── CharArrayReader            [기반]    └── StringWriter             [기반]
├── PipedReader                [기반]
└── StringReader               [기반]
```

### Reader / Writer 메소드

| 클래스 | 메소드 | 설명 |
|---|---|---|
| `Reader` | `int read()` | 다음 한 문자(2바이트)를 읽어 int로 반환. **EOF이면 -1**. 반환값은 0 \~ 65535(4바이트 중 마지막 2바이트) |
| | `int read(char[] b)` | 문자 배열에 저장, 읽은 개수 반환. `read(b, 0, b.length)`와 같다 |
| | `int read(char[] b, int off, int len)` | 최대 len개를 읽어 `b[off]`부터 저장 |
| | `void close()` | 연결된 리소스를 닫는다 |
| `Writer` | `abstract void write(int b)` | b의 마지막 2바이트(한 문자)를 쓴다 |
| | `void write(char[] b)` / `write(char[] b, int off, int len)` | 문자 배열을 쓴다 |
| | `void write(String s)` / `write(String s, int off, int len)` | 문자열을 쓴다 |
| | `void flush()` | 출력 버퍼를 비워 내보낸다 |
| | `void close()` | 스트림을 닫는다 |

### InputStreamReader, OutputStreamWriter와 인코딩

- `InputStreamReader`: 바이트 데이터를 **지정한 인코딩**에 따라 문자로 변환한다.
- `OutputStreamWriter`: 문자를 **지정한 인코딩**에 따라 바이트 데이터로 변환한다.

```java
public InputStreamReader(InputStream in)                       // 기본 인코딩 사용
public InputStreamReader(InputStream in, String encoding)      // throws UnsupportedEncodingException
public OutputStreamWriter(OutputStream out)                    // 기본 인코딩 사용
public OutputStreamWriter(OutputStream out, String encoding)
```

```mermaid
flowchart LR
    T["hangul.txt<br/>가나다라마바사…"] -->|"10101101"| FIN["fin<br/>FileInputStream"] -->|"10101101"| IN["in<br/>InputStreamReader<br/>문자 집합 사용<br/>(윈도우에서 MS949)"] -->|"'가', '나'"| R["in.read()"]
```

| 클래스 | 메소드 |
|---|---|
| `InputStreamReader` | `read()`, `read(char[] text, int offset, int length)`, `read(char[] text)`, `getEncoding()`(사용 중인 인코딩 이름), `ready()`(읽을 준비가 되었는가), `close()` |
| `OutputStreamWriter` | `write(int c)`, `write(char[] text, int offset, int length)`, `write(String s)`, `write(String s, int offset, int length)`, `getEncoding()`, `flush()`, `close()` |

> ⚠ **주의:** 슬라이드는 기본 문자 집합을 "윈도우에서 MS949"라고 설명한다. 이것은 **JDK 17 이하**의 동작이다. **JDK 18부터 기본 인코딩은 운영체제와 관계없이 UTF-8**이다(JEP 400). 직접 확인(JDK 25, 한국어 Windows): `Charset.defaultCharset()` = UTF-8, `new InputStreamReader(...).getEncoding()` = UTF8, 운영체제 인코딩(`native.encoding`)만 MS949. 따라서 MS949로 저장된 파일(이 주차의 `test.txt`)을 기본 인코딩으로 읽으면 한글이 깨진다. 인코딩을 생략하지 말고 `new InputStreamReader(in, "MS949")`처럼 **명시**하는 것이 안전하다. 서로 다른 컴퓨터가 통신할 때는 양쪽이 같은 인코딩(보통 UTF-8)을 쓰기로 프로토콜에서 정해 둔다.

> ⚠ **주의:** 슬라이드 43쪽 오른쪽 제목 "InputStreamWriter 메소드"는 **OutputStreamWriter**의 오타이다.

#### 예제: 인코딩 변환기 (슬라이드 Converter)

```java
// 사용법: java Converter <입력 인코딩> <입력 파일> <출력 인코딩> <출력 파일>
char[] buffer = new char[16];
InputStreamReader  isr = new InputStreamReader(new FileInputStream(args[1]), args[0]);
OutputStreamWriter osr = new OutputStreamWriter(new FileOutputStream(args[3]), args[2]);
while ((numberRead = isr.read(buffer)) > -1)
    osr.write(buffer, 0, numberRead);
osr.close();
isr.close();
```

- 💡 직접 실행: `java Converter MS949 test.txt UTF-8 t8.txt` → 5,476,405바이트(MS949)가 5,559,291바이트(UTF-8)가 되었고, 한글이 정상으로 보였다. 내용(문자)은 같고 바이트 표현만 바뀐다.

### BufferedReader, BufferedWriter

버퍼를 추가해 입출력 속도를 높인다. 생성자의 인수는 **문자 스트림**이다. `BufferedInputStream` / `BufferedOutputStream`에 대응하는 문자 스트림 버전이다.

```java
public BufferedReader(Reader in)
public BufferedReader(Reader in, int size)
public BufferedWriter(Writer out)
public BufferedWriter(Writer out, int size)
```

| 클래스 | 주요 메소드 |
|---|---|
| `BufferedReader` | `read()`, `read(char[], off, len)`, `skip(n)`, `ready()`, `markSupported()`, `mark()` · `reset()`, **`String readLine()`** (한 줄, 끝이면 `null`) |
| `BufferedWriter` | `write(...)`, `flush()`, `close()`, **`void newLine()`** (줄바꿈 문자 쓰기) |

> ⚠ **주의:** 슬라이드에 `public String newLine()`이라고 되어 있다. 실제 반환형은 **`void`**이다(JDK 25로 확인).

#### 예제: 파일을 줄 단위로 복사 (슬라이드 StreamToReader)

```java
FileInputStream  fin  = new FileInputStream("ReadByLine.java");
FileOutputStream fout = new FileOutputStream("ReadByLine.src");
BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(fout));
BufferedReader br = new BufferedReader(new InputStreamReader(fin));
String data;
while ((data = br.readLine()) != null) {   // 끝이면 null
    bw.write(data + "\r\n");               // readLine()은 줄 구분자를 빼고 돌려준다
    bw.flush();
}
// bw.write(data); bw.newLine(); 으로 바꿔도 된다
```

- ★ `readLine()`은 **줄 구분자(`\r\n`, `\n`)를 포함하지 않는다.** 그래서 쓸 때 직접 붙이거나 `newLine()`을 부른다. 소켓에서 한 줄 단위 텍스트 프로토콜을 쓸 때도 같다(보내는 쪽이 줄바꿈을 붙여야 받는 쪽 `readLine()`이 돌아온다).
- 💡 `newLine()`은 운영체제의 줄 구분자(Windows `\r\n`, 리눅스 `\n`)를 쓴다. 다른 컴퓨터와 통신하는 프로토콜이라면 `\r\n`처럼 구분자를 정해서 직접 쓰는 편이 명확하다.

---

## 6. 입출력 스트림 클래스 비교

### 입출력 대상별

| 바이트 기반 스트림 | 문자 기반 스트림 | 입출력 대상 |
|---|---|---|
| `FileInputStream` / `FileOutputStream` | `FileReader` / `FileWriter` | 파일 |
| `ByteArrayInputStream` / `ByteArrayOutputStream` | `CharArrayReader` / `CharArrayWriter` | 메모리(배열) |
| `PipedInputStream` / `PipedOutputStream` | `PipedReader` / `PipedWriter` | 프로세스(스레드) 간 |
| `StringBufferInputStream` | `StringReader` / `StringWriter` | 메모리(문자열) |

> ⚠ **주의:** 슬라이드의 `ByteArrayeInputStream`은 `ByteArrayInputStream`의 오타이다. `StringBufferInputStream`은 문자를 바이트로 제대로 바꾸지 못해 **deprecated**이고, `StringBufferOutputStream`이라는 클래스는 **없다.** 문자열에는 `StringReader` / `StringWriter`를 쓴다.

### 기능별

| 바이트 입출력 (한글 처리 불가능) | 문자 입출력 (한글 처리 가능) | 설명 |
|---|---|---|
| `InputStream` / `OutputStream` | `Reader` / `Writer` | 기본 입력 / 출력 스트림 클래스 |
| `FileInputStream` / `FileOutputStream` | `FileReader` / `FileWriter` | 파일 입력 / 출력 |
| `BufferedInputStream` / `BufferedOutputStream` | `BufferedReader` / `BufferedWriter` | 버퍼 입력 / 출력 기능 |
| `DataInputStream` / `DataOutputStream` | | 자료형을 지정하여 입력 / 출력 |
| `ObjectInputStream` / `ObjectOutputStream` | | 객체를 읽고 / 쓴다(직렬화) |

- 💡 "한글 처리 불가능"은 1바이트씩 끊어 **문자로 해석**하면 깨진다는 뜻이다. 바이트를 그대로 옮기는 것(파일 복사)은 한글 파일이라도 문제없다(`ElapsedTime`의 `test.txt`도 한글이 들어 있다).

---

## 7. 사용 예제: 스트림 연결 패턴

슬라이드 51\~56쪽의 조각 코드를 한 표로 모았다. 파일 대신 주석의 키보드 · 화면을 연결해도 된다. 소켓이면 `socket.getInputStream()` · `socket.getOutputStream()`을 넣는다.

| 스트림 | 입력 (파일 / 키보드) | 출력 (파일 / 화면) | 읽기 · 쓰기 |
|---|---|---|---|
| InputStream, OutputStream | `new FileInputStream("TestIn.txt")` | `new FileOutputStream("TestOut.txt")` | `is.read(bytes)`, `os.write(bytes)` |
| Buffered…Stream | `new BufferedInputStream(new FileInputStream(…))` / `new BufferedInputStream(System.in)` | `new BufferedOutputStream(new FileOutputStream(…))` / `new BufferedOutputStream(System.out)` | `bis.read()`, `bos.write(res)` |
| Data…Stream | `new DataInputStream(new FileInputStream(…))` / `new DataInputStream(new BufferedInputStream(System.in))` | `new DataOutputStream(new FileOutputStream(…))` / `new DataOutputStream(new BufferedOutputStream(System.out))` | `dis.read()`, `readChar()`, `readByte()`, `readInt()` / `writeChar()`, `writeByte()`, `writeInt()` |
| Reader, Writer | `new FileReader("TestIn.txt")` | `new FileWriter("TestOut.txt")` | `rd.read(ch)`, `wr.write(ch)` |
| InputStreamReader, OutputStreamWriter | `new InputStreamReader(new FileInputStream(…))` / `new InputStreamReader(System.in)` | `new OutputStreamWriter(new FileOutputStream(…))` | `in.read()`, `out.write((char) res)` |
| BufferedReader, BufferedWriter | `new BufferedReader(new FileReader(…))` / `new BufferedReader(new InputStreamReader(System.in))` | `new BufferedWriter(new FileWriter(…))` / `new BufferedWriter(new OutputStreamWriter(System.out))` | `br.readLine()`(줄 변경 기호 없음) / `bw.write(line); bw.newLine();` |

- `InputStream` / `OutputStream`, `Reader` / `Writer`는 모든 바이트 / 문자 스트림의 부모 클래스(추상 클래스)이므로, 실제 객체는 하위 스트림으로 만든다.
- 보조 스트림의 생성자에 넣는 것이 **같은 계열**이어야 한다: `BufferedReader`에는 `Reader`(문자 스트림)를, `BufferedInputStream`에는 `InputStream`을 넣는다. `System.in`(바이트)을 `BufferedReader`에 넣으려면 중간에 `InputStreamReader`로 바꾼다.

> ⚠ **주의:** 슬라이드 조각 코드에는 `close()` / `flush()`가 없다. 버퍼가 있는 출력 스트림(`BufferedOutputStream`, `BufferedWriter`, 그리고 내부 버퍼가 있는 `FileWriter` · `OutputStreamWriter`)은 **flush나 close를 하지 않으면 파일이 비어 있을 수 있다.** 직접 확인: `new FileWriter("x.txt").write("hello")` 후 닫지 않으면 파일 크기 0, `BufferedOutputStream`에 1바이트를 쓰고 닫지 않아도 0. 소켓이라면 상대방에게 **전송되지 않는다.**

> ⚠ **주의:** 슬라이드 51 · 54쪽의 `new String(bytes)` / `new String(ch)`는 배열 전체(10칸)를 문자열로 만든다. 파일이 10바이트보다 짧으면 뒤에 0 문자가 붙는다. `read`가 돌려준 개수를 써서 `new String(bytes, 0, res)`로 만든다. 53쪽의 `DataInputStream bis` 주석은 `dis`의 오타이고, `DataOutputStream`을 `System.out`에 연결하면 바이너리 값이 그대로 나가므로 화면에는 알아볼 수 없는 문자로 보인다.

---

## 핵심 정리

- 스트림은 순서 있는 데이터의 흐름이며 **바이트 단위 · 단방향 · FIFO**이다. 자바는 키보드 · 파일 · 네트워크를 모두 스트림으로 다룬다.
- 분류: 대상(입력/출력), 데이터 종류(바이트 `…Stream` / 문자 `Reader` · `Writer`), 기능(기반 / 보조). 보조 스트림은 기반 스트림에 연결해야 쓸 수 있다.
- ★ `read()`는 0\~255(문자 스트림은 0\~65535)를 반환하고 **끝이면 -1**. 소켓에서 -1은 **상대방이 연결을 끊었다**는 뜻이다.
- 버퍼 스트림은 운영체제 호출 횟수를 줄여 빠르다(5.4MB 복사: 약 32초 → 약 16ms). 출력 버퍼는 `flush()` / `close()`해야 실제로 나간다.
- `DataInput/OutputStream`은 기본 자료형을 **빅 엔디안**으로 읽고 쓴다. 끝은 `EOFException`으로 알린다. `readFully`로 정해진 길이만큼 읽는다.
- `InputStreamReader` / `OutputStreamWriter`는 바이트 ↔ 문자 변환 다리이며 인코딩을 지정할 수 있다. JDK 18부터 기본 인코딩은 UTF-8이다.
- `BufferedReader.readLine()`은 줄 구분자를 빼고 돌려주며 끝이면 `null`이다.

---

## 종합 연습문제

### 문제 1. IO 스트림 분류와 `read()` / `readLine()` 동작

> ① 다음 스트림을 **바이트/문자**, **기반/보조**로 분류하라: `FileInputStream`, `BufferedInputStream`, `InputStreamReader`, `BufferedReader`, `DataOutputStream`, `ObjectOutputStream`
> ② 다음 코드의 출력은?
>
> ```java
> InputStream in = new ByteArrayInputStream(new byte[]{65, 66});
> System.out.println(in.read() + " " + in.read() + " " + in.read());
> BufferedReader br = new BufferedReader(new StringReader("Hello\r\nWorld"));
> System.out.println(br.readLine() + "|" + br.readLine() + "|" + br.readLine());
> ```
> ③ 소켓에서 `read()`가 `−1`을 반환하면 무슨 뜻이고, 응용은 무엇을 해야 하는가?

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

**① 분류 기준**
- **바이트 / 문자**: 이름이 `…Stream`이면 바이트, `…Reader` · `…Writer`이면 문자. `InputStreamReader`는 바이트 스트림을 문자 스트림으로 바꾸는 다리 역할이다.
- **기반 / 보조**: 생성자에 입출력 대상(파일 이름, 배열, 소켓 스트림의 원천)을 직접 받으면 기반, 다른 스트림을 받으면 보조이다. 보조 스트림은 단독으로 쓸 수 없고 기반 스트림에 연결한다.

**② 출력 추적**

| 호출 | 남은 데이터 | 반환 |
|---|---|---|
| `in.read()` 1번째 | `{65, 66}` | **65** (`'A'`의 코드) |
| `in.read()` 2번째 | `{66}` | **66** |
| `in.read()` 3번째 | 없음 | **−1** (끝) |
| `br.readLine()` 1번째 | `Hello\r\nWorld` | **`Hello`** (`\r\n`은 제거됨) |
| `br.readLine()` 2번째 | `World` | **`World`** (구분자 없이 끝났어도 남은 내용을 한 줄로) |
| `br.readLine()` 3번째 | 없음 | **`null`** |

- `read()`가 `byte`가 아니라 `int`(0\~255)를 반환하는 이유는 데이터 `255`(`0xFF`)와 끝(`−1`)을 구분하기 위해서이다.

**③** 데이터가 없는데도 `read()`가 리턴하는 유일한 경우가 연결 종료이다. 상대의 **FIN**이 응용 계층에 `−1`(`readLine()`은 `null`)로 전달된다.

</details>

### 문제 2. O / X 함정 확인

> 1. 보조 스트림은 단독으로 파일을 읽을 수 있다.
> 2. `BufferedReader.readLine()`이 돌려준 문자열에는 줄 끝의 `\n`이 포함되어 있다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| 1 | 2 |
|:-:|:-:|
| **X** | **X** |

| # | 답 | 근거 | 바른 문장 |
|:-:|:-:|---|---|
| 1 | X | 보조 스트림은 데이터 원천(파일 · 소켓)을 모르고 버퍼 · 형 변환 같은 기능만 더한다. | 보조 스트림은 **기반 스트림에 연결해야** 쓸 수 있다. |
| 2 | X | `readLine()`은 줄 구분자(`\r\n`, `\n`)를 떼고 돌려준다. 그래서 보낼 때 `"\n"`을 직접 붙이거나 `newLine()`을 부른다. | 반환 문자열에는 줄 구분자가 **포함되지 않는다**. |

</details>

---

[🏠 6주차 학습 가이드](README.md) · [◀ 6-2. 프로토콜 설계](6-2-protocol-design.md) · 다음: [6-4. 소켓 기초 ▶](6-4-socket-basics.md)
