import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

/**
 * [13-2 파일2] [실습] OutputStreamWriter와 InputStreamReader 실습
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class StreamWriterReaderTest {
    public static void main(String[] args) {
        double d = 32.3;
        try {
            FileOutputStream fout = new FileOutputStream("hangul.out");      // 강의: "c:\\Temp\\hangul.txt"
            OutputStreamWriter out = new OutputStreamWriter(fout, "MS949");  // 💡 수업 환경(기본 인코딩 MS949)을 재현
            System.out.println("인코딩 문자 집합은 " + out.getEncoding());
            out.write("한글 ");
            out.write(Double.toString(d));       // 문자열로 변환 후 저장
            out.close();                         // fout 도 함께 닫힌다
            System.out.println("성공적으로 쓰기를 마쳤습니다.");

            System.out.println("---- UTF-8 로 읽기 (인코딩 ≠ 디코딩) ----");
            read("UTF-8");
            System.out.println("---- MS949 로 읽기 (인코딩 = 디코딩) ----");
            read("MS949");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void read(String charset) throws IOException {
        FileInputStream fin = new FileInputStream("hangul.out");
        InputStreamReader in = new InputStreamReader(fin, charset);
        int c;
        System.out.println("디코딩 문자 집합은 " + in.getEncoding());
        while ((c = in.read()) != -1) {
            System.out.print((char) c);
        }
        System.out.println();
        in.close();
    }
}
