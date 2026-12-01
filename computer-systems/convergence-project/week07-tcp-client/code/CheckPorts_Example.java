import java.io.*;
import java.net.*;

/**
 * [7-1 Socket 생성과 연결] 서버의 포트에 차례로 연결해 보며 열린 포트를 찾는다
 * 해설 · 실행 결과 → README.md
 */
public class CheckPorts_Example {
    public static void main(String args[]) {
        for (int i = 80; i < 82; i++) {          // 80, 81 두 개만 검사한다
            try {
                System.out.print("Checking Port number " + i + " ==> ");
                Socket cliSocket = new Socket("www.naver.com", i);
                System.out.println("in use");
                cliSocket.close();
            } catch (UnknownHostException e) {
                System.err.println("Server not found");
            } catch (SocketException e) {       // 연결 거부 · 시간 초과 → 그 포트로는 서비스하지 않음
                System.err.println("not connected");
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }
}
