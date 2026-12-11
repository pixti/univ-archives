"""
시뮬레이션 결과를 텍스트로 만드는 함수 모음

- format_chart()        : 과제 출력예제와 동일한 형식  ([01] 5 : 5 - - F ... Total Hit = 9, Total Fault = 11)
- format_ratio()        : 강의자료 형식의 적중률/폴트율
- format_lecture_table(): 강의자료 계산양식과 같은 표 (행 = 프레임, 열 = 요청)
- format_detail_log()   : 요청마다 교체 대상을 고른 이유
"""

from algorithms import ALGORITHM_TITLES


def page_text(page):
    return "-" if page is None else str(page)


def cell_text(result, step, slot):
    """표의 한 칸에 표시할 문자열. LFU 는 참조 횟수, Clock 은 참조 비트를 괄호로 표시 (강의자료 방식)"""
    page = step.frames[slot]
    if page is None:
        return "-"
    if step.marks is not None and result.algorithm in ("LFU", "Clock"):
        return f"{page}({step.marks[slot]})"
    return str(page)


def format_chart(result):
    """과제 출력예제 형식"""
    width_idx = max(2, len(str(result.total)))
    width_page = max(len(str(p)) for p in result.references)
    lines = []
    for s in result.steps:
        cells = " ".join(page_text(p).rjust(width_page) for p in s.frames)
        lines.append(f"[{s.index:0{width_idx}d}] {str(s.page).rjust(width_page)} : {cells} {s.result}")
    lines.append(f"Total Hit = {result.hits}, Total Fault = {result.faults}")
    return "\n".join(lines)


def format_ratio(result):
    """Hit Ratio = 9/20 = 45.0%, Miss Ratio = 11/20 = 55.0%"""
    return (f"Hit Ratio = {result.hits}/{result.total} = {result.hit_ratio:.1f}%, "
            f"Miss Ratio = {result.faults}/{result.total} = {result.fault_ratio:.1f}%")


def format_frames_after(result, n):
    frames = " ".join(page_text(p) for p in result.frames_after(n))
    return f"{n}번째 요청 후 페이지 프레임에 있는 페이지 번호 : {frames}"


def format_lecture_table(result):
    """
    강의자료 계산양식 형식의 표 (가로 = 요청 순서)
    Clock 은 다음 교체 위치(포인터)를 * 로 표시하고, 2nd Chance 는 큐 상태를 함께 표시
    """
    n = result.frame_count
    rows = [["Request"] + [str(s.page) for s in result.steps]]
    for slot in range(n):
        row = [f"Frame{slot + 1}"]
        for s in result.steps:
            text = cell_text(result, s, slot)
            if result.algorithm == "Clock" and s.pointer == slot:
                text += "*"
            row.append(text)
        rows.append(row)
    rows.append(["Result"] + [s.result for s in result.steps])

    if result.algorithm in ("FIFO", "2nd Chance"):
        # 큐: 위 = Out(먼저 나갈 페이지), 아래 = In(최근 들어온 페이지)
        for depth in range(n):
            label = "Q(Out)" if depth == 0 else ("Q(In)" if depth == n - 1 else "Q")
            row = [label]
            for s in result.steps:
                # 큐가 다 차지 않았을 때는 아래(In) 쪽부터 채워서 표시
                offset = n - len(s.queue)
                k = depth - offset
                row.append(str(s.queue[k]) if 0 <= k < len(s.queue) else "-")
            rows.append(row)

    widths = [max(len(r[c]) for r in rows) for c in range(len(rows[0]))]
    out = []
    for i, r in enumerate(rows):
        out.append(" | ".join([r[0].ljust(widths[0])] +
                              [r[c].rjust(widths[c]) for c in range(1, len(r))]))
        if i == 0 or i == n or (i == n + 1 and len(rows) > n + 2):
            out.append("-+-".join("-" * w for w in widths))
    if result.algorithm == "Clock":
        out.append("( ) = 참조 비트, * = 다음 교체 위치")
    elif result.algorithm == "LFU":
        out.append("( ) = 참조 횟수")
    return "\n".join(out)


def format_detail_log(result):
    width_idx = max(2, len(str(result.total)))
    lines = []
    for s in result.steps:
        frames = " ".join(cell_text(result, s, i) for i in range(result.frame_count))
        lines.append(f"[{s.index:0{width_idx}d}] 요청 {s.page} → {s.result}  | {frames}")
        lines.append(f"      {s.note}")
        if s.queue is not None:
            lines.append(f"      큐(Out→In): {' '.join(str(p) for p in s.queue)}")
    return "\n".join(lines)


def format_full_report(result, nth=None):
    """콘솔/저장용 전체 결과"""
    parts = [
        f"=== {ALGORITHM_TITLES[result.algorithm]} ===",
        f"Page Frame 개수 : {result.frame_count}",
        f"Page 요청 순서 ({result.total}회) : {' '.join(str(p) for p in result.references)}",
        "",
        "차트",
        format_chart(result),
        format_ratio(result),
    ]
    if nth:
        parts.append(format_frames_after(result, nth))
    return "\n".join(parts)
