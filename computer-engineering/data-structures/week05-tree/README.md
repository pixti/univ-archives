# Week 05: 트리(Tree)와 상호배타적 집합(Disjoint Set)

[🏠 자료구조](../README.md) · **5주차 학습 가이드** · [5-1](5-1-tree-and-binary-tree.md) · [5-2](5-2-tree-traversal-and-operations.md) · [5-3](5-3-threaded-tree-and-forest.md) · [5-4](5-4-disjoint-set-and-reconstruction.md)

[◀ 4-2주차: 큐와 데크](../week04-2-queue/README.md) · 다음: [5-1. 일반 트리 · LCRS · 이진 트리와 표현 ▶](5-1-tree-and-binary-tree.md) · [6주차: 이진 탐색 트리 ⏭](../week06-binary-search-tree/README.md)

자료구조(GA1004) 5주차 정리이다. 교안(`week5-트리.pdf`, 총 87쪽), 5강 출석퀴즈(`Quiz5 Tree Traversal-A`), 5-1~5-3차시 수업 녹음 내용 및 실습 코드(`DisjointSet/*.java`)를 빠짐없이 반영하고, 교안의 모든 시각 자료를 로컬 SVG 14종으로 재현하였다.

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
| 5-1 | [일반 트리 · LCRS · 이진 트리와 표현](5-1-tree-and-binary-tree.md) | 선형 구조의 한계와 트리 도입, 일반 트리 재귀 정의 · 용어(루트/차수/레벨/높이/단말/형제/조상), 고정 $k$차 노드의 `null` 낭비 $N(k-1)+1$, ★ LCRS(왼쪽 자식-오른쪽 형제) 이진 트리 변환, 이진 트리 정의와 특수 유형(포화 · 완전 · 편향), ★ 이진 트리 수학적 속성 7가지 및 $n_0 = n_2 + 1$ 증명, ★ 배열 표현(1-based `i/2, 2i, 2i+1` & 0-based 교안 오타 교정) vs 연결 표현 | 일반 트리 용어 도해, LCRS 45° 변환, 이진 트리 4종 비교, 배열 vs 연결 표현 |
| 5-2 | [이진 트리 순회 · 수식 트리 · 트리 연산](5-2-tree-traversal-and-operations.md) | ★ 깊이 우선 순회 3종(전위 VLR · 중위 LVR · 후위 LRV) 코드 · 시스템 스택 추적, ★ 레벨 순회(BFS, 큐 구현), 수식 트리(Expression Tree)와 전위/중위/후위 표기법 · 재귀 평가, ★ 5강 출석퀴즈 풀이(`Quiz5 Tree Traversal-A`), ★ 재귀 연산(`size`, `countLeaves`, `height`, `isEqual`, `copy`), 참고(Goodrich `Tree`/`Position`/Iterator/`diskSpace`/`layout`) | DFS 3종 순회 비교, 레벨 순회·수식 트리, 출석퀴즈 트리, `size`/`height`/`isEqual`/`copy` 원리 |
| 5-3 | [스레드 이진 트리 · 승자/패자 트리 · 포리스트](5-3-threaded-tree-and-forest.md) | 스레드 이진 트리(`null` 링크 $N+1$개 재활용, `leftThread`/`rightThread`, 더미 헤드 노드, 중위 후속자 `insuc` · 스택 없는 순회 `tinorder` · 오른쪽 삽입 `insertRight`), 다중 합병 토너먼트 트리(승자 트리 vs 패자 트리 `arr[0]` 최종 승자 · 부모 비교 최적화), 포리스트(Forest) ↔ 이진 트리 1:1 상호 변환 | 스레드 이진 트리(논리/메모리), 승자 vs 패자 트리, 포리스트 ↔ 이진 트리 변환 |
| 5-4 | [상호배타적 집합 · 동치 관계 · 이진 트리 복원](5-4-disjoint-set-and-reconstruction.md) | 상호배타적 집합(Disjoint Set / Union-Find, 역방향 부모 배열, 교안 캡션 오타 교정), ★ 최적화 2종(Union-by-Rank / Weighting Rule & 경로 압축 Path Compression / Collapsing Rule), `DisjointSet` 자바 구현 해설, 동치 관계(Equivalence Relation · Union-by-Size 음수 루트 배열 추적), ★ 순회 결과로부터 이진 트리 복원(전위+중위, 후위+중위, 전위+후위 반례) | Union-Find(Rank·경로 압축), 동치 부류 음수 배열 추적, 이진 트리 복원·반례 |

## 💻 실습 소스 코드

- [`DisjointSet/Node.java`](DisjointSet/Node.java) — 상호배타적 집합의 원소 단위(`parent`, `rank`)
- [`DisjointSet/UnionFind.java`](DisjointSet/UnionFind.java) — 경로 압축 기반 `find()`와 랭크 기반 `union()` 구현

## 🎯 시험 및 과제 핵심 체크리스트

- ★ **이진 트리 순회 4종 (전위 · 중위 · 후위 · 레벨)** — 시험 100% 출제. 손추적과 재귀/큐 구현 모두 숙달할 것.
- ★ **순회 결과로부터 이진 트리 복원** — 전위+중위, 후위+중위 복원 및 전위+후위로 유일 복원이 불가능한 이유(반례) 숙지.
- ★ **이진 트리 속성 및 배열 인덱스 공식** — $n_0 = n_2 + 1$ 증명, 포화/완전 이진 트리 높이·노드 수, 1-based 배열(`i/2`, `2i`, `2i+1`).
- ★ **재귀 트리 연산 손코딩** — `size()`, `height()`, `isEqual()`, `copy()`의 종료 조건(`n == null`)과 후위/전위 선택 근거.
- 💡 **후속 과제 예고** — 이전 스택 계산기 과제를 **수식 트리(Expression Tree)** 기반 트리 계산기로 확장하는 과제가 예정되어 있다.

---

[🏠 자료구조](../README.md) · **5주차 학습 가이드** · [5-1](5-1-tree-and-binary-tree.md) · [5-2](5-2-tree-traversal-and-operations.md) · [5-3](5-3-threaded-tree-and-forest.md) · [5-4](5-4-disjoint-set-and-reconstruction.md)

[◀ 4-2주차: 큐와 데크](../week04-2-queue/README.md) · 다음: [5-1. 일반 트리 · LCRS · 이진 트리와 표현 ▶](5-1-tree-and-binary-tree.md) · [6주차: 이진 탐색 트리 ⏭](../week06-binary-search-tree/README.md)
