import java.io.*;
import java.net.*;

/**
 * [6-4 소켓 기초] InetAddress로 호스트 이름 → IP 주소 조회 (getByName, getAllByName, getLocalHost)
 * 해설 · 실행 결과 → README.md
 */
public class InetAddress_Example {
    public static void main(String args[]) {
        InetAddress ir = null;
        InetAddress[] irArr = null;
        String hostname;
        BufferedReader br;
        br = new BufferedReader(new InputStreamReader(System.in));   // 키보드 입력을 줄 단위로

        try {
            System.out.print("Input Host name: ");
            if ((hostname = br.readLine()) != null) {
                System.out.println();
                ir = InetAddress.getByName(hostname);                // DNS 조회 (첫 번째 주소)
                System.out.println("Host name: " + ir.getHostName());
                System.out.println("IP address: " + ir.getHostAddress());
                System.out.println();

                irArr = InetAddress.getAllByName(hostname);          // 그 이름의 모든 주소
                for (int i = 0; i < irArr.length; i++) {
                    System.out.println("IP[" + i + "]: " + irArr[i]); // toString() = "호스트이름/IP"
                }
                System.out.println();
            }

            InetAddress laddr = InetAddress.getLocalHost();          // 이 컴퓨터
            System.out.println("Local host name: " + laddr.getHostName());
            System.out.println("Local IP address: " + laddr.getHostAddress());
        } catch (UnknownHostException e) {
            System.out.println(e);
        } catch (IOException e) {
            System.out.println(e);
        }
    }
}
