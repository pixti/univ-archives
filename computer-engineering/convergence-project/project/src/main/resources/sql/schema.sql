-- 테이블 생성
-- 이 파일은 DatabaseInitializer가 세미콜론(;) 단위로 나누어 실행한다.
-- 주석은 반드시 줄 맨 앞에 '--'로 시작하는 한 줄 주석만 사용한다 (줄 끝 주석 사용 금지).
-- 회원: 메이커(MAKER), 서포터(SUPPORTER), 관리자(ADMIN). 로그인 아이디는 중복 불가.
CREATE TABLE IF NOT EXISTS `member` (
    `member_id` BIGINT NOT NULL AUTO_INCREMENT,
    `login_id` VARCHAR(50) NOT NULL,
    `password` VARCHAR(100) NOT NULL,
    `role` VARCHAR(20) NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `phone` VARCHAR(30) NOT NULL,
    `address` VARCHAR(500) NOT NULL,
    PRIMARY KEY (`member_id`),
    CONSTRAINT `uq_member_login_id` UNIQUE (`login_id`),
    CONSTRAINT `ck_member_role` CHECK (`role` IN ('MAKER', 'SUPPORTER', 'ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 카테고리: 사전 데이터로만 입력한다 (1 테크, 2 리빙).
CREATE TABLE IF NOT EXISTS `category` (
    `category_id` BIGINT NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    PRIMARY KEY (`category_id`),
    CONSTRAINT `uq_category_name` UNIQUE (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 프로젝트: 승인 상태 DRAFT(작성 중) -> PENDING(승인 대기) -> APPROVED(승인) 또는 REJECTED(거절).
-- 진행 상태(시작 전/진행 중/마감)와 펀딩 결과(성공/실패)는 저장하지 않고 조회할 때 날짜와 모금액으로 계산한다.
CREATE TABLE IF NOT EXISTS `project` (
    `project_id` BIGINT NOT NULL AUTO_INCREMENT,
    `maker_id` BIGINT NOT NULL,
    `category_id` BIGINT NOT NULL,
    `name` VARCHAR(200) NOT NULL,
    `description` TEXT NOT NULL,
    `target_amount` BIGINT NOT NULL,
    `start_date` DATE NOT NULL,
    `end_date` DATE NOT NULL,
    `approval_status` VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    `rejection_reason` VARCHAR(1000) NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `approved_by` BIGINT NULL,
    `approved_at` DATETIME NULL,
    PRIMARY KEY (`project_id`),
    INDEX `idx_project_maker` (`maker_id`),
    INDEX `idx_project_category_status_dates` (`category_id`, `approval_status`, `start_date`, `end_date`),
    CONSTRAINT `fk_project_maker` FOREIGN KEY (`maker_id`) REFERENCES `member` (`member_id`),
    CONSTRAINT `fk_project_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`category_id`),
    CONSTRAINT `fk_project_approver` FOREIGN KEY (`approved_by`) REFERENCES `member` (`member_id`),
    CONSTRAINT `ck_project_target_amount` CHECK (`target_amount` > 0),
    CONSTRAINT `ck_project_dates` CHECK (`end_date` >= `start_date`),
    CONSTRAINT `ck_project_approval_status` CHECK (`approval_status` IN ('DRAFT', 'PENDING', 'APPROVED', 'REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 리워드: 남은 수량(remaining_quantity)은 0 이상, 전체 수량 이하로 CHECK 제약을 건다.
-- 대표 이미지는 image_data(LONGBLOB)에 파일 바이트를 그대로 저장한다.
-- UNIQUE(reward_id, project_id)는 funding이 (리워드, 프로젝트) 쌍으로 참조하기 위한 것이다.
CREATE TABLE IF NOT EXISTS `reward` (
    `reward_id` BIGINT NOT NULL AUTO_INCREMENT,
    `project_id` BIGINT NOT NULL,
    `name` VARCHAR(200) NOT NULL,
    `description` TEXT NOT NULL,
    `amount` BIGINT NOT NULL,
    `total_quantity` INT NOT NULL,
    `remaining_quantity` INT NOT NULL,
    `delivery_date` DATE NOT NULL,
    `image_name` VARCHAR(255) NULL,
    `image_type` VARCHAR(100) NULL,
    `image_data` LONGBLOB NULL,
    PRIMARY KEY (`reward_id`),
    CONSTRAINT `uq_reward_id_project` UNIQUE (`reward_id`, `project_id`),
    INDEX `idx_reward_project` (`project_id`),
    CONSTRAINT `fk_reward_project` FOREIGN KEY (`project_id`) REFERENCES `project` (`project_id`),
    CONSTRAINT `ck_reward_amount` CHECK (`amount` > 0),
    CONSTRAINT `ck_reward_quantity` CHECK (`total_quantity` > 0 AND `remaining_quantity` >= 0 AND `remaining_quantity` <= `total_quantity`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 후원: 한 서포터는 한 프로젝트에 후원 행 하나만 가진다 (UNIQUE(supporter_id, project_id)).
-- 취소하면 행을 지우지 않고 status를 CANCELLED로 바꾸며, 다시 후원하면 같은 행을 ACTIVE로 되살린다.
-- unit_amount와 delivery_* 열에는 신청 당시의 리워드 금액과 배송지를 복사해 둔다.
-- 외래키 (reward_id, project_id)로 "그 프로젝트에 속한 리워드"만 신청할 수 있게 한다.
CREATE TABLE IF NOT EXISTS `funding` (
    `funding_id` BIGINT NOT NULL AUTO_INCREMENT,
    `supporter_id` BIGINT NOT NULL,
    `project_id` BIGINT NOT NULL,
    `reward_id` BIGINT NOT NULL,
    `quantity` INT NOT NULL,
    `unit_amount` BIGINT NOT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    `funded_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `cancelled_at` DATETIME NULL,
    `delivery_name` VARCHAR(100) NOT NULL,
    `delivery_phone` VARCHAR(30) NOT NULL,
    `delivery_address` VARCHAR(500) NOT NULL,
    PRIMARY KEY (`funding_id`),
    CONSTRAINT `uq_funding_supporter_project` UNIQUE (`supporter_id`, `project_id`),
    INDEX `idx_funding_project_status` (`project_id`, `status`),
    INDEX `idx_funding_reward_project` (`reward_id`, `project_id`),
    CONSTRAINT `fk_funding_supporter` FOREIGN KEY (`supporter_id`) REFERENCES `member` (`member_id`),
    CONSTRAINT `fk_funding_project` FOREIGN KEY (`project_id`) REFERENCES `project` (`project_id`),
    CONSTRAINT `fk_funding_reward_project` FOREIGN KEY (`reward_id`, `project_id`) REFERENCES `reward` (`reward_id`, `project_id`),
    CONSTRAINT `ck_funding_quantity` CHECK (`quantity` > 0),
    CONSTRAINT `ck_funding_unit_amount` CHECK (`unit_amount` > 0),
    CONSTRAINT `ck_funding_status` CHECK (`status` IN ('ACTIVE', 'CANCELLED')),
    CONSTRAINT `ck_funding_cancelled_at` CHECK ((`status` = 'ACTIVE' AND `cancelled_at` IS NULL) OR (`status` = 'CANCELLED' AND `cancelled_at` IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 리뷰: 후원 한 건당 하나 (UNIQUE(funding_id)), 별점은 1~5.
CREATE TABLE IF NOT EXISTS `review` (
    `review_id` BIGINT NOT NULL AUTO_INCREMENT,
    `funding_id` BIGINT NOT NULL,
    `rating` INT NOT NULL,
    `content` TEXT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`review_id`),
    CONSTRAINT `uq_review_funding` UNIQUE (`funding_id`),
    CONSTRAINT `fk_review_funding` FOREIGN KEY (`funding_id`) REFERENCES `funding` (`funding_id`),
    CONSTRAINT `ck_review_rating` CHECK (`rating` BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 좋아요: 한 회원이 한 프로젝트에 하나만 누를 수 있다.
CREATE TABLE IF NOT EXISTS `project_like` (
    `project_like_id` BIGINT NOT NULL AUTO_INCREMENT,
    `member_id` BIGINT NOT NULL,
    `project_id` BIGINT NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`project_like_id`),
    CONSTRAINT `uq_project_like_member_project` UNIQUE (`member_id`, `project_id`),
    INDEX `idx_project_like_project` (`project_id`),
    CONSTRAINT `fk_project_like_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`),
    CONSTRAINT `fk_project_like_project` FOREIGN KEY (`project_id`) REFERENCES `project` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
