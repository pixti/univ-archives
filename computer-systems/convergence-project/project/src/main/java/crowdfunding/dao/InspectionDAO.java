package crowdfunding.dao;

import crowdfunding.dto.TableDTO;
import javax.sql.DataSource;
import java.sql.*;

/**
 * DB 검사(11/2 데이터베이스 검사)용 조회 DAO.
 *
 * <p>{@code crowdfunding.Main}에서 테이블 내용과 동시성 검사 전후의 상태를
 * 확인할 때 사용한다. 서버·클라이언트 프로그램에서는 사용하지 않는다.</p>
 */
public class InspectionDAO {
    private final DataSource dataSource;

    public InspectionDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 검사용으로 테이블 전체를 조회한다.
     * 테이블 이름을 SQL에 직접 붙이지 않고, 허용된 이름별로 미리 작성한 SQL만 실행한다.
     * 회원 테이블은 비밀번호 열을, 리워드 테이블은 이미지 데이터 열을 제외하고 보여준다.
     *
     * @param name 테이블 이름 (member, category, project, reward, funding, review)
     */
    public TableDTO table(String name) throws SQLException {
        String sql;
        switch (name) {
            case "member":
                sql = "SELECT member_id,login_id,role,name,phone,address FROM member ORDER BY member_id";
                break;
            case "category":
                sql = "SELECT * FROM category ORDER BY category_id";
                break;
            case "project":
                sql = "SELECT project_id,maker_id,category_id,name,target_amount,start_date,end_date,"
                        + "approval_status,rejection_reason,approved_by,approved_at FROM project ORDER BY project_id";
                break;
            case "reward":
                sql = "SELECT reward_id,project_id,name,amount,total_quantity,remaining_quantity,delivery_date "
                        + "FROM reward ORDER BY reward_id";
                break;
            case "funding":
                sql = "SELECT funding_id,supporter_id,project_id,reward_id,quantity,unit_amount,"
                        + "quantity*unit_amount AS amount,status,delivery_name AS delivery_name_at_funding,"
                        + "delivery_phone AS delivery_phone_at_funding,"
                        + "delivery_address AS delivery_address_at_funding "
                        + "FROM funding ORDER BY funding_id";
                break;
            case "review":
                sql = "SELECT v.review_id,f.supporter_id,f.project_id,r.name AS reward_name,v.rating,v.content "
                        + "FROM review v JOIN funding f ON f.funding_id=v.funding_id "
                        + "JOIN reward r ON r.reward_id=f.reward_id ORDER BY v.review_id";
                break;
            default:
                throw new IllegalArgumentException("검사 대상 테이블이 아닙니다: " + name);
        }
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, sql);
        }
    }

    /**
     * 동시성 검사 전후의 상태를 조회한다.
     *
     * @return [0] 리워드 잔여 수량, [1] 프로젝트의 유효 후원 건수, [2] 프로젝트 모금액
     */
    public long[] fundingState(long projectId, long rewardId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return new long[] {
                JdbcDAO.scalar(connection,
                        "SELECT remaining_quantity FROM reward WHERE reward_id=? AND project_id=?", rewardId, projectId),
                JdbcDAO.scalar(connection,
                        "SELECT COUNT(*) FROM funding WHERE project_id=? AND status='ACTIVE'", projectId),
                JdbcDAO.scalar(connection,
                        "SELECT COALESCE(SUM(quantity*unit_amount),0) FROM funding WHERE project_id=? AND status='ACTIVE'", projectId)
            };
        }
    }

    /** 검사에 사용할 프로젝트의 개설자와 승인 상태를 조회한다. */
    public TableDTO testProject(long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection,
                    "SELECT project_id,maker_id,name,approval_status FROM project WHERE project_id=?", projectId);
        }
    }

    /**
     * 프로젝트의 승인 상태만 조회한다.
     *
     * @return DRAFT/PENDING/APPROVED/REJECTED 중 하나, 프로젝트가 없으면 null
     */
    public String projectStatus(long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT approval_status FROM project WHERE project_id=?")) {
            statement.setLong(1, projectId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("approval_status") : null;
            }
        }
    }

    /**
     * 사전 데이터의 날짜가 오늘 기준으로 올바르게 들어갔는지 확인한다.
     * 오늘 기준으로 진행 중이어야 하는 프로젝트 1, 4, 5의 진행 상태를 계산해서 보여준다.
     */
    public TableDTO testDates() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT CURRENT_DATE AS today,project_id,name,start_date,end_date,
                    CASE WHEN CURRENT_DATE<start_date THEN 'NOT_STARTED'
                         WHEN CURRENT_DATE>end_date THEN 'CLOSED'
                         ELSE 'ONGOING' END AS period_status
                FROM project WHERE project_id IN (1,4,5) ORDER BY project_id
                """);
        }
    }
}
