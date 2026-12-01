import java.io.*;
import java.net.*;

/**
 * [10-4 소켓 옵션] connect() 전에 SO_REUSEADDR · TCP_NODELAY 를 설정하고 서버와 한 줄씩 주고받는 클라이언트
 * 해설 · 실행 결과 → README.md
 */
public class TCPOptionClient {
    public static void main(String args[]) {
        Socket theSocket = null;
        BufferedReader reader, userInput;
        BufferedWriter writer;
        String theLine;
        // 강의 코드는 www.kumoh.ac.kr:80 고정. 💡 인자로 다른 서버를 줄 수 있게 하였다 (예: localhost 5000)
        String host = args.length > 0 ? args[0] : "www.kumoh.ac.kr";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 80;

        try {
            theSocket = new Socket();               // 아직 연결하지 않은 소켓
            theSocket.setReuseAddress(true);        // connect() 전에 설정
            theSocket.setTcpNoDelay(true);          // Nagle 알고리즘 끄기
            SocketAddress addr = new InetSocketAddress(host, port);
            theSocket.connect(addr);

            // 💡 확인용 : 현재 옵션 값 출력
            System.out.println("TCP_NODELAY  : " + theSocket.getTcpNoDelay());
            System.out.println("SO_REUSEADDR : " + theSocket.getReuseAddress());
            System.out.println("SO_TIMEOUT   : " + theSocket.getSoTimeout());
            System.out.println("SO_LINGER    : " + theSocket.getSoLinger());
            System.out.println("SO_KEEPALIVE : " + theSocket.getKeepAlive());
            System.out.println("SO_SNDBUF    : " + theSocket.getSendBufferSize());
            System.out.println("SO_RCVBUF    : " + theSocket.getReceiveBufferSize());

            reader = new BufferedReader(new InputStreamReader(theSocket.getInputStream()));
            userInput = new BufferedReader(new InputStreamReader(System.in));
            writer = new BufferedWriter(new OutputStreamWriter(theSocket.getOutputStream()));
            System.out.println("전송할 문장을 입력하십시오.");
            while (true) {
                theLine = userInput.readLine();     // 데이터를 입력한다.
                if (theLine == null || theLine.equals("quit")) break;   // 프로그램 종료
                writer.write(theLine + "\r\n");
                writer.flush();                     // 서버에 데이터 전송
                System.out.println(reader.readLine());   // 되돌려 받고, 화면에 출력한다.
            }
        } catch (UnknownHostException e) {
            System.err.println(host + " 호스트를 찾을 수 없습니다.");   // 강의 코드는 args[0] (⚠ 인자가 없으면 예외)
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                theSocket.close();                  // 소켓을 닫는다.
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
