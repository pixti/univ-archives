package crowdfunding.dao;

import crowdfunding.dto.TableDTO;
import javax.sql.DataSource;
import java.sql.*;

/**
 * project(프로젝트) 테이블 DAO.
 *
 * <p>승인 상태 흐름</p>
 * <pre>
 *   DRAFT(작성 중) --승인 신청--> PENDING(승인 대기) --승인--> APPROVED(승인됨)
 *                                      |
 *                                      +--거절--> REJECTED(거절됨) --수정 후 재신청--> PENDING
 * </pre>
 * 상태를 바꾸는 UPDATE문은 모두 WHERE 절에 "현재 상태 조건"을 넣어 두었다.
 * 예를 들어 승인은 PENDING일 때만 된다. 반환값(변경된 행 수)이 0이면
 * 조건이 맞지 않았다는 뜻이므로 서비스 계층에서 실패로 처리한다.
 */
public class ProjectDAO {
    private final DataSource dataSource;

    public ProjectDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 프로젝트 기본 정보를 DRAFT 상태로 등록한다.
     * 리워드와 대표 이미지를 준비한 뒤 승인 신청해야 관리자에게 보인다.
     *
     * @return 새 project_id
     */
    public long insert(Connection connection, long makerId, long categoryId, String name,
                       String description, long targetAmount, Date startDate, Date endDate) throws SQLException {
        return JdbcDAO.insert(connection, """
            INSERT INTO project(maker_id,category_id,name,description,target_amount,start_date,end_date,approval_status)
            VALUES (?,?,?,?,?,?,?,'DRAFT')
            """, makerId, categoryId, name, description, targetAmount, startDate, endDate);
    }

    /**
     * 본인 프로젝트이고 수정 가능한 상태(DRAFT/REJECTED)인지 확인하면서 그 행을 잠근다.
     * 잠금 덕분에 확인한 뒤 같은 트랜잭션 안에서 처리하는 동안 다른 요청이 상태를 바꿀 수 없다.
     *
     * @return 수정할 수 있으면 true
     */
    public boolean isEditable(Connection connection, long makerId, long projectId) throws SQLException {
        String sql = """
            SELECT project_id FROM project WHERE project_id=? AND maker_id=?
            AND approval_status IN ('DRAFT','REJECTED') FOR UPDATE
            """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            statement.setLong(2, makerId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    // 본인 프로젝트의 승인 상태를 돌려준다. 없거나 남의 프로젝트이면 null이다.
    public String ownApprovalStatus(Connection connection, long makerId, long projectId) throws SQLException {
        String sql = "SELECT approval_status FROM project WHERE project_id=? AND maker_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            statement.setLong(2, makerId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getString(1) : null;
            }
        }
    }

    /**
     * 승인 신청: DRAFT/REJECTED → PENDING.
     * 리워드가 2개 이상이고 대표 이미지가 있는 리워드가 1개 이상일 때만 신청된다.
     * 다시 신청하는 경우를 위해 이전 거절 사유와 승인 정보는 지운다.
     *
     * @return 변경된 행 수 (0이면 조건 불충족)
     */
    public int submit(Connection connection, long makerId, long projectId) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE project SET approval_status='PENDING',rejection_reason=NULL,approved_by=NULL,approved_at=NULL
            WHERE project_id=? AND maker_id=? AND approval_status IN ('DRAFT','REJECTED')
              AND (SELECT COUNT(*) FROM reward WHERE project_id=?) >= 2
              AND EXISTS (SELECT 1 FROM reward WHERE project_id=?
                          AND image_data IS NOT NULL AND OCTET_LENGTH(image_data)>0)
            """, projectId, makerId, projectId, projectId);
    }

    // 프로젝트의 승인 상태를 돌려준다. 프로젝트가 없으면 null이다.
    public String approvalStatus(Connection connection, long projectId) throws SQLException {
        String sql = "SELECT approval_status FROM project WHERE project_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? rows.getString(1) : null;
            }
        }
    }

    /**
     * 승인: PENDING → APPROVED. 승인한 관리자와 승인 시각을 기록한다.
     * 신청 조건(리워드 2개 이상, 대표 이미지)을 승인 시점에 한 번 더 확인한다.
     *
     * @return 변경된 행 수 (0이면 승인 대기 상태가 아니거나 조건 불충족)
     */
    public int approve(Connection connection, long adminId, long projectId) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE project SET approval_status='APPROVED',rejection_reason=NULL,
                approved_by=?,approved_at=CURRENT_TIMESTAMP
            WHERE project_id=? AND approval_status='PENDING'
              AND (SELECT COUNT(*) FROM reward WHERE project_id=?) >= 2
              AND EXISTS (SELECT 1 FROM reward WHERE project_id=?
                          AND image_data IS NOT NULL AND OCTET_LENGTH(image_data)>0)
            """, adminId, projectId, projectId, projectId);
    }

    /**
     * 지금 이 프로젝트에 후원할 수 있는지 확인하고, 안 되면 그 이유를 코드로 돌려준다.
     *
     * @return OPEN(후원 가능), PROJECT_NOT_APPROVED, PROJECT_NOT_STARTED, PROJECT_CLOSED, PROJECT_NOT_FOUND 중 하나
     */
    public String fundingAvailability(Connection connection, long projectId) throws SQLException {
        String sql = """
            SELECT CASE
                WHEN approval_status<>'APPROVED' THEN 'PROJECT_NOT_APPROVED'
                WHEN CURRENT_DATE<start_date THEN 'PROJECT_NOT_STARTED'
                WHEN CURRENT_DATE>end_date THEN 'PROJECT_CLOSED'
                ELSE 'OPEN'
            END AS availability
            FROM project WHERE project_id=?
            """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("availability") : "PROJECT_NOT_FOUND";
            }
        }
    }

    /**
     * 리뷰를 쓸 수 있는 프로젝트인지 확인한다.
     * 조건: 승인됨 + 종료일이 지남(마감) + 유효 후원 합계가 목표 금액 이상(펀딩 성공).
     */
    public boolean canReview(Connection connection, long projectId) throws SQLException {
        return JdbcDAO.scalar(connection, """
            SELECT COUNT(*) FROM project p WHERE p.project_id=? AND p.approval_status='APPROVED'
              AND p.end_date<CURRENT_DATE
              AND (SELECT COALESCE(SUM(f.quantity*f.unit_amount),0) FROM funding f
                   WHERE f.project_id=p.project_id AND f.status='ACTIVE') >= p.target_amount
            """, projectId) == 1;
    }

    /**
     * 메이커의 프로젝트별 모금액·달성률·후원 건수.
     * 후원이 없는 프로젝트도 보이도록 LEFT JOIN을 쓰고, JOIN 조건에 ACTIVE를 넣어 취소된 후원은 빼고 센다.
     */
    public TableDTO fundingStatus(long makerId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT p.project_id,p.name,p.approval_status,p.target_amount,
                  COALESCE(SUM(f.quantity*f.unit_amount),0) AS total_amount,
                  ROUND(COALESCE(SUM(f.quantity*f.unit_amount),0)*100.0/p.target_amount,2) AS achievement_percent,
                  COUNT(f.funding_id) AS supporters
                FROM project p LEFT JOIN funding f ON f.project_id=p.project_id AND f.status='ACTIVE'
                WHERE p.maker_id=? GROUP BY p.project_id ORDER BY p.project_id
                """, makerId);
        }
    }

    /**
     * 프로젝트 기본 정보를 수정한다. 본인 프로젝트이고 DRAFT/REJECTED 상태일 때만 수정된다.
     * 승인 상태는 바꾸지 않는다(재신청은 {@link #submit}을 함께 호출).
     *
     * @return 수정된 행 수
     */
    public int update(Connection connection, long makerId, long projectId, long categoryId, String name,
                      String description, long targetAmount, Date startDate, Date endDate) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE project SET category_id=?,name=?,description=?,target_amount=?,start_date=?,end_date=?
            WHERE project_id=? AND maker_id=? AND approval_status IN ('DRAFT','REJECTED')
            """, categoryId, name, description, targetAmount, startDate, endDate, projectId, makerId);
    }

    /**
     * 거절: PENDING → REJECTED. 메이커가 확인할 수 있도록 거절 사유를 저장한다.
     *
     * @return 변경된 행 수 (0이면 승인 대기 상태가 아님)
     */
    public int reject(Connection connection, long projectId, String reason) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE project SET approval_status='REJECTED',rejection_reason=?,approved_by=NULL,approved_at=NULL
            WHERE project_id=? AND approval_status='PENDING'
            """, reason, projectId);
    }

    /** 승인 대기(PENDING) 프로젝트 목록. 먼저 등록된 것부터 보여주며 리워드 개수도 함께 보여준다. */
    public TableDTO pendingList() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT p.project_id,p.name,m.name AS maker_name,c.name AS category,p.target_amount,
                  p.start_date,p.end_date,
                  (SELECT COUNT(*) FROM reward r WHERE r.project_id=p.project_id) AS reward_count,
                  p.created_at
                FROM project p JOIN member m ON m.member_id=p.maker_id
                JOIN category c ON c.category_id=p.category_id
                WHERE p.approval_status='PENDING' ORDER BY p.created_at,p.project_id
                """);
        }
    }

    /**
     * 전체 프로젝트의 등록·승인 현황(관리자용).
     * 승인자 이름을 보여주기 위해 member 테이블을 한 번 더 조인한다(별칭 a).
     * 아직 승인되지 않은 프로젝트도 나오도록 LEFT JOIN을 사용한다.
     */
    public TableDTO registrationStatus() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT p.project_id,p.name,m.name AS maker_name,p.created_at,p.approval_status,
                  p.rejection_reason,a.name AS approved_by,p.approved_at
                FROM project p JOIN member m ON m.member_id=p.maker_id
                LEFT JOIN member a ON a.member_id=p.approved_by
                ORDER BY p.created_at DESC,p.project_id DESC
                """);
        }
    }

    /**
     * 메이커 본인의 프로젝트 목록. 승인 상태, 거절 사유, 모금 현황, 펀딩 결과를 함께 보여준다.
     * 펀딩 결과는 오늘 날짜를 기준으로 계산한다(UPCOMING/ONGOING/SUCCESS/FAILED, 승인 전이면 '-').
     */
    public TableDTO myProjects(long makerId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT p.project_id,p.name,c.name AS category,p.approval_status,p.rejection_reason,
                  p.target_amount,p.start_date,p.end_date,
                  COALESCE(f.total_amount,0) AS total_amount,
                  ROUND(COALESCE(f.total_amount,0)*100.0/p.target_amount,2) AS achievement_percent,
                  COALESCE(f.supporters,0) AS supporters,
                  CASE WHEN p.approval_status<>'APPROVED' THEN '-'
                       WHEN p.start_date>CURRENT_DATE THEN 'UPCOMING'
                       WHEN p.end_date>=CURRENT_DATE THEN 'ONGOING'
                       WHEN COALESCE(f.total_amount,0)>=p.target_amount THEN 'SUCCESS'
                       ELSE 'FAILED' END AS funding_result
                FROM project p JOIN category c ON c.category_id=p.category_id
                LEFT JOIN (SELECT project_id,SUM(quantity*unit_amount) AS total_amount,COUNT(*) AS supporters
                           FROM funding WHERE status='ACTIVE' GROUP BY project_id) f
                  ON f.project_id=p.project_id
                WHERE p.maker_id=? ORDER BY p.project_id DESC
                """, makerId);
        }
    }

    /** 프로젝트 개설자(메이커)의 이름·연락처·주소 (관리자 화면의 "개설자" 표). */
    public TableDTO makerInfo(long projectId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT p.project_id,p.name AS project_name,p.approval_status,
                  m.member_id AS maker_id,m.name AS maker_name,m.phone AS maker_phone,m.address AS maker_address
                FROM project p JOIN member m ON m.member_id=p.maker_id WHERE p.project_id=?
                """, projectId);
        }
    }
}
