/**
 * 3강 과제 1 리팩터링: 오른쪽 정렬 별 삼각형 & 행 번호 숫자 삼각형
 * 개선 사항: 매직 넘버 상수화, 단일 책임 메소드 분리, 경계값 검증, 개인정보 제거
 */
public class StarAndNumberPattern {
    private static final int PATTERN_HEIGHT = 5;
    private static final String AUTHOR_PLACEHOLDER = "학번 - 이름";

    /** 공백 (height - row)개 + 별 row개로 오른쪽 정렬 삼각형을 출력한다. */
    public static void printRightAlignedStars(int height) {
        if (height <= 0) {
            return;
        }
        for (int row = 1; row <= height; row++) {
            for (int space = 1; space <= height - row; space++) {
                System.out.print(' ');
            }
            for (int star = 1; star <= row; star++) {
                System.out.print('*');
            }
            System.out.println();
        }
    }

    /** row번째 행에 숫자 row를 row번 출력하는 숫자 삼각형을 출력한다. */
    public static void printRowNumberTriangle(int height) {
        if (height <= 0) {
            return;
        }
        for (int row = 1; row <= height; row++) {
            for (int count = 1; count <= row; count++) {
                System.out.print(row);
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        printRightAlignedStars(PATTERN_HEIGHT);
        System.out.println();
        printRowNumberTriangle(PATTERN_HEIGHT);
        System.out.println(AUTHOR_PLACEHOLDER);
    }
}
