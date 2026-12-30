import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PostfixConverter converter = new PostfixConverter();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("Input('Q' or 'q' to quit): ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("q") || input.equalsIgnoreCase("quit")) {
                    System.out.println("**** QUIT ****");
                    break;
                }
                if (input.isEmpty()) {
                    continue;
                }

                try {
                    MyArrayList<Token> postfix = converter.convert(input);
                    ExpressionTree tree = new ExpressionTree(postfix);

                    System.out.println("postorder   : " + tree.toPostorderString());
                    System.out.println("preorder    : " + tree.toPreorderString());
                    System.out.println("inorder     : " + tree.toInorderString());
                    System.out.println("level order : " + tree.toLevelOrderString());
                    System.out.println("result      : " + tree.getResult());
                    System.out.println();
                    System.out.println(tree.toTreeString());
                    System.out.println();
                } catch (IllegalArgumentException | ArithmeticException e) {
                    System.out.println("[ERROR] " + e.getMessage());
                    System.out.println();
                }
            }
        }
    }
}
