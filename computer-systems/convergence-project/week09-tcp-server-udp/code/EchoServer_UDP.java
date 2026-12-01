import java.io.*;
import java.net.*;

/**
 * [9-2 UDP] UDP 에코 서버: 포트 5000에서 데이터그램을 받아, 보낸 쪽 IP · 포트로 그대로 되돌려 준다
 * 해설 · 실행 결과 → README.md
 */
public class EchoServer_UDP {
    private static final int MAX_LEN = 255;

    public static void main(String args[]) {
        DatagramSocket dsocket = null;
        DatagramPacket dp_tx = null, dp_rx = null;
        int port = 5000;

        try {
            dsocket = new DatagramSocket(port);                // 포트만 준다 → 서버 (socket() + bind())
            System.out.println("Server socket created.");
            System.out.println("Waiting for incoming data...");
            System.out.println("Local: " + dsocket.getLocalAddress().getHostAddress() + ", " + dsocket.getLocalPort());
            System.out.println("Remote: " + dsocket.getInetAddress() + ", " + dsocket.getPort());   // 원격 정보 없음

            byte[] buffer = new byte[MAX_LEN];
            dp_rx = new DatagramPacket(buffer, buffer.length);  // 수신용: 버퍼와 길이만

            while (true) {                                     // 소켓 하나로 모든 클라이언트를 처리
                dsocket.receive(dp_rx);                        // 데이터그램이 올 때까지 기다림
                byte[] data = dp_rx.getData();
                String msg = new String(data, 0, dp_rx.getLength());   // 받은 길이만큼만 문자열로
                System.out.println("[IP: " + dp_rx.getAddress().getHostAddress() + ", Port: " + dp_rx.getPort() + "] " + msg);

                // 송신용: 데이터 + 상대 IP + 상대 포트 (받은 패킷에 들어 있던 송신자 정보)
                dp_tx = new DatagramPacket(msg.getBytes(), msg.getBytes().length, dp_rx.getAddress(), dp_rx.getPort());
                dsocket.send(dp_tx);
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (dsocket != null) dsocket.close();
        }
    }
}
