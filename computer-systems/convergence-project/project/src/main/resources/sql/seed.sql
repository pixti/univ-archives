-- 사전 데이터 (시연·검사용)
-- 날짜는 입력한 날을 기준으로 정한다.
-- 모든 날짜를 CURDATE()/NOW() 기준 상대 날짜로 넣기 때문에, resetDB()를 실행한 날을 기준으로
-- 진행 중·마감·시작 전 프로젝트가 항상 같은 모습으로 만들어진다. (시연 당일이나 전날 resetDB() 실행)
-- 번호(PK)를 직접 지정해서 넣으므로, 이후 새로 등록하는 데이터는 이어지는 번호를 받는다.
--   (예: 새 프로젝트 7번, 새 리워드 63번, 새 후원 6번)
-- 주의: DatabaseInitializer는 '--'로 시작하는 줄만 주석으로 지우므로, 줄 끝 주석은 쓰지 않는다.

-- ===== 회원 =====
-- 모든 계정의 비밀번호는 demo1234 이다. (시연용이라 평문으로 저장)
-- 1~3번은 운영 계정, 11~17번은 서포터로 번호대를 나눠 표에서 역할을 쉽게 구분할 수 있게 했다.
--   1 maker1     : 프로젝트 1, 2, 5의 메이커 (메이커 시연용 계정)
--   2 maker2     : 프로젝트 3, 4, 6의 메이커
--   3 admin      : 모든 프로젝트를 승인한 관리자
--   11 supporter1: 후원 3건(프로젝트 1, 2, 3) → 후원 내역·리뷰 작성(09번)·개인정보 수정(05번) 검사용
--   12 supporter2: 후원 없음 → 리워드 신청·중복 신청 거절(08번) 검사용
--   13, 14       : 재고 부족 검사(10번)용
--   15 supporter5: 후원 2건(프로젝트 1, 2) → 다른 서포터와의 집계 비교용
--   16, 17       : 후원 없음 → 동시성 시연(ConcurrentFundingMain, 리워드 52) 전용
INSERT INTO `member` (`member_id`, `login_id`, `password`, `role`, `name`, `phone`, `address`) VALUES
    (1, 'maker1', 'demo1234', 'MAKER', '김메이커', '010-1000-0001', '경상북도 구미시 대학로 1'),
    (2, 'maker2', 'demo1234', 'MAKER', '이메이커', '010-1000-0002', '경상북도 구미시 대학로 2'),
    (3, 'admin', 'demo1234', 'ADMIN', '관리자', '010-1000-0003', '경상북도 구미시 대학로 3'),
    (11, 'supporter1', 'demo1234', 'SUPPORTER', '박서포터', '010-2000-0011', '대구광역시 북구 대학로 11'),
    (12, 'supporter2', 'demo1234', 'SUPPORTER', '최서포터', '010-2000-0012', '대구광역시 수성구 달구벌대로 12'),
    (13, 'supporter3', 'demo1234', 'SUPPORTER', '정서포터', '010-2000-0013', '경상북도 구미시 산동읍 13'),
    (14, 'supporter4', 'demo1234', 'SUPPORTER', '한서포터', '010-2000-0014', '경상북도 구미시 인동로 14'),
    (15, 'supporter5', 'demo1234', 'SUPPORTER', '윤서포터', '010-2000-0015', '경상북도 김천시 혁신로 15'),
    (16, 'supporter6', 'demo1234', 'SUPPORTER', '임서포터', '010-2000-0016', '대전광역시 유성구 대학로 16'),
    (17, 'supporter7', 'demo1234', 'SUPPORTER', '오서포터', '010-2000-0017', '서울특별시 마포구 월드컵로 17');

-- ===== 카테고리 =====
-- 카테고리 필터 검사(07번)용. 테크 프로젝트: 1, 3, 5 / 리빙 프로젝트: 2, 4, 6
INSERT INTO `category` (`category_id`, `name`) VALUES
    (1, '테크'),
    (2, '리빙');

-- ===== 프로젝트 =====
-- 모두 승인(APPROVED) 상태이며, 날짜를 다르게 해서 진행 상태와 펀딩 결과의 경우를 모두 만든다.
-- (승인 대기·거절 흐름은 시연 중에 새 프로젝트를 등록해서 보여준다)
--   1 진행 중 : 목표 1,000,000원 중 70,000원(7%), 서포터 2명. 좋아요 4개로 가장 많다(좋아요순 1위).
--   2 마감·성공: 목표 100,000원 중 120,000원(120%) → 펀딩 결과 SUCCESS, 리뷰를 쓸 수 있는 프로젝트.
--   3 마감·실패: 목표 500,000원 중 10,000원(2%) → FAILED, 후원했어도 리뷰를 쓸 수 없는 경우 확인용.
--   4 진행 중 : 후원 없음. 리빙 카테고리 진행 중 필터 확인용.
--   5 진행 중 : 종료일이 7일 뒤로 가장 가까워 마감임박순 1위. 재고가 적은 리워드(51, 52)로 수량·동시성 검사.
--   6 시작 전 : 시작일이 5일 뒤(UPCOMING) → 승인됐지만 서포터 목록에는 나오지 않는다(관리자 현황에는 나옴).
-- created_at, approved_at은 시작일보다 앞선 날짜로 넣어 "등록 → 승인 → 펀딩 시작" 순서가 맞게 했다.
INSERT INTO `project` (`project_id`, `maker_id`, `category_id`, `name`, `description`, `target_amount`, `start_date`, `end_date`, `approval_status`, `rejection_reason`, `created_at`, `approved_by`, `approved_at`) VALUES
    (1, 1, 1, '휴대용 스마트 조명', '앱 연동 없이 간단히 사용하는 휴대용 조명입니다.', 1000000, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY), 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 15 DAY), 3, DATE_SUB(CURDATE(), INTERVAL 15 DAY)),
    (2, 1, 2, '친환경 데스크 정리함', '재활용 소재로 만든 책상 정리함입니다.', 100000, DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 35 DAY), 3, DATE_SUB(CURDATE(), INTERVAL 35 DAY)),
    (3, 2, 1, '손안의 미니 키보드', '이동 중에도 사용할 수 있는 소형 키보드입니다.', 500000, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 25 DAY), 3, DATE_SUB(CURDATE(), INTERVAL 25 DAY)),
    (4, 2, 2, '접이식 텀블러', '가볍고 보관이 쉬운 접이식 텀블러입니다.', 300000, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 8 DAY), 3, DATE_SUB(CURDATE(), INTERVAL 8 DAY)),
    (5, 1, 1, '한정판 충전 케이블', '한정 수량으로 제공하는 충전 케이블입니다.', 100000, DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 3, DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
    (6, 2, 2, '분리형 수납 바구니', '필요한 공간에 맞춰 조립하는 수납 바구니입니다.', 200000, DATE_ADD(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 30 DAY), 'APPROVED', NULL, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 3, DATE_SUB(CURDATE(), INTERVAL 1 DAY));

-- ===== 리워드 =====
-- 리워드 번호는 "프로젝트 번호 × 10 + 순번"으로 정해 어느 프로젝트의 리워드인지 바로 알 수 있게 했다.
-- 프로젝트마다 리워드 2개, 그중 1개(12, 22, 32, 42, 52, 62)에 대표 이미지(PNG)를 넣어
-- 승인 조건(리워드 2개 이상 + 대표 이미지)을 만족하게 했다.
-- 이미지는 FROM_BASE64()로 Base64 문자열을 바이트로 바꿔 image_data(LONGBLOB)에 저장한다.
-- 남은 수량 = 전체 수량 - 아래 funding의 신청 수량 (예: 11번은 10개 중 1개 신청 → 9개 남음)
--   51: 전체 2개 → 재고 부족 검사(10번)에서 1개 성공 후 2개 신청이 실패하는지 확인
--   52: 전체 1개 → 동시성 시연에서 두 명이 동시에 신청하면 한 명만 성공하는지 확인
-- 21, 22의 제공일은 이미 지난 날짜(마감된 프로젝트 2의 리워드는 배송이 끝난 상태)이다.
INSERT INTO `reward` (`reward_id`, `project_id`, `name`, `description`, `amount`, `total_quantity`, `remaining_quantity`, `delivery_date`, `image_name`, `image_type`, `image_data`) VALUES
    (11, 1, '조명 기본 패키지', '휴대용 조명 1개', 20000, 10, 9, DATE_ADD(CURDATE(), INTERVAL 40 DAY), NULL, NULL, NULL),
    (12, 1, '조명 선물 패키지', '휴대용 조명과 보관 파우치', 50000, 5, 4, DATE_ADD(CURDATE(), INTERVAL 40 DAY), '스마트 조명.png', 'image/png', FROM_BASE64('iVBORw0KGgoAAAANSUhEUgAAALQAAAB4BAMAAACpycXOAAAAD1BMVEX/+ez36tHJxrbbpUkpPEAa8dwZAAABSElEQVR42u3X0Q2CMBgE4D64gNIFIC5AygJq959JI6IF/5brTwlo7p5MLF+aa4FijqvFkCZNmjTpZFxLmvT/0bzRScuxfpSS9Fj2l5K0C9MVpO1tRDv/E/S4D7SRjelpH2AjG9PTPsBG4nQF0q2CdtE+gkYqp6JfV6Xo96C8rofLvvt4N/L4pVxGgFbvkDbSx9BIu2zzpeiF+1rqA9rZW9JyH0gjW9JyH0gjIN2Fb91C9KOPzgsBGpmle8mEOWCnkTl6ygb8ZRltZbjHd0uvWMiwjsIylnjtWmnzlTtf2/wzcNbRPYMlTZo0adKkSZPeOe297mQGfO3KdJFPUq+ctlFOGpj239HNM+cYfe3/r3Pp5pMYHQypcboJc05OOoGbOTk27cmgWkVDqTWFaGVgGZUwsPl0LPYMOUXMos/rzJAmTZo0adLr0Xd0u3hoRNm6SwAAAABJRU5ErkJggg==')),
    (21, 2, '정리함 기본 패키지', '책상 정리함 1세트', 60000, 10, 9, DATE_SUB(CURDATE(), INTERVAL 1 DAY), NULL, NULL, NULL),
    (22, 2, '정리함 선물 패키지', '선물 포장된 책상 정리함 1세트', 60000, 10, 9, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '데스크 정리함.png', 'image/png', FROM_BASE64('iVBORw0KGgoAAAANSUhEUgAAALQAAAB4BAMAAACpycXOAAAAG1BMVEX/+ezo79/JxrbWrFe5oXuuh2m/aU5TgYspPECpoV+yAAABxUlEQVR42u3ZMW7DMAwFUI5d08mrfYUsPUAGXcBATlD0BuloBXXLY1eRG8tqLFGSxaBB+QdvfiBoC6Ak2LEFhBZaaKEv0Y9IN/iYtOaikYfWlkYu+uv0zkDbL/iAtOaikZPGK91Upj9f3+5A56+bP0EjF92w0pqL3u+FFlpoof85rZloxJQ5MJ826gAAT1iZbiYXrK3r0QvXhrCT6RfTCPiVeMPT6GbFBarhCTQGXKrhJB1xiYaTkypQCTYctrmxhkPYHQAS6fWmwEYX7KLPoYfkgk0OqnrV1v04HLLonv6EPwXbZNGUPRdcQPfH2BJ0BZfQQdsvuIhetW8KLqNv7ZWCC+mLPRAFl9ILG8NwGX35CQdXcF26n8qdOlyZ7heNqE0fHSi00ELfnR7ZaM8maZUz4nh2nFaYPU46O0ZHN2LBSXW2gzQS53PhIfhqr9OKPveLzddjkE66mYjtCib7hsbEg8rohsPaPq3SD0CJvczo01lXNMS9jLFn2rjnzmULbQEcJ1r5rkubS7tX7YbCPLpI2nTaew8JN4gDJXfduUtIW0R3FeldFZn+jKUw/fMVsglLxuQ5YG5djVsitNBCCy200Hz0N4LzrIoNHMoqAAAAAElFTkSuQmCC')),
    (31, 3, '키보드 기본 패키지', '소형 키보드 1개', 10000, 10, 9, DATE_ADD(CURDATE(), INTERVAL 20 DAY), NULL, NULL, NULL),
    (32, 3, '키보드 확장 패키지', '소형 키보드와 전용 케이스', 30000, 5, 5, DATE_ADD(CURDATE(), INTERVAL 20 DAY), '미니 키보드.png', 'image/png', FROM_BASE64('iVBORw0KGgoAAAANSUhEUgAAALQAAAB4BAMAAACpycXOAAAAD1BMVEX/+ezl7fXJxrZila4pPEBCE5rpAAAA50lEQVR42u3YwQ3CMAyFYUudoIgFmgmQwgIV2X8m2guXpMJ2YwThf4ceP1nO6yGROSwCDQ0NDQ0NDQ0NDQ0NDW2kiyOrir566KKiyyPb0xhbGkM75HwvGtoz9DZ2IL2+p/dV30SMn1wfpNSr3mgRmWyfXPdvJNq1ax3tacjQdOCu6TW9ptf0ml5Dv7Id/0Gms7Qc5z/pwF3/TPmcdxkV7bqB6WhnBqVnN6257fYZunlH7zN0v5cFzfV/jAeiS2rnDJ1UWax0MmXR08mcRUmn1MX+MB24kMhjDC1f8C/DIzM0NDQ09PfST90eCw0r1CVYAAAAAElFTkSuQmCC')),
    (41, 4, '텀블러 기본 패키지', '접이식 텀블러 1개', 15000, 20, 20, DATE_ADD(CURDATE(), INTERVAL 30 DAY), NULL, NULL, NULL),
    (42, 4, '텀블러 커플 패키지', '접이식 텀블러 2개 세트', 35000, 10, 10, DATE_ADD(CURDATE(), INTERVAL 30 DAY), '접이식 텀블러.png', 'image/png', FROM_BASE64('iVBORw0KGgoAAAANSUhEUgAAALQAAAB4BAMAAACpycXOAAAAElBMVEX/+ez039bJxrZaeXW+cFwpPECyucl7AAABAklEQVR42u3YQQqDMBAFUDfum0IOkIGeQHqDdt/Qzv2vUheFgk5wYiZCzP9LFw/R/wk6uGoZQIMGDRo0aNCgQdvSnqWY0O9JSjSgvShP915p5gTNpbRP07GQnmsmN2S7fwo6GdDN0D4tx/LJ7LxpzdA/DynsatHPCLop2vHBtM2JDnqR1yBkNKEvTdLSZhS1Br3nq4BBb9KKnatoaTJd00KxuUVa070T0+vN9E6vzvSxIu0aoFftY9AnoFWLUf6dZNAnpFXdU9KL9lnRVyK6LX7gzJeohKZ/JPqXkEtTVoKepuwEJU1kYh9MV3wgNV9jDh8KJyPFaOi7Aho0aNCgQdejv9R/2U1kJG2KAAAAAElFTkSuQmCC')),
    (51, 5, '한정 케이블 1개', '한정판 케이블 1개', 10000, 2, 2, DATE_ADD(CURDATE(), INTERVAL 21 DAY), NULL, NULL, NULL),
    (52, 5, '케이블 2개 세트', '케이블과 정리 밴드 세트', 20000, 1, 1, DATE_ADD(CURDATE(), INTERVAL 21 DAY), '충전 케이블.png', 'image/png', FROM_BASE64('iVBORw0KGgoAAAANSUhEUgAAALQAAAB4BAMAAACpycXOAAAAD1BMVEX/+ezh7+rJxrZJkIApPEAqumC6AAABu0lEQVR42u3YUXKEIAwGYB56ATtcQG7Q0Qswcv8zFcRdHVfkJyHd7kzy1pdv04Am0QxiYZRWWmmllX47bUMMIdoY86X0p9PpggQvQdspxay00kq/n5Z70IEeQ6RtPeV/SEP1QOl8bluqWNIQvblP3UJJI3QClynf5LUUoRNtn+5BR+pRpSMznQJMukY/Us657n/waZux4zGutmfTWT7U1mb8hz+pJnk+VTaVxbPplOBFXbFK39I2FE6MT6dyBD+Qw9wmjf7vjXRMeubIZXpN2svQC/hktNMpaZnlLtaDmXSZXpiVLtPxfjDrUaYbbl6hOdzQaD1KU5rhn6I9tE2Ebij1Rr9skiza7o3nY+jwaMZK8+j6vU6/TqEHjKY8MsA7JJzojm++/ccbX0/V93X9NMhdpt4ryL2x3jupHR1o+MQ5BJlSiNMTMlrRZr6AjFakSTWPxyLzNTYek7aCBRqPSbvMBA0ppA0syuz1v7Q39lik5bbd0o4+9KCvviyAExvle8jQjX75itORPn976kZ/u+vg0A6KsZV2TTHitGuOEaSd62L/MS1YEMljFL18wo8MN5RWWmmllVZajv4FOsFsNH5DqY8AAAAASUVORK5CYII=')),
    (61, 6, '수납 바구니 소형', '소형 조립식 바구니 1개', 5000, 20, 20, DATE_ADD(CURDATE(), INTERVAL 45 DAY), NULL, NULL, NULL),
    (62, 6, '수납 바구니 대형', '대형 조립식 바구니 1개', 10000, 10, 10, DATE_ADD(CURDATE(), INTERVAL 45 DAY), '수납 바구니.png', 'image/png', FROM_BASE64('iVBORw0KGgoAAAANSUhEUgAAALQAAAB4BAMAAACpycXOAAAAD1BMVEX/+ezv6t/JxrbJlmgpPEC+Pd41AAABaUlEQVR42u3YYW6DMAwFYEvdBahyAXKCScsBZuH7n6ljNG3Zgvoc4sGo3w8Q/fHVeQSplDqzkNNOO+20004fnZYxFnSQKdyczjJuk1qGbdL0nNOUDnnagI9NuPwwP7ejZy2glRA69PyLuCHNy5er6J8NYI2Qfmh0bJD+tYxGtBRoaUIXlg81QjV9YI1QTR9YIxDN0Ep2RYcFmpvQ4FJehJYFWlrQDK9lU1rUYZAOelpAukIuje30trThDjHc11/2xy3DdEqly/xhYvxBD4OO7sxoOTz9cB8Rms3opKbfaczn95HeptP8cjyetPRYtiGNF9KZ0bIX+r5FtqXZjE5KOhjSgyWNPjKpM6NF+3NS4EL+J81mdFLTefcdlda/ywi4r2VfNFiIIc16+nofn9Hp1ehnSTXv6PVvMVvS15xjOWv+1opQei0dVelxOqrTg3SMTew/pg0LsbyNppvP+JFZG6eddtppp522oy+T5BzJPamssgAAAABJRU5ErkJggg=='));

-- ===== 후원 =====
-- unit_amount는 신청 당시 리워드 금액, delivery_* 열은 신청 당시 회원 정보를 복사한 값이다.
-- 그래서 회원 정보를 수정해도(05번 검사) 이 값들은 바뀌지 않는다.
-- 모두 유효한(ACTIVE) 후원이며, 한 서포터는 한 프로젝트에 하나만 후원한다(UNIQUE 제약).
--   프로젝트 1: 1번(supporter1, 20,000원) + 2번(supporter5, 50,000원) = 70,000원
--   프로젝트 2: 3번(supporter1, 60,000원) + 4번(supporter5, 60,000원) = 120,000원 → 목표 초과
--   프로젝트 3: 5번(supporter1, 10,000원) = 10,000원 → 목표 미달
-- 후원일(funded_at)은 각 프로젝트의 펀딩 기간 안에 들어가도록 넣었다.
INSERT INTO `funding` (`funding_id`, `supporter_id`, `project_id`, `reward_id`, `quantity`, `unit_amount`, `status`, `funded_at`, `cancelled_at`, `delivery_name`, `delivery_phone`, `delivery_address`) VALUES
    (1, 11, 1, 11, 1, 20000, 'ACTIVE', DATE_SUB(CURDATE(), INTERVAL 8 DAY), NULL, '박서포터', '010-2000-0011', '대구광역시 북구 대학로 11'),
    (2, 15, 1, 12, 1, 50000, 'ACTIVE', DATE_SUB(CURDATE(), INTERVAL 7 DAY), NULL, '윤서포터', '010-2000-0015', '경상북도 김천시 혁신로 15'),
    (3, 11, 2, 21, 1, 60000, 'ACTIVE', DATE_SUB(CURDATE(), INTERVAL 20 DAY), NULL, '박서포터', '010-2000-0011', '대구광역시 북구 대학로 11'),
    (4, 15, 2, 22, 1, 60000, 'ACTIVE', DATE_SUB(CURDATE(), INTERVAL 18 DAY), NULL, '윤서포터', '010-2000-0015', '경상북도 김천시 혁신로 15'),
    (5, 11, 3, 31, 1, 10000, 'ACTIVE', DATE_SUB(CURDATE(), INTERVAL 10 DAY), NULL, '박서포터', '010-2000-0011', '대구광역시 북구 대학로 11');

-- ===== 좋아요 =====
-- 좋아요순 정렬 확인용으로 개수를 다르게 넣었다.
--   프로젝트 1: 4개, 5: 3개, 4: 2개, 2: 1개, 3: 1개, 6: 0개
-- (member_id, project_id)는 UNIQUE라서 한 회원이 같은 프로젝트에 두 번 누를 수 없다.
INSERT INTO `project_like` (`member_id`, `project_id`, `created_at`) VALUES
    (11, 1, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (12, 1, DATE_SUB(NOW(), INTERVAL 4 DAY)),
    (13, 1, DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (15, 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (11, 5, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (14, 5, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (16, 5, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (13, 4, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (14, 4, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (11, 2, DATE_SUB(NOW(), INTERVAL 15 DAY)),
    (12, 3, DATE_SUB(NOW(), INTERVAL 9 DAY));
