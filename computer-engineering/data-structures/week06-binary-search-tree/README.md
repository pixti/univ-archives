# Week 06: 색인과 이진 탐색 트리(BST)

[🏠 자료구조](../README.md) · **6주차 학습 가이드** · [6-1](6-1-index-and-bst-basics.md) · [6-2](6-2-bst-search-and-insert.md) · [6-3](6-3-bst-delete-and-analysis.md)

[◀ 5주차: 트리](../week05-tree/README.md) · 다음: [6-1. 색인과 이진 탐색 트리의 기초 ▶](6-1-index-and-bst-basics.md) · [7주차: 균형 검색 트리 ▶](../week07-balanced-search-tree/README.md)

자료구조(GA1004) 6주차 정리이다. 교안 `week6-색인과이진검색트리.pdf`(31쪽), 6주차 1·2차시 수업 녹음, 수업 예제 코드 [`TreeMap.java`](TreeMap.java)의 내용을 빠짐없이 반영하고, 교안의 모든 시각 자료를 12종의 로컬 SVG로 재현하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 시험 감점 · 0점 요소, 교안 오타 및 수업 정정 |
| ★ | 시험 출제 예상, 교수님 강조 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 트리 · 코드 / 올바른 설계 · 트리 · 코드 |

## 학습 목표

- 일상과 컴퓨터 환경에서 사용하는 **색인(Index)** · 레코드 · 키의 개념과 **색인 ADT(사전 연산)**를 이해한다.
- 배열 · 연결 리스트와 비교해 **이진 탐색 트리(BST)**가 동적 데이터의 탐색 · 삽입 · 삭제에서 갖는 구조적 장단점을 설명할 수 있다.
- BST의 핵심 조건(왼쪽 서브트리 전체 $< n <$ 오른쪽 서브트리 전체), 중위 순회의 정렬 성질, 삽입 순서에 따른 트리 높이 변화($\lceil \log_2(N+1) \rceil \le h \le N$)를 정확히 분석한다.
- BST의 **탐색(`get`) · 삽입(`put`/`insert`) · 최솟값(`min`/`deleteMin`) · 삭제(`delete` 3가지 경우)** 알고리즘을 재귀와 반복 버전으로 구현하고 손으로 추적할 수 있다.
- Goodrich 교재의 [`TreeMap.java`](TreeMap.java) 구조(센티넬 리프, 균형 훅 메소드, 범위 검색)와 7주차 **균형 검색 트리(AVL 트리)**의 도입 배경을 이해한다.

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 6-1 | [색인과 이진 탐색 트리의 기초](6-1-index-and-bst-basics.md) | 데이터 홍수와 색인 · 레코드 · 키, 색인 ADT와 배열/연결 리스트 효율 비교, 검색 트리 분류(내장/외장 · 이진/다진 · 균형), ★ BST 조건 판별(p.6 수업 정정), 중위 순회 정렬 성질, 같은 데이터·다른 트리(일직선/지그재그 편향), `Node<Key, Value>`·`BST` 자바 설계 | 검색 트리 분류 · 레코드 구조, 이진 탐색 vs BST, BST 조건 판별 · 중위 투영, 삽입 순서별 4종 트리, 노드 · 센티넬 구조 |
| 6-2 | [이진 탐색 트리의 탐색 · 삽입 · 최솟값 연산](6-2-bst-search-and-insert.md) | 탐색 연산(`TreeSearch`/`get`, `compareTo()` 부호 팁, `else` 최적화, `external` 의미), ★ 시간 복잡도 $O(h)$ 범위 명시 필수, 삽입 연산(리프 삽입 · 중복 키 갱신 · 반복 vs 재귀 재연결 · p.17 오타 주의), ★ 실습 `[5,7,9,4,1,2,3,6,8]` 0점 함정, 최솟값 찾기(`min`)와 삭제(`deleteMin`) | 탐색 성공/실패 · $O(h)$ 분석, 35 삽입 하향/상향 추적 · 실습 함정, `min()` · `deleteMin()` 추적 |
| 6-3 | [이진 탐색 트리의 삭제 · 성능 분석 · TreeMap](6-3-bst-delete-and-analysis.md) | 삭제 연산 3가지 경우(Case 1 리프 / Case 2 자식 1개 / Case 3 자식 2개 — 중위 후속자 vs 중위 선행자, 값 복사 vs 노드 교체, ★ 시험 채점 원칙), 반복/재귀 구현 비교, 수행 시간 분석($1.39\log_2 N$, 포화 이진 트리 OX 문제), [`TreeMap.java`](TreeMap.java) 해설, 7주차 AVL 트리 예고 | 삭제 3가지 경우 개념도, 삭제 구체적 예제(18·30·28·88), 재귀 `delete(root, 20)` 추적, 7주차 AVL 균형 조건 미리보기 |

## 💻 포함 소스 코드

- [`TreeMap.java`](TreeMap.java): Goodrich 교재(*Data Structures and Algorithms in Java*) 기반의 BST 정렬 맵 구현. 센티넬 리프(`expandExternal`), 선행자 대체 삭제(`treeMax`), 균형 트리 서브클래스용 훅(`rebalanceAccess/Insert/Delete`), 정렬 조회(`floorEntry`, `lowerEntry`, `subMap`)를 포함하며 [6-3절 4번 항목](6-3-bst-delete-and-analysis.md#4-자바-구현-심화-treemapjava-분석)에서 상세히 해설한다.

---

[🏠 자료구조](../README.md) · **6주차 학습 가이드** · [6-1](6-1-index-and-bst-basics.md) · [6-2](6-2-bst-search-and-insert.md) · [6-3](6-3-bst-delete-and-analysis.md)

[◀ 5주차: 트리](../week05-tree/README.md) · 다음: [6-1. 색인과 이진 탐색 트리의 기초 ▶](6-1-index-and-bst-basics.md) · [7주차: 균형 검색 트리 ▶](../week07-balanced-search-tree/README.md)
