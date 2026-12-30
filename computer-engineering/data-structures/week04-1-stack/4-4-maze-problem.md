# 4-4. 미로 문제(Maze Problem)와 스택 백트래킹

[🏠 4-1주차 학습 가이드](README.md) · [4-1](4-1-stack-basics.md) · [4-2](4-2-inheritance-vs-composition.md) · [4-3](4-3-expression-notation.md) · **[📖 4-4](4-4-maze-problem.md)** · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-3. 수식 표기법 · 후위 변환(ISP/ICP) · 스택 계산기](4-3-expression-notation.md) · 다음: [4-2주차: 큐와 데크 ▶](../week04-2-queue/README.md)

---

## 1. 미로 문제의 표현과 2가지 핵심 코딩 기법

미로 찾기 문제는 입구 `(1, 1)`에서 출구 `(m, p)`까지 이동 가능한 경로가 존재하는지 찾고 그 경로를 출력하는 문제이다. 가다가 막다른 길을 만나면 **가장 최근에 지나온 분기점으로 되돌아가는 백트래킹(Backtracking)**이 필요하므로 **스택(Stack)**이 핵심 자료구조가 된다.

- **2차원 배열 표현**: $1 \le i \le m$, $1 \le j \le p$ 범위의 `maze[i][j]`에서
  - **`0`**: 통과할 수 있는 통로(Path)
  - **`1`**: 막혀 있는 벽(Wall)

### ★ 기법 ①: 테두리 패딩 (Border Padding) — 경계 조건 제거

모서리나 경계선(`i == 1`, `i == m`, `j == 1`, `j == p`)에 서 있으면 8방향 중 3~5방향만 유효하므로, 매 이동마다 배열 범위를 벗어나는지 `if`문으로 검사해야 해 코드가 지저분해지고 느려진다.

- **해결책**: 미로의 사방 외곽을 모두 벽(`1`)으로 한 겹 둘러싸서 **`maze[m + 2][p + 2]`** 크기로 선언한다. *(⚠ 교안 p.38의 `maza[m+2][p+2]`는 `maze`의 오타이다.)*
- **효과**: 약간의 메모리를 더 쓰는 대신 경계 조건 검사가 완전히 사라져 **코드가 일관성 있고 깔끔해지며 실행 속도도 빨라진다.**

### ★ 기법 ②: 8방향 이동 오프셋 테이블 (`move[q]`)

현재 위치 `(curX, curY)`에서 8방향을 8개의 `if`문으로 복사·붙여넣기(❌)하는 대신, 행·열 변화량(Offset)을 배열에 미리 정의해 **`for`문 하나로 일반화(✅)**한다. (장기 · 체스 말의 이동 구현에도 동일하게 쓰이는 기법이다.)

| 방향 번호 `q` | 방위 | `move[q].x` (행 Δ) | `move[q].y` (열 Δ) | 의미 |
|:-:|---|:-:|:-:|---|
| `0` | **N** (북) | `-1` | `0` | 한 행 위로 |
| `1` | **NE** (북동) | `-1` | `+1` | 우측 상단 대각선 |
| `2` | **E** (동) | `0` | `+1` | 한 열 오른쪽으로 |
| `3` | **SE** (남동) | `+1` | `+1` | 우측 하단 대각선 |
| `4` | **S** (남) | `+1` | `0` | 한 행 아래로 |
| `5` | **SW** (남서) | `+1` | `-1` | 좌측 하단 대각선 |
| `6` | **W** (서) | `0` | `-1` | 한 열 왼쪽으로 |
| `7` | **NW** (북서) | `-1` | `-1` | 좌측 상단 대각선 |

```java
// ❌ 8방향 if문 나열 (가독성·유지보수성 최악)
if (maze[curX - 1][curY] == 0) ...
if (maze[curX - 1][curY + 1] == 0) ...

// ✅ 오프셋 테이블 + for문 (2줄로 일반화!)
for (int dir = 0; dir < MAX_MOVE; dir++) {
    int nextX = curX + move[dir].x;
    int nextY = curY + move[dir].y;
    if (maze[nextX][nextY] == 0 && mark[nextX][nextY] == 0) { ... }
}
```

![미로 탐색 8방향 오프셋 · 테두리 패딩 · 스택 백트래킹 추적](images/maze-backtracking.svg)

---

## 2. 스택을 이용한 백트래킹 알고리즘

### 필수 보조 구조

1. **방문 표시 배열 `mark[m + 2][p + 2]`**: 이미 방문한 칸을 `1`(또는 `true`)로 기록한다. 기록하지 않으면 서쪽에서 온 뒤 다시 서쪽을 탐색해 **무한 루프**에 빠진다.
2. **스택 원소 `(row, col, nextDir)`**: 지나온 좌표뿐 아니라, 나중에 막다른 길에서 되돌아왔을 때 **어느 방향부터 다시 시도해야 하는지(`dir + 1`)** 함께 저장한다.

### 교안 p.39 단계별 백트래킹 추적 (Step 1 ~ Step 5)

| 단계 | 현재 위치 | 방향 탐색 결과 | 스택 상태 (아래 → 위) | 동작 설명 |
|---|---|---|---|---|
| **Step 1** | `(1, 1)` | N, NE, E 막힘 → **SE `(2, 2)` 성공!** | `(1,1, S)` | `(1, 1)`에서 SE로 이동하므로 복귀 시 다음 방향 **`S`** 저장 후 `(2, 2)`로 전진 |
| **Step 2** | `(2, 2)` | N 막힘 → **NE `(1, 3)` 성공!** | `(1,1, S)` · `(2,2, E)` | `(2, 2)`에 다음 방향 **`E`** 저장 후 `(1, 3)`으로 전진 |
| **Step 3** | `(1, 3) → (1, 4) → (1, 5)` | `(1, 3)` E → `(1, 4)` E → `(1, 5)` 도달 | `(1,1, S)` · `(2,2, E)` · `(1,3, SE)` · `(1,4, SE)` · `(1,5, 실패)` | `(1, 5)`에서 8방향 모두 벽이거나 이미 방문(`W`=(1,4) 방문됨) → **막다른 길!** |
| **Step 4** | `(1, 5)` → **pop** → `(1, 4)` | `(1, 4)`의 저장된 **`SE`**부터 재탐색: SE, S 막힘 → **SW `(2, 3)` 성공!** | `(1,1, S)` · `(2,2, E)` · `(1,3, SE)` · `(1,4, W)` | 백트래킹으로 `(1, 4)`에 복귀, SW로 새 경로 개척! 다음 방향 `W` 저장 |
| **Step 5** | `(2, 3)` | N, NE, E 막힘 → **SE `(3, 4)` 성공!** | `(1,1, S)` · `(2,2, E)` · `(1,3, SE)` · `(1,4, W)` · `(2,3, S)` | 출구 `(m, p)` 도달 또는 스택 공백(경로 없음)까지 반복 |

### 핵심 구현 코드 (Java 구조)

```java
class Step {
    int row, col, dir;
    Step(int row, int col, int dir) { this.row = row; this.col = col; this.dir = dir; }
}

boolean findPath(int[][] maze, int m, int p) {
    int[][] mark = new int[m + 2][p + 2];
    ArrayStack<Step> stack = new ArrayStack<>(m * p);

    mark[1][1] = 1;
    stack.push(new Step(1, 1, 0)); // 입구 (1, 1), 시작 방향 N(0)

    while (!stack.isEmpty()) {
        Step cur = stack.pop();
        int row = cur.row, col = cur.col, dir = cur.dir;

        while (dir < 8) {
            int nextRow = row + MOVE_X[dir];
            int nextCol = col + MOVE_Y[dir];

            if (nextRow == m && nextCol == p) {
                stack.push(new Step(row, col, dir));
                return true; // 출구 발견! 스택에 경로가 순서대로 남아 있음
            }
            if (maze[nextRow][nextCol] == 0 && mark[nextRow][nextCol] == 0) {
                mark[nextRow][nextCol] = 1;
                stack.push(new Step(row, col, dir + 1)); // 복귀 시 다음 방향 저장
                row = nextRow;
                col = nextCol;
                dir = 0; // 새 위치에서는 다시 N(0)부터 탐색
            } else {
                dir++;
            }
        }
    }
    return false; // 스택이 빌 때까지 못 찾으면 출구 없음
}
```

---

## 3. 알고리즘 성능 분석

| 항목 | 복잡도 | 설명 |
|---|---|---|
| **시간 복잡도** | **$O(m \times p)$** | `mark` 배열 덕분에 각 칸은 최대 1번만 방문하며, 각 칸에서 최대 8방향만 검사 ($8mp = O(mp)$) |
| **공간 복잡도** | **$O(m \times p)$** | `maze`, `mark` 2차원 배열과 최악의 경우 모든 칸이 쌓이는 스택 공간 |

> 💡 **참고**: 스택 기반 미로 탐색(DFS)은 **출구로 가는 경로의 존재 여부와 한 가지 경로**를 빠르게 찾지만, 항상 **최단 경로**를 보장하지는 않는다. 최단 경로가 필요하다면 다음 챕터에서 배우는 **큐(Queue) 기반 너비 우선 탐색(BFS)**을 사용한다.

---

## 핵심 요약

- 미로 주위를 `1`(벽)로 둘러싸는 **테두리 패딩(`maze[m+2][p+2]`)**과 **8방향 오프셋 테이블(`move[q]`)**로 조건 분기를 획기적으로 줄일 수 있다.
- 스택에 `(row, col, nextDir)`을 저장하고 `mark` 배열로 재방문을 막으면, 막다른 길에서 `pop`하여 직전 분기점의 다음 방향부터 안전하게 탐색을 재개할 수 있다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> 미로 배열을 <code>maze[m][p]</code> 대신 <code>maze[m+2][p+2]</code>로 선언하고 외곽을 <code>1</code>로 채우는 이유는 무엇인가?</summary>

- **정답**: 경계선(`row == 1, m` 또는 `col == 1, p`)에서 배열 인덱스 범위를 벗어나는지 매번 `if`문으로 검사하는 복잡도와 분기 비용을 없애기 위해서이다.
- **해설**: 외곽이 모두 벽(`1`)이므로 모든 칸에서 예외 없이 동일하게 8방향 오프셋을 적용할 수 있어 코드 가독성과 실행 속도가 함께 좋아진다.

</details>

<details>
<summary><strong>Q2.</strong> 미로 탐색 스택에 좌표 <code>(row, col)</code>만 저장하지 않고 <code>nextDir</code>(다음 시도 방향)까지 함께 저장하는 이유는?</summary>

- **정답**: 막다른 길에서 백트래킹(`pop`)으로 직전 갈림길에 되돌아왔을 때, 이미 실패한 방향을 중복 탐색하지 않고 **그다음 미시도 방향부터 바로 이어서 탐색**하기 위해서이다.

</details>

---

[🏠 4-1주차 학습 가이드](README.md) · [4-1](4-1-stack-basics.md) · [4-2](4-2-inheritance-vs-composition.md) · [4-3](4-3-expression-notation.md) · **[📖 4-4](4-4-maze-problem.md)** · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 4-3. 수식 표기법 · 후위 변환(ISP/ICP) · 스택 계산기](4-3-expression-notation.md) · 다음: [4-2주차: 큐와 데크 ▶](../week04-2-queue/README.md)
