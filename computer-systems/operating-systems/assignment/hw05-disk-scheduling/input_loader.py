"""
Input.txt 읽기 및 검증

파일 형식 (과제 조건)
    1번 줄 : 트랙 개수, 헤드 위치, 현재 이동 방향(0: 우측, 1: 좌측)
    2번 줄 : 트랙 서비스 요청 순서

    예)
    50, 15, 0          # 트랙 개수, 헤드 위치, 현재 이동 방향(0: 우측, 1: 좌측)
    8, 32, 13,  19, 38, 34,  27, 3, 45

- 파일 이름은 "Input.txt" 로 고정이며, 프로그램(.py)과 같은 폴더에서 프로그램 시작 시 자동으로 읽는다.
- 컴마 또는 공백으로 구분하며, '#' 뒤의 내용(주석)과 빈 줄은 무시한다.
- 요청 순서가 여러 줄로 나뉘어 있어도 이어서 읽는다.
- 트랙 개수가 50 이면 트랙 번호는 0 ~ 49 이므로, 헤드 위치와 요청은 이 범위 안이어야 한다.
"""

import os
import random
import re

from algorithms import DiskInput, LEFT, RIGHT

INPUT_FILE_NAME = "Input.txt"
PROGRAM_DIR = os.path.dirname(os.path.abspath(__file__))


def default_input_path():
    return os.path.join(PROGRAM_DIR, INPUT_FILE_NAME)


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


def _numbers(no, line, what):
    values = []
    for token in re.split(r"[,\s]+", line):
        if not token:
            continue
        if not (token.isascii() and token.isdigit()):
            raise InputError(f"{no}번 줄: {what}는 0 이상의 정수여야 합니다. (읽은 값: {token!r})")
        values.append(int(token))
    return values


def load_input(path=None):
    """Input.txt 를 읽어 DiskInput 을 반환한다. 형식 오류 시 InputError 발생."""
    path = path or default_input_path()
    if not os.path.isfile(path):
        raise InputError(f"입력 파일을 찾을 수 없습니다: {path}")

    lines = []
    for no, line in enumerate(_read_text(path).splitlines(), 1):
        line = line.split("#", 1)[0].strip()        # 주석 제거
        if line:
            lines.append((no, line))
    if len(lines) < 2:
        raise InputError("Input.txt 는 1번 줄에 디스크 정보(트랙 개수, 헤드 위치, 이동 방향), "
                         "2번 줄에 트랙 서비스 요청 순서가 있어야 합니다.")

    # 1번 줄: 트랙 개수, 헤드 위치, 이동 방향
    no, first = lines[0]
    info = _numbers(no, first, "디스크 정보")
    if len(info) != 3:
        raise InputError(f"{no}번 줄: 디스크 정보는 '트랙 개수, 헤드 위치, 이동 방향' 3개여야 합니다. "
                         f"(읽은 값 {len(info)}개: {first})")
    track_count, head, direction = info
    if track_count < 1:
        raise InputError(f"{no}번 줄: 트랙 개수는 1 이상이어야 합니다. (읽은 값: {track_count})")
    if not 0 <= head < track_count:
        raise InputError(f"{no}번 줄: 헤드 위치 {head} 가 트랙 범위(0 ~ {track_count - 1})를 벗어났습니다.")
    if direction not in (RIGHT, LEFT):
        raise InputError(f"{no}번 줄: 이동 방향은 0(우측) 또는 1(좌측)이어야 합니다. (읽은 값: {direction})")

    # 2번 줄 이후: 트랙 서비스 요청 순서
    requests = []
    for no, line in lines[1:]:
        for track in _numbers(no, line, "트랙 번호"):
            if track >= track_count:
                raise InputError(f"{no}번 줄: 요청 트랙 {track} 이(가) 트랙 범위(0 ~ {track_count - 1})를 "
                                 f"벗어났습니다.")
            requests.append(track)
    if not requests:
        raise InputError("트랙 서비스 요청 순서가 비어 있습니다.")

    return DiskInput(track_count, head, direction, requests, path)


def save_input(path, disk):
    """과제 입력 형식으로 저장한다."""
    with open(path, "w", encoding="utf-8", newline="\r\n") as f:
        f.write(f"{disk.track_count}, {disk.head}, {disk.direction}"
                f"          # 트랙 개수, 헤드 위치, 현재 이동 방향(0: 우측, 1: 좌측)\n")
        f.write(", ".join(map(str, disk.requests)) + "\n")


def random_input(track_count, request_count, direction=None, rng=None):
    """무작위 디스크 입력 (헤드 위치와 요청은 0 ~ track_count-1, direction 이 None 이면 방향도 무작위)"""
    rng = rng or random.Random()
    head = rng.randrange(track_count)
    if direction is None:
        direction = rng.choice((RIGHT, LEFT))
    requests = [rng.randrange(track_count) for _ in range(request_count)]
    return DiskInput(track_count, head, direction, requests, None)
