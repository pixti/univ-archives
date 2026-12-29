"""
GUI (tkinter) - 페이지 교체 알고리즘 시뮬레이터

화면 구성
    - 입력 (Input.txt)          : 프레임 개수와 요청 순서 표시, 파일이 바뀌면 자동으로 다시 읽음
    - Select Replacement Algorithm : 1. FIFO ~ 5. Clock, 6. Exit (+ 추가: 2nd Chance)
    - 결과 요약                   : Total Hit / Total Fault, Hit Ratio / Miss Ratio
    - 탭
        차트        : 강의자료 표와 같은 그래픽 차트 + 한 단계씩 진행 + 단계별 설명
        출력        : 과제 출력예제와 동일한 텍스트 ([01] 5 : 5 - - F ...)
        계산양식 표 : 강의자료 계산양식과 같은 텍스트 표
        상세 과정   : 요청마다 교체 대상을 고른 이유
        전체 비교   : 모든 알고리즘의 Fault/Hit, N번째 요청 후 프레임, 프레임 개수별 Fault
"""

import os
import tkinter as tk
from tkinter import ttk, filedialog, messagebox, font as tkfont

from algorithms import (ALL_ALGORITHMS, ALGORITHM_DESCRIPTIONS, ALGORITHM_TITLES,
                        EXTRA_ALGORITHMS, MENU_ALGORITHMS, simulate)
from formatter import (cell_text, format_chart, format_detail_log, format_lecture_table,
                       format_ratio, page_text)
from input_loader import (INPUT_FILE_NAME, PROGRAM_DIR, InputError, default_input_path, load_input,
                          random_input, save_input)

# ---- 색상 (강의자료 표 색상을 참고) ----
C_HEADER = "#4472c4"        # 요청 행 (파란색)
C_LABEL = "#d9e1f2"         # 행 이름
C_ROW_A = "#dfe4f2"         # 프레임 행 (번갈아)
C_ROW_B = "#eef1f8"
C_RESULT = "#fff2cc"        # 결과 행 (노란색)
C_FUTURE = "#f7f7f7"        # 아직 처리하지 않은 요청
C_GRID = "#a5aec0"
C_FAULT = "#f28b82"         # 폴트로 새로 적재된 칸
C_HIT = "#9ec5fe"           # 적중한 칸
C_POINTER = "#b6dca4"       # Clock 다음 교체 위치 (강의자료의 초록색 칸)
C_POINTER_EDGE = "#2e7d32"
C_CURRENT = "#ff8f00"       # 현재 단계 표시 테두리
T_FAULT = "#c62828"
T_HIT = "#1f5fae"

UI_FONT = ("Malgun Gothic", 10)
UI_BOLD = ("Malgun Gothic", 10, "bold")
MONO = ("Consolas", 11)

QUEUE_ALGORITHMS = ("FIFO", "2nd Chance")
AUTOPLAY_MS = 700


class PageReplacementApp(tk.Tk):

    def __init__(self, input_path=None):
        super().__init__()
        self.title("페이지 교체 알고리즘 시뮬레이터 - 운영체제 과제 #4")
        sw, sh = self.winfo_screenwidth(), self.winfo_screenheight()
        w, h = min(1400, int(sw * 0.92)), min(900, int(sh * 0.88))
        self.geometry(f"{w}x{h}+{(sw - w) // 2}+{max(0, (sh - h) // 3)}")
        self.initial_height = h
        self.minsize(900, 600)

        self.input_path = input_path or default_input_path()
        self.data = None
        self.result = None          # 현재 선택된 알고리즘의 결과
        self.results = {}           # 전체 알고리즘 결과
        self.current = 0            # 차트에서 보고 있는 단계 (1부터, 0이면 없음)
        self.autoplay_job = None
        self.watch_job = None
        self.input_mtime = None
        self.col_bounds = (0, 0)    # 차트의 (첫 열 x, 열 너비)

        self.cell_font = tkfont.Font(family="Consolas", size=12)
        self.cell_bold = tkfont.Font(family="Consolas", size=12, weight="bold")
        self.small_font = tkfont.Font(family="Consolas", size=7)
        self.label_font = tkfont.Font(family="Malgun Gothic", size=10, weight="bold")

        self._build_style()
        self._build_input_panel()
        self._build_menu_panel()
        self._build_summary()
        self._build_tabs()
        self._build_statusbar()
        self._bind_keys()

        self.load_input(show_error=True)
        self.watch_job = self.after(1000, self._watch_input_file)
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
        self.lbl_frames = ttk.Label(box, font=UI_BOLD, text="입력 없음")
        self.lbl_frames.grid(row=0, column=0, sticky="w")
        self.lbl_refs = ttk.Label(box, font=("Consolas", 11))
        self.lbl_refs.grid(row=1, column=0, sticky="w", pady=(2, 0))
        self.lbl_source = ttk.Label(box, foreground="#666")
        self.lbl_source.grid(row=2, column=0, sticky="w", pady=(2, 0))

        btns = ttk.Frame(box)
        btns.grid(row=0, column=1, rowspan=3, sticky="e")
        ttk.Button(btns, text="파일 불러오기...", command=self.choose_input_file).grid(row=0, column=0, padx=3, pady=2, sticky="ew")
        ttk.Button(btns, text="다시 읽기", command=lambda: self.load_input(True)).grid(row=0, column=1, padx=3, pady=2, sticky="ew")
        ttk.Button(btns, text="메모장으로 열기", command=self._open_input_file).grid(row=0, column=2, padx=3, pady=2, sticky="ew")
        ttk.Button(btns, text="랜덤 입력 생성...", command=self.open_random_dialog).grid(row=1, column=0, padx=3, pady=2, sticky="ew")
        ttk.Button(btns, text="파일로 저장...", command=self.save_input_file).grid(row=1, column=1, padx=3, pady=2, sticky="ew")
        box.columnconfigure(0, weight=1)

    def _build_menu_panel(self):
        box = ttk.LabelFrame(self, text=" Select Replacement Algorithm ", padding=(10, 6))
        box.pack(fill="x", padx=10, pady=4)
        self.alg_buttons = {}
        for i, name in enumerate(MENU_ALGORITHMS, 1):
            self.alg_buttons[name] = self._make_button(box, f"{i}. {name}", lambda n=name: self.select_algorithm(n))

        # 과제 메뉴 외에 강의에서 다룬 알고리즘
        ttk.Separator(box, orient="vertical").pack(side="left", fill="y", padx=12)
        ttk.Label(box, text="강의 추가 알고리즘\n(과제 메뉴 외)", foreground="#555", justify="center").pack(side="left", padx=(0, 4))
        for name in EXTRA_ALGORITHMS:
            self.alg_buttons[name] = self._make_button(box, name, lambda n=name: self.select_algorithm(n))

        # 종료 버튼은 알고리즘과 떨어진 오른쪽 끝에 배치 (과제 메뉴 번호 6)
        exit_btn = self._make_button(box, "6. Exit (종료)", self.exit_program, side="right")
        exit_btn.configure(bg="#f6dede", activebackground="#efc4c4", width=13)

    def _make_button(self, parent, text, command, side="left"):
        btn = tk.Button(parent, text=text, command=command, font=UI_BOLD, width=11,
                        relief="raised", bd=1, bg="#f3f3f3", activebackground="#dce6f7", cursor="hand2")
        btn.pack(side=side, padx=3, ipady=2)
        return btn

    def _build_summary(self):
        box = ttk.Frame(self, padding=(14, 2))
        box.pack(fill="x")
        self.lbl_title = tk.Label(box, text="알고리즘을 선택하세요.", font=("Malgun Gothic", 14, "bold"), anchor="w")
        self.lbl_title.pack(side="left")
        self.lbl_ratio = tk.Label(box, text="", font=("Malgun Gothic", 11), fg="#333", anchor="w")
        self.lbl_ratio.pack(side="left", padx=(18, 0))
        self.lbl_desc = tk.Label(self, text="", font=UI_FONT, fg="#555", anchor="w")
        self.lbl_desc.pack(fill="x", padx=16)

    def _build_tabs(self):
        self.tabs = ttk.Notebook(self)
        self.tabs.pack(fill="both", expand=True, padx=10, pady=(4, 0))
        self._build_chart_tab()
        self.txt_output = self._build_text_tab("출력 (과제 형식)")
        self.txt_table = self._build_text_tab("계산양식 표")
        self.txt_detail = self._build_text_tab("상세 과정")
        self._build_compare_tab()

    def _build_chart_tab(self):
        tab = ttk.Frame(self.tabs, padding=6)
        self.tabs.add(tab, text="차트")

        # 왼쪽: 고정된 행 이름 / 오른쪽: 가로로 스크롤되는 표
        holder = ttk.Frame(tab)
        holder.pack(fill="x")
        self.label_canvas = tk.Canvas(holder, bg="white", highlightthickness=0, width=100, height=260)
        self.canvas = tk.Canvas(holder, bg="white", highlightthickness=0, height=260)
        hbar = ttk.Scrollbar(holder, orient="horizontal", command=self.canvas.xview)
        vbar = ttk.Scrollbar(holder, orient="vertical", command=self._yview_both)
        self.canvas.configure(xscrollcommand=hbar.set, yscrollcommand=vbar.set)
        self.label_canvas.grid(row=0, column=0, sticky="ns")
        self.canvas.grid(row=0, column=1, sticky="ew")
        vbar.grid(row=0, column=2, sticky="ns")
        hbar.grid(row=1, column=1, sticky="ew")
        holder.columnconfigure(1, weight=1)
        self.canvas.bind("<Button-1>", self._on_canvas_click)

        nav = ttk.Frame(tab)
        nav.pack(fill="x", pady=(6, 4))
        ttk.Button(nav, text="|◀ 처음", width=8, command=lambda: self.go_step(1)).pack(side="left", padx=2)
        ttk.Button(nav, text="◀ 이전", width=8, command=lambda: self.go_step(self.current - 1)).pack(side="left", padx=2)
        ttk.Button(nav, text="다음 ▶", width=8, command=lambda: self.go_step(self.current + 1)).pack(side="left", padx=2)
        ttk.Button(nav, text="끝 ▶|", width=8, command=lambda: self.go_step(self.result.total if self.result else 0)).pack(side="left", padx=2)
        self.btn_play = ttk.Button(nav, text="▶ 자동 재생", width=11, command=self.toggle_autoplay)
        self.btn_play.pack(side="left", padx=(10, 2))
        self.lbl_step = ttk.Label(nav, font=UI_BOLD)
        self.lbl_step.pack(side="left", padx=12)

        legend = ttk.Frame(nav)
        legend.pack(side="right")
        for color, text in ((C_FAULT, "Fault (새로 적재)"), (C_HIT, "Hit (적중)"),
                            (C_POINTER, "다음 교체 위치 (Clock)")):
            tk.Label(legend, bg=color, width=2, relief="solid", bd=1).pack(side="left", padx=(0, 4))
            ttk.Label(legend, text=text).pack(side="left", padx=(0, 12))
        tk.Label(legend, width=2, relief="solid", bd=0, highlightthickness=2,
                 highlightbackground=C_CURRENT).pack(side="left", padx=(0, 4))
        ttk.Label(legend, text="현재").pack(side="left")

        detail_box = ttk.LabelFrame(tab, text=" 단계 설명 ", padding=8)
        detail_box.pack(fill="both", expand=True)
        self.lbl_detail = tk.Label(detail_box, text="", font=("Malgun Gothic", 11), justify="left", anchor="nw")
        self.lbl_detail.pack(fill="both", expand=True)
        detail_box.bind("<Configure>", lambda e: self.lbl_detail.configure(wraplength=max(200, e.width - 30)))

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
        text.tag_configure("F", foreground=T_FAULT)
        text.tag_configure("H", foreground=T_HIT)
        text.tag_configure("bold", font=(MONO[0], MONO[1], "bold"))
        text.configure(state="disabled")
        return text

    def _build_compare_tab(self):
        tab = ttk.Frame(self.tabs, padding=6)
        self.tabs.add(tab, text="전체 비교")

        top = ttk.Frame(tab)
        top.pack(fill="x", pady=(0, 4))
        ttk.Label(top, text="N번째 요청 처리 후 프레임 :").pack(side="left")
        self.nth = 10                                   # 마지막으로 유효했던 N
        self.nth_var = tk.StringVar(value="10")
        self.spin_nth = ttk.Spinbox(top, from_=1, to=1, width=5, textvariable=self.nth_var,
                                    command=self._refresh_compare)
        self.spin_nth.pack(side="left", padx=4)
        self.spin_nth.bind("<Return>", lambda e: self._refresh_compare())
        self.spin_nth.bind("<FocusOut>", lambda e: self._refresh_compare())
        ttk.Label(top, text="(행을 더블클릭하면 해당 알고리즘 차트로 이동)", foreground="#666").pack(side="left", padx=12)

        cols = ("alg", "fault", "hit", "hit_ratio", "miss_ratio", "nth")
        self.tree_cmp = ttk.Treeview(tab, columns=cols, show="headings", height=len(ALL_ALGORITHMS))
        for col, title, width in zip(cols, ("알고리즘", "Fault", "Hit", "Hit Ratio", "Miss Ratio", "N번째 요청 후 프레임"),
                                     (220, 80, 80, 170, 170, 220)):
            self.tree_cmp.heading(col, text=title)
            self.tree_cmp.column(col, width=width, anchor="center")
        self.tree_cmp.tag_configure("extra", foreground="#666")
        self.tree_cmp.pack(fill="x")
        self.tree_cmp.bind("<Double-1>", self._on_compare_double_click)

        ttk.Label(tab, text="프레임 개수별 Page Fault 횟수  (↑ = 프레임이 늘었는데 Fault 증가 → 벨라디 이상현상)",
                  font=UI_BOLD).pack(anchor="w", pady=(14, 4))
        self.tree_belady = ttk.Treeview(tab, show="headings", height=len(ALL_ALGORITHMS))
        self.tree_belady.pack(fill="x")

    def _build_statusbar(self):
        bar = ttk.Frame(self)
        bar.pack(fill="x", padx=12, pady=(2, 4))
        tk.Label(bar, text="키보드  1~6: 메뉴 선택   ← →: 이전/다음 단계   Space: 자동 재생   (차트 칸 클릭: 그 단계로 이동)",
                 fg="#777", font=("Malgun Gothic", 9)).pack(side="right")
        self.status = tk.Label(bar, text="", anchor="w", fg="#555", font=("Malgun Gothic", 9))
        self.status.pack(side="left", fill="x", expand=True)

    def _bind_keys(self):
        for i, name in enumerate(MENU_ALGORITHMS, 1):
            self.bind(f"<Key-{i}>", lambda e, n=name: self._key(e, lambda: self.select_algorithm(n)))
        self.bind("<Key-6>", lambda e: self._key(e, self.exit_program))
        self.bind("<Left>", lambda e: self._key(e, lambda: self.go_step(self.current - 1)))
        self.bind("<Right>", lambda e: self._key(e, lambda: self.go_step(self.current + 1)))
        self.bind("<Home>", lambda e: self._key(e, lambda: self.go_step(1)))
        self.bind("<End>", lambda e: self._key(e, lambda: self.go_step(self.result.total if self.result else 0)))
        self.bind("<space>", lambda e: self._key(e, self.toggle_autoplay))

    def _key(self, event, action):
        # 입력 칸(Spinbox 등)에서 누른 키는 무시
        if isinstance(event.widget, (tk.Entry, ttk.Entry, tk.Spinbox, ttk.Spinbox, tk.Text)):
            return
        action()

    # ================================================================== 입력
    def load_input(self, show_error=False, path=None):
        """
        입력 파일을 읽어 화면에 반영한다.
        path 를 주지 않으면 현재 입력 파일(처음에는 프로그램 폴더의 Input.txt)을 다시 읽는다.
        """
        path = path or self.input_path
        try:
            mtime = os.path.getmtime(path)
        except OSError:
            mtime = None
        try:
            data = load_input(path)
        except InputError as e:
            if path == self.input_path:
                self.input_mtime = mtime        # 같은 오류를 1초마다 반복해서 띄우지 않도록
            self.status.configure(text=f"[입력 오류] {e}", fg=T_FAULT)
            if show_error:
                messagebox.showerror("입력 오류", f"{e}\n\n[파일 불러오기...]로 다른 파일을 선택하거나 "
                                                  f"[랜덤 입력 생성...]을 사용할 수 있습니다.", parent=self)
            return False

        self.input_path = path
        self.input_mtime = mtime
        self._apply_data(data)
        self.status.configure(text=f"입력 파일을 읽었습니다: {path}", fg="#555")
        return True

    def _apply_data(self, data):
        """읽은 입력(파일 또는 랜덤)으로 모든 알고리즘을 다시 계산하고 화면을 갱신한다."""
        self.data = data
        self.lbl_frames.configure(text=f"Page Frame 개수 : {data.frame_count}        "
                                       f"Page 요청 : {len(data.references)}회")
        self.lbl_refs.configure(text="요청 순서 : " + " ".join(map(str, data.references)))
        if data.path:
            self.lbl_source.configure(text=f"입력 파일 : {data.path}", foreground="#666")
        else:
            self.lbl_source.configure(text="입력 파일 : 랜덤 생성 (저장 안 됨 - [파일로 저장...]으로 Input.txt 저장 가능)",
                                      foreground=T_HIT)
        self.results = {name: simulate(name, data.frame_count, data.references) for name in ALL_ALGORITHMS}
        self.spin_nth.configure(to=len(data.references))
        if not 1 <= self.nth <= len(data.references):
            self.nth = min(10, len(data.references))
        self.nth_var.set(str(self.nth))
        self._refresh_compare()
        self._refresh_belady()
        self.select_algorithm(self.result.algorithm if self.result else "FIFO")

    def _watch_input_file(self):
        """현재 입력 파일이 수정되면 자동으로 다시 읽는다. (랜덤 입력을 보고 있을 때는 제외)"""
        if self.data is None or self.data.path:
            try:
                mtime = os.path.getmtime(self.input_path)
            except OSError:
                mtime = None
            if mtime is not None and mtime != self.input_mtime:
                if self.load_input(show_error=False):
                    self.status.configure(text=f"파일 변경을 감지하여 다시 읽었습니다: {self.input_path}", fg=T_HIT)
        self.watch_job = self.after(1000, self._watch_input_file)

    def choose_input_file(self):
        """파일 선택 창으로 입력 파일을 고른다. (기본 위치: 현재 입력 파일 폴더 = 프로그램 폴더)"""
        initial_dir = os.path.dirname(self.input_path) if os.path.isdir(os.path.dirname(self.input_path)) else None
        path = filedialog.askopenfilename(
            parent=self, title="입력 파일 선택 (1번 줄: 프레임 개수, 2번 줄: 페이지 요청 순서)",
            initialdir=initial_dir, initialfile=INPUT_FILE_NAME,
            filetypes=[("텍스트 파일", "*.txt"), ("모든 파일", "*.*")])
        if path:
            self.load_input(show_error=True, path=os.path.normpath(path))

    def open_random_dialog(self):
        RandomInputDialog(self, self._on_random_generated)

    def _on_random_generated(self, data):
        self._apply_data(data)
        self.status.configure(text="랜덤 입력을 생성했습니다. [파일로 저장...]을 누르면 Input.txt 등으로 저장됩니다.",
                              fg=T_HIT)

    def save_input_file(self):
        """현재 입력(랜덤 생성 포함)을 과제 입력 형식으로 저장한다."""
        if not self.data:
            messagebox.showinfo("파일로 저장", "저장할 입력이 없습니다.", parent=self)
            return
        path = filedialog.asksaveasfilename(
            parent=self, title="입력 파일로 저장", initialdir=PROGRAM_DIR, initialfile=INPUT_FILE_NAME,
            defaultextension=".txt", filetypes=[("텍스트 파일", "*.txt"), ("모든 파일", "*.*")])
        if not path:
            return
        path = os.path.normpath(path)
        try:
            save_input(path, self.data.frame_count, self.data.references)
        except OSError as e:
            messagebox.showerror("저장 실패", str(e), parent=self)
            return
        self.load_input(show_error=True, path=path)
        self.status.configure(text=f"저장했습니다: {path}", fg=T_HIT)

    def exit_program(self, confirm=True):
        """6. Exit : 프로그램 종료 (예약된 타이머를 정리한 뒤 창을 닫음)"""
        if confirm and not messagebox.askokcancel("6. Exit", "프로그램을 종료하시겠습니까?", parent=self):
            return
        self.stop_autoplay()
        for job in self.tk.splitlist(self.tk.call("after", "info")):   # 남은 타이머 모두 정리
            self.after_cancel(job)
        self.watch_job = None
        self.destroy()

    def _open_input_file(self):
        if self.data and not self.data.path:
            messagebox.showinfo("메모장으로 열기", "랜덤 입력은 아직 파일이 아닙니다.\n[파일로 저장...] 후에 열 수 있습니다.",
                                parent=self)
            return
        try:
            os.startfile(self.input_path)       # Windows: 기본 편집기(메모장)로 열기
        except (AttributeError, OSError) as e:
            messagebox.showinfo("Input.txt", f"파일을 직접 열어 수정하세요.\n{self.input_path}\n\n({e})")

    # ================================================================== 동작
    def select_algorithm(self, name):
        if not self.data:
            return
        self.stop_autoplay()
        self.result = self.results[name]
        r = self.result

        for alg, btn in self.alg_buttons.items():
            selected = alg == name
            btn.configure(bg=C_HEADER if selected else "#f3f3f3", fg="white" if selected else "black",
                          relief="sunken" if selected else "raised")
        self.lbl_title.configure(text=f"[{name}]  Total Hit = {r.hits},  Total Fault = {r.faults}")
        self.lbl_ratio.configure(text=format_ratio(r))
        self.lbl_desc.configure(text=f"{ALGORITHM_TITLES[name]} : {ALGORITHM_DESCRIPTIONS[name]}"
                                     "   ※ 우선 순위가 동일한 경우 FIFO 방식")

        self._fill_output_text(r)
        self._set_text(self.txt_table, format_lecture_table(r))
        self._set_text(self.txt_detail, format_detail_log(r))
        if self.tree_cmp.exists(name):
            self.tree_cmp.selection_set(name)
        self.go_step(r.total)

    def go_step(self, k):
        if not self.result:
            return
        self.current = max(1, min(self.result.total, k))
        self._draw_chart()
        self._update_detail()

    def toggle_autoplay(self):
        if self.autoplay_job:
            self.stop_autoplay()
            return
        if not self.result:
            return
        if self.current >= self.result.total:
            self.current = 0
        self.btn_play.configure(text="■ 정지")
        self._autoplay_tick()

    def _autoplay_tick(self):
        if self.current >= self.result.total:
            self.stop_autoplay()
            return
        self.go_step(self.current + 1)
        self.autoplay_job = self.after(AUTOPLAY_MS, self._autoplay_tick)

    def stop_autoplay(self):
        if self.autoplay_job:
            self.after_cancel(self.autoplay_job)
            self.autoplay_job = None
        self.btn_play.configure(text="▶ 자동 재생")

    def _yview_both(self, *args):
        self.canvas.yview(*args)
        self.label_canvas.yview(*args)

    def _on_canvas_click(self, event):
        x0, cw = self.col_bounds
        if not self.result or cw <= 0:
            return
        col = int((self.canvas.canvasx(event.x) - x0) // cw)
        if 0 <= col < self.result.total:
            self.stop_autoplay()
            self.go_step(col + 1)

    def _on_compare_double_click(self, _event):
        sel = self.tree_cmp.selection()
        if sel:
            self.select_algorithm(sel[0])
            self.tabs.select(0)

    # ================================================================== 그리기
    def _row_labels(self):
        r = self.result
        n = r.frame_count
        labels = ["요청"] + [f"프레임{i + 1}" for i in range(n)] + ["결과", "교체된 페이지"]
        if r.algorithm in QUEUE_ALGORITHMS:
            if n == 1:
                labels += ["큐 (Out/In)"]
            else:
                labels += ["큐 Out"] + ["큐"] * (n - 2) + ["큐 In"]
        return labels

    def _draw_chart(self):
        c = self.canvas
        c.delete("all")
        r = self.result
        n = r.frame_count
        labels = self._row_labels()

        longest = max([len(cell_text(r, s, i)) for s in r.steps for i in range(n)] + [2])
        cw = max(self.cell_font.measure("0" * longest) + 10, self.cell_font.measure("00") + 22)
        ch = self.cell_font.metrics("linespace") + 14
        lw = int(max(self.label_font.measure(t) for t in labels) * 1.1) + 28
        self.col_bounds = (0, cw)

        def row_y(row):
            return row * ch

        # 행 이름 (고정 영역)
        lc = self.label_canvas
        lc.delete("all")
        for row, text in enumerate(labels):
            y = row_y(row)
            fill = C_HEADER if row == 0 else C_LABEL
            lc.create_rectangle(0, y, lw, y + ch, fill=fill, outline="white")
            lc.create_text(lw / 2, y + ch / 2, text=text, font=self.label_font,
                           fill="white" if row == 0 else "#222")

        for col, s in enumerate(r.steps):
            x = col * cw
            done = s.index <= self.current

            # 요청 행
            c.create_rectangle(x, 0, x + cw, ch, fill=C_HEADER, outline="white")
            c.create_text(x + cw / 2, ch / 2 + 2, text=str(s.page), font=self.cell_bold, fill="white")
            c.create_text(x + 3, 2, text=str(s.index), anchor="nw", font=self.small_font, fill="#cfdcf5")

            # 프레임 행
            for slot in range(n):
                y = row_y(slot + 1)
                base = C_ROW_A if slot % 2 == 0 else C_ROW_B
                fill = base if done else C_FUTURE
                is_target = done and slot == s.slot
                is_pointer = done and r.algorithm == "Clock" and s.pointer == slot
                if is_target:
                    fill = C_HIT if s.hit else C_FAULT
                elif is_pointer:
                    fill = C_POINTER
                c.create_rectangle(x, y, x + cw, y + ch, fill=fill, outline="white")
                if is_pointer and is_target:     # 프레임 1개일 때 등 겹치는 경우 테두리로 표시
                    c.create_rectangle(x + 3, y + 3, x + cw - 3, y + ch - 3, outline=C_POINTER_EDGE, width=2)
                if done:
                    text = cell_text(r, s, slot)
                    c.create_text(x + cw / 2, y + ch / 2, text=text,
                                  font=self.cell_bold if is_target else self.cell_font,
                                  fill="#999" if text == "-" else "#111")

            # 결과 행
            y = row_y(n + 1)
            c.create_rectangle(x, y, x + cw, y + ch, fill=C_RESULT if done else C_FUTURE, outline="white")
            if done:
                c.create_text(x + cw / 2, y + ch / 2, text=s.result, font=self.cell_bold,
                              fill=T_HIT if s.hit else T_FAULT)

            # 교체된 페이지 행
            y = row_y(n + 2)
            c.create_rectangle(x, y, x + cw, y + ch, fill="white" if done else C_FUTURE, outline="#e6e6e6")
            if done and s.victim is not None:
                c.create_text(x + cw / 2, y + ch / 2, text=str(s.victim), font=self.cell_font, fill="#888")
                c.create_line(x + cw / 2 - 8, y + ch / 2, x + cw / 2 + 8, y + ch / 2, fill="#888")

            # 큐 행 (FIFO, 2nd Chance) : 위 = Out, 아래 = In
            if r.algorithm in QUEUE_ALGORITHMS:
                offset = n - len(s.queue)
                for depth in range(n):
                    y = row_y(n + 3 + depth)
                    c.create_rectangle(x, y, x + cw, y + ch, fill="#f4f6fb" if done else C_FUTURE,
                                       outline="white")
                    k = depth - offset
                    if done and 0 <= k < len(s.queue):
                        c.create_text(x + cw / 2, y + ch / 2, text=str(s.queue[k]), font=self.cell_font,
                                      fill="#334")

        # 현재 단계 테두리
        total_h = row_y(len(labels))
        if self.current:
            x = (self.current - 1) * cw
            c.create_rectangle(x + 2, 2, x + cw - 1, total_h - 1, outline=C_CURRENT, width=3)

        total_w = r.total * cw + 2
        win_h = self.winfo_height() if self.winfo_height() > 1 else self.initial_height
        view_h = min(total_h, max(200, int(win_h * 0.45)))
        c.configure(scrollregion=(0, 0, total_w, total_h), height=view_h)
        lc.configure(scrollregion=(0, 0, lw, total_h), height=view_h, width=lw)
        self._scroll_to_current(cw, total_w)

    def _scroll_to_current(self, cw, total_w):
        if not self.current:
            return
        self.update_idletasks()
        view_w = self.canvas.winfo_width()
        if view_w <= 1 or total_w <= view_w:
            return
        left, right = self.canvas.canvasx(0), self.canvas.canvasx(view_w)
        x0 = (self.current - 1) * cw
        if x0 < left or x0 + cw > right:
            target = max(0, x0 - view_w / 2)
            self.canvas.xview_moveto(target / total_w)

    def _update_detail(self):
        r = self.result
        s = r.steps[self.current - 1]
        hits = sum(1 for t in r.steps[:self.current] if t.hit)
        faults = self.current - hits
        self.lbl_step.configure(text=f"{self.current} / {r.total} 번째 요청   (누적 Hit {hits}, Fault {faults})")
        lines = [
            f"[{self.current}번째 요청]  페이지 {s.page}  →  {'Hit (적중)' if s.hit else 'Fault (페이지 폴트)'}",
            s.note,
            "프레임 상태 : " + "   ".join(f"프레임{i + 1}={cell_text(r, s, i)}" for i in range(r.frame_count)),
        ]
        if s.queue is not None:
            lines.append("큐 (Out → In) : " + " ".join(map(str, s.queue)))
        self.lbl_detail.configure(text="\n".join(lines))

    def _fill_output_text(self, r):
        t = self.txt_output
        t.configure(state="normal")
        t.delete("1.0", "end")
        t.insert("end", f"> Select Replacement Algorithm (1. FIFO, 2. OPT, 3. LRU, 4. LFU, 5. Clock, 6. Exit) ? "
                        f"{self._menu_number(r.algorithm)}\n", "bold")
        t.insert("end", "차트\n")
        lines = format_chart(r).split("\n")
        for line, s in zip(lines, r.steps):
            t.insert("end", line[:-1])
            t.insert("end", line[-1] + "\n", s.result)
        t.insert("end", lines[-1] + "\n", "bold")
        t.insert("end", format_ratio(r) + "\n")
        t.configure(state="disabled")

    @staticmethod
    def _menu_number(name):
        return str(MENU_ALGORITHMS.index(name) + 1) if name in MENU_ALGORITHMS else f"({name})"

    @staticmethod
    def _set_text(widget, text):
        widget.configure(state="normal")
        widget.delete("1.0", "end")
        widget.insert("end", text)
        widget.configure(state="disabled")

    def _copy_text(self, widget):
        self.clipboard_clear()
        self.clipboard_append(widget.get("1.0", "end-1c"))
        self.status.configure(text="클립보드에 복사했습니다.", fg=T_HIT)

    # ================================================================== 비교
    def _refresh_compare(self):
        if not self.data:
            return
        total = len(self.data.references)
        text = self.nth_var.get().strip()
        if text.isascii() and text.isdigit():           # 숫자가 아니면 이전 값을 유지
            self.nth = int(text)
        self.nth = nth = max(1, min(total, self.nth))
        self.nth_var.set(str(nth))
        self.tree_cmp.heading("nth", text=f"{nth}번째 요청 후 프레임")

        selected = self.tree_cmp.selection()
        self.tree_cmp.delete(*self.tree_cmp.get_children())
        for i, name in enumerate(ALL_ALGORITHMS, 1):
            r = self.results[name]
            label = f"{i}. {name}" if name in MENU_ALGORITHMS else f"(추가) {name}"
            tags = ["extra"] if name in EXTRA_ALGORITHMS else []
            self.tree_cmp.insert("", "end", iid=name, tags=tags, values=(
                label, r.faults, r.hits,
                f"{r.hits}/{r.total} = {r.hit_ratio:.1f}%",
                f"{r.faults}/{r.total} = {r.fault_ratio:.1f}%",
                " ".join(page_text(p) for p in r.frames_after(nth)),
            ))
        if selected and self.tree_cmp.exists(selected[0]):
            self.tree_cmp.selection_set(selected[0])

    def _refresh_belady(self):
        refs = self.data.references
        max_frames = min(10, max(len(set(refs)), self.data.frame_count) + 1)
        counts = list(range(1, max_frames + 1))
        cols = ["alg"] + [f"f{k}" for k in counts]
        tree = self.tree_belady
        tree.delete(*tree.get_children())
        tree.configure(columns=cols)
        tree.heading("alg", text="알고리즘 / 프레임 수")
        tree.column("alg", width=180, anchor="center")
        for k in counts:
            mark = " (현재)" if k == self.data.frame_count else ""
            tree.heading(f"f{k}", text=f"{k}개{mark}")
            tree.column(f"f{k}", width=80, anchor="center")
        for name in ALL_ALGORITHMS:
            row, prev = [name], None
            for k in counts:
                faults = simulate(name, k, refs).faults
                row.append(f"{faults} ↑" if prev is not None and faults > prev else str(faults))
                prev = faults
            tree.insert("", "end", values=row)


class RandomInputDialog(tk.Toplevel):
    """랜덤 입력 생성 창 - 생성한 입력은 화면에만 적용되고, 저장은 [파일로 저장...]으로 한다."""

    def __init__(self, master, on_generate):
        super().__init__(master)
        self.title("랜덤 입력 생성")
        self.transient(master)
        self.resizable(False, False)
        self.on_generate = on_generate

        cur = master.data
        fields = [
            ("frames", "Page Frame 개수", cur.frame_count if cur else 3, 1, 10),
            ("count", "Page 요청 횟수", len(cur.references) if cur else 20, 1, 60),
            ("max_page", "페이지 번호 범위 (0 ~ N)", 7, 1, 99),
        ]
        body = ttk.Frame(self, padding=16)
        body.pack()
        self.fields = {}
        for row, (key, label, default, lo, hi) in enumerate(fields):
            ttk.Label(body, text=label).grid(row=row, column=0, sticky="w", pady=4)
            var = tk.StringVar(value=str(default))
            spin = ttk.Spinbox(body, from_=lo, to=hi, width=6, textvariable=var)
            spin.grid(row=row, column=1, padx=(12, 6))
            ttk.Label(body, text=f"({lo} ~ {hi})", foreground="#777").grid(row=row, column=2, sticky="w")
            self.fields[key] = (var, lo, hi, label)
            if row == 0:
                spin.focus_set()
        ttk.Label(body, foreground="#555", justify="left",
                  text="생성한 입력은 화면에만 적용되며 Input.txt 는 바뀌지 않습니다.\n"
                       "파일로 남기려면 생성 후 [파일로 저장...]을 누르세요.").grid(
            row=len(fields), column=0, columnspan=3, sticky="w", pady=(10, 6))
        btns = ttk.Frame(body)
        btns.grid(row=len(fields) + 1, column=0, columnspan=3, sticky="e")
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
        data = random_input(values["frames"], values["count"], values["max_page"])
        self.destroy()
        self.on_generate(data)


def run_gui(input_path=None):
    app = PageReplacementApp(input_path)
    app.mainloop()
    return 0
