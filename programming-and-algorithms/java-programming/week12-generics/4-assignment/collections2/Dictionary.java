import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * [12강 과제] 3. 영어 사전 (HashMap<String, String>, 단어 추가 · 검색 · 삭제 메뉴)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class Dictionary {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Map<String, String> dic = new HashMap<>();

        dic.put("boy", "소년");
        dic.put("evening", "저녁");
        dic.put("school", "학교");
        dic.put("apple", "사과");

        while (true) {
            System.out.println("1. 단어 추가 2. 단어 검색 3. 단어 삭제 4. EXIT");
            System.out.print(">>");
            String menu = sc.nextLine().trim();

            if (menu.equals("1")) {
                System.out.print("단어 입력 : ");
                String word = sc.nextLine().trim();
                System.out.print("의미 입력 : ");
                String meaning = sc.nextLine().trim();
                if (dic.containsKey(word)) {
                    System.out.println("이미 있는 단어라서 의미를 수정했습니다.");
                }
                dic.put(word, meaning);
            } else if (menu.equals("2")) {
                System.out.print("단어 입력 : ");
                String word = sc.nextLine().trim();
                String meaning = dic.get(word);           // 없으면 null
                if (meaning != null) {
                    System.out.println(word + "의 의미는 " + meaning);
                } else {
                    System.out.println("찾는 단어가 없습니다.");
                }
            } else if (menu.equals("3")) {
                System.out.print("단어 입력 : ");
                String word = sc.nextLine().trim();
                if (dic.remove(word) == null) {           // 지운 값을 돌려준다. 없으면 null
                    System.out.println("찾는 단어가 없습니다.");
                }
            } else if (menu.equals("4")) {
                break;
            } else {
                System.out.println("잘못된 메뉴입니다.");
            }
        }
        sc.close();
    }
}
