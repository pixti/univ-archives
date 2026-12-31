# Week 01: 자바 문법 총복습 · OOP · tensDigit

[🏠 프로그래밍응용](../README.md) · [◀ 0주차](../week00-introduction/README.md) · **1주차 학습 가이드** · [1-1](1-1-java-fundamentals.md) · [1-2](1-2-oop-classes-and-interfaces.md) · [1-3](1-3-tens-digit.md) · [2주차 ▶](../week02-for-loop-star/README.md)

[◀ 0주차: 강의 소개](../week00-introduction/README.md) · 다음: [1-1. 자바 기초 문법 · 제어문 · 배열 · 예외 · I/O 스트림 ▶](1-1-java-fundamentals.md)

프로그래밍응용(GA1007) 1주차 정리이다. 방대한 자바 복습 교안 2종(`01.java_intro1.pdf` 62쪽, `02.java_intro2.pdf` 80쪽)과 첫 코딩 실습인 `tensDigit` 및 예외 처리(`try-catch`) 교안(`1강 - tensDigit.pdf`)을 3편의 노트로 체계적으로 정리하고, 실행 가능한 검증 코드를 함께 수록하였다.

## 📚 1주차 강의 노트

| 편 | 노트 | 원본 자료 | 핵심 내용 |
|---|---|---|---|
| **1-1** | [자바 기초 문법 · 제어문 · 배열 · 예외 · I/O 스트림](1-1-java-fundamentals.md) | `01.java_intro1.pdf` (62p) | JVM 플랫폼, 8대 기본 타입 · 리터럴 · `final`, 산술·관계·비트·논리·문자열 연산자, 형변환, `if`/`while`/`for`/`switch`, 배열 기초, Parameter vs Argument, 예외 처리, Byte/Char · Buffered/Data I/O 스트림 |
| **1-2** | [객체지향 프로그래밍(OOP) · 클래스 · 상속 · 인터페이스](1-2-oop-classes-and-interfaces.md) | `02.java_intro2.pdf` (80p) | OOP 4대 특성, `Book` 클래스 · 생성자 오버로딩, `==` vs `.equals()`, `static`, `this`, `Complex` 참조 공유 vs 복사 생성자, 상속 · `super` · 오버라이딩, `instanceof`/`getClass()`, 패키지 · 접근 제어자, `final`/`abstract`/`interface` · 다형성 |
| **1-3** | [실습: tensDigit (10의 자리 추출) & 예외 처리](1-3-tens-digit.md) | `1강 - tensDigit.pdf` | `(num / 10) % 10` vs `(num % 100) / 10`, 한 자리 수 · 음수 · `Integer.MIN_VALUE` 경계값 검증, `throws Exception` vs `try-catch` (`ArithmeticException`), 시간/공간 복잡도 $O(1)$ |

## 💻 1주차 실행 코드 & 시각 자료

- 실행 코드: [code/TensDigit.java](code/TensDigit.java) — 두 가지 자릿수 분리 방식, 음수/경계값 테스트, `ArithmeticException` `try-catch` 데모
- 시각 자료:
  - [images/tens-digit-flow.svg](images/tens-digit-flow.svg) — `tensDigit` 자릿수 분리 파이프라인 및 예외 처리 흐름
  - [images/oop-reference-vs-copy.svg](images/oop-reference-vs-copy.svg) — `Complex` 객체 참조 공유(얕은 복사) vs 복사 생성자 Stack/Heap 메모리 비교

## 🔗 관련 과목 연계 (자바프로그래밍 · 자료구조)

- **자바프로그래밍**: [2-2. 변수와 자료형](../../java-programming/week02-basics/1-lecture/2-2-variables-and-data-types.md) · [2-5. 수식과 산술 연산자](../../java-programming/week02-basics/1-lecture/2-5-expressions-arithmetic-operators.md) · [2-6. 비트·관계 연산자](../../java-programming/week02-basics/1-lecture/2-6-bitwise-relational-operators.md) · [2-7. 논리·복합대입·조건 연산자](../../java-programming/week02-basics/1-lecture/2-7-logical-compound-assignment-conditional-operators.md)
- **자료구조**: [1-4. 자료구조를 위한 자바 복습](../../data-structures/week01-intro/1-4-java-review.md) — 캡슐화(`private`), `final` 상수, `throw` vs `throws`, Stack/Heap 메모리 구조가 1주차 교안(`01`/`02`)과 1:1로 맞물린다.

---

[🏠 프로그래밍응용](../README.md) · [◀ 0주차](../week00-introduction/README.md) · **1주차 학습 가이드** · [1-1](1-1-java-fundamentals.md) · [1-2](1-2-oop-classes-and-interfaces.md) · [1-3](1-3-tens-digit.md) · [2주차 ▶](../week02-for-loop-star/README.md)
