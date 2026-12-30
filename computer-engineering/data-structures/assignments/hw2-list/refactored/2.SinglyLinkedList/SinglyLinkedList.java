public class SinglyLinkedList<E extends Comparable<E>> {
    private static class Node<E> {
        private final E item;
        private Node<E> next;

        public Node(E item, Node<E> next) {
            this.item = item;
            this.next = next;
        }

        public E getItem() {
            return item;
        }

        public Node<E> getNext() {
            return next;
        }

        public void setNext(Node<E> next) {
            this.next = next;
        }
    }

    private Node<E> head;
    private int size;

    public SinglyLinkedList() {
        this.head = null;
        this.size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public void addFirst(E item) {
        head = new Node<>(item, head);
        size++;
    }

    public void insertAscending(E item) {
        if (head == null || head.getItem().compareTo(item) > 0) {
            addFirst(item);
            return;
        }
        Node<E> prevNode = head;
        while (prevNode.getNext() != null
                && prevNode.getNext().getItem().compareTo(item) < 0) {
            prevNode = prevNode.getNext();
        }
        prevNode.setNext(new Node<>(item, prevNode.getNext()));
        size++;
    }

    public E findAscending(E key) {
        Node<E> currNode = head;
        while (currNode != null && currNode.getItem().compareTo(key) < 0) {
            currNode = currNode.getNext();
        }
        if (currNode != null && currNode.getItem().compareTo(key) == 0) {
            return currNode.getItem();
        }
        return null;
    }

    public E removeAscending(E key) {
        if (head == null) {
            return null;
        }
        int headCompare = head.getItem().compareTo(key);
        if (headCompare > 0) {
            return null;
        }
        if (headCompare == 0) {
            Node<E> removed = head;
            head = head.getNext();
            removed.setNext(null);
            size--;
            return removed.getItem();
        }

        Node<E> prevNode = head;
        while (prevNode.getNext() != null
                && prevNode.getNext().getItem().compareTo(key) < 0) {
            prevNode = prevNode.getNext();
        }
        Node<E> targetNode = prevNode.getNext();
        if (targetNode != null && targetNode.getItem().compareTo(key) == 0) {
            prevNode.setNext(targetNode.getNext());
            targetNode.setNext(null);
            size--;
            return targetNode.getItem();
        }
        return null;
    }

    public String join(String delimiter) {
        if (head == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(head.getItem().toString());
        for (Node<E> curr = head.getNext(); curr != null; curr = curr.getNext()) {
            sb.append(delimiter).append(curr.getItem().toString());
        }
        return sb.toString();
    }

    public void forEach(ItemVisitor<E> visitor) {
        for (Node<E> curr = head; curr != null; curr = curr.getNext()) {
            visitor.visit(curr.getItem());
        }
    }

    public interface ItemVisitor<E> {
        void visit(E item);
    }
}
