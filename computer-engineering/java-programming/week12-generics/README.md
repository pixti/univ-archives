# Week 12: 지네릭과 컬렉션 (지네릭 클래스 · 지네릭 메소드 · Set · List · Queue · Map)

[🏠 자바프로그래밍](../README.md) · **12주차 학습 가이드** · [📖 강의 노트](1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](1-lecture/code/README.md) · [📝 퀴즈](2-quiz/README.md) · [🧪 실습](3-practice/collections1/README.md) · [📮 과제](4-assignment/collections1/README.md)

[◀ 11주차 과제 · inheritance3](../week11-exceptions/4-assignment/inheritance3/README.md) · 다음: [12-1. 지네릭과 컬렉션 1: 지네릭 클래스 · 지네릭 메소드 · 와일드카드 ▶](1-lecture/12-1-generic-classes-methods-wildcards.md)

자바프로그래밍(GA1001) 12주차 정리이다.

- 강의 내용은 `1-lecture/`에 정리하였다.
- 퀴즈 · 실습 · 과제는 폴더마다 `README.md`에 **문제 → 풀이 코드 → 실행 결과 → 해설** 순서로 정리하였다. 같은 폴더의 `.java` 파일은 바로 실행해 볼 수 있는 코드이다.
- 실습과 과제는 수업 자료(Collection1 · Collection2)에 맞추어 `collections1/`, `collections2/` 폴더로 나누었다.
- 모든 코드는 **JDK 25**로 실행을 확인하였다.

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 헷갈리기 쉬운 부분 |
| ★ | 시험 출제 예상, 꼭 기억할 내용 |
| 💡 **참고** | 이해를 돕는 보충 설명, 수업 기준과 최신 JDK의 차이 |
| ❌ / ✅ | 틀린 코드 / 고친 코드 |

## 📚 학습 순서

수업 흐름(교안 → 퀴즈 → 실습 → 과제)대로 읽도록 폴더 이름에 번호를 붙였다.

| 단계 | 공부 방법 | 바로가기 |
|---|---|---|
| 1️⃣ 강의 | 강의 노트로 개념을 익히고, 예제 코드를 직접 실행해 결과를 확인한다. | 노트 [12-1](1-lecture/12-1-generic-classes-methods-wildcards.md) · [12-2](1-lecture/12-2-collections-iterator-set.md) · [12-3](1-lecture/12-3-list-arraylist-vector-stack.md) · [12-4](1-lecture/12-4-queue-priorityqueue-linkedlist.md) · [12-5](1-lecture/12-5-map-hashmap-treemap-linkedhashmap.md) · [예제 코드](1-lecture/code/README.md) |
| 2️⃣ 퀴즈 | 문제만 보고 답을 먼저 떠올린 뒤, 정답과 해설로 확인한다. | [퀴즈](2-quiz/README.md) |
| 3️⃣ 실습 | 문제를 직접 풀어 본 뒤, 풀이 코드 · 실행 결과 · 해설과 비교한다. | [collections1](3-practice/collections1/README.md) · [collections2](3-practice/collections2/README.md) |
| 4️⃣ 과제 | 실습에서 익힌 내용을 응용한다. ⚠ 표시한 자주 틀리는 부분을 다시 확인한다. | [collections1](4-assignment/collections1/README.md) · [collections2](4-assignment/collections2/README.md) |

## 1️⃣ 강의 노트 (`1-lecture/`)

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 12-1 | [지네릭 클래스 · 지네릭 메소드 · 와일드카드](1-lecture/12-1-generic-classes-methods-wildcards.md) | 지네릭 클래스(⚠ 기본형 불가 → wrapper), 지네릭 스택(⚠ `new T[size]` 불가, 타입 소거), 지네릭 메소드(`<T>`는 반환형 앞), `?` · `<T>`가 꼭 필요한 경우, `? extends`(⚠ 지네릭은 불공변), `? super` |
| 12-2 | [컬렉션 · Iterator · Set](1-lecture/12-2-collections-iterator-set.md) | 컬렉션과 Iterator(`hasNext` · `next` · `remove`), 컬렉션 계층 구조, HashSet · LinkedHashSet · TreeSet, `hashCode()` · `equals()` 재정의(⚠ 함께 재정의), TreeSet과 `Comparable`(`compareTo()` 반환값 규칙 · 호출 순서 · ⚠ 자주 틀리는 컴파일 오류) |
| 12-3 | [List · ArrayList · Vector · Stack](1-lecture/12-3-list-arraylist-vector-stack.md) | ArrayList 주요 메소드(⚠ `removeRange`는 protected), 반복 3가지, Vector(동기화, 100% 증가, ⚠ `system` 오타), `java.util.Stack`(peek vs pop, `search`는 1부터) |
| 12-4 | [Queue · PriorityQueue · LinkedList](1-lecture/12-4-queue-priorityqueue-linkedlist.md) | Queue 메소드(`offer` · `poll` · `peek`), PriorityQueue(⚠ 출력은 정렬 순서가 아님), `Comparable` vs `Comparator`(`compare()` 한 줄씩 · Comparator 정의 세 가지 · ⚠ 자주 틀리는 컴파일 오류), LinkedList를 스택 · 큐로(⚠ `push` / `pop`은 맨 앞) |
| 12-5 | [Map · HashMap · TreeMap · LinkedHashMap](1-lecture/12-5-map-hashmap-treemap-linkedhashmap.md) | `put` · `get` · `remove`, `keySet` · `entrySet` 반복, 사용자 정의 키(`hashCode` · `equals` / `Comparable`), ⚠ raw 타입 `Map`의 for-each 컴파일 오류, Map 비교(⚠ LinkedHashMap 검색도 O(1)) |

### 강의 예제 코드 ([`1-lecture/code/`](1-lecture/code/README.md))

| 파일 | 차시 | 내용 |
|---|---|---|
| [GenericStackTest.java](1-lecture/code/README.md#실습-지네릭-스택-클래스) | 12-1 | [실습] 지네릭 스택 `Stack<T>`, `FullException` · `EmptyException` |
| [GenericMethodTest.java](1-lecture/code/README.md#지네릭-메소드) | 12-1 | 지네릭 메소드 `<T> void print(T arg)`, 타입 추론 |
| [WildcardTest.java](1-lecture/code/README.md#타입-변수와-와일드카드) | 12-1 | `List<?>`, `<T>`가 꼭 필요한 두 경우, `? extends Number`, `? super Integer` |
| [IteratorTest.java](1-lecture/code/README.md#실습-반복자를-이용한-데이터-순차적-접근) | 12-2 | [실습] `Vector<Double>`을 Iterator로 합산 |
| [HashSetCatTest.java](1-lecture/code/README.md#실습-hashset-예제) | 12-2 | [실습] `HashSet<Cat>`의 중복과 `hashCode()` · `equals()` 재정의 |
| [TreeSetCatTest.java](1-lecture/code/README.md#실습-treeset-예제) | 12-2 | [실습] `TreeSet<Cat>`: `ClassCastException`, `Comparable` 구현 |
| [ArrayListTest.java](1-lecture/code/README.md#실습-arraylist-주요-기능) | 12-3 | [실습] ArrayList 주요 기능 |
| [VectorTest.java](1-lecture/code/README.md#실습-vector-사용) | 12-3 | [실습] Vector, `capacity()` |
| [StackTest.java](1-lecture/code/README.md#실습-stack-예) | 12-3 | [실습] `java.util.Stack` |
| [PriorityQueueTest.java](1-lecture/code/README.md#실습-priorityqueue-실습) | 12-4 | [실습] PriorityQueue (정수 · 문자열) |
| [CatPriorityTest.java](1-lecture/code/README.md#실습-객체-우선순위-지정하기) | 12-4 | [실습] `Comparable` · `Comparator`로 Cat 우선순위 |
| [LinkedListTest.java](1-lecture/code/README.md#실습-linkedlist-사용하기) | 12-4 | [실습] LinkedList를 스택 · 큐 · 리스트로 |
| [HashMapTest.java](1-lecture/code/README.md#map-기본-사용과-hashmap-키) | 12-5 | Map 기본 사용, [실습] Cat을 HashMap 키로 |
| [TreeMapTest.java](1-lecture/code/README.md#treemap) | 12-5 | TreeMap, [실습] Cat을 TreeMap 키로 |
| [LinkedHashMapTest.java](1-lecture/code/README.md#linkedhashmap) | 12-5 | LinkedHashMap, [실습] Cat을 LinkedHashMap 키로 |

## 2️⃣ 퀴즈 ([`2-quiz/`](2-quiz/README.md))

| 파일 | 내용 |
|---|---|
| [GenericCollectionQuiz.java](2-quiz/README.md#지네릭과-컬렉션-지네릭-메소드--타입-제한--arraylist--linkedlist--hashmap) | 1번 `printArray()` 오버로딩 vs 지네릭 메소드(⚠ `int[]`는 `T[]`에 못 넘김), 2번 지네릭 `max()`(`<T extends Comparable<T>>`, ⚠ `max(6, 3.52)`는 컴파일 오류), 3번 `ArrayList<Double>`의 평균, 4번 `LinkedList<Employee>` 월급 인상, 5번 `HashMap` 반복(`entrySet()`) |

## 3️⃣ 실습 (`3-practice/`)

| 파일 | 문제 |
|---|---|
| [collections1/RandomListTest.java](3-practice/collections1/README.md#1-랜덤-리스트-randomlistt) | 1. 랜덤 리스트 `RandomList<T>` (지네릭 클래스, 배열로 직접 구현) |
| [collections1/ArrayQueueTest.java](3-practice/collections1/README.md#2-배열로-만드는-지네릭-큐-queuet-원형-큐) | 2. 배열로 만드는 지네릭 큐 `Queue<T>` (원형 큐, ⚠ `java.util.Queue`와 이름 충돌) |
| [collections1/CompareArraysTest.java](3-practice/collections1/README.md#3-두-배열을-비교하는-지네릭-메소드-compare_arrays) | 3. 두 배열을 비교하는 지네릭 메소드 `compare_Arrays` (⚠ `==`가 아니라 `equals()`) |
| [collections1/HashSetPractice.java](3-practice/collections1/README.md#4-hashset-실습-a--e) | 4. HashSet 실습 (a) \~ (e) (⚠ HashSet의 출력 순서는 우연) |
| [collections1/ArrayListPractice.java](3-practice/collections1/README.md#5-arraylist-실습-a--g) | 5. ArrayList 실습 (a) \~ (g): `add(i, e)` · 검색 · `shuffle` · `swap` · 정렬(`Comparable` vs `Comparator`) |
| [collections2/LinkedListPractice.java](3-practice/collections2/README.md#1-linkedlist-실습-a--d) | 1. LinkedList 실습 (a) \~ (d): `listIterator(1)` · `addFirst` / `addLast` / `add(i, e)` · `peekFirst` |
| [collections2/PriorityQueuePractice.java](3-practice/collections2/README.md#2-priorityqueue-실습-a--d) | 2. PriorityQueue 실습 (a) \~ (d): 최소 힙과 출력 순서 · `addAll` · `clear` · `contains` |
| [collections2/EventQueueTest.java](3-practice/collections2/README.md#3-시작-시간-순서대로-이벤트-처리-priorityqueue-e) | 3. 시작 시간 순서대로 이벤트 처리: Comparable / Comparator / 익명 클래스 / `Comparator.comparing` |

## 4️⃣ 과제 (`4-assignment/`)

| 파일 | 문제 |
|---|---|
| [collections1/PairTest.java](4-assignment/collections1/README.md#1-두-개의-수를-저장하는-pairt-u) | 1. 두 개의 수를 저장하는 `Pair<T, U>` (타입 매개변수 2개) |
| [collections1/SetTest.java](4-assignment/collections1/README.md#2-집합을-구현하는-지네릭-클래스-sett) | 2. 집합을 구현하는 지네릭 클래스 `Set<T>` (⚠ `equals()`, `java.util.Set`과 이름 충돌) |
| [collections1/HashSetAssignment.java](4-assignment/collections1/README.md#3-hashset-과제-a--e) | 3. HashSet 과제 (a) \~ (e): `clone()` · `toArray()` · `contains()` · `retainAll()` · `clear()` |
| [collections1/ArrayListAssignment.java](4-assignment/collections1/README.md#4-arraylist-과제-a--f) | 4. ArrayList 과제 (a) \~ (f): `get` · `set`(⚠ `add(i, x)`와 차이) · `remove`(⚠ `Integer` 리스트) · `sort` · `subList`(⚠ 원본의 창) · `addAll` |
| [collections2/LinkedListAssignment.java](4-assignment/collections2/README.md#1-linkedlist-과제-a--e) | 1. LinkedList 과제 (a) \~ (e): `descendingIterator` · `getFirst` / `getLast` · `contains` · ArrayList로 변환 · `isEmpty` / `clear` |
| [collections2/ScoreTest.java](4-assignment/collections2/README.md#2-장기-자랑-심사-점수-집계-scoretest) | 2. 장기 자랑 심사 점수 집계: `ArrayList<Double>`, 최저 · 최고 점수 제외 |
| [collections2/Dictionary.java](4-assignment/collections2/README.md#3-영어-사전-dictionary) | 3. 영어 사전: `HashMap<String, String>` 메뉴 (⚠ `nextInt()`와 `nextLine()`) |
| [collections2/StudentManager.java](4-assignment/collections2/README.md#4-학생-정보-관리-studentmanager) | 4. 학생 정보 관리: `LinkedList<Student>` (⚠ 삭제는 Iterator의 `remove()`) |
| [collections2/Lotto.java](4-assignment/collections2/README.md#5-로또-번호-생성기-lotto) | 5. 로또 번호 생성기: `HashSet<Integer>` (⚠ `nextInt(45) + 1`) |

## 📁 구조

```
week12-generics/
├── README.md              학습 가이드 (이 문서)
├── 1-lecture/             1️⃣ 강의 노트
│   └── code/              　  강의 예제 코드 (README + .java)
├── 2-quiz/                2️⃣ 퀴즈 (README + .java)
├── 3-practice/            3️⃣ 실습
│   ├── collections1/      지네릭 클래스 · 메소드, HashSet, ArrayList
│   └── collections2/      LinkedList, PriorityQueue
└── 4-assignment/          4️⃣ 과제
    ├── collections1/      지네릭 클래스, HashSet, ArrayList
    └── collections2/      LinkedList, ArrayList · HashMap · LinkedList · HashSet 응용
```

## ▶ 실행 방법

모든 파일에 `package` 선언이 없다. 그래서 JDK 11 이상에서는 컴파일 없이 바로 실행할 수 있다.

```bash
java 1-lecture/code/HashSetCatTest.java
java 2-quiz/GenericCollectionQuiz.java
java 4-assignment/collections1/ArrayListAssignment.java
```

키보드 입력을 받는 파일(`SetTest`, `ScoreTest`, `Dictionary`, `StudentManager`)은 실행한 뒤 값을 입력하거나, 입력을 넘겨서 실행한다.

```bash
printf '1\n2\n3\n4\n5\n6\n7\n8\n9\n10\n' | java 4-assignment/collections2/ScoreTest.java
```

Windows 콘솔에서 한글이 깨지면 다음과 같이 인코딩을 지정한다.

```bash
java -Dstdout.encoding=UTF-8 -Dstdin.encoding=UTF-8 4-assignment/collections2/Dictionary.java
```

> ⚠ **파일마다 독립된 프로그램이다.**
> - 강의 예제의 `Cat`, `Stack` 같은 보조 클래스는 예제마다 모양이 달라서 각 파일의 `static` 중첩 클래스로 넣었다. 실습 · 과제는 파일 안에 보조 클래스(`Pair`, `Set`, `Queue`, `Student` 등)를 함께 두었다. IntelliJ 모듈(`examples`+`quiz`, 실습 2개, 과제 2개) 안에서는 보조 클래스 이름이 겹치지 않는다.
> - 서로 다른 모듈에는 같은 이름의 클래스가 있을 수 있다(예: 과제 collections1의 `Set`과 `java.util.Set`). 주차 폴더 전체를 `javac`로 한 번에 컴파일하지 말고, 위처럼 `java 파일이름.java`로 **한 파일씩** 실행한다.

> 💡 **실행할 때마다 결과가 달라지는 파일**
> - `1-lecture/code/PriorityQueueTest.java`, `3-practice/collections1/RandomListTest.java`, `3-practice/collections1/ArrayListPractice.java`(`shuffle`), `4-assignment/collections2/Lotto.java`는 난수를 쓴다.
> - `1-lecture/code/HashSetCatTest.java`의 (1) \~ (3)은 `Object`의 `hashCode()`를 쓰므로 출력 순서가 실행 환경에 따라 달라질 수 있다.

---

[🏠 자바프로그래밍](../README.md) · **12주차 학습 가이드** · [📖 강의 노트](1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](1-lecture/code/README.md) · [📝 퀴즈](2-quiz/README.md) · [🧪 실습](3-practice/collections1/README.md) · [📮 과제](4-assignment/collections1/README.md)

[◀ 11주차 과제 · inheritance3](../week11-exceptions/4-assignment/inheritance3/README.md) · 다음: [12-1. 지네릭과 컬렉션 1: 지네릭 클래스 · 지네릭 메소드 · 와일드카드 ▶](1-lecture/12-1-generic-classes-methods-wildcards.md)
