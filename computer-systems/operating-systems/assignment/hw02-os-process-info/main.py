import queue
import tkinter as tk
from datetime import datetime
from tkinter import ttk

from system_info import (
    get_os_info,
    get_memory_info,
    get_disk_info,
    format_bytes
)
from process_manager import ProcessManager


class SystemMonitorApp:
    def __init__(self, root):
        self.root = root
        self.root.title("시스템 모니터")
        self.root.geometry("1600x900")
        self.root.minsize(1100, 650)

        # ----------------------------------------------------------
        # 프로세스 데이터 Queue
        # ----------------------------------------------------------
        self.process_queue = queue.Queue()
        # PID → Treeview Item
        self.process_items = {}
        # 현재 프로세스 원본 데이터
        # 단위 변경 시 다시 수집하지 않고
        # 이 데이터를 이용해 화면만 갱신합니다.
        self.current_processes = []

        # ----------------------------------------------------------
        # GUI
        # ----------------------------------------------------------
        self.create_gui()

        # ----------------------------------------------------------
        # 시스템 정보 최초 표시
        # ----------------------------------------------------------
        self.update_system_info()

        # ----------------------------------------------------------
        # 프로세스 관리자
        # ----------------------------------------------------------
        self.process_manager = ProcessManager(
            self.process_queue,
            interval=1.0
        )
        self.process_manager.start()

        # ----------------------------------------------------------
        # Queue 확인
        # ----------------------------------------------------------
        self.check_process_queue()

        # ----------------------------------------------------------
        # 종료 이벤트
        # ----------------------------------------------------------
        self.root.protocol("WM_DELETE_WINDOW", self.on_close)

    # ==============================================================
    # GUI 생성
    # ==============================================================
    def create_gui(self):
        # ----------------------------------------------------------
        # 제목
        # ----------------------------------------------------------
        title = ttk.Label(
            self.root,
            text="운영체제 및 실시간 프로세스 정보",
            font=("맑은 고딕", 20, "bold")
        )
        title.pack(pady=(15, 5))

        # ----------------------------------------------------------
        # 갱신 / 단위 설정 영역
        # ----------------------------------------------------------
        control_frame = ttk.Frame(self.root)
        control_frame.pack(fill="x", padx=15, pady=(0, 5))

        # ----------------------------------------------------------
        # 즉시 갱신 버튼
        # ----------------------------------------------------------
        refresh_button = ttk.Button(
            control_frame,
            text="즉시 새로고침",
            command=self.refresh_now
        )
        refresh_button.pack(side="left")

        # ----------------------------------------------------------
        # 표시 단위
        # ----------------------------------------------------------
        ttk.Label(
            control_frame,
            text="  표시 단위:"
        ).pack(side="left")

        self.unit_var = tk.StringVar(value="GB")
        self.unit_combo = ttk.Combobox(
            control_frame,
            textvariable=self.unit_var,
            values=("Byte", "MB", "GB"),
            state="readonly",
            width=8
        )
        self.unit_combo.pack(side="left", padx=(5, 15))
        # 단위를 선택하면 즉시 화면에 적용
        self.unit_combo.bind("<<ComboboxSelected>>", self.change_unit)

        # ----------------------------------------------------------
        # 자동 갱신 주기
        # ----------------------------------------------------------
        ttk.Label(
            control_frame,
            text="자동 갱신 주기:"
        ).pack(side="left")

        self.interval_var = tk.StringVar(value="1")
        self.interval_spinbox = ttk.Spinbox(
            control_frame,
            from_=0.1,
            to=60.0,
            increment=0.1,
            width=6,
            textvariable=self.interval_var
        )
        self.interval_spinbox.pack(side="left", padx=(5, 3))

        ttk.Label(
            control_frame,
            text="초"
        ).pack(side="left")

        interval_button = ttk.Button(
            control_frame,
            text="적용",
            command=self.change_interval
        )
        interval_button.pack(side="left", padx=(5, 0))

        # ----------------------------------------------------------
        # 현재 갱신 주기 표시
        # ----------------------------------------------------------
        self.interval_status = ttk.Label(
            control_frame,
            text="현재 주기: 1.0초"
        )
        self.interval_status.pack(side="right")

        # ----------------------------------------------------------
        # 운영체제 정보
        # ----------------------------------------------------------
        os_frame = ttk.LabelFrame(
            self.root,
            text="운영체제 정보",
            padding=10
        )
        os_frame.pack(fill="x", padx=15, pady=5)

        self.os_label = ttk.Label(os_frame, text="")
        self.os_label.pack(anchor="w")

        # ----------------------------------------------------------
        # 메모리 + 디스크
        # ----------------------------------------------------------
        resource_frame = ttk.Frame(self.root)
        resource_frame.pack(fill="x", padx=15, pady=5)

        # ----------------------------------------------------------
        # 메모리
        # ----------------------------------------------------------
        memory_frame = ttk.LabelFrame(
            resource_frame,
            text="메모리 정보",
            padding=10
        )
        memory_frame.pack(side="left", fill="both", expand=True, padx=(0, 5))

        self.memory_label = ttk.Label(memory_frame, text="")
        self.memory_label.pack(anchor="w")

        # ----------------------------------------------------------
        # 디스크
        # ----------------------------------------------------------
        disk_frame = ttk.LabelFrame(
            resource_frame,
            text="디스크 정보",
            padding=10
        )
        disk_frame.pack(side="left", fill="both", expand=True, padx=(5, 0))

        self.disk_label = ttk.Label(disk_frame, text="", justify="left")
        self.disk_label.pack(anchor="w")

        # ----------------------------------------------------------
        # 프로세스 영역
        # ----------------------------------------------------------
        process_frame = ttk.LabelFrame(
            self.root,
            text="실시간 프로세스 정보",
            padding=5
        )
        process_frame.pack(fill="both", expand=True, padx=15, pady=5)

        columns = (
            "name",
            "pid",
            "ppid",
            "status",
            "create_time",
            "runtime",
            "cpu",
            "memory",
            "memory_percent"
        )
        self.tree = ttk.Treeview(
            process_frame,
            columns=columns,
            show="headings"
        )

        # ----------------------------------------------------------
        # 제목
        # ----------------------------------------------------------
        headings = {
            "name": "프로세스 이름",
            "pid": "프로세스 ID (PID)",
            "ppid": "부모 프로세스 ID (PPID)",
            "status": "상태",
            "create_time": "생성 시간",
            "runtime": "실행 시간",
            "cpu": "CPU 점유율",
            "memory": "메모리 사용량",
            "memory_percent": "메모리 사용률"
        }
        for column in columns:
            self.tree.heading(
                column,
                text=headings[column],
                command=lambda c=column: self.sort_processes(c)
            )

        # ----------------------------------------------------------
        # 컬럼 크기
        # ----------------------------------------------------------
        self.tree.column("name", width=180, anchor="center")
        self.tree.column("pid", width=130, anchor="center")
        self.tree.column("ppid", width=170, anchor="center")
        self.tree.column("status", width=100, anchor="center")
        self.tree.column("create_time", width=170, anchor="center")
        self.tree.column("runtime", width=130, anchor="center")
        self.tree.column("cpu", width=120, anchor="center")
        self.tree.column("memory", width=180, anchor="center")
        self.tree.column("memory_percent", width=130, anchor="center")

        # ----------------------------------------------------------
        # 스크롤바
        # ----------------------------------------------------------
        vertical_scrollbar = ttk.Scrollbar(
            process_frame,
            orient="vertical",
            command=self.tree.yview
        )
        horizontal_scrollbar = ttk.Scrollbar(
            process_frame,
            orient="horizontal",
            command=self.tree.xview
        )
        self.tree.configure(
            yscrollcommand=vertical_scrollbar.set,
            xscrollcommand=horizontal_scrollbar.set
        )

        self.tree.grid(row=0, column=0, sticky="nsew")
        vertical_scrollbar.grid(row=0, column=1, sticky="ns")
        horizontal_scrollbar.grid(row=1, column=0, sticky="ew")

        process_frame.rowconfigure(0, weight=1)
        process_frame.columnconfigure(0, weight=1)

        # ----------------------------------------------------------
        # 마지막 갱신 시간
        # ----------------------------------------------------------
        self.last_update_label = ttk.Label(self.root, text="")
        self.last_update_label.pack(anchor="e", padx=20, pady=(0, 8))

    # ==============================================================
    # 시스템 정보 갱신
    # ==============================================================
    def update_system_info(self):
        # ----------------------------------------------------------
        # 운영체제
        # ----------------------------------------------------------
        os_info = get_os_info()
        self.os_label.config(
            text=(
                f"운영체제: {os_info['os']} "
                f"{os_info['release']}    "
                f"버전: {os_info['version']}    "
                f"컴퓨터 이름: {os_info['computer']}    "
                f"CPU 아키텍처: {os_info['architecture']}    "
                f"프로세서: {os_info['processor']}"
            )
        )

        # ----------------------------------------------------------
        # 메모리
        # ----------------------------------------------------------
        memory = get_memory_info()
        unit = self.unit_var.get()
        self.memory_label.config(
            text=(
                f"전체 용량: "
                f"{format_bytes(memory['total'], unit)}    "
                f"사용 중: "
                f"{format_bytes(memory['used'], unit)}    "
                f"남은 용량: "
                f"{format_bytes(memory['available'], unit)}    "
                f"사용률: "
                f"{memory['percent']:.2f}%"
            )
        )

        # ----------------------------------------------------------
        # 디스크
        # ----------------------------------------------------------
        disks = get_disk_info()
        disk_text = ""
        for disk in disks:
            disk_text += (
                f"{disk['device']} "
                f"전체: {format_bytes(disk['total'], unit)} | "
                f"사용: {format_bytes(disk['used'], unit)} | "
                f"남음: {format_bytes(disk['free'], unit)} | "
                f"사용률: {disk['percent']:.2f}%\n"
            )
        self.disk_label.config(text=disk_text.rstrip())

    # ==============================================================
    # 단위 변경
    # ==============================================================
    def change_unit(self, event=None):
        # 시스템 정보는 선택한 단위로 다시 표시
        self.update_system_info()
        # 프로세스는 다시 수집하지 않고
        # 이미 가지고 있는 데이터를 이용하여
        # 표시 단위만 변경합니다.
        if self.current_processes:
            self.update_process_table(
                self.current_processes,
                update_time=False
            )

    # ==============================================================
    # 즉시 새로고침
    # ==============================================================
    def refresh_now(self):
        # CPU / 메모리 / 디스크 등의 시스템 정보 즉시 갱신
        self.update_system_info()
        # 프로세스 정보 즉시 갱신
        self.process_manager.refresh_now()

    # ==============================================================
    # 갱신 주기 변경
    # ==============================================================
    def change_interval(self):
        try:
            interval = float(self.interval_var.get())
        except ValueError:
            self.interval_var.set("1")
            return

        # 너무 짧은 값 방지
        if interval < 0.1:
            interval = 0.1
        # 최대 60초
        if interval > 60:
            interval = 60.0

        self.interval_var.set(str(interval))
        self.process_manager.set_interval(interval)
        self.interval_status.config(text=f"현재 주기: {interval:.1f}초")
        # 설정 변경 즉시 한 번 갱신
        self.process_manager.refresh_now()

    # ==============================================================
    # Queue 확인
    # ==============================================================
    def check_process_queue(self):
        try:
            while True:
                processes = self.process_queue.get_nowait()
                self.update_process_table(processes)
        except queue.Empty:
            pass

        # GUI Queue 확인은 100ms마다 수행
        self.root.after(100, self.check_process_queue)

    # ==============================================================
    # 프로세스 테이블 갱신
    # ==============================================================
    def update_process_table(self, processes, update_time=True):
        # 현재 프로세스 원본 데이터를 저장
        # 단위 변경 시 이 데이터를 다시 사용합니다.
        self.current_processes = processes
        current_pids = set()
        unit = self.unit_var.get()

        # ----------------------------------------------------------
        # 프로세스 추가 / 수정
        # ----------------------------------------------------------
        for process in processes:
            pid = process["pid"]
            current_pids.add(pid)

            values = (
                process["name"],
                process["pid"],
                process["ppid"],
                process["status"],
                process["create_time"],
                process["runtime"],
                f"{process['cpu']:.2f}%",
                format_bytes(process["memory"], unit),
                f"{process['memory_percent']:.2f}%"
            )

            # 기존 프로세스
            if pid in self.process_items:
                item_id = self.process_items[pid]
                self.tree.item(item_id, values=values)
            # 새 프로세스
            else:
                item_id = self.tree.insert("", "end", values=values)
                self.process_items[pid] = item_id

        # ----------------------------------------------------------
        # 종료된 프로세스 제거
        # ----------------------------------------------------------
        existing_pids = set(self.process_items.keys())
        removed_pids = existing_pids - current_pids
        for pid in removed_pids:
            item_id = self.process_items[pid]
            try:
                self.tree.delete(item_id)
            except tk.TclError:
                pass
            del self.process_items[pid]

        # ----------------------------------------------------------
        # 마지막 갱신 시간
        # ----------------------------------------------------------
        if update_time:
            now = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
            self.last_update_label.config(
                text=f"마지막 프로세스 정보 갱신: {now}"
            )

    # ==============================================================
    # 정렬
    # ==============================================================
    def sort_processes(self, column):
        rows = []
        for item_id in self.tree.get_children():
            values = self.tree.item(item_id, "values")
            rows.append((item_id, values))

        column_index = {
            "name": 0,
            "pid": 1,
            "ppid": 2,
            "status": 3,
            "create_time": 4,
            "runtime": 5,
            "cpu": 6,
            "memory": 7,
            "memory_percent": 8
        }
        index = column_index[column]

        # ----------------------------------------------------------
        # 숫자 컬럼
        # ----------------------------------------------------------
        if column in ("pid", "ppid", "cpu", "memory_percent"):
            def numeric_key(row):
                value = row[1][index]
                value = (
                    str(value)
                    .replace("%", "")
                    .replace(",", "")
                    .strip()
                )
                try:
                    return float(value)
                except ValueError:
                    return 0

            rows.sort(key=numeric_key)
        elif column == "memory":
            # 메모리는 현재 표시 단위를 기준으로 숫자 부분을 추출합니다.
            def memory_key(row):
                value = str(row[1][index])
                value = (
                    value
                    .replace("Byte", "")
                    .replace("MB", "")
                    .replace("GB", "")
                    .replace(",", "")
                    .strip()
                )
                try:
                    return float(value)
                except ValueError:
                    return 0

            rows.sort(key=memory_key)
        else:
            rows.sort(key=lambda row: str(row[1][index]).lower())

        # ----------------------------------------------------------
        # 정렬 적용
        # ----------------------------------------------------------
        for position, (item_id, _) in enumerate(rows):
            self.tree.move(item_id, "", position)

    # ==============================================================
    # 종료
    # ==============================================================
    def on_close(self):
        self.process_manager.stop()
        self.root.destroy()


# ==============================================================
# 프로그램 실행
# ==============================================================
if __name__ == "__main__":
    root = tk.Tk()
    app = SystemMonitorApp(root)
    root.mainloop()
