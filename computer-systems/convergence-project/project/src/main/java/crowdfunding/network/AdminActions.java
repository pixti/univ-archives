package crowdfunding.network;

import crowdfunding.dto.ProjectFilter;
import crowdfunding.dto.TableDTO;
import crowdfunding.service.CrowdfundingService;
import java.sql.SQLException;

/**
 * 서버 측 관리자 요청 처리기.
 *
 * <p>요청 코드 0x40~0x45를 담당한다. {@link ClientHandler}가 로그인한 회원이
 * 관리자인지 확인한 뒤 이 클래스로 요청을 넘기며, 여기서는
 * 입력값 개수와 형식을 검사하고 서비스 메서드를 호출한 다음
 * 결과를 클라이언트에 보낼 텍스트로 만든다.</p>
 *
 * <p>클라이언트({@link AdminMenu})와 서버가 같은 상수를 사용하므로
 * 요청 코드가 어긋나지 않는다.</p>
 */
class AdminActions {
    /** 승인 대기 목록 조회 (입력 없음) */
    static final int PENDING = 0x40;
    /** 프로젝트 승인 (입력: 프로젝트 번호) */
    static final int APPROVE = 0x41;
    /** 프로젝트 거절 (입력: 프로젝트 번호, 거절 사유) */
    static final int REJECT = 0x42;
    /** 프로젝트별 펀딩 현황 (입력 없음 = 최신순, 또는 정렬 기준·방향) */
    static final int FUNDING = 0x43;
    /** 프로젝트의 개설자와 후원자 목록 (입력: 프로젝트 번호) */
    static final int PEOPLE = 0x44;
    /** 전체 프로젝트 등록·승인 현황 (입력 없음) */
    static final int REGISTRATIONS = 0x45;

    /**
     * 관리자 요청 하나를 처리한다.
     *
     * @param code    요청 코드 (0x40~0x45)
     * @param adminId 로그인한 관리자의 회원 번호
     * @param fields  클라이언트가 보낸 입력값 목록
     * @param service 업무 로직을 담당하는 서비스
     * @return 클라이언트에 보낼 결과 텍스트
     * @throws IllegalArgumentException 입력값 개수나 형식이 잘못된 경우
     */
    static String handle(int code, long adminId, String[] fields, CrowdfundingService service) throws SQLException {
        switch (code) {
            case PENDING:
                FinalWire.count(fields, 0);
                return FinalWire.table("승인 대기 목록", service.pendingProjects(adminId));
            case APPROVE:
                FinalWire.count(fields, 1);
                service.approveProject(adminId, FinalWire.id(fields[0]));
                return "프로젝트를 승인했습니다.";
            case REJECT:
                FinalWire.count(fields, 2);
                service.rejectProject(adminId, FinalWire.id(fields[0]), fields[1]);
                return "프로젝트를 거절하고 사유를 남겼습니다.";
            case FUNDING:
                ProjectFilter filter = new ProjectFilter();
                // 입력값이 없으면 정렬 조건 없이 조회한다(기본: 최신순).
                if (fields.length != 0) {
                    FinalWire.count(fields, 2);
                    filter.setSortBy(fields[0]);
                    // 정렬 방향은 SQL에 들어가므로 허용된 두 값만 받는다.
                    if (!fields[1].equals("ASC") && !fields[1].equals("DESC")) {
                        throw new IllegalArgumentException("정렬 방향은 ASC 또는 DESC입니다.");
                    }
                    filter.setAscending(fields[1].equals("ASC"));
                }
                return FinalWire.projects("프로젝트별 펀딩 현황", service.adminProjectStatus(adminId, filter));
            case PEOPLE:
                FinalWire.count(fields, 1);
                // [0] 개설자 정보, [1] 후원자 목록
                TableDTO[] people = service.adminProjectPeople(adminId, FinalWire.id(fields[0]));
                return FinalWire.table("개설자", people[0]) + "\n" + FinalWire.table("후원자", people[1]);
            case REGISTRATIONS:
                FinalWire.count(fields, 0);
                return FinalWire.table("프로젝트 등록 및 승인 현황", service.adminRegistrationStatus(adminId));
            default:
                throw new IllegalArgumentException("관리자 메뉴 번호를 확인해주세요.");
        }
    }
}
