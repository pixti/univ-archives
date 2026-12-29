public class CompleteBinaryTree {
    private int[] tree;
    private int numNodes;
    private int initCounter = 1;

    public CompleteBinaryTree(int numNodes) {
        this.numNodes = numNodes;
        this.tree = new int[numNodes + 1];
    }

    public int getLeftChild(int nodeNum) {
        return nodeNum * 2;
    }

    public int getRightChild(int nodeNum) {
        return nodeNum * 2 + 1;
    }

    public void fillValues(int nodeNum) {
        if (nodeNum > numNodes) return;

        tree[nodeNum] = initCounter++;
        fillValues(getLeftChild(nodeNum));
        fillValues(getRightChild(nodeNum));
    }

    public void preorder(int nodeNum) {
        if (nodeNum > numNodes) return;

        System.out.print(Base36Converter.toBase36(tree[nodeNum]) + " ");
        preorder(getLeftChild(nodeNum));
        preorder(getRightChild(nodeNum));
    }

    public void inorder(int nodeNum) {
        if (nodeNum > numNodes) return;

        inorder(getLeftChild(nodeNum));
        System.out.print(Base36Converter.toBase36(tree[nodeNum]) + " ");
        inorder(getRightChild(nodeNum));
    }

    public void postorder(int nodeNum) {
        if (nodeNum > numNodes) return;

        postorder(getLeftChild(nodeNum));
        postorder(getRightChild(nodeNum));
        System.out.print(Base36Converter.toBase36(tree[nodeNum]) + " ");
    }

    public void levelOrder() {
        CircularQueue queue = new CircularQueue();

        queue.enqueue(1);

        while (!queue.isEmpty()) {
            int currentIdx = queue.dequeue();
            System.out.print(Base36Converter.toBase36(tree[currentIdx]) + " ");

            int left = getLeftChild(currentIdx);
            int right = getRightChild(currentIdx);

            if (left <= numNodes) {
                queue.enqueue(left);
            }
            if (right <= numNodes) {
                queue.enqueue(right);
            }
        }
    }
}