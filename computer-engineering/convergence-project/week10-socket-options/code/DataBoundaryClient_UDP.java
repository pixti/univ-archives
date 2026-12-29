import java.io.*;
import java.net.*;

/**
 * [10-1 UDP 데이터 경계] 입력한 문자열 하나를 데이터그램 하나로 보내는 클라이언트
 * 해설 · 실행 결과 → README.md
 */
public class DataBoundaryClient_UDP {
    public static void main(String args[]) {
        String host = "localhost";
        int port = 5000;
        DatagramSocket dsocket = null;
        BufferedReader br;
        String buf_tx = null;
        int count = 0;

        try {
            dsocket = new DatagramSocket();
            br = new BufferedReader(new InputStreamReader(System.in));
            InetAddress ia = InetAddress.getByName(host);

            while (true) {
                count++;
                System.out.print("Enter Message(#" + count + "): ");
                buf_tx = br.readLine();
                if (buf_tx == null || buf_tx.equals("quit")) break;

                byte[] buf = buf_tx.getBytes();
                DatagramPacket dp_tx = new DatagramPacket(buf, buf.length, ia, port);
                dsocket.send(dp_tx);                // send() 한 번 = 데이터그램 하나
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (dsocket != null) dsocket.close();
        }
    }
}
