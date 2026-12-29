# 9주차 퀴즈

[🏠 9주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/9-1-date-and-time.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 9주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [9주차 실습 ▶](../3-practice/README.md)

| 파일 | 내용 |
|---|---|
| [ConstructorQuiz.java](#생성자와-소멸자-생성자--소멸자--오버로딩--this--복사-생성자) | 생성자와 소멸자 개념, 오버로딩 규칙, 1번 Cat 코드의 오류 4가지 고치기(⚠ `void Cat()`은 일반 메소드, JDK 25), 생성자와 getter / setter의 차이(추가 질문), 2번 Dog(⚠ `String`은 대문자), 3번 Cube 복사 생성자(⚠ 부피는 side³) |

---

## 생성자와 소멸자 (생성자 · 소멸자 · 오버로딩 · this() · 복사 생성자)

`9강 퀴즈` · 📄 [`ConstructorQuiz.java`](ConstructorQuiz.java)

| 문제 | 메소드 |
|---|---|
| 0. 생성자와 소멸자의 개념, 메소드 중복정의(오버로딩) | `concept()` |
| 1. 다음 코드(Main + Cat)에 존재하는 모든 오류를 수정하라. | `q1()` |
| 1. (추가 질문) 생성자와 게터 / 세터의 차이, 왜 세터가 따로 필요한가 | `q1Extra()` |
| 2. Dog 클래스: private / public 필드, 생성자 중복 정의, getter / setter | `q2()` |
| 3. Cube 클래스: 일반 생성자 + 복사 생성자, 부피 계산 | `q3()` |

- 퀴즈 문제지(hwp)의 문항 본문은 자료에 남아 있지 않아서, 필기와 답안 코드를 보고 문항을 정리하였다.
- 한 파일 안에서 실행하려고 문제의 클래스들을 아래쪽에 public 없이 넣었다. 이름이 겹치는 것은 바꾸었다(1번 Cat → Cat1, 1번 추가 Cat → CatGS).
- 각 문제에는 정답과 해설을 적고, 헷갈리기 쉬운 오답은 ⚠ **주의**로 표시하였다.

**실행 결과**

```text
===== 0 =====
println(10) / println("열") / println(10.5) → 10 / 열 / 10.5
===== 1 =====
cat1 : 영순이, 50, MAX_WEIGHT = 100
cat2 : 바둑이, 0
cat3 : 거북이, 40
===== 1 (추가) =====
3
4
-1 은 무시됨 → 4
===== 2 =====
이 름 : null
품 종 : null
나 이 : 0
이 름 : 별
품 종 : null
나 이 : 6
이 름 : 은비
품 종 : 말티즈
나 이 : 3
이 름 : 강아지
품 종 : 요크셔테리어
나 이 : 1
이 름 : 별
품 종 : 말티즈
나 이 : 6
이 름 : 은비
품 종 : 말티즈
나 이 : 3
===== 3 =====
c1의 한변의 길이 : 20
c1의 부      피 : 8000
c2의 한변의 길이 : 20
c2의 부      피 : 8000
```

## 0. 생성자와 소멸자, 오버로딩

객체가 생성될 때는 생성자, 객체가 소멸될 때는 소멸자가 호출된다. 자바에서는 소멸 시점을 가비지 컬렉터가 결정하며, 이때 파이널라이즈(finalize)가 호출된다.

메소드를 여러 형태로 제공해 주는 것을 중복정의(overloading)라고 한다. 파라미터의 개수나 타입을 다르게 한다. 핵심 규칙은 다음과 같다.

- 메소드 이름이 완전히 같아야 한다.
- 파라미터의 개수, 타입(자료형), 순서 중 하나 이상이 반드시 달라야 한다.
- 반환(return) 타입만 다르게 설정하는 것은 오버로딩으로 인정되지 않는다.
  ```java
  int  sum(int a, int b)
  long sum(int a, int b)   // ❌ 컴파일 오류 : 반환형만 다름 (method sum(int,int) is already defined)
  ```
- 도입 장점: 가장 대표적인 예가 `System.out.println()`이다. 오버로딩이 없다면 숫자, 문자, 문자열을 출력할 때마다 `printlnInt()`, `printlnString()`처럼 각기 다른 이름을 외워야 한다. 오버로딩 덕분에 `println()` 하나만 기억하고 값을 넘기면 컴파일러가 알맞은 메소드를 찾아 실행해 주므로 가독성과 편의성이 크게 좋아진다.

생성자도 메소드처럼 오버로딩할 수 있다(`Cat()`, `Cat(String)`, `Cat(String, int)` ...). 소멸자의 자세한 내용과 finalize가 deprecated된 점은 1-lecture/9-3 7절과 1-lecture/code/FinalizeTest.java에 정리하였다.

<!-- code: ConstructorQuiz.java#concept -->
```java
// 0. 생성자와 소멸자, 오버로딩
static void concept() {
    // println 은 println(int), println(String), println(double) ... 로 오버로딩되어 있다
    System.out.print("println(10) / println(\"열\") / println(10.5) → ");
    System.out.print(10);
    System.out.print(" / ");
    System.out.print("열");
    System.out.print(" / ");
    System.out.println(10.5);
}
```
<!-- /code -->

## 1. 다음 코드에 존재하는 모든 오류를 수정하라.

```java
public class Main {
    public static void main(String[] args) {
        Cat cat1 = new Cat();
        Cat cat2 = new Cat("바둑이");
        Cat cat3 = new Cat("거북이", 40);
    }
}
public class Cat {
    private static int MAX_WEIGHT;
    int weight;
    String name;
    void Cat() {
        MAX_WEIGHT = 100;
        this("영순이", 50);
    }
}
```

| 번호 | 오류 | 수정 |
|---|---|---|
| ① | 접근 제어자: 하나의 .java 파일에는 public class가 하나만 있어야 한다. | Cat의 public 제거 |
| ② | 생성자의 반환형: 생성자에는 반환형을 쓰지 않는다. | void 제거 |
| ③ | this()의 위치: 다른 생성자를 호출하는 `this(...)`는 반드시 생성자의 첫 줄에 와야 한다. | `MAX_WEIGHT = 100` 위로 이동 |
| ④ | 정의되지 않은 생성자: `Cat(String)`, `Cat(String, int)`가 정의되어 있지 않다. | 추가 |

- `MAX_WEIGHT`는 static이므로 생성자에서 대입하면 객체를 만들 때마다 덮어쓴다. 한 번만 초기화하려면 선언과 함께(`= 100`) 또는 `static { MAX_WEIGHT = 100; }` 블록을 쓴다(9-3 6절, FieldInitTest.java).
- 아래 Cat1은 고친 코드에서 `Cat(String)`도 `this(...)`로 연결하고, 출력용 메소드를 덧붙였다. 처음 고친 형태는 `Cat(String name) { this.name = name; }`이며 결과는 같다(weight는 기본값 0).

> ⚠ **주의:** ②를 정확히 말하면 `void Cat()`은 "문법 오류"가 아니라 이름이 클래스와 같은 "일반 메소드"이다. 그래서 실제로 나는 오류는 그 메소드 안의 `this(...)`이다(`error: explicit constructor invocation may only appear within a constructor body`). 그리고 생성자가 하나도 없으므로 기본 생성자 `Cat()`만 자동으로 생기고, `new Cat("바둑이")` 등은 `error: constructor Cat in class Cat cannot be applied to given types;`가 된다.

> ⚠ **주의:** ③은 JDK 25(JEP 513)부터 `this(...)` 앞에 this를 쓰지 않는 문장이 허용된다. `MAX_WEIGHT`는 static 필드(객체가 아니라 클래스 소속)라서 `MAX_WEIGHT = 100; this("영순이", 50);` 순서도 JDK 25에서는 컴파일된다(JDK 21: flexible constructors is not supported in -source 21). 시험은 수업 기준이므로 "this()는 첫 줄"로 답한다.

<!-- code: ConstructorQuiz.java#q1 -->
```java
// 1. 다음 코드에 존재하는 모든 오류를 수정하라.
static void q1() {
    Cat1 cat1 = new Cat1();
    Cat1 cat2 = new Cat1("바둑이");
    Cat1 cat3 = new Cat1("거북이", 40);
    System.out.println("cat1 : " + cat1.name + ", " + cat1.weight + ", MAX_WEIGHT = " + Cat1.getMaxWeight());
    System.out.println("cat2 : " + cat2.name + ", " + cat2.weight);
    System.out.println("cat3 : " + cat3.name + ", " + cat3.weight);
}
```
<!-- /code -->

## 1. (추가) 추가 질문 : 생성자와 게터 세터의 차이

생성자는 객체가 처음 만들어질 때 "딱 한 번" 초기 상태를 세팅하고, 게터 / 세터는 객체가 만들어진 "이후 필요할 때마다" 값을 안전하게 읽거나 수정한다.

| 구분 | 작동 시점 | 목적 |
|---|---|---|
| 생성자 (탄생 / 초기화) | new로 객체를 만들 때 단 한 번 호출 | 객체가 반드시 가져야 할 초기값을 강제로 넣어 준다 |
| 게터 / 세터 (접근 / 수정) | 객체가 만들어진 뒤 언제든지 호출 | private 필드에 접근하는 합법적인 통로. 세터 안의 조건문으로 잘못된 값(예: 음수 나이)을 막는다 |

실제 사용 흐름은 다음과 같다.

```java
Cat myCat = new Cat("나비", 3);          // 생성자 : 태어날 때 이름과 몸무게 설정
System.out.println(myCat.getWeight());   // 3 출력
myCat.setWeight(4);                      // 세터 : 나중에 몸무게 변경
```

### 생성자로 초기화할 수 있는데 왜 세터가 따로 필요한가

생성자는 "초기 상태"만 정할 수 있기 때문이다.

- **상태 변화(업데이트):** 데스크톱을 조립할 때 RAM을 48GB로 정하는 것은 생성자의 일이다. 나중에 RAM을 바꾸고 싶을 때 PC를 새로 사는(= 객체를 새로 만드는) 대신 부품만 교체하는 것이 세터이다. 게임 캐릭터의 레벨 업, HP 감소도 세터로 처리한다.
- **유효성 검사 유지:** 값이 바뀔 때마다 검사해야 한다(예: HP는 0 아래로 내려가지 않게).
- **선택적 유연성:** 절대 바뀌면 안 되는 데이터(주민등록번호, 계정 생성일)는 세터를 만들지 않고 생성자로만 값을 넣는다. 이것이 읽기 전용 필드이다. 9-3의 final 필드(생성자에서 초기화)로 만들면 컴파일러가 이를 보장해 준다.

<!-- code: ConstructorQuiz.java#q1Extra -->
```java
// 1. (추가) 추가 질문 : 생성자와 게터 세터의 차이
static void q1Extra() {
    CatGS myCat = new CatGS("나비", 3);
    System.out.println(myCat.getWeight());   // 3 출력
    myCat.setWeight(4);
    System.out.println(myCat.getWeight());   // 4 출력
    myCat.setWeight(-1);                     // 0 이하 → 무시
    System.out.println("-1 은 무시됨 → " + myCat.getWeight());
}
```
<!-- /code -->

## 2. Dog 클래스를 작성하시오.

- 이름(name): 전용 멤버, 품종(breed): 공용 멤버(예: "요크셔테리어", "푸들", "말티즈"), 나이(age): 전용 멤버
- 생성자: `Dog(string name, int age)`, `Dog(string name, string breed, int age)`
- 주어지지 않은 데이터는 0으로 초기화한다.

```java
// main
Dog d1 = new Dog, d2 = new Dog("별", 6), d3 = new Dog("은비", "말티즈", 3);
// (d1, d2, d3 출력)
d1.setName("강아지"); d1.setAge(1); d1.setBreed("요크셔테리어");
d2.setBreed("말티즈");
// (d1, d2, d3 출력)
```

전용은 private, 공용은 public이다. 생성자는 다음과 같이 연결한다. 모든 필드에 getter / setter를 둔다.

```java
Dog() { this(null, null, 0); }
Dog(String name, int age) { this(name, null, age); }
Dog(String name, String breed, int age) { ... }   // 실제 초기화
```

- "0으로 초기화"는 int는 0, String은 null(레퍼런스의 기본값)이 된다. ""로 하고 싶으면 `this("", "", 0)`으로 쓴다.
- breed는 public이라 `d2.breed = "말티즈"`처럼 직접 바꿀 수도 있지만, 문제의 main은 setBreed를 쓴다.

> ⚠ **주의:** C++ 습관대로 쓰면 자바에서는 오류이다(문제 코드에 섞여 있던 부분). `string`이 아니라 `String`(자바의 문자열 클래스는 대문자 S)이고, `new Dog,`가 아니라 `new Dog();`이다(자바는 괄호를 생략할 수 없고, 변수마다 Dog를 선언한다). 그리고 `new Dog()`를 쓰려면 매개변수 없는 생성자 `Dog()`도 만들어야 한다. 생성자를 하나라도 만들면 기본 생성자는 생기지 않는다.

<!-- code: ConstructorQuiz.java#q2 -->
```java
// 2. Dog 클래스를 작성하시오.
static void q2() {
    Dog d1 = new Dog(), d2 = new Dog("별", 6), d3 = new Dog("은비", "말티즈", 3);
    System.out.println("------------------------");
    d1.print();
    d2.print();
    d3.print();

    d1.setName("강아지");
    d1.setAge(1);
    d1.setBreed("요크셔테리어");
    d2.setBreed("말티즈");
    d1.print();
    d2.print();
    d3.print();
}
```
<!-- /code -->

## 3. Cube 클래스를 작성하시오. (한 변의 길이 side, 부피 getVolume, 일반 생성자와 복사 생성자)

```java
// main
Cube c1 = new Cube(20), c2 = new Cube(c1);
System.out.println("c1의 한변의 길이 : " + c1.getSide());
System.out.println("c1의 부      피 : " + c1.getVolume());
System.out.println("c1의 한변의 길이 : " + c1.getSide());   // ⚠
System.out.println("c1의 부      피 : " + c1.getVolume());  // ⚠
```

이 문제의 핵심은 일반 int 생성자와 복사 생성자 `Cube(Cube c)`의 오버로딩이다.

```java
Cube(Cube c) { this.side = c.side; }
getVolume() { return side * side * side; }
```

- 부피는 새로운 필드로 정의할 필요가 없다. 한 변의 길이로 계산할 수 있기 때문이다. 필드로 두면 side를 바꿀 때 두 값이 어긋날 수 있으므로, 필요할 때 계산하면 항상 정확하다.
- 복사 생성자는 같은 클래스의 객체를 받아 그 값을 복사한 "새" 객체를 만든다. `c2 = c1`(레퍼런스 복사, 같은 객체)과 다르게 c2는 독립된 객체라 c1을 바꿔도 c2는 그대로이다.
- `Cube(Cube c) { this(c.side); }`처럼 `this(...)`로 연결해도 된다. `c.side`는 private이지만 같은 클래스 안이라 접근할 수 있다(7강 실습 ComplexTest).

> ⚠ **주의:** 정육면체의 부피는 side x side x side(side³)이다. "한 변의 길이 x 한 변의 길이"는 넓이(side²)이다. 20 x 20 x 20 = 8000이 실행 결과와 맞다(20 x 20 = 400이면 틀린다).

> ⚠ **주의:** 문제의 main 아래 두 줄은 c2를 출력해야 하는데 c1으로 되어 있다. 복사해서 붙여 넣은 뒤 이름을 바꾸지 않기 쉽다. 아래 코드는 c2로 고쳤다.

<!-- code: ConstructorQuiz.java#q3,Cat1,Cat1,Cat1,getMaxWeight,CatGS,getWeight,setWeight,Dog,Dog,Dog,print,Cube,Cube,getSide,getVolume -->
```java
// 3. Cube 클래스를 작성하시오. (한 변의 길이 side, 부피 getVolume, 일반 생성자와 복사 생성자)
static void q3() {
    Cube c1 = new Cube(20), c2 = new Cube(c1);
    System.out.println("c1의 한변의 길이 : " + c1.getSide());
    System.out.println("c1의 부      피 : " + c1.getVolume());
    System.out.println("c2의 한변의 길이 : " + c2.getSide());
    System.out.println("c2의 부      피 : " + c2.getVolume());
}

/** 1번 : 오류를 고친 Cat (원래 이름 Cat) */
class Cat1 {                         // ① public 제거
    private static int MAX_WEIGHT;
    int weight;
    String name;

    Cat1() {                         // ② void 제거 → 생성자
        this("영순이", 50);          // ③ 첫 줄로 이동
        MAX_WEIGHT = 100;
    }

    Cat1(String name) {              // ④ 추가
        this(name, 0);
    }

    Cat1(String name, int weight) {  // ④ 추가
        this.name = name;
        this.weight = weight;
    }

    static int getMaxWeight() {      // 💡 확인용
        return MAX_WEIGHT;
    }
}

/** 1번 : 오류를 고친 Cat (원래 이름 Cat) */
class Cat1 {                         // ① public 제거
    private static int MAX_WEIGHT;
    int weight;
    String name;

    Cat1() {                         // ② void 제거 → 생성자
        this("영순이", 50);          // ③ 첫 줄로 이동
        MAX_WEIGHT = 100;
    }

    Cat1(String name) {              // ④ 추가
        this(name, 0);
    }

    Cat1(String name, int weight) {  // ④ 추가
        this.name = name;
        this.weight = weight;
    }

    static int getMaxWeight() {      // 💡 확인용
        return MAX_WEIGHT;
    }
}

/** 1번 : 오류를 고친 Cat (원래 이름 Cat) */
class Cat1 {                         // ① public 제거
    private static int MAX_WEIGHT;
    int weight;
    String name;

    Cat1() {                         // ② void 제거 → 생성자
        this("영순이", 50);          // ③ 첫 줄로 이동
        MAX_WEIGHT = 100;
    }

    Cat1(String name) {              // ④ 추가
        this(name, 0);
    }

    Cat1(String name, int weight) {  // ④ 추가
        this.name = name;
        this.weight = weight;
    }

    static int getMaxWeight() {      // 💡 확인용
        return MAX_WEIGHT;
    }
}

static int getMaxWeight() {      // 💡 확인용
    return MAX_WEIGHT;
}

/** 1번 추가 : 생성자 vs 게터 / 세터 (예시 코드, 원래 이름 Cat) */
class CatGS {
    private String name;
    private int weight;

    // 1. 생성자: 태어날 때(객체 생성 시) 이름과 몸무게를 필수로 정하도록 강제함
    public CatGS(String name, int weight) {
        this.name = name;
        this.weight = weight;
    }

    // 2. Getter: 현재 몸무게를 읽어갈 수 있는 출입구
    public int getWeight() {
        return weight;
    }

    // 3. Setter: 몸무게를 수정할 수 있는 출입구 (안전 검사 포함)
    public void setWeight(int weight) {
        if (weight > 0) {            // 몸무게가 0 이하가 되는 논리적 오류 방지
            this.weight = weight;
        }
    }
}

// 2. Getter: 현재 몸무게를 읽어갈 수 있는 출입구
public int getWeight() {
    return weight;
}

// 3. Setter: 몸무게를 수정할 수 있는 출입구 (안전 검사 포함)
public void setWeight(int weight) {
    if (weight > 0) {            // 몸무게가 0 이하가 되는 논리적 오류 방지
        this.weight = weight;
    }
}

/** 2번 */
class Dog {
    private String name;             // 전용 멤버
    public String breed;             // 공용 멤버
    private int age;                 // 전용 멤버

    Dog() {
        this(null, null, 0);         // 주어지지 않은 데이터는 0(기본값)으로
    }

    Dog(String name, int age) {
        this(name, null, age);
    }

    Dog(String name, String breed, int age) {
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

    void print() {
        System.out.println("이 름 : " + name);
        System.out.println("품 종 : " + breed);
        System.out.println("나 이 : " + age);
        System.out.println("------------------------");
    }
}

/** 2번 */
class Dog {
    private String name;             // 전용 멤버
    public String breed;             // 공용 멤버
    private int age;                 // 전용 멤버

    Dog() {
        this(null, null, 0);         // 주어지지 않은 데이터는 0(기본값)으로
    }

    Dog(String name, int age) {
        this(name, null, age);
    }

    Dog(String name, String breed, int age) {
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

    void print() {
        System.out.println("이 름 : " + name);
        System.out.println("품 종 : " + breed);
        System.out.println("나 이 : " + age);
        System.out.println("------------------------");
    }
}

/** 2번 */
class Dog {
    private String name;             // 전용 멤버
    public String breed;             // 공용 멤버
    private int age;                 // 전용 멤버

    Dog() {
        this(null, null, 0);         // 주어지지 않은 데이터는 0(기본값)으로
    }

    Dog(String name, int age) {
        this(name, null, age);
    }

    Dog(String name, String breed, int age) {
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

    void print() {
        System.out.println("이 름 : " + name);
        System.out.println("품 종 : " + breed);
        System.out.println("나 이 : " + age);
        System.out.println("------------------------");
    }
}

void print() {
    System.out.println("이 름 : " + name);
    System.out.println("품 종 : " + breed);
    System.out.println("나 이 : " + age);
    System.out.println("------------------------");
}

/** 3번 */
class Cube {
    private int side;                // 부피는 필드로 두지 않음

    Cube(int side) {                 // 일반 생성자
        this.side = side;
    }

    Cube(Cube c) {                   // 복사 생성자
        this.side = c.side;
    }

    int getSide() {
        return side;
    }

    int getVolume() {
        return side * side * side;   // 정육면체의 부피 = side³
    }
}

/** 3번 */
class Cube {
    private int side;                // 부피는 필드로 두지 않음

    Cube(int side) {                 // 일반 생성자
        this.side = side;
    }

    Cube(Cube c) {                   // 복사 생성자
        this.side = c.side;
    }

    int getSide() {
        return side;
    }

    int getVolume() {
        return side * side * side;   // 정육면체의 부피 = side³
    }
}

int getSide() {
    return side;
}

int getVolume() {
    return side * side * side;   // 정육면체의 부피 = side³
}
```
<!-- /code -->

## main과 문제에 쓰인 클래스

<!-- code: ConstructorQuiz.java#main,Cat1,CatGS,Dog,Cube -->
```java
public static void main(String[] args) {
    System.out.println("===== 0 =====");
    concept();
    System.out.println("===== 1 =====");
    q1();
    System.out.println("===== 1 (추가) =====");
    q1Extra();
    System.out.println("===== 2 =====");
    q2();
    System.out.println("===== 3 =====");
    q3();
}

/** 1번 : 오류를 고친 Cat (원래 이름 Cat) */
class Cat1 {                         // ① public 제거
    private static int MAX_WEIGHT;
    int weight;
    String name;

    Cat1() {                         // ② void 제거 → 생성자
        this("영순이", 50);          // ③ 첫 줄로 이동
        MAX_WEIGHT = 100;
    }

    Cat1(String name) {              // ④ 추가
        this(name, 0);
    }

    Cat1(String name, int weight) {  // ④ 추가
        this.name = name;
        this.weight = weight;
    }

    static int getMaxWeight() {      // 💡 확인용
        return MAX_WEIGHT;
    }
}

/** 1번 추가 : 생성자 vs 게터 / 세터 (예시 코드, 원래 이름 Cat) */
class CatGS {
    private String name;
    private int weight;

    // 1. 생성자: 태어날 때(객체 생성 시) 이름과 몸무게를 필수로 정하도록 강제함
    public CatGS(String name, int weight) {
        this.name = name;
        this.weight = weight;
    }

    // 2. Getter: 현재 몸무게를 읽어갈 수 있는 출입구
    public int getWeight() {
        return weight;
    }

    // 3. Setter: 몸무게를 수정할 수 있는 출입구 (안전 검사 포함)
    public void setWeight(int weight) {
        if (weight > 0) {            // 몸무게가 0 이하가 되는 논리적 오류 방지
            this.weight = weight;
        }
    }
}

/** 2번 */
class Dog {
    private String name;             // 전용 멤버
    public String breed;             // 공용 멤버
    private int age;                 // 전용 멤버

    Dog() {
        this(null, null, 0);         // 주어지지 않은 데이터는 0(기본값)으로
    }

    Dog(String name, int age) {
        this(name, null, age);
    }

    Dog(String name, String breed, int age) {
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

    void print() {
        System.out.println("이 름 : " + name);
        System.out.println("품 종 : " + breed);
        System.out.println("나 이 : " + age);
        System.out.println("------------------------");
    }
}

/** 3번 */
class Cube {
    private int side;                // 부피는 필드로 두지 않음

    Cube(int side) {                 // 일반 생성자
        this.side = side;
    }

    Cube(Cube c) {                   // 복사 생성자
        this.side = c.side;
    }

    int getSide() {
        return side;
    }

    int getVolume() {
        return side * side * side;   // 정육면체의 부피 = side³
    }
}
```
<!-- /code -->

---

[🏠 9주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/9-1-date-and-time.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 9주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [9주차 실습 ▶](../3-practice/README.md)
