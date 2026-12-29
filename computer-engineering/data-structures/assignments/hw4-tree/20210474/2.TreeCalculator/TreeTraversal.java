public class TreeTraversal {

    private String nodeToString(Node node) {
        if (node.getToken().isOperator()) {
            return node.getToken().getOperator();
        } else {
            return String.valueOf(node.getToken().getValue());
        }
    }

    public String getPreorder(Node node) {
        if (node == null) return "";
        String leftStr = getPreorder(node.getLeftChild());
        String rightStr = getPreorder(node.getRightChild());

        String currentStr = nodeToString(node);

        String result = currentStr;
        if (!leftStr.equals("")) result += " " + leftStr;
        if (!rightStr.equals("")) result += " " + rightStr;
        return result;
    }

    public String getInorder(Node node) {
        if (node == null) return "";
        String leftStr = getInorder(node.getLeftChild());
        String rightStr = getInorder(node.getRightChild());

        String currentStr = nodeToString(node);

        String result = "";
        if (!leftStr.equals("")) result += leftStr + " ";
        result += currentStr;
        if (!rightStr.equals("")) result += " " + rightStr;
        return result;
    }

    public String getPostorder(Node node) {
        if (node == null) return "";
        String leftStr = getPostorder(node.getLeftChild());
        String rightStr = getPostorder(node.getRightChild());

        String currentStr = nodeToString(node);

        String result = "";
        if (!leftStr.equals("")) result += leftStr + " ";
        if (!rightStr.equals("")) result += rightStr + " ";
        result += currentStr;
        return result;
    }

    public String getLevelOrder(Node root) {
        if (root == null) return "";

        MyArrayList queue = new MyArrayList();
        queue.add(root);
        int head = 0;

        String result = "";
        while (head < queue.size()) {
            Node current = (Node) queue.get(head);
            head++;

            String nodeStr = nodeToString(current);

            if (result.equals("")) {
                result += nodeStr;
            } else {
                result += " " + nodeStr;
            }

            if (current.getLeftChild() != null) queue.add(current.getLeftChild());
            if (current.getRightChild() != null) queue.add(current.getRightChild());
        }
        return result;
    }
}