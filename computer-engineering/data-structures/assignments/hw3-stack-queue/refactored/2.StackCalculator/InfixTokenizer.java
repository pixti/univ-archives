public class InfixTokenizer {
    private static final int DECIMAL_BASE = 10;

    public MyQueue<Token> tokenize(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("Expression is empty.");
        }

        MyQueue<Token> tokens = new MyQueue<>();
        int length = expression.length();
        int pos = 0;
        boolean expectingOperand = true;

        while (pos < length) {
            char ch = expression.charAt(pos);

            if (Character.isWhitespace(ch)) {
                pos++;
            } else if (Character.isDigit(ch)) {
                int value = 0;
                while (pos < length && Character.isDigit(expression.charAt(pos))) {
                    value = value * DECIMAL_BASE + (expression.charAt(pos) - '0');
                    pos++;
                }
                tokens.enqueue(Token.createOperand(value));
                expectingOperand = false;
            } else if (isShiftStart(expression, pos)) {
                String shiftOp = expression.substring(pos, pos + 2);
                tokens.enqueue(Token.createOperator(shiftOp));
                pos += 2;
                expectingOperand = true;
            } else {
                String symbol = String.valueOf(ch);
                if (symbol.equals("-") && expectingOperand) {
                    symbol = Token.UNARY_MINUS;
                }
                Token operatorToken = Token.createOperator(symbol);
                if (operatorToken == null) {
                    throw new IllegalArgumentException("Invalid token: " + symbol);
                }
                tokens.enqueue(operatorToken);
                expectingOperand = !operatorToken.isRightParen();
                pos++;
            }
        }

        return tokens;
    }

    private boolean isShiftStart(String expression, int pos) {
        if (pos + 1 >= expression.length()) {
            return false;
        }
        char first = expression.charAt(pos);
        char second = expression.charAt(pos + 1);
        return (first == '<' && second == '<') || (first == '>' && second == '>');
    }
}
