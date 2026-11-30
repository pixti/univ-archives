import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

/**
 * [12강 과제] 2. 장기 자랑 심사 점수 집계 (ArrayList<Double>, 최저 · 최고 점수 제외)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ScoreTest {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Double> scores = new ArrayList<>();

        while (scores.size() < 10) {                  // 실제로 저장된 개수를 기준으로 반복
            System.out.print("점수를 입력하시오. : ");
            double score = sc.nextDouble();
            if (score < 0.0 || score > 10.0) {
                System.out.println("0.0에서 10.0 사이의 점수를 입력하세요.");
                continue;
            }
            scores.add(score);                        // double → Double (오토박싱)
        }

        Double min = Collections.min(scores);
        Double max = Collections.max(scores);
        scores.remove(min);                           // Double 객체 → 값 버전 remove(Object)
        scores.remove(max);

        double total = 0.0;
        for (double s : scores) {                     // Double → double (언박싱)
            total += s;
        }

        System.out.println("최종점수 : " + total);
        sc.close();
    }
}
