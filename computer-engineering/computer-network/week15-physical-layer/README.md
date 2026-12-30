# Week 15: 물리 계층 (전송 매체, 신호 인코딩)

[🏠 컴퓨터네트워크](../README.md) · **15주차 학습 가이드** · 📑 [15-1](15-1-transmission-media.md) · [15-2](15-2-signal-encoding-digital.md) · [15-3](15-3-digital-to-analog-modulation.md) · [15-4](15-4-analog-data-pcm.md)

[◀ 14-5. VLAN과 L4 · L7 스위치](../week14-link-layer/14-5-vlan-l4-l7-switch.md) · 다음: [15-1. 전송 매체 (유선 케이블, 무선 주파수) ▶](15-1-transmission-media.md)

컴퓨터네트워크(GA1010) 15주차(15-1강, 15-2강) 정리이다. 추가 강의 자료(전송 매체, 신호 인코딩)로 TCP/IP 모델의 가장 아래인 물리 계층을 다룬다. 유선 케이블과 무선 주파수의 특징, 그리고 비트를 신호로 바꾸는 방법(맨체스터, ASK · FSK · PSK · QAM, PCM)을 정리했다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** / ★ | 헷갈리기 쉬운 부분, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 15-1 | [전송 매체 (유선 케이블, 무선 주파수)](15-1-transmission-media.md) | 물리 계층과 매체, 꼬임선(UTP) · 동축 케이블 · 광섬유, 디지털 · 아날로그, 주기 신호, 주파수 f = 1/T, ITU 주파수 분류, 저주파 · 고주파 특징(에너지, 방향성, 감쇄, 회절), 대역폭, 주파수 스펙트럼 |
| 15-2 | [신호 인코딩과 디지털 신호 (맨체스터)](15-2-signal-encoding-digital.md) | 변조 · 복조, 인코딩 방법 4가지, 신호 표현 방식, ASCII · 유니코드, 기준선, DC Component, 자기 동기화, 맨체스터(클락 XOR 데이터) |
| 15-3 | [디지털 데이터 → 아날로그 신호](15-3-digital-to-analog-modulation.md) | 반송파 A sin(2πft + θ), ASK · FSK · PSK · QAM, 멀티레벨 L = log<sub>2</sub>S와 와이파이 칸 수, 8-QAM, M-QAM |
| 15-4 | [아날로그 데이터 변환 (PCM, AM · FM · PM)](15-4-analog-data-pcm.md) | PCM 표본화 · 양자화 · 부호화, Nyquist 2배, L = 2<sup>n</sup> · δ = D / 2<sup>n</sup> 예제, 양자화 오차, Bit Depth, MP3 128 kbps, AM · FM · PM |

## 핵심 정리

![물리 계층 한 장 치트시트: 주파수 특징 · 맨체스터 · QAM · PCM](images/physical-cheat-sheet.svg)

```mermaid
flowchart TD
    P["물리 계층<br/>비트 ↔ 신호"] --> MD["전송 매체"]
    P --> EN["신호 인코딩"]
    MD --> WI["유선<br/>꼬임선, 동축, 광섬유"]
    MD --> WL["무선<br/>라디오파, 마이크로파, 적외선"]
    EN --> DD["디지털 → 디지털<br/>맨체스터"]
    EN --> DA["디지털 → 아날로그<br/>ASK, FSK, PSK, QAM"]
    EN --> AD["아날로그 → 디지털<br/>PCM"]
    EN --> AA["아날로그 → 아날로그<br/>AM, FM, PM"]
```

- **전송 매체**
  - 유선은 물리적 경로, 무선은 공간으로 신호를 전달한다.
  - UTP는 가장 널리 쓰이고 두 쌍(최근 4쌍)으로 송수신한다. 동축 케이블은 차폐로 잡음이 적다. 광섬유는 빛의 전반사로 감쇄 · 오류가 매우 낮지만 비싸고 분기가 어렵다.
- **주파수**
  - f = 1/T이다. 저주파수는 에너지가 적고, 전방향으로 퍼지며, 감쇄가 작고, 회절이 크다. 고주파수는 반대이다.
  - 대역폭은 주파수 범위(Hz)이자 전송 속도(bps)이다.
- **디지털 신호**
  - 수신자는 비트 시간의 평균을 기준선과 비교한다.
  - 전압 평균이 0이 아니면 DC Component 문제가 생긴다. 같은 비트가 이어지면 동기화가 깨지므로 자기 동기화가 필요하다.
  - 맨체스터는 클락 XOR 데이터로 비트 중간에 반드시 전이한다(0: High → Low, 1: Low → High). 두 문제를 모두 해결한다.
- **디지털 → 아날로그**
  - ASK는 진폭, FSK는 주파수, PSK는 위상, QAM은 진폭 + 위상을 바꾼다.
  - 신호 종류 S개이면 신호 하나에 log<sub>2</sub>S 비트를 싣는다. 종류가 많을수록 빠르지만 오류에 약하다.
- **PCM**
  - 표본화(최고 주파수의 2배 이상) → 양자화(L = 2<sup>n</sup>, δ = D / 2<sup>n</sup>) → 부호화(n비트) 순서이다. n이 클수록 오차가 작다.

---

[🏠 컴퓨터네트워크](../README.md) · **15주차 학습 가이드** · 📑 [15-1](15-1-transmission-media.md) · [15-2](15-2-signal-encoding-digital.md) · [15-3](15-3-digital-to-analog-modulation.md) · [15-4](15-4-analog-data-pcm.md)

[◀ 14-5. VLAN과 L4 · L7 스위치](../week14-link-layer/14-5-vlan-l4-l7-switch.md) · 다음: [15-1. 전송 매체 (유선 케이블, 무선 주파수) ▶](15-1-transmission-media.md)
