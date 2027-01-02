from tkinter import ttk


def set_colored_text(container, black_text, blue_text):
    """container 안에 '검은 글자 [파란 글자]' 형태로 표시하고 container를 돌려준다."""
    labels = container.winfo_children()
    if not labels:
        labels = [ttk.Label(container), ttk.Label(container, foreground="blue"), ttk.Label(container, text="]")]
        for label in labels:
            label.pack(side="left")
    labels[0].config(text=black_text)
    labels[1].config(text=blue_text)
    return container
