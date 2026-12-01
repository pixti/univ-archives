import java.io.*;
import java.net.*;

/**
 * [9-1 TCP 서버] 계산기 클라이언트: 수식(예: 3 + 5)을 입력받아 서버로 보내고 계산 결과를 출력한다
 * 해설 · 실행 결과 → README.md
 */
public class CalculatorClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        String host = "localhost";

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Enter the equation: ");
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");
                bw.flush();

                if (writeBuf.equals("quit")) break;

                readBuf = br.readLine();
                System.out.println("Answer: " + readBuf);
                System.out.println();
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();      // 💡 연결에 실패하면 cliSocket이 null이다
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
