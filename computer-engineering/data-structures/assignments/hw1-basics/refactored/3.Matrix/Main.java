public class Main {
    public static void main(String[] args) {
        final int MATRIX_SIZE = 4;
        final int MIN_VALUE = 1;
        final int MAX_VALUE = 999;

        MyMatrix srcMat = new MyMatrix(MATRIX_SIZE, MATRIX_SIZE);
        srcMat.randInit(MIN_VALUE, MAX_VALUE);

        MyMatrix rightMat = srcMat.rightRotate();
        MyMatrix leftMat = srcMat.leftRotate();
        MyMatrix transpMat = srcMat.transpose();

        srcMat.printHeader("Initial");
        rightMat.printHeader("Rotate Right");
        leftMat.printHeader("Rotate Left");
        transpMat.printHeader("Transpose");
        System.out.println();

        for (int line = 0; line < MATRIX_SIZE; line++) {
            srcMat.printRow(line);
            rightMat.printRow(line);
            leftMat.printRow(line);
            transpMat.printRow(line);
            System.out.println();
        }
    }
}
