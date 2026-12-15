package crowdfunding;

import crowdfunding.config.Database;
import crowdfunding.dao.InspectionDAO;
import crowdfunding.dto.ProjectFilter;
import crowdfunding.dto.TableDTO;
import crowdfunding.dto.RewardDTO;
import crowdfunding.dto.RewardImageDTO;
import crowdfunding.service.BusinessException;
import crowdfunding.service.CrowdfundingService;
import crowdfunding.support.DatabaseInitializer;
import crowdfunding.support.ImageFiles;
import crowdfunding.view.ConsoleView;

import java.sql.Date;
import java.sql.SQLException;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * 데이터베이스 검사(DB 기능 점검)용 실행 프로그램.
 *
 * <p>서버·클라이언트 없이 서비스 계층을 직접 호출해 기능별 결과와 테이블 변화를 콘솔에 출력한다.
 * main()에서 실행하고 싶은 검사 함수 하나만 주석을 풀고 실행하는 방식이다.</p>
 *
 * <p>사전 데이터의 회원 번호: 1 maker1, 2 maker2, 3 admin, 11~17 supporter1~7</p>
 *
 * <p>권장 순서: resetDB() → test01 → test02(나온 프로젝트 번호를 TEST_PROJECT_ID에 기록)
 * → test03 → test04 → test05 ~ test10</p>
 *
 * <p>각 검사는 DB를 실제로 바꾸므로 같은 검사를 두 번 실행하면 결과가 달라지거나
 * 중복으로 거절된다. 다시 검사하려면 resetDB()부터 다시 실행한다.
 * 아래 각 함수 주석의 기대 결과는 resetDB() 직후 위 순서대로 실행한 경우의 값이다.</p>
 */
public class Main {
    // main()에서 한 번 만들어 모든 검사 함수가 함께 사용하는 객체들
    private static Database database;
    private static CrowdfundingService service;
    private static InspectionDAO inspection;
    private static final ConsoleView view = new ConsoleView();

    // 02번에서 출력된 project_id를 적는다. 03번과 04번에서 사용한다.
    private static final long TEST_PROJECT_ID = 7;

    /** 검사용 DB 연결과 서비스를 준비하고, 주석을 해제한 검사 함수를 실행한다. */
    public static void main(String[] args) throws Exception {
        try (Database db = new Database()) {
            database = db;
            service = new CrowdfundingService(db);
            inspection = new InspectionDAO(db.getDataSource());

            // 실행할 함수 하나만 주석을 해제한다.
//             initDB();
             resetDB(); // 기존 검사 데이터를 전부 지우고 다시 입력한다.

//             test01ViewFundingStatus();
//             test02RegisterProject();
//             test03RegisterReward();
//             test04ApproveProject();
//             test05UpdateProfile();
//             test06ViewProjects();
//             test07FilterProjects();
//             test08ApplyReward();
//             test09RegisterReview();
//             test10ConcurrencyControl();

//             prepareImageDemo(); // 이미지 전송 시연용. 02번으로 프로젝트를 만든 뒤 실행한다.
        } catch (BusinessException e) {
            view.message("처리 실패 (" + e.getCode() + "): " + e.getMessage());
        }
    }

    /**
     * 테이블을 만들고, 비어 있으면 사전 데이터를 넣는다. 기존 데이터는 지우지 않는다.
     */
    public static void initDB() throws Exception {
        view.title("사전 데이터 입력");
        DatabaseInitializer initializer = new DatabaseInitializer(database.getDataSource());
        if (initializer.initialize()) {
            view.message("사전 데이터를 입력했습니다.");
        } else {
            view.message("기존 데이터가 있어 입력하지 않았습니다.");
            view.message("날짜도 그대로입니다. 검사 당일이나 전날 resetDB()로 다시 준비해주세요.");
        }
        printTables("member", "category", "project", "reward", "funding");
        view.printTable("검사용 프로젝트 날짜", inspection.testDates());
    }

    /**
     * 모든 테이블을 지우고 오늘 날짜 기준으로 사전 데이터를 다시 넣는다.
     * 사전 데이터의 날짜가 실행한 날을 기준으로 정해지므로 검사·시연 당일이나 전날 실행한다.
     */
    public static void resetDB() throws Exception {
        view.title("검사 데이터 다시 준비");
        DatabaseInitializer initializer = new DatabaseInitializer(database.getDataSource());
        initializer.reset();
        view.message("검사 데이터를 지우고 오늘 날짜를 기준으로 다시 입력했습니다.");
        printTables("member", "category", "project", "reward", "funding", "review");
        view.printTable("검사용 프로젝트 날짜", inspection.testDates());
    }

    /**
     * 01. 메이커의 프로젝트별 펀딩 현황 조회 (maker1, 회원 번호 1).
     *
     * <p>출력되는 표 3개와 기대 결과</p>
     * <ul>
     *   <li>프로젝트별 모금액: 프로젝트 1(70,000원, 7%, 서포터 2명),
     *       2(120,000원, 120%, 2명 → 목표 초과 달성), 5(0원)</li>
     *   <li>리워드별 신청 수량: 리워드 11, 12, 21, 22, 51, 52의 신청 수량과 남은 수량
     *       (신청 수량 + 남은 수량 = 전체 수량)</li>
     *   <li>서포터와 후원 당시 배송지: 후원 1~4번 (maker1 프로젝트에 들어온 후원만)</li>
     * </ul>
     * 모금액·달성률은 테이블에 저장된 값이 아니라 취소되지 않은(ACTIVE) 후원을 집계해서 계산한 값이다.
     */
    public static void test01ViewFundingStatus() throws SQLException {
        view.title("01 프로젝트별 펀딩 현황");
        long makerId = 1;

        TableDTO[] status = service.viewMakerFunding(makerId);
        view.printTable("프로젝트별 모금액", status[0]);
        view.printTable("리워드별 신청 수량", status[1]);
        view.printTable("서포터와 후원 당시 배송지", status[2]);
    }

    /**
     * 02. 메이커(maker1)가 프로젝트 기본 정보를 등록한다.
     *
     * <p>기대 결과: project 표에 "스마트 텀블러"가 DRAFT(작성 중) 상태로 추가된다.
     * resetDB() 직후라면 project_id는 7이다(사전 데이터가 1~6번).
     * 시작일을 어제로 넣어서, 04번에서 승인하면 바로 진행 중(ONGOING) 프로젝트가 된다.</p>
     *
     * <p>출력된 project_id를 TEST_PROJECT_ID에 적어야 03, 04번을 실행할 수 있다.
     * 다시 실행하면 같은 이름의 프로젝트가 새 번호(8, 9...)로 하나 더 생긴다.</p>
     */
    public static void test02RegisterProject() throws SQLException {
        view.title("02 프로젝트 등록");
        printTables("project");

        long projectId = service.registerProject(
                1, 1, "스마트 텀블러", "음료의 온도를 확인할 수 있는 텀블러입니다.",
                500000, day(-1), day(30));

        view.message("등록된 project_id: " + projectId);
        view.message("Main의 TEST_PROJECT_ID를 " + projectId + "로 맞춘 뒤 03번, 04번을 실행해주세요.");
        printTables("project");
    }

    /**
     * 03. 리워드 2개 등록 + 대표 이미지 첨부 + 승인 신청을 한 번에 실행하고,
     * 저장된 이미지를 원본과 다른 폴더로 다운로드한다.
     *
     * <p>실행 중 키보드로 두 번 입력한다.</p>
     * <ol>
     *   <li>대표 이미지 원본 파일 경로 (예: 프로젝트 폴더의 smart_tumbler.jpg)</li>
     *   <li>다운로드 폴더 — 원본과 같은 폴더를 입력하면 거절되고 다시 묻는다.</li>
     * </ol>
     *
     * <p>기대 결과</p>
     * <ul>
     *   <li>reward 표: "기본 텀블러"(30,000원, 20개)와 "텀블러 세트"(50,000원, 10개)가 추가된다
     *       (resetDB() 직후라면 리워드 번호 63, 64). 첫 번째 리워드에 이미지가 저장된다.</li>
     *   <li>project 표: TEST_PROJECT_ID 프로젝트가 DRAFT → PENDING(승인 대기)으로 바뀐다.</li>
     *   <li>입력한 폴더에 원본과 같은 이미지 파일이 저장된다.</li>
     * </ul>
     * 리워드 등록과 승인 신청은 한 트랜잭션이므로, 이미지 형식이 잘못되는 등 하나라도 실패하면
     * 리워드도 등록되지 않는다.
     */
    public static void test03RegisterReward() throws SQLException {
        try {
            registerRewardsWithImage();
        } catch (IOException e) {
            view.message("파일을 확인해주세요: " + e.getMessage());
        }
    }

    /**
     * 네트워크 이미지 전송 시연 준비: 검사 프로젝트에 리워드가 없으면 하나 만들고,
     * 클라이언트에서 이미지를 올릴 리워드 번호를 알려준다.
     */
    public static void prepareImageDemo() throws SQLException {
        long projectId = TEST_PROJECT_ID;
        checkTestProject(projectId, "DRAFT");
        List<RewardDTO> rewards = service.getProjectDetail(1, projectId).getRewards();
        long rewardId;
        if (rewards.isEmpty()) {
            rewardId = service.registerReward(1, projectId, "기본 텀블러", "텀블러 1개", 30000, 20, day(45));
        } else {
            rewardId = rewards.get(0).getRewardId();
        }
        view.message("ClientMain에서 maker1으로 로그인한 뒤 입력할 리워드 번호: " + rewardId);
    }

    /** 03번의 실제 처리. 파일 경로를 키보드로 입력받기 때문에 IOException을 따로 처리한다. */
    private static void registerRewardsWithImage() throws SQLException, IOException {
        view.title("03 리워드 등록 및 프로젝트 신청");
        long makerId = 1;
        long projectId = TEST_PROJECT_ID;
        checkTestProject(projectId, "DRAFT");

        List<RewardDTO> rewards = new ArrayList<>();
        // 1. 등록할 리워드 2개 준비 (승인 신청 조건: 리워드 2개 이상)
        rewards.add(makeReward("기본 텀블러", "텀블러 1개", 30000, 20, day(45)));
        rewards.add(makeReward("텀블러 세트", "텀블러 2개와 파우치", 50000, 10, day(45)));

        Scanner keyboard = new Scanner(System.in);
        // 2. 원본 이미지 파일을 읽어 첫 번째 리워드의 대표 이미지로 첨부 (형식·크기 검사 포함)
        System.out.print("대표 이미지 원본 파일 경로: ");
        if (!keyboard.hasNextLine()) {
            return;
        }
        Path originalFile = readPath(keyboard.nextLine());
        ImageFiles.attach(rewards.get(0), originalFile);
        // 3. 리워드 등록과 승인 신청을 하나의 트랜잭션으로 처리한다 (DRAFT → PENDING).
        service.registerRewardsAndSubmit(makerId, projectId, rewards);

        view.message("프로젝트를 신청했습니다.");
        printTables("reward", "project");

        // 4. DB에 저장된 이미지를 다시 꺼내 원본과 다른 폴더에 저장 (요구사항: 다른 폴더로 다운로드)
        //    같은 폴더를 입력하면 saveToOtherDirectory가 거절하므로 올바른 폴더를 입력할 때까지 다시 묻는다.
        for (RewardDTO reward : service.getProjectDetail(makerId, projectId).getRewards()) {
            if (reward.isHasImage()) {
                RewardImageDTO image = service.getRewardImage(makerId, reward.getRewardId());
                while (true) {
                    System.out.print("이미지 다운로드 폴더 (원본과 다른 폴더): ");
                    if (!keyboard.hasNextLine()) {
                        return;
                    }
                    try {
                        Path saved = ImageFiles.saveToOtherDirectory(image, originalFile, readPath(keyboard.nextLine()));
                        view.message("이미지 저장 경로: " + saved);
                        break;
                    } catch (IOException e) {
                        view.message(e.getMessage());
                    }
                }
                break;
            }
        }
    }

    /**
     * 04. 관리자(admin, 회원 번호 3)가 승인 대기(PENDING) 프로젝트를 승인한다.
     *
     * <p>기대 결과</p>
     * <ul>
     *   <li>project 표: TEST_PROJECT_ID 프로젝트가 PENDING → APPROVED로 바뀌고,
     *       approved_by에 3(관리자), approved_at에 승인 시각이 기록된다.</li>
     *   <li>서포터가 보는 프로젝트 목록 맨 위에 그 프로젝트가 진행 중(ONGOING)으로 나타난다.</li>
     * </ul>
     * 03번을 실행하지 않아 PENDING 상태가 아니면 검사를 시작하지 않고 중단한다.
     */
    public static void test04ApproveProject() throws SQLException {
        view.title("04 프로젝트 승인");
        long adminId = 3;
        long projectId = TEST_PROJECT_ID;
        checkTestProject(projectId, "PENDING");

        printTables("project");
        service.approveProject(adminId, projectId);
        view.message("프로젝트를 승인했습니다.");
        printTables("project");
        view.printProjects("서포터가 보는 프로젝트 목록", service.searchProjects(new ProjectFilter()));
    }

    /**
     * 05. 서포터 개인정보 수정.
     *
     * <p>검사 대상: supporter1(회원 번호 11, 사전 데이터 이름 "박서포터").
     * 이 서포터는 사전 데이터에 후원 3건(funding_id 1, 3, 5)이 있다.</p>
     *
     * <p>확인할 내용 (수정 전·후 표 비교)</p>
     * <ul>
     *   <li>member 표: 11번 회원의 이름·연락처·주소가 새 값으로 바뀐다.</li>
     *   <li>funding 표: 1번, 3번, 5번 후원의 delivery_*_at_funding 열은 수정 전 값
     *       (박서포터 / 010-2000-0011 / 대구광역시 북구 대학로 11)이 그대로 남는다.</li>
     * </ul>
     * 후원을 신청할 때 회원의 배송 정보를 funding 테이블에 복사해 두기 때문에
     * (FundingDAO.insert 참고), 회원 정보를 나중에 바꿔도 이미 신청한 후원의 배송지는 바뀌지 않는다.
     *
     * <p>주의: 수정 내용은 바로 DB에 저장(자동 커밋)되고 resetDB() 전까지 유지된다.
     * 그래서 이후 화면에서 회원 이름을 조인해 보여주는 곳은 수정된 이름으로 나온다.
     * 예를 들어 08번 마지막 표(메이커의 후원 내역)에서 1번 후원은 supporter_name이 "심선용(수정)",
     * delivery_name_at_funding은 "박서포터"로 나와 두 값의 차이를 한 줄에서 확인할 수 있다.
     * 같은 값으로 바꾸는 것이므로 여러 번 실행해도 결과는 같다.</p>
     */
    public static void test05UpdateProfile() throws SQLException {
        view.title("05 개인정보 수정");
        long supporterId = 11;   // supporter1 (서포터 역할이 아니면 수정되지 않는다)

        // 1. 수정 전: 회원 정보와 후원 당시 배송지가 같은 값인지 확인
        view.message("수정 전");
        printTables("member", "funding");

        // 2. 이름·연락처·주소 수정 (서비스에서 빈 값과 길이를 검사한 뒤 member 테이블만 UPDATE)
        service.updateProfile(supporterId, "심선용(수정)", "010-5367-1348", "경북 구미시 봉곡서로82");

        // 3. 수정 후: member는 바뀌고 funding의 배송지(후원 당시 정보)는 그대로인지 확인
        view.message("수정 후");
        printTables("member", "funding");
        view.message("회원 정보가 바뀌어도 기존 후원의 배송지는 후원 당시 정보로 남습니다.");
    }

    /**
     * 06. 서포터에게 공개되는 프로젝트 목록.
     *
     * <p>승인(APPROVED)되고 시작일이 지난 프로젝트만 최신순으로 보여준다.
     * 기대 결과: 프로젝트 7(04번에서 승인), 5, 4, 3, 2, 1 — 6개.</p>
     * <ul>
     *   <li>프로젝트 6은 승인됐지만 시작일이 5일 뒤라서(UPCOMING) 목록에 나오지 않는다.</li>
     *   <li>마감된 프로젝트는 펀딩 결과가 계산되어 나온다: 2번 SUCCESS(목표 초과), 3번 FAILED(목표 미달).</li>
     * </ul>
     */
    public static void test06ViewProjects() {
        view.title("06 프로젝트 목록");
        view.printProjects("프로젝트", service.searchProjects(new ProjectFilter()));
    }

    /**
     * 07. 카테고리·진행 상태 조건으로 프로젝트를 필터링한다(조건을 함께 쓰는 경우 포함).
     *
     * <p>조건이 있는 항목만 WHERE 절에 추가되는 MyBatis 동적 SQL로 처리된다. 기대 결과:</p>
     * <ul>
     *   <li>테크 카테고리(1번): 프로젝트 7, 5, 3, 1</li>
     *   <li>진행 중(ONGOING): 프로젝트 7, 5, 4, 1</li>
     *   <li>마감(CLOSED): 프로젝트 3, 2</li>
     *   <li>리빙 카테고리(2번) + 마감: 프로젝트 2 — 두 조건이 AND로 함께 적용된다.</li>
     * </ul>
     */
    public static void test07FilterProjects() {
        view.title("07 프로젝트 필터링");

        // 각 필터 객체에서 값을 넣은 조건만 SQL의 WHERE 절에 추가된다.
        ProjectFilter category = new ProjectFilter();
        category.setCategoryId(1L);
        view.printProjects("테크 카테고리", service.searchProjects(category));

        ProjectFilter ongoing = new ProjectFilter();
        ongoing.setPeriodStatus("ONGOING");
        view.printProjects("진행 중인 프로젝트", service.searchProjects(ongoing));

        ProjectFilter closed = new ProjectFilter();
        closed.setPeriodStatus("CLOSED");
        view.printProjects("마감된 프로젝트", service.searchProjects(closed));

        ProjectFilter combined = new ProjectFilter();
        combined.setCategoryId(2L);
        combined.setPeriodStatus("CLOSED");
        view.printProjects("리빙 카테고리 중 마감된 프로젝트", service.searchProjects(combined));
    }

    /**
     * 08. 리워드 신청 (supporter2, 회원 번호 12 → 프로젝트 1의 리워드 11을 2개).
     *
     * <p>기대 결과</p>
     * <ul>
     *   <li>신청 전: 잔여수량 9, 후원건수 2, 모금액 70,000</li>
     *   <li>신청 후: 잔여수량 7, 후원건수 3, 모금액 110,000 (20,000원 × 2개 = 40,000원 증가)</li>
     *   <li>같은 프로젝트의 다른 리워드(12번)를 또 신청하면 DUPLICATE_FUNDING으로 거절된다
     *       (한 서포터는 한 프로젝트에 리워드 하나만 신청 가능).</li>
     *   <li>funding 표: 새 후원의 delivery_* 열에 신청 시점의 supporter2 정보가 복사되어 저장된다.</li>
     * </ul>
     * 재고 차감과 후원 저장은 한 트랜잭션이라, 하나가 실패하면 둘 다 반영되지 않는다.
     * 다시 실행하면 첫 신청부터 중복으로 거절되므로 resetDB() 후에 실행한다.
     */
    public static void test08ApplyReward() throws SQLException {
        view.title("08 리워드 신청");
        long supporterId = 12;
        long projectId = 1;
        long rewardId = 11;

        view.printState("신청 전", inspection.fundingState(projectId, rewardId));
        // 정상 신청: 재고 2개 차감 + 후원 1건 추가가 한 트랜잭션으로 처리된다.
        long fundingId = service.applyReward(supporterId, projectId, rewardId, 2);
        view.message("후원 번호: " + fundingId);
        view.printState("신청 후", inspection.fundingState(projectId, rewardId));

        // 같은 프로젝트에서 다른 리워드를 신청해도 중복 후원이다.
        try {
            service.applyReward(supporterId, projectId, 12, 1);
        } catch (BusinessException e) {
            view.message("신청 실패 (" + e.getCode() + "): " + e.getMessage());
        }

        // 메이커(maker1) 입장에서 새 후원과 후원 당시 배송지가 보이는지 확인한다.
        printTables("reward", "funding");
        TableDTO[] status = service.viewMakerFunding(1);
        view.printTable("메이커의 후원 내역 (후원 당시 배송지)", status[2]);
    }

    /**
     * 09. 리뷰 등록 (supporter1, 회원 번호 11 → 프로젝트 2에 별점 5).
     *
     * <p>리뷰는 "본인이 후원했고, 마감되었고, 목표 금액을 달성한" 프로젝트에만 쓸 수 있다.
     * 프로젝트 2는 마감·펀딩 성공(120%)이고 supporter1의 후원(3번)이 있어서 조건을 만족한다.</p>
     *
     * <p>기대 결과: review 표가 0행에서 1행이 되고,
     * 후원 3번의 리워드인 "정리함 기본 패키지"와 별점 5가 표시된다.</p>
     *
     * <p>참고: 같은 후원에 리뷰를 또 쓰면 DUPLICATE_REVIEW로 거절되고,
     * 마감됐지만 목표 미달인 프로젝트 3(FAILED)에는 리뷰를 쓸 수 없다.</p>
     */
    public static void test09RegisterReview() throws SQLException {
        view.title("09 리뷰 등록");
        long supporterId = 11;
        long projectId = 2;

        ProjectFilter filter = new ProjectFilter();
        filter.setPeriodStatus("CLOSED");
        view.printProjects("마감된 프로젝트", service.searchProjects(filter));
        printTables("review");

        service.registerReview(supporterId, projectId, 5, "정리함이 튼튼하고 사용하기 편합니다.");
        printTables("review");
    }

    /**
     * 10. 리워드 수량 확인 (프로젝트 5의 리워드 51, 전체 2개).
     *
     * <p>기대 결과</p>
     * <ul>
     *   <li>신청 전: 잔여수량 2, 후원건수 0, 모금액 0</li>
     *   <li>supporter3(13번)이 1개 신청 → 성공. 잔여수량 1, 후원건수 1, 모금액 10,000</li>
     *   <li>supporter4(14번)가 2개 신청 → OUT_OF_STOCK으로 거절</li>
     *   <li>실패 후: 잔여수량 1, 후원건수 1, 모금액 10,000 — 실패한 신청은 아무것도 바꾸지 않는다.</li>
     * </ul>
     * 재고는 "남은 수량 ≥ 신청 수량"일 때만 줄이는 조건부 UPDATE로 차감하므로 음수가 될 수 없다.
     * (두 사용자가 동시에 신청하는 시연은 network.ConcurrentFundingMain에서 한다.)
     */
    public static void test10ConcurrencyControl() throws SQLException {
        view.title("10 리워드 수량 확인");
        long projectId = 5;
        long rewardId = 51;

        view.printState("신청 전", inspection.fundingState(projectId, rewardId));
        // supporter3(13번)이 1개 신청 → 재고 2 → 1
        service.applyReward(13, projectId, rewardId, 1);
        view.message("1개 신청 성공");
        view.printState("신청 후", inspection.fundingState(projectId, rewardId));

        // supporter4(14번)가 2개 신청: 남은 수량은 1개이므로 실패해야 한다.
        try {
            service.applyReward(14, projectId, rewardId, 2);
        } catch (BusinessException e) {
            view.message("신청 실패 (" + e.getCode() + "): " + e.getMessage());
        }

        view.printState("실패 후", inspection.fundingState(projectId, rewardId));
        printTables("reward", "funding");
    }

    /** 오늘로부터 days일 뒤(음수면 전)의 날짜 */
    private static Date day(int days) {
        return Date.valueOf(LocalDate.now().plusDays(days));
    }

    /** 입력한 경로의 앞뒤 공백과 큰따옴표를 제거해 Path로 만든다. */
    private static Path readPath(String text) {
        String path = text.trim();
        if (path.startsWith("\"") && path.endsWith("\"") && path.length() >= 2) {
            path = path.substring(1, path.length() - 1);
        }
        return Path.of(path);
    }

    /**
     * 검사 대상 프로젝트가 기대한 상태인지 확인한다. 아니면 검사를 중단한다.
     * DRAFT를 기대하는 경우에는 REJECTED(거절 후 수정 가능)도 허용한다.
     */
    private static void checkTestProject(long projectId, String expectedStatus) throws SQLException {
        view.printTable("검사 대상 프로젝트", inspection.testProject(projectId));
        String status = inspection.projectStatus(projectId);
        if (expectedStatus.equals(status) || ("DRAFT".equals(expectedStatus) && "REJECTED".equals(status))) {
            return;
        }
        throw new BusinessException("INVALID_TEST_PROJECT",
                "대상 프로젝트가 없거나 상태가 맞지 않습니다. 02번에서 나온 번호와 TEST_PROJECT_ID를 확인해주세요.");
    }

    /** 검사용 리워드 입력값을 만든다. */
    private static RewardDTO makeReward(String name, String description, long amount, int quantity, Date deliveryDate) {
        RewardDTO reward = new RewardDTO();
        reward.setName(name);
        reward.setDescription(description);
        reward.setAmount(amount);
        reward.setQuantity(quantity);
        reward.setDeliveryDate(deliveryDate);
        return reward;
    }

    /** 지정한 테이블들의 현재 내용을 차례로 출력한다. */
    private static void printTables(String... tables) throws SQLException {
        for (String table : tables) {
            view.printTable(table, inspection.table(table));
        }
    }
}
