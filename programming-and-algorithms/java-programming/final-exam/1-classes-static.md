# 1. 클래스 · static · 인수 전달 · 내부 클래스 (7주차)

[🏠 기말 대비 목록](README.md) · 다음: [2. 생성자 · 열거형 ▶](2-constructors-enum.md)

---

**출제 안내**: 7강 퀴즈 9문항은 서술 · 오류 찾기 · 빈칸 · 코드 작성 · 실행 결과가 골고루 나왔다. 그중 **7번(static 필드 출력)은 수업에서 "기말고사 출제 유력"이라고 했다.**

> 📝 **꼭 풀 것**: 문제 1(★ 퀴즈 7번), 문제 2(static 카운터), 문제 3(퀴즈 8번 static 메소드 오류), 문제 4(퀴즈 3번 Audio 오류). 서술형은 문제 5의 표를 외워 두면 된다.

## 먼저 외울 것

| 구분 | static (클래스 변수 · 정적 메소드) | 일반 (인스턴스 변수 · 메소드) |
|---|---|---|
| 개수 | 클래스당 **하나** (모든 객체가 공유) | 객체마다 따로 |
| 생성 시점 | 클래스가 로드될 때 한 번 | `new`로 객체를 만들 때마다 |
| 접근 | `클래스명.이름` (객체 없이도 됨) | `객체.이름` |
| 비유 | **공동 통장** — 누가 입금해도 잔액은 하나 | **개인 지갑** — 객체마다 하나씩 |

![정적 필드는 모든 객체가 공유한다](../week07-classes/1-lecture/images/static-field.svg)

| 메소드 안에서 | 일반 필드 | 일반 메소드 | static 필드 | static 메소드 | `this` |
|---|:-:|:-:|:-:|:-:|:-:|
| **static 메소드** | ❌ | ❌ | ✅ | ✅ | ❌ |
| 일반 메소드 | ✅ | ✅ | ✅ | ✅ | ✅ |

- static 메소드가 일반 멤버를 못 쓰는 이유: static 메소드는 객체 없이 호출되므로 **"어느 객체의" `x`인지 정할 수 없다**(`this`가 없다).
- **필드**는 기본값(0, `false`, `null`)으로 자동 초기화, **지역 변수**는 초기화하지 않으면 컴파일 오류
- **오버로딩**: 이름이 같고 매개변수의 개수 · 타입 · 순서 중 하나가 달라야 한다. **반환형만 다르면 오류**, 매개변수 이름 · 접근자는 상관없다.
- **인수 전달**: 자바는 항상 값을 복사한다. 기본형은 값이, 배열 · 객체는 **참조 값**이 복사된다. 그래서 객체의 **내용**을 바꾸면 보이고, 매개변수에 **새 객체를 대입**하면 안 보인다.
- **내부 클래스**: `Outer.Inner in = outer.new Inner();` (바깥 객체가 먼저 있어야 한다). 내부 클래스는 바깥의 `private` 필드도 바로 쓴다.
- 한 `.java` 파일에 `public class`는 **하나**, 그 이름은 파일명과 같아야 한다.

> ⚡ **static 출력 문제 푸는 법**: 표를 그리고 **일반 필드는 객체마다 칸을 따로**, **static 필드는 칸을 하나만** 만든다. `객체.z`라고 써 있어도 static이면 그 하나뿐인 칸을 고친다.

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

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

```text
4, 5, 6
8, 8, 8
9
```

**① 핵심 개념**

- `x`(일반 필드) = **개인 지갑**: `ob1`, `ob2`, `ob3`가 각자 하나씩 가진다.
- `z`(static 필드) = **공동 통장**: 객체가 몇 개든 메모리에 하나만 있다. `ob1.z`, `ob2.z`, `A.z`는 모두 **같은 칸**을 가리키는 다른 이름일 뿐이다.

**② 한 줄씩 따라가기**

| 실행 문장 | ob1.x | ob2.x | ob3.x | 공동 z |
|---|:-:|:-:|:-:|:-:|
| 객체 3개 생성 (기본값) | 0 | 0 | 0 | 0 |
| `ob1.x = 3; ob2.x = 4; ob3.x = 5;` | 3 | 4 | 5 | 0 |
| `ob1.x++; ob2.x++; ob3.x++;` | **4** | **5** | **6** | 0 |
| ▶ 첫 번째 `println` | | | | → `4, 5, 6` |
| `ob1.z = 3;` | 4 | 5 | 6 | 3 |
| `ob2.z = 4;` (같은 칸에 덮어씀) | 4 | 5 | 6 | 4 |
| `ob3.z = 5;` (같은 칸에 덮어씀) | 4 | 5 | 6 | 5 |
| `ob1.z++;` | 4 | 5 | 6 | 6 |
| `ob2.z++;` | 4 | 5 | 6 | 7 |
| `ob3.z++;` | 4 | 5 | 6 | **8** |
| ▶ 두 번째 `println` (셋 다 같은 칸) | | | | → `8, 8, 8` |
| `A.z++;` (클래스명으로 접근) | 4 | 5 | 6 | **9** |
| ▶ 세 번째 `println` | | | | → `9` |

```text
ob1 ──▶ [ x: 3 → 4 ]
ob2 ──▶ [ x: 4 → 5 ]          A.z (하나뿐) : 3 → 4 → 5 → 6 → 7 → 8 → 9
ob3 ──▶ [ x: 5 → 6 ]                         대입  대입  대입  ++  ++  ++  A.z++
```

**③ 함정**

- ⚠ `ob1.z = 3; ob2.z = 4; ob3.z = 5;`를 보고 "각자 3, 4, 5"라고 생각하면 `4, 5, 6`이라고 틀린다. 대입 세 번은 **같은 칸을 세 번 덮어쓴 것**이라 마지막 5만 남는다.
- ⚠ `A ob1, ob2, ob3 = new A();`라고 쓰면 `ob3`만 초기화되어 `ob1`을 쓰는 줄에서 컴파일 오류이다.
- `ob1.z`처럼 객체로 static 필드에 접근하는 것은 문법상 허용되지만(경고), 정석은 `A.z`이다.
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

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**: `11 1 1 13`

**① 핵심 개념**

- `int x` = 개인 지갑, `static int z` = 공동 통장. 둘 다 처음에는 기본값 **0**이다.
- 생성자 `B() { x++; z++; }`는 `new B()`를 할 때마다 **자동으로** 실행된다. 즉, 객체가 하나 생길 때마다 자기 지갑 `x`에 1, 공동 통장 `z`에 1을 넣는다. 결과적으로 `z`는 **지금까지 만든 객체 수**를 센다(카운터).

**② 한 줄씩 따라가기**

| 실행 문장 | 변화 내용 | p.x | q.x | r.x | 공동 z |
|---|---|:-:|:-:|:-:|:-:|
| `new B()` → `p` | `p.x` 0→1, `z` 0→1 | **1** | - | - | **1** |
| `new B()` → `q` | `q.x` 0→1, `z` 1→2 | 1 | **1** | - | **2** |
| `p.x += 10;` | `p`의 개인 지갑에만 10 추가 | **11** | 1 | - | 2 |
| `q.z += 10;` | `q.z`라고 썼지만 **공동 통장**에 10 추가 | 11 | 1 | - | **12** |
| `new B()` → `r` | `r.x` 0→1, `z` 12→13 | 11 | 1 | **1** | **13** |

**③ 최종 결과**

마지막 `println`은 표의 맨 아랫줄을 그대로 출력한다: `p.x` = 11, `q.x` = 1, `r.x` = 1, `B.z` = 13 → **`11 1 1 13`**

- ⚠ `q.z += 10`을 "`q`만의 값"으로 착각하지 않는다. `z`는 static이므로 `p.z`, `q.z`, `r.z`, `B.z` 모두 같은 값(13)이다.
- ⚠ `r`은 `q.z += 10` **뒤에** 만들어졌으므로 `z`는 12에서 13이 된다(생성 시점 순서를 지킨다).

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

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

| 줄 | 오류 | 고치기 |
|---|---|---|
| `f1()`의 `f2()` 호출 | static 메소드에서 **일반 메소드** 호출 | `public static int f2()` |
| `f3()`의 `x + y` | static 메소드에서 **일반 필드** 사용 | `private static int x, y;` |
| `main`의 `x = 3; y = 5;` | static 메소드에서 일반 필드에 대입 | (위와 같이 static으로) |

**① 핵심 개념** — 판별 순서

1. 메소드에 `static`이 붙었는지 본다.
2. static 메소드라면, 그 안에서 쓰는 **필드 · 메소드가 모두 static인지** 하나씩 확인한다.
3. 일반 메소드라면 무엇이든 쓸 수 있으므로 오류가 아니다.

**② 메소드별 점검**

| 메소드 | static? | 안에서 쓰는 것 | 판정 |
|---|:-:|---|:-:|
| `f1()` | O | `f2()` (일반 메소드) | ❌ |
| `f2()` | X | `z` (static 필드) | ✅ |
| `f3()` | O | `x`, `y` (일반 필드) | ❌ |
| `f4()` | X | `z` (static 필드) | ✅ |
| `main()` | O | `x`, `y` (일반 필드), `z`, `f1()` | ❌ (`x`, `y`) |

**③ 고친 뒤 실행 결과**: `결과 : 0`

- `main`: `z = 0` → `f1()` → `f2()`가 `return z++` 실행. **후위** `++`라 현재 값 0을 먼저 돌려주고 `z`는 1이 된다 → `r = 0`

**④ 함정**

- ⚠ "f2()가 static 필드 z를 써서 오류"가 아니다. 일반 메소드는 static 필드를 쓸 수 있다. 문제는 **static인 f1()이 객체 없이 일반 메소드 f2()를 부르는 것**이다.
- `f4()`는 일반 메소드라 static 필드 `z`를 써도 된다. **그대로 둔다.**
- 다른 해법: static으로 바꾸는 대신 `new Test().f2()`처럼 **객체를 만들어** 호출해도 된다.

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

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

1. `Audio bose;` — 객체를 만들지 않았다(초기화되지 않은 지역 변수). → `Audio bose = new Audio();`
2. `bose.volume = 50;` — `private` 필드에 직접 접근 → `bose.setVolume(50);`
3. `Audio.getVolume()` — 일반 메소드를 클래스명으로 호출 → `bose.getVolume()`
4. 메소드 뒤 `;`와 클래스 끝 `};` — 문법 오류는 아니지만 쓰지 않는다.

**① 줄별 분석**

| 줄 | 무엇이 문제인가 | 규칙 |
|---|---|---|
| `Audio bose;` | 참조 변수만 선언했고 객체가 없다. 지역 변수라 자동 초기화도 안 된다. | 지역 변수는 쓰기 전에 반드시 초기화 |
| `bose.volume = 50;` | `volume`은 `private`이다. | 캡슐화: 값은 setter로 넣는다 |
| `Audio.getVolume()` | `getVolume()`은 static이 아니다. 클래스명으로 부르면 "어느 오디오의 볼륨인지" 알 수 없다. | 일반 메소드는 `객체.메소드()` |
| `{...};` `};` | 빈 문장 `;`일 뿐이다. | 자바는 클래스 끝에 `;`가 필요 없다(C++ 습관) |

**② 고친 코드**

```java
class Audio {
    private int volume;
    public void setVolume(int level) { volume = level; }
    public int getVolume() { return volume; }
    public static void main(String[] args) {
        Audio bose = new Audio();
        bose.setVolume(50);
        int vol = bose.getVolume();     // 50
    }
}
```

- ⚠ 엄밀히는 이 `main`이 `Audio` **안**에 있어서 2번은 컴파일된다(`private`은 클래스 단위로 막는다). 실제 컴파일 오류는 1, 3번이다. 답안에는 setter를 쓰라고 함께 적는다.

</details>

## 문제 5. 서술형 모음 (퀴즈 1 · 2 · 6번)

> ❶ 클래스와 객체의 차이 ❷ 필드와 지역 변수의 차이 ❸ 메소드의 결과를 돌려주는 방법 ❹ getter / setter를 쓰는 이유 ❺ static 필드와 일반 필드의 차이 ❻ 정적 메소드와 일반 메소드의 차이를 쓰시오.

<details><summary><b>정답 보기</b></summary>

| | 답 |
|---|---|
| ❶ | 클래스는 객체를 만들기 위한 **설계도**, 객체는 클래스로 `new` 해서 만든 **실체(인스턴스)**. 클래스 하나로 객체를 여러 개 만든다. (붕어빵 틀과 붕어빵) |
| ❷ | 필드는 클래스 안 · 메소드 밖에 선언, 객체와 함께 힙에 생기고 **기본값으로 자동 초기화**, 접근자 사용 가능. 지역 변수는 메소드 · 블록 안에 선언, 블록을 벗어나면 사라지고 **자동 초기화되지 않으며**, 접근자를 못 쓴다. |
| ❸ | `return 값;` — 반환형이 `void`가 아니면 그 타입의 값을 반드시 돌려준다. `void`는 `return;`으로 중간에 끝낼 수 있다. |
| ❹ | **캡슐화 · 정보 은닉**. ① setter에서 잘못된 값(음수 나이 등)을 막는다(유효성 검사) ② getter만 두면 읽기 전용이 된다(접근 제어) ③ 내부 구조가 바뀌어도 사용하는 쪽 코드를 고치지 않는다(유지보수). |
| ❺ | static 필드는 클래스당 하나만 생겨 **모든 객체가 공유**하고 `클래스명.필드`로 객체 없이 쓴다. 일반 필드는 **객체마다 따로** 생기고 객체가 있어야 쓴다. |
| ❻ | 정적 메소드는 객체 없이 `클래스명.메소드()`로 부르고 **static 멤버만** 쓴다(`this` 없음). 일반 메소드는 객체로 부르고 모든 멤버를 쓴다. |

**❹ 답안 예시 (setter의 유효성 검사)**

```java
public void setAge(int age) {
    if (age < 0) return;      // 잘못된 값은 거부
    this.age = age;
}
```

- 필드가 `public`이면 `p.age = -5;`를 막을 방법이 없다. `private` + setter로 바꾸면 모든 대입이 검사를 거친다.

**❷ 비교 표**

| | 필드 | 지역 변수 |
|---|---|---|
| 선언 위치 | 클래스 안, 메소드 밖 | 메소드 · 블록 안 |
| 수명 | 객체가 살아 있는 동안 | 블록이 끝나면 사라짐 |
| 초기화 | 기본값 자동 | **직접 해야 함** |
| 접근자 | 사용 가능 | 사용 불가 |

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

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ `public void print() { System.out.println(hour + "시 " + minute + "분"); }`

**빈칸을 추론하는 순서**

| 단서 | 결론 |
|---|---|
| `t.print()` — 객체로 호출한다 | static이 **아닌** 일반 메소드 |
| 호출문에 인자가 없다 | 매개변수 없음 `print()` |
| 반환값을 받지 않는다 | 반환형 `void` |
| 출력이 `11시 35분` | `hour + "시 " + minute + "분"` (`시` 뒤 공백 주의) |

- 메소드 안의 `hour`는 `this.hour`, 즉 호출한 객체 `t`의 필드(11)이다.

❷

```java
public class PointTest { public static void main(String[] args) { ... } }   // 파일명과 같은 클래스만 public
class Point { ... }                                                          // public을 뺀다
```

- 한 파일에 `public class`는 **하나**이고, 그 이름이 파일명과 같아야 한다. 둘 다 `public`으로 하려면 `Point.java`, `PointTest.java` 두 파일로 나눈다.
- 컴파일하면 클래스마다 `.class` 파일이 따로 생긴다(`PointTest.class`, `Point.class`).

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

<details><summary><b>정답 · 풀이 보기</b></summary>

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

**작성 순서**

1. `class B { ... }` 전체를 `A`의 중괄호 **안**으로 옮긴다.
2. `B`에 `print()`를 추가하고 `num`을 그대로 쓴다. 내부 클래스 객체는 자신을 만든 바깥 객체(`A.this`)를 기억하므로 `A.this.num`이 된다.
3. `main`(바깥)에서는 **바깥 객체를 먼저** 만들고 `outer.new B()`로 내부 객체를 만든다. 타입은 `A.B`

| 위치 | 내부 클래스 객체 만들기 |
|---|---|
| `A`의 일반 메소드 안 | `new B()` (`this.new B()`가 생략됨) |
| `A` 밖 (`main` 등) | `A.B inner = outer.new B();` |

- 컴파일하면 `A$B.class`가 만들어진다.
- ⚠ `new A.B()`는 오류이다(바깥 객체가 없다). 이 형태는 `static class B`(정적 중첩 클래스)일 때만 쓴다.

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

<details><summary><b>정답 · 풀이 보기</b></summary>

**정답**

```text
(1,2) (3,4)
(2,1)
1 100
```

**① 핵심 개념** — 리모컨 비유

참조 변수는 객체를 가리키는 **리모컨**이다. 메소드에 넘기면 리모컨이 **하나 더 복제**된다.

- 복제 리모컨으로 TV 채널을 바꾸면(= 객체 **내용** 변경) 원래 리모컨으로 봐도 바뀌어 있다. → 보인다
- 복제 리모컨을 다른 TV에 다시 맞추거나 버리면(= 매개변수에 **대입**) 원래 리모컨은 그대로이다. → 안 보인다

**② 호출별 따라가기**

| 호출 | 메소드 안에서 한 일 | 종류 | 호출한 쪽 결과 |
|---|---|---|---|
| `swapP(m, n)` | 복사본 `a`, `b`가 가리키는 대상을 서로 바꿈 | 대입 | `m` = (1,2), `n` = (3,4) **그대로** |
| `swapXY(m)` | `p.x`, `p.y` 값을 서로 바꿈 | 내용 변경 | `m` = **(2,1)** |
| `setNull(m)` | 복사본 `p`를 `null`로 | 대입 | `m`은 여전히 (2,1) |
| `change(k, arr)` | `n = 100` | 기본형 값 복사 | `k` = 1 **그대로** |
| | `arr[0] = 100` | 배열 내용 변경 | `arr[0]` = **100** |

```text
swapP 호출 직후                        swapP 안에서 교환한 뒤
m ──▶ (1,2) ◀── a                      m ──▶ (1,2) ◀── b
n ──▶ (3,4) ◀── b                      n ──▶ (3,4) ◀── a      ← m, n은 손대지 않았다
```

- ⚠ 자바에는 C++의 참조 전달(`&`)이 없으므로 `swapP` 같은 방법으로 두 변수를 교환할 수 없다.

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

<details><summary><b>정답 · 풀이 보기</b></summary>

❶ **2, 4, 5**

**판별법**: 이름과 매개변수 **타입 목록**만 남기고 나머지(반환형, 매개변수 이름, 접근자)를 지운 뒤 같으면 오류이다.

| 번호 | 지우고 남은 시그니처 | 같은가? | 판정 |
|:-:|---|:-:|:-:|
| 1 | `add(int,int)` / `add(double,double)` | 다름 | 오버로딩 |
| 2 | `add(int,int)` / `add(int,int)` | **같음** | ❌ 반환형만 다름 |
| 3 | `f(int,String)` / `f(String,int)` | 다름(순서) | 오버로딩 |
| 4 | `f(int)` / `f(int)` | **같음** | ❌ 접근자 · 이름만 다름 |
| 5 | `h(int[])` / `h(int[])` | **같음** | ❌ `int...`는 내부적으로 `int[]` |

❷ `System.out.println(a + b);`와 `System.out.println(k);`

| 변수 | 선언 위치 | 유효 범위 | 사용 위치 | 판정 |
|---|---|---|---|:-:|
| `a` | 메소드 블록 | 메소드 끝까지 | 4번째 줄 | ✅ |
| `b` | `if { }` 블록 | `if` 블록 안 | `if` 밖 | ❌ |
| `k` | `for ( )` 초기식 | `for` 문 안 | `for` 밖 | ❌ |

- 지역 변수는 **선언된 중괄호 블록이 끝나면 사라진다**. 필요하면 블록 밖에서 미리 선언한다.

</details>

---

[🏠 기말 대비 목록](README.md) · 다음: [2. 생성자 · 열거형 ▶](2-constructors-enum.md)
