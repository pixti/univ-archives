# Week 10: 캡슐화 · `this` · 상속 · `super()` · 오버라이딩

[🏠 프로그래밍응용](../README.md) · [◀ 9주차](../week09-classes/README.md) · **10주차 학습 가이드** · [10-1](10-1-encapsulation-and-inheritance.md) · [11주차 ▶](../week11-static-collections/README.md)

[◀ 9주차: OOP와 클래스 기초](../week09-classes/README.md) · 다음: [10-1. 캡슐화 · this · 상속 · 오버라이딩 ▶](10-1-encapsulation-and-inheritance.md)

프로그래밍응용(GA1007) 10주차 정리이다. 10강 수업 자료(`10강 - 클래스2.pdf`, 15쪽 전체)에서 다룬 **`private` 캡슐화와 Getter/Setter**, **`new` 연산자와 Stack/Heap/GC 메모리 모델**, **`this` 키워드**, **`Book` → `ScienceBook` 상속과 `super()`**, 그리고 **메서드 오버라이딩(`@Override`)과 오버로딩 비교**를 빠짐없이 정리하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 문법 규칙 위반, 혼동 용어(Override vs Overwrite) |
| ★ | 시험 출제 예상, 객체지향 설계 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 비유(개인 금고, 인테리어 교체) |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 10-1 | [캡슐화 · `this` · 상속 · 오버라이딩](10-1-encapsulation-and-inheritance.md) | `private` 필드와 Getter/Setter(유효성 검사), `new` 3단계 · Stack vs Heap · GC, 생성자 심화와 `this` 3대 용도, `Character.isUpperCase()` 리팩터링, `ScienceBook extends Book` · `super()` 체이닝, `@Override` 3대 일치 규칙 및 `super.getInitials()` 확장 | 캡슐화 보호막과 Stack→Heap 메모리, 상속 계층 · `super()` · `@Override` 동적 바인딩 |

## 💻 실습 코드 (`code/`)

| 파일 | 역할 |
|---|---|
| [Book.java](code/Book.java) | `private` 캡슐화, 음수 페이지 차단 Setter, `this()` 체이닝, `Character.isUpperCase()` 적용 `getInitials()` |
| [ScienceBook.java](code/ScienceBook.java) | `extends Book`, `private String area`, `super(...)` 부모 생성자 호출, `@Override getInitials()` (`super.getInitials()` 재사용) |
| [ExampleBook.java](code/ExampleBook.java) | 캡슐화 검증, 생성자 오버로딩, 상속/`super()`, `@Override` 및 업캐스팅 동적 바인딩 통합 데모 |

```powershell
# 컴파일 및 실행 (week10-encapsulation-inheritance/code 폴더에서)
javac -encoding UTF-8 Book.java ScienceBook.java ExampleBook.java
java ExampleBook
```

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [7-2. `this` · 정적 필드 · 정적 메서드](../../java-programming/week07-classes/1-lecture/7-2-this-static-fields-static-methods.md) · [7-3. 접근 제어자 · 스코프 · 오버로딩](../../java-programming/week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md) · [10-1. 상속 · 접근 제어 · 오버라이딩](../../java-programming/week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md) · [10-3. 바인딩 · 익명 클래스 · 캐스팅](../../java-programming/week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md)
- **자료구조**: [1-1. 추상화 · 정보은닉 · 캡슐화](../../data-structures/week01-intro/1-1-data-structures-and-adt.md) · [1-4. 자료구조를 위한 자바 복습 (`private` 원칙 · 상속)](../../data-structures/week01-intro/1-4-java-review.md) · [과제 1: 좋은 코드 원칙](../../data-structures/assignments/hw1-basics/README.md)

---

[🏠 프로그래밍응용](../README.md) · [◀ 9주차](../week09-classes/README.md) · **10주차 학습 가이드** · [10-1](10-1-encapsulation-and-inheritance.md) · [11주차 ▶](../week11-static-collections/README.md)
