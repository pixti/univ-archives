import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * [12강 과제] 5. 로또 번호 생성기 (HashSet<Integer>로 중복 없는 1 ~ 45 번호 6개)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class Lotto {
    public static void main(String[] args) {
        Set<Integer> lotto = new HashSet<>();
        Random rand = new Random();

        while (lotto.size() < 6) {           // 중복이면 add() 가 무시되므로 6개가 될 때까지 반복
            int num = rand.nextInt(45) + 1;  // 0 ~ 44 → 1 ~ 45
            lotto.add(num);
        }

        System.out.println("로또 번호 발생기");
        System.out.print("로또 번호 : ");
        for (int n : lotto) {
            System.out.print(n + " ");
        }
        System.out.println();
    }
}
