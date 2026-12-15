package crowdfunding.network;

import crowdfunding.dto.RewardDTO;
import crowdfunding.dto.TableDTO;
import crowdfunding.service.CrowdfundingService;
import java.sql.SQLException;

/**
 * 서버 측 메이커 요청 처리기.
 *
 * <p>요청 코드 0x30~0x39를 담당한다. {@link ClientHandler}가 로그인한 회원이
 * 메이커인지 확인한 뒤 이 클래스로 요청을 넘긴다. 여기서는 입력값의 개수와 형식(번호, 날짜)을
 * 검사해 알맞은 타입으로 바꾸고, 서비스 메서드를 호출한 뒤 결과 텍스트를 만든다.
 * "본인 프로젝트인지", "수정 가능한 상태인지" 같은 업무 규칙은 서비스 계층에서 검사한다.</p>
 */
class MakerActions {
    /** 프로젝트 기본 정보 등록 (입력: 카테고리, 이름, 설명, 목표 금액, 시작일, 종료일) */
    static final int CREATE_PROJECT = 0x30;
    /** 리워드 등록 (입력: 프로젝트 번호, 이름, 제공 내용, 금액, 수량, 제공 예정일) */
    static final int ADD_REWARD = 0x31;
    /** 승인 신청 (입력: 프로젝트 번호) */
    static final int SUBMIT = 0x32;
    /** 내 프로젝트와 승인 상태·거절 사유 조회 (입력 없음) */
    static final int MY_PROJECTS = 0x33;
    /** 프로젝트 수정 (입력: 프로젝트 번호 + 등록과 같은 6개 항목) */
    static final int EDIT_PROJECT = 0x34;
    /** 거절된 프로젝트를 수정하면서 다시 승인 신청 (입력: 수정과 같음) */
    static final int RESUBMIT = 0x35;
    /** 리워드 수정 (입력: 리워드 번호 + 등록과 같은 5개 항목) */
    static final int EDIT_REWARD = 0x36;
    /** 리워드 삭제 (입력: 리워드 번호) */
    static final int DELETE_REWARD = 0x37;
    /** 내 프로젝트들의 펀딩 현황 (입력 없음) */
    static final int FUNDING = 0x38;
    /** 내 프로젝트의 리뷰 목록 (입력: 프로젝트 번호) */
    static final int REVIEWS = 0x39;
    static final int PROJECT_FORM = 0x3a;
    /**
     * 메이커 요청 하나를 처리한다.
     *
     * @param code    요청 코드 (0x30~0x39)
     * @param makerId 로그인한 메이커의 회원 번호
     * @param fields  클라이언트가 보낸 입력값 목록
     * @param service 업무 로직을 담당하는 서비스
     * @return 클라이언트에 보낼 결과 텍스트
     * @throws IllegalArgumentException 입력값 개수나 형식이 잘못된 경우
     */
    static String handle(int code, long makerId, String[] fields, CrowdfundingService service) throws SQLException {
        switch (code) {
            case CREATE_PROJECT:
                FinalWire.count(fields, 6);
                long projectId = service.registerProject(makerId, FinalWire.id(fields[0]), fields[1], fields[2],
                        FinalWire.id(fields[3]), FinalWire.date(fields[4]), FinalWire.date(fields[5]));
                return "프로젝트 번호 " + projectId + "로 저장했습니다. 리워드를 등록한 뒤 승인을 신청해주세요.";
            case ADD_REWARD:
                FinalWire.count(fields, 6);
                long rewardId = service.registerReward(makerId, FinalWire.id(fields[0]), reward(fields));
                return "리워드 번호 " + rewardId + "로 등록했습니다.";
            case SUBMIT:
                FinalWire.count(fields, 1);
                service.submitProject(makerId, FinalWire.id(fields[0]));
                return "프로젝트 승인을 신청했습니다.";
            case MY_PROJECTS:
                FinalWire.count(fields, 0);
                return FinalWire.table("내 프로젝트와 승인 상태", service.myProjects(makerId));
            case EDIT_PROJECT:
            case RESUBMIT:
                FinalWire.count(fields, 7);
                return editProject(makerId, fields, code == RESUBMIT, service);
            case EDIT_REWARD:
                FinalWire.count(fields, 6);
                service.updateReward(makerId, FinalWire.id(fields[0]), reward(fields));
                return "리워드를 수정했습니다.";
            case PROJECT_FORM:
                FinalWire.count(fields, 1);
                return projectForm(makerId, FinalWire.id(fields[0]), service);
            case DELETE_REWARD:
                FinalWire.count(fields, 1);
                service.deleteReward(makerId, FinalWire.id(fields[0]));
                return "리워드를 삭제했습니다.";
            case FUNDING:
                FinalWire.count(fields, 0);
                // [0] 프로젝트별 모금액, [1] 리워드별 수량, [2] 서포터와 후원 당시 배송지
                TableDTO[] report = service.viewMakerFunding(makerId);
                return FinalWire.table("프로젝트별 모금액과 달성률", report[0]) + "\n"
                        + FinalWire.table("리워드별 신청 수량과 잔여 수량", report[1]) + "\n"
                        + FinalWire.table("서포터와 후원 당시 배송지", report[2]);
            case REVIEWS:
                FinalWire.count(fields, 1);
                return FinalWire.table("내 프로젝트 리뷰 (최신순)", service.viewMakerReviews(makerId, FinalWire.id(fields[0])));
            default:
                throw new IllegalArgumentException("메이커 메뉴 번호를 확인해주세요.");
        }
    }

    /**
     * 프로젝트 수정 또는 수정 후 재신청을 처리한다.
     * 입력값 순서: [0]프로젝트 번호 [1]카테고리 [2]이름 [3]설명 [4]목표 금액 [5]시작일 [6]종료일
     *
     * @param resubmit true이면 수정과 동시에 승인 대기(PENDING) 상태로 다시 신청한다.
     */
    private static String editProject(long makerId, String[] fields, boolean resubmit,
                                      CrowdfundingService service) throws SQLException {
        long projectId = FinalWire.id(fields[0]);
        long category = FinalWire.id(fields[1]);
        long target = FinalWire.id(fields[4]);
        java.sql.Date start = FinalWire.date(fields[5]);
        java.sql.Date end = FinalWire.date(fields[6]);
        if (resubmit) {
            service.updateProjectAndResubmit(makerId, projectId, category, fields[2], fields[3], target, start, end);
            return "수정한 프로젝트를 다시 신청했습니다.";
        }
        service.updateProject(makerId, projectId, category, fields[2], fields[3], target, start, end);
        return "프로젝트를 수정했습니다.";
    }

    private static String projectForm(long makerId, long projectId, CrowdfundingService service) throws SQLException {
        crowdfunding.dto.ProjectDTO project = service.getProjectDetail(makerId, projectId).getProject();
        if (project.getMakerId() != makerId) {
            throw new crowdfunding.service.BusinessException("본인이 등록한 프로젝트를 선택해주세요.");
        }
        return "category_id=" + project.getCategoryId() + "\ncategory_name=" + project.getCategoryName()
                + "\nname=" + project.getName() + "\ndescription=" + project.getDescription()
                + "\ntarget=" + project.getTargetAmount() + "\nstart=" + project.getStartDate()
                + "\nend=" + project.getEndDate();
    }

    /**
     * 리워드 입력값을 RewardDTO로 변환한다. 등록과 수정이 같은 형식을 쓴다.
     * 입력값 순서: [0]프로젝트 또는 리워드 번호(여기서는 사용하지 않음) [1]이름 [2]제공 내용 [3]금액 [4]수량 [5]제공 예정일
     */
    private static RewardDTO reward(String[] fields) {
        RewardDTO reward = new RewardDTO();
        reward.setName(fields[1]);
        reward.setDescription(fields[2]);
        reward.setAmount(FinalWire.id(fields[3]));
        reward.setQuantity(FinalWire.number(fields[4]));
        reward.setDeliveryDate(FinalWire.date(fields[5]));
        return reward;
    }
}
