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

- 초기화 순서: 필드 기본값 → 필드 초기값 · 초기화 블록(선언 순서) → 생성자 몸체

## 문제 1. 생성자 · 소멸자 · 오버로딩 개념 (퀴즈 0번)

> ❶ 생성자와 소멸자는 각각 언제 호출되는가? ❷ 메소드 중복 정의(오버로딩)의 규칙과 장점을 쓰시오.

<details><summary><b>정답 보기</b></summary>

❶ 생성자는 `new`로 **객체가 생성될 때** 한 번, 소멸자는 **객체가 소멸될 때** 호출된다. 자바에서는 소멸 시점을 **가비지 컬렉터**가 정하고, 이때 `finalize()`가 호출된다(deprecated).

❷

- 이름이 같고, 매개변수의 **개수 · 타입 · 순서 중 하나 이상**이 달라야 한다.
- **반환형만 다르면 오버로딩이 아니다**(`int sum(int, int)`와 `long sum(int, int)`는 컴파일 오류).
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

<details><summary><b>정답 보기</b></summary>

| 번호 | 오류 | 수정 |
|:-:|---|---|
| ① | 한 파일에 `public class`가 둘 | `Cat`의 `public` 제거 |
| ② | 생성자에 반환형 `void` | `void` 제거 → `Cat()` |
| ③ | `this(...)`가 첫 줄이 아님 | `this("영순이", 50);`을 맨 위로 |
| ④ | `Cat(String)`, `Cat(String, int)`가 없음 | 두 생성자 추가 |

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

- ⚠ `void Cat()`은 문법 오류가 아니라 이름이 클래스와 같은 **일반 메소드**이다. 그래서 실제 컴파일 오류는 그 안의 `this(...)`(생성자가 아닌 곳에서 호출)와 `new Cat("바둑이")`(그런 생성자가 없음)에서 난다.
- 💡 JDK 25는 `this(...)` 앞에 static 필드 대입 같은 문장을 허용한다. 시험은 **수업 기준 "첫 줄"**로 답한다.

</details>

## 문제 3. 생성자와 setter의 차이 (퀴즈 1번 추가 질문)

> 생성자로 초기화할 수 있는데 setter가 따로 필요한 이유를 쓰시오.

<details><summary><b>정답 보기</b></summary>

- 생성자는 객체가 만들어질 때 **한 번** 초기 상태를 정하고, setter는 만들어진 **뒤에 언제든** 값을 바꾼다(레벨 업, 몸무게 변화 등).
- 값이 바뀔 때마다 setter 안에서 **유효성 검사**를 할 수 있다(음수 금지).
- 바뀌면 안 되는 값(주민번호, 가입일)은 setter를 만들지 않고 생성자로만 넣는다(읽기 전용, `final` 필드).

</details>

## 문제 4. Dog 클래스 작성 (퀴즈 2번)

> - 이름(`name`): 전용 멤버, 품종(`breed`): 공용 멤버, 나이(`age`): 전용 멤버
> - 생성자 `Dog(String name, int age)`, `Dog(String name, String breed, int age)`. 주어지지 않은 데이터는 0으로 초기화한다.
> - `main`에서 `new Dog()`, `new Dog("별", 6)`, `new Dog("은비", "말티즈", 3)`을 만들고 setter로 값을 바꾼다.

<details><summary><b>정답 보기</b></summary>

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
```

- 전용 = `private`, 공용 = `public`. "0으로 초기화"는 `int`는 0, `String`은 `null`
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

<details><summary><b>정답 보기</b></summary>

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

<details><summary><b>풀이 보기</b></summary>

```text
B(w,h) B()
B(w,h) B(s)
102
```

- `this(...)`로 부른 생성자가 **먼저 끝나야** 자기 몸체를 실행한다. 그래서 가장 안쪽 `B(w,h)`가 먼저 출력된다.
- 정적 블록은 클래스가 처음 쓰일 때 **한 번** 실행된다(100). 객체 두 개 → 102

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

<details><summary><b>풀이 보기</b></summary>

- ❶ 생성자 `Cat(String)`을 만들었으므로 **기본 생성자가 없다**. `new Cat()` 불가
- ❷ `void Dog(...)`는 일반 메소드이다. 생성자가 하나도 없어 기본 생성자 `Dog()`만 있으므로 `Dog(String)` 호출 불가
- ❸ `final` 필드 `id`를 `Id()`에서 초기화하지 않았다. `final` 필드는 **모든 생성자**에서 값을 넣어야 한다(`variable id might not have been initialized`).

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

<details><summary><b>풀이 보기</b></summary>

`a = 5`, `b = 10` — 필드 초기값(`a = 1`)과 초기화 블록(`b = 10`)이 **생성자보다 먼저** 실행된다.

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

<details><summary><b>풀이 보기</b></summary>

`200`, `2`, `-2`, `3`, `"SMALL"`, **`IllegalArgumentException`**

- `ordinal()`은 선언 순서(0부터), `compareTo`는 ordinal의 차이(0 − 2)
- 열거형의 생성자는 `private`이라 밖에서 `new`로 만들 수 없다. 값은 나열한 상수뿐이다.
- `int` 상수 대신 열거형을 쓰면 정해진 값만 넣을 수 있어 **잘못된 값이 컴파일 오류**가 된다(유형 안전성).
- `switch`의 `case`에는 `Size.SMALL`이 아니라 `SMALL`만 쓴다.

![열거형 상수와 ordinal](../week09-constructors/1-lecture/images/enum-values.svg)

</details>

## 문제 10. DateTime (연습)

> `LocalDate d = LocalDate.of(2026, 12, 9);`일 때 각 식의 값을 쓰시오.
>
> `d.plusDays(30)`, `d.getDayOfWeek()`, `d.getMonth()`, `d.isLeapYear()`, `d.withDayOfMonth(1)`

<details><summary><b>풀이 보기</b></summary>

`2027-01-08`, `WEDNESDAY`, `DECEMBER`, `false`, `2026-12-01`

- `java.time` 객체는 **바뀌지 않는다**(immutable). `plusDays()`는 새 객체를 돌려주고 `d`는 그대로이다.
- 객체는 `new`가 아니라 `now()`, `of()` 같은 팩토리 메소드로 만든다.
- 기계용 시간 `Instant`(1970-01-01T00:00:00Z부터의 초, 시간대 없음), 인류용 시간 `LocalDate` · `LocalDateTime` · `ZonedDateTime`

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 1. 클래스 · static](1-classes-static.md) · 다음: [3. 상속 ▶](3-inheritance.md)
