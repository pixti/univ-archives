# Week 09: 객체지향 프로그래밍(OOP)과 클래스 기초

[🏠 프로그래밍응용](../README.md) · **9주차 학습 가이드** · [9-1](9-1-oop-and-classes.md) · [10주차 ▶](../week10-encapsulation-inheritance/README.md)

[◀ 6주차: StringE & ArrayList](../week06-string-e/README.md) · 다음: [9-1. 객체지향과 클래스 기초 ▶](9-1-oop-and-classes.md)

프로그래밍응용(GA1007) 9주차 정리이다. 기말고사 범위(OOP · 클래스 · 캡슐화 · 상속 · `static` · 컬렉션 · 다형성)의 첫 단원으로, 교안 `0class1.pptx`(19슬라이드 전체)와 9강 수업 실습(`Book` · `ExampleBooks` 프로젝트)의 모든 개념·예제·오류 해결 과정을 빠짐없이 반영하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 컴파일·런타임 오류 요인, 교안 오타 |
| ★ | 시험 출제 예상, 객체지향 설계 핵심 원리 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 9-1 | [객체지향과 클래스 기초](9-1-oop-and-classes.md) | OOP 4대 특성(캡슐화·상속·다형성·추상화), 클래스(설계도) vs 객체(Heap 실체), 인스턴스 변수와 Dot 표기법, 생성자 · 기본 생성자 소멸 규칙 · 생성자 오버로딩(`this()`), 메서드(`getInitials()`)와 객체 배열(`Book[]`) | OOP 4대 특성 요약, 클래스 vs 객체 · 객체 배열 메모리 구조, 생성자 오버로딩 흐름 |

## 💻 실습 코드 (`code/`)

자료구조 과목에서 강조하는 좋은 코드 원칙(`private` 캡슐화, `final` 상수, `this()` 생성자 체이닝, 유효성 검증)을 반영해 컴파일·실행 가능하도록 정리한 예제이다.

| 파일 | 역할 |
|---|---|
| [Book.java](code/Book.java) | `Book` 클래스 — `private` 필드, 4종 생성자 오버로딩(`this()` 체이닝), `getInitials()`, Getter/Setter |
| [ExampleBooks.java](code/ExampleBooks.java) | 기본 생성자 + Setter, 다중 생성자 비교(`ExampleBooks3`), 객체 배열 `Book[]` 순회(`ExampleBooks5`) 통합 데모 |

```powershell
# 컴파일 및 실행 (week09-classes/code 폴더에서)
javac -encoding UTF-8 Book.java ExampleBooks.java
java ExampleBooks
```

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [7-1. 클래스 정의 · 필드 · 메서드](../../java-programming/week07-classes/1-lecture/7-1-class-definition-fields-methods.md) · [7-3. 접근 제어자 · 스코프 · 오버로딩](../../java-programming/week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md) · [9-3. 생성자와 소멸자](../../java-programming/week09-constructors/1-lecture/9-3-constructors-and-destructors.md)
- **자료구조**: [1-1. 자료구조 소개 · 추상화 · ADT](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) · [1-4. 자료구조를 위한 자바 복습](../../data-structures/week01-intro/1-4-java-review.md) · [2-1. 리스트 ADT와 참조 자료형 배열](../../data-structures/week02-array-list/2-1-array-list.md)

---

[🏠 프로그래밍응용](../README.md) · **9주차 학습 가이드** · [9-1](9-1-oop-and-classes.md) · [10주차 ▶](../week10-encapsulation-inheritance/README.md)
