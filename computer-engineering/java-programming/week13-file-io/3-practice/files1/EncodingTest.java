import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

/**
 * [13강 실습 · 파일1] 4. 인코딩 방식이 다른 문자열 스트림 읽기
 *   a) Writer 의 기본 인코딩 MS949 에서 UTF-16 으로  b) Reader 의 기본 인코딩 MS949 에서 UTF-16 으로
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class EncodingTest {
    public static void main(String[] args) {
        int x = 1234567;
        double y = 12.34567;
        String s = "abcdef";
        String ss = "한글 예제";

        String fileName = "data_utf16.out";

        // a) 저장 : OutputStreamWriter 의 두 번째 인수로 인코딩 지정
        try (OutputStreamWriter osw =
                     new OutputStreamWriter(new FileOutputStream(fileName), "UTF-16")) {
            System.out.println("저장 인코딩: " + osw.getEncoding());
            osw.write(String.valueOf(x) + "\n");
            osw.write(String.valueOf(y) + "\n");
            osw.write(s + "\n");
            osw.write(ss + "\n");
            System.out.println("a) UTF-16 저장 완료!\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("파일 크기 : " + new File(fileName).length() + " 바이트");   // 💡 BOM 2 + 글자 수 × 2

        // b) 읽기 : 저장할 때와 같은 인코딩으로 디코딩
        try (InputStreamReader isr =
                     new InputStreamReader(new FileInputStream(fileName), "UTF-16");
             BufferedReader br = new BufferedReader(isr)) {

            System.out.println("읽기 인코딩: " + isr.getEncoding());
            int rx = Integer.parseInt(br.readLine());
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

        // 💡 저장은 UTF-16, 읽기는 다른 인코딩이면? → 글자가 깨지고 parseInt 에서 NumberFormatException
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), "MS949"))) {
            System.out.println("MS949 로 읽은 첫 줄 길이 : " + br.readLine().length());
            System.out.println(Integer.parseInt(br.readLine()));
        } catch (NumberFormatException e) {
            System.out.println("NumberFormatException : 인코딩과 디코딩 방식이 다르다");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
