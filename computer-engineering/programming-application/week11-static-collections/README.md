# Week 11: `static` · 컬렉션 프레임워크 · 제네릭 · 접근 제어자

[🏠 프로그래밍응용](../README.md) · [◀ 10주차](../week10-encapsulation-inheritance/README.md) · **11주차 학습 가이드** · [11-1](11-1-static-and-collections.md) · [12주차 ▶](../week12-polymorphism-collections/README.md)

[◀ 10주차: 캡슐화와 상속](../week10-encapsulation-inheritance/README.md) · 다음: [11-1. static · 컬렉션 · 제네릭 · 접근 제어자 ▶](11-1-static-and-collections.md)

프로그래밍응용(GA1007) 11주차 정리이다. 11강 수업 자료(`11강 - 클래스3.pdf`, 17쪽 전체)에서 다룬 **생성자·오버라이딩 시그니처 일치 복습**, **`static` 클래스 변수와 JVM Method/Heap 영역**, **`Coffee` 생성자의 `this` 4가지 패턴 비교**, **자바 컬렉션 프레임워크(`List` · `Set` · `Map`)와 제네릭(`<Coffee>`)**, **`List` 인터페이스 다형성**, **접근 제어자 4단계**, 그리고 **공통 메서드 상향 리팩터링(`getTotalPrice()`)**을 빠짐없이 반영하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 자기 대입(`price = price`) 버그, Raw Type 위험성 |
| ★ | 시험 출제 예상, 3과목(프로그래밍응용·자바·자료구조) 핵심 연결 원리 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 비유(아버지 `List`와 아들 `ArrayList`) |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 11-1 | [`static` · 컬렉션 · 제네릭 · 접근 제어자](11-1-static-and-collections.md) | 시그니처 일치 복습, `static owner`와 Method Area vs Heap Area, `Coffee` 생성자 `this` 4패턴, 컬렉션 3대장(`List`/`Set`/`Map`), `List<Coffee> = new ArrayList<>()`(인터페이스 다형성 + 제네릭 + 다이아몬드 연산자 + 자료구조 ADT 연계), 접근 제어자 4단계, Pull Up Method | `static` vs 인스턴스 JVM 메모리, `List<E>` 인터페이스 · 제네릭 · 접근 제어자 4단계 |

## 💻 실습 코드 (`code/`)

| 파일 | 역할 |
|---|---|
| [Book.java](code/Book.java) | `private static String owner` + `public static` Getter/Setter로 모든 `Book` 인스턴스의 공유 소유자 관리 |
| [LibraryCollectionDemo.java](code/LibraryCollectionDemo.java) | `Book.setOwner()` 일괄 변경 검증 + `List<Book> = new ArrayList<>()` → `LinkedList<>()` 구현체 교체 다형성 데모 |

```powershell
# 컴파일 및 실행 (week11-static-collections/code 폴더에서)
javac -encoding UTF-8 Book.java LibraryCollectionDemo.java
java LibraryCollectionDemo
```

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [7-2. `this` · 정적 필드 · 정적 메서드](../../java-programming/week07-classes/1-lecture/7-2-this-static-fields-static-methods.md) · [7-3. 접근 제어자 4단계](../../java-programming/week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md) · [10-2. 추상 클래스와 인터페이스](../../java-programming/week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md) · [12-1. 제네릭 클래스 · 메서드 · 와일드카드](../../java-programming/week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md) · [12-3. List · ArrayList · Vector · Stack](../../java-programming/week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md)
- **자료구조**: [1-1. 자료구조와 ADT (컬렉션 계층)](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) · [1-4. 인터페이스와 제네릭](../../data-structures/week01-intro/1-4-java-review.md) · [2-1. 리스트 ADT(`ListInterface`)와 배열 리스트(`ArrayList`)](../../data-structures/week02-array-list/2-1-array-list.md)

---

[🏠 프로그래밍응용](../README.md) · [◀ 10주차](../week10-encapsulation-inheritance/README.md) · **11주차 학습 가이드** · [11-1](11-1-static-and-collections.md) · [12주차 ▶](../week12-polymorphism-collections/README.md)
