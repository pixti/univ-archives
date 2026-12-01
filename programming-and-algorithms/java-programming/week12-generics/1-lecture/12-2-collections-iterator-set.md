# 12-2. 지네릭과 컬렉션 2: 컬렉션 · Iterator · Set 인터페이스와 관련 클래스

[🏠 12주차 학습 가이드](../README.md)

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

컬렉션들은 **인터페이스**와 그것을 구현한 **클래스**로 이루어져 있다(10강 인터페이스).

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

- `toString()`을 재정의했기 때문에 `iterator.next() + " "`에서 Cat이 `"2"`처럼 크기로 출력된다(10강).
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

- `compareTo()`는 두 객체의 순서를 정한다. **음수면 this가 앞, 0이면 같음, 양수면 this가 뒤**이다. `size - o.size`는 크기 오름차순이 된다.
- TreeSet은 `compareTo()`가 **0이면 같은 원소**로 본다. 그래서 TreeSet에서는 `hashCode()`, `equals()` 없이도 같은 크기의 Cat이 중복으로 걸러진다.
- 순서대로 저장되는 장점이 있지만, 추가할 때마다 정렬된 자리를 찾아야 해서 요소가 많아질수록 HashSet과 성능 차이가 많이 난다(HashSet은 평균 O(1), TreeSet은 O(log n)).

> 💡 **참고: `Comparable<Cat>`으로 쓰기** — 강의 코드의 `implements Comparable`은 raw 타입이라 `compareTo(Object o)`에서 `(Cat) o`로 형변환해야 하고 unchecked 경고가 난다. `implements Comparable<Cat>`으로 쓰면 `public int compareTo(Cat o) { return size - o.size; }`처럼 형변환 없이 쓸 수 있다. 예제 코드는 이 방식으로 작성하였다.

> 💡 **참고: `size - o.size`의 함정** — 두 값의 차이가 `int` 범위를 넘으면 오버플로로 부호가 뒤집힐 수 있다(2강). 고양이 크기처럼 작은 값은 문제없지만, 일반적으로는 `Integer.compare(size, o.size)`를 쓰는 것이 안전하다.
