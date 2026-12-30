/**
 * BinaryTree<ExprNodeData>를 상속하여 수식 트리 생성 · 계산 · 출력 기능을 제공한다.
 * 단항/이항 분기에 token.isUnaryOperator()를 사용해 역할에 맞는 메소드를 호출한다(공통피드백 0-3).
 */
public class ExpressionTree extends BinaryTree<ExprNodeData> {

    public ExpressionTree(MyArrayList<Token> postfix) {
        setRoot(buildTree(postfix));
    }

    public int getResult() {
        if (isEmpty()) {
            throw new IllegalStateException("수식 트리가 비어 있습니다.");
        }
        return getRoot().getData().getEvaluatedValue();
    }

    @Override
    protected String formatTraversalData(ExprNodeData data) {
        return data.toTraversalLabel();
    }

    @Override
    protected String formatTreeLabel(ExprNodeData data) {
        return data.toTreeLabel();
    }

    private TreeNode<ExprNodeData> buildTree(MyArrayList<Token> postfix) {
        MyStack<TreeNode<ExprNodeData>> stack = new MyStack<>();

        for (int i = 0; i < postfix.size(); i++) {
            Token token = postfix.get(i);
            if (!token.isOperator()) {
                stack.push(new TreeNode<>(new ExprNodeData(token, token.getValue())));
            } else if (token.isUnaryOperator()) {
                if (stack.isEmpty()) {
                    throw new IllegalArgumentException("단항 연산자 '" + token.getOperator() + "'의 피연산자가 부족합니다.");
                }
                TreeNode<ExprNodeData> operand = stack.pop();
                int result = evaluateUnary(token.getOperator(), operand.getData().getEvaluatedValue());
                TreeNode<ExprNodeData> node = new TreeNode<>(new ExprNodeData(token, result));
                node.setLeftChild(operand);
                stack.push(node);
            } else {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("이항 연산자 '" + token.getOperator() + "'의 피연산자가 부족합니다.");
                }
                TreeNode<ExprNodeData> right = stack.pop();
                TreeNode<ExprNodeData> left = stack.pop();
                int result = evaluateBinary(
                    token.getOperator(),
                    left.getData().getEvaluatedValue(),
                    right.getData().getEvaluatedValue()
                );
                TreeNode<ExprNodeData> node = new TreeNode<>(new ExprNodeData(token, result));
                node.setLeftChild(left);
                node.setRightChild(right);
                stack.push(node);
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("잘못된 수식 구조입니다.");
        }
        return stack.pop();
    }

    private static int evaluateUnary(String op, int value) {
        return switch (op) {
            case "m" -> -value;
            case "~" -> ~value;
            default -> throw new IllegalArgumentException("지원하지 않는 단항 연산자입니다: " + op);
        };
    }

    private static int evaluateBinary(String op, int left, int right) {
        return switch (op) {
            case "+" -> left + right;
            case "-" -> left - right;
            case "*" -> left * right;
            case "/" -> {
                if (right == 0) {
                    throw new ArithmeticException("0으로 나눌 수 없습니다.");
                }
                yield left / right;
            }
            case "%" -> {
                if (right == 0) {
                    throw new ArithmeticException("0으로 나머지 연산을 할 수 없습니다.");
                }
                yield left % right;
            }
            case "<<" -> left << right;
            case ">>" -> left >> right;
            case ">>>" -> left >>> right;
            case "&" -> left & right;
            case "^" -> left ^ right;
            case "|" -> left | right;
            default -> throw new IllegalArgumentException("지원하지 않는 이항 연산자입니다: " + op);
        };
    }
}
