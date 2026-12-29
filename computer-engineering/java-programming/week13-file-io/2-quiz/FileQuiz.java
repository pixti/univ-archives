import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Scanner;

/**
 * [13강 퀴즈] 파일 퀴즈 3 ~ 5번 (실행 결과 쓰기)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class FileQuiz {
    public static void main(String[] args) throws IOException {
        System.out.println("===== 3 =====");
        q3();
        System.out.println("===== 4 =====");
        q4();
        System.out.println("===== 5 =====");
        q5();
    }

    // 3. OutputStreamWriter 의 기본 인코딩
    static void q3() throws IOException {
        FileOutputStream fout = new FileOutputStream("hangul.out");    // 문제: "c:\Temp\hangul.txt"
        OutputStreamWriter out = new OutputStreamWriter(fout);          // 인코딩 생략 → 기본 인코딩
        System.out.println("인코딩 문자 집합은 " + out.getEncoding());
        out.close();
    }

    // 4. InputStreamReader 에 "UTF-8" 을 지정
    static void q4() throws IOException {
        FileInputStream fin = new FileInputStream("hangul.out");
        InputStreamReader in = new InputStreamReader(fin, "UTF-8");
        System.out.println("디코딩 문자 집합은 " + in.getEncoding());  // "UTF-8" 이 아니라 "UTF8"
        in.close();
    }

    // 5. useDelimiter 로 토큰 분리
    static void q5() {
        String input = "1 또는 2 또는 red 또는 blue";
        Scanner s = new Scanner(input);
        s.useDelimiter("\\s*또는\\s*");
        System.out.println(s.nextInt());
        System.out.println(s.nextInt());
        System.out.println(s.next());
        System.out.println(s.next());
        s.close();
    }
}
