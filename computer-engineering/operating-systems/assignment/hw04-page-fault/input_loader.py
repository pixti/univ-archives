"""
Input.txt 읽기 및 검증

파일 형식 (과제 조건)
    1번 줄 : Page Frame 개수
    2번 줄 : Page 요청 순서 (공백 또는 컴마로 구분)

    예)
    3
    5 0 1 0 2 3 0 2 4 3 3 2 0 2 1 2 7 0 1 1

- 파일 이름은 "Input.txt" 로 고정이며, 프로그램(.py)과 같은 폴더에서 읽는다.
- 빈 줄은 무시하고, 요청 순서가 여러 줄로 나뉘어 있어도 이어서 읽는다.
"""

import os
import re
from dataclasses import dataclass

INPUT_FILE_NAME = "Input.txt"
PROGRAM_DIR = os.path.dirname(os.path.abspath(__file__))


def default_input_path():
    return os.path.join(PROGRAM_DIR, INPUT_FILE_NAME)


@dataclass
class InputData:
    frame_count: int
    references: list
    path: str


class InputError(Exception):
    """입력 파일 형식 오류"""


def _read_text(path):
    # 메모장 등에서 저장한 UTF-8(BOM 포함) / ANSI(cp949) 모두 처리
    with open(path, "rb") as f:
        raw = f.read()
    for encoding in ("utf-8-sig", "cp949"):
        try:
            return raw.decode(encoding)
        except UnicodeDecodeError:
            continue
    raise InputError("파일 인코딩을 읽을 수 없습니다. (UTF-8 또는 ANSI 로 저장하세요)")


def load_input(path=None):
    """Input.txt 를 읽어 InputData 를 반환한다. 형식 오류 시 InputError 발생."""
    path = path or default_input_path()
    if not os.path.isfile(path):
        raise InputError(f"입력 파일을 찾을 수 없습니다: {path}")

    lines = [(no, line.strip()) for no, line in enumerate(_read_text(path).splitlines(), 1)]
    lines = [(no, line) for no, line in lines if line]
    if len(lines) < 2:
        raise InputError("Input.txt 는 1번 줄에 프레임 개수, 2번 줄에 페이지 요청 순서가 있어야 합니다.")

    # 1번 줄: 프레임 개수
    no, first = lines[0]
    try:
        frame_count = int(first)
    except ValueError:
        raise InputError(f"{no}번 줄: 프레임 개수는 정수여야 합니다. (읽은 값: {first!r})") from None
    if frame_count < 1:
        raise InputError(f"{no}번 줄: 프레임 개수는 1 이상이어야 합니다. (읽은 값: {frame_count})")

    # 2번 줄 이후: 페이지 요청 순서
    references = []
    for no, line in lines[1:]:
        for token in re.split(r"[,\s]+", line):
            if not token:
                continue
            if not (token.isascii() and token.isdigit()):
                raise InputError(f"{no}번 줄: 페이지 번호는 0 이상의 정수여야 합니다. (읽은 값: {token!r})")
            references.append(int(token))
    if not references:
        raise InputError("페이지 요청 순서가 비어 있습니다.")

    return InputData(frame_count, references, path)


def save_input(path, frame_count, references):
    """과제 입력 형식(1번 줄: 프레임 개수, 2번 줄: 요청 순서)으로 저장한다."""
    with open(path, "w", encoding="utf-8", newline="\r\n") as f:
        f.write(f"{frame_count}\n{' '.join(map(str, references))}\n")


def random_input(frame_count, request_count, max_page, rng=None):
    """0 ~ max_page 범위의 페이지 요청을 무작위로 만든다. (파일로 저장되지 않은 InputData, path=None)"""
    import random
    rng = rng or random.Random()
    references = [rng.randint(0, max_page) for _ in range(request_count)]
    return InputData(frame_count, references, None)
