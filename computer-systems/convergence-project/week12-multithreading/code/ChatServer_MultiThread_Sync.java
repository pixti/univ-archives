import java.net.*;
import java.io.*;
import java.util.*;

/**
 * [12-3 멀티쓰레드 서버] 다중 채팅 서버 (synchronized) : 공유하는 클라이언트 목록(ClientsList)의 추가 · 삭제 · 전송을 동기화
 * 해설 · 실행 결과 → README.md
 */
public class ChatServer_MultiThread_Sync {

    public static final int PORT = 5000;

    public static void main(String args[]) {
        ServerSocket listenSocket = null;
        Socket commSocket = null;
        ClientsList cliList = new ClientsList();     // 모든 ClientHandler 쓰레드가 공유하는 객체 (Heap)

        try {
            listenSocket = new ServerSocket(PORT);
            System.out.println("Waiting for connection...");

            while (true) {
                commSocket = listenSocket.accept();

                System.out.println("Connection received from " + commSocket.getInetAddress().getHostName() + " : " + commSocket.getPort());

                ClientHandler cliHandler = new ClientHandler(commSocket, cliList);
                cliHandler.start();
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

    // 클라이언트 한 명의 정보 : 통신 소켓, 출력 스트림, 닉네임
    static class ClientInfo {
        private Socket commSocket;
        private BufferedWriter bw;
        private String nickname;

        public ClientInfo(Socket commSocket) {
            this.commSocket = commSocket;
        }

        public void setCommSocket(Socket commSocket) {
            this.commSocket = commSocket;
        }

        public Socket getCommSocket() {
            return commSocket;
        }

        public void setBufferedWriter(BufferedWriter bw) {
            this.bw = bw;
        }

        public BufferedWriter getBufferedWriter() {
            return bw;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getNickname() {
            return nickname;
        }
    }

    // 현재 접속 중인 클라이언트 목록 : 추가 · 삭제 · 검색(전송)을 모두 synchronized 메소드로
    static class ClientsList {
        private ArrayList<ClientInfo> cliList;

        public ClientsList() {
            cliList = new ArrayList<ClientInfo>();
        }

        public synchronized void addClient(ClientInfo cliInfo) {
            cliList.add(cliInfo);
        }

        public synchronized void removeClient(ClientInfo cliInfo) {
            cliList.remove(cliInfo);
        }

        public synchronized void sendDataToAllClients(ClientInfo cliInfo, String msg) {
            BufferedWriter bw = null;
            try {
                for (ClientInfo aClient : cliList) {
                    if (aClient != cliInfo) {        // 보낸 사람을 뺀 모두에게
                        bw = aClient.getBufferedWriter();
                        bw.write(msg + "\r\n");
                        bw.flush();
                    }
                }
            } catch (IOException e) {
                System.err.println(e);
            }
        }
    }

    // 클라이언트 한 명을 담당하는 쓰레드
    static class ClientHandler extends Thread {
        private Socket commSocket;
        private ClientsList cliList;
        private ClientInfo cliInfo;

        public ClientHandler(Socket commSocket, ClientsList cliList) {
            this.commSocket = commSocket;
            this.cliList = cliList;
            this.cliInfo = new ClientInfo(commSocket);
        }

        @Override
        public void run() {
            InputStream is;
            OutputStream os;
            BufferedReader br;
            BufferedWriter bw;
            String readBuf;

            try {
                is = commSocket.getInputStream();
                br = new BufferedReader(new InputStreamReader(is));

                os = commSocket.getOutputStream();
                bw = new BufferedWriter(new OutputStreamWriter(os));

                doJoin(br, bw);

                while ((readBuf = br.readLine()) != null) {
                    if (readBuf.equals("quit")) {
                        doQuit();
                        break;
                    }

                    doSend(readBuf);
                }
                commSocket.close();
            } catch (IOException e) {
                System.err.println(e);
            } finally {
                if (commSocket != null) {
                    try {
                        commSocket.close();
                    } catch (IOException e) {
                        System.out.println(e);
                    }
                }
            }
        }

        // 입장 : 첫 줄 = 닉네임, 환영 메시지, 다른 사람들에게 입장 알림, 목록에 추가
        private void doJoin(BufferedReader br, BufferedWriter bw) {
            try {
                String nickname = br.readLine();

                cliInfo.setBufferedWriter(bw);
                cliInfo.setNickname(nickname);

                bw.write("Welcome " + nickname + "\r\n");
                bw.flush();

                String msg = nickname + " entered the room";
                System.out.println(msg);
                cliList.sendDataToAllClients(cliInfo, msg);

                cliList.addClient(cliInfo);
            } catch (IOException e) {
                System.err.println(e);
            }
        }

        // 퇴장 : 다른 사람들에게 알리고 목록에서 삭제
        private void doQuit() {
            String nickname = cliInfo.getNickname();
            String msg = nickname + " left the room";
            System.out.println(msg);
            cliList.sendDataToAllClients(cliInfo, msg);

            cliList.removeClient(cliInfo);
        }

        // 메시지 전달 : "닉네임: 메시지" 를 다른 모든 클라이언트에게
        private void doSend(String data) {
            String nickname = cliInfo.getNickname();
            String msg = nickname + ": " + data;
            cliList.sendDataToAllClients(cliInfo, msg);
        }
    }
}
