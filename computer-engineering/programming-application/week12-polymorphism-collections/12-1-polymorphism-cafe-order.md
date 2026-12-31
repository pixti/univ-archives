# 12-1. 다형성 컬렉션(`List<Coffee>`)과 카페 주문 · 장바구니 시스템

[🏠 12주차 학습 가이드](README.md) · **[📖 12-1](12-1-polymorphism-cafe-order.md)** · [🏠 프로그래밍응용](../README.md)

[◀ 12주차 학습 가이드](README.md) · [🏠 프로그래밍응용](../README.md)

---

## 1. 카페 도메인 상속 계층 완성 (`Coffee` ← `Americano` / `Decaf` / `Latte`)

9~11주차에서 배운 클래스, 생성자, 캡슐화, 상속(`super`), `List` 컬렉션, 제네릭을 모두 결합해 하나의 완성된 **카페 주문 · 장바구니 · 매출 집계 시스템**을 구축한다.

![Coffee 상속 계층과 List<Coffee> 이중 다형성](images/coffee-polymorphism-hierarchy.svg)

### ① 부모 클래스 `Coffee` (공통 속성과 공통 연산)

```java
// 부모 클래스: 모든 커피 메뉴가 공통으로 갖는 데이터(name, price, count)와 기능 제공
public class Coffee {
    private String name;   // 💡 수업 원본에서는 default였으나 캡슐화 원칙상 private 권장
    private int price;
    private int count;

    // 자식 클래스들이 이름과 단가를 지정할 때 super(...)로 호출하는 생성자
    public Coffee(String name, int price, int count) {
        this.name = name;
        this.price = price;
        this.count = count;
    }

    public int getTotalPrice() {
        return price * count;
    }

    public String showOrder() {
        return this.name + ":" + this.count + "잔";
    }

    // Getter / Setter 6종 (getName/setName, getPrice/setPrice, getCount/setCount)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
}
```

### ② 자식 클래스 `Americano` · `Decaf` · `Latte`

자식 클래스는 부모로부터 `name`, `price`, `count` 필드와 `getTotalPrice()`, `showOrder()` 메서드를 그대로 물려받으므로, **자신의 메뉴명과 단가만 `super(...)`에 고정해 전달**하면 단 5줄 만에 완성된다.

```java
class Americano extends Coffee {
    // 부모 Coffee로부터 name, price, count 상속 (중복 선언 불필요!)
    public Americano(int count) {
        super("아메리카노", 2000, count);
    }
}

class Decaf extends Coffee {
    public Decaf(int count) {
        super("디카페인", 3000, count);
    }
}

class Latte extends Coffee {
    public Latte(int count) {
        super("카페라떼", 4000, count);
    }
}
```

---

## 2. ★ 이중 다형성(`List<Coffee> orderList = new ArrayList<>();`)과 향상된 `for`문

12강의 핵심 문장은 단 한 줄로 집약된다.

```java
List<Coffee> orderList = new ArrayList<>();
```

이 한 줄에는 **두 겹의 다형성(Dual Polymorphism)**이 동시에 작동한다.

1. **인터페이스 다형성 (`List` ← `ArrayList`)**: `ArrayList`의 상위 인터페이스가 `List`이므로 좌변을 `List`로 선언한다. 나중에 내부 저장소를 `LinkedList`로 교체해도 하위 코드는 전혀 수정하지 않아도 된다.
2. **상속 다형성 (`Coffee` ← `Americano`, `Decaf`, `Latte`)**: 제네릭 타입을 공통 부모 클래스 `Coffee`로 지정하면 `Americano`, `Decaf`, `Latte`처럼 서로 다른 자식 객체들을 **하나의 리스트에 업캐스팅(Upcasting)하여 함께 저장**할 수 있다.

### Step 1 (`CoffeeOrder`): 향상된 `for`문 순회와 합계 계산

```java
import java.util.ArrayList;
import java.util.List;

public class CoffeeOrder {
    public static void main(String[] args) {
        // 1. 주문 리스트 생성 (Coffee 타입의 모든 자식 객체 수용 가능)
        List<Coffee> orderList = new ArrayList<>();

        // 2. 주문 추가 (업캐스팅: 자식 객체 -> Coffee 타입으로 보관)
        orderList.add(new Americano(5)); // 5 * 2000 = 10,000원
        orderList.add(new Decaf(3));     // 3 * 3000 =  9,000원
        orderList.add(new Latte(2));     // 2 * 4000 =  8,000원

        System.out.println("========== 주문 내역서 ==========");
        int finalTotal = 0;

        // 3. 향상된 for문: 리스트 원소가 매번 다른 자식 클래스이므로 공통 부모 타입 Coffee로 선언!
        for (Coffee item : orderList) {
            System.out.println(item.showOrder());
            finalTotal += item.getTotalPrice(); // 각 객체의 price * count 누적
        }

        System.out.println("--------------------------------");
        System.out.println("최종 결제 금액: " + finalTotal + "원");
        System.out.println("================================");
    }
}
```

- 💡 **왜 `for (Coffee item : orderList)`에서 타입을 `Coffee`로 쓰는가?**
  - 리스트의 0번 원소는 `Americano`, 1번은 `Decaf`, 2번은 `Latte`로 매 반복마다 실제 자식 타입이 다르다.
  - 따라서 모든 자식을 포괄할 수 있는 **공통 부모 타입 `Coffee`**로 반복 변수를 선언해야 한다. (변수명은 `item`이든 `itx`든 문법적으로 자유지만 의미를 드러내는 `item`이나 `coffee`가 좋다.)
- ⚠ **수업 중 디버깅 포인트 (결제 금액 `0원` 오류)**:
  - 처음 실행 시 반복문 안에 `System.out.println(item.showOrder());`만 넣고 `finalTotal += item.getTotalPrice();`를 빠뜨려 `최종 결제 금액: 0원`이 출력되었다.
  - 누적 합산 한 줄을 추가한 뒤에야 기대한 `27000원`(`10000 + 9000 + 8000`)이 정확히 출력된다.

---

## 3. 카페 주문 프로그램 3단계 진화 (`CoffeeOrder` → `CoffeeOrder1` → `CoffeeOrder2`)

12강에서는 고정된 주문 출력에서 시작해 키보드 주문, 그리고 실시간 장바구니와 관리자 매출 집계 시스템까지 3단계로 프로그램을 발전시켰다.

![카페 주문 · 장바구니 · 결제 · 관리자 매출 집계 데이터 흐름](images/cafe-order-cart-flow.svg)

| 단계 | 클래스명 | 주요 기능 및 제어 구조 | 핵심 학습 포인트 |
|---|---|---|---|
| **Step 1** | `CoffeeOrder` | 고정 주문 3건 추가 → 주문 내역서 · 총액(`27000원`) 출력 | `List<Coffee> = new ArrayList<>()`, 향상된 `for`문, 다형성 합산 |
| **Step 2** | `CoffeeOrder1` | `Scanner` + `do { ... } while (choice != 4);` 키보드 주문 | `1~3` 메뉴·수량 입력 → `orderList.add(...)`, `4` 선택 시 최종 결제 후 `sc.close()` |
| **Step 3** | `CoffeeOrder2` | `while (true)` 기반 실시간 장바구니 · 결제 · 비우기 · 관리자 모드 | `cart.isEmpty()`, `cart.clear()`, 누적 판매 잔수(`totalSalesCount`) · 누적 매출액(`totalRevenue`), `printf("%,d원")` 천 단위 콤마 서식 |

### Step 2 (`CoffeeOrder1`): 키보드 입력 기반 주문 처리

```java
Scanner sc = new Scanner(System.in);
List<Coffee> orderList = new ArrayList<>();
int choice;

System.out.println("커피 주문해 주세요");

do {
    System.out.println("\n[ 메뉴 선택 ]");
    System.out.println("1. 아메리카노 (2000원)");
    System.out.println("2. 디카페인 (3000원)");
    System.out.println("3. 카페라떼 (4000원)");
    System.out.println("4. 주문 완료 및 결제");
    System.out.print("번호를 선택하세요: ");
    choice = sc.nextInt();

    if (choice == 1 || choice == 2 || choice == 3) {
        System.out.print("수량을 입력하세요: ");
        int count = sc.nextInt();

        if (choice == 1) orderList.add(new Americano(count));
        else if (choice == 2) orderList.add(new Decaf(count));
        else orderList.add(new Latte(count));
        System.out.println("장바구니에 담겼습니다.");
    } else if (choice != 4) {
        System.out.println("잘못된 번호입니다. 다시 선택해주세요.");
    }
} while (choice != 4);
```

- 실행 예시: `3`(카페라떼) → `10`잔 → `4`(결제) 입력 시 `카페라떼:10잔` / `총 결제 금액: 40000원` 출력 후 `sc.close()`로 스트림을 닫고 종료한다.

### Step 3 (`CoffeeOrder2`): 장바구니 · 결제 · 비우기 · 관리자 모드 핵심 로직

1. **현재 장바구니 상태 표시**: `if (cart.isEmpty())`이면 `"(비어 있음)"`을 출력하고, 상품이 있으면 반복문으로 `- %s %d잔 (%,d원)`과 `현재 합계: %,d원`을 실시간 표시한다.
2. **메뉴 선택 분기**:
   - `1 ~ 3`: 수량 입력 후 `cart.add(new Americano/Decaf/Latte(amount))`.
   - `4 (결제하기)`: 장바구니가 비어 있으면 `"결제할 상품이 없습니다."` 안내. 비어 있지 않으면 `orderTotal` 계산과 동시에 **`totalSalesCount += c.getCount()`**, **`totalRevenue += c.getTotalPrice()`**로 누적 매출을 갱신한 뒤 **`cart.clear()`**로 현재 장바구니를 비운다.
   - `5 (장바구니 비우기)`: 결제 없이 **`cart.clear()`**만 호출한다 (누적 매출에는 영향 없음).
   - `0 (관리자 모드)`: `총 판매 잔수`와 `누적 매출액(%,d원)`을 출력한다.

---

## 4. ★ 수업 코드(`CoffeeOrder2`) 리팩터링: 자료구조 좋은 코드 원칙 적용

12강 원본 `CoffeeOrder2`는 기능적으로 훌륭하지만, [자료구조 과제 1의 좋은 코드 원칙](../../data-structures/assignments/hw1-basics/README.md)과 [자바 복습 기준](../../data-structures/week01-intro/1-4-java-review.md)으로 점검해 보면 실전에서 반드시 고쳐야 할 **4가지 버그·설계 결함**이 보인다.

| # | 항목 | ❌ 수업 원본(`CoffeeOrder2`)의 문제점 | ✅ 리팩터링 개선 ([code/](code/CafeOrderSystem.java)) |
|---|---|---|---|
| **1** | **매직 넘버 · 가격 불일치 버그** | 메뉴판 문자열에는 `"아메리카노(4,000원) \| 디카페인(4,500원) \| 카페라떼(5,000원)"`이라 하드코딩했는데, 실제 클래스 생성자 가격은 `2000 / 3000 / 4000`원이어서 **표시 가격과 결제 금액이 불일치**! | 각 클래스에 `public static final int UNIT_PRICE`와 `MENU_NAME` 상수를 선언하고 메뉴판 출력과 `super(...)` 양쪽이 **동일한 상수**를 참조하도록 단일 진실 공급원(SSOT)화 |
| **2** | **캡슐화(`private`) 위반** | `c.name`, `c.count`처럼 필드에 직접 접근 | `Coffee` 필드를 모두 `private`으로 선언하고 `c.getName()`, `c.getCount()` Getter만 사용 |
| **3** | **종료 조건 없는 무한 루프 & 입력 검증 부재** | `while (true)`에 종료 메뉴가 없고 `sc.close()` 불가; 수량에 `-5`나 문자를 입력하면 음수 매출·예외 발생 | `boolean isRunning = true;` + `9. 종료` 메뉴 + `scanner.hasNextInt()` 및 `amount <= 0` 차단 |
| **4** | **단일 책임 원칙 (SRP)** | `main()` 하나에 장바구니 출력·메뉴 출력·결제·관리자 출력이 70줄 이상 혼재 | `printCartStatus()`, `printMenu()`, `addCoffeeToCart()`, `printAdminSummary()` 메서드로 책임 분리 |

---

## 5. ★ `List<Coffee> orderList = new ArrayList<>()`의 3과목 통합 관점

기말고사와 향후 전공 심화 학습을 위해, 11~12강을 관통하는 단 한 줄의 코드가 **세 전공 과목에서 각각 어떤 개념으로 연결되는지** 한눈에 정리한다.

| 관점 (과목) | `List<Coffee>` | `= new ArrayList<>();` | 핵심 설계 가치 |
|---|---|---|---|
| **프로그래밍응용** (본 과목) | `Coffee` 자식들(`Americano`, `Decaf`, `Latte`)을 하나의 주문 목록으로 통합 관리 | 가변 크기 동적 컬렉션으로 키보드 주문·장바구니 구현 | 실전 도메인 모델링과 다형성 활용 |
| **자바프로그래밍** | [인터페이스 다형성](../../java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md) + [제네릭 타입 안전성](../../java-programming/week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md) | [동적 바인딩](../../java-programming/week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md)과 다이아몬드 타입 추론 | 컴파일 타임 안전성 + 런타임 유연성 |
| **자료구조** | **[ADT (`ListInterface`)](../../data-structures/week02-array-list/2-1-array-list.md)**: 순서 있는 리스트의 논리적 연산 명세(What) | **[구현체 (`ArrayList`)](../../data-structures/week02-array-list/2-1-array-list.md)**: 연속 배열 기반 물리적 구현(How), 조회 $O(1)$ | 추상화(ADT)와 물리 구현의 분리 — 필요 시 `LinkedList`로 무중단 교체 가능 |

---

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

| 연계 과목 | 연결 문서 | 심화 학습 포인트 |
|---|---|---|
| **자바프로그래밍** | [10-1. 상속 · 접근 제어 · 오버라이딩](../../java-programming/week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md) | `Coffee` ← `Americano`/`Decaf`/`Latte` 상속과 `super()` 생성자 위임 |
| **자바프로그래밍** | [10-2. 추상 클래스와 인터페이스](../../java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md) | `Coffee`를 `abstract class`로 추상화하는 확장 설계와 `List` 인터페이스 |
| **자바프로그래밍** | [10-3. 동적 바인딩 · 익명 클래스 · 캐스팅](../../java-programming/week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md) | 업캐스팅(`Coffee item`), 동적 바인딩, `instanceof` 다운캐스팅 |
| **자바프로그래밍** | [12-1. 제네릭 클래스 · 메서드 · 와일드카드](../../java-programming/week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md) | `<Coffee>` 제네릭이 보장하는 컴파일 타임 타입 검사 |
| **자바프로그래밍** | [12-3. List · ArrayList · Vector · Stack](../../java-programming/week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md) | `ArrayList`의 `add`, `isEmpty`, `clear`, 향상된 `for`문 순회 |
| **자료구조** | [1-1. 자료구조 소개 · 추상화 · ADT](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) | ADT 4단계(문제 → ADT 명세 → 구현체 → 사용자 프로그램)의 실전 구현 사례 |
| **자료구조** | [1-4. 자료구조를 위한 자바 복습](../../data-structures/week01-intro/1-4-java-review.md) | `final` 상수화, `if - else if - else` 분기 최적화, `private` 필드 원칙 |
| **자료구조** | [2-1. 리스트 ADT와 배열 리스트](../../data-structures/week02-array-list/2-1-array-list.md) | `ArrayList` 내부 배열의 $O(1)$ 접근과 `clear()` / 동적 크기 관리 원리 |
| **자료구조** | [과제 1: 좋은 코드 원칙](../../data-structures/assignments/hw1-basics/README.md) | 매직 넘버 제거, SRP 메서드 분리, 종료 조건이 명확한 `while (!done)` 루프 설계 |

---

## 핵심 요약

- `Coffee` 부모 클래스에 공통 필드(`name`, `price`, `count`)와 공통 연산(`getTotalPrice()`, `showOrder()`)을 두고, `Americano`/`Decaf`/`Latte`는 `super(...)`로 메뉴별 이름·단가만 위임한다.
- **`List<Coffee> orderList = new ArrayList<>();`**는 **인터페이스 다형성(`List`)**과 **상속 다형성(`Coffee`)**이 결합된 이중 다형성 패턴이며, `for (Coffee item : orderList)`로 서로 다른 자식 객체들을 일괄 처리한다.
- 장바구니 시스템(`CoffeeOrder2`)에서는 **임시 장바구니(`cart`, 결제·비우기 시 `clear()`)**와 **영구 누적 매출(`totalSalesCount`, `totalRevenue`, 결제 시에만 누적)**의 생명주기를 분리 관리한다.
- 표시 메뉴 가격과 생성자 가격의 불일치를 막기 위해 **`public static final` 상수**를 사용하고, `private` 캡슐화와 입력 검증을 습관화해야 한다.
- 전체 리팩터링 코드는 [Coffee.java](code/Coffee.java), [Americano.java](code/Americano.java), [Decaf.java](code/Decaf.java), [Latte.java](code/Latte.java), [CafeOrderSystem.java](code/CafeOrderSystem.java)에서 직접 컴파일·실행할 수 있다.

---

## 연습문제

<details>
<summary><strong>Q1.</strong> <code>orderList</code>에 <code>Americano(5)</code>(2,000원), <code>Decaf(3)</code>(3,000원), <code>Latte(2)</code>(4,000원)가 들어 있을 때, <code>for (Coffee item : orderList)</code> 반복문에서 <code>item</code>의 선언 타입을 <code>Americano</code>가 아니라 <code>Coffee</code>로 지정해야 하는 이유는 무엇인가?</summary>

- **정답**: `orderList`의 원소 타입이 `Coffee`이며 내부에 `Americano`, `Decaf`, `Latte`가 섞여 있기 때문이다.
- **해설**: `Americano` 타입 변수는 `Decaf`나 `Latte` 객체를 참조할 수 없어 컴파일 에러가 발생한다. 공통 부모 타입 `Coffee`로 선언해야 모든 자식 객체를 업캐스팅으로 안전하게 받아 `item.showOrder()`와 `item.getTotalPrice()`를 일괄 호출할 수 있다.

</details>

<details>
<summary><strong>Q2.</strong> <code>CoffeeOrder2</code>에서 사용자가 아메리카노 2잔을 담고 <code>5. 장바구니 비우기</code>를 선택한 뒤 <code>0. 관리자모드</code>를 조회하면 누적 판매 잔수와 누적 매출액은 어떻게 표시되는가?</summary>

- **정답**: 누적 판매 잔수 `0잔`, 누적 매출액 `0원`이다.
- **해설**: `5. 장바구니 비우기`는 `cart.clear()`만 수행하며, `totalSalesCount`와 `totalRevenue`는 오직 **`4. 결제하기`**가 정상 완료되었을 때만 누적된다.

</details>

<details>
<summary><strong>Q3.</strong> 새로운 메뉴 <code>Espresso</code>(2,500원)를 추가하고 싶다. 기존 <code>Coffee</code>, <code>Americano</code>, <code>Decaf</code>, <code>Latte</code> 클래스의 코드를 수정해야 하는가? 또한 <code>for (Coffee c : cart)</code> 결제 루프를 수정해야 하는가?</summary>

- **정답**: 기존 커피 클래스들과 `for (Coffee c : cart)` 결제·출력 루프는 **단 한 줄도 수정할 필요가 없다**!
- **해설**: `public class Espresso extends Coffee` 클래스만 새로 작성하고 메뉴 선택 분기에 추가하면, `cart`가 `List<Coffee>` 타입이므로 기존 출력·합계·결제 루프가 다형성에 의해 자동으로 `Espresso`를 처리한다(개방-폐쇄 원칙, OCP).

</details>

<details>
<summary><strong>Q4.</strong> <code>CoffeeOrder2</code> 원본 코드처럼 메뉴판 출력 문자열에 <code>"아메리카노(4,000원)"</code>을 직접 적고 <code>Americano</code> 생성자에는 <code>2000</code>을 따로 적으면 어떤 유지보수 문제가 생기며, 어떻게 해결하는가?</summary>

- **정답**: 가격 인상·할인 시 한쪽만 수정되어 **사용자에게 안내된 가격과 실제 결제 금액이 달라지는 버그**가 발생한다.
- **해설**: `Americano.UNIT_PRICE`처럼 `public static final int` 상수를 한 곳에만 정의하고, 생성자 `super(MENU_NAME, UNIT_PRICE, count)`와 메뉴판 출력 `printf`가 모두 같은 상수를 참조하도록 단일화한다.

</details>

---

[🏠 12주차 학습 가이드](README.md) · **[📖 12-1](12-1-polymorphism-cafe-order.md)** · [🏠 프로그래밍응용](../README.md)

[◀ 12주차 학습 가이드](README.md) · [🏠 프로그래밍응용](../README.md)
