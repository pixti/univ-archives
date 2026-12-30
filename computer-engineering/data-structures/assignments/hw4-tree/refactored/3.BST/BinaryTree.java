/**
 * 레퍼런스 기반 이진 트리의 공통 베이스 클래스 (2.TreeCalculator와 동일한 상속 설계).
 * BinarySearchTree<E>가 이 클래스를 상속해 순회 및 트리 출력(toTreeString)을 그대로 재사용한다.
 */
public class BinaryTree<E> {
    private static final int SIBLING_GAP = 2;
    private static final int MIN_BRANCH_SPAN = 3;
    private static final String EMPTY_CHILD_MARK = "$";

    private TreeNode<E> root;

    public BinaryTree() {
        this.root = null;
    }

    public BinaryTree(TreeNode<E> root) {
        this.root = root;
    }

    protected TreeNode<E> getRoot() {
        return root;
    }

    protected void setRoot(TreeNode<E> root) {
        this.root = root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    protected String formatTraversalData(E data) {
        return String.valueOf(data);
    }

    protected String formatTreeLabel(E data) {
        return String.valueOf(data);
    }

    public String toPreorderString() {
        StringBuilder sb = new StringBuilder();
        appendPreorder(root, sb);
        return sb.toString();
    }

    private void appendPreorder(TreeNode<E> node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        appendToken(sb, formatTraversalData(node.getData()));
        appendPreorder(node.getLeftChild(), sb);
        appendPreorder(node.getRightChild(), sb);
    }

    public String toInorderString() {
        StringBuilder sb = new StringBuilder();
        appendInorder(root, sb);
        return sb.toString();
    }

    private void appendInorder(TreeNode<E> node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        appendInorder(node.getLeftChild(), sb);
        appendToken(sb, formatTraversalData(node.getData()));
        appendInorder(node.getRightChild(), sb);
    }

    public String toPostorderString() {
        StringBuilder sb = new StringBuilder();
        appendPostorder(root, sb);
        return sb.toString();
    }

    private void appendPostorder(TreeNode<E> node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        appendPostorder(node.getLeftChild(), sb);
        appendPostorder(node.getRightChild(), sb);
        appendToken(sb, formatTraversalData(node.getData()));
    }

    public String toLevelOrderString() {
        if (root == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        CircularQueue<TreeNode<E>> queue = new CircularQueue<>();
        queue.enqueue(root);

        while (!queue.isEmpty()) {
            TreeNode<E> current = queue.dequeue();
            appendToken(sb, formatTraversalData(current.getData()));

            if (current.getLeftChild() != null) {
                queue.enqueue(current.getLeftChild());
            }
            if (current.getRightChild() != null) {
                queue.enqueue(current.getRightChild());
            }
        }
        return sb.toString();
    }

    /**
     * Postorder로 각 노드의 displayWidth를 미리 계산한 뒤,
     * 다양한 길이의 문자열 키를 겹침 없이 "+-----+" 박스 형식으로 출력한다.
     * 한쪽 자식이 비어 있으면 "$"로 표시한다.
     */
    public String toTreeString() {
        if (root == null) {
            return "(empty tree)";
        }
        int totalWidth = computeWidthPostorder(root);
        int height = computeHeight(root);

        int rows = height * 2 - 1;
        char[][] canvas = new char[rows][totalWidth];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < totalWidth; c++) {
                canvas[r][c] = ' ';
            }
        }

        renderNode(root, 0, 0, canvas);

        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            int end = totalWidth - 1;
            while (end >= 0 && canvas[r][end] == ' ') {
                end--;
            }
            for (int c = 0; c <= end; c++) {
                sb.append(canvas[r][c]);
            }
            if (r < rows - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    private int computeHeight(TreeNode<E> node) {
        if (node == null) {
            return 0;
        }
        return Math.max(computeHeight(node.getLeftChild()), computeHeight(node.getRightChild())) + 1;
    }

    private int computeWidthPostorder(TreeNode<E> node) {
        if (node == null) {
            return 0;
        }
        TreeNode<E> left = node.getLeftChild();
        TreeNode<E> right = node.getRightChild();
        int labelLen = formatTreeLabel(node.getData()).length();

        if (left == null && right == null) {
            node.setDisplayWidth(labelLen);
            return labelLen;
        }

        int leftW = (left != null) ? computeWidthPostorder(left) : EMPTY_CHILD_MARK.length();
        int rightW = (right != null) ? computeWidthPostorder(right) : EMPTY_CHILD_MARK.length();
        int branchSpan = Math.max(leftW + SIBLING_GAP, MIN_BRANCH_SPAN);
        int totalW = Math.max(labelLen, branchSpan + rightW);
        node.setDisplayWidth(totalW);
        return totalW;
    }

    private void renderNode(TreeNode<E> node, int depth, int col, char[][] canvas) {
        if (node == null) {
            return;
        }
        writeText(canvas, depth * 2, col, formatTreeLabel(node.getData()));

        TreeNode<E> left = node.getLeftChild();
        TreeNode<E> right = node.getRightChild();
        if (left == null && right == null) {
            return;
        }

        int leftW = (left != null) ? left.getDisplayWidth() : EMPTY_CHILD_MARK.length();
        int rightCol = col + Math.max(leftW + SIBLING_GAP, MIN_BRANCH_SPAN);

        int branchRow = depth * 2 + 1;
        canvas[branchRow][col] = '+';
        for (int c = col + 1; c < rightCol; c++) {
            canvas[branchRow][c] = '-';
        }
        canvas[branchRow][rightCol] = '+';

        if (left != null) {
            renderNode(left, depth + 1, col, canvas);
        } else {
            writeText(canvas, (depth + 1) * 2, col, EMPTY_CHILD_MARK);
        }

        if (right != null) {
            renderNode(right, depth + 1, rightCol, canvas);
        } else {
            writeText(canvas, (depth + 1) * 2, rightCol, EMPTY_CHILD_MARK);
        }
    }

    private static void writeText(char[][] canvas, int row, int col, String text) {
        for (int i = 0; i < text.length(); i++) {
            canvas[row][col + i] = text.charAt(i);
        }
    }

    private static void appendToken(StringBuilder sb, String token) {
        if (sb.length() > 0) {
            sb.append(' ');
        }
        sb.append(token);
    }
}
