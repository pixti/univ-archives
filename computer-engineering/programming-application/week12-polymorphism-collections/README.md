# Week 12: 다형성 컬렉션과 카페 주문 · 장바구니 시스템

[🏠 프로그래밍응용](../README.md) · [◀ 11주차](../week11-static-collections/README.md) · **12주차 학습 가이드** · [12-1](12-1-polymorphism-cafe-order.md)

[◀ 11주차: static과 컬렉션](../week11-static-collections/README.md) · 다음: [12-1. 다형성과 카페 주문 · 장바구니 시스템 ▶](12-1-polymorphism-cafe-order.md)

프로그래밍응용(GA1007) 12주차(기말 범위 완성) 정리이다. 12강 수업 자료(`12강 - 클래스4.pdf`, 11쪽 전체)에서 완성한 **`Coffee` ← `Americano`/`Decaf`/`Latte` 상속 계층**, **`List<Coffee> orderList = new ArrayList<>()` 이중 다형성**, 그리고 **3단계 진화 프로그램(`CoffeeOrder` → `CoffeeOrder1` → `CoffeeOrder2` 장바구니·결제·관리자 모드)**을 빠짐없이 반영하고, 자료구조 좋은 코드 원칙에 따른 리팩터링까지 정리하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 합산 누락 버그, 메뉴판-생성자 가격 불일치 매직 넘버 함정 |
| ★ | 시험 출제 예상, 9~12주차 OOP 총정리 핵심 설계 패턴 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 3과목(프로그래밍응용·자바·자료구조) 통합 관점 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 12-1 | [다형성과 카페 주문 · 장바구니 시스템](12-1-polymorphism-cafe-order.md) | `Coffee` 계층과 `super()` 위임, `List<Coffee> = new ArrayList<>()` 이중 다형성, 향상된 `for`문과 동적 바인딩, `CoffeeOrder` → `CoffeeOrder1`(`Scanner`+`do-while`) → `CoffeeOrder2`(장바구니·결제·비우기·관리자 매출 집계) 3단계 진화, 매직 넘버/캡슐화/SRP 리팩터링 | `Coffee` 상속 계층과 `List<Coffee>` 이중 다형성, 카페 주문 · 장바구니 · 결제 · 관리자 데이터 흐름 |

## 💻 실습 코드 (`code/`)

12강 수업에서 만든 `CoffeeOrder`와 `CoffeeOrder2`를 자료구조 좋은 코드 원칙(`private` 캡슐화, `public static final` 가격 상수, 수량 입력 검증, `boolean isRunning` 안전 종료, SRP 메서드 분리)으로 리팩터링한 실행 가능 프로젝트이다.

| 파일 | 역할 |
|---|---|
| [Coffee.java](code/Coffee.java) | 부모 클래스 — `private` 필드, 생성자 유효성 검증, `getTotalPrice()`, `showOrder()`, Getter/Setter |
| [Americano.java](code/Americano.java) | `extends Coffee` — `MENU_NAME`, `UNIT_PRICE(2000)` 상수 + `super(...)` |
| [Decaf.java](code/Decaf.java) | `extends Coffee` — `MENU_NAME`, `UNIT_PRICE(3000)` 상수 + `super(...)` |
| [Latte.java](code/Latte.java) | `extends Coffee` — `MENU_NAME`, `UNIT_PRICE(4000)` 상수 + `super(...)` |
| [CafeOrderSystem.java](code/CafeOrderSystem.java) | `--demo` 모드(`CoffeeOrder` 주문 내역서 자동 시연) + 대화형 모드(`CoffeeOrder2` 장바구니·결제·비우기·관리자·종료) |

```powershell
# 컴파일 (week12-polymorphism-collections/code 폴더에서)
javac -encoding UTF-8 Coffee.java Americano.java Decaf.java Latte.java CafeOrderSystem.java

# 실행 1: Step 1 (CoffeeOrder) 자동 시연
java CafeOrderSystem --demo

# 실행 2: Step 3 (CoffeeOrder2) 대화형 장바구니·관리자 시스템
java CafeOrderSystem
```

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [10-1. 상속 · 오버라이딩](../../java-programming/week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md) · [10-2. 추상 클래스와 인터페이스](../../java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md) · [10-3. 동적 바인딩 · 업캐스팅](../../java-programming/week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md) · [12-1. 제네릭](../../java-programming/week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md) · [12-3. List와 ArrayList](../../java-programming/week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md)
- **자료구조**: [1-1. 자료구조와 ADT](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) · [1-4. 자바 복습(`final` 상수 · `if-else if-else`)](../../data-structures/week01-intro/1-4-java-review.md) · [2-1. 리스트 ADT(`ListInterface`)와 배열 리스트(`ArrayList`)](../../data-structures/week02-array-list/2-1-array-list.md) · [과제 1: 좋은 코드 원칙](../../data-structures/assignments/hw1-basics/README.md)

---

[🏠 프로그래밍응용](../README.md) · [◀ 11주차](../week11-static-collections/README.md) · **12주차 학습 가이드** · [12-1](12-1-polymorphism-cafe-order.md)
