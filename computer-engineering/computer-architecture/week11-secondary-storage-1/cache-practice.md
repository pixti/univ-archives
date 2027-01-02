# 11주차 문제: 캐시 적중률 (과제 4)

[🏠 컴퓨터구조](../README.md) · [◀ 11주차 이론](README.md) · **캐시 적중률 문제** · [시험문제 ▶](practice.md)

---

★ 기말고사 출제로 안내된 문제이며, 기말 대비 49문제의 19번이다. 매핑과 교체 알고리즘의 규칙은 [10주차](../week10-cache-memory/README.md)에 있다.

## 문제

메모리 블록을 다음 순서로 20회 요청한다.

```text
5 0 1 0 2   3 0 2 4 3   3 2 0 2 1   2 7 0 1 1
```

1. 캐시 슬롯이 3개일 때 직접 매핑, FIFO, LRU, LFU의 적중 · 실패 횟수와 슬롯에 남은 블록을 구하시오. LFU는 사용 횟수가 같으면 FIFO를 적용한다.
2. 집합 2개(짝수 / 홀수), 집합마다 슬롯 2개인 집합 연관 매핑에서 같은 항목을 구하시오.

## 정답 (20회 전체)

| 방식 | 적중 | 실패 | 적중률 | 슬롯에 남은 블록 |
|---|:-:|:-:|:-:|---|
| 직접 매핑 | 8 | 12 | 40% | 0, 1, 2 |
| FIFO | 9 | 11 | 45% | 0, 1, 7 |
| LRU | 8 | 12 | 40% | 0, 1, 7 |
| LFU | 10 | 10 | 50% | 0, 1, 2 |
| 집합 연관 (LRU) | 12 | 8 | 60% | 0, 1, 2, 7 |
| 집합 연관 (FIFO) | 10 | 10 | 50% | 0, 1, 2, 7 |

> ⚠ **슬롯 상태를 묻는 시점**: 수업의 일부 풀이는 **10번째 요청 직후**의 슬롯 상태를 적었다. 문제에서 시점을 확인한다. 10회까지의 상태는 다음과 같다.
>
> | 방식 | 10회까지 적중 | 10번째 직후의 슬롯 |
> |---|:-:|---|
> | 직접 매핑 | 2 | 3, 4, 2 |
> | FIFO | 3 | 4, 3, 0 |
> | LRU | 3 | 2, 3, 4 |
> | LFU | 3 | 2, 0, 3 |
> | 집합 연관 (FIFO) | 4 | 4, 2 / 3, 1 |

> ⚠ 집합 연관 매핑은 집합 안에서 쓰는 교체 알고리즘에 따라 답이 다르다. 과제 4의 답(12 / 8)은 LRU를 적용한 것이다.

## 풀이

<details>
<summary>직접 매핑</summary>

슬롯 번호 = 블록 번호 mod 3. 0, 3은 슬롯 0에서, 1, 4, 7은 슬롯 1에서, 2, 5는 슬롯 2에서 충돌한다.

![직접 매핑 20회 추적표](images/ex-01-trace-direct.svg)

</details>

<details>
<summary>FIFO</summary>

적중해도 들어온 순서는 바뀌지 않는다.

![FIFO 20회 추적표](images/ex-02-trace-fifo.svg)

</details>

<details>
<summary>LRU</summary>

적중할 때마다 그 블록이 가장 최근이 된다.

![LRU 20회 추적표](images/ex-03-trace-lru.svg)

</details>

<details>
<summary>LFU</summary>

괄호 안은 사용 횟수이다. 교체되어 나간 블록의 횟수는 버리고, 다시 들어오면 1부터 센다.

![LFU 20회 추적표](images/ex-04-trace-lfu.svg)

</details>

<details>
<summary>집합 연관 매핑 (FIFO)</summary>

![집합 연관(집합 안 FIFO) 20회 추적표](images/ex-05-trace-set-fifo.svg)

</details>

<details>
<summary>집합 연관 매핑 (LRU)</summary>

![집합 연관(집합 안 LRU) 20회 추적표](images/ex-06-trace-set-lru.svg)

</details>

## 직접 확인하기

[캐시 시뮬레이터](../assignments/hw-cache-simulator/README.md)에 슬롯 수와 요청 순서를 넣으면 같은 추적표가 출력된다.

```powershell
python cache_core.py 3 "5 0 1 0 2 3 0 2 4 3 3 2 0 2 1 2 7 0 1 1"
```

---

[🏠 컴퓨터구조](../README.md) · [◀ 11주차 이론](README.md) · **캐시 적중률 문제** · [시험문제 ▶](practice.md)
