package crowdfunding.network;

import java.io.IOException;

/**
 * 서포터 클라이언트 메뉴 화면.
 *
 * <p>프로젝트 탐색(목록·검색·상세) → 리워드 신청 → 후원 내역 확인·취소 → 리뷰 작성 흐름을 제공한다.
 * 공개 프로젝트 목록과 상세 화면은 메이커·관리자 메뉴에서도 이 클래스의 메서드를 함께 사용한다.</p>
 */
class SupportMenu {
    static void run(FinalConsole ui, ClientImages images) throws IOException {
        while (true) {
            System.out.println("""

                    ============== 서포터 메뉴 ==============
                    [프로젝트 찾기]
                      1. 프로젝트 목록 (상세 / 리워드 신청 / 좋아요)
                      2. 프로젝트 필터링·정렬
                    [후원]
                      3. 리워드 신청
                      4. 내 후원 내역 (리워드 취소 / 리뷰 작성)
                    [내 정보]
                      5. 마이페이지 (내 정보 / 개인정보 수정 / 비밀번호 변경)
                      6. 리워드 이미지 다운로드
                      0. 로그아웃
                    ========================================""");
            switch (ui.ask("선택: ")) {
                case "1" -> browse(ui, new String[]{"", "", "", ""});
                case "2" -> {
                    String[] filter = filterInput(ui);
                    browse(ui, filter);
                }
                case "3" -> {
                    ui.call(SupportActions.PUBLIC_PROJECTS, "", "", "ONGOING", "");
                    ui.applyReward();
                }
                case "4" -> history(ui);
                case "5" -> myPage(ui);
                case "6" -> ui.downloadImage(images);
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    // 프로젝트 목록 화면: 같은 필터를 유지한 채 상세·신청·좋아요·정렬 변경을 바로 이용한다.
    private static void browse(FinalConsole ui, String[] filter) throws IOException {
        while (true) {
            ui.call(SupportActions.PUBLIC_PROJECTS, filter);
            System.out.println("""

                      1. 상세 보기   2. 리워드 신청   3. 좋아요 / 좋아요 취소
                      4. 정렬 변경   5. 필터 다시 설정   0. 서포터 메뉴로""");
            switch (ui.ask("선택: ")) {
                case "1" -> {
                    String id = ui.askBack("상세 보기할 프로젝트 번호");
                    if (id != null) {
                        ui.call(SupportActions.DETAIL, id);
                    }
                }
                case "2" -> {
                    String id = ui.askBack("리워드를 신청할 프로젝트 번호");
                    if (id != null) {
                        ui.applyReward(id);
                    }
                }
                case "3" -> {
                    String id = ui.askBack("좋아요할 프로젝트 번호");
                    if (id != null) {
                        ui.call(SupportActions.LIKE, id);
                    }
                }
                case "4" -> {
                    String sort = sortInput(ui);
                    if (sort != null) {
                        filter[3] = sort;
                    }
                }
                case "5" -> {
                    String[] next = filterInput(ui);
                    System.arraycopy(next, 0, filter, 0, 4);
                }
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    // 후원 내역을 보면서 같은 화면에서 후원 취소나 리뷰 작성을 한다.
    private static void history(FinalConsole ui) throws IOException {
        while (true) {
            ui.call(SupportActions.HISTORY);
            System.out.println("\n  1. 리워드 취소(후원 취소)   2. 리뷰·별점 작성   0. 서포터 메뉴로");
            switch (ui.ask("선택: ")) {
                case "1" -> {
                    String id = ui.askBack("취소할 후원의 프로젝트 번호");
                    if (id != null) {
                        ui.call(SupportActions.CANCEL, id);
                    }
                }
                case "2" -> {
                    String id = ui.askBack("리뷰를 작성할 프로젝트 번호");
                    if (id != null) {
                        ui.call(SupportActions.REVIEW, id, ui.ask("별점 (1~5): "), ui.ask("리뷰 내용: "));
                    }
                }
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    // 프로젝트명, 카테고리, 진행 상태, 정렬 기준을 차례로 입력받는다. 값이 없으면 전체/최신순이다.
    private static String[] filterInput(FinalConsole ui) throws IOException {
        String keyword = ui.ask("프로젝트명 (전체는 Enter): ");
        ui.call(SupportActions.CATEGORIES);
        String category = ui.ask("카테고리 번호 (전체는 Enter 또는 0): ");
        String period = filterChoice(ui, "진행 상태 (0 전체, 1 진행 중, 2 마감): ", "", "ONGOING", "CLOSED");
        String sort = sortInput(ui);
        return new String[]{keyword, "0".equals(category) ? "" : category, period, sort == null ? "" : sort};
    }

    private static String sortInput(FinalConsole ui) throws IOException {
        return filterChoice(ui, "정렬 (0 최신순, 1 모집금액순, 2 마감임박순, 3 좋아요 순): ",
                "", "AMOUNT", "DEADLINE", "LIKES");
    }
    /**
     * 서포터 회원가입. 로그인 전 첫 화면에서 호출된다.
     * 아이디·비밀번호 형식 검사와 중복 확인은 서버가 한다.
     */
    static void signup(FinalConsole ui) throws IOException {
        ui.call(SupportActions.SIGNUP, ui.ask("새 아이디 (영문·숫자·_, 4~50자): "),
                ui.password("비밀번호 (4~100자): "), ui.ask("이름: "), ui.ask("연락처: "), ui.ask("주소: "));
    }

    /**
     * 검색 조건을 입력받아 공개 프로젝트 목록을 요청한다.
     * 입력하지 않은 조건은 빈 문자열로 보내며, 서버는 빈 값을 "조건 없음"으로 처리한다.
     * 요청 입력값 순서: 검색어, 카테고리 번호, 진행 상태, 정렬 기준
     */
    static void publicProjects(FinalConsole ui) throws IOException {
        String keyword = ui.ask("프로젝트명 (전체는 Enter): ");
        ui.call(SupportActions.CATEGORIES);
        String category = ui.ask("카테고리 번호 (전체는 Enter 또는 0): ");
        String period = filterChoice(ui, "진행 상태 (0 전체, 1 진행 중, 2 마감): ", "", "ONGOING", "CLOSED");
        String sort = filterChoice(ui, "정렬 (0 최신순, 1 모집금액순, 2 마감임박순, 3 좋아요 순): ",
                "", "AMOUNT", "DEADLINE", "LIKES");
        ui.call(SupportActions.PUBLIC_PROJECTS, keyword, "0".equals(category) ? "" : category, period, sort);
    }

    /**
     * 번호로 선택지를 고르게 하고, 고른 번호에 해당하는 값을 돌려준다.
     * 예) values = {"", "ONGOING", "CLOSED"} 에서 1을 입력하면 "ONGOING".
     * Enter만 누르면 0번(전체/기본값)을 고른 것으로 본다. 잘못 입력하면 다시 묻는다.
     */
    private static String filterChoice(FinalConsole ui, String prompt, String... values) throws IOException {
        while (true) {
            String choice = ui.ask(prompt);
            if (choice.isEmpty()) {
                return values[0];
            }
            for (int i = 0; i < values.length; i++) {
                if (Integer.toString(i).equals(choice)) {
                    return values[i];
                }
            }
            System.out.println("목록에 있는 번호를 입력해주세요.");
        }
    }

    /** 프로젝트 번호를 입력받아 상세 정보(리워드·좋아요·리뷰 포함)를 요청한다. */
    static void detail(FinalConsole ui) throws IOException {
        ui.call(SupportActions.DETAIL, ui.ask("프로젝트 번호: "));
    }

    // 현재 정보를 보여 주고, 고른 항목 하나만 바꾼다. 나머지 항목은 그대로 둔다.
    private static void editProfile(FinalConsole ui) throws IOException {
        while (true) {
            String info = ui.fetch(SupportActions.ACCOUNT);
            if (FinalConsole.failed(info)) {
                System.out.println(info);
                return;
            }
            System.out.println("\n▶ 내 정보\n" + info);
            System.out.println("\n  수정할 항목: 1. 이름   2. 연락처   3. 주소   0. 뒤로");
            String choice = ui.ask("선택: ");
            String[] keys = {"이름", "연락처", "주소"};
            String[] current = {accountValue(info, "이름"), accountValue(info, "연락처"), accountValue(info, "주소")};
            int index;
            switch (choice) {
                case "1" -> index = 0;
                case "2" -> index = 1;
                case "3" -> index = 2;
                case "0" -> { return; }
                default -> {
                    System.out.println("메뉴 번호를 확인해주세요.");
                    continue;
                }
            }
            current[index] = ui.ask("새 " + keys[index] + ": ");
            ui.call(SupportActions.UPDATE_PROFILE, current);
        }
    }

    private static String accountValue(String info, String key) {
        for (String line : info.split("\\R")) {
            if (line.startsWith(key + " ")) {
                return line.substring(key.length() + 1);
            }
        }
        return "";
    }

    /**
     * 마이페이지: 내 정보 조회, 개인정보 수정, 비밀번호 변경, 후원 내역.
     * 비밀번호는 공백도 그대로 보내도록 password()로 입력받는다.
     */
    private static void myPage(FinalConsole ui) throws IOException {
        while (true) {
            System.out.println("\n[마이페이지]\n1. 내 정보   2. 개인정보 수정   3. 비밀번호 변경   4. 내 후원 내역   0. 돌아가기");
            switch (ui.ask("선택: ")) {
                case "1" -> ui.call(SupportActions.ACCOUNT);
                case "2" -> editProfile(ui);
                case "3" -> ui.call(SupportActions.PASSWORD,
                        ui.password("현재 비밀번호: "), ui.password("새 비밀번호: "));
                case "4" -> ui.call(SupportActions.HISTORY);
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }
}
