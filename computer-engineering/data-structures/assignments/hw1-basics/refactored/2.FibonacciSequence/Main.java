import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("n = ");

        if (sc.hasNextInt()) {
            int n = sc.nextInt();
            if (n < 0) {
                System.out.println("n must be a non-negative integer.");
            } else {
                long iterStart = System.nanoTime();
                long iterResult = getFibonacciIter(n);
                long iterElapsed = System.nanoTime() - iterStart;

                System.out.println("[반복] val(" + n + ") = " + iterResult + " (" + iterElapsed + " ns)");

                long recStart = System.nanoTime();
                long recResult = getFibonacciRec(n);
                long recElapsed = System.nanoTime() - recStart;

                System.out.println("[재귀] val(" + n + ") = " + recResult + " (" + recElapsed + " ns)");
            }
        }
        sc.close();
    }

    // 과제 명세 정의: val_0 = 1, val_1 = 1, val_i = val_{i-1} + val_{i-2}
    private static long getFibonacciIter(int n) {
        if (n <= 1) {
            return 1;
        }
        long prevPrev = 1;
        long prev = 1;
        long current = 1;

        for (int i = 2; i <= n; i++) {
            current = prevPrev + prev;
            prevPrev = prev;
            prev = current;
        }
        return current;
    }

    private static long getFibonacciRec(int n) {
        if (n <= 1) {
            return 1;
        }
        return getFibonacciRec(n - 1) + getFibonacciRec(n - 2);
    }
}
