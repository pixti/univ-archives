import java.io.*;
import java.net.*;

/**
 * [9-1 TCP 서버] 채팅 서버: 클라이언트와 한 줄씩 번갈아 주고받는다 (클라이언트 → 서버 → 클라이언트 → …)
 * 해설 · 실행 결과 → README.md
 */
public class ChattingServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        int cnt = 0;

        try {
            listenSocket = new ServerSocket(5000);
            System.out.println("Waiting for connection...");
            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {                                     // 반복 서버
                cnt++;
                commSocket = listenSocket.accept();
                System.err.println();
                System.err.println("Client #" + cnt + ": Connection successful");
                System.out.println("Client #" + cnt + ": " + commSocket.getInetAddress() + ", " + commSocket.getPort());

                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {    // 1. 클라이언트의 말을 받고
                    System.out.println("Client: " + readBuf);
                    if (readBuf.equals("quit")) break;

                    System.out.print("Server: ");              // 2. 서버가 키보드로 답한다
                    writeBuf = keyInput.readLine();
                    bw.write(writeBuf + "\r\n");
                    bw.flush();
                    if (writeBuf.equals("quit")) break;
                }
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
