import java.io.*;
import java.net.*;

/**
 * [10-1 TCP 데이터 경계] 입력한 문자열을 write() 세 번(문자열, 문자열, 개행)으로 나누어 보내는 클라이언트
 * 해설 · 실행 결과 → README.md
 */
public class ByteStreamClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        BufferedReader keyInput;
        BufferedWriter bw;
        String writeBuf = null;
        String host = "localhost";

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            OutputStream os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();
                if (writeBuf == null) break;        // 💡 입력이 끝나면(EOF) 종료

                bw.write(writeBuf);                 // ① 입력받은 문자열 전송
                bw.write(writeBuf);                 // ② 입력받은 문자열 한 번 더 전송
                bw.write("\r\n");                   // ③ 개행 문자 전송
                bw.flush();

                if (writeBuf.equals("quit")) break;
            }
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
