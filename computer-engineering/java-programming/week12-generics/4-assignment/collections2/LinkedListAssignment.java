import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * [12강 과제] 1. LinkedList 과제 (a) ~ (e) : 역순 반복(descendingIterator) · 첫/마지막 요소(getFirst/getLast)
 *                                          · 요소 확인(contains) · ArrayList로 변환 · 비었는지 확인(isEmpty/clear)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class LinkedListAssignment {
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

    // (a) LinkedList를 역순으로 반복
    static void a() {
        LinkedList<String> l_list = new LinkedList<String>();
        l_list.add("Red");
        l_list.add("Green");
        l_list.add("Black");
        l_list.add("Pink");
        l_list.add("orange");

        System.out.println("Original linked list:" + l_list);

        System.out.println("Elements in Reverse Order:");
        Iterator<String> it = l_list.descendingIterator();   // 마지막 원소부터 거꾸로 도는 Iterator
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    // (b) LinkedList에서 첫 번째와 마지막 요소 가져오기
    static void b() {
        LinkedList<String> l_list = new LinkedList<String>();
        l_list.add("Red");
        l_list.add("Green");
        l_list.add("Black");
        l_list.add("Pink");
        l_list.add("orange");

        System.out.println("Original linked list:" + l_list);

        String firstElement = l_list.getFirst();
        System.out.println("First Element is: " + firstElement);

        String lastElement = l_list.getLast();
        System.out.println("Last Element is: " + lastElement);

        LinkedList<String> empty = new LinkedList<>();                      // 💡 빈 리스트에서는?
        System.out.println("빈 리스트 peekFirst() : " + empty.peekFirst());   // null (getFirst() 는 예외)
    }

    // (c) LinkedList에 특정 요소가 존재하는지 확인
    static void c() {
        LinkedList<String> c1 = new LinkedList<String>();
        c1.add("Red");
        c1.add("Green");
        c1.add("Black");
        c1.add("White");
        c1.add("Pink");
        System.out.println("Original linked list: " + c1);

        if (c1.contains("Green")) {
            System.out.println("Color Green is present in the linked list.");
        } else {
            System.out.println("Color Green is not present in the linked list.");
        }

        if (c1.contains("Orange")) {
            System.out.println("Color Orange is present in the linked list.");
        } else {
            System.out.println("Color Orange is not present in the linked list.");
        }

        System.out.println("contains(\"green\") : " + c1.contains("green"));   // 💡 대소문자를 구분한다
    }

    // (d) 연결 리스트를 배열 리스트로 변환
    static void d() {
        LinkedList<String> linked_list = new LinkedList<String>();
        linked_list.add("Red");
        linked_list.add("Green");
        linked_list.add("Black");
        linked_list.add("White");
        linked_list.add("Pink");
        System.out.println("Original linked list: " + linked_list);

        List<String> list = new ArrayList<String>(linked_list);   // 복사 생성자로 변환
        for (String str : list) {
            System.out.println(str);
        }

        list.set(0, "Blue");                                        // 💡 변환 결과는 독립된 새 리스트
        System.out.println("ArrayList 수정 후 원본 : " + linked_list);
    }

    // (e) LinkedList가 비어 있는지 확인
    static void e() {
        LinkedList<String> c1 = new LinkedList<String>();
        c1.add("Red");
        c1.add("Green");
        c1.add("Black");
        c1.add("White");
        c1.add("Pink");
        System.out.println("Original linked list: " + c1);
        System.out.println("Check the above linked list is empty or not! " + c1.isEmpty());
        c1.clear();
        System.out.println("Linked list after remove all elements " + c1);
        System.out.println("Check the above linked list is empty or not! " + c1.isEmpty());
    }
}
