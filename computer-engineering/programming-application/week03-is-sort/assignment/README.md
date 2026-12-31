# 3강 과제 1: 오른쪽 정렬 별 삼각형 · 숫자 삼각형

[🏠 프로그래밍응용](../../README.md) · [◀ 3주차 학습 노트](../README.md) · **📮 3강 과제 1**

2026년 3월 17일 출제 · 3월 24일 수업 시작 시 개별 실행 점검으로 진행된 프로그래밍응용 1차 과제 정리이다. 원본 제출 코드 [App.java](App.java)는 그대로 보존하고, 자료구조 과목의 좋은 코드 기준을 적용해 리팩터링한 [StarAndNumberPattern.java](refactored/StarAndNumberPattern.java)와 비교·분석하였다.

---

## 1. 과제 명세

아래 두 가지 패턴과 마지막 줄 작성자 표기(`학번 - 이름` 형식)를 순서대로 출력하는 자바 프로그램을 작성한다.

```text
    *     <-- 공백 4개, 별 1개
   **     <-- 공백 3개, 별 2개
  ***     <-- 공백 2개, 별 3개
 ****     <-- 공백 1개, 별 4개
*****     <-- 공백 0개, 별 5개

1
22
333
4444
55555
학번 - 이름
```

---

## 2. 패턴별 반복문 인덱스 규칙 분석

### ① 패턴 1: 오른쪽 정렬 별 삼각형

바깥 루프 `row`가 `1`부터 `N(= 5)`까지 증가할 때, 각 행의 총 너비 `N`을 공백과 별이 나누어 가진다:

$$\text{공백 개수} + \text{별 개수} = (N - \text{row}) + \text{row} = N$$

| 행 (`row`) | 공백 루프 (`1 .. 5 - row`) | 별 루프 (`1 .. row`) | 출력 결과 |
|:---:|:---:|:---:|---|
| 1 | 4회 | 1회 | `    *` |
| 2 | 3회 | 2회 | `   **` |
| 3 | 2회 | 3회 | `  ***` |
| 4 | 1회 | 4회 | ` ****` |
| 5 | 0회 | 5회 | `*****` |

### ② 패턴 2: 행 번호 숫자 삼각형

- 바깥 루프 `row`가 `1..5`, 안쪽 루프 `count`가 `1..row`까지 반복하면서 **`System.out.print(row);`**를 출력한다.
- 💡 **핵심 비교 (`row` vs `count`)**:
  - `print(row)`를 출력하면 현재 줄 번호가 반복된다 (`1`, `22`, `333`, `4444`, `55555`) ✅
  - `print(count)`를 출력하면 매 줄 1부터 증가하는 숫자가 출력된다 (`1`, `12`, `123`, `1234`, `12345`)

---

## 3. 원본 코드 리뷰 & 리팩터링 개선 포인트

- **원본 제출 코드 (보존)**: [App.java](App.java)
- **리팩터링 코드**: [refactored/StarAndNumberPattern.java](refactored/StarAndNumberPattern.java)

| 점검 항목 | ❌ 원본 `App.java` 아쉬운 점 | ✅ 리팩터링 `StarAndNumberPattern.java` 개선 |
|---|---|---|
| **매직 넘버 상수화** | 숫자 `5`가 코드 3곳에 하드코딩됨 (높이 변경 시 누락 위험) | `private static final int PATTERN_HEIGHT = 5;` 상수화 + 매개변수 `height` 전달 |
| **단일 책임 원칙 (SRP)** | `main()` 안에 두 패턴의 중첩 루프가 모두 들어 있어 가독성 저하 | `printRightAlignedStars(int height)`, `printRowNumberTriangle(int height)` 메소드로 분리 |
| **의미 있는 변수명** | `i, j, k`만 사용해 공백 루프와 별 루프의 역할이 한눈에 안 보임 | `row`, `space`, `star`, `count`로 역할 명시 |
| **경계값 검증** | 높이가 `0` 이하일 때의 방어 로직 없음 | `if (height <= 0) return;` 가드 절 추가 |
| **개인정보 분리** | 공개 저장소 코드에 학번·실명이 직접 하드코딩됨 | 리팩터링 버전은 `AUTHOR_PLACEHOLDER = "학번 - 이름"`으로 익명화 |

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [4-4. 중첩 for문과 패턴 출력](../../../java-programming/week04-iteration/1-lecture/4-4-break-continue-nested-for-foreach.md)
- **자료구조 (좋은 코드 원칙)**: [과제 1: 매직 넘버 상수화 · 단일 책임(SRP) · 네이밍 체크리스트](../../../data-structures/assignments/hw1-basics/README.md)

---

[🏠 프로그래밍응용](../../README.md) · [◀ 3주차 학습 노트](../README.md) · **📮 3강 과제 1**
