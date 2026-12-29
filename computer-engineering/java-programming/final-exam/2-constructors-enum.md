# 2. 생성자 · 열거형 · DateTime (9주차)

[🏠 기말 대비 목록](README.md) · [◀ 1. 클래스 · static](1-classes-static.md) · 다음: [3. 상속 ▶](3-inheritance.md)

---

**출제 안내**: 9강 퀴즈는 **생성자 개념 · Cat 코드의 오류 4가지 · Dog 작성 · Cube 복사 생성자**였다. 오류 찾기와 코드 작성이 중심이다. 열거형과 DateTime은 퀴즈에 없었지만 강의 범위라 식의 값을 묻는 짧은 문제로 나올 수 있다.

> 📝 **꼭 풀 것**: 문제 2(★ Cat 오류 4가지), 문제 5(Cube 복사 생성자), 문제 6(`this(...)` 체이닝 출력)

## 먼저 외울 것

| 생성자 규칙 | 내용 |
|---|---|
| 이름 · 반환형 | 클래스 이름과 같고 **반환형이 없다**(`void`도 안 쓴다). `void Cat()`은 생성자가 아니라 **일반 메소드** |
| 기본 생성자 | 생성자를 **하나도** 안 만들면 컴파일러가 `Cat() { }`을 넣는다. **하나라도 만들면 안 넣는다** |
| `this(...)` | 같은 클래스의 다른 생성자 호출. 생성자의 **첫 줄**(수업 기준) |
| 오버로딩 | 매개변수의 개수 · 타입 · 순서가 달라야 한다. **반환형만 다르면 오류** |
| 복사 생성자 | `Cube(Cube c) { this.side = c.side; }` — 값을 복사한 **새 객체**. `c2 = c1`은 같은 객체 공유 |
| `final` 필드 | 선언할 때 또는 **모든 생성자**에서 한 번 초기화 |
| `static` 필드 | 선언할 때 또는 **정적 블록** `static { }`(클래스 로드 때 한 번) |
| 소멸자 | 자바는 가비지 컬렉터가 정리. `finalize()`는 호출 시점 · 여부가 보장되지 않아 deprecated |

![this(...)로 생성자 체이닝](../week09-constructors/1-lecture/images/this-chaining.svg)

- 초기화 순서: **정적 블록(클래스당 1회)** → 필드 기본값 → 필드 초기값 · 초기화 블록(선언 순서) → 생성자 몸체

> ⚡ **`this(...)` 체이닝 출력 문제 푸는 법**: 호출을 **화살표로 끝까지 따라간 뒤, 거꾸로 올라오며** 각 생성자의 몸체(출력)를 적는다. 스택처럼 "가장 나중에 불린 생성자가 가장 먼저 끝난다".

## 문제 1. 생성자 · 소멸자 · 오버로딩 개념 (퀴즈 0번)

> ❶ 생성자와 소멸자는 각각 언제 호출되는가? ❷ 메소드 중복 정의(오버로딩)의 규칙과 장점을 쓰시오.

<details><summary><b>정답 보기</b></summary>

❶ 생성자는 `new`로 **객체가 생성될 때** 한 번, 소멸자는 **객체가 소멸될 때** 호출된다. 자바에서는 소멸 시점을 **가비지 컬렉터**가 정하고, 이때 `finalize()`가 호출된다(deprecated).

| | 생성자 | 소멸자 (`finalize`) |
|---|---|---|
| 호출 시점 | `new` 실행 시 정확히 1회 | 가비지 컬렉터가 정리할 때 (시점 · 여부 보장 없음) |
| 하는 일 | 필드 초기화 | 자원 정리 |
| 프로그래머가 직접 호출 | `new`로 간접 호출 | 하지 않는다 |

❷

- 이름이 같고, 매개변수의 **개수 · 타입 · 순서 중 하나 이상**이 달라야 한다.
- **반환형만 다르면 오버로딩이 아니다**(`int sum(int, int)`와 `long sum(int, int)`는 컴파일 오류). 호출문 `sum(1, 2)`만 보고는 어느 쪽인지 정할 수 없기 때문이다.
- 장점: `System.out.println()`처럼 같은 기능을 하나의 이름으로 쓴다. `printlnInt()`, `printlnString()`처럼 이름을 따로 외울 필요가 없다.

</details>

## 문제 2. Cat 코드의 오류 4가지 (★ 퀴즈 1번)

> 다음 코드에 존재하는 모든 오류를 수정하라. (한 파일 `Main.java`)
>
> ```java
> public class Main {
>     public static void main(String[] args) {
>         Cat cat1 = new Cat();
>         Cat cat2 = new Cat("바둑이");
>         Cat cat3 = new Cat("거북이", 40);
>     }
> }
> public class Cat {
>     private static int MAX_WEIGHT;
>     int weight;
>     String name;
>     void Cat() {
>         MAX_WEIGHT = 100;
>         this("영순이", 50);
>     }
> }
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

| 번호 | 오류 | 수정 |
|:-:|---|---|
| ① | 한 파일에 `public class`가 둘 | `Cat`의 `public` 제거 |
| ② | 생성자에 반환형 `void` | `void` 제거 → `Cat()` |
| ③ | `this(...)`가 첫 줄이 아님 | `this("영순이", 50);`을 맨 위로 |
| ④ | `Cat(String)`, `Cat(String, int)`가 없음 | 두 생성자 추가 |

**① 오류를 찾는 점검 순서**

| 점검 항목 | 코드에서 확인 | 결과 |
|---|---|---|
| 파일 구조: `public class` 개수 | `Main`, `Cat` 둘 다 `public` | ① |
| 생성자 모양: 반환형이 없는가 | `void Cat()` | ② |
| `this(...)` 위치: 첫 줄인가 | 두 번째 줄 | ③ |
| `main`의 `new`와 생성자 목록 대조 | `new Cat()`, `new Cat("바둑이")`, `new Cat("거북이", 40)` ↔ 정의된 생성자 0개 | ④ |

**② 고친 코드**

```java
class Cat {
    private static int MAX_WEIGHT;
    int weight;
    String name;
    Cat() {
        this("영순이", 50);          // ③ 첫 줄
        MAX_WEIGHT = 100;
    }
    Cat(String name) { this.name = name; }                                  // ④
    Cat(String name, int weight) { this.name = name; this.weight = weight; } // ④
}
```

**③ 고친 뒤 각 객체의 상태**

| 호출 | 실행되는 생성자 | name | weight |
|---|---|---|:-:|
| `new Cat()` | `Cat()` → `this("영순이", 50)` | "영순이" | 50 |
| `new Cat("바둑이")` | `Cat(String)` | "바둑이" | 0 (기본값) |
| `new Cat("거북이", 40)` | `Cat(String, int)` | "거북이" | 40 |

**④ 함정**

- ⚠ `void Cat()`은 문법 오류가 아니라 이름이 클래스와 같은 **일반 메소드**이다. 그래서 실제 컴파일 오류는 그 안의 `this(...)`(생성자가 아닌 곳에서 호출)와 `new Cat("바둑이")`(그런 생성자가 없음)에서 난다.
- ⚠ 생성자를 직접 하나라도 만들면 기본 생성자가 사라지므로, `new Cat()`을 쓰려면 `Cat()`을 반드시 남겨 둔다.
- 💡 JDK 25는 `this(...)` 앞에 static 필드 대입 같은 문장을 허용한다. 시험은 **수업 기준 "첫 줄"**로 답한다.

</details>

## 문제 3. 생성자와 setter의 차이 (퀴즈 1번 추가 질문)

> 생성자로 초기화할 수 있는데 setter가 따로 필요한 이유를 쓰시오.

<details><summary><b>정답 보기</b></summary>

| | 생성자 | setter |
|---|---|---|
| 호출 시점 | 객체가 만들어질 때 **한 번** | 만들어진 **뒤 언제든** 여러 번 |
| 역할 | 초기 상태를 정한다 | 상태를 바꾼다(레벨 업, 몸무게 변화) |
| 바뀌면 안 되는 값 | 생성자로만 넣는다(`final` 필드) | setter를 만들지 않는다(읽기 전용) |

- 값이 바뀔 때마다 setter 안에서 **유효성 검사**를 할 수 있다(음수 금지).
- 바뀌면 안 되는 값(주민번호, 가입일)은 setter를 만들지 않고 생성자로만 넣는다.

**답안 예시**: 생성자는 객체 생성 시 한 번만 호출되어 초기값을 정하지만, 객체의 상태는 사용 중에 계속 바뀔 수 있다. setter는 생성 이후에도 값을 변경하게 해 주며, 그 과정에서 유효성 검사를 수행해 잘못된 값이 들어가는 것을 막는다.

</details>

## 문제 4. Dog 클래스 작성 (퀴즈 2번)

> - 이름(`name`): 전용 멤버, 품종(`breed`): 공용 멤버, 나이(`age`): 전용 멤버
> - 생성자 `Dog(String name, int age)`, `Dog(String name, String breed, int age)`. 주어지지 않은 데이터는 0으로 초기화한다.
> - `main`에서 `new Dog()`, `new Dog("별", 6)`, `new Dog("은비", "말티즈", 3)`을 만들고 setter로 값을 바꾼다.

<details><summary><b>정답 · 풀이 보기</b></summary>

```java
class Dog {
    private String name;
    public String breed;
    private int age;

    Dog() { this(null, null, 0); }                          // new Dog() 를 쓰려면 필요
    Dog(String name, int age) { this(name, null, age); }
    Dog(String name, String breed, int age) {               // 실제 초기화는 여기서만
        this.name = name;
        this.breed = breed;
        this.age = age;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
}

// main
Dog d1 = new Dog();
Dog d2 = new Dog("별", 6);
Dog d3 = new Dog("은비", "말티즈", 3);
d1.setName("초코"); d1.setAge(2);
```

**① 조건 → 코드 대응**

| 문제 조건 | 코드 |
|---|---|
| 전용 멤버 | `private` |
| 공용 멤버 | `public` |
| "주어지지 않은 데이터는 0" | `int` → 0, `String` → `null` |
| `new Dog()` 사용 | `Dog()` 직접 작성 |
| 같은 초기화 코드 반복 방지 | `this(...)`로 3인자 생성자 하나에 모은다 |

**② 생성 결과**

| 객체 | 호출 흐름 | name | breed | age |
|---|---|---|---|:-:|
| `d1` | `Dog()` → `Dog(null, null, 0)` | null | null | 0 |
| `d2` | `Dog("별", 6)` → `Dog("별", null, 6)` | "별" | null | 6 |
| `d3` | `Dog("은비", "말티즈", 3)` | "은비" | "말티즈" | 3 |

- ⚠ 문제의 C++ 습관을 고친다: `string` → **`String`**, `new Dog,` → **`new Dog()`**
- ⚠ 생성자를 하나라도 만들었으므로 `new Dog()`를 쓰려면 `Dog()`도 직접 만들어야 한다.

</details>

## 문제 5. Cube 복사 생성자 (퀴즈 3번)

> 한 변의 길이 `side`를 갖는 `Cube` 클래스를 일반 생성자와 **복사 생성자**로 작성하고, 부피를 돌려주는 `getVolume()`을 작성하시오. `main`은 다음과 같다.
>
> ```java
> Cube c1 = new Cube(20), c2 = new Cube(c1);
> System.out.println("c2의 한변의 길이 : " + c2.getSide());
> System.out.println("c2의 부      피 : " + c2.getVolume());
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

```java
class Cube {
    private int side;
    Cube(int side) { this.side = side; }
    Cube(Cube c) { this.side = c.side; }          // 복사 생성자 (this(c.side); 도 가능)
    int getSide() { return side; }
    int getVolume() { return side * side * side; }
}
```

```text
c2의 한변의 길이 : 20
c2의 부      피 : 8000
```

**① 복사 생성자 vs 참조 대입**

```text
c2 = new Cube(c1);  (복사 생성자)          c2 = c1;  (참조 대입)
c1 ──▶ [ side: 20 ]                       c1 ──▶ [ side: 20 ]
c2 ──▶ [ side: 20 ]  ← 별개의 새 객체      c2 ───┘              ← 같은 객체
```

| | `new Cube(c1)` | `c2 = c1` |
|---|---|---|
| 객체 수 | 2개 | 1개 |
| `c1.side`를 바꾸면 `c2`는? | 그대로 | 같이 바뀜 |

**② 실행 흐름**: `new Cube(20)` → `c1.side = 20` → `new Cube(c1)` → `c2.side = c1.side = 20` → `getVolume()` = 20 × 20 × 20 = **8000**

- 부피는 필드로 두지 않고 계산한다(`side`가 바뀌어도 어긋나지 않는다).
- `c.side`는 `private`이지만 **같은 클래스 안**이라 접근할 수 있다.
- ⚠ 부피는 side³ = 8000이다. side² = 400은 넓이이다.

</details>

## 문제 6. this(...) 체이닝과 static 블록 (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> class Box {
>     static int made;
>     final int id;
>     static { made = 100; }
>     Box()             { this(1, 1); System.out.print("B() "); }
>     Box(int s)        { this(s, s); System.out.print("B(s) "); }
>     Box(int w, int h) { id = ++made; System.out.print("B(w,h) "); }
> }
>
> new Box();
> System.out.println();
> new Box(3);
> System.out.println();
> System.out.println(Box.made);
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

```text
B(w,h) B()
B(w,h) B(s)
102
```

**① 핵심 개념**

- `this(...)`는 **"다른 생성자에 먼저 맡기고, 그게 끝나면 내 나머지를 한다"**는 뜻이다. 그래서 호출은 바깥 → 안쪽으로 들어가지만, 출력은 안쪽 → 바깥 순서로 나온다.
- `static { }` 블록은 클래스가 처음 쓰일 때 **딱 한 번** 실행된다. 객체를 몇 개 만들든 다시 실행되지 않는다.

**② 한 줄씩 따라가기**

| 단계 | 실행 내용 | made | 출력 |
|:-:|---|:-:|---|
| 0 | 클래스 로드 → `static { made = 100; }` | 100 | |
| 1 | `new Box()` → `Box()` 진입, 첫 줄 `this(1, 1)` | 100 | |
| 2 | `Box(1, 1)` 실행: `id = ++made` (전위: 먼저 증가) → id = 101 | **101** | `B(w,h) ` |
| 3 | `Box()`로 돌아와 나머지 실행 | 101 | `B() ` |
| 4 | `println()` | | 줄바꿈 |
| 5 | `new Box(3)` → `Box(int)` 진입, 첫 줄 `this(3, 3)` | 101 | |
| 6 | `Box(3, 3)` 실행: `id = ++made` → id = 102 | **102** | `B(w,h) ` |
| 7 | `Box(int)`로 돌아와 나머지 실행 | 102 | `B(s) ` |
| 8 | `println()` 후 `println(Box.made)` | 102 | `102` |

```text
new Box()  ──▶ Box() ──this(1,1)──▶ Box(w,h)  출력 "B(w,h)"
                 ◀──────────── 복귀 ──────────┘
               출력 "B()"
```

**③ 함정**

- ⚠ `B() B(w,h)`처럼 호출한 순서대로 쓰면 틀린다. **가장 안쪽 생성자의 출력이 먼저**이다.
- ⚠ 정적 블록을 객체마다 실행된다고 보면 `made`가 매번 100으로 돌아가 `101`이라고 틀린다.
- `final int id`는 모든 생성자 경로에서 `Box(int, int)`를 거치므로 정확히 한 번 초기화된다(컴파일 정상).

</details>

## 문제 7. 오류 찾기 모음 (연습)

> 각 코드가 컴파일 오류인 이유를 쓰시오.
>
> ```java
> // ❶
> class Cat { String name; Cat(String name) { this.name = name; } }
> Cat c = new Cat();
>
> // ❷
> class Dog { String name; void Dog(String n) { name = n; } }
> Dog d = new Dog("바둑");
>
> // ❸
> class Id { final int id; Id() { } Id(int id) { this.id = id; } }
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

| | 존재하는 생성자 | 호출 / 상황 | 오류 이유 | 고치기 |
|:-:|---|---|---|---|
| ❶ | `Cat(String)`만 | `new Cat()` | 생성자를 만들었으므로 **기본 생성자가 없다** | `Cat() { }` 추가 |
| ❷ | 기본 생성자 `Dog()`만 (`void Dog`는 메소드) | `new Dog("바둑")` | `Dog(String)` 생성자가 없다 | `void` 삭제 |
| ❸ | `Id()`, `Id(int)` | `Id()`가 `id`를 초기화 안 함 | `final` 필드는 **모든 생성자**에서 값을 넣어야 한다 | `Id() { id = 0; }` 또는 `Id() { this(0); }` |

- ❸의 오류 메시지: `variable id might not have been initialized`

</details>

## 문제 8. 초기화 순서 (연습)

> `new Init()`을 했을 때 `a`, `b`의 값을 쓰시오.
>
> ```java
> class Init {
>     int a = 1;
>     int b;
>     { b = a * 10; }
>     Init() { a = 5; }
> }
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `a = 5`, `b = 10`

| 단계 | 실행 내용 | a | b |
|:-:|---|:-:|:-:|
| 1 | 객체 생성, 기본값 | 0 | 0 |
| 2 | 필드 초기값 `a = 1` | 1 | 0 |
| 3 | 초기화 블록 `{ b = a * 10; }` (이때 a는 1) | 1 | **10** |
| 4 | 생성자 몸체 `a = 5` | **5** | 10 |

- ⚠ 생성자가 먼저라고 보면 `b = 50`으로 틀린다. 필드 초기값과 초기화 블록은 **생성자 몸체보다 먼저**, 선언된 순서대로 실행된다.

![객체 필드가 초기화되는 순서](../week09-constructors/1-lecture/images/init-order.svg)

</details>

## 문제 9. 열거형 (연습)

> 다음 열거형에 대해 각 식의 값을 쓰시오.
>
> ```java
> enum Size {
>     SMALL(100), MEDIUM(200), LARGE(300);
>     private final int ml;
>     Size(int ml) { this.ml = ml; }
>     int getMl() { return ml; }
> }
> ```
>
> `Size.MEDIUM.getMl()`, `Size.valueOf("LARGE").ordinal()`, `Size.SMALL.compareTo(Size.LARGE)`, `Size.values().length`, `Size.SMALL.name()`, `Size.valueOf("XL")`

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `200`, `2`, `-2`, `3`, `"SMALL"`, **`IllegalArgumentException`**

**① 상수 표를 먼저 그린다**

| 상수 | ordinal() | name() | ml |
|---|:-:|---|:-:|
| `SMALL` | 0 | "SMALL" | 100 |
| `MEDIUM` | 1 | "MEDIUM" | 200 |
| `LARGE` | 2 | "LARGE" | 300 |

**② 식마다 계산**

| 식 | 계산 | 값 |
|---|---|---|
| `Size.MEDIUM.getMl()` | `MEDIUM(200)`으로 만든 ml | `200` |
| `Size.valueOf("LARGE").ordinal()` | 문자열 → `LARGE` → 선언 순서 | `2` |
| `Size.SMALL.compareTo(Size.LARGE)` | ordinal 차 = 0 − 2 | `-2` |
| `Size.values().length` | 상수 배열 `[SMALL, MEDIUM, LARGE]` | `3` |
| `Size.SMALL.name()` | 선언한 이름 그대로 | `"SMALL"` |
| `Size.valueOf("XL")` | 그런 상수가 없음 | `IllegalArgumentException` |

- 열거형의 생성자는 `private`이라 밖에서 `new`로 만들 수 없다. 값은 나열한 상수뿐이다. 상수마다 생성자가 **한 번씩** 호출된다(`SMALL(100)` → `Size(100)`).
- `int` 상수 대신 열거형을 쓰면 정해진 값만 넣을 수 있어 **잘못된 값이 컴파일 오류**가 된다(유형 안전성).
- `switch`의 `case`에는 `Size.SMALL`이 아니라 `SMALL`만 쓴다.

![열거형 상수와 ordinal](../week09-constructors/1-lecture/images/enum-values.svg)

</details>

## 문제 10. DateTime (연습)

> `LocalDate d = LocalDate.of(2026, 12, 9);`일 때 각 식의 값을 쓰시오.
>
> `d.plusDays(30)`, `d.getDayOfWeek()`, `d.getMonth()`, `d.isLeapYear()`, `d.withDayOfMonth(1)`

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `2027-01-08`, `WEDNESDAY`, `DECEMBER`, `false`, `2026-12-01`

| 식 | 계산 | 값 |
|---|---|---|
| `d.plusDays(30)` | 12월은 31일까지 → 12/9 + 22일 = 12/31, 남은 8일 → 1/8 | `2027-01-08` |
| `d.getDayOfWeek()` | 요일 enum | `WEDNESDAY` |
| `d.getMonth()` | 월 enum (숫자는 `getMonthValue()` → 12) | `DECEMBER` |
| `d.isLeapYear()` | 2026은 4로 나누어떨어지지 않음 | `false` |
| `d.withDayOfMonth(1)` | 일(day)만 1로 바꾼 새 날짜 | `2026-12-01` |

- `java.time` 객체는 **바뀌지 않는다**(immutable). `plusDays()`는 새 객체를 돌려주고 `d`는 그대로이다. 그래서 `d.plusDays(30);`만 쓰고 결과를 받지 않으면 아무 변화도 없다.
- 객체는 `new`가 아니라 `now()`, `of()` 같은 팩토리 메소드로 만든다.
- 기계용 시간 `Instant`(1970-01-01T00:00:00Z부터의 초, 시간대 없음), 인류용 시간 `LocalDate` · `LocalDateTime` · `ZonedDateTime`

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 1. 클래스 · static](1-classes-static.md) · 다음: [3. 상속 ▶](3-inheritance.md)
