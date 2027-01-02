# Week 13: 입출력장치 (I/O Devices)

[🏠 컴퓨터구조](../README.md) · [◀ 12주차](../week12-secondary-storage-2/README.md) · **13주차** · 📑 [디스크 문제](practice.md) · [시험문제](exam-questions.md) · [14주차 ▶](../week14-cpu-instructions/README.md)

---

입출력장치의 종류와 원리, 입출력 모듈, 주소 지정 방식, 통신 방식을 정리한다. 이 주차의 수업에서는 [디스크 계산과 스케줄링 문제](practice.md)도 풀었다(★ 시험 출제).

### 학습 목표

- 입력장치, 출력장치, 통신장치의 원리를 설명한다.
- 입출력 모듈이 필요한 이유와 기능을 설명한다.
- 메모리 사상 입출력과 분리형 입출력을 비교한다.
- 프로그램 입출력, 인터럽트 구동 입출력, DMA를 비교한다.

---

## 1. 입력장치

![입출력장치의 분류](images/01-io-device-classification.svg)

![주요 입력장치와 변환 원리 표](images/02-input-devices.svg)

입력장치는 문자, 소리, 영상을 **2진 코드로 변환**하여 CPU나 주기억장치에 전달한다.

| 장치 | 입력하는 정보 |
|---|---|
| 키보드 | 문자, 숫자, 명령 |
| 마우스, 트랙볼, 터치패드 | 커서 이동, 클릭 |
| 마이크로폰, 웹캠 | 소리, 영상을 디지털 신호로 변환 |
| 그래픽 태블릿 | 펜의 좌표 |
| 게임 컨트롤러, 조이스틱 | 조작 정보 |

### 1.1 스캐너

![스캐너의 판독 과정과 종류](images/03-scanner.svg)

문서의 반사광을 전기 신호로 바꾸어 입력한다. 평판, 시트피드, 핸드헬드, 바코드, 드럼(필름), 3D 스캐너가 있다. 성능 단위는 **DPI**(Dot Per Inch)이다.

### 1.2 OMR과 OCR

![OMR과 OCR의 비교](images/04-omr-ocr.svg)

- **OMR**(Optical Mark Reader): 빛의 반사 여부로 **표시가 있는지** 판독한다. 답안지 채점에 쓴다.
- **OCR**(Optical Character Reader): 문서를 촬영하여 **문자를 인식**한다.

---

## 2. 출력장치

![주요 출력장치 표](images/05-output-devices.svg)

### 2.1 모니터

![CRT 모니터의 구조](images/06-crt.svg)

![쉐도우 마스크의 종류](images/07-crt-masks.svg)

![LCD의 층 구조](images/08-lcd-structure.svg)

![액정의 빛 차단 원리](images/09-lcd-shutter.svg)

![백라이트의 종류](images/10-backlight.svg)

![화소와 부화소 배열](images/12-subpixel.svg)

![OLED와 TFT-LCD의 구조 비교](images/11-oled-vs-lcd.svg)

| 종류 | 원리 |
|---|---|
| **CRT** (Cathode Ray Tube) | 전자총이 쏜 전자빔으로 형광체를 빛나게 한다. 쉐도우 마스크가 빔이 정해진 색의 형광체에 닿게 한다. |
| **LCD** (Liquid Crystal Display) | 액정으로 **백라이트**의 빛을 통과시키거나 막는다. |
| LED | 백라이트에 LED를 쓴 LCD이다. Edge 방식과 Direct 방식이 있다. |
| **OLED** (Organic Light Emitting Diode) | 화소가 **스스로 빛난다**. 백라이트가 필요 없다. |

![벡터와 래스터 디스플레이](images/13-vector-raster.svg)

| | 벡터 디스플레이 | 래스터 디스플레이 |
|---|---|---|
| 그리는 방법 | 선을 따라 직접 그린다 | 화소를 위에서부터 줄 단위로 채운다 |
| 저장 | 디스플레이 리스트 | **프레임 버퍼** |

### 2.2 프린터

![프린터의 분류](images/14-printer-classification.svg)

![도트 프린터의 인쇄 원리](images/15-dot-matrix.svg)

![잉크젯 헤드의 분사 방식](images/16-inkjet-head.svg)

![CMYK 망점과 OLED 잉크젯 프린팅](images/17-cmyk-halftone.svg)

![레이저 프린터의 인쇄 과정](images/18-laser-printer-process.svg)

![레이저의 주사와 이미지 버퍼](images/19-laser-scanning.svg)

![열전사와 감열 프린터](images/20-thermal-printer.svg)

![3D 프린터의 적층 원리와 방식](images/21-3d-printer.svg)

| 분류 | 종류 | 원리 |
|---|---|---|
| 충격식 | 도트 프린터 | 핀이 리본을 때려 찍는다 |
| 비충격식 | 잉크젯 | 잉크 방울을 분사한다 |
| | 레이저 | 정전기로 토너를 붙이고 열로 정착시킨다 |
| | 열전사 | 열로 리본의 잉크를 녹여 옮긴다 |
| 3D 프린터 | FDM, SLA, SLM, DLP | 재료를 한 층씩 쌓는다 |

---

## 3. 통신과 변환 장치

![사운드카드의 ADC와 DAC](images/22-sound-card-adc-dac.svg)

![모뎀의 변조와 복조](images/23-modem.svg)

![NIC와 근거리 통신망](images/24-nic-lan.svg)

| 장치 | 역할 |
|---|---|
| 사운드카드 | **ADC**: 마이크의 아날로그 → 디지털, **DAC**: 디지털 → 스피커의 아날로그 |
| 모뎀 (Modem) | 디지털 신호를 전화망의 아날로그 신호로 변환한다(변조). 반대 과정은 복조이다. |
| NIC (Network Interface Card) | 컴퓨터를 근거리 통신망(LAN)에 연결한다. |

---

## 4. 인터페이스와 버스 구조

![연결 방식과 인터페이스 종류](images/25-interface-types.svg)

![메인보드 후면 패널의 포트](images/26-back-panel.svg)

![직렬 전송과 병렬 전송](images/27-serial-parallel.svg)

![그래픽 카드 확장 슬롯의 변화](images/28-graphics-slots.svg)

**인터페이스**는 컴퓨터와 외부 장치가 데이터와 제어 신호를 주고받는 표준화된 방법이다.

![그래픽 시스템의 버스 구조](images/29-io-bus-gpu.svg)

![노스브릿지와 사우스브릿지](images/30-northbridge-southbridge.svg)

- **노스브릿지**(Northbridge): CPU, 메모리, 그래픽 카드 등 **고속** 장치를 연결한다. 최근에는 CPU에 통합된다.
- **사우스브릿지**(Southbridge): 저장장치, USB, 오디오 등 **저속** 장치를 연결한다.

---

## 5. 입출력 모듈 ★

![입출력 모듈의 위치](images/31-io-module-position.svg)

![입출력 모듈의 필요성과 기능](images/32-io-module-functions.svg)

입출력장치를 시스템 버스에 직접 연결하지 않는 이유는 다음과 같다.

- CPU와 주기억장치에 비해 **속도가 매우 느리다**.
- 장치마다 데이터의 종류, 길이, 속도, 형식이 **다르다**.

입출력 모듈은 이 차이를 중간에서 조정한다. 입출력 인터페이스, 입출력 제어기, 장치 제어기라고도 한다.

**기능 4가지**: ① CPU · 주기억장치와의 통신 지원, ② **데이터 버퍼링**, ③ **오류 검출**, ④ 장치의 상태 감시와 제어

![입출력 모듈의 내부 구조](images/33-io-module-structure.svg)

| 구성 | 역할 |
|---|---|
| 데이터 레지스터 | 데이터를 임시로 저장한다(버퍼링). |
| 상태/제어 레지스터 | 장치의 상태(BUSY / READY)와 오류 정보를 저장한다. |

---

## 6. 입출력장치의 주소 지정 ★

![시스템 버스와 CPU, 메모리, 입출력 모듈](images/34-system-bus-io-module.svg)

![두 주소 지정 방식의 주소 공간](images/35-io-address-space.svg)

![입출력 주소 지정 방식의 비교표](images/36-io-addressing-comparison.svg)

| | 메모리 사상 입출력 (Memory-mapped I/O) | 분리형 입출력 (Isolated, Port-mapped I/O) |
|---|---|---|
| 주소 공간 | 주기억장치와 **공유**한다 | **별도**의 주소 공간을 쓴다 |
| 명령어 | 일반 메모리 명령어(LOAD, STORE) | **전용 명령어**(IN, OUT) |
| 장점 | CPU의 명령어 종류가 적다 | 주기억장치의 주소 공간을 모두 쓴다 |
| 단점 | 주기억장치의 주소 공간이 줄어든다 | CPU 설계와 프로그래밍이 복잡하다 |

---

## 7. 입출력장치의 통신 방식 ★

![입출력장치 통신 방법의 분류](images/37-io-communication-types.svg)

![입출력 방식의 비교표](images/44-io-methods-comparison.svg)

### 7.1 프로그램 입출력 (Programmed I/O)

![프로그램 입출력의 절차](images/38-programmed-io.svg)

![세 방식의 CPU 시간 비교](images/43-cpu-time-comparison.svg)

CPU가 장치의 상태를 **반복해서 확인**(Polling)한다. 모듈이 완료를 알려 주지 않으므로 CPU가 기다리며 시간을 낭비한다.

### 7.2 인터럽트 구동 입출력 (Interrupt-driven I/O)

![인터럽트 구동 입출력의 절차](images/39-interrupt-io.svg)

CPU는 명령을 내린 뒤 **다른 일을 하고**, 입출력 모듈이 준비되면 **인터럽트**로 알린다. 데이터 전송은 여전히 CPU가 담당한다.

### 7.3 DMA (Direct Memory Access)

![DMA 제어기의 구조](images/40-dma-controller.svg)

![DMA 입출력의 진행 순서](images/41-dma-sequence.svg)

**DMA 제어기**가 CPU를 대신하여 장치와 주기억장치 사이의 전송을 맡는다. CPU는 **전송의 시작과 끝에만** 관여한다.

CPU가 DMA 제어기에 알려 주는 정보는 ① 읽기 / 쓰기, ② 장치 주소, ③ 데이터를 저장할 메모리의 시작 주소, ④ 전송할 데이터의 양이다.

![DMA의 연결 방식](images/42-dma-configurations.svg)

| 연결 방식 | 특징 |
|---|---|
| 단일 버스 분리식 | DMA와 입출력 모듈이 같은 시스템 버스에 따로 연결된다. 한 워드에 버스를 두 번 쓴다. |
| 단일 버스 통합형 | DMA 아래에 입출력 모듈을 연결한다. 버스를 한 번만 쓴다. |
| 입출력 버스 | 입출력 전용 버스를 따로 둔다. 확장하기 쉽다. |

### 7.4 비교

| | 프로그램 입출력 | 인터럽트 구동 | DMA |
|---|---|---|---|
| 제어 주체 | CPU | CPU | **DMA 제어기** |
| 완료 확인 | CPU가 폴링 | 모듈이 인터럽트 | DMA가 인터럽트 |
| 데이터 경로 | 모듈 → **CPU** → 메모리 | 모듈 → **CPU** → 메모리 | 모듈 → **DMA** → 메모리 |
| CPU의 부담 | 가장 크다 | 중간 | 가장 작다 |

> ⚡ "누가 완료를 확인하는가"와 "데이터가 CPU를 거치는가"의 두 질문으로 구분한다.

I/O 프로세서는 DMA의 기능을 확장하여 입출력 명령을 스스로 실행하는 장치이다.

> 📑 교안 끝의 시험문제와 답은 [시험문제](exam-questions.md)에 있다.

---

[🏠 컴퓨터구조](../README.md) · [◀ 12주차](../week12-secondary-storage-2/README.md) · **13주차** · 📑 [디스크 문제](practice.md) · [시험문제](exam-questions.md) · [14주차 ▶](../week14-cpu-instructions/README.md)
