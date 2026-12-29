import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

/**
 * [1-1 DB 프로그래밍 기초] JDBC로 mydb의 BOARD 테이블을 조회해 출력한다 (MySQL 연동 테스트)
 * 해설 · 실행 결과 → README.md
 */
public class JdbcSelectExample {
    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            // Class.forName("com.mysql.jdbc.Driver");   // 예전 드라이버 이름 (지금은 deprecated)
            Class.forName("com.mysql.cj.jdbc.Driver");   // JDBC 4.0 이후로는 생략해도 된다

            // 연결이 안 되면 아래 주석의 url(옵션을 붙인 것)로 바꿔서 실행해 본다
            // String url = "jdbc:mysql://localhost/mydb?characterEncoding=utf8&serverTimezone=UTC&useSSL=false";
            String url = "jdbc:mysql://localhost/mydb";
            conn = DriverManager.getConnection(url, "root", "your_password");   // ⚠ 자기 계정 · 비밀번호로 바꾼다

            String query = "SELECT * FROM BOARD";

            stmt = conn.createStatement();
            rs = stmt.executeQuery(query);
            while (rs.next()) {
                String id = rs.getString("id");
                String title = rs.getString("title");
                String writer = rs.getString("writer");
                String contents = rs.getString("contents");
                LocalDateTime regdate = rs.getTimestamp("regdate").toLocalDateTime();
                System.out.printf("%s | %s | %s | %s | %s \n", id, title, writer, contents, regdate.toString());
                System.out.println("-------------------------------------");
            }
        } catch (ClassNotFoundException e) {   // 드라이버(mysql-connector-j)가 클래스패스에 없을 때
            e.printStackTrace();
        } catch (SQLException e) {             // 접속 실패, SQL 오류 등
            System.out.println("error : " + e);
        } finally {
            // 연 순서의 역순(ResultSet → Statement → Connection)으로 닫는다
            try {
                if (rs != null && !rs.isClosed()) {       // 원본: conn != null && !rs.isClosed()
                    rs.close();
                }
                if (stmt != null && !stmt.isClosed()) {   // 원본: conn != null && !stmt.isClosed()
                    stmt.close();
                }
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
