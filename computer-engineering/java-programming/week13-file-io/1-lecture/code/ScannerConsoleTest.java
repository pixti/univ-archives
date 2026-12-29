import java.util.Scanner;

/**
 * [13-3 파일3] [실습] Scanner 객체를 이용하여 콘솔로부터 정수값 읽기
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ScannerConsoleTest {
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print(">> ");
            while (sc.hasNextInt()) {            // 다음 토큰이 정수일 때만 반복
                int i = sc.nextInt();
                System.out.println("입력 값 : " + i);
                System.out.print(">> ");
            }
            System.out.println("입력이 완료되었습니다.");   // 정수가 아닌 값(또는 입력 끝)이 오면 종료
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
