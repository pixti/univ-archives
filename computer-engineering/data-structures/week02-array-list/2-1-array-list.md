# 2-1. 리스트 ADT와 배열 리스트 (ArrayList)

[🏠 2주차 학습 가이드](README.md) · **[📖 2-1](2-1-array-list.md)** · [2-2](2-2-polynomial.md) · [2-3](2-3-sparse-matrix.md) · [2-4 퀴즈](2-4-quiz.md)

[◀ 2주차 학습 가이드](README.md) · 다음: [2-2. 배열 응용 (1): 다항식 ▶](2-2-polynomial.md)

---

## 1. 리스트(List)의 개념과 구현 방식

### 리스트란 무엇인가

- **정의**: 일련의 **동일한 타입(Homogeneous)**의 항목(item)들을 **순서(Positional Order)**대로 모아 놓은 선형 자료구조이다.
  - 실생활의 예: 학생 명단, 시험 성적, 서점의 신간 서적, 상점의 판매 품목, 실시간 급상승 검색어, 버킷 리스트 등.
- 💡 **참고 — 클래스(Class) vs 배열(Array)의 타입 결합 차이**:
  - **클래스**는 학번(`int`), 이름(`String`), 성별(`boolean`)처럼 **서로 다른 자료형(Heterogeneous)**을 하나로 묶어 객체로 표현한다.
  - **배열(리스트)**은 `int[]`, `double[]`, `Student[]`처럼 **동일한 자료형(Homogeneous)**의 항목들만 나열한다. (첫 번째 칸은 점수, 두 번째 칸은 이름처럼 섞을 수 없다.)
- 💡 **참고 — 집합(Set) vs 리스트(List)**:
  - **집합(Set)**은 중복 원소가 없고 원소의 **순서가 중요하지 않다**.
  - **리스트(List)**는 중복을 허용할 수 있으며 각 원소의 **위치(순서)가 핵심**이다.

### 리스트의 4가지 구현 방법

1. **1차원 배열(Array)** — 이번 2주차 핵심
2. **단순 연결 리스트(Singly Linked List)** — 3주차 학습
3. **이중 연결 리스트(Doubly Linked List)**
4. **환형(원형) 연결 리스트(Circular Linked List)**

![그림 5-3 리스트의 구현 방법: 연속 배열 vs 연결 리스트](images/list-array-vs-linked.svg)

- **배열 방식 (a)**: 데이터가 메모리상의 **연속된 공간**에 배치된다.
  - 예: `int`형(4바이트) 배열의 시작 주소가 `100`번지이면 다음 원소는 반드시 `104`, `108`, `112`번지에 놓인다.
  - RAM(Random Access Memory) 모델에서는 0번째를 거치지 않고 100번째 원소에도 즉시 접근할 수 있으므로 **임의 접근이 $O(1)$**이다.
  - ⚠ **주의 — 연속 메모리 할당 실패**: 정수로 1,000칸짜리 배열을 요청하면 *"저기 500칸 + 여기 500칸"*으로 쪼개서 할당할 수 없다. 메모리가 파편화되어 연속된 빈 공간이 부족하면 `new` 할당 자체가 실패할 수 있다.
- **연결 리스트 방식 (b)**: 데이터가 메모리의 불연속적인 위치(`100`, `160`, `130`, `200`번지)에 흩어져 있으며, 각 노드가 **데이터 필드 + 다음 노드의 주소를 담는 링크 필드**로 구성된다.
  - 10번째 원소에 접근하려면 첫 번째 노드부터 링크를 따라 순차적으로 이동해야 한다($O(N)$).
- 💡 **참고 — "더 어려운 자료구조 = 더 좋은 자료구조"가 아니다**: 연결 리스트가 배열보다 구현이 까다롭다고 해서 무조건 더 좋은 것이 아니다. 정렬 알고리즘도 10가지 가까이 배우는 것처럼, 속도가 빠르면 메모리를 더 쓰고 코드가 간단하면 속도가 느린 **트레이드오프(Trade-off)**가 존재한다. **응용 분야에 맞는 자료구조를 선택하는 안목**이 개발자의 핵심 자질이다.

---

## 2. 리스트 ADT와 자바 인터페이스

### 추상 데이터 타입(ADT)으로서의 리스트

- **ADT(Abstract Data Type)**: 수행하는 **작업(연산)의 목록**으로 데이터의 타입을 나타낸 논리적 모델이다.
  - 내부 구현 세부사항(Implementation Detail)에 신경 쓰지 않고, 추상화 수준(Abstraction Level)에서 **"어떻게 구현할까(How)"가 아니라 "어떻게 사용할까(What)"**에 집중한다.
  - **자료구조 역시 하나의 데이터 타입이다** (*A data structure is also a data type*).

![그림 5-2 리스트 ADT와 자바 인터페이스 매핑](images/list-adt-overview.svg)

### 자바 `interface`를 이용한 `IntegerListInterface`

```java
public interface IntegerListInterface {
    public void add(int i, Integer x);        // i번 위치에 x 삽입
    public void append(Integer x);            // 맨 뒤에 x 추가
    public Integer remove(int i);             // i번 위치 원소 삭제 후 반환
    public boolean removeItem(Integer x);     // 값 x를 찾아 삭제 (성공 여부 반환)
    public Integer get(int i);                // i번 위치 원소 조회
    public void set(int i, Integer x);        // i번 위치 원소를 x로 교체
    public int indexOf(Integer x);            // 값 x의 위치(인덱스) 반환
    public int size();                        // 원소 개수 반환 (교안 p.4는 len())
    public boolean isEmpty();                 // 공백 여부 반환
    public void clear();                      // 리스트 초기화
}
```

- 💡 **메소드 재사용과 네이밍 관습**:
  - `removeItem(x)`는 `indexOf(x)`로 위치를 찾은 뒤 `remove(idx)`를 호출하는 방식으로 기능을 조합 · 재사용할 수 있다.
  - 리스트 맨 끝에 추가하는 연산은 개발자들 사이에서 관습적으로 **`append`**라는 이름을 사용한다. 이름만 보고도 중간 삽입(`add`)과 끝 추가(`append`)가 구분된다.
  - 매개변수 이름도 단순 `i`, `k`보다 `index`, `pos`, `element`처럼 역할이 드러나게 짓는 것이 훨씬 가독성이 높다.

---

## 3. 배열의 메모리 구조와 주소 계산 원리

### 자바에서의 배열 메모리 구조

- 자바에서는 **정적 배열을 허용하지 않으며**, 모든 배열은 반드시 `new` 연산자를 통해 프로그램 실행 중 **힙(Heap) 영역에 동적으로 할당**(Dynamic Array)된다. (C/C++의 정적 배열과 구별된다.)
- 배열 변수 `a`는 배열 이름인 동시에 **힙에 할당된 첫 번째 원소(`a[0]`)의 시작 주소(Reference)**를 저장한다.
- `a[i]`는 인덱스 `i`에 해당하는 원소를 가리키는 변수명처럼 사용할 수 있다.

### 기본 자료형 배열 vs 참조 자료형(Reference) 배열

![기본 자료형 배열 vs 참조 자료형(Reference) 배열과 인덱스 주소 계산](images/array-primitive-vs-reference.svg)

| 구분 | 기본 자료형 배열 (Primitive Array) | 참조 자료형 배열 (Reference Array) |
|---|---|---|
| **대상 타입** | `byte`, `short`, `int`, `long`, `float`, `double`, `char`, `boolean` | 사용자 정의 클래스(`Student`, `GameEntry`), `String`, 래퍼 클래스(`Integer` 등) |
| **배열 칸에 저장되는 것** | **실제 데이터 값(Value)** 직접 저장 | 힙(Heap)에 생성된 실제 객체의 **주소값(Reference)** 저장 |
| **한 칸의 크기** | 자료형 크기 (`char`: 2B, `int`: 4B, `long`/`double`: 8B) | 주소(참조) 크기로 일정 (환경에 따라 4B 또는 8B 고정) |
| **예시** | `char[] scoreArr = {'A','F','D','C','B','B'};` | `String[] nameArr = {"Rene", "Joseph", ...};` |

- 💡 **왜 참조 자료형 배열은 실제 객체 대신 주소값을 저장할까?**
  - 배열이 $O(1)$ 임의 접근을 보장하려면 **모든 칸의 크기가 동일**해야 한다.
  - 문자열(`"Rene"` vs `"Virginia"`)이나 객체는 실제 메모리 크기가 제각각이므로 배열 칸에 통째로 넣으면 주소 계산 공식이 성립하지 않는다.
  - 대신 실제 객체는 힙의 다른 곳에 두고, 배열 칸에는 크기가 항상 일정한 **레퍼런스(주소값)**만 저장하여 $O(1)$ 접근 성능을 유지한다.

### 인덱스 주소 계산 공식과 $O(1)$ 임의 접근

$$\text{Address}(a[i]) = \text{Base}(a) + (\text{원소의 크기} \times i)$$

- **예시 1 (`char` 배열, 1칸 = 2바이트, 유니코드)**: 시작 주소가 `100`번지이면 `a[1]`은 $100 + 2 \times 1 = 102$번지, `a[2]`는 $100 + 2 \times 2 = 104$번지이다.
- **예시 2 (`int` 배열, 1칸 = 4바이트)**: 시작 주소가 `100`번지이면 `a[3]`은 $100 + 4 \times 3 = 112$번지이다.
- 원소가 10개든 1억 개든 **[곱셈 1회 + 덧셈 1회]**의 상수 시간 연산만으로 메모리 주소로 즉시 점프할 수 있으므로 **특정 위치 접근은 항상 $O(1)$**이다.

---

## 4. 배열 리스트의 단점 (1): 삽입 · 삭제 시프팅 ($O(N)$)

![배열 리스트의 중간 삽입: 인덱스 i에 원소 e 삽입 시 오른쪽 시프트](images/array-insert-shift.svg)

- **중간 삽입의 비용**:
  - 학번 순으로 정렬된 출석부 배열의 `i`번 위치에 복학생을 끼워 넣으려면, `i`번부터 마지막 원소(`n-1`)까지 모두 한 칸씩 **뒤로 밀어야(Shift Right)** 한다.
  - ⚠ **주의 — 반드시 뒤(`n-1`)에서부터 밀어야 한다!** 앞에서(`i`)부터 `a[i+1] = a[i]`로 복사하면 뒤쪽 원소들이 전부 `a[i]` 값으로 덮어쓰여 소실된다.
  - **최선(맨 뒤 삽입, $i = n$)**: 이동 0회 → $O(1)$
  - **평균(중간 삽입)**: 약 $n/2$개 이동 → 상수 계수 제거 → $O(N)$
  - **최악(맨 앞 삽입, $i = 0$)**: $n$개 전부 이동 → $O(N)$
- **중간 삭제의 비용**:
  - `k`번 원소를 삭제할 때 빈자리에 `-1`이나 `-999` 같은 특수값을 넣어 두면 안 된다. (실제 데이터에 `-1`이 들어올 수 있고, 빈칸이 누적되면 메모리가 낭비된다. 최댓값/최솟값 찾기에서 초깃값을 `0`으로 두는 것이 위험한 것과 같은 맥락이다.)
  - 따라서 `k+1`번부터 마지막 원소까지 한 칸씩 **앞으로 당겨(Shift Left)** 빈틈을 메워야 하며, 평균 · 최악 모두 **$O(N)$**이 소요된다.
- 💡 **한 줄짜리 API의 숨은 비용**: `list.remove(i)`나 `list.add(i, x)`는 호출하는 쪽에서는 코드가 단 한 줄이지만, 내부적으로는 반복문으로 원소를 시프트하는 $O(N)$ 연산이 돌고 있다. 내부 원리를 아는 개발자와 모르는 개발자는 성능에서 $N$배 차이를 만든다.

### 배열 상태에 따른 시간 복잡도 요약

| 연산 | 정렬되지 않은 배열 | 정렬된 배열 | 비고 |
|---|---|---|---|
| **접근 (`get`)** | $O(1)$ | $O(1)$ | 인덱스 주소 계산으로 즉시 접근 |
| **수정 (`set`)** | $O(1)$ | $O(N)$ | 정렬 배열은 수정 후 순서 재조정 필요 |
| **탐색 (`indexOf`)** | $O(N)$ | $O(\log N)$ | 정렬 시 이진 탐색 가능 |
| **삽입 (`add`)** | $O(1)^*$ / $O(N)$ | $O(N)$ | $^*$맨 뒤 `append`만 $O(1)$, 중간 삽입은 시프팅 |
| **삭제 (`remove`)** | $O(N)$ | $O(N)$ | 삭제 후 왼쪽 시프팅 (순서 무관 시 $O(1)$ 트릭 가능) |

---

## 5. `IntegerArrayList` 구현과 Generic 버전 (`ArrayList<E>`)

### 핵심 멤버 변수: 배열 + `numItems`

```java
public class IntegerArrayList implements IntegerListInterface {
    private Integer[] itemArr;
    private int numItems;                              // ★ 실제 저장된 원소 개수 (필수!)
    private static final int DEFAULT_CAPACITY = 64;    // 기본 용량 상수

    public IntegerArrayList() {                        // 생성자 1: 기본 용량 64
        itemArr = new Integer[DEFAULT_CAPACITY];
        numItems = 0;
    }
    public IntegerArrayList(int n) {                   // 생성자 2: 사용자 지정 용량
        itemArr = new Integer[n];
        numItems = 0;
    }
}
```

- ★ **필수 설계 원칙**: 배열의 전체 크기(`itemArr.length`)와 실제 저장된 원소 개수(`numItems`)는 다르다.
  - `numItems`(4바이트 `int` 하나)를 별도 멤버로 유지하면 `size()` · `isEmpty()`가 $O(1)$이 되고, 시프팅 시에도 배열 전체(`100`칸)가 아니라 **실제 저장된 `numItems`까지만** 순회하므로 불필요한 복사를 막을 수 있다.

### 주요 연산 구현과 수업 피드백 포인트

1. **삽입 (`add`) & 끝 추가 (`append`)**:
   - `add(index, element)`: `0 <= index && index <= numItems`와 용량 여유(`numItems < itemArr.length`) 확인 → `for (int i = numItems - 1; i >= index; i--) itemArr[i + 1] = itemArr[i];` → `itemArr[index] = element; numItems++;`
   - `append(element)`: 시프팅 없이 `itemArr[numItems++] = element;` ($O(1)$)
2. **삭제 (`remove`, `removeItem`)**:
   - `remove(k)`: 삭제된 원소를 반환하기 위해 `Integer tmp = itemArr[k];`로 먼저 보관 → `for (int i = k; i < numItems - 1; i++) itemArr[i] = itemArr[i + 1];` → `numItems--; return tmp;`
   - ⚠ **주의**: `numItems--`를 빠뜨리면 리스트 크기가 틀어지는 치명적 버그가 발생한다.
3. **초기화 (`clear()`)의 두 가지 구현과 GC 차이**:
   - **방식 A (단순 카운터 초기화)**: `numItems = 0;` → $O(1)$로 매우 빠르지만, `itemArr`이 여전히 힙의 `Integer` 래퍼 객체들을 참조하고 있어 **가비지 컬렉터(GC)가 메모리를 즉시 회수하지 못한다**.
   - **방식 B (새 배열 재할당)**: `itemArr = new Integer[itemArr.length]; numItems = 0;` → 기존 배열과 그 안의 객체 참조가 끊어져 **GC 대상이 되므로 메모리 회수에 유리**하다.
4. **⚠ 교안 p.10~14 코드 오타 주의**:
   - 교안 p.10, p.11, p.13, p.14의 코드 일부에서 필드명은 `itemArr`인데 조건문 · `clear()` 안에 `item.length`라고 오기된 부분이 있다 → 실제 구현 시 `itemArr.length`로 통일해야 한다.
   - 교안 p.12 우측 Generic 버전 `remove(int index)`의 반복문이 `for (int i = index-1; i <= numItems-2; i++)`로 오타가 나 있다 → `index-1`이 아니라 **`i = index`**부터 시작해야 한다(그렇지 않으면 `index-1`번 정상 원소를 덮어쓰게 된다).
   - `Integer` 래퍼 객체 비교 시 교안 p.10 `itemArr[pos] != element`는 자바에서 참조(주소) 비교이므로 값이 `-128 ~ 127` 범위를 벗어나면 오동작할 수 있다 → 실제 구현에서는 `.equals()` 또는 `compareTo()`를 써야 안전하다.

### ★ 가독성 피드백: 규칙적 증가는 `while`보다 `for`문 사용!

수업에서 교수님이 과제 감점 사례로 직접 지적한 핵심 가독성 원칙이다.

```java
// ❌ 나쁜 예 1: 1씩 규칙적으로 증가하는데 while문 사용 (제어 흐름이 한눈에 안 보임)
int i = 0;
while (i < numItems) {
    ...
    i++;
}

// ❌ 나쁜 예 2: for문 헤더에 증감식을 비워두고 본문 중간에 i++ 숨기기
for (int i = 0; i < numItems; ) {
    ...
    i++;
}

// ✅ 좋은 예: 초기화 · 종료 조건 · 증감을 for 헤더에 명확히 배치
for (int i = 0; i < numItems; i++) {
    ...
}
```

### Generic 버전 (`ArrayList<E>`)과 `Comparable`

- **제네릭(Generic)의 목적**: 함수에 값을 인자로 넘기듯, **자료형(`E`)을 매개변수(Parameter)처럼 전달**하여 `Integer`, `Double`, `Student`마다 클래스를 중복 작성하지 않게 해 주는 도구이다. (C언어에서는 `sortInt`, `sortDouble`, `sortStudent`를 따로 만들어야 했다.)
- ★ **시험 · 과제 팁**:
  - 시험과 후반기 과제에서 **제네릭으로 구현해야 만점**을 받는다(정수형으로만 구현하면 부분 점수).
  - 제네릭 문법이 낯설다면 **먼저 `Integer`로 완벽히 동작하게 작성한 뒤, 데이터 타입 `Integer`를 전부 `E`로 바꾸고** 클래스 선언에 `<E>`를 붙이는 연습을 하라.
  - 제네릭 배열 생성 시 자바 문법상 `new E[capacity]`는 직접 불가하므로 `itemArr = (E[]) new Object[capacity];`처럼 캐스팅한다(Safe Cast; 컴파일러 경고가 뜰 수 있다).
  - 제네릭 객체 간 동등성/대소 비교(`removeItem`, `indexOf`)는 `==` 대신 **`((Comparable) itemArr[k]).compareTo(element) != 0`**처럼 `Comparable` 인터페이스를 활용한다. (예: `Student` 클래스라면 학번을 기준으로 `compareTo()` 구현)

---

## 6. 응용 예제: `GameEntry` & `Scoreboard`

오락실 게임의 상위 점수 목록을 관리하는 `Scoreboard` 예제(교안 p.15~16, Goodrich)이다.

- `GameEntry`: 플레이어 이름(`String name`)과 점수(`int score`)를 캡슐화한 Entity 클래스.
- `Scoreboard`: `private GameEntry[] board;`와 `private int numEntries = 0;`을 쌍으로 보유하며, 점수에 따라 **비오름차순(Non-increasing / 단조 감소)**으로 유지한다.
- 💡 **엔지니어의 용어 엄밀성 — 왜 "내림차순"이 아니라 "비오름차순"인가?**
  - 엄밀한 의미의 내림차순($a_0 > a_1 > a_2$)은 **동점(같은 값)**을 허용하지 않는다.
  - 게임 점수에는 동점자가 존재할 수 있으므로 *"중간에 커지는 값이 없다($a_0 \ge a_1 \ge a_2$)"*는 뜻의 **비오름차순(단조 감소)**으로 명세한다. 더 엄밀히 가면 동점자 간 우선순위(먼저 달성한 사람이 위)까지 요구사항에 정의해야 한다.

![예제: Scoreboard 비오름차순 정렬 배열에 새 원소 삽입](images/scoreboard-insert.svg)

```java
public void add(GameEntry e) {
    int newScore = e.getScore();
    // 여유 공간이 있거나, 꽉 찼더라도 꼴찌 점수보다 높을 때만 진입
    if (numEntries < board.length || newScore > board[numEntries - 1].getScore()) {
        if (numEntries < board.length) {
            numEntries++; // 빈칸이 있으면 전체 개수 증가 (탈락자 없음)
        }
        // 새 점수가 들어갈 자리를 찾기 위해 자신보다 작은 점수를 오른쪽으로 shift
        int j;
        for (j = numEntries - 1;
             j > 0 && board[j - 1].getScore() < newScore;
             j--) {
            board[j] = board[j - 1]; // shift to right
        }
        board[j] = e;
    }
}
```

- 💡 **긴 `for`문 가독성 팁**: 조건이 길어질 때는 위 코드처럼 세미콜론(`;`) 단위로 줄바꿈하고 연산자(`&&`, `<`) 양옆에 공백을 두면 3개월 뒤에 다시 봐도 한눈에 읽힌다.
- **고정 크기 배열의 한계**: 상위 10명만 기록하는 스코어보드라면 꼴찌(`"Tia", 68`)를 탈락시키는 것이 의도에 맞지만, **모든 회원을 저장해야 하는 리스트**에서는 배열이 꽉 찼을 때 데이터를 버릴 수 없다 → 이것이 동적 크기 조정(`resize()`)이 필요한 이유이다.

---

## 7. 배열 리스트의 단점 (2): Overflow와 동적 재할당 (`resize()`)

### Overflow 문제와 해결 아이디어

- 배열은 선언 시 고정 크기로 할당되므로, 빈자리가 없어 새 항목을 넣지 못하는 **오버플로(Overflow)**가 발생한다.
- 힙(Heap)에서 현재 배열 바로 뒤 메모리 칸은 다른 객체나 프로세스가 사용 중일 수 있으므로, 그 자리에 1칸만 이어 붙이는 것은 불가능하다.
- **해결책(동적 재할당, Dynamic Resizing)**:
  1. **확장(Expansion)**: 배열에 Overflow가 발생하면 **기존 크기의 2배**인 새 배열을 힙의 다른 공간에 할당하고 기존 데이터를 모두 복사한 뒤 참조를 교체한다. (자바의 `String`, `java.util.ArrayList`도 동일한 원리이다.)
  2. **축소(Reduction)**: 배열의 **3/4이 비어 있을 때**(즉, `numItems <= length / 4`, 1/4 이하만 사용 중일 때) 배열 크기를 **1/2로 축소**한다.
     - 💡 **왜 1/2이 비었을 때 바로 줄이지 않고 3/4이 빌 때까지 기다릴까?**
       경계선에서 삽입 1회 → 2배 확장, 삭제 1회 → 1/2 축소가 무한 반복되는 **진동(Oscillation / Thrashing)** 현상을 방지하고, 축소 후에도 **절반(50%)의 여유 공간**을 안전하게 확보하기 위해서이다.
     - 💡 **배율 선택**: 2배 확장 · 3/4 공백 시 1/2 축소는 통념적 기준이며, 도메인 특성에 따라 1.7배 확장이나 2/3 공백 시 축소 등으로 개발자 간 협의해 조정할 수 있다.

### `resize()` 확장 구현과 캡슐화 주의

![배열 리스트의 resize(2 * length): 2배 크기 새 배열 할당 · 복사 · 참조 전환](images/array-resize-expand.svg)

```java
// 반드시 protected 또는 private으로 선언해야 한다!
protected void resize(int newCapacity) {
    E[] temp = (E[]) new Object[newCapacity];   // safe cast (컴파일러 경고 가능)
    for (int i = 0; i < numItems; i++) {
        temp[i] = itemArr[i];                   // 기존 데이터 복사: O(N)
    }
    itemArr = temp;                             // 새 배열로 참조 전환 (기존 배열은 GC 대상)
}
```

- ⚠ **주의 — `resize()`를 절대 `public`으로 열어두면 안 된다!**
  - 외부에서 `list.resize(5)`처럼 현재 `numItems`(예: 1024)보다 작은 크기를 호출해 버리면 데이터가 통째로 날아가며 **데이터 캡슐화(Data Encapsulation)가 완전히 파괴**된다.
  - 내부 구현 용도이므로 반드시 `protected`나 `private`으로 은닉해야 한다.

### Resizable ArrayList의 `remove()`와 축소

![Resizable ArrayList의 remove(): 왼쪽 시프트와 3/4 공백 시 1/2 축소](images/array-remove-and-shrink.svg)

```java
public E remove(int index) {
    if (isEmpty() || index < 0 || index >= numItems)
        return null;
    else {
        E tmp = itemArr[index];
        for (int i = index; i <= numItems - 2; i++)
            itemArr[i] = itemArr[i + 1];        // shift left
        itemArr[numItems - 1] = null;           // GC를 돕기 위해 마지막 잔여 참조 제거
        numItems--;
        if (numItems > 0 && numItems < itemArr.length / 4)
            resize(itemArr.length / 2);         // 선택적 축소
        return tmp;
    }
}
```

- 💡 **참고 1 — `remove()`에서의 축소 여부**: 자바처럼 메모리가 비교적 넉넉하고 GC가 간헐적으로 도는 환경에서는, 축소 후 다시 데이터가 늘어나면 재복사 비용이 드므로 실무에서는 **확장만 수행하고 축소는 생략**하는 경우도 많다.
- 💡 **참고 2 — 예외 조건의 `if` 위치(효율 vs 가독성 Trade-off)**: 정상 케이스가 훨씬 자주 발생하므로 효율만 따지면 정상 조건을 `if` 위에 두는 것이 분기 평가에 유리하지만, 예외 처리를 `if` 맨 위에 두고 조기 반환(Early Return)하는 방식이 가독성 면에서 선호되기도 한다.
- 💡 **참고 3 — GC를 돕는 `data[size - 1] = null;`**: 시프트 후 맨 끝 칸에 남아 있는 중복 참조를 `null`로 비워 주면, 삭제된 객체가 메모리 누수(Loitering) 없이 GC에 회수될 수 있다.

---

## 8. 수행 시간 분석 · 상각분석 · 표준 구현 코드

### 상각분석(Amortized Analysis): 왜 맨 뒤 삽입의 평균 비용은 $O(1)$인가?

- 배열 크기를 1칸씩 늘리면 매 삽입마다 전체 복사가 일어나 $O(N)$이 반복되지만, **2배씩 확장**하면 확장은 매우 드물게 발생한다.
- 예: 크기 100짜리 배열에 100개를 채우고(비용 100), 101번째에 200칸으로 2배 확장하면서 100개를 복사한다(복사 비용 100).
- 총 100번의 삽입에 100번의 복사 비용을 골고루 나누어(상각하여) 부담시키면 **삽입 1회당 비용은 기껏해야 상수 $2$**이다.
- 따라서 최악 1회 `resize()`는 $O(N)$이지만, 상각분석(Amortized Analysis)에 따른 맨 뒤 삽입의 평균 수행 시간은 **$O(1)$**이다.

### 💡 순서가 중요하지 않을 때 삭제를 $O(1)$로 만드는 트릭

- 만약 리스트 원소들의 **저장 순서가 전혀 중요하지 않은 응용**이라면, `i`번 원소를 삭제할 때 뒤 원소를 전부 당길 필요 없이 **맨 뒤 원소(`itemArr[numItems - 1]`)를 삭제된 `i`번 칸으로 덮어쓰고 `numItems--`**하면 삭제가 **$O(1)$**에 끝난다.
- 단, 원소들이 임의의 순서로 섞이므로 이진 탐색($O(\log N)$) 등 정렬을 전제로 한 다른 연산은 사용할 수 없게 된다.

### Goodrich 깔끔한 표준 구현 참고 코드

교수님이 *"변수명, 주석, `checkIndex()` 유틸리티 분리, 예외 처리까지 모범적으로 잘 작성된 코드"*로 추천한 구현이 폴더 내에 첨부되어 있다:
- 인터페이스 명세: [List.java](List.java)
- 동적 배열 리스트 구현: [ArrayList.java](ArrayList.java)

| 메소드 ([ArrayList.java](ArrayList.java)) | 수행 시간 | 핵심 구현 포인트 |
|---|---|---|
| `size()`, `isEmpty()` | $O(1)$ | 멤버 변수 `size` 즉시 반환 |
| `get(i)`, `set(i, e)` | $O(1)$ | `checkIndex(i, size)` 검증 후 `data[i]` 직접 접근 |
| `add(i, e)` | $O(N)$ (맨 뒤 상각 $O(1)$) | `checkIndex(i, size + 1)` — 맨 끝(`size`) 삽입 허용! 용량 부족 시 `resize(2 * data.length)` |
| `remove(i)` | $O(N)$ | `checkIndex(i, size)` 후 왼쪽 시프트 + `data[size - 1] = null` |

- 💡 **"자바가 이미 `Vector`나 `java.util.ArrayList`를 제공하는데 왜 직접 구현을 배우는가?"**
  - 남이 만든 범용 API는 내 응용에 불필요한 기능이 많아 무겁거나, 내부 동작 비용(`add`/`remove`의 시프팅, `resize` 시점)을 모르고 호출해 성능 병목을 만들기 쉽다.
  - 자료구조를 직접 설계 · 구현해 원리를 완전히 이해한 개발자만이 상황에 맞는 최적의 자료구조를 선택하고 커스터마이징할 수 있다.

### ★ 서술형 시험 예상: 배열 리스트 vs 연결 리스트 장단점 비교

수업 중 교수님이 **"배열 리스트와 연결 리스트의 장단점을 비교하는 서술형 문제가 시험에 출제될 것"**이라고 강조하였다.

| 비교 항목 | 배열 리스트 (ArrayList) | 연결 리스트 (LinkedList) |
|---|---|---|
| **메모리 배치** | 연속된 메모리 공간에 할당 | 메모리 곳곳에 노드 단위로 불연속 할당 |
| **임의 접근 (`get(i)`)** | **$O(1)$** (인덱스 주소 산술 계산) | $O(N)$ (처음부터 링크 따라 순차 이동) |
| **중간 삽입 · 삭제** | $O(N)$ (뒤 원소 전체 시프팅 필요) | 위치를 알면 **$O(1)$** (링크 참조만 변경; 탐색 포함 시 $O(N)$) |
| **크기 유연성** | 고정 크기 → 부족 시 2배 재할당 · 복사 비용 | 필요할 때마다 노드 1개씩 동적 생성 (오버플로 없음) |
| **메모리 효율** | 미사용 여유 공간 낭비 가능, 연속 블록 필요 | 노드마다 링크(레퍼런스) 추가 메모리 필요 |
| **적합한 용도** | 조회가 잦고 삽입/삭제가 주로 맨 뒤에서 일어날 때 | 중간 삽입/삭제가 매우 빈번하고 크기 예측이 어려울 때 |

---

## 핵심 요약

- 리스트는 동일한 타입의 원소들을 순서대로 나열한 ADT이며, 배열 구현은 연속 메모리 덕분에 **인덱스 접근이 $O(1)$**이다.
- 배열 리스트 구현 시 배열과 함께 **실제 저장 개수(`numItems`)**를 반드시 `private` 멤버로 관리하고, 재사용성을 위해 **제네릭(`<E>`)**과 **`Comparable`**을 활용한다.
- 중간 삽입 · 삭제는 원소 **시프팅(Shifting)** 때문에 $O(N)$이 소요된다.
- 배열 Overflow는 **2배 확장 `resize()`**(반드시 `protected`/`private`)로 해결하며, 축소는 진동 방지를 위해 **3/4이 비었을 때 1/2로 축소**한다. 상각분석에 따라 맨 뒤 삽입의 평균 시간은 $O(1)$이다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>ArrayList&lt;E&gt;</code>의 <code>add(int i, E e)</code>에서 인덱스 유효성 검사를 <code>checkIndex(i, size)</code>가 아니라 <code>checkIndex(i, size + 1)</code>로 호출하는 이유는 무엇인가?</summary>

- **정답**: 리스트의 **맨 끝(`i == size`)**에도 새 원소를 삽입할 수 있어야 하기 때문이다.
- **해설**: `get(i)`, `set(i, e)`, `remove(i)`는 이미 존재하는 원소(`0 <= i < size`)를 대상으로 하지만, `add(i, e)`는 기존 원소 맨 뒤인 `i == size` 위치(즉 `append`와 동일)에 새 원소를 추가하는 것이 유효하므로 허용 범위가 `[0, size]`가 된다.

</details>

<details>
<summary><strong>Q2.</strong> 동적 배열에서 원소가 배열 용량의 1/2 이하로 줄어들자마자 크기를 1/2로 축소하지 않고, 1/4 이하(3/4 공백)가 되었을 때 1/2로 축소하는 이유는 무엇인가?</summary>

- **정답**: 경계 지점에서 삽입과 삭제가 번갈아 일어날 때 **확장과 축소가 매번 반복되는 진동(Oscillation) 현상**을 방지하기 위해서이다.
- **해설**: 예를 들어 용량 8, 원소 4일 때 바로 4로 축소하면, 직후 원소 1개를 삽입할 때 즉시 8로 확장(O(N))되고, 다시 1개를 삭제하면 즉시 4로 축소(O(N))되어 상각 $O(1)$ 성능이 깨진다. 1/4 이하에서 1/2로 줄이면 축소 직후에도 50% 여유 공간이 남아 안정적이다.

</details>

<details>
<summary><strong>Q3.</strong> <code>resize(int newCapacity)</code> 메소드를 <code>public</code>이 아닌 <code>protected</code>(또는 <code>private</code>)으로 선언해야 하는 이유를 캡슐화 관점에서 설명하시오.</summary>

- **정답**: 외부 사용자가 현재 저장된 원소 개수(`numItems`)보다 작은 크기로 `resize()`를 임의 호출하면 내부 데이터가 유실되거나 불변식이 깨져 **데이터 캡슐화(Data Encapsulation)가 파괴**되기 때문이다.
- **해설**: 배열의 내부 용량 관리는 `ArrayList` 클래스의 구현 상세(Implementation Detail)이므로, 외부에는 `add`/`remove` 같은 논리적 연산만 공개하고 `resize()`는 내부 전용으로 은닉해야 한다.

</details>

---

[🏠 2주차 학습 가이드](README.md) · **[📖 2-1](2-1-array-list.md)** · [2-2](2-2-polynomial.md) · [2-3](2-3-sparse-matrix.md) · [2-4 퀴즈](2-4-quiz.md)

[◀ 2주차 학습 가이드](README.md) · 다음: [2-2. 배열 응용 (1): 다항식 ▶](2-2-polynomial.md)
