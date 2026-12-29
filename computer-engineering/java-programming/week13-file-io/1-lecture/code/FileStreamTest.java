import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * [13-1 파일1] [실습] FileInputStream과 FileOutputStream
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class FileStreamTest {
    public static void main(String[] args) {
        try {
            FileOutputStream out = new FileOutputStream("test.out");   // 강의: "c:\\Temp\\test.out"
            int num[] = {2, 3, -2, 87, 351};
            byte b[] = {7, 50, 3, 4, 1, 24};
            for (int i = 0; i < num.length; i++) out.write(num[i]);    // write(int) : 맨 끝 1바이트만 저장
            out.write(b);                                               // write(byte[]) : 배열 전체 저장
            out.close();
            System.out.println("성공적으로 쓰기를 마쳤습니다.");

            FileInputStream in = new FileInputStream("test.out");
            int c = 0;
            for (int i = 0; i < num.length; i++) {
                c = in.read();                   // 1바이트를 0~255 사이의 int 로 읽음
                System.out.println(c);
            }
            byte[] d = new byte[6];
            in.read(d);                          // 남은 6바이트를 배열로 한 번에 읽음
            for (int i = 0; i < d.length; i++) System.out.println(d[i]);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
