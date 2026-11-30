import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * [12강 실습] 1. LinkedList 실습 (a) ~ (d) : 반복 · 지정 위치부터 반복(listIterator) · 처음/끝/중간 삽입 · 첫 요소 조회(peekFirst)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class LinkedListPractice {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
    }

    // (a) LinkedList 를 생성하고 색상을 추가한 후 모든 요소를 반복
    static void a() {
        LinkedList<String> l_list = new LinkedList<String>();   // 빈 연결 리스트 (first = null, last = null)

        l_list.add("Red");                           // 맨 끝(last)에 새 노드를 연결
        l_list.add("Green");
        l_list.add("Black");
        l_list.add("White");
        l_list.add("Pink");

        for (String element : l_list) {              // 방법 1 : for-each (다음 노드의 참조를 따라감)
            System.out.println(element);
        }

        System.out.println("-- Iterator --");       // 방법 2 : Iterator
        Iterator<String> it = l_list.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    // (b) 지정된 위치에서부터 LinkedList 의 모든 요소를 반복
    static void b() {
        LinkedList<String> l_list = new LinkedList<String>();
        l_list.add("Red");
        l_list.add("Green");
        l_list.add("Black");
        l_list.add("White");
        l_list.add("Pink");

        // set Iterator at specified index
        Iterator<String> p = l_list.listIterator(1);   // 인덱스 1 직전에 커서를 놓은 반복자 (ListIterator → Iterator 업캐스팅)

        // print list from second position
        while (p.hasNext()) {
            System.out.println(p.next());
        }

        System.out.println("-- 역순 (ListIterator.previous) --");   // 💡 ListIterator 는 뒤로도 이동할 수 있다
        ListIterator<String> back = l_list.listIterator(l_list.size());
        while (back.hasPrevious()) {
            System.out.print(back.previous() + " ");
        }
        System.out.println();
    }

    // (c) LinkedList 의 첫 번째 위치와 마지막 위치(그리고 두 번째 위치)에 요소를 삽입
    static void c() {
        LinkedList<String> l_list = new LinkedList<String>();
        l_list.add("Red");
        l_list.add("Green");
        l_list.add("Black");
        System.out.println("Original linked list:" + l_list);

        // Add an element at the beginning
        l_list.addFirst("White");

        // Add an element at the end of list
        l_list.addLast("Pink");
        System.out.println("After adding at the first and the last : " + l_list);

        // Add an element at the specified position
        l_list.add(1, "Yellow");
        System.out.println("After adding at the second : " + l_list);

        System.out.println("offerFirst(\"Blue\") : " + l_list.offerFirst("Blue") + " → " + l_list);   // 💡 확인용
    }

    // (d) LinkedList 의 첫 번째 요소를 검색하지만 제거하지는 않기
    static void d() {
        LinkedList<String> c1 = new LinkedList<String>();
        c1.add("Red");
        c1.add("Green");
        c1.add("Black");
        c1.add("White");
        c1.add("Pink");
        System.out.println("Original linked list: " + c1);

        // Retrieve but does not remove, the first element of a linked list
        String x = c1.peekFirst();
        System.out.println("First element in the list: " + x);
        System.out.println("Original linked list: " + c1);

        String y = c1.pollFirst();                   // 💡 비교 : poll 은 꺼내면서 삭제한다
        System.out.println("pollFirst() : " + y + " → " + c1);

        LinkedList<String> empty = new LinkedList<>();   // 💡 빈 리스트에서의 차이
        System.out.println("빈 리스트 peekFirst() : " + empty.peekFirst());
        try {
            empty.getFirst();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("빈 리스트 getFirst() : " + e.getClass().getSimpleName());
        }
    }
}
