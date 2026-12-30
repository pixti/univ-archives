public final class Base36Converter {
    private static final int BASE_36 = 36;
    private static final int MIN_BASE = 2;
    private static final int MAX_BASE = 36;
    public static final int MAX_TWO_DIGIT_VALUE = BASE_36 * BASE_36 - 1; // 1295 ("ZZ")

    private static final char[] DIGITS = {
        '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
        'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J',
        'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
        'U', 'V', 'W', 'X', 'Y', 'Z'
    };

    private Base36Converter() {
        // 유틸리티 클래스 인스턴스화 방지
    }

    /**
     * 0 ~ 1295 범위의 정수를 2자리 대문자 36진수("00" ~ "ZZ")로 O(1)에 변환한다.
     */
    public static String toBase36(int value) {
        if (value < 0 || value > MAX_TWO_DIGIT_VALUE) {
            throw new IllegalArgumentException(
                "36진수 2자리 변환 범위(0~" + MAX_TWO_DIGIT_VALUE + ")를 벗어났습니다: " + value
            );
        }
        int high = value / BASE_36;
        int low = value % BASE_36;
        return "" + DIGITS[high] + DIGITS[low];
    }

    /**
     * 음이 아닌 정수를 임의의 진법(2 ~ 36진수) 대문자 문자열로 변환한다.
     */
    public static String toBaseN(int value, int base) {
        if (value < 0) {
            throw new IllegalArgumentException("음수는 변환할 수 없습니다: " + value);
        }
        if (base < MIN_BASE || base > MAX_BASE) {
            throw new IllegalArgumentException(
                "진법은 " + MIN_BASE + "~" + MAX_BASE + " 범위여야 합니다: " + base
            );
        }
        if (value == 0) {
            return "0";
        }
        StringBuilder sb = new StringBuilder();
        for (int n = value; n > 0; n /= base) {
            sb.append(DIGITS[n % base]);
        }
        return sb.reverse().toString();
    }
}
