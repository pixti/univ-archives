# CPU 스케쥴링 알고리즘 시뮬레이터 (운영체제 과제 #3)

FCFS / SJF / HRN / RR / SRT 스케쥴링을 수행하고 간트차트, 프로세스별 대기시간·반환시간,
평균 대기시간·평균 반환시간을 출력한다. GUI(Swing)와 콘솔 모드를 모두 지원한다.

## 폴더 구성

```
hw03-cpu-scheduling/
├─ Input.txt              ← 검사용 입력 파일을 여기에 덮어쓰기 (프로그램이 이 파일을 읽음)
├─ run.bat                ← 더블클릭: 컴파일 후 GUI 실행
├─ run-console.bat        ← 더블클릭: 컴파일 후 콘솔 모드 실행 (과제 실행예제와 동일한 입출력)
└─ src/scheduler/
    ├─ Main.java           진입점 (기본 GUI, --cli 옵션 시 콘솔)
    ├─ Algorithm.java      알고리즘 목록
    ├─ Scheduler.java      ★ 5개 스케쥴링 알고리즘 구현
    ├─ InputLoader.java    Input.txt 읽기/검증 (최대 5개)
    ├─ ResultFormatter.java 과제 출력 형식 텍스트 생성
    ├─ ConsoleApp.java     콘솔 모드
    ├─ model/              Process, GanttSegment, ProcessResult, ScheduleResult
    └─ gui/                MainFrame(메인 화면), GanttChartPanel(간트차트 그리기), ColorIcon
```

## 실행 방법

- **IntelliJ**: `src/scheduler/Main.java` 실행. 작업 디렉토리가 프로젝트 폴더이므로 루트의 `Input.txt`를 읽는다.
  콘솔 모드는 Run Configuration의 Program arguments에 `--cli` 입력.
- **run.bat / run-console.bat**: JDK 17 이상 필요 (`javac`, `java`가 PATH에 있어야 함).
- 명령줄: `java -cp out\run scheduler.Main [--cli] [입력파일경로]`

## 입력 파일 형식

```
P1, 0, 30
P2, 3, 18
P3, 6, 9
```
이름, 도착시간, 작업시간을 컴마로 구분. 빈 줄은 무시. 프로세스는 1~5개.
형식 오류·중복 이름·5개 초과 시 오류 메시지를 표시한다.

## GUI 사용법

1. 시작 시 `Input.txt`를 자동으로 읽어 왼쪽 표에 표시. 파일을 바꾼 뒤에는 **[Reload Input.txt (불러오기)]**.
2. 알고리즘 선택 → RR이면 **Time Quantum** 입력 → **[Run (실행)]** (Enter 키로도 실행)
3. Result 탭: 그래픽 간트차트(마우스를 올리면 구간 정보), 결과 표, Logs(과제 출력 형식 텍스트)
4. **[Compare All (전체 알고리즘 비교)]**: 5개 알고리즘의 평균 대기/반환시간과 간트차트를 한 번에 비교
5. **[Random (랜덤 생성)]**: 프로세스 1~5개(도착 0~20, 작업 1~30)를 무작위로 만들어 화면에만 불러옴.
   `Input.txt`는 바뀌지 않으며, **[Reload Input.txt]**로 원래 입력으로 돌아감
6. GUI의 평균은 소수와 분수(합계/개수)를 함께 표기 (예: `23.667 (= 71/3)`)

## 구현 규칙

- 대기시간 = 반환시간 − 작업시간, 반환시간 = 종료시각 − 도착시각
- Job 큐 삽입 순서 = 도착시간 순 (같으면 파일에 적힌 순서). 우선순위가 같으면 먼저 삽입된 프로세스 우선
- SJF, HRN: 비선점. HRN 응답비율 = (대기시간 + 작업시간) / 작업시간
- SRT: 남은 시간이 **더 짧은** 프로세스가 도착하면 선점 (같으면 선점하지 않음). 선점된 프로세스는 준비 큐 뒤로
- RR: 같은 시각에 타임아웃과 신규도착이 겹치면 신규도착 프로세스를 먼저 준비 큐에 넣음
- 문맥교환시간 0. 중간에 실행할 프로세스가 없으면 간트차트에 `Idle` 구간 표시
- 평균은 소수점 셋째 자리에서 반올림 (예: 23.667)

---

[🏠 운영체제](../../README.md) · 관련 노트: [5-2 스케줄링 알고리즘](../../week05-process-scheduling/5-2-scheduling-algorithms.md) · [5-3 스케줄링 예제 풀이](../../week05-process-scheduling/5-3-scheduling-exercises.md)
