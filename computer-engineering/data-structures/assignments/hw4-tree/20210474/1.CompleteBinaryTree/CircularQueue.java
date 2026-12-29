public class CircularQueue {
    private int[] arr;
    private int front;
    private int rear;
    private int capacity;

    public CircularQueue() {
        this.capacity = 4;
        this.arr = new int[capacity];
        this.front = 0;
        this.rear = 0;
    }

    public boolean isEmpty() {
        if (front == rear) {
            return true;
        } else {
            return false;
        }
    }

    public boolean isFull() {
        if ((rear + 1) % capacity == front) {
            return true;
        } else {
            return false;
        }
    }

    public void enqueue(int item) {
        if (isFull()) {
            resize();
        }
        rear = (rear + 1) % capacity;
        arr[rear] = item;
    }

    public int dequeue() {
        if (isEmpty()) {
            return -1;
        }
        front = (front + 1) % capacity;
        return arr[front];
    }

    private void resize() {
        int newCapacity = capacity * 2;
        int[] newArr = new int[newCapacity];

        int i = 1;
        while (!isEmpty()) {
            newArr[i++] = dequeue();
        }

        this.arr = newArr;
        this.front = 0;
        this.rear = i - 1;
        this.capacity = newCapacity;
    }
}