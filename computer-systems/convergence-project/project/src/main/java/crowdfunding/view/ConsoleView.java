package crowdfunding.view;

import crowdfunding.dto.ProjectDTO;
import crowdfunding.dto.TableDTO;
import java.util.List;

/**
 * DB 검사용 프로그램({@code crowdfunding.Main})의 콘솔 출력 담당 클래스.
 *
 * <p>MVC 구조에서 View 역할을 하며, 조회 결과를 표 형태의 텍스트로 출력한다.</p>
 */
public class ConsoleView {
    /** 구분선이 들어간 제목을 출력한다. */
    public void title(String title) {
        System.out.println("\n========== " + title + " ==========");
    }

    /** 안내 문구 한 줄을 출력한다. */
    public void message(String text) {
        System.out.println(text);
    }

    /** 조회 결과를 "열1 | 열2 | ..." 형태로 출력하고 마지막에 행 수를 보여준다. */
    public void printTable(String title, TableDTO table) {
        System.out.println("\n[" + title + "]");
        System.out.println(String.join(" | ", table.getColumns()));
        for (List<String> row : table.getRows()) {
            System.out.println(String.join(" | ", row));
        }
        System.out.println("(" + table.getRows().size() + "행)");
    }

    /** 프로젝트 목록을 한 줄에 한 프로젝트씩 출력한다. */
    public void printProjects(String title, List<ProjectDTO> projects) {
        System.out.println("\n[" + title + "]");
        System.out.println("ID | 프로젝트 | 카테고리 | 목표금액 | 모금액 | 서포터 | 기간 | 진행상태 | 결과");
        for (ProjectDTO p : projects) {
            System.out.printf("%d | %s | %s | %d | %d | %d | %s~%s | %s | %s%n",
                p.getProjectId(), p.getName(), p.getCategoryName(), p.getTargetAmount(), p.getTotalAmount(),
                p.getSupporterCount(), p.getStartDate(), p.getEndDate(), p.getPeriodStatus(), p.getFundingResult());
        }
        System.out.println("(" + projects.size() + "개 프로젝트)");
    }

    /**
     * 동시성 검사 전후의 리워드 상태를 출력한다.
     *
     * @param state [0] 잔여 수량, [1] 후원 건수, [2] 모금액
     */
    public void printState(String title, long[] state) {
        System.out.printf("%s: 잔여수량=%d, 후원건수=%d, 모금액=%d%n", title, state[0], state[1], state[2]);
    }
}
