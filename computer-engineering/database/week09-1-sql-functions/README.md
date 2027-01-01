[🏠 데이터베이스](../README.md) · [◀ 6주차](../week06-ddl/README.md) · [9-2주차 ▶](../week09-2-db-programming/README.md)

---

# 9-1주차: SQL 고급 — 내장 함수, ROWNUM, 뷰(View), 인덱스(Index)

> **원본 교안**: `4장 SQL 고급.pptx` (박우창·남송휘·이현룡, 『오라클로 배우는 데이터베이스 개론과 실습 2판』 Chapter 04) 및 `[2026-1] 데이터베이스 GA1006 _ 9-1강 - SQL 내장함수.pdf`  
> **실습 스키마**: 마당서점 데이터베이스(`Book`, `Customer`, `Orders` / 실습용 `NewBook`, `NewCustomer`, `NewOrders`)

---

## 학습 목표

1. **SQL 내장 함수**의 의미와 분류(숫자·문자·날짜·변환·NULL 처리)를 이해하고, `DUAL` 테이블과 `ROWNUM` 가상 컬럼을 활용해 데이터를 가공·추출한다.
2. **뷰(View)**의 개념(가상 테이블)과 3대 장점(편리성·보안성·논리적 데이터 독립성)을 이해하고, 생성·조회·수정 제약·`WITH CHECK OPTION`·삭제를 실습한다.
3. 데이터베이스 저장 구조와 **인덱스(Index, B-tree)**의 관계를 이해하고, 생성 기준(자주 사용·낮은 선택도)과 실행 계획 비교 및 `REBUILD` 재구성을 익힌다.

> 💡 **강의 노트 핵심 안내 (`★`)**:  
> 강의에서는 **2장 뷰(View)**와 **3장 인덱스(Index)**를 중심으로 다루며, **1장 내장 함수**는 시험 출제 대상에서 제외하고 실습 참고 영역으로 안내되었다. 다만 SQL 작성 실무와 고급 질의(형 변환, NULL 처리, `ROWNUM` Top-N 질의, 인라인 뷰)의 필수 기반이므로 본 아카이브에는 1~3장 전체를 100% 빠짐없이 수록하였다.

---

## 문서 구성

| 문서 | 핵심 주제 | 포함 도식 (SVG) |
| :--- | :--- | :--- |
| **[9-1-1. SQL 내장 함수, NULL 처리, ROWNUM 및 부속질의 심화](./9-1-1-builtin-functions-and-rownum.md)** | `DUAL`, 숫자·문자·날짜·형 변환·NULL/분기 함수, `ROWNUM` 정렬 함정, 부속질의 3유형, 연습문제 1·3번 전체 풀이 | `builtin-function-architecture.svg`, `type-conversion-cycle.svg`, `rownum-execution-trap.svg`, `subquery-advanced-types.svg` |
| **[9-1-2. 뷰(View)와 인덱스(Index)](./9-1-2-views-and-indexes.md)** | 가상 테이블 원리, 5가지 뷰 유형, 질의 변환 3단계, 갱신 불가 6대 조건, `WITH CHECK OPTION`, 순차/이진/인덱스 탐색, B-tree와 선택도, `REBUILD`, 실행 계획 연습문제 16번 | `view-virtual-table-types.svg`, `view-query-rewrite-and-update-rules.svg`, `index-search-methods-comparison.svg`, `btree-index-and-rebuild.svg` |

---

## 핵심 요약 맵

- **내장 함수**: `SELECT`, `WHERE`, `UPDATE SET` 절 어디서나 호출 가능하며, 테이블 없이 식을 테스트할 때는 오라클 가상 테이블 `DUAL`을 사용한다.
- **ROWNUM 함정**: 오라클은 `ORDER BY`를 수행하기 **전에** `ROWNUM`을 매긴다. 따라서 상위 $N$건(Top-N)을 뽑으려면 반드시 **인라인 뷰(`FROM (SELECT ... ORDER BY ...)`)로 먼저 정렬**한 뒤 바깥 `WHERE ROWNUM <= N`을 걸어야 한다.
- **뷰(View)**: `SELECT` 결과를 일회성으로 버리지 않고 DBMS에 정의(가상 테이블)로 유지하는 객체다. **뷰는 연산 과정이 아닌 연산 결과 '값'만 가지므로** 집계·수식·`DISTINCT`·`GROUP BY`·조인·`NOT NULL` 누락 뷰는 갱신할 수 없으며, 실무에서는 **조회용(Read Only)** 사용이 원칙이다.
- **인덱스(Index)**: 비정렬 원본 테이블에서 검색 기준 컬럼과 주소(ROWID)만 별도로 떼어 정렬한 **B-tree** 구조다. **자주 사용**되고 **선택도가 낮은(중복이 적은)** 컬럼에 생성하며, 데이터 삽입·삭제가 누적되어 트리가 편향되면 `ALTER INDEX ... REBUILD`로 균형을 복구한다.

---

## 타 과목 연계

- **자료구조 — B-tree / B+ tree 내부 동작 원리**:
  - [7-3. 다원 탐색 트리, 2-3 트리와 B-트리](../../data-structures/week07-balanced-search-tree/7-3-multiway-2-3-and-b-tree.md)
  - [7-4. B+ 트리](../../data-structures/week07-balanced-search-tree/7-4-b-plus-tree.md)

---

[🏠 데이터베이스](../README.md) · [◀ 6주차](../week06-ddl/README.md) · [9-2주차 ▶](../week09-2-db-programming/README.md)
