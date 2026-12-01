import java.io.*;
import java.net.*;

/**
 * [12-3 멀티쓰레드 서버] 멀티 쓰레드 에코 서버 : 메인 쓰레드는 accept(), 클라이언트마다 ClientHandler 쓰레드 1개
 * 해설 · 실행 결과 → README.md
 */
public class EchoServer_MultiThread {

    public static final int PORT = 5000;

    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        int cnt = 0;

        try {
            listenSocket = new ServerSocket(PORT);
            System.out.println("Waiting for connection...");

            while (true) {
                commSocket = listenSocket.accept();   // 대기 소켓 : 메인 쓰레드
                cnt++;

                System.out.println("Connection received from " + commSocket.getInetAddress().getHostName() + " : " + commSocket.getPort());

                ClientHandler cliHandler = new ClientHandler(commSocket, cnt);   // 통신 소켓 : 클라이언트마다 쓰레드
                cliHandler.start();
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

    static class ClientHandler extends Thread {
        private Socket commSocket;
        private int cliID;

        ClientHandler(Socket commSocket, int cliID) {
            this.commSocket = commSocket;
            this.cliID = cliID;
        }

        @Override
        public void run() {
            InputStream is;
            OutputStream os;
            BufferedReader br;
            BufferedWriter bw;
            String readBuf;

            try {
                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {
                    System.out.println("Client #" + cliID + ": " + readBuf);
                    if (readBuf.equals("quit")) break;
                    bw.write(readBuf + "\r\n");
                    bw.flush();
                }

                System.out.println("Client #" + cliID + ": " + "Socket closing");
                commSocket.close();
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }
}
