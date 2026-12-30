public class StackCalculator {
    public int calculate(MyQueue<Token> postfixQueue) {
        MyStack<Integer> operandStack = new MyStack<>();

        while (!postfixQueue.isEmpty()) {
            Token token = postfixQueue.dequeue();

            if (token.isOperand()) {
                operandStack.push(token.getValue());
            } else if (token.isUnary()) {
                Integer operand = operandStack.pop();
                if (operand == null) {
                    throw new IllegalArgumentException("One or more additional operands are required.");
                }
                operandStack.push(applyUnary(token.getOperator(), operand));
            } else {
                Integer right = operandStack.pop();
                Integer left = operandStack.pop();
                if (left == null || right == null) {
                    throw new IllegalArgumentException("One or more additional operands are required.");
                }
                operandStack.push(applyBinary(token.getOperator(), left, right));
            }
        }

        if (operandStack.isEmpty()) {
            throw new IllegalArgumentException("One or more additional operands are required.");
        }
        int finalResult = operandStack.pop();
        if (!operandStack.isEmpty()) {
            throw new IllegalArgumentException("One or more additional operators are required.");
        }
        return finalResult;
    }

    private int applyUnary(String op, int operand) {
        switch (op) {
            case Token.UNARY_MINUS:
                return -operand;
            case "~":
                return ~operand;
            default:
                throw new IllegalArgumentException("Unsupported unary operator: " + op);
        }
    }

    private int applyBinary(String op, int left, int right) {
        switch (op) {
            case "+":
                return left + right;
            case "-":
                return left - right;
            case "*":
                return left * right;
            case "/":
                if (right == 0) {
                    throw new ArithmeticException("Divide by zero");
                }
                return left / right;
            case "%":
                if (right == 0) {
                    throw new ArithmeticException("Divide by zero");
                }
                return left % right;
            case "<<":
                return left << right;
            case ">>":
                return left >> right;
            case "&":
                return left & right;
            case "^":
                return left ^ right;
            case "|":
                return left | right;
            default:
                throw new IllegalArgumentException("Unsupported binary operator: " + op);
        }
    }
}
