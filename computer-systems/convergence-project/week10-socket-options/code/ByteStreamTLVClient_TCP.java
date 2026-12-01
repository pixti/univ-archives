import java.io.*;
import java.net.*;

/**
 * [10-1 TCP 데이터 경계] TLV(Type, Length, Value) 형식으로 문자열을 보내는 클라이언트
 * 해설 · 실행 결과 → README.md
 */
public class ByteStreamTLVClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        BufferedReader keyInput;
        DataOutputStream dos;
        String writeBuf = null;
        String host = "localhost";
        char type = '\0';
        byte[] data = null;

        try {
            cliSocket = new Socket(host, 5000);
            System.out.println("Connection successful");

            OutputStream os = cliSocket.getOutputStream();
            dos = new DataOutputStream(os);

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Input Message: ");
                writeBuf = keyInput.readLine();
                if (writeBuf == null) break;        // 💡 입력이 끝나면(EOF) 종료

                type = 'S';                         // S: 문자열(String)
                data = writeBuf.getBytes();

                dos.writeChar(type);                // Type   (⚠ writeChar 는 2바이트)
                dos.writeInt(data.length);          // Length (4바이트)
                dos.write(data);                    // Value  (Length 바이트)
                dos.flush();

                if (writeBuf.equals("quit")) break;
            }
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } finally {
            try {
                if (cliSocket != null) cliSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }
}
