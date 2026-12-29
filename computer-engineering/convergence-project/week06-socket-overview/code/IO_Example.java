import java.util.Scanner;

/**
 * [6-3 자바 IO 스트림] 표준 입력(System.in)을 Scanner로 읽기
 * 해설 · 실행 결과 → README.md
 */
public class IO_Example {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Name: ");
        String name = sc.next();                       // 공백 전까지의 단어 하나

        System.out.print("Age: ");
        int age = sc.nextInt();

        System.out.println("Name " + name + ", Age " + age);

        sc.close();
    }
}
