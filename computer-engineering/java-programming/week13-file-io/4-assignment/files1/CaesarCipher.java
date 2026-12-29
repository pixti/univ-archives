import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * [13강 과제 · 파일1] 1. 시저 암호 : 소문자를 3개 다음의 대문자로 (a → D, z → C)
 * 실행 : java CaesarCipher.java input.txt cipher.out
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class CaesarCipher {                       // 원래: Test2
    public static void main(String[] args) throws IOException {
        // command line 인수 개수 파악 및 개수 오류 처리
        if (args.length != 2) {
            System.out.println("사용법: java CaesarCipher <평문파일명> <암호문파일명>");
            return;
        }

        // 입력 파일, 출력 파일 파악
        String inputFile = args[0];
        String outputFile = args[1];

        // FileReader와 FileWriter 객체 생성
        FileReader fr = new FileReader(inputFile);
        FileWriter fw = new FileWriter(outputFile);

        // 입력 스트림에서 1글자 읽고 이를 변환하여 출력 스트림에 저장. 이 과정을 반복
        int ch;                                   // read() 는 int : 파일 끝이면 -1
        while ((ch = fr.read()) != -1) {
            if (ch >= 'a' && ch <= 'z') {
                ch = (ch - 'a' + 3) % 26 + 'A';  // 0~25 로 바꿔 3칸 밀고, 26 으로 나눈 나머지로 순환, 대문자로
            }
            fw.write(ch);                         // 공백 · 줄바꿈 · 대문자는 그대로
        }

        // FileReader와 FileWriter 객체 닫기
        fr.close();
        fw.close();

        System.out.println("시저 암호로 암호화하였습니다.");
    }
}
