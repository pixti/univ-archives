import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * [13-2 파일2] [실습] BufferedOutputStream 실습
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class BufferedOutputStreamTest {
    public static void main(String[] args) {
        InputStreamReader in = new InputStreamReader(System.in);
        BufferedOutputStream out = new BufferedOutputStream(System.out, 5);   // 버퍼 크기 5바이트
        try {
            int c;
            System.out.println(">> ");
            while ((c = in.read()) != 13 && c != 10 && c != -1) {   // 강의: != 13 (💡 '\n', EOF 도 검사)
                out.write(c);                    // 버퍼가 5바이트 차면 그때 한꺼번에 출력
            }
            System.out.println("성공적으로 쓰기를 마쳤습니다.");
            // 버퍼 크기를 5로 설정하여 5글자 출력 2글자는 버퍼에 남음 (7글자 입력 시)
            out.flush();                         // 버퍼에 남아 있던 문자 출력
            System.out.println();
            in.close();
            out.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
