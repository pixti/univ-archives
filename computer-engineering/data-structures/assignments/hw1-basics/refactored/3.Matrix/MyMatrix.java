import java.util.Random;

public class MyMatrix {
    private final int rowSize;
    private final int colSize;
    private final int[][] matrix;

    public MyMatrix(int rowSize, int colSize) {
        this.rowSize = rowSize;
        this.colSize = colSize;
        this.matrix = new int[rowSize][colSize];
    }

    // 생성자와 분리된 랜덤 초기화 메소드 (공통피드백 0-2, 3-2, 3-3 반영)
    public void randInit(int minValue, int maxValue) {
        Random rand = new Random();
        int bound = maxValue - minValue + 1;
        for (int row = 0; row < rowSize; row++) {
            for (int col = 0; col < colSize; col++) {
                matrix[row][col] = rand.nextInt(bound) + minValue;
            }
        }
    }

    public MyMatrix rightRotate() {
        MyMatrix result = new MyMatrix(colSize, rowSize);
        for (int row = 0; row < rowSize; row++) {
            for (int col = 0; col < colSize; col++) {
                result.matrix[col][rowSize - 1 - row] = matrix[row][col];
            }
        }
        return result;
    }

    public MyMatrix leftRotate() {
        MyMatrix result = new MyMatrix(colSize, rowSize);
        for (int row = 0; row < rowSize; row++) {
            for (int col = 0; col < colSize; col++) {
                result.matrix[colSize - 1 - col][row] = matrix[row][col];
            }
        }
        return result;
    }

    public MyMatrix transpose() {
        MyMatrix result = new MyMatrix(colSize, rowSize);
        for (int row = 0; row < rowSize; row++) {
            for (int col = 0; col < colSize; col++) {
                result.matrix[col][row] = matrix[row][col];
            }
        }
        return result;
    }

    public void print() {
        for (int row = 0; row < rowSize; row++) {
            printRow(row);
            System.out.println();
        }
    }

    public void printHeader(String title) {
        int width = 2 + (colSize * 4) + 2 + 2;
        System.out.printf("%-" + width + "s", title);
    }

    public void printRow(int rowIndex) {
        System.out.print("| ");
        for (int col = 0; col < colSize; col++) {
            System.out.printf("%3d ", matrix[rowIndex][col]);
        }
        System.out.print("|   ");
    }
}
