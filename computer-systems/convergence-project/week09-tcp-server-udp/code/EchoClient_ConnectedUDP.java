import java.io.*;
import java.net.*;

/**
 * [9-2 UDP] Connected UDP 에코 클라이언트: connect()로 소켓에 서버 IP · 포트를 저장해 두고 데이터만 보낸다
 * 해설 · 실행 결과 → README.md
 */
public class EchoClient_ConnectedUDP {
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
            dsocket = new DatagramSocket();                    // unconnected 소켓
            br = new BufferedReader(new InputStreamReader(System.in));

            System.out.print("Before connect() ==> ");
            System.out.println("Socket Remote: " + dsocket.getInetAddress() + ", " + dsocket.getPort());
            System.out.println();

            ia = InetAddress.getByName(host);
            dsocket.connect(ia, port);                         // connected 소켓 (TCP 연결 과정은 없다)

            System.out.print("After connect() ==> ");
            System.out.println("Socket Remote: " + dsocket.getInetAddress() + ", " + dsocket.getPort());
            System.out.println();

            while (true) {
                System.out.print("Enter Message: ");
                buf_tx = br.readLine();
                if (buf_tx.equals("quit")) break;

                byte[] buf = buf_tx.getBytes();
                dp_tx = new DatagramPacket(buf, buf.length);   // 목적지를 넣지 않는다 (소켓에 저장되어 있음)
                dsocket.send(dp_tx);

                byte[] buffer = new byte[MAX_LEN];
                dp_rx = new DatagramPacket(buffer, buffer.length);
                dsocket.receive(dp_rx);

                byte[] data = dp_rx.getData();
                buf_rx = new String(data, 0, dp_rx.getLength());

                System.out.println("[IP: " + dp_rx.getAddress().getHostAddress() + ", Port: " + dp_rx.getPort() + "] " + buf_rx);
                System.out.println();
            }
            dsocket.disconnect();                              // 소켓에 저장한 원격 IP · 포트를 지운다

            System.out.println();
            System.out.print("After disconnect() ==> ");
            System.out.println("Socket Remote: " + dsocket.getInetAddress() + ", " + dsocket.getPort());
            System.out.println();
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (dsocket != null) dsocket.close();
        }
    }
}
