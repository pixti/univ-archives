package crowdfunding.network;

import crowdfunding.config.Database;
import crowdfunding.service.CrowdfundingService;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * 크라우드펀딩 서버의 시작점.
 *
 * <p>동작 방식 (스레드 기반 다중 클라이언트 서버)</p>
 * <ol>
 *   <li>DB 연결 풀과 서비스 객체를 한 번만 만든다.</li>
 *   <li>지정한 포트(기본 9000)에서 클라이언트 접속을 기다린다.</li>
 *   <li>접속이 들어올 때마다 {@link ClientHandler} 스레드를 새로 만들어 그 클라이언트를 전담시킨다.</li>
 * </ol>
 * 서비스 객체는 모든 스레드가 공유하므로, 동시에 같은 리워드를 신청하는 경우의 정합성은
 * 서비스 계층의 트랜잭션과 행 잠금(SELECT ... FOR UPDATE)으로 보장한다.
 *
 * <p>실행: {@code java crowdfunding.network.ServerMain [포트]}</p>
 */
public class ServerMain {
    /**
     * 서버 실행.
     *
     * @param args [0] 포트 (기본 9000)
     */
    public static void main(String[] args) {
        // 실행 인자로 포트를 지정하지 않으면 9000번을 사용한다.
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 9000;

        // try-with-resources: 서버가 종료되면 DB 연결 풀과 서버 소켓을 자동으로 닫는다.
        try (Database database = new Database();
             ServerSocket server = new ServerSocket(port)) {
            CrowdfundingService service = new CrowdfundingService(database);
            System.out.println("서버 실행 중: " + port);

            while (true) {
                // accept()는 클라이언트가 접속할 때까지 대기(블로킹)한다.
                Socket socket = server.accept();
                System.out.println("클라이언트 접속: " + socket.getRemoteSocketAddress());
                // 클라이언트 한 명당 스레드 하나를 배정해 여러 클라이언트를 동시에 처리한다.
                Thread thread = new Thread(new ClientHandler(socket, service));
                thread.start();
            }
        } catch (IOException e) {
            // 포트가 이미 사용 중이거나 DB 설정 파일을 읽지 못한 경우 등
            System.out.println("서버를 실행하지 못했습니다: " + e.getMessage());
        }
    }
}
