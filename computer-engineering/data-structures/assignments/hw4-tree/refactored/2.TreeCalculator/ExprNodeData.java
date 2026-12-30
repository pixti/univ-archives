public final class ExprNodeData {
    private final Token token;
    private final int evaluatedValue;

    public ExprNodeData(Token token, int evaluatedValue) {
        this.token = token;
        this.evaluatedValue = evaluatedValue;
    }

    public Token getToken() {
        return token;
    }

    public int getEvaluatedValue() {
        return evaluatedValue;
    }

    public String toTraversalLabel() {
        return token.toString();
    }

    public String toTreeLabel() {
        if (token.isOperator()) {
            return token.getOperator() + "(" + evaluatedValue + ")";
        }
        return String.valueOf(evaluatedValue);
    }
}
