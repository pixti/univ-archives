# 과제 2: List (희소 다항식 곱셈 · 단순 연결 리스트 · 이중 원형 연결 리스트)

[🏠 자료구조](../../README.md) · [📖 3주차 학습 가이드](../../week03-linked-list/README.md) · **📮 과제 2**

자료구조(GA1004) 2번째 프로그래밍 과제(배열 기반 희소 다항식 곱셈 · 단순 연결 리스트 독서 모임 관리 · 이중 원형 연결 리스트 회원 관리)의 요구사항, 교수님 **공통 피드백(0-X ~ 3-1)**과 **공식 QnA 6문항** 핵심 체크리스트, 원본 제출 코드에 대한 정직한 리뷰, 그리고 모든 피드백을 반영해 개선·검증한 리팩터링 코드(`refactored/`)를 정리한 문서이다.

---

## 1. ★ 과제 #2 공통 피드백 & 공식 QnA 총정리

### A. 공통 설계 · 코딩 스타일 · 입출력 원칙 (공통 피드백 0-X ~ 0-9)

| 번호 | 항목 | ❌ 피해야 할 나쁜 습관 | ✅ 좋은 코드 원칙 |
|---|---|---|---|
| **0-X · 0-0** | 시간 투자 & 제출 양식 | 마감 임박 착수, `package` 선언 잔존, 공백 포함 폴더명, 테스트 파일(`.txt`) · `.class` 포함 | 폴더명 공백 없이 `1.Polynomial` / `2.SinglyLinkedList` / `3.CircularDoublyLinkedList`, `.java`만 포함, `package` 제거 |
| **0-1** | `Scanner` 단일 생성 | `Polynomial` 인스턴스 필드나 `read()` 메소드 내부에서 매번 `new Scanner(System.in)` 호출 (자동 채점 실패) | `main()` 또는 `App` 클래스에서 **`Scanner(System.in)`을 단 1회 생성**해 필요한 메소드에 매개변수로 전달 |
| **0-2** | 직관적 네이밍 | 대문자 변수명(`Polynomial A, B`), 끝에 덧붙이는데 `addTerm()`, 파싱+삽입을 같이 하며 `parseLine()`, `next`를 품은 `class Member` | 변수 `camelCase`, 끝 추가는 `appendTerm()`/`pushTerm()`, 함수명과 기능을 1:1 일치, `next` 포함 노드는 `MemberNode`로 구분 |
| **0-3** | 코드 내 매직 넘버 금지 | `new Term[4]`, `menu == 5`처럼 `0` 이외의 숫자 리터럴 직접 사용 | `private static final int INITIAL_CAPACITY = 4;`, `MENU_SAVE_AND_EXIT = 5` 등 **`UPPER_SNAKE_CASE` 상수**로 선언 |
| **0-4** | `args` 인자 개수 검증 | `args[0]`을 무방비로 접근 → 인자 누락 시 `ArrayIndexOutOfBoundsException` 비정상 종료 | `if (args.length < 1)` 검사 후 적절한 안내 메시지를 출력하고 정상 종료 |
| **0-5** | 캡슐화 (`private`) | 멤버 변수를 `default`/`public` 공개(`curNode.member.name`), `resize(int)`를 `public`으로 열어 내부 파괴 허용 | 모든 멤버 변수와 `resize()` 같은 내부 보조 메소드는 **반드시 `private`** |
| **0-6** | 올바른 프로젝트 설계 | `Main` 클래스에 `memberList`, `p1, p2` 멤버 변수를 두고 `new Main()` 호출 | `main()` 지역 변수로 두거나, 제어 전용 **`App` 클래스(`PolynomialApp`, `BookClubApp`)**를 분리하고 도메인별 파일 분리 |
| **0-7** | ★ `"sort"` 네이밍 금지 | 전체 정렬이 아닌 "오름차순 위치에 끼워 넣기" 함수명에 `sort` 포함(`addMemberSorted`) | `sort`는 $O(N^2)$/$O(N\log N)$ 전체 정렬 알고리즘을 의미. 위치 삽입은 **`insertAscending()` / `insertOrderly()`** 사용 |
| **0-8** | 불필요한 분기 제거 | `while (i < n && j < m)` 직후 불필요한 `if (i == n)` 검사, `addFirst`에서 `if (isEmpty())` 중복 분기 | `head = new Node<>(item, head);`처럼 `head == null`일 때도 동일하게 동작하는 간결한 단일 코드 작성 |
| **0-9** | 중복 코드 메소드 분리 | 두 다항식 입력 루프 복붙, 파일 회원 입력과 메뉴 회원 입력 파싱을 따로 구현 | 동일한 포맷은 **단일 파싱 · 추가 메소드**로 통합해 요구사항 변경 시 수정 지점을 1곳으로 유지 |

### B. 문항별 핵심 설계 원칙 (공통 피드백 1-1 ~ 3-1)

| 번호 | 대상 | 핵심 원칙 |
|---|---|---|
| **1-1** | `1.Polynomial` | `"Res: "` 같은 응용 의존 프롬프트는 `Polynomial.print()`가 아니라 `Main`/`PolynomialApp`에서 출력한다. |
| **1-2** | `1.Polynomial` | **0도 하나의 다항식**이다. `0 0` 입력 시 곱셈 결과가 빈 줄이나 `0x^3 + ...`이 아니라 **`0`**으로 출력되어야 한다. |
| **1-3** | `1.Polynomial` | `p3 = p1.multiply(p1, p2)`나 `p3 = new Polynomial(); p3 = p3.multiply(p1, p2)`(불필요한 객체 생성 후 GC 낭비) ❌ → **`Polynomial.multiply(p1, p2)` `static` 메소드** 선호 ✅. |
| **1-4** | `1.Polynomial` | 구분자 출력(`a, b, c` / 다항식 `+`): 반복문 안에서 매번 `if (i == size - 1) break;` 비교 ❌ → **첫 원소 선출력 후 `i = 1`부터 구분자를 앞에 붙여 출력** ✅. |
| **1-5** | `1.Polynomial` | 입력·덧셈·곱셈 모두 고차항→저차항 순서가 보장되므로, $O(N)$ 탐색·밀어내기 `addTerm()` 대신 **$O(1)$ `appendTerm()`**만으로 완결한다. |
| **2-1 · 2-4** | `2.SinglyLinkedList` | 실생활 객체(`Member`, `Book`)와 저장 노드(`Node`)를 분리. 최선 설계는 **`SinglyLinkedList<Member>`**와 **`Member` 내부의 `SinglyLinkedList<Book>`** 제네릭 조합. |
| **2-2** | `2.SinglyLinkedList` | 도서 출력 구분자는 반드시 **`/`** 사용 (`\`는 이스케이프/원화 기호이므로 입출력 구분자로 사용 금지). |
| **2-3** | `2.SinglyLinkedList` | **빈 파일** 입력 및 빈 리스트 전체 출력 시 비정상 종료 없이 안전하게 동작해야 한다. |
| **2-5** | `2.SinglyLinkedList` | 발제 도서가 **0권인 회원** 및 사용자 입력에서 **`+`로 여러 권** 입력하는 경우 모두 자연스럽게 처리한다. |
| **2-6** | `2.SinglyLinkedList` | ADT 클래스(`Book`, `Member`)에 `toString()` 및 `toString(String delimiter)`를 구현해 화면(`/`)과 파일(`+`) 포맷을 깔끔히 모듈화한다. |
| **2-7** | `2.SinglyLinkedList` | ★ **2N 탐색 금지**: 새 회원을 리스트에 넣은 뒤 다시 이름으로 검색해 책을 붙이지 말고, **`Member` 생성 → `addBooksToMember(member, ...)`로 책 먼저 부착 → 리스트에 1회 삽입**! |
| **2-8** | `2.SinglyLinkedList` | **단일 함수 단일 기능**: `main()`에 파일 입출력·메뉴 출력·분기 처리를 몰아넣지 말고 영어 문장처럼 읽히는 작은 메소드로 분할한다. |
| **2-9** | `2·3 공통` | 오름차순 리스트에서 탐색·삭제 시 `curr.getName().compareTo(target) < 0` 조건을 사용해 **대상보다 큰 이름을 만나면 즉시 조기 종료**한다. |
| **2-10** | `2.SinglyLinkedList` | 발제 도서는 효율을 위해 **도서 연결 리스트 맨 앞(`addFirst`, $O(1)$)**에 삽입한다(맨 뒤 추가 또는 일자 정렬 과해석 감점). 불필요한 추가 프롬프트 금지. |
| **3-1** | `3.CircularDoublyLinkedList` | `printFromTarget`에서 탐색 `while` 안에 출력 `while`을 중첩($O(N^2)$처럼 보임) 금지 → **`findKeyNode()`로 시작 노드 확보 후 `do`/단일 루프로 한 바퀴 순회($O(N)$)**, 단 `dummyHead` 출력 제외! |

### C. 공식 QnA 6문항 핵심 요약

| QnA | 질문 요지 | 교수님 공식 답변 핵심 |
|:-:|---|---|
| **Q1** | 다항식 곱셈의 시간 복잡도는 $O(N^2)$ 아닌가? | 두 다항식 항 수 $M, K$에 대해 항끼리 곱하는 2중 루프 $O(M \cdot K)$는 본질적으로 필요하다. 단, 부분곱을 결과에 통합할 때 **다항식 덧셈을 쓰면 $O(M+K)$**이지만, 매번 정렬·밀어내기를 쓰면 **$O((M+K)^2)$**로 악화되므로 반드시 덧셈을 활용해야 한다. |
| **Q2** | 클래스는 어떻게 분리하는 것이 좋은가? | `Main.java`는 `app.run()` 호출만 담당하고, 입출력 제어용 `*App.java`와 순수 자료구조/도메인 클래스(`Polynomial`, `Member`, `Book`, `Node`)를 명확히 분리한다. |
| **Q3** | 제네릭(Generic)을 사용해도 되는가? | 이번 과제 필수 조건·가산점은 아니지만 구현할 수 있다면 권장한다. 단, **`Object` 타입으로 흉내 내는 제네릭은 절대 금지**(HW#1 피드백 0-6). |
| **Q4** | 회원 목록과 도서 목록의 2중 연결 리스트 설계가 헷갈린다. | 한 노드에 `nextMember`, `nextBook`을 억지로 우겨 넣지 말 것 ❌. 배열이라면 `Member[]`와 `Member` 안의 `Book[]`로 설계했을 구조를 **각각 연결 리스트로 1:1 치환**하면 된다 ✅. |
| **Q5** | `regex` 금지면 `split()`도 못 쓰는가? | 단순 구분자(`str.split(" ")`, `str.split("+")` 수준)만 허용하며, 복잡한 정규식 도구 사용은 감점/개별 검사 대상이다. 직접 `indexOf`/`substring`으로 파싱할 수 있어야 한다. |
| **Q6** | Windows 업데이트 후 압축 해제 폴더의 읽기 전용 속성이 안 풀린다. | 채점 환경에서 배치(batch) 작업으로 일괄 해제하므로 걱정하지 않아도 된다. |

---

## 2. 프로그래밍 과제 3문항 — 제출 코드 리뷰 & 리팩터링

> 원본 제출 폴더(`1.Polynomial/`, `2.SinglyLinkedList/`, `3.CircularDoublyLinkedList/`)는 학습 기록 보존을 위해 **그대로 유지**하고, 모든 피드백을 반영한 개선 코드를 `refactored/` 아래에 작성해 컴파일 · 실행 테스트를 완료하였다.

---

### 문제 1) 배열 기반 희소 다항식 곱셈 (`1.Polynomial`)

- **원본 제출 코드**: [Main.java](1.Polynomial/Main.java) · [PolynomialApp.java](1.Polynomial/PolynomialApp.java) · [Polynomial.java](1.Polynomial/Polynomial.java) · [Term.java](1.Polynomial/Term.java) · [PolynomialReader.java](1.Polynomial/PolynomialReader.java) · [PolynomialPrinter.java](1.Polynomial/PolynomialPrinter.java)
- **리팩터링 코드**: [Main.java](refactored/1.Polynomial/Main.java) · [PolynomialApp.java](refactored/1.Polynomial/PolynomialApp.java) · [Polynomial.java](refactored/1.Polynomial/Polynomial.java) · [Term.java](refactored/1.Polynomial/Term.java)

#### 정직한 코드 리뷰

- ✅ **잘한 점**:
  1. `Main` → `PolynomialApp` → `Polynomial`/`Term` 역할 분리가 깔끔하고, `"Res: "` 출력을 `Polynomial`이 아닌 `PolynomialApp`에 배치했다(피드백 0-6, 1-1, QnA 2 충족).
  2. `Scanner(System.in)`를 `PolynomialApp`에서 단 1회 생성해 전달했다(피드백 0-1 충족).
  3. `Polynomial.multiply(firstPoly, secondPoly)`를 `static` 메소드로 설계해 각 부분곱을 $O(N)$ `add()`로 합산했고, 계수 `0` 항을 저장하지 않으며 0 다항식일 때 `"0"`을 출력했다(피드백 1-2, 1-3, 1-5, QnA 1 충족).
  4. 모든 멤버 변수와 `resize()`가 `private`으로 캡슐화되었다(피드백 0-5 충족).
- ❌ **개선점 (리팩터링 반영 사항)**:
  1. **매직 넘버 하드코딩 (피드백 0-3)**: `new Term[4]`, `termArray.length * 2` → `private static final int INITIAL_CAPACITY = 4;`, `GROWTH_FACTOR = 2;` 상수화.
  2. **네이밍 및 타입 불일치 (피드백 0-2, 1-5)**: 스택 용어와 혼동되는 `push()` → **`appendTerm()`**으로 변경. 계수를 `double`로 받고 출력 시 `(int)`로 강제 잘라내기하던 불일치를 스펙에 맞춰 `int`로 통일. `getTerm(int)`에 음수 인덱스 방어 검사 추가.
  3. **구분자 출력 최적화 및 `toString()` (피드백 1-4, 2-6)**: `PolynomialPrinter`에서 매 반복마다 `if (index < termCount - 1)`를 검사하던 구조를 제거하고, **`Polynomial.toString()`**에서 첫 항을 먼저 출력한 뒤 `for (int idx = 1; ...)`로 부호(`+` / `-`)를 붙여 스펙의 권장 출력(`3x^5 + 3x^4 - 4x^3 + 2x - 1`)까지 구현.
  4. **중복 제거 및 조기 종료**: `add()`를 `static`으로 통일하고 피연산자가 0 다항식이면 `multiply()`에서 즉시 빈 다항식 반환, 부분곱 생성 로직을 `private Polynomial multiplyByTerm(Term factor)` 헬퍼로 분리.

---

### 문제 2) 단순 연결 리스트 독서 모임 관리 (`2.SinglyLinkedList`)

- **원본 제출 코드**: [Main.java](2.SinglyLinkedList/Main.java) · [SinglyLinkedListApp.java](2.SinglyLinkedList/SinglyLinkedListApp.java) · [SinglyLinkedList.java](2.SinglyLinkedList/SinglyLinkedList.java) · [Member.java](2.SinglyLinkedList/Member.java) · [MemberNode.java](2.SinglyLinkedList/MemberNode.java) · [Book.java](2.SinglyLinkedList/Book.java) · [BookNode.java](2.SinglyLinkedList/BookNode.java) · [MemberReader.java](2.SinglyLinkedList/MemberReader.java) · [MemberPrinter.java](2.SinglyLinkedList/MemberPrinter.java)
- **리팩터링 코드**: [Main.java](refactored/2.SinglyLinkedList/Main.java) · [BookClubApp.java](refactored/2.SinglyLinkedList/BookClubApp.java) · [SinglyLinkedList.java](refactored/2.SinglyLinkedList/SinglyLinkedList.java) · [Member.java](refactored/2.SinglyLinkedList/Member.java) · [Book.java](refactored/2.SinglyLinkedList/Book.java)

#### 정직한 코드 리뷰

- ✅ **잘한 점**:
  1. 더미 헤드와 `tail` 없이 요구사항대로 구현했고, 발제 도서를 `new BookNode(newBook, head)`로 맨 앞에 $O(1)$ 삽입했다(피드백 2-10 충족).
  2. `Member`/`MemberNode`, `Book`/`BookNode`로 데이터와 노드를 명확히 분리했으며(피드백 2-1, 2-4, QnA 4), 화면 구분자 `/`와 파일 구분자 `+`를 올바르게 구분했다(피드백 2-2).
  3. 정규식 없이 `indexOf`/`substring`으로 직접 파싱했고(QnA 5), 빈 파일과 도서 0권 회원을 안전하게 처리했다(피드백 2-3, 2-5).
- ❌ **개선점 (리팩터링 반영 사항)**:
  1. **⚠ 출력/저장 공백 버그 발견 및 수정 (`MemberPrinter.formatMember`)**: 원본 코드는 `memberInfo += " " + date + " " + title; if (next != null) memberInfo += separator;` 형태로 반복해, 2번째 책부터 `250308 넥서스/ 241201 소년이 온다` · `250308 넥서스+ 241201 소년이 온다`처럼 **구분자 뒤에 불필요한 공백이 삽입되는 버그**가 있었다. → `Member.toString(String bookDelimiter)`와 `SinglyLinkedList.join(String delimiter)`(첫 원소 선출력 패턴 — 피드백 1-4, 2-6) + `StringBuilder`로 완벽히 수정.
  2. **⚠ 회원 추가 시 $2N$ 이상 중복 탐색 (피드백 2-7)**: `MemberReader.parseLineAndAdd()`가 회원을 리스트에 넣은 뒤 도서마다 `list.addBook(name, ...)`으로 **방금 넣은 회원을 처음부터 다시 탐색**하고 있었다(책 $k$권이면 최대 $(k+1)N$). → `parseMemberWithBooks()`에서 `Member`에 책을 먼저 모두 연결한 뒤 `memberList.insertAscending(member)`를 **단 1회 호출**하도록 개선. 메뉴 3(도서 추가)에서도 같은 `addBooksToMember()`를 재사용해 `+` 다중 책 입력까지 일관되게 지원(피드백 2-5).
  3. **`args` 인자 검증 누락 (피드백 0-4)**: `Main.main()`에 `if (args.length < 1)` 검증 추가.
  4. **`sort` 네이밍 및 복합 책임 메소드 분리 (피드백 0-2, 0-7)**: `addMemberSorted()` → **`insertAscending()`**으로 개명, `parseLineAndAdd`의 파싱과 삽입 책임을 분리.
  5. **오름차순 조기 종료 미적용 (피드백 2-9)**: `findAscending()`, `removeAscending()`에서 `compareTo(key) < 0` 조건으로 대상보다 큰 이름을 만나면 즉시 탐색 종료. 삭제 시 `targetNode.setNext(null)` GC 고립 추가.
  6. **제네릭 통합 및 내부 `Node` 은닉 (피드백 2-1, 0-5, 0-3)**: `getHead()`로 내부 `MemberNode`를 외부에 노출하던 구조를 제거하고, **`SinglyLinkedList<E extends Comparable<E>>`** 하나에 `private static class Node<E>`를 은닉해 `SinglyLinkedList<Member>`와 `Member` 내부의 `SinglyLinkedList<Book>`을 모두 통합 구현. 메뉴 번호 `1~5` 상수화 및 `try-with-resources`로 `Scanner` 정리.

---

### 문제 3) 이중 원형 연결 리스트 회원 관리 (`3.CircularDoublyLinkedList`)

- **원본 제출 코드**: [Main.java](3.CircularDoublyLinkedList/Main.java) · [CircularDoublyLinkedListApp.java](3.CircularDoublyLinkedList/CircularDoublyLinkedListApp.java) · [CircularDoublyLinkedList.java](3.CircularDoublyLinkedList/CircularDoublyLinkedList.java) · [Member.java](3.CircularDoublyLinkedList/Member.java) · [MemberNode.java](3.CircularDoublyLinkedList/MemberNode.java) · [MemberReader.java](3.CircularDoublyLinkedList/MemberReader.java) · [MemberPrinter.java](3.CircularDoublyLinkedList/MemberPrinter.java)
- **리팩터링 코드**: [Main.java](refactored/3.CircularDoublyLinkedList/Main.java) · [MemberListApp.java](refactored/3.CircularDoublyLinkedList/MemberListApp.java) · [CircularDoublyLinkedList.java](refactored/3.CircularDoublyLinkedList/CircularDoublyLinkedList.java) · [Member.java](refactored/3.CircularDoublyLinkedList/Member.java)

#### 정직한 코드 리뷰

- ✅ **잘한 점**:
  1. 더미 헤드 1개(`dummy.next = dummy; dummy.prev = dummy;`)로 이중 원형 연결 리스트를 간결하게 구성했다.
  2. `printFromTarget()`에서 `findMember()`를 재사용하고 단일 루프로 한 바퀴 순회하며 `dummy`를 건너뛰어 $O(N)$으로 정확히 구현했다(피드백 3-1 충족).
  3. 정순(`dummy.next`), 역순(`dummy.prev`) 순회와 빈 파일 처리가 깔끔하다(피드백 2-3 충족).
- ❌ **개선점 (리팩터링 반영 사항)**:
  1. **`args` 인자 검증 누락 (피드백 0-4)**: `Main.main()`에 `if (args.length < 1)` 방어 추가.
  2. **`sort` 네이밍 제거 (피드백 0-7)**: `addMemberSorted()` → **`insertAscending()`**.
  3. **오름차순 조기 종료 미적용 (피드백 2-9)**: `findKeyNode()`가 `dummy`까지 전체 순회하던 것을 `compareTo(key) < 0` 조기 종료로 최적화.
  4. **내부 `Node` 외부 노출(`getDummy()`) 제거 및 제네릭화 (피드백 0-5, 2-6)**: `CircularDoublyLinkedList<E extends Comparable<E>>` 내부에 `private static class Node<E>`를 완전히 은닉하고, `addBetween()` / `removeNode()`(GC 고립 `prev=null, next=null` 포함) 헬퍼와 `forEachAscending()`, `forEachDescending()`, `forEachFromTarget()` 메소드로 순회를 캡슐화. `Member.toString()` 구현.
  5. **메뉴 상수화 및 책임 분리 (피드백 0-2, 0-3)**: 메뉴 `1~6` 상수화 + `switch` 문 적용, `parseMember()`가 파싱만 전담하도록 분리.

---

## 3. 리팩터링 코드 컴파일 · 실행 검증 결과

`refactored/` 아래 3개 프로젝트 전체에 대해 `javac -encoding UTF-8` 컴파일 및 스펙 시나리오 · 경계 케이스 실행 테스트를 통과하였다.

| 프로젝트 | 검증 시나리오 | 결과 |
|---|---|:-:|
| **`refactored/1.Polynomial`** | ① `(3x³ - x + 1)(x² + x - 1)` → `Res: 3x^5 + 3x^4 - 4x^3 + 2x - 1`<br>② 영 다항식 `(0 0) × (3x² + 1)` → `Res: 0`<br>③ 초기 용량 4 초과 리사이징 + 항 상쇄 `(x⁴+x³+x²+x+1)(x-1)` → `Res: x^5 - 1` | ✅ 통과 |
| **`refactored/2.SinglyLinkedList`** | ① `args` 누락 시 `Usage:` 출력 후 정상 종료<br>② 빈 파일 로드 및 메뉴 1/5 정상 동작<br>③ 스펙 시나리오(삽입·정렬 출력·도서 맨 앞 추가·삭제·없는 회원 무출력·파일 저장: `/` 화면 출력 및 `+` 파일 저장 공백 없음 검증) | ✅ 통과 |
| **`refactored/3.CircularDoublyLinkedList`** | ① `args` 누락 및 빈 파일 정상 처리<br>② 스펙 시나리오(오름차순·내림차순 출력, 삽입·삭제, `임지훈` 시작 순환 출력 `임지훈 → 한마음 → 감우성`, 파일 저장) | ✅ 통과 |

---

[🏠 자료구조](../../README.md) · [📖 3주차 학습 가이드](../../week03-linked-list/README.md) · **📮 과제 2**
