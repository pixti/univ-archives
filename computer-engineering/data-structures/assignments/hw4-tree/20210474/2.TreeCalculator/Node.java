public class Node {
    private Token token;
    private Node left;
    private Node right;
    private int value;

    public Node(Token token) {
        this.token = token;
        this.left = null;
        this.right = null;
    }


    public Token getToken() {
        return token;
    }

    public Node getLeftChild() {
        return left;
    }

    public void setLeftChild(Node left) {
        this.left = left;
    }

    public Node getRightChild() {
        return right;
    }

    public void setRightChild(Node right) {
        this.right = right;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}