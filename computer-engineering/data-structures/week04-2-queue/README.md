# Week 04-2: 큐(Queue)와 데크(Deque)

[🏠 자료구조](../README.md) · **4-2주차 학습 가이드** · [4-5](4-5-queue-and-circular-queue.md) · [4-6](4-6-deque.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-1주차: 스택](../week04-1-stack/README.md) · 다음: [4-5. 큐 · 원형 큐 · 연결 큐 ▶](4-5-queue-and-circular-queue.md) · [5주차: 트리 ⏭](../week05-tree/README.md)

자료구조(GA1004) 4주차 후반부(7장 큐와 데크) 정리이다. 교안(`week4-2-큐와데크.pdf`), 4-4·4-5차시 수업 녹음 내용을 빠짐없이 반영하고, 교안의 모든 시각 자료를 SVG로 재현하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 과제 감점 요소, 교안 오타 |
| ★ | 시험 출제 예상, 과제 평가 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 4-5 | [큐 · 원형 큐(Circular Queue) · 연결 큐](4-5-queue-and-circular-queue.md) | FIFO 원리, Queue ADT, 선형 배열 큐의 가짜 포화 문제, ★ 원형 큐(모듈러 연산 · Empty vs Full 구분 3가지 전략), ★ 원형 큐 `resize()` Unwrapping 재배치, 교안 `front()` 치명적 버그 교정, `LinkedQueue`(`front`/`rear` 경계 조건), 상속 vs 포함 재사용, 큐 응용(회문 · CPU 스케줄링 · BFS) | 큐 FIFO · 선형 큐 가짜 포화, 원형 큐 Empty/Full, 원형 큐 Resize Unwrapping, 연결 큐 연산 |
| 4-6 | [데크(Deque)와 스택·큐·데크 총비교](4-6-deque.md) | 데크(Double-Ended Queue) 개념과 ADT, `java.util.Deque` 계층, 활용 사례(스크롤 · 방문 기록 · 개수 제한 Undo), ★ 이중 연결 리스트 구현 필수 이유(`removeLast()` $O(1)$ vs 단순 연결 리스트 $O(N)$), dummy 없는 이중 연결 리스트 구현 핵심, 스택 · 큐 · 데크 연산 및 시간 복잡도 총비교 | 데크 양방향 입출력 · 이중 연결 리스트 구현 |

## 📮 연계 과제

- [과제 3: Deque & StackCalculator (이중연결리스트 기반 `MyDeque<E>` + 원형 큐 `MyQueue<E>`를 활용한 스택 계산기 + 공통 피드백 반영 리팩터링)](../assignments/hw3-stack-queue/README.md)

---

[🏠 자료구조](../README.md) · **4-2주차 학습 가이드** · [4-5](4-5-queue-and-circular-queue.md) · [4-6](4-6-deque.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)
