# 3. 상속 · 생성자 호출 순서 · 재정의 (10주차 ①)

[🏠 기말 대비 목록](README.md) · [◀ 2. 생성자 · 열거형](2-constructors-enum.md) · 다음: [4. 추상 클래스 · 인터페이스 · 바인딩 ▶](4-abstract-interface-binding.md)

---

**출제 안내**: 10강 퀴즈는 **서술 5문항(super · 오버로딩 vs 오버라이딩 · package private) + O/X 9문항 + Human / Student 코드 작성 10문항**이었다. 이 문서는 상속 · 생성자 · 재정의 부분이고, O/X의 추상 클래스 · 인터페이스 문항은 [4번 문서](4-abstract-interface-binding.md)에 있다.

> 📝 **꼭 풀 것**: 문제 2(★ O/X), 문제 3(생성자 호출 순서 출력), 문제 6(Human / Student)

## 먼저 외울 것

| 구분 | 오버로딩 (중복 정의) | 오버라이딩 (재정의) |
|---|---|---|
| 관계 | 같은 클래스 (상속 관계도 가능) | **부모 - 자식** |
| 이름 | 같음 | 같음 |
| 매개변수 | **달라야** 함 | **같아야** 함 |
| 반환형 | 상관없음 | 같거나 하위 타입 |
| 접근자 | 상관없음 | 부모보다 **좁힐 수 없음** |
| 목적 | 같은 기능, 다양한 입력 | 부모 기능을 자식에 맞게 변경 (다형성) |

| 접근자 | 같은 클래스 | 같은 패키지 | 다른 패키지의 자식 | 전체 |
|---|:-:|:-:|:-:|:-:|
| `private` | O | X | X | X |
| (없음, package private) | O | O | X | X |
| `protected` | O | O | O | X |
| `public` | O | O | O | O |

- 넓은 순서: `public` > `protected` > (default) > `private` — 재정의할 때는 **같거나 왼쪽으로만** 바꿀 수 있다.
- 자식 생성자 첫 줄에 `super(...)`가 없으면 컴파일러가 **`super()`**를 넣는다. 그래서 **부모 → 자식** 순서로 생성된다.
- 부모에 매개변수 없는 생성자가 없으면 자식 생성자에서 `super(값)`을 직접 불러야 한다.
- 재정의된 부모 메소드는 `super.메소드()`로 부른다. `super.`를 빼면 자기 자신을 다시 불러 **무한 재귀**
- `final` 메소드는 재정의 불가, `final` 클래스는 상속 불가

> ⚡ **생성 순서 비유**: 집을 지을 때 **1층(부모)을 먼저 짓고 2층(자식)을 올린다**. 철거(소멸)는 그 반대로 2층부터.

![상속에서 생성자 호출 순서](../week10-inheritance/1-lecture/images/constructor-order.svg)

## 문제 1. 서술형 (퀴즈 1번)

> (1) 자식 클래스에서 재정의된 부모 클래스의 메소드를 호출하려면? (2) 오버로딩과 오버라이딩의 차이는? (3) 자식 클래스에 부모의 메소드와 **시그니처가 같은** 메소드가 있으면 재정의인가 중복 정의인가? (4) 메소드 재정의는 어떤 용도로 쓰는가? (5) package private 필드는 어떤 클래스에서 직접 접근할 수 있는가?

<details><summary><b>정답 보기</b></summary>

1. `super.메소드이름()`
2. 위 "먼저 외울 것"의 표. 오버로딩은 이름이 같고 **매개변수가 다른** 메소드를 여러 개 만드는 것, 오버라이딩은 부모의 메소드를 자식이 **같은 시그니처로 다시 작성**하는 것
3. **재정의**(시그니처 = 이름 + 매개변수 목록. 매개변수가 다르면 중복 정의)
4. 부모에게 물려받은 기능을 자식의 특성에 맞게 **바꾸거나 확장**한다(동물의 `소리()`를 강아지는 "멍멍"으로). 부모 타입 변수로 여러 자식을 다룰 때 실제 객체의 메소드가 실행되는 **다형성(동적 바인딩)**을 만든다.
5. **같은 클래스와 같은 패키지**의 클래스. 다른 패키지의 자식 클래스는 접근할 수 없다(그러려면 `protected`).

**(1) · (2) · (3) 예시 코드**

```java
class Animal {
    void sound() { System.out.println("..."); }
}
class Dog extends Animal {
    @Override void sound() {              // (3) 시그니처가 같다 → 재정의
        super.sound();                    // (1) 부모의 sound() → "..."
        System.out.println("멍멍");
    }
    void sound(int n) { }                 // 매개변수가 다르다 → 중복 정의(오버로딩)
}
```

</details>

## 문제 2. O/X (★ 퀴즈 2번 (1)\~(4))

> (1) 자식 클래스의 생성자가 부모 클래스의 생성자를 명시적으로 호출하지 않으면 부모 클래스의 생성자는 호출되지 않는다.
> (2) 부모 클래스에서 자식 클래스의 `private` 필드도 직접 접근 가능하다.
> (3) 자식 클래스의 생성자가 먼저 호출이 된 후 부모 클래스의 생성자가 호출된다.
> (4) 소멸자는 자식 클래스의 소멸자가 먼저 호출이 되고, 나중에 부모 클래스의 소멸자가 호출된다.

<details><summary><b>정답 · 풀이 보기</b></summary>

| | 답 | 이유 |
|:-:|:-:|---|
| (1) | **X** | 컴파일러가 자식 생성자 첫 줄에 `super()`를 자동으로 넣는다. |
| (2) | **X** | `private`은 선언한 클래스 안에서만 접근한다. 부모는 자식에 무엇이 추가됐는지도 모른다. |
| (3) | **X** | **부모 → 자식** 순서. 부모 멤버가 먼저 준비되어야 자식이 쓸 수 있다. |
| (4) | **O** | 소멸은 생성의 역순(자식 → 부모). 자바에는 소멸자가 없어 **중복 정답**으로 처리되었다. C++ 기준으로 O라고 기억한다. |

**(1)의 근거 — 컴파일러가 바꾸는 모습**

```java
class C extends P {
    C() { System.out.print("C"); }
}
// 컴파일러가 실제로 만드는 코드
class C extends P {
    C() { super(); System.out.print("C"); }   // 숨은 super()
}
```

**(3) · (4) 순서 정리**

```text
생성:  P() 몸체 ──▶ C() 몸체        (1층 → 2층)
소멸:  C 정리   ──▶ P 정리          (2층 → 1층)
```

- ⚠ (3)은 "자식 생성자가 **먼저 호출**"이라는 표현이 함정이다. 호출 자체는 `new C()`로 `C()`가 먼저 시작되지만, 첫 줄의 `super()` 때문에 **부모 생성자의 몸체가 먼저 실행 · 완료**된다. 시험 답은 X이다.
- 나머지 (5)\~(9)는 [4번 문서 문제 1](4-abstract-interface-binding.md#문제-1-ox--퀴즈-2번-59)에 있다.

</details>

## 문제 3. 생성자 호출 순서 (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> class P {
>     P()      { System.out.print("P "); }
>     P(int x) { System.out.print("P" + x + " "); }
> }
> class C extends P {
>     C()      { System.out.print("C "); }
>     C(int x) { super(x); System.out.print("C" + x + " "); }
> }
>
> new C();
> new C(5);
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `P C P5 C5 `

**① 숨은 `super()`를 먼저 써 넣는다**

```java
C()      { super();  System.out.print("C "); }      // 컴파일러가 super() 삽입
C(int x) { super(x); System.out.print("C" + x + " "); }
```

**② 한 줄씩 따라가기**

| 단계 | 실행 | 출력 누적 |
|:-:|---|---|
| 1 | `new C()` → `C()` 첫 줄 `super()` → `P()` 몸체 | `P ` |
| 2 | `C()` 나머지 몸체 | `P C ` |
| 3 | `new C(5)` → `C(5)` 첫 줄 `super(5)` → `P(int)` 몸체 | `P C P5 ` |
| 4 | `C(5)` 나머지 몸체 | `P C P5 C5 ` |

- ⚠ `new C(5)`에서 `P()`(매개변수 없는 것)가 불린다고 착각하지 않는다. `super(x)`를 **직접 썼으므로** `P(int)`만 불린다. 숨은 `super()`는 `super(...)`를 안 썼을 때만 들어간다.

</details>

## 문제 4. 부모에 기본 생성자가 없을 때 (연습)

> 부모 클래스 `P`에 `P(int x)`만 있을 때, `class C extends P { C() { } }`가 컴파일 오류인 이유와 고치는 방법을 쓰시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

**원인을 두 단계로 따라간다**

1. `P(int x)`를 직접 만들었으므로 컴파일러는 `P()`를 **만들어 주지 않는다**.
2. `C() { }`의 첫 줄에는 `super()`가 자동으로 들어간다 → 존재하지 않는 `P()`를 호출 → **컴파일 오류**

```java
class C extends P {
    C() { super(); }      // 컴파일러가 넣은 코드 — P()가 없다!
}
```

**고치는 방법**

- `C() { super(0); }`처럼 부모 생성자를 직접 부르거나
- `P`에 `P() { }`를 추가한다.

- ⚠ `class C extends P { }`처럼 `C`에 생성자를 아예 안 써도 같은 오류이다. 컴파일러가 넣는 기본 생성자 `C() { super(); }`도 `P()`를 찾기 때문이다.

</details>

## 문제 5. 재정의 규칙 (연습)

> ❶ 자식 클래스에서 재정의할 수 **없는** 것을 모두 고르시오.
>
> 1. `public void f()` → `public void f()`
> 2. `public void f()` → `void f()`
> 3. `final void g()` → `void g()`
> 4. `protected int h()` → `public int h()`
>
> ❷ `@Override`를 붙이는 이유를 쓰고, `public String tostring()`(소문자 s)에 붙이면 어떻게 되는지 쓰시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ **2, 3**

| 번호 | 부모 → 자식 | 접근 범위 변화 | 판정 |
|:-:|---|---|:-:|
| 1 | `public` → `public` | 같음 | ✅ |
| 2 | `public` → (default) | **좁힘** | ❌ |
| 3 | `final` 메소드 | — | ❌ 재정의 금지 |
| 4 | `protected` → `public` | 넓힘 | ✅ |

- 좁히면 안 되는 이유: 부모 타입 변수 `P p = new C();`로 `p.f()`를 부를 수 있어야 하는데, 자식이 `f()`를 숨겨 버리면 약속이 깨진다.

❷ 재정의할 의도를 컴파일러에 알려, 부모에 같은 시그니처가 없으면 **컴파일 오류**로 알려 준다. `tostring()`은 `Object`의 `toString()`과 이름이 달라 재정의가 아니므로 오류가 난다(붙이지 않으면 새 메소드가 조용히 추가되고, `println(obj)`는 여전히 `Object`의 `toString()`을 써서 `클래스명@해시코드`가 출력된다).

</details>

## 문제 6. Human / Student 작성 (퀴즈 3번)

> (1) 필드 `String name; int age;`를 갖는 `Human` 클래스와 생성자 `Human(String name, int age)`, 각 필드의 getter / setter, 상태를 출력하는 `print()`를 작성하라.
> (2) `Human`을 상속하고 `String major;`를 추가한 `Student` 클래스를 작성하라. 생성자 `Student(String name, int age, String major)`는 **부모의 생성자를 호출**해 상속받은 필드를 초기화하고, `print()`는 **부모의 `print()`를 먼저 호출**한다.
> (3) `main`에서 `("순이", 10, "식품")`, `("철수", 20, "컴퓨터")`, `("바둑이", 21, "철학")` 객체를 만들고 `print()`를 호출하라.

<details><summary><b>정답 · 풀이 보기</b></summary>

```java
class Human {
    String name;
    int age;

    Human(String name, int age) {
        this.name = name;
        this.age = age;
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public void print() {
        System.out.println("이름: " + name + ", 나이: " + age);
    }
}

class Student extends Human {
    String major;

    Student(String name, int age, String major) {
        super(name, age);              // 부모 생성자 호출 (첫 줄)
        this.major = major;
    }
    public String getMajor() { return major; }         // name, age 의 getter / setter 는 물려받았다
    public void setMajor(String major) { this.major = major; }

    @Override
    public void print() {
        super.print();                 // 부모의 print() 먼저
        System.out.println("전공: " + major);
    }
}

// main
Human[] arr = { new Student("순이", 10, "식품"),
                new Student("철수", 20, "컴퓨터"),
                new Student("바둑이", 21, "철학") };   // 업캐스팅
for (Human h : arr) h.print();                          // 동적 바인딩 → Student 의 print()
```

```text
이름: 순이, 나이: 10
전공: 식품
이름: 철수, 나이: 20
전공: 컴퓨터
이름: 바둑이, 나이: 21
전공: 철학
```

**① 조건 → 코드 대응**

| 문제 조건 | 코드 | 이유 |
|---|---|---|
| 부모의 생성자를 호출해 초기화 | `super(name, age);` 첫 줄 | `Human()`이 없어서 생략하면 오류 |
| 부모의 `print()`를 먼저 호출 | `super.print();` | 이름 · 나이 출력 코드를 다시 쓰지 않는다(재사용) |
| `major`만 추가 | 필드 1개 + getter / setter | `name`, `age` 관련은 상속받음 |

**② `new Student("순이", 10, "식품")` 따라가기**

| 단계 | 실행 | name | age | major |
|:-:|---|---|:-:|---|
| 1 | `Student(...)` 진입 → `super("순이", 10)` | | | |
| 2 | `Human` 생성자 몸체 | 순이 | 10 | null |
| 3 | `Student` 나머지: `this.major = "식품"` | 순이 | 10 | 식품 |
| 4 | `h.print()` → 실제 객체가 `Student` → `Student.print()` | | | |
| 5 | `super.print()` → `이름: 순이, 나이: 10` 출력 | | | |
| 6 | `전공: 식품` 출력 | | | |

**③ 함정**

- ⚠ `super.print()`에서 `super.`를 빼면 `Student`의 `print()`가 자기 자신을 다시 불러 **무한 재귀**(`StackOverflowError`)
- ⚠ `Human`에 `Human()`이 없으므로 `Student` 생성자에서 `super(name, age)`를 빼면 컴파일 오류
- getter 이름 규칙: `boolean` 필드는 `isStop()`처럼 `is`를 붙인다.

</details>

## 문제 7. 부모 생성자에서 재정의된 메소드 호출 (연습)

> `new Dog();`의 출력 결과를 쓰고 이유를 쓰시오.
>
> ```java
> class Animal {
>     Animal() { System.out.print("A "); speak(); }
>     void speak() { System.out.print("..."); }
> }
> class Dog extends Animal {
>     String sound = "멍";
>     Dog() { super(); System.out.print("D "); }
>     @Override void speak() { System.out.print(sound + " "); }
> }
> ```

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `A null D `

**한 줄씩 따라가기**

| 단계 | 실행 | `sound` 값 | 출력 누적 |
|:-:|---|:-:|---|
| 1 | `new Dog()` — 메모리 할당, 모든 필드 기본값 | `null` | |
| 2 | `Dog()` 첫 줄 `super()` → `Animal()` 몸체 | `null` | `A ` |
| 3 | `Animal()` 안의 `speak()` → 실제 객체가 `Dog`이므로 **`Dog.speak()`** (동적 바인딩) | `null` | `A null ` |
| 4 | `Animal()` 종료 → `Dog`의 필드 초기화 `sound = "멍"` | `"멍"` | |
| 5 | `Dog()` 나머지 몸체 | `"멍"` | `A null D ` |

- 핵심: **자식의 필드 초기화는 부모 생성자가 끝난 뒤**에 실행된다. 그 사이에 재정의된 메소드가 불리면 아직 기본값(`null`)이 보인다.
- ⚠ "부모 생성자 안이니까 `Animal.speak()`"라고 보면 `A ...D `로 틀린다. 어디서 부르든 **실제 객체의 메소드**가 실행된다.

</details>

## 문제 8. super로 부모 결과 확장 (연습)

> 부모 `Employee`의 `String info()`가 `"이름: 홍길동"`을 돌려줄 때, 자식 `Manager`가 부모의 결과 뒤에 `", 부서: 개발"`을 덧붙여 돌려주도록 재정의하시오. 또 자식이 부모의 `private` 필드에 값을 넣는 방법 두 가지를 쓰시오.

<details><summary><b>정답 · 풀이 보기</b></summary>

```java
class Manager extends Employee {
    String dept = "개발";
    @Override
    String info() {
        return super.info() + ", 부서: " + dept;
    }
}
```

- `new Manager().info()` → `super.info()`가 `"이름: 홍길동"`을 돌려주고 → 뒤에 붙여 `"이름: 홍길동, 부서: 개발"`
- 부모 코드를 복사하지 않고 **재사용 + 확장**하는 것이 `super.메소드()`의 용도이다.

**부모의 `private` 필드에 값을 넣는 방법**

| 방법 | 코드 예 |
|---|---|
| ① 부모의 `public` · `protected` setter 사용 | `setName("홍길동");` |
| ② 자식 생성자에서 부모 생성자에 넘김 | `Manager(String n) { super(n); }` |

- ⚠ `this.name = n;`처럼 직접 대입하면 `private`이라 컴파일 오류이다(상속은 되지만 **접근은 안 된다**).

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 2. 생성자 · 열거형](2-constructors-enum.md) · 다음: [4. 추상 클래스 · 인터페이스 · 바인딩 ▶](4-abstract-interface-binding.md)
