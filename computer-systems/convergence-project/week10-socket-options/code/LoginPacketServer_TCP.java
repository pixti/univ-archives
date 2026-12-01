import java.io.*;
import java.net.*;

/**
 * [10-3 패킷 직렬화] 직접 정의한 바이트 패킷(헤더 9바이트 + 바디)으로 로그인을 처리하는 서버
 * 해설 · 실행 결과 → README.md  (Message.java, Packet.java 와 함께 컴파일)
 */
public class LoginPacketServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        DataInputStream dis;
        DataOutputStream dos;
        int port = 5000;
        byte[] header = null;
        byte[] body = null;
        byte[] packet = null;
        Message txMsg = null;
        Message rxMsg = null;
        int seqNo = 0;

        try {
            listenSocket = new ServerSocket(port);
            System.out.println("Server socket created.");

            while (true) {                          // 클라이언트를 하나씩 계속 받는다 (Ctrl+C 로 종료)
                commSocket = listenSocket.accept();
                System.out.println("Client connected.");

                dis = new DataInputStream(commSocket.getInputStream());
                dos = new DataOutputStream(commSocket.getOutputStream());

                seqNo = 1;                          // 서버가 처음 보내는 패킷의 순서 번호는 1

                // 로그인 정보 요청 메시지 → 패킷 → 전송
                txMsg = Message.makeMessage(Packet.REQUEST, Packet.NOT_USED, seqNo, null, null);
                packet = Packet.makePacket(txMsg);
                dos.write(packet);
                dos.flush();

                // 1차 수신: 고정 길이 헤더 (9바이트)
                rxMsg = new Message();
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
                    case Packet.RESPONSE:
                        System.out.println("Login Response Received");
                        String id = rxMsg.getId();
                        String pwd = rxMsg.getPwd();

                        seqNo = rxMsg.getSeqNo();
                        seqNo++;
                        if (id.equals("software")) {          // 예제용 계정 (software / 1234)
                            if (pwd.equals("1234")) {
                                txMsg = Message.makeMessage(Packet.RESULT, Packet.SUCCESS, seqNo, null, null);
                                System.out.println("Login Success");
                            } else {
                                txMsg = Message.makeMessage(Packet.RESULT, Packet.FAIL_PWD, seqNo, null, null);
                                System.out.println("Wrong Password");
                            }
                        } else {
                            txMsg = Message.makeMessage(Packet.RESULT, Packet.FAIL_ID, seqNo, null, null);
                            System.out.println("Wrong ID");
                        }

                        // 로그인 결과 패킷 전송
                        packet = Packet.makePacket(txMsg);
                        dos.write(packet);
                        dos.flush();
                        break;
                }
                System.out.println();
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
