public class MyStack<E> {
    private static final int DEFAULT_CAPACITY = 4;
    private static final int GROWTH_FACTOR = 2;

    private E[] elements;
    private int topIndex;

    public MyStack() {
        this(DEFAULT_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    public MyStack(int initialCapacity) {
        elements = (E[]) new Object[initialCapacity];
        topIndex = -1;
    }

    public void push(E item) {
        if (isFull()) {
            resize(elements.length * GROWTH_FACTOR);
        }
        elements[++topIndex] = item;
    }

    public E pop() {
        if (isEmpty()) {
            return null;
        }
        E item = elements[topIndex];
        elements[topIndex--] = null;
        return item;
    }

    public E top() {
        if (isEmpty()) {
            return null;
        }
        return elements[topIndex];
    }

    public boolean isEmpty() {
        return topIndex < 0;
    }

    public int size() {
        return topIndex + 1;
    }

    @SuppressWarnings("unchecked")
    public void clear() {
        elements = (E[]) new Object[DEFAULT_CAPACITY];
        topIndex = -1;
    }

    private boolean isFull() {
        return topIndex == elements.length - 1;
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        E[] newElements = (E[]) new Object[newCapacity];
        for (int i = 0; i <= topIndex; i++) {
            newElements[i] = elements[i];
        }
        elements = newElements;
    }
}
