# 자바프로그래밍 시험 대비 정리

[🏠 자바프로그래밍](README.md)

수업에서 실제로 풀었던 **퀴즈**를 주차별로 모으고, 강의 노트 끝의 **연습문제**와 함께 시험 유형별로 정리하였다. 퀴즈는 강의 자료의 문장과 실습 코드가 그대로 나오는 경우가 많아서 시험에도 비슷하게 나올 가능성이 높다.

## 📚 공부 방법

1. 주차별 **퀴즈**를 문제만 보고 먼저 풀어 본 뒤, 해설의 ⚠ 표시를 확인한다.
2. 강의 노트 끝의 **연습문제**를 푼다. 실행 결과 문제는 직접 실행해 확인한다.
3. 아래 [자주 틀리는 함정](#-자주-틀리는-함정)을 시험 직전에 다시 훑는다.

## 1. 주차별 실제 퀴즈와 연습문제

| 주차 | 실제 퀴즈 | 출제 포인트 | 노트 연습문제 |
|---|---|---|---|
| 2 | [변수와 자료형 · 수식](week02-basics/2-quiz/README.md) | 자료형 선택, 식별자 규칙, 지수 표기, 이스케이프, 연산 결과, 논리식 해석, 증감 연산자 계산 순서 | [2-1](week02-basics/1-lecture/2-1-program-structure-console-io-import.md#연습문제) · [2-2](week02-basics/1-lecture/2-2-variables-and-data-types.md#연습문제) · [2-3](week02-basics/1-lecture/2-3-literals-symbolic-constants-assignment.md#연습문제) · [2-4](week02-basics/1-lecture/2-4-assignment-practice-type-casting-user-defined-types.md#연습문제) · [2-5](week02-basics/1-lecture/2-5-expressions-arithmetic-operators.md#연습문제) · [2-6](week02-basics/1-lecture/2-6-bitwise-relational-operators.md#연습문제) · [2-7](week02-basics/1-lecture/2-7-logical-compound-assignment-conditional-operators.md#연습문제) |
| 3 | [조건문](week03-conditionals/2-quiz/README.md) | 조건식은 `boolean`, 문법 · 논리 오류 찾기, `if` → `switch` 변환, fall-through | [3-1](week03-conditionals/1-lecture/3-1-if-statement.md#연습문제) · [3-2](week03-conditionals/1-lecture/3-2-if-statement-practice.md#연습문제) · [3-3](week03-conditionals/1-lecture/3-3-if-practice-switch-statement.md#연습문제) |
| 4 | [반복문](week04-iteration/2-quiz/README.md) | 출력 결과 예측, `while` ↔ `for` 변환, Σ · Π 계산, 반복 변수의 범위 | [4-1](week04-iteration/1-lecture/4-1-while-loop.md#연습문제) · [4-2](week04-iteration/1-lecture/4-2-do-while-loop.md#연습문제) · [4-3](week04-iteration/1-lecture/4-3-for-loop.md#연습문제) · [4-4](week04-iteration/1-lecture/4-4-break-continue-nested-for-foreach.md#연습문제) |
| 5 | [배열](week05-arrays/2-quiz/README.md) | 선언 · 초기화 오류, 범위를 벗어난 인덱스, ★ `clone()` vs `=` 대입, 2차원 · Jagged 배열, `data[r].length` | [5-1](week05-arrays/1-lecture/5-1-array-declaration-creation-usage.md#연습문제) · [5-2](week05-arrays/1-lecture/5-2-array-sorting-searching.md#연습문제) · [5-3](week05-arrays/1-lecture/5-3-array-copy-multidimensional-arrays.md#연습문제) |
| 6 | [문자열](week06-strings/2-quiz/README.md) | ★ `equals` vs `==`, `compareTo`, `substring` 예외, `split`, `matches`, `StringBuilder`의 `replace` · `capacity`, `Pattern` / `Matcher` 빈칸 | [6-1](week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md#연습문제) · [6-2](week06-strings/1-lecture/6-2-split-format-practice.md#연습문제) · [6-3](week06-strings/1-lecture/6-3-stringbuilder.md#연습문제) · [6-4](week06-strings/1-lecture/6-4-regex-pattern-matcher.md#연습문제) |
| 7 | [클래스](week07-classes/2-quiz/README.md) | 클래스와 객체, getter / setter를 쓰는 이유, 오류 찾기, ★ static 필드 출력 결과(기말 출제 유력), static 메소드에서 인스턴스 멤버 사용 오류, 내부 클래스 | [7-1](week07-classes/1-lecture/7-1-class-definition-fields-methods.md#연습문제) · [7-2](week07-classes/1-lecture/7-2-this-static-fields-static-methods.md#연습문제) · [7-3](week07-classes/1-lecture/7-3-access-modifiers-scope-overloading.md#연습문제) · [7-4](week07-classes/1-lecture/7-4-argument-passing-command-line-arguments.md#연습문제) · [7-5](week07-classes/1-lecture/7-5-inner-classes.md#연습문제) · [7-6](week07-classes/1-lecture/7-6-packages.md#연습문제) |
| 9 | [생성자와 소멸자](week09-constructors/2-quiz/README.md) | 생성자 개념, 오버로딩 규칙, Cat 코드의 오류 4가지(`void Cat()`은 일반 메소드), 복사 생성자 | [9-1](week09-constructors/1-lecture/9-1-date-and-time.md#연습문제) · [9-2](week09-constructors/1-lecture/9-2-enumeration.md#연습문제) · [9-3](week09-constructors/1-lecture/9-3-constructors-and-destructors.md#연습문제) |
| 10 | [상속](week10-inheritance/2-quiz/README.md) | `super.메소드()`, 오버로딩 vs 오버라이딩, ★ 생성자 · 소멸자 호출 순서 O/X, 추상 클래스 · 인터페이스, Human / Student | [10-1](week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#연습문제) · [10-2](week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#연습문제) · [10-3](week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#연습문제) |
| 11 | [예외 처리](week11-exceptions/2-quiz/README.md) | `Throwable` 계층, `throw` · `throws` 빈칸, checked vs unchecked, 사용자 정의 예외, catch 순서 | [11-1](week11-exceptions/1-lecture/11-1-exception-handling-basics-order.md#연습문제) · [11-2](week11-exceptions/1-lecture/11-2-checked-unchecked-custom-exceptions.md#연습문제) |
| 12 | [지네릭과 컬렉션](week12-generics/2-quiz/README.md) | 오버로딩 vs 지네릭 메소드(`int[]`는 `T[]` 불가), `<T extends Comparable<T>>`, ArrayList 평균, LinkedList, HashMap 반복 | [12-1](week12-generics/1-lecture/12-1-generic-classes-methods-wildcards.md#연습문제) · [12-2](week12-generics/1-lecture/12-2-collections-iterator-set.md#연습문제) · [12-3](week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md#연습문제) · [12-4](week12-generics/1-lecture/12-4-queue-priorityqueue-linkedlist.md#연습문제) · [12-5](week12-generics/1-lecture/12-5-map-hashmap-treemap-linkedhashmap.md#연습문제) |
| 13 | [파일 입출력](week13-file-io/2-quiz/README.md) | ★ 빈칸 (a) \~ (o)(바이트 · 문자 스트림, 인코딩, `FileReader` · `Scanner` · `PrintWriter`), O/X(`readChars()` 없음), `getEncoding()` · `useDelimiter` 실행 결과 | [13-1](week13-file-io/1-lecture/13-1-stream-byte-stream.md#연습문제) · [13-2](week13-file-io/1-lecture/13-2-char-stream-buffer-stream.md#연습문제) · [13-3](week13-file-io/1-lecture/13-3-scanner.md#연습문제) · [13-4](week13-file-io/1-lecture/13-4-printwriter.md#연습문제) · [13-5](week13-file-io/1-lecture/13-5-tokenizing.md#연습문제) · [13-6](week13-file-io/1-lecture/13-6-serialization.md#연습문제) · [13-7](week13-file-io/1-lecture/13-7-file-class.md#연습문제) |

## 2. 시험 유형별 모음

퀴즈에 나온 형태는 크게 네 가지이다.

### (1) 실행 결과 쓰기

| 주제 | 꼭 풀어 볼 문제 |
|---|---|
| 증감 연산자 · 문자열 연결 | [2-5 연습 02](week02-basics/1-lecture/2-5-expressions-arithmetic-operators.md#연습문제), [2-7 연습 01 · 02](week02-basics/1-lecture/2-7-logical-compound-assignment-conditional-operators.md#연습문제) |
| 중첩 if, switch fall-through | [3-1 연습 01](week03-conditionals/1-lecture/3-1-if-statement.md#연습문제), [3-3 연습 01](week03-conditionals/1-lecture/3-3-if-practice-switch-statement.md#연습문제) |
| break / continue, 이중 반복 | [4-1 연습 01](week04-iteration/1-lecture/4-1-while-loop.md#연습문제), [4-4 연습 01 · 02](week04-iteration/1-lecture/4-4-break-continue-nested-for-foreach.md#연습문제) |
| 배열 공유와 `clone()` | [5-3 연습 01](week05-arrays/1-lecture/5-3-array-copy-multidimensional-arrays.md#연습문제), [7-4 연습 01 · 02](week07-classes/1-lecture/7-4-argument-passing-command-line-arguments.md#연습문제) |
| String 메소드, `==` vs `equals`, StringBuilder | [6-1 연습 01 · 02 · 04](week06-strings/1-lecture/6-1-string-creation-comparison-search-manipulation.md#연습문제), [6-3 연습 01 · 02](week06-strings/1-lecture/6-3-stringbuilder.md#연습문제) |
| static 필드 | [7-2 연습 01](week07-classes/1-lecture/7-2-this-static-fields-static-methods.md#연습문제), [7주차 퀴즈 7번](week07-classes/2-quiz/README.md) |
| 생성자 호출 순서, 바인딩 | [10-1 연습 01](week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#연습문제), [10-3 연습 01 · 03](week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#연습문제) |
| try-catch-finally | [11-1 연습 01 · 02](week11-exceptions/1-lecture/11-1-exception-handling-basics-order.md#연습문제) |
| 컬렉션 메소드 | [12-3 연습 01 · 02](week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md#연습문제), [12-4 연습 01 · 02](week12-generics/1-lecture/12-4-queue-priorityqueue-linkedlist.md#연습문제), [12-5 연습 01](week12-generics/1-lecture/12-5-map-hashmap-treemap-linkedhashmap.md#연습문제) |
| 파일 · 인코딩 · 토큰 | [13주차 퀴즈 3 \~ 5번](week13-file-io/2-quiz/README.md#3--5-실행-결과-쓰기), [13-1 연습 02](week13-file-io/1-lecture/13-1-stream-byte-stream.md#연습문제), [13-5 연습 01 · 02](week13-file-io/1-lecture/13-5-tokenizing.md#연습문제) |

### (2) 오류 찾아 고치기

- 2주차: 초기화하지 않은 지역 변수, 범위를 넘는 리터럴, `float f = 3.14;`
- 3주차: `if (x = 5)`, `if (...);`, 조건 검사 순서(논리 오류)
- 5주차: 배열 선언에 크기 쓰기, `new int[3]{1, 2, 3}`, `new int[][3]`
- 7 · 9주차: static 메소드에서 인스턴스 멤버 · `this` 사용, 반환형만 다른 오버로딩, 생성자를 만들면 기본 생성자가 사라짐, `void Cat()`
- 10주차: 추상 메소드에 몸체, 추상 클래스를 `new`, `final` 메소드 재정의, 접근 범위 좁히기
- 11주차: 부모 예외를 먼저 catch, `throw` 없이 `new 예외()`만 쓰기
- 12주차: `ArrayList<int>`, `new T[10]`, `List<Integer>`를 `List<Number>`에 넘기기

### (3) 빈칸 · O/X · 개념 서술

- 6주차 `Pattern` / `Matcher` 빈칸, 10주차 O/X 9문항, 11주차 `throw` · `throws` 빈칸, 13주차 빈칸 (a) \~ (o)와 O/X가 대표적이다.
- 개념 서술: getter / setter를 쓰는 이유, 오버로딩 vs 오버라이딩, 추상 클래스 vs 인터페이스, checked vs unchecked, 바이트 스트림 vs 문자 스트림, 직렬화와 `transient`

### (4) 코드 작성

- 조건 · 반복: 학점, 윤년, 중간값, 소수, 별 찍기, 구구단
- 배열 · 문자열: 최대값과 위치, 깊은 복사, 문자 세기, `split`으로 합계
- 클래스: 필드 · 메소드 · 생성자 체이닝(`this(...)`), static 카운터, 사용자 정의 예외
- 컬렉션: 지네릭 `max`, `Comparable` 구현, 단어 개수 세기(`HashMap`), Iterator로 삭제
- 파일: 한 줄씩 읽기(`BufferedReader` / `Scanner`), `PrintWriter`로 쓰기, CSV 저장과 읽기, 객체 직렬화

## ⚠ 자주 틀리는 함정

| 주차 | 함정 |
|---|---|
| 2 | `"1+2=" + 1 + 2`는 `1+2=12`. 정수 나눗셈 `7 / 2 = 3`, `%`의 부호는 왼쪽을 따른다. `x += 3.7`은 자동 형변환되지만 `x = x + 3.7`은 오류 |
| 3 | `else`는 가장 가까운 `if`와 짝. switch는 처음 한 번만 점프하고 `break`가 없으면 아래로 흘러간다. `long` · `double` · `boolean`은 switch 불가 |
| 4 | `break` 뒤에는 증감식도 실행되지 않는다. for-each 변수를 바꿔도 배열은 그대로 |
| 5 | `b = a`는 공유, `a.clone()`은 새 배열. 2차원 배열의 `clone()`은 얕은 복사. `binarySearch`는 정렬 후, 없으면 `-(삽입 위치) - 1` |
| 6 | 문자열 내용 비교는 항상 `equals()`. `String`은 바뀌지 않으므로 `s.trim();`만 쓰면 그대로. `substring(a, b)`는 b 앞까지 |
| 7 | static 필드는 모든 객체가 공유. static 메소드에서 `this`와 인스턴스 필드 사용 불가. 반환형만 다른 메소드는 오버로딩이 아니다 |
| 9 | 생성자를 하나라도 만들면 기본 생성자가 없어진다. `this(...)`는 생성자의 첫 문장(수업 기준) |
| 10 | 생성은 부모 → 자식. 필드 · static은 변수 타입, 인스턴스 메소드는 실제 객체로 결정. 다운캐스팅은 원래 그 타입일 때만 성공 |
| 11 | 자식 예외를 먼저 catch. `finally`는 `return`이 있어도 실행. `RuntimeException` 계열만 unchecked |
| 12 | 지네릭에 기본형 불가, 지네릭은 불공변. `remove(1)`은 위치, `remove(Integer.valueOf(1))`은 값. `PriorityQueue` 출력은 정렬 순서가 아님. `hashCode()`와 `equals()`는 함께 재정의 |
| 13 | `write(int)`는 맨 끝 1바이트. `readChars()`는 없다. 인코딩 ≠ 디코딩이면 깨짐. `getEncoding()`은 `UTF8`. `nextInt()` 뒤 `nextLine()`은 빈 문자열. `close()`를 안 하면 버퍼가 저장되지 않는다. 없는 경로는 `isFile()` · `isDirectory()` 모두 `false` |
