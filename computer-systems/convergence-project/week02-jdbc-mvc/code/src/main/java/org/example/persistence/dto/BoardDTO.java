package org.example.persistence.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * [2-1 JDBC 프로그래밍과 MVC 모델] DTO: 게시글 한 건을 계층 사이에 옮기는 객체
 * getter · setter · toString은 롬복이 컴파일할 때 만들어 준다
 * 해설 · 실행 결과 → README.md
 */
@Getter
@Setter
@ToString
public class BoardDTO {
    private Long id;
    private String title;
    private String writer;
    private String contents;
    private LocalDateTime regdate;
    private int hit;
}
