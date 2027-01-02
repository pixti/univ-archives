[🏠 컴퓨터구조](../../README.md) · [◀ 캐시 시뮬레이터](../hw-cache-simulator/README.md)

---

# 과제: 컴퓨터 하드웨어 정보 출력 (MyHardwareInfo)

> **요구사항**: 자신의 컴퓨터의 하드웨어 정보를 출력하고, 사용률을 1초마다 갱신한다. 메뉴 방식은 5점, GUI 방식은 7점이다.  
> **관련 주차**: [7주차 중앙처리장치](../../week07-cpu/README.md), [9주차 주기억장치](../../week09-main-memory/README.md), [11주차 보조기억장치](../../week11-secondary-storage-1/README.md)

---

## 1. 출력 항목

| 장치 | 고정 정보 | 1초마다 갱신하는 정보 |
|---|---|---|
| CPU | 모델, 물리 · 논리 코어의 수, 속도, 캐시 | 사용률 |
| 메모리 | 전체 용량 | 사용량, 사용률 |
| 디스크 | 드라이브별 용량 | 읽은 바이트, 쓴 바이트 |
| 네트워크 | 어댑터, 주소 | 송수신 바이트와 패킷의 수 |
| GPU | 모델 | — |

용량은 1,024를 기준으로 Byte, MB, GB로 바꾸어 표시한다. 패킷은 개수이므로 단위를 바꾸지 않는다.

## 2. 구성

```mermaid
flowchart LR
    M["main.py"] --> W["gui/main_window.py<br/>화면"]
    W --> S["gui/scheduler.py<br/>1초 주기 갱신"]
    W --> C["gui/components<br/>장치별 위젯"]
    C --> G["core/managers<br/>장치별 정보 수집"]
    G --> Q["core/wmi_query.py<br/>WMI 조회"]
    G --> P["psutil"]
    C --> U["utils<br/>단위 변환, 화면 도우미"]
```

정보를 모으는 `core`와 화면을 그리는 `gui`를 분리하였다. 모델명과 캐시처럼 바뀌지 않는 값은 WMI로 한 번만 읽고, 사용률은 `psutil`로 주기적으로 읽는다.

## 3. 실행

Windows에서 실행한다.

```powershell
python -m venv .venv
.venv\Scripts\pip install -r requirements.txt
.\run.bat
```

> 💡 **참고**: 보관된 원본에는 `core`와 `utils` 폴더가 빠져 있어 실행되지 않았다. 화면 코드가 호출하는 방식에 맞추어 두 폴더를 다시 작성하였으며, Windows 11에서 모든 패널에 값이 표시되는 것을 확인하였다. 네트워크 패킷의 수가 바이트 단위로 표시되던 오류도 함께 고쳤다.

---

[🏠 컴퓨터구조](../../README.md) · [◀ 캐시 시뮬레이터](../hw-cache-simulator/README.md)
