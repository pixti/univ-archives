import java.io.FileInputStream;
import java.io.IOException;

/**
 * [13-1 파일1] 바이트 스트림 클래스 - input (FileInputStream)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class FileInputStreamTest {
    public static void main(String[] args) {
        try {
            FileInputStream in = new FileInputStream("test.txt");   // 강의: "c:\\tmp\\test.txt"
            int c;
            while ((c = in.read()) != -1) {      // 1바이트씩 읽고, 파일 끝(EOF)이면 -1
                System.out.print((char) c);      // 읽은 바이트(0~255)를 문자로 바꿔 출력
            }
            in.close();
        } catch (IOException e) {
            // 파일이 존재하지 않는 경우 여러 에러가 발생 가능
            e.printStackTrace();
        }
    }
}
