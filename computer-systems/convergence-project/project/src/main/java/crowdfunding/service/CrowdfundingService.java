package crowdfunding.service;

import crowdfunding.config.Database;
import crowdfunding.dao.*;
import crowdfunding.dto.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;
import org.apache.ibatis.session.SqlSession;
import crowdfunding.support.ImageFiles;

/**
 * 크라우드펀딩 업무 로직을 담당하는 서비스 계층.
 *
 * <p>계층 구조: 네트워크(ClientHandler, *Actions) → <b>서비스</b> → DAO → DB</p>
 *
 * <p>이 클래스의 역할</p>
 * <ul>
 *   <li>입력값 검증: 길이, 양수, 날짜 순서 등</li>
 *   <li>권한 확인: 요청한 회원이 해당 역할(MAKER/SUPPORTER/ADMIN)인지, 본인 프로젝트인지</li>
 *   <li>트랜잭션 처리: 여러 DAO 호출을 하나의 작업 단위로 묶어 모두 성공하면 commit,
 *       하나라도 실패하면 rollback한다.</li>
 *   <li>동시성 제어: 행 잠금(SELECT ... FOR UPDATE)과 조건부 UPDATE로
 *       여러 클라이언트가 동시에 요청해도 재고·후원 데이터가 어긋나지 않게 한다.</li>
 * </ul>
 *
 * <p>트랜잭션 메서드의 공통 형태</p>
 * <pre>
 * try (Connection connection = dataSource.getConnection()) {
 *     connection.setAutoCommit(false);      // 트랜잭션 시작
 *     try {
 *         ... 검사와 DAO 호출 ...
 *         connection.commit();              // 모두 성공하면 반영
 *     } catch (...) {
 *         connection.rollback();            // 하나라도 실패하면 전부 취소
 *         throw e;
 *     } finally {
 *         connection.setAutoCommit(원래 값); // 연결 풀에 돌려주기 전에 설정 복구
 *     }
 * }
 * </pre>
 * 업무 규칙 위반은 {@link BusinessException}으로 알린다.
 * 서버의 모든 클라이언트 스레드가 이 객체 하나를 공유하며, 필드는 생성 후 바뀌지 않는다.
 */
public class CrowdfundingService {
    /** MyBatis 매퍼(동적 SQL) 실행용 */
    private final Database database;
    /** JDBC 트랜잭션용 연결 풀 */
    private final DataSource dataSource;
    private final MemberDAO memberDAO;
    private final ProjectDAO projectDAO;
    private final RewardDAO rewardDAO;
    private final FundingDAO fundingDAO;
    private final ReviewDAO reviewDAO;
    private final LikeDAO likeDAO;

    /** DB 연결 풀을 받아 각 테이블의 DAO를 준비한다. */
    public CrowdfundingService(Database database) {
        this.database = database;
        dataSource = database.getDataSource();
        memberDAO = new MemberDAO(dataSource);
        projectDAO = new ProjectDAO(dataSource);
        rewardDAO = new RewardDAO(dataSource);
        fundingDAO = new FundingDAO(dataSource);
        reviewDAO = new ReviewDAO();
        likeDAO = new LikeDAO();
    }

    /**
     * 회원이 존재하고 지정한 역할인지 확인한다. 아니면 요청을 거절한다.
     *
     * @param role MAKER, SUPPORTER, ADMIN 중 하나
     * @return 확인된 회원 정보
     */
    private MemberDTO requireRole(Connection connection, long memberId, String role) throws SQLException {
        MemberDTO member = memberDAO.findById(connection, memberId);
        if (member == null || !role.equals(member.getRole())) {
            throw new BusinessException("존재하는 " + role + " 계정이어야 합니다. memberId=" + memberId);
        }
        return member;
    }

    /**
     * 서포터 회원 행을 잠근다(SELECT ... FOR UPDATE).
     * 같은 계정의 동시 요청(예: 두 창에서 동시에 신청·취소·좋아요)이 후원이나 좋아요의
     * 이전 상태를 동시에 읽지 않도록, 트랜잭션이 끝날 때까지 같은 서포터의 다른 요청을 기다리게 한다.
     *
     * @return 잠근 서포터 정보 (후원 당시 배송지로도 사용)
     */
    private MemberDTO lockSupporter(Connection connection, long supporterId) throws SQLException {
        MemberDTO member = memberDAO.lockSupporter(connection, supporterId);
        if (member == null) {
            throw new BusinessException("서포터 계정으로 로그인해주세요.");
        }
        return member;
    }

    /**
     * 필수 문자열 입력을 검사한다. 공백만 있거나, 비어 있거나, 최대 길이를 넘으면 거절한다.
     *
     * @param label 오류 메시지에 쓸 항목 이름
     */
    private void requireText(String value, int maxLength, String label) {
        if (value == null || value.trim().isEmpty() || value.length() > maxLength) {
            throw new BusinessException(label + "은(는) 1~" + maxLength + "자여야 합니다.");
        }
    }

    /** 리워드 입력값 검사: 이름·설명 길이, 금액과 수량은 양수, 제공 예정일은 필수 */
    private void validateReward(String name, String description, long amount, int quantity, Date deliveryDate) {
        requireText(name, 150, "리워드명");
        requireText(description, 10000, "리워드 설명");
        if (amount <= 0 || quantity <= 0 || deliveryDate == null) {
            throw new BusinessException("INVALID_REWARD", "리워드 금액과 수량은 양수이고 제공일이 필요합니다.");
        }
    }

    /**
     * 지금 후원(신청·취소)할 수 있는 프로젝트인지 확인한다.
     * 안 되는 이유(승인 전, 시작 전, 마감, 없음)별로 다른 예외 코드를 던진다.
     */
    private void requireFundingOpen(Connection connection, long projectId) throws SQLException {
        String state = projectDAO.fundingAvailability(connection, projectId);
        switch (state) {
            case "OPEN":
                return;
            case "PROJECT_NOT_APPROVED":
                throw new BusinessException(state, "아직 승인되지 않은 프로젝트입니다.");
            case "PROJECT_NOT_STARTED":
                throw new BusinessException(state, "아직 펀딩 시작일이 되지 않았습니다.");
            case "PROJECT_CLOSED":
                throw new BusinessException(state, "이미 마감된 프로젝트입니다.");
            default:
                throw new BusinessException("PROJECT_NOT_FOUND", "프로젝트가 없습니다.");
        }
    }

    /**
     * 프로젝트 기본 정보를 등록한다 (DRAFT 상태).
     *
     * @param makerId 등록하는 메이커 (로그인 정보에서 가져온 값)
     * @return 새 프로젝트 번호
     * @throws BusinessException 입력값이 잘못되었거나, 메이커가 아니거나, 없는 카테고리인 경우
     */
    public long registerProject(long makerId, long categoryId, String name, String description,
                                long targetAmount, Date startDate, Date endDate) throws SQLException {
        requireText(name, 150, "프로젝트명");
        requireText(description, 10000, "프로젝트 설명");
        if (targetAmount <= 0 || startDate == null || endDate == null || endDate.before(startDate)) {
            throw new BusinessException("목표금액은 양수이고 시작일은 종료일 이하여야 합니다.");
        }
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, makerId, "MAKER");
                if (JdbcDAO.scalar(connection, "SELECT COUNT(*) FROM category WHERE category_id=?", categoryId) != 1) {
                    throw new BusinessException("존재하지 않는 카테고리입니다.");
                }
                long id = projectDAO.insert(connection, makerId, categoryId, name, description,
                        targetAmount, startDate, endDate);
                connection.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * 리워드 하나를 등록한다. 본인의 DRAFT/REJECTED 프로젝트에만 등록할 수 있다.
     *
     * @return 새 리워드 번호
     */
    public long registerReward(long makerId, long projectId, String name, String description,
                               long amount, int quantity, Date deliveryDate) throws SQLException {
        validateReward(name, description, amount, quantity, deliveryDate);
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, makerId, "MAKER");
                if (!projectDAO.isEditable(connection, makerId, projectId)) {
                    throw new BusinessException("본인의 DRAFT/REJECTED 프로젝트에만 리워드를 등록할 수 있습니다.");
                }
                long id = rewardDAO.insert(connection, projectId, name, description, amount, quantity, deliveryDate);
                connection.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * 리워드 여러 개 등록과 승인 신청을 한 트랜잭션으로 처리한다 (DB 검사 03번에서 사용).
     * 리워드 중 하나라도 잘못되었거나 신청 조건을 채우지 못하면 등록한 리워드까지 모두 취소된다.
     */
    public void registerRewardsAndSubmit(long makerId, long projectId, List<RewardDTO> rewards) throws SQLException {
        if (rewards == null || rewards.isEmpty()) {
            throw new BusinessException("INVALID_REWARD", "등록할 리워드가 없습니다.");
        }
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, makerId, "MAKER");
                if (!projectDAO.isEditable(connection, makerId, projectId)) {
                    throw new BusinessException("본인의 DRAFT/REJECTED 프로젝트에만 리워드를 등록할 수 있습니다.");
                }
                // 리워드를 하나씩 검증하고 등록한다. 중간에 하나라도 실패하면 앞서 등록한 리워드도 rollback된다.
                for (RewardDTO reward : rewards) {
                    if (reward == null) {
                        throw new BusinessException("INVALID_REWARD", "리워드 정보를 확인하세요.");
                    }
                    validateReward(reward.getName(), reward.getDescription(), reward.getAmount(),
                            reward.getQuantity(), reward.getDeliveryDate());
                    validateImage(reward);
                    rewardDAO.insert(connection, projectId, reward);
                }
                // 모든 리워드를 넣은 뒤 같은 트랜잭션 안에서 승인 신청 조건(리워드 2개 이상, 대표 이미지)을 확인한다.
                if (projectDAO.submit(connection, makerId, projectId) != 1) {
                    throw new BusinessException("리워드 2개 이상과 대표 이미지 1개를 등록해야 신청할 수 있습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * 승인 신청: DRAFT/REJECTED → PENDING.
     * 리워드 2개 이상과 대표 이미지 조건은 DAO의 조건부 UPDATE가 확인한다.
     */
    public void submitProject(long makerId, long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, makerId, "MAKER");
                if (projectDAO.submit(connection, makerId, projectId) != 1) {
                    // 실패 원인을 상태별로 구분해서 알려준다.
                    String status = projectDAO.ownApprovalStatus(connection, makerId, projectId);
                    if (status == null) {
                        throw new BusinessException("존재하지 않거나 본인의 프로젝트가 아닙니다.");
                    }
                    if (status.equals("APPROVED")) {
                        throw new BusinessException("이미 승인된 프로젝트입니다.");
                    }
                    if (status.equals("PENDING")) {
                        throw new BusinessException("이미 승인 신청 중인 프로젝트입니다. 관리자의 승인을 기다려주세요.");
                    }
                    throw new BusinessException("리워드 2개 이상과 대표 이미지 1개가 필요합니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /** 관리자가 승인 대기(PENDING) 프로젝트를 승인한다. */
    public void approveProject(long adminId, long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, adminId, "ADMIN");
                if (projectDAO.approve(connection, adminId, projectId) != 1) {
                    requirePending(connection, projectId);
                    throw new BusinessException("리워드 2개 이상과 대표 이미지가 있는 프로젝트만 승인할 수 있습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * 서포터의 이름·연락처·주소를 수정한다.
     * 이미 신청한 후원의 배송지는 후원 당시 값이 따로 저장되어 있으므로 바뀌지 않는다.
     */
    public void updateProfile(long supporterId, String name, String phone, String address) throws SQLException {
        requireText(name, 100, "이름");
        requireText(phone, 30, "연락처");
        requireText(address, 500, "주소");
        if (memberDAO.updateProfile(supporterId, name, phone, address) != 1) {
            throw new BusinessException("수정할 서포터가 없습니다.");
        }
    }

    /**
     * 서포터에게 공개된 프로젝트를 검색·정렬한다 (MyBatis 동적 SQL 사용).
     * 필터 값은 SQL을 만들기 전에 허용된 값인지 먼저 검사한다.
     *
     * @param filter 검색 조건 (null이면 조건 없이 최신순)
     */
    public List<ProjectDTO> searchProjects(ProjectFilter filter) {
        if (filter == null) {
            filter = new ProjectFilter();
        }
        String period = filter.getPeriodStatus();
        if (period != null && !period.equals("ONGOING") && !period.equals("CLOSED")) {
            throw new BusinessException("기간 필터는 ONGOING 또는 CLOSED입니다.");
        }
        if (filter.getCategoryId() != null && filter.getCategoryId() <= 0) {
            throw new BusinessException("카테고리 번호는 양수여야 합니다.");
        }
        String sort = filter.getSortBy();
        if (sort != null && !sort.equals("AMOUNT") && !sort.equals("DEADLINE") && !sort.equals("LIKES")) {
            throw new BusinessException("정렬 기준은 AMOUNT(모집금액순), DEADLINE(마감임박순), LIKES(좋아요 순)입니다.");
        }
        try (SqlSession session = database.getFactory().openSession()) {
            // SqlSession은 조회 후 try-with-resources로 닫아 연결을 풀에 돌려준다.
            return session.getMapper(ProjectMapper.class).search(filter);
        }
    }

    /**
     * 리워드 신청 화면에 보여줄 리워드 목록 (기본 프로토콜 REWARDS 요청).
     * 후원 기간이 아니거나 이미 후원한 프로젝트이면 목록을 주지 않고 거절한다.
     */
    public List<RewardDTO> listRewardsForFunding(long supporterId, long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, supporterId, "SUPPORTER");
            requireFundingOpen(connection, projectId);
            if (fundingDAO.alreadyApplied(connection, supporterId, projectId)) {
                throw new BusinessException("DUPLICATE_FUNDING", "이미 후원한 프로젝트입니다.");
            }
            return rewardDAO.listByProject(connection, projectId);
        }
    }

    /**
     * 리워드 신청 (동시성 제어의 핵심 메서드).
     *
     * <p>처리 순서 (하나의 트랜잭션)</p>
     * <ol>
     *   <li>서포터 행 잠금 → 같은 서포터의 동시 신청을 차례로 처리</li>
     *   <li>후원 기간·리워드 소속·중복 후원 확인</li>
     *   <li>리워드 행 잠금(FOR UPDATE) → 같은 리워드를 신청하는 다른 트랜잭션은 여기서 대기</li>
     *   <li>남은 수량 확인 후 조건부 UPDATE로 재고 차감</li>
     *   <li>후원 행 저장 (처음이면 INSERT, 취소했던 후원이면 그 행을 재사용)</li>
     *   <li>commit (중간에 하나라도 실패하면 rollback → 재고 차감도 취소됨)</li>
     * </ol>
     * 재고가 1개 남은 리워드에 두 명이 동시에 신청하면, 먼저 잠금을 얻은 쪽이 재고를 0으로 만들고
     * commit한 뒤에야 다른 쪽이 잠금을 얻어 남은 수량 0을 읽으므로 OUT_OF_STOCK으로 거절된다.
     *
     * @param supporterId 신청한 서포터 (로그인 정보에서 가져온 값)
     * @param quantity    신청 수량 (1 이상)
     * @return 후원 번호
     * @throws BusinessException DUPLICATE_FUNDING(중복), OUT_OF_STOCK(재고 부족), INVALID_REWARD,
     *                           PROJECT_CLOSED 등 후원할 수 없는 경우
     */
    public long applyReward(long supporterId, long projectId, long rewardId, int quantity) throws SQLException {
        if (quantity <= 0) {
            throw new BusinessException("신청 수량은 1개 이상이어야 합니다.");
        }
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                MemberDTO supporter = lockSupporter(connection, supporterId);
                requireFundingOpen(connection, projectId);
                // 리워드가 이 프로젝트에 속하는지 먼저 확인한다 (다른 프로젝트의 리워드 번호를 보내는 경우 차단).
                long amount = rewardDAO.findAmount(connection, projectId, rewardId);
                if (amount <= 0) {
                    throw new BusinessException("INVALID_REWARD", "해당 프로젝트의 리워드가 아닙니다.");
                }
                // 한 서포터는 한 프로젝트에 리워드 하나만 신청할 수 있다. 취소한 후원은 다시 신청 가능.
                FundingDTO existing = fundingDAO.findBySupporterAndProject(connection, supporterId, projectId);
                if (existing != null && "ACTIVE".equals(existing.getStatus())) {
                    throw new BusinessException("DUPLICATE_FUNDING", "한 프로젝트에는 하나의 리워드만 신청할 수 있습니다.");
                }
                // 리워드 행 잠금: 이 트랜잭션이 끝날 때까지 같은 리워드에 대한 다른 신청은 기다린다.
                RewardDTO reward = rewardDAO.findForUpdate(connection, projectId, rewardId);
                if (reward == null) {
                    throw new BusinessException("INVALID_REWARD", "해당 프로젝트의 리워드가 아닙니다.");
                }
                // 잠근 뒤에 읽은 금액을 후원 당시 단가로 사용한다.
                amount = reward.getAmount();
                if (reward.getRemainingQuantity() < quantity) {
                    throw new BusinessException("OUT_OF_STOCK", "리워드의 남은 수량이 부족합니다.");
                }
                // 금액 × 수량이 long 범위를 넘으면 ArithmeticException (서버는 잘못된 요청으로 응답)
                Math.multiplyExact(amount, (long) quantity);
                // 조건부 UPDATE로 재고 차감. 0행이 바뀌었다면 펀딩 기간이 끝났는지 먼저 확인하고, 아니면 재고 부족이다.
                if (rewardDAO.decreaseIfAvailable(connection, projectId, rewardId, quantity) != 1) {
                    requireFundingOpen(connection, projectId);
                    throw new BusinessException("OUT_OF_STOCK", "리워드의 남은 수량이 부족합니다.");
                }
                long id;
                if (existing == null) {
                    // 처음 후원: 새 행 추가
                    id = fundingDAO.insert(connection, supporter, projectId, rewardId, quantity, amount);
                } else {
                    // 취소했던 후원: UNIQUE(supporter_id, project_id) 때문에 기존 행을 ACTIVE로 되살린다.
                    id = existing.getFundingId();
                    if (fundingDAO.reactivate(connection, id, supporter, rewardId, quantity, amount) != 1) {
                        throw new BusinessException("DUPLICATE_FUNDING", "이미 처리된 후원입니다.");
                    }
                }
                connection.commit();
                return id;
            } catch (SQLException e) {
                connection.rollback();
                if (e.getErrorCode() == 1062) {
                    // 1062: MySQL의 UNIQUE 제약 위반 오류 번호. 동시에 INSERT가 들어온 경우에 대비한 마지막 방어선이다.
                    throw new BusinessException("DUPLICATE_FUNDING", "동일 프로젝트의 중복 후원입니다.");
                }
                throw e;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * 후원 취소. 후원 기간 중에만 취소할 수 있다.
     * 후원 상태를 CANCELLED로 바꾸고 리워드 재고를 신청 수량만큼 되돌리는 작업을 한 트랜잭션으로 처리한다.
     */
    public void cancelFunding(long supporterId, long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                lockSupporter(connection, supporterId);
                requireFundingOpen(connection, projectId);
                FundingDTO funding = fundingDAO.findBySupporterAndProject(connection, supporterId, projectId);
                if (funding == null || !"ACTIVE".equals(funding.getStatus())) {
                    throw new BusinessException("NO_ACTIVE_FUNDING", "취소할 후원이 없습니다.");
                }
                // 다른 요청이 취소 후 다시 신청했다면, 예전 수량으로 취소하지 않는다.
                if (fundingDAO.cancelIfActive(connection, funding.getFundingId(), supporterId,
                        funding.getRewardId(), funding.getQuantity()) != 1) {
                    throw new BusinessException("NO_ACTIVE_FUNDING", "이미 취소되었거나 취소할 수 없는 후원입니다.");
                }
                // 취소한 수량만큼 재고를 되돌린다. 실패하면 위의 취소도 함께 rollback된다.
                if (rewardDAO.restoreQuantity(connection, funding.getRewardId(), funding.getQuantity()) != 1) {
                    throw new SQLException("리워드 수량을 복구하지 못했습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * 리뷰 등록. 본인이 후원(ACTIVE)한 프로젝트가 마감되고 목표를 달성한 경우에만 쓸 수 있다.
     * 후원 한 건에 리뷰는 하나만 쓸 수 있다(review.funding_id UNIQUE).
     *
     * @param rating 별점 1~5
     * @return 새 리뷰 번호
     */
    public long registerReview(long supporterId, long projectId, int rating, String content) throws SQLException {
        if (rating < 1 || rating > 5) {
            throw new BusinessException("별점은 1~5점이어야 합니다.");
        }
        requireText(content, 2000, "리뷰");
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, supporterId, "SUPPORTER");
                // 리뷰는 후원 한 건에 연결된다. 유효한 후원이 없으면 0이 돌아온다.
                // 후원했더라도 프로젝트가 마감·목표 달성(canReview) 상태가 아니면 쓸 수 없다.
                long fundingId = fundingDAO.findActiveFunding(connection, supporterId, projectId);
                if (fundingId == 0 || !projectDAO.canReview(connection, projectId)) {
                    throw new BusinessException("REVIEW_NOT_ALLOWED", "본인이 후원한 마감·펀딩 성공 프로젝트만 리뷰를 작성할 수 있습니다.");
                }
                long id = reviewDAO.insert(connection, fundingId, rating, content);
                connection.commit();
                return id;
            } catch (SQLException e) {
                connection.rollback();
                if (e.getErrorCode() == 1062) {
                    // UNIQUE(funding_id) 위반 = 이 후원에는 이미 리뷰가 있음
                    throw new BusinessException("DUPLICATE_REVIEW", "이 후원의 리뷰는 이미 등록되었습니다.");
                }
                throw e;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * 메이커의 펀딩 현황 (메이커 메뉴 11번).
     *
     * @return [0] 프로젝트별 모금액·달성률, [1] 리워드별 신청·남은 수량, [2] 서포터와 후원 당시 배송지
     */
    public TableDTO[] viewMakerFunding(long makerId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, makerId, "MAKER");
        }
        return new TableDTO[] {
            projectDAO.fundingStatus(makerId),
            rewardDAO.statusByMaker(makerId),
            fundingDAO.detailsByMaker(makerId)
        };
    }

    /**
     * 로그인. 아이디와 비밀번호가 모두 일치하는 회원을 찾는다.
     * 아이디가 없는 경우와 비밀번호가 틀린 경우를 구분하지 않고 같은 메시지를 보낸다
     * (어떤 아이디가 존재하는지 알려주지 않기 위해).
     *
     * @throws BusinessException LOGIN_FAILED
     */
    public MemberDTO login(String loginId, String password) throws SQLException {
        MemberDTO member = (loginId == null || password == null) ? null : memberDAO.findByLogin(loginId, password);
        if (member == null) {
            throw new BusinessException("LOGIN_FAILED", "아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        return member;
    }

    /**
     * 서포터 회원가입.
     * 아이디는 영문·숫자·밑줄 4~50자(정규식 검사), 비밀번호는 4~100자.
     * 아이디 중복은 DB의 UNIQUE 제약으로 확인한다(먼저 조회한 뒤 넣으면 그 사이에 같은 아이디가 들어올 수 있음).
     *
     * @return 새 회원 번호
     */
    public long signUp(String loginId, String password, String name, String phone, String address)
            throws SQLException {
        if (loginId == null || !loginId.matches("[A-Za-z0-9_]{4,50}")) {
            throw new BusinessException("아이디는 영문, 숫자, _ 4~50자여야 합니다.");
        }
        if (password == null || password.length() < 4 || password.length() > 100) {
            throw new BusinessException("비밀번호는 4~100자여야 합니다.");
        }
        requireText(name, 100, "이름");
        requireText(phone, 30, "연락처");
        requireText(address, 500, "주소");
        try {
            return memberDAO.insertSupporter(loginId, password, name, phone, address);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {   // login_id UNIQUE 위반
                throw new BusinessException("DUPLICATE_LOGIN_ID", "이미 사용 중인 아이디입니다.");
            }
            throw e;
        }
    }

    /**
     * 비밀번호 변경. 현재 비밀번호가 맞을 때만 바뀐다.
     *
     * @throws BusinessException WRONG_PASSWORD (현재 비밀번호 불일치)
     */
    public void changePassword(long memberId, String currentPassword, String newPassword) throws SQLException {
        if (newPassword == null || newPassword.length() < 4 || newPassword.length() > 100) {
            throw new BusinessException("새 비밀번호는 4~100자여야 합니다.");
        }
        if (currentPassword == null || memberDAO.changePassword(memberId, currentPassword, newPassword) != 1) {
            throw new BusinessException("WRONG_PASSWORD", "현재 비밀번호가 올바르지 않습니다.");
        }
    }

    /** 내 정보(아이디·이름·연락처·주소) 조회 */
    public MemberDTO getAccount(long memberId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            MemberDTO member = memberDAO.findById(connection, memberId);
            if (member == null) {
                throw new BusinessException("회원 정보를 찾을 수 없습니다.");
            }
            return member;
        }
    }

    /** 카테고리 목록 (프로젝트 등록·검색 화면에서 번호 선택용) */
    public TableDTO categories() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, "SELECT category_id,name FROM category ORDER BY category_id");
        }
    }

    /**
     * 리워드 하나를 등록한다 (네트워크 메뉴용). 이미지가 함께 들어 있으면 이미지도 검증 후 저장한다.
     *
     * @return 새 리워드 번호
     */
    public long registerReward(long makerId, long projectId, RewardDTO reward) throws SQLException {
        validateReward(reward.getName(), reward.getDescription(), reward.getAmount(),
                reward.getQuantity(), reward.getDeliveryDate());
        validateImage(reward);
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, makerId, "MAKER");
                if (!projectDAO.isEditable(connection, makerId, projectId)) {
                    throw new BusinessException("본인의 DRAFT/REJECTED 프로젝트에만 리워드를 등록할 수 있습니다.");
                }
                long id = rewardDAO.insert(connection, projectId, reward);
                connection.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /** 프로젝트 기본 정보 수정 (승인 상태는 그대로). */
    public void updateProject(long makerId, long projectId, long categoryId, String name, String description,
                              long targetAmount, Date startDate, Date endDate) throws SQLException {
        changeProject(makerId, projectId, categoryId, name, description, targetAmount, startDate, endDate, false);
    }

    /** 거절된 프로젝트를 수정하면서 다시 승인 신청한다 (REJECTED → PENDING). */
    public void updateProjectAndResubmit(long makerId, long projectId, long categoryId, String name,
                                         String description, long targetAmount, Date startDate, Date endDate)
            throws SQLException {
        changeProject(makerId, projectId, categoryId, name, description, targetAmount, startDate, endDate, true);
    }

    /**
     * 프로젝트 수정의 공통 처리.
     *
     * @param resubmit true이면 수정과 재신청을 한 트랜잭션으로 처리한다.
     *                 재신청 조건을 채우지 못하면 수정 내용도 함께 취소된다.
     */
    private void changeProject(long makerId, long projectId, long categoryId, String name, String description,
                               long targetAmount, Date startDate, Date endDate, boolean resubmit)
            throws SQLException {
        requireText(name, 150, "프로젝트명");
        requireText(description, 10000, "프로젝트 설명");
        if (targetAmount <= 0 || startDate == null || endDate == null || endDate.before(startDate)) {
            throw new BusinessException("목표금액은 양수이고 시작일은 종료일 이하여야 합니다.");
        }
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, makerId, "MAKER");
                if (JdbcDAO.scalar(connection, "SELECT COUNT(*) FROM category WHERE category_id=?", categoryId) != 1) {
                    throw new BusinessException("존재하지 않는 카테고리입니다.");
                }
                if (projectDAO.update(connection, makerId, projectId, categoryId, name, description,
                        targetAmount, startDate, endDate) != 1) {
                    throw new BusinessException("본인의 신청 전/거절된 프로젝트만 수정할 수 있습니다.");
                }
                // 수정과 재신청은 함께 성공하거나 함께 취소된다.
                if (resubmit && projectDAO.submit(connection, makerId, projectId) != 1) {
                    throw new BusinessException("리워드 2개 이상과 대표 이미지 1개가 있어야 다시 신청할 수 있습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /**
     * 리워드 수정. 본인 프로젝트이고 신청 전(DRAFT) 또는 거절된(REJECTED) 상태일 때만 가능하다.
     * 소유자·상태 확인은 DAO의 조건부 UPDATE가 처리한다.
     */
    public void updateReward(long makerId, long rewardId, RewardDTO reward) throws SQLException {
        validateReward(reward.getName(), reward.getDescription(), reward.getAmount(),
                reward.getQuantity(), reward.getDeliveryDate());
        validateImage(reward);
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, makerId, "MAKER");
                if (rewardDAO.update(connection, makerId, rewardId, reward) != 1) {
                    throw new BusinessException("본인의 신청 전/거절된 프로젝트의 리워드만 수정할 수 있습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /** 리워드 삭제. 수정과 같은 조건(본인, DRAFT/REJECTED)에서만 가능하다. */
    public void deleteReward(long makerId, long rewardId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, makerId, "MAKER");
                if (rewardDAO.delete(connection, makerId, rewardId) != 1) {
                    throw new BusinessException("본인의 신청 전/거절된 프로젝트의 리워드만 삭제할 수 있습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /** 메이커 본인의 프로젝트 목록과 승인 상태·거절 사유 (메이커 메뉴 6번) */
    public TableDTO myProjects(long makerId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, makerId, "MAKER");
        }
        return projectDAO.myProjects(makerId);
    }

    /**
     * 프로젝트를 조회하면서 이 회원이 볼 수 있는 프로젝트인지 확인한다.
     *
     * <p>볼 수 있는 경우</p>
     * <ul>
     *   <li>승인되고 시작일이 지난 공개 프로젝트: 모든 회원</li>
     *   <li>본인이 등록한 프로젝트: 해당 메이커 (승인 전이어도 가능)</li>
     *   <li>관리자: 모든 프로젝트</li>
     * </ul>
     * 상세, 리뷰 목록, 이미지 다운로드가 모두 이 메서드로 권한을 확인한다.
     *
     * @throws BusinessException PROJECT_NOT_FOUND 또는 PROJECT_NOT_VISIBLE
     */
    private ProjectDTO loadVisibleProject(SqlSession session, long viewerId, long projectId) throws SQLException {
        MemberDTO viewer = memberDAO.findById(session.getConnection(), viewerId);
        if (viewer == null) {
            throw new BusinessException("회원 정보를 찾을 수 없습니다.");
        }
        ProjectFilter filter = new ProjectFilter();
        filter.setProjectId(projectId);
        ProjectDTO project = session.getMapper(ProjectMapper.class).detail(filter);
        if (project == null) {
            throw new BusinessException("PROJECT_NOT_FOUND", "프로젝트가 없습니다.");
        }
        // 공개 프로젝트: 승인되었고 시작일이 지남 (시작 전 UPCOMING은 아직 비공개)
        boolean published = "APPROVED".equals(project.getApprovalStatus())
                && !"UPCOMING".equals(project.getPeriodStatus());
        // 본인 프로젝트: 승인 전(DRAFT/PENDING/REJECTED)이어도 개설한 메이커는 볼 수 있다.
        boolean ownProject = "MAKER".equals(viewer.getRole()) && project.getMakerId() == viewerId;
        // 관리자는 승인 심사를 위해 모든 프로젝트를 볼 수 있다.
        if (!(published || ownProject || "ADMIN".equals(viewer.getRole()))) {
            throw new BusinessException("PROJECT_NOT_VISIBLE", "볼 수 없는 프로젝트입니다.");
        }
        return project;
    }

    /**
     * 프로젝트 상세 정보: 프로젝트, 리워드 목록, 내 좋아요 여부, 리뷰 개수·평균 별점.
     * MyBatis 세션의 연결을 JDBC DAO에서도 그대로 사용해 한 연결로 모두 조회한다.
     */
    public ProjectDetailDTO getProjectDetail(long viewerId, long projectId) throws SQLException {
        try (SqlSession session = database.getFactory().openSession()) {
            Connection connection = session.getConnection();
            ProjectDTO project = loadVisibleProject(session, viewerId, projectId);
            List<RewardDTO> rewards = rewardDAO.listByProject(connection, projectId);
            boolean liked = likeDAO.exists(connection, viewerId, projectId);
            double[] summary = reviewDAO.summary(connection, projectId);
            return new ProjectDetailDTO(project, rewards, liked, (int) summary[0], summary[1]);
        }
    }

    /** 프로젝트의 리뷰 목록 (볼 수 있는 프로젝트인 경우만) */
    public TableDTO viewProjectReviews(long viewerId, long projectId) throws SQLException {
        try (SqlSession session = database.getFactory().openSession()) {
            loadVisibleProject(session, viewerId, projectId);
            return reviewDAO.listByProject(session.getConnection(), projectId);
        }
    }

    /** 메이커가 자기 프로젝트의 리뷰를 조회한다 (메이커 메뉴 12번). 다른 메이커의 프로젝트는 거절한다. */
    public TableDTO viewMakerReviews(long makerId, long projectId) throws SQLException {
        try (SqlSession session = database.getFactory().openSession()) {
            ProjectDTO project = loadVisibleProject(session, makerId, projectId);
            if (project.getMakerId() != makerId) {
                throw new BusinessException("본인이 등록한 프로젝트를 선택해주세요.");
            }
            return reviewDAO.listByProject(session.getConnection(), projectId);
        }
    }

    /**
     * 리워드 대표 이미지를 조회한다 (다운로드용).
     * 리워드가 속한 프로젝트를 볼 수 있는 회원만 받을 수 있다.
     *
     * @throws BusinessException REWARD_NOT_FOUND, PROJECT_NOT_VISIBLE, NO_IMAGE
     */
    public RewardImageDTO getRewardImage(long viewerId, long rewardId) throws SQLException {
        try (SqlSession session = database.getFactory().openSession()) {
            Connection connection = session.getConnection();
            long projectId = rewardDAO.findProjectId(connection, rewardId);
            if (projectId == 0) {
                throw new BusinessException("REWARD_NOT_FOUND", "리워드가 없습니다.");
            }
            loadVisibleProject(session, viewerId, projectId);
            RewardImageDTO image = rewardDAO.findImage(connection, rewardId);
            if (image == null) {
                throw new BusinessException("NO_IMAGE", "등록된 이미지가 없습니다.");
            }
            return image;
        }
    }

    /**
     * 이미지 업로드를 시작해도 되는지 미리 확인한다(이미지 본문을 받기 전).
     * 본인 프로젝트의 리워드이고 프로젝트가 DRAFT/REJECTED 상태여야 한다.
     */
    public void checkRewardImageUpload(long makerId, long rewardId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, makerId, "MAKER");
            long projectId = rewardDAO.findProjectId(connection, rewardId);
            if (!projectDAO.isEditable(connection, makerId, projectId)) {
                throw new BusinessException("IMAGE_FORBIDDEN", "본인의 작성 중이거나 거절된 프로젝트에서만 이미지를 올릴 수 있습니다.");
            }
        }
    }

    /**
     * 받은 이미지를 검증하고 리워드의 대표 이미지로 저장한다.
     *
     * @throws BusinessException INVALID_IMAGE(형식·크기 오류) 또는 IMAGE_FORBIDDEN(권한·상태 불일치)
     */
    public void saveRewardImage(long makerId, long rewardId, RewardImageDTO image) throws SQLException {
        if (image == null || image.getData() == null || image.getRewardId() != rewardId) {
            throw new BusinessException("INVALID_IMAGE", "리워드 번호와 이미지 데이터를 확인해주세요.");
        }
        validateImage(image.getName(), image.getType(), image.getData());
        try (Connection connection = dataSource.getConnection()) {
            // 전송 중에 프로젝트가 신청될 수 있어서 저장할 때도 소유자와 상태를 확인한다.
            if (rewardDAO.updateImage(connection, makerId, image) != 1) {
                throw new BusinessException("IMAGE_FORBIDDEN", "본인의 작성 중이거나 거절된 프로젝트에서만 이미지를 올릴 수 있습니다.");
            }
        }
    }

    /** 리워드에 이미지가 들어 있을 때만 이미지를 검증한다 (이미지는 선택 항목). */
    private void validateImage(RewardDTO reward) {
        if (reward.getImageData() != null) {
            validateImage(reward.getImageName(), reward.getImageType(), reward.getImageData());
        }
    }

    /**
     * 이미지 이름·형식·크기·실제 내용(매직 넘버)을 검증한다.
     * 클라이언트에서도 검사하지만, 서버는 클라이언트를 믿지 않고 저장 전에 다시 검사한다.
     */
    private void validateImage(String name, String type, byte[] data) {
        try {
            ImageFiles.validateMetadata(name, type, data.length);
            ImageFiles.validateContents(type, data);
        } catch (IOException e) {
            throw new BusinessException("INVALID_IMAGE", e.getMessage());
        }
    }

    // 승인·거절에 실패했을 때 프로젝트가 없는지, 승인 대기가 아닌지를 구분해서 알려준다.
    private void requirePending(Connection connection, long projectId) throws SQLException {
        String status = projectDAO.approvalStatus(connection, projectId);
        if (status == null) {
            throw new BusinessException("존재하지 않는 프로젝트입니다.");
        }
        if (!status.equals("PENDING")) {
            String name = switch (status) {
                case "APPROVED" -> "이미 승인된";
                case "REJECTED" -> "이미 거절된";
                default -> "아직 승인 신청을 하지 않은";
            };
            throw new BusinessException("승인 대기 중인 프로젝트가 아닙니다. (" + name + " 프로젝트입니다.)");
        }
    }

    /** 관리자가 승인 대기 프로젝트를 거절하고 사유를 남긴다 (PENDING → REJECTED). */
    public void rejectProject(long adminId, long projectId, String reason) throws SQLException {
        requireText(reason, 1000, "거절 사유");
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                requireRole(connection, adminId, "ADMIN");
                if (projectDAO.reject(connection, projectId, reason.trim()) != 1) {
                    requirePending(connection, projectId);
                    throw new BusinessException("승인 대기 중인 프로젝트만 거절할 수 있습니다.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /** 승인 대기 목록 (관리자 전용) */
    public TableDTO pendingProjects(long adminId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, adminId, "ADMIN");
        }
        return projectDAO.pendingList();
    }

    /** 전체 프로젝트의 등록·승인 현황 (관리자 전용) */
    public TableDTO adminRegistrationStatus(long adminId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, adminId, "ADMIN");
        }
        return projectDAO.registrationStatus();
    }

    /**
     * 프로젝트별 펀딩 현황 (관리자 전용).
     * 정렬 기준·기간 필터는 허용된 값인지 먼저 확인한 뒤 MyBatis 동적 SQL로 조회한다.
     *
     * @param filter 정렬 조건 (null이거나 정렬 기준이 없으면 최신순)
     */
    public List<ProjectDTO> adminProjectStatus(long adminId, ProjectFilter filter) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, adminId, "ADMIN");
        }
        if (filter == null) {
            filter = new ProjectFilter();
        }
        String sort = filter.getSortBy();
        if (sort != null && !sort.equals("TOTAL_AMOUNT") && !sort.equals("ACHIEVEMENT") && !sort.equals("SUPPORTERS")) {
            throw new BusinessException("정렬 기준은 TOTAL_AMOUNT, ACHIEVEMENT, SUPPORTERS입니다.");
        }
        String period = filter.getPeriodStatus();
        if (period != null && !period.equals("ONGOING") && !period.equals("CLOSED")) {
            throw new BusinessException("기간 필터는 ONGOING 또는 CLOSED입니다.");
        }
        try (SqlSession session = database.getFactory().openSession()) {
            return session.getMapper(ProjectMapper.class).adminStatus(filter);
        }
    }

    /**
     * 프로젝트의 개설자와 후원자 목록 (관리자 전용).
     *
     * @return [0] 개설자 정보, [1] 후원자 목록
     */
    public TableDTO[] adminProjectPeople(long adminId, long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, adminId, "ADMIN");
        }
        TableDTO maker = projectDAO.makerInfo(projectId);
        if (maker.getRows().isEmpty()) {
            throw new BusinessException("PROJECT_NOT_FOUND", "프로젝트가 없습니다.");
        }
        return new TableDTO[] {maker, fundingDAO.supportersByProject(projectId)};
    }

    /**
     * 좋아요 토글: 이미 눌렀으면 취소하고, 아니면 추가한다.
     * 취소는 언제든 가능하지만, 새로 누르는 것은 후원 기간 중인 프로젝트에만 가능하다.
     * 서포터 행을 잠가서 같은 계정이 동시에 눌러도 상태가 꼬이지 않게 한다.
     *
     * @return 처리 후 좋아요 상태 (true: 눌림, false: 취소됨)
     */
    public boolean toggleLike(long supporterId, long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                lockSupporter(connection, supporterId);
                // 이미 눌렀으면 취소한다. 취소는 프로젝트 상태와 관계없이 언제든 가능하다.
                if (likeDAO.exists(connection, supporterId, projectId)) {
                    likeDAO.delete(connection, supporterId, projectId);
                    connection.commit();
                    return false;
                }
                requireFundingOpen(connection, projectId);
                // 새로 누르는 것은 후원 기간 중인 프로젝트에만 가능하다 (바로 위 requireFundingOpen에서 확인).
                likeDAO.insert(connection, supporterId, projectId);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    /** 내 후원 내역 (유효한 후원만) */
    public TableDTO myFundings(long supporterId) throws SQLException {
        return myFundings(supporterId, false);
    }

    /**
     * 내 후원 내역.
     *
     * @param includeCancelled true이면 취소한 후원도 포함한다.
     */
    public TableDTO myFundings(long supporterId, boolean includeCancelled) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            requireRole(connection, supporterId, "SUPPORTER");
        }
        return fundingDAO.historyBySupporter(supporterId, includeCancelled);
    }
}
