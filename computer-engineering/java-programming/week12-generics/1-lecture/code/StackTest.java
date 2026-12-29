import java.util.Stack;

/**
 * [12-3 지네릭과 컬렉션3] [실습] java.util.Stack 예 : push · peek · pop · empty · search
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class StackTest {
    public static void main(String[] args) {
        Stack<String> st = new Stack<String>();          // 강의 코드는 raw 타입 Stack + (String) 형변환
        st.push("사랑");
        String e = st.peek();                            // 최상위 요소 반환, 제거하지 않음
        if (st.empty())
            System.out.println(e + "가 peek된 후 스택이 비었습니다.");
        e = st.pop();                                    // 최상위 요소 반환하면서 제거
        if (st.empty())
            System.out.println(e + "가 pop된 후 스택이 비었습니다.");
        st.push("온유");
        st.push("충성");
        System.out.println(st.search("충성"));           // 최상위로부터의 위치 (1부터 시작)
        System.out.println(st.search("온유"));
        System.out.println(st.search("사랑"));           // 💡 없으면 -1
        System.out.println(st);                          // 💡 Vector 를 상속해서 [바닥, ..., 꼭대기] 순서로 출력
    }
}
