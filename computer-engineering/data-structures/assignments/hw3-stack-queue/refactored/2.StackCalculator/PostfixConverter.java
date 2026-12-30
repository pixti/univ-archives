public class PostfixConverter {
    public MyQueue<Token> toPostfix(MyQueue<Token> infixQueue) {
        MyQueue<Token> postfixQueue = new MyQueue<>();
        MyStack<Token> opStack = new MyStack<>();
        opStack.push(Token.SENTINEL);

        while (!infixQueue.isEmpty()) {
            Token curToken = infixQueue.dequeue();

            if (curToken.isOperand()) {
                postfixQueue.enqueue(curToken);
            } else if (curToken.isRightParen()) {
                while (!opStack.top().isSentinel() && !opStack.top().isLeftParen()) {
                    postfixQueue.enqueue(opStack.pop());
                }
                if (opStack.top().isSentinel()) {
                    throw new IllegalArgumentException("Mismatched parentheses: missing '('.");
                }
                opStack.pop();
            } else {
                while (shouldPopFromStack(opStack.top(), curToken)) {
                    postfixQueue.enqueue(opStack.pop());
                }
                opStack.push(curToken);
            }
        }

        while (!opStack.top().isSentinel()) {
            Token remaining = opStack.pop();
            if (remaining.isLeftParen()) {
                throw new IllegalArgumentException("Mismatched parentheses: missing ')'.");
            }
            postfixQueue.enqueue(remaining);
        }

        return postfixQueue;
    }

    private boolean shouldPopFromStack(Token stackTop, Token incoming) {
        int topIsp = stackTop.getInStackPriority();
        int incomingIcp = incoming.getIncomingPriority();
        return topIsp < incomingIcp || (topIsp == incomingIcp && incoming.isLeftAssociative());
    }
}
