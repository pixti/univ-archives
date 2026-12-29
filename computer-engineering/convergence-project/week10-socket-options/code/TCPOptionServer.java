import java.io.*;
import java.net.*;

/**
 * [10-4 소켓 옵션] bind() 전에 SO_TIMEOUT · SO_REUSEADDR 를 설정하고, 1000바이트를 받아 그대로 돌려주는 서버
 * 해설 · 실행 결과 → README.md
 */
public class TCPOptionServer {
    public static void main(String args[]) {
        try {
            // bind() 사용하는 경우
            ServerSocket serverSocket = new ServerSocket();   // 아직 bind 하지 않은 서버 소켓
            serverSocket.setSoTimeout(10000);                 // accept() 를 10초까지만 기다린다
            System.out.println("SO_REUSEADDR is enabled: " + serverSocket.getReuseAddress());
            serverSocket.setReuseAddress(true);               // bind() 전에 설정
            System.out.println("SO_REUSEADDR is enabled: " + serverSocket.getReuseAddress());
            InetAddress address = InetAddress.getLocalHost();
            SocketAddress addr = new InetSocketAddress(address, 8800);
            serverSocket.bind(addr);
            System.out.println("Listening on " + serverSocket.getLocalSocketAddress());   // 💡 확인용

            // bind() 사용하지 않는 경우
            // ServerSocket serverSocket = new ServerSocket(8800);   // 생성과 동시에 bind 된다
            // serverSocket.setSoTimeout(10000);
            // serverSocket.setReuseAddress(true);                   // ⚠ 이미 bind 된 뒤라 효과가 보장되지 않는다

            // accept a new client
            Socket clientSocket = serverSocket.accept();

            // read data from client (1000바이트를 다 받을 때까지 read() 반복)
            byte[] dataReceived = new byte[1000];
            int read = 0;
            do {
                int n = clientSocket.getInputStream().read(dataReceived, read, dataReceived.length - read);
                if (n < 0) break;                   // 강의 코드에는 없음: 상대가 먼저 끊으면(-1) 무한 반복
                read += n;
            } while (read < dataReceived.length);
            System.out.println("Received " + read + " bytes");   // 💡 확인용

            // write data back to client
            clientSocket.getOutputStream().write(dataReceived, 0, read);

            clientSocket.close();
            serverSocket.close();
        } catch (IOException e) {
            System.out.println(e);
        }
    }
}
