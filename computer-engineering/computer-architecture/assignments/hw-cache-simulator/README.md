[🏠 컴퓨터구조](../../README.md) · [하드웨어 정보 출력 ▶](../hw-hardware-info/README.md)

---

# 과제: 캐시 적중률 시뮬레이터

> **요구사항**: `Input.txt`에서 캐시 슬롯의 수와 메모리 접근 순서를 읽어 매핑 · 교체 알고리즘 네 가지의 적중률을 구하고, 결과를 그래프로 비교한다.  
> **관련 주차**: [10주차 캐시 기억장치](../../week10-cache-memory/README.md), [11주차 캐시 적중률 문제](../../week11-secondary-storage-1/cache-practice.md)

---

## 1. 구성

| 파일 | 역할 |
|---|---|
| [cache_core.py](cache_core.py) | 계산부. 직접 매핑과 연관 매핑(FIFO · LRU · LFU)의 추적과 적중률 |
| [cache_simulator.py](cache_simulator.py) | 화면(tkinter). 추적표와 적중률 그래프 |
| [test_cache_core.py](test_cache_core.py) | 계산부의 단위 시험 |
| [Input.txt](Input.txt) | 첫 줄은 슬롯의 수, 둘째 줄은 접근할 블록 번호 |

## 2. 실행

파이썬 표준 라이브러리만 사용한다.

```bash
python cache_simulator.py                     # 화면
python cache_core.py                          # 명령행, Input.txt 사용
python cache_core.py 3 "5 0 1 0 2 3 0 2 4 3"  # 슬롯 수와 순서를 직접 지정
python -m unittest                            # 시험
```

## 3. 알고리즘

| 방식 | 들어갈 위치 | 교체할 슬롯 |
|---|---|---|
| Direct | 블록 번호 mod 슬롯의 수 | 정해진 슬롯 |
| FIFO | 빈 슬롯 | 가장 먼저 적재된 슬롯 |
| LRU | 빈 슬롯 | 가장 오래 쓰지 않은 슬롯 |
| LFU | 빈 슬롯 | 사용 횟수가 가장 적은 슬롯. 같으면 먼저 적재된 슬롯 |

교체 기준은 "값이 가장 작은 슬롯"으로 통일하였다. FIFO는 적재 시각, LRU는 마지막 사용 시각, LFU는 (사용 횟수, 적재 시각)을 비교한다.

## 4. 결과

슬롯 4개, 접근 순서 `0 4 5 0 7 5 8 0 7 6`

| 방식 | 적중 | 실패 | 적중률 |
|---|:-:|:-:|--:|
| Direct | 2 | 8 | 20% |
| FIFO | 3 | 7 | 30% |
| LRU | 4 | 6 | 40% |
| LFU | 4 | 6 | 40% |

[10주차 연습문제](../../week10-cache-memory/practice.md)에서 손으로 추적한 결과와 같다.

> ⚠ **LFU의 횟수를 언제 초기화하는가**: 교체된 블록이 다시 들어올 때 횟수를 1부터 세는 방식과, 내보낸 뒤에도 누적하는 방식의 결과가 다를 수 있다. 슬롯 3개에 `1 1 2 3 4 2 4 3 1 4`를 요청하면 초기화 방식은 4회(40%), 누적 방식은 2회(20%) 적중한다. 수업 풀이에 맞추어 초기화 방식을 기본으로 하였으며, 두 방식 모두 `simulate()`의 `keep_count`로 선택할 수 있다.

---

[🏠 컴퓨터구조](../../README.md) · [하드웨어 정보 출력 ▶](../hw-hardware-info/README.md)
