"""
페이지 교체 알고리즘 구현 (운영체제 과제 #4)

구현 알고리즘
    1. FIFO   : 가장 먼저 메모리에 적재된 페이지를 교체
    2. OPT    : 앞으로 가장 오랫동안 사용되지 않을 페이지를 교체 (미래 참조)
    3. LRU    : 가장 오랫동안 사용되지 않은(가장 오래전에 사용된) 페이지를 교체
    4. LFU    : 참조 횟수가 가장 적은 페이지를 교체
    5. Clock  : 원형 큐 + 참조 비트. 포인터가 가리키는 프레임의 참조 비트가
                1이면 0으로 바꾸고 다음 프레임으로, 0이면 그 프레임을 교체
    (추가) 2nd Chance : FIFO 큐에서 적중(Hit)한 페이지를 큐의 제일 뒤로 이동

강의자료 기준 세부 규칙
    - 우선 순위가 동일한 경우 FIFO 방식 (먼저 적재된 페이지를 교체)
        * OPT : 앞으로 사용되지 않는 페이지가 여러 개이면 먼저 적재된 페이지 교체
        * LFU : 참조 횟수가 같으면 먼저 적재된 페이지 교체
    - LFU 의 참조 횟수는 페이지가 적재될 때 1부터 시작하고, 교체되어 나가면 사라짐
      (다시 적재되면 1부터 다시 셈)
    - Clock 은 페이지가 적재될 때 참조 비트를 1로 설정하고,
      교체 후 포인터는 교체한 프레임의 다음 프레임(다음 교체 위치)을 가리킴
    - 빈 프레임이 있으면 위(프레임1)부터 순서대로 채움
    - 페이지가 교체될 때 새 페이지는 교체된 페이지가 있던 프레임 위치에 들어감
"""

from dataclasses import dataclass, field

# 과제 메뉴 순서 (1~5) + 강의에서 다룬 추가 알고리즘
MENU_ALGORITHMS = ["FIFO", "OPT", "LRU", "LFU", "Clock"]
EXTRA_ALGORITHMS = ["2nd Chance"]
ALL_ALGORITHMS = MENU_ALGORITHMS + EXTRA_ALGORITHMS

ALGORITHM_TITLES = {
    "FIFO": "FIFO (First In First Out)",
    "OPT": "OPT (Optimal)",
    "LRU": "LRU (Least Recently Used)",
    "LFU": "LFU (Least Frequently Used)",
    "Clock": "Clock (시계)",
    "2nd Chance": "2nd Chance (2차 기회)",
}

ALGORITHM_DESCRIPTIONS = {
    "FIFO": "가장 먼저 메모리에 적재된 페이지를 교체합니다.",
    "OPT": "앞으로 가장 오랫동안 사용되지 않을 페이지를 교체합니다. "
           "(동일하면 먼저 적재된 페이지 교체)",
    "LRU": "가장 오랫동안 사용되지 않은 페이지를 교체합니다.",
    "LFU": "참조 횟수가 가장 적은 페이지를 교체합니다. "
           "(동일하면 먼저 적재된 페이지 교체, 횟수는 적재 시 1부터)",
    "Clock": "포인터 위치부터 참조 비트를 확인하여 1이면 0으로 바꾸고 다음으로, "
             "0이면 교체합니다. (적재 시 참조 비트 1)",
    "2nd Chance": "FIFO 큐에서 적중한 페이지는 큐의 제일 뒤로 이동하고, "
                  "폴트 시 큐의 제일 앞 페이지를 교체합니다.",
}


# ---------------------------------------------------------------------------
# 결과 자료구조
# ---------------------------------------------------------------------------
@dataclass
class Step:
    """페이지 요청 하나를 처리한 결과"""
    index: int                  # 요청 순번 (1부터)
    page: int                   # 요청 페이지
    hit: bool                   # 적중 여부
    frames: list                # 처리 후 프레임 상태 (빈 프레임은 None)
    slot: int                   # 적중했거나 새로 적재된 프레임 위치 (0부터)
    victim: object = None       # 교체되어 나간 페이지 (없으면 None)
    marks: list = None          # 프레임별 보조값 (LFU: 참조 횟수, Clock: 참조 비트)
    pointer: int = None         # (Clock) 처리 후 다음 교체 위치
    queue: list = None          # (FIFO, 2nd Chance) 처리 후 큐 상태 (앞 = 먼저 나갈 페이지)
    note: str = ""              # 처리 과정 설명

    @property
    def result(self):
        return "H" if self.hit else "F"


@dataclass
class SimulationResult:
    algorithm: str
    frame_count: int
    references: list
    steps: list = field(default_factory=list)

    @property
    def total(self):
        return len(self.steps)

    @property
    def hits(self):
        return sum(1 for s in self.steps if s.hit)

    @property
    def faults(self):
        return self.total - self.hits

    @property
    def hit_ratio(self):
        return self.hits / self.total * 100 if self.total else 0.0

    @property
    def fault_ratio(self):
        return self.faults / self.total * 100 if self.total else 0.0

    def frames_after(self, n):
        """n번째 요청(1부터)을 처리한 이후의 프레임 상태"""
        return self.steps[n - 1].frames


# ---------------------------------------------------------------------------
# 공통 도우미
# ---------------------------------------------------------------------------
def _frame_name(slot):
    return f"프레임{slot + 1}"


def _fmt_frames(frames):
    return " ".join("-" if p is None else str(p) for p in frames)


def _hit_note(slot):
    return f"적중(Hit): {_frame_name(slot)}에 이미 존재"


def _fill_note(page, slot):
    return f"폴트(Fault): 빈 {_frame_name(slot)}에 {page} 적재"


def _replace_note(reason, victim, page, slot):
    return f"폴트(Fault): {reason} → {_frame_name(slot)}의 {victim} 교체, {page} 적재"


def _earliest_loaded(candidates, load_time):
    """동순위 후보 중 먼저 적재된(FIFO) 프레임 위치"""
    return min(candidates, key=lambda i: load_time[i])


# ---------------------------------------------------------------------------
# 1. FIFO
# ---------------------------------------------------------------------------
def simulate_fifo(frame_count, references):
    frames = [None] * frame_count
    queue = []      # 적재 순서대로의 프레임 위치 (앞이 가장 먼저 들어온 페이지)
    result = SimulationResult("FIFO", frame_count, list(references))

    for t, page in enumerate(references, 1):
        victim = None
        if page in frames:
            slot = frames.index(page)
            hit, note = True, _hit_note(slot)
        else:
            hit = False
            if None in frames:
                slot = frames.index(None)
                note = _fill_note(page, slot)
            else:
                slot = queue.pop(0)             # 가장 먼저 들어온 페이지
                victim = frames[slot]
                note = _replace_note(f"가장 먼저 들어온 페이지 {victim}", victim, page, slot)
            frames[slot] = page
            queue.append(slot)

        result.steps.append(Step(t, page, hit, list(frames), slot, victim,
                                 queue=[frames[i] for i in queue], note=note))
    return result


# ---------------------------------------------------------------------------
# 2. OPT (Optimal)
# ---------------------------------------------------------------------------
def simulate_opt(frame_count, references):
    frames = [None] * frame_count
    load_time = [0] * frame_count
    result = SimulationResult("OPT", frame_count, list(references))

    def next_use(page, t):
        """t번째 요청 이후 page 가 다시 요청되는 순번 (없으면 None)"""
        for k in range(t, len(references)):     # references[t] 는 (t+1)번째 요청
            if references[k] == page:
                return k + 1
        return None

    for t, page in enumerate(references, 1):
        victim = None
        if page in frames:
            slot = frames.index(page)
            hit, note = True, _hit_note(slot)
        else:
            hit = False
            if None in frames:
                slot = frames.index(None)
                note = _fill_note(page, slot)
            else:
                uses = {i: next_use(frames[i], t) for i in range(frame_count)}
                detail = ", ".join(
                    f"{frames[i]}→{'없음' if uses[i] is None else str(uses[i]) + '번째'}"
                    for i in range(frame_count))
                never = [i for i in range(frame_count) if uses[i] is None]
                if never:
                    candidates = never
                    why = "다시 사용 안 함"
                else:
                    farthest = max(uses.values())
                    candidates = [i for i in range(frame_count) if uses[i] == farthest]
                    why = "가장 늦게 사용"
                slot = _earliest_loaded(candidates, load_time)
                victim = frames[slot]
                if len(candidates) > 1:
                    names = ", ".join(str(frames[i]) for i in candidates)
                    reason = f"다음 사용 [{detail}] → {names} 모두 {why} (FIFO 정책으로 {victim})"
                else:
                    reason = f"다음 사용 [{detail}] → {victim} 이(가) {why}"
                note = _replace_note(reason, victim, page, slot)
            frames[slot] = page
            load_time[slot] = t

        result.steps.append(Step(t, page, hit, list(frames), slot, victim, note=note))
    return result


# ---------------------------------------------------------------------------
# 3. LRU
# ---------------------------------------------------------------------------
def simulate_lru(frame_count, references):
    frames = [None] * frame_count
    last_used = [0] * frame_count
    load_time = [0] * frame_count
    result = SimulationResult("LRU", frame_count, list(references))

    for t, page in enumerate(references, 1):
        victim = None
        if page in frames:
            slot = frames.index(page)
            hit, note = True, _hit_note(slot)
        else:
            hit = False
            if None in frames:
                slot = frames.index(None)
                note = _fill_note(page, slot)
            else:
                oldest = min(last_used)
                candidates = [i for i in range(frame_count) if last_used[i] == oldest]
                slot = _earliest_loaded(candidates, load_time)
                victim = frames[slot]
                detail = ", ".join(f"{frames[i]}→{last_used[i]}번째" for i in range(frame_count))
                reason = f"마지막 사용 [{detail}] → {victim} 이(가) 가장 오래전에 사용"
                note = _replace_note(reason, victim, page, slot)
            frames[slot] = page
            load_time[slot] = t
        last_used[slot] = t

        result.steps.append(Step(t, page, hit, list(frames), slot, victim, note=note))
    return result


# ---------------------------------------------------------------------------
# 4. LFU
# ---------------------------------------------------------------------------
def simulate_lfu(frame_count, references):
    frames = [None] * frame_count
    count = [0] * frame_count
    load_time = [0] * frame_count
    result = SimulationResult("LFU", frame_count, list(references))

    for t, page in enumerate(references, 1):
        victim = None
        if page in frames:
            slot = frames.index(page)
            count[slot] += 1
            hit, note = True, _hit_note(slot) + f", 참조 횟수 {count[slot] - 1}→{count[slot]}"
        else:
            hit = False
            if None in frames:
                slot = frames.index(None)
                note = _fill_note(page, slot)
            else:
                least = min(count)
                candidates = [i for i in range(frame_count) if count[i] == least]
                slot = _earliest_loaded(candidates, load_time)
                victim = frames[slot]
                detail = ", ".join(f"{frames[i]}({count[i]})" for i in range(frame_count))
                if len(candidates) > 1:
                    names = ", ".join(str(frames[i]) for i in candidates)
                    reason = (f"참조 횟수 [{detail}] → {names} 모두 {least}회로 동일 "
                              f"(FIFO 정책으로 {victim})")
                else:
                    reason = f"참조 횟수 [{detail}] → {victim} 이(가) {least}회로 가장 적음"
                note = _replace_note(reason, victim, page, slot)
            frames[slot] = page
            count[slot] = 1             # 적재 시 참조 횟수 1부터 시작
            load_time[slot] = t

        marks = [count[i] if frames[i] is not None else None for i in range(frame_count)]
        result.steps.append(Step(t, page, hit, list(frames), slot, victim,
                                 marks=marks, note=note))
    return result


# ---------------------------------------------------------------------------
# 5. Clock
# ---------------------------------------------------------------------------
def simulate_clock(frame_count, references):
    frames = [None] * frame_count
    ref_bit = [0] * frame_count
    pointer = 0                         # 다음 교체 위치
    result = SimulationResult("Clock", frame_count, list(references))

    for t, page in enumerate(references, 1):
        victim = None
        if page in frames:
            slot = frames.index(page)
            before = ref_bit[slot]
            ref_bit[slot] = 1           # 참조되면 참조 비트 1
            hit = True
            note = _hit_note(slot) + (f", 참조 비트 {before}→1" if before == 0 else ", 참조 비트 1 유지")
        else:
            hit = False
            if None in frames:
                slot = frames.index(None)
                note = _fill_note(page, slot) + " (참조 비트 1)"
            else:
                # 포인터를 돌리면서 참조 비트가 1이면 0으로 바꾸고 다음으로 이동
                passed = []
                while ref_bit[pointer] == 1:
                    ref_bit[pointer] = 0
                    passed.append(f"{frames[pointer]}(1→0)")
                    pointer = (pointer + 1) % frame_count
                slot = pointer
                victim = frames[slot]
                path = ", ".join(passed)
                reason = (f"{path} 이후 {victim}(0) 선택" if passed
                          else f"포인터 위치 {victim}(0) 선택")
                note = _replace_note(reason, victim, page, slot) + " (참조 비트 1)"
            frames[slot] = page
            ref_bit[slot] = 1           # 적재 시 참조 비트 1
            pointer = (slot + 1) % frame_count   # 교체 후 다음 교체 위치 지정

        marks = [ref_bit[i] if frames[i] is not None else None for i in range(frame_count)]
        result.steps.append(Step(t, page, hit, list(frames), slot, victim,
                                 marks=marks, pointer=pointer,
                                 note=note + f" / 다음 교체 위치: {_frame_name(pointer)}"))
    return result


# ---------------------------------------------------------------------------
# (추가) 2nd Chance - 강의자료 방식: 적중 시 큐의 제일 뒤로 이동
# ---------------------------------------------------------------------------
def simulate_second_chance(frame_count, references):
    frames = [None] * frame_count
    queue = []      # 프레임 위치의 큐 (앞 = Out 쪽, 뒤 = In 쪽)
    result = SimulationResult("2nd Chance", frame_count, list(references))

    for t, page in enumerate(references, 1):
        victim = None
        if page in frames:
            slot = frames.index(page)
            queue.remove(slot)
            queue.append(slot)          # 적중한 페이지는 큐의 제일 뒤로
            hit, note = True, _hit_note(slot) + " → 큐의 제일 뒤로 이동"
        else:
            hit = False
            if None in frames:
                slot = frames.index(None)
                note = _fill_note(page, slot)
            else:
                slot = queue.pop(0)     # 큐의 제일 앞 페이지 교체
                victim = frames[slot]
                note = _replace_note(f"큐의 제일 앞 페이지 {victim}", victim, page, slot)
            frames[slot] = page
            queue.append(slot)

        result.steps.append(Step(t, page, hit, list(frames), slot, victim,
                                 queue=[frames[i] for i in queue], note=note))
    return result


_SIMULATORS = {
    "FIFO": simulate_fifo,
    "OPT": simulate_opt,
    "LRU": simulate_lru,
    "LFU": simulate_lfu,
    "Clock": simulate_clock,
    "2nd Chance": simulate_second_chance,
}


def simulate(algorithm, frame_count, references):
    """알고리즘 이름으로 시뮬레이션을 수행한다."""
    if algorithm not in _SIMULATORS:
        raise ValueError(f"알 수 없는 알고리즘: {algorithm}")
    if frame_count < 1:
        raise ValueError("프레임 개수는 1 이상이어야 합니다.")
    return _SIMULATORS[algorithm](frame_count, list(references))
