import java.io.*;
import java.net.*;

/**
 * [7-3 에코 클라이언트] 에코 클라이언트를 시험하기 위한 서버. 받은 문장을 그대로 되돌려 준다 (서버는 9주차에서 배운다)
 * 해설 · 실행 결과 → README.md
 */
public class EchoServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf;

        try {
            // listenSocket = new ServerSocket(5000);          // IP 주소를 주지 않으면 0.0.0.0 (모든 인터페이스)
            InetAddress ir = InetAddress.getByName("127.0.0.1");
            listenSocket = new ServerSocket(5000, 50, ir);     // 포트 5000, 대기 큐 50, 127.0.0.1에서만 받음
            System.out.println("Listen: " + listenSocket.getInetAddress() + ", " + listenSocket.getLocalPort());
            System.out.println("Waiting for connection...");

            commSocket = listenSocket.accept();                // 클라이언트가 접속할 때까지 기다림
            System.out.println("Comm: " + commSocket.getLocalAddress() + ", " + commSocket.getLocalPort());
            System.out.println("Client: " + commSocket.getInetAddress() + ", " + commSocket.getPort());

            is = commSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = commSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            while ((readBuf = br.readLine()) != null) {        // null = 상대가 연결을 끊음
                System.out.println(readBuf);
                if (readBuf.equals("quit")) break;
                bw.write(readBuf + "\r\n");
                bw.flush();
            }
            commSocket.close();
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (listenSocket != null) {
                try {
                    listenSocket.close();
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }
    }
}
