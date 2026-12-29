import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * [12-5 지네릭과 컬렉션5] LinkedHashMap : 추가한 순서대로 저장, [실습] 사용자 정의 객체(Cat)를 LinkedHashMap 키로 사용
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class LinkedHashMapTest {

    static class Cat {
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
        public int hashCode() { return size % 100; }
        public boolean equals(Object ob) {
            return ob instanceof Cat other && other.size == this.size;
        }
    }

    public static void main(String[] args) {
        Map<String, String> mapL = new LinkedHashMap<String, String>();
        mapL.put("c", "3");
        mapL.put("a", "1");
        mapL.put("d", "4");
        mapL.put("b", "2");
        for (String s : mapL.keySet()) {
            System.out.println(s);                       // 넣은 순서대로 c a d b
        }

        LinkedHashMap<Cat, String> lhmap = new LinkedHashMap<Cat, String>();
        lhmap.put(new Cat(50), "Fat");
        lhmap.put(new Cat(30), "Normal");
        lhmap.put(new Cat(20), "Slim");
        lhmap.put(new Cat(60), "Big");
        Set<Cat> ks = lhmap.keySet();
        for (Cat key : ks) {
            System.out.println(key + " ==> " + lhmap.get(key));
        }
    }
}
