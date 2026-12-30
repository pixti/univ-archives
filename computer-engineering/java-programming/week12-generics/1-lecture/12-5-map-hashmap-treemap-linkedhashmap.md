# 12-5. 지네릭과 컬렉션 5: Map 관련 클래스 (HashMap · TreeMap · LinkedHashMap)

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12-4. 지네릭과 컬렉션 4: Queue 관련 클래스 (PriorityQueue · LinkedList)](12-4-queue-priorityqueue-linkedlist.md) · 다음: [12주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: [`code/HashMapTest.java`](code/HashMapTest.java), [`code/TreeMapTest.java`](code/TreeMapTest.java), [`code/LinkedHashMapTest.java`](code/LinkedHashMapTest.java), [`2-quiz/GenericCollectionQuiz.java`](../2-quiz/GenericCollectionQuiz.java)

**목차**

1. Map 인터페이스 관련 클래스
2. 요소 추가 · 접근 · 반복 · 제거
3. [실습] 사용자 정의 클래스 객체를 HashMap 키로 사용
4. TreeMap
5. LinkedHashMap
6. Map 비교

---

## 1. Map 인터페이스 관련 클래스

`java.util.Map`은 **키(key)와 값(value)을 매핑**해 주는 데 필요한 메소드를 선언하고 있는 인터페이스이다. 사전에서 단어(키)로 뜻(값)을 찾는 것과 같다.

- ★ **키는 중복될 수 없고, 값은 중복될 수 있다.** 같은 키로 다시 넣으면 기존 값을 덮어쓴다.
- `Map` 인터페이스는 `Collection` 인터페이스의 **서브타입이 아니기** 때문에, Collection 인터페이스를 구현한 클래스들(List, Set, Queue)과 약간 다르게 동작한다. 예를 들어 `add()`가 아니라 `put()`으로 넣고, Map 자체를 for-each로 돌 수 없어서 `keySet()` 등으로 꺼내서 돈다.
- Map 인터페이스를 구현한 클래스들은 요소들을 반복 처리할 때 **방문하는 순서**와 요소들을 **추가 또는 접근하는 시간**에 약간의 차이들이 있다. 예를 들면, `HashMap`은 순서를 보장하지 않지만, `TreeMap`은 반복 처리 시 **키의 정렬에 따른 순서**를 보장한다.

| 클래스 | 구현 | 반복 순서 | 키 조건 |
|---|---|---|---|
| `HashMap` | 해시 테이블 | 보장 안 됨 | `hashCode()`, `equals()` |
| `TreeMap` | red-black 트리 (`SortedMap`) | **키의 정렬 순서** | `Comparable` 또는 `Comparator` |
| `LinkedHashMap` | 해시 테이블 + 연결 리스트 | **추가한 순서** | `hashCode()`, `equals()` |

```mermaid
classDiagram
    direction TB
    class Map { <<interface>> }
    class SortedMap { <<interface>> }
    Map <|.. HashMap
    HashMap <|-- LinkedHashMap
    Map <|-- SortedMap
    SortedMap <|.. TreeMap
```

![세 가지 Map의 키 순서](images/map-order.svg)

> 💡 **참고:** 12-2의 Set과 짝을 이룬다. `HashSet`은 내부적으로 `HashMap`의 키 부분만 쓰고, `TreeSet`은 `TreeMap`, `LinkedHashSet`은 `LinkedHashMap`을 쓴다. 그래서 순서와 키 조건이 Set과 똑같다.

---

## 2. 요소 추가 · 접근 · 반복 · 제거

### 요소 추가 및 접근

Map에 요소를 추가할 경우 Map 인터페이스의 **`put` 메소드**를 사용한다.

```java
HashMap mapH = new HashMap();
// 또는 HashMap<String, String> mapH = new HashMap<String, String>();
mapH.put("키1", "값1");
mapH.put("키2", "값2");
mapH.put("키3", "값3");
String e1 = (String) mapH.get("키1");   // 저장된 값 조회 → "값1"
mapH.put("키1", "값4");                 // 키1에 대응되는 값을 검색하면 값4로 검색된다
```

- `get(키)`는 키에 대응되는 값을 돌려준다. **없는 키면 `null`**이다.
- 같은 키로 다시 `put()`하면 새 요소가 추가되지 않고 **값만 바뀐다.** `put()`은 바뀌기 전 값(없었으면 `null`)을 돌려준다.
- 강의 코드의 첫 줄처럼 타입 없이 `new HashMap()`(raw 타입)으로 만들면 `get()`이 `Object`를 돌려주므로 `(String)` 형변환이 필요하다. `HashMap<String, String>`처럼 **키 타입과 값 타입**을 지정하면 형변환이 필요 없다.

### 반복 처리

반복 처리할 경우 먼저 **키에 대한 iterator**를 얻은 후, 키에 대해서 대응되는 값을 얻어 처리한다.

```java
Iterator iterator = mapH.keySet().iterator();   // 키 iterator 얻기
while (iterator.hasNext()) {
    Object key = iterator.next();
    Object value = mapH.get(key);               // ⚠ 슬라이드의 mapA 는 mapH 의 오타
}
// 또는
for (Object key : mapH.keySet()) {
    Object value = mapH.get(key);
}
```

| 메소드 | 돌려주는 것 | 쓰임 |
|---|---|---|
| `keySet()` | 키들의 `Set` | 키로 반복하고 `get()`으로 값 찾기 |
| `values()` | 값들의 `Collection` | 값만 필요할 때 |
| `entrySet()` | (키, 값) 쌍 `Map.Entry`들의 `Set` | 키와 값을 함께 쓸 때 (`getKey()`, `getValue()`) |

```java
for (Map.Entry<String, String> e : mapH.entrySet()) {
    System.out.println(e.getKey() + " = " + e.getValue());
}
```

- `keySet()`으로 돌면서 `get()`을 부르면 키마다 한 번 더 찾아야 하지만, `entrySet()`은 키와 값을 한 번에 꺼낸다. 퀴즈 5번(`HashMap`을 처음부터 끝까지 반복하며 출력)이 이 방법이다. → [퀴즈](../2-quiz/README.md)

### 요소 제거

Map 내의 특정 요소를 제거할 경우 요소의 **키를 인수로** 하여 `remove` 메소드를 호출한다.

```java
mapH.remove("a");    // 키 "a"와 그 값을 함께 제거. 지운 값(없었으면 null)을 반환
```

| 메소드 | 기능 |
|---|---|
| `put(key, value)` | 추가 (키가 있으면 값을 덮어씀) |
| `get(key)` | 키로 값 찾기 (없으면 `null`) |
| `remove(key)` | 키로 삭제 |
| `containsKey(key)` / `containsValue(value)` | 키 / 값이 있는지 검사 |
| `size()`, `isEmpty()`, `clear()` | 개수, 비었는지, 모두 삭제 |
| `getOrDefault(key, 기본값)` | 키가 없으면 기본값 반환 |

→ [`code/HashMapTest.java`](code/HashMapTest.java) (1)

---

## 3. [실습] 사용자 정의 클래스 객체를 HashMap 키로 사용

우선순위 큐(12-4)에서 사용했던 Cat 클래스의 객체를 HashMap의 키로 사용한다.

```java
public class HashMapTest {
    public static void main(String[] args) {
        HashMap mapH = new HashMap();
        mapH.put(new Cat(50), "1");
        mapH.put(new Cat(30), "2");
        mapH.put(new Cat(20), "3");
        mapH.put(new Cat(60), "4");
        mapH.put(new Cat(60), "4");     // 추가됨
        for (Object s : mapH.keySet()) {
            System.out.println(mapH.get(s));
        }
    }
}
```

이전의 Cat 클래스를 그대로 사용할 경우 **`hashCode`와 `equals` 메소드가 정의되어 있지 않음**을 주의한다. 그래서 `new Cat(60)`을 두 번 넣으면 내용이 같아도 **다른 키**로 보고 둘 다 저장한다(값 5개가 출력된다). 12-2의 HashSet과 같은 이유이다.

별도의 해시 방법과, 동일 해시 값을 갖는 객체를 구별하는 방법을 지정하고 싶으면 `hashCode`, `equals` 메소드를 재정의해야 한다.

```java
class Cat {
    int size;
    public Cat(int s) { size = s; }
    public String toString() { return size + ""; }
    public int hashCode() { return size % 100; }
    public boolean equals(Object ob) {
        Cat other = (Cat) ob;
        return other.size == this.size ? true : false;
    }
}
```

```
1
3
4
2
```

→ [`code/HashMapTest.java`](code/HashMapTest.java) (2), (3)

- 재정의하면 **내용이 동일한 객체는 한 번만** 저장된다(키 4개). 두 번째 `put(new Cat(60), "4")`는 같은 키로 보고 값을 덮어쓴다.
- 출력 순서 `1 3 4 2`는 해시값 `size % 100`(50, 30, 20, 60)으로 정해진 칸 순서이다. HashMap의 기본 크기 16칸에서 50 → 2번, 20 → 4번, 60 → 12번, 30 → 14번 칸이라서 값 "1"(50), "3"(20), "4"(60), "2"(30) 순서로 나온다. 넣은 순서와 다르다.
- `return other.size == this.size ? true : false;`는 `return other.size == this.size;`와 같다. 비교 결과가 이미 `boolean`이기 때문이다.

> ⚠ **주의:** 해시값이 같다고 같은 키가 아니다. `size % 100`이면 `Cat(5)`와 `Cat(105)`의 해시값이 둘 다 5라서 같은 칸에 들어가지만, `equals()`가 `false`이므로 **다른 키**로 따로 저장된다. 해시값은 "어느 칸에 넣을지", `equals()`는 "같은 키인지"를 정한다. 그래서 둘을 함께 재정의해야 한다.

---

## 4. TreeMap

TreeMap 사용도 앞서 설명한 HashMap과 거의 동일하다.

- 내부적으로 **Red-Black Tree**로 구현되어 **키의 순서대로**(문자열이면 알파벳 순서로) 저장한다.
- 키로 사용자 정의 클래스를 사용할 경우, 그 클래스가 **`Comparable`을 구현**하거나 TreeMap 생성자에 **`Comparator`를 넘겨** 주면 된다(12-4).

```java
Map mapT = new TreeMap();
mapT.put("a", "1");
mapT.put("b", "2");
mapT.put("c", "3");
mapT.put("d", "4");
for (String s : mapT.keySet()) {     // ⚠ raw 타입 Map 이라 컴파일 오류
    System.out.println(s);
}
```

> ⚠ **주의: 슬라이드 코드는 컴파일 오류이다** — `Map mapT = new TreeMap();`처럼 raw 타입으로 선언하면 `keySet()`은 요소가 `Object`인 `Set`을 돌려준다. 그래서 `for (String s : mapT.keySet())`에서 `error: incompatible types: Object cannot be converted to String`이 난다. 다음 둘 중 하나로 고친다. LinkedHashMap의 같은 예도 마찬가지이다.
> ```java
> Map<String, String> mapT = new TreeMap<String, String>();   // ✅ 타입 지정 (권장)
> for (Object s : mapT.keySet()) { … }                         // ✅ 또는 Object 로 받기
> ```

### [실습] 사용자 정의 클래스 객체를 TreeMap 키로 사용

```java
public static void main(String a[]) {
    TreeMap<Cat, String> trmap = new TreeMap<Cat, String>();
    trmap.put(new Cat(50), "Fat");
    trmap.put(new Cat(30), "Normal");
    trmap.put(new Cat(20), "Slim");
    trmap.put(new Cat(60), "Big");
    Set<Cat> ks = trmap.keySet();
    for (Cat key : ks) {
        System.out.println(key + " ==> " + trmap.get(key));
    }
}
```

```
20 ==> Slim
30 ==> Normal
50 ==> Fat
60 ==> Big
```

→ [`code/TreeMapTest.java`](code/TreeMapTest.java)

- 키로 12-4의 **Comparable Cat**(`compareTo()`가 `size - o.size`)을 쓰므로, 넣은 순서와 상관없이 크기 오름차순(20, 30, 50, 60)으로 저장된다.
- Comparable이 아닌 Cat을 키로 넣으면 12-2의 TreeSet처럼 `ClassCastException`이 난다. TreeMap은 `hashCode()`, `equals()`가 아니라 `compareTo()`로 같은 키인지 판단한다(0이면 같은 키).
- 정렬되어 있으므로 `firstKey()`(가장 작은 키), `lastKey()`(가장 큰 키), `headMap()`, `tailMap()`처럼 순서를 이용하는 메소드도 쓸 수 있다.

---

## 5. LinkedHashMap

`LinkedHashMap`은 HashMap에 **연결 리스트를 더해** 요소들이 들어온 순서를 기억한다.

- **추가한 순서대로** 저장하고, 반복 처리도 **저장 순서대로** 처리한다.

```java
Map mapL = new LinkedHashMap();
mapL.put("a", "1");
mapL.put("b", "2");
mapL.put("c", "3");
mapL.put("d", "4");
for (String s : mapL.keySet()) {     // ⚠ TreeMap 예와 같은 컴파일 오류 → Map<String, String> 으로
    System.out.println(s);
}
```

### [실습] 사용자 정의 객체를 LinkedHashMap 키로 사용

```java
public static void main(String[] args) {
    LinkedHashMap<Cat, String> lhmap = new LinkedHashMap<Cat, String>();
    lhmap.put(new Cat(50), "Fat");
    lhmap.put(new Cat(30), "Normal");
    lhmap.put(new Cat(20), "Slim");
    lhmap.put(new Cat(60), "Big");
    Set<Cat> ks = lhmap.keySet();
    for (Cat key : ks) {
        System.out.println(key + " ==> " + lhmap.get(key));
    }
}
```

```
50 ==> Fat
30 ==> Normal
20 ==> Slim
60 ==> Big
```

→ [`code/LinkedHashMapTest.java`](code/LinkedHashMapTest.java)

- TreeMap 실습과 같은 데이터인데, 결과가 **넣은 순서**(50, 30, 20, 60) 그대로이다.
- 키를 찾는 방식은 HashMap과 같은 해시 방식이라서, 사용자 정의 클래스를 키로 쓰려면 `hashCode()`, `equals()`를 재정의해야 한다.
- 같은 키로 다시 `put()`해서 값을 바꿔도 순서는 처음 넣은 자리 그대로이다.

---

## 6. Map 비교

| 클래스 | 장점 | 단점 / 주의 |
|---|---|---|
| `HashMap` | 배열과 해시 함수로 구현되어 **검색, 추가 성능이 좋다**(평균 O(1)). | 반복 처리 시 **처리 순서를 예측하기 힘들다.** |
| `TreeMap` | 키 값에 따라 **정렬**되어, 일정한 순서대로 반복 처리할 경우 유리하다. | 추가할 때 순서를 유지한 형태로 넣어야 해서(O(log n)) 많은 요소를 추가하면 성능이 좋지 않을 수 있다. |
| `LinkedHashMap` | **입력 순서대로** 저장되어 순서가 중요한 경우에 쓴다. | 순서를 기억하는 연결 리스트만큼 메모리를 더 쓴다. |

> ⚠ **주의: LinkedHashMap의 검색이 O(n)이라는 설명** — 강의 슬라이드에는 "LinkedHashMap은 요소 접근 시에 최악의 경우 O(n)의 시간이 걸리므로 많은 검색을 요구할 때 사용하지 않는 것이 좋다"고 되어 있다. 하지만 LinkedHashMap은 **HashMap을 상속**하고 키 검색은 HashMap과 똑같이 해시 테이블로 한다. 연결 리스트는 **순서를 기억하는 데만** 쓰므로 `get()`, `put()`, `containsKey()`는 HashMap처럼 평균 O(1)이다(자바 API 문서). 해시값이 한 칸에 몰리는 최악의 경우 느려지는 것은 HashMap도 같다. 시험에서는 슬라이드 기준으로 답하되, 실제 동작은 이렇다는 것을 알아 둔다.

★ 고르는 기준

- 순서가 상관없고 빠르게 찾기만 하면 된다 → **HashMap** (가장 많이 쓴다)
- 키의 정렬 순서로 출력해야 한다 (사전, 성적순) → **TreeMap**
- 넣은 순서대로 출력해야 한다 → **LinkedHashMap**

> ★ 과제 collections2 3번(영어 사전)이 `HashMap<String, String>` 문제이다. → [과제 collections2](../4-assignment/collections2/README.md#3-영어-사전-dictionary)

---

## 더 알아보기: Map을 다루는 방법

### 주요 메소드

| 메소드 | 하는 일 | 돌려주는 값 |
|---|---|---|
| `put(k, v)` | 추가. 같은 키가 있으면 **값을 바꿈** | 이전 값 (없으면 `null`) |
| `get(k)` | 값 조회 | 없으면 `null` |
| `getOrDefault(k, d)` | 값 조회, 없으면 d | |
| `containsKey(k)` / `containsValue(v)` | 키 / 값이 있는가 | `boolean` |
| `remove(k)` | 삭제 | 지운 값 |
| `keySet()` / `values()` / `entrySet()` | 키 집합 / 값 모음 / (키, 값) 쌍 집합 | |
| `merge(k, 1, Integer::sum)` | 없으면 1, 있으면 기존 값 + 1 | |

### 세 가지 반복 방법

```java
for (String k : map.keySet()) System.out.println(k + "=" + map.get(k));          // 키로 다시 찾음
for (Map.Entry<String, Integer> e : map.entrySet())                            // 쌍을 한 번에 (권장)
    System.out.println(e.getKey() + "=" + e.getValue());
map.forEach((k, v) -> System.out.println(k + "=" + v));                        // 람다
```

### 단어 개수 세기 (가장 많이 나오는 Map 문제)

```java
Map<String, Integer> count = new HashMap<>();
for (String w : words) count.put(w, count.getOrDefault(w, 0) + 1);
// 또는 count.merge(w, 1, Integer::sum);
```

### TreeMap만의 메소드

키가 정렬되어 있으므로 범위를 다룰 수 있다: `firstKey()`, `lastKey()`, `lastEntry()`, `headMap(k)`(k 미만), `tailMap(k)`(k 이상), `floorKey(k)`(k 이하 중 최대).

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
Map<String, Integer> tm = new TreeMap<>();
tm.put("b", 2); tm.put("a", 1); tm.put("b", 3);
System.out.println(tm + " " + tm.get("c") + " " + tm.getOrDefault("c", 0) + " " + tm.containsKey("a"));
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `{a=1, b=3} null 0 true`

| 문장 | 처리 | 맵 (키 정렬) |
|---|---|---|
| `put("b", 2)` | 새 키 | `{b=2}` |
| `put("a", 1)` | 새 키 | `{a=1, b=2}` |
| `put("b", 3)` | **같은 키 → 값 덮어쓰기** | `{a=1, b=3}` |
| `get("c")` / `getOrDefault("c", 0)` | 없는 키 | `null` / `0` |

</details>

**02.** `HashMap<String, Integer> map`의 모든 키와 값을 `키 = 값`으로 출력하는 코드를 `entrySet()`으로 쓰시오.

<details><summary>풀이</summary>

```java
for (Map.Entry<String, Integer> e : map.entrySet()) {
    System.out.println(e.getKey() + " = " + e.getValue());
}
```

</details>

**03.** 단어 배열 `words`의 단어별 개수를 `HashMap<String, Integer>`로 세는 코드를 쓰시오.

<details><summary>풀이</summary>

```java
Map<String, Integer> count = new HashMap<>();
for (String w : words) {
    count.put(w, count.getOrDefault(w, 0) + 1);
}
```

</details>

**04.** `HashMap`, `TreeMap`, `LinkedHashMap`의 키 순서와 키 객체의 조건을 쓰시오.

<details><summary>풀이</summary>

- `HashMap`: 순서 보장 안 됨, 키는 `hashCode()` · `equals()`
- `TreeMap`: 키의 정렬 순서, 키는 `Comparable`(또는 `Comparator`)
- `LinkedHashMap`: 추가한 순서, 키는 `hashCode()` · `equals()`

</details>

**05.** 다음 코드의 실행 결과를 쓰시오.

```java
List<Integer> list = new ArrayList<>(List.of(3, 1, 4, 1, 5));
Set<Integer> set = new TreeSet<>(list);
Map<Integer, Integer> freq = new TreeMap<>();
for (int v : list) freq.put(v, freq.getOrDefault(v, 0) + 1);
list.remove(Integer.valueOf(1));
System.out.println(list + " " + set + " " + freq);
```

<details><summary>풀이</summary>

`[3, 4, 1, 5] [1, 3, 4, 5] {1=2, 3=1, 4=1, 5=1}` — `remove(Integer.valueOf(1))`은 **처음 나오는** 값 `1` 하나만 지운다. `TreeSet`은 중복 제거 + 정렬, `TreeMap`은 키 오름차순으로 빈도를 저장한다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
Map<String, Integer> m = new HashMap<>();
m.put("a", 1); m.put("b", 2); m.put("a", 3);
System.out.println(m.size() + " " + m.get("a") + " " + new TreeMap<>(m));
```

<details><summary>풀이</summary>

`2 3 {a=3, b=2}` — `"a"` 키에 `put`을 다시 하면 새 항목이 생기지 않고 값만 `3`으로 덮어씌워져 크기는 `2`이다.

</details>

---

## 12주차 핵심 요약 및 함정

- **지네릭 핵심**:
  - ⚠ **기본형 불가**: `ArrayList<int>` ❌ → `ArrayList<Integer>`, `int[]`는 `T[]`에 못 넘김 → `Integer[]`.
  - 지네릭 메소드: `public static <T> void f(T[] a)` — `<T>`는 반환형 **앞**. 크기 비교는 `<T extends Comparable<T>>` + `compareTo()`. ⚠ `max(6, 3.52)`는 `Integer`와 `Double`이라 컴파일 오류.
  - **불공변 & 와일드카드 (PECS)**: `List<Integer>`는 `List<Number>`의 자식이 아니다. 꺼내 읽기는 `? extends`, 넣기는 `? super`. `new T[]` 불가 → `(T[]) new Object[n]`.
- **컬렉션 핵심**:
  - ⚠ `list.remove(1)` = **1번 위치**, `list.remove(Integer.valueOf(1))` = **값 1** (처음 것 하나만 삭제). `add(i, v)`는 끼워 넣기(크기 +1), `set(i, v)`는 바꾸기.
  - `Stack` = LIFO(`push` · `pop` · `peek`), `Queue` = FIFO(`offer` · `poll`), `PriorityQueue` = **작은 값부터**(`println(pq)`는 정렬 순서가 아님, `poll()`로 확인).
  - `Set`은 중복 불가, `Map`은 **같은 키로 `put`하면 값 덮어쓰기**. `Hash~` 순서 없음 / `Linked~` 넣은 순서 / `Tree~` 정렬 순서.
  - ⚠ `HashSet` · `HashMap`에 직접 만든 객체를 넣으면 **`hashCode()`와 `equals()`를 함께** 재정의.
  - ⚠ **반복 중 삭제**: for-each 안에서 `list.remove()`하면 `ConcurrentModificationException` → 반드시 `Iterator`의 **`it.remove()`** 사용.
  - `Comparable`(`compareTo`, 클래스 자신의 기본 기준) vs `Comparator`(`compare`, 외부 기준).

> ⚡ **컬렉션 출력 문제 푸는 법**: 문장마다 **리스트 · 맵 상태를 한 줄씩 새로 적는다**(`[10, 20, 30]` → `[10, 30]` …). 인덱스를 묻는 문제는 상태 아래에 `0 1 2 3` 번호를 붙여 두면 실수가 줄어든다.

---

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12-4. 지네릭과 컬렉션 4: Queue 관련 클래스 (PriorityQueue · LinkedList)](12-4-queue-priorityqueue-linkedlist.md) · 다음: [12주차 강의 예제 코드 ▶](code/README.md)
