import java.io.File;
import java.io.IOException;
import java.util.Scanner;

/**
 * [13-3 파일3] [실습] Scanner 객체를 사용하면서 범하기 쉬운 오류 실습
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ScannerPitfallTest {
    public static void main(String[] args) throws IOException {
        File in = new File("scanner-test.txt");          // 강의: "c:\\Temp\\test.txt" (내용: 77 줄바꿈 hello)

        System.out.println("---- 오류 : nextInt() 다음 nextLine() ----");
        Scanner sc = new Scanner(in);
        int i = sc.nextInt();                            // 77 만 읽고, 뒤의 줄바꿈은 남는다
        String s = sc.nextLine();                        // 남은 줄바꿈까지만 읽음 → 빈 문자열
        System.out.println(i + ", " + s);
        sc.close();

        System.out.println("---- 해결 1 : next() ----");
        sc = new Scanner(in);
        i = sc.nextInt();
        s = sc.next();                                   // nextLine 을 수정 : 공백 · 줄바꿈을 건너뛰고 다음 토큰
        System.out.println(i + ", " + s);
        sc.close();

        System.out.println("---- 해결 2 : nextLine() + Integer.parseInt() ----");
        sc = new Scanner(in);
        i = Integer.parseInt(sc.nextLine());             // 한 줄("77")을 통째로 읽어 정수로 변환
        s = sc.nextLine();
        System.out.println(i + ", " + s);
        sc.close();
    }
}
