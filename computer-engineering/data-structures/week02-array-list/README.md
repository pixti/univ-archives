# Week 02: 리스트 — 배열로 구현한 리스트

[🏠 자료구조](../README.md) · **2주차 학습 가이드** · [2-1](2-1-array-list.md) · [2-2](2-2-polynomial.md) · [2-3](2-3-sparse-matrix.md) · [2-4 퀴즈](2-4-quiz.md)

[◀ 1주차: ADT와 알고리즘 분석](../week01-intro/README.md) · 다음: [2-1. 리스트 ADT와 배열 리스트 ▶](2-1-array-list.md)

자료구조(GA1004) 2주차 정리이다. 교안(`week2-리스트-배열.pdf`, 45쪽)과 2주차 수업 녹음(1~3차시), 수업 필기 및 출석퀴즈를 빠짐없이 반영하고, 교안과 퀴즈의 모든 시각 자료를 14종의 SVG로 재현하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 과제 감점 요소, 교안 코드 오타 |
| ★ | 시험 출제 예상, 과제 평가 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 학습 목표

1. **리스트(List) ADT**의 개념과 자바 `interface`를 통한 명세를 이해하고, **배열(Array)** 기반 리스트(`ArrayList`)의 메모리 구조 · 임의 접근($O(1)$) · 시프팅($O(N)$) · 동적 재할당(`resize()`, 상각 $O(1)$)을 직접 구현한다.
2. 배열을 실제 문제에 적용하는 대표 응용 두 가지 — **다항식(Polynomial)**과 **희소 행렬(Sparse Matrix)** — 을 통해 자료구조 선택과 **개발자 간 저장 약속(정렬 불변식)**이 시간 · 공간 복잡도에 미치는 결정적 영향을 이해한다.
3. 자바의 **Call by Value**(기본형 값 복사 vs 배열 · 객체 참조 주소 복사)와 객체지향 설계 원칙(캡슐화, 단일 책임 원칙, 제네릭)을 출석퀴즈와 예제로 체화한다.

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 2-1 | [리스트 ADT와 배열 리스트](2-1-array-list.md) | 리스트 개념 · 구현 4종, List ADT · 인터페이스, 기본형 vs 참조형 배열, 주소 계산 $O(1)$, 삽입/삭제 시프팅 $O(N)$, `IntegerArrayList` · `ArrayList<E>`(Generic · `Comparable`), `Scoreboard` 비오름차순 삽입, 동적 `resize()`(2배 확장 · 3/4 공백 시 1/2 축소 · `protected` 캡슐화), 상각분석 $O(1)$, ★ 배열 vs 연결 리스트 비교 | 배열 vs 연결 리스트, 리스트 ADT 매핑, 기본형/참조형 배열, 삽입 시프트, `Scoreboard` 삽입, `resize()` 2배 확장, `remove()`와 1/2 축소 |
| 2-2 | [배열 응용 (1): 다항식](2-2-polynomial.md) | 다항식 구성 요소(계수 · 지수 · 차수), [표현 1] 배열 인덱스 매핑(`maxDegree`, `coef[]`)과 희소 다항식의 한계, [표현 2] 0이 아닌 항의 나열(`Term`, `termArray[]`, `termCnt`), 두 포인터(Two Pointers) 병합 덧셈 $O(m+n)$, ★ 지수 내림차순 정렬 약속(위배 시 $O(m \cdot n)$), 표현 1 vs 표현 2 비교 | [표현 1] 인덱스 매핑, [표현 2] `Term` 배열 덧셈 · 2배 확장 및 미정렬 비교 |
| 2-3 | [배열 응용 (2): 희소 행렬](2-3-sparse-matrix.md) | 2차원 배열 행 우선(Row-major) 저장과 일반 곱셈 $O(N^3)$, 3원소 쌍 `<row, col, value>`(`MatrixTerm`, `SparseMatrix`), ★ 행 · 열 오름차순 약속, 희소 행렬 덧셈 $O(N+M)$, 전치 3단계(Brute-Force $O(N^2)$ → 열 우선 검색 $O(C \cdot N)$ → ★ `FastTranspose` $O(C+N)$), 희소 행렬 곱셈($B^T$ 활용 · 가짜 원소 Sentinel · 5분기 · $O(C_B T_A + R_A T_B)$) | 3원소 쌍과 전치 행렬, Brute-Force 전치, `FastTranspose` 예약석 인덱싱, $B^T$ 활용 희소 행렬 곱셈 |
| 2-4 | [2강 출석퀴즈 & 과제 설계 가이드](2-4-quiz.md) | Call by Value 추적(`int[]`, `int`, `MyInteger` 전달 결과 분석), Stack · Heap 메모리 프레임 변화, 수업 중 강조된 과제 설계 체크리스트(SOLID · 원본 불변 · 일반화 테스트 · 병합 $O(N+M)$ · 입력 재검증) | 출석퀴즈 Stack & Heap 메모리 변화도 |

## 💻 첨부 자바 예제 코드

| 파일 | 주제 | 설명 |
|---|---|---|
| [List.java](List.java) | 리스트 ADT | `java.util.List`를 단순화한 제네릭 `List<E>` 인터페이스 (Goodrich) |
| [ArrayList.java](ArrayList.java) | 동적 배열 리스트 | `List<E>` 구현, `checkIndex()`, 2배 `resize()`, GC 배려 `data[size-1] = null` 포함 |
| [Polynomial1.java](Polynomial1.java) | 다항식 [표현 1] | 인덱스 = 지수 매핑, `add()` 및 최고차항 상쇄 시 차수 재조정 구현 |
| [Term.java](Term.java) | 다항식 항 클래스 | `(coef, exp)` 캡슐화 및 `compareWithExp()` 지수 비교 메소드 |
| [Polynomial2.java](Polynomial2.java) | 다항식 [표현 2] (`for`) | 0이 아닌 항만 저장, `push()` 동적 2배 확장, `for`문 기반 두 포인터 `add()` |
| [Polynomial2_2.java](Polynomial2_2.java) | 다항식 [표현 2] (`while`) | `Polynomial2`와 동일 로직의 `while`문 기반 `add()` 비교 구현 |
| [SparseMatrix.java](SparseMatrix.java) | 희소 행렬 | `MatrixTerm`, `fastTranspose()` ($O(C+N)$), `multiply()` (Sentinel 활용) 완전 구현 |

---

[🏠 자료구조](../README.md) · **2주차 학습 가이드** · [2-1](2-1-array-list.md) · [2-2](2-2-polynomial.md) · [2-3](2-3-sparse-matrix.md) · [2-4 퀴즈](2-4-quiz.md)

[◀ 1주차: ADT와 알고리즘 분석](../week01-intro/README.md) · 다음 주차: [3주차: 연결 리스트 ▶](../week03-linked-list/README.md)
