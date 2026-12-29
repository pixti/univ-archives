package crowdfunding.dao;

import crowdfunding.dto.TableDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC 실행 코드를 한곳에 모은 유틸리티 클래스.
 *
 * <p>모든 DAO가 PreparedStatement 생성 → 파라미터 바인딩 → 실행 → 자원 해제를
 * 반복하지 않도록 공통 메서드로 제공한다.
 * 파라미터는 항상 {@code ?} 자리표시자로 바인딩하므로 SQL 인젝션을 막을 수 있다.</p>
 *
 * <p>Connection은 호출한 쪽에서 받아서 사용만 하고 닫지 않는다.
 * 그래야 여러 DAO 호출을 하나의 트랜잭션으로 묶을 수 있다.</p>
 */
public final class JdbcDAO {
    /** 정적 메서드만 가진 유틸리티 클래스이므로 객체 생성을 막는다. */
    private JdbcDAO() {
    }

    /** 가변 인자로 받은 값을 순서대로 1번, 2번 ... 자리표시자에 바인딩한다. */
    private static void bind(PreparedStatement statement, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);   // JDBC 파라미터 번호는 1부터 시작한다.
        }
    }

    /**
     * INSERT/UPDATE/DELETE를 실행한다.
     *
     * @return 영향을 받은 행 수. 조건부 UPDATE에서 0이면 "조건이 맞지 않아 변경되지 않음"을 뜻한다.
     */
    public static int update(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            return statement.executeUpdate();
        }
    }

    /**
     * INSERT를 실행하고 AUTO_INCREMENT로 생성된 기본키를 돌려준다.
     *
     * @return 새로 생성된 행의 기본키 값
     */
    public static long insert(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, params);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("생성된 기본키가 없습니다.");
                }
                return keys.getLong(1);
            }
        }
    }

    /**
     * 값 하나(1행 1열)를 돌려주는 SELECT를 실행한다. COUNT(*) 조회 등에 사용한다.
     *
     * @return 첫 번째 행의 첫 번째 열 값
     */
    public static long scalar(Connection connection, String sql, Object... params) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("조회 결과가 없습니다.");
                }
                return rs.getLong(1);
            }
        }
    }

    /**
     * SELECT 결과 전체를 {@link TableDTO}로 변환한다.
     *
     * <p>ResultSetMetaData로 열 이름(별칭 포함)을 읽어 오기 때문에
     * 어떤 SELECT 문이든 같은 메서드로 표 형태 결과를 만들 수 있다.</p>
     */
    public static TableDTO query(Connection connection, String sql, Object... params) throws SQLException {
        TableDTO table = new TableDTO();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                // 1. 열 이름 읽기 (getColumnLabel은 AS 별칭을 우선한다)
                ResultSetMetaData metadata = rs.getMetaData();
                for (int i = 1; i <= metadata.getColumnCount(); i++) {
                    table.getColumns().add(metadata.getColumnLabel(i));
                }
                // 2. 행 데이터 읽기 (모든 값을 문자열로, NULL은 "NULL"로 표시)
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    for (int i = 1; i <= metadata.getColumnCount(); i++) {
                        String value = rs.getString(i);
                        row.add(value == null ? "NULL" : value);
                    }
                    table.getRows().add(row);
                }
            }
        }
        return table;
    }
}
