import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

/**
 * [13강 실습 · 파일1] 2. 파일 내용을 한 줄씩 읽기 (BufferedReader + FileReader / Scanner)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ReadFileLineByLine {
    public static void main(String[] args) {
        String fileName = "test.txt";             // 원래: "C:\\Users\\User\\Desktop\\test.txt"

        System.out.println("---- 방법 1 : BufferedReader + FileReader ----");
        BufferedReader br = null;
        String strLine = "";
        try {
            br = new BufferedReader(new FileReader(fileName));
            while ((strLine = br.readLine()) != null) {   // 파일 끝이면 null (read() 는 -1)
                System.out.println(strLine);               // readLine() 은 줄바꿈을 떼고 반환 → println
            }
        } catch (FileNotFoundException e) {
            System.out.println("파일을 찾을 수 없습니다.");
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("파일을 읽는 중 오류가 발생했습니다.");
            e.printStackTrace();
        } finally {
            try {
                if (br != null) {
                    br.close();                    // 바깥(보조) 스트림을 닫으면 안의 FileReader 도 닫힌다
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        System.out.println("---- 방법 2 : Scanner ----");
        try (Scanner sc = new Scanner(new File(fileName))) {   // try-with-resources : 자동으로 close()
            while (sc.hasNextLine()) {
                System.out.println(sc.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("파일을 찾을 수 없습니다.");
            e.printStackTrace();
        }
    }
}
