# 1. 클래스 · static · 인수 전달 · 내부 클래스 (7주차)

[🏠 기말 대비 목록](README.md) · 다음: [2. 생성자 · 열거형 ▶](2-constructors-enum.md)

---

**출제 안내**: 7강 퀴즈 9문항은 서술 · 오류 찾기 · 빈칸 · 코드 작성 · 실행 결과가 골고루 나왔다. 그중 **7번(static 필드 출력)은 수업에서 "기말고사 출제 유력"이라고 했다.**

> 📝 **꼭 풀 것**: 문제 1(★ 퀴즈 7번), 문제 3(퀴즈 8번 static 메소드 오류), 문제 4(퀴즈 3번 Audio 오류). 서술형은 문제 5의 표를 외워 두면 된다.

## 먼저 외울 것

| 구분 | static (클래스 변수 · 정적 메소드) | 일반 (인스턴스 변수 · 메소드) |
|---|---|---|
| 개수 | 클래스당 **하나** (모든 객체가 공유) | 객체마다 따로 |
| 생성 시점 | 클래스가 로드될 때 한 번 | `new`로 객체를 만들 때마다 |
| 접근 | `클래스명.이름` (객체 없이도 됨) | `객체.이름` |

![정적 필드는 모든 객체가 공유한다](../week07-classes/1-lecture/images/static-field.svg)

| 메소드 안에서 | 일반 필드 | 일반 메소드 | static 필드 | static 메소드 | `this` |
|---|:-:|:-:|:-:|:-:|:-:|
| **static 메소드** | ❌ | ❌ | ✅ | ✅ | ❌ |
| 일반 메소드 | ✅ | ✅ | ✅ | ✅ | ✅ |

- **필드**는 기본값(0, `false`, `null`)으로 자동 초기화, **지역 변수**는 초기화하지 않으면 컴파일 오류
- **오버로딩**: 이름이 같고 매개변수의 개수 · 타입 · 순서 중 하나가 달라야 한다. **반환형만 다르면 오류**, 매개변수 이름 · 접근자는 상관없다.
- **인수 전달**: 자바는 항상 값을 복사한다. 기본형은 값이, 배열 · 객체는 **참조 값**이 복사된다. 그래서 객체의 **내용**을 바꾸면 보이고, 매개변수에 **새 객체를 대입**하면 안 보인다.
- **내부 클래스**: `Outer.Inner in = outer.new Inner();` (바깥 객체가 먼저 있어야 한다). 내부 클래스는 바깥의 `private` 필드도 바로 쓴다.
- 한 `.java` 파일에 `public class`는 **하나**, 그 이름은 파일명과 같아야 한다.

## 문제 1. static 필드 출력 (★ 퀴즈 7번, 기말 출제 유력)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> class A { public int x; public static int z; }
>
> A ob1 = new A(), ob2 = new A(), ob3 = new A();
> ob1.x = 3;  ob2.x = 4;  ob3.x = 5;
> ob1.x++;    ob2.x++;    ob3.x++;
> System.out.println(ob1.x + ", " + ob2.x + ", " + ob3.x);
> ob1.z = 3;  ob2.z = 4;  ob3.z = 5;
> ob1.z++;    ob2.z++;    ob3.z++;
> System.out.println(ob1.z + ", " + ob2.z + ", " + ob3.z);
> A.z++;
> System.out.println(A.z);
> ```

<details><summary><b>정답 보기</b></summary>

```text
4, 5, 6
8, 8, 8
9
```

- `x`는 객체마다 따로 있다. 3, 4, 5가 각각 1씩 늘어 **4, 5, 6**
- `z`는 하나뿐이다. 마지막에 대입한 5가 남고, `++`가 세 번 일어나 6 → 7 → **8**. 세 객체 모두 같은 `z`를 보므로 **8, 8, 8**
- static이므로 클래스명으로도 접근한다. `A.z++` → **9**

```text
ob1 ──▶ [ x: 3 → 4 ]
ob2 ──▶ [ x: 4 → 5 ]          A.z (하나뿐) : 3 → 4 → 5 → 6 → 7 → 8 → 9
ob3 ──▶ [ x: 5 → 6 ]                         대입  대입  대입  ++  ++  ++  A.z++
```

- ⚠ `A ob1, ob2, ob3 = new A();`라고 쓰면 `ob3`만 초기화되어 `ob1`을 쓰는 줄에서 컴파일 오류이다.
- 자세한 풀이: [7주차 퀴즈 7번](../week07-classes/2-quiz/README.md#7-다음-코드의-출력-결과를-쓰시오---기말고사-출제-유력)

</details>

## 문제 2. static 카운터 (연습)

> 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> class B {
>     int x;
>     static int z;
>     B() { x++; z++; }
> }
>
> B p = new B(), q = new B();
> p.x += 10;
> q.z += 10;
> B r = new B();
> System.out.println(p.x + " " + q.x + " " + r.x + " " + B.z);
> ```

<details><summary><b>풀이 보기</b></summary>

`11 1 1 13`

- 객체를 만들 때마다 자기 `x`는 0 → 1, 공유하는 `z`는 1씩 늘어난다.
- `p.x += 10` → `p.x`만 11. `q.z += 10`은 **공유하는 z**를 바꾸므로 2 + 10 = 12
- `r`을 만들면 `r.x` = 1, `z` = 13

</details>

## 문제 3. static 메소드의 오류 (퀴즈 8번)

> 다음 코드의 오류를 모두 찾아 고치시오.
>
> ```java
> public class Test {
>     private int x, y;
>     private static int z;
>     public static void f1() {
>         int r = f2();
>         System.out.println("결과 : " + r);
>     }
>     public int f2() { return z++; }
>     public static int f3() { return x + y; }
>     public int f4() { return z--; }
>     public static void main(String[] args) {
>         x = 3; y = 5; z = 0;
>         f1();
>     }
> }
> ```

<details><summary><b>정답 보기</b></summary>

| 줄 | 오류 | 고치기 |
|---|---|---|
| `f1()`의 `f2()` 호출 | static 메소드에서 **일반 메소드** 호출 | `public static int f2()` |
| `f3()`의 `x + y` | static 메소드에서 **일반 필드** 사용 | `private static int x, y;` |
| `main`의 `x = 3; y = 5;` | static 메소드에서 일반 필드에 대입 | (위와 같이 static으로) |

- `f4()`는 일반 메소드라 static 필드 `z`를 써도 된다. **그대로 둔다.**
- 고친 뒤 실행 결과는 `결과 : 0` (`z++`는 후위라 0을 먼저 돌려준다)
- ⚠ "f2()가 static 필드 z를 써서 오류"가 아니다. 일반 메소드는 static 필드를 쓸 수 있다. 문제는 **static인 f1()이 객체 없이 일반 메소드 f2()를 부르는 것**이다.

</details>

## 문제 4. Audio 클래스의 오류 (퀴즈 3번)

> 다음 코드의 오류를 모두 찾으시오.
>
> ```java
> class Audio {
>     private int volume;
>     public void setVolume(int level) {volume = level;};
>     public int getVolume() {return volume;}
>     public static void main(String[] args) {
>         Audio bose;
>         bose.volume = 50;
>         int vol = Audio.getVolume();
>     }
> };
> ```

<details><summary><b>정답 보기</b></summary>

1. `Audio bose;` — 객체를 만들지 않았다(초기화되지 않은 지역 변수). → `Audio bose = new Audio();`
2. `bose.volume = 50;` — `private` 필드에 직접 접근 → `bose.setVolume(50);`
3. `Audio.getVolume()` — 일반 메소드를 클래스명으로 호출 → `bose.getVolume()`
4. 메소드 뒤 `;`와 클래스 끝 `};` — 문법 오류는 아니지만 쓰지 않는다.

- ⚠ 엄밀히는 이 `main`이 `Audio` **안**에 있어서 2번은 컴파일된다(`private`은 클래스 단위로 막는다). 실제 컴파일 오류는 1, 3번이다. 답안에는 setter를 쓰라고 함께 적는다.

</details>

## 문제 5. 서술형 모음 (퀴즈 1 · 2 · 6번)

> ❶ 클래스와 객체의 차이 ❷ 필드와 지역 변수의 차이 ❸ 메소드의 결과를 돌려주는 방법 ❹ getter / setter를 쓰는 이유 ❺ static 필드와 일반 필드의 차이 ❻ 정적 메소드와 일반 메소드의 차이를 쓰시오.

<details><summary><b>정답 보기</b></summary>

| | 답 |
|---|---|
| ❶ | 클래스는 객체를 만들기 위한 **설계도**, 객체는 클래스로 `new` 해서 만든 **실체(인스턴스)**. 클래스 하나로 객체를 여러 개 만든다. |
| ❷ | 필드는 클래스 안 · 메소드 밖에 선언, 객체와 함께 힙에 생기고 **기본값으로 자동 초기화**, 접근자 사용 가능. 지역 변수는 메소드 · 블록 안에 선언, 블록을 벗어나면 사라지고 **자동 초기화되지 않으며**, 접근자를 못 쓴다. |
| ❸ | `return 값;` — 반환형이 `void`가 아니면 그 타입의 값을 반드시 돌려준다. `void`는 `return;`으로 중간에 끝낼 수 있다. |
| ❹ | **캡슐화 · 정보 은닉**. ① setter에서 잘못된 값(음수 나이 등)을 막는다(유효성 검사) ② getter만 두면 읽기 전용이 된다(접근 제어) ③ 내부 구조가 바뀌어도 사용하는 쪽 코드를 고치지 않는다(유지보수). |
| ❺ | static 필드는 클래스당 하나만 생겨 **모든 객체가 공유**하고 `클래스명.필드`로 객체 없이 쓴다. 일반 필드는 **객체마다 따로** 생기고 객체가 있어야 쓴다. |
| ❻ | 정적 메소드는 객체 없이 `클래스명.메소드()`로 부르고 **static 멤버만** 쓴다(`this` 없음). 일반 메소드는 객체로 부르고 모든 멤버를 쓴다. |

</details>

## 문제 6. 빈칸 채우기 · public class (퀴즈 4 · 5번)

> ❶ 빈칸을 채우시오. 실행하면 `11시 35분`이 출력된다.
>
> ```java
> public class Time {
>     int hour, minute;
>     ______________________
>     public static void main(String[] args) {
>         Time t = new Time();
>         t.hour = 11;
>         t.minute = 35;
>         t.print();
>     }
> }
> ```
>
> ❷ `Point` 클래스의 `main`을 별도의 클래스 `PointTest`로 분리할 때, 한 파일 `PointTest.java`에 두 클래스를 함께 쓰는 방법을 쓰시오.

<details><summary><b>정답 보기</b></summary>

❶ `public void print() { System.out.println(hour + "시 " + minute + "분"); }`

- `t.print()`로 부르므로 static이 아니다. `hour`는 `this.hour`(호출한 객체 `t`의 필드)이다.

❷

```java
public class PointTest { public static void main(String[] args) { ... } }   // 파일명과 같은 클래스만 public
class Point { ... }                                                          // public을 뺀다
```

- 한 파일에 `public class`는 **하나**이고, 그 이름이 파일명과 같아야 한다. 둘 다 `public`으로 하려면 `Point.java`, `PointTest.java` 두 파일로 나눈다.

</details>

## 문제 7. 내부 클래스로 바꾸기 (퀴즈 9번)

> 클래스 `B`를 클래스 `A`의 내부 클래스로 바꾸고, `main`에서 `B`의 객체를 만들어 `print()`를 호출하시오. `B`의 `print()`는 `A`의 `private` 필드 `num`(10)을 출력한다.
>
> ```java
> class A {
>     private int num = 10;
>     public int getNum() { return num; }
>     public void display_Inner() {
>         B ob = new B();
>         System.out.println("A class : " + ob.getX());
>     }
> }
> class B {
>     private int x = 5;
>     public int getX() { return x; }
> }
> ```

<details><summary><b>정답 보기</b></summary>

```java
class A {
    private int num = 10;
    public int getNum() { return num; }
    public void display_Inner() {
        B ob = new B();                          // A 안에서는 그냥 new B()
        System.out.println("A class : " + ob.getX());
    }
    public class B {                             // 내부 클래스
        private int x = 5;
        public int getX() { return x; }
        public void print() { System.out.println("B class : " + num); }   // 바깥의 private 필드를 바로 쓴다
    }
}

// main
A outer = new A();
outer.display_Inner();               // A class : 5
A.B inner = outer.new B();           // 바깥 객체로 만든다
inner.print();                       // B class : 10
```

- 타입은 `A.B`, 생성은 `outer.new B()`
- `B`가 `A` 안으로 들어가서 `new A()`나 `getNum()` 없이 `num`을 바로 쓴다.
- 컴파일하면 `A$B.class`가 만들어진다.

</details>

## 문제 8. 인수 전달 (연습)

> `Point`의 `toString()`은 `(x,y)`를 돌려준다. 다음 코드의 출력 결과를 쓰시오.
>
> ```java
> static void swapP(Point a, Point b) { Point t = a; a = b; b = t; }
> static void swapXY(Point p) { int t = p.x; p.x = p.y; p.y = t; }
> static void setNull(Point p) { p = null; }
> static void change(int n, int[] arr) { n = 100; arr[0] = 100; }
>
> Point m = new Point(1, 2), n = new Point(3, 4);
> swapP(m, n);
> System.out.println(m + " " + n);
> swapXY(m);
> setNull(m);
> System.out.println(m);
> int k = 1;
> int[] arr = {1, 2};
> change(k, arr);
> System.out.println(k + " " + arr[0]);
> ```

<details><summary><b>풀이 보기</b></summary>

```text
(1,2) (3,4)
(2,1)
1 100
```

- `swapP`, `setNull`은 **매개변수(복사본)가 가리키는 곳**만 바꾸므로 호출한 쪽은 그대로이다.
- `swapXY`는 같은 객체의 **내용**을 바꾸므로 보인다.
- 기본형 `k`는 값이 복사되어 그대로 1, 배열은 같은 배열을 바꾸므로 100

![기본형 인수와 배열 인수의 전달](../week07-classes/1-lecture/images/argument-passing.svg)

</details>

## 문제 9. 오버로딩과 유효 범위 (연습)

> ❶ 같은 클래스에 함께 둘 수 **없는** 메소드 쌍을 모두 고르시오.
>
> 1. `int add(int a, int b)` / `double add(double a, double b)`
> 2. `int add(int a, int b)` / `double add(int x, int y)`
> 3. `void f(int a, String s)` / `void f(String s, int a)`
> 4. `void f(int a)` / `private void f(int b)`
> 5. `void h(int... a)` / `void h(int[] a)`
>
> ❷ 다음 코드에서 컴파일 오류가 나는 줄을 쓰시오.
>
> ```java
> void m() {
>     int a = 1;
>     if (a > 0) { int b = 2; a = a + b; }
>     System.out.println(a + b);
>     for (int k = 0; k < 2; k++) { }
>     System.out.println(k);
> }
> ```

<details><summary><b>풀이 보기</b></summary>

❶ **2, 4, 5**

- 2: 매개변수 타입이 같고 **반환형만** 다르다.
- 4: 접근자와 매개변수 **이름만** 다르다.
- 5: 가변 인수 `int...`는 내부적으로 `int[]`라 같은 타입이다.
- 1은 타입이, 3은 순서가 달라 오버로딩이다.

❷ `System.out.println(a + b);`와 `System.out.println(k);` — `b`는 if 블록 안, `k`는 for 문 안에서만 유효하다.

</details>

---

[🏠 기말 대비 목록](README.md) · 다음: [2. 생성자 · 열거형 ▶](2-constructors-enum.md)
