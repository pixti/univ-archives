# 2-4. 네트워크 분류와 프로토콜

[🏠 2주차 학습 가이드](README.md) · [◀ 2-3. TCP/IP 모델과 계층별 장치](2-3-tcp-ip-model-and-devices.md) · 다음 주차: [3\~4주차 응용 계층 (Chapter 2) ▶](../week03-application-layer/README.md)

---

## 1. 구성 범위에 따른 네트워크 분류

| 구분 | 명칭 | 영역 | 망 크기 | 망 구성 복잡도 |
|---|---|---|---|---|
| **LAN** | Local Area Network(근거리 네트워크) | \~1km | 작음 | 단순 |
| **MAN** | Metropolitan Area Network(도시권 네트워크) | 1\~100km | 보통 | 보통 |
| **WAN** | Wide Area Network(원거리·광역 네트워크) | 100km\~ | 큼 | 복잡 |

### LAN (Local Area Network)

- 한정된 좁은 지역에 구성한 네트워크이다. 예: PC방, 사무실, 연구소, 학교
- 일반적으로 사용자의 장치를 포함한다. 예: 컴퓨터, 서버, 스마트폰, 노트북
- 예: 금오공대 네트워크, 서울대 네트워크, 경북대 네트워크
- 라우터 하나의 인터페이스(잭)에 물려 있는 장치들의 집합이며, 많아야 수십\~수백 대 규모이다.

### MAN (Metropolitan Area Network)

- 도시 정도의 지역(시·도 단위)에 구성한 네트워크이다.
- LAN과 WAN의 중간 영역이다.

### WAN (Wide Area Network)

- 넓은 지역을 연결하는 네트워크이다.
- 두 개 이상의 LAN을 넓은 지역에 걸쳐 연결한다. 라우터들의 집합이라고 볼 수 있다.
- 예: SK 브로드밴드, KT, LG 유플러스

```mermaid
flowchart LR
    subgraph WAN["WAN"]
        direction LR
        subgraph MAN1["MAN"]
            r1(("R")) --- r2(("R"))
        end
        r3(("R")) --- r4(("R"))
        r2 --- r3
        r1 --- r4
    end
    lan1["LAN"] --- r1
    lan2["LAN"] --- r2
    lan3["LAN"] --- r3
    lan4["LAN"] --- r4
```

- 요즘은 MAN과 WAN의 경계가 애매해져 MAN이라는 말은 거의 사용하지 않고 WAN이라고 한다.

> 💡 **참고:** LAN보다 더 좁은 범위의 네트워크도 있다.
> - **PAN**(Personal Area Network): 블루투스처럼 수 m\~10m 안팎에서 개인 기기를 연결한다.
> - **BAN**(Body Area Network): 스마트워치나 의료 센서처럼 몸에 착용한 기기들이 2\~3m 이내에서 연결된다.

### 인터넷 (INTERNET)

- 전 세계의 수많은 LAN과 WAN이 연결된 거대한 네트워크이다.
- 네트워크가 확장되면서 연결된 네트워크끼리는 서로 같은 프로토콜을 사용한다.

---

## 2. 네트워크 프로토콜

- 연결된 네트워크끼리 통신하기 위한 규약, 약속, 규격이다.
- 서로 연결된 네트워크는 같은 규칙(프로토콜)을 사용해야 한다.
- 각 계층에는 많은 프로토콜이 있다.

```mermaid
flowchart TB
    subgraph app["응용 계층"]
        FTP["FTP"]
        HTTP["HTTP"]
        SMTP["SMTP"]
        DNS["DNS"]
        RTP["RTP"]
    end
    subgraph tp["전송 계층"]
        TCP["TCP"]
        UDP["UDP"]
    end
    subgraph inet["인터넷 계층"]
        IP["IP"]
    end
    subgraph na["네트워크 접속 계층"]
        LAN["LAN"]
        WAN["WAN"]
    end
    FTP --- TCP
    HTTP --- TCP
    SMTP --- TCP
    DNS --- UDP
    RTP --- UDP
    TCP --- IP
    UDP --- IP
    IP --- LAN
    IP --- WAN
```

| 프로토콜 | 용도 |
|---|---|
| HTTP | 웹 |
| SMTP | 이메일 전송 |
| FTP | 파일 전송 |
| DNS | 도메인 이름 → IP 주소 변환 |
| RTP | 실시간(real-time) 음성·동영상 전송 |

### LAN, WAN 프로토콜 (데이터 링크 계층 & 물리 계층)

데이터 링크 계층은 다시 **LLC**(Logical Link Control)와 **MAC**(Medium Access Control) 부계층으로 나뉜다.

| 구분 | 데이터 링크 계층 | 물리 계층 |
|---|---|---|
| **LAN** | LLC: IEEE 802.2 LLC<br/>MAC: Ethernet, IEEE 802.3(CSMA/CD), IEEE 802.4(Token Bus), IEEE 802.5(Token Ring), FDDI, IEEE 802.11(WLAN) | 각 표준이 함께 규정 |
| **WAN** | SDLC, HDLC, PPP, LAPB(X.25), Frame Relay, ATM | EIA/TIA-232, EIA/TIA-449, V.24, V.35, HSSI, G.703, EIA-530 |

IEEE 802 표준 중 자주 쓰는 것은 다음과 같다.

| 표준 | 대상 |
|---|---|
| IEEE 802.3 | 유선 LAN(이더넷) |
| IEEE 802.11 | 무선 LAN(Wi-Fi) |
| IEEE 802.15 | 무선 개인 영역 네트워크(WPAN). 블루투스(802.15.1)가 여기에 속한다. |

---

[🏠 2주차 학습 가이드](README.md) · [◀ 2-3. TCP/IP 모델과 계층별 장치](2-3-tcp-ip-model-and-devices.md) · 다음 주차: [3\~4주차 응용 계층 (Chapter 2) ▶](../week03-application-layer/README.md)
