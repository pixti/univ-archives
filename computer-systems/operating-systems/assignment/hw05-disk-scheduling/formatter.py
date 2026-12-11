"""
스케줄링 결과를 텍스트로 만드는 함수 모음

- format_chart()      : 과제 출력예제와 같은 형식 (트랙 15 / 트랙  8 : 7 / ... / 총 헤드 이동 거리 = 152)
- format_formula()    : 강의자료 형식의 이동 거리 식 (이동 거리: 7 + 24 + ... = 152)
- format_detail_log() : 이동마다 그 트랙을 선택한 이유
"""

from algorithms import DIRECTION_NAMES, KIND_END, KIND_JUMP, RIGHT


def move_tag(move, disk):
    """요청이 아닌 이동(디스크 끝, 반대쪽 끝으로 이동)에 붙이는 표시"""
    if move.kind == KIND_END:
        return "마지막 트랙" if move.track == disk.last_track else "처음 트랙"
    if move.kind == KIND_JUMP:
        return "처음 트랙으로 이동" if move.track == 0 else "마지막 트랙으로 이동"
    return ""


def format_chart(result):
    """과제 출력예제 형식. 요청이 아닌 이동(SCAN, C-SCAN 의 끝 트랙)은 뒤에 (설명)을 붙인다."""
    disk = result.disk
    width = len(str(disk.last_track))
    lines = [f"트랙 {str(disk.head).rjust(width)}"]
    for m in result.moves:
        line = f"트랙 {str(m.track).rjust(width)} : {m.distance}"
        tag = move_tag(m, disk)
        if tag:
            line += f"  ({tag})"
        lines.append(line)
    lines.append(f"총 헤드 이동 거리 = {result.total_distance}")
    return "\n".join(lines)


def format_formula(result):
    return f"이동 거리: {result.formula()}"


def format_disk_info(disk):
    return (f"트랙 개수 : {disk.track_count} (트랙 0 ~ {disk.last_track}),  헤드 위치 : {disk.head},  "
            f"이동 방향 : {disk.direction} ({DIRECTION_NAMES[disk.direction]}, "
            f"트랙 {disk.last_track if disk.direction == RIGHT else 0}번 방향)")


def format_detail_log(result):
    disk = result.disk
    width = len(str(len(result.moves)))
    lines = [format_disk_info(disk),
             f"요청 순서 : {', '.join(map(str, disk.requests))}",
             f"시작 : 헤드 트랙 {disk.head}", ""]
    total = 0
    for i, m in enumerate(result.moves, 1):
        total += m.distance
        tag = move_tag(m, disk)
        target = f"트랙 {m.track}" + (f" ({tag})" if tag else "")
        lines.append(f"[{i:0{width}d}] {m.start} → {target} : 이동 {m.distance}  (누적 {total})")
        lines.append(f"     {m.note}")
    lines.append("")
    lines.append(f"처리 순서 : {' → '.join(map(str, result.service_order))}")
    lines.append(format_formula(result))
    return "\n".join(lines)
