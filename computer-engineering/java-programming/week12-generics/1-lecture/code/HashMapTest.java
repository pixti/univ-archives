import java.util.HashMap;
import java.util.Iterator;

/**
 * [12-5 지네릭과 컬렉션5] Map 요소 추가 · 접근 · 반복 · 제거, [실습] 사용자 정의 클래스 객체(Cat)를 HashMap 키로 사용
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class HashMapTest {

    static class Cat {                                   // hashCode(), equals() 가 없는 Cat (우선순위 큐의 Cat)
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
    }

    static class HashCat {                               // hashCode(), equals() 를 재정의한 Cat
        int size;
        public HashCat(int s) { size = s; }
        public String toString() { return size + ""; }
        public int hashCode() { return size % 100; }
        public boolean equals(Object ob) {
            HashCat other = (HashCat) ob;
            return other.size == this.size ? true : false;
        }
    }

    public static void main(String[] args) {
        System.out.println("---- (1) 요소 추가 · 접근 · 반복 · 제거 ----");
        HashMap<String, String> mapH = new HashMap<String, String>();
        mapH.put("키1", "값1");
        mapH.put("키2", "값2");
        mapH.put("키3", "값3");
        String e1 = mapH.get("키1");                      // 저장된 값 조회 (지네릭이라 형변환 필요 없음)
        System.out.println("키1 → " + e1);
        mapH.put("키1", "값4");                           // 같은 키 → 값을 덮어쓴다
        System.out.println("키1 → " + mapH.get("키1"));

        Iterator<String> iterator = mapH.keySet().iterator();   // 키 iterator 얻기
        while (iterator.hasNext()) {
            String key = iterator.next();
            String value = mapH.get(key);                // 강의 코드의 mapA 는 mapH 의 오타
            System.out.println(key + " = " + value);
        }
        mapH.remove("키2");                               // 키로 제거
        System.out.println("remove(\"키2\") 후 : " + mapH);

        System.out.println("---- (2) hashCode · equals 가 없는 Cat 을 키로 ----");
        HashMap<Cat, String> map1 = new HashMap<Cat, String>();
        map1.put(new Cat(50), "1");
        map1.put(new Cat(30), "2");
        map1.put(new Cat(20), "3");
        map1.put(new Cat(60), "4");
        map1.put(new Cat(60), "4");                      // 내용은 같지만 다른 객체 → 따로 추가됨
        System.out.println("size : " + map1.size());

        System.out.println("---- (3) hashCode · equals 를 재정의한 Cat 을 키로 ----");
        HashMap<HashCat, String> map2 = new HashMap<HashCat, String>();
        map2.put(new HashCat(50), "1");
        map2.put(new HashCat(30), "2");
        map2.put(new HashCat(20), "3");
        map2.put(new HashCat(60), "4");
        map2.put(new HashCat(60), "4");                  // 내용이 같은 객체 → 한 번만 저장
        for (HashCat s : map2.keySet()) {
            System.out.println(map2.get(s));
        }
        System.out.println("size : " + map2.size());
    }
}
