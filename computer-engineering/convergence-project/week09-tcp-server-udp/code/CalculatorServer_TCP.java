import java.io.*;
import java.net.*;
import java.util.StringTokenizer;

/**
 * [9-1 TCP 서버] 계산기 서버: "숫자 연산자 숫자" 수식을 받아 StringTokenizer로 나누고 계산 결과를 보낸다
 * 해설 · 실행 결과 → README.md
 */
public class CalculatorServer_TCP {
    public static String calculate(String equation) {
        StringTokenizer st = new StringTokenizer(equation);   // 구분자 기본값 = 공백
        if (st.countTokens() != 3) return "error";             // "10+3"처럼 공백이 없으면 토큰 1개

        String ret = "";
        int result = 0;

        try {                                                  // 💡 강의 코드에는 없는 try-catch (README 참고)
            int operand1 = Integer.parseInt(st.nextToken());
            String operation = st.nextToken();
            int operand2 = Integer.parseInt(st.nextToken());

            switch (operation) {
                case "+":
                    result = operand1 + operand2;
                    break;
                case "-":
                    result = operand1 - operand2;
                    break;
                case "*":
                    result = operand1 * operand2;
                    break;
                case "/":
                    result = operand1 / operand2;              // 정수 나눗셈 (10 / 3 → 3)
                    break;
                default:                                       // 💡 강의 코드에는 없음 (없으면 "0"을 보낸다)
                    return "error";
            }
        } catch (NumberFormatException | ArithmeticException e) {   // 숫자가 아님 · 0으로 나누기
            return "error";
        }
        ret = Integer.toString(result);
        return ret;
    }

    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        InputStream is;
        OutputStream os;
        BufferedReader br;
        BufferedWriter bw;
        String readBuf = null, writeBuf = null;
        int cnt = 0;

        try {
            listenSocket = new ServerSocket(5000);
            System.out.println("Waiting for connection...");

            while (true) {                                     // 반복 서버
                cnt++;
                commSocket = listenSocket.accept();
                System.err.println();
                System.err.println("Client #" + cnt + ": Connection successful");
                System.out.println("Client #" + cnt + ": " + commSocket.getInetAddress() + ", " + commSocket.getPort());

                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                while ((readBuf = br.readLine()) != null) {
                    if (readBuf.equals("quit")) break;

                    System.out.println("Equation: " + readBuf);

                    writeBuf = calculate(readBuf);
                    System.out.println("Answer: " + writeBuf);
                    bw.write(writeBuf + "\r\n");
                    bw.flush();
                }
                commSocket.close();
            }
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
