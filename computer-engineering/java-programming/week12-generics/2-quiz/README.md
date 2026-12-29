# 12주차 퀴즈

[🏠 12주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [12주차 실습 · collections1 ▶](../3-practice/collections1/README.md)

| 파일 | 내용 |
|---|---|
| [GenericCollectionQuiz.java](#지네릭과-컬렉션-지네릭-메소드--타입-제한--arraylist--linkedlist--hashmap) | 1번 `printArray()` 오버로딩 vs 지네릭 메소드(⚠ `int[]`는 `T[]`에 못 넘김), 2번 지네릭 `max()`(`<T extends Comparable<T>>`, ⚠ `max(6, 3.52)`는 컴파일 오류), 3번 `ArrayList<Double>`의 평균, 4번 `LinkedList<Employee>` 월급 인상(⚠ `setSalary`의 반환형), 5번 `HashMap` 반복(`entrySet()`) |

---

## 지네릭과 컬렉션 (지네릭 메소드 · 타입 제한 · ArrayList · LinkedList · HashMap)

`12강 퀴즈` · 📄 [`GenericCollectionQuiz.java`](GenericCollectionQuiz.java)

| 문제 | 메소드 |
|---|---|
| 1. `printArray()`를 ❶ 메소드 오버로딩으로, ❷ 지네릭 메소드로 작성하기 | `q1()` |
| 2. 두 값 중 최대값을 반환하는 지네릭 메소드 `max()`와, `max(6, 3.52)` 호출의 문제점 | `q2()` |
| 3. `double`형의 ArrayList를 매개변수로 받아 평균을 구하는 메소드 | `q3()` |
| 4. `Employee`타입의 LinkedList를 받아 월급을 `rate`만큼 올리는 메소드와 출력하는 메소드 | `q4()` |
| 5. `String` 키와 `int` 값을 가지는 맵을 처음부터 끝까지 반복하며 출력하기 | `q5()` |

한 파일 안에서 실행하려고 각 문제를 `q1()` \~ `q5()` 메소드로 나누고, 4번의 `Employee`는 `static` 중첩 클래스로 넣었다. 원래는 이클립스에서 `ArrayTest1`, `ArrayTest2`, `GenericMax`, `Test` 클래스로 작성했던 코드이다. 💡 표시가 있는 줄은 확인용으로 덧붙인 코드이다.

**실행 결과**

```text
===== 1 =====
---- ❶ 메소드 오버로딩 ----
[ 1 , 2 , 3 , 4 , 5 ,  ]
[ 1.1 , 2.2 , 3.3 , 4.4 , 5.5 ,  ]
---- ❷ 지네릭 메소드 ----
[ 1 , 2 , 3 , 4 , 5 ,  ]
[ 1.1 , 2.2 , 3.3 , 4.4 , 5.5 ,  ]
[ one , two ,  ]
===== 2 =====
6
6.78
banana
6.0 6.0 6.0
6.0
===== 3 =====
평균 : 4.0
빈 리스트의 평균 : 0.0
List<Integer> 의 평균 : 2.5
===== 4 =====
월급 : 3.0
월급 : 4.0
월급 : 5.0
----------
월급 : 3.6
월급 : 4.8
월급 : 6.0
----------
===== 5 =====
key = key1, value = 5
key = key2, value = 6
key = key3, value = 7
---- ① keySet() + get() ----
key = key1, value = 5
key = key2, value = 6
key = key3, value = 7
---- ② Iterator ----
key = key1, value = 5
key = key2, value = 6
key = key3, value = 7
---- ③ forEach + 람다 ----
key = key1, value = 5
key = key2, value = 6
key = key3, value = 7
```

## 1. 배열을 출력하는 `printArray()` (오버로딩 vs 지네릭 메소드)

❶ 아래의 메인이 실행되도록 `printArray()` 메소드를 정의하시오.

```java
public static void main(String[] args) {
    int[] arr1 = new int[] {1,2,3,4,5};
    printArray(arr1);

    double[] arr2 = new double[] {1.1, 2.2, 3.3, 4.4, 5.5};
    printArray(arr2);
}
```

```text
[ 1 , 2 , 3 , 4 , 5 ,  ]
[ 1.1 , 2.2 , 3.3 , 4.4 , 5.5 ,  ]
```

❷ `printArray` 메소드를 중복 정의하지 말고 어떤 타입의 배열도 받을 수 있도록 지네릭 함수로 구현하여 보라. 즉, 메소드 하나로 여러 타입의 배열을 표시할 수 있도록 하라. 필요하면 메인도 일부 수정하라.

### ❶ 메소드 오버로딩

- `main`이 `static` 메소드이므로, 객체를 만들지 않고 `printArray(arr1)`처럼 바로 호출하려면 `printArray`도 `static`이어야 한다.
- `arr1`은 `int[]`, `arr2`는 `double[]`이다. 이름은 같고 매개변수 타입만 다른 메소드 두 개를 만들면(메소드 오버로딩, 7강), 컴파일러가 인자의 타입을 보고 알맞은 메소드를 고른다.

### ❷ 지네릭 메소드

```java
public static <T> void printArray(T[] arr)
```

- `<T>`는 "이 메소드에서 `T`라는 타입 변수를 쓰겠다"는 선언이다. **반환형(`void`) 바로 앞**에 쓴다. `T`는 Type의 약자로 관례상 쓰는 이름이며, 다른 이름을 써도 된다.
- `T[] arr`는 `T` 타입의 배열을 매개변수로 받는다는 뜻이다. `Integer[]`를 넘기면 `T`가 `Integer`로, `Double[]`을 넘기면 `Double`로 추론된다(타입 추론). `String[]` 등 다른 객체 배열도 그대로 출력할 수 있다.

> ⚠ **주의: 메인을 고쳐야 하는 이유** — 자바의 지네릭은 **기본 자료형(`int`, `double`, `char`, `boolean` 등)을 지원하지 않는다.** `T` 자리에는 참조 자료형만 올 수 있으므로 `int[]`를 `T[]`에 그대로 넘기면 컴파일 오류가 난다. 기본형 배열을 래퍼 클래스(10강) 배열로 바꾼다.
> - `int[]` → `Integer[]`
> - `double[]` → `Double[]`
>
> `new Integer[] {1, 2, 3, 4, 5}`처럼 `int` 리터럴을 그대로 넣어도 되는 것은 자바가 `int`를 `Integer`로 자동 변환해 주기 때문이다(오토박싱).

| 구분 | ❶ 메소드 오버로딩 | ❷ 지네릭 메소드 |
|---|---|---|
| 특징 | 타입마다 메소드를 따로 작성 | 메소드 **하나로** 여러 타입 처리 |
| 유지보수 | `String[]`, `Character[]` 등이 추가되면 메소드를 계속 복사해서 만들어야 함(중복 코드 증가) | 새 타입의 배열이 추가되어도 메소드를 추가할 필요 없음(코드 재사용) |
| 기본형 지원 | `int[]`, `double[]` 등 기본형 직접 사용 가능 | 기본형 직접 사용 불가(`Integer[]`, `Double[]` 등 래퍼 클래스 필요) |

★ 자바의 지네릭은 참조 자료형을 사용해야 한다.

💡 이 파일에는 `printArray(int[])`, `printArray(double[])`, `<T> printArray(T[])`가 함께 있다. `int[]`를 넘기면 `printArray(int[])`가, `Integer[]`를 넘기면 지네릭 메소드가 호출된다.

<!-- code: GenericCollectionQuiz.java#q1,printArray* -->
```java
// 1. 배열을 출력하는 printArray() : ❶ 메소드 오버로딩, ❷ 지네릭 메소드
static void q1() {
    System.out.println("---- ❶ 메소드 오버로딩 ----");
    int[] arr1 = new int[] {1, 2, 3, 4, 5};
    printArray(arr1);                          // printArray(int[]) 호출
    double[] arr2 = new double[] {1.1, 2.2, 3.3, 4.4, 5.5};
    printArray(arr2);                          // printArray(double[]) 호출

    System.out.println("---- ❷ 지네릭 메소드 ----");
    Integer[] arr3 = new Integer[] {1, 2, 3, 4, 5};      // 기본형 배열을 참조형(Integer, Double) 배열로 수정
    printArray(arr3);                          // <T> printArray(T[]) 호출, T = Integer
    Double[] arr4 = new Double[] {1.1, 2.2, 3.3, 4.4, 5.5};
    printArray(arr4);                          // T = Double
    String[] arr5 = {"one", "two"};            // 💡 String[] 도 같은 메소드로 출력된다
    printArray(arr5);
}

// ❶ int 형 배열을 출력하는 메소드
public static void printArray(int[] arr) {
    System.out.print("[ ");
    for (int i = 0; i < arr.length; i++) {
        System.out.print(arr[i] + " , ");
    }
    System.out.println(" ]");
}

// ❶ double 형 배열을 출력하는 메소드 (오버로딩)
public static void printArray(double[] arr) {
    System.out.print("[ ");
    for (int i = 0; i < arr.length; i++) {
        System.out.print(arr[i] + " , ");
    }
    System.out.println(" ]");
}

// ❷ 어떤 참조 타입의 배열도 받을 수 있는 지네릭 메소드
public static <T> void printArray(T[] arr) {
    System.out.print("[ ");
    for (T element : arr) {                    // 향상된 for 문
        System.out.print(element + " , ");
    }
    System.out.println(" ]");
}
```
<!-- /code -->

## 2. 두 값 중 최대값을 반환하는 지네릭 메소드 `max()`

❶ 두 개의 값 중에서 최대값을 반환하는 메소드 `max()`를 지네릭 함수로 작성하여 보라.

❷ 다음과 같은 문장으로 `max()`를 호출해 보자. 문제가 발생하는가?

```java
int i = max(5,6);
double f = max(6.78, 3.52);
double g = max(6, 3.52);
```

### ❶ 타입 제한(bounded type)이 필요한 이유

```java
public static <T> T max(T a, T b) {
    return (a > b) ? a : b;   // ❌ 컴파일 오류
}
```

- `>` 연산자는 `int`, `double` 같은 **기본 타입에만** 쓸 수 있다. `T`는 항상 **참조 타입**(객체)이다.
- 아무 객체나 크기 비교가 되는 것도 아니다.

그래서 `T`를 "비교할 수 있는 타입"으로 제한한다.

```java
<T extends Comparable<T>>
```

- "`T`는 자기 자신과 비교할 수 있는(`compareTo()`를 가진) 타입만 된다"는 뜻이다. 그러면 메소드 안에서 `a.compareTo(b)`를 안전하게 호출할 수 있다.
  - `a.compareTo(b) > 0`이면 `a`가 크다.
  - `a.compareTo(b) == 0`이면 둘이 같다.
  - `a.compareTo(b) < 0`이면 `b`가 크다.
- `Integer`, `Double`, `String`은 모두 `Comparable`을 구현하고 있어서 그대로 쓸 수 있다. 문자열은 사전 순으로 비교한다(`max("apple", "banana")` → `banana`).
- `extends`는 클래스 상속뿐 아니라 **인터페이스 구현**의 의미로도 쓴다(지네릭의 타입 제한에서는 `implements`라고 쓰지 않는다). → 강의 노트 [12-1의 `? extends`](../1-lecture/12-1-generic-classes-methods-wildcards.md#5--extends--상위-타입-제한)

### ❷ 호출 시 문제가 생기는가?

| 문장 | 결과 | 추론된 `T` |
|---|---|---|
| `int i = max(5, 6);` | 정상 | `Integer` |
| `double f = max(6.78, 3.52);` | 정상 | `Double` |
| `double g = max(6, 3.52);` | **컴파일 오류** | 추론 불가 |

1. `int i = max(5, 6);` → `5`와 `6`이 `Integer`로 자동 박싱되어 `T = Integer`가 된다. 반환된 `Integer`가 자동 언박싱되어 `int i`에 들어간다.
2. `double f = max(6.78, 3.52);` → 두 값 모두 `Double`로 박싱되므로 `T = Double`이다.
3. `double g = max(6, 3.52);` → **컴파일 오류**
   - `6`은 `int`이므로 `Integer`로, `3.52`는 `double`이므로 `Double`로 박싱된다.
   - 그런데 `max(T a, T b)`는 **두 인자가 같은 타입 `T`**여야 한다. 컴파일러는 `Integer`와 `Double`을 모두 받을 수 있는 공통 타입을 찾는다.
   - 공통 상위 타입은 `Number`나 `Object` 정도인데, 이들은 `Comparable<T>`를 구현하지 않아서 `T extends Comparable<T>` 조건을 만족하지 못한다. `Integer`는 `Comparable<Integer>`, `Double`은 `Comparable<Double>`이라서 **서로 비교할 수 없는 타입**이다.

```text
error: method max in class M cannot be applied to given types;
  required: T,T
  found:    int,double
  reason: inference variable T has incompatible bounds
    equality constraints: Integer,Double
```

> ⚠ **주의:** 일반 산술식 `6 + 3.52`에서는 `int`가 `double`로 자동 형변환(2강)된다. 하지만 **박싱된 타입끼리는 이런 자동 변환이 없다.** `Integer`는 `Double`로 바뀌지 않는다. 이 점이 이 문제의 핵심이다.

**해결 방법**

```java
double g = max(6.0, 3.52);                          // 방법 1 : 리터럴을 double 로
double g = max((double) 6, 3.52);                   // 방법 2 : 명시적 형변환
double g = GenericCollectionQuiz.<Double>max(6.0, 3.52);   // 방법 3 : 타입을 직접 지정
```

방법 3에 `max(6, 3.52)`를 그대로 넣으면 여전히 오류가 난다. `int`는 `Double`로 박싱되지 않기 때문이다. 또는 서로 다른 숫자 타입끼리 비교하는 메소드를 따로 만들 수도 있다(`maxNumber()`).

```java
public static <T extends Number, U extends Number> double maxNumber(T a, U b) {
    return Math.max(a.doubleValue(), b.doubleValue());
}
```

**정리**

1. 지네릭 타입 `T`에는 참조 타입만 올 수 있다. 기본 타입은 자동으로 박싱되어 들어간다.
2. `T` 객체끼리는 `>`로 비교할 수 없다. 그래서 `<T extends Comparable<T>>`로 제한하고 `compareTo()`를 쓴다.
3. `max(T a, T b)`는 두 인자의 타입이 같아야 한다.
4. 따라서 `max(6, 3.52)`는 `Integer`와 `Double`이 섞여 `T`를 추론할 수 없어 컴파일 오류가 난다. 나머지 두 문장은 정상이다.

<!-- code: GenericCollectionQuiz.java#q2,max,maxNumber -->
```java
// 2. 두 개의 값 중에서 최대값을 반환하는 메소드 max() 를 지네릭 함수로 작성
static void q2() {
    int i = max(5, 6);                         // T = Integer
    double f = max(6.78, 3.52);                // T = Double
    System.out.println(i);
    System.out.println(f);
    System.out.println(max("apple", "banana"));   // 문자열도 가능 (사전 순)

    // double g = max(6, 3.52);                // ❌ 컴파일 오류 : inference variable T has incompatible bounds
    double g1 = max(6.0, 3.52);                // ✅ 방법 1 : 리터럴을 double 로
    double g2 = max((double) 6, 3.52);         // ✅ 방법 2 : 명시적 형변환
    double g3 = GenericCollectionQuiz.<Double>max(6.0, 3.52);   // ✅ 방법 3 : 타입을 직접 지정
    System.out.println(g1 + " " + g2 + " " + g3);
    System.out.println(maxNumber(6, 3.52));    // 💡 서로 다른 숫자 타입끼리 비교하는 메소드
}

// T 는 Comparable<T> 를 구현한 타입이어야 한다 (비교가 가능해야 하므로)
public static <T extends Comparable<T>> T max(T a, T b) {
    return (a.compareTo(b) >= 0) ? a : b;
}

// 💡 다른 풀이 : 서로 다른 숫자 타입(Integer, Double)끼리 비교
public static <T extends Number, U extends Number> double maxNumber(T a, U b) {
    return Math.max(a.doubleValue(), b.doubleValue());
}
```
<!-- /code -->

## 3. `double`형의 ArrayList를 받아 평균을 구하는 메소드

```java
public class Test {
    public static void main(String[] args) {
        ArrayList<Double> lst = new ArrayList<Double>();

        lst.add(3.0);
        lst.add(4.0);
        lst.add(5.0);

        double avg = getAverage(lst);
        System.out.println("평균 : " + avg);
    }
}
```

정답: `public static double getAverage(ArrayList<Double> list)`를 작성한다. 출력은 `평균 : 4.0`이다.

| 부분 | 의미 |
|---|---|
| `static` | `main()`이 `static`이므로 객체를 만들지 않고 바로 호출하려면 `static`이어야 한다. 빠지면 `non-static method cannot be referenced from a static context` 오류가 난다. |
| `double` | 평균값을 반환하므로 반환형은 `double`이다. |
| `ArrayList<Double>` | 매개변수 타입은 `main`에서 넘기는 `lst`의 타입과 같아야 한다. |

- **왜 `ArrayList<double>`이 아니라 `ArrayList<Double>`인가?** 지네릭에는 참조 타입만 넣을 수 있다. `double` 같은 기본 타입 대신 래퍼 클래스를 쓴다(`int` → `Integer`, `double` → `Double`, `char` → `Character`, `boolean` → `Boolean`).
- **자동 박싱과 자동 언박싱:** `lst.add(3.0)`에서 `double 3.0`이 `Double` 객체로 바뀌고(자동 박싱), `for (double value : list)`에서 `Double` 객체가 `double` 값으로 바뀐다(자동 언박싱). 그래서 `sum += value`처럼 일반 산술 연산을 그대로 쓸 수 있다.
- **향상된 for 문:** 리스트의 요소를 처음부터 끝까지 하나씩 꺼내 `value`에 넣는다. 인덱스를 쓰려면 `for (int i = 0; i < list.size(); i++) sum += list.get(i);`처럼 쓴다. 배열은 `length`를 쓰지만 ArrayList는 `size()` **메소드**를 쓰고, `arr[i]` 대신 `get(i)`로 요소를 꺼낸다.
- **빈 리스트 처리:** 리스트가 비어 있으면 `0.0 / 0`이 된다. `double` 나눗셈이라 예외는 나지 않지만 결과가 `NaN`(Not a Number)이 된다. 그래서 `isEmpty()`로 먼저 확인한다. 정수끼리 `0 / 0`을 계산하면 `ArithmeticException`이 난다(11강).
- **`sum`을 `double`로 선언하는 이유:** `int sum`으로 선언하면 `sum += value`에서 소수점이 잘리고, `sum / list.size()`가 정수 나눗셈이 되어 평균이 틀린다.

**다른 풀이**

```java
// ① 스트림 사용 (Java 8 이상)
public static double getAverage(ArrayList<Double> list) {
    return list.stream()
               .mapToDouble(Double::doubleValue)
               .average()
               .orElse(0.0);   // 빈 리스트면 0.0
}
```

② 와일드카드로 일반화(`getAverageOfNumbers()`): `List<? extends Number>`로 받으면 `ArrayList<Integer>`, `ArrayList<Double>`, `LinkedList<Long>`처럼 숫자를 담은 리스트라면 모두 받을 수 있다. 매개변수를 `ArrayList` 대신 인터페이스 `List`로 받으면 더 유연하다.

> ⚠ **주의:** 매개변수를 `ArrayList<Number>`로 선언하면 `ArrayList<Double>`을 넘길 수 없다. `Double`이 `Number`의 하위 클래스이더라도 `ArrayList<Double>`은 `ArrayList<Number>`의 하위 타입이 아니기 때문이다. 지네릭은 이렇게 **불공변**(invariant)이다. 그래서 와일드카드 `?`가 필요하다. → 강의 노트 [12-1](../1-lecture/12-1-generic-classes-methods-wildcards.md#5--extends--상위-타입-제한)

<!-- code: GenericCollectionQuiz.java#q3,getAverage,getAverageOfNumbers -->
```java
// 3. double 형의 ArrayList 를 매개 변수로 받아서 평균을 구하는 함수
static void q3() {
    ArrayList<Double> lst = new ArrayList<Double>();

    lst.add(3.0);
    lst.add(4.0);
    lst.add(5.0);

    double avg = getAverage(lst);
    System.out.println("평균 : " + avg);

    System.out.println("빈 리스트의 평균 : " + getAverage(new ArrayList<Double>()));   // 💡 확인용
    System.out.println("List<Integer> 의 평균 : " + getAverageOfNumbers(List.of(1, 2, 3, 4)));
}

public static double getAverage(ArrayList<Double> list) {
    if (list.isEmpty()) {                      // 빈 리스트일 때의 처리 (0.0 / 0 → NaN 방지)
        return 0.0;
    }

    double sum = 0.0;
    for (double value : list) {                // Double → double 자동 언박싱
        sum += value;
    }
    return sum / list.size();
}

// 💡 다른 풀이 : 와일드카드로 일반화 (숫자를 담은 리스트라면 모두 받는다)
public static double getAverageOfNumbers(List<? extends Number> list) {
    double sum = 0.0;
    for (Number n : list) {
        sum += n.doubleValue();
    }
    return list.isEmpty() ? 0.0 : sum / list.size();
}
```
<!-- /code -->

## 4. `LinkedList<Employee>`의 월급을 `rate`만큼 올리기

```java
class Employee {
    private double salary;

    public Employee(double salary) {this.salary = salary;}
    public double getSalary() {return this.salary;}
    public double setSalary(double salary) {this.salary = salary;}
}

public class Test {
    public static void main(String[] args) {
        LinkedList<Employee> lst = new LinkedList<Employee>();

        lst.add(new Employee(3.0));
        lst.add(new Employee(4.0));
        lst.add(new Employee(5.0));
        printSalary(lst);
        raiseSalary(lst, 0.2);
        printSalary(lst);
    }
}
```

> ⚠ **주의: 먼저 고쳐야 할 오류** — 문제에 주어진 `setSalary()`는 그대로 쓰면 컴파일 오류가 난다(`error: missing return statement`). 반환형을 `double`로 선언했는데 `return` 문이 없기 때문이다. setter는 값을 저장만 하고 돌려줄 것이 없으므로 반환형을 `void`로 바꾼다.
> ```java
> public double setSalary(double salary) {this.salary = salary;}   // ❌
> public void setSalary(double salary) {this.salary = salary;}     // ✅
> ```

- **리스트에는 객체 자체가 아니라 참조가 들어 있다.** `new Employee(3.0)`은 힙 메모리에 객체를 만들고, 리스트에는 그 객체를 가리키는 참조가 저장된다. `raiseSalary(lst, 0.2)`를 호출하면 메소드의 `list`도 **같은 리스트 객체**를 가리킨다. 자바는 항상 값으로 전달(call by value)하지만, 이때 복사되는 값이 참조이다(7강 인수 전달). 그래서 메소드 안에서 `e.setSalary(...)`로 바꾼 내용이 `main`의 `lst`에도 그대로 반영되고, 메소드가 아무것도 반환하지 않아도(`void`) 된다.
  ```text
  main 의 lst  ──┐
                 ├──> [LinkedList] ──> Employee(3.0), Employee(4.0), Employee(5.0)
  메소드의 list ─┘
  ```
- **for-each에서 객체 수정은 되지만, 변수 교체는 안 된다.**
  ```java
  for (Employee e : list) {
      e.setSalary(...);           // ✅ 원본 객체가 바뀐다
      e = new Employee(100.0);    // ❌ 지역 변수 e 만 바뀌고 리스트는 그대로
  }
  ```
  `e`는 리스트 요소를 가리키는 지역 변수의 복사본이다. 3번의 `ArrayList<Double>`과 비교하면, `Double`은 **불변(immutable)** 객체라서 for-each로 값을 바꿀 수 없지만 `Employee`는 setter가 있는 가변 객체라서 수정할 수 있다.
- **캡슐화:** `salary`는 `private`이므로 `Test` 클래스에서 `e.salary`로 접근하면 컴파일 오류가 난다. 반드시 getter/setter를 거친다. 그러면 나중에 setter 안에 "음수 월급 금지" 같은 검증 코드를 넣을 수 있다.
- **LinkedList와 ArrayList:** 둘 다 `List` 인터페이스를 구현하므로 `add()`, `size()`, for-each 사용법은 같다. LinkedList에서 `for (int i...; list.get(i))`를 쓰면 매번 처음부터 노드를 따라가므로 비효율적이다. 그래서 이 문제처럼 for-each(내부적으로 Iterator 사용)로 순회하는 것이 좋다. → 강의 노트 [12-4](../1-lecture/12-4-queue-priorityqueue-linkedlist.md)

| 항목 | ArrayList | LinkedList |
|---|---|---|
| 내부 구조 | 배열 | 노드끼리 연결된 이중 연결 리스트 |
| `get(i)` (인덱스 접근) | 빠름 O(1) | 느림 O(n) |
| 앞이나 중간에 삽입·삭제 | 느림 (요소를 밀어야 함) | 빠름 (연결만 바꾸면 됨) |

> 💡 **참고: 부동소수점 오차** — 인상 식을 `e.getSalary() * (1 + rate)`로 쓰면 첫 번째 결과가 `3.6`이 아니라 `3.5999999999999996`으로 출력된다. `double`은 0.2나 1.2 같은 소수를 2진수로 정확히 표현하지 못하기 때문이다(`3.0 + 3.0 * 0.2`는 우연히 `3.6`으로 출력된다). 출력을 깔끔하게 하려면 `System.out.printf("월급 : %.1f%n", e.getSalary());`처럼 형식을 지정한다. 실제 금액 계산에는 `BigDecimal`을 쓴다.

💡 매개변수를 `LinkedList` 대신 인터페이스 `List`로 받으면(`raiseSalary(List<Employee> list, double rate)`) `ArrayList<Employee>`도 넘길 수 있다.

<!-- code: GenericCollectionQuiz.java#q4,raiseSalary,printSalary,Employee -->
```java
// 4. Employee 타입의 LinkedList 를 매개 변수로 받아서 월급을 rate 만큼 올려 주는 메소드와 월급을 출력하는 메소드
static void q4() {
    LinkedList<Employee> lst = new LinkedList<Employee>();

    lst.add(new Employee(3.0));
    lst.add(new Employee(4.0));
    lst.add(new Employee(5.0));
    printSalary(lst);
    raiseSalary(lst, 0.2);
    printSalary(lst);
}

// 각 직원의 월급을 rate 만큼 인상
public static void raiseSalary(LinkedList<Employee> list, double rate) {
    for (Employee e : list) {
        e.setSalary(e.getSalary() + e.getSalary() * rate);
    }
}

// 각 직원의 월급 출력
public static void printSalary(LinkedList<Employee> list) {
    for (Employee e : list) {
        System.out.println("월급 : " + e.getSalary());
    }
    System.out.println("----------");
}

/** 4번 : 문제의 setSalary() 는 반환형이 double 이라 컴파일 오류 → void 로 수정 */
static class Employee {
    private double salary;

    public Employee(double salary) { this.salary = salary; }
    public double getSalary() { return this.salary; }
    public void setSalary(double salary) { this.salary = salary; }   // void 로 수정
}
```
<!-- /code -->

## 5. `HashMap<String, Integer>`를 처음부터 끝까지 반복하며 출력하기

`String`형의 key값과 `int`형의 value값을 가지는 맵의 처음부터 시작하여서 맵의 끝까지 반복하면서 key값과 value값을 출력하는 반복 루프를 작성하라.

```java
public static void main(String[] args) {
    HashMap<String, Integer> table = new HashMap<String, Integer>();
    table.put("key1", 5);
    table.put("key2", 6);
    table.put("key3", 7);

    // 맵의 처음부터 끝까지 반복하면서 key값과 value값을 출력하는 반복 루프
}
```

정답:

```java
for (Map.Entry<String, Integer> entry : table.entrySet()) {
    String key = entry.getKey();
    int value = entry.getValue();       // Integer → int 자동 언박싱
    System.out.println("key = " + key + ", value = " + value);
}
```

- **Map:** 키(key)와 값(value)을 한 쌍으로 저장하는 자료구조이다. 키는 **중복될 수 없다.** 같은 키로 다시 `put()`하면 기존 값을 덮어쓴다. 값은 중복될 수 있다. `get(key)`로 키에 해당하는 값을 찾으며, HashMap에서는 평균 O(1)이다. → 강의 노트 [12-5](../1-lecture/12-5-map-hashmap-treemap-linkedhashmap.md)
- **Map은 for-each로 바로 돌릴 수 없다.** `List`와 달리 `Map`은 `Iterable`을 구현하지 않는다(`Collection`의 하위 타입이 아니다). 그래서 맵을 컬렉션 형태의 "뷰(view)"로 바꾼 뒤 반복한다.

| 메소드 | 반환 타입 | 내용 |
|---|---|---|
| `entrySet()` | `Set<Map.Entry<K, V>>` | 키-값 쌍 전체 |
| `keySet()` | `Set<K>` | 키만 |
| `values()` | `Collection<V>` | 값만 |

- **`Map.Entry`:** 맵에 저장된 키-값 한 쌍을 나타내는 객체이다. `Map` 인터페이스 안에 정의된 중첩 인터페이스라서 `Map.Entry`라고 쓰고, `import java.util.Map;`이 필요하다. `entry.getKey()`는 키, `entry.getValue()`는 값을 돌려주고, `entry.setValue(v)`로 값을 바꾸면 원본 맵에 반영된다.

> ⚠ **주의: HashMap의 순서는 보장되지 않는다.** 이 예제는 결과가 넣은 순서대로 나오지만 우연이다. HashMap은 키의 `hashCode()`로 저장 위치(버킷)를 정하고, 반복할 때는 버킷 순서로 꺼낸다. `"key1"`, `"key2"`, `"key3"`의 해시값이 우연히 순서대로 배치되었을 뿐이다. 순서가 중요하면 다른 구현 클래스를 쓴다(`Map<String, Integer> table = new LinkedHashMap<>();`처럼 선언만 바꾸면 된다).
>
> | 클래스 | 반복 순서 |
> |---|---|
> | `HashMap` | 순서 보장 없음 (가장 빠름) |
> | `LinkedHashMap` | 넣은 순서 유지 |
> | `TreeMap` | 키 정렬 순서 (String이면 사전순) |

**다른 풀이**

| 방법 | 특징 |
|---|---|
| ① `keySet()`으로 키를 돌면서 `get()`으로 값 찾기 | 코드는 간단하지만 키마다 `get()`으로 한 번 더 검색한다. 키와 값이 모두 필요할 때는 `entrySet()`이 더 효율적이다. |
| ② `Iterator` 사용 | for-each는 내부적으로 이 코드와 똑같이 동작한다. 반복 도중 요소를 **삭제**해야 할 때는 `it.remove()`를 쓴다. for-each 안에서 `table.remove()`를 호출하면 `ConcurrentModificationException`이 난다. |
| ③ `forEach` + 람다 (Java 8 이상) | 가장 간결하다. `(key, value) -> ...`는 키와 값을 받아 실행할 동작을 람다식으로 넘기는 것이다. |

**정리**

1. 맵은 for-each로 바로 돌릴 수 없으므로 `entrySet()`, `keySet()`, `values()`로 바꿔서 반복한다.
2. 키와 값이 모두 필요하면 `entrySet()` + `Map.Entry`가 정석이다.
3. HashMap은 반복 순서를 보장하지 않는다. 넣은 순서가 필요하면 `LinkedHashMap`, 정렬 순서가 필요하면 `TreeMap`을 쓴다.

<!-- code: GenericCollectionQuiz.java#q5 -->
```java
// 5. String 형의 key 와 int 형의 value 를 가지는 맵의 처음부터 끝까지 반복하면서 key 와 value 를 출력
static void q5() {
    HashMap<String, Integer> table = new HashMap<String, Integer>();
    table.put("key1", 5);
    table.put("key2", 6);
    table.put("key3", 7);

    // 맵의 처음부터 끝까지 반복하면서 key 값과 value 값을 출력하는 반복 루프
    for (Map.Entry<String, Integer> entry : table.entrySet()) {
        String key = entry.getKey();
        int value = entry.getValue();          // Integer → int 자동 언박싱
        System.out.println("key = " + key + ", value = " + value);
    }

    System.out.println("---- ① keySet() + get() ----");   // 💡 다른 풀이
    for (String key : table.keySet()) {
        System.out.println("key = " + key + ", value = " + table.get(key));
    }

    System.out.println("---- ② Iterator ----");
    Iterator<Map.Entry<String, Integer>> it = table.entrySet().iterator();
    while (it.hasNext()) {
        Map.Entry<String, Integer> entry = it.next();
        System.out.println("key = " + entry.getKey() + ", value = " + entry.getValue());
    }

    System.out.println("---- ③ forEach + 람다 ----");
    table.forEach((key, value) ->
            System.out.println("key = " + key + ", value = " + value));
}
```
<!-- /code -->

## main

<!-- code: GenericCollectionQuiz.java#main -->
```java
public static void main(String[] args) {
    System.out.println("===== 1 =====");
    q1();
    System.out.println("===== 2 =====");
    q2();
    System.out.println("===== 3 =====");
    q3();
    System.out.println("===== 4 =====");
    q4();
    System.out.println("===== 5 =====");
    q5();
}
```
<!-- /code -->

---

[🏠 12주차 학습 가이드](../README.md) · [📖 강의 노트](../1-lecture/12-1-generic-classes-methods-wildcards.md) · [💻 예제 코드](../1-lecture/code/README.md) · **[📝 퀴즈](README.md)** · [🧪 실습](../3-practice/collections1/README.md) · [📮 과제](../4-assignment/collections1/README.md)

[◀ 12주차 강의 예제 코드](../1-lecture/code/README.md) · 다음: [12주차 실습 · collections1 ▶](../3-practice/collections1/README.md)
