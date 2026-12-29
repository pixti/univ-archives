# 12주차 과제 · collections1

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/collections1/README.md) · **[📮 과제](README.md)**

[◀ 12주차 실습 · collections2](../../3-practice/collections2/README.md) · 다음: [12주차 과제 · collections2 ▶](../collections2/README.md)

| 파일 | 내용 |
|---|---|
| [PairTest.java](#1-두-개의-수를-저장하는-pairt-u) | 1. 두 개의 수를 저장하는 `Pair<T, U>` (타입 매개변수 2개, ⚠ `Pair<Double, Integer>(6, 8)`은 오류) |
| [SetTest.java](#2-집합을-구현하는-지네릭-클래스-sett) | 2. 집합을 구현하는 지네릭 클래스 `Set<T>` (중복 검사 `add()`, 배열 확장, ⚠ `equals()`, `java.util.Set`과 이름 충돌) |
| [HashSetAssignment.java](#3-hashset-과제-a--e) | 3. HashSet 과제 (a) \~ (e): `clone()`(⚠ 복제본의 출력 순서) · `toArray()` · `contains()` · `retainAll()`(집합 연산) · `clear()` |
| [ArrayListAssignment.java](#4-arraylist-과제-a--f) | 4. ArrayList 과제 (a) \~ (f): `get()` · `set()`(⚠ `add(index, x)`와 차이) · `remove()`(⚠ `Integer` 리스트) · `Collections.sort()` · `subList()`(⚠ 원본의 창) · `addAll()` |

원래 이클립스에서 `Test2` 클래스로 작성했던 코드이다. 같은 폴더의 문제들이 모두 `Test2`라서 문제에 맞는 이름(`PairTest` 등)으로 바꾸었다.

---

## 1. 두 개의 수를 저장하는 `Pair<T, U>`

`12강 과제` · 📄 [`PairTest.java`](PairTest.java)

**문제:** 두 개의 수를 저장하고 있는 Pair라는 클래스 템플릿 형태로 작성하여 보자.

```java
import java.io.*;

public class Test2 {
    public static void main(String[] args) {
        Pair<Integer,Integer> p1 = new Pair<Integer, Integer>(1,2);
        Pair<Integer,Double> p2 = new Pair<Integer,Double>(3,4.5);
        Pair<Double,Integer> p3 = new Pair<Double,Integer>(6.7,8);
        Pair<Double,Double> p4 = new Pair<Double,Double>(9.1,2.3);

        System.out.println(p1.getFirst() + " , "+p1.getSecond());
        System.out.println(p2.getFirst()+" , "+p2.getSecond());
        System.out.println(p3.getFirst()+" , "+p3.getSecond());
        System.out.println(p4.getFirst()+" , "+p4.getSecond());
    }
}
```

<!-- code: PairTest.java -->
```java
public class PairTest {
    public static void main(String[] args) {
        Pair<Integer, Integer> p1 = new Pair<Integer, Integer>(1, 2);
        Pair<Integer, Double>  p2 = new Pair<Integer, Double>(3, 4.5);
        Pair<Double, Integer>  p3 = new Pair<Double, Integer>(6.7, 8);
        Pair<Double, Double>   p4 = new Pair<Double, Double>(9.1, 2.3);

        System.out.println(p1.getFirst() + " , " + p1.getSecond());
        System.out.println(p2.getFirst() + " , " + p2.getSecond());
        System.out.println(p3.getFirst() + " , " + p3.getSecond());
        System.out.println(p4.getFirst() + " , " + p4.getSecond());

        // Pair<Double, Integer> bad = new Pair<Double, Integer>(6, 8);   // ❌ 컴파일 오류 : int 는 Double 로 박싱되지 않는다
        NumberPair<Integer, Double> np = new NumberPair<>(3, 4.5);         // 💡 다이아몬드 연산자, 숫자만 받는 Pair
        System.out.println("NumberPair 합 : " + np.sum());
    }
}

// 첫 번째 값과 두 번째 값의 타입이 다를 수 있으므로 타입 매개변수 2 개
class Pair<T, U> {
    private T first;
    private U second;

    public Pair(T first, U second) {
        this.first = first;
        this.second = second;
    }

    public T getFirst() {
        return first;
    }

    public U getSecond() {
        return second;
    }

    public void setFirst(T first) {
        this.first = first;
    }

    public void setSecond(U second) {
        this.second = second;
    }
}

// 💡 (심화) "수"만 받도록 제한하기 : 바운디드 타입
class NumberPair<T extends Number, U extends Number> {
    private T first;
    private U second;

    public NumberPair(T first, U second) {
        this.first = first;
        this.second = second;
    }

    public double sum() {
        return first.doubleValue() + second.doubleValue();   // Number 의 메소드를 쓸 수 있다
    }
}
```
<!-- /code -->

**실행 결과**

```text
1 , 2
3 , 4.5
6.7 , 8
9.1 , 2.3
NumberPair 합 : 7.5
```

마지막 줄은 💡 (심화) 바운디드 타입을 확인하려고 덧붙인 것이다. 문제의 `import java.io.*;`는 쓰지 않는 import라서 이클립스에서 노란 경고가 표시된다. 이 파일에서는 뺐다.

### 1. 문제에서 필요한 것 찾기

`main`을 보면 `Pair` 클래스가 갖춰야 할 조건이 나온다.

| main의 코드 | Pair에 필요한 것 |
|---|---|
| `Pair<Integer, Double>` | 타입 매개변수가 2개 필요 (`<T, U>`) |
| `new Pair<...>(3, 4.5)` | 값 두 개를 받는 생성자 |
| `p1.getFirst()` | 첫 번째 값을 돌려주는 메소드 |
| `p1.getSecond()` | 두 번째 값을 돌려주는 메소드 |

- **왜 타입 매개변수가 2개여야 하나?** `Pair<Integer, Double>`, `Pair<Double, Integer>`처럼 **첫 번째 값과 두 번째 값의 타입이 서로 다를 수 있다.** 그래서 `Pair<T>` 하나로는 안 되고, `Pair<T, U>`처럼 따로 정해야 한다.
- **클래스 배치:** 한 `.java` 파일 안에 `public` 클래스는 **하나만** 둘 수 있고, 그 이름이 파일 이름과 같아야 한다. 그래서 `Test2`(이 파일에서는 `PairTest`)만 `public`으로 두고, `Pair`는 `public` 없이 `class Pair<T, U>`로 쓴다.

### 2. 핵심 개념

**① 지네릭 = 자바의 "클래스 템플릿"** — C++의 템플릿처럼, **타입을 나중에 정할 수 있게 비워 두는 기능**이다. → 강의 노트 [12-1](../../1-lecture/12-1-generic-classes-methods-wildcards.md)

```java
class Pair<T, U> { ... }   // T, U 는 아직 정해지지 않은 타입
```

- `T`, `U`는 **타입 매개변수**라고 하며, 아무 이름이나 써도 된다. 관례적으로 T(Type), E(Element), K(Key), V(Value)를 많이 쓴다.
- 객체를 만들 때 실제 타입을 넣으면 그 타입으로 정해진다(`Pair<Integer, Double>` → T = Integer, U = Double).
- 지네릭을 쓰지 않으면 `IntIntPair`, `IntDoublePair`, `DoubleIntPair`, `DoubleDoublePair`처럼 클래스를 4개 만들어야 한다. 지네릭 덕분에 **클래스 하나로 모든 조합**을 처리할 수 있다.

**② 왜 `int`가 아니라 `Integer`인가? (래퍼 클래스)** — 지네릭의 타입 매개변수에는 **객체 타입**(참조형)만 넣을 수 있다. `Pair<int, double> p;`는 컴파일 오류이고 `Pair<Integer, Double> p;`처럼 쓴다(`int` → `Integer`, `double` → `Double`, `char` → `Character`, `boolean` → `Boolean`).

**③ 오토박싱** — `new Pair<Integer, Double>(3, 4.5)`에서 `3`은 `int`, `4.5`는 `double`인데도 오류가 나지 않는다. 컴파일러가 **자동으로** `Integer.valueOf(3)`, `Double.valueOf(4.5)`로 바꿔 주기 때문이다(오토박싱). 반대로 객체를 기본형으로 꺼내는 것은 언박싱이다.

> ⚠ **자주 하는 실수:** `new Pair<Double, Integer>(6, 8);`은 컴파일 오류이다. `6`은 `int`라서 `Integer`로만 박싱되고, `Double`로는 자동 변환되지 않는다(퀴즈 2번의 `max(6, 3.52)`와 같은 이유). 그래서 문제에서도 `6.7`처럼 실수로 넣은 것이다. `Double`에는 `6.0`처럼 소수점을 붙여야 한다.

**④ 문자열 연결과 출력** — `p1.getFirst() + " , " + p1.getSecond()`처럼 `+` 연산 중에 문자열이 끼어 있으면 나머지 값은 자동으로 `toString()`이 호출되어 문자열로 바뀐다(`Integer 1` → `"1"`, `Double 4.5` → `"4.5"`). 그래서 결과는 `"1 , 2"`, `"3 , 4.5"` …가 된다.

**⑤ 캡슐화 (private + getter)** — 필드를 `private`으로 숨기고 `getFirst()`, `getSecond()`로만 꺼내게 하는 것이 객체지향의 캡슐화 원칙이다(7강). 외부에서 `p1.first`처럼 직접 접근하지 못하게 막는다.

**⑥ (심화) "수"만 받도록 제한하기: 바운디드 타입** — 문제에서 "두 개의 **수**"라고 했으니, 숫자 타입만 허용하도록 제한할 수도 있다(`NumberPair`).

```java
class Pair<T extends Number, U extends Number> { ... }
```

- `Integer`, `Double`, `Long` 등은 모두 `Number`의 자식 클래스라서 허용된다. `Pair<String, Integer>`처럼 숫자가 아닌 타입은 컴파일 오류가 난다.
- 이렇게 하면 `first.doubleValue() + second.doubleValue()`처럼 숫자 연산 메소드도 쓸 수 있다.
- 정답 코드의 `class Pair<T, U>`를 위처럼 바꿔도 `main`은 그대로 동작한다.

**⑦ (참고) 다이아몬드 연산자 `<>`** — Java 7부터는 `Pair<Integer, Double> p2 = new Pair<>(3, 4.5);`처럼 오른쪽 타입을 생략할 수 있다. 오른쪽 타입은 컴파일러가 왼쪽을 보고 추론한다.

## 2. 집합을 구현하는 지네릭 클래스 `Set<T>`

`12강 과제` · 📄 [`SetTest.java`](SetTest.java)

**문제:** 집합을 구현하는 클래스 Set을 작성하여 보자. 집합에서는 모든 데이터가 유일하여야 한다. 따라서 집합에 데이터를 추가하는 `add()` 메서드는 이미 집합에 동일한 데이터가 존재하는지를 검사하여야 한다. 다양한 타입에 대하여 동작하도록 지네릭 클래스로 정의하여 보자.

```text
실행 결과 :
1. ADD   2.PRINT   3.EXIT
1
Input Data : 5
1. ADD   2.PRINT   3.EXIT
1
Input Data : 3
1. ADD   2.PRINT   3.EXIT
2
Set = [ 5 3 ]
1. ADD   2.PRINT   3.EXIT
3
종료!!!
```

<!-- code: SetTest.java -->
```java
import java.util.Scanner;

public class SetTest {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Set<Integer> set = new Set<>();

        while (true) {
            System.out.println("1. ADD   2.PRINT   3.EXIT");
            int menu = sc.nextInt();

            switch (menu) {
                case 1:
                    System.out.print("Input Data : ");
                    int value = sc.nextInt();
                    if (!set.add(value)) {               // int → Integer 자동 박싱
                        System.out.println("이미 존재하는 데이터입니다.");
                    }
                    break;
                case 2:
                    set.print();
                    break;
                case 3:
                    System.out.println("종료!!!");
                    sc.close();
                    return;                              // break 는 switch 만 빠져나오므로 return 으로 main 종료
                default:
                    System.out.println("잘못된 메뉴입니다.");
            }
        }
    }
}

// 집합 : 모든 데이터가 유일해야 한다 (⚠ java.util.Set 과 이름이 같으므로 import java.util.*; 는 피한다)
class Set<T> {
    private T[] data;
    private int size;

    @SuppressWarnings("unchecked")
    public Set(int capacity) {
        data = (T[]) new Object[capacity];               // new T[capacity] 는 불가능 (타입 소거)
        size = 0;
    }

    public Set() {
        this(10);
    }

    public boolean contains(T item) {
        for (int i = 0; i < size; i++) {
            if (data[i].equals(item)) {                  // == 가 아니라 equals()
                return true;
            }
        }
        return false;
    }

    public boolean add(T item) {
        if (item == null) {
            return false;
        }
        if (contains(item)) {                            // 이미 있으면 추가하지 않는다
            return false;
        }
        if (size == data.length) {                       // 배열이 꽉 차면 2 배로 늘린다
            grow();
        }
        data[size++] = item;
        return true;
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        T[] newData = (T[]) new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newData[i] = data[i];
        }
        data = newData;
    }

    public int size() {
        return size;
    }

    public void print() {
        System.out.print("Set = [ ");
        for (int i = 0; i < size; i++) {
            System.out.print(data[i] + " ");
        }
        System.out.println("]");
    }
}
```
<!-- /code -->

**실행 결과** (입력: 1 5 1 3 1 5 2 4 3 — 5를 두 번 넣고, 없는 메뉴 4를 넣어 보았다)

```text
1. ADD   2.PRINT   3.EXIT
1
Input Data : 5
1. ADD   2.PRINT   3.EXIT
1
Input Data : 3
1. ADD   2.PRINT   3.EXIT
1
Input Data : 5
이미 존재하는 데이터입니다.
1. ADD   2.PRINT   3.EXIT
2
Set = [ 5 3 ]
1. ADD   2.PRINT   3.EXIT
4
잘못된 메뉴입니다.
1. ADD   2.PRINT   3.EXIT
3
종료!!!
```

입력을 넘겨서 실행하면(`echo ... | java SetTest.java`) 입력한 숫자는 화면에 보이지 않는다. 위 결과는 콘솔에서 직접 입력했을 때의 모습이다.

### 1. 요구사항 정리

| 문제 조건 | 구현 방법 |
|---|---|
| 집합 클래스 `Set` | `class Set<T>` |
| 모든 데이터는 유일해야 함 | `add()`에서 `contains()`로 중복 검사 |
| 다양한 타입에서 동작 | 지네릭 `<T>` 사용 |
| 메뉴 1.ADD 2.PRINT 3.EXIT | `while` 반복문 + `switch` |
| 출력 형식 `Set = [ 5 3 ]` | `print()` 메소드 |

### 2. 데이터 저장 구조와 `add()`의 동작 순서

집합의 원리를 직접 구현하기 위해 **배열**에 저장하고 `size`로 개수를 관리한다.

- `data[size++] = item;` → `data[size]`에 넣은 다음 `size`를 1 증가시킨다.
- 배열이 꽉 차면 `grow()`로 2배 크기의 새 배열에 복사해서 계속 넣을 수 있게 한다. `ArrayList`도 내부에서 이런 방식으로 동작한다(실습 collections1의 참고).

```text
add(item) 호출
 ├ null 인가? → false
 ├ 이미 있는가?(contains) → false (추가 안 함)
 ├ 배열이 꽉 찼나? → grow()
 └ 저장 → true
```

`add()`가 boolean을 반환하기 때문에 `main`에서 실패했을 때 "이미 존재하는 데이터입니다."라고 알려 줄 수 있다. 자바의 `HashSet.add()`도 똑같이 boolean을 돌려준다(실습 collections1 4번).

**메뉴 반복:** `while (true)`로 계속 반복하다가 3번을 입력하면 `return`으로 `main`을 빠져나가며 프로그램이 끝난다. `switch` 안의 `break`는 `switch`만 빠져나오고 `while`은 빠져나오지 못하기 때문에(3 · 4강), 종료할 때는 `return`을 쓴다.

### 3. 핵심 개념

**① 지네릭 클래스 `Set<T>`** — 1번 문제의 `Pair<T, U>`와 같은 원리이다. 이번에는 저장하는 데이터가 한 종류라서 타입 매개변수가 1개(`T`)이다. `Set<Integer>`, `Set<String>`, `Set<Double>`처럼 클래스 하나로 모든 타입의 집합을 만들 수 있고, `Set<Integer>`에 `s1.add("abc")`처럼 타입이 맞지 않는 값을 넣으면 컴파일 단계에서 오류가 나서 실수를 막아 준다.

**② ⚠ 왜 `new T[10]`이 안 되는가? (타입 소거)**

```java
data = new T[capacity];                 // ❌ 컴파일 오류
data = (T[]) new Object[capacity];      // ✅
```

자바 지네릭은 컴파일이 끝나면 `T` 정보가 지워지고 `Object`로 바뀐다(타입 소거, Type Erasure). 실행할 때는 `T`가 무슨 타입인지 모르기 때문에 `T` 배열을 만들 수 없다. 그래서 `Object` 배열을 만들고 `T[]`로 형변환한다. `@SuppressWarnings("unchecked")`는 "이 형변환은 안전하니 경고를 띄우지 마라"는 표시이다. 빼도 실행은 되고 경고만 난다(원래 코드에는 없어서 이클립스에서 노란 경고가 보였다). 강의의 지네릭 스택(`(T []) new Object[size]`)과 같은 방식이다. → 강의 노트 [12-1](../../1-lecture/12-1-generic-classes-methods-wildcards.md)

**③ ⚠ 중복 검사는 `==`가 아니라 `equals()`** — `a == b`는 같은 객체(같은 주소)인지, `a.equals(b)`는 값(내용)이 같은지를 비교한다. `Integer`, `String`은 객체라서 `==`로 비교하면 값이 같아도 `false`가 나올 수 있다(`Integer a = 1000, b = 1000;`이면 `a == b`는 `false`, `a.equals(b)`는 `true`). `Integer`는 -128 \~ 127 범위의 값만 같은 객체를 재사용(캐시)하기 때문에, 5나 3처럼 작은 수로 테스트하면 `==`로 해도 맞는 것처럼 보인다. 하지만 1000을 두 번 넣으면 중복이 걸러지지 않는 버그가 생긴다. **객체 비교는 항상 `equals()`를 쓴다**(실습 collections1 3번).

**④ 오토박싱** — `set.add(value)`에서 `add(T item)`의 `T`가 `Integer`이므로, `int` 값이 자동으로 `Integer` 객체로 포장(박싱)되어 들어간다.

**⑤ Scanner 입력** — `import java.util.Scanner;`로 가져오고, `sc.nextInt()`로 정수 하나를 읽는다. `System.out.print("Input Data : ")`는 줄바꿈 없이 출력하므로, 입력값이 같은 줄에 붙어서 실행 결과와 똑같이 보인다(2강).

**⑥ ⚠ 클래스 이름 `Set` 충돌 주의** — 자바에는 이미 `java.util.Set`이라는 인터페이스가 있다. 이 코드는 `import java.util.Scanner;`처럼 필요한 것만 가져오므로 문제없다. `import java.util.*;`로 써도 같은 파일에 정의한 `Set`이 우선되어 대부분 동작하지만, 헷갈릴 수 있으니 필요한 클래스만 import하는 습관이 좋다(실습 collections1 2번의 `Queue`와 같은 문제).

**⑦ (참고) 다른 타입으로 바꿔 보기** — `main`에서 `Set<String> set = new Set<>();`로 바꾸고 `sc.nextInt()` 대신 `sc.next()`로 읽으면 바로 문자열 집합이 된다. 이렇게 바로 바꿀 수 있다는 점이 지네릭을 쓰는 이유이다.

## 3. HashSet 과제 (a) \~ (e)

`12강 과제` · 📄 [`HashSetAssignment.java`](HashSetAssignment.java)

| 문제 | 메소드 | 문제의 실행 예 |
|---|---|---|
| (a) 해시 세트를 다른 해시 세트로 복제하는 Java 프로그램을 작성하시오. | `a()` | `Original Hash Set: [Red, White, Pink, Yellow, Black, Green]`, `Cloned Hash Set: [Red, White, Pink, Yellow, Black, Green]` |
| (b) 해시 세트를 배열로 변환하는 Java 프로그램을 작성하시오. | `b()` | `Original Hash Set: [Red, White, Pink, Yellow, Black, Green]`, `Array elements:` Red White Pink Yellow Black Green (한 줄에 하나씩) |
| (c) 두 해시 세트를 비교하는 자바 프로그램을 작성하시오. | `c()` | `First Hash Set: [Red, Green, Black, White]`, `Second Hash Set: [Red, Pink, Black,Orange]`, Yes No Yes No |
| (d) 두 세트를 비교하고 동일한 요소를 유지하는 Java 프로그램을 작성하시오. | `d()` | `Frist HashSet content: [Red, White, Black, Green]`, `Second HashSet content: [Red, Pink, Black, Orange]`, `Common content:` `[Red, Black]` |
| (e) 해시 세트에서 모든 요소를 제거하는 Java 프로그램을 작성하시오. | `e()` | `Original hash set contains: [Red, White, Black, Green]`, `After removing: []` |

원래는 문제마다 `HashSetClone`, `HashSetToArray`, `CompareHashSet`, `RetainHashSet`, `ClearHashSet` 클래스로 작성했다. 한 파일에서 실행하려고 `a()` \~ `e()` 메소드로 나누었다.

<!-- code: HashSetAssignment.java -->
```java
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.TreeSet;

public class HashSetAssignment {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
        System.out.println("===== (e) =====");
        e();
    }

    // (a) 해시 세트를 다른 해시 세트로 복제
    static void a() {
        HashSet<String> hSet = new HashSet<>();
        hSet.add("Red");
        hSet.add("Green");
        hSet.add("Black");
        hSet.add("White");
        hSet.add("Pink");
        hSet.add("Yellow");

        System.out.println("Original Hash Set: " + hSet);

        @SuppressWarnings("unchecked")
        HashSet<String> clonedSet = (HashSet<String>) hSet.clone();   // clone() 은 Object 를 반환 → 형변환

        System.out.println("Cloned Hash Set: " + clonedSet);

        System.out.println("hSet == clonedSet : " + (hSet == clonedSet) + ", equals : " + hSet.equals(clonedSet));   // 💡 확인용
        HashSet<String> copy1 = new HashSet<>(hSet);                   // 💡 다른 방법 : 복사 생성자
        System.out.println("복사 생성자 : " + copy1);
    }

    // (b) 해시 세트를 배열로 변환
    static void b() {
        HashSet<String> hSet = new HashSet<>();
        hSet.add("Red");
        hSet.add("Green");
        hSet.add("Black");
        hSet.add("White");
        hSet.add("Pink");
        hSet.add("Yellow");

        System.out.println("Original Hash Set: " + hSet);

        String[] arr = new String[hSet.size()];      // 크기에 맞는 배열을 미리 만들어 전달
        hSet.toArray(arr);

        System.out.println("Array elements: ");
        for (String element : arr) {
            System.out.println(element);
        }

        String[] arr2 = hSet.toArray(new String[0]);  // 💡 다른 방법 : 빈 배열을 넘기고 반환값을 받음
        System.out.println("Arrays.toString : " + Arrays.toString(arr2));
    }

    // (c) 두 해시 세트를 비교
    static void c() {
        HashSet<String> hSet1 = new HashSet<>();
        hSet1.add("Red");
        hSet1.add("Green");
        hSet1.add("Black");
        hSet1.add("White");
        System.out.println("First Hash Set: " + hSet1);

        HashSet<String> hSet2 = new HashSet<>();
        hSet2.add("Red");
        hSet2.add("Pink");
        hSet2.add("Black");
        hSet2.add("Orange");
        System.out.println("Second Hash Set: " + hSet2);

        for (String element : hSet1) {
            System.out.println(hSet2.contains(element) ? "Yes" : "No");
        }

        System.out.println("LinkedHashSet : " + new LinkedHashSet<>(java.util.List.of("Red", "Green", "Black", "White")));   // 💡 넣은 순서 유지
        System.out.println("TreeSet       : " + new TreeSet<>(hSet1));                                                       // 💡 정렬된 순서
    }

    // (d) 두 세트를 비교하고 동일한 요소를 유지
    static void d() {
        HashSet<String> hSet1 = new HashSet<>();
        hSet1.add("Red");
        hSet1.add("Green");
        hSet1.add("Black");
        hSet1.add("White");
        System.out.println("Frist HashSet content: " + hSet1);        // "Frist" 는 문제 원문의 오타

        HashSet<String> hSet2 = new HashSet<>();
        hSet2.add("Red");
        hSet2.add("Pink");
        hSet2.add("Black");
        hSet2.add("Orange");
        System.out.println("Second HashSet content: " + hSet2);

        HashSet<String> original = new HashSet<>(hSet1);              // 💡 확인용 : 원본을 남겨 둔다

        hSet1.retainAll(hSet2);                                       // hSet1 에 교집합만 남긴다 (hSet1 이 바뀜)
        System.out.println("Common content: ");
        System.out.println(hSet1);

        HashSet<String> union = new HashSet<>(original);              // 💡 합집합 · 차집합
        union.addAll(hSet2);
        HashSet<String> diff = new HashSet<>(original);
        diff.removeAll(hSet2);
        System.out.println("합집합 : " + union + ", 차집합 : " + diff);
    }

    // (e) 해시 세트에서 모든 요소를 제거
    static void e() {
        HashSet<String> hSet = new HashSet<>();
        hSet.add("Red");
        hSet.add("Green");
        hSet.add("Black");
        hSet.add("White");
        System.out.println("Original hash set contains: " + hSet);

        hSet.clear();
        System.out.println("After removing: " + hSet);
        System.out.println("size() : " + hSet.size() + ", isEmpty() : " + hSet.isEmpty());   // 💡 확인용
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
===== (a) =====
Original Hash Set: [Red, White, Pink, Yellow, Black, Green]
Cloned Hash Set: [Red, White, Pink, Black, Yellow, Green]
hSet == clonedSet : false, equals : true
복사 생성자 : [Red, White, Pink, Yellow, Black, Green]
===== (b) =====
Original Hash Set: [Red, White, Pink, Yellow, Black, Green]
Array elements: 
Red
White
Pink
Yellow
Black
Green
Arrays.toString : [Red, White, Pink, Yellow, Black, Green]
===== (c) =====
First Hash Set: [Red, White, Black, Green]
Second Hash Set: [Red, Pink, Black, Orange]
Yes
No
Yes
No
LinkedHashSet : [Red, Green, Black, White]
TreeSet       : [Black, Green, Red, White]
===== (d) =====
Frist HashSet content: [Red, White, Black, Green]
Second HashSet content: [Red, Pink, Black, Orange]
Common content: 
[Red, Black]
합집합 : [Red, White, Pink, Black, Orange, Green], 차집합 : [White, Green]
===== (e) =====
Original hash set contains: [Red, White, Black, Green]
After removing: []
size() : 0, isEmpty() : true
```

(d)의 "Frist"는 문제 원문의 "First" 오타이다. 실행 결과와 똑같이 맞추려고 그대로 두었다.

### (a) 복제: `clone()`

1. **원본 만들기:** `HashSet<String>`을 만들고 `add()`로 색 이름 6개를 넣는다.
2. **출력하기:** `"..." + hSet`처럼 쓰면 HashSet의 `toString()`이 자동으로 호출되어 `[Red, White, ...]` 형태로 출력된다.
3. **복제하기:** `hSet.clone()`을 호출하면 같은 내용을 가진 **새로운 HashSet 객체**가 만들어진다.
4. **형변환:** `clone()`은 `Object` 타입을 반환하기 때문에 `(HashSet<String>)`으로 형변환해야 변수에 넣을 수 있다.

**HashSet이란?** `java.util.Set` 인터페이스를 구현한 클래스로, 2번 문제에서 직접 만든 **집합**을 자바가 기본으로 제공하는 것이다.

| 특징 | 설명 |
|---|---|
| 중복 불가 | 같은 값을 `add()`하면 무시되고 `false`를 반환 |
| 순서 없음 | 넣은 순서대로 저장되지 않음 |
| 빠른 검색 | 해시 덕분에 `add`, `contains`, `remove`가 평균 O(1) |
| null 허용 | null을 1개까지 저장 가능 |

2번 문제의 `Set<T>`는 중복을 찾을 때 배열 전체를 처음부터 훑었지만(O(n)), HashSet은 **해시값으로 저장 위치를 바로 계산**하기 때문에 훨씬 빠르다.

**왜 넣은 순서와 출력 순서가 다른가?** 넣은 순서는 Red, Green, Black, White, Pink, Yellow인데, 출력은 Red, White, Pink, Yellow, Black, Green이다. HashSet은 내부적으로 **버킷(칸) 배열**을 쓰고, 각 문자열의 `hashCode()`로 몇 번 칸에 들어갈지 정한다. 출력할 때는 0번 칸부터 순서대로 꺼낸다. 기본 크기가 16칸일 때 계산해 보면 다음과 같다(실습 collections1 4번).

| 문자열 | Red | White | Pink | Yellow | Black | Green |
|---|:-:|:-:|:-:|:-:|:-:|:-:|
| 칸 번호 (16칸) | 0 | 3 | 3 (White와 같은 칸, 뒤에 연결됨) | 5 | 11 | 14 |

> ⚠ **주의: 복제본의 출력 순서가 원본과 다르다** — 실행 결과를 보면 복제본은 `[Red, White, Pink, Black, Yellow, Green]`으로, 원본과 Black · Yellow의 순서가 바뀌어 있다(이클립스에서 실행한 결과도 같았다). 요소는 똑같고 순서만 다르다. 이유는 `clone()`이 만든 새 HashSet의 **버킷 배열 크기가 다르기** 때문이다. 원본은 기본 크기 16칸이지만, `clone()`은 원소 6개를 담기에 딱 맞는 8칸짜리 배열을 새로 만들어 원소를 다시 넣는다(JDK 19 이상 기준). 8칸에서는 칸 번호가 Red 0, White · Pink · **Black 3**, Yellow 5, Green 6으로 바뀌어서 Black이 Yellow보다 앞에 온다. 반면 복사 생성자(`new HashSet<>(hSet)`)는 최소 16칸으로 만들어서 원본과 순서가 같다. **HashSet의 순서는 보장되지 않는다**는 점을 그대로 보여 주는 예이다. 넣은 순서를 유지하려면 `LinkedHashSet`, 정렬된 순서를 원하면 `TreeSet`을 쓴다.

**`clone()` 메소드**

- `Object` 클래스에 정의된 메소드를 HashSet이 재정의(오버라이딩)한 것이다. 반환 타입이 `Object`라서 **형변환이 꼭 필요**하다.
- 형변환 대상에 지네릭 `<String>`이 붙어 있어 컴파일러가 "unchecked" 경고를 띄운다. `@SuppressWarnings("unchecked")`는 이 경고를 숨기는 표시이고, 빼도 실행은 된다.

> ⚠ **주의: 대입(`=`)과 복제(`clone`)는 다르다**
> ```java
> HashSet<String> a = hSet;                            // 같은 객체를 가리킴 (복제 아님!)
> HashSet<String> b = (HashSet<String>) hSet.clone();  // 새로운 객체 생성
> ```
> `a`에 "Blue"를 추가하면 `hSet`에도 "Blue"가 생긴다. 이름만 둘이고 객체는 하나이기 때문이다. `b`에 추가하면 `hSet`은 그대로이다. 확인해 보면 `hSet == clonedSet`은 `false`(서로 다른 객체), `hSet.equals(clonedSet)`은 `true`(내용은 같음)이다. 2번 문제에서 배운 **`==`는 주소 비교, `equals()`는 내용 비교**가 여기서도 그대로 적용된다. Set의 `equals()`는 순서와 상관없이 원소만 비교하므로, 출력 순서가 달라도 `true`이다.

- **얕은 복사(Shallow Copy):** `clone()`은 세트라는 상자만 새로 만들고, 안에 든 객체는 그대로 공유한다. `String`은 값을 바꿀 수 없는(불변) 객체라서 문제가 없다. 하지만 세트 안에 값을 바꿀 수 있는 객체(예: 직접 만든 `Student` 객체)가 들어 있다면, 복제본에서 그 객체를 수정하면 원본에서도 바뀐다.
- **(참고) clone 말고 복제하는 다른 방법:** 형변환이 필요 없어서 실무에서는 다음 방법을 더 많이 쓴다. 결과는 같다.
  ```java
  HashSet<String> copy1 = new HashSet<>(hSet);   // 방법 1 : 복사 생성자
  HashSet<String> copy2 = new HashSet<>();       // 방법 2 : addAll()
  copy2.addAll(hSet);
  ```

### (b) 배열로 변환: `toArray()`

1. **원본 만들기:** (a)와 같은 순서로 6개 색을 `add()`한다. 출력 순서가 Red, White, Pink, …인 이유는 (a)에서 설명한 해시 버킷 순서 때문이다.
2. **배열 준비:** `hSet.size()`는 6이므로 `new String[6]`이 만들어진다.
3. **변환:** `hSet.toArray(arr)`가 세트의 원소를 배열에 차례로 채워 넣는다.
4. **출력:** 향상된 for 문으로 배열 원소를 하나씩 `println`한다.

**`toArray()`의 두 가지 형태**

| 메소드 | 반환 타입 | 특징 |
|---|---|---|
| `toArray()` | `Object[]` | 형변환 없이는 `String[]`에 넣을 수 없음 |
| `toArray(T[] a)` | `T[]` | 원하는 타입의 배열로 받을 수 있음 ✅ |

> ⚠ **자주 하는 실수:** `String[] arr = (String[]) hSet.toArray();`는 실행 중 `ClassCastException`이 난다. `toArray()`는 실제로 `Object[]` 객체를 만들어 반환하기 때문에, `String[]`로 형변환하면 컴파일은 되지만 실행하다가 오류가 난다. (a)의 `clone()`과 달리 형변환으로 해결되지 않으니 꼭 `toArray(T[] a)` 형태를 쓴다.

**`toArray(T[] a)`의 동작 원리:** 넘겨준 배열의 크기가 세트 크기와 같거나 크면 **그 배열에 직접** 채워 넣고 그 배열을 반환한다. 세트 크기보다 작으면(예: `new String[0]`) 같은 타입의 **새 배열**을 만들어 반환한다. 그래서 다음 두 방식 모두 정답이다.

```java
// 방식 1 : 크기에 맞는 배열을 미리 만들어 전달 (정답 코드 방식)
String[] arr = new String[hSet.size()];
hSet.toArray(arr);

// 방식 2 : 빈 배열을 넘기고 반환값을 받음 (실무에서 많이 쓰는 방식)
String[] arr2 = hSet.toArray(new String[0]);
```

방식 1처럼 크기가 맞으면 넘긴 배열에 바로 채워지기 때문에 반환값을 따로 받지 않아도 된다. 크기가 작은 배열을 넘기면서 반환값을 받지 않으면 원래 배열은 비어 있는 채로 남으니 주의한다.

**왜 배열로 바꾸는가? (컬렉션 vs 배열)**

| 구분 | HashSet | 배열 |
|---|---|---|
| 크기 | 자동으로 늘어남 | 만들 때 고정 |
| 중복 | 불가 | 가능 |
| 인덱스 접근 | ❌ (`get(0)` 없음) | ✅ `arr[0]` |
| 순서 | 보장 안 됨 | 인덱스 순서로 고정 |

HashSet에는 인덱스가 없어서 "3번째 원소"를 꺼낼 수 없다. 배열로 바꾸면 `arr[2]`처럼 위치로 접근할 수 있고, `Arrays.sort(arr)`로 정렬할 수도 있다.

- **향상된 for 문:** `for (String element : arr)`는 "arr의 원소를 처음부터 하나씩 꺼내서 element에 담아 반복하라"는 뜻이다. `for (int i = 0; i < arr.length; i++) System.out.println(arr[i]);`와 같다. 배열의 `length`는 괄호가 없는 **필드**이고, 컬렉션의 `size()`는 괄호가 있는 **메소드**라는 차이도 시험에 자주 나온다.
- **(참고) 배열을 한 줄로 출력하기:** `System.out.println(Arrays.toString(arr));`는 `[Red, White, Pink, Yellow, Black, Green]`을 출력하지만, `System.out.println(arr);`는 `[Ljava.lang.String;@1b6d3586` 같은 주소 비슷한 값이 출력된다. HashSet은 `toString()`이 재정의되어 있어서 바로 출력해도 내용이 보이지만, 배열은 그렇지 않다.

### (c) 두 해시 세트 비교: `contains()`

> ⚠ **실행 예와 다른 점:** 문제의 실행 예에는 첫 번째 세트가 `[Red, Green, Black, White]`로 나와 있지만, HashSet으로 실제로 실행하면 `[Red, White, Black, Green]` 순서로 출력된다. (a)에서 설명했듯이 HashSet은 넣은 순서를 지키지 않기 때문이다. **Yes / No / Yes / No 결과는 똑같다.** 출력까지 실행 예와 똑같이 맞추려면 `HashSet`을 `LinkedHashSet`으로 바꾸면 된다(실행 예의 `LinkedHashSet` 줄).

1. **세트 두 개 만들기:** 첫 번째 세트 `{Red, Green, Black, White}`, 두 번째 세트 `{Red, Pink, Black, Orange}`
2. **비교 기준:** 첫 번째 세트의 원소를 하나씩 꺼내서 **두 번째 세트에 들어 있는지** 확인한다.
3. **판정:** `contains()`가 `true`면 "Yes", `false`면 "No"를 출력한다.

| 첫 번째 세트 원소 (출력 순서) | 두 번째 세트에 있나? | 출력 |
|---|:-:|:-:|
| Red | ✅ | Yes |
| White | ❌ | No |
| Black | ✅ | Yes |
| Green | ❌ | No |

- **`contains()`:** 2번 문제에서 직접 만든 `contains()`는 배열을 처음부터 끝까지 훑었지만(O(n)), HashSet은 **`hashCode()`로 칸 번호를 바로 계산한 뒤, 그 칸 안에서만 `equals()`로 비교**한다. 그래서 평균 O(1)로 아주 빠르다.
- **삼항 연산자 `조건 ? A : B`:** 조건이 참이면 A, 거짓이면 B가 된다(실습 collections2 2번 (d)).
- **세트를 for-each로 순회하기:** HashSet에는 인덱스가 없어서 `hSet1.get(0)` 같은 코드는 쓸 수 없다. 대신 for-each 문이나 Iterator로 원소를 하나씩 꺼낸다. for-each 문은 컴파일하면 내부적으로 Iterator 코드로 바뀐다. 그래서 for-each의 순회 순서는 `println(hSet1)`으로 출력했을 때의 순서와 항상 같다.
  ```java
  Iterator<String> it = hSet1.iterator();
  while (it.hasNext()) {
      String element = it.next();
      System.out.println(hSet2.contains(element) ? "Yes" : "No");
  }
  ```

**세트 전체를 비교하는 메소드들** — "비교"를 다른 방식으로 묻는 문제가 나올 수 있으니 함께 알아 둔다.

| 메소드 | 의미 | 이 문제에서의 결과 |
|---|---|---|
| `set1.equals(set2)` | 두 세트의 원소가 **완전히 같은가** | `false` |
| `set2.containsAll(set1)` | set1이 set2의 **부분집합인가** | `false` |
| `set1.retainAll(set2)` | set1에 **교집합만** 남김 (set1이 바뀜) | `[Red, Black]` |
| `set1.addAll(set2)` | set1을 **합집합으로** 만듦 (set1이 바뀜) | 6개 원소 |
| `set1.removeAll(set2)` | set1을 **차집합으로** 만듦 (set1이 바뀜) | `[White, Green]` |

| 클래스 | 출력 순서 | 첫 번째 세트 출력 |
|---|---|---|
| `HashSet` | 해시 칸 순서 (예측 어려움) | `[Red, White, Black, Green]` |
| `LinkedHashSet` | **넣은 순서** 유지 | `[Red, Green, Black, White]` ← 실행 예와 같음 |
| `TreeSet` | **정렬된 순서** (알파벳순) | `[Black, Green, Red, White]` |

`LinkedHashSet`은 `HashSet`을 상속한 클래스라서 해시 세트의 기능을 그대로 쓸 수 있고, 원소를 넣은 순서만 추가로 기억한다.

### (d) 교집합: `retainAll()`

1. **세트 두 개 만들기:** (c)와 같은 데이터이다.
2. **공통 요소만 남기기:** `hSet1.retainAll(hSet2)`를 호출하면 hSet1에서 **hSet2에 없는 원소가 모두 삭제**된다.
3. **결과 출력:** 남은 hSet1을 출력한다.

| hSet1 원소 | hSet2에 있나? | retainAll 후 |
|---|:-:|---|
| Red | ✅ | 남음 |
| White | ❌ | 삭제 |
| Black | ✅ | 남음 |
| Green | ❌ | 삭제 |

결과는 `[Red, Black]`이고, 수학의 **교집합**(A ∩ B)과 같다. 이번 실행 결과는 (c)와 달리 HashSet의 실제 출력 순서(`[Red, White, Black, Green]`)로 적혀 있어서 순서도 맞는다.

- **`retainAll()`:** "retain"은 "유지하다"라는 뜻이다. **인자로 준 컬렉션에 있는 원소만 남기고 나머지는 지운다.** 반환값은 boolean으로, 원소가 하나라도 삭제되어 세트가 **바뀌었으면** `true`, 그대로면 `false`이다. 이 문제에서는 White와 Green이 지워졌으니 `true`이다. 내부 동작은 (c)에서 직접 짠 비교 코드와 비슷하다. hSet1의 원소를 하나씩 보면서 `hSet2.contains(원소)`가 `false`면 삭제한다.
- **공통 요소는 왜 `[Red, Black]` 순서로 나올까?** (a)에서 계산한 해시 칸 번호를 보면 Red는 0번, Black은 11번 칸이다. 삭제된 원소가 빠질 뿐 남은 원소들의 칸은 그대로라서, 0번 칸부터 꺼내면 Red → Black 순서가 된다.

> ⚠ **주의: 원본이 바뀐다** — `retainAll()`을 호출한 뒤에는 hSet1 자체가 `[Red, Black]`으로 바뀌어서 원래 4개 원소는 사라진다. hSet2는 그대로이다. 원본을 남겨야 한다면 (a)에서 배운 **복사 생성자**로 복사본을 만들어 쓴다.
> ```java
> HashSet<String> common = new HashSet<>(hSet1);   // 복사본 생성
> common.retainAll(hSet2);                          // 복사본만 바뀜
> System.out.println(hSet1);    // [Red, White, Black, Green] → 원본 유지
> System.out.println(common);   // [Red, Black]
> ```

**집합 연산 3종 세트** (시험에 함께 나오는 경우가 많으니 묶어서 외워 둔다)

| 집합 연산 | 수학 기호 | 자바 메소드 | 이 문제 데이터 결과 |
|---|:-:|---|---|
| 교집합 | A ∩ B | `a.retainAll(b)` | `[Red, Black]` |
| 합집합 | A ∪ B | `a.addAll(b)` | Red, White, Black, Green, Pink, Orange |
| 차집합 | A − B | `a.removeAll(b)` | `[White, Green]` |

세 메소드 모두 **호출한 세트(a)를 바꾸고**, 바뀌었는지를 boolean으로 돌려준다는 공통점이 있다.

**(참고) Java 8 이상의 스트림 방식** — 원본을 건드리지 않고 교집합을 구하는 다른 방법이다.

```java
Set<String> common = hSet1.stream()
                          .filter(hSet2::contains)   // hSet2 에 있는 것만 통과
                          .collect(Collectors.toSet());
```

`filter(hSet2::contains)`는 `filter(x -> hSet2.contains(x))`를 줄여 쓴 것이다. 수업 범위가 컬렉션까지라면 `retainAll()`로 푸는 것이 출제 의도에 맞다.

### (e) 모두 제거: `clear()`

1. **원본 만들기:** (c), (d)의 첫 번째 세트와 같은 데이터이다. 출력 순서 `[Red, White, Black, Green]`은 해시 칸 순서(0 → 3 → 11 → 14) 때문이다.
2. **전부 지우기:** `hSet.clear()`를 한 번 호출하면 모든 원소가 삭제된다.
3. **확인:** 빈 세트를 출력하면 `[]`가 나온다.

- **`clear()`:** 반환 타입이 `void`라서 돌려주는 값이 없다. **세트 객체는 그대로 남고 내용만 비워진다.** 그래서 지운 뒤에도 `hSet.add("Blue")`처럼 바로 다시 쓸 수 있다.
- **비었는지 확인하기:** 지운 뒤 `hSet.size()`는 0, `hSet.isEmpty()`는 `true`이다. "비어 있는가"를 검사할 때는 `size() == 0`보다 뜻이 바로 보이는 `isEmpty()`를 쓰는 것이 좋다.

> ⚠ **주의: `clear()` vs null 대입 vs 새 객체 대입**
>
> | 코드 | 결과 | 이후 `hSet.add()` |
> |---|---|---|
> | `hSet.clear();` | 같은 객체, 내용만 비움 | ✅ 가능 |
> | `hSet = new HashSet<>();` | 새 빈 객체로 교체 | ✅ 가능 |
> | `hSet = null;` | 아무 객체도 가리키지 않음 | ❌ `NullPointerException` |
>
> `null`을 대입한 뒤 `println(hSet)`을 하면 `[]`가 아니라 `null`이 출력된다. 그래서 이 문제의 정답은 `clear()`이다. `clear()`와 새 객체 대입의 차이는 (a)에서 배운 **같은 객체를 두 변수가 가리킬 때** 드러난다.
> ```java
> HashSet<String> other = hSet;    // 같은 객체를 가리킴
> hSet.clear();                     // other 도 [] 가 됨 (같은 객체이므로)
> // hSet = new HashSet<>();        // 이렇게 하면 hSet 만 새 객체, other 는 원래 내용 유지
> ```

**원소를 지우는 메소드 정리**

| 메소드 | 지우는 대상 | 반환값 |
|---|---|---|
| `remove(x)` | 원소 **하나** | 지웠으면 `true` |
| `removeAll(c)` | c에 있는 원소들 (차집합) | 바뀌었으면 `true` |
| `retainAll(c)` | c에 **없는** 원소들 (교집합, (d)) | 바뀌었으면 `true` |
| `removeIf(조건)` | 조건에 맞는 원소들 (Java 8 이상) | 바뀌었으면 `true` |
| `clear()` | **전부** | 없음 (`void`) |

```java
hSet.remove("Red");                        // Red 하나만 삭제
hSet.removeIf(s -> s.startsWith("B"));     // B 로 시작하는 원소(Black) 삭제
```

> 💡 **참고: for-each 안에서 `remove`하면 오류** — "모든 요소 제거"를 반복문으로 직접 구현하려고 하면 흔히 아래처럼 실수한다.
> ```java
> for (String s : hSet) {
>     hSet.remove(s);    // ❌ ConcurrentModificationException 발생
> }
> ```
> (c)에서 설명했듯이 for-each는 내부적으로 Iterator를 쓰는데, 순회하는 도중에 세트를 직접 바꾸면 Iterator가 이를 감지하고 예외를 던진다. 반복문으로 지워야 할 때는 Iterator의 `remove()`를 써야 한다(`while (it.hasNext()) { it.next(); it.remove(); }`). 전부 지울 때는 이렇게 할 필요 없이 `clear()` 한 줄이면 된다.

## 4. ArrayList 과제 (a) \~ (f)

`12강 과제` · 📄 [`ArrayListAssignment.java`](ArrayListAssignment.java)

| 문제 | 메소드 | 문제의 실행 예 |
|---|---|---|
| (a) 주어진 배열 목록에서 (지정된 인덱스에 있는) 요소를 검색하는 Java 프로그램을 작성하시오. | `a()` | `[Red, Green, Orange, White, Black]`, `First element: Red`, `Third element: Orange` |
| (b) 주어진 요소로 배열 요소를 업데이트하는 Java 프로그램을 작성하시오. | `b()` | `[Red, Green, Orange, White, Black]`, `[Red, Green, Yellow, White, Black]` |
| (c) 배열 목록에서 세 번째 요소를 제거하는 Java 프로그램을 작성하시오. | `c()` | `[Red, Green, Orange, White, Black]`, `After removing third element from the list:`, `[Red, Green, White, Black]` |
| (d) 주어진 ArrayList를 정렬하는 Java 프로그램을 작성하시오. | `d()` | `List before sort: [Red, Green, Orange, White, Black]`, `List after sort: [Black, Green, Orange, Red, White]` |
| (e) 배열 목록의 일부를 추출하는 Java 프로그램을 작성하시오. | `e()` | `Original list: [Red, Green, Orange, White, Black]`, `List of first three elements: [Red, Green, Orange]` |
| (f) 두 개의 배열 목록을 결합하는 Java 프로그램을 작성하시오. | `f()` | `List of first array: [Red, Green, Black, White, Pink]`, `List of second array: [Red, Green, Black, Pink]`, `New array: [Red, Green, Black, White, Pink, Red, Green, Black, Pink]` |

원래는 문제마다 `ArrayListGet`, `ArrayListSet`, `ArrayListRemove`, `ArrayListSort`, `ArrayListSubList`, `ArrayListJoin` 클래스로 작성했다. 한 파일에서 실행하려고 `a()` \~ `f()` 메소드로 나누고, (a) \~ (e)에서 똑같이 만드는 5개 색 리스트는 `colors()` 메소드로 묶었다. 💡 표시가 있는 줄은 해설을 확인하려고 덧붙인 코드이다.

<!-- code: ArrayListAssignment.java -->
```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ArrayListAssignment {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
        System.out.println("===== (e) =====");
        e();
        System.out.println("===== (f) =====");
        f();
    }

    // 문제마다 같은 5개 색으로 시작한다
    static List<String> colors() {
        List<String> list = new ArrayList<>();
        list.add("Red");
        list.add("Green");
        list.add("Orange");
        list.add("White");
        list.add("Black");
        return list;
    }

    // (a) 지정된 인덱스에 있는 요소 검색
    static void a() {
        List<String> list = colors();
        System.out.println(list);

        String first = list.get(0);
        System.out.println("First element: " + first);

        String third = list.get(2);
        System.out.println("Third element: " + third);

        System.out.println("indexOf(\"White\") : " + list.indexOf("White"));   // 💡 반대로 값 → 인덱스
    }

    // (b) 주어진 요소로 배열 요소 업데이트
    static void b() {
        List<String> list = colors();
        System.out.println(list);

        String old = list.set(2, "Yellow");              // set() 은 바뀌기 전 값을 돌려준다
        System.out.println(list);

        System.out.println("set() 의 반환값 : " + old);   // 💡 확인용
    }

    // (c) 배열 목록에서 세 번째 요소 제거
    static void c() {
        List<String> list = colors();
        System.out.println(list);

        list.remove(2);                                   // 인덱스 2 = 세 번째 요소
        System.out.println("After removing third element from the list:");
        System.out.println(list);

        List<Integer> nums = new ArrayList<>(List.of(10, 20, 30, 2));   // 💡 Integer 리스트의 함정
        nums.remove(2);                                   // int → 인덱스 2(30) 삭제
        nums.remove(Integer.valueOf(2));                  // 객체 → 값 2 삭제
        System.out.println("Integer 리스트 : " + nums);
    }

    // (d) ArrayList 정렬
    static void d() {
        List<String> list = colors();
        System.out.println("List before sort: " + list);

        Collections.sort(list);
        System.out.println("List after sort: " + list);

        Collections.sort(list, Collections.reverseOrder());               // 💡 내림차순
        System.out.println("내림차순 : " + list);
    }

    // (e) 배열 목록의 일부 추출
    static void e() {
        List<String> list = colors();
        System.out.println("Original list: " + list);

        List<String> sub = list.subList(0, 3);            // 시작 포함, 끝 미포함 → 인덱스 0, 1, 2
        System.out.println("List of first three elements: " + sub);

        sub.set(0, "Pink");                               // 💡 subList 는 원본의 "창(view)"
        System.out.println("sub.set(0, \"Pink\") 후 원본 : " + list);
    }

    // (f) 두 개의 배열 목록 결합
    static void f() {
        List<String> list1 = new ArrayList<>();
        list1.add("Red");
        list1.add("Green");
        list1.add("Black");
        list1.add("White");
        list1.add("Pink");
        System.out.println("List of first array: " + list1);

        List<String> list2 = new ArrayList<>();
        list2.add("Red");
        list2.add("Green");
        list2.add("Black");
        list2.add("Pink");
        System.out.println("List of second array: " + list2);

        List<String> newList = new ArrayList<>();
        newList.addAll(list1);
        newList.addAll(list2);
        System.out.println("New array: " + newList);

        Set<String> union = new LinkedHashSet<>(list1);   // 💡 중복 없이 합치려면 Set
        union.addAll(list2);
        System.out.println("LinkedHashSet 으로 합치기 : " + union);
    }
}
```
<!-- /code -->

**이 코드의 실행 예**

```text
===== (a) =====
[Red, Green, Orange, White, Black]
First element: Red
Third element: Orange
indexOf("White") : 3
===== (b) =====
[Red, Green, Orange, White, Black]
[Red, Green, Yellow, White, Black]
set() 의 반환값 : Orange
===== (c) =====
[Red, Green, Orange, White, Black]
After removing third element from the list:
[Red, Green, White, Black]
Integer 리스트 : [10, 20]
===== (d) =====
List before sort: [Red, Green, Orange, White, Black]
List after sort: [Black, Green, Orange, Red, White]
내림차순 : [White, Red, Orange, Green, Black]
===== (e) =====
Original list: [Red, Green, Orange, White, Black]
List of first three elements: [Red, Green, Orange]
sub.set(0, "Pink") 후 원본 : [Pink, Green, Orange, White, Black]
===== (f) =====
List of first array: [Red, Green, Black, White, Pink]
List of second array: [Red, Green, Black, Pink]
New array: [Red, Green, Black, White, Pink, Red, Green, Black, Pink]
LinkedHashSet 으로 합치기 : [Red, Green, Black, White, Pink]
```

### ArrayList란?

**크기가 자동으로 늘어나는 배열**이다. 2번 문제에서 직접 만든 `Set<T>`가 배열이 꽉 차면 2배 크기 배열에 복사했던 것처럼, ArrayList도 내부에 배열(`Object[] elementData`)을 두고 같은 방식으로 크기를 늘린다(ArrayList는 1.5배). → 강의 노트 [12-3](../../1-lecture/12-3-list-arraylist-vector-stack.md)

3번에서 배운 HashSet과 비교하면 차이가 분명하다.

| 구분 | ArrayList (List) | HashSet (Set) |
|---|---|---|
| 순서 | **넣은 순서 유지** | 보장 안 됨 |
| 중복 | 허용 | 불가 |
| 인덱스 접근 | ✅ `get(i)` | ❌ 없음 |
| `contains()` 속도 | 처음부터 훑음 O(n) | 해시로 바로 찾음 O(1) |

이번 문제처럼 "**몇 번째 요소**"를 다룰 때는 인덱스가 있는 ArrayList를 써야 한다.

> 💡 **참고: 왜 `List<String> list = new ArrayList<>()`로 쓰나?** — 변수 타입은 **인터페이스(`List`)**, 객체는 **구현 클래스**(`ArrayList`)로 쓰는 방식이다(10강 다형성). 나중에 `LinkedList`로 바꾸고 싶으면 오른쪽만 `new LinkedList<>()`로 고치면 되고, 나머지 코드는 그대로 동작한다. `ArrayList<String> list = new ArrayList<>();`로 써도 정답이다.

### (a) 인덱스로 검색: `get()`

1. **리스트 만들기:** `add()`로 5개 색을 차례로 넣는다. HashSet과 달리 **넣은 순서 그대로** 출력된다.
2. **인덱스 확인:** 인덱스는 0부터 시작한다.

   | 인덱스 | 0 | 1 | 2 | 3 | 4 |
   |---|---|---|---|---|---|
   | 요소 | **Red** | Green | **Orange** | White | Black |

3. **요소 꺼내기:** 첫 번째는 `get(0)`, 세 번째는 `get(2)`이다.

- 내부가 배열이라서 `배열[index]`를 바로 읽는다. 그래서 몇 번째 요소든 **O**(1)로 빠르게 꺼낸다.
- 반환 타입은 지네릭 `<String>`으로 정한 `String`이라서 형변환이 필요 없다(1번 문제의 지네릭이 여기서 쓰인다).

> ⚠ **주의: 인덱스는 0부터, 범위를 벗어나면 예외** — "첫 번째 = `get(0)`", "세 번째 = `get(2)`"처럼 **사람이 세는 순서 − 1**이 인덱스이다. `list.get(5)`나 `list.get(-1)`은 `IndexOutOfBoundsException`이다(유효 인덱스 0 \~ 4). 마지막 요소는 `list.get(list.size() - 1)`로 꺼낸다.

**(참고) 반대로, 값으로 인덱스 찾기** — "요소 검색"을 값으로 묻는 문제도 자주 나온다.

| 메소드 | 의미 | 예 | 결과 |
|---|---|---|---|
| `get(i)` | 인덱스 → 값 | `list.get(2)` | `"Orange"` |
| `indexOf(x)` | 값 → 인덱스 (앞에서부터) | `list.indexOf("White")` | `3` |
| `lastIndexOf(x)` | 값 → 인덱스 (뒤에서부터) | `list.lastIndexOf("Red")` | `0` |
| `contains(x)` | 값이 있는가 | `list.contains("Pink")` | `false` |

`indexOf()`는 찾는 값이 없으면 `-1`을 반환한다. ArrayList는 중복을 허용하므로 같은 값이 여러 개 있으면 `indexOf`와 `lastIndexOf`의 결과가 다를 수 있다.

### (b) 요소 수정: `set()`

두 결과를 비교하면 인덱스 2의 `Orange`만 `Yellow`로 바뀌었다. 그래서 `list.set(2, "Yellow")`로 인덱스 2의 값을 바꾼다.

- (a)의 `get(i)`가 **읽기**라면 `set(i, x)`는 **쓰기**이다. 배열의 `arr[2] = "Yellow";`와 같다. 칸 하나만 바꾸므로 O(1)이고, 크기(`size()`)는 그대로 5이다.
- `set()`은 **바뀌기 전 값을 돌려준다.** 실행 결과의 `set() 의 반환값 : Orange`로 확인할 수 있다. 3번의 `add()`, `retainAll()`이 `boolean`을 돌려준 것과 다르다. 반환값을 받지 않아도 된다.

> ⚠ **주의: `set()`과 `add(index, x)`는 다르다** — 가장 많이 헷갈리는 부분이다.
>
> | 메소드 | 동작 | 크기 | 결과 |
> |---|---|---|---|
> | `set(2, "Yellow")` | 인덱스 2의 값을 **덮어씀** | 5 그대로 | `[Red, Green, Yellow, White, Black]` |
> | `add(2, "Pink")` | 인덱스 2에 **끼워 넣고** 뒤를 한 칸씩 밀어냄 | 1 증가 | `[Red, Green, Pink, Orange, White, Black]` |
>
> 이 문제는 "업데이트(교체)"이므로 `set()`이 정답이다. `add(index, x)`는 뒤 원소를 전부 옮겨야 해서 O(n)으로 더 느리다.

> ⚠ **주의: 없는 인덱스는 `set`할 수 없다** — `list.set(5, "Blue")`는 `IndexOutOfBoundsException`이다. 배열은 `new String[10]`처럼 만들면 빈칸이 있지만, ArrayList는 **원소가 실제로 있는 칸**(0 \~ size−1)만 `set`할 수 있다. 빈 리스트에 `set(0, x)`를 해도 예외가 난다. 맨 뒤에 새로 붙이려면 `add(x)`를 쓴다.

- **값으로 찾아서 바꾸기:** 위치를 모르고 "Orange를 Yellow로 바꿔라"처럼 값으로 주어지면 (a)의 `indexOf()`와 함께 쓴다.
  ```java
  int idx = list.indexOf("Orange");   // 2
  if (idx != -1) {                    // 없으면 -1이므로 검사
      list.set(idx, "Yellow");
  }
  ```
  같은 값을 전부 바꾸려면 `Collections.replaceAll(list, "Orange", "Yellow");`를 쓴다.
- **(참고) HashSet에는 `set()`이 없다.** 인덱스가 없어서 "몇 번째 값을 바꾼다"는 개념이 없다. 값을 바꾸려면 `remove()`로 지우고 `add()`로 새로 넣는다.

### (c) 요소 삭제: `remove()`

세 번째 요소는 인덱스 **2**(`Orange`)이다. `list.remove(2)`를 호출하면 Orange가 빠지고, **뒤에 있던 원소들이 한 칸씩 앞으로 당겨진다.**

| 인덱스 | 0 | 1 | 2 | 3 | 4 |
|---|---|---|---|---|---|
| 삭제 전 | Red | Green | **Orange** | White | Black |
| 삭제 후 | Red | Green | White ← | Black ← | (없음) |

- `remove(index)`는 (b)의 `set()`처럼 **지운 값을 돌려준다**(`String removed = list.remove(2);` → `Orange`). 크기는 5에서 4로 줄어든다.
- 지운 자리를 채우려고 뒤 원소를 전부 앞으로 옮기기 때문에 **O**(n)이다. (b)의 `add(index, x)`가 뒤로 밀어낸 것과 반대 동작이다.

| 메소드 | 동작 | 크기 변화 | 반환값 |
|---|---|---|---|
| `set(2, x)` | 덮어쓰기 | 그대로 | 이전 값 |
| `add(2, x)` | 끼워 넣기, 뒤로 밀기 | +1 | 없음 |
| `remove(2)` | 삭제, 앞으로 당기기 | −1 | 지운 값 |

**`remove(index)` vs `remove(Object)`** — `remove()`는 두 가지 버전(오버로딩)이 있다.

| 호출 | 의미 | 반환값 |
|---|---|---|
| `list.remove(2)` | **인덱스** 2의 요소 삭제 | 지운 요소 |
| `list.remove("Orange")` | **값**이 "Orange"인 요소 삭제 (앞에서 첫 번째 하나만) | 지웠으면 `true` |

이 문제는 둘 중 아무거나 써도 결과가 같지만, "세 번째 요소"라고 위치로 주어졌으니 `remove(2)`가 의도에 맞는다.

> ⚠ **주의: `Integer` 리스트에서의 함정** — 숫자를 담은 리스트에서는 두 버전이 헷갈린다(실행 결과의 `Integer 리스트 : [10, 20]`).
> ```java
> List<Integer> nums = new ArrayList<>(List.of(10, 20, 30, 2));
> nums.remove(2);                    // 인덱스 2(=30)를 지움 → [10, 20, 2]
> nums.remove(Integer.valueOf(2));   // 값 2를 지움         → [10, 20]
> ```
> `remove(2)`의 `2`는 `int`라서 컴파일러가 **오토박싱하지 않고 인덱스 버전**을 고른다. 값 2를 지우고 싶으면 `Integer.valueOf(2)`처럼 **객체로 넘겨야** 한다(1번 문제의 오토박싱이 언제 일어나는지가 여기서 중요하다).

> ⚠ **주의: 반복문으로 여러 개 지울 때** — 요소를 지우면 뒤 원소가 앞으로 당겨지기 때문에, 인덱스를 0부터 올리면서 지우면 **원소를 건너뛰는** 버그가 생긴다.
> ```java
> for (int i = 0; i < list.size(); i++) {           // ❌ 지운 뒤 당겨진 원소를 건너뜀
>     if (list.get(i).startsWith("B")) list.remove(i);
> }
> for (int i = list.size() - 1; i >= 0; i--) {      // ✅ 방법 1 : 뒤에서부터 지우기
>     if (list.get(i).startsWith("B")) list.remove(i);
> }
> list.removeIf(s -> s.startsWith("B"));            // ✅ 방법 2 : removeIf (Java 8 이상)
> ```
> 3-(e)에서 본 것처럼 for-each 안에서 `remove()`를 호출하면 `ConcurrentModificationException`이 나는 것도 똑같이 주의한다.

### (d) 정렬: `Collections.sort()`

`Collections.sort(list)`를 호출하면 문자열이 **사전순**(알파벳순)으로 정렬된다. 첫 글자 기준 B → G → O → R → W 순서이다.

| 정렬 전 | Red | Green | Orange | White | Black |
|---|---|---|---|---|---|
| **정렬 후** | Black | Green | Orange | Red | White |

- `Collections`는 컬렉션을 다루는 **유틸리티 클래스**이다. `static` 메소드라서 객체를 만들지 않고 클래스 이름으로 바로 호출한다.
- 반환값이 없는 `void`이고, **원래 리스트 자체를 정렬된 순서로 바꾼다.** Java 8부터는 `list.sort(null);`로도 같은 결과를 얻는다.
- **정렬 기준:** `Collections.sort()`는 원소의 `compareTo()` 메소드로 두 값의 크기를 비교한다. `String`, `Integer`, `Double` 등은 `Comparable` 인터페이스를 구현하고 있어서 자기들끼리 비교하는 기준이 정해져 있다(String은 사전순, Integer는 숫자 크기순). 직접 만든 클래스를 정렬하려면 `Comparable`을 구현해야 한다(실습 collections1 5번의 `Fruit`, 강의의 `Cat`).
  ```java
  "Black".compareTo("Green")    // 음수 → Black이 앞
  "Red".compareTo("Orange")     // 양수 → Red가 뒤
  "Red".compareTo("Red")        // 0    → 같음
  ```
- **내림차순:** 두 번째 인자로 `Comparator`(비교 기준)를 넘기면 정렬 방향을 바꿀 수 있다. `Collections.sort(list, Collections.reverseOrder());` → `[White, Red, Orange, Green, Black]`(실행 결과의 `내림차순`). `list.sort(Comparator.reverseOrder());`도 같은 뜻이다.

> ⚠ **주의: 대문자가 소문자보다 앞에 온다** — 문자열의 사전순은 실제로는 **유니코드 값 순서**이고, 대문자(A\~Z: 65\~90)가 소문자(a\~z: 97\~122)보다 값이 작다.
> ```java
> List<String> m = new ArrayList<>(List.of("banana", "Cherry", "apple"));
> Collections.sort(m);                        // [Cherry, apple, banana] ← 대문자 C가 맨 앞
> m.sort(String.CASE_INSENSITIVE_ORDER);      // [apple, banana, Cherry] ← 대소문자 무시
> ```
> 이 문제는 모든 색 이름이 대문자로 시작해서 신경 쓸 필요가 없지만, 섞여 있으면 `CASE_INSENSITIVE_ORDER`를 쓴다.

- **원본을 남기고 정렬하기:** `Collections.sort()`는 원본을 바꾸므로, 원본이 필요하면 3-(a)에서 배운 **복사 생성자**로 복사본을 만들어 정렬한다(`List<String> sorted = new ArrayList<>(list); Collections.sort(sorted);`).
- **(참고) HashSet은 정렬할 수 없다.** `Collections.sort()`는 List만 받는다. 정렬된 결과가 필요하면 `new ArrayList<>(hSet)`로 리스트로 옮겨서 정렬하거나, 넣는 즉시 정렬되는 `TreeSet`을 쓴다. 3-(c)에서 TreeSet이 `[Black, Green, Red, White]`처럼 알파벳순으로 출력된 것도 내부에서 `compareTo()`로 비교해 정렬하기 때문이다.

### (e) 일부 추출: `subList()`

"처음 세 개"는 인덱스 0, 1, 2이다. `subList(0, 3)`을 호출한다. **끝 인덱스 3은 결과에 들어가지 않는다.**

| 인덱스 | 0 | 1 | 2 | 3 | 4 |
|---|---|---|---|---|---|
| 요소 | Red | Green | Orange | White | Black |
| `subList(0, 3)` | ✅ | ✅ | ✅ | ❌ (끝, 미포함) | ❌ |

- 범위는 **시작 포함, 끝 미포함**이다. 수학 기호로 쓰면 `[from, to)`이고, 추출되는 개수는 `to − from` = 3 − 0 = 3개이다. String의 `substring(0, 3)`(6강)도 똑같이 끝을 포함하지 않으니 같이 외워 두면 좋다.
  ```java
  list.subList(0, 3);   // 인덱스 0, 1, 2 → [Red, Green, Orange]
  list.subList(2, 5);   // 인덱스 2, 3, 4 → [Orange, White, Black]
  list.subList(3, 3);   // 시작 = 끝 → [] (빈 리스트)
  ```

> ⚠ **주의: subList는 복사본이 아니라 원본의 "창(view)"이다** — 가장 중요한 부분이다. `subList()`는 새 리스트를 만들지 않고 **원본의 일부분을 보여 주는 창**을 돌려준다. 그래서 subList를 바꾸면 **원본도 바뀐다**(실행 결과의 `sub.set(0, "Pink") 후 원본 : [Pink, Green, Orange, White, Black]`). 3-(a)에서 배운 **대입(`=`)과 복제의 차이**와 같은 원리이다.
>
> 원본에 영향을 주지 않으려면 3-(a)의 **복사 생성자**로 감싸서 독립된 새 리스트를 만든다.
> ```java
> List<String> copy = new ArrayList<>(list.subList(0, 3));
> copy.set(0, "Blue");   // list는 그대로, copy만 [Blue, Green, Orange]
> ```

> ⚠ **주의: subList를 만든 뒤 원본 크기를 바꾸면 예외** — `List<String> sub = list.subList(0, 3); list.add("Yellow");` 다음에 `sub`을 쓰면 `ConcurrentModificationException`이 난다. 창(view)이 가리키던 원본이 바뀌어서 subList를 더 이상 믿을 수 없게 되기 때문이다. subList를 오래 쓸 거라면 복사본으로 만들어 두는 것이 안전하다.

| 호출 | 결과 |
|---|---|
| `subList(0, 6)` | ❌ `IndexOutOfBoundsException` (끝은 최대 `size()` = 5) |
| `subList(-1, 3)` | ❌ `IndexOutOfBoundsException` |
| `subList(3, 1)` | ❌ `IllegalArgumentException` (시작 > 끝) |

끝 인덱스는 `size()`**까지** 허용된다. (a)의 `get()`이 `size() - 1`까지만 가능했던 것과 다르니 주의한다. 그래서 "마지막 2개"는 `list.subList(list.size() - 2, list.size())`로 구한다.

**(참고) subList로 범위 삭제하기** — 창이 원본과 연결되어 있다는 성질을 이용하면, 일정 범위를 한 번에 지울 수 있다. `list.subList(1, 3).clear();`는 인덱스 1, 2를 원본에서 삭제한다. (c)의 `remove(index)`를 반복문으로 여러 번 호출하는 것보다 간단하고, 인덱스가 당겨져서 원소를 건너뛰는 실수도 생기지 않는다.

### (f) 결합: `addAll()`

첫 번째 리스트는 5개, 두 번째는 4개이다. 새 배열은 첫 번째 리스트 **뒤에** 두 번째 리스트를 그대로 이어 붙인 것이다. Red, Green, Black, Pink가 **두 번씩** 들어 있으니 중복을 없애지 않고 합친 것이다. 빈 리스트 `newList`를 만들고 `addAll()`로 list1, list2를 차례로 넣는다. 크기는 5 + 4 = **9**이다.

| 인덱스 | 0 \~ 4 | 5 \~ 8 |
|---|---|---|
| 출처 | list1 (Red, Green, Black, White, Pink) | list2 (Red, Green, Black, Pink) |

- `add(x)`가 원소 **하나**를 붙인다면, `addAll(c)`는 컬렉션 **전체**를 한 번에 붙인다. 반환값은 `boolean`이고, 리스트가 바뀌었으면 `true`이다.
- **왜 새 리스트를 만들었나? (원본 보호)** — `list1.addAll(list2);`로 해도 결합은 되지만 list1 자체가 9개로 바뀐다. 문제의 실행 결과에서 결합 뒤에도 첫 번째 리스트가 따로 있는 것처럼 보이므로, **원본을 건드리지 않고 새 리스트에 담는 방식**이 깔끔하다. 3-(a)의 복사 생성자를 쓰면 한 줄 줄일 수 있다(`List<String> newList = new ArrayList<>(list1); newList.addAll(list2);`).
- **`addAll(index, c)`:** (b)의 `add(index, x)`처럼 위치를 지정해서 통째로 끼워 넣을 수도 있다. `m.addAll(1, list2)`는 인덱스 1 자리에 list2 전체가 들어가고, 원래 있던 원소들은 뒤로 밀려난다.

> ⚠ **주의: 같은 `addAll`인데 List와 Set은 결과가 다르다** — 3-(d)에서 HashSet의 `addAll()`은 합집합이었다. 같은 메소드라도 담는 컬렉션에 따라 결과가 달라진다.
>
> | 담는 컬렉션 | 중복 | 결과 |
> |---|---|---|
> | ArrayList | 허용 | `[Red, Green, Black, White, Pink, Red, Green, Black, Pink]` (9개) ← 이 문제 |
> | LinkedHashSet | 제거, 순서 유지 | `[Red, Green, Black, White, Pink]` (5개) |
> | HashSet | 제거, 순서 무작위 | `[Red, White, Pink, Black, Green]` (5개) |
>
> "중복 없이 합쳐라"는 문제가 나오면 Set을 쓴다(실행 결과의 `LinkedHashSet 으로 합치기`).

> ⚠ **주의: `List.of()`로 만든 리스트에는 추가할 수 없다** — `List.of()`(Java 9 이상)는 **변경할 수 없는 리스트**를 만든다. `List<String> x = List.of("A"); x.add("B");`나 `x.addAll(list2);`는 `UnsupportedOperationException`이다. 결합 결과를 담을 리스트는 꼭 `new ArrayList<>()`로 만든다. 위 (c)의 `new ArrayList<>(List.of(10, 20, 30, 2))`도 같은 이유로 한 번 감싼 것이다.

### 4번 전체 정리

| 문제 | 작업 | 메소드 | 시간 |
|---|---|---|---|
| (a) | 인덱스로 검색 | `get(i)` | O(1) |
| (b) | 요소 업데이트 | `set(i, x)` | O(1) |
| (c) | 요소 제거 | `remove(i)` | O(n) |
| (d) | 정렬 | `Collections.sort(list)` | O(n log n) |
| (e) | 일부 추출 | `subList(from, to)` | O(1) (창만 만듦) |
| (f) | 두 리스트 결합 | `addAll(c)` | O(c의 크기) |

[🏠 12주차 학습 가이드](../../README.md)

---

[🏠 12주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/collections1/README.md) · **[📮 과제](README.md)**

[◀ 12주차 실습 · collections2](../../3-practice/collections2/README.md) · 다음: [12주차 과제 · collections2 ▶](../collections2/README.md)
