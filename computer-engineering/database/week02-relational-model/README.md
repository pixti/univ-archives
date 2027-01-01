# 2주차: 관계 데이터 모델 (Relational Data Model)

[🏠 데이터베이스](../README.md) · [◀ 1주차: 데이터베이스 시스템](../week01-database-systems/README.md) · [3주차: SQL 기초와 조인 ▶](../week03-sql-basics-join/README.md)

---

> **핵심 요약**: 관계 데이터 모델은 현대 RDBMS(MySQL, Oracle, PostgreSQL 등)와 SQL의 수학적 토대다. 데이터를 **릴레이션(2차원 테이블 + 집합 특성)** 으로 표현하고, **키(Key)와 무결성 제약조건**으로 정확성을 보장하며, **관계대수(Relational Algebra)** 로 데이터를 절차적으로 조작한다.

### 학습 목표
1. 데이터 모델링 3단계와 관계 데이터 모델의 3요소(구조 · 연산 · 제약조건)를 이해한다.
2. 릴레이션의 구성 용어(스키마 · 인스턴스 · 속성 · 튜플 · 도메인 · 차수 · 카디널리티)와 5가지 특성을 설명할 수 있다.
3. 키 6종(슈퍼키 · 후보키 · 기본키 · 대리키 · 대체키 · 외래키)의 포함 계층과 무결성 제약조건(도메인 · 개체 · 참조 + `UNIQUE`) 및 부모 삭제 시 4가지 옵션을 정확히 적용할 수 있다.
4. 관계대수의 일반 집합 연산($\cup, \cap, -, \times$)과 순수/확장 관계 연산($\sigma, \Pi, \bowtie, \ltimes, \text{⟕}, \text{⟖}, \text{⟗}, \div$)을 수식으로 작성하고, 이를 **SQL 구문과 1:1로 매핑**하며 DBMS의 **질의 처리 및 최적화(질의 트리)** 원리를 이해한다.

---

## 목차 (문서 구성)

| 파일 | 주제 | 주요 내용 | 원본 교안 |
|---|---|---|---|
| **[2-1. 관계 데이터 모델과 무결성 제약조건](2-1-relational-model-and-integrity.md)** | 구조 · 키 · 무결성 | 데이터 모델링 3단계, 논리 모델 3종 비교, 릴레이션 용어 및 5대 특성, 키 6종 계층, 무결성 3종 + `UNIQUE`, 수행 규칙 및 삭제 4대 옵션 | `2장-1 관계 데이터 모델.pptx` (54p), 강의 노트 (1~35p) |
| **[2-2. 관계대수와 DBMS 질의 처리](2-2-relational-algebra.md)** | 연산 · SQL 매핑 · 최적화 | 관계대수 vs 관계해석, 일반 집합 연산 4종, 셀렉션 · 프로젝션, 세타/동등/자연/세미/외부 조인, 디비전, 관계대수 ↔ SQL 대응표, 질의 처리 3단계 및 질의 트리 최적화 | `2장-2 관계 데이터 모델.pptx` (73p), 강의 노트 (35~58p) |

---

## 시각 자료 인덱스 (로컬 SVG 도식 24종)

SQL 작성과 개념 이해를 돕기 위해 교안의 핵심 도식과 결과 테이블을 로컬 SVG로 재구성했다.

| 번호 | 도식 파일 | 수록 문서 | 핵심 시각화 내용 |
|---:|---|---|---|
| 1 | [2-1-data-modeling-process.svg](images/2-1-data-modeling-process.svg) | 2-1 | 데이터 모델링 3단계, 계층 · 네트워크 · 관계 모델 비교, 관계 모델 3요소 |
| 2 | [2-1-relation-structure.svg](images/2-1-relation-structure.svg) | 2-1 | 릴레이션 스키마/인스턴스, 속성/튜플/도메인, 차수/카디널리티, 용어 대응표 |
| 3 | [2-1-relation-properties.svg](images/2-1-relation-properties.svg) | 2-1 | 릴레이션 5대 특성(원자성 위반 vs 준수, 무순서성, 튜플 유일성 위반) |
| 4 | [2-1-key-hierarchy-and-fk.svg](images/2-1-key-hierarchy-and-fk.svg) | 2-1 | 키 포함 계층 벤다이어그램, 마당서점 대리키 · 외래키 참조, 자기 참조 FK |
| 5 | [2-1-integrity-constraints.svg](images/2-1-integrity-constraints.svg) | 2-1 | 개체/참조 무결성 위반 판별(`학원생`-`학교`), 제약조건 비교, 삭제 4대 옵션 |
| 6 | [2-2-ra-overview-and-set-ops.svg](images/2-2-ra-overview-and-set-ops.svg) | 2-2 | 관계대수 vs 관계해석, 합병 가능 조건, 일반 집합 연산 4종 결과 및 차수/카디널리티 |
| 7 | [2-2-selection-projection.svg](images/2-2-selection-projection.svg) | 2-2 | 셀렉션($\sigma$, 수평 추출) vs 프로젝션($\Pi$, 수직 추출 + 중복 제거) 및 SQL 대응 |
| 8 | [2-2-join-types-and-venn.svg](images/2-2-join-types-and-venn.svg) | 2-2 | 조인 포함 계층 벤다이어그램, 동등 조인 vs 자연 조인, 세미 조인($\ltimes/\rtimes$) |
| 9 | [2-2-outer-join-comparison.svg](images/2-2-outer-join-comparison.svg) | 2-2 | 마당서점 `고객`·`주문` 기준 Left · Full · Right 외부 조인 결과 및 `NULL` 채움 비교 |
| 10 | [2-2-division-and-sql-mapping.svg](images/2-2-division-and-sql-mapping.svg) | 2-2 | 디비전($\div$, `수강과목 ÷ 중요과목`) 원리 및 관계대수 14종 ↔ SQL 1:1 치트시트 |
| 11 | [2-2-query-processing-tree.svg](images/2-2-query-processing-tree.svg) | 2-2 | DBMS 질의 처리 3단계 파이프라인 및 비최적화 vs 최적화 질의 트리 비교 |
| 12 | [2-1-madang-modeling-3steps.svg](images/2-1-madang-modeling-3steps.svg) | 2-1 | 마당서점으로 보는 데이터 모델링 3단계 |
| 13 | [2-1-three-data-models.svg](images/2-1-three-data-models.svg) | 2-1 | 계층 · 네트워크 · 관계 데이터 모델의 표현 |
| 14 | [2-1-domain-and-instance.svg](images/2-1-domain-and-instance.svg) | 2-1 | 도메인의 공유와 릴레이션 인스턴스의 변화 |
| 15 | [2-1-integrity-insert-check.svg](images/2-1-integrity-insert-check.svg) | 2-1 | 무결성 제약조건의 수행 예 (그림 2-12 ~ 2-14) |
| 16 | [2-2-cartesian-subset-and-algebra.svg](images/2-2-cartesian-subset-and-algebra.svg) | 2-2 | 관계의 수학적 의미와 관계대수식 |
| 17 | [2-2-set-ops-employee-department.svg](images/2-2-set-ops-employee-department.svg) | 2-2 | 셀렉션 · 프로젝션 · 집합 연산의 결합 |
| 18 | [2-2-join-member-loan.svg](images/2-2-join-member-loan.svg) | 2-2 | 조인의 기본 동작: 회원 ⋈ 대출 |
| 19 | [2-2-theta-and-left-outer-example.svg](images/2-2-theta-and-left-outer-example.svg) | 2-2 | 세타 조인과 왼쪽 외부 조인의 예 |
| 20 | [2-2-semi-join-steps.svg](images/2-2-semi-join-steps.svg) | 2-2 | 세미 조인의 단계: 주문 내역이 있는 고객 |
| 21 | [2-2-division-examples.svg](images/2-2-division-examples.svg) | 2-2 | 디비전 연산의 예 |
| 22 | [2-2-compound-examples.svg](images/2-2-compound-examples.svg) | 2-2 | 관계대수의 복합 사용 (그림 2-30 ~ 2-33) |
| 23 | [2-2-query-processing-steps.svg](images/2-2-query-processing-steps.svg) | 2-2 | DBMS 질의 처리 3단계의 흐름 |
| 24 | [2-2-parse-tree.svg](images/2-2-parse-tree.svg) | 2-2 | 파스 트리의 예 |

---

## 2주차 한눈에 보는 핵심 치트시트

### 1. 정적(Static) vs 동적(Dynamic) 개념 구분 ★
| 구분 | 정적(Static) — 잘 변하지 않음 | 동적(Dynamic) — 삽입 · 수정 · 삭제로 수시 변화 |
|---|---|---|
| **릴레이션 구성** | **릴레이션 스키마** (내포, Intension, 헤더) | **릴레이션 인스턴스** (외연, Extension, 튜플 집합) |
| **크기 지표** | **차수 (Degree)** = 속성의 개수 | **카디널리티 (Cardinality)** = 튜플의 개수 |
| **DB 전체** | **데이터베이스 스키마** | **데이터베이스 인스턴스** |

### 2. 키(Key) · 무결성 핵심 요약 ★
- **포함 관계**: $\text{슈퍼키(유일성)} \supset \text{후보키(유일성 + 최소성)} = \text{기본키(PK)} \cup \text{대체키(AK)}$
- **개체 무결성(PK)**: 중복 ❌, `NULL` ❌ (릴레이션당 반드시 1개)
- **참조 무결성(FK)**: 참조하는 부모 PK와 도메인 동일, 부모 PK에 존재하는 값 또는 `NULL` 허용 ✅, 중복 허용 ✅
- **`UNIQUE` 제약조건**: 중복 ❌, `NULL` 허용 ✅ (개체 무결성과 구분!)
- **부모 삭제 시 4대 옵션**: `RESTRICT`(즉시 중지) · `CASCADE`(자식 연쇄 삭제) · `SET NULL`(외래키 NULL) · `SET DEFAULT`(기본값 변경)
- **수정(UPDATE)의 본질**: DBMS 내부적으로 **`삭제(DELETE) → 삽입(INSERT)`** 이 연속 수행된다.

### 3. 관계대수 ↔ SQL 핵심 매핑 미리보기
| 관계대수 | 기호 | SQL 대응 | 핵심 의미 |
|---|---|---|---|
| 셀렉션 | $\sigma_{\text{조건}}(R)$ | `WHERE 조건` | 수평적 부분집합 (행 추출) |
| 프로젝션 | $\Pi_{\text{속성}}(R)$ | `SELECT DISTINCT 속성` | 수직적 부분집합 (열 추출 + **중복 제거**) |
| 합 · 교 · 차집합 | $\cup, \cap, -$ | `UNION`, `INTERSECT`, `EXCEPT(MINUS)` | 합병 가능(동일 차수 · 대응 도메인) 필수 |
| 카티션 프로덕트 | $R \times S$ | `CROSS JOIN` / `FROM R, S` | 차수 합, 카디널리티 곱 |
| 세타 / 동등 / 자연 조인 | $\bowtie_\theta, \bowtie_=, \bowtie_N$ | `INNER JOIN ... ON` / `NATURAL JOIN` | 조건 일치 행 수평 결합 (자연조인은 중복열 제거) |
| 외부 조인 | $\text{⟕, ⟖, ⟗}$ | `LEFT / RIGHT / FULL OUTER JOIN` | 대응 없는 행도 `NULL` 채워 보존 |
| 세미 조인 | $R \ltimes S, R \rtimes S$ | `EXISTS` / `IN` 서브쿼리 | 닫힌 쪽 릴레이션 속성만 반환 |
| 디비전 | $R \div S$ | 이중 `NOT EXISTS` / `HAVING COUNT` | $S$의 **모든** 튜플과 연관된 $R$의 튜플 추출 |

---

## 타 과목 및 이후 주차 연계
- **이후 주차 직결**: 2주차의 셀렉션/프로젝션/조인/외부조인은 [3주차: SQL 기초와 조인](../week03-sql-basics-join/README.md)의 `SELECT` · `JOIN`으로, 세미조인/디비전은 4주차 서브쿼리로, 무결성 제약조건과 삭제 옵션은 6주차 DDL(`CREATE TABLE`, `PRIMARY KEY`, `FOREIGN KEY`)로 그대로 이어진다.
- **타 과목 실무 연계**: 실제 애플리케이션(Java/Spring/MySQL)에서 PK/FK 제약조건과 트랜잭션 · DB 설계가 어떻게 맞물리는지는 [융합프로젝트 4-1. 트랜잭션 관리와 DB 설계 기초](../../convergence-project/week04-db-design/4-1-transaction-and-db-design.md)를 참고한다.

## 원본 자료
- `2장-1 관계 데이터 모델.pptx` (54 slides)
- `2장-2 관계 데이터 모델.pptx` (73 slides)
- `[2026-1] 데이터베이스 GA1006 _ 2강 - 관계형 데이터 모델.pdf` (60 pages, 수업 필기 포함)

---

[🏠 데이터베이스](../README.md) · [◀ 1주차: 데이터베이스 시스템](../week01-database-systems/README.md) · [다음 문서: 2-1. 관계 데이터 모델과 무결성 ▶](2-1-relational-model-and-integrity.md)
