import java.io.*;
import java.net.*;

/**
 * [10-1 UDP 데이터 경계] receive() 한 번에 데이터그램 하나를 받아 출력하는 서버
 * 해설 · 실행 결과 → README.md
 */
public class DataBoundaryServer_UDP {
    private static final int MAX_LEN = 255;

    public static void main(String args[]) {
        DatagramSocket dsocket = null;
        int port = 5000;
        int count = 0;

        try {
            dsocket = new DatagramSocket(port);
            System.out.println("Server socket created.");
            System.out.println("Waiting for incoming data...");

            byte[] buffer = new byte[MAX_LEN];
            DatagramPacket dp_rx = new DatagramPacket(buffer, buffer.length);

            while (true) {                          // 💡 종료 조건이 없다: Ctrl+C 로 끝낸다
                count++;
                dsocket.receive(dp_rx);             // receive() 한 번 = 데이터그램 하나
                byte[] data = dp_rx.getData();
                String msg = new String(data, 0, dp_rx.getLength());
                System.out.println("RX message(#" + count + "): " + msg);
            }
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            if (dsocket != null) dsocket.close();
        }
    }
}
