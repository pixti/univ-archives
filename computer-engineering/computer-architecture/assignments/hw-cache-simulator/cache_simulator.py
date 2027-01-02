"""캐시 적중률 시뮬레이터 (tkinter 화면). 계산은 cache_core.py가 맡는다."""
import tkinter as tk
from pathlib import Path
from tkinter import messagebox, scrolledtext

from cache_core import ALGORITHMS, format_log, read_input, run

INPUT_FILE = Path(__file__).with_name("Input.txt")
FONT = "Malgun Gothic"


class CacheSimulatorApp:
    def __init__(self, root):
        self.root = root
        self.slots, self.blocks = 4, []
        self.algorithm = tk.StringVar(value="Direct")
        self.keep_count = tk.BooleanVar(value=False)
        root.title("캐시 적중률 시뮬레이터")
        root.geometry("920x650")
        root.resizable(False, False)
        self._build()
        self.reload()

    def _build(self):
        info = tk.LabelFrame(self.root, text="입력 데이터 (Input.txt)", padx=10, pady=5)
        info.pack(fill="x", padx=15, pady=10)
        self.info_label = tk.Label(info, font=(FONT, 10), justify="left")
        self.info_label.pack(anchor="w")

        bar = tk.Frame(self.root)
        bar.pack(fill="x", padx=15)
        for name in ALGORITHMS:
            tk.Radiobutton(bar, text=name, variable=self.algorithm, value=name).pack(side="left", padx=4)
        tk.Checkbutton(bar, text="LFU 빈도를 교체 후에도 누적", variable=self.keep_count).pack(side="left", padx=12)
        tk.Button(bar, text="시뮬레이션 실행", command=self.execute).pack(side="right", padx=5)
        tk.Button(bar, text="파일 다시 읽기", command=self.reload).pack(side="right", padx=5)

        body = tk.Frame(self.root)
        body.pack(fill="both", expand=True, padx=15, pady=10)
        # 그래프를 먼저 배치해 폭을 확보한다.
        graph = tk.LabelFrame(body, text="적중률 비교", width=360)
        graph.pack(side="right", fill="y", padx=(10, 0))
        graph.pack_propagate(False)
        self.canvas = tk.Canvas(graph, bg="white")
        self.canvas.pack(fill="both", expand=True, padx=5, pady=5)
        self.output = scrolledtext.ScrolledText(body, font=("Courier New", 11))
        self.output.pack(side="left", fill="both", expand=True)

    def reload(self):
        try:
            self.slots, self.blocks = read_input(INPUT_FILE)
        except (OSError, ValueError, IndexError) as error:
            messagebox.showerror("입력 오류", f"Input.txt를 읽지 못했습니다.\n{error}")
            return
        order = " ".join(map(str, self.blocks))
        self.info_label.config(text=f"캐시 슬롯 수: {self.slots}\n메모리 접근 순서: {order}")
        self.execute()

    def execute(self):
        name = self.algorithm.get()
        result = run(name, self.slots, self.blocks, self.keep_count.get())
        text = "\n".join(
            [f"=== {name} ===", *format_log(result, name == "LFU"), "",
             f"Hit {result.hits}, Miss {result.misses}, Hit Ratio = {result.ratio:.0f}%"])
        self.output.delete("1.0", tk.END)
        self.output.insert(tk.END, text)
        self._draw(name)

    def _draw(self, selected):
        c, bottom = self.canvas, 260
        c.delete("all")
        for percent in (0, 50, 100):
            y = bottom - 2 * percent
            c.create_line(45, y, 335, y, fill="#d0d7de")
            c.create_text(24, y, text=f"{percent}%", font=(FONT, 9))
        for i, name in enumerate(ALGORITHMS):
            ratio = run(name, self.slots, self.blocks, self.keep_count.get()).ratio
            x, top = 65 + 68 * i, bottom - 2 * ratio
            c.create_rectangle(x, top, x + 42, bottom,
                               fill="#1a73e8" if name == selected else "#b0bec5", outline="")
            c.create_text(x + 21, top - 10, text=f"{ratio:.0f}%", font=(FONT, 9, "bold"))
            c.create_text(x + 21, bottom + 14, text=name, font=(FONT, 9))


if __name__ == "__main__":
    window = tk.Tk()
    CacheSimulatorApp(window)
    window.mainloop()
