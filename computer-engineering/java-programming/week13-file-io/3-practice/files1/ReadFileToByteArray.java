import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

/**
 * [13강 실습 · 파일1] 1. 파일의 내용을 바이트 배열로 읽기 (read(byte[] b))
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ReadFileToByteArray {
    public static void main(String[] args) {
        String fileName = "test.txt";             // 원래: "C:\\Users\\User\\Desktop\\test.txt"
        InputStream fins = null;                   // 부모 타입 변수에 자식 객체 (다형성)

        try {
            fins = new FileInputStream(fileName);
            byte[] fileContent = new byte[2 * 1024];
            int readCount = 0;

            // read(byte[]) : 최대 b.length 바이트를 읽고, 실제로 읽은 바이트 수를 반환 (끝이면 -1)
            while ((readCount = fins.read(fileContent)) != -1) {
                System.out.print(new String(fileContent, 0, readCount));   // 읽은 만큼만 문자열로
            }
        } catch (FileNotFoundException e) {       // 더 구체적인 예외를 먼저
            System.out.println("파일을 찾을 수 없습니다.");
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("파일을 읽는 중 오류가 발생했습니다.");
            e.printStackTrace();
        } finally {
            try {
                if (fins != null) {
                    fins.close();                  // 예외가 나도 반드시 닫는다
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
