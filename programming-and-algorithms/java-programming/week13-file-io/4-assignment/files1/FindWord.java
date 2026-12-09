import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

/**
 * [13강 과제 · 파일1] 2. 파일에서 특정 단어를 찾아서 파일 이름과 단어가 위치한 라인 번호를 출력 (grep)
 * 실행 : java FindWord.java input1.txt score
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class FindWord {                           // 원래: Test2
    public static void main(String[] args) throws IOException {
        // command line 인수 개수 파악 및 개수 오류 처리
        if (args.length < 2) {
            System.out.println("사용법: java FindWord <파일명> <찾을단어>");
            return;
        }

        // 입력 파일, 찾을 단어 파악
        String fileName = args[0];
        String keyword = args[1];

        // FileReader와 Scanner 객체 생성
        FileReader fr = new FileReader(fileName);
        Scanner sc = new Scanner(fr);

        // 한 줄 읽고 찾는 단어가 있으면 라인 번호와 함께 출력. 이를 반복
        int lineNum = 0;
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            lineNum++;                            // ⚠ if 밖에서 세야 모든 줄의 번호가 맞는다

            if (line.contains(keyword)) {
                System.out.println(fileName + ":" + lineNum + "\t" + line);
            }
        }

        // FileReader와 Scanner 객체 닫기
        sc.close();
        fr.close();
    }
}
