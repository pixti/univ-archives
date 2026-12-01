import java.io.*;
import java.net.*;

/**
 * [12-3 멀티쓰레드 서버] 에코 클라이언트 : 한 줄 보내고 에코를 받아 출력, quit 이면 종료
 * 해설 · 실행 결과 → README.md
 */
public class EchoClient_TCP {

    public static final String HOST = "localhost";
    public static final int PORT = 5000;

    public static void main(String args[]) {
        Socket cliSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;

        try {
            cliSocket = new Socket(HOST, PORT);
            System.out.println("Connection successful");

            is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");
                bw.flush();

                if (writeBuf.equals("quit")) break;

                readBuf = br.readLine();
                System.out.println("RX Message: " + readBuf);
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();   // 강의 코드 : null 검사 없음
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
