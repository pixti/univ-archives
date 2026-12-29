import java.io.PrintWriter;
import java.util.Scanner;

/**
 * [13-4 파일4] [실습1] PrintWriter 사용하여 저장하기
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class PrintWriterTest {
    public static void main(String[] args) {
        try {
            PrintWriter pw = new PrintWriter("test3.out");          // 강의: "c:\\Temp\\test3.txt"
            String input = "1 또는 2 또는 red 또는 blue";
            Scanner s = new Scanner(input);                         // 문자열을 입력 소스로
            s.useDelimiter("\\s*또는\\s*");                          // 구분자 : 앞뒤 공백을 포함한 "또는"
            pw.println(s.nextInt());                                // int 를 그대로 출력 (문자로 바꿀 필요 없음)
            pw.println(s.nextInt());
            pw.println(s.next());
            pw.println(s.next());
            s.close();
            pw.close();                                             // close() 해야 버퍼 내용이 파일에 기록된다

            Scanner check = new Scanner(new java.io.File("test3.out"));   // 💡 저장된 내용 확인
            while (check.hasNextLine()) System.out.println(check.nextLine());
            check.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
