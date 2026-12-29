# 운영체제 및 실시간 프로세스 정보 모니터 (운영체제 과제 #2)

컴퓨터의 운영체제·메모리·디스크 정보와 실행 중인 실시간 프로세스 정보를 GUI(`tkinter`) 창으로 출력하는 프로그램이다.
Python 3.8 이상에서 동작하며 `psutil` 라이브러리를 사용한다.

## 폴더 구성

```
hw02-os-process-info/
├─ main.py                        ★ 실행 파일 (GUI 애플리케이션 및 이벤트 처리)
├─ process_manager.py             ★ 백그라운드 스레드 기반 실시간 프로세스 정보 수집
├─ system_info.py                 OS, CPU 모델명, 메모리, 디스크 정보 조회 및 단위 변환
├─ requirements.txt               필요 패키지 목록 (psutil)
├─ test_system_monitor.py         단위 변환, 정보 조회, 수집 스레드, GUI 동작 검증 테스트
├─ run.bat                        더블클릭: GUI 실행
├─ 과제2_학번_홍길동.hwp       과제 보고서 원본 (한글)
└─ 과제2_학번_홍길동.pdf       과제 보고서 원본 (PDF)
```

## 실행 방법

```
pip install -r requirements.txt
python main.py                              # GUI 실행
python -m unittest test_system_monitor -v   # 검증 테스트
```

- 더블클릭 실행: `run.bat`
- PyCharm: `main.py` 실행.

## 구현 기능

| 구분 | 항목 | 출력 정보 |
|---|---|---|
| 운영체제 정보 | 기본 + 추가 | 운영체제 이름, 버전 정보, 컴퓨터 이름, CPU 아키텍처, CPU 모델명(프로세서) |
| 메모리 정보 | 기본 + 추가 | 전체 용량, 사용 중 메모리 크기, 남은 메모리 크기, 메모리 사용률(%) |
| 디스크 정보 | 기본 + 추가 | 파티션별 전체 용량, 사용 중 용량, 남은 용량, 디스크 사용률(%) |
| 실시간 프로세스 정보 | 기본 + 추가 | 프로세스 이름, PID, 부모 프로세스 ID(PPID), 상태, 생성 시간, 실행 시간, CPU 점유율(%), 메모리 사용량, 메모리 사용률(%) |
| 편의 기능 | 추가 | 즉시 새로고침, 표시 단위 변경(`Byte` / `MB` / `GB`), 자동 갱신 주기 변경(`0.1` ~ `60.0`초), 컬럼 헤더 클릭 정렬, 마지막 갱신 시간 표시 |

## GUI 구성 및 사용법

1. **상단 제어 바**
   - **[즉시 새로고침]**: 시스템 정보(OS·메모리·디스크)와 프로세스 목록을 즉시 다시 수집해 갱신한다.
   - **표시 단위 (`Byte` / `MB` / `GB`)**: 콤보박스로 단위를 바꾸면 메모리·디스크·프로세스 메모리 사용량이 즉시 변환된다.
   - **자동 갱신 주기 (`0.1` ~ `60.0`초) + [적용]**: 범위를 벗어난 값은 `0.1` ~ `60.0`초로 보정되며, 적용 즉시 새 주기로 한 번 갱신한 뒤 해당 주기로 반복한다.
   - 오른쪽에 현재 설정된 갱신 주기(`현재 주기: 1.0초`)를 표시한다.
2. **시스템 정보 영역**
   - **운영체제 정보**: OS, 릴리스, 버전, 컴퓨터 이름, CPU 아키텍처, 레지스트리 기반 실제 프로세서 모델명.
   - **메모리 정보 / 디스크 정보**: 좌우로 나란히 배치되어 선택한 단위로 용량과 사용률(%)을 표시한다.
3. **실시간 프로세스 정보 테이블**
   - `Treeview` + 가로/세로 스크롤바로 전체 프로세스를 출력한다.
   - 각 컬럼 헤더를 클릭하면 해당 컬럼 기준으로 오름차순 정렬한다 (`pid`, `ppid`, `cpu`, `memory`, `memory_percent`는 숫자 기준, 그 외는 문자열 기준).
   - 오른쪽 하단에 `마지막 프로세스 정보 갱신: YYYY-MM-DD HH:MM:SS`를 표시한다.

## 주요 구현 구조

- **비블로킹 수집 (`ProcessManager` + `queue.Queue`)**: 프로세스 목록 수집을 데몬 스레드에서 수행하고 결과를 `queue.Queue`에 넣으며, GUI는 `root.after(100, ...)`로 큐를 확인해 테이블을 갱신하므로 화면 멈춤이 없다.
- **즉시 응답 (`threading.Event`)**: `refresh_now()` 또는 `set_interval()` 호출 시 `refresh_event.set()`으로 대기 중인 수집 스레드를 바로 깨운다.
- **원본 Byte 캐시 (`self.current_processes`)**: 각 프로세스의 `memory`는 RSS Byte 원본으로 보관하므로 표시 단위 변경 시 프로세스를 재수집하지 않고 화면만 즉시 다시 포맷한다.
- **CPU 점유율 보정**: 초기 기준값 측정(`_initialize_cpu_measurement`) 후 논리 CPU 개수(`psutil.cpu_count(logical=True)`)로 나누고 `0.0 ~ 100.0%`로 제한한다. `PID 0` (System Idle Process)은 `0.0%`로 처리한다.
- **CPU 모델명 조회 (`get_cpu_name`)**: Windows 레지스트리(`HARDWARE\DESCRIPTION\System\CentralProcessor\0\ProcessorNameString`)에서 실제 프로세서 이름을 읽고, 실패 시 `platform.processor()`로 폴백한다.

## 검증 (`test_system_monitor.py`)

- `SystemInfoTests`: `format_bytes` 단위 변환(`Byte`, `MB`, `GB`, 잘못된 단위 폴백), `get_cpu_name`, `get_os_info`, `get_memory_info`, `get_disk_info` 검증
- `ProcessManagerTests`: `format_runtime` 시간 포맷(`00:00:00`, `1일 HH:MM:SS`), 현재 프로세스 포함 여부 및 필드 검증, 백그라운드 수집 스레드 시작·즉시 갱신·종료 수명주기 검증
- `GuiSmokeTests`: 초기 시스템 정보 라벨 표시, 프로세스 추가/수정/제거, 단위 변경 시 갱신 시각 유지, 갱신 주기 범위 보정/예외 입력 처리, 컬럼별 정렬(`pid`, `cpu`, `memory`, `name`) 검증

---

[🏠 운영체제](../../README.md) · 관련 노트: [2-1 컴퓨터 시스템과 운영체제](../../week02-os-introduction/2-1-computer-system-and-os.md) · [4-1 프로세스](../../week04-process-thread/4-1-process.md)
