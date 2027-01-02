"""캐시 매핑과 교체 알고리즘 계산부.

화면(GUI)과 분리되어 있어 명령행에서도 쓸 수 있다.

    python cache_core.py                          # Input.txt 사용
    python cache_core.py 3 "5 0 1 0 2 3 0 2 4 3"  # 슬롯 수와 접근 순서를 직접 지정
"""
import sys
from dataclasses import dataclass, field
from pathlib import Path


@dataclass
class Slot:
    block: int
    loaded: int      # 적재 시각 (FIFO 기준)
    used: int        # 마지막 사용 시각 (LRU 기준)
    count: int = 1   # 사용 빈도 (LFU 기준)


@dataclass
class Result:
    hits: int = 0
    misses: int = 0
    history: list = field(default_factory=list)   # (블록, 슬롯별 블록 번호, 슬롯별 빈도, 적중 여부)

    @property
    def ratio(self):
        total = self.hits + self.misses
        return 100 * self.hits / total if total else 0.0

    @property
    def final(self):
        return self.history[-1][1] if self.history else []


# 교체할 슬롯을 고르는 기준: 값이 가장 작은 슬롯을 내보낸다.
VICTIM_KEY = {
    "FIFO": lambda s: s.loaded,
    "LRU": lambda s: s.used,
    "LFU": lambda s: (s.count, s.loaded),   # 빈도가 같으면 먼저 들어온 것
    "MRU": lambda s: -s.used,
}


def simulate(blocks, sets, ways, policy="FIFO", keep_count=False):
    """집합 sets개, 집합마다 슬롯 ways개인 캐시에 blocks를 차례로 요청한다.

    직접 매핑은 ways=1, 연관 매핑은 sets=1인 특수한 경우이다.
    keep_count=True이면 LFU 빈도를 블록이 교체된 뒤에도 이어서 센다.
    """
    cache = [[None] * ways for _ in range(sets)]
    total_count = {}
    result = Result()

    for now, block in enumerate(blocks):
        group = cache[block % sets]
        total_count[block] = total_count.get(block, 0) + 1
        slot = next((s for s in group if s and s.block == block), None)

        if slot:
            slot.used = now
            slot.count += 1
            result.hits += 1
        else:
            if None in group:
                position = group.index(None)
            else:
                position = group.index(min(group, key=VICTIM_KEY[policy]))
            count = total_count[block] if keep_count else 1
            group[position] = Slot(block, now, now, count)
            result.misses += 1

        flat = [s for g in cache for s in g]
        result.history.append((
            block,
            [s.block if s else None for s in flat],
            [s.count if s else None for s in flat],
            slot is not None,
        ))
    return result


def direct(slots, blocks):
    return simulate(blocks, sets=slots, ways=1)


def associative(slots, blocks, policy, keep_count=False):
    return simulate(blocks, sets=1, ways=slots, policy=policy, keep_count=keep_count)


def run(name, slots, blocks, keep_count=False):
    if name == "Direct":
        return direct(slots, blocks)
    return associative(slots, blocks, name, keep_count)


ALGORITHMS = ("Direct", "FIFO", "LRU", "LFU")


def format_log(result, show_count=False):
    lines = []
    for number, (block, state, counts, hit) in enumerate(result.history, 1):
        cells = []
        for value, count in zip(state, counts):
            if value is None:
                cells.append("-")
            else:
                cells.append(f"{value}({count})" if show_count else str(value))
        lines.append(f"[{number:02d}] {block}: {' '.join(cells)} {'H' if hit else 'M'}")
    return lines


def read_input(path):
    """첫 줄은 슬롯 수, 둘째 줄은 메모리 블록 접근 순서이다."""
    lines = Path(path).read_text(encoding="utf-8").splitlines()
    slots = int(lines[0])
    if slots < 1:
        raise ValueError("슬롯 수는 1 이상이어야 한다.")
    return slots, [int(x) for x in lines[1].split()]


def main():
    if len(sys.argv) == 3:
        slots, blocks = int(sys.argv[1]), [int(x) for x in sys.argv[2].split()]
    else:
        slots, blocks = read_input(Path(__file__).with_name("Input.txt"))
    for name in ALGORITHMS:
        result = run(name, slots, blocks)
        print(f"=== {name} ===")
        print("\n".join(format_log(result, name == "LFU")))
        print(f"Hit {result.hits}, Miss {result.misses}, Hit Ratio = {result.ratio:.0f}%\n")


if __name__ == "__main__":
    main()
