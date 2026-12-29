import java.io.*;
import java.net.*;

/**
 * [10-1 TCP 데이터 경계] 고정 길이 헤더(Type, Length)를 먼저 읽고 Length 만큼 Value 를 읽는 서버
 * 해설 · 실행 결과 → README.md
 */
public class ByteStreamTLVServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        DataInputStream dis;
        String readBuf;
        char type = '\0';
        int length = 0;
        byte[] data = null;

        try {
            listenSocket = new ServerSocket(5000);
            System.out.println("Server socket created.");

            commSocket = listenSocket.accept();
            System.out.println("Client connected.");

            InputStream is = commSocket.getInputStream();
            dis = new DataInputStream(is);

            while (true) {
                // 1차 수신: 고정 길이 헤더
                type = dis.readChar();
                length = dis.readInt();
                System.out.println("Type: " + type + ", Length: " + length);

                // 2차 수신: Length 만큼 데이터
                data = new byte[length];            // 강의 코드는 length > 0 일 때만 만든다 (README)
                dis.readFully(data, 0, length);     // = dis.readFully(data);

                readBuf = new String(data);
                System.out.println(readBuf);
                System.out.println();
                if (readBuf.equals("quit")) break;
            }
            commSocket.close();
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
