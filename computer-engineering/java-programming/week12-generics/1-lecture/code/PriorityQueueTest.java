import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Random;

/**
 * [12-4 지네릭과 컬렉션4] [실습] PriorityQueue 실습 : 작은 값이 우선 (정수는 오름차순, 문자열은 알파벳순)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class PriorityQueueTest {
    public static void main(String[] args) {
        Queue<Integer> integerPriorityQueue = new PriorityQueue<Integer>(5);
        Random rand = new Random();
        for (int i = 0; i < 5; i++) {
            integerPriorityQueue.add(rand.nextInt(100));   // 강의 코드의 new Integer(...) 는 삭제 예정 API → 오토박싱
        }
        System.out.println("저장된 모습 : " + integerPriorityQueue);   // 💡 toString 은 정렬된 순서가 아니다
        for (int i = 0; i < 5; i++) {
            Integer in = integerPriorityQueue.poll();
            System.out.println("Processing Integer:" + in);
        }

        Queue<String> stringPriorityQueue = new PriorityQueue<String>(3);
        stringPriorityQueue.add("def");
        stringPriorityQueue.add("abc");
        stringPriorityQueue.add("fff");
        for (int i = 0; i < 3; i++) {
            String in = stringPriorityQueue.poll();
            System.out.println("Processing String:" + in);
        }

        System.out.println("빈 큐 poll() : " + stringPriorityQueue.poll());   // 💡 비었으면 null
        try {
            stringPriorityQueue.add(null);                                  // 💡 null 은 허용하지 않는다
        } catch (NullPointerException e) {
            System.out.println("add(null) → NullPointerException");
        }
    }
}
