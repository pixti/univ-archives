import java.io.File;
import java.io.IOException;
import java.util.Scanner;

/**
 * [13-5 파일5] [실습] 토큰 분리하기 실습 - 반별 평균
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ScoreAverageTest {
    public static void main(String[] args) {
        try {
            File gradeFile = new File("score.txt");          // 강의: "c:\\Temp\\score.txt"
            Scanner inFile = new Scanner(gradeFile);
            while (inFile.hasNextLine()) {
                String line = inFile.nextLine();             // 예: "1반:8:10:7:6:5"
                String[] st = line.split("[:]+");            // 토큰 분리 → {"1반", "8", "10", "7", "6", "5"}
                double sum = 0;
                for (int n = 1; n < st.length; n++)          // 0번은 반 이름이므로 1번부터
                    sum += Integer.parseInt(st[n]);          // 정수형 변경
                System.out.printf("%s 평균 %5.2f\n", st[0], sum / (st.length - 1));
            }
            inFile.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
