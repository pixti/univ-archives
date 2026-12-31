# Week 05: 문자열 탐색과 가공 6문항 (ContainString · GetChar · stringTimes · MissingChar · EndUp · EveryNth)

[🏠 프로그래밍응용](../README.md) · [◀ 4주차](../week04-percent-even/README.md) · **5주차: ContainString** · [6주차 ▶](../week06-string-e/README.md)

[◀ 4주차: percentEven · 부동소수점 · 비트 연산](../week04-percent-even/README.md) · 다음: [6주차: StringE · 문자열 심화 · ArrayList · Iterator ▶](../week06-string-e/README.md)

프로그래밍응용(GA1007) 5주차 정리이다. 5강 실습 교안(`5강 - ContainString.pdf`)에 수록된 **문자열 핵심 실습 6문항(1~6번)** 전체를 원리·인덱스 추적·경계값·시간 복잡도(`String` 불변성과 `StringBuilder` 성능 비교) 관점으로 완벽히 정리하였다.

![문자열 탐색(ContainString 슬라이딩 윈도우)과 substring 반열린 구간 begin..end-1](images/contain-string-sliding-window.svg)

---

## 1. 실습 1: `ContainString` — 특정 부분 문자열 포함 여부

- **문제**: 문자열 `str1` 안에 특정 문자열 `str2`가 포함되어 있는지 검사한다.
- **실행 예**: `"Java Problems and C++ Problems"`에 `"and"` 포함 → `true`.

```java
String str1 = "Java Problems and C++ Problems";
String str2 = "and";
System.out.println(str1.contains(str2)); // true (대소문자 구분: "AND" -> false)
```

### ★ 자료구조 관점: `contains()`의 내부 원리 — 슬라이딩 윈도우 탐색

- `String.contains(CharSequence s)`는 내부적으로 `indexOf(s.toString()) >= 0`을 호출한다.
- 본문 길이를 $N$, 패턴 길이를 $M$이라 할 때, 시작 인덱스 `i`를 `0`부터 **`N - M`**까지 한 칸씩 옮기며 $M$글자를 비교하는 **고지식한(Brute-Force) 슬라이딩 윈도우**로 직접 구현할 수 있다:
  - **최선**: 첫 위치에서 바로 일치하거나 첫 글자 불일치로 즉시 건너뜀 → $\Omega(N)$ / $\Omega(M)$.
  - **최악**: `"aaaaaa...ab"`에서 `"aaab"` 탐색처럼 매 위치마다 $M$글자 비교 → **$O(N \cdot M)$**, 추가 공간 **$O(1)$**. *(알고리즘 심화에서는 KMP · Boyer-Moore로 $O(N + M)$ 개선)*

---

## 2. 실습 2: `GetChar` — 특정 위치의 문자 추출 (`charAt`)

- **문제**: `"Hello Java World!"`에서 인덱스 `0`과 `11`의 문자를 추출해 출력한다 (`0: H`, `11: W`).

```java
String str = "Hello Java World!";
char index1 = str.charAt(0);  // 'H' (0-based 첫 번째 문자)
char index2 = str.charAt(11); // 'W' (12번째 문자)
```

- ⚠ **경계값 주의**: 인덱스는 `0`부터 `str.length() - 1`까지 유효하며, 음수나 `str.length()` 이상을 넘기면 **`StringIndexOutOfBoundsException`**이 발생한다. 시간 복잡도는 내부 문자 배열 직접 접근이므로 **$O(1)$**이다.

---

## 3. ★ 실습 3: `stringTimes` — 문자열 $n$번 반복과 `StringBuilder` 성능 비교

- **문제**: 문자열 `str`과 정수 `n`을 받아 `str`을 `n`번 반복한 문자열을 반환한다 (`sTimes("Hi", 3) → "HiHiHi"`, `sTimes("Hello", 2) → "HelloHello"`, `sTimes("My Java", 2) → "My JavaMy Java"`).

| 방식 | 코드 | 시간 복잡도 ($L=\text{len}(str)$) | 평가 |
|---|---|---|---|
| **① 기본 루프 `+` / `+=`** | `result += str;` | **$O(n^2 \cdot L)$** | ⚠ `String`은 **불변(Immutable)** 객체이므로 매 반복마다 새 배열을 할당·복사하여 $L + 2L + \dots + nL$ 비용 발생 |
| **② `StringBuilder` (권장)** | `sb.append(str);` | **$O(n \cdot L)$** | ✅ 가변 내부 버퍼에 이어 붙인 뒤 마지막에 1회만 `toString()` 변환 |
| **③ Java 11+ `repeat()`** | `return str.repeat(n);` | **$O(n \cdot L)$** | ✅ 내부적으로 최종 크기 배열을 한 번에 할당해 복사 (`Arrays.copyOf`/배가 복사) |

---

## 4. 실습 4: `MissingChar` — $n$번째 문자 제거 (`substring`)

- **문제**: 문자열 `str`에서 인덱스 `n`의 문자만 제거한 새 문자열을 반환한다 (`"kitten", 1 → "ktten"`, `"kitten", 0 → "itten"`, `"kitten", 4 → "kittn"`).

### ★ `substring` 오버로딩 2종과 반열린 구간 `[beginIndex, endIndex)`

- `str.substring(int beginIndex)`: `beginIndex`부터 **문자열 끝까지** 추출 (`"unhappy".substring(2)` → `"happy"`).
- `str.substring(int beginIndex, int endIndex)`: `beginIndex` **포함**, `endIndex` **미포함** (`"hamburger".substring(4, 8)` → `"urge"`, 추출 길이 = `endIndex - beginIndex`).

```java
public static String mChar(String str, int n) {
    String front = str.substring(0, n);     // [0, n): 인덱스 0 ~ n-1
    String back  = str.substring(n + 1);    // [n+1, len): str.substring(n + 1, str.length())와 동일
    return front + back;
}
```

- 예 (`"kitten"`, `n = 1`): `front = "k"`, `back = "tten"` → `"ktten"`.
- **복잡도**: `n`번째 1글자만 제외한 길이 $N-1$ 문자열 생성 → **시간 $O(N)$, 공간 $O(N)$**.

---

## 5. 실습 5: `EndUp` — 마지막 3글자 대문자 변환 (`toUpperCase`)

- **문제**: 문자열 `str`의 마지막 3글자만 대문자로 변환한다. 길이가 3 이하이면 전체를 대문자로 변환한다 (`"Hello" → "HeLLO"`, `"hi there" → "hi thERE"`, `"hi" → "HI"`).

```java
public static String eUp(String str) {
    // ⚠ 경계값 분기 필수: len < 3일 때 cut = len - 3이 음수가 되어 StringIndexOutOfBoundsException 방지!
    if (str.length() <= 3) {
        return str.toUpperCase();
    }
    int cut = str.length() - 3;
    String front = str.substring(0, cut);
    String upperBack = str.substring(cut).toUpperCase(); // 메소드 체이닝으로 한 줄 축약 가능
    return front + upperBack;
}
```

- `"Hello"` 추적: `len = 5` → `cut = 2` → `front = "He"` (`[0, 2)`) + `upperBack = "LLO"` (`"llo".toUpperCase()`) = `"HeLLO"`.

---

## 6. 실습 6: `EveryNth` — 매 $n$번째 문자 추출

- **문제**: 문자열 `str`과 정수 `n`을 받아 `str`에서 매 $n$번째 문자를 추출해 반환한다.

```java
public static String nth(String str, int n) {
    StringBuilder result = new StringBuilder();
    // 1-based 매 n번째 문자: 인덱스 (n - 1)부터 n씩 증가 (i += n)
    for (int i = n - 1; i < str.length(); i += n) {
        result.append(str.charAt(i));
    }
    return result.toString();
}
```

> ⚠ **교안 예시 오타 검증 포인트 (`5강 - ContainString.pdf` 7쪽)**:
> 교안 문제 텍스트에는 `everyNth("abcdefghi", 2) → "cfi"`, `everyNth("abcdefghijklm", 3) → "dhl"`로 적혀 있으나, 실제 인덱스 추적 결과는 다음과 같다(수업 실습 코드 주석에서도 이를 교정했다!):
> - `"Miracle"` (`0:M, 1:i, 2:r, 3:a, 4:c, 5:l, 6:e`): **`n = 2`** → 인덱스 `1, 3, 5` → **`"ial"`**
> - `"abcdefghi"`: `"cfi"`(인덱스 `2, 5, 8`)를 얻으려면 **`n = 3`**
> - `"abcdefghijklm"`: `"dhl"`(인덱스 `3, 7, 11`)을 얻으려면 **`n = 4`**
> - *(참고: 만약 0번 인덱스부터 시작하는 `for (int i = 0; i < str.length(); i += n)` 변형이라면 `"Miracle", 2`는 `"Mrce"`가 된다. 시험에서는 **0번부터 시작인지, `n-1`번부터 시작인지** 실행 예를 반드시 대조해야 한다!)*

- **복잡도**: $\lfloor N / n \rfloor$회 반복, `StringBuilder` 사용 시 **시간 $O(N / n) = O(N)$, 공간 $O(N / n)$**.

---

## 7. 실행 가능한 리팩터링 코드

6개 실습 전체(슬라이딩 윈도우 `containsManual` 직접 구현, `StringBuilder` 최적화, 경계값 검증 포함)는 [code/ContainString.java](code/ContainString.java)에서 확인할 수 있다.

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [6-1. 문자열 생성 · 비교 · 탐색 · 조작 (`contains`, `charAt`, `substring`, `toUpperCase`)](../../java-programming/week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md) · [6-3. StringBuilder와 불변성 성능 비교](../../java-programming/week06-strings/1-lecture/6-3-stringbuilder.md) · [3-1. if 조건문](../../java-programming/week03-conditionals/1-lecture/3-1-if-statement.md)
- **자료구조**: [1-3. 알고리즘의 성능 분석 ($O(N \cdot M)$ 탐색 · $O(N^2)$ vs $O(N)$ 누적 복사)](../../data-structures/week01-intro/1-3-algorithm-performance.md) · [과제 1: 상수화 · 경계값 검증 원칙](../../data-structures/assignments/hw1-basics/README.md)

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>"JavaProgramming".substring(4, 11)</code>의 반환값과 길이를 쓰시오.</summary>

- **정답**: `"Program"`, 길이 `7`
- **해설**: 인덱스 `4`('P')부터 인덱스 `11` 직전인 `10`('m')까지 추출한다. 길이는 항상 `endIndex - beginIndex = 11 - 4 = 7`이다.

</details>

<details>
<summary><strong>Q2.</strong> <code>stringTimes("a", 100000)</code>을 구현할 때 <code>result += str;</code> 방식이 <code>StringBuilder.append(str)</code>보다 훨씬 느린 이유를 시간 복잡도 관점에서 설명하시오.</summary>

- **정답**: `String`은 불변 객체이므로 `+=`를 쓸 때마다 기존 문자열 전체를 새 배열에 복사해 총 $1 + 2 + \dots + n = \Theta(n^2)$ 연산이 발생하지만, `StringBuilder`는 내부 가변 버퍼 끝에 이어 붙여 상각(Amortized) $\Theta(n)$에 완료되기 때문이다.

</details>

---

[🏠 프로그래밍응용](../README.md) · [◀ 4주차](../week04-percent-even/README.md) · **5주차: ContainString** · [6주차 ▶](../week06-string-e/README.md)
