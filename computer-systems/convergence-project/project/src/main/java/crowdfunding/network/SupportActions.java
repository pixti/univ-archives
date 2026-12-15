package crowdfunding.network;

import crowdfunding.dto.MemberDTO;
import crowdfunding.dto.ProjectDTO;
import crowdfunding.dto.ProjectDetailDTO;
import crowdfunding.dto.ProjectFilter;
import crowdfunding.dto.RewardDTO;
import crowdfunding.service.CrowdfundingService;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;

/**
 * 서버 측 서포터(및 공통) 요청 처리기.
 *
 * <p>요청 코드 0x50~0x5a를 담당한다. 이 중 회원가입은 로그인 전에, 카테고리·공개 프로젝트 목록·상세는
 * 모든 역할이 사용할 수 있고, 나머지는 서포터만 사용할 수 있다
 * (역할 확인은 {@link ClientHandler}에서 한다).
 * 리워드 신청은 이 클래스가 아니라 기존 펀딩 프로토콜(REWARDS/FUND)로 처리한다.</p>
 */
class SupportActions {
    /** 서포터 회원가입 (입력: 아이디, 비밀번호, 이름, 연락처, 주소) */
    static final int SIGNUP = 0x50;
    /** 공개 프로젝트 검색·정렬 (입력: 검색어, 카테고리, 진행 상태, 정렬 기준. 빈 값은 조건 없음) */
    static final int PUBLIC_PROJECTS = 0x51;
    /** 프로젝트 상세 (입력: 프로젝트 번호) */
    static final int DETAIL = 0x52;
    /** 카테고리 목록 (입력 없음) */
    static final int CATEGORIES = 0x53;
    /** 내 정보 조회 (입력 없음) */
    static final int ACCOUNT = 0x54;
    /** 개인정보 수정 (입력: 이름, 연락처, 주소) */
    static final int UPDATE_PROFILE = 0x55;
    /** 비밀번호 변경 (입력: 현재 비밀번호, 새 비밀번호) */
    static final int PASSWORD = 0x56;
    /** 후원 취소 (입력: 프로젝트 번호) */
    static final int CANCEL = 0x57;
    /** 좋아요 토글 (입력: 프로젝트 번호) */
    static final int LIKE = 0x58;
    /** 내 후원 내역 (입력 없음) */
    static final int HISTORY = 0x59;
    /** 리뷰 작성 (입력: 프로젝트 번호, 별점, 내용) */
    static final int REVIEW = 0x5a;

    /**
     * 서포터·공통 요청 하나를 처리한다.
     *
     * @param code    요청 코드 (0x50~0x5a)
     * @param user    로그인한 회원 번호 (회원가입 요청일 때는 사용하지 않음)
     * @param fields  클라이언트가 보낸 입력값 목록
     * @param service 업무 로직을 담당하는 서비스
     * @return 클라이언트에 보낼 결과 텍스트
     */
    static String handle(int code, long user, String[] fields, CrowdfundingService service) throws SQLException {
        switch (code) {
            case SIGNUP:
                FinalWire.count(fields, 5);
                service.signUp(fields[0], fields[1], fields[2], fields[3], fields[4]);
                return "가입했습니다. 새 아이디로 로그인해주세요.";
            case CATEGORIES:
                FinalWire.count(fields, 0);
                return FinalWire.table("카테고리", service.categories());
            case PUBLIC_PROJECTS:
                return search(fields, service);
            case DETAIL:
                FinalWire.count(fields, 1);
                return detail(user, FinalWire.id(fields[0]), service);
            case ACCOUNT:
                FinalWire.count(fields, 0);
                MemberDTO member = service.getAccount(user);
                return String.format("아이디 %s%n이름 %s%n연락처 %s%n주소 %s",
                        member.getLoginId(), member.getName(), member.getPhone(), member.getAddress());
            case UPDATE_PROFILE:
                FinalWire.count(fields, 3);
                service.updateProfile(user, fields[0], fields[1], fields[2]);
                return "개인정보를 수정했습니다.";
            case PASSWORD:
                FinalWire.count(fields, 2);
                service.changePassword(user, fields[0], fields[1]);
                return "비밀번호를 변경했습니다.";
            case CANCEL:
                FinalWire.count(fields, 1);
                service.cancelFunding(user, FinalWire.id(fields[0]));
                return "후원을 취소했습니다.";
            case LIKE:
                FinalWire.count(fields, 1);
                boolean liked = service.toggleLike(user, FinalWire.id(fields[0]));
                return liked ? "좋아요를 눌렀습니다." : "좋아요를 취소했습니다.";
            case HISTORY:
                FinalWire.count(fields, 0);
                return FinalWire.table("내 후원 내역", service.myFundings(user, true));  // true: 취소한 후원도 함께 보여준다.
            case REVIEW:
                FinalWire.count(fields, 3);
                long reviewId = service.registerReview(user, FinalWire.id(fields[0]),
                        FinalWire.number(fields[1]), fields[2]);
                return "리뷰를 등록했습니다. 리뷰 번호 " + reviewId;
            default:
                throw new IllegalArgumentException("요청 번호를 확인해주세요.");
        }
    }

    /**
     * 검색 조건 4개를 ProjectFilter로 옮겨 공개 프로젝트를 조회한다.
     * 빈 문자열인 조건은 필터에 넣지 않아 SQL의 WHERE 절에서도 빠진다.
     */
    private static String search(String[] fields, CrowdfundingService service) {
        FinalWire.count(fields, 4);
        ProjectFilter filter = new ProjectFilter();
        filter.setKeyword(fields[0]);
        if (!fields[1].isEmpty()) {
            filter.setCategoryId(FinalWire.id(fields[1]));
        }
        if (!fields[2].isEmpty()) {
            filter.setPeriodStatus(fields[2]);
        }
        if (!fields[3].isEmpty()) {
            filter.setSortBy(fields[3]);
        }
        return FinalWire.projects("프로젝트 검색 결과", service.searchProjects(filter));
    }

    /**
     * 프로젝트 상세 화면 텍스트를 만든다.
     * 프로젝트 정보 → 모금 현황 → 좋아요·리뷰 요약 → 리워드 목록 → 리뷰 목록 순서로 구성한다.
     *
     * @param viewer 상세를 조회한 회원 (내 좋아요 여부 표시와 공개 권한 확인에 사용)
     */
    private static String detail(long viewer, long projectId, CrowdfundingService service) throws SQLException {
        ProjectDetailDTO detail = service.getProjectDetail(viewer, projectId);
        ProjectDTO project = detail.getProject();
        String rule = "=".repeat(70);
        StringBuilder text = new StringBuilder();
        text.append('\n').append(rule).append('\n');
        text.append(String.format(" [%d] %s (%s)%n", projectId, project.getName(), project.getCategoryName()));
        text.append("-".repeat(70)).append('\n');
        text.append(TextTable.field("메이커", project.getMakerName())).append('\n');
        text.append(TextTable.field("설명", project.getDescription())).append('\n');
        text.append(TextTable.field("승인 상태", TextTable.status(String.valueOf(project.getApprovalStatus())))).append('\n');
        text.append(TextTable.field("펀딩 기간", project.getStartDate() + " ~ " + project.getEndDate())).append('\n');
        text.append(TextTable.field("진행 상태", TextTable.status(String.valueOf(project.getPeriodStatus()))
                + " (펀딩 결과: " + TextTable.status(String.valueOf(project.getFundingResult())) + ")")).append('\n');
        text.append(TextTable.field("목표 금액", String.format("%,d원", project.getTargetAmount()))).append('\n');
        text.append(TextTable.field("모금 금액", String.format("%,d원 (달성률 %.2f%%)",
                project.getTotalAmount(), project.getAchievementRate()))).append('\n');
        text.append(TextTable.field("서포터", project.getSupporterCount() + "명")).append('\n');
        text.append(TextTable.field("좋아요", project.getLikeCount() + "개 (내 좋아요: "
                + (detail.isLikedByViewer() ? "O" : "X") + ")")).append('\n');
        text.append(TextTable.field("리뷰", String.format("%d개 (평균 별점 %.1f)",
                detail.getReviewCount(), detail.getAverageRating()))).append('\n');
        text.append(rule);

        List<List<String>> rows = new ArrayList<>();
        for (RewardDTO reward : detail.getRewards()) {
            rows.add(List.of(String.valueOf(reward.getRewardId()), reward.getName(), reward.getDescription(),
                    String.valueOf(reward.getAmount()),
                    reward.getRemainingQuantity() + " / " + reward.getTotalQuantity(),
                    String.valueOf(reward.getDeliveryDate()),
                    reward.isHasImage() ? reward.getImageName() : "없음"));
        }
        text.append(TextTable.render("리워드", List.of("reward_id", "reward_name", "제공 내용", "amount",
                "잔여 / 전체", "제공 예정일", "대표 이미지"), rows, "개"));
        text.append(FinalWire.table("리뷰 (최신순)", service.viewProjectReviews(viewer, projectId)));
        return text.toString();
    }
}
