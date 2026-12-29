import java.io.*;
import java.net.*;

/**
 * [9-1 TCP 서버] 포트 번호만 주고 ServerSocket(대기 소켓)을 만든다 (socket() + bind() + listen())
 * 해설 · 실행 결과 → README.md
 */
public class MakeServerSocket_Example {
    public static void main(String args[]) {
        try {
            ServerSocket listenSocket = new ServerSocket(80);
            System.out.println("ServerSocket Object Created");
            listenSocket.close();
        } catch (IOException e) {               // 이미 쓰는 포트이면 BindException
            System.err.println(e);
        }
    }
}
