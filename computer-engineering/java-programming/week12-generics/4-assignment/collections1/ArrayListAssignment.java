import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * [12강 과제] 4. ArrayList 과제 (a) ~ (f) : 검색(get) · 수정(set) · 삭제(remove) · 정렬(sort) · 일부 추출(subList) · 결합(addAll)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ArrayListAssignment {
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
        System.out.println("===== (f) =====");
        f();
    }

    // 문제마다 같은 5개 색으로 시작한다
    static List<String> colors() {
        List<String> list = new ArrayList<>();
        list.add("Red");
        list.add("Green");
        list.add("Orange");
        list.add("White");
        list.add("Black");
        return list;
    }

    // (a) 지정된 인덱스에 있는 요소 검색
    static void a() {
        List<String> list = colors();
        System.out.println(list);

        String first = list.get(0);
        System.out.println("First element: " + first);

        String third = list.get(2);
        System.out.println("Third element: " + third);

        System.out.println("indexOf(\"White\") : " + list.indexOf("White"));   // 💡 반대로 값 → 인덱스
    }

    // (b) 주어진 요소로 배열 요소 업데이트
    static void b() {
        List<String> list = colors();
        System.out.println(list);

        String old = list.set(2, "Yellow");              // set() 은 바뀌기 전 값을 돌려준다
        System.out.println(list);

        System.out.println("set() 의 반환값 : " + old);   // 💡 확인용
    }

    // (c) 배열 목록에서 세 번째 요소 제거
    static void c() {
        List<String> list = colors();
        System.out.println(list);

        list.remove(2);                                   // 인덱스 2 = 세 번째 요소
        System.out.println("After removing third element from the list:");
        System.out.println(list);

        List<Integer> nums = new ArrayList<>(List.of(10, 20, 30, 2));   // 💡 Integer 리스트의 함정
        nums.remove(2);                                   // int → 인덱스 2(30) 삭제
        nums.remove(Integer.valueOf(2));                  // 객체 → 값 2 삭제
        System.out.println("Integer 리스트 : " + nums);
    }

    // (d) ArrayList 정렬
    static void d() {
        List<String> list = colors();
        System.out.println("List before sort: " + list);

        Collections.sort(list);
        System.out.println("List after sort: " + list);

        Collections.sort(list, Collections.reverseOrder());               // 💡 내림차순
        System.out.println("내림차순 : " + list);
    }

    // (e) 배열 목록의 일부 추출
    static void e() {
        List<String> list = colors();
        System.out.println("Original list: " + list);

        List<String> sub = list.subList(0, 3);            // 시작 포함, 끝 미포함 → 인덱스 0, 1, 2
        System.out.println("List of first three elements: " + sub);

        sub.set(0, "Pink");                               // 💡 subList 는 원본의 "창(view)"
        System.out.println("sub.set(0, \"Pink\") 후 원본 : " + list);
    }

    // (f) 두 개의 배열 목록 결합
    static void f() {
        List<String> list1 = new ArrayList<>();
        list1.add("Red");
        list1.add("Green");
        list1.add("Black");
        list1.add("White");
        list1.add("Pink");
        System.out.println("List of first array: " + list1);

        List<String> list2 = new ArrayList<>();
        list2.add("Red");
        list2.add("Green");
        list2.add("Black");
        list2.add("Pink");
        System.out.println("List of second array: " + list2);

        List<String> newList = new ArrayList<>();
        newList.addAll(list1);
        newList.addAll(list2);
        System.out.println("New array: " + newList);

        Set<String> union = new LinkedHashSet<>(list1);   // 💡 중복 없이 합치려면 Set
        union.addAll(list2);
        System.out.println("LinkedHashSet 으로 합치기 : " + union);
    }
}
