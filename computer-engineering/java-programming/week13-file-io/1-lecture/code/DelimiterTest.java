import java.util.Scanner;

/**
 * [13-5 파일5] Scanner 객체의 useDelimiter 메소드를 이용한 토큰 분리 + [실습]
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class DelimiterTest {
    public static void main(String[] args) {
        String input = "one::two::three";
        Scanner sc = new Scanner(input);
        sc.useDelimiter("::");
        System.out.println(sc.next() + " / " + sc.next() + " / " + sc.next());

        input = "one , two , three";
        sc = new Scanner(input);
        sc.useDelimiter("\\s+,\\s+");                     // 공백 1개 이상 + 콤마 + 공백 1개 이상
        System.out.println(sc.next() + " / " + sc.next() + " / " + sc.next());

        System.out.println("---- [실습] useDelimiter ----");
        input = "1 또는 2 또는 red 또는 blue";
        Scanner s = new Scanner(input);
        s.useDelimiter("\\s*또는\\s*");
        System.out.println(s.nextInt());
        System.out.println(s.nextInt());
        System.out.println(s.next());
        System.out.println(s.next());
        s.close();

        System.out.println("---- 💡 구분자를 \"또는\" 만 쓰면 ----");
        s = new Scanner(input);
        s.useDelimiter("또는");
        System.out.println("[" + s.next() + "]");          // "1 " : 공백이 붙은 채로 잘린다
        s.close();
    }
}
