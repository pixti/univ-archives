# 과제 4: Tree (완전 이진 트리 · 수식 트리 계산기 · 이진 검색 트리)

[🏠 자료구조](../../README.md) · [📖 7주차 학습 가이드](../../week07-balanced-search-tree/README.md) · **📮 과제 4**

자료구조(GA1004) 4번째 프로그래밍 과제(Tree 3문항)의 요구사항, 교수님 **공통 피드백(`0-1 ~ 1-3`)** 및 공지 사항, 원본 제출 코드(`20210474/`)의 솔직한 코드 리뷰, 그리고 모든 피드백과 미제출 문항(`3.BST`)까지 완성한 리팩터링 코드(`refactored/`)를 정리한 문서이다.

> **원본 보존 원칙**: 실제 제출한 [`20210474/`](20210474) 폴더의 코드는 수정하지 않고 원본 그대로 보존하며, 개선된 모범 구현은 [`refactored/`](refactored) 아래에 별도로 구성하였다.

---

## 1. ★ 과제 #4 공통 피드백 & 공지 총정리

교수님이 배포한 **과제 #4 공통 피드백(0603 7pm 업데이트)**과 추가 공지(`[0505]`, `[0506]`)의 핵심 원칙을 체크리스트로 정리하였다.

### A. 설계 · 예외 처리 · 문법 원칙 (공통 피드백 `0-1 ~ 0-4`)

| 번호 | 항목 | ❌ 피해야 할 나쁜 코드 | ✅ 좋은 코드 원칙 |
|---|---|---|---|
| **0-1** | **클래스 사용자 중심 API 설계** | `main()`에서 `t.preorder(1);`, `t.fillValues(1);`처럼 내부 시작 인덱스 `1`을 사용자가 직접 넘기게 강제 | 공개 메소드는 **`t.preorder()`** / **`t.toPreorderString()`**처럼 매개변수 없이 제공하고, 내부에서 `private` 헬퍼 `appendPreorder(ROOT_INDEX, ...)`를 호출 |
| **0-2** | **예외 처리 (`try-catch`)** | 잘못된 수식(괄호 불일치, 0으로 나누기 등)에서 예외를 `throw`만 하고 호출부에서 `catch`하지 않아 프로그램이 비정상 종료(크래시) | 예측 가능한 예외는 호출부(`Main` 루프)에서 **`catch`해 오류 메시지를 출력**하고 다음 입력을 정상적으로 계속 처리 |
| **0-3** | **역할에 맞는 메소드 사용** | `if (!curOperator.isLeftAssociation())`처럼 결합법칙 검사 메소드를 단항 연산자 판별에 오용 *(오른쪽 결합 이항 연산자 `=` 추가 시 버그 발생!)* | 결합법칙은 `isLeftAssociative()`, 단항 여부는 **`isUnaryOperator()`**로 역할을 명확히 분리 *(함수 재사용 ≠ 함수 오사용)* |
| **0-4** | **`switch-case` 문법** | 같은 반환값인데 `case "(" : return 8; case "{" : return 8;`처럼 중복 나열하거나 한 줄에 `case`를 붙여 가독성 저하 | `case "(", "{" -> 8;` *(Java 14+ 화살표 switch 표현식)* 또는 `case` 라벨을 줄별로 정렬해 폴스루(fall-through) 의도를 명확히 표현 |

### B. 트리 구현 · 진법 변환 트레이드오프 (공통 피드백 `1-1 ~ 1-3` & 공지)

| 번호 | 항목 | 핵심 교훈 |
|---|---|---|
| **1-1** | **보다 객체지향적인 순회 구현** | `preorder()` 안에서 `System.out.print()`를 직접 호출하기보다 **문자열을 반환(`toPreorderString()`)**하도록 설계하면 재사용성이 높아진다. 또한 배열 기반 트리에서는 순회뿐 아니라 **초기 배열 채우기에서도** `index * 2` 대신 `getLeftChild(index)` / `getRightChild(index)`를 일관되게 사용해야 한다. |
| **1-2** | **진법 변환 배열의 메모리 · 속도 효율** | `toBase36()` 메소드 안에서 지역 변수로 `char[] digit = {...}`을 선언하면 호출할 때마다 배열을 매번 새로 할당해 비효율적이다. **`private static final char[] DIGITS`**로 상수 선언하고, 입력 범위 예외 처리를 추가해야 한다. *(참고: `Integer.toString(v, 36)` 사용 시 감점)* |
| **1-3** | **36진수 저장 방식의 트레이드오프** | `String[]`으로 미리 변환해 저장하면 출력은 빠르지만 메모리 낭비와 문자열 비교 부하가 크다. 실제 범용 응용에서는 **`int[]` 정수로 저장하고 출력 시 36진수로 변환**하는 방식이 메모리 효율과 비교 성능 면에서 더 보편적으로 우수하다. |
| **공지 `[0506]`** | **후위 표기 저장 구조** | 과제 3에서 무리하게 `Queue`로 저장하던 후위 표기식은 과제 4에서 `MyArrayList<Token>`(또는 `Token[]`)으로 저장하고, `Queue`는 `level order` 순회에 본래 용도대로 사용한다. |

---

## 2. 제출 현황 및 `comment.txt` 솔직한 회고

원본 제출 내역([`comment.txt`](comment.txt)) 기준 제출 상태와 한계점을 사실대로 정리한다.

| 문항 | 제출 상태 | 원본 제출의 잘한 점 | 원본 제출의 한계 및 개선 필요 사항 |
|---|---|---|
| **1. CompleteBinaryTree** | ✅ 제출 | `int[]` 배열 기반 구현(Node 클래스 미사용), `getLeftChild()`/`getRightChild()` 일관 사용, `static final String CHARS` 사용, 크기 4 `CircularQueue` 직접 구현 | ❌ `Main`에서 `fillValues(1)`, `preorder(1)` 등 루트 인덱스 노출(`0-1`) · ❌ 순회 메소드 내부 `System.out.print` 직접 출력(`1-1`) · ❌ 불필요한 필드 `initCounter` 보유 · ❌ `+---+` 수직 트리 출력 미구현(10점 배점) · ❌ 36진수 범위 예외 처리 누락 |
| **2. TreeCalculator** | ✅ 제출 | `Token` 클래스 도입, `MyArrayList`로 후위 표기 저장(공지 `[0506]` 반영), `>>>` 시프트 포함 모든 연산자 동작 | ❌ 제네릭을 포기하고 `Object[]`로 회귀(안전하지 않은 캐스팅 남발) · ❌ `Main`에 `try-catch` 및 괄호 짝/0 나눗셈/잘못된 토큰 검증 전무(`0-2`) · ❌ `ISP(op) == 1`로 우결합/단항을 혼용(`0-3`) · ❌ `levelOrder`에서 `CircularQueue` 대신 `MyArrayList + head++` 사용(메모리 누수) · ❌ `+---+` 트리 출력 및 공백 없는 수식 처리 미구현 |
| **3. BST** | ❌ 미제출 *(빈 폴더)* | — | 시간 부족으로 미제출 → 리팩터링 버전에서 **`BinaryTree<E>` 상속 기반 모범 구현**을 완성하여 `2.TreeCalculator`와 동일한 `toTreeString()` 트리 출력 재사용 달성 |

---

## 3. 프로그래밍 과제 3문항 — 상세 리뷰 & 리팩터링 (`refactored/`)

### 문제 1) 완전 이진 트리 배열 구현 (`1.CompleteBinaryTree`)

- **원본 코드**: [`20210474/1.CompleteBinaryTree/`](20210474/1.CompleteBinaryTree) (`Main.java`, `CompleteBinaryTree.java`, `CircularQueue.java`, `Base36Converter.java`)
- **리팩터링 코드**:
  - [`refactored/1.CompleteBinaryTree/Base36Converter.java`](refactored/1.CompleteBinaryTree/Base36Converter.java)
  - [`refactored/1.CompleteBinaryTree/CircularQueue.java`](refactored/1.CompleteBinaryTree/CircularQueue.java)
  - [`refactored/1.CompleteBinaryTree/CompleteBinaryTree.java`](refactored/1.CompleteBinaryTree/CompleteBinaryTree.java)
  - [`refactored/1.CompleteBinaryTree/Main.java`](refactored/1.CompleteBinaryTree/Main.java)
- **핵심 개선 사항**:
  1. **사용자 친화적 API (`0-1`, `1-1`)**: 생성자에서 자동 초기화(`fillPreorder(ROOT_INDEX, 1)`)하고, `toPreorderString()` · `toInorderString()` · `toPostorderString()` · `toLevelOrderString()` · `toTreeString()`을 매개변수 없는 공개 메소드로 제공해 `StringBuilder`로 문자열을 반환하도록 개선하였다.
  2. **임시 멤버 변수 제거**: 원본의 `private int initCounter = 1;` 필드를 제거하고 재귀 함수의 매개변수·반환값으로 순번을 전달하도록 변경해 불필요한 인스턴스 상태를 없앴다.
  3. **36진수 변환 고도화 (`1-2`, `1-3`)**: `private static final char[] DIGITS`를 사용해 0~1295 범위 검증 후 $O(1)$으로 2자리 36진수(`00`~`ZZ`)를 생성하며, 임의 진법(2~36)을 지원하는 `toBaseN(int value, int base)`도 함께 구현하였다. 트리는 메모리·비교 효율이 좋은 `int[]`를 유지한다.
  4. **노드 클래스 없는 순수 배열 수직 트리 출력**: `int[] widths` 배열을 postorder로 채워 각 서브트리 너비를 계산한 뒤 `+-----+` 박스형 트리를 출력한다(누락 자식은 `$` 표시).
  5. **제네릭 `CircularQueue<E>` + 예외 처리 (`0-2`)**: 초기 크기 4의 제네릭 원형 큐로 `level order`를 수행하고, 잘못된 입력(문자열, 범위 밖 정수)을 `catch`하여 재입력받는다.

#### 실행 결과 예시 (`numNodes = 14`)
```text
01
+---------------+
02              09
+-------+       +-------+
03      06      0A      0D
+---+   +---+   +---+   +---+
04  05  07  08  0B  0C  0E  $
preorder   : 01 02 03 04 05 06 07 08 09 0A 0B 0C 0D 0E
inorder    : 04 03 05 02 07 06 08 01 0B 0A 0C 09 0E 0D
postorder  : 04 05 03 07 08 06 02 0B 0C 0A 0E 0D 09 01
level order: 01 02 09 03 06 0A 0D 04 05 07 08 0B 0C 0E
```

---

### 문제 2) 수식 트리 계산기 (`2.TreeCalculator`)

- **원본 코드**: [`20210474/2.TreeCalculator/`](20210474/2.TreeCalculator) (`Main.java`, `MyArrayList.java`, `MyStack.java`, `Node.java`, `PostfixConverter.java`, `Token.java`, `TreeCalculator.java`, `TreeTraversal.java`)
- **리팩터링 코드**:
  - 제네릭 자료구조: [`MyArrayList.java`](refactored/2.TreeCalculator/MyArrayList.java), [`MyStack.java`](refactored/2.TreeCalculator/MyStack.java), [`CircularQueue.java`](refactored/2.TreeCalculator/CircularQueue.java)
  - 공통 트리 베이스 & 상속: [`TreeNode.java`](refactored/2.TreeCalculator/TreeNode.java), [`BinaryTree.java`](refactored/2.TreeCalculator/BinaryTree.java), [`ExpressionTree.java`](refactored/2.TreeCalculator/ExpressionTree.java)
  - 수식 파싱 & 진입점: [`Token.java`](refactored/2.TreeCalculator/Token.java), [`ExprNodeData.java`](refactored/2.TreeCalculator/ExprNodeData.java), [`PostfixConverter.java`](refactored/2.TreeCalculator/PostfixConverter.java), [`Main.java`](refactored/2.TreeCalculator/Main.java)
- **핵심 개선 사항**:
  1. **올바른 제네릭(`<E>`) 복원**: `MyArrayList<E>`, `MyStack<E>`, `CircularQueue<E>`, `TreeNode<E>`, `BinaryTree<E>`를 모두 타입 안전한 제네릭으로 구현하여 외부 코드에서 불안전한 `(Token)`, `(Node)` 강제 형변환을 완전히 제거하였다.
  2. **역할에 맞는 메소드 분리 & 화살표 `switch` (`0-3`, `0-4`)**: `Token` 클래스에 `isUnaryOperator()`와 `isLeftAssociative()`를 명확히 분리해 두어, 후위 변환에서는 결합법칙(`isLeftAssociative()`)만 보고, 트리 구성에서는 단항 여부(`isUnaryOperator()`)만 확인한다. `switch`는 Java 14+ 화살표 표현식(`case "m", "~" -> ...`)으로 작성하였다.
  3. **공백 없는 수식 처리(추가 점수) & 철저한 예외 처리 (`0-2`)**: `PostfixConverter.tokenize()`가 `10*(5-{8>>>2}^4)-~~-~59`처럼 공백이 없는 수식도 정확히 토큰화하며, 괄호 짝 불일치(`( 1 + 2 }`), 피연산자 누락, 유효하지 않은 문자, `0`으로 나누기 등을 모두 예외로 탐지하고 `Main`에서 `catch`해 정상 복구한다.
  4. **상속 기반 수직 트리 출력 (`toTreeString()`)**: `ExpressionTree`가 `BinaryTree<ExprNodeData>`를 상속해 `formatTreeLabel()`만 재정의(`op(val)` 형식)함으로써 4종 순회와 변수 폭 트리 출력을 한 번에 재사용한다.

#### 실행 결과 예시 (`10 * ( 5 - { 8 >>> 2 } ^ 4 ) - ~ ~ - ~ 59` 및 공백 제거 동일 수식)
```text
postorder   : 10 5 8 2 >>> - 4 ^ * 59 ~ m ~ ~ -
preorder    : - * 10 ^ - 5 >>> 8 2 4 ~ ~ m ~ 59
inorder     : 10 * 5 - 8 >>> 2 ^ 4 - 59 ~ m ~ ~
level order : - * ~ 10 ^ ~ - 4 m 5 >>> ~ 8 2 59
result      : 10

-(10)
+-----------------+
*(70)             ~(60)
+---+             +-------------+
10  ^(7)          ~(-61)        $
    +----------+  +----------+
    -(3)       4  m(60)      $
    +--+          +-------+
    5  >>>(2)     ~(-60)  $
       +--+       +---+
       8  2       59  $
```

> 💡 **교안 오타 참고**: `과제04.pdf` 4쪽 출력 예시의 `postorder` 텍스트 줄에 `<<<`라고 적힌 부분은 오타이며, 같은 페이지의 `preorder`와 트리 그림에 표시된 **`>>>`**가 올바른 연산자이다.

---

### 문제 3) 문자열 이진 검색 트리 (`3.BST`) — 미제출 문항 모범 구현

- **원본 상태**: [`20210474/3.BST/`](20210474/3.BST) *(미제출 — 빈 폴더)*
- **리팩터링 모범 구현**:
  - 공통 트리 베이스(과제 2와 동일): [`CircularQueue.java`](refactored/3.BST/CircularQueue.java), [`TreeNode.java`](refactored/3.BST/TreeNode.java), [`BinaryTree.java`](refactored/3.BST/BinaryTree.java)
  - BST 구현 & 진입점: [`BinarySearchTree.java`](refactored/3.BST/BinarySearchTree.java), [`Main.java`](refactored/3.BST/Main.java)
- **핵심 설계 포인트**:
  1. **제네릭 + 상속 도전과제 달성**: `BinarySearchTree<E extends Comparable<E>> extends BinaryTree<E>`로 설계하여, 과제 2(`ExpressionTree`)와 **완전히 동일한 `BinaryTree<E>`의 순회 및 `toTreeString()` 메소드**를 코드 중복 없이 그대로 상속·재사용한다.
  2. **Java `String.compareTo()` 적용**: `"X"`에 대해 `"A"`(ASCII 65)는 왼쪽, `"a"`(ASCII 97)는 오른쪽에 삽입되며 입력 개수 제한 없이 공백으로 구분된 모든 문자열을 삽입한다.
  3. **다양한 길이 문자열 자동 정렬**: `Horowitz Anderson-Freed Tamassia Goodrich Sahni`처럼 길이가 제각각인 문자열도 `TreeNode.displayWidth`를 postorder로 사전 계산해 겹침 없이 정렬 출력한다.
  4. **단일 자식 누락 표시**: `과제04.pdf` 5쪽 본문에는 `'x'`로 적혀 있으나, 같은 슬라이드의 실행 예시 박스(5쪽, 6쪽) 및 4차시 수업 설명에 따라 **`$`**로 통일 표기하였다.

#### 실행 결과 예시
```text
문자열 입력 (종료: quit): Ho Ta An Go Sa
preorder : Ho An Go Ta Sa
inorder  : An Go Ho Sa Ta
Ho
+------+
An     Ta
+--+   +---+
$  Go  Sa  $

문자열 입력 (종료: quit): Ta Ho Go
preorder : Ta Ho Go
inorder  : Go Ho Ta
Ta
+------+
Ho     $
+---+
Go  $

문자열 입력 (종료: quit): Horowitz Anderson-Freed Tamassia Goodrich Sahni
preorder : Horowitz Anderson-Freed Goodrich Tamassia Sahni
inorder  : Anderson-Freed Goodrich Horowitz Sahni Tamassia
Horowitz
+---------------+
Anderson-Freed  Tamassia
+--+            +------+
$  Goodrich     Sahni  $
```

---

## 4. 컴파일 및 실행 방법

각 리팩터링 폴더는 `package` 선언 없이 독립적으로 컴파일·실행할 수 있도록 구성되어 있다(표준 자료구조 클래스 `java.util.*` 미사용, `Scanner` 제외).

```powershell
# 1. CompleteBinaryTree
javac -encoding UTF-8 refactored/1.CompleteBinaryTree/*.java
java -cp refactored/1.CompleteBinaryTree Main

# 2. TreeCalculator
javac -encoding UTF-8 refactored/2.TreeCalculator/*.java
java -cp refactored/2.TreeCalculator Main

# 3. BST
javac -encoding UTF-8 refactored/3.BST/*.java
java -cp refactored/3.BST Main
```

---

[🏠 자료구조](../../README.md) · [📖 7주차 학습 가이드](../../week07-balanced-search-tree/README.md) · **📮 과제 4**
