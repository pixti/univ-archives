package crowdfunding.dao;

import crowdfunding.dto.MemberDTO;
import javax.sql.DataSource;
import java.sql.*;

/**
 * member(회원) 테이블 DAO.
 *
 * <p>메서드는 두 종류로 나뉜다.</p>
 * <ul>
 *   <li>Connection을 인자로 받는 메서드: 서비스 계층의 트랜잭션 안에서 다른 작업과 함께 실행된다.</li>
 *   <li>Connection을 받지 않는 메서드(로그인, 회원가입, 정보 수정): 단일 SQL이므로
 *       연결 풀에서 직접 연결을 얻어 자동 커밋으로 실행한다.</li>
 * </ul>
 */
public class MemberDAO {
    /** 회원 조회 공통 SELECT 절. 비밀번호 열은 조회하지 않는다. */
    private static final String SELECT_MEMBER =
            "SELECT member_id,login_id,role,name,phone,address FROM member ";
    private final DataSource dataSource;

    public MemberDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 회원 번호로 회원을 조회한다.
     *
     * @return 회원 정보, 없으면 null
     */
    public MemberDTO findById(Connection connection, long memberId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_MEMBER + "WHERE member_id=?")) {
            statement.setLong(1, memberId);
            return readMember(statement);
        }
    }

    /**
     * 서포터 회원 행을 잠그고(SELECT ... FOR UPDATE) 조회한다.
     *
     * <p>트랜잭션이 끝날 때까지 다른 트랜잭션은 이 행을 잠글 수 없으므로,
     * 같은 서포터의 요청이 동시에 들어와도 차례대로 처리된다.
     * 조회한 이름·연락처·주소는 후원 당시 배송지로 저장하는 데에도 사용된다.</p>
     *
     * @return 서포터 정보, 서포터가 아니거나 없으면 null
     */
    public MemberDTO lockSupporter(Connection connection, long memberId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                SELECT_MEMBER + "WHERE member_id=? AND role='SUPPORTER' FOR UPDATE")) {
            statement.setLong(1, memberId);
            return readMember(statement);
        }
    }

    /** 조회 결과의 첫 행을 MemberDTO로 변환한다. 결과가 없으면 null을 돌려준다. */
    private MemberDTO readMember(PreparedStatement statement) throws SQLException {
        try (ResultSet rs = statement.executeQuery()) {
            if (!rs.next()) {
                return null;
            }
            return new MemberDTO(rs.getLong("member_id"), rs.getString("login_id"), rs.getString("role"),
                    rs.getString("name"), rs.getString("phone"), rs.getString("address"));
        }
    }

    /**
     * 서포터의 이름·연락처·주소를 수정한다.
     * 이미 등록된 후원의 배송지는 후원 당시 값이 따로 저장되어 있으므로 바뀌지 않는다.
     *
     * @return 수정된 행 수 (서포터가 아니면 0)
     */
    public int updateProfile(long supporterId, String name, String phone, String address) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(true);
            return JdbcDAO.update(connection,
                "UPDATE member SET name=?,phone=?,address=? WHERE member_id=? AND role='SUPPORTER'",
                name, phone, address, supporterId);
        }
    }

    /**
     * 아이디와 비밀번호가 모두 일치하는 회원을 찾는다(로그인).
     *
     * <p>MySQL의 기본 문자열 비교는 대소문자를 구분하지 않으므로,
     * 비밀번호는 CAST(... AS BINARY)로 바이트 단위 비교를 해서 대소문자까지 정확히 확인한다.</p>
     *
     * @return 로그인한 회원 정보, 일치하는 회원이 없으면 null
     */
    public MemberDTO findByLogin(String loginId, String password) throws SQLException {
        String sql = SELECT_MEMBER + "WHERE login_id=? AND CAST(password AS BINARY)=CAST(? AS BINARY)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loginId);
            statement.setString(2, password);
            return readMember(statement);
        }
    }

    /**
     * 서포터 회원가입. 역할은 항상 SUPPORTER로 저장한다
     * (메이커·관리자 계정은 회원가입으로 만들 수 없다).
     *
     * @return 새 회원 번호
     * @throws SQLException 아이디가 중복이면 UNIQUE 제약 위반이 발생한다.
     */
    public long insertSupporter(String loginId, String password, String name, String phone, String address)
            throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(true);
            return JdbcDAO.insert(connection, """
                INSERT INTO member(login_id,password,role,name,phone,address) VALUES (?,?,'SUPPORTER',?,?,?)
                """, loginId, password, name, phone, address);
        }
    }

    /**
     * 현재 비밀번호가 맞을 때만 새 비밀번호로 바꾼다.
     * 확인과 변경을 UPDATE 한 문장의 WHERE 조건으로 처리한다.
     *
     * @return 변경된 행 수 (현재 비밀번호가 틀리면 0)
     */
    public int changePassword(long memberId, String currentPassword, String newPassword) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(true);
            return JdbcDAO.update(connection,
                    "UPDATE member SET password=? WHERE member_id=? AND CAST(password AS BINARY)=CAST(? AS BINARY)",
                    newPassword, memberId, currentPassword);
        }
    }
}
