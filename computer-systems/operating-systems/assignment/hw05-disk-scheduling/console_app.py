"""
콘솔 모드 - 과제 실행예제와 동일한 입출력

> Select Scheduling Algorithm (1. FCFS, 2. SSTF, 3. SCAN, 4. LOOK, 5. C-SCAN, 6. C-LOOK, 7. Exit) ? 1
차트
트랙 15
트랙  8 : 7
...
총 헤드 이동 거리 = 152
"""

from algorithms import ALGORITHMS, schedule
from formatter import format_chart, format_disk_info, format_formula
from input_loader import InputError, load_input

PROMPT = "> Select Scheduling Algorithm (1. FCFS, 2. SSTF, 3. SCAN, 4. LOOK, 5. C-SCAN, 6. C-LOOK, 7. Exit) ? "
EXIT_CHOICE = "7"


def run_console(path=None):
    try:
        disk = load_input(path)     # 프로그램 시작 시 Input.txt 자동 읽기
    except InputError as e:
        print(f"[오류] {e}")
        return 1

    print(f"입력 파일: {disk.path}")
    print(format_disk_info(disk))
    print(f"트랙 서비스 요청 ({len(disk.requests)}개) : {', '.join(map(str, disk.requests))}")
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
        if not (choice.isdigit() and 1 <= int(choice) <= len(ALGORITHMS)):
            print("1~7 사이의 번호를 입력하세요.\n")
            continue

        result = schedule(ALGORITHMS[int(choice) - 1], disk)
        print("차트")
        print(format_chart(result))
        print(format_formula(result))
        print()
