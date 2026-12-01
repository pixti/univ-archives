import java.io.*;
import java.net.*;

/**
 * [12-3 멀티쓰레드 서버] 1:1 채팅 서버 : 수신 쓰레드(ReadData)와 송신 쓰레드(SendData)를 따로 둔다
 * 해설 · 실행 결과 → README.md
 */
public class ChatServerSimple_MultiThread {

    public static final int PORT = 5000;

    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;

        try {
            listenSocket = new ServerSocket(PORT);
            System.out.println("Waiting for connection...");

            commSocket = listenSocket.accept();      // 클라이언트 1개만 받는다
            System.err.println();
            System.err.println("Connection successful");

            ReadData rd = new ReadData(commSocket);  // 수신 담당 쓰레드
            rd.start();

            SendData sd = new SendData(commSocket);  // 송신 담당 쓰레드
            sd.start();
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (listenSocket != null) {              // 대기 소켓만 닫는다 (통신 소켓은 두 쓰레드가 계속 사용)
                try {
                    listenSocket.close();
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        }
    }

    static class ReadData extends Thread {
        private Socket commSocket;

        ReadData(Socket commSocket) {
            this.commSocket = commSocket;
        }

        @Override
        public void run() {
            InputStream is;
            BufferedReader br;
            String readBuf;

            try {
                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                while ((readBuf = br.readLine()) != null) {
                    System.out.println("Client: " + readBuf);
                    System.out.println();
                }
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }

    static class SendData extends Thread {
        private Socket commSocket;

        SendData(Socket commSocket) {
            this.commSocket = commSocket;
        }

        @Override
        public void run() {
            OutputStream os;
            BufferedReader keyInput;
            BufferedWriter bw;
            String writeBuf;

            try {
                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                keyInput = new BufferedReader(new InputStreamReader(System.in));

                while (true) {
                    writeBuf = keyInput.readLine();
                    bw.write(writeBuf + "\r\n");
                    bw.flush();

                    if (writeBuf.equals("quit")) break;
                }
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }
}
