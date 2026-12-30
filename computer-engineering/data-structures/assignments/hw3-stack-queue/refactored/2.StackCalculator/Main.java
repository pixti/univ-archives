import java.util.Scanner;

public class Main {
    private static final String QUIT_COMMAND = "q";

    public static void main(String[] args) {
        run();
    }

    private static void run() {
        Scanner scanner = new Scanner(System.in);
        InfixTokenizer tokenizer = new InfixTokenizer();
        PostfixConverter converter = new PostfixConverter();
        StackCalculator calculator = new StackCalculator();

        boolean isRunning = true;
        while (isRunning) {
            System.out.print("Input('Q' or 'q' to quit): ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine();
            if (input.trim().equalsIgnoreCase(QUIT_COMMAND)) {
                System.out.println("**** QUIT ****");
                isRunning = false;
            } else {
                processExpression(input, tokenizer, converter, calculator);
                System.out.println();
            }
        }
        scanner.close();
    }

    private static void processExpression(String input,
                                          InfixTokenizer tokenizer,
                                          PostfixConverter converter,
                                          StackCalculator calculator) {
        try {
            MyQueue<Token> infixQueue = tokenizer.tokenize(input);
            MyQueue<Token> postfixQueue = converter.toPostfix(infixQueue);
            System.out.println("Postfix: " + formatPostfix(postfixQueue));
            int result = calculator.calculate(postfixQueue);
            System.out.println("Result: " + result);
        } catch (RuntimeException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static String formatPostfix(MyQueue<Token> postfixQueue) {
        StringBuilder sb = new StringBuilder();
        int count = postfixQueue.size();
        for (int i = 0; i < count; i++) {
            Token token = postfixQueue.dequeue();
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(token);
            postfixQueue.enqueue(token);
        }
        return sb.toString();
    }
}
