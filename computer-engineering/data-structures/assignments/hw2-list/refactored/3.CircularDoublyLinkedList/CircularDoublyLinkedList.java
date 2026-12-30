public class CircularDoublyLinkedList<E extends Comparable<E>> {
    private static class Node<E> {
        private final E item;
        private Node<E> prev;
        private Node<E> next;

        public Node(E item, Node<E> prev, Node<E> next) {
            this.item = item;
            this.prev = prev;
            this.next = next;
        }

        public E getItem() {
            return item;
        }

        public Node<E> getPrev() {
            return prev;
        }

        public void setPrev(Node<E> prev) {
            this.prev = prev;
        }

        public Node<E> getNext() {
            return next;
        }

        public void setNext(Node<E> next) {
            this.next = next;
        }
    }

    private final Node<E> dummyHead;
    private int size;

    public CircularDoublyLinkedList() {
        this.dummyHead = new Node<>(null, null, null);
        this.dummyHead.setNext(dummyHead);
        this.dummyHead.setPrev(dummyHead);
        this.size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return dummyHead.getNext() == dummyHead;
    }

    public void insertAscending(E item) {
        Node<E> currNode = dummyHead.getNext();
        while (currNode != dummyHead && currNode.getItem().compareTo(item) < 0) {
            currNode = currNode.getNext();
        }
        addBetween(item, currNode.getPrev(), currNode);
    }

    public E removeAscending(E key) {
        Node<E> targetNode = findKeyNode(key);
        if (targetNode == null) {
            return null;
        }
        return removeNode(targetNode);
    }

    private void addBetween(E item, Node<E> predecessor, Node<E> successor) {
        Node<E> newNode = new Node<>(item, predecessor, successor);
        predecessor.setNext(newNode);
        successor.setPrev(newNode);
        size++;
    }

    private E removeNode(Node<E> targetNode) {
        Node<E> predecessor = targetNode.getPrev();
        Node<E> successor = targetNode.getNext();
        predecessor.setNext(successor);
        successor.setPrev(predecessor);
        targetNode.setPrev(null);
        targetNode.setNext(null);
        size--;
        return targetNode.getItem();
    }

    private Node<E> findKeyNode(E key) {
        Node<E> currNode = dummyHead.getNext();
        while (currNode != dummyHead && currNode.getItem().compareTo(key) < 0) {
            currNode = currNode.getNext();
        }
        if (currNode != dummyHead && currNode.getItem().compareTo(key) == 0) {
            return currNode;
        }
        return null;
    }

    public void forEachAscending(ItemVisitor<E> visitor) {
        for (Node<E> curr = dummyHead.getNext(); curr != dummyHead; curr = curr.getNext()) {
            visitor.visit(curr.getItem());
        }
    }

    public void forEachDescending(ItemVisitor<E> visitor) {
        for (Node<E> curr = dummyHead.getPrev(); curr != dummyHead; curr = curr.getPrev()) {
            visitor.visit(curr.getItem());
        }
    }

    public boolean forEachFromTarget(E key, ItemVisitor<E> visitor) {
        Node<E> startNode = findKeyNode(key);
        if (startNode == null) {
            return false;
        }
        visitor.visit(startNode.getItem());
        for (Node<E> curr = startNode.getNext(); curr != startNode; curr = curr.getNext()) {
            if (curr != dummyHead) {
                visitor.visit(curr.getItem());
            }
        }
        return true;
    }

    public interface ItemVisitor<E> {
        void visit(E item);
    }
}
