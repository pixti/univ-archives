package crowdfunding.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * SELECT 결과를 표 형태 그대로 담는 범용 DTO.
 *
 * <p>열 이름 목록과 행 목록(각 행은 문자열 목록)으로 구성된다.
 * 조회 결과의 열 구성이 메뉴마다 다르기 때문에, 화면에 표로 출력하거나
 * 네트워크로 텍스트를 보낼 때 이 클래스 하나로 통일해서 사용한다.</p>
 */
public class TableDTO {
    /** 열 이름 (SELECT 절의 별칭 순서와 같다) */
    private final List<String> columns = new ArrayList<>();
    /** 행 데이터. NULL 값은 문자열 "NULL"로 저장된다. */
    private final List<List<String>> rows = new ArrayList<>();

    public List<String> getColumns() {
        return columns;
    }

    public List<List<String>> getRows() {
        return rows;
    }
}
