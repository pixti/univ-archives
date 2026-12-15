USE crowdfunding_db;


-- 종료할 프로젝트 번호 지정
-- 7은 신규 프로젝트 예상 ID

SET @finish_id = 7;


-- 변경 전 프로젝트 정보 확인

SELECT project_id, name, target_amount,
       start_date, end_date, approval_status
FROM project
WHERE project_id = @finish_id;


-- 기존 종료일 저장

SET @old_end_date = (
    SELECT end_date
    FROM project
    WHERE project_id = @finish_id
);


-- 펀딩 종료일을 어제로 변경
-- 이 쿼리만 실제 데이터를 수정함

UPDATE project
SET end_date = DATE_SUB(CURRENT_DATE, INTERVAL 1 DAY)
WHERE project_id = @finish_id
  AND approval_status = 'APPROVED'
  AND start_date < CURRENT_DATE
  AND end_date >= CURRENT_DATE;


-- 변경된 종료일 확인

SELECT project_id, name, start_date, end_date
FROM project
WHERE project_id = @finish_id;


-- 필요시 기존 종료일 복구

UPDATE project
SET end_date = @old_end_date
WHERE project_id = @finish_id
  AND @old_end_date IS NOT NULL;