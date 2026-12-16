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
| `PriorityQueue` | `poll()`은 작은 값부터. **`println(pq)`는 정렬 순서가 아니다** |
| `HashSet` / `LinkedHashSet` / `TreeSet` | 순서 없음 / 넣은 순서 / 정렬 순서. 중복 불가 |
| `HashMap` / `LinkedHashMap` / `TreeMap` | 순서 없음 / 넣은 순서 / 키 정렬 순서. 같은 키로 `put`하면 **값을 덮어씀** |

- 배열은 `length`(필드), 컬렉션은 `size()`(메소드)
- 반복 중 삭제는 `Iterator`의 `it.remove()`. for-each 안에서 `list.remove()`는 `ConcurrentModificationException`
- 큐가 비었을 때 `poll()` · `peek()`은 `null`, `remove()` · `element()`는 예외
- `HashSet` · `HashMap`에 직접 만든 객체를 넣으면 **`hashCode()`와 `equals()`를 함께** 재정의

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

<details><summary><b>정답 보기</b></summary>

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

- ⚠ 지네릭은 **기본형을 지원하지 않는다**. `int[]`를 `T[]`에 넘기면 컴파일 오류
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

<details><summary><b>정답 보기</b></summary>

❶

```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) > 0 ? a : b;
}
```

- `T`는 참조형이라 `a > b`를 쓸 수 없다. `Comparable`로 제한하고 `compareTo()`로 비교한다(양수면 `a`가 크다).
- `Integer`, `Double`, `String`은 `Comparable`을 구현한다. `max("apple", "banana")` → `"banana"`

❷

| 문장 | 결과 |
|---|---|
| `max(5, 6)` | 정상, `T = Integer` → 6 |
| `max(6.78, 3.52)` | 정상, `T = Double` → 6.78 |
| `max(6, 3.52)` | **컴파일 오류** |

- `6`은 `Integer`, `3.52`는 `Double`로 박싱된다. `max(T a, T b)`는 **두 인자가 같은 타입**이어야 하는데 공통 타입(`Number`)은 `Comparable`이 아니라 `T`를 정할 수 없다.
- ⚠ 산술식에서는 `int` → `double` 자동 형변환이 되지만, **`Integer`는 `Double`로 바뀌지 않는다**.
- 고치기: `max(6.0, 3.52)` 또는 `max((double) 6, 3.52)`

</details>

## 문제 3. ArrayList의 평균 (퀴즈 3번)

> `double`형의 ArrayList를 매개변수로 받아 평균을 돌려주는 메소드 `getAverage`를 작성하시오. `main`에서는 `lst`에 3.0, 4.0, 5.0을 넣고 `getAverage(lst)`를 호출한다.

<details><summary><b>정답 보기</b></summary>

```java
public static double getAverage(ArrayList<Double> list) {
    if (list.isEmpty()) return 0.0;
    double sum = 0;
    for (double v : list) sum += v;          // Double → double 자동 언박싱
    return sum / list.size();
}
```

출력: `평균 : 4.0`

- `ArrayList<double>`이 아니라 **`ArrayList<Double>`**
- 배열의 `length` 대신 **`size()`**, `arr[i]` 대신 **`get(i)`**
- ⚠ 매개변수를 `ArrayList<Number>`로 하면 `ArrayList<Double>`을 넘길 수 없다(불공변). 일반화하려면 `List<? extends Number>`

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

<details><summary><b>정답 보기</b></summary>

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

- 리스트에는 객체의 **참조**가 들어 있어서, 메소드 안에서 `setSalary`로 바꾼 내용이 `main`의 `lst`에도 보인다. 반환할 필요가 없다(`void`).
- `salary`는 `private`이라 `e.salary`로 직접 못 쓴다. getter / setter를 거친다.
- LinkedList는 `get(i)`가 느리므로 for-each(Iterator)로 돈다.

</details>

## 문제 5. HashMap 반복 (퀴즈 5번)

> `String` 키와 `int` 값을 갖는 맵 `table`(`"key1"=5`, `"key2"=6`, `"key3"=7`)을 처음부터 끝까지 반복하며 `key = key1, value = 5` 형식으로 출력하는 반복문을 작성하시오.

<details><summary><b>정답 보기</b></summary>

```java
for (Map.Entry<String, Integer> entry : table.entrySet()) {
    String key = entry.getKey();
    int value = entry.getValue();
    System.out.println("key = " + key + ", value = " + value);
}
```

- `Map`은 `Iterable`이 아니라 for-each로 바로 못 돈다. `entrySet()`(키-값 쌍), `keySet()`(키), `values()`(값)로 바꿔서 돈다.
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

<details><summary><b>풀이 보기</b></summary>

❶ 기본형 불가 → `ArrayList<Integer>`, `new T[10]` 불가(실행 중에는 `T`의 타입 정보가 지워진다) → `(T[]) new Object[10]`

❷ **1, 3** — 1은 지네릭이 불공변이라 안 된다. 3은 `? extends`로 받은 리스트는 실제 타입을 몰라 넣을 수 없다. `? super Integer`에는 `Integer`를 넣을 수 있다.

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

<details><summary><b>풀이 보기</b></summary>

❶ `[5, 10, 30] 2 false` — `remove(1)`은 **1번 위치**(20), `remove(Integer.valueOf(40))`은 **값 40**

❷

```text
[0, 9, 8, 3] 4 2 3
[0, 3, 8, 9] 9
```

`[5, 3, 8, 3]` → `add(1, 9)` 끼워 넣기 `[5, 9, 3, 8, 3]` → `set(0, 0)` 바꾸기 `[0, 9, 3, 8, 3]` → **처음 나오는 3만** 삭제 `[0, 9, 8, 3]`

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

<details><summary><b>풀이 보기</b></summary>

❶ `3 2 [1, 2] 2` — `pop()`은 꺼내고 지우고, `peek()`은 보기만 한다. `search(1)`은 맨 위(2)가 1번이라 2

❷ `[c, b, a, d] c d [b, a]` — `push` · `addFirst`는 맨 앞, `add` · `addLast`는 맨 뒤. `pop`은 맨 앞에서 꺼낸다.

❸ `1 2 4 5 5 4` — 기본은 작은 값이 먼저, `Comparator.reverseOrder()`면 큰 값이 먼저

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

<details><summary><b>풀이 보기</b></summary>

```text
[apple, fig, pear] 3
{a=1, b=3} null 0 true
```

- Set은 중복을 버리고, `TreeSet`은 정렬 순서
- 같은 키 `"b"`로 다시 `put`하면 값이 3으로 바뀐다. 없는 키의 `get`은 `null`

</details>

## 문제 10. 코드 작성 모음 (연습)

> ❶ 단어 배열 `words`의 단어별 개수를 `HashMap<String, Integer>`로 세시오.
> ❷ `Iterator`로 `List<Integer> list`를 돌며 짝수를 삭제하시오.
> ❸ `Cat`(필드 `int age`)이 나이 오름차순으로 정렬되도록 `Comparable<Cat>`을 구현하시오.

<details><summary><b>풀이 보기</b></summary>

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

- `Comparable`은 클래스 **자신**의 기본 기준(`compareTo`), `Comparator`는 **외부**에서 넘기는 다른 기준(`compare`)

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 5. 예외 처리](5-exceptions.md) · 다음: [7. 파일 입출력 ▶](7-file-io.md)
