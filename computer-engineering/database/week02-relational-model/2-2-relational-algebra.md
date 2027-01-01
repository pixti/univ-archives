# 2-2. 관계대수(Relational Algebra)와 DBMS 질의 처리

[🏠 데이터베이스](../README.md) · [◀ 2-1. 관계 데이터 모델과 무결성](2-1-relational-model-and-integrity.md) · [2주차 목차](README.md) · [3주차: SQL 기초와 조인 ▶](../week03-sql-basics-join/README.md)

---

> **핵심 요약**: 관계대수는 릴레이션을 입력받아 연산한 뒤 **다시 릴레이션을 반환(폐쇄 성질)** 하는 절차적 형식 언어다. 상용 DBMS가 직접 사용자가 입력하는 언어로 제공하지는 않지만, **SQL 작성 논리의 1:1 뼈대**이자 DBMS 내부 **질의 최적화기(Optimizer)가 실행 계획을 세우는 핵심 도구**다.

---

## 1. 관계연산과 관계대수의 기초

### 1.1 관계대수 vs 관계해석 ★
관계형 데이터 모델에서 릴레이션을 조작하는 **관계 연산(Relation Operation)** 은 표현 방식에 따라 두 가지로 나뉜다.

| 구분 | 관계 대수 (Relational Algebra) ★ | 관계 해석 (Relational Calculus) |
|---|---|---|
| **표현 방식** | **절차적 (Procedural)** | **비절차적 / 선언적 (Nonprocedural / Declarative)** |
| **핵심 관점** | **어떻게(HOW)** 원하는 데이터를 찾을지 실행 순서를 순차적으로 명세 | **무엇을(WHAT)** 원하는지 최종 결과의 조건만 선언 |
| **표현력 · 기능** | 두 언어의 기능과 표현력은 수학적으로 **완전히 동등**하다. | 두 언어의 기능과 표현력은 수학적으로 **완전히 동등**하다. |
| **SQL과의 관계** | DBMS 내부 **질의 처리 및 최적화(실행 계획)** 의 이론적 기반 | **SQL 문장 작성 방식**(선언적 질의)에 직접적 영향 |

### 1.2 관계의 수학적 의미 (카티션 곱의 부분집합)

![관계의 수학적 의미와 관계대수식](images/2-2-cartesian-subset-and-algebra.svg)

수학에서 **릴레이션 $R$** 은 $n$개의 집합(도메인) $D_1, D_2, \dots, D_n$의 **카티션 프로덕트(곱집합) $D_1 \times D_2 \times \dots \times D_n$의 부분집합**으로 정의된다.

- **수학 예시**: $A = \{2, 4\}$, $B = \{1, 3, 5\}$일 때
  $$A \times B = \{(2,1), (2,3), (2,5), (4,1), (4,3), (4,5)\}$$
  이 곱집합의 임의의 부분집합 $R_1 = \{(2,1), (4,1)\}$, $R_2 = \{(2,1), (2,3), (2,5)\}$ 등이 모두 릴레이션이며, 릴레이션 역시 집합이므로 $R_1 \cup R_2$, $R_1 \cap R_2$ 같은 집합 연산이 가능하다.
- **데이터베이스 예시 (`수강` 릴레이션, 교안 그림 2-16)**:
  - $\text{학번} = \{2, 4\}$, $\text{과목} = \{\text{데이터베이스}, \text{자료구조}, \text{프로그래밍}\}$일 때 곱집합 $\text{학번} \times \text{과목}$은 학생이 수강할 수 있는 모든 경우 6개다.
  - 실제 수강 내역 `수강` $= \{(2, \text{데이터베이스}), (2, \text{자료구조}), (4, \text{프로그래밍})\}$은 곱집합의 부분집합으로서 하나의 릴레이션 인스턴스가 된다.
- **형식 정의**: $R = \text{릴레이션 스키마 } R(A_1, \dots, A_n) + \text{릴레이션 인스턴스 } \{ \langle v_1, \dots, v_n \rangle \mid v_i \in D_i \}$.

### 1.3 관계대수 연산자 전체 분류 (교안 표 2-5)
관계대수식(Relational Algebra Expression)은 산술식(`3 + 4 = 7`)처럼 **피연산자(릴레이션)** 와 **연산자**로 구성되며, **연산 결과 역시 항상 릴레이션**으로 반환된다(폐쇄 성질 → 릴레이션의 모든 특성 준수 및 연산 중첩 가능!).

- **단항 연산자 형식**: $\text{연산자}_{\langle\text{조건}\rangle}(R)$
- **이항 연산자 형식**: $R_1 \ \text{연산자}_{\langle\text{조건}\rangle} \ R_2$

| 구분 | 연산자 타입 | 대상 | 연산자 이름 | 기호 | 핵심 설명 |
|---|---|---|---|---|---|
| **순수 관계 연산** | 기본 | 단항 | **셀렉션 (Selection)** | $\sigma$ | 조건에 만족하는 튜플(행)을 선택 |
| | 기본 | 단항 | **프로젝션 (Projection)** | $\Pi$ | 지정한 속성(열)을 선택 (중복 튜플 제거) |
| | 추가 | 단항 | **개명 (Rename)** | $\rho$ | 릴레이션이나 속성의 이름을 변경 |
| | 유도 | 이항 | **디비전 (Division)** | $\div$ | 분모 릴레이션의 모든 튜플과 연관된 분자 튜플 추출 |
| **일반 집합 연산** | 기본 | 이항 | **합집합 (Union)** | $\cup$ | 두 릴레이션의 합집합 (중복 제거) |
| | 기본 | 이항 | **차집합 (Difference)** | $-$ | 첫 번째 릴레이션에만 속하는 튜플 |
| | 유도 | 이항 | **교집합 (Intersection)** | $\cap$ | 두 릴레이션의 공통 튜플 ($A \cap B = A - (A - B)$) |
| | 기본 | 이항 | **카티션 프로덕트** | $\times$ | 두 릴레이션 투플의 모든 조합(곱) |
| **조인 연산 (유도/확장)** | 유도 | 이항 | **세타 조인 (Theta)** | $\bowtie_\theta$ | 비교 조건($=, \ne, <, \le, >, \ge$)을 만족하는 투플 결합 |
| | 유도 | 이항 | **동등 조인 (Equi)** | $\bowtie_=$ | 세타 조인 중 $=$ 조건을 사용한 조인 |
| | 유도 | 이항 | **자연 조인 (Natural)** | $\bowtie_N$ | 동등 조인에서 중복된 조인 속성을 제거 |
| | 확장 | 이항 | **세미 조인 (Semi)** | $\ltimes$ / $\rtimes$ | 자연 조인 후 닫힌 쪽 릴레이션의 속성만 반환 |
| | 확장 | 이항 | **외부 조인 (Outer)** | $\text{⟕}$ / $\text{⟖}$ / $\text{⟗}$ | 대응 튜플이 없어도 왼쪽/오른쪽/양쪽을 `NULL`로 채워 보존 |

> 💡 **참고 (기본 연산 5종 vs 유도 연산)**: 관계대수의 **기본(Primitive) 연산**은 $\sigma, \Pi, \cup, -, \times$ 다섯 가지뿐이며, 나머지 $\cap, \bowtie, \div$ 등은 이 5가지 기본 연산의 조합으로 표현할 수 있는 **유도(Derived) 연산**이다.

---

## 2. 일반 집합 연산 (Set Operations): $\cup, \cap, -, \times$

수학의 집합론 연산자를 릴레이션에 그대로 적용한 이항 연산이다.

![관계연산 분류와 일반 집합 연산 4종](images/2-2-ra-overview-and-set-ops.svg)

### 2.1 합병 가능 (Union-Compatible) 조건 ★
**합집합($\cup$), 교집합($\cap$), 차집합($-$)** 세 연산은 반드시 두 릴레이션 $A, B$가 **합병 가능(결합 가능)** 해야 수행할 수 있다. (⚠ 카티션 프로덕트 $\times$에는 필요 없음!)

1. 두 릴레이션의 **차수(속성의 개수)** 가 같아야 한다.
2. 두 릴레이션에서 대응하는 위치의 속성 **도메인(자료형)** 이 같아야 한다. *(단, **속성 이름은 달라도 무방**하다!)*

### 2.2 일반 집합 연산 4종의 성질 및 크기 변화 총정리 ★
기준 릴레이션: `학생1` (차수 4, 카디널리티 3: `s001 김연아`, `s002 홍길동`, `s003 이승엽`), `학생2` (차수 4, 카디널리티 3: `s001 김연아`, `s002 홍길동`, `s004 이영애`), `과목1` (차수 3, 카디널리티 2: `c001 정보보호`, `c002 데이터베이스`).

| 연산 | 기호 | 결과 (`학생1`, `학생2` / `과목1`) | 결과 차수 (Degree) | 결과 카디널리티 (Cardinality) | 교환 법칙 | 결합 법칙 |
|---|---|---|---|---|---|---|
| **합집합** | $A \cup B$ | `s001, s002, s003, s004` (4행, 중복 제거) | $\text{deg}(A) = \text{deg}(B)$ | $\le \lvert A \rvert + \lvert B \rvert$ | ✅ 성립 | ✅ 성립 |
| **교집합** | $A \cap B$ | `s001, s002` (2행) | $\text{deg}(A) = \text{deg}(B)$ | $\le \min(\lvert A \rvert, \lvert B \rvert)$ | ✅ 성립 | ✅ 성립 |
| **차집합** | $A - B$ | `s003 이승엽` (1행) | $\text{deg}(A) = \text{deg}(B)$ | $\le \lvert A \rvert$ | **❌ 불성립** | **❌ 불성립** |
| **카티션 곱** | $A \times B$ | `학생1 × 과목1` (6행, 7열) | **$\text{deg}(A) + \text{deg}(B)$** | **$\lvert A \rvert \times \lvert B \rvert$** | ✅ 성립 | ✅ 성립 |

> ⚠ **주의 (교안 2장-2 슬라이드 20 차집합 함정 체크!)**: 교안 슬라이드 20의 교재 삽화에는 `학생1 - 학생2` 아래에 실수로 교집합 결과(`s001 김연아`, `s002 홍길동`)가 그려져 있고 교수님이 옆에 빨간 글씨로 **`결과 ???`** 라고 표시해 두셨다. 정확한 차집합 `학생1 - 학생2`는 `학생1`에는 속하지만 `학생2`에는 속하지 않는 **`<s003, 이승엽, 3, 남>` (1행)** 이며, 반대로 `학생2 - 학생1`은 **`<s004, 이영애, 2, 여>` (1행)** 이므로 교환 법칙($A - B \ne B - A$)이 성립하지 않는다!

---

## 3. 순수 관계 연산 (단항): 셀렉션($\sigma$)과 프로젝션($\Pi$)

![셀렉션과 프로젝션 시각 비교](images/2-2-selection-projection.svg)

### 3.1 셀렉션 (Selection, $\sigma$)
- **형식**: $\sigma_{\langle\text{조건}\rangle}(R)$ *(시그마 Sigma)*
- **의미**: 릴레이션 $R$에서 조건식을 만족하는 튜플(행)만 추출하는 단항 연산 → **$R$의 수평적 부분집합 (Horizontal Subset)**.
- **차수/카디널리티**: 차수는 변하지 않고, 카디널리티는 원래보다 작거나 같다.
- **조건식 연산자**:
  - 비교 연산자: `>`, `>=`, `<`, `<=`, `=`, `<>` (같지 않음)
  - 논리 연산자 (복합 조건): $\land$ (`AND`), $\lor$ (`OR`), $\lnot$ (`NOT`)
- **교안 예제**:
  1. 도서 중 가격이 8,000원 이하인 도서 검색:
     $$\sigma_{\text{가격} \le 8000}(\text{도서})$$
     → 결과: `<1, 축구의 역사, 굿스포츠, 7000>`, `<5, 피겨 교본, 굿스포츠, 8000>`
  2. 가격이 8,000원 이하이고 도서번호가 3 이상인 도서:
     $$\sigma_{(\text{가격} \le 8000 \land \text{도서번호} \ge 3)}(\text{도서})$$
  3. 회원등급이 `'A'`이고 취미가 `'등산'`인 회원:
     $$\sigma_{\text{회원등급}='A' \land \text{취미}='\text{등산}'}(\text{회원})$$
- **SQL 대응**: `SELECT * FROM 도서 WHERE 가격 <= 8000;`

### 3.2 프로젝션 (Projection, $\Pi$) ★
- **형식**: $\Pi_{\langle\text{속성리스트}\rangle}(R)$ *(파이 Pi)*
- **의미**: 릴레이션 $R$에서 지정한 속성(열)만 추출하는 단항 연산 → **$R$의 수직적 부분집합 (Vertical Subset)**.
- **★ 핵심 성질 — 중복 튜플 자동 제거**:
  - 관계대수 연산의 결과도 릴레이션(집합)이므로, 프로젝션 후 동일한 튜플이 생기면 **자동으로 중복을 제거**한다.
  - 예) 교안 슬라이드 29 `EMPLOYEE` 릴레이션(7명: `대리, 과장, 부장, 과장, 사원, 사원, 사장`)에 $\Pi_{\text{TITLE}}(\text{EMPLOYEE})$를 적용하면 중복된 `과장`과 `사원`이 제거되어 **5행**(`대리, 과장, 부장, 사원, 사장`)만 남는다.
- **⚠ 주의 (SQL `SELECT`와의 결정적 차이)**:
  - SQL의 기본 `SELECT title FROM employee;`는 성능상 이유로 **중복을 제거하지 않는다(Multiset/Bag 반환)**.
  - 관계대수의 $\Pi_{\text{TITLE}}(\text{EMPLOYEE})$와 정확히 일치시키려면 **`SELECT DISTINCT title FROM employee;`** 처럼 `DISTINCT` 키워드를 반드시 붙여야 한다!

### 3.3 프로젝션 · 셀렉션 · 집합 연산의 복합 예제 (교안 슬라이드 30~32)

![셀렉션 · 프로젝션 · 집합 연산의 결합](images/2-2-set-ops-employee-department.svg)

`EMPLOYEE(EMPNO, EMPNAME, TITLE, MANAGER, SALARY, DNO)`와 `DEPARTMENT(DEPTNO, DEPTNAME, FLOOR)`에 대해:

1. **합집합 활용** — *“김창섭이 속한 부서**이거나** 개발 부서의 부서번호를 검색하라.”*
   - $\text{RESULT1} \leftarrow \Pi_{\text{DNO}}(\sigma_{\text{EMPNAME}='\text{김창섭}'}(\text{EMPLOYEE})) = \{2\}$
   - $\text{RESULT2} \leftarrow \Pi_{\text{DEPTNO}}(\sigma_{\text{DEPTNAME}='\text{개발}'}(\text{DEPARTMENT})) = \{3\}$
   - $\text{RESULT3} \leftarrow \text{RESULT1} \cup \text{RESULT2} = \{2, 3\}$ *(속성명 `DNO`와 `DEPTNO`는 다르지만 도메인이 같으므로 합병 가능 ✅)*
2. **교집합 활용** — *“김창섭 또는 최종철이 속한 부서**이면서** 기획 부서의 부서번호를 검색하라.”*
   - $\text{RESULT1} \leftarrow \Pi_{\text{DNO}}(\sigma_{\text{EMPNAME}='\text{김창섭}' \lor \text{EMPNAME}='\text{최종철}'}(\text{EMPLOYEE})) = \{2, 3\}$
   - $\text{RESULT2} \leftarrow \Pi_{\text{DEPTNO}}(\sigma_{\text{DEPTNAME}='\text{기획}'}(\text{DEPARTMENT})) = \{2\}$
   - $\text{RESULT3} \leftarrow \text{RESULT1} \cap \text{RESULT2} = \{2\}$
3. **차집합 활용** — *“소속된 직원이 한 명도 없는 부서의 부서번호를 검색하라.”*
   - $\text{RESULT1} \leftarrow \Pi_{\text{DEPTNO}}(\text{DEPARTMENT}) = \{1, 2, 3, 4\}$ *(모든 부서번호)*
   - $\text{RESULT2} \leftarrow \Pi_{\text{DNO}}(\text{EMPLOYEE}) = \{1, 2, 3\}$ *(사원이 존재하는 부서번호)*
   - $\text{RESULT3} \leftarrow \text{RESULT1} - \text{RESULT2} = \{4\}$ *(총무부)*

---

## 4. 조인 (Join) 연산: 세타 · 동등 · 자연 · 세미 조인 ★

원하는 데이터가 둘 이상의 릴레이션에 흩어져 있을 때, **공통 속성(동일 도메인)** 을 기준으로 조건을 만족하는 튜플을 수평으로 결합하는 연산이다. 수학적으로는 카티션 프로덕트 후 셀렉션을 수행한 것과 같다.

$$R \bowtie_c S \;=\; \sigma_c(R \times S)$$

![조인 분류 벤다이어그램과 동등/자연/세미 조인](images/2-2-join-types-and-venn.svg)

### 4.1 기본 조인 3종 (세타 ⊃ 동등 ⊃ 자연)

![조인의 기본 동작: 회원 ⋈ 대출](images/2-2-join-member-loan.svg)

1. **세타 조인 (Theta Join, $R \bowtie_{(r \,\theta\, s)} S$)**:
   - 두 릴레이션의 속성 값을 비교 연산자 $\theta \in \{=, \ne, \le, \ge, <, >\}$ 중 하나로 비교하여 조건을 만족하는 튜플만 반환한다.
   - 교안 부등호 예시 (슬라이드 38): `학생1 ⋈(학생1.학번 < 수강1.학번) 수강1`
     - `s001 김연아`는 `수강1`의 `s003(c002, B)`, `s002(c001, F)`와 매칭(2행), `s002 홍길동`은 `s003(c002, B)`와 매칭(1행) → 총 3행 반환.
2. **동등 조인 (Equi Join, $R \bowtie_{(r = s)} S$)**:
   - 세타 조인 중 비교 연산자가 **`=`** 인 조인이다. 보통 단순히 "조인"이라 하면 동등 조인을 뜻한다.
   - 교안 질의 2-7: *“고객과 고객의 주문 사항을 모두 보이시오.”*
     $$\text{고객} \bowtie_{\text{고객.고객번호}=\text{주문.고객번호}} \text{주문}$$
   - 결과에는 **`고객.고객번호`와 `주문.고객번호` 두 속성이 모두 중복되어 나타난다** (차수 $= 4 + 5 = 9$).
3. **자연 조인 (Natural Join, $R \bowtie_{N(r, s)} S$)**:
   - 동등 조인 결과에서 **조인에 참여한 두 번째 중복 속성을 자동으로 제거**한 결과를 반환한다.
   - 교안 질의 2-8: *“고객과 고객의 주문 사항을 모두 보여주되 같은 속성은 한 번만 표시하시오.”*
     $$\text{고객} \bowtie_{N(\text{고객.고객번호}, \text{주문.고객번호})} \text{주문}$$
   - 결과에서 `주문.고객번호`가 제거되어 **차수 $= 4 + 5 - 1 = 8$** 이 되며, 튜플 개수는 동등 조인과 동일하다(6행).
   - 교안 슬라이드 34 예시(`회원 ⋈ 대출`): `회원(101 홍길동, 102 김철수, 103 박소영)`과 `대출(301/101 홍길동전, 302/101 토지, 303/103 부활)`을 자연 조인하면 `102 김철수`는 대출이 없어 탈락하고, `101`은 2건, `103`은 1건 매칭되어 총 3행이 반환된다.

### 4.2 세미 조인 (Semi Join): $\ltimes$ / $\rtimes$

![세타 조인과 왼쪽 외부 조인의 예](images/2-2-theta-and-left-outer-example.svg)

![세미 조인의 단계: 주문 내역이 있는 고객](images/2-2-semi-join-steps.svg)

- **정의**: 자연 조인을 수행한 뒤 **기호가 닫힌 쪽 릴레이션의 속성(튜플)만 반환**하는 확장 조인 연산이다. (자연 조인 후 한쪽 릴레이션의 속성으로 프로젝션한 것과 동치!)
  - **왼쪽 닫힘 세미 조인**: $R \ltimes_{(r, s)} S \;=\; \Pi_X(R \bowtie_{N(r, s)} S)$ *(여기서 $X$는 $R$의 속성 집합)*
  - **오른쪽 닫힘 세미 조인**: $R \rtimes_{(r, s)} S \;=\; \Pi_Y(R \bowtie_{N(r, s)} S)$ *(여기서 $Y$는 $S$의 속성 집합)*
- **교안 예제 (슬라이드 47~48)**: *“서점의 고객 중 주문 내역이 있는 고객의 고객 정보를 보이시오.”*
  $$\text{고객} \ltimes_{(\text{고객.고객번호}, \text{주문.고객번호})} \text{주문} \;\equiv\; \Pi_{\text{고객번호, 이름, 주소, 핸드폰}}\!\left(\text{고객} \bowtie_{N(\text{고객.고객번호}, \text{주문.고객번호})} \text{주문}\right)$$
  - `박지성(1)`은 주문이 2건이라 자연 조인 중간 결과에는 2행이 생기지만, **프로젝션 단계에서 중복 튜플이 제거**되므로 최종 결과에는 주문 이력이 있는 고객 `1 박지성`, `2 김연아`, `4 추신수`가 각 1행씩만 깔끔하게 반환된다!
- **SQL 대응**: `EXISTS` 또는 `IN` 서브쿼리와 1:1로 대응한다.
  ```sql
  SELECT * FROM 고객
  WHERE 고객번호 IN (SELECT 고객번호 FROM 주문);
  ```
- ⚠ **주의 (교안 슬라이드 48 오타 참고)**: 원본 슬라이드 48 수식 상자에 `주문.주문번호`라고 오타가 있으나, 실제 조인 속성은 **`주문.고객번호`** 가 맞다.

---

## 5. 외부 조인 (Outer Join): $\text{⟕, ⟗, ⟖}$ ★

### 5.1 왜 외부 조인이 필요한가?
일반 조인(동등 조인 · 자연 조인 = 내부 조인)에서는 **상대 릴레이션에 대응되는 튜플이 없거나 조인 속성 값이 `NULL`인 튜플이 결과에서 모두 누락**된다.
- 예 1 (마당서점): 고객 `3 장미란`은 주문 내역이 없고, 주문 `6 (고객번호=5)`은 고객 테이블에 없어 자연 조인 결과에서 둘 다 빠진다.
- 예 2 (교안 슬라이드 42): `사원 ⋈N(부서, 부서번호) 부서`에서 아직 부서 배치가 되지 않은 신입사원 `<105, 홍길동, NULL, ...>`은 조인 결과에서 누락된다.

**외부 조인(Outer Join)** 은 대응되지 못한 튜플도 탈락시키지 않고 결과에 포함시키며, 대응되는 상대 측 속성 값은 **`NULL`** 로 채운다.

![외부 조인 3종 완전 비교](images/2-2-outer-join-comparison.svg)

### 5.2 외부 조인 3종 비교 (교안 슬라이드 43~45)
| 구분 | 기호 | 보존 대상 | 마당서점 `고객`·`주문` 결과 핵심 | SQL 구문 |
|---|---|---|---|---|
| **왼쪽 외부 조인** (Left) | $R \text{⟕}_{(r, s)} S$ | 왼쪽 릴레이션 $R$의 모든 튜플 | 주문이 없는 **`3 장미란`** 이 `(NULL, NULL)`과 함께 포함 (7행) | `FROM 고객 LEFT OUTER JOIN 주문 ON ...` |
| **오른쪽 외부 조인** (Right) | $R \text{⟖}_{(r, s)} S$ | 오른쪽 릴레이션 $S$의 모든 튜플 | 고객 표에 없는 **`주문6 (고객5)`** 이 `이름=NULL`과 함께 포함 (7행) | `FROM 고객 RIGHT OUTER JOIN 주문 ON ...` |
| **완전 외부 조인** (Full) | $R \text{⟗}_{(r, s)} S$ | 양쪽 릴레이션 $R, S$의 모든 튜플 | **`3 장미란`** 과 **`주문6 (고객5)`** 모두 포함 (8행) | `FULL OUTER JOIN` *(MySQL은 `LEFT` `UNION` `RIGHT`)* |

- **교안 기초 예제 (그림 2-26)**: $R_1(A, B) = \{(\text{aa},1), (\text{cc},2), (\text{cc},3)\}$, $R_2(B, C) = \{(1,\text{dd}), (3,\text{ee}), (4,\text{ff})\}$일 때
  - $R_1 \text{⟕}_{(R_1.B, R_2.B)} R_2 = \{(\text{aa}, 1, \text{dd}),\ (\text{cc}, 2, \mathbf{NULL}),\ (\text{cc}, 3, \text{ee})\}$.

---

## 6. 디비전 (Division, $\div$)과 관계대수 ↔ SQL 1:1 대응 ★

### 6.1 디비전 연산의 정의와 직관
**디비전 ($R \div S$)** 은 *“$S$에 포함된 **모든** 값을 빠짐없이 가지고 있는 $R$의 튜플을 찾는 연산”* 이다.

$$R(X, Y) \div S(Y) \;=\; \{\, t \mid t \in \Pi_X(R) \;\land\; \forall s \in S,\; (t \cdot s) \in R \,\}$$

- **전제 조건**: 릴레이션 $R$이 릴레이션 $S$의 **모든 속성($Y$)** 을 포함하고 있어야 한다 ($S$의 속성 집합 $\subset R$의 속성 집합).
- **나눗셈 직관 (교안 슬라이드 50)**: 산술에서 $21 \div 3 = (7 \times 3) \div 3 = 7$인 것처럼, $(S_1, B_1) \div B_1 = S_1$과 같이 $S$의 모든 튜플과 카티션 곱으로 짝지어질 수 있는 최대의 $X$ 집합을 구한다.
- **기본 연산 유도식**:
  $$R(X, Y) \div S(Y) \;=\; \Pi_X(R) \;-\; \Pi_X\!\Big(\big(\Pi_X(R) \times S\big) - R\Big)$$
  *(전체 $X$ 후보 중에서, “$S$의 원소 중 하나라도 $R$에 빠진(불합격한) $X$”를 차집합으로 빼내는 원리!)*

![디비전 연산 원리와 관계대수-SQL 1:1 대응표](images/2-2-division-and-sql-mapping.svg)

### 6.2 교안 디비전 예제 3종 단계별 풀이

![디비전 연산의 예](images/2-2-division-examples.svg)

1. **예제 A (그림 2-29, `R(A, B)` ÷ `S1, S2, S3`)**:
   - `R`의 `A`별 보유 `B` 값: `s1:{b1,b2,b3,b4}`, `s2:{b1,b2,b4}`, `s3:{b1,b2}`, `s4:{b1,b2,b4}`.
   - `R ÷ S1({b1})` = `{s1, s2, s3, s4}` (`b1`을 가진 모든 `A`)
   - `R ÷ S2({b1, b3})` = `{s1}` (`b1`과 `b3`을 둘 다 가진 `A`)
   - `R ÷ S3({b1, b2, b4})` = `{s1, s2, s4}` (`s3`는 `b4`가 없어서 탈락)
2. **예제 B (슬라이드 51, `수강과목 ÷ 중요과목`)**:
   - *“중요 과목(`C312`, `C413`)을 모두 이수한 학생의 학번은?”*
   - 학번별 이수 과목 확인: `100(C413, E412)` ❌, `200(C123)` ❌, `300(C312, C324, C413)` ✅, `400(C312, C324, C413, E412)` ✅, `500(C312)` ❌ → 결과: **`{300, 400}`**.
3. **예제 C (슬라이드 52 퀴즈, `수강3 ÷ 과목2` & `수강3 ÷ 강의실1`)**:
   - `수강3(학생이름, 과목이름, 강의실)`의 주요 행:
     - 김연아: `(데이터베이스, 137)`, `(철학개론, 137)`, `(전공글쓰기, 120)`
     - 이영애: `(전공글쓰기, 120)`, `(모바일웹, 128)`, `(데이터베이스, 137)`
     - 이승엽: `(데이터베이스, 137)`, `(정보보호, 126)` / 홍길동: `(정보보호, 126)`
   - **`수강3 ÷ 과목2`** (`과목2` = `{(데이터베이스, 137), (전공글쓰기, 120)}`):
     - 두 `(과목이름, 강의실)` 쌍을 모두 가진 학생이름 → **`{김연아, 이영애}`**!
   - **`수강3 ÷ 강의실1`** (`강의실1` = `{137}`):
     - `강의실 = 137`과 짝지어진 `(학생이름, 과목이름)` 쌍 추출 → **`{(김연아, 데이터베이스), (이승엽, 데이터베이스), (김연아, 철학개론), (이영애, 데이터베이스)}`**!

### 6.3 관계대수 ↔ SQL 1:1 변환 가이드 ★
3~4주차 SQL 실습 시 관계대수 식을 아래 대응표로 번역하면 어떤 복잡한 질의도 체계적으로 작성할 수 있다.

```sql
-- [디비전(수강과목 ÷ 중요과목)의 SQL 변환 2가지 패턴]
-- 패턴 1: 이중 NOT EXISTS ("중요과목 중 이 학생이 안 들은 과목이 존재하지 않는다")
SELECT DISTINCT S1.학번
FROM 수강과목 S1
WHERE NOT EXISTS (
    SELECT * FROM 중요과목 I
    WHERE NOT EXISTS (
        SELECT * FROM 수강과목 S2
        WHERE S2.학번 = S1.학번 AND S2.과목번호 = I.과목번호
    )
);

-- 패턴 2: GROUP BY + HAVING COUNT (실무에서 훨씬 직관적!)
SELECT 학번
FROM 수강과목
WHERE 과목번호 IN (SELECT 과목번호 FROM 중요과목)
GROUP BY 학번
HAVING COUNT(DISTINCT 과목번호) = (SELECT COUNT(*) FROM 중요과목);
```

---

## 7. 관계대수 종합 활용과 DBMS 질의 처리 · 최적화 ★

### 7.1 마당서점 복합 관계대수 예제 (교안 슬라이드 53~58)

![관계대수의 복합 사용 (그림 2-30 ~ 2-33)](images/2-2-compound-examples.svg)

1. **단일 지점에서 8,000원 이하 도서의 도서이름과 출판사** (그림 2-30):
   $$\Pi_{\text{도서이름, 출판사}}\!\big(\sigma_{\text{가격} \le 8000}(\text{도서})\big)$$
   - ① 셀렉션 → `{<1, 축구의 역사, 굿스포츠, 7000>, <5, 피겨 교본, 굿스포츠, 8000>}`
   - ② 프로젝션 → `{<축구의 역사, 굿스포츠>, <피겨 교본, 굿스포츠>}`
2. **두 지점(`도서A`, `도서B`) 합병 후 8,000원 이하 도서의 도서이름과 출판사** (그림 2-31):
   $$\Pi_{\text{도서이름, 출판사}}\!\Big(\sigma_{\text{가격} \le 8000}(\text{도서A}) \;\cup\; \sigma_{\text{가격} \le 8000}(\text{도서B})\Big)$$
   - 각 지점에서 먼저 필터링 후 합집합(`축구의 역사` 중복 자동 제거!) → 프로젝션.
3. **박지성 고객의 주문 내역 중 주문번호, 이름, 판매가격 — 두 가지 풀이 비교** (그림 2-32 vs 2-33):
   - **방식 ① (카티션 프로덕트 사용)**:
     $$\Pi_{\text{주문.주문번호, 고객.이름, 주문.판매가격}}\!\Big(\sigma_{\text{고객.고객번호}=\text{주문.고객번호} \land \text{고객.이름}='\text{박지성}'}(\text{고객} \times \text{주문})\Big)$$
     - 중간에 $4 \times 7 = 28$행의 거대한 곱집합을 만든 뒤 조건으로 2행만 남김.
   - **방식 ② (조인 사용 — 동치이지만 더 효율적)**:
     $$\Pi_{\text{주문번호, 이름, 판매가격}}\!\Big(\sigma_{\text{이름}='\text{박지성}'}\!\big(\text{고객} \bowtie_{\text{고객.고객번호}=\text{주문.고객번호}} \text{주문}\big)\Big)$$
     - ① JOIN(6행) → ② SELECTION(2행: 주문번호 2, 4 / 박지성 / 13000) → ③ PROJECTION.

### 7.2 데이터 조작(삽입 · 삭제 · 수정)과 복수의 동치 관계대수식 (슬라이드 59~61)
`학생1(학번, 이름, 학년, 성별)`, `수강2(학번, 과목번호, 평가학점)`, `과목3(과목번호, 과목이름, 강의실)` 기준:

- **삽입**: `학생1`에 `<'s004', '이영애', 2, '여'>` 삽입 → $\text{학생1} \cup \{ \langle \text{'s004'}, \text{'이영애'}, 2, \text{'여'} \rangle \}$
- **삭제**: `학생1`에서 이름이 `'이승엽'`인 학생 삭제 → $\text{학생1} - \sigma_{\text{이름}='\text{이승엽}'}(\text{학생1})$
- **수정**: `'김연아'` 학생의 학년을 3학년으로 수정 (**삭제 후 삽입!**) →
  $$\big(\text{학생1} - \sigma_{\text{이름}='\text{김연아}'}(\text{학생1})\big) \;\cup\; \{ \langle \text{'s001'}, \text{'김연아'}, 3, \text{'여'} \rangle \}$$
- **디비전 응용**: *“137 강의실에서 강의되는 **모든** 과목을 수강하는 학생의 이름”* →
  $$\Pi_{\text{이름}}\!\Big(\big(\Pi_{\text{학번, 과목번호}}(\text{수강2}) \div \Pi_{\text{과목번호}}(\sigma_{\text{강의실}=137}(\text{과목3}))\big) \bowtie_{N(\text{수강2.학번}, \text{학생1.학번})} \text{학생1}\Big)$$

#### 같은 질의에 대한 복수의 관계대수식 (슬라이드 61)
*“김연아 학생이 수강한 과목번호와 평가학점을 검색하시오”* 라는 단 하나의 질의도 최소 6가지 이상의 동치 관계대수식으로 표현된다:
1. $\Pi_{\text{과목번호, 평가학점}}\big(\sigma_{\text{이름}='\text{김연아}'}(\text{학생1} \bowtie_N \text{수강2})\big)$
2. $\Pi_{\text{과목번호, 평가학점}}\big(\sigma_{\text{학생1.학번}=\text{수강2.학번}}(\sigma_{\text{이름}='\text{김연아}'}(\text{학생1}) \times \text{수강2})\big)$ ← **`학생1`을 미리 1행으로 줄여 가장 효율적! ✅**
3. $\sigma_{\text{이름}='\text{김연아}'}\big(\Pi_{\text{이름, 과목번호, 평가학점}}(\sigma_{\text{학생1.학번}=\text{수강2.학번}}(\text{학생1} \times \text{수강2}))\big)$ ← **가장 비효율적 ❌**

### 7.3 DBMS 질의 처리 3단계와 질의 트리 (Query Tree) 최적화 ★

![DBMS 질의 처리 3단계의 흐름](images/2-2-query-processing-steps.svg)

![파스 트리의 예](images/2-2-parse-tree.svg)

![DBMS 질의 처리 3단계와 질의 트리 최적화](images/2-2-query-processing-tree.svg)

사용자가 선언적 언어인 SQL을 입력하면, DBMS의 **질의 처리기(Query Processor)** 는 다음 **3단계**를 거쳐 결과를 도출한다.

1. **① 파싱 및 변환 (Parsing and Translation)**:
   - **SQL 파싱 & 파스 트리(Parse Tree) 생성**: SQL 문장을 구성 요소(`<Query>`, `<SelList>`, `<FromList>`, `<Cond>`)로 분해한다.
   - **구문 검사 (Syntax Check)**: 문법 오류 확인 (예: `SELECT * FORM employee` — `FROM` 오타 검출).
   - **의미 검사 (Semantics Check)**: 데이터 사전(Data Dictionary)을 조회해 존재하지 않는 테이블·속성 이름이나 타입 오류를 검출.
   - **관계대수 식 변환**: 검증된 SQL을 내부적인 관계대수 식으로 번역한다.
2. **② 질의 최적화 (Optimization)** ★:
   - 동일한 SQL이라도 여러 후보 관계대수 식(질의 트리)이 존재한다.
   - 옵티마이저(Optimizer)는 데이터 사전에 미리 수집된 **통계자료(파일 크기, 레코드 수, 인덱스 등)** 를 활용해 **디스크 I/O 횟수, 중간 결과 크기, 응답 시간** 등의 비용을 추정(Estimate)하고, 가장 비용이 적은 **질의 실행 계획(Query Execution Plan)** 을 선택한다.
3. **③ 실행 / 평가 (Evaluation)**:
   - 최적화된 실행 계획을 실행 엔진(Evaluation Engine)에 전달해 실제 디스크에서 데이터를 읽고 최종 결과를 반환한다.

#### 질의 트리 (Query Tree) 구조와 최적화 규칙
- **단말 노드(Leaf Node)**: 입력 릴레이션 (`학생1`, `수강2`, `과목3`).
- **내부 노드(Internal Node)**: 관계대수 연산자 ($\sigma, \Pi, \times, \bowtie$).
- **실행 방향**: **상향식(Bottom-Up)** 으로 아래 단말 노드부터 실행하여 마지막 루트 노드가 최종 결과를 만든다.
- **핵심 최적화 휴리스틱 (Selection/Projection Pushdown)**:
  - **셀렉션($\sigma$)을 가능한 한 트리 아래쪽(단말 쪽)으로 내려 조인/곱집합 전에 먼저 수행**하여 중간 튜플 수를 극적으로 줄인다 (`김연아` 1행만 남긴 뒤 조인).
  - **프로젝션($\Pi$)도 일찍 적용**하여 불필요한 열을 미리 버려 메모리·디스크 I/O를 절감한다.

---

## 8. 연습문제 (교안 2장-2 슬라이드 70~72 전체 수록 + SQL 변환)

### 문제 1. 프로젝션과 자연 조인 특성 (교안 슬라이드 70 — 6번, 7번)
- **6번**: 릴레이션에서 특정 속성에 해당하는 열을 선택하는 데 사용하며, 릴레이션의 수직적 부분 집합을 반환하는 관계대수 연산자는?
  - ① projection ② join ③ division ④ selection
- **7번**: 릴레이션 $C$가 릴레이션 $A(X, Y)$와 $B(Y, Z)$를 **자연 조인**한 결과일 때, 다음 중 맞는 설명을 모두 고르시오.
  - ① $C$의 카디날리티는 $A$의 카디날리티보다 많다.
  - ② $C$의 카디날리티는 $A$의 카디날리티보다 적다.
  - ③ $C$의 차수는 $A$의 차수보다 많다.
  - ④ $C$의 차수는 $A$의 차수보다 적다.
  - ⑤ 모두 틀리다.

<details>
<summary>정답 및 해설 보기</summary>

- **6번 정답: ① projection** (셀렉션은 수평적 부분집합).
- **7번 정답: ③**
  - **차수(Degree)**: $A(X, Y)$의 차수는 $2$, $B(Y, Z)$의 차수는 $2$이고, 자연 조인 결과 $C(X, Y, Z)$는 공통 속성 $Y$가 한 번만 나타나므로 차수는 **$3$** 이다. 따라서 $C$의 차수($3$)는 항상 $A$의 차수($2$)보다 많다(③ ✅).
  - **카디날리티(Cardinality)**: 조인 결과의 행 수는 매칭 조건에 따라 $0$부터 $\lvert A \rvert \times \lvert B \rvert$까지 다양할 수 있으므로, $A$보다 항상 많거나 항상 적다고 단정할 수 없다(①, ② ❌).

</details>

---

### 문제 2. 릴레이션 `R`, `S` 관계대수 실행 결과 (교안 슬라이드 71 — 17번)
2-1 연습문제 3과 동일한 릴레이션 `R(A, B, C)`와 `S(C, D, E)`에 대해 다음 관계대수 식의 결과를 작성하시오.
1. $\sigma_{A = a2}(R)$
2. $\Pi_{A, B}(R)$
3. $R \bowtie_{R.C = S.C} S$

<details>
<summary>정답 및 결과 테이블 보기</summary>

1. **$\sigma_{A = a2}(R)$** (1행):

| A | B | C |
|---|---|---|
| a2 | b1 | c1 |

2. **$\Pi_{A, B}(R)$** (4행 — 모두 상이하므로 4행 유지):

| A | B |
|---|---|
| a1 | b1 |
| a2 | b1 |
| a3 | b1 |
| a4 | b2 |

3. **$R \bowtie_{R.C = S.C} S$** (동등 조인이므로 `R.C`와 `S.C` 모두 출력! `c1`이 `R`에 2행, `S`에 2행 → $2\times 2=4$행, `c2` 1행, `c3` 1행 → 총 **6행**):

| A | B | R.C | S.C | D | E |
|---|---|---|---|---|---|
| a1 | b1 | c1 | c1 | d2 | e1 |
| a1 | b1 | c1 | c1 | d1 | e2 |
| a2 | b1 | c1 | c1 | d2 | e1 |
| a2 | b1 | c1 | c1 | d1 | e2 |
| a3 | b1 | c2 | c2 | d3 | e3 |
| a4 | b2 | c3 | c3 | d3 | e3 |

</details>

---

### 문제 3. 수강신청 데이터베이스 관계대수 작성 (교안 슬라이드 71 — 18번 ★)
다음 스키마에 대한 질의문을 관계대수식(및 대응 SQL)으로 표현하시오.
- `학생`(<u>학번</u>, 이름, 전공, 학년)
- `수강`(<u>과목코드</u>, <u>학번</u>, 수강학기, 성적)
- `과목`(<u>과목코드</u>, 과목이름, 강의실, 요일, 담당교수)

1. 과목코드가 `1234`이고, 성적이 `'A'`인 모든 학생의 학번을 보이시오.
2. 과목코드가 `1234`인 과목을 등록한 학생의 이름과 전공을 보이시오.
3. 과목 `1234`에 등록하지 않은 학생의 이름을 보이시오. *(모든 학생이 수강 신청에 참여했다고 가정)*
4. **모든 과목**에 등록한 학생의 이름을 보이시오. *(디비전 연산자 사용)*

<details>
<summary>정답 및 SQL 대응 보기</summary>

1. **관계대수**: $\Pi_{\text{학번}}\!\big(\sigma_{\text{과목코드}=1234 \land \text{성적}='A'}(\text{수강})\big)$
   - **SQL**: `SELECT DISTINCT 학번 FROM 수강 WHERE 과목코드 = 1234 AND 성적 = 'A';`
2. **관계대수**: $\Pi_{\text{이름, 전공}}\!\Big(\text{학생} \bowtie_{N} \sigma_{\text{과목코드}=1234}(\text{수강})\Big)$
   - **SQL**: `SELECT DISTINCT S.이름, S.전공 FROM 학생 S JOIN 수강 E ON S.학번 = E.학번 WHERE E.과목코드 = 1234;`
3. **관계대수**:
   $$\Pi_{\text{이름}}\!\Big(\big(\Pi_{\text{학번}}(\text{학생}) - \Pi_{\text{학번}}(\sigma_{\text{과목코드}=1234}(\text{수강}))\big) \bowtie_N \text{학생}\Big)$$
   *(⚠ 주의: 동명이인이 있을 수 있으므로 `이름` 차집합보다 반드시 기본키인 `학번`으로 차집합한 뒤 `학생`과 조인해 `이름`을 추출하는 것이 안전하다!)*
   - **SQL**: `SELECT 이름 FROM 학생 WHERE 학번 NOT IN (SELECT 학번 FROM 수강 WHERE 과목코드 = 1234);`
4. **관계대수 (디비전 사용)**:
   $$\Pi_{\text{이름}}\!\Big(\big(\Pi_{\text{학번, 과목코드}}(\text{수강}) \div \Pi_{\text{과목코드}}(\text{과목})\big) \bowtie_N \text{학생}\Big)$$
   - **SQL**:
     ```sql
     SELECT S.이름 FROM 학생 S
     WHERE NOT EXISTS (
         SELECT * FROM 과목 C
         WHERE NOT EXISTS (
             SELECT * FROM 수강 E WHERE E.학번 = S.학번 AND E.과목코드 = C.과목코드
         )
     );
     ```

</details>

---

### 문제 4. 판매원 데이터베이스 관계대수 종합 (교안 슬라이드 72 — 20번 ★)
다음 스키마에 대해 7개 질의를 관계대수식과 SQL로 작성하시오.
- `Salesperson`(<u>name</u>, age, salary)
- `Order`(<u>number</u>, custname, salesperson, amount)
- `Customer`(<u>name</u>, city, industrytype)

1. 모든 판매원(`Salesperson`)의 이름을 보이시오.
2. 고객 `'홍길동'`의 주문을 수주한 판매원의 이름을 보이시오.
3. 주문이 있는 판매원의 이름을 보이시오.
4. 주문이 없는 판매원의 이름을 보이시오.
5. 고객 `'홍길동'`의 주문을 수주한 판매원의 나이를 보이시오.
6. 나이가 25살인 판매원에게 주문한 고객의 `city` 값을 보이시오.
7. 판매원의 이름과 그 판매원에게 주문을 한 고객의 이름을 보이시오. **단, 주문이 없는 판매원도 포함**하여 구한다.

<details>
<summary>정답 및 SQL 대응 보기</summary>

1. **관계대수**: $\Pi_{\text{name}}(\text{Salesperson})$
   - **SQL**: `SELECT name FROM Salesperson;`
2. **관계대수**: $\Pi_{\text{salesperson}}\!\big(\sigma_{\text{custname}='\text{홍길동}'}(\text{Order})\big)$
   - **SQL**: `SELECT DISTINCT salesperson FROM Order WHERE custname = '홍길동';`
3. **관계대수**: $\Pi_{\text{salesperson}}(\text{Order})$ *(또는 세미조인: $\Pi_{\text{name}}(\text{Salesperson} \ltimes_{(\text{name},\, \text{salesperson})} \text{Order})$)*
   - **SQL**: `SELECT DISTINCT salesperson FROM Order;`
4. **관계대수**: $\Pi_{\text{name}}(\text{Salesperson}) - \Pi_{\text{salesperson}}(\text{Order})$
   - **SQL**: `SELECT name FROM Salesperson WHERE name NOT IN (SELECT salesperson FROM Order);`
5. **관계대수**:
   $$\Pi_{\text{age}}\!\Big(\text{Salesperson} \bowtie_{\text{Salesperson.name} = \text{Order.salesperson}} \sigma_{\text{custname}='\text{홍길동}'}(\text{Order})\Big)$$
   - **SQL**:
     ```sql
     SELECT DISTINCT S.age
     FROM Salesperson S JOIN Order O ON S.name = O.salesperson
     WHERE O.custname = '홍길동';
     ```
6. **관계대수**:
   $$\Pi_{\text{city}}\!\Big(\text{Customer} \bowtie_{\text{Customer.name} = \text{Order.custname}} \big(\text{Order} \bowtie_{\text{Order.salesperson} = \text{Salesperson.name}} \sigma_{\text{age}=25}(\text{Salesperson})\big)\Big)$$
   - **SQL**:
     ```sql
     SELECT DISTINCT C.city
     FROM Customer C
     JOIN Order O ON C.name = O.custname
     JOIN Salesperson S ON O.salesperson = S.name
     WHERE S.age = 25;
     ```
7. **관계대수 (왼쪽 외부 조인 사용 ★)**:
   $$\Pi_{\text{Salesperson.name, Order.custname}}\!\Big(\text{Salesperson} \;\text{⟕}_{(\text{Salesperson.name},\, \text{Order.salesperson})}\; \text{Order}\Big)$$
   - **SQL**:
     ```sql
     SELECT DISTINCT S.name, O.custname
     FROM Salesperson S
     LEFT OUTER JOIN Order O ON S.name = O.salesperson;
     ```

</details>

---

[🏠 데이터베이스](../README.md) · [◀ 2-1. 관계 데이터 모델과 무결성](2-1-relational-model-and-integrity.md) · [2주차 목차](README.md) · [다음 주차: 3주차 SQL 기초와 조인 ▶](../week03-sql-basics-join/README.md)
