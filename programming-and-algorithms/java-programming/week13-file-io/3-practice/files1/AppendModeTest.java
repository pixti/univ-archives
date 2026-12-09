import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * [13강 실습 · 파일1] 5. append mode로 write 하기 (FileWriter 생성 시 두 번째 인수 true)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class AppendModeTest {
    public static void main(String[] args) {
        String fileName = "append.out";            // 원래: "C:\\Users\\User\\Desktop\\test.txt"

        new java.io.File(fileName).delete();       // 💡 실행할 때마다 같은 결과가 나오도록 처음에 지운다

        for (int run = 1; run <= 3; run++) {       // 💡 프로그램을 세 번 실행한 것처럼 세 번 추가
            try (FileWriter fw = new FileWriter(fileName, true)) {   // true : 기존 내용 뒤에 이어 쓰기
                fw.write("Append this text.\n");
                System.out.println("파일 끝에 내용 추가 완료!");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            System.out.println("=== 현재 파일 내용 ===");
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter fw = new FileWriter(fileName)) {   // 💡 false(기본값) : 기존 내용을 지우고 새로 쓴다
            fw.write("Overwrite!\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            System.out.println("=== 덮어쓴 뒤 ===");
            System.out.println(br.readLine());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
