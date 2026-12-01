import java.io.*;
import java.net.*;

/**
 * [9-2 UDP] UDP 에코 클라이언트 (unconnected): 보낼 때마다 데이터그램에 서버 IP · 포트를 넣는다
 * 해설 · 실행 결과 → README.md
 */
public class EchoClient_UDP {
    private static final int MAX_LEN = 255;

    public static void main(String args[]) {
        String host = "localhost";
        int port = 5000;
        InetAddress ia = null;
        DatagramSocket dsocket = null;
        DatagramPacket dp_tx = null, dp_rx = null;
        BufferedReader br;
        String buf_tx = null, buf_rx = null;

        try {
            dsocket = new DatagramSocket();                    // 포트를 주지 않는다 → 클라이언트 (운영체제가 임의 포트)
            br = new BufferedReader(new InputStreamReader(System.in));
            ia = InetAddress.getByName(host);

            while (true) {
                System.out.print("Enter Message: ");
                buf_tx = br.readLine();
                if (buf_tx.equals("quit")) break;              // TCP와 달리 "quit"을 서버로 보내지 않는다

                byte[] buf = buf_tx.getBytes();                // 문자열 → 바이트 배열 (길이는 바이트 수)
                dp_tx = new DatagramPacket(buf, buf.length, ia, port);   // 송신용: 데이터 + 서버 IP + 서버 포트
                dsocket.send(dp_tx);

                byte[] buffer = new byte[MAX_LEN];
                dp_rx = new DatagramPacket(buffer, buffer.length);       // 수신용: 버퍼만
                dsocket.receive(dp_rx);

                byte[] data = dp_rx.getData();
                buf_rx = new String(data, 0, dp_rx.getLength());

                System.out.println("[IP: " + dp_rx.getAddress().getHostAddress() + ", Port: " + dp_rx.getPort() + "] " + buf_rx);
                System.out.println();
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (dsocket != null) dsocket.close();
        }
    }
}
