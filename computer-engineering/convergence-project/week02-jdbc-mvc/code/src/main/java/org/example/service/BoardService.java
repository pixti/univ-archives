package org.example.service;

import org.example.persistence.dao.BoardDAO;
import org.example.persistence.dto.BoardDTO;

import java.util.List;

/**
 * [2-1 JDBC 프로그래밍과 MVC 모델] Service 계층: 비즈니스 로직. 관련 DAO를 생성자로 받아(의존성 주입) 사용한다
 * 해설 · 실행 결과 → README.md
 */
public class BoardService {
    private final BoardDAO boardDAO;

    public BoardService(BoardDAO boardDAO) {   // 의존성 주입: DAO를 안에서 new 하지 않고 밖에서 받는다
        this.boardDAO = boardDAO;
    }

    public List<BoardDTO> findAll() {
        List<BoardDTO> all = boardDAO.findAll();
        return all;
    }
}
