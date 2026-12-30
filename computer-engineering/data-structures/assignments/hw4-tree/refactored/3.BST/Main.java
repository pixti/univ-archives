import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("문자열 입력 (종료: quit): ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("quit")) {
                    System.out.println("**** QUIT ****");
                    break;
                }
                if (line.isEmpty()) {
                    continue;
                }

                String[] keys = line.split("\\s+");
                BinarySearchTree<String> bst = new BinarySearchTree<>();
                for (String key : keys) {
                    bst.insert(key);
                }

                System.out.println("preorder : " + bst.toPreorderString());
                System.out.println("inorder  : " + bst.toInorderString());
                System.out.println(bst.toTreeString());
                System.out.println();
            }
        }
    }
}
