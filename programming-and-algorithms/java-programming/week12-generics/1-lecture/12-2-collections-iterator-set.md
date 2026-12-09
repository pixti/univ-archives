# 12-2. 지네릭과 컬렉션 2: 컬렉션 · Iterator · Set 인터페이스와 관련 클래스

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12-1. 지네릭과 컬렉션 1: 지네릭 클래스 · 지네릭 메소드 · 와일드카드](12-1-generic-classes-methods-wildcards.md) · 다음: [12-3. 지네릭과 컬렉션 3: List 인터페이스와 관련 클래스 (ArrayList · Vector · Stack) ▶](12-3-list-arraylist-vector-stack.md)

> 관련 코드: [`code/IteratorTest.java`](code/IteratorTest.java), [`code/HashSetCatTest.java`](code/HashSetCatTest.java), [`code/TreeSetCatTest.java`](code/TreeSetCatTest.java)

**목차**

1. 컬렉션
2. 반복자 (Iterator)
3. 컬렉션 계층 구조
4. Set 인터페이스와 관련 클래스
5. [실습] HashSet 예제
6. [실습] HashSet 사용자 정의 객체 중복 제거
7. [실습] TreeSet 예제

---

## 1. 컬렉션

**컬렉션**(collection)은 배열의 단점(**고정 크기**)을 극복할 수 있는 컨테이너(데이터 저장소)이다.

- **가변 개수**의 객체들을 저장할 수 있는 공간을 제공한다. 배열은 `new int[10]`처럼 만들 때 크기를 정하면 바꿀 수 없지만, 컬렉션은 요소를 넣는 만큼 늘어난다.
- 요소들을 **추가, 삭제, 검색**할 수 있는 기능을 제공한다.
- 다양한 타입을 지원하기 위해 **지네릭 형태로 구현**되어 있다(12-1). `ArrayList<String>`, `HashSet<Integer>`처럼 쓴다.
- `java.util` 패키지에 많은 자료구조 컬렉션을 제공한다.

> ⚠ **주의:** 컬렉션에는 **객체만** 저장할 수 있다. `int`, `double` 같은 기본형은 `Integer`, `Double` 같은 wrapper 클래스로 바뀌어(오토박싱) 저장된다. 그래서 `ArrayList<int>`가 아니라 `ArrayList<Integer>`로 쓴다.

---

## 2. 반복자 (Iterator)

컬렉션 인터페이스를 구현한 클래스에서 구성 요소를 검색할 때는 `java.util` 패키지의 **`Iterator`(반복자) 인터페이스**를 사용하면 편리하다.

| 메소드 | 기능 |
|---|---|
| `boolean hasNext()` | 다음 처리할 요소가 있는지를 검사한다. 있으면 `true`를 반환한다. |
| `E next()` | 다음 요소를 반환한다. |
| `void remove()` | 마지막으로 반환된 요소를 제거한다. |

![Iterator의 커서](images/iterator-cursor.svg)

### [실습] 반복자를 이용한 데이터 순차적 접근

```java
public class UserExceptionTest {           // ⚠ 11강 코드의 이름이 그대로 남은 것 → IteratorTest
    public static void main(String[] args) {
        Vector<Double> v = new Vector<Double>();
        v.add(4.5);
        v.add(3.4);
        v.add(2.9);
        Iterator<Double> it = v.iterator();
        double sum = 0.0, d;
        while (it.hasNext()) {
            d = it.next();
            sum += d;
        }
        System.out.println(sum);           // 10.8
    }
}
```

→ [`code/IteratorTest.java`](code/IteratorTest.java)

- `v.iterator()`로 Iterator 객체를 얻고, `hasNext()`가 `true`인 동안 `next()`로 하나씩 꺼낸다. Iterator는 컬렉션 안의 현재 위치를 기억하는 "책갈피" 같은 객체이다.
- `Iterator<Double>`처럼 Iterator도 지네릭이다. `next()`가 `Double`을 돌려주므로 형변환이 필요 없다.
- `Vector`는 12-3에서 자세히 다룬다(`ArrayList`와 거의 같다).

> 💡 **참고: for-each와 Iterator** — `for (double x : v) sum += x;`처럼 for-each로 써도 같은 결과이다. for-each는 컴파일러가 내부적으로 Iterator로 바꿔 준다. 그래서 Set처럼 **인덱스가 없는** 컬렉션도 for-each로 돌 수 있다.

> ⚠ **주의: 반복하면서 지울 때는 Iterator의 `remove()`** — for-each 안에서 `v.remove(x)`처럼 컬렉션을 직접 바꾸면 `ConcurrentModificationException`이 난다. 반복하면서 지워야 하면 `it.remove()`로 **방금 `next()`가 반환한 요소**를 지운다.

---

## 3. 컬렉션 계층 구조

컬렉션들은 **인터페이스**와 그것을 구현한 **클래스**로 이루어져 있다([10-2 인터페이스](../../week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#2-인터페이스)).

```mermaid
flowchart TD
    Iterable --> Collection
    Collection --> Set
    Collection --> List
    Collection --> Queue
    Set --> HashSet
    HashSet --> LinkedHashSet
    Set --> SortedSet --> TreeSet
    List --> ArrayList
    List --> Vector --> Stack
    List --> LinkedList
    Queue --> Deque --> LinkedList
    Queue --> PriorityQueue
    Map --> HashMap --> LinkedHashMap
    Map --> SortedMap --> TreeMap
```

| 인터페이스 | 특징 | 대표 클래스 | 노트 |
|---|---|---|---|
| `Set` | **중복 불가**, 순서 없음(종류에 따라 다름) | `HashSet`, `LinkedHashSet`, `TreeSet` | 12-2 |
| `List` | **순서 있음**, 인덱스로 접근, 중복 허용 | `ArrayList`, `Vector`, `Stack`, `LinkedList` | 12-3, 12-4 |
| `Queue` | FIFO로 처리 | `LinkedList`, `PriorityQueue` | 12-4 |
| `Map` | **키-값 쌍**, 키 중복 불가 | `HashMap`, `TreeMap`, `LinkedHashMap` | 12-5 |

- `Map`은 `Collection`의 하위 타입이 **아니다**(12-5). 키와 값을 함께 저장하는 구조라서 따로 떨어져 있다.
- `LinkedList`는 `List`와 `Queue`(정확히는 `Deque`)를 **모두** 구현한다(12-4).

---

## 4. Set 인터페이스와 관련 클래스

**중복을 허용하지 않는** 데이터의 집합을 처리하기 위해 `Set` 인터페이스를 상속 및 구현한다.

| 클래스 | 구현 | 순서 | 특징 |
|---|---|---|---|
| `HashSet` | 해시 테이블 | **순서가 없음** | 빠른 접근 속도 |
| `LinkedHashSet` | 해시 테이블 + 연결 리스트 | **저장된 순서** | HashSet을 상속, 넣은 순서를 기억 |
| `TreeSet` | red-black 트리 (`SortedSet`) | **값에 따라** 정렬 | 데이터를 저장하면서 정렬하고자 할 때 유리 |

각 클래스에서 제공되는 메소드들의 간단한 사용 예이다. 세 클래스 모두 `Set`을 구현하므로 사용법이 같다.

```java
HashSet<String> set = new HashSet<String>();           // HashSet 생성
// LinkedHashSet<String> set = new LinkedHashSet<>();  // LinkedHashSet 생성
// TreeSet<String> set = new TreeSet<String>();        // TreeSet 생성
set.add("aaa");          // 요소 추가 (이미 있으면 추가하지 않고 false 반환)
set.clear();             // 모든 요소 제거
set.contains("aaa");     // 요소 포함 여부 반환
set.isEmpty();           // 셋이 비어 있는지의 여부 반환
set.remove("aaa");       // 요소 제거
set.size();              // 셋 요소의 개수 반환
```

- Set에는 **인덱스가 없다.** `get(0)` 같은 메소드가 없어서, 요소를 하나씩 보려면 Iterator나 for-each를 쓴다.
- `add()`는 `boolean`을 돌려준다. 새로 추가되면 `true`, 이미 있어서 추가되지 않으면 `false`이다.

> 💡 **참고: 강의 코드의 `“aaa”`** — 슬라이드의 `set.add(“aaa”);`처럼 둥근 따옴표(“ ”)가 섞여 있는 코드는 그대로 복사하면 컴파일 오류(`illegal character`)가 난다. 자바 문자열은 반드시 곧은 따옴표 `"`를 쓴다. 이 노트의 코드는 모두 곧은 따옴표로 고쳤다.

---

## 5. [실습] HashSet 예제

```java
class Cat {
    int size;
    public Cat(int s) { size = s; }
    public String toString() { return size + ""; }
}

public class HashSetTest {
    public static void main(String[] args) {
        HashSet<Cat> cset = new HashSet<Cat>();
        cset.add(new Cat(2));
        cset.add(new Cat(1));
        cset.add(new Cat(3));
        cset.add(new Cat(5));
        cset.add(new Cat(4));
        Iterator<Cat> iterator = cset.iterator();
        while (iterator.hasNext()) {
            System.out.print(iterator.next() + " ");
        }
    }
}   // 저장한 순서에 상관없이 처리된다
```

강의 슬라이드는 세 가지 경우를 보여 준다.

| 경우 | 코드 | 슬라이드의 실행 결과 | 설명 |
|---|---|---|---|
| ① Cat 5개 | 위 코드 | `4 2 1 3 5` | 저장한 순서에 상관없이 처리된다 |
| ② `new Cat(2)`를 하나 더 추가 | `cset.add(new Cat(2));` | `4 2 1 3 5 2` | 첫 번째 Cat(2)와 **내용은 같지만 다른 객체**이므로 추가되었다 |
| ③ 같은 객체 `c`를 두 번 추가 | `Cat c = new Cat(2); cset.add(c); … cset.add(c);` | `4 2 1 3 5` | **동일한** Cat(2) 객체가 두 번 추가되었지만 Set의 특성상 한 번만 추가된다 |

→ [`code/HashSetCatTest.java`](code/HashSetCatTest.java)

- `toString()`을 재정의했기 때문에 `iterator.next() + " "`에서 Cat이 `"2"`처럼 크기로 출력된다([10-1 메소드 재정의](../../week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#2-메소드-재정의-method-overriding)).
- ★ HashSet이 "같은 원소인가"를 판단하는 기준은 `hashCode()`와 `equals()`이다. Cat은 둘 다 재정의하지 않았으므로 `Object`의 메소드를 쓰고, `Object`의 `equals()`는 **같은 객체(주소)인지**만 비교한다. 그래서 ②의 `new Cat(2)`는 내용이 같아도 다른 객체라서 중복이 아니고, ③의 `c`는 같은 객체라서 중복이다.

> ⚠ **주의: 출력 순서는 실행할 때마다 다를 수 있다** — Cat의 `hashCode()`는 `Object`의 것으로, JVM이 객체마다 정하는 값이다. 그래서 순서는 슬라이드의 `4 2 1 3 5`와 다를 수 있다(JDK 25에서 실행하면 `1 4 5 3 2`). **HashSet은 순서를 보장하지 않는다**는 것만 기억하면 된다.

---

## 6. [실습] HashSet 사용자 정의 객체 중복 제거

사용자 정의 클래스 안에 `hashCode()`와 `equals()` 메소드를 **재정의**하면, 내용이 같은 객체를 같은 원소로 볼 수 있다.

```java
class Cat {
    int size;
    public Cat(int s) { size = s; }
    public String toString() { return size + ""; }
    @Override
    public int hashCode() {
        return Integer.toString(size).hashCode();
    }
    @Override
    public boolean equals(Object a) {
        Cat obj = (Cat) a;
        return (obj.size == this.size);
    }
}
```

이 Cat으로 5절의 ②(`new Cat(2)`를 하나 더 추가)를 실행하면 Cat(2)가 **한 번만** 저장되어 `1 2 3 4 5`가 출력된다.

1. HashSet은 먼저 새 원소의 `hashCode()`로 **저장할 칸**(버킷)을 찾는다. 이 Cat은 `size`를 문자열로 바꾼 뒤 그 문자열의 해시값을 쓴다. `size`가 같으면 해시값도 같다.
2. 같은 칸에 이미 원소가 있으면 `equals()`로 비교한다. `size`가 같으면 `true` → 같은 원소이므로 추가하지 않는다.

★ `hashCode()`와 `equals()`는 **반드시 함께** 재정의한다. `equals()`만 재정의하면 해시값이 달라서 다른 칸을 찾아가므로, `equals()`를 비교해 보지도 않고 다른 원소로 저장된다.

| 재정의 | `new Cat(2)` 두 번 추가 |
|---|---|
| 둘 다 안 함 | 2개 저장 (주소 비교) |
| `equals()`만 | 2개 저장 (해시값이 달라 비교 기회가 없음) |
| **`hashCode()` + `equals()`** | **1개 저장** ✅ |

> ⚠ **주의: `equals()`의 매개변수는 `Object`** — `public boolean equals(Cat a)`로 쓰면 재정의가 아니라 **오버로딩**이 되어 HashSet이 호출하지 않는다. `@Override`를 붙이면 이런 실수를 컴파일러가 잡아 준다. 또 강의 코드처럼 `(Cat) a`로 바로 형변환하면 Cat이 아닌 객체와 비교할 때 `ClassCastException`이 나므로, `if (!(a instanceof Cat)) return false;`로 먼저 검사하는 것이 안전하다.

> 💡 **참고:** `String`, `Integer` 같은 자바 클래스는 이미 내용 기준으로 `hashCode()`와 `equals()`가 구현되어 있다. 그래서 `HashSet<String>`에 같은 문자열을 두 번 넣으면 바로 중복이 걸러진다.

- `equals()`는 6주차에 문자열을 내용으로 비교할 때 쓴 메소드이다([6-1](../../week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md#3-문자열-비교-equals-vs-)). String은 이미 `equals()`와 `hashCode()`를 내용 기준으로 재정의해 두었기 때문에 `HashSet<String>`은 같은 문자열을 중복으로 본다. 직접 만든 클래스는 이 두 메소드를 직접 재정의해야 한다.

![HashSet이 중복을 판단하는 과정](images/hashset-buckets.svg)

---

## 7. [실습] TreeSet 예제

```java
public class TreeSetTest {
    public static void main(String[] args) {
        TreeSet<Cat> cset = new TreeSet<Cat>();
        Cat c = new Cat(2);
        cset.add(c);
        cset.add(new Cat(1));
        cset.add(new Cat(3));
        cset.add(new Cat(5));
        cset.add(new Cat(4));
        cset.add(c);
        Iterator<Cat> iterator = cset.iterator();
        while (iterator.hasNext()) {
            System.out.print(iterator.next() + " ");
        }
    }
}
```

5절의 Cat(`Comparable`이 아닌 Cat)으로 실행하면 **RunTime 오류**(`ClassCastException`)가 난다. TreeSet은 객체를 저장할 때 **순서를 파악해서 순서대로 저장**해야 하는데, Cat 클래스에는 순서를 파악할 수 있는 방법이 없기 때문이다. 컴파일은 된다.

Cat 클래스를 다음과 같이 수정해야 TreeSet을 사용할 때 오류가 발생하지 않는다.

```java
class Cat implements Comparable {
    int size;
    public Cat(int s) { size = s; }
    public String toString() { return size + ""; }
    @Override
    public int compareTo(Object o) {
        return size - ((Cat) o).size;
    }
}
```

```
1 2 3 4 5
```

→ [`code/TreeSetCatTest.java`](code/TreeSetCatTest.java)

- 순서대로 저장되는 장점이 있지만, 추가할 때마다 정렬된 자리를 찾아야 해서 요소가 많아질수록 HashSet과 성능 차이가 많이 난다(HashSet은 평균 O(1), TreeSet은 O(log n)).

### `Comparable` 인터페이스와 `compareTo()` 자세히

- 6주차에 문자열 크기를 비교한 `"apple".compareTo("banana")`([6-1](../../week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md#4-문자열-비교-compareto))가 바로 `String`이 구현한 `Comparable`의 `compareTo()`이다. 5주차의 `Arrays.sort(문자열 배열)`([5-2](../../week05-arrays/1-lecture/5-2-array-sorting-searching.md))도 이 메소드로 순서를 정했다.

`Comparable`은 "이 클래스의 객체끼리는 **크기(순서)를 비교할 수 있다**"고 알려 주는 인터페이스이다. `java.lang` 패키지에 있어서 import가 필요 없다. 추상 메소드는 `compareTo()` 하나뿐이다.

```java
public interface Comparable<T> {
    public int compareTo(T o);     // 나(this)와 o를 비교한 결과를 int로 돌려준다
}
```

`implements Comparable`이라고 쓰면 인터페이스의 규칙([10-2](../../week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#2-인터페이스))대로 `compareTo()`를 **반드시 재정의**해야 한다.

**강의 코드 한 줄씩 보기**

| 코드 | 뜻 |
|---|---|
| `class Cat implements Comparable` | Cat은 비교할 수 있는 클래스라고 선언한다. 그래야 TreeSet이 Cat을 `Comparable`로 형변환해서 `compareTo()`를 부를 수 있다 |
| `public int compareTo(Object o)` | raw 타입 `Comparable`의 메소드 모양 그대로이다. `public`, 반환형 `int`, 매개변수 `Object`가 모두 맞아야 재정의가 된다 |
| `((Cat) o).size` | `Object`에는 `size`가 없으므로 Cat으로 형변환한 뒤 `size`를 꺼낸다. 괄호를 **두 겹**으로 써야 한다 |
| `size - ((Cat) o).size` | 내(`this`) 크기에서 상대 크기를 뺀다. 내가 작으면 음수, 같으면 0, 크면 양수가 된다 |

**반환값 규칙** — `a.compareTo(b)`

| 반환값 | 뜻 | 정렬했을 때 |
|---|---|---|
| 음수 | a < b | a가 **앞** |
| 0 | a = b | 같은 것 (TreeSet은 중복으로 보고 추가하지 않음) |
| 양수 | a > b | a가 **뒤** |

- 반환값의 크기(-1인지 -100인지)는 상관없고 **부호만** 의미가 있다.
- `this.size - o.size` → **오름차순**(작은 것이 앞): `1 2 3 4 5`
- `o.size - this.size` → **내림차순**(큰 것이 앞): `5 4 3 2 1`
- 외우는 법: "**나 − 상대**면 오름차순, 순서를 뒤집으면 내림차순".

**TreeSet이 `compareTo()`를 부르는 모습** — `compareTo()` 안에 출력문을 넣어 실행해 보면 다음과 같다(JDK 25).

```text
add(c) : Cat(2)        2.compareTo(2) =  0    ← 첫 원소도 자기 자신과 한 번 비교 (비교 가능한지 확인)
add(new Cat(1))        1.compareTo(2) = -1    → 음수 → 2보다 앞
add(new Cat(3))        3.compareTo(2) =  1    → 양수 → 2보다 뒤
add(c) 한 번 더         2.compareTo(2) =  0    → 같은 원소 → add()가 false, 추가 안 함
결과                    [1, 2, 3]
```

- `compareTo()`는 우리가 직접 부르지 않는다. **TreeSet이 `add()`할 때 알아서 호출**한다.
- **새로 넣는 원소가 `this`**, 이미 들어 있는 원소가 매개변수 `o`가 된다. 결과가 음수면 왼쪽(앞), 양수면 오른쪽(뒤)으로 내려가며 자리를 찾는다.
- TreeSet은 `compareTo()`가 **0이면 같은 원소**로 본다. 그래서 `hashCode()`, `equals()` 없이도 같은 크기의 Cat이 중복으로 걸러진다(6절의 HashSet과 다른 점).

**Comparable이 아니면** — 실행하면 `ClassCastException: class Cat cannot be cast to class java.lang.Comparable`이 난다. TreeSet은 내부에서 원소를 `(Comparable)`로 형변환해서 `compareTo()`를 부르는데, Cat이 `Comparable`이 아니라서 형변환에 실패하는 것이다. 위 실행 결과처럼 첫 원소도 비교하므로 **첫 `add()`에서 바로** 예외가 난다. 컴파일러는 `TreeSet<Cat>`의 Cat이 Comparable인지 검사하지 않아서 컴파일은 된다.

**raw 타입 vs 지네릭 버전**

| | raw 타입 (강의 코드) | 지네릭 (권장) |
|---|---|---|
| 선언 | `implements Comparable` | `implements Comparable<Cat>` |
| 메소드 | `compareTo(Object o)` | `compareTo(Cat o)` |
| 본문 | `size - ((Cat) o).size` (형변환 필요) | `size - o.size` (형변환 없음) |
| 경고 | `-Xlint`로 컴파일하면 rawtypes 경고 | 없음 |

예제 코드는 지네릭 버전으로 작성하였다.

> ⚠ **주의: 자주 틀리는 `compareTo()` 컴파일 오류** — 모두 JDK 25로 컴파일해서 확인했다.
>
> | 잘못 쓴 코드 | 컴파일 오류 | 이유 |
> |---|---|---|
> | `implements Comparable` + `compareTo(Cat o)` | `Cat is not abstract and does not override abstract method compareTo(Object)` | raw 타입이면 매개변수가 `Object`여야 한다. `Cat`으로 쓰면 오버로딩이 되어 추상 메소드가 그대로 남는다 |
> | `implements Comparable<Cat>` + `compareTo(Object o)` | `name clash: ... have the same erasure, yet neither overrides the other` | 지네릭 버전이면 매개변수는 `Cat`이다 |
> | `int compareTo(Object o)` (`public` 빠짐) | `attempting to assign weaker access privileges; was public` | 인터페이스 메소드는 `public`이므로 재정의도 `public`이어야 한다 |
> | `public boolean compareTo(Cat o)` | `return type boolean is not compatible with int` | 반환형은 `int`이다. 크다/작다가 아니라 **음수 · 0 · 양수**로 답한다 |
> | `size - (Cat) o.size` | `cannot find symbol: variable size` | `.`이 형변환보다 먼저 계산되어 `Object`인 `o`에서 `size`를 찾는다. `((Cat) o).size`로 쓴다 |

> 💡 **참고: `size - o.size`의 함정** — 두 값의 차이가 `int` 범위를 넘으면 오버플로로 부호가 뒤집힐 수 있다(2강). 고양이 크기처럼 작은 값은 문제없지만, 일반적으로는 `Integer.compare(size, o.size)`를 쓰는 것이 안전하다.

---

## 더 알아보기: 컬렉션 프레임워크 한눈에 보기

| 인터페이스 | 특징 | 대표 구현 | 중복 | 순서 |
|---|---|---|---|---|
| `List` | 순서가 있는 목록, 첨자로 접근 | `ArrayList`, `LinkedList`, `Vector` | 허용 | 넣은 순서 |
| `Set` | 집합 | `HashSet` / `LinkedHashSet` / `TreeSet` | **불가** | 없음 / 넣은 순서 / 정렬 |
| `Queue` | 한쪽에서 넣고 다른 쪽에서 꺼냄 | `LinkedList`, `PriorityQueue` | 허용 | FIFO / 우선순위 |
| `Map` | 키 → 값 (Collection이 아님) | `HashMap` / `LinkedHashMap` / `TreeMap` | 키 불가 | 없음 / 넣은 순서 / 키 정렬 |

### Set이 "같은 원소"를 판단하는 방법

| 구현 | 같다고 보는 기준 | 직접 만든 클래스에 필요한 것 |
|---|---|---|
| `HashSet`, `LinkedHashSet` | `hashCode()`가 같고 `equals()`가 `true` | `hashCode()` + `equals()` **함께** 재정의 |
| `TreeSet` | `compareTo()`(또는 `compare()`)가 **0** | `Comparable` 구현 또는 `Comparator` 전달 |

- `equals()`가 `true`인 두 객체는 반드시 `hashCode()`도 같아야 한다(**규약**). 하나만 재정의하면 `HashSet`이 중복을 걸러 내지 못한다.
- `TreeSet`은 `equals()`를 보지 않는다. `compareTo()`가 0이면 내용이 달라도 같은 원소로 보고 추가하지 않는다.

### Iterator와 반복 중 삭제

- for-each는 내부적으로 `Iterator`를 쓴다. for-each로 도는 도중에 컬렉션의 `remove()`로 원소를 지우면 `ConcurrentModificationException`이 날 수 있다.
- 반복하면서 지울 때는 `Iterator`의 `remove()`를 쓰거나, `list.removeIf(x -> x % 2 == 0)`을 쓴다.

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
Set<String> hs = new TreeSet<>(List.of("pear", "apple", "fig", "apple"));
System.out.println(hs + " " + hs.size());
```

<details><summary>풀이</summary>

`[apple, fig, pear] 3` — Set은 중복을 허용하지 않고, `TreeSet`은 정렬 순서로 저장한다.

</details>

**02.** 직접 만든 `Cat` 객체를 `HashSet`에 넣을 때, 이름과 나이가 같으면 같은 객체로 보게 하려면 무엇을 해야 하는지 쓰시오.

<details><summary>풀이</summary>

`hashCode()`와 `equals()`를 **함께** 재정의한다. `HashSet`은 먼저 `hashCode()`로 칸을 찾고, 그 칸의 객체와 `equals()`로 비교한다. 하나만 재정의하면 중복을 걸러 내지 못한다.

</details>

**03.** `Iterator`로 리스트를 돌면서 짝수를 삭제하는 코드를 쓰고, for-each 안에서 `list.remove()`를 하면 안 되는 이유를 쓰시오.

<details><summary>풀이</summary>

```java
Iterator<Integer> it = list.iterator();
while (it.hasNext()) {
    if (it.next() % 2 == 0) it.remove();
}
```

for-each로 도는 중에 컬렉션을 직접 바꾸면 `ConcurrentModificationException`이 난다. 반복 중 삭제는 `Iterator`의 `remove()`로 한다.

</details>

**04.** `compareTo()`의 반환값 규칙을 쓰고, 나이 오름차순으로 정렬되도록 `Cat`의 `compareTo`를 작성하시오.

<details><summary>풀이</summary>

자신이 작으면 음수, 같으면 0, 크면 양수를 돌려준다.

```java
class Cat implements Comparable<Cat> {
    int age;
    public int compareTo(Cat o) {
        return Integer.compare(this.age, o.age);   // 또는 this.age - o.age
    }
}
```

</details>

**05.** `HashSet`, `LinkedHashSet`, `TreeSet`의 저장(출력) 순서를 쓰시오.

<details><summary>풀이</summary>

`HashSet`: 순서 보장 안 됨, `LinkedHashSet`: 추가한 순서, `TreeSet`: 정렬 순서

</details>

---

[🏠 12주차 학습 가이드](../README.md) · **[📖 강의 노트](12-1-generic-classes-methods-wildcards.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12-1. 지네릭과 컬렉션 1: 지네릭 클래스 · 지네릭 메소드 · 와일드카드](12-1-generic-classes-methods-wildcards.md) · 다음: [12-3. 지네릭과 컬렉션 3: List 인터페이스와 관련 클래스 (ArrayList · Vector · Stack) ▶](12-3-list-arraylist-vector-stack.md)
