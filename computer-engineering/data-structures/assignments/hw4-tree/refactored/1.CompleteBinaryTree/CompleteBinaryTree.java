public class CompleteBinaryTree {
    private static final int ROOT_INDEX = 1;
    private static final int SIBLING_GAP = 2;
    private static final int MIN_BRANCH_SPAN = 3;
    private static final String EMPTY_CHILD_MARK = "$";

    private final int[] tree;
    private final int numNodes;

    public CompleteBinaryTree(int numNodes) {
        if (numNodes < 1 || numNodes > Base36Converter.MAX_TWO_DIGIT_VALUE) {
            throw new IllegalArgumentException(
                "노드 개수는 1~" + Base36Converter.MAX_TWO_DIGIT_VALUE + " 사이여야 합니다: " + numNodes
            );
        }
        this.numNodes = numNodes;
        this.tree = new int[numNodes + 1];
        fillPreorder(ROOT_INDEX, 1);
    }

    public int getNumNodes() {
        return numNodes;
    }

    public int getLeftChild(int nodeNum) {
        return nodeNum * 2;
    }

    public int getRightChild(int nodeNum) {
        return nodeNum * 2 + 1;
    }

    private boolean isValidIndex(int nodeNum) {
        return nodeNum >= ROOT_INDEX && nodeNum <= numNodes;
    }

    /**
     * preorder 순회 순서대로 1..numNodes 정수를 배열에 채운다.
     * 임시 카운터를 멤버 변수로 두지 않고 반환값으로 전달해 불필요한 필드를 제거한다.
     */
    private int fillPreorder(int nodeNum, int nextValue) {
        if (!isValidIndex(nodeNum)) {
            return nextValue;
        }
        tree[nodeNum] = nextValue;
        int afterLeft = fillPreorder(getLeftChild(nodeNum), nextValue + 1);
        return fillPreorder(getRightChild(nodeNum), afterLeft);
    }

    public String toPreorderString() {
        StringBuilder sb = new StringBuilder();
        appendPreorder(ROOT_INDEX, sb);
        return sb.toString();
    }

    private void appendPreorder(int nodeNum, StringBuilder sb) {
        if (!isValidIndex(nodeNum)) {
            return;
        }
        appendToken(sb, Base36Converter.toBase36(tree[nodeNum]));
        appendPreorder(getLeftChild(nodeNum), sb);
        appendPreorder(getRightChild(nodeNum), sb);
    }

    public String toInorderString() {
        StringBuilder sb = new StringBuilder();
        appendInorder(ROOT_INDEX, sb);
        return sb.toString();
    }

    private void appendInorder(int nodeNum, StringBuilder sb) {
        if (!isValidIndex(nodeNum)) {
            return;
        }
        appendInorder(getLeftChild(nodeNum), sb);
        appendToken(sb, Base36Converter.toBase36(tree[nodeNum]));
        appendInorder(getRightChild(nodeNum), sb);
    }

    public String toPostorderString() {
        StringBuilder sb = new StringBuilder();
        appendPostorder(ROOT_INDEX, sb);
        return sb.toString();
    }

    private void appendPostorder(int nodeNum, StringBuilder sb) {
        if (!isValidIndex(nodeNum)) {
            return;
        }
        appendPostorder(getLeftChild(nodeNum), sb);
        appendPostorder(getRightChild(nodeNum), sb);
        appendToken(sb, Base36Converter.toBase36(tree[nodeNum]));
    }

    public String toLevelOrderString() {
        StringBuilder sb = new StringBuilder();
        CircularQueue<Integer> queue = new CircularQueue<>();
        queue.enqueue(ROOT_INDEX);

        while (!queue.isEmpty()) {
            int current = queue.dequeue();
            appendToken(sb, Base36Converter.toBase36(tree[current]));

            int left = getLeftChild(current);
            int right = getRightChild(current);
            if (isValidIndex(left)) {
                queue.enqueue(left);
            }
            if (isValidIndex(right)) {
                queue.enqueue(right);
            }
        }
        return sb.toString();
    }

    /**
     * Postorder로 각 서브트리의 출력 너비를 먼저 계산한 뒤(노드 클래스 없이 배열만 사용),
     * 수직 박스("+-----+") 형태의 트리 문자열을 생성한다.
     */
    public String toTreeString() {
        int[] widths = new int[numNodes + 1];
        int totalWidth = computeWidthPostorder(ROOT_INDEX, widths);
        int height = computeHeight(ROOT_INDEX);

        int rows = height * 2 - 1;
        char[][] canvas = new char[rows][totalWidth];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < totalWidth; c++) {
                canvas[r][c] = ' ';
            }
        }

        renderTree(ROOT_INDEX, 0, 0, widths, canvas);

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

    private int computeHeight(int nodeNum) {
        if (!isValidIndex(nodeNum)) {
            return 0;
        }
        int leftHeight = computeHeight(getLeftChild(nodeNum));
        int rightHeight = computeHeight(getRightChild(nodeNum));
        return Math.max(leftHeight, rightHeight) + 1;
    }

    private int computeWidthPostorder(int nodeNum, int[] widths) {
        if (!isValidIndex(nodeNum)) {
            return 0;
        }
        int left = getLeftChild(nodeNum);
        int right = getRightChild(nodeNum);
        boolean hasLeft = isValidIndex(left);
        boolean hasRight = isValidIndex(right);

        int labelLen = Base36Converter.toBase36(tree[nodeNum]).length();
        if (!hasLeft && !hasRight) {
            widths[nodeNum] = labelLen;
            return widths[nodeNum];
        }

        int leftW = hasLeft ? computeWidthPostorder(left, widths) : EMPTY_CHILD_MARK.length();
        int rightW = hasRight ? computeWidthPostorder(right, widths) : EMPTY_CHILD_MARK.length();
        int branchSpan = Math.max(leftW + SIBLING_GAP, MIN_BRANCH_SPAN);
        widths[nodeNum] = Math.max(labelLen, branchSpan + rightW);
        return widths[nodeNum];
    }

    private void renderTree(int nodeNum, int depth, int col, int[] widths, char[][] canvas) {
        if (!isValidIndex(nodeNum)) {
            return;
        }
        String label = Base36Converter.toBase36(tree[nodeNum]);
        writeText(canvas, depth * 2, col, label);

        int left = getLeftChild(nodeNum);
        int right = getRightChild(nodeNum);
        boolean hasLeft = isValidIndex(left);
        boolean hasRight = isValidIndex(right);
        if (!hasLeft && !hasRight) {
            return;
        }

        int leftW = hasLeft ? widths[left] : EMPTY_CHILD_MARK.length();
        int rightCol = col + Math.max(leftW + SIBLING_GAP, MIN_BRANCH_SPAN);

        int branchRow = depth * 2 + 1;
        canvas[branchRow][col] = '+';
        for (int c = col + 1; c < rightCol; c++) {
            canvas[branchRow][c] = '-';
        }
        canvas[branchRow][rightCol] = '+';

        if (hasLeft) {
            renderTree(left, depth + 1, col, widths, canvas);
        } else {
            writeText(canvas, (depth + 1) * 2, col, EMPTY_CHILD_MARK);
        }

        if (hasRight) {
            renderTree(right, depth + 1, rightCol, widths, canvas);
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
