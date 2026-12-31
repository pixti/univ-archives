/**
 * 4주차 실습: 짝수 비율(percentEven), float vs double 정밀도, 복리 계산, 비트 연산(& 1) 비교
 */
public class PercentEven {
    private static final double PERCENT_SCALE = 100.0;
    private static final double INITIAL_PRINCIPAL = 1_000_000.0;
    private static final double ANNUAL_RATE = 0.05;
    private static final int INVESTMENT_YEARS = 5;

    /**
     * 배열 원소 중 짝수의 백분율(%)을 반환한다. (나머지 연산 % 2 사용)
     * null 또는 빈 배열인 경우 0.0을 반환하여 NaN을 방지한다.
     */
    public static double percentEven(int[] arr) {
        if (arr == null || arr.length == 0) {
            return 0.0;
        }
        int evenCount = 0;
        for (int value : arr) {
            if (value % 2 == 0) {
                evenCount++;
            }
        }
        return (double) evenCount / arr.length * PERCENT_SCALE;
    }

    /**
     * 비트 AND 연산(& 1)을 이용해 짝수 백분율을 계산한다.
     * 2의 보수 표현에서 음수(-4, -3 등)에 대해서도 최하위 비트(LSB)만으로 정확히 판별한다.
     */
    public static double percentEvenBitwise(int[] arr) {
        if (arr == null || arr.length == 0) {
            return 0.0;
        }
        int evenCount = 0;
        for (int value : arr) {
            if ((value & 1) == 0) {
                evenCount++;
            }
        }
        return (double) evenCount / arr.length * PERCENT_SCALE;
    }

    /** 1년 복리 적용 후 잔액을 반환한다. (원리금 = 원금 * (1 + 이자율)) */
    public static double getAccumulated(double totalMoney, double rate) {
        return totalMoney * (1.0 + rate);
    }

    public static void main(String[] args) {
        System.out.println("=== 1. percentEven 테스트 ===");
        int[] a1 = {10, 15, 35, 20};
        int[] a2 = {8, 11, 3, 23, 33};
        int[] withNegatives = {-4, -3, -2, -1, 0};
        int[] empty = {};

        System.out.println("a1 (% 2): " + percentEven(a1));
        System.out.println("a2 (% 2): " + percentEven(a2));
        System.out.printf("a1 (%%.2f): %.2f%n", percentEven(a1));
        System.out.println("withNegatives (% 2): " + percentEven(withNegatives)
                + ", (& 1): " + percentEvenBitwise(withNegatives));
        System.out.println("empty (경계값 방어): " + percentEven(empty));

        System.out.println("\n=== 2. float vs double 정밀도 비교 (1 / 5 * 100.0) ===");
        double floatResult = (float) 1 / (float) 5 * PERCENT_SCALE;
        double doubleResult = (double) 1 / (double) 5 * PERCENT_SCALE;
        System.out.println("float  캐스팅 결과: " + floatResult);
        System.out.println("double 캐스팅 결과: " + doubleResult);

        System.out.println("\n=== 3. 음수 홀수 판별 비교 (n = -3) ===");
        int negOdd = -3;
        System.out.println("-3 % 2 = " + (negOdd % 2) + " (n % 2 == 1 -> " + (negOdd % 2 == 1)
                + ", n % 2 != 0 -> " + (negOdd % 2 != 0) + ")");
        System.out.println("-3 & 1 = " + (negOdd & 1) + " ((n & 1) == 1 -> " + ((negOdd & 1) == 1) + ")");

        System.out.println("\n=== 4. 5년 복리 계산 (원금 1,000,000원, 연 5%) ===");
        double totalMoney = INITIAL_PRINCIPAL;
        for (int year = 1; year <= INVESTMENT_YEARS; year++) {
            totalMoney = getAccumulated(totalMoney, ANNUAL_RATE);
            System.out.printf("%d년 후 잔액: %,.0f 원 입니다.%n", year, totalMoney);
        }
    }
}
