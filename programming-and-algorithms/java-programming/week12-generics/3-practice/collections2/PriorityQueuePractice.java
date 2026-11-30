import java.util.Collections;
import java.util.PriorityQueue;

/**
 * [12강 실습] 2. PriorityQueue 실습 (a) ~ (d) : 추가 · 합치기(addAll) · 모두 제거(clear) · 두 우선순위 큐 비교(contains)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class PriorityQueuePractice {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
    }

    // (a) 우선순위 큐를 생성하고 색상(문자열)을 추가하고 요소를 인쇄 (Red, Green, Orange, White, Black 순으로 추가)
    static void a() {
        PriorityQueue<String> queue = new PriorityQueue<String>();
        queue.add("Red");
        queue.add("Green");
        queue.add("Orange");
        queue.add("White");
        queue.add("Black");

        System.out.println("Elements of the Priority Queue: ");
        System.out.println(queue);                   // 힙 내부 배열 순서 (정렬된 순서가 아님)

        System.out.print("poll() 로 꺼낸 순서 : ");   // 💡 확인용 : 꺼낼 때마다 가장 작은 값이 나온다
        while (!queue.isEmpty()) {
            System.out.print(queue.poll() + " ");
        }
        System.out.println();

        PriorityQueue<String> maxQueue = new PriorityQueue<>(Collections.reverseOrder());   // 💡 최대 힙
        maxQueue.add("Red"); maxQueue.add("Green"); maxQueue.add("White");
        System.out.println("reverseOrder() 의 peek() : " + maxQueue.peek());
    }

    // (b) 두 번째 우선순위 큐의 모든 요소를 첫 번째 우선순위 큐에 추가
    static void b() {
        PriorityQueue<String> queue1 = new PriorityQueue<String>();
        queue1.add("Red");
        queue1.add("Green");
        queue1.add("Orange");
        System.out.println("Priority Queue1: " + queue1);

        PriorityQueue<String> queue2 = new PriorityQueue<String>();
        queue2.add("Pink");
        queue2.add("White");
        queue2.add("Black");
        System.out.println("Priority Queue2: " + queue2);

        // adding queue2 to queue1
        queue1.addAll(queue2);
        System.out.println("New Priority Queue1: " + queue1);
        System.out.println("(queue2 는 그대로 : " + queue2 + ")");   // 💡 확인용 : 이동이 아니라 복사
    }

    // (c) 우선순위 큐에서 모든 요소를 제거
    static void c() {
        PriorityQueue<String> pq1 = new PriorityQueue<String>();
        pq1.add("Red");
        pq1.add("Green");
        pq1.add("Black");
        pq1.add("White");
        System.out.println("Original Priority Queue: " + pq1);

        // Removing all the elements from the Priority Queue
        pq1.clear();
        System.out.println("The New Priority Queue: " + pq1);
    }

    // (d) 두 개의 우선순위 큐를 비교 : 첫째 큐의 값이 두 번째 큐에 존재하면 Yes, 그렇지 않으면 No
    static void d() {
        PriorityQueue<String> pq1 = new PriorityQueue<String>();
        pq1.add("Red");
        pq1.add("Green");
        pq1.add("Black");
        pq1.add("White");
        System.out.println("First Priority Queue: " + pq1);

        PriorityQueue<String> pq2 = new PriorityQueue<String>();
        pq2.add("Red");
        pq2.add("Pink");
        pq2.add("Black");
        pq2.add("Orange");
        System.out.println("Second Priority Queue: " + pq2);

        // comparison output in Priority Queue
        for (String element : pq1) {                 // 힙 내부 배열 순서 [Black, Red, Green, White] 로 돈다
            System.out.println(pq2.contains(element) ? "Yes" : "No");
        }

        PriorityQueue<String> common = new PriorityQueue<>(pq1);   // 💡 공통 요소만 남기기
        common.retainAll(pq2);
        System.out.println("retainAll : " + common);
    }
}
