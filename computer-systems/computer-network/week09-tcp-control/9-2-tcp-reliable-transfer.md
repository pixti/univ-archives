# 9-2. TCP 신뢰성 있는 전송: RTT, 타임아웃, 재전송 (3.5)

[🏠 9주차 학습 가이드](README.md) · [◀ 9-1. TCP 개요와 세그먼트 구조](9-1-tcp-overview-and-segment.md) · 다음: [9-3. 흐름 제어와 연결 관리 ▶](9-3-tcp-flow-control-and-connection.md)

---

## 1. RTT와 타임아웃

질문: TCP 타임아웃 값을 얼마로 잡아야 하는가?

- RTT보다 길어야 한다. 그러나 RTT는 계속 변한다.
- **너무 짧으면**: 조기 타임아웃이 생겨 너무 빨리, 불필요하게 재전송한다.
- **너무 길면**: 손실된 세그먼트에 늦게 반응하여 재전송이 늦어진다.

그 근거로 삼는 값이 **RTT**(Round Trip Time, 왕복 시간)이다. 데이터를 보내고 그 ACK를 받을 때까지 걸린 시간이다.

### RTT 측정 (SampleRTT)

- **SampleRTT**: 세그먼트를 전송한 때부터 그 ACK를 받을 때까지 실제로 잰 시간
- 타이머는 하나뿐이다. 데이터가 연속으로 나가도 한 번에 하나의 RTT만 측정한다. 2번, 3번, 4번의 RTT를 동시에 재지 못한다.
- **재전송한 세그먼트는 측정하지 않는다** (Karn's Algorithm).
  - 재전송한 세그먼트에 대한 ACK가 오면, 그 ACK가 원래 세그먼트에 대한 것인지 재전송한 세그먼트에 대한 것인지 송신자가 알 수 없다. RTT 측정값이 모호해진다.
  - 그래서 재전송된 세그먼트로는 RTT를 갱신하지 않는다. 재전송되지 않은 세그먼트의 ACK를 받은 뒤에 다시 측정을 시작한다.

```mermaid
sequenceDiagram
    participant S as 송신자
    participant R as 수신자
    S->>R: 세그먼트
    Note over S: 타임아웃!
    S->>R: 세그먼트 재전송
    R-->>S: ACK
    Note over S: 이 ACK가 원래 세그먼트의 것인지<br/>재전송한 세그먼트의 것인지 알 수 없다<br/>→ RTT를 측정하지 않는다
```

### EWMA로 평균 RTT 추정 (EstimatedRTT)

SampleRTT는 들쭉날쭉하므로 현재 측정값 하나가 아니라 최근 여러 측정값의 평균으로 부드럽게 추정한다.

예를 들어 RTT #1 = 3, RTT #2 = 4, RTT #3 = 5라면 일반적인 산술 평균은 다음과 같다.

$$\frac{3 + 4 + 5}{3} = 3 \times \frac{1}{3} + 4 \times \frac{1}{3} + 5 \times \frac{1}{3}$$

모든 값을 1/3씩 같은 비율로 반영한다. 그러나 현재 상황을 가장 잘 반영하는 것은 가장 최근 값이다. 네트워크에서는 오래된 값도 포함은 하되 최신 값과 다르게 반영해야 한다.

그래서 통신에서는 **EWMA**(Exponential Weighted Moving Average, 지수 가중 이동 평균)를 사용한다. 가장 최신 값을 α만큼, 과거의 평균을 (1 − α)만큼 반영한다.

$$\text{EstimatedRTT} = (1-\alpha) \times \text{EstimatedRTT} + \alpha \times \text{SampleRTT}$$

- 과거 샘플의 영향은 지수적으로 빠르게 줄어든다. 조금만 과거가 되어도 거의 반영되지 않는다.
- 여러 번 실측한 결과 표준에서는 **α = 0.125**(1/8)로 잡는다.

### 안전 여유와 타임아웃 값

- 평균은 측정값의 절반 정도는 평균보다 높고 절반 정도는 낮다는 뜻이다. 평균 RTT를 그대로 타임아웃으로 쓰면 타임아웃이 너무 자주 발생한다. 그래서 약간 더 높여 줄 필요가 있다.
- 그래서 **평균 + 표준편차**를 쓴다. EstimatedRTT의 변동이 크면 안전 여유도 크게 잡는다.
- 표준편차도 측정할 때마다 생기므로 표준편차들의 평균을 구한다.

$$\text{DevRTT} = (1-\beta) \times \text{DevRTT} + \beta \times |\text{SampleRTT} - \text{EstimatedRTT}|$$

- 표준에서는 **β = 0.25**(1/4)로 잡는다.

$$\text{TimeoutInterval} = \text{EstimatedRTT} + 4 \times \text{DevRTT}$$

- 평균값에 표준편차의 4배를 더한 값을 타임아웃 값으로 쓴다. 4 × DevRTT가 "안전 여유(safety margin)"이다.
- 초기값(RFC 2988): 첫 측정 때 EstimatedRTT = SampleRTT, DevRTT = SampleRTT / 2. 즉 처음에는 표준편차 값을 평균값의 50%로 잡고, 그다음부터 위 공식으로 구한다.

### 강의 공식과 계산 예

강의에서는 다음 기호를 사용한다.

| 기호 | 의미 | 교재 기호 |
|---|---|---|
| RTT<sub>M</sub> | 이번 통신에서 실제로 측정한 왕복 시간 | SampleRTT |
| RTT<sub>S</sub> | 과거 기록을 누적하여 추정한 평균 왕복 시간 | EstimatedRTT |
| RTT<sub>D</sub> | RTT 값의 변동성(편차) | DevRTT |
| RTO | 패킷 손실로 판단하고 재전송을 시작하는 기준 대기 시간(Retransmission TimeOut) | TimeoutInterval |

> ★ **공식**
>
> RTT<sub>S</sub> = (7/8) × (기존 RTT<sub>S</sub>) + (1/8) × (새로운 RTT<sub>M</sub>)
>
> RTT<sub>D</sub> = (3/4) × (기존 RTT<sub>D</sub>) + (1/4) × |(새로운 RTT<sub>S</sub>) − (새로운 RTT<sub>M</sub>)|
>
> RTO = RTT<sub>S</sub> + 4 × RTT<sub>D</sub>

갑작스러운 네트워크 지연에 RTO 값이 크게 요동치지 않도록 이전 값의 비중(7/8, 3/4)을 새 측정값의 비중(1/8, 1/4)보다 높게 둔다.

```mermaid
sequenceDiagram
    participant S as 송신자
    participant R as 수신자
    Note over S: 초기: RTO = 6.00
    S->>R: SYN (Seq 1400)
    R-->>S: SYN+ACK (Seq 4000, Ack 1401)
    Note over S: RTT_M = 1.5 → RTO = 4.5
    S->>R: ACK (Seq 1401, Ack 4001)
    S->>R: Data 1401~1500 (Seq 1401, Ack 4001)
    S->>R: Data 1501~1600 (Seq 1501, Ack 4001)
    R-->>S: ACK (Seq 4001, Ack 1601)
    Note over S: RTT_M = 2.5 → RTO = 4.75
```

| 단계 | RTT<sub>M</sub> | RTT<sub>S</sub> | RTT<sub>D</sub> | RTO |
|---|---|---|---|---|
| 초기(RTT 0번) | - | - | - | **6.00** (최초 통신 시작 시 고정 초기값) |
| RTT 1번 | 1.5 | 1.5 (초기값이므로 측정값 그대로) | 1.5 / 2 = 0.75 (최초 측정이므로 측정값의 절반) | 1.5 + 4 × 0.75 = **4.5** |
| RTT 2번 | 2.5 | 7/8 × 1.5 + 1/8 × 2.5 = 1.625 | 3/4 × 0.75 + 1/4 × \|1.625 − 2.5\| = 0.5625 + 0.21875 = 0.78125 | 1.625 + 4 × 0.78125 = **4.75** |
| RTT 3번 | 2.0 | 7/8 × 1.625 + 1/8 × 2.0 = 1.421875 + 0.25 = 1.671875 | 3/4 × 0.78125 + 1/4 × \|1.671875 − 2.0\| = 0.5859375 + 0.08203125 = 0.66796875 | 1.671875 + 4 × 0.66796875 ≈ **4.34** |

- RTT 2번부터 정식 가중치 공식을 적용하여 기존 데이터와 새 데이터를 섞는다. RTT<sub>S</sub>는 기존 평균과 새 측정값을 7:1로, RTT<sub>D</sub>는 기존 편차와 이번 예측 오차를 3:1로 반영한다.
- RTT 3번은 이전 단계의 결과(RTT<sub>S</sub> = 1.625, RTT<sub>D</sub> = 0.78125)를 기존 값으로 사용한다.

> 📝 강의 자료에는 RTT 2번의 RTO가 4.74(RTT<sub>D</sub>를 0.78로 반올림해 계산), 칠판 필기에는 RTT 3번의 RTO가 4.39(RTT<sub>S</sub> → 1.67, RTT<sub>D</sub> → 0.68로 반올림해 계산)로 나와 있다. 중간값을 반올림한 정도의 차이이며 공식과 원리는 같다.

---

## 2. TCP의 신뢰성 있는 데이터 전송

- TCP는 IP의 신뢰성 없는 서비스 위에 rdt 서비스를 만든다.
  - 파이프라인 세그먼트
  - 누적 ACK
  - **재전송 타이머는 하나**뿐이다. 데이터는 가장 오래된 미확인 세그먼트에 대해서만 타이머가 설정된다. GBN과 같다.
- 재전송이 일어나는 이유는 두 가지이다.
  1. **타임아웃** 발생
  2. 타임아웃이 아니더라도 **중복 ACK** 발생

### TCP 송신자의 이벤트

| 이벤트 | 동작 |
|---|---|
| **응용에서 데이터를 받음** | 순서 번호를 붙여 세그먼트를 만든다. 순서 번호는 세그먼트 데이터의 첫 바이트의 바이트 스트림 번호이다. 타이머가 돌고 있지 않으면 시작한다. 타이머는 가장 오래된 미확인 세그먼트에 대한 것으로 생각한다. 만료 간격은 TimeoutInterval이다. |
| **타임아웃** | 타임아웃을 일으킨 세그먼트(가장 작은 순서 번호의 미확인 세그먼트)를 재전송한다. 타이머를 다시 시작한다. |
| **ACK 수신** | 이전에 확인되지 않았던 세그먼트를 확인하는 ACK이면 확인된 범위를 갱신한다. 아직 미확인 세그먼트가 있으면 타이머를 시작한다. |

```text
NextSeqNum = InitialSeqNum
SendBase   = InitialSeqNum

loop (forever) {
  switch(event)
  event: 응용 계층에서 데이터 수신
      순서 번호 NextSeqNum으로 TCP 세그먼트 생성
      if (타이머가 돌고 있지 않으면) 타이머 시작
      세그먼트를 IP로 전달
      NextSeqNum = NextSeqNum + length(data)
  event: 타이머 타임아웃
      아직 ACK되지 않은 세그먼트 중 순서 번호가 가장 작은 것을 재전송
      타이머 시작
  event: ACK 필드 값이 y인 ACK 수신
      if (y > SendBase) {
          SendBase = y        /* SendBase-1: 누적 ACK된 마지막 바이트 */
          if (아직 ACK되지 않은 세그먼트가 있으면) 타이머 시작
      }
}
```

### 재전송 시나리오

```mermaid
sequenceDiagram
    participant A as 호스트 A
    participant B as 호스트 B
    Note over A,B: ① ACK 손실
    A->>B: Seq=92, 8바이트
    B--xA: ACK=100 (손실)
    Note over A: 타임아웃
    A->>B: Seq=92, 8바이트 (재전송)
    B-->>A: ACK=100
```

```mermaid
sequenceDiagram
    participant A as 호스트 A
    participant B as 호스트 B
    Note over A,B: ② 조기 타임아웃
    A->>B: Seq=92, 8바이트
    A->>B: Seq=100, 20바이트
    B-->>A: ACK=100 (늦게 도착)
    B-->>A: ACK=120 (늦게 도착)
    Note over A: ACK가 오는 도중 Seq=92의 타이머 만료
    A->>B: Seq=92, 8바이트 (첫 번째 것만 재전송)
    Note over A: ACK=100, ACK=120 도착 → SendBase=120
    B-->>A: ACK=120 (중복 수신분에 대한 누적 ACK)
```

- Seq 92 + Data 8 = ACK 100, Seq 100 + Data 20 = ACK 120이다.
- ACK가 오는 도중에 타임아웃이 발생하면 **첫 번째(가장 오래된) 세그먼트에 대해서만** 재전송한다.

```mermaid
sequenceDiagram
    participant A as 호스트 A
    participant B as 호스트 B
    Note over A,B: ③ 누적 ACK
    A->>B: Seq=92, 8바이트
    A->>B: Seq=100, 20바이트
    B--xA: ACK=100 (손실)
    B-->>A: ACK=120
    Note over A: ACK=120이 ACK=100을 대신함 → 재전송 없음
    A->>B: Seq=120, 15바이트
```

- 손실된 ACK도 다음 ACK가 대신해 줄 수 있다. 이것이 **누적 ACK의 장점**이다.

---

## 3. TCP ACK 생성 [RFC 1122, RFC 2581]

| 수신자에게 일어난 일 | TCP 수신자의 동작 |
|---|---|
| 기대한 순서 번호의 세그먼트가 순서대로 도착. 그 앞 데이터는 이미 모두 ACK함 | **지연 ACK**(delayed ACK). 다음 세그먼트를 최대 500ms 기다린다. 다음 세그먼트가 없으면 ACK를 보낸다. |
| 기대한 순서 번호의 세그먼트가 순서대로 도착. ACK를 보류 중인 세그먼트가 하나 더 있음 | 두 세그먼트를 모두 확인하는 누적 ACK 하나를 **즉시** 보낸다. |
| 기대보다 큰 순서 번호의 세그먼트가 순서 없이 도착. 빈틈(gap) 발견 | 다음에 기대하는 바이트의 순서 번호를 담은 **중복 ACK**를 **즉시** 보낸다. |
| 빈틈을 일부 또는 전부 채우는 세그먼트 도착 | 그 세그먼트가 빈틈의 시작 부분을 채운다면 **즉시** ACK를 보낸다. |

### 지연 ACK (Delayed ACK)

통신이 잘 된다면 어차피 뒤의 ACK가 앞의 ACK를 대신(커버)해 줄 것이다. 그렇다면 첫 번째 ACK를 굳이 보낼 필요가 있을까? 그래서 ACK를 바로 보내지 않고 조금 미룬다.

지연 ACK에서 ACK를 보내는 경우는 다음 두 가지이다.

1. 세그먼트 1개를 받은 뒤 timeout 전에 n번째 세그먼트를 받은 경우
   - **TcpAckFrequency** 매개변수로 n 값을 제어한다. 1, 2, 3, …, n−1번째에는 ACK를 보내지 않고 n번째에 ACK를 보낸다.
   - 대부분의 OS는 기본값으로 2를 사용한다. 두 번째마다 ACK를 보낸다. 예: No ACK, ACK, No ACK, ACK, No ACK, …
   - n = 3이면 ACK 2개를 건너뛰고 ACK를 보내기를 반복한다.
2. 세그먼트 1개를 받은 뒤 다음 데이터가 오지 않아 timeout이 발생한 경우. 표준은 500ms이고 Windows는 200ms이다.

---

## 4. 빠른 재전송 (Fast retransmit)

- 타임아웃 기간은 상대적으로 긴 경우가 많다. 그래서 손실된 패킷을 재전송하기까지 오래 기다린다.
- 대신 **중복 ACK**로 손실된 세그먼트를 감지한다.
  - 송신자는 보통 많은 세그먼트를 연달아 보낸다.
  - 세그먼트 하나가 손실되면 중복 ACK가 많이 생길 가능성이 크다.

> **빠른 재전송**: 송신자가 같은 데이터에 대한 ACK를 3개 더 받으면(**3중복 ACK**, triple duplicate ACKs), 타임아웃을 기다리지 않고 순서 번호가 가장 작은 미확인 세그먼트를 재전송한다. 미확인 세그먼트가 손실되었을 가능성이 크기 때문이다.

![TCP 순서 번호 · 누적 ACK와 3중복 ACK 빠른 재전송 타임라인](images/9-2-tcp-seq-ack-fast-retransmit.svg)

```mermaid
sequenceDiagram
    participant A as 호스트 A
    participant B as 호스트 B
    A->>B: Seq=92, 8바이트
    A-xB: Seq=100, 20바이트 (손실)
    A->>B: Seq=120
    A->>B: Seq=140
    A->>B: Seq=160
    B-->>A: ACK=100 (정상 ACK)
    B-->>A: ACK=100 (중복 1)
    B-->>A: ACK=100 (중복 2)
    B-->>A: ACK=100 (중복 3)
    Note over A: 3중복 ACK → 타임아웃 전에 재전송
    A->>B: Seq=100, 20바이트
```

- 그림에는 ACK 100이 4개 있다. 처음 ACK 100은 정상적인 ACK이고, 그다음 ACK 100 세 개가 **3개의 중복 ACK**이다. 중복 ACK가 4개처럼 보이지만 3개인 이유이다.
- 중복 ACK가 발생하는 이유는 손실이 났기 때문이다. 타임아웃이 문제가 생겨 제시간에 ACK가 오지 않는 것이듯, 중복 ACK도 문제가 생겨서 온 것이라고 추론할 수 있다.

```text
event: ACK 필드 값이 y인 ACK 수신
    if (y > SendBase) {
        SendBase = y
        if (아직 ACK되지 않은 세그먼트가 있으면) 타이머 시작
    }
    else {  /* 이미 ACK된 세그먼트에 대한 중복 ACK */
        y에 대한 중복 ACK 수 증가
        if (y에 대한 중복 ACK 수 == 3)
            순서 번호 y인 세그먼트 재전송   /* 빠른 재전송 */
    }
```

---

[🏠 9주차 학습 가이드](README.md) · [◀ 9-1. TCP 개요와 세그먼트 구조](9-1-tcp-overview-and-segment.md) · 다음: [9-3. 흐름 제어와 연결 관리 ▶](9-3-tcp-flow-control-and-connection.md)
