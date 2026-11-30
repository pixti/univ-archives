import java.util.Iterator;
import java.util.TreeSet;

/**
 * [12-2 지네릭과 컬렉션2] [실습] TreeSet 예제 : 순서를 정할 수 없는 Cat → ClassCastException, Comparable 구현
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class TreeSetCatTest {

    static class Cat {                                       // 순서를 정하는 방법이 없는 Cat
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
    }

    static class ComparableCat implements Comparable<ComparableCat> {
        int size;
        public ComparableCat(int s) { size = s; }
        public String toString() { return size + ""; }

        @Override
        public int compareTo(ComparableCat o) {             // 강의 코드는 raw 타입 Comparable + (Cat) 형변환
            return size - o.size;                            // 음수 : this 가 앞, 0 : 같음, 양수 : this 가 뒤
        }
    }

    public static void main(String[] args) {
        System.out.println("---- (1) Comparable 이 아닌 Cat ----");
        TreeSet<Cat> cset = new TreeSet<Cat>();
        try {
            cset.add(new Cat(2));                            // 첫 번째 add 에서 바로 실행 오류
        } catch (ClassCastException e) {
            System.out.println("ClassCastException 발생");
        }

        System.out.println("---- (2) Comparable 을 구현한 Cat ----");
        TreeSet<ComparableCat> tset = new TreeSet<ComparableCat>();
        ComparableCat c = new ComparableCat(2);
        tset.add(c);
        tset.add(new ComparableCat(1));
        tset.add(new ComparableCat(3));
        tset.add(new ComparableCat(5));
        tset.add(new ComparableCat(4));
        tset.add(c);
        tset.add(new ComparableCat(2));                      // 💡 compareTo 가 0 → 같은 원소로 보고 추가하지 않는다
        Iterator<ComparableCat> iterator = tset.iterator();
        while (iterator.hasNext()) {
            System.out.print(iterator.next() + " ");
        }
        System.out.println("(size " + tset.size() + ")");
        System.out.println("first : " + tset.first() + ", last : " + tset.last());   // 💡 정렬되어 있어서 바로 꺼낸다
    }
}
