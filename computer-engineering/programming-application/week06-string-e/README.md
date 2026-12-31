# Week 06: 문자열 심화(StringE · Explosion · ZeroTrim) & ArrayList · Iterator

[🏠 프로그래밍응용](../README.md) · [◀ 5주차](../week05-contain-string/README.md) · **6주차: StringE & ArrayList** · [9주차 ▶](../week09-classes/README.md)

[◀ 5주차: ContainString · 문자열 메소드 6종](../week05-contain-string/README.md) · 다음: [9주차: 클래스와 객체 설계 ▶](../week09-classes/README.md)

프로그래밍응용(GA1007) 6주차 정리이다. 6강 교안(`6강 - StringE.pdf`, 22쪽)에 수록된 **문자열 심화 4문항(7, 10, 11, 12번)**과 **`ArrayList` · 제네릭 `<E>` · `Iterator` 4문항(13, 14, 15, 16번)** — 총 8개 주제를 100% 빠짐없이 반영하고 자료구조의 배열 리스트 원리와 연결하였다.

---

## 1. 문자열 심화 실습 (7 · 10 · 11 · 12번)

![StringE 문자 카운팅 상태 흐름과 앞/뒤 '0' 제거(단락 평가 & substring)](images/string-e-and-zero-trim.svg)

### ① 7-StringE: `'e'` 문자 개수 범위 판별 (1~3개)

- **문제**: 문자열 `str`에 소문자 `'e'`가 **1개 이상 3개 이하** 포함되어 있으면 `true`, 아니면 `false`를 반환한다 (`"Hillo" → false`, `"Hello" → true`, `"Heelle" → true`, `"Heelele" → false`).

```java
public static boolean strE(String str) {
    if (str == null) return false;
    int count = 0;
    for (int i = 0; i < str.length(); i++) {
        if (str.charAt(i) == 'e') {
            count++;
            if (count > 3) return false; // 4개째 발견 시 조기 종료 최적화!
        }
    }
    return count >= 1 && count <= 3;
}
```

- ★ **왜 `str.charAt(i) == 'e'`가 정석인가?**
  - ✅ **`str.charAt(i) == 'e'`**: `charAt()`의 반환 타입은 기본형 `char`(2바이트 유니코드 정수)이므로 `==`로 즉시 비교해 가장 빠르고 직관적이다.
  - ❌ **`str.charAt(i) == "e"`**: `char`와 `String` 객체는 `==`로 비교 불가 → **컴파일 오류**!
  - ❌ **`str.substring(i, i + 1).equals("e")`**: 동작은 하지만 매 글자마다 새로운 `String` 객체를 Heap에 생성해 메모리·속도 낭비가 크다.

### ② 10-stringExplosion: 접두사 누적 확장

- **문제**: `"Java" → "JJaJavJava"`, `"abc" → "aababc"`, `"ab" → "aab"`.
- ★ **왜 `str.substring(0, i + 1)`인가? (`i`가 아닌 `i + 1`!)**:
  - `substring(begin, end)`는 **`end` 인덱스를 포함하지 않는 반열린 구간 `[begin, end)`**이기 때문이다.
  - `"Java"`에서 `i = 0..3`일 때 `substring(0, i + 1)`은 `"J"`, `"Ja"`, `"Jav"`, `"Java"`를 정확히 만든다.
  - ⚠ `substring(0, i)`로 쓰면 `i = 0`일 때 빈 문자열 `""`이 나오고 마지막 글자 `'a'`가 영영 누락된다!
- **복잡도 개선**: 출력 문자열 길이가 $\frac{N(N+1)}{2} = \Theta(N^2)$이므로, 루프 안에서 `result += str.substring(0, i + 1)`을 쓰면 매번 복사해 $O(N^3)$까지 증가할 수 있다. **`StringBuilder.append(str, 0, i + 1)`**을 쓰면 부분 문자열 객체조차 생성하지 않고 최적 시간 **$O(N^2)$**에 완료된다!

### ③ 11-RemoveLeadingZero & 12-RemoveTrailZero: 앞·뒤 `'0'` 제거와 ★ 단락 평가

- **문제**: `"00100234000"` → 앞쪽 `'0'` 제거: `"100234000"` / 뒤쪽 `'0'` 제거: `"00100234"`.

```java
// 11. 앞쪽 '0' 제거
public static String removeLeadingZero(String str) {
    int i = 0;
    while (i < str.length() && str.charAt(i) == '0') { // '0'인 동안 전진, 처음 '0' 아닌 곳에서 정지
        i++;
    }
    return str.substring(i);
}

// 12. 뒤쪽 '0' 제거
public static String removeTrailingZero(String str) {
    int i = str.length() - 1;
    while (i >= 0 && str.charAt(i) == '0') {           // 뒤에서부터 '0'인 동안 후진
        i--;
    }
    return str.substring(0, i + 1);                    // i번째 문자까지 포함하려면 i + 1!
}
```

- ★ **단락 평가(Short-Circuit Evaluation)와 `"000"` 경계값 방어**:
  - `&&` 연산자는 왼쪽 조건이 `false`이면 오른쪽을 평가하지 않는다.
  - 반드시 **`i < str.length()`** / **`i >= 0`**를 `&&` **왼쪽**에 두어야, `"000"`처럼 모든 글자가 `'0'`일 때 인덱스 초과 예외(`StringIndexOutOfBoundsException`) 없이 안전하게 탈출한다!
  - `"000"` 탈출 시: Leading은 `i = 3 → substring(3) = ""`, Trailing은 `i = -1 → substring(0, 0) = ""`으로 둘 다 빈 문자열을 깔끔하게 반환한다!

---

## 2. `ArrayList` · 제네릭 `<E>` · `Arrays.asList` 함정 (13번)

### ① 배열(Array) vs 연결 리스트(Linked List) vs `ArrayList`

| 특징 | 일반 배열 (`String[]`) | 연결 리스트 (`LinkedList`) | `ArrayList<E>` (가변 배열) |
|---|---|---|---|
| **내부 구조** | 고정 크기 연속 메모리 | 노드들이 참조(링크)로 연결 | **내부 배열 + 자동 리사이징** |
| **크기 조절** | 불가능 (정적) | 동적 (무한 확장) | **동적 (가득 차면 약 1.5배 새 배열 할당 후 복사)** |
| **인덱스 접근 (`get`)** | **$O(1)$** (최상) | $O(N)$ (앞에서부터 순차 탐색) | **$O(1)$** |
| **중간 삽입/삭제** | 직접 원소 밀기/당기기 필요 | 포인터만 교체 $O(1)$ *(위치 알 때)* | 뒤 원소 일괄 시프트 **$O(N)$** |
| **저장 가능 타입** | 기본형(`int`) · 참조형 모두 | 참조형 객체만 (`Integer` 등) | 참조형 객체만 (`Integer` 등, 오토박싱) |

### ② ⚠ `Arrays.asList(...)`의 결정적 함정 (13-ArrayListTest)

```java
String[] myArray = new String[] { "JAVA", "C#", "C++" };
// ❌ List<String> fixed = Arrays.asList(myArray); -> 고정 크기 래퍼! add/remove 시 UnsupportedOperationException!
// ✅ 새 ArrayList로 감싸서 복사해야 자유롭게 추가·삭제 가능!
ArrayList<String> list = new ArrayList<>(Arrays.asList(myArray));
list.add("Python");   // [JAVA, C#, C++, Python]
list.remove(1);       // 인덱스 1("C#") 삭제, 뒤 원소 자동 당김 -> [JAVA, C++, Python]
list.add("Python");   // 중복 허용 -> [JAVA, C++, Python, Python]
```

### ③ 주요 메소드 & 제네릭(Generic) 타입 매개변수 `<E>`

- **핵심 메소드**: `add(E e)`, `remove(int index)`, `size()`, `get(int index)`, `set(int index, E e)`, `contains(Object o)`, `clear()`.
- **제네릭 `<E>`의 의미**: 아직 결정되지 않은 데이터 타입을 담는 **타입 변수(Placeholder)**이다. `ArrayList<String>`으로 지정하면 내부의 모든 `E`가 컴파일 타임에 `String`으로 치환되어 타입 안전성이 보장된다.
  - 관례 기호: **`E`** (Element — 컬렉션 요소), **`T`** (Type — 일반 타입), **`K` / `V`** (Key / Value — 맵).

---

## 3. ★ `ArrayList` 순회 중 삭제와 `Iterator` (14 · 15 · 16번)

![ArrayList 순회 중 삭제 시 인덱스 밀림(i-- vs 역순)과 Iterator 교대 병합(MergeArray)](images/arraylist-remove-shift-and-iterator.svg)

### ① 14-RemoveEvenString & 16-DeleteRange — 인덱스 밀림(Index Shifting) 해결 3전략

- **14번 (`RemoveEvenString`)**: 문자열 길이가 짝수인 원소 삭제 (`["apple", "banana", "orange"]` → `["apple"]`).
- **16번 (`DeleteRange`)**: `min` 미만 또는 `max` 초과 원소 삭제 (`[1, 0, 5, 13, 42, 12, 6, 8]`에서 `< 4 || > 15` 제거 → `[5, 13, 12, 6, 8]`).

⚠ **왜 단순 정방향 `for`문에서 `remove(i)`만 호출하면 버그가 나는가?**  
`["apple"(0), "banana"(1), "orange"(2)]`에서 `i = 1`일 때 `"banana"`를 지우면 `"orange"`가 **인덱스 1로 한 칸 당겨진다**. 그런데 루프 끝의 `i++`가 실행되어 `i = 2`가 되면서 **`"orange"`를 검사조차 하지 않고 건너뛰는 버그**가 발생한다!

| 전략 | 코드 핵심 | 장단점 및 시간 복잡도 |
|---|---|---|
| **① 정방향 + `i--` 보정** *(수업 정석)* | `array.remove(i); i--;` | 삭제 직후 인덱스를 1 되돌려 당겨진 원소를 재검사. 최악 $O(N^2)$ (매 삭제마다 시프트) |
| **② 역방향 순회** *(인덱스 불변)* | `for (int i = list.size() - 1; i >= 0; i--)` | 뒤에서 지우므로 앞쪽 인덱스가 절대 밀리지 않음! `i--` 보정 불필요. 최악 $O(N^2)$ |
| **③ `Iterator.remove()`** *(표준 안전)* | `if (조건) it.remove();` | 컬렉션 내부 커서를 안전하게 갱신 (`ConcurrentModificationException` 방지). *(참고: Java 8+ `list.removeIf(...)`는 한 번에 압축해 **$O(N)$**!)* |

### ② 15-MergeArray: `Iterator`로 두 `ArrayList` 교대 병합

- **문제**: 길이가 다른 두 `ArrayList<Integer>`를 원소 하나씩 교대로 병합한다 (`[1, 2, 3, 4, 5, 6]` + `[11, 22, 33]` → `[1, 11, 2, 22, 3, 33, 4, 5, 6]`).
- **`Iterator` 3대 메소드** *(회전 초밥 벨트 비유)*:
  1. `hasNext()`: 다음 원소가 남아 있는지 확인 (`boolean`, 벨트에 접시가 오는지 눈으로 확인).
  2. `next()`: 다음 원소를 꺼내고 커서를 한 칸 전진 (`hasNext()` 확인 없이 빈 상태에서 호출하면 **`NoSuchElementException`** 발생!).
  3. `remove()`: 방금 `next()`로 꺼낸 원소를 컬렉션에서 안전하게 삭제.

```java
public static ArrayList<Integer> merge(ArrayList<Integer> list1, ArrayList<Integer> list2) {
    Iterator<Integer> i1 = list1.iterator();
    Iterator<Integer> i2 = list2.iterator();
    ArrayList<Integer> result = new ArrayList<>();

    // 두 리스트 중 하나라도 남은 원소가 있는 동안 계속 반복!
    while (i1.hasNext() || i2.hasNext()) {
        if (i1.hasNext()) result.add(i1.next());
        if (i2.hasNext()) result.add(i2.next());
    }
    return result;
}
```

- **장점**: 두 리스트의 길이가 달라도 별도의 잔여 복사 루프나 인덱스 범위 검사(`i < list2.size()`) 없이 깔끔하게 처리되며, `LinkedList`·`HashSet`처럼 인덱스가 없는 자료구조에서도 동일한 패턴(다형성)으로 재사용할 수 있다.
- **복잡도**: 두 리스트의 크기가 $N, M$일 때 각 원소를 정확히 1회 방문·추가 → **시간 $O(N + M)$, 공간 $O(N + M)$**.

---

## 4. 실행 가능한 리팩터링 코드

6주차 7개 핵심 알고리즘(`strE`, `stringExplosion`, `removeLeadingZero`, `removeTrailingZero`, `removeEvenLengthStrings`, `mergeAlternating`, `deleteOutOfRange`)을 모두 통합 검증한 코드는 [code/StringE.java](code/StringE.java)에서 확인할 수 있다.

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [6-1. 문자열 비교·추출](../../java-programming/week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md) · [6-3. StringBuilder](../../java-programming/week06-strings/1-lecture/6-3-stringbuilder.md) · [4-1. while 문과 단락 평가](../../java-programming/week04-iteration/1-lecture/4-1-while-loop.md)
- **자료구조**: [2-1. 배열 리스트(ArrayList)의 내부 구현과 시프트 비용 $O(N)$](../../data-structures/week02-array-list/2-1-array-list.md) · [1-4. 제네릭 `<E>`와 컬렉션 기초](../../data-structures/week01-intro/1-4-java-review.md) · [과제 1: 두 정렬 배열 병합 $O(N)$ 분석](../../data-structures/assignments/hw1-basics/README.md)

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>removeLeadingZero</code>의 조건을 <code>while (str.charAt(i) == '0' &amp;&amp; i &lt; str.length())</code>로 순서를 바꾸면 어떤 입력에서 어떤 오류가 발생하는가?</summary>

- **정답**: `"000"`처럼 모든 문자가 `'0'`인 문자열(또는 빈 문자열 `""`)에서 **`StringIndexOutOfBoundsException`**이 발생한다.
- **해설**: `&&`는 왼쪽부터 평가하므로 `i == str.length()`일 때 `str.charAt(i)`가 먼저 호출되어 범위를 초과한다. 반드시 경계 조건 `i < str.length()`를 왼쪽에 두어야 단락 평가로 보호된다.

</details>

<details>
<summary><strong>Q2.</strong> <code>ArrayList</code>에서 <code>Arrays.asList("A", "B", "C")</code>가 반환한 리스트에 <code>.add("D")</code>를 호출하면 어떻게 되며, 해결 방법은 무엇인가?</summary>

- **정답**: **`UnsupportedOperationException`** 런타임 예외가 발생한다. 해결 방법은 `new ArrayList<>(Arrays.asList("A", "B", "C"))`로 가변 `ArrayList` 인스턴스를 새로 생성하는 것이다.
- **해설**: `Arrays.asList()`는 원본 고정 크기 배열을 감싼 고정 길이 `List` 뷰(View)를 반환하므로 크기 변경 연산(`add`, `remove`)을 지원하지 않는다.

</details>

---

[🏠 프로그래밍응용](../README.md) · [◀ 5주차](../week05-contain-string/README.md) · **6주차: StringE & ArrayList** · [9주차 ▶](../week09-classes/README.md)
