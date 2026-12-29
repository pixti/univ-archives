import java.io.*;
import java.net.*;

/**
 * [7-1 Socket 생성과 연결] 서버 이름과 포트로 Socket을 만들면 바로 TCP 연결까지 된다
 * 해설 · 실행 결과 → README.md
 */
public class MakeSocket_Example {
    public static void main(String args[]) {
        try {
            Socket cliSocket = new Socket("www.naver.com", 80);   // socket() + connect()
            System.out.println("Server Connected");
            cliSocket.close();
        } catch (UnknownHostException e) {      // DNS로 이름을 찾지 못함
            System.err.println("Server not found");
        } catch (SocketException e) {           // 연결 거부 · 시간 초과 등 (ConnectException 포함)
            System.err.println("Server not connected");
        } catch (IOException e) {
            System.err.println(e);
        }
    }
}
