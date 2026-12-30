/**
 * 수식의 피연산자(정수) 또는 연산자를 표현하는 불변 토큰 클래스.
 * 결합법칙(isLeftAssociative)과 단항 여부(isUnaryOperator)를 명확히 분리하여
 * 공통피드백 0-3(역할에 맞는 메소드 사용) 및 0-4(개선된 switch 문법)를 준수한다.
 */
public final class Token {
    private final int value;
    private final String operator;
    private final boolean isOperator;
    private final boolean isUnary;
    private final boolean isLeftAssociative;

    private Token(int value) {
        this.value = value;
        this.operator = null;
        this.isOperator = false;
        this.isUnary = false;
        this.isLeftAssociative = true;
    }

    private Token(String operator, boolean isUnary, boolean isLeftAssociative) {
        this.value = 0;
        this.operator = operator;
        this.isOperator = true;
        this.isUnary = isUnary;
        this.isLeftAssociative = isLeftAssociative;
    }

    public static Token ofNumber(int value) {
        return new Token(value);
    }

    public static Token ofOperator(String operator) {
        return switch (operator) {
            case "m", "~" -> new Token(operator, true, false);
            case "*", "/", "%", "+", "-", "<<", ">>", ">>>", "&", "^", "|" ->
                new Token(operator, false, true);
            default -> throw new IllegalArgumentException("지원하지 않는 연산자입니다: " + operator);
        };
    }

    public boolean isOperator() {
        return isOperator;
    }

    public boolean isUnaryOperator() {
        return isOperator && isUnary;
    }

    public boolean isLeftAssociative() {
        return isLeftAssociative;
    }

    public int getValue() {
        if (isOperator) {
            throw new IllegalStateException("연산자 토큰에서 숫자 값을 읽을 수 없습니다: " + operator);
        }
        return value;
    }

    public String getOperator() {
        if (!isOperator) {
            throw new IllegalStateException("피연산자 토큰에서 연산자를 읽을 수 없습니다: " + value);
        }
        return operator;
    }

    public int getInStackPrecedence() {
        if (!isOperator) {
            throw new IllegalStateException("피연산자에는 우선순위가 없습니다.");
        }
        return getOperatorPrecedence(operator);
    }

    public int getIncomingPrecedence() {
        if (!isOperator) {
            throw new IllegalStateException("피연산자에는 우선순위가 없습니다.");
        }
        return getOperatorPrecedence(operator);
    }

    public static int getOperatorPrecedence(String op) {
        return switch (op) {
            case "m", "~" -> 1;
            case "*", "/", "%" -> 2;
            case "+", "-" -> 3;
            case "<<", ">>", ">>>" -> 4;
            case "&" -> 5;
            case "^" -> 6;
            case "|" -> 7;
            case "(", "{", "[" -> 8;
            default -> throw new IllegalArgumentException("알 수 없는 연산자입니다: " + op);
        };
    }

    @Override
    public String toString() {
        return isOperator ? operator : String.valueOf(value);
    }
}
