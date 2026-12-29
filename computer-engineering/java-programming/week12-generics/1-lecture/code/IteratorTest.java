import java.util.Iterator;
import java.util.Vector;

/**
 * [12-2 지네릭과 컬렉션2] [실습] 반복자(Iterator)를 이용한 데이터 순차적 접근
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class IteratorTest {
    public static void main(String[] args) {
        Vector<Double> v = new Vector<Double>();
        v.add(4.5);
        v.add(3.4);
        v.add(2.9);

        Iterator<Double> it = v.iterator();
        double sum = 0.0, d;
        while (it.hasNext()) {
            d = it.next();
            sum += d;
        }
        System.out.println(sum);

        Iterator<Double> it2 = v.iterator();            // 💡 remove() : 마지막으로 반환된 요소 제거
        while (it2.hasNext()) {
            if (it2.next() < 3.0) it2.remove();
        }
        System.out.println(v);
    }
}
