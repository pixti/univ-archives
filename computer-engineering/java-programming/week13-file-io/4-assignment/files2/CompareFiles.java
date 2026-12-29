import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * [13강 과제 · 파일2] 1. 두 개의 텍스트 파일을 비교하여 일치하는지 검사
 *   (a) 한 줄씩 읽어 비교하기  (b) 한 글자씩 읽어 비교하기
 * 실행 : java CompareFiles.java src10.txt src20.txt
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class CompareFiles {                       // 원래: CompareByLine, CompareByChar
    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.out.println("사용법: java CompareFiles <파일1> <파일2>");
            return;
        }
        String file1 = args[0];
        String file2 = args[1];

        System.out.print("(a) 한 줄씩  : ");
        print(file1, file2, compareByLine(file1, file2));
        System.out.print("(b) 한 글자씩 : ");
        print(file1, file2, compareByChar(file1, file2));
    }

    static void print(String file1, String file2, boolean isSame) {
        if (isSame) {
            System.out.println(file1 + "와 " + file2 + "는 일치합니다.");
        } else {
            System.out.println(file1 + "와 " + file2 + "는 일치하지 않습니다.");
        }
    }

    // (a) BufferedReader + readLine() : 줄바꿈 문자는 떼고 내용만 비교
    static boolean compareByLine(String file1, String file2) throws IOException {
        try (
            BufferedReader br1 = new BufferedReader(new FileReader(file1));
            BufferedReader br2 = new BufferedReader(new FileReader(file2))
        ) {
            while (true) {
                String line1 = br1.readLine();
                String line2 = br2.readLine();

                if (line1 == null && line2 == null) {
                    return true;                  // 둘 다 끝까지 같았다
                }
                if (line1 == null || line2 == null || !line1.equals(line2)) {
                    return false;                 // ⚠ 문자열은 == 가 아니라 equals()
                }
            }
        }
    }

    // (b) FileReader + read() : 줄바꿈 · 공백까지 한 글자씩 비교
    static boolean compareByChar(String file1, String file2) throws IOException {
        try (
            FileReader fr1 = new FileReader(file1);
            FileReader fr2 = new FileReader(file2)
        ) {
            while (true) {
                int ch1 = fr1.read();             // int : 파일 끝이면 -1
                int ch2 = fr2.read();

                if (ch1 != ch2) {
                    return false;                 // 한쪽만 끝난 경우(-1 과 글자)도 여기서 걸린다
                }
                if (ch1 == -1) {
                    return true;
                }
            }
        }
    }
}
