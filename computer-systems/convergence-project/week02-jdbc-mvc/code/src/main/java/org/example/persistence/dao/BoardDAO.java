package org.example.persistence.dao;

import org.example.persistence.dto.BoardDTO;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * [2-1 JDBC 프로그래밍과 MVC 모델] DAO: BOARD 테이블을 조회해 BoardDTO 목록으로 돌려준다
 * (3-1에서 DriverManager 대신 커넥션 풀(DataSource)에서 커넥션을 빌리도록 바꾼 버전)
 * 해설 · 실행 결과 → README.md
 */
public class BoardDAO {
    private final DataSource ds;

    // 롬복 @RequiredArgsConstructor를 붙이면 이 생성자를 자동으로 만들어 준다
    public BoardDAO(DataSource ds) {
        this.ds = ds;
    }

    public List<BoardDTO> findAll() {
        String sql = "SELECT * FROM BOARD";
        List<BoardDTO> boardDTOs = new ArrayList<>();

        try (
                Connection conn = ds.getConnection();   // 풀에서 빌린다. close()하면 풀에 반납된다
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                BoardDTO boardDTO = new BoardDTO();

                Long id = rs.getLong("id");
                String title = rs.getString("title");
                String writer = rs.getString("writer");
                String contents = rs.getString("contents");
                LocalDateTime regdate = rs.getTimestamp("regdate").toLocalDateTime();
                int hit = rs.getInt(6);   // 열 번호는 1부터 센다 (6번째 열 = hit)

                // 쿼리 결과를 DTO에 넣는 것은 자동이 아니다. setter로 직접 넣는다
                boardDTO.setId(id);
                boardDTO.setTitle(title);
                boardDTO.setWriter(writer);
                boardDTO.setContents(contents);
                boardDTO.setRegdate(regdate);
                boardDTO.setHit(hit);

                boardDTOs.add(boardDTO);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return boardDTOs;
    }
}
