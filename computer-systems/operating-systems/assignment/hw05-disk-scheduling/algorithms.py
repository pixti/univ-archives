"""
디스크 스케줄링 알고리즘 구현 (운영체제 과제 #5)

구현 알고리즘
    1. FCFS   : 요청이 들어온 순서대로 처리
    2. SSTF   : 현재 헤드 위치에서 탐색 거리가 가장 짧은 요청부터 처리
    3. SCAN   : 이동 방향의 요청을 처리하며 마지막 트랙까지 이동한 후, 반대 방향으로 이동하며 처리
    4. LOOK   : 이동 방향의 요청을 처리하고, 그 방향에 요청이 없으면 즉시 반대 방향으로 이동하며 처리
    5. C-SCAN : 한쪽 방향으로만 처리. 마지막 트랙까지 이동한 후 처음 트랙으로 이동하여 다시 같은 방향으로 처리
    6. C-LOOK : 한쪽 방향으로만 처리. 마지막 요청을 처리한 후 반대쪽 끝 요청으로 이동하여 다시 같은 방향으로 처리

강의자료 / 과제 조건 기준 세부 규칙
    - 트랙 개수가 N 이면 트랙 번호는 0 ~ N-1
    - 이동 방향 0 = 우측(트랙 번호 증가, N-1 방향), 1 = 좌측(트랙 번호 감소, 0 방향)
    - 헤드 이동 거리 = |이동 전 트랙 - 이동 후 트랙| 의 합
    - SSTF 에서 거리가 같은 요청이 여러 개이면 먼저 들어온 요청을 우선 (과제 조건)
    - SCAN / C-SCAN 은 이동 방향의 마지막 트랙(N-1 또는 0)까지 이동하며 그 거리도 포함
    - C-SCAN 의 반대쪽 끝으로 돌아가는 이동 거리(예: 29 → 0 = 29)도 포함 (강의자료: 56)
    - 헤드 위치와 같은 트랙의 요청은 이동 거리 0 으로 가장 먼저 처리
    - 같은 트랙 요청이 여러 개이면 먼저 들어온 요청부터 처리
"""

from dataclasses import dataclass, field

ALGORITHMS = ["FCFS", "SSTF", "SCAN", "LOOK", "C-SCAN", "C-LOOK"]

RIGHT, LEFT = 0, 1
DIRECTION_NAMES = {RIGHT: "우측", LEFT: "좌측"}

ALGORITHM_TITLES = {
    "FCFS": "FCFS (First Come First Served)",
    "SSTF": "SSTF (Shortest Seek Time First)",
    "SCAN": "SCAN (Elevator)",
    "LOOK": "LOOK",
    "C-SCAN": "C-SCAN (Circular SCAN)",
    "C-LOOK": "C-LOOK (Circular LOOK)",
}

ALGORITHM_DESCRIPTIONS = {
    "FCFS": "먼저 온 요청부터 순서대로 처리합니다. (이동 방향 사용 안 함)",
    "SSTF": "현재 헤드에서 가장 가까운 요청부터 처리합니다. (이동 방향 사용 안 함)",
    "SCAN": "이동 방향의 요청을 처리하며 마지막 트랙까지 이동한 후, 반대 방향으로 이동하며 처리합니다.",
    "LOOK": "이동 방향의 요청을 처리하고, 그 방향에 요청이 없으면 즉시 반대 방향으로 이동하며 처리합니다.",
    "C-SCAN": "한쪽 방향으로만 처리합니다. 마지막 트랙까지 이동한 후 처음 트랙으로 이동하여 다시 처리합니다.",
    "C-LOOK": "한쪽 방향으로만 처리합니다. 마지막 요청 처리 후 반대쪽 끝 요청으로 이동하여 다시 처리합니다.",
}

# SSTF 동일 거리 처리 정책
TIE_FIRST_COME = "first"        # 먼저 들어온 요청 우선 (과제 조건, 기본값)
TIE_LOWER_TRACK = "lower"       # 트랙 번호가 작은 요청 우선 (강의자료 예제 정답 25 의 방식)

# 이동 종류
KIND_REQUEST = "request"        # 요청 트랙 처리
KIND_END = "end"                # 요청이 아닌 디스크 끝(0 또는 N-1)까지 이동 (SCAN, C-SCAN)
KIND_JUMP = "jump"              # 반대쪽 끝 트랙으로 이동 (C-SCAN)


@dataclass
class DiskInput:
    track_count: int            # 트랙 개수 (트랙 번호 0 ~ track_count-1)
    head: int                   # 헤드 위치
    direction: int              # 0: 우측, 1: 좌측
    requests: list              # 트랙 서비스 요청 순서
    path: str = None            # 읽은 파일 경로 (랜덤 생성이면 None)

    @property
    def last_track(self):
        return self.track_count - 1


@dataclass
class Move:
    """헤드 이동 1회"""
    start: int                  # 이동 전 트랙
    track: int                  # 이동 후 트랙
    kind: str = KIND_REQUEST
    request_index: int = None   # 처리한 요청의 순번 (0부터, 요청이 아니면 None)
    wrap: bool = False          # C-SCAN / C-LOOK 의 반대쪽으로 돌아가는 이동
    note: str = ""              # 이 트랙을 선택한 이유

    @property
    def distance(self):
        return abs(self.track - self.start)

    @property
    def is_request(self):
        return self.kind == KIND_REQUEST


@dataclass
class ScheduleResult:
    algorithm: str
    disk: DiskInput
    moves: list = field(default_factory=list)

    @property
    def total_distance(self):
        return sum(m.distance for m in self.moves)

    @property
    def service_order(self):
        """요청을 처리한 순서 (트랙 번호)"""
        return [m.track for m in self.moves if m.is_request]

    @property
    def path(self):
        """헤드가 지나간 트랙 (시작 위치 포함)"""
        return [self.disk.head] + [m.track for m in self.moves]

    def formula(self):
        """강의자료 형식의 이동 거리 식: 1 + 3 + 3 + ... = 50 (거리 0 인 항목은 생략)"""
        terms = [str(m.distance) for m in self.moves if m.distance > 0]
        return f"{' + '.join(terms) if terms else '0'} = {self.total_distance}"


# ---------------------------------------------------------------------------
# 공통 도우미
# ---------------------------------------------------------------------------
class _Scheduler:
    """요청 목록과 헤드 위치를 관리하며 이동 기록을 남긴다."""

    def __init__(self, algorithm, disk):
        self.result = ScheduleResult(algorithm, disk)
        self.disk = disk
        self.pos = disk.head
        self.pending = list(enumerate(disk.requests))       # (요청 순번, 트랙)

    def serve(self, item, note):
        idx, track = item
        self.pending.remove(item)
        self.result.moves.append(Move(self.pos, track, KIND_REQUEST, idx, note=note))
        self.pos = track

    def move_to(self, track, kind, note, wrap=False):
        self.result.moves.append(Move(self.pos, track, kind, wrap=wrap, note=note))
        self.pos = track

    def ahead(self, direction):
        """현재 위치에서 direction 방향(현재 위치 포함)에 있는 요청을 가까운 순서로"""
        if direction == RIGHT:
            items = [p for p in self.pending if p[1] >= self.pos]
            return sorted(items, key=lambda p: (p[1], p[0]))
        items = [p for p in self.pending if p[1] <= self.pos]
        return sorted(items, key=lambda p: (-p[1], p[0]))

    def sweep(self, direction, label):
        """direction 방향으로 가며 그 방향의 요청을 모두 처리"""
        for item in self.ahead(direction):
            self.serve(item, f"{label}: {DIRECTION_NAMES[direction]} 방향으로 이동하며 가장 가까운 요청 "
                             f"트랙 {item[1]} 처리 ({_order_text(item[0])})")


def _order_text(idx):
    return f"{idx + 1}번째 요청"


def _end_track(disk, direction):
    return disk.last_track if direction == RIGHT else 0


def _opposite(direction):
    return LEFT if direction == RIGHT else RIGHT


# ---------------------------------------------------------------------------
# 1. FCFS
# ---------------------------------------------------------------------------
def schedule_fcfs(disk):
    s = _Scheduler("FCFS", disk)
    while s.pending:
        item = s.pending[0]
        s.serve(item, f"요청 순서대로 {_order_text(item[0])} 트랙 {item[1]} 처리")
    return s.result


# ---------------------------------------------------------------------------
# 2. SSTF
# ---------------------------------------------------------------------------
def schedule_sstf(disk, tie=TIE_FIRST_COME):
    s = _Scheduler("SSTF", disk)
    while s.pending:
        nearest = min(abs(t - s.pos) for _, t in s.pending)
        candidates = [p for p in s.pending if abs(p[1] - s.pos) == nearest]
        if tie == TIE_LOWER_TRACK:
            item = min(candidates, key=lambda p: (p[1], p[0]))
        else:
            item = min(candidates, key=lambda p: p[0])      # 먼저 들어온 요청
        detail = ", ".join(f"{t}→{abs(t - s.pos)}" for _, t in sorted(s.pending, key=lambda p: p[0]))
        note = f"남은 요청까지 거리 [{detail}] → 최단 거리 {nearest}"
        tracks = sorted({t for _, t in candidates})
        if len(tracks) > 1:
            rule = "먼저 들어온 요청 우선" if tie == TIE_FIRST_COME else "트랙 번호가 작은 요청 우선"
            note += f": 트랙 {', '.join(map(str, tracks))} 거리 동일 → {rule}으로 트랙 {item[1]}"
        else:
            note += f": 트랙 {item[1]}"
        s.serve(item, note + f" ({_order_text(item[0])})")
    return s.result


# ---------------------------------------------------------------------------
# 3. SCAN / 4. LOOK
# ---------------------------------------------------------------------------
def _schedule_elevator(name, disk, to_end):
    s = _Scheduler(name, disk)
    direction = disk.direction
    s.sweep(direction, "1차")
    if to_end:
        end = _end_track(disk, direction)
        if s.pos != end:
            s.move_to(end, KIND_END, f"{DIRECTION_NAMES[direction]} 방향의 요청을 모두 처리 → "
                                     f"{'마지막' if direction == RIGHT else '처음'} 트랙 {end}까지 이동")
    # LOOK: 이동 방향에 요청이 없으면 끝까지 가지 않고 즉시 반대 방향으로
    if s.pending:
        back = _opposite(direction)
        s.sweep(back, f"방향 전환 후({DIRECTION_NAMES[back]})")
    return s.result


def schedule_scan(disk):
    return _schedule_elevator("SCAN", disk, to_end=True)


def schedule_look(disk):
    return _schedule_elevator("LOOK", disk, to_end=False)


# ---------------------------------------------------------------------------
# 5. C-SCAN / 6. C-LOOK
# ---------------------------------------------------------------------------
def schedule_cscan(disk):
    s = _Scheduler("C-SCAN", disk)
    direction = disk.direction
    s.sweep(direction, "1차")
    end = _end_track(disk, direction)
    if s.pos != end:
        s.move_to(end, KIND_END, f"{DIRECTION_NAMES[direction]} 방향의 요청을 모두 처리 → "
                                 f"{'마지막' if direction == RIGHT else '처음'} 트랙 {end}까지 이동")
    if s.pending:
        start = _end_track(disk, _opposite(direction))
        first = s.ahead(_opposite(direction))
        # 돌아간 끝 트랙에 요청이 있으면 그 이동이 곧 요청 처리
        at_start = [p for p in s.pending if p[1] == start]
        if at_start:
            item = min(at_start, key=lambda p: p[0])
            s.pending.remove(item)
            s.result.moves.append(Move(s.pos, start, KIND_REQUEST, item[0], wrap=True,
                                       note=f"{'처음' if direction == RIGHT else '마지막'} 트랙 {start}으로 이동, "
                                            f"트랙 {start} 요청 처리 ({_order_text(item[0])})"))
            s.pos = start
        else:
            s.move_to(start, KIND_JUMP, f"{'처음' if direction == RIGHT else '마지막'} 트랙 {start}으로 이동 "
                                        f"(남은 요청 {len(first)}개를 같은 방향으로 처리하기 위해)", wrap=True)
        s.sweep(direction, f"2차")
    return s.result


def schedule_clook(disk):
    s = _Scheduler("C-LOOK", disk)
    direction = disk.direction
    s.sweep(direction, "1차")
    if s.pending:
        # 반대쪽 끝(시작 위치에 가까운 쪽)의 요청으로 이동
        if direction == RIGHT:
            item = min(s.pending, key=lambda p: (p[1], p[0]))
        else:
            item = min(s.pending, key=lambda p: (-p[1], p[0]))
        s.pending.remove(item)
        s.result.moves.append(Move(s.pos, item[1], KIND_REQUEST, item[0], wrap=True,
                                   note=f"{DIRECTION_NAMES[direction]} 방향의 마지막 요청 처리 후 → 남은 요청 중 "
                                        f"{'가장 작은' if direction == RIGHT else '가장 큰'} 트랙 {item[1]}로 이동하여 처리 "
                                        f"({_order_text(item[0])})"))
        s.pos = item[1]
        s.sweep(direction, "2차")
    return s.result


_SCHEDULERS = {
    "FCFS": schedule_fcfs,
    "SSTF": schedule_sstf,
    "SCAN": schedule_scan,
    "LOOK": schedule_look,
    "C-SCAN": schedule_cscan,
    "C-LOOK": schedule_clook,
}


def schedule(algorithm, disk, sstf_tie=TIE_FIRST_COME):
    """알고리즘 이름으로 스케줄링을 수행한다."""
    if algorithm not in _SCHEDULERS:
        raise ValueError(f"알 수 없는 알고리즘: {algorithm}")
    if algorithm == "SSTF":
        return schedule_sstf(disk, sstf_tie)
    return _SCHEDULERS[algorithm](disk)
