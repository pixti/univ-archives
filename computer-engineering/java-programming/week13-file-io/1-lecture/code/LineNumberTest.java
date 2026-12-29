import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * [13-4 파일4] [실습2] PrintWriter 사용하여 저장하기 - 줄 번호 붙이기
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class LineNumberTest {
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("입력 파일명 >> ");
            String inFile = sc.next();
            System.out.print("출력 파일명 >> ");
            String outFile = sc.next();

            File reader = new File(inFile);
            Scanner in = new Scanner(reader);           // 파일을 입력 소스로
            PrintWriter out = new PrintWriter(outFile);

            int lineNumber = 1;
            while (in.hasNextLine()) {
                String line = in.nextLine();
                out.println("/* " + lineNumber + " */ " + line);
                lineNumber++;
            }
            in.close();
            out.close();
            System.out.println("작업을 성공적으로 마쳤습니다.");

            Scanner check = new Scanner(new File(outFile));   // 💡 저장된 내용 확인
            while (check.hasNextLine()) System.out.println(check.nextLine());
            check.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
