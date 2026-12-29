package crowdfunding.network;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class MakerMenu {
    private static final Pattern NUMBER = Pattern.compile("번호 (\\d+)");

    static void run(FinalConsole ui, ClientImages images) throws IOException {
        while (true) {
            System.out.println("""

                    ============== 메이커 메뉴 ==============
                    [프로젝트 등록·관리]
                      1. 프로젝트 기본 정보 등록 (리워드 등록·승인 신청까지 이어서)
                      2. 내 프로젝트·승인 상태 (승인 신청 / 수정 / 재신청)
                      3. 리워드 관리 (등록 / 수정 / 삭제)
                      4. 리워드 이미지 업로드
                    [현황 조회]
                      5. 프로젝트별 펀딩 현황
                      6. 프로젝트 리뷰 조회 (최신순)
                    [공개 프로젝트]
                      7. 공개 프로젝트 목록
                      8. 프로젝트 상세
                      9. 리워드 이미지 다운로드
                      0. 로그아웃
                    ========================================""");
            switch (ui.ask("선택: ")) {
                case "1" -> register(ui, images);
                case "2" -> myProjects(ui);
                case "3" -> manageRewards(ui);
                case "4" -> uploadImage(ui, images);
                case "5" -> ui.call(MakerActions.FUNDING);
                case "6" -> reviews(ui);
                case "7" -> ui.publicProjects();
                case "8" -> ui.detail();
                case "9" -> ui.downloadImage(images);
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    // 기본 정보 → 리워드(지금/나중에) → 이미지 업로드·승인 신청을 한 흐름으로 안내한다.
    private static void register(FinalConsole ui, ClientImages images) throws IOException {
        System.out.println("\n[프로젝트 기본 정보 등록]");
        String[] form = projectInput(ui);
        if (form == null) {
            return;
        }
        String result = ui.fetch(MakerActions.CREATE_PROJECT, form);
        System.out.println(result);
        Matcher matcher = NUMBER.matcher(result);
        if (FinalConsole.failed(result) || !matcher.find()) {
            return;
        }
        String projectId = matcher.group(1);
        List<String> rewardIds = new ArrayList<>();
        System.out.println("\n리워드를 지금 등록할까요?\n  1. 지금 등록   2. 나중에 등록");
        if (ui.ask("선택: ").equals("1")) {
            do {
                String reward = ui.fetch(MakerActions.ADD_REWARD, rewardInput(ui, projectId));
                System.out.println(reward);
                Matcher id = NUMBER.matcher(reward);
                if (!FinalConsole.failed(reward) && id.find()) {
                    rewardIds.add(id.group(1));
                }
                System.out.println("\n리워드를 더 등록할까요?\n  1. 예   2. 아니오");
            } while (ui.ask("선택: ").equals("1"));
        } else {
            System.out.println("나중에 [3. 리워드 관리]에서 등록할 수 있습니다.");
            return;
        }
        submitStep(ui, images, projectId, rewardIds);
    }

    private static void submitStep(FinalConsole ui, ClientImages images, String projectId,
                                   List<String> rewardIds) throws IOException {
        while (true) {
            System.out.println("\n[프로젝트 " + projectId + " 승인 신청]");
            System.out.println("등록한 리워드 번호: " + (rewardIds.isEmpty() ? "없음" : String.join(", ", rewardIds)));
            System.out.println("리워드 2개 이상과 대표 이미지가 있어야 신청할 수 있습니다.");
            System.out.println("  1. 리워드 이미지 업로드   2. 승인 신청   0. 메이커 메뉴로");
            switch (ui.ask("선택: ")) {
                case "1" -> images.upload();
                case "2" -> {
                    String result = ui.fetch(MakerActions.SUBMIT, projectId);
                    System.out.println(result);
                    if (!FinalConsole.failed(result)) {
                        return;
                    }
                }
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    // 내 프로젝트 목록을 보면서 같은 화면에서 신청·수정·재신청을 이어서 한다.
    private static void myProjects(FinalConsole ui) throws IOException {
        while (true) {
            ui.call(MakerActions.MY_PROJECTS);
            System.out.println("\n  1. 승인 신청   2. 프로젝트 수정   3. 수정 후 재신청   0. 메이커 메뉴로");
            switch (ui.ask("선택: ")) {
                case "1" -> {
                    String id = ui.askBack("승인 신청할 프로젝트 번호");
                    if (id != null) {
                        System.out.println("리워드 2개 이상과 대표 이미지가 있어야 신청할 수 있습니다.");
                        ui.call(MakerActions.SUBMIT, id);
                    }
                }
                case "2" -> editProject(ui, MakerActions.EDIT_PROJECT, "수정할 프로젝트 번호");
                case "3" -> editProject(ui, MakerActions.RESUBMIT, "수정 후 재신청할 프로젝트 번호");
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    // 현재 값을 보여 주고, 고른 항목만 바꾼 뒤 한 번에 저장한다. 바꾸지 않은 항목은 현재 값 그대로 보낸다.
    private static void editProject(FinalConsole ui, int code, String label) throws IOException {
        String id = ui.askBack(label);
        if (id == null) {
            return;
        }
        String info = ui.fetch(MakerActions.PROJECT_FORM, id);
        if (FinalConsole.failed(info)) {
            System.out.println(info);
            return;
        }
        // 0 카테고리 번호, 1 이름, 2 설명, 3 목표 금액, 4 시작일, 5 종료일
        String[] value = {formValue(info, "category_id"), formValue(info, "name"), formValue(info, "description"),
                formValue(info, "target"), formValue(info, "start"), formValue(info, "end")};
        String categoryName = formValue(info, "category_name");
        String saveLabel = code == MakerActions.RESUBMIT ? "7. 저장하고 재신청" : "7. 저장";
        while (true) {
            System.out.println("\n▶ 프로젝트 " + id + " 수정 (아직 저장되지 않았습니다)");
            System.out.println(TextTable.field("카테고리", categoryName));
            System.out.println(TextTable.field("프로젝트명", value[1]));
            System.out.println(TextTable.field("설명", value[2]));
            System.out.println(TextTable.field("목표 금액", TextTable.money(value[3]) + "원"));
            System.out.println(TextTable.field("시작일", value[4]));
            System.out.println(TextTable.field("종료일", value[5]));
            System.out.println("\n  수정할 항목: 1. 카테고리  2. 프로젝트명  3. 설명  4. 목표 금액  5. 시작일  6. 종료일");
            System.out.println("  " + saveLabel + "   0. 저장하지 않고 뒤로");
            switch (ui.ask("선택: ")) {
                case "1" -> {
                    ui.call(SupportActions.CATEGORIES);
                    String category = ui.askBack("새 카테고리 번호");
                    if (category != null) {
                        value[0] = category;
                        categoryName = "번호 " + category + " (저장 후 이름이 적용됩니다)";
                    }
                }
                case "2" -> value[1] = ui.ask("새 프로젝트명: ");
                case "3" -> value[2] = ui.ask("새 설명: ");
                case "4" -> value[3] = ui.ask("새 목표 금액(원): ");
                case "5" -> value[4] = ui.ask("새 시작일 (YYYY-MM-DD): ");
                case "6" -> value[5] = ui.ask("새 종료일 (YYYY-MM-DD): ");
                case "7" -> {
                    String result = ui.fetch(code, id, value[0], value[1], value[2], value[3], value[4], value[5]);
                    System.out.println(result);
                    if (!FinalConsole.failed(result)) {
                        return;
                    }
                }
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    private static String formValue(String info, String key) {
        for (String line : info.split("\\R")) {
            if (line.startsWith(key + "=")) {
                return line.substring(key.length() + 1);
            }
        }
        return "";
    }

    private static void manageRewards(FinalConsole ui) throws IOException {
        ui.call(MakerActions.MY_PROJECTS);
        String projectId = ui.askBack("리워드를 관리할 프로젝트 번호");
        if (projectId == null) {
            return;
        }
        while (true) {
            ui.call(SupportActions.DETAIL, projectId);
            System.out.println("\n  1. 리워드 등록   2. 리워드 수정   3. 리워드 삭제   0. 메이커 메뉴로");
            switch (ui.ask("선택: ")) {
                case "1" -> ui.call(MakerActions.ADD_REWARD, rewardInput(ui, projectId));
                case "2" -> {
                    String id = ui.askBack("수정할 리워드 번호");
                    if (id != null) {
                        ui.call(MakerActions.EDIT_REWARD, rewardInput(ui, id));
                    }
                }
                case "3" -> {
                    String id = ui.askBack("삭제할 리워드 번호");
                    if (id != null && "y".equalsIgnoreCase(ui.ask("이 리워드를 삭제할까요? (y/n): "))) {
                        ui.call(MakerActions.DELETE_REWARD, id);
                    }
                }
                case "0" -> { return; }
                default -> System.out.println("메뉴 번호를 확인해주세요.");
            }
        }
    }

    private static void uploadImage(FinalConsole ui, ClientImages images) throws IOException {
        ui.call(MakerActions.MY_PROJECTS);
        String projectId = ui.askBack("이미지를 올릴 리워드가 있는 프로젝트 번호");
        if (projectId == null) {
            return;
        }
        ui.call(SupportActions.DETAIL, projectId);
        images.upload();
    }

    private static void reviews(FinalConsole ui) throws IOException {
        ui.call(MakerActions.MY_PROJECTS);
        String projectId = ui.askBack("리뷰를 볼 프로젝트 번호");
        if (projectId != null) {
            ui.call(MakerActions.REVIEWS, projectId);
        }
    }

    // 프로젝트 입력: 카테고리, 이름, 설명, 목표 금액, 시작일, 종료일. 카테고리에서 0을 입력하면 취소한다.
    private static String[] projectInput(FinalConsole ui) throws IOException {
        ui.call(SupportActions.CATEGORIES);
        String category = ui.askBack("카테고리 번호");
        if (category == null) {
            return null;
        }
        return new String[]{category,
                ui.ask("프로젝트명: "),
                ui.ask("프로젝트 설명: "),
                ui.ask("목표 금액(원): "),
                ui.ask("펀딩 시작일 (YYYY-MM-DD): "),
                ui.ask("펀딩 종료일 (YYYY-MM-DD): ")};
    }

    // 리워드 입력: 첫 값은 프로젝트 번호(등록) 또는 리워드 번호(수정)이다.
    private static String[] rewardInput(FinalConsole ui, String id) {
        return new String[]{id,
                ui.ask("리워드명: "),
                ui.ask("제공 내용: "),
                ui.ask("한 개당 후원 금액(원): "),
                ui.ask("제공 수량: "),
                ui.ask("제공 예정일 (YYYY-MM-DD): ")};
    }
}