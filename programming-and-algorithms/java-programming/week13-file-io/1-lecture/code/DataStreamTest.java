import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * [13-1 파일1] [실습] DataInputStream과 DataOutputStream
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class DataStreamTest {
    public static void main(String[] args) {
        try {
            FileOutputStream fos = new FileOutputStream("test2.dat");   // 강의: "c:\\Temp\\test2.txt"
            DataOutputStream dos = new DataOutputStream(fos);          // 반드시 OutputStream 객체를 인수로
            boolean b = false;
            double d = 165.8;
            String str = "This is a test.";
            dos.writeBoolean(b);                 // 1바이트
            dos.writeDouble(d);                  // 8바이트
            dos.writeChars(str);                 // 문자마다 2바이트 (15글자 → 30바이트)
            dos.close();
            System.out.println("성공적으로 쓰기를 마쳤습니다.");

            FileInputStream fis = new FileInputStream("test2.dat");
            DataInputStream dis = new DataInputStream(fis);
            boolean b2 = dis.readBoolean();      // 쓴 순서 그대로 읽어야 한다
            System.out.println(b2);
            double d2 = dis.readDouble();
            System.out.println(d2);
            char c;
            while (dis.available() > 0) {        // 남아있는 바이트수 검사 (readChars() 는 없다)
                c = dis.readChar();
                System.out.print(c);
            }
            System.out.println();
            dis.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
