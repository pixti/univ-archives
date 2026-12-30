# Week 09-2: 우선순위 큐와 힙 (Priority Queue & Heap)

[🏠 자료구조](../README.md) · **9-2주차 학습 가이드** · [9-3](9-3-priority-queue-and-heap.md) · [9-4](9-4-heap-applications-and-huffman.md)

[◀ 9-1주차 해시 테이블](../week09-1-hash/README.md) · 다음: [9-3. 우선순위 큐 ADT · 이진 힙 · 삽입/삭제 · buildHeap ▶](9-3-priority-queue-and-heap.md)

자료구조(GA1004) 9-2주차 **우선순위 큐(Priority Queue)와 힙(Heap)** 정리이다. 교안(`week9-2-우선순위큐.pdf`) 전 95슬라이드와 9-3차시(힙 도입부)~9-5차시 수업 녹음 내용, 첨부 코드([AbstractPriorityQueue.java](AbstractPriorityQueue.java))를 빠짐없이 반영하고, 교안의 핵심 도식을 SVG 시각 자료 8종으로 재현하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 시험 감점/함정 요소, 교안 오타 |
| ★ | 시험 출제 예상, 핵심 이론 및 알고리즘 원리 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 올바른 설계 · 코드 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 9-3 | [우선순위 큐 ADT · 이진 힙 · 삽입/삭제 · buildHeap](9-3-priority-queue-and-heap.md) | 정적 vs 동적 집합, Dictionary vs PQ 비교, `AbstractPriorityQueue.java` 해설, 구현별 성능 비교, 이진 힙 2대 조건(완전이진트리 + 힙 특성), Max/Min Heap & 1차원 배열 매핑(1-based vs 0-based), 삽입(`percolateUp`) · 삭제(`percolateDown`) · ★ OX 함정, 상향식 `buildHeap`($O(N)$ 증명), Java 전체 구현 및 교안 오타 주의 | PQ ADT · 구현 비교, 이진 힙 조건 · 배열 매핑, `percolateUp`, `percolateDown`, 상향식 `buildHeap` $O(N)$ |
| 9-4 | [힙 응용 · 허프만 코딩 · 심화 우선순위 큐](9-4-heap-applications-and-huffman.md) | `decreaseKey` · 임의 삭제와 원소-위치 배열, 실전 응용(OS 스케줄링 · Top-$K$ 최소 힙), ★ **허프만 코딩**(무손실 압축, 최소 힙 기반 트리 구축, 접두어 속성, $L$-비트 룩업 테이블 고속 복원), 심화 PQ(**좌향 힙** `npl` & `combine`, 스큐/이항/피보나치 힙, **DEPQ**: SMMH · 구간 힙) | `decreaseKey` · Top-$K$ 스트림, 허프만 트리 · 룩업 테이블 복원, 좌향 힙 · SMMH · 구간 힙 |

## 💻 첨부 소스 코드

- [AbstractPriorityQueue.java](AbstractPriorityQueue.java) — Goodrich 교재 Code Fragment 9.1~9.2 기반 `Entry<K,V>`, `PriorityQueue<K,V>` 인터페이스 및 `AbstractPriorityQueue<K,V>` 추상 기반 클래스 ([9-3](9-3-priority-queue-and-heap.md#2-우선순위-큐-adt와-java-추상-기반-클래스)에서 상세 해설).

## 핵심 학습 포인트

- **색인(Dictionary)에서 우선순위 큐(Priority Queue)로의 전환**: 임의 키 탐색이 아니라 **"현재 가장 우선순위가 높은 원소 1개"** 를 빠르게 조회($O(1)$) · 삭제($O(\log N)$)하고, 임의 우선순위의 새 원소를 삽입($O(\log N)$)하는 구조이다.
- **이진 힙의 불변 조건 2가지**: **① 완전이진트리** + **② 힙 특성(부모 우선순위 $\ge$ 자식 우선순위)**. 시험에서 삽입·삭제 추적 중 단 한 단계라도 완전이진트리가 깨지면 0점 처리되므로, 삽입은 무조건 **맨 끝 → `percolateUp`**, 삭제는 무조건 **마지막 원소 루트 이동 → `percolateDown`** 원칙을 지켜야 한다.
- **상향식 `buildHeap`은 $O(N)$**: 리프($50\%$)를 건너뛰고 마지막 내부 노드부터 루트까지 하향 수선하면 $O(N \log N)$이 아니라 선형 시간 $O(N)$에 임의 배열을 힙으로 변환할 수 있다.
- **허프만 코딩**: 최소 힙에서 빈도가 가장 작은 두 노드를 반복 병합($O(N \log N)$)해 접두어 속성(Prefix Property)을 만족하는 최적 가변 길이 코드를 만든다.

---

[🏠 자료구조](../README.md) · **9-2주차 학습 가이드** · [9-3](9-3-priority-queue-and-heap.md) · [9-4](9-4-heap-applications-and-huffman.md)

[◀ 9-1주차 해시 테이블](../week09-1-hash/README.md) · 다음 주차: [10주차 정렬 ▶](../week10-sorting/README.md)
