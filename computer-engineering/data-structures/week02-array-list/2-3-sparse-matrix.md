# 2-3. 배열 응용 (2): 희소 행렬 (Sparse Matrix)

[🏠 2주차 학습 가이드](README.md) · [2-1](2-1-array-list.md) · [2-2](2-2-polynomial.md) · **[📖 2-3](2-3-sparse-matrix.md)** · [2-4 퀴즈](2-4-quiz.md)

[◀ 2-2. 배열 응용 (1): 다항식](2-2-polynomial.md) · 다음: [2-4. 2강 출석퀴즈 & 과제 설계 가이드 ▶](2-4-quiz.md)

---

## 1. 일반 행렬(2차원 배열)과 희소 행렬의 필요성

### 2차원 배열 표현과 행 우선 저장(Row-Major Order)

- 크기 $m \times n$인 행렬 `a[m][n]`은 총 $m \times n$개의 원소를 가진다.
- **물리 메모리는 1차원**이다. 컴퓨터는 2차원 배열을 저장할 때 관례상 **행 우선 표기법(Row-Major Order)**에 따라 `0행 → 1행 → 2행 ...` 순서로 일렬로 배치한다.
- 따라서 임의 위치 `(i, j)`의 주소는 $\text{Base} + (i \times n + j) \times \text{원소 크기}$로 **$O(1)$ 임의 접근**이 가능하다.

### 희소 행렬(Sparse Matrix)이란 무엇인가

$$\frac{\text{0이 아닌 원소 수}}{\text{전체 원소 수}} \ll 1 \quad (\text{대부분의 원소가 } 0\text{인 행렬})$$

- 💡 **실무 비유 (유튜브 · 쇼핑몰 추천 시스템)**:
  - 수백만 명의 사용자 × 수천만 개의 영상(또는 상품) 행렬에서 클릭하지 않은 항목은 `0`, 클릭 · 평점만 0이 아닌 점수로 기록된다.
  - 이런 초대형 행렬(예: $10^6 \times 10^6$)을 일반 2차원 배열로 만들면 아예 메모리에 올릴 수조차 없으며, 클러스터링이나 행렬 곱셈을 수행할 때 대부분이 무의미한 $0 \times 0$ 연산으로 시간을 허비하게 된다.
- **일반 2차원 배열 행렬 곱셈의 비용**:
  ```java
  for (int i = 0; i < mat1.rows; i++) {
      for (int j = 0; j < mat2.cols; j++) {
          int sum = 0;
          for (int k = 0; k < mat1.cols; k++) {
              sum += mat1[i][k] * mat2[k][j];
          }
          result[i][j] = sum;
      }
  }
  ```
  - 결과 행렬의 $N^2$칸을 채우기 위해 한 칸마다 $N$번 곱셈을 수행하므로 **$O(N^3)$**이 걸린다. ($1000 \times 1000$ 행렬이면 0이 대부분이어도 **10억 번** 연산!)

---

## 2. 효율적인 희소 행렬 표현: 3원소 쌍(Triple)

다항식 [표현 2]와 동일한 전략으로, **0이 아닌 유효한 원소만 `<행(row), 열(col), 값(value)>` 3원소 쌍(Triple)**으로 저장한다.

```java
class MatrixTerm {
    private int row;    // 행 번호
    private int col;    // 열 번호
    private int value;  // 0이 아닌 값
}

public class SparseMatrix {
    private int rowSize;          // 전체 행의 수 (정방행렬이 아닐 수 있으므로 둘 다 보관)
    private int colSize;          // 전체 열의 수
    private int termCnt;          // 0이 아닌 항의 총 개수
    private MatrixTerm[] array;   // 3원소 쌍 배열
}
```

![희소 행렬의 3원소 쌍 표현과 전치 행렬 비교](images/sparse-matrix-triple.svg)

### ★ 저장 불변식: "엄격한 행 우선 · 열 오름차순 약속"

1. **제1원칙 (행 오름차순)**: 0행의 원소들을 먼저 저장한 뒤, 1행, 2행, … 순서로 저장한다.
2. **제2원칙 (동일 행 내 열 오름차순)**: 같은 행 안에서는 열 인덱스가 작은 것부터 큰 순서로 저장한다.

- **연산 종료 보장**: `rowSize`, `colSize`, `termCnt` 세 메타데이터를 반드시 함께 보관해야 한다.
- **덧셈(`Addition`)의 효율**: 이 정렬 약속이 지켜지면 두 희소 행렬의 덧셈은 다항식 덧셈과 똑같은 **두 포인터 병합**으로 **$O(N + M)$** 선형 시간에 끝난다($N, M$은 각 행렬의 0이 아닌 항 수).

---

## 3. 희소 행렬의 전치(Transpose): 3단계 진화

전치 행렬 $A^T$는 원본 행렬 $A$의 각 원소 `(row, col, value)`의 행과 열을 맞바꾼 `(col, row, value)` 행렬이다. 단, **전치 결과 역시 반드시 "행 오름차순 · 열 오름차순" 저장 약속을 만족해야 한다!**

### 방법 1: Brute-Force 방식 — $O(N^2)$

![희소 행렬 전치 1: Brute-Force 방식의 문제점](images/sparse-transpose-bruteforce.svg)

1. 모든 항의 `(i, j, value)`를 단순히 `(j, i, value)`로 교환한다 → $O(N)$ ($N = \text{termCnt}$).
2. **치명적 문제**: 교환 직후 배열을 보면 행 번호가 `0 → 3 → 5 → 1 → 2 → 3 → 0 → 2`로 **행 우선 약속이 완전히 깨져 있다**.
   - ❌ **정렬하지 않고 그대로 덧셈 등에 넘기면?** 두 포인터 병합이 불가능해져 상대 행렬 전체를 매번 뒤져야 하므로 덧셈마저 **$O(N^2)$**으로 망가진다.
   - ❌ **올바른 순서로 다시 정렬한다면?** 단순 정렬(삽입/버블 등)에 최악 **$O(N^2)$**의 비용과 원소 시프팅이 발생한다.
- 💡 교안 p.34 제목에 *"Bruce-Force"*라고 오타가 나 있으나 정식 용어는 **Brute-Force(무차별 대입)**이다.

### 방법 2: 열 우선 검색 방법 (Column-Priority Search) — $O(\text{colSize} \cdot \text{termCnt})$

재정렬 비용을 없애기 위해, **전치 행렬의 0행(즉 원본의 0열)부터 차례대로 찾아 복사**하는 아이디어이다.

```java
public SparseMatrix transpose() {
    SparseMatrix transMatrix = new SparseMatrix(colSize, rowSize, termCnt);
    if (termCnt > 0) {
        int currentB = 0;
        for (int c = 0; c < colSize; c++) {           // 원본의 각 열 c = 0 .. colSize-1
            for (int i = 0; i < termCnt; i++) {       // 모든 0이 아닌 항을 스캔
                if (array[i].col == c) {
                    transMatrix.array[currentB] =
                        new MatrixTerm(c, array[i].row, array[i].value);
                    currentB++;
                }
            }
        }
        transMatrix.termCnt = termCnt;
    }
    return transMatrix;
}
```

- **정렬 자동 보장**: 원본 배열이 이미 행 오름차순으로 정렬되어 있으므로, 열 `c`를 `0`부터 순서대로 스캔해 담으면 결과 `transMatrix`는 **행 오름차순 · 열 오름차순이 자동으로 완성**된다.
- **추가 공간 복잡도**: 인덱스 변수 `c`, `i`, `currentB`만 사용하므로 **$O(1)$**.
- **시간 복잡도**:
  - 일반적 경우: **$O(\text{colSize} \cdot \text{termCnt})$** (원본 리스트를 `colSize`번 **중복 스캔**하는 비효율이 존재한다).
  - **최악의 경우 (밀집 행렬, $\text{termCnt} = \text{rowSize} \cdot \text{colSize}$)**: **$O(\text{rowSize} \cdot \text{colSize}^2)$**까지 치솟는다!
  - 일반 2차원 배열 전치(`b[j][i] = a[i][j]`)가 $O(\text{rowSize} \cdot \text{colSize})$인 것과 비교하면, **공간을 아끼려다 시간을 크게 희생한 결과**이다.

### ★ 방법 3: 빠른 전치 (`FastTranspose`) — $O(\text{colSize} + \text{termCnt})$

열 우선 검색의 **중복 스캔**을 없애기 위해 **약간의 추가 배열(공간)을 투자해 단 한 번의 스캔(Single Pass)으로 정렬된 위치에 꽂아 넣는** **Space-Time Trade-off**의 교과서적 모범 사례이다.

![희소 행렬 전치 3: FastTranspose 사전 인덱싱 동작 원리](images/sparse-fast-transpose.svg)

#### 3단계 알고리즘 ("사물함 크기 & 시작 번호 예약석" 비유)

1. **1단계 — 각 열의 원소 수 세기 (`rowSize` / `EACH_ROW_SIZE`)**:
   - 원본을 한 번 훑으며 `rowSize[array[i].col]++`로 **전치 행렬의 각 행(= 원본의 각 열)에 몇 개의 원소가 들어갈지(사물함 크기)** 센다 → $O(\text{termCnt})$.
   - 예: `[0]→2, [1]→1, [2]→2, [3]→2, [4]→0, [5]→1`.
2. **2단계 — 각 행의 시작 인덱스 계산 (`rowStart` / `ROW_START`)**:
   - `rowStart[0] = 0;`
   - `rowStart[i] = rowStart[i - 1] + rowSize[i - 1];` (누적 합) → $O(\text{colSize})$.
   - **전치 행렬의 각 행이 결과 배열의 몇 번 인덱스부터 시작할지(사물함 시작 번호)**를 미리 확정한다.
   - 예: `0행 → 0번`, `1행 → 2번`, `2행 → 3번`, `3행 → 5번`, `4행 → 7번`, `5행 → 7번`.
3. **3단계 — 원본 1회 스캔으로 즉시 배치**:
   - 원본의 각 원소 `array[i]`를 보며 `j = rowStart[array[i].col]` 자리에 즉시 전치해 넣고, 다음 같은 열 원소가 올 수 있도록 **`rowStart[array[i].col]++`**로 예약 번호를 1 증가시킨다 → $O(\text{termCnt})$.

```java
// SparseMatrix.java의 fastTranspose() 핵심 구현
public SparseMatrix fastTranspose() {
    SparseMatrix b = new SparseMatrix(cols, rows, termCnt);
    b.termCnt = this.termCnt;

    if (termCnt > 0) {
        int[] rowSize = new int[cols];   // 자바는 new int[] 시 자동으로 0 초기화
        int[] rowStart = new int[cols];

        // 1단계: 원본 각 열(= 전치행렬 각 행)의 원소 개수 계산 -> O(termCnt)
        for (int i = 0; i < termCnt; i++) {
            rowSize[array[i].col]++;
        }

        // 2단계: 전치행렬 각 행의 시작 위치 계산 -> O(cols)
        rowStart[0] = 0;
        for (int i = 1; i < cols; i++) {
            rowStart[i] = rowStart[i - 1] + rowSize[i - 1];
        }

        // 3단계: 원본 1회 스캔으로 정확한 위치에 바로 배치 -> O(termCnt)
        for (int i = 0; i < termCnt; i++) {
            int j = rowStart[array[i].col];
            b.array[j] = new MatrixTerm(array[i].col, array[i].row, array[i].value);
            rowStart[array[i].col]++;
        }
    }
    return b;
}
```

- **전체 시간 복잡도**: $O(\text{colSize}) + O(\text{termCnt}) + O(\text{colSize}) + O(\text{termCnt}) = \mathbf{O(\text{colSize} + \text{termCnt})}$.
  - 밀집 행렬($\text{termCnt} = R \cdot C$)이어도 $O(R \cdot C)$로 일반 2차원 배열 전치와 동급이며, 희소 행렬에서는 압도적으로 빠르다!
- **추가 공간 복잡도**: `rowSize`, `rowStart` 두 배열 → $O(\text{colSize})$.
- ⚠ **교안 p.38 의사코드의 C++ 문법 잔재 및 오타 주의**:
  - 교안 p.38은 Horowitz C++ 원서 코드를 자바로 옮기는 과정에서 남은 C++ 잔재가 섞여 있다:
    1. `SparseMatrix b(colSize, rowSize, termCnt);` → 자바에서는 `new SparseMatrix(...)`로 생성해야 한다.
    2. `fill(rowSize, rowSize+colSize, 0);` → C++ STL 문법이다. 자바는 `new int[colSize]`만으로 자동 `0` 초기화된다.
    3. `for (i = 0; i < termcnt; i++)` → `int i` 선언 누락 + `termcnt` 대소문자 오타(`termCnt`).
    4. `b.array[j].row = ...` → 자바에서 `new MatrixTerm[n]`은 참조 배열만 만들므로 `b.array[j]` 객체가 `null`이다. 반드시 `new MatrixTerm(...)`으로 객체를 생성해 넣어야 `NullPointerException`을 피할 수 있다! (첨부된 [SparseMatrix.java](SparseMatrix.java)는 이 오류들이 모두 수정된 정상 자바 코드이다.)

### 전치 알고리즘 3종 비교

| 방식 | 시간 복잡도 | 최악(밀집) 시간 | 추가 공간 | 특징 |
|---|---|---|---|---|
| **Brute-Force** | $O(N^2)$ | $O((R \cdot C)^2)$ | $O(1)$ | 단순 교환 후 행 우선 약속 붕괴 → 재정렬 필요 |
| **열 우선 검색** | $O(C \cdot N)$ | $O(R \cdot C^2)$ | $O(1)$ | 정렬 자동 유지, 하지만 리스트를 $C$번 중복 스캔 |
| **FastTranspose** ★ | **$O(C + N)$** | **$O(R \cdot C)$** | $O(C)$ | **Space-Time Trade-off**: 단 1회 스캔으로 정렬 완료 |

---

## 4. 희소 행렬의 곱셈 (`multiply()`)

### 왜 두 번째 행렬 $B$를 먼저 `fastTranspose()` 하는가?

행렬 $A(m \times n)$와 $B(n \times p)$의 곱 $D(m \times p)$는 다음 수식으로 정의된다.

$$d_{ij} = \sum_{k=0}^{n-1} a_{ik} b_{kj} \quad (0 \le i < m,\; 0 \le j < p)$$

![희소 행렬 곱셈에서 B를 전치하는 이유와 수행 과정](images/sparse-multiply-transpose.svg)

- **문제점**:
  - 희소 행렬은 **행 우선**으로 저장되어 있으므로 $A$의 $i$번째 행 원소들은 배열에 연속으로 모여 있다.
  - 반면 곱셈은 **$A$의 행 × $B$의 열**을 요구한다. $B$의 같은 열($j$열) 원소들은 0인 항이 생략된 채 3원소 쌍 배열 곳곳에 불규칙하게 흩어져 있어, 매 열마다 $B$ 전체를 뒤져야 하는 심각한 비효율이 발생한다.
- **해결책 — 함수 재사용과 수학적 발상**:
  - 연산 시작 전 앞에서 만든 **`b.fastTranspose()`를 딱 한 번 호출해 $B^T$ (`bXpose`)**를 만든다!
  - $B$의 같은 열 원소들이 $B^T$에서는 **같은 행으로 연속 배치**된다.
  - 이제 $A$의 $i$행과 $B^T$의 $j$행(= 원본 $B$의 $j$열)을 앞에서부터 나란히 훑으며 **`A.col == bXpose.col`(즉 공통 인덱스 $k$)**이 일치할 때만 곱해서 누적하는 **다항식 덧셈과 유사한 합병(Merge) 연산**으로 처리할 수 있다!
  - 결과 $D$의 원소들도 행 순서대로 자연스럽게 생성되므로 이전 원소를 이동할 필요가 없다.

### 가짜 원소(Sentinel) 기법과 5가지 분기 분석 — [SparseMatrix.java](SparseMatrix.java)

`multiply()` 코드를 간결하게 만들기 위해 $A$와 $B^T$ 배열 맨 끝에 **실제 인덱스로는 절대 나올 수 없는 가짜 원소(Sentinel, 보초)**를 하나씩 추가한다:
- `this.array[this.termCnt] = new MatrixTerm(this.rows, 0, 0);` (행 번호가 `rows` — 범위 밖)
- `bXpose.array[b.termCnt] = new MatrixTerm(b.cols, -1, 0);` (행 번호가 `b.cols` — 범위 밖)

이로써 반복문 안에서 배열 끝 경계 검사(`index >= termCnt`)를 별도로 도배하지 않고도 "현재 행/열이 끝났다"는 조건을 통일된 분기로 처리한다. 내부 `while (currColIndex <= b.termCnt)`의 5가지 분기는 다음과 같다:

| 분기 | 조건 | 의미 및 동작 |
|---|---|---|
| **Case 1** | `array[currRowIndex].row != currRowA` | $A$의 현재 행(`currRowA`)을 끝까지 다 읽음 → `sum` 저장 · 초기화 → `currRowIndex = currRowBegin`으로 되감고 $B^T$의 **다음 행(원본 $B$의 다음 열)**으로 점프 |
| **Case 2** | `bXpose.array[currColIndex].row != currColB` | $B^T$의 현재 행(`currColB`)을 끝까지 다 읽음 → `sum` 저장 · 초기화 → `currRowIndex = currRowBegin`으로 되감고 `currColB`를 새 행으로 갱신 |
| **Case 3** | `array[currRowIndex].col < bXpose.array[currColIndex].col` | $A$의 열 번호가 더 작음 → 매칭 불가, `currRowIndex++` 전진 |
| **Case 4** | `array[currRowIndex].col == bXpose.array[currColIndex].col` | **인덱스 $k$ 일치!** → `sum += a.value * bXpose.value;` 후 두 포인터 모두 전진 |
| **Case 5** | `else` (`A.col > bXpose.col`) | $B^T$의 열 번호가 더 작음 → 매칭 불가, `currColIndex++` 전진 |

- ⚠ **교안 p.42 코드 주의점**: 교안 p.42의 `SparseMatrix d(rowSize, b.colSize, 0);` 역시 C++ 생성자 표기이다. 또한 가짜 원소를 넣으려면 배열 생성 시 `capacity + 1` 크기를 확보해야 한다([SparseMatrix.java](SparseMatrix.java) 참고).

### 희소 행렬 곱셈의 시간 복잡도 분석

1. **전치 단계**: `b.fastTranspose()` → $O(b.\text{colSize} + b.\text{termCnt})$
2. **곱셈 단계**:
   - $A$의 행 $r$에 속한 0이 아닌 항의 개수를 $t_r$이라 하자.
   - 행 $r$ 하나를 $B^T$의 모든 열(`b.colSize`개)과 합병하는 동안:
     - $A$의 행 $r$은 $B$의 열 개수만큼 반복 스캔 → $O(t_r \cdot b.\text{colSize})$
     - $B^T$의 모든 항은 행 $r$ 처리 중 최대 한 번씩 전진 → $O(b.\text{termCnt})$
   - 모든 행 $r$에 대해 합산하면 ($\sum_r t_r = a.\text{termCnt}$, 행 수는 최대 $a.\text{rowSize}$):

$$O\!\left(\sum_r \bigl(b.\text{colSize} \cdot t_r + b.\text{termCnt}\bigr)\right) = \mathbf{O\bigl(b.\text{colSize} \cdot a.\text{termCnt} + a.\text{rowSize} \cdot b.\text{termCnt}\bigr)} \ll O(N^3)$$

- 💡 **자료구조 증명의 힘**: 새로운 자료구조를 제안할 때는 *"표현이 깔끔하다"*에서 끝나지 않고, 그 위의 연산(전치 · 덧셈 · 곱셈)의 시간 복잡도를 **Big-O로 수학적으로 증명**하여 기존 방식($O(N^3)$)보다 우월함을 보여 주어야 한다.

---

## 핵심 요약

- **희소 행렬**은 0이 아닌 원소만 `<row, col, value>` 3원소 쌍 배열로, **행 오름차순 · 열 오름차순** 약속을 지켜 저장한다.
- **전치 알고리즘의 진화**: Brute-Force $O(N^2)$ → 열 우선 검색 $O(C \cdot N)$ → **`FastTranspose` $O(C + N)$** (`rowSize` + `rowStart` 누적 합으로 공간 $O(C)$를 투자해 시간 대폭 단축).
- **희소 행렬 곱셈**은 $B$를 **`fastTranspose()`해 열을 행으로 모은 뒤** 행 대 행 합병으로 수행하며, 시간 복잡도는 $O(b.\text{colSize} \cdot a.\text{termCnt} + a.\text{rowSize} \cdot b.\text{termCnt})$로 통상 곱셈 $O(N^3)$보다 압도적으로 빠르다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> $6 \times 6$ 희소 행렬의 0이 아닌 원소 8개의 열(col) 번호가 순서대로 <code>0, 3, 5, 1, 2, 3, 0, 2</code>일 때, <code>FastTranspose</code>에서 초기 <code>rowSize[]</code>와 <code>rowStart[]</code> 배열의 값을 구하시오.</summary>

- **정답**:
  - `rowSize` = `[2, 1, 2, 2, 0, 1]`
  - `rowStart` = `[0, 2, 3, 5, 7, 7]`
- **해설**: 각 열의 등장 횟수를 세면 0열 2개, 1열 1개, 2열 2개, 3열 2개, 4열 0개, 5열 1개이다. 이를 누적 합(`rowStart[i] = rowStart[i-1] + rowSize[i-1]`)으로 구하면 `[0, 2, 3, 5, 7, 7]`이 된다. 4열은 원소가 0개이므로 4행과 5행의 시작 위치가 모두 `7`이다.

</details>

<details>
<summary><strong>Q2.</strong> 열 우선 검색 전치(<code>transpose</code>)가 밀집 행렬에서 일반 2차원 배열 전치보다 오히려 느려지는 이유를 Big-O로 설명하시오.</summary>

- **정답**: 열 우선 검색 전치의 시간 복잡도는 $O(\text{colSize} \cdot \text{termCnt})$인데, 밀집 행렬에서는 $\text{termCnt} = \text{rowSize} \cdot \text{colSize}$이므로 **$O(\text{rowSize} \cdot \text{colSize}^2)$**이 되어, 일반 2차원 배열 전치의 $O(\text{rowSize} \cdot \text{colSize})$보다 `colSize`배 느려진다.
- **해설**: 반면 `FastTranspose`는 $O(\text{colSize} + \text{termCnt})$이므로 밀집 행렬에서도 $O(\text{rowSize} \cdot \text{colSize})$를 유지한다.

</details>

<details>
<summary><strong>Q3.</strong> 희소 행렬 곱셈 <code>A.multiply(B)</code>를 수행할 때 굳이 <code>B</code>를 먼저 <code>fastTranspose()</code> 하는 이유는 무엇인가?</summary>

- **정답**: 행렬 곱셈은 $A$의 **행**과 $B$의 **열**을 곱해야 하는데, 3원소 쌍 배열은 행 우선으로 정렬되어 있어 $B$의 특정 열 원소들이 흩어져 있기 때문이다. $B$를 $B^T$로 전치하면 원본 $B$의 같은 열 원소들이 $B^T$의 같은 행으로 연속 배치되어, $A$의 행과 $B^T$의 행을 두 포인터로 선형 합병할 수 있다.

</details>

---

[🏠 2주차 학습 가이드](README.md) · [2-1](2-1-array-list.md) · [2-2](2-2-polynomial.md) · **[📖 2-3](2-3-sparse-matrix.md)** · [2-4 퀴즈](2-4-quiz.md)

[◀ 2-2. 배열 응용 (1): 다항식](2-2-polynomial.md) · 다음: [2-4. 2강 출석퀴즈 & 과제 설계 가이드 ▶](2-4-quiz.md)
