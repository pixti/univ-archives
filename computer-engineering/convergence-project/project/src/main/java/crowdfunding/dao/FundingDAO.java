package crowdfunding.dao;

import crowdfunding.dto.MemberDTO;
import crowdfunding.dto.FundingDTO;
import crowdfunding.dto.TableDTO;
import javax.sql.DataSource;
import java.sql.*;

/**
 * funding(후원) 테이블 DAO.
 *
 * <p>(supporter_id, project_id)에 UNIQUE 제약이 있어서 한 서포터는 한 프로젝트에
 * 후원 행을 하나만 가진다. 그래서 후원을 취소하면 행을 지우지 않고 상태를 CANCELLED로 바꾸고,
 * 같은 프로젝트에 다시 후원하면 그 행을 ACTIVE로 되살려 재사용한다.</p>
 *
 * <p>금액은 신청 시점의 리워드 단가(unit_amount)를, 배송지는 신청 시점의 회원 정보를 복사해 저장한다.
 * 이후 리워드 금액이나 회원 주소가 바뀌어도 이미 신청한 후원 내용은 변하지 않는다.</p>
 */
public class FundingDAO {
    private final DataSource dataSource;

    public FundingDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** 이 서포터가 해당 프로젝트에 유효한(ACTIVE) 후원을 가지고 있는지 확인한다. */
    public boolean alreadyApplied(Connection connection, long supporterId, long projectId) throws SQLException {
        return JdbcDAO.scalar(connection,
            "SELECT COUNT(*) FROM funding WHERE supporter_id=? AND project_id=? AND status='ACTIVE'",
            supporterId, projectId) > 0;
    }

    /**
     * 서포터의 해당 프로젝트 후원 행을 상태와 관계없이 조회한다.
     *
     * @return 후원 정보, 한 번도 후원한 적이 없으면 null
     */
    public FundingDTO findBySupporterAndProject(Connection connection, long supporterId, long projectId) throws SQLException {
        String sql = "SELECT funding_id,reward_id,quantity,status FROM funding WHERE supporter_id=? AND project_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, supporterId);
            statement.setLong(2, projectId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new FundingDTO(result.getLong("funding_id"), result.getLong("reward_id"),
                        result.getInt("quantity"), result.getString("status"));
            }
        }
    }

    /**
     * 새 후원을 등록한다. 회원의 현재 이름·연락처·주소를 후원 당시 배송지로 복사한다.
     *
     * @param member     잠금(FOR UPDATE)으로 조회한 서포터 정보
     * @param unitAmount 신청 시점의 리워드 1개 금액
     * @return 새 funding_id
     */
    public long insert(Connection connection, MemberDTO member, long projectId, long rewardId,
                       int quantity, long unitAmount) throws SQLException {
        return JdbcDAO.insert(connection, """
            INSERT INTO funding(supporter_id,project_id,reward_id,quantity,unit_amount,status,
                                delivery_name,delivery_phone,delivery_address)
            VALUES (?,?,?,?,?,'ACTIVE',?,?,?)
            """, member.getMemberId(), projectId, rewardId, quantity, unitAmount,
            member.getName(), member.getPhone(), member.getAddress());
    }

    /**
     * 유효한(ACTIVE) 후원 번호를 조회한다.
     *
     * @return 후원 번호, 없으면 0
     */
    public long findActiveFunding(Connection connection, long supporterId, long projectId) throws SQLException {
        return JdbcDAO.scalar(connection, """
            SELECT COALESCE(MAX(funding_id),0) FROM funding
            WHERE supporter_id=? AND project_id=? AND status='ACTIVE'
            """, supporterId, projectId);
    }

    /**
     * 취소했던 후원 행을 새 신청 내용으로 되살린다.
     * UNIQUE 제약 때문에 새 행을 추가할 수 없으므로 기존 행을 재사용한다.
     * WHERE 조건에 status='CANCELLED'를 넣어 유효한(ACTIVE) 후원은 덮어쓰지 않는다.
     *
     * @return 변경된 행 수 (1이면 성공)
     */
    public int reactivate(Connection connection, long fundingId, MemberDTO member, long rewardId,
                          int quantity, long unitAmount) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE funding SET reward_id=?,quantity=?,unit_amount=?,status='ACTIVE',
                funded_at=CURRENT_TIMESTAMP,cancelled_at=NULL,
                delivery_name=?,delivery_phone=?,delivery_address=?
            WHERE funding_id=? AND supporter_id=? AND status='CANCELLED'
            """, rewardId, quantity, unitAmount, member.getName(), member.getPhone(), member.getAddress(),
            fundingId, member.getMemberId());
    }

    /**
     * 조건이 모두 맞을 때만 후원을 취소한다 (조건부 UPDATE).
     *
     * <p>조건: 본인의 후원, 현재 ACTIVE 상태, 서비스가 미리 읽은 리워드·수량과 일치,
     * 프로젝트가 승인되어 있고 오늘이 펀딩 기간 안에 있음.
     * 확인과 변경을 한 문장으로 처리하므로, 확인한 뒤 다른 요청이 끼어들어 상태가 바뀌는 문제가 없다.
     * 반환값이 1이면 서비스는 같은 트랜잭션에서 리워드 재고를 수량만큼 되돌린다.</p>
     *
     * @return 취소된 행 수 (0이면 조건이 맞지 않아 취소되지 않음)
     */
    public int cancelIfActive(Connection connection, long fundingId, long supporterId,
                              long rewardId, int quantity) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE funding f JOIN project p ON p.project_id=f.project_id
            SET f.status='CANCELLED',f.cancelled_at=CURRENT_TIMESTAMP
            WHERE f.funding_id=? AND f.supporter_id=? AND f.status='ACTIVE'
              AND f.reward_id=? AND f.quantity=?
              AND p.approval_status='APPROVED' AND CURRENT_DATE BETWEEN p.start_date AND p.end_date
            """, fundingId, supporterId, rewardId, quantity);
    }

    /**
     * 메이커의 모든 프로젝트에 들어온 유효한 후원 목록.
     * 서포터 정보와 함께 후원 당시 배송지(이름·연락처·주소)를 보여준다.
     */
    public TableDTO detailsByMaker(long makerId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT p.project_id,p.name AS project_name,r.name AS reward_name,f.funding_id,
                  f.supporter_id,m.name AS supporter_name,f.quantity,f.quantity*f.unit_amount AS amount,
                  f.delivery_name AS delivery_name_at_funding,
                  f.delivery_phone AS delivery_phone_at_funding,
                  f.delivery_address AS delivery_address_at_funding,f.funded_at
                FROM project p JOIN funding f ON f.project_id=p.project_id AND f.status='ACTIVE'
                JOIN reward r ON r.reward_id=f.reward_id JOIN member m ON m.member_id=f.supporter_id
                WHERE p.maker_id=? ORDER BY p.project_id,r.reward_id,f.funding_id
                """, makerId);
        }
    }

    /**
     * 서포터의 후원 내역을 최신순으로 조회한다.
     * 프로젝트 마감 여부와 리뷰 작성 여부(review_written: Y/N)를 함께 보여준다.
     *
     * @param includeCancelled true이면 취소한 후원도 포함한다.
     */
    public TableDTO historyBySupporter(long supporterId, boolean includeCancelled) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            // 취소 내역 포함 여부에 따라 WHERE 조건을 붙인다. 값이 아닌 고정 문자열만 붙이므로 안전하다.
            return JdbcDAO.query(connection, """
                SELECT f.funding_id,p.project_id,p.name AS project_name,r.name AS reward_name,f.quantity,
                  f.quantity*f.unit_amount AS amount,f.funded_at,
                  CASE WHEN p.end_date<CURRENT_DATE THEN 'CLOSED' ELSE 'ONGOING' END AS project_status,
                  CASE WHEN v.review_id IS NULL THEN 'N' ELSE 'Y' END AS review_written,
                  f.status AS funding_state
                FROM funding f JOIN project p ON p.project_id=f.project_id
                JOIN reward r ON r.reward_id=f.reward_id
                LEFT JOIN review v ON v.funding_id=f.funding_id
                WHERE f.supporter_id=?
                """ + (includeCancelled ? "" : " AND f.status='ACTIVE' ") + """
                ORDER BY f.funded_at DESC,f.funding_id DESC
                """, supporterId);
        }
    }

    /** 프로젝트의 유효한 후원자 목록 (관리자 화면의 "후원자" 표). 후원한 순서대로 보여준다. */
    public TableDTO supportersByProject(long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT f.funding_id,m.member_id AS supporter_id,m.name AS supporter_name,m.phone AS supporter_phone,
                  r.name AS reward_name,f.quantity,f.quantity*f.unit_amount AS amount,f.funded_at,
                  f.delivery_address AS delivery_address_at_funding
                FROM funding f JOIN member m ON m.member_id=f.supporter_id
                JOIN reward r ON r.reward_id=f.reward_id
                WHERE f.project_id=? AND f.status='ACTIVE' ORDER BY f.funded_at,f.funding_id
                """, projectId);
        }
    }
}
