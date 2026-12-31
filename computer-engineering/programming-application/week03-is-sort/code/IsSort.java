import java.util.Arrays;

/**
 * 3주차 실습: 배열 오름차순 정렬 여부 검사(isSorted) 및 배열 뒤집기 3가지 전략 비교
 */
public class IsSort {

    /**
     * 배열이 오름차순(비내림차순)으로 정렬되어 있는지 검사한다.
     * 시간 복잡도: 최선 Omega(1), 최악 O(N) / 공간 복잡도: O(1)
     */
    public static boolean isSorted(double[] arr) {
        if (arr == null || arr.length <= 1) {
            return true;
        }
        for (int i = 0; i < arr.length - 1; i++) {
            if (arr[i] > arr[i + 1]) {
                return false;
            }
        }
        return true;
    }

    /** 전략 A: 새 배열에 역순 복사 (원본 보존, 추가 공간 O(N)) */
    public static int[] reverseToNewArray(int[] src) {
        if (src == null) {
            return new int[0];
        }
        int[] reversed = new int[src.length];
        for (int i = 0; i < src.length; i++) {
            reversed[(src.length - 1) - i] = src[i];
        }
        return reversed;
    }

    /** 전략 B: 제자리(In-place) for문 스왑 (추가 공간 O(1), 짝수/홀수 길이 통일) */
    public static void reverseInPlaceFor(int[] arr) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        for (int i = 0; i < arr.length / 2; i++) {
            int oppositeIdx = (arr.length - 1) - i;
            int temp = arr[i];
            arr[i] = arr[oppositeIdx];
            arr[oppositeIdx] = temp;
        }
    }

    /** 전략 C: 제자리(In-place) 투 포인터 while 스왑 (부분 구간 확장 가능) */
    public static void reverseRange(int[] arr, int left, int right) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        while (left < right) {
            int temp = arr[left];
            arr[left] = arr[right];
            arr[right] = temp;
            left++;
            right--;
        }
    }

    /** 쉼표 구분 문자열 포맷팅 (마지막 원소 뒤 쉼표 제거) */
    public static String formatCommaSeparated(int[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
            if (i < arr.length - 1) {
                sb.append(',');
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println("=== 1. isSorted 테스트 ===");
        double[] a1 = {8, 3, 5, 7, 2, 4};
        double[] a2 = {8, 30, 50, 70, 200, 407};
        double[] a3 = {5, 5, 10, 10};
        double[] empty = {};
        double[] single = {42};

        System.out.println("a1 정렬 여부: " + isSorted(a1));
        System.out.println("a2 정렬 여부: " + isSorted(a2));
        System.out.println("a3(중복 포함) 정렬 여부: " + isSorted(a3));
        System.out.println("empty 정렬 여부: " + isSorted(empty));
        System.out.println("single 정렬 여부: " + isSorted(single));

        System.out.println("\n=== 2. 배열 뒤집기 3가지 전략 테스트 ===");
        int[] oddOriginal = {1, 3, 5, 7, 9};
        int[] newArr = reverseToNewArray(oddOriginal);
        System.out.println("전략 A (새 배열 복사, 홀수): " + formatCommaSeparated(newArr)
                + " (원본 유지: " + Arrays.toString(oddOriginal) + ")");

        int[] oddInPlace = {1, 3, 5, 7, 9};
        reverseInPlaceFor(oddInPlace);
        System.out.println("전략 B (for 제자리, 홀수): " + formatCommaSeparated(oddInPlace));

        int[] evenTwoPointer = {8, 9, 7, 5, 12, 14};
        reverseRange(evenTwoPointer, 0, evenTwoPointer.length - 1);
        System.out.println("전략 C (while 투 포인터, 짝수): " + formatCommaSeparated(evenTwoPointer));
    }
}
