public class TreeCalculator {

    public Node buildTree(MyArrayList postfix) {
        MyStack stack = new MyStack();

        for (int i = 0; i < postfix.size(); i++) {
            Token t = (Token) postfix.get(i);
            Node node = new Node(t);

            if (!t.isOperator()) {
                node.setValue(t.getValue());
                stack.push(node);
            } else {
                String op = t.getOperator();

                if (op.equals("m") || op.equals("~")) {
                    Node child = (Node) stack.pop();
                    node.setLeftChild(child);

                    switch (op) {
                        case "m": node.setValue(-child.getValue()); break;
                        case "~": node.setValue(~child.getValue()); break;
                    }
                }
                else {
                    Node right = (Node) stack.pop();
                    Node left = (Node) stack.pop();

                    node.setLeftChild(left);
                    node.setRightChild(right);

                    int lVal = left.getValue();
                    int rVal = right.getValue();

                    switch (op) {
                        case "+": node.setValue(lVal + rVal); break;
                        case "-": node.setValue(lVal - rVal); break;
                        case "*": node.setValue(lVal * rVal); break;
                        case "/": node.setValue(lVal / rVal); break;
                        case "%": node.setValue(lVal % rVal); break;
                        case "<<": node.setValue(lVal << rVal); break;
                        case ">>": node.setValue(lVal >> rVal); break;
                        case ">>>": node.setValue(lVal >>> rVal); break;
                        case "&": node.setValue(lVal & rVal); break;
                        case "|": node.setValue(lVal | rVal); break;
                        case "^": node.setValue(lVal ^ rVal); break;
                    }
                }
                stack.push(node);
            }
        }
        return (Node) stack.pop();
    }
}