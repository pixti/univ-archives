package crowdfunding.dao;

import crowdfunding.dto.TableDTO;
import javax.sql.DataSource;
import java.sql.*;
import crowdfunding.dto.RewardDTO;
import crowdfunding.dto.RewardImageDTO;
import java.util.ArrayList;
import java.util.List;

/**
 * reward(리워드) 테이블 DAO.
 *
 * <p>동시성 제어의 핵심 SQL이 이 클래스에 있다.</p>
 * <ul>
 *   <li>{@link #findForUpdate}: 리워드 행을 잠가(SELECT ... FOR UPDATE) 같은 리워드에 대한
 *       신청이 동시에 들어와도 한 트랜잭션씩 차례로 처리되게 한다.</li>
 *   <li>{@link #decreaseIfAvailable}: 남은 수량이 충분할 때만 재고를 줄이는 조건부 UPDATE.
 *       반환값이 0이면 재고 부족으로 판단한다.</li>
 * </ul>
 * 리워드 수정·삭제·이미지 변경은 프로젝트가 DRAFT(작성 중) 또는 REJECTED(거절됨)일 때만 가능하도록
 * WHERE 조건에 승인 상태를 넣어 두었다. 승인 신청 이후에는 내용을 바꿀 수 없다.
 */
public class RewardDAO {
    private final DataSource dataSource;

    public RewardDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 이미지 없이 리워드를 등록한다. 처음에는 남은 수량 = 전체 수량이다.
     *
     * @return 새 reward_id
     */
    public long insert(Connection connection, long projectId, String name, String description,
                       long amount, int quantity, Date deliveryDate) throws SQLException {
        return JdbcDAO.insert(connection, """
            INSERT INTO reward(project_id,name,description,amount,total_quantity,remaining_quantity,delivery_date)
            VALUES (?,?,?,?,?,?,?)
            """, projectId, name, description, amount, quantity, quantity, deliveryDate);
    }

    /**
     * 리워드 1개 금액을 조회한다. 리워드가 이 프로젝트에 속하지 않으면 0을 돌려준다
     * (MAX 집계는 대상 행이 없으면 NULL이므로 COALESCE로 0 처리).
     */
    public long findAmount(Connection connection, long projectId, long rewardId) throws SQLException {
        return JdbcDAO.scalar(connection,
            "SELECT COALESCE(MAX(amount),0) FROM reward WHERE reward_id=? AND project_id=?", rewardId, projectId);
    }

    /**
     * 리워드 행을 잠그고(FOR UPDATE) 금액과 남은 수량을 읽는다.
     * 트랜잭션이 커밋 또는 롤백될 때까지 다른 트랜잭션은 이 행을 잠글 수 없어 기다린다.
     *
     * @return 리워드 정보, 이 프로젝트의 리워드가 아니면 null
     */
    public RewardDTO findForUpdate(Connection connection, long projectId, long rewardId) throws SQLException {
        String sql = """
            SELECT reward_id,project_id,amount,remaining_quantity
            FROM reward WHERE reward_id=? AND project_id=? FOR UPDATE
            """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, rewardId);
            statement.setLong(2, projectId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                RewardDTO reward = new RewardDTO();
                reward.setRewardId(result.getLong("reward_id"));
                reward.setProjectId(result.getLong("project_id"));
                reward.setAmount(result.getLong("amount"));
                reward.setRemainingQuantity(result.getInt("remaining_quantity"));
                return reward;
            }
        }
    }

    /**
     * 남은 수량이 신청 수량 이상이고 프로젝트가 펀딩 기간 중일 때만 재고를 줄인다.
     * 조건 검사와 차감을 한 문장으로 처리하므로 재고가 음수가 되는 일이 없다.
     *
     * @return 1이면 차감 성공, 0이면 재고 부족 또는 펀딩 기간이 아님
     */
    public int decreaseIfAvailable(Connection connection, long projectId, long rewardId, int quantity) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE reward r JOIN project p ON p.project_id=r.project_id
            SET r.remaining_quantity=r.remaining_quantity-?
            WHERE r.reward_id=? AND p.project_id=? AND r.remaining_quantity>=?
              AND p.approval_status='APPROVED' AND CURRENT_DATE BETWEEN p.start_date AND p.end_date
            """, quantity, rewardId, projectId, quantity);
    }

    /**
     * 후원 취소 시 재고를 되돌린다. 전체 수량을 넘지 않을 때만 증가시킨다.
     *
     * @return 1이면 성공
     */
    public int restoreQuantity(Connection connection, long rewardId, int quantity) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE reward SET remaining_quantity=remaining_quantity+?
            WHERE reward_id=? AND remaining_quantity+?<=total_quantity
            """, quantity, rewardId, quantity);
    }

    /**
     * 메이커의 리워드별 신청 수량과 남은 수량.
     * 후원이 없는 리워드도 보이도록 LEFT JOIN을 사용하고, 유효한(ACTIVE) 후원 수량만 합산한다.
     */
    public TableDTO statusByMaker(long makerId) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return JdbcDAO.query(connection, """
                SELECT p.project_id,p.name AS project_name,r.reward_id,r.name AS reward_name,r.amount,
                  r.total_quantity,COALESCE(SUM(f.quantity),0) AS requested_quantity,r.remaining_quantity
                FROM project p JOIN reward r ON r.project_id=p.project_id
                LEFT JOIN funding f ON f.reward_id=r.reward_id AND f.status='ACTIVE'
                WHERE p.maker_id=? GROUP BY p.project_id,r.reward_id ORDER BY p.project_id,r.reward_id
                """, makerId);
        }
    }

    /** 이미지 정보까지 포함해 리워드를 등록한다. 이미지가 없으면 이미지 열은 NULL로 저장된다. */
    public long insert(Connection connection, long projectId, RewardDTO reward) throws SQLException {
        return JdbcDAO.insert(connection, """
            INSERT INTO reward(project_id,name,description,amount,total_quantity,remaining_quantity,delivery_date,
                               image_name,image_type,image_data)
            VALUES (?,?,?,?,?,?,?,?,?,?)
            """, projectId, reward.getName(), reward.getDescription(), reward.getAmount(),
                reward.getQuantity(), reward.getQuantity(), reward.getDeliveryDate(),
                reward.getImageName(), reward.getImageType(), reward.getImageData());
    }

    /**
     * 리워드를 수정한다. 본인 프로젝트이고 DRAFT/REJECTED 상태일 때만 수정된다.
     * 새 이미지가 함께 들어온 경우에만 이미지 열도 바꾸고, 아니면 기존 이미지를 유지한다.
     * 수정하면 남은 수량도 새 전체 수량으로 다시 설정된다(승인 전이라 후원이 없기 때문).
     *
     * @return 수정된 행 수 (0이면 권한이 없거나 수정할 수 없는 상태)
     */
    public int update(Connection connection, long makerId, long rewardId, RewardDTO reward) throws SQLException {
        boolean newImage = reward.getImageData() != null;
        // 이미지가 있을 때만 SET 절에 이미지 열 3개를 추가한다.
        String sql = """
            UPDATE reward r JOIN project p ON p.project_id=r.project_id
            SET r.name=?,r.description=?,r.amount=?,r.total_quantity=?,r.remaining_quantity=?,r.delivery_date=?
            """ + (newImage ? ",r.image_name=?,r.image_type=?,r.image_data=? " : " ") + """
            WHERE r.reward_id=? AND p.maker_id=? AND p.approval_status IN ('DRAFT','REJECTED')
            """;
        if (newImage) {
            return JdbcDAO.update(connection, sql, reward.getName(), reward.getDescription(), reward.getAmount(),
                    reward.getQuantity(), reward.getQuantity(), reward.getDeliveryDate(),
                    reward.getImageName(), reward.getImageType(), reward.getImageData(), rewardId, makerId);
        }
        return JdbcDAO.update(connection, sql, reward.getName(), reward.getDescription(), reward.getAmount(),
                reward.getQuantity(), reward.getQuantity(), reward.getDeliveryDate(), rewardId, makerId);
    }

    /**
     * 리워드를 삭제한다. 본인 프로젝트이고 DRAFT/REJECTED 상태일 때만 삭제된다.
     *
     * @return 삭제된 행 수
     */
    public int delete(Connection connection, long makerId, long rewardId) throws SQLException {
        return JdbcDAO.update(connection, """
            DELETE r FROM reward r JOIN project p ON p.project_id=r.project_id
            WHERE r.reward_id=? AND p.maker_id=? AND p.approval_status IN ('DRAFT','REJECTED')
            """, rewardId, makerId);
    }

    /**
     * 프로젝트의 리워드 목록을 조회한다.
     * 용량이 큰 이미지 바이트(image_data)는 읽지 않고, 이미지가 있는지 여부(has_image)만 계산한다.
     */
    public List<RewardDTO> listByProject(Connection connection, long projectId) throws SQLException {
        String sql = """
            SELECT reward_id,project_id,name,description,amount,total_quantity,remaining_quantity,
                   delivery_date,image_name,image_type,(image_data IS NOT NULL) AS has_image
            FROM reward WHERE project_id=? ORDER BY reward_id
            """;
        List<RewardDTO> rewards = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    RewardDTO r = new RewardDTO();
                    r.setRewardId(rs.getLong("reward_id"));
                    r.setProjectId(rs.getLong("project_id"));
                    r.setName(rs.getString("name"));
                    r.setDescription(rs.getString("description"));
                    r.setAmount(rs.getLong("amount"));
                    // quantity(등록할 때 입력한 "제공 수량")에도 전체 수량을 넣어 둔다.
                    r.setQuantity(rs.getInt("total_quantity"));
                    r.setTotalQuantity(rs.getInt("total_quantity"));
                    r.setRemainingQuantity(rs.getInt("remaining_quantity"));
                    r.setDeliveryDate(rs.getDate("delivery_date"));
                    r.setImageName(rs.getString("image_name"));
                    r.setImageType(rs.getString("image_type"));
                    r.setHasImage(rs.getBoolean("has_image"));
                    rewards.add(r);
                }
            }
        }
        return rewards;
    }

    /**
     * 리워드가 속한 프로젝트 번호를 조회한다.
     *
     * @return 프로젝트 번호, 리워드가 없으면 0
     */
    public long findProjectId(Connection connection, long rewardId) throws SQLException {
        return JdbcDAO.scalar(connection,
                "SELECT COALESCE(MAX(project_id),0) FROM reward WHERE reward_id=?", rewardId);
    }

    /**
     * 리워드의 대표 이미지(파일 이름, 형식, 바이트)를 조회한다(다운로드용).
     *
     * @return 이미지 정보, 이미지가 없으면 null
     */
    public RewardImageDTO findImage(Connection connection, long rewardId) throws SQLException {
        String sql = "SELECT image_name,image_type,image_data FROM reward WHERE reward_id=? AND image_data IS NOT NULL";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, rewardId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new RewardImageDTO(rewardId, rs.getString("image_name"),
                        rs.getString("image_type"), rs.getBytes("image_data"));
            }
        }
    }

    /**
     * 리워드의 대표 이미지를 등록하거나 교체한다.
     * 본인 프로젝트이고 DRAFT/REJECTED 상태일 때만 바뀐다.
     *
     * @return 변경된 행 수 (0이면 권한이 없거나 변경할 수 없는 상태)
     */
    public int updateImage(Connection connection, long makerId, RewardImageDTO image) throws SQLException {
        return JdbcDAO.update(connection, """
            UPDATE reward r JOIN project p ON p.project_id=r.project_id
            JOIN member m ON m.member_id=p.maker_id
            SET r.image_name=?,r.image_type=?,r.image_data=?
            WHERE r.reward_id=? AND p.maker_id=? AND m.role='MAKER'
              AND p.approval_status IN ('DRAFT','REJECTED')
            """, image.getName(), image.getType(), image.getData(), image.getRewardId(), makerId);
    }
}
