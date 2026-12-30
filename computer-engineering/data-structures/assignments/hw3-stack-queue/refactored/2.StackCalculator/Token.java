public class Token {
    public static final String UNARY_MINUS = "m";
    public static final String LEFT_PAREN = "(";
    public static final String RIGHT_PAREN = ")";
    public static final String SENTINEL_SYMBOL = "#";

    private static final int PRIORITY_LEFT_PAREN_INCOMING = 0;
    private static final int PRIORITY_UNARY = 1;
    private static final int PRIORITY_MUL_DIV_MOD = 2;
    private static final int PRIORITY_ADD_SUB = 3;
    private static final int PRIORITY_SHIFT = 4;
    private static final int PRIORITY_BIT_AND = 5;
    private static final int PRIORITY_BIT_XOR = 6;
    private static final int PRIORITY_BIT_OR = 7;
    private static final int PRIORITY_LEFT_PAREN_IN_STACK = 8;
    private static final int PRIORITY_SENTINEL = 9;
    private static final int PRIORITY_NONE = -1;

    public static final Token SENTINEL =
            new Token(0, SENTINEL_SYMBOL, true, PRIORITY_SENTINEL, PRIORITY_SENTINEL, false, false);

    private static final Token[] OPERATOR_TYPE_LIST = {
            new Token(0, LEFT_PAREN, true, PRIORITY_LEFT_PAREN_IN_STACK, PRIORITY_LEFT_PAREN_INCOMING, false, false),
            new Token(0, RIGHT_PAREN, true, PRIORITY_NONE, PRIORITY_NONE, false, false),
            new Token(0, UNARY_MINUS, true, PRIORITY_UNARY, PRIORITY_UNARY, false, true),
            new Token(0, "~", true, PRIORITY_UNARY, PRIORITY_UNARY, false, true),
            new Token(0, "*", true, PRIORITY_MUL_DIV_MOD, PRIORITY_MUL_DIV_MOD, true, false),
            new Token(0, "/", true, PRIORITY_MUL_DIV_MOD, PRIORITY_MUL_DIV_MOD, true, false),
            new Token(0, "%", true, PRIORITY_MUL_DIV_MOD, PRIORITY_MUL_DIV_MOD, true, false),
            new Token(0, "+", true, PRIORITY_ADD_SUB, PRIORITY_ADD_SUB, true, false),
            new Token(0, "-", true, PRIORITY_ADD_SUB, PRIORITY_ADD_SUB, true, false),
            new Token(0, "<<", true, PRIORITY_SHIFT, PRIORITY_SHIFT, true, false),
            new Token(0, ">>", true, PRIORITY_SHIFT, PRIORITY_SHIFT, true, false),
            new Token(0, "&", true, PRIORITY_BIT_AND, PRIORITY_BIT_AND, true, false),
            new Token(0, "^", true, PRIORITY_BIT_XOR, PRIORITY_BIT_XOR, true, false),
            new Token(0, "|", true, PRIORITY_BIT_OR, PRIORITY_BIT_OR, true, false)
    };

    private final int value;
    private final String operator;
    private final boolean isOp;
    private final int inStackPriority;
    private final int incomingPriority;
    private final boolean isLeftAssociative;
    private final boolean isUnary;

    private Token(int value, String operator, boolean isOp,
                  int inStackPriority, int incomingPriority,
                  boolean isLeftAssociative, boolean isUnary) {
        this.value = value;
        this.operator = operator;
        this.isOp = isOp;
        this.inStackPriority = inStackPriority;
        this.incomingPriority = incomingPriority;
        this.isLeftAssociative = isLeftAssociative;
        this.isUnary = isUnary;
    }

    public static Token createOperand(int value) {
        return new Token(value, null, false, PRIORITY_NONE, PRIORITY_NONE, false, false);
    }

    public static Token createOperator(String symbol) {
        for (int i = 0; i < OPERATOR_TYPE_LIST.length; i++) {
            if (OPERATOR_TYPE_LIST[i].operator.equals(symbol)) {
                return OPERATOR_TYPE_LIST[i];
            }
        }
        return null;
    }

    public boolean isOperator() {
        return isOp;
    }

    public boolean isOperand() {
        return !isOp;
    }

    public boolean isLeftParen() {
        return isOp && LEFT_PAREN.equals(operator);
    }

    public boolean isRightParen() {
        return isOp && RIGHT_PAREN.equals(operator);
    }

    public boolean isSentinel() {
        return isOp && SENTINEL_SYMBOL.equals(operator);
    }

    public boolean isUnary() {
        return isUnary;
    }

    public boolean isLeftAssociative() {
        return isLeftAssociative;
    }

    public int getValue() {
        return value;
    }

    public String getOperator() {
        return operator;
    }

    public int getInStackPriority() {
        return inStackPriority;
    }

    public int getIncomingPriority() {
        return incomingPriority;
    }

    @Override
    public String toString() {
        return isOp ? operator : String.valueOf(value);
    }
}
