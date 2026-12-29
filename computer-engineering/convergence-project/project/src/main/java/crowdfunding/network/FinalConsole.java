package crowdfunding.network;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Scanner;

/**
 * 클라이언트 메뉴들이 공통으로 사용하는 입출력 도우미.
 *
 * <p>역할별 메뉴(메이커·서포터·관리자)는 하나의 서버 연결과 하나의 키보드를 공유한다.
 * 이 클래스는 키보드 입력 받기, 메뉴 요청을 패킷으로 보내기,
 * 서버의 텍스트 응답을 받아 출력하기를 한곳에 모아 각 메뉴 클래스의 코드를 단순하게 만든다.</p>
 */
final class FinalConsole {
    private final Scanner keyboard;
    /** 서버 → 클라이언트 스트림 */
    private final DataInputStream input;
    /** 클라이언트 → 서버 스트림 */
    private final DataOutputStream output;

    FinalConsole(Scanner keyboard, DataInputStream input, DataOutputStream output) {
        this.keyboard = keyboard;
        this.input = input;
        this.output = output;
    }

    /** 안내 문구를 출력하고 한 줄을 입력받는다. 앞뒤 공백은 제거한다. */
    String ask(String prompt) {
        return password(prompt).trim();
    }

    /** 안내 문구를 출력하고 한 줄을 그대로 입력받는다. 비밀번호는 공백도 의미가 있으므로 trim하지 않는다. */
    String password(String prompt) {
        System.out.print(prompt);
        return keyboard.nextLine();
    }

    /**
     * 메뉴 요청을 서버로 보내고 결과 텍스트를 출력한다.
     *
     * <p>처리 순서: 입력값 인코딩 → REQUEST 패킷 전송 → 응답(여러 패킷일 수 있음) 수신 → 출력</p>
     *
     * @param code   요청 코드 (예: {@link AdminActions#APPROVE})
     * @param fields 요청에 담을 입력값들
     */
    // 번호를 입력받는다. 0을 입력하면 null을 돌려주어 호출한 쪽이 이전 화면으로 돌아가게 한다.
    String askBack(String label) {
        String value = ask(label + " (0: 뒤로): ");
        return value.equals("0") ? null : value;
    }

    // 서버에 요청하고 결과 문장을 돌려준다. 화면에는 출력하지 않는다.
    String fetch(int code, String... fields) throws IOException {
        byte[] body;
        try {
            body = FinalWire.encode(fields);
        } catch (IOException e) {
            return "처리 실패: " + e.getMessage();
        }
        Protocol.write(output, new Packet(Protocol.REQUEST, code, body));
        return FinalWire.receiveText(input, code);
    }

    static boolean failed(String text) {
        return text.startsWith("처리 실패");
    }

    void call(int code, String... fields) throws IOException {
        System.out.println(fetch(code, fields));
    }

    /** 공개 프로젝트 목록 메뉴 (모든 역할이 같은 화면을 사용한다) */
    void publicProjects() throws IOException {
        SupportMenu.publicProjects(this);
    }

    /** 프로젝트 상세 메뉴 (모든 역할이 같은 화면을 사용한다) */
    void detail() throws IOException {
        SupportMenu.detail(this);
    }

    /** 검색 조건 없이(빈 값 4개) 공개 프로젝트 전체를 조회한다. */
    void showProjects() throws IOException {
        call(SupportActions.PUBLIC_PROJECTS, "", "", "", "");
    }

    // 이미지 다운로드: 프로젝트 목록 → 프로젝트 선택 → 대표 이미지가 있는 리워드 확인 → 리워드 번호 입력
    void downloadImage(ClientImages images) throws IOException {
        call(SupportActions.PUBLIC_PROJECTS, "", "", "", "");
        String projectId = askBack("이미지를 받을 리워드가 있는 프로젝트 번호");
        if (projectId == null) {
            return;
        }
        call(SupportActions.DETAIL, projectId);
        System.out.println("대표 이미지 칸에 파일 이름이 있는 리워드만 받을 수 있습니다.");
        images.download();
    }

    /** 리워드 신청은 기존 펀딩 프로토콜(REWARDS/FUND)을 사용하므로 ClientMain에 위임한다. */
    void applyReward() throws IOException {
        ClientMain.applyReward(keyboard, input, output, null);
    }

    // 목록에서 이미 고른 프로젝트가 있으면 번호를 다시 묻지 않는다.
    void applyReward(String projectId) throws IOException {
        ClientMain.applyReward(keyboard, input, output, projectId);
    }
}
