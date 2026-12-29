import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * [12-4 지네릭과 컬렉션4] [실습] 객체 우선순위 지정하기 : Comparable(크기 순) · Comparator(크기 역순)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class CatPriorityTest {

    static class Cat implements Comparable<Cat> {        // 강의 코드는 raw 타입 Comparable + (Cat) 형변환
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }

        @Override
        public int compareTo(Cat o) {
            return size - o.size;                        // 작은 Cat 이 우선
        }
    }

    public static void main(String[] args) {
        Queue<Cat> catPriorityQueue = new PriorityQueue<Cat>(3);
        catPriorityQueue.add(new Cat(5));
        catPriorityQueue.add(new Cat(3));
        catPriorityQueue.add(new Cat(7));
        System.out.println("크기 순");
        for (int i = 0; i < 3; i++) {
            Cat in = catPriorityQueue.poll();
            System.out.println("Processing Cat:" + in);
        }

        final Comparator<Cat> idComparator = new Comparator<Cat>() {   // 익명 클래스 (10강)
            public int compare(Cat c1, Cat c2) {
                return c2.size - c1.size;                // 큰 Cat 이 우선
            }
        };

        Queue<Cat> catPriorityQueue2 = new PriorityQueue<Cat>(3, idComparator);
        catPriorityQueue2.add(new Cat(5));
        catPriorityQueue2.add(new Cat(3));
        catPriorityQueue2.add(new Cat(7));
        System.out.println();
        System.out.println("크기 역순");
        for (int i = 0; i < 3; i++) {
            Cat in = catPriorityQueue2.poll();
            System.out.println("Processing Cat:" + in);
        }

        Queue<Cat> q3 = new PriorityQueue<>((c1, c2) -> c2.size - c1.size);   // 💡 같은 Comparator 를 람다로
        q3.add(new Cat(5));
        q3.add(new Cat(3));
        q3.add(new Cat(7));
        System.out.println();
        System.out.println("람다 Comparator : " + q3.poll() + " " + q3.poll() + " " + q3.poll());
    }
}
