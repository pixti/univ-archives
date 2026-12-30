import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("노드 개수를 입력하세요 (1~" + Base36Converter.MAX_TWO_DIGIT_VALUE + ", 종료: Q): ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("q") || line.equalsIgnoreCase("quit")) {
                    System.out.println("**** QUIT ****");
                    break;
                }
                if (line.isEmpty()) {
                    continue;
                }

                try {
                    int numNodes = Integer.parseInt(line);
                    CompleteBinaryTree tree = new CompleteBinaryTree(numNodes);

                    System.out.println(tree.toTreeString());
                    System.out.println("preorder   : " + tree.toPreorderString());
                    System.out.println("inorder    : " + tree.toInorderString());
                    System.out.println("postorder  : " + tree.toPostorderString());
                    System.out.println("level order: " + tree.toLevelOrderString());
                    System.out.println();
                } catch (NumberFormatException e) {
                    System.out.println("[ERROR] 올바른 정수를 입력하세요: " + line);
                } catch (IllegalArgumentException e) {
                    System.out.println("[ERROR] " + e.getMessage());
                }
            }
        }
    }
}
