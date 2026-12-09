# 7-1. 클래스 1: 클래스 정의 · 필드 · 메소드

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7주차 학습 가이드: 클래스](../README.md) · 다음: [7-2. 클래스 2: this 키워드 · 정적 필드 · 정적 메소드 ▶](7-2-this-static-fields-static-methods.md)

> 관련 코드: [`code/FieldDeclaration.java`](code/FieldDeclaration.java), [`code/StudentScore.java`](code/StudentScore.java), [`2-quiz/ClassQuiz.java`](../2-quiz/ClassQuiz.java) (1, 4, 5번)

---

## 1. 클래스 정의

- 클래스는 **필드**(데이터)와 필드를 이용하는 **메소드**(기능)로 구성된다.

```java
접근수정자 class 클래스명 {
    필드 선언들
    메소드 정의들
}
```

- 접근수정자에는 `public`, `abstract`, `final` 또는 **생략**이 올 수 있다.
  - **public**: 클래스 외부(다른 패키지 또는 프로그램)에서 사용할 수 있다. public으로 선언된 클래스를 다른 패키지에서 쓰려면 `import`문으로 그 클래스의 패키지를 알려주어야 한다.
  - **생략**: 다른 패키지에서는 사용할 수 없고, 같은 패키지 안의 다른 클래스에서만 사용할 수 있다.

```java
// MyApplication.java 파일
package bmkim.java;

public class MyApplication {          // 외부에 공개할 필요가 있어 public으로 선언
    public static void main(String[] args) {
        MySecondClass c = new MySecondClass();
        ...
    }
}

class MySecondClass {                 // 외부에 공개할 필요가 없어 접근수정자 생략
    ...
}
```

- 하나의 .java 소스 파일 안에는 public class를 **단 하나만** 선언할 수 있다. public class의 이름은 **파일명과 정확히 일치**해야 한다(퀴즈 5번).
- **클래스와 객체의 차이 (퀴즈 1번):**

  | 구분 | 클래스 (Class) | 객체 (Object, Instance) |
  |---|---|---|
  | 의미 | 객체를 만들기 위한 **설계도(틀, Blueprint)** | 클래스를 바탕으로 만든 **실체** |
  | 메모리 | 메모리에 직접 할당되지 않는 추상적인 개념 | `new`로 **Heap**에 실제로 생성됨 |
  | 특징 | 필드와 메소드의 "모양"을 정의 | 각자 고유한 상태(필드 값)와 행동(메소드)을 가짐 |

- 이 저장소의 예제 파일도 public class(main이 있는 클래스) 하나와 public이 없는 보조 클래스들을 한 파일에 넣었다. 그래서 `java 파일명.java`로 바로 실행할 수 있다.

- 클래스로 만든 객체는 **참조 자료형**이다([2-2](../../week02-basics/1-lecture/2-2-variables-and-data-types.md#3-참조-자료형-reference-type)). `Student s = new Student();`에서 변수 `s`에는 객체 자체가 아니라 객체의 참조가 들어간다. 객체를 배열에 담는 방법(객체 배열)은 [5-1](../../week05-arrays/1-lecture/5-1-array-declaration-creation-usage.md#5-레퍼런스형객체-배열)에서 봤다.

---

## 2. 필드 선언

- 필드 선언부는 객체들이 유지해야 할 데이터를 저장하는 변수들을 선언하는 곳이다.
- **객체를 생성할 때마다 고유의 필드가 따로 존재**한다. 그래서 필드를 쓸 때는 객체식별자와 함께 필드명을 적어야 한다.

```java
public class MyRectangle {
    int x, y, width, height;
    …
}
```

```java
MyRectangle ob1 = new MyRectangle();
MyRectangle ob2 = new MyRectangle();
ob1.x=0; ob1.y=0; ob1.width=10; ob1.height=10;
ob2.x=5; ob2.y=5; ob2.width=15; ob2.height=10;
System.out.println("위치 : " + ob1.x + ", " + ob1.y + " 폭 : " + ob1.width + " 높이 : " + ob1.height);
System.out.println("위치 : " + ob2.x + ", " + ob2.y + " 폭 : " + ob2.width + " 높이 : " + ob2.height);
```

![객체 두 개의 메모리 구조](images/objects-stack-heap.svg)

```
위치 : 0, 0 폭 : 10 높이 : 10
위치 : 5, 5 폭 : 15 높이 : 10
```

- 필드에는 기본 자료형 변수뿐 아니라 **객체의 레퍼런스를 저장하는 변수**도 선언할 수 있다.

```java
public class MyPoint {
    int x, y; // 좌표값
}
public class MyRectangle {
    MyPoint origin = new MyPoint();
    int width, height; // 폭과 높이
    ...
}
```

- **데이터 멤버(필드)와 지역 변수의 차이 (퀴즈 1번):**

  | 구분 | 필드 (멤버 변수) | 지역 변수 |
  |---|---|---|
  | 선언 위치 | 클래스 블록 안, 메소드 **밖** | 메소드 · 생성자 · 블록 **안** |
  | 생성 / 소멸 | 객체 생성 시 **Heap**에 생성, 객체가 소멸할 때 제거 | 블록이 실행될 때 **Stack**에 생성, 블록을 벗어나면 소멸 |
  | 초기화 | 기본값(0, false, null)으로 **자동 초기화** | 자동 초기화되지 않음, 사용 전 **반드시 초기화** |
  | 접근 제어자 | `private`, `public` 등 사용 가능 | 사용 불가 |

- 레퍼런스 필드는 `.`을 두 번 써서 접근한다: `r.origin.x = 3;`. 이렇게 객체가 다른 객체를 필드로 가지는 구조를 **포함 관계**(Composition)라고 한다. (실습 클래스2 1번 Circle + Point, 과제 클래스2 4번 Rectangle + Point)
- ⚠ **주의:** `public class MyPoint`와 `public class MyRectangle`을 한 파일에 쓸 수는 없다. 각자 다른 파일(MyPoint.java, MyRectangle.java)에 있다는 뜻으로 읽어야 한다.

---

## 3. 메소드 정의 및 호출

- 메소드는 객체가 제공하는 기능에 이름을 붙인 것이다.
- 그 기능을 구현하는 데 필드 말고 추가로 필요한 데이터는 **인수**로 전달한다.

```java
반환형 메소드명 ( 인수선언1, ..., 인수선언n ) {
    메소드본체;
}
```

```java
class MyTest {
    ...
    int f(int x, double y) { ... }  // 반환되는 값이 없는 경우 void
    ...
}

MyTest ob = new MyTest();
int res = ob.f(3, 4.5);   // 호출
```

- **실인자(actual argument)**: 실인수, 실매개변수(actual parameter). 메소드를 호출할 때 넘겨주는 값이다. → `3`, `4.5`
- **형식인자(formal argument)**: 형식인수, 형식매개변수. 실인수에 대응하는, 메소드 정의 부분에 있는 변수다. → `x`, `y`

```
호출     ob.f( 3 , 4.5 )        ← 실인자
              │    │
정의   int f(int x, double y)   ← 형식인자 (x = 3, y = 4.5 로 복사됨)
```

- 메서드의 결과값을 반환하려면 `return 반환값;`을 쓴다(퀴즈 1번).
- 반환형이 `void`가 아니면 모든 실행 경로에서 `return`으로 값을 돌려줘야 한다. `void` 메소드에서는 `return;`만 써서 중간에 끝낼 수 있다. (과제 클래스1 4번 Stopwatch의 `start()`/`stop()`)

---

## 4. [실습] 학생 성적 클래스 정의하기

- 학생 3명의 이름, 학번, 국어·영어·수학 점수를 `Student` 클래스로 묶는다.
- 과목별 평균과 전체 평균을 계산한다.

```java
// StudentScore.java 파일
public class StudentScore {
    public static void main(String[] args) {
        int korSum = 0, engSum = 0, mathSum = 0;
        double totalSum = 0.0, korAvg, engAvg, mathAvg, totalAvg;
        Student [] students = new Student[3];
        students[0] = new Student();
        students[0].setInfo("bmkim1", 2016001, 70, 80, 90);
        students[1] = new Student();
        students[1].setInfo("bmkim2", 2016002, 60, 70, 80);
        students[2] = new Student();
        students[2].setInfo("bmkim3", 2016003, 50, 60, 70);
        for(int i=0; i < students.length; i++) {
            System.out.println(students[i].getInfo());
            korSum += students[i].kor;
            engSum += students[i].eng;
            mathSum += students[i].math;
            totalSum += students[i].getAverage();
        }
        korAvg = korSum / (double) students.length;
        engAvg = engSum / (double) students.length;
        mathAvg = mathSum / (double) students.length;
        totalAvg = totalSum / (double) students.length;
        System.out.println("국어 평균 : " + korAvg);
        System.out.println("영어 평균 : " + engAvg);
        System.out.println("수학 평균 : " + mathAvg);
        System.out.println("전체 평균 : " + totalAvg);
    }
}

class Student {
    String sname;
    int sid, kor, eng, math;
    void setInfo(String name, int id, int k, int e, int m) {
        sname = name;
        sid = id;
        kor = k; eng = e;
        math = m;
    }
    double getAverage() {
        return (kor + eng + math)/3.0;
    }
    String getInfo() {
        return sname +", "+ sid +", "+ kor +", "+ eng + ", " + math;
    }
}
```

```
bmkim1, 2016001, 70, 80, 90
bmkim2, 2016002, 60, 70, 80
bmkim3, 2016003, 50, 60, 70
국어 평균 : 60.0
영어 평균 : 70.0
수학 평균 : 80.0
전체 평균 : 70.0
```

- `new Student[3]`은 레퍼런스를 담을 **칸 3개**만 만든다. 각 칸은 처음에 `null`이다. `students[0] = new Student();`처럼 칸마다 객체를 따로 만들어 넣어야 한다. 객체를 넣지 않고 `students[0].setInfo(...)`를 부르면 `NullPointerException`이 난다.
- `(kor + eng + math)/3`으로 쓰면 정수 나눗셈이라 소수점이 버려진다. `3.0`이나 `(double)`로 실수 나눗셈을 만든다.
- ⚠ **주의:** public class 이름이 `StudentScore`이면 파일 이름도 `StudentScore.java`여야 한다. `StudentInfo.java`처럼 다른 이름으로 저장하면 컴파일 오류가 난다.
- 이 예제는 7-2(this, static), 7-3(private + getter)에서 차례로 고쳐 나간다.

---

## 더 알아보기: 클래스와 객체를 정확히 구분하기

| 용어 | 뜻 | 비유 |
|---|---|---|
| **클래스** | 객체를 만들기 위한 설계도. 필드(데이터)와 메소드(동작)를 정의한다 | 붕어빵 틀 |
| **객체(인스턴스)** | 클래스로 `new` 해서 메모리(힙)에 만든 실체 | 붕어빵 |
| **참조 변수** | 객체가 있는 곳(참조)을 담는 변수 | 붕어빵을 가리키는 손가락 |
| **필드** | 객체가 가진 데이터. 객체마다 따로 있다 | 각 붕어빵의 속 재료 |
| **메소드** | 객체가 할 수 있는 동작 | |

### `new`가 하는 일

1. 힙에 클래스의 필드를 담을 공간을 만든다.
2. 필드를 **기본값**(0, 0.0, `false`, `null`)으로 초기화한다.
3. 생성자를 실행한다([9-3](../../week09-constructors/1-lecture/9-3-constructors-and-destructors.md#1-생성자)).
4. 만든 객체의 **참조**를 돌려준다. 이 참조를 변수에 저장한다.

### 객체 비교와 출력

- `p == q`는 **같은 객체인지**를 비교한다. 필드 값이 모두 같아도 다른 객체이면 `false`이다.
- 직접 만든 클래스의 `equals()`는 재정의하지 않으면 `==`와 같다. 내용 비교를 원하면 `equals()`를 재정의한다([12-2](../../week12-generics/1-lecture/12-2-collections-iterator-set.md#6-실습-hashset-사용자-정의-객체-중복-제거)).
- `System.out.println(p)`는 `p.toString()`의 결과를 출력한다. 재정의하지 않으면 `Point@1b6d3586`처럼 나오므로 `toString()`을 재정의해 보기 좋게 만든다.

### 객체지향의 핵심: 캡슐화

필드를 `private`으로 숨기고, 필드를 바꾸는 일은 메소드를 통해서만 하게 만든다. 잘못된 값(예: 음수 나이)이 들어가는 것을 메소드 안에서 막을 수 있다([7-3](7-3-access-modifiers-scope-overloading.md)).

---

## 연습문제

**01.** 클래스와 객체의 관계를 설명하고, `Rectangle r = new Rectangle();`에서 `new`가 하는 일을 쓰시오.

<details><summary>풀이</summary>

클래스는 객체를 만들기 위한 설계도이고, 객체는 클래스로 만든 실체(인스턴스)이다. `new`는 힙에 객체를 만들고 필드를 기본값으로 초기화한 뒤 그 참조를 돌려준다. `r`에는 그 참조가 저장된다.

</details>

**02.** 다음 코드의 실행 결과를 쓰시오.

```java
class Point { int x; int y; }

Point p1 = new Point();
Point p2 = p1;
p2.x = 5;
System.out.println(p1.x + " " + p1.y);
```

<details><summary>풀이</summary>

`5 0` — `p2 = p1`은 참조를 복사하므로 같은 객체를 가리킨다. 필드는 기본값 0으로 초기화된다.

</details>

**03.** 필드와 지역 변수의 초기화 차이를 쓰시오.

<details><summary>풀이</summary>

필드는 객체가 만들어질 때 기본값(0, 0.0, `false`, `null`)으로 **자동 초기화**된다. 지역 변수는 자동으로 초기화되지 않아 값을 넣기 전에 쓰면 컴파일 오류이다.

</details>

**04.** 이름(`name`)과 국어 · 영어 · 수학 점수를 필드로 갖고, 평균을 돌려주는 `average()` 메소드가 있는 `Student` 클래스를 작성하시오.

<details><summary>풀이</summary>

```java
class Student {
    String name;
    int kor, eng, math;

    double average() {
        return (kor + eng + math) / 3.0;
    }
}
```

</details>

---

[🏠 7주차 학습 가이드](../README.md) · **[📖 강의 노트](7-1-class-definition-fields-methods.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 7주차 학습 가이드: 클래스](../README.md) · 다음: [7-2. 클래스 2: this 키워드 · 정적 필드 · 정적 메소드 ▶](7-2-this-static-fields-static-methods.md)
