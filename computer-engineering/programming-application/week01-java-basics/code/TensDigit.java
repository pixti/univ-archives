/**
 * 1주차 실습: 10의 자리 추출(tensDigit) 및 예외 처리(try-catch)
 */
public class TensDigit {
    private static final int RADIX = 10;
    private static final int HUNDRED = 100;

    /**
     * 방법 1 (수업 정석): 10으로 나눈 뒤 10으로 나눈 나머지를 구한다.
     * 음수 입력과 Integer.MIN_VALUE 오버플로우까지 안전하게 처리한다.
     */
    public static int tensDigit(int num) {
        return Math.abs((num / RADIX) % RADIX);
    }

    /**
     * 방법 2 (동치 해법): 하위 두 자리(% 100)를 먼저 추출한 뒤 10으로 나눈다.
     */
    public static int tensDigitByModFirst(int num) {
        return Math.abs((num % HUNDRED) / RADIX);
    }

    public static void main(String[] args) {
        int[] samples = {45345, 3572, 947, 123456, 20, 5, 0, -45, Integer.MIN_VALUE};

        System.out.println("=== tensDigit 테스트 ===");
        for (int sample : samples) {
            int r1 = tensDigit(sample);
            int r2 = tensDigitByModFirst(sample);
            System.out.printf("num = %12d -> tensDigit = %d, byModFirst = %d%n", sample, r1, r2);
        }

        System.out.println("\n=== 0으로 나누기 예외 처리(try-catch) 테스트 ===");
        try {
            int value = 20;
            int divisor = 0;
            System.out.println(tensDigit(value / divisor));
        } catch (ArithmeticException e) {
            System.out.println("에러 발생: " + e.toString());
        }
        System.out.println("예외 처리 후 프로그램 정상 종료");
    }
}
