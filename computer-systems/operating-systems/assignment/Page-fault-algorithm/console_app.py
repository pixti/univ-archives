"""
콘솔 모드 - 과제 실행예제와 동일한 입출력

> Select Replacement Algorithm (1. FIFO, 2. OPT, 3. LRU, 4. LFU, 5. Clock, 6. Exit) ? 1
차트
[01] 5 : 5 - - F
...
Total Hit = 9, Total Fault = 11
"""

from algorithms import MENU_ALGORITHMS, simulate
from formatter import format_chart, format_ratio
from input_loader import InputError, load_input

PROMPT = "> Select Replacement Algorithm (1. FIFO, 2. OPT, 3. LRU, 4. LFU, 5. Clock, 6. Exit) ? "
EXIT_CHOICE = "6"


def run_console(path=None):
    try:
        data = load_input(path)
    except InputError as e:
        print(f"[오류] {e}")
        return 1

    print(f"입력 파일: {data.path}")
    print(f"Page Frame 개수 : {data.frame_count}")
    print(f"Page 요청 순서 ({len(data.references)}회) : {' '.join(map(str, data.references))}")
    print()

    while True:
        try:
            choice = input(PROMPT).replace("﻿", "").strip()
        except (EOFError, KeyboardInterrupt):
            print()
            return 0

        if choice == EXIT_CHOICE:
            print("프로그램을 종료합니다.")
            return 0
        if not (choice.isdigit() and 1 <= int(choice) <= len(MENU_ALGORITHMS)):
            print("1~6 사이의 번호를 입력하세요.\n")
            continue

        result = simulate(MENU_ALGORITHMS[int(choice) - 1], data.frame_count, data.references)
        print("차트")
        print(format_chart(result))
        print(format_ratio(result))
        print()
