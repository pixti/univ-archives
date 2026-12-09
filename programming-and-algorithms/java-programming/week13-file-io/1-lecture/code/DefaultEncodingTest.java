import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * [13-2 파일2] 문자 스트림 클래스 - 기본 인코딩 방식 확인
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class DefaultEncodingTest {
    public static void main(String[] args) {
        byte[] bArray = {'w'};
        InputStream is = new ByteArrayInputStream(bArray);
        InputStreamReader reader = new InputStreamReader(is);      // 인코딩을 지정하지 않음 → 기본 인코딩
        String defaultCharacterEncoding = reader.getEncoding();
        System.out.println(defaultCharacterEncoding);

        // 💡 JDK 18부터 기본 인코딩은 운영체제와 상관없이 UTF-8 이다
        System.out.println("file.encoding = " + System.getProperty("file.encoding"));
    }
}
