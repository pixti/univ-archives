import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * [13강 실습 · 파일2] 3. 명령어 라인으로 주어진 2개의 텍스트 파일을 합하여 하나의 파일로 만들기
 * 실행 : java MergeFiles.java src1.txt src2.txt dst.out
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class MergeFiles {                         // 원래: Test3
    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.out.println("사용법: java MergeFiles <원본파일1> <원본파일2> <결과파일>");
            return;
        }

        String src1 = args[0];
        String src2 = args[1];
        String dst = args[2];

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dst))) {   // 결과 파일은 한 번만 연다

            try (BufferedReader br1 = new BufferedReader(new FileReader(src1))) {
                String line;
                while ((line = br1.readLine()) != null) {
                    bw.write(line);
                    bw.newLine();
                }
            }

            bw.newLine();                         // 두 파일 사이에 빈 줄

            try (BufferedReader br2 = new BufferedReader(new FileReader(src2))) {
                String line;
                while ((line = br2.readLine()) != null) {
                    bw.write(line);
                    bw.newLine();
                }
            }
        }

        System.out.println(src1 + "와 " + src2 + "를 합하여 " + dst + "를 작성하였습니다.");
    }
}
