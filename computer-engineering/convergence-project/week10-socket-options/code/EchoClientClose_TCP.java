import java.io.*;
import java.net.*;

/**
 * [10-2 TCP 소켓 종료] quit 을 입력하면 바로 close() 하는 클라이언트 (강제적인 종료)
 * 해설 · 실행 결과 → README.md
 */
public class EchoClientClose_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        String host = "localhost";

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            InputStream is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            OutputStream os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();

                if (writeBuf == null || writeBuf.equals("quit")) break;   // ⚠ quit 은 서버에 보내지 않는다

                bw.write(writeBuf + "\r\n");
                bw.flush();

                if ((readBuf = br.readLine()) != null) {
                    System.out.println("RX Message: " + readBuf);
                }
            }

            System.out.println("Socket closing");
            cliSocket.close();                      // 입력 · 출력 스트림 모두 종료 → "Good bye" 를 읽을 수 없다
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
