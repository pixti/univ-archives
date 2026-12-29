package crowdfunding.dto;

import java.sql.Date;

/**
 * 프로젝트 정보 DTO (목록·상세 화면 공용).
 *
 * <p>MyBatis가 조회 결과의 열 별칭(projectId, totalAmount 등)과 같은 이름의
 * setter를 찾아 값을 채운다. 그래서 기본 생성자와 setter가 필요하다.</p>
 *
 * <p>모금액·서포터 수·좋아요 수·달성률·진행 상태·펀딩 결과는 테이블에 저장된 값이 아니라
 * 조회할 때 SQL로 계산한 값이다.</p>
 */
public class ProjectDTO {
    private long projectId;
    private long makerId;
    private long categoryId;
    /** 목표 금액(원) */
    private long targetAmount;
    /** 모금액: 유효한(ACTIVE) 후원의 수량 × 단가 합계 */
    private long totalAmount;
    /** 후원한 서포터 수 (취소한 후원 제외) */
    private long supporterCount;
    private String name;
    private String description;
    private String categoryName;
    /** 승인 상태: DRAFT, PENDING, APPROVED, REJECTED */
    private String approvalStatus;
    /** 진행 상태: UPCOMING(시작 전), ONGOING(진행 중), CLOSED(마감), 승인 전이면 '-' */
    private String periodStatus;
    /** 펀딩 결과: 마감 후 목표 달성이면 SUCCESS, 미달이면 FAILED, 마감 전이면 UPCOMING/ONGOING */
    private String fundingResult;
    /** 펀딩 시작일 */
    private Date startDate;
    /** 펀딩 종료일 (이 날까지 후원 가능) */
    private Date endDate;
    private String makerName;        // 프로젝트 개설자 이름
    private long likeCount;          // 좋아요 수
    /** 달성률(%) = 모금액 / 목표 금액 × 100 */
    private double achievementRate;

    public long getProjectId() {
        return projectId;
    }

    public void setProjectId(long projectId) {
        this.projectId = projectId;
    }

    public long getMakerId() {
        return makerId;
    }

    public void setMakerId(long makerId) {
        this.makerId = makerId;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public long getTargetAmount() {
        return targetAmount;
    }

    public void setTargetAmount(long targetAmount) {
        this.targetAmount = targetAmount;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public long getSupporterCount() {
        return supporterCount;
    }

    public void setSupporterCount(long supporterCount) {
        this.supporterCount = supporterCount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getPeriodStatus() {
        return periodStatus;
    }

    public void setPeriodStatus(String periodStatus) {
        this.periodStatus = periodStatus;
    }

    public String getFundingResult() {
        return fundingResult;
    }

    public void setFundingResult(String fundingResult) {
        this.fundingResult = fundingResult;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getMakerName() {
        return makerName;
    }

    public void setMakerName(String makerName) {
        this.makerName = makerName;
    }

    public long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(long likeCount) {
        this.likeCount = likeCount;
    }

    public double getAchievementRate() {
        return achievementRate;
    }

    public void setAchievementRate(double achievementRate) {
        this.achievementRate = achievementRate;
    }
}
