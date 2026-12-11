"""
GUI (tkinter) - 디스크 스케줄링 알고리즘 시뮬레이터

화면 구성
    - 입력          : 트랙 개수, 헤드 위치, 이동 방향, 요청 순서 (시작 시 Input.txt 자동 읽기)
    - 알고리즘 선택 : 1. FCFS ~ 6. C-LOOK, 7. Exit / SSTF 동일 거리 처리 정책
    - 결과 요약     : 총 헤드 이동 거리, 이동 거리 식
    - 탭
        차트             : 헤드 이동 그래프 (가로 = 트랙 번호, 세로 = 이동 순서) + 한 단계씩 진행 + 단계 설명
        출력 (과제 형식) : 과제 출력예제와 같은 텍스트
        상세 과정        : 이동마다 그 트랙을 선택한 이유
        전체 비교        : 6개 알고리즘의 총 이동 거리와 처리 순서
"""

import os
import tkinter as tk
from tkinter import ttk, filedialog, messagebox, font as tkfont

from algorithms import (ALGORITHMS, ALGORITHM_DESCRIPTIONS, ALGORITHM_TITLES, DIRECTION_NAMES, LEFT, RIGHT,
                        TIE_FIRST_COME, TIE_LOWER_TRACK, schedule)
from formatter import format_chart, format_detail_log, format_disk_info, format_formula, move_tag
from input_loader import (INPUT_FILE_NAME, PROGRAM_DIR, InputError, default_input_path, load_input,
                          random_input, save_input)

# ---- 색상 ----
SURFACE = "#fcfcfb"         # 차트 배경
GRID = "#e6e5e1"            # 눈금선 (배경보다 한 단계 진한 회색)
AXIS = "#b9b8b3"
INK = "#0b0b0b"             # 주 텍스트
INK_2 = "#52514e"           # 보조 텍스트
INK_3 = "#8a8984"           # 흐린 텍스트
SERIES = "#2a78d6"          # 헤드 이동 경로
SERIES_WASH = "#e3eefb"     # 요청 트랙 표시 배경
CURRENT = "#eb6834"         # 현재 단계 강조
FUTURE = "#d9d8d4"          # 아직 진행하지 않은 경로
T_OK = "#1f5fae"
T_ERR = "#c62828"
BTN_SELECTED = "#4472c4"

UI_FONT = ("Malgun Gothic", 10)
UI_BOLD = ("Malgun Gothic", 10, "bold")
MONO = ("Consolas", 11)
AUTOPLAY_MS = 700


class DiskSchedulingApp(tk.Tk):

    def __init__(self, input_path=None):
        super().__init__()
        self.title("디스크 스케줄링 알고리즘 시뮬레이터 - 운영체제 과제 #5")
        sw, sh = self.winfo_screenwidth(), self.winfo_screenheight()
        w, h = min(1400, int(sw * 0.92)), min(920, int(sh * 0.9))
        self.geometry(f"{w}x{h}+{(sw - w) // 2}+{max(0, (sh - h) // 3)}")
        self.minsize(960, 640)

        self.input_path = input_path or default_input_path()
        self.disk = None
        self.result = None
        self.results = {}
        self.current = 0                # 차트에서 보고 있는 이동 단계 (0 = 시작 위치)
        self.autoplay_job = None
        self.input_mtime = None
        self.row_geom = None            # 차트의 (첫 행 y, 행 높이)
        self.points = []                # 차트 점 (x, y, 단계)
        self.tie_var = tk.StringVar(value=TIE_FIRST_COME)

        self.f_axis = tkfont.Font(family="Consolas", size=9)
        self.f_label = tkfont.Font(family="Consolas", size=10, weight="bold")
        self.f_small = tkfont.Font(family="Malgun Gothic", size=9)
        self.f_row = tkfont.Font(family="Malgun Gothic", size=9, weight="bold")

        self._build_style()
        self._build_input_panel()
        self._build_menu_panel()
        self._build_summary()
        self._build_tabs()
        self._build_statusbar()
        self._bind_keys()

        self.load_input(show_error=True)            # 프로그램 시작 시 Input.txt 자동 읽기
        self.after(1000, self._watch_input_file)
        self.protocol("WM_DELETE_WINDOW", lambda: self.exit_program(confirm=False))

    # ================================================================== UI 구성
    def _build_style(self):
        style = ttk.Style(self)
        style.configure(".", font=UI_FONT)
        style.configure("TLabelframe.Label", font=UI_BOLD)
        style.configure("TNotebook.Tab", font=UI_FONT, padding=(12, 4))
        row_h = tkfont.Font(family=UI_FONT[0], size=UI_FONT[1]).metrics("linespace") + 10
        style.configure("Treeview", font=UI_FONT, rowheight=row_h)
        style.configure("Treeview.Heading", font=UI_BOLD)

    def _build_input_panel(self):
        box = ttk.LabelFrame(self, text=" 입력 ", padding=(10, 6))
        box.pack(fill="x", padx=10, pady=(8, 4))
        self.lbl_info = ttk.Label(box, font=UI_BOLD, text="입력 없음")
        self.lbl_info.grid(row=0, column=0, sticky="w")
        self.lbl_requests = ttk.Label(box, font=("Consolas", 11))
        self.lbl_requests.grid(row=1, column=0, sticky="w", pady=(2, 0))
        self.lbl_source = ttk.Label(box, foreground="#666")
        self.lbl_source.grid(row=2, column=0, sticky="w", pady=(2, 0))

        btns = ttk.Frame(box)
        btns.grid(row=0, column=1, rowspan=3, sticky="e")
        for col, (text, cmd) in enumerate((("파일 불러오기...", self.choose_input_file),
                                           ("다시 읽기", lambda: self.load_input(True)),
                                           ("메모장으로 열기", self._open_input_file))):
            ttk.Button(btns, text=text, command=cmd).grid(row=0, column=col, padx=3, pady=2, sticky="ew")
        ttk.Button(btns, text="랜덤 입력 생성...", command=self.open_random_dialog).grid(row=1, column=0, padx=3, pady=2, sticky="ew")
        ttk.Button(btns, text="파일로 저장...", command=self.save_input_file).grid(row=1, column=1, padx=3, pady=2, sticky="ew")
        box.columnconfigure(0, weight=1)
        # 요청이 많으면 버튼 영역을 침범하지 않도록 줄바꿈
        box.bind("<Configure>", lambda e: self.lbl_requests.configure(
            wraplength=max(300, e.width - btns.winfo_reqwidth() - 40)))

    def _build_menu_panel(self):
        box = ttk.LabelFrame(self, text=" Select Scheduling Algorithm ", padding=(10, 6))
        box.pack(fill="x", padx=10, pady=4)
        top = ttk.Frame(box)
        top.pack(fill="x")
        self.alg_buttons = {}
        for i, name in enumerate(ALGORITHMS, 1):
            self.alg_buttons[name] = self._make_button(top, f"{i}. {name}", lambda n=name: self.select_algorithm(n))
        exit_btn = self._make_button(top, "7. Exit (종료)", self.exit_program, side="right")
        exit_btn.configure(bg="#f6dede", activebackground="#efc4c4", width=13)

        opt = ttk.Frame(box)
        opt.pack(fill="x", pady=(6, 0))
        ttk.Label(opt, text="SSTF 동일 거리 처리 :", font=UI_BOLD).pack(side="left")
        ttk.Radiobutton(opt, text="먼저 들어온 요청 우선 (과제 조건, 기본)", value=TIE_FIRST_COME,
                        variable=self.tie_var, command=self._on_tie_changed).pack(side="left", padx=(8, 0))
        ttk.Radiobutton(opt, text="트랙 번호가 작은 요청 우선 (강의 예제 정답 25 방식)", value=TIE_LOWER_TRACK,
                        variable=self.tie_var, command=self._on_tie_changed).pack(side="left", padx=(12, 0))

    def _make_button(self, parent, text, command, side="left"):
        btn = tk.Button(parent, text=text, command=command, font=UI_BOLD, width=10,
                        relief="raised", bd=1, bg="#f3f3f3", activebackground="#dce6f7", cursor="hand2")
        btn.pack(side=side, padx=3, ipady=2)
        return btn

    def _build_summary(self):
        box = ttk.Frame(self, padding=(14, 2))
        box.pack(fill="x")
        self.lbl_title = tk.Label(box, text="알고리즘을 선택하세요.", font=("Malgun Gothic", 14, "bold"), anchor="w")
        self.lbl_title.pack(side="left")
        self.lbl_formula = tk.Label(box, text="", font=("Consolas", 11), fg="#333", anchor="w", justify="left")
        self.lbl_formula.pack(side="left", padx=(18, 0), fill="x", expand=True)
        # 이동 거리 식이 길면 창 너비에 맞춰 줄바꿈
        box.bind("<Configure>", lambda e: self.lbl_formula.configure(
            wraplength=max(300, e.width - self.lbl_title.winfo_reqwidth() - 60)))
        self.lbl_desc = tk.Label(self, text="", font=UI_FONT, fg="#555", anchor="w")
        self.lbl_desc.pack(fill="x", padx=16)

    def _build_tabs(self):
        self.tabs = ttk.Notebook(self)
        self.tabs.pack(fill="both", expand=True, padx=10, pady=(4, 0))
        self._build_chart_tab()
        self.txt_output = self._build_text_tab("출력 (과제 형식)")
        self.txt_detail = self._build_text_tab("상세 과정")
        self._build_compare_tab()

    def _build_chart_tab(self):
        tab = ttk.Frame(self.tabs, padding=6)
        self.tabs.add(tab, text="차트")

        nav = ttk.Frame(tab)
        nav.pack(side="bottom", fill="x", pady=(6, 0))
        for text, step in (("|◀ 처음", lambda: 0), ("◀ 이전", lambda: self.current - 1),
                           ("다음 ▶", lambda: self.current + 1), ("끝 ▶|", lambda: len(self.result.moves))):
            ttk.Button(nav, text=text, width=8, command=lambda s=step: self.go_step(s() if self.result else 0)) \
                .pack(side="left", padx=2)
        self.btn_play = ttk.Button(nav, text="▶ 자동 재생", width=11, command=self.toggle_autoplay)
        self.btn_play.pack(side="left", padx=(10, 2))
        self.lbl_step = ttk.Label(nav, font=UI_BOLD)
        self.lbl_step.pack(side="left", padx=12)

        self.lbl_detail = tk.Label(tab, text="", font=("Malgun Gothic", 11), justify="left", anchor="w",
                                   bg="#f4f6fb", padx=10, pady=6)
        self.lbl_detail.pack(side="bottom", fill="x", pady=(6, 0))
        self.lbl_detail.bind("<Configure>", lambda e: self.lbl_detail.configure(wraplength=max(300, e.width - 20)))

        holder = ttk.Frame(tab)
        holder.pack(fill="both", expand=True)
        self.canvas = tk.Canvas(holder, bg=SURFACE, highlightthickness=1, highlightbackground=GRID)
        vbar = ttk.Scrollbar(holder, orient="vertical", command=self.canvas.yview)
        self.canvas.configure(yscrollcommand=vbar.set)
        self.canvas.pack(side="left", fill="both", expand=True)
        vbar.pack(side="right", fill="y")
        self.canvas.bind("<Configure>", lambda e: self._draw_chart())
        self.canvas.bind("<Button-1>", self._on_canvas_click)
        self.canvas.bind("<Motion>", self._on_canvas_motion)
        self.canvas.bind("<Leave>", lambda e: self.canvas.delete("tip"))
        self.canvas.bind("<MouseWheel>", lambda e: self.canvas.yview_scroll(-1 if e.delta > 0 else 1, "units"))

    def _build_text_tab(self, title):
        tab = ttk.Frame(self.tabs, padding=6)
        self.tabs.add(tab, text=title)
        bar = ttk.Frame(tab)
        bar.pack(fill="x", pady=(0, 4))
        text = tk.Text(tab, font=MONO, wrap="none", padx=8, pady=6)
        ttk.Button(bar, text="클립보드에 복사", command=lambda t=text: self._copy_text(t)).pack(side="right")
        vbar = ttk.Scrollbar(tab, orient="vertical", command=text.yview)
        hbar = ttk.Scrollbar(tab, orient="horizontal", command=text.xview)
        text.configure(yscrollcommand=vbar.set, xscrollcommand=hbar.set)
        hbar.pack(side="bottom", fill="x")
        vbar.pack(side="right", fill="y")
        text.pack(fill="both", expand=True)
        text.tag_configure("bold", font=(MONO[0], MONO[1], "bold"))
        text.tag_configure("total", font=(MONO[0], MONO[1], "bold"), foreground=T_ERR)
        text.tag_configure("muted", foreground=INK_2)
        text.configure(state="disabled")
        return text

    def _build_compare_tab(self):
        tab = ttk.Frame(self.tabs, padding=6)
        self.tabs.add(tab, text="전체 비교")
        ttk.Label(tab, text="행을 더블클릭하면 해당 알고리즘 차트로 이동합니다.", foreground="#666").pack(anchor="w", pady=(0, 4))
        cols = ("alg", "total", "order", "formula")
        self.tree_cmp = ttk.Treeview(tab, columns=cols, show="headings", height=len(ALGORITHMS))
        for col, title, width, anchor in zip(cols, ("알고리즘", "총 헤드 이동 거리", "헤드 이동 경로", "이동 거리 식"),
                                             (130, 140, 420, 520), ("center", "center", "w", "w")):
            self.tree_cmp.heading(col, text=title)
            self.tree_cmp.column(col, width=width, anchor=anchor, stretch=(col in ("order", "formula")))
        self.tree_cmp.pack(fill="x")
        self.tree_cmp.bind("<Double-1>", self._on_compare_double_click)
        self.lbl_compare_note = ttk.Label(tab, foreground="#555", justify="left")
        self.lbl_compare_note.pack(anchor="w", pady=(10, 0))

    def _build_statusbar(self):
        bar = ttk.Frame(self)
        bar.pack(fill="x", padx=12, pady=(2, 4))
        tk.Label(bar, text="키보드  1~6: 알고리즘   7: 종료   ← →: 이전/다음 단계   Space: 자동 재생   (차트 클릭: 그 단계로 이동)",
                 fg="#777", font=("Malgun Gothic", 9)).pack(side="right")
        self.status = tk.Label(bar, text="", anchor="w", fg="#555", font=("Malgun Gothic", 9))
        self.status.pack(side="left", fill="x", expand=True)

    def _bind_keys(self):
        for i, name in enumerate(ALGORITHMS, 1):
            self.bind(f"<Key-{i}>", lambda e, n=name: self._key(e, lambda: self.select_algorithm(n)))
        self.bind("<Key-7>", lambda e: self._key(e, self.exit_program))
        self.bind("<Left>", lambda e: self._key(e, lambda: self.go_step(self.current - 1)))
        self.bind("<Right>", lambda e: self._key(e, lambda: self.go_step(self.current + 1)))
        self.bind("<Home>", lambda e: self._key(e, lambda: self.go_step(0)))
        self.bind("<End>", lambda e: self._key(e, lambda: self.go_step(len(self.result.moves) if self.result else 0)))
        self.bind("<space>", lambda e: self._key(e, self.toggle_autoplay))

    def _key(self, event, action):
        if isinstance(event.widget, (tk.Entry, ttk.Entry, tk.Spinbox, ttk.Spinbox, tk.Text, ttk.Combobox)):
            return
        action()

    # ================================================================== 입력
    def load_input(self, show_error=False, path=None):
        """입력 파일을 읽는다. path 를 주지 않으면 현재 입력 파일(처음에는 프로그램 폴더의 Input.txt)."""
        path = path or self.input_path
        try:
            mtime = os.path.getmtime(path)
        except OSError:
            mtime = None
        try:
            disk = load_input(path)
        except InputError as e:
            if path == self.input_path:
                self.input_mtime = mtime
            self.status.configure(text=f"[입력 오류] {e}", fg=T_ERR)
            if show_error:
                messagebox.showerror("입력 오류", f"{e}\n\n[파일 불러오기...]로 다른 파일을 선택하거나 "
                                                  f"[랜덤 입력 생성...]을 사용할 수 있습니다.", parent=self)
            return False
        self.input_path = path
        self.input_mtime = mtime
        self._apply_disk(disk)
        self.status.configure(text=f"입력 파일을 읽었습니다: {path}", fg="#555")
        return True

    def _apply_disk(self, disk):
        self.disk = disk
        self.lbl_info.configure(text=format_disk_info(disk))
        self.lbl_requests.configure(text=f"트랙 서비스 요청 ({len(disk.requests)}개) : "
                                         + ", ".join(map(str, disk.requests)))
        if disk.path:
            self.lbl_source.configure(text=f"입력 파일 : {disk.path}", foreground="#666")
        else:
            self.lbl_source.configure(text="입력 파일 : 랜덤 생성 (저장 안 됨 - [파일로 저장...]으로 Input.txt 저장 가능)",
                                      foreground=T_OK)
        self._recompute()

    def _recompute(self):
        tie = self.tie_var.get()
        self.results = {name: schedule(name, self.disk, sstf_tie=tie) for name in ALGORITHMS}
        self._refresh_compare()
        self.select_algorithm(self.result.algorithm if self.result else "FCFS")

    def _on_tie_changed(self):
        if self.disk:
            keep = self.result.algorithm if self.result else "SSTF"
            self._recompute()
            self.select_algorithm(keep)
            rule = "먼저 들어온 요청 우선" if self.tie_var.get() == TIE_FIRST_COME else "트랙 번호가 작은 요청 우선"
            self.status.configure(text=f"SSTF 동일 거리 처리: {rule} (SSTF 총 이동 거리 "
                                       f"{self.results['SSTF'].total_distance})", fg=T_OK)

    def _watch_input_file(self):
        """현재 입력 파일이 수정되면 자동으로 다시 읽는다. (랜덤 입력을 보고 있을 때는 제외)"""
        if self.disk is None or self.disk.path:
            try:
                mtime = os.path.getmtime(self.input_path)
            except OSError:
                mtime = None
            if mtime is not None and mtime != self.input_mtime:
                if self.load_input(show_error=False):
                    self.status.configure(text=f"파일 변경을 감지하여 다시 읽었습니다: {self.input_path}", fg=T_OK)
        self.after(1000, self._watch_input_file)

    def choose_input_file(self):
        folder = os.path.dirname(self.input_path)
        path = filedialog.askopenfilename(
            parent=self, title="입력 파일 선택 (1번 줄: 트랙 개수, 헤드 위치, 이동 방향 / 2번 줄: 요청 순서)",
            initialdir=folder if os.path.isdir(folder) else None, initialfile=INPUT_FILE_NAME,
            filetypes=[("텍스트 파일", "*.txt"), ("모든 파일", "*.*")])
        if path:
            self.load_input(show_error=True, path=os.path.normpath(path))

    def open_random_dialog(self):
        RandomInputDialog(self, self._on_random_generated)

    def _on_random_generated(self, disk):
        self._apply_disk(disk)
        self.status.configure(text="랜덤 입력을 생성했습니다. [파일로 저장...]을 누르면 Input.txt 등으로 저장됩니다.", fg=T_OK)

    def save_input_file(self):
        if not self.disk:
            messagebox.showinfo("파일로 저장", "저장할 입력이 없습니다.", parent=self)
            return
        path = filedialog.asksaveasfilename(
            parent=self, title="입력 파일로 저장", initialdir=PROGRAM_DIR, initialfile=INPUT_FILE_NAME,
            defaultextension=".txt", filetypes=[("텍스트 파일", "*.txt"), ("모든 파일", "*.*")])
        if not path:
            return
        path = os.path.normpath(path)
        try:
            save_input(path, self.disk)
        except OSError as e:
            messagebox.showerror("저장 실패", str(e), parent=self)
            return
        self.load_input(show_error=True, path=path)
        self.status.configure(text=f"저장했습니다: {path}", fg=T_OK)

    def _open_input_file(self):
        if self.disk and not self.disk.path:
            messagebox.showinfo("메모장으로 열기", "랜덤 입력은 아직 파일이 아닙니다.\n[파일로 저장...] 후에 열 수 있습니다.",
                                parent=self)
            return
        try:
            os.startfile(self.input_path)
        except (AttributeError, OSError) as e:
            messagebox.showinfo("Input.txt", f"파일을 직접 열어 수정하세요.\n{self.input_path}\n\n({e})", parent=self)

    def exit_program(self, confirm=True):
        """7. Exit : 프로그램 종료"""
        if confirm and not messagebox.askokcancel("7. Exit", "프로그램을 종료하시겠습니까?", parent=self):
            return
        self.stop_autoplay()
        for job in self.tk.splitlist(self.tk.call("after", "info")):
            self.after_cancel(job)
        self.destroy()

    # ================================================================== 동작
    def select_algorithm(self, name):
        if not self.disk:
            return
        self.stop_autoplay()
        self.result = r = self.results[name]
        for alg, btn in self.alg_buttons.items():
            selected = alg == name
            btn.configure(bg=BTN_SELECTED if selected else "#f3f3f3", fg="white" if selected else "black",
                          relief="sunken" if selected else "raised")
        self.lbl_title.configure(text=f"[{name}]  총 헤드 이동 거리 = {r.total_distance}")
        self.lbl_formula.configure(text=format_formula(r))
        desc = f"{ALGORITHM_TITLES[name]} : {ALGORITHM_DESCRIPTIONS[name]}"
        if name == "SSTF":
            desc += ("   ※ 거리가 같으면 먼저 들어온 요청 우선" if self.tie_var.get() == TIE_FIRST_COME
                     else "   ※ 거리가 같으면 트랙 번호가 작은 요청 우선")
        self.lbl_desc.configure(text=desc)
        self._fill_output_text(r)
        self._set_text(self.txt_detail, format_detail_log(r))
        if self.tree_cmp.exists(name):
            self.tree_cmp.selection_set(name)
        self.go_step(len(r.moves))

    def go_step(self, k):
        if not self.result:
            return
        self.current = max(0, min(len(self.result.moves), k))
        self._draw_chart()
        self._update_detail()

    def toggle_autoplay(self):
        if self.autoplay_job:
            self.stop_autoplay()
            return
        if not self.result:
            return
        if self.current >= len(self.result.moves):
            self.current = 0
            self.go_step(0)
        self.btn_play.configure(text="■ 정지")
        self.autoplay_job = self.after(AUTOPLAY_MS, self._autoplay_tick)

    def _autoplay_tick(self):
        if self.current >= len(self.result.moves):
            self.stop_autoplay()
            return
        self.go_step(self.current + 1)
        self.autoplay_job = self.after(AUTOPLAY_MS, self._autoplay_tick)

    def stop_autoplay(self):
        if self.autoplay_job:
            self.after_cancel(self.autoplay_job)
            self.autoplay_job = None
        self.btn_play.configure(text="▶ 자동 재생")

    def _on_compare_double_click(self, _event):
        sel = self.tree_cmp.selection()
        if sel:
            self.select_algorithm(sel[0])
            self.tabs.select(0)

    # ================================================================== 차트
    def _draw_chart(self):
        """
        헤드 이동 그래프 (강의자료 seektime 화면과 같은 형태)
        가로 = 트랙 번호(0 ~ N-1), 세로 = 이동 순서. 실선 = 요청 처리, 점선 = 디스크 끝 / 반대쪽 끝으로 이동
        """
        c = self.canvas
        c.delete("all")
        self.points = []
        r = self.result
        if not r:
            return
        disk = r.disk
        width = max(c.winfo_width(), 600)
        height = max(c.winfo_height(), 300)
        left, right = 80, 150                        # 왼쪽: 단계 번호 / 오른쪽: 이동 거리 열
        axis_y = 58
        top = axis_y + 44
        plot_w = width - left - right
        n = disk.track_count
        rows = len(r.moves) + 1
        # 행 높이: 창 높이에 맞추되 너무 촘촘하면(20px 미만) 세로 스크롤
        row_h = max(20, min(30, (height - top - 24) / max(rows - 1, 1)))

        def x_of(track):
            return left + (track / (n - 1) * plot_w if n > 1 else plot_w / 2)

        bottom = top + (rows - 1) * row_h

        # 범례 (2가지 선 종류)
        lx = left
        c.create_line(lx, 16, lx + 26, 16, fill=SERIES, width=2)
        c.create_oval(lx + 9, 12, lx + 17, 20, fill=SERIES, outline=SURFACE, width=2)
        c.create_text(lx + 34, 16, text="요청 처리", anchor="w", font=self.f_small, fill=INK_2)
        lx += 34 + self.f_small.measure("요청 처리") + 24
        c.create_line(lx, 16, lx + 26, 16, fill=SERIES, width=2, dash=(6, 4))
        c.create_oval(lx + 9, 12, lx + 17, 20, fill=SURFACE, outline=SERIES, width=2)
        label = "디스크 끝 / 반대쪽 끝으로 이동 (요청 아님)"
        c.create_text(lx + 34, 16, text=label, anchor="w", font=self.f_small, fill=INK_2)
        lx += 34 + self.f_small.measure(label) + 24
        c.create_line(lx, 16, lx + 26, 16, fill=CURRENT, width=3)
        c.create_text(lx + 34, 16, text="현재 단계", anchor="w", font=self.f_small, fill=INK_2)

        # 트랙 축: 눈금 간격은 라벨이 겹치지 않도록 1, 2, 5, 10, ... 중에서 선택
        step = 1
        for s in (1, 2, 5, 10, 20, 25, 50, 100, 200, 250, 500, 1000):
            step = s
            if n <= 1 or plot_w / (n - 1) * s >= self.f_axis.measure("0000"):
                break
        ticks = list(range(0, n, step))
        if ticks[-1] != n - 1 and (n - 1 - ticks[-1]) * plot_w / max(n - 1, 1) >= self.f_axis.measure("000"):
            ticks.append(n - 1)
        requested = set(disk.requests)
        for t in ticks:
            x = x_of(t)
            c.create_line(x, axis_y, x, bottom + 12, fill=GRID)
            c.create_text(x, axis_y - 10, text=str(t), font=self.f_axis, fill=INK_2)
        c.create_line(left, axis_y, left + plot_w, axis_y, fill=AXIS)
        # 요청 트랙 표시 (강의자료의 트랙 표처럼 축 아래에 번호)
        for t in sorted(requested):
            x = x_of(t)
            c.create_line(x, axis_y, x, axis_y + 6, fill=SERIES, width=2)
            c.create_text(x, axis_y + 15, text=str(t), font=self.f_axis, fill=INK)
        c.create_text(left - 10, axis_y + 15, text="요청", anchor="e", font=self.f_row, fill=INK_2)
        c.create_text(left - 10, axis_y - 10, text="트랙", anchor="e", font=self.f_row, fill=INK_2)

        # 오른쪽 열 제목
        col_x = left + plot_w + 24
        c.create_text(col_x, axis_y - 10, text="이동", anchor="w", font=self.f_row, fill=INK_2)
        c.create_text(col_x + 56, axis_y - 10, text="누적", anchor="w", font=self.f_row, fill=INK_2)

        # 행 (0 = 시작 위치)
        self.row_geom = (top, row_h)
        cum = 0
        ys = [top + i * row_h for i in range(rows)]
        for i in range(rows):
            y = ys[i]
            if i == self.current:
                c.create_rectangle(2, y - row_h / 2 + 2, width - 2, y + row_h / 2 - 2, fill="#fbeee8", outline="")
            c.create_text(left - 10, y, text="시작" if i == 0 else str(i), anchor="e", font=self.f_row,
                          fill=INK if i <= self.current else INK_3)
            if i > 0:
                m = r.moves[i - 1]
                cum += m.distance
                ink = INK if i <= self.current else INK_3
                c.create_text(col_x, y, text=str(m.distance), anchor="w", font=self.f_label, fill=ink)
                c.create_text(col_x + 56, y, text=str(cum), anchor="w", font=self.f_axis, fill=INK_2 if i <= self.current else INK_3)

        # 경로 (선 → 점 순서로 그려서 점이 선 위에 오도록)
        for i, m in enumerate(r.moves, 1):
            x0, y0, x1, y1 = x_of(m.start), ys[i - 1], x_of(m.track), ys[i]
            dash = () if (m.is_request and not m.wrap) else (6, 4)
            if i < self.current:
                c.create_line(x0, y0, x1, y1, fill=SERIES, width=2, dash=dash, capstyle="round")
            elif i == self.current:
                c.create_line(x0, y0, x1, y1, fill=CURRENT, width=3, dash=dash, capstyle="round",
                              arrow="last", arrowshape=(10, 12, 4))
            else:
                c.create_line(x0, y0, x1, y1, fill=FUTURE, width=1, dash=dash)

        for i in range(rows):
            track = r.path[i]
            x, y = x_of(track), ys[i]
            done = i <= self.current
            is_request = i > 0 and r.moves[i - 1].is_request
            rad = 5
            if not done:
                c.create_oval(x - 3, y - 3, x + 3, y + 3, fill=FUTURE, outline="")
            else:
                color = CURRENT if i == self.current else SERIES
                fill = color if (is_request or i == 0) else SURFACE
                c.create_oval(x - rad - 2, y - rad - 2, x + rad + 2, y + rad + 2, fill=SURFACE, outline="")
                c.create_oval(x - rad, y - rad, x + rad, y + rad, fill=fill, outline=color, width=2)
                # 점 옆 트랙 번호 (그래프 오른쪽 끝에서는 왼쪽에 표시)
                anchor, dx = ("w", 10) if x < left + plot_w - 40 else ("e", -10)
                c.create_text(x + dx, y, text=str(track), anchor=anchor, font=self.f_label, fill=INK)
            self.points.append((x, y, i))

        total_h = bottom + 22                        # 행 높이 계산에 쓴 아래 여백(24) 이내
        c.configure(scrollregion=(0, 0, width, total_h))
        # 현재 단계 행이 보이도록 스크롤
        if total_h > height:
            y = ys[self.current]
            view_top, view_bottom = c.canvasy(0), c.canvasy(height)
            if not view_top + top <= y <= view_bottom - row_h:
                c.yview_moveto(max(0, y - height / 2) / total_h)
        else:
            c.yview_moveto(0)

    def _tooltip_text(self, i):
        r = self.result
        if i == 0:
            return f"시작: 헤드 트랙 {r.disk.head}"
        m = r.moves[i - 1]
        cum = sum(mm.distance for mm in r.moves[:i])
        tag = move_tag(m, r.disk)
        what = f"트랙 {m.track}" + (f" ({tag})" if tag else "")
        return f"{i}번째 이동: {m.start} → {what}\n이동 거리 {m.distance}, 누적 {cum}"

    def _on_canvas_motion(self, event):
        c = self.canvas
        c.delete("tip")
        if not self.points:
            return
        x, y = c.canvasx(event.x), c.canvasy(event.y)
        near = [(abs(px - x) + abs(py - y), i, px, py) for px, py, i in self.points
                if abs(px - x) <= 10 and abs(py - y) <= 10]
        if not near:
            return
        _, i, px, py = min(near)
        text = self._tooltip_text(i)
        tid = c.create_text(px + 14, py + 14, text=text, anchor="nw", font=self.f_small, fill=INK, tags="tip")
        x0, y0, x1, y1 = c.bbox(tid)
        if x1 > c.winfo_width() - 4:                      # 오른쪽으로 넘치면 왼쪽에 표시
            c.move(tid, -(x1 - x0) - 28, 0)
            x0, y0, x1, y1 = c.bbox(tid)
        bg = c.create_rectangle(x0 - 6, y0 - 4, x1 + 6, y1 + 4, fill="white", outline=AXIS, tags="tip")
        c.tag_raise(tid, bg)

    def _on_canvas_click(self, event):
        if not self.row_geom or not self.result:
            return
        top, row_h = self.row_geom
        i = round((self.canvas.canvasy(event.y) - top) / row_h)
        if 0 <= i <= len(self.result.moves):
            self.stop_autoplay()
            self.go_step(i)

    def _update_detail(self):
        r = self.result
        k = self.current
        cum = sum(m.distance for m in r.moves[:k])
        self.lbl_step.configure(text=f"{k} / {len(r.moves)} 번째 이동   (누적 이동 거리 {cum})")
        if k == 0:
            text = (f"[시작] 헤드 위치 트랙 {r.disk.head}, 이동 방향 {DIRECTION_NAMES[r.disk.direction]}"
                    f"{' (FCFS / SSTF 는 방향을 사용하지 않음)' if r.algorithm in ('FCFS', 'SSTF') else ''}")
        else:
            m = r.moves[k - 1]
            tag = move_tag(m, r.disk)
            text = (f"[{k}번째 이동]  트랙 {m.start} → 트랙 {m.track}{f' ({tag})' if tag else ''}  :  "
                    f"이동 거리 {m.distance}, 누적 {cum}\n{m.note}")
        self.lbl_detail.configure(text=text)

    # ================================================================== 텍스트 / 비교
    def _fill_output_text(self, r):
        t = self.txt_output
        t.configure(state="normal")
        t.delete("1.0", "end")
        t.insert("end", "> Select Scheduling Algorithm (1. FCFS, 2. SSTF, 3. SCAN, 4. LOOK, 5. C-SCAN, "
                        f"6. C-LOOK, 7. Exit) ? {ALGORITHMS.index(r.algorithm) + 1}\n", "bold")
        t.insert("end", "차트\n")
        lines = format_chart(r).split("\n")
        for line in lines[:-1]:
            t.insert("end", line + "\n")
        t.insert("end", lines[-1] + "\n", "total")
        t.insert("end", format_formula(r) + "\n", "muted")
        t.configure(state="disabled")

    @staticmethod
    def _set_text(widget, text):
        widget.configure(state="normal")
        widget.delete("1.0", "end")
        widget.insert("end", text)
        widget.configure(state="disabled")

    def _copy_text(self, widget):
        self.clipboard_clear()
        self.clipboard_append(widget.get("1.0", "end-1c"))
        self.status.configure(text="클립보드에 복사했습니다.", fg=T_OK)

    def _refresh_compare(self):
        selected = self.tree_cmp.selection()
        self.tree_cmp.delete(*self.tree_cmp.get_children())
        for i, name in enumerate(ALGORITHMS, 1):
            r = self.results[name]
            self.tree_cmp.insert("", "end", iid=name, values=(
                f"{i}. {name}", r.total_distance, " → ".join(map(str, r.path)), r.formula()))
        if selected and self.tree_cmp.exists(selected[0]):
            self.tree_cmp.selection_set(selected[0])
        best = min(r.total_distance for r in self.results.values())
        names = ", ".join(a for a in ALGORITHMS if self.results[a].total_distance == best)
        self.lbl_compare_note.configure(
            text=f"총 헤드 이동 거리가 가장 짧은 알고리즘: {names} ({best})\n"
                 f"※ SCAN / C-SCAN 의 경로에는 요청이 아닌 디스크 끝 트랙(0 또는 {self.disk.last_track})이 포함됩니다.")


class RandomInputDialog(tk.Toplevel):
    """랜덤 입력 생성 창 - 생성한 입력은 화면에만 적용되고, 저장은 [파일로 저장...]으로 한다."""

    DIRECTIONS = ["랜덤", "0 (우측)", "1 (좌측)"]

    def __init__(self, master, on_generate):
        super().__init__(master)
        self.title("랜덤 입력 생성")
        self.transient(master)
        self.resizable(False, False)
        self.on_generate = on_generate
        cur = master.disk
        body = ttk.Frame(self, padding=16)
        body.pack()
        self.fields = {}
        for row, (key, label, default, lo, hi) in enumerate((
                ("tracks", "트랙 개수 (트랙 0 ~ N-1)", cur.track_count if cur else 50, 2, 500),
                ("count", "요청 개수", len(cur.requests) if cur else 9, 1, 30))):
            ttk.Label(body, text=label).grid(row=row, column=0, sticky="w", pady=4)
            var = tk.StringVar(value=str(default))
            spin = ttk.Spinbox(body, from_=lo, to=hi, width=8, textvariable=var)
            spin.grid(row=row, column=1, padx=(12, 6), sticky="w")
            ttk.Label(body, text=f"({lo} ~ {hi})", foreground="#777").grid(row=row, column=2, sticky="w")
            self.fields[key] = (var, lo, hi, label)
            if row == 0:
                spin.focus_set()
        ttk.Label(body, text="이동 방향").grid(row=2, column=0, sticky="w", pady=4)
        self.dir_var = tk.StringVar(value=self.DIRECTIONS[0])
        ttk.Combobox(body, values=self.DIRECTIONS, textvariable=self.dir_var, state="readonly", width=9) \
            .grid(row=2, column=1, padx=(12, 6), sticky="w")
        ttk.Label(body, foreground="#555", justify="left",
                  text="헤드 위치와 요청 트랙은 0 ~ N-1 에서 무작위로 정해집니다.\n"
                       "생성한 입력은 화면에만 적용되며 Input.txt 는 바뀌지 않습니다.\n"
                       "파일로 남기려면 생성 후 [파일로 저장...]을 누르세요.").grid(
            row=3, column=0, columnspan=3, sticky="w", pady=(10, 6))
        btns = ttk.Frame(body)
        btns.grid(row=4, column=0, columnspan=3, sticky="e")
        ttk.Button(btns, text="생성", command=self._generate).pack(side="left", padx=3)
        ttk.Button(btns, text="취소", command=self.destroy).pack(side="left", padx=3)
        self.bind("<Return>", lambda e: self._generate())
        self.bind("<Escape>", lambda e: self.destroy())
        self.update_idletasks()
        x = master.winfo_rootx() + (master.winfo_width() - self.winfo_width()) // 2
        y = master.winfo_rooty() + (master.winfo_height() - self.winfo_height()) // 3
        self.geometry(f"+{max(0, x)}+{max(0, y)}")
        self.grab_set()

    def _generate(self):
        values = {}
        for key, (var, lo, hi, label) in self.fields.items():
            text = var.get().strip()
            if not (text.isascii() and text.isdigit()) or not lo <= int(text) <= hi:
                messagebox.showerror("입력 오류", f"{label} 는 {lo} ~ {hi} 사이의 정수여야 합니다.", parent=self)
                return
            values[key] = int(text)
        choice = self.DIRECTIONS.index(self.dir_var.get())
        direction = None if choice == 0 else (RIGHT if choice == 1 else LEFT)
        disk = random_input(values["tracks"], values["count"], direction)
        self.destroy()
        self.on_generate(disk)


def run_gui(input_path=None):
    app = DiskSchedulingApp(input_path)
    app.mainloop()
    return 0
