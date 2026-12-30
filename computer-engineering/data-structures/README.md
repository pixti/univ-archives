# 자료구조 (GA1004)

[🏠 컴퓨터공학](../README.md)

2026학년도 1학기 자료구조(GA1004, 이현아 교수) 정리본이다. 1\~14주차 교안 PDF, 수업 녹음 스크립트, 출석 퀴즈, 실습 자료, 그리고 과제 1\~5의 공통 · 개인 피드백과 리팩터링 코드를 빠짐없이 통합하고, 교안의 모든 시각 자료를 로컬 SVG로 재현하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 과제 감점 요소, 교안 오타 교정 |
| ★ | 시험 출제 예상, 과제 평가 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 주차별 정리

| 주차 | 주제 | 주요 내용 | 시험 범위 |
|---|---|---|---|
| 1 | [ADT와 알고리즘 분석](week01-intro/README.md) | 자료구조 분류 · 컬렉션 금지 원칙, 시스템 생명 주기, 알고리즘 5요건 · ADT 4단계, 재귀(하노이 · 선택정렬 · DFS · 이진탐색 · 칸토어), 공간 · 시간 복잡도 · 단계 수 테이블 · Big-O/$\Omega$/$\Theta$, 자바 복습 | 중간 |
| 2 | [배열 기반 리스트](week02-array-list/README.md) | 리스트 ADT · 배열 주소 계산 $O(1)$ · 시프팅 $O(N)$, `resize()` 상각 $O(1)$, 다항식 표현 1·2 및 병합 덧셈, 희소 행렬 3-tuple · `FastTranspose` · 희소 곱셈, 2강 출석퀴즈 | 중간 |
| 3 | [연결 리스트](week03-linked-list/README.md) | 단순 연결 리스트(더미 헤드 · 삽입 순서 · GC 고립 · `reverse`), 원형 연결 리스트(`last` 포인터), 이중 · 이중 원형 연결 리스트, 4종 리스트 성능 비교, 3강 출석퀴즈 | 중간 |
| 4-1 | [스택 (Stack)](week04-1-stack/README.md) | LIFO · `ArrayStack` vs `LinkedStack`, 상속 vs 구성(Composition), 괄호 검사 · JVM 시스템 스택, 중위→후위 변환(`ISP`/`ICP` · `#` 센티널) · 후위 계산 · 실습 7문항, 미로 탐색 백트래킹, 4강 출석퀴즈 | 중간 |
| 4-2 | [큐와 데크 (Queue · Deque)](week04-2-queue/README.md) | FIFO · 선형 큐 가짜 포화, 원형 큐(모듈러 · Empty/Full 구분 · Unwrapping 리사이즈), 연결 큐, 데크(이중 연결 리스트 필수 이유) | 중간 |
| 5 | [트리 (Tree)](week05-tree/README.md) | 일반 트리 · LCRS 변환, 이진 트리 4종 · 속성 · 배열/연결 표현, DFS 3종 순회 · BFS · 수식 트리 · 5강 출석퀴즈 · 재귀 연산 5종, 스레드 이진 트리 · 승자/패자 트리 · 포리스트, DisjointSet(Union-Find) · 동치 관계 · 트리 복원 | 중간 |
| 6 | [색인과 이진 검색 트리 (BST)](week06-binary-search-tree/README.md) | 색인 구조 비교, BST 정의 · 중위 순회 정렬 · 삽입 순서별 모양, 탐색 · 삽입 · `min`/`deleteMin`, 삭제 3가지 경우(후속자/선행자), `TreeMap.java` 분석 | 기말 |
| 7 | [균형 검색 트리](week07-balanced-search-tree/README.md) | AVL 트리(균형 인수 · LL/RR/LR/RL 회전 · 삽입/삭제), Red-Black 트리(색상 성질 · Recoloring/Restructuring · LLRB), 2-3 · 2-3-4 트리, B-트리(디스크 I/O · 분할/합병), B*-트리 · B+-트리(리프 연결 · 범위 검색) | 기말 |
| 9-1 | [해시 테이블 (Hash Table)](week09-1-hash/README.md) | 평균 $\Theta(1)$ 색인, 해시 함수 4종 · Java `hashCode()`, 개방 주소법(선형 · 이차 · 이중 해싱 · 군집화 · `DELETED`), 체이닝, 적재율 · 재해싱, 동적 해싱(확장 · 선형 해싱) | 기말 |
| 9-2 | [우선순위 큐와 힙 (PQ · Heap)](week09-2-priority-queue/README.md) | 우선순위 큐 ADT · `AbstractPriorityQueue.java`, 이진 힙(`percolateUp`/`percolateDown` · `buildHeap` $O(N)$ 증명), `decreaseKey` · Top-$K$, 허프만 코딩, 좌향 · 이항 · 피보나치 힙 · DEPQ | 기말 |
| 10 | [정렬 (Sorting)](week10-sorting/README.md) | 선택 · 버블 · 삽입 · 쉘 정렬, 힙 · 합병(Ping-Pong/자연) · 퀵 정렬(양방향 분할 · 피벗 전략), 결정 트리 하한 $\Omega(N\log N)$ · 안정성, 계수 · 기수 · 버킷 정렬, 외부 정렬($k$-원 · 허프만 병합) | 기말 |
| 11 | [토론 (Discussion)](week11-discussion/README.md) | 토론 #1(다항식 · 연결 리스트 설계), 토론 #2(스택 계산기 `ISP`/`ICP` · 단항 연산자 · OCP 확장 설계) | 참고 |
| 12\~13 | [그래프 (Graphs)](week12-graphs/README.md) | 그래프 용어 · 표현(인접 행렬/리스트/CSR/해시), DFS/BFS, 위상 정렬(AOV) · 임계 경로(AOE), MST(Kruskal · Prim · Sollin), 최단 경로(Dijkstra · Bellman-Ford · Floyd-Warshall), 이중연결/SCC · 소셜 네트워크 분석, 13주차 실습 6문항 풀이 | 기말 |
| 14 | [디지털 탐색 구조 (Trie)](week14-digital-search/README.md) | 디지털 탐색 트리(DST), 이진 트라이 · 압축 이진 트라이, 패트리샤(PATRICIA) 트리, 다원 트라이(문자열 · SS# · 샘플링 · 분기 노드 대안 4종 · 자동 완성), 압축 트라이(`digitNumber` · `skip` · 레이블 간선) | 기말 |

## 📮 과제 및 피드백 반영 리팩터링 (`assignments/`)

제출 원본 코드는 그대로 보존하고, 교수님의 공통 · 개인 피드백과 QnA를 반영해 개선한 모범 코드(`refactored/`)와 정직한 코드 리뷰를 함께 정리하였다.

| 과제 | 주제 | 핵심 피드백 반영 및 리뷰 포인트 |
|---|---|---|
| [과제 1](assignments/hw1-basics/README.md) | Basics (수기 11문항 + 프로그래밍 4문항) | 공통 피드백 0-0\~4-4 · 개인 피드백(3-2 얕은 복사 생성자 제거, `randInit()` 분리) 반영 리팩터링 4종, 수기 Big-O/단계 수/Hand-Simulation 풀이 |
| [과제 2](assignments/hw2-list/README.md) | List (Polynomial · SLL · CDLL) | 공통 피드백 · QnA 6건 반영 리팩터링 3종(제네릭 통합 · 내부 `Node` 은닉 · 조기 종료 탐색 · 구분자 공백 버그 수정 · `args` 검증) |
| [과제 3](assignments/hw3-stack-queue/README.md) | Stack & Queue (Deque · StackCalculator) | 공통 피드백 반영 리팩터링 2종(진정한 제네릭 `<E>` · 무정규식 공백/무공백 토크나이저 · `ISP`/`ICP` 일반화 · 단항 연산자 · 예외 복구) |
| [과제 4](assignments/hw4-tree/README.md) | Tree (CompleteBinaryTree · TreeCalculator · BST) | 공통 피드백 반영 리팩터링 3종(순수 `int[]` 완전이진트리 · `BinaryTree<E>` 상속 수직 트리 출력 · 미제출 `3.BST` 모범 완성) |
| [과제 5](assignments/hw5-sort/README.md) | Sort (팀 과제 18종 벤치마크) | 21개 Java 파일 아키텍처 · 실측 분석 요약, 벤치마크 신뢰성 버그 4건 규명, 정렬 구현 코드 리뷰 및 Part 1/3 보완 해설 |

## 한눈에 보기

```mermaid
flowchart TD
    A["기초 · 재귀 · 복잡도 분석<br/>(1주차)"] --> B["선형 구조: 배열 · 연결 리스트 · 스택 · 큐 · 데크<br/>(2 ~ 4주차)"]
    B --> C["계층 · 탐색 구조: 트리 · BST · 균형 트리(AVL/RB/B/B+)<br/>(5 ~ 7주차)"]
    C --> D["고속 색인 · 우선순위: 해시 테이블 · 힙 · 허프만<br/>(9주차)"]
    D --> E["정렬 · 외부 정렬 · 하한 분석<br/>(10 ~ 11주차)"]
    E --> F["관계 · 문자열 탐색: 그래프(MST/최단경로/AOE) · 트라이<br/>(12 ~ 14주차)"]
```

---

[🏠 컴퓨터공학](../README.md)
