import java.io.*;
import java.net.*;

/**
 * [12-3 멀티쓰레드 서버] 다중 채팅 클라이언트 : 첫 줄로 닉네임을 보내고, 이후 입력을 서버로 전송
 * 해설 · 실행 결과 → README.md
 */
public class ChatClient_MultiThread_Sync {

    public static final String HOST = "localhost";
    public static final int PORT = 5000;

    public static void main(String args[]) {
        Socket cliSocket = null;

        try {
            cliSocket = new Socket(HOST, PORT);
            System.out.println("Connection successful");

            ReadData rd = new ReadData(cliSocket);
            rd.start();

            SendData sd = new SendData(cliSocket);
            sd.start();
        } catch (IOException e) {
            System.err.println(e);
        }
    }

    static class ReadData extends Thread {
        private Socket cliSocket;

        ReadData(Socket cliSocket) {
            this.cliSocket = cliSocket;
        }

        @Override
        public void run() {
            InputStream is;
            BufferedReader br;
            String readBuf;

            try {
                is = cliSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                while ((readBuf = br.readLine()) != null) {
                    System.out.println(readBuf);   // 서버가 "닉네임: 메시지" 형태로 만들어 보내 준다
                    System.out.println();
                }
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }

    static class SendData extends Thread {
        private Socket cliSocket;

        SendData(Socket cliSocket) {
            this.cliSocket = cliSocket;
        }

        @Override
        public void run() {
            OutputStream os;
            BufferedReader keyInput;
            BufferedWriter bw;
            String writeBuf;

            try {
                os = cliSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                keyInput = new BufferedReader(new InputStreamReader(System.in));

                System.out.print("Enter your nickname: ");   // 첫 번째로 보내는 줄 = 닉네임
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
