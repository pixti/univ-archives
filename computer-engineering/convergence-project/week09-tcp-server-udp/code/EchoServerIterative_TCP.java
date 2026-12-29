import java.io.*;
import java.net.*;

/**
 * [9-1 TCP 서버] 반복(iterative) 에코 서버: 클라이언트를 한 번에 하나씩 차례로 서비스한다
 * 해설 · 실행 결과 → README.md
 */
public class EchoServerIterative_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf;
        int cnt = 0;

        try {
            listenSocket = new ServerSocket(5000);             // 대기 소켓
            System.out.println("Waiting for connection...");

            while (true) {                                     // 클라이언트 하나가 끝나면 다음 클라이언트
                cnt++;
                commSocket = listenSocket.accept();            // 통신 소켓
                System.err.println();
                System.err.println("Client #" + cnt + ": Connection successful");
                System.out.println("Client #" + cnt + ": " + commSocket.getInetAddress() + ", " + commSocket.getPort());

                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {
                    System.out.println("RX: " + readBuf);
                    if (readBuf.equals("quit")) break;
                    bw.write(readBuf + "\r\n");
                    bw.flush();
                }
                commSocket.close();                            // 이 클라이언트와의 연결만 끊는다
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (listenSocket != null) {
                try {
                    listenSocket.close();                      // 서버를 끝낼 때 대기 소켓을 닫는다
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }
    }
}
