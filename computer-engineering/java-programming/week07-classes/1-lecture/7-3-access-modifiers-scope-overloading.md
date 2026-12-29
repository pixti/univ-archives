# 7-3. 클래스 3: 필드 접근자 · 변수의 유효 범위 · 메소드 중복정의

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-2. 클래스 2: this 키워드 · 정적 필드 · 정적 메소드](7-2-this-static-fields-static-methods.md) · 다음: [7-4. 클래스 4: 메소드 인수 전달 · 배열 인수 · 명령행 인수 ▶](7-4-argument-passing-command-line-arguments.md)

> 관련 코드: [`code/StudentScorePrivate.java`](code/StudentScorePrivate.java), [`code/MyRectangleTest.java`](code/MyRectangleTest.java), [`code/VariableScopeTest.java`](code/VariableScopeTest.java), [`code/MyIntegerTest.java`](code/MyIntegerTest.java), [`2-quiz/ClassQuiz.java`](../2-quiz/ClassQuiz.java) (2, 3, 4, 5번)

---

## 1. 필드 접근자

- 필드를 선언할 때 자료형 앞에 **아무것도 없으면**, 그 필드는 **같은 패키지 안에서 어디서든** 접근할 수 있다.
- 즉, 필드가 선언된 클래스뿐 아니라 **같은 패키지에 선언된 다른 클래스**에서도 접근할 수 있다.

```java
package bmkim.java; // 같은 패키지 , 두 클래스

public class FirstClass {
    int field1;
    public void method1() {… field1 = 3;}
    public void method2() {... System.out.println(field1); ... }
    public static void main(String[] args) {
        ...
    }
}

class SecondClass {
    ...
    public void method3() {
        FirstClass ob = new FirstClass();
        ...
        ob.field1 = 3; // 다른 클래스에서 직접 접근
        ...
    }
}
```

```java
package bmkim.test; // package bmkim.java와 다른 패키지
import bmkim.java.FirstClass;

public class ThirdClass {
    ...
    public void method4() {
        FirstClass ob = new FirstClass();
        ...
        ob.field1 = 5; // 접근 불가능
        ...
    }
}
```

- 필드의 자료형 앞에 **접근수정자**를 붙일 수 있다.
  - **public**: 다른 패키지에서도 접근할 수 있다.
  - **private**: 해당 클래스 **내부에서만** 접근할 수 있다.
  - **protected**: 상속 부분에서 추가로 설명한다.
- public으로 선언한 필드는 언제 어디서든 제약 없이 값을 바꿀 수 있다. 그래서 **유지보수에 문제**가 생길 염려가 있다.
- private 필드는 **public 메소드로 접근**한다.
  - **getter**: private으로 선언된 필드 값을 **읽는** 메소드
  - **setter**: private으로 선언된 필드 값을 **수정하는** 메소드

| 접근수정자 | 같은 클래스 | 같은 패키지 | 다른 패키지의 자식 클래스 | 다른 패키지 |
|---|---|---|---|---|
| `public` | ✅ | ✅ | ✅ | ✅ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| (생략, default) | ✅ | ✅ | ❌ | ❌ |
| `private` | ✅ | ❌ | ❌ | ❌ |

- **getter/setter를 쓰는 이유 (퀴즈 2번):** 객체지향의 **캡슐화**(Encapsulation)와 **정보 은닉(Data Hiding)** 때문이다.
  1. **데이터 무결성 / 유효성 검사**: setter 안에 조건문을 넣어 잘못된 값(예: 음수 나이)이 들어가지 않게 막는다. (실습 클래스1 2번의 연봉 범위 검사)
  2. **접근 권한 제어**: getter만 만들면 **읽기 전용**, setter만 만들면 **쓰기 전용**이 된다.
  3. **유지보수성**: 클래스 내부 구조(필드 이름, 저장 방식)가 바뀌어도 외부에서 쓰는 메소드는 그대로 둘 수 있다.
- private은 **객체가 아닌 클래스 단위**로 접근을 제어한다. 그래서 같은 클래스 안에서는 다른 객체(`c`)의 private 필드에도 `c.real`처럼 직접 접근할 수 있다. `c.getReal()`을 거치지 않아도 된다(실습 클래스1 3번).
- 표의 `protected`와 자식 클래스는 10주차(상속)에서 다룬다. 같은 패키지 · 다른 패키지, 하위 클래스 · 비하위 클래스로 나눈 전체 표는 [10-1 접근자에 따른 접근 범위](../../week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#접근자에-따른-접근-범위)에 있다.
- ⚠ **주의:** 매개변수까지 똑같은 메소드를 한 클래스에 두 번 정의하면 컴파일 오류가 난다. 또 `import`문은 `package`문 **뒤에** 와야 한다.

---

## 2. [실습] 접근자에 따른 변수 접근성 확인하기

- 7-1의 Student 필드를 `private`으로 바꾼다.
- main에서 `students[i].kor` 대신 getter인 `students[i].getKor()`로 읽는다.

```java
public class StudentScore {
    public static void main(String[] args) {
        ...
        for(int i=0; i < 3; i++) {
            System.out.println(students[i].getInfo());
            korSum += students[i].getKor();
            engSum += students[i].getEng();
            mathSum += students[i].getMath();
            totalSum += students[i].getAverage();
        }
        ...
    }
}

class Student {
    private String sname;
    private int sid, kor, eng, math;
    public String getName() {return sname;}
    public int getSID() {return sid;}
    public int getKor() {return kor;}
    public int getEng() {return eng;}
    public int getMath() {return math;}
    void setInfo(String name, int id, int k, int e, int m) {
        sname = name; sid = id; kor = k; eng = e; math = m;
    }
    double getAverage() { return (kor + eng + math)/3.0;}
    String getInfo() {
        return sname + ", " + sid + ", " + kor + ", " + eng + ", " + math;
    }
}
```

- getter로 바꾸지 않고 `students[i].kor`를 그대로 두면 다음 오류가 난다.
  ```
  error: kor has private access in Student
  ```
- 퀴즈 3번 `Audio`에서는 `main`이 **Audio 클래스 안에** 있어서 `bose.volume`처럼 private 필드에 직접 접근해도 컴파일된다. 여기서는 main이 **다른 클래스**(StudentScore)에 있으므로 접근할 수 없다.

---

## 3. [실습] 사각형 클래스

```java
class MyRectangle {
    // 필드 정의, private로 선언하여 외부접근 불가.
    private int x, y;           // 왼쪽 코너 좌표
    private int width, height;  // 사각형의 폭과 높이
    // 메소드 정의
    public int getX() {return x;}                     // x값을 읽는 기능
    public void setX(int newX) {x = newX;}            // x값을 변경하는 기능
    public int getY() {return y;}                     // y값을 읽는 기능
    public void setY(int newY) {y = newY;}            // y값을 변경하는 기능
    public int getWidth() {return width;}             // width 값을 읽는 기능
    public void setWidth(int newW) {width = newW;}    // width 값을 변경하는 기능
    public int getHeight() {return height;}           // height 값을 읽는 기능
    public void setHeight(int newY) {height = newY;}  // height 값을 변경하는 기능
    public void resize(int newW, int newH)
        {width = newW; height = newH;}                // 크기를 변경하는 기능
    public int getArea() {return width *height;}      // 면적을 계산하는 기능
}

public class MyRectangleTest {
    public static void main(String[] args) {
        MyRectangle r1 = new MyRectangle();
        r1.setX(10); r1.setY(10); r1.setWidth(5); r1.setHeight(4);
        System.out.println("면적은 " + r1.getArea() + "입니다.");
    }
}
```

```
면적은 20입니다.
```

- getter는 `get + 필드명`, setter는 `set + 필드명`으로 짓는다. 필드명의 첫 글자는 대문자로 쓴다. boolean 필드의 getter는 `is + 필드명`으로 짓는다. (과제 클래스2 2번 CellPhone의 `isPower()`, `isCamera()`)
- `setHeight(int newY)`의 매개변수 이름은 `newH`가 자연스럽다. 동작은 같다.
- 7-5에서는 이 MyRectangle의 좌표(x, y)를 MyPoint 클래스로 묶는다.

---

## 4. 변수의 유효 범위

- 변수는 **클래스 안**(필드)에도, **메소드 안이나 블록 안**(지역 변수)에도 선언할 수 있다.
- **선언 위치에 따라** 접근할 수 있는 범위와 생존 기간이 달라진다.

```java
class Test {
    int x;                         // 필드 : f(), g() 모두 사용 가능
    void f() { x++; }
    void g() { System.out.println(x); }
}
```

```java
class Test {
    void f() {
        int x = 3;   // f()함수가 끝나면 사라짐
        x++;
    }
    void g() { System.out.println(x); }   // 오류 : g()에서는 x를 모른다
}
```

---

## 5. [실습] 변수의 유효범위 테스트

```java
public class VariableScopeTest {
    public static void main(String[] args) {
        VariableScope app = new VariableScope();
        app.method1();
        app.method2();
    }
}

class VariableScope {
    int x = 3;
    public void method1() {
        int y = 5;
        System.out.println("x = " + x + " y = " + y);
    }
    public void method2() {
        System.out.println("x = " + x + " y = " + y); // method1 지역변수 오류
        for(int z=0; z < 3; z++) System.out.println("z = " + z);
        System.out.println("z = " + z); // for 문의 z를 사용하여 오류
    }
}
```

```
error: cannot find symbol      ← y (method1의 지역 변수)
error: cannot find symbol      ← z (for 문의 변수)
```

![변수의 유효 범위](images/variable-scope.svg)

- 오류가 나는 두 줄을 고친 실행 가능한 버전은 [`code/VariableScopeTest.java`](code/VariableScopeTest.java)에 있다.
- 지역 변수는 블록이 실행될 때 **Stack**에 생겼다가 블록을 벗어나면 사라진다. 자동 초기화되지 않으므로 사용하기 전에 꼭 값을 넣어야 한다. 필드는 기본값으로 자동 초기화된다(퀴즈 1번).
- for 문 밖에서도 z를 쓰려면 `int z;`를 for 문 **앞에** 선언하고 `for (z = 0; z < 3; z++)`로 쓴다. 반복이 끝난 뒤 z는 3이다.

---

## 6. 메소드 중복정의 (오버로딩, overloading)

- **같은 이름의 메소드로 여러 형태를 지원**하는 것이다.
- 예를 들어 `System.out.println`도 다양한 형태로 중복정의되어 있다. 그래서 자료형에 상관없이 같은 메소드로 불러 쓸 수 있다.

```java
int f1() {...}
int f1(int x) {...}          // ok
int f1(int x, int y) {...}   // ok
int f1(double x) {...}       // ok
void f1(int x)               // error , 두번째 함수와 구분하지 못함
```

- 메소드를 구분하는 기준은 **이름 + 매개변수의 개수·자료형·순서**다. 이것을 시그니처라고 한다. **반환형은 포함되지 않는다.** 그래서 `int f1(int x)`와 `void f1(int x)`는 같은 메소드로 보고 오류가 난다. 호출문 `f1(3);`만 보고는 어느 쪽인지 알 수 없기 때문이다.

- 오버로딩은 뒤에서 두 번 더 나온다.
  - 생성자도 매개변수가 다르면 여러 개 정의할 수 있다(생성자 중복 정의, [9-3](../../week09-constructors/1-lecture/9-3-constructors-and-destructors.md#3-생성자-중복-정의-오버로딩)).
  - 이름이 비슷한 **재정의**(overriding)는 상속받은 메소드를 **같은 시그니처로 다시 정의**하는 것이다. 둘의 차이는 [10-1](../../week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#2-메소드-재정의-method-overriding)에서 비교한다.

---

## 7. [실습] 정수 클래스의 기능 중복 정의하기

```java
public class MyIntegerTest {
    public static void main(String[] args) {
        MyInteger ob = new MyInteger();
        int x = ob.add(5);
        double y = ob.add(3.5);
        System.out.println(x + ", " + y);
    }
}

class MyInteger {
    int val;
    int add(MyInteger ob) { return this.val + ob.val;}  // 중복정의
    int add(int i) {return this.val + i;}                // 중복정의
    double add(double d) {return this.val + d;}          // 중복정의
    int subtract(MyInteger ob) {return this.val - ob.val;}
    int multiply(MyInteger ob) {return this.val * ob.val;}
    double divide(MyInteger ob) { return ((double) this.val)/ob.val;}
}
```

```
5, 3.5
```

- `val`은 필드라서 기본값 0으로 자동 초기화된다. 그래서 `ob.add(5)`는 `0 + 5 = 5`, `ob.add(3.5)`는 `0 + 3.5 = 3.5`다.
- ⚠ **주의:** 자바는 대소문자를 구분한다. 매개변수가 `i`인데 `return this.val + I;`처럼 대문자로 쓰면 컴파일 오류가 난다(`cannot find symbol`).

---

## 더 알아보기: 오버로딩 해석 규칙과 가변 인수

### 오버로딩(중복정의)의 조건

이름이 같은 메소드는 **매개변수 목록**(개수 · 타입 · 순서)이 달라야 한다.

| 다른 점 | 오버로딩? |
|---|---|
| 매개변수 개수 | ✅ |
| 매개변수 타입 | ✅ |
| 매개변수 타입의 순서 | ✅ |
| 반환형만 | ❌ 컴파일 오류 |
| 매개변수 이름만 | ❌ 컴파일 오류 |
| 접근자만 (`public` / `private`) | ❌ 컴파일 오류 |

### 어떤 메소드가 호출될까

인자의 타입과 **정확히 같은** 메소드가 없으면 컴파일러는 다음 순서로 찾는다.

1. **자동 형변환**(확대)으로 맞는 메소드 — `byte` → `short` → `int` → `long` → `float` → `double`, `char` → `int`
2. **박싱**으로 맞는 메소드 — `int` → `Integer`
3. **가변 인수** 메소드 — `int...`

| 메소드 | `f(byte)` | `f(char)` | `f(5L)` | `f(5f)` | `f()` |
|---|---|---|---|---|---|
| `f(int)`, `f(long)`, `f(double)`, `f(Integer)`, `f(int...)`가 있을 때 | `f(int)` | `f(int)` | `f(long)` | `f(double)` | `f(int...)` |

![오버로딩된 메소드를 고르는 순서](images/overload-resolution.svg)

- 가장 가까운(작은) 쪽으로 넓혀지는 메소드가 선택된다.

### 가변 인수 (varargs)

`int... v`는 0개 이상의 `int`를 받아 메소드 안에서 **배열**로 쓴다.

```java
static int sum(int... v) {
    int s = 0;
    for (int i : v) s += i;
    return s;
}
sum();               // 0
sum(1, 2, 3);        // 6
sum(new int[]{4, 5}); // 9 (배열을 직접 넘겨도 된다)
```

- 가변 인수는 매개변수 목록의 **맨 마지막에 하나만** 쓸 수 있다. `printf(String format, Object... args)`가 대표적인 예이다.

### 접근자 범위 다시 보기

| 접근자 | 같은 클래스 | 같은 패키지 | 다른 패키지의 자식 | 그 밖 |
|---|---|---|---|---|
| `public` | ✅ | ✅ | ✅ | ✅ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| (default, 생략) | ✅ | ✅ | ❌ | ❌ |
| `private` | ✅ | ❌ | ❌ | ❌ |

---

## 연습문제

**01.** 다음 중 같은 클래스 안에 함께 둘 수 **없는** 메소드 쌍을 고르고 이유를 쓰시오.

1. `int add(int a, int b)` / `double add(double a, double b)`
2. `int add(int a, int b)` / `int add(int a, int b, int c)`
3. `int add(int a, int b)` / `double add(int x, int y)`
4. `void f(int a, String s)` / `void f(String s, int a)`

<details><summary>풀이</summary>

3번 — 매개변수의 개수 · 타입 · 순서가 같고 **반환형만 다르면** 중복정의가 아니다(컴파일 오류). 매개변수 이름은 상관없다. 4번은 순서가 달라 가능하다.

</details>

**02.** `private` 필드에 다른 클래스에서 직접 접근하면 어떻게 되는지 쓰고, 값을 읽고 바꾸게 하는 방법을 쓰시오.

<details><summary>풀이</summary>

`has private access` 컴파일 오류가 난다. `public`인 getter / setter 메소드를 만들어 그 메소드로 접근하게 한다. setter 안에서 값이 올바른지 검사할 수 있다(정보 은닉).

</details>

**03.** 접근자 `public`, `protected`, (없음), `private`을 접근 범위가 넓은 순서로 쓰고, 각각 어디에서 접근할 수 있는지 쓰시오.

<details><summary>풀이</summary>

`public`(모든 곳) > `protected`(같은 패키지 + 다른 패키지의 자식 클래스) > (없음, default)(같은 패키지) > `private`(같은 클래스 안)

</details>

**04.** 다음 코드에서 컴파일 오류가 나는 줄을 쓰시오.

```java
void m() {
    int a = 1;
    if (a > 0) {
        int b = 2;
        a = a + b;
    }
    System.out.println(a + b);
    for (int k = 0; k < 2; k++) { }
    System.out.println(k);
}
```

<details><summary>풀이</summary>

`System.out.println(a + b);`와 `System.out.println(k);` — `b`는 if 블록 안, `k`는 for 문 안에서만 유효하다.

</details>

**05.** 다음 메소드들이 있을 때 각 호출이 어느 메소드를 부르는지 쓰시오.

```java
static String f(int a)     { return "int"; }
static String f(long a)    { return "long"; }
static String f(double a)  { return "double"; }
static String f(Integer a) { return "Integer"; }
static String f(int... a)  { return "varargs"; }
```

`f((byte) 1)`, `f('a')`, `f(5L)`, `f(5f)`, `f(5)`, `f()`

<details><summary>풀이</summary>

`int`, `int`, `long`, `double`, `int`, `varargs` — 정확히 맞는 것 → 확대 형변환 → 박싱 → 가변 인수 순서로 찾는다. `char`도 `int`로 확대된다.

</details>

**06.** 다음 코드의 실행 결과를 쓰시오.

```java
static int sum(int... v) { int s = 0; for (int i : v) s += i; return s; }

System.out.println(sum() + " " + sum(1, 2, 3) + " " + sum(new int[]{4, 5}));
```

<details><summary>풀이</summary>

`0 6 9`

</details>

**07.** 다음 중 같은 클래스에 함께 둘 수 없는 메소드 쌍을 모두 고르시오.

1. `void f(int a)` / `private void f(int b)`
2. `int g(String s)` / `void g(String s, int n)`
3. `void h(int... a)` / `void h(int[] a)`
4. `void k(int a, double b)` / `void k(double a, int b)`

<details><summary>풀이</summary>

1, 3 — 1은 접근자와 매개변수 이름만 다르다. 3은 가변 인수가 내부적으로 배열이라 매개변수 타입이 같다. 4는 순서가 달라 가능하다.

</details>

**08.** 가변 인수를 `void f(int... a, String s)`처럼 앞에 두면 안 되는 이유를 쓰시오.

<details><summary>풀이</summary>

가변 인수는 개수가 정해지지 않아 어디까지가 가변 인수인지 알 수 없으므로 **맨 마지막에 하나만** 쓸 수 있다. `void f(String s, int... a)`로 쓴다.

</details>

**09.** 다른 패키지에 있는 클래스 `A`의 `protected` 필드에 접근할 수 있는 클래스를 쓰시오.

<details><summary>풀이</summary>

`A`와 같은 패키지의 클래스, 그리고 다른 패키지에 있더라도 `A`를 **상속한 자식 클래스**이다.

</details>

---

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-2. 클래스 2: this 키워드 · 정적 필드 · 정적 메소드](7-2-this-static-fields-static-methods.md) · 다음: [7-4. 클래스 4: 메소드 인수 전달 · 배열 인수 · 명령행 인수 ▶](7-4-argument-passing-command-line-arguments.md)
