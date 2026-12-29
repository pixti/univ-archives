import java.io.*;
import java.net.*;

/**
 * [10-3 패킷 직렬화] 서버의 요청 패킷을 받으면 ID · PWD 를 바이트 패킷으로 보내는 로그인 클라이언트
 * 해설 · 실행 결과 → README.md  (Message.java, Packet.java 와 함께 컴파일)
 */
public class LoginPacketClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        DataInputStream dis;
        DataOutputStream dos;
        BufferedReader keyInput;
        String host = "localhost";
        int port = 5000;
        boolean login_try = true;
        byte[] header = null;
        byte[] body = null;
        byte[] packet = null;
        Message txMsg = null;
        Message rxMsg = null;

        try {
            cliSocket = new Socket(host, port);
            System.out.println("Connection successful");

            dis = new DataInputStream(cliSocket.getInputStream());
            dos = new DataOutputStream(cliSocket.getOutputStream());

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (login_try) {
                rxMsg = new Message();

                // 1차 수신: 고정 길이 헤더 (9바이트)
                header = new byte[Packet.LEN_HEADER];
                dis.readFully(header);
                Message.makeMessageHeader(rxMsg, header);

                // 2차 수신: 헤더의 Body Length 만큼 바디
                body = new byte[rxMsg.getBodyLength()];
                dis.readFully(body);
                Message.makeMessageBody(rxMsg, body);

                Message.printMessage(rxMsg);

                byte type = rxMsg.getType();

                switch (type) {
                    case Packet.REQUEST:
                        System.out.println("Login Request Received");
                        System.out.println();
                        System.out.print("ID: ");
                        String id = keyInput.readLine();
                        System.out.print("Password: ");
                        String pwd = keyInput.readLine();
                        System.out.println();

                        int seqNo = rxMsg.getSeqNo();
                        seqNo++;                    // 받은 순서 번호 + 1

                        // 로그인 정보 응답 메시지 → 패킷 → 전송
                        txMsg = Message.makeMessage(Packet.RESPONSE, Packet.NOT_USED, seqNo, id, pwd);
                        packet = Packet.makePacket(txMsg);
                        dos.write(packet);
                        dos.flush();
                        break;

                    case Packet.RESULT:
                        System.out.println("Login Result Received");
                        System.out.println();
                        byte code = rxMsg.getCode();

                        if (code == Packet.SUCCESS) {
                            System.out.println(">> Login success");
                        } else if (code == Packet.FAIL_ID) {
                            System.out.println(">> Login Failure: Wrong ID");
                        } else if (code == Packet.FAIL_PWD) {
                            System.out.println(">> Login Failure: Wrong password");
                        }
                        login_try = false;
                        break;
                }
            }
            cliSocket.close();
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
