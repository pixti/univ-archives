# 8. 실전 모의고사 (7~13주차)

[🏠 기말 대비 목록](README.md) · [◀ 7. 파일 입출력](7-file-io.md)

---

총 20문항이다. 실제 퀴즈와 같은 **실행 결과 쓰기 · 오류 찾기 · 빈칸 · O/X · 서술** 형태로 구성했다. 문제마다 풀이를 접어 두었으니 먼저 답을 적은 뒤 펼쳐 확인한다. 모든 실행 결과는 JDK로 실행해 확인했다.

> 📝 **채점 기준**: 맨 아래 [정답 한눈에 보기](#정답-한눈에-보기)로 채점하고, 틀린 문항은 오른쪽 열의 주제 문서로 돌아가 복습한다.

## 1. static 카운터 — 실행 결과 (7주차)

```java
class Counter {
    static int total;
    int value;
    Counter() { total++; value = total; }
}
Counter a = new Counter();
Counter b = new Counter();
System.out.println(a.value + "," + b.value + "," + Counter.total);
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `1,2,2`

| 실행 | 변화 | a.value | b.value | 공동 total |
|---|---|:-:|:-:|:-:|
| `new Counter()` → a | `total++` → 1, `value = 1` | 1 | - | 1 |
| `new Counter()` → b | `total++` → 2, `value = 2` | 1 | 2 | 2 |

- `total`은 공동 통장(하나뿐), `value`는 개인 지갑이다. `a.value`는 **a가 만들어질 때의 total(1)**을 복사해 둔 값이라 나중에 total이 바뀌어도 그대로이다.

</details>

## 2. 인수 전달 — 실행 결과 (7주차)

```java
static void f(int[] a, int n, StringBuilder sb) {
    a[0]++;
    n++;
    sb.append("!");
    sb = new StringBuilder("X");
}
int[] arr = {1};
int n = 1;
StringBuilder sb = new StringBuilder("hi");
f(arr, n, sb);
System.out.println(arr[0] + " " + n + " " + sb);
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `2 1 hi!`

| 메소드 안의 문장 | 종류 | 호출한 쪽에 보이나 |
|---|---|:-:|
| `a[0]++` | 배열 **내용** 변경 | ✅ arr[0] = 2 |
| `n++` | 기본형 **값 복사본** 변경 | ❌ n = 1 |
| `sb.append("!")` | 객체 **내용** 변경 | ✅ "hi!" |
| `sb = new StringBuilder("X")` | 매개변수에 **대입** | ❌ |

- 자바는 항상 값을 복사한다. 참조형은 "참조 값"이 복사되므로 **같은 객체의 내용**을 바꾸면 보이고, 매개변수에 **다른 객체를 대입**하면 안 보인다.

</details>

## 3. this()와 super() — 실행 결과 (9 · 10주차)

```java
class P { P() { System.out.print("P "); } }
class C extends P {
    C()      { this(0); System.out.print("C "); }
    C(int x) { System.out.print("C" + x + " "); }
}
new C();
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `P C0 C `

| 단계 | 실행 | 출력 누적 |
|:-:|---|---|
| 1 | `C()` 진입 → 첫 줄 `this(0)` (첫 줄이 `this`이므로 `super()`는 여기 안 들어간다) | |
| 2 | `C(int)` 진입 → `super(...)`가 없으므로 숨은 `super()` → `P()` | `P ` |
| 3 | `C(int)` 나머지 | `P C0 ` |
| 4 | `C()` 나머지 | `P C0 C ` |

- 한 생성자의 첫 줄에는 `this(...)`와 `super(...)` 중 **하나만** 올 수 있다. `this(...)`로 넘긴 생성자 쪽에서 `super()`가 실행되므로 부모 생성자는 **정확히 한 번** 불린다.

</details>

## 4. 열거형 — 식의 값 (9주차)

`enum Level { LOW, MID, HIGH }`일 때 `Level.MID.name() + " " + Level.MID.ordinal() + " " + Level.values().length`의 값을 쓰시오.

<details><summary><b>풀이 보기</b></summary>

**정답**: `MID 1 3`

| 상수 | ordinal |
|---|:-:|
| LOW | 0 |
| **MID** | **1** |
| HIGH | 2 |

- `ordinal()`은 **0부터** 시작하는 선언 순서, `values()`는 모든 상수의 배열(길이 3)이다.

</details>

## 5. super.메소드()와 동적 바인딩 — 실행 결과 (10주차)

```java
class A { String name() { return "A"; } }
class B extends A { @Override String name() { return super.name() + "B"; } }
A x = new B();
System.out.println(x.name());
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `AB`

1. 변수 타입은 `A`이지만 실제 객체가 `B` → `B.name()` 실행(동적 바인딩)
2. `super.name()` → 부모 `A.name()` → `"A"`
3. `"A" + "B"` → `AB`

</details>

## 6. 필드와 메소드의 바인딩 — 실행 결과 (10주차)

```java
class A { int v = 1; int get() { return v; } }
class B extends A { int v = 2; int get() { return v; } }
A a = new B();
System.out.println(a.v + " " + a.get() + " " + ((B) a).v);
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `1 2 2`

| 식 | 종류 | 기준 | 값 |
|---|---|---|:-:|
| `a.v` | 필드 | 변수 타입 `A` | 1 |
| `a.get()` | 재정의된 메소드 | 실제 객체 `B` → `B.get()`이 B의 `v` 반환 | 2 |
| `((B) a).v` | 필드 | 변수 타입 `B` | 2 |

- 공식: **필드 · static은 왼쪽(변수 타입), 재정의된 메소드는 오른쪽(실제 객체)**

</details>

## 7. 추상 클래스 · 인터페이스 — 오류 찾기 (10주차)

다음 코드의 컴파일 오류를 모두 찾아 고치시오.

```java
interface Run { void run(); }
abstract class Base { abstract void go(); }
class X extends Base implements Run {
    void go() { }
    void run() { }
}
Base b = new Base();
```

<details><summary><b>풀이 보기</b></summary>

| 줄 | 오류 | 고치기 |
|---|---|---|
| `void run() { }` | 인터페이스 메소드는 `public abstract`인데 default 접근으로 **좁혔다** | `public void run() { }` |
| `new Base()` | 추상 클래스는 객체를 만들 수 없다 | `Base b = new X();` |

- `void go() { }`는 정상이다. `Base`의 `go()`도 default 접근이라 같은 범위이다.
- `extends`와 `implements`를 함께 쓸 때는 **`extends`가 먼저**이다.

</details>

## 8. 형변환 — 결과 구분 (10주차)

`Dog extends Animal`, `Cat extends Animal`일 때 다음 코드는 어떻게 되는가? 안전하게 고치시오.

```java
Animal an = new Cat();
Dog d = (Dog) an;
```

<details><summary><b>풀이 보기</b></summary>

**정답**: 컴파일은 되지만 실행 중 **`ClassCastException`**

1. 컴파일러: `Animal` → `Dog`는 부모 → 자식 관계라 **형변환 문법은 허용**
2. 실행: 실제 객체가 `Cat`이므로 `Dog`가 될 수 없다 → 예외

```java
if (an instanceof Dog) {        // an instanceof Dog → false, an instanceof Animal → true
    Dog d = (Dog) an;
}
```

</details>

## 9. finally와 return — 실행 결과 (11주차)

```java
static int g() {
    try { System.out.print("T "); return 1; }
    finally { System.out.print("F "); }
}
System.out.println(g());
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `T F 1`

| 단계 | 실행 | 출력 누적 |
|:-:|---|---|
| 1 | try: `T ` 출력 | `T ` |
| 2 | `return 1` → 반환값 1을 **메모** | `T ` |
| 3 | 돌아가기 전에 finally 실행 | `T F ` |
| 4 | `println(1)` | `T F 1` |

</details>

## 10. catch 선택 — 실행 결과 (11주차)

```java
try {
    String s = null;
    s.length();
} catch (ArithmeticException e) { System.out.print("A"); }
  catch (RuntimeException e)    { System.out.print("R"); }
  catch (Exception e)           { System.out.print("E"); }
  finally                       { System.out.println("F"); }
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `RF`

1. `s.length()` → `NullPointerException` 발생
2. catch를 위에서부터 검사: `ArithmeticException`? ✗ → `RuntimeException`? ✅ (`NullPointerException`의 부모) → `R`
3. **처음 맞는 catch 하나만** 실행하므로 `Exception` catch는 건너뛴다.
4. finally → `F`

</details>

## 11. throw / throws — 빈칸 (11주차)

나이가 음수이면 checked 예외 `AgeException`을 던지고 `main`에서 처리한다. 빈칸을 채우시오.

```java
class AgeException extends ______①______ {
    AgeException(String msg) { ______②______; }
}
static void check(int age) ______③______ {
    if (age < 0) ______④______;
}
// main
try { check(-1); }
catch (AgeException e) { System.out.println(e.______⑤______); }   // "음수 나이" 출력
```

<details><summary><b>풀이 보기</b></summary>

| 빈칸 | 정답 | 이유 |
|:-:|---|---|
| ① | `Exception` | checked 예외를 만들려면 `Exception` 상속 (`RuntimeException`이면 unchecked) |
| ② | `super(msg)` | 메시지는 부모(Throwable)의 private 필드 → 부모 생성자에 전달 |
| ③ | `throws AgeException` | checked라 선언 **필수** (선언부 = `throws`) |
| ④ | `throw new AgeException("음수 나이")` | 몸체 안 = `throw` + 객체 생성 |
| ⑤ | `getMessage()` | `super(msg)`로 넘긴 메시지를 꺼낸다 |

</details>

## 12. 지네릭 — 오류 찾기 (12주차)

다음 중 컴파일 오류가 나는 것을 모두 고르고 이유를 쓰시오. (`max`는 `<T extends Comparable<T>> T max(T a, T b)`)

1. `ArrayList<int> list = new ArrayList<>();`
2. `int i = max(5, 6);`
3. `double g = max(6, 3.52);`
4. `Integer[] arr = {1, 2, 3};` 후 `printArray(arr);` (`<T> void printArray(T[] a)`)

<details><summary><b>풀이 보기</b></summary>

**정답**: **1, 3**

| 번호 | 판정 | 이유 |
|:-:|:-:|---|
| 1 | ❌ | 지네릭 타입 인수는 기본형 불가 → `ArrayList<Integer>` |
| 2 | ✅ | `Integer`, `Integer` → T = `Integer` |
| 3 | ❌ | `Integer`와 `Double`로 따로 박싱 → 같은 T로 정할 수 없다(공통 타입 `Number`는 `Comparable`이 아님) |
| 4 | ✅ | `Integer[]`는 참조형 배열 → T = `Integer` (`int[]`였다면 오류) |

</details>

## 13. 와일드카드 — O/X (12주차)

`List<? extends Number> list = new ArrayList<Integer>(List.of(1, 2));`일 때

(1) `Number x = list.get(0);`은 컴파일된다.
(2) `list.add(3);`은 컴파일된다.

<details><summary><b>풀이 보기</b></summary>

| | 답 | 이유 |
|:-:|:-:|---|
| (1) | **O** | 무엇이 들어 있든 `Number`의 자식이므로 `Number`로 **읽기**는 안전 |
| (2) | **X** | 실제가 `List<Integer>`인지 `List<Double>`인지 컴파일러가 모른다 → **넣기 불가**(`null`만 가능) |

- 넣으려면 `List<? super Integer>`를 쓴다(PECS: 꺼내면 extends, 넣으면 super).

</details>

## 14. ArrayList — 실행 결과 (12주차)

```java
List<Integer> l = new ArrayList<>(List.of(1, 2, 3, 4));
l.remove(1);
l.remove(Integer.valueOf(1));
l.add(0, 9);
System.out.println(l);
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `[9, 3, 4]`

| 문장 | 의미 | 상태 |
|---|---|---|
| 생성 | | `[1, 2, 3, 4]` |
| `remove(1)` | `int` → **1번 위치**(값 2) 삭제 | `[1, 3, 4]` |
| `remove(Integer.valueOf(1))` | 객체 → **값 1** 삭제 | `[3, 4]` |
| `add(0, 9)` | 0번 위치에 끼워 넣기 | `[9, 3, 4]` |

</details>

## 15. Queue · Stack · PriorityQueue — 실행 결과 (12주차)

```java
Queue<Integer> q = new LinkedList<>();
Stack<Integer> st = new Stack<>();
PriorityQueue<Integer> pq = new PriorityQueue<>();
for (int v : new int[] {3, 1, 2}) { q.offer(v); st.push(v); pq.offer(v); }
System.out.println(q.poll() + " " + st.pop() + " " + pq.poll());
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `3 2 1`

| 자료구조 | 규칙 | 넣은 순서 3, 1, 2에서 첫 번째로 나오는 값 |
|---|---|:-:|
| `Queue` | FIFO — **먼저 넣은 것** | 3 |
| `Stack` | LIFO — **나중에 넣은 것** | 2 |
| `PriorityQueue` | **가장 작은 것** (자연 순서) | 1 |

</details>

## 16. Map — 실행 결과 (12주차)

```java
Map<String, Integer> m = new HashMap<>();
m.put("a", 1); m.put("b", 2); m.put("a", 3);
System.out.println(m.size() + " " + m.get("a") + " " + new TreeMap<>(m));
```

<details><summary><b>풀이 보기</b></summary>

**정답**: `2 3 {a=3, b=2}`

| 문장 | 처리 | 맵 |
|---|---|---|
| `put("a", 1)` | 새 키 | `{a=1}` |
| `put("b", 2)` | 새 키 | `{a=1, b=2}` |
| `put("a", 3)` | **같은 키 → 값 덮어쓰기** | `{a=3, b=2}` |

- 크기 2, `get("a")` → 3, `TreeMap`은 키 정렬 순서로 출력한다.

</details>

## 17. Comparable과 Comparator — 서술 · 실행 결과 (12주차)

❶ 객체의 기본 정렬 순서를 정하는 인터페이스와 메소드, 별도 정렬 기준을 넘기는 인터페이스와 메소드를 쓰시오.
❷ 다음 코드의 출력은?

```java
List<Integer> s = new ArrayList<>(List.of(3, 1, 2));
s.sort(Comparator.reverseOrder());
System.out.println(s);
```

<details><summary><b>풀이 보기</b></summary>

❶

| | 인터페이스 | 메소드 | 위치 |
|---|---|---|---|
| 기본 정렬 | `Comparable<T>` | `int compareTo(T o)` | 클래스 **자신**이 구현 |
| 별도 기준 | `Comparator<T>` | `int compare(T a, T b)` | **외부**에서 만들어 넘김 |

❷ `[3, 2, 1]` — `Comparator.reverseOrder()`는 자연 순서의 반대(내림차순)이다.

</details>

## 18. DataOutputStream — 파일 크기 · 읽기 (13주차)

`DataOutputStream`으로 `writeInt(7)`, `writeChar('A')`, `writeUTF("AB")`를 차례로 썼다. ❶ 기록된 바이트 수는? ❷ 읽는 메소드를 순서대로 쓰시오.

<details><summary><b>풀이 보기</b></summary>

❶ **10바이트**

| 메소드 | 크기 | 누적 |
|---|---|:-:|
| `writeInt(7)` | 4 | 4 |
| `writeChar('A')` | 2 (유니코드) | 6 |
| `writeUTF("AB")` | 길이 정보 2 + 내용 2 | 10 |

❷ `readInt()` → `readChar()` → `readUTF()` — 쓴 순서 · 타입 그대로 읽는다.

- ⚠ `writeChars("AB")`였다면 4바이트이고 `readChars()`는 **없으므로** `readChar()`를 두 번 부른다.

</details>

## 19. 인코딩 — 빈칸 · 실행 결과 (13주차)

❶ `new OutputStreamWriter(new FileOutputStream("a.txt"))`의 `getEncoding()` 결과는? (수업 환경: 한국어 Windows)
❷ `new InputStreamReader(fin, "UTF-8")`의 `getEncoding()` 결과는?
❸ ❶로 저장한 한글 파일을 ❷로 읽으면 어떻게 되는가?

<details><summary><b>풀이 보기</b></summary>

| | 정답 | 이유 |
|:-:|---|---|
| ❶ | `MS949` | 인코딩을 생략 → 플랫폼 기본 (JDK 18+는 `UTF8`) |
| ❷ | `UTF8` | `getEncoding()`은 하이픈 없는 옛 이름을 돌려준다 |
| ❸ | 한글이 깨진다 | 인코딩(MS949) ≠ 디코딩(UTF-8). 영문 · 숫자는 둘 다 1바이트라 정상 |

</details>

## 20. Scanner와 File — 실행 결과 · 서술 (13주차)

❶ 다음 코드의 출력은?

```java
Scanner sc = new Scanner("10 and 20 and 30");
sc.useDelimiter("\\s*and\\s*");
int sum = 0;
while (sc.hasNextInt()) sum += sc.nextInt();
System.out.println(sum);
```

❷ `File` 객체로 파일의 내용을 읽을 수 있는가? 객체를 파일에 저장하려면 클래스가 무엇을 구현해야 하는가?

<details><summary><b>풀이 보기</b></summary>

❶ `60`

| 토큰 | 합 |
|---|:-:|
| `10` | 10 |
| `20` | 30 |
| `30` | 60 |

- 구분자는 "앞뒤 공백을 포함한 `and`"이므로 토큰에 공백이 붙지 않는다.

❷ 없다. `File`은 경로 · 존재 여부 · 크기 같은 **파일 정보**만 다룬다. 내용은 `FileReader`, `Scanner`, `FileInputStream` 같은 스트림으로 읽는다. 객체 저장(직렬화)에는 **`Serializable`** 인터페이스를 구현하고 `ObjectOutputStream.writeObject()`를 쓴다(`transient` 필드는 제외).

</details>

---

## 정답 한눈에 보기

| 번호 | 정답 | 복습 문서 |
|:-:|---|---|
| 1 | `1,2,2` | [1. static](1-classes-static.md#문제-2-static-카운터-연습) |
| 2 | `2 1 hi!` | [1. 인수 전달](1-classes-static.md#문제-8-인수-전달-연습) |
| 3 | `P C0 C ` | [2. this()](2-constructors-enum.md#문제-6-this-체이닝과-static-블록-연습) · [3. 생성자 순서](3-inheritance.md#문제-3-생성자-호출-순서-연습) |
| 4 | `MID 1 3` | [2. 열거형](2-constructors-enum.md#문제-9-열거형-연습) |
| 5 | `AB` | [3. super](3-inheritance.md#문제-8-super로-부모-결과-확장-연습) |
| 6 | `1 2 2` | [4. 바인딩](4-abstract-interface-binding.md#문제-5-필드--static은-변수-타입-메소드는-실제-객체-연습) |
| 7 | `run()`에 `public` 누락, `new Base()` 불가 | [4. 추상 클래스](4-abstract-interface-binding.md#문제-2-추상-클래스의-오류-연습) |
| 8 | 실행 중 `ClassCastException` | [4. 형변환](4-abstract-interface-binding.md#문제-7-형변환-구분-연습) |
| 9 | `T F 1` | [5. finally](5-exceptions.md#문제-6-finally와-return-연습) |
| 10 | `RF` | [5. catch 순서](5-exceptions.md#문제-4-catch-순서-퀴즈-4번) |
| 11 | `Exception` / `super(msg)` / `throws AgeException` / `throw new AgeException("음수 나이")` / `getMessage()` | [5. 빈칸](5-exceptions.md#문제-2-throw--throws-빈칸--퀴즈-2번) |
| 12 | 1, 3 | [6. max](6-generics-collections.md#문제-2-지네릭-max--퀴즈-2번) |
| 13 | O, X | [6. 와일드카드](6-generics-collections.md#문제-6-지네릭-오류-찾기-연습) |
| 14 | `[9, 3, 4]` | [6. List](6-generics-collections.md#문제-7-list-실행-결과-연습) |
| 15 | `3 2 1` | [6. Stack · Queue](6-generics-collections.md#문제-8-stack--queue--linkedlist-실행-결과-연습) |
| 16 | `2 3 {a=3, b=2}` | [6. Map](6-generics-collections.md#문제-9-set--map-실행-결과-연습) |
| 17 | `Comparable`/`compareTo`, `Comparator`/`compare` · `[3, 2, 1]` | [6. 코드 작성](6-generics-collections.md#문제-10-코드-작성-모음-연습) |
| 18 | 10바이트 · `readInt` → `readChar` → `readUTF` | [7. Data 스트림](7-file-io.md#문제-5-dataoutputstream-쓰기--읽기-연습) |
| 19 | `MS949` · `UTF8` · 한글 깨짐 | [7. 실행 결과](7-file-io.md#문제-3-실행-결과-쓰기--퀴즈-3--5번) |
| 20 | `60` · 아니다, `Serializable` | [7. 직렬화와 File](7-file-io.md#문제-10-직렬화와-file-연습) |

---

[🏠 기말 대비 목록](README.md) · [◀ 7. 파일 입출력](7-file-io.md)
