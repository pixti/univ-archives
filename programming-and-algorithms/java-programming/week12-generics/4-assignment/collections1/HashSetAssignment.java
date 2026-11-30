import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.TreeSet;

/**
 * [12강 과제] 3. HashSet 과제 (a) ~ (e) : 복제(clone) · 배열로 변환(toArray) · 비교(contains) · 교집합(retainAll) · 모두 제거(clear)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class HashSetAssignment {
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
    }

    // (a) 해시 세트를 다른 해시 세트로 복제
    static void a() {
        HashSet<String> hSet = new HashSet<>();
        hSet.add("Red");
        hSet.add("Green");
        hSet.add("Black");
        hSet.add("White");
        hSet.add("Pink");
        hSet.add("Yellow");

        System.out.println("Original Hash Set: " + hSet);

        @SuppressWarnings("unchecked")
        HashSet<String> clonedSet = (HashSet<String>) hSet.clone();   // clone() 은 Object 를 반환 → 형변환

        System.out.println("Cloned Hash Set: " + clonedSet);

        System.out.println("hSet == clonedSet : " + (hSet == clonedSet) + ", equals : " + hSet.equals(clonedSet));   // 💡 확인용
        HashSet<String> copy1 = new HashSet<>(hSet);                   // 💡 다른 방법 : 복사 생성자
        System.out.println("복사 생성자 : " + copy1);
    }

    // (b) 해시 세트를 배열로 변환
    static void b() {
        HashSet<String> hSet = new HashSet<>();
        hSet.add("Red");
        hSet.add("Green");
        hSet.add("Black");
        hSet.add("White");
        hSet.add("Pink");
        hSet.add("Yellow");

        System.out.println("Original Hash Set: " + hSet);

        String[] arr = new String[hSet.size()];      // 크기에 맞는 배열을 미리 만들어 전달
        hSet.toArray(arr);

        System.out.println("Array elements: ");
        for (String element : arr) {
            System.out.println(element);
        }

        String[] arr2 = hSet.toArray(new String[0]);  // 💡 다른 방법 : 빈 배열을 넘기고 반환값을 받음
        System.out.println("Arrays.toString : " + Arrays.toString(arr2));
    }

    // (c) 두 해시 세트를 비교
    static void c() {
        HashSet<String> hSet1 = new HashSet<>();
        hSet1.add("Red");
        hSet1.add("Green");
        hSet1.add("Black");
        hSet1.add("White");
        System.out.println("First Hash Set: " + hSet1);

        HashSet<String> hSet2 = new HashSet<>();
        hSet2.add("Red");
        hSet2.add("Pink");
        hSet2.add("Black");
        hSet2.add("Orange");
        System.out.println("Second Hash Set: " + hSet2);

        for (String element : hSet1) {
            System.out.println(hSet2.contains(element) ? "Yes" : "No");
        }

        System.out.println("LinkedHashSet : " + new LinkedHashSet<>(java.util.List.of("Red", "Green", "Black", "White")));   // 💡 넣은 순서 유지
        System.out.println("TreeSet       : " + new TreeSet<>(hSet1));                                                       // 💡 정렬된 순서
    }

    // (d) 두 세트를 비교하고 동일한 요소를 유지
    static void d() {
        HashSet<String> hSet1 = new HashSet<>();
        hSet1.add("Red");
        hSet1.add("Green");
        hSet1.add("Black");
        hSet1.add("White");
        System.out.println("Frist HashSet content: " + hSet1);        // "Frist" 는 문제 원문의 오타

        HashSet<String> hSet2 = new HashSet<>();
        hSet2.add("Red");
        hSet2.add("Pink");
        hSet2.add("Black");
        hSet2.add("Orange");
        System.out.println("Second HashSet content: " + hSet2);

        HashSet<String> original = new HashSet<>(hSet1);              // 💡 확인용 : 원본을 남겨 둔다

        hSet1.retainAll(hSet2);                                       // hSet1 에 교집합만 남긴다 (hSet1 이 바뀜)
        System.out.println("Common content: ");
        System.out.println(hSet1);

        HashSet<String> union = new HashSet<>(original);              // 💡 합집합 · 차집합
        union.addAll(hSet2);
        HashSet<String> diff = new HashSet<>(original);
        diff.removeAll(hSet2);
        System.out.println("합집합 : " + union + ", 차집합 : " + diff);
    }

    // (e) 해시 세트에서 모든 요소를 제거
    static void e() {
        HashSet<String> hSet = new HashSet<>();
        hSet.add("Red");
        hSet.add("Green");
        hSet.add("Black");
        hSet.add("White");
        System.out.println("Original hash set contains: " + hSet);

        hSet.clear();
        System.out.println("After removing: " + hSet);
        System.out.println("size() : " + hSet.size() + ", isEmpty() : " + hSet.isEmpty());   // 💡 확인용
    }
}
