/**
 * 2주차 실습: 중첩 for문 별 찍기(직사각형 · 삼각형) 및 최상위 자릿수(firstDigit)
 */
public class ForLoopStar {
    private static final int RECT_ROWS = 4;
    private static final int RECT_COLS = 5;
    private static final int TRIANGLE_HEIGHT = 5;
    private static final int RADIX = 10;

    /** 중첩 for문으로 rows x cols 직사각형 별 출력 */
    public static void printStarRectangle(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            return;
        }
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                System.out.print('*');
            }
            System.out.println();
        }
    }

    /** Java 11+ String.repeat()를 활용한 직사각형 별 출력 */
    public static void printStarRectangleWithRepeat(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            return;
        }
        String line = "*".repeat(cols);
        for (int row = 0; row < rows; row++) {
            System.out.println(line);
        }
    }

    /** 왼쪽 정렬 직각삼각형 별 출력 (0-based 인덱스에서 col < row + 1 규칙 적용) */
    public static void printLeftTriangle(int height) {
        if (height <= 0) {
            return;
        }
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < row + 1; col++) {
                System.out.print('*');
            }
            System.out.println();
        }
    }

    /**
     * 주어진 정수의 가장 앞자리(최상위 자릿수)를 반환한다.
     * long 변환을 통해 Integer.MIN_VALUE의 절댓값 오버플로우를 방지한다.
     */
    public static int firstDigit(int num) {
        long value = Math.abs((long) num);
        while (value >= RADIX) {
            value /= RADIX;
        }
        return (int) value;
    }

    public static void main(String[] args) {
        System.out.println("=== 1. 4x5 직사각형 별 (중첩 for문) ===");
        printStarRectangle(RECT_ROWS, RECT_COLS);

        System.out.println("\n=== 2. 4x5 직사각형 별 (String.repeat) ===");
        printStarRectangleWithRepeat(RECT_ROWS, RECT_COLS);

        System.out.println("\n=== 3. firstDigit 테스트 ===");
        int[] samples = {1234, 567895, 7, 0, -9876, Integer.MIN_VALUE};
        for (int sample : samples) {
            System.out.printf("firstDigit(%d) = %d%n", sample, firstDigit(sample));
        }

        System.out.println("\n=== 4. 왼쪽 정렬 직각삼각형 (높이 5) ===");
        printLeftTriangle(TRIANGLE_HEIGHT);
    }
}
