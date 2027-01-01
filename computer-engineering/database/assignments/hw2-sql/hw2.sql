-- 과제 2: SQL 작성 (마당서점 데이터베이스, Oracle)

-- 1.(5) 박지성이 구매한 도서의 출판사 수
SELECT COUNT(DISTINCT b.publisher) AS 출판사수
FROM   Customer c, Orders o, Book b
WHERE  c.custid = o.custid
  AND  o.bookid = b.bookid
  AND  c.name = '박지성';

-- 1.(6) 박지성이 구매한 도서의 이름, 가격, 정가와 판매가격의 차이
SELECT b.bookname, b.price, b.price - o.saleprice AS difference
FROM   Customer c, Orders o, Book b
WHERE  c.custid = o.custid
  AND  o.bookid = b.bookid
  AND  c.name = '박지성';

-- 1.(7) 박지성이 구매하지 않은 도서의 이름
SELECT bookname
FROM   Book
WHERE  bookid NOT IN (SELECT o.bookid
                      FROM   Orders o, Customer c
                      WHERE  o.custid = c.custid
                        AND  c.name = '박지성');

-- 2.(8) 주문하지 않은 고객의 이름 (부속질의 사용)
SELECT name
FROM   Customer
WHERE  custid NOT IN (SELECT custid FROM Orders);

-- 2.(8) 다른 풀이: NULL에 안전한 NOT EXISTS
SELECT name
FROM   Customer c
WHERE  NOT EXISTS (SELECT * FROM Orders o WHERE o.custid = c.custid);

-- 2.(9) 주문 금액의 총액과 주문의 평균 금액
SELECT SUM(saleprice) AS total, AVG(saleprice) AS average
FROM   Orders;

-- 2.(10) 고객의 이름과 고객별 구매액
SELECT c.name, SUM(o.saleprice) AS total
FROM   Customer c, Orders o
WHERE  c.custid = o.custid
GROUP  BY c.custid, c.name
ORDER  BY c.custid;

-- 2.(10) 주문이 없는 고객까지 포함하는 풀이
SELECT c.name, NVL(SUM(o.saleprice), 0) AS total
FROM   Customer c LEFT OUTER JOIN Orders o ON c.custid = o.custid
GROUP  BY c.custid, c.name
ORDER  BY c.custid;

-- 2.(11) 고객의 이름과 고객이 구매한 도서 목록
SELECT c.name, b.bookname
FROM   Customer c, Orders o, Book b
WHERE  c.custid = o.custid
  AND  o.bookid = b.bookid
ORDER  BY c.custid, o.orderid;

-- 2.(12) 도서의 가격과 판매가격의 차이가 가장 많은 주문
SELECT o.orderid, b.bookname, b.price, o.saleprice, b.price - o.saleprice AS difference
FROM   Book b, Orders o
WHERE  b.bookid = o.bookid
  AND  b.price - o.saleprice = (SELECT MAX(b2.price - o2.saleprice)
                                FROM   Book b2, Orders o2
                                WHERE  b2.bookid = o2.bookid);

-- 2.(13) 도서의 판매액 평균보다 자신의 구매액 평균이 더 높은 고객의 이름
SELECT c.name, AVG(o.saleprice) AS average
FROM   Customer c, Orders o
WHERE  c.custid = o.custid
GROUP  BY c.custid, c.name
HAVING AVG(o.saleprice) > (SELECT AVG(saleprice) FROM Orders);

-- 4.(1) 스칼라 부속질의 (SELECT 절)
SELECT custid, (SELECT address
                FROM   Customer cs
                WHERE  cs.custid = od.custid) "address",
       SUM(saleprice) "total"
FROM   Orders od
GROUP  BY od.custid;

-- 4.(2) 인라인 뷰 (FROM 절)
SELECT cs.name, s
FROM   (SELECT custid, AVG(saleprice) s
        FROM   Orders
        GROUP  BY custid) od, Customer cs
WHERE  cs.custid = od.custid;

-- 4.(3) 중첩질의 (WHERE 절, EXISTS)
SELECT SUM(saleprice) "total"
FROM   Orders od
WHERE  EXISTS (SELECT *
               FROM   Customer cs
               WHERE  custid <= 3 AND cs.custid = od.custid);
