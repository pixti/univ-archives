import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;

/**
 * [12강 실습] 4. HashSet 실습 (a) ~ (e) : 추가 · 반복 · 크기 · 비우기 · 비었는지 검사
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class HashSetPractice {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
        System.out.println("===== (e) =====");
        e();
        System.out.println("===== 출력 순서 비교 =====");
        compareOrder();
    }

    // (a) 해시 세트를 생성하고 색상(문자열)들을 하나씩 추가하고 인쇄
    static void a() {
        HashSet<String> hset = new HashSet<String>();

        hset.add("Red");
        hset.add("White");
        hset.add("Pink");
        hset.add("Yellow");
        hset.add("Black");
        hset.add("Green");

        System.out.println("The Hash Set: " + hset);
    }

    // (b) 해시 세트의 모든 요소를 반복
    static void b() {
        HashSet<String> hset = new HashSet<String>();
        hset.add("Red");    hset.add("White"); hset.add("Pink");
        hset.add("Yellow"); hset.add("Black"); hset.add("Green");

        Iterator<String> it = hset.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    // (c) 해시 세트의 요소 수를 가져오기
    static void c() {
        HashSet<String> hset = new HashSet<String>();
        hset.add("Red");    hset.add("White"); hset.add("Pink");
        hset.add("Yellow"); hset.add("Black"); hset.add("Green");

        System.out.println("Original Hash Set: " + hset);
        System.out.println("Size of the Hash Set: " + hset.size());
    }

    // (d) 해시 세트를 비우기
    static void d() {
        HashSet<String> hset = new HashSet<String>();
        hset.add("Red");    hset.add("White"); hset.add("Pink");
        hset.add("Yellow"); hset.add("Black"); hset.add("Green");

        System.out.println("Original Hash Set: " + hset);
        hset.clear();
        System.out.println("Hash Set after removing all the elements " + hset);
    }

    // (e) 해시 세트가 비어 있는지 여부를 테스트
    static void e() {
        HashSet<String> hset = new HashSet<String>();
        hset.add("Red");    hset.add("White"); hset.add("Pink");
        hset.add("Yellow"); hset.add("Black"); hset.add("Green");

        System.out.println("Original Hash Set: " + hset);
        System.out.println("Checking the above array list is empty or not! " + hset.isEmpty());   // "array list" 는 문제 원문의 오타

        System.out.println("Remove all the elements from a Hash Set: ");
        hset.clear();
        System.out.println("Hash Set after removing all the elements " + hset);
        System.out.println("isEmpty() : " + hset.isEmpty());                // 💡 확인용
    }

    // 💡 확인용 : 같은 단어를 세 가지 Set 에 넣으면 순서가 다르다
    static void compareOrder() {
        List<String> words = List.of("Banana", "Apple", "Cherry", "Kiwi");
        System.out.println("넣은 순서     : " + words);
        System.out.println("HashSet       : " + new HashSet<>(words) + "   ← 해시값 순서 (예측 불가)");
        System.out.println("LinkedHashSet : " + new LinkedHashSet<>(words) + "   ← 넣은 순서 유지");
        System.out.println("TreeSet       : " + new TreeSet<>(words) + "   ← 정렬된 순서 (사전순)");

        HashSet<String> hset = new HashSet<>();
        System.out.println("add(\"Red\") : " + hset.add("Red") + ", 한 번 더 add(\"Red\") : " + hset.add("Red") + ", size() : " + hset.size());
    }
}
