package crowdfunding.dao;

import crowdfunding.dto.ProjectFilter;
import org.apache.ibatis.jdbc.SQL;

/**
 * {@link ProjectMapper}가 실행할 프로젝트 조회 SQL을 만드는 클래스 (MyBatis 동적 SQL).
 *
 * <p>MyBatis의 {@link SQL} 빌더를 사용해, 검색 조건({@link ProjectFilter})에
 * 값이 들어 있는 항목만 WHERE 절에 추가한다.
 * 사용자 입력값은 문자열로 붙이지 않고 {@code #{필드명}} 자리표시자로 바인딩하며,
 * ORDER BY처럼 바인딩할 수 없는 부분은 미리 정해 둔 식 중에서만 고른다.
 * 이렇게 해서 SQL 인젝션을 막는다.</p>
 *
 * <p>진행 상태와 펀딩 결과는 별도 열에 저장하지 않고 조회할 때마다 오늘 날짜로 계산한다.
 * 그래서 마감일이 지나면 별도 작업 없이 자동으로 CLOSED/SUCCESS/FAILED로 바뀐다.</p>
 */
public class ProjectSqlProvider {

    /**
     * 서포터에게 공개되는 프로젝트(승인됨 + 시작일이 지남)를 필터링하고 정렬한다.
     * 시작 전(UPCOMING) 프로젝트는 서포터 목록에 나오지 않는다.
     */
    public String search(ProjectFilter filter) {
        SQL sql = base()
                .WHERE("p.approval_status = 'APPROVED'")
                .WHERE("p.start_date <= CURRENT_DATE");
        applyFilter(sql, filter);
        return sql.ORDER_BY(supporterOrder(filter)).toString();
    }

    /**
     * 관리자가 보는 승인된 프로젝트 전체의 펀딩 현황. 시작 전 프로젝트도 포함한다.
     * 정렬 기준이 없으면 최신 등록순이다.
     */
    public String adminStatus(ProjectFilter filter) {
        SQL sql = base().WHERE("p.approval_status = 'APPROVED'");
        applyFilter(sql, filter);
        return sql.ORDER_BY(adminOrder(filter)).toString();
    }

    /** 프로젝트 1개. 승인 상태와 무관하게 조회하며, 공개 여부(권한)는 서비스에서 확인한다. */
    public String detail(ProjectFilter filter) {
        return base().WHERE("p.project_id = #{projectId}").toString();
    }

    /**
     * 프로젝트 + 카테고리 + 개설자 + 모금 현황 + 좋아요 수를 한 번에 조회하는 기본 SQL.
     *
     * <ul>
     *   <li>모금액·서포터 수: 취소되지 않은(ACTIVE) 후원만 프로젝트별로 집계한 서브쿼리 f</li>
     *   <li>좋아요 수: 프로젝트별로 집계한 서브쿼리 l</li>
     *   <li>후원·좋아요가 없는 프로젝트도 나오도록 LEFT OUTER JOIN을 쓰고, NULL은 COALESCE로 0 처리</li>
     *   <li>periodStatus: 승인 전 '-', 시작 전 UPCOMING, 종료일 지남 CLOSED, 그 외 ONGOING</li>
     *   <li>fundingResult: 마감된 프로젝트만 목표 달성 여부로 SUCCESS/FAILED, 진행 중이면 ONGOING</li>
     * </ul>
     * 열 별칭(AS projectId 등)은 {@code ProjectDTO}의 필드 이름과 같아서 자동으로 매핑된다.
     */
    private SQL base() {
        return new SQL()
                .SELECT("p.project_id AS projectId", "p.maker_id AS makerId", "m.name AS makerName",
                        "p.category_id AS categoryId", "p.name AS name",
                        "p.description AS description", "c.name AS categoryName",
                        "p.target_amount AS targetAmount", "p.start_date AS startDate",
                        "p.end_date AS endDate", "p.approval_status AS approvalStatus",
                        "COALESCE(f.total_amount, 0) AS totalAmount",
                        "COALESCE(f.supporter_count, 0) AS supporterCount",
                        "COALESCE(l.like_count, 0) AS likeCount",
                        // 달성률(%) = 모금액 / 목표 금액 × 100, 소수 둘째 자리까지
                        "ROUND(COALESCE(f.total_amount, 0) * 100.0 / p.target_amount, 2) AS achievementRate",
                        "CASE WHEN p.approval_status <> 'APPROVED' THEN '-' "
                                + "WHEN p.start_date > CURRENT_DATE THEN 'UPCOMING' "
                                + "WHEN p.end_date < CURRENT_DATE THEN 'CLOSED' "
                                + "ELSE 'ONGOING' END AS periodStatus",
                        "CASE WHEN p.approval_status <> 'APPROVED' THEN '-' "
                                + "WHEN p.start_date > CURRENT_DATE THEN 'UPCOMING' "
                                + "WHEN p.end_date >= CURRENT_DATE THEN 'ONGOING' "
                                + "WHEN COALESCE(f.total_amount, 0) >= p.target_amount THEN 'SUCCESS' "
                                + "ELSE 'FAILED' END AS fundingResult")
                .FROM("project p")
                .INNER_JOIN("category c ON c.category_id = p.category_id")
                .INNER_JOIN("member m ON m.member_id = p.maker_id")
                .LEFT_OUTER_JOIN("(SELECT project_id, SUM(quantity * unit_amount) AS total_amount, "
                        + "COUNT(DISTINCT supporter_id) AS supporter_count "
                        + "FROM funding WHERE status = 'ACTIVE' GROUP BY project_id) f "
                        + "ON f.project_id = p.project_id")
                .LEFT_OUTER_JOIN("(SELECT project_id, COUNT(*) AS like_count "
                        + "FROM project_like GROUP BY project_id) l "
                        + "ON l.project_id = p.project_id");
    }

    /**
     * 값이 들어온 조건만 WHERE에 추가한다 (동적 쿼리).
     * SQL 빌더에서 WHERE를 여러 번 호출하면 AND로 연결된다.
     */
    private void applyFilter(SQL sql, ProjectFilter filter) {
        if (filter == null) {
            return;
        }
        if (filter.getCategoryId() != null) {
            sql.WHERE("p.category_id = #{categoryId}");
        }
        String periodStatus = filter.getPeriodStatus();
        if (periodStatus != null) {
            // 진행 중: 오늘이 시작일과 종료일 사이 / 마감: 종료일이 오늘보다 이전 (종료일 당일까지는 진행 중)
            if ("ONGOING".equals(periodStatus)) {
                sql.WHERE("p.start_date <= CURRENT_DATE");
                sql.WHERE("p.end_date >= CURRENT_DATE");
            } else if ("CLOSED".equals(periodStatus)) {
                sql.WHERE("p.end_date < CURRENT_DATE");
            } else {
                throw new IllegalArgumentException("진행 상태는 ONGOING 또는 CLOSED여야 합니다.");
            }
        }
        if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
            // 검색어는 바인딩하고, 앞뒤 %는 SQL 쪽에서 붙여 부분 일치 검색을 한다.
            sql.WHERE("p.name LIKE CONCAT('%', #{keyword}, '%')");
        }
    }

    /**
     * 서포터 정렬 조건(ORDER BY 절)을 고른다.
     * 사용자가 보낸 문자열을 SQL에 붙이지 않고, 아래 고정된 식 중에서만 고른다.
     * 모든 정렬의 마지막 기준은 project_id DESC로 두어 값이 같을 때도 순서가 일정하게 한다.
     */
    private String supporterOrder(ProjectFilter filter) {
        String key = filter == null ? null : filter.getSortBy();
        if (key == null) {
            // 정렬 기준이 없으면 최신 프로젝트(번호가 큰 것)부터
            return "p.project_id DESC";
        }
        switch (key) {
            case "AMOUNT":    // 모집금액순: 모인 금액이 많은 순
                return "COALESCE(f.total_amount, 0) DESC, p.project_id DESC";
            case "DEADLINE":  // 마감임박순: 진행 중인 프로젝트를 마감일이 가까운 순으로, 마감된 프로젝트는 뒤로
                return "CASE WHEN p.end_date >= CURRENT_DATE THEN 0 ELSE 1 END, "
                        + "ABS(DATEDIFF(p.end_date, CURRENT_DATE)), p.project_id DESC";
            case "LIKES":     // 좋아요 순
                return "COALESCE(l.like_count, 0) DESC, p.project_id DESC";
            default:
                throw new IllegalArgumentException("정렬 기준은 AMOUNT, DEADLINE, LIKES 중 하나여야 합니다.");
        }
    }

    /**
     * 관리자 정렬 조건(ORDER BY 절)을 고른다. 오름차순/내림차순을 모두 지원한다.
     * 방향도 사용자 문자열을 그대로 쓰지 않고 "ASC"/"DESC" 중 하나로 정해서 붙인다.
     */
    private String adminOrder(ProjectFilter filter) {
        String key = filter == null ? null : filter.getSortBy();
        if (key == null) {
            return "p.created_at DESC, p.project_id DESC";   // 기본: 최신순
        }
        String direction = filter.getAscending() != null && filter.getAscending() ? "ASC" : "DESC";
        switch (key) {
            case "TOTAL_AMOUNT":
                return "COALESCE(f.total_amount, 0) " + direction + ", p.project_id DESC";
            case "ACHIEVEMENT":
                return "(COALESCE(f.total_amount, 0) / p.target_amount) " + direction + ", p.project_id DESC";
            case "SUPPORTERS":
                return "COALESCE(f.supporter_count, 0) " + direction + ", p.project_id DESC";
            default:
                throw new IllegalArgumentException(
                        "정렬 기준은 TOTAL_AMOUNT, ACHIEVEMENT, SUPPORTERS 중 하나여야 합니다.");
        }
    }
}
