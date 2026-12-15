package crowdfunding.dto;

import java.util.List;

/**
 * 프로젝트 상세 화면에 필요한 정보를 한 번에 묶은 DTO.
 *
 * <p>프로젝트 기본 정보, 리워드 목록, 조회한 회원의 좋아요 여부,
 * 리뷰 개수와 평균 별점으로 구성된다.</p>
 */
public class ProjectDetailDTO {
    private final ProjectDTO project;
    private final List<RewardDTO> rewards;
    /** 상세 화면을 조회한 회원이 이 프로젝트에 좋아요를 눌렀는지 여부 */
    private final boolean likedByViewer;
    private final int reviewCount;
    private final double averageRating;

    public ProjectDetailDTO(ProjectDTO project, List<RewardDTO> rewards, boolean likedByViewer,
                            int reviewCount, double averageRating) {
        this.project = project;
        this.rewards = rewards;
        this.likedByViewer = likedByViewer;
        this.reviewCount = reviewCount;
        this.averageRating = averageRating;
    }

    public ProjectDTO getProject() { return project; }
    public List<RewardDTO> getRewards() { return rewards; }
    public boolean isLikedByViewer() { return likedByViewer; }
    public int getReviewCount() { return reviewCount; }
    public double getAverageRating() { return averageRating; }
}
