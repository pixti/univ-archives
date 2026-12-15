package crowdfunding.dao;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * project_like(프로젝트 좋아요) 테이블 DAO.
 *
 * <p>(member_id, project_id)에 UNIQUE 제약이 있어서
 * 한 서포터는 한 프로젝트에 좋아요를 하나만 누를 수 있다.
 * 좋아요 "토글"은 서비스 계층에서 exists로 확인한 뒤 insert 또는 delete를 호출하는 방식이다.</p>
 *
 * <p>모든 메서드는 호출한 쪽이 넘겨준 Connection을 사용하므로,
 * 트랜잭션의 시작·커밋은 서비스 계층이 책임진다.</p>
 */
public class LikeDAO {
    /**
     * 해당 회원이 이 프로젝트에 이미 좋아요를 눌렀는지 확인한다.
     *
     * @return 좋아요가 있으면 true
     */
    public boolean exists(Connection connection, long memberId, long projectId) throws SQLException {
        return JdbcDAO.scalar(connection,
                "SELECT COUNT(*) FROM project_like WHERE member_id=? AND project_id=?", memberId, projectId) > 0;
    }

    /**
     * 좋아요를 추가한다.
     *
     * @return 새로 생성된 project_like_id
     */
    public long insert(Connection connection, long memberId, long projectId) throws SQLException {
        return JdbcDAO.insert(connection,
                "INSERT INTO project_like(member_id,project_id) VALUES (?,?)", memberId, projectId);
    }

    /**
     * 좋아요를 취소한다.
     *
     * @return 삭제된 행 수 (0 또는 1)
     */
    public int delete(Connection connection, long memberId, long projectId) throws SQLException {
        return JdbcDAO.update(connection,
                "DELETE FROM project_like WHERE member_id=? AND project_id=?", memberId, projectId);
    }
}
