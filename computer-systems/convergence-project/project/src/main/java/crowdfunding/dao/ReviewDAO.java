package crowdfunding.dao;

import java.sql.*;
import crowdfunding.dto.TableDTO;

/**
 * review(리뷰) 테이블 DAO.
 *
 * <p>리뷰는 후원(funding) 한 건에 하나씩 연결된다.
 * 리뷰 작성 자격(마감·성공 프로젝트, 본인 후원)은 서비스 계층에서 검사한다.</p>
 */
public class ReviewDAO {
    /**
     * 리뷰를 등록한다.
     *
     * @param fundingId 리뷰를 다는 후원 번호
     * @param rating    별점 (1~5)
     * @param content   리뷰 내용
     * @return 새로 생성된 review_id
     */
    public long insert(Connection connection, long fundingId, int rating, String content) throws SQLException {
        return JdbcDAO.insert(connection,
            "INSERT INTO review(funding_id,rating,content) VALUES (?,?,?)", fundingId, rating, content);
    }

    /**
     * 프로젝트의 리뷰 목록을 최신순으로 조회한다.
     * review → funding → reward/member 순으로 조인해 리워드명과 작성자 이름을 함께 가져온다.
     */
    public TableDTO listByProject(Connection connection, long projectId) throws SQLException {
        return JdbcDAO.query(connection, """
            SELECT v.review_id,r.name AS reward_name,v.rating,v.content,m.name AS supporter_name,v.created_at
            FROM review v JOIN funding f ON f.funding_id=v.funding_id
            JOIN reward r ON r.reward_id=f.reward_id JOIN member m ON m.member_id=f.supporter_id
            WHERE f.project_id=? ORDER BY v.created_at DESC,v.review_id DESC
            """, projectId);
    }

    /**
     * 프로젝트의 리뷰 개수와 평균 별점을 구한다.
     * 리뷰가 없으면 AVG가 NULL이 되므로 COALESCE로 0을 돌려준다.
     *
     * @return [0] 리뷰 개수, [1] 평균 별점
     */
    public double[] summary(Connection connection, long projectId) throws SQLException {
        String sql = """
            SELECT COUNT(*) AS cnt,COALESCE(AVG(v.rating),0) AS avg_rating
            FROM review v JOIN funding f ON f.funding_id=v.funding_id WHERE f.project_id=?
            """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, projectId);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next(); // 집계 함수 결과는 항상 1행이다.
                return new double[] {rs.getLong("cnt"), rs.getDouble("avg_rating")};
            }
        }
    }
}
