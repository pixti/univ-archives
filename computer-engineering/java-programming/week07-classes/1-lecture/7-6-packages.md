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

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7-5. 클래스 5: 내부 클래스](7-5-inner-classes.md) · 다음: [7주차 강의 예제 코드 ▶](code/README.md)
