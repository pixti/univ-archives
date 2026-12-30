# 7-6. 클래스 6: 패키지

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-5. 클래스 5: 내부 클래스](7-5-inner-classes.md) · 다음: [7주차 강의 예제 코드 ▶](code/README.md)

> 관련 코드: 없음 (콘솔 실습). 이 저장소의 코드는 모두 package 선언이 없는 "이름 없는 패키지"다.

---

## 1. 패키지

- 자바에서는 **관련 있는 클래스들을 묶기** 위해 패키지를 사용한다.
- 소스 파일에 자신이 속할 패키지를 지정하지 않으면 자동으로 '**이름 없는 패키지**'(default package)에 속한다.

```java
package bmkim.java;      // 이 파일의 클래스들은 bmkim.java 패키지에 속한다 (파일의 맨 첫 문장)

public class Test1 {
    public static void main(String[] args) {
        // TODO Auto-generated method stub
    }
}
```

- 패키지 이름은 점(`.`)으로 단계를 나누고, 각 단계가 폴더 하나가 된다. `bmkim.java` → `bmkim/java/` 폴더
- 클래스의 진짜 이름(완전한 이름)은 `패키지명.클래스명`이다. 예: `bmkim.java.Test1`, `java.util.Scanner`. `import java.util.Scanner;`는 "Scanner라고만 써도 `java.util.Scanner`로 알아들어라"라는 뜻이다.
- `package`문은 파일의 **첫 문장**이어야 한다(주석은 앞에 와도 된다). `import`문은 그 다음에 온다.

- [2-1](../../week02-basics/1-lecture/2-1-program-structure-console-io-import.md#4-import-문의-필요성)에서 `Scanner`를 쓰려면 `import java.util.Scanner;`가 필요했다. `java.util`이 자바가 제공하는 패키지이고, 이 절에서는 패키지를 직접 만든다.

---

## 2. 이클립스에서의 패키지

- 이클립스에서 패키지 이름이 `bmkim`이라면, 컴파일된 클래스는 `프로젝트시작디렉토리/bin/bmkim` 폴더 밑에 생긴다.
- 소스 파일은 `프로젝트시작디렉토리/src/bmkim` 폴더 밑에 있다.
- "프로젝트시작디렉토리"는 설치 시 기본값으로 `C:/users/user/eclipse-workspace/프로젝트명`이다.

```
C:\Users\user\eclipse-workspace\
└── 20241220Test\                  ← 프로젝트 시작 디렉토리
    ├── src\
    │   └── bmkim\
    │       └── java\
    │           └── Test1.java     ← 소스 (package bmkim.java;)
    └── bin\
        └── bmkim\
            └── java\
                └── Test1.class    ← 컴파일된 클래스
```

- 이클립스에서 패키지를 만드는 순서는 다음과 같다. ① eclipse-workspace 폴더 확인 → ② `src`에서 New → Package로 `bmkim.java` 패키지를 만들고 그 안에 클래스 `Test1` 생성 → ③ 코드 맨 위에 `package bmkim.java;`가 자동으로 들어감 → ④ 저장(자동 컴파일) 후 탐색기에서 `src\bmkim\java\Test1.java`와 `bin\bmkim\java\Test1.class` 확인
- 이 저장소처럼 package 선언 없이 `src`에 바로 넣으면 이클립스 Package Explorer에 `(default package)`로 표시된다.

---

## 3. 콘솔창에서 직접 컴파일 및 실행

- 콘솔창에서 직접 컴파일하고 실행할 때, 패키지 이름이 `bmkim.java`라면 컴파일된 클래스는 `클래스시작디렉토리/bmkim/java` 폴더 밑에 생긴다.
- 단, "클래스시작디렉토리"는 컴파일할 때 사용자가 지정한다(`-d` 옵션).

### [실습] 패키지 (1) 패키지 없이

- `C:/Temp` 폴더 밑에 다음 코드를 Notepad로 작성한다.

```java
public class packageTest {
    public static void main(String[] args) {
        System.out.println("test");
    }
}
```

- 콘솔창에서 `javac packageTest.java`로 컴파일하면 class 파일이 생긴다. `java` 명령으로 실행한다.

```
C:\Temp>javac packageTest.java
C:\Temp>dir
          packageTest.class
          packageTest.java
C:\Temp>java packageTest
test
```

### [실습] 패키지 (2) 패키지를 지정하고 `-d` 옵션으로 컴파일

```java
package bmkim.java;

public class packageTest {
    public static void main(String[] args) {
        System.out.println("test");
    }
}
```

- 콘솔창에서 `-d` 옵션을 주고 컴파일한다. `dir` 명령으로 현재 디렉토리를 보면 `bmkim` 폴더가 생겼고, 그 안에 `java` 폴더가 있다. 그 안에서 컴파일된 클래스 파일을 볼 수 있다.

```
C:\Temp>javac -d . packageTest.java      ← "." = 현재 폴더를 클래스시작디렉토리로
C:\Temp>cd bmkim\java
C:\Temp\bmkim\java>dir
2016-08-10  오후 02:10    <DIR>          .
2016-08-10  오후 02:10    <DIR>          ..
2016-08-10  오후 02:10               431 packageTest.class
```

- 실행할 때는 `C:/Temp` 폴더(클래스시작디렉토리)에서 **패키지명과 함께** 클래스 이름을 적는다.

```
C:\Temp\bmkim\java>java packageTest
오류: 기본 클래스 packageTest을(를) 찾거나 로드할 수 없습니다.

C:\Temp\bmkim\java>java bmkim.java.packageTest
오류: 기본 클래스 bmkim.java.packageTest을(를) 찾거나 로드할 수 없습니다.

C:\Temp\bmkim\java>cd ..\..

C:\Temp>java bmkim.java.packageTest
test
```

### [실습] 패키지 (3) `-d` 옵션 없이 컴파일하면?

- package를 지정해 놓고도 `-d` 옵션으로 저장 디렉토리를 지정하지 않으면, **package가 무시된 채로** 컴파일된다.
- 즉, `C:\Temp` 밑의 `bmkim` 디렉토리를 지운 뒤 `-d` 옵션 없이 컴파일하면 `C:\Temp` 밑에 바로 class 파일이 생긴다.

```
C:\Temp>javac packageTest.java
C:\Temp>dir
          packageTest.class        ← bmkim\java 폴더가 아니라 현재 폴더에 생김
          packageTest.java
```

- `bmkim\java` 폴더 **안에서** 실행하면 안 되는 이유: `java bmkim.java.packageTest`라고 하면 JVM은 **현재 폴더 기준으로** `bmkim\java\packageTest.class`를 찾는다. 그래서 "클래스시작디렉토리"(`C:\Temp`)에서 실행해야 한다. 다른 폴더에서 실행하려면 `java -cp C:\Temp bmkim.java.packageTest`처럼 클래스패스를 지정한다.
- ⚠ **주의:** `-d` 없이 컴파일한 뒤 `java packageTest`로 실행하면 `test`가 나올 것 같지만 실행되지 않는다. JDK 25에서 해 보면, (3)처럼 class 파일이 `C:\Temp`에 바로 생겨도 그 클래스의 이름은 여전히 `bmkim.java.packageTest`다. 그래서 `java packageTest`로는 실행되지 않는다. "package가 무시된다"는 말은 **class 파일의 저장 위치**에만 해당한다. 실행하려면 패키지 폴더 구조와 class 파일의 위치가 맞아야 한다.
  ```
  C:\Temp>java packageTest
  Error: Could not find or load main class packageTest
  Caused by: java.lang.NoClassDefFoundError: packageTest (wrong name: bmkim/java/packageTest)
  ```
- JDK 11부터는 `java packageTest.java`처럼 **소스 파일을 바로** 실행할 수도 있다. 이때는 메모리에서 컴파일하므로 폴더 구조를 신경 쓰지 않아도 된다. 이 저장소의 예제도 이렇게 실행한다. (README의 실행 방법 참고)
- 자바 관례상 클래스 이름은 대문자로 시작한다(`PackageTest`). 강의 코드는 소문자 `packageTest`를 썼다.

---

## 더 알아보기: 패키지와 클래스 이름

### 패키지 = 폴더, 전체 이름 = 패키지 + 클래스

- `package com.univ.util;`로 선언한 `Calc`의 **전체 이름**(fully qualified name)은 `com.univ.util.Calc`이다.
- 컴파일된 파일은 패키지 이름과 같은 폴더 구조 `com/univ/util/Calc.class`에 있어야 한다. `javac -d .`가 이 폴더를 만들어 준다.
- 실행할 때도 전체 이름을 쓴다: `java com.univ.util.Calc`

### import의 규칙

| 문장 | 뜻 |
|---|---|
| `import java.util.Scanner;` | 클래스 하나를 가져온다 |
| `import java.util.*;` | `java.util`의 **클래스 전부** (하위 패키지 `java.util.regex`는 포함하지 않음) |
| (import 없음) | `java.lang`(`String`, `System`, `Math`, `Integer` …)과 같은 패키지의 클래스는 자동으로 쓸 수 있다 |
| `java.util.Scanner sc = …` | import 없이 전체 이름으로 쓴다 |

- `import`는 이름을 줄여 쓰게 해 줄 뿐, 파일을 복사하거나 프로그램 크기를 늘리지 않는다.
- 이름이 같은 클래스가 두 패키지에 있으면(예: `java.util.List`와 `java.awt.List`) 하나만 import하고 다른 하나는 전체 이름으로 쓴다.
- `package` 문은 소스 파일의 **맨 첫 문장**(주석 제외)이어야 하고, `import`는 그 다음, 클래스 선언 앞에 쓴다.

---

## 연습문제

**01.** 패키지를 사용하는 이유를 두 가지 쓰시오.

<details><summary>풀이</summary>

관련된 클래스를 묶어 관리할 수 있고, 다른 패키지에 같은 이름의 클래스가 있어도 충돌하지 않는다(이름 공간). 접근 제어의 단위도 된다.

</details>

**02.** `package com.univ.util;`로 선언한 클래스 `Calc`를 다른 패키지에서 쓰는 방법 두 가지를 쓰시오.

<details><summary>풀이</summary>

`import com.univ.util.Calc;` 후 `Calc`로 쓰거나, `com.univ.util.Calc c = new com.univ.util.Calc();`처럼 전체 이름으로 쓴다. `Calc`와 쓰려는 멤버가 `public`이어야 한다.

</details>

**03.** `javac -d . Calc.java`에서 `-d .`가 하는 일을 쓰시오.

<details><summary>풀이</summary>

현재 폴더(`.`)를 기준으로 패키지 이름에 맞는 폴더(`com/univ/util/`)를 만들고 그 안에 `.class` 파일을 넣는다.

</details>

**04.** `import java.util.*;`를 하면 `java.util.regex.Pattern`도 쓸 수 있는지 쓰시오.

<details><summary>풀이</summary>

쓸 수 없다. `*`는 그 패키지의 클래스만 가져오고 하위 패키지는 포함하지 않는다. `import java.util.regex.Pattern;`이 따로 필요하다.

</details>

**05.** 다음 소스 파일의 문장 순서가 올바르게 되도록 번호를 쓰시오.

① `public class Calc { }`  ② `import java.util.Scanner;`  ③ `package com.univ.util;`

<details><summary>풀이</summary>

③ → ② → ① — `package`가 맨 처음, `import`가 그다음, 클래스 선언이 마지막이다.

</details>

**06.** `import` 없이 쓸 수 있는 클래스를 고르시오.

`String`, `Scanner`, `Math`, `ArrayList`, `Integer`, `System`

<details><summary>풀이</summary>

`String`, `Math`, `Integer`, `System` — `java.lang` 패키지는 자동으로 import된다. `Scanner`, `ArrayList`는 `java.util`이라 import가 필요하다.

</details>

**07.** `com/univ/util/Calc.java`(패키지 `com.univ.util`)를 컴파일하고 실행하는 명령을 쓰시오. `main`은 `Calc`에 있다.

<details><summary>풀이</summary>

```text
javac -d . com/univ/util/Calc.java
java com.univ.util.Calc
```

</details>

**08.** 두 패키지에 같은 이름 `Date` 클래스(`java.util.Date`, `java.sql.Date`)를 함께 써야 할 때의 방법을 쓰시오.

<details><summary>풀이</summary>

하나만 import하고(`import java.util.Date;`), 다른 하나는 `java.sql.Date d = …`처럼 전체 이름으로 쓴다. 둘 다 import하면 어느 `Date`인지 알 수 없어 컴파일 오류이다.

</details>

---

## 7주차 핵심 요약 및 함정

| 구분 | static (클래스 변수 · 정적 메소드) | 일반 (인스턴스 변수 · 메소드) |
|---|---|---|
| 개수 | 클래스당 **하나** (모든 객체가 공유) | 객체마다 따로 |
| 생성 시점 | 클래스가 로드될 때 한 번 | `new`로 객체를 만들 때마다 |
| 접근 | `클래스명.이름` (객체 없이도 됨) | `객체.이름` |
| 비유 | **공동 통장** — 누가 입금해도 잔액은 하나 | **개인 지갑** — 객체마다 하나씩 |

![정적 필드는 모든 객체가 공유한다](images/static-field.svg)

- ⚠ **static 덮어쓰기 함정**: `ob1.z = 3; ob2.z = 4;`처럼 객체 이름으로 써도 `z`가 static이면 **같은 칸을 덮어쓴다**.
- ⚠ **static 메소드의 제약**: static 메소드 안에서는 static 멤버만 쓸 수 있다. 일반 필드 · 일반 메소드 · `this` ❌ (객체 없이 호출되어 "어느 객체의 것인지" 정할 수 없기 때문). 반면 일반 메소드는 static 멤버를 자유롭게 쓴다.
- **필드 vs 지역 변수**: 필드는 기본값(`0`, `false`, `null`)으로 자동 초기화되지만, **지역 변수는 초기화하지 않으면 컴파일 오류**이다.
- **오버로딩**: 이름 같고 매개변수(개수 · 타입 · 순서)가 달라야 한다. ⚠ **반환형 · 매개변수 이름 · 접근자만 다르면 오류**이며, `int...`와 `int[]`도 시그니처가 같아 충돌한다.
- **인수 전달 (리모컨 비유)**: 자바는 항상 값 복사이다. 객체의 **내용 변경**은 호출한 쪽에 보이지만, 매개변수에 **새 객체 대입**(`p = null;` 등)은 안 보인다.
- **파일과 내부 클래스**: 한 `.java` 파일에 `public class`는 **하나**(파일명과 같게). 내부 클래스는 `A.B in = outer.new B();`로 만들며 바깥의 `private` 필드도 바로 쓴다(`new A.B()`는 `static class`일 때만).

> ⚡ **static 출력 문제 푸는 법**: 표를 그리고 **일반 필드는 객체마다 칸을 따로**, **static 필드는 칸을 하나만** 만든다. `객체.z`라고 써 있어도 static이면 그 하나뿐인 칸을 고친다.

---

## 7주차 종합 연습문제

**01.** (★ 7주차 퀴즈 7번 추적 정리) 다음 코드의 출력 결과를 쓰시오.

```java
class A { public int x; public static int z; }

A ob1 = new A(), ob2 = new A(), ob3 = new A();
ob1.x = 3;  ob2.x = 4;  ob3.x = 5;
ob1.x++;    ob2.x++;    ob3.x++;
System.out.println(ob1.x + ", " + ob2.x + ", " + ob3.x);
ob1.z = 3;  ob2.z = 4;  ob3.z = 5;
ob1.z++;    ob2.z++;    ob3.z++;
System.out.println(ob1.z + ", " + ob2.z + ", " + ob3.z);
A.z++;
System.out.println(A.z);
```

<details><summary>풀이 (한 줄씩 따라가기 · 함정)</summary>

**정답**

```text
4, 5, 6
8, 8, 8
9
```

| 실행 문장 | ob1.x | ob2.x | ob3.x | 공동 z |
|---|:-:|:-:|:-:|:-:|
| 객체 3개 생성 (기본값) | 0 | 0 | 0 | 0 |
| `ob1.x = 3; ob2.x = 4; ob3.x = 5;` | 3 | 4 | 5 | 0 |
| `ob1.x++; ob2.x++; ob3.x++;` | **4** | **5** | **6** | 0 |
| ▶ 첫 번째 `println` | | | | → `4, 5, 6` |
| `ob1.z = 3; ob2.z = 4; ob3.z = 5;` (같은 칸에 덮어씀) | 4 | 5 | 6 | 5 |
| `ob1.z++; ob2.z++; ob3.z++;` (같은 칸을 3번 증가) | 4 | 5 | 6 | **8** |
| ▶ 두 번째 `println` (셋 다 같은 칸) | | | | → `8, 8, 8` |
| `A.z++;` | 4 | 5 | 6 | **9** |
| ▶ 세 번째 `println` | | | | → `9` |

```text
ob1 ──▶ [ x: 3 → 4 ]
ob2 ──▶ [ x: 4 → 5 ]          A.z (하나뿐) : 3 → 4 → 5 → 6 → 7 → 8 → 9
ob3 ──▶ [ x: 5 → 6 ]                         대입  대입  대입  ++  ++  ++  A.z++
```

- ⚠ `ob1.z = 3; ob2.z = 4; ob3.z = 5;`는 같은 칸을 세 번 덮어쓴 것이라 마지막 `5`만 남는다.
- ⚠ `A ob1, ob2, ob3 = new A();`라고 쓰면 `ob3`만 초기화되어 `ob1`을 쓰는 줄에서 컴파일 오류이다.
- 자세한 코드와 해설: [7주차 퀴즈 7번](../2-quiz/README.md#7-다음-코드의-출력-결과를-쓰시오--기말고사-출제-유력)

</details>

**02.** 다음 코드의 출력 결과를 쓰시오.

```java
class B {
    int x;
    static int z;
    B() { x++; z++; }
}

B p = new B(), q = new B();
p.x += 10;
q.z += 10;
B r = new B();
System.out.println(p.x + " " + q.x + " " + r.x + " " + B.z);
```

<details><summary>풀이 (한 줄씩 따라가기)</summary>

**정답**: `11 1 1 13`

| 실행 문장 | 변화 내용 | p.x | q.x | r.x | 공동 z |
|---|---|:-:|:-:|:-:|:-:|
| `new B()` → `p` | `p.x` 0→1, `z` 0→1 | **1** | - | - | **1** |
| `new B()` → `q` | `q.x` 0→1, `z` 1→2 | 1 | **1** | - | **2** |
| `p.x += 10;` | `p`의 개인 지갑에만 10 추가 | **11** | 1 | - | 2 |
| `q.z += 10;` | `q.z`라고 썼지만 **공동 통장**에 10 추가 | 11 | 1 | - | **12** |
| `new B()` → `r` | `r.x` 0→1, `z` 12→13 | 11 | 1 | **1** | **13** |

- ⚠ `r`은 `q.z += 10` **뒤에** 만들어졌으므로 `z`는 12에서 13이 된다(생성 시점 순서를 지킨다).

</details>

**03.** 다음 두 코드의 실행 결과를 각각 쓰시오.

```java
// ❶
class Item {
    static int cnt = 0;
    int id;
    Item() { id = ++cnt; }
}
Item a = new Item(), b = new Item();
Item c = b;
c.id = 10;
System.out.println(a.id + " " + b.id + " " + Item.cnt);

// ❷
class Counter {
    static int total;
    int value;
    Counter() { total++; value = total; }
}
Counter x = new Counter();
Counter y = new Counter();
System.out.println(x.value + "," + y.value + "," + Counter.total);
```

<details><summary>풀이</summary>

- ❶ `1 10 2` — `c`는 `b`와 같은 객체를 가리키므로 `c.id = 10`이 `b.id`를 바꾼다. `new`는 2번만 실행되어 `Item.cnt`는 `2`.
- ❷ `1,2,2` — `x.value`는 `x`가 생성될 때의 `total`(1)을 복사해 둔 개인 필드라 나중에 `total`이 2가 되어도 그대로이다.

</details>

**04.** 다음 코드의 출력 결과를 쓰시오.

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

<details><summary>풀이</summary>

**정답**: `2 1 hi!`

| 메소드 안의 문장 | 종류 | 호출한 쪽에 보이나 |
|---|---|:-:|
| `a[0]++` | 배열 **내용** 변경 | ✅ `arr[0] = 2` |
| `n++` | 기본형 **값 복사본** 변경 | ❌ `n = 1` |
| `sb.append("!")` | 객체 **내용** 변경 | ✅ `"hi!"` |
| `sb = new StringBuilder("X")` | 매개변수에 **새 객체 대입** | ❌ |

![기본형 인수와 배열 인수의 전달](images/argument-passing.svg)

- 참조 변수는 리모컨과 같다. 복제된 리모컨으로 같은 객체의 **내용**을 바꾸면 원래 리모컨에서도 보이지만, 복제된 리모컨에 **다른 객체를 대입**해도 원래 리모컨은 그대로이다([7-4 연습문제](7-4-argument-passing-command-line-arguments.md#연습문제)).

</details>

**05.** (7주차 퀴즈 8번 판별법 정리) static 메소드 오류를 찾을 때의 판별 순서를 정리하고, 아래 메소드들 중 오류가 나는 줄과 수정 후 실행 결과를 쓰시오.

```java
public class Test {
    private int x, y;
    private static int z;
    public static void f1() {
        int r = f2();
        System.out.println("결과 : " + r);
    }
    public int f2() { return z++; }
    public static int f3() { return x + y; }
    public int f4() { return z--; }
    public static void main(String[] args) {
        x = 3; y = 5; z = 0;
        f1();
    }
}
```

<details><summary>풀이</summary>

**판별 순서**: ① 메소드에 `static`이 붙었는지 확인 ② `static`이면 안에서 쓰는 필드 · 메소드가 모두 `static`인지 확인 ③ 일반 메소드는 무엇이든 쓸 수 있으므로 정상.

| 메소드 | static? | 안에서 쓰는 것 | 판정 | 고치기 |
|---|:-:|---|:-:|---|
| `f1()` | O | `f2()` (일반 메소드) | ❌ | `public static int f2()` |
| `f2()` | X | `z` (static 필드) | ✅ | — |
| `f3()` | O | `x`, `y` (일반 필드) | ❌ | `private static int x, y;` |
| `f4()` | X | `z` (static 필드) | ✅ | 그대로 둔다 |
| `main()` | O | `x`, `y` (일반 필드), `z`, `f1()` | ❌ (`x`, `y`) | 위와 같이 static으로 |

- 고친 뒤 실행 결과: `결과 : 0` — `f2()`의 `return z++`는 후위 증가라 현재 값 `0`을 먼저 돌려준 뒤 `z`를 `1`로 바꾼다.
- ⚠ `f2()`나 `f4()`가 static 필드 `z`를 쓰는 것은 오류가 아니다. 문제는 static 메소드(`f1`, `f3`, `main`)가 객체 없이 일반 멤버를 쓰는 것이다.

</details>

---

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-5. 클래스 5: 내부 클래스](7-5-inner-classes.md) · 다음: [7주차 강의 예제 코드 ▶](code/README.md)
