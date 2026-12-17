"""
강의자료 예제 및 과제 출력예제로 알고리즘을 검증하는 테스트

실행: python -m unittest test_algorithms -v
"""

import os
import tempfile
import unittest

from algorithms import (ALGORITHMS, KIND_END, KIND_JUMP, LEFT, RIGHT, TIE_LOWER_TRACK, DiskInput,
                        schedule)
from formatter import format_chart
from input_loader import InputError, load_input

# 강의자료: 트랙 30개, 헤드 5, 우측, 요청 5, 9, 18, 3, 12, 14, 24, 6, 22
LECTURE = DiskInput(30, 5, RIGHT, [5, 9, 18, 3, 12, 14, 24, 6, 22])
# 과제 Input.txt: 50, 15, 0 / 8, 32, 13, 19, 38, 34, 27, 3, 45
ASSIGNMENT = DiskInput(50, 15, RIGHT, [8, 32, 13, 19, 38, 34, 27, 3, 45])


def distances(result):
    """거리 0 인 이동을 뺀 이동 거리 목록 (강의자료의 '이동 거리' 식과 같은 형태)"""
    return [m.distance for m in result.moves if m.distance > 0]


class LectureExamples(unittest.TestCase):
    """운영체제 - 11. 디스크 스케줄링 슬라이드의 Seek Time 과 이동 거리 식"""

    def check(self, alg, total, terms, path=None, **kw):
        r = schedule(alg, LECTURE, **kw)
        self.assertEqual(r.total_distance, total)
        self.assertEqual(distances(r), terms)
        if path:
            self.assertEqual(r.path, path)
        return r

    def test_fcfs_83(self):
        self.check("FCFS", 83, [4, 9, 15, 9, 2, 10, 18, 16])

    def test_sstf_first_come_40(self):
        # 과제 조건(먼저 들어온 요청 우선): 6 에서 3, 9 거리 동일 → 먼저 들어온 9
        # 강의자료 "※ 9를 먼저 서비스하는 경우: 5 6 9 12 14 18 22 24 3 → 40"
        self.check("SSTF", 40, [1, 3, 3, 2, 4, 4, 2, 21], [5, 5, 6, 9, 12, 14, 18, 22, 24, 3])

    def test_sstf_lower_track_25(self):
        # 강의자료 예제 정답 25 (3 을 먼저 선택)
        self.check("SSTF", 25, [1, 3, 6, 3, 2, 4, 4, 2], sstf_tie=TIE_LOWER_TRACK)

    def test_scan_50(self):
        r = self.check("SCAN", 50, [1, 3, 3, 2, 4, 4, 2, 5, 26])
        self.assertEqual([m.kind for m in r.moves].count(KIND_END), 1)      # 24 → 29 (끝 트랙)

    def test_look_40(self):
        self.check("LOOK", 40, [1, 3, 3, 2, 4, 4, 2, 21])

    def test_cscan_56(self):
        r = self.check("C-SCAN", 56, [1, 3, 3, 2, 4, 4, 2, 5, 29, 3],
                       [5, 5, 6, 9, 12, 14, 18, 22, 24, 29, 0, 3])
        self.assertEqual([m.kind for m in r.moves][-3:], [KIND_END, KIND_JUMP, "request"])

    def test_clook_40(self):
        self.check("C-LOOK", 40, [1, 3, 3, 2, 4, 4, 2, 21])


class AssignmentExample(unittest.TestCase):
    """과제 PDF 출력예제 (FCFS)"""

    EXPECTED = "\n".join([
        "트랙 15",
        "트랙  8 : 7",
        "트랙 32 : 24",
        "트랙 13 : 19",
        "트랙 19 : 6",
        "트랙 38 : 19",
        "트랙 34 : 4",
        "트랙 27 : 7",
        "트랙  3 : 24",
        "트랙 45 : 42",
        "총 헤드 이동 거리 = 152",
    ])

    def test_fcfs_output_matches_pdf(self):
        self.assertEqual(format_chart(schedule("FCFS", ASSIGNMENT)), self.EXPECTED)

    def test_all_totals(self):
        totals = {a: schedule(a, ASSIGNMENT).total_distance for a in ALGORITHMS}
        self.assertEqual(totals, {"FCFS": 152, "SSTF": 54, "SCAN": 80, "LOOK": 72, "C-SCAN": 96, "C-LOOK": 82})

    def test_input_file(self):
        disk = load_input(os.path.join(os.path.dirname(os.path.abspath(__file__)), "Input.txt"))
        self.assertEqual(
            (disk.track_count, disk.head, disk.direction, disk.requests),
            (100, 50, 0, [72, 47, 81, 25, 52, 12, 92, 36, 55, 2, 75, 44, 97, 19, 59, 40, 86, 6, 71, 31]),
        )


class EdgeCases(unittest.TestCase):

    def test_left_direction_is_mirror_of_right(self):
        # 트랙 번호를 뒤집고(t → N-1-t) 방향을 바꾸면 모든 알고리즘의 총 이동 거리가 같아야 함
        for disk in (LECTURE, ASSIGNMENT):
            n = disk.track_count
            mirror = DiskInput(n, n - 1 - disk.head, LEFT, [n - 1 - t for t in disk.requests])
            for alg in ALGORITHMS:
                if alg == "SSTF":
                    continue        # 동일 거리일 때 '먼저 들어온 요청'은 좌우 대칭이 아님
                with self.subTest(alg=alg):
                    self.assertEqual(schedule(alg, mirror).total_distance, schedule(alg, disk).total_distance)

    def test_left_scan_and_cscan(self):
        d = DiskInput(50, 15, LEFT, [8, 32, 13, 19, 38, 34, 27, 3, 45])
        self.assertEqual(schedule("SCAN", d).path, [15, 13, 8, 3, 0, 19, 27, 32, 34, 38, 45])
        self.assertEqual(schedule("LOOK", d).path, [15, 13, 8, 3, 19, 27, 32, 34, 38, 45])
        self.assertEqual(schedule("C-SCAN", d).path, [15, 13, 8, 3, 0, 49, 45, 38, 34, 32, 27, 19])
        self.assertEqual(schedule("C-LOOK", d).path, [15, 13, 8, 3, 45, 38, 34, 32, 27, 19])

    def test_look_reverses_immediately_when_nothing_ahead(self):
        d = DiskInput(50, 40, RIGHT, [10, 30, 20])
        self.assertEqual(schedule("LOOK", d).path, [40, 30, 20, 10])
        self.assertEqual(schedule("SCAN", d).path, [40, 49, 30, 20, 10])        # SCAN 은 끝까지 감

    def test_request_on_end_track_is_not_doubled(self):
        d = DiskInput(30, 5, RIGHT, [29, 0, 10])
        scan = schedule("SCAN", d)
        self.assertEqual(scan.path, [5, 10, 29, 0])
        self.assertTrue(all(m.is_request for m in scan.moves))
        cscan = schedule("C-SCAN", d)
        self.assertEqual(cscan.path, [5, 10, 29, 0])                             # 0 으로 이동 = 요청 처리
        self.assertEqual(cscan.total_distance, 24 + 29)

    def test_duplicates_and_head_track(self):
        d = DiskInput(20, 7, RIGHT, [7, 3, 7, 12])
        for alg in ALGORITHMS:
            with self.subTest(alg=alg):
                r = schedule(alg, d)
                self.assertEqual(sorted(r.service_order), [3, 7, 7, 12])
                self.assertEqual(sorted(m.request_index for m in r.moves if m.is_request), [0, 1, 2, 3])

    def test_every_request_served_exactly_once(self):
        import random
        rng = random.Random(5)
        for _ in range(3000):
            n = rng.randint(1, 60)
            d = DiskInput(n, rng.randrange(n), rng.choice((RIGHT, LEFT)),
                          [rng.randrange(n) for _ in range(rng.randint(1, 15))])
            for alg in ALGORITHMS:
                r = schedule(alg, d)
                served = sorted(m.request_index for m in r.moves if m.is_request)
                self.assertEqual(served, list(range(len(d.requests))), (alg, d))
                self.assertTrue(all(0 <= t < n for t in r.path), (alg, d))
                # LOOK/C-LOOK 은 요청 트랙으로만 이동, SSTF 는 매번 가장 가까운 요청
                if alg in ("LOOK", "C-LOOK", "FCFS", "SSTF"):
                    self.assertTrue(all(m.is_request for m in r.moves))


class InputValidation(unittest.TestCase):

    def load(self, text):
        fd, path = tempfile.mkstemp(suffix=".txt")
        with os.fdopen(fd, "w", encoding="utf-8") as f:
            f.write(text)
        try:
            return load_input(path)
        finally:
            os.remove(path)

    def test_comment_spaces_and_multiline(self):
        d = self.load("30 5 0   # 주석\n\n5, 9, 18\n3 12 14, 24 6 22\n")
        self.assertEqual((d.track_count, d.head, d.direction, d.requests),
                         (30, 5, 0, [5, 9, 18, 3, 12, 14, 24, 6, 22]))

    def test_errors(self):
        cases = {
            "50, 15\n1, 2\n": "3개",
            "50, 50, 0\n1\n": "헤드 위치",
            "50, 15, 2\n1\n": "이동 방향",
            "50, 15, 0\n8, 50\n": "요청 트랙 50",
            "50, 15, 0\n8, x\n": "정수",
            "50, 15, 0\n": "2번 줄",
        }
        for text, keyword in cases.items():
            with self.subTest(text=text):
                with self.assertRaises(InputError) as ctx:
                    self.load(text)
                self.assertIn(keyword, str(ctx.exception))


if __name__ == "__main__":
    unittest.main(verbosity=2)
