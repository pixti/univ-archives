# 과제 5: Sort (팀 과제 — 정렬 알고리즘 벤치마크 · 분석 · 심층 코드 리뷰)

[🏠 자료구조](../../README.md) · [📖 10주차 학습 가이드](../../week10-sorting/README.md) · **📮 과제 5**

자료구조(GA1004) 10주차 팀 과제(과제 5: Sort)의 요구사항, 교수님 평가 기준, 팀 제출 코드(`src/` 21개 Java 파일 원본 보존) 아키텍처, `분석보고서.pdf`(86쪽) 및 엑셀 벤치마크 핵심 수치, 그리고 **좋은 코드 관점의 심층 코드 리뷰 및 개선 제안**을 정리한 문서이다.

> 💡 **원본 보존 원칙**: `src/` 아래 21개 Java 소스 파일은 3인 팀(최현준 · 류연우 · 박재형)이 제출한 원본 그대로 보존하였다. `javac -encoding UTF-8 -Xlint:all` 컴파일 검증을 임시 디렉터리에서 수행해 **21개 파일 전체 컴파일 성공(0 errors, 68 lint warnings)**을 확인하였고, 저장소 내 `.class` 잔여 파일은 남기지 않았다.

---

## 1. 과제 5 요구사항 및 ★ 교수님 평가 기준

### 과제 명세 요약 ([과제05.pdf](과제05.pdf) · `transcript-10-4.txt`)

- **팀 구성 및 제출 형식**: 최대 4인 팀(분반 간 가능, 재수강생끼리 구성), PDF 분석 보고서 1개 + `.java` 소스 코드 폴더 1개 압축 제출.
  - 정렬 대상 데이터를 **파일에서 읽는 방식 금지**(메모리에서 생성해 재사용할 것).
  - 각 정렬을 별도 `main`에 흩어 두지 말고 **하나의 `main`**에서 입력 유형과 크기별로 구동해 결과를 알아보기 쉽게 출력(CSV/HTML 출력 권장).
  - 주석 없이도 클래스명 · 메소드명만으로 어느 정렬인지 식별 가능하게 설계.

| 파트 | 배점 | 핵심 요구사항 | 본 팀 제출물 반영 여부 |
|---|---:|---|---|
| **Part 1** | **5점** | **Stable Sort 분석**: `insertion, merge, radix` 안정성 증명 + `selection, shell, quick, heap` 불안정 반례 제시 | ❌ 미포함 *(아래 5절에 보완 해설 수록)* |
| **Part 2** | **85점** | **비교 정렬 11종 성능 실험**: Selection · Bubble · Insertion · Heap · Quick(firstPivot / medianOfThree 재귀 / medianOfThree 직접 Stack 반복) · Merge(재귀 / 반복) · `Arrays.sort` · `Collections.sort` × 자료형 4종(`int`, `double`, `String`(최소 길이 4), `Product`) × 패턴 3종(Random / Sorted / Reversed) × 5개 이상 $N$ | ✅ **초과 달성** (18종 변형 + 6개 크기 + 86쪽 정밀 보고서) |
| **Part 3** | **10점** | **비교 vs 비비교 정렬 & 산술 vs 논리 연산**: $[0, 2^8-1]$, $[0, 2^{16}-1]$ unsigned random int에 대해 Bucket Sort와 Counting-based Radix Sort(내림차순) 3방식(`% 10`, `% 0x10`, `& 0xF` + `>>`) 속도 비교 및 팀 최고 비교 정렬과 대조 | ❌ 미포함 *(아래 5절에 보완 해설 수록)* |

- **`Product` 정렬 기준**: 판매수(`sales`), 조회수(`clicks`), 리뷰수(`reviews`), 평균 평점(`rating`, $[1, 5]$)을 필드로 갖고, 점수를 저장하지 않고 **`compareTo()` 호출 시마다 동적 계산**:
  $$\text{score} = (\text{sales} \times 0.65 + \text{clicks} \times 0.25 + \text{reviews} \times 0.1) \times \text{rating}$$

### ★ 교수님이 강조한 과제 5 평가 기준 (`transcript-10-4.txt`)

1. **속도 경쟁이 아니라 실험 설계 · 고찰 · 토론의 깊이**: 단순히 빠른 코드보다 *"왜 이 입력·자료형에서 가설과 다른 결과가 나왔는가"*를 분석하고 다양한 최적화 시도를 비교한 보고서에 높은 점수를 부여한다.
2. **측정 공정성과 재현성**:
   - **동일한 PC 1대**에서 백그라운드 프로세스를 최소화하고 테스트 환경(CPU, RAM, OS, JDK)을 명시한다.
   - **데이터 생성 시간과 출력 시간은 제외**하고 순수 정렬 시간만 측정하며, 반드시 **정렬 결과가 올바른지 사전/사후 검증**한다.
   - 예상과 다른 이상치(예: $N$이 커졌는데 시간이 줄어드는 현상)가 나오더라도 **절대 데이터를 조작하지 말고** 원인을 고찰한다.
3. **공학 그래프 규범**: Y축의 숫자 눈금과 단위(예: `0` 기준 여부)를 누락하면 결과를 과장하는 "거짓말 그래프"가 되므로 **축 범위·단위**와 **원본 수치 표**를 반드시 함께 제시한다.

---

## 2. 팀 제출 코드 아키텍처 (`src/` 21개 파일)

팀은 정렬 알고리즘 계층(`sort`), 벤치마크 측정 프레임워크(`benchMark`), 데이터 생성 및 직접 구현 자료구조(`utility`)의 3개 패키지로 깔끔하게 모듈화하였다.

### 패키지 및 파일 구성

| 패키지 | 파일명 | 역할 및 구현 특징 |
|---|---|---|
| `sort/` (7) | [BubbleSort.java](src/sort/BubbleSort.java) | `generalSort()`(기본), `sortedCheckSort()`(`swapped` 플래그 조기 종료) |
| | [SelectionSort.java](src/sort/SelectionSort.java) | 최소 인덱스 탐색 후 `minIdx != curr`일 때만 교환 |
| | [InsertionSort.java](src/sort/InsertionSort.java) | `swap` 대신 `target` 보관 후 **Shift 방식** 적용 |
| | [HeapSort.java](src/sort/HeapSort.java) | 0-based `maxHeapSort()`(In-place) + `minHeapSort()`(`MyQueue` 활용) |
| | [Merge.java](src/sort/Merge.java) | 기본 재귀 합병 정렬(`reculsiveSort` 보조배열 공유 / `reculsiveSortNoShared`) |
| | [PingPongMerge.java](src/sort/PingPongMerge.java) | `Merge` 상속, `src/dst` 교대 방식 **재귀 · 반복 · 자연 합병 정렬** + 정렬 구간 복사 최적화 |
| | [QuickSort.java](src/sort/QuickSort.java) | `CALL_SIZE = 10` + **꼬리 재귀 제거** 적용 `recursiveSort`(first / medianOfThree), 직접 `MyStack` 기반 `iterativeSortMedianOfThree` / `downGradeIterativeSortMedianOfThree` |
| `benchMark/` (8) | [BenchMarkException.java](src/benchMark/BenchMarkException.java) | 정렬 검증 실패 및 CSV I/O 오류용 커스텀 Checked Exception |
| | [BenchMarkSerive.java](src/benchMark/BenchMarkSerive.java) | 공통 벤치마크 기반(워밍업 500ms, 동적 반복 횟수, 중앙값, `testSort()`, CSV 출력, `Sorter`/`AuxSorter` 함수형 인터페이스) |
| | [SortBenchMarkApp.java](src/benchMark/SortBenchMarkApp.java) | 단일 배열 입력 정렬(`Sorter<T>`) 벤치마크 러너 |
| | [NotInPlaceSortBenchMarkApp.java](src/benchMark/NotInPlaceSortBenchMarkApp.java) | 공유 보조 배열(`AuxSorter<T>`) 벤치마크 러너 |
| | [ListSortBenchMarkApp.java](src/benchMark/ListSortBenchMarkApp.java) | `LinkedList` / `ArrayList` 기반 `Collections.sort()` 벤치마크 러너 |
| | [SortBenchMarkRegistry.java](src/benchMark/SortBenchMarkRegistry.java) | 4가지 자료형(`Integer`, `Double`, `String`, `Product`) 일괄 벤치마크 등록 파사드 |
| | [SortComparisonApp.java](src/benchMark/SortComparisonApp.java) | 동일 `Integer[]` 데이터셋으로 18종 알고리즘을 한 번에 비교 측정하는 통합 앱 |
| | [BenchMarkRun.java](src/benchMark/BenchMarkRun.java) | `main()` 진입점 (⚠ 제출본은 대부분 주석 처리 상태) |
| `utility/` (6) | [Product.java](src/utility/Product.java) | `Comparable<Product>` 구현, `compareTo()`마다 가중 점수 동적 계산 |
| | [MyStack.java](src/utility/MyStack.java) | 반복 퀵 정렬용 동적 배열 스택 (자동 확장 `×2` · 축소 `÷2`) |
| | [MyQueue.java](src/utility/MyQueue.java) | `minHeapSort()`용 원형 동적 배열 큐 (`Iterable<T>` 구현) |
| | [ListGeneration.java](src/utility/ListGeneration.java) | `LinkedList::new`, `ArrayList::new` 전달용 함수형 인터페이스 |
| | [RandomArrayFactory.java](src/utility/RandomArrayFactory.java) | `Integer[]`, `Double[]`, `String[]`(길이 4~7), `Product[]` 랜덤 배열 생성기 |
| | [RandomListFactory.java](src/utility/RandomListFactory.java) | `List<T>` 버전 랜덤 데이터 생성기 |

### 측정 방법론의 강점 ([분석보고서.pdf](분석보고서.pdf) 2~3쪽)

- **하드웨어 · JVM 통제**: Windows 11 24H2, AMD Ryzen 9 9800X3D, 48GB DDR5-6000, Oracle JDK 26.0.1, **JVM 힙 16GB 고정 할당**으로 실행 중 동적 힙 확장 및 GC 변동 최소화.
- **JIT 워밍업**: 본 측정 전 `WARMUP_TIME_NS = 500_000_000L` (0.5초) 동안 동일 정렬을 반복 실행해 JIT 컴파일 완료 후 측정.
- **동적 반복 횟수 & 중앙값 채택**: $\text{RepeatCount} = \max\!\left(10, \lfloor 10000 / \sqrt{N} \rfloor\right)$으로 작은 $N$에서는 많은 반복으로 측정 오차를 줄이고 큰 $N$에서는 실험 시간을 통제했으며, OS 스케줄링 이상치에 강건한 **중앙값(Median)**을 사용했다.
- **자동 정확성 검증**: `testSort()`로 모든 커스텀 정렬이 실제 비내림차순으로 정렬되는지 자동 확인 후 측정 진행.

---

## 3. 실험 결과 핵심 수치 및 분석 요약

[알고리즘별 정렬시간 비교(최종수정).xlsx](알고리즘별%20정렬시간%20비교%28최종수정%29.xlsx)(3개 시트: `random`, `sorted`, `reversed`)와 [분석보고서.pdf](분석보고서.pdf)의 핵심 실측 수치를 정리하였다. *(기준: `Integer[]`, 단위: **$\mu\text{s}$** 중앙값)*

### 18종 알고리즘 실측 비교표 (`Integer`, $N = 10,000$ 및 $N = 100,000$)

| 알고리즘 (구현 변형) | Random $10^4$ | Random $10^5$ | Sorted $10^4$ | Sorted $10^5$ | Reversed $10^4$ | Reversed $10^5$ |
|---|---:|---:|---:|---:|---:|---:|
| **`Arrays.sort()`** *(참조형 TimSort)* | 725 | 9,349 | 6 | **79** | 17 | 203 |
| **`Collections.sort(ArrayList)`** *(TimSort)* | 718 | 9,088 | 5 | 89 | 5* | 83* |
| **`Collections.sort(LinkedList)`** *(TimSort)* | 759 | 9,663 | 28 | 404 | 28* | 407* |
| `selectionSort()` | 40,001 | 4,673,812 | 40,171 | 4,016,646 | 41,544 | 4,186,735 |
| `generalBubbleSort()` | 91,085 | **17,948,573** | 62,933 | 6,410,967 | 114,940 | 11,371,294 |
| `sortedCheckBubbleSort()` | 76,930 | 15,125,045 | 7 | **86** | 106,223 | 9,872,283 |
| `insertionSort()` | 34,784 | 4,643,916 | 41 | 327 | 72,979 | 10,711,633 |
| `maxHeapSort()` | 1,137 | 16,411 | 784 | 9,307 | 819 | 10,060 |
| `minHeapSort()` | 989 | 14,666 | 798 | 9,114 | 757 | 8,571 |
| `Merge.reculsiveSort()` | 962 | 12,915 | 471 | 7,211 | 473 | 7,279 |
| `PingPongMerge.reculsiveSort()` | 747 | 10,551 | 141 | 2,503 | 317 | 4,590 |
| `PingPongMerge.iterativeSort()` | 735 | 10,679 | 128 | 3,270 | 304 | 5,376 |
| `PingPongMerge.naturalSort()` *(공유 보조배열)* | 916 | 12,196 | 10 | 235 | 444 | 7,451 |
| `PingPongMerge.naturalSort()` *(비공유)* | 911 | 12,747 | 13 | **130** | 463 | 6,963 |
| `Quick.recursiveSort(firstPivot)` | 541 | **7,579** | 35,075 | **4,546,668** | 36,499 | **5,170,415** |
| `Quick.recursiveSort(medianOfThree)` | 567 | 8,059 | 81 | **1,384** | 90 | **1,722** |
| `Quick.iterativeSort(medianOfThree)` | 580 | 8,600 | 99 | 1,604 | 108 | 1,787 |
| `Quick.downGradeIterativeSort(medianOfThree)` | 662 | 9,289 | 143 | 2,183 | 151 | 2,869 |

*\* ⚠ 아래 코드 리뷰 A-1절 참고: `SortComparisonApp.java#L171`의 버그로 `Collections.sort`의 `reversed` 행에는 실제 역정렬이 아닌 `sortedList` 측정값이 기록되었다(`ListSortBenchMarkApp` 단독 측정인 보고서 본문 69~71쪽에서는 $N=100,000$ Reversed 기준 ArrayList `195 μs`, LinkedList `426 μs`).*

### 실험에서 도출된 핵심 인사이트 6가지

1. **$O(N^2)$ vs $O(N \log N)$의 극단적 격차**: $N = 100,000$ Random에서 `generalBubbleSort`(`17.95초`)와 `recursiveQuickSort(firstPivot)`(`7.58 ms`)은 무려 **약 2,368배** 차이가 난다.
2. **피벗 전략의 결정적 영향**: `firstPivot` 퀵 정렬은 Random에서 전체 1위(`7,579 μs`)지만 Sorted(`4.55초`) · Reversed(`5.17초`)에서 $O(N^2)$으로 붕괴해 Random 대비 **600~682배** 느려진다. 반면 `medianOfThree` 재귀 퀵 정렬은 Sorted `1,384 μs`, Reversed `1,722 μs`로 **약 3,000배 이상 개선**되어 전 패턴에서 안정적인 $O(N \log N)$을 달성했다.
3. **하이브리드 컷오프(`CALL_SIZE = 10`)의 실측 효과**: `downGradeIterativeSort` 대비 `iterativeSortMedianOfThree`는 Random `9,289 → 8,600 μs`(-7.4%), Sorted `2,183 → 1,604 μs`(-26.5%), Reversed `2,869 → 1,787 μs`(-37.7%)로 모든 패턴에서 뚜렷한 성능 향상을 입증했다.
4. **Ping-Pong & Natural Merge 최적화 효과**: Ping-Pong 기법으로 `b → a` 되복사를 제거하자 Random 기준 `12,915 → 10,551 μs`(-18.3%)로 단축되었으며, Natural Merge는 Sorted에서 `130 μs`로 일반 Merge(`7,211 μs`) 대비 **약 55배** 빨랐다.
5. **HeapSort의 캐시 비지역성 실증**: 같은 $\Theta(N \log N)$임에도 Random에서 `maxHeapSort`(`16,411 μs`)가 `Quick(median)`(`8,059 μs`)보다 약 2배, `TimSort(ArrayList)`(`9,088 μs`)보다 약 1.8배 느리게 나타나, 비연속 인덱스 점프(`2i+1`)에 따른 캐시 미스와 분기 예측 실패를 수치로 확인했다.
6. **자료형 가설(`Int < Double < Product < String`)의 역전 현상 규명**:
   - 보고서는 Random 배열에서 `String`이 `Product`보다 더 빠르게 측정되는 가설 역전을 포착하고, 대소문자 52종 랜덤 문자열에서 **두 문자열의 첫 글자가 다를 확률이 $51/52 \approx 98.1\%$**여서 1글자 비교 후 조기 종료되는 반면, `Product.compareTo()`는 매 비교마다 부동소수점 가중치 곱셈·덧셈을 수행하기 때문이라는 정확한 원인을 도출했다.
   - 또한 제네릭 배열(`Integer[]`)에 `Arrays.sort()`를 호출하면 Dual-Pivot QuickSort가 아니라 참조형 대상 **TimSort**가 동작함을 정확히 구분해 분석했다.

---

## 4. ★ 좋은 코드 관점의 심층 코드 리뷰 및 개선 제안

제출된 21개 Java 파일 전체를 정밀 검토한 결과, **꼬리 재귀 제거 기반 스택 오버플로 방어**, **Ping-Pong 합병 구현**, **함수형 인터페이스 기반 벤치마크 아키텍처** 등 수준 높은 설계가 돋보이는 반면, **실험 수치를 왜곡하는 치명적 버그 4건**과 **자료구조 런타임 결함 · 네이밍/제네릭 개선 포인트**도 함께 발견되었다.

### A. 벤치마크 측정 신뢰성에 직접 영향을 미치는 치명적 버그 4건

#### ❌ 1) `SortComparisonApp.java` — `reversedList` 대신 `sortedList`를 전달한 복사-붙여넣기 버그
- **위치**: [SortComparisonApp.java](src/benchMark/SortComparisonApp.java#L162-L172)
```java
List<Integer> randomList = arrToList(listApp, randomArr);
List<Integer> sortedList = arrToList(listApp, sortedArr);
List<Integer> reversedList = arrToList(listApp, reversedArr);

listApp.timeRecordByPattern("random", randomList, recordBuilders[0]);
listApp.timeRecordByPattern("sorted", sortedList, recordBuilders[1]);
listApp.timeRecordByPattern("reversed", sortedList, recordBuilders[2]); // ❌ sortedList 전달! reversedList 미사용!
```
- **영향**: `SortComparisonApp`이 생성한 엑셀 비교표의 `reversed` 시트에서 `Collections.sort(arrayList)`(`83 μs`)가 `sorted`(`89 μs`)보다 오히려 빠르게 나오고, `LinkedList`(`407 μs`)가 `sorted`(`404 μs`)와 똑같이 나온 진짜 원인이다. 보고서 본문의 단독 벤치마크(`ListSortBenchMarkApp`, ArrayList `195 μs`)와 엑셀 통합 비교표(`83 μs`)가 2배 이상 어긋난 이유도 이 1줄 버그 때문이다.
- **✅ 개선**: `listApp.timeRecordByPattern("reversed", reversedList, recordBuilders[2]);`로 수정.

#### ❌ 2) `ListSortBenchMarkApp.java` & `NotInPlaceSortBenchMarkApp.java` — `timeIdx = 1` 시작 오프바이원 버그
- **위치**: [ListSortBenchMarkApp.java](src/benchMark/ListSortBenchMarkApp.java#L65-L74), [NotInPlaceSortBenchMarkApp.java](src/benchMark/NotInPlaceSortBenchMarkApp.java#L63-L72), [NotInPlaceSortBenchMarkApp.java](src/benchMark/NotInPlaceSortBenchMarkApp.java#L84-L93)
```java
long[] times = new long[repeat];
for (int timeIdx = 1; timeIdx < times.length; timeIdx++) { // ❌ times[0]은 영원히 0L!
    ...
    times[timeIdx] = end - start;
}
double median_us = median_us(times);
```
- **영향**: `times[0]`이 `0L`로 채워진 채 `Arrays.sort(times)`를 수행하므로, `0L`이 항상 맨 앞에 남아 중앙값 인덱스가 실제보다 **1칸 더 빠른 쪽으로 편향**되며 반복 횟수도 `repeat - 1`회만 실행된다(`SortBenchMarkApp.java`는 `timeIdx = 0`으로 정상 구현되어 있어 알고리즘 그룹 간 측정 기준이 비대칭이었다!).
- **✅ 개선**: 세 곳 모두 `for (int timeIdx = 0; timeIdx < times.length; timeIdx++)`로 통일.

#### ❌ 3) `BenchMarkSerive.java` — 정수 나눗셈 절삭 및 `SortComparisonApp` 소규모 벤치마크/CSV 누적 버그
- **위치**: [BenchMarkSerive.java](src/benchMark/BenchMarkSerive.java#L22-L25), [SortComparisonApp.java](src/benchMark/SortComparisonApp.java#L111), [SortComparisonApp.java](src/benchMark/SortComparisonApp.java#L193)
  1. `return times[times.length / 2] / 1000;` — `long / int` **정수 나눗셈** 후 `double`로 암묵 형변환되므로 소수점 이하가 전부 버려진다(`900 ns → 0.0 us`). → `times[times.length / 2] / 1000.0` (및 짝수 길이 배열의 두 중앙값 평균)으로 수정해야 한다.
  2. `SortComparisonApp.miniBenchmark()`가 `getMIN_SIZES()`(`{10, 20, 30, 40, 50}`) 대신 `getSIZES()`(`{1000..100000}`)를 순회한다.
  3. `arrRecordwrite()` / `listRecordwrite()`가 `new FileOutputStream(file, true)`(append 모드)를 사용해 재실행할 때마다 CSV 헤더와 이전 측정값이 파일 뒤에 중복 누적된다(`false`로 덮어쓰기 권장).

#### ❌ 4) 원시형 배열 미측정 & `BenchMarkRun.main()` 주석 처리
- 과제 명세는 `int`, `double` 배열 측정을 요구하나, 제네릭 `T[]` 통합 구조로 인해 `Integer[]`, `Double[]` 래퍼 배열만 측정되었다. 그 결과 Java `Arrays.sort(int[])`의 **Dual-Pivot QuickSort** 성능은 실측되지 못했고 참조형 TimSort만 중복 측정되었다.
- [BenchMarkRun.java](src/benchMark/BenchMarkRun.java#L11-L144)의 `main()`에서 16개 정렬 호출이 주석 처리되어 있어 *"하나의 `main`에서 전체 구동"*이라는 제출 조건을 충족하지 못한다.

---

### B. 정렬 알고리즘 및 직접 구현 자료구조 심층 리뷰

#### 1) [QuickSort.java](src/sort/QuickSort.java) — ✅ 탁월한 꼬리 재귀 방어 vs ⚠ 중복·보초 최적화 여지
- **✅ 가장 돋보이는 설계 (StackOverflowError 완벽 방어)**:
  - 일반적인 재귀 퀵 정렬은 `N = 100,000` 정렬/역정렬 입력에서 첫 값 피벗을 쓰면 재귀 깊이가 100,000에 달해 즉시 `StackOverflowError`로 강제 종료된다.
  - 팀 코드는 [QuickSort.java#L25-L32](src/sort/QuickSort.java#L25-L32)에서 **작은 부분 배열만 재귀 호출하고 큰 부분 배열은 `while (low < high)` 반복문으로 처리(꼬리 재귀 제거)**해, 최악 $O(N^2)$ 입력에서도 **호출 스택 깊이를 $\lfloor \log_2 N \rfloor + 1 \le 17$로 강제 제한**했다. 반복 버전 역시 큰 구간을 먼저 `push`하고 작은 구간을 나중에 `push`해 스택 최대 크기를 $O(\log N)$으로 유지한 모범 구현이다.
  - 또한 `partitionFirstPivot`에서 `< 0`, `> 0` 엄격 비교를 사용해 **모든 원소가 같은 배열에서도 균형 분할**을 유지한다.
- **⚠ 개선 포인트**:
  - `iterativeSortMedianOfThree`와 `downGradeIterativeSortMedianOfThree`는 40줄 이상 거의 동일하므로 `boolean useInsertionCutoff` 매개변수(또는 내부 공통 헬퍼)로 중복 제거 권장.
  - `partitionMedianOfThree`가 `arr[low] <= arr[mid] <= arr[high]`를 이미 정렬해 놓고도 `swap(low, mid)`만 수행해 `arr[low]`와 `arr[high]`의 보초(Sentinel) 성질을 활용하지 못한다.
  - 타입 경계를 `Merge`와 일관되게 `<T extends Comparable<? super T>>`로 통일하는 것이 좋다.

#### 2) [PingPongMerge.java](src/sort/PingPongMerge.java) & [Merge.java](src/sort/Merge.java) — Ping-Pong 불변식과 가독성
- **✅ 핵심 동작 원리 정확 구현**:
  - `PingPongMerge.reculsiveSort(copy, input, ...)`에서 재귀 깊이마다 `(dst, src)`를 교대 전달해 매 합병마다의 `b → a` 복사를 제거했다.
  - 특히 이미 정렬된 구간(`isless(src[midIdx], src[midIdx + 1])`)에서 일반 MergeSort처럼 그냥 `return;`하면 부모 호출이 `dst`에서 이전 쓰레기 값을 읽는 버그가 생기는데, 팀은 이를 정확히 파악하고 `src → dst` 복사를 수행했다([PingPongMerge.java#L19-L21](src/sort/PingPongMerge.java#L19-L21)).
- **⚠ 개선 포인트**:
  - `for (int idx = lowIdx; idx <= highIdx; idx++) dst[idx] = src[idx];` 대신 **`System.arraycopy(src, lowIdx, dst, lowIdx, highIdx - lowIdx + 1)`**을 사용하면 JVM 네이티브 메모리 블록 복사로 속도가 더 빨라진다.
  - `naturalSort()`([PingPongMerge.java#L60-L99](src/sort/PingPongMerge.java#L60-L99))는 정렬 완료를 감지한 마지막 패스(`merged = false`) 끝에서도 `src`/`dst`를 한 번 더 스왑한 뒤 `if (dst == copy)`로 역산해 복사한다. 동작은 맞지만 유지보수자가 버그로 오해하기 매우 쉬운 취약한 불변식이므로 `if (!merged) break;` 후 `if (src == copy)`로 작성하는 편이 훨씬 명확하다.
  - 두 `naturalSort` 오버로드의 40줄 중복 코드 제거 및 `reculsiveSort` → `recursiveSort` 오타 수정 필요.

#### 3) [HeapSort.java](src/sort/HeapSort.java) — ❌ `minHeapSort`의 동치 키 불필요 교환 & $O(N)$ 메모리 낭비
- **위치**: [HeapSort.java#L41-L78](src/sort/HeapSort.java#L41-L78)
  - `downheapMin`에서 `!isless(arr[parentIdx], arr[childIdx])` 즉 `parent >= child` 조건을 써서 **부모와 자식의 값이 같을 때도 불필요하게 교환**이 일어난다(`isless(arr[childIdx], arr[parentIdx])` 즉 `child < parent`가 정확!).
  - 최소 힙으로 오름차순 결과를 얻기 위해 `MyQueue<T>`에 모든 원소를 복사(`O(N)` 추가 공간)했다가 다시 배열에 덮어쓰고 있어, 힙 정렬의 핵심 장점인 **In-place $O(1)$ 공간 복잡도**를 스스로 잃었다.

#### 4) [MyStack.java](src/utility/MyStack.java) & [MyQueue.java](src/utility/MyQueue.java) — ❌ 잠재적 런타임 버그 3건
- **`MyStack.clear()` [MyStack.java#L22-L25](src/utility/MyStack.java#L22-L25)**:
  ```java
  public void clear() {
      data = (T[]) new Object[DEFAULT_CAPACITY];
      top = 0; // ❌ capacity = DEFAULT_CAPACITY; 누락!
  }
  ```
  배열이 16칸으로 커진 뒤 `clear()`를 호출하면 실제 배열 길이는 4인데 `capacity`가 16으로 남아 있어 5번째 `push()`에서 `ArrayIndexOutOfBoundsException`이 발생한다!
- **`MyStack.pop()` [MyStack.java#L39-L46](src/utility/MyStack.java#L39-L46)**: `data[top] = null;` 처리가 없어 팝된 객체 참조가 GC되지 않는 **Loitering(메모리 누수)** 발생.
- **`MyQueue.getFront()` & `MyQueueIterator` [MyQueue.java#L18,L109](src/utility/MyQueue.java#L18)**:
  `queue[front + 1]` 및 `index = front + 1`에 **`% capacity`가 누락**되어, 원형 큐에서 `front == capacity - 1`인 상태로 호출되면 즉시 `ArrayIndexOutOfBoundsException`이 발생한다! *(이번 실험에서는 `enqueue`만 반복하고 `dequeue`를 호출하지 않아 우연히 드러나지 않았을 뿐이다.)*

#### 5) [Product.java](src/utility/Product.java) · 네이밍 · 제네릭 · 객체지향 설계 (과제 1 공통 피드백 기준)
- **`Product` 생성자 ([Product.java#L11-L16](src/utility/Product.java#L11-L16))**: `rnd.nextInt()`는 음수(`-21억 ~ +21억`)도 생성하므로 판매수·조회수·리뷰수가 음수가 된다(`rnd.nextInt(100_000)` 등 비음수 권장). 또한 평균 평점(`rating`)은 `int(1..5)`보다 `double(1.0..5.0)`이 명세 의도에 더 부합한다.
- **오타 일괄 정리**:
  - 클래스/인터페이스명: `BenchMarkSerive` → `BenchMarkService`, `FactoryFucntion` → `FactoryFunction`
  - 메소드/문자열: `reculsiveSort` → `recursiveSort`, `"invlalid sortAlgorithm"` → `"Invalid sort algorithm"`, `IterativePingPoingMergeSort` → `IterativePingPongMergeSort`, `naturalSortSharedhAux` → `naturalSortSharedAux`, `medainOfThree` → `medianOfThree`
  - 패키지명: `benchMark` → `benchmark` (Java 표준 소문자 컨벤션)
- **상속 오용 및 캡슐화**: `SortBenchMarkApp`, `NotInPlaceSortBenchMarkApp`, `ListSortBenchMarkApp`, `SortComparisonApp`이 모두 `BenchMarkSerive`를 `extends`하고 있으나 이는 IS-A 관계가 아니므로 **합성(Composition)**이 바람직하다. 또한 `getSIZES()`가 내부 `int[]` 참조를 그대로 반환해 외부에서 배열을 변조할 수 있고, `SortBenchMarkRegistry`가 Raw Type 배열(`ListSortBenchMarkApp[]`)을 사용해 `-Xlint:all` 기준 **68개의 컴파일러 경고**를 발생시킨다.

---

## 5. 미제출 파트 보완 정리 (Part 1 안정성 & Part 3 비비교 정렬)

팀 제출물에서 누락된 Part 1(5점)과 Part 3(10점)의 핵심 모범 풀이 방향을 정리해 학습 기록을 완결한다.

### Part 1 보완 — Stable Sort 증명 & Non-Stable Sort 반례 (5점)

- **Stable Sort (원리 설명)**:
  - **Insertion Sort**: 정렬된 구간을 뒤에서 앞으로 탐색할 때 `arr[prev] > target`(엄격 비교)인 동안만 뒤로 밀므로, `arr[prev] == target`이면 그 바로 뒤에 삽입되어 입력 순서가 보존된다.
  - **Merge Sort**: 두 정렬 구간을 병합할 때 `left[i] <= right[j]`이면 왼쪽(입력상 앞) 원소를 먼저 출력 배열에 복사하므로 동일 키의 상대 순서가 유지된다.
  - **Radix Sort (LSD)**: 각 자릿수 패스에서 안정 정렬(계수 정렬의 `startIndex[digit]++` 순차 배치 또는 버킷 큐의 FIFO)을 사용하므로, 같은 자릿수 값을 가진 원소들은 이전 패스의 순서를 그대로 유지한다.
- **Non-Stable Sort (최소 반례)**:
  - **Selection Sort**: `[20ₐ, 20_b, 10]` → 1회전에서 최솟값 `10`과 `20ₐ` 교환 → `[10, 20_b, 20ₐ]` (역전!)
  - **Shell Sort** ($h = 2$): `[30, 20ₐ, 20_b, 10]` → `h = 2`에서 `a[1](20ₐ)`과 `a[3](10)` 교환 → `[30, 10, 20_b, 20ₐ]` → `h = 1` 삽입 정렬 후 `[10, 20_b, 20ₐ, 30]` (역전!)
  - **Quick Sort** (첫 원소 피벗 양방향 `partition`): `[20ₐ, 20_b, 10]` → `i` 정지, `j=2(10)` 교차 → 피벗 `20ₐ`와 `10` 교환 → `[10, 20_b, 20ₐ]` (역전!)
  - **Heap Sort** (Max Heap): `[20ₐ, 20_b, 10]` → 이미 최대 힙 → 루트 `20ₐ`와 마지막 `10` 교환 → `[10, 20_b | 20ₐ]` → 다음 추출 후 `[10, 20_b, 20ₐ]` (역전!)

### Part 3 보완 — 비비교 정렬(내림차순) 산술 연산 vs 비트 논리 연산 (10점)

$[0, 2^8-1]$ 및 $[0, 2^{16}-1]$ 범위의 `unsigned int` 배열을 **내림차순** LSD 기수 정렬할 때, 자릿수 추출 3가지 방식의 핵심 차이:

```java
// 1) 10진수 모듈러 연산 (R = 10, 16비트 기준 5패스): 나눗셈 + 나머지 산술 비용 큼
int digitDec = (value / pow10[pass]) % 10;     // pow10 = {1, 10, 100, 1000, 10000} 사전 캐싱!

// 2) 16진수 모듈러 연산 (R = 16, 16비트 기준 4패스): 패스 수 감소, 여전히 나눗셈/나머지
int digitHexMod = (value / pow16[pass]) % 0x10; // pow16 = {1, 16, 256, 4096}

// 3) ✅ 16진수 마스킹(&) + 시프트(>>) 연산 (R = 16, 4패스): 단일 CPU 사이클 논리 연산!
int digitHexBit = (value >>> (pass * 4)) & 0xF;
```

- **내림차순(Descending) 안정 배치 요령**: 계수 정렬의 누적 시작 인덱스를 `r = R - 1`부터 `0`까지 **역순으로 누적**하거나(`digit`을 `R - 1 - digit`로 반전 매핑), 버킷 큐를 `bucket[R-1] → ... → bucket[0]` 순으로 회수하면 추가 역순 복사 없이 단번에 안정적인 내림차순 정렬이 완성된다.
- **예상 성능 순위**: `Counting-Radix(비트 &/>>>)` < `Counting-Radix(% 0x10)` < `Counting-Radix(% 10)` < `Bucket-Radix(노드 할당/포인터 오버헤드)`이며, $N$이 충분히 클 때(예: $N \ge 100,000$, 8비트 2패스 / 16비트 4패스) $O(d(N + R))$ 선형 시간의 Counting-Radix(비트 연산)가 비교 정렬 최고 속도인 QuickSort($O(N \log N)$)를 명확히 앞선다.

---

[🏠 자료구조](../../README.md) · [📖 10주차 학습 가이드](../../week10-sorting/README.md) · **📮 과제 5**
