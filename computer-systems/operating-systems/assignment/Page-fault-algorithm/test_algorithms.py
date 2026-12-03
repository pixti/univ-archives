"""
강의자료 예제 및 온라인 문제 정답으로 알고리즘을 검증하는 테스트

실행: python -m unittest test_algorithms -v
"""

import unittest

from algorithms import simulate

LECTURE_REFS = [1, 2, 3, 4, 1, 3, 2, 1, 2, 3, 4, 5]          # 강의자료 예제 (프레임 3개)
BELADY_REFS = [1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5]           # 벨라디 이상현상 예제
ASSIGNMENT_REFS = [5, 0, 1, 0, 2, 3, 0, 2, 4, 3, 3, 2, 0, 2, 1, 2, 7, 0, 1, 1]
PROBLEM1_REFS = [1, 2, 3, 4, 2, 1, 5, 6, 2, 1, 2, 3, 7, 6, 3, 4, 1, 2, 3, 6]
PROBLEM2_REFS = [2, 1, 5, 2, 4, 5, 3, 2, 5, 1, 2, 6, 7, 2, 6, 3, 2, 1, 4, 2]

_ = None


def columns(rows):
    """강의자료 표(행 = 프레임)를 요청별 프레임 상태(열) 리스트로 변환"""
    return [list(col) for col in zip(*rows)]


class LectureSlideExamples(unittest.TestCase):
    """운영체제 - 9. 페이지 교체 알고리즘 (참조 1 2 3 4 1 3 2 1 2 3 4 5, 프레임 3개)"""

    def check_frames(self, alg, rows, faults):
        r = simulate(alg, 3, LECTURE_REFS)
        self.assertEqual([s.frames for s in r.steps], columns(rows))
        self.assertEqual(r.faults, faults)
        self.assertEqual(r.hits, 12 - faults)
        return r

    def test_fifo(self):
        self.check_frames("FIFO", [
            [1, 1, 1, 4, 4, 4, 4, 4, 4, 3, 3, 3],
            [_, 2, 2, 2, 1, 1, 1, 1, 1, 1, 4, 4],
            [_, _, 3, 3, 3, 3, 2, 2, 2, 2, 2, 5],
        ], 9)

    def test_opt(self):
        self.check_frames("OPT", [
            [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 4, 4],
            [_, 2, 2, 4, 4, 4, 2, 2, 2, 2, 2, 2],
            [_, _, 3, 3, 3, 3, 3, 3, 3, 3, 3, 5],
        ], 7)

    def test_lru(self):
        self.check_frames("LRU", [
            [1, 1, 1, 4, 4, 4, 2, 2, 2, 2, 2, 5],
            [_, 2, 2, 2, 1, 1, 1, 1, 1, 1, 4, 4],
            [_, _, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3],
        ], 8)

    def test_lfu_with_counts(self):
        r = self.check_frames("LFU", [
            [1, 1, 1, 4, 4, 4, 2, 2, 2, 2, 2, 2],
            [_, 2, 2, 2, 1, 1, 1, 1, 1, 1, 4, 5],
            [_, _, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3],
        ], 8)
        counts = columns([
            [1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2],
            [_, 1, 1, 1, 1, 1, 1, 2, 2, 2, 1, 1],
            [_, _, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3],
        ])
        self.assertEqual([s.marks for s in r.steps], counts)

    def test_second_chance_queue_and_frames(self):
        r = self.check_frames("2nd Chance", [
            [1, 1, 1, 4, 4, 4, 2, 2, 2, 2, 2, 5],
            [_, 2, 2, 2, 1, 1, 1, 1, 1, 1, 4, 4],
            [_, _, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3],
        ], 8)
        # 큐 상태 (Out → In)
        self.assertEqual([s.queue for s in r.steps], [
            [1], [1, 2], [1, 2, 3], [2, 3, 4], [3, 4, 1], [4, 1, 3],
            [1, 3, 2], [3, 2, 1], [3, 1, 2], [1, 2, 3], [2, 3, 4], [3, 4, 5],
        ])

    def test_clock_with_reference_bits_and_pointer(self):
        r = self.check_frames("Clock", [
            [1, 1, 1, 4, 4, 4, 4, 4, 4, 3, 3, 3],
            [_, 2, 2, 2, 1, 1, 1, 1, 1, 1, 4, 4],
            [_, _, 3, 3, 3, 3, 2, 2, 2, 2, 2, 5],
        ], 9)
        bits = columns([
            [1, 1, 1, 1, 1, 1, 0, 0, 0, 1, 0, 0],
            [_, 1, 1, 0, 1, 1, 0, 1, 1, 1, 1, 1],
            [_, _, 1, 0, 0, 1, 1, 1, 1, 1, 0, 1],
        ])
        self.assertEqual([s.marks for s in r.steps], bits)
        # 다음 교체 위치 (초록색 칸, 0 = 프레임1)
        self.assertEqual([s.pointer for s in r.steps], [1, 2, 0, 1, 2, 2, 0, 0, 0, 1, 2, 0])

    def test_belady_anomaly_fifo(self):
        self.assertEqual(simulate("FIFO", 3, BELADY_REFS).faults, 9)
        self.assertEqual(simulate("FIFO", 4, BELADY_REFS).faults, 10)


class AssignmentExample(unittest.TestCase):
    """과제 PDF 출력 예제 (FIFO) 및 예제 1의 Clock 힌트"""

    def test_fifo_matches_assignment_output(self):
        r = simulate("FIFO", 3, ASSIGNMENT_REFS)
        expected = columns([
            [5, 5, 5, 5, 2, 2, 2, 2, 4, 4, 4, 4, 4, 4, 4, 4, 7, 7, 7, 7],
            [_, 0, 0, 0, 0, 3, 3, 3, 3, 3, 3, 2, 2, 2, 2, 2, 2, 0, 0, 0],
            [_, _, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1],
        ])
        self.assertEqual([s.frames for s in r.steps], expected)
        self.assertEqual("".join(s.result for s in r.steps), "FFFHFFFHFHHFHHFHFFHH")
        self.assertEqual((r.hits, r.faults), (9, 11))

    def test_clock_pointer_matches_example(self):
        r = simulate("Clock", 3, ASSIGNMENT_REFS)
        # 예제 1, 시계 페이지 교체 알고리즘 슬라이드의 초록색 칸 (다음 교체 위치)
        self.assertEqual([s.pointer + 1 for s in r.steps],
                         [2, 3, 1, 1, 2, 3, 1, 1, 2, 2, 2, 1, 3, 3, 2, 2, 3, 1, 1, 1])
        # "0(1→0), 2(1→0), 1(1→0) 이후, 0(0) → 7(1) 교체됨"
        s17 = r.steps[16]
        self.assertEqual((s17.page, s17.victim), (7, 0))
        self.assertIn("0(1→0), 2(1→0), 1(1→0) 이후 0(0)", s17.note)


class OnlineProblemAnswers(unittest.TestCase):
    """온라인 수업 - 페이지 폴트 계산 정답 (프레임 4개, Fault / Hit / 15번째 요청 후 프레임)"""

    def check(self, refs, answers, ordered=True):
        for alg, (faults, hits, frame15) in answers.items():
            with self.subTest(algorithm=alg):
                r = simulate(alg, 4, refs)
                self.assertEqual((r.faults, r.hits), (faults, hits))
                if ordered:
                    self.assertEqual(r.frames_after(15), frame15)
                else:
                    self.assertEqual(sorted(r.frames_after(15)), sorted(frame15))

    def test_problem1(self):
        # 문제 1 정답표는 프레임1~4 순서로 적혀 있음 → 위치까지 비교
        self.check(PROBLEM1_REFS, {
            "FIFO": (16, 4, [3, 7, 6, 1]),
            "OPT": (9, 11, [1, 7, 3, 6]),
            "LRU": (13, 7, [6, 2, 3, 7]),
            "LFU": (12, 8, [1, 2, 6, 3]),
            "2nd Chance": (13, 7, [6, 2, 3, 7]),
            "Clock": (16, 4, [3, 7, 6, 1]),
        })

    def test_problem2(self):
        # 문제 2 정답표의 15th Frame 은 일부가 정렬 순서/최근 사용 순서로 적혀 있어
        # (예: OPT "2 3 6 7", LRU "1 7 2 6") 프레임 위치가 아닌 페이지 집합으로 비교
        self.check(PROBLEM2_REFS, ordered=False, answers={
            "FIFO": (13, 7, [7, 2, 1, 6]),
            "OPT": (9, 11, [2, 3, 6, 7]),
            "LRU": (11, 9, [1, 7, 2, 6]),
            "LFU": (11, 9, [2, 5, 6, 7]),
            "2nd Chance": (11, 9, [1, 7, 2, 6]),
            "Clock": (12, 8, [7, 2, 6, 1]),
        })


if __name__ == "__main__":
    unittest.main(verbosity=2)
