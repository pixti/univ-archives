import java.util.Scanner;

/**
 * [13-5 파일5] String 객체의 split 메소드를 이용한 토큰 분리
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class SplitTokenTest {
    public static void main(String[] args) {
        Scanner stdin = new Scanner(System.in);
        System.out.print("콤마로 분리된 정수들을 입력 : ");
        String input = stdin.nextLine();
        String[] st = input.split("[,]+");       // 콤마가 한 번 이상 나오는 곳에서 자른다
        for (int i = 0; i < st.length; i++) {
            int n = Integer.parseInt(st[i]);
            System.out.println(n);
        }
    }
}
