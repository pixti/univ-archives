# 9-3. TCP 흐름 제어와 연결 관리 (3.5)

[🏠 9주차 학습 가이드](README.md) · [◀ 9-2. TCP 신뢰성 있는 전송](9-2-tcp-reliable-transfer.md) · 다음: [9-4. 혼잡 제어 ▶](9-4-congestion-control.md)

---

## 1. 흐름 제어 (Flow control)

> **흐름 제어**: 수신자의 처리 능력에 맞춰 송신자의 속도를 제어한다. 수신자의 처리 능력은 수신자의 **수신 버퍼**(정확히는 그 여유 공간)이다.

수신 측 응용이 TCP 소켓 버퍼에서 데이터를 꺼내 가는 속도가, TCP 수신자가 데이터를 받는 속도(송신자가 보내는 속도)보다 느릴 수 있다. 그러면 수신 버퍼가 넘친다. 그래서 수신자가 송신자를 제어하여, 송신자가 너무 많이, 너무 빨리 보내 수신자의 버퍼를 넘치게 하는 일이 없게 한다.

```mermaid
flowchart TB
    subgraph CL["클라이언트 C"]
        ca["응용 계층"] <--> cs["소켓"]
        cs --- csb["송신 버퍼"]
        cs --- crb["수신 버퍼"]
    end
    subgraph SV["서버 S"]
        sa["응용 계층"] <--> ss["소켓"]
        ss --- ssb["송신 버퍼"]
        ss --- srb["수신 버퍼"]
    end
    csb -->|"데이터"| srb
    ssb -->|"데이터"| crb
```

양쪽 소켓에는 각각 송신 버퍼와 수신 버퍼가 있다.

| 질문 | 답 |
|---|---|
| 송신 버퍼는 언제 채워지는가? | 송신 측 응용 계층이 `write` 명령을 내릴 때 채워진다. |
| 송신 버퍼는 언제 비워지는가? | 보낸 데이터의 ACK를 받아 더 이상 재전송할 필요가 없을 때 비워진다. |
| 수신 버퍼는 언제 비워지는가? | 수신 측 응용 계층이 `read` 명령으로 수신 버퍼에서 데이터를 읽어 갈 때 비워진다. |

- 수신자는 데이터를 읽어 갈 때 여유 공간이 얼마인지도 함께 계산하여 송신자에게 알려 준다. 송신자는 그만큼만 보내면 된다. 그래서 수신자에게 오버플로우가 절대 생기지 않는다. 이것이 흐름 제어의 기본 개념이다.

### rwnd: 수신 윈도우

```text
            RcvBuffer (수신 버퍼 전체 크기)
 ┌──────────────────────┬──────────────────────┐
 │  buffered data       │  free buffer space   │ ← TCP 세그먼트 페이로드가 들어옴
 │ (응용이 아직 안 읽음)  │       = rwnd         │
 └──────────────────────┴──────────────────────┘
        ↓ 응용 프로세스가 읽어 감
```

- 수신자는 수신자→송신자 방향 세그먼트의 TCP 헤더에 **rwnd** 값을 넣어 여유 버퍼 공간을 "광고(advertise)"한다.
  - RcvBuffer 크기는 소켓 옵션으로 정한다(일반적인 기본값 4096바이트).
  - 많은 운영체제는 RcvBuffer를 자동으로 조절한다.
- 송신자는 ACK를 받지 못한(전송 중인, "in-flight") 데이터의 양을 수신자의 rwnd 값 이하로 제한한다.
- 그러면 수신 버퍼가 넘치지 않음을 보장할 수 있다.

### 흐름 제어 예

**송신 윈도우 = min(RWND, CWND)** 이다. 여기서는 혼잡 제어(CWND)를 무시하고 RWND만 본다.

| 송신자 매개변수 | 수신자 매개변수 |
|---|---|
| SendBase, NextSeqNum, Timer, WindowRange | RcvBase, WindowRange(buffer) |

**[초기 상태]** 통신을 막 시작하여 송신자와 수신자가 1400바이트의 윈도우 크기에 동의했다.

| 송신자 A | 수신자 B |
|---|---|
| `SendBase = 1001`: 아직 ACK를 받지 못한 최초의 데이터 번호 | `RcvBase = 1001`: 수신자가 받기를 기다리는 다음 데이터 번호 |
| `NextSeqNum = 1001`: 지금 보낼 데이터의 시작 번호 | `WindowRange = [1001, 2400]`: 현재 수신 버퍼에서 데이터를 저장할 수 있는 빈 공간의 범위 |
| `WindowRange = [1001, 2400]`: 수신자의 허락을 받아 최대로 보낼 수 있는 데이터의 범위 | |

**[1단계] 송신자가 D1001(1001번부터 200바이트)을 보낸다.**

- 송신자는 데이터를 내보내고 타임아웃에 대비해 타이머를 켠다.
- 송신자: `SendBase = 1001`(아직 ACK를 받지 못했으므로 그대로), `NextSeqNum = 1201`, `WindowRange = [1001, 2400]`(전체 범위는 그대로지만, 이제 보낼 수 있는 여유는 1201\~2400의 1200바이트라고 내부적으로 계산한다)
- 수신자(D1001 도착): `RcvBase = 1201`(1001\~1200번 200바이트를 받았으므로 다음엔 1201번을 보내라), `WindowRange = [1201, 2400]`(받은 200바이트가 버퍼를 차지했으므로 받을 수 있는 범위가 줄어든다. 응용 계층이 아직 안 읽어 갔다고 가정)

**[2단계] 송신자가 D1201(1201번부터 200바이트)을 추가로 보낸다.**

- 송신자는 ACK를 기다리지 않고 윈도우 여유 안에서 연달아 보낸다.
- 송신자: `SendBase = 1001`(1001번에 대한 ACK조차 오지 않았으므로 그대로), `NextSeqNum = 1401`, `WindowRange = [1001, 2400]`
- 수신자(D1201 도착): `RcvBase = 1401`, `WindowRange = [1401, 2400]`. 버퍼에 총 400바이트가 찼으므로 남은 빈 공간(RWND)은 1000바이트이다.

**[3단계] 수신자의 응답(ACK)과 윈도우 슬라이딩**

- 수신자 B가 1400번까지 잘 받았다는 의미로 **ACK 1401**과 현재 남은 여유 공간 **RWND = 1000**을 담아 보낸다.
- 송신자: `SendBase = 1401`(1400번까지 전송 성공을 확인했으므로 기준점을 1401로 올린다. 타이머도 초기화한다), `NextSeqNum = 1401`(그대로), `WindowRange = [1401, 2400]`
  - 시작점(SendBase)이 1401로 이동하고, 수신자가 알려 준 RWND(1000)를 더해 [1401, 1401 + 1000 − 1]로 윈도우 범위가 오른쪽으로 이동한다. 이를 **슬라이딩 윈도우**(sliding window)라고 한다.

```mermaid
sequenceDiagram
    participant A as 송신자 A
    participant B as 수신자 B
    Note over A,B: 윈도우 1400바이트 합의
    A->>B: D1001 (200바이트)
    A->>B: D1201 (200바이트)
    Note over B: 버퍼 400바이트 사용 → 여유 1000
    B-->>A: ACK 1401, RWND 1000
    Note over A: SendBase 1401, WindowRange [1401, 2400]
    A->>B: D1401 (200바이트)
    A->>B: D1601 (200바이트)
    Note over B: 응용이 350바이트를 읽어 감<br/>버퍼에 450바이트 남음 → 여유 950
    B-->>A: ACK 1801, RWND 950
    Note over A: WindowRange [1801, 2750]
```

**[4단계] 응용 계층이 데이터를 읽어 간 경우**

- 수신 버퍼 1400바이트에 1001\~1800번의 800바이트가 들어왔고, 수신 측 응용 프로그램이 그중 350바이트를 읽어 갔다. 버퍼에는 450바이트가 남는다.
- 여유 공간: RWND = 1400 − 450 = **950바이트**
- 수신자: `RcvBase = 1801`(1800번 바이트까지 누락 없이 처리했고, 이제 1801번부터 보내 달라고 기다린다)
- `WindowRange = [1801, 1801 + 950 − 1] = [1801, 2750]`: 오버플로우 없이 안전하게 받을 수 있는 범위이다. 송신자도 ACK 1801, RWND 950을 받아 같은 범위로 윈도우를 옮긴다.

### 교재의 흐름 제어 예 (credit 방식)

```mermaid
sequenceDiagram
    participant A as A (송신)
    participant B as B (수신)
    Note over A: 1001~2400 보낼 수 있음 (1400 octets)
    A->>B: SN=1001
    A->>B: SN=1201
    A->>B: SN=1401
    Note over A: 전송할 때마다 송신 윈도우가 줄어든다
    B-->>A: AN=1601, W=1000
    Note over B: 3개 세그먼트(600 octets) 확인<br/>원래 예산보다 200 octets만 더 받을 준비 (1601~2600)
    A->>B: SN=1601
    A->>B: SN=1801
    A->>B: SN=2001
    A->>B: SN=2201
    A->>B: SN=2401
    Note over A: 크레딧(2600까지) 소진
    B-->>A: AN=2601, W=1400
    Note over B: 5개 세그먼트(1000 octets) 확인, 원래 크레딧 복구
    Note over A: 새 크레딧 수신 → 2601~4000 전송 가능
```

---

## 2. TCP 타이머의 종류

| 종류 | 설명 |
|---|---|
| **재전송 타이머**(Retransmission Timer) | 세그먼트를 전송할 때마다 동작한다. 시간 안에 ACK를 받지 못하면 해당 데이터를 재전송한다. RTO 값은 상황에 따라 유동적이며, RTT를 측정하여 RTO를 계산한다. |
| **영속 타이머**(Persistence Timer) | 윈도우 크기를 확인하는 타이머이다. 예: Window Range에 포함된 모든 데이터를 보냈는데 ACK도 수신하지 못하면(또는 rwnd가 0이면) 추가 데이터를 보낼 수 없다. 이때 주기적으로 1바이트 데이터를 보내 윈도우 크기를 확인한다. |
| **시간 대기 타이머**(Time-Waited Timer) | TCP FIN 이후 일정 시간 연결을 유지한다. 이전 연결의 지연·중복 패킷이 늦게 도착하는 것을 막고, 해당 패킷은 폐기한다. 타이머 값은 2 × MSL(Maximum Segment Lifetime, 보통 2분)이다. |
| **연결 유지 타이머**(Keep-alive Timer) | 일정 시간(7200초, 2시간) 동안 통신이 없으면 TCP 연결 상태를 확인한다. 7200초 이후 Probe Packet을 75초 간격으로 9번 보낸다. 응답을 한 번이라도 받으면 연결을 유지하고 타이머를 리셋한다. 응답을 모두 받지 못하면 연결을 종료한다. |

---

## 3. 연결 관리 (Connection Management)

데이터를 주고받기 전에 송신자와 수신자는 "핸드셰이크"를 한다.

- 연결을 맺는 데 동의한다. 서로 상대가 연결을 맺을 의사가 있음을 안다.
- 연결 매개변수에 동의한다.

연결을 맺어야만 데이터가 오갈 수 있다. 연결을 맺으면서 헤더 정보(순서 번호 등)를 채워 넣는다. 연결이 맺어지면 양쪽은 다음 상태를 갖는다.

| 클라이언트 | 서버 |
|---|---|
| 연결 상태: ESTAB | 연결 상태: ESTAB |
| 연결 변수: 순서 번호(클라이언트→서버, 서버→클라이언트), 수신 버퍼 크기 | 연결 변수: 순서 번호, 수신 버퍼 크기 |
| `Socket clientSocket = new Socket("hostname", "port number");` | `Socket connectionSocket = welcomeSocket.accept();` |

### 몇 번 주고받아야 하는가

| 방식 | 과정 | 문제 |
|---|---|---|
| 1-way | C: "나는 준비됐어" | S가 준비되었는지 모른다. 요청이 갔을 수도 안 갔을 수도 있다. |
| 2-way | C: "나 준비됐어" → S: "나도 준비됐어" | S가 보낸 응답이 손실되면 S는 확답을 받을 수 없다. |
| 3-way | C: "나 준비됐어" → S: "나도 준비됐어" → C: "확인했고 나도 준비된 거 맞아" | 양쪽이 모두 확신을 가진다. |

**TCP는 3-way 방식을 사용한다.**

> ⚠ **시험:** 3-way 핸드셰이크는 기본 개념만 설명하고 넘어갔으며, 시험도 기본 개념 수준으로 출제한다고 하였다.

### 2-way 핸드셰이크가 실패하는 경우

네트워크에서는 다음 일이 일어날 수 있다.

- 지연이 일정하지 않다.
- 메시지가 손실되어 재전송된다(예: req_conn(x)).
- 메시지 순서가 바뀐다.
- 상대방 쪽을 볼 수 없다.

```mermaid
sequenceDiagram
    participant C as 클라이언트
    participant S as 서버
    C->>S: req_conn(x)
    S-->>C: acc_conn(x)
    Note over S: ESTAB
    Note over C: 응답이 늦어 req_conn(x) 재전송
    C->>S: req_conn(x) (재전송, 지연)
    Note over C: ESTAB → 데이터 교환 후 연결 종료
    Note over S: 연결 x 완료 후 x를 잊음
    C--)S: (늦게 도착한) req_conn(x)
    Note over S: ESTAB → 반쯤 열린 연결<br/>(클라이언트 없음!)
```

- 늦게 도착한 옛 연결 요청 때문에 서버는 클라이언트가 없는 연결(half open connection)을 연다. 늦게 도착한 옛 데이터(data(x+1))를 새 데이터로 받아들이는 경우도 생긴다.

### TCP 3-way 핸드셰이크

![TCP 3-Way 핸드셰이크와 4-Way 연결 종료 · TIME_WAIT(2×MSL)](images/9-3-tcp-handshake-teardown.svg)

원래는 4단계이다.

```text
C ── SYN ──▶ S
C ◀── ACK ── S
C ◀── SYN ── S
C ── ACK ──▶ S
```

그런데 S가 보내는 ACK와 SYN을 같이 보낼 수 있다. SYN과 ACK를 함께 보내 버리면 실제로 3단계가 된다.

```text
C ── SYN ─────▶ S
C ◀── SYN+ACK ── S
C ── ACK ─────▶ S
```

| 단계 | 방향 | 세그먼트 | 순서 번호 | ACK 번호 | RWND |
|---|---|---|---|---|---|
| 1 | C → S | SYN | X (C가 선택한 초기 값) | 유효하지 않음 | C의 수신 윈도우 크기 |
| 2 | S → C | SYN + ACK | Y (S가 선택한 초기 값) | X + 1 | S의 수신 윈도우 크기 |
| 3 | C → S | ACK | X + 1 | Y + 1 | C의 수신 윈도우 크기 |

```mermaid
sequenceDiagram
    participant C as 클라이언트
    participant S as 서버
    Note over C: CLOSED
    Note over S: LISTEN
    Note over C: 초기 순서 번호 x 선택
    C->>S: SYN=1, Seq=x
    Note over C: SYN SENT
    Note over S: 초기 순서 번호 y 선택, SYN RCVD
    S-->>C: SYN=1, Seq=y, ACK=1, ACKnum=x+1
    Note over C: SYNACK 수신 → 서버가 살아 있음, ESTAB
    C->>S: ACK=1, ACKnum=y+1 (데이터를 실을 수 있음)
    Note over S: ACK 수신 → 클라이언트가 살아 있음, ESTAB
```

### 연결을 맺는 과정 자세히

1. 응용 계층(예: 웹 브라우저)에서 naver.com을 입력하면 DNS가 동작하여 IP 주소를 찾아온다.
2. 클라이언트가 `connect()`를 호출하면 클라이언트의 TCP에 전달되어 **새 소켓**이 만들어진다.
   - 소켓 정보: 나의 IP, 나의 포트, 상대 IP, 상대 포트, 송신 버퍼, 수신 버퍼
   - 내 정보는 채울 수 있고, 상대 정보도 DNS로 알았으므로 채울 수 있다. 송신 버퍼와 수신 버퍼는 아직 빈 껍데기이다.
   - 순서 번호도 있어야 한다. 데이터를 보낼 때의 순서 번호를 **무작위로** 정한다. Seq = X
3. C가 S에게 **SYN 비트를 1로** 설정해 보낸다. "연결을 맺고 싶다."
4. 웹 서버의 TCP는 포트 80의 소켓으로 이를 받는다. 접속을 받아들이고 이 클라이언트와의 통신을 전담할 **새 소켓**을 만든다.
   - 포트는 똑같이 80이다. 나의 IP, 나의 포트, 상대 IP, 상대 포트, 송신 버퍼, 수신 버퍼, 순서 번호를 갖는다.
   - TCP는 양방향 통신이므로 방향마다 순서 번호가 다르다. 서버도 순서 번호를 무작위로 정한다. Seq = Y
5. 서버는 **SYN과 ACK를 동시에** 보낸다. ACK 번호는 받은 데이터의 순서 번호 + 데이터 길이이다. SYN은 데이터가 없지만 순서 번호 1개를 소비하므로 **X + 1**이다.
6. 클라이언트가 ACK를 보낸다. ACK 번호는 Y + 1이고, 이 세그먼트의 순서 번호는 X + 1이다. 즉 방향마다 순서 번호가 하나씩, 두 개 있다.

> ★ **서버의 응용 계층은 새 클라이언트가 접속한 것을 어떻게 아는가?**
>
> 클라이언트의 응용 계층은 자신이 `connect()`를 했으니 알고, 클라이언트의 TCP와 서버의 TCP도 알고 있다. 서버의 응용 계층은 `listen()`으로 접속 대기용 소켓을 열어 두고, `accept()`로 새 클라이언트가 접속했다는 통보를 받아 인지한다. 그때부터 서버의 응용 계층은 새 소켓으로 데이터를 주고받을 수 있게 되어, 응용 계층과 전송 계층이 모두 연결을 인지한다.

- 맨 처음 SYN에서는 아무것도 받은 것이 없으므로 **ACK 번호가 사용되지 않는다**.
- 연결이 다 맺어지면 서버에서 클라이언트로 데이터가 흐를 때 순서 번호(Seq)와 ACK 번호가 들어간다. 새로 확인할 데이터가 없더라도 ACK 번호는 항상 들어간다. ACK 번호는 "이 번호부터 받고 싶다"는 뜻이기 때문이다.
- 즉 비록 번호가 같더라도 **ACK 번호는 처음(SYN)을 빼고 항상 사용된다**.

### 연결 설정과 데이터 전송 예

```mermaid
sequenceDiagram
    participant C as 클라이언트 (active open)
    participant S as 서버 (passive open)
    C->>S: SYN, seq 8000
    S-->>C: SYN+ACK, seq 15000, ack 8001, rwnd 5000
    C->>S: ACK, seq 8001, ack 15001, rwnd 10000
    C->>S: Data 8001~9000, seq 8001, ack 15001
    C->>S: Data 9001~10000, seq 9001, ack 15001
    S-->>C: Data 15001~17000, seq 15001, ack 10001
    C->>S: ACK, seq 10001, ack 17001, rwnd 10000
```

### 연결 요약: 순서 번호 소비

| 세그먼트 | 데이터 | 순서 번호 소비 |
|---|---|---|
| SYN | 실을 수 없다. | 1개 소비 |
| SYN + ACK | 실을 수 없다. | 1개 소비 |
| ACK | 데이터가 없으면 | 소비하지 않는다. |
| FIN | 데이터가 없으면 | 1개 소비 |
| FIN + ACK | 데이터가 없으면 | 1개 소비 |

### 연결 종료

> 💡 **융합프로젝트 실습:** 자바에서 `close()`로 양방향을 한꺼번에 닫는 것과, `shutdownOutput()`으로 보내는 쪽만 닫아 FIN을 보내는 Half-Close의 차이는 [10-2 소켓 종료](../../convergence-project/week10-socket-options/10-2-socket-close-and-half-close.md)에 있다.

- 통신은 항상 클라이언트가 먼저 시작하지만, **종료는 누구든** 할 수 있다. 클라이언트든 서버든 더 이상 보낼 데이터가 없는 쪽이 먼저 종료한다.
- 종료는 응용 계층이 판단한다. 파일 입출력에서 다 쓴 뒤 `fw.close()`를 호출하듯, 웹 브라우저도 X를 눌러 닫으면 내부적으로 `close()`가 실행된다.
- 종료를 원하면 헤더의 **FIN** 비트를 1로 설정해 보낸다.

```mermaid
sequenceDiagram
    participant C as 클라이언트
    participant S as 서버
    Note over C,S: ESTABLISHED
    Note over C: 응용이 close() 호출
    C->>S: FIN=1, seq=x
    Note over C: FIN_WAIT_1 (보낼 수 없지만 받을 수는 있음)
    S-->>C: ACK=1, ACKnum=x+1
    Note over C: FIN_WAIT_2 (서버의 FIN을 기다림)
    Note over S: CLOSE_WAIT (아직 보낼 데이터가 있을 수 있음)
    S-->>C: (남은 데이터)
    C->>S: (그에 대한 ACK)
    Note over S: 응용이 close() 호출
    S-->>C: FIN=1, seq=y
    Note over S: LAST_ACK
    C->>S: ACK=1, ACKnum=y+1
    Note over C: TIMED_WAIT (2 × MSL 대기)
    Note over S: CLOSED
    Note over C: CLOSED
```

1. 클라이언트가 FIN을 보낸다. "종료를 원한다."
2. 서버가 ACK를 보낸다. "잘 받았다. 그쪽 방향의 송신 해제를 진행하겠다."
3. 클라이언트가 먼저 close했다는 것은 클라이언트 → 서버 방향(→)만 끝났다는 뜻이다. 서버 → 클라이언트 방향(←)에는 아직 보낼 데이터가 있을 수도 없을 수도 있다(**half close**).
4. 서버도 보낼 데이터가 없으면 FIN을 보내고, 클라이언트가 ACK를 보낸다. 이렇게 해야 완벽하게 종료된다.

- 데이터가 있으면 보내야 하므로 종료는 기본적으로 **4단계**이다.
- 연결 설정을 3단계로 했듯이, 상대도 보낼 데이터가 없다면 FIN 수신에 대한 ACK와 자신의 FIN을 합쳐(FIN+ACK) **3단계**로 종료할 수도 있다.
- 연결을 맺을 때 SYN이 순서 번호를 1 증가시키듯, 종료할 때도 FIN은 데이터가 없지만 순서 번호를 1 증가시킨다.
- 클라이언트의 응용 계층은 `close()`를 호출한 뒤의 종료 과정을 모른다. TCP는 FIN과 ACK를 주고받았으므로 안다.
- 상대방의 응용 계층은 `read()` 결과가 −1 또는 null이면 소켓이 끊어진 것으로 판단한다. 연결은 `accept()`로, 끊김은 read −1 또는 null로 인지한다.

### TIME_WAIT과 자원 반납

- 먼저 `close()`를 호출한 쪽은 마지막 ACK를 보낸 뒤 **일정 시간**(2 × MSL, 대략 몇 분) 기다렸다가 자원을 해제한다. 마지막 ACK가 손실되어 상대가 FIN을 다시 보내면 다시 응답하기 위해서이고, 지연된 옛 세그먼트가 새 연결에 섞이지 않게 하기 위해서이다.
- 자원을 반납한다는 것은 포트 번호도 반납한다는 뜻이다. 웹 서버라면 80번 포트도 이 대기가 끝나야 다시 쓸 수 있다.
  - 클라이언트는 문제가 없다. 다른 포트 번호를 쓰면 된다.
  - 서버는 같은 포트 번호를 써야 하므로, 서버가 먼저 종료하여 몇 분 동안 포트가 해제되지 않으면 은행 서버 같은 경우 치명적이다. 이를 피하는 소켓 옵션(예: `SO_REUSEADDR`)이 있으며, 융합프로젝트 과목에서 배운다.

### 연결 리셋 (RST)

| 상황 | 동작 |
|---|---|
| 연결 거부(Denying a connection) | 클라이언트가 SYN을 보냈는데 서버가 연결을 받아들일 수 없으면 서버가 RST + ACK를 보낸다. 클라이언트는 CLOSED로 돌아간다. |
| 연결 중단(Aborting a connection) | 연결 중(ESTABLISHED)에 한쪽이 연결을 비정상적으로 중단하면 RST + ACK를 보낸다. 받은 쪽은 오류로 처리하고 CLOSED가 된다. |

### PC에서 연결 상태 확인

Windows 명령 창에서 다음 명령으로 현재 TCP/UDP 연결 상태를 볼 수 있다.

```text
netstat -a -n          모든 연결과 대기 포트를 숫자로 표시
netstat -a -n -p tcp   TCP만 표시
netstat -a -n -p udp   UDP만 표시
```

| Proto | Local Address | Foreign Address | State |
|---|---|---|---|
| TCP | 0.0.0.0:135 | 0.0.0.0:0 | LISTENING |
| TCP | 202.31.202.165:3074 | 202.31.128.71:443 | CLOSE_WAIT |
| TCP | 202.31.202.165:3323 | 202.31.202.156:22 | ESTABLISHED |
| TCP | 202.31.202.165:3327 | 202.31.128.173:2186 | TIME_WAIT |
| UDP | 0.0.0.0:500 | \*:\* | |

> 💡 **융합프로젝트 실습:** 3-way handshake는 `connect()` · `accept()`, 연결 종료는 `close()` · Half-Close(`shutdownOutput()`)로 구현한다 → [7-2 Socket 생성과 연결](../../convergence-project/week07-tcp-client/7-2-socket-creation-and-connection.md) · [9-1 TCP 서버](../../convergence-project/week09-tcp-server-udp/9-1-tcp-server.md) · [10-2 TCP 소켓 종료](../../convergence-project/week10-socket-options/10-2-socket-close-and-half-close.md) · [10-4 소켓 옵션](../../convergence-project/week10-socket-options/10-4-socket-options.md)

---

[🏠 9주차 학습 가이드](README.md) · [◀ 9-2. TCP 신뢰성 있는 전송](9-2-tcp-reliable-transfer.md) · 다음: [9-4. 혼잡 제어 ▶](9-4-congestion-control.md)
