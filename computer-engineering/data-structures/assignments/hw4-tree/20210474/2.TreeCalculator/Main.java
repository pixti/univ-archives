import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        PostfixConverter converter = new PostfixConverter();
        TreeCalculator treeCalculator = new TreeCalculator();
        TreeTraversal treeTraversal = new TreeTraversal();

        boolean isRunning = true;

        while (isRunning) {
            System.out.print("Input('Q' or 'q' to quit): ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("q")) {
                System.out.println("**** QUIT ****");
                isRunning = false;
            }
            else {
                MyArrayList postfix = converter.convert(input);
                Node root = treeCalculator.buildTree(postfix);

                System.out.println("preorder    : " + treeTraversal.getPreorder(root));
                System.out.println("inorder     : " + treeTraversal.getInorder(root));
                System.out.println("postorder   : " + treeTraversal.getPostorder(root));
                System.out.println("level order : " + treeTraversal.getLevelOrder(root));
                System.out.println("result      : " + root.getValue());
                System.out.println();
            }
        }
        scanner.close();
    }
}