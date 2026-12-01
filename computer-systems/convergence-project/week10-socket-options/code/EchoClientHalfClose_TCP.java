import java.io.*;
import java.net.*;

/**
 * [10-2 TCP 소켓 종료] quit 을 입력하면 shutdownOutput() 으로 출력만 닫고 남은 데이터를 끝까지 받는 클라이언트 (Half-Close)
 * 해설 · 실행 결과 → README.md
 */
public class EchoClientHalfClose_TCP {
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

                if (writeBuf == null || writeBuf.equals("quit")) break;

                bw.write(writeBuf + "\r\n");
                bw.flush();

                if ((readBuf = br.readLine()) != null) {
                    System.out.println("RX Message: " + readBuf);
                }
            }

            cliSocket.shutdownOutput();             // ① 출력 스트림만 종료 (서버에 FIN 전송)

            while ((readBuf = br.readLine()) != null) {   // ② null(EOF)이 나올 때까지 계속 수신
                System.out.println("RX Message: " + readBuf);
            }

            System.out.println("Socket closing");
            cliSocket.close();                      // ③ 소켓 종료 (자원 반환)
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
