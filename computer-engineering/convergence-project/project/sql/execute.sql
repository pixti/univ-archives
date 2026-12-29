-- ========================================
-- 00. 데이터베이스 선택 (가장 먼저 실행)
-- ========================================

USE crowdfunding_db;


-- ========================================
-- 01. 초기 데이터 및 회원 확인
-- ========================================

SHOW TABLES;

SELECT member_id, login_id, role, name
FROM member;

SELECT project_id, name, target_amount,
       start_date, end_date, approval_status
FROM project;

SELECT reward_id, project_id, name, amount,
       total_quantity, remaining_quantity
FROM reward;

SELECT * FROM funding;

SELECT * FROM review;


-- ========================================
-- 02. C의 신규 프로젝트 등록 확인
-- ========================================

SELECT project_id, maker_id, name,
       target_amount, start_date, end_date,
       approval_status, rejection_reason
FROM project
ORDER BY project_id DESC;


-- 신규 프로젝트 ID를 변수에 저장
-- 프로젝트 등록 직후 1회 실행

SET @pid = (SELECT MAX(project_id) FROM project);

SELECT @pid AS demo_project_id;


-- ========================================
-- 03. C의 리워드 및 이미지 등록 확인
-- ========================================

SELECT reward_id, project_id, name, amount,
       total_quantity, remaining_quantity,
       image_name, image_type,
       OCTET_LENGTH(image_data) AS image_bytes
FROM reward
WHERE project_id = @pid;


-- ========================================
-- 04. B의 거절 / C의 수정 및 재신청 /
--     B의 승인 확인
-- 각 단계가 완료될 때마다 반복 실행
-- ========================================

SELECT *
FROM project
WHERE project_id = @pid;


-- ========================================
-- 05. D의 개인정보 수정 확인
-- ========================================

SELECT member_id, login_id, name, phone, address
FROM member
WHERE login_id = 'supporter1';


-- ========================================
-- 06. D의 좋아요 등록 및 취소 확인
-- ========================================

SELECT *
FROM project_like
WHERE project_id = @pid;


-- ========================================
-- 07. D의 후원 / 중복 후원 / 취소 / 재후원
-- 각 행동 직후 반복 실행
-- ========================================

-- 후원 내역

SELECT funding_id, supporter_id,
       project_id, reward_id,
       quantity, unit_amount,
       quantity * unit_amount AS amount,
       status, funded_at, cancelled_at
FROM funding
WHERE project_id = @pid;


-- 리워드 잔여 수량

SELECT reward_id, name, amount,
       total_quantity, remaining_quantity
FROM reward
WHERE project_id = @pid;


-- 신규 프로젝트 누적 후원 금액 및 달성률

SELECT p.project_id,
       p.name,
       p.target_amount,
       COALESCE(SUM(f.quantity * f.unit_amount), 0)
           AS total_amount,
       ROUND(
           COALESCE(SUM(f.quantity * f.unit_amount), 0)
           * 100.0 / p.target_amount, 2
       ) AS achievement_percent,
       COUNT(f.funding_id) AS supporters
FROM project p
LEFT JOIN funding f
    ON p.project_id = f.project_id
    AND f.status = 'ACTIVE'
WHERE p.project_id = @pid
GROUP BY p.project_id, p.name, p.target_amount;


-- ========================================
-- 08. C의 후원자 및 배송지 조회 검증
-- ========================================

SELECT f.funding_id,
       m.login_id,
       r.name AS reward_name,
       f.quantity,
       f.unit_amount,
       f.delivery_name,
       f.delivery_phone,
       f.delivery_address,
       f.status
FROM funding f
JOIN member m ON f.supporter_id = m.member_id
JOIN reward r ON f.reward_id = r.reward_id
WHERE f.project_id = @pid
  AND f.status = 'ACTIVE';


-- ========================================
-- 09. B의 전체 펀딩 현황 검증
-- ========================================

SELECT
    p.project_id,
    p.name,
    p.target_amount,
    COALESCE(f.total_amount, 0) AS total_amount,
    ROUND(
        COALESCE(f.total_amount, 0)
        * 100.0 / p.target_amount, 2
    ) AS achievement_percent,
    COALESCE(f.supporters, 0) AS supporters,
    p.start_date,
    p.end_date,
    p.approval_status,
    CASE
        WHEN p.approval_status != 'APPROVED' THEN '-'
        WHEN p.start_date > CURRENT_DATE THEN 'UPCOMING'
        WHEN p.end_date >= CURRENT_DATE THEN 'ONGOING'
        WHEN COALESCE(f.total_amount, 0)
             >= p.target_amount THEN 'SUCCESS'
        ELSE 'FAILED'
    END AS funding_result
FROM project p
LEFT JOIN (
    SELECT project_id,
           SUM(quantity * unit_amount) AS total_amount,
           COUNT(*) AS supporters
    FROM funding
    WHERE status = 'ACTIVE'
    GROUP BY project_id
) f ON p.project_id = f.project_id
ORDER BY p.project_id;


-- ========================================
-- 10. 펀딩 성공 및 실패 확인
-- 프로젝트 2: 성공
-- 프로젝트 3: 실패
-- ========================================

SELECT
    p.project_id,
    p.name,
    p.target_amount,
    p.start_date,
    p.end_date,
    COALESCE(SUM(f.quantity * f.unit_amount), 0)
        AS total_amount,
    CASE
        WHEN p.approval_status != 'APPROVED' THEN '-'
        WHEN p.start_date > CURRENT_DATE THEN 'UPCOMING'
        WHEN p.end_date >= CURRENT_DATE THEN 'ONGOING'
        WHEN COALESCE(SUM(f.quantity * f.unit_amount), 0)
             >= p.target_amount THEN 'SUCCESS'
        ELSE 'FAILED'
    END AS funding_result
FROM project p
LEFT JOIN funding f
    ON p.project_id = f.project_id
    AND f.status = 'ACTIVE'
WHERE p.project_id IN (2, 3)
GROUP BY p.project_id, p.name, p.target_amount,
         p.start_date, p.end_date, p.approval_status;


-- ========================================
-- 11. D의 리뷰 및 별점 작성 확인
-- ========================================

SELECT
    v.review_id,
    f.project_id,
    m.login_id,
    m.name AS reviewer,
    r.name AS reward_name,
    v.rating,
    v.content,
    v.created_at
FROM review v
JOIN funding f ON v.funding_id = f.funding_id
JOIN member m ON f.supporter_id = m.member_id
JOIN reward r ON f.reward_id = r.reward_id
ORDER BY v.created_at DESC;


-- ========================================
-- 12. 동시성 검사 직전 확인
-- 프로젝트 5 / 리워드 52
-- ========================================

SELECT *
FROM project
WHERE project_id = 5;


-- 잔여 수량 1개인지 확인

SELECT reward_id, name, amount,
       total_quantity, remaining_quantity
FROM reward
WHERE reward_id = 52;


-- 두 서포터의 기존 유효 후원 확인
-- 결과가 없어야 정상

SELECT f.funding_id, m.login_id, m.name,
       f.project_id, f.reward_id, f.status
FROM funding f
JOIN member m ON f.supporter_id = m.member_id
WHERE f.project_id = 5
  AND m.login_id IN ('supporter1', 'supporter6')
  AND f.status = 'ACTIVE';


-- ========================================
-- 13. 동시성 검사 직후 확인
-- ========================================

-- 잔여 수량 확인

SELECT reward_id, name, amount,
       total_quantity, remaining_quantity
FROM reward
WHERE reward_id = 52;


-- 후원에 성공한 사람 확인

SELECT f.funding_id,
       m.login_id,
       m.name,
       f.project_id,
       f.reward_id,
       f.quantity,
       f.unit_amount,
       f.status
FROM funding f
JOIN member m ON f.supporter_id = m.member_id
WHERE f.reward_id = 52;


-- ========================================
-- 14. 동시성 검사 최종 종합 결과
-- ========================================

SELECT
    r.reward_id,
    r.name,
    r.total_quantity,
    r.remaining_quantity,
    COUNT(f.funding_id) AS active_fundings,
    COALESCE(SUM(f.quantity), 0) AS sold_quantity,
    COALESCE(SUM(f.quantity * f.unit_amount), 0)
        AS funded_amount
FROM reward r
LEFT JOIN funding f
    ON r.reward_id = f.reward_id
    AND f.status = 'ACTIVE'
WHERE r.reward_id = 52
GROUP BY r.reward_id, r.name,
         r.total_quantity, r.remaining_quantity;