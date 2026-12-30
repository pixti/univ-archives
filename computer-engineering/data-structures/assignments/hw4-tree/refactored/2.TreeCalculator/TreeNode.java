public class TreeNode<E> {
    private E data;
    private TreeNode<E> left;
    private TreeNode<E> right;
    private int displayWidth;

    public TreeNode(E data) {
        this.data = data;
        this.left = null;
        this.right = null;
        this.displayWidth = 0;
    }

    public E getData() {
        return data;
    }

    public void setData(E data) {
        this.data = data;
    }

    public TreeNode<E> getLeftChild() {
        return left;
    }

    public void setLeftChild(TreeNode<E> left) {
        this.left = left;
    }

    public TreeNode<E> getRightChild() {
        return right;
    }

    public void setRightChild(TreeNode<E> right) {
        this.right = right;
    }

    public int getDisplayWidth() {
        return displayWidth;
    }

    public void setDisplayWidth(int displayWidth) {
        this.displayWidth = displayWidth;
    }
}
