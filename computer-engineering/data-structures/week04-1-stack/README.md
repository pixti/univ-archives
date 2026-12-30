# Week 04-1: 스택(Stack)과 응용

[🏠 자료구조](../README.md) · **4-1주차 학습 가이드** · [4-1](4-1-stack-basics.md) · [4-2](4-2-inheritance-vs-composition.md) · [4-3](4-3-expression-notation.md) · [4-4](4-4-maze-problem.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)

[◀ 3주차: 연결 리스트](../week03-linked-list/README.md) · 다음: [4-1. 스택의 개념 · 배열 스택 · 연결 스택 ▶](4-1-stack-basics.md) · [4-2주차: 큐와 데크 ⏭](../week04-2-queue/README.md)

자료구조(GA1004) 4주차 전반부(6장 스택) 정리이다. 교안(`week4-1-스택.pdf`), 실습자료(`week4-1-스택실습자료.pdf`), 4강 출석퀴즈, 4-1~4-4차시 수업 녹음 내용을 빠짐없이 반영하고, 교안의 모든 시각 자료를 SVG로 재현하였다.

## 표시

| 표시 | 의미 |
|---|---|
| ⚠ **주의** | 자주 틀리는 부분, 과제 감점 요소, 교안 오타 |
| ★ | 시험 출제 예상, 과제 평가 핵심 기준 |
| 💡 **참고** | 이해를 돕는 수업 보충 설명과 실전 비유 |
| ❌ / ✅ | 잘못된 설계 · 코드 / 개선된 설계 · 코드 |

## 📚 강의 노트

| 차시 | 노트 | 핵심 내용 | 주요 시각 자료 |
|---|---|---|---|
| 4-1 | [스택의 개념 · 배열 스택 · 연결 스택](4-1-stack-basics.md) | LIFO 원리, 일상 · 전산 활용(Undo · 백스페이스 · 호출 체인), Stack ADT(검색 미지원), `ArrayStack`(`topIndex = -1` vs `0`, `popAll()`과 GC 메모리 누수), `LinkedStack`(`topNode = Head` $O(1)$), 수행시간(상각 $O(1)$) | 스택 LIFO · 배열 스택 · 연결 스택 구조 |
| 4-2 | [상속(IS-A) vs 포함(HAS-A) · 괄호 검사 · 시스템 스택](4-2-inheritance-vs-composition.md) | `IS-A` 상속(`InheritedStack`) vs `HAS-A` 포함(`ListStack`, 위임 · 캡슐화), 메소드 탐색 순서, 인덱스 접근의 위험성, 컴파일러 괄호 짝 맞추기(3대 오류), JVM 시스템 스택(스택 프레임 · 복귀 주소), 가상 메모리 4계층(Code/Data/Stack/Heap) | 상속 vs 포함 클래스 구조, 괄호 검사 · 시스템 스택 · 가상 메모리 |
| 4-3 | [수식 표기법 · 후위 변환(ISP/ICP) · 스택 계산기 · 실습/퀴즈 풀이](4-3-expression-notation.md) | 중위 · 후위 · 전위 표기법(★ 피연산자 순서 불변), 후위 수식 계산(`operand2`, `operand1` 순서), 다중 자릿수 파싱(`10*tmp + ch-'0'`), 자바 연산자 우선순위·결합법칙, ★ ISP/ICP 우선순위 표와 일반화 공식, **실습자료 7문항 + 출석퀴즈 2문항 완전 풀이** | 중위→후위 변환 스택 추적, 후위 수식 계산 추적 |
| 4-4 | [미로 문제(Maze Problem)와 스택 백트래킹](4-4-maze-problem.md) | 2차원 배열 미로 표현, ★ 테두리 패딩(`maze[m+2][p+2]`), 8방향 이동 오프셋 테이블(`move[q]`), 방문 표시(`mark`), 스택 백트래킹 `(row, col, nextDir)` 단계별 추적, 시간 · 공간 복잡도 $O(m \times p)$ | 8방향 이동 테이블 · 테두리 패딩 · 백트래킹 추적 |

## 📂 수업 실습 코드

- 배열 기반 스택: [Stack.java](ArrayStack/Stack.java) · [ArrayStack.java](ArrayStack/ArrayStack.java)
- 연결 리스트 기반 스택: [Node.java](LinkedStack/Node.java) · [LinkedStack.java](LinkedStack/LinkedStack.java)
- 상속 vs 포함 스택: [Inheritance/ListStack.java](Inheritance/ListStack.java) · [Composition/ListStack.java](Composition/ListStack.java)
- 중위 → 후위 변환기: [ManualParser.java](PostfixConverter/ManualParser.java) · [PostfixConverter.java](PostfixConverter/PostfixConverter.java)

## 📮 연계 과제

- [과제 3: Deque & StackCalculator (이중연결리스트 데크 + 공백 무관 단항/비트 스택 계산기 + 공통 피드백 반영 리팩터링)](../assignments/hw3-stack-queue/README.md)

---

[🏠 자료구조](../README.md) · **4-1주차 학습 가이드** · [4-1](4-1-stack-basics.md) · [4-2](4-2-inheritance-vs-composition.md) · [4-3](4-3-expression-notation.md) · [4-4](4-4-maze-problem.md) · [📮 과제 3](../assignments/hw3-stack-queue/README.md)
