import java.io.*;
import java.net.*;

/**
 * [9-1 TCP 서버] 채팅 클라이언트: 먼저 한 줄 보내고, 서버의 답을 받는 것을 반복한다 (어느 쪽이든 "quit"이면 종료)
 * 해설 · 실행 결과 → README.md
 */
public class ChattingClient_TCP {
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
                System.out.print("Client: ");                  // 1. 클라이언트가 먼저 말하고
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");
                bw.flush();

                if (writeBuf.equals("quit")) break;

                readBuf = br.readLine();                       // 2. 서버의 답을 기다린다
                System.out.println("Server: " + readBuf);
                if (readBuf.equals("quit")) break;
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
