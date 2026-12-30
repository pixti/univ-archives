# Week 03: 연결 리스트 (Linked List)

[🏠 자료구조](../README.md) · **3주차 학습 가이드** · [3-1](3-1-singly-linked-list.md) · [3-2](3-2-circular-linked-list.md) · [3-3](3-3-doubly-linked-list.md) · [📮 과제 2](../assignments/hw2-list/README.md)

[◀ 2주차: 배열 리스트](../week02-array-list/README.md) · 다음: [3-1. 단순 연결 리스트와 배열 비교 ▶](3-1-singly-linked-list.md)

자료구조(GA1004) 3주차 정리이다. 교안(`week3-리스트-연결리스트.pdf` 59슬라이드), 3주차 1~4차시 수업 녹음, 출석퀴즈 2회(3-1강 · 3-2강), 그리고 실습 자바 코드 4종을 빠짐없이 반영하고, 교안의 모든 시각 자료를 SVG로 재현하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 과제 감점 요소, 포인터 연결 버그 |
| ★ | 시험 출제 예상(OX · 손코딩 포함), 과제 평가 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| **3-1** | [단순 연결 리스트와 배열 비교](3-1-singly-linked-list.md) | 비연속 메모리와 자기 참조 `Node`, `head`와 더미 헤드 노드, ★ 삽입 포인터 순서(순서 바뀔 때 Lost Reference 버그), 삭제와 GC 고립(`target.setNext(null)`), 순차 탐색 vs $O(N^2)$ `get(i)` 함정, 문병로 교재 방식 비판과 `findPrevNode` 효율화, `tail` · `concatenate` · `reverse`, 얕은 복사 vs 깊은 복사, ★ 배열 vs 연결 리스트 비교, **출석퀴즈 3-1 · 3-2 완전 풀이** | 메모리 비교, 헤드 vs 더미, 삽입 순서와 버그, 삭제·탐색, Tail·결합·역순, 얕은/깊은 복사, 4종 비교 차트 |
| **3-2** | [원형 연결 리스트 (Circular Linked List)](3-2-circular-linked-list.md) | 마지막 노드 `null` 활용, `last`(`tail`) 포인터 하나로 맨 앞(`last.next`) · 맨 뒤(`last`) 모두 $O(1)$ 접근, 더미 헤드 유무와 빈 리스트 표현, 실전 응용(보드게임 `%` 모듈로 · OS CPU 라운드 로빈 스케줄링), `CList` 삽입 · 삭제 4가지 케이스와 GC 공통 정리 개선, ⚠ 무한 루프 방지 순회 2가지, 왜 Tail 삭제는 여전히 $O(N)$인가 | 원형 리스트 구조 · 삽입 · 삭제 |
| **3-3** | [이중 연결 리스트와 이중 원형 연결 리스트](3-3-doubly-linked-list.md) | `prev` + `next` 양방향 노드, 양쪽 센티넬(`header` · `trailer`) 구조와 빈 리스트 초기화, ★ `addBetween()` 4링크 삽입과 `remove()` 노드 스스로 $O(1)$ 삭제, ★ **이중 원형 연결 리스트**(더미 헤드 1개 통합, 양 끝 삽입·삭제 모두 $O(1)$), 4종 선형 리스트 최종 성능 비교와 시험 OX 함정, 심화 참고(Positional List · `Iterator` · JCF) | 이중 리스트 센티넬, 4링크 삽입·2링크 삭제, 이중 원형 단일 더미 |

## 💻 수업 실습 소스 코드

| 파일 | 자료구조 | 설계 특징 |
|---|---|---|
| [SinglyLinkedList.java](SinglyLinkedList.java) | 단순 연결 리스트 (Goodrich) | `private static class Node<E>` 중첩 클래스, 더미 없음, `head` + `tail` 관리 |
| [SinglyLinkedList2.java](SinglyLinkedList2.java) | 단순 연결 리스트 (확장형) | `<E extends Comparable<E>>`, **더미 헤드** + `tail`, `findPrevNode` · `addAfter` · `removeAfter` · `concatenate` · `reverse` |
| [CList.java](CList.java) | 원형 연결 리스트 | 더미 없음, `last` 포인터 기반 `insert` · `delete`, 무한 루프 방지 `print()` 2가지 방식 |
| [DoublyLinkedList.java](DoublyLinkedList.java) | 이중 연결 리스트 (Goodrich) | 양쪽 센티넬(`header`, `trailer`), `addBetween()` · `remove()` 재사용 구조 |

## 📮 연계 과제

- [과제 2: List (희소 다항식 곱셈 · 단순 연결 리스트 도서 모임 · 이중 원형 연결 리스트 + 공통 피드백/QnA 리팩터링)](../assignments/hw2-list/README.md)

---

[🏠 자료구조](../README.md) · **3주차 학습 가이드** · [3-1](3-1-singly-linked-list.md) · [3-2](3-2-circular-linked-list.md) · [3-3](3-3-doubly-linked-list.md) · [📮 과제 2](../assignments/hw2-list/README.md)

[◀ 2주차: 배열 리스트](../week02-array-list/README.md) · 다음: [3-1. 단순 연결 리스트와 배열 비교 ▶](3-1-singly-linked-list.md)
