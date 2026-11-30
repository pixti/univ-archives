/**
 * [12-1 지네릭과 컬렉션1] [실습] 지네릭 스택 클래스 Stack<T> (FullException · EmptyException)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class GenericStackTest {

    static class Stack<T> {
        final int size;
        T[] items;
        int top;

        public Stack() { this(10); }

        @SuppressWarnings("unchecked")
        public Stack(int s) {
            size = s > 0 ? s : 10;
            items = (T[]) new Object[size];      // new T[size] 는 컴파일 오류 → Object 배열을 만들어 형변환
            top = -1;
        }

        public void Push(T item) {
            if (top == size - 1)
                throw new FullException("스택이 꽉 차 있습니다.");
            items[++top] = item;
        }

        public T Pop() {
            if (top == -1)
                throw new EmptyException("스택이 비어 있습니다.");
            return items[top--];
        }
    }

    static class FullException extends RuntimeException {
        public FullException() { this("스택 꽉 참"); }
        public FullException(String exception) { super(exception); }
    }

    static class EmptyException extends RuntimeException {
        public EmptyException() { this("스택 빔"); }
        public EmptyException(String exception) { super(exception); }
    }

    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<Integer>();
        stack.Push(3);
        int x = stack.Pop();
        System.out.println(x);

        Stack<String> names = new Stack<>(2);          // 💡 같은 클래스로 String 스택도 만든다
        names.Push("kim");
        names.Push("lee");
        try {
            names.Push("park");                         // 💡 크기 2 → 세 번째는 FullException
        } catch (FullException e) {
            System.out.println("FullException : " + e.getMessage());
        }
        System.out.println(names.Pop() + " " + names.Pop());   // 💡 LIFO : 나중에 넣은 것부터
        try {
            names.Pop();                                // 💡 비었는데 Pop → EmptyException
        } catch (EmptyException e) {
            System.out.println("EmptyException : " + e.getMessage());
        }
    }
}
