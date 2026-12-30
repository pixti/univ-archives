public class MyQueue<E> {
    private static final int DEFAULT_CAPACITY = 4;
    private static final int GROWTH_FACTOR = 2;

    private E[] elements;
    private int front;
    private int rear;
    private int count;

    public MyQueue() {
        this(DEFAULT_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    public MyQueue(int initialCapacity) {
        elements = (E[]) new Object[initialCapacity];
        front = 0;
        rear = 0;
        count = 0;
    }

    public void enqueue(E item) {
        if (isFull()) {
            resize(elements.length * GROWTH_FACTOR);
        }
        rear = (rear + 1) % elements.length;
        elements[rear] = item;
        count++;
    }

    public E dequeue() {
        if (isEmpty()) {
            return null;
        }
        front = (front + 1) % elements.length;
        E item = elements[front];
        elements[front] = null;
        count--;
        return item;
    }

    public E front() {
        if (isEmpty()) {
            return null;
        }
        return elements[(front + 1) % elements.length];
    }

    public boolean isEmpty() {
        return front == rear;
    }

    public int size() {
        return count;
    }

    @SuppressWarnings("unchecked")
    public void clear() {
        elements = (E[]) new Object[DEFAULT_CAPACITY];
        front = 0;
        rear = 0;
        count = 0;
    }

    private boolean isFull() {
        return (rear + 1) % elements.length == front;
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        E[] newElements = (E[]) new Object[newCapacity];
        int oldCapacity = elements.length;
        for (int i = 0; i < count; i++) {
            newElements[i] = elements[(front + 1 + i) % oldCapacity];
        }
        elements = newElements;
        front = newCapacity - 1;
        rear = count - 1;
    }
}
