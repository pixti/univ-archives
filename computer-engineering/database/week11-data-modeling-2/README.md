[🏠 데이터베이스](../README.md) · [◀ 10주차](../week10-data-modeling-1/README.md) · [12주차 ▶](../week12-normalization/README.md)

---

# 11주차: 데이터 모델링 2 — ER 모델을 관계 데이터 모델로 사상

> **교재**: 『오라클로 배우는 데이터베이스 개론과 실습 2판』 Chapter 06-3 (논리적 모델링)  
> **표시 범례**: ★ 핵심 / 시험 빈출 · ⚠ **주의** 실수·오류 빈발 · 💡 **참고** 심화·실무 팁

---

## 학습 목표

1. ER 다이어그램을 7단계 절차에 따라 릴레이션 스키마로 변환한다.
2. 관계의 카디널리티에 따라 외래키의 위치와 기본키를 결정한다.
3. 변환한 스키마를 `CREATE TABLE` 문으로 구현한다.

---

## 1. 논리적 모델링과 사상

**논리적 모델링**은 개념적 모델링에서 만든 ER 다이어그램을 사용하려는 DBMS에 맞게 **사상**(매핑, Mapping)하는 과정이다. 전체 과정에서의 위치는 [10-1주차](../week10-data-modeling-1/10-1-data-modeling-process.md)에서 확인한다.

![ER 모델과 관계 데이터베이스의 대응](images/01-er-to-relational.svg)

![개체의 사상](images/02-entity-mapping.svg)

## 2. ★ 사상 절차 7단계

![사상 판단 순서](images/14-mapping-decision.svg)

| 단계 | ER 모델 | 관계 모델 | 기본키 |
| :---: | :--- | :--- | :--- |
| 1 | 강한 개체 | 릴레이션 | 개체의 키 속성 |
| 2 | 약한 개체 | 릴레이션 | **(상위 기본키, 식별자)** |
| 3 | 이진 1:1 관계 | 한쪽 릴레이션의 외래키. **전체 참여 쪽** 권장 | 변화 없음 |
| 4 | 이진 1:N 관계 | **N쪽** 릴레이션의 외래키 | 변화 없음 |
| 5 | 이진 M:N 관계 | **교차 릴레이션** | 양쪽 기본키의 조합 |
| 6 | N진 관계 | 교차 릴레이션 | 참여 기본키의 조합. **1쪽은 제외** |
| 7 | 다중값 속성 | 별도의 릴레이션 | (원래 기본키, 다중값 속성) |

> ⚡ **암기**: 1:1은 전체 참여 쪽, 1:N은 N쪽, M:N은 새 테이블. 관계의 속성은 **외래키가 가는 곳으로 함께** 간다.

---

## 3. 개체 타입의 사상 (1, 2단계)

![강한 개체와 약한 개체의 사상](images/03-strong-weak-entity-mapping.svg)

**속성의 변환**

| 속성 | 변환 |
| :--- | :--- |
| 단일 값 속성 | 릴레이션의 속성(열) |
| 복합 속성 | 구성하는 **단순 속성들만** 포함. `Address` → `City`, `Ku`, `Dong` |
| 유도 속성 | 포함하지 않는다. 다른 속성에서 계산한다. |
| 다중값 속성 | 별도의 릴레이션 (7단계) |

---

## 4. 관계 타입의 사상 (3~6단계)

### 4.1 네 가지 방법

![이진 관계를 사상하는 네 가지 방법](images/04-four-mapping-methods.svg)

| 관계 | 방법 1 | 방법 2 | 방법 3 | 방법 4 |
| :---: | :---: | :---: | :---: | :---: |
| 1:1 | ✅ | ✅ | ✅ | ✅ |
| 1:N (E2가 N쪽) | ✅ **권장** | ❌ | ❌ 중복 발생 | 가능하지만 비효율적 |
| N:1 (E1이 N쪽) | ❌ | ✅ **권장** | ❌ 중복 발생 | 가능하지만 비효율적 |
| M:N | ❌ | ❌ | ❌ | ✅ **유일** |

### 4.2 [3단계] 1:1 관계

![1:1 관계의 사상](images/05-one-to-one-mapping.svg)

- 한쪽의 기본키를 다른 쪽에 외래키로 추가한다.
- 기본적으로 **전체 참여 쪽**에 둔다. 모든 행이 값을 가지므로 `NULL`이 생기지 않는다.
- 외래키 이름에 관계의 의미를 담으면 이해하기 쉽다. 예: `사원번호` → `사용자사원번호`
- 관계의 속성도 외래키를 추가한 릴레이션으로 함께 간다.

![간병 관계의 사상](images/06-one-to-one-care.svg)

⚠ **주의**: 1:1을 보장하려면 외래키 열에 **`UNIQUE`** 제약을 걸어야 한다. 외래키만 걸면 같은 값이 여러 번 들어갈 수 있어 1:N이 된다.

### 4.3 [4단계] 1:N 관계

![1:N 관계의 사상](images/07-one-to-many-mapping.svg)

![소속 관계의 사상](images/08-one-to-many-belongs.svg)

### 4.4 [5단계] M:N 관계

![M:N 관계의 사상](images/09-many-to-many-mapping.svg)

![진료 관계의 사상](images/10-many-to-many-treatment.svg)

⚠ **주의**: 기본키를 (의사번호, 환자주민등록번호)로 두면 **같은 환자가 같은 의사에게 두 번 진료받은 기록을 저장할 수 없다.** 이력을 모두 남기려면 `진료날짜`를 기본키에 포함하거나 `진료번호` 같은 대리키를 둔다. 시험에서는 교안대로 양쪽 기본키의 조합을 답으로 적는다.

### 4.5 [6단계] N진 관계

![N진 관계의 사상](images/11-nary-mapping.svg)

![수강 3진 관계의 사상](images/12-nary-enroll.svg)

★ **1쪽을 기본키에서 빼는 이유**: 강의실 쪽이 1이라는 것은 (학생, 강좌)가 정해지면 강의실이 하나로 정해진다는 뜻이다. 즉 (학번, 강좌코드) → 호실이므로 호실을 기본키에 넣으면 최소성이 깨진다.

---

## 5. 다중값 속성의 사상 (7단계)

![다중값 속성의 사상](images/13-multivalued-mapping.svg)

| | 방법 1: 별도 릴레이션 | 방법 2: 열을 나란히 |
| :--- | :--- | :--- |
| **사용** | 개수를 알 수 없을 때 | 개수가 적게 정해져 있을 때 (3개 이하) |
| **장점** | 개수 제한이 없고 `NULL`이 없다 | 조인이 필요 없다 |
| **단점** | 조회할 때 조인이 필요하다 | `NULL`이 생기고, 어느 열에 있는지 모두 검사해야 한다 |

```sql
-- 취미가 '등산'인 학생 찾기
SELECT 학번 FROM 취미 WHERE 취미이름 = '등산';                                  -- 방법 1
SELECT 학번 FROM 학생 WHERE 취미1 = '등산' OR 취미2 = '등산' OR 취미3 = '등산';   -- 방법 2
```

---

## 6. 모델링 연습

아래 스키마를 오라클 DDL로 구현한 파일은 [`code/schemas.sql`](code/schemas.sql)이다. (병원 제외)

### 6.1 마당대학

![마당대학 ER 다이어그램](../week10-data-modeling-1/images/43-madang-er.svg)

| 관계 | 유형 | 변환 | 근거 |
| :--- | :---: | :--- | :--- |
| `manage` | 1:N | `Project`에 외래키 | N쪽 |
| `work-in` | N:M | 교차 릴레이션 | |
| `run` | 1:1 | `Dept`에 외래키 | 학과는 전체 참여, 교수는 부분 참여 |
| `work-dept` | N:M | 교차 릴레이션 + `pct_time` | 관계의 속성 |
| `major` | 1:N | `Graduate`에 외래키 | N쪽 |
| `advisor` | 1:N 순환 | `Graduate`에 자기 참조 외래키 | 대학원생마다 조언자 한 명 |
| `work-prog` | N:M | 교차 릴레이션 | |

![마당대학 관계형 스키마](images/15-madang-schema.svg)

카디널리티는 다음과 같이 DDL의 제약조건이 된다.

```sql
CREATE TABLE Dept (
    dno    NUMBER       PRIMARY KEY,
    dname  VARCHAR2(40) NOT NULL,
    office VARCHAR2(40),
    chair  VARCHAR2(20) NOT NULL UNIQUE,      -- (1,1) → NOT NULL, 1:1 → UNIQUE
    CONSTRAINT fk_dept_chair FOREIGN KEY (chair) REFERENCES Professor(ssn)
);

CREATE TABLE Work_Dept (
    ssn      VARCHAR2(20),
    dno      NUMBER,
    pct_time NUMBER(3) CHECK (pct_time BETWEEN 0 AND 100),
    CONSTRAINT pk_work_dept PRIMARY KEY (ssn, dno),      -- 교차 릴레이션의 복합 기본키
    CONSTRAINT fk_wd_prof FOREIGN KEY (ssn) REFERENCES Professor(ssn),
    CONSTRAINT fk_wd_dept FOREIGN KEY (dno) REFERENCES Dept(dno)
);
```

> ★ **최소 카디널리티와 제약조건**
>
> | ER | DDL |
> | :--- | :--- |
> | 외래키를 가진 쪽이 (1, 1) | `NOT NULL` |
> | 외래키를 가진 쪽이 (0, 1) | `NULL` 허용 |
> | 1:1 관계 | 외래키에 `UNIQUE` |
> | 외래키를 받는 쪽이 (1, n) | 제약조건으로 표현할 수 없다. 트리거나 응용 프로그램에서 검사한다. |

### 6.2 일반기업

![일반기업 ER 다이어그램](../week10-data-modeling-1/images/51-corp-er.svg)

교안에는 ER 다이어그램만 있고 답이 없다. 직접 변환한 뒤 아래 답과 비교한다.

<details>
<summary>정답 스키마와 풀이</summary>

![일반기업 관계형 스키마](images/16-corp-schema.svg)

| 단계 | 대상 | 결과 |
| :---: | :--- | :--- |
| 1 | `EMPLOYEE`, `DEPARTMENT`, `PROJECT`, `SUPPLIER`, `PART` | 릴레이션 5개. `Address`는 `City`, `Ku`, `Dong`으로 분해 |
| 2 | `DEPENDENT` (`POLICY`) | 기본키 (`Empno`, `Depname`) |
| 3 | `MANAGES` 1:1 | 전체 참여인 `PROJECT`에 `Manager`와 `StartDate` |
| 4 | `BELONGS` N:1 | `EMPLOYEE`에 `Dno` |
| 4 | `CONTAINS` 1:N 순환 | `PART`에 상위 부품번호 |
| 5 | `WORKS_FOR` M:N | 교차 릴레이션 + `Duration`, `Responsibility` |
| 6 | `SUPPLIES` 3진 L:M:N | 교차 릴레이션. 기본키는 세 키의 조합 |
| 7 | `Location` 다중값 | `PROJ_LOC`(`Projno`, `Location`) |

💡 **참고**: 식별 관계 `POLICY`는 2단계에서 이미 외래키로 표현되었으므로 4단계에서 다시 처리하지 않는다.

</details>

### 6.3 병원

![병원 ER 다이어그램](../week10-data-modeling-1/images/53-hospital-er.svg)

<details>
<summary>정답 스키마와 풀이</summary>

![병원 관계형 스키마](images/17-hospital-schema.svg)

- **소속** n:1 → N쪽인 의사에 `소속진료과번호`와 `배정날짜`
- **지도** 1:n 순환 → 의사에 `지도의사번호`
- **구분** is-a → 하위 개체마다 릴레이션을 만들고 상위의 기본키를 기본키이자 외래키로 사용. 의사에 `구분`을 둔다.
- **간병** 1:1 → 환자에 `간병인전화번호`와 `간병일수`
- **진료**, **입원**, **퇴원** m:n → 교차 릴레이션
- **보유** 식별 관계 → 침대의 기본키는 (`보유병실번호`, `침대일련번호`)

⚠ **교안 보충**: 교안 46쪽 목록에는 두 가지가 빠져 있다.

1. `간병인(전화번호, 이름, 경력연수)` 릴레이션이 목록에 없다. 환자가 `간병인전화번호`를 외래키로 참조하므로 있어야 한다.
2. 지도 관계의 속성 `시간`이 없다. 규칙대로라면 `지도의사번호`와 함께 의사 릴레이션에 들어간다.

</details>

### 6.4 고객주문 (연습문제 08)

다음은 고객과 주문에 관한 ER 다이어그램이다. 개체는 고객(Customer), 제품(Product), 주문(Invoice)으로 구성된다. Place 관계는 '주문한다'를, LineItem은 '주문 항목'을 의미한다. 그림에 해당하는 테이블을 작성하시오.

![고객주문 ER 다이어그램](images/18-order-er.svg)

<details>
<summary>정답 스키마와 풀이</summary>

![고객주문 스키마](images/19-order-schema.svg)

- **Place**: Invoice 쪽이 (1, 1)이므로 주문 하나에 고객은 반드시 한 명이다. 고객은 (0, \*)이므로 1:N이고, **N쪽은 Invoice**이다. Invoice에 `Cust#`를 `NOT NULL` 외래키로 둔다.
- **LineItem**: 양쪽 최댓값이 모두 \*이므로 M:N이다. 교차 릴레이션을 만들고 `SellPrice`, `Quantity`를 포함한다.

⚠ **주의**: (min, max)는 **자기 쪽** 표기이다. (1, 1)이 Invoice 옆에 있다고 Invoice를 1쪽으로 읽으면 외래키를 반대로 두게 된다.

💡 **참고**: `SellPrice`는 실제 판매가이고 `StandardPrice`는 정가이다. 정가가 나중에 바뀌어도 과거 주문 금액이 유지되도록 주문 항목에 따로 저장한다. `TotalOrderAmt`는 주문 항목에서 계산되는 유도 속성이다.

</details>

---

## 7. 확인 문제

**1.** 학생(학번, 이름)과 동아리(동아리번호, 이름)가 M:N '가입' 관계이고 가입일을 기록한다. 릴레이션 스키마를 쓰시오.

<details>
<summary>정답</summary>

- 학생(**학번**, 이름)
- 동아리(**동아리번호**, 이름)
- 가입(**학번**(FK), **동아리번호**(FK), 가입일)

</details>

**2.** 1:N 관계에서 1쪽에 외래키를 두면 어떤 문제가 생기는가?

<details>
<summary>정답</summary>

1쪽의 행 하나가 N쪽의 여러 행과 대응하므로 외래키가 **다중값 속성**이 된다. 관계 데이터 모델의 속성은 원자값이어야 하므로 제1정규형을 위반한다.

</details>

**3.** 부부 관계처럼 양쪽 모두 부분 참여인 1:1 관계를 사상할 때 `NULL`을 없애려면 어떻게 하는가?

<details>
<summary>정답</summary>

**방법 4**로 독립된 릴레이션을 만든다. 관계를 맺은 쌍만 행으로 저장되므로 `NULL`이 생기지 않는다. 한쪽 키를 기본키로 하고 다른 쪽 키에 `UNIQUE`를 건다.

</details>

---

## 다른 과목과의 연계

- [융합프로젝트 4-1. 트랜잭션과 DB 설계](../../convergence-project/week04-db-design/4-1-transaction-and-db-design.md) — 팀 프로젝트의 ER 다이어그램을 테이블로 옮길 때 7단계를 적용한다.
- [6주차. DDL](../week06-ddl/README.md) — `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `NOT NULL`의 문법
- [과제 3. 테이블 생성](../assignments/hw3-table/README.md)

---

[🏠 데이터베이스](../README.md) · [◀ 10주차](../week10-data-modeling-1/README.md) · [12주차 ▶](../week12-normalization/README.md)
