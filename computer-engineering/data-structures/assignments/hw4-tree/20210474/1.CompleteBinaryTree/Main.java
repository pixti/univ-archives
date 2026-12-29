import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("노드 개수를 입력 (Max 1295): ");
        int numNodes = sc.nextInt();

        if (numNodes < 1 || numNodes > 1295) {
            System.out.println("1부터 1295 사이의 숫자를 입력하시오.");
            sc.close();
            return;
        }

        CompleteBinaryTree tree = new CompleteBinaryTree(numNodes);
        tree.fillValues(1);

        System.out.print("preorder   : ");
        tree.preorder(1);
        System.out.println();

        System.out.print("inorder    : ");
        tree.inorder(1);
        System.out.println();

        System.out.print("postorder  : ");
        tree.postorder(1);
        System.out.println();

        System.out.print("level order: ");
        tree.levelOrder();
        System.out.println();

        sc.close();
    }
}