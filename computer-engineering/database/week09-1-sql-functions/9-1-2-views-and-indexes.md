[🏠 데이터베이스](../README.md) · [◀ 9-1-1. 내장 함수와 ROWNUM](./9-1-1-builtin-functions-and-rownum.md) · [9-2주차 ▶](../week09-2-db-programming/README.md)

---

# 9-1-2. 뷰(View)와 인덱스(Index)

---

## 1. 뷰(View)

### 1.1 뷰의 필요성과 정의

데이터베이스는 조직 전체가 사용하는 데이터를 한 곳에 **모아 저장하고 공유**한다. 그러다 보니 개별 사용자나 부서 입장에서는 자신에게 불필요하거나 접근해서는 안 되는 민감한 컬럼·행까지 테이블에 함께 들어 있을 수 있다. 이를 해결하기 위해 **각 사용자 관점에서 필요한 데이터만 추려 테이블처럼 다루도록 제공하는 객체**가 바로 **뷰(View)**다.

- **가상 테이블(Virtual Table)**: 실제 데이터를 디스크에 별도로 복사해 저장하지 않고, **`SELECT` 정의문만 시스템 카탈로그에 저장**한다.
- **결과 유지(Persistence)**: 일반 `SELECT ... FROM ... WHERE` 질의의 결과 테이블은 한 번 출력되고 사라지지만, 뷰는 그 정의를 DBMS가 **유지**하므로 이후 일반 테이블처럼 계속 `FROM` 절에서 재사용할 수 있다.
- **동적 실행**: 사용자가 뷰에 질의를 요청하면, DBMS는 시스템 카탈로그의 뷰 정의를 참조해 기반 테이블에 대한 질의로 변환·실행한 뒤 결과를 반환한다.
- **중첩 정의 가능**: 주로 기반 테이블(Base Table)로부터 정의되지만, **기존에 만들어 둔 다른 뷰를 기반으로 새로운 뷰를 정의**할 수도 있다(관리자가 큰 원본 테이블에서 1차 뷰를 만들고, 담당자가 그 위에서 다시 작은 뷰를 구성).

![뷰의 가상 테이블 생성 원리: 프로젝트, 셀렉트, 조인 연산](./images/view-virtual-table-types.svg)

### 1.2 뷰의 3대 장점과 특징

| 구분 | 항목 | 상세 내용 |
| :--- | :--- | :--- |
| **장점** | **편리성 및 재사용성** | 여러 테이블을 조인하거나 집계하는 복잡한 질의를 미리 뷰로 정의해 두면, 이후에는 단순한 `SELECT * FROM 뷰이름`으로 재사용 가능 |
| | **보안성** | 주민등록번호·급여·건강 정보 등 민감한 컬럼을 제외한 뷰를 생성하고, 일반 사용자에게는 원본 테이블 대신 뷰의 조회 권한만 부여 |
| | **논리적 데이터 독립성** | 기반 테이블의 스키마가 변경되어도 뷰 정의만 조정하면 기존 응용프로그램의 코드를 수정하지 않아도 됨<br>• **교안 예시**: 기존 `Book` 테이블을 `Book_1(bookid, bookname, publisher)`와 `Book_2(bookid, price)`로 분할하면 기존 응용이 깨지지만, 두 테이블을 합친 **Join View**를 `Book` 이름으로 제공하면 기존 응용이 영향을 받지 않음<br>• **강의 노트 보충**: 뷰가 원본 테이블 `(A, B, C, D)` 중 `A, B`만 보고 있다면, 원본에 `E` 컬럼을 추가하거나 `D`를 삭제해도 뷰는 영향을 받지 않음 (단, 참조 중인 `A`나 `B`를 변경·삭제하면 영향 발생) |
| **특징** | **실시간 반영** | 실제 데이터를 복사하지 않으므로 원본 테이블 값이 변하면 뷰 조회 결과도 즉시 함께 변함 |
| | **인덱스 제약** | 일반 뷰 자체에는 독립적인 인덱스를 생성하기 어려움 (기반 테이블의 인덱스를 활용) |
| | **갱신 제약** | 삽입(`INSERT`), 삭제(`DELETE`), 갱신(`UPDATE`) 연산에 엄격한 제약이 따름 → **조회용(Read Only) 사용 권장** |

---

### 1.3 뷰의 생성 문법과 5가지 유형

```sql
CREATE [OR REPLACE] VIEW 뷰이름 [(컬럼이름1, 컬럼이름2, ...)]
AS <SELECT 문>;
```

- **`OR REPLACE`**: 동일 이름의 뷰가 없으면 새로 생성하고, 이미 존재하면 **기존 뷰 정의를 덮어쓰기(갱신)**한다.

| 유형 | 생성 연산 | 설명 |
| :---: | :--- | :--- |
| **① 수직 뷰** | Projection (`SELECT` 컬럼 선택) | 기반 테이블의 특정 **컬럼**들로만 구성 |
| **② 수평 뷰** | Selection (`WHERE` 행 필터) | 기반 테이블의 특정 조건을 만족하는 **행**들로만 구성 |
| **③ 수직/수평 뷰** | ① + ② 결합 | 특정 컬럼 + 특정 조건 행을 동시에 추출 |
| **④ 그룹 뷰** | `GROUP BY` + 집계 함수 | 기반 테이블의 **요약 정보**를 그룹별 1행으로 제공 |
| **⑤ 조인 뷰** | 다중 테이블 `JOIN` | 여러 기반 테이블을 조인해 하나의 테이블처럼 제공 |

#### ① 수직 뷰 (Vertical View)

```sql
CREATE VIEW V_Order
AS SELECT orderid, custid, saleprice
   FROM NewOrders;

-- 생성된 뷰를 이용한 질의
SELECT custid, SUM(saleprice)
FROM V_Order
GROUP BY custid;
```

| CUSTID | SUM(SALEPRICE) |
| :---: | :---: |
| 1 | 39000 |
| 2 | 15000 |
| 3 | 25000 |
| 4 | 33000 |

#### ② 수평 뷰 (Horizontal View — 질의 4-20)

```sql
-- [질의 4-20] 주소에 '대한민국'을 포함하는 고객들로 구성된 뷰를 만들고 조회하시오.
CREATE VIEW H_Customer
AS SELECT *
   FROM NewCustomer
   WHERE address LIKE '%대한민국%';

SELECT name, phone
FROM H_Customer;
```

| NAME | PHONE |
| :--- | :--- |
| 김연아 | `000-6000-0001` |
| 장미란 | `000-7000-0001` |
| 박세리 | `(null)` |

#### ③ 수직/수평 뷰 및 뷰 질의 실행 3단계 (교안 28~29p)

```sql
CREATE VIEW HV_Book
AS SELECT bookid, bookname, publisher
   FROM NewBook
   WHERE price > 10000;

SELECT bookid, bookname
FROM HV_Book
WHERE publisher LIKE '나무수';
-- 결과: 2 | 축구 아는 여자
```

위 질의가 실행될 때 DBMS는 내부적으로 다음 **3단계**를 거쳐 기반 테이블 질의로 변환한다.
1. **뷰 정의 검색**: 시스템 카탈로그로부터 `HV_Book`의 `SELECT` 정의문을 검색한다.
2. **권한 검사**: 기반 테이블(`NewBook`)에 대한 접근 권한을 검사한다.
3. **질의 변환(Query Rewrite)**: 뷰 정의의 `WHERE price > 10000`과 사용자 질의의 `WHERE publisher LIKE '나무수'`를 `AND`로 병합해 기반 테이블 질의로 실행한다.

#### ④ 그룹 뷰 (Group View — 교안 30p)

```sql
CREATE VIEW Order_Summary (ID, 총액, 평균)
AS SELECT custid, SUM(saleprice), AVG(saleprice)
   FROM NewOrders
   GROUP BY custid;

SELECT * FROM Order_Summary;
```

> ⚠ **주의**: SQL에서는 집계 함수를 `MIN(AVG(amount))`처럼 직접 중첩해 사용할 수 없다(단, 오라클 `GROUP BY` 특수 문법 제외). 그룹 뷰를 이용하면 `SELECT MIN(평균) FROM Order_Summary;`처럼 **집계 결과에 대해 2차 집계**를 깔끔하게 수행할 수 있다. 또한 집계 식 컬럼에는 뷰 정의 시 반드시 **컬럼 별칭**(`ID, 총액, 평균` 또는 `AS` 별칭)을 지정해야 한다.

#### ⑤ 조인 뷰 (Join View — 질의 4-21)

```sql
-- [질의 4-21] NewOrders 테이블에 고객이름과 도서이름을 바로 확인할 수 있는 뷰 생성
CREATE VIEW Order_Report (orderid, name, bookname, saleprice, orderdate)
AS SELECT od.orderid, cs.name, bk.bookname, od.saleprice, od.orderdate
   FROM NewOrders od, NewCustomer cs, NewBook bk
   WHERE od.custid = cs.custid AND od.bookid = bk.bookid;

-- '김연아' 고객이 구입한 도서의 주문번호, 도서이름, 주문액 검색
SELECT orderid, bookname, saleprice
FROM Order_Report
WHERE name = '김연아';
-- 결과: (3, 피겨 교본, 8000), (9, Olympic Champions, 7000)
```

> 💡 **참고**: 교안 31p 슬라이드의 뷰 컬럼 목록에는 `slaeprice` 오타가 있으므로, 실제 SQL Developer 실습 시에는 위와 같이 `saleprice`로 철자를 맞춰야 아래 `SELECT ... saleprice` 질의가 오류 없이 실행된다.

---

### 1.4 ★ 뷰를 통한 기반 테이블 변경(삽입·삭제·갱신)과 제약 조건

뷰에 대한 검색(`SELECT`)은 제한 없이 가능하지만, **뷰를 통한 데이터 변경(`INSERT`, `UPDATE`, `DELETE`)**은 매우 제한적이다. 변경이 가능한 경우라 하더라도 실무에서는 **뷰를 조회용(Read Only)으로만 사용하는 것이 원칙**이다.

#### 갱신 가능의 2대 기본 원칙
1. **일대일 행 대응**: 뷰의 한 행이 기반 테이블의 특정 한 행과 정확히 `1:1` 대응되어야 한다.
2. **일대일 컬럼 대응**: 뷰의 한 컬럼이 기반 테이블의 한 컬럼과 정확히 `1:1` 대응되어야 하며, 기반 테이블의 모든 도메인·제약조건을 만족해야 한다.

#### ★ 핵심 원리: "뷰는 연산 과정이 아닌 연산 결과 '값'만 가진다"
> 예를 들어 원본 테이블 가격이 `[100, 200, 300, 400]`이고, 뷰가 "200원 이하이면 100원을 더하라"는 수식으로 `[200, 300, 300, 400]`을 보여 준다고 하자.  
> 이때 사용자가 뷰의 `300`을 수정하려 해도, 그 `300`이 **원본 `200 + 100`으로 계산된 행인지 원래 `300`이던 행인지 역추적해 특정할 수 없다.** 마찬가지로 `DISTINCT`, `GROUP BY`, `JOIN`, 상관 서브쿼리가 들어가면 원본의 어떤 튜플을 고쳐야 하는지 모호해지므로 DBMS가 갱신을 원천 차단한다.

![뷰 질의 실행 변환 절차 및 뷰 갱신 불가 핵심 원인](./images/view-query-rewrite-and-update-rules.svg)

#### 갱신 가능한 뷰 조건 vs 갱신 불가능한 뷰 (교안 33p Note)

| 갱신이 가능하려면 (모두 만족) | 갱신이 불가능한 뷰 (하나라도 해당 시 불가) |
| :--- | :--- |
| `SELECT` 절에 기반 테이블의 **기본키(PK)** 및 모든 **`NOT NULL` 컬럼** 포함 (미포함 컬럼은 `NULL` 허용이어야 함) | 기반 테이블의 기본키를 포함하지 않거나, **뷰에 포함되지 않은 기반 테이블 열이 `NOT NULL`**인 경우 (예: 교안 34p `NewOrders`의 `bookid NOT NULL` 누락 `View_Orders`에 `INSERT` 시도 → 실패!) |
| `SELECT` 절에 **순수 컬럼 이름**만 사용 | **집계 함수(`SUM`, `AVG` 등), 수식(`price * 1.1`), 컬럼 함수** 계산 결과를 포함하는 뷰 |
| `SELECT` 절에 `DISTINCT` 미사용 | **`DISTINCT`** 키워드를 적용한 뷰 |
| `FROM` 절에 **단일 테이블**만 사용 | **다수의 기반 테이블을 조인**해 생성된 조인 뷰 |
| `GROUP BY` 미사용 | **`GROUP BY`** 절을 적용한 그룹 뷰 |
| `WHERE` 절에 서브쿼리 미사용 | `WHERE` 절에 서브쿼리(특히 상관 서브쿼리)가 포함된 뷰 |

---

### 1.5 뷰 갱신 검사 (`WITH CHECK OPTION`)와 뷰 삭제

#### `WITH CHECK OPTION` (교안 35p)
뷰 정의 조건(`WHERE` 절)을 모두 만족하는 일반 갱신 가능 뷰라도, **뷰의 `WHERE` 조건에 어긋나는 행을 뷰를 통해 `INSERT`/`UPDATE`하는 모순**이 발생할 수 있다. `WITH CHECK OPTION`을 붙이면 뷰 정의의 `WHERE` 조건을 위반하는 변경 연산을 DBMS가 거부한다.

```sql
CREATE VIEW ExpensiveBook
AS SELECT *
   FROM Book
   WHERE price >= 20000
WITH CHECK OPTION;

-- ✅ 성공: price = 25000 >= 20000 (뷰의 WHERE 조건 만족)
INSERT INTO ExpensiveBook VALUES (113, '홍길동전', '나무수', 25000);

-- ❌ 실패: price = 15000 < 20000 (뷰의 WHERE 조건 불만족 → ORA-01402 오류로 거부!)
INSERT INTO ExpensiveBook VALUES (114, '홍길동전', '나무수', 15000);
```

#### 뷰 삭제 (`DROP VIEW` — 교안 36p)

```sql
DROP VIEW 뷰이름 [CASCADE | RESTRICT];

-- 예
DROP VIEW ExpensiveBook;
```

- **`CASCADE`**: 삭제할 뷰에 의존하는 모든 하위 뷰(중첩 뷰 등)까지 함께 삭제한다.
- **`RESTRICT`**: 삭제할 뷰에 의존하는 다른 뷰가 하나라도 존재하면 삭제를 거부한다(의존 뷰가 없을 때만 삭제).

> 💡 **참고**: 오라클에서는 표준 SQL의 `CASCADE | RESTRICT` 대신 `DROP VIEW 뷰이름 [CASCADE CONSTRAINTS];` 형태를 사용하며, 뷰를 삭제해도 **기반 테이블의 실제 데이터는 삭제되지 않는다**.

---

## 2. 인덱스(Index)

### 2.1 인덱스의 개념과 필요성

**인덱스(Index)**는 책 뒷면의 색인(찾아보기)이나 사전처럼 **방대한 데이터에서 원하는 튜플을 빠르게 검색하기 위해 만든 별도의 자료구조**다.

- **대상 쿼리**: `SELECT` 쿼리의 **`WHERE` 절 조건식 및 `JOIN` 조건식** 검색 속도를 비약적으로 향상시킨다(`INSERT`, `DELETE`, `UPDATE` 자체의 속도를 높이는 것이 아니라 오히려 인덱스 갱신 부담이 추가됨).
- **근본 목적 — 디스크 접근 횟수(Disk I/O) 감소**:
  - **인덱스 없음**: 모든 데이터 블록을 HDD/SSD에서 메모리로 로드한 뒤 순차 검색 (**Full Table Scan**).
  - **인덱스 있음**: 인덱스에서 찾은 주소(ROWID)를 이용해 **해당 데이터가 들어 있는 디스크 블록만** 메모리로 로드.
- **내부 자료구조 — B-tree (Balanced Tree / B+ tree)**:
  - 대부분의 DBMS는 균형 트리인 **B-tree(실제 구현은 리프가 연결된 B+ tree)** 기반 인덱스를 지원한다.
  - **핵심 장점**: 루트 노드에서 모든 리프 노드까지의 탐색 깊이(높이)가 동일하므로, 어떤 키를 검색하든 **항상 일정 수준의 빠른 검색 시간 $O(\log N)$을 보장**한다.

> 🔗 **자료구조 과목 연계**: B-tree의 노드 분할·병합 원리와 리프 노드 연결 리스트를 통한 범위 탐색(B+ tree)의 수학적 구조는 다음 문서에서 자세히 확인할 수 있다.
> - [7-3. 다원 탐색 트리, 2-3 트리와 B-트리](../../data-structures/week07-balanced-search-tree/7-3-multiway-2-3-and-b-tree.md)
> - [7-4. B+ 트리](../../data-structures/week07-balanced-search-tree/7-4-b-plus-tree.md)

---

### 2.2 자료 검색 방법 3단계 비교 (교안 38~40p)

원본 테이블은 데이터가 삽입되는 순서대로 쌓이므로 기본적으로 **정렬되어 있지 않다**. 여기서 이름이 `'류용신'`인 튜플을 찾는 3가지 접근법은 다음과 같다.

![자료 검색 방법 3단계: 순차 탐색, 이진 탐색, 인덱스 파일](./images/index-search-methods-comparison.svg)

| 검색 방식 | 원리 | 시간 복잡도 | 장단점 |
| :--- | :--- | :---: | :--- |
| **1. 순차 탐색** (Sequential Search) | 첫 번째 튜플부터 끝까지 차례로 비교 | $O(N)$ | 단순하지만 최악의 경우 10만 건 전체를 스캔해야 하므로 매우 느림 |
| **2. 이진 탐색** (Binary Search) | 비교 대상 컬럼 기준으로 **원본 테이블 전체를 정렬** 유지 후 반씩 분할 탐색 | $O(\log_2 N)$ | 검색은 빠르나, 튜플 수가 많아질수록 삽입·삭제마다 **원본 테이블 전체의 정렬을 유지하는 비용이 막대**해 비현실적 |
| **3. 인덱스 파일 이용** (Index) | 원본 테이블은 비정렬 상태로 두고, **검색 기준 컬럼 + 원본 주소(링크/ROWID)**만 별도 파일에 떼어내 정렬(B-tree) | $O(\log_B N)$ | 인덱스 크기가 원본보다 훨씬 작아 정렬 유지 비용이 적고, 찾은 주소로 원본 튜플에 즉시 점프 가능 |

---

### 2.3 인덱스의 특징, 장단점 및 ★ 생성 기준

#### 특징과 장단점 (교안 41, 43p)
- 테이블의 **1개 이상 컬럼**(단일 인덱스 / 복합 인덱스)으로 생성하며, 저장된 값들은 원본 테이블의 부분집합이다.
- **장점**: 방대한 데이터 검색 시 디스크 I/O를 줄여 검색 속도 대폭 향상.
- **단점**: ① 별도의 추가 저장 공간 필요, ② 인덱스가 많을수록 서버 관리 부담 증가, ③ 원본 테이블에 `INSERT`/`UPDATE`/`DELETE` 발생 시 **인덱스도 함께 최신화**해야 하므로 쓰기 성능 저하.

#### ★ 인덱스 생성이 필요한 경우 vs 불필요한 경우 (교안 42p 핵심!)

> ★ **강의 핵심 공식**: 인덱스는 **`① 자주 사용되는 컬럼`** + **`② 낮은 선택도(Selectivity)`** 조건을 만족할 때 만든다!
> - **낮은 선택도(Low Selectivity)**란 **컬럼 값의 중복이 거의 없어**, 특정 값으로 검색했을 때 선택되는 행의 비율($\text{선택 행 수} / \text{전체 행 수}$)이 매우 작다는 뜻이다.
>   - ✅ **이름, 주민번호, 학번, 도서번호**: 중복이 거의 없음(낮은 선택도) → 인덱스 효과 탁월!
>   - ❌ **성별(`M`/`F`), 여부(`Y`/`N`)**: 도메인이 작아 중복이 매우 많음(높은 선택도, ~50%) → 인덱스 비효율!

| 인덱스 생성이 **필요한 경우** (✅) | 인덱스 생성이 **불필요한 경우** (❌) |
| :--- | :--- |
| **기본키(PK)와 외래키(FK)** (대부분의 DBMS는 PK에 자동 생성) | **`INSERT`/`UPDATE`/`DELETE` 갱신이 매우 빈번한** 테이블 열 |
| `WHERE` 절 조건식 및 **`JOIN` 조건식에 자주 사용**되는 열 | **집계 함수·내장 함수를 적용해 열 값을 변형**해 검색하는 경우 (인덱스 무력화) |
| 하나의 테이블당 **3~5개** 수준으로 적절히 유지 | **`성별`처럼 도메인이 작아 선택도(Selectivity)가 높은** 열 |
| 가변길이 문자·실수·날짜형보다 **정수형, 고정길이 문자형** 열 | **테이블의 전체 행 개수가 매우 적은** 경우 (Full Scan이 더 빠름) |
| `ORDER BY`나 `GROUP BY` 절에 자주 사용되는 열 | 단일 값 검색 결과가 **전체 튜플의 10~15%를 초과**하거나, 넓은 범위 검색을 하는 경우 |

---

### 2.4 인덱스 생성 · 확인 · 삭제 · 이름 변경 · 재구성 (교안 44~49p)

#### ① 인덱스 생성 (`CREATE [UNIQUE] INDEX`)

```sql
CREATE [UNIQUE] INDEX 인덱스이름
ON 테이블이름 (컬럼1 [ASC | DESC] [, 컬럼2 [ASC | DESC], ...]);
```

- **`UNIQUE` 인덱스**: 주민등록번호처럼 **중복을 절대 허용하지 않는** 컬럼에 지정한다. 중복 값 입력 시 무결성 오류가 발생하며, 변경마다 중복 검사를 수행해 일반 인덱스보다 쓰기 속도가 느리므로 꼭 필요할 때만 사용한다.

```sql
-- [질의 4-24] Book 테이블의 bookname 열을 대상으로 인덱스 ix_Book을 생성하시오.
CREATE INDEX ix_Book ON Book (bookname);
-- 출력: Index IX_BOOK이(가) 생성되었습니다.

-- [질의 4-25] Book 테이블의 publisher, price 열을 대상으로 복합 인덱스 ix_Book2를 생성하시오.
CREATE INDEX ix_Book2 ON Book (publisher, price);
-- 출력: Index IX_BOOK2이(가) 생성되었습니다.
```

> 💡 **생성된 인덱스 확인 (SQL Developer)**: 접속 트리 → `인덱스` 폴더를 열면 사용자가 `CREATE INDEX`로 만든 `IX_BOOK`, `IX_BOOK2`와 함께, **기본키(PK) 제약 조건 생성 시 오라클이 자동으로 만든 시스템 인덱스(`SYS_C008220` 등)**가 함께 표시된다.

#### ② 인덱스 삭제 및 수정 제약 (`DROP INDEX`)

```sql
-- [질의 4-27] 인덱스 ix_Book을 삭제하시오.
DROP INDEX ix_Book;
-- 출력: Index IX_BOOK이(가) 삭제되었습니다.
```

- **인덱스 컬럼 수정 불가**: 오라클은 기존 인덱스의 대상 컬럼을 추가·제거하거나 순서를 직접 변경하는 `ALTER` 구문을 지원하지 않는다. 컬럼 구성을 바꾸려면 반드시 **`DROP INDEX` 후 `CREATE INDEX`로 재생성**해야 한다.

#### ③ 인덱스 이름 변경 (`ALTER INDEX ... RENAME TO`)

```sql
-- 인덱스 ix_Book을 ix_Book_new로 변경하시오.
ALTER INDEX ix_Book RENAME TO ix_Book_new;
-- 출력: Index IX_BOOK이(가) 변경되었습니다.
```

#### ④ 인덱스 재구성 (`ALTER INDEX ... REBUILD` — 질의 4-26)

데이터의 삽입·삭제·수정이 반복되면 원본 테이블과 함께 인덱스도 갱신되지만, DBMS는 매번 인덱스 트리 전체를 완벽히 재균형(Rebalancing)하지는 않는다. 특정 구간에 값이 집중 입력·삭제되면 원래의 균형 트리(Balanced Tree)가 **한쪽으로 기울어지는 편향 현상(인덱스 밸런스 문제)**이 생겨 검색 속도가 저하된다. 이때 `REBUILD`로 트리를 다시 균형 잡힌 모양으로 재구성한다.

```sql
-- [질의 4-26] 인덱스 ix_Book을 재구성(재생성)하시오.
ALTER INDEX ix_Book REBUILD;
-- 출력: Index IX_BOOK이(가) 변경되었습니다.
```

![B-tree 인덱스 탐색 구조, Full Table Scan vs Index Range Scan 및 REBUILD 재구성](./images/btree-index-and-rebuild.svg)

---

## 3. 교안 연습문제 풀이

### 연습문제 16 (교안 50p): 마당서점 데이터베이스 인덱스 및 실행 계획 비교

다음 5단계를 수행하고, 인덱스 생성 전·후의 실행 계획(`Explain Plan`) 차이를 비교하시오.

1. `SELECT name FROM Customer WHERE name LIKE '박세리';` 를 수행한다.
2. SQL Developer에서 `[F10]` 키를 눌러 `[계획 설명]` 탭의 실행 계획을 확인한다.
3. `Customer` 테이블의 `name` 컬럼에 인덱스를 생성하고 (1)번 질의를 다시 수행해 실행 계획을 확인한다.
4. 두 가지 실행 계획을 비교한다.
5. (3)번에서 생성한 인덱스를 삭제한다.

<details>
<summary>정답 SQL 및 실행 계획 비교 해설 보기</summary>

#### 1) 실행 SQL 스크립트

```sql
-- (1) 인덱스 생성 전 조회 + [F10] 실행 계획 확인
SELECT name FROM Customer WHERE name LIKE '박세리';

-- (3) Customer.name 컬럼에 인덱스 생성
CREATE INDEX ix_Customer_name ON Customer (name);

-- 인덱스 생성 후 동일 질의 재실행 + [F10] 실행 계획 확인
SELECT name FROM Customer WHERE name LIKE '박세리';

-- (5) 실습용 인덱스 삭제
DROP INDEX ix_Customer_name;
```

#### 2) 실행 계획 (`[F10]` 계획 설명) 비교 분석

| 구분 | 인덱스 생성 **전** (2단계) | 인덱스 생성 **후** (3단계) |
| :--- | :--- | :--- |
| **OPERATION / OPTIONS** | `TABLE ACCESS (FULL)` | `INDEX (RANGE SCAN)` |
| **OBJECT_NAME** | `CUSTOMER` | `IX_CUSTOMER_NAME` |
| **탐색 방식** | `Customer` 테이블의 모든 블록을 처음부터 끝까지 순차 스캔 (**Full Table Scan**) | 정렬된 B-tree 인덱스(`IX_CUSTOMER_NAME`)에서 `'박세리'` 범위만 탐색 (**Index Range Scan**). 조회 컬럼이 `name` 하나뿐이므로 테이블 재접근 없이 인덱스만으로 결과 반환(Covering Index 효과)! |
| **비용(COST) 변화** | 테이블 크기에 비례해 증가 (마당서점처럼 5행 소규모 테이블에서는 Cost=3 수준) | 대용량 테이블(수십만~수백만 행)일수록 Cost가 극적으로 감소 (예: Cost=1) |

> ⚠ **주의 (`LIKE`와 인덱스 사용 조건)**:  
> `WHERE name LIKE '박세리'` 또는 `WHERE name LIKE '박%'`처럼 **앞부분이 고정된 패턴**은 정렬된 인덱스를 활용할 수 있다(`INDEX RANGE SCAN`). 반면 **`WHERE name LIKE '%세리'`**처럼 와일드카드 `%`가 맨 앞에 오면 정렬 순서를 이용할 수 없어 인덱스가 있어도 `TABLE ACCESS FULL`로 동작한다.

</details>

---

[🏠 데이터베이스](../README.md) · [◀ 9-1-1. 내장 함수와 ROWNUM](./9-1-1-builtin-functions-and-rownum.md) · [9-2주차 ▶](../week09-2-db-programming/README.md)
