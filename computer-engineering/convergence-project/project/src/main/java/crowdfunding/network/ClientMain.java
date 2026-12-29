package crowdfunding.network;

import crowdfunding.dto.MemberDTO;
import crowdfunding.dto.RewardDTO;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 크라우드펀딩 클라이언트의 시작점.
 *
 * <p>서버에 TCP로 접속한 뒤 첫 화면(로그인/회원가입)을 보여주고,
 * 로그인한 회원의 역할(메이커·관리자·서포터)에 맞는 메뉴로 이동한다.
 * 메뉴에서 로그아웃하면 다시 첫 화면으로 돌아오며, 연결은 프로그램을 종료할 때까지 유지된다.</p>
 *
 * <p>로그인·리워드 신청처럼 처음부터 설계한 기본 프로토콜(LOGIN, REWARDS, FUND 등)을
 * 주고받는 공통 메서드(exchange, expect, showResult)도 이 클래스에 있다.</p>
 *
 * <p>실행: {@code java crowdfunding.network.ClientMain [서버 IP] [포트]} (기본 127.0.0.1:9000)</p>
 */
public class ClientMain {
    /**
     * 클라이언트 실행.
     *
     * @param args [0] 서버 IP (기본 127.0.0.1), [1] 포트 (기본 9000)
     */
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "172.30.93.109";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 9000;

        // 소켓 스트림을 버퍼로 감싸 작은 쓰기가 여러 번 일어나도 한 번에 전송되게 한다.
        try (Socket socket = new Socket(host, port);
             DataInputStream input = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
             DataOutputStream output = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()))) {
            // 서버 응답을 최대 30초까지 기다린다. 그 이상 응답이 없으면 IOException이 발생한다.
            socket.setSoTimeout(ImageTransfer.READ_TIMEOUT_MS);
            Scanner keyboard = new Scanner(System.in);
            ClientImages images = new ClientImages(keyboard, input, output);
            FinalConsole ui = new FinalConsole(keyboard, input, output);
            while (true) {
                System.out.println("\n1. 로그인   2. 서포터 회원가입   0. 종료");
                System.out.print("선택: ");
                String choice = keyboard.nextLine().trim();
                if ("0".equals(choice)) {
                    break;
                }
                if ("2".equals(choice)) {
                    SupportMenu.signup(ui);
                    continue;
                }
                if (!"1".equals(choice)) {
                    System.out.println("메뉴 번호를 확인해주세요.");
                    continue;
                }

                String loginId = ui.ask("아이디: ");
                String password = ui.password("비밀번호: ");
                // DB 열 길이(login_id 50자, password 100자)를 넘는 입력은 서버로 보내지 않는다.
                if (loginId.isEmpty() || loginId.length() > 50 || password.isEmpty() || password.length() > 100) {
                    System.out.println("아이디와 비밀번호를 확인해주세요.");
                    continue;
                }
                Packet response = exchange(input, output, Protocol.LOGIN, Protocol.loginData(loginId, password));
                if (response.getType() == Protocol.RESULT) {
                    showResult(response, null);
                    continue;
                }
                expect(response, Protocol.LOGIN);
                MemberDTO member = Protocol.readMemberData(response.getData());
                System.out.println(member.getName() + "님 로그인했습니다.");

                // 역할에 따라 다른 메뉴를 실행한다. 메뉴에서 0을 고르면 돌아와서 로그아웃한다.
                switch (member.getRole()) {
                    case "MAKER" -> MakerMenu.run(ui, images);
                    case "ADMIN" -> AdminMenu.run(ui, images);
                    case "SUPPORTER" -> SupportMenu.run(ui, images);
                    default -> System.out.println("계정 유형을 확인해주세요.");
                }
                logout(input, output);
            }
        // 입력 스트림이 끝난 경우(Ctrl+Z 등)
        } catch (NoSuchElementException e) {
            System.out.println("입력을 종료했습니다.");
        } catch (IOException e) {
            System.out.println("서버 연결을 확인해주세요: " + e.getMessage());
        }
    }

    /**
     * 리워드 신청 (서포터 메뉴 2번).
     *
     * <ol>
     *   <li>REWARDS 요청: 프로젝트의 신청 가능한 리워드 목록과 남은 수량을 받는다.
     *       (이미 후원했거나 후원 기간이 아니면 서버가 실패 결과를 보낸다)</li>
     *   <li>리워드 번호와 수량을 입력받는다.</li>
     *   <li>FUND 요청: 서버가 재고를 확인·차감하고 후원을 등록한 뒤 결과 코드를 보낸다.</li>
     * </ol>
     */
    static void applyReward(Scanner keyboard, DataInputStream input, DataOutputStream output, String presetProjectId) throws IOException {
        try {
                long projectId;
            if (presetProjectId != null) {
                projectId = Long.parseLong(presetProjectId.trim());
            }
            else {
                System.out.print("프로젝트 번호 (0: 돌아가기): ");
                projectId = Long.parseLong(keyboard.nextLine().trim());
            }
            // 1. REWARDS 요청: 신청할 수 있는 리워드 목록 받기 (안 되면 서버가 RESULT로 이유를 보냄)
            Packet response = exchange(input, output, Protocol.REWARDS, Protocol.projectRequestData(projectId));
            if (response.getType() == Protocol.RESULT) {
                showResult(response, null);
                return;
            }
            expect(response, Protocol.REWARDS);
            List<RewardDTO> rewards = Protocol.readRewardListData(response.getData());
            if (rewards.isEmpty()) {
                System.out.println("신청할 수 있는 리워드가 없습니다.");
                return;
            }
            // 2. 리워드 목록 출력 후 리워드 번호와 수량 입력
            List<List<String>> rows = new java.util.ArrayList<>();
            for (RewardDTO reward : rewards) {
                rows.add(List.of(String.valueOf(reward.getRewardId()), reward.getName(),
                        String.valueOf(reward.getAmount()), String.valueOf(reward.getRemainingQuantity())));
            }
            System.out.println(TextTable.render("신청할 리워드",
                    List.of("reward_id", "reward_name", "amount", "remaining_quantity"), rows, "개"));
            long rewardId = Long.parseLong(keyboard.nextLine().trim());
            if (rewardId == 0) {
                return;
            }
            System.out.print("신청 수량: ");
            int quantity = Integer.parseInt(keyboard.nextLine().trim());
            // 3. FUND 요청: 서버가 재고 확인·차감과 후원 저장을 한 트랜잭션으로 처리하고 결과 코드를 보낸다.
            //    (후원자 번호는 보내지 않는다. 서버가 이 연결의 로그인 정보를 사용한다.)
            response = exchange(input, output, Protocol.FUND, Protocol.fundingData(projectId, rewardId, quantity));
            showResult(response, "리워드 신청이 완료됐습니다.");
        } catch (NumberFormatException e) {
            System.out.println("프로젝트·리워드 번호와 수량은 숫자로 입력해주세요.");
        }
    }

    /**
     * 요청 패킷 하나를 보내고 응답 패킷 하나를 받는다 (요청-응답 1회).
     *
     * @param code 요청 코드
     * @param data 요청 본문
     * @return 서버의 응답 패킷 (RESPONSE 또는 RESULT)
     */
    static Packet exchange(DataInputStream input, DataOutputStream output, int code, byte[] data) throws IOException {
        Protocol.write(output, new Packet(Protocol.REQUEST, code, data));
        return readResponse(input);
    }

    /** 응답 패킷을 하나 읽는다. 서버가 연결을 끊었으면 예외를 던진다. */
    static Packet readResponse(DataInputStream input) throws IOException {
        Packet response = Protocol.read(input);
        if (response == null) {
            throw new IOException("서버와의 연결이 종료됐습니다.");
        }
        return response;
    }

    /** 응답이 기대한 종류(RESPONSE + 해당 코드)인지 확인하고, 아니면 프로토콜 오류로 처리한다. */
    static void expect(Packet response, int code) throws IOException {
        if (response.getType() != Protocol.RESPONSE || response.getCode() != code) {
            throw new IOException("응답 형식이 맞지 않습니다.");
        }
    }

    /** 서버에 로그아웃을 알려 이 연결의 로그인 정보를 지우게 한다. */
    private static void logout(DataInputStream input, DataOutputStream output) throws IOException {
        Packet response = exchange(input, output, Protocol.LOGOUT, new byte[0]);
        expect(response, Protocol.LOGOUT);
        Protocol.expectEmpty(response.getData());
        System.out.println("로그아웃했습니다.");
    }

    /**
     * RESULT 패킷의 결과 코드를 사용자에게 보여줄 문장으로 바꾸어 출력한다.
     *
     * @param successMessage 성공(SUCCESS)일 때 출력할 문장. 성공이 올 수 없는 상황이면 null
     */
    static void showResult(Packet response, String successMessage) throws IOException {
        if (response.getType() != Protocol.RESULT) {
            throw new IOException("결과 메시지가 아닙니다.");
        }
        Protocol.expectEmpty(response.getData());
        switch (response.getCode()) {
            case Protocol.SUCCESS:
                if (successMessage == null) {
                    throw new IOException("필요한 응답 데이터가 없습니다.");
                }
                System.out.println(successMessage);
                break;
            case Protocol.DUPLICATE:
                System.out.println("이미 후원한 프로젝트입니다.");
                break;
            case Protocol.STOCK:
                System.out.println("리워드의 남은 수량이 부족합니다.");
                break;
            case Protocol.CLOSED:
                System.out.println("현재 후원할 수 없는 프로젝트입니다.");
                break;
            case Protocol.INVALID_REWARD:
                System.out.println("해당 프로젝트의 리워드가 아닙니다.");
                break;
            case Protocol.BAD_REQUEST:
                System.out.println("로그인 상태와 입력한 내용을 확인해주세요.");
                break;
            case Protocol.LOGIN_FAILED:
                System.out.println("아이디 또는 비밀번호가 올바르지 않습니다.");
                break;
            case Protocol.NO_IMAGE:
                System.out.println("이 리워드에는 등록된 이미지가 없습니다.");
                break;
            case Protocol.IMAGE_DENIED:
                System.out.println("이미지를 처리할 권한이 없습니다. 프로젝트의 소유자와 공개·승인 상태를 확인해주세요.");
                break;
            case Protocol.INVALID_IMAGE:
                System.out.println("이미지의 형식이나 크기를 확인해주세요. 최대 크기는 5MB입니다.");
                break;
            default:
                System.out.println("서버에서 처리하지 못했습니다. 잠시 후 다시 시도해주세요.");
        }
    }
}
