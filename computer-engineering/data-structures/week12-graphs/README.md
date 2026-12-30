# Week 12–13: 그래프 (Graphs)

[🏠 자료구조](../README.md) · [◀ 11주차](../week11-discussion/README.md) · **12~13주차 학습 가이드** · [12-1](12-1-graph-basics-and-traversal.md) · [12-2](12-2-topological-sort-and-mst.md) · [12-3](12-3-shortest-paths-and-applications.md) · [12-4](12-4-graph-practice-solutions.md) · [14주차 ▶](../week14-digital-search/README.md)

[◀ 11주차: 토론 학습](../week11-discussion/README.md) · 다음: [12-1. 그래프 기본 개념 · 표현 자료구조 · 탐색(DFS/BFS) ▶](12-1-graph-basics-and-traversal.md)

자료구조(GA1004) 12~13주차(및 14주차 보강 포함) **그래프(Graph)** 단원 정리이다. 10주차 마지막 차시 그래프 도입부(`Graph 1`)부터 12~14주차 강의 녹음 전문, 교안(`week12-그래프.pdf`, 148쪽), 그리고 13주차 실습 자료(`week13-그래프실습자료.pdf`)의 모든 알고리즘·시각 자료·실습 풀이를 빠짐없이 반영하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 시험 감점 요소, 알고리즘 제약 조건 및 교안 오타 |
| ★ | 기말고사 출제 예상, 자료구조 · 코딩 테스트 핵심 알고리즘 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명, 실무 사례 및 비유 |
| ❌ / ✅ | 잘못된 설계 · 반례 / 올바른 설계 · 최적 해법 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 12-1 | [그래프 기본 개념 · 표현 자료구조 · 탐색(DFS/BFS)](12-1-graph-basics-and-traversal.md) | 무방향 · 방향 · 완전 · 가중치 그래프, 차수/진입·진출 차수, 경로 · 사이클 · 연결 성분 · 신장 트리 · 강력 연결, 인접 행렬 · 인접 리스트 · 역인접 리스트 · 간선 리스트 · 2-배열 압축 · 인접 해시 테이블, ★ DFS(재귀/스택 · 뒷간선) vs ★ BFS(큐 · 교차 간선) | 그래프 분류도, 표현 자료구조 비교, DFS vs BFS 탐색 및 신장 트리 |
| 12-2 | [위상 정렬(AOV) · 임계 경로(AOE) · 최소 신장 트리(MST)](12-2-topological-sort-and-mst.md) | ★ 위상 정렬(AOV · DAG, 순방향 진입 차수 0 스택 vs 역방향 DFS 완료 역순 · CLRS 옷 입기), AOE 네트워크와 임계 경로(`ee` · `le` · 임계도 `l-e=0`), ★ MST 3대 알고리즘(Kruskal + Union-Find, Prim + 배열/최소 힙, Sollin 병렬 병합) | 위상 정렬 순/역방향 비교, AOE 임계 경로, MST 3대 알고리즘 비교 |
| 12-3 | [최단 경로 알고리즘 · 이중/강연결 성분 · 소셜 네트워크 분석](12-3-shortest-paths-and-applications.md) | ★ Dijkstra(간선 완화 · Prim 비교 · 음수 가중치 불가 반례), Bellman-Ford(DP · 음수 허용 · 음수 사이클 불가), Floyd-Warshall(모든 쌍 최단 경로 · `Π` 역추적), 이중 연결 성분(단절점 · 다리 간선 · `dfn`/`low`), 강연결 성분(SCC · Kosaraju · Tarjan), 소셜 네트워크 분석(차수 · 중개 · 근접 · 고유벡터 중심성, 커뮤니티 찾기) | Dijkstra 간선 완화·음수 반례, Bellman-Ford & Floyd-Warshall, BCC vs SCC, SNA 4대 중심성 |
| 12-4 | [13주차 그래프 실습 자료 완전 풀이](12-4-graph-practice-solutions.md) | `week13-그래프실습자료` 전체 6문항 단계별 해설 — MST 예제 1~3(Kruskal · Prim · Sollin 전부), 최단 경로 Dijkstra 예제 1~3(도달 불가 정점 포함) | MST 실습 3문항 해답, Dijkstra 실습 3문항 해답 |

## 🧭 기말고사 핵심 출제 포인트 (수업 강조 사항)

1. ★ **그래프 표현과 탐색 일관성**: 주어진 그래프의 인접 리스트를 직접 작성한 뒤, **본인이 그린 인접 리스트 순서와 정확히 일치하도록** DFS / BFS 방문 순서를 추적해야 한다(인접 리스트 순서와 DFS/BFS 출력이 어긋나면 감점).
2. ★ **위상 정렬 두 가지 방법**: 진입 차수(`in-count`) 기반 **순방향** 방법과 DFS 완료 역순 기반 **역방향** 방법 모두 손으로 추적할 수 있어야 한다.
3. ★ **MST 3대 알고리즘 이름과 방식 구분**: Kruskal(간선 정렬 + 사이클 판별), Prim(트리 확장), Sollin(각 정점/트리별 최소 간선 동시 선택)의 **이름과 절차를 정확히 매칭**해야 한다(Kruskal 문제에 Prim 방식으로 풀면 0점).
4. ★ **Dijkstra 알고리즘과 음수 가중치 반례**: 출발점으로부터의 누적 거리 배열 `D[]`와 경로 역추적 배열 `previous[]` 갱신 과정, 그리고 음수 가중치에서 왜 실패하는지 설명할 수 있어야 한다.
5. ★ **개념 중심 출제 단원**: Bellman-Ford · Floyd-Warshall · 이중 연결 성분(`dfn`/`low`) · 강연결 성분(Kosaraju/Tarjan) · 소셜 네트워크 중심성(DC/BC/CC/EC)은 **핵심 정의, 적용 조건(음수 사이클 등), 단절점·강연결 성분 눈으로 판별하기**를 반드시 익혀 두어야 한다.

---

[🏠 자료구조](../README.md) · [◀ 11주차](../week11-discussion/README.md) · **12~13주차 학습 가이드** · [12-1](12-1-graph-basics-and-traversal.md) · [12-2](12-2-topological-sort-and-mst.md) · [12-3](12-3-shortest-paths-and-applications.md) · [12-4](12-4-graph-practice-solutions.md) · [14주차 ▶](../week14-digital-search/README.md)
