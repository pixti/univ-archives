import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

/**
 * 6주차 실습: 문자열 심화(StringE · stringExplosion · RemoveZero) 및 ArrayList · Iterator 7문항
 */
public class StringE {
    private static final char TARGET_CHAR = 'e';
    private static final int MIN_E_COUNT = 1;
    private static final int MAX_E_COUNT = 3;

    /**
     * 7-StringE: 문자열 내 'e'가 1~3개 포함되면 true를 반환한다.
     * 4개 이상 발견 시 즉시 false를 반환하는 조기 종료 최적화를 적용했다.
     */
    public static boolean strE(String str) {
        if (str == null) {
            return false;
        }
        int count = 0;
        for (int i = 0; i < str.length(); i++) {
            if (str.charAt(i) == TARGET_CHAR) {
                count++;
                if (count > MAX_E_COUNT) {
                    return false;
                }
            }
        }
        return count >= MIN_E_COUNT;
    }

    /** 10-stringExplosion: StringBuilder로 접두사를 누적해 O(N^2)에 생성한다. */
    public static String stringExplosion(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        int len = str.length();
        StringBuilder sb = new StringBuilder(len * (len + 1) / 2);
        for (int i = 0; i < len; i++) {
            sb.append(str, 0, i + 1);
        }
        return sb.toString();
    }

    /** 11-RemoveLeadingZero: 단락 평가를 이용해 앞쪽 '0'을 안전하게 제거한다. */
    public static String removeLeadingZero(String str) {
        if (str == null) {
            return "";
        }
        int i = 0;
        while (i < str.length() && str.charAt(i) == '0') {
            i++;
        }
        return str.substring(i);
    }

    /** 12-RemoveTrailZero: 뒤쪽 '0'을 안전하게 제거한다. */
    public static String removeTrailingZero(String str) {
        if (str == null) {
            return "";
        }
        int i = str.length() - 1;
        while (i >= 0 && str.charAt(i) == '0') {
            i--;
        }
        return str.substring(0, i + 1);
    }

    /** 14-RemoveEvenString (역방향 순회로 인덱스 밀림 방지) */
    public static void removeEvenLengthStrings(ArrayList<String> list) {
        if (list == null) {
            return;
        }
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).length() % 2 == 0) {
                list.remove(i);
            }
        }
    }

    /** 15-MergeArray: 두 Iterator로 길이가 다른 두 리스트를 교대 병합한다. O(N + M) */
    public static ArrayList<Integer> mergeAlternating(
            ArrayList<Integer> list1, ArrayList<Integer> list2) {
        ArrayList<Integer> merged = new ArrayList<>();
        Iterator<Integer> it1 = list1.iterator();
        Iterator<Integer> it2 = list2.iterator();

        while (it1.hasNext() || it2.hasNext()) {
            if (it1.hasNext()) {
                merged.add(it1.next());
            }
            if (it2.hasNext()) {
                merged.add(it2.next());
            }
        }
        return merged;
    }

    /** 16-DeleteRange: Iterator.remove()로 [min, max] 범위 밖 원소를 안전하게 제거한다. */
    public static void deleteOutOfRange(ArrayList<Integer> list, int min, int max) {
        if (list == null) {
            return;
        }
        Iterator<Integer> it = list.iterator();
        while (it.hasNext()) {
            int value = it.next();
            if (value < min || value > max) {
                it.remove();
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== 7. StringE ===");
        System.out.println("Hillo   -> " + strE("Hillo"));
        System.out.println("Hello   -> " + strE("Hello"));
        System.out.println("Heelle  -> " + strE("Heelle"));
        System.out.println("Heelele -> " + strE("Heelele"));

        System.out.println("\n=== 10. stringExplosion ===");
        System.out.println("Java -> " + stringExplosion("Java"));
        System.out.println("abc  -> " + stringExplosion("abc"));
        System.out.println("ab   -> " + stringExplosion("ab"));

        System.out.println("\n=== 11 & 12. RemoveLeadingZero / RemoveTrailZero ===");
        String sampleZero = "00100234000";
        System.out.println("Leading  (" + sampleZero + ") -> " + removeLeadingZero(sampleZero));
        System.out.println("Trailing (" + sampleZero + ") -> " + removeTrailingZero(sampleZero));
        System.out.println("All zero (\"000\") -> L:\"" + removeLeadingZero("000")
                + "\", T:\"" + removeTrailingZero("000") + "\"");

        System.out.println("\n=== 14. RemoveEvenString ===");
        ArrayList<String> fruits = new ArrayList<>(Arrays.asList("apple", "banana", "orange"));
        System.out.println("Before: " + fruits);
        removeEvenLengthStrings(fruits);
        System.out.println("After : " + fruits);

        System.out.println("\n=== 15. MergeArray ===");
        ArrayList<Integer> first = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6));
        ArrayList<Integer> second = new ArrayList<>(Arrays.asList(11, 22, 33));
        System.out.println("First : " + first);
        System.out.println("Second: " + second);
        System.out.println("Merged: " + mergeAlternating(first, second));

        System.out.println("\n=== 16. DeleteRange (< 4 또는 > 15 제거) ===");
        ArrayList<Integer> nums = new ArrayList<>(Arrays.asList(1, 0, 5, 13, 42, 12, 6, 8));
        System.out.println("Original: " + nums);
        deleteOutOfRange(nums, 4, 15);
        System.out.println("Result  : " + nums);
    }
}
