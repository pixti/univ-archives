"""수업 예제와 과제 4의 정답으로 계산부를 검증한다. 실행: python -m unittest"""
import unittest

from cache_core import associative, direct, simulate

LECTURE = [ord(c) for c in "ABCDEBFEB"]
CLASS_10 = [0, 4, 5, 0, 7, 5, 8, 0, 7, 6]
HOMEWORK = [5, 0, 1, 0, 2, 3, 0, 2, 4, 3, 3, 2, 0, 2, 1, 2, 7, 0, 1, 1]
SUBMITTED = [1, 1, 2, 3, 4, 2, 4, 3, 1, 4]


class CacheTest(unittest.TestCase):
    def check(self, result, hits, blocks=None):
        self.assertEqual(result.hits, hits)
        if blocks is not None:
            self.assertEqual(sorted(b for b in result.final if b is not None), sorted(blocks))

    def test_lecture_slides(self):
        for policy, hits in {"FIFO": 2, "LRU": 3, "MRU": 2, "LFU": 3}.items():
            self.check(associative(4, LECTURE, policy), hits)

    def test_week10_sequence(self):
        self.check(direct(4, CLASS_10), 2)
        for policy, hits in {"FIFO": 3, "LRU": 4, "LFU": 4}.items():
            self.check(associative(4, CLASS_10, policy), hits)
        self.check(simulate(CLASS_10, 2, 2, "FIFO"), 3)

    def test_homework4(self):
        self.check(direct(3, HOMEWORK), 8, [0, 1, 2])
        self.check(associative(3, HOMEWORK, "FIFO"), 9, [0, 1, 7])
        self.check(associative(3, HOMEWORK, "LRU"), 8, [0, 1, 7])
        self.check(associative(3, HOMEWORK, "LFU"), 10, [0, 1, 2])
        self.check(simulate(HOMEWORK, 2, 2, "FIFO"), 10)
        self.check(simulate(HOMEWORK, 2, 2, "LRU"), 12, [0, 1, 2, 7])

    def test_homework4_after_10(self):
        first = HOMEWORK[:10]
        self.assertEqual(direct(3, first).final, [3, 4, 2])
        self.assertEqual(sorted(associative(3, first, "FIFO").final), [0, 3, 4])
        self.assertEqual(sorted(associative(3, first, "LRU").final), [2, 3, 4])
        self.assertEqual(sorted(associative(3, first, "LFU").final), [0, 2, 3])
        self.assertEqual(simulate(first, 2, 2, "FIFO").final, [4, 2, 3, 1])

    def test_lfu_count_rule(self):
        self.check(associative(3, SUBMITTED, "LFU", keep_count=True), 2)

    def test_belady(self):
        sequence = [1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5]
        self.assertEqual(associative(3, sequence, "FIFO").misses, 9)
        self.assertEqual(associative(4, sequence, "FIFO").misses, 10)


if __name__ == "__main__":
    unittest.main()
