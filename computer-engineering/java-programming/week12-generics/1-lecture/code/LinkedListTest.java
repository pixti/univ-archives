import java.util.LinkedList;

/**
 * [12-4 지네릭과 컬렉션4] [실습] LinkedList 사용하기 : 스택(push/pop) · 큐(offer/poll) · 임의 위치 add/remove/get
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class LinkedListTest {
    public static void main(String[] args) {
        LinkedList<String> stack = new LinkedList<String>();
        stack.push("aaa");
        stack.push("bbb");
        System.out.println("Stack : " + stack);           // push 는 맨 앞에 넣는다 → [bbb, aaa]
        String s = stack.pop();                          // pop 은 맨 앞에서 꺼낸다
        System.out.println(s + "가(이) 팝업됨");
        System.out.println("Stack : " + stack);

        LinkedList<String> queue = new LinkedList<String>();
        queue.offer("ccc");                              // offer 는 맨 뒤에 넣는다
        queue.offer("ddd");
        System.out.println("Queue : " + queue);
        String ss = queue.poll();                        // poll 은 맨 앞에서 꺼낸다
        System.out.println(ss + "가(이) 반환 및 제거됨");
        System.out.println("Queue : " + queue);

        LinkedList<String> list = new LinkedList<String>();
        list.add("eee");
        list.add("fff");
        list.add(0, "ggg");
        System.out.println("List : " + list);
        String sss = list.remove(1);
        System.out.println(sss + "가(이) 제거됨");
        String t = list.get(1);
        System.out.println("인덱스 1 위치의 값은 " + t);
        System.out.println("List : " + list);

        list.addLast("hhh");                             // 💡 슬라이드 메소드 확인
        list.addFirst("iii");
        System.out.println("addFirst/addLast 후 : " + list + ", getLast() : " + list.getLast()
                + ", peek() : " + list.peek());
    }
}
