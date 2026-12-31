# 프로그래밍응용 (GA1007)

[🏠 컴퓨터공학](../README.md)

2026학년도 1학기 프로그래밍응용(GA1007 / 교육과정 코드 12210, 김시관 교수) 정리본이다. 0\~12주차 교안(`.pptx` · `.pdf`), 수업 실습 문제, 과제 1(`App.java`) 리팩터링을 빠짐없이 통합하고, [자바프로그래밍 (GA1001)](../java-programming/README.md)의 문법 이론과 [자료구조 (GA1004)](../data-structures/README.md)의 복잡도 분석 · ADT · 좋은 코드 원칙과 유기적으로 연계하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 문법, 컴파일 · 런타임 함정, 경계값 및 감점 요소 |
| ★ | 시험(손코딩 · 필기) 출제 예상, 객체지향 설계 핵심 원리 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명, 자바 · 자료구조 연계 관점 |
| ❌ / ✅ | 잘못된 코드 · 설계 / 개선된 코드 · 설계 |

## 주차별 정리

| 주차 | 주제 | 주요 내용 | 실습 코드 | 시험 범위 |
|---|---|---|---|:-:|
| 0 | [강의 소개 · 개발 환경 구축](week00-introduction/README.md) | 강의 운영 · 평가 기준, IDE와 JDK(JRE/JVM), VS Code + Coding Pack for Java 설치, Windows `JAVA_HOME`/`Path` 우선순위, 파일명 = 클래스명 규칙 | — | 오리엔테이션 |
| 1 | [자바 기초 · OOP 요약 · tensDigit](week01-java-basics/README.md) | [1-1 자바 기초 총정리](week01-java-basics/1-1-java-fundamentals.md)(JVM · 기본형 · 연산자 · 제어문 · 배열 · 예외 · I/O 스트림), [1-2 OOP와 인터페이스](week01-java-basics/1-2-oop-classes-and-interfaces.md)(생성자 · `static` · 복사 생성자 · 상속 · 추상/인터페이스), [1-3 tensDigit](week01-java-basics/1-3-tens-digit.md)(십의 자리 추출 · `throws` vs `try-catch`) | [TensDigit.java](week01-java-basics/code/TensDigit.java) | 중간 |
| 2 | [중첩 반복문과 별 찍기 (For-loop Star)](week02-for-loop-star/README.md) | 4×5 직사각형 별 출력(중첩 `for` · `String.repeat`), `''` vs `""` 컴파일 오류, `firstDigit`($O(\log_{10} N)$), 직각삼각형 `j < i` vs `j < i + 1` 인덱스 분석 및 $\Theta(N^2)$ 단계 수 | [ForLoopStar.java](week02-for-loop-star/code/ForLoopStar.java) | 중간 |
| 3 | [배열 정렬 판별(isSort) · 뒤집기 · 과제 1](week03-is-sort/README.md) | `isSorted` 인접 비교(`i < length - 1` · 3대 함정 · $\Omega(1)$/$O(N)$), 배열 생성 · 기본값, 배열 뒤집기 3전략(새 배열 $O(N)$ vs 제자리 투 포인터 $O(1)$), [과제 1: 별/숫자 삼각형 리뷰 & 리팩터링](week03-is-sort/assignment/README.md) | [IsSort.java](week03-is-sort/code/IsSort.java)<br/>[StarAndNumberPattern.java](week03-is-sort/assignment/refactored/StarAndNumberPattern.java) | 중간 |
| 4 | [짝수 비율(percentEven) · 부동소수점 · 비트 연산](week04-percent-even/README.md) | `percentEven` 정수 나눗셈 함정 · 빈 배열 `NaN` 방어, `float` vs `double` IEEE 754 정밀도, `printf` 서식(`%.2f` · `%,.0f`), 5년 복리 계산 · 스코프, 짝수/홀수 판별(`% 2` vs `& 1` · 음수 함정) | [PercentEven.java](week04-percent-even/code/PercentEven.java) | 중간 |
| 5 | [문자열 탐색과 조작 (ContainString 외 5문항)](week05-contain-string/README.md) | `ContainString`(슬라이딩 윈도우 $O(N \cdot M)$), `GetChar`, `stringTimes`(`+=` $O(n^2 L)$ vs `StringBuilder` $O(n L)$), `MissingChar`(`substring` 반열린 구간), `EndUp`, `EveryNth`(교안 인덱스 오타 교정) | [ContainString.java](week05-contain-string/code/ContainString.java) | 중간 |
| 6 | [문자열 심화(StringE) & ArrayList · Iterator](week06-string-e/README.md) | `StringE` 조기 종료, `stringExplosion`($O(N^2)$), `RemoveLeadingZero` · `RemoveTrailZero`(단락 평가 · `"000"` 방어), `ArrayList` · 제네릭 `<E>` · `Arrays.asList` 함정, 삭제 시 인덱스 밀림 해결 3전략(`i--`/역순/`Iterator.remove()`), `MergeArray` 교대 병합($O(N+M)$) | [StringE.java](week06-string-e/code/StringE.java) | 중간 |
| 9 | [객체지향(OOP)과 클래스 기초](week09-classes/README.md) | [9-1 OOP와 클래스](week09-classes/9-1-oop-and-classes.md) — OOP 4대 특성, 클래스(설계도) vs 객체(Heap 실체), Dot 표기법, 기본 생성자 소멸 규칙 · 생성자 오버로딩(`this()`), 메서드(`getInitials()`)와 객체 배열(`Book[]`) | [Book.java](week09-classes/code/Book.java)<br/>[ExampleBooks.java](week09-classes/code/ExampleBooks.java) | 기말 |
| 10 | [캡슐화(Encapsulation)와 상속(Inheritance)](week10-encapsulation-inheritance/README.md) | [10-1 캡슐화와 상속](week10-encapsulation-inheritance/10-1-encapsulation-and-inheritance.md) — `private` 정보 은닉과 Getter/Setter 유효성 검증, `extends` 상속과 `IS-A`, `super()` 생성자 체이닝, `@Override` 메서드 재정의, `ExampleBook` 확장 실습 | [Book.java](week10-encapsulation-inheritance/code/Book.java)<br/>[ScienceBook.java](week10-encapsulation-inheritance/code/ScienceBook.java)<br/>[ExampleBook.java](week10-encapsulation-inheritance/code/ExampleBook.java) | 기말 |
| 11 | [`static` 정적 멤버와 컬렉션(`List` · `ArrayList`)](week11-static-collections/README.md) | [11-1 static과 컬렉션](week11-static-collections/11-1-static-and-collections.md) — `static` 필드/메서드(Method Area 공유 메모리 vs Heap 인스턴스), `List<Book> = new ArrayList<>()` 인터페이스 기반 다형성 선언, 제네릭 타입 안전성과 반복 순회 | [Book.java](week11-static-collections/code/Book.java)<br/>[LibraryCollectionDemo.java](week11-static-collections/code/LibraryCollectionDemo.java) | 기말 |
| 12 | [다형성 컬렉션과 카페 주문 · 장바구니 시스템](week12-polymorphism-collections/README.md) | [12-1 다형성과 카페 주문 시스템](week12-polymorphism-collections/12-1-polymorphism-cafe-order.md) — `Coffee` ← `Americano`/`Decaf`/`Latte` 상속 계층, `List<Coffee> = new ArrayList<>()` 이중 다형성, `CoffeeOrder` → `CoffeeOrder1` → `CoffeeOrder2`(장바구니 · 결제 · 관리자 매출) 3단계 진화 및 리팩터링 | [Coffee.java](week12-polymorphism-collections/code/Coffee.java) 외 3종<br/>[CafeOrderSystem.java](week12-polymorphism-collections/code/CafeOrderSystem.java) | 기말 |

> 💡 **주차 구성 안내**: 7\~8주차는 중간고사 기간으로 별도 수업 교안이 없으며, 6주차([StringE & ArrayList](week06-string-e/README.md))에서 곧바로 9주차([OOP와 클래스 기초](week09-classes/README.md))로 이어진다.

---

## 🔗 3과목 연계 학습 지도 (프로그래밍응용 ↔ 자바프로그래밍 ↔ 자료구조)

이 과목은 **실습 문제와 단계적 OOP 프로젝트**를 직접 손으로 구현하는 데 초점이 있다. 문법 원리는 [자바프로그래밍 (GA1001)](../java-programming/README.md)에서, 시간 · 공간 복잡도와 메모리 구조 · 좋은 코드 설계 원칙은 [자료구조 (GA1004)](../data-structures/README.md)에서 보완하면 자바 학습의 세 축이 하나로 완성된다.

| 학습 영역 | 프로그래밍응용 (실습 · 구현) | 자바프로그래밍 (문법 · 원리) | 자료구조 (분석 · 설계 · 좋은 코드) |
|---|---|---|---|
| **환경 · 기초 · 연산자 · 형변환** | [0주차](week00-introduction/README.md) · [1-1 자바 기초](week01-java-basics/1-1-java-fundamentals.md) · [1-3 tensDigit](week01-java-basics/1-3-tens-digit.md) · [4주차 percentEven](week04-percent-even/README.md) | [1주차 소개](../java-programming/week01-introduction/README.md) · [2주차 기초](../java-programming/week02-basics/README.md) · [3주차 조건문](../java-programming/week03-conditionals/README.md) | [1-3 알고리즘 성능 분석](../data-structures/week01-intro/1-3-algorithm-performance.md) · [1-4 자바 복습](../data-structures/week01-intro/1-4-java-review.md) |
| **반복문 · 패턴 · 과제 리팩터링** | [2주차 For-loop Star](week02-for-loop-star/README.md) · [3주차 과제 1](week03-is-sort/assignment/README.md) | [4주차 반복문](../java-programming/week04-iteration/README.md) | [1-3 단계 수 테이블 · Big-O](../data-structures/week01-intro/1-3-algorithm-performance.md) · [과제 1 공통 피드백](../data-structures/assignments/hw1-basics/README.md) |
| **배열 · 제자리 알고리즘 · 문자열** | [3주차 isSort](week03-is-sort/README.md) · [5주차 ContainString](week05-contain-string/README.md) · [6주차 StringE](week06-string-e/README.md) | [5주차 배열](../java-programming/week05-arrays/README.md) · [6주차 문자열](../java-programming/week06-strings/README.md) | [2-1 배열 기반 리스트](../data-structures/week02-array-list/2-1-array-list.md)(연속 메모리 · 시프팅 $O(N)$) |
| **클래스 · 생성자 · 캡슐화 · `static`** | [1-2 OOP 요약](week01-java-basics/1-2-oop-classes-and-interfaces.md) · [9주차 클래스](week09-classes/README.md) · [10주차 캡슐화](week10-encapsulation-inheritance/README.md) · [11주차 static](week11-static-collections/README.md) | [7주차 클래스](../java-programming/week07-classes/README.md) · [9주차 생성자](../java-programming/week09-constructors/README.md) | [1-1 ADT와 정보 은닉](../data-structures/week01-intro/1-1-data-structures-and-adt.md) · [과제 1 피드백(복사 생성자 · 캡슐화)](../data-structures/assignments/hw1-basics/README.md) |
| **상속 · 다형성 · 제네릭 · `List`/`ArrayList`** | [6주차 ArrayList](week06-string-e/README.md) · [10주차 상속](week10-encapsulation-inheritance/README.md) · [11주차 컬렉션](week11-static-collections/README.md) · [12주차 카페 주문](week12-polymorphism-collections/README.md) | [10주차 상속](../java-programming/week10-inheritance/README.md) · [12주차 지네릭과 컬렉션](../java-programming/week12-generics/README.md) | [2-1 ArrayList 동적 리사이징](../data-structures/week02-array-list/2-1-array-list.md) · [11주차 OCP 확장 설계](../data-structures/week11-discussion/README.md) |

---

## 💻 실습 · 리팩터링 코드 실행 안내

모든 실습 코드(`week*/code/*.java`)와 리팩터링 코드(`week03-is-sort/assignment/refactored/*.java`)는 UTF-8 인코딩으로 작성되었으며, 표준 JDK(`javac` / `java`)만으로 독립 실행할 수 있다. 자료구조 과목에서 강조하는 좋은 코드 원칙(`private` 캡슐화, `final` 상수, 단일 책임 메서드 분리, 경계값 및 입력 유효성 검증)을 일관되게 적용하였다.

```powershell
# 예 1) 1주차 tensDigit 실행
cd week01-java-basics/code
javac -encoding UTF-8 TensDigit.java
java TensDigit

# 예 2) 12주차 다형성 카페 주문 시스템 자동 시연(--demo) 또는 대화형 실행
cd week12-polymorphism-collections/code
javac -encoding UTF-8 Coffee.java Americano.java Decaf.java Latte.java CafeOrderSystem.java
java CafeOrderSystem --demo
```

---

## 한눈에 보기

```mermaid
flowchart TD
    A["환경 구축 · 자바 기초 · OOP 개관<br/>(0 ~ 1주차: VS Code · JDK · tensDigit)"] --> B["제어문 · 중첩 루프 · 배열 알고리즘<br/>(2 ~ 4주차: Star · isSort · 과제 1 · percentEven)"]
    B --> C["문자열 처리 · ArrayList · Iterator<br/>(5 ~ 6주차: ContainString · StringE · 삭제 시프팅)"]
    C --> D["클래스 설계 · 생성자 · 캡슐화 · 상속<br/>(9 ~ 10주차: Book → ScienceBook · super · @Override)"]
    D --> E["static 공유 상태 · 제네릭 List · 다형성 프로젝트<br/>(11 ~ 12주차: List&lt;Coffee&gt; 카페 주문 · 장바구니 시스템)"]
```

---

[🏠 컴퓨터공학](../README.md)
