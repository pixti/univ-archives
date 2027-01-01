-- 과제 3: 학과, 교수, 학생, 상담 테이블 생성과 데이터 입력 (Oracle)
-- 다시 실행할 때는 자식 테이블부터 삭제한다
-- DROP TABLE Consult;
-- DROP TABLE Student;
-- DROP TABLE Professor;
-- DROP TABLE Department;

-- 1. 테이블 생성: 부모 테이블부터
CREATE TABLE Department (
    DeptID    NUMBER        CONSTRAINT pk_department PRIMARY KEY,
    DeptName  VARCHAR2(30)  NOT NULL CONSTRAINT uq_department_name UNIQUE,
    Office    VARCHAR2(30)
);

CREATE TABLE Professor (
    ProfID    NUMBER        CONSTRAINT pk_professor PRIMARY KEY,
    ProfName  VARCHAR2(20)  NOT NULL,
    DeptID    NUMBER        NOT NULL CONSTRAINT fk_professor_dept REFERENCES Department(DeptID),
    Lab       VARCHAR2(30)
);

CREATE TABLE Student (
    StuID     NUMBER        CONSTRAINT pk_student PRIMARY KEY,
    StuName   VARCHAR2(20)  NOT NULL,
    DeptID    NUMBER        NOT NULL CONSTRAINT fk_student_dept REFERENCES Department(DeptID),
    Grade     NUMBER(1)     NOT NULL CONSTRAINT ck_student_grade CHECK (Grade BETWEEN 1 AND 4)
);

CREATE TABLE Consult (
    ConID     NUMBER        CONSTRAINT pk_consult PRIMARY KEY,
    StuID     NUMBER        NOT NULL CONSTRAINT fk_consult_student REFERENCES Student(StuID),
    ProfID    NUMBER        NOT NULL CONSTRAINT fk_consult_prof REFERENCES Professor(ProfID),
    ConDate   DATE          DEFAULT SYSDATE NOT NULL
);

-- 2. 데이터 입력: 부모 테이블부터
INSERT INTO Department (DeptID, DeptName, Office) VALUES (10, '컴퓨터공학과', '공학관 101호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (20, '전자공학과', '공학관 201호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (30, '경영학과', '경상관 301호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (40, '디자인학과', '예술관 105호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (50, '기계공학과', '공학관 103호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (60, '국문학과', '인문관 201호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (70, '영문학과', '인문관 202호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (80, '수학교육과', '교육관 401호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (90, '체육학과', '체육관 101호');
INSERT INTO Department (DeptID, DeptName, Office) VALUES (100, '간호학과', '의학관 301호');

INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (101, '김교수', 10, 'A-1');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (102, '이교수', 20, 'B-2');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (103, '박교수', 30, 'C-3');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (104, '최교수', 40, 'D-4');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (105, '정교수', 50, 'E-5');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (106, '한교수', 60, 'F-6');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (107, '오교수', 70, 'G-7');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (108, '윤교수', 80, 'H-8');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (109, '임교수', 90, 'I-9');
INSERT INTO Professor (ProfID, ProfName, DeptID, Lab) VALUES (110, '안교수', 100, 'J-10');

INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202401, '학생1', 10, 1);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202402, '학생2', 20, 2);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202403, '학생3', 30, 3);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202404, '학생4', 40, 4);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202405, '학생5', 50, 1);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202406, '학생6', 60, 2);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202407, '학생7', 70, 3);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202408, '학생8', 80, 4);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202409, '학생9', 90, 1);
INSERT INTO Student (StuID, StuName, DeptID, Grade) VALUES (202410, '학생10', 100, 2);

INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (1, 202401, 101, DATE '2026-04-01');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (2, 202402, 102, DATE '2026-04-02');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (3, 202403, 103, DATE '2026-04-03');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (4, 202404, 104, DATE '2026-04-04');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (5, 202405, 105, DATE '2026-04-05');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (6, 202406, 106, DATE '2026-04-06');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (7, 202407, 107, DATE '2026-04-07');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (8, 202408, 108, DATE '2026-04-08');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (9, 202409, 109, DATE '2026-04-09');
INSERT INTO Consult (ConID, StuID, ProfID, ConDate) VALUES (10, 202410, 110, DATE '2026-04-10');

COMMIT;

-- 3. 확인
SELECT s.StuName, d.DeptName, p.ProfName, c.ConDate
FROM   Consult c
       JOIN Student    s ON c.StuID  = s.StuID
       JOIN Professor  p ON c.ProfID = p.ProfID
       JOIN Department d ON s.DeptID = d.DeptID
ORDER  BY c.ConDate;
