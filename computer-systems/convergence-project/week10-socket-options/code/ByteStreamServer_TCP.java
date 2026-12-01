import java.io.*;
import java.net.*;

/**
 * [10-1 TCP 데이터 경계] readLine()으로 개행 문자까지를 한 번에 읽어 출력하는 서버
 * 해설 · 실행 결과 → README.md
 */
public class ByteStreamServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        BufferedReader br;
        String readBuf;

        try {
            listenSocket = new ServerSocket(5000);
            commSocket = listenSocket.accept();

            InputStream is = commSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            while ((readBuf = br.readLine()) != null) {   // "\r\n" 이 나올 때까지 한 줄을 읽는다
                System.out.println(readBuf);
                if (readBuf.equals("quit")) break;        // 💡 "quitquit" 이 오므로 실제로는 맞지 않는다 (README)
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
