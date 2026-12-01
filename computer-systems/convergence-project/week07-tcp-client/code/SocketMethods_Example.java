import java.io.*;
import java.net.*;

/**
 * [7-2 Socket 메소드와 스트림 입출력] 연결된 소켓의 원격(서버) · 지역(클라이언트) 주소와 포트 확인
 * 해설 · 실행 결과 → README.md
 */
public class SocketMethods_Example {
    public static void main(String args[]) {
        try {
            Socket cliSocket = new Socket("www.naver.com", 80);
            System.out.println("Server Connected");
            // 원격 IP 주소 · 원격 포트 번호 (연결한 서버)
            System.out.println("Server: " + cliSocket.getInetAddress() + ", " + cliSocket.getPort());
            // 지역 IP 주소 · 지역 포트 번호 (운영체제가 정해 준 클라이언트 쪽 값)
            System.out.println("Client: " + cliSocket.getLocalAddress() + ", " + cliSocket.getLocalPort());
            cliSocket.close();
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (SocketException e) {
            System.err.println("Server not connected");
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}
