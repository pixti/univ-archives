[🏠 데이터베이스](../../README.md) · [◀ 4주차 부속질의](../../week04-sql-subquery/README.md) · [과제 3 ▶](../hw3-table/README.md)

---

# 과제 2: SQL 작성

> **범위**: Chapter 03-3 연습문제 1번 (5)~(7), 2번 (8)~(13), 4번 (1)~(3)  
> **데이터**: [마당서점 데이터베이스](../../week03-sql-basics-join/3-0-oracle-setup-and-madang-schema.md)  
> **코드**: [hw2.sql](hw2.sql)

실행 결과는 마당서점 예제 데이터를 SQLite에 넣고 질의를 실행하여 확인한 값이다. Oracle 전용 구문은 `NVL`뿐이며, 같은 동작의 함수로 바꾸어 실행하였다.

---

## 1. 질문을 SQL로 바꾸는 순서

![질문에서 필요한 테이블과 조인 찾기](images/01-query-to-tables.svg)

> ⚡ **작성 순서**: ① 출력할 열을 `SELECT`에 쓴다. ② 그 열과 조건의 열을 가진 테이블을 `FROM`에 쓴다. ③ 테이블이 n개이면 조인 조건을 **n − 1개** 쓴다. ④ 나머지 조건을 `AND`로 잇는다. ⑤ "~별"이면 `GROUP BY`, 집계값의 조건이면 `HAVING`을 쓴다.

---

## 2. 연습문제 1번: 고객이 요구하는 질문

### (5) 박지성이 구매한 도서의 출판사 수

```sql
SELECT COUNT(DISTINCT b.publisher) AS 출판사수
FROM   Customer c, Orders o, Book b
WHERE  c.custid = o.custid
  AND  o.bookid = b.bookid
  AND  c.name = '박지성';
```

**결과**: `3` (굿스포츠, 대한미디어, 나무수). 같은 출판사의 책을 여러 권 사도 한 번만 세도록 `DISTINCT`를 쓴다.

### (6) 박지성이 구매한 도서의 이름, 가격, 정가와 판매가격의 차이

```sql
SELECT b.bookname, b.price, b.price - o.saleprice AS difference
FROM   Customer c, Orders o, Book b
WHERE  c.custid = o.custid
  AND  o.bookid = b.bookid
  AND  c.name = '박지성';
```

| bookname | price | difference |
| :--- | ---: | ---: |
| 축구의 역사 | 7000 | 1000 |
| 축구의 이해 | 22000 | 1000 |
| 축구 아는 여자 | 13000 | 1000 |

### (7) 박지성이 구매하지 않은 도서의 이름

```sql
SELECT bookname
FROM   Book
WHERE  bookid NOT IN (SELECT o.bookid
                      FROM   Orders o, Customer c
                      WHERE  o.custid = c.custid
                        AND  c.name = '박지성');
```

**결과**: 골프 바이블, 피겨 교본, 역도 단계별기술, 야구의 추억, 야구를 부탁해, 올림픽 이야기, Olympic Champions (7행)

![부속질의가 실행되는 순서](images/02-not-in-and-max.svg)

> ⚠ **주의**: 조인 조건에 `c.name <> '박지성'`을 쓰면 "다른 고객이 구매한 도서"가 나온다. 아무도 사지 않은 도서가 빠지므로 틀린 답이다. "~하지 않은"은 **전체에서 ~한 것을 빼는** 방식으로 푼다.

---

## 3. 연습문제 2번: 운영자와 경영자가 요구하는 질문

### (8) 주문하지 않은 고객의 이름 (부속질의 사용)

```sql
SELECT name
FROM   Customer
WHERE  custid NOT IN (SELECT custid FROM Orders);
```

**결과**: 박세리

`Orders.custid`에 NULL이 하나라도 있으면 `NOT IN`의 결과는 0행이 된다. `NOT EXISTS`는 NULL의 영향을 받지 않는다.

```sql
SELECT name
FROM   Customer c
WHERE  NOT EXISTS (SELECT * FROM Orders o WHERE o.custid = c.custid);
```

### (9) 주문 금액의 총액과 주문의 평균 금액

```sql
SELECT SUM(saleprice) AS total, AVG(saleprice) AS average
FROM   Orders;
```

**결과**: total `118000`, average `11800`

### (10) 고객의 이름과 고객별 구매액

```sql
SELECT c.name, SUM(o.saleprice) AS total
FROM   Customer c, Orders o
WHERE  c.custid = o.custid
GROUP  BY c.custid, c.name
ORDER  BY c.custid;
```

| name | total |
| :--- | ---: |
| 박지성 | 39000 |
| 김연아 | 15000 |
| 장미란 | 31000 |
| 추신수 | 33000 |

제출한 답은 `GROUP BY Customer.name`이었다. 예제 데이터에서는 결과가 같지만, **동명이인이 있으면 두 고객의 구매액이 합쳐진다**. 기본키 `custid`를 함께 묶어야 한다.

"고객별"을 주문이 없는 고객까지 포함하는 뜻으로 해석하면 외부 조인을 쓴다. 이때 `박세리 0`이 추가된다.

```sql
SELECT c.name, NVL(SUM(o.saleprice), 0) AS total
FROM   Customer c LEFT OUTER JOIN Orders o ON c.custid = o.custid
GROUP  BY c.custid, c.name
ORDER  BY c.custid;
```

### (11) 고객의 이름과 고객이 구매한 도서 목록

```sql
SELECT c.name, b.bookname
FROM   Customer c, Orders o, Book b
WHERE  c.custid = o.custid
  AND  o.bookid = b.bookid
ORDER  BY c.custid, o.orderid;
```

**결과** (10행): 박지성 – 축구의 역사, 축구의 이해, 축구 아는 여자 / 김연아 – 피겨 교본, Olympic Champions / 장미란 – 역도 단계별기술, Olympic Champions, 야구를 부탁해 / 추신수 – 야구의 추억, 야구를 부탁해

### (12) 도서의 가격과 판매가격의 차이가 가장 많은 주문

```sql
SELECT o.orderid, b.bookname, b.price, o.saleprice, b.price - o.saleprice AS difference
FROM   Book b, Orders o
WHERE  b.bookid = o.bookid
  AND  b.price - o.saleprice = (SELECT MAX(b2.price - o2.saleprice)
                                FROM   Book b2, Orders o2
                                WHERE  b2.bookid = o2.bookid);
```

| orderid | bookname | price | saleprice | difference |
| ---: | :--- | ---: | ---: | ---: |
| 9 | Olympic Champions | 13000 | 7000 | 6000 |

### (13) 도서의 판매액 평균보다 자신의 구매액 평균이 더 높은 고객의 이름

```sql
SELECT c.name, AVG(o.saleprice) AS average
FROM   Customer c, Orders o
WHERE  c.custid = o.custid
GROUP  BY c.custid, c.name
HAVING AVG(o.saleprice) > (SELECT AVG(saleprice) FROM Orders);
```

| name | average |
| :--- | ---: |
| 박지성 | 13000 |
| 추신수 | 16500 |

전체 평균 11800은 부속질의로 구한다. 집계 함수의 조건이므로 `WHERE`가 아니라 `HAVING`에 쓴다.

---

## 4. 연습문제 4번: 부속질의 해석

![위치에 따른 부속질의 세 종류](images/03-subquery-positions.svg)

### (1) SELECT 절의 스칼라 부속질의

```sql
SELECT custid, (SELECT address
                FROM   Customer cs
                WHERE  cs.custid = od.custid) "address",
       SUM(saleprice) "total"
FROM   Orders od
GROUP  BY od.custid;
```

**답**: 고객별로 고객번호, 주소, 총 구매액을 구한다. 주문이 있는 고객만 나온다. 부속질의는 바깥쪽 질의의 행마다 값 하나를 반환한다.

### (2) FROM 절의 인라인 뷰

```sql
SELECT cs.name, s
FROM   (SELECT custid, AVG(saleprice) s
        FROM   Orders
        GROUP  BY custid) od, Customer cs
WHERE  cs.custid = od.custid;
```

**답**: 고객의 이름과 고객별 평균 구매액을 구한다. 고객별 평균을 임시 테이블 `od`로 먼저 만든 뒤 `Customer`와 조인한다.

### (3) WHERE 절의 중첩질의 (EXISTS)

```sql
SELECT SUM(saleprice) "total"
FROM   Orders od
WHERE  EXISTS (SELECT *
               FROM   Customer cs
               WHERE  custid <= 3 AND cs.custid = od.custid);
```

**답**: 고객번호가 3 이하인 고객의 총 구매액을 구한다. 결과는 39000 + 15000 + 31000 = `85000`이다.

부속질의 안의 `custid`는 안쪽 테이블 `Customer`의 열로 해석된다. 혼동을 막으려면 `cs.custid <= 3`으로 쓴다. 이 질의는 조건이 `Orders`의 열만으로 표현되므로 다음과 같이 줄일 수 있다.

```sql
SELECT SUM(saleprice) AS total FROM Orders WHERE custid <= 3;
```

---

## 5. 제출 답안 검토

| 문항 | 제출 답안 | 개선 |
| :--- | :--- | :--- |
| 전체 | `Customer.custid = Orders.custid` | 테이블 별칭 `c`, `o`, `b`를 사용하여 짧게 쓴다. |
| (8) | `NOT IN` | NULL이 가능한 열이면 `NOT EXISTS`를 쓴다. |
| (10), (13) | `GROUP BY Customer.name` | `GROUP BY c.custid, c.name` |
| (12) | `SELECT *` | `bookid`가 두 번 나온다. 필요한 열만 쓴다. |

---

[🏠 데이터베이스](../../README.md) · [◀ 4주차 부속질의](../../week04-sql-subquery/README.md) · [과제 3 ▶](../hw3-table/README.md)
