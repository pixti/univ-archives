import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * [13강 실습 · 파일1] 3. 정수형, 더블형, 스트링형 변수의 값을 저장하고 읽어 오기
 *   a) 바이트 스트림  b) 문자열 스트림 (FileReader, FileWriter)  c) 문자열 스트림 (PrintWriter)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class StoreAndLoadTest {
    static int x = 1234567;
    static double y = 12.34567;
    static String s = "abcdef";
    static String ss = "한글 예제";

    public static void main(String[] args) {
        System.out.println("===== a) =====");
        a();
        System.out.println("===== b) =====");
        b();
        System.out.println("===== c) =====");
        c();
    }

    // a) 바이트 스트림 : DataOutputStream / DataInputStream (이진 파일)
    static void a() {
        String fileName = "data_a.dat";
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(fileName))) {
            dos.writeInt(x);                     // 4바이트
            dos.writeDouble(y);                  // 8바이트
            dos.writeUTF(s);                     // 길이 2바이트 + 6바이트
            dos.writeUTF(ss);                    // 길이 2바이트 + 한글 4자 × 3 + 공백 1 = 15바이트
            System.out.println("a) 바이트 스트림 저장 완료!");
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("파일 크기 : " + new File(fileName).length() + " 바이트");   // 💡 4 + 8 + 8 + 15 = 35

        try (DataInputStream dis = new DataInputStream(new FileInputStream(fileName))) {
            int rx = dis.readInt();              // 쓴 순서 그대로 읽는다
            double ry = dis.readDouble();
            String rs = dis.readUTF();
            String rss = dis.readUTF();
            System.out.println("x = " + rx);
            System.out.println("y = " + ry);
            System.out.println("s = " + rs);
            System.out.println("ss = " + rss);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // b) 문자 스트림 : FileWriter / FileReader + BufferedReader (텍스트 파일)
    static void b() {
        String fileName = "data_b.out";
        try (FileWriter fw = new FileWriter(fileName)) {
            fw.write(String.valueOf(x) + "\n");  // 숫자는 직접 문자열로 바꾸고, 줄바꿈으로 구분
            fw.write(String.valueOf(y) + "\n");
            fw.write(s + "\n");
            fw.write(ss + "\n");
            System.out.println("b) FileWriter 저장 완료!");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            int rx = Integer.parseInt(br.readLine());        // 문자열 → 숫자 변환 필요
            double ry = Double.parseDouble(br.readLine());
            String rs = br.readLine();
            String rss = br.readLine();
            System.out.println("x = " + rx);
            System.out.println("y = " + ry);
            System.out.println("s = " + rs);
            System.out.println("ss = " + rss);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // c) 문자 스트림 : PrintWriter / Scanner (텍스트 파일, 변환 없이 println)
    static void c() {
        String fileName = "data_c.out";
        try (PrintWriter pw = new PrintWriter(fileName)) {
            pw.println(x);                       // 기본형을 그대로 출력
            pw.println(y);
            pw.println(s);
            pw.println(ss);
            System.out.println("c) PrintWriter 저장 완료!");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (Scanner sc = new Scanner(new File(fileName))) {
            int rx = sc.nextInt();
            double ry = sc.nextDouble();
            sc.nextLine();                       // ⚠ nextDouble() 뒤에 남은 줄바꿈 비우기
            String rs = sc.nextLine();
            String rss = sc.nextLine();          // ⚠ "한글 예제" 는 공백이 있어 next() 로는 "한글" 만 읽힌다
            System.out.println("x = " + rx);
            System.out.println("y = " + ry);
            System.out.println("s = " + rs);
            System.out.println("ss = " + rss);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
