import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

/**
 * [13강 과제 · 파일1] 3. 텍스트 파일의 전체 문자 수, 단어 수, 라인 수 (wc)
 * 실행 : java WordCount.java test1.txt
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class WordCount {                          // 원래: Main
    public static void main(String[] args) throws IOException {
        // command line 인수 개수 파악 및 개수 오류 처리
        if (args.length < 1) {
            System.out.println("사용법: java WordCount <파일명>");
            return;
        }

        String fileName = args[0];

        // FileReader와 Scanner 객체 생성
        FileReader fr = new FileReader(fileName);
        Scanner sc = new Scanner(fr);

        int charCnt = 0;
        int wordCnt = 0;
        int lineCnt = 0;
        int splitSpaceCnt = 0;                    // 💡 split(" ") 로 셌을 때 (문제의 실행 결과 16)

        // 한 줄 읽고 라인 수 증가, 단어 수 증가, 문자 수 증가. 이를 반복
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            lineCnt++;
            charCnt += line.length();             // 줄바꿈은 빼고 공백 · 기호는 포함

            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {             // 빈 줄을 단어 1개로 세지 않도록
                String[] words = trimmed.split("\\s+");   // 공백이 여러 칸이어도 하나로
                wordCnt += words.length;
            }
            splitSpaceCnt += line.split(" ").length;
        }

        // FileReader와 Scanner 객체 닫기
        sc.close();
        fr.close();

        System.out.println("문자 수 : " + charCnt);
        System.out.println("단어 수 : " + wordCnt);
        System.out.println("라인 수 : " + lineCnt);
        System.out.println("💡 split(\" \") 로 센 단어 수 : " + splitSpaceCnt);
    }
}
