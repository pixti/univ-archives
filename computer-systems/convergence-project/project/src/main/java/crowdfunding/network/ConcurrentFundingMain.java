package crowdfunding.network;

import crowdfunding.dto.MemberDTO;
import crowdfunding.dto.RewardDTO;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 동시성 제어 시연 프로그램.
 *
 * <p>남은 수량이 1개인 리워드에 서로 다른 서포터 두 명이 "동시에" 1개씩 신청한다.
 * 정상이라면 한 명만 성공하고 다른 한 명은 재고 부족(STOCK) 결과를 받아야 하며,
 * 남은 수량은 0이 되어야 한다(음수가 되거나 두 명 모두 성공하면 안 된다).</p>
 *
 * <p>동시에 요청을 보내는 방법</p>
 * <ol>
 *   <li>두 서포터가 각각 별도의 소켓으로 서버에 로그인한다(서버에서는 두 개의 스레드가 처리).</li>
 *   <li>두 스레드가 {@link CyclicBarrier}에서 서로를 기다린 뒤 같은 순간에 FUND 요청을 보낸다.</li>
 *   <li>서버는 리워드 행 잠금(SELECT ... FOR UPDATE)으로 두 트랜잭션을 차례로 처리한다.</li>
 * </ol>
 *
 * <p>실행: {@code java crowdfunding.network.ConcurrentFundingMain [서버 IP] [포트]}
 * (기본값: 프로젝트 5, 리워드 52 — 사전 데이터에서 남은 수량이 1개인 리워드)</p>
 */
public class ConcurrentFundingMain {
    /** 접속·응답 대기 시간 (10초). 서버가 응답하지 않아도 시연이 멈춰 있지 않게 한다. */
    private static final int TIMEOUT_MS = 10000;

    /**
     * 동시성 시연 실행.
     *
     * @param args [0] 서버 IP (기본 127.0.0.1), [1] 포트 (기본 9000)
     */
    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        try (Socket socketA = new Socket(); Socket socketB = new Socket()) {
            int port = args.length > 1 ? Integer.parseInt(args[1]) : 9000;
            long project = readId(keyboard, "프로젝트 번호", 5);
            long reward = readId(keyboard, "리워드 번호", 52);
            System.out.println("신청에 성공한 계정에는 실제로 후원 1건이 등록됩니다.");
            Applicant first = login(keyboard, "첫 번째", socketA, host, port);
            Applicant second = login(keyboard, "두 번째", socketB, host, port);
            if (first.id == second.id) {
                System.out.println("서로 다른 서포터 계정 두 개를 사용해주세요.");
                return;
            }
            int stock = first.stock(project, reward);
            int otherStock = second.stock(project, reward);
            System.out.println("신청 전 잔여 수량: " + stock);
            // 두 계정 모두에서 잔여 수량 1이 보여야 시연 조건이 맞는다.
            if (stock != 1 || otherStock != 1) {
                System.out.println("두 계정에서 모두 신청할 수 있고 재고가 1개 남은 리워드를 선택해주세요.");
                return;
            }

            // 두 신청자가 모두 await()에 도착해야 동시에 진행되는 출발선.
            // 첫 번째 신청자는 새 스레드에서, 두 번째 신청자는 main 스레드에서 실행한다.
            CyclicBarrier start = new CyclicBarrier(2);
            Thread thread = new Thread(() -> first.apply(start, project, reward));
            thread.start();
            second.apply(start, project, reward);
            // 새 스레드의 신청이 끝날 때까지 기다린다.
            thread.join();

            first.printResult();
            second.printResult();
            Applicant winner;
            Applicant other;
            // 기대 결과: 정확히 한 명은 SUCCESS, 다른 한 명은 STOCK(재고 부족)
            if (first.code == Protocol.SUCCESS && second.code == Protocol.STOCK) {
                winner = first;
                other = second;
            } else if (second.code == Protocol.SUCCESS && first.code == Protocol.STOCK) {
                winner = second;
                other = first;
            } else {
                System.out.println("두 계정의 결과와 후원 내역을 확인해주세요.");
                return;
            }
            // 성공한 계정은 이미 후원했으므로 리워드 목록은 다른 계정으로 다시 조회한다.
            int remaining = other.stock(project, reward);
            System.out.println("신청 후 잔여 수량: " + remaining);
            if (remaining == 0) {
                System.out.println("후원 1건 성공, 재고 부족 1건을 확인했습니다.");
                System.out.println("다시 시연하려면 " + winner.loginId
                        + " 계정의 후원 취소 메뉴에서 프로젝트 " + project + "번을 취소해주세요.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("시연을 중단했습니다.");
        } catch (NoSuchElementException e) {
            System.out.println("입력을 종료했습니다.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("시연을 진행할 수 없습니다. " + e.getMessage());
        }
    }

    /** 번호를 입력받는다. Enter만 누르면 기본값을 사용한다. */
    private static long readId(Scanner keyboard, String prompt, int defaultValue) {
        System.out.print(prompt + " (기본 " + defaultValue + "): ");
        String line = keyboard.nextLine().trim();
        return line.isEmpty() ? defaultValue : Long.parseLong(line);
    }

    /** 아이디·비밀번호를 입력받고 서버에 접속해 로그인한 신청자 객체를 만든다. */
    private static Applicant login(Scanner keyboard, String label, Socket socket, String host, int port)
            throws IOException {
        System.out.print(label + " 서포터 아이디: ");
        String loginId = keyboard.nextLine().trim();
        System.out.print("비밀번호: ");
        String password = keyboard.nextLine();
        socket.connect(new InetSocketAddress(host, port), TIMEOUT_MS);
        socket.setSoTimeout(TIMEOUT_MS);
        return new Applicant(socket, loginId, password);
    }

    /**
     * 신청자 한 명. 자기 소켓(서버 연결)과 신청 결과를 가진다.
     * apply()는 별도 스레드에서 실행되므로, 결과는 필드에 저장해 두었다가
     * join() 이후 main 스레드에서 읽는다.
     */
    private static class Applicant {
        private final DataInputStream input;
        private final DataOutputStream output;
        private final String loginId;
        private final long id;
        /** 서버가 보낸 신청 결과 코드 (아직 결과가 없으면 -1) */
        private int code = -1;
        /** 통신 오류 등으로 결과를 받지 못한 경우의 안내 문구 */
        private String error;

        /** 접속한 소켓으로 로그인하고, 서포터 계정인지 확인한다. */
        Applicant(Socket socket, String loginId, String password) throws IOException {
            this.loginId = loginId;
            input = new DataInputStream(socket.getInputStream());
            output = new DataOutputStream(socket.getOutputStream());
            Packet packet = ClientMain.exchange(input, output, Protocol.LOGIN, Protocol.loginData(loginId, password));
            if (packet.getType() == Protocol.RESULT) {
                ClientMain.showResult(packet, null);
                throw new IOException(loginId + "의 로그인 정보를 확인해주세요.");
            }
            ClientMain.expect(packet, Protocol.LOGIN);
            MemberDTO member = Protocol.readMemberData(packet.getData());
            if (!"SUPPORTER".equals(member.getRole())) {
                throw new IOException("서포터 계정으로 로그인해주세요.");
            }
            id = member.getMemberId();
        }

        /**
         * REWARDS 요청으로 프로젝트의 리워드 목록을 받아 해당 리워드의 남은 수량을 찾는다.
         * 이미 이 프로젝트에 후원한 계정은 목록 조회가 거절되므로, 신청 후 확인은 다른 계정으로 한다.
         */
        int stock(long project, long reward) throws IOException {
            Packet packet = ClientMain.exchange(input, output, Protocol.REWARDS, Protocol.projectRequestData(project));
            if (packet.getType() == Protocol.RESULT) {
                ClientMain.showResult(packet, null);
                throw new IOException(loginId + "의 리워드 신청 가능 여부를 확인해주세요.");
            }
            ClientMain.expect(packet, Protocol.REWARDS);
            for (RewardDTO item : Protocol.readRewardListData(packet.getData())) {
                if (item.getRewardId() == reward) {
                    return item.getRemainingQuantity();
                }
            }
            throw new IOException("프로젝트에 해당 리워드가 없습니다.");
        }

        /** 출발선에서 상대를 기다린 뒤 리워드 1개를 신청하고 결과 코드를 저장한다. */
        void apply(CyclicBarrier start, long project, long reward) {
            try {
                // 요청 본문은 미리 만들어 두어 출발 후에는 전송만 하도록 한다(두 요청의 시간 차를 줄임).
                byte[] body = Protocol.fundingData(project, reward, 1);
                // 두 스레드가 모두 여기에 도착하면 동시에 다음 줄로 진행한다.
                start.await(TIMEOUT_MS, TimeUnit.MILLISECONDS);
                Packet result = ClientMain.exchange(input, output, Protocol.FUND, body);
                if (result.getType() != Protocol.RESULT) {
                    throw new IOException("서버 결과 형식을 확인해주세요.");
                }
                Protocol.expectEmpty(result.getData());
                code = result.getCode();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                error = "요청이 중단됐습니다.";
            } catch (IOException | BrokenBarrierException | TimeoutException e) {
                error = "결과를 확인하지 못했습니다. 내 후원 내역을 확인해주세요.";
            }
        }

        /** "아이디 → 결과" 형식으로 신청 결과를 출력한다. */
        void printResult() throws IOException {
            System.out.print(loginId + " → ");
            if (error != null) {
                System.out.println(error);
            } else {
                ClientMain.showResult(new Packet(Protocol.RESULT, code, new byte[0]), "리워드 1개 신청 성공");
            }
        }
    }
}
