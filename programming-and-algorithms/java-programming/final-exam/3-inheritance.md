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

- 자식 생성자 첫 줄에 `super(...)`가 없으면 컴파일러가 **`super()`**를 넣는다. 그래서 **부모 → 자식** 순서로 생성된다.
- 부모에 매개변수 없는 생성자가 없으면 자식 생성자에서 `super(값)`을 직접 불러야 한다.
- 재정의된 부모 메소드는 `super.메소드()`로 부른다. `super.`를 빼면 자기 자신을 다시 불러 **무한 재귀**
- `final` 메소드는 재정의 불가, `final` 클래스는 상속 불가

![상속에서 생성자 호출 순서](../week10-inheritance/1-lecture/images/constructor-order.svg)

## 문제 1. 서술형 (퀴즈 1번)

> (1) 자식 클래스에서 재정의된 부모 클래스의 메소드를 호출하려면? (2) 오버로딩과 오버라이딩의 차이는? (3) 자식 클래스에 부모의 메소드와 **시그니처가 같은** 메소드가 있으면 재정의인가 중복 정의인가? (4) 메소드 재정의는 어떤 용도로 쓰는가? (5) package private 필드는 어떤 클래스에서 직접 접근할 수 있는가?

<details><summary><b>정답 보기</b></summary>

1. `super.메소드이름()`
2. 위 "먼저 외울 것"의 표. 오버로딩은 이름이 같고 **매개변수가 다른** 메소드를 여러 개 만드는 것, 오버라이딩은 부모의 메소드를 자식이 **같은 시그니처로 다시 작성**하는 것
3. **재정의**(시그니처 = 이름 + 매개변수 목록. 매개변수가 다르면 중복 정의)
4. 부모에게 물려받은 기능을 자식의 특성에 맞게 **바꾸거나 확장**한다(동물의 `소리()`를 강아지는 "멍멍"으로). 부모 타입 변수로 여러 자식을 다룰 때 실제 객체의 메소드가 실행되는 **다형성(동적 바인딩)**을 만든다.
5. **같은 클래스와 같은 패키지**의 클래스. 다른 패키지의 자식 클래스는 접근할 수 없다(그러려면 `protected`).

</details>

## 문제 2. O/X (★ 퀴즈 2번 (1)\~(4))

> (1) 자식 클래스의 생성자가 부모 클래스의 생성자를 명시적으로 호출하지 않으면 부모 클래스의 생성자는 호출되지 않는다.
> (2) 부모 클래스에서 자식 클래스의 `private` 필드도 직접 접근 가능하다.
> (3) 자식 클래스의 생성자가 먼저 호출이 된 후 부모 클래스의 생성자가 호출된다.
> (4) 소멸자는 자식 클래스의 소멸자가 먼저 호출이 되고, 나중에 부모 클래스의 소멸자가 호출된다.

<details><summary><b>정답 보기</b></summary>

| | 답 | 이유 |
|:-:|:-:|---|
| (1) | **X** | 컴파일러가 자식 생성자 첫 줄에 `super()`를 자동으로 넣는다. |
| (2) | **X** | `private`은 선언한 클래스 안에서만 접근한다. 부모는 자식에 무엇이 추가됐는지도 모른다. |
| (3) | **X** | **부모 → 자식** 순서. 부모 멤버가 먼저 준비되어야 자식이 쓸 수 있다. |
| (4) | **O** | 소멸은 생성의 역순(자식 → 부모). 자바에는 소멸자가 없어 **중복 정답**으로 처리되었다. C++ 기준으로 O라고 기억한다. |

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

<details><summary><b>풀이 보기</b></summary>

`P C P5 C5 `

- `C()`에는 `super(...)`가 없으므로 `super()`가 숨어 있다 → `P()` 먼저
- `C(5)`는 `super(5)`로 `P(int)`를 부른다.

</details>

## 문제 4. 부모에 기본 생성자가 없을 때 (연습)

> 부모 클래스 `P`에 `P(int x)`만 있을 때, `class C extends P { C() { } }`가 컴파일 오류인 이유와 고치는 방법을 쓰시오.

<details><summary><b>풀이 보기</b></summary>

`C()`의 첫 줄에 `super()`가 자동으로 들어가는데 `P()`가 없다(생성자를 하나 만들었으므로 기본 생성자도 없다).

- `C() { super(0); }`처럼 부모 생성자를 직접 부르거나
- `P`에 `P() { }`를 추가한다.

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

<details><summary><b>풀이 보기</b></summary>

❶ **2, 3** — 2는 접근 범위를 좁혔고(`public` → default), 3은 `final` 메소드이다. 4처럼 넓히는 것은 된다.

❷ 재정의할 의도를 컴파일러에 알려, 부모에 같은 시그니처가 없으면 **컴파일 오류**로 알려 준다. `tostring()`은 `Object`의 `toString()`과 이름이 달라 재정의가 아니므로 오류가 난다(붙이지 않으면 새 메소드가 조용히 추가된다).

</details>

## 문제 6. Human / Student 작성 (퀴즈 3번)

> (1) 필드 `String name; int age;`를 갖는 `Human` 클래스와 생성자 `Human(String name, int age)`, 각 필드의 getter / setter, 상태를 출력하는 `print()`를 작성하라.
> (2) `Human`을 상속하고 `String major;`를 추가한 `Student` 클래스를 작성하라. 생성자 `Student(String name, int age, String major)`는 **부모의 생성자를 호출**해 상속받은 필드를 초기화하고, `print()`는 **부모의 `print()`를 먼저 호출**한다.
> (3) `main`에서 `("순이", 10, "식품")`, `("철수", 20, "컴퓨터")`, `("바둑이", 21, "철학")` 객체를 만들고 `print()`를 호출하라.

<details><summary><b>정답 보기</b></summary>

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

<details><summary><b>풀이 보기</b></summary>

`A null D `

- 부모 생성자 안의 `speak()`도 실제 객체(`Dog`)의 것이 실행된다(동적 바인딩).
- 그런데 그 시점에는 아직 부모 생성자가 끝나지 않아 `Dog`의 필드 초기화(`sound = "멍"`)가 실행되기 **전**이다. 그래서 `null`

</details>

## 문제 8. super로 부모 결과 확장 (연습)

> 부모 `Employee`의 `String info()`가 `"이름: 홍길동"`을 돌려줄 때, 자식 `Manager`가 부모의 결과 뒤에 `", 부서: 개발"`을 덧붙여 돌려주도록 재정의하시오. 또 자식이 부모의 `private` 필드에 값을 넣는 방법 두 가지를 쓰시오.

<details><summary><b>풀이 보기</b></summary>

```java
class Manager extends Employee {
    String dept = "개발";
    @Override
    String info() {
        return super.info() + ", 부서: " + dept;
    }
}
```

- 부모의 `private` 필드: ① 부모가 제공하는 `public` · `protected` getter / setter를 쓰거나 ② 자식 생성자에서 `super(값)`으로 부모 생성자에 넘긴다.

</details>

---

[🏠 기말 대비 목록](README.md) · [◀ 2. 생성자 · 열거형](2-constructors-enum.md) · 다음: [4. 추상 클래스 · 인터페이스 · 바인딩 ▶](4-abstract-interface-binding.md)
