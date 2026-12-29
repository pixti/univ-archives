package crowdfunding.support;

import crowdfunding.dao.JdbcDAO;
import org.apache.ibatis.io.Resources;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/**
 * 테이블 생성과 사전(시연용) 데이터 입력을 담당하는 클래스.
 *
 * <p>클래스패스의 sql/schema.sql(테이블 정의)과 sql/seed.sql(사전 데이터)을 읽어 실행한다.
 * 사전 데이터의 날짜는 CURDATE() 기준 상대 날짜이므로,
 * 초기화한 날을 기준으로 진행 중·마감·시작 전 프로젝트가 항상 같은 모습으로 만들어진다.</p>
 */
public class DatabaseInitializer {
    private final DataSource dataSource;

    public DatabaseInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 테이블이 없으면 만들고, 모든 테이블이 비어 있을 때만 사전 데이터를 넣는다.
     * 이미 데이터가 있으면 아무것도 지우지 않는다.
     *
     * @return 사전 데이터를 새로 넣었으면 true, 기존 데이터가 있어서 건너뛰었으면 false
     */
    public boolean initialize() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            // schema.sql은 CREATE TABLE IF NOT EXISTS이므로 여러 번 실행해도 안전하다.
            executeResource(connection, "sql/schema.sql");

            String[] tables = {"member", "category", "project", "reward", "funding", "review", "project_like"};
            // 테이블 이름은 위 배열의 고정값이므로 문자열로 붙여도 안전하다.
            for (String table : tables) {
                if (JdbcDAO.scalar(connection, "SELECT COUNT(*) FROM " + table) > 0) {
                    return false;
                }
            }

            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                // 사전 데이터 입력은 하나의 트랜잭션: 중간에 실패하면 전부 취소된다.
                executeResource(connection, "sql/seed.sql");
                connection.commit();
                return true;
            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                // 연결 풀로 돌아갈 연결이므로 원래 자동 커밋 설정으로 되돌린다.
                connection.setAutoCommit(autoCommit);
            }
        }
    }

    /**
     * 모든 테이블을 삭제하고 다시 만든 뒤 사전 데이터를 넣는다 (시연 전 초기화).
     * 시연·검사 중에 추가된 데이터는 모두 사라진다.
     */
    public void reset() throws Exception {
        // SQL 파일을 먼저 읽어 두고 테이블을 삭제한다.
        String schema = readResource("sql/schema.sql");
        String seed = readResource("sql/seed.sql");
        // 외래키 제약 때문에 참조하는 테이블(자식)부터 삭제한다.
        String[] tables = {"review", "project_like", "funding", "reward", "project", "category", "member"};

        try (Connection connection = dataSource.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                for (String table : tables) {
                    statement.executeUpdate("DROP TABLE IF EXISTS " + table);
                }
            }
            executeSql(connection, schema);

            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                executeSql(connection, seed);
                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(autoCommit);
            }
        }
    }

    /** 클래스패스의 SQL 파일을 읽어 실행한다. */
    private void executeResource(Connection connection, String fileName) throws Exception {
        executeSql(connection, readResource(fileName));
    }

    /**
     * 클래스패스의 SQL 파일을 문자열로 읽는다.
     * "--"로 시작하는 주석 줄은 빼고 읽는다.
     */
    private String readResource(String fileName) throws Exception {
        StringBuilder sql = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                Resources.getResourceAsStream(fileName), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().startsWith("--")) {
                    sql.append(line).append('\n');
                }
            }
        }
        return sql.toString();
    }

    /**
     * 여러 SQL 문이 들어 있는 문자열을 세미콜론(;) 기준으로 나누어 한 문장씩 실행한다.
     * JDBC의 Statement는 기본적으로 한 번에 한 문장만 실행할 수 있기 때문이다.
     * (SQL 문자열 값 안에 세미콜론이 있으면 안 된다.)
     */
    private void executeSql(Connection connection, String sql) throws Exception {
        for (String query : sql.split(";")) {
            if (!query.trim().isEmpty()) {
                try (Statement statement = connection.createStatement()) {
                    statement.execute(query);
                }
            }
        }
    }
}
