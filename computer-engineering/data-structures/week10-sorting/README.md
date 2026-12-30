# Week 10: 정렬 (Sorting)

[🏠 자료구조](../README.md) · **10주차 학습 가이드** · [10-1](10-1-elementary-and-shell-sort.md) · [10-2](10-2-merge-quick-heap-sort.md) · [10-3](10-3-linear-external-sort-and-bounds.md) · [📮 과제 5](../assignments/hw5-sort/README.md)

[◀ 9-2주차: 우선순위 큐와 힙](../week09-2-priority-queue/README.md) · 다음: [10-1. 정렬 개요 · 기본 정렬(선택 · 버블 · 삽입) · 쉘 정렬 ▶](10-1-elementary-and-shell-sort.md)

자료구조(GA1004) 10주차 정리이다. 교안(`week10-정렬.pdf` 112쪽 전체)과 10-1~10-5차시 수업 녹음 내용(정렬 전 범위 및 과제 5 안내)을 빠짐없이 반영하고, 9개의 커스텀 SVG 다이어그램으로 핵심 추적 과정과 증명을 시각화하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 시험 함정, 과제 감점 요소, 교안 오타 |
| ★ | 기말고사 출제 예상, 기술 면접 단골 질문, 과제 평가 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 학습 목표 및 시험 · 면접 핵심 포인트

> 💡 **수업 강조 ("알고리즘의 꽃")**: 정렬은 기술 면접과 대학원 면접에서 가장 먼저 나오는 기본 주제이다. 교수님이 소개한 크래프톤 선배의 일화처럼 *"정렬은 라이브러리 갖다 쓰면 됩니다"*라고 답하는 개발자는 채용되지 않는다. **각 정렬의 동작 원리, 시간·공간 복잡도, 안정성(Stability), 입력 패턴에 따른 트레이드오프**를 말로 설명하고 상황에 맞는 알고리즘을 판단할 수 있어야 한다.

- **★★ 기말고사 직접 출제 예고**:
  - **힙 정렬 (Heap Sort)**: 임의 배열 → Bottom-up 최대 힙 구성 → 최댓값 추출 및 `downheap()` 단계별 추적 (배열만으로 풀다 실수하기 쉬우므로 **트리를 함께 그려서** 추적할 것).
  - **퀵 정렬 (Quick Sort)**: 양방향 `partition()` 수행 과정 및 재귀 호출 단계 추적(단순히 작은 값/큰 값을 눈대중으로 모으면 Not In-place이므로 오답!), **Median-of-Three** 개념.
  - **비교 정렬 복잡도 · 공간 · 안정성 O/X 퀴즈**: 9대 정렬의 최선/평균/최악 복잡도, 추가 공간, 안정성, 입력 민감도 구분.
  - ⚠ **단골 함정**: 일반 합병 정렬(Merge Sort)의 최선 시간 복잡도는 **$O(N \log N)$**이다. 교안 5쪽 요약표에 $O(N)$으로 적힌 것은 **자연 합병 정렬(Natural Merge Sort)** 기준이므로 시험에서 일반 합병 정렬을 $O(N)$으로 쓰면 감점된다!
  - **비교 정렬 하한 $\Omega(N \log N)$**: 결정 트리(Decision Tree)의 리프 수 $N!$과 높이 $\log_2(N!)$ 증명.
  - **외부 정렬 (External Sort)**: 메모리에 전부 올리지 못할 때 내부 정렬로 런(Run)을 생성하고 합병한다는 **개념**은 출제 대상이며, 동적 버퍼링의 세부 추적은 이해용(미출제).

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 10-1 | [정렬 개요 · 기본 정렬 · 쉘 정렬](10-1-elementary-and-shell-sort.md) | 정렬의 중요성(연말정산 대조 · 보간 탐색), 메모리와 `swap()`, 9대 정렬 분류 · 성능 계층, 선택 · 버블 · 삽입 정렬 동작 · 코드 · 복잡도, 쉘 정렬($h$-정렬 · 간격 수열) | `sorting-taxonomy-overview.svg`, `selection-bubble-insertion-trace.svg`, `shell-sort-trace.svg` |
| 10-2 | [고급 비교 정렬: 힙 · 합병 · 퀵 정렬](10-2-merge-quick-heap-sort.md) | ★★ 힙 정렬(Bottom-up 구성 · `downheap()` · 캐시 비지역성), 합병 정렬(분할정복 · 점화식 · 5대 최적화 · Ping-Pong · 반복/자연 합병), ★ 퀵 정렬(양방향 `partition()` · 최선/최악 · 스택 공간 · Median-of-Three · Tukey's Ninther · Knuth Shuffle) | `heap-sort-trace.svg`, `merge-sort-tree-and-pingpong.svg`, `quick-sort-partition-and-cases.svg` |
| 10-3 | [하한 증명 · 선형 시간 정렬 · 외부 정렬](10-3-linear-external-sort-and-bounds.md) | ★ 결정 트리 하한 $\Omega(N \log N)$ 증명, 안정성(Stability)과 9대 정렬 종합표, 비비교 정렬(계수 · LSD/MSD/버킷 기반 기수 · 버킷 정렬), 외부 정렬(디스크 I/O · 런 생성 · $k$-원 합병 · 동적 버퍼링 · 허프만 최적 합병) | `decision-tree-lower-bound.svg`, `linear-time-sorts.svg`, `external-sort-overview.svg` |

## 📮 연계 과제

- [과제 5: Sort 팀 프로젝트 (18종 정렬 벤치마크 분석 보고서 · 원본 21개 Java 소스 심층 코드 리뷰)](../assignments/hw5-sort/README.md)

---

[🏠 자료구조](../README.md) · **10주차 학습 가이드** · [10-1](10-1-elementary-and-shell-sort.md) · [10-2](10-2-merge-quick-heap-sort.md) · [10-3](10-3-linear-external-sort-and-bounds.md) · [📮 과제 5](../assignments/hw5-sort/README.md)

[◀ 9-2주차: 우선순위 큐와 힙](../week09-2-priority-queue/README.md) · 다음: [11주차: 토론 ▶](../week11-discussion/README.md)
