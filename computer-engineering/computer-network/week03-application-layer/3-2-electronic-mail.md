# 3-2. 전자 메일: SMTP, MIME, POP3, IMAP

[🏠 3\~4주차 학습 가이드](README.md) · [◀ 3-1. 네트워크 응용의 원리](3-1-application-architectures.md) · 다음: [3-3. DNS ▶](3-3-dns.md)

---

## 1. 전자 메일의 구성 요소

전자 메일은 세 가지 주요 요소로 구성된다.

| 구성 요소 | 설명 |
|---|---|
| **사용자 에이전트**(user agent, UA) | "메일 리더"라고도 한다. 메일을 작성, 편집, 읽는다. 예: Outlook, Thunderbird, iPhone 메일 앱. 보내는 메일과 받은 메일은 서버에 저장된다. |
| **메일 서버**(mail server) | **메일박스**(mailbox): 사용자에게 온 메일을 보관한다.<br/>**메시지 큐**(message queue): 보낼 메일을 대기시킨다. |
| **SMTP**(Simple Mail Transfer Protocol) | 메일 서버끼리 메일을 보낼 때 사용한다. 보내는 메일 서버가 클라이언트, 받는 메일 서버가 서버 역할을 한다. |

```mermaid
flowchart LR
    ua1["사용자 에이전트"] -->|SMTP| ms1[("메일 서버<br/>메시지 큐")]
    ms1 -->|SMTP| ms2[("메일 서버<br/>메일박스")]
    ms2 -->|"POP3 / IMAP / HTTP"| ua2["사용자 에이전트"]
    ms3[("메일 서버")] -->|SMTP| ms2
    ms1 -->|SMTP| ms3
```

### 이메일의 흐름과 프로토콜

A가 금오공대 메일 서버를 이용해 네이버 메일을 쓰는 B에게 메일을 보내는 경우를 생각한다.

처음에는 `A → kumoh 서버 → naver 서버 → B` 의 흐름으로 보인다. 그러나 이 흐름을 `C → S`(클라이언트 → 서버)로 나누어 보면 마지막 구간에서는 naver 서버가 클라이언트, 사용자 B가 서버가 되는 이상한 구조가 된다.

통신은 항상 클라이언트가 시작하므로, 엄밀한 구조는 다음과 같다.

```mermaid
flowchart LR
    A["사용자 A<br/>(클라이언트)"] -->|"SMTP<br/>(push)"| K[("kumoh 메일 서버")]
    K -->|"SMTP<br/>(push)"| N[("naver 메일 서버")]
    B["사용자 B<br/>(클라이언트)"] -->|"POP3 / IMAP<br/>(pull: 가져오기 요청)"| N
```

| 구간 | 프로토콜 | 방향 |
|---|---|---|
| A → kumoh 서버, kumoh 서버 → naver 서버 | **SMTP** | 클라이언트가 메일을 서버로 **보낸다**(push). |
| B → naver 서버 | **POP3** 또는 **IMAP** | 클라이언트 B가 켜질 때 서버에 요청하여 메일을 **가져온다**(pull). |

- 데이터가 흐르는 방향에 따라 프로토콜이 다르다.
- 웹 서비스는 기본적으로 HTTP 하나만 사용한다. 웹은 `C → S` 방향 하나만 있기 때문이다.

---

## 2. SMTP [RFC 2821]

- **TCP**를 사용하여 클라이언트에서 서버로 메일을 신뢰성 있게 전송한다. 포트 번호는 **25**이다.
  - SMTP가 TCP를 쓰는 이유는 신뢰성 보장이다. 느리더라도 데이터 무결성이 보장된다. 메일은 조금 느린 것이 크게 문제되지 않는다.
- 보내는 서버에서 받는 서버로 직접 전송한다.
- 전송은 세 단계로 이루어진다.
  1. 핸드셰이킹(handshaking, 인사)
  2. 메시지 전송
  3. 종료(closure)
- HTTP처럼 명령/응답 방식으로 동작한다.
  - 명령: ASCII 텍스트
  - 응답: 상태 코드와 문구
- 메시지는 **7비트 ASCII**여야 한다.

> **핸드셰이킹(Handshaking)**: 데이터를 주고받기 전에 서로 제어 정보를 확인하는 절차이다.

### 시나리오: Alice가 Bob에게 메일을 보낸다

```mermaid
sequenceDiagram
    participant AUA as Alice의 UA
    participant AMS as Alice의 메일 서버
    participant BMS as Bob의 메일 서버
    participant BUA as Bob의 UA
    Note over AUA: 1) "to: bob@someschool.edu" 메일 작성
    AUA->>AMS: 2) 메일 전송 → 메시지 큐에 저장
    AMS->>BMS: 3) SMTP 클라이언트가 TCP 연결 설정
    AMS->>BMS: 4) TCP 연결로 Alice의 메시지 전송
    Note over BMS: 5) Bob의 메일박스에 저장
    BUA->>BMS: 6) Bob이 UA로 메일을 읽음
```

### 기본 SMTP 명령

| 명령 | 의미 |
|---|---|
| `HELO` | SMTP 클라이언트가 SMTP 서버에 자신을 알린다. |
| `MAIL` | 인자로 보내는 사람의 메일박스(주소)를 지정한다. 선택적 매개변수가 붙을 수 있다. |
| `RCPT` | 받는 사람을 지정한다. 받는 사람이 여러 명이면 이 명령을 여러 번 사용한다. |
| `DATA` | 이 명령 다음 줄부터를 메일 데이터로 처리한다. 마침표(`.`) 하나만 있는 줄로 메일 데이터가 끝난다. |
| `QUIT` | 연결을 종료한다. |

### SMTP 상호작용 예

```text
S: 220 hamburger.edu
C: HELO crepes.fr
S: 250 Hello crepes.fr, pleased to meet you
C: MAIL FROM: <alice@crepes.fr>
S: 250 alice@crepes.fr... Sender ok
C: RCPT TO: <bob@hamburger.edu>
S: 250 bob@hamburger.edu ... Recipient ok
C: DATA
S: 354 Enter mail, end with "." on a line by itself
C: Do you like ketchup?
C: How about pickles?
C: .
S: 250 Message accepted for delivery
C: QUIT
S: 221 hamburger.edu closing connection
```

받는 사람이 여러 명인 예이다. Alpha.ARPA의 Smith가 Beta.ARPA의 Jones, Green, Brown에게 보낸다.

```text
C: MAIL FROM:Smith@Alpha.ARPA
S: 250 OK
C: RCPT TO:Jones@Beta.ARPA
S: 250 OK
C: RCPT TO:Green@Beta.ARPA
S: 550 No such user here
C: RCPT TO:Brown@Beta.ARPA
S: 250 OK
C: DATA
S: 354 Start mail input; end with <CRLF>.<CRLF>
C: Blah blah blah...
C: ...etc. etc. etc.
C: <CRLF>.<CRLF>
S: 250 OK
```

- Green은 없는 사용자이므로 `550` 응답을 받는다. 메일은 Jones와 Brown에게만 전달된다.
- `telnet servername 25`로 서버에 접속하면 `220` 응답을 볼 수 있다. 이어서 `HELO`, `MAIL FROM`, `RCPT TO`, `DATA`, `QUIT`을 입력하면 메일 클라이언트 없이 메일을 보낼 수 있다.

### SMTP 정리와 HTTP 비교

- SMTP는 지속 연결(persistent connection)을 사용한다.
- SMTP는 메시지(헤더와 본문)가 7비트 ASCII여야 한다.
- SMTP 서버는 `CRLF.CRLF`로 메시지의 끝을 판단한다.

| HTTP | SMTP |
|---|---|
| pull: 클라이언트가 가져온다. | push: 클라이언트가 밀어 보낸다. |
| ASCII 명령/응답, 상태 코드 | ASCII 명령/응답, 상태 코드 |
| 객체마다 각자의 응답 메시지에 캡슐화한다. | 여러 객체를 하나의 multipart 메시지로 보낸다. |

---

## 3. 메일 메시지 형식

### 헤더와 본문

응용 계층 데이터도 다른 계층처럼 헤더와 본문으로 이루어진다.

- 프로토콜은 자신의 규칙에 따라 **헤더(Header)** 와 **본문(Payload, Body)** 을 정의한다.
- 데이터 = 헤더(제어 정보) + 본문(실제 내용)
  - 헤더에는 뒤따르는 본문 데이터를 어떻게 처리하고 해석할지에 필요한 정보가 들어 있다.
  - 헤더 구조는 미리 정해져 있으며 송신자와 수신자가 모두 알고 있다.
  - 헤더가 없는 경우도 있다. 예: "모든 데이터는 문자열이다"라고 가정하는 경우

| 데이터 | 헤더 존재 | 해석 정보 |
|---|:---:|---|
| TXT | X | 인코딩 정보가 외부에서 필요할 수 있다. |
| JPEG | O | 파일 형식 자체에 구조와 식별 정보가 있다. |
| HTTP | O | Content-Type 등으로 페이로드 해석 정보를 제공한다. |
| SMTP | O | Content-Type 등으로 페이로드 해석 정보를 제공한다. |

### 헤더 정보를 표현하는 방식: 문자와 숫자

| 방식 | 예 | 특징 |
|---|---|---|
| 문자 방식 | 편지 봉투의 주소 | 사람이 읽기 쉽다. 초기 프로토콜에서 많이 사용했다. |
| 숫자 방식 | 우편번호 | 숫자와 의미를 연결하는 매핑 테이블이 필요하다. 데이터 양이 적어 현대 프로토콜에서 많이 사용한다. |

- SMTP는 초창기 프로토콜이라 **문자 방식**을 채택했다. 헤더도 문자, 본문도 문자이다.
- 그래서 원래 SMTP로는 이진 데이터인 첨부 파일을 보낼 수 없다. 첨부 파일을 보내려면 **이진(바이너리) 데이터를 문자로 바꾸는 변환 알고리즘**(Base64 등)을 사용한다.
- HTTP도 헤더를 문자로 정의한다.

### RFC 822: 텍스트 메시지 형식 표준

```text
From: alice@crepes.fr          ┐
To: bob@hamburger.edu           ├ 헤더(header)
Subject: Searching for the meaning of life.  ┘
                                ← 빈 줄(blank line)
Do you like ketchup?            ┐
How about pickles?              ┘ 본문(body): ASCII 문자만
```

- 헤더 줄의 예: `To:`, `From:`, `Subject:`
  - 이것은 SMTP 명령 `MAIL FROM`, `RCPT TO`와 **다르다**. SMTP 명령은 메일 서버 사이의 전달 절차이고, 헤더 줄은 메시지 내용의 일부이다.
- 본문은 ASCII 문자만 쓸 수 있다.
- 헤더와 본문 사이에 **빈 줄 하나**가 있다. 이 빈 줄이 헤더와 본문의 경계이며, SMTP에서는 줄바꿈 기호(CRLF)만 있는 줄로 나타낸다. 빈 줄이 없으면 어디까지가 헤더인지 해석할 수 없다.
- 최근에 개발된 프로토콜은 빈 줄 대신 헤더에 **헤더 길이 정보**를 넣어 "여기까지가 헤더이고 이후는 본문"이라고 알려 준다.

---

## 4. MIME: 멀티미디어 확장

**MIME**(Multipurpose Internet Mail Extension, RFC 2045, 2056)은 첨부 파일도 보낼 수 있게 해 준다. 메시지 헤더에 줄을 추가하여 본문의 콘텐츠 유형과 인코딩 방법을 알린다.

```text
From: alice@crepes.fr
To: bob@hamburger.edu
Subject: Picture of yummy crepe.
MIME-Version: 1.0                      ← MIME 버전
Content-Transfer-Encoding: base64      ← 데이터 인코딩 방법
Content-Type: image/jpeg               ← 멀티미디어 데이터의 유형/부유형, 매개변수

base64 encoded data .....              ← 인코딩된 데이터
.........................
......base64 encoded data
```

### MIME 유형

형식: `Content-Type: type/subtype; parameters`

| 유형 | 부유형 예 |
|---|---|
| Text | plain, html |
| Image | jpeg, gif |
| Audio | basic(8-bit mu-law 인코딩), 32kadpcm(32kbps 코딩) |
| Video | mpeg, quicktime |
| Application | 보기 전에 리더가 처리해야 하는 기타 데이터. 예: msword, octet-stream |

### Multipart 유형

헤더와 본문을 나누는 첫 번째 빈 줄은 문제가 없다. 그런데 본문 안에 첨부 파일이 여러 개 있으면 문제가 생긴다. 두 번째 빈 줄부터는 첨부 파일을 나누기 위한 빈 줄인지, 본문에서 사용자가 Enter를 친 것인지 구분할 수 없다.

그래서 빈 줄 대신 **boundary**(경계 문자열)를 정의하고, `--경계문자열`로 각 부분을 구분한다.

```text
From: alice@crepes.fr
To: bob@hamburger.edu
Subject: Picture of yummy crepe.
MIME-Version: 1.0
Content-Type: multipart/mixed; boundary=98766789

--98766789
Content-Transfer-Encoding: quoted-printable
Content-Type: text/plain

Dear Bob,
Please find a picture of a crepe.
--98766789
Content-Transfer-Encoding: base64
Content-Type: image/jpeg

/9j/4UEgRXhpZgAASUkqAAgAAAALAA4BAgAgAAAAk.....
.........................
X6dP10P/2Q==
--98766789--
```

- 마지막 경계는 `--98766789--`처럼 뒤에도 `--`를 붙여 끝을 표시한다.

---

## 5. Base64 인코딩 (RFC 3548)

**Base64**는 이진 데이터를 ASCII 문자로 바꾸는 방법이다. 입력은 모두 바이트 단위이다.

1. 왼쪽부터 오른쪽으로 진행하며, 8비트 입력 3개(3바이트)를 이어 붙여 **24비트** 그룹을 만든다.
2. 24비트를 **6비트 그룹 4개**로 나눈다.
3. 각 6비트 값(0\~63)을 아래 표에서 찾아 Base64 문자 하나로 바꾼다.
4. 마지막 그룹이 24비트보다 짧으면 오른쪽에 0을 채워 6비트 단위를 맞춘다.
5. 데이터가 없는 6비트 자리는 `=` 문자로 채운다(패딩).

| 값 | 문자 | 값 | 문자 | 값 | 문자 | 값 | 문자 |
|---|---|---|---|---|---|---|---|
| 0\~25 | A\~Z | 26\~51 | a\~z | 52\~61 | 0\~9 | 62, 63 | +, / |
| (패딩) | = | | | | | | |

예: 0=A, 4=E, 16=Q, 17=R, 19=T, 21=V, 26=a, 51=z, 52=0, 61=9

![Base64 인코딩 예](images/3-2-base64-encoding.svg)

### 데이터가 3바이트로 나누어떨어지지 않을 때

**1바이트** `00010001`을 보내는 경우

| 단계 | 결과 |
|---|---|
| 6비트로 자르기 | `000100` / `01····` / `······` / `······` |
| 0 채우기 | `000100` / `01`**`0000`** |
| 문자로 바꾸기 | `000100` → E, `010000` → Q, 빈 자리 2개 → `==` |
| 결과 | `EQ==` |

**2바이트** `00010001 00010001`을 보내는 경우

| 단계 | 결과 |
|---|---|
| 6비트로 자르기 | `000100` / `010001` / `0001··` / `······` |
| 0 채우기 | `000100` / `010001` / `0001`**`00`** |
| 문자로 바꾸기 | E, R, E, 빈 자리 1개 → `=` |
| 결과 | `ERE=` |

### 디코딩할 때 채운 0을 어떻게 제거하는가

채운 0도 데이터처럼 보인다. 수신자는 `=`의 개수를 보고 가짜 비트를 판단한다.

- `=`가 2개 → 원래 데이터는 1바이트이다. `000100 010000`에서 앞의 8비트 `000100 01`만 데이터이고 뒤의 `0000`은 버린다.
- `=`가 1개 → 원래 데이터는 2바이트이다. `000100 010001 000100`에서 앞의 16비트만 데이터이고 `=` 앞의 `00`은 가짜이므로 버린다.

---

## 6. 메일 접근 프로토콜

```mermaid
flowchart LR
    ua1["사용자 에이전트"] -->|SMTP| s1[("송신자 메일 서버")] -->|SMTP| s2[("수신자 메일 서버")]
    ua2["사용자 에이전트"] -->|"메일 접근 프로토콜<br/>(POP, IMAP)"| s2
```

- **SMTP**: 수신자의 서버까지 메일을 전달하고 저장한다.
- **메일 접근 프로토콜**: 서버에서 메일을 가져온다.

| 프로토콜 | 특징 |
|---|---|
| **POP**(Post Office Protocol) [RFC 1939] | 인증 후 다운로드한다. |
| **IMAP**(Internet Mail Access Protocol) [RFC 1730] | 기능이 더 많다. 서버에 저장된 메일을 서버에서 직접 관리할 수 있다. |
| **HTTP** | 웹 메일. 예: Gmail, Hotmail, Yahoo! Mail |

### POP3 프로토콜

| 단계 | 명령·응답 |
|---|---|
| 인증 단계(authorization) | 클라이언트 명령: `user`(사용자 이름), `pass`(비밀번호)<br/>서버 응답: `+OK`, `-ERR` |
| 트랜잭션 단계(transaction) | `list`: 메시지 번호 목록, `retr`: 번호로 메시지 가져오기, `dele`: 삭제, `quit`: 종료 |

```text
S: +OK POP3 server ready
C: user bob
S: +OK
C: pass hungry
S: +OK user successfully logged on
C: list
S: 1 498
S: 2 912
S: .
C: retr 1
S: <message 1 contents>
S: .
C: dele 1
C: retr 2
S: <message 2 contents>
S: .
C: dele 2
C: quit
S: +OK POP3 server signing off
```

### POP3와 IMAP 비교

| POP3 | IMAP |
|---|---|
| 위 예는 "다운로드 후 삭제(download and delete)" 모드이다. Bob이 클라이언트를 바꾸면 메일을 다시 읽을 수 없다. | 모든 메일을 한곳, 즉 **서버**에 보관한다. |
| "다운로드 후 보관(download-and-keep)" 모드는 여러 클라이언트에 메시지 사본을 남긴다. | 사용자가 메일을 폴더로 정리할 수 있다. |
| 세션 사이에 상태를 유지하지 않는다(stateless). | 세션 사이에 사용자 상태를 유지한다. 예: 폴더 이름, 메시지 ID와 폴더 이름의 대응 |

---

[🏠 3\~4주차 학습 가이드](README.md) · [◀ 3-1. 네트워크 응용의 원리](3-1-application-architectures.md) · 다음: [3-3. DNS ▶](3-3-dns.md)
