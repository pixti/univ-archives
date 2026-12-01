import java.io.*;
import java.net.*;

/**
 * [10-3 자바 직렬화] 서버의 요청을 받으면 ID · PWD 를 LoginMessage 객체로 보내는 로그인 클라이언트
 * 해설 · 실행 결과 → README.md  (LoginMessage.java 와 함께 컴파일)
 */
public class LoginClient_TCP {
    public static void main(String args[]) {
        Socket cliSocket = null;
        ObjectInputStream ois;
        ObjectOutputStream oos;
        BufferedReader keyInput;
        LoginMessage loginData;
        String host = "localhost";
        int port = 5000;
        boolean login_try = true;

        try {
            cliSocket = new Socket(host, port);
            System.out.println("Connection successful");

            // ⚠ ObjectOutputStream 을 먼저 만든다
            OutputStream os = cliSocket.getOutputStream();
            oos = new ObjectOutputStream(os);
            InputStream is = cliSocket.getInputStream();
            ois = new ObjectInputStream(is);

            keyInput = new BufferedReader(new InputStreamReader(System.in));

            while (login_try) {
                loginData = (LoginMessage) ois.readObject();   // 서버가 보낸 메시지 수신 (역직렬화)

                int type = loginData.getType();

                switch (type) {
                    case LoginMessage.REQUEST:
                        System.out.println("Login Request Received");
                        System.out.print("ID: ");
                        String id = keyInput.readLine();
                        System.out.print("Password: ");
                        String pwd = keyInput.readLine();

                        loginData = new LoginMessage();
                        loginData.setType(LoginMessage.RESPONSE);
                        loginData.setId(id);
                        loginData.setPwd(pwd);

                        oos.writeObject(loginData);   // 직렬화하여 전송
                        break;

                    case LoginMessage.RESULT:
                        System.out.println("Login Result Received");
                        int code = loginData.getCode();

                        if (code == LoginMessage.SUCCESS) {
                            System.out.println("Login success");
                        } else if (code == LoginMessage.FAIL_ID) {
                            System.out.println("Login Failure: Wrong ID");
                        } else if (code == LoginMessage.FAIL_PWD) {
                            System.out.println("Login Failure: Wrong password");
                        }
                        login_try = false;
                        break;
                }
            }
            cliSocket.close();
        } catch (UnknownHostException e) {
            System.err.println("Server not found");
        } catch (IOException e) {
            System.err.println(e);
        } catch (ClassNotFoundException e) {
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
