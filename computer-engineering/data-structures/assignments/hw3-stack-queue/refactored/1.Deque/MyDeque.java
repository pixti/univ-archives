public class MyDeque<E> {
    private static class Node<E> {
        private final E item;
        private Node<E> prev;
        private Node<E> next;

        private Node(E item, Node<E> prev, Node<E> next) {
            this.item = item;
            this.prev = prev;
            this.next = next;
        }
    }

    private Node<E> front;
    private Node<E> rear;
    private int size;

    public MyDeque() {
        front = null;
        rear = null;
        size = 0;
    }

    public void addFirst(E item) {
        Node<E> newNode = new Node<>(item, null, front);
        if (isEmpty()) {
            front = rear = newNode;
        } else {
            front.prev = newNode;
            front = newNode;
        }
        size++;
    }

    public void addLast(E item) {
        Node<E> newNode = new Node<>(item, rear, null);
        if (isEmpty()) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public E removeFirst() {
        if (isEmpty()) {
            return null;
        }
        E removed = front.item;
        if (front == rear) {
            front = rear = null;
        } else {
            front = front.next;
            front.prev = null;
        }
        size--;
        return removed;
    }

    public E removeLast() {
        if (isEmpty()) {
            return null;
        }
        E removed = rear.item;
        if (front == rear) {
            front = rear = null;
        } else {
            rear = rear.prev;
            rear.next = null;
        }
        size--;
        return removed;
    }

    public E first() {
        return isEmpty() ? null : front.item;
    }

    public E last() {
        return isEmpty() ? null : rear.item;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }
}
