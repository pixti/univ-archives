import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * [12-5 지네릭과 컬렉션5] TreeMap : 키 순서로 저장, [실습] 사용자 정의 클래스 객체(Cat)를 TreeMap 키로 사용
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class TreeMapTest {

    static class Cat implements Comparable<Cat> {        // TreeMap 의 키는 순서를 정할 수 있어야 한다
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
        @Override
        public int compareTo(Cat o) { return size - o.size; }
    }

    public static void main(String[] args) {
        Map<String, String> mapT = new TreeMap<String, String>();   // 강의 코드는 raw 타입 Map → for (String s : ...) 가 컴파일 오류
        mapT.put("c", "3");
        mapT.put("a", "1");
        mapT.put("d", "4");
        mapT.put("b", "2");
        for (String s : mapT.keySet()) {
            System.out.println(s);                       // 넣은 순서와 상관없이 a b c d
        }

        TreeMap<Cat, String> trmap = new TreeMap<Cat, String>();
        trmap.put(new Cat(50), "Fat");
        trmap.put(new Cat(30), "Normal");
        trmap.put(new Cat(20), "Slim");
        trmap.put(new Cat(60), "Big");
        Set<Cat> ks = trmap.keySet();
        for (Cat key : ks) {
            System.out.println(key + " ==> " + trmap.get(key));
        }
        System.out.println("firstKey : " + trmap.firstKey() + ", lastKey : " + trmap.lastKey());   // 💡 정렬된 Map 의 메소드
    }
}
