public class MyStack<E> {
    private static final int DEFAULT_CAPACITY = 4;

    private Object[] data;
    private int top;

    public MyStack() {
        this(DEFAULT_CAPACITY);
    }

    public MyStack(int initialCapacity) {
        if (initialCapacity < 1) {
            throw new IllegalArgumentException("스택 초기 용량은 1 이상이어야 합니다: " + initialCapacity);
        }
        this.data = new Object[initialCapacity];
        this.top = -1;
    }

    public void push(E item) {
        if (top == data.length - 1) {
            resize();
        }
        data[++top] = item;
    }

    @SuppressWarnings("unchecked")
    public E pop() {
        if (isEmpty()) {
            throw new IllegalStateException("스택이 비어 있습니다.");
        }
        E item = (E) data[top];
        data[top--] = null;
        return item;
    }

    @SuppressWarnings("unchecked")
    public E peek() {
        if (isEmpty()) {
            throw new IllegalStateException("스택이 비어 있습니다.");
        }
        return (E) data[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public int size() {
        return top + 1;
    }

    private void resize() {
        Object[] newData = new Object[data.length * 2];
        for (int i = 0; i <= top; i++) {
            newData[i] = data[i];
        }
        this.data = newData;
    }
}
