-- 12주차 정규화: 고객주문 릴레이션의 이상 현상, 함수 종속 검사, 분해, 무손실 검사
-- 대상: Oracle SQL

-- 1. 정규화하지 않은 릴레이션 --------------------------------------------
CREATE TABLE 고객주문 (
    고객번호  NUMBER,
    과일ID    CHAR(4),
    과일명    VARCHAR2(20),
    주문수량  NUMBER,
    고객명    VARCHAR2(20),
    주소      VARCHAR2(20),
    PRIMARY KEY (고객번호, 과일ID)
);

INSERT INTO 고객주문 VALUES (1001, 'F001', '사과', 10, '김철수', '대구');
INSERT INTO 고객주문 VALUES (1001, 'F002', '배', 5, '김철수', '대구');
INSERT INTO 고객주문 VALUES (1001, 'F003', '딸기', 20, '김철수', '대구');
INSERT INTO 고객주문 VALUES (1002, 'F001', '사과', 8, '박용하', '용인');
INSERT INTO 고객주문 VALUES (1002, 'F004', '오렌지', 5, '박용하', '용인');
INSERT INTO 고객주문 VALUES (1003, 'F002', '배', 5, '김수빈', '서울');

-- 2. 함수 종속 검사 --------------------------------------------------------
-- 결과가 없으면 현재 데이터는 종속성과 모순되지 않는다
SELECT 고객번호 FROM 고객주문 GROUP BY 고객번호 HAVING COUNT(DISTINCT 고객명) > 1;
SELECT 과일ID FROM 고객주문 GROUP BY 과일ID HAVING COUNT(DISTINCT 과일명) > 1;
-- 과일ID -> 주문수량 은 성립하지 않는다: F001(10, 8)
SELECT 과일ID FROM 고객주문 GROUP BY 과일ID HAVING COUNT(DISTINCT 주문수량) > 1;

-- 3. 분해 ------------------------------------------------------------------
CREATE TABLE 고객 (
    고객번호  NUMBER PRIMARY KEY,
    고객명    VARCHAR2(20),
    주소      VARCHAR2(20)
);

CREATE TABLE 과일 (
    과일ID    CHAR(4) PRIMARY KEY,
    과일명    VARCHAR2(20)
);

CREATE TABLE 주문 (
    고객번호  NUMBER  REFERENCES 고객(고객번호),
    과일ID    CHAR(4) REFERENCES 과일(과일ID),
    주문수량  NUMBER,
    PRIMARY KEY (고객번호, 과일ID)
);

INSERT INTO 고객 SELECT DISTINCT 고객번호, 고객명, 주소 FROM 고객주문;
INSERT INTO 과일 SELECT DISTINCT 과일ID, 과일명 FROM 고객주문;
INSERT INTO 주문 SELECT 고객번호, 과일ID, 주문수량 FROM 고객주문;

-- 4. 무손실 검사: 두 질의 모두 결과가 없어야 한다 ---------------------------
SELECT 고객번호, 과일ID, 과일명, 주문수량, 고객명, 주소 FROM 고객주문
MINUS
SELECT 고객번호, 과일ID, 과일명, 주문수량, 고객명, 주소
FROM   주문 NATURAL JOIN 고객 NATURAL JOIN 과일;

SELECT 고객번호, 과일ID, 과일명, 주문수량, 고객명, 주소
FROM   주문 NATURAL JOIN 고객 NATURAL JOIN 과일
MINUS
SELECT 고객번호, 과일ID, 과일명, 주문수량, 고객명, 주소 FROM 고객주문;

-- 5. 잘못된 분해: 공통 속성(주문수량)이 키가 아니면 가짜 투플이 생긴다 (6행 -> 9행)
SELECT COUNT(*)
FROM   (SELECT DISTINCT 고객번호, 주문수량 FROM 고객주문) a,
       (SELECT DISTINCT 과일ID, 주문수량 FROM 고객주문) b
WHERE  a.주문수량 = b.주문수량;

-- 6. 이상 현상이 사라졌는지 확인 --------------------------------------------
INSERT INTO 고객 VALUES (1004, '이수민', '부산');              -- 주문 없이 고객 등록
UPDATE 고객 SET 주소 = '광주' WHERE 고객번호 = 1001;            -- 한 행만 수정
DELETE FROM 주문 WHERE 고객번호 = 1001;                         -- 고객 정보는 남는다
SELECT * FROM 고객 ORDER BY 고객번호;
