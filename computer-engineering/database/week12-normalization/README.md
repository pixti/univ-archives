[🏠 데이터베이스](../README.md) · [◀ 11주차](../week11-data-modeling-2/README.md) · [과제 ▶](../assignments/hw2-sql/README.md)

---

# 12주차: 정규화 (Normalization)

> **교재**: 『오라클로 배우는 데이터베이스 개론과 실습 2판』 Chapter 07  
> **표시 범례**: ★ 핵심 / 시험 빈출 · ⚠ **주의** 실수·오류 빈발 · 💡 **참고** 심화·실무 팁

---

## 학습 목표

1. 잘못 설계된 릴레이션에서 생기는 삽입·갱신·삭제 이상을 설명한다.
2. 함수 종속성을 찾고 함수 종속 다이어그램으로 표현한다.
3. 1NF부터 BCNF까지 릴레이션을 무손실 분해하고, 4NF와 5NF의 의미를 설명한다.

---

## 문서 구성

| 문서 | 내용 |
| :--- | :--- |
| [12-1. 이상 현상과 함수 종속성](12-1-anomaly-and-functional-dependency.md) | 데이터 중복과 모순, 이상 현상 3종, 함수 종속성, 완전/부분 함수 종속, FD 찾기 |
| [12-2. 정규화와 정규형](12-2-normal-forms.md) | 무손실 분해, 1NF → 2NF → 3NF → BCNF → 4NF → 5NF, 역정규화 |
| [12-3. 정규화 연습](12-3-normalization-practice.md) | 학생수강성적, 부동산, 제품 판매, 연습문제 15·16 |
| [code/normalization.sql](code/normalization.sql) | 이상 현상 재현, 함수 종속 검사, 분해, 무손실 검사 SQL |

---

## 한 장 요약

![정규화 단계](images/07-normalization-steps.svg)

| 위반하는 종속 | 이름 | 위반한 정규형 | 해결 |
| :--- | :--- | :---: | :--- |
| 한 칸에 여러 값, 반복 그룹 | 다중값 | 1NF | 별도 릴레이션으로 분리 |
| **키의 일부 → 일반 속성** | 부분 함수 종속 | 2NF | (결정자, 종속자)를 분리 |
| **일반 속성 → 일반 속성** | 이행 함수 종속 | 3NF | (결정자, 종속자)를 분리 |
| **일반 속성 → 키의 일부** | 후보키가 아닌 결정자 | BCNF | 결정자를 키로 하는 릴레이션 분리 |
| A ↠ B, A ↠ C (B와 C는 독립) | 다치 종속 | 4NF | (A, B)와 (A, C)로 분리 |
| N개로 나누어야만 복원 | 조인 종속 | 5NF | N개의 프로젝션으로 분리 |

![정규형 판정 순서](images/38-normal-form-decision.svg)

> ⚡ **분해 공식**: 문제가 되는 종속 `X → Y`를 찾으면 ① `(X, Y)`를 새 릴레이션으로 만들고 X를 기본키로 한다. ② 원래 릴레이션에서 **Y만 지운다**. ③ 남은 X가 외래키가 된다. 2NF, 3NF, BCNF 모두 같은 방법이다.

---

## 타 과목 연계

- [11주차 ER 사상](../week11-data-modeling-2/README.md): 7단계 사상에서 다중값 속성을 분리하는 것이 1NF이고, M:N 관계를 교차 릴레이션으로 만드는 것이 2NF의 결과와 같다.
- [4주차 부속질의](../week04-sql-subquery/README.md), [3-2주차 조인](../week03-sql-basics-join/3-2-sql-multi-table-join.md): 분해한 릴레이션을 다시 합치는 연산이 자연 조인이다.
- [자료구조 해시 테이블](../../data-structures/week09-1-hash/README.md): 함수 종속 `X → Y`는 X를 키, Y를 값으로 하는 맵과 같다. 같은 키에 값이 하나만 대응한다.

---

[🏠 데이터베이스](../README.md) · [◀ 11주차](../week11-data-modeling-2/README.md) · [과제 ▶](../assignments/hw2-sql/README.md)
