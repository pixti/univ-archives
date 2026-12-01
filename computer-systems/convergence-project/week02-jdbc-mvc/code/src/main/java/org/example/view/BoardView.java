package org.example.view;

import org.example.persistence.dto.BoardDTO;

import java.util.List;

/**
 * [2-1 JDBC 프로그래밍과 MVC 모델] View 계층: DTO 목록을 받아 콘솔에 출력만 한다 (DAO는 모른다)
 * 해설 · 실행 결과 → README.md
 */
public class BoardView {
    public void printAll(List<BoardDTO> dtos) {
        System.out.println("모든 게시글");
        for (BoardDTO dto : dtos) {
            System.out.println("dto.toString() = " + dto.toString());
        }
    }
}
