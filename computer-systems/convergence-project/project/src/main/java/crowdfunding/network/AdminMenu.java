package crowdfunding.network;

import java.io.IOException;

class AdminMenu {
    static void run(FinalConsole ui, ClientImages images) throws IOException {
        while (true) {
            System.out.println("""

                    ============== 관리자 메뉴 ==============
                    [프로젝트 승인]
                      1. 승인 관리 (대기 목록 → 승인 / 거절)
                    [펀딩 현황]
                      2. 프로젝트별 펀딩 현황 (최신순)
                      3. 펀딩 현황 정렬 (총 펀딩 금액 / 달성률 / 서포터 수)
                      4. 프로젝트 개설자·후원자 조회
                      5. 프로젝트 등록·승인 현황
                    [프로젝트 보기]
                      6. 공개 프로젝트 목록
                      7. 프로젝트 상세
                      8. 리워드 이미지 다운로드
                      0. 로그아웃
                    ========================================""");
            switch (ui.ask("선택: ")) {
                case "1" -> approvals(ui);
                case "2" -> ui.call(AdminActions.FUNDING);
                case "3" -> sortedFunding(ui);
                case "4" -> people(ui);
                case "5" -> ui.call(AdminActions.REGISTRATIONS);
                case "6" -> ui.publicProjects();
                case "7" -> ui.detail();
                case "8" -> ui.downloadImage(images);
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    // 승인 대기 목록을 보여 주고, 그 화면에서 바로 승인하거나 거절한다.
    private static void approvals(FinalConsole ui) throws IOException {
        while (true) {
            String pending = ui.fetch(AdminActions.PENDING);
            System.out.println(pending);
            if (pending.contains("표시할 항목이 없습니다")) {
                System.out.println("\n승인 대기 중인 프로젝트가 없습니다. 승인하거나 거절할 프로젝트가 없어 관리자 메뉴로 돌아갑니다.");
                return;
            }
            System.out.println("\n  1. 승인   2. 거절 및 사유 작성   0. 관리자 메뉴로");
            switch (ui.ask("선택: ")) {
                case "1" -> {
                    String id = ui.askBack("승인할 프로젝트 번호");
                    if (id != null) {
                        ui.call(AdminActions.APPROVE, id);
                    }
                }
                case "2" -> {
                    String id = ui.askBack("거절할 프로젝트 번호");
                    if (id != null) {
                        ui.call(AdminActions.REJECT, id, ui.ask("거절 사유: "));
                    }
                }
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    // 프로젝트 번호를 외우지 않도록 목록을 먼저 보여 준다.
    private static void people(FinalConsole ui) throws IOException {
        ui.call(AdminActions.REGISTRATIONS);
        String id = ui.askBack("조회할 프로젝트 번호");
        if (id != null) {
            ui.call(AdminActions.PEOPLE, id);
        }
    }

    private static void sortedFunding(FinalConsole ui) throws IOException {
        System.out.println("""

                [펀딩 현황 정렬]
                  1. 총 펀딩 금액 많은 순   2. 총 펀딩 금액 적은 순
                  3. 달성률 높은 순         4. 달성률 낮은 순
                  5. 서포터 많은 순         6. 서포터 적은 순
                  0. 뒤로""");
        String key;
        String direction;
        switch (ui.ask("선택: ")) {
            case "1" -> { key = "TOTAL_AMOUNT"; direction = "DESC"; }
            case "2" -> { key = "TOTAL_AMOUNT"; direction = "ASC"; }
            case "3" -> { key = "ACHIEVEMENT"; direction = "DESC"; }
            case "4" -> { key = "ACHIEVEMENT"; direction = "ASC"; }
            case "5" -> { key = "SUPPORTERS"; direction = "DESC"; }
            case "6" -> { key = "SUPPORTERS"; direction = "ASC"; }
            case "0" -> { return; }
            default -> {
                System.out.println("목록에 있는 번호를 입력해주세요.");
                return;
            }
        }
        ui.call(AdminActions.FUNDING, key, direction);
    }
}