/**
 * BinaryTree<E>를 상속한 제네릭 이진 검색 트리(BST).
 * Java Comparable<E>.compareTo()를 이용해 대소 관계를 판별한다.
 * (예: String에서 "X"에 대해 "A"는 왼쪽, "a"는 오른쪽)
 */
public class BinarySearchTree<E extends Comparable<E>> extends BinaryTree<E> {
    private int numNodes;

    public BinarySearchTree() {
        super();
        this.numNodes = 0;
    }

    public int size() {
        return numNodes;
    }

    /**
     * 키를 삽입한다. 이미 동일한 키가 존재하면 중복 삽입하지 않는다.
     */
    public void insert(E key) {
        if (key == null) {
            throw new IllegalArgumentException("null 키는 삽입할 수 없습니다.");
        }
        setRoot(insertRecursive(getRoot(), key));
    }

    private TreeNode<E> insertRecursive(TreeNode<E> node, E key) {
        if (node == null) {
            numNodes++;
            return new TreeNode<>(key);
        }
        int cmp = key.compareTo(node.getData());
        if (cmp < 0) {
            node.setLeftChild(insertRecursive(node.getLeftChild(), key));
        } else if (cmp > 0) {
            node.setRightChild(insertRecursive(node.getRightChild(), key));
        }
        // cmp == 0인 중복 키는 무시하여 BST 유일성 유지
        return node;
    }

    public boolean contains(E key) {
        if (key == null) {
            return false;
        }
        return containsRecursive(getRoot(), key);
    }

    private boolean containsRecursive(TreeNode<E> node, E key) {
        if (node == null) {
            return false;
        }
        int cmp = key.compareTo(node.getData());
        if (cmp < 0) {
            return containsRecursive(node.getLeftChild(), key);
        } else if (cmp > 0) {
            return containsRecursive(node.getRightChild(), key);
        }
        return true;
    }
}
