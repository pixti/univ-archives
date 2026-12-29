import java.io.*;
import java.net.*;

/**
 * [10-2 TCP 소켓 종료] quit 을 받으면 "Good bye" 를 보내고 close() 하는 에코 서버
 * 해설 · 실행 결과 → README.md
 */
public class EchoServerClose_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf;

        try {
            listenSocket = new ServerSocket(5000);
            System.out.println("Waiting for connection...");

            while (true) {                          // 클라이언트를 하나씩 계속 받는다 (Ctrl+C 로 종료)
                commSocket = listenSocket.accept();

                InputStream is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                OutputStream os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {   // null(EOF) = 상대가 출력 스트림을 닫음
                    System.out.println("RX: " + readBuf);
                    if (readBuf.equals("quit")) break;
                    bw.write(readBuf + "\r\n");               // 받은 문자열을 그대로 돌려준다
                    bw.flush();
                }

                bw.write("Good bye\r\n");           // 더 보낼 데이터
                bw.flush();

                commSocket.close();
            }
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
