/**
 * 5주차 실습: 문자열 핵심 메소드 6문항
 * (1-ContainString, 2-GetChar, 3-stringTimes, 4-MissingChar, 5-EndUp, 6-EveryNth)
 */
public class ContainString {
    private static final int END_UPPER_LENGTH = 3;

    /** 1-ContainString (표준 라이브러리 contains 활용) */
    public static boolean containsTarget(String text, String target) {
        if (text == null || target == null) {
            return false;
        }
        return text.contains(target);
    }

    /** 1-ContainString 심화: 슬라이딩 윈도우 직접 구현 — 최악 시간 O(N * M), 공간 O(1) */
    public static boolean containsManual(String text, String target) {
        if (text == null || target == null) {
            return false;
        }
        int n = text.length();
        int m = target.length();
        if (m == 0) {
            return true;
        }
        if (m > n) {
            return false;
        }
        for (int i = 0; i <= n - m; i++) {
            int j = 0;
            while (j < m && text.charAt(i + j) == target.charAt(j)) {
                j++;
            }
            if (j == m) {
                return true;
            }
        }
        return false;
    }

    /** 2-GetChar: 범위 검증을 포함한 안전한 문자 추출 */
    public static char getCharAt(String str, int index) {
        if (str == null || index < 0 || index >= str.length()) {
            throw new IllegalArgumentException("유효하지 않은 인덱스: " + index);
        }
        return str.charAt(index);
    }

    /** 3-stringTimes: StringBuilder로 O(n * L) 시간에 문자열 n번 반복 */
    public static String stringTimes(String str, int n) {
        if (str == null || n <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(str.length() * n);
        for (int i = 0; i < n; i++) {
            sb.append(str);
        }
        return sb.toString();
    }

    /** 4-MissingChar: 인덱스 n의 문자 1개를 제거한 새 문자열 반환 */
    public static String missingChar(String str, int n) {
        if (str == null || n < 0 || n >= str.length()) {
            throw new IllegalArgumentException("제거 인덱스 범위 초과: " + n);
        }
        String front = str.substring(0, n);
        String back = str.substring(n + 1);
        return front + back;
    }

    /** 5-EndUp: 마지막 3글자를 대문자로 변환 (길이 <= 3이면 전체 대문자) */
    public static String endUp(String str) {
        if (str == null) {
            return "";
        }
        if (str.length() <= END_UPPER_LENGTH) {
            return str.toUpperCase();
        }
        int cut = str.length() - END_UPPER_LENGTH;
        String front = str.substring(0, cut);
        String upperBack = str.substring(cut).toUpperCase();
        return front + upperBack;
    }

    /** 6-EveryNth: 1-based 매 n번째 문자(인덱스 n-1, 2n-1, ...)를 추출 */
    public static String everyNth(String str, int n) {
        if (str == null || n <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = n - 1; i < str.length(); i += n) {
            sb.append(str.charAt(i));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println("=== 1. ContainString ===");
        String s1 = "Java Problems and C++ Problems";
        String s2 = "and";
        System.out.println("Original String: " + s1);
        System.out.println("Specified sequence: " + s2);
        System.out.println("contains() -> " + containsTarget(s1, s2)
                + ", manual -> " + containsManual(s1, s2));
        System.out.println("대소문자 구분(\"AND\") -> " + containsTarget(s1, "AND"));

        System.out.println("\n=== 2. GetChar ===");
        String hello = "Hello Java World!";
        System.out.println("The character at position 0  : " + getCharAt(hello, 0));
        System.out.println("The character at position 11 : " + getCharAt(hello, 11));

        System.out.println("\n=== 3. stringTimes ===");
        System.out.println("stringTimes(\"Hi\", 3) -> " + stringTimes("Hi", 3));
        System.out.println("stringTimes(\"Hello\", 2) -> " + stringTimes("Hello", 2));
        System.out.println("stringTimes(\"My Java\", 2) -> " + stringTimes("My Java", 2));

        System.out.println("\n=== 4. MissingChar ===");
        System.out.println("missingChar(\"kitten\", 1) -> " + missingChar("kitten", 1));
        System.out.println("missingChar(\"kitten\", 0) -> " + missingChar("kitten", 0));
        System.out.println("missingChar(\"kitten\", 4) -> " + missingChar("kitten", 4));

        System.out.println("\n=== 5. EndUp ===");
        System.out.println("endUp(\"Hello\") -> " + endUp("Hello"));
        System.out.println("endUp(\"hi there\") -> " + endUp("hi there"));
        System.out.println("endUp(\"hi\") -> " + endUp("hi"));

        System.out.println("\n=== 6. EveryNth ===");
        System.out.println("everyNth(\"Miracle\", 2) -> " + everyNth("Miracle", 2));
        System.out.println("everyNth(\"abcdefghi\", 3) -> " + everyNth("abcdefghi", 3));
        System.out.println("everyNth(\"abcdefghijklm\", 4) -> " + everyNth("abcdefghijklm", 4));
    }
}
