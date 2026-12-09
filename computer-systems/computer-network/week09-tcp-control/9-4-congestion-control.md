# 9-4. 혼잡 제어 (3.6\~3.7)

[🏠 9주차 학습 가이드](README.md) · [◀ 9-3. 흐름 제어와 연결 관리](9-3-tcp-flow-control-and-connection.md) · 다음 주차: [10주차 IP 주소 ▶](../week10-ip-addressing/README.md)

---

## 1. 혼잡 제어의 원리 (3.6)

TCP에서 흐름 제어와 혼잡 제어는 모두 송신자의 속도를 조절한다. 기준이 다르다.

| 구분 | 기준 |
|---|---|
| 흐름 제어 | **수신자의 버퍼** |
| 혼잡 제어 | 네트워크 중간 **라우터의 능력** |

**혼잡**(congestion): 비공식적으로 말하면 "너무 많은 출발지가 너무 많은 데이터를 너무 빠르게 보내서 네트워크가 감당하지 못하는 상태"이다.

- 흐름 제어와는 다르다.
- 증상
  - 패킷 손실(라우터의 버퍼 오버플로우)
  - 긴 지연(라우터 버퍼에서의 큐잉)
- 네트워크에서 가장 중요한 문제 10가지에 꼽힌다.

![혼잡의 비용](images/9-4-congestion-costs.svg)

### 시나리오 1: 무한 버퍼

- 송신자 둘, 수신자 둘, 라우터 하나. 라우터의 버퍼는 무한하다.
- 출력 링크 용량은 R이고 재전송은 없다.
- 연결당 최대 처리율은 R/2이다.
- 도착률 λ<sub>in</sub>이 용량(R/2)에 가까워지면 지연이 매우 커진다(그림 ①, ②).

### 시나리오 2: 유한 버퍼와 재전송

- 라우터 하나, 버퍼는 유한하다.
- 송신자는 타임아웃된 패킷을 재전송한다.
  - 응용 계층 입력 = 응용 계층 출력: λ<sub>in</sub> = λ<sub>out</sub>
  - 전송 계층 입력에는 재전송이 포함된다: λ'<sub>in</sub> ≥ λ<sub>in</sub>

| 가정 | 결과 |
|---|---|
| 이상적: 완벽한 정보. 라우터 버퍼가 비어 있을 때만 보낸다. | 손실이 없어 처리율이 R/2까지 λ'<sub>in</sub>을 그대로 따라간다. |
| 이상적: 손실을 안다. 버퍼가 가득 차 패킷이 버려지면 송신자는 손실이 확실한 패킷만 재전송한다. | R/2로 보낼 때 일부 패킷은 재전송이므로 유용한 처리율(goodput)이 R/2보다 작아진다. |
| 현실적: 중복. 패킷이 버려지기도 하고, 송신자가 조기 타임아웃으로 같은 패킷을 두 번 보내 둘 다 전달되기도 한다. | 처리율이 더 떨어진다. |

혼잡의 "비용":

- 주어진 goodput을 얻기 위해 더 많은 일(재전송)을 해야 한다.
- 불필요한 재전송 때문에 링크가 같은 패킷의 사본을 여러 개 나른다. goodput이 줄어든다.

### 시나리오 3: 다중 홉 경로

- 송신자 넷, 다중 홉 경로, 타임아웃과 재전송이 있다.
- λ<sub>in</sub>과 λ'<sub>in</sub>이 커지면 어떻게 되는가? 한 경로의 트래픽이 커지면 다른 경로의 패킷이 공유 라우터에서 모두 버려져 처리율이 **0**으로 떨어진다(그림 ③).
- 또 하나의 비용: 패킷이 버려지면 그 패킷을 운반하느라 앞 구간(upstream)에서 사용한 전송 용량이 모두 낭비된다.

> 📝 **혼잡 제어를 하지 않으면?** x축을 전송 속도, y축을 받는 속도라 하자. 보내는 만큼 잘 받다가 라우터의 능력 한계에 도달한다. 이때 100을 보내면 처리율이 한계인 100에 머무는 것이 아니라 오히려 **0으로 떨어져 버린다**. 실제 통신은 여러 라우터를 거치며, 라우터들이 대역을 분배하는 과정에서 버려지는 패킷이 앞 구간의 자원을 낭비하기 때문이다.

---

## 2. TCP 혼잡 제어 (3.7)

### 송신자는 혼잡을 어떻게 알아내는가

송신 윈도우 = **min(RWND, CWND)** 이다. 흐름 제어는 수신자가 RWND를 알려 주지만, 혼잡 제어는 라우터가 값을 알려 주지 않는다. 송신자는 간접적으로 추측해야 한다.

| 판단 | 근거 |
|---|---|
| 혼잡하지 않다(잘 간다). | 데이터를 보냈는데 **ACK가 정상적으로 온다**. |
| 혼잡하다(못 간다). | **손실 이벤트** = **타임아웃** 또는 **3중복 ACK**. 즉 데이터가 손실되었다. |

- 라우터는 자신의 큐(버퍼)가 가득 차면 더 받지 못하고 패킷을 버린다(drop). 송신자는 이 "버려짐"을 통해 혼잡을 추측한다.
- 손실 이벤트가 생기면 TCP 송신자는 전송 속도(CongWin, cwnd)를 줄인다.

| 손실 이벤트 | 상황 | 판단 |
|---|---|---|
| **타임아웃** | 패킷을 보냈는데 약속된 시간(RTO)이 지나도 ACK가 오지 않는다. | "라우터가 너무 막혀 큐가 넘쳤고 내 패킷이 버려졌다. 네트워크 상태가 아주 나쁘다." → **심각한 혼잡** |
| **3중복 ACK** | 1, 2, 3, 4번을 보냈는데 "1번 잘 받았다, 2번 달라", "2번 달라", "2번 달라"처럼 같은 ACK만 온다. | "3, 4번이 도착해 수신자가 피드백을 주는 걸 보면 네트워크가 아예 멈춘 것은 아니고, 2번만 중간에서 유실되었다." → **가벼운 혼잡** |

세 가지 메커니즘이 있다.

1. AIMD
2. 슬로 스타트(slow start)
3. 타임아웃 이후의 보수적 동작

### 송신 속도와 cwnd

```text
 송신자의 순서 번호 공간
 ├── ACK 받음 ──┤── 보냈지만 ACK 안 옴("in-flight") ──┤
 last byte ACKed                          last byte sent
               ◀──────────── cwnd ─────────────▶
```

$$\text{LastByteSent} - \text{LastByteAcked} \le \text{cwnd}$$

- 대략 cwnd 바이트를 보내고, RTT 동안 ACK를 기다린 뒤 더 보낸다.

$$\text{rate} \approx \frac{\text{cwnd}}{\text{RTT}}\ \text{bytes/sec}$$

- cwnd는 송신자가 인지한 네트워크 혼잡에 따라 동적으로 바뀐다.

### AIMD (Additive Increase Multiplicative Decrease)

송신자는 손실이 일어날 때까지 전송 속도(윈도우 크기)를 높이며 쓸 수 있는 대역폭을 탐색한다.

- **가산 증가**(additive increase): 손실을 감지할 때까지 RTT마다 cwnd를 1 MSS씩 늘린다.
- **곱셈 감소**(multiplicative decrease): 손실이 생기면 cwnd를 절반으로 줄인다.

![AIMD 톱니 모양](images/9-4-aimd-sawtooth.svg)

- 이 때문에 cwnd는 톱니(saw tooth) 모양으로 변하며 대역폭을 탐색한다.

---

## 3. 슬로 스타트와 혼잡 회피

### 슬로 스타트 (Slow Start)

연결이 시작되면 첫 손실이 일어날 때까지 속도를 **지수적으로** 늘린다.

- 처음에는 cwnd = 1 MSS이다. MSS는 세그먼트 하나에 담을 수 있는 최대 데이터 크기로, 이더넷(MTU 1500바이트)에서는 약 1460바이트이다.
- RTT마다 cwnd를 2배로 늘린다(1, 2, 4, 8, …).
- 구현: ACK를 하나 받을 때마다 cwnd를 1 MSS씩 늘린다. `CongWin ← CongWin + 1*MSS (ACK마다)`

```mermaid
sequenceDiagram
    participant A as 호스트 A
    participant B as 호스트 B
    Note over A: cwnd = 1
    A->>B: seg 1
    B-->>A: ACK
    Note over A: cwnd = 2
    A->>B: seg 2
    A->>B: seg 3
    B-->>A: ACK
    B-->>A: ACK
    Note over A: cwnd = 4
    A->>B: seg 4
    A->>B: seg 5
    A->>B: seg 6
    A->>B: seg 7
    B-->>A: ACK ×4
    Note over A: cwnd = 8
```

- 요약: 처음 속도는 느리지만 지수적으로 빠르게 올라간다.

### 혼잡을 감지하면 다시 1부터?

혼잡이 발생하기 전에는 CWND를 2배씩 늘린다(1, 2, 4, 8, …). 데이터를 보냈는데 ACK가 잘 오는 것이 "아직 혼잡이 아니다"라는 판단의 근거이다. 문제가 생긴 것, 즉 타임아웃이나 3중복 ACK로 데이터 손실을 인지하면 "여기서 혼잡이 발생했다"고 추측하고 CWND를 다시 1로 맞춘다(1, 2, 4, 8, …). 이것이 혼잡을 추측하는 방법이다.

그런데 라우터가 감당할 수 있는 양이 100이라면, 2배씩만 늘리면 1, 2, 4, 8, 16, 32, 64, 128로 64에서 바로 128로 넘어가 버려서 100 근처를 찾을 수 없다. 대신 64부터 65, 66, …처럼 1씩 늘리면 100을 찾을 수 있다.

| 단계 | cwnd 증가 방식 |
|---|---|
| **Slow Start** | 2배씩 늘린다(지수 증가). |
| **Congestion Avoidance**(혼잡 회피) | +1씩 늘린다(선형 증가). |

두 단계의 경계선은 어디인가? 그 경계가 **임계치**(threshold, ssthresh)이다. Slow Start로 2배씩 늘려 보다가 손실이 발생하면 그 절반을 임계치로 잡고, 그 뒤로는 Congestion Avoidance로 1씩 늘려 본다. 이렇게 알맞은 CWND를 찾아낸다.

### 슬로 스타트에서 혼잡 회피로 전환

- 질문: 지수 증가에서 선형 증가로 언제 바꾸는가?
- 답: cwnd가 타임아웃 직전 값의 1/2에 도달하면 바꾼다.
- 구현
  - 변수 `ssthresh`를 둔다.
  - 손실 이벤트가 생기면 ssthresh를 손실 직전 cwnd의 1/2로 설정한다.

### 혼잡 회피 (Congestion Avoidance)

- cwnd ≥ ssthresh가 되면 시작한다.
- ACK를 받을 때마다 `cwnd ← cwnd + MSS × (MSS / cwnd)`
- RTT마다 `cwnd ← cwnd + MSS`, 즉 선형으로 증가한다.

ACK 하나당 MSS × (MSS / cwnd)를 더하는 이유는 다음과 같다.

- 현재 cwnd에서 보낼 수 있는 패킷 수(= RTT 동안 받는 ACK 수): N = cwnd / MSS
- RTT당 1 MSS를 늘리려면 ACK 하나당 증가량은 MSS / N = MSS / (cwnd / MSS) = MSS × (MSS / cwnd)
- 즉 cwnd만큼의 ACK를 받으면 1 MSS가 늘어난다. `cwnd ← cwnd + 1*MSS (cwnd 크기만큼의 ACK마다)`

---

## 4. TCP Tahoe와 TCP Reno

![TCP Tahoe와 Reno의 cwnd 변화](images/9-4-cwnd-tahoe-reno.svg)

| 손실 이벤트 | TCP Tahoe | TCP Reno |
|---|---|---|
| 타임아웃 | ssthresh = cwnd/2, cwnd = 1 MSS → 슬로 스타트 | ssthresh = cwnd/2, cwnd = 1 MSS → 슬로 스타트 |
| 3중복 ACK | ssthresh = cwnd/2, cwnd = 1 MSS → 슬로 스타트 (타임아웃과 구분하지 않는다) | ssthresh = cwnd/2, **cwnd = ssthresh** → 혼잡 회피(선형 증가) |

- **TCP Tahoe**: 중복 ACK가 발생하든 타임아웃이 발생하든 **항상** 임계치를 잡고 cwnd를 1부터 다시 시작한다. 임계치는 손실이 발생한 시점 cwnd의 절반이다.
- **TCP Reno**: 타임아웃은 심각하고 3중복 ACK는 덜 심각하다고 구분한다.
  - 타임아웃: 심각하므로 임계치를 절반으로 잡고 1부터 시작한다.
  - 3중복 ACK: 중복 ACK가 온다는 것은 네트워크가 일부 세그먼트는 전달할 수 있다는 뜻이다. 심각하지 않으므로 절반(중간값)으로 잡고 거기서 바로 선형 증가를 시작한다. 타임아웃을 기다리지 않고 즉시 재전송하는 것을 **빠른 재전송**(Fast Retransmit), 윈도우를 절반으로만 줄이는 것을 **빠른 회복**(Fast Recovery)이라고 한다.

그림의 예: 라운드 8에서 cwnd = 12일 때 손실이 일어나면 ssthresh = 6이 된다. Tahoe는 cwnd = 1부터 슬로 스타트를 다시 하고, Reno(3중복 ACK)는 cwnd = 6에서 바로 선형 증가한다.

> 💡 **참고:** 수업과 그림은 빠른 회복을 "cwnd = ssthresh"로 단순화하였다. 실제 표준(RFC 5681)과 교재 본문은 3중복 ACK를 받으면 cwnd = ssthresh + 3 MSS(중복 ACK 3개만큼 네트워크를 떠난 세그먼트를 반영)로 잡는다. 이후 새 ACK가 오면 cwnd를 ssthresh로 되돌리고 혼잡 회피를 한다. 그래서 교재 그림의 Reno는 12 → 9에서 선형 증가한다.

### 요약

| 상태 | 이벤트 | TCP 송신자의 동작 | 설명 |
|---|---|---|---|
| Slow Start (SS) | 이전에 확인되지 않은 데이터의 ACK 수신 | CongWin = CongWin + MSS. CongWin > Threshold이면 상태를 "혼잡 회피"로 바꾼다. | RTT마다 CongWin이 2배가 된다. |
| Congestion Avoidance (CA) | 이전에 확인되지 않은 데이터의 ACK 수신 | CongWin = CongWin + MSS × (MSS / CongWin) | 가산 증가. RTT마다 CongWin이 1 MSS 증가한다. |
| SS 또는 CA | 3중복 ACK로 손실 감지 | Threshold = CongWin/2, CongWin = Threshold, 상태를 "혼잡 회피"로 바꾼다. | 빠른 회복. 곱셈 감소를 구현한다. CongWin은 1 MSS 아래로 내려가지 않는다. |
| SS 또는 CA | 타임아웃 | Threshold = CongWin/2, CongWin = 1 MSS, 상태를 "슬로 스타트"로 바꾼다. | 슬로 스타트로 들어간다. |
| SS 또는 CA | 중복 ACK | 확인 중인 세그먼트의 중복 ACK 수를 센다. | CongWin과 Threshold는 바뀌지 않는다. |

```text
for every ACK {
    if (CongWin < Threshold) CongWin = CongWin + MSS;               // SS
    else                     CongWin = CongWin + MSS * (MSS/CongWin); // CA
}
for every timeout {
    Threshold = CongWin / 2;
    CongWin   = MSS;
}
for every 3 duplicate ACKs {   // TCP RENO
    Threshold = CongWin / 2;
    CongWin   = CongWin / 2;
}
```

```mermaid
stateDiagram-v2
    [*] --> SlowStart: cwnd = 1 MSS
    SlowStart --> SlowStart: 새 ACK / cwnd += MSS
    SlowStart --> CongestionAvoidance: cwnd ≥ ssthresh
    CongestionAvoidance --> CongestionAvoidance: 새 ACK / cwnd += MSS·(MSS/cwnd)
    SlowStart --> SlowStart: 타임아웃 / ssthresh = cwnd/2, cwnd = 1
    CongestionAvoidance --> SlowStart: 타임아웃 / ssthresh = cwnd/2, cwnd = 1
    SlowStart --> CongestionAvoidance: 3중복 ACK (Reno) / ssthresh = cwnd/2, cwnd = ssthresh
    CongestionAvoidance --> CongestionAvoidance: 3중복 ACK (Reno) / ssthresh = cwnd/2, cwnd = ssthresh
```

정리하면 송신자는 데이터가 "잘 간다"는 간접 증거인 **정상적인 ACK의 도착**으로 윈도우를 조금씩 늘리고(Additive Increase), "못 간다"는 간접 증거인 **타임아웃이나 중복 ACK**를 감지하면 윈도우를 크게 줄이는(Multiplicative Decrease) 방식으로, 끊임없이 간을 보며(추측하며) 전송 속도를 조절한다.

---

## 5. TCP 처리율과 공정성

### TCP 처리율

- 윈도우 크기와 RTT의 함수로 본 평균 TCP 처리율이다. 슬로 스타트는 무시하고 항상 보낼 데이터가 있다고 가정한다.
- W: 손실이 일어나는 윈도우 크기(바이트)
  - 평균 윈도우 크기(전송 중인 바이트 수)는 3/4 W이다. 윈도우가 W/2와 W 사이를 오가기 때문이다.
  - 평균 처리율은 RTT당 3/4 W이다.

$$\text{평균 TCP 처리율} = \frac{3}{4}\cdot\frac{W}{RTT}\ \text{bytes/sec}$$

### 길고 굵은 파이프에서의 TCP

- 예: 1500바이트 세그먼트, RTT 100ms, 목표 처리율 10Gbps
- 전송 중인 세그먼트가 W = 83,333개 있어야 한다.
- 세그먼트 손실 확률 L로 본 처리율 [Mathis 1997]:

$$\text{TCP 처리율} = \frac{1.22 \cdot MSS}{RTT\sqrt{L}}$$

- 10Gbps를 얻으려면 손실률이 L = 2 × 10<sup>−10</sup>이어야 한다. 매우 작은 손실률이다.
- 그래서 고속용 새 TCP 버전들이 연구되고 있다.

### TCP 공정성 (Fairness)

- 공정성 목표: K개의 TCP 세션이 대역폭 R인 같은 병목 링크를 공유하면 각자 평균 R/K의 속도를 가져야 한다.
- TCP가 공정한 이유(두 세션이 경쟁할 때):
  - 가산 증가는 처리율이 늘어날 때 기울기 1로 함께 늘어난다.
  - 곱셈 감소는 처리율을 비율대로 줄인다.
  - 이를 반복하면 두 연결의 처리율이 같은 몫(equal bandwidth share)으로 수렴한다.

| 공정성 관련 문제 | 설명 |
|---|---|
| **UDP** | 멀티미디어 응용은 혼잡 제어로 속도가 억제되는 것을 원하지 않아 TCP 대신 UDP를 많이 쓴다. 일정한 속도로 음성·영상을 보내고 패킷 손실은 견딘다. |
| **병렬 TCP 연결** | 응용은 두 호스트 사이에 여러 개의 병렬 연결을 열 수 있다. 웹 브라우저가 그렇다. 예: 속도 R인 링크에 기존 연결이 9개 있을 때, 새 응용이 TCP 1개를 요청하면 R/10을 받지만 TCP 11개를 요청하면 R/2를 받는다. |

### 명시적 혼잡 알림 (ECN, Explicit Congestion Notification)

네트워크 지원 혼잡 제어이다.

```mermaid
sequenceDiagram
    participant S as 출발지
    participant R as 라우터
    participant D as 목적지
    S->>R: IP 데이터그램 (ECN=00)
    Note over R: 혼잡 → IP 헤더의 ECN 비트를 11로 표시
    R->>D: IP 데이터그램 (ECN=11)
    D-->>S: TCP ACK 세그먼트 (ECE=1)
    Note over S: 혼잡을 알고 전송 속도를 줄인다
```

- 네트워크 라우터가 IP 헤더(ToS 필드)의 두 비트를 표시하여 혼잡을 나타낸다.
- 혼잡 표시는 수신 호스트까지 전달된다.
- 수신자는 IP 데이터그램의 혼잡 표시를 보고, 수신자→송신자 ACK 세그먼트의 ECE 비트를 1로 설정하여 송신자에게 혼잡을 알린다.

---

## 6. Chapter 3 요약

- 전송 계층 서비스의 원리
  - 다중화, 역다중화
  - 신뢰성 있는 데이터 전송
  - 흐름 제어
  - 혼잡 제어
- 인터넷에서의 구현: UDP, TCP
- 다음 장: 네트워크 "엣지"(응용, 전송 계층)를 떠나 네트워크 "코어"로 들어간다. 네트워크 계층은 데이터 평면(data plane)과 제어 평면(control plane) 두 장으로 다룬다.

---

[🏠 9주차 학습 가이드](README.md) · [◀ 9-3. 흐름 제어와 연결 관리](9-3-tcp-flow-control-and-connection.md) · 다음 주차: [10주차 IP 주소 ▶](../week10-ip-addressing/README.md)
