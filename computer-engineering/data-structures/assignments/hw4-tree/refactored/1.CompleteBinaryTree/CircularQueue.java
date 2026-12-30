public class CircularQueue<E> {
    private static final int DEFAULT_CAPACITY = 4;

    private Object[] data;
    private int front;
    private int rear;

    public CircularQueue() {
        this(DEFAULT_CAPACITY);
    }

    public CircularQueue(int initialCapacity) {
        if (initialCapacity < 2) {
            throw new IllegalArgumentException("원형 큐의 초기 크기는 2 이상이어야 합니다: " + initialCapacity);
        }
        this.data = new Object[initialCapacity];
        this.front = 0;
        this.rear = 0;
    }

    public boolean isEmpty() {
        return front == rear;
    }

    public boolean isFull() {
        return (rear + 1) % data.length == front;
    }

    public void enqueue(E item) {
        if (isFull()) {
            resize();
        }
        rear = (rear + 1) % data.length;
        data[rear] = item;
    }

    @SuppressWarnings("unchecked")
    public E dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("큐가 비어 있습니다.");
        }
        front = (front + 1) % data.length;
        E item = (E) data[front];
        data[front] = null;
        return item;
    }

    private void resize() {
        int newCapacity = data.length * 2;
        Object[] newData = new Object[newCapacity];

        int idx = 1;
        while (!isEmpty()) {
            newData[idx++] = dequeue();
        }
        this.data = newData;
        this.front = 0;
        this.rear = idx - 1;
    }
}
