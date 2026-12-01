package org.example;

import org.example.persistence.PooledDataSource;
import org.example.persistence.dao.BoardDAO;
import org.example.persistence.dto.BoardDTO;
import org.example.service.BoardService;
import org.example.view.BoardView;

import javax.sql.DataSource;
import java.util.List;

/**
 * [2-1 JDBC 프로그래밍과 MVC 모델] 게시판 프로그램의 시작점: 객체를 한 번씩만 만들어 조립하고 전체 글을 출력한다
 * (3-1 커넥션 풀 적용 후의 최종 버전: DAO가 DataSource를 받는다)
 * 해설 · 실행 결과 → README.md
 */
public class Main {
    public static void main(String[] args) {
        DataSource dataSource = PooledDataSource.getDataSource();   // 커넥션 풀 (3주차)
        BoardDAO boardDAO = new BoardDAO(dataSource);               // Persistence 계층
        BoardService boardService = new BoardService(boardDAO);     // Service 계층 (DAO를 주입)
        BoardView boardView = new BoardView();                      // View 계층

        List<BoardDTO> all = boardService.findAll();
        boardView.printAll(all);
    }
}
