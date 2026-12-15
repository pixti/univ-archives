package crowdfunding.dto;

/**
 * 프로젝트 검색·정렬 조건.
 *
 * <p>MyBatis 동적 SQL({@code ProjectSqlProvider})의 파라미터로 전달된다.
 * 값이 null인 조건은 WHERE 절에 추가되지 않으므로,
 * 필요한 조건만 채워서 넘기면 된다.</p>
 */
public class ProjectFilter {
    /** 카테고리 번호 (null이면 전체) */
    private Long categoryId;
    /** 진행 상태: ONGOING(진행 중) 또는 CLOSED(마감), null이면 전체 */
    private String periodStatus;
    /** 프로젝트명 검색어 (부분 일치) */
    private String keyword;
    /** 상세 조회할 프로젝트 번호 */
    private Long projectId;
    /**
     * 정렬 기준.
     * 서포터용: AMOUNT(모집금액순), DEADLINE(마감임박순), LIKES(좋아요순), null이면 최신순.
     * 관리자용: TOTAL_AMOUNT(총 펀딩 금액), ACHIEVEMENT(달성률), SUPPORTERS(서포터 수), null이면 최신순.
     */
    private String sortBy;
    /** 관리자 정렬 방향 (true: 오름차순, false 또는 null: 내림차순) */
    private Boolean ascending;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getPeriodStatus() {
        return periodStatus;
    }

    public void setPeriodStatus(String periodStatus) {
        this.periodStatus = periodStatus;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public Boolean getAscending() {
        return ascending;
    }

    public void setAscending(Boolean ascending) {
        this.ascending = ascending;
    }
}
