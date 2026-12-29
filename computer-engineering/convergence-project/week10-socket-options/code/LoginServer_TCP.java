import java.io.*;
import java.net.*;

/**
 * [10-3 자바 직렬화] ObjectOutputStream / ObjectInputStream 으로 LoginMessage 객체를 주고받는 로그인 서버
 * 해설 · 실행 결과 → README.md  (LoginMessage.java 와 함께 컴파일)
 */
public class LoginServer_TCP {
    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        ObjectInputStream ois;
        ObjectOutputStream oos;
        LoginMessage loginData;
        int port = 5000;

        try {
            listenSocket = new ServerSocket(port);
            System.out.println("Server socket created.");

            while (true) {                          // 클라이언트를 하나씩 계속 받는다 (Ctrl+C 로 종료)
                commSocket = listenSocket.accept();
                System.out.println("Client connected.");

                // ⚠ ObjectOutputStream 을 먼저 만든다
                OutputStream os = commSocket.getOutputStream();
                oos = new ObjectOutputStream(os);
                InputStream is = commSocket.getInputStream();
                ois = new ObjectInputStream(is);

                // 서버 → 클라이언트 : 로그인 정보 요청
                loginData = new LoginMessage();
                loginData.setType(LoginMessage.REQUEST);
                oos.writeObject(loginData);

                // 클라이언트 → 서버 : 로그인 정보 응답
                loginData = (LoginMessage) ois.readObject();
                int type = loginData.getType();

                switch (type) {
                    case LoginMessage.RESPONSE:
                        System.out.println("Login Message Received");
                        String id = loginData.getId();
                        String pwd = loginData.getPwd();
                        System.out.println("ID: " + id + ", PWD: " + pwd);

                        loginData = new LoginMessage();
                        loginData.setType(LoginMessage.RESULT);
                        if (id.equals("software")) {          // 예제용 계정 (software / 1234)
                            if (pwd.equals("1234")) {
                                loginData.setCode(LoginMessage.SUCCESS);
                                System.out.println("Login Success");
                            } else {
                                loginData.setCode(LoginMessage.FAIL_PWD);
                                System.out.println("Wrong Password");
                            }
                        } else {
                            loginData.setCode(LoginMessage.FAIL_ID);
                            System.out.println("Wrong ID");
                        }

                        // 서버 → 클라이언트 : 로그인 결과
                        oos.writeObject(loginData);
                        break;
                }
                System.out.println();
                commSocket.close();
            }
        } catch (IOException e) {
            System.err.println(e);
        } catch (ClassNotFoundException e) {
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
