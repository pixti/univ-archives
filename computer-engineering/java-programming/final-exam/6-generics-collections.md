# 6. 지네릭과 컬렉션 (12주차)

[🏠 기말 대비 목록](README.md) · [◀ 5. 예외 처리](5-exceptions.md) · 다음: [7. 파일 입출력 ▶](7-file-io.md)

---

**출제 안내**: 12강 퀴즈 5문항은 모두 **코드 작성**이었다(`printArray` 지네릭 메소드, `max`, ArrayList 평균, LinkedList 월급 인상, HashMap 반복). 실행 결과 문제는 컬렉션 메소드(`remove` · `push` · `poll` 등)의 결과를 묻는 형태로 대비한다.

> 📝 **꼭 풀 것**: 문제 2(★ `max(6, 3.52)`), 문제 5(`entrySet()` 반복), 문제 7 · 8(컬렉션 실행 결과)

## 먼저 외울 것

| 지네릭 규칙 | 내용 |
|---|---|
| 기본형 불가 | `ArrayList<int>` ❌ → `ArrayList<Integer>`. `int[]`는 `T[]`에 못 넘긴다 → `Integer[]` |
| 지네릭 메소드 | `public static <T> void f(T[] a)` — `<T>`는 **반환형 바로 앞** |
| 타입 제한 | `<T extends Comparable<T>>` — `T` 끼리 `>` 불가, `compareTo()`로 비교. 인터페이스도 `extends` |
| 불공변 | `List<Integer>`는 `List<Number>`의 자식이 **아니다** → `List<? extends Number>` |
| 와일드카드 | `? extends T`: T와 자식 (읽기), `? super T`: T와 부모 (넣기) |
| `new T[]` | 불가 (`(T[]) new Object[n]`) |

| 컬렉션 | 순서 · 특징 |
|---|---|
| `ArrayList` | 배열, `get(i)` 빠름. `remove(1)`은 **위치**, `remove(Integer.valueOf(1))`은 **값**(처음 것 하나) |
| `LinkedList` | 이중 연결 리스트, 앞 · 중간 삽입 빠름. `push` · `pop` · `addFirst`는 **맨 앞**, `offer` · `add`는 **맨 뒤**, `poll`은 맨 앞에서 꺼냄 |
| `Stack` | `push` · `pop` · `peek`(보기만), `search`는 맨 위가 1 |
| `PriorityQueue` | `poll()`은 작은 값부터. **`println(pq)`는 정렬 순서가 보장되지 않는다** |
| `HashSet` / `LinkedHashSet` / `TreeSet` | 순서 없음 / 넣은 순서 / 정렬 순서. 중복 불가 |
| `HashMap` / `LinkedHashMap` / `TreeMap` | 순서 없음 / 넣은 순서 / 키 정렬 순서. 같은 키로 `put`하면 **값을 덮어씀** |

- 배열은 `length`(필드), 컬렉션은 `size()`(메소드)
- 반복 중 삭제는 `Iterator`의 `it.remove()`. for-each 안에서 `list.remove()`는 `ConcurrentModificationException`
- 큐가 비었을 때 `poll()` · `peek()`은 `null`, `remove()` · `element()`는 예외
- `HashSet` · `HashMap`에 직접 만든 객체를 넣으면 **`hashCode()`와 `equals()`를 함께** 재정의

> ⚡ **컬렉션 출력 문제 푸는 법**: 문장마다 **리스트 상태를 한 줄씩 새로 적는다**(`[10, 20, 30]` → `[10, 30]` …). 인덱스를 묻는 문제는 상태 아래에 `0 1 2 3` 번호를 붙여 두면 실수가 줄어든다.

![? extends와 ? super가 허용하는 타입](../week12-generics/1-lecture/images/wildcard-bounds.svg)

## 문제 1. 오버로딩 vs 지네릭 메소드 (퀴즈 1번)

> 아래 `main`이 실행되도록 `printArray()`를 ❶ 메소드 오버로딩으로 ❷ 하나의 지네릭 메소드로 작성하시오. 필요하면 `main`도 고치시오. 출력 형식은 `[ 1 , 2 , 3 , 4 , 5 ,  ]`이다.
>
> ```java
> public static void main(String[] args) {
>     int[] arr1 = new int[] {1, 2, 3, 4, 5};
>     printArray(arr1);
>     double[] arr2 = new double[] {1.1, 2.2, 3.3, 4.4, 5.5};
>     printArray(arr2);
> }
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ 오버로딩

```java
public static void printArray(int[] arr) {
    System.out.print("[ ");
    for (int v : arr) System.out.print(v + " , ");
    System.out.println(" ]");
}
public static void printArray(double[] arr) {
    System.out.print("[ ");
    for (double v : arr) System.out.print(v + " , ");
    System.out.println(" ]");
}
```

❷ 지네릭 메소드 (`main`을 `Integer[]`, `Double[]`로 고친다)

```java
public static <T> void printArray(T[] arr) {
    System.out.print("[ ");
    for (T v : arr) System.out.print(v + " , ");
    System.out.println(" ]");
}

// main
Integer[] arr1 = {1, 2, 3, 4, 5};          // int[] → Integer[] (오토박싱)
Double[] arr2 = {1.1, 2.2, 3.3, 4.4, 5.5};  // double[] → Double[]
```

**출력 형식 맞추기** (`arr1` 기준)

| 단계 | 출력 | 누적 |
|---|---|---|
| 시작 | `"[ "` | `[ ` |
| 원소 5번 반복 | `v + " , "` | `[ 1 , 2 , 3 , 4 , 5 , ` |
| 끝 | `" ]"` + 줄바꿈 | `[ 1 , 2 , 3 , 4 , 5 ,  ]` |

**지네릭 메소드 선언 읽는 법**: `public static <T> void printArray(T[] arr)`

| 부분 | 의미 |
|---|---|
| `<T>` | "이 메소드는 타입 매개변수 T를 쓴다" 선언 (반환형 **앞**) |
| `void` | 반환형 |
| `T[] arr` | 호출할 때 넘긴 배열 타입으로 T가 정해진다(`Integer[]` → T = `Integer`) |

- ⚠ 지네릭은 **기본형을 지원하지 않는다**. `int[]`를 `T[]`에 넘기면 컴파일 오류(`int`는 T가 될 수 없다)
- `static main`에서 객체 없이 부르므로 `printArray`도 `static`
- 오버로딩은 타입이 늘 때마다 메소드를 복사해야 하고, 지네릭은 하나로 모든 참조형 배열을 처리한다.

</details>

## 문제 2. 지네릭 max (★ 퀴즈 2번)

> ❶ 두 값 중 최대값을 반환하는 지네릭 메소드 `max()`를 작성하시오.
> ❷ 다음 문장으로 호출하면 문제가 생기는가?
>
> ```java
> int i = max(5, 6);
> double f = max(6.78, 3.52);
> double g = max(6, 3.52);
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

❶

```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) > 0 ? a : b;
}
```

| 부분 | 이유 |
|---|---|
| `<T extends Comparable<T>>` | T는 참조형이라 `>`를 못 쓴다. "비교할 수 있는 타입만 받는다"고 제한해야 `compareTo()`를 부를 수 있다 |
| `a.compareTo(b) > 0` | 양수 → `a`가 크다, 0 → 같다, 음수 → `b`가 크다 |
| 반환형 `T` | 넣은 타입 그대로 돌려준다 |

- `Integer`, `Double`, `String`은 `Comparable`을 구현한다. `max("apple", "banana")` → `"banana"`(사전순)

❷

| 문장 | 박싱 결과 | T 추론 | 결과 |
|---|---|---|---|
| `max(5, 6)` | `Integer`, `Integer` | `Integer` | 정상, 6 → `int i`로 언박싱 |
| `max(6.78, 3.52)` | `Double`, `Double` | `Double` | 정상, 6.78 |
| `max(6, 3.52)` | `Integer`, **`Double`** | 정할 수 없음 | **컴파일 오류** |

**`max(6, 3.52)`가 안 되는 이유를 단계로**

1. 지네릭은 기본형을 못 받으므로 `6` → `Integer`, `3.52` → `Double`로 **각각** 박싱된다.
2. `max(T a, T b)`는 두 인자가 **같은 T**여야 한다.
3. 둘을 모두 담는 공통 타입은 `Number`인데, `Number`는 `Comparable`이 아니어서 `T extends Comparable<T>` 조건을 만족하지 못한다.
4. → T를 정할 수 없어 컴파일 오류

- ⚠ 산술식에서는 `int` → `double` 자동 형변환이 되지만, **`Integer`는 `Double`로 바뀌지 않는다**(Wrapper끼리는 상속 관계가 아니다).
- 고치기: `max(6.0, 3.52)` 또는 `max((double) 6, 3.52)`

</details>

## 문제 3. ArrayList의 평균 (퀴즈 3번)

> `double`형의 ArrayList를 매개변수로 받아 평균을 돌려주는 메소드 `getAverage`를 작성하시오. `main`에서는 `lst`에 3.0, 4.0, 5.0을 넣고 `getAverage(lst)`를 호출한다.

<details><summary><b>정답 · 풀이 보기</b></summary>

```java
public static double getAverage(ArrayList<Double> list) {
    if (list.isEmpty()) return 0.0;
    double sum = 0;
    for (double v : list) sum += v;          // Double → double 자동 언박싱
    return sum / list.size();
}

// main
ArrayList<Double> lst = new ArrayList<>();
lst.add(3.0); lst.add(4.0); lst.add(5.0);
System.out.println("평균 : " + getAverage(lst));
```

**따라가기**

| 반복 | v | sum |
|:-:|:-:|:-:|
| 1 | 3.0 | 3.0 |
| 2 | 4.0 | 7.0 |
| 3 | 5.0 | 12.0 |
| 결과 | | 12.0 / 3 = **4.0** |

출력: `평균 : 4.0`

**배열 → ArrayList 바꿔 쓰기**

| 배열 | ArrayList |
|---|---|
| `double[] a` | `ArrayList<Double> list` |
| `a.length` | `list.size()` |
| `a[i]` | `list.get(i)` |
| `a[i] = v` | `list.set(i, v)` / 추가는 `list.add(v)` |

- ⚠ 매개변수를 `ArrayList<Number>`로 하면 `ArrayList<Double>`을 넘길 수 없다(불공변). 일반화하려면 `List<? extends Number>`(값은 `v.doubleValue()`로 꺼냄)
- 빈 리스트면 0으로 나누게 되므로(`double`이라 `NaN`) `isEmpty()` 검사를 넣는다.

</details>

## 문제 4. LinkedList 월급 인상 (퀴즈 4번)

> `Employee` 타입의 LinkedList를 받아 월급을 `rate`만큼 올리는 `raiseSalary(lst, 0.2)`와 출력하는 `printSalary(lst)`를 작성하시오. 주어진 `Employee`에 오류가 있으면 고치시오.
>
> ```java
> class Employee {
>     private double salary;
>     public Employee(double salary) {this.salary = salary;}
>     public double getSalary() {return this.salary;}
>     public double setSalary(double salary) {this.salary = salary;}
> }
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

- ⚠ `setSalary()`는 반환형이 `double`인데 `return`이 없어 컴파일 오류(`missing return statement`) → **`public void setSalary(double salary)`**

```java
public static void raiseSalary(LinkedList<Employee> list, double rate) {
    for (Employee e : list)
        e.setSalary(e.getSalary() + e.getSalary() * rate);
}
public static void printSalary(LinkedList<Employee> list) {
    for (Employee e : list)
        System.out.println("월급 : " + e.getSalary());
    System.out.println("----------");
}
```

**실행 예 (월급 100, 200을 넣고 `raiseSalary(lst, 0.2)`)**

| 직원 | 인상 전 | 계산 | 인상 후 |
|---|:-:|---|:-:|
| e1 | 100.0 | 100 + 100 × 0.2 | 120.0 |
| e2 | 200.0 | 200 + 200 × 0.2 | 240.0 |

```text
월급 : 120.0
월급 : 240.0
----------
```

- 리스트에는 객체의 **참조**가 들어 있어서, 메소드 안에서 `setSalary`로 바꾼 내용이 `main`의 `lst`에도 보인다. 반환할 필요가 없다(`void`). ([1번 문서 문제 8](1-classes-static.md#문제-8-인수-전달-연습)의 "내용 변경"과 같은 원리)
- `salary`는 `private`이라 `e.salary`로 직접 못 쓴다. getter / setter를 거친다.
- LinkedList는 `get(i)`가 느리므로 for-each(Iterator)로 돈다.

</details>

## 문제 5. HashMap 반복 (퀴즈 5번)

> `String` 키와 `int` 값을 갖는 맵 `table`(`"key1"=5`, `"key2"=6`, `"key3"=7`)을 처음부터 끝까지 반복하며 `key = key1, value = 5` 형식으로 출력하는 반복문을 작성하시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

```java
HashMap<String, Integer> table = new HashMap<>();   // 값 타입은 int가 아니라 Integer
table.put("key1", 5); table.put("key2", 6); table.put("key3", 7);

for (Map.Entry<String, Integer> entry : table.entrySet()) {
    String key = entry.getKey();
    int value = entry.getValue();
    System.out.println("key = " + key + ", value = " + value);
}
```

**`entrySet()`이 돌려주는 것**

```text
table.entrySet() = { [key1 | 5], [key2 | 6], [key3 | 7] }
                      └ Map.Entry 하나 = 키 + 값 한 쌍
```

| 방법 | 반복 대상 | 값 꺼내기 |
|---|---|---|
| `entrySet()` | 키-값 쌍 | `entry.getKey()`, `entry.getValue()` |
| `keySet()` | 키 | `table.get(k)` |
| `values()` | 값 | (키는 모름) |

- `Map`은 `Iterable`이 아니라 for-each로 바로 못 돈다. 위 세 가지 중 하나로 바꿔서 돈다.
- 다른 풀이: `for (String k : table.keySet()) System.out.println("key = " + k + ", value = " + table.get(k));`
- ⚠ `HashMap`은 순서를 보장하지 않는다. 넣은 순서는 `LinkedHashMap`, 키 정렬은 `TreeMap`

![세 가지 Map의 키 순서](../week12-generics/1-lecture/images/map-order.svg)

</details>

## 문제 6. 지네릭 오류 찾기 (연습)

> ❶ 다음 코드의 오류를 쓰시오.
>
> ```java
> ArrayList<int> list = new ArrayList<>();
> class Stack<T> { T[] items = new T[10]; }
> ```
>
> ❷ 컴파일 오류가 나는 것을 모두 고르시오.
>
> 1. `List<Number> a = new ArrayList<Integer>();`
> 2. `List<? extends Number> b = new ArrayList<Integer>();`
> 3. `b.add(3);` (2번의 `b`)
> 4. `List<? super Integer> c = new ArrayList<Number>();`
> 5. `c.add(3);` (4번의 `c`)

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ 기본형 불가 → `ArrayList<Integer>`, `new T[10]` 불가(실행 중에는 `T`의 타입 정보가 지워진다) → `(T[]) new Object[10]`

❷ **1, 3**

| 번호 | 판정 | 이유 |
|:-:|:-:|---|
| 1 | ❌ | 불공변. 허용하면 `a.add(3.14)`로 `Integer` 리스트에 `Double`이 들어가 버린다 |
| 2 | ✅ | `? extends Number`는 `Integer` 리스트를 받을 수 있다 |
| 3 | ❌ | `b`가 실제로 `List<Integer>`인지 `List<Double>`인지 컴파일러는 모른다 → 아무것도 넣을 수 없다(`null` 제외) |
| 4 | ✅ | `? super Integer`는 `Integer`의 부모(`Number`, `Object`) 리스트를 받는다 |
| 5 | ✅ | 실제가 무엇이든 `Integer`를 담을 수 있는 리스트이므로 안전 |

> ⚡ **PECS**: **P**roducer **E**xtends, **C**onsumer **S**uper — 꺼내 읽기만 하면 `extends`, 넣기만 하면 `super`

</details>

## 문제 7. List 실행 결과 (연습)

> 각 코드의 출력 결과를 쓰시오.
>
> ```java
> // ❶
> ArrayList<Integer> list = new ArrayList<>(List.of(10, 20, 30, 40));
> list.remove(1);
> list.remove(Integer.valueOf(40));
> list.add(0, 5);
> System.out.println(list + " " + list.indexOf(30) + " " + list.contains(20));
>
> // ❷
> List<Integer> al = new ArrayList<>(List.of(5, 3, 8, 3));
> al.add(1, 9);
> al.set(0, 0);
> al.remove(Integer.valueOf(3));
> System.out.println(al + " " + al.size() + " " + al.indexOf(8) + " " + al.lastIndexOf(3));
> Collections.sort(al);
> System.out.println(al + " " + Collections.max(al));
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

- ❶ `[5, 10, 30] 2 false`
- ❷ `[0, 9, 8, 3] 4 2 3` / `[0, 3, 8, 9] 9`

**❶ 한 줄씩 따라가기**

| 문장 | 의미 | 리스트 상태 (아래는 인덱스) |
|---|---|---|
| 생성 | | `[10, 20, 30, 40]` ← 0 1 2 3 |
| `remove(1)` | `int` 인자 → **1번 위치** 삭제 (20) | `[10, 30, 40]` |
| `remove(Integer.valueOf(40))` | 객체 인자 → **값 40** 삭제 | `[10, 30]` |
| `add(0, 5)` | 0번 위치에 끼워 넣기 (뒤는 밀림) | `[5, 10, 30]` ← 0 1 2 |
| `indexOf(30)` | 30의 위치 | `2` |
| `contains(20)` | 20은 이미 삭제됨 | `false` |

**❷ 한 줄씩 따라가기**

| 문장 | 의미 | 리스트 상태 |
|---|---|---|
| 생성 | | `[5, 3, 8, 3]` |
| `add(1, 9)` | 1번 위치에 **끼워 넣기** | `[5, 9, 3, 8, 3]` |
| `set(0, 0)` | 0번 값을 **바꾸기** (크기 그대로) | `[0, 9, 3, 8, 3]` |
| `remove(Integer.valueOf(3))` | 값 3 중 **처음 것 하나만** 삭제 | `[0, 9, 8, 3]` ← 0 1 2 3 |
| `size()` / `indexOf(8)` / `lastIndexOf(3)` | | `4` / `2` / `3` |
| `Collections.sort(al)` | 오름차순 | `[0, 3, 8, 9]` |
| `Collections.max(al)` | 최댓값 | `9` |

- ⚠ `remove(1)`과 `remove(Integer.valueOf(1))`은 완전히 다르다. `int`를 넘기면 **위치**, `Integer` 객체를 넘기면 **값**이다.
- ⚠ `add(i, v)`는 끼워 넣어 크기가 1 늘고, `set(i, v)`는 덮어써 크기가 그대로이다.

![ArrayList의 add · set · remove](../week12-generics/1-lecture/images/arraylist-ops.svg)

</details>

## 문제 8. Stack · Queue · LinkedList 실행 결과 (연습)

> 각 코드의 출력 결과를 쓰시오.
>
> ```java
> // ❶
> Stack<Integer> st = new Stack<>();
> st.push(1); st.push(2); st.push(3);
> System.out.println(st.pop() + " " + st.peek() + " " + st + " " + st.search(1));
>
> // ❷
> LinkedList<String> ll = new LinkedList<>();
> ll.add("a"); ll.addFirst("b"); ll.push("c"); ll.addLast("d");
> System.out.println(ll + " " + ll.pop() + " " + ll.pollLast() + " " + ll);
>
> // ❸
> PriorityQueue<Integer> pq = new PriorityQueue<>(List.of(5, 1, 4, 2));
> while (!pq.isEmpty()) System.out.print(pq.poll() + " ");
> PriorityQueue<Integer> pq2 = new PriorityQueue<>(Comparator.reverseOrder());
> pq2.addAll(List.of(5, 1, 4, 2));
> System.out.println(pq2.poll() + " " + pq2.peek());
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

- ❶ `3 2 [1, 2] 2`
- ❷ `[c, b, a, d] c d [b, a]`
- ❸ `1 2 4 5 5 4`

**❶ 스택 따라가기** (`println` 인자는 **왼쪽부터** 계산한다)

| 단계 | 실행 | 스택 (왼쪽이 바닥, 오른쪽이 맨 위) | 값 |
|:-:|---|---|---|
| 1 | `push(1)`, `push(2)`, `push(3)` | `[1, 2, 3]` | |
| 2 | `pop()` — 맨 위를 **꺼내고 삭제** | `[1, 2]` | `3` |
| 3 | `peek()` — 맨 위를 **보기만** | `[1, 2]` | `2` |
| 4 | `st` 출력 | `[1, 2]` | `[1, 2]` |
| 5 | `search(1)` — 맨 위(2)가 1번, 그 아래(1)가 2번 | | `2` |

**❷ LinkedList 따라가기**

| 단계 | 실행 | 위치 | 리스트 |
|:-:|---|---|---|
| 1 | `add("a")` | 맨 뒤 | `[a]` |
| 2 | `addFirst("b")` | 맨 앞 | `[b, a]` |
| 3 | `push("c")` | 맨 앞 (스택처럼) | `[c, b, a]` |
| 4 | `addLast("d")` | 맨 뒤 | `[c, b, a, d]` |
| 5 | `ll` 출력 | | `[c, b, a, d]` |
| 6 | `pop()` → 맨 앞 꺼냄 | | `c` → `[b, a, d]` |
| 7 | `pollLast()` → 맨 뒤 꺼냄 | | `d` → `[b, a]` |
| 8 | `ll` 출력 | | `[b, a]` |

- ⚠ 첫 번째 `ll`은 `pop` **전에** 문자열로 바뀌므로 `[c, b, a, d]`, 마지막 `ll`은 두 번 꺼낸 뒤라 `[b, a]`이다.

**❸ 우선순위 큐 따라가기**

| pq (기본: 작은 값 우선) | 꺼낸 값 | pq2 (`reverseOrder`: 큰 값 우선) | 꺼낸 값 |
|---|:-:|---|:-:|
| {5, 1, 4, 2} | 1 | {5, 1, 4, 2} | `poll()` → 5 |
| {5, 4, 2} | 2 | {1, 4, 2} | `peek()` → 4 (삭제 안 함) |
| {5, 4} | 4 | | |
| {5} | 5 | | |

- ⚠ 우선순위 큐는 **넣은 순서와 상관없이** 우선순위로 나온다. `println(pq)`로 찍은 내부 배열 순서는 정렬 순서가 보장되지 않으므로 반드시 `poll()`로 꺼내며 확인한다.

![스택(LIFO)과 큐(FIFO)](../week12-generics/1-lecture/images/stack-vs-queue.svg)

</details>

## 문제 9. Set · Map 실행 결과 (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> Set<String> ts = new TreeSet<>(List.of("pear", "apple", "fig", "apple"));
> System.out.println(ts + " " + ts.size());
> Map<String, Integer> tm = new TreeMap<>();
> tm.put("b", 2); tm.put("a", 1); tm.put("b", 3);
> System.out.println(tm + " " + tm.get("c") + " " + tm.getOrDefault("c", 0) + " " + tm.containsKey("a"));
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

```text
[apple, fig, pear] 3
{a=1, b=3} null 0 true
```

**TreeSet 따라가기**

| 넣는 값 | 처리 | 집합 (정렬 상태 유지) |
|---|---|---|
| `pear` | 추가 | `[pear]` |
| `apple` | 추가 | `[apple, pear]` |
| `fig` | 추가 | `[apple, fig, pear]` |
| `apple` | **중복 → 무시** | `[apple, fig, pear]` |

**TreeMap 따라가기**

| 문장 | 처리 | 맵 (키 정렬) |
|---|---|---|
| `put("b", 2)` | 새 키 | `{b=2}` |
| `put("a", 1)` | 새 키 | `{a=1, b=2}` |
| `put("b", 3)` | **같은 키 → 값 덮어쓰기** | `{a=1, b=3}` |
| `get("c")` | 없는 키 | `null` |
| `getOrDefault("c", 0)` | 없으면 기본값 | `0` |
| `containsKey("a")` | | `true` |

- Set은 중복을 버리고, `TreeSet`은 정렬 순서(문자열은 사전순)
- Map의 키는 중복될 수 없으므로 같은 키로 `put`하면 **새 항목이 생기지 않고 값만 바뀐다**.

</details>

## 문제 10. 코드 작성 모음 (연습)

> ❶ 단어 배열 `words`의 단어별 개수를 `HashMap<String, Integer>`로 세시오.
> ❷ `Iterator`로 `List<Integer> list`를 돌며 짝수를 삭제하시오.
> ❸ `Cat`(필드 `int age`)이 나이 오름차순으로 정렬되도록 `Comparable<Cat>`을 구현하시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

```java
// ❶
Map<String, Integer> count = new HashMap<>();
for (String w : words) count.put(w, count.getOrDefault(w, 0) + 1);

// ❷
Iterator<Integer> it = list.iterator();
while (it.hasNext()) {
    if (it.next() % 2 == 0) it.remove();
}

// ❸
class Cat implements Comparable<Cat> {
    int age;
    public int compareTo(Cat o) {
        return this.age - o.age;           // 작으면 음수, 같으면 0, 크면 양수
    }
}
```

**❶ 따라가기** (`words = {"a", "b", "a"}`)

| w | `getOrDefault(w, 0)` | 넣는 값 | count |
|---|:-:|:-:|---|
| `a` | 0 (처음) | 1 | `{a=1}` |
| `b` | 0 | 1 | `{a=1, b=1}` |
| `a` | 1 | 2 | `{a=2, b=1}` |

**❷ 따라가기** (`list = [1, 2, 3, 4]`)

| `it.next()` | 짝수? | 동작 | list |
|:-:|:-:|---|---|
| 1 | X | | `[1, 2, 3, 4]` |
| 2 | O | `it.remove()` | `[1, 3, 4]` |
| 3 | X | | `[1, 3, 4]` |
| 4 | O | `it.remove()` | `[1, 3]` |

- ⚠ `for (int v : list) if (v % 2 == 0) list.remove(...)`는 `ConcurrentModificationException`. 반복 중 삭제는 **`it.remove()`**만 안전하다.

**❸ `Comparable` vs `Comparator`**

| | `Comparable<T>` | `Comparator<T>` |
|---|---|---|
| 위치 | 클래스 **자신**이 구현 | **외부**에서 만들어 넘김 |
| 메소드 | `compareTo(T o)` | `compare(T a, T b)` |
| 용도 | 기본 정렬 기준 | 다른 기준(내림차순, 이름순 등) |
| 사용 | `Collections.sort(list)` | `Collections.sort(list, comp)` |

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 5. 예외 처리](5-exceptions.md) · 다음: [7. 파일 입출력 ▶](7-file-io.md)
