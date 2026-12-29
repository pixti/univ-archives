import time
import threading
from datetime import datetime
import psutil


class ProcessManager:
    """
    실시간 프로세스 정보를 수집하는 클래스입니다.
    프로세스 정보 수집은 별도의 백그라운드 스레드에서 수행하여
    Tkinter GUI가 멈추지 않도록 합니다.
    """

    def __init__(self, result_queue, interval=1.0):
        self.result_queue = result_queue
        # 자동 갱신 주기
        self.interval = interval
        # 실행 여부
        self.running = False
        # 백그라운드 스레드
        self.thread = None
        # 즉시 갱신 요청을 깨우기 위한 Event
        self.refresh_event = threading.Event()
        # 논리 CPU 개수
        self.cpu_count = psutil.cpu_count(logical=True) or 1

    # ==========================================================
    # 시작
    # ==========================================================
    def start(self):
        if self.running:
            return
        self.running = True
        self.thread = threading.Thread(
            target=self._collect_loop,
            daemon=True
        )
        self.thread.start()

    # ==========================================================
    # 종료
    # ==========================================================
    def stop(self):
        self.running = False
        # 대기 중인 스레드를 즉시 깨움
        self.refresh_event.set()

    # ==========================================================
    # 갱신 주기 변경
    # ==========================================================
    def set_interval(self, interval):
        self.interval = interval
        # 기존 대기를 깨워 새로운 주기를 바로 적용
        self.refresh_event.set()

    # ==========================================================
    # 즉시 갱신
    # ==========================================================
    def refresh_now(self):
        self.refresh_event.set()

    # ==========================================================
    # 프로세스 수집 루프
    # ==========================================================
    def _collect_loop(self):
        # CPU 사용률의 첫 기준값 설정
        self._initialize_cpu_measurement()
        # 프로그램 시작 직후 바로 한 번 수집
        self._send_process_data()

        while self.running:
            # 설정된 시간 동안 대기
            # 시간이 지나면 자동 갱신되고,
            # refresh_now()가 호출되면 즉시 깨어납니다.
            self.refresh_event.wait(self.interval)

            # Event 초기화
            self.refresh_event.clear()

            if not self.running:
                break

            self._send_process_data()

    # ==========================================================
    # 프로세스 정보 전달
    # ==========================================================
    def _send_process_data(self):
        processes = self.get_processes()
        self.result_queue.put(processes)

    # ==========================================================
    # CPU 측정 초기화
    # ==========================================================
    def _initialize_cpu_measurement(self):
        for process in psutil.process_iter():
            try:
                process.cpu_percent(None)
            except (
                psutil.NoSuchProcess,
                psutil.AccessDenied,
                psutil.ZombieProcess
            ):
                continue

    # ==========================================================
    # 프로세스 정보 가져오기
    # ==========================================================
    def get_processes(self):
        result = []
        current_time = time.time()

        for process in psutil.process_iter():
            try:
                pid = process.pid

                # --------------------------------------------------
                # 프로세스 이름
                # --------------------------------------------------
                name = process.name()

                # --------------------------------------------------
                # 부모 프로세스 ID
                # --------------------------------------------------
                ppid = process.ppid()

                # --------------------------------------------------
                # 상태
                # --------------------------------------------------
                status = process.status()

                # --------------------------------------------------
                # 생성 시간
                # --------------------------------------------------
                create_timestamp = process.create_time()
                create_time = datetime.fromtimestamp(
                    create_timestamp
                ).strftime("%Y-%m-%d %H:%M:%S")

                # --------------------------------------------------
                # 실행 시간
                # --------------------------------------------------
                runtime_seconds = current_time - create_timestamp
                runtime = self.format_runtime(runtime_seconds)

                # --------------------------------------------------
                # CPU 사용률
                # --------------------------------------------------
                cpu_percent = process.cpu_percent(None)

                # PID 0 = System Idle Process
                # 일반 프로세스와 의미가 다르므로 별도로 처리합니다.
                if pid == 0:
                    cpu_percent = 0.0
                else:
                    # psutil의 CPU 사용률은 여러 논리 CPU의
                    # 사용량이 합산될 수 있으므로
                    # 논리 CPU 개수로 나눕니다.
                    cpu_percent = cpu_percent / self.cpu_count
                    # 0~100% 범위로 제한
                    cpu_percent = max(0.0, min(cpu_percent, 100.0))

                # --------------------------------------------------
                # 메모리
                # --------------------------------------------------
                memory_info = process.memory_info()
                # 실제 메모리 사용량은 RSS Byte 값으로 저장
                memory = memory_info.rss
                memory_percent = process.memory_percent()

                # --------------------------------------------------
                # 결과
                # --------------------------------------------------
                result.append({
                    "name": name,
                    "pid": pid,
                    "ppid": ppid,
                    "status": status,
                    "create_time": create_time,
                    "runtime": runtime,
                    "cpu": cpu_percent,
                    # 중요: 변환하지 않고 Byte 원본을 저장합니다.
                    "memory": memory,
                    "memory_percent": memory_percent
                })
            except (
                psutil.NoSuchProcess,
                psutil.AccessDenied,
                psutil.ZombieProcess,
                PermissionError,
                OSError
            ):
                continue
            except Exception:
                continue

        return result

    # ==========================================================
    # 실행 시간 변환
    # ==========================================================
    @staticmethod
    def format_runtime(seconds):
        seconds = max(0, int(seconds))

        days = seconds // 86400
        seconds %= 86400
        hours = seconds // 3600
        seconds %= 3600
        minutes = seconds // 60
        seconds %= 60

        if days > 0:
            return f"{days}일 {hours:02d}:{minutes:02d}:{seconds:02d}"

        return f"{hours:02d}:{minutes:02d}:{seconds:02d}"
