import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("n = ");

        if (sc.hasNextInt()) {
            int diskCount = sc.nextInt();
            if (diskCount <= 0) {
                System.out.println("n must be a positive integer.");
            } else {
                StringBuilder moveRoute = new StringBuilder();
                int moveCount = moveHanoi(diskCount, 1, 3, 2, moveRoute);
                System.out.println(moveCount);
                System.out.print(moveRoute);
            }
        }
        sc.close();
    }

    private static int moveHanoi(int diskCount, int source, int destination, int spare, StringBuilder route) {
        if (diskCount == 1) {
            route.append(source).append(' ').append(destination).append('\n');
            return 1;
        }
        int count = moveHanoi(diskCount - 1, source, spare, destination, route);
        route.append(source).append(' ').append(destination).append('\n');
        count++;
        count += moveHanoi(diskCount - 1, spare, destination, source, route);
        return count;
    }
}
