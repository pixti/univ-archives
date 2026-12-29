import java.io.*;
import java.net.*;

/**
 * [9-1 TCP 서버] 에코 · 반복 서버를 시험하는 클라이언트 (7주차와 같은 코드). 입력한 문장을 보내고 되돌아온 문장을 출력한다
 * 해설 · 실행 결과 → README.md
 */
public class EchoClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br, keyInput;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        String host = "localhost";

        try {
            // 1. 소켓 객체 생성 (서버 IP · 포트 → socket() + connect())
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            // 2. 입 · 출력 스트림 개설 (바이트 스트림 → 문자 스트림 → 버퍼 스트림)
            is = cliSocket.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            os = cliSocket.getOutputStream();
            bw = new BufferedWriter(new OutputStreamWriter(os));

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            // 3. 데이터 송 · 수신 (보내고 → 받고를 차례로 반복)
            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();
                bw.write(writeBuf + "\r\n");    // readLine()은 줄바꿈을 빼고 돌려주므로 다시 붙인다
                bw.flush();                     // 버퍼에 남은 데이터를 지금 소켓 송신 버퍼로

                if (writeBuf.equals("quit")) break;

                readBuf = br.readLine();
                System.out.println("RX Message: " + readBuf);
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            // 4. 소켓 종료
            try {
                if (cliSocket != null) cliSocket.close();   // 💡 연결에 실패하면 cliSocket이 null이다
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
