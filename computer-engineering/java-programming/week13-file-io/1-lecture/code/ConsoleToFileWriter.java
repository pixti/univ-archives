import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * [13-2 파일2] [실습] 콘솔에서 읽어 들이고 FileWriter를 사용하여 출력
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ConsoleToFileWriter {
    public static void main(String[] args) {
        try {
            System.out.println(">> ");
            InputStreamReader in = new InputStreamReader(System.in);
            FileWriter fout = new FileWriter("console.out");          // 강의: "c:\\Temp\\test.txt"
            int c;
            // 강의 코드: while ((c = in.read()) != 13)  → Enter 의 '\r'(13) 에서 멈춘다 (Windows 콘솔)
            // 💡 '\r' 이 없는 환경(리눅스, 입력 파이프)에서도 멈추도록 '\n'(10) 과 EOF(-1) 도 검사
            while ((c = in.read()) != 13 && c != 10 && c != -1)
                fout.write(c);
            in.close();
            fout.close();
            System.out.println("성공적으로 쓰기를 마쳤습니다.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
